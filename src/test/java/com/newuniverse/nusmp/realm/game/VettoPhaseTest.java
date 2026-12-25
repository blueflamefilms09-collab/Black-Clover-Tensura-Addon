package com.newuniverse.nusmp.realm.game;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VettoPhaseTest {
    @Test void formStartsOnceAtHalfHealth() {
        assertFalse(TempleGameRules.despairForm(false, 600f, 1000f));
        assertTrue(TempleGameRules.despairForm(false, 500f, 1000f));
        assertFalse(TempleGameRules.despairForm(true, 100f, 1000f), "only once");
        assertFalse(TempleGameRules.despairForm(false, 0f, 0f));
    }
}
