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
        int n = AvatarRules.slots(java.util.Set.of(), mastery, false, settingMax);   // the ladder's bought steps arrive with Karma (slice 4)
        return fastTest ? Math.max(2, n) : n;
    }

    /** When a destroyed avatar's place opens again, as a clock time in milliseconds. */
    public static long lostUntil(long now, boolean fastTest) {
        return now + (fastTest ? 60 : AvatarRules.lossSeconds(false)) * 1000L;
    }

    /** What an avatar does while nobody steers it. Train and Work come with growth (slice 4). Saved by name. */
    public enum Order {
        FOLLOW, HOLD, GUARD, RETREAT;

        public Order next() { return values()[(ordinal() + 1) % values().length]; }

        public static Order of(String s) {
            for (Order o : values()) if (o.name().equalsIgnoreCase(s)) return o;
            return FOLLOW;
        }
    }

    /** A body may stay in the world only if its record is out and it carries the record's newest generation. */
    public static boolean bodyIsCurrent(boolean recordOut, int recordGeneration, int bodyGeneration) {
        return recordOut && recordGeneration == bodyGeneration;
    }
}
