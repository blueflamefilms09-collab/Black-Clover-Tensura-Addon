package com.newuniverse.nusmp.book.guard;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Why (owner): a mastered guard spell has an even chance to go up by itself when a hit is about to land. The rule and its one list ({@code data/anime_multiverse/auto_guards.json}); pure, so both are tests. */
public final class AutoGuardRules {
    private AutoGuardRules() {}

    public static final double CHANCE = 0.5, THRESHOLD = 0.75;
    /** After a roll, won or lost, the next one waits this long (3 seconds): a burst of small hits is one roll. */
    public static final int PAUSE_TICKS = 60;
    static final String RESOURCE = "/data/anime_multiverse/auto_guards.json";

    /** SHOTS: made to stop shots, so the shot that wakes it is stopped too. BLOWS: the page's own protection meets the blow. */
    public enum Kind { SHOTS, BLOWS }

    private static final class Holder { static final Map<String, Map<String, Kind>> LIST = load(); }

    /** The guards of one book ("book_spatial"): page id -> kind, in list order; empty for a book without any. */
    public static Map<String, Kind> of(String bookPath) { return Holder.LIST.getOrDefault(bookPath, Map.of()); }

    static Map<String, Map<String, Kind>> all() { return Holder.LIST; }

    /** Is this the description key of a guard page ("anime_multiverse.page.book_spatial.langris_spatial_auto_guard")? Returns its book, or null. */
    public static String bookOfKey(String key) {
        String[] part = key == null ? new String[0] : key.split("\\.");
        return part.length == 4 && of(part[2]).containsKey(part[3]) ? part[2] : null;
    }

    public static boolean mastered(double mastery, double threshold) { return mastery >= threshold; }

    /** Has the pause since the last roll passed? A stored time far in the future (a world whose clock was set back) does not count. */
    public static boolean mayRoll(long now, long next) { return now >= next || next - now > PAUSE_TICKS; }

    /** Among two ready guards the one made for this kind of attack goes first. */
    public static boolean better(Kind candidate, Kind best, boolean shot) {
        Kind wanted = shot ? Kind.SHOTS : Kind.BLOWS;
        return best == null || best != wanted && candidate == wanted;
    }

    private static Map<String, Map<String, Kind>> load() {
        Map<String, Map<String, Kind>> out = new LinkedHashMap<>();
        try (InputStream in = AutoGuardRules.class.getResourceAsStream(RESOURCE)) {
            if (in == null) return out;
            JsonObject books = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("guards");
            for (Map.Entry<String, JsonElement> b : books.entrySet()) {
                Map<String, Kind> pages = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> p : b.getValue().getAsJsonObject().entrySet()) pages.put(p.getKey(), "shots".equals(p.getValue().getAsString()) ? Kind.SHOTS : Kind.BLOWS);
                out.put(b.getKey(), pages);
            }
            return out;
        } catch (IOException | RuntimeException e) {
            return new LinkedHashMap<>();            // no list = no guard goes up by itself (the old way)
        }
    }
}
