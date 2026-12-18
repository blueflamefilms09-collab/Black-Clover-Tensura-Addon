package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LegendaryMathTest {
    @Test void phasesFollowGuardAndHealthAndNeverGoBack() {
        assertEquals(LegendaryMath.P_MOUNTED, LegendaryMath.phaseOf(1f, false, 0));
        assertEquals(LegendaryMath.P_FOOT, LegendaryMath.phaseOf(0.7f, false, 0), "75% health also unseats him");
        assertEquals(LegendaryMath.P_FOOT, LegendaryMath.phaseOf(1f, true, 0), "a broken guard unseats him");
        assertEquals(LegendaryMath.P_UNLEASHED, LegendaryMath.phaseOf(0.3f, false, 0));
        assertEquals(LegendaryMath.P_UNLEASHED, LegendaryMath.phaseOf(1f, false, LegendaryMath.P_UNLEASHED), "never back");
    }

    @Test void movesBelongToTheirPhases() {
        assertEquals(9, LegendaryMath.BOOK.size());
        assertEquals(LegendaryMath.P_MOUNTED, LegendaryMath.closingPhase(LegendaryMath.CHARGE));
        assertEquals(LegendaryMath.P_UNLEASHED, LegendaryMath.closingPhase(LegendaryMath.COMBO));
        assertEquals(LegendaryMath.P_UNLEASHED, LegendaryMath.openingPhase(LegendaryMath.RUSH));
        for (String id : LegendaryMath.BOOK) assertTrue(LegendaryMath.openingPhase(id) <= LegendaryMath.closingPhase(id), id);
    }

    @Test void theGuardBreaksOnceAndStaysBroken() {
        LegendaryMath.Guard g = new LegendaryMath.Guard();
        assertFalse(g.hit(-5f));
        boolean broke = false;
        for (int i = 0; i < 100 && !broke; i++) broke = g.hit(LegendaryMath.guardOf(500f, true));
        assertTrue(broke && g.broken());
        assertFalse(g.hit(50f), "it breaks once");
        assertTrue(LegendaryMath.guardOf(1e9f, true) <= LegendaryMath.GUARD_MAX * 0.25f, "one hit never breaks it alone");
    }

    @Test void theRageDrainsToAFloorAndNeverKills() {
        float max = 9000f, health = 2700f;
        for (int i = 0; i < 2000; i++) health -= LegendaryMath.drainStep(health, max);
        assertEquals(max * LegendaryMath.DRAIN_FLOOR, health, 1.0f);
        assertEquals(0f, LegendaryMath.drainStep(max * 0.02f, max));
        assertTrue(LegendaryMath.drainStep(max, max) <= max * LegendaryMath.DRAIN_SHARE_PER_SECOND + 1e-3);
    }

    @Test void deathGazeIsThreePercentAndNeverCertain() {
        assertTrue(LegendaryMath.deathGaze(LegendaryMath.DEATH_GAZE_CHANCE, () -> 0.0299));
        assertFalse(LegendaryMath.deathGaze(LegendaryMath.DEATH_GAZE_CHANCE, () -> 0.03));
        assertFalse(LegendaryMath.deathGaze(0.0, () -> 0.0));
        assertEquals(1.5f, LegendaryMath.damageFactor(LegendaryMath.P_UNLEASHED));
    }
}
