package com.newuniverse.nusmp.arc.zagred;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.newuniverse.nusmp.arc.zagred.ZagredArcRules.*;

class ZagredArcRulesTest {
    @Test void kotodamaScalesWithPower() {
        assertEquals(Answer.RETURN, answer(100, 100_000, false));
        assertEquals(Answer.CANCEL, answer(5_000, 100_000, false));
        assertEquals(Answer.DODGE, answer(20_000, 100_000, false));
        assertEquals(Answer.CANNOT_TOUCH, answer(10, 100_000, true));   // Dark / Anti-Magic
    }
    @Test void heartNeedsAPincer() {
        assertTrue(pincer(0, 180, 100, 110, 50, 50, 40, 20));
        assertFalse(pincer(0, 60, 100, 110, 50, 50, 40, 20));    // same side
        assertFalse(pincer(0, 180, 100, 200, 50, 50, 40, 20));   // too slow
        assertFalse(pincer(0, 180, 100, 110, 50, 10, 40, 20));   // one light hit
        assertTrue(pincer(350, 170, 0, 0, 50, 50, 40, 20));      // wraps round 360
    }
    @Test void eonNeedsHelpers() {
        assertEquals(0, eonFraction(0, 0));
        assertEquals(1.0, eonFraction(8, 2.4));
        assertTrue(eonDestroysBody(eonFraction(4, 1.2), 0.9));
        assertFalse(eonDestroysBody(eonFraction(1, 0.3), 0.9));
    }
    @Test void floodNeverPassesTheTop() {
        assertEquals(0, floodHeight(0, 2, 100, 200));
        assertEquals(10, floodHeight(500, 2, 100, 200));
        assertEquals(200, floodHeight(1_000_000, 2, 100, 200));
    }
    @Test void actsFollowTheAnime() {
        assertEquals(Act.LEMIEL, next(Act.KETER, true));
        assertEquals(Act.EON, next(Act.KETER, false));
        assertEquals(Act.HEART, next(Act.EON, false));
    }
}
