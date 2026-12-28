package com.newuniverse.nusmp.vfx.client.flow;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

/** Spells with a drawing of their own: every row of spell_arts.txt is read, has its drawing, and no drawing passes the limit of the mesh. */
class MagicArtsTest {
    @Test void everyRowIsReadAndDrawn() throws Exception {
        long lines = Files.readAllLines(Path.of("src/main/resources/assets/anime_multiverse/spell_arts.txt")).stream().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#") && !l.startsWith("@")).count();
        assertEquals(lines, SpellArts.ROWS.size(), "a row could not be read");
        assertTrue(SpellLooks.COUNT + lines < 4096, "a look has 12 bits");
        var seen = new HashSet<String>();
        for (SpellArts.Row r : SpellArts.ROWS) {
            assertTrue(seen.add(r.book() + "/" + r.page()), "twice: " + r.page());
            assertNotNull(MagicArts.ALL.get(r.art()), "no drawings called " + r.art());
            assertTrue(Arrays.asList(MagicArts.art(r.art()).pages()).contains(r.page()), r.art() + " does not draw " + r.page());
        }
    }

    @Test void theTagArrives() {
        for (int look : new int[]{0, SpellLooks.COUNT - 1}) for (int part = 0; part < 8; part++) {
            long s = SpellLooks.tag(look, part, 0x123456789ABCDEFL);
            assertEquals(look, SpellLooks.look(s)); assertEquals(part, SpellLooks.part(s));
        }
        assertEquals(-1, SpellLooks.look(0x5AB1L << 48));
        for (float yaw : new float[]{0, 90, -90, 180, 725, -400}) {                             // +x is turned to where he looks: x = -sin, z = cos
            float a = SpellLooks.turn(SpellLooks.tag(3, 9, SpellLooks.turned(yaw, 77)));
            assertEquals(-Math.sin(Math.toRadians(yaw)), Math.cos(a), 0.02); assertEquals(Math.cos(Math.toRadians(yaw)), -Math.sin(a), 0.02);
        }
    }

    /** Every part a row asks for draws something, within the limit, at the sizes and times the books send. */
    @Test void noDrawingIsEmptyOrTooLarge() {
        MagicMesh m = new MagicMesh();
        for (int row = 0; row < SpellArts.ROWS.size(); row++) {
            SpellArts.Row r = SpellArts.ROWS.get(row);
            for (int part = 0; part < 3; part++) {
                boolean asked = false;
                for (SpellArts.Use u : r.uses()) asked |= u != null && (u.part() & 3) == part;
                for (SpellArts.Use u : r.more()) asked |= (u.part() & 3) == part;
                if (!asked) continue;
                int most = 0;
                for (float dur : part == 2 ? new float[]{12, 16, 20, 40, 100} : new float[]{12, 20, 40, 100}) for (float size : new float[]{0.5f, 1, 2, 6}) for (float len : new float[]{2, 9, 24}) for (int k = 0; k < 12; k++) {
                    m.begin(-4, 1.6f, 0.3f, 0, 0, 1, 0, 1, 0, 1, 1);
                    MagicArts.draw(m, row, part, dur * k / 12f, dur, len, size, 0xFF8040);
                    most = Math.max(most, m.quads());
                }
                assertTrue(most > 0, r.page() + " draws nothing for part " + part);
                assertTrue(most < MagicMesh.MAX_QUADS, r.page() + " part " + part + " reaches the limit of the mesh");
            }
        }
    }
}
