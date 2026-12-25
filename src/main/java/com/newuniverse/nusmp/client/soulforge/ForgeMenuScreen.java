package com.newuniverse.nusmp.client.soulforge;

import com.newuniverse.nusmp.avatar.item.AvatarItems;
import com.newuniverse.nusmp.client.gacha.menu.GachaMenuCanvas;
import com.newuniverse.nusmp.client.ui.art.ArtInk;
import com.newuniverse.nusmp.skill.SoulForgeMenu;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** The game half of the Soul Forge screen: it asks and draws, the server decides ({@link SoulForgeMenu}). Drawn by {@link ForgePages}, scaled to the window. Only the player looking at it pays: about 700 quads a frame. */
public final class ForgeMenuScreen extends Screen {
    private final GachaMenuCanvas canvas = new GachaMenuCanvas();
    private final ForgeModel m = new ForgeModel();
    private final ForgePages pages = new ForgePages(canvas, m);
    private BlockPos forge = BlockPos.ZERO;
    private SoulForgeMenu.View next;          // what is true after the forging, shown when the player is done looking
    private float s = 1, ox, oy;
    private double askedAt = -9;
    private boolean opened, struck;

    private ForgeMenuScreen() {
        super(Component.translatableWithFallback(ForgeModel.Word.TITLE.key(), ForgeModel.Word.TITLE.english));
        for (ForgeModel.Word w : ForgeModel.Word.values()) m.words.put(w, Language.getInstance().getOrDefault(w.key(), w.english));
        m.core = AvatarItems.coreStack();
    }

    public static void register() { SoulForgeMenu.clientView = ForgeMenuScreen::onView; NeoForge.EVENT_BUS.addListener(ForgeMenuScreen::onToast); }

    /** Advancement pop-ups would cover the new Ultimate: they wait until the screen is closed. */
    private static final List<Toast> HELD = new ArrayList<>();
    private static boolean holding;
    private static void onToast(ToastAddEvent e) { if (holding) { HELD.add(e.getToast()); e.setCanceled(true); } }
    @Override public void removed() { holding = false; HELD.forEach(minecraft.getToasts()::addToast); HELD.clear(); super.removed(); }


    private static void onView(SoulForgeMenu.View v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ForgeMenuScreen f) f.view(v);
        else if (v.open() && mc.player != null) { ForgeMenuScreen f = new ForgeMenuScreen(); f.view(v); mc.setScreen(f); }
    }

    private static double now() { return System.nanoTime() / 1e9; }
    private static void sound(SoundEvent e, float pitch, float volume) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, pitch, volume)); }

    private void view(SoulForgeMenu.View v) {
        forge = v.forge(); askedAt = -9;
        if (v.evolved() != null) { next = v; pages.born = now(); struck = false; sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, .8f, .8f); return; }
        if (pages.born >= 0) { next = v; return; }
        int had = m.cores; take(v);
        if (opened && m.cores > had) sound(SoundEvents.AMETHYST_BLOCK_CHIME, .7f, 1);
    }
    private void take(SoulForgeMenu.View v) {
        m.cores = v.cores(); m.empty = v.empty(); m.hearts = v.hearts(); m.free = v.free(); m.strong = v.strong(); m.rows(v.rows().stream().map(ForgeMenuScreen::row).toList());
    }
    private static ForgeModel.Row row(SoulForgeMenu.Row r) {
        ManasSkill a = SkillAPI.getSkillRegistry().get(r.from()), b = SkillAPI.getSkillRegistry().get(r.to()); ItemStack item = new ItemStack(BuiltInRegistries.ITEM.get(r.offering()));
        return new ForgeModel.Row(r.from().toString(), icon(a), icon(b), name(a, r.from()), name(b, r.to()), r.mastery(), item, item.getHoverName().getString(), r.need(), r.have(), r.needEp(), r.special());
    }
    private static String icon(ManasSkill k) { ResourceLocation r = k == null ? null : k.getSkillIcon(); return "icon:" + (r == null ? "minecraft:textures/item/enchanted_book.png" : r); }
    private static String name(ManasSkill k, ResourceLocation id) { Component c = k == null ? null : k.getName(); return c == null ? Component.translatable(Util.makeDescriptionId("skill", id)).getString() : c.getString(); }

    @Override protected void init() {
        s = Math.min(width / ArtInk.W, height / ArtInk.H); ox = (width - ArtInk.W * s) / 2; oy = (height - ArtInk.H * s) / 2;
        pages.k.left = -ox / s; pages.k.top = -oy / s; pages.k.right = ArtInk.W + ox / s; pages.k.bottom = ArtInk.H + oy / s;
        holding = true;
        if (!opened) { opened = true; sound(SoundEvents.AMETHYST_BLOCK_RESONATE, .6f, 1); }
    }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float p) { }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { if (minecraft.player == null || !minecraft.player.isAlive()) onClose(); }

    @Override public void render(GuiGraphics g, int mx, int my, float p) {
        double t = now(); pages.mx = (mx - ox) / s; pages.my = (my - oy) / s; pages.calm = minecraft.options.hideLightningFlash().get();
        if (!struck && pages.struck(t)) { struck = true; sound(SoundEvents.ANVIL_USE, .8f, 1); sound(SoundEvents.BEACON_POWER_SELECT, 1.2f, 1); }
        canvas.begin(g, s, ox, oy); pages.draw(t); canvas.end(); super.render(g, mx, my, p);
        if (pages.tipItem instanceof ItemStack st && !st.isEmpty()) g.renderTooltip(font, st, mx, my);
        else if (!pages.tip.isEmpty()) g.renderTooltip(font, pages.tip.stream().flatMap(x -> font.split(Component.literal(x), 220).stream()).toList(), mx, my);
    }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (b != 0) return super.mouseClicked(x, y, b);
        pages.mx = (x - ox) / s; pages.my = (y - oy) / s; int hit = pages.hit(now());
        switch (hit / 1000) {
            case ForgePages.ROW -> choose(hit % 1000);
            case ForgePages.GIVE -> ask(SoulForgeMenu.GIVE);
            case ForgePages.FORGE -> press();
            default -> { }
        }
        return true;
    }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { m.scroll(m.scroll - (int) Math.signum(dy)); return true; }
    /** Arrow keys choose a skill, enter or space works the anvil. */
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == 264 || key == 265) { choose(m.pick + (key == 264 ? 1 : -1)); return true; }
        if (key == 257 || key == 32) { press(); return true; }
        return super.keyPressed(key, scan, mods);
    }
    private void choose(int i) {
        if (pages.born >= 0 || i < 0 || i >= m.rows.size() || i == m.pick) return;
        m.pick(i); pages.relight(); sound(SoundEvents.AMETHYST_BLOCK_HIT, 1, 1);
    }
    private void press() {
        if (pages.born >= 0) { if (pages.struck(now())) { pages.born = -1; if (next != null) take(next); next = null; pages.relight(); sound(SoundEvents.AMETHYST_BLOCK_HIT, .8f, 1); } }
        else if (m.ready(m.row())) ask(SoulForgeMenu.FORGE);
    }
    /** One ask at a time: the next one waits for the answer, or a second. */
    private void ask(int kind) {
        if (m.row() == null || now() - askedAt < 1) return;
        askedAt = now(); PacketDistributor.sendToServer(new SoulForgeMenu.Act(kind, forge, ResourceLocation.parse(m.row().id())));
    }
}
