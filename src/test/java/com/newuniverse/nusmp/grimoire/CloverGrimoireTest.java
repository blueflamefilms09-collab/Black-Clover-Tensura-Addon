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
        while (m.find()) out.add(m.group(1));
        return out;
    }

    private static byte[] sheet(String name) throws Exception {
        BufferedImage im = ImageIO.read(SHEETS.resolve(name + ".png").toFile());
        assertEquals(CloverPainter.W, im.getWidth(), name);
        assertEquals(CloverPainter.H, im.getHeight(), name);
        byte[] out = new byte[CloverPainter.W * CloverPainter.H];
        for (int i = 0; i < out.length; i++) {
            int v = im.getRaster().getSample(i % CloverPainter.W, i / CloverPainter.W, 0);
            assertEquals(0, v % 85, name + " has a level that is none of the four");
            out[i] = (byte) (v / 85);
        }
        return out;
    }

    @Test
    void everyMagicHasItsOwnBook() throws Exception {
        List<String> magics = names("blackclover/MagicType.java");
        assertTrue(magics.size() >= 105, "found " + magics.size());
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
            draw.book(sink, mesh, body, "BLACK_MAGIC", 1);
            for (int k = 0; k < CloverPose.MAX_LEAVES; k++) draw.leaf(sink, mesh.body(body), 1, .1f + k * .15f);
            draw.circle(sink, CloverDraw.Layer.HALO, mesh.body(body), 1, 18, .02f, 0, 1);
            draw.circle(sink, CloverDraw.Layer.LIGHT, mesh.body(body), 1, 13, .44f, 30, 1);
            draw.motes(sink, 5, CloverDraw.MOTES, 100, 1);
            draw.flash(sink, 5, 0, 1);
            assertTrue(count[0] / 4 + emblem - mesh.part("emblem.BLACK_MAGIC").length / CloverMesh.STRIDE <= CloverDraw.MAX_QUADS, body + ": " + count[0] / 4 + " quads");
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
        int left = f[30 * CloverPainter.W + 14], right = f[130 * CloverPainter.W + 112];
        assertTrue((left >> 16 & 255) > (left & 255) && (right & 255) > (right >> 16 & 255), "fire above, water below: " + Integer.toHexString(left) + " " + Integer.toHexString(right));
    }

    @Test
    void theOldLookIsOneSettingAway() throws Exception {
        String conf = Files.readString(SRC.resolve("grimoire/GrimoireRevampConfig.java")), model = Files.readString(SRC.resolve("client/grimoire/GrimoireBakedModel.java")), fl = Files.readString(SRC.resolve("client/grimoire/GrimoireFloatClient.java"));
        assertTrue(conf.contains("define(\"cloverGrimoires\", true)"));
        assertTrue(model.contains("GrimoireRevampConfig.clover()") && model.contains("GrimoireRevampPlan") == false && model.contains("viewFor(GrimoireItem.look(stack).key("), "the model of before is still there");
        assertTrue(fl.contains("GrimoireRevampConfig.clover()") && fl.contains("juliusCylinder(pose"), "Julius keeps his drum");
        assertFalse(Files.readString(SRC.resolve("grimoire/CloverPainter.java")).toLowerCase(Locale.ROOT).contains("net.minecraft"));
    }
}
