package com.newuniverse.nusmp.vfx;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The vanilla particle atlas stitches EVERY png under textures/particle (2,198 files, 144 Mpx here = a 16384 x 16384 atlas, 1 GiB of video memory, GL_OUT_OF_MEMORY after a few minutes). The filter keeps only the sprites the particle jsons name.
 * The particle atlas lists its folder with an EMPTY prefix, so a sprite id is "ash_flake_0", not "particle/ash_flake_0" (6.76.1 had that wrong and the filter never matched), and the game tests the pattern with find(), not matches(). */
class ParticleAtlasFilterTest {
    private static final Path RES = Path.of("src/main/resources/assets");

    @Test
    void onlyTheSpritesOfTheParticleJsonsStayInTheAtlas() throws IOException {
        JsonObject f = JsonParser.parseString(Files.readString(RES.resolve("minecraft/atlases/particles.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonObject src = f.getAsJsonArray("sources").get(0).getAsJsonObject();
        assertEquals("minecraft:filter", src.get("type").getAsString());
        assertEquals("anime_multiverse", src.getAsJsonObject("pattern").get("namespace").getAsString());
        Pattern drop = Pattern.compile(src.getAsJsonObject("pattern").get("path").getAsString());
        int kept = 0;
        try (Stream<Path> s = Files.list(RES.resolve("anime_multiverse/particles"))) {
            for (Path p : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".json"))::iterator) {
                JsonArray t = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("textures");
                if (t == null) continue;
                for (var e : t) {
                    String id = e.getAsString();
                    String name = id.substring(id.indexOf(':') + 1);
                    assertTrue(Files.exists(RES.resolve("anime_multiverse/textures/particle/" + name + ".png")), name + " has no file");
                    assertFalse(drop.matcher(name).find(), name + " is named by " + p.getFileName() + " but the filter drops it");
                    kept++;
                }
            }
        }
        assertTrue(kept > 100, "found the particle sprites");
        assertTrue(drop.matcher("lfb_fire_core").find(), "a big layer texture is kept out of the atlas");
        long[] kept2 = {0};
        try (Stream<Path> s = Files.walk(RES.resolve("anime_multiverse/textures/particle"))) {
            Path root = RES.resolve("anime_multiverse/textures/particle");
            for (Path p : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".png"))::iterator) {
                String id = root.relativize(p).toString().replace('\\', '/');
                if (drop.matcher(id.substring(0, id.length() - 4)).find()) continue;
                try (var in = new java.io.DataInputStream(Files.newInputStream(p))) { in.skipNBytes(16); kept2[0] += (long) in.readInt() * in.readInt(); }
            }
        }
        assertTrue(kept2[0] < 4_000_000, "the mod puts " + kept2[0] + " pixels into the particle atlas");
    }
}
