package com.newuniverse.nusmp.client.summon.grimoire;

import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

/** The open grimoire of the Summoner: bookmarks on top, two paper pages, a line of help on the leather below. Pure code without Minecraft classes, so GrimoirePreview can draw it. 0,0 = top left of the book; the bookmarks stick out HEAD above it. */
public final class GrimoireBook {
    public static final int W = 380, H = 250, HEAD = 7, OPENING = 14;
    static final int CARDS = 0, CREATE = 1, FUSE = 2, ARMY = 3, POWER = 4, GOD = 5;
    private static final String[] TABS = {"cards", "create", "fuse", "army", "power", "god"};
    private static final int LX = 16, RX = 198, PW = 166, TOP = 27, TURN = 7;
    private static final int FULL = 0xFF000000, INK = 0x3A2616, SOFT = 0x7A6145, FADED = 0x9A8A6A, RED = 0x9A2A22, GREEN = 0x3E7A34, BRASS = 0x6A4D19, GOLD = 0xFFE08A, CREAM = 0xF4E8CC;
    /** H .. S */
    static final int[] RANK = {0x8C8478, 0x7C9A5A, 0x4F9A62, 0x3F93A8, 0x3F6FC0, 0x7A55C4, 0xB0489A, 0xD06A2C, 0xE0B030};

    /** What the book draws with. In the game this is GuiGraphics, in the preview a plain picture. id = path under textures/gui/summoner/. */
    public interface Ink {
        void fill(int x, int y, int w, int h, int argb);
        void text(String s, float x, float y, float size, int argb, boolean shadow);
        int width(String s);
        /** dark = only the shape, for followers that were not found yet */
        void image(String id, float x, float y, float w, float h, float alpha, boolean dark);
        boolean has(String id);
    }
    public interface Ask { void send(int what, String a, String b, int n); }
    private interface Cell { void at(int i, int x, int y); }
    private record Hit(int x, int y, int w, int h, String tip, Runnable click) {}

    private GrimoireView v;
    private final Ask ask;
    private final UnaryOperator<String> lang;
    private final List<Hit> hits = new ArrayList<>();
    private int tab, sheet, sheets, type = -1, rank = -1, focus = -1, unit = -1;
    private String card = "", offer = "", fuseA = "", fuseB = "", typing;
    private float turned = -99, now, mx, my;
    private boolean keys;

    /** lang: turns a key into text, Language.getInstance()::getOrDefault in the game. */
    public GrimoireBook(GrimoireView v, Ask ask, UnaryOperator<String> lang) { this.v = v; this.ask = ask; this.lang = lang; }
    public void update(GrimoireView now) { v = now; }
    private String t(String key) { return lang.apply("grimoire.anime_multiverse." + key); }
    private String name(String id) { return t("follower." + id); }
    private String call(String nick, String id) { return nick.isEmpty() ? name(id) : nick; }
    private String kind(int type) { return t("type." + GrimoireView.TYPES[type]); }

    public void draw(Ink g, float mx, float my, float age, boolean motion) {
        now = motion ? age : 1000; this.mx = mx; this.my = my; hits.clear(); sheets = 1;
        String skin = v.ultimate() ? "ultimate" : "unique"; float open = Math.min(1, now / OPENING);
        if (open < 1) {                                                                                     // the cover swings from right to left round the spine
            g.image(skin + "_right", 190, 12, 190, 238, 1, false); float w = 190 * Math.abs(1 - 2 * open);
            g.image(open < .5F ? skin + "_cover" : skin + "_left", open < .5F ? 190 : 190 - w, 12, w, 238, 1, false); return;
        }
        tabs(g);
        g.image(skin + "_left", 0, 12, 190, 238, 1, false); g.image(skin + "_right", 190, 12, 190, 238, 1, false);
        switch (tab) { case CARDS -> cards(g); case CREATE -> create(g); case FUSE -> fuse(g); case ARMY -> army(g); case POWER -> power(g); default -> god(g); }
        float f = (now - turned) / TURN;
        if (f >= 0 && f < 1) {                                                                              // one page turns over
            int w = Math.round(176 * (float) Math.abs(Math.cos(f * Math.PI))), x = f < .5F ? 190 : 190 - w;
            g.fill(x, 24, w, 199, 0xFFE2D2A8); g.fill(f < .5F ? x + w - 3 : x, 24, 3, 199, 0xFFB79F70); for (int i = 0; i < 6; i++) g.fill(f < .5F ? x + i * w / 14 : x + w - (i + 1) * w / 14, 24, w / 14 + 1, 199, 70 - i * 11 << 24);
        }
        foot(g);
    }

    private void tabs(Ink g) {
        int[] col = {0x8E2F2A, 0x2F6E4E, 0x6A3F8E, 0x2F5590, 0x9A6A20, 0x8A7420};
        for (int i = 0; i < TABS.length; i++) {
            int x = 22 + i * 57, n = i, lift = i == tab || over(x, -HEAD, 54, 19) ? -HEAD : -2; boolean shut = !com.newuniverse.nusmp.skill.summon.grimoire.GrimoireRules.pageOpen(i, v.mastery(), v.ultimate());
            g.fill(x, lift, 54, 24 - lift, FULL | (shut ? 0x55504A : col[i])); g.fill(x, lift, 54, 1, 0x66FFFFFF); g.fill(x, lift, 1, 14, 0x33FFFFFF); g.fill(x + 53, lift, 1, 14, 0x55000000);
            mid(g, t("tab." + TABS[i]), x, 54, lift + 3, i == tab ? GOLD : shut ? 0xA09A90 : CREAM, true);
            hit(x, -HEAD, 54, 19, shut ? t(i == GOD ? "tip.god_shut" : "tip.page_shut") : t("tip.tab." + TABS[i]), () -> { if (!shut) turn(n); });
        }
    }
    private void foot(Ink g) {
        Hit h = keys && focus >= 0 && focus < hits.size() ? hits.get(focus) : at(mx, my); boolean tip = h != null && !h.tip.isEmpty();
        if (keys && h != null) frame(g, h.x - 1, h.y - 1, h.w + 2, h.h + 2, FULL | RED);
        List<String> l = wrap(g, tip ? h.tip : t(v.ultimate() ? "foot.ultimate" : "foot.unique"), 312, 2);
        for (int i = 0; i < l.size(); i++) g.text(l.get(i), 34, (l.size() == 1 ? 234 : 228) + i * 10, 1, FULL | (tip ? CREAM : GOLD), true);
    }

    // ---- 1. cards
    private void cards(Ink g) {
        int all = 0; for (Card c : v.cards()) all += c.count();
        head(g, t("cards") + "  " + all + " / " + v.slots(), LX); chips(g);
        List<Card> l = new ArrayList<>(v.cards().stream().filter(c -> type < 0 || c.type() == type).toList()); l.sort((a, b) -> b.rank() != a.rank() ? b.rank() - a.rank() : a.type() - b.type());
        Card c = find(card); if (c == null && !l.isEmpty()) c = l.get(0); if (c != null) card = c.id();
        grid(g, l.size(), (i, x, y) -> { Card q = l.get(i); tile(g, q.id(), q.type(), q.rank(), x, y, q.id().equals(card), "x" + q.count(), q.out() > 0, false); hit(x, y, 38, 50, call(q.nick(), q.id()) + ": " + t("rank") + " " + letter(q.rank()) + ", " + kind(q.type()), () -> { card = q.id(); typing = null; }); });
        if (l.isEmpty()) para(g, t("empty"), LX + 4, TOP + 60, PW - 8, 5, SOFT);
        if (c == null) return;
        final Card k = c; int x = RX, y = TOP + 76; boolean free = k.count() > k.out(), room = v.field() < v.fieldMax(), out = k.out() > 0, calm = k.awaken() <= 0;
        portrait(g, k.id(), k.type(), k.rank(), x, TOP, 70, false); for (int i = 0; i < k.stars(); i++) star(g, x + 4 + i * 9, TOP + 60);
        if (typing != null) { g.fill(x + 74, TOP - 1, 92, 13, FULL | INK); g.fill(x + 75, TOP, 90, 11, FULL | 0xFFF6DC); String s = typing; while (g.width(s + "_") > 86) s = s.substring(s.offsetByCodePoints(0, 1)); g.text(s + (now % 20 < 10 ? "_" : ""), x + 77, TOP + 2, 1, FULL | INK, false); }
        else g.text(fit(g, call(k.nick(), k.id()), 74), x + 76, TOP + 1, 1.2F, FULL | INK, false);
        hit(x + 74, TOP - 1, 92, 13, t(typing != null ? "tip.typing" : "tip.rename"), () -> { if (typing == null) typing = k.nick(); });
        g.text(t("rank") + " " + letter(k.rank()), x + 76, TOP + 15, 1, FULL | dark(RANK[k.rank()]), false); g.image("type/" + GrimoireView.TYPES[k.type()], x + 150, TOP + 11, 14, 14, 1, false);
        stat(g, t("health"), num(k.hp()), x + 76, TOP + 27); stat(g, t("hit"), num(k.hit()), x + 76, TOP + 38); stat(g, t("out"), k.out() + " / " + k.count(), x + 76, TOP + 49); stat(g, t("plus"), "+" + k.plus(), x + 76, TOP + 60);
        y = move(g, t("special"), t("special." + k.id()), x, y, BRASS); move(g, t("awakened") + (calm ? "" : "  " + time(k.awaken())), t("awakened." + k.id()), x, y + 3, calm ? GREEN : RED);
        g.text(fit(g, t("blessing") + ": " + t("blessing." + k.id()), PW), x, 180, 1, FULL | BRASS, false);
        button(g, x, 190, 53, t("summon"), free && room, !free ? t("why.all_out") : !room ? t("why.field") : t("tip.summon"), () -> ask.send(GrimoireView.SUMMON, k.id(), "", 1));
        if (GrimoireView.parts(k.id()) != null) button(g, x + 56, 190, 53, t("split"), k.out() == 0, t(k.out() == 0 ? "tip.split" : "why.split"), () -> ask.send(GrimoireView.SPLIT, k.id(), "", 1));
        else button(g, x + 56, 190, 53, t("summon_all"), free && room, !free ? t("why.all_out") : !room ? t("why.field") : t("tip.summon_all"), () -> ask.send(GrimoireView.SUMMON, k.id(), "", k.count() - k.out()));
        button(g, x + 112, 190, 54, t("recall"), out, out ? t("tip.recall") : t("why.none_out"), () -> ask.send(GrimoireView.RECALL, k.id(), "", 0));
        button(g, x + 84, 222, 82, t("discard"), k.count() - k.out() > 0 && com.newuniverse.nusmp.skill.rules.SummonSpecies.byId(k.id()) == null, t("tip.discard"), () -> ask.send(GrimoireView.DISCARD, k.id(), "", 1));
        button(g, x, 206, 81, t("awaken"), out && calm, !out ? t("why.none_out") : !calm ? t("why.wait") + " " + time(k.awaken()) : t("tip.awaken"), () -> ask.send(GrimoireView.AWAKEN, k.id(), "", 0));
        button(g, x + 84, 206, 82, t("strengthen"), k.plus() < 6, k.plus() < 6 ? t("tip.strengthen") : t("why.max"), () -> ask.send(GrimoireView.STRENGTHEN, k.id(), "", 0));
    }

    // ---- 2. create
    private void create(Ink g) {
        head(g, t("create_title"), LX); int top = v.offers().stream().mapToInt(Offer::rank).max().orElse(-1);
        for (int i = 0; i < 9; i++) {
            int x = LX + 2 + i * 18, r = i; boolean on = rank == i, has = i <= top; g.fill(x, TOP + 14, 16, 13, FULL | (has ? on ? RANK[i] : dark(RANK[i]) : 0xB8AA88)); if (on) frame(g, x - 1, TOP + 13, 18, 15, FULL | INK);
            mid(g, "" + letter(i), x, 16, TOP + 17, has ? CREAM : 0x7D7055, has); hit(x, TOP + 14, 16, 13, t("rank") + " " + letter(i) + (has ? "" : ": " + t("why.rank")), () -> { if (has) { rank = rank == r ? -1 : r; sheet = 0; } });
        }
        List<Offer> l = new ArrayList<>(v.offers().stream().filter(o -> rank < 0 || o.rank() == rank).toList()); l.sort((a, b) -> b.rank() != a.rank() ? b.rank() - a.rank() : a.type() - b.type());
        Offer c = null; for (Offer o : l) if (o.id().equals(offer)) c = o; if (c == null && !l.isEmpty()) c = l.stream().filter(Offer::ok).findFirst().orElse(l.get(0));   // open on the best card that can be made now, not a top-rank card that needs crystals if (c != null) offer = c.id();
        grid(g, l.size(), (i, x, y) -> { Offer o = l.get(i); tile(g, o.id(), o.type(), o.rank(), x, y, o.id().equals(offer), "", false, !o.known()); hit(x, y, 38, 50, o.known() ? name(o.id()) : t("unknown") + " " + recipe(o.type()), () -> offer = o.id()); });
        if (c == null) { para(g, t("no_offer"), LX + 4, TOP + 60, PW - 8, 4, SOFT); return; }
        final Offer k = c; int x = RX; boolean stones = k.have() >= k.stones();
        portrait(g, k.id(), k.type(), k.rank(), x + 43, TOP, 80, !k.known()); mid(g, k.known() ? name(k.id()) : "? ? ?", x, PW, TOP + 85, INK, false); mid(g, t("rank") + " " + letter(k.rank()) + ", " + kind(k.type()), x, PW, TOP + 96, dark(RANK[k.rank()]), false);
        rule(g, x, TOP + 108); para(g, k.known() ? t("special." + k.id()) : t("unknown") + " " + recipe(k.type()), x, TOP + 113, PW, 3, SOFT);
        bar(g, x, TOP + 143, (float) (v.mp() / Math.max(1, v.mpMax())), 0x3F7AC0, t("mp"), num(v.mp()) + " / " + num(v.mpMax()));
        stat(g, t("price"), num(k.cost()), x, TOP + 165); String s = k.stones() == 0 ? t("no_stone") : t("stone") + " " + letter(k.rank()) + ": " + k.have() + " / " + k.stones(); g.text(s, x + PW - g.width(s), TOP + 165, 1, FULL | (stones ? GREEN : RED), false);
        String why = k.ok() ? t("tip.create") : !stones ? t("why.stone") : v.mp() < k.cost() ? t("why.mp") : t("why.slots");
        for (int i = 0; i < 3; i++) { int n = new int[]{1, 5, 10}[i]; button(g, x + i * 56, 206, i == 2 ? 54 : 53, t("make") + " " + n, k.ok(), why, () -> ask.send(GrimoireView.CREATE, k.id(), "", n)); }
        if (!k.ok()) para(g, why + (v.mp() < k.cost() ? " (" + num(v.mp()) + " / " + num(k.cost()) + ")" : ""), x, 228, PW, 2, RED);
    }
    private String recipe(int out) { for (int a = 0; a < 10; a++) for (int b = a + 1; b < 10; b++) if (GrimoireView.fuse(a, b) == out) return kind(a) + " + " + kind(b) + " = " + kind(out); return t("direct"); }

    // ---- 3. fuse
    private void fuse(Ink g) {
        Card a = find(fuseA), b = find(fuseB); if (a == null) { fuseA = fuseB = ""; b = null; } else if (b == null) fuseB = "";
        head(g, t(a == null ? "fuse_first" : "fuse_second"), LX); chips(g); final Card one = a;
        List<Card> l = new ArrayList<>(v.cards().stream().filter(c -> c.count() > c.out() && (type < 0 || c.type() == type) ).toList()); l.sort((p, q) -> q.rank() != p.rank() ? q.rank() - p.rank() : p.type() - q.type());
        grid(g, l.size(), (i, x, y) -> {
            Card c = l.get(i); boolean on = c.id().equals(fuseA) || c.id().equals(fuseB); tile(g, c.id(), c.type(), c.rank(), x, y, on, "x" + (c.count() - c.out()), false, false);
            hit(x, y, 38, 50, name(c.id()) + (one == null || on ? "" : ": " + makes(one, c)), () -> { if (c.id().equals(fuseA)) fuseA = fuseB = ""; else if (fuseA.isEmpty()) { fuseA = c.id(); type = -1; } else fuseB = c.id().equals(fuseB) ? "" : c.id(); sheet = 0; });
        });
        int x = RX, out = a == null || b == null || a.rank() != b.rank() ? -1 : GrimoireView.fuse(a.type(), b.type()), mid = x + PW / 2, high = a == null || b == null ? 0 : Math.max(a.rank(), b.rank()); String own = a == null || b == null ? null : GrimoireView.named(a.id(), b.id()); boolean can = out >= 0 || own != null; boolean secret = own != null && !v.found().contains(own); head(g, t("fuse_title") + "   " + t("secrets") + " " + v.found().size() + " / " + GrimoireView.NAMED.length, x); g.text("+", mid - 5, TOP + 32, 2, FULL | INK, false); slot(g, a, x + 10, TOP + 16); slot(g, b, x + 106, TOP + 16);
        if (can) { g.fill(x + 35, TOP + 70, 1, 9, FULL | RED); g.fill(x + 131, TOP + 70, 1, 9, FULL | RED); g.fill(x + 35, TOP + 79, 97, 1, FULL | RED); g.fill(mid, TOP + 80, 1, 7, FULL | RED); g.fill(mid - 26, TOP + 87, 52, 52, Math.round(90 + 60 * (float) Math.sin(now * .25F)) << 24 | RANK[high]); }
        g.fill(mid - 24, TOP + 89, 48, 48, FULL | 0x2B2030); if (!can) mid(g, "?", mid - 24, 48, TOP + 109, CREAM, true); else if (own != null) { face(g, own, (b.rank() > a.rank() ? b : a).type(), mid - 22, TOP + 91, 44, secret); mid(g, secret ? "? ? ?" : name(own), x, PW, TOP + 143, dark(RANK[high]), false); } else { g.image("type/" + GrimoireView.TYPES[out], mid - 20, TOP + 93, 40, 40, 1, false); mid(g, kind(out) + ", " + t("rank") + " " + letter(a.rank()), x, PW, TOP + 143, dark(RANK[a.rank()]), false); }
        para(g, t(secret ? "fuse_secret" : own != null ? "fuse_own" : a != null && b != null && !can ? "why.two" : one != null && b == null && longs(one) ? "fuse_hint" : "fuse_note"), x, TOP + 156, PW, 2, SOFT); button(g, x + 28, 206, 110, t("fuse_do"), can, t(can ? secret ? "tip.fuse_secret" : own != null ? "tip.fuse_own" : "tip.fuse_do" : "why.two"), () -> ask.send(GrimoireView.FUSE, fuseA, fuseB, 1));
    }
    /** What the line at the bottom says. A secret that was not found yet looks the same as two cards that do not fit: the player has to try. */
    private String makes(Card a, Card b) { String own = GrimoireView.named(a.id(), b.id()); if (own != null) return v.found().contains(own) ? t("makes") + " " + name(own) : t("try_it"); int k = GrimoireView.fuse(a.type(), b.type()); return a.rank() == b.rank() && k >= 0 ? t("makes") + " " + kind(k) : t("try_it"); }
    /** This card still has a secret partner. */
    private boolean longs(Card c) { for (String[] n : GrimoireView.NAMED) if ((n[0].equals(c.id()) || n[1].equals(c.id())) && !v.found().contains(n[2])) return true; return false; }
    private void slot(Ink g, Card c, int x, int y) {
        if (c == null) { g.fill(x, y, 50, 50, 0x33302010); frame(g, x, y, 50, 50, 0x88000000 | SOFT); return; }
        portrait(g, c.id(), c.type(), c.rank(), x, y, 50, false); hit(x, y, 50, 50, t("tip.take_out"), () -> { if (c.id().equals(fuseB)) fuseB = ""; else fuseA = fuseB = ""; });
    }

    // ---- 4. army
    private void army(Ink g) {
        List<Unit> l = v.army(); int rows = 9, x = RX; head(g, t("army_title") + "  " + v.field() + " / " + v.fieldMax(), LX); sheets = Math.max(1, (l.size() + rows - 1) / rows); sheet = Math.max(0, Math.min(sheets - 1, sheet)); pager(g, LX);
        Unit pick = l.isEmpty() ? null : l.get(0); for (Unit u : l) if (u.entity() == unit) pick = u;
        for (int i = sheet * rows; i < Math.min(l.size(), sheet * rows + rows); i++) {
            Unit u = l.get(i); int y = TOP + 14 + i % rows * 20; g.fill(LX, y, PW, 18, u == pick ? 0x77FFF3C8 : over(LX, y, PW, 18) ? 0x44FFF3C8 : 0x22302010); g.fill(LX, y, 2, 18, FULL | RANK[u.rank()]); face(g, u.id(), u.type(), LX + 4, y + 1, 16, false);
            String cmd = u.command() == 0 ? "" : t("command." + u.command()); g.text(fit(g, call(u.nick(), u.id()), 134 - g.width(cmd)), LX + 24, y + 2, 1, FULL | INK, false); g.text(cmd, LX + PW - 4 - g.width(cmd), y + 2, 1, FULL | BRASS, false);
            g.fill(LX + 24, y + 12, 138, 3, 0x77201008); g.fill(LX + 24, y + 12, Math.round(138 * Math.max(0, Math.min(1, u.part()))), 3, FULL | (u.part() > .5F ? 0x4F9A3A : u.part() > .25F ? 0xC89A2A : 0xB8382A)); hit(LX, y, PW, 18, call(u.nick(), u.id()) + ": " + Math.round(u.part() * 100) + "% " + t("health"), () -> unit = u.entity());
        }
        if (l.isEmpty()) para(g, t("army_empty"), LX + 4, TOP + 60, PW - 8, 4, SOFT);
        head(g, t("orders"), x);
        for (int i = 0; i < 4; i++) { int n = i, bx = x + i % 2 * 84, y = TOP + 15 + i / 2 * 17; boolean on = v.order() == i; g.fill(bx, y, 82, 14, FULL | INK); g.fill(bx + 1, y + 1, 80, 12, FULL | (on ? 0x2F6E4E : over(bx, y, 82, 14) ? 0xEFE2BC : 0xD3C295)); mid(g, t("order." + i), bx, 82, y + 3, on ? CREAM : INK, on); hit(bx, y, 82, 14, t("tip.order." + i), () -> ask.send(GrimoireView.ORDER, "", "", n)); }
        if (pick == null) return;
        final Unit u = pick; int most = v.ultimate() ? 3 : 2; boolean can = u.command() < most; portrait(g, u.id(), u.type(), u.rank(), x, TOP + 54, 56, false); g.text(fit(g, call(u.nick(), u.id()), 100), x + 62, TOP + 56, 1, FULL | INK, false); g.text(t("rank") + " " + letter(u.rank()), x + 62, TOP + 67, 1, FULL | dark(RANK[u.rank()]), false);
        g.text(t("command." + u.command()), x + 62, TOP + 78, 1, FULL | BRASS, false); g.text(u.awaken() > 0 ? time(u.awaken()) : t("ready"), x + 62, TOP + 89, 1, FULL | (u.awaken() > 0 ? RED : GREEN), false); para(g, t("command_note"), x, TOP + 116, PW, 4, SOFT);
        button(g, x, 190, 166, can ? t("promote") + " " + t("command." + Math.max(2, u.command() + 1)) : t("top_command"), can, t(can ? "tip.promote" : v.ultimate() ? "why.king" : "why.king_ultimate"), () -> ask.send(GrimoireView.COMMAND, "", "", u.entity()));
        button(g, x, 206, 81, t("recall_one"), true, t("tip.recall"), () -> ask.send(GrimoireView.RECALL, "", "", u.entity())); button(g, x + 84, 206, 82, t("recall_all"), true, t("tip.recall_all"), () -> ask.send(GrimoireView.RECALL, "*", "", 0));
    }

    // ---- 5. blessings and passives
    private void power(Ink g) {
        GrimoireView.Hell h = v.hell(); boolean hell = h.level() > 0; head(g, t("power_title"), LX); para(g, t("power_note"), LX, TOP + 14, PW, 3, SOFT); int[] col = {0xB8382A, 0xD07A2A, 0x7A7F8C, 0x4F9A3A, 0x3F7AC0, 0x7A55C4};
        for (int i = 0; i < Math.min(6, v.blessings().size()); i++) { Line b = v.blessings().get(i); int y = TOP + (hell ? 43 : 46) + i * (hell ? 18 : 21); bar(g, LX, y, b.part(), col[i], t("stat." + b.id()), b.value()); hit(LX, y, PW, 17, t("tip.stat"), () -> {}); }
        rule(g, LX, hell ? 182 : 200); if (hell) { bar(g, LX, 186, h.part(), 0x8E1F3A, t("hell") + " " + h.level(), t("growth") + " " + h.growth() + "%"); hit(LX, 185, PW, 18, t("tip.hell") + " " + h.power() + "%", () -> {}); } bar(g, LX, 204, v.mastery(), 0xB0802A, t("mastery"), Math.round(v.mastery() * 100) + "%");
        head(g, t("passives"), RX); int rows = 12; sheets = Math.max(1, (v.passives().size() + rows - 1) / rows); sheet = Math.max(0, Math.min(sheets - 1, sheet)); pager(g, RX);
        for (int i = sheet * rows; i < Math.min(v.passives().size(), sheet * rows + rows); i++) {
            Line p = v.passives().get(i); int y = TOP + 14 + i % rows * 15; boolean shut = p.state() == 0, on = p.state() == 2; g.fill(RX, y, PW, 14, over(RX, y, PW, 14) ? 0x55FFF3C8 : 0x22302010); g.text(fit(g, t("passive." + p.id()), shut ? PW - 12 - g.width(p.value()) : 134), RX + 4, y + 3, 1, FULL | (shut ? FADED : INK), false);
            if (shut) g.text(p.value(), RX + PW - 4 - g.width(p.value()), y + 3, 1, FULL | FADED, false); else { g.fill(RX + PW - 23, y + 4, 18, 6, FULL | (on ? GREEN : FADED)); g.fill(RX + PW - (on ? 11 : 24), y + 3, 7, 8, FULL | INK); g.fill(RX + PW - (on ? 10 : 23), y + 4, 5, 6, FULL | CREAM); }
            hit(RX, y, PW, 14, t("passive." + p.id() + ".text") + (shut ? "" : " " + t(on ? "is_on" : "is_off")), () -> { if (!shut) ask.send(GrimoireView.PASSIVE, p.id(), "", on ? 0 : 1); });
        }
    }

    // ---- 6. God arts
    private void god(Ink g) {
        head(g, t("god_title"), LX); bar(g, LX, TOP + 14, v.spirit() / (float) Math.max(1, v.spiritMax()), 0xB0802A, t("spirit"), v.spirit() + " / " + v.spiritMax());
        for (int i = 0; i < Math.min(5, v.arts().size()); i++) {
            Line a = v.arts().get(i); int y = TOP + 35 + i * 32; boolean shut = a.state() == 0, self = a.id().equals("pact"), full = a.part() >= 1, can = !shut && !self && a.secs() <= 0 && full;
            g.fill(LX, y, PW, 29, over(LX, y, PW, 29) ? 0x66FFF3C8 : 0x26302010); frame(g, LX, y, PW, 29, FULL | (shut ? FADED : can ? 0xC09030 : SOFT)); g.text(fit(g, t("art." + a.id()), PW - 10), LX + 5, y + 4, 1, FULL | (shut ? FADED : INK), false);
            g.text(a.value() + (shut ? "" : " " + t("spirit")), LX + 5, y + 16, 1, FULL | (shut ? FADED : full ? SOFT : RED), false); String r = shut ? t("shut") : a.secs() > 0 ? time(a.secs()) : !full ? t("too_little") : t(self ? "by_itself" : "art_ready"); g.text(r, LX + PW - 5 - g.width(r), y + 16, 1, FULL | (shut ? FADED : a.secs() > 0 || !full ? RED : GREEN), false);
            if (!shut && !full) g.fill(LX + 1, y + 27, Math.round((PW - 2) * a.part()), 1, FULL | 0xB0802A);
            hit(LX, y, PW, 29, t("art." + a.id() + ".text"), () -> { if (can) ask.send(GrimoireView.ART, a.id(), "", 0); });
        }
        head(g, t("steps_title"), RX);
        for (int i = 0; i < 5; i++) {
            int y = TOP + 15 + i * 36; boolean on = v.step() >= i; String p = i * 25 + "%"; if (i < 4) g.fill(RX + 5, y + 8, 1, 36, FULL | (v.step() > i ? 0xB0802A : 0xB8AA88)); g.fill(RX + 1, y, 9, 9, FULL | INK); g.fill(RX + 2, y + 1, 7, 7, FULL | (on ? 0xE0B030 : 0xC8B88E));
            g.text(fit(g, t("step." + i), 120), RX + 15, y + 1, 1, FULL | (on ? INK : FADED), false); g.text(p, RX + PW - g.width(p), y + 1, 1, FULL | (on ? GREEN : FADED), false); para(g, t("step." + i + ".text"), RX + 15, y + 11, PW - 15, 2, on ? SOFT : FADED); hit(RX, y, PW, 32, t("step." + i + ".text"), () -> {});
        }
    }

    // ---- parts
    private void grid(Ink g, int n, Cell c) { sheets = Math.max(1, (n + 11) / 12); sheet = Math.max(0, Math.min(sheets - 1, sheet)); pager(g, LX); for (int i = sheet * 12; i < Math.min(n, sheet * 12 + 12); i++) c.at(i, LX + 1 + i % 4 * 42, TOP + 32 + i % 12 / 4 * 54); }
    private void pager(Ink g, int left) {
        if (sheets < 2) return; String s = (sheet + 1) + "/" + sheets; int x = left + PW - g.width(s) - 12; g.text("<", x - 9, TOP, 1, FULL | RED, false); g.text(s, x, TOP, 1, FULL | SOFT, false); g.text(">", left + PW - 7, TOP, 1, FULL | RED, false);
        hit(x - 14, TOP - 3, 14, 13, t("tip.leaf"), () -> leaf(-1)); hit(left + PW - 11, TOP - 3, 13, 13, t("tip.leaf"), () -> leaf(1));
    }
    private void chips(Ink g) {
        for (int i = 0; i < 10; i++) { int n = i, x = LX + i * 16 + 4, y = TOP + 14; if (type == i) { g.fill(x - 1, y - 1, 16, 16, 0x99FFF3C8); frame(g, x - 1, y - 1, 16, 16, FULL | INK); } g.image("type/" + GrimoireView.TYPES[i], x, y, 14, 14, type < 0 || type == i ? 1 : .45F, false); hit(x, y, 14, 14, recipe(i).equals(t("direct")) ? kind(i) + ": " + t("direct") : recipe(i), () -> { type = type == n ? -1 : n; sheet = 0; }); }
    }
    private void tile(Ink g, String id, int type, int rank, int x, int y, boolean on, String count, boolean out, boolean dark) {
        if (on || over(x, y, 38, 50)) y--; int c = RANK[rank]; g.fill(x + 1, y + 2, 38, 50, 0x44000000); g.fill(x, y, 38, 50, FULL | dark(c)); g.fill(x + 1, y + 1, 36, 48, FULL | c); g.fill(x + 2, y + 2, 34, 46, FULL | 0x2B2030); g.fill(x + 2, y + 2, 34, 16, 0x16FFFFFF); face(g, id, type, x + 3, y + 3, 32, dark);
        if (rank >= 7) g.fill(x + 2, y + 2 + (int) (now * .6F) % 34, 34, 1, 0x44FFFFFF);                // a glint runs over A and S
        g.fill(x + 2, y + 37, 34, 11, FULL | dark(c)); g.text("" + letter(rank), x + 5, y + 39, 1, FULL | CREAM, true); g.text(count, x + 34 - g.width(count), y + 39, 1, FULL | CREAM, true); if (out) { g.fill(x + 30, y + 3, 5, 5, FULL); g.fill(x + 31, y + 4, 3, 3, FULL | 0x6FE05A); } if (on) frame(g, x - 1, y - 1, 40, 52, FULL | RED);
    }
    private void portrait(Ink g, String id, int type, int rank, int x, int y, int s, boolean dark) { int c = RANK[rank]; g.fill(x + 1, y + 2, s, s, 0x44000000); g.fill(x, y, s, s, FULL | dark(c)); g.fill(x + 1, y + 1, s - 2, s - 2, FULL | c); g.fill(x + 2, y + 2, s - 4, s - 4, FULL | 0x2B2030); g.fill(x + 2, y + 2, s - 4, s / 3, 0x16FFFFFF); face(g, id, type, x + 3, y + 3, s - 6, dark); }
    /** Without a portrait the emblem of the type is shown: a new follower works at once and gets its picture later. */
    private void face(Ink g, String id, int type, int x, int y, int s, boolean dark) { boolean p = g.has("portrait/" + id); float q = p ? 0 : s * .16F; g.image(p ? "portrait/" + id : "type/" + GrimoireView.TYPES[type], x + q, y + q, s - 2 * q, s - 2 * q, 1, dark); }
    private int move(Ink g, String head, String text, int x, int y, int rgb) { g.text(head, x, y, 1, FULL | rgb, false); int n = para(g, text, x, y + 10, PW, 3, INK); hit(x, y, PW, 10 + n * 9, text, () -> {}); return y + 10 + n * 9; }
    private static void star(Ink g, int x, int y) { int c = FULL | 0xF0C040; g.fill(x + 3, y, 1, 7, c); g.fill(x, y + 3, 7, 1, c); g.fill(x + 1, y + 2, 5, 3, c); g.fill(x + 2, y + 1, 3, 5, c); }
    private static void head(Ink g, String s, int x) { g.text(fit(g, s, PW), x, TOP, 1, FULL | RED, false); rule(g, x, TOP + 10); }
    private static void rule(Ink g, int x, int y) { g.fill(x, y, PW, 1, 0xAA000000 | SOFT); g.fill(x + PW / 2 - 1, y - 1, 3, 3, FULL | RED); }
    private static void stat(Ink g, String a, String b, int x, int y) { g.text(a, x, y, 1, FULL | SOFT, false); g.text(b, x + g.width(a) + 5, y, 1, FULL | INK, false); }
    private static void bar(Ink g, int x, int y, float part, int rgb, String l, String r) { int w = Math.round((PW - 2) * Math.max(0, Math.min(1, part))); g.text(l, x, y, 1, FULL | SOFT, false); g.text(r, x + PW - g.width(r), y, 1, FULL | INK, false); g.fill(x, y + 10, PW, 7, FULL | INK); g.fill(x + 1, y + 11, PW - 2, 5, FULL | 0xBFAF88); g.fill(x + 1, y + 11, w, 5, FULL | rgb); g.fill(x + 1, y + 11, w, 1, 0x55FFFFFF); }
    private void button(Ink g, int x, int y, int w, String s, boolean on, String tip, Runnable r) { g.fill(x, y, w, 14, FULL | (on ? INK : 0x9C8C6C)); g.fill(x + 1, y + 1, w - 2, 12, FULL | (!on ? 0xC0B08A : over(x, y, w, 14) ? 0xA8382E : 0x7E2620)); g.fill(x + 1, y + 1, w - 2, 1, 0x44FFFFFF); mid(g, s, x, w, y + 3, on ? CREAM : 0x807152, on); hit(x, y, w, 14, tip, on ? r : () -> {}); }
    private static void mid(Ink g, String s, int x, int w, int y, int rgb, boolean shadow) { s = fit(g, s, w - 2); g.text(s, x + (w - g.width(s)) / 2, y, 1, FULL | rgb, shadow); }
    private static int para(Ink g, String s, int x, int y, int w, int max, int rgb) { List<String> l = wrap(g, s, w, max); for (int i = 0; i < l.size(); i++) g.text(l.get(i), x, y + i * 9, 1, FULL | rgb, false); return l.size(); }
    private static List<String> wrap(Ink g, String s, int w, int max) {
        List<String> o = new ArrayList<>(); String line = "";
        for (String word : s.split(" ")) { String q = line.isEmpty() ? word : line + " " + word; if (g.width(q) <= w) { line = q; continue; } if (o.size() == max - 1) { o.add(fit(g, q + "...", w)); return o; } if (!line.isEmpty()) o.add(line); line = fit(g, word, w); }
        if (!line.isEmpty()) o.add(line); return o;
    }
    private static String fit(Ink g, String s, int w) { if (g.width(s) <= w) return s; while (!s.isEmpty() && g.width(s + "..") > w) s = s.substring(0, s.length() - 1); return s.stripTrailing() + ".."; }
    private static void frame(Ink g, int x, int y, int w, int h, int c) { g.fill(x, y, w, 1, c); g.fill(x, y + h - 1, w, 1, c); g.fill(x, y + 1, 1, h - 2, c); g.fill(x + w - 1, y + 1, 1, h - 2, c); }
    private static int dark(int c) { return (c >> 16 & 255) * 6 / 10 << 16 | (c >> 8 & 255) * 6 / 10 << 8 | (c & 255) * 6 / 10; }
    private static char letter(int r) { return GrimoireView.RANKS.charAt(Math.max(0, Math.min(8, r))); }
    private static String time(int s) { return s >= 60 ? s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60 : s + " s"; }
    private static String num(double n) { return n >= 1e9 ? String.format(Locale.ROOT, "%.1fB", n / 1e9) : n >= 1e6 ? String.format(Locale.ROOT, "%.1fM", n / 1e6) : n >= 1e4 ? String.format(Locale.ROOT, "%.1fK", n / 1e3) : String.valueOf(Math.round(n)); }
    private Card find(String id) { for (Card c : v.cards()) if (c.id().equals(id)) return c; return null; }

    // ---- input: every method says whether it used the event
    private void hit(int x, int y, int w, int h, String tip, Runnable r) { hits.add(new Hit(x, y, w, h, tip, r)); }
    private boolean over(int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    private Hit at(float x, float y) { for (int i = hits.size() - 1; i >= 0; i--) { Hit h = hits.get(i); if (x >= h.x && y >= h.y && x < h.x + h.w && y < h.y + h.h) return h; } return null; }
    private void turn(int to) { if (to != tab) { tab = to; typing = null; sheet = 0; focus = -1; turned = now; } }
    private void leaf(int by) { int s = Math.max(0, Math.min(sheets - 1, sheet + by)); if (s != sheet) { sheet = s; turned = now; } }
    public boolean click(float x, float y) { keys = false; Hit h = at(x, y); if (h == null) { typing = null; return false; } h.click.run(); return true; }
    public boolean wheel(double dy) { if (sheets < 2) return false; leaf(dy > 0 ? -1 : 1); return true; }
    public boolean tab(int by) { int to = tab; for (int k = 0; k < 6; k++) { to = Math.floorMod(to + by, 6); if (com.newuniverse.nusmp.skill.summon.grimoire.GrimoireRules.pageOpen(to, v.mastery(), v.ultimate())) break; } turn(to); return true; }
    /** Arrow keys walk over everything that can be pressed, enter presses it: the book works without a mouse. */
    public boolean step(int by) { keys = true; focus = hits.isEmpty() ? -1 : Math.floorMod(focus < 0 ? TABS.length - (by < 0 ? 1 : 0) : focus + by, hits.size()); return true; }
    public boolean press() { if (!keys || focus < 0 || focus >= hits.size()) return false; hits.get(focus).click.run(); return true; }
    /** While a name is typed the screen gives every letter and key to these, so E or Space do not close the book. */
    public boolean typing() { return typing != null; }
    public void write(int c) { if (typing != null && typing.codePointCount(0, typing.length()) < GrimoireView.NAME) typing += Character.toString(c); }
    public void rubOut() { if (typing != null && !typing.isEmpty()) typing = typing.substring(0, typing.offsetByCodePoints(typing.length(), -1)); }
    public void endName(boolean keep) { if (typing != null && keep) ask.send(GrimoireView.RENAME, card, GrimoireView.cleanName(typing), 0); typing = null; }
    public int tab() { return tab; }
    int sheets() { return sheets; }
}
