package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Lane shinso-ui: the sword AI picks the highest EP in reach, the nearest among equals, within a capped range. */
class ShishouAiRulesTest {
    @Test
    void picksTheHighestEpThenTheNearest() {
        assertEquals(-1, ShishouAiRules.best(new double[0], new double[0]));
        assertEquals(1, ShishouAiRules.best(new double[]{10, 900, 50}, new double[]{4, 400, 9}));
        assertEquals(2, ShishouAiRules.best(new double[]{900, 900, 900}, new double[]{100, 50, 9}));
    }

    @Test
    void rangeIsBounded() {
        assertEquals(ShishouAiRules.MIN_RANGE, ShishouAiRules.range(4));
        assertEquals(24, ShishouAiRules.range(24));
        assertEquals(ShishouAiRules.MAX_RANGE, ShishouAiRules.range(500));
    }

    @Test
    void anUnknownCreatureStillReadsByHealth() {
        assertTrue(ShishouAiRules.fallbackEp(300.0) > ShishouAiRules.fallbackEp(10.0));
        assertEquals(0.0, ShishouAiRules.fallbackEp(-5.0));
        assertTrue(ShishouAiRules.GAP >= 10, "one look every ten ticks at most");
    }
}
