package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.labyrinth.mega.FloorMap;
import com.newuniverse.nusmp.labyrinth.mega.foundry.FoundryScaling;
import com.newuniverse.nusmp.labyrinth.mega.guard.GuardianScaling;

/**
 * Why: the owner's dungeon research (docs/owner/handoff/dungeon_difficulty_research.md) says every tuning step is a guess until we can print the expected fight for a given EP and floor.
 * This composes the dungeon's OWN rules (Foundry base, depth strength, Dungeon Master threat scaling, the health buffer, the Guardian formula, the boss damage-per-second cap) and the
 * player's own damage rule (BalanceLaw's EP scale and LateGameScaling), so the numbers move when those rules move. Pure: every setting comes in through {@link Params}.
 * The monster is an AVERAGE Foundry monster (archetype multipliers 1) spawned by the Dungeon Master; real monsters differ by type.
 */
public final class BalanceExpect {
    private BalanceExpect() {}

    /** A 20-damage skill, fully mastered (BalanceLaw's {@code 0.85 + 0.3 * mastery} at mastery 1). */
    public static final double SAMPLE_RAW = 20.0, MASTERED = 1.15;

    public record Params(double ease, double shareScaled, double strengthScale, double hpScale, double dmHealthPerLevel, double dmDamagePerLevel,
                         double guardBase, double guardHealthPer, double guardDamagePer, double dpsCap, double hitCapShare,
                         boolean lateOn, double lateBaseline, double lateCap) {
        /** The shipped defaults of every setting above. */
        public static final Params DEFAULTS = new Params(0.5, 0.5, 1.0, 2.5, 0.06, 0.04, GuardianScaling.BASE_HEALTH, GuardianScaling.HEALTH_PER_THREAT,
                GuardianScaling.DAMAGE_PER_THREAT, 0.06, 0.30, true, 10_000.0, 6.0);
    }

    public record Fight(int floor, double epScale, double late, double power, double skillHit, double mobHealth, double mobHit, int hitsToKill,
                        double bossHealth, double bossHit, double bossShortestSeconds) {}

    /** BalanceLaw.epScale from a number (the live one reads the entity). */
    public static double epScale(double ep) { return Math.min(12, 1 + Math.max(0, Math.log10(Math.max(1, ep)) - 3) * 2.5); }

    /** LateGameScaling.factor with the given settings. */
    public static double late(double maxMagicule, Params p) {
        return com.newuniverse.nusmp.balance.LateGameScaling.factor(p.lateOn(), maxMagicule, p.lateBaseline(), p.lateCap());
    }

    public static Fight expect(double ep, double maxMagicule, int floor, Params p) {
        int f = Math.max(1, Math.abs(floor));
        int threat = FloorMap.threat(f);
        int tier = FoundryScaling.tierOf(f);
        double prog = FoundryScaling.progress(f);
        double baseHp = Math.min(FoundryScaling.MAX_HEALTH, FoundryScaling.HEALTH[tier - 1] * (1.0 + FoundryScaling.HEALTH_GROWTH * prog));
        double baseHit = Math.min(FoundryScaling.MAX_DAMAGE, FoundryScaling.DAMAGE[tier - 1] * (1.0 + FoundryScaling.DAMAGE_GROWTH * prog));
        DepthRules.Strength s = DepthRules.strength(DepthRules.depthOf(f)).times(p.strengthScale() * p.ease() * p.shareScaled());
        double dmH = 1.0 + p.ease() * ThreatScale.amount(threat, p.dmHealthPerLevel());
        double dmD = 1.0 + p.ease() * ThreatScale.amount(threat, p.dmDamagePerLevel());
        double mobHp = baseHp * (1.0 + s.health()) * dmH * p.hpScale();
        double mobHit = baseHit * (1.0 + s.damage()) * dmD;

        double eps = epScale(ep), lg = late(maxMagicule, p), power = eps * lg;
        double skill = SAMPLE_RAW * power * MASTERED;
        int hits = (int) Math.ceil(mobHp / Math.max(0.001, skill));

        double bossHp = GuardianScaling.rawHealth(p.guardBase(), p.guardHealthPer(), threat);
        double bossHit = GuardianScaling.attackDamage(p.guardDamagePer(), threat);
        double shortest = p.dpsCap() > 0 ? 1.0 / p.dpsCap() : Double.POSITIVE_INFINITY;
        return new Fight(f, eps, lg, power, skill, mobHp, mobHit, hits, bossHp, bossHit, shortest);
    }
}
