package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LadyTalkTest {
    @Test void everyCategoryHasLinesAndPicksAreStable() {
        for (LadyTalk.Cat c : LadyTalk.Cat.values()) {
            for (long seed : new long[]{-3L, 0L, 1L, 99L, Long.MAX_VALUE, Long.MIN_VALUE}) {
                String l = LadyTalk.pick(c, seed);
                assertNotNull(l);
                assertFalse(l.isBlank());
                assertTrue(l.length() < 160, l);
            }
            assertEquals(LadyTalk.pick(c, 5), LadyTalk.pick(c, 5));
        }
    }
    @Test void skillLinesCanNameTheSkill() { assertTrue(LadyTalk.pick(LadyTalk.Cat.SKILL_NEW, 0).contains("%s")); }
}
