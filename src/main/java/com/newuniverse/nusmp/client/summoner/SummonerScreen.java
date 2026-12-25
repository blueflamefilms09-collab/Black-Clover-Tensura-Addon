package com.newuniverse.nusmp.client.summoner;

import com.newuniverse.nusmp.skill.SummonerNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Summoner card menu (6.71.0, owner): a hand of cards like the Gacha's, one per mode of Summoner / Summoner of Beginnings. Click a ready card to cast it; locked cards show the mastery they open at; cooling cards are dim.
 * The Summoner is a violet-and-silver hand, the Summoner of Beginnings a gold-edged one. It only asks; the server decides. Not seen in a running game by its author.
 */
public class SummonerScreen extends Screen {
    private static final int CW = 78, CH = 104, GAP = 8;

    public SummonerScreen() { super(Component.literal("Summoner")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    private int perRow() { return Math.max(2, Math.min(8, (width - 24) / (CW + GAP))); }
    private int x0(int n) { int pr = Math.min(n, perRow()); return width / 2 - (pr * (CW + GAP) - GAP) / 2; }
    private int cardX(int i, int n) { return x0(n) + (i % perRow()) * (CW + GAP); }
    private int cardY(int i) { return 58 + (i / perRow()) * (CH + GAP); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        SummonerNet.View v = SummonerClient.view();
        g.fill(0, 0, width, height, 0xD00A0716);
        if (v == null) return;
        boolean u = v.ultimate();
        int edge = u ? 0xFFE9B04A : 0xFFB9A4FF, tint = u ? 0xFF2A2008 : 0xFF1B1433;
        g.drawCenteredString(font, u ? "Summoner of Beginnings" : "Summoner", width / 2, 10, edge);
        g.drawCenteredString(font, "Summoning level " + v.level() + "   Mastery " + v.masteryPct() + "%   Summons " + v.summons() + " / " + v.cap(), width / 2, 24, 0xB8C4FF);
        g.drawCenteredString(font, "Click a card to cast it. Locked cards open as your mastery grows.", width / 2, 38, 0x8890B8);
        List<SummonerNet.Entry> l = v.cards();
        for (int i = 0; i < l.size(); i++) {
            SummonerNet.Entry e = l.get(i);
            int x = cardX(i, l.size()), y = cardY(i);
            boolean hot = e.state() == 0 && mx >= x && mx < x + CW && my >= y && my < y + CH;
            int col = e.state() == 0 ? edge : 0xFF55506A;
            g.fill(x - 1, y - 1, x + CW + 1, y + CH + 1, hot ? 0xFFFFFFFF : col);
            g.fill(x, y, x + CW, y + CH, e.state() == 0 ? tint : 0xFF14111E);
            g.fill(x + 6, y + 6, x + CW - 6, y + 52, e.state() == 0 ? (u ? 0xFF4A3A12 : 0xFF3A2C6E) : 0xFF1E1A2C);      // the card's art panel (placeholder until the cards get paintings)
            g.drawCenteredString(font, String.valueOf(e.mode() + 1), x + CW / 2, y + 24, e.state() == 0 ? edge : 0xFF66607A);
            String n = font.plainSubstrByWidth(e.name(), CW - 8);
            g.drawCenteredString(font, n, x + CW / 2, y + 60, e.state() == 0 ? 0xFFFFFFFF : 0xFF807A94);
            String st = switch (e.state()) { case 0 -> "READY"; case 1 -> "opens " + e.opensAt() + "%"; default -> "cooling down"; };
            g.drawCenteredString(font, st, x + CW / 2, y + 76, e.state() == 0 ? 0xFF7CFFA0 : e.state() == 1 ? 0xFFFF9090 : 0xFFE0C070);
        }
        super.render(g, mx, my, partial);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        SummonerNet.View v = SummonerClient.view();
        if (v != null && button == 0) {
            for (int i = 0; i < v.cards().size(); i++) {
                int x = cardX(i, v.cards().size()), y = cardY(i);
                SummonerNet.Entry e = v.cards().get(i);
                if (e.state() == 0 && mx >= x && mx < x + CW && my >= y && my < y + CH) { PacketDistributor.sendToServer(new SummonerNet.Req(SummonerNet.CAST, e.mode())); return true; }
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}
