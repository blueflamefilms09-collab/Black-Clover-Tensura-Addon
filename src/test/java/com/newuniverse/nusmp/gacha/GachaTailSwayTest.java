package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.client.gacha.GachaTailSway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lane ART-2: the tail sway is bounded, wags while idle, swings more when walking, and only winterfang and fenrir have a tail. */
class GachaTailSwayTest {
    @Test
    void boundedForEveryInput() {
        for (float age = 0; age < 2000; age += 0.7f)
            for (float limb = 0; limb < 50; limb += 1.3f)
                for (float amt : new float[]{-2f, 0f, 0.5f, 1f, 9f})
                    assertTrue(Math.abs(GachaTailSway.yaw(age, limb, amt)) <= GachaTailSway.MAX + 1e-6f);
    }

    @Test
    void idleWagsAndStandingIsLimbIndependent() {
        assertEquals(0f, GachaTailSway.yaw(0f, 0f, 0f), 1e-6f);
        assertEquals(GachaTailSway.yaw(10f, 0f, 0f), GachaTailSway.yaw(10f, 77f, 0f), 1e-6f);
        float max = 0; for (float a = 0; a < 100; a += 0.5f) max = Math.max(max, Math.abs(GachaTailSway.yaw(a, 0f, 0f)));
        assertTrue(max > 0.1f && max <= GachaTailSway.IDLE + 1e-6f);
    }

    @Test
    void walkingSwingsWider() {
        float idle = 0, walk = 0;
        for (float a = 0; a < 100; a += 0.5f) { idle = Math.max(idle, Math.abs(GachaTailSway.yaw(a, a, 0f))); walk = Math.max(walk, Math.abs(GachaTailSway.yaw(a, a, 1f))); }
        assertTrue(walk > idle);
    }

    @Test
    void onlyTailedCards() {
        assertTrue(GachaTailSway.hasTail("winterfang") && GachaTailSway.hasTail("fenrir"));
        assertFalse(GachaTailSway.hasTail("ember_archmage") || GachaTailSway.hasTail("hollow_star"));
    }
}
