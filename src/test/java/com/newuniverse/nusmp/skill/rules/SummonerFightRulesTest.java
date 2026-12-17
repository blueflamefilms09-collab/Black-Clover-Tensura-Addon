package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SummonerFightRulesTest {
    @Test
    void everySpeciesHasARankAndNeverPassesWhatTheTierOpens() {
        for (SummonSpecies s : SummonSpecies.values()) {
            int r = SummonerFightRules.speciesRank(s);
            assertTrue(s.ordinal() < 12 ? (r == 6 || r == 7) : (r >= 0 && r <= 8), s.id);
            assertTrue(SummonerFightRules.fightRank(r, Tier.BASE, 1.0, false) <= SummonerPowerRules.topRank(Tier.BASE, 1.0));
            assertTrue(SummonerFightRules.fightRank(r, Tier.ULTIMATE, 0.0, false) <= 7);
        }
        assertEquals(8, SummonerFightRules.fightRank(0, Tier.ULTIMATE_MASTERED, 1.0, true));   // Growth lifts every card to S
        assertEquals(0, SummonerFightRules.fightRank(7, Tier.BASE, 0.0, false));
    }

    @Test
    void swarmShareAndPlayerBudget() {
        var sw = new SummonerFightRules.Swarm();
        UUID t = UUID.randomUUID();
        for (int i = 0; i < 6; i++) assertEquals(1.0, sw.share(t, 100, Tier.BASE), 1e-12);
        assertEquals(0.35, sw.share(t, 100, Tier.BASE), 1e-12);
        assertEquals(1.0, sw.share(t, 100 + SummonerFightRules.WINDOW_TICKS, Tier.BASE), 1e-12);
        UUID p = UUID.randomUUID();
        assertEquals(40.0, sw.take(p, 10, 100, 40), 1e-12);
        assertEquals(0.0, sw.take(p, 11, 100, 40), 1e-12);
        assertEquals(100.0, sw.take(p, 12, 100, 0), 1e-12);   // no budget = no limit
        assertEquals(30.0, sw.take(p, 10 + SummonerFightRules.WINDOW_TICKS, 30, 40), 1e-12);
    }

    @Test
    void theSwarmTableNeverGrowsPastItsBound() {
        var sw = new SummonerFightRules.Swarm();
        for (int i = 0; i < 5000; i++) sw.share(UUID.randomUUID(), 1000, Tier.BASE);
        assertTrue(sw.size() <= SummonerFightRules.Swarm.MAX_ENTRIES);
    }

    @Test
    void healthPlanKeepsTheLimitAndLosesNothing() {
        for (int r = 0; r <= 8; r++) for (int c = 0; c <= 3; c++) for (double s = 1; s <= 12; s += 5) {
            var plan = SummonerFightRules.healthPlan(r, c, s, 30);
            assertTrue(plan.attribute() <= SummonerPowerRules.HP_ATTRIBUTE_CAP && plan.attribute() >= 30);
            assertTrue(plan.reduction() >= 0 && plan.reduction() <= SummonerPowerRules.MAX_REDUCTION);
        }
        assertEquals(50f, SummonerFightRules.mitigate(100f, 0.5), 1e-4);
        assertEquals(100f, SummonerFightRules.mitigate(100f, Double.NaN), 1e-4);
        assertEquals(20f, SummonerFightRules.mitigate(100f, 5.0), 1e-4);   // never more than 80 % off
    }

    @Test
    void godStepsPierceAndShredOncePerSecond() {
        assertEquals(1.0, SummonerFightRules.pierceScale(1.0, 1.0), 1e-12);        // nothing to ignore
        assertEquals(1.0, SummonerFightRules.pierceScale(0.5, 0.0), 1e-12);
        assertEquals(2.0, SummonerFightRules.pierceScale(0.5, 1.0), 1e-12);        // all of it ignored: back to the full hit
        assertEquals(1.2, SummonerFightRules.pierceScale(0.5, 0.2), 1e-9);         // 0.5 + 0.5 * 0.2 = 0.6, over 0.5
        assertEquals(SummonerFightRules.MAX_PIERCE_SCALE, SummonerFightRules.pierceScale(0.0, 1.0), 0);
        assertTrue(SummonerFightRules.pierceScale(Double.NaN, Double.NaN) >= 1.0);
        assertEquals(1.0, SummonerFightRules.armorFactor(10, 0, 0), 0);
        assertTrue(SummonerFightRules.armorFactor(10, 20, 8) < 1.0 && SummonerFightRules.armorFactor(10, 20, 8) >= 0.2);
        assertEquals(0.8, SummonerFightRules.resistFactor(0), 1e-12);
        assertEquals(0.0, SummonerFightRules.resistFactor(4), 1e-12);
        assertEquals(1.0, SummonerFightRules.resistFactor(-1), 1e-12);
        var sw = new SummonerFightRules.Swarm();
        UUID t = UUID.randomUUID();
        assertTrue(sw.claimShred(t, 50));
        assertFalse(sw.claimShred(t, 55));
        assertTrue(sw.claimShred(t, 50 + SummonerFightRules.WINDOW_TICKS));
    }
}
