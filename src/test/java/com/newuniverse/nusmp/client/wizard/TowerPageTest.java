package com.newuniverse.nusmp.client.wizard;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.wizard.MagicShelves.Shelf;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The choice screen without a game: no text runs into another or off the page (in English and in a language that is 40 % longer), every magic can be reached with the keys, and nothing binds without the last question. */
class TowerPageTest {
    private record Box(String text, int x, int y, int w, int h) {
        boolean hits(Box o) { return x < o.x + o.w && o.x < x + w && y < o.y + o.h && o.y < y + h; }
    }

    /** Writes down what is drawn. A letter is half as wide as it is high, about what the menu font has. */
    private static class Notes implements TowerCanvas {
        final double longer;
        final List<Box> texts = new ArrayList<>();
        final Set<MagicType> books = EnumSet.noneOf(MagicType.class);
        int quads;

        Notes(double longer) { this.longer = longer; }

        @Override public void fill(int x1, int y1, int x2, int y2, int argb) { quads++; }
        @Override public void plate(int x, int y, int w, int h, int cut, int fill, int line) { quads += 6 * cut + 5; }
        @Override public void gem(int cx, int cy, int r, int rgb) { quads += 2 * r + 1; }
        @Override public void part(Part p, int x, int y, int w, int h, boolean mirror, int argb) { quads++; }
        @Override public void corner(int x, int y, boolean right, boolean bottom) { quads++; }
        @Override public void icon(String name, int x, int y, int size) { quads++; }
        @Override public void book(GrimoireCover cover, MagicType magic, float cx, float cy, float h) { quads += 110; books.add(magic); }
        @Override public int width(String s, float size) { return (int) Math.ceil(s.length() * size * 5.5 * longer); }
        @Override public void lift() { texts.clear(); }                                   // what lies under the last question is covered
        @Override public void text(String s, int x, int y, float size, int rgb) {
            quads += s.length();
            texts.add(new Box(s, x, y, width(s, size), Math.round(size * 11)));
        }
    }

    private static final class Host implements TowerPage.Host {
        final JsonObject lang;
        Road taken;
        MagicType wish;
        boolean closed;

        Host() throws IOException { lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"))).getAsJsonObject(); }

        @Override public String word(String key) {
            assertTrue(lang.has("anime_multiverse.tower." + key), "no text for " + key);
            return lang.get("anime_multiverse.tower." + key).getAsString();
        }
        @Override public String about(MagicType m) { return "A grimoire that runs hot to the touch. Its pages throw exploding fire, spear a line of enemies and raise pillars of flame - and if a spirit has sworn to you, more."; }
        @Override public List<String> pages(MagicType m) { return List.of("Mereoleona's Brachium Barrage", "Sol Linea", "Soul Chain Tag Deathmatch"); }
        @Override public void take(Road road, MagicType magic) { taken = road; wish = magic; }
        @Override public void close() { closed = true; }
        @Override public void sound(boolean page) {}
    }

    private static List<Shelf> shelves() throws IOException {
        List<Shelf> out = new ArrayList<>();
        for (var e : JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/anime_multiverse/tower/magic_tabs.json"))).getAsJsonObject().getAsJsonArray("shelves")) {
            JsonObject o = e.getAsJsonObject();
            out.add(new Shelf(o.get("tab").getAsString(), o.has("group") ? o.get("group").getAsString() : "", o.getAsJsonArray("magics").asList().stream().map(m -> MagicType.valueOf(m.getAsString())).toList()));
        }
        return out;
    }

    private static Notes look(TowerPage page, double longer) {
        Notes n = new Notes(longer);
        page.draw(n, 1f);
        for (Box a : n.texts) {
            assertTrue(a.x >= 0 && a.y >= 0 && a.x + a.w <= TowerPage.W && a.y + a.h <= TowerPage.H, "off the page: " + a);
            for (Box b : n.texts) assertFalse(a != b && a.hits(b), a + " runs into " + b);
        }
        return n;
    }

    @Test
    void everyPageFits() throws IOException {
        int most = 0;
        for (double longer : new double[]{1, 1.4}) for (boolean gift : new boolean[]{true, false}) {
            for (int road = 0; road < 3; road++) {
                TowerPage page = new TowerPage(shelves(), gift, gift, new Host());
                for (int i = 0; i < 2; i++) page.key(GLFW.GLFW_KEY_LEFT, false);
                for (int i = 0; i < road; i++) page.key(GLFW.GLFW_KEY_RIGHT, false);
                most = Math.max(most, look(page, longer).quads);
            }
            for (int tab = 0; tab < 7; tab++) {
                TowerPage page = new TowerPage(shelves(), gift, gift, new Host());
                page.key(GLFW.GLFW_KEY_ENTER, false);
                for (int i = 0; i < tab; i++) page.key(GLFW.GLFW_KEY_TAB, false);
                for (int i = 0; i < 14; i++, page.wheel(-1)) most = Math.max(most, look(page, longer).quads);
                page.key(GLFW.GLFW_KEY_ENTER, false);
                most = Math.max(most, look(page, longer).quads);
                page.key(GLFW.GLFW_KEY_ESCAPE, false);
                page.type('q');
                page.type('q');
                look(page, longer);                                                       // nothing found
            }
        }
        System.out.println("[tower.choice] worst page: " + most + " quads a frame, " + 13 * 110 + " of them books");
        assertTrue(most < 3000, "too much to draw: " + most);
    }

    @Test
    void theKeysReachEveryMagicAndTheChosenOneIsInSight() throws IOException {
        TowerPage page = new TowerPage(shelves(), true, true, new Host());
        page.key(GLFW.GLFW_KEY_ENTER, false);
        for (Shelf ignored : shelves()) {
            for (int i = 0; i < 45; i++, page.key(GLFW.GLFW_KEY_RIGHT, false)) seen(page);
            for (int i = 0; i < 14; i++, page.key(GLFW.GLFW_KEY_UP, false)) seen(page);
            for (int i = 0; i < 14; i++, page.key(GLFW.GLFW_KEY_DOWN, false)) seen(page);
            page.key(GLFW.GLFW_KEY_TAB, false);
        }
        Set<MagicType> all = EnumSet.noneOf(MagicType.class);
        for (Shelf s : shelves()) all.addAll(s.magics());
        assertEquals(all, reached);
    }

    private final Set<MagicType> reached = EnumSet.noneOf(MagicType.class);

    /** The picked book is drawn twice: big on the right page, and on the shelf with its name in the title colour. */
    private void seen(TowerPage page) {
        List<MagicType> drawn = new ArrayList<>();
        Notes n = new Notes(1) { @Override public void book(GrimoireCover c, MagicType m, float x, float y, float h) { drawn.add(m); } };
        page.draw(n, 0f);
        MagicType big = drawn.getLast();
        assertEquals(2, drawn.stream().filter(m -> m == big).count(), big + " is not in sight on its shelf");
        reached.add(big);
    }

    @Test
    void nothingBindsWithoutTheLastQuestion() throws IOException {
        Host host = new Host();
        TowerPage page = new TowerPage(shelves(), true, true, host);
        page.key(GLFW.GLFW_KEY_ENTER, false);
        for (char c : "song".toCharArray()) page.type(c);
        page.key(GLFW.GLFW_KEY_ENTER, false);
        assertNull(host.taken);
        page.type('x');                                                                   // typing under the question changes nothing
        page.key(GLFW.GLFW_KEY_ESCAPE, false);
        assertNull(host.taken);
        page.key(GLFW.GLFW_KEY_ENTER, false);
        page.key(GLFW.GLFW_KEY_ENTER, false);
        assertEquals(Road.CHOSEN, host.taken);
        assertEquals(MagicType.SONG, host.wish);
    }

    @Test
    void theOtherRoadsTakeNoMagicAndEscapeOnlyCloses() throws IOException {
        for (int key : new int[]{GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT}) {
            Host host = new Host();
            TowerPage page = new TowerPage(shelves(), true, true, host);
            page.key(key, false);
            page.key(GLFW.GLFW_KEY_ENTER, false);
            assertEquals(key == GLFW.GLFW_KEY_LEFT ? Road.FULL : Road.FATE, host.taken);
            assertNull(host.wish);
        }
        Host host = new Host();
        new TowerPage(shelves(), true, true, host).key(GLFW.GLFW_KEY_ESCAPE, false);
        assertTrue(host.closed);
        assertNull(host.taken);
    }

    @Test
    void theMouseLightsARoadAndClicksIt() throws IOException {
        Host host = new Host();
        TowerPage page = new TowerPage(shelves(), true, true, host);
        look(page, 1);
        page.mouse(232 + 2 * 408, 590);
        look(page, 1);
        page.click(232 + 2 * 408, 590);
        assertEquals(Road.FATE, host.taken);
    }

    /** 7.57.0: an admin can leave one, two or three roads open, in any mix: only those are there, nothing overlaps, and the keys reach every one of them. */
    @Test
    void onlyTheOpenRoadsAreShown() throws IOException {
        for (int mask = 1; mask < 8; mask++) for (double longer : new double[]{1, 1.4}) {
            List<Road> open = com.newuniverse.nusmp.wizard.TowerChoice.open(mask);
            assertEquals(Integer.bitCount(mask), open.size());
            Host host = new Host();
            TowerPage page = new TowerPage(shelves(), true, true, open, host);
            assertEquals(open.size(), look(page, longer).books.size());
            for (int i = 0; i < 3; i++) page.key(GLFW.GLFW_KEY_LEFT, false);
            for (Road r : open) {
                host.taken = null;
                page.key(GLFW.GLFW_KEY_ENTER, false);
                if (r == Road.CHOSEN) { look(page, longer); page.key(GLFW.GLFW_KEY_ESCAPE, false); assertNull(host.taken); } else assertEquals(r, host.taken);
                page.key(GLFW.GLFW_KEY_RIGHT, false);
            }
        }
        assertEquals(List.of(Road.FULL), com.newuniverse.nusmp.wizard.TowerChoice.open(com.newuniverse.nusmp.wizard.TowerChoice.mask(false, false, false)), "never no road at all");
        assertEquals(3, com.newuniverse.nusmp.wizard.TowerChoice.open(0).size(), "an older server sends no mask");
    }
}
