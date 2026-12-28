package com.newuniverse.nusmp.skill.avatarpath;

/** The small pure rules of the records (no Minecraft class, unit tested). */
public final class AvatarRecords {
    private AvatarRecords() {}

    public static final int NAME_MAX = 24;

    /** A name fit to store and show: no formatting or control characters, 1 to {@link #NAME_MAX} long; null if nothing is left. */
    public static String cleanName(String raw) {
        if (raw == null) return null;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length() && out.length() < NAME_MAX; i++) {
            char c = raw.charAt(i);
            if (c == '\u00a7') i++;                      // the colour code and its letter
            else if (!Character.isISOControl(c)) out.append(c);
        }
        String s = out.toString().trim();
        return s.isEmpty() ? null : s;
    }

    /** Places the owner may fill. Fast test gives at least the spec's 2. */
    public static int places(double mastery, int settingMax, boolean fastTest) {
        return places(java.util.Set.of(), mastery, settingMax, fastTest);
    }

    /** With the ladder steps bought so far. */
    public static int places(java.util.Set<AvatarRules.Unlock> bought, double mastery, int settingMax, boolean fastTest) {
        return places(bought, mastery, false, settingMax, fastTest);
    }

    public static int places(java.util.Set<AvatarRules.Unlock> bought, double mastery, boolean god, int settingMax, boolean fastTest) {
        int n = AvatarRules.slots(bought, mastery, god, settingMax);
        return fastTest ? Math.max(2, n) : n;
    }

    /** When a destroyed avatar's place opens again, as a clock time in milliseconds. */
    public static long lostUntil(long now, boolean fastTest) {
        return now + (fastTest ? 60 : AvatarRules.lossSeconds(false)) * 1000L;
    }

    /** What an avatar does while nobody steers it. Train and Work are {@link AvatarJobs}, Free is {@link AvatarLife}, Base is {@link AvatarBase}. Saved by name, new ones at the end. */
    public enum Order {
        FOLLOW, HOLD, GUARD, RETREAT, TRAIN, WORK, FREE, BASE;

        /** The next one round; a base is asked for, not passed by. */
        public Order next() { return values()[(ordinal() + 1) % BASE.ordinal()]; }

        public static Order of(String s) {
            for (Order o : values()) if (o.name().equalsIgnoreCase(s)) return o;
            return FOLLOW;
        }
    }

    /** Health share at which an avatar that came home hurt goes back to its order. */
    public static final double HEALED = 0.8;

    /** How an avatar carries itself: shapes its orders and its short chat lines. */
    public enum Persona {
        CALM, PROUD, FIERCE, QUIET;

        public static Persona of(String s) {
            for (Persona p : values()) if (p.name().equalsIgnoreCase(s)) return p;
            return CALM;
        }

        /** A calm one comes home when badly hurt; the others stay. */
        public boolean retreats(double healthFraction) { return this == CALM && healthFraction < 0.35; }
    }

    /**
     * May an avatar evolve? Every requirement must be met {@code factor} times over when it is a number (EP), and once when it is yes-or-no.
     * {@code progress} is each requirement's own share met (1 = what a player needs); {@code numeric} says which can be scaled.
     */
    public static boolean evolutionMet(double[] progress, boolean[] numeric, double factor) {
        for (int n = 0; n < progress.length; n++)
            if (!(progress[n] >= (numeric[n] ? factor : 1.0) - 1e-6)) return false;
        return true;
    }

    /** A body may stay in the world only if its record is out and it carries the record's newest generation. */
    public static boolean bodyIsCurrent(boolean recordOut, int recordGeneration, int bodyGeneration) {
        return recordOut && recordGeneration == bodyGeneration;
    }
}
