package com.newuniverse.nusmp.flight;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlightRulesTest {
    @Test
    void onlyFormsWithWingsFly() {
        for (int s : new int[]{0, 1, 4}) assertTrue(FlightRules.wings(s, false) > FlightRules.NORMAL);
        for (int s : new int[]{2, 3, -1, 9}) assertEquals(0f, FlightRules.wings(s, false));
        assertTrue(FlightRules.ours(FlightRules.wings(0, false)) && FlightRules.ours(FlightRules.wings(0, true)));
        assertFalse(FlightRules.ours(FlightRules.NORMAL));
        assertFalse(FlightRules.ours(0.025f));
    }

    @Test
    void theBroomSpeedsUpGlidesOutAndSinksAlone() {
        Vec3 v = Vec3.ZERO, look = new Vec3(0, 0, 1);
        for (int i = 0; i < 60; i++) v = FlightRules.steer(v, look, 1f, 0.7, true);
        assertTrue(v.z > 0.65 && v.z <= 0.7);
        for (int i = 0; i < 60; i++) v = FlightRules.steer(v, look, 0f, 0.7, true);
        assertEquals(Vec3.ZERO, v);
        for (int i = 0; i < 60; i++) v = FlightRules.steer(v, look, -1f, 0.7, true);
        assertTrue(v.z < 0 && v.z >= -0.7 * FlightRules.BACK - 1e-9);
        for (int i = 0; i < 60; i++) v = FlightRules.steer(v, look, 1f, 0.7, false);
        assertTrue(v.y < 0 && Math.abs(v.z) < 0.01);
    }
}
