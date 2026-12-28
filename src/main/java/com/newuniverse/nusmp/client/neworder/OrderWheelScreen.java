package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.skill.NewOrderSkill;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** The rule wheel (the owner's approved picture): the rules stand in a ring, your seals in the golden dial in the middle. Scroll or point to turn, click to put the rule on your skill key, right click or sneak to drop it. */
final class OrderWheelScreen extends Screen {
    static final ResourceLocation DIAL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/dial.png");
    private static final ResourceLocation PILLAR = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/pillar.png");
    static final int DIAL_SIZE = 192, DIAL_FRAMES = 12;

    final ManasSkillInstance skill = OrderClient.skill();
    final boolean themis = skill != null && skill.getSkill() instanceof NewOrderSkill n && n.isThemis();
    final double mastery = skill == null ? 0 : Mth.clamp(skill.getMastery() / (double) Math.max(1, skill.getMaxMastery()), 0, 1);
    private final int count = themis ? Rule.values().length : OrderRules.NEW_ORDER_MODES;
    private int chosen;
    private float time;

    OrderWheelScreen() { super(Component.translatableWithFallback("anime_multiverse.neworder.wheel", "Rule Wheel")); }

    static Component name(Rule r) { return Component.translatableWithFallback("anime_multiverse.skill.mode.neworder." + r.id(), r.title); }

    @Override public boolean isPauseScreen() { return false; }

    private float seatX(int i) { return width / 2f + width * 0.36f * Mth.sin(Mth.TWO_PI * i / count); }
    private float seatY(int i) { return height * 0.47f - height * 0.36f * Mth.cos(Mth.TWO_PI * i / count); }
    private float seat() { return Math.min(height * 0.1f, width * 0.055f); }

    /** Everything is drawn here, over the dark back and under nothing: the game blurs whatever was drawn before it. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        if (minecraft == null || minecraft.player == null || skill == null) return;
        time = minecraft.player.tickCount + minecraft.getTimer().getGameTimeDeltaPartialTick(true);
        float cx = width / 2f, cy = height * 0.47f, dial = Math.min(height * 0.61f, width * 0.35f), picture = dial * 1.25f;      // the ring fills 0.8 of its picture

        g.pose().pushPose();
        g.pose().translate(cx - picture / 2f, cy - picture / 2f, 0);
        g.pose().scale(picture / DIAL_SIZE, picture / DIAL_SIZE, 1f);
        RenderSystem.enableBlend();
        g.blit(DIAL, 0, 0, 0, (int) (time / 4f) % DIAL_FRAMES * DIAL_SIZE, DIAL_SIZE, DIAL_SIZE, DIAL_SIZE, DIAL_SIZE * DIAL_FRAMES);
        g.pose().popPose();

        OrderCard.plate(g, onBook(mouseX, mouseY) ? OrderCard.CHOSEN : OrderCard.ROW, 4, 4, 70, 16);
        text(font, g, Component.translatableWithFallback("anime_multiverse.neworder.book", "The Orders"), 39, 8, 62, 0xFFFFD058);

        if (themis) for (int side = -1; side <= 1; side += 2) {                 // the two pillars of the court
            float h = height * 0.84f, x = cx + side * width * 0.46f;
            g.pose().pushPose();
            g.pose().translate(x - h / 14f, height * 0.05f, 0);
            g.pose().scale(h / 448f, h / 448f, 1f);
            g.blit(PILLAR, 0, 0, 0, 0, 64, 448, 64, 448);
            g.pose().popPose();
        }

        text(font, g, skill.getSkill().getName(), cx, cy - dial * 0.37f, dial * 0.58f, themis ? 0xFFCDB0FF : 0xFFFFC74A);
        int small = OrderRules.smallSlots(themis, mastery);
        for (int i = 0; i < OrderRules.GREAT_SLOTS + small; i++) {
            boolean s = i >= OrderRules.GREAT_SLOTS;
            float x = s ? cx + (small == 1 ? 0 : (i == OrderRules.GREAT_SLOTS ? -1 : 1) * dial * 0.105f) : cx + (i == 0 ? -1 : 1) * dial * 0.2f, y = s ? cy + dial * 0.2f : cy - dial * 0.13f, size = dial * (s ? 0.13f : 0.24f);
            OrderClient.slot(g, i, x, y, size, time);
            Component label = OrderClient.label(i);
            if (label != null && !s) text(font, g, label, x, y + size * 0.74f, dial * 0.38f, 0xFFFFFFFF);
        }

        Rule r = OrderRules.rule(chosen);
        boolean always = OrderRules.passive(r), open = always || OrderRules.open(r, themis, mastery);
        float y = cy + dial * (themis ? 0.285f : 0.16f);
        text(font, g, open ? name(r) : Component.translatableWithFallback("anime_multiverse.neworder.locked", "Locked"), cx, y, dial * 0.66f, OrderClient.colour(r));
        Component[] lines = always ? new Component[]{about(r)} : open ? themis ? new Component[]{about(r), price(r)} : new Component[]{about(r), price(r), rest(r)}
                : new Component[]{Component.translatableWithFallback("anime_multiverse.neworder.opens", "opens at %s%% mastery", r.opens)};
        for (Component line : lines) text(font, g, line, cx, y += line == lines[0] ? 10 : 8, dial * (themis ? 0.54f : 0.72f), 0.75f, 0xFFDDE2F2);

        for (int i = 0; i < count; i++) {
            Rule q = OrderRules.rule(i);
            boolean can = OrderRules.passive(q) || OrderRules.open(q, themis, mastery);
            float size = seat() * (i == chosen ? 1.32f + 0.05f * Mth.sin(time * 0.2f) : 1f);
            if (i == chosen) OrderClient.chosen(g, q, seatX(i), seatY(i), size, time, can ? 1f : 0.28f);
            else OrderClient.seal(g, q, seatX(i), seatY(i), size, time, can ? 1f : 0.28f);
            Component label = can ? name(q) : Component.translatableWithFallback("anime_multiverse.neworder.locked", "Locked");
            int colour = can ? OrderClient.colour(q) : 0xFF9AA0B4;
            double turn = Math.sin(Mth.TWO_PI * i / count);
            if (themis && Math.abs(turn) > 0.7) {                               // eighteen seats: the sides carry their names towards the dial
                float room = width * 0.12f, k = Math.min(1f, room / Math.max(1, font.width(label)));
                text(font, g, label, seatX(i) - (float) Math.signum(turn) * (size * 0.62f + font.width(label) * k / 2f), seatY(i) - 4, room, colour);
            } else text(font, g, label, seatX(i), themis && Math.abs(turn) > 0.5 && seatY(i) < cy ? seatY(i) - size * 0.56f - 9 : seatY(i) + size * 0.56f, width * 0.12f, colour);
        }
        text(font, g, Component.translatableWithFallback("anime_multiverse.neworder.help", "Point at a rule to read it    Click: put it on your skill key, then HOLD that key 1 second    Right click: drop it"), cx, height - 14, width * 0.96f, 0xFFDDE2F2);
        int over = under(mouseX, mouseY);
        if (over >= 0) OrderCard.rule(font, g, OrderRules.rule(over), seatX(over), seatY(over), seat(), width, height, time, this);
    }

    static Component about(Rule r) { return Component.translatableWithFallback("anime_multiverse.neworder.about." + r.id(), OrderRules.about(r)); }

    private static Component price(Rule r) { return Component.translatableWithFallback("anime_multiverse.neworder.price", "%s magicule or more", OrderRules.flat(r)); }

    private Component rest(Rule r) {
        int s = OrderText.seconds(r, themis, mastery);
        return s > 0 ? Component.translatableWithFallback("anime_multiverse.neworder.lasts", "lasts %s s, rests %s s", s, r.wait) : Component.translatableWithFallback("anime_multiverse.neworder.stays", "rests %s s", r.wait);
    }

    /** Centred text that shrinks to fit its room, so a long name never runs over its neighbour. */
    static void text(Font font, GuiGraphics g, Component t, float x, float y, float room, int colour) { text(font, g, t, x, y, room, 1f, colour); }

    static void text(Font font, GuiGraphics g, Component t, float x, float y, float room, float most, int colour) {
        float k = Math.min(most, room / Math.max(1, font.width(t)));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1f);
        g.drawCenteredString(font, t, 0, 0, colour);
        g.pose().popPose();
    }

    /** The corner button that opens the Orders. */
    private boolean onBook(double mx, double my) { return mx >= 4 && mx < 74 && my >= 4 && my < 20; }

    private int under(double mx, double my) {
        float r = seat() * 0.7f;
        for (int i = 0; i < count; i++) if (Mth.square(mx - seatX(i)) + Mth.square(my - seatY(i)) < r * r) return i;
        return -1;
    }

    @Override public void mouseMoved(double mx, double my) { int i = under(mx, my); if (i >= 0) chosen = i; }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { chosen = Math.floorMod(chosen - (int) Math.signum(sy), count); return true; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (onBook(mx, my) && minecraft != null && skill != null) { minecraft.setScreen(new OrderBookScreen(OrderRules.rule(chosen))); return true; }
        int i = under(mx, my);
        if (i < 0) return super.mouseClicked(mx, my, button);          // empty space: a stray click must not set or drop a rule
        chosen = i;
        send(button == 1 || hasShiftDown());
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (OrderClient.WHEEL.matches(key, scan)) { onClose(); return true; }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) { send(hasShiftDown()); return true; }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT || key == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { chosen = Math.floorMod(chosen + (key == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT ? 1 : -1), count); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private void send(boolean drop) {
        if (!drop && !OrderRules.open(OrderRules.rule(chosen), themis, mastery)) return;
        PacketDistributor.sendToServer(new OrderNet.Pick(chosen, drop));
        if (!drop) onClose();
    }
}
