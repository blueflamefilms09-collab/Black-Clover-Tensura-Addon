package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SystemGateTest {
    @Test void releaseNeedsMasteryOnlyWithTheGate() {
        assertTrue(SystemGate.releaseAllowed(false, false), "gate off: the old behaviour");
        assertFalse(SystemGate.releaseAllowed(true, false));
        assertTrue(SystemGate.releaseAllowed(true, true));
    }

    @Test void storyStartsOnlyOnceAndOnlyAsTheUnique() {
        assertTrue(SystemGate.startsStory(true, true, SystemState.STAGE_SHINSO, false, 1.0), "mastered: any health");
        assertFalse(SystemGate.startsStory(true, false, SystemState.STAGE_SHINSO, false, 0.1), "not mastered: never, even at low health");
        assertFalse(SystemGate.startsStory(true, true, SystemState.STAGE_LADY, false, 0.1), "already the Lady");
        assertFalse(SystemGate.startsStory(true, true, SystemState.STAGE_SHINSO, true, 0.1), "a scene is already running");
        assertTrue(SystemGate.startsStory(false, false, SystemState.STAGE_SHINSO, false, 0.25), "gate off: the old quarter-health rule");
        assertFalse(SystemGate.startsStory(false, true, SystemState.STAGE_SHINSO, false, 0.26));
    }

    @Test void rankUpsAloneFillTheBar() {
        int ranks = SystemRules.MAX_RANK - SystemRules.BASE_RANK;
        assertTrue(ranks * SystemGate.PER_RANK >= 1.0, "25 rank-ups reach full mastery without a single press");
        assertTrue(SystemGate.PER_PRESS < SystemGate.PER_RANK && SystemGate.PER_KILL < SystemGate.PER_PRESS);
    }

    @Test void pointsAndPercentAreClamped() {
        assertEquals(40.0, SystemGate.points(0.04, 1000.0), 1e-9);
        assertEquals(1000.0, SystemGate.points(5.0, 1000.0), 1e-9);
        assertEquals(0.0, SystemGate.points(-1.0, 1000.0), 1e-9);
        assertEquals(0.0, SystemGate.points(0.5, -3.0), 1e-9);
        assertEquals(0, SystemGate.percent(0, 0));
        assertEquals(50, SystemGate.percent(500, 1000));
        assertEquals(100, SystemGate.percent(5000, 1000));
        assertEquals(99, SystemGate.percent(999.9, 1000));
    }

    @Test void mealsAreSmallAndCapped() {
        assertEquals(0.01, SystemGate.mealShare(1100), 1e-9);
        assertEquals(SystemGate.MEAL_CAP, SystemGate.mealShare(10_000_000L), 1e-12);
        assertEquals(0.0, SystemGate.mealShare(-5), 1e-12);
        assertTrue(SystemGate.lockedLine(37).contains("37%"));
    }
}
