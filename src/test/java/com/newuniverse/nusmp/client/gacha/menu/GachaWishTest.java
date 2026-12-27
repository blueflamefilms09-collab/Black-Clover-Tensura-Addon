package com.newuniverse.nusmp.client.gacha.menu;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The show after a roll and the numbers of the new Gacha menu. */
class GachaWishTest {
    private static GachaWish.Win win(int rarity, boolean plain) { return new GachaWish.Win(rarity, -1, 3, "x", "", null, 1, plain); }

    /** Runs a show without a click and returns every sound it asked for. */
    private static List<String> run(GachaWish w, double seconds) { List<String> l = new ArrayList<>(); for (double t = 0; t < seconds; t += .05) for (GachaWish.Cue c : w.tick(t)) l.add(c.name()); return l; }

    @Test void onlyBasicMinecraftItemsSkipTheShow() {
        GachaWish w = new GachaWish(List.of(win(0, true), win(6, false), win(1, true), win(4, false)), false, 0);
        assertEquals(2, w.grand.size()); assertEquals(6, w.best);
        List<String> s = run(w, 60);
        assertTrue(w.over()); assertEquals(1, s.stream().filter("win_ur"::equals).count()); assertEquals(1, s.stream().filter("win_ssr"::equals).count()); assertFalse(s.contains("win_low"));
        GachaWish plain = new GachaWish(List.of(win(0, true), win(1, true)), false, 0);
        s = run(plain, 3);
        assertTrue(plain.over()); assertEquals(List.of("spin", "win_low"), s);
    }

    @Test void theStarEndsInTheBestColour() {
        assertArrayEquals(new int[]{3, 4, 5, 6}, GachaWish.ladder(6)); assertArrayEquals(new int[]{2}, GachaWish.ladder(2));
        for (int best = 0; best < 9; best++) { int[] l = GachaWish.ladder(best); assertEquals(best, l[GachaWish.rung(best, .81f)]); assertEquals(best, l[GachaWish.rung(best, 1)]); }
    }

    @Test void clickSkipAndReducedMotion() {
        GachaWish w = new GachaWish(List.of(win(3, false), win(5, false)), false, 0);
        w.click(.1); assertEquals(GachaWish.Step.FALL, w.step()); w.click(.2); assertEquals(0, w.index()); w.click(.3); assertEquals(1, w.index()); w.click(.4); assertTrue(w.over()); w.click(.5); assertTrue(w.over());
        w = new GachaWish(List.of(win(3, false), win(8, false)), false, 0); w.skip(.2); assertTrue(w.over()); assertEquals("win_ex", w.tick(.2).get(0).name());
        assertTrue(new GachaWish(List.of(win(3, false)), true, 0).over());
    }

    @Test void numbersAndButtons() {
        assertEquals("18,400", GachaModel.num(18400)); assertEquals("0", GachaModel.num(-5)); assertEquals("1.25M", GachaModel.num(1_250_000)); assertEquals("3B", GachaModel.num(3e9)); assertEquals("120T", GachaModel.num(1.2e14)); assertEquals("1:05", GachaModel.time(65));
        GachaModel m = new GachaModel(); m.rolls = 5; m.cost1 = 10; m.cost10 = 100; m.mana = 50;
        assertNull(m.blocked(1)); assertEquals("Only 5 left today", m.blocked(10)); m.rolls = 20; assertEquals("Not enough magicule", m.blocked(10)); m.free = true; assertNull(m.blocked(10)); m.cooldown = 9; assertEquals("Ready in 9 s", m.blocked(1)); m.rolls = 0; assertEquals("No rolls left today", m.blocked(1));
    }

    @Test void everySoundAndLetterIsThere() throws Exception {
        Path a = Path.of("src/main/resources/assets/anime_multiverse"); String json = Files.readString(a.resolve("sounds.json")), reg = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/sound/NUSounds.java"));
        List<String> all = new ArrayList<>(List.of("tab", "open", "spin", "star", "step", "land", "flip", "menu_music")); for (int r = 0; r < 9; r++) all.add(GachaWish.win(r).name());
        for (String n : all) { assertTrue(json.contains("\"gacha." + n + "\""), n); assertTrue(reg.contains("\"" + n + "\""), n); }
        assertTrue(GachaInk.known(GachaInk.tidy("Sorrow’s Edge – 10%"))); assertFalse(GachaInk.known("剣"));
        for (int i = 0; i < GachaMenuAtlas.FONT.length; i++) assertEquals(GachaMenuAtlas.FONT_CHARS[i].length() * 9, GachaMenuAtlas.FONT[i].length);
    }
}
