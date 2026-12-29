package com.newuniverse.nusmp.client.geo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the Rhinoceros Armor is drawn round every wearer near you, so its three models, its clips and its switch are held to what {@code RhinoArmour} promises. */
class RhinoArmourTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse"), AURA = Path.of("src/main/java/com/newuniverse/nusmp/client/aura");

    private static JsonObject json(String f) throws Exception { return JsonParser.parseString(Files.readString(ASSETS.resolve(f))).getAsJsonObject(); }
    private static GeoModelData model(String s) throws Exception { return GeoModelData.parse(s, json("geo/entity/spirit_rhino_armor" + s + ".geo.json")); }
    private static int faces(GeoModelData m) {
        int n = 0;
        for (var b : m.bones.values()) for (var c : b.cubes) for (float[] uv : c.uv) if (uv != null) n++;
        return n;
    }

    @Test
    void theFacesOfTheThreeModelsStayInTheirBudget() throws Exception {
        assertTrue(faces(model("")) + faces(model("_light")) <= 494);
        assertTrue(faces(model("_lod1")) <= 376);
        assertTrue(faces(model("_lod2")) <= 82);
    }

    @Test
    void theClipsAreThereAndLastAsLongAsTheCodeSays() throws Exception {
        GeoAnim a = GeoAnim.parse(json("animations/entity/spirit_rhino_armor.animation.json"));
        assertEquals(12f / 20, a.clip("appear").length, 1e-4);
        assertEquals(11f / 20, a.clip("vanish").length, 1e-4);
        assertFalse(a.clip("appear").loop || a.clip("vanish").loop);
        assertTrue(a.clip("idle").loop && a.clip("walk").loop && a.clip("charge").loop);
        assertEquals(a.clip("idle").length, GeoAnim.parse(json("animations/entity/spirit_rhino_armor_light.animation.json")).clip("idle").length, 1e-4);
    }

    @Test
    void theOldRhinocerosStaysUntilTheSwitchIsOn() throws Exception {
        String s = Files.readString(AURA.resolve("BeastAura.java"));
        assertTrue(s.contains("SpellArts.shown(\"beast\")) RhinoArmour.paint(c);") && s.contains("else rhino(c, f);"));
    }

    @Test
    void aFrameMakesNoObjects() throws Exception {
        String s = Files.readString(AURA.resolve("RhinoArmour.java")), paint = s.substring(s.indexOf("static void paint("));
        assertFalse(paint.contains("new ") || paint.contains("GeoSpec.of") || paint.contains("->"), "the draw runs every frame for every wearer");
    }
}
