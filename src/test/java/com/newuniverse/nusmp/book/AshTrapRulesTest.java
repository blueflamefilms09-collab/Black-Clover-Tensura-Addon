package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AshTrapRulesTest {
    @Test
    void theFourthReplacesTheOldest() {
        assertEquals(0, AshTrapRules.makeRoom(2, 3));
        assertEquals(1, AshTrapRules.makeRoom(3, 3));
        assertEquals(4, AshTrapRules.makeRoom(5, 2), "a lowered limit takes the rest away too");
    }

    @Test
    void chargesAreNeverOverspent() {
        assertEquals(0, AshTrapRules.spent(3, 0, false));
        assertEquals(1, AshTrapRules.spent(3, 0, true));
        assertEquals(2, AshTrapRules.spent(3, 2, true));
        assertEquals(1, AshTrapRules.spent(1, 3, false));
    }

    @Test
    void aSpellStrikesTheTrapItCovers() {
        assertTrue(AshTrapRules.covers(3, 12, 4));
        assertFalse(AshTrapRules.covers(5, 12, 4));
        assertFalse(AshTrapRules.covers(1, 0, 4), "a shield round the caster is no strike");
        assertFalse(AshTrapRules.covers(5, 12, 18), "a search over a wide field is no strike");
        assertEquals(1, AshTrapRules.toSegmentSqr(5, 1, 0, 0, 0, 0, 10, 0, 0), 1e-9);
        assertEquals(4, AshTrapRules.toSegmentSqr(12, 0, 0, 0, 0, 0, 10, 0, 0), 1e-9);
    }
}
