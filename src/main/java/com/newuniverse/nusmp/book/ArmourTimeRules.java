package com.newuniverse.nusmp.book;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.HashMap;
import java.util.Map;

/** Why (owner): a spell armour is a temporary armour over the worn one, and a mastered grimoire keeps it much longer. The times, pure. */
public final class ArmourTimeRules {
    private ArmourTimeRules() {}

    public static final int NORMAL_SECONDS = 180, MASTERED_SECONDS = 900;
    /** The share of the grimoire's mastery from which on it counts as mastered (the mod's own threshold). */
    public static final double MASTERED = 0.75;

    /** The own limit of a form, when the table has one, else the normal or the mastered time. In ticks. */
    public static int ticks(Integer ownSeconds, boolean mastered, int normalSeconds, int masteredSeconds) {
        return 20 * Math.max(1, ownSeconds != null ? ownSeconds : mastered ? masteredSeconds : normalSeconds);
    }

    /** {@code limit} 0 = no limit stored (put on while the times were switched off). */
    public static boolean over(long since, long now, int limit) { return limit > 0 && now - since >= limit; }

    /** "MAGIC:page" to seconds, from armour_limits.json. */
    public static Map<String, Integer> parse(String json) {
        Map<String, Integer> out = new HashMap<>();
        for (JsonElement e : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("limits")) {
            JsonObject o = e.getAsJsonObject();
            if (o.get("source").getAsString().isBlank()) throw new IllegalArgumentException("a limit without a source: " + o);
            out.put(o.get("magic").getAsString() + ":" + o.get("page").getAsString(), o.get("seconds").getAsInt());
        }
        return out;
    }
}
