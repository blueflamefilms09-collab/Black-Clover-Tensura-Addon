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

    /** Remade weapons whose upgraded look nothing draws without the add-on (7.82.0). */
    private static final String REMADE = "astralis_the_eye_of_the_universe|aurliels_seraph_halberd|blackrazor|calamity_wave_aegis|cardinal_halo_chakram|chronarchs_pendulum_sabre|dawnpiercer_crossbow|deepwatch_harpoon|dragon_force_twin_fangs|elsdocia|fairy_glitter_gauntlets|gae_bolg_heartseeker|gungnir_the_unerring|leviathans_crown_trident|magic_emperors_black_halberd|"
            + "minotaur_kings_labrys|nekrathuls_pact_scythe|orials_starfall_staff|paradox|primordial_hearth_blade|reflected_kings_mirrorblade|rimeheart_greatblade|sanguine_wardens_cleaver|staff_of_the_magi|starforged_aeon_bow|sword_of_the_first_dawn|valkarins_stormlance|wand_of_the_wisdom_king|wizard_kings_vow";

    private static boolean old(String rel) {
        return rel.matches("(weapon_meshes\\w*|textures/entity/weapon)/(up/)?classic\\w*/.*") || rel.matches("(follower_fx|follower_look|textures/entity/gacha/look)/first/.*")
                || rel.matches("textures/(skill_old|skill/classic|skill/avatars_path/classic|grimoire_clover/old)/.*|(geo|animations|textures)/entity/classic_devil_canon/.*|sounds/voice/\\w+/classic/.*")
                || rel.matches("(textures|models)/item/classic_relic/.*|(weapon_meshes|textures/entity/weapon)/up/djinn_weapon_\\w+_dark\\w*\\.(txt|png)")              // the Djinn weapons' old icons and old dark weapons
                || rel.matches("(weapon_meshes(_sz)?/up|weapon_meshes_vu(_sz)?|textures/entity/weapon(/up|_vu))/(" + REMADE + ")(_\\w+)?\\.\\w+");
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
        String[][] more = {{"skillicons/SkillIconOptions", "NEW_STYLE.get()"}, {"skillicons/SkillIconOptions", "(CLASSIC.get()"}, {"skillicons/SkillIconOptions", "NEW_FOLLOWER_ICONS.get()"}, {"playermodel/PlayerModelOptions", "DEVIL_CANON_CLASSIC.get()"},
                {"avatarpath/MindWebScreen", "AnimatedIconOptions.Style.CLASSIC)"}, {"grimoire/GrimoireFloatClient", "GrimoireRevampConfig.greatCovers()"}};
        for (String[] m : more) {
            var lines = Files.readAllLines(Path.of("src/main/java/com/newuniverse/nusmp/client/" + m[0] + ".java")).stream().filter(l -> l.contains(m[1])).toList();
            assertTrue(!lines.isEmpty() && lines.stream().allMatch(l -> l.contains("ClassicLooks.on(")), m[0] + " " + m[1]);
        }
        String toml = Files.readString(Path.of("src/classic/resources/META-INF/neoforge.mods.toml"));
        assertTrue(toml.contains("modId=\"anime_multiverse_classic\""));
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/client/ClassicLooks.java")).contains("MOD_ID = \"anime_multiverse_classic\""));
    }
}
