package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SummonerSpecialsTest {
    @Test
    void everyMoveIsBounded() {
        int have = 0;
        for (SummonSpecies s : SummonSpecies.values()) {
            var m = SummonerSpecials.of(s);
            if (m == null) continue;
            have++;
            assertTrue(m.cooldown() >= 100, s.id);
            assertTrue(m.mult() >= 0 && m.mult() <= 5, s.id);
            assertTrue(m.range() > 0 && m.range() <= 32, s.id);
        }
        assertEquals(8, have);
        assertNull(SummonerSpecials.of(null));
        assertNull(SummonerSpecials.of(SummonSpecies.ROCANEL));
    }

    @Test
    void readyAndReflect() {
        assertTrue(SummonerSpecials.ready(100, 100));
        assertFalse(SummonerSpecials.ready(100, 101));
        assertTrue(SummonerSpecials.ready(5, 1_000_000L));
        assertEquals(10f, SummonerSpecials.reflected(20f, 0.5), 1e-6);
        assertEquals(20f, SummonerSpecials.reflected(20f, 9.0), 1e-6);
        assertEquals(0f, SummonerSpecials.reflected(-1f, 0.5), 0);
        assertEquals(0f, SummonerSpecials.reflected(20f, Double.NaN), 0);
    }
}
