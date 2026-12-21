package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SummonerMovesTest {
    @Test
    void everyNewFollowerHasBoundedMovesAndTheFirstTwelveKeepTheirOwn() {
        int n = 0;
        for (SummonSpecies s : SummonSpecies.values()) {
            var pr = SummonerMoves.of(s);
            if (s.ordinal() < 12) { assertNull(pr, s.id); assertNotNull(SummonerSpecials.of(s), s.id); continue; }
            if (pr == null) {            // the 48 creatures of the turnaround sheets: a model and stats, their moves come later
                assertTrue(java.nio.file.Files.isRegularFile(java.nio.file.Path.of("docs/owner/card_art/" + s.id + ".png")), s.id + " has no moves and no sheet");
                assertTrue(GrimoireCatalogHolder.has(s.id), s.id);
                continue;
            }
            assertNotNull(pr, s.id);
            n++;
            assertTrue(pr.cooldown() >= 100, s.id);
            assertTrue(pr.awakened().length > 0, s.id);
            for (var st : pr.special()) assertTrue(SummonerMoves.bounded(st), s.id + " special");
            for (var st : pr.awakened()) assertTrue(SummonerMoves.bounded(st), s.id + " awakened");
            assertTrue(GrimoireCatalogHolder.has(s.id), s.id);
        }
        assertEquals(43, n);
    }

    @Test
    void bossesAreOnlyPinnedBriefly() {
        assertEquals(20, SummonerMoves.bossTicks(1000));
        assertEquals(7, SummonerMoves.bossTicks(60));
        assertEquals(1, SummonerMoves.bossTicks(1));
    }

    @Test
    void ridersAreTheGriffinsAndTheSunBird() {
        assertTrue(SummonSpecies.GRIFF.rideable());
        assertTrue(SummonSpecies.SOLWING.rideable());
        assertFalse(SummonSpecies.HAYATE.rideable());
    }

    /** The catalogue lives in another package; a tiny bridge keeps the test readable. */
    private static final class GrimoireCatalogHolder {
        static boolean has(String id) { return com.newuniverse.nusmp.skill.summon.grimoire.GrimoireCatalog.index(id) >= 0; }
    }
}
