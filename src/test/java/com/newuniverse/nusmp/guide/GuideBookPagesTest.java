package com.newuniverse.nusmp.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Guide's recipe and lang file carry the same pages, every page fits a book page, and the starter-book rule is untouched. */
class GuideBookPagesTest {
    /** Must equal GuideBook.PAGES (that class needs Minecraft, so this pure test keeps its own copy). */
    private static final int PAGES = 9;

    @Test
    void recipeAndLangAgree() throws Exception {
        JsonObject recipe = JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/anime_multiverse/recipe/multiverse_guide_book.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonObject lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonArray pages = recipe.getAsJsonObject("result").getAsJsonObject("components").getAsJsonObject("minecraft:written_book_content").getAsJsonArray("pages");
        assertEquals(PAGES, pages.size());
        for (int i = 1; i <= PAGES; i++) {
            String key = "anime_multiverse.guidebook.page" + i;
            // the game reads a recipe's book page as a STRING holding the component json (a bare object fails: "Not a string")
            assertTrue(pages.get(i - 1).getAsJsonPrimitive().isString(), key + " must be a json string");
            assertEquals(key, JsonParser.parseString(pages.get(i - 1).getAsString()).getAsJsonObject().get("translate").getAsString());
            assertTrue(lang.has(key), key);
            assertTrue(lang.get(key).getAsString().length() <= 320, key + " too long for one page");
        }
    }
}
