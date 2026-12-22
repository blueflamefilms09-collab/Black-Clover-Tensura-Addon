package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SystemCastRulesTest {
    @Test void castsNeedTheirNodeAndTheRelease() {
        assertFalse(SystemCastRules.unlocked(false, SystemState.STAGE_LADY, true));
        assertFalse(SystemCastRules.unlocked(true, SystemState.STAGE_SHINSO, false));
        assertTrue(SystemCastRules.unlocked(true, SystemState.STAGE_SHINSO, true), "the Unique can use it while released");
        assertTrue(SystemCastRules.unlocked(true, SystemState.STAGE_LADY, false), "the Lady always");
        assertTrue(SystemCastRules.unlocked(false, true, SystemState.STAGE_SHINSO, false), "lock setting off: the node is enough");
        assertFalse(SystemCastRules.unlocked(false, false, SystemState.STAGE_LADY, true), "never without the node");
    }
    @Test void corePierceThresholds() {
        assertEquals(1.0, SystemCastRules.pierceShare(0.5, false, false));
        assertEquals(0.40, SystemCastRules.pierceShare(0.7, false, false));
        assertEquals(0.15, SystemCastRules.pierceShare(0.9, false, false));
        assertEquals(0.05, SystemCastRules.pierceShare(1.2, false, false));
        assertEquals(0.0, SystemCastRules.pierceShare(1.5, false, false));
    }
    @Test void bossesAndPlayersAreNeverErased() {
        assertEquals(0.10, SystemCastRules.pierceShare(0.1, true, false));
        assertEquals(0.40, SystemCastRules.pierceShare(0.1, false, true));
        assertEquals(0.05, SystemCastRules.pierceShare(1.0, true, false));
        assertEquals(40f, SystemCastRules.playerCapped(500f, 100f), 1e-4);
        assertEquals(10f, SystemCastRules.playerCapped(10f, 100f), 1e-4);
        assertEquals(1.0, SystemCastRules.epRatio(5, 0));
        assertEquals(0.5, SystemCastRules.epRatio(5, 10));
    }
    @Test void everyCastIsBoundedAndNamed() {
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) {
            assertTrue(c.cost > 0 && c.cost <= AuthorityRules.MAX && c.cooldownTicks >= 40 && c.cap <= 64, c.id);
            assertFalse(c.id.isBlank() || c.english.isBlank());
            assertSame(c, SystemCastRules.Cast.byIndex(c.ordinal()));
        }
        assertNull(SystemCastRules.Cast.byIndex(-1));
        assertNull(SystemCastRules.Cast.byIndex(99));
        assertTrue(SystemCastRules.lockedLine(SystemCastRules.Cast.CORE_PIERCE, false).contains("Heavensight"));
    }

    @org.junit.jupiter.api.Test
    void autoSwitchesToggleAndStayInRange() {
        long m = 0L;
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.autoOff(m, 0));
        m = SystemCastRules.toggleAuto(m, 2);
        org.junit.jupiter.api.Assertions.assertTrue(SystemCastRules.autoOff(m, 2));
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.autoOff(m, 1));
        org.junit.jupiter.api.Assertions.assertEquals(0L, SystemCastRules.toggleAuto(m, 2));
        org.junit.jupiter.api.Assertions.assertEquals(m, SystemCastRules.toggleAuto(m, 99));        // out of range: nothing changes
        org.junit.jupiter.api.Assertions.assertEquals(m, SystemCastRules.toggleAuto(m, -1));
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.autoOff(m, 99));
    }

    @org.junit.jupiter.api.Test
    void behaviourSwitchesAreIndependentOfCastBits() {
        long m = SystemCastRules.toggleAuto(0L, 3);
        m = SystemCastRules.toggleSwitch(m, SystemCastRules.SW_TOP_PRIORITY);
        org.junit.jupiter.api.Assertions.assertTrue(SystemCastRules.switchOff(m, SystemCastRules.SW_TOP_PRIORITY));
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.switchOff(m, SystemCastRules.SW_FORECAST));
        org.junit.jupiter.api.Assertions.assertTrue(SystemCastRules.autoOff(m, 3));
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.autoOff(m, 4));
        org.junit.jupiter.api.Assertions.assertEquals(m, SystemCastRules.toggleSwitch(m, 7));
        org.junit.jupiter.api.Assertions.assertTrue(m > 0L);
        org.junit.jupiter.api.Assertions.assertFalse(SystemCastRules.autoOff(m, SystemCastRules.Cast.values().length + 5));
    }

    @Test void masteryShortensTheRestToAFifth() {
        assertEquals(1.0, SystemCastRules.masteryRest(0), 1e-9);
        assertEquals(0.6, SystemCastRules.masteryRest(50), 1e-9);
        assertEquals(0.2, SystemCastRules.masteryRest(500), 1e-9);
    }
}
