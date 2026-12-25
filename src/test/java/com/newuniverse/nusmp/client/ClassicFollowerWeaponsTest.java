package com.newuniverse.nusmp.client;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why: every remade follower weapon keeps its old look behind models.classicFollowerWeapons, and the new one stays light (at most 900 quads with the glow copies). */
class ClassicFollowerWeaponsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");

    @Test
    void everyRemadeWeaponHasItsNewAndItsOldLook() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/WeaponRenderer.java"));
        Matcher set = Pattern.compile("REMADE_FOLLOWER_WEAPONS = java\\.util\\.Set\\.of\\(([^)]*)\\)").matcher(src);
        assertTrue(set.find(), "the list of remade follower weapons");
        List<String> ids = Pattern.compile("\"([a-z_]+)\"").matcher(set.group(1)).results().map(r -> r.group(1)).toList();
        assertTrue(ids.contains("waxing_moonblade") && ids.contains("waning_moonblade"));
        for (String id : ids) {
            for (String skin : new String[]{id + ".png", id + "_glow.png", "classic_follower/" + id + ".png", "classic_follower/" + id + "_glow.png"}) {
                assertTrue(Files.isRegularFile(ASSETS.resolve("textures/entity/weapon/" + skin)), skin);
            }
            String now = Files.readString(ASSETS.resolve("weapon_meshes/" + id + ".txt"));
            assertNotEquals(now, Files.readString(ASSETS.resolve("weapon_meshes/classic_follower/" + id + ".txt")), id);
            assertTrue(now.lines().filter(l -> l.startsWith("q")).count() <= 900, id + " is too heavy");
        }
    }
}
