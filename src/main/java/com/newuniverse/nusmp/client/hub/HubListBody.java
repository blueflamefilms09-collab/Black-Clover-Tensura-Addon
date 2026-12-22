package com.newuniverse.nusmp.client.hub;

import com.newuniverse.nusmp.client.ui.kit.GrimoireSkin;
import com.newuniverse.nusmp.client.ui.kit.SealKit;
import com.newuniverse.nusmp.client.ui.theme.UiBar;
import com.newuniverse.nusmp.client.ui.theme.UiMath;
import com.newuniverse.nusmp.client.ui.theme.UiPanel;
import com.newuniverse.nusmp.client.ui.theme.UiTheme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the pages of the hub that are a list (Status, Quests, Multiverse, Settings, and the lock page) share one body: cards (a coloured title, fitted lines, an optional bar) followed by clickable rows (a label, a
 * short note, an optional on / off switch). It is cooked once when the page opens or its data changes ({@link Builder#build}): every text is fitted to the width with {@link HubText#fit} and the full text of a cut line is
 * kept for the tooltip. A frame only draws arrays: no string, list or record is built. Local coordinates: (0, 0) is the top-left of the scrolled content, the screen translates and clips. Everything is drawn only when it
 * is inside the visible window {@code [top, bottom]}, so a long page costs what is on screen.
 */
final class HubListBody {
    static final int PAD = 4, TITLE_H = 11, LINE_H = 10, BAR_H = 8, CARD_GAP = 4, ROW_H = 14, ROW_PITCH = 16, SECTION_GAP = 6, GUTTER = 10, ICON = 16;

    /** What a row's click needs from the screen. */
    interface Host {
        /** The hub itself (the parent of every screen a row opens). */
        net.minecraft.client.gui.screens.Screen screen();

        /** Opens a screen that returns to the hub through its own parent argument. */
        void open(net.minecraft.client.gui.screens.Screen child);

        /** Opens a screen that has no parent: the hub comes back when it closes to the game. */
        void openWatched(net.minecraft.client.gui.screens.Screen child);

        /** The page's data changed (a switch was flipped): cook it again. */
        void refresh();

        /** Hub v2: switch to the hub's own Codex page, on the page whose tab title is {@code startTitle} (null = the first). Default: nothing (a host without a Codex). */
        default void codex(String startTitle) { }
    }

    static final class Card {
        final int rgb;
        final HubText.Fit title;
        final HubText.Fit[] lines;
        final float bar;
        final String barText;
        final int h;
        final boolean right;
        final ResourceLocation icon;
        int x, y;

        Card(int rgb, HubText.Fit title, HubText.Fit[] lines, float bar, String barText, boolean right, ResourceLocation icon) {
            this.right = right;
            this.icon = icon;
            this.rgb = rgb;
            this.title = title;
            this.lines = lines;
            this.bar = bar;
            this.barText = barText;
            this.h = PAD + TITLE_H + lines.length * LINE_H + (bar >= 0f ? BAR_H : 0) + PAD - 1;
        }
    }

    static final class Row {
        final HubText.Fit label;
        final String note;
        final int noteW, rgb;
        final boolean enabled, toggle, on;
        final Runnable action;

        Row(HubText.Fit label, String note, int noteW, int rgb, boolean enabled, boolean toggle, boolean on, Runnable action) {
            this.label = label;
            this.note = note;
            this.noteW = noteW;
            this.rgb = rgb;
            this.enabled = enabled;
            this.toggle = toggle;
            this.on = on;
            this.action = action;
        }
    }

    private final Card[] cards;
    private final Row[] rows;
    private final List<FormattedCharSequence> lockLines;
    private final int w, height;
    /** The grimoire skin: two parchment pages, the rows on the right one. */
    private final boolean grim;
    private final int colW, rowX, rowsTop;

    private HubListBody(int w, Card[] cards, Row[] rows, List<FormattedCharSequence> lockLines, boolean grim) {
        this.w = w;
        this.cards = cards;
        this.rows = rows;
        this.lockLines = lockLines;
        this.grim = grim;
        this.colW = grim ? (w - GUTTER) / 2 : w;
        this.rowX = grim ? colW + GUTTER : 0;
        int left = 0, right = 0;
        for (Card c : cards) {
            c.x = grim && c.right ? rowX : 0;
            c.y = grim && c.right ? right : left;
            if (grim && c.right) right += c.h + CARD_GAP;
            else left += c.h + CARD_GAP;
        }
        int top = grim ? right : left;
        if (top > 0 && rows.length > 0) top += SECTION_GAP - CARD_GAP;
        this.rowsTop = top;
        int bottom = top + rows.length * ROW_PITCH;
        this.height = lockLines != null ? 96 + lockLines.size() * (9 + 1) : Math.max(left, bottom) + 2;
    }

    int height() { return height; }

    boolean isLock() { return lockLines != null; }

    // ---------------------------------------------------------------- drawing
    void draw(GuiGraphics g, Font font, int top, int bottom, int mx, int my, float now) {
        if (lockLines != null) {
            drawLock(g, font, now);
            return;
        }
        for (Card c : cards)
            if (c.y + c.h >= top && c.y <= bottom) {
                if (grim) drawPageCard(g, font, c);
                else drawCard(g, font, c, c.y, now);
            }
        for (int i = 0; i < rows.length; i++) {
            int ry = rowsTop + i * ROW_PITCH;
            if (ry + ROW_H >= top && ry <= bottom) {
                boolean over = mx >= rowX && mx < rowX + colW && my >= ry && my < ry + ROW_H;
                if (grim) drawPageRow(g, font, rows[i], ry, over && rows[i].enabled);
                else drawRow(g, font, rows[i], ry, over, now);
            }
        }
    }

    private void drawCard(GuiGraphics g, Font font, Card c, int y, float now) {
        boolean seal = SealKit.on();
        if (seal) {
            SealKit.plate(g, 0, y, w, c.h, 8, SealKit.PLATE2, SealKit.LINE, 1f);
        } else {
            UiPanel.well(g, 0, y, w, c.h, 0xFF000000 | c.rgb, 1f);
            g.fill(0, y, 2, y + c.h, UiMath.withAlpha(c.rgb, 0.9f));
        }
        g.drawString(font, c.title.shown(), 6, y + PAD, 0xFF000000 | c.rgb, false);
        if (c.barText != null) g.drawString(font, c.barText, w - 4 - font.width(c.barText), y + PAD, UiTheme.TEXT_DIM, false);
        int ly = y + PAD + TITLE_H;
        for (HubText.Fit l : c.lines) {
            g.drawString(font, l.shown(), 6, ly, UiTheme.TEXT, false);
            ly += LINE_H;
        }
        if (c.bar >= 0f) {
            if (seal) SealKit.track(g, 6, ly + 1, w - 12, c.bar, c.rgb, 1f);
            else UiBar.draw(g, 6, ly + 1, w - 12, 4, c.bar, 0xFF000000 | c.rgb, now, 1f);
        }
    }

    private void drawPageCard(GuiGraphics g, Font font, Card c) {
        SealKit.plate(g, c.x, c.y, colW, c.h, 8, GrimoireSkin.CARD, GrimoireSkin.BRASS, 1f);
        int ink = UiMath.mix(0xFF000000 | c.rgb, 0xFF000000, 0.55f);                           // the series colour, dark enough to read on parchment
        SealKit.jewel(g, c.x + 7, c.y + PAD + 4, 3, c.rgb & 0xFFFFFF, 1f);
        g.drawString(font, c.title.shown(), c.x + 13, c.y + PAD, ink, false);
        if (c.barText != null && !"1".equals(c.barText)) g.drawString(font, c.barText, c.x + colW - 5 - font.width(c.barText), c.y + PAD, 0xFF000000 | GrimoireSkin.DIM, false);
        int ly = c.y + PAD + TITLE_H;
        for (HubText.Fit l : c.lines) {
            g.drawString(font, l.shown(), c.x + 6, ly, 0xFF000000 | GrimoireSkin.INK, false);
            ly += LINE_H;
        }
        if (c.icon != null) g.blit(c.icon, c.x + colW - ICON - 5, c.y + c.h - ICON - 3, ICON, ICON, 0f, 0f, ICON, ICON, ICON, ICON);
    }

    private void drawPageRow(GuiGraphics g, Font font, Row r, int y, boolean hot) {
        SealKit.plate(g, rowX, y, colW, ROW_H, 5, hot ? GrimoireSkin.RIBBON_HOT : GrimoireSkin.RIBBON, hot ? GrimoireSkin.HI : GrimoireSkin.BRASS, 1f);
        g.drawString(font, r.label.shown(), rowX + (colW - font.width(r.label.shown())) / 2, y + (ROW_H - 8) / 2, 0xFF000000 | GrimoireSkin.CREAM, false);
    }

    private void drawRow(GuiGraphics g, Font font, Row r, int y, boolean hover, float now) {
        boolean hot = hover && r.enabled;
        if (SealKit.on()) SealKit.plate(g, 0, y, w, ROW_H, 5, hot ? SealKit.RIBBON : SealKit.PLATE2, hot ? SealKit.HI : SealKit.LINE, 1f);
        else UiPanel.chip(g, 0, y, w, ROW_H, r.toggle && r.on, hot, 0xFF000000 | r.rgb);
        if (hot) UiPanel.hover(g, 1, y + 1, w - 2, ROW_H - 2, 1f, 0xFF000000 | r.rgb);
        int color = r.enabled ? UiTheme.TEXT : UiTheme.TEXT_FAINT;
        g.drawString(font, r.label.shown(), 5, y + (ROW_H - 8) / 2, color, false);
        if (!r.note.isEmpty()) g.drawString(font, r.note, w - 5 - r.noteW, y + (ROW_H - 8) / 2, r.toggle ? (r.on ? UiTheme.GREEN : UiTheme.TEXT_DIM) : UiTheme.TEXT_DIM, false);
    }

    private void drawLock(GuiGraphics g, Font font, float now) {
        float pulse = UiMath.pulse(now, 80f, 0f);
        g.pose().pushPose();
        g.pose().translate(w / 2f, 34f, 0f);
        g.pose().scale(3f, 3f, 1f);
        HubFx.lock(g, 0, 0, UiMath.withAlpha(UiTheme.GOLD, 0.6f + 0.3f * pulse));
        g.pose().popPose();
        int y = 70;
        for (FormattedCharSequence l : lockLines) {
            g.drawString(font, l, (w - font.width(l)) / 2, y, UiTheme.TEXT_DIM, false);
            y += 10;
        }
    }

    // ---------------------------------------------------------------- input and tooltips
    /** The row under the local point, or null. */
    Row rowAt(double lx, double ly) {
        if (lockLines != null || lx < rowX || lx >= rowX + colW) return null;
        for (int i = 0; i < rows.length; i++) {
            int ry = rowsTop + i * ROW_PITCH;
            if (ly >= ry && ly < ry + ROW_H) return rows[i];
        }
        return null;
    }

    /** Runs the row's action when it is enabled; returns true when the click was on a row. */
    boolean click(double lx, double ly) {
        Row r = rowAt(lx, ly);
        if (r == null) return false;
        if (r.enabled && r.action != null) r.action.run();
        return true;
    }

    /** The full text of a cut line (or row label) under the local point, or null. */
    String tipAt(double lx, double ly) {
        if (lockLines != null || lx < 0 || lx >= w) return null;
        for (Card c : cards) {
            if (lx >= c.x && lx < c.x + colW && ly >= c.y && ly < c.y + c.h) {
                if (ly < c.y + PAD + TITLE_H) return c.title.cut() ? c.title.full() : null;
                int i = (int) ((ly - c.y - PAD - TITLE_H) / LINE_H);
                return i >= 0 && i < c.lines.length && c.lines[i].cut() ? c.lines[i].full() : null;
            }
        }
        Row r = rowAt(lx, ly);
        return r != null && r.label.cut() ? r.label.full() : null;
    }

    // ---------------------------------------------------------------- building (once per open or data change)
    static final class Builder {
        private final Font font;
        private final int w;
        private final List<Card> cards = new ArrayList<>();
        private final List<Row> rows = new ArrayList<>();
        private boolean grim, right;
        private ResourceLocation icon;

        Builder(Font font, int w) {
            this.font = font;
            this.w = w;
        }

        /** The grimoire skin's two pages; call before the first card. */
        Builder grimoire() {
            grim = true;
            return this;
        }

        /** The page (left or right) and the icon (may be null) of the next card. Only the grimoire skin uses them. */
        Builder next(boolean onRight, ResourceLocation nextIcon) {
            right = onRight;
            icon = nextIcon;
            return this;
        }

        HubText.Fit fit(String s, int max) { return HubText.fit(s, max, font::width); }

        /** A card: {@code lines} are fitted to the card's inner width; {@code bar} below 0 draws no bar, {@code barText} (may be null) sits at the right of the title line. */
        Builder card(int rgb, String title, List<String> lines, float bar, String barText) {
            int inner = (grim ? (w - GUTTER) / 2 : w) - 12 - (grim && icon != null ? ICON + 2 : 0);
            int titleMax = barText == null ? inner : inner - font.width(barText) - 6;
            HubText.Fit[] fits = new HubText.Fit[lines.size()];
            for (int i = 0; i < fits.length; i++) fits[i] = fit(lines.get(i), inner);
            cards.add(new Card(rgb, fit(title, titleMax), fits, bar, barText, right, grim ? icon : null));
            return this;
        }

        Builder row(int rgb, String label, String note, boolean enabled, Runnable action) { return row(rgb, label, note, enabled, false, false, action); }

        /** A row with an on / off switch: the note shows the state. */
        Builder toggle(int rgb, String label, String stateText, boolean on, Runnable action) { return row(rgb, label, stateText, true, true, on, action); }

        private Builder row(int rgb, String label, String note, boolean enabled, boolean toggle, boolean on, Runnable action) {
            String n = note == null ? "" : note;
            int noteW = n.isEmpty() ? 0 : font.width(n);
            rows.add(new Row(fit(label, (grim ? (w - GUTTER) / 2 : w) - 10 - (noteW == 0 ? 0 : noteW + 8)), n, noteW, rgb, enabled, toggle, on, action));
            return this;
        }

        HubListBody build() { return new HubListBody(w, cards.toArray(new Card[0]), rows.toArray(new Row[0]), null, grim); }

        /** The lock page: a padlock and the hint, wrapped to the width. */
        HubListBody lock(String hint) {
            return new HubListBody(w, new Card[0], new Row[0], font.split(Component.literal(hint), w - 16), false);
        }
    }
}
