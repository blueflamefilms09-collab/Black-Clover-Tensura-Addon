package com.newuniverse.nusmp.client.grimoire;

import com.newuniverse.nusmp.grimoireone.SpellPickRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** The wheel: up to eight pages float round a magic circle; hold the key, move the mouse to one, let go. Cost: eight cards and two rings of small squares, only while open. */
public class SpellWheelScreen extends Screen {
    private static final ResourceLocation PAGE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/grimoire_page.png");
    private static final int CW = 74, CH = 40, INK = 0xFF3A2414, GOLD = 0xFFE0B454, DEAD = 22;

    private final SpellPickerClient.Book book;
    private final List<SpellPickerClient.Spell> places = new ArrayList<>();
    private int hover = -1, age;

    SpellWheelScreen(SpellPickerClient.Book book) {
        super(Component.literal(book.title()));
        this.book = book;
        List<String> starred = SpellPickerClient.starred();
        for (var s : book.spells()) if (s.open() && starred.contains(s.key())) places.add(s);
        if (places.isEmpty()) for (var s : book.spells()) if (s.open()) places.add(s);
        if (places.size() > SpellPickRules.WHEEL) places.subList(SpellPickRules.WHEEL, places.size()).clear();
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void tick() { age++; }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) { g.fill(0, 0, width, height, 0x55100608); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int cx = width / 2, cy = height / 2;
        float time = age + partial, grow = Math.min(1f, time / 4f);
        hover = SpellPickRules.sector(mouseX - cx, mouseY - cy, DEAD, places.size());
        ring(g, cx, cy, 44 * grow, 40, time * 0.02f);
        ring(g, cx, cy, 34 * grow, 24, -time * 0.035f);
        for (int i = 0; i < places.size(); i++) {
            double a = i * 2 * Math.PI / places.size();
            int x = cx + (int) (Math.sin(a) * 112 * grow) - CW / 2, y = cy - (int) (Math.cos(a) * 92 * grow) - CH / 2 + Math.round(Mth.sin(time * 0.12f + i) * 1.5f);
            if (i == hover) g.fill(x - 3, y - 3, x + CW + 3, y + CH + 3, GOLD);
            g.fill(x - 1, y - 1, x + CW + 1, y + CH + 1, 0xFF4A1A14);
            g.blit(PAGE, x, y, CW, CH, 0, 0, 128, 160, 128, 160);
            var lines = font.split(Component.literal(places.get(i).name()), CW - 6);
            int n = Math.min(3, lines.size());
            for (int l = 0; l < n; l++) g.drawString(font, lines.get(l), x + CW / 2 - font.width(lines.get(l)) / 2, y + CH / 2 - n * 5 + l * 10, INK, false);
            if (places.get(i).mode() == book.current()) g.fill(x + 4, y + CH - 3, x + CW - 4, y + CH - 1, 0xFFA8261E);
        }
        g.drawCenteredString(font, font.plainSubstrByWidth(book.title(), 180), cx, cy - 4, GOLD);
    }

    private static void ring(GuiGraphics g, int cx, int cy, float r, int dots, float spin) {
        for (int i = 0; i < dots; i++) {
            float a = spin + i * Mth.TWO_PI / dots;
            int x = cx + Math.round(Mth.sin(a) * r), y = cy - Math.round(Mth.cos(a) * r), s = i % (dots / 4) == 0 ? 3 : 1;
            g.fill(x - s, y - s, x + s, y + s, GOLD);
        }
    }

    private void choose() {
        if (hover >= 0) SpellPickerClient.pick(book, places.get(hover));
        else onClose();
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        if (SpellPickerClient.WHEEL.matches(key, scan)) { choose(); return true; }
        return super.keyReleased(key, scan, mods);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) { choose(); return true; }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (SpellPickerClient.WHEEL.matchesMouse(button)) choose();
        return true;
    }
}
