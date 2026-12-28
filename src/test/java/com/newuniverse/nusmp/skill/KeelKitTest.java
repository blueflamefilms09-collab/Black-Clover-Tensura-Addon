package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeelKitTest {
    @Test
    void thePlansMovesUnlocksAndCosts() {
        assertEquals(4, KeelKit.forTier(0).length);
        assertEquals(6, KeelKit.forTier(1).length);
        assertEquals(7, KeelKit.forTier(2).length);
        for (int t = 0; t < 3; t++) for (var m : KeelKit.forTier(t)) {
            assertTrue(m.cooldown() >= PartyTable.MIN_COOLDOWN, m.id());
            double want = m.id().equals("tear") || m.id().equals("drops") ? 10 : m.kind() == PartyTable.Kind.HEAL || m.kind() == PartyTable.Kind.CLEANSE ? 3 : KrenaKit.costPercent(t);
            assertEquals(want, KeelKit.costPercent(t, m), 1e-9, m.id());
        }
        assertEquals(0.5, KeelKit.unlockAt(KeelKit.UNIQUE[4]), 1e-9);
        assertEquals(0.75, KeelKit.unlockAt(KeelKit.UNIQUE[5]), 1e-9);
    }
}
