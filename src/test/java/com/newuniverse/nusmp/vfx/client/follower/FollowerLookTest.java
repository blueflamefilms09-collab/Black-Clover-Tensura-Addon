package com.newuniverse.nusmp.vfx.client.follower;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The baked follower looks: every card named in the code has its three files, stands exactly as baked, keeps to the limits of faces, and has the pieces its moves take away. */
class FollowerLookTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse"), PICTURES = ASSETS.resolve("textures/entity/gacha/look");

    private static Map<String, FollowerLookData> all() throws IOException {
        Map<String, FollowerLookData> out = new TreeMap<>();
        try (var files = Files.list(ASSETS.resolve("follower_look"))) {
            for (Path f : files.toList()) try (var in = Files.newInputStream(f)) { out.put(f.getFileName().toString().replace(".look.gz", ""), FollowerLookData.read(in)); }
        }
        return out;
    }

    @Test
    void everyCardHasItsFiles() throws IOException {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/gacha/FollowerLook.java"));
        src = src.substring(src.indexOf("IDS = Set.of("), src.indexOf("WHOLE ="));
        Set<String> named = new HashSet<>();
        for (var m = java.util.regex.Pattern.compile("\"([a-z_]+)\"").matcher(src); m.find(); ) named.add(m.group(1));
        assertEquals(21, named.size());
        assertEquals(named, all().keySet());
        for (String id : named) assertTrue(Files.exists(PICTURES.resolve(id + ".png")) && Files.exists(PICTURES.resolve(id + "_look.png")), id);
    }

    @Test
    void facesStayWithinTheLimits() throws IOException {
        for (var e : all().entrySet()) {
            int whole = 0, far = 0;
            for (FollowerLookData.Run r : e.getValue().runs) {
                assertTrue(r.far <= r.mid && r.mid <= r.count, e.getKey());
                whole += r.count;
                if (!r.add) far += r.far;
                for (byte g : r.group) assertTrue(g >= 0 && g < e.getValue().groups(), e.getKey());
            }
            assertTrue(whole <= 2700 && far <= 430 && e.getValue().groups() <= FollowerLookPose.MAX, e.getKey() + " " + whole + " " + far);
        }
    }

    @Test
    void standsAsBakedAndNothingTearsWhileItMoves() throws IOException {
        FollowerLookPose p = new FollowerLookPose();
        for (var e : all().entrySet()) {
            FollowerLookData d = e.getValue();
            p.set(d, new float[18], 0f, 0f, false);
            for (int g = 0; g < d.groups(); g++) for (int k = 0; k < 12; k++) assertEquals(k % 5 == 0 ? 1f : 0f, p.m[g * 12 + k], 1e-5f, e.getKey() + " " + d.name(g));
            for (int t = 0; t < 400; t += 7) {
                float[] limb = d.rest.clone();
                limb[FollowerFxData.LEG_R * 3] = (float) Math.sin(t * 0.3) * 1.2f;
                limb[FollowerFxData.LEG_L * 3] = -limb[FollowerFxData.LEG_R * 3];
                p.set(d, limb, t + 0.5f, 1f, true);
                for (int g = 0; g < d.groups(); g++) for (int r = 0; r < 3; r++) {
                    int o = g * 12 + r * 4;
                    assertEquals(1f, p.m[o] * p.m[o] + p.m[o + 1] * p.m[o + 1] + p.m[o + 2] * p.m[o + 2], 1e-3f, e.getKey() + " " + d.name(g));
                    assertTrue(Math.abs(p.m[o + 3]) < 6f, e.getKey() + " " + d.name(g) + " drifts off at " + t);
                }
            }
        }
    }

    @Test
    void wheelsClickAndStandStill() {
        assertEquals(10f, FollowerLookPose.clicks(10f, 10), 1e-4f);
        assertEquals(20f, FollowerLookPose.clicks(13f, 10), 1e-4f);
        assertEquals(20f, FollowerLookPose.clicks(19.9f, 10), 1e-4f);
    }

    /** The breath of the dragon opens the jaw, and the jaw closes again once the move no longer turns it. */
    @Test
    void aMoveTurnsTheGroupItNames() throws IOException {
        FollowerLookData d = all().get("primordial_dragon");
        FollowerFxData fx;
        try (var in = Files.newInputStream(ASSETS.resolve("follower_fx/primordial_first_fire_breath.fx.gz"))) { fx = FollowerFxData.read(in); }
        int jaw = 0;
        while (!d.name(jaw).equals("jaw")) jaw++;
        FollowerLookPose p = new FollowerLookPose();
        p.cast[jaw * 3] = fx.slide(fx.turns.get("jaw"), 0, 45f);
        p.set(d, new float[18], 0f, 0f, false);
        assertEquals(26 - 14, Math.toDegrees(Math.atan2(p.m[jaw * 12 + 9], p.m[jaw * 12 + 10])), 1.5);
        java.util.Arrays.fill(p.cast, 0f);
        p.set(d, new float[18], 0f, 0f, false);
        assertEquals(1f, p.m[jaw * 12 + 10], 1e-5f);
    }

    @Test
    void movesTakeAwayPiecesThatExist() throws IOException {
        Set<String> pieces = new HashSet<>();
        for (FollowerLookData d : all().values()) for (int g = 0; g < d.groups(); g++) pieces.add(d.name(g));
        try (var files = Files.list(ASSETS.resolve("follower_fx"))) {
            for (Path f : files.toList()) try (var in = Files.newInputStream(f)) {
                FollowerFxData d = FollowerFxData.read(in);
                for (FollowerFxData.Away a : d.away) assertTrue(pieces.contains(a.group()), f.getFileName() + " " + a.group());
                assertTrue(pieces.containsAll(d.turns.keySet()), f.getFileName() + " " + d.turns.keySet());
            }
        }
    }
}
