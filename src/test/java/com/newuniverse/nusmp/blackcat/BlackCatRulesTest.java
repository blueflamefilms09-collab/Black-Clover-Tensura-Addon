package com.newuniverse.nusmp.blackcat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackCatRulesTest {
    @Test
    void idsAreBeastfolkAndKnowTheirStep() {
        for (int i = 0; i < 3; i++) {
            assertTrue(BlackCatRules.IDS[i].contains("beast"));
            assertEquals(i + 1, BlackCatRules.step("anime_multiverse:" + BlackCatRules.IDS[i]));
        }
        assertEquals(0, BlackCatRules.step("tensura:beastfolk"));
        assertEquals(0, BlackCatRules.step(null));
    }

    @Test
    void fastEvolveIsATenthAndOffStaysOff() {
        assertEquals(10, BlackCatRules.need(10, false));
        assertEquals(1, BlackCatRules.need(10, true));
        assertEquals(1, BlackCatRules.need(1, true));
        assertEquals(0, BlackCatRules.need(0, true));
    }

    @Test
    void theWickedKillMustBeSoloAndBig() {
        assertTrue(BlackCatRules.soloWickedKill(true, 300, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 20, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 300, 100, true));
        assertFalse(BlackCatRules.soloWickedKill(false, 300, 100, false));
    }
}
