package com.newuniverse.nusmp.client.gacha.menu;

import com.newuniverse.nusmp.gacha.GachaCardInfo;
import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaRules;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import static com.newuniverse.nusmp.client.gacha.menu.GachaInk.*;

/** The pages of the Gacha menu, drawn with {@link GachaInk}: the gate, the followers, the prizes, a card's abilities, and the show after a roll. It also notes where the buttons are; the screen asks {@link #hit}. No game class. */
final class GachaPages {
    static final int GATE = 0, FOLLOWERS = 1, PRIZES = 2;
    /** What a click can mean. */
    static final int TAB = 1, ROLL = 2, WIDE = 3, CARD = 4, SUMMON = 5, ORDER = 6, SHEET = 7, FILTER = 8, GROUP = 9, AGAIN = 10, DONE = 11, MUSIC = 12, SOUNDS = 13, CLOSE = 14, INSIDE = 15;
    private static final float GX = 240, GY = 107;
    private static final String[] TABS = {"The Gate", "Followers", "Prizes"}, ORDERS = {"Follow", "Guard", "Assist", "Stay"}, ROLE = {"Warrior", "Mage", "Archer", "Tank", "Healer"}, LOUD = {"off", "quiet", "on"};
    private static final int[] FILTERS = {-1, 3, 4, 5, 6, 7};

    final GachaInk k;
    final GachaModel m;
    float mx = -999, my = -999;             // the mouse, in menu units
    int tab, filter = -1, group, sheet = -1;
    float scroll, sheetScroll;              // pixels of the list hidden above
    private float scrollMax, sheetMax;
    double since;                           // when this page was opened
    List<GachaModel.Group> groups = List.of();
    Object hoverItem;                       // the stack under the mouse, for the game's own tooltip
    final List<String> tip = new ArrayList<>();
    private final int[] zone = new int[256];
    private final float[] area = new float[512];
    private int zones;

    GachaPages(GachaCanvas c, GachaModel m) { k = new GachaInk(c); this.m = m; }

    // ---------------------------------------------------------------- buttons
    private boolean over(float x, float y, float w, float h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    /** Notes a button (the last one noted wins) and tells whether the mouse is on it. */
    private boolean zone(int what, int arg, float x, float y, float w, float h) {
        if (zones < 128) { zone[zones * 2] = what; zone[zones * 2 + 1] = arg; area[zones * 4] = x; area[zones * 4 + 1] = y; area[zones * 4 + 2] = w; area[zones * 4 + 3] = h; zones++; }
        return over(x, y, w, h);
    }
    /** what * 1000 + argument of the button there, or -1. */
    int hit(float x, float y) { for (int i = zones - 1; i >= 0; i--) if (x >= area[i * 4] && x < area[i * 4] + area[i * 4 + 2] && y >= area[i * 4 + 1] && y < area[i * 4 + 1] + area[i * 4 + 3]) return zone[i * 2] * 1000 + zone[i * 2 + 1]; return -1; }
    private boolean button(int what, int arg, float cx, float cy, float w, float h, String t, float size, boolean on) {
        boolean o = zone(what, arg, cx - w / 2, cy - h / 2, w, h); plaque(cx, cy, w, h, t, null, null, on || o, size, -1, false, 1); return o;
    }
    private void plaque(float cx, float cy, float w, float h, String t, String sub, int[] subInk, boolean hot, float size, float shine, boolean gems, float a) {
        if (hot) k.glowPlate(cx, cy, w, h, k.lit(), .62f * a);
        k.plate(cx, cy, w, h, hot, a); float th = size * .72f + (sub != null ? 5.4f * .72f + 4.2f : 0), y = cy - th / 2;
        k.text(t, cx, y, size, GOLD, 0, a, w - h * .55f - 3); if (shine >= 0) k.shine(t, cx, y, size, shine);
        if (sub != null) k.text(sub, cx, y + size * .72f + 4.2f, 5.4f, subInk, 0, a, w - h * .7f);
        if (gems) for (int q = -1; q < 2; q += 2) k.gem(k.deco(), cx + q * (w / 2 - .4f), cy, 10, a);
    }

    // ---------------------------------------------------------------- one frame of the menu
    void menu(double now) {
        frame(now); float t = (float) (now - since);
        switch (tab) { case FOLLOWERS -> followers(t); case PRIZES -> prizes(t); default -> gate(t); }
        if (sheet >= 0) sheet((float) (now - sheetSince));
    }
    double sheetSince;
    private void frame(double now) { zones = 0; tip.clear(); hoverItem = null; k.clock = now; k.ult = m.ultimate; k.alpha = 1; }

    private void shell(float e) {
        k.corners(e, 58);
        for (int i = 0; i < 3; i++) if (button(TAB, i, 152 + 88 * i, 17 - (1 - e) * 20, 82, 17, TABS[i], 6.4f, i == tab) && i == PRIZES) tip.add("Everything the Gacha can give");
        loud(1);
    }
    /** The two small icons that make the music and the sounds quiet or silent. */
    private void loud(float a) {
        int[][] n = {GachaMenuAtlas.NOTE_0, GachaMenuAtlas.NOTE_1, GachaMenuAtlas.NOTE_2}, h = {GachaMenuAtlas.HORN_0, GachaMenuAtlas.HORN_1, GachaMenuAtlas.HORN_2};
        boolean o = zone(MUSIC, 0, 386, 10, 15, 15); if (o) { k.orb(12, k.lit(), 393.5f, 17.5f, .8f); tip.add("Music: " + LOUD[m.music]); tip.add("Click to change"); } k.put(n[m.music], 393.5f, 17.5f, 12, 12, a);
        o = zone(SOUNDS, 0, 402, 10, 15, 15); if (o) { k.orb(12, k.lit(), 409.5f, 17.5f, .8f); tip.add("Sounds: " + LOUD[m.sounds]); tip.add("Click to change"); } k.put(h[m.sounds], 409.5f, 17.5f, 12, 12, a);
    }

    // ---------------------------------------------------------------- the gate
    private void gate(float s) {
        double t = k.clock; float q = s / 1.4f, e = ease(q * 1.4f - .2f); k.sky();
        if (m.ultimate) k.rays(PRISM, GX, GY, t, .95f);
        k.gate(GX, GY, 150 * (.86f + .14f * ease(q * 1.3f)), 0, 0, 0);
        float x = 16 - (1 - e) * 130, y = 60; int n = m.pity.length;
        k.panel(x, y, 104, 17 + Math.max(1, n) * 24, "Guaranteed", 1); y += 17;
        for (int[] p : m.pity) {
            int r = p[0], c = COL[r]; k.gem(r, x + 15, y + 7.6f, 17, 1); k.orb(8, c, x + 15, y + 7.6f, .28f + .12f * sin(t * 2 + y)); k.text(NAME[r], x + 27, y + 1, 7, k.ink(c), -1); k.text("in " + Math.max(1, p[2] - p[1]), x + 95, y + 1.6f, 6.2f, PEARL, 1);
            k.bar(x + 27, y + 10, 68, 4, p[1] / (float) p[2] * ease(q * 1.6f - .5f), c); if (over(x + 4, y - 2, 96, 22)) { tip.add("One of your next " + Math.max(1, p[2] - p[1]) + " rolls"); tip.add("is sure to be " + NAME[r] + " or better"); } y += 24;
        }
        x = 360 + (1 - e) * 130; y = 60; k.panel(x, y, 104, 106, "Your luck", 1); y += 18;
        k.text("Rolls", x + 10, y, 6.2f, DIM, -1); k.text(m.rolls + " / " + m.rollCap, x + 94, y, 6.2f, PEARL, 1); k.bar(x + 10, y + 8.4f, 84, 4, m.rolls / (float) Math.max(1, m.rollCap) * ease(q * 1.6f - .5f), 0xFFC85A); y += 21;
        k.text("Magicule", x + 10, y, 6.2f, DIM, -1); k.text(GachaModel.num(m.mana), x + 94, y, 6.2f, PEARL, 1); k.bar(x + 10, y + 8.4f, 84, 4, (float) (m.mana / Math.max(1, m.maxMana)) * ease(q * 1.6f - .5f), 0x5ABEFF); y += 21;
        k.text("Fate Shards", x + 10, y, 6.2f, DIM, -1); k.text(GachaModel.num(m.shards), x + 94, y, 7, k.ink(0xFF96E1), 1); if (over(x + 6, y - 3, 92, 12)) tip.add("From followers you win a second time"); y += 14;
        boolean w = zone(WIDE, 0, x + 6, y - 3, 92, 20); k.text("Open Density", x + 10, y, 6.2f, w ? GOLD : PEARL, -1); k.text("3x the price", x + 10, y + 9, 5.4f, DIM, -1);
        k.bar(x + 72, y + 5, 22, 9, m.wide ? 1 : 0, 0x46C896); k.gem(m.wide ? 5 : -1, x + 72 + (m.wide ? 18 : 4), y + 9.5f, 12, 1);
        if (w) { tip.add("Open Density: " + (m.wide ? "on" : "off")); tip.add("Draw as if at the richest place,"); tip.add("for three times the magicule"); }
        k.arc(GX, GY, 91, 31, 149, e * .8f); for (int a = 31; a < 150; a += 118) k.core(3.4f, 0xFFD682, GX + 91 * cos(Math.toRadians(a)), GY + 91 * sin(Math.toRadians(a)), e);
        int[] six = {2, 3, 4, 5, 6, 8};
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(90 + (2.5 - i) * 19); float gx = GX + 91 * cos(a), gy = GY + 91 * sin(a); int r = m.ultimate ? six[i] : 3; boolean on = i < m.density && q * 1.8f > .7f + i * .13f;
            if (on) k.orb(12, COL[r], gx, gy, .75f + .25f * sin(t * 2.4 - i * .7)); k.gem(on ? r : -1, gx, gy, 19, 1); if (i < m.density) k.spark(15, 0xFFFFFF, gx, gy, 1 - Math.abs((q * 1.8f - .7f - i * .13f) * 6 - .5f));
        }
        k.text("Mana density " + m.density + " of 6", GX, GY + 107, 6.6f, PEARL, 0, e, 200);
        if (over(GX - 90, GY + 60, 180, 58)) { tip.add("Best win here: " + NAME[m.best]); if (m.density < 6) tip.add("Higher ones need a richer place or luck"); }
        float dy = (1 - e) * 60; roll(1, GX - 55, 240 + dy); roll(10, GX + 55, 240 + dy); shell(e);
    }
    private void roll(int n, float cx, float cy) {
        boolean o = zone(ROLL, n, cx - 50, cy - 14.5f, 100, 29); String no = m.blocked(n);
        plaque(cx, cy, 100, 29, n > 1 ? "Roll x10" : "Roll x1", no != null ? no : m.price(n), no != null ? RED : PEARL, o && no == null, 8.2f, n > 1 && no == null ? (float) (k.clock * .38 % 1.6) : -1, true, no != null ? .8f : 1);
        if (o && n > 1 && m.tenPays < 10) tip.add("Ten rolls for the price of " + m.tenPays);
    }

    // ---------------------------------------------------------------- the followers
    /** The cards of the open filter: by rarity, in their old order inside it. */
    List<Integer> shown() { return IntStream.range(0, GachaCards.ALL.size()).boxed().filter(i -> filter < 0 || rarity(i) == filter).sorted(Comparator.comparingInt(GachaPages::rarity)).toList(); }
    private static int rarity(int i) { return GachaCards.ALL.get(i).rarity().ordinal(); }
    private String art(int i) { return m.owns(i) ? "card:" + GachaCards.ALL.get(i).id() : "back:" + rarity(i); }
    /** The server does not let this card be summoned yet (server setting gachaWipCards). */
    private boolean later(int i) { return m.wip && GachaCards.isWip(i); }
    private void starRow(int i, float cx, float y, float r) { if (rarity(i) >= GachaRules.Rarity.UR.ordinal() || m.stars[i] > 0) k.stars(cx, y, Math.max(0, m.stars[i]), r); }

    private void followers(float s) {
        k.sky(); float q = s / 1.5f, e = ease(q * 1.5f), dx = -(1 - e) * 160, cx = 89 + dx; int i = Math.max(0, Math.min(GachaCards.ALL.size() - 1, m.selected)), r = rarity(i); GachaCards.Card c = GachaCards.ALL.get(i); boolean own = m.owns(i);
        k.panel(16 + dx, 36, 146, 218, null, 1); k.glow(cx, 110, 94, 131.6f, 6, COL[r], .75f + .25f * sin(k.clock * 2)); k.card(art(i), cx, 110, 94, 131.6f, 1);
        if (own) { starRow(i, cx, 179, 3.8f); k.text(c.name(), cx, 191, 9, GOLD, 0, 1, 132); k.text(NAME[r] + " " + ROLE[c.role()].toLowerCase(java.util.Locale.ROOT) + "  -  Level " + c.level(), cx, 202.5f, 5.4f, PEARL, 0, 1, 132); }
        else { k.text("Not won yet", cx, 191, 9, DIM, 0, 1, 132); k.text(NAME[r] + " follower", cx, 202.5f, 5.4f, DIM, 0, 1, 132); }
        boolean out = m.out(i); int wait = m.back(i); button(SUMMON, i, 57 + dx, 219, 62, 16, out ? "Recall" : later(i) ? "Coming soon" : wait > 0 ? "Back in " + GachaModel.time(wait) : "Summon", 6.4f, own && !out && wait == 0 && !later(i)); button(SHEET, i, 122 + dx, 219, 62, 16, "Abilities", 6.4f, false);
        for (int o = 0; o < 4; o++) button(ORDER, o, 40.5f + o * 32.4f + dx, 238, 31.6f, 13, ORDERS[o], 5, o == m.order);
        float x = 192.5f;
        for (int j = 0; j < FILTERS.length; j++) {
            int f = FILTERS[j], all = 0, have = 0; for (int u = 0; u < GachaCards.ALL.size(); u++) if (f < 0 || rarity(u) == f) { all++; if (m.owns(u)) have++; }
            float y = 46 - (1 - ease(q * 1.6f - j * .08f)) * 30; boolean o = zone(FILTER, f + 1, x - 23, y - 10, 46, 20); if (o || f == filter) k.glowPlate(x, y, 46, 20, k.lit(), .5f); k.plate(x, y, 46, 20, o || f == filter, 1);
            k.text(f < 0 ? "All" : NAME[f], x, y - 6.4f, 6.4f, f < 0 ? GOLD : k.ink(COL[f]), 0); k.text(have + "/" + all, x, y + 1.8f, 5, PEARL, 0); x += 49.4f;
        }
        k.panel(170, 60, 294, 194, null, e); List<Integer> l = shown(); int rows = (l.size() + 4) / 5; scrollMax = Math.max(0, rows * 94 - 188); scroll = Math.max(0, Math.min(scroll, scrollMax)); boolean in = over(172, 63, 290, 188);
        k.c.clip(170, 63, 294, 188); int drew = 0;
        for (int p = 0; p < l.size(); p++) {
            int id = l.get(p), rr = rarity(id); float y = 102 + p / 5 * 94 - scroll, a = ease(q * 2 - .4f - Math.min(9, p) * .07f); x = 203 + p % 5 * 57;
            if (y < 10 || y > 305 || a <= 0) continue;
            y += (1 - a) * 16; boolean sel = id == m.selected, o = in && over(x - 25, y - 33, 50, 84), have = m.owns(id); if (in) zone(CARD, id, x - 25, Math.max(63, y - 33), 50, Math.min(251, y + 51) - Math.max(63, y - 33)); float up = o ? 64 : 62;
            k.glow(x, y, 44.3f, 62, 4, sel ? 0xFFE8AA : COL[rr], (sel ? .8f + .15f * sin(k.clock * 3) : o ? .7f : have ? .4f : .12f) * a); k.card(art(id), x, y, up * 5 / 7, up, have ? a : a * .75f);
            if (!have) { k.text("Not won", x, y + 36, 5, DIM, 0, a, 54); continue; }
            starRow(id, x, y + 33.4f, 2.5f); k.text(GachaCards.ALL.get(id).name(), x, y + 41.4f, 5, k.ink(COL[rr]), 0, a, 54);
            if (m.out(id)) k.text("Out now", x, y + 48.4f, 4.8f, GREEN, 0, a, 54); else if (m.back(id) > 0) k.text("Back in " + GachaModel.time(m.back(id)), x, y + 48.4f, 4.8f, k.ink(0xFFBE78), 0, a, 54);
        }
        k.c.unclip(); rail(457, 68, 178, scroll, scrollMax); shell(e);
    }
    /** A thin gold rail that shows how far a list is scrolled. */
    private void rail(float x, float y, float h, float at, float max) { if (max <= 0) return; k.fill(x, y, 1, h, 0x9080C8, .5f); float len = Math.max(16, h * h / (h + max)), p = y + (h - len) * at / max; k.fill(x - .6f, p, 2.2f, len, 0xF0C060, 1); k.gem(k.deco(), x + .5f, p + len / 2, 8, 1); }
    void wheel(float d) { if (sheet >= 0) sheetScroll = Math.max(0, Math.min(sheetMax, sheetScroll - d * 18)); else if (tab == FOLLOWERS) scroll = Math.max(0, Math.min(scrollMax, scroll - d * 47)); else if (tab == PRIZES) scroll = Math.max(0, Math.min(scrollMax, scroll - d * 27.4f)); }
    /** The rail under the mouse is held: scrolls to it. True when the press was on it. */
    boolean drag(float x, float y, boolean held) {
        if (sheet >= 0 || tab == GATE || scrollMax <= 0 || !held && !(x >= 452 && x < 463 && y >= 62 && y < 250)) return false;
        float top = tab == FOLLOWERS ? 68 : 46, h = tab == FOLLOWERS ? 178 : 160; scroll = scrollMax * clamp((y - top - 8) / (h - 16)); return true;
    }

    // ---------------------------------------------------------------- the prizes
    private void prizes(float s) {
        k.sky(); float q = s / 1.5f, e = ease(q * 1.5f); k.panel(16 - (1 - e) * 130, 36, 104, 180, null, 1);
        for (int i = 0; i < groups.size() && i < 8; i++) if (button(GROUP, i, 68 - (1 - e) * 130, 54 + i * 20.6f, 88, 17, groups.get(i).name(), 5.8f, i == group)) tip.add(GachaModel.num(groups.get(i).stacks().size()) + " prizes");
        k.panel(126, 36, 338, 180, null, e); List<?> l = groups.isEmpty() ? List.of() : groups.get(Math.min(group, groups.size() - 1)).stacks(); int rows = (l.size() + 11) / 12; scrollMax = Math.max(0, rows * 27.4f - 164.4f); scroll = Math.max(0, Math.min(scroll, scrollMax));
        boolean in = over(134, 43.5f, 318, 165);
        if (e > .9f) {
            k.c.clip(126, 43, 338, 166); int first = Math.max(0, (int) (scroll / 27.4f)) * 12, last = Math.min(l.size(), first + 96);
            for (int i = first; i < last; i++) { float x = 147 + i % 12 * 26.4f, y = 57.2f + i / 12 * 27.4f - scroll; boolean o = in && over(x - 12, y - 12, 24, 24); k.slot(x, y, o); if (o) hoverItem = l.get(i); }
            for (int i = first; i < last; i++) k.c.item(l.get(i), 147 + i % 12 * 26.4f, 57.2f + i / 12 * 27.4f - scroll, 17);
            k.c.unclip();
        }
        rail(457, 46, 160, scroll, scrollMax); k.panel(16, 222, 448, 34, null, e); k.text("Your odds", 40, 230, 7.4f, GOLD, -1, e, 80); k.text("at full density", 40, 241, 5.2f, DIM, -1, e, 80);
        int rest = 10000, n = 0; for (int r = 1; r < m.rates.length; r++) { rest -= m.rates[r]; if (m.rates[r] > 0) n++; } if (rest > 0) n++;
        float x = 110, room = 336 / (10000 + n * 600f);          // every part gets a little extra width, so the rare ones can still be read
        for (int r = 0; r < m.rates.length; r++) { int p = r == 0 ? rest : m.rates[r]; if (p <= 0) continue; float w = (p + 600) * room; k.bar(x, 229, w - 1.5f, 11, 1, mix(COL[r], 0, .2f)); k.text(NAME[r], x + w / 2, 232.2f, 6, PEARL, 0, e, w - 6); k.text(p % 100 == 0 ? p / 100 + "%" : p / 100f + "%", x + w / 2, 243.6f, 5.6f, k.ink(COL[r]), 0, e, w + 2); x += w; }
        if (over(16, 222, 448, 34)) { tip.add("Most prizes are relics. Hero weapons"); tip.add("and Beast Wills are extremely rare"); }
        shell(e);
    }

    // ---------------------------------------------------------------- a card's abilities
    private void sheet(float s) {
        GachaCards.Card c = GachaCards.ALL.get(sheet); int r = rarity(sheet); float e = ease(s / .35f), x = 70, y = 22 + (1 - e) * 20; zones = 0; tip.clear(); hoverItem = null; k.fade(0x05030F, .62f * e); k.alpha = e;
        zone(CLOSE, 0, k.left, k.top, k.right - k.left, k.bottom - k.top); zone(INSIDE, 0, x, y, 340, 226); k.glow(240, y + 113, 340, 226, 7, COL[r], .35f); k.panel(x, y, 340, 226, null, 1);
        k.glow(x + 65, y + 82, 90, 126, 5, COL[r], .7f); k.card(art(sheet), x + 65, y + 82, 90, 126, 1); if (m.owns(sheet)) starRow(sheet, x + 65, y + 150, 3.6f);
        k.text(c.name(), x + 65, y + 165, 8.4f, GOLD, 0, 1, 108); k.text(NAME[r] + " " + ROLE[c.role()].toLowerCase(java.util.Locale.ROOT), x + 65, y + 176, 5.8f, k.ink(COL[r]), 0); k.text(m.owns(sheet) ? "Owned" : "Not won yet", x + 65, y + 185, 5.4f, m.owns(sheet) ? GREEN : DIM, 0);
        button(CLOSE, 0, x + 65, y + 206, 62, 16, "Close", 6.4f, false); float tx = x + 134, w = 190, ty = y + 14 - sheetScroll, h = 198; k.c.clip(tx - 4, y + 12, w + 12, h);
        for (GachaCardInfo.Line l : wrapped(w)) {
            boolean big = l.kind() == 0 || l.kind() == 2; float lh = l.kind() == 0 ? 13 : l.kind() == 2 ? 11 : 8.4f;
            if (ty > y - 6 && ty < y + 216) { if (big) k.text(l.text(), tx, ty + (l.kind() == 0 ? 4 : 3), l.kind() == 0 ? 7.2f : 6.2f, l.kind() == 0 ? k.ink(COL[r]) : GOLD, -1, 1, w); else k.plain(tidy(l.text()), tx, ty, 6.6f, l.kind() == 3 ? 0xC2C6E6 : 0xF0F0FF, e); }
            ty += lh;
        }
        k.c.unclip(); sheetMax = Math.max(0, ty + sheetScroll - (y + 14) - h + 4); rail(x + 330, y + 16, 190, sheetScroll, sheetMax); k.alpha = 1;
    }
    private List<GachaCardInfo.Line> lines = List.of();
    private int linesOf = -1;
    private List<GachaCardInfo.Line> wrapped(float w) {
        if (linesOf == sheet) return lines;
        List<GachaCardInfo.Line> out = new ArrayList<>(); linesOf = sheet;
        for (var l : GachaCardInfo.lines(GachaCards.ALL.get(sheet), sheet < m.stars.length ? Math.max(0, m.stars[sheet]) : 0)) {
            if (l.kind() == 0 || l.kind() == 2) {
                int b = l.kind() == 0 ? l.text().indexOf(" (") : -1; boolean split = b > 0 && width(tidy(l.text()), 7.2f) > w;
                if (!out.isEmpty() || l.kind() == 2) out.add(split ? new GachaCardInfo.Line(0, l.text().substring(0, b)) : l);
                if (!split) continue;
                l = new GachaCardInfo.Line(3, Character.toUpperCase(l.text().charAt(b + 2)) + l.text().substring(b + 3, l.text().length() - (l.text().endsWith(")") ? 1 : 0)));      // a long note behind a heading gets its own line
            }      // the first heading is the name, which stands under the card already
            StringBuilder b = new StringBuilder();
            for (String word : l.text().split(" ")) { if (b.length() > 0 && k.c.plainWidth(b + " " + word, 6.6f) > w) { out.add(new GachaCardInfo.Line(l.kind(), b.toString())); b.setLength(0); } b.append(b.length() > 0 ? " " : "").append(word); }
            out.add(new GachaCardInfo.Line(l.kind(), b.toString()));
        }
        return lines = out;
    }
    void openSheet(int card, double now) { sheet = card; linesOf = -1; sheetScroll = 0; sheetSince = now; }

    // ---------------------------------------------------------------- the show after a roll
    void wish(GachaWish w, double now) {
        frame(now); float t = w.time(now);
        switch (w.step()) { case SPIN -> spin(w, t); case FALL -> fall(w, t); case REVEAL -> reveal(w, t); default -> summary(w, t); }
    }
    private void spin(GachaWish w, float t) {
        for (GachaWish.Win v : w.grand) k.c.warm(v.card() >= 0 ? "card:" + GachaCards.ALL.get(v.card()).id() : "back:" + v.rarity());
        float q = t / GachaWish.SPIN, o = smooth(q) * .6f, c = smooth((q - .35f) / .65f); k.sky(); k.rays(m.ultimate ? PRISM : BLUE, GX, GY, k.clock, (m.ultimate ? 1 : .5f) + q); k.gate(GX, GY, 150 * (1 + .5f * q * q), o, (float) (-Math.PI * 5 * q * q), c); k.corners(1 - smooth(q * 2), 58); k.fade(0xFFFFFF, smooth((q - .8f) / .2f));
    }
    private static final int[] BLUE = {0x3C8CFF, 0x8CD7FF, 0x5A6EFF, 0xA0C8FF};
    private static final float[] SMALL = rnd(40, 4), DUST = rnd(280, 9);

    private void fall(GachaWish w, float t) {
        float T = GachaWish.FALL, q = t / T; int[] lad = GachaWish.ladder(w.best); int at = GachaWish.rung(w.best, q), c = COL[lad[at]]; float since = (q - at * .8f / lad.length) * T; double an = -Math.PI * .19; k.rush(t);
        for (int i = 0; i < w.wins.size() - 1; i++) { float p = (t - (i * .07f * T + .1f)) / (T * .62f); if (p > 0 && p < 1.15f) k.comet(150 + SMALL[i] * 370 - p * 330, -60 + SMALL[i + 10] * 120 + p * 230, 34, COL[w.wins.get(i).rarity()], an, .34f, .8f); }      // the other wins, small, each in its own colour
        float f = (float) Math.pow(q, .85), x = W * .99f - f * W * .52f, y = 8 + f * H * .5f, near = smooth((q - .72f) / .28f); k.core(60 + 240 * near, c, x, y, .25f + .75f * near); k.comet(x, y + sin(t * 22) * .6f, 150, c, an, 1.1f + .5f * Math.max(0, 1 - since * 3) + 2.2f * near, 1);
        if (at > 0 && since < .45f) { float p = since / .45f; k.core(20 + 120 * p, c, x, y, (1 - p) * .8f); for (int j = 0; j < 12; j++) { double a = j * Math.PI / 6; k.spark(6 * (1 - p) + 2, mix(c, 0xFFFFFF, .5f), x + cos(a) * p * 60, y + sin(a) * p * 60, 1 - p); } }
        for (int i = 0; i < 46; i++) { float p = frac(t * 1.6f + DUST[i]); k.spark(1.5f + 2 * DUST[i + 46], mix(c, 0xFFFFFF, .4f), x + p * 130 + DUST[i + 92] * 18 - 9, y - p * 88 + DUST[i + 138] * 18 - 9 + p * p * 20, (1 - p) * .9f); }
        k.fade(0xFFFFFF, Math.max(1 - ease(t / .3f), smooth((q - .93f) / .07f)));
    }
    private void art(GachaWish.Win w, float cx, float cy, float h, float turn, boolean face, float a) {
        float cw = h * 5 / 7 * turn; if (cw < .5f) return;
        if (!face || w.card() >= 0) { k.card(face ? "card:" + GachaCards.ALL.get(w.card()).id() : "back:" + w.rarity(), cx, cy, cw, h, a); }
    }
    private void reveal(GachaWish wish, float t) {
        GachaWish.Win w = wish.win(); int r = w.rarity(), c = COL[r]; boolean big = r >= GachaWish.UR, item = w.card() < 0; k.sky(); k.fade(0x0A061A, .62f);
        float e = ease((t - .05f) / .7f), land = ease((t - 1.5f) / .55f), x = GX - 96 * land, y = 134; tint[0] = mix(c, 0xFFFFFF, .15f); tint[1] = mix(c, 0x7850FF, .35f); tint[2] = c; tint[3] = 0xFFE1A0; k.rays(tint, x, y, k.clock * 2.4, (big ? 1.5f : .9f) * ease(t / .5f)); k.orb(150, c, x, y, .75f);
        boolean u = k.ult; k.ult = big || u; float o = 78 * e + 22 * land; k.crescents(x + 30, y, 250, o, .95f - .35f * land, 0); k.crescents(x - 30, y, 250, o, 0, .95f - .83f * land);
        float turn = 1.25f, g = ease(t / turn), h = 30 + 176 * g, flat; double a = (1 - g) * Math.PI * 5; boolean face = cos(a) > 0 && t > turn * .55f; flat = Math.abs(cos(a));
        if (t > turn * .7f) { float s = ease((t - turn * .7f) * 3) * (.8f + .2f * sin(t * 4)); if (item) k.core(96, c, x, y, s * .9f); else k.glow(x, y, 147, 206, 9, c, .9f * s); }
        if (item && t > turn * .8f) { float s = pop((t - turn * .8f) / .5f); k.orb(70, mix(c, 0xFFFFFF, .5f), x, y, .5f); k.c.held(w.item(), x, y + 2.5f * sin(t * 1.8), 190 * s, k.clock); }      // a prize: the card back bursts and the thing itself stands in the light
        else art(w, x, y, h, flat, !item && face, 1);
        float b = (t - turn * .8f) / .8f;
        if (b > 0 && b < 1) { k.core(60 + 190 * b, mix(c, 0xFFFFFF, .4f), x, y, (float) Math.pow(1 - b, 1.5) * 1.1f); for (int i = 0; i < (big ? 70 : 36); i++) { double an = DUST[i] * Math.PI * 2; float d = ease(b) * (60 + 170 * DUST[i + 70]); k.spark((2 + 6 * DUST[i + 140]) * (1 - b * .6f), mix(c, 0xFFFADC, DUST[i + 210]), x + cos(an) * d, y + sin(an) * d * .8f + b * b * 18, 1 - b); } }
        if (land > 0) {
            float X = 344, s = (1 - land) * 50, v = ease((t - 1.75f) / .4f); String n = NAME[r];
            for (int i = 0; i < n.length(); i++) {
                float q = (t - 1.95f - i * .17f) / .22f, cx = X - (n.length() - 1) * 17 + i * 34, hit = (t - 2.11f - i * .17f) / .4f; if (q <= 0) continue;
                k.letter(n.charAt(i), cx, 62, 42, k.ink(c), ease(q * 1.5f), 1 + 1.6f * (1 - ease(q))); if (hit > 0 && hit < 1) { k.core(14 + 44 * hit, c, cx, 78, (1 - hit) * .8f); k.spark(34 * (1 - hit) + 2, 0xFFFFFF, cx, 78, 1 - hit); }
            }
            k.plate(X + s, 134, 212, 44, false, v); float size = Math.min(17, 17 * 160 / Math.max(160, known(tidy(w.name())) ? width(tidy(w.name()), 17) : 0)); k.text(w.name(), X + s, 134 - size * .36f, size, GOLD, 0, v, 164); k.shine(tidy(w.name()), X, 134 - size * .36f, size, (t - 2.3f) / .9f);
            for (int q = -1; q < 2; q += 2) k.gem(r, X + s + q * 105.6f, 134, 17, v);
            k.text(w.kind(), X, 168, 8.4f, PEARL, 0, ease((t - 2) / .4f), 190); v = ease((t - 2.45f) / .3f); String got = item ? w.count() > 1 ? "x" + w.count() : "Yours now!" : w.got() == 0 ? "New follower!" : GachaModel.got(w, GachaRules.SHARDS) + (w.got() == 1 ? "!" : "");
            k.text(got, X, 186, 9.5f * (1 + .5f * (1 - v)), w.got() == 0 ? GREEN : k.ink(0xFFD66E), 0, v, 190);
        }
        k.ult = u;
        for (int i = 0; i < 26; i++) { float p = frac(t * .22f + DUST[i]); k.spark(1.5f + 3 * DUST[i + 26], mix(c, 0xFFF0C8, .5f), DUST[i + 52] * W, H - p * H, sin(p * Math.PI) * .8f); }
        if (wish.grand.size() > 1) k.text((wish.index() + 1) + " of " + wish.grand.size(), 18, 254, 5.2f, DIM, -1, .8f, 100);
        k.text("Click: next     Hold: skip", 462, 254, 5.2f, DIM, 1, .8f, 200); k.fade(0xFFFFFF, 1 - ease(t / .35f));
    }
    private final int[] tint = new int[4];

    private void summary(GachaWish w, float t) {
        k.sky(); if (m.ultimate) k.rays(PRISM, GX, 132, k.clock, .6f); k.fade(0x080518, .42f); k.corners(1, 46); int n = w.wins.size(); float u = ease(t / .5f), big = n == 1 ? 1.8f : 1;
        k.text("The gate has answered", GX, 13 - (1 - u) * 20, 13, GOLD, 0, 1, 300); k.shine("The gate has answered", GX, 13, 13, t * .6f - .3f);
        for (int i = 0; i < n; i++) {
            float q = (t - .15f - i * .07f) / .5f; if (q <= 0) continue;
            GachaWish.Win v = w.wins.get(i); int c = COL[v.rarity()]; float e = pop(q), h = 80 * big, cw = h * 5 / 7, tx = n == 1 ? GX : GX + (i % 5 - 2) * 80, ty = n == 1 ? 122 : 77 + i / 5 * 102, x = GX + (tx - GX) * e, y = 150 + (ty - 150) * e, a = ease((q - 1) * 2), hit = (q - 1) * 1.6f;
            k.glow(x, y, cw, h, 4 * big, c, (.75f + .25f * sin(t * 3 - i)) * Math.min(1, q) * (v.plain() ? .4f : 1));
            if (v.card() >= 0) art(v, x, y, h, 1, true, 1); else { k.box(x - cw / 2, y - h / 2, cw, h, 1); k.orb(cw * .55f, c, x, y, .55f); k.c.held(v.item(), x, y + 3 * big, cw * .92f, k.clock); k.text(NAME[v.rarity()], x, y - h / 2 + 5 * big, 6 * big, k.ink(c), 0); if (over(x - cw / 2, y - h / 2, cw, h)) hoverItem = v.item(); }
            k.text(v.name(), x, ty + h / 2 + 4, 5.4f * (n == 1 ? 1.6f : 1), k.ink(c), 0, a, n == 1 ? 260 : 76); k.text(GachaModel.got(v, GachaRules.SHARDS), x, ty + h / 2 + (n == 1 ? 16 : 11.4f), 5.2f * (n == 1 ? 1.4f : 1), v.got() == 0 ? GREEN : k.ink(0xFFDC82), 0, a, 76 * big);
            if (hit > 0 && hit < 1 && v.rarity() >= 5) k.spark(40 * (1 - hit), mix(c, 0xFFFFFF, .5f), x + cw / 2 - 3, y - h / 2 + 3, 1 - hit);
        }
        String no = m.blocked(n); button(AGAIN, n, GX - 50, 254, 84, 17, no == null ? "Roll again" : no, 6.6f, no == null); button(DONE, 0, GX + 50, 254, 84, 17, "Done", 6.6f, false); loud(1); k.fade(0xFFFFFF, .8f * (1 - ease(t / .3f)));
    }
}
