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

    /** The game's turn in the y-up frame: Rz(rz) Ry(ry) Rx(rx) (GeoDraw.rotate under the y flip). */
    private static double[] rotate(double[] v, double[] r) {
        double x = Math.toRadians(r[0]), y = Math.toRadians(r[1]), z = Math.toRadians(r[2]);
        double[] a = {v[0], v[1] * Math.cos(x) - v[2] * Math.sin(x), v[1] * Math.sin(x) + v[2] * Math.cos(x)};
        double[] b = {a[0] * Math.cos(y) + a[2] * Math.sin(y), a[1], -a[0] * Math.sin(y) + a[2] * Math.cos(y)};
        return new double[]{b[0] * Math.cos(z) - b[1] * Math.sin(z), b[0] * Math.sin(z) + b[1] * Math.cos(z), b[2]};
    }

    private static double[] arr(JsonArray a) { return new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()}; }
}
