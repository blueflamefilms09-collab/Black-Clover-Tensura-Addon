package com.newuniverse.nusmp.labyrinth.mega.enc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BalanceExpectTest {
    private static BalanceExpect.Fight at(double ep, int floor) { return BalanceExpect.expect(ep, ep, floor, BalanceExpect.Params.DEFAULTS); }

    @Test
    void reproducesTheRundownTable() {
        assertEquals(60, at(20_000, 1).mobHealth(), 3);
        assertEquals(80, at(20_000, 10).mobHealth(), 4);
        assertEquals(224, at(20_000, 100).mobHealth(), 11);
        assertEquals(3, at(20_000, 1).mobHit(), 1);
        assertEquals(10, at(20_000, 100).mobHit(), 1);
        assertEquals(1660, at(20_000, 10).bossHealth(), 1);
        assertEquals(150, at(20_000, 1000).bossHit(), 1e-9);
    }

    @Test
    void playerPowerMatchesTheResearch() {
        assertEquals(1.0, at(1_000, 1).power(), 1e-9);
        assertEquals(5.85, at(20_000, 1).power(), 0.01);
        assertEquals(13.5, at(100_000, 1).power(), 0.01);
        assertEquals(29.75, at(1_000_000, 1).power(), 0.01);
    }

    @Test
    void holyAndAbyssalAreTheSameAndDeeperIsNeverEasier() {
        assertEquals(at(20_000, 300).mobHealth(), at(20_000, -300).mobHealth(), 1e-9);
        double last = 0;
        for (int f = 1; f <= 1000; f++) {
            double h = at(20_000, f).mobHealth();
            assertTrue(h >= last - 1e-9, "floor " + f + " is weaker than the one before");
            last = h;
        }
    }

    @Test
    void shortestBossFightIsOneOverTheCap() {
        assertEquals(1 / 0.06, at(20_000, 10).bossShortestSeconds(), 1e-9);
    }
}
