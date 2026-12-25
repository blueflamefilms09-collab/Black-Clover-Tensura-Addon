package com.newuniverse.nusmp.spiritcontrol;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SpiritBoostRulesTest {
    @Test void damageIsBoundedAndGrowsWithTrust() {
        assertEquals(1.0, SpiritBoostRules.damage(0), 1e-9);
        assertEquals(1.6, SpiritBoostRules.damage(100), 1e-9);
        assertEquals(1.6, SpiritBoostRules.damage(9999), 1e-9);
        assertEquals(1.0, SpiritBoostRules.damage(-5), 1e-9);
    }
    @Test void cooldownNeverBelowSeventyPercentOrOneTick() {
        assertEquals(30, SpiritBoostRules.cooldown(30, 0));
        assertEquals(21, SpiritBoostRules.cooldown(30, 100));
        assertEquals(1, SpiritBoostRules.cooldown(1, 100));
    }
    @Test void beamBoostIsCapped() {
        assertEquals(4.5f, SpiritBoostRules.beamRaw(3.0f, false), 1e-6);
        assertEquals(7.2f, SpiritBoostRules.beamRaw(4.5f, true), 1e-6);
        assertEquals(8.0f, SpiritBoostRules.beamRaw(50f, true), 1e-6);
    }
    @Test void diveShareBeatsOld() { assertTrue(SpiritBoostRules.diveSpellBoost(0.5f) > 1f + 0.5f * SpiritBoostRules.OLD_SPELL_SHARE); }
}
