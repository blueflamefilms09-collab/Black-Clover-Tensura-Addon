package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.skill.NewOrderSkill;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Every seal is taken: which rule goes? One plate for each standing rule that would make room, with what it gives; click it or press its number. The drop itself is an ordinary {@link OrderNet.Pick}. */
final class OrderDropScreen extends Screen {
    private static final int WIDE = 118, TALL = 108, GAP = 10;

    private final Rule wanted;
    private final ManasSkillInstance skill = OrderClient.skill();
    private final boolean themis = skill != null && skill.getSkill() instanceof NewOrderSkill n && n.isThemis();
    private final double mastery = skill == null ? 0 : Mth.clamp(skill.getMastery() / (double) Math.max(1, skill.getMaxMastery()), 0, 1);

    OrderDropScreen(Rule wanted) {
        super(Component.translatableWithFallback("anime_multiverse.neworder.which", "Which rule would you like to drop?"));
        this.wanted = wanted;
    }

    @Override public boolean isPauseScreen() { return false; }

    /** The seals that would make room, right now: one that ran out while you were choosing is no longer here. */
    private List<Integer> seals() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < OrderNet.Seals.COUNT; i++) if (OrderClient.seal(i).rule() >= 0 && OrderRules.frees(wanted, i)) out.add(i);
        return out;
    }

    private int left(int n) { return width / 2 - (n * WIDE + (n - 1) * GAP) / 2; }
    private int top() { return Math.max(44, height / 2 - TALL / 2); }

    private int over(double mx, double my, int n) {
        for (int k = 0; k < n; k++) { int x = left(n) + k * (WIDE + GAP); if (mx >= x && mx < x + WIDE && my >= top() && my < top() + TALL) return k; }
        return -1;
    }

    @Override public void tick() { if (skill == null || seals().isEmpty()) onClose(); }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        if (minecraft == null || minecraft.player == null) return;
        float time = minecraft.player.tickCount + minecraft.getTimer().getGameTimeDeltaPartialTick(true), dial = Math.min(height * 0.95f, width * 0.7f);
        g.pose().pushPose();
        g.pose().translate(width / 2f - dial / 2f, height / 2f - dial / 2f, 0);
        g.pose().scale(dial / OrderWheelScreen.DIAL_SIZE, dial / OrderWheelScreen.DIAL_SIZE, 1f);
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, 0.45f);
        g.blit(OrderWheelScreen.DIAL, 0, 0, 0, (int) (time / 4f) % OrderWheelScreen.DIAL_FRAMES * OrderWheelScreen.DIAL_SIZE, OrderWheelScreen.DIAL_SIZE, OrderWheelScreen.DIAL_SIZE, OrderWheelScreen.DIAL_SIZE, OrderWheelScreen.DIAL_SIZE * OrderWheelScreen.DIAL_FRAMES);
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();

        OrderWheelScreen.text(font, g, title, width / 2f, top() - 32, width * 0.9f, 0xFFFFC74A);
        OrderWheelScreen.text(font, g, Component.translatableWithFallback("anime_multiverse.neworder.room_for", "to make room for %s", OrderWheelScreen.name(wanted)), width / 2f, top() - 18, width * 0.9f, OrderClient.colour(wanted));
        List<Integer> seals = seals();
        int over = over(mouseX, mouseY, seals.size());
        for (int k = 0; k < seals.size(); k++) {
            int i = seals.get(k), x = left(seals.size()) + k * (WIDE + GAP), y = top() - (k == over ? 3 : 0);
            OrderNet.Seal s = OrderClient.seal(i);
            Rule r = OrderRules.rule(s.rule());
            OrderWheelScreen.plate(g, x, y, WIDE, TALL, OrderClient.colour(r));
            OrderClient.slot(g, i, x + WIDE / 2f, y + 32, k == over ? 40 : 36, time);
            OrderWheelScreen.text(font, g, Component.literal((k + 1) + "  ").append(OrderClient.label(i)), x + WIDE / 2f, y + 60, WIDE - 14, OrderClient.colour(r));
            int row = 0;
            for (FormattedCharSequence line : font.split(OrderText.gives(r, OrderRules.shapes(r).length == 0 ? 0 : Math.floorMod(s.shape(), OrderRules.shapes(r).length), themis, mastery), (int) ((WIDE - 16) / 0.75f))) {
                if (row > 3) break;
                g.pose().pushPose();
                g.pose().translate(x + WIDE / 2f, y + 72 + row++ * 8, 0);
                g.pose().scale(0.75f, 0.75f, 1f);
                g.drawCenteredString(font, line, 0, 0, 0xFFDDE2F2);
                g.pose().popPose();
            }
        }
        OrderWheelScreen.text(font, g, Component.translatableWithFallback("anime_multiverse.neworder.drop_help", "Click a rule or press its number to drop it. Esc keeps them all."), width / 2f, top() + TALL + 12, width * 0.9f, 0xFFDDE2F2);
    }

    private boolean drop(int k) {
        List<Integer> seals = seals();
        if (k < 0 || k >= seals.size()) return false;
        PacketDistributor.sendToServer(new OrderNet.Pick(OrderClient.seal(seals.get(k)).rule(), true));
        onClose();
        return true;
    }

    @Override public boolean mouseClicked(double mx, double my, int button) { return drop(over(mx, my, seals().size())) || super.mouseClicked(mx, my, button); }

    @Override public boolean keyPressed(int key, int scan, int mods) { return drop(key - org.lwjgl.glfw.GLFW.GLFW_KEY_1) || super.keyPressed(key, scan, mods); }
}
