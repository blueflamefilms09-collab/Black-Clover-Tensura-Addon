package com.newuniverse.nusmp.client;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.54.0: the old weapon and follower looks live in the add-on (src/classic); a later merge must not bring them back into the main jar. */
class ClassicLooksTest {
    private static final Path MAIN = Path.of("src/main/resources/assets/anime_multiverse"), OLD = Path.of("src/classic/resources/assets/anime_multiverse");
    /** The carriage a player rides keeps the model its seats were built for (CarriageMesh), whatever the settings say. */
    private static final Set<String> STAY = Set.of("weapon_meshes/classic_relic/vassal_carriage.txt", "textures/entity/weapon/classic_relic/vassal_carriage.png",
            "textures/entity/weapon/classic_relic/vassal_carriage_glow.png");

    private static boolean old(String rel) {
        return rel.matches("(weapon_meshes\\w*|textures/entity/weapon)/(up/)?classic\\w*/.*") || rel.matches("(follower_fx|follower_look|textures/entity/gacha/look)/first/.*");
    }

    @Test
    void theOldLooksAreOnlyInTheAddOn() throws Exception {
        try (var all = Files.walk(MAIN)) {
            assertEquals(STAY, all.filter(Files::isRegularFile).map(p -> MAIN.relativize(p).toString().replace('\\', '/')).filter(ClassicLooksTest::old).collect(java.util.stream.Collectors.toSet()));
        }
        try (var all = Files.walk(OLD)) {
            var files = all.filter(Files::isRegularFile).map(p -> OLD.relativize(p).toString().replace('\\', '/')).toList();
            assertTrue(files.size() > 1600 && files.stream().allMatch(ClassicLooksTest::old), files.size() + " files");
        }
    }

    @Test
    void everyOldLookSettingAsksForTheAddOn() throws Exception {
        String hero = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/heroweapon/HeroClientConfig.java"));
        for (String key : new String[]{"CLASSIC_LEGENDARY", "CLASSIC_VASSAL_FORMS", "CLASSIC_STYLE_WAVE2", "CLASSIC_STYLE_WAVE3", "CLASSIC_FOLLOWER_WEAPONS", "CLASSIC_KATANAS"})
            assertTrue(hero.contains("ClassicLooks.on(get(" + key + "))"), key);
        String toml = Files.readString(Path.of("src/classic/resources/META-INF/neoforge.mods.toml"));
        assertTrue(toml.contains("modId=\"anime_multiverse_classic\""));
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/ClassicLooks.java")).contains("MOD_ID = \"anime_multiverse_classic\""));
    }
}
