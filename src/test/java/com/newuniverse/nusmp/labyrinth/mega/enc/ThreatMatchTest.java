package com.newuniverse.nusmp.labyrinth.mega.enc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThreatMatchTest {
    private static final ThreatMatch.Params D = ThreatMatch.Params.DEFAULTS;

    private static double ratio(double ep, int floor) { return ThreatMatch.ratio(ThreatMatch.power(ep, ep, D), floor, D); }

    private static void cell(double ep, int floor, double health, double damage) {
        assertEquals(health, ThreatMatch.health(ratio(ep, floor), D), 0.02, ep + " EP, floor " + floor + ", health");
        assertEquals(damage, ThreatMatch.damage(ratio(ep, floor), D), 0.02, ep + " EP, floor " + floor + ", damage");
    }

    @Test
    void twentyThousandEpIsNeverMatched() {
        for (int f = 1; f <= 1000; f++) for (double ep : new double[]{0, 1, 1_000, 10_000, 19_999, 20_000}) {
            assertEquals(1.0, ThreatMatch.health(ratio(ep, f), D), 0.0);
            assertEquals(1.0, ThreatMatch.damage(ratio(ep, -f), D), 0.0);
            // a magicule reading above the EP must not break the promise
            assertEquals(1.0, ThreatMatch.health(ThreatMatch.ratio(ThreatMatch.power(ep, 1e9, D), f, D), D), 0.0);
        }
    }

    @Test
    void reproducesTheApprovedTable() {
        cell(100_000, 1, 1.91, 1.20);
        cell(100_000, 10, 1.91, 1.20);
        cell(100_000, 50, 1.26, 1.06);
        cell(100_000, 100, 1.0, 1.0);
        cell(1_000_000, 10, 3.86, 1.61);
        cell(1_000_000, 50, 2.42, 1.30);
        cell(1_000_000, 100, 1.84, 1.18);
        cell(1_000_000, 500, 1.16, 1.03);
        cell(10_000_000, 10, 6.55, 2.00);
        cell(10_000_000, 50, 4.02, 1.65);
        cell(10_000_000, 100, 3.01, 1.43);
        cell(10_000_000, 500, 1.81, 1.17);
    }

    @Test
    void capsHoldAndBadNumbersAreHarmless() {
        assertEquals(D.healthCap(), ThreatMatch.health(1e12, D), 0.0);
        assertEquals(D.damageCap(), ThreatMatch.damage(1e12, D), 0.0);
        assertEquals(1.0, ThreatMatch.health(Double.NaN, D), 0.0);
        assertEquals(1.0, ThreatMatch.power(Double.NaN, Double.POSITIVE_INFINITY, D), 0.0);
        assertEquals(1.0, ThreatMatch.power(-5, -5, D), 0.0);
    }

    @Test
    void partyDropsAndMinds() {
        assertEquals(20.0, ThreatMatch.party(30, 10), 1e-9);
        assertEquals(0, ThreatMatch.extraRolls(1.0, D, 0.0));
        assertEquals(1, ThreatMatch.extraRolls(3.86, D, 0.99));      // 1.43 rolls: one, and 43 % of the time two
        assertEquals(2, ThreatMatch.extraRolls(3.86, D, 0.42));
        assertEquals(1, ThreatMatch.fairFloor(ThreatMatch.power(20_000, 20_000, D), D));
        assertEquals(100, ThreatMatch.fairFloor(ThreatMatch.power(100_000, 100_000, D), D), 1);
        assertEquals(ThreatMatch.DEEPEST, ThreatMatch.fairFloor(1e9, D));
        assertEquals(2, ThreatMatch.mind(0, 6));
        assertEquals(1, ThreatMatch.mind(0, 1));
        assertEquals(4, ThreatMatch.mind(4, 0));
        assertTrue(ThreatMatch.mind(DepthRules.MAX_MIND, 99) == DepthRules.MAX_MIND);
    }
}
