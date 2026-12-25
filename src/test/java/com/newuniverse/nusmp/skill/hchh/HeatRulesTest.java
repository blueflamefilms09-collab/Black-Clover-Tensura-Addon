package com.newuniverse.nusmp.skill.hchh;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeatRulesTest {
    @Test
    void zonesPowerAndRebound() {
        assertEquals(HeatRules.EVEN, HeatRules.zone(-25));
        assertEquals(HeatRules.COOL, HeatRules.zone(26));
        assertEquals(HeatRules.COLD, HeatRules.zone(-70));
        assertEquals(HeatRules.LIMIT, HeatRules.zone(90));
        assertEquals(1.1f, HeatRules.power(0, HeatRules.ICE));
        assertEquals(0.6f, HeatRules.power(-90, HeatRules.ICE));
        assertTrue(HeatRules.rebound(-70, HeatRules.FIRE));
        assertFalse(HeatRules.rebound(-70, HeatRules.ICE));
        assertEquals(1.25f, HeatRules.power(-70, HeatRules.FIRE));
        assertEquals(-30f, HeatRules.push(-70, HeatRules.FIRE, 20), "a rebound moves twice as far back");
        assertEquals(-100f, HeatRules.push(-90, HeatRules.ICE, 35), "clamped");
        assertEquals(51, HeatRules.rest(0, 60));
        assertEquals(20f, HeatRules.drift(23, 20, 9));
        assertEquals(-17f, HeatRules.drift(-20, 0, 3));
    }
}
