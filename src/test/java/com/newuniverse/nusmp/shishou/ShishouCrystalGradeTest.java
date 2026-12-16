package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShishouCrystalGradeTest {
    @Test void gradesAndValues() {
        assertEquals(1, ShishouPredation.crystalGrade("tensura:low_quality_magic_crystal"));
        assertEquals(2, ShishouPredation.crystalGrade("tensura:medium_quality_magic_crystal"));
        assertEquals(3, ShishouPredation.crystalGrade("tensura:high_quality_magic_crystal"));
        assertEquals(4, ShishouPredation.crystalGrade("anime_multiverse:mana_core"));
        assertEquals(0, ShishouPredation.crystalGrade("minecraft:diamond"));
        assertEquals(150, ShishouPredation.stoneBase("anime_multiverse:mana_core"));
        assertTrue(ShishouPredation.stoneBase("tensura:low_quality_magic_crystal") < ShishouPredation.stoneBase("tensura:medium_quality_magic_crystal"));
    }
    @Test void eachGradeRefillsMore() {
        assertTrue(ShishouPredation.manaShare(1) < ShishouPredation.manaShare(2) && ShishouPredation.manaShare(2) < ShishouPredation.manaShare(3) && ShishouPredation.manaShare(3) < ShishouPredation.manaShare(4));
        assertEquals(1.0, ShishouPredation.manaShare(4));
        assertEquals(0.0, ShishouPredation.manaShare(0));
    }
}
