package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Predator Mark stays under its plan for every foe, falls to nothing, and the server sends what the client reads. */
class PredatorMarkTest {
    private static final float[][] EYES = {{0, 1.6f, -2.4f}, {4.6f, 2, 0.6f}, {0.1f, 6, 0.1f}, {-3, 0.5f, -2}}, FOES = {{1, 0.3f}, {0.5f, 0.7f}, {1.22f, 0.975f}, {2.5f, 1.5f}, {0.3f, 0.15f}};

    private static MagicMesh look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        return m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int most(float detail, float from, float to, float gone) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] f : FOES) for (int n = 1; n <= 5; n++) for (int fresh = 0; fresh < 2; fresh++) for (float t = from; t <= to; t += 0.25f) {
            PredatorMark.foe = f[0]; PredatorMark.deep = 1.4f * f[1] + 0.3f; PredatorMark.s = PredatorMark.size(f[0], f[1]);
            PredatorMark.draw(look(m, e, detail), n, fresh == 1, t, gone < 0 ? -1 : t - from, 500 + t);
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 12)) throw new AssertionError(n + " at " + t + ": " + m.pos[i]);
            most = Math.max(most, m.quads());
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int[] n = {most(1, 0, 12, -1), most(0.5f, 0, 12, -1), most(0.2f, 0, 12, -1), most(1, 12, 80, -1), most(0.5f, 12, 80, -1), most(0.2f, 12, 80, -1), most(1, 60, 74, 0)};
        String all = "mark " + java.util.Arrays.toString(n);
        System.out.println(all);
        for (int i = 0; i < n.length; i++) assertTrue(n[i] > 60 && n[i] <= (i < 3 ? 700 : 500), all);        // 2800, then 2000 vertices are planned
        MagicMesh m = new MagicMesh();
        PredatorMark.draw(look(m, EYES[0], 1), 5, true, 80, PredatorMark.ASH, 500);
        assertEquals(0, m.quads());
    }

    @Test
    void theServerSendsWhatTheClientReads() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("VIOLET, c.markSeconds * 20 + " + (int) PredatorMark.ASH + ", Math.min(5, stacks)"));
        assertTrue(s.contains("CAT_PREDATOR_MARK.ordinal(), t.position(), t.position(), VIOLET, 1, 0, t.getId(), p.getId()"));
    }
}
