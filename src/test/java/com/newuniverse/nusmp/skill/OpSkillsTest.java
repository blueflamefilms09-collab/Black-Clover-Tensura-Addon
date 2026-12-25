package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpSkillsTest {
    @Test void knownOpSkillsAnnounce() {
        assertTrue(OpSkills.isOp("shishou"));
        assertTrue(OpSkills.isOp("unlimited_gacha"));
        assertFalse(OpSkills.isOp("sharingan"));
        assertFalse(OpSkills.isOp(null));
    }

    @Test void lineNamesPlayerAndSkillAndCapsLongNames() {
        assertEquals("Rimuru has awakened the Shinso System!", OpSkills.line("Rimuru", "shinso_system"));
        assertTrue(OpSkills.line("x".repeat(100), "shishou").startsWith("x".repeat(32) + " has"));
    }
}
