package com.newuniverse.nusmp.grimoire;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** The clover grimoires: every magic and every cover has its book, the books differ, the motion begins and ends where the item is, and the cost stays in its budget. */
class CloverGrimoireTest {
    private static final Path SRC = Path.of("src/main/java/com/newuniverse/nusmp"), SHEETS = Path.of("src/main/resources/assets/anime_multiverse/textures/grimoire_clover");

    private static List<String> names(String file) throws Exception {
        String s = Files.readString(SRC.resolve(file));
        s = s.substring(s.indexOf('{', s.indexOf("enum ")));
        Matcher m = Pattern.compile("(?m)^    ([A-Z][A-Z_0-9]+)\\(").matcher(s);
        List<String> out = new ArrayList<>();
        while (m.find()) if (!com.newuniverse.nusmp.core.magic.profile.MagicKeys.isRemoved(m.group(1))) out.add(m.group(1));
        return out;
    }

    /** A sheet at the size of the regions; the fine ones are halved as the mod does it for the books beyond the first. */
    private static byte[] sheet(String name) throws Exception {
        byte[] s = fine(name);
        return CloverPainter.scale(s) == 2 ? CloverPainter.half(s) : s;
    }

    private static byte[] fine(String name) throws Exception {
        BufferedImage im = ImageIO.read((name.startsWith("old/") ? Path.of(SHEETS.toString().replace("main", "classic")) : SHEETS).resolve(name + ".png").toFile());
        int k = name.startsWith("old/") ? 1 : 2, w = CloverPainter.W * k;
        assertEquals(w, im.getWidth(), name);
        assertEquals(CloverPainter.H * k, im.getHeight(), name);
        byte[] out = new byte[w * im.getHeight()];
        for (int i = 0; i < out.length; i++) {
            int v = im.getRaster().getSample(i % w, i / w, 0);
            out[i] = CloverPainter.level(v);
            assertEquals(v, List.of(0, 85, 170, 255, 30, 60, 115).get(out[i]), name + " has a level that is none of the seven");
        }
        return out;
    }

    @Test
    void everyMagicHasItsOwnBook() throws Exception {
        List<String> magics = names("blackclover/MagicType.java");
        assertTrue(magics.size() >= 101, "found " + magics.size());
        Set<Integer> seen = new HashSet<>();
        for (String m : magics) {
            CloverDesign d = CloverDesign.ofMagic(m);
            assertNotNull(d, m + " has no design (tools/blender/grimoire_designs.py)");
            assertNotNull(CloverMesh.get().body(d.body()), m + ": no body " + d.body());
            assertTrue(seen.add(Arrays.hashCode(sheet(d.name()))), m + " looks like another magic");
        }
    }

    @Test
    void namedOwnersWhoShareAMagicDiffer() throws Exception {
        for (CloverDesign d : CloverDesign.all().values()) {
            sheet(d.name());
            if (d.name().startsWith("canon_")) assertNotNull(CanonBook.byId(d.name().substring(6)), d.name());
        }
        for (CanonBook b : CanonBook.values()) assertNotNull(CloverDesign.of(BookLook.resolve(b.cover, b.magic, b.id(), 0)), b.id());
        assertNotEquals(CloverDesign.of(BookLook.resolve("THREE_LEAF", "FLAME", "fuegoleon", 0)), CloverDesign.of(BookLook.resolve("THREE_LEAF", "FLAME", "mereoleona", 0)));
    }

    @Test
    void everyCoverHasItsEmblemAndTheBudgetHolds() throws Exception {
        CloverMesh mesh = CloverMesh.get();
        int emblem = 0;
        for (String c : names("blackclover/GrimoireCover.java")) {
            int n = mesh.part("emblem." + c).length / CloverMesh.STRIDE;
            assertTrue(n > 0, c + " has no emblem");
            emblem = Math.max(emblem, n);
        }
        int[] count = {0};
        CloverDraw draw = new CloverDraw();
        for (String body : mesh.bodies().keySet()) {
            count[0] = 0;
            CloverDraw.Sink sink = (l, x, y, z, u, v, nx, ny, nz, a) -> { count[0]++; assertTrue(u >= 0 && u <= 1 && v >= 0 && v <= 1 && !Float.isNaN(x + y + z), body); };
            draw.book(sink, mesh, new CloverDraw.Front(body, "BLACK_MAGIC", 0, 0, 1, true), 1);
            draw.glow(sink, mesh, body, 1, 300, 120, -200, 2.4f, 1);
            for (int k = 0; k < CloverPose.MAX_LEAVES; k++) draw.leaf(sink, mesh.body(body), 1, .1f + k * .15f);
            draw.circle(sink, CloverDraw.Layer.HALO, mesh.body(body), 1, 18, .02f, 0, 1);
            draw.circle(sink, CloverDraw.Layer.LIGHT, mesh.body(body), 1, 13, .44f, 30, 1);
            draw.smoke(sink, mesh.body(body), 1, CloverDraw.PUFFS, 5, 100, 1, 1, false);
            draw.smoke(sink, mesh.body(body), 1, CloverDraw.PUFFS, 5, 100, 1, 1, true);
            for (int l = 0; l < 3; l++) for (int tone = 0; tone < CloverDraw.TONES; tone++) draw.brightStars(sink, l, CloverDraw.STARS, tone, 5, 100, 1, 1);
            draw.flash(sink, 5, 0, 1);
            assertTrue(count[0] / 4 + emblem - mesh.part("emblem.BLACK_MAGIC").length / CloverMesh.STRIDE <= CloverDraw.MAX_QUADS, body + ": " + count[0] / 4 + " quads");
        }
    }

    @Test
    void theAirStaysRoundTheBook() {
        CloverDraw draw = new CloverDraw();
        for (float k : new float[]{1, .6f}) {
            float[] mid = new float[2];
            int[] n = {0};
            CloverDraw.Sink sink = (l, x, y, z, u, v, nx, ny, nz, a) -> {
                mid[0] += x / 4; mid[1] += y / 4;
                if (++n[0] % 4 != 0) return;
                assertTrue(Math.abs(mid[0] - 8) >= 10.8f * k - .01f || Math.abs(mid[1] - 8) >= 7.99f, "something floats over the book: " + mid[0] + ", " + mid[1]);
                mid[0] = mid[1] = 0;
            };
            for (int t = 0; t < 2000; t += 13) {
                draw.smoke(sink, CloverMesh.get().body("bound"), 1, CloverDraw.PUFFS, 5, t, k, 1, false);
                draw.smoke(sink, CloverMesh.get().body("bound"), 1, CloverDraw.PUFFS, 5, t, k, 1, true);
                for (int tone = 0; tone < CloverDraw.TONES; tone++) {
                    draw.stars(sink, CloverDraw.STARS, tone, 5, t, k, 1);
                    for (int l = 0; l < 3; l++) draw.brightStars(sink, l, CloverDraw.STARS, tone, 5, t, k, 1);
                }
            }
            assertTrue(n[0] > 1000);
        }
    }

    @Test
    void theOpenBookStartsWhereTheItemIs() {
        CloverMesh.Body b = CloverMesh.get().body("bound");
        CloverPose.Turn t = new CloverPose.Turn(), tmp = new CloverPose.Turn();
        for (int part = 0; part < 3; part++) {
            if (part == 2) CloverPose.spine(t, tmp, b, 0); else CloverPose.half(t, tmp, b, part == 0, 0);
            for (float[] p : new float[][]{{3, 9}, {12, 7}, {8, 8}}) {
                assertEquals(p[0], t.x(p[0], p[1]), .02, "part " + part);
                assertEquals(p[1], t.z(p[0], p[1]), .02, "part " + part);
            }
        }
        assertEquals(1, CloverPose.press(b, 0), 1e-4);
    }

    @Test
    void itOpensSmoothlyPagesToTheOwner() {
        assertEquals(0, CloverPose.opening(-5));
        assertEquals(0, CloverPose.opening(0), 1e-6);
        assertEquals(1, CloverPose.opening(CloverPose.SWING + CloverPose.SETTLE), 1e-4);
        float last = 0, most = 0;
        for (float a = 0; a < 40; a += .25f) {
            float o = CloverPose.opening(a);
            assertTrue(Math.abs(o - last) < .06f, "a jump at " + a);
            most = Math.max(most, last = o);
        }
        assertTrue(most > 1.02f && most < 1.2f, "it swings a touch too far: " + most);
        assertEquals(0, CloverPose.closing(1, CloverPose.CLOSE), 1e-6);
        CloverMesh.Body b = CloverMesh.get().body("bound");
        CloverPose.Turn front = CloverPose.half(new CloverPose.Turn(), new CloverPose.Turn(), b, true, 1), back = CloverPose.half(new CloverPose.Turn(), new CloverPose.Turn(), b, false, 1);
        assertTrue(front.x(13, 9.5f) > 12 && back.x(13, 6.5f) < 4, "the front board lies on the owner's left (+X), the back one on the right");
        assertTrue(front.z(13, 9.5f) < front.z(3, 9.5f), "the boards reach back towards the owner (-Z)");
    }

    @Test
    void aPageTurnsFromTheReadersRightToTheLeft() {
        CloverMesh.Body b = CloverMesh.get().body("bound");
        float[] p = new float[4 * (CloverPose.SEGMENTS + 1)];
        int edge = 2 * CloverPose.SEGMENTS;
        CloverPose.leaf(p, new CloverPose.Turn(), b, 1, .01f);
        assertTrue(p[edge] < 2, "starts on the right (-X): " + p[edge]);
        CloverPose.leaf(p, new CloverPose.Turn(), b, 1, .5f);
        assertTrue(p[edge + 1] < 3, "swings past the owner: " + p[edge + 1]);
        CloverPose.leaf(p, new CloverPose.Turn(), b, 1, .99f);
        assertTrue(p[edge] > 14, "lands on the left (+X): " + p[edge]);
        CloverPose.leaf(p, new CloverPose.Turn(), b, 0, .1f);
        CloverPose.Turn still = new CloverPose.Turn();
        assertTrue(p[edge + 1] > 8 - b.gap() - 1.5 && p[edge + 1] < 8 + b.gap() + 1.5, "a closing book presses it between its boards: " + p[edge + 1] + still.tx);
    }

    @Test
    void thePainterUsesTheBooksOwnColours() throws Exception {
        BookLook red = BookLook.resolve("THREE_LEAF", "FLAME", "fuegoleon", 0);
        CloverDesign d = CloverDesign.of(red);
        int[] px = CloverPainter.paint(sheet(d.name()), null, red, d, null);
        int c = px[20 * CloverPainter.W + 30];
        assertTrue((c >> 16 & 255) > 2 * (c & 255), "a red board: " + Integer.toHexString(c));
        for (int[] r : new int[][]{CloverPainter.FRONT, CloverPainter.BACK, CloverPainter.PAGE_L, CloverPainter.PAGE_R, CloverPainter.SPINE, CloverPainter.EDGE, CloverPainter.METAL, CloverPainter.EMBLEM, CloverPainter.PLAIN})
            for (int i = 0; i < r[2] * r[3]; i++) assertEquals(255, px[(r[1] + i / r[2]) * CloverPainter.W + r[0] + i % r[2]] >>> 24, "the book itself is solid: " + Arrays.toString(r));
        BookLook two = BookLook.resolve("THREE_LEAF", "FLAME", null, 0, "FLAME:WATER");
        CloverDesign a = CloverDesign.of(two), e = CloverDesign.second(two);
        assertEquals("flame", a.name());
        assertEquals("water", e.name());
        int[] f = CloverPainter.paint(sheet("flame"), sheet("water"), two, a, e);
        int leather = f[140 * CloverPainter.W + 22], border = f[30 * CloverPainter.W + 8];
        assertTrue((leather >> 16 & 255) > 2 * (leather & 255) && (border & 255) > (border >> 16 & 255), "red leather in a blue border: " + Integer.toHexString(leather) + " " + Integer.toHexString(border));
    }

    @Test
    void aSmallBookIsAMeanAndNotEveryFourthDot() throws Exception {
        BookLook look = BookLook.resolve("THREE_LEAF", "WATER", null, 0);
        CloverDesign d = CloverDesign.of(look);
        int[] px = CloverPainter.paint(fine("water"), null, look, d, null);
        int w = CloverPainter.W * 2;
        assertEquals(w * CloverPainter.TALL * 2, px.length);
        assertEquals(px.length, CloverPainter.paint(fine("water"), sheet("old/snow"), BookLook.resolve("THREE_LEAF", "WATER", null, 0, "WATER:SNOW"), d, CloverDesign.ofMagic("SNOW")).length, "a coarse second sheet is brought up to the first");
        for (int l = 1; l < 5; l++) {
            px = CloverPainter.smaller(px, w);
            w /= 2;
            assertEquals(w * (CloverPainter.TALL * 2 >> l), px.length);
            for (int y = 0; y < 160 * 2 >> l; y++) for (int x = 0; x < w; x++) assertEquals(255, px[y * w + x] >>> 24, "the boards stay solid at every size");
        }
        assertArrayEquals(new int[]{0xFF804020}, CloverPainter.smaller(new int[]{0xFF804020, 0xFF804020, 0xFF804020, 0xFF804020}, 2));
        assertArrayEquals(new int[]{0x80FF0000, 0xFFFF0000}, CloverPainter.smaller(new int[]{0xFFFF0000, 0, 0xFFFF0000, 0, 0xFFFF0000, 0, 0xFFFF0000, 0}, 2), "clear dots do not darken the colour, and the cut-out metal (the lower rows) is there or not");
        String books = Files.readString(SRC.resolve("client/grimoire/CloverBooks.java"));
        assertTrue(books.contains("GL_LINEAR_MIPMAP_LINEAR") && books.contains("CloverPainter.smaller(px, w)") && !books.contains("new DynamicTexture"), "the game gets the smaller sizes and uses them");
    }

    @Test
    void ownersBooksDiffer() throws Exception {
        CloverDesign flame = CloverDesign.ofMagic("FLAME");
        int[][] worn = new int[4][4];
        Set<String> shapes = new HashSet<>();
        for (int s = 0; s < 4; s++) for (int i = 1; i <= 2000; i++) {
            BookMake m = BookMake.of(s, -1, i * 7919, "FLAME", 3, false, false, false);
            assertEquals(m, BookMake.of(s, -1, i * 7919, "FLAME", 3, false, false, false), "a book stays as it is");
            worn[s][m.wear()]++;
            shapes.add(m.body(flame));
            assertNotNull(CloverMesh.get().body(m.body(flame)), m.body(flame));
        }
        assertTrue(shapes.size() >= 5, "shapes: " + shapes);
        assertTrue(worn[0][0] > 1200 && worn[0][3] < 60 && worn[3][0] < 300 && worn[3][3] > 400, "a king's book is kept, a peasant's is used up: " + Arrays.deepToString(worn));
        int[] devil = new int[4];
        for (int i = 1; i <= 2000; i++) devil[BookMake.of(0, -1, i * 7919, "DARK", 5, true, false, false).wear()]++;
        assertTrue(devil[0] > 400 && devil[3] > 400, "a devil's book is new or in tatters: " + Arrays.toString(devil));
        assertEquals(BookMake.NONE, BookMake.of(3, -1, 0, "FLAME", 3, false, false, false), "nobody's book, or grimoireUniqueLooks off: as designed");
        assertEquals(3, BookMake.of(0, 3, 0, "FLAME", 3, false, false, false).wear(), "an admin's word counts");
        BookLook look = BookLook.resolve("THREE_LEAF", "FLAME", null, 0);
        Set<Integer> seen = new HashSet<>();
        for (int w = 0; w < 4; w++) {
            int[] px = CloverPainter.paint(sheet("flame"), null, look, flame, null, new BookMake(w, 0, 2, 0));
            assertTrue(seen.add(Arrays.hashCode(px)));
            for (int y = 0; y < 160; y++) for (int x = 0; x < CloverPainter.W; x++) assertEquals(255, px[y * CloverPainter.W + x] >>> 24, "solid");
        }
        for (String c : names("blackclover/GrimoireCover.java")) assertTrue(BookMake.rank(c) >= 3 && BookMake.rank(c) <= 5);
        assertTrue(CloverDesign.sigil(BookLook.resolve("THREE_LEAF", "SEALING", null, 0)) && !CloverDesign.sigil(look));
    }

    @Test
    void theRedrawnCoversKeepTheOnesOfBefore() throws Exception {
        List<CloverDesign> great = CloverDesign.all().values().stream().filter(CloverDesign::great).toList();
        assertEquals(75, great.size());
        for (CloverDesign d : CloverDesign.all().values()) if (!d.own()) sheet("old/" + d.name());      // the switch back needs them
        for (CanonBook b : CanonBook.values()) if (b != CanonBook.JULIUS) {
            BookLook look = BookLook.resolve(b.cover, b.magic, b.id(), 0);
            CloverDesign own = CloverDesign.of(look);
            assertEquals(b == CanonBook.ZAGRED ? "kotodama" : "canon_" + b.id(), own.name(), "every owner has a book of their own (Julius: only pages; nobody has seen Zagred's cover)");
            int[] px = CloverPainter.paint(sheet(own.sheet()), null, look, own, null);
            int metal = 0;
            for (int i = CloverPainter.RAISED_FRONT[1] * CloverPainter.W; i < px.length; i++) if (px[i] != 0) metal++;
            assertTrue(metal > 200 || b == CanonBook.ASTA, b.id() + ": the metal stands up from the leather: " + metal);
        }
        for (CloverDesign d : great) assertFalse(Arrays.equals(sheet(d.name()), sheet("old/" + d.name())), d.name());
        CloverDesign snow = CloverDesign.ofMagic("SNOW");
        BookLook now = BookLook.resolve("THREE_LEAF", "SNOW", null, 0);
        assertEquals("snow", snow.sheet());
        assertEquals(0x94B4CC, now.coverColor(), "snow is pale blue");
        int[] fire = CloverPainter.paint(sheet("flame"), null, BookLook.resolve("THREE_LEAF", "FLAME", null, 0), CloverDesign.ofMagic("FLAME"), null);
        BookPalette.fitted = false;
        try {
            assertEquals("old/snow", snow.sheet());
            for (CanonBook b : CanonBook.values()) assertFalse(CloverDesign.of(BookLook.resolve(b.cover, b.magic, b.id(), 0)).own(), b.id());
            assertEquals(GrimoireDesignGenerator.forMagic("SNOW").cover(), BookLook.resolve("THREE_LEAF", "SNOW", null, 0).coverColor(), "the colour of before");
            assertArrayEquals(fire, java.util.Arrays.copyOf(CloverPainter.paint(sheet("flame"), null, BookLook.resolve("THREE_LEAF", "FLAME", null, 0), CloverDesign.ofMagic("FLAME"), null), fire.length), "a cover that was not redrawn does not change");
        } finally { BookPalette.fitted = true; }
        for (String m : names("blackclover/MagicType.java")) assertTrue(BookPalette.handMade(m) || BookPalette.fits(m), m + " still wears a made-up colour");
        String fl = Files.readString(SRC.resolve("client/grimoire/GrimoireFloatClient.java")), conf = Files.readString(SRC.resolve("grimoire/GrimoireRevampConfig.java"));
        assertTrue(conf.contains("define(\"greatCovers\", true)") && fl.contains("BookPalette.fitted = great;"), "visual.greatCovers switches them");
    }

    @Test
    void theOldLookIsOneSettingAway() throws Exception {
        String conf = Files.readString(SRC.resolve("grimoire/GrimoireRevampConfig.java")), model = Files.readString(SRC.resolve("client/grimoire/GrimoireBakedModel.java")), fl = Files.readString(SRC.resolve("client/grimoire/GrimoireFloatClient.java"));
        assertTrue(conf.contains("define(\"cloverGrimoires\", true)") && conf.contains("defineInRange(\"grimoireOpenSize\", 1.0, 0.25, 1.5)") && conf.contains("defineInRange(\"grimoireDistance\", 1.0, 0.6, 3.0)"));
        assertTrue(model.contains("GrimoireRevampConfig.clover()") && model.contains("GrimoireRevampPlan") == false && model.contains("viewFor(GrimoireItem.look(stack).key("), "the model of before is still there");
        assertTrue(fl.contains("GrimoireRevampConfig.clover()") && fl.contains("juliusCylinder(pose"), "Julius keeps his drum");
        assertFalse(Files.readString(SRC.resolve("grimoire/CloverPainter.java")).toLowerCase(Locale.ROOT).contains("net.minecraft"));
    }

    /** The glow runs round the book as it is seen, from every side, closed and open: a closed ring outside the covers, behind them, never a box of its own. */
    @Test
    void theGlowFollowsTheOutline() {
        CloverMesh mesh = CloverMesh.get();
        CloverDraw draw = new CloverDraw();
        for (String body : mesh.bodies().keySet()) for (float open : new float[]{0, .5f, 1}) for (int side = 0; side < 12; side++) {
            double yaw = side * Math.PI / 6 + .05, pitch = (side % 3 - 1) * .6;
            float ex = 8 + (float) (Math.sin(yaw) * Math.cos(pitch)) * 60, ey = 8 + (float) Math.sin(pitch) * 60, ez = 8 + (float) (Math.cos(yaw) * Math.cos(pitch)) * 60;
            float[] f = {(8 - ex) / 60, (8 - ey) / 60, (8 - ez) / 60}, span = {0, 0, -1e9f, 1e9f, 0, 0};           // widest dot of the book, of the light; farthest dot of the book, nearest of the light; dots of light; of them at the outer edge
            CloverDraw.Sink sink = (l, x, y, z, u, v, nx, ny, nz, a) -> {
                float dx = x - ex, dy = y - ey, dz = z - ez, d = dx * f[0] + dy * f[1] + dz * f[2], k = 60 / d, px = dx * k - f[0] * 60, py = dy * k - f[1] * 60, pz = dz * k - f[2] * 60, r = (float) Math.sqrt(px * px + py * py + pz * pz);
                assertFalse(Float.isNaN(r), body);
                if (l == CloverDraw.Layer.BOOK) { span[0] = Math.max(span[0], r); span[2] = Math.max(span[2], d); }
                else { span[1] = Math.max(span[1], r); span[3] = Math.min(span[3], d); span[4]++; if (a == 0) span[5]++; }
            };
            draw.book(sink, mesh, new CloverDraw.Front(body, "THREE_LEAF", 0, 0, 0, false), open);
            draw.glow(sink, mesh, body, open, ex, ey, ez, 2, 1);
            String where = body + " open " + open + " from " + side;
            assertTrue(span[3] >= span[2], where + ": the light lies in front of the book");
            assertTrue(span[1] > span[0] + .8f && span[1] < span[0] + 3.2f, where + ": book " + span[0] + ", light " + span[1]);
            assertTrue(span[4] <= 2 * 48 * 4 && span[5] == span[4] / 4, where + ": it fades out all the way round");
        }
    }

    /** Every pair of magics gets one designed book, the same whichever comes first, in colours that can be told apart. */
    @Test
    void aMixedMagicHasACoverOfItsOwn() throws Exception {
        List<String> all = names("blackclover/MagicType.java");
        for (String a : all) for (String b : all) if (a.compareTo(b) < 0) {
            CloverDesign d = CloverDesign.of(BookLook.resolve("THREE_LEAF", a, null, 0, a + ":" + b));
            assertEquals(d, CloverDesign.of(BookLook.resolve("THREE_LEAF", b, null, 0, b + ":" + a)));
            assertTrue(Math.abs(light(d.cover()) - light(d.second())) >= .12, a + ":" + b + " border and leather look the same");
            assertTrue(d.size() > 0 && d.great());
        }
        Set<Integer> seen = new HashSet<>();
        for (String other : List.of("WATER", "ICE", "SWORD", "PLANT", "SHADOW", "LIGHT", "STAR", "STEEL")) {
            byte[] f = fine("flame"), o = fine(other.toLowerCase(java.util.Locale.ROOT));
            boolean lead = SymbolMaker.plan("FLAME", other).leader().equals("FLAME");
            byte[] made = CoverMaker.sheet(lead ? f : o, lead ? o : f, lead ? new String[]{"FLAME", other} : new String[]{other, "FLAME"}, false);
            int w = CloverPainter.W * 2, metal = 0;
            byte[] front = new byte[256 * 320];
            for (int y = 0; y < 320; y++) for (int x = 0; x < 256; x++) { front[y * 256 + x] = made[y * w + x]; if (made[y * w + x] == 1) metal++; }
            assertTrue(metal > 9000 && metal < 40000, other + ": metal " + metal);
            assertTrue(seen.add(Arrays.hashCode(front)), other);
        }
    }

    private static double light(int c) { return ((c >> 16 & 255) * .30 + (c >> 8 & 255) * .59 + (c & 255) * .11) / 255; }
}
