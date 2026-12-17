package com.newuniverse.nusmp.shishou;

/**
 * Why (owner, 7.x): the world event. After a world has run for 7 Minecraft days (the world's age in days, the F3 "Day"), Shishou is put into the overworld by itself with a chat announcement, once. Pure rules, no game
 * classes. It waits for the next dawn (so a world that is already older does not get a surprise mid-fight), never runs while a Shishou exists (the caller checks), and never when the sword's wielder has been in the world
 * within the last {@link #WIELDER_GRACE_DAYS} days (double the days, so a lost sword on an existing server is not duplicated). A failed attempt (no player, no loaded ground, a crash) is simply tried again at the next dawn;
 * only a successful spawn marks the event done.
 */
public final class ShishouEvent {
    private ShishouEvent() {}

    public static final long DAY = 24_000L;
    public static final int DEFAULT_DAYS = 7, WIELDER_GRACE_DAYS = 14;
    public static final long DAWN_WINDOW = 1_200L;

    /** The world's age in days (what F3 shows as Day). */
    public static long day(long gameTime) { return Math.max(0L, gameTime) / DAY; }

    /** @param wielderSeen game time the wielder was last online (0 = never) */
    public static boolean due(boolean enabled, boolean done, long gameTime, long wielderSeen, int days) {
        if (!enabled || done || day(gameTime) < Math.max(1, days)) return false;
        if (gameTime % DAY >= DAWN_WINDOW) return false;                                   // only in the first minute of a day
        return wielderSeen <= 0L || gameTime - wielderSeen >= WIELDER_GRACE_DAYS * DAY;
    }

    public static final String ANNOUNCEMENT = "《Shinso, the Singularity, has been spotted.》";
}
