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
