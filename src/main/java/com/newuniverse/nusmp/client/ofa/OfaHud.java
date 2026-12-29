package com.newuniverse.nusmp.client.ofa;

import com.newuniverse.nusmp.client.ui.move.GuiMove;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** The small display in play (approved mock-up 10_small_display): the chosen part, the power, then the four Fa Jin blocks or the gear and its clock. Movable with the GUI move screen. */
public final class OfaHud {
    private OfaHud() {}

    private static long sensed = -10;
    private static float turn;
    private static int colour;
    /** The warning bolt, row by row: x from the middle and width, in bolt pixels. */
    private static final int[][] BOLT = {{1, 4}, {0, 4}, {-1, 4}, {-2, 4}, {-3, 7}, {0, 4}, {-1, 3}, {-2, 3}, {-3, 2}, {-3, 1}};

    /** Danger Sense warned: {@code from} is the danger's direction against where you look (0 = ahead). Kept while the server's short effect lives. */
    public static void sense(float from, int argb) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        sensed = level.getGameTime();
        turn = from;
        colour = 0xFF000000 | argb;
    }

    private static void bolt(GuiGraphics g, Minecraft mc) {
        if (mc.level == null || mc.level.getGameTime() - sensed > 1) return;
        int x = g.guiWidth() / 2 + (int) (net.minecraft.util.Mth.sin(turn) * 90), y = g.guiHeight() / 2 - (int) (net.minecraft.util.Mth.cos(turn) * 55) - 15, p = 3;
        for (int r = 0; r < BOLT.length; r++) g.fill(x + BOLT[r][0] * p - 1, y + r * p - 1, x + (BOLT[r][0] + BOLT[r][1]) * p + 1, y + (r + 1) * p + 1, 0xC0201800);
        for (int r = 0; r < BOLT.length; r++) g.fill(x + BOLT[r][0] * p, y + r * p, x + (BOLT[r][0] + BOLT[r][1]) * p, y + (r + 1) * p, colour);
    }

    static void draw(GuiGraphics g) {
        var mc = Minecraft.getInstance();
        if (!mc.options.hideGui) bolt(g, mc);
        ManasSkillInstance inst = OfaClient.skill();
        if (inst == null || mc.options.hideGui || GuiMove.hidden("ofa_hud")) return;
        var tag = inst.getOrCreateTag();
        int part = Math.max(0, Math.min(6, tag.getInt("OfaPart"))), x = 8, y = 74;                              // under the health bars, above the skill slots; never over the chat
        boolean moved = GuiMove.apply(g, "ofa_hud", x, y, 112, 28);
        g.fill(x, y, x + 112, y + 28, 0xD00F2622);
        g.renderOutline(x, y, 112, 28, 0xFF2C6256);
        g.fill(x, y, x + 3, y + 28, OfaScreen.COLOUR[part]);
        g.blit(OfaScreen.icon(OfaScreen.ICONS[part]), x + 6, y + 4, 20, 20, 0, 0, 32, 32, 32, 32);
        int power = OfaClient.power(inst);
        g.drawString(mc.font, power + "%", x + 30, y + 4, power > OfaClient.safe(inst) ? 0xFFFF5C4C : 0xFFFFFFFF, true);
        g.drawString(mc.font, OfaScreen.NAMES[part], x + 108 - mc.font.width(OfaScreen.NAMES[part]), y + 4, OfaScreen.COLOUR[part], true);
        int gear = tag.getInt("OfaGear"), charge = tag.getInt("OfaCharge");
        if (part == 6 || gear > 0) {
            String[] names = {"OFF", "LOW", "MID", "HIGH", "TOP"};
            g.drawString(mc.font, names[Math.max(0, Math.min(4, gear))], x + 30, y + 16, 0xFF54A0FF, false);
            int left = tag.getInt("OfaClock");
            if (gear > 0) g.drawString(mc.font, left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, x + 84, y + 16, 0xFFFFFFFF, false);
        } else if (part == 5 || charge > 0) {
            for (int n = 0; n < 4; n++) {
                int bx = x + 30 + n * 20, filled = Math.max(0, Math.min(2, charge - n * 2));
                g.fill(bx, y + 18, bx + 18, y + 23, 0xFF1C332E);
                g.fill(bx, y + 18, bx + 9 * filled, y + 23, charge > 8 && charge - 8 > n * 2 ? 0xFFFFCD54 : 0xFFFF544A);
            }
        }
        GuiMove.end(g, moved);
    }
}
