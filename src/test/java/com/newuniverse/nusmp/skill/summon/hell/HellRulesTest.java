package com.newuniverse.nusmp.skill.summon.hell;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class HellRulesTest {
    @Test
    void alwaysUpAndNeverCutsEp() {
        double g = 0, w = 0;
        for (int l = 1; l <= 5000; l++) {
            assertTrue(HellRules.growth(l) >= g && HellRules.power(l) > w && HellRules.need(l + 1) > HellRules.need(l), "always up " + l);
            g = HellRules.growth(l);
            w = HellRules.power(l);
        }
        assertEquals(0.2, HellRules.growth(1), 1e-9);
        assertEquals(1.5, HellRules.growth(100), 1e-9);
        assertTrue(HellRules.growth(0) > 0);
        assertEquals(HellRules.power(100), HellRules.power(101), 0.01);
    }

    @Test
    void levelsPointsAndStart() {
        double all = 0;
        for (int l = 1; l < 100; l++) all += HellRules.need(l);
        var s = HellRules.add(new HellRules.State(1, 0), all + 1e-6);
        assertEquals(100, s.level());
        assertEquals(s, HellRules.add(s, Double.NaN));
        assertEquals(s, HellRules.add(s, -5));
        assertEquals(0, HellRules.points(0, 5, true), 0);
        assertEquals(50, HellRules.points(1e9, 1, false), 1e-9);
        assertEquals(0.5, HellRules.points(1, 1e9, false), 1e-9);
        assertEquals(1, HellRules.startLevel(0, false));
        assertEquals(100, HellRules.startLevel(1, true));
    }

    @Test
    void onlyTheOwnerAndTheTeamSeeTheBook() {
        UUID me = new UUID(0, 1), friend = new UUID(0, 2), other = new UUID(0, 3);
        Predicate<UUID> team = friend::equals;
        var T = BookViewers.Who.TEAM;
        assertTrue(BookViewers.may(me, me, BookViewers.Who.OWNER, team));
        assertTrue(BookViewers.may(me, friend, T, team));
        assertFalse(BookViewers.may(me, other, T, team));
        assertFalse(BookViewers.may(me, friend, BookViewers.Who.OWNER, team));
        assertTrue(BookViewers.may(me, other, BookViewers.Who.EVERYONE, team));
    }
}
