package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** What Cotton, Food and Blood Magic do behind their switches. */
class MagicWorkRulesTest {
    @Test
    void everySwitchIsOffButTheApprovedOnes() throws Exception {
        var m = Pattern.compile("\\.define\\(\"(\\w+)\", (\\w+)\\)").matcher(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/book/MagicWorkConfig.java")));
        int n = 0;
        while (m.find()) { n++; assertEquals(String.valueOf(m.group(1).equals("aim")), m.group(2), m.group(1) + " waits for the owner's yes"); }
        assertTrue(n > 0);
    }

    @Test
    void everyPageWithALineExistsAndHasItsText() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (String p : MagicWorkRules.PAGES) {
            String key = p.replace('/', '.');
            assertTrue(lang.contains("\"anime_multiverse.page." + key + "\""), p + " is no page");
            assertTrue(lang.contains("\"anime_multiverse.page_work." + key + "\""), p + " has no text");
            assertNotEquals("", MagicWorkRules.magic(p.substring(0, p.indexOf('/')), p.substring(p.indexOf('/') + 1)));
        }
    }

    @Test
    void theSleepComesAfterTheLastHit() {
        assertTrue(MagicWorkRules.drowsy("ultimate_cotton") > com.newuniverse.nusmp.ultimate.UltimateRules.PULSE_GAP_TICKS);
        assertEquals(0, MagicWorkRules.sleep("cotton_ball_toss"));
        assertFalse(MagicWorkRules.rested(99, 100));
        assertTrue(MagicWorkRules.rested(100, 100));
    }

    @Test
    void aMealPaysForSixSpells() {
        assertEquals(6, MagicWorkRules.pays(0, 9));
        assertEquals(1, MagicWorkRules.pays(5, 9));
        assertEquals(0, MagicWorkRules.pays(6, 1));
        assertEquals("food", MagicWorkRules.magic("book_cotton", "gluttons_banquet"));
    }

    @Test
    void aPuppetIsFreeInWaterBehindCoverAndFarAway() {
        assertFalse(MagicWorkRules.free(false, false, 20, true));
        assertTrue(MagicWorkRules.free(true, false, 1, true));
        assertTrue(MagicWorkRules.free(false, true, 1, true));
        assertTrue(MagicWorkRules.free(false, false, 20.1, true));
        assertTrue(MagicWorkRules.free(false, false, 1, false));
    }
}
