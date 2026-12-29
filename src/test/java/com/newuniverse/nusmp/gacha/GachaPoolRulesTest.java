package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GachaPoolRulesTest {
    @Test void bannedItemsAreExcluded() {
        for (String p : new String[]{"devil_contract", "spirit_orb", "charter_grimoire_ban", "grimoire_tower", "skill_book_x", "djinn_seal_baal", "command_block"})
            assertTrue(GachaPoolRules.excluded("anime_multiverse", p), p);
        assertTrue(GachaPoolRules.excluded("create", "cogwheel"));
        assertTrue(GachaPoolRules.excluded("anime_multiverse", "magic_key"));
        assertTrue(GachaPoolRules.excluded("anime_multiverse", "shadow_key"));
        assertFalse(GachaPoolRules.excluded("minecraft", "diamond"));
        assertFalse(GachaPoolRules.excluded("tensura", "low_quality_magic_ore"));
        assertFalse(GachaPoolRules.excluded("anime_multiverse", "millennium_ring"));
    }
    @Test void bucketsAreOrdered() {
        assertEquals(0, GachaPoolRules.bucketOfGrade(0)); assertEquals(0, GachaPoolRules.bucketOfGrade(1)); assertEquals(1, GachaPoolRules.bucketOfGrade(2));
        assertEquals(2, GachaPoolRules.bucketOfGrade(3)); assertEquals(3, GachaPoolRules.bucketOfGrade(7));
        assertEquals(0, GachaPoolRules.bucketOfRarity(GachaRules.Rarity.N.ordinal())); assertEquals(3, GachaPoolRules.bucketOfRarity(GachaRules.Rarity.SUR.ordinal()));
    }
    @Test void heroAndWillOnlyInTheTopBucketAndRare() {
        int hero = 0, will = 0, relic = 0, n = 100000;
        for (int i = 0; i < n; i++) {
            var k = GachaPoolRules.kind(3, i % 10000 * 1 + (i / 10000) * 7, true, true, true, true);
            if (k == GachaPoolRules.Kind.HERO) hero++; else if (k == GachaPoolRules.Kind.WILL) will++; else if (k == GachaPoolRules.Kind.RELIC) relic++;
            assertNotEquals(GachaPoolRules.Kind.HERO, GachaPoolRules.kind(0, i, true, true, true, true));
            assertNotEquals(GachaPoolRules.Kind.WILL, GachaPoolRules.kind(2, i, true, true, true, true));
        }
        assertTrue(hero > 0 && hero < n / 20, "hero " + hero); assertTrue(will > 0 && will < n / 500, "will " + will); assertTrue(relic > n / 2, "relics are most picks " + relic);
    }
    @Test void emptyListsFallThrough() {
        assertEquals(GachaPoolRules.Kind.OTHER, GachaPoolRules.kind(3, 5, false, false, false, false));
    }
}
