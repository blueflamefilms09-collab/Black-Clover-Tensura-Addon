package com.newuniverse.nusmp.devil.mastery;

/**
 * Why (5.35.0): three more ways to earn Devil Awakening mastery, so the climb rewards what is hard and interesting and not only time spent swinging (pure numbers, tested without a game; the
 * server switch is {@code devil.deeds}):
 * <ul>
 * <li><b>A boss falls</b>: worth {@link #BOSS_KILL} effective seconds (six times a hard mob), not the small health-scaled kill value.</li>
 * <li><b>Art chain</b>: an art cast within {@link #CHAIN_TICKS} (10 s) of the last one, and a different art, raises a chain (up to {@link #MAX_CHAIN}); each link adds {@link #CHAIN_STEP} to the art's worth.
 * Casting the same art over and over gets no chain (it resets it).</li>
 * <li><b>First light</b>: while less than {@link #FIRST_LIGHT_SECONDS} effective seconds have been earned today, every gain counts {@link #FIRST_LIGHT_BONUS} times, so the first ten minutes of play
 * each day are the best ones. It only multiplies what the daily cap already allows.</li>
 * </ul>
 * Cost: arithmetic; the chain state is one tiny record per player kept in a capped map by {@code Mastery}.
 */
public final class MasteryDeeds {
    private MasteryDeeds() {}

    public static final double BOSS_KILL = 60.0, CHAIN_STEP = 0.25, FIRST_LIGHT_BONUS = 1.5, FIRST_LIGHT_SECONDS = 600.0;
    public static final int CHAIN_TICKS = 200, MAX_CHAIN = 4;

    /** The chain after a cast: it grows when the cast follows the last within {@link #CHAIN_TICKS} and is a different art, and starts over (0) otherwise. */
    public static int nextChain(int chain, long ticksSinceLastCast, boolean sameArt) {
        if (ticksSinceLastCast < 0 || ticksSinceLastCast > CHAIN_TICKS || sameArt) return 0;
        return Math.min(MAX_CHAIN, Math.max(0, chain) + 1);
    }

    /** The worth of a cast: the base worth times {@code 1 + CHAIN_STEP * chain}. */
    public static double castWorth(double base, int chain) { return base * (1.0 + CHAIN_STEP * Math.max(0, Math.min(MAX_CHAIN, chain))); }

    /** The multiplier of the first minutes of the day. */
    public static double firstLight(double usedToday) { return usedToday < FIRST_LIGHT_SECONDS ? FIRST_LIGHT_BONUS : 1.0; }

    /** A boss kill is worth this, and never less than a plain kill. */
    public static double bossKill(double plainKill) { return Math.max(BOSS_KILL, plainKill); }
}
