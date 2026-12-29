package com.newuniverse.nusmp.grimoire;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Every grimoire page says what it does: none is left with "a page of X Magic. Summon the grimoire, chant, and release." */
class GrimoirePageTextTest {
    private static JsonObject json(String p) throws Exception { return JsonParser.parseString(Files.readString(Path.of(p))).getAsJsonObject(); }

    @Test void noPageHasThePlaceholderText() throws Exception {
        JsonObject lang = json("src/main/resources/assets/anime_multiverse/lang/en_us.json");
        for (String k : lang.keySet()) if (k.startsWith("anime_multiverse.page.book_"))
            assertFalse(lang.get(k).getAsString().contains("chant, and release"), k);
        JsonObject frag = json("tools/lang/element.pages.json");
        for (String k : frag.keySet()) assertEquals(frag.get(k), lang.get(k), k + " is merged into en_us.json");
    }
}
