package com.newuniverse.nusmp.quests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.10.0: the advancement screen has few tabs (one per series or theme); every parent exists, no cycles, every tab root is granted by itself. */
class AdvancementTabsTest {
    private static final Path DIR = Path.of("src/main/resources/data/anime_multiverse/advancement");
    private static final String NS = "anime_multiverse:";
    /** The tab roots allowed to carry a background. Adding a tab means adding it here on purpose. */
    private static final TreeSet<String> TABS = new TreeSet<>(java.util.List.of(
            "root", "tab/story", "tab/skills", "tab/souls_elements", "tab/followers",
            "tab/bosses", "tab/dungeon", "tab/relics", "tab/sagas_more",
            "tab/sword", "tab/mha"));                                // Reincarnated as a Sword: the Black Cat; My Hero Academia: New Order

    private static Map<String, JsonObject> load() throws Exception {
        Map<String, JsonObject> m = new HashMap<>();
        try (Stream<Path> s = Files.walk(DIR)) {
            for (Path p : (Iterable<Path>) s.filter(f -> f.toString().endsWith(".json"))::iterator) {
                String id = DIR.relativize(p).toString().replace('\\', '/');
                m.put(id.substring(0, id.length() - 5), JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject());
            }
        }
        return m;
    }

    @Test
    void parentsExistAndNoCycles() throws Exception {
        Map<String, JsonObject> adv = load();
        for (var e : adv.entrySet()) {
            String id = e.getKey();
            int hops = 0;
            JsonObject cur = e.getValue();
            while (cur.has("parent")) {
                String parent = cur.get("parent").getAsString();
                if (parent.startsWith("minecraft:")) break;   // recipe unlocks hang under minecraft:recipes/root
                assertTrue(parent.startsWith(NS), id + " parent in another namespace: " + parent);
                cur = adv.get(parent.substring(NS.length()));
                assertTrue(cur != null, id + " has a missing parent " + parent);
                assertTrue(++hops < 200, id + " is in a parent cycle");
            }
        }
    }

    @Test
    void onlyTheNineTabsHaveABackground() throws Exception {
        TreeSet<String> found = new TreeSet<>();
        for (var e : load().entrySet()) {
            JsonObject a = e.getValue();
            boolean tab = !a.has("parent") && a.has("display") && a.getAsJsonObject("display").has("background");
            if (tab) {
                found.add(e.getKey());
                assertTrue(a.getAsJsonObject("criteria").entrySet().stream()
                        .allMatch(c -> c.getValue().getAsJsonObject().get("trigger").getAsString().equals("minecraft:tick")),
                        e.getKey() + " must be granted by itself or its tab stays empty");
            }
        }
        assertEquals(TABS, found);
    }
}
