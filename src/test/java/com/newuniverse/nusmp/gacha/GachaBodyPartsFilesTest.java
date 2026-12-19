package com.newuniverse.nusmp.gacha;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lane ART-2: every follower with 3D body parts has a geo file on x_head / x_body (at most 24 cubes) and a 128 x 128 texture. */
class GachaBodyPartsFilesTest {
    private static final String[] IDS = {"ember_archmage", "winterfang", "crimson_sovereign", "veil_empress", "fenrir"};
    private static final String RES = "src/main/resources/assets/anime_multiverse/";

    @Test
    void partsFilesAreValidAndBounded() throws IOException {
        for (String id : IDS) {
            File g = new File(RES + "gacha_parts/" + id + ".geo.json");
            assertTrue(g.isFile(), "missing " + g);
            try (var r = new FileReader(g)) {
                var geo = JsonParser.parseReader(r).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                int cubes = 0;
                for (var b : geo.getAsJsonArray("bones")) {
                    String n = b.getAsJsonObject().get("name").getAsString();
                    assertTrue(n.equals("x_head") || n.equals("x_body"), id + " bone " + n);
                    cubes += b.getAsJsonObject().getAsJsonArray("cubes").size();
                }
                assertTrue(cubes > 0 && cubes <= 24, id + " cubes " + cubes);
            }
            var img = ImageIO.read(new File(RES + "textures/entity/gacha/" + id + "_parts.png"));
            assertEquals(128, img.getWidth());
            assertEquals(128, img.getHeight());
        }
    }

    @Test
    void armourFilesAreValidAndBounded() throws IOException {
        for (String id : new String[]{"ember_archmage", "winterfang", "hollow_star", "last_bulwark", "crimson_sovereign", "veil_empress", "fenrir", "stonehide", "cinder_sage", "gale_lancer", "aurora_maid", "void_fletcher", "war_doll", "clockwork", "dawnbreaker"}) {
            File g = new File(RES + "gacha_armour/" + id + ".geo.json");
            assertTrue(g.isFile(), "missing " + g);
            try (var r = new FileReader(g)) {
                var geo = JsonParser.parseReader(r).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                int cubes = 0;
                for (var b : geo.getAsJsonArray("bones")) if (b.getAsJsonObject().has("cubes")) cubes += b.getAsJsonObject().getAsJsonArray("cubes").size();
                assertTrue(cubes > 0 && cubes <= 40, id + " cubes " + cubes);
            }
            var img = ImageIO.read(new File(RES + "textures/entity/gacha/" + id + "_armour.png"));
            assertEquals(128, img.getWidth());
            assertEquals(128, img.getHeight());
        }
    }
}
