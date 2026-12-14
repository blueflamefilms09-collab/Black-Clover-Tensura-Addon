package com.newuniverse.nusmp.devil;

import java.util.List;

/**
 * Why: the owner wants a double contract (a grimoire plus a devil) to be as viable as a Djinn: every devil gets its own M1 (the melee blow), and a devil strengthens the host's own grimoire magic.
 * Pure numbers, no game classes, so a unit test pins them. {@link #plan} is what one blow of a host does besides the plain hit; {@link #boost} is how much a devil lengthens and widens the host's spells;
 * {@link #spellShare} is the devil's own damage stacked on a spell hit. Every number is bounded: at most {@link #MAX_EXTRAS} other foes a blow, one blow a second (DevilRules.EFFECT_GAP).
 */
public final class DevilM1Rules {
    private DevilM1Rules() {}

    public static final int MAX_EXTRAS = 4;
    /** The most a devil adds to a spell's duration and radius (share of the base), at full power. */
    public static final double MAX_BOOST = 0.75;
    /** The most of a spell hit's damage that the devil's own type adds on top. */
    public static final double MAX_SPELL_SHARE = 0.5;

    public record Part(String id, int ticks, int amp) {}

    /** radius: blocks around the struck foe; extras: other foes also caught; magic: devil-magic damage as a share of the blow; freeze: stop the foe in place; pull: slam it down; spread: the caught foes take half the magic damage. */
    public record Plan(double radius, int extras, double magic, List<Part> parts, boolean freeze, boolean pull, boolean spread) {}

    private static final Plan NONE = new Plan(0, 0, 0.20, List.of(), false, false, false);

    /** Has this attribute its own M1 (otherwise the old attribute effect runs, with the devil's magic damage added)? */
    public static boolean custom(DevilAttribute a) {
        return a == DevilAttribute.TIME || a == DevilAttribute.CURSE || a == DevilAttribute.GRAVITY || a == DevilAttribute.SPATIAL
                || a == DevilAttribute.FLAME || a == DevilAttribute.ANTI_MAGIC || a == DevilAttribute.WORD;
    }

    public static Plan plan(DevilAttribute a) {
        if (a == null) return NONE;
        return switch (a) {
            // Time: a bubble of stopped time around the foe: held in place, slowed to a crawl, decaying.
            case TIME -> new Plan(2.5, MAX_EXTRAS, 0.20, List.of(new Part("minecraft:slowness", 100, 6), new Part("minecraft:mining_fatigue", 100, 3), new Part("minecraft:wither", 80, 0)), true, false, true);
            // Curse: a real curse: it rots, weakens, brings bad luck, and jumps to one more foe.
            case CURSE -> new Plan(3.0, 1, 0.30, List.of(new Part("minecraft:wither", 100, 1), new Part("minecraft:weakness", 100, 1), new Part("minecraft:unluck", 200, 0)), false, false, true);
            case GRAVITY -> new Plan(3.0, MAX_EXTRAS, 0.20, List.of(new Part("minecraft:slowness", 60, 3)), false, true, true);
            case SPATIAL -> new Plan(6.0, 1, 0.45, List.of(), false, false, true);
            case FLAME -> new Plan(3.0, MAX_EXTRAS, 0.20, List.of(new Part("fire", 100, 0)), false, false, true);
            case ANTI_MAGIC -> new Plan(0, 0, 0.35, List.of(new Part("minecraft:weakness", 80, 1)), false, false, false);
            case WORD -> new Plan(0, 0, 0.20, List.of(new Part("minecraft:weakness", 80, 2), new Part("minecraft:slowness", 30, 4)), false, false, false);
            default -> NONE;
        };
    }

    /** The devil magic damage of one blow: the blow times the plan's share times the power times the server scale, never more than three times the blow. */
    public static float magicDamage(float blow, Plan p, double power, double scale) {
        if (!(blow > 0f) || p == null || power <= 0) return 0f;
        double v = blow * p.magic() * power * DevilRules.clampD(scale, 0.0, 10.0);
        return (float) Math.max(0.0, Math.min(blow * 3.0, v));
    }

    /** How much longer and wider the host's spells get: half the power, 0 to {@link #MAX_BOOST}. */
    public static double boost(double power) { return power <= 0 ? 0.0 : Math.min(MAX_BOOST, power * 0.5); }

    /** The share of a spell hit the devil's own damage adds: 0.35 of the power, 0 to {@link #MAX_SPELL_SHARE}. */
    public static double spellShare(double power) { return power <= 0 ? 0.0 : Math.min(MAX_SPELL_SHARE, power * 0.35); }

    /** The ticks of an effect of the plan, shorter while the devil is only partly let in. */
    public static int ticks(int base, double power) { return (int) Math.max(10, Math.round(base * (0.5 + 0.5 * Math.min(1.5, Math.max(0.0, power))))); }
}
