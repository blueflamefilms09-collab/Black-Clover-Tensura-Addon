package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GachaRulesTest {
    @Test void ratesSumToTenThousand() { int s = 0; for (int r : GachaRules.RATE) s += r; assertEquals(10000, s); }

    @Test void surfaceNeverGivesMoreThanRare() {
        for (int r = 0; r < 10000; r += 7) assertTrue(GachaRules.roll(r, 1, 0, 0).ordinal() <= GachaRules.Rarity.R.ordinal() || GachaRules.roll(r, 1, 0, 0) == GachaRules.Rarity.E);
        for (int r = 0; r < 10000; r += 7) assertTrue(GachaRules.roll(r, 1, 0, 0).ordinal() <= GachaRules.Rarity.R.ordinal());
    }

    @Test void abyssTopOfTheRollIsExAndTheLowEndIsError() {
        assertEquals(GachaRules.Rarity.EX, GachaRules.roll(9999, 6, 0, 0));
        assertEquals(GachaRules.Rarity.E, GachaRules.roll(0, 6, 0, 0));
        assertEquals(GachaRules.Rarity.SUR, GachaRules.roll(9990, 6, 0, 0));
    }

    @Test void hardPityGivesUrAtDensityFiveAndSurAtSix() {
        assertEquals(GachaRules.Rarity.UR, GachaRules.roll(0, 5, 59, 0));
        assertEquals(GachaRules.Rarity.E, GachaRules.roll(0, 4, 59, 0));
        assertEquals(GachaRules.Rarity.SUR, GachaRules.roll(0, 6, 0, 199));
    }

    @Test void tenRollGuaranteesSrWhereAllowed() {
        assertEquals(GachaRules.Rarity.SR, GachaRules.tenGuarantee(GachaRules.Rarity.E, 3));
        assertEquals(GachaRules.Rarity.E, GachaRules.tenGuarantee(GachaRules.Rarity.E, 1));
    }

    @Test void followersStartAtSingleS() {
        assertFalse(GachaRules.isFollower(GachaRules.Rarity.R));
        assertTrue(GachaRules.isFollower(GachaRules.Rarity.SR));
        assertFalse(GachaRules.isFollower(GachaRules.Rarity.EX));
        for (GachaCards.Card c : GachaCards.ALL) assertTrue(GachaRules.isFollower(c.rarity()), c.id());
    }

    @Test void capsAndClamp() {
        assertTrue(GachaRules.fits(GachaRules.Rarity.UR, 0, 3));
        assertFalse(GachaRules.fits(GachaRules.Rarity.UR, 1, 0));
        assertFalse(GachaRules.fits(GachaRules.Rarity.SR, 0, 4));
        assertEquals(1_000_000.0, GachaRules.power(9999, 2_000_000.0), 1e-6);
        assertTrue(GachaRules.hp(GachaRules.power(9999, 1e12), 5) > GachaRules.hp(GachaRules.power(70, 1e12), 0));
    }

    @Test void stateRoundTripsAndDuplicatesGiveStarsOrShards() {
        GachaState s = new GachaState();
        assertEquals(GachaState.Got.NEW, s.add("winterfang", GachaRules.Rarity.UR));
        assertEquals(GachaState.Got.STAR, s.add("winterfang", GachaRules.Rarity.UR));
        assertEquals(GachaState.Got.NEW, s.add("moonblade", GachaRules.Rarity.SR));
        assertEquals(GachaState.Got.SHARDS, s.add("moonblade", GachaRules.Rarity.SR));
        assertEquals(5, s.shards());
        s.setRecover("moonblade", 500L); s.setActive("winterfang", true); s.countRoll(7);
        GachaState b = GachaState.fromMap(s.toMap());
        assertEquals(1, b.stars("winterfang")); assertTrue(b.recovering("moonblade", 0L)); assertTrue(b.active("winterfang")); assertEquals(1, b.rollsToday(7)); assertEquals(0, b.rollsToday(8));
    }

    @Test void cardIdsAreUniqueAndIndexed() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (int i = 0; i < GachaCards.ALL.size(); i++) { assertTrue(ids.add(GachaCards.ALL.get(i).id())); assertEquals(i, GachaCards.index(GachaCards.ALL.get(i).id())); }
    }

    @org.junit.jupiter.api.Test
    void masteryGainIsCappedPerDay() {
        org.junit.jupiter.api.Assertions.assertEquals(10.0, GachaRules.masteryGain(5, 2, 1000, 0, 5), 1e-9);
        org.junit.jupiter.api.Assertions.assertEquals(50.0, GachaRules.masteryGain(5, 100, 1000, 0, 5), 1e-9);
        org.junit.jupiter.api.Assertions.assertEquals(0.0, GachaRules.masteryGain(5, 10, 1000, 50, 5), 1e-9);
    }
}
