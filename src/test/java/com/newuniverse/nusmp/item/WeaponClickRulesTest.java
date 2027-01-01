package com.newuniverse.nusmp.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeaponClickRulesTest {
    @Test
    void oneClickIsAnsweredByOneHand() {
        assertTrue(WeaponClickRules.mainKeeps(true, true, true, true, false), "sneak + right click is the weapon's own");
        assertTrue(WeaponClickRules.mainKeeps(true, true, false, true, true), "two swords, one click");
        assertFalse(WeaponClickRules.mainKeeps(true, true, false, true, false), "a shield or food in the off hand keeps its turn");
        assertFalse(WeaponClickRules.mainKeeps(true, false, true, true, true), "the off hand never stops itself");
        assertFalse(WeaponClickRules.mainKeeps(false, true, true, true, true), "setting off = the old way");
    }

    @Test
    void theWeaponGivesWayOnlyToAnItemThatAnswers() {
        assertFalse(WeaponClickRules.yieldsTo(true, false));
        assertTrue(WeaponClickRules.yieldsTo(true, true));
        assertTrue(WeaponClickRules.yieldsTo(false, false), "setting off = the old way");
    }

    @Test
    void timesAndSameClick() {
        assertEquals(0, WeaponClickRules.secondsLeft(100, 0));
        assertEquals(0, WeaponClickRules.secondsLeft(100, 100));
        assertEquals(1, WeaponClickRules.secondsLeft(100, 101));
        assertEquals(10, WeaponClickRules.secondsLeft(100, 300));
        assertTrue(WeaponClickRules.sameClick(50, 50));
        assertTrue(WeaponClickRules.sameClick(51, 50));
        assertFalse(WeaponClickRules.sameClick(54, 50), "a held key comes back after four ticks");
        assertFalse(WeaponClickRules.sameClick(0, 0), "never answered");
    }
}
