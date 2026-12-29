package com.newuniverse.nusmp.spirithold;

import com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SpiritHoldRulesTest {
    @Test
    void theSlotDecidesAndAFreeOneLeavesItToTheBond() {
        assertTrue(SpiritHoldRules.held(true, true, false, false), "who holds the slot keeps the spirit");
        assertFalse(SpiritHoldRules.held(false, true, true, true), "a spirit that chose somebody else answers nobody else");
        assertTrue(SpiritHoldRules.held(false, false, true, false));
        assertTrue(SpiritHoldRules.held(false, false, false, true));
        assertFalse(SpiritHoldRules.held(false, false, false, false), "the grimoire alone is not enough");
    }

    @Test
    void oneClearInTenLeavesAScrollAndEachSpiritIsAsLikely() {
        Random r = new Random(7);
        Map<Spirit, Integer> got = new EnumMap<>(Spirit.class);
        int n = 40_000, hits = 0;
        for (int k = 0; k < n; k++) {
            Spirit s = SpiritHoldRules.drop(r.nextDouble(), SpiritHoldRules.SCROLL_CHANCE, r.nextInt(4));
            if (s != null) { hits++; got.merge(s, 1, Integer::sum); }
        }
        assertEquals(0.10, hits / (double) n, 0.01);
        for (Spirit s : Spirit.values()) assertEquals(0.25, got.get(s) / (double) hits, 0.03);
        assertNull(SpiritHoldRules.drop(0.0, 0.0, 1), "chance 0 never drops");
    }

    @Test
    void everyListedPageHasATextAndEveryScrollItsFiles() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (Spirit s : Spirit.values()) {
            for (String id : s.pages) {
                assertTrue(lang.contains("\"anime_multiverse.page." + s.book + "." + id + "\""), id);
                assertSame(s, SpiritHoldRules.ofPage(s.book, id));
            }
            assertTrue(lang.contains("\"item.anime_multiverse." + s.scrollId() + "\""), s.scrollId());
            assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/models/item/" + s.scrollId() + ".json")));
            assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/item/" + s.scrollId() + ".png")));
        }
        assertNull(SpiritHoldRules.ofPage("book_wind", "tornado_fang"));
    }
}
