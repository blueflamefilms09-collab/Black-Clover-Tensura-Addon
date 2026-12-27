package com.newuniverse.nusmp.wizard;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.56.0: the grimoire of light stays inside its budget, starts at the shelf and ends in the player. */
class ArrivalShapeTest {
    private static final double[] SHELF = {7, 9, 12}, EYE = {0, 1.62, 0}, LOOK = {0, 1};

    private static double[] at(double t, int suit, int leaves, int step) {
        double[] s = {0, 0, 0, 0};                                                          // sparks, and the middle of them
        ArrivalShape.draw(t, 100, SHELF, EYE, LOOK, 0x201028, suit, leaves, step, (x, y, z, size, argb, glow) -> {
            assertTrue(Double.isFinite(x + y + z + size) && size > 0, "a broken spark at " + t);
            assertTrue((argb & 0xFFFFFF) != 0, "light cannot be black");
            s[0]++; s[1] += x; s[2] += y; s[3] += z;
        });
        for (int i = 1; i < 4; i++) s[i] /= Math.max(1, s[0]);
        return s;
    }

    private static double far(double[] s, double[] p) { return Math.sqrt((s[1] - p[0]) * (s[1] - p[0]) + (s[2] - p[1]) * (s[2] - p[1]) + (s[3] - p[2]) * (s[3] - p[2])); }

    @Test
    void everyMomentIsInsideTheBudget() {
        for (int suit = 0; suit < 4; suit++) for (int leaves = 3; leaves <= 5; leaves++) for (double t = 0; t <= 100; t += .5) {
            assertTrue(at(t, suit, leaves, 1)[0] <= ArrivalShape.MAX, "too many sparks at " + t);
            assertTrue(at(t, suit, leaves, 2)[0] <= ArrivalShape.MAX * .6, "far away it is drawn with half the sparks");
        }
    }

    @Test
    void itComesFromTheShelfAndEndsInThePlayer() {
        assertTrue(far(at(10, 0, 4, 1), SHELF) < 1.5, "it gathers at the shelf");
        assertTrue(far(at(75, 0, 4, 1), new double[]{0, 1.5, 1.9}) < 1, "it opens in front of the eyes");
        assertTrue(far(at(97, 0, 4, 1), EYE) < 1.6, "it goes into the player");
        assertEquals(80, ArrivalShape.duration(0));
        assertEquals(120, ArrivalShape.duration(500));
    }
}
