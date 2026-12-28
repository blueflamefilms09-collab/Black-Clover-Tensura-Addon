package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The tails of Storm Charge stay under their plan, fade to nothing, and the server sends what the client reads. */
class StormChargeTest {
    private static final float[][] EYES = {{0, 1.6f, -2.4f}, {4.6f, 2, 0.6f}, {0.1f, 6, 0.1f}, {0, 0, 0.01f}};

    private static MagicMesh look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        return m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int check(MagicMesh m, String what) {
        for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 12)) throw new AssertionError(what + ": " + m.pos[i]);
        return m.quads();
    }
    private static int held(int n, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int k = 0; k < 8; k++) for (float t = 0; t < 40; t += 0.5f) {
            StormCharge.lie = k / 4;
            StormCharge.draw(look(m, e, detail), n, t, k / 2 % 2, t - 30, 300 + t, k % 2 == 1);
            most = Math.max(most, check(m, n + " held at " + t));
        }
        return most;
    }
    private static int lash(int n, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int k = 0; k < 4; k++) for (float t = 0; t <= StormCharge.LASH; t += 0.25f) {
            StormCharge.foeZ = k < 2 ? 2 : 4; StormCharge.foeY = k < 2 ? 0.5f : 3; StormCharge.foe = k < 2 ? 0.5f : 2;
            StormCharge.lash(look(m, e, detail), n, t, 300 + t, k % 2 == 1);
            most = Math.max(most, check(m, n + " lash at " + t));
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int[] of = {1, 3, 9}, held = new int[3], lash = new int[3];
        for (int i = 0; i < 3; i++) { held[i] = held(of[i], 1); lash[i] = lash(of[i], 1); }
        String all = "storm " + java.util.Arrays.toString(held) + ' ' + java.util.Arrays.toString(lash) + " far " + held(3, 0.2f) + ' ' + lash(3, 0.2f);
        System.out.println(all);
        for (int i = 0; i < 3; i++) assertTrue(held[i] > 40 && held[i] <= 125 + 80 * of[i] && lash[i] <= 300 + 110 * of[i], all);
        MagicMesh m = new MagicMesh();
        StormCharge.draw(look(m, EYES[0], 1), 3, 50, 0, StormCharge.FADE, 300, false); StormCharge.lash(m, 3, StormCharge.LASH, 300, false);
        assertEquals(0, m.quads());
    }

    @Test
    void theServerSendsWhatTheClientReads() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("VIOLET, " + (int) StormCharge.LASH + ", -s.charges, p.getId(), t.getId()"));
        assertTrue(s.contains("p.position(), VIOLET, " + (20 + (int) StormCharge.FADE + 4) + ", s.charges"));        // a second, a little patience, the fading
    }
}
