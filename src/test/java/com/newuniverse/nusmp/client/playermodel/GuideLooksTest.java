package com.newuniverse.nusmp.client.playermodel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/** 6.44.0: the three approved guide looks exist, their geo ids match their files and their pictures match the geo's texture size. */
class GuideLooksTest {
    private static final String A = "src/main/resources/assets/anime_multiverse/";

    @Test
    void everyGuideLookIsComplete() throws Exception {
        assertEquals(3, GuideLooks.oldIds().size());
        JsonObject root = JsonParser.parseString(Files.readString(new File(A + "playermodel/looks_guide.json").toPath())).getAsJsonObject().getAsJsonObject("looks");
        for (String old : GuideLooks.oldIds()) {
            String id = GuideLooks.of(old);
            assertEquals("gd_" + old, id);
            JsonObject look = root.getAsJsonObject(id);
            assertNotNull(look, id);
            assertTrue(new File(A + "textures/entity/playermodel/" + look.get("skin").getAsString() + ".png").isFile(), id + " skin");
            assertEquals(64, ImageIO.read(new File(A + "textures/entity/playermodel/" + look.get("skin").getAsString() + ".png")).getWidth());
            for (var e : look.getAsJsonArray("extras")) {
                String m = e.getAsJsonObject().get("model").getAsString(), t = e.getAsJsonObject().get("texture").getAsString();
                JsonObject g = JsonParser.parseString(Files.readString(new File(A + "geo/entity/" + m + ".geo.json").toPath())).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonObject("description");
                assertEquals("geometry." + m, g.get("identifier").getAsString());
                assertEquals(g.get("texture_width").getAsInt(), ImageIO.read(new File(A + "textures/entity/" + t + ".png")).getWidth(), m + " texture size");
            }
        }
        assertNull(GuideLooks.of("yami_sukehiro"));
    }
}
