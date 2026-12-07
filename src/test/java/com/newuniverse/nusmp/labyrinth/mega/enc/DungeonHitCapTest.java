package com.newuniverse.nusmp.labyrinth.mega.enc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DungeonHitCapTest {
    @Test
    void theCeilingIsAShareOfMaxHealthAndNeverBelowOne() {
        assertEquals(60f, DungeonHitCap.ceiling(200f, 0.30), 1e-4);
        assertEquals(100f, DungeonHitCap.ceiling(200f, 0.50), 1e-4);
        assertEquals(1f, DungeonHitCap.ceiling(2f, 0.05), 1e-4);
        assertEquals(1f, DungeonHitCap.ceiling(-5f, 0.30), 1e-4);
    }
}
