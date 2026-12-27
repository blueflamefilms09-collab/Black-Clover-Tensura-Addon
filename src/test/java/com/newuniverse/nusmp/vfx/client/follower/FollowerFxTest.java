package com.newuniverse.nusmp.vfx.client.follower;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The baked follower effects: every move has its file, the game's player draws what the approved pictures drew, and no effect passes the limit of faces. */
class FollowerFxTest {
    private static final Path DIR = Path.of("src/main/resources/assets/anime_multiverse/follower_fx");
    /** Their followers have a look and this one move, and no kit yet: take the name out when its kit goes in. */
    private static final Set<String> NO_KIT = Set.of("wtree_the_tree_still_stands", "totality_path_of_totality", "heavenpiercer_breach_of_heaven", "primordial_first_fire_breath", "firstdawn_lotus_of_first_light", "wtree_the_tree_goes_home");
    private static final Map<String, FollowerFxData> READ = new HashMap<>();

    private static FollowerFxData data(String id) {
        return READ.computeIfAbsent(id, k -> {
            try (var in = Files.newInputStream(DIR.resolve(k + ".fx.gz"))) { return FollowerFxData.read(in); } catch (IOException e) { throw new AssertionError(k, e); }
        });
    }

    private static Map<String, Integer> table() throws IOException {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/kit/FollowerFx.java"));
        src = src.substring(src.indexOf("String TABLE ="), src.indexOf("int MARKS"));
        Map<String, Integer> out = new HashMap<>();
        for (Matcher m = Pattern.compile("([a-z_]+):(\\d+)").matcher(src); m.find(); ) out.put(m.group(1), Integer.parseInt(m.group(2)));
        return out;
    }

    private static void stand(FollowerFxMesh m, FollowerFxData d) {
        for (int i = 0; i < FollowerFxMesh.MARKS; i++) {
            m.has[i] = i < d.places.length / 2;
            if (m.has[i]) { m.foe[i * 3] = d.places[i * 2]; m.foe[i * 3 + 1] = 0; m.foe[i * 3 + 2] = d.places[i * 2 + 1]; }
        }
    }

    @Test
    void everyMoveHasItsFileItsLengthAndItsRow() throws IOException {
        Map<String, Integer> table = table();
        assertEquals(58, table.size());
        assertTrue(table.size() <= 64, "the number of the move has 6 bits");
        Set<String> files = new HashSet<>();
        try (var s = Files.list(DIR)) { s.filter(Files::isRegularFile).map(p -> p.getFileName().toString().replace(".fx.gz", "")).filter(n -> !n.endsWith("_shoot") && !n.endsWith("_idle")).forEach(files::add); }
        assertEquals(table.keySet(), files);
        StringBuilder rows = new StringBuilder();
        for (String r : List.of("Sr", "Ssr", "Sssr", "Ur", "Sur")) rows.append(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/kit/KitRows" + r + ".java")));
        for (var e : table.entrySet()) {
            assertTrue(rows.indexOf("a(\"" + e.getKey() + "\"") >= 0 || NO_KIT.contains(e.getKey()), "no active " + e.getKey());
            assertEquals(e.getValue(), data(e.getKey()).ticks, e.getKey());
        }
    }

    /** What the setting for the earlier looks brings back: only files that have a newer one beside them. */
    @Test
    void theFirstFilesStillRead() throws IOException {
        for (String dir : List.of("follower_fx", "follower_look", "textures/entity/gacha/look")) try (var s = Files.list(Path.of("src/classic/resources/assets/anime_multiverse", dir, "first"))) {
            for (Path p : s.toList()) {
                assertTrue(Files.exists(DIR.resolveSibling(dir).resolve(p.getFileName())), p.toString());
                if (dir.equals("follower_fx")) try (var in = Files.newInputStream(p)) { assertTrue(FollowerFxData.read(in).ticks > 0, p.toString()); }
                if (dir.equals("follower_look")) try (var in = Files.newInputStream(p)) { assertTrue(FollowerLookData.read(in).groups() > 0, p.toString()); }
            }
        }
    }

    @Test
    void theGameDrawsWhatThePicturesDrew() throws IOException {
        FollowerFxMesh m = new FollowerFxMesh();
        List<String> bad = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of("src/test/resources/follower_fx_golden.txt"))) {
            String[] f = line.split(" ");
            FollowerFxData d = data(f[0]);
            stand(m, d);
            m.begin(Float.parseFloat(f[2]), Float.parseFloat(f[3]), Float.parseFloat(f[4]), 1f);
            m.play(d, Float.parseFloat(f[1]), Math.max(1f, d.target), 0f);
            double area = 0, light = 0;
            for (int i = 0; i < m.quads(); i++) {
                float[] p = m.pos;
                int k = i * 12;
                double ax = p[k + 6] - p[k], ay = p[k + 7] - p[k + 1], az = p[k + 8] - p[k + 2], bx = p[k + 9] - p[k + 3], by = p[k + 10] - p[k + 4], bz = p[k + 11] - p[k + 5];
                area += 0.5 * Math.sqrt(Math.pow(ay * bz - az * by, 2) + Math.pow(az * bx - ax * bz, 2) + Math.pow(ax * by - ay * bx, 2));
                for (int c = 0; c < 4; c++) { int x = m.col[i * 4 + c]; light += ((x >> 16 & 255) + (x >> 8 & 255) + (x & 255)) / 12.0; }
            }
            light /= Math.max(1, m.quads());
            int quads = Integer.parseInt(f[5]);
            double wantArea = Double.parseDouble(f[6]), wantLight = Double.parseDouble(f[7]);
            // faces seen edge-on may fall either way; two effects ask in the pictures where the camera is and are baked right for every side (PATCH in bake_fx.py)
            boolean anySide = f[0].equals("hollow_orbit_ring_ward") || f[0].equals("lunar_eclipse");
            if (Math.abs(m.quads() - quads) > 3 + quads * (anySide ? 0.3 : 0.08) || Math.abs(area - wantArea) > 0.3 + wantArea * 0.1 || Math.abs(light - wantLight) > (anySide ? 20 : 5))
                bad.add(line + "  ->  " + m.quads() + " " + String.format("%.2f %.1f", area, light) + " " + m.halos());
        }
        assertEquals("", String.join("\n", bad));
    }

    @Test
    void noEffectPassesTheLimitsFromAnySide() throws IOException {
        FollowerFxMesh m = new FollowerFxMesh();
        List<String> over = new ArrayList<>();
        for (String id : table().keySet()) {
            FollowerFxData d = data(id);
            stand(m, d);
            int most = 0, halos = 0;
            for (float t = 0; t < d.ticks + 1; t += 0.5f) for (int a = 0; a < 6; a++) {
                m.begin((float) Math.sin(a) * 16, 3 + a, 6 + (float) Math.cos(a) * 16, 1f).play(d, t, Math.max(1f, d.target), 0f);
                most = Math.max(most, m.quads());
                halos = Math.max(halos, m.halos());
                for (int i = 0; i < m.quads() * 12; i++) assertTrue(Float.isFinite(m.pos[i]), id);
            }
            if (most > 420 || halos >= FollowerFxMesh.MAX_HALOS) over.add(id + " " + most + " faces " + halos + " lights");
        }
        assertEquals("", String.join("\n", over));
    }

    /** The flowing magic never fills its limit (what comes last would silently be missing), stands on real numbers, and is there for moves that exist. */
    @Test
    void theFlowingMagicFits() throws IOException {
        MagicMesh m = new MagicMesh();
        Map<String, Integer> table = table();
        List<String> over = new ArrayList<>();
        for (String id : com.newuniverse.nusmp.vfx.client.follower.magic.MagicMoves.all()) {
            assertTrue(table.containsKey(id), id);
            int most = 0;
            for (int places = 0; places <= 4; places += 4) for (float t = 0; t < table.get(id) + 1; t += 1) for (int a = 0; a < 3; a++) {
                m.begin((float) Math.sin(a * 2) * 12, 3, 4 + (float) Math.cos(a * 2) * 12, 1, 0, 0, 0, 1, 0, 1, 1);
                m.places = places;
                for (int i = 0; i < places; i++) { m.place[i * 3] = 4 - i * 2; m.place[i * 3 + 2] = 3; }
                assertTrue(com.newuniverse.nusmp.vfx.client.follower.magic.MagicMoves.draw(id, m, t), id);
                most = Math.max(most, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) assertTrue(Float.isFinite(m.pos[i]), id);
            }
            if (most >= MagicMesh.MAX_QUADS) over.add(id + " " + most);
        }
        assertEquals("", String.join("\n", over));
    }

    /** A target that stands elsewhere: what is drawn at the target goes with it, what is drawn at the hand stays. A mark nobody stands on is not drawn. */
    @Test
    void theEffectEndsOnTheRealTarget() {
        FollowerFxMesh m = new FollowerFxMesh();
        FollowerFxData d = data("winter_maw_bite");
        float[] near = middle(m, d, 5f, 0f), far = middle(m, d, 10f, 0f), high = middle(m, d, 10f, 2f);
        assertEquals(5f, far[2] - near[2], 0.8f);
        assertEquals(2f, high[1] - far[1], 0.3f);
        FollowerFxData v = data("cosmic_barrage");
        java.util.Arrays.fill(m.has, false);
        m.begin(8, 4, -8, 1f).play(v, 26, 1f, 0f);
        int none = m.quads();
        stand(m, v);
        m.begin(8, 4, -8, 1f).play(v, 26, 1f, 0f);
        assertTrue(m.quads() > none);
    }

    private static float[] middle(FollowerFxMesh m, FollowerFxData d, float dist, float rise) {
        stand(m, d);
        m.begin(30, 12, 8, 1f).play(d, 24, dist, rise);
        float[] s = new float[3];
        for (int i = 0; i < m.quads() * 12; i++) s[i % 3] += m.pos[i] / (m.quads() * 4);
        return s;
    }
}
