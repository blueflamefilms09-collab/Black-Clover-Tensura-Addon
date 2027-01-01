package com.newuniverse.nusmp.thread;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The owner's numbers of Rouge's unlock: 15% for a Thread mage, 30% for Vanessa. */
class RougeRulesTest {
    @Test
    void theOwnersChances() {
        assertEquals(0.15, RougeRules.chance(false, RougeRules.CHANCE, RougeRules.CHANCE_VANESSA));
        assertEquals(0.30, RougeRules.chance(true, RougeRules.CHANCE, RougeRules.CHANCE_VANESSA));
        Random r = new Random(7);
        int normal = 0, vanessa = 0, n = 100_000;
        for (int i = 0; i < n; i++) {
            if (RougeRules.wins(r.nextDouble(), RougeRules.CHANCE)) normal++;
            if (RougeRules.wins(r.nextDouble(), RougeRules.CHANCE_VANESSA)) vanessa++;
        }
        assertEquals(0.15, normal / (double) n, 0.01);
        assertEquals(0.30, vanessa / (double) n, 0.01);
    }

    @Test
    void neverAndAlways() {
        assertFalse(RougeRules.wins(0.0, 0.0));
        assertTrue(RougeRules.wins(0.999999, 1.0));
    }

    @Test
    void atMostTheCapTakesPartAndNobodyTwice() {
        Set<UUID> f = new HashSet<>();
        RougeRules.join(f, null, 8);
        for (int k = 0; k < 20; k++) { RougeRules.join(f, new UUID(k, k), 8); RougeRules.join(f, new UUID(0, 0), 8); }
        assertEquals(8, f.size());
    }
}
