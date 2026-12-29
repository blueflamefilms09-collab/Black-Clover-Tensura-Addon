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

    @org.junit.jupiter.api.Test
    void stagePity() {
        int[] c = new int[4];
        int got = -1;
        for (int i = 1; i <= 9; i++) got = GachaStageRules.applyPity(GachaStageRules.Stage.ULTIMATE, 3, c);
        org.junit.jupiter.api.Assertions.assertEquals(5, got, "the 9th sub-SSSR roll is lifted to SSSR");
        org.junit.jupiter.api.Assertions.assertEquals(0, c[0]);
        int[] u = new int[1];
        int last = -1;
        for (int i = 1; i <= 30; i++) last = GachaStageRules.applyPity(GachaStageRules.Stage.UNIQUE, 2, u);
        org.junit.jupiter.api.Assertions.assertEquals(4, last);
        org.junit.jupiter.api.Assertions.assertEquals(2, GachaStageRules.applyPity(GachaStageRules.Stage.UNIQUE, 2, u));
    }
}
