package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.skill.NewOrderSkill;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import com.newuniverse.nusmp.skill.neworder.OrderText;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** The rule wheel (the owner's approved picture): the rules stand in a ring, your seals in the golden dial in the middle. Scroll or point to turn, click to put the rule on your skill key, right click or sneak to drop it. */
final class OrderWheelScreen extends Screen {
    static final ResourceLocation DIAL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/dial.png");
    private static final ResourceLocation PILLAR = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/pillar.png");
    static final int DIAL_SIZE = 192, DIAL_FRAMES = 12;

    private final ManasSkillInstance skill = OrderClient.skill();
    private final boolean themis = skill != null && skill.getSkill() instanceof NewOrderSkill n && n.isThemis();
    private final double mastery = skill == null ? 0 : Mth.clamp(skill.getMastery() / (double) Math.max(1, skill.getMaxMastery()), 0, 1);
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
        if (over >= 0) card(g, OrderRules.rule(over), seatX(over), seatY(over));
    }

    /** What the rule gives, shape by shape with your own numbers (gold = the shape a tap has chosen), and how to use it. Beside the seat, towards the middle. */
    private void card(GuiGraphics g, Rule r, float seatX, float seatY) {
        boolean open = OrderRules.open(r, themis, mastery);
        int wide = Math.min(190, width / 2 - 20), now = NewOrderSkill.shape(skill, r), shapes = OrderRules.shapes(r).length;
        java.util.List<FormattedCharSequence> lines = new java.util.ArrayList<>();
        java.util.List<Integer> colours = new java.util.ArrayList<>();
        java.util.function.BiConsumer<Component, Integer> add = (t, c) -> { for (FormattedCharSequence l : font.split(t, wide - 16)) { lines.add(l); colours.add(c); } };
        add.accept(name(r).copy().withStyle(net.minecraft.ChatFormatting.BOLD), OrderClient.colour(r));
        for (int k = 0; k < Math.max(1, shapes); k++) {
            Component gives = OrderText.gives(r, k, themis, mastery);
            add.accept(shapes == 0 ? gives : NewOrderSkill.shapeName(r, k).copy().append(": ").append(gives), shapes == 0 ? 0xFFFFFFFF : !OrderRules.shapeOpen(r, k, mastery) ? 0xFF7A8098 : k == now ? 0xFFFFD873 : 0xFFDDE2F2);
        }
        if (OrderRules.passive(r)) add.accept(Component.translatableWithFallback("anime_multiverse.neworder.always", "Always active. No seal, no price."), 0xFF7FE8E4);
        else add.accept(open ? price(r).copy().append(", ").append(rest(r)) : Component.translatableWithFallback("anime_multiverse.neworder.opens", "opens at %s%% mastery", r.opens), 0xFF9AA0B4);
        if (open) add.accept(Component.translatableWithFallback("anime_multiverse.neworder.how", "HOLD your skill key 1 full second to set it."), 0xFF7FE8E4);
        if (open && shapes > 0) add.accept(Component.translatableWithFallback("anime_multiverse.neworder.how_shape", "Tap the key to change its shape."), 0xFF7FE8E4);
        if (open) add.accept(Component.translatableWithFallback("anime_multiverse.neworder.how_drop", "Sneak and press the key to drop it."), 0xFF7FE8E4);

        int tall = lines.size() * 10 + 12, x = (int) (seatX < width / 2f ? seatX + seat() * 0.8f : seatX - seat() * 0.8f - wide), y = Mth.clamp((int) seatY - tall / 2, 4, Math.max(4, height - tall - 4));
        x = Mth.clamp(x, 4, Math.max(4, width - wide - 4));
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        plate(g, x, y, wide, tall, OrderClient.colour(r));
        for (int k = 0; k < lines.size(); k++) g.drawString(font, lines.get(k), x + 8, y + 7 + k * 10, colours.get(k));
        g.pose().popPose();
    }

    /** The navy plate of the wheel's own dial: a gold edge, a thin line in the colour of the rule, a gold stud in every corner. */
    static void plate(GuiGraphics g, int x, int y, int w, int h, int colour) {
        g.fill(x, y, x + w, y + h, 0xFF8A6420);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFFFC74A);
        g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF131B45, 0xFF070B22);
        g.renderOutline(x + 4, y + 4, w - 8, h - 8, colour & 0x60FFFFFF);
        for (int i = 0; i < 4; i++) {
            int cx = i % 2 == 0 ? x + 1 : x + w - 2, cy = i < 2 ? y + 1 : y + h - 2;
            g.fill(cx - 3, cy - 1, cx + 4, cy + 2, 0xFFFFE6A8);
            g.fill(cx - 1, cy - 3, cx + 2, cy + 4, 0xFFFFE6A8);
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF8A6420);
        }
    }

    private static Component about(Rule r) { return Component.translatableWithFallback("anime_multiverse.neworder.about." + r.id(), OrderRules.about(r)); }

    private static Component price(Rule r) { return Component.translatableWithFallback("anime_multiverse.neworder.price", "%s magicule or more", OrderRules.flat(r)); }

    private Component rest(Rule r) {
        int s = OrderRules.ticks(r, themis, mastery, false) / 20;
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

    private int under(double mx, double my) {
        float r = seat() * 0.7f;
        for (int i = 0; i < count; i++) if (Mth.square(mx - seatX(i)) + Mth.square(my - seatY(i)) < r * r) return i;
        return -1;
    }

    @Override public void mouseMoved(double mx, double my) { int i = under(mx, my); if (i >= 0) chosen = i; }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { chosen = Math.floorMod(chosen - (int) Math.signum(sy), count); return true; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = under(mx, my);
        if (i >= 0) chosen = i;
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
