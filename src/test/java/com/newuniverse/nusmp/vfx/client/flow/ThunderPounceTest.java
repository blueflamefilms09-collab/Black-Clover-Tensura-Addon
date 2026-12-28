package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The lightning that jumps: small enough for every blow, on every way (body in body, straight up, far), and no broken corner. */
class ThunderPounceTest {
    private static final float[][] EYES = {{0, 1, -3}, {5, 1.5f, 1.5f}, {0.1f, 0.6f, 0.1f}, {0, 6, 1.5f}}, WAYS = {{3, 0}, {0, 0}, {0.3f, 0.2f}, {0, 4}, {8, -2}};

    private static int most(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] way : WAYS) for (int which = 0; which < 8; which++) for (float t = 0; t <= ThunderPounce.TICKS; t += 0.25f) {
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
            ThunderPounce.far = way[0]; ThunderPounce.rise = way[1]; ThunderPounce.which = which; ThunderPounce.size = 1.7f; ThunderPounce.foe = 2;
            ThunderPounce.draw(m, t);
            most = Math.max(most, m.quads());
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 20)) throw new AssertionError("way " + way[0] + "/" + way[1] + " at " + t + ": " + m.pos[i]);
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int first = most(1), next = most(0.5f), crowd = most(0.2f);
        String all = "pounce " + first + " " + next + " " + crowd;
        System.out.println(all);
        assertTrue(first > 200 && first <= 450 && next <= 350 && crowd <= 300, all);                 // 1800 vertices are planned
    }

    @Test
    void theServerSendsItsLengthAndTheFoe() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatAwakening.java"));
        assertTrue(s.contains("VIOLET, " + (int) ThunderPounce.TICKS + ", power, t.getId(), p.getRandom().nextLong())"));
        MagicMesh m = new MagicMesh();
        m.begin(5, 1, 1, 0, 0, 1, 0, 1, 0, 1, 1);
        ThunderPounce.draw(m, ThunderPounce.TICKS);
        assertEquals(0, m.quads());
    }
}
