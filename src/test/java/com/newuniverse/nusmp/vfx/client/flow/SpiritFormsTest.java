package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Yuno's five worn spirit forms: read, drawn on a posed body from all sides, and never bigger than a crowded server can bear. */
class SpiritFormsTest {
    private static final String[] NAMES = {"zephyr", "boreas", "euros", "notos", "saint"};

    /** The joints as the game's player model gives them: standing (0), walking (1), sneaking (2), swimming or gliding (3). */
    static void pose(int kind, float t) {
        float swing = kind == 1 ? (float) Math.sin(t * 0.6f) * 0.9f : 0, lean = kind == 2 ? -0.5f : 0, down = kind == 2 ? 3.2f : 0, leg = kind == 2 ? -4 : 0;
        SpiritFigure.set(SpiritFigure.HIP, 0, 24, 0, 0, 24 - down, 0, -lean, 0, 0); SpiritFigure.set(SpiritFigure.CHEST, 0, 24, 0, 0, 24 - down, 0, -lean, 0, 0); SpiritFigure.set(SpiritFigure.HEAD, 0, 24, 0, 0, 24 - down * 1.3f, 0, kind == 3 ? -0.8f : 0, 0.2f, 0);
        SpiritFigure.set(SpiritFigure.ARM_R, -5, 22, 0, -5, 22 - down, 0, swing - lean, 0, -0.05f); SpiritFigure.set(SpiritFigure.ARM_L, 5, 22, 0, 5, 22 - down, 0, -swing - lean, 0, 0.05f);
        SpiritFigure.set(SpiritFigure.LEG_R, -1.9f, 12, 0, -1.9f, 12, leg, -swing, 0, 0); SpiritFigure.set(SpiritFigure.LEG_L, 1.9f, 12, 0, 1.9f, 12, leg, swing, 0, 0);
    }

    static MagicMesh seen(MagicMesh m, float yaw, float dist) { float x = (float) Math.cos(yaw), z = (float) Math.sin(yaw); return m.begin(x * dist, 1.4f, z * dist, z, 0, -x, 0, 1, 0, 1, 1); }

    @Test void everyFormStaysInItsBounds() {
        MagicMesh m = new MagicMesh(); StringBuilder said = new StringBuilder();
        for (int form = 0; form < SpiritWear.FORMS; form++) for (boolean far : new boolean[]{false, true}) {
            int most = 0;
            for (int kind = 0; kind < 4; kind++) for (float t = 3; t < 200; t += 29) for (int a = 0; a < 8; a++) {
                pose(kind, t); seen(m, a * 0.7854f, far ? 24 : 4);
                SpiritWear.body(m, form, t, 1, 0, kind == 1 ? 1 : 0, kind == 3 ? 1 : 0, 0, far);
                most = Math.max(most, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) assertTrue(Float.isFinite(m.pos[i]) && Math.abs(m.pos[i]) < 6, NAMES[form] + ": a corner is lost");
            }
            assertTrue(most > 40, NAMES[form] + " draws nothing");
            said.append(NAMES[form]).append(far ? " far " : " near ").append(most).append('\n');
        }
        System.out.print(said);
        for (String s : said.toString().split("\n")) assertTrue(Integer.parseInt(s.split(" ")[2]) <= (s.contains(" far ") ? 220 : 1000), "too many faces:\n" + said);
    }

    @Test void itGrowsAndFadesToNothing() {
        MagicMesh m = new MagicMesh();
        for (int form = 0; form < SpiritWear.FORMS; form++) for (int gone = 0; gone < 2; gone++) {
            pose(0, 0); seen(m, 0.4f, 4); SpiritWear.body(m, form, 9, gone, gone, 0, 0, 0, false);
            int plates = 0; for (int i = 0; i < m.quads(); i++) if (m.tex[i] == SpiritWear.SHEET) plates++;
            assertTrue(plates < 8, NAMES[form] + ": the armour is there before it has come, or stays when it has gone: " + plates);
        }
    }

    @Test void theHands() {
        MagicMesh m = new MagicMesh();
        for (int form = 0; form < SpiritWear.FORMS; form++) for (int right = 0; right < 2; right++) {
            pose(0, 0); seen(m, 0.4f, 2); SpiritWear.sleeve(m, form, right == 1, 9);
            assertEquals(form == SpiritWear.ZEPHYR && right == 1, m.quads() == 0, NAMES[form] + " arm " + right);
            assertTrue(m.quads() < 250, NAMES[form] + " arm has " + m.quads());
        }
    }
}
