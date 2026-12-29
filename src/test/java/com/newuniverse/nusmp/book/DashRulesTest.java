package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why: a dash looked only at its landing place, so it went through walls and hurt who stood behind them; and each repaired spell of {@code SpellFixes} must stay repaired. */
class DashRulesTest {
    /** Blocked between from and to, up to the given height over the feet. */
    private static DashRules.Free wall(double from, double to, double high) { return (d, lift) -> d < from || d > to || lift >= high; }

    @Test void aWallEndsTheDash() {
        assertArrayEquals(new double[]{3.5, 0}, DashRules.reach(9, 1, wall(4, 4.5, 3)));
        assertArrayEquals(new double[]{9, 0}, DashRules.landing(9, 1, wall(4, 4.5, 3)), "the old rule went through it");
        assertNull(DashRules.reach(9, 1, wall(1, 1.5, 3)), "no room: the page fails and costs nothing");
    }

    @Test void aSingleBlockDoesNot() {
        assertArrayEquals(new double[]{9, 0}, DashRules.reach(9, 1, wall(4, 4.5, 1)));
        assertArrayEquals(new double[]{9, 1}, DashRules.reach(9, 1, wall(4, 99, 1)), "up a step");
        assertArrayEquals(new double[]{3.5, 0}, DashRules.reach(9, 1, wall(4, 4.5, 1.5)), "a fence is a wall");
    }

    @Test void theWholeWayInFreeAir() {
        assertArrayEquals(new double[]{9.7, 0}, DashRules.reach(9.7, 1, (d, l) -> true));
        assertArrayEquals(new double[]{0.3, 0}, DashRules.reach(0.3, 0.1, (d, l) -> true));
    }

    private static String read(String f) throws Exception { return Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/book/" + f)); }

    @Test void everyDashAsksTheSharedRule() throws Exception {
        for (String f : new String[]{"ElementBook", "CharacterArtsBulls", "CanonSpells", "DemonFireArts", "GlassArts", "CharacterArts", "CurseArts", "LightningBook", "LightningArts", "ButohArts", "SoulCorpseBook"})
            assertTrue(read(f + ".java").contains("SpellFixes.dashEnd(p, "), f);
    }

    @Test void theRepairedSpells() throws Exception {
        assertTrue(read("WikiBooks.java").contains("case PULL -> (t, p) -> displace(t, p, SpellFixes.on() ? -1 : 1);"));
        assertTrue(read("ElementBooks.java").contains("cone(13, 4, SpellFixes.on() ? 0.5 : 1.0, VfxShape.WIND_SLASH"), "Feral Claws: 60 degrees to each side");
        assertTrue(read("BarrierArts.java").contains("if (skip(t) && SpellFixes.on()) continue;"));
        String dice = read("DiceBook.java");
        assertTrue(dice.indexOf("bonus[0] < 0 && SpellFixes.on()") < dice.indexOf("roll = d20(p), total = roll + mod + bonus[0]") && dice.contains("bonus[0] < 0 && SpellFixes.on()"), "checked before the next die is rolled");
        assertFalse(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json")).contains("a stub spell of"), "a page text that says nothing");
    }
}
