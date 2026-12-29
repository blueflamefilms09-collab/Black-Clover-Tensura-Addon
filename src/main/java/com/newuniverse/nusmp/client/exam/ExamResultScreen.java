package com.newuniverse.nusmp.client.exam;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.client.playermodel.PlayerAssets;
import com.newuniverse.nusmp.client.ui.kit.SealFont;
import com.newuniverse.nusmp.client.ui.kit.SealKit;
import com.newuniverse.nusmp.exam.ExamNet;
import com.newuniverse.nusmp.exam.ExamRules;
import com.newuniverse.nusmp.exam.ExamTexts;
import com.newuniverse.nusmp.multiverse.SquadStyle;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** The nine captains under their banners: the hands go up one after the other, then one of them can be taken. Draws only what the server sent ({@link ExamNet.Result}) and sends one number back. */
public final class ExamResultScreen extends Screen {
    private static final int W = 480, H = 270, COL = 49, LEFT = (W - 9 * COL) / 2, TOP = 58, BANNER = 88;
    private static final int PAGE = 0xE8DAB4, INK = 0x342012, BRASS = 0xB0863A, GREEN = 0x247A48, RED = 0x962828, SOFT = 0x7A6238;
    private static final int[] FINGERS = {9, 12, 13, 11};

    private final ExamNet.Result result;
    private final ResourceLocation[] faces = new ResourceLocation[9];
    private long opened = Util.getMillis();
    private int pick = -1;

    public static void open(ExamNet.Result r) { if (r.scores().size() == ExamRules.Test.values().length + 1) Minecraft.getInstance().setScreen(new ExamResultScreen(r)); }

    private ExamResultScreen(ExamNet.Result r) {
        super(Component.literal("Magic Knights Entrance Exam"));
        result = r;
        for (int i = 0; i < 9; i++) faces[i] = PlayerAssets.skin(PlayerAssets.look(PlayerAssets.bcId(ExamRules.CAPTAINS.get(i).look())).skin());
    }

    private boolean raised(int c) { return (result.hands() >> c & 1) != 0; }

    private float age() { return (Util.getMillis() - opened) / 1000f; }

    /** From 0 (down) to 1 (up): each hand 0.35 s after the one before it. */
    private float up(int c) { return raised(c) ? Math.max(0, Math.min(1, (age() - 0.5f - 0.35f * c) / 0.3f)) : 0; }

    private boolean shown() { return age() > 0.8f + 0.35f * 9; }

    // ------------------------------------------------------------------------------------------------ drawing
    private float scale() { return Math.min(width / (float) W, height / (float) H); }

    private void text(GuiGraphics g, Font f, String s, float cx, float y, float size, int rgb, int room) {
        float k = Math.min(size, room / (float) Math.max(1, f.width(s)));
        g.pose().pushPose();
        g.pose().translate(cx - f.width(s) * k / 2, y, 0);
        g.pose().scale(k, k, 1);
        g.drawString(f, s, 0, 0, 0xFF000000 | rgb, false);
        g.pose().popPose();
    }

    private static void box(GuiGraphics g, float x, float y, float w, float h, int rgb) { g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), 0xFF000000 | rgb); }

    /** An open hand on an arm, {@code lift} from 0 to 1. */
    private static void hand(GuiGraphics g, int cx, int base, float lift, int sleeve) {
        g.pose().pushPose();
        g.pose().translate(cx, base - 30 * lift, 0);
        g.pose().scale(0.8f, 0.8f, 1);
        box(g, -4, 18, 9, 18, sleeve);
        box(g, -5, 17, 11, 3, BRASS);
        box(g, -5, 8, 10, 9, 0xE8B98C);
        for (int i = 0; i < 4; i++) box(g, -5 + i * 2.6f, 8 - FINGERS[i] * 0.7f, 2, FINGERS[i] * 0.7f, 0xE8B98C);
        box(g, 5, 9, 3, 2, 0xE8B98C);
        box(g, 7, 6, 2, 4, 0xE8B98C);
        g.pose().popPose();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        float k = scale();
        double ux = (mx - (width - W * k) / 2) / k, uy = (my - (height - H * k) / 2) / k;
        Font f = SealFont.of(font, minecraft.getWindow().getGuiScale() * k);
        g.pose().pushPose();
        g.pose().translate((width - W * k) / 2, (height - H * k) / 2, 0);
        g.pose().scale(k, k, 1);
        SealKit.plate(g, 8, 6, W - 16, H - 12, 12, PAGE, BRASS, 1f);
        SealKit.plate(g, 11, 9, W - 22, H - 18, 10, PAGE, SOFT, 1f);
        for (int c = 0; c < 9; c++) captain(g, f, c, over(c, ux, uy));
        int hands = Integer.bitCount(result.hands());
        if (shown()) text(g, f, hands == 0 ? "No captain raises a hand" : hands == 1 ? "One hand goes up" : hands + " hands go up", W / 2f, 15, 1.3f, hands == 0 ? RED : INK, W - 60);
        scores(g, f);
        right(g, f, ux, uy);
        g.pose().popPose();
    }

    private void captain(GuiGraphics g, Font f, int c, boolean hover) {
        SquadStyle s = SquadStyle.values()[c];
        int x = LEFT + c * COL, mid = x + COL / 2;
        boolean on = raised(c) && up(c) > 0;
        if (on) hand(g, mid, TOP + 4, up(c), s.color);
        int edge = pick == c ? GREEN : on ? BRASS : SOFT;
        box(g, x + 3, TOP, COL - 6, BANNER, edge);
        box(g, x + 4, TOP + 1, COL - 8, BANNER - 2, s.color);
        if (hover || pick == c) box(g, x + 4, TOP + 1, COL - 8, 2, SealKit.HI);
        for (int i = 0; i < 10; i++) box(g, x + 4 + i, TOP + BANNER - 1, COL - 8 - 2 * i, 1, s.color);                 // the point of the banner
        RenderSystem.enableBlend();
        g.blit(faces[c], mid - 14, TOP + 10, 28, 28, 8, 8, 8, 8, 64, 64);
        g.pose().pushPose();
        g.pose().translate(mid, TOP + 24, 0);
        g.pose().scale(1.1f, 1.1f, 1);
        g.blit(faces[c], -14, -14, 28, 28, 40, 8, 8, 8, 64, 64);
        g.pose().popPose();
        box(g, x + 4, TOP + 44, COL - 8, 34, PAGE);
        String[] name = ExamRules.CAPTAINS.get(c).name().split(" ", 2);
        text(g, f, name[0], mid, TOP + 47, 0.75f, INK, COL - 11);
        text(g, f, name.length > 1 ? name[1] : "", mid, TOP + 55, 0.75f, INK, COL - 11);
        text(g, f, !raised(c) && shown() ? "no hand" : on ? "raised" : "...", mid, TOP + 67, 0.7f, on ? GREEN : SOFT, COL - 11);
    }

    private void scores(GuiGraphics g, Font f) {
        int y = 164;
        for (ExamRules.Test t : ExamRules.Test.values()) {
            int percent = result.scores().get(t.ordinal());
            g.pose().pushPose();
            g.pose().translate(24, y, 0);
            g.pose().scale(0.85f, 0.85f, 1);
            g.drawString(f, t.title, 0, 0, 0xFF000000 | INK, false);
            g.pose().popPose();
            box(g, 118, y + 1, 72, 5, 0xCBB98C);
            box(g, 118, y + 1, 72 * percent / 100f, 5, percent >= 50 ? GREEN : BRASS);
            text(g, f, Math.round(t.max * percent / 100f) + " of " + t.max, 212, y, 0.85f, INK, 40);
            y += 13;
        }
        box(g, 24, y + 1, 208, 1, BRASS);
        text(g, f, result.scores().get(ExamRules.Test.values().length) + " of 100 points" + (result.stars() > 0 ? "     +" + result.stars() + (result.stars() == 1 ? " star" : " stars") : ""), 128, y + 6, 1f, INK, 200);
    }

    private void right(GuiGraphics g, Font f, double ux, double uy) {
        String head = pick < 0 ? result.hands() == 0 ? "Not this time" : "Whose hand do you take?" : SquadStyle.values()[pick].display;
        String body = pick < 0 ? result.hands() == 0 ? "Come back when you have trained. Your points show where." : "Click a captain who raised a hand. You can also choose later: /multiverse exam choose."
                : "\"" + ExamRules.CAPTAINS.get(pick).line() + "\"  " + ExamTexts.gift(pick);
        text(g, f, head, 352, 163, 1.1f, INK, 200);
        g.pose().pushPose();
        g.pose().translate(250, 177, 0);
        g.pose().scale(0.85f, 0.85f, 1);
        List<FormattedCharSequence> lines = f.split(Component.literal(body), 240);
        for (int i = 0; i < Math.min(5, lines.size()); i++) g.drawString(f, lines.get(i), 0, i * 10, 0xFF000000 | INK, false);
        g.pose().popPose();
        button(g, f, 268, pick < 0 ? "Close" : "Later", ux, uy, SOFT);
        if (pick >= 0) button(g, f, 360, "Join", ux, uy, GREEN);
    }

    private void button(GuiGraphics g, Font f, int x, String word, double ux, double uy, int rgb) {
        SealKit.plate(g, x, 232, 76, 18, 5, on(x, ux, uy) ? 0xF6ECCB : 0xD8C48E, rgb, 1f);
        text(g, f, word, x + 38, 237, 1f, INK, 66);
    }

    private static boolean on(int x, double ux, double uy) { return ux >= x && ux < x + 76 && uy >= 232 && uy < 250; }

    private static boolean over(int c, double ux, double uy) { return ux >= LEFT + c * COL + 3 && ux < LEFT + (c + 1) * COL - 3 && uy >= TOP - 28 && uy < TOP + BANNER + 10; }

    // ------------------------------------------------------------------------------------------------ keys and mouse
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (skip()) return true;
        float k = scale();
        double ux = (x - (width - W * k) / 2) / k, uy = (y - (height - H * k) / 2) / k;
        if (on(268, ux, uy)) onClose();
        else if (pick >= 0 && on(360, ux, uy)) join();
        else for (int c = 0; c < 9; c++) if (raised(c) && over(c, ux, uy)) pick = c;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key != 256 && skip()) return true;
        if ((key == 262 || key == 263) && result.hands() != 0) {                          // right, left: the next raised hand
            do pick = Math.floorMod(pick + (key == 262 ? 1 : pick < 0 ? 0 : -1), 9); while (!raised(pick));
            return true;
        }
        if (key == 257 && pick >= 0) { join(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private boolean skip() {
        if (shown()) return false;
        opened = Util.getMillis() - 10_000;
        return true;
    }

    private void join() {
        PacketDistributor.sendToServer(new ExamNet.Choose(pick));
        onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}
