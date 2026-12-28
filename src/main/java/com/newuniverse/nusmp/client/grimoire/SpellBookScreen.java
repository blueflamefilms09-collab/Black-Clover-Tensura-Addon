package com.newuniverse.nusmp.client.grimoire;

import com.newuniverse.nusmp.grimoireone.OneGrimoire;
import com.newuniverse.nusmp.grimoireone.SpellPickRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;

import java.util.List;

/** The open grimoire: two parchment pages of spells. Click picks, right-click stars for the wheel, scroll or the corners turn the page. Cost: a few dozen quads, only while open. */
public class SpellBookScreen extends Screen {
    private static final ResourceLocation PAGE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/grimoire_page.png");
    private static final int W = 340, H = 206, PW = 156, PH = 184, ROW = 18, INK = 0xFF3A2414, FADED = 0xFF9C8A6C, GOLD = 0xFFE0B454, LEATHER = 0xFF4A1A14, LEATHER_HI = 0xFF6E2A1C;
    private static final float TURN = 6f;

    private final SpellPickerClient.Book book;
    private int spread, way, age, turnedAt = -100;

    SpellBookScreen(SpellPickerClient.Book book) {
        super(Component.literal(book.title()));
        this.book = book;
        for (int i = 0; i < book.spells().size(); i++) if (book.spells().get(i).mode() == book.current()) spread = i / SpellPickRules.PER_SPREAD;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { age++; }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int x = left(), y = top();
        // the leather cover, its gold lines and corners, the spine and a ribbon
        g.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFF1C0A08);
        g.fill(x, y, x + W, y + H, LEATHER);
        g.fill(x + 3, y + 3, x + W - 3, y + 4, GOLD); g.fill(x + 3, y + H - 4, x + W - 3, y + H - 3, GOLD);
        g.fill(x + 3, y + 3, x + 4, y + H - 3, GOLD); g.fill(x + W - 4, y + 3, x + W - 3, y + H - 3, GOLD);
        for (int i = 0; i < 9; i++) {
            g.fill(x, y + i, x + 9 - i, y + i + 1, GOLD); g.fill(x + W - 9 + i, y + i, x + W, y + i + 1, GOLD);
            g.fill(x, y + H - 1 - i, x + 9 - i, y + H - i, GOLD); g.fill(x + W - 9 + i, y + H - 1 - i, x + W, y + H - i, GOLD);
        }
        g.fill(x + W / 2 - 6, y + 4, x + W / 2 + 6, y + H - 4, LEATHER_HI);
        int lx = x + W / 2 - PW - 1, rx = x + W / 2 + 1, py = y + 11;
        page(g, lx, py, PW);
        page(g, rx, py, PW);
        g.fill(x + W / 2 - 1, py, x + W / 2 + 1, py + PH, 0xFF8A6A40);
        g.fill(x + W / 2 + 8, y + H - 6, x + W / 2 + 16, y + H + 14, 0xFFA8261E);
        clover(g, x + W / 2, y + 2);
        g.drawString(font, font.plainSubstrByWidth(book.title(), PW - 16), lx + 8, py + 8, INK, false);
        g.drawString(font, (spread + 1) + " / " + spreads(), rx + PW - 34, py + 8, FADED, false);
        g.fill(lx + 8, py + 20, lx + PW - 8, py + 21, GOLD); g.fill(rx + 8, py + 20, rx + PW - 8, py + 21, GOLD);
        List<String> starred = SpellPickerClient.starred();
        int hover = indexAt(mouseX, mouseY);
        for (int i = spread * SpellPickRules.PER_SPREAD; i < Math.min(book.spells().size(), (spread + 1) * SpellPickRules.PER_SPREAD); i++) {
            var s = book.spells().get(i);
            int k = i % SpellPickRules.PER_SPREAD, cx = k < SpellPickRules.ROWS ? lx : rx, cy = py + 25 + (k % SpellPickRules.ROWS) * ROW;
            if (i == hover && s.open()) g.fillGradient(cx + 5, cy, cx + PW - 5, cy + ROW - 2, 0x66FFC24A, 0x22FFC24A);
            if (s.mode() == book.current()) g.fill(cx + 5, cy, cx + 7, cy + ROW - 2, 0xFFA8261E);
            g.drawString(font, font.plainSubstrByWidth(s.name(), PW - 34), cx + 11, cy + 4, s.open() ? INK : FADED, false);
            if (starred.contains(s.key())) g.drawString(font, "★", cx + PW - 18, cy + 4, 0xFFC08A10, false);
        }
        if (spread > 0) g.drawString(font, "‹", lx + 8, py + PH - 14, INK, false);
        if (spread < spreads() - 1) g.drawString(font, "›", rx + PW - 14, py + PH - 14, INK, false);
        // the page turning: a leaf sweeps from one side over the spine to the other
        float t = (age + partial - turnedAt) / TURN;
        if (t >= 0 && t < 1) {
            float c = Mth.cos((float) Math.PI * t) * way;
            int w = (int) (PW * Math.abs(c)), from = c > 0 ? x + W / 2 : x + W / 2 - w;
            if (w > 1) { page(g, from, py - 2, w); g.fill(c > 0 ? from + w - 2 : from, py - 2, c > 0 ? from + w : from + 2, py + PH - 2, 0x55000000); }
        }
        g.drawCenteredString(font, Component.translatable("gui.anime_multiverse.spell_book.hint"), width / 2, y + H + 18, 0xFFE8DCC0);
    }

    private static void page(GuiGraphics g, int x, int y, int w) { g.blit(PAGE, x, y, w, PH, 0, 0, 128, 160, 128, 160); }

    private static void clover(GuiGraphics g, int x, int y) {
        for (int[] d : new int[][]{{-5, -5}, {1, -5}, {-5, 1}, {1, 1}}) g.fill(x + d[0], y + d[1], x + d[0] + 4, y + d[1] + 4, 0xFF4FA83C);
        g.fill(x - 1, y - 1, x + 1, y + 1, 0xFF2E6A24);
    }

    private int spreads() { return SpellPickRules.spreads(book.spells().size()); }

    private int indexAt(double mx, double my) {
        int x = left() + W / 2, y = top() + 11 + 25;
        if (my < y || my >= y + SpellPickRules.ROWS * ROW || Math.abs(mx - x) > PW) return -1;
        int i = spread * SpellPickRules.PER_SPREAD + (mx < x ? 0 : SpellPickRules.ROWS) + (int) (my - y) / ROW;
        return i < book.spells().size() ? i : -1;
    }

    private void turn(int by) {
        int to = Mth.clamp(spread + by, 0, spreads() - 1);
        if (to == spread) return;
        spread = to;
        way = by;
        turnedAt = age;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = indexAt(mx, my);
        if (i >= 0) {
            var s = book.spells().get(i);
            if (!s.open()) return true;
            if (button == 1) OneGrimoire.saveStarred(SpellPickRules.toggle(SpellPickerClient.starred(), s.key()));
            else SpellPickerClient.pick(book, s);
            return true;
        }
        if (my > top() + H - 30 && my < top() + H) turn(mx < width / 2.0 ? -1 : 1);
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { turn(dy < 0 ? 1 : -1); return true; }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (SpellPickerClient.BOOK.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
