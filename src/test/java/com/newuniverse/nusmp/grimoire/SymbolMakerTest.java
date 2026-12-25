package com.newuniverse.nusmp.grimoire;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class SymbolMakerTest {
    private static final List<String> MAGICS = CloverDesign.all().keySet().stream().filter(n -> !n.startsWith("canon_")).map(n -> n.toUpperCase(Locale.ROOT)).sorted().toList();

    @Test
    void aPairHasOneSignWhicheverHalfComesFirst() {
        EnumSet<SymbolMaker.Way> used = EnumSet.noneOf(SymbolMaker.Way.class);
        for (String a : MAGICS) for (String b : MAGICS) if (!a.equals(b)) {
            assertEquals(SymbolMaker.plan(a, b), SymbolMaker.plan(b, a), a + ":" + b);
            used.add(SymbolMaker.plan(a, b).way());
        }
        assertEquals(EnumSet.allOf(SymbolMaker.Way.class), used);
        assertEquals("STEEL", SymbolMaker.plan("WIND", "STEEL").leader(), "the more solid magic leads");
        assertEquals("thorns", SymbolMaker.plan("EYE", "BRIAR").mark());
    }

    /** Two made-up sheets: a full square and a ring where the drawings stand. */
    private static byte[] sheet(boolean ring) {
        byte[] m = new byte[CloverPainter.W * CloverPainter.H * 4];
        for (int[] r : new int[][]{SymbolMaker.BIG, SymbolMaker.MEDIUM, SymbolMaker.SMALL}) for (int y = 0; y < r[3] * 2; y++) for (int x = 0; x < r[2] * 2; x++) {
            double d = Math.hypot(x - r[2], y - r[3]) / r[2];
            if (d < .9 && (!ring || d > .5)) m[(r[1] * 2 + y) * CloverPainter.W * 2 + r[0] * 2 + x] = (byte) (d > .8 ? 1 : 3);
        }
        return m;
    }

    @Test
    void theSignIsDrawnOnTheLeftPageAndNowhereElse() {
        byte[] a = sheet(false), b = sheet(true);
        for (String other : List.of("BRIAR", "ICE", "WATER", "STEEL", "SMOKE", "BLOOD", "DICE", "TIME", "SONG", "LIGHTNING", "CURSE", "MAGMA", "COPY", "PLANT", "CHERRY_BLOSSOM", "SWITCHING", "REINFORCEMENT")) {
            byte[] one = SymbolMaker.page(a, b, "FLAME", other), two = SymbolMaker.page(b, a, other, "FLAME");
            int[] r = CloverPainter.PAGE_L;
            int ink = 0;
            for (int i = 0; i < one.length; i++) {
                int x = i % (CloverPainter.W * 2) / 2, y = i / (CloverPainter.W * 2) / 2;
                if (x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]) {
                    if (one[i] != 0) ink++;
                    int swapped = switch (two[i]) { case 3 -> 4; case 4 -> 3; case 5 -> 7; case 7 -> 5; case 6 -> 8; case 8 -> 6; default -> two[i]; };
                    assertEquals(one[i], swapped, "FLAME:" + other + " is not the same the other way round");
                } else assertEquals(a[i], one[i]);
            }
            assertTrue(ink > 1500, other);
        }
        byte[] bare = new byte[a.length];
        assertSame(bare, SymbolMaker.page(bare, b, "FLAME", "ICE"), "a sheet without drawings keeps its page");
        assertTrue(Arrays.equals(a, sheet(false)), "the first sheet itself is not drawn on");
    }
}
