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

/** The vanilla particle atlas stitches EVERY png under textures/particle (2,198 files, 144 Mpx here = a 16384 x 16384 atlas, 1 GiB of video memory, GL_OUT_OF_MEMORY after a few minutes). The filter keeps only the sprites the particle jsons name. */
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
                    assertFalse(drop.matcher("particle/" + name).matches(), name + " is named by " + p.getFileName() + " but the filter drops it");
                    kept++;
                }
            }
        }
        assertTrue(kept > 100, "found the particle sprites");
        assertTrue(drop.matcher("particle/lfb_fire_core").matches(), "a big layer texture is kept out of the atlas");
        assertFalse(drop.matcher("particle/aura_wisp_0").matches());
    }
}
