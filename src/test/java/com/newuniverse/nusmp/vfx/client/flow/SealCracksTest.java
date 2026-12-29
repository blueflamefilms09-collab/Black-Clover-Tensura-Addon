package com.newuniverse.nusmp.vfx.client.flow;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** The cracks of a seal on a body: they run out of the heart and back within the time of the seal, and one line runs on over the edges of the body's boxes. */
class SealCracksTest {
    @Test void theyRunOutAndBack() {
        for (int ticks : new int[]{20, 26, 40, 100}) {
            assertEquals(0, SealingSpells.reach(0, ticks)); assertEquals(0, SealingSpells.reach(ticks, ticks), 1e-4);
            float most = 0; for (float t = 0; t < ticks; t += 0.5f) most = Math.max(most, SealingSpells.reach(t, ticks));
            assertEquals(1.35f, most, 0.01, "whole at " + ticks);
        }
    }

    @Test void aSideShowsWhatLiesOverIt() {
        float[] chest = new float[8], arm = new float[8], back = new float[8];
        assertTrue(SealingSpells.piece(-0.25f, 0.25f, -0.375f, 0.375f, 2, chest) && SealingSpells.piece(0.25f, 0.5f, -0.375f, 0.375f, 2, arm));
        assertEquals(chest[5], arm[4], 1e-6, "the line runs on from the chest to the arm");
        assertTrue(SealingSpells.piece(-0.5f, -0.75f, -0.375f, 0.375f, 2, back) && back[0] == 0 && back[1] == 1 && back[5] < back[4], "a side that runs the other way");
        assertFalse(SealingSpells.piece(0.25f, 0.5f, -0.375f, 0.375f, 0.1f, arm), "not that far yet");
        assertTrue(SealingSpells.piece(-0.25f, 0.25f, 0, 2, 0.1f, chest));
        assertEquals(0.3f, chest[0], 1e-5); assertEquals(0.7f, chest[1], 1e-5); assertEquals(0.05f, chest[3], 1e-5);
        assertTrue(SealingSpells.piece(-9, 9, -9, 9, 99, chest) && chest[4] >= 0 && chest[5] <= 0.5f && chest[6] >= 0 && chest[7] <= 0.5f, "never out of its field of the sheet");
    }
}
