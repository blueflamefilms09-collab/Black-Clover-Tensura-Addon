package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;
import static com.newuniverse.nusmp.skill.rules.SummonerArtRules.Art.*;

import org.junit.jupiter.api.Test;

class SummonerArtRulesTest {
    @Test
    void stepsFollowTheBarAndThePack() {
        assertEquals(0, GRAND_MUSTER.requiredStep());      // 800 fits the first bar of 1,000
        assertEquals(3, KINGS_TERRITORY.requiredStep());   // fixed to the 75 % step
        assertEquals(2, ALL_AWAKEN.requiredStep());        // 2,500 needs a bar of 3,000
        assertEquals(2, PHOENIX_PACT.requiredStep());
        assertEquals(4, DESCENT_OF_RION.requiredStep());
        for (var a : SummonerArtRules.Art.values()) assertTrue(SummonerPowerRules.spiritMax(a.requiredStep()) >= a.cost, a.id);
    }

    @Test
    void checksInOrder() {
        assertEquals(SummonerArtRules.Check.NO_ULTIMATE, SummonerArtRules.check(GRAND_MUSTER, -1, 5000, 0));
        assertEquals(SummonerArtRules.Check.PASSIVE, SummonerArtRules.check(PHOENIX_PACT, 4, 5000, 0));
        assertEquals(SummonerArtRules.Check.STEP_TOO_LOW, SummonerArtRules.check(KINGS_TERRITORY, 2, 5000, 0));
        assertEquals(SummonerArtRules.Check.WAITING, SummonerArtRules.check(GRAND_MUSTER, 0, 1000, 5));
        assertEquals(SummonerArtRules.Check.NOT_ENOUGH_SPIRIT, SummonerArtRules.check(GRAND_MUSTER, 0, 799, 0));
        assertEquals(SummonerArtRules.Check.OK, SummonerArtRules.check(GRAND_MUSTER, 0, 800, 0));
        assertEquals(GRAND_MUSTER, SummonerArtRules.byId(" Grand_Muster "));
        assertNull(SummonerArtRules.byId("nope"));
        assertNull(SummonerArtRules.byId(null));
    }

    @Test
    void phoenixOnlyCatchesADeadlyBlowWhenReady() {
        assertTrue(SummonerArtRules.phoenixCatches(50f, 20f, 2, 3000, 0));
        assertFalse(SummonerArtRules.phoenixCatches(10f, 20f, 2, 3000, 0));   // not deadly
        assertFalse(SummonerArtRules.phoenixCatches(50f, 20f, 1, 3000, 0));   // step too low
        assertFalse(SummonerArtRules.phoenixCatches(50f, 20f, 2, 2999, 0));   // bar too low
        assertFalse(SummonerArtRules.phoenixCatches(50f, 20f, 2, 3000, 100)); // still waiting
        assertFalse(SummonerArtRules.phoenixCatches(50f, 20f, -1, 3000, 0));  // no Ultimate
    }
}
