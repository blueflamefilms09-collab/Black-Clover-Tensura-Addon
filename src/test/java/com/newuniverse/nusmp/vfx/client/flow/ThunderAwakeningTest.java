package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Black Cat's awakening and aura: within the limit of faces from every side, also when the cat has run off, and no broken corner. */
class ThunderAwakeningTest {
    /** Eye positions: before it, close, above, behind, right under the head. */
    private static final float[][] EYES = {{6.6f, 4.6f, 11}, {0.4f, 1.6f, -3}, {-9, 14, 2}, {0.1f, 1.6f, 0.1f}, {2, 2.2f, -9}, {0, 3, 6}};
    private static final float[][] CATS = {{0, 0, 0}, {18, -3, 22}, {-31, 4, 0}};

    private static int most(float detail, boolean aura, boolean own) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] cat : CATS) for (float t = 0; t < ThunderAwakening.TICKS; t += 0.75f) {
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
            if (aura) ThunderAwakening.aura(m, t * 290, 1, own); else ThunderAwakening.draw(m, t, cat[0], cat[1], cat[2]);
            most = Math.max(most, m.quads());
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError("at " + t + ": " + m.pos[i]);
        }
        return most;
    }

    @Test
    void facesStayUnderTheLimit() {
        int first = most(1, false, false), next = most(0.5f, false, false), crowd = most(0.2f, false, false), worn = most(1, true, false), own = most(1, true, true), many = most(0.2f, true, false);
        String all = "awakening " + first + " " + next + " " + crowd + ", aura " + worn + " own " + own + " " + many;
        System.out.println(all);
        assertTrue(first > 1500 && first < MagicMesh.MAX_QUADS, all);                               // at the limit the mesh would drop pieces
        assertTrue(next <= 1900 && crowd <= 1500, all);
        assertTrue(worn > 100 && worn <= 700 && own > 20 && own < worn && many <= 350, all);
    }

    @Test
    void theLightComesBack() {
        assertTrue(ThunderAwakening.gloom(0) == 0 && ThunderAwakening.gloom(44) > 0.95f && ThunderAwakening.gloom(ThunderAwakening.TICKS) == 0);
    }

    @Test
    void theServerSendsItsWholeLength() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatAwakening.java"));
        assertTrue(s.contains("VfxShape.BLACK_THUNDER_BURST, p, p.position().add(Vec3.directionFromRotation(0, p.getYRot())), VIOLET, " + ThunderAwakening.TICKS + ", 1.0F)"));
    }
}
