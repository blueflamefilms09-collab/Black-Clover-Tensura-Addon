package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OgreMathTest {
    @Test void enragedAtHalfHealthAndNeverBack() {
        assertEquals(OgreMath.P_BRUTE, OgreMath.phaseOf(0.51f, 0));
        assertEquals(OgreMath.P_ENRAGED, OgreMath.phaseOf(0.5f, 0));
        assertEquals(OgreMath.P_ENRAGED, OgreMath.phaseOf(1f, OgreMath.P_ENRAGED));
        assertTrue(OgreMath.pace(OgreMath.P_ENRAGED) < OgreMath.pace(OgreMath.P_BRUTE));
        assertTrue(OgreMath.damageFactor(OgreMath.P_ENRAGED) > 1f);
    }

    @Test void theRubbleOpensWhenEnragedAndTheBookIsComplete() {
        assertEquals(7, OgreMath.BOOK.size());
        assertEquals(OgreMath.P_ENRAGED, OgreMath.openingPhase(OgreMath.RUBBLE));
        for (String id : OgreMath.BOOK) if (!OgreMath.RUBBLE.equals(id)) assertEquals(OgreMath.P_BRUTE, OgreMath.openingPhase(id), id);
    }

    @Test void theCallNeverPassesTheSoldierCap() {
        assertEquals(3, OgreMath.callCount(0, OgreMath.P_BRUTE));
        assertEquals(4, OgreMath.callCount(0, OgreMath.P_ENRAGED));
        assertEquals(1, OgreMath.callCount(3, OgreMath.P_BRUTE));
        assertEquals(0, OgreMath.callCount(4, OgreMath.P_ENRAGED));
        assertEquals(0, OgreMath.callCount(99, OgreMath.P_ENRAGED));
        assertEquals(3, OgreMath.callCount(-5, OgreMath.P_BRUTE));
    }

    @Test void theChargeIsBounded() {
        assertEquals(4.0, OgreMath.chargeDistance(0.0), 1e-9);
        assertEquals(16.0, OgreMath.chargeDistance(100.0), 1e-9);
        assertEquals(12.0, OgreMath.chargeDistance(10.0), 1e-9);
    }
}
