package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeRulesTest {
    @Test
    void giftsRunForTheirTimeAndAlwaysWithFullMastery() {
        assertTrue(TimeRules.active(false, false, 100, 99));
        assertFalse(TimeRules.active(false, false, 100, 100));
        assertTrue(TimeRules.active(true, false, 0, 5000));
        assertFalse(TimeRules.active(true, true, 9999, 5000));
        assertEquals(TimeRules.Gift.FUTURE, TimeRules.Gift.of("future_sight"));
        assertNull(TimeRules.Gift.of("reversal"));
        assertEquals(7, TimeRules.Gift.ACCELERATION.bit() | TimeRules.Gift.FUTURE.bit() | TimeRules.Gift.SECOND.bit());
    }

    @Test
    void blowsAreRememberedForThirtySecondsAndTwelveAtMost() {
        long[] b = {};
        for (int k = 0; k < 20; k++) b = TimeRules.remember(b, 1000 + k);
        assertEquals(TimeRules.SWORDS, b.length);
        assertEquals(1019, b[b.length - 1]);
        assertEquals(TimeRules.SWORDS, TimeRules.fresh(b, 1100));
        assertEquals(0, TimeRules.fresh(b, 1020 + TimeRules.MEMORY));
        assertArrayEquals(new long[]{5000}, TimeRules.remember(b, 5000));
        assertEquals(27f, TimeRules.returned(12));
        assertEquals(4.5f, TimeRules.returned(1));
        assertEquals(0f, TimeRules.returned(0));
    }

    @Test
    void stolenSecondsOnlyMoveCooldownsThatRun() {
        assertEquals(0, TimeRules.later(0, 2));
        assertEquals(9, TimeRules.later(7, 2));
        assertEquals(0, TimeRules.sooner(1, 2));
        assertEquals(5, TimeRules.sooner(7, 2));
    }
}
