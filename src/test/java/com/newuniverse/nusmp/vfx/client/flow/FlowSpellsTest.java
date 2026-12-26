package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Time, Sealing and the three mixed spells as flowing magic: within the limit of faces from every side, at every size and length the mod sends, and no broken corner. */
class FlowSpellsTest {
    private static final float[][] EYES = {{6.6f, 4.6f, 11}, {0.4f, 1.6f, -3}, {-9, 14, 2}, {0.1f, 1.6f, 0.1f}};

    /** Length, size, height: what TimeBook, WikiSpells, SealingBook and the bosses send, from the shortest to the longest. */
    private static float[][] sent(FlowSpells s) {
        return switch (s) {
            case STASIS -> new float[][]{{70, 1.42f, 0.98f}, {6, 0.42f, 0.42f}, {200, 3, 3}, {40, 0.84f, 0.84f}};
            case CLOCK -> new float[][]{{80, 12, 12}, {24, 1.2f, 4}, {100, 3.5f, 4}, {300, 4.5f, 6}, {70, 5, 7}, {30, 0.9f, 2.5f}};
            case REWIND -> new float[][]{{40, 1.6f, 0}, {12, 0.6f, 0}, {50, 2.2f, 0}, {24, 6, 0}};
            case ACCEL, ACCEL_LEFT, ACCEL_RIGHT -> new float[][]{{40, 1, 0}, {220, 1, 0}, {10, 1, 0}};
            case CHAINS -> new float[][]{{80, 1, 0}, {20, 0.8f, 0}, {160, 2.4f, 1}, {60, 2.4f, 0}, {100, 4.4f, 0}};
            case TRINITY -> new float[][]{{40, 1.13f, 0}, {40, 4, 0}};
            default -> new float[][]{{60, 1, 0}};
        };
    }

    private static int most(FlowSpells s, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] w : sent(s)) for (float[] e : EYES) {
            int here = 0;
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            for (float t = 0; t < w[0]; t += 0.75f) {
                m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
                s.draw(m, t, w[0], w[1], w[2]);
                here = Math.max(here, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError(s + " at " + t + ": " + m.pos[i]);
            }
            assertTrue(here > 20, s + " shows something in " + w[0] + " ticks");
            most = Math.max(most, here);
        }
        return most;
    }

    @Test
    void facesStayUnderTheLimit() {
        StringBuilder all = new StringBuilder();
        for (FlowSpells s : FlowSpells.values()) {
            int first = most(s, 1), third = most(s, 0.5f), crowd = most(s, 0.2f);
            all.append(s).append(' ').append(first).append(' ').append(third).append(' ').append(crowd).append('\n');
            assertTrue(first < MagicMesh.MAX_QUADS, all.toString());                      // at the limit the mesh would drop pieces
            assertTrue(crowd <= 1600, all.toString());
        }
        System.out.print(all);
        assertTrue(most(FlowSpells.STASIS, 0.2f) <= 420, "sixteen balls at once (Grigora)");
    }

    @Test
    void onlyTheThreeApprovedPairs() {
        assertEquals(FlowSpells.STARFALL, FlowSpells.mixed("STAR", "FLAME"));
        assertEquals(FlowSpells.GARDEN, FlowSpells.mixed("EYE", "BRIAR"));
        assertEquals(FlowSpells.FRONT, FlowSpells.mixed("STORM", "GRAVITY"));
        assertNull(FlowSpells.mixed("FLAME", "WATER"));
        assertNull(FlowSpells.mixed("STORM", "STORM"));
    }

    @Test
    void picturesAndSwitch() throws Exception {
        for (int i = MagicMesh.SIGIL_STAR; i <= MagicMesh.RUNES_SEAL; i++) assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/particle/" + MagicMesh.NAMES[i] + ".png")), MagicMesh.NAMES[i]);
        String layers = "src/main/java/com/newuniverse/nusmp/vfx/client/layer/";
        for (String l : new String[]{"TimeMagicLayer", "ArcaneSpellLayer", "BornMagicLayer"}) assertTrue(Files.readString(Path.of(layers + l + ".java")).contains("if (FlowDraw.render(inst, ctx, buf)) return;"), l + " asks visual.flowingMagic first and keeps its older look");
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/grimoire/GrimoireRevampConfig.java")).contains("define(\"flowingMagic\", true)"));
    }
}
