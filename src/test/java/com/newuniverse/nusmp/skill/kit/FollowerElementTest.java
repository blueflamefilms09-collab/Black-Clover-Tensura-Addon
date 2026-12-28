package com.newuniverse.nusmp.skill.kit;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Every follower with a kit has an element, the exceptions name real moves, and fire is fire. */
class FollowerElementTest {
    @Test
    void theTableNamesRealCardsAndMoves() {
        Set<String> moves = new HashSet<>();
        for (KitSpec.Kit k : KitCatalog.ALL) {
            assertTrue(FollowerElement.cards().contains(k.card()), k.card());
            for (KitSpec.Active a : k.allActives()) { moves.add(a.id()); assertEquals(FollowerElement.of(k.card(), a.id()), FollowerElement.ofMove(a.id()), a.id()); }
        }
        for (String m : FollowerElement.moves()) assertTrue(moves.contains(m), m);
    }

    @Test
    void movesDoWhatTheyLookLike() {
        assertEquals(FollowerElement.FIRE, FollowerElement.ofMove("ember_meteor_rain"));
        assertEquals(FollowerElement.LIGHTNING, FollowerElement.ofMove("gleipnir_lightning_maw"));
        assertEquals(FollowerElement.ICE, FollowerElement.ofMove("gleipnir_ice_spear_rain"));
        assertEquals(FollowerElement.WATER, FollowerElement.ofMove("mistwalker_rain_bolt"));
        assertEquals(FollowerElement.WIND, FollowerElement.ofMove("fandance_borrowed_fan"));
        assertEquals(FollowerElement.WATER, FollowerElement.ofMove("harpooner_krakens_anchor"));
        assertEquals(FollowerElement.SPACE, FollowerElement.ofMove("artificer_pour_the_night"));
        assertEquals(FollowerElement.ICE, FollowerElement.ofMove("archon_old_north_wind"));
        assertEquals(FollowerElement.EARTH, FollowerElement.ofMove("titan_the_buried_head_speaks"));
        assertEquals(FollowerElement.MAGIC, FollowerElement.ofMove("no_such_move"));
    }
}
