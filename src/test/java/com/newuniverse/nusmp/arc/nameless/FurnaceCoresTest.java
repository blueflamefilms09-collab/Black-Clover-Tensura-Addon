package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FurnaceCoresTest {
    @Test void threeCoresOnOneRingAndApart() {
        for (int i = 0; i < NamelessMath.Furnace.CORES; i++) {
            double[] p = FurnaceCores.corePoint(i);
            assertEquals(FurnaceCores.RING, Math.hypot(p[0], p[1]), 1e-9);
            for (int j = i + 1; j < NamelessMath.Furnace.CORES; j++) {
                double[] q = FurnaceCores.corePoint(j);
                assertTrue(Math.hypot(p[0] - q[0], p[1] - q[1]) > 15.0, "cores " + i + " and " + j + " are too close");
            }
        }
    }

    @Test void breakingAllThreeBreaksTheLockOnce() {
        NamelessMath.Furnace f = new NamelessMath.Furnace();
        assertFalse(f.breakCore(0));
        assertFalse(f.breakCore(0), "a core counts once");
        assertFalse(f.breakCore(1));
        assertTrue(f.breakCore(2));
    }
}
