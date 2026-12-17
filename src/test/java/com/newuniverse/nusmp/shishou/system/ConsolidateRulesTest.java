package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsolidateRulesTest {
    @Test void pointsByTier() {
        assertEquals(1, ConsolidateRules.points(0));
        assertEquals(5, ConsolidateRules.points(1));
        assertEquals(25, ConsolidateRules.points(2));
        assertEquals(0, ConsolidateRules.points(3), "an Ultimate is never scrapped");
    }
    @Test void offersTheLeastUsedAndNeverTheProtected() {
        var all = List.of(new ConsolidateRules.Candidate("tensura:a", 1, 0.20), new ConsolidateRules.Candidate("tensura:b", 0, 0.01), new ConsolidateRules.Candidate("tensura:c", 2, 0.90),
                new ConsolidateRules.Candidate("anime_multiverse:shinso_system", 2, 0.0), new ConsolidateRules.Candidate("tensura:d", 3, 0.0), new ConsolidateRules.Candidate("tensura:e", 0, 0.10),
                new ConsolidateRules.Candidate("tensura:f", 0, 0.05), new ConsolidateRules.Candidate("tensura:fire_resistance", 0, 0.0));
        var o = ConsolidateRules.offer(all);
        assertEquals(List.of("tensura:b", "tensura:f", "tensura:e"), o.stream().map(ConsolidateRules.Candidate::id).toList());
        assertEquals(3, ConsolidateRules.total(o));
        assertTrue(ConsolidateRules.offer(List.of()).isEmpty());
    }

    @org.junit.jupiter.api.Test
    void mergePicksTheBestUnfinishedSkillAndCapsTheShare() {
        var all = java.util.List.of(
                new ConsolidateRules.Target("tensura:a", 1, 0.5, false), new ConsolidateRules.Target("tensura:b", 2, 0.9, false),
                new ConsolidateRules.Target("tensura:c", 2, 0.2, false), new ConsolidateRules.Target("tensura:d", 2, 0.0, true),
                new ConsolidateRules.Target("anime_multiverse:shinso_system", 2, 0.0, false), new ConsolidateRules.Target("tensura:e", 2, 0.0, false));
        var t = ConsolidateRules.pickTarget(all, java.util.List.of("tensura:e"));
        org.junit.jupiter.api.Assertions.assertEquals("tensura:c", t.id());                     // unique, least mastered; the mastered, protected and merged-away ones are out
        org.junit.jupiter.api.Assertions.assertNull(ConsolidateRules.pickTarget(java.util.List.of(new ConsolidateRules.Target("tensura:d", 2, 1.0, true)), java.util.List.of()));
        var chosen = java.util.List.of(new ConsolidateRules.Candidate("x:u1", 2, 0.0), new ConsolidateRules.Candidate("x:u2", 2, 0.0), new ConsolidateRules.Candidate("x:u3", 2, 0.0));
        org.junit.jupiter.api.Assertions.assertEquals(1.0, ConsolidateRules.mergeTotal(chosen), 1e-9);
        org.junit.jupiter.api.Assertions.assertEquals(0.05, ConsolidateRules.mergeTotal(java.util.List.of(new ConsolidateRules.Candidate("x:c", 0, 0.0))), 1e-9);
    }
}
