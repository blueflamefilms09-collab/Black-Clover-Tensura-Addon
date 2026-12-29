package com.newuniverse.nusmp.client.geo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Black Asta's looks: every file client.mode.AstaOverlay names is there, the wings sit on the back at every level, and their three clips blend without a jump. */
class AstaWingsTest {
    private static final String R = "src/main/resources/assets/anime_multiverse/";

    private static JsonObject json(String path) throws Exception { try (Reader r = Files.newBufferedReader(Path.of(R + path))) { return JsonParser.parseReader(r).getAsJsonObject(); } }

    private static GeoModelData geo(String name) throws Exception { return GeoModelData.parse("anime_multiverse:geo/devils/" + name + ".geo.json", json("geo/devils/" + name + ".geo.json")); }

    private static int faces(GeoModelData m) {
        int n = 0;
        for (GeoModelData.Bone b : m.bones.values()) for (GeoModelData.Cube c : b.cubes) { if (c.drawCorners == null) c.prepareDraw(m, b); n += Integer.bitCount(c.drawMask); }
        return n;
    }

    @Test
    void theWingsStayAsDrawn_onTheBack() throws Exception {
        for (String w : new String[]{"a_r", "b_r", "b_l"}) for (String lod : new String[]{"", "_lod1", "_lod2"}) {
            GeoModelData m = geo("asta_wing_" + w + lod);
            assertFalse(WingFrame.groups(m).isEmpty(), w + lod + " has no wing bone");
            for (WingFrame.Group g : WingFrame.groups(m)) assertFalse(g.sweepsForward(), w + lod + " would be turned round: dz " + g.dz() + ", tip " + g.tipDz());
        }
    }

    @Test
    void everyFileIsThereAndTheFullFormStaysUnderItsFaces() throws Exception {
        int[] most = {1800, 852, 252};
        String[] lods = {"", "_lod1", "_lod2"};
        for (int l = 0; l < 3; l++) {
            int n = 0;
            for (String p : new String[]{"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"}) n += faces(geo("asta_overlay_" + p));
            for (String p : new String[]{"head", "arm_r", "arm_l", "leg_r", "leg_l"}) n += faces(geo("devil_asta_full_" + p + lods[l]));
            n += faces(geo("asta_wing_b_r" + lods[l])) + faces(geo("asta_wing_b_l" + lods[l]));
            assertTrue(n * 2 <= most[l], "level " + l + ": " + n * 2);
            geo("devil_asta_half_head" + lods[l]);
            for (String t : new String[]{"devil_asta_full", "devil_asta_half"}) picture(t + lods[l]);
        }
        geo("devil_asta_half_arm_r");
        for (String t : new String[]{"asta_half", "asta_full", "asta_wing_a", "asta_wing_b", "asta_hand_wide", "asta_hand_slim"}) picture(t);
        assertEquals(5, faces(geo("asta_hand_wide")));
        assertEquals(5, faces(geo("asta_hand_slim")));
    }

    private static void picture(String name) {
        assertTrue(Files.exists(Path.of(R + "textures/entity/devils/" + name + ".png")), name);
        assertTrue(Files.exists(Path.of(R + "textures/entity/devils/" + name + "_glow.png")), name + "_glow");
    }

    @Test
    void theClipsBlendByWeight() throws Exception {
        for (String w : new String[]{"a", "b"}) {
            GeoAnim anim = GeoAnim.parse(json("animations/devils/asta_wing_" + w + ".animation.json"));
            for (JsonObject o : new JsonObject[]{json("animations/devils/asta_wing_" + w + ".animation.json")}) assertFalse(o.toString().contains("\"scale\""), "the blend does not carry scale");
            GeoBlend blend = new GeoBlend("idle", "open", "fly");
            float t = 0.7f;
            float[] idle = anim.clip("idle").bones.get("wing_r").rotation.sample(t).clone(), open = anim.clip("open").bones.get("wing_r").rotation.sample(t).clone(), fly = anim.clip("fly").bones.get("wing_r").rotation.sample(t).clone();
            assertNotNull(blend.mix(anim, t, 0, 0));
            assertArrayEquals(idle, blend.turn("wing_r"), 1e-3f);
            blend.mix(anim, t, 1, 0);
            assertArrayEquals(open, blend.turn("wing_r"), 1e-3f);
            blend.mix(anim, t, 1, 1);
            assertArrayEquals(fly, blend.turn("wing_r"), 1e-3f);
            blend.mix(anim, t, 0.5f, 0);
            for (int k = 0; k < 3; k++) assertEquals((idle[k] + open[k]) / 2, blend.turn("wing_r")[k], 1e-3f);
        }
    }
}
