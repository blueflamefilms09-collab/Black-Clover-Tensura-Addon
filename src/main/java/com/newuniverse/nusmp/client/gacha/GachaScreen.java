package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.gacha.GachaCardInfo;
import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaNet;
import com.newuniverse.nusmp.gacha.GachaRules;
import com.newuniverse.nusmp.client.ui.UiScroll;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Why (6.11.0): the Gift's screen. Top: the reveal of the last roll (cards flip in one by one, glowing in their rarity colour); middle: the collection (click a card to pick it, grey = not won, dark = recovering); bottom:
 * Roll, Roll x10, Summon or Recall, and the order. It only asks; the server decides and sends the card back. Not seen in a running game by its author.
 */
public class GachaScreen extends Screen {
    private static final int[] COL = {0x707070, 0xB0B0B0, 0x6EC86E, 0x4A9BFF, 0xB070FF, 0xFFB030, 0xFF6A3C, 0xFF3C78, 0xFFFFFF};
    private static final String[] NAME = {"E", "N", "R", "SR", "SSR", "SSSR", "UR", "SUR", "EX"};
    private static final String[] ORDERS = {"Follow", "Guard", "Assist", "Stay"};

    private final UiScroll scroll = new UiScroll();

    /** 6.59.0 (owner): the grid shows the cards grouped by rarity (SR blue, SSR purple, SSSR gold, UR orange, SUR pink), each group in its old order. Display position -> card index; the card indices themselves never change. */
    private static final int[] SHOWN = shownOrder();
    private static int[] shownOrder() {
        Integer[] o = new Integer[GachaCards.ALL.size()];
        for (int i = 0; i < o.length; i++) o[i] = i;
        java.util.Arrays.sort(o, java.util.Comparator.comparingInt((Integer i) -> GachaCards.ALL.get(i).rarity().ordinal()));   // stable: ties keep their order
        int[] r = new int[o.length];
        for (int i = 0; i < r.length; i++) r[i] = o[i];
        return r;
    }

    public GachaScreen() { super(Component.literal("Unlimited Gacha")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    protected void init() {
        int cx = width / 2, y = height - 28;
        addRenderableWidget(Button.builder(Component.literal("Roll x1"), b -> ask(GachaNet.ROLL, 0)).bounds(cx - 160, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Roll x10"), b -> ask(GachaNet.ROLL10, 0)).bounds(cx - 85, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Summon"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.SUMMON, v.selected()); }).bounds(cx - 10, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Recall"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.RECALL, v.selected()); }).bounds(cx + 65, y, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Order"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.ORDER, (v.order() + 1) % 4); }).bounds(cx + 120, y, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Density"), b -> ask(GachaNet.WIDE, 0)).bounds(cx + 175, y, 60, 20).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Open Density: draw as if at the richest place (best rarity), for three times the magicule. Click again to turn it off."))).build());
        addRenderableWidget(Button.builder(Component.literal("Pool"), b -> net.minecraft.client.Minecraft.getInstance().setScreen(new GachaPoolScreen(this))).bounds(width - 66, 6, 56, 20)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Look through every item the Gacha can spin."))).build());
        ask(GachaNet.OPEN, 0);
    }

    private static void ask(int kind, int arg) { PacketDistributor.sendToServer(new GachaNet.Req(kind, arg)); }

    /** 6.40.0: the detail card lives in its own column on the left; the grid gets the space that is left, and scrolls. */
    private int detailH() { return Math.min(200, height - 100); }       // 6.59.0: leaves room for the name line and the buttons underneath
    private boolean hasDetail() { return width >= 560; }
    private int areaX() { return hasDetail() ? 10 + GachaArt.width(detailH()) + 14 : 0; }
    private int viewTop() { return 130; }
    private int viewH() { return Math.max(40, height - 34 - viewTop()); }
    private int rowH() { return cardH() + 28; }
    private int perRow() { int w = GachaArt.width(cardH()), step = w + 6; return Math.max(2, Math.min(8, (width - areaX() - 16) / step)); }
    private int contentH() { int rows = (GachaCards.ALL.size() + perRow() - 1) / perRow(); return rows * rowH(); }
    private int gridX0() { int step = GachaArt.width(cardH()) + 6, pr = perRow(); return areaX() + (width - areaX()) / 2 - pr * step / 2 + 3; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        background(g);
        GachaNet.View v = GachaClient.view();
        int cx = width / 2;
        g.drawCenteredString(font, "Unlimited Gacha", cx, 8, 0xFFE9B0);
        if (v != null) {
            // 6.77.1 (owner: the header text clipped): three short lines instead of one long one, and the results row sits below them
            g.drawCenteredString(font, "Mana density " + v.density() + "/6 (top rarity " + NAME[GachaRules.cap(v.density())] + ")" + (v.wide() ? "   OPEN DENSITY" : "") + "   Rolls left " + v.rollsLeft() + "   Fate Shards " + v.shards(), cx, 20, 0xB8C4FF);
            g.drawCenteredString(font, "MP " + v.mana() + "/" + v.maxMana() + "   Order: " + ORDERS[v.order() % 4] + (v.cooldownSecs() > 0 ? "   Ready in " + v.cooldownSecs() + " s" : ""), cx, 31, 0xB8C4FF);
            g.drawCenteredString(font, "UR pity " + v.pityUr() + "/" + GachaRules.UR_HARD_PITY + "   SUR pity " + v.pitySur() + "/" + GachaRules.SUR_HARD_PITY, cx, 42, 0x8890B8);
        }
        reveal(g, areaX() + (width - areaX()) / 2);
        collection(g, v, mx, my);
        if (info >= 0) drawInfo(g, v, mx, my);
        super.render(g, mx, my, partial);
    }

    /** 6.77.1 (owner: custom backgrounds): a deep blue-violet gradient, a slow drifting star field (40 dots, no allocation) and a gold double frame; the same look for both stages. */
    private void background(GuiGraphics g) {
        g.fillGradient(0, 0, width, height, 0xF0120A2A, 0xF0050310);
        float t = (System.currentTimeMillis() % 600000L) / 1000f;
        for (int i = 0; i < 40; i++) {
            int sx = (int) ((i * 97L + 31) % Math.max(1, width)), sy = (int) (((i * 57L + 13) % Math.max(1, height) + t * (2 + i % 5)) % Math.max(1, height));
            int a = 0x30 + (int) (0x40 * (0.5 + 0.5 * Math.sin(t * 1.5 + i)));
            g.fill(sx, sy, sx + 1 + (i % 3 == 0 ? 1 : 0), sy + 1 + (i % 3 == 0 ? 1 : 0), (a << 24) | 0xE9C8FF);
        }
        g.renderOutline(3, 3, width - 6, height - 6, 0xAAB8893A);
        g.renderOutline(6, 6, width - 12, height - 12, 0x55E9B0FF);
    }

    private int cardH() { return Math.max(40, Math.min(84, (height - 28 - 130 - 8 - 2 * 26) / 2)); }

    private void reveal(GuiGraphics g, int cx) {
        GachaNet.Reveal r = GachaClient.reveal();
        if (r == null) return;
        float t = GachaClient.revealSeconds();
        List<GachaNet.Result> l = r.results();
        int n = l.size(), h = 50, w = GachaArt.width(h), x0 = cx - n * (w + 4) / 2;
        for (int i = 0; i < n; i++) {
            float k = Math.max(0f, Math.min(1f, (t - i * 0.25f) / 0.6f));
            if (k <= 0f) continue;
            GachaNet.Result res = l.get(i);
            int col = COL[Math.min(8, res.rarity())];
            int x = x0 + i * (w + 4), y = 56;
            int glow = (int) (70 * (1f - k) + 40) << 24;
            g.fill(x - 3, y - 3, x + w + 3, y + h + 3, glow | (col & 0xFFFFFF));
            int idx = res.card();
            boolean face = k >= 0.5f && idx >= 0 && idx < GachaCards.ALL.size();                     // the back turns to the face halfway (a flip that squeezes the width)
            int cw = Math.max(2, (int) (w * Math.abs(2f * k - 1f)));
            net.minecraft.resources.ResourceLocation tex = face ? GachaArt.face(GachaCards.ALL.get(idx).id()) : GachaArt.back(res.rarity());
            g.blit(tex, x + (w - cw) / 2, y, cw, h, 0f, 0f, 640, 896, 1024, 1024);
            if (face && cw == w && GachaCards.isWip(idx)) GachaArt.drawWip(g, x, y, h);
            if (k >= 1f) g.drawCenteredString(font, res.got() == 0 ? "NEW" : res.got() == 1 ? "+STAR" : res.got() == 2 ? "+SHARDS" : "", x + w / 2, y + h + 2, 0xFFFFE070);
        }
    }

    private void collection(GuiGraphics g, GachaNet.View v, int mx, int my) {
        int h = cardH(), w = GachaArt.width(h), step = w + 6, perRow = perRow(), x0 = gridX0(), y0 = viewTop() - scroll.offset();
        scroll.limit(contentH(), viewH());
        g.enableScissor(areaX(), viewTop() - 2, width, viewTop() + viewH());
        for (int pos = 0; pos < SHOWN.length; pos++) {
            int i = SHOWN[pos];
            GachaCards.Card c = GachaCards.ALL.get(i);
            int x = x0 + (pos % perRow) * step, y = y0 + (pos / perRow) * (h + 28);
            GachaNet.Slot s = v != null && i < v.slots().size() ? v.slots().get(i) : null;
            boolean own = s != null && s.stars() >= 0;
            int col = COL[c.rarity().ordinal()];
            GachaArt.draw(g, own ? GachaArt.face(c.id()) : GachaArt.back(c.rarity().ordinal()), x, y, h);
            if (own && GachaCards.isWip(GachaCards.index(c.id()))) GachaArt.drawWip(g, x, y, h);
            boolean sel = v != null && v.selected() == i;
            g.renderOutline(x - 1, y - 1, w + 2, h + 2, sel ? 0xFFFFFFFF : 0xFF000000 | (own ? col : 0x404040));
            // 6.23.0: the name is drawn by the game under the card (the name baked into the art is too small at grid size), wrapped to two lines, then the stars
            if (own) {
                var lines = font.split(Component.literal(c.name()), (int) ((w + 4) / 0.8f));
                for (int k = 0; k < Math.min(2, lines.size()); k++) {
                    g.pose().pushPose(); g.pose().translate(x + w / 2f, y + h + 2 + k * 8, 0); g.pose().scale(0.8f, 0.8f, 1f);
                    g.drawString(font, lines.get(k), -font.width(lines.get(k)) / 2, 0, 0xFF000000 | col, false);
                    g.pose().popPose();
                }
            }
            if (own) {
                stars(g, x + w / 2, y + h + 18, Math.max(0, s.stars()), 0.75f);                                    // 6.51.0: animated stars (the baked ones are gone from the new cards)
                String st = s.active() ? "OUT" : s.recoverSecs() > 0 ? s.recoverSecs() + "s" : "";
                if (!st.isEmpty()) g.drawString(font, st, x + w - font.width(st), y + h + 18, 0xFF7CFF9C, false);
            } else g.drawCenteredString(font, "???", x + w / 2, y + h + 18, 0xFF606060);
        }
        g.disableScissor();
        scroll.bar(g, width - 6, viewTop(), viewH(), contentH());
        int hov = cardAt(mx, my);
        if (hov >= 0) {                                                                                  // a large preview and the facts of the card under the mouse (or the selected one)
            drawDetail(g, v, hov);
        } else if (v != null && v.selected() >= 0) drawDetail(g, v, v.selected());
    }

    private void drawDetail(GuiGraphics g, GachaNet.View v, int i) {
        if (width < 560 || i < 0 || i >= GachaCards.ALL.size()) return;
        GachaCards.Card c = GachaCards.ALL.get(i);
        GachaNet.Slot s = v != null && i < v.slots().size() ? v.slots().get(i) : null;
        boolean own = s != null && s.stars() >= 0;
        int h = detailH(), x = 10, y = 40;
        int col = COL[c.rarity().ordinal()];
        GachaArt.draw(g, own ? GachaArt.face(c.id()) : GachaArt.back(c.rarity().ordinal()), x, y, h);
        if (own && GachaCards.isWip(GachaCards.index(c.id()))) GachaArt.drawWip(g, x, y, h);
        int pw = GachaArt.width(h);
        if (own) {                                                // 6.23.0: a readable name plate and badges drawn over the FRAME strips only (the baked ones are tiny); the character is untouched
            int ny = y + (int) (h * 0.86f), nh = (int) (h * 0.095f);
            g.fill(x + 4, ny, x + pw - 4, ny + nh, 0xE6100C18); g.renderOutline(x + 4, ny, pw - 8, nh, 0xFF000000 | col);
            float sc = Math.min(1.4f, (pw - 14f) / Math.max(1, font.width(c.name())));
            g.pose().pushPose(); g.pose().translate(x + pw / 2f, ny + nh / 2f - 4 * sc, 0); g.pose().scale(sc, sc, 1f);
            g.drawString(font, c.name(), -font.width(c.name()) / 2, 0, 0xFFFFFFFF, true); g.pose().popPose();
            int ty0 = y + 2, th = (int) (h * 0.065f);
            g.fill(x + 4, ty0, x + pw - 4, ty0 + th, 0xCC100C18);
            g.drawString(font, NAME[c.rarity().ordinal()], x + 7, ty0 + (th - 8) / 2, 0xFF000000 | col, true);
            stars(g, x + pw / 2 + 8, ty0 + (th - 8) / 2, Math.max(0, s != null ? s.stars() : 0), 1.0f);
        }
        int ty = y + h + 4;
        if (own) {
            g.drawString(font, c.name(), x, ty, 0xFF000000 | col, false);
            g.drawString(font, NAME[c.rarity().ordinal()] + "  " + ROLE[Math.max(0, Math.min(4, c.role()))] + "  (double-click for abilities)", x, ty + 10, 0xFFC8C8E0, false);
        } else g.drawString(font, "Not won yet", x, ty, 0xFF808080, false);
    }

    private static final String[] ROLE = {"Warrior", "Mage", "Archer", "Tank", "Healer"};

    // ---------------------------------------------------------------- 6.51.0: animated stars, the ability sheet
    private int info = -1;
    private final UiScroll infoScroll = new UiScroll();
    private int infoContent, infoView, infoBarX, infoTop;
    private int lastCard = -1;
    private long lastClickMs, infoOpenMs;

    /** A row of MAX_STARS stars centred at cx: the won ones glow gold and shimmer (a small sine wave along the row), the rest are dim. Draw cost: five glyphs. */
    private void stars(GuiGraphics g, int cx, int y, int won, float scale) {
        int max = GachaRules.MAX_STARS, sw = 9;
        float t = (System.currentTimeMillis() % 100000L) / 1000f;
        g.pose().pushPose(); g.pose().translate(cx, y, 0); g.pose().scale(scale, scale, 1f);
        g.fill(-max * sw / 2 - 2, -1, max * sw / 2 + 1, 9, 0xAA000000);                                  // 6.59.0: a dark plate behind the row, so the stars show on every card art
        for (int i = 0; i < max; i++) {
            boolean on = i < won;      // 6.77.1 (owner: grey stars on the super rare cards): won stars are always bright gold, the others a thin dark outline star
            float k = on ? 0.72f + 0.28f * (float) Math.sin(t * 4f - i * 0.9f) : 0f;
            int a = (int) (255 * (on ? 0.8f + 0.2f * k : 0.85f)), r = on ? 255 : 130, gg = on ? (int) (190 + 60 * k) : 130, b = on ? (int) (60 + 90 * k) : 150;
            g.drawString(font, on ? "\u2605" : "\u2606", -max * sw / 2 + i * sw, 0, on ? ((a << 24) | (r << 16) | (gg << 8) | b) : 0xAA6A6A86, on);
        }
        g.pose().popPose();
    }

    private int infoW() { return Math.min(380, width - 30); }
    private int infoH() { return Math.min(300, height - 50); }

    /** The ability sheet's own background: a vertical gradient in the card's rarity colour, a fine scan-line grid, a double frame with corner studs and a slow light sweep. Fills only; a few dozen per frame. */
    private void sheetBackground(GuiGraphics g, int x, int y, int w, int h, int col) {
        int rgb = col & 0xFFFFFF;
        g.fillGradient(x, y, x + w, y + h, 0xF4100C20, 0xF4050310);
        g.fillGradient(x, y, x + w, y + Math.min(h, 40), 0x55000000 | rgb, 0x00000000 | rgb);
        for (int ly = y + 2; ly < y + h - 1; ly += 4) g.fill(x + 1, ly, x + w - 1, ly + 1, 0x10FFFFFF);        // scan lines
        float t = (System.currentTimeMillis() % 4000L) / 4000f;
        int sx = x + (int) ((w + 40) * t) - 40;
        g.fill(Math.max(x + 1, sx), y + 1, Math.min(x + w - 1, sx + 14), y + h - 1, 0x12FFFFFF);               // the light sweep
        g.renderOutline(x, y, w, h, 0xFF000000 | rgb); g.renderOutline(x + 3, y + 3, w - 6, h - 6, 0x66000000 | rgb);
        for (int[] d : new int[][]{{x, y}, {x + w, y}, {x, y + h}, {x + w, y + h}}) g.fill(d[0] - 3, d[1] - 3, d[0] + 3, d[1] + 3, 0xFF000000 | rgb);
    }

    private void drawInfo(GuiGraphics g, GachaNet.View v, int mx, int my) {
        if (info >= GachaCards.ALL.size()) { info = -1; return; }
        GachaCards.Card c = GachaCards.ALL.get(info);
        GachaNet.Slot s = v != null && info < v.slots().size() ? v.slots().get(info) : null;
        int stars = s != null ? Math.max(0, s.stars()) : 0, col = COL[c.rarity().ordinal()];
        int pw = infoW(), ph = infoH(), px = (width - pw) / 2, py = (height - ph) / 2;
        long open = System.currentTimeMillis() - infoOpenMs;
        float boot = Math.min(1f, open / 420f);                                                              // 6.59.0: boot-up, the sheet unrolls from a scan line, then its lines type in
        g.fill(0, 0, width, height, 0x90000000);
        int bh = Math.max(4, (int) (ph * (boot < 0.35f ? 0.04f + boot * 0.4f : 0.18f + (boot - 0.35f) / 0.65f * 0.82f))), by = py + (ph - bh) / 2;
        sheetBackground(g, px, by, pw, bh, col);
        if (boot < 1f) { g.drawCenteredString(font, "LINKING...", width / 2, by + bh / 2 - 4, 0xFF000000 | col); return; }
        for (int[] d : new int[][]{{px, py}, {px + pw, py}, {px, py + ph}, {px + pw, py + ph}}) g.fill(d[0] - 3, d[1] - 3, d[0] + 3, d[1] + 3, 0xFF000000 | col);   // corner studs
        g.fill(px + 6, py + 6, px + pw - 6, py + 8, 0x55000000 | col);                                    // title rule
        int cardH = Math.min(150, ph - 60), cw = GachaArt.width(cardH);
        boolean own = s != null && s.stars() >= 0;
        GachaArt.draw(g, own ? GachaArt.face(c.id()) : GachaArt.back(c.rarity().ordinal()), px + 10, py + 10, cardH);
        if (own && GachaCards.isWip(GachaCards.index(c.id()))) GachaArt.drawWip(g, px + 10, py + 10, cardH);
        stars(g, px + 10 + cw / 2, py + 14 + cardH, stars, 1.0f);
        g.drawString(font, own ? "Owned" : "Not won yet", px + 10, py + 26 + cardH, own ? 0xFF7CFF9C : 0xFF909090, false);
        int tx = px + 10 + cw + 12, tw = pw - cw - 34, ty = py + 10, bottom = py + ph - 12;
        var lines = GachaCardInfoView.wrap(font, GachaCardInfo.lines(c, stars), tw);
        infoContent = lines.size() * 10; infoView = bottom - ty;
        infoScroll.limit(infoContent, infoView);
        g.enableScissor(tx, ty, tx + tw + 8, bottom);
        int y = ty - infoScroll.offset(), shown = (int) Math.min(lines.size(), (open - 420) / 28 + 1);   // lines type in, one every 28 ms
        int lineNo = 0;
        for (var l : lines) {
            if (lineNo++ >= shown) break;
            int color = l.kind() == 0 ? 0xFF000000 | col : l.kind() == 2 ? 0xFFFFE9A0 : l.kind() == 3 ? 0xFFA8A8C0 : 0xFFE6E6F2;
            if (y > ty - 10 && y < bottom) g.drawString(font, l.text(), tx, y, color, l.kind() == 0);
            y += 10;
        }
        g.disableScissor();
        infoBarX = tx + tw + 4; infoTop = ty;
        infoScroll.bar(g, infoBarX, ty, bottom - ty, lines.size() * 10);
        g.drawString(font, "Click outside or press Esc to close", px + pw - 8 - font.width("Click outside or press Esc to close"), py + ph - 10, 0xFF707090, false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 && info >= 0) { info = -1; return true; }
        return super.keyPressed(key, scan, mods);
    }

    private int cardAt(double mx, double my) {
        int h = cardH(), w = GachaArt.width(h), step = w + 6, perRow = perRow(), x0 = gridX0(), y0 = viewTop() - scroll.offset();
        if (my < viewTop() - 2 || my > viewTop() + viewH() || mx < areaX()) return -1;
        for (int pos = 0; pos < SHOWN.length; pos++) {
            int x = x0 + (pos % perRow) * step, y = y0 + (pos / perRow) * (h + 28);
            if (mx >= x && mx < x + w && my >= y && my < y + h) return SHOWN[pos];
        }
        return -1;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (info >= 0) { infoScroll.wheel(sy, infoContent, infoView); return true; }
        if (scroll.wheel(sy, contentH(), viewH())) return true;
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (info >= 0) {                                                                                     // the ability sheet is modal: a click outside it closes it
            if (button == 0 && infoScroll.press(mx, my, infoBarX, infoTop, infoView, infoContent)) return true;
            int pw = infoW(), ph = infoH(), px = (width - pw) / 2, py = (height - ph) / 2;
            if (mx < px || mx > px + pw || my < py || my > py + ph) info = -1;
            return true;
        }
        if (button == 0 && scroll.press(mx, my, width - 6, viewTop(), viewH(), contentH())) return true;     // 6.59.0: the grid's scrollbar can be dragged
        int i = cardAt(mx, my);
        if (i >= 0) {
            ask(GachaNet.SELECT, i);                                                                          // one click only picks the card: it never spends or summons anything
            long now = System.currentTimeMillis();
            if (i == lastCard && now - lastClickMs < 450) { ask(GachaNet.OPEN, 0); info = i; infoScroll.reset(); infoOpenMs = System.currentTimeMillis(); lastCard = -1; }   // 6.59.0: a double click opens the ability sheet
            else { lastCard = i; lastClickMs = now; }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (info >= 0) { if (infoScroll.drag(my, infoTop, infoView, infoContent)) return true; }
        else if (scroll.drag(my, viewTop(), viewH(), contentH())) return true;
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean a = infoScroll.release(), b = scroll.release();
        if (a || b) return true;
        return super.mouseReleased(mx, my, button);
    }
}
