package com.newuniverse.nusmp.client.blackcat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CatSwayTest {
    /** Spinning, jumping, falling, stopping: the tail stays inside its limits, never snaps between two ticks, and comes to rest. */
    @Test
    void movesSmoothlyAndSettles() {
        CatSway s = new CatSway(0);
        float yaw = 0;
        boolean bent = false;
        for (int t = 0; t < 400; t++) {
            if (t < 60) yaw += 25; else if (t == 100) yaw += 180;
            float rise = t > 130 && t < 140 ? 0.4F : t >= 140 && t < 200 ? -2 : 0;
            s.tick(net.minecraft.util.Mth.wrapDegrees(yaw), rise, t < 60 ? 1 : 0, false, t > 220 && t < 260);
            for (int i = 0; i < 3; i++) {
                assertTrue(Math.abs(s.side(i, 1)) <= CatSway.SIDE && s.lift(i, 1) >= CatSway.DOWN && s.lift(i, 1) <= CatSway.UP);
                assertTrue(Math.abs(s.side(i, 1) - s.side(i, 0)) <= CatSway.STEP + 0.001F && Math.abs(s.lift(i, 1) - s.lift(i, 0)) <= CatSway.STEP + 0.001F, "snap at tick " + t);
                bent |= Math.abs(s.side(i, 1)) > 0.2F;
            }
        }
        assertTrue(bent, "a turn does not move the tail");
        for (int i = 0; i < 3; i++) assertTrue(Math.abs(s.side(i, 1)) < 0.02F && Math.abs(s.lift(i, 1)) < 0.02F, "not at rest");
    }
}
