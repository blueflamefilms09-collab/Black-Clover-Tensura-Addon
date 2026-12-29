package com.newuniverse.nusmp.ultimate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why: the owner approved this table (2026-12-29); a change of a number needs a new yes. */
class SealCrushRulesTest {
    @Test
    void theApprovedNumbers() {
        assertEquals(14.0, SealCrushRules.RANGE);
        assertEquals(4.0, SealCrushRules.radius(1.0));
        float[] raw = {8f, 14f, 32f};
        for (int i = 0; i < 3; i++) {
            assertEquals(raw[i], SealCrushRules.raw(i, 1.0));
            assertEquals(20 * i, SealCrushRules.tick(i));
        }
        assertEquals(0f, SealCrushRules.raw(3, 1.0));
        assertEquals(0f, SealCrushRules.raw(2, 0.0));
        assertTrue(SealCrushRules.raw(2, 1000.0) <= UltimateRules.MAX_RAW);
        assertTrue(SealCrushRules.END_TICK > SealCrushRules.tick(UltimateRules.PULSES - 1));
    }

    @Test
    void onlyTheLastCrushEndsAWeakFoeAndNeverABossOrAPlayer() {
        assertTrue(SealCrushRules.finishes(2, 19, 100, false, false));
        assertFalse(SealCrushRules.finishes(2, 20, 100, false, false));
        assertFalse(SealCrushRules.finishes(1, 1, 100, false, false));
        assertFalse(SealCrushRules.finishes(2, 1, 100, true, false));
        assertFalse(SealCrushRules.finishes(2, 1, 100, false, true));
    }

    @Test
    void everyCrushShrinksAndABossHalfAsMuch() {
        assertEquals(-0.2, SealCrushRules.shrink(0, false), 1e-9);
        assertEquals(-0.6, SealCrushRules.shrink(2, false), 1e-9);
        assertEquals(-0.3, SealCrushRules.shrink(2, true), 1e-9);
    }
}
