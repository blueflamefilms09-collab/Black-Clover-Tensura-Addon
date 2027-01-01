package com.newuniverse.nusmp.client.wizard;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.client.ui.kit.SealFont;
import com.newuniverse.nusmp.client.ui.kit.SealKit;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.wizard.MagicShelves;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import com.newuniverse.nusmp.wizard.WizardNet;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 7.25.0: the Tower Wizard's three roads ({@code docs/tower_choice.md}). {@link TowerPage} is the page; this puts it on the screen, scaled to the window, and tells the server which road was taken. */
public final class TowerChoiceScreen extends Screen implements TowerPage.Host {
    private static final ResourceLocation SHEET = gui("tower/choice"), CORNER = gui("gs/b/corner");
    /** The mock-up's text sizes count in 11 units per line; the menu font is 10 high. */
    private static final float TEXT = 1.1f;

    private final TowerPage page;
    private final Paint paint = new Paint();
    private final Map<MagicType, GrimoireBook> books = new HashMap<>();
    private final long opened = Util.getMillis();

    public static void open(CompoundTag tag) { Minecraft.getInstance().setScreen(new TowerChoiceScreen(tag)); }

    private TowerChoiceScreen(CompoundTag tag) {
        super(Component.translatable("anime_multiverse.tower.title"));
        List<MagicShelves.Shelf> shelves = new ArrayList<>();
        for (Tag t : tag.getList("S", Tag.TAG_COMPOUND)) {
            CompoundTag s = (CompoundTag) t;
            List<MagicType> magics = Arrays.stream(s.getString("m").split(",")).map(MagicType::lookup).filter(Objects::nonNull).toList();
            if (!magics.isEmpty() && MagicShelves.TABS.contains(s.getString("t"))) shelves.add(new MagicShelves.Shelf(s.getString("t"), s.getString("g"), magics));
        }
        page = new TowerPage(shelves, tag.getBoolean("G"), tag.getBoolean("L"), com.newuniverse.nusmp.wizard.TowerChoice.open(tag.getInt("R")), this);
    }

    private static ResourceLocation gui(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/" + path + ".png"); }

    // ------------------------------------------------------------------------------------------------ what the page asks

    @Override public String word(String key) { return Language.getInstance().getOrDefault("anime_multiverse.tower." + key); }

    private GrimoireBook book(MagicType m) { return books.computeIfAbsent(m, k -> NUSkills.grimoireSkillFor(k) instanceof GrimoireBook b ? b : null); }

    @Override
    public String about(MagicType m) {
        GrimoireBook b = book(m);
        return b == null ? "" : b.getSkillDescription().getString();
    }

    @Override
    public List<String> pages(MagicType m) {
        GrimoireBook b = book(m);
        List<String> out = new ArrayList<>();
        for (int i = 0; b != null && i < Math.min(3, b.familyCount()); i++) out.add(b.page(i).name());
        return out;
    }

    @Override
    public void take(Road road, MagicType wish) {
        PacketDistributor.sendToServer(new WizardNet.RoadPayload(road.ordinal(), wish == null ? "" : wish.name()));
        onClose();
    }

    @Override public void close() { onClose(); }

    @Override public void sound(boolean turn) { minecraft.getSoundManager().play(turn ? SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f) : SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f)); }

    // ------------------------------------------------------------------------------------------------ keys and mouse

    private float scale() { return Math.min(width / (float) TowerPage.W, height / (float) TowerPage.H); }

    private double unitX(double x) { return (x - width / 2.0) / scale() + TowerPage.W / 2.0; }

    private double unitY(double y) { return (y - height / 2.0) / scale() + TowerPage.H / 2.0; }

    @Override public boolean keyPressed(int key, int scan, int mods) { return page.key(key, (mods & 1) != 0) || super.keyPressed(key, scan, mods); }

    @Override
    public boolean charTyped(char c, int mods) {
        page.type(c);
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) page.click(unitX(x), unitY(y));
        return true;
    }

    @Override public void mouseMoved(double x, double y) { page.mouse(unitX(x), unitY(y)); }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        page.wheel(dy);
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);                                                  // the world behind, blurred
        g.fill(0, 0, width, height, 0x90100A08);
        float k = scale();
        g.pose().pushPose();
        g.pose().translate(width / 2f - TowerPage.W / 2f * k, height / 2f - TowerPage.H / 2f * k, 0);
        g.pose().scale(k, k, k);
        paint.g = g;
        paint.font = SealFont.of(font, minecraft.getWindow().getGuiScale() * k * 2);
        page.draw(paint, (Util.getMillis() - opened) / 1000f);
        g.pose().popPose();
    }

    /** The page's canvas on this frame's graphics. */
    private static final class Paint implements TowerCanvas {
        private final ItemStack[][] stacks = new ItemStack[GrimoireCover.values().length][MagicType.values().length];
        private final Map<String, ResourceLocation> icons = new HashMap<>();
        private GuiGraphics g;
        private Font font;

        @Override public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }

        @Override public void plate(int x, int y, int w, int h, int cut, int fill, int line) { SealKit.plate(g, x, y, w, h, cut, fill, line, 1f); }

        @Override public void gem(int cx, int cy, int r, int rgb) { SealKit.jewel(g, cx, cy, r, rgb, 1f); }

        private void blit(ResourceLocation tex, int x, int y, int w, int h, int u, int v, int uw, int vh, int size, int argb) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            g.setColor((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
            g.blit(tex, x, y, w, h, u, v, uw, vh, size, size);
            g.setColor(1f, 1f, 1f, 1f);
        }

        @Override
        public void part(Part p, int x, int y, int w, int h, boolean mirror, int argb) { blit(SHEET, x, y, w, h, mirror ? p.u + p.w : p.u, p.v, mirror ? -p.w : p.w, p.h, 1024, argb); }

        @Override
        public void corner(int x, int y, boolean right, boolean bottom) { blit(CORNER, x, y, 92, 92, right ? 96 : 0, bottom ? 96 : 0, right ? -96 : 96, bottom ? -96 : 96, 96, 0xFFFFFFFF); }

        @Override
        public void icon(String name, int x, int y, int size) {
            blit(icons.computeIfAbsent(name, n -> ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/grimoire/" + n + ".png")), x, y, size, size, 0, 0, 32, 32, 32, 0xFFFFFFFF);
        }

        /** The item's own model at the mock-up's angle. It is 15.2 of 16 model pixels high there; the pose keeps every book at the same height above the page, so that the last question can lie over them. */
        @Override
        public void book(GrimoireCover cover, MagicType magic, float cx, float cy, float h) {
            ItemStack stack = stacks[cover.ordinal()][magic.ordinal()];
            if (stack == null) {
                stack = stacks[cover.ordinal()][magic.ordinal()] = GrimoireItem.createUnbound(cover, magic, null);
                stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            }
            var renderer = Minecraft.getInstance().getItemRenderer();
            float s = h * 16 / 15.2f;
            g.pose().pushPose();
            g.pose().translate(cx, cy, 200);
            g.pose().scale(s, -s, s);
            g.pose().mulPose(Axis.XP.rotationDegrees(14));
            g.pose().mulPose(Axis.YP.rotationDegrees(-28));
            renderer.render(stack, ItemDisplayContext.NONE, false, g.pose(), g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, renderer.getModel(stack, null, null, 0));
            g.flush();
            g.pose().popPose();
        }

        @Override
        public void text(String s, int x, int y, float size, int rgb) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(size * TEXT, size * TEXT, 1);
            g.drawString(font, s, 0, 0, 0xFF000000 | rgb, false);
            g.pose().popPose();
        }

        @Override public int width(String s, float size) { return Math.round(font.width(s) * size * TEXT); }

        @Override public void lift() { g.pose().translate(0, 0, 800); }
    }
}
