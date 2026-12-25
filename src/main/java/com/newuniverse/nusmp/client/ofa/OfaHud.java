package com.newuniverse.nusmp.client.ofa;

import com.newuniverse.nusmp.client.ui.move.GuiMove;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** The small display in play (approved mock-up 10_small_display): the chosen part, the power, then the four Fa Jin blocks or the gear and its clock. Movable with the GUI move screen. */
final class OfaHud {
    private OfaHud() {}

    static void draw(GuiGraphics g) {
        var mc = Minecraft.getInstance();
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
