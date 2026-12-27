package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Black Thunder Fang: within the limit of faces from every side and on every foe, almost nothing once only the marks are left, and no broken corner. */
class ThunderFangTest {
    private static final float[][] EYES = {{0, 1.6f, -3}, {5, 2.3f, -1}, {-3, 3, -5}, {0.1f, 1.6f, 0.1f}, {0, 9, 0.5f}, {2, 0.3f, 4}};
    /** tall, deep: a person, a spider, a cow, a giant. */
    private static final float[][] FOES = {{2, 0.3f}, {0.5f, 0.4f}, {1.2f, 0.4f}, {2, 0.4f}};

    private static int most(float detail, float from, float to) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] foe : FOES) for (float t = from; t < to; t += 0.5f) {
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
            ThunderFang.tall = foe[0]; ThunderFang.deep = foe[1]; ThunderFang.turn = t * 0.1f;
            ThunderFang.draw(m, t, 100, e == EYES[0]);
            most = Math.max(most, m.quads());
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 20)) throw new AssertionError("at " + t + ": " + m.pos[i]);
        }
        ThunderFang.tall = 2; ThunderFang.deep = 0.3f; ThunderFang.turn = 0;
        return most;
    }

    @Test
    void facesStayUnderTheLimit() {
        int first = most(1, 0, 101), next = most(0.5f, 0, 101), crowd = most(0.2f, 0, 101), marks = most(1, ThunderFang.GONE, 101);
        String all = "fang " + first + " " + next + " " + crowd + ", marks " + marks;
        System.out.println(all);
        assertTrue(first > 1000 && first < MagicMesh.MAX_QUADS, all);
        assertTrue(next <= 1900 && crowd <= 1500 && marks > 10 && marks <= 100, all);              // 400 vertices are planned for the marks
    }

    @Test
    void nothingIsLeftWhenTheFoeCanHealAgain() {
        MagicMesh m = new MagicMesh();
        m.begin(0, 1.6f, -3, 1, 0, 0, 0, 1, 0, 1, 1);
        ThunderFang.draw(m, 100, 100, false);
        assertTrue(m.quads() == 0, m.quads() + " faces");
    }

    @Test
    void theServerKeepsItOnTheFoeAsLongAsItCannotHeal() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatAwakening.java"));
        assertTrue(s.contains("Math.clamp(c.fangHealStopSeconds * 20L, 32, 600)") && s.contains("t.getId(), p.getId())") && ThunderFang.GONE < 32);
    }
}
