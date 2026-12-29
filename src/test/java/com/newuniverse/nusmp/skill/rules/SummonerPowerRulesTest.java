package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SummonerPowerRulesTest {
    @Test
    void hitsGrowWithRankAndCommand() {
        for (int r = 1; r <= 8; r++) assertTrue(SummonerPowerRules.rawHit(Tier.BASE, r, 0, 1, 1) > SummonerPowerRules.rawHit(Tier.BASE, r - 1, 0, 1, 1));
        for (int c = 1; c <= 3; c++) assertTrue(SummonerPowerRules.rawHit(Tier.BASE, 4, c, 1, 1) > SummonerPowerRules.rawHit(Tier.BASE, 4, c - 1, 1, 1));
        assertTrue(Double.isFinite(SummonerPowerRules.rawHit(Tier.BASE, 99, 9, 1, Double.NaN)));
        assertEquals(50, SummonerPowerRules.finalHit(1, 50, 1), 1e-12);
    }

    @Test
    void healthStaysUnderTheLimitAndLosesNothing() {
        for (int r = 0; r <= 8; r++) for (int c = 0; c <= 3; c++) for (double s = 1; s <= 12; s += 3) {
            double w = SummonerPowerRules.wantedHealth(r, c, s, 0), red = SummonerPowerRules.reduction(w);
            assertTrue(SummonerPowerRules.attributeHealth(w) <= 1024);
            assertTrue(red >= 0 && red <= 0.8);
            assertTrue(red == 0.8 || Math.abs(SummonerPowerRules.attributeHealth(w) / (1 - red) - w) < 1e-6);
        }
    }

    @Test
    void ranksSlotsAndBlessings() {
        assertEquals(0, SummonerPowerRules.topRank(Tier.BASE, 0));
        assertEquals(6, SummonerPowerRules.topRank(Tier.MASTERED, 1));
        assertEquals(7, SummonerPowerRules.topRank(Tier.ULTIMATE, 0));
        assertEquals(8, SummonerPowerRules.topRank(Tier.ULTIMATE_MASTERED, 1));
        assertEquals(10, SummonerPowerRules.slots(Tier.BASE, 0));
        assertEquals(90, SummonerPowerRules.slots(Tier.ULTIMATE_MASTERED, 1));
        assertTrue(SummonerPowerRules.blessing(1e9, 1.5) <= 1.5 && SummonerPowerRules.blessing(0, 1.5) == 0);
        assertEquals(0, SummonerPowerRules.grownRank(0, Tier.ULTIMATE, true));
        assertEquals(8, SummonerPowerRules.grownRank(0, Tier.ULTIMATE_MASTERED, true));
    }

    @Test
    void godStepsAndRuleBreakers() {
        assertEquals(-1, SummonerPowerRules.godStep(Tier.MASTERED, 1));
        assertEquals(2, SummonerPowerRules.godStep(Tier.ULTIMATE, 0.5));
        assertEquals(4, SummonerPowerRules.godStep(Tier.ULTIMATE_MASTERED, 0));
        assertEquals(0, SummonerPowerRules.pierce(-1), 0);
        assertEquals(1.0, SummonerPowerRules.pierce(9), 1e-9);   // 6.76.0: God grade ignores all of it at the last step (owner's new pack)
        assertTrue(SummonerPowerRules.verdict(4, 1e6, 5e5, 0.2, false, false));
        assertFalse(SummonerPowerRules.verdict(4, 1e6, 1, 0.01, true, false));
        assertFalse(SummonerPowerRules.verdict(4, 1e6, 1, 0.01, false, true));
        assertFalse(SummonerPowerRules.verdict(1, 1e6, 1, 0.01, false, false));
        assertFalse(SummonerPowerRules.verdict(4, 1e6, 7e5, 0.01, false, false));
        assertEquals(0, SummonerPowerRules.shred(4, 1e6, 9e5, false, false), 0);
        assertTrue(SummonerPowerRules.shred(4, 1e6, 1e5, true, false) < 0.01);
        assertTrue(SummonerPowerRules.spiritGain(1e7, 10, false) <= 2);
        assertEquals(500, SummonerPowerRules.spiritGain(1e6, 1e6, true));
        assertTrue(SummonerPowerRules.spiritGain(0, 0, false) >= 0);
    }

    @Test
    void evolvingNeverMakesHitsWeaker() {
        for (double ep = 1e3; ep <= 1e9; ep *= 3) {
            double last = hit(6, Tier.MASTERED, 1, ep);
            for (double m = 0; m <= 0.99; m += 0.11) { double h = hit(7, Tier.ULTIMATE, m, ep); assertTrue(h > last, "EP " + ep); last = h; }
            assertTrue(hit(8, Tier.ULTIMATE_MASTERED, 1, ep) > last);
        }
    }

    private static double hit(int rank, Tier t, double mastery, double ep) {
        double m = SummonerPowerRules.fightMastery(t, mastery);
        double scale = UltimateClass.epScale(ep, t.ultimate() ? UltimateClass.GOD.epCap : 12.0);
        return SummonerPowerRules.rawHit(Tier.BASE, rank, 0, 1, 1) * (1 + (scale - 1) * m) * (0.85 + 0.3 * m);
    }

    @Test
    void godGradeIsOnParWithAzathothAndTheUniqueIsUnchanged() {
        assertEquals(1.25 * SummonerPowerRules.rawHit(Tier.BASE, 8, 0, 1, 1), SummonerPowerRules.rawHit(Tier.ULTIMATE, 8, 0, 1, 1), 1e-9);
        assertEquals(SummonerPowerRules.rawHit(Tier.BASE, 5, 1, 1, 1), SummonerPowerRules.rawHit(Tier.MASTERED, 5, 1, 1, 1), 1e-12);
        assertEquals(0.35, SummonerPowerRules.swarmShare(Tier.BASE, 6), 1e-12);
        assertEquals(0.12, SummonerPowerRules.swarmShare(Tier.ULTIMATE, 6), 1e-12);
        assertEquals(1.0, SummonerPowerRules.swarmShare(Tier.ULTIMATE, 5), 1e-12);
        assertEquals(0.0, SummonerPowerRules.verdictHealth(1), 0);
        assertEquals(0.25, SummonerPowerRules.verdictHealth(2), 0);
        assertEquals(1.0, SummonerPowerRules.verdictHealth(4), 0);
    }
}
