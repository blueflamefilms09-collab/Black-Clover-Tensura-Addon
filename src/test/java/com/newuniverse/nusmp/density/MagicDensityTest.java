package com.newuniverse.nusmp.density;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MagicDensityTest {
    @Test void places() {
        assertEquals(1, MagicDensity.placeTier("overworld", false, 80));
        assertEquals(2, MagicDensity.placeTier("overworld", false, 10));
        assertEquals(3, MagicDensity.placeTier("overworld", false, -20));
        assertEquals(4, MagicDensity.placeTier("overworld", true, 80));
        assertEquals(6, MagicDensity.placeTier("mega_dungeon", false, 0));
        assertEquals(2, MagicDensity.placeTier("some_mod_dim", false, 0));
    }

    @Test void overrideWinsThenWide() {
        assertEquals(3, MagicDensity.resolve(1, 3, true));
        assertEquals(6, MagicDensity.resolve(1, 0, true));
        assertEquals(2, MagicDensity.resolve(2, 0, false));
        assertEquals(1, MagicDensity.resolve(-4, 99, false));
    }

    @Test void widePaysOnlyWhenItChangesSomething() {
        assertTrue(MagicDensity.widePays(1, 0, true));
        assertFalse(MagicDensity.widePays(6, 0, true));
        assertFalse(MagicDensity.widePays(1, 4, true));
        assertFalse(MagicDensity.widePays(1, 0, false));
    }
}
