package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EvolutionRulesTest {
    @Test void strongerVictimsPayMore() {
        assertEquals(0, EvolutionRules.baseHundredths(0.05));
        assertTrue(EvolutionRules.baseHundredths(1.0) > EvolutionRules.baseHundredths(0.3));
        assertEquals(EvolutionRules.MAX_KILL_HUNDREDTHS, EvolutionRules.baseHundredths(500));
        assertEquals(1.0, EvolutionRules.ratio(0, 0, 20, 20), 1e-9, "no EP known: health decides");
        assertEquals(4.0, EvolutionRules.ratio(400, 100, 1, 1), 1e-9);
    }
    @Test void repeatsPayLessAndStopAtTen() {
        long t = 0; int total = 0; long now = 100;
        for (int i = 0; i < 10; i++) { var r = EvolutionRules.kill(t, now, 100); t = r.packed(); total += r.hundredths(); now += 10; }
        assertEquals(100 + 90 + 80 + 70 + 60 + 50 + 40 + 30 + 20 + 10, total);
        assertEquals(0, EvolutionRules.kill(t, now, 100).hundredths(), "the 11th pays nothing");
        assertEquals(t, EvolutionRules.kill(t, now, 100).packed(), "an unpaid kill does not refresh the lock");
    }
    @Test void twoDaysLaterItPaysAgain() {
        long t = EvolutionRules.pack(1000, 10);
        assertEquals(0, EvolutionRules.kill(t, 1000 + EvolutionRules.LOCK_TICKS - 1, 100).hundredths());
        assertEquals(100, EvolutionRules.kill(t, 1000 + EvolutionRules.LOCK_TICKS, 100).hundredths());
    }
    @Test void packRoundTrips() { assertEquals(7, EvolutionRules.countOf(EvolutionRules.pack(123456789L, 7))); assertEquals(123456789L, EvolutionRules.tickOf(EvolutionRules.pack(123456789L, 7))); }
}
