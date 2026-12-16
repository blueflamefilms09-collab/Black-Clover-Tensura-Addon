package com.newuniverse.nusmp.client.ui.system;

import java.util.ArrayList;
import java.util.List;

/**
 * The look and feel of the Shinso System window as ONE reusable part: boot lines, turning rune ring, glass panel with a breathing edge, tabs, rows, bars, a comment line that types itself.
 * A menu only says what stands on its pages. Pure code, no Minecraft classes. Coordinates inside a page: 0,0 = top left of the window, W x H.
 */
public abstract class SystemPanel {
    public static final int W = 340, H = 262, TOP = 50, BOTTOM = H - 32, BOOT_TICKS = 30;
    protected static final int TEXT = 0xE8F4FF, DIM = 0x8FA5B4, OK = 0x9FF0C8, WARN = 0xFFE0A0, LOCKED = 0x5A6E7E;

    /** accent = lines and tabs, gold = the thing that matters most on a page, top/bottom = the glass. Give each system its own colours, keep everything else the same. */
    public record Skin(int accent, int gold, int top, int bottom, String art) {
        public static final Skin SHINSO = new Skin(0x5ACEEA, 0xEFE589, 0x10204A, 0x070D22, "system/angel");
        public static final Skin SAIYAN = new Skin(0xFFB43C, 0xFFF08A, 0x3A1C08, 0x140806, "");
    }
    /** One line of a list. state: 0 locked, 1 open, 2 in use, 3 mastered. part = 0..1 for a bar, below 0 = no bar. */
    public record Row(String id, String name, String right, int state, float part, String tip) {}
    private record Hit(int x, int y, int w, int h, String tip, Runnable click) {}

    protected final Skin skin;
    protected int page, scroll, rows;
    private final List<Hit> hits = new ArrayList<>();
    private int focus = -1;
    private boolean keys;
    private String said = "";
    private float saidAt;

    protected SystemPanel(Skin skin) { this.skin = skin; }
    protected abstract String title();
    protected abstract String[] tabs();
    protected abstract void page(UiInk g, float mx, float my);
    protected abstract String comment();
    protected String[] boot() { return new String[0]; }

    /** @param age ticks since the window opened; motion false = everything stands still at once (the player's "no motion" option) */
    public final void draw(UiInk g, float mx, float my, float age, boolean motion) {
        float in = motion ? Math.min(1, age / 6) : 1, t = motion ? age : 0;
        hits.clear();
        g.picture("system/rune_ring", W / 2F, H / 2F, 300, t * .6F, .22F * in);
        g.gradient(0, 0, W, H, argb(skin.top, .93F * in), argb(skin.bottom, .96F * in));
        if (!skin.art.isEmpty()) g.picture(skin.art, W - 70, H - 96, 150, 0, .16F * in);
        frame(g, 0, 0, W, H, skin.accent, .9F * in);
        frame(g, -2, -2, W + 4, H + 4, skin.accent, (.22F + .14F * (float) Math.sin(t * .12F)) * in);
        if (motion && age > 8 && age < 34) g.fill(1, (int) ((age - 8) / 26 * (H - 2)), W - 2, 1, argb(skin.gold, .5F));         // one scan line runs down when it opens
        String[] boot = boot();
        if (motion && age < BOOT_TICKS && boot.length > 0) {
            for (int i = 0; i < boot.length && i * 5 < age - 3; i++) g.text(boot[i], 14, 22 + i * 13, argb(i == 0 ? skin.gold : DIM, 1));
            return;
        }
        g.text(title(), 10, 8, argb(skin.gold, 1));
        String[] tabs = tabs();
        int step = (W - 12) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            int x = 6 + i * step, n = i;
            boolean on = i == page, over = in(mx, my, x, 24, step - 2, 16);
            g.fill(x, 24, step - 2, 16, argb(on ? skin.accent : 0xFFFFFF, on ? .30F : over ? .14F : .06F));
            if (on) g.fill(x, 39, step - 2, 1, argb(skin.gold, 1));
            g.text(clip(g, tabs[i], step - 6), x + (step - 2 - g.width(clip(g, tabs[i], step - 6))) / 2, 28, argb(on ? TEXT : DIM, 1));
            hits.add(new Hit(x, 24, step - 2, 16, "", () -> open(n)));
        }
        page(g, mx, my);
        String c = comment() == null ? "" : comment();
        if (!c.equals(said)) { said = c; saidAt = age; }
        g.fill(0, H - 28, W, 28, argb(0, .35F));
        g.fill(0, H - 28, W, 1, argb(skin.accent, .4F));
        Hit h = keys && focus >= 0 && focus < hits.size() ? hits.get(focus) : at(mx, my);
        if (keys && h != null) frame(g, h.x - 1, h.y - 1, h.w + 2, h.h + 2, skin.gold, 1);
        String line = h != null && !h.tip.isEmpty() ? h.tip : motion ? c.substring(0, (int) Math.min(c.length(), Math.max(0, age - saidAt) * 1.6F)) : c;
        int rgb = h != null && !h.tip.isEmpty() ? TEXT : skin.gold, cut = line.length();
        while (g.width(line.substring(0, cut)) > W - 16) { int sp = line.lastIndexOf(' ', cut - 1); cut = sp > 0 ? sp : cut - 1; }      // two lines, broken between words
        g.text(line.substring(0, cut), 8, H - 23, argb(rgb, 1));
        if (cut < line.length()) g.text(clip(g, line.substring(cut).trim(), W - 16), 8, H - 12, argb(rgb, 1));
    }

    // ---- what pages are built from
    protected final void heading(UiInk g, String s, int x, int y, int w) { g.text(s, x, y, argb(skin.gold, 1)); g.fill(x, y + 10, w, 1, argb(skin.accent, .35F)); }
    protected final void label(UiInk g, String s, int x, int y, int rgb) { g.text(clip(g, s, W - x - 8), x, y, argb(rgb, 1)); }
    protected final void bar(UiInk g, int x, int y, int w, float part, int rgb, String left, String right) {
        g.text(left, x, y, argb(DIM, 1)); g.text(right, x + w - g.width(right), y, argb(TEXT, 1));
        g.fill(x, y + 10, w, 5, argb(0, .5F));
        g.fill(x, y + 10, Math.round(w * Math.max(0, Math.min(1, part))), 5, argb(rgb, 1));
        g.fill(x, y + 10, Math.round(w * Math.max(0, Math.min(1, part))), 1, argb(0xFFFFFF, .35F));
    }
    protected final void button(UiInk g, float mx, float my, int x, int y, int w, String s, boolean on, String tip, Runnable click) {
        g.fill(x, y, w, 15, argb(on ? skin.accent : 0xFFFFFF, on ? in(mx, my, x, y, w, 15) ? .5F : .3F : .05F)); frame(g, x, y, w, 15, on ? skin.accent : LOCKED, .8F);
        g.text(clip(g, s, w - 4), x + (w - g.width(clip(g, s, w - 4))) / 2, y + 4, argb(on ? TEXT : LOCKED, 1));
        hits.add(new Hit(x, y, w, 15, tip, on ? click : () -> {}));
    }
    /** A list in cols columns that scrolls with the wheel. click gets the row that was pressed; a locked row only shows its tip. */
    protected final void list(UiInk g, float mx, float my, int x, int y, int w, int bottom, int cols, List<Row> all, java.util.function.Consumer<Row> click) {
        int show = Math.max(1, (bottom - y) / 18), cw = w / cols;
        rows = Math.max(0, (all.size() + cols - 1) / cols - show); scroll = Math.max(0, Math.min(rows, scroll));
        for (int i = scroll * cols; i < Math.min(all.size(), (scroll + show) * cols); i++) {
            Row r = all.get(i); int rx = x + i % cols * cw, ry = y + (i / cols - scroll) * 18, rw = cw - 4, rgb = r.state == 0 ? LOCKED : r.state == 2 ? skin.gold : r.state == 3 ? OK : TEXT;
            boolean over = in(mx, my, rx, ry, rw, 16);
            g.fill(rx, ry, rw, 16, argb(r.state == 2 ? skin.accent : 0xFFFFFF, r.state == 2 ? .26F : over ? .13F : .05F)); g.fill(rx, ry, 2, 16, argb(rgb, 1));
            String right = clip(g, r.right, rw / 2);
            g.text(clip(g, r.name, rw - 12 - g.width(right)), rx + 6, ry + 4, argb(rgb, 1)); g.text(right, rx + rw - 4 - g.width(right), ry + 4, argb(DIM, 1));
            if (r.part >= 0) { g.fill(rx + 2, ry + 15, rw - 2, 1, argb(0, .6F)); g.fill(rx + 2, ry + 15, Math.round((rw - 2) * Math.min(1, r.part)), 1, argb(r.state == 3 ? OK : skin.accent, 1)); }
            hits.add(new Hit(rx, ry, rw, 16, r.tip, r.state == 0 ? () -> {} : () -> click.accept(r)));
        }
        if (rows > 0) { int len = bottom - y, th = Math.max(10, len * show / (show + rows)); g.fill(x + w, y, 2, len, argb(0xFFFFFF, .08F)); g.fill(x + w, y + (len - th) * scroll / rows, 2, th, argb(skin.accent, .8F)); }
    }

    // ---- input: every method says whether it used the event
    public final boolean click(float mx, float my) { keys = false; Hit h = at(mx, my); if (h == null) return false; h.click.run(); return true; }
    public final boolean wheel(double dy) { scroll = Math.max(0, Math.min(rows, scroll - (int) Math.signum(dy))); return rows > 0; }
    public final boolean tab(int by) { open(Math.floorMod(page + by, tabs().length)); return true; }
    /** Arrow keys walk over everything that can be pressed, enter presses it: the window works without a mouse. */
    public final boolean step(int by) { keys = true; focus = hits.isEmpty() ? -1 : Math.floorMod(focus < 0 ? tabs().length - (by < 0 ? 1 : 0) : focus + by, hits.size()); return true; }
    public final boolean press() { if (!keys || focus < 0 || focus >= hits.size()) return false; hits.get(focus).click.run(); return true; }
    public void open(int p) { page = p; scroll = 0; focus = -1; }
    public final int page() { return page; }

    private Hit at(float mx, float my) { for (int i = hits.size() - 1; i >= 0; i--) if (in(mx, my, hits.get(i).x, hits.get(i).y, hits.get(i).w, hits.get(i).h)) return hits.get(i); return null; }
    protected static boolean in(float mx, float my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    protected static int argb(int rgb, float a) { return Math.round(Math.max(0.02F, Math.min(1, a)) * 255) << 24 | rgb & 0xFFFFFF; }      // never alpha 0: the font draws alpha 0 as solid
    protected static void frame(UiInk g, int x, int y, int w, int h, int rgb, float a) { int c = argb(rgb, a); g.fill(x, y, w, 1, c); g.fill(x, y + h - 1, w, 1, c); g.fill(x, y + 1, 1, h - 2, c); g.fill(x + w - 1, y + 1, 1, h - 2, c); }
    protected static String clip(UiInk g, String s, int w) { if (g.width(s) <= w) return s; while (!s.isEmpty() && g.width(s + "..") > w) s = s.substring(0, s.length() - 1); return s + ".."; }
}
