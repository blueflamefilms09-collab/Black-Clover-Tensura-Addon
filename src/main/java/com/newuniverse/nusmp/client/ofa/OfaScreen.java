package com.newuniverse.nusmp.client.ofa;

import com.newuniverse.nusmp.skill.ofa.OfaNet;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The One For All screen, made like the hero costume (the owner's approved mock-up 10_screen): a yellow scarf on top, dark green cloth, a red belt with a buckle over the power bar.
 * The seven quirks are plates in their holder's colour; the chosen one feeds the player in the middle. It only draws and asks: every rule is the server's. 424 x 240, scaled down to fit.
 */
public final class OfaScreen extends Screen {
    static final String[] NAMES = {"Smash", "Blackwhip", "Float", "Danger Sense", "Smokescreen", "Fa Jin", "Gearshift"};
    static final String[] ICONS = {"smash", "blackwhip", "float", "danger_sense", "smokescreen", "fa_jin", "gearshift"};
    static final int[] COLOUR = {0xFFF0F4F0, 0xFFFF9636, 0xFFFF96CD, 0xFF70E878, 0xFFBA7CFF, 0xFFFF544A, 0xFF54A0FF};
    private static final int[] OPENS = {0, 10, 25, 40, 55, 70, 90};
    private static final String[] FROM = {"Your own strength", "From the 5th holder", "From the 7th holder", "From the 4th holder", "From the 6th holder", "From the 3rd holder", "From the 2nd holder"};
    private static final String[][] USES = {
            {"Tap: next move of the chain", "Hold: Air Force", "Sneak: spinning kick"}, {"Tap: pull, grapple or save", "Hold: whip the foes", "Sneak: hold one foe still"},
            {"Tap: hover on or off", "Hold: dash"}, {"Sneak: on or off", "Warns, and dodges 3 hits"}, {"Tap: smoke cloud", "Hold: Full Blast", "Sneak: send it ahead"},
            {"Crouch again and again: fill", "Tap: spend 25%, burst", "Hold: all into next Smash"}, {"Tap: gear up. Sneak: down", "Hold: catch, slow or lend", "Hold near foes: feint"}};

    private static final int W = 424, H = 240;
    private int shown = -1;
    private float fit = 1;
    private int left, top;

    public OfaScreen() { super(Component.literal("One For All")); }

    static ResourceLocation icon(String name) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/ofa/" + name + ".png"); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        ManasSkillInstance inst = OfaClient.skill();
        if (inst == null || minecraft == null || minecraft.player == null) { onClose(); return; }
        super.renderBackground(g, mouseX, mouseY, partial);
        fit = Math.min(1f, Math.min(width / (float) W, height / (float) H));
        left = (int) ((width - W * fit) / 2);
        top = (int) ((height - H * fit) / 2);
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(fit, fit, 1);
        boolean evolved = OfaClient.evolved(inst);
        int mastery = OfaClient.mastery(inst), open = OfaRules.parts(evolved ? 1.0 : mastery / 100.0);
        if (shown < 0) shown = Math.min(open - 1, inst.getOrCreateTag().getInt("OfaPart"));
        // cloth
        g.fill(0, 0, W, H, 0xFF0F2622);
        for (int x = 0; x < W; x += 6) g.fill(x, 0, x + 1, H, 0x18000000);
        g.renderOutline(0, 0, W, H, 0xFF2C6256);
        // scarf
        g.fill(0, 0, W, 15, 0xFFC9941F);
        g.fill(0, 12, W, 15, 0xFF8F6714);
        g.blit(icon("one_for_all"), 3, 1, 12, 12, 0, 0, 32, 32, 32, 32);
        g.drawString(font, evolved ? "One For All: Plus Ultra" : "One For All", 19, 3, 0xFFFFFFFF, true);
        g.drawString(font, evolved ? "God-class Ultimate" : "Unique Skill", evolved ? 152 : 92, 3, 0xFFFFF0B0, true);
        g.drawString(font, "Mastery " + mastery + "%", W - 150, 3, 0xFFFFFFFF, true);
        g.fill(W - 70, 5, W - 8, 10, 0xFF3A2A08);
        g.fill(W - 70, 5, W - 70 + 62 * mastery / 100, 10, 0xFFFFE070);
        if (!evolved) for (int i = 1; i < 7; i++) g.fill(W - 70 + 62 * OPENS[i] / 100, 5, W - 69 + 62 * OPENS[i] / 100, 10, COLOUR[i]);
        // the plates and the line of light to the body
        for (int i = 0; i < 7; i++) {
            int y = 20 + i * 22;
            boolean on = i < open, sel = i == shown;
            g.fill(6, y, 112, y + 19, sel ? 0xFF2A554A : 0xFF132F2A);
            g.renderOutline(6, y, 106, 19, on ? COLOUR[i] : 0xFF33463F);
            g.fill(6, y, 9, y + 19, on ? COLOUR[i] : 0xFF33463F);
            if (on) g.blit(icon(ICONS[i]), 12, y + 2, 15, 15, 0, 0, 32, 32, 32, 32);
            g.drawString(font, NAMES[i], 31, on ? y + 6 : y + 2, on ? COLOUR[i] : 0xFF5C746E, false);
            if (!on) g.drawString(font, "Opens at " + OPENS[i] + "%", 31, y + 11, 0xFF5C746E, false);
            if (on) {
                int c = sel ? COLOUR[i] : (COLOUR[i] & 0xFFFFFF) | 0x50000000;
                int ty = 62 + i * 11;
                g.hLine(112, 128, y + 9, c);
                g.vLine(128, Math.min(y + 9, ty), Math.max(y + 9, ty), c);
                g.hLine(128, sel ? 162 : 144, ty, c);
            }
        }
        // the player, in screen pixels: its clip box does not follow the pose, so the pose is put aside for it
        g.pose().popPose();
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, (int) (left + 145 * fit), (int) (top + 20 * fit), (int) (228 * fit), (int) (172 * fit), (int) (56 * fit), 0.0625f, left + 186 * fit, top + 80 * fit, minecraft.player);
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(fit, fit, 1);
        // the chosen part
        int i = Math.max(0, shown), c = COLOUR[i];
        g.fill(232, 20, 418, 172, 0xFF132F2A);
        g.fill(232, 20, 418, 22, c);
        g.blit(icon(ICONS[i]), 238, 27, 24, 24, 0, 0, 32, 32, 32, 32);
        g.drawString(font, NAMES[i], 268, 28, 0xFFFFFFFF, true);
        g.drawString(font, FROM[i], 268, 40, c, false);
        if (i < open) {
            for (int n = 0; n < USES[i].length; n++) g.drawString(font, USES[i][n], 238, 58 + n * 12, 0xFFE6F0EC, false);
            if (evolved && i == 1) g.drawString(font, "Sneak + hold: Deku Overlay", 238, 98, 0xFFFFCD54, false);
            if (evolved && i == 6) g.drawString(font, "Sneak + hold, Fa Jin full:", 238, 98, 0xFFFFCD54, false);
            if (evolved && i == 6) g.drawString(font, "Overdrive", 238, 109, 0xFFFFCD54, false);
        } else {
            g.drawString(font, "This power still sleeps.", 238, 60, 0xFF96B0A8, false);
            g.drawString(font, "Opens at " + OPENS[i] + "% mastery", 238, 74, 0xFFFFCD54, false);
            g.drawString(font, "You have " + mastery + "%", 238, 86, 0xFFE6F0EC, false);
        }
        g.drawString(font, "Always on", 238, 130, 0xFF96B0A8, false);
        g.drawString(font, open > 3 ? "Brace, Hold Together" : "From 40%: Brace", 238, 142, open > 3 ? 0xFF6EE88C : 0xFF5C746E, false);
        g.drawString(font, "Toggle key: Full Cowl", 238, 158, 0xFFE6F0EC, false);
        // the belt and the power bar
        g.fill(0, 180, W, 187, 0xFF8E1F1C);
        g.fill(W / 2 - 9, 177, W / 2 + 9, 190, 0xFFC9941F);
        g.fill(W / 2 - 5, 181, W / 2 + 5, 186, 0xFF5A400C);
        int power = OfaClient.power(inst), safe = OfaClient.safe(inst);
        boolean over = power > safe;
        g.drawString(font, power + "%", 10, 198, over ? 0xFFFF5C4C : 0xFFFFFFFF, true);
        for (int n = 0; n < 20; n++) {
            int x = 48 + n * 14, v = (n + 1) * 5;
            g.fill(x, 196, x + 12, 208, v <= power ? v <= safe ? 0xFF6EE88C : v <= safe + 20 ? 0xFFFFCD54 : 0xFFFF5C4C : 0xFF1C332E);
        }
        int mark = 48 + Math.min(20, safe / 5) * 14 - 1;
        g.fill(mark, 193, mark + 2, 211, 0xFFFFFFFF);
        g.drawString(font, over ? "Over your limit: a Smash costs " + Math.round((power - safe) * (open > 3 ? 0.1f : 0.2f)) + "% of your health" : "Safe up to " + safe + "%. It costs you no health.", 48, 214, over ? 0xFFFF5C4C : 0xFF96B0A8, false);
        g.drawString(font, "Scroll: change the power", 48, 226, 0xFF5C746E, false);
        boolean master = evolved || mastery >= 100;
        g.fill(340, 214, 416, 234, master ? 0xFF2A554A : 0xFF132F2A);
        g.renderOutline(340, 214, 76, 20, master ? 0xFFFFCD54 : 0xFF33463F);
        g.drawCenteredString(font, "Pass On", 378, master ? 220 : 216, master ? 0xFFFFCD54 : 0xFF5C746E);
        if (!master) g.drawCenteredString(font, "at 100%", 378, 225, 0xFF5C746E);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        double mx = (x - left) / fit, my = (y - top) / fit;
        if (mx >= 6 && mx < 112 && my >= 20 && my < 174) { shown = Math.min(6, (int) ((my - 20) / 22)); return true; }
        ManasSkillInstance inst = OfaClient.skill();
        if (mx >= 340 && mx < 416 && my >= 214 && my < 234 && inst != null && (OfaClient.evolved(inst) || OfaClient.mastery(inst) >= 100) && minecraft != null && minecraft.player != null) {
            if (minecraft.crosshairPickEntity instanceof Player friend) minecraft.player.connection.sendCommand("ofa pass " + friend.getGameProfile().getName());
            else minecraft.player.displayClientMessage(Component.literal("Look at your friend, then open this again (or type /ofa pass <name>)."), false);
            onClose();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (dy != 0) PacketDistributor.sendToServer(new OfaNet.Power(dy > 0));
        return true;
    }
}
