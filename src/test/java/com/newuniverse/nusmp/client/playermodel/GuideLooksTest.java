package com.newuniverse.nusmp.client.playermodel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.wizard.tower.TowerFolk;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/** 6.44.0: the approved guide looks exist, their geo ids match their files and their pictures match the geo's texture size. */
class GuideLooksTest {
    private static final String A = "src/main/resources/assets/anime_multiverse/";

    @Test
    void everyGuideLookIsComplete() throws Exception {
        assertEquals(6, GuideLooks.oldIds().size());
        JsonObject root = JsonParser.parseString(Files.readString(new File(A + "playermodel/looks_guide.json").toPath())).getAsJsonObject().getAsJsonObject("looks");
        for (String old : GuideLooks.oldIds()) {
            assertEquals("gd_" + old, GuideLooks.of(old));
            complete(root, GuideLooks.of(old));
        }
        assertNull(GuideLooks.of("yami_sukehiro"));
    }

    /** 7.41.0: the eight mages of the great tower have their files, and with the wizard they carry nine different magics that exist. */
    @Test
    void thePeopleOfTheTowerAreComplete() throws Exception {
        JsonObject root = JsonParser.parseString(Files.readString(new File(A + "playermodel/looks_guide.json").toPath())).getAsJsonObject().getAsJsonObject("looks");
        for (String id : TowerFolk.LOOKS) complete(root, id);
        assertEquals(8, new HashSet<>(TowerFolk.LOOKS).size());
        assertEquals(9, new HashSet<>(TowerFolk.MAGICS).size());
        assertEquals(TowerFolk.WIZARD, TowerFolk.MAGICS.size() - 1);
        String magics = Files.readString(new File("src/main/java/com/newuniverse/nusmp/blackclover/MagicType.java").toPath());
        for (String m : TowerFolk.MAGICS) assertTrue(magics.matches("(?s).*\\b" + m + "\\(.*"), m);
    }

    private static void complete(JsonObject root, String id) throws Exception {
        JsonObject look = root.getAsJsonObject(id);
        assertNotNull(look, id);
        assertTrue(new File(A + "textures/entity/playermodel/" + look.get("skin").getAsString() + ".png").isFile(), id + " skin");
        assertEquals(64, ImageIO.read(new File(A + "textures/entity/playermodel/" + look.get("skin").getAsString() + ".png")).getWidth());
        for (var e : look.getAsJsonArray("extras")) {
            String m = e.getAsJsonObject().get("model").getAsString(), t = e.getAsJsonObject().get("texture").getAsString();
            JsonObject g = JsonParser.parseString(Files.readString(new File(A + "geo/entity/" + m + ".geo.json").toPath())).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonObject("description");
            assertEquals("geometry." + m, g.get("identifier").getAsString());
            assertEquals(g.get("texture_width").getAsInt(), ImageIO.read(new File(A + "textures/entity/" + t + ".png")).getWidth(), m + " texture size");
            if (e.getAsJsonObject().get("glow").getAsBoolean()) assertTrue(new File(A + "textures/entity/" + t + "_glow.png").isFile(), m + " glow");
        }
    }
}
