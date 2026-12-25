package com.newuniverse.nusmp.skill.ofa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OfaRulesTest {
    @Test void theSafeLimitGrowsWithMastery() {
        assertEquals(5, OfaRules.safe(0));
        assertEquals(20, OfaRules.safe(0.40));
        assertEquals(45, OfaRules.safe(1));
    }

    @Test void theWheelStepsInFivesAndStaysInside() {
        assertEquals(10, OfaRules.step(5, 1));
        assertEquals(5, OfaRules.step(5, -1));
        assertEquals(10, OfaRules.step(8, 1));
        assertEquals(5, OfaRules.step(8, -1));
        assertEquals(100, OfaRules.step(100, 1));
    }

    @Test void theNumbersMatchTheDesignTable() {
        assertEquals(3.75, OfaRules.smash(5), 1e-9);
        assertEquals(18, OfaRules.smash(100), 1e-9);
        assertEquals(0.16, OfaRules.cowlMelee(20), 1e-9);
        assertEquals(3.8f, OfaRules.healthCost(100, 5, 20), 1e-5f);        // 19% of 20
        assertEquals(0f, OfaRules.healthCost(20, 45, 20));
        assertEquals(OfaRules.Move.PUNCH, OfaRules.move(4));
    }

    @Test
    void blackwhipOpensAtTenAndGrows() {
        assertEquals(1, OfaRules.parts(0.09));
        assertEquals(2, OfaRules.parts(0.10));
        assertEquals(2, OfaRules.parts(0.24));
        assertEquals(3, OfaRules.parts(0.25));
        assertEquals(3, OfaRules.parts(0.39));
        assertEquals(4, OfaRules.parts(0.40));
        assertEquals(4, OfaRules.parts(0.54));
        assertEquals(5, OfaRules.parts(0.55));
        assertEquals(6, OfaRules.parts(0.70));
        assertEquals(7, OfaRules.parts(0.90));
        assertEquals(0.75f, OfaRules.faJinBonus(4));
        assertEquals(0f, OfaRules.faJinBonus(0));
        assertEquals(OfaRules.safe(1.0), OfaRules.safeEvolved(0));
        assertEquals(100, OfaRules.safeEvolved(0.75));
        assertEquals(3, OfaRules.dodges(0, 1000));
        assertEquals(2, OfaRules.dodges(1160, 1000));
        assertEquals(0, OfaRules.dodges(1480, 1000), "three spent");
        assertEquals(1, OfaRules.dodges(1480, 1160), "one back after 8 s");
        assertEquals(3, OfaRules.dodges(99999, 1000), "the clock was set back");
        assertEquals(1, OfaRules.whips(false));
        assertEquals(3, OfaRules.whips(true));
    }
}
