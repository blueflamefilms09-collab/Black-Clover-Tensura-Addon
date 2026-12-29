package com.newuniverse.nusmp.labyrinth.mega.system;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Why: every word of the dungeon's pop-ups and the Shadow Core has an English text in the code and in the lang file, and the removed System (7.90.0) leaves no label behind. */
class SystemTextTest {
    @Test void everyTextIsInTheCodeAndInTheLangFile() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        assertFalse(SystemText.all().isEmpty());
        for (var e : SystemText.all().entrySet()) {
            assertFalse(e.getValue().isBlank(), e.getKey());
            assertEquals(e.getValue(), SystemText.english(e.getKey()));
            assertFalse(e.getValue().contains("SYSTEM"), e.getKey());
            assertTrue(lang.contains('"' + e.getKey() + '"'), "not in the lang file: " + e.getKey());
        }
        assertEquals("not.a.key", SystemText.english("not.a.key"), "an unknown key shows as itself, never null");
        assertEquals("null", SystemText.english(null));
    }
}
