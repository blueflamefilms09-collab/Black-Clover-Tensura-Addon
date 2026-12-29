package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.arc.nameless.NamelessLoot;
import com.newuniverse.nusmp.arc.nameless.NamelessNet;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.client.gacha.GachaStarConfig;
import com.newuniverse.nusmp.client.gacha.menu.GachaMenuCanvas;
import com.newuniverse.nusmp.client.gacha.menu.GachaSounds;
import com.newuniverse.nusmp.client.ui.art.ArtInk;
import com.newuniverse.nusmp.hall.HallNet;
import com.newuniverse.nusmp.hall.HallRules;
import com.newuniverse.nusmp.relics.RelicCatalog;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.Relics;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** The game half of the Veldanava hall: it asks and draws, the server decides ({@link NamelessNet}). Drawn by {@link HallPages}, scaled to the window. Only the player looking at it pays: at most about 3,000 squares a frame. */
public final class HallScreen extends Screen {
    private final GachaMenuCanvas canvas = new GachaMenuCanvas();
    private final HallModel m = new HallModel();
    private final HallPages pages = new HallPages(canvas, m);
    private NamelessNet.Offer next;           // what is true after the pick, shown when the skill has come down
    private float s = 1, ox, oy;
    private double askedAt = -9;
    private int over;
    private boolean answered;               // a choice was given: closing says nothing more
    private boolean over() { return answered || minecraft.getConnection() == null; }

    public HallScreen(NamelessNet.Offer o) { this(o.host(), HallModel.SKILLS); take(o); }
    /** Grimoires or relics: the ids of {@link HallNet.Offer}, shown as the real items. */
    public HallScreen(HallNet.Offer o) {
        this(o.host(), o.kind()); List<HallModel.Skill> l = new ArrayList<>();
        for (int i = 0; i < o.ids().size(); i++) { HallModel.Skill s = o.kind() >= HallModel.PATHS ? m.way(i, o.ids().get(i), o.sides().get(i), way(o.kind(), i)) : o.kind() == HallModel.RELICS ? relic(i, o.ids().get(i), o.sides().get(i)) : grimoire(i, o.ids().get(i), o.sides().get(i)); if (s != null) l.add(s); }
        m.skills = List.copyOf(l);
    }
    private static Object way(int kind, int i) {
        String[] n = kind == HallModel.PATHS ? HallModel.PATH_ITEM : HallModel.MODE_ITEM; return new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", n[Math.min(i, n.length - 1)])));
    }
    private static HallModel.Skill relic(int i, String id, String side) { RelicDef d = Relics.byId(id); return d == null ? null : new HallModel.Skill(i, d.cardName(), d.grade().label() + ". " + d.desc(), "", false, RelicCatalog.newStack(d), side.isEmpty() ? null : side); }
    private static HallModel.Skill grimoire(int i, String id, String side) {
        int c = id.indexOf(':'); MagicType g; try { g = MagicType.valueOf(id.substring(c + 1)); } catch (IllegalArgumentException e) { return null; }
        GrimoireCover v = GrimoireCover.byName(id.substring(0, Math.max(0, c)), 3); return new HallModel.Skill(i, v.displayName(), g.displayName() + ". " + v.lore, "", false, GrimoireItem.createUnbound(v, g, null), side.isEmpty() ? null : side);
    }
    private HallScreen(int host, int kind) {
        super(Component.translatableWithFallback(HallModel.Word.TITLE.key(), HallModel.Word.TITLE.english));
        for (HallModel.Word w : HallModel.Word.values()) m.words.put(w, Language.getInstance().getOrDefault(w.key(), w.english));
        pages.life.cue = n -> cue(n, n.equals("tap") || n.equals("candle") ? .9f + .2f * (float) Math.random() : 1); m.music = GachaStarConfig.hallMusic(); m.sounds = GachaStarConfig.hallSounds();
        m.host = host; m.kind = kind;
    }

    private static double now() { return System.nanoTime() / 1e9; }
    private static void cue(String name, float pitch) { GachaSounds.hall(name, pitch); }

    /** The server's answer. A pick that was accepted first plays its gift, everything else is shown at once. */
    public void update(NamelessNet.Offer o) {
        HallModel.Skill c = m.chosen(); boolean asked = askedAt > 0, mine = asked && c != null && (o.owned() >> c.index() & 1L) != 0; askedAt = -9;
        if (pages.given >= 0) next = o;
        else if (mine) { next = o; pages.given = now(); cue("gift", 1); }
        else if (o.pending() <= 0) onClose();
        else { boolean no = c != null && asked; take(o); if (no) { for (int i = 0; i < m.skills.size(); i++) if (m.skills.get(i).index() == c.index()) m.pick = i; m.refused = m.pick >= 0; cue("refuse", 1); } }
    }
    /** The server's answer about grimoires and relics: given, not now, or over (somebody of the team was faster). */
    public void update(HallNet.Offer o) {
        askedAt = -9; if (pages.given >= 0) return;
        if (o.answer() >= 0 && m.chosen() != null && m.chosen().index() == o.answer()) { pages.given = now(); cue("gift", 1); } else if (o.answer() == HallRules.NO) { m.refused = m.pick >= 0; cue("refuse", 1); } else onClose();
    }
    private void take(NamelessNet.Offer o) {
        List<HallModel.Skill> l = new ArrayList<>(); int n = o.skills().length;
        for (int i = 0; i < n; i++) { int k = o.skills()[i]; if (k < 0 || k >= NamelessLoot.POOL.size() || (o.owned() >> k & 1L) != 0) continue; var e = NamelessLoot.POOL.get(k); l.add(new HallModel.Skill(k, e.name(), e.blurb(), icon(e.id()), o.great() && i == n - 1)); }
        m.skills = List.copyOf(l); m.pick = -1; m.refused = false; m.step = o.step(); m.picks = o.pending();
    }
    private static String icon(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id); ManasSkill k = r == null ? null : SkillAPI.getSkillRegistry().get(r); ResourceLocation i = k == null ? null : k.getSkillIcon(); return "icon:" + (i == null ? "minecraft:textures/item/enchanted_book.png" : i);
    }

    public static void register() { NeoForge.EVENT_BUS.addListener(HallScreen::onToast); }
    /** Pop-ups would cover the gift: they wait until the hall is closed. */
    private static final List<Toast> HELD = new ArrayList<>();
    private static boolean holding;
    private static void onToast(ToastAddEvent e) { if (holding) { HELD.add(e.getToast()); e.setCanceled(true); } }
    /** Set when another hall takes this one's place: that is not a goodbye. */
    public boolean replaced;
    @Override public void removed() { if (m.kind >= HallModel.PATHS && pages.given < 0 && !replaced && !over()) PacketDistributor.sendToServer(new HallNet.Pick(HallRules.LEFT)); holding = false; HELD.forEach(minecraft.getToasts()::addToast); HELD.clear(); super.removed(); }

    @Override protected void init() {
        holding = true;
        s = Math.min(width / ArtInk.W, height / ArtInk.H); ox = (width - ArtInk.W * s) / 2; oy = (height - ArtInk.H * s) / 2;
        pages.k.left = -ox / s; pages.k.top = -oy / s; pages.k.right = ArtInk.W + ox / s; pages.k.bottom = ArtInk.H + oy / s;
    }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float p) { }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() {
        if (minecraft.player == null || !minecraft.player.isAlive()) { onClose(); return; }
        if (pages.done(now())) { pages.given = -1; answered = true; if (next == null || next.pending() <= 0 || next.skills().length == 0) onClose(); else take(next); next = null; }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float p) {
        pages.mx = (mx - ox) / s; pages.my = (my - oy) / s; pages.calm = minecraft.options.hideLightningFlash().get(); int hit = pages.hit(); if (hit != over && hit / 1000 == HallPages.SKILL) cue("hover", 1); over = hit;
        canvas.begin(g, s, ox, oy); pages.draw(now()); canvas.end(); super.render(g, mx, my, p);
    }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (b != 0) return super.mouseClicked(x, y, b);
        pages.mx = (x - ox) / s; pages.my = (y - oy) / s; int hit = pages.hit();
        if (hit / 1000 == HallPages.MUSIC) { GachaStarConfig.turn(GachaStarConfig.HALL_MUSIC); m.music = GachaStarConfig.hallMusic(); return true; }
        if (hit / 1000 == HallPages.SOUNDS) { GachaStarConfig.turn(GachaStarConfig.HALL_SOUNDS); m.sounds = GachaStarConfig.hallSounds(); cue("choose", 1); return true; }
        if (pages.waking(now())) { pages.wake(now()); return true; }
        if (hit / 1000 == HallPages.SKILL) choose(hit % 1000); else if (hit / 1000 == HallPages.TAKE) ask();
        return true;
    }
    /** Any key but Esc ends the wake-up; arrow keys choose a skill, enter or space takes it. */
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key != 256 && pages.waking(now())) { pages.wake(now()); return true; }
        if ((key == 262 || key == 263) && !m.skills.isEmpty()) { int n = m.skills.size(); choose(m.pick < 0 ? key == 262 ? 0 : n - 1 : Math.floorMod(m.pick + (key == 262 ? 1 : -1), n)); return true; }
        if (key == 257 || key == 32) { ask(); return true; }
        return super.keyPressed(key, scan, mods);
    }
    private void choose(int i) { if (pages.given < 0 && i != m.pick) { m.pick = i; m.refused = false; cue("choose", 1); } }
    /** One ask at a time: the next one waits for the answer, or a second. */
    private void ask() { if (pages.given < 0 && m.open() != null && now() - askedAt > 1) { askedAt = now(); PacketDistributor.sendToServer(m.kind == HallModel.SKILLS ? new NamelessNet.Pick(m.chosen().index()) : new HallNet.Pick(m.chosen().index())); } }
}
