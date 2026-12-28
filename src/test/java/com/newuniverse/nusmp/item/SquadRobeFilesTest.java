package com.newuniverse.nusmp.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every robe that is drawn after the series has all its files, and nothing on it is bigger than cloth on a player may be. */
class SquadRobeFilesTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse"), DATA = Path.of("src/main/resources/data"), JAVA = Path.of("src/main/java/com/newuniverse/nusmp");
    private static final Set<String> HOODLESS = Set.of("silver_eagle_cloak", "crimson_lion_mantle", "aqua_deer_robe", "asta_robe", "nozel_robe", "fuegoleon_robe", "julius_robe");

    private static List<String> ids() throws Exception {
        List<String> ids = new ArrayList<>(List.of("golden_dawn_mantle", "black_bull_robe", "silver_eagle_cloak", "crimson_lion_mantle", "coral_peacock_robe"));
        Matcher m = Pattern.compile("\\{\"([a-z_]+)\", RobeItem\\.Kind\\.([A-Z_]+)}").matcher(Files.readString(JAVA.resolve("item/NUItems.java")));
        while (m.find()) ids.add(m.group(1));
        return ids;
    }

    @Test
    void everyRobeIsCompleteAndFits() throws Exception {
        JsonObject lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        String engravings = Files.readString(JAVA.resolve("item/ArmorEngravings.java"));
        assertEquals(17, ids().size());
        for (String id : ids()) {
            var geo = JsonParser.parseString(Files.readString(ASSETS.resolve("gacha_armour/class_" + id + ".geo.json"))).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            Set<String> bones = new HashSet<>();
            int cubes = 0;
            for (var b : geo.getAsJsonArray("bones")) {
                JsonObject bone = b.getAsJsonObject();
                if (!bone.has("cubes")) continue;
                bones.add(bone.get("name").getAsString());
                for (var c : bone.getAsJsonArray("cubes")) {
                    cubes++;
                    JsonObject cube = c.getAsJsonObject();
                    float inflate = cube.get("inflate").getAsFloat();
                    assertTrue(inflate <= 0.8f, id + " is blown up: " + cube);
                    for (int k = 0; k < 3; k++) {          // a player is 16 wide with the arms, 32 high, 8 deep at the head
                        float from = cube.getAsJsonArray("origin").get(k).getAsFloat() - inflate, to = from + cube.getAsJsonArray("size").get(k).getAsFloat() + 2 * inflate;
                        float[] low = {-10.5f, -1, -5.5f}, high = {10.5f, 33, 6.5f};
                        assertTrue(from >= low[k] && to <= high[k], id + " sticks out: " + cube);
                    }
                }
            }
            assertTrue(cubes <= 70, id + " has " + cubes + " boxes");
            assertTrue(bones.containsAll(Set.of("armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "armorRightBoot", "armorLeftBoot")), id + bones);
            assertEquals(!HOODLESS.contains(id), bones.contains("armorHead") && bones.contains("armorHoodDown"), id + " hood");
            assertTrue(Files.exists(ASSETS.resolve("textures/entity/gacha/class_" + id + "_armour.png")), id);
            assertTrue(engravings.contains("Map.entry(\"" + id + "\""), id + " has no engravings");
            String[] tags = {"head", "chest", "leg", "foot"}, ends = {"_hood", "", "_leggings", "_boots"};
            for (int k = 0; k < 4; k++) {
                String piece = id + ends[k];
                Path recipe = DATA.resolve("anime_multiverse/recipe/" + piece + ".json");
                for (Path f : new Path[]{ASSETS.resolve("models/item/" + piece + ".json"), ASSETS.resolve("textures/item/" + piece + ".png"), recipe}) assertTrue(Files.exists(f), f.toString());
                assertTrue(lang.has("item.anime_multiverse." + piece), piece);
                assertTrue(Files.readString(DATA.resolve("minecraft/tags/item/" + tags[k] + "_armor.json")).contains("\"anime_multiverse:" + piece + "\""), piece + " cannot be enchanted");
            }
        }
    }

    /** 7.86.0: the boots of 48 class armours and outfits had the recipe of the hood, so only one of the two could be made. */
    @Test
    void noTwoRecipesAreTheSame() throws Exception {
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        try (var files = Files.list(DATA.resolve("anime_multiverse/recipe"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject r = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
                if (!r.has("pattern")) continue;
                String other = seen.put(new java.util.TreeMap<>(r.getAsJsonObject("key").asMap()) + r.get("pattern").toString(), f.getFileName().toString());
                assertEquals(null, other, f.getFileName() + " is made like it");
            }
        }
    }

    /** Head piece worn = hood up: the Java side must know the same hoods as the drawings. */
    @Test
    void theHoodsMatchTheDrawings() throws Exception {
        String kinds = Files.readString(JAVA.resolve("item/RobeItem.java")), items = Files.readString(JAVA.resolve("item/NUItems.java"));
        Matcher m = Pattern.compile("\\{\"([a-z_]+)\", RobeItem\\.Kind\\.([A-Z_]+)}").matcher(items);
        while (m.find()) assertTrue(kinds.matches("(?s).*\\b" + m.group(2) + "\\(Extra\\.[A-Z]+, " + !HOODLESS.contains(m.group(1)) + ", .*"), m.group(1));
    }
}
