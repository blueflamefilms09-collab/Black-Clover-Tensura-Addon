package com.newuniverse.nusmp.skill.release;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillReleaseRulesTest {
    @Test void pricesGrowWithTierAndScale() {
        assertEquals(1_000_000L, SkillReleaseRules.priceBronze(0, 100));
        assertTrue(SkillReleaseRules.priceBronze(1, 100) < SkillReleaseRules.priceBronze(2, 100));
        assertTrue(SkillReleaseRules.priceBronze(2, 100) < SkillReleaseRules.priceBronze(3, 100));
        assertEquals(12_000_000L, SkillReleaseRules.priceBronze(3, 100));
        assertEquals(0L, SkillReleaseRules.priceBronze(3, 0));
        assertEquals(6_000_000L, SkillReleaseRules.priceBronze(3, 50));
        assertEquals(12_000_000L * 10, SkillReleaseRules.priceBronze(3, 5000), "the scale is capped at 1000 percent");
    }
    @Test void theSwordSkillsStayWhileTheSwordIsHeld() {
        assertTrue(SkillReleaseRules.blocked("shinso_system", true));
        assertFalse(SkillReleaseRules.blocked("shinso_system", false));
        assertFalse(SkillReleaseRules.blocked("firebolt", true));
    }
}
