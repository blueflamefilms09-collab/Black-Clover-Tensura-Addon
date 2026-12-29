package com.newuniverse.nusmp.grimoire;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** {@code visual.spellPages}: the pictures of the spells, the name on the page, the turning from one spell to the next, and which vertices belong to which page. */
class SpellPageTest {
    private static final Path DIR = Path.of("src/main/resources/assets/anime_multiverse/textures/grimoire_pages"), SRC = Path.of("src/main/java/com/newuniverse/nusmp");

    private static BufferedImage image(Path p) throws Exception { return ImageIO.read(p.toFile()); }

    private static byte[] levels(Path p) throws Exception {
        BufferedImage in = image(p);
        byte[] out = new byte[in.getWidth() * in.getHeight()];
        for (int i = 0; i < out.length; i++) out[i] = SpellPage.level(in.getRGB(i % in.getWidth(), i / in.getWidth()) & 255);
        return out;
    }

    private static SpellPage.Letters letters() throws Exception {
        BufferedImage in = image(DIR.resolve("letters.png"));
        byte[] grey = new byte[in.getWidth() * in.getHeight()];
        for (int i = 0; i < grey.length; i++) grey[i] = (byte) in.getRaster().getSample(i % in.getWidth(), i / in.getWidth(), 0);
        return new SpellPage.Letters(grey, in.getWidth(), Files.readAllLines(DIR.resolve("letters.txt")));
    }

    private static List<Path> pictures() throws Exception {
        try (var all = Files.walk(DIR)) { return all.filter(p -> p.getNameCount() == DIR.getNameCount() + 2 && p.toString().endsWith(".png") && !p.getParent().endsWith("blank") && !p.getParent().endsWith("sign")).sorted().toList(); }
    }

    @Test
    void everyPictureBelongsToASpellAndIsOneOfAKind() throws Exception {
        StringBuilder src = new StringBuilder();
        try (var all = Files.walk(SRC)) { for (Path p : all.filter(p -> p.toString().endsWith(".java")).toList()) src.append(Files.readString(p)); }
        List<Path> pictures = pictures();
        assertTrue(pictures.size() >= 80, "pictures: " + pictures.size());
        long bytes = 0;
        var seen = new java.util.HashMap<String, Path>();
        for (Path p : pictures) {
            String id = p.getFileName().toString().replace(".png", ""), magic = p.getParent().getFileName().toString();
            assertTrue(src.indexOf("\"" + id + "\"") >= 0, "no spell is called " + id);
            assertTrue(Files.exists(DIR.resolve("blank/" + magic + ".png")), magic + " has no empty pages");
            byte[] a = levels(p);
            int n = (int) Math.round(Math.sqrt(a.length)), ink = 0;
            assertEquals(a.length, n * n, p + " is a square");
            assertTrue(n <= SpellPage.W / 2 - 60, p + " fits its page");
            for (byte v : a) if (v != 0 && v != SpellPage.WIPE) ink++;
            assertTrue(ink > a.length / 12, p + " is nearly empty: " + ink);
            Path twin = seen.put(java.util.Arrays.toString(a), p);
            assertNull(twin, p + " is the same picture as " + twin);
            bytes += Files.size(p);
        }
        assertTrue(bytes / pictures.size() < 12_000, "bytes a picture: " + bytes / pictures.size());
    }

    @Test
    void theNameIsOnThePageAndADevilsBookCannotBeRead() throws Exception {
        SpellPage.Letters hand = letters();
        byte[] blank = levels(DIR.resolve("blank/flame.png")), pic = levels(DIR.resolve("flame/leo_rugiens.png"));
        assertEquals(SpellPage.W * SpellPage.H, blank.length);
        byte[] a = SpellPage.compose(blank, pic, hand, "Leo Rugiens", false), b = SpellPage.compose(blank, pic, hand, "Sol Linea", false), c = SpellPage.compose(blank, pic, hand, "Leo Rugiens", true);
        assertFalse(java.util.Arrays.equals(a, b)); assertFalse(java.util.Arrays.equals(a, c));
        for (int i = 0; i < SpellPage.devil("Leo Rugiens").length(); i++) { char s = SpellPage.devil("Leo Rugiens").charAt(i); assertTrue(s == ' ' || s >= 0xE000 && hand.knows(s)); }
        assertEquals(1, SpellPage.lines("Torrent", hand).length);
        String longest = "True Flame Magic: Crimson Eruption";
        assertEquals(longest, String.join(" ", SpellPage.lines(longest, hand)));
        for (byte[] p : List.of(a, c, SpellPage.compose(blank, pic, hand, longest, false)))                  // the name keeps clear of the frame at both sides
            for (int y = 24; y < 140; y++) for (int x : new int[]{SpellPage.W / 2 + 30, SpellPage.W - 30}) assertNotEquals(1, p[y * SpellPage.W + x], x + ", " + y);
        BookLook look = BookLook.resolve("THREE_LEAF", "FLAME", null, 0, "");
        int[] px = CloverPainter.pages(a, look, CloverDesign.of(look), BookMake.NONE);
        assertEquals(SpellPage.W * SpellPage.H, px.length);
        for (int p : px) assertEquals(0xFF, p >>> 24, "paper everywhere");
    }

    @Test
    void theHandKnowsEveryNameOfAMainMagic() throws Exception {
        SpellPage.Letters hand = letters();
        for (String f : List.of("FireBook", "WaterBook", "DarkBook", "WindBook", "AntiMagicBook")) {
            Matcher m = Pattern.compile("new BookPage\\(\"[a-z_0-9]+\", *\"([^\"]+)\"").matcher(Files.readString(SRC.resolve("book/" + f + ".java")));
            while (m.find()) for (char c : m.group(1).toCharArray()) assertTrue(hand.knows(c), f + ": " + m.group(1) + " needs '" + c + "'");
        }
    }

    @Test
    void theOldSpellGoesWithTheFirstLeafAndTheNewOneComesWithTheLast() {
        for (boolean back : new boolean[]{false, true}) {
            CloverLeaves l = new CloverLeaves();
            l.turn(100, CloverPose.FIRST_LEAVES, false, "one");
            l.at(100, 0, 0);
            l.at(160, 0, 0);
            assertEquals("one", l.left); assertEquals("one", l.right);
            l.turn(200, CloverPose.SPELL_LEAVES, back, "two");
            l.at(200, 0, 0);
            String under = back ? l.left : l.right, over = back ? l.right : l.left;
            assertEquals("", under, "another page of the book lies under the first leaf"); assertEquals("one", over, "the other side waits for the leaves");
            assertTrue(List.of(back ? l.rear : l.front).contains("one"), "the old spell goes over with the leaf");
            l.at(206, 0, 0);
            assertEquals("two", back ? l.left : l.right, "the last leaf has lifted from the new spell");
            assertEquals("one", back ? l.right : l.left);
            assertTrue(List.of(back ? l.front : l.rear).contains("two"), "and carries its other page");
            l.at(230, 0, 0);
            assertEquals("two", l.left); assertEquals("two", l.right);
        }
    }

    @Test
    void howeverFastSomeoneScrollsTheBookEndsAtTheLastSpell() {
        var random = new java.util.Random(5);
        for (int run = 0; run < 500; run++) {
            CloverLeaves l = new CloverLeaves();
            long now = 1000;
            String last = "";
            for (int i = 0; i < 12; i++) {
                l.turn(now, 1 + random.nextInt(CloverPose.MAX_LEAVES), random.nextInt(4) == 0, last = "s" + i);
                if (random.nextBoolean()) l.at(now, .5f, 0);
                now += random.nextInt(9);
            }
            l.at(now + 40, 0, 0);
            assertEquals(last, l.left, "run " + run); assertEquals(last, l.right, "run " + run);
        }
    }

    @Test
    void everyQuadLiesOnOnePageOrOnNone() {
        CloverMesh mesh = CloverMesh.get();
        CloverDraw draw = new CloverDraw();
        assertTrue(mesh.bodies().size() > 5);
        for (String body : mesh.bodies().keySet()) {
            int[] n = new int[3], at = {0, 0};
            CloverDraw.Sink sink = (layer, x, y, z, u, v, nx, ny, nz, alpha) -> {
                int side = CloverPainter.side(u, v);
                if (at[0]++ % 4 == 0) at[1] = side;
                assertEquals(at[1], side, body + ": a quad on two pages");
                n[side]++;
                if (side > 0) {
                    float pu = CloverPainter.pageU(u), pv = CloverPainter.pageV(v);
                    assertTrue(pu >= (side - 1) * .5f && pu <= side * .5f && pv >= 0 && pv <= 1, pu + ", " + pv);
                }
            };
            draw.book(sink, mesh, new CloverDraw.Front(body, "THREE_LEAF"), 1);
            assertTrue(n[1] > 0 && n[2] > 0, "both pages are on the open book");
            draw.leaf(sink, mesh.body(body), 1, .4f);
        }
    }

    @Test
    void theOldPagesAreOneSettingAway() throws Exception {
        assertTrue(Files.readString(SRC.resolve("grimoire/GrimoireRevampConfig.java")).contains("define(\"spellPages\", true)"));
        String books = Files.readString(SRC.resolve("client/grimoire/CloverBooks.java"));
        assertTrue(books.contains("!GrimoireRevampConfig.spellPages()) return b.solid"));
        assertTrue(books.contains("SPELLS = 16"), "at most 16 pictures of 2 MB");
    }
}
