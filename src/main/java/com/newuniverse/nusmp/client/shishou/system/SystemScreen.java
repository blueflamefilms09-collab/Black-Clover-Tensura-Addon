package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemRules;
import com.newuniverse.nusmp.shishou.system.SystemState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Why: the System screen, the owner's "3D pop-up": a blue-glass window that tilts toward the mouse, with a slowly turning rune ring behind it, cards that float in front of it (parallax) and a soft shadow under each.
 * Six pages: Status, Skills, Evolution (buy), Consolidation (scrap, System Lady only), Library, Announcements. It only draws and asks: every buy and scrap is a packet the server checks. Draw cost: a few dozen fills
 * and blits a frame, no allocation beyond the text strings.
 */
public class SystemScreen extends Screen {
    private static final ResourceLocation RING = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/rune_ring.png");
    private static final ResourceLocation WOLF = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/wolf.png");
    private static final ResourceLocation ANGEL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/system/angel.png");
    private static final String[] TABS = {"Status", "Skills", "Evolution", "Consolidation", "Library", "Announcements"};
    private static final int W = 340, H = 214, INK = 0xFF0B1430, CYAN = 0x5ACEEA, GOLD = 0xEFE589;

    private SystemNet.View v;
    private int page;
    private long born = System.currentTimeMillis();
    private int hoverNode = -1;

    public SystemScreen(SystemNet.View v) {
        super(Component.literal("System"));
        this.v = v;
        this.page = Math.max(0, Math.min(5, v.page()));
    }

    public void update(SystemNet.View nv) { v = nv; }

    @Override public boolean isPauseScreen() { return false; }

    private static int argb(int rgb, float a) { return (Math.max(0, Math.min(255, (int) (a * 255))) << 24) | (rgb & 0xFFFFFF); }

    private float t() { return (System.currentTimeMillis() - born) / 50f; }

    /** No vanilla blur: the window draws its own dim backdrop in render (ScreenBlurGuardTest). */
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        float tt = t();
        int cx = width / 2, cy = height / 2;
        float dx = Math.max(-1f, Math.min(1f, (mx - cx) / (float) (W / 2))), dy = Math.max(-1f, Math.min(1f, (my - cy) / (float) (H / 2)));
        float open = Math.min(1f, tt / 6f);                                        // the window unfolds in 6 ticks
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // the rune ring behind: turns slowly, shifts against the mouse (far layer)
        g.pose().pushPose();
        g.pose().translate(cx - dx * 10, cy - dy * 8, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(tt * 0.35f));
        g.setColor(1f, 1f, 1f, 0.55f * open);
        g.blit(RING, -150, -150, 300, 300, 0, 0, 256, 256, 256, 256);
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();
        // the window: tilts toward the mouse (a squash in the orthographic GUI reads as a tilt), scales in
        g.pose().pushPose();
        g.pose().translate(cx, cy, 10);
        g.pose().scale(open * (1f - 0.02f * Math.abs(dx)), open * (1f - 0.02f * Math.abs(dy)), 1f);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(dx * 0.6f));
        int x = -W / 2, y = -H / 2;
        g.fill(x + 6, y + 8, x + W + 6, y + H + 8, argb(0x000000, 0.45f));            // the drop shadow
        g.fillGradient(x, y, x + W, y + H, argb(0x10204A, 0.96f), argb(0x070D22, 0.97f));
        g.renderOutline(x, y, W, H, argb(CYAN, 0.9f));
        g.renderOutline(x - 2, y - 2, W + 4, H + 4, argb(CYAN, 0.18f + 0.1f * (float) Math.sin(tt * 0.12)));
        g.fill(x + 2, y + 2, x + W - 2, y + 4, argb(GOLD, 0.8f));
        g.drawString(font, "SHINSO SYSTEM" + (v.stage() >= SystemState.STAGE_LADY ? "  -  THE SYSTEM LADY" : ""), x + 10, y + 9, 0xFF000000 | CYAN, true);
        g.drawString(font, "Rank " + v.rank() + "   Evolution points " + v.points(), x + W - 10 - font.width("Rank " + v.rank() + "   Evolution points " + v.points()), y + 9, 0xFF000000 | GOLD, true);
        // tabs
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 8 + i * 54, ty = y + 24;
            boolean on = i == page;
            g.fill(tx, ty, tx + 52, ty + 14, argb(on ? CYAN : 0x1A2A55, on ? 0.35f : 0.8f));
            g.renderOutline(tx, ty, 52, 14, argb(CYAN, on ? 0.9f : 0.3f));
            String label = i == 3 ? "Consol." : i == 5 ? "Log" : TABS[i];
            g.drawString(font, label, tx + 26 - font.width(label) / 2, ty + 3, on ? 0xFFFFFFFF : 0xFF9FB8D8, false);
        }
        hoverNode = -1;
        int px = x + 10, py = y + 46;
        switch (page) {
            case 0 -> status(g, px, py);
            case 1 -> skills(g, px, py, mx - cx, my - cy, false);
            case 2 -> skills(g, px, py, mx - cx, my - cy, true);
            case 3 -> consolidation(g, px, py, mx - cx, my - cy);
            case 4 -> library(g, px, py);
            default -> log(g, px, py);
        }
        // the floating cards sit in front (parallax): the wolf sigil and, once she is here, the angel
        g.pose().pushPose();
        g.pose().translate(dx * 6, dy * 5, 30);
        g.setColor(1f, 1f, 1f, 0.9f);
        g.blit(WOLF, x + W - 44, y + H - 44, 34, 34, 0, 0, 32, 32, 32, 32);
        if (v.stage() >= SystemState.STAGE_LADY) {
            g.setColor(1f, 1f, 1f, 0.28f);
            g.blit(ANGEL, x + W - 112, y + 40, 96, 120, 0, 0, 160, 200, 160, 200);
        }
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();
        g.pose().popPose();
        g.setColor(1f, 1f, 1f, 1f);
        super.render(g, mx, my, partial);
    }

    private void bar(GuiGraphics g, int x, int y, int w, float frac, int rgb, String label) {
        g.fill(x, y, x + w, y + 8, argb(0x000000, 0.6f));
        g.fill(x, y, x + (int) (w * Math.max(0f, Math.min(1f, frac))), y + 8, argb(rgb, 0.85f));
        g.renderOutline(x, y, w, 8, argb(CYAN, 0.5f));
        g.drawString(font, label, x + 4, y, 0xFFFFFFFF, true);
    }

    private void status(GuiGraphics g, int x, int y) {
        g.drawString(font, "Name: Shishou (Teacher)    Race: Intelligence Weapon", x, y, 0xFFE8F4FF, false);
        long span = Math.max(1L, v.nextStone() - SystemRules.stoneFor(Math.max(SystemRules.BASE_RANK, v.rank())));
        float into = (v.stone() - SystemRules.stoneFor(Math.max(SystemRules.BASE_RANK, v.rank()))) / (float) span;
        g.drawString(font, "Self-Evolution", x, y + 16, 0xFF000000 | GOLD, false);
        bar(g, x, y + 28, 190, into, 0xEFE589, "Magic stone value " + v.stone() + " / " + v.nextStone());
        g.drawString(font, "Mana", x, y + 46, 0xFF9FD8FF, false);
        bar(g, x, y + 58, 190, v.maxMana() <= 0 ? 0 : v.mana() / (float) v.maxMana(), 0x4DA6FF, v.mana() + " / " + v.maxMana() + "   (sword level " + v.level() + ")");
        g.drawString(font, "Durability", x, y + 76, 0xFFFFE0A0, false);
        bar(g, x, y + 88, 190, v.durability() / (float) Math.max(1, v.durabilityMax()), 0xE8B04A, v.durability() + " / " + v.durabilityMax());
        g.drawString(font, v.releaseSecs() > 0 ? "Potential Release: active (" + v.releaseSecs() + " s)" : "Potential Release: ready when the sword has the mana and durability", x, y + 108, v.releaseSecs() > 0 ? 0xFFFFE9A8 : 0xFF8FA5C4, false);
        if (v.stage() >= SystemState.STAGE_LADY) g.drawString(font, v.authoritySecs() > 0 ? "Authority: " + v.authoritySecs() + " s left" : "Authority Transfer: ready (once a day)", x, y + 122, 0xFFFFFFFF, false);
        else g.drawString(font, "She sleeps in the sword. Use Potential Release at a quarter of your health.", x, y + 122, 0xFF8FA5C4, false);
        g.drawString(font, "Authority" + (v.authLocked() ? " (locked until 10,000)" : ""), x + 210, y + 16, 0xFFFFF4C2, false);          // 6.25.0: her own resource
        bar(g, x + 210, y + 28, 150, v.authority() / (float) AuthorityRules.MAX, 0xFFF4C2, v.authority() + " / " + AuthorityRules.MAX);
        g.drawString(font, "Skills owned: " + Long.bitCount(v.owned()) + " / " + SystemRules.Node.values().length, x, y + 140, 0xFFB8D0F0, false);
    }

    private void skills(GuiGraphics g, int x, int y, int mx, int my, boolean buy) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        int col = 0, row = 0;
        for (int i = 0; i < ns.length; i++) {
            SystemRules.Node n = ns[i];
            boolean own = (v.owned() & n.bit()) != 0L;
            int bx = x + col * 160, by = y + row * 32;
            int cxl = -W / 2 + 10, cyl = -H / 2 + 46;
            boolean hot = mx >= bx && mx < bx + 152 && my >= by && my < by + 28;
            if (hot) hoverNode = i;
            g.fill(bx + 2, by + 3, bx + 154, by + 31, argb(0x000000, 0.4f));                 // each card has its own shadow
            g.fill(bx, by, bx + 152, by + 28, argb(own ? 0x1E4A5A : 0x14224A, hot ? 0.95f : 0.8f));
            g.renderOutline(bx, by, 152, 28, argb(own ? 0x5ACEEA : hot ? GOLD : 0x3A5A9A, 0.85f));
            g.drawString(font, n.english, bx + 4, by + 3, own ? 0xFF9FF0C8 : 0xFFFFFFFF, false);
            g.drawString(font, n.japanese, bx + 4, by + 15, 0xFF7F95B8, false);
            String tag = own ? "owned" : (buy ? n.cost + " pts" : "locked");
            g.drawString(font, tag, bx + 148 - font.width(tag), by + 3, own ? 0xFF9FF0C8 : 0xFFFFE0A0, false);
            if (++col == 2) { col = 0; row++; }
        }
        if (hoverNode >= 0) g.drawString(font, ns[hoverNode].blurb, x, y + 5 * 32 + 6, 0xFFB8D0F0, false);
        if (buy) g.drawString(font, v.spFailed() ? "Complex Doppelganger SP: the first try failed, the retry will work." : "Click a skill to buy it with Evolution points.", x, y + 5 * 32 + 20, 0xFF8FA5C4, false);
    }

    private void consolidation(GuiGraphics g, int x, int y, int mx, int my) {
        if (v.stage() < SystemState.STAGE_LADY) {
            g.drawString(font, "Locked. The System Lady's Consolidation scraps unused skills for Evolution points.", x, y, 0xFF8FA5C4, false);
            return;
        }
        g.drawString(font, "Click an owned skill to scrap it for half its points.", x, y, 0xFFB8D0F0, false);
        skills(g, x, y + 14, mx, my - 0, false);
    }

    private void library(GuiGraphics g, int x, int y) {
        boolean has = (v.owned() & SystemRules.Node.HEAVENSIGHT.bit()) != 0L;
        g.drawString(font, has ? "Library: Heavensight is open. Look at a creature with the sword in hand to read it." : "Library: closed. Buy Heavensight (6 points) to open it.", x, y, has ? 0xFF9FF0C8 : 0xFF8FA5C4, false);
        g.drawString(font, "She stands inside the Sanctuary and reads everything that is written about what you see.", x, y + 16, 0xFF7F95B8, false);
    }

    private void log(GuiGraphics g, int x, int y) {
        List<String> l = v.log();
        if (l.isEmpty()) g.drawString(font, "Nothing announced yet.", x, y, 0xFF8FA5C4, false);
        for (int i = 0; i < l.size(); i++) g.drawString(font, font.plainSubstrByWidth(l.get(i), W - 24), x, y + i * 12, i == 0 ? 0xFFFFFFFF : 0xFF9FB8D8, false);
    }

    @Override
    public boolean mouseClicked(double mxD, double myD, int button) {
        int cx = width / 2, cy = height / 2;
        double lx = mxD - cx, ly = myD - cy;
        int x = -W / 2, y = -H / 2;
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 8 + i * 54, ty = y + 24;
            if (lx >= tx && lx < tx + 52 && ly >= ty && ly < ty + 14) { page = i; PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_REFRESH, i)); return true; }
        }
        if (hoverNode >= 0 && (page == 2 || page == 3)) {
            PacketDistributor.sendToServer(new SystemNet.Req(page == 2 ? SystemNet.KIND_BUY : SystemNet.KIND_SCRAP, hoverNode));
            return true;
        }
        return super.mouseClicked(mxD, myD, button);
    }
}
