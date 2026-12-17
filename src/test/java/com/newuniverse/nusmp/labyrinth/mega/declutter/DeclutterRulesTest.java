package com.newuniverse.nusmp.labyrinth.mega.declutter;

import com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterRules.Settings;
import org.junit.jupiter.api.Test;

import static com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterRules.AIR;
import static com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterRules.BOOKSHELF;
import static com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterRules.KEEP;
import static com.newuniverse.nusmp.labyrinth.mega.declutter.DeclutterRules.SOLID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pure declutter rules (5.14.0): what is removed, what is kept, and the two no-floating-parts invariants. */
class DeclutterRulesTest {
    private static final Settings S = DeclutterRules.DEFAULT;

    private static String d(String id, boolean contents, boolean marked, int x, int y, int z, String prop) { return DeclutterRules.decide(id, contents, marked, x, y, z, prop, S); }

    @Test
    void emptyContainersGoButFilledAndMarkedOnesStay() {
        for (String c : new String[]{"minecraft:chest", "minecraft:barrel", "minecraft:trapped_chest", "minecraft:red_shulker_box"}) {
            assertEquals(AIR, d(c, false, false, 1, 2, 3, null), c);
            assertNull(d(c, true, false, 1, 2, 3, null), c + " with a loot table or items stays");
            assertNull(d(c, false, true, 1, 2, 3, null), c + " a marker names stays");
        }
    }

    @Test
    void unusedBlockEntitiesBecomePlainBlocks() {
        assertEquals(BOOKSHELF, d("minecraft:chiseled_bookshelf", false, false, 0, 0, 0, null));
        for (String f : new String[]{"furnace", "blast_furnace", "smoker", "dispenser"}) {
            assertEquals(SOLID, d("minecraft:" + f, false, false, 0, 0, 0, null));
            assertNull(d("minecraft:" + f, false, true, 0, 0, 0, null), "a hearth a rest marker names stays");
        }
        assertEquals(AIR, d("minecraft:lectern", false, false, 0, 0, 0, null));
        assertEquals(AIR, d("minecraft:decorated_pot", false, false, 0, 0, 0, null));
    }

    @Test
    void otherNamespacesAndOffAreNeverTouched() {
        assertNull(d("anime_multiverse:gatekeeper_door", false, false, 5, 5, 5, "lower"));
        assertNull(d("anime_multiverse:sealed_archway", false, false, 5, 5, 5, null));
        assertNull(DeclutterRules.decide("minecraft:chest", false, false, 0, 0, 0, null, DeclutterRules.OFF));
        assertNull(DeclutterRules.decide("minecraft:sea_lantern", false, false, 0, 0, 0, null, DeclutterRules.OFF));
        assertNull(d("minecraft:deepslate_bricks", false, false, 0, 0, 0, null));
        assertNull(d("minecraft:piston_head", false, false, 0, 0, 0, null));
    }

    @Test
    void thinningKeepsTheConfiguredShareAndIsDeterministic() {
        int n = 20000, lights = 0, doors = 0, traps = 0;
        for (int i = 0; i < n; i++) {
            int x = i % 141, z = (i / 141) % 141, y = i % 17;
            if (d("minecraft:sea_lantern", false, false, x, y, z, null) == KEEP) lights++;
            if (d("minecraft:iron_door", false, false, x, y, z, "lower") == KEEP) doors++;
            if (d("minecraft:iron_trapdoor", false, false, x, y, z, null) == KEEP) traps++;
            assertEquals(d("minecraft:iron_trapdoor", false, false, x, y, z, null), d("minecraft:iron_trapdoor", false, false, x, y, z, null), "same position, same answer");
        }
        assertEquals(S.lights(), lights / (double) n, 0.04);
        assertEquals(S.doors(), doors / (double) n, 0.04);
        assertEquals(S.trapdoors(), traps / (double) n, 0.04);
    }

    @Test
    void aRemovedFullLightLeavesWallNotAHole() {
        int removed = 0;
        for (int i = 0; i < 400; i++) {
            String r = d("minecraft:sea_lantern", false, false, i, 3, i * 7, null);
            if (r != KEEP) { assertEquals(SOLID, r); removed++; }
        }
        assertTrue(removed > 100);
    }

    @Test
    void bothHalvesOfADoorAreDecidedTogether() {
        for (int i = 0; i < 3000; i++) {
            int x = i % 53, z = i / 53, y = 40 + i % 5;
            assertEquals(d("minecraft:dark_oak_door", false, false, x, y, z, "lower"), d("minecraft:dark_oak_door", false, false, x, y + 1, z, "upper"));
        }
    }

    @Test
    void aKeptHangingLanternAlwaysHasItsChain() {
        for (int i = 0; i < 5000; i++) {
            int x = i % 71, z = i / 71;
            boolean lantern = d("minecraft:lantern", false, false, x, 60, z, null) == KEEP;
            boolean chain = d("minecraft:chain", false, false, x, 61, z, "y") == KEEP;
            if (lantern) assertTrue(chain, "a lantern on a removed chain would float");
        }
        for (String axis : new String[]{"x", "z"}) assertNull(d("minecraft:chain", false, false, 1, 2, 3, axis), "horizontal chains stay whole");
    }

    @Test
    void crackedStoneBecomesPlainAndOnlyWhenAsked() {
        assertEquals("minecraft:deepslate_bricks", d("minecraft:cracked_deepslate_bricks", false, false, 0, 0, 0, null));
        assertEquals("minecraft:deepslate_tiles", d("minecraft:cracked_deepslate_tiles", false, false, 0, 0, 0, null));
        Settings noStone = new Settings(true, true, true, false, 0.4, 0.34, 0.25, 0.5, 0.3);
        assertNull(DeclutterRules.decide("minecraft:cracked_deepslate_bricks", false, false, 0, 0, 0, null, noStone));
    }

    @Test
    void everyCandidateNameIsKnownToTheProcessorSet() {
        for (String n : DeclutterRules.candidates()) assertTrue(DeclutterRules.candidate(n), n);
        assertTrue(DeclutterRules.candidate("iron_door") && DeclutterRules.candidate("white_candle") && DeclutterRules.candidate("red_wall_banner"));
        assertTrue(!DeclutterRules.candidate("deepslate_bricks") && !DeclutterRules.candidate("piston_head"));
    }

    @Test
    void settingsAreClamped() {
        Settings s = new Settings(true, true, true, true, 5, -1, Double.NaN, 0.5, 0.5);
        assertEquals(1.0, s.lights());
        assertEquals(0.0, s.doors());
        assertEquals(1.0, s.trapdoors());
    }
}
