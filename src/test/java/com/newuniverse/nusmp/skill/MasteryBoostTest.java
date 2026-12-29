package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 5.22.0: the integer scaling of the mastery multiplier (1 = the old speed, never below the original gain, capped at x10). */
class MasteryBoostTest {
    @Test
    void scalesAndStaysInTheRange() {
        assertEquals(5, MasteryBoost.scale(5, 1.0));
        assertEquals(15, MasteryBoost.scale(5, 3.0));
        assertEquals(50, MasteryBoost.scale(5, 99.0));
        assertEquals(5, MasteryBoost.scale(5, 0.1));
        assertEquals(0, MasteryBoost.scale(0, 3.0));
        assertEquals(-2, MasteryBoost.scale(-2, 3.0));
    }
}
