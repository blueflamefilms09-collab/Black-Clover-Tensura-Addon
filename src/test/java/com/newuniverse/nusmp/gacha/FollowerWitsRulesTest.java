package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.skill.kit.KitRules;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Eff;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FollowerWitsRulesTest {
    @Test
    void eatsWhenHurtAndInPeace() {
        assertTrue(FollowerWitsRules.eats(0.5f, 100, 0, false, 1000));
        assertFalse(FollowerWitsRules.eats(0.9f, 100, 0, false, 1000), "not hungry");
        assertFalse(FollowerWitsRules.eats(0.5f, 10, 0, false, 1000), "just hit");
        assertFalse(FollowerWitsRules.eats(0.5f, 100, 5, false, 1000), "just ate");
        assertFalse(FollowerWitsRules.eats(0.5f, 100, 0, false, 5), "in a fight");
        assertTrue(FollowerWitsRules.eats(0.2f, 10, 0, true, 9), "fallen back");
        assertEquals(0.1f, FollowerWitsRules.found(5), 1e-6);
        assertEquals(0.25f, FollowerWitsRules.found(1000), 1e-6);
    }

    @Test
    void onlyTanksStand() {
        assertTrue(FollowerWitsRules.fallsBack(0, 0.2f, 0));
        assertFalse(FollowerWitsRules.fallsBack(3, 0.2f, 0));
        assertFalse(FollowerWitsRules.fallsBack(0, 0.2f, 10));
        assertFalse(FollowerWitsRules.fallsBack(0, 0.6f, 0));
    }

    @Test
    void boostsLastForAWhileAndLongerTheRarerTheFollower() {
        for (var k : KitCatalog.ALL) for (var r : k.rows()) for (var a : r.actives()) {
            int t = KitRules.buffTicks(a, KitRules.rankMult(k, r));
            if (a.self() == Eff.NONE) { assertEquals(0, t, a.id()); continue; }
            assertTrue(t >= a.selfTicks() && t <= 2600, a.id() + " " + t);
            if (a.arch() == Arch.BUFF) assertTrue(t >= 600, a.id() + " " + t);
            if (a.selfAmp() >= 2) assertTrue(t <= 1300, a.id() + " nearly invulnerable for " + t);
        }
        for (var k : KitCatalog.ALL) {
            int first = FollowerWitsRules.opening(k.allActives(), new int[KitRules.MAX_ACTIVES]);
            if (first >= 0) assertEquals(Arch.BUFF, k.allActives().get(first).arch());
        }
    }
}
