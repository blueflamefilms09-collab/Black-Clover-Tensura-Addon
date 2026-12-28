package com.newuniverse.nusmp.client.saiyan;

import com.newuniverse.nusmp.saiyan.SaiyanNet;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Why: the Saiyan readout as a menu you open with the Saiyan Prodigy: a scouter's view (green lens, orange gi frame). Draws only; every number is the server's. */
final class SaiyanStatusScreen extends Screen {
    private static final int W = 248, H = 172, ORANGE = 0xFFE87A24, DARK = 0xF20A140E, LENS = 0xFF7CF08A, DIM = 0xFF3C8A50, TEXT = 0xFFE6FFE9;
    private final SaiyanNet.Status status;

    SaiyanStatusScreen(SaiyanNet.Status status) {
        super(Component.literal("Saiyan status"));
        this.status = status;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        for (int i = 0; i < 10; i++) {                                  // the cut-cornered gi frame and the dark lens
            int c = 10 - i;
            g.fill(x + c - 4, y + i - 4, x + W - c + 4, y + i - 3, ORANGE);
            g.fill(x + c - 4, y + H + 3 - i, x + W - c + 4, y + H + 4 - i, ORANGE);
        }
        g.fill(x - 4, y + 6, x + W + 4, y + H - 6, ORANGE);
        g.fill(x, y, x + W, y + H, DARK);
        long t = System.currentTimeMillis();
        for (int ly = y + 2; ly < y + H; ly += 4) g.fill(x, ly, x + W, ly + 1, 0x1430FF60);
        int scan = y + (int) (t / 20 % H);
        g.fill(x, scan, x + W, scan + 2, 0x3060FF80);
        SaiyanTree.Node node = SaiyanTree.of(status.step());
        SaiyanClient.Lines l = SaiyanClient.current();
        SaiyanNet.Sync s = SaiyanClient.latest();
        g.drawString(font, node == null ? "Saiyan" : node.name(), x + 10, y + 9, LENS, true);
        if (l != null) g.drawString(font, l.power(), x + W - 10 - font.width(l.power()), y + 9, TEXT, false);
        g.fill(x + 10, y + 21, x + W - 10, y + 22, DIM);
        int cy = y + 28;
        if (l != null && s != null) {
            cy = bar(g, l.ki(), s.kiMax() <= 0f ? 0f : s.ki() / s.kiMax(), 0xFF38C8F0, x + 10, cy);
            cy = bar(g, l.stamina(), s.staminaMax() <= 0f ? 0f : s.stamina() / s.staminaMax(), 0xFF5AD85A, x + 10, cy);
            if (!l.awaken().isEmpty()) cy = bar(g, l.awaken(), s.meditate() / 100f, 0xFFB478F0, x + 10, cy);
            for (int i = 0; i < l.extra().size() && i < 3; i++, cy += 10) g.drawString(font, font.plainSubstrByWidth(l.extra().get(i), W - 20), x + 10, cy, l.extraReady().get(i) ? TEXT : DIM, false);
        }
        cy += 4;
        g.drawString(font, status.lines().isEmpty() ? "No further step" : "Next step (evolve in the Tensura menu)", x + 10, cy, ORANGE, false);
        for (String line : status.lines()) {
            for (var part : font.split(Component.literal(line), W - 20)) {
                cy += 10;
                if (cy > y + H - 10) return;
                g.drawString(font, part, x + 10, cy, line.startsWith(" ") ? LENS : TEXT, false);
            }
        }
    }

    private int bar(GuiGraphics g, String label, float part, int colour, int x, int y) {
        g.drawString(font, label, x, y, TEXT, false);
        g.fill(x, y + 10, x + W - 20, y + 14, 0xFF12261A);
        g.fill(x, y + 10, x + (int) ((W - 20) * Math.max(0f, Math.min(1f, part))), y + 14, colour);
        return y + 18;
    }
}
