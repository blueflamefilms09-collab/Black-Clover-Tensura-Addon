package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Blackbolt Step: within the limit of faces from every side, on every way it can run, and no broken corner. */
class ThunderStepTest {
    private static final float[][] EYES = {{0, 1.6f, -3}, {5, 2.3f, 4}, {-3, 3, -5}, {0.1f, 1.6f, 8.1f}, {0, 9, 4.5f}, {2, 0.3f, 4}};
    /** far, rise: the usual one, half a block, straight up, straight down, the longest, one with a climb. */
    private static final float[][] WAYS = {{8, 0}, {0.5f, 0}, {0, 8}, {0, -8}, {16, 0}, {7, 1}};

    private static int most(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] way : WAYS) for (int air = 0; air < 2; air++) for (float t = 0; t <= ThunderStep.TICKS; t += 0.5f) {
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
            ThunderStep.far = way[0]; ThunderStep.rise = way[1]; ThunderStep.steps = ThunderStep.count((float) Math.hypot(way[0], way[1])); ThunderStep.landed = air == 0; ThunderStep.room = air == 0 ? 3.2f : 0.5f; ThunderStep.tilt = air * 1.3f;
            for (int i = 0; i < 5; i++) ThunderStep.FLOOR[i] = air == 0 ? 0 : Float.NaN;
            ThunderStep.hits = 4;
            for (int i = 0; i < 4; i++) { float f = i / 3f; float[] h = {i - 1.5f, 1, way[0] * f, 0.5f + 0.5f * i, ThunderStep.LAND * f}; System.arraycopy(h, 0, ThunderStep.HIT, i * 5, 5); }
            ThunderStep.draw(m, t, e == EYES[3]);
            most = Math.max(most, m.quads());
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 40)) throw new AssertionError("way " + way[0] + "/" + way[1] + " at " + t + ": " + m.pos[i]);
        }
        return most;
    }

    @Test
    void facesStayUnderTheLimit() {
        int first = most(1), next = most(0.5f), crowd = most(0.2f);
        String all = "step " + first + " " + next + " " + crowd;
        System.out.println(all);
        assertTrue(first > 1000 && first < MagicMesh.MAX_QUADS && next <= 1900 && crowd <= 1500, all);
    }

    @Test
    void nothingIsLeftAtTheEnd() {
        MagicMesh m = new MagicMesh();
        m.begin(5, 1.6f, 4, 0, 0, 1, 0, 1, 0, 1, 1);
        ThunderStep.far = 8; ThunderStep.rise = 0; ThunderStep.steps = 5; ThunderStep.hits = 0;
        java.util.Arrays.fill(ThunderStep.FLOOR, 0);
        ThunderStep.draw(m, ThunderStep.TICKS, false);
        assertEquals(0, m.quads());
    }

    @Test
    void theServerSendsItsLengthAndWhoSteps() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatAwakening.java"));
        assertTrue(s.contains("BLACK_THUNDER_STEP.ordinal(), from.add(0, 0.9, 0), to.add(0, 0.9, 0), VIOLET, " + (int) ThunderStep.TICKS + ", 1.2F, -1, p.getId())"));
    }
}
