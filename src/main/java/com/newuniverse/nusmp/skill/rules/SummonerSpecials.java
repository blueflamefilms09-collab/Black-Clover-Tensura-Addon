package com.newuniverse.nusmp.skill.rules;

/**
 * Why: file 2 of the Summoner pack gives each follower a special move it uses by itself in a fight. Which move a creature has, how hard it hits (a multiple of the creature's normal hit), how far it
 * reaches and how long it waits are pure numbers, so they live here and are unit-tested. Only the moves that could be built from what the mod has are listed; a creature without an entry
 * ({@link #of} returns null) has no special yet (Rocanel's store, Tsubame's nests, Solarin's ward, Merus' attribute granting come in later steps). Append-only.
 * Cost (rule 11): the table is read once per 10 ticks per follower; a move touches at most {@link #MAX_TARGETS} foes and waits at least 100 ticks.
 */
public final class SummonerSpecials {
    private SummonerSpecials() {}

    public enum Kind { GROUND_SHRINK_GALE, TRIPLE_BITE, REFLECT, NEEDLE, TEAM_GUARD, GRAVITY, NAIL, FIRE_CONE }

    /** @param mult multiple of the creature's hit per strike; @param range how far the move starts (blocks); @param cooldown ticks until it can be used again */
    public record Move(Kind kind, double mult, double range, int cooldown) { }

    public static final int MAX_TARGETS = 8;

    public static Move of(SummonSpecies s) {
        if (s == null) return null;
        return switch (s) {
            case HAYATE -> new Move(Kind.GROUND_SHRINK_GALE, 2.0, 16.0, 160);   // dash up to 16 blocks, then 2x to up to 5 foes in a line
            case CERORIN -> new Move(Kind.TRIPLE_BITE, 1.0, 4.0, 100);          // 3 bites of 1x in about a second
            case MIRA -> new Move(Kind.REFLECT, 0.5, 6.0, 300);                  // sends back 50 % of the next 5 hits
            case HATCH -> new Move(Kind.NEEDLE, 1.5, 6.0, 120);                  // 1.5x and poison
            case GENBU -> new Move(Kind.TEAM_GUARD, 0.0, 24.0, 300);             // the team takes 20 % less damage within 24 blocks
            case ELLIE -> new Move(Kind.GRAVITY, 2.0, 5.0, 200);                 // 2x within 5 blocks of the target, grounds it
            case OKIYOSAN -> new Move(Kind.NAIL, 3.0, 32.0, 140);                // 3x at any range it can see, walls do not stop it
            case DRADRA -> new Move(Kind.FIRE_CONE, 2.5, 12.0, 160);             // cone of 12 blocks, 2.5x, burns 6 s
            default -> null;
        };
    }

    public static final int BITES = 3, GALE_FOES = 5, REFLECT_HITS = 5, REFLECT_TICKS = 200, GUARD_TICKS = 200;

    /** Whether the move may start: its wait is over. A clock that went backwards (new world) counts as ready. */
    public static boolean ready(long now, long nextReady) { return now >= nextReady || nextReady - now > 20_000L; }

    /** Damage returned by a reflecting creature: half of the blow, never more than the blow. */
    public static float reflected(float amount, double share) {
        if (!(amount > 0f) || !Double.isFinite(share)) return 0f;
        return (float) (amount * Math.max(0.0, Math.min(1.0, share)));
    }

    // ---------------------------------------------------------------- awakened moves (file 2, "Mod: awakened")
    public enum AKind { INSTANT_KILL, NINE_BITES, TOTAL_REFLECT, THRONE, DOME, BLACK_HOLE, CURSE, FIRE_OF_RAGE }

    /** @param mult multiple of the creature's hit; @param range blocks; @param ticks how long an ongoing move lasts (0 = at once) */
    public record Awakened(AKind kind, double mult, double range, int ticks) { }

    public static Awakened awakenedOf(SummonSpecies s) {
        if (s == null) return null;
        return switch (s) {
            case HAYATE -> new Awakened(AKind.INSTANT_KILL, 10.0, 8.0, 0);       // 10x hit; finishes a non-boss under 35 % health
            case CERORIN -> new Awakened(AKind.NINE_BITES, 1.2, 6.0, 0);         // 9 bites of 1.2x on one target
            case MIRA -> new Awakened(AKind.TOTAL_REFLECT, 1.0, 0.0, 120);       // sends back 100 % for 6 s
            case HATCH -> new Awakened(AKind.THRONE, 0.0, 0.0, 6000);            // a second Hatch for 5 minutes
            case GENBU -> new Awakened(AKind.DOME, 0.0, 8.0, 200);               // a dome 8 blocks wide that stops projectiles, 10 s
            case ELLIE -> new Awakened(AKind.BLACK_HOLE, 1.0, 12.0, 80);         // pulls foes in 12 blocks for 4 s, 1x per second
            case OKIYOSAN -> new Awakened(AKind.CURSE, 0.0, 16.0, 80);           // pins every foe in 16 blocks 4 s (bosses 1 s)
            case DRADRA -> new Awakened(AKind.FIRE_OF_RAGE, 0.75, 16.0, 100);    // 5 s of fire, 1.5x per second (0.75x every half second), 16 blocks
            default -> null;
        };
    }

    public static final int NINE = 9, BITES_PER_RUN = 3, PIN_TICKS = 80, PIN_BOSS_TICKS = 20, MAX_CLONES = 1;
    public static final double INSTANT_KILL_BELOW = 0.35, PLAYER_REFLECT_CAP = 0.20;

    /** Total Reflect against a player: they never take back more than 20 % of their own health. */
    public static float reflectedAgainstPlayer(float back, float attackerMaxHealth) {
        return Math.max(0f, Math.min(back, attackerMaxHealth * (float) PLAYER_REFLECT_CAP));
    }
}
