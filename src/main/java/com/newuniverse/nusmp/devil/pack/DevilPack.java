package com.newuniverse.nusmp.devil.pack;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why (5.55.0): the 65-devil pack of the owner's other AI (docs/design/devil_pack) as read-only data: one {@link Entry} per devil, its own-magic buff and its arts.
 * Data only, no game effects yet. Pure and server-safe (no client classes, no per-player state); loaded once, immutable. The old 26-devil roster ({@code WorldDevil}) is untouched.
 */
public final class DevilPack {
    public static final String DIR = "/data/anime_multiverse/devil_pack/";

    public record Art(String id, String name, String type, String damage, String mana, int cooldownSeconds, int rangeBlocks, int maxTargets, String effect) {}

    public record Entry(String id, String name, String series, String world, String rank, int capacityPoints, String magicId, String magicName,
                        String buffStat, double buffPercent, List<Art> arts, Art ultimate) {}

    private final Map<String, Entry> byId;

    private DevilPack(Map<String, Entry> byId) { this.byId = byId; }

    public Entry get(String id) { return id == null ? null : byId.get(id); }
    public List<Entry> all() { return List.copyOf(byId.values()); }
    public int size() { return byId.size(); }

    /** Reads the index and one magic file per devil through {@code open} (a published path under {@link #DIR} -> stream, or null). Bad rows are skipped and named in {@code problems}. */
    public static DevilPack load(Opener open, List<String> problems) {
        Map<String, Entry> out = new LinkedHashMap<>();
        JsonArray index;
        try (InputStream in = open.open("devils_index.json")) {
            if (in == null) { problems.add("devils_index.json missing"); return new DevilPack(out); }
            index = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
        } catch (IOException | RuntimeException e) {
            problems.add("devils_index.json unreadable: " + e.getMessage());
            return new DevilPack(out);
        }
        for (JsonElement el : index) {
            try {
                JsonObject d = el.getAsJsonObject();
                String id = d.get("id").getAsString();
                if (out.containsKey(id)) { problems.add("duplicate id " + id); continue; }
                JsonObject m;
                try (InputStream in = open.open("magic_" + id + ".json")) {
                    if (in == null) { problems.add("magic_" + id + ".json missing"); continue; }
                    m = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                }
                List<Art> arts = new ArrayList<>();
                for (JsonElement a : m.getAsJsonArray("arts")) arts.add(art(a.getAsJsonObject()));
                JsonObject buff = m.has("own_magic_buff") ? m.getAsJsonObject("own_magic_buff") : new JsonObject();
                out.put(id, new Entry(id, str(d, "name"), str(d, "series"), str(d, "world"), str(d, "rank"), d.get("capacity_points").getAsInt(),
                        str(d, "magic_id"), str(d, "magic_name"), str(buff, "stat"), buff.has("percent") ? buff.get("percent").getAsDouble() : 0.0,
                        Collections.unmodifiableList(arts), m.has("ultimate") && m.get("ultimate").isJsonObject() ? art(m.getAsJsonObject("ultimate")) : null));
            } catch (IOException | RuntimeException e) {
                problems.add("bad devil row: " + e);
            }
        }
        return new DevilPack(Collections.unmodifiableMap(out));
    }

    private static Art art(JsonObject a) {
        return new Art(str(a, "id"), str(a, "name"), str(a, "type"), str(a, "damage_scale"), str(a, "mana_cost"),
                a.has("cooldown_s") ? a.get("cooldown_s").getAsInt() : 0, a.has("range_blocks") ? a.get("range_blocks").getAsInt() : 0,
                a.has("max_targets") ? a.get("max_targets").getAsInt() : 1, str(a, "effect"));
    }

    private static String str(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; }

    @FunctionalInterface public interface Opener { InputStream open(String name) throws IOException; }

    // ---- the shared copy, read once from the jar
    private static volatile DevilPack shared;

    public static DevilPack get() {
        DevilPack p = shared;
        if (p == null) {
            synchronized (DevilPack.class) {
                if (shared == null) shared = load(n -> DevilPack.class.getResourceAsStream(DIR + n), new ArrayList<>());
                p = shared;
            }
        }
        return p;
    }
}
