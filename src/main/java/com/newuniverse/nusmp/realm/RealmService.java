package com.newuniverse.nusmp.realm;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.arc.world.ExistingBossSpawner;
import com.newuniverse.nusmp.arc.world.ExistingBosses;
import com.newuniverse.nusmp.labyrinth.mega.RegionTheme;
import com.newuniverse.nusmp.labyrinth.mega.guard.DndProfile;
import com.newuniverse.nusmp.labyrinth.mega.guard.LabyrinthGuardianEntity;
import com.newuniverse.nusmp.labyrinth.mega.guard.PocketBossBridge;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketBossExtra;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketBossMoves;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketDefs;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketRules;
import com.newuniverse.nusmp.perf.PerfProbe;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.realm.RealmPlan.Plan;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;

/**
 * Why (5.33.0, owner: the Witches' Forest and the Hidden Sea Temple as new dimensions players make portals to or find little rifts to in matching biomes): the game side of the realm
 * gates, all of it on the server. Once a second it (1) retires the tears that ran out, shows the rest to nearby players and carries a player who steps into one, (2) gives each
 * Overworld player one roll per {@link RealmRules#ATTEMPT_EVERY} ticks to open a tear in a forest or ocean, (3) for the players inside a realm: the way home, Water Breathing in the
 * sea, and the realm's boss (one live at a time, standing again {@code bossRespawnMinutes} after it fell). A Gate Sigil on a ring of frame blocks opens a gate, a tear that lasts longer.
 * The player's way back is a compound in their persistent data; per-player state is keyed by UUID and dropped on logout. Worst case per second: {@link RealmRules#MAX_TEARS} tears, one
 * particle burst each, one distance check per tear and player; one boss check per realm per 5 seconds, only while somebody is inside. No entity is spawned except the realm's one boss.
 */
public final class RealmService {
    private RealmService() {}

    private static final Logger LOG = LogUtils.getLogger();
    public static final String BACK = "nusmp_realm_back", BOSS_TAG = "nusmp_realm_boss";
    private static final int MAX_PLAYERS_TRACKED = 512;
    private static final Map<UUID, Long> LAST_ATTEMPT = new LinkedHashMap<>() {
        @Override protected boolean removeEldestEntry(Map.Entry<UUID, Long> e) { return size() > MAX_PLAYERS_TRACKED; }
    };
    private static final Map<UUID, Long> CROSSED = new LinkedHashMap<>() {
        @Override protected boolean removeEldestEntry(Map.Entry<UUID, Long> e) { return size() > MAX_PLAYERS_TRACKED; }
    };
    private static final PerfProbe.Section PROBE = PerfProbe.section("s.realm");

    public static void register(IEventBus game) {
        game.addListener(RealmService::onServerTick);
        game.addListener(RealmService::onLogout);
        game.addListener(RealmService::onDeath);
        game.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) -> {                    // 5.50.0: a wet attacker's hit on the Witch Queen (water magic counter)
            if (e.getEntity() instanceof LabyrinthGuardianEntity q && q.getTags().contains(BOSS_TAG) && e.getSource().getEntity() instanceof ServerPlayer by)
                com.newuniverse.nusmp.realm.fight.WitchQueenFight.onHit(q, by);
        });
        game.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.realm.game.TempleGame::onDeath);   // 5.44.0: a fallen player is saved before anything else sees the death
        game.addListener(com.newuniverse.nusmp.realm.game.TempleGame::onDrops);
        game.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> com.newuniverse.nusmp.realm.game.TempleGame.clear());
        game.addListener(RealmBuildQueue::onTick);
        game.addListener(RealmBuildQueue::onStop);
    }

    public static ResourceKey<Level> key(Realm r) { return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, r.id())); }

    /** The realm whose dimension this level is, or null. */
    public static Realm realmOf(Level level) {
        if (level == null) return null;
        for (Realm r : Realm.values()) if (level.dimension().equals(key(r))) return r;
        return null;
    }

    // ---------------------------------------------------------------- the second
    static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 0) return;
        long t0 = PerfProbe.begin();
        try {
            second(server);
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] The realm gates skipped a second: {}", ex.toString());
        } finally {
            PerfProbe.end(PROBE, t0);
        }
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        UUID id = e.getEntity().getUUID();
        LAST_ATTEMPT.remove(id);
        CROSSED.remove(id);
        com.newuniverse.nusmp.realm.game.TempleGame.onLogout(id);
    }

    private static void second(MinecraftServer server) {
        if (!RealmConfig.get(RealmConfig.ENABLED)) return;
        ServerLevel ow = server.overworld();
        long now = ow.getGameTime();
        RealmData d = RealmData.get(server);
        if (d.tears.removeIf(t -> !RealmRules.alive(now, t.expires()))) d.setDirty();
        if (!d.tears.isEmpty()) tears(ow, d, now);
        if (RealmConfig.get(RealmConfig.TEARS)) attempts(ow, d, now);
        for (Realm r : Realm.values()) {
            ServerLevel lvl = server.getLevel(key(r));
            if (lvl == null || lvl.players().isEmpty()) continue;
            inside(server, lvl, r, d, now);
        }
    }

    // ---------------------------------------------------------------- tears
    private static void tears(ServerLevel ow, RealmData d, long now) {
        double hint2 = (double) RealmRules.HINT_RADIUS * RealmRules.HINT_RADIUS;
        List<ServerPlayer> players = new ArrayList<>(ow.players());   // a copy: enter() teleports a player out of the Overworld mid-loop (ConcurrentModificationException in the 5.98 server log)
        java.util.Map<ServerPlayer, List<RealmTearNet.Entry>> sightOf = new java.util.HashMap<>();
        for (RealmData.Tear t : new ArrayList<>(d.tears)) {
            Realm r = Realm.byId(t.realm());
            if (r == null) continue;
            boolean seen = false;
            for (ServerPlayer p : players) {
                if (!p.isSpectator() && p.isAlive()) {   // 5.76.0: the rift is drawn by the client; collect this tear for each player within sight
                    double sx = p.getX() - t.x(), sz = p.getZ() - t.z();
                    if (sx * sx + sz * sz <= SIGHT2) sightOf.computeIfAbsent(p, k -> new ArrayList<>()).add(new RealmTearNet.Entry(r.ordinal(), (float) t.x(), (float) t.y(), (float) t.z(), t.gate(), (int) Math.max(0, t.expires() - now)));
                }
                if (p.isSpectator() || !p.isAlive()) continue;
                double dx = p.getX() - t.x(), dz = p.getZ() - t.z(), dy = p.getY() - t.y();
                double h2 = dx * dx + dz * dz;
                if (h2 <= hint2) seen = true;
                if (h2 <= RealmRules.ENTER_RADIUS * RealmRules.ENTER_RADIUS && Math.abs(dy) <= 2.5 && ready(p, now)) enter(p, r);
            }
            if (seen) burst(ow, t, r);
        }
        sightOf.forEach(RealmTearNet::send);
    }

    private static final double SIGHT2 = 80.0 * 80.0;

    private static boolean ready(ServerPlayer p, long now) {
        Long at = CROSSED.get(p.getUUID());
        return at == null || now - at >= RealmRules.ENTER_COOLDOWN;
    }

    private static ParticleOptions style(Realm r) { return r == Realm.WITCHES ? Fx.options(FxThemes.WORLD, FxOld.WITCH) : Fx.options(FxThemes.WORLD, FxOld.BUBBLE_COLUMN_UP); }

    private static void burst(ServerLevel level, RealmData.Tear t, Realm r) {
        Fx.spray(level, FxThemes.WORLD, FxOld.PORTAL, t.x(), t.y() + 0.6, t.z(), 14, 0.4, 0.8, 0.4, 0.4);
        level.sendParticles(style(r), t.x(), t.y() + 0.3, t.z(), 6, 0.3, 0.5, 0.3, 0.05);
        if (t.gate()) Fx.spray(level, FxThemes.WORLD, FxOld.END_ROD, t.x(), t.y() + 1.0, t.z(), 3, 0.25, 0.6, 0.25, 0.02);
    }

    private static void attempts(ServerLevel ow, RealmData d, long now) {
        double chance = RealmConfig.get(RealmConfig.TEAR_CHANCE);
        for (ServerPlayer p : new ArrayList<>(ow.players())) {
            if (p.isSpectator() || !p.isAlive()) continue;
            long last = LAST_ATTEMPT.computeIfAbsent(p.getUUID(), k -> now - RealmRules.ATTEMPT_EVERY / 2);
            if (now - last < RealmConfig.get(RealmConfig.TEAR_ROLL_MINUTES) * 1200L) continue;      // 6.1.0: the gap is a setting (30 min by default)
            LAST_ATTEMPT.put(p.getUUID(), now);
            var biome = ow.getBiome(p.blockPosition());
            Realm r = RealmRules.realmFor((RealmConfig.get(RealmConfig.WITCH_BIOMES_ONLY) ? (biome.is(net.minecraft.world.level.biome.Biomes.DARK_FOREST) || biome.is(net.minecraft.world.level.biome.Biomes.SWAMP) || biome.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)) : biome.is(BiomeTags.IS_FOREST)), (RealmConfig.get(RealmConfig.SEA_DEEP_ONLY) ? biome.is(BiomeTags.IS_DEEP_OCEAN) : biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)), p.getRandom().nextDouble());
            if (r == null) continue;
            int nearby = 0;
            double sp2 = (double) RealmConfig.get(RealmConfig.TEAR_SPACING) * RealmConfig.get(RealmConfig.TEAR_SPACING);      // 6.1.0: far apart (300 blocks by default)
            for (RealmData.Tear t : d.tears) {
                double dx = p.getX() - t.x(), dz = p.getZ() - t.z();
                if (dx * dx + dz * dz <= sp2) nearby++;
            }
            if (!RealmRules.opens(p.getRandom().nextDouble(), chance, d.tears.size(), nearby, RealmConfig.get(RealmConfig.MAX_TEARS_NOW))) continue;
            double ang = p.getRandom().nextDouble() * Math.PI * 2, dist = RealmRules.NEAR_MIN + p.getRandom().nextDouble() * (RealmRules.NEAR_MAX - RealmRules.NEAR_MIN);
            int x = (int) Math.floor(p.getX() + Math.cos(ang) * dist), z = (int) Math.floor(p.getZ() + Math.sin(ang) * dist);
            if (!ow.hasChunkAt(new BlockPos(x, p.getBlockY(), z))) continue;
            int y = ow.getHeight(r == Realm.SEA ? Heightmap.Types.MOTION_BLOCKING : Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            open(ow, d, r, x + 0.5, y + 1.2, z + 0.5, now, false);
            p.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.realm.tear." + r.id(), r == Realm.WITCHES
                    ? "The air thins nearby and smells of herbs and smoke. A tear has opened toward the Witches' Forest."
                    : "The sea goes quiet nearby. A tear has opened toward something sunken.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            ow.playSound(null, BlockPos.containing(x, y, z), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.AMBIENT, 1.2f, 0.6f);
        }
    }

    /** Opens a tear (or a gate) in the Overworld. Returns false when the server already has {@link RealmRules#MAX_TEARS}. */
    public static boolean open(ServerLevel ow, RealmData d, Realm r, double x, double y, double z, long now, boolean gate) {
        if (d.tears.size() >= RealmRules.MAX_TEARS) return false;
        d.tears.add(new RealmData.Tear(r.id(), RealmRules.expiry(now, gate), x, y, z, gate));
        d.setDirty();
        return true;
    }

    /** A Gate Sigil was used on a complete ring: opens the gate above its centre. */
    public static boolean openGate(ServerPlayer p, Realm r, BlockPos centre) {
        if (!RealmConfig.get(RealmConfig.ENABLED)) {
            p.displayClientMessage(Component.literal("The realm gates are switched off on this server.").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ServerLevel ow = p.server.overworld();
        if (p.level() != ow) {
            p.displayClientMessage(Component.literal("A gate can only be opened in the Overworld.").withStyle(ChatFormatting.RED), true);
            return false;
        }
        RealmData d = RealmData.get(p.server);
        if (!open(ow, d, r, centre.getX() + 0.5, centre.getY() + 1.1, centre.getZ() + 0.5, ow.getGameTime(), true)) {
            p.displayClientMessage(Component.literal("The world holds too many tears right now. Try again in a few minutes.").withStyle(ChatFormatting.RED), true);
            return false;
        }
        Fx.spray(ow, FxThemes.WORLD, FxOld.PORTAL, centre.getX() + 0.5, centre.getY() + 1.5, centre.getZ() + 0.5, 60, 0.8, 1.2, 0.8, 0.6);
        ow.playSound(null, centre, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.5f, 1.3f);
        p.displayClientMessage(Component.literal("The ring answers. A gate to " + r.title() + " is open for ten minutes.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
        NusmpEvents.fire(p, "realm.gate", r.id());
        return true;
    }

    // ---------------------------------------------------------------- travel
    /** The night of the full moon (Overworld rules: moon phase 0 and the night half of the day); other dimensions use their own clock. */
    static boolean fullMoonNight(ServerLevel l) { long t = l.getDayTime() % 24000L; return l.getMoonPhase() == 0 && t >= 13000L && t <= 23000L; }

    /** Carries a player into a realm (building it first, once). Returns false when it could not be done. */
    public static boolean enter(ServerPlayer p, Realm r) { return enter(p, r, false); }

    /** {@code bypassEp}: an operator's command ignores the EP gate. */
    public static boolean enter(ServerPlayer p, Realm r, boolean bypassEp) {
        MinecraftServer server = p.server;
        double need = r == Realm.WITCHES ? RealmConfig.get(RealmConfig.WITCHES_EP) : RealmConfig.get(RealmConfig.SEA_EP);
        if (!bypassEp && !p.isCreative() && !RealmRules.epOk(com.newuniverse.nusmp.avatar.TensuraBridge.ep(p), need, RealmConfig.get(RealmConfig.EP_GATE))) {
            p.displayClientMessage(Component.literal(r.title() + " will not open for you yet. It asks for " + String.format(java.util.Locale.ROOT, "%,.0f", need) + " EP.").withStyle(ChatFormatting.RED), false);
            CROSSED.put(p.getUUID(), p.serverLevel().getGameTime());   // no message every second while standing in the tear
            return false;
        }
        if (r == Realm.SEA && !bypassEp && !p.isCreative() && RealmConfig.get(RealmConfig.SEA_FULL_MOON) && !fullMoonNight(p.serverLevel())) {   // 5.49.0
            p.displayClientMessage(Component.literal("The currents are too strong. Wait for a full-moon night.").withStyle(ChatFormatting.AQUA), true);
            CROSSED.put(p.getUUID(), p.serverLevel().getGameTime());
            return false;
        }
        ServerLevel to = server.getLevel(key(r));
        if (to == null) {
            p.displayClientMessage(Component.literal("The way to " + r.title() + " is closed: its dimension is not loaded.").withStyle(ChatFormatting.RED), false);
            return false;
        }
        RealmData d = RealmData.get(server);
        RealmBuilder.ensureBuilt(to, r, d);
        RealmBuildQueue.request(to, r, d);
        RealmData.State s = d.state(r.id());
        Plan plan = RealmBuilder.plan(r);
        if (realmOf(p.level()) == null) {
            CompoundTag back = new CompoundTag();
            back.putString("dim", p.level().dimension().location().toString());
            back.putDouble("x", p.getX());
            back.putDouble("y", p.getY());
            back.putDouble("z", p.getZ());
            p.getPersistentData().put(BACK, back);
        }
        CROSSED.put(p.getUUID(), p.serverLevel().getGameTime());
        p.teleportTo(to, s.ox + plan.arrival().x() + 0.5, s.oy + plan.arrival().y(), s.oz + plan.arrival().z() + 0.5, p.getYRot(), 0f);
        CROSSED.put(p.getUUID(), to.getGameTime());
        if (r == Realm.SEA) p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, RealmRules.BREATH_TICKS, 0, true, false));
        ensureBoss(to, r, d, true);
        p.displayClientMessage(Component.literal(r.title()).withStyle(ChatFormatting.GOLD), true);
        NusmpEvents.fire(p, "realm.enter", r.id());
        return true;
    }

    /** Carries a player home: where they came from, or the Overworld's spawn. */
    public static void leave(ServerPlayer p) {
        MinecraftServer server = p.server;
        CompoundTag back = p.getPersistentData().getCompound(BACK);
        ServerLevel to = null;
        double x, y, z;
        if (!back.isEmpty()) {
            to = server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(back.getString("dim"))));
            x = back.getDouble("x");
            y = back.getDouble("y");
            z = back.getDouble("z");
        } else {
            x = y = z = 0;
        }
        if (to == null) {
            to = server.overworld();
            BlockPos sp = to.getSharedSpawnPos();
            x = sp.getX() + 0.5;
            y = sp.getY();
            z = sp.getZ() + 0.5;
        }
        p.getPersistentData().remove(BACK);
        CROSSED.put(p.getUUID(), to.getGameTime());
        p.teleportTo(to, x, y, z, p.getYRot(), 0f);
        p.displayClientMessage(Component.literal("You step back through the tear.").withStyle(ChatFormatting.GRAY), true);
    }

    // ---------------------------------------------------------------- inside a realm
    private static void inside(MinecraftServer server, ServerLevel lvl, Realm r, RealmData d, long now) {
        RealmData.State s = d.state(r.id());
        if (!s.built) return;
        Plan plan = RealmBuilder.plan(r);
        double hx = s.ox + plan.home().x() + 0.5, hy = s.oy + plan.home().y(), hz = s.oz + plan.home().z() + 0.5;
        Fx.spray(lvl, FxThemes.WORLD, FxOld.PORTAL, hx, hy + 0.6, hz, 10, 0.4, 0.7, 0.4, 0.3);
        List<ServerPlayer> here = new ArrayList<>(lvl.players());
        for (ServerPlayer p : here) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (r == Realm.SEA) p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, RealmRules.BREATH_TICKS, 0, true, false));
            double dx = p.getX() - hx, dz = p.getZ() - hz, dy = p.getY() - hy;
            if (dx * dx + dz * dz <= RealmRules.ENTER_RADIUS * RealmRules.ENTER_RADIUS && Math.abs(dy) <= 2.5 && ready(p, lvl.getGameTime())) leave(p);
        }
        if (server.getTickCount() % 100 == 0) ensureBoss(lvl, r, d, false);
        if (r == Realm.WITCHES && server.getTickCount() % 200 == 0 && !here.isEmpty()) com.newuniverse.nusmp.realm.village.WitchVillage.ensure(lvl, s.ox, s.oy, s.oz);
        if (r == Realm.SEA && server.getTickCount() % 200 == 0 && !here.isEmpty()) com.newuniverse.nusmp.realm.village.SeabedTemple.ensure(lvl, s.ox, s.oy, s.oz);
        LabyrinthGuardianEntity queen = r == Realm.WITCHES ? liveGuardian(lvl, s, plan) : null;
        if (queen != null) {
            PocketBossMoves.tick(lvl, queen, here, lvl.getGameTime(), 0x57A1C0DEL);
            if (RealmConfig.get(RealmConfig.WITCH_FIGHT)) com.newuniverse.nusmp.realm.fight.WitchQueenFight.tick(lvl, queen, here, lvl.getGameTime());   // 5.44.0
        }
        if (r == Realm.SEA && RealmConfig.get(RealmConfig.TEMPLE_GAME)) com.newuniverse.nusmp.realm.game.TempleGame.second(server, lvl, s.ox, s.oy, s.oz);   // 5.44.0
    }

    private static AABB lair(RealmData.State s, Plan plan) {
        return new AABB(s.ox + plan.boss().x() - 30, s.oy - 10, s.oz + plan.boss().z() - 30, s.ox + plan.boss().x() + 30, s.oy + 30, s.oz + plan.boss().z() + 30);
    }

    private static LabyrinthGuardianEntity liveGuardian(ServerLevel lvl, RealmData.State s, Plan plan) {
        List<LabyrinthGuardianEntity> l = lvl.getEntitiesOfClass(LabyrinthGuardianEntity.class, lair(s, plan), g -> g.isAlive() && g.getTags().contains(BOSS_TAG));
        return l.isEmpty() ? null : l.get(0);
    }

    private static boolean bossStands(ServerLevel lvl, RealmData.State s, Plan plan) {
        return !lvl.getEntitiesOfClass(LivingEntity.class, lair(s, plan), e -> e.isAlive() && e.getTags().contains(BOSS_TAG)).isEmpty();
    }

    /** Puts the realm's boss in its lair when there is none and it is time. {@code firstTime}: also when it never fell. */
    static void ensureBoss(ServerLevel lvl, Realm r, RealmData d, boolean firstTime) {
        RealmData.State s = d.state(r.id());
        if (!s.built || lvl.players().isEmpty()) return;
        Plan plan = RealmBuilder.plan(r);
        long respawn = RealmConfig.get(RealmConfig.BOSS_RESPAWN_MINUTES) * 1200L;
        if (s.bossFellAt >= 0 && lvl.getGameTime() - s.bossFellAt < respawn) return;
        BlockPos at = new BlockPos(s.ox + plan.boss().x(), s.oy + plan.boss().y(), s.oz + plan.boss().z());
        if (!lvl.isLoaded(at) || bossStands(lvl, s, plan)) return;
        boolean ok = r == Realm.SEA ? spawnCharybdis(lvl, at) : spawnQueen(lvl, at);
        if (ok) {
            s.bossFellAt = -1;
            d.setDirty();
        }
    }

    private static boolean spawnCharybdis(ServerLevel lvl, BlockPos at) {
        var made = ExistingBossSpawner.make(lvl, ExistingBosses.CHARYBDIS_SPAWN, new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5), 0f, true);
        if (made.boss() == null) return false;
        made.boss().addTag(BOSS_TAG);
        made.boss().setPersistenceRequired();
        return true;
    }

    private static boolean spawnQueen(ServerLevel lvl, BlockPos at) {
        DndProfile prof = PocketDefs.bossProfile("witch_queen");
        if (prof == null) return false;
        PocketBossExtra ex = PocketDefs.bossExtra("witch_queen");
        LabyrinthGuardianEntity g = LabyrinthGuardianEntity.create(lvl, at, null, null);
        if (g == null) return false;
        g.configure(-1, PocketRules.bossThreat(80), RegionTheme.fromId("feywild_grove"), at);
        PocketBossBridge.apply(g, prof, ex.damage(), ex.scale());
        g.addTag(BOSS_TAG);
        g.setPersistenceRequired();
        if (!lvl.addFreshEntity(g)) return false;
        for (ServerPlayer p : lvl.players()) p.displayClientMessage(Component.literal(ex.intro().isEmpty() ? "The Witch Queen turns on her throne." : ex.intro()).withStyle(ChatFormatting.ITALIC, ChatFormatting.LIGHT_PURPLE), false);
        return true;
    }

    // ---------------------------------------------------------------- the boss falls
    static void onDeath(LivingDeathEvent e) {
        Entity en = e.getEntity();
        if (en.level().isClientSide || !(en.level() instanceof ServerLevel lvl) || !en.getTags().contains(BOSS_TAG)) return;
        Realm r = realmOf(lvl);
        if (r == null) return;
        RealmData d = RealmData.get(lvl.getServer());
        d.state(r.id()).bossFellAt = lvl.getGameTime();
        d.setDirty();
        String name = r == Realm.WITCHES ? "witch_queen" : "charybdis_spawn";
        en.spawnAtLocation(new net.minecraft.world.item.ItemStack(r == Realm.WITCHES ? RealmItems.MAGIC_ROOM_KEY.get() : RealmItems.TIDE_GATE_SIGIL.get()));   // 5.34.0: each realm boss pays its own keepsake
        for (ServerPlayer p : lvl.players()) {
            if (p.distanceToSqr(en) > 128.0 * 128.0) continue;
            NusmpEvents.futureBoss(p, r.arc(), r.boss());
            NusmpEvents.fire(p, "realm.boss", name);
            p.displayClientMessage(Component.literal(r == Realm.WITCHES ? "The Witch Queen falls. The forest exhales." : "The tide-thing sinks. The temple goes still.").withStyle(ChatFormatting.GOLD), false);
        }
        if (r == Realm.WITCHES) com.newuniverse.nusmp.thread.RougeUnlock.queenFell(lvl.getServer(), com.newuniverse.nusmp.realm.fight.WitchQueenFight.takeFighters(en.getUUID()));      // Rouge may choose one of those who beat her
    }
}
