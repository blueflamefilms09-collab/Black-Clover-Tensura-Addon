package com.newuniverse.nusmp.skill.pact;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PactPowerTest {
    @Test void silverTongueHasTenTricksAndMephistoAllOfThem() {
        assertEquals(10, PactPower.of(false).size());
        assertEquals(37, PactPower.of(true).size());     // the ten tricks and 27 of his own
        for (PactPower p : PactPower.of(false)) assertEquals(PactPower.Tab.TRICKS, p.tab);
        int war = 0, law = 0, stage = 0;
        for (PactPower p : PactPower.of(true)) { if (p.tab == PactPower.Tab.WAR) war++; if (p.tab == PactPower.Tab.LAW) law++; if (p.tab == PactPower.Tab.STAGE) stage++; }
        assertEquals(10, war); assertEquals(8, law); assertEquals(9, stage);
    }

    @Test void costsHaveAFloorAndGreatPowersAreNeverFree() {
        assertEquals(500.0, PactPower.price(PactPower.SMALL_PRINT, 10_000, false, false, 0, false));
        assertEquals(1000.0, PactPower.price(PactPower.SMALL_PRINT, 10_000, true, false, 0, false));
        assertEquals(30_000.0, PactPower.price(PactPower.GRAND_FINALE, 100_000, true, true, 4, false));   // a great power is never the free fifth
        assertEquals(0.0, PactPower.price(PactPower.SMALL_PRINT, 100_000, true, true, 4, false));          // the fifth small one is free
        assertEquals(0.0, PactPower.price(PactPower.READ_THE_ROOM, 1e9, false, false, 0, false));
        assertEquals(15_000.0, PactPower.price(PactPower.GRAND_FINALE, 100_000, true, false, 0, true));    // True Form halves it
    }

    @Test void waitsAreShorterForMephisto() {
        assertEquals(600, PactPower.waitTicks(PactPower.HANDSHAKE, false, false));
        assertEquals(405, PactPower.waitTicks(PactPower.HANDSHAKE, true, true));                          // 30 s x 0.75 x 0.9
        assertEquals(0, PactPower.waitTicks(PactPower.POKER_FACE, true, true));
        assertTrue(PactPower.waitTicks(PactPower.READ_THE_ROOM, true, true) >= 20);
    }

    @Test void masterySteps() {
        assertEquals(0, PactPower.stepOf(0)); assertEquals(1, PactPower.stepOf(0.25)); assertEquals(2, PactPower.stepOf(0.5)); assertEquals(3, PactPower.stepOf(0.75)); assertEquals(4, PactPower.stepOf(1)); assertEquals(0, PactPower.stepOf(Double.NaN));
        assertFalse(PactPower.GRAND_FINALE.open(0.99)); assertTrue(PactPower.GRAND_FINALE.open(1.0)); assertTrue(PactPower.DEFAULT.open(0));
        // 18 powers at 0 %: the five deal modes come on top, the passives are separate
        int zero = 0; for (PactPower p : PactPower.values()) if (p.ultimateOnly || true) if (p.open(0)) zero++;
        assertTrue(zero >= 18);
    }

    @Test void sealsAreCappedAndHiddenClauseCountsEveryEighth() {
        int s = 0; for (int i = 0; i < 30; i++) s = PactPower.addSeal(s);
        assertEquals(10, s);
        assertTrue(PactPower.hiddenClauseSeals(0)); assertFalse(PactPower.hiddenClauseSeals(3)); assertTrue(PactPower.hiddenClauseSeals(8)); assertTrue(PactPower.hiddenClauseSeals(16));
        assertEquals(1.1, PactPower.smallPrint(1)); assertEquals(1.0, PactPower.smallPrint(0));
        assertTrue(PactPower.sealsHold(100, 101)); assertFalse(PactPower.sealsHold(101, 101));
    }
}
