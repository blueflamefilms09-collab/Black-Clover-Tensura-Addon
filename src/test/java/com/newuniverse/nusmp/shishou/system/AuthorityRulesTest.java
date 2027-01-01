package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuthorityRulesTest {
    @Test void passiveGainIsLazyAndCapped() {
        assertEquals(100L, AuthorityRules.value(0, 0, 20, 0, 0, false));
        assertEquals(250L, AuthorityRules.value(0, 0, 20, 0, 0, true));
        assertEquals(AuthorityRules.MAX, AuthorityRules.value(99_990, 0, 100_000, 0, 0, false));
        assertEquals(500L, AuthorityRules.value(500, 100, 100, 0, 0, false), "no time, no change");
        assertEquals(500L, AuthorityRules.value(500, 100, 50, 0, 0, false), "time going backwards changes nothing");
    }

    @Test void noGainWhileReleased() {
        assertEquals(0L, AuthorityRules.value(0, 0, 600, 0, 600, false), "all of it inside the window");
        assertEquals(200L, AuthorityRules.value(0, 0, 640, 0, 600, false), "only the 40 ticks after the window count: 2 s at 100 a second");
    }

    @Test void gainsAndLock() {
        assertEquals(500L, AuthorityRules.stoneGain(10));
        assertEquals(5000L, AuthorityRules.stoneGain(99_999));
        assertEquals(1234L, AuthorityRules.stoneGain(1234));
        assertTrue(AuthorityRules.locked(false, 0));
        assertTrue(AuthorityRules.locked(true, 9_999));
        assertFalse(AuthorityRules.locked(true, 10_000));
        assertFalse(AuthorityRules.locked(false, 5));
    }

    @Test void stateSpendsGainsAndSaves() {
        SystemState s = new SystemState();
        assertEquals(0L, s.authorityValue(0));
        assertFalse(s.spendAuthority(0, 1), "nothing to spend");
        s.gainAuthority(0, AuthorityRules.BOSS_GAIN);
        assertEquals(20_000L, s.authorityValue(0));
        assertTrue(s.spendAuthority(0, 20_000));
        assertTrue(s.authorityLocked(0), "empty means locked");
        s.gainAuthority(0, 5_000);
        assertFalse(s.spendAuthority(0, 1), "still locked under 10,000");
        s.gainAuthority(0, 6_000);
        assertTrue(s.spendAuthority(0, 1), "unlocked at 10,000");
        Map<String, Long> m = s.toMap();
        SystemState r = SystemState.fromMap(m, null);
        assertEquals(s.authorityValue(0), r.authorityValue(0));
        assertEquals(s.authorityLocked(0), r.authorityLocked(0));
    }

    @Test void oldSavesLoadAndStagesWiden() {
        SystemState old = SystemState.fromMap(Map.of("stage", 2L, "rank", 7L), null);
        assertEquals(2, old.stage());
        assertEquals(0L, old.authorityValue(0));
        SystemState s = new SystemState();
        s.setStage(99);
        assertEquals(SystemState.STAGE_GOD, s.stage());
        s.setStage(-3);
        assertEquals(SystemState.STAGE_NONE, s.stage());
    }
}
