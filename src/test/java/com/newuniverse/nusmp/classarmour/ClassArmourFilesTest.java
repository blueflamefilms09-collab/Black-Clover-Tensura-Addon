package com.newuniverse.nusmp.classarmour;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassArmourFilesTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse"), DATA = Path.of("src/main/resources/data");

    @Test
    void everySetIsComplete() throws Exception {
        JsonObject lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        String engravings = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/item/ArmorEngravings.java"));
        assertEquals(48, ClassArmourRules.SETS.size());
        assertEquals(30, ClassArmourRules.SETS.stream().map(ClassArmourRules.Set::bonus).distinct().count(), "a bonus nobody has, or a class outfit without its class's bonus");
        Set<String> recipes = new java.util.HashSet<>();
        for (var s : ClassArmourRules.SETS) assertTrue(recipes.add(JsonParser.parseString(Files.readString(DATA.resolve("anime_multiverse/recipe/" + s.id() + ".json"))).getAsJsonObject().get("key").toString()), s.id() + " is made of the same things as another set");
        for (var s : ClassArmourRules.SETS) {
            var geo = JsonParser.parseString(Files.readString(ASSETS.resolve("gacha_armour/class_" + s.id() + ".geo.json"))).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            Set<String> bones = StreamSupport.stream(geo.getAsJsonArray("bones").spliterator(), false).map(b -> b.getAsJsonObject().get("name").getAsString()).collect(Collectors.toSet());
            assertEquals(Set.of("armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "armorRightBoot", "armorLeftBoot"), bones, s.id());
            assertTrue(Files.exists(ASSETS.resolve("textures/entity/gacha/class_" + s.id() + "_armour.png")), s.id());
            assertTrue(engravings.contains("Map.entry(\"" + s.id() + "\""), s.id() + " has no engravings");
            assertTrue(Files.exists(DATA.resolve("anime_multiverse/advancement/skills/class_" + s.id() + ".json")), s.id());
            String words = lang.get("tooltip.anime_multiverse.class_armour." + s.id()).getAsString();
            assertEquals(s.bonus().count(), words.split("%s", -1).length - 1, s.id() + " tooltip numbers");
            assertTrue(lang.has("item.anime_multiverse." + s.id() + ".desc"));
            String[] tags = {"head", "chest", "leg", "foot"}, ends = {"_hood", "", "_leggings", "_boots"};
            for (int k = 0; k < 4; k++) {
                String id = s.id() + ends[k];
                for (Path f : new Path[]{ASSETS.resolve("models/item/" + id + ".json"), ASSETS.resolve("textures/item/" + id + ".png"), DATA.resolve("anime_multiverse/recipe/" + id + ".json")}) assertTrue(Files.exists(f), f.toString());
                assertTrue(lang.has("item.anime_multiverse." + id), id);
                assertTrue(Files.readString(DATA.resolve("minecraft/tags/item/" + tags[k] + "_armor.json")).contains("\"anime_multiverse:" + id + "\""), id + " cannot be enchanted");
            }
        }
    }

    @Test
    void bonusesGrowWithPieces() {
        double[] want = {0, 0, .5, .5, 1};
        for (int n = 0; n < want.length; n++) assertEquals(want[n], ClassArmourRules.share(n, .5));
        assertEquals(0, ClassArmourRules.rage(1));
        assertEquals(1, ClassArmourRules.rage(.05));
        assertTrue(ClassArmourRules.rage(.3) > ClassArmourRules.rage(.6));
    }

    @Test
    void everyThirdBlowCounts() {
        assertEquals(1, ClassArmourRules.blow(0, 1000, false));
        assertEquals(2, ClassArmourRules.blow(1, 20, true));
        assertEquals(3, ClassArmourRules.blow(2, 60, true));
        assertEquals(1, ClassArmourRules.blow(3, 20, true));
        assertEquals(1, ClassArmourRules.blow(2, 61, true));
        assertEquals(1, ClassArmourRules.blow(2, 20, false));
    }

    @Test
    void behindIsBehind() {          // yaw 0 looks to +z
        assertTrue(ClassArmourRules.behind(0, -2, 0));
        assertFalse(ClassArmourRules.behind(0, 2, 0));
        assertFalse(ClassArmourRules.behind(2, 0, 0));
        assertTrue(ClassArmourRules.behind(0, 2, 180));
        assertTrue(ClassArmourRules.behind(2, 0, 90));          // yaw 90 looks to -x
        assertFalse(ClassArmourRules.behind(0, 0, 0));
    }

    /** The model library dresses every armour item it knows nothing about in a stand-in; these have a model of their own and would wear both. */
    @Test
    void noStandInOverTheModel() throws Exception {
        String library = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/relics/worn/lib/ArmorItems.java"));
        String check = library.substring(library.indexOf("boolean isLibraryArmor"), library.indexOf("The ensemble of the stack worn"));
        assertTrue(check.contains("GachaArmourItems.GearItem) return false"));
    }
}
