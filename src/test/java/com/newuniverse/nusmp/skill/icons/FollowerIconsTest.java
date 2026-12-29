package com.newuniverse.nusmp.skill.icons;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/** The redrawn follower icons (docs/owner/handoff/gacha-skills.md): each has its new picture and the one before; only the Unique and Ultimate skills move (the owner's rule), with the still picture being a frame of the strip, and the attacks of a Unique (owner, 2026-12-25), which keep the approved still beside the strip. */
class FollowerIconsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");
    /** 7.67.0: the old icons are in the add-on Classic Looks. */
    private static final Path OLD = Path.of("src/classic/resources/assets/anime_multiverse");

    private static BufferedImage png(String path) throws Exception {
        BufferedImage im = ImageIO.read(ASSETS.resolve(path).toFile());
        assertNotNull(im, path);
        return im;
    }

    private static int[] frame(BufferedImage im, int i) { return im.getRGB(0, 32 * i, 32, 32, null, 0, 32); }

    /** The 219 icons that belong to an attack are drawn on the ability key (AttackIconMixin): 7 attacks each of three Unique skills and 6 each of the six newer SR and the seven newer SSR ones, 10 each of the six newer SSSR and the six newer UR ones (Unique and Ultimate). */
    @Test
    void attackIconsBelongToAttacksOfAUnique() throws Exception {
        var ids = SkillIconIndex.parse(Files.readString(ASSETS.resolve("skill_icons_followers.json"))).styled();
        Set<String> with = new TreeSet<>();
        int n = 0;
        for (var r : com.newuniverse.nusmp.skill.kit.KitCatalog.rows()) if (r.kind() != com.newuniverse.nusmp.skill.kit.KitSpec.Kind.EXTRA)
            for (var a : r.actives()) if (ids.contains(a.id())) { with.add(r.id()); n++; }
        assertEquals(Set.of("dawn_oath_of_first_light", "ember_phoenix_covenant", "winter_pack_alpha",
                "hearthguard_keeper_of_the_hearth", "thornbow_walker_of_the_hedge", "dusk_last_light_of_evening", "ironvine_the_iron_garden", "sparkwright_unlicensed_genius", "mistwalker_where_the_fog_goes",
                "emberwing_wings_that_burn_down", "frostweaver_the_patient_loom", "sunpetal_where_the_sun_leans", "ravenshot_two_omens", "granite_old_as_the_mountain", "fandance_dance_of_nine_winds", "runebound_book_that_reads_back",
                "harpooner_what_the_deep_keeps", "harpooner_the_sea_stands_up", "stormcaller_thunder_on_loan", "stormcaller_the_sky_kneels", "vestal_the_fire_that_keeps_house", "vestal_ash_is_only_a_pause", "juggernaut_glass_remembers_the_fire", "juggernaut_the_mountain_under_the_skin", "ronin_no_master_no_shadow", "ronin_the_road_ends_here", "artificer_caged_morning", "artificer_i_forged_this_star",
                "templar_every_dragon_but_one", "templar_the_last_name_on_the_list", "archon_rule_of_the_four_winds", "archon_the_first_storm", "oracle_what_the_roots_said", "oracle_no_autumn_here", "huntress_the_dark_hunts_with_me", "huntress_before_the_moon_is_up", "titan_last_watch_of_the_city", "titan_city_under_the_ash", "lancer_champion_of_the_sky_fair", "lancer_grand_finale"), with);
        assertEquals(219, n);
        assertTrue(Files.readString(Path.of("src/main/resources/anime_multiverse.mixins.json")).contains("client.AttackIconMixin"));
    }

    @Test
    void everyIconIsWholeAndOnlyUniqueAndUltimateMove() throws Exception {
        var idx = SkillIconIndex.parse(Files.readString(ASSETS.resolve("skill_icons_followers.json")));
        assertEquals(429, idx.styled().size());
        Set<String> move = new TreeSet<>(Set.of("tidecallers_dominion"));
        for (var r : com.newuniverse.nusmp.skill.kit.KitCatalog.rows()) if (r.kind() != com.newuniverse.nusmp.skill.kit.KitSpec.Kind.EXTRA) move.add(r.id());
        Set<String> attacks = new TreeSet<>();
        for (var r : com.newuniverse.nusmp.skill.kit.KitCatalog.rows()) if (r.kind() != com.newuniverse.nusmp.skill.kit.KitSpec.Kind.EXTRA)
            for (var a : r.actives()) if (idx.styled().contains(a.id())) attacks.add(a.id());
        move.addAll(attacks);
        assertEquals(314, move.size());
        assertEquals(move, new TreeSet<>(idx.animated()));
        for (String id : idx.styled()) {
            BufferedImage now = png(SkillIconIndex.stillPath(id));
            assertTrue(now.getWidth() == 32 && now.getHeight() == 32, id);
            boolean isNew = id.matches("(wtree|totality|heavenpiercer|primordial|firstdawn|hearthguard|thornbow|dusk|ironvine|sparkwright|mistwalker|emberwing|frostweaver|sunpetal|ravenshot|granite|fandance|runebound|harpooner|stormcaller|vestal|juggernaut|ronin|artificer|templar|archon|oracle|huntress|titan|lancer)_.*");       // their skills came with these icons: there is no earlier picture
            assertEquals(!isNew, Files.exists(OLD.resolve(SkillIconIndex.followerOldPath(id))), id);
            if (!isNew) {
                BufferedImage old = ImageIO.read(OLD.resolve(SkillIconIndex.followerOldPath(id)).toFile());
                assertTrue(old.getWidth() == 32 && old.getHeight() == 32, id);
                assertFalse(Arrays.equals(frame(now, 0), frame(old, 0)), id + " is still the old icon");
            }
            boolean strip = Files.exists(ASSETS.resolve(SkillIconIndex.stripPath(id)));
            assertEquals(move.contains(id), strip, id);
            if (!strip) continue;
            BufferedImage s = png(SkillIconIndex.stripPath(id));
            assertTrue(s.getWidth() == 32 && s.getHeight() == 32 * SkillIconIndex.MAX_FRAMES, id);
            Set<Integer> frames = new TreeSet<>();
            for (int i = 0; i < SkillIconIndex.MAX_FRAMES; i++) frames.add(Arrays.hashCode(frame(s, i)));
            assertTrue(frames.size() > 8, id + " hardly moves");
            if (attacks.contains(id)) continue;
            boolean found = false;
            for (int i = 0; i < SkillIconIndex.MAX_FRAMES; i++) found |= Arrays.equals(frame(now, 0), frame(s, i));
            assertTrue(found, id + ": the still picture is no frame of its strip");
        }
    }
}
