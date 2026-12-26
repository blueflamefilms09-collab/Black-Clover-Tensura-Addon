package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.boss.budget.BossBudgetConfig;
import com.newuniverse.nusmp.boss.rules.BossIdentity;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.dnd.DndConfig;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.guard.GuardConfig;
import com.newuniverse.nusmp.labyrinth.mega.system.FloorInfo;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Why: the balance log the dungeon research asks for FIRST (idea M): without measured numbers every difficulty change is a guess. It records, per floor, how long monsters and bosses live,
 * how much damage players take, how often they die, how long they stay on a floor and how much EP they have, into {@code <world>/anime_multiverse/balance_log.csv} and an in-memory summary.
 * It changes no game number. Cost: one floor read per player in the dungeon per second, one map update per hit on a player and per kill; rows are buffered and written every 30 s.
 * Config {@code [depth] balanceLog} (false = nothing is recorded) and {@code balanceLogMaxMb} (writing stops at that file size). Admin: {@code /multiverse mega balance expect | summary | reset}.
 */
public final class BalanceLog {
    private BalanceLog() {}

    private static final Logger LOG = LoggerFactory.getLogger("anime_multiverse/balance_log");
    static final String HEADER = "time,kind,floor,who,boss,ep,magicule,seconds,max_health,damage_taken,hits_taken,deaths,kills";

    /** Totals of one floor since the server started (or the last reset). */
    static final class Agg {
        long kills, killTicks, bossKills, bossTicks, deaths, hitsTaken, visits, visitTicks;
        double damageTaken, epSum;
        int epCount;
    }

    /** The open stay of one player on one floor. */
    private static final class Visit {
        final int floor;
        final long since;
        final double ep, magicule;
        double damage;
        int hits, deaths, kills;
        Visit(int floor, long since, double ep, double magicule) { this.floor = floor; this.since = since; this.ep = ep; this.magicule = magicule; }
    }

    private static final Map<Integer, Agg> FLOORS = new TreeMap<>();
    private static final Map<UUID, Visit> VISITS = new HashMap<>();
    private static final List<String> PENDING = new ArrayList<>();
    private static boolean full;

    static boolean on() { return DepthConfig.get(DepthConfig.BALANCE_LOG); }

    private static Agg agg(int floor) { return FLOORS.computeIfAbsent(floor, k -> new Agg()); }

    static double ep(LivingEntity e) { try { return EnergyHelper.getMaxEP(e); } catch (RuntimeException | LinkageError x) { return 0; } }

    static double magicule(LivingEntity e) { try { return EnergyHelper.getMaxMagicule(e); } catch (RuntimeException | LinkageError x) { return 0; } }

    private static void row(long time, String kind, int floor, String who, boolean boss, double ep, double mag, double seconds, double maxHealth, double dmg, int hits, int deaths, int kills) {
        PENDING.add(String.format(java.util.Locale.ROOT, "%d,%s,%d,%s,%b,%.0f,%.0f,%.1f,%.1f,%.1f,%d,%d,%d", time, kind, floor, who.replace(',', ' '), boss, ep, mag, seconds, maxHealth, dmg, hits, deaths, kills));
    }

    // ================================================================ events
    public static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        long tick = server.getTickCount();
        if (tick % 600 == 0) flush(server);
        if (tick % 20 != 0 || !on()) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            int floor = Labyrinth.inMega(p.level()) ? FloorInfo.floorOf(p) : 0;
            Visit v = VISITS.get(p.getUUID());
            if (v != null && v.floor == floor) continue;
            if (v != null) close(p.getGameProfile().getName(), v, tick);
            if (floor != 0) VISITS.put(p.getUUID(), new Visit(floor, tick, ep(p), magicule(p)));
            else VISITS.remove(p.getUUID());
        }
    }

    private static void close(String who, Visit v, long now) {
        long ticks = Math.max(0, now - v.since);
        Agg a = agg(v.floor);
        a.visits++;
        a.visitTicks += ticks;
        row(System.currentTimeMillis(), "floor", v.floor, who, false, v.ep, v.magicule, ticks / 20.0, 0, v.damage, v.hits, v.deaths, v.kills);
    }

    public static void onPlayerHurt(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getSource().getEntity() instanceof Mob) || !on()) return;
        Visit v = VISITS.get(p.getUUID());
        if (v == null) return;
        v.damage += e.getNewDamage();
        v.hits++;
        Agg a = agg(v.floor);
        a.damageTaken += e.getNewDamage();
        a.hitsTaken++;
    }

    public static void onDeath(LivingDeathEvent e) {
        if (!on() || !Labyrinth.inMega(e.getEntity().level())) return;
        LivingEntity dead = e.getEntity();
        if (dead instanceof ServerPlayer p) {
            Visit v = VISITS.get(p.getUUID());
            if (v == null) return;
            v.deaths++;
            agg(v.floor).deaths++;
            String by = e.getSource().getEntity() == null ? "-" : BuiltInRegistries.ENTITY_TYPE.getKey(e.getSource().getEntity().getType()).toString();
            row(System.currentTimeMillis(), "death", v.floor, by, false, v.ep, v.magicule, 0, p.getMaxHealth(), 0, 0, 1, 0);
            return;
        }
        if (!(dead instanceof Mob mob) || !(e.getSource().getEntity() instanceof ServerPlayer killer)) return;
        Visit v = VISITS.get(killer.getUUID());
        int born = mob.getPersistentData().getInt(DepthMobs.FLOOR_KEY);
        int floor = born != 0 ? born : v != null ? v.floor : 0;
        if (floor == 0) return;
        boolean boss = BossIdentity.isBoss(mob);
        long alive = mob.tickCount;                                    // shortcut: tickCount restarts when a chunk reloads the mob; fine for fights, upgrade if stored spawn time is needed
        Agg a = agg(floor);
        if (boss) { a.bossKills++; a.bossTicks += alive; } else { a.kills++; a.killTicks += alive; }
        double kep = v != null ? v.ep : ep(killer);
        a.epSum += kep;
        a.epCount++;
        if (v != null) v.kills++;
        row(System.currentTimeMillis(), "kill", floor, BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString(), boss, kep, v != null ? v.magicule : magicule(killer), alive / 20.0, mob.getMaxHealth(), 0, 0, 0, 0);
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        Visit v = VISITS.remove(e.getEntity().getUUID());
        if (v != null && e.getEntity().getServer() != null) close(e.getEntity().getGameProfile().getName(), v, e.getEntity().getServer().getTickCount());
    }

    public static void onServerStopping(ServerStoppingEvent e) {
        long now = e.getServer().getTickCount();
        for (Map.Entry<UUID, Visit> en : VISITS.entrySet()) {
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            close(p == null ? en.getKey().toString() : p.getGameProfile().getName(), en.getValue(), now);
        }
        flush(e.getServer());
        VISITS.clear();
        FLOORS.clear();
        full = false;
    }

    static Path file(MinecraftServer server) { return server.getWorldPath(LevelResource.ROOT).resolve("anime_multiverse").resolve("balance_log.csv"); }

    private static void flush(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        if (full) { PENDING.clear(); return; }
        Path f = file(server);
        try {
            Files.createDirectories(f.getParent());
            boolean fresh = !Files.exists(f);
            if (!fresh && Files.size(f) > DepthConfig.get(DepthConfig.BALANCE_LOG_MAX_MB) * 1024L * 1024L) {
                full = true;
                LOG.warn("[anime_multiverse] balance_log.csv reached balanceLogMaxMb; no more rows are written until it is moved away and the server restarts.");
                PENDING.clear();
                return;
            }
            StringBuilder sb = new StringBuilder();
            if (fresh) sb.append(HEADER).append('\n');
            for (String r : PENDING) sb.append(r).append('\n');
            Files.writeString(f, sb, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException x) {
            LOG.warn("[anime_multiverse] could not write balance_log.csv: {}", x.toString());
        }
        PENDING.clear();
    }

    // ================================================================ /multiverse mega balance
    static BalanceExpect.Params liveParams() {
        boolean lateOn = true;
        double base = 10_000, cap = 6;
        try { lateOn = NUConfig.LATE_GAME_SCALING.get(); base = NUConfig.LATE_GAME_BASELINE.get(); cap = NUConfig.LATE_GAME_CAP.get(); } catch (IllegalStateException notLoaded) {}
        return new BalanceExpect.Params(DepthConfig.get(DepthConfig.EASE), DepthConfig.get(DepthConfig.SHARE_ALREADY_SCALED), DepthConfig.get(DepthConfig.STRENGTH_SCALE),
                DndConfig.get(DndConfig.HP_SCALE), EncConfig.get(EncConfig.HEALTH_PER_LEVEL), EncConfig.get(EncConfig.DAMAGE_PER_LEVEL),
                GuardConfig.get(GuardConfig.GUARDIAN_BASE_HEALTH), GuardConfig.get(GuardConfig.THREAT_HEALTH_SCALE), GuardConfig.get(GuardConfig.THREAT_DAMAGE_SCALE),
                BossBudgetConfig.fraction(), DepthConfig.get(DepthConfig.HIT_CAP_SHARE), lateOn, base, cap);
    }

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("balance").requires(s -> s.hasPermission(2))
                .then(Commands.literal("expect")
                        .then(Commands.argument("ep", DoubleArgumentType.doubleArg(0))
                                .then(Commands.argument("floor", IntegerArgumentType.integer())
                                        .executes(ctx -> expect(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "ep"), DoubleArgumentType.getDouble(ctx, "ep"), IntegerArgumentType.getInteger(ctx, "floor")))
                                        .then(Commands.argument("magicule", DoubleArgumentType.doubleArg(0))
                                                .executes(ctx -> expect(ctx.getSource(), DoubleArgumentType.getDouble(ctx, "ep"), DoubleArgumentType.getDouble(ctx, "magicule"), IntegerArgumentType.getInteger(ctx, "floor")))))))
                .then(Commands.literal("threat").executes(ctx -> threat(ctx.getSource(), ctx.getSource().getPlayerOrException(), 0))
                        .then(Commands.argument("player", EntityArgument.player()).executes(ctx -> threat(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), 0))
                                .then(Commands.argument("floor", IntegerArgumentType.integer())
                                        .executes(ctx -> threat(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), IntegerArgumentType.getInteger(ctx, "floor"))))))
                .then(Commands.literal("summary").executes(ctx -> summary(ctx.getSource())))
                .then(Commands.literal("reset").executes(ctx -> { FLOORS.clear(); return say(ctx.getSource(), "balance summary cleared (the CSV file is kept)"); }));
    }

    private static int say(CommandSourceStack s, String text) {
        s.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    /** Threat Match of a player on a floor (0 = the floor they stand on). */
    private static int threat(CommandSourceStack src, ServerPlayer p, int floor) {
        int f = floor != 0 ? floor : FloorInfo.floorOf(p);
        if (f == 0) {
            src.sendFailure(Component.literal("That player is not on a floor of the Mega-Dungeon. Give one: /multiverse mega balance threat <player> <floor>"));
            return 0;
        }
        for (String line : ThreatMatchEvents.describe(p, f)) say(src, line);
        return 1;
    }

    static int expect(CommandSourceStack src, double ep, double magicule, int floor) {
        BalanceExpect.Params p = liveParams();
        BalanceExpect.Fight f = BalanceExpect.expect(ep, magicule, floor, p);
        say(src, String.format(java.util.Locale.ROOT, "Floor %d, %,.0f EP, %,.0f max magicule (calculated, current settings):", f.floor(), ep, magicule));
        say(src, String.format(java.util.Locale.ROOT, " player: EP x%.2f, late-game x%.2f = power x%.2f; a mastered 20-damage skill hits for %.0f", f.epScale(), f.late(), f.power(), f.skillHit()));
        say(src, String.format(java.util.Locale.ROOT, " average monster: %.0f health, %.1f per hit -> %d hit(s) to kill (before Vital Strike, armour and its type)", f.mobHealth(), f.mobHit(), f.hitsToKill()));
        say(src, String.format(java.util.Locale.ROOT, " guardian: %,.0f effective health, %.0f base hit; shortest fight %.0f s plus phase changes", f.bossHealth(), f.bossHit(), f.bossShortestSeconds()));
        say(src, String.format(java.util.Locale.ROOT, " one monster hit is capped at %.0f%% of the player's max health", p.hitCapShare() * 100));
        ThreatMatch.Params m = ThreatMatchEvents.params();
        double r = ThreatMatch.ratio(ThreatMatch.power(ep, magicule, m), f.floor(), m);
        if (ThreatMatchEvents.on(src.getLevel())) say(src, String.format(java.util.Locale.ROOT, " Threat Match (alone): monsters last x%.2f and hit x%.2f -> %d hit(s) to kill", ThreatMatch.health(r, m), ThreatMatch.damage(r, m),
                (int) Math.ceil(f.mobHealth() * ThreatMatch.health(r, m) / Math.max(0.001, f.skillHit()))));
        Agg a = FLOORS.get(Math.abs(floor) == 0 ? 1 : floor);
        if (a != null) say(src, " measured here: " + line(floor, a));
        return 1;
    }

    static String line(int floor, Agg a) {
        return String.format(java.util.Locale.ROOT, "floor %d: %d kills (avg %.1f s alive), %d boss kills (avg %.1f s), %d deaths, %.0f damage taken in %d hits, %d stays (avg %.0f s), avg killer EP %,.0f",
                floor, a.kills, a.kills == 0 ? 0 : a.killTicks / 20.0 / a.kills, a.bossKills, a.bossKills == 0 ? 0 : a.bossTicks / 20.0 / a.bossKills, a.deaths,
                a.damageTaken, a.hitsTaken, a.visits, a.visits == 0 ? 0 : a.visitTicks / 20.0 / a.visits, a.epCount == 0 ? 0 : a.epSum / a.epCount);
    }

    static int summary(CommandSourceStack src) {
        if (!on()) say(src, "the balance log is OFF ([depth] balanceLog in anime_multiverse/labyrinth-mega-depth-server.toml)");
        if (FLOORS.isEmpty()) return say(src, "nothing measured since the server started");
        say(src, "measured since start (CSV: " + file(src.getServer()) + "):");
        int shown = 0;
        for (Map.Entry<Integer, Agg> en : FLOORS.entrySet()) {
            if (shown++ >= 30) { say(src, " ... " + (FLOORS.size() - 30) + " more floors in the CSV"); break; }
            say(src, " " + line(en.getKey(), en.getValue()));
        }
        return FLOORS.size();
    }

    // ================================================================ self-test
    static void registerSelfTest() { SelfTests.register("enc.balance_expect", BalanceLog::selfTest); }

    /** The expectation must reproduce the rundown's calculated table (defaults) and the 20k EP power the research uses. */
    private static SelfTests.Result selfTest(MinecraftServer server) {
        BalanceExpect.Params d = BalanceExpect.Params.DEFAULTS;
        double[][] want = {{1, 60, 3}, {10, 80, 4}, {100, 224, 10}};
        for (double[] w : want) {
            BalanceExpect.Fight f = BalanceExpect.expect(20_000, 20_000, (int) w[0], d);
            if (Math.abs(f.mobHealth() - w[1]) > w[1] * 0.05) return SelfTests.Result.fail("floor " + (int) w[0] + " monster health " + f.mobHealth() + ", rundown says " + w[1]);
            if (Math.abs(f.mobHit() - w[2]) > 1.0) return SelfTests.Result.fail("floor " + (int) w[0] + " monster hit " + f.mobHit() + ", rundown says " + w[2]);
        }
        BalanceExpect.Fight twenty = BalanceExpect.expect(20_000, 20_000, 10, d);
        if (Math.abs(twenty.power() - 5.85) > 0.05) return SelfTests.Result.fail("20k EP power " + twenty.power() + ", research says 5.85");
        if (Math.abs(twenty.bossHealth() - 1660) > 1 || Math.abs(twenty.bossHit() - 29.1) > 0.5) return SelfTests.Result.fail("floor 10 guardian " + twenty.bossHealth() + " / " + twenty.bossHit());
        if (Math.abs(twenty.bossShortestSeconds() - 16.7) > 0.1) return SelfTests.Result.fail("shortest boss fight " + twenty.bossShortestSeconds());
        BalanceExpect.Fight deep = BalanceExpect.expect(20_000, 20_000, 400, d), deeper = BalanceExpect.expect(20_000, 20_000, -400, d);
        if (deep.mobHealth() != deeper.mobHealth()) return SelfTests.Result.fail("+400 and -400 differ");
        return SelfTests.Result.ok("floor 1/10/100 match the rundown; 20k EP power " + String.format("%.2f", twenty.power()));
    }
}
