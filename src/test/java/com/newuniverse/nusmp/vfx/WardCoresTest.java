package com.newuniverse.nusmp.vfx;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WardCoresTest {
    @Test void everyCoreGoesOffOnceAndTheNearestFirst() {
        for (int t = 1; t < WardCores.TICKS; t += 13) {
            int gone = 0;
            for (int n = 0; n < WardCores.COUNT; n++) {
                double by = n * 2.1; int i = WardCores.nearest(gone, by, t);
                assertTrue(i >= 0 && (gone >> i & 1) == 0);
                for (int k = 0; k < WardCores.COUNT; k++) if ((gone >> k & 1) == 0) assertTrue(Math.cos(WardCores.way(k, t) - by) <= Math.cos(WardCores.way(i, t) - by));
                gone |= 1 << i; int packed = WardCores.pack(gone, i);
                assertEquals(i, WardCores.last(packed));
                for (int k = 0; k < WardCores.COUNT; k++) assertEquals((gone >> k & 1) != 0, WardCores.gone(packed, k));
            }
            assertEquals(-1, WardCores.nearest(gone, 0, t));
        }
    }
}
