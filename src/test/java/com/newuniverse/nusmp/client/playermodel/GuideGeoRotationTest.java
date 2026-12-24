package com.newuniverse.nusmp.client.playermodel;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 6.48.2: the guide's preview renderer turns cubes with (-rx, ry, -rz), the game (GeoDraw.rotate) with (rx, ry, rz) in the y-up frame, so the guide's Asta spikes were drawn about half as wide in
 * the game (owner screenshot). The gd_ models now carry the game's convention. Checks the sideways spread of Asta's spikes under the game's rotation: it must be the guide's ~18 px (preview: +-9.3).
 */
class GuideGeoRotationTest {
    @Test
    void astaSpikesSpreadAsWideAsInTheGuidePreview() throws IOException {
        JsonObject geo = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/geo/entity/pmx_gd_asta_spikes.geo.json")))
                .getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        double max = 0;
        for (var be : geo.getAsJsonArray("bones")) for (var ce : be.getAsJsonObject().getAsJsonArray("cubes")) {
            JsonObject c = ce.getAsJsonObject();
            double[] o = arr(c.getAsJsonArray("origin")), s = arr(c.getAsJsonArray("size")), r = arr(c.getAsJsonArray("rotation")), p = arr(c.getAsJsonArray("pivot"));
            for (int i = 0; i < 8; i++) {
                double[] v = {o[0] + s[0] * (i & 1) - p[0], o[1] + s[1] * (i >> 1 & 1) - p[1], o[2] + s[2] * (i >> 2 & 1) - p[2]};
                max = Math.max(max, Math.abs(rotate(v, r)[0] + p[0]));
            }
        }
        assertTrue(max > 8.5, "spread " + max);
    }

    /** 7.30.0: Goku's hair shipped with the preview's signs (half as wide, the Super Saiyan 3 mane through his chest); every guide model must keep the game's: spikes spread wide, capes and manes hang behind. */
    @Test
    void gokuHairSpreadsAndCapesHangBehind() throws IOException {
        for (String f : new String[]{"pmx_goku_cc_base_hair", "pmx_goku_cc_super_saiyan_hair", "pmx_goku_cc_ultra_instinct_sign_hair"}) assertTrue(reach(f, 0)[1] > 8, f + " spread");
        for (String f : new String[]{"pmx_goku_cc_super_saiyan_3_hair", "pmx_gd_lucius", "pmx_gd_sinbad"}) {
            double[] z = reach(f, 2);
            assertTrue(z[1] > 5 && z[1] > -z[0] - 6, f + " hangs behind him: z " + z[0] + ".." + z[1]);
        }
    }

    /** The avatars' outfits, hats and hair were baked with the preview's signs: the bard's plume hung down and the harpy's crest leant over her face. */
    @Test
    void avatarPartsLeanTheWayThePreviewShowed() throws IOException {
        assertTrue(reach("pmx_avatar_hat_bard", 1)[1] > 37, "the bard's plume rises over the cap: y " + reach("pmx_avatar_hat_bard", 1)[1]);
        assertTrue(reach("pmx_avatar_harpy", 2)[0] > -3.5, "the harpy's crest leans back: z " + reach("pmx_avatar_harpy", 2)[0]);
        assertTrue(reach("pmx_avatar_cut_high_ponytail", 1)[1] < 36, "the high ponytail falls from its tie: y " + reach("pmx_avatar_cut_high_ponytail", 1)[1]);
        assertTrue(reach("../../gacha_armour/class_skyfletch", 2)[1] > 4.5, "the Skyfletch helmet's wings sweep back: z " + reach("../../gacha_armour/class_skyfletch", 2)[1]);      // GachaBodyParts turns the same way as GeoDraw
    }

    /** Smallest and largest coordinate of a model's turned cubes on one axis (0 x, 1 y, 2 z; the front is -z). */
    private static double[] reach(String file, int axis) throws IOException {
        double lo = 99, hi = -99;
        JsonObject geo = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/geo/entity/" + file + ".geo.json"))).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        for (var be : geo.getAsJsonArray("bones")) for (var ce : be.getAsJsonObject().getAsJsonArray("cubes")) {
            JsonObject c = ce.getAsJsonObject();
            if (!c.has("rotation")) continue;
            double[] o = arr(c.getAsJsonArray("origin")), s = arr(c.getAsJsonArray("size")), r = arr(c.getAsJsonArray("rotation")), p = arr(c.getAsJsonArray("pivot"));
            for (int i = 0; i < 8; i++) {
                double q = rotate(new double[]{o[0] + s[0] * (i & 1) - p[0], o[1] + s[1] * (i >> 1 & 1) - p[1], o[2] + s[2] * (i >> 2 & 1) - p[2]}, r)[axis] + p[axis];
                lo = Math.min(lo, q); hi = Math.max(hi, q);
            }
        }
        return new double[]{lo, hi};
    }

    /** The game's turn in the y-up frame: Rz(rz) Ry(ry) Rx(rx) (GeoDraw.rotate under the y flip). */
    private static double[] rotate(double[] v, double[] r) {
        double x = Math.toRadians(r[0]), y = Math.toRadians(r[1]), z = Math.toRadians(r[2]);
        double[] a = {v[0], v[1] * Math.cos(x) - v[2] * Math.sin(x), v[1] * Math.sin(x) + v[2] * Math.cos(x)};
        double[] b = {a[0] * Math.cos(y) + a[2] * Math.sin(y), a[1], -a[0] * Math.sin(y) + a[2] * Math.cos(y)};
        return new double[]{b[0] * Math.cos(z) - b[1] * Math.sin(z), b[0] * Math.sin(z) + b[1] * Math.cos(z), b[2]};
    }

    private static double[] arr(JsonArray a) { return new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()}; }
}
