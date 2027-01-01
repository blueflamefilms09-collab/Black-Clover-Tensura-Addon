package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.skill.rules.SummonerPassiveRules.P;
import org.junit.jupiter.api.Test;

class SummonerPassiveRulesTest {
    @Test
    void fourteenPassivesOpenInOrder() {
        assertEquals(14, P.values().length);
        assertTrue(SummonerPassiveRules.open(P.OPEN_BOOK, false, 0.0, false));
        assertFalse(SummonerPassiveRules.open(P.QUIET_HANDS, false, 0.09, false));
        assertTrue(SummonerPassiveRules.open(P.QUIET_HANDS, false, 0.10, false));
        assertFalse(SummonerPassiveRules.open(P.MARCHING_ORDER, false, 1.0, true));   // Ultimate only
        assertTrue(SummonerPassiveRules.open(P.MARCHING_ORDER, true, 0.0, false));
        assertFalse(SummonerPassiveRules.open(P.FIRST, true, 0.99, false));
        assertTrue(SummonerPassiveRules.open(P.FIRST, true, 1.0, true));
        double prev = -1;
        for (P p : P.values()) if (!p.ultimateOnly) { assertTrue(p.opensAt >= prev); prev = p.opensAt; }
        assertEquals(P.ECHO, SummonerPassiveRules.byId("echo"));
        assertNull(SummonerPassiveRules.byId("nope"));
    }

    @Test
    void switchesAndNumbers() {
        int mask = 0;
        assertTrue(SummonerPassiveRules.on(mask, P.WINGS));
        mask = SummonerPassiveRules.toggled(mask, P.WINGS, false);
        assertFalse(SummonerPassiveRules.on(mask, P.WINGS));
        assertTrue(SummonerPassiveRules.on(mask, P.ECHO));
        assertTrue(SummonerPassiveRules.on(SummonerPassiveRules.toggled(mask, P.WINGS, true), P.WINGS));
        assertEquals(1.40, SummonerPassiveRules.marching(10), 1e-12);
        assertEquals(1.40, SummonerPassiveRules.marching(99), 1e-12);
        assertEquals(1.0, SummonerPassiveRules.marching(-3), 1e-12);
        assertEquals(0, SummonerPassiveRules.stars(99));
        assertEquals(3, SummonerPassiveRules.stars(350));
        assertEquals(5, SummonerPassiveRules.stars(99999));
        assertEquals(1.25, SummonerPassiveRules.starFactor(5), 1e-12);
        assertEquals(25f, SummonerPassiveRules.sharedPart(100f, true), 1e-6);
        assertEquals(0f, SummonerPassiveRules.sharedPart(100f, false), 0);
        assertTrue(SummonerPassiveRules.firstTriggers(20f, 100f, 100, 0));
        assertFalse(SummonerPassiveRules.firstTriggers(40f, 100f, 100, 0));
        assertFalse(SummonerPassiveRules.firstTriggers(20f, 100f, 100, 500));
    }
}
