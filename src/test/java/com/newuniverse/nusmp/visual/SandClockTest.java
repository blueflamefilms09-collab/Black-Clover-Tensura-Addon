package com.newuniverse.nusmp.visual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SandClockTest {
    private final SandClock c = new SandClock(200, 20);

    @Test
    void runsTurnsAndRunsAgain() {
        assertEquals(0f, c.gone(0));
        assertEquals(.5f, c.gone(100), 1e-4);
        assertEquals(1f, c.gone(210));
        assertEquals(90f, c.angle(210), 1e-3);
        assertFalse(c.turned(210));
        assertTrue(c.turned(220));
        assertEquals(180f, c.angle(320), 1e-3);
        assertEquals(.5f, c.gone(320), 1e-4);
        assertEquals(270f, c.angle(430), 1e-3);
        assertEquals(0f, c.angle(440), 1e-3);                                          // a full circle later it starts over
    }

    @Test
    void theSandOfBothBulbsAlwaysAddsUp() {
        for (float gone = 0; gone <= 1f; gone += .05f) {
            float full = 10 * (1 - gone), sum = 0;
            for (int k = 0; k < 10; k++) for (boolean upper : new boolean[]{true, false}) {
                float a = SandClock.height(k, k, 0, 1, full, upper), b = SandClock.height(k + 1, k, 0, 1, full, upper);
                if (a >= 0) { sum += b - a; assertTrue(a >= k - 1e-4 && b <= k + 1 + 1e-4, "a slice stays in its place"); }
            }
            assertEquals(10f, sum, .05f);
        }
    }
}
