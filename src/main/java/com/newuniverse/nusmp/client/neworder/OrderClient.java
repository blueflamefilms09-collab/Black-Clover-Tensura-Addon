package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.client.ui.move.GuiMove;
import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * The client half of New Order and Themis: the wheel key, the seals the server sent and the small display at the lower left. It decides nothing. Cost: nothing is drawn while no seal is used or resting; else at most
 * four seals of 14 small pictures a frame.
 */
public final class OrderClient {
    private OrderClient() {}

    /** The 18 seals and three beads (gold, teal, violet), 64 px each, 7 in a row, 3 rows a frame, 12 frames; drawn from the owner-approved 3D models by tools/neworder/game_ui.py. */
    private static final ResourceLocation SEALS = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/seals.png");
    /** The same cells: only the written rings round each seal, cut out where the ball (0.8 of a cell) hides them. */
    private static final ResourceLocation RIBBONS = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/neworder/ribbons.png");
    private static final int CELL = 64, ACROSS = 7, ROWS = 3, FRAMES = 12, BEAD = 18, BEADS = 12;
    static final KeyMapping WHEEL = new KeyMapping("key.anime_multiverse.order_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SEMICOLON, "key.categories.anime_multiverse");

    private static OrderNet.Seal[] seals = empty();
    private static long since;

    private static OrderNet.Seal[] empty() { OrderNet.Seal[] s = new OrderNet.Seal[OrderNet.Seals.COUNT]; java.util.Arrays.fill(s, OrderNet.Seal.EMPTY); return s; }

    /** For the client screenshot run: the rule wheel, or the Orders screen. */
    public static void openForShot(boolean book) { Minecraft.getInstance().setScreen(book ? new OrderBookScreen(Rule.VACUUM) : new OrderWheelScreen()); }

    public static void init(IEventBus modBus) {
        com.newuniverse.nusmp.client.GameRuleSection.register();
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(WHEEL));
        modBus.addListener(SteelLayer::addLayers);
        GiantCopy.init(modBus);
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "order_seals"), (g, d) -> SafeCast.client("neworder.hud", () -> hud(g, d.getGameTimeDeltaPartialTick(true)))));
        OrderNet.clientSeals = s -> { seals = s.seals(); since = now(); };
        OrderNet.clientFull = f -> { Minecraft mc = Minecraft.getInstance(); if (mc.screen == null && mc.player != null) mc.setScreen(f.rule() < 0 ? new OrderWheelScreen() : new OrderDropScreen(OrderRules.rule(f.rule()))); };
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderNameTagEvent e) -> { if (readsName(e.getEntity())) e.setCanRender(net.neoforged.neoforge.common.util.TriState.TRUE); });
        OrderFooting.init();
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> seals = empty());
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            while (WHEEL.consumeClick()) if (mc.screen == null && mc.player != null && skill() != null) mc.setScreen(new OrderWheelScreen());
        });
    }

    /** The toggle passive: foes in sight and in reach show their names (24 blocks, Themis 32). Nothing hidden is given away: not invisible, not sneaking, not behind a wall. */
    private static boolean readsName(net.minecraft.world.entity.Entity e) {
        var me = Minecraft.getInstance().player;
        if (me == null || e == me || !(e instanceof net.minecraft.world.entity.monster.Enemy || e instanceof net.minecraft.world.entity.player.Player) || e.isInvisible() || e.isDiscrete()) return false;
        ManasSkillInstance i = skill();
        if (i == null || !i.isToggled()) return false;
        double reach = i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill n && n.isThemis() ? 32 : 24;
        return me.distanceToSqr(e) <= reach * reach && me.hasLineOfSight(e);
    }

    private static long now() { var l = Minecraft.getInstance().level; return l == null ? 0 : l.getGameTime(); }

    /** Themis, else New Order, of the local player; null when they have neither. */
    static ManasSkillInstance skill() {
        var p = Minecraft.getInstance().player;
        if (p == null) return null;
        var all = SkillAPI.getSkillsFrom(p);
        return all.getSkill(NUSkills.THEMIS.getId()).or(() -> all.getSkill(NUSkills.NEW_ORDER.getId())).orElse(null);
    }

    static OrderNet.Seal seal(int i) { return seals[i]; }
    static int left(int i) { return (int) Math.max(0, seals[i].left() - (now() - since)); }
    static int rest(int i) { return (int) Math.max(0, seals[i].rest() - (now() - since)); }

    static int colour(Rule r) { return r.themis ? 0xFFB98CFF : r.great ? 0xFFFFC74A : 0xFF7FE8E4; }

    /** One cell of the seal sheet, {@code size} wide, its middle at x, y. */
    private static void cell(GuiGraphics g, ResourceLocation sheet, int cell, float x, float y, float size, int frame, float shade, float alpha) {
        g.pose().pushPose();
        g.pose().translate(x - size / 2f, y - size / 2f, 0);
        g.pose().scale(size / CELL, size / CELL, 1f);
        RenderSystem.enableBlend();
        g.setColor(shade, shade, shade, alpha);
        g.blit(sheet, 0, 0, cell % ACROSS * CELL, (frame * ROWS + cell / ACROSS) * CELL, CELL, CELL, ACROSS * CELL, ROWS * FRAMES * CELL);
        g.setColor(1f, 1f, 1f, 1f);
        g.pose().popPose();
    }

    static void seal(GuiGraphics g, Rule r, float x, float y, float size, float time, float shade) {
        cell(g, SEALS, r.ordinal(), x, y + size * 0.02f * Mth.sin(time * 0.1f + r.ordinal()), size, (int) (time / 3f + r.ordinal()) % FRAMES, shade, 1f);
    }

    /** The chosen seal of the wheel: larger, with its rule turning round it. */
    static void chosen(GuiGraphics g, Rule r, float x, float y, float size, float time, float shade) {
        seal(g, r, x, y, size, time, shade);
        cell(g, RIBBONS, r.ordinal(), x, y + size * 0.02f * Mth.sin(time * 0.1f + r.ordinal()), size / 0.84f, (int) (time / 3f) % FRAMES, shade, 1f);
    }

    /** One of the owner's seals with its ring of beads: they go out one by one as the time runs down; an empty seal that rests is grey. */
    static void slot(GuiGraphics g, int i, float x, float y, float size, float time) {
        OrderNet.Seal s = seals[i];
        Rule r = s.rule() < 0 ? null : OrderRules.rule(s.rule());
        int rest = rest(i), bead = BEAD + (i >= OrderRules.GREAT_SLOTS ? 1 : 0);
        if (r != null) { seal(g, r, x, y, size, time, 1f); if (r.themis) bead = BEAD + 2; }
        else cell(g, SEALS, bead, x, y, size * 0.9f, 0, rest > 0 ? 0.25f : 0.4f, rest > 0 ? 0.75f : 0.35f);
        float full = r == null ? 0f : s.total() <= 0 ? 1f : left(i) / (float) s.total();
        for (int b = 0; b < BEADS; b++) {
            float a = Mth.TWO_PI * b / BEADS;
            boolean on = b < Mth.ceil(full * BEADS);
            cell(g, SEALS, bead, x + Mth.sin(a) * size * 0.6f, y - Mth.cos(a) * size * 0.6f, size * (on ? 0.085f : 0.045f), 0, on ? 1f : 0.5f, 1f);
        }
    }

    /** A Body says which one it is. */
    static Component standing(int i, Rule r) { return OrderRules.shapes(r).length == 0 ? OrderWheelScreen.name(r) : com.newuniverse.nusmp.skill.NewOrderSkill.shapeName(r, Math.floorMod(seals[i].shape(), OrderRules.shapes(r).length)); }

    /** What stands in seal i, with its seconds; null when there is nothing to say. */
    static Component label(int i) {
        OrderNet.Seal s = seals[i];
        if (s.rule() < 0) return rest(i) > 0 ? Component.translatableWithFallback("anime_multiverse.neworder.rests", "rests %s s", (rest(i) + 19) / 20) : null;
        Rule r = OrderRules.rule(s.rule());
        Component name = standing(i, r);
        return s.total() <= 0 ? name : name.copy().append(" " + (left(i) + 19) / 20 + " s");
    }

    private static void hud(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen instanceof OrderWheelScreen) return;
        int wide = 0;
        for (int i = 0; i < seals.length; i++) if (label(i) != null) wide += i < OrderRules.GREAT_SLOTS ? 56 : 46;
        if (wide == 0 || GuiMove.hidden("order_seals")) return;
        int left = g.guiWidth() - wide - 12, top = g.guiHeight() / 2 - 29;          // the right side: clear of the chat, the hotbar and Tensura's slots
        boolean moved = GuiMove.apply(g, "order_seals", left, top, wide, 58);
        float x = left + 22, y = top + 20;
        for (int i = 0; i < seals.length; i++) {
            Component text = label(i);
            if (text == null) continue;
            boolean small = i >= OrderRules.GREAT_SLOTS;
            slot(g, i, x, y, small ? 22 : 32, mc.player.tickCount + partial);
            g.drawCenteredString(mc.font, text, (int) x, (int) y + 24, seals[i].rule() < 0 ? 0xFF9AA0B4 : colour(OrderRules.rule(seals[i].rule())));
            x += small ? 46 : 56;
        }
        GuiMove.end(g, moved);
    }
}
