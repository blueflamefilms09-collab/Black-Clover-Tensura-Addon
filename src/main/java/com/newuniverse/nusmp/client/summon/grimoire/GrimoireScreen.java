package com.newuniverse.nusmp.client.summon.grimoire;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireNet;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/** Shows the GrimoireBook. It never pauses the game, shrinks on a small window, and closes with Esc or the key that opened it. CLIENT ONLY. */
public final class GrimoireScreen extends Screen {
    private final GrimoireBook book;
    private final boolean motion;
    private final int openKey;
    private final long born = System.nanoTime();
    private final Map<String, Boolean> known = new HashMap<>();

    /** motion: pass UiTheme.motion(). openKey: the key code that opened it, or -1. */
    public GrimoireScreen(GrimoireView v, boolean motion, int openKey) {
        super(Component.translatable("grimoire.anime_multiverse.title")); this.motion = motion; this.openKey = openKey;
        // Language, not I18n: I18n.get formats the text and breaks on every "%" in it
        book = new GrimoireBook(v, (what, a, b, n) -> PacketDistributor.sendToServer(new GrimoireNet.Req(what, a, b, n)), k -> Language.getInstance().getOrDefault(k));
    }
    /** Answer to a key press or the skill: opens the book, or brings the open one up to date. */
    public static void show(GrimoireView v, boolean motion, int openKey) { if (!refresh(v)) Minecraft.getInstance().setScreen(new GrimoireScreen(v, motion, openKey)); }
    /** For every later view: never opens a book that the player has closed. */
    public static boolean refresh(GrimoireView v) { if (!(Minecraft.getInstance().screen instanceof GrimoireScreen s)) return false; s.book.update(v); return true; }

    private float scale() { return Math.min(1, Math.min((width - 8F) / GrimoireBook.W, (height - 8F) / (GrimoireBook.H + GrimoireBook.HEAD))); }
    private float px(double x) { return (float) (x - width / 2D) / scale() + GrimoireBook.W / 2F; }
    private float py(double y) { return (float) (y - height / 2D) / scale() + (GrimoireBook.H - GrimoireBook.HEAD) / 2F; }
    private void page() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1)); }

    private static volatile long closedAt = Long.MIN_VALUE / 2;
    static long closedAt() { return closedAt; }
    @Override public void removed() { closedAt = System.nanoTime(); }
    private int age;
    /** Once a second the book asks the server for a fresh view (the server answers an OPEN request with the view, never more often than every 5 ticks). */
    @Override public void tick() { if (minecraft != null && minecraft.player != null && ++age % 20 == 0) PacketDistributor.sendToServer(new GrimoireNet.Req(GrimoireView.OPEN, "", "", 0)); }
    @Override public void added() { page(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0x77000008); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); float s = scale();
        g.pose().pushPose(); g.pose().translate(width / 2F, height / 2F, 0); g.pose().scale(s, s, 1); g.pose().translate(-GrimoireBook.W / 2F, -(GrimoireBook.H - GrimoireBook.HEAD) / 2F, 0);
        book.draw(new Pen(g), px(mx), py(my), (System.nanoTime() - born) / 5.0E7F, motion); g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x, double y, int b) {
        int was = book.tab(); if (b != 0 || !book.click(px(x), py(y))) return super.mouseClicked(x, y, b);
        if (book.tab() != was) page(); else Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1)); return true;
    }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (dy == 0 || !book.wheel(dy)) return super.mouseScrolled(x, y, dx, dy); page(); return true; }
    @Override public boolean charTyped(char c, int mods) { if (!book.typing()) return super.charTyped(c, mods); if (!Character.isISOControl(c)) book.write(c); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (book.typing()) { if (key == 256) book.endName(false); else if (key == 257 || key == 335) book.endName(true); else if (key == 259) book.rubOut(); return true; }      // esc, enter, backspace
        if (key == openKey) { onClose(); return true; }
        return switch (key) {
            case 258 -> book.tab((mods & 1) != 0 ? -1 : 1);      // tab, shift+tab
            case 262 -> book.tab(1);                            // right
            case 263 -> book.tab(-1);                           // left
            case 264 -> book.step(1);                           // down
            case 265 -> book.step(-1);                          // up
            case 257, 335, 32 -> book.press();                  // enter, keypad enter, space
            default -> super.keyPressed(key, scan, mods);
        };
    }

    private static ResourceLocation at(String id) { return ResourceLocation.tryBuild("anime_multiverse", "textures/gui/summoner/" + id + ".png"); }
    private final class Pen implements GrimoireBook.Ink {
        private final GuiGraphics g;
        private Pen(GuiGraphics g) { this.g = g; }
        @Override public void fill(int x, int y, int w, int h, int c) { if (w > 0 && h > 0) g.fill(x, y, x + w, y + h, c); }
        @Override public int width(String s) { return font.width(s); }
        @Override public void text(String s, float x, float y, float size, int c, boolean shadow) { g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(size, size, 1); g.drawString(font, s, 0, 0, c, shadow); g.pose().popPose(); }
        @Override public boolean has(String id) { return known.computeIfAbsent(id, k -> at(k) != null && Minecraft.getInstance().getResourceManager().getResource(at(k)).isPresent()); }
        @Override public void image(String id, float x, float y, float w, float h, float a, boolean dark) {
            if (w <= 0) return; float c = dark ? .06F : 1;
            g.flush(); RenderSystem.enableBlend(); g.setColor(c, c, c, a); g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(w / 64F, h / 64F, 1);
            g.blit(at(id), 0, 0, 0, 0F, 0F, 64, 64, 64, 64); g.pose().popPose(); g.flush(); g.setColor(1, 1, 1, 1);
        }
    }
}
