package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FloorLootTest {
    @Test void rollRespectsBounds() {
        assertFalse(FloorLoot.roll(0.0, () -> 0.0));
        assertFalse(FloorLoot.roll(-1.0, () -> 0.0));
        assertTrue(FloorLoot.roll(1.0, () -> 0.999));
        assertTrue(FloorLoot.roll(0.05, () -> 0.04));
        assertFalse(FloorLoot.roll(0.05, () -> 0.05));
    }

    @Test void chanceAndCapAreSane() {
        assertTrue(FloorLoot.WEAPON_CHANCE > 0 && FloorLoot.WEAPON_CHANCE < 0.5);
        assertTrue(FloorLoot.MAX_FIGHTERS <= 16);
    }
}
