package com.newuniverse.nusmp.gachaarmour;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.classarmour.ClassArmourRules;
import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.vfx.client.follower.FollowerLookData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerWornData;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FollowerArmourTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse"), DATA = Path.of("src/main/resources/data");
    private static final String[] ENDS = {"_hood", "", "_leggings", "_boots"}, TAGS = {"head", "chest", "leg", "foot"};

    @Test
    void everyFollowerWithALookHasItsArmour() {
        assertEquals(46, FollowerArmourRules.ALL.size());
        Set<String> sets = new HashSet<>();
        for (var w : FollowerArmourRules.ALL) {
            assertEquals(w.rank(), GachaCards.ALL.get(GachaCards.index(w.card())).rarity().name(), w.card());
            assertEquals(w.rank().endsWith("UR") ? 2 : 1, w.bonuses().size(), w.card());
            assertTrue(sets.add(w.set()), w.set());
            for (var b : w.bonuses()) assertNotNull(ClassArmourRules.first(b));
        }
    }

    /** The armour is cut from the look: when a look is baked again, tools/armour/followers/bake.py has to run too. */
    @Test
    void theWornFilesFitTheLooks() throws Exception {
        for (var w : FollowerArmourRules.ALL) {
            FollowerLookData look = FollowerLookData.read(Files.newInputStream(ASSETS.resolve("follower_look/" + w.card() + ".look.gz")));
            FollowerWornData d = FollowerWornData.read(Files.newInputStream(ASSETS.resolve("follower_worn/" + w.card() + ".worn.gz")), look);
            for (int s = FollowerWornData.HEAD; s <= FollowerWornData.FEET; s++) {
                int shells = 0, quads = 0;
                for (byte b : d.slot) if (b == s) shells++;
                for (int r = 0; r < look.runs.length; r++) {
                    quads += d.quads[r][s].length;
                    assertTrue(d.upto[r][s][0] >= d.upto[r][s][1] && d.upto[r][s][1] >= d.upto[r][s][2]);
                    for (int q : d.quads[r][s]) {
                        assertEquals(FollowerLookData.WORN, look.held(look.runs[r].group[q]), w.card() + " wears a weapon");
                        int limb = look.limb(look.runs[r].group[q]);
                        assertTrue(s == 1 ? limb == 4 : s == 2 ? limb < 2 || limb == 5 : limb == 2 || limb == 3, w.card() + ": limb " + limb + " in piece " + s);
                    }
                }
                assertTrue(shells + quads > 0, w.card() + " has nothing for piece " + s);
                assertTrue(shells <= 60 && quads <= 2700, w.card() + ": " + quads);
            }
            assertTrue(Files.exists(ASSETS.resolve("textures/entity/gacha/worn/" + w.card() + ".png")), w.card());
        }
    }

    @Test
    void slimArmsBecomeAsWideAsArmour() throws Exception {
        for (var w : FollowerArmourRules.ALL) {
            FollowerLookData look = FollowerLookData.read(Files.newInputStream(ASSETS.resolve("follower_look/" + w.card() + ".look.gz")));
            if (!look.slim) continue;
            FollowerWornData d = FollowerWornData.read(Files.newInputStream(ASSETS.resolve("follower_worn/" + w.card() + ".worn.gz")), look);
            assertEquals(1f / 16, d.x(0, 1f / 16), 1e-6);
            assertEquals(-3f / 16, d.x(0, -2f / 16), 1e-6);
            assertEquals(3f / 16, d.x(1, 2f / 16), 1e-6);
            assertEquals(.1f, d.x(4, .1f), 0);
            return;
        }
    }

    @Test
    void everySetIsComplete() throws Exception {
        JsonObject lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        String engravings = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/item/ArmorEngravings.java"));
        Set<String> said = new HashSet<>();
        for (var w : FollowerArmourRules.ALL) {
            assertTrue(engravings.contains("Map.entry(\"" + w.set() + "\""), w.set() + " has no engravings");
            assertTrue(Files.exists(DATA.resolve("anime_multiverse/advancement/followers/armour_" + w.card() + ".json")), w.card());
            assertTrue(said.add(lang.get("advancement.anime_multiverse.followers.armour_" + w.card() + ".desc").getAsString()), w.card());
            assertTrue(lang.has("item.anime_multiverse." + w.set() + ".desc"));
            for (int k = 0; k < 4; k++) {
                String id = w.set() + ENDS[k];
                assertTrue(Files.exists(ASSETS.resolve("models/item/" + id + ".json")) && Files.exists(ASSETS.resolve("textures/item/" + id + ".png")) && lang.has("item.anime_multiverse." + id), id);
                assertTrue(Files.readString(DATA.resolve("minecraft/tags/item/" + TAGS[k] + "_armor.json")).contains("\"anime_multiverse:" + id + "\""), id + " cannot be enchanted");
            }
        }
    }

    /** SR and SSR protect like the class armours, and nothing goes above the Bastion Plate. */
    @Test
    void theNumbersStayInTheirBand() {
        for (var w : FollowerArmourRules.ALL) {
            int sum = java.util.Arrays.stream(FollowerArmourRules.points(w)).sum();
            assertTrue(sum >= 15 && sum <= (w.rank().endsWith("UR") ? 22 : 20), w.card() + " " + sum);
            assertTrue(FollowerArmourRules.toughness(w) <= (w.rank().endsWith("UR") ? 3.5f : 2.5f), w.card());
        }
    }
}
