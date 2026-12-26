package com.newuniverse.nusmp.client.gacha.menu;

import com.newuniverse.nusmp.gacha.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The Gacha menu without the game: runs the mod's own page code and writes pictures. From the repo root:
 * javac --release 21 -d /tmp/gm -sourcepath src/main/java src/main/java/com/newuniverse/nusmp/client/gacha/menu/{GachaCanvas,GachaInk,GachaMenuAtlas,GachaModel,GachaPages,GachaWish}.java tools/gacha_ui/GachaPreview.java
 * java -cp /tmp/gm com.newuniverse.nusmp.client.gacha.menu.GachaPreview out_dir [width height] [names...]
 */
public class GachaPreview implements GachaCanvas {
    static final String T = "src/main/resources/assets/anime_multiverse/textures/";
    static final Map<String, String> KEY = Map.of("stonehide", "stonehide_brute", "moonblade", "moonblade_dancer", "tidecaller", "wavecaller_adept", "war_doll", "war_doll_seraph", "clockwork", "clockwork_golem", "dawnbreaker", "dawnbreaker_knight", "ember_archmage", "archmage_of_embers", "hollow_star", "sovereign_of_hollow_stars", "last_bulwark", "the_last_bulwark", "veil_empress", "veil_dancer_empress");
    static final String[] BACK = {"", "", "_r", "", "_ssr", "_sssr", "_ur", "_sur", "_ex"};
    record Tex(int w, int h, int[] p) { }
    final Map<String, Tex> tex = new HashMap<>();
    public final int w, h; public final float s, ox, oy; public final float[] px; public int quads, runs; String last = ""; float cx0, cy0, cx1, cy1;
    public GachaPreview(int w, int h) { this.w = w; this.h = h; s = Math.min(w / 480f, h / 270f); ox = (w - 480 * s) / 2; oy = (h - 270 * s) / 2; px = new float[w * h * 3]; unclip(); }
    Tex tex(String n) {
        return tex.computeIfAbsent(n, k -> {
            String f = k.startsWith("icon:") ? k.substring(5) : k.indexOf('/') > 0 && !k.contains(":") ? "gui/" + k : k.startsWith("card:") ? "gui/gacha/" + KEY.getOrDefault(k.substring(5), k.substring(5)) : k.startsWith("back:") ? "gui/gacha/card_back" + BACK[Integer.parseInt(k.substring(5))] : k.startsWith("item:") ? "item/" + k.substring(5) : "gui/gacha/menu/" + k;
            try { BufferedImage i = ImageIO.read(new File(f.indexOf('@') < 0 ? T + f + ".png" : f.substring(f.indexOf('@') + 1))); return new Tex(i.getWidth(), i.getHeight(), i.getRGB(0, 0, i.getWidth(), i.getHeight(), null, 0, i.getWidth())); } catch (Exception e) { throw new RuntimeException(f, e); }
        });
    }
    @Override public void quad(String t, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3) {
        quads++; String b = t; if (!b.equals(last)) { runs++; last = b; }
        Tex q = tex(t); float[][] v = new float[4][]; int[] c = {c0, c1, c2, c3}; float[] u = {u0, u0, u1, u1}, w_ = {v0, v1, v1, v0}; boolean straight = t.startsWith("card:") || t.startsWith("back:") || t.startsWith("item:") || t.startsWith("icon:");
        for (int i = 0; i < 4; i++) { float a = (c[i] >>> 24) / 255f; v[i] = new float[]{ox + x[i] * s, oy + y[i] * s, u[i], w_[i], (c[i] >> 16 & 255) / 255f * a, (c[i] >> 8 & 255) / 255f * a, (c[i] & 255) / 255f * a, add ? 0 : a}; }
        tri(q, v[0], v[1], v[2], straight); tri(q, v[0], v[2], v[3], straight);
    }
    void tri(Tex q, float[] a, float[] b, float[] c, boolean straight) {
        float d = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]); if (Math.abs(d) < 1e-6) return;
        int x0 = (int) Math.max(cx0, Math.floor(Math.min(a[0], Math.min(b[0], c[0])))), x1 = (int) Math.min(cx1 - 1, Math.ceil(Math.max(a[0], Math.max(b[0], c[0])))), y0 = (int) Math.max(cy0, Math.floor(Math.min(a[1], Math.min(b[1], c[1])))), y1 = (int) Math.min(cy1 - 1, Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float X = x + .5f, Y = y + .5f, l1 = ((X - a[0]) * (c[1] - a[1]) - (Y - a[1]) * (c[0] - a[0])) / d, l2 = ((b[0] - a[0]) * (Y - a[1]) - (b[1] - a[1]) * (X - a[0])) / d, l0 = 1 - l1 - l2;
            if (l0 < 0 || l1 < 0 || l2 <= 0 && l2 != 0) continue; if (l2 < 0) continue;
            float U = (l0 * a[2] + l1 * b[2] + l2 * c[2]) * q.w - .5f, V = (l0 * a[3] + l1 * b[3] + l2 * c[3]) * q.h - .5f; if (straight && q.w <= 64 && q.h <= 64) { U = Math.round(U); V = Math.round(V); } int iu = (int) Math.floor(U), iv = (int) Math.floor(V); float fu = U - iu, fv = V - iv, r = 0, g = 0, bl = 0, al = 0;
            for (int j = 0; j < 4; j++) { int p = q.p[Math.max(0, Math.min(q.h - 1, iv + (j >> 1))) * q.w + Math.max(0, Math.min(q.w - 1, iu + (j & 1)))]; float k = ((j & 1) == 0 ? 1 - fu : fu) * ((j >> 1) == 0 ? 1 - fv : fv), A = (p >>> 24) / 255f, z = straight ? A : 1; r += k * z * (p >> 16 & 255); g += k * z * (p >> 8 & 255); bl += k * z * (p & 255); al += k * A; }
            float cr = l0 * a[4] + l1 * b[4] + l2 * c[4], cg = l0 * a[5] + l1 * b[5] + l2 * c[5], cb = l0 * a[6] + l1 * b[6] + l2 * c[6], ca = l0 * a[7] + l1 * b[7] + l2 * c[7], k = 1 - al * ca; int o = (y * w + x) * 3;
            px[o] = Math.min(255, px[o] * k + r * cr); px[o + 1] = Math.min(255, px[o + 1] * k + g * cg); px[o + 2] = Math.min(255, px[o + 2] * k + bl * cb);
        }
    }
    @Override public void mesh(String t, float[] m, int n, int[] rgb) {
        Tex q = tex(t); float[] z = new float[w * h]; Arrays.fill(z, 1e9f); quads += n; runs++; last = "";
        for (int i = 0; i < n; i++) for (int k = 0; k < 2; k++) {
            int[] o = {i * 20, i * 20 + (k + 1) * 5, i * 20 + (k + 2) * 5}; float[] X = new float[3], Y = new float[3]; for (int j = 0; j < 3; j++) { X[j] = ox + m[o[j]] * s; Y[j] = oy + m[o[j] + 1] * s; }
            float d = (X[1] - X[0]) * (Y[2] - Y[0]) - (Y[1] - Y[0]) * (X[2] - X[0]); if (Math.abs(d) < 1e-6) continue;
            for (int y = (int) Math.max(0, Math.min(Y[0], Math.min(Y[1], Y[2]))); y <= Math.min(h - 1, Math.max(Y[0], Math.max(Y[1], Y[2]))); y++) for (int x = (int) Math.max(0, Math.min(X[0], Math.min(X[1], X[2]))); x <= Math.min(w - 1, Math.max(X[0], Math.max(X[1], X[2]))); x++) {
                float l1 = ((x + .5f - X[0]) * (Y[2] - Y[0]) - (y + .5f - Y[0]) * (X[2] - X[0])) / d, l2 = ((X[1] - X[0]) * (y + .5f - Y[0]) - (Y[1] - Y[0]) * (x + .5f - X[0])) / d, l0 = 1 - l1 - l2; if (l0 < 0 || l1 < 0 || l2 < 0) continue;
                float e = l0 * m[o[0] + 2] + l1 * m[o[1] + 2] + l2 * m[o[2] + 2]; if (e >= z[y * w + x]) continue;
                int p = q.p[Math.min(q.h - 1, (int) ((l0 * m[o[0] + 4] + l1 * m[o[1] + 4] + l2 * m[o[2] + 4]) * q.h)) * q.w + Math.min(q.w - 1, (int) ((l0 * m[o[0] + 3] + l1 * m[o[1] + 3] + l2 * m[o[2] + 3]) * q.w))], a = (y * w + x) * 3; if (p >>> 24 == 0) continue; z[y * w + x] = e;
                px[a] = (p >> 16 & 255) * (rgb[i] >> 16 & 255) / 255f; px[a + 1] = (p >> 8 & 255) * (rgb[i] >> 8 & 255) / 255f; px[a + 2] = (p & 255) * (rgb[i] & 255) / 255f;
            }
        }
    }
    @Override public void item(Object o, float cx, float cy, float size) { float a = size / 2, b = size / 2; quad("item:" + o, false, new float[]{cx - a, cx - a, cx + a, cx + a}, new float[]{cy - b, cy + b, cy + b, cy - b}, 0, 0, 1, 1, -1, -1, -1, -1); }
    @Override public void held(Object o, float cx, float cy, float size, double t) { item(o, cx, cy, size * .6f); }      // the 3D model needs the game
    static final Font F = new Font(Font.SANS_SERIF, Font.PLAIN, 32); static final Graphics2D G = new BufferedImage(1, 1, 1).createGraphics();
    @Override public float plainWidth(String t, float z) { return G.getFontMetrics(F).stringWidth(t) * z / 34f; }
    @Override public void plain(String t, float x, float y, float z, int argb) {
        int tw = G.getFontMetrics(F).stringWidth(t) + 4; BufferedImage i = new BufferedImage(tw, 40, BufferedImage.TYPE_INT_ARGB); Graphics2D g = i.createGraphics(); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setFont(F); g.setColor(Color.WHITE); g.drawString(t, 0, 30);
        tex.put("card:_t", new Tex(tw, 40, i.getRGB(0, 0, tw, 40, null, 0, tw))); float k = z / 34f; quad("card:_t", false, new float[]{x, x, x + tw * k, x + tw * k}, new float[]{y, y + 40 * k, y + 40 * k, y}, 0, 0, 1, 1, argb, argb, argb, argb);
    }
    @Override public void clip(float x, float y, float W, float H) { cx0 = Math.max(0, ox + x * s); cy0 = Math.max(0, oy + y * s); cx1 = Math.min(w, ox + (x + W) * s); cy1 = Math.min(h, oy + (y + H) * s); }
    @Override public void unclip() { cx0 = cy0 = 0; cx1 = w; cy1 = h; }
    @Override public float pixels() { return s; }

    static GachaModel model(boolean ult) {
        GachaModel m = new GachaModel(); m.ultimate = ult; m.wide = ult; m.wip = true; m.density = ult ? 6 : 4; m.best = ult ? 8 : 5; m.rolls = ult ? 163 : 23; m.rollCap = ult ? 200 : 30; m.shards = 135; m.mana = 18400; m.maxMana = 24800; m.cost1 = 992; m.cost10 = ult ? 2976 : 9920; m.tenPays = ult ? 3 : 10;
        m.pity = ult ? new int[][]{{5, 5, 9}, {6, 11, 25}, {7, 38, 55}, {8, 52, 135}} : new int[][]{{4, 18, 30}}; m.rates = GachaStageRules.rates(ult ? GachaStageRules.Stage.ULTIMATE : GachaStageRules.Stage.UNIQUE); int n = GachaCards.ALL.size(); m.stars = new int[n]; m.recover = new int[n]; m.active = new boolean[n];
        for (int i = 0; i < n; i++) m.stars[i] = i % 3 == 2 ? -1 : i % 4; m.recover[3] = 252; m.active[4] = true; m.selected = 6; return m;
    }
    static GachaWish.Win card(String id, int got) { int i = GachaCards.index(id); return new GachaWish.Win(GachaCards.ALL.get(i).rarity().ordinal(), i, got, GachaCards.ALL.get(i).name(), "Warrior  -  Level " + GachaCards.ALL.get(i).level(), null, 1, false); }
    static GachaWish.Win item(int r, String id, String name, String kind, int n, boolean plain) { return new GachaWish.Win(r, -1, 3, name, kind, id, n, plain); }
    interface Draw { void draw(GachaPages p); }
    public static void main(String[] a) throws Exception {
        int w = a.length > 2 ? Integer.parseInt(a[1]) : 1920, h = a.length > 2 ? Integer.parseInt(a[2]) : 1080; Set<String> only = new HashSet<>(Arrays.asList(a).subList(Math.min(3, a.length), a.length)); new File(a[0]).mkdirs();
        String[] its = {"hunter_exam_goggles", "knight_of_the_shadow_ring", "kelpies_bridle", "dragon_satchel", "sorrows_edge", "aegis_of_the_abyss", "magebane_longsword", "marids_valor", "soul_shatter_blade", "arcanists_circlet"}; List<Object> many = new ArrayList<>(); for (int i = 0; i < 400; i++) many.add(its[i % its.length]);
        List<GachaWish.Win> ten = List.of(card("moonblade", 2), card("aurora_maid", 0), item(3, "dragon_satchel", "Dragon Satchel", "Relic", 1, false), card("shadow_ronin", 0), item(4, "sorrows_edge", "Sorrow's Edge", "Relic", 1, false), item(3, "dragon_satchel", "Iron Block", "", 3, true), card("cinder_sage", 2), card("ravenshot", 0), card("celestial_lancer", 1), card("eclipse_queen", 0));
        Map<String, Draw> d = new LinkedHashMap<>(); double N = 1000;
        d.put("gate", p -> { p.since = N - 3; p.menu(N); }); d.put("gate_ultimate", p -> { p.m.cooldown = 0; p.mx = 295; p.my = 240; p.since = N - 3; p.menu(N); }); d.put("gate_wait", p -> { p.m.cooldown = 47; p.since = N - 3; p.menu(N); });
        d.put("followers", p -> { p.tab = 1; p.since = N - 3; p.menu(N); }); d.put("followers_scrolled", p -> { p.tab = 1; p.since = N - 3; p.menu(N); p.scroll = 330; p.m.selected = 5; p.menu(N); }); d.put("prizes", p -> { p.tab = 2; p.group = 1; p.since = N - 3; p.menu(N); }); d.put("prizes_ultimate", p -> { p.tab = 2; p.since = N - 3; p.menu(N); }); d.put("sheet", p -> { p.tab = 1; p.since = N - 3; p.openSheet(3, N - 2); p.menu(N); });
        d.put("spin_ultimate", p -> p.wish(at(ten, 0, .7), N)); d.put("fall_a", p -> p.wish(at(ten, 1, 1.4), N)); d.put("fall_b", p -> p.wish(at(ten, 1, 2.6), N)); d.put("reveal_back_ultimate", p -> p.wish(at(ten, 2, .5), N));
        d.put("reveal_card_ultimate", p -> p.wish(at(ten, 10, 3.4), N)); d.put("reveal_item", p -> p.wish(at(ten, 6, 3.4), N)); d.put("reveal_sr", p -> p.wish(at(ten, 2, 3.4), N)); d.put("summary_ultimate", p -> p.wish(at(ten, 99, 2.4), N)); d.put("summary_one", p -> p.wish(at(List.of(ten.get(5)), 99, 2.4), N));
        for (var e : d.entrySet()) {
            if (!only.isEmpty() && !only.contains(e.getKey())) continue;
            GachaPreview c = new GachaPreview(w, h); GachaPages p = new GachaPages(c, model(e.getKey().contains("ultimate"))); p.k.left = -c.ox / c.s; p.k.top = -c.oy / c.s; p.k.right = 480 + c.ox / c.s; p.k.bottom = 270 + c.oy / c.s;
            for (String g : new String[]{"All", "Relics", "Minecraft", "Tensura", "Mod items", "Passive cores", "Hero weapons", "Beast Wills"}) { if (p.groups.isEmpty()) p.groups = new ArrayList<>(); p.groups.add(new GachaModel.Group(g, many)); }
            e.getValue().draw(p); BufferedImage i = new BufferedImage(w, h, 1); for (int j = 0; j < w * h; j++) i.setRGB(j % w, j / w, (int) c.px[j * 3] << 16 | (int) c.px[j * 3 + 1] << 8 | (int) c.px[j * 3 + 2]); ImageIO.write(i, "png", new File(a[0], e.getKey() + ".png")); System.out.println(e.getKey() + ": " + c.quads + " quads, " + c.runs + " draw calls" + (p.tip.isEmpty() ? "" : ", tip " + p.tip));
        }
        System.exit(0);
    }
    /** A show that ends its {@code clicks}-th step {@code t} seconds ago (99 = the last picture). */
    static GachaWish at(List<GachaWish.Win> l, int clicks, double t) { GachaWish w = new GachaWish(l, false, 1000 - t); if (clicks == 99) w.skip(1000 - t); else for (int i = 0; i < clicks; i++) w.click(1000 - t); return w; }
}
