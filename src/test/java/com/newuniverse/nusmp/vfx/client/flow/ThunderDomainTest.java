package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Thunder Domain runs as long as the awakening: few enough faces from every side, on flat and on broken ground, and no broken corner. */
class ThunderDomainTest {
    private static final float[][] EYES = {{0, 1.6f, 0.1f}, {8, 5, 9}, {0, 14, 1}, {10, 1, 0.2f}, {1, 1.6f, -4}};

    private static void look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int check(MagicMesh m, float most, String at) {
        for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < most)) throw new AssertionError(at + ": " + m.pos[i]);
        return m.quads();
    }
    private static int domain(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float reach : new float[]{2, 10, 24}) for (int rough = 0; rough < 2; rough++) for (float[] e : EYES) for (float since = 0; since < 160; since += 0.5f) {
            ThunderDomain.reach = reach;
            for (int i = 0; i < ThunderDomain.FLOOR.length; i++) ThunderDomain.FLOOR[i] = rough * (i % 5 - 2);
            look(m, e, detail);
            ThunderDomain.draw(m, 23900 + since, since, 1);
            most = Math.max(most, check(m, 40, "domain " + reach + " at " + since));
        }
        return most;
    }
    private static int strike(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (int which = 0; which < 16; which++) for (float t = 0; t <= ThunderDomain.TICKS; t += 0.25f) {
            ThunderDomain.which = which; ThunderDomain.sky = which % 2 == 0 ? 6.5f : 2.2f; ThunderDomain.foe = which % 3 == 0 ? 2.5f : 0.5f; ThunderDomain.landed = which % 5 != 0;
            look(m, e, detail);
            ThunderDomain.strike(m, t);
            most = Math.max(most, check(m, 24, "strike " + which + " at " + t));
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int[] d = {domain(1), domain(0.5f), domain(0.2f)}, s = {strike(1), strike(0.5f), strike(0.2f)};
        String all = "domain " + d[0] + " " + d[1] + " " + d[2] + ", strike " + s[0] + " " + s[1] + " " + s[2];
        System.out.println(all);
        assertTrue(d[0] > 600 && d[0] <= 1250 && d[1] <= 900 && d[2] <= 700 && s[0] > 300 && s[0] <= 675 && s[1] <= 350 && s[2] <= 400, all);      // 5000 and 2700 (1400 far away) vertices are planned
    }

    @Test
    void nothingIsLeftAtTheEnd() {
        MagicMesh m = new MagicMesh();
        look(m, EYES[1], 1);
        ThunderDomain.draw(m, 100, 60, 0);
        ThunderDomain.strike(m, ThunderDomain.TICKS);
        assertEquals(0, m.quads());
    }

    @Test
    void theServerSendsItsLengthAndTheFoe() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("CAT_SOVEREIGN_STRIKE.ordinal(), t.position(), p.position(), VIOLET, " + (int) ThunderDomain.TICKS + ", 1.0F, t.getId()"));
    }
}
