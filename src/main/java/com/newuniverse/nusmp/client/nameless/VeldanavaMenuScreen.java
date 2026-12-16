package com.newuniverse.nusmp.client.nameless;

import com.newuniverse.nusmp.arc.nameless.NamelessLoot;
import com.newuniverse.nusmp.arc.nameless.NamelessNet;
import com.newuniverse.nusmp.client.ui.theme.ThemedButton;
import com.newuniverse.nusmp.client.ui.theme.UiPanel;
import com.newuniverse.nusmp.client.ui.theme.UiTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Why: the Veldanava menu: the winner of Nameless chooses ONE skill from the lich / undead / curse pool. A list of buttons (two columns); a skill the player already owns is greyed out and ticked, a skill this game does
 * not have is left out of the list; the line under the list shows what the hovered skill does. A click only ASKS ({@link NamelessNet.Pick}); the server re-checks everything and answers with a fresh
 * {@link NamelessNet.Offer}, which refreshes this screen (or closes it when no pick is left). Cost: 18 buttons and a few strings per frame, only while open.
 */
public final class VeldanavaMenuScreen extends Screen {
    private int pending;
    private long owned, available;

    public VeldanavaMenuScreen(NamelessNet.Offer o) {
        super(Component.translatable("anime_multiverse.nameless.menu.title"));
        update(o);
    }

    public void update(NamelessNet.Offer o) {
        this.pending = o.pending();
        this.owned = o.owned();
        this.available = o.available();
        if (minecraft != null) rebuildWidgets();
    }

    @Override public boolean isPauseScreen() { return false; }

    private static final int W = 300, ROW = 20;

    /** The pool indices this game has, in order (a skill missing from the registry is not shown). */
    private int[] shown() {
        int[] tmp = new int[NamelessLoot.POOL.size()];
        int n = 0;
        for (int i = 0; i < tmp.length; i++) if (((available >> i) & 1L) != 0) tmp[n++] = i;
        return java.util.Arrays.copyOf(tmp, n);
    }

    @Override
    protected void init() {
        int[] list = shown();
        int rows = (list.length + 1) / 2;
        int x = (width - W) / 2, y = (height - (rows * ROW + 78)) / 2;
        for (int k = 0; k < list.length; k++) {
            int i = list[k], col = k % 2, row = k / 2, idx = i;
            ThemedButton b = new ThemedButton(x + 10 + col * 140, y + 34 + row * ROW, 136, 18, Component.literal(NamelessLoot.POOL.get(i).name()), btn -> PacketDistributor.sendToServer(new NamelessNet.Pick(idx)));
            b.active = pending > 0 && NamelessLoot.canPick(i, pending, owned, available);
            addRenderableWidget(b);
        }
        addRenderableWidget(new ThemedButton(x + W / 2 - 40, y + 34 + rows * ROW + 24, 80, 18, Component.translatable("anime_multiverse.nameless.menu.close"), btn -> onClose()));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        int[] list = shown();
        int rows = (list.length + 1) / 2;
        int x = (width - W) / 2, y = (height - (rows * ROW + 78)) / 2, h = rows * ROW + 78;
        UiPanel.panel(g, x, y, W, h, UiTheme.CYAN, 0.8f, 1f);
        g.drawCenteredString(font, getTitle(), x + W / 2, y + 8, UiTheme.GOLD);
        g.drawCenteredString(font, Component.translatable("anime_multiverse.nameless.menu.picks", pending), x + W / 2, y + 20, UiTheme.TEXT_DIM);
        int hover = -1;
        for (int k = 0; k < list.length; k++) {
            int i = list[k], bx = x + 10 + (k % 2) * 140, by = y + 34 + (k / 2) * ROW;
            if (hoverIn(bx, by, 136, 18)) hover = i;
            if (((owned >> i) & 1L) != 0) g.drawString(font, "[x]", bx + 118, by + 5, UiTheme.GREEN, false);
        }
        lastHover = hover;
    }

    private int lastHover = -1, mx, my;

    private boolean hoverIn(int bx, int by, int bw, int bh) { return mx >= bx && mx < bx + bw && my >= by && my < by + bh; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        mx = mouseX;
        my = mouseY;
        super.render(g, mouseX, mouseY, partial);
        int rows = (shown().length + 1) / 2;
        int x = (width - W) / 2, y = (height - (rows * ROW + 78)) / 2;
        if (lastHover >= 0 && lastHover < NamelessLoot.POOL.size()) {
            g.drawString(font, font.plainSubstrByWidth(NamelessLoot.POOL.get(lastHover).blurb(), W - 20), x + 10, y + 34 + rows * ROW + 6, UiTheme.TEXT, false);
        }
    }
}
