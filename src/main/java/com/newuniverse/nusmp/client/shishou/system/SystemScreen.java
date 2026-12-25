package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemRules;
import com.newuniverse.nusmp.shishou.system.SystemState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Why: the System screen, the owner's "3D pop-up": a blue-glass window that tilts toward the mouse, with a slowly turning rune ring behind it, cards that float in front of it (parallax) and a soft shadow under each.
 * Six pages: Status, Skills, Evolution (buy), Consolidation (scrap, System Lady only), Library, Announcements. It only draws and asks: every buy and scrap is a packet the server checks. Draw cost: a few dozen fills
 * and blits a frame, no allocation beyond the text strings.
 */
public class SystemScreen extends Screen {
    private static final ResourceLocation RING = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/rune_ring.png");
    private static final ResourceLocation WOLF = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/wolf.png");
    private static final ResourceLocation ANGEL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/angel.png");
    private static final String[] TABS = {"Status", "Skills", "Evolution", "Consolidation", "Library", "Announcements", "Stats", "Sword"};
    private static final int TAB_W = 38, TAB_STEP = 39, BOOT_TICKS = 56, ROWS = 11;
    private static final String[] BOOT_LINES = {"SHINSO SYSTEM", "Linking to Shishou ... OK", "Reading skills ... OK", "Reading magic stone value ... OK", "Evolution points ... OK", "Announce-san online."};
    protected static boolean bootShown;
    /** The evolver skills are the nodes before the sword's own abilities (ordinals are saved bits, appended). */
    private static final int EVOLVERS = SystemRules.Node.SWORD_SENSORY.ordinal();
    private static final int W = 340, H = 262, INK = 0xFF0B1430, CYAN = 0x5ACEEA, GOLD = 0xEFE589;

    protected SystemNet.View v;
    protected int page;
    protected long born = System.currentTimeMillis();
    protected int hoverNode = -1, hoverTab = -1, scroll;
    protected boolean booting = com.newuniverse.nusmp.client.shishou.system.SystemLook.boot() && !bootShown;

    public SystemScreen(SystemNet.View v) {
        super(Component.literal("System"));
        this.v = v;
        this.page = Math.max(0, Math.min(7, v.page()));
    }

    public void update(SystemNet.View nv) { v = nv; }

    @Override public boolean isPauseScreen() { return false; }

    protected static int argb(int rgb, float a) { return (Math.max(0, Math.min(255, (int) (a * 255))) << 24) | (rgb & 0xFFFFFF); }

    protected float t() { return (System.currentTimeMillis() - born) / 50f; }

    /** No vanilla blur: the window draws its own dim backdrop in render (ScreenBlurGuardTest). */
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        float tt = t();
        int cx = width / 2, cy = height / 2;
        float dx = Math.max(-1f, Math.min(1f, (mx - cx) / (float) (W / 2))), dy = Math.max(-1f, Math.min(1f, (my - cy) / (float) (H / 2)));
        float open = Math.min(1f, tt / 6f);
        boolean tilt = SystemLook.tilt(), pop = SystemLook.popOut();
        if (!tilt) { dx = 0f; dy = 0f; }                                        // the window unfolds in 6 ticks
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // the rune ring behind: turns slowly, shifts against the mouse (far layer)
        g.pose().pushPose();
        g.pose().translate(cx - dx * 10, cy - dy * 8, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(tt * 0.35f));
        g.setColor(1f, 1f, 1f, 0.55f * open);
        g.blit(RING, -150, -150, 300, 300, 0, 0, 256, 256, 256, 256);
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();
        // the window: tilts toward the mouse (a squash in the orthographic GUI reads as a tilt), scales in
        g.pose().pushPose();
        g.pose().translate(cx, cy, 10);
        g.pose().scale(open * (1f - 0.02f * Math.abs(dx)), open * (1f - 0.02f * Math.abs(dy)), 1f);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(dx * 0.6f));
        int x = -W / 2, y = -H / 2;
        g.fill(x + 6, y + 8, x + W + 6, y + H + 8, argb(0x000000, 0.45f));            // the drop shadow
        g.fillGradient(x, y, x + W, y + H, argb(0x10204A, 0.96f), argb(0x070D22, 0.97f));
        g.renderOutline(x, y, W, H, argb(CYAN, 0.9f));
        g.renderOutline(x - 2, y - 2, W + 4, H + 4, argb(CYAN, 0.18f + 0.1f * (float) Math.sin(tt * 0.12)));
        g.fill(x + 2, y + 2, x + W - 2, y + 4, argb(GOLD, 0.8f));
        g.drawString(font, (v.stage() >= SystemState.STAGE_LADY ? "THE SYSTEM LADY" : "SHINSO SYSTEM"), x + 10, y + 9, 0xFF000000 | CYAN, true);
        g.drawString(font, "Rank " + v.rank() + "   Evolution points " + v.points(), x + W - 10 - font.width("Rank " + v.rank() + "   Evolution points " + v.points()), y + 9, 0xFF000000 | GOLD, true);
        // tabs: the one under the mouse pops out (taller, brighter, with a shadow)
        hoverTab = -1;
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 8 + i * TAB_STEP, ty = y + 24;
            boolean on = i == page;
            boolean hot = !booting && mx - cx >= tx && mx - cx < tx + TAB_W && my - cy >= ty - 2 && my - cy < ty + 14;
            if (hot) hoverTab = i;
            int lift = hot && pop ? 3 : 0;
            if (lift > 0) g.fill(tx + 1, ty + 3, tx + TAB_W + 2, ty + 17, argb(0x000000, 0.5f));
            g.fill(tx, ty - lift, tx + TAB_W, ty + 14, argb(on ? CYAN : hot ? 0x2A4A8A : 0x1A2A55, on ? 0.35f : hot ? 0.95f : 0.8f));
            g.renderOutline(tx, ty - lift, TAB_W, 14 + lift, argb(hot ? GOLD : CYAN, on || hot ? 0.9f : 0.3f));
            String label = i == 2 ? "Evolve" : i == 3 ? "Consol." : i == 5 ? "Log" : TABS[i];
            label = font.plainSubstrByWidth(label, TAB_W - 2);
            g.drawString(font, label, tx + TAB_W / 2 - font.width(label) / 2, ty + 3 - lift, on || hot ? 0xFFFFFFFF : 0xFF9FB8D8, false);
        }
        hoverNode = -1;
        int px = x + 10, py = y + 46;
        if (booting) boot(g, px, py, tt);
        else switch (page) {
            case 0 -> status(g, px, py);
            case 1 -> skills(g, px, py, mx - cx, my - cy, false, 0, EVOLVERS);
            case 2 -> skills(g, px, py, mx - cx, my - cy, true, 0, EVOLVERS);
            case 7 -> sword(g, px, py, mx - cx, my - cy);
            case 3 -> consolidation(g, px, py, mx - cx, my - cy);
            case 4 -> library(g, px, py);
            case 6 -> lines(g, px, py, v.stats(), "Reading the wielder ...");
            default -> lines(g, px, py, v.log(), "Nothing announced yet.");
        }
        if (!booting) comment(g, x + 10, y + H - 26, tt);
        // the floating cards sit in front (parallax): the wolf sigil and, once she is here, the angel
        g.pose().pushPose();
        g.pose().translate(dx * 6, dy * 5, 30);
        g.setColor(1f, 1f, 1f, 0.9f);
        if (v.stage() >= SystemState.STAGE_LADY) g.blit(ANGEL, x + W - 56, y + H - 64, 44, 55, 0, 0, 160, 200, 160, 200);     // 7.x: once she is in control she takes the wolf's place, bottom right, clear of every card and bar
        else g.blit(WOLF, x + W - 44, y + H - 44, 34, 34, 0, 0, 32, 32, 32, 32);
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();
        g.pose().popPose();
        g.setColor(1f, 1f, 1f, 1f);
        super.render(g, mx, my, partial);
    }

    private void bar(GuiGraphics g, int x, int y, int w, float frac, int rgb, String label) {
        g.fill(x, y, x + w, y + 8, argb(0x000000, 0.6f));
        g.fill(x, y, x + (int) (w * Math.max(0f, Math.min(1f, frac))), y + 8, argb(rgb, 0.85f));
        g.renderOutline(x, y, w, 8, argb(CYAN, 0.5f));
        g.drawString(font, font.plainSubstrByWidth(label, w - 8), x + 4, y, 0xFFFFFFFF, true);
    }

    /** One line, cut to the width of the window area (nothing ever leaves the window). */
    private void line(GuiGraphics g, String t, int x, int y, int color) { g.drawString(font, font.plainSubstrByWidth(t, W - 20 - (x - (-W / 2 + 10))), x, y, color, false); }

    /** A wrapped paragraph inside the window, at most {@code maxLines} lines. */
    private int wrap(GuiGraphics g, String t, int x, int y, int w, int color, int maxLines) {
        var parts = font.split(Component.literal(t), w);
        int n = Math.min(maxLines, parts.size());
        for (int i = 0; i < n; i++) g.drawString(font, parts.get(i), x, y + i * 10, color, false);
        return n * 10;
    }

    private void status(GuiGraphics g, int x, int y) {
        int colW = 150, rx = x + 166;                                                                        // two columns inside the 340 px window: left 150, right 150
        line(g, "Name: Shishou (Teacher)   Race: Intelligence Weapon", x, y, 0xFFE8F4FF);
        long span = Math.max(1L, v.nextStone() - SystemRules.stoneFor(Math.max(SystemRules.BASE_RANK, v.rank())));
        float into = (v.stone() - SystemRules.stoneFor(Math.max(SystemRules.BASE_RANK, v.rank()))) / (float) span;
        g.drawString(font, "Self-Evolution", x, y + 16, 0xFF000000 | GOLD, false);
        bar(g, x, y + 28, colW, into, 0xEFE589, "Stones " + v.stone() + " / " + v.nextStone());
        g.drawString(font, "Mana", x, y + 46, 0xFF9FD8FF, false);
        bar(g, x, y + 58, colW, v.maxMana() <= 0 ? 0 : v.mana() / (float) v.maxMana(), 0x4DA6FF, v.mana() + " / " + v.maxMana() + " (Lv " + v.level() + ")");
        g.drawString(font, "Durability", x, y + 76, 0xFFFFE0A0, false);
        bar(g, x, y + 88, colW, v.durability() / (float) Math.max(1, v.durabilityMax()), 0xE8B04A, v.durability() + " / " + v.durabilityMax());
        g.drawString(font, "Authority" + (v.authLocked() ? " (locked)" : ""), rx, y + 16, 0xFFFFF4C2, false);          // 6.25.0: her own resource
        bar(g, rx, y + 28, colW, v.authority() / (float) AuthorityRules.MAX, 0xFFF4C2, v.authority() + " / " + AuthorityRules.MAX);
        g.drawString(font, "Shinso System mastery", rx, y + 46, 0xFFB8F0D8, false);
        bar(g, rx, y + 58, colW, v.masteryPct() / 100f, 0x6EE7B7, v.masteryPct() + " %");
        int yy = y + 108;
        yy += wrap(g, v.releaseSecs() > 0 ? "Potential Release: active (" + v.releaseSecs() + " s)" : "Potential Release: ready when the System is mastered and the sword has the mana and durability.", x, yy, W - 24, v.releaseSecs() > 0 ? 0xFFFFE9A8 : 0xFF8FA5C4, 2) + 4;
        if (v.stage() >= SystemState.STAGE_LADY) yy += wrap(g, v.authoritySecs() > 0 ? "Authority: " + v.authoritySecs() + " s left" : "Authority Transfer: ready (once a day, 10,000 Authority)", x, yy, W - 24, 0xFFFFFFFF, 2) + 4;
        else yy += wrap(g, "She sleeps in the sword. Master the System (" + v.masteryPct() + "%), then use Potential Release.", x, yy, W - 24, 0xFF8FA5C4, 2) + 4;
        line(g, "Skills owned: " + Long.bitCount(v.owned()) + " / " + SystemRules.Node.values().length, x, Math.min(yy, y + 150), 0xFFB8D0F0);
    }

    private void skills(GuiGraphics g, int x, int y, int mx, int my, boolean buy, int lo, int hi) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        int col = 0, row = 0;
        int count = hi - lo;
        int maxRow = Math.max(0, (count + 1) / 2 - 5);
        scroll = Math.max(0, Math.min(maxRow, scroll));
        int skip = lo + scroll * 2;
        for (int i = skip; i < Math.min(hi, skip + 10); i++) {
            SystemRules.Node n = ns[i];
            boolean own = (v.owned() & n.bit()) != 0L;
            int bx = x + col * 160, by = y + row * 32;
            int cxl = -W / 2 + 10, cyl = -H / 2 + 46;
            boolean hot = mx >= bx && mx < bx + 152 && my >= by && my < by + 28;
            if (hot) hoverNode = i;
            int pp = hot && SystemLook.popOut() ? 2 : 0;                                      // the card under the mouse pops out
            g.fill(bx + 2 + pp, by + 3 + pp, bx + 154 + pp, by + 31 + pp, argb(0x000000, 0.4f));                 // each card has its own shadow
            g.fill(bx - pp, by - pp, bx + 152 + pp, by + 28 + pp, argb(own ? 0x1E4A5A : 0x14224A, hot ? 0.95f : 0.8f));
            g.renderOutline(bx - pp, by - pp, 152 + 2 * pp, 28 + 2 * pp, argb(own ? 0x5ACEEA : hot ? GOLD : 0x3A5A9A, 0.85f));
            g.drawString(font, font.plainSubstrByWidth(n.english, 98), bx + 4, by + 3, own ? 0xFF9FF0C8 : 0xFFFFFFFF, false);
            g.drawString(font, font.plainSubstrByWidth(n.japanese, 140), bx + 4, by + 15, 0xFF7F95B8, false);
            String tag = own ? "owned" : (buy ? n.cost + " pts" : "locked");
            g.drawString(font, tag, bx + 148 - font.width(tag), by + 3, own ? 0xFF9FF0C8 : 0xFFFFE0A0, false);
            if (++col == 2) { col = 0; row++; }
        }
        if (hoverNode >= 0) wrap(g, ns[hoverNode].blurb, x, y + 5 * 32 + 4, W - 24, 0xFFB8D0F0, 2);
        if (buy && hoverNode < 0) wrap(g, v.spFailed() ? "Complex Doppelganger SP: the first try failed, the retry will work." : "Click a skill to buy it with Evolution points.", x, y + 5 * 32 + 4, W - 24, 0xFF8FA5C4, 2);
    }

    /** The sword's own abilities (Telekinesis is always open): the unlock cards, bought with points (7.x). */
    private void sword(GuiGraphics g, int x, int y, int mx, int my) {
        line(g, "Shishou's abilities. Telekinesis is always open; buy the rest, then sneak + right click on the sword.", x, y - 2, 0xFFB8D0F0);
        skills(g, x, y + 12, mx, my, true, EVOLVERS, SystemRules.Node.values().length);
    }

    private void consolidation(GuiGraphics g, int x, int y, int mx, int my) {
        if (v.stage() < SystemState.STAGE_LADY) {
            wrap(g, "Locked. The System Lady's Consolidation scraps unused skills for Evolution points.", x, y, W - 24, 0xFF8FA5C4, 3);
            return;
        }
        line(g, "Click an owned skill to scrap it for half its points.", x, y, 0xFFB8D0F0);
        skills(g, x, y + 14, mx, my - 0, false, 0, EVOLVERS);
    }

    private void library(GuiGraphics g, int x, int y) {
        boolean has = (v.owned() & SystemRules.Node.HEAVENSIGHT.bit()) != 0L;
        int h = wrap(g, has ? "Library: Heavensight is open. Look at a creature with the sword in hand to read it." : "Library: closed. Buy Heavensight (6 points) to open it.", x, y, W - 24, has ? 0xFF9FF0C8 : 0xFF8FA5C4, 3);
        wrap(g, "She stands inside the Sanctuary and reads everything that is written about what you see.", x, y + h + 6, W - 24, 0xFF7F95B8, 3);
    }

    /** A scrolling list of lines (the log and the Stats page): the wheel moves it, a thin bar shows where. */
    private void lines(GuiGraphics g, int x, int y, List<String> l, String empty) {
        if (l.isEmpty()) { g.drawString(font, empty, x, y, 0xFF8FA5C4, false); return; }
        int max = Math.max(0, l.size() - ROWS);
        scroll = Math.max(0, Math.min(max, scroll));
        for (int i = 0; i < ROWS && scroll + i < l.size(); i++) g.drawString(font, font.plainSubstrByWidth(l.get(scroll + i), W - 40), x, y + i * 14, scroll + i == 0 ? 0xFFFFFFFF : 0xFFB8D4F0, false);
        if (max > 0) {
            int bx = x + W - 30, top = y, h = ROWS * 14 - 2, th = Math.max(8, h * ROWS / l.size());
            g.fill(bx, top, bx + 3, top + h, argb(0x000000, 0.5f));
            g.fill(bx, top + (h - th) * scroll / max, bx + 3, top + (h - th) * scroll / max + th, argb(CYAN, 0.85f));
        }
    }

    /** The boot-up: lines typed one by one over a loading bar (first open of a session; any click or key skips). */
    private void boot(GuiGraphics g, int x, int y, float tt) {
        int shown = Math.min(BOOT_LINES.length, (int) (tt / 8f));
        for (int i = 0; i < shown; i++) g.drawString(font, BOOT_LINES[i], x, y + i * 14, i == 0 ? 0xFF000000 | CYAN : 0xFFB8D4F0, false);
        float f = Math.min(1f, tt / BOOT_TICKS);
        bar(g, x, y + 112, 200, f, 0x5ACEEA, (int) (f * 100) + "%");
        if (tt >= BOOT_TICKS) { booting = false; bootShown = true; }
    }

    /** Her comment, picked by the server, typed out under the page. */
    private void comment(GuiGraphics g, int x, int y, float tt) {
        String c = v.comment();
        if (c == null || c.isEmpty()) return;
        g.fill(x, y, x + W - 124, y + 18, argb(0x000000, 0.45f));
        g.renderOutline(x, y, W - 124, 18, argb(GOLD, 0.45f));
        int n = Math.min(c.length(), (int) (Math.max(0f, tt - 8f) * 1.5f));
        g.drawString(font, font.plainSubstrByWidth(c.substring(0, n), W - 134), x + 5, y + 5, 0xFFFFF4C2, false);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (booting) return true;
        if (hoverTab >= 0 || (my - height / 2.0) < -H / 2.0 + 40) { int np = Math.floorMod(page + (sy > 0 ? -1 : 1), TABS.length); setPage(np); return true; }
        if (page == 1 || page == 2 || page == 3 || page == 7) { scroll -= (int) Math.signum(sy); return true; }
        if (page == 5 || page == 6) { scroll -= (int) Math.signum(sy) * 2; return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    protected void setPage(int i) { page = i; scroll = 0; PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_REFRESH, i)); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (booting && key != 256) { booting = false; bootShown = true; return true; }
        if ((page == 1 || page == 2 || page == 3 || page == 5 || page == 6 || page == 7) && (key == 264 || key == 265)) { scroll += key == 264 ? 1 : -1; return true; }       // down / up
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double mxD, double myD, int button) {
        int cx = width / 2, cy = height / 2;
        double lx = mxD - cx, ly = myD - cy;
        if (booting) { booting = false; bootShown = true; return true; }
        int x = -W / 2, y = -H / 2;
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 8 + i * TAB_STEP, ty = y + 24;
            if (lx >= tx && lx < tx + TAB_W && ly >= ty - 3 && ly < ty + 14) { setPage(i); return true; }
        }
        if (hoverNode >= 0 && (page == 2 || page == 3 || page == 7)) {
            PacketDistributor.sendToServer(new SystemNet.Req(page == 3 ? SystemNet.KIND_SCRAP : SystemNet.KIND_BUY, hoverNode));
            return true;
        }
        return super.mouseClicked(mxD, myD, button);
    }
}
