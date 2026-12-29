package com.newuniverse.nusmp.client.cloak;

import com.newuniverse.nusmp.client.gacha.menu.GachaMenuCanvas;
import com.newuniverse.nusmp.client.multiverse.MultiverseStatusClient;
import com.newuniverse.nusmp.client.ui.art.ArtInk;
import com.newuniverse.nusmp.cloak.CloakConfig;
import com.newuniverse.nusmp.cloak.CloakCores;
import com.newuniverse.nusmp.cloak.CloakDesign;
import com.newuniverse.nusmp.cloak.CloakItem;
import com.newuniverse.nusmp.cloak.CloakRules;
import com.newuniverse.nusmp.cloak.CloakTable;
import com.newuniverse.nusmp.cloak.SquadGear;
import com.newuniverse.nusmp.multiverse.SquadStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** The game half of the Cloak Table: it draws ({@link CloakPages}) and asks, the server decides and takes ({@link CloakTable}). What the player carries is counted four times a second, only while the screen is open. */
public final class CloakScreen extends Screen {
    private final GachaMenuCanvas canvas = new GachaMenuCanvas();
    final CloakPages pages = new CloakPages(canvas, s -> Language.getInstance().getOrDefault(s, s));
    private final BlockPos at;
    private float s = 1, ox, oy;
    float yaw = 28;
    private boolean turning, opened;
    private int paint = -1;                                                            // the badge is painted while the button is down: 1 thread, 0 none
    private double askedAt = -9;

    public CloakScreen(BlockPos at) { super(Component.translatable("cloak.anime_multiverse.title")); this.at = at; }

    private static double now() { return System.nanoTime() / 1e9; }
    private static void sound(SoundEvent e, float pitch, float volume) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, pitch, volume)); }
    private CloakDesign design() { return new CloakDesign(pages.cut, pages.badge, pages.cores); }
    private void show(CloakDesign d) { pages.cut = d.cut(); pages.badge = d.badge(); pages.cores.clear(); pages.cores.addAll(CloakCores.clean(d.cores(), CloakConfig.cores())); }

    @Override protected void init() {
        s = Math.min(width / ArtInk.W, height / ArtInk.H); ox = (width - ArtInk.W * s) / 2; oy = (height - ArtInk.H * s) / 2;
        pages.k.left = -ox / s; pages.k.top = -oy / s; pages.k.right = ArtInk.W + ox / s; pages.k.bottom = ArtInk.H + oy / s;
        if (!opened) { opened = true; ItemStack held = minecraft.player.getMainHandItem(); if (held.getItem() instanceof CloakItem) { pages.change = true; show(CloakDesign.of(held)); } sound(SoundEvents.UI_LOOM_SELECT_PATTERN, .8f, 1); }
        count();
    }

    /** What sewing would take and what the player has of it. */
    private void count() {
        Player p = minecraft.player; ItemStack held = p.getMainHandItem(); boolean free = p.isCreative(); pages.canChange = held.getItem() instanceof CloakItem; if (!pages.canChange) pages.change = false; pages.most = CloakConfig.cores();
        CloakDesign old = pages.change ? CloakDesign.of(held) : null; CloakRules.Need n = CloakTable.need(design(), old);
        pages.wool = n.wool(); pages.string = n.string(); pages.dyes = n.dyes(); pages.needCores = n.cores().size(); pages.haveWool = free ? 999 : CloakTable.wool(p); pages.haveString = free ? 999 : CloakTable.string(p);
        pages.noDye = new TreeSet<>(); if (!free) for (int d : n.dyes()) if (CloakTable.dye(p, d) < 1) pages.noDye.add(d);
        int cores = 0; for (String c : n.cores()) if (free || CloakTable.core(p, c) > 0) cores++;
        pages.haveCores = cores; pages.lacking = pages.noDye.size() + pages.needCores - cores;
        List<CloakPages.Core> all = new ArrayList<>();
        for (String id : CloakCores.all().keySet()) {
            Item i = CloakItem.core(id); if (i == Items.AIR) continue;
            int have = free || old != null && old.cores().contains(id) ? 1 : CloakTable.core(p, id); if (have > 0 || pages.cores.contains(id)) all.add(new CloakPages.Core(id, new ItemStack(i), i.getDescription().getString(), CloakItem.words(id).getString(), have));
        }
        pages.all = all;
        countGear(p, free);
        pages.icons = new Object[]{new ItemStack(Items.WHITE_WOOL), new ItemStack(Items.STRING), new ItemStack(DyeItem.byColor(DyeColor.byId(CloakRules.get(pages.cut, CloakRules.CLOTH + pages.spool)))), new ItemStack(CloakItem.core("anime_multiverse:spirit_core_light"))};
    }

    /** The four pieces of the shown squad, each with what its crafting recipe takes and what of that is carried. */
    private void countGear(Player p, boolean free) {
        pages.gearOn = CloakConfig.squadGear(); if (!pages.gearOn) pages.gear = false;
        if (pages.squad < 0) { SquadStyle own = SquadStyle.byId(MultiverseStatusClient.status().getCompound("Squad").getString("Style")); pages.squad = own == null ? SquadStyle.BLACK_BULL.ordinal() : own.ordinal(); }
        if (!pages.gear) return;
        SquadStyle style = SquadStyle.values()[pages.squad]; pages.squadName = style.display; pages.captain = style.captain;
        List<CloakPages.Piece> list = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            var recipe = minecraft.level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("anime_multiverse", SquadGear.item(pages.squad, i))).orElse(null);
            if (recipe == null) continue;
            List<ItemStack> bag = p.getInventory().items.stream().map(ItemStack::copy).toList();
            Map<Item, int[]> mats = new LinkedHashMap<>();
            for (Ingredient in : recipe.value().getIngredients()) {
                if (in.isEmpty() || in.getItems().length == 0) continue;
                int[] m = mats.computeIfAbsent(in.getItems()[0].getItem(), x -> new int[2]); m[1]++; if (free || CloakTable.takeOne(bag, in)) m[0]++;
            }
            ItemStack out = recipe.value().getResultItem(minecraft.level.registryAccess());
            list.add(new CloakPages.Piece(out.copy(), out.getHoverName().getString(), mats.entrySet().stream().map(m -> new CloakPages.Mat(m.getKey().getDescription().getString(), m.getValue()[0], m.getValue()[1])).toList()));
        }
        pages.pieces = list;
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float p) { }
    @Override public boolean isPauseScreen() { return false; }
    private int ticks;
    @Override public void tick() { if (minecraft.player == null || !minecraft.player.isAlive()) onClose(); else if (++ticks % 5 == 0) count(); }

    @Override public void render(GuiGraphics g, int mx, int my, float p) {
        pages.mx = (mx - ox) / s; pages.my = (my - oy) / s;
        canvas.begin(g, s, ox, oy); pages.draw(now()); canvas.end();
        figure(g, 215, 200, 62, yaw); g.flush();
        if (!pages.gear) { g.enableScissor((int) (ox + 268 * s), (int) (oy + 52 * s), (int) (ox + 312 * s), (int) (oy + 146 * s)); figure(g, 290, 140, 38, yaw + 177); g.disableScissor(); }
        super.render(g, mx, my, p);
        if (!pages.tip.isEmpty()) g.renderTooltip(font, pages.tip.stream().flatMap(x -> font.split(Component.literal(x), 200).stream()).toList(), mx, my);
    }

    /** The player on the stand, wearing what is on the table; turned by {@code yaw} degrees. Everything that is changed for it is put back. */
    private void figure(GuiGraphics g, float x, float foot, float scale, float yaw) {
        LivingEntity e = minecraft.player; float body = e.yBodyRot, bodyO = e.yBodyRotO, yr = e.getYRot(), xr = e.getXRot(), head = e.yHeadRot, headO = e.yHeadRotO, xo = e.xRotO;
        e.yBodyRot = e.yBodyRotO = 180 + yaw; e.setYRot(180 + yaw); e.setXRot(0); e.xRotO = 0; e.yHeadRot = e.yHeadRotO = 180 + yaw;
        var bag = minecraft.player.getInventory(); int hand = bag.selected; ItemStack held = bag.items.get(hand); bag.items.set(hand, ItemStack.EMPTY);      // empty hands: a held block covers the pockets
        CloakLayer.preview = pages.gear ? null : design();
        List<ItemStack> worn = List.copyOf(bag.armor);
        if (pages.gear) for (int i = 0; i < pages.pieces.size(); i++) if (pages.pieces.get(i).item() instanceof ItemStack piece) bag.armor.set(3 - i, piece);   // hood, robe, leggings, boots = head ... feet
        try { InventoryScreen.renderEntityInInventory(g, ox + x * s, oy + foot * s, scale * s / e.getScale(), new Vector3f(), new Quaternionf().rotateZ((float) Math.PI).rotateX(-.10f), null, e); }
        finally { for (int i = 0; i < worn.size(); i++) bag.armor.set(i, worn.get(i)); bag.items.set(hand, held); CloakLayer.preview = null; e.yBodyRot = body; e.yBodyRotO = bodyO; e.setYRot(yr); e.setXRot(xr); e.xRotO = xo; e.yHeadRot = head; e.yHeadRotO = headO; }
    }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (b > 1) return super.mouseClicked(x, y, b);
        pages.mx = (x - ox) / s; pages.my = (y - oy) / s; int hit = pages.hit(), kind = hit / 1000, sq = pages.square();
        if (sq >= 0) { paint = b == 0 && (pages.badge >>> sq & 1) == 0 ? 1 : 0; dab(); return true; }
        if (b == 1 && kind != CloakPages.MORE && kind != CloakPages.LESS) return true;
        if (b == 1) hit = CloakPages.LESS * 1000 + hit % 1000;                           // right-click a card: one back
        switch (kind) {
            case CloakPages.NOTHING -> turning = pages.mx > 140 && pages.mx < 340 && pages.my > 30 && pages.my < 230;
            case CloakPages.SEW -> sew();
            case CloakPages.PIECE -> gear(hit % 1000);
            case CloakPages.MODE -> { pages.change = !pages.change; if (pages.change) show(CloakDesign.of(minecraft.player.getMainHandItem())); sound(SoundEvents.UI_LOOM_SELECT_PATTERN, 1, 1); }
            default -> { boolean changed = pages.press(hit); sound(kind == CloakPages.CORE || kind == CloakPages.TAKE ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.UI_LOOM_SELECT_PATTERN, changed ? 1.1f : .9f, .8f); }
        }
        count(); return true;
    }
    private void dab() { int q = pages.square(); if (q < 0 || (pages.badge >>> q & 1) == paint) return; pages.badge ^= 1L << q; sound(SoundEvents.WOOL_PLACE, 1.6f, .35f); count(); }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        pages.mx = (x - ox) / s; pages.my = (y - oy) / s; if (paint >= 0) dab(); else if (turning) yaw -= (float) (dx / s * 1.4); return true;
    }
    @Override public boolean mouseReleased(double x, double y, int b) { paint = -1; turning = false; return super.mouseReleased(x, y, b); }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (pages.open >= 0) pages.scroll(-(int) Math.signum(dy)); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) { if (key == 257 && !pages.gear) { sew(); return true; } return super.keyPressed(key, scan, mods); }

    /** For the test pictures (ClientShot): 0 opens the screen, 1 opens a pocket, 2 puts two cores in and shows a long cloak from behind. */
    public static void shot(Minecraft mc, int step) {
        if (step == 0) { mc.setScreen(new CloakScreen(mc.player.blockPosition())); return; }
        if (!(mc.screen instanceof CloakScreen c)) return;
        if (step == 1) c.pages.press(CloakPages.POCKET * 1000);
        else if (step == 3) c.pages.press(CloakPages.GEAR * 1000);
        else if (step == 4) c.pages.press(CloakPages.SQUAD * 1000 + 1);
        else if (step == 5) { c.pages.gear = false; c.pages.press(CloakPages.POCKET * 1000); c.pages.press(CloakPages.PAGE * 1000 + 1); }
        else { c.pages.press(CloakPages.CORE * 1000); c.pages.press(CloakPages.POCKET * 1000 + 1); c.pages.press(CloakPages.CORE * 1000); c.pages.cut = CloakRules.sampleCut(1); c.yaw = 150; }
        c.count();
    }

    private void gear(int piece) {
        if (piece >= pages.pieces.size() || !pages.pieces.get(piece).ready() || now() - askedAt < .5) { sound(SoundEvents.VILLAGER_NO, 1.2f, .4f); return; }
        askedAt = now(); PacketDistributor.sendToServer(new CloakTable.Gear(at, pages.squad, piece));
    }

    private void sew() {
        if (!pages.enough() || now() - askedAt < .5) { sound(SoundEvents.VILLAGER_NO, 1.2f, .4f); return; }
        askedAt = pages.sewn = now(); PacketDistributor.sendToServer(new CloakTable.Sew(at, design(), pages.change));
    }
}
