package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.skill.rules.SummonerBlessingRules.Stat;
import com.newuniverse.nusmp.skill.rules.SummonerRules.Family;
import org.junit.jupiter.api.Test;

class SummonerBlessingRulesTest {
    @Test
    void everyTypeGivesStatsAndTheAngelGivesAll() {
        for (Family f : Family.values()) assertTrue(SummonerBlessingRules.stats(f).length >= 1, f.name());
        assertEquals(Stat.values().length, SummonerBlessingRules.stats(Family.ANGEL).length);
        assertArrayEquals(new Stat[]{Stat.HEALTH, Stat.ATTACK}, SummonerBlessingRules.stats(Family.BEAST));
    }

    @Test
    void bonusesApproachTheTopValueAndNeverPassIt() {
        for (Stat s : Stat.values()) {
            assertEquals(0.0, SummonerBlessingRules.bonus(s, 0), 0);
            double prev = 0;
            for (double pts = 1; pts <= 5000; pts *= 2) {
                double b = SummonerBlessingRules.bonus(s, pts);
                assertTrue(b > prev && b <= s.cap + 1e-12, s.name());
                prev = b;
            }
        }
        // the pack: 30 Rank A cards (8 points each = 240) are about 80 % of the top value
        assertEquals(0.80, SummonerBlessingRules.bonus(Stat.HEALTH, 240) / Stat.HEALTH.cap, 0.01);
    }

    @Test
    void pointsAddUpPerStatAndGrowthDoubles() {
        int[] none = new int[Family.values().length];
        java.util.Arrays.fill(none, -1);
        for (double v : SummonerBlessingRules.points(none, false)) assertEquals(0.0, v, 0);
        int[] ranks = none.clone();
        ranks[Family.BEAST.ordinal()] = 7;    // one Rank A beast card = 8 points to health and attack
        ranks[Family.STONE.ordinal()] = 0;    // one Rank H stone card = 1 point to health and armour
        double[] p = SummonerBlessingRules.points(ranks, false);
        assertEquals(9.0, p[Stat.HEALTH.ordinal()], 0);
        assertEquals(8.0, p[Stat.ATTACK.ordinal()], 0);
        assertEquals(1.0, p[Stat.ARMOUR.ordinal()], 0);
        assertEquals(18.0, SummonerBlessingRules.points(ranks, true)[Stat.HEALTH.ordinal()], 0);
        assertEquals(0.0, SummonerBlessingRules.points(new int[0], false)[0], 0);   // a short array is safe
    }

    @Test
    void cardsOfTheBookAddUpByType() {
        double[] p = new double[Stat.values().length];
        SummonerBlessingRules.addCards(p, 1, 7, 2, false);   // two Rank A beast cards: 8 points each to health and attack
        assertEquals(16.0, p[Stat.HEALTH.ordinal()], 0);
        assertEquals(16.0, p[Stat.ATTACK.ordinal()], 0);
        assertEquals(0.0, p[Stat.SPEED.ordinal()], 0);
        SummonerBlessingRules.addCards(p, 9, 8, 1, true);    // a God card gives everything, doubled by Growth: 18 points
        assertEquals(34.0, p[Stat.HEALTH.ordinal()], 0);
        assertEquals(18.0, p[Stat.SPEED.ordinal()], 0);
        SummonerBlessingRules.addCards(p, 99, 8, 5, false);  // a bad type adds nothing
        SummonerBlessingRules.addCards(null, 1, 1, 1, false);
        SummonerBlessingRules.addCards(p, 1, 1, -3, false);
        assertEquals(34.0, p[Stat.HEALTH.ordinal()], 0);
    }
}
