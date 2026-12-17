package com.newuniverse.nusmp.client.summon.grimoire;

import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.imageio.ImageIO;

/** Draws every page into PNG files WITHOUT Minecraft, and checks that no text leaves the book, every text exists and every button answers. java ...GrimoirePreview [textures/gui/summoner] [lang.json] [out] [optional: Minecraft's ascii.png for the real letters] */
public final class GrimoirePreview {
    static final int S = 3;
    static File tex; static BufferedImage font; static final Map<String, String> LANG = new HashMap<>(); static final Map<String, BufferedImage> PICS = new HashMap<>();
    static BufferedImage pic(String id) { return PICS.computeIfAbsent(id, k -> { try { File f = new File(tex, k + ".png"); return f.exists() ? ImageIO.read(f) : null; } catch (Exception e) { throw new RuntimeException(e); } }); }
    static class Pic implements GrimoireBook.Ink {
        final BufferedImage img = new BufferedImage(400 * S, 266 * S, BufferedImage.TYPE_INT_RGB); final Graphics2D g = img.createGraphics(); boolean quiet;
        Pic() { g.setPaint(new GradientPaint(0, 0, new Color(0x6FA0D8), 0, 266 * S, new Color(0x4C7A3A))); g.fillRect(0, 0, 400 * S, 266 * S); g.setColor(new Color(0, 0, 8, 119)); g.fillRect(0, 0, 400 * S, 266 * S); g.scale(S, S); g.translate(10, 11); g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9)); }
        public void fill(int x, int y, int w, int h, int c) { if (quiet || w <= 0 || h <= 0) return; g.setColor(new Color(c, true)); g.fillRect(x, y, w, h); }
        public boolean has(String id) { return pic(id) != null; }
        public int width(String s) { int w = 0; for (char c : s.toCharArray()) w += "i.,:;!'|".indexOf(c) >= 0 ? 2 : c == 'l' ? 3 : " It[]".indexOf(c) >= 0 ? 4 : "fk<>()\"*{}".indexOf(c) >= 0 ? 5 : c == '@' || c == '~' ? 7 : 6; return w; }      // widths of the game's default font
        public void text(String s, float x, float y, float z, int c, boolean shadow) {
            if (s.contains("anime_multiverse")) throw new AssertionError("text is missing: " + s);
            float end = x + width(s) * z; if (x < 14 || y < -GrimoireBook.HEAD || end > 367 || y + 8 * z > GrimoireBook.H - 1 || y > 20 && y < 222 && x < 190 && end > 184) throw new AssertionError("text leaves the page: " + s + " at " + x + "," + y);
            if (quiet) return; if (shadow) letters(s, x + z, y + z, z, c >>> 2 & 0x3F3F3F | 0xFF000000); letters(s, x, y, z, c); }
        private void letters(String s, float x, float y, float z, int c) {
            g.setColor(new Color(c, true));
            for (char ch : s.toCharArray()) { if (font == null) g.drawString("" + ch, x, y + 7 * z); else { int n = font.getWidth() / 16, k = n / 8; for (int a = 0; a < 8; a++) for (int b = 0; b < 8; b++) if (ch < 256 && font.getRGB(ch % 16 * n + a * k, ch / 16 * n + b * k) >>> 24 > 100) g.fill(new java.awt.geom.Rectangle2D.Float(x + a * z, y + b * z, z, z)); } x += width("" + ch) * z; } }
        public void image(String id, float x, float y, float w, float h, float a, boolean dark) {
            BufferedImage p = pic(id); if (p == null) throw new AssertionError("picture is missing: " + id); if (quiet || w < 1) return;
            if (dark) { BufferedImage q = new BufferedImage(p.getWidth(), p.getHeight(), 2); for (int i = 0; i < p.getWidth(); i++) for (int j = 0; j < p.getHeight(); j++) q.setRGB(i, j, p.getRGB(i, j) & 0xFF000000 | 0x0B0A0D); p = q; }
            Composite o = g.getComposite(); g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a)); AffineTransform t = new AffineTransform(); t.translate(x, y); t.scale(w / p.getWidth(), h / p.getHeight()); g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(p, t, null); g.setComposite(o); }
    }

    static Card c(String id, int t, int r, int n, int out, int plus, int stars, double hp, double hit, int wait) { return new Card(id, id.equals("hayate") ? "Shiro" : "", t, r, n, out, plus, stars, hp, hit, wait); }
    static Offer o(String id, int t, int r, double cost, int st, int have, boolean known, boolean ok) { return new Offer(id, t, r, cost, st, have, known, ok); }
    static Line l(String id, int st, double part, String value, int wait) { return new Line(id, st, (float) part, value, wait); }
    static final String[] PASSIVES = {"open_book", "quiet_hands", "spare_page", "many_eyes", "shared_burden", "marching_order", "harmony", "veterans", "last_word", "chain", "echo", "wings", "unbroken", "first"};
    static GrimoireView ultimate() {
        List<Line> pas = new ArrayList<>(); for (int i = 0; i < PASSIVES.length; i++) pas.add(l(PASSIVES[i], i < 11 ? i == 3 ? 1 : 2 : 0, 0, i < 11 ? "" : new String[]{"60%", "80%", "100%"}[i - 11], 0));
        return new GrimoireView(true, .58F, 90, 2, 2140, 3000, 184_000, 320_000, 9, 16, 1, new Hell(63, .42F, 85, 101),
            List.of(c("macris", 5, 8, 2, 1, 4, 3, 900, 442, 0), c("luvanka", 1, 8, 3, 1, 6, 5, 900, 442, 0), c("quatro", 2, 8, 2, 1, 2, 0, 900, 442, 2210), c("hayate", 1, 7, 12, 2, 3, 2, 650, 240, 95), c("hatch", 0, 7, 10, 1, 3, 1, 650, 239, 0), c("tsubame", 2, 7, 8, 1, 2, 0, 650, 239, 0), c("genbu", 5, 7, 6, 1, 2, 0, 650, 239, 0), c("rocanel", 4, 7, 5, 0, 1, 0, 650, 239, 0), c("dradra", 7, 7, 4, 1, 5, 4, 650, 239, 0),
                c("solarin", 3, 7, 3, 0, 0, 0, 650, 239, 0), c("merus", 8, 7, 1, 0, 0, 0, 650, 239, 0), c("okiyosan", 6, 7, 2, 0, 0, 0, 650, 239, 0), c("fenrath", 1, 7, 1, 0, 1, 0, 1040, 384, 0), c("mira", 4, 6, 4, 0, 0, 0, 450, 180, 0), c("cerorin", 1, 6, 6, 0, 0, 0, 450, 180, 0), c("griff", 2, 6, 2, 0, 0, 0, 450, 180, 0), c("orochi", 7, 6, 1, 0, 0, 0, 450, 180, 0), c("ellie", 6, 6, 1, 0, 0, 0, 450, 180, 0), c("spidey", 0, 3, 5, 0, 0, 0, 140, 60, 0), c("kabuko", 3, 0, 5, 0, 0, 0, 40, 20, 0)),
            List.of(new Unit(1, "macris", "", 5, 8, 3, 1, 0), new Unit(2, "luvanka", "", 1, 8, 2, .82F, 0), new Unit(3, "quatro", "", 2, 8, 0, .97F, 2210), new Unit(4, "hayate", "Shiro", 1, 7, 2, .44F, 95), new Unit(5, "hayate", "", 1, 7, 1, .91F, 95), new Unit(6, "hatch", "", 0, 7, 1, .18F, 0), new Unit(7, "tsubame", "", 2, 7, 0, 1, 0), new Unit(8, "genbu", "", 5, 7, 0, .66F, 0), new Unit(9, "dradra", "", 7, 7, 2, .73F, 0)),
            List.of(o("hatch", 0, 7, 5200, 1, 14, true, true), o("hayate", 1, 7, 5200, 1, 14, true, true), o("tsubame", 2, 7, 6100, 1, 14, true, true), o("solarin", 3, 7, 6900, 1, 14, true, true), o("rocanel", 4, 7, 7800, 1, 14, true, true), o("genbu", 5, 7, 8600, 1, 14, true, true), o("okiyosan", 6, 7, 9900, 1, 14, true, true), o("dradra", 7, 7, 14000, 2, 14, true, true), o("merus", 8, 7, 24000, 4, 14, true, true),
                o("luvanka", 1, 8, 52000, 1, 2, true, true), o("pectan", 3, 8, 60000, 1, 2, false, false), o("onuba", 4, 8, 66000, 1, 2, false, false), o("macris", 5, 8, 72000, 3, 2, true, false), o("magra", 7, 8, 98000, 2, 2, false, false)),
            List.of(l("health", 2, .84, "+126%", 0), l("attack", 2, .91, "+91%", 0), l("armour", 2, .55, "+11", 0), l("speed", 2, .62, "+31%", 0), l("mana", 2, .70, "+42%", 0), l("regen", 2, .38, "+38%", 0)), pas,
            List.of(l("muster", 1, 1, "800", 0), l("territory", 0, 0, "75% mastery", 0), l("awaken", 1, .86, "2500", 0), l("pact", 2, .71, "3000", 0), l("rion", 0, 0, "100% mastery", 0)), List.of("fenrath"));
    }
    static GrimoireView unique() {
        List<Line> pas = new ArrayList<>(); for (int i = 0; i < PASSIVES.length; i++) pas.add(l(PASSIVES[i], i < 3 ? 2 : 0, 0, i < 3 ? "" : i == 3 ? "40%" : i == 4 ? "70%" : "Ultimate", 0));
        return new GrimoireView(false, .31F, 30, 0, 0, 0, 2100, 9000, 2, 6, 0, new Hell(7, .6F, 22, 72), List.of(c("spidey", 0, 3, 6, 1, 1, 0, 140, 23, 0), c("finny", 5, 2, 2, 0, 0, 0, 90, 17, 0), c("kabuko", 3, 0, 9, 1, 2, 0, 40, 8, 0)),
            List.of(new Unit(1, "spidey", "", 0, 3, 2, .7F, 0), new Unit(2, "kabuko", "", 3, 0, 0, 1, 0)), List.of(o("spidey", 0, 3, 320, 1, 3, true, true), o("kabuko", 3, 0, 40, 0, 0, true, true), o("finny", 5, 2, 180, 0, 0, true, true), o("bron", 4, 3, 420, 1, 3, false, false)),
            List.of(l("health", 2, .2, "+30%", 0), l("attack", 2, .12, "+12%", 0), l("armour", 2, .1, "+2", 0), l("speed", 2, .05, "+3%", 0), l("mana", 2, .02, "+1%", 0), l("regen", 2, 0, "+0%", 0)), pas, List.of(), List.of());
    }
    static GrimoireView nothing() { return new GrimoireView(true, 0, 10, 0, 0, 0, 0, 0, 0, 0, 0, new Hell(0, 0, 100, 100), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of()); }

    public static void main(String[] a) throws Exception {
        tex = new File(a[0]); Matcher m = Pattern.compile("\"([^\"]+)\": \"((?:[^\"\\\\]|\\\\.)*)\"").matcher(Files.readString(Path.of(a[1]))); while (m.find()) LANG.put(m.group(1), m.group(2).replace("\\\"", "\"")); File out = new File(a[2]); out.mkdirs(); if (a.length > 3) font = ImageIO.read(new File(a[3]));
        Set<Integer> asked = new TreeSet<>(); Pic test = new Pic(); test.quiet = true;
        for (GrimoireView v : List.of(ultimate(), unique(), nothing())) {                              // press everything, everywhere, on every page
            GrimoireBook b = new GrimoireBook(v, (w, p, q, n) -> asked.add(w), k -> LANG.getOrDefault(k, k)); for (int t = 0; t < 40; t++) b.draw(test, -9, -9, t, true);
            for (int t = 0; t < (v.ultimate() ? 6 : 5); t++) { while (b.tab() != t) b.tab(1); for (int q = 0; q < 92; q++) for (int y = q < 46 ? 245 - q * 5 : q * 5 - 210, x = 2; x < 380; x += 6) { b.draw(test, x, y, 400, false); b.click(x, y); if (b.tab() != t) throw new AssertionError("a page element changes the tab"); if (x % 60 == 2) b.wheel(y % 2 == 0 ? -1 : 1); }
                b.draw(test, -9, -9, 400, false); for (int i = 0; i < 60; i++) { b.step(1); b.draw(test, -9, -9, 400, false); } }
            b.draw(test, -9, -9, 400, false); b.click(22 + 5 * 57 + 20, 8); if ((b.tab() == 5) != v.ultimate()) throw new AssertionError("the God page must be shut for the Unique");
        }
        GrimoireBook b = new GrimoireBook(ultimate(), (w, p, q, n) -> asked.add(w), k -> LANG.getOrDefault(k, k)); Pic[] p = new Pic[6]; float[][] mouse = {{-9, -9}, {-9, -9}, {-9, -9}, {-9, -9}, {250, 60}, {60, 70}};
        for (int i = 0; i < 6; i++) { while (b.tab() != i) b.tab(1); b.draw(test, -9, -9, 400, true); if (i == 2) { b.click(20, 62); b.draw(test, -9, -9, 400, true); } if (i == 1) b.click(22, 62); b.draw(p[i] = new Pic(), mouse[i][0], mouse[i][1], 900 + i * 50, true); ImageIO.write(p[i].img, "png", new File(out, "page_" + (i + 1) + ".png")); }
        // a fusion with two cards: Beast + Insect of rank A
        while (b.tab() != 2) b.tab(1); sweepFuse(b, test, asked); b.draw(p[2] = new Pic(), -9, -9, 900, true);
        names(asked, test, out);
        for (int i = 1; i < GrimoireView.KINDS; i++) if (!asked.contains(i)) throw new AssertionError("no button sends " + i);
        GrimoireBook u = new GrimoireBook(unique(), (w, x, y, n) -> {}, k -> LANG.getOrDefault(k, k)); Pic one = new Pic(); u.draw(one, -9, -9, 500, true);
        Pic[] open = new Pic[4]; float[] at = {1, 5, 10, 500}; GrimoireBook o = new GrimoireBook(ultimate(), (w, x, y, n) -> {}, k -> LANG.getOrDefault(k, k)); for (int i = 0; i < 3; i++) o.draw(open[i] = new Pic(), -9, -9, at[i], true); o.draw(test, -9, -9, 500, true); o.tab(1); o.draw(open[3] = new Pic(), -9, -9, 502, true);
        sheet(new File(out, "grimoire_pages.png"), 2, p); sheet(new File(out, "grimoire_opening.png"), 2, open); ImageIO.write(one.img, "png", new File(out, "grimoire_unique.png")); System.out.println("ALL OK");
    }
    static void is(Object a, Object b) { if (!java.util.Objects.equals(a, b)) throw new AssertionError(a + " is not " + b); }
    /** Names, named fusions and Split. */
    static void names(Set<Integer> asked, Pic test, File out) throws Exception {
        is(GrimoireView.cleanName("  \u00a7cBig\n  Bad \u202eWolf "), "cBig Bad Wolf"); is(GrimoireView.cleanName("x".repeat(99)).length(), GrimoireView.NAME); is(GrimoireView.cleanName("\ud83d\udc3a".repeat(30)).codePointCount(0, 40), GrimoireView.NAME); is(GrimoireView.cleanName(" \u00a7 "), "");
        is(GrimoireView.named("cerorin", "hayate"), "fenrath"); is(GrimoireView.named("hayate", "hayate"), null); for (String[] n : GrimoireView.NAMED) { is(GrimoireView.named(n[0], n[1]), n[2]); is(GrimoireView.parts(n[2])[1], n[1]); }
        String[] sent = {""}; GrimoireBook b = new GrimoireBook(ultimate(), (w, p, q, n) -> { asked.add(w); sent[0] = w + p + ":" + q; }, k -> LANG.getOrDefault(k, k)); b.draw(test, -9, -9, 400, true); b.draw(test, -9, -9, 401, true);
        b.click(30, 134); b.draw(test, -9, -9, 402, true); b.click(290, 30); is(b.typing(), true); for (int i = 0; i < 9; i++) b.rubOut(); for (char c : "Snow Fang".toCharArray()) b.write(c); Pic p = new Pic(); b.draw(p, 290, 30, 402, true); ImageIO.write(p.img, "png", new File(out, "grimoire_name.png")); b.endName(true); is(sent[0], GrimoireView.RENAME + "hayate:Snow Fang"); is(b.typing(), false);
        b.draw(test, -9, -9, 403, true); for (int i = 0; i < 12 && !asked.contains(GrimoireView.SPLIT); i++) { b.click(30 + i % 4 * 42, 80 + i / 4 * 54); b.draw(test, -9, -9, 403, true); b.click(280, 196); b.draw(test, -9, -9, 403, true); } is(sent[0], GrimoireView.SPLIT + "fenrath:");
        while (b.tab() != 2) b.tab(1); Pic q = new Pic(); boolean done = false;                    // the found one: Hayate and Cerorin
        for (int i = 0; i < 24 && !done; i++) for (int k = 0; k < 24 && !done; k++) if (i != k) { empty(b, test); pick(b, test, i); pick(b, test, k); sent[0] = ""; b.click(276, 212); done = sent[0].equals(GrimoireView.FUSE + "hayate:cerorin"); }
        b.draw(q, -9, -9, 900, true);
        // a secret: no name on the page before it was made once. Genbu (rank A) and Orochi (rank B)
        Set<String> seen = new HashSet<>(); Pic ear = new Pic() { @Override public void text(String z, float x, float y, float k, int c, boolean d) { seen.add(z); super.text(z, x, y, k, c, d); } };
        boolean got = false;
        GrimoireBook e = new GrimoireBook(ultimate(), (w, p1, p2, n) -> sent[0] = w + p1 + ":" + p2, k -> LANG.getOrDefault(k, k)); e.tab(1); e.tab(1);
        for (int i = 0; i < 24 && !got; i++) for (int j = 0; j < 24 && !got; j++) if (i != j) {
            empty(e, test); pick(e, test, i); pick(e, test, j); sent[0] = ""; e.click(276, 212); if (!sent[0].equals(GrimoireView.FUSE + "genbu:orochi")) continue;
            got = true; seen.clear(); for (float y = -19; y < 250; y += 9) for (float x = 4; x < 380; x += 9) e.draw(ear, x, y, 520, true); is(seen.contains("? ? ?"), true); is(seen.stream().anyMatch(z -> z.contains("Genrochi")), false);
            Pic sp = new Pic(); e.draw(sp, -9, -9, 900, true); ImageIO.write(sp.img, "png", new File(out, "grimoire_secret.png"));
        }
        is(got, true);
        is(done, true); ImageIO.write(q.img, "png", new File(out, "grimoire_fusion.png"));
    }
    /** Takes the first card on the fusion page, then tries every partner until the Fuse button answers. */
/** Clicks card number i of the fusion page, on whatever leaf it is. */
    static void pick(GrimoireBook b, Pic test, int i) { b.draw(test, -9, -9, 500, true); for (int k = 0; k < 9; k++) b.wheel(1); for (int k = 0; k < i / 12; k++) { b.draw(test, -9, -9, 500, true); b.wheel(-1); } b.draw(test, -9, -9, 500, true); b.click(30 + i % 4 * 42, 80 + i % 12 / 4 * 54); b.draw(test, -9, -9, 500, true); }
    static void empty(GrimoireBook b, Pic test) { b.draw(test, -9, -9, 500, true); b.click(233, 68); b.draw(test, -9, -9, 500, true); }
    static void sweepFuse(GrimoireBook b, Pic test, Set<Integer> asked) { asked.remove(GrimoireView.FUSE); for (int i = 2; i < 12; i++) for (int j = 0; j < 12; j++) if (i != j) { empty(b, test); pick(b, test, i); pick(b, test, j); b.click(276, 212); if (asked.contains(GrimoireView.FUSE)) return; } throw new AssertionError("fusion"); }
    static void sheet(File f, int cols, Pic[] p) throws Exception { int w = 400 * S, h = 266 * S; BufferedImage o = new BufferedImage(w * cols, h * ((p.length + cols - 1) / cols), BufferedImage.TYPE_INT_RGB); for (int i = 0; i < p.length; i++) o.getGraphics().drawImage(p[i].img, i % cols * w, i / cols * h, null); ImageIO.write(o, "png", f); }
}
