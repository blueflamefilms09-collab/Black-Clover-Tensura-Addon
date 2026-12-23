package com.newuniverse.nusmp.skill.summon.grimoire;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GrimoireRulesTest {
    @Test
    void catalogueIsConsistentWithTheCreatures() {
        assertEquals(103, GrimoireCatalog.IDS.length);
        assertEquals("astrel", GrimoireCatalog.IDS[88]);
        assertFalse(GrimoireCatalog.creatable(88));    // found by a quest
        assertFalse(GrimoireCatalog.creatable(95));    // a fusion
        assertTrue(GrimoireCatalog.creatable(0));
        assertEquals(GrimoireCatalog.IDS.length, GrimoireCatalog.TYPE.length);
        assertEquals(GrimoireCatalog.IDS.length, GrimoireCatalog.RANK.length);
        for (int i = 0; i < GrimoireCatalog.IDS.length; i++) {
            assertEquals(i, GrimoireCatalog.index(GrimoireCatalog.IDS[i]));
            assertTrue(GrimoireCatalog.TYPE[i] >= 0 && GrimoireCatalog.TYPE[i] < GrimoireView.TYPES.length);
            assertTrue(GrimoireCatalog.RANK[i] >= 0 && GrimoireCatalog.RANK[i] <= 8);
        }
        assertEquals(-1, GrimoireCatalog.index("nope"));
        assertEquals(-1, GrimoireCatalog.index(null));
        // the twelve creatures of the mod are all cards of the story
        for (var s : com.newuniverse.nusmp.skill.rules.SummonSpecies.values()) assertTrue(GrimoireCatalog.index(s.id) >= 0, s.id);
    }

    @Test
    void clicksCreateAndFuse() {
        assertFalse(GrimoireRules.clickAllowed(103, 100));
        assertTrue(GrimoireRules.clickAllowed(105, 100));
        assertTrue(GrimoireRules.clickAllowed(5, 900));   // a clock that went backwards
        assertEquals(2000.0, GrimoireRules.createCost(1000, 2), 1e-9);
        assertEquals(0.0, GrimoireRules.createCost(Double.NaN, 2), 0);
        assertEquals(10, GrimoireRules.createCount(99, 50, 1e9, 10));
        assertEquals(1, GrimoireRules.createCount(-4, 50, 1e9, 10));
        assertEquals(3, GrimoireRules.createCount(10, 3, 1e9, 10));    // the free slots
        assertEquals(2, GrimoireRules.createCount(10, 50, 25, 10));    // the magicules
        assertEquals(0, GrimoireRules.createCount(5, 0, 1e9, 10));
        // chapter 876: insect + beast = bird; a Rank H insect and a Rank H beast make the first Rank H bird
        int bird = GrimoireRules.fuseResult("denka", "mousey");
        assertTrue(bird >= 0);
        assertEquals(2, GrimoireCatalog.TYPE[bird]);
        assertEquals(0, GrimoireCatalog.RANK[bird]);
        assertEquals(-1, GrimoireRules.fuseResult("denka", "hopper"));    // same type
        assertEquals(-1, GrimoireRules.fuseResult("denka", "pochi"));     // different rank
        assertEquals(-1, GrimoireRules.fuseResult("hayate", "cerorin"));  // a secret fusion: its own step
        assertEquals(-1, GrimoireRules.fuseResult("x", "y"));
    }

    @Test
    void ordersAndRanges() {
        assertTrue(GrimoireRules.inRange(0, 3));
        assertFalse(GrimoireRules.inRange(3, 3));
        assertFalse(GrimoireRules.inRange(-1, 3));
        assertEquals(0, GrimoireRules.cleanOrder(99));
        assertEquals(2, GrimoireRules.cleanOrder(2));
        assertEquals(8.0, GrimoireRules.engageRange(2), 0);
        assertEquals(28.0, GrimoireRules.engageRange(1), 0);
        assertEquals(16.0, GrimoireRules.engageRange(-5), 0);
    }

    @Test
    void stonesAndStrengthening() {
        assertEquals(0, GrimoireRules.stones(2));
        assertEquals(1, GrimoireRules.stones(3));
        assertEquals(6, GrimoireRules.stones(8));
        assertEquals(2, GrimoireRules.createCount(10, 50, 1e9, 10, 4, 2));    // 4 stones, 2 per card
        assertEquals(0, GrimoireRules.createCount(10, 50, 1e9, 10, 1, 2));
        assertEquals(10, GrimoireRules.createCount(10, 50, 1e9, 10, 0, 0));   // a card that needs no stone
        assertEquals(1, GrimoireRules.nextPlus(0));
        assertEquals(6, GrimoireRules.nextPlus(6));
        assertEquals(0, GrimoireRules.nextPlus(-9));
    }

    @Test
    void pagesOpenWithMasteryAndOnlyInsectAndBeastAreMadeDirectly() {
        assertTrue(GrimoireRules.pageOpen(0, 0, false) && GrimoireRules.pageOpen(1, 0, false));
        assertFalse(GrimoireRules.pageOpen(2, 0.05, false));
        assertTrue(GrimoireRules.pageOpen(2, 0.10, false));
        assertFalse(GrimoireRules.pageOpen(3, 0.19, false));
        assertTrue(GrimoireRules.pageOpen(4, 0.0, false));            // the Power page (stat buffs, blessings) is open from the start
        assertFalse(GrimoireRules.pageOpen(5, 1.0, false));
        assertTrue(GrimoireRules.pageOpen(5, 0.0, true));
        assertTrue(GrimoireRules.mayCreate(GrimoireCatalog.index("denka"), 0));           // insect
        assertTrue(GrimoireRules.mayCreate(GrimoireCatalog.index("pochi"), 0));          // beast
        assertFalse(GrimoireRules.mayCreate(GrimoireCatalog.index("kokko"), 1.0));       // bird: by fusion
        assertFalse(GrimoireRules.mayCreate(GrimoireCatalog.index("dradra"), 1.0));      // dragon: by fusion
        assertFalse(GrimoireRules.mayCreate(GrimoireCatalog.index("rook"), 0.3));        // an own follower: not before 60 %
        assertTrue(GrimoireRules.mayCreate(GrimoireCatalog.index("rook"), 0.6));
    }

    @Test
    void makeIsGreyOnlyForARealReason() {
        // the owner's case: plenty of magicules, a Rank E card (1 crystal), no crystal held -> crystals, never "not found yet"
        assertEquals(GrimoireRules.MAKE_CRYSTALS, GrimoireRules.makeBlock(10, 1e9, GrimoireRules.createCost(500, 3), 0, GrimoireRules.stones(3)));
        assertEquals(GrimoireRules.MAKE_OK, GrimoireRules.makeBlock(10, 1e9, GrimoireRules.createCost(500, 3), 1, GrimoireRules.stones(3)));
        assertEquals(GrimoireRules.MAKE_BOOK_FULL, GrimoireRules.makeBlock(0, 1e9, 0, 99, 0));
        assertEquals(GrimoireRules.MAKE_MAGICULES, GrimoireRules.makeBlock(5, 100, 2000, 6, 6));
        assertEquals(GrimoireRules.MAKE_OK, GrimoireRules.makeBlock(1, 0, 0, 0, 0));          // Rank H/G/F: free, only a slot is needed
        // the button and Create agree: whenever the rule says ok, a click makes at least one card
        for (int free = 0; free < 3; free++) for (int held = 0; held < 3; held++) for (double mp : new double[]{0, 999, 1e9})
            assertEquals(GrimoireRules.makeBlock(free, mp, 1000, held, 1) == GrimoireRules.MAKE_OK, GrimoireRules.createCount(1, free, mp, 1000, held, 1) > 0);
    }
}
