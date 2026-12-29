package com.newuniverse.nusmp.wings;

import com.newuniverse.nusmp.wings.WingRules.Air;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WingRulesTest {
    @Test
    void everyLevelIsBetterAndNoneReachesCreativeFlight() {
        for (int l = 0; l < WingRules.MAX_LEVEL; l++) {
            assertTrue(WingRules.speed(l) < WingRules.speed(l + 1));
            assertTrue(WingRules.seconds(l + 1) == 0 || WingRules.seconds(l) < WingRules.seconds(l + 1));
            assertNotNull(WingRules.item(l));
            assertTrue(WingRules.count(l) > 0 && WingRules.xp(l) > 0);
        }
        assertTrue(WingRules.speed(WingRules.MAX_LEVEL) < 0.05f);
        assertNull(WingRules.item(WingRules.MAX_LEVEL));
        assertEquals(WingRules.speed(0), WingRules.speed(-4));
        assertEquals(WingRules.speed(WingRules.MAX_LEVEL), WingRules.speed(99));
    }

    @Test
    void theWingsTireRestAndNeverLiftHalfRested() {
        Air a = Air.FRESH;
        for (int i = 0; i < 39; i++) a = a.step(true, false, 5, 0);
        assertFalse(a.out());
        assertEquals(1, a.left(0));
        a = a.step(true, false, 5, 0);
        assertTrue(a.out() && a.left(0) == 0);
        assertTrue(a.step(false, false, 5, 0).out(), "falling is no rest");
        int rest = 0;
        while (a.out()) { a = a.step(false, true, 5, 0); rest += 5; }
        assertEquals(50, rest, "ten seconds in the air are two and a half on the ground");
        assertEquals(Air.FRESH, a);
    }

    @Test
    void theTopLevelNeverTires() {
        Air a = Air.FRESH;
        for (int i = 0; i < 10_000; i++) a = a.step(true, false, 5, WingRules.MAX_LEVEL);
        assertFalse(a.out());
    }
}
