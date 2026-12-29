package com.newuniverse.nusmp.entity.veldanava.skills;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VeldanavaScalingTest {
    @Test
    void growsWithEpAndStopsAtTheCap() {
        assertEquals(1.0, VeldanavaScaling.factorOf(1.0, 2.0), 1e-9);
        assertEquals(1.5, VeldanavaScaling.factorOf(3.5, 2.0), 1e-9);
        assertEquals(2.0, VeldanavaScaling.factorOf(12.0, 2.0), 1e-9);
        assertEquals(1.0, VeldanavaScaling.factorOf(12.0, 1.0), 1e-9, "cap 1 = off");
        assertTrue(VeldanavaScaling.factorOf(0.2, 3.0) >= 1.0, "never below 1");
    }
}
