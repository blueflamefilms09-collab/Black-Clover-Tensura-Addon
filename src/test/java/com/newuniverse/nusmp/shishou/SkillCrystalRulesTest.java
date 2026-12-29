package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkillCrystalRulesTest {
    @Test void chancesAreLowAndGrowWithGrade() {
        for (int g = 1; g < 4; g++) assertTrue(SkillCrystalRules.chancePercent(g) < SkillCrystalRules.chancePercent(g + 1));
        assertTrue(SkillCrystalRules.chancePercent(4) <= 25.0);
        assertEquals(0.0, SkillCrystalRules.chancePercent(0));
    }
    @Test void rollAndScale() {
        assertTrue(SkillCrystalRules.carries(1, 100, 0.01));
        assertFalse(SkillCrystalRules.carries(1, 100, 0.05));
        assertFalse(SkillCrystalRules.carries(1, 0, 0.0), "scale 0 turns it off");
        assertTrue(SkillCrystalRules.carries(1, 200, 0.05), "scale 200 doubles 3 % to 6 %");
        assertFalse(SkillCrystalRules.carries(0, 100, 0.0));
    }
    @Test void bearersAreRare() {
        assertTrue(SkillCrystalRules.bearer(SkillCrystalRules.DEFAULT_BEARER_PERMILLE, 0.019));
        assertFalse(SkillCrystalRules.bearer(SkillCrystalRules.DEFAULT_BEARER_PERMILLE, 0.02));
        assertFalse(SkillCrystalRules.bearer(0, 0.0));
    }
    @Test void pickByWeight() {
        assertEquals(-1, SkillCrystalRules.pick(List.of(), 0.5));
        assertEquals(0, SkillCrystalRules.pick(List.of(10, 10), 0.0));
        assertEquals(1, SkillCrystalRules.pick(List.of(10, 10), 0.9999));
        assertEquals(1, SkillCrystalRules.pick(List.of(0, 5), 0.0), "a zero weight is never picked");
        assertEquals(5, SkillCrystalRules.weight(false, 99));
        assertEquals(40, SkillCrystalRules.weight(true, 40));
    }
}
