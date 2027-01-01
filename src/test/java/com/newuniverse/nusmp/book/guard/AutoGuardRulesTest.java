package com.newuniverse.nusmp.book.guard;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The rule of the mastered guards and its list: every page has its text, the threshold is the mod's, and what the owner left alone is not on it. */
class AutoGuardRulesTest {
    @Test
    void theList() throws Exception {
        JsonObject lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"))).getAsJsonObject();
        int n = 0;
        for (var b : AutoGuardRules.all().entrySet()) for (String page : b.getValue().keySet()) {
            String key = "anime_multiverse.page." + b.getKey() + "." + page;
            assertTrue(lang.has(key), key);
            assertEquals(b.getKey(), AutoGuardRules.bookOfKey(key));
            assertFalse(page.equals("attribute_guard"), "armour pages have their own rule");
            n++;
        }
        assertTrue(n > 60, "guards: " + n);
        assertEquals(AutoGuardRules.Kind.SHOTS, AutoGuardRules.of("book_spatial").get("langris_spatial_auto_guard"));
        assertEquals(AutoGuardRules.Kind.BLOWS, AutoGuardRules.of("book_dark").get("dark_cloak"));
        assertTrue(AutoGuardRules.of("book_anti_magic").isEmpty(), "Anti-Magic is left alone");
        assertNull(AutoGuardRules.bookOfKey("anime_multiverse.page.book_dark.black_moon"));
        assertNull(AutoGuardRules.bookOfKey(null));
        assertTrue(lang.has("anime_multiverse.autoguard.line"));
    }

    @Test
    void masteryPauseAndChoice() {
        assertFalse(AutoGuardRules.mastered(0.74, AutoGuardRules.THRESHOLD));
        assertTrue(AutoGuardRules.mastered(0.75, AutoGuardRules.THRESHOLD));
        assertTrue(AutoGuardRules.mayRoll(100, 0));
        assertFalse(AutoGuardRules.mayRoll(100, 101));
        assertTrue(AutoGuardRules.mayRoll(160, 160));
        assertTrue(AutoGuardRules.mayRoll(5, 1_000_000), "the world's clock was set back");
        var shots = AutoGuardRules.Kind.SHOTS;
        var blows = AutoGuardRules.Kind.BLOWS;
        assertTrue(AutoGuardRules.better(blows, null, true));
        assertTrue(AutoGuardRules.better(shots, blows, true));
        assertFalse(AutoGuardRules.better(blows, shots, true));
        assertTrue(AutoGuardRules.better(blows, shots, false));
        assertFalse(AutoGuardRules.better(shots, shots, true));
    }
}
