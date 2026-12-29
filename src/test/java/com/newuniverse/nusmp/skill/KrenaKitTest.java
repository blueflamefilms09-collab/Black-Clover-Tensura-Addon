package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KrenaKitTest {
    @Test void fourSixEightBoundedMovesWithUniqueIds() {
        int[] want = {4, 6, 8};
        for (int t = 0; t < 3; t++) {
            Move[] kit = KrenaKit.forTier(t);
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
        Move overlord = find(KrenaKit.UNIQUE, "overlord_sword");
        assertEquals(24, overlord.power(), 1e-9);
        assertEquals(0.25, KrenaKit.unlockAt(overlord), 1e-9);
        assertEquals(0.75, KrenaKit.unlockAt(find(KrenaKit.UNIQUE, "guard_break")), 1e-9);
        assertEquals(0.0, KrenaKit.unlockAt(find(KrenaKit.UNIQUE, "true_slash")), 1e-9);
        assertEquals(45, find(KrenaKit.ULTIMATE, "rider_dive").power(), 1e-9);
        assertTrue(find(KrenaKit.ULTIMATE, "rider_dive").has("ride"));
        assertEquals(90, find(KrenaKit.ULTIMATE, "mount_dragon").cooldown());
        assertEquals(30, find(KrenaKit.ULTIMATE, "super_charge").num("mounted", 0), 1e-9);
        assertEquals(2.0, KrenaKit.costPercent(0)); assertEquals(4.0, KrenaKit.costPercent(1)); assertEquals(6.0, KrenaKit.costPercent(2));
        assertEquals(1000.0, KrenaKit.costFloor(2));
        assertTrue(find(KrenaKit.EXTRA, "limit").has("weak"));
        assertFalse(find(KrenaKit.ULTIMATE, "limit").has("weak"), "no weakness at the Ultimate");
    }

    @Test void theOldKitIsStillInThePartyTable() {
        assertEquals("limit_break", PartyTable.ALL.get(0).id());
        assertTrue(PartyTable.byId("heavenly_rider_emperor").moves().length >= 5);
    }

    private static Move find(Move[] kit, String id) {
        for (Move m : kit) if (m.id().equals(id)) return m;
        throw new AssertionError("no move " + id);
    }
}
