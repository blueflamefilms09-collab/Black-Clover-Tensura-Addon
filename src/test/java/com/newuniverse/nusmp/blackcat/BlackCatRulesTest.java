package com.newuniverse.nusmp.blackcat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackCatRulesTest {
    @Test
    void idsAreBeastfolkAndKnowTheirStep() {
        for (int i = 0; i < 3; i++) {
            assertTrue(BlackCatRules.IDS[i].contains("beast"));
            assertEquals(i + 1, BlackCatRules.step("anime_multiverse:" + BlackCatRules.IDS[i]));
        }
        assertEquals(0, BlackCatRules.step("tensura:beastfolk"));
        assertEquals(0, BlackCatRules.step(null));
    }

    @Test
    void fastEvolveIsATenthAndOffStaysOff() {
        assertEquals(10, BlackCatRules.need(10, false));
        assertEquals(1, BlackCatRules.need(10, true));
        assertEquals(1, BlackCatRules.need(1, true));
        assertEquals(0, BlackCatRules.need(0, true));
    }

    @Test
    void theWickedKillMustBeSoloAndBig() {
        assertTrue(BlackCatRules.soloWickedKill(true, 300, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 20, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 300, 100, true));
        assertFalse(BlackCatRules.soloWickedKill(false, 300, 100, false));
    }

    @org.junit.jupiter.api.Test
    void traitRules() {
        var down = new net.minecraft.world.phys.Vec3(0.9, -0.43, 0).normalize();
        java.util.function.Predicate<net.minecraft.world.phys.Vec3> floor = o -> o.y >= 0;
        org.junit.jupiter.api.Assertions.assertEquals(8, BlackCatRules.dash(down, 8, true, floor).x, 1e-6);
        java.util.function.Predicate<net.minecraft.world.phys.Vec3> ledge = o -> o.x < 3 ? o.y >= 0 : o.y >= 1;
        org.junit.jupiter.api.Assertions.assertEquals(1, BlackCatRules.dash(down, 8, true, ledge).y, 1e-6);
        org.junit.jupiter.api.Assertions.assertNull(BlackCatRules.dash(down, 8, true, o -> false));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.waiting(5, 6));
        org.junit.jupiter.api.Assertions.assertFalse(BlackCatRules.waiting(6, 6));
        org.junit.jupiter.api.Assertions.assertEquals(2, BlackCatRules.lightning(1, 0, 2, 4));
        org.junit.jupiter.api.Assertions.assertEquals(4, BlackCatRules.lightning(3, 0, 2, 4));
        org.junit.jupiter.api.Assertions.assertEquals(0, BlackCatRules.lightning(3, 1, 2, 4));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.ready(5, 0, 100));
        org.junit.jupiter.api.Assertions.assertFalse(BlackCatRules.ready(150, 100, 100));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.ready(200, 100, 100));
    }
}
