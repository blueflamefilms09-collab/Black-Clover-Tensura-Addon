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
            assertTrue(m.range() >= 0 && m.range() <= 32, s.id);
        }
        assertEquals(12, have);
        assertNull(SummonerSpecials.of(null));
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

    @Test
    void awakenedMovesAreBoundedAndMatchTheSpecials() {
        int have = 0;
        for (SummonSpecies sp : SummonSpecies.values()) {
            var a = SummonerSpecials.awakenedOf(sp);
            assertEquals(SummonerSpecials.of(sp) != null, a != null, sp.id);   // exactly the creatures that have a special have an awakened move
            if (a == null) continue;
            have++;
            assertTrue(a.mult() >= 0 && a.mult() <= 12.0, sp.id);
            assertTrue(a.range() >= 0 && a.range() <= 40.0, sp.id);
            assertTrue(a.ticks() >= 0 && a.ticks() <= 12000, sp.id);
        }
        assertEquals(12, have);
        assertEquals(9, SummonerSpecials.NINE);
        assertEquals(3, SummonerSpecials.NINE / SummonerSpecials.BITES_PER_RUN);   // nine bites take three runs, about 1.5 s
        assertEquals(2.0f, SummonerSpecials.reflectedAgainstPlayer(50f, 10f), 1e-6);   // a player takes back at most 20 % of their health
        assertEquals(5f, SummonerSpecials.reflectedAgainstPlayer(5f, 100f), 1e-6);
        assertEquals(0f, SummonerSpecials.reflectedAgainstPlayer(-3f, 100f), 0);
    }

    @Test
    void rocanelStoreIsBounded() {
        double[] r = SummonerSpecials.soak(100, 0, 150);
        assertEquals(50.0, r[0], 1e-9);
        assertEquals(50.0, r[1], 1e-9);
        assertEquals(10.0, SummonerSpecials.soak(100, 140, 150)[0], 1e-9);    // only the room that is left
        assertEquals(0.0, SummonerSpecials.soak(100, 150, 150)[0], 0);
        assertEquals(0.0, SummonerSpecials.soak(-5, 0, 150)[0], 0);
        assertEquals(150.0, SummonerSpecials.beam(999, 150), 0);
        assertEquals(0.0, SummonerSpecials.beam(-3, 150), 0);
        assertTrue(SummonerSpecials.WARD_GOLD_RADIUS > SummonerSpecials.WARD_SILVER_RADIUS);
        assertEquals(10, SummonerSpecials.MAX_NESTS);
    }
}
