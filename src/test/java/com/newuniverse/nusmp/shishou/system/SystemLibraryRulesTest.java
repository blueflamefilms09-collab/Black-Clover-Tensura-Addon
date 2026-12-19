package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Lane shinso-ui: the Library: eight books of two skills, bounded gifts, the study try, the pity and the saved form. */
class SystemLibraryRulesTest {
    @Test
    void theShelfIsCompleteAndTheBitsFit() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < SystemLibraryRules.BOOKS; i++) {
            SystemLibraryRules.Book b = SystemLibraryRules.book(i);
            assertNotNull(b);
            assertTrue(ids.add(b.id()), "two books share an id");
            assertEquals(3, b.tag().length());
            assertFalse(b.lore().isEmpty());
        }
        assertNull(SystemLibraryRules.book(SystemLibraryRules.BOOKS));
        assertTrue(SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK <= 62, "the learned mask fits a long");
    }

    @Test
    void theLayoutIsSevenRowsOfFourAndPlacesEveryBookOnce() {
        assertEquals(SystemLibraryRules.ROWS.length * SystemLibraryRules.PER_ROW, SystemLibraryRules.BOOKS, "every row is full");
        assertEquals(SystemLibraryRules.BOOKS, SystemLibraryRules.LAYOUT.length);
        Set<Integer> seen = new HashSet<>();
        for (int b : SystemLibraryRules.LAYOUT) { assertTrue(b >= 0 && b < SystemLibraryRules.BOOKS); assertTrue(seen.add(b), "book " + b + " is on the shelf twice"); }
        assertEquals("quiet_edge", SystemLibraryRules.book(0).id(), "the old books keep their positions (saved bits)");
        assertEquals("lady_letters", SystemLibraryRules.book(7).id());
    }

    @Test
    void xpLevelsAndTheirEffectsStayBounded() {
        assertEquals(0, SystemLibraryRules.levelOf(9));
        assertEquals(1, SystemLibraryRules.levelOf(10));
        assertEquals(3, SystemLibraryRules.levelOf(60));
        assertEquals(SystemLibraryRules.MAX_LEVEL, SystemLibraryRules.levelOf(SystemLibraryRules.MAX_XP));
        assertEquals(SystemLibraryRules.MAX_XP, SystemLibraryRules.nextAt(SystemLibraryRules.MAX_XP));
        assertEquals(30, SystemLibraryRules.nextAt(10));
        assertEquals(0, SystemLibraryRules.levelAt(0L, null, 5), "an unlearned skill has no level");
        assertEquals(1, SystemLibraryRules.levelAt(1L << 5, null, 5), "no table = level 1");
        int[] top = new int[SystemLibraryRules.SKILLS]; java.util.Arrays.fill(top, SystemLibraryRules.MAX_XP);
        assertTrue(SystemLibraryRules.discounted(100L, -1L, top) >= 100L - SystemLibraryRules.MAX_COST_CUT);
        assertTrue(SystemLibraryRules.restFactor(-1L, top) >= 0.75 - 1e-9);
        assertTrue(SystemLibraryRules.damageBoost(-1L, top) <= SystemLibraryRules.MAX_DAMAGE_BOOST);
        assertTrue(SystemLibraryRules.guardBoost(-1L, top) <= SystemLibraryRules.MAX_GUARD_BOOST);
        assertTrue(SystemLibraryRules.boostedGain(100L, -1L, top) <= 150L);
        assertTrue(SystemLibraryRules.discounted(100L, 1L, top) < SystemLibraryRules.discounted(100L, 1L, null) || SystemLibraryRules.discounted(100L, 1L, null) == 100L, "a higher level never gives less");
    }

    @Test
    void damageAndGuardGiftsStayUnderTheirCeilings() {
        assertEquals(0, SystemLibraryRules.damageBoost(0L));
        assertEquals(0, SystemLibraryRules.guardBoost(0L));
        assertTrue(SystemLibraryRules.damageBoost(-1L) > 0 && SystemLibraryRules.damageBoost(-1L) <= SystemLibraryRules.MAX_DAMAGE_BOOST);
        assertTrue(SystemLibraryRules.guardBoost(-1L) > 0 && SystemLibraryRules.guardBoost(-1L) <= SystemLibraryRules.MAX_GUARD_BOOST);
    }

    @Test
    void allTheGiftsStayUnderTheirCeilings() {
        long all = -1L;
        assertTrue(SystemLibraryRules.discounted(100L, all) >= 100L - SystemLibraryRules.MAX_COST_CUT, "at most 25% off");
        assertTrue(SystemLibraryRules.discounted(100L, all) < 100L, "the books do give something");
        assertTrue(SystemLibraryRules.restFactor(all) >= 0.75 - 1e-9);
        assertTrue(SystemLibraryRules.boostedGain(100L, all) <= 150L);
        assertEquals(100L, SystemLibraryRules.discounted(100L, 0L));
        assertEquals(1.0, SystemLibraryRules.restFactor(0L), 1e-9);
        assertEquals(1L, SystemLibraryRules.discounted(1L, all), "a cast never becomes free");
        assertEquals(0, SystemLibraryRules.learnedCount(0L));
        assertEquals(SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK, SystemLibraryRules.learnedCount(all));
    }

    @Test
    void aTryTeachesByChanceAndThePityNeverFailsTwiceInARow() {
        assertTrue(SystemLibraryRules.teaches(0, 0));
        assertFalse(SystemLibraryRules.teaches(99, 0));
        assertFalse(SystemLibraryRules.teaches(99, SystemLibraryRules.PITY - 1));
        assertTrue(SystemLibraryRules.teaches(99, SystemLibraryRules.PITY));
    }

    @Test
    void studyingPicksAnUnreadSkillAndRefusesForGoodReasons() {
        assertEquals(0, SystemLibraryRules.pickSkill(0L, 3, 0));
        assertEquals(1, SystemLibraryRules.pickSkill(0L, 3, 1));
        assertEquals(1, SystemLibraryRules.pickSkill(SystemLibraryRules.bit(3, 0), 3, 0));
        assertEquals(0, SystemLibraryRules.pickSkill(SystemLibraryRules.bit(3, 1), 3, 1));
        assertEquals(-1, SystemLibraryRules.pickSkill(SystemLibraryRules.bit(3, 0) | SystemLibraryRules.bit(3, 1), 3, 0));
        assertNull(SystemLibraryRules.refusal(0, 0L, 10, 100L, 0L));
        assertNotNull(SystemLibraryRules.refusal(-1, 0L, 10, 100L, 0L));
        assertTrue(SystemLibraryRules.refusal(0, 0L, 10, 100L, 700L).contains("resting"));
        assertTrue(SystemLibraryRules.refusal(0, 0L, 1, 100L, 0L).contains("Evolution points"));
        assertTrue(SystemLibraryRules.refusal(0, SystemLibraryRules.bit(0, 0) | SystemLibraryRules.bit(0, 1), 10, 100L, 0L).contains("read this book through"));
    }

    @Test
    void theStateSavesAndLoads() {
        SystemState s = new SystemState();
        s.libLearn(2, 1);
        s.libFail();
        s.libRest(5000L);
        SystemState back = SystemState.fromMap(s.toMap(), null);
        assertTrue(SystemLibraryRules.learned(back.libLearned(), 2, 1));
        assertEquals(5000L, back.libReadyAt());
        s.spendPoints(5);
        assertEquals(SystemRules.START_POINTS - 5, s.points());
        assertFalse(s.spendPoints(10_000));
    }
}
