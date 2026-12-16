package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemCastRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemRules;
import com.newuniverse.nusmp.shishou.system.SystemState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner, 7.x, rule 26): the System windows rebuilt on the Forge GUI art. Each page is one of the pictures ({@code textures/gui/system/panel/<name>.png}, 768 x 512, cut out of their background by
 * tools/shishou/build_forge_panels.py) and every number is drawn by the game's own font over the empty slots of that picture; the Authority bar and the notice strip are slices of the HUD sheet. The slot coordinates below are
 * in the 768 x 512 space of the pictures. Pages: Status, Skills (the evolver skills), Evolution (a real tree: the lines of the picture are the prerequisites), Sword (the sword's unlock cards), Casts, Library, Consolidation,
 * Log, Stats. It only draws and asks: every buy, scrap and offer is a packet the server checks. Draw cost: a handful of blits and strings a frame, no allocation beyond the strings. When a panel texture is missing (or the
 * client switch {@code visual.systemForgeArt} is off) {@link #available()} is false and the plain {@link SystemScreen} opens instead.
 */
public class ForgeSystemScreen extends SystemScreen {
    private static final String NS = "anime_multiverse";
    private static final String[] PAGES = {"status", "frame", "frame", "consolidation", "library", "record", "record", "frame", "orders"};
    private static final String[] LABELS = {"Status", "Skills", "Evolve", "Merge", "Library", "Log", "Stats", "Sword", "Casts"};
    private static final int PAGE_STATUS = 0, PAGE_SKILLS = 1, PAGE_EVOLVE = 2, PAGE_MERGE = 3, PAGE_LIBRARY = 4, PAGE_LOG = 5, PAGE_STATS = 6, PAGE_SWORD = 7, PAGE_CASTS = 8;
    private static final int PW = 768, PH = 512;
    /** The panel size on screen: 432 x 288 for the picture pages, larger for the two frame pages (Skills, Evolve, Sword) so every word can be read (6.46.0). */
    private int dw = 432, dh = 288;
    private float k = 432 / (float) PW;
    private static final int WHITE = 0xFFEAF4FF, CYAN = 0xFF78DCF5, GOLD = 0xFFEFE589, GREY = 0xFF96AAC8, DARK = 0xFF282840;
    /** The evolver skills in the order the tree is read: the root, then the three branches, each with two leaves. Positions are the circles of the picture. */
    private static final SystemRules.Node[] TREE = {SystemRules.Node.PARALLEL_THOUGHT, SystemRules.Node.HIGH_SPEED_THOUGHT, SystemRules.Node.SPACE_TIME, SystemRules.Node.DOPPELGANGER_MAX,
            SystemRules.Node.FORM_TRANSFORMATION, SystemRules.Node.HEAVENSIGHT, SystemRules.Node.FINISHING_FLASH, SystemRules.Node.INFERNO_BURST, SystemRules.Node.DOPPELGANGER_SP, SystemRules.Node.SKILL_TAKER_SP};
    /** Centres and radii of the circles, measured by fitting the rings of the picture (a hand estimate was up to 8 px off): {x, y, radius} in tenths of a panel pixel. */
    private static final int[][] TREE_POS = {{3825, 3836, 585}, {1690, 2467, 332}, {3832, 2470, 333}, {5964, 2466, 331}, {1165, 1493, 321}, {2152, 1497, 320}, {3375, 1496, 320}, {4294, 1495, 320}, {5517, 1492, 321}, {6498, 1496, 322}};
    private static final ResourceLocation[] PANEL = new ResourceLocation[PAGES.length];
    private static final ResourceLocation BAR_FILL = tex("hud/bar_fill"), NOTICE = tex("hud/notice"), EMBLEM = tex("hud/emblem"), ANGEL = tex("angel"), TOGGLE_ON = tex("hud/toggle_on"), TOGGLE_OFF = tex("hud/toggle_off");
    private static Boolean present;

    static {
        for (int i = 0; i < PAGES.length; i++) PANEL[i] = tex("panel/" + PAGES[i]);
    }

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(NS, "textures/gui/system/" + n + ".png"); }

    /** True when the art is in the jar and the setting is on. */
    public static boolean available() {
        if (!SystemLook.forge()) return false;
        if (present == null) {
            boolean ok = true;
            try {
                var rm = Minecraft.getInstance().getResourceManager();
                for (ResourceLocation r : PANEL) ok &= rm.getResource(r).isPresent();
                ok &= rm.getResource(BAR_FILL).isPresent() && rm.getResource(NOTICE).isPresent();
            } catch (RuntimeException e) { ok = false; }
            present = ok;
        }
        return present;
    }

    private int x0, y0;                                                            // top left of the panel on the screen
    private int hoverTree = -1;
    private final String[] tip = new String[3];

    public ForgeSystemScreen(SystemNet.View v) {
        super(v);
        this.page = Math.max(0, Math.min(PAGES.length - 1, v.page()));
        this.booting = false;                                                      // the boot lines belong to the plain window
    }

    // ---------------------------------------------------------------- drawing helpers (panel space -> screen)
    private int sx(double px) { return x0 + (int) Math.round(px * k); }
    private int sy(double py) { return y0 + (int) Math.round(py * k); }
    private int sw(double w) { return Math.max(1, (int) Math.round(w * k)); }

    private void text(GuiGraphics g, String t, double px, double py, int color, boolean right, int maxPanelW) {
        String s = font.plainSubstrByWidth(t, Math.max(8, (int) (maxPanelW * k)));
        int x = sx(px) - (right ? font.width(s) : 0);
        g.drawString(font, s, x, sy(py) - 4, color, false);
    }

    private void centred(GuiGraphics g, String t, double cx, double cy, int color, int maxPanelW) {
        String s = font.plainSubstrByWidth(t, Math.max(8, (int) (maxPanelW * k)));
        g.drawString(font, s, sx(cx) - font.width(s) / 2, sy(cy) - 4, color, false);
    }

    private void small(GuiGraphics g, String t, double cx, double cy, int color, float scale, int maxPanelW) {
        g.pose().pushPose();
        g.pose().translate(sx(cx), sy(cy), 0);
        g.pose().scale(scale, scale, 1f);
        String s = font.plainSubstrByWidth(t, (int) (maxPanelW * k / scale));
        g.drawString(font, s, -font.width(s) / 2, -4, color, false);
        g.pose().popPose();
    }

    private static String shortName(String n) {
        return switch (n) {
            case "Form Transformation" -> "Form";
            case "Parallel Thought" -> "Parallel";
            case "Heavensight" -> "Heaven";
            case "Doppelganger Creation (Max)" -> "Doppel";
            case "Complex Doppelganger SP" -> "Dop. SP";
            case "Inferno Burst" -> "Inferno";
            case "Skill Taker SP" -> "Taker SP";
            case "Space-Time Magic" -> "Space-T.";
            case "Finishing Flash" -> "Flash";
            case "High-Speed Thought" -> "Hi-Speed";
            case "Borrowed Skills" -> "Borrowed";
            default -> n;
        };
    }

    private boolean owns(SystemRules.Node n) { return (v.owned() & n.bit()) != 0L; }

    private boolean can(SystemRules.Node n) { return !owns(n) && v.points() >= n.cost && (n.requires < 0 || (v.owned() & (1L << n.requires)) != 0L); }

    // ---------------------------------------------------------------- render
    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        float tt = t();
        float open = Math.min(1f, tt / 5f);
        boolean frame = page == PAGE_SKILLS || page == PAGE_EVOLVE || page == PAGE_SWORD;
        dw = frame ? Math.max(432, Math.min(Math.min(width - 12, 660), (int) ((height - 56) * 1.5f))) : 432;
        dh = dw * PH / PW;
        k = dw / (float) PW;
        x0 = (width - dw) / 2;
        y0 = (height - (dh + 46)) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1f, 1f, 1f, open);
        g.blit(PANEL[page], x0, y0, dw, dh, 0, 0, PW, PH, PW, PH);
        g.setColor(1f, 1f, 1f, 1f);
        hoverNode = -1;
        hoverTree = -1;
        tip[0] = tip[1] = tip[2] = null;
        switch (page) {
            case PAGE_STATUS -> status(g);
            case PAGE_SKILLS -> grid(g, mx, my, false);
            case PAGE_SWORD -> grid(g, mx, my, true);
            case PAGE_EVOLVE -> evolve(g, mx, my);
            case PAGE_MERGE -> merge(g, mx, my);
            case PAGE_LIBRARY -> library(g);
            case PAGE_CASTS -> casts(g);
            default -> record(g, mx, my);
        }
        centred(g, page == PAGE_STATUS && v.stage() >= SystemState.STAGE_LADY ? "THE SYSTEM LADY" : LABELS[page].toUpperCase(java.util.Locale.ROOT) + (page == PAGE_EVOLVE ? "   " + v.points() + " points" : ""), 385, 57, GOLD, 330);
        tabs(g, mx, my);
        notice(g);
        if (hoverTree >= 0 || hoverNode >= 0) tooltip(g, mx, my);
    }

    private void status(GuiGraphics g) {
        // the portrait slot: the wolf-and-sword emblem for the Unique, the Lady herself once she is here
        if (v.stage() >= SystemState.STAGE_LADY) g.blit(ANGEL, sx(172.5 - 85), sy(240 - 106), sw(170), (int) (170 * 1.25 * k), 0, 0, 160, 200, 160, 200);        // centred in the slot (x 61 to 284, y 100 to 410)
        else g.blit(EMBLEM, sx(172.5 - 62), sy(232 - 76), sw(124), (int) (124 * 1.217 * k), 0, 0, 184, 224, 184, 224);
        centred(g, "Rank " + v.rank(), 172, 392, WHITE, 200);
        String[][] rows = {{"Evolution points", String.valueOf(v.points())}, {"Magic stone value", v.stone() + " / " + v.nextStone()}, {"Mana (sword level " + v.level() + ")", v.mana() + " / " + v.maxMana()},
                {"Durability", v.durability() + " / " + v.durabilityMax()}, {v.releaseSecs() > 0 ? "Potential Release" : "Potential Release", v.releaseSecs() > 0 ? v.releaseSecs() + " s left" : v.masteryPct() >= 100 ? "ready" : "locked: mastery " + v.masteryPct() + "%"},
                {v.stage() >= SystemState.STAGE_LADY ? "Authority Transfer" : "Shinso System mastery", v.stage() >= SystemState.STAGE_LADY ? (v.authoritySecs() > 0 ? v.authoritySecs() + " s left" : "ready") : v.masteryPct() + " %"}};
        double[] cy = {131.8, 183.5, 235.5, 286.5, 338.3, 389.5};                      // the centres of the six rows of the picture, measured
        for (int i = 0; i < 6; i++) {
            text(g, rows[i][0], 360, cy[i], WHITE, false, 230);
            text(g, rows[i][1], 702, cy[i], CYAN, true, 190);
        }
        float f = Math.max(0f, Math.min(1f, v.authority() / (float) AuthorityRules.MAX));
        int bw = (int) (612 * k * f);
        if (bw > 0) g.blit(BAR_FILL, sx(84), sy(432.5), bw, sw(30), 0, 0, Math.max(1, (int) (678 * f)), 34, 678, 34);
        centred(g, "Authority " + v.authority() + " / " + AuthorityRules.MAX + (v.authLocked() ? "  (locked)" : ""), 390, 447.5, DARK, 560);
    }

    /** Skills and Sword pages (6.46.0): the empty Forge frame with big readable cards in two columns like the first System window (full name, Japanese name, cost tag, what it needs), five rows, scrolling. */
    private void grid(GuiGraphics g, int mx, int my, boolean sword) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        int lo = sword ? SystemRules.Node.SWORD_SENSORY.ordinal() : 0, hi = sword ? ns.length : SystemRules.Node.SWORD_SENSORY.ordinal();
        int rows = (hi - lo + 1) / 2, shown = 5, maxRow = Math.max(0, rows - shown);
        scroll = Math.max(0, Math.min(maxRow, scroll));
        for (int r = 0; r < shown; r++) {
            for (int c = 0; c < 2; c++) {
                int i = lo + (scroll + r) * 2 + c;
                if (i >= hi) continue;
                SystemRules.Node n = ns[i];
                boolean own = owns(n), canBuy = can(n);
                double px = 72 + c * 322, py = 118 + r * 64;
                int bx = sx(px), by = sy(py), bw = sw(308), bh = sw(56);
                boolean hot = mx >= bx && mx < bx + bw && my >= by && my < by + bh;
                if (hot) { hoverNode = i; tip[0] = n.english; tip[1] = n.blurb; tip[2] = own ? "owned" : n.cost + " Evolution points" + (canBuy ? "  (click to buy)" : ""); }
                int pop = hot && SystemLook.popOut() ? 2 : 0;
                g.fill(bx - pop + 2, by - pop + 3, bx + bw + pop + 2, by + bh + pop + 3, argb(0x000000, 0.35f));
                g.fill(bx - pop, by - pop, bx + bw + pop, by + bh + pop, argb(own ? 0x0E4A60 : canBuy ? 0x1A2A60 : 0x0C1A48, hot ? 0.96f : 0.86f));
                g.fill(bx - pop, by - pop, bx - pop + 3, by + bh + pop, argb(own ? 0x5ACEEA : canBuy ? 0xEFE589 : 0x3A5A9A, 0.95f));        // the coloured edge says what it is: cyan owned, gold can buy, blue locked
                g.renderOutline(bx - pop, by - pop, bw + 2 * pop, bh + 2 * pop, argb(own ? 0x5ACEEA : hot || canBuy ? 0xEFE589 : 0x4A6AAA, hot ? 0.95f : 0.6f));
                g.drawString(font, font.plainSubstrByWidth(n.english, bw - 62), bx + 8, by + 5, own ? 0xFFA8F0D0 : WHITE, false);
                g.drawString(font, font.plainSubstrByWidth(n.japanese, bw - 14), bx + 8, by + 17, 0xFF8AA0C8, false);
                String tag = own ? "owned" : n.cost + " pts";
                g.drawString(font, tag, bx + bw - 6 - font.width(tag), by + 5, own ? CYAN : canBuy ? GOLD : GREY, false);
                String need = own ? "" : n.requires >= 0 && (v.owned() & (1L << n.requires)) == 0L ? "needs " + SystemRules.Node.byOrdinal(n.requires).english : canBuy ? "click to buy" : "not enough points";
                if (!need.isEmpty()) g.drawString(font, font.plainSubstrByWidth(need, bw - 14), bx + 8, by + bh - 12, canBuy ? 0xFFEFE589 : 0xFF6F86AE, false);
            }
        }
        if (maxRow > 0) {                                                              // scroll thumb in a thin track on the right
            int tx = sx(707), ty0 = sy(118), th = sy(118 + 5 * 64 - 8) - ty0;
            g.fill(tx, ty0, tx + 3, ty0 + th, argb(0x1E3A7A, 0.7f));
            int thumb = Math.max(12, th * shown / rows), at = ty0 + (th - thumb) * scroll / maxRow;
            g.fill(tx, at, tx + 3, at + thumb, argb(0xEFE589, 0.9f));
        }
        String hint = sword ? "Telekinesis is always open. Sneak + right click on the sword picks an ability." : "Click a skill to buy it. Casts are on the skill wheel and on the Casts tab. Scroll for more.";
        if (hoverNode >= 0) hint = ns[hoverNode].blurb;
        List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(hint), sw(600));
        for (int i = 0; i < Math.min(2, ls.size()); i++) g.drawString(font, ls.get(i), sx(384) - font.width(ls.get(i)) / 2, sy(448) + i * 10, hoverNode >= 0 ? 0xFFB8D4F0 : GREY, false);
    }

    /** Evolution page (6.46.0): the empty Forge frame with a tree drawn by the game: glowing lines, gold rings, every name on a plate in the normal font, so all of it can be read. */
    private static final int[][] EV = {{384, 392, 30}, {176, 292, 24}, {384, 292, 24}, {592, 292, 24}, {124, 195, 21}, {228, 195, 21}, {332, 195, 21}, {436, 195, 21}, {540, 195, 21}, {644, 195, 21}};
    private static final int[] EV_PARENT = {-1, 0, 0, 0, 1, 1, 2, 2, 3, 3};

    private void evolve(GuiGraphics g, int mx, int my) {
        for (int i = 1; i < TREE.length; i++) {                                         // lines first, under the rings
            int[] a = EV[i], b = EV[EV_PARENT[i]];
            boolean lit = owns(TREE[i]);
            line(g, sx(a[0]), sy(a[1]), sx(b[0]), sy(b[1]), lit ? 0x78F5FF : 0x2A8CB8, lit ? 0.95f : 0.6f);
        }
        for (int i = 0; i < TREE.length; i++) {
            SystemRules.Node n = TREE[i];
            int[] e = EV[i];
            int cx = sx(e[0]), cy = sy(e[1]), r = Math.max(8, (int) Math.round(e[2] * k));
            boolean own = owns(n), canBuy = can(n);
            double dx = mx - cx, dy = my - cy;
            boolean hot = dx * dx + dy * dy <= (double) r * r;
            if (hot) { hoverTree = i; hoverNode = n.ordinal(); tip[0] = n.english; tip[1] = n.blurb; tip[2] = own ? "owned" : (n.requires >= 0 && (v.owned() & (1L << n.requires)) == 0L ? "needs " + SystemRules.Node.byOrdinal(n.requires).english : n.cost + " points" + (canBuy ? "  (click to buy)" : "  (not enough points)")); }
            fillCircle(g, cx, cy, r + 2, argb(own ? 0x78F5FF : canBuy ? 0xEFE589 : 0xB89A4A, hot ? 1f : 0.9f));          // ring
            fillCircle(g, cx, cy, r - 1, argb(own ? 0x0E6A82 : canBuy ? 0x2A3A70 : 0x0A1840, 1f));                          // inside
            if (own) { line(g, cx - r / 2, cy, cx - r / 6, cy + r / 3, 0xEFFFFF, 1f); line(g, cx - r / 6, cy + r / 3, cx + r / 2, cy - r / 3, 0xEFFFFF, 1f); }
            else { String c = String.valueOf(n.cost); g.drawString(font, c, cx - font.width(c) / 2, cy - 4, canBuy ? 0xFFEFE589 : 0xFF8AA0C8, false); }
            boolean above = i >= 4;                                                      // leaves have the plate above, the rest below
            List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(n.english), sw(100));
            int lines = Math.min(3, ls.size()), ph = lines * 10 + 4, pw = 0;
            for (int j = 0; j < lines; j++) pw = Math.max(pw, font.width(ls.get(j)));
            int py = above ? cy - r - 5 - ph : cy + r + 6;
            g.fill(cx - pw / 2 - 3, py, cx + pw / 2 + 3, py + ph, argb(0x050C28, 0.88f));
            g.renderOutline(cx - pw / 2 - 3, py, pw + 6, ph, argb(own ? 0x5ACEEA : hot ? 0xEFE589 : 0x4A6AAA, 0.8f));
            for (int j = 0; j < lines; j++) g.drawString(font, ls.get(j), cx - font.width(ls.get(j)) / 2, py + 3 + j * 10, own ? 0xFFA8F0D0 : WHITE, false);
        }
        String hint = hoverNode >= 0 ? SystemRules.Node.byOrdinal(hoverNode).blurb : v.spFailed() ? "Complex Doppelganger SP: the first try failed, the retry will work." : "Click a ring to buy it with Evolution points. Gold ring: you can buy it now.";
        List<net.minecraft.util.FormattedCharSequence> hs = font.split(Component.literal(hint), sw(600));
        for (int i = 0; i < Math.min(2, hs.size()); i++) g.drawString(font, hs.get(i), sx(384) - font.width(hs.get(i)) / 2, sy(458) + i * 10, hoverNode >= 0 ? 0xFFB8D4F0 : GREY, false);
    }

    /** A glowing line: a wide faint pass and a thin bright one (a few hundred small fills at most). */
    private static void line(GuiGraphics g, int x1, int y1, int x2, int y2, int rgb, float alpha) {
        int len = (int) Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int s = 0; s <= len; s += 1) {
            int x = x1 + (x2 - x1) * s / Math.max(1, len), y = y1 + (y2 - y1) * s / Math.max(1, len);
            if (s % 2 == 0) g.fill(x - 1, y - 1, x + 2, y + 2, argb(rgb, alpha * 0.25f));
            g.fill(x, y, x + 1, y + 1, argb(rgb, alpha));
        }
    }

    private static void fillCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private void merge(GuiGraphics g, int mx, int my) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        List<SystemRules.Node> own = new ArrayList<>();
        for (SystemRules.Node n : ns) if (owns(n)) own.add(n);
        double[] ys = {91, 176, 262, 348};                                              // slot tops (measured); slots are 76 wide and 74 high; the left column starts at x 63.5 and the right one at x 626.5
        for (int i = 0; i < 8; i++) {
            double px = i < 4 ? 63.5 : 626.5, py = ys[i % 4];
            if (i >= own.size()) continue;
            SystemRules.Node n = own.get(i);
            boolean hot = mx >= sx(px) && mx < sx(px + 76) && my >= sy(py) && my < sy(py + 74);
            if (hot) { hoverNode = n.ordinal(); tip[0] = n.english; tip[1] = "Click to scrap it for " + SystemRules.scrapValue(n) + " points."; }
            small(g, shortName(n.english), px + 38, py + 29, hot ? GOLD : WHITE, 0.8f, 70);
            small(g, "+" + SystemRules.scrapValue(n), px + 38, py + 45, CYAN, 0.8f, 70);
        }
        centred(g, "Consolidation", 384, 190, GOLD, 170);
        if (v.stage() >= SystemState.STAGE_LADY) {
            small(g, "She names the skills you", 384, 224, GREY, 0.75f, 170);
            small(g, "hardly use, and asks first.", 384, 240, GREY, 0.75f, 170);
        } else small(g, "Needs the System Lady.", 384, 232, GREY, 0.8f, 170);
        centred(g, v.stage() >= SystemState.STAGE_LADY ? "Ask her to look" : "Locked", 384.5, 386, v.stage() >= SystemState.STAGE_LADY ? WHITE : GREY, 270);
    }

    private void library(GuiGraphics g) {
        boolean has = owns(SystemRules.Node.HEAVENSIGHT);
        String[] t = {has ? "Heavensight is open." : "Closed: buy Heavensight.", has ? "Look at a creature with the" : "(6 points on the Evolve page)", "Core Pierce reads its EP."};
        int[] ys = {168, 281, 394};
        String[] u = {has ? "sword in hand to read it." : "", "", "Records: not yet."};
        for (int i = 0; i < 3; i++) {
            text(g, t[i], 490, ys[i] - 6, has ? 0xFFA8F0D0 : GREY, false, 215);
            if (!u[i].isEmpty()) text(g, u[i], 490, ys[i] + 12, GREY, false, 215);
        }
        small(g, "She stands in the Sanctuary", 190, 478, GREY, 0.8f, 330);
    }

    private void casts(GuiGraphics g) {
        SystemCastRules.Cast[] cs = SystemCastRules.Cast.values();
        double[] ys = new double[7];
        for (int k = 0; k < 7; k++) ys[k] = 100.5 + 46.8 * k;                              // row tops, measured (the rows are 41 high)
        for (int i = 0; i < Math.min(ys.length, cs.length); i++) {
            SystemCastRules.Cast c = cs[i];
            boolean own = owns(c.node);
            text(g, c.english, 128, ys[i] + 20.5, own ? WHITE : GREY, false, 280);
            text(g, c.cost + " Authority", 598, ys[i] + 20.5, own ? GOLD : GREY, true, 170);
            g.blit(own ? TOGGLE_ON : TOGGLE_OFF, sx(622), sy(ys[i] + 6), sw(70), (int) (70 * 0.46 * k), 0, 0, own ? 268 : 260, own ? 124 : 120, own ? 268 : 260, own ? 124 : 120);
        }
        centred(g, "Cast from the skill wheel (the last modes). Authority is her fuel. " + (cs.length > ys.length ? cs[cs.length - 1].english + " too." : ""), 385, 451, GREY, 600);
    }

    private void record(GuiGraphics g, int mx, int my) {
        boolean stats = page == PAGE_STATS;
        List<String> l = stats ? v.stats() : v.log();
        if (l.isEmpty()) { text(g, stats ? "Reading the wielder ..." : "Nothing announced yet.", 90, 130, GREY, false, 500); }
        int rows = 11;
        int max = Math.max(0, l.size() - rows);
        scroll = Math.max(0, Math.min(max, scroll));
        for (int i = 0; i < rows && scroll + i < l.size(); i++) text(g, l.get(scroll + i), 84, 124 + i * 26, scroll + i == 0 ? WHITE : 0xFFB8D4F0, false, 548);
        if (max > 0) {                                                                // the scroll bar of the picture: a thumb in its track
            int th = Math.max(14, (int) (290 * rows / (float) l.size()));
            int ty = 108 + (int) ((290 - th) * (scroll / (float) max));
            g.fill(sx(675), sy(ty), sx(698), sy(ty + th), argb(0xEFE589, 0.8f));
        }
        centred(g, stats ? "Log" : "Stats", 234, 449, WHITE, 270);
        centred(g, "Close", 531, 449, WHITE, 270);
    }

    private void tabs(GuiGraphics g, int mx, int my) {
        int n = PAGES.length, w = dw / n;
        int ty = y0 + dh + 2;
        hoverTab = -1;
        for (int i = 0; i < n; i++) {
            int tx = x0 + i * w;
            boolean on = i == page, hot = mx >= tx && mx < tx + w - 2 && my >= ty && my < ty + 16;
            if (hot) hoverTab = i;
            g.fill(tx, ty, tx + w - 2, ty + 15, argb(on ? 0x2E8CAC : hot ? 0x1F3A6C : 0x0E1838, on ? 0.9f : 0.85f));
            g.renderOutline(tx, ty, w - 2, 15, argb(on || hot ? 0xEFE589 : 0xB89A4A, on ? 0.95f : hot ? 0.9f : 0.55f));
            String s = font.plainSubstrByWidth(LABELS[i], w - 6);
            g.drawString(font, s, tx + (w - 2) / 2 - font.width(s) / 2, ty + 4, on || hot ? 0xFFFFFFFF : 0xFF9FB8D8, false);
        }
    }

    private void notice(GuiGraphics g) {
        int ny = y0 + dh + 20;
        g.blit(NOTICE, x0, ny, dw, 26, 0, 0, 758, 114, 758, 114);
        String c = v.comment();
        if (c == null || c.isEmpty()) return;
        int n = Math.min(c.length(), (int) (Math.max(0f, t() - 6f) * 1.6f));
        g.drawString(font, font.plainSubstrByWidth(c.substring(0, n), dw - 40), x0 + 20, ny + 9, 0xFFFFF4C2, false);
    }

    private void tooltip(GuiGraphics g, int mx, int my) {
        List<Component> lines = new ArrayList<>();
        for (String s : tip) if (s != null) lines.add(Component.literal(s));
        if (!lines.isEmpty()) g.renderComponentTooltip(font, lines, mx, my);
    }

    // ---------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int n = PAGES.length, w = dw / n, ty = y0 + dh + 2;
        if (my >= ty && my < ty + 16 && mx >= x0 && mx < x0 + dw) { int i = (int) ((mx - x0) / w); if (i >= 0 && i < n) { go(i); return true; } }
        if ((page == PAGE_EVOLVE || page == PAGE_SKILLS || page == PAGE_SWORD) && hoverNode >= 0) {
            PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_BUY, hoverNode));
            return true;
        }
        if (page == PAGE_MERGE) {
            if (hoverNode >= 0) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_SCRAP, hoverNode)); return true; }
            if (mx >= sx(237) && mx < sx(532) && my >= sy(362) && my < sy(412)) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_CONSOLIDATE, 0)); onClose(); return true; }
        }
        if (page == PAGE_LOG || page == PAGE_STATS) {
            if (mx >= sx(95) && mx < sx(373) && my >= sy(423) && my < sy(478)) { go(page == PAGE_LOG ? PAGE_STATS : PAGE_LOG); return true; }
            if (mx >= sx(392) && mx < sx(670) && my >= sy(423) && my < sy(478)) { onClose(); return true; }
        }
        return false;
    }

    private void go(int i) {
        page = i;
        scroll = 0;
        if (i != PAGE_CASTS) PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_REFRESH, i));      // the Casts page needs no data from the server
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sxd, double syd) {
        if (page == PAGE_LOG || page == PAGE_STATS) { scroll -= (int) Math.signum(syd) * 2; return true; }
        if (page == PAGE_SKILLS || page == PAGE_SWORD) { scroll -= (int) Math.signum(syd); return true; }
        if (hoverTab >= 0) { go(Math.floorMod(page + (syd > 0 ? -1 : 1), PAGES.length)); return true; }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((page == PAGE_LOG || page == PAGE_STATS || page == PAGE_SKILLS || page == PAGE_SWORD) && (key == 264 || key == 265)) { scroll += key == 264 ? 1 : -1; return true; }
        return super.keyPressed(key, scan, mods);
    }
}
