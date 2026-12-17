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
        var all = List.of(new ConsolidateRules.Candidate("tensura:a", 1, 1.0), new ConsolidateRules.Candidate("tensura:b", 0, 0.01), new ConsolidateRules.Candidate("tensura:c", 2, 1.0),
                new ConsolidateRules.Candidate("anime_multiverse:shinso_system", 2, 1.0), new ConsolidateRules.Candidate("tensura:d", 3, 1.0), new ConsolidateRules.Candidate("tensura:e", 0, 1.0),
                new ConsolidateRules.Candidate("tensura:f", 0, 1.0), new ConsolidateRules.Candidate("tensura:fire_resistance", 0, 1.0));
        var o = ConsolidateRules.offer(all);
        assertEquals(List.of("tensura:a", "tensura:c", "tensura:e"), o.stream().map(ConsolidateRules.Candidate::id).toList(), "only FULL mastery, never ultimates or protected ones");
        assertEquals(31, ConsolidateRules.total(o));
        assertTrue(ConsolidateRules.offer(List.of()).isEmpty());
    }
}
