package com.newuniverse.nusmp.skill.rules;

import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MirenRulesTest {
    @Test void trialGates() {
        assertTrue(MirenRules.available(1, true, false, 0.0, false, 0));
        assertFalse(MirenRules.available(1, true, true, 0.0, false, 0));       // trial 1 is before the Ultimate
        assertFalse(MirenRules.available(1, false, false, 0.0, false, 0));      // needs the book
        assertFalse(MirenRules.available(1, true, false, 0.0, false, 1));       // already won
        assertFalse(MirenRules.available(2, true, false, 0.49, false, 0));
        assertTrue(MirenRules.available(2, true, false, 0.5, false, 0));
        assertTrue(MirenRules.available(2, true, true, 0.0, false, 0));
        assertFalse(MirenRules.available(3, true, true, 0.9, false, 0));
        assertTrue(MirenRules.available(3, true, true, 1.0, true, 0));
        assertEquals("", MirenRules.why(1, true, false, 0, false, 0));
        assertFalse(MirenRules.why(3, true, false, 0, false, 0).isEmpty());
        assertEquals(7, MirenRules.markDone(MirenRules.markDone(MirenRules.markDone(0, 1), 2), 3));
        assertEquals(0, MirenRules.markDone(0, 9));
    }

    @Test void rostersAreRealCardsAndBounded() {
        for (int t = 1; t <= 3; t++) {
            var r = MirenRules.roster(t);
            assertTrue(r.length >= 5);
            for (var c : r) {
                assertNotNull(SummonSpecies.byId(c.species()), c.species());
                int i = GrimoireCatalog.index(c.species());
                assertTrue(i >= 0, c.species());
                assertTrue(c.rank() >= 0 && c.rank() <= 8);
            }
            assertTrue(MirenRules.field(t) <= MirenRules.MAX_FOES);
        }
        assertEquals(5, MirenRules.roster(1).length);
        for (var c : MirenRules.roster(1)) assertEquals(5, c.rank());           // Rank C
        for (var c : MirenRules.roster(2)) assertEquals(2, c.command());        // Generals
        assertEquals(9, MirenRules.roster(3).length);                           // nine types
        java.util.Set<Integer> types = new java.util.HashSet<>();
        for (var c : MirenRules.roster(3)) types.add(GrimoireCatalog.TYPE[GrimoireCatalog.index(c.species())]);
        assertEquals(9, types.size());
        assertEquals(3, MirenRules.duelRoster(0).length);
        assertTrue(MirenRules.duelRoster(7)[0].rank() <= 6);
    }

    @Test void numbersGrow() {
        assertTrue(MirenRules.creatureHealth(5, 0) < MirenRules.creatureHealth(7, 0));
        assertTrue(MirenRules.creatureHealth(7, 0) < MirenRules.creatureHealth(7, 2));
        assertTrue(MirenRules.mirenHealth(1) < MirenRules.mirenHealth(2) && MirenRules.mirenHealth(2) < MirenRules.mirenHealth(3));
        assertTrue(MirenRules.mirenDamage(1) < MirenRules.mirenDamage(3));
    }

    @Test void movesAreFair() {
        for (int i = 0; i < MirenRules.MOVES; i++) { assertNotNull(MirenRules.move(i)); assertTrue(MirenRules.fair(MirenRules.move(i)), "move " + i); }
        assertNull(MirenRules.move(MirenRules.MOVES));
    }

    @Test void choosingRespectsRangeCooldownAndHabits() {
        long[] ready = new long[MirenRules.MOVES];
        assertEquals(-1, MirenRules.choose(100, 1.0, 0, ready, false, false, false, 0.5));        // nothing in range
        int m = MirenRules.choose(8, 1.0, 0, ready, false, false, false, 0.0);
        assertTrue(m == MirenRules.NEEDLE || m == MirenRules.FAN || m == MirenRules.DASH);
        for (int i = 0; i < MirenRules.MOVES; i++) ready[i] = 1000;
        assertEquals(-1, MirenRules.choose(3, 0.1, 10, ready, true, false, false, 0.3));          // all cooling down
        ready = new long[MirenRules.MOVES];
        for (double r = 0; r < 1; r += 0.05) assertNotEquals(MirenRules.GUARD, MirenRules.choose(3, 1.0, 0, ready, false, false, false, r)); // guard only when hurt
        boolean muster = false;
        for (double r = 0; r < 1; r += 0.02) if (MirenRules.choose(10, 1.0, 0, ready, true, false, false, r) == MirenRules.MUSTER) muster = true;
        assertTrue(muster);
        for (double r = 0; r < 1; r += 0.02) assertNotEquals(MirenRules.MUSTER, MirenRules.choose(10, 1.0, 0, ready, false, false, false, r));
        int plain = 0, blocking = 0;
        for (double r = 0; r < 1; r += 0.01) { if (MirenRules.choose(3, 1.0, 0, ready, false, false, false, r) == MirenRules.SPREAD) plain++; if (MirenRules.choose(3, 1.0, 0, ready, false, true, false, r) == MirenRules.SPREAD) blocking++; }
        assertTrue(blocking > plain);                                                              // a blocker meets the guard breaker more often
    }

    @Test void dailyDuelAndSkins() {
        long d = MirenRules.epochDay(86_400_000L * 20000 + 5);
        assertEquals(20000, d);
        assertTrue(MirenRules.mayDuel(d, d - 1));
        assertFalse(MirenRules.mayDuel(d, d));
        assertEquals(6, MirenRules.skinCount());
        assertNull(MirenRules.skin(0));
        assertNotNull(MirenRules.skin(6));
        assertTrue(MirenRules.mayBuy(5, 0, 1));
        assertFalse(MirenRules.mayBuy(2, 0, 1));
        assertFalse(MirenRules.mayBuy(9, MirenRules.withSkin(0, 1), 1));
        assertTrue(MirenRules.mayWear(0, 0));
        assertFalse(MirenRules.mayWear(0, 2));
        assertTrue(MirenRules.mayWear(MirenRules.withSkin(0, 2), 2));
        assertTrue(MirenRules.marksForTrial(3) > MirenRules.marksForTrial(1));
    }

    @Test void rankBChoicesAreCatalogueCards() {
        int[] c = MirenRules.rankBChoices(GrimoireCatalog.RANK, GrimoireCatalog.FUSIONS_FROM, GrimoireCatalog.FUSIONS_FROM);
        assertTrue(c.length >= 10);
        for (int i : c) assertEquals(6, GrimoireCatalog.RANK[i]);
    }
}
