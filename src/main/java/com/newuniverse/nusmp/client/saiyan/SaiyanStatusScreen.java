package com.newuniverse.nusmp.client.saiyan;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.saiyan.SaiyanNet;
import com.newuniverse.nusmp.saiyan.SaiyanTree;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Why: the Saiyan readout as a menu you open with the Saiyan Prodigy: a scouter's view (painted gi frame, the Saiyan's own model, a dragon ball for the tier). Draws only; every number is the server's. */
final class SaiyanStatusScreen extends Screen {
    private static final int W = 320, H = 190, ORANGE = 0xFFFFA040, LENS = 0xFF7CF08A, DIM = 0xFF4E9A66, TEXT = 0xFFE6FFE9;
    private static final ResourceLocation FRAME = art("status_frame"), BALLS = art("status_balls");
    private final SaiyanNet.Status status;

    private static ResourceLocation art(String name) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/saiyan/" + name + ".png"); }

    SaiyanStatusScreen(SaiyanNet.Status status) {
        super(Component.literal("Saiyan status"));
        this.status = status;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        RenderSystem.enableBlend();
        g.blit(FRAME, x, y, W, H, 0f, 0f, 640, 380, 640, 380);
        long t = System.currentTimeMillis();
        int scan = y + 34 + (int) (t / 24 % (H - 50));                      // the scouter's sweep
        g.fill(x + 12, scan, x + W - 12, scan + 1, 0x4060FF80);
        g.fill(x + 12, scan - 3, x + W - 12, scan, 0x1460FF80);
        if (minecraft != null && minecraft.player != null)                  // the Saiyan itself, with its tail and hair
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 14, y + 36, x + 102, y + H - 14, 55, 0.0625f, mouseX, mouseY, minecraft.player);
        RenderSystem.enableBlend();
        SaiyanTree.Node node = SaiyanTree.of(status.step());
        SaiyanClient.Lines l = SaiyanClient.current();
        SaiyanNet.Sync s = SaiyanClient.latest();
        int tier = node == null ? 1 : Math.max(1, Math.min(5, node.tier())), bob = (int) Math.round(Math.sin(t / 420.0) * 1.5);
        g.blit(BALLS, x + 12, y + 6 + bob, 34, 34, (tier - 1) * 64f, 0f, 64, 64, 320, 64);      // the dragon ball shows the step's tier
        g.drawString(font, node == null ? "Saiyan" : node.name(), x + 54, y + 20, LENS, true);
        if (l != null) g.drawString(font, l.power(), x + W - 42 - font.width(l.power()), y + 20, TEXT, false);
        int left = x + 112, cy = y + 40;
        if (l != null && s != null) {
            cy = bar(g, l.ki(), s.kiMax() <= 0f ? 0f : s.ki() / s.kiMax(), 0xFF38C8F0, left, cy);
            cy = bar(g, l.stamina(), s.staminaMax() <= 0f ? 0f : s.stamina() / s.staminaMax(), 0xFF5AD85A, left, cy);
            if (!l.awaken().isEmpty()) cy = bar(g, l.awaken(), s.meditate() / 100f, 0xFFB478F0, left, cy);
            for (int i = 0; i < l.extra().size() && i < 3; i++, cy += 10) g.drawString(font, font.plainSubstrByWidth(l.extra().get(i), W - 124), left, cy, l.extraReady().get(i) ? TEXT : DIM, false);
        }
        cy += 4;
        g.drawString(font, status.lines().isEmpty() ? "No further step" : "Next step (evolve in the Tensura menu)", left, cy, ORANGE, false);
        for (String line : status.lines()) {
            for (var part : font.split(Component.literal(line), W - 124)) {
                cy += 10;
                if (cy > y + H - 20) return;
                g.drawString(font, part, left, cy, line.startsWith(" ") ? LENS : TEXT, false);
            }
        }
    }

    private int bar(GuiGraphics g, String label, float part, int colour, int x, int y) {
        g.drawString(font, label, x, y, TEXT, false);
        g.fill(x, y + 10, x + W - 124, y + 14, 0xFF12261A);
        g.fill(x, y + 10, x + (int) ((W - 124) * Math.max(0f, Math.min(1f, part))), y + 14, colour);
        return y + 18;
    }
}
