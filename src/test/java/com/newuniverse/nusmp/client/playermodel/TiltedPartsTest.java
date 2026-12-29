package com.newuniverse.nusmp.client.playermodel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.35.3: robes and hip plates of older kit models leant into the legs (saved with the preview's signs). A plate hinged on a leg must swing away from the middle: its z angle has the sign of its side. */
class TiltedPartsTest {
    @Test
    void robesAndHipPlatesFlareOutward() throws IOException {
        String a = "src/main/resources/assets/anime_multiverse/";
        for (String f : new String[]{"geo/entity/pmx_jean_du_vix", "geo/entity/pmx_legendary_skeleton", "geo/entity/pmx_elder_zombie_spearer", "geo/entity/pmx_ogre_zombie",
                "gacha_armour/gale_lancer", "gacha_armour/last_bulwark", "gacha_armour/war_doll", "gacha_armour/stonehide", "gacha_armour/dawnbreaker", "gacha_armour/ember_archmage"}) {
            int turned = 0;
            for (var be : JsonParser.parseString(Files.readString(Path.of(a + f + ".geo.json"))).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
                JsonObject bone = be.getAsJsonObject();
                if (!bone.has("cubes") || !bone.get("name").getAsString().toLowerCase().contains("leg")) continue;
                for (var ce : bone.getAsJsonArray("cubes")) {
                    JsonObject c = ce.getAsJsonObject();
                    double z = c.has("rotation") ? c.getAsJsonArray("rotation").get(2).getAsDouble() : 0;
                    if (z == 0) continue;
                    turned++;
                    assertTrue(z * c.getAsJsonArray("pivot").get(0).getAsDouble() > 0, f + " " + bone.get("name") + ": a plate leans into the leg");
                }
            }
            assertTrue(turned > 0, f + " has no tilted leg plates any more");
        }
    }
}
