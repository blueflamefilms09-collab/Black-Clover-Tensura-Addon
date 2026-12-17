package com.newuniverse.nusmp.labyrinth.loot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 5.13.0: finished foods and gear pay coins instead (setting), and every finished roster item can be crafted. */
class ExtraDropRulesTest {
    @Test
    void onlyFinishedItemsAreReplacedAndPartsPayNothing() {
        assertTrue(ExtraDropRules.replaced(LootTables.Kind.FOOD));
        assertTrue(ExtraDropRules.replaced(LootTables.Kind.GEAR));
        assertFalse(ExtraDropRules.replaced(LootTables.Kind.MATERIAL));
        assertEquals(0L, ExtraDropRules.coins(LootTables.Kind.MATERIAL, 5, null));
    }

    @Test
    void valueGrowsWithDepthAndRarityAndIsBounded() {
        long f0 = ExtraDropRules.coins(LootTables.Kind.FOOD, 0, null), f9 = ExtraDropRules.coins(LootTables.Kind.FOOD, 9, null);
        assertEquals(ExtraDropRules.FOOD_BASE, f0);
        assertTrue(f9 > f0);
        assertEquals(ExtraDropRules.coins(LootTables.Kind.FOOD, 20, null), ExtraDropRules.coins(LootTables.Kind.FOOD, 9999, null), "band is clamped");
        long prev = 0;
        for (LootRarity r : LootRarity.values()) {
            long c = ExtraDropRules.coins(LootTables.Kind.GEAR, 3, r);
            assertTrue(c > prev, "rarer gear pays more: " + r);
            prev = c;
        }
        assertTrue(prev < 100_000L, "a single roll never pays a fortune");
    }

    @Test
    void everyFoodOfTheRosterHasACraftingRecipe() throws IOException {
        LootRoster roster = LootRoster.parse(new InputStreamReader(ExtraDropRulesTest.class.getResourceAsStream(LootRoster.RESOURCE), StandardCharsets.UTF_8));
        Set<String> results = new HashSet<>();
        try (Stream<Path> s = Files.list(Path.of("src/main/resources/data/anime_multiverse/recipe"))) {
            for (Path p : (Iterable<Path>) s::iterator) {
                JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                if (o.has("result")) results.add(o.getAsJsonObject("result").get("id").getAsString());
            }
        }
        for (LootRoster.FoodDef f : roster.foods()) assertTrue(results.contains("anime_multiverse:" + f.id()), "food without a recipe: " + f.id());
    }
}
