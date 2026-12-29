package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NamelessLootTest {
    @Test
    void poolIsUniqueWellFormedAndFitsAMask() {
        Set<String> ids = new HashSet<>();
        for (NamelessLoot.Entry e : NamelessLoot.POOL) {
            assertTrue(e.id().startsWith("tensura:"), e.id());
            assertTrue(ids.add(e.id()), "duplicate " + e.id());
            assertFalse(e.name().isBlank());
            assertFalse(e.blurb().isBlank());
        }
        assertTrue(NamelessLoot.POOL.size() <= 62);
    }

    @Test
    void shareNeedsOnePercentOfHisHealth() {
        assertTrue(NamelessLoot.qualifies(100, 10000));
        assertFalse(NamelessLoot.qualifies(99, 10000));
        assertFalse(NamelessLoot.qualifies(5000, 0));
    }

    @Test
    void sceptreRollIsThreePercentAndEdgesAreSafe() {
        assertTrue(NamelessLoot.rollSceptre(NamelessLoot.SCEPTRE_CHANCE, () -> 0.0299));
        assertFalse(NamelessLoot.rollSceptre(NamelessLoot.SCEPTRE_CHANCE, () -> 0.03));
        assertFalse(NamelessLoot.rollSceptre(0.0, () -> 0.0));
        assertTrue(NamelessLoot.rollSceptre(1.0, () -> 0.9999));
        assertFalse(NamelessLoot.rollSceptre(Double.NaN, () -> 0.0));
    }

    @Test
    void pendingIsBounded() {
        assertEquals(1, NamelessLoot.addPending(0, 1));
        assertEquals(NamelessLoot.MAX_PENDING, NamelessLoot.addPending(NamelessLoot.MAX_PENDING, 5));
        assertEquals(0, NamelessLoot.addPending(-4, -2));
        assertEquals(NamelessLoot.MAX_PENDING, NamelessLoot.addPending(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    @Test
    void aPickIsLegalOnlyForAnExistingUnownedSkillWithAPickPending() {
        long all = (1L << NamelessLoot.POOL.size()) - 1;
        assertTrue(NamelessLoot.canPick(0, 1, 0L, all));
        assertFalse(NamelessLoot.canPick(0, 0, 0L, all), "nothing pending");
        assertFalse(NamelessLoot.canPick(0, 1, 1L, all), "owned");
        assertFalse(NamelessLoot.canPick(0, 1, 0L, all & ~1L), "not in the registry");
        assertFalse(NamelessLoot.canPick(-1, 1, 0L, all));
        assertFalse(NamelessLoot.canPick(NamelessLoot.POOL.size(), 1, 0L, all));
        assertFalse(NamelessLoot.canPick(63, 1, 0L, -1L));
    }

    private static long bits(int[] a) { long m = 0; for (int i : a) m |= 1L << i; return m; }
    private static long list(int l) { long m = 0; for (String s : NamelessLoot.BY_STEP.get(l)) m |= 1L << NamelessLoot.index(s); return m; }

    @Test
    void eachDifficultyOffersItsOwnSkills() {
        long all = (1L << NamelessLoot.POOL.size()) - 1; java.util.Random r = new java.util.Random(4);
        for (int s = 0; s < 6; s++) for (String n : NamelessLoot.BY_STEP.get(s)) assertTrue(NamelessLoot.index(n) >= 0, n);
        for (int s = 0; s < 5; s++) for (int k = 0; k < 200; k++) {
            int[] d = NamelessLoot.draw(s, false, 0, all, r::nextInt); assertEquals(new int[]{2, 3, 3, 4, 4}[s], d.length); assertEquals(d.length, Long.bitCount(bits(d)), "twice"); assertEquals(0, bits(d) & ~list(s), "from another difficulty");
            int[] g = NamelessLoot.draw(s, true, 0, all, r::nextInt); assertEquals(d.length + 1, g.length); assertNotEquals(0, 1L << g[g.length - 1] & list(s + 1), "the great one is the last and comes from the next list");
        }
    }

    @Test
    void ownedSkillsAreLeftOutAndGapsAreFilled() {
        long all = (1L << NamelessLoot.POOL.size()) - 1; java.util.Random r = new java.util.Random(5);
        long own = list(3) & ~(1L << NamelessLoot.index("hellfire")); int[] d = NamelessLoot.draw(3, false, own, all, r::nextInt);
        assertEquals(4, d.length); assertEquals(0, bits(d) & own); assertNotEquals(0, bits(d) & 1L << NamelessLoot.index("hellfire")); assertEquals(0, bits(d) & ~(list(3) | list(2)));
        d = NamelessLoot.draw(0, false, list(0), all, r::nextInt); assertEquals(2, d.length); assertEquals(0, bits(d) & ~list(1), "nothing left below: the next list");
        assertEquals(0, NamelessLoot.draw(4, true, all, all, r::nextInt).length); assertEquals(0, NamelessLoot.draw(4, true, 0, 0, r::nextInt).length);
        assertEquals(4, NamelessLoot.draw(99, false, 0, all, r::nextInt).length); assertEquals(2, NamelessLoot.draw(-3, false, 0, all, r::nextInt).length);
    }

    @Test
    void aGreatFightNeedsAnEqualShareAndNoDeath() {
        assertTrue(NamelessLoot.great(10, 1000, 1, false)); assertFalse(NamelessLoot.great(1000, 1000, 1, true));
        assertTrue(NamelessLoot.great(250, 1000, 4, false)); assertFalse(NamelessLoot.great(249, 1000, 4, false));
    }
}
