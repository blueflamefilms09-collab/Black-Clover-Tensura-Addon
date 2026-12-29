package com.newuniverse.nusmp.client.cloak;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.ui.art.ArtInk;
import com.newuniverse.nusmp.cloak.CloakCores;
import com.newuniverse.nusmp.cloak.CloakRules;
import com.newuniverse.nusmp.cloak.SquadGear;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

import static com.newuniverse.nusmp.client.ui.art.ArtInk.*;

/** The Cloak Table screen (look: tools/cloak_ui): a tailor's bench. Linen cards for the cut, spools and buttons for the colours, an embroidery hoop for the badge, three leather pockets for cores, a needle to sew. Pure numbers, no game class. About 900 quads a frame, only for the player looking at it. */
final class CloakPages {
    static final int NOTHING = 0, LESS = 1, MORE = 2, SPOOL = 3, DYE = 4, CELL = 5, READY = 6, CLEAR = 7, FLIP = 8, SEW = 9, POCKET = 10, CORE = 11, HOOD = 12, MODE = 13, BACK = 14, TAKE = 15, GEAR = 16, SQUAD = 17, PIECE = 18, PAGE = 19;
    static final int SHOWN = 30;
    /** One core that can go in: {@code item} for the canvas, {@code does}: its effect in words. */
    record Core(String id, Object item, String name, String does, int have) {}

    private static final Sheet WOOD = new Sheet("cloak_table/wood", 1, 1), BASE = new Sheet("cloak_table/base", 1, 1), BITS = new Sheet("cloak_table/bits", CloakAtlas.W, CloakAtlas.H);
    private static final int INK = 0x462A1C, SOFT = 0x765030, CREAM = 0xFFF0D4, GOOD = 0x96E28C, BAD = 0xFF8A74;
    private static final String[] KINDS = {"shape", "pattern", "collar", "clasp"}, SPOOLS = {"cloth", "trim", "lining", "thread"};
    /** The dyes as they lie on the table, light to dark and round the colour wheel; as numbers of the game. */
    static final int[] ORDER = {0, 8, 7, 15, 12, 14, 1, 4, 5, 13, 9, 3, 11, 10, 2, 6};
    /** The first shade of each dye on a cloak's cloth, in the game's order. */
    static final int[] RGB = {0xE9ECEC, 0xE07A22, 0xC04FB8, 0x4FB4DC, 0xE8BD3A, 0x7FC31F, 0xEC8FAE, 0x474F52, 0x9D9D97, 0x1B9A9C, 0x6B4496, 0x2F55AD, 0x7A4B2C, 0x5B8B46, 0xAD262E, 0x23222B};

    final ArtInk k;
    final UnaryOperator<String> say;
    double mx = -1, my = -1;
    int cut = CloakRules.PLAIN, spool, open = -1, scroll;                              // spool: the colour the buttons change; open: the pocket being filled, -1 none
    long badge;
    final List<String> cores = new ArrayList<>();                                     // what is in the pockets
    List<Core> all = List.of();                                                       // every core the player could put in
    boolean change, canChange;                                                        // the cloak in the hand is changed / there is one
    int most = 3, wool, string, haveWool, haveString, lacking;                        // lacking: dyes and cores that are not there
    TreeSet<Integer> dyes = new TreeSet<>(), noDye = new TreeSet<>();                 // what sewing takes, and what of it is missing
    int needCores, haveCores;
    Object[] icons = new Object[4];                                                   // wool, string, dye, core
    double sewn = -9;
    boolean gear, gearOn;                                                             // the squad armour page is open / the server allows it
    int squad = -1; String squadName = "", captain = "";
    /** A material of a piece: how many of it are needed and there. */
    record Mat(String name, int have, int need) {}
    record Piece(Object item, String name, List<Mat> mats) { boolean ready() { return mats.stream().allMatch(m -> m.have >= m.need); } }
    List<Piece> pieces = List.of();
    List<String> tip = List.of();

    CloakPages(GachaCanvas c, UnaryOperator<String> say) { this.say = say; k = new ArtInk(c, new Letters(new Sheet("cloak_table/letters", CloakAtlas.LW, CloakAtlas.LH), CloakAtlas.SIZE, CloakAtlas.CAP, CloakAtlas.SPACE, CloakAtlas.FONT)); }

    private String word(String key) { return say.apply("cloak.anime_multiverse." + key); }
    Core core(String id) { for (Core c : all) if (c.id.equals(id)) return c; return null; }
    /** The cores for the open pocket: not one that is in already, nor one whose effect is. */
    List<Core> offered() { return all.stream().filter(c -> c.have > 0 && !cores.contains(c.id) && cores.stream().noneMatch(i -> cores.indexOf(i) != open && CloakCores.of(i).bonus() == CloakCores.of(c.id).bonus())).toList(); }
    boolean enough() { return haveWool >= wool && haveString >= string && lacking == 0; }

    // ---------------------------------------------------------------- the mouse
    private boolean in(double x, double y, double w, double h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    private static double dyeX(int i) { return 354.5 + i % 8 * 14.4; }
    private static double dyeY(int i) { return 84 + i / 8 * 12; }
    /** The square of the hoop under the mouse, or -1. */
    int square() { return open < 0 && in(358.6, 132.6, 40.8, 40.8) ? (int) ((my - 132.6) / 5.1) * 8 + (int) ((mx - 358.6) / 5.1) : -1; }
    /** What lies under the mouse: kind * 1000 + number. */
    int hit() {
        if (gearOn && in(146, 196, 52, 18)) return GEAR * 1000;
        if (gear) {
            if (in(349, 40, 14, 14)) return SQUAD * 1000; if (in(449, 40, 14, 14)) return SQUAD * 1000 + 1;
            for (int i = 0; i < pieces.size(); i++) if (in(349, 61 + i * 37, 114, 35)) return PIECE * 1000 + i;
            return NOTHING;
        }
        for (int i = 0; i < 4; i++) if (in(21, 55 + i * 40, 108, 34)) return (mx < 75 ? LESS : MORE) * 1000 + i;
        if (canChange && in(21, 212, 108, 11)) return MODE * 1000;
        if (CloakRules.hooded(cut) && in(190, 34, 50, 17)) return HOOD * 1000;
        for (int i = 0; i < most; i++) if (in(150, 62 + i * 41, 32, 32)) return POCKET * 1000 + i;
        if (in(236, 236, 220, 22)) return SEW * 1000;
        if (open >= 0) {
            if (offered().size() > SHOWN) { if (in(422, 38, 13, 14)) return PAGE * 1000; if (in(453, 38, 13, 14)) return PAGE * 1000 + 1; }
            if (in(352, 199, 50, 18) && open < cores.size()) return TAKE * 1000; if (in(410, 199, 50, 18)) return BACK * 1000;
            int n = offered().size(); for (int i = 0; i < SHOWN && i + scroll < n; i++) if (in(350.5 + i % 6 * 18.6, 56 + i / 6 * 18.6, 17.5, 17.5)) return CORE * 1000 + i + scroll;
            return NOTHING;
        }
        for (int i = 0; i < 4; i++) if (in(349 + i * 28.5, 49, 27, 26)) return SPOOL * 1000 + i;
        for (int i = 0; i < 16; i++) if (Math.hypot(mx - dyeX(i), my - dyeY(i)) < 6) return DYE * 1000 + ORDER[i];
        int s = square(); if (s >= 0) return CELL * 1000 + s;
        for (int i = 0; i < 8; i++) if (in(421 + i % 2 * 19, 116.5 + i / 2 * 17, 16, 15.5)) return READY * 1000 + i;
        return in(352, 194, 50, 20) ? CLEAR * 1000 : in(410, 194, 50, 20) ? FLIP * 1000 : NOTHING;
    }
    /** What a click on the bench does by itself; true if the design changed. Sewing and the hand are the screen's. */
    boolean press(int hit) {
        int kind = hit / 1000, n = hit % 1000; int cut0 = cut; long badge0 = badge; List<String> cores0 = List.copyOf(cores);
        switch (kind) {
            case LESS, MORE -> { int c = CloakRules.count(n); cut = CloakRules.clean(CloakRules.with(cut, n, (CloakRules.get(cut, n) + (kind == MORE ? 1 : c - 1)) % c)); }
            case SPOOL -> spool = n;
            case DYE -> cut = CloakRules.with(cut, CloakRules.CLOTH + spool, n);
            case CELL -> badge ^= 1L << n;
            case READY -> badge = CloakRules.READY[n];
            case CLEAR -> badge = 0;
            case FLIP -> badge = CloakRules.flip(badge);
            case HOOD -> cut = CloakRules.with(cut, CloakRules.UP, 1 - CloakRules.get(cut, CloakRules.UP));
            case POCKET -> { open = open == n ? -1 : Math.min(n, cores.size()); scroll = 0; }
            case BACK -> open = -1;
            case GEAR -> { gear = !gear; open = -1; }
            case SQUAD -> squad = (squad + (n == 0 ? SquadGear.squads() - 1 : 1)) % SquadGear.squads();
            case PAGE -> scroll = Math.max(0, Math.min(maxScroll(), scroll + (n == 0 ? -SHOWN : SHOWN)));
            case TAKE -> { cores.remove(open); open = -1; }
            case CORE -> { List<Core> l = offered(); if (n < l.size()) { if (open < cores.size()) cores.set(open, l.get(n).id); else cores.add(l.get(n).id); open = -1; } }
            default -> { }
        }
        return cut != cut0 || badge != badge0 || !cores.equals(cores0);
    }
    void scroll(int rows) { scroll = Math.max(0, Math.min(maxScroll(), scroll + rows * 6)); }
    private int maxScroll() { return (Math.max(0, offered().size() - SHOWN) + 5) / 6 * 6; }

    // ---------------------------------------------------------------- drawing
    /** A baked piece, its top left corner at (x, y). */
    private void bit(int[] r, float x, float y, int rgb, float a) { k.pic(BITS, false, x, y, r[2] / 4f, r[3] / 4f, r[0], r[1], r[2], r[3], rgb, a); }
    private void box(float x, float y, float w, float h, int rgb, float a) { int[] q = CloakAtlas.WHITE; k.pic(BITS, false, x, y, w, h, q[0] + 4, q[1] + 4, 4, 4, rgb, a); }
    private void orb(float x, float y, float r, int rgb, float a) { k.light(BITS, CloakAtlas.ORB, x, y, 2 * r, 2 * r, rgb, a); }
    private void button(float x, float y, String t, boolean on) { bit(CloakAtlas.BUTTON, x - 3, y - 3, on ? 0xFFFFFF : 0xE6DCCB, 1); k.ink(t, x + 25, y + 12.9f, 8, INK, 0, 1, 42); }

    void draw(double t) {
        int hit = hit(), kind = hit / 1000, n = hit % 1000; tip = List.of();
        float q = Math.max((k.right - k.left) / W, (k.bottom - k.top) / H); k.pic(WOOD, false, W / 2 - W / 2 * q, H / 2 - H / 2 * q, W * q, H * q, 0, 0, 1, 1, 0xFFFFFF, 1);
        k.pic(BASE, false, 0, 0, W, H, 0, 0, 1, 1, 0xFFFFFF, 1);
        k.text(word("title"), 240, 20.8f, 13, CREAM, 0, 1, 160);
        if (gearOn) button(148, 196, word(gear ? "gear_back" : "squad_gear"), kind == GEAR);
        if (gear) { gearPage(t, kind, n); return; }
        k.ink(word("cut"), 75, 48.3f, 9.5f, INK, 0, 1, 110);
        for (int i = 0; i < 4; i++) {
            float y = 55 + i * 40; boolean on = (kind == LESS || kind == MORE) && n == i; if (on) bit(CloakAtlas.LIT, 12, 46 + i * 40, 0xFFFFFF, 1);
            k.ink(word(KINDS[i]), 75, y + 13, 6.8f, SOFT, 0, 1, 70); k.ink(word(KINDS[i] + "." + CloakRules.NAMES[i][CloakRules.get(cut, i)]), 75, y + 25.4f, 9, INK, 0, 1, 74);
            int[] a = CloakAtlas.ARROW; float s = on && kind == LESS ? 1 : 0, r = on && kind == MORE ? 1 : 0;
            k.pic(BITS, false, 26 - s, y + 14, 8, 12, a[0], a[1], a[2], a[3], 0xFFFFFF, 1); k.pic(BITS, false, 116 + r, y + 14, 8, 12, a[0] + a[2], a[1], -a[2], a[3], 0xFFFFFF, 1);
        }
        if (canChange) k.ink(word(change ? "mode_change" : "mode_new"), 75, 217.8f, 6.4f, kind == MODE ? 0xC06A28 : SOFT, 0, 1, 104);
        if (CloakRules.hooded(cut)) button(190, 32, word(CloakRules.get(cut, CloakRules.UP) > 0 ? "lower_hood" : "raise_hood"), kind == HOOD);
        pockets(t, kind == POCKET ? n : -1);
        k.text(word("turn"), 240, 224, 6.6f, 0xE8CCA4, 0, .85f, 90);
        if (open >= 0) picker(kind, n); else { colours(kind, n); hoop(kind, n); }
        cost(t, kind == SEW);
    }

    /** The squad's four pieces: the squad on the left cards, the pieces with what each takes on the right. */
    private void gearPage(double t, int kind, int over) {
        k.ink(word("squad"), 75, 48.3f, 9.5f, INK, 0, 1, 110);
        String[][] cards = {{word("squad_of"), squadName}, {word("captain"), captain}, {word("price"), word("price_is")}, {word("click"), word("click_is")}};
        for (int i = 0; i < 4; i++) { float y = 55 + i * 40; k.ink(cards[i][0], 75, y + 13, 6.8f, SOFT, 0, 1, 90); k.ink(cards[i][1], 75, y + 25.4f, 8.4f, INK, 0, 1, 100); }
        k.text(word("turn"), 240, 224, 6.6f, 0xE8CCA4, 0, .85f, 90);
        k.ink(squadName, 405, 48.3f, 9, INK, 0, 1, 82);
        int[] a = CloakAtlas.ARROW; float l = kind == SQUAD && over == 0 ? 1 : 0, r = kind == SQUAD && over == 1 ? 1 : 0;
        k.pic(BITS, false, 352 - l, 41, 7, 11, a[0], a[1], a[2], a[3], 0xFFFFFF, 1); k.pic(BITS, false, 452 + r, 41, 7, 11, a[0] + a[2], a[1], -a[2], a[3], 0xFFFFFF, 1);
        for (int i = 0; i < pieces.size(); i++) {
            Piece pc = pieces.get(i); float y = 61 + i * 37; boolean on = kind == PIECE && over == i, ready = pc.ready();
            if (on && ready) k.light(BITS, CloakAtlas.ORB, 406, y + 16, 140, 44, 0xFFBE5A, .5f);
            bit(on ? CloakAtlas.CELL_ON : CloakAtlas.CELL, 349, y + 7, 0xFFFFFF, 1); k.c.item(pc.item, 358.5f, y + 16.5f, 15);
            k.ink(pc.name, 371, y + 9, 6.6f, INK, -1, 1, 90);
            for (int j = 0; j < Math.min(3, pc.mats.size()); j++) { Mat m = pc.mats.get(j); k.ink(Math.min(m.have, m.need) + "/" + m.need + " " + m.name, 371, y + 17.5f + j * 7.6f, 6, m.have >= m.need ? 0x2F6B34 : 0xA8342A, -1, 1, 90); }
            if (on) { List<String> tl = new ArrayList<>(); tl.add(pc.name); for (Mat m : pc.mats) tl.add(Math.min(m.have, m.need) + " / " + m.need + "  " + m.name); if (!ready) tl.add(word("missing")); tip = tl; }
        }
        k.text(word("squad_note"), 123, 250, 7.4f, 0xFAE6C4, 0, 1, 196);
        k.ink(word("squad_hint"), 338, 251, 9.5f, 0x301C18, 0, 1, 150);
    }

    private void pockets(double t, int over) {
        for (int i = 0; i < most; i++) {
            float y = 62 + i * 41; boolean full = i < cores.size(); if (over == i || open == i) k.light(BITS, CloakAtlas.POCKET_ON, 166, y + 16, 50, 50, 0xFFFFFF, over == i ? .9f : .6f);
            bit(CloakAtlas.POCKET, 147, y - 3, 0xFFFFFF, 1);
            if (!full) { if (i == cores.size()) k.text("+", 166, y + 20.6f, 13, 0xD6A868, 0, .55f + .25f * sin(t * 2.4), 20); continue; }
            Core c = core(cores.get(i)); orb(166, y + 16, 15, 0xFFB45C, .34f + .10f * sin(t * 2 + i * 2)); if (c == null) continue;
            k.c.item(c.item, 166, y + 16, 15); if (over == i) tip = List.of(c.name, c.does);
        }
        if (over >= cores.size()) tip = List.of(word("pocket"), word("pocket_tip"));
    }

    private void picker(int kind, int over) {
        k.ink(word("cores"), 405, 48.3f, 9.5f, INK, 0, 1, 110); List<Core> l = offered();
        if (l.isEmpty()) { String[] w = word("no_cores").split("\\|"); for (int i = 0; i < w.length; i++) k.ink(w[i], 405, 84 + i * 11, 7.4f, SOFT, 0, 1, 108); }
        for (int i = 0; i < SHOWN && i + scroll < l.size(); i++) {
            Core c = l.get(i + scroll); float x = 350.5f + i % 6 * 18.6f, y = 56 + i / 6 * 18.6f; boolean on = kind == CORE && over == i + scroll;
            bit(CloakAtlas.CELL, x - 1, y - 1, 0xFFFFFF, 1); if (on) bit(CloakAtlas.CELL_ON, x - 2, y - 2, 0xFFFFFF, 1); k.c.item(c.item, x + 8.5f, y + 8.5f, 13);
        }
        Core c = kind == CORE && over < l.size() ? l.get(over) : open < cores.size() ? core(cores.get(open)) : null;
        if (c != null) { k.ink(c.name, 405, 161, 8, INK, 0, 1, 112); List<String> w = wrap(c.does, 6.8f, 112); for (int i = 0; i < Math.min(3, w.size()); i++) k.ink(w.get(i), 405, 171 + i * 8.6f, 6.8f, 0x2C6E74, 0, 1, 114); }
        else if (!l.isEmpty()) k.ink(word("one_each"), 405, 171, 6.8f, SOFT, 0, 1, 112);
        if (l.size() > SHOWN) {      // the page, with an arrow on each side to flip it (the wheel still moves a row)
            k.ink(((scroll + SHOWN - 1) / SHOWN + 1) + " / " + ((maxScroll() + SHOWN - 1) / SHOWN + 1), 444, 48, 6.4f, SOFT, 0, 1, 20);
            int[] a = CloakAtlas.ARROW; float lf = kind == PAGE && over == 0 ? 1 : 0, rt = kind == PAGE && over == 1 ? 1 : 0;
            k.pic(BITS, false, 426 - lf, 40.5f, 6, 9, a[0], a[1], a[2], a[3], 0xFFFFFF, 1); k.pic(BITS, false, 456 + rt, 40.5f, 6, 9, a[0] + a[2], a[1], -a[2], a[3], 0xFFFFFF, 1);
        }
        if (open < cores.size()) button(352, 198, word("take_out"), kind == TAKE); button(410, 198, word("back"), kind == BACK);
    }
    List<String> wrap(String s, float size, float room) {
        List<String> out = new ArrayList<>(); String line = "";
        for (String w : s.split(" ")) { String next = line.isEmpty() ? w : line + " " + w; if (!line.isEmpty() && k.width(next, size) > room) { out.add(line); line = w; } else line = next; }
        out.add(line); return out;
    }

    private void colours(int kind, int over) {
        k.ink(word("colours"), 405, 47.4f, 9.5f, INK, 0, 1, 110);
        for (int i = 0; i < 4; i++) {
            float x = 362 + i * 28.5f; if (i == spool) k.light(BITS, CloakAtlas.ORB, x, 60, 34, 34, 0xFFB648, .8f); else if (kind == SPOOL && over == i) k.light(BITS, CloakAtlas.ORB, x, 60, 30, 30, 0xFFB648, .4f);
            bit(CloakAtlas.SPOOL, x - 7, 52, 0xFFFFFF, 1); bit(CloakAtlas.THREAD, x - 6, 54, bright(RGB[CloakRules.get(cut, CloakRules.CLOTH + i)]), 1); k.ink(word(SPOOLS[i]), x, 75, 6.4f, i == spool ? INK : SOFT, 0, 1, 28);
        }
        int now = CloakRules.get(cut, CloakRules.CLOTH + spool);
        for (int i = 0; i < 16; i++) {
            float x = (float) dyeX(i), y = (float) dyeY(i); boolean on = kind == DYE && over == ORDER[i];
            bit(CloakAtlas.DYE, x - 5.5f, y - 6 - (on ? .7f : 0), RGB[ORDER[i]], 1); if (ORDER[i] == now) bit(CloakAtlas.DYE_ON, x - 7.5f, y - 7.5f, 0xFFFFFF, 1);
            if (on) tip = List.of(say.apply("color.minecraft." + CloakRules.DYES[ORDER[i]]));
        }
    }
    /** Dark dyes are lifted a little, so a spool still looks round. */
    private static int bright(int rgb) { return mix(rgb, 0xFFFFFF, .14f); }

    private void hoop(int kind, int over) {
        k.ink(word("badge"), 405, 112.4f, 9.5f, INK, 0, 1, 110); int cloth = mix(RGB[CloakRules.get(cut, CloakRules.CLOTH)], 0xFFFFFF, .07f), thread = RGB[CloakRules.get(cut, CloakRules.THREAD)];
        bit(CloakAtlas.HOOP, 346, 116, 0xFFFFFF, 1); bit(CloakAtlas.CLOTH, 350, 124, cloth, 1); int line = mix(cloth, lum(cloth) > 110 ? 0 : 0xFFFFFF, .22f);
        for (int i = 0; i <= 8; i++) { box(358.6f + i * 5.1f - .12f, 132.6f, .24f, 40.8f, line, .8f); box(358.6f, 132.6f + i * 5.1f - .12f, 40.8f, .24f, line, .8f); }
        for (int i = 0; i < 64; i++) if ((badge >>> i & 1) != 0) bit(CloakAtlas.STITCH, 358.65f + i % 8 * 5.1f, 132.65f + i / 8 * 5.1f, mix(thread, 0xFFFFFF, .1f), 1);
        if (kind == CELL) box(358.6f + over % 8 * 5.1f, 132.6f + over / 8 * 5.1f, 5.1f, 5.1f, 0xFFE2A0, .45f);
        for (int i = 0; i < 8; i++) {
            float x = 421 + i % 2 * 19, y = 116 + i / 2 * 17; bit(CloakAtlas.READY, x, y, 0xFFFFFF, 1); if (CloakRules.READY[i] == badge || kind == READY && over == i) bit(CloakAtlas.READY_ON, x - 1, y - 1, 0xFFFFFF, CloakRules.READY[i] == badge ? 1 : .5f);
            for (int j = 0; j < 64; j++) if ((CloakRules.READY[i] >>> j & 1) != 0) box(x + 2.8f + j % 8 * 1.3f, y + 2.8f + j / 8 * 1.3f, 1.2f, 1.2f, 0xF4D68C, 1);
        }
        button(352, 194, word("clear"), kind == CLEAR); button(410, 194, word("flip"), kind == FLIP);
    }
    private static int lum(int c) { return ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10; }

    private void cost(double t, boolean over) {
        int lackDye = noDye.size(); int[] need = {wool, string, dyes.size(), needCores}, have = {Math.min(haveWool, wool), Math.min(haveString, string), dyes.size() - lackDye, haveCores}; String[] name = {"wool", "string", "dyes", "cores"};
        for (int i = 0; i < 4; i++) {
            float x = 18 + i * 52.5f; bit(CloakAtlas.SLOT, x, 237, 0xFFFFFF, 1); if (icons[i] != null) k.c.item(icons[i], x + 10, 247, 13);
            k.text(word(name[i]), x + 21.5f, 245.6f, 6.6f, 0xFAE6C4, -1, 1, 29); k.text(have[i] + " / " + need[i], x + 21.5f, 254.4f, 6.8f, have[i] >= need[i] ? GOOD : BAD, -1, 1, 29);
            if (i == 2 && !dyes.isEmpty() && in(x, 236, 50, 22)) { List<String> l = new ArrayList<>(); for (int d : dyes) l.add((noDye.contains(d) ? "- " : "+ ") + say.apply("color.minecraft." + CloakRules.DYES[d])); tip = l; }
        }
        boolean ok = enough(); float s = clamp((float) (1 - (t - sewn) / .9)); if (ok) k.light(BITS, CloakAtlas.ORB, 346, 247, 250, 44, 0xFFBE5A, (over ? .42f : .2f + .05f * sin(t * 2.2)) + s);
        k.ink(word(change ? "sew_change" : "sew"), 338, 251, 11.5f, ok ? 0x301C18 : 0x6C6668, 0, 1, 150); if (over && !ok) tip = List.of(word("missing"));
        int c = bright(RGB[CloakRules.get(cut, CloakRules.THREAD)]); float px = 434, py = 247;                       // the thread through the eye, in the badge's colour
        for (int i = 1; i <= 22; i++) { float u = i / 22f * 1.25f, x = 434 + 30 * u, y = 247 - (13 + 3 * s) * sin(u * (5 - 7 * s + .35 * sin(t * 1.3))) * (1 - u * .2f); segment(px, py, x, y, c); px = x; py = y; }
    }
    private void segment(float x0, float y0, float x1, float y1, int c) {
        float dx = x1 - x0, dy = y1 - y0, l = Math.max(.01f, (float) Math.hypot(dx, dy)), nx = -dy / l * .95f, ny = dx / l * .95f, u = (CloakAtlas.WHITE[0] + 8f) / CloakAtlas.W, v = (CloakAtlas.WHITE[1] + 8f) / CloakAtlas.H; int hi = 0xFF000000 | mix(c, 0xFFFFFF, .3f), lo = 0xFF000000 | mix(c, 0, .35f);
        dx /= l * 3; dy /= l * 3; k.c.quad(BITS.tex(), false, new float[]{x0 - nx - dx, x0 + nx - dx, x1 + nx + dx, x1 - nx + dx}, new float[]{y0 - ny - dy, y0 + ny - dy, y1 + ny + dy, y1 - ny + dy}, u, v, u, v, hi, lo, lo, hi);
    }
}
