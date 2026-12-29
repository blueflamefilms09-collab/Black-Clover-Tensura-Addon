package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A dodge is small enough for every hit, wherever the foe, the ground and the cat herself are, and leaves no broken corner. */
class CatReflexTest {
    private static final float[][] EYES = {{0, 1.6f, 0.1f}, {4.6f, 2, 0.6f}, {0.1f, 6, 0.1f}, {-3, 0.5f, -2}};
    private static final float[][] HOMES = {{0, 0, 0}, {4, 2, -4}, {-0.75f, -3, 0.95f}};

    private static void look(MagicMesh m, float[] e, float detail) {
        float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
        m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
    }
    private static int most(float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] e : EYES) for (float[] home : HOMES) for (int k = 0; k < 16; k++) for (float t = 0; t <= CatReflex.TICKS; t += 0.25f) {
            CatReflex.side = k % 2 * 2 - 1; CatReflex.foe = k / 2 % 2 == 0 ? 0.8f : 30; CatReflex.floor = home[1] / 2; CatReflex.landed = k % 3 != 0;
            CatReflex.homeX = home[0]; CatReflex.homeY = home[1]; CatReflex.homeZ = home[2];
            CatReflex.stand(k / 4 % 2 == 0, k / 8 == 0 ? 1 : 0.25f);
            look(m, e, detail);
            CatReflex.draw(m, t);
            most = Math.max(most, m.quads());
            for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 12)) throw new AssertionError("at " + t + ": " + m.pos[i]);
        }
        return most;
    }

    @Test
    void facesStayUnderThePlan() {
        int first = most(1), next = most(0.5f), crowd = most(0.2f);
        String all = "reflex " + first + " " + next + " " + crowd;
        System.out.println(all);
        assertTrue(first > 100 && first <= 250 && next <= 250 && crowd <= 250, all);                 // 1000 vertices are planned
    }

    @Test
    void theServerSendsItsLengthAndTheCat() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java"));
        assertTrue(s.contains("CAT_REFLEX.ordinal(), p.position(), foe, VIOLET, " + (int) CatReflex.TICKS + ", 1.0F, p.getId()"));
        MagicMesh m = new MagicMesh();
        look(m, EYES[1], 1);
        CatReflex.stand(false, 1);
        CatReflex.draw(m, CatReflex.TICKS);
        assertEquals(0, m.quads());
        assertEquals(0, CatReflex.sway(CatReflex.TICKS));
    }
}
