package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.client.ui.UiScroll;
import com.newuniverse.nusmp.gacha.GachaPool;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.51.0, owner): players can look through everything the Gacha can spin. Tabs by group (All, Relics, Minecraft, Tensura, Mod items, Passive cores, Hero weapons, Beast Wills), a scrolling grid of item icons with
 * tooltips, and the odds in words. Client only; it reads the same {@link GachaPool} the server draws from, draws only the visible slots (a few hundred icons at most per frame) and sends nothing.
 */
public final class GachaPoolScreen extends Screen {
    private static final String[] GROUPS = {"All", "Relics", "Minecraft", "Tensura", "Mod items", "Passive cores", "Hero weapons", "Beast Wills"};
    private final Screen parent;
    private final UiScroll scroll = new UiScroll();
    private int tab;
    private List<ItemStack> shown = List.of();

    public GachaPoolScreen(Screen parent) { super(Component.literal("Everything the Gacha can spin")); this.parent = parent; }

    @Override protected void init() {
        int x = 10, y = 28;
        for (int i = 0; i < GROUPS.length; i++) {
            final int k = i;
            int w = font.width(GROUPS[i]) + 14;
            if (x + w > width - 10) { x = 10; y += 22; }
            addRenderableWidget(Button.builder(Component.literal(GROUPS[i]), b -> { tab = k; scroll.reset(); refresh(); }).bounds(x, y, w, 18).build());
            x += w + 3;
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(width - 60, 6, 50, 18).build());
        refresh();
    }

    private void refresh() {
        List<ItemStack> l = new ArrayList<>();
        for (var e : GachaPool.all()) if (tab == 0 || e.group().equals(new String[]{"", "Relics", "Minecraft", "Tensura", "Mod items", "Passive cores", "Hero weapons", "Beast Wills"}[tab])) l.add(e.stack());
        shown = l;
    }

    @Override public void onClose() { net.minecraft.client.Minecraft.getInstance().setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float p) { }

    private int top() { return 28 + ((GROUPS.length > 0 ? rows() : 1) * 22) + 14; }
    private int rows() { int x = 10, r = 1; for (String s : GROUPS) { int w = font.width(s) + 14; if (x + w > width - 10) { x = 10; r++; } x += w + 3; } return r; }
    private int cols() { return Math.max(1, (width - 28) / 20); }
    private int contentH() { return (shown.size() + cols() - 1) / cols() * 20; }
    private int viewH() { return Math.max(20, height - top() - 30); }

    @Override public void render(GuiGraphics g, int mx, int my, float p) {
        g.fill(0, 0, width, height, 0xE0080614);
        g.drawString(font, "Everything the Gacha can spin", 10, 10, 0xFFE9B0, true);
        int top = top(), vh = viewH(), c = cols(), x0 = 12;
        scroll.limit(contentH(), vh);
        g.enableScissor(0, top, width, top + vh);
        ItemStack hover = ItemStack.EMPTY;
        int first = Math.max(0, scroll.offset() / 20) * c, last = Math.min(shown.size(), first + (vh / 20 + 2) * c);
        for (int i = first; i < last; i++) {
            int x = x0 + (i % c) * 20, y = top + (i / c) * 20 - scroll.offset();
            g.fill(x, y, x + 18, y + 18, 0x66202030);
            g.renderItem(shown.get(i), x + 1, y + 1);
            if (mx >= x && mx < x + 18 && my >= y && my < y + 18 && my >= top && my < top + vh) hover = shown.get(i);
        }
        g.disableScissor();
        scroll.bar(g, width - 6, top, vh, contentH());
        g.drawString(font, shown.size() + " items. Most draws are relics; Hero weapons and Beast Wills are extreme rares; no contracts, orbs, skills or Grimoires.", 10, height - 18, 0xFFA8A8C0, false);
        super.render(g, mx, my, p);
        if (!hover.isEmpty()) g.renderTooltip(font, hover, mx, my);
    }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0 && scroll.press(mx, my, width - 6, top(), viewH(), contentH())) return true;      // the scrollbar can be grabbed and dragged
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (scroll.drag(my, top(), viewH(), contentH())) return true;
        return super.mouseDragged(mx, my, b, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int b) {
        if (scroll.release()) return true;
        return super.mouseReleased(mx, my, b);
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (scroll.wheel(sy, contentH(), viewH())) return true;
        return super.mouseScrolled(mx, my, sx, sy);
    }
}
