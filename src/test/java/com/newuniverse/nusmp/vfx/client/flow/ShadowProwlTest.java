package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shadow Prowl stays under its plan for every foe and room, leaves nothing behind, and the server sends what the client reads. */
class ShadowProwlTest {
    private static final float[][] EYES = {{0, 1.6f, 0.1f}, {4.6f, 2, 0.6f}, {0.1f, 6, 0.1f}, {-3, 0.5f, -2}, {0, 1.6f, -2.4f}};
    private static final float[][] FOES = {{1, 0.3f}, {0.5f, 0.7f}, {1.22f, 0.975f}, {2.5f, 1.5f}};

    private static void look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int check(MagicMesh m, float t) {
        for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 12)) throw new AssertionError("at " + t + ": " + m.pos[i]);
        return m.quads();
    }
    private static int vanish(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int own = 0; own < 2; own++) for (float t = 0; t <= ShadowProwl.TICKS; t += 0.25f) { look(m, e, detail); ShadowProwl.vanish(m, t, own == 1); most = Math.max(most, check(m, t)); }
        return most;
    }
    private static int strike(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] f : FOES) for (int k = 0; k < 4; k++) for (float t = 0; t <= ShadowProwl.HIT; t += 0.25f) {
            ShadowProwl.foe = f[0]; ShadowProwl.wide = f[1]; ShadowProwl.big = k % 2 == 0 ? ShadowProwl.size(f[0]) : 0.5f; ShadowProwl.back = k / 2 == 0 ? f[1] + 0.3f : 2.3f; ShadowProwl.mine = k == 3;
            look(m, e, detail); ShadowProwl.strike(m, t); most = Math.max(most, check(m, t));
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int[] n = {vanish(1), vanish(0.5f), vanish(0.2f), strike(1), strike(0.5f), strike(0.2f)};
        String all = "prowl " + java.util.Arrays.toString(n);
        System.out.println(all);
        for (int x : n) assertTrue(x > 60 && x <= 650, all);                                         // 2600 vertices are planned
        MagicMesh m = new MagicMesh();
        look(m, EYES[1], 1); ShadowProwl.vanish(m, ShadowProwl.TICKS, false); ShadowProwl.strike(m, ShadowProwl.HIT);
        assertEquals(0, m.quads());
        assertEquals(1, ShadowProwl.sunk(ShadowProwl.GONE));
    }

    @Test
    void theMiddleOfYourViewStaysFree() {
        MagicMesh m = new MagicMesh();
        for (float t = 0; t < 400; t += 1.5f) {
            m.begin(0, 0, 1, 1, 0, 0, 0, 1, 0, 1, 1);
            ShadowProwl.edge(m, 0, 0, 0, 1, 1, t, 1);
            assertEquals(240, m.quads());
            for (int i = 0; i < m.quads() * 4; i++) assertTrue((m.col[i] >>> 24) == 0 || Math.hypot(m.pos[i * 3], m.pos[i * 3 + 1]) > 0.7, "dark in the middle at " + t);
        }
    }

    @Test
    void theServerSendsWhatTheClientReads() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("VIOLET, " + (int) ShadowProwl.TICKS + ", c.prowlSeconds, p.getId()"));
        assertTrue(s.contains("t.position(), p.position(), VIOLET, " + (int) ShadowProwl.HIT + ", 0, t.getId(), p.getId()"));
    }
}
