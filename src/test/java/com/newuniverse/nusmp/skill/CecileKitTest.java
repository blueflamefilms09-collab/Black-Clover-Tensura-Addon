package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CecileKitTest {
    @Test void fourSevenEightBoundedMovesWithUniqueIds() {
        int[] want = {4, 7, 8};
        for (int t = 0; t < 3; t++) {
            Move[] kit = CecileKit.forTier(t);
            assertEquals(want[t], kit.length, "tier " + t);
            Set<String> ids = new HashSet<>();
            for (Move m : kit) {
                assertTrue(ids.add(m.id()), m.id());
                assertTrue(m.hits() >= 1 && m.hits() <= PartyTable.MAX_HITS, m.id());
                assertTrue(m.cooldown() >= PartyTable.MIN_COOLDOWN, m.id());
                assertTrue(m.power() >= 0 && m.power() <= 100 && m.range() >= 0 && m.range() <= 50, m.id());
            }
        }
    }

    @Test void theOwnerApprovedNumbers() {
        assertEquals(5, CecileKit.WHEEL.length);
        for (Move b : CecileKit.WHEEL) assertTrue(b.has("bolt"), b.id());
        assertEquals(0.25, CecileKit.unlockAt(CecileKit.UNIQUE[5]), 1e-9);
        assertEquals(0.75, CecileKit.unlockAt(CecileKit.UNIQUE[6]), 1e-9);
        assertEquals(1.0, CecileKit.costPercent(1, CecileKit.UNIQUE[1]), 1e-9);
        assertEquals(8.0, CecileKit.costPercent(0, CecileKit.EXTRA[0]), 1e-9);
        assertEquals(500.0, CecileKit.costFloor(0, CecileKit.EXTRA[0]), 1e-9);
    }
}
