package com.newuniverse.nusmp.client.ui.system;

import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Shows any SystemPanel as a pop-up. It never pauses the game, shrinks on a small window, and closes with Esc or the key that opened it. CLIENT ONLY. */
public class SystemWindow extends Screen {
    protected final SystemPanel panel;
    private final boolean motion;
    private final int openKey;
    private final long born = System.nanoTime();

    /** motion: pass UiTheme.motion(). openKey: the key code that opened it, or -1. */
    public SystemWindow(String name, SystemPanel panel, boolean motion, int openKey) { super(Component.literal(name)); this.panel = panel; this.motion = motion; this.openKey = openKey; }

    private float scale() { return Math.min(1, Math.min((width - 8F) / SystemPanel.W, (height - 8F) / SystemPanel.H)); }
    private float px(double x) { return (float) (x - width / 2D) / scale() + SystemPanel.W / 2F; }
    private float py(double y) { return (float) (y - height / 2D) / scale() + SystemPanel.H / 2F; }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fill(0, 0, width, height, 0x66000008); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        float s = scale();
        g.pose().pushPose(); g.pose().translate(width / 2F, height / 2F, 0); g.pose().scale(s, s, 1); g.pose().translate(-SystemPanel.W / 2F, -SystemPanel.H / 2F, 0);
        panel.draw(new Ink(g), px(mx), py(my), (System.nanoTime() - born) / 5.0E7F, motion);
        g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x, double y, int b) { return b == 0 && panel.click(px(x), py(y)) || super.mouseClicked(x, y, b); }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { return panel.wheel(dy) || super.mouseScrolled(x, y, dx, dy); }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == openKey) { onClose(); return true; }
        return switch (key) {
            case 258 -> panel.tab((mods & 1) != 0 ? -1 : 1);      // tab, shift+tab
            case 262 -> panel.tab(1);                            // right
            case 263 -> panel.tab(-1);                           // left
            case 264 -> panel.step(1);                           // down
            case 265 -> panel.step(-1);                          // up
            case 257, 335, 32 -> panel.press();                  // enter, keypad enter, space
            default -> super.keyPressed(key, scan, mods);
        };
    }

    private final class Ink implements UiInk {
        private final GuiGraphics g;
        private Ink(GuiGraphics g) { this.g = g; }
        @Override public void fill(int x, int y, int w, int h, int c) { if (w > 0 && h > 0) g.fill(x, y, x + w, y + h, c); }
        @Override public void gradient(int x, int y, int w, int h, int a, int b) { g.fillGradient(x, y, x + w, y + h, a, b); }
        @Override public void text(String s, int x, int y, int c) { g.drawString(font, s, x, y, c, true); }
        @Override public int width(String s) { return font.width(s); }
        @Override public void picture(String id, float mx, float my, float size, float deg, float a) {
            g.flush();
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.setColor(1, 1, 1, a);
            g.pose().pushPose(); g.pose().translate(mx, my, 0); g.pose().mulPose(Axis.ZP.rotationDegrees(deg)); g.pose().scale(size / 256F, size / 256F, 1);
            g.blit(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/" + id + ".png"), -128, -128, 0, 0F, 0F, 256, 256, 256, 256);
            g.pose().popPose(); g.flush(); g.setColor(1, 1, 1, 1);
        }
    }
}
