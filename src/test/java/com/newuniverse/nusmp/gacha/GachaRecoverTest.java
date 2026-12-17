package com.newuniverse.nusmp.gacha;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GachaRecoverTest {
    @Test void masteryAndTrustShortenTheWait() {
        assertEquals(72000L, GachaRules.recoverTicks(7, 0.0, 0), "no mastery, no trust: one hour");
        assertTrue(GachaRules.recoverTicks(7, 1.0, 0) < GachaRules.recoverTicks(7, 0.5, 0));
        assertTrue(GachaRules.recoverTicks(7, 0.0, 99) < 72000L);
        assertEquals(7200L, GachaRules.recoverTicks(7, 1.0, 99), "both maxed: a tenth");
        assertEquals(1200L, GachaRules.recoverTicks(1, 1.0, 99), "never under a minute");
    }
}
