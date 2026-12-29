package com.newuniverse.nusmp.relics.djinn;

import org.junit.jupiter.api.Test;

import static com.newuniverse.nusmp.relics.djinn.DjinnPhaseRules.*;
import static org.junit.jupiter.api.Assertions.*;

class HouseholdHalfEquipTest {
    private static Snapshot lent(int phase, float assim, double magoi) { return new Snapshot(phase, false, true, false, 20, assim, magoi, 0L, 0L, 0L, 0L, false); }

    @Test
    void aMemberMayRiseToHalfButNeverFullAndTheOldRuleStandsWithTheSettingOff() {
        assertEquals(Verdict.OK, request(lent(LESSER, 0f, 1.0), HALF, true));
        assertEquals(Verdict.HOUSEHOLD_LIMIT, request(lent(LESSER, 0f, 1.0), HALF, false));
        assertEquals(Verdict.HOUSEHOLD_LIMIT, request(lent(HALF, 0f, 1.0), FULL, true));
        assertEquals(Verdict.NEED_MAGOI, request(lent(LESSER, 0f, 0.05), HALF, true));
        assertEquals(Verdict.ASSIMILATED, request(lent(LESSER, HOUSEHOLD_CAP, 1.0), HALF, true));
        assertEquals(Verdict.ORDER, request(lent(OFF, 0f, 1.0), HALF, true), "one step at a time");
    }

    @Test
    void halfBitesHarderThanLesserAndRecoveryIsFasterNearTheOwner() {
        assertTrue(assimilationPerSecond(HALF, true) > assimilationPerSecond(LESSER, true));
        assertEquals(0.25f, assimilationPerSecond(LESSER, true));
        assertEquals(assimilationDecayPerSecond(true) * 4, assimilationDecayPerSecond(true, true), 1e-6);
        assertEquals(assimilationDecayPerSecond(true), assimilationDecayPerSecond(true, false));
        assertEquals(assimilationDecayPerSecond(false), assimilationDecayPerSecond(false, true), "owners are not steadied");
        float a = 0f;
        int seconds = 0;
        while (a < HOUSEHOLD_CAP && seconds < 1000) { a += assimilationPerSecond(HALF, true); seconds++; }
        assertTrue(seconds * 20 >= HOUSEHOLD_HALF_TICKS * 3 / 4, "a full Half Equip does not hit the cap on its own: " + seconds + " s");
    }

    @Test
    void linkBoonsGrowWithTheOwnersPhase() {
        assertTrue(HouseholdRules.linkBoons(LESSER).isEmpty());
        assertEquals(1, HouseholdRules.linkBoons(HALF).size());
        assertEquals(3, HouseholdRules.linkBoons(FULL).size());
        assertEquals(4, HouseholdRules.linkBoons(EXTREME).size());
        assertTrue(HouseholdRules.linkBoons(EXTREME).containsAll(HouseholdRules.linkBoons(FULL)));
    }
}
