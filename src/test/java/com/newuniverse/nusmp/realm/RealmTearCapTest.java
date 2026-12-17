package com.newuniverse.nusmp.realm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RealmTearCapTest {
    @Test void theServerCapStopsTearsEarlyAndNeverPassesTheHardCap() {
        assertTrue(RealmRules.opens(0.0, 0.35, 3, 0, 4));
        assertFalse(RealmRules.opens(0.0, 0.35, 4, 0, 4), "at the cap no tear opens");
        assertFalse(RealmRules.opens(0.0, 0.35, 0, 0, 0), "a cap of 0 means none");
        assertFalse(RealmRules.opens(0.0, 0.35, RealmRules.MAX_TEARS, 0, 99), "the hard cap holds whatever the setting says");
        assertFalse(RealmRules.opens(0.0, 0.35, 0, 1, 4), "a tear nearby blocks it");
        assertFalse(RealmRules.opens(0.9, 0.35, 0, 0, 4), "the roll must be under the chance");
    }
}
