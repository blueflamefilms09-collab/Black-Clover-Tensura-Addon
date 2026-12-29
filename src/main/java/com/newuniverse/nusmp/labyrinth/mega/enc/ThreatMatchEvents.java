package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.party.PartyConfig;
import com.newuniverse.nusmp.labyrinth.mega.party.PartyService;
import com.newuniverse.nusmp.skill.SummonerSkill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Why: puts {@link ThreatMatch} into the fight, on the one event every hit passes. A hit BY a player (or their summon) on a dungeon monster is divided by the match of that player's party; a hit OF a
 * dungeon monster on a player is multiplied by the match of THAT player alone, so a weak friend of a strong player is hit as before. The monster's health bar is not raised on purpose: several rules
 * of the mod read a maximum health of 300 or more as "this is a boss", and a raised bar would also punish a weaker stranger who hits the same monster. Bosses, wandering bosses and servants are never
 * matched ({@link DepthMobs#eligible}). It must be registered BEFORE {@link DungeonHitCap}, which has the last word on what a player can lose to one hit.
 * Cost: per hit in the Mega-Dungeon a few logarithms and at most one map read; a party's power is worked out at most once a second per attacking player (at most {@link #MAX_MEMBERS} members); no tick
 * handler, no packet, no entity. State is keyed by player UUID and dropped at logout and server stop.
 */
public final class ThreatMatchEvents {
    private ThreatMatchEvents() {}

    static final int MAX_MEMBERS = 8, CACHE_TICKS = 20;

    /** A party's power as last worked out for one of its players, and the mind level of the floor where it would be a fair fight. */
    private record Group(int tick, double power, int fairMind) {}

    private static final Map<UUID, Group> GROUPS = new HashMap<>();

    static boolean on(Level level) { return DepthConfig.get(DepthConfig.THREAT_MATCH) && NUGameRules.threatMatch(level); }

    static ThreatMatch.Params params() {
        boolean lateOn = true;
        double base = ThreatMatch.Params.DEFAULTS.lateBaseline(), cap = ThreatMatch.Params.DEFAULTS.lateCap();
        try { lateOn = NUConfig.LATE_GAME_SCALING.get(); base = NUConfig.LATE_GAME_BASELINE.get(); cap = NUConfig.LATE_GAME_CAP.get(); } catch (IllegalStateException notLoaded) {}
        return new ThreatMatch.Params(DepthConfig.get(DepthConfig.MATCH_SHARE), DepthConfig.get(DepthConfig.MATCH_HEALTH_CAP), DepthConfig.get(DepthConfig.MATCH_DAMAGE_SHARE),
                DepthConfig.get(DepthConfig.MATCH_DAMAGE_CAP), DepthConfig.get(DepthConfig.MATCH_DROP_SHARE), DepthConfig.get(DepthConfig.MATCH_GUARD_EP), DepthConfig.get(DepthConfig.MATCH_EP_PER_FLOOR),
                lateOn, base, cap);
    }

    static double power(ServerPlayer p, ThreatMatch.Params m) { return ThreatMatch.power(BalanceLog.ep(p), BalanceLog.magicule(p), m); }

    /** The party members who count: the player and their teammates who are alive and near them (the same radius as the shared loot). */
    static List<ServerPlayer> members(ServerPlayer p) {
        double r = PartyConfig.get(PartyConfig.SHARE_RADIUS), r2 = r * r;
        List<ServerPlayer> out = new ArrayList<>();
        out.add(p);
        for (ServerPlayer q : PartyService.questMembers(p)) {
            if (out.size() >= MAX_MEMBERS) break;
            if (q != p && q.isAlive() && !q.isSpectator() && q.distanceToSqr(p) <= r2) out.add(q);
        }
        return out;
    }

    private static Group group(ServerPlayer p, ThreatMatch.Params m) {
        int now = p.server.getTickCount();
        Group g = GROUPS.get(p.getUUID());
        if (g != null && now - g.tick() < CACHE_TICKS) return g;
        double best = 0, sum = 0;
        List<ServerPlayer> team = members(p);
        for (ServerPlayer q : team) {
            double w = power(q, m);
            best = Math.max(best, w);
            sum += w;
        }
        double power = ThreatMatch.party(best, sum / team.size());
        int mind = DepthRules.mind(ThreatMatch.fairFloor(power, m), DepthRules.parseThresholds(DepthConfig.get(DepthConfig.MIND_FLOORS)));
        g = new Group(now, power, mind);
        GROUPS.put(p.getUUID(), g);
        return g;
    }

    /** The player a hit belongs to: the attacker, or the online owner of the pet, summon or follower that struck; null for anything else. */
    static ServerPlayer playerOf(Entity by, ServerLevel level) {
        if (by instanceof ServerPlayer p) return p;
        if (by == null) return null;
        UUID owner = by instanceof OwnableEntity o ? o.getOwnerUUID() : null;
        if (owner == null) {
            CompoundTag d = by.getPersistentData();
            owner = d.hasUUID(SummonerSkill.OWNER_KEY) ? d.getUUID(SummonerSkill.OWNER_KEY) : d.hasUUID("nusmp_relic_owner") ? d.getUUID("nusmp_relic_owner") : null;
        }
        return owner != null && level.getPlayerByUUID(owner) instanceof ServerPlayer sp ? sp : null;
    }

    // ================================================================ the fight
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getAmount() > 0f) || !(e.getEntity().level() instanceof ServerLevel level) || !Labyrinth.inMega(level) || !on(level)) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (e.getEntity() instanceof ServerPlayer p) {
            if (!(e.getSource().getEntity() instanceof Mob mob) || !DepthMobs.eligible(mob)) return;
            int floor = DepthDrops.floorOf(level, mob);
            if (floor == 0) return;
            ThreatMatch.Params m = params();
            e.setAmount((float) (e.getAmount() * ThreatMatch.damage(ThreatMatch.ratio(power(p, m), floor, m), m)));
        } else if (e.getEntity() instanceof Mob mob) {
            ServerPlayer by = playerOf(e.getSource().getEntity(), level);
            if (by == null || !DepthMobs.eligible(mob)) return;
            int floor = DepthDrops.floorOf(level, mob);
            if (floor == 0) return;
            ThreatMatch.Params m = params();
            Group g = group(by, m);
            double health = ThreatMatch.health(ThreatMatch.ratio(g.power(), floor, m), m);
            if (health <= 1.0) return;
            e.setAmount((float) (e.getAmount() / health));
            if (DepthConfig.get(DepthConfig.ENABLED) && DepthConfig.get(DepthConfig.SMARTS)) raiseMind(mob, g.fairMind());
        }
    }

    /** Gives the monster the better mind of a matched floor; it never loses one. Not saved: a monster whose chunk reloads gets it again at the next hit. */
    static void raiseMind(Mob mob, int fairMind) {
        int own = mob.getPersistentData().getInt(DepthMobs.MIND_KEY), want = ThreatMatch.mind(own, fairMind);
        if (want <= own) return;
        DepthMind had = GoalAccess.find(mob, DepthMind.class);
        if (had != null) had.raise(want); else GoalAccess.add(mob, 2, new DepthMind(mob, want));
    }

    /** The extra loot rolls of a kill by this player's party on this floor (0 when unmatched or off). */
    static int extraRolls(ServerPlayer killer, int floor, double r) {
        if (!on(killer.level())) return 0;
        ThreatMatch.Params m = params();
        return ThreatMatch.extraRolls(ThreatMatch.health(ThreatMatch.ratio(group(killer, m).power(), floor, m), m), m, r);
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { GROUPS.remove(e.getEntity().getUUID()); }

    public static void onServerStopped(ServerStoppedEvent e) { GROUPS.clear(); }

    // ================================================================ the floor report and the admin command
    /** What the floor report shows: the recommended EP (0 = Threat Match is off), and the player's match as hundredths (100 = unmatched). */
    public record Shown(int recommendedEp, int healthTimes100, int damageTimes100) {
        public static final Shown OFF = new Shown(0, 100, 100);
    }

    public static Shown shown(ServerPlayer p, int floor) {
        if (floor == 0 || !on(p.level())) return Shown.OFF;
        ThreatMatch.Params m = params();
        return new Shown((int) Math.min(Integer.MAX_VALUE, Math.round(ThreatMatch.recommendedEp(floor, m))),
                (int) Math.round(100 * ThreatMatch.health(ThreatMatch.ratio(group(p, m).power(), floor, m), m)),
                (int) Math.round(100 * ThreatMatch.damage(ThreatMatch.ratio(power(p, m), floor, m), m)));
    }

    /** {@code /multiverse mega balance threat}: every number behind the match of one player on one floor. */
    static List<String> describe(ServerPlayer p, int floor) {
        ThreatMatch.Params m = params();
        double own = power(p, m);
        Group g = group(p, m);
        double health = ThreatMatch.health(ThreatMatch.ratio(g.power(), floor, m), m);
        List<String> out = new ArrayList<>();
        if (!on(p.level())) out.add("Threat Match is OFF (threatMatch.enabled, or the game rule animeMultiverseThreatMatch): the numbers below are what it would do.");
        out.add(String.format(Locale.ROOT, "%s: %,.0f EP, %,.0f max magicule = power %.2f; party of %d = power %.2f", p.getGameProfile().getName(), BalanceLog.ep(p), BalanceLog.magicule(p), own, members(p).size(), g.power()));
        out.add(String.format(Locale.ROOT, "Floor %d: made for %,.0f EP, expects power %.2f (nobody at or below %,.0f EP is ever matched)", floor, ThreatMatch.recommendedEp(floor, m), ThreatMatch.reference(floor, m), m.guardEp()));
        out.add(String.format(Locale.ROOT, "Monsters last x%.2f, hit this player x%.2f, give %.2f more loot rolls, mind up to +%d", health, ThreatMatch.damage(ThreatMatch.ratio(own, floor, m), m),
                m.dropShare() * (health - 1), health > 1 ? ThreatMatch.MIND_LEAD : 0));
        return out;
    }

    // ================================================================ self-test
    static void registerSelfTest() { SelfTests.register("enc.threat_match", ThreatMatchEvents::selfTest); }

    /** The promise (20,000 EP is unmatched on every floor), one row of the table, and a real monster that gets a better mind once and keeps it. */
    private static SelfTests.Result selfTest(MinecraftServer server) {
        ThreatMatch.Params d = ThreatMatch.Params.DEFAULTS;
        double weak = ThreatMatch.power(20_000, 20_000, d), strong = ThreatMatch.power(1_000_000, 1_000_000, d);
        for (int f = 1; f <= 1000; f++) if (ThreatMatch.health(ThreatMatch.ratio(weak, f, d), d) != 1.0 || ThreatMatch.damage(ThreatMatch.ratio(weak, -f, d), d) != 1.0) return SelfTests.Result.fail("20,000 EP is matched on floor " + f);
        double h = ThreatMatch.health(ThreatMatch.ratio(strong, 10, d), d);
        if (Math.abs(h - 3.86) > 0.02) return SelfTests.Result.fail("1M EP on floor 10 gives x" + h + ", the plan says x3.86");
        Zombie z = EntityType.ZOMBIE.create(server.overworld());
        if (z == null) return SelfTests.Result.fail("could not make a zombie");
        DepthMobs.apply(z, 1);
        raiseMind(z, DepthRules.MAX_MIND);
        raiseMind(z, 1);
        DepthMind mind = GoalAccess.find(z, DepthMind.class);
        if (mind == null || mind.level() != ThreatMatch.MIND_LEAD) return SelfTests.Result.fail("the mind of a matched monster is " + (mind == null ? "missing" : mind.level()) + ", not " + ThreatMatch.MIND_LEAD);
        return SelfTests.Result.ok("20k EP unmatched on 1000 floors; 1M EP on floor 10 x" + String.format(Locale.ROOT, "%.2f", h) + "; mind +" + ThreatMatch.MIND_LEAD);
    }
}
