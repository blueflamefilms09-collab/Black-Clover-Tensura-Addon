package com.newuniverse.nusmp.gacha;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** The approved follower model files (6.12.0): readable, every cube on a humanoid bone, every box inside the 128x128 sheet, texture present and the right size, card shows the new name. */
class GachaModelFilesTest {
    private static final Set<String> BONES = Set.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg");

    @Test void wavecallerModelIsWellFormed() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/assets/anime_multiverse/gacha_models/wavecaller.json")) {
            assertNotNull(in);
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject();
            assertEquals(128, root.getAsJsonArray("texture_size").get(0).getAsInt());
            JsonArray cubes = root.getAsJsonArray("cubes");
            assertTrue(cubes.size() >= 12 && cubes.size() <= 40, "cube budget");
            for (var el : cubes) {
                JsonObject c = el.getAsJsonObject();
                assertTrue(BONES.contains(c.get("bone").getAsString()), c.get("name").getAsString());
                int u = c.getAsJsonArray("uv").get(0).getAsInt(), v = c.getAsJsonArray("uv").get(1).getAsInt();
                int w = Math.round(c.getAsJsonArray("to").get(0).getAsFloat() - c.getAsJsonArray("from").get(0).getAsFloat());
                int h = Math.round(c.getAsJsonArray("to").get(1).getAsFloat() - c.getAsJsonArray("from").get(1).getAsFloat());
                int d = Math.round(c.getAsJsonArray("to").get(2).getAsFloat() - c.getAsJsonArray("from").get(2).getAsFloat());
                assertTrue(u >= 0 && v >= 0 && u + 2 * (w + d) <= 128 && v + d + h <= 128, "uv out of sheet: " + c.get("name").getAsString());
            }
        }
    }

    @Test void wavecallerTextureIs128() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/assets/anime_multiverse/textures/entity/gacha/wavecaller.png")) {
            assertNotNull(in);
            var im = ImageIO.read(in);
            assertEquals(128, im.getWidth()); assertEquals(128, im.getHeight());
        }
    }

    @Test void cardKeepsItsSavedIdButShowsTheNewName() {
        var c = GachaCards.ALL.get(GachaCards.index("tidecaller"));
        assertEquals("Wavecaller Adept", c.name());
    }
}
