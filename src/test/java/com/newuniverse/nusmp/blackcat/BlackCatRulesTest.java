package com.newuniverse.nusmp.blackcat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackCatRulesTest {
    @Test
    void idsAreBeastfolkAndKnowTheirStep() {
        for (int i = 0; i < BlackCatRules.RANKS; i++) {
            assertTrue(BlackCatRules.IDS[i].contains("beast"));
            assertEquals(i + 1, BlackCatRules.rank("anime_multiverse:" + BlackCatRules.IDS[i]));
            assertEquals(i / 2 + 1, BlackCatRules.step(i + 1));
        }
        assertEquals(0, BlackCatRules.rank("tensura:beastfolk"));
        assertEquals(0, BlackCatRules.rank(null));
        assertEquals(0, BlackCatRules.step(0));
        // saved players keep their race: these three ids may never change
        assertEquals(java.util.List.of(1, 3, 5), java.util.stream.Stream.of("black_cat_beastkin", "black_tiger_beastkin", "black_celestial_tiger_beastkin").map(BlackCatRules::rank).toList());
    }

    @Test
    void fastEvolveIsATenthAndOffStaysOff() {
        assertEquals(10, BlackCatRules.need(10, false));
        assertEquals(1, BlackCatRules.need(10, true));
        assertEquals(1, BlackCatRules.need(1, true));
        assertEquals(0, BlackCatRules.need(0, true));
    }

    @Test
    void theWickedKillMustBeSoloAndBig() {
        assertTrue(BlackCatRules.soloWickedKill(true, 300, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 20, 100, false));
        assertFalse(BlackCatRules.soloWickedKill(true, 300, 100, true));
        assertFalse(BlackCatRules.soloWickedKill(false, 300, 100, false));
    }

    @org.junit.jupiter.api.Test
    void traitRules() {
        var down = new net.minecraft.world.phys.Vec3(0.9, -0.43, 0).normalize();
        java.util.function.Predicate<net.minecraft.world.phys.Vec3> floor = o -> o.y >= 0;
        org.junit.jupiter.api.Assertions.assertEquals(8, BlackCatRules.dash(down, 8, true, floor).x, 1e-6);
        java.util.function.Predicate<net.minecraft.world.phys.Vec3> ledge = o -> o.x < 3 ? o.y >= 0 : o.y >= 1;
        org.junit.jupiter.api.Assertions.assertEquals(1, BlackCatRules.dash(down, 8, true, ledge).y, 1e-6);
        org.junit.jupiter.api.Assertions.assertNull(BlackCatRules.dash(down, 8, true, o -> false));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.waiting(5, 6));
        org.junit.jupiter.api.Assertions.assertFalse(BlackCatRules.waiting(6, 6));
        org.junit.jupiter.api.Assertions.assertEquals(2, BlackCatRules.lightning(1, 0, 2, 4));
        org.junit.jupiter.api.Assertions.assertEquals(4, BlackCatRules.lightning(3, 0, 2, 4));
        org.junit.jupiter.api.Assertions.assertEquals(0, BlackCatRules.lightning(3, 1, 2, 4));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.ready(5, 0, 100));
        org.junit.jupiter.api.Assertions.assertFalse(BlackCatRules.ready(150, 100, 100));
        org.junit.jupiter.api.Assertions.assertTrue(BlackCatRules.ready(200, 100, 100));
    }

    @Test
    void marksGrowOnTheSameFoeOnly() {
        assertEquals(0, BlackCatRules.marks(4, false, 5, 200));
        assertEquals(5, BlackCatRules.marks(4, true, 200, 200));
        assertEquals(0, BlackCatRules.marks(4, true, 201, 200));
    }

    /** Tensura's skill list cuts a name after 14 letters. */
    @Test
    void everySkillNameFitsTensurasList() throws java.io.IOException {
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (String id : new String[]{"black_thunder_awakening", "cat_instinct", "cat_reflex", "shadow_prowl", "tiger_instinct", "predators_mark", "storm_charge", "celestial_instinct", "celestial_roar", "sovereigns_domain"}) {
            var m = java.util.regex.Pattern.compile("\"anime_multiverse\\.skill\\." + id + "\": \"([^\"]+)\"").matcher(lang);
            assertTrue(m.find(), id + " has no name");
            assertTrue(m.group(1).length() <= 14, m.group(1) + " is cut in Tensura's list");
        }
    }
}
