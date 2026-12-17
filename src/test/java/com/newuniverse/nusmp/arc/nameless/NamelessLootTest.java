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
}
