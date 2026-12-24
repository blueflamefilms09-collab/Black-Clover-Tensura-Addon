package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DogoraKitTest {
    @Test void fourSixEightBoundedMovesWithUniqueIds() {
        int[] want = {4, 6, 8};
        for (int t = 0; t < 3; t++) {
            Move[] kit = DogoraKit.forTier(t);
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
        assertEquals(0.25, DogoraKit.unlockAt(find(DogoraKit.UNIQUE, "peerless_slash")), 1e-9);
        assertEquals(0.75, DogoraKit.unlockAt(find(DogoraKit.UNIQUE, "shield_bash")), 1e-9);
        assertEquals(50, find(DogoraKit.ULTIMATE, "exploding_flame").power(), 1e-9);
        assertEquals(60, find(DogoraKit.ULTIMATE, "kagutsuchi").cooldown());
        assertEquals(6.0, DogoraKit.costPercent(2));
    }

    private static Move find(Move[] kit, String id) {
        for (Move m : kit) if (m.id().equals(id)) return m;
        throw new AssertionError("no move " + id);
    }
}
