package com.newuniverse.nusmp.blackcat;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** The ear and tail data files: what the client loader relies on (parents first, a pivot on every bone, a texture offset on every cube). */
class BlackCatPartsTest {
    @Test
    void everyStepLoads() throws IOException {
        for (int step = 1; step <= 3; step++) {
            var bones = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/black_cat/black_cat_" + step + ".geo.json")))
                    .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            Set<String> seen = new HashSet<>();
            for (var be : bones) {
                var b = be.getAsJsonObject();
                assertEquals(3, b.getAsJsonArray("pivot").size());
                if (b.has("parent")) assertTrue(seen.contains(b.get("parent").getAsString()), "parent before child");
                for (var c : b.getAsJsonArray("cubes")) assertTrue(c.getAsJsonObject().getAsJsonObject("uv").has("north"));
                seen.add(b.get("name").getAsString());
            }
            assertTrue(seen.contains("ear_l") && seen.contains("ear_r") && seen.contains("tail0"));
        }
    }
}
