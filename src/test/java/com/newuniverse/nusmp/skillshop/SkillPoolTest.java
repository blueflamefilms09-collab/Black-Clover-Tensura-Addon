package com.newuniverse.nusmp.skillshop;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SkillPoolTest {
    private SkillPool pool() {
        var in = SkillPoolTest.class.getResourceAsStream("/data/anime_multiverse/skill_shop/rules.json");
        return SkillPool.read(JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject());
    }

    @Test void rulesFileLoads() { assertNotNull(pool()); }

    @Test void newSkillIsInByItself() {
        List<String> all = List.of("brand_new_skill_xyz");
        assertTrue(pool().forSale(all).contains("brand_new_skill_xyz"));
    }

    @Test void ownedIsNotSold() {
        List<String> all = List.of("brand_new_skill_xyz");
        assertFalse(pool().mayBuy("brand_new_skill_xyz", all, Set.of("brand_new_skill_xyz")));
        assertTrue(pool().mayBuy("brand_new_skill_xyz", all, Set.of()));
    }
}
