package com.newuniverse.nusmp.skill.rules;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the pack's power numbers ({@link SummonerPowerRules}) have to reach the creatures that really fight. This class holds the pure parts of that connection, so they are unit-tested
 * without Minecraft: which card rank a creature fights with, the swarm share (the first six followers on one target hit in full, the rest at 35 %), the per-second budget a player takes from
 * a whole army (40 % of max health), and the health plan (the attribute is capped at Minecraft's limit, the rest becomes damage reduction, at most 80 %).
 * Cost (rule 11): a hit does one map lookup; the swarm table holds at most {@link Swarm#MAX_ENTRIES} targets and is pruned when it is full, so it can never grow without limit.
 */
public final class SummonerFightRules {
    private SummonerFightRules() {}

    /** Card rank (0 = H ... 8 = S, file 2 of the pack) of each Hell Mode creature, indexed by {@link SummonSpecies#ordinal()}. Hayate, Rocanel, Hatch, Tsubame, Solarin, Okiyosan and Merus are Rank A; Cerorin, Mira, Genbu, Ellie and Dradra are Rank B. */
    private static final int[] SPECIES_RANK = {7, 6, 7, 6, 7, 7, 7, 6, 6, 7, 6, 7};

    public static int speciesRank(SummonSpecies s) {
        if (s == null) return 6;
        int c = com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(s.id);   // the 43 later creatures take their rank from the catalogue (pack file 2)
        if (c >= 0) return com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.RANK[c];
        int i = s.ordinal();
        return i < SPECIES_RANK.length ? SPECIES_RANK[i] : 6;
    }

    /** The rank a creature fights with: its own, but never above what the owner's tier and mastery open ({@link SummonerPowerRules#topRank}); the mastered Ultimate's Growth lifts every card to S. */
    public static int fightRank(int cardRank, Tier tier, double masteryFrac, boolean growth) {
        int r = Math.min(Math.max(0, Math.min(8, cardRank)), SummonerPowerRules.topRank(tier, masteryFrac));
        return SummonerPowerRules.grownRank(r, tier, growth);
    }

    /** Against a player, all followers together take at most this share of max health per second (pack file 3, point 3). */
    public static final double PLAYER_SHARE_PER_SECOND = 0.40;
    public static final int WINDOW_TICKS = 20;

    /** Vanilla's armour rule: the share of a hit that is left after {@code armor} and {@code toughness} (1 = no armour). */
    public static double armorFactor(double damage, double armor, double toughness) {
        if (!(damage > 0) || !(armor > 0)) return 1.0;
        double f = 2.0 + Math.max(0.0, toughness) / 4.0;
        double g = Math.max(armor * 0.2, Math.min(20.0, armor - damage / f));
        return Math.max(0.2, Math.min(1.0, 1.0 - g / 25.0));
    }

    /** The share of a hit that the Resistance effect leaves (amplifier 0 = 80 %, 4 or more = nothing); -1 = no effect. */
    public static double resistFactor(int amplifier) {
        return amplifier < 0 ? 1.0 : Math.max(0.0, 1.0 - 0.2 * (Math.min(amplifier, 9) + 1));
    }

    /** Largest factor a pierced hit is raised by (a foe that takes almost nothing cannot make the number run away). */
    public static final double MAX_PIERCE_SCALE = 20.0;

    /**
     * God steps ignore a share of the target's resistance and armour. {@code left} is the share of the hit that gets through (armour times Resistance), {@code pierce} 0..1 the share ignored.
     * The hit is scaled so that the share left becomes {@code left + (1 - left) * pierce}.
     */
    public static double pierceScale(double left, double pierce) {
        double p = Double.isFinite(pierce) ? Math.max(0.0, Math.min(1.0, pierce)) : 0.0;
        if (p <= 0.0 || !(left < 1.0)) return 1.0;
        if (left <= 0.01) return MAX_PIERCE_SCALE;
        return Math.max(1.0, Math.min(MAX_PIERCE_SCALE, (left + (1.0 - left) * p) / left));
    }

    /** Health the creature gets: {@code attribute} goes on the MAX_HEALTH attribute, {@code reduction} (0 to 0.8) is taken off every hit it receives. */
    public record HealthPlan(double attribute, double reduction) { }

    public static HealthPlan healthPlan(int rank, int cmd, double ownerScale, double todaysHealth) {
        double wanted = SummonerPowerRules.wantedHealth(Math.max(0, Math.min(8, rank)), cmd, ownerScale, todaysHealth);
        return new HealthPlan(SummonerPowerRules.attributeHealth(wanted), SummonerPowerRules.reduction(wanted));
    }

    /** What is left of a hit after the creature's damage reduction. */
    public static float mitigate(float amount, double reduction) {
        double r = Double.isFinite(reduction) ? Math.max(0.0, Math.min(SummonerPowerRules.MAX_REDUCTION, reduction)) : 0.0;
        return (float) (amount * (1.0 - r));
    }

    /**
     * Swarm and budget bookkeeping for the targets of followers, by target UUID (server side, one instance). A window opens with the first hit on a target and lasts {@link #WINDOW_TICKS};
     * inside it the n-th hit gets {@link SummonerPowerRules#swarmShare}, and the damage dealt is added up so a player is never taken for more than the budget.
     */
    public static final class Swarm {
        public static final int MAX_ENTRIES = 512;

        private static final class Slot { long start; int hits; double dealt; boolean shred; }

        private final Map<UUID, Slot> map = new HashMap<>();

        private Slot slot(UUID target, long tick) {
            Slot s = map.get(target);
            if (s == null || tick - s.start >= WINDOW_TICKS || tick < s.start) {
                if (s == null && map.size() >= MAX_ENTRIES) prune(tick);
                if (s == null) { s = new Slot(); map.put(target, s); }
                s.start = tick;
                s.hits = 0;
                s.dealt = 0.0;
                s.shred = false;
            }
            return s;
        }

        /** Share (1.0, then 0.35 for a Unique and 0.12 for the Ultimate) of the next hit on this target in the current window; counts the hit. */
        public double share(UUID target, long tick, Tier tier) {
            Slot s = slot(target, tick);
            return SummonerPowerRules.swarmShare(tier, s.hits++);
        }

        /** Damage that may still be dealt to the target in this window: {@code want} cut to the budget left (a budget of 0 or less means no limit). Counts what it lets through. */
        public double take(UUID target, long tick, double want, double budget) {
            Slot s = slot(target, tick);
            double allowed = budget > 0 ? Math.max(0.0, Math.min(want, budget - s.dealt)) : want;
            s.dealt += allowed;
            return allowed;
        }

        /** Crushing Presence: true for the first caller on this target in the current second, false for every other follower of the army. */
        public boolean claimShred(UUID target, long tick) {
            Slot s = slot(target, tick);
            if (s.shred) return false;
            s.shred = true;
            return true;
        }

        public int size() { return map.size(); }

        public void clear() { map.clear(); }

        private void prune(long tick) {
            for (Iterator<Map.Entry<UUID, Slot>> it = map.entrySet().iterator(); it.hasNext(); ) {
                Slot s = it.next().getValue();
                if (tick - s.start >= WINDOW_TICKS || tick < s.start) it.remove();
            }
            if (map.size() >= MAX_ENTRIES) map.clear();   // a flood of fresh targets in one second: forget them all, never grow
        }
    }
}
