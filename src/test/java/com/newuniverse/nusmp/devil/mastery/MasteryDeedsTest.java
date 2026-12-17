package com.newuniverse.nusmp.devil.mastery;

import com.newuniverse.nusmp.devil.DevilFormRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MasteryDeedsTest {
    @Test
    void chainGrowsOnlyForDifferentArtsInQuickSuccession() {
        assertEquals(1, MasteryDeeds.nextChain(0, 40, false));
        assertEquals(MasteryDeeds.MAX_CHAIN, MasteryDeeds.nextChain(MasteryDeeds.MAX_CHAIN, 40, false));
        assertEquals(0, MasteryDeeds.nextChain(3, 40, true), "the same art over and over resets");
        assertEquals(0, MasteryDeeds.nextChain(3, MasteryDeeds.CHAIN_TICKS + 1, false), "too slow resets");
        assertEquals(0, MasteryDeeds.nextChain(3, -5, false), "a clock that went backwards resets");
    }

    @Test
    void worthsAreBoundedAndFirstLightOnlyHelpsTheFirstMinutes() {
        assertEquals(12.0, MasteryDeeds.castWorth(12.0, 0));
        assertEquals(24.0, MasteryDeeds.castWorth(12.0, 4));
        assertEquals(24.0, MasteryDeeds.castWorth(12.0, 99), "the chain is capped");
        assertEquals(1.5, MasteryDeeds.firstLight(0));
        assertEquals(1.0, MasteryDeeds.firstLight(600));
        assertEquals(60.0, MasteryDeeds.bossKill(10.0));
        assertTrue(MasteryDeeds.BOSS_KILL <= MasteryRules.MAX_SINGLE, "a boss kill stays under the single-use cap");
    }

    @Test
    void theFormGlowClimbsSmoothlyThroughTheOldSteps() {
        float prev = -1f;
        for (float lv = 0; lv < 100f; lv += 2f) {
            float g = DevilFormRules.glow(lv, false, 0f);
            assertTrue(g >= prev - 1e-6f, "glow never falls as the level rises: " + lv);
            prev = g;
        }
        assertEquals(0.20f, DevilFormRules.glow(DevilFormRules.HEAD_AT, false, 0f), 1e-5);
        assertEquals(0.35f, DevilFormRules.glow(DevilFormRules.LIMBS_AT, false, 0f), 1e-5);
        assertTrue(DevilFormRules.glow(99f, false, 0f) < 0.85f);
    }
}
