package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JeanQuestMathTest {
    @Test
    void killsCountOnlyWhileTheFavourIsOfferedAndStopAtTheGoal() {
        assertEquals(1, JeanQuestMath.addKill(JeanQuestMath.OFFERED, 0, 12));
        assertEquals(12, JeanQuestMath.addKill(JeanQuestMath.OFFERED, 12, 12));
        assertEquals(5, JeanQuestMath.addKill(JeanQuestMath.NONE, 5, 12), "not offered: no count");
        assertEquals(5, JeanQuestMath.addKill(JeanQuestMath.DONE, 5, 12));
        assertEquals(1, JeanQuestMath.addKill(JeanQuestMath.OFFERED, -9, 12), "a bad saved value cannot go negative");
    }

    @Test
    void theGoalFinishesTheFavourOnce() {
        assertEquals(JeanQuestMath.OFFERED, JeanQuestMath.stageAfter(JeanQuestMath.OFFERED, 11, 12));
        assertEquals(JeanQuestMath.DONE, JeanQuestMath.stageAfter(JeanQuestMath.OFFERED, 12, 12));
        assertEquals(JeanQuestMath.TOLD, JeanQuestMath.stageAfter(JeanQuestMath.TOLD, 12, 12), "later stages never move back");
        assertTrue(JeanQuestMath.complete(0, 0), "goal 0 = no favour");
    }

    @Test
    void onlyAThankedPlayerMayGoUpUnlessTheFavourIsOff() {
        assertFalse(JeanQuestMath.mayAscend(JeanQuestMath.NONE, 12));
        assertFalse(JeanQuestMath.mayAscend(JeanQuestMath.OFFERED, 12));
        assertFalse(JeanQuestMath.mayAscend(JeanQuestMath.DONE, 12), "done but not yet thanked");
        assertTrue(JeanQuestMath.mayAscend(JeanQuestMath.TOLD, 12));
        assertTrue(JeanQuestMath.mayAscend(JeanQuestMath.OFFERED, 0), "favour switched off");
        assertFalse(JeanQuestMath.mayAscend(JeanQuestMath.NONE, 0));
    }

    @Test
    void thePartyIsBounded() {
        assertEquals(1, JeanQuestMath.partySize(0));
        assertEquals(JeanQuestMath.MAX_PARTY, JeanQuestMath.partySize(50));
    }
}
