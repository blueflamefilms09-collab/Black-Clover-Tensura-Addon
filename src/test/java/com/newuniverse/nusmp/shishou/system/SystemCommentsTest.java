package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SystemCommentsTest {
    @Test void everySituationGivesABoxedLineForAnySeed() {
        for (int stage = 0; stage <= 4; stage++) for (int pct : new int[]{0, 70, 100}) for (boolean rel : new boolean[]{false, true}) for (double hp : new double[]{0.1, 1.0})
            for (long seed : new long[]{-7L, 0L, 3L, Long.MAX_VALUE, Long.MIN_VALUE}) {
                String c = SystemComments.pick(stage, pct, rel, hp, 5, seed);
                assertTrue(c.startsWith("《") && c.endsWith("》") && c.length() > 4 && c.length() < 100, c);
            }
    }
    @Test void situationChoosesTheBank() {
        assertTrue(SystemComments.pick(1, 100, false, 1.0, 5, 0).contains("ready") || SystemComments.pick(1, 100, false, 1.0, 5, 0).contains("Mastery complete") || SystemComments.pick(1, 100, false, 1.0, 5, 0).contains("prepared"));
        assertNotEquals(SystemComments.pick(1, 0, false, 1.0, 5, 0), SystemComments.pick(1, 100, false, 1.0, 5, 0));
    }
    @Test void compactNumbers() {
        assertEquals("999", SystemGate.compact(999));
        assertEquals("1.2K", SystemGate.compact(1234));
        assertEquals("1.5M", SystemGate.compact(1_500_000));
        assertEquals("Magicule: 1.0K / 2.5M", SystemGate.pair("Magicule", 1000, 2_500_000));
    }
}
