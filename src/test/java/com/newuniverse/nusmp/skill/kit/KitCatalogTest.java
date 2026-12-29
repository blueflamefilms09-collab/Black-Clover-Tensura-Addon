package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Rank;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** The follower kits (docs/gacha/follower_kits.md): every row of the catalog is whole, bounded and custom; the rank rule holds; gifts, the follower's choice of move and the icons are right. */
class KitCatalogTest {
    @Test void everyKitIsWhole() {
        assertFalse(KitCatalog.ALL.isEmpty());
        for (Kit k : KitCatalog.ALL) assertEquals(List.of(), KitRules.problems(k), k.card());
    }

    @Test void rankRule() {
        for (Kit k : KitCatalog.ALL) {
            assertEquals(k.rank().uniques, k.of(Kind.UNIQUE).size(), k.card());
            assertEquals(k.rank().extras, k.of(Kind.EXTRA).size(), k.card());
            assertEquals(k.rank().ultimates, k.of(Kind.ULTIMATE).size(), k.card());
        }
    }

    @Test void everyIdAndNameIsUniqueAcrossAllCharacters() {
        Set<String> ids = new HashSet<>(), names = new HashSet<>();
        for (Kit k : KitCatalog.ALL) for (Row r : k.rows()) {
            assertTrue(ids.add(r.id()), "row id " + r.id());
            assertTrue(names.add(r.name()), "row name " + r.name());
            if (r.kind() == Kind.EXTRA) continue;
            for (Active a : r.actives()) { assertTrue(ids.add(k.card() + ":" + a.id()), "active id " + a.id()); assertTrue(names.add(a.name()), "active name " + a.name()); }
            r.passives().forEach(p -> { assertTrue(ids.add(k.card() + ":" + p.id()), "passive id " + p.id()); assertTrue(names.add(p.name()), "passive name " + p.name()); });
        }
    }

    @Test void kitsAreCustomNotReskins() {
        // no two characters share an active's exact numbers + shape (a reskin would); the numbers differ per character
        Set<String> sig = new HashSet<>();
        for (Kit k : KitCatalog.ALL) for (Active a : k.allActives()) if (!Set.of("wtree_the_tree_still_stands", "firstdawn_lotus_of_first_light", "oracle_garden_without_winter").contains(a.id()))     // the owner approved these three with the numbers of an older move
            assertTrue(sig.add(a.arch() + "/" + a.cost() + "/" + a.cooldown() + "/" + a.range() + "/" + a.radius() + "/" + a.dmg() + "/" + a.eff()), k.card() + " " + a.id() + " duplicates another move's numbers");
    }

    @Test void idsDoNotClashWithOlderSkills() throws Exception {
        Set<String> ids = new HashSet<>();
        for (Row r : KitCatalog.rows()) ids.add(r.id());
        try (Stream<Path> w = Files.walk(Paths.get("src/main/java"))) {
            for (Path p : (Iterable<Path>) w.filter(x -> x.toString().endsWith(".java") && !x.toString().contains("/skill/kit/"))::iterator) {
                String src = Files.readString(p, StandardCharsets.UTF_8);
                for (String id : ids) assertFalse(src.contains("register(\"" + id + "\""), id + " is already registered in " + p);
            }
        }
    }

    @Test void vfxShapesExist() throws Exception {
        String src = Files.readString(Paths.get("src/main/java/com/newuniverse/nusmp/vfx/VfxShape.java"), StandardCharsets.UTF_8);
        for (Kit k : KitCatalog.ALL) for (Active a : k.allActives())
            if (!a.vfx().isEmpty()) assertTrue(src.matches("(?s).*\\b" + a.vfx() + "\\b.*"), k.card() + " " + a.id() + " uses unknown VfxShape " + a.vfx());
    }

    @Test void giftsFollowTheRankRule() {
        for (Kit k : KitCatalog.ALL) {
            List<KitRules.Gift> g = KitRules.gifts(k);
            assertEquals(k.rows().size(), g.size(), k.card() + " gifts every skill once");
            assertEquals(3, g.get(0).level(), "first extra at Close");
            assertTrue(g.stream().anyMatch(x -> x.level() == 4 && x.skillId().equals(k.unique().id())), "unique at Bonded");
            if (k.rank().ultimate) assertTrue(g.stream().anyMatch(x -> x.level() == 5 && x.skillId().equals(k.ultimate().id())), "ultimate at Sworn");
            assertEquals(g.size(), KitCatalog.gifts(k.card()).size());
        }
        assertTrue(KitCatalog.gifts("tidecaller").isEmpty(), "the Adept keeps its hand-written gifts");
    }

    @Test void numbersAreBoundedAndMasteryHelps() {
        for (Kit k : KitCatalog.ALL) for (Row r : k.rows()) for (Active a : r.actives()) {
            assertTrue(KitRules.cost(a, 1.0) > 0, a.id());
            assertEquals(0.0, KitRules.cost(a, 0.0), a.id());
            assertTrue(KitRules.cooldownTicks(a, true) <= KitRules.cooldownTicks(a, false), a.id());
            assertTrue(KitRules.range(a, true) >= KitRules.range(a, false) && KitRules.range(a, true) <= KitRules.MAX_RANGE, a.id());
            assertTrue(KitRules.hits(a) <= KitRules.MAX_HITS, a.id());
            if (a.damaging()) assertTrue(KitRules.damage(a, 9, 1, KitRules.rankMult(k, r), true) > KitRules.damage(a, 9, 1, KitRules.rankMult(k, r), false), a.id());
            else assertEquals(0.0, KitRules.damage(a, 9, 1, 1, true), a.id());
            assertEquals(0.0, KitRules.damage(a, -5, 1, 1, false), a.id());
        }
        assertTrue(KitRules.drain(5, 1, 1, false) > KitRules.drain(5, 1, 1, true));
        assertEquals(0.0, KitRules.drain(5, 0, 1, false));
        assertTrue(KitRules.MAX_PACKETS <= 5 && KitRules.MAX_HITS <= 8 && KitRules.SCAN_FOES <= 8 && KitRules.PASSIVE_TICKS > KitRules.PASSIVE_PERIOD);
        assertTrue(Rank.SSSR.mult > Rank.SSR.mult && Rank.SSR.mult > Rank.SR.mult && Rank.UR.mult > Rank.SSSR.mult && Rank.SUR.mult > Rank.UR.mult);
    }

    @Test void followerPicksByTheMoment() {
        Active heal = Active.of("h", "Heal", "heals the owner a little bit", Arch.HEAL, 50, 100);
        Active nova = Active.of("n", "Nova", "a ring round the caster foes", Arch.NOVA, 50, 100).reach(4, 4).hurt(1, 6);
        Active dash = Active.of("d", "Dash", "dashes along the look at foes", Arch.DASH, 50, 100).reach(10, 1.5).hurt(1, 4);
        Active line = Active.of("l", "Line", "a beam along a line of foes", Arch.LINE, 50, 100).reach(12, 1.5).hurt(1, 4);
        List<Active> acts = List.of(heal, nova, dash, line);
        int[] ready = {0, 0, 0, 0};
        assertEquals(0, KitRules.pick(acts, ready, 6, 1, 0.3f, 0), "a hurt owner is healed first");
        assertEquals(1, KitRules.pick(acts, ready, 2, 3, 1.0f, 0), "foes at its feet: nova");
        assertEquals(2, KitRules.pick(acts, ready, 12, 1, 1.0f, 0), "a gap to close: dash");
        assertEquals(3, KitRules.pick(acts, ready, 6, 1, 1.0f, 0), "otherwise strike along the line");
        assertEquals(-1, KitRules.pick(acts, ready, 6, 1, 0.3f, 10), "the global gap holds");
        assertEquals(-1, KitRules.pick(acts, new int[]{40, 40, 40, 40}, 6, 1, 0.3f, 0), "all on cooldown");
        assertEquals(-1, KitRules.pick(acts, ready, 40, 1, 1.0f, 0), "nothing in reach");
        assertEquals(0, KitRules.pick(List.of(Active.of("s", "Short", "a dash of only six blocks", Arch.DASH, 50, 100).reach(6, 1.5).hurt(1, 4)), new int[]{0}, 5, 1, 1.0f, 0), "a short dash closes a short gap");
    }

    @Test void everyRowHasItsIcon() throws Exception {
        for (Row r : KitCatalog.rows()) {
            var img = ImageIO.read(new File("src/main/resources/assets/anime_multiverse/textures/skill/" + r.id() + ".png"));
            assertNotNull(img, r.id());
            assertEquals(32, img.getWidth(), r.id());
            assertEquals(32, img.getHeight(), r.id());
        }
    }

    @Test
    void aPlayersEffectFollowsTheLookAndStaysAboveTheFloor() {
        assertEquals(0.0, KitRules.aimSlope(0, 1, 1.62, 3, false), 1e-9);            // level look at a near wall: flat, however near
        assertEquals(0.0, KitRules.aimSlope(-0.2, 0.98, 0, 8, false), 1e-9);         // looking down at level ground: along it
        assertEquals(-0.5, KitRules.aimSlope(-0.6, 0.8, -4, 8, false), 1e-9);        // down a slope: to the point
        assertEquals(0.75, KitRules.aimSlope(0.6, 0.8, 9, 8, false), 1e-9);
        assertEquals(0.375, KitRules.aimSlope(0.6, 0.8, 9, 8, true), 1e-9);          // a dash climbs no steeper than the caster is thrown
        assertEquals(1.0, KitRules.aimSlope(1, 0, 9, 0, false), 1e-9);
    }
}
