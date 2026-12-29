package com.newuniverse.nusmp.book;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.book.BladeRules.Need;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

class BladeRulesTest {
    @Test
    void everyWaitingPageIsARealPageNamedAfterItsSword() throws Exception {
        var lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"))).getAsJsonObject();
        BladeRules.ANTI_MAGIC.forEach((page, need) -> {
            String text = lang.get("anime_multiverse.page.book_anti_magic." + page).getAsString();
            assertTrue(text.startsWith(need.title.replace(" Katana", "")), page + ": " + text);
        });
        assertNull(BladeRules.of("book_anti_magic", BladeRules.FIRST_PAGE), "the first sword's page waits for nothing");
        assertNull(BladeRules.of("book_wind", "infinite_slash"), "only in Asta's grimoire");
    }

    @Test
    void theSwordsComeOneByOneAndNeverTwice() {
        assertEquals(Need.DWELLER, BladeRules.drop(0.1, 0.15, EnumSet.allOf(Need.class)));
        assertEquals(Need.SLASHER, BladeRules.drop(0.1, 0.15, EnumSet.of(Need.SLASHER)));
        assertNull(BladeRules.drop(0.1, 0.15, EnumSet.noneOf(Need.class)));
        assertNull(BladeRules.drop(0.15, 0.15, EnumSet.allOf(Need.class)));
        assertNull(BladeRules.drop(0, 0, EnumSet.allOf(Need.class)), "chance 0 = off");
    }

    @Test
    void whileNoDungeonBringsThemMasteryStillDoes() {
        assertTrue(BladeRules.byMastery(true, 0));
        assertFalse(BladeRules.byMastery(true, 0.15));
        assertTrue(BladeRules.byMastery(false, 0.15), "rule off = the old way");
    }

    @Test
    void swordMagicAsksForASwordExceptWhereItMakesOne() {
        for (String page : BladeRules.SWORD_IN_HAND) assertTrue(BladeRules.swordInHand("book_sword", page));
        for (String free : new String[]{"sword_storm", "skyfall_blades", "blade_ward", "light_edge", "ultimate_sword", "summon_demon_dweller", "summon_demon_destroyer", "ripper_cut", "store_weapon"})
            assertFalse(BladeRules.swordInHand("book_sword", free), free);
        assertFalse(BladeRules.swordInHand("book_light", "light_thrust"), "only in Sword Magic");
    }

    @Test
    void ownBladesAreToldFromStaffsAndClubs() {
        for (String yes : new String[]{"elsdocia", "last_word", "miasma_infused_katana", "waxing_moonblade", "spirit_of_zephyr", "rimefang_dagger"}) assertTrue(BladeRules.ownBlade(yes), yes);
        for (String no : new String[]{"wavecaller_staff", "nameless_sceptre", "elders_spear", "spirit_of_boreas", "club_of_rot", "seraph_wing_halberd"}) assertFalse(BladeRules.ownBlade(no), no);
    }
}
