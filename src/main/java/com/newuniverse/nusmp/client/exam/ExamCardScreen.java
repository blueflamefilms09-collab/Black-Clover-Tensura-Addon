package com.newuniverse.nusmp.client.exam;

import com.newuniverse.nusmp.client.ui.kit.GrimoireSkin;
import com.newuniverse.nusmp.client.ui.kit.SealKit;
import com.newuniverse.nusmp.exam.ExamNet;
import com.newuniverse.nusmp.exam.ExamRules.Test;
import com.newuniverse.nusmp.exam.ExamTexts;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** The card before a test: five seals on a thread show where you are, then plain words, and "I am ready". Escape only closes it; the clock (or the button in the chat) goes on. */
public final class ExamCardScreen extends Screen {
    private static final int W = 300;
    private final Test test;
    private List<FormattedCharSequence> lines = List.of();

    ExamCardScreen(Test test) {
        super(Component.literal(test.title));
        this.test = test;
    }

    @Override protected void init() { lines = font.split(Component.literal(ExamTexts.card(test)), W - 48); }

    private int h() { return 96 + lines.size() * 11; }

    private int x() { return (width - W) / 2; }

    private int y() { return Math.max(4, (height - h()) / 2); }

    private boolean over(double mx, double my) { int bx = width / 2 - 48, by = y() + h() - 32; return mx >= bx && mx < bx + 96 && my >= by && my < by + 20; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int x = x(), y = y(), h = h();
        SealKit.plate(g, x - 4, y - 4, W + 8, h + 8, 14, GrimoireSkin.LEATHER, GrimoireSkin.BRASS, 1f);
        SealKit.plate(g, x, y, W, h, 11, GrimoireSkin.PARCHMENT, GrimoireSkin.BRASS, 1f);
        g.fill(x + 62, y + 18, x + W - 62, y + 19, 0xFF000000 | GrimoireSkin.TITLE);
        for (Test t : Test.values()) {
            int cx = x + 62 + t.ordinal() * (W - 124) / 4;
            SealKit.jewel(g, cx, y + 18, t == test ? 8 : 5, t.ordinal() < test.ordinal() ? GrimoireSkin.GREEN : t == test ? GrimoireSkin.TITLE : GrimoireSkin.CARD, 1f);
        }
        String title = test.ordinal() + 1 + ". " + test.title, worth = "worth " + test.max + " points";
        g.drawString(font, title, width / 2 - font.width(title) / 2, y + 33, 0xFF000000 | GrimoireSkin.TITLE, false);
        g.drawString(font, worth, width / 2 - font.width(worth) / 2, y + 44, 0xFF000000 | GrimoireSkin.DIM, false);
        for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), x + 24, y + 59 + i * 11, 0xFF000000 | GrimoireSkin.INK, false);
        boolean ready = ExamClient.ready();
        int by = y + h - 32;
        SealKit.plate(g, width / 2 - 48, by, 96, 20, 5, ready ? GrimoireSkin.CARD : over(mx, my) ? GrimoireSkin.CREAM : GrimoireSkin.CARD, GrimoireSkin.GREEN, 1f);
        String word = ready ? "Waiting" : "I am ready", time = "starts in " + ExamClient.left() + " s";
        g.drawString(font, word, width / 2 - font.width(word) / 2, by + 6, 0xFF000000 | GrimoireSkin.INK, false);
        g.drawString(font, time, x + W - 14 - font.width(time), by + 6, 0xFF000000 | GrimoireSkin.DIM, false);
    }

    private void ready() {
        if (!ExamClient.ready()) PacketDistributor.sendToServer(new ExamNet.Act(ExamNet.READY));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (over(mx, my)) ready();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 257) { ready(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean isPauseScreen() { return false; }
}
