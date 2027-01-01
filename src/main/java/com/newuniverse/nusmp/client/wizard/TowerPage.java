package com.newuniverse.nusmp.client.wizard;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.client.ui.kit.GrimoireSkin;
import com.newuniverse.nusmp.client.wizard.TowerCanvas.Part;
import com.newuniverse.nusmp.wizard.MagicShelves;
import com.newuniverse.nusmp.wizard.MagicShelves.Shelf;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 7.25.0: what the Tower Wizard's choice shows and how it answers to keys and clicks: the three roads, the open grimoire with a bookmark per element, and the last question before a magic binds. It knows nothing
 * of the game: it draws on a {@link TowerCanvas} of 1280 x 720 units, so the screen, the preview picture and the fit test all show the same page. The page is laid out once per change, not per frame.
 */
final class TowerPage {
    static final int W = 1280, H = 720;
    private static final int INK = GrimoireSkin.INK, DIM = GrimoireSkin.DIM, TITLE = GrimoireSkin.TITLE, CREAM = GrimoireSkin.CREAM, BRASS = GrimoireSkin.BRASS, HI = GrimoireSkin.HI, GOOD = 0x1E603A;
    private static final int[] LIGHTS = {0x60DC82, 0xFF9646, 0xFFDC78};                                                                                      // the light around each road's book
    private static final GrimoireCover[] ROAD_COVERS = {GrimoireCover.FOUR_LEAF, GrimoireCover.THREE_LEAF, GrimoireCover.GOD_TIER};
    private static final MagicType[] ROAD_MAGICS = {MagicType.WIND, MagicType.FLAME, MagicType.LIGHT};
    private static final int[] LEATHER = {0xB03A1A, 0x22609E, 0x28825C, 0x7C5828, 0xB88E28, 0x4A3070, 0x963668};                                             // per bookmark, in the order of MagicShelves.TABS
    private static final String[] ICONS = {"flame", "water", "wind", "earth", "light", "dark", "song"};
    /** The open book: its left upper corner, size and fold. */
    private static final int X = 150, Y = 34, BW = 1010, BH = 624, FOLD = X + BW / 2, LEFT = X + 62, RIGHT = FOLD + 44;

    /** What the page asks of the game. */
    interface Host {
        /** The text of {@code anime_multiverse.tower.<key>}. */
        String word(String key);

        /** What the grimoire of this magic says about itself. */
        String about(MagicType m);

        /** The names of its first pages, three at most. */
        List<String> pages(MagicType m);

        /** The road is taken; {@code wish} is the magic of the Chosen Path, else null. */
        void take(Road road, MagicType wish);

        void close();

        /** A page turned ({@code true}) or a button was pressed. */
        void sound(boolean page);
    }

    private interface Mark { void draw(TowerCanvas c); }

    private record Spot(int x, int y, int w, int h, Runnable click) {
        boolean has(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    private final Host host;
    private final List<Shelf> shelves;
    private final boolean gift, longTrial;
    private final List<String> tabs;
    /** 7.57.0: the roads this server left open, one to three. */
    private final List<Road> open;

    private boolean picking, asking;
    /** {@code road}: the place in {@link #open} of the road that is looked at. */
    private int road, tab, row;
    private MagicType pick;
    private String query = "";

    private final List<Mark> marks = new ArrayList<>();
    private final List<Spot> spots = new ArrayList<>();
    private boolean stale = true, over;
    private double mx = -1, my = -1;
    private float time;
    /** The magics on the open bookmark (or found by the search), and how they are laid out: a heading or up to {@link #cols} magics per row. */
    private List<MagicType> shown = List.of();
    private List<Object> rows = List.of();
    private int cols = 3;

    TowerPage(List<Shelf> shelves, boolean gift, boolean longTrial, Host host) { this(shelves, gift, longTrial, List.of(Road.values()), host); }

    TowerPage(List<Shelf> shelves, boolean gift, boolean longTrial, List<Road> open, Host host) {
        this.open = open;
        road = open.size() / 2;
        this.shelves = shelves;
        this.gift = gift;
        this.longTrial = longTrial;
        this.host = host;
        tabs = MagicShelves.TABS.stream().filter(t -> shelves.stream().anyMatch(s -> s.tab().equals(t))).toList();
        openTab(0);
    }

    // ------------------------------------------------------------------------------------------------ what the player does

    private void changed(boolean page) { stale = true; host.sound(page); }

    private void look(int r) {
        if (r != road) stale = true;
        road = r;
    }

    private void take(Road r) {
        host.sound(true);
        if (r != Road.CHOSEN) host.take(r, null);
        else if (pick != null) { picking = true; stale = true; }
    }

    private void openTab(int t) {
        if (tabs.isEmpty()) return;
        tab = Math.floorMod(t, tabs.size());
        query = "";
        list();
        pick = shown.getFirst();
        stale = true;
    }

    /** Fills {@link #shown} and {@link #rows} from the bookmark or the search, and starts at the top. */
    private void list() {
        String q = query.toLowerCase(Locale.ROOT).strip(), open = tabs.get(tab);
        List<Shelf> from = new ArrayList<>();
        for (Shelf s : shelves) if (!q.isEmpty() || s.tab().equals(open)) from.add(q.isEmpty() ? s : new Shelf(s.tab(), "", s.magics().stream().filter(m -> name(m).toLowerCase(Locale.ROOT).contains(q)).toList()));
        if (!q.isEmpty()) from = List.of(new Shelf(open, "", from.stream().flatMap(s -> s.magics().stream()).toList()));
        shown = from.stream().flatMap(s -> s.magics().stream()).toList();
        cols = shown.size() <= 6 ? 3 : 4;
        rows = new ArrayList<>();
        for (Shelf s : from) {
            if (!s.group().isEmpty()) rows.add(s.group());
            for (int i = 0; i < s.magics().size(); i += cols) rows.add(s.magics().subList(i, Math.min(i + cols, s.magics().size())));
        }
        row = 0;
        stale = true;
    }

    private void choose(MagicType m) {
        if (m == pick) return;
        pick = m;
        reveal(m);
        changed(true);
    }

    /** Scrolls until {@code m} is in sight; nothing to do when the search did not find it. */
    private void reveal(MagicType m) {
        if (!shown.contains(m)) return;
        while (rowOf(m) < row) row--;
        while (rowOf(m) >= row + fits(row)) row++;
        if (row > 0 && rows.get(row - 1) instanceof String && rowOf(m) < row - 1 + fits(row - 1)) row--;      // its heading too
    }

    private int rowOf(MagicType m) {
        for (int i = 0; i < rows.size(); i++) if (rows.get(i) instanceof List<?> l && l.contains(m)) return i;
        return row;
    }

    private void step(int by) {
        int at = shown.indexOf(pick);
        if (!shown.isEmpty()) choose(shown.get(at < 0 ? 0 : Math.clamp(at + by, 0, shown.size() - 1)));
    }

    /** One row up or down: the same column of the next row that holds magics. */
    private void stepRow(int by) {
        int at = rowOf(pick);
        if (!shown.contains(pick) || !(rows.get(at) instanceof List<?> here)) { step(0); return; }
        for (int i = at + by; i >= 0 && i < rows.size(); i += by)
            if (rows.get(i) instanceof List<?> l) { choose((MagicType) l.get(Math.min(here.indexOf(pick), l.size() - 1))); return; }
    }

    private void search(String q) {
        query = q;
        list();
        if (!shown.isEmpty() && !shown.contains(pick)) pick = shown.getFirst();
        reveal(pick);
    }

    private void ask(boolean on) { asking = on; changed(false); }

    void type(char c) {
        if (picking && !asking && query.length() < 20 && (Character.isLetter(c) || c == ' ' && !query.isEmpty())) search(query + c);
    }

    /** False = not a key of this page. */
    boolean key(int k, boolean shift) {
        boolean enter = k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER, esc = k == GLFW.GLFW_KEY_ESCAPE;
        if (asking) {
            if (enter) bind(); else if (esc) ask(false);
        } else if (!picking) {
            if (enter) take(open.get(road));
            else if (esc) host.close();
            else if (k == GLFW.GLFW_KEY_LEFT) look(Math.max(0, road - 1));
            else if (k == GLFW.GLFW_KEY_RIGHT) look(Math.min(open.size() - 1, road + 1));
            else return false;
        } else switch (k) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> ask(true);
            case GLFW.GLFW_KEY_ESCAPE -> { if (query.isEmpty()) back(); else openTab(tab); }
            case GLFW.GLFW_KEY_BACKSPACE -> { if (!query.isEmpty()) search(query.substring(0, query.length() - 1)); }
            case GLFW.GLFW_KEY_TAB -> { openTab(tab + (shift ? -1 : 1)); host.sound(true); }
            case GLFW.GLFW_KEY_LEFT -> step(-1);
            case GLFW.GLFW_KEY_RIGHT -> step(1);
            case GLFW.GLFW_KEY_UP -> stepRow(-1);
            case GLFW.GLFW_KEY_DOWN -> stepRow(1);
            default -> { return false; }
        }
        return true;
    }

    private void back() { picking = false; changed(true); }

    private void bind() { host.take(Road.CHOSEN, pick); }

    void click(double x, double y) {
        for (int i = spots.size() - 1; i >= 0; i--) if (spots.get(i).has(x, y)) { spots.get(i).click().run(); return; }
    }

    /** Looking at a road is enough to light it. */
    void mouse(double x, double y) {
        if (x == mx && y == my) return;
        mx = x;
        my = y;
        if (!picking && y > 90 && y < 640) for (int i = 0; i < open.size(); i++) if (Math.abs(x - roadX(i)) < 190) look(i);
    }

    void wheel(double by) {
        if (!picking || asking) return;
        int to = by > 0 ? Math.max(0, row - 1) : row + fits(row) < rows.size() ? row + 1 : row;
        if (to != row) { row = to; stale = true; }
    }

    // ------------------------------------------------------------------------------------------------ how it looks

    void draw(TowerCanvas c, float seconds) {
        time = seconds;
        if (stale) {
            stale = false;
            marks.clear();
            spots.clear();
            over = false;
            if (picking) book(c); else roads(c);
            over = asking;
            if (asking) question(c);
        }
        for (int i = 0; i < marks.size(); i++) marks.get(i).draw(c);
    }

    private int roadX(int i) { return W / 2 + (2 * i - open.size() + 1) * (open.size() == 2 ? 240 : 204); }

    private void roads(TowerCanvas m) {
        center(m, host.word("title"), W / 2, 20, 3.6f, 0xFFECB0, 1100);
        center(m, host.word(open.size() == 3 ? "sub" : "sub" + open.size()), W / 2, 68, 1.85f, 0xE8D6B4, 1100);
        for (int i = 0; i < open.size(); i++) {
            Road r = open.get(i);
            boolean on = i == road;
            int cx = roadX(i), light = LIGHTS[r.ordinal()], n = r.ordinal(), at = i;
            marks.add(c -> c.part(Part.BEAM, cx - 120, 92, 240, 280, false, (on ? 0x34 : 0x18) << 24 | light));
            marks.add(c -> c.part(Part.GLOW, cx - 170, 66, 340, 340, false, (on ? 0x80 : 0x38) << 24 | light));
            marks.add(c -> c.part(Part.RING, cx - 134, 339, 268, 54, false, (on ? 0xE6 : 0x6E) << 24 | light));
            if (on) {
                marks.add(c -> c.part(Part.RING, cx - 108, 346, 216, 40, false, 0xE6000000 | light));
                marks.add(c -> { for (int q = 0; q < 12; q++) { double a = q * Math.PI / 6 + time * 0.25; c.gem(cx + (int) Math.round(Math.cos(a) * 146), 366 + (int) Math.round(Math.sin(a) * 30), 3, light); } });
                marks.add(c -> c.part(Part.RING, cx - 148, 336, 296, 60, false, 0xE6000000 | light));
            }
            marks.add(c -> c.book(ROAD_COVERS[n], ROAD_MAGICS[n], cx, (on ? 226 : 236) + (float) Math.sin(time * 1.7 + n * 2) * 4, on ? 246 : 212));
            marks.add(c -> c.part(Part.SCROLL, cx - 190, 396, 380, 254, false, on ? 0xFFFFFFFF : 0xFFDCDCDC));
            marks.add(c -> { c.plate(cx - 190, 398, 380, 20, 8, GrimoireSkin.LEATHER, on ? HI : BRASS); c.gem(cx - 190, 408, 6, on ? GrimoireSkin.GREEN : 0x78603C); c.gem(cx + 190, 408, 6, on ? GrimoireSkin.GREEN : 0x78603C); });
            String key = r.id();
            center(m, host.word(key), cx, 426, 2.9f, TITLE, 330);
            center(m, host.word(r == Road.FULL && !longTrial ? "full.time_short" : key + ".time"), cx, 465, 1.75f, DIM, 330);
            wrap(m, host.word(key + ".what"), cx, 493, 1.95f, 26, INK, 310, 2, true);
            center(m, host.word(r == Road.FATE && !gift ? "fate.no_gift" : key + ".odds"), cx, 551, 1.8f, GOOD, 330);
            spots.add(new Spot(cx - 190, 90, 380, 550, () -> look(at)));
            button(m, cx - 110, 576, 220, host.word("take"), on, () -> { look(at); take(r); });
        }
        center(m, host.word("keys"), W / 2, 662, 1.75f, 0xECDCBE, 1200);
    }

    private void book(TowerCanvas m) {
        int color = colorOf(tabs.get(tab)), home = pick == null ? color : colorOf(tabOf(pick));
        for (int i = 0; i < tabs.size(); i++) {
            int t = i, y = Y + 38 + i * 78, leather = colorOf(tabs.get(i));
            boolean on = i == tab && query.isEmpty();
            int x = on ? 4 : 26;
            marks.add(c -> { c.part(Part.BOOKMARK, x, y, X + 14 - x, 64, false, 0xFF000000 | (on ? leather : shade(leather, .72f))); c.part(Part.BOOKMARK_LINE, x, y, X + 14 - x, 64, false, 0xFF000000 | (on ? HI : BRASS)); });
            marks.add(c -> c.icon(ICONS[MagicShelves.TABS.indexOf(tabs.get(t))], x + 20, y + 15, 34));
            left(m, host.word("tab." + tabs.get(i)), x + 60, y + (on ? 21 : 23), on ? 2.1f : 1.75f, CREAM, X - x - 64);
            spots.add(new Spot(x, y, X - x, 64, () -> { openTab(t); host.sound(true); }));
        }
        marks.add(c -> {
            c.fill(X + 8, Y + BH, X + BW + 10, Y + BH + 10, 0x70000000);
            c.plate(X, Y, BW / 2 - 14, BH, 16, shade(home, .45f), BRASS);
            c.plate(FOLD + 14, Y, BW / 2 - 14, BH, 16, shade(home, .45f), BRASS);
            c.fill(FOLD - 16, Y + 6, FOLD + 16, Y + BH - 6, 0xFF000000 | shade(home, .3f));
            c.part(Part.LEAF, X + 16, Y + 4, 487, 610, true, 0xFFFFFFFF);
            c.part(Part.LEAF, FOLD + 2, Y + 4, 487, 610, false, 0xFFFFFFFF);
            for (int i = 0; i < 4; i++) c.corner(i % 2 == 0 ? X - 6 : X + BW - 86, i < 2 ? Y - 6 : Y + BH - 86, i % 2 == 1, i > 1);
            c.fill(FOLD + 3, Y + 32, FOLD + 15, Y + BH + 22, 0xFF801A20);                                       // the silk ribbon and its cut end
            for (int i = 0; i < 6; i++) { c.fill(FOLD + 3, Y + BH + 22 + 2 * i, FOLD + 9 - i, Y + BH + 24 + 2 * i, 0xFF801A20); c.fill(FOLD + 9 + i, Y + BH + 22 + 2 * i, FOLD + 15, Y + BH + 24 + 2 * i, 0xFF801A20); }
        });
        shelf(m);
        if (pick != null) magic(m, home);
    }

    /** The left page: the magics of the bookmark. */
    private void shelf(TowerCanvas m) {
        left(m, query.isEmpty() ? host.word("tab." + tabs.get(tab)) : host.word("found"), LEFT, Y + 44, 3.4f, TITLE, 270);
        right(m, host.word("count").replace("%s", String.valueOf(shown.size())), FOLD - 44, Y + 58, 1.8f, DIM, 110);
        if (shown.isEmpty()) wrap(m, host.word("none"), LEFT, Y + 130, 1.95f, 26, INK, 390, 3, false);
        int y = Y + 96, size = cols == 3 ? 142 : 80, cell = 400 / cols;
        for (int i = row; i < row + fits(row); i++) {
            int top = y;
            if (rows.get(i) instanceof String group) {
                String head = host.word("group." + group.toLowerCase(Locale.ROOT).replace(' ', '_'));
                int end = LEFT + left(m, head, LEFT, y, 1.75f, DIM, 300) + 12;
                marks.add(c -> c.fill(end, top + 12, FOLD - 58, top + 13, 0xFF000000 | BRASS));
                y += 26;
                continue;
            }
            List<?> magics = (List<?>) rows.get(i);
            for (int k = 0; k < magics.size(); k++) {
                MagicType magic = (MagicType) magics.get(k);
                int cx = LEFT + cell * k + cell / 2, cy = y + size / 2, x0 = cx - cell / 2;
                boolean on = magic == pick;
                if (on) marks.add(c -> c.part(Part.GLOW, cx - size * 4 / 5, cy - size * 4 / 5, size * 8 / 5, size * 8 / 5, false, 0xD2FFBE3C));
                marks.add(c -> c.book(GrimoireCover.THREE_LEAF, magic, cx, cy, size * (on || !asking && mx >= x0 && mx < x0 + cell && my >= top && my < top + size + 26 ? 1.07f : 1f)));
                center(m, name(magic), cx, y + size + 7, cols == 3 ? 1.95f : 1.6f, on ? TITLE : INK, cell - 6);
                spots.add(new Spot(x0, y, cell, size + 30, () -> choose(magic)));
            }
            y += rowHeight(rows.get(i));
        }
        int all = rows.size(), fit = fits(row);
        if (fit < all) marks.add(c -> {
            int h = BH - 204, from = Y + 100 + h * row / all, to = Y + 100 + h * (row + fit) / all;
            c.fill(FOLD - 40, Y + 100, FOLD - 34, Y + 100 + h, 0xFF000000 | GrimoireSkin.CARD);
            c.fill(FOLD - 40, from, FOLD - 34, to, 0xFF000000 | BRASS);
        });
        marks.add(c -> c.plate(LEFT, Y + BH - 92, 300, 32, 10, GrimoireSkin.CARD, query.isEmpty() ? BRASS : HI));
        left(m, query.isEmpty() ? host.word("search") : query + "_", LEFT + 16, Y + BH - 84, 1.7f, query.isEmpty() ? DIM : INK, 270);
    }

    /** The right page: what this magic is, and what the tower rolls. */
    private void magic(TowerCanvas m, int color) {
        int tx = RIGHT + 206;
        marks.add(c -> { c.part(Part.GLOW, RIGHT - 50, Y + 32, 292, 292, false, 0x60000000 | color); c.book(GrimoireCover.THREE_LEAF, pick, RIGHT + 96, Y + 178 + (float) Math.sin(time * 1.7) * 3, 228); });
        left(m, pick.displayName, tx, Y + 62, 2.7f, TITLE, 200);
        left(m, host.word("tab." + tabOf(pick)), tx, Y + 100, 1.8f, DIM, 200);
        wrap(m, sentences(m, host.about(pick), 1.7f, 200, 7), tx, Y + 132, 1.7f, 23, INK, 200, 7, false);
        left(m, host.word("pages"), RIGHT + 4, Y + 316, 2.1f, TITLE, 194);
        List<String> pages = host.pages(pick);
        for (int i = 0; i < pages.size(); i++) {
            int y = Y + 349 + i * 27;
            marks.add(c -> c.gem(RIGHT + 14, y + 9, 5, color));
            left(m, pages.get(i), RIGHT + 30, y, 1.9f, INK, 172);
        }
        left(m, host.word("rest"), RIGHT + 212, Y + 316, 1.9f, TITLE, 196);
        for (int i = 0; i < 3; i++) left(m, host.word("rest." + i), RIGHT + 212, Y + 349 + i * 27, 1.8f, INK, 196);
        button(m, RIGHT + 4, Y + BH - 142, 262, host.word("bind"), true, () -> ask(true));
        button(m, RIGHT + 280, Y + BH - 142, 124, host.word("back"), false, this::back);
        left(m, host.word("once_more"), RIGHT + 4, Y + BH - 88, 1.6f, DIM, 400);
    }

    private void question(TowerCanvas m) {
        int w = 620, h = 236, x = (W - w) / 2, y = (H - h) / 2;
        spots.clear();
        marks.add(c -> {
            c.lift();
            c.fill(-W, -H, 2 * W, 2 * H, 0xA0000000);
            c.plate(x, y, w, h, 16, GrimoireSkin.PARCHMENT, BRASS);
            c.plate(x + 6, y + 6, w - 12, h - 12, 12, GrimoireSkin.PARCHMENT, BRASS);
        });
        center(m, host.word("sure").replace("%s", pick.displayName), W / 2, y + 34, 2.9f, TITLE, w - 60);
        wrap(m, host.word("sure.what"), W / 2, y + 84, 1.9f, 26, INK, w - 80, 2, true);
        button(m, x + 60, y + h - 72, 270, host.word("sure.yes"), true, this::bind);
        button(m, x + w - 230, y + h - 72, 170, host.word("sure.no"), false, () -> ask(false));
    }

    // ------------------------------------------------------------------------------------------------ helpers

    static String name(MagicType m) { return m.displayName.replaceFirst(" Magic$", ""); }

    private String tabOf(MagicType m) {
        for (Shelf s : shelves) if (s.magics().contains(m)) return s.tab();
        return tabs.get(tab);
    }

    private static int colorOf(String tab) { return LEATHER[MagicShelves.TABS.indexOf(tab)]; }

    private int rowHeight(Object r) { return r instanceof String ? 26 : cols == 3 ? 188 : 116; }

    /** How many rows from {@code first} on have room; a heading never stands alone at the bottom. */
    private int fits(int first) {
        int room = BH - 200, n = 0;
        while (first + n < rows.size() && (room -= rowHeight(rows.get(first + n))) >= 0) n++;
        while (n > 1 && first + n < rows.size() && rows.get(first + n - 1) instanceof String) n--;
        return n;
    }

    private static int shade(int rgb, float k) { return (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k); }

    private void button(TowerCanvas m, int x, int y, int w, String label, boolean main, Runnable click) {
        boolean top = over;
        marks.add(c -> {
            boolean hot = top == asking && mx >= x && mx < x + w && my >= y && my < y + 38;
            c.plate(x, y, w, 38, 10, main ? hot ? 0x2F9A5C : GrimoireSkin.GREEN : hot ? 0xE6D8AE : GrimoireSkin.CARD, main || hot ? HI : BRASS);
        });
        center(m, label, x + w / 2, y + 9, 2.05f, main ? CREAM : INK, w - 20);
        spots.add(new Spot(x, y, w, 38, () -> { host.sound(false); click.run(); }));
    }

    private int left(TowerCanvas m, String s, int x, int y, float size, int rgb, int max) { return line(m, s, x, y, size, rgb, max, 0); }

    private void center(TowerCanvas m, String s, int x, int y, float size, int rgb, int max) { line(m, s, x, y, size, rgb, max, 1); }

    private void right(TowerCanvas m, String s, int x, int y, float size, int rgb, int max) { line(m, s, x, y, size, rgb, max, 2); }

    /** One line that never grows past {@code max}: it shrinks by a quarter at most, then ends in dots. {@code halves}: how many halves of its width lie left of x. Its width. */
    private int line(TowerCanvas m, String s, int x, int y, float size, int rgb, int max, int halves) {
        float k = Math.max(size * 0.75f, Math.min(size, size * max / Math.max(1, m.width(s, size))));
        String t = cut(m, s, k, max);
        int w = m.width(t, k), dy = Math.round((size - k) * 6);
        marks.add(c -> c.text(t, x - w * halves / 2, y + dy, k, rgb));
        return w;
    }

    private static String cut(TowerCanvas m, String s, float size, int max) {
        if (m.width(s, size) <= max) return s;
        int n = s.length();
        while (n > 0 && m.width(s.substring(0, n).stripTrailing() + "...", size) > max) n--;
        return s.substring(0, n).stripTrailing() + "...";
    }

    /** Whole words on {@code most} lines at most; what is left over ends in dots. */
    private void wrap(TowerCanvas m, String s, int x, int y, float size, int step, int rgb, int max, int most, boolean centered) {
        List<String> lines = split(m, s, size, max);
        for (int i = 0; i < Math.min(most, lines.size()); i++) line(m, i == most - 1 && lines.size() > most ? cut(m, lines.get(i) + " ...", size, max) : lines.get(i), x, y + i * step, size, rgb, max, centered ? 1 : 0);
    }

    private static List<String> split(TowerCanvas m, String s, float size, int max) {
        List<String> lines = new ArrayList<>();
        String now = "";
        for (String word : s.strip().split("\\s+")) {
            String longer = now.isEmpty() ? word : now + " " + word;
            if (now.isEmpty() || m.width(longer, size) <= max) { now = longer; continue; }
            lines.add(now);
            now = word;
        }
        if (!now.isEmpty()) lines.add(now);
        return lines;
    }

    /** As many whole sentences (or parts up to a dash) of {@code s} as {@code most} lines hold, the first one at least. */
    private static String sentences(TowerCanvas m, String s, float size, int max, int most) {
        int end;
        while (split(m, s, size, max).size() > most && (end = Math.max(s.lastIndexOf(". "), s.lastIndexOf(" - "))) > 0) s = s.substring(0, end) + ".";
        return s;
    }
}
