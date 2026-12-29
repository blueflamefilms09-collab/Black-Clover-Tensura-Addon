package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaiyanTreeTest {
    @Test
    void theTreeIsTheApprovedOne() {
        assertEquals(13, SaiyanTree.ALL.size());
        assertEquals(13, SaiyanTree.ALL.stream().map(SaiyanTree.Node::id).distinct().count());
        assertEquals(3, SaiyanTree.next("super_saiyan_blood").size());
        assertEquals(2, SaiyanTree.next("divine_saiyan").size());
        assertEquals("half_saiyan", SaiyanTree.next("human").get(0).id());
        for (SaiyanTree.Node n : SaiyanTree.ALL) {
            assertEquals(n.deed() == null, n.need() == 0, n.id());
            if (SaiyanTree.next(n.id()).isEmpty()) assertTrue(n.awaken() && n.ep() == 2_000_000, n.id() + " is a last step");
            SaiyanTree.Node p = SaiyanTree.of(n.parent());
            if (p != null) assertTrue(n.ep() > p.ep() && n.health() > p.health() && n.attack() > p.attack(), n.id() + " is above its parent");
        }
        assertTrue(SaiyanTree.isSaiyanRace("anime_multiverse:beast_saiyan"));
        assertFalse(SaiyanTree.isSaiyanRace("tensura:human"));
        assertFalse(SaiyanTree.isSaiyanRace("anime_multiverse:black_cat_beastkin"));
    }

    @Test
    void everyStepHasItsWordsInTheLanguageFile() throws IOException {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        for (SaiyanTree.Node n : SaiyanTree.ALL) assertTrue(lang.contains("\"anime_multiverse.race." + n.id() + "\"") && lang.contains("\"anime_multiverse.race." + n.id() + ".description\""), n.id());
        for (SaiyanTree.Deed d : SaiyanTree.Deed.values()) assertTrue(lang.contains("\"" + d.lang() + "\""), d.name());
    }
    @Test
    void oldStagesLandOnTreeSteps() {
        for (int stage = SaiyanRaceRules.PRIMAL; stage <= SaiyanRaceRules.AUTONOMOUS; stage++) assertTrue(SaiyanTree.of(SaiyanTree.carried(stage)) != null, "stage " + stage);
        assertTrue(SaiyanTree.carried(SaiyanRaceRules.SAIYAN) == null && SaiyanTree.carried(SaiyanRaceRules.NONE) == null);
    }

    @Test
    void everyStepHasOneMove() {
        for (var n : SaiyanTree.ALL) assertTrue(SaiyanMoves.ALL.stream().filter(m -> m.step().equals(n.id())).count() == 1, n.id());
        assertTrue(SaiyanMoves.ALL.size() == SaiyanTree.ALL.size() && SaiyanMoves.ALL.stream().map(SaiyanMoves.Move::id).distinct().count() == SaiyanMoves.ALL.size());
        assertTrue(SaiyanMoves.opens("primal_king", "dragon") && SaiyanMoves.opens("primal_king", "kame") && !SaiyanMoves.opens("primal_king", "bind") && !SaiyanMoves.opens("saiyan", "kame"));
    }

    @Test
    void tailsGoWithEvolutionAndEveryTailStepHasAModel() {
        var steps = new SaiyanTreeConfig().tailSteps;
        assertTrue(SaiyanTail.tail("saiyan", false, steps) == 1 && SaiyanTail.tail("saiyan", true, steps) == 0 && SaiyanTail.tail("legendary_saiyan", false, steps) == 0);
        for (String s : steps) assertTrue(SaiyanTree.of(s) != null && java.nio.file.Files.exists(java.nio.file.Path.of("src/main/resources/assets/anime_multiverse/saiyan_tail/" + s + ".geo.json")), s);
    }

    @Test
    void aWishMovesOnlyWithinATier() {
        assertTrue(SaiyanTree.switchTarget("primal_saiyan", "i wish to become a divine saiyan").id().equals("divine_saiyan"));
        assertTrue(SaiyanTree.switchTarget("primal_king", "give me ultra ego").id().equals("ultra_ego_saiyan"));
        assertTrue(SaiyanTree.switchTarget("legendary_saiyan", "hidden_potential_saiyan").id().equals("hidden_potential_saiyan"));
        assertTrue(SaiyanTree.switchTarget("primal_saiyan", "primal king") == null && SaiyanTree.switchTarget("saiyan", "half saiyan") == null && SaiyanTree.switchTarget("primal_saiyan", "make me a saiyan") == null);
    }

    @Test
    void aPathCanBeNamedWithoutTheWordSaiyan() {
        for (String yes : java.util.List.of("Make me a primal king", "turn me into a beast", "i want to be ultra ego", "become the true legendary")) assertTrue(SaiyanTree.namesPath(yes), yes);
        for (String no : java.util.List.of("make me a beast tamer", "teach me ultra instinct sign", "give me the beast", "make me strong", "")) assertTrue(!SaiyanTree.namesPath(no), no);
        assertTrue(SaiyanTree.paths("primal_king").size() == 4 && SaiyanTree.paths("elite_saiyan").isEmpty());
    }

    @Test
    void theWishWordsReachTheSaiyanWish() {
        for (var n : SaiyanTree.ALL)
            if (n.tier() >= 4)
                assertTrue(com.newuniverse.nusmp.dragonballs.WishRules.match(com.newuniverse.nusmp.dragonballs.BallSet.EARTH, "i wish to become a " + n.name().toLowerCase() + " saiyan", false).kind()
                        == com.newuniverse.nusmp.dragonballs.WishRules.Kind.SAIYAN, n.id());
    }

    @Test
    void formsFollowTheBranch() {
        var ids = SaiyanForms.ALL.stream().map(SaiyanForms.Form::id).collect(java.util.stream.Collectors.toSet());
        for (var n : SaiyanTree.ALL) assertTrue(ids.containsAll(SaiyanTree.forms(n.id())), n.id());
        assertTrue(SaiyanTree.forms("ultra_ego_saiyan").contains("super_saiyan_blue"));
        assertTrue(!SaiyanTree.forms("primal_king").contains("super_saiyan_blue"));
        var elite = SaiyanTree.forms("elite_saiyan");
        assertTrue(SaiyanTree.unlocks(elite, "super_saiyan", false, false));
        assertTrue(!SaiyanTree.unlocks(elite, "super_saiyan_4", false, true));
        assertTrue(SaiyanTree.unlocks(elite, "super_saiyan_4", true, true));                  // Son Goku keeps the old way
        assertTrue(SaiyanTree.unlocks(java.util.Set.of(), "super_saiyan", false, true));      // no branch: the old way
    }

    @Test
    void raceSkillsChangeDamage() {
        var none = java.util.Set.<String>of();
        assertEquals(1.0, SaiyanTraits.dealt(none, 0.1, true, true, 9999), 1e-9);
        assertEquals(1.0, SaiyanTraits.taken(none, 0.1), 1e-9);
        assertEquals(1.30, SaiyanTraits.dealt(java.util.Set.of("endless_power"), 1, false, false, 100_000), 1e-9);
        assertEquals(1.60, SaiyanTraits.dealt(java.util.Set.of("endless_power", "no_limit"), 1, false, false, 100_000), 1e-9);
        assertEquals(0.75, SaiyanTraits.taken(java.util.Set.of("untapped_reserve"), 0.4), 1e-9);
    }

    @Test
    void onlyAHumanTakesTheBlood() {
        assertEquals(SaiyanTree.Entry.OK, SaiyanTree.entry(false, true, true, "tensura:human"));
        assertEquals(SaiyanTree.Entry.NOT_HUMAN, SaiyanTree.entry(false, true, true, "tensura:goblin"));
        assertEquals(SaiyanTree.Entry.NOT_HUMAN, SaiyanTree.entry(false, true, true, null));
        assertEquals(SaiyanTree.Entry.ALREADY, SaiyanTree.entry(true, true, true, "tensura:human"));
        assertEquals(SaiyanTree.Entry.OK, SaiyanTree.entry(false, false, true, "tensura:goblin"));          // the old behaviour
        assertEquals(SaiyanTree.Entry.OK, SaiyanTree.entry(false, true, false, "tensura:goblin"));          // no race link: the Saiyan is a flag
    }
}
