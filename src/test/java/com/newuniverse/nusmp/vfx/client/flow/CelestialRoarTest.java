package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The tiger of stars and the chains of Celestial Roar stay under their plan, end when they should, and the server sends what the client reads. */
class CelestialRoarTest {
    private static final float[][] EYES = {{0, 1.6f, -8}, {9, 3, 0.6f}, {0.1f, 6, 9}, {0, 1.62f, 0.01f}, {0.4f, 1.6f, 0.2f}};

    private static MagicMesh look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        return m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int check(MagicMesh m, float most, String what) {
        for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < most)) throw new AssertionError(what + ": " + m.pos[i]);
        return m.quads();
    }
    private static void stand(boolean own, float reach) {
        CelestialRoar.hx = own ? 0.2f : 0; CelestialRoar.hy = own ? 3.75f : 4.7f; CelestialRoar.hz = own ? 7.2f : 0.3f; CelestialRoar.size = own ? 1.6f : 1.75f; CelestialRoar.turn = own ? 2.72f : 0; CelestialRoar.bow = own ? 0.12f : 0.28f; CelestialRoar.reach = reach;
        for (int i = 0; i < CelestialRoar.LEVEL.length; i++) CelestialRoar.LEVEL[i] = i % 5 - 2;
    }
    private static int roar(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int k = 0; k < 4; k++) for (float t = 0; t < CelestialRoar.TICKS; t += 0.25f) {
            stand(k % 2 == 1, k < 2 ? 8 : 24);
            CelestialRoar.draw(look(m, e, detail), t, k % 2 == 1);
            most = Math.max(most, check(m, 40, "roar at " + t));
        }
        return most;
    }
    private static int chain(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int k = 0; k < 4; k++) for (float t = 0; t < 108; t += 0.5f) {
            CelestialRoar.chain(look(m, e, detail), t, 12 + 2 * k, 100, k < 2 ? 0.3f : 1.5f, k < 2 ? 1.9f : 4, 2, 4, -5, k);
            most = Math.max(most, check(m, 12, "chain at " + t));
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int near = roar(1), half = roar(0.5f), far = roar(0.2f), held = chain(1), some = chain(0.5f), little = chain(0.2f);
        String all = "roar " + near + ' ' + half + ' ' + far + " chain " + held + ' ' + some + ' ' + little;
        System.out.println(all);
        assertTrue(near > 600 && near <= 1700 && far <= 900 && held > 60 && held <= 190 && some <= 95 && little <= 90, all);
    }

    @Test
    void oneStarGoesOutEachSecond() {
        MagicMesh m = new MagicMesh();
        int[] left = new int[5];
        for (int i = 0; i < 5; i++) { CelestialRoar.chain(look(m, EYES[0], 1), 30 + 17 * i, 14, 100, 0.3f, 1.9f, 0, 4, 0, 1); left[i] = m.quads(); }      // 30, 47, 64, 81, 98: five stars .. one
        for (int i = 0; i < 4; i++) assertTrue(left[i + 1] < left[i] && left[i + 1] > 0, java.util.Arrays.toString(left));
        CelestialRoar.chain(look(m, EYES[0], 1), 108.1f, 14, 100, 0.3f, 1.9f, 0, 4, 0, 1);
        assertEquals(0, m.quads());
        stand(false, 8); CelestialRoar.draw(m, CelestialRoar.TICKS, false);
        assertEquals(0, m.quads());
        assertEquals(0, CelestialRoar.turn, "the head is given back as it was");
    }

    @Test
    void theVoiceReachesNearFoesFirst() {
        CelestialRoar.reach = 8;
        for (float d = 0; d < 8; d++) assertTrue(CelestialRoar.when(d) < CelestialRoar.when(d + 1));
        assertEquals(CelestialRoar.ROAR, CelestialRoar.when(0)); assertEquals(CelestialRoar.ROAR + 9, CelestialRoar.when(30));
    }

    @Test
    void theServerSendsWhatTheClientReads() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("VIOLET, " + (int) CelestialRoar.TICKS + ", power, -1, p.getId()"));
        assertTrue(s.contains("c.roarSeconds * 20 + " + (int) CelestialRoar.FADE + ", -power, t.getId(), p.getId()"));
    }
}
