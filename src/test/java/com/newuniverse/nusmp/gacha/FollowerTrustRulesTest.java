package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Trust levels, what earns and costs trust, what each level gifts, the Adept's casting choices and the Dominion's drain. */
class FollowerTrustRulesTest {
    @Test void levelsFollowTheScale() {
        assertEquals(0, FollowerTrustRules.level(0));
        assertEquals(1, FollowerTrustRules.level(3));
        assertEquals(2, FollowerTrustRules.level(10));
        assertEquals(3, FollowerTrustRules.level(25));
        assertEquals(4, FollowerTrustRules.level(60));
        assertEquals(5, FollowerTrustRules.level(99));
        assertEquals(99, FollowerTrustRules.clamp(500));
        assertEquals(0, FollowerTrustRules.clamp(-9));
    }

    @Test void giftsAndDailyCaps() {
        assertEquals(5, FollowerTrustRules.giftTrust(true, false, true, 0));
        assertEquals(5, FollowerTrustRules.giftTrust(true, false, true, 1));
        assertEquals(1, FollowerTrustRules.giftTrust(true, false, true, 2));
        assertEquals(2, FollowerTrustRules.giftTrust(false, false, true, 0));
        assertEquals(-1, FollowerTrustRules.giftTrust(true, true, true, 0), "hated beats loved");
        assertEquals(0, FollowerTrustRules.giftTrust(false, false, false, 0));
        assertEquals(1, FollowerTrustRules.fightGain(4));
        assertEquals(0, FollowerTrustRules.fightGain(5));
    }

    @Test void adeptGiftsItsExtraThenItsUnique() {
        assertTrue(FollowerTrustRules.due("tidecaller", 24).isEmpty());
        assertEquals(1, FollowerTrustRules.due("tidecaller", 25).size());
        assertEquals("anime_multiverse:pearl_ward", FollowerTrustRules.due("tidecaller", 25).get(0).skillId());
        assertEquals(2, FollowerTrustRules.due("tidecaller", 60).size());
        assertTrue(FollowerTrustRules.due("stonehide", 99).isEmpty(), "a card with no skills gifts nothing");
        assertTrue(FollowerTrustRules.loved("tidecaller", "minecraft:heart_of_the_sea"));
        assertFalse(FollowerTrustRules.loved("moonblade", "minecraft:heart_of_the_sea"));
        assertTrue(FollowerTrustRules.hated("moonblade", "minecraft:rotten_flesh"));
    }

    @Test void trustSurvivesTheSavedForm() {
        GachaState s = new GachaState();
        s.add("tidecaller", GachaRules.Rarity.SR);
        s.setTrust("tidecaller", 61);
        s.markGifted("tidecaller", "anime_multiverse:pearl_ward");
        GachaState back = GachaState.fromMap(s.toMap());
        assertEquals(61, back.trust("tidecaller"));
        assertTrue(back.gifted("tidecaller", "anime_multiverse:pearl_ward"));
        assertFalse(back.gifted("tidecaller", "anime_multiverse:tidecallers_dominion"));
        assertEquals(0, new GachaState().trust("x"));
    }

    @Test void castingChoices() {
        int[] cd = new int[TidecallerRules.MODES];
        assertEquals(-1, FollowerCastRules.pick(cd, 8, 1, 1f, 10), "the global gap holds every cast");
        assertEquals(TidecallerRules.BARRIER, FollowerCastRules.pick(cd, 8, 1, 0.3f, 0));
        assertEquals(TidecallerRules.TSUNAMI, FollowerCastRules.pick(cd, 8, 3, 1f, 0));
        assertEquals(TidecallerRules.MAELSTROM, FollowerCastRules.pick(cd, 8, 2, 1f, 0));
        assertEquals(TidecallerRules.DASH, FollowerCastRules.pick(cd, 12, 1, 1f, 0));
        assertEquals(TidecallerRules.SALVO, FollowerCastRules.pick(cd, 7, 1, 1f, 0));
        assertEquals(TidecallerRules.LASH, FollowerCastRules.pick(cd, 3, 1, 1f, 0));
        cd[TidecallerRules.LASH] = 5;
        assertEquals(-1, FollowerCastRules.pick(cd, 3, 1, 1f, 0), "a move on cooldown is not cast");
        assertTrue(FollowerCastRules.cooldown(TidecallerRules.LASH) > TidecallerRules.cooldownTicks(TidecallerRules.LASH, false));
        assertTrue(FollowerCastRules.damage(TidecallerRules.TSUNAMI, 10, 1) > FollowerCastRules.damage(TidecallerRules.MAELSTROM, 10, 1));
        assertEquals(0.0, FollowerCastRules.damage(TidecallerRules.BARRIER, 10, 1));
    }

    @Test void theDominionDrainIsScaledAndCanBeSwitchedOff() {
        assertEquals(12.0, TidecallerRules.drain(1, 1, false));
        assertEquals(0.0, TidecallerRules.drain(0, 1, false));
        assertTrue(TidecallerRules.drain(1, 1, true) < TidecallerRules.drain(1, 1, false));
    }
}
