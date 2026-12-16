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
}
