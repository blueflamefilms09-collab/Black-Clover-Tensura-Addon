package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpearerMathTest {
    @Test void phasesFollowHealthAndNeverGoBack() {
        assertEquals(SpearerMath.P_SPEAR, SpearerMath.phaseOf(1f, 0));
        assertEquals(SpearerMath.P_CHAINS, SpearerMath.phaseOf(0.6f, 0));
        assertEquals(SpearerMath.P_FURY, SpearerMath.phaseOf(0.25f, 0));
        assertEquals(SpearerMath.P_FURY, SpearerMath.phaseOf(1f, SpearerMath.P_FURY));
    }

    @Test void movesOpenInTheirPhases() {
        assertEquals(7, SpearerMath.BOOK.size());
        assertEquals(SpearerMath.P_SPEAR, SpearerMath.openingPhase(SpearerMath.THRUST));
        assertEquals(SpearerMath.P_CHAINS, SpearerMath.openingPhase(SpearerMath.CHAIN_PULL));
        assertEquals(SpearerMath.P_FURY, SpearerMath.openingPhase(SpearerMath.RAIN));
        assertTrue(SpearerMath.pace(SpearerMath.P_FURY) < SpearerMath.pace(SpearerMath.P_CHAINS));
        assertTrue(SpearerMath.damageFactor(SpearerMath.P_FURY) > 1f);
    }

    @Test void regenerationOnlyWhileNobodyHurtsHer() {
        assertEquals(0f, SpearerMath.regenStep(500f, 1000f, 100L, 90L), "hurt a moment ago");
        assertTrue(SpearerMath.regenStep(500f, 1000f, 400L, 100L) > 0f);
        assertEquals(0f, SpearerMath.regenStep(1000f, 1000f, 9999L, 0L), "full health");
        assertEquals(1f, SpearerMath.regenStep(999f, 1000f, 9999L, 0L), 1e-4, "never above full");
        assertTrue(SpearerMath.regenStep(1f, 1000f, 9999L, 0L) <= 1000f * SpearerMath.REGEN_SHARE_PER_SECOND + 1e-3);
    }

    @Test void theChainPullIsBounded() {
        assertEquals(0.0, SpearerMath.pullDistance(2.0));
        assertEquals(8.0, SpearerMath.pullDistance(10.0), 1e-9);
        assertEquals(SpearerMath.PULL_MAX, SpearerMath.pullDistance(200.0), 1e-9);
    }
}
