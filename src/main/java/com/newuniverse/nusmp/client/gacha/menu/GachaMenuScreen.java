package com.newuniverse.nusmp.client.gacha.menu;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.client.gacha.GachaClient;
import com.newuniverse.nusmp.client.gacha.GachaStarConfig;
import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaNet;
import com.newuniverse.nusmp.gacha.GachaPool;
import com.newuniverse.nusmp.gacha.GachaRules;
import com.newuniverse.nusmp.gacha.GachaStageRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why (7.46.0, owner: "Build it like this"): the new Unlimited Gacha menu and the show after a roll. It only asks and draws: the server decides every roll, price and follower, exactly as for the old menu (which stays behind the
 * client setting gachaNewMenu). Everything is drawn by {@link GachaPages} at 480 x 270 units scaled to the window, so it looks the same at every GUI size. Cost: at most about 3,500 quads per frame and one card face read per
 * frame, only for the player looking at it; packets: the same small asks as before, at most two per second.
 */
public final class GachaMenuScreen extends Screen {
    private static final String[] GROUPS = {"All", "Relics", "Minecraft", "Tensura", "Mod items", "Passive cores", "Hero weapons", "Beast Wills"}, KIND = {"Relic", "Minecraft item", "Tensura item", "", "Passive core", "Hero weapon", "Beast Will"};
    private static final String[] ROLE = {"Warrior", "Mage", "Archer", "Tank", "Healer"};

    private final GachaMenuCanvas canvas = new GachaMenuCanvas();
    private final GachaModel m = new GachaModel();
    private final GachaPages pages = new GachaPages(canvas, m);
    private final Map<Integer, Integer> asks = new LinkedHashMap<>();      // the server takes one ask per half second: the newest of each kind waits here
    private GachaWish wish;
    private float s = 1, ox, oy;
    private double still = -1, heldSince = -1, coolUntil, lastClick;
    private int lastCard = -1, sinceAsk = 20;
    private boolean dragging, opened;

    public GachaMenuScreen() { super(Component.literal("Unlimited Gacha")); }

    private static double now() { return System.nanoTime() / 1e9; }

    @Override protected void init() {
        s = Math.min(width / GachaInk.W, height / GachaInk.H); ox = (width - GachaInk.W * s) / 2; oy = (height - GachaInk.H * s) / 2;
        pages.k.left = -ox / s; pages.k.top = -oy / s; pages.k.right = GachaInk.W + ox / s; pages.k.bottom = GachaInk.H + oy / s;
        if (opened) return;
        opened = true; pages.since = now(); view(GachaClient.view());
        List<GachaModel.Group> l = new ArrayList<>();
        for (String g : GROUPS) l.add(new GachaModel.Group(g, GachaPool.all().stream().filter(e -> g.equals("All") || g.equals(e.group())).map(GachaPool.Entry::stack).toList()));
        pages.groups = l;
        if (wish == null) GachaSounds.cue("open", 1);
    }

    /** The server's newest numbers. */
    public void view(GachaNet.View v) {
        if (v == null) return;
        GachaNet.More x = v.more(); GachaStageRules.Stage st = GachaStageRules.Stage.values()[Math.min(x.stage(), GachaStageRules.Stage.values().length - 1)]; int n = GachaCards.ALL.size(), k = Math.min(n, v.slots().size());
        m.ultimate = st == GachaStageRules.Stage.ULTIMATE; m.density = Math.max(1, Math.min(6, v.density())); m.best = Math.min(GachaRules.cap(v.density()), x.ceiling()); m.rolls = Math.max(0, v.rollsLeft()); m.rollCap = x.dailyCap(); m.shards = v.shards(); m.tenPays = x.tenPays(); m.wide = v.wide();
        m.mana = x.mana(); m.maxMana = x.maxMana(); m.cost1 = x.cost1(); m.cost10 = x.cost10(); m.rates = GachaStageRules.rates(st); m.wip = NUConfig.GACHA_WIP_CARDS.get(); coolUntil = now() + v.cooldownSecs();
        int[][] every = GachaStageRules.pity(st);
        if (every.length == 0) m.pity = new int[][]{{6, v.pityUr(), GachaRules.UR_HARD_PITY}, {7, v.pitySur(), GachaRules.SUR_HARD_PITY}};
        else { m.pity = new int[every.length][]; for (int i = 0; i < every.length; i++) m.pity[i] = new int[]{every[i][0], i < x.pity().size() ? x.pity().get(i) : 0, every[i][1]}; }
        m.stars = new int[n]; m.recover = new int[n]; m.active = new boolean[n]; java.util.Arrays.fill(m.stars, -1);
        for (int i = 0; i < k; i++) { GachaNet.Slot c = v.slots().get(i); m.stars[i] = c.stars(); m.recover[i] = c.recoverSecs(); m.active[i] = c.active(); }
        if (!asks.containsKey(GachaNet.SELECT)) m.selected = Math.max(0, Math.min(n - 1, v.selected()));
        if (!asks.containsKey(GachaNet.ORDER)) m.order = v.order();
    }

    /** Plays the show for a roll the server has decided. */
    public void show(GachaNet.Reveal r) { still = -1; wish = new GachaWish(r.results().stream().map(GachaMenuScreen::win).toList(), GachaStarConfig.reduced(), now()); pages.sheet = -1; heldSince = -1; }
    private static GachaWish.Win win(GachaNet.Result r) {
        if (r.card() >= 0 && r.card() < GachaCards.ALL.size()) { GachaCards.Card c = GachaCards.ALL.get(r.card()); return new GachaWish.Win(r.rarity(), r.card(), r.got(), c.name(), ROLE[c.role()] + "  -  Level " + c.level(), null, 1, false); }
        ItemStack st = r.stack(); int cut = r.name().indexOf(": ");
        if (r.rarity() == GachaWish.EX && cut > 0) return new GachaWish.Win(r.rarity(), -1, 3, r.name().substring(0, cut), r.name().substring(cut + 2), st, 1, false);      // the Genesis Draw keeps its show although its prize is a vanilla item
        String space = BuiltInRegistries.ITEM.getKey(st.getItem()).getNamespace(), group = "";
        for (GachaPool.Entry e : GachaPool.all()) if (ItemStack.isSameItem(e.stack(), st)) { group = e.group(); break; }
        String kind = ""; for (int i = 0; i < KIND.length; i++) if (GROUPS[i + 1].equals(group)) kind = KIND[i];
        return new GachaWish.Win(r.rarity(), -1, 3, st.isEmpty() ? r.name() : st.getHoverName().getString(), kind, st, st.getCount(), space.equals("minecraft"));
    }
    /** For the test pictures: the show of {@code r}, standing still {@code t} seconds after {@code clicks} clicks. */
    public void jump(GachaNet.Reveal r, int clicks, double t) { show(r); still = now(); double at = still - t; wish = new GachaWish(wish.wins, false, at); if (clicks > 90) wish.skip(at); else for (int i = 0; i < clicks; i++) wish.click(at); }
    /** For the test pictures: a page, and the abilities of a card (-1 = none). */
    public void page(int tab, int sheet) { wish = null; still = -1; pages.tab = tab; pages.since = now() - 5; pages.sheet = -1; if (sheet >= 0) pages.openSheet(sheet, now() - 5); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float p) { }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mx, int my, float p) {
        double t = still >= 0 ? still : now(); pages.mx = (mx - ox) / s; pages.my = (my - oy) / s; m.free = minecraft.player != null && minecraft.player.isCreative(); m.cooldown = (int) Math.ceil(Math.max(0, coolUntil - t)); m.music = GachaStarConfig.music(); m.sounds = GachaStarConfig.sounds();
        canvas.begin(g, s, ox, oy);
        if (wish != null) {
            for (GachaWish.Cue c : wish.tick(t)) GachaSounds.cue(c.name(), c.pitch());
            if (heldSince >= 0 && t - heldSince >= GachaWish.HOLD && !wish.over()) { wish.skip(t); heldSince = -1; }
            pages.wish(wish, t);
        } else pages.menu(t);
        canvas.end(); super.render(g, mx, my, p);
        if (pages.hoverItem instanceof ItemStack st && !st.isEmpty()) g.renderTooltip(font, st, mx, my); else if (!pages.tip.isEmpty()) g.renderComponentTooltip(font, pages.tip.stream().map(x -> (Component) Component.literal(x)).toList(), mx, my);
    }

    @Override public void tick() {
        if (minecraft.player == null || !minecraft.player.isAlive()) { onClose(); return; }
        for (int i = 0; i < m.recover.length; i++) if (m.recover[i] > 0 && minecraft.player.tickCount % 20 == 0) m.recover[i]--;
        if (++sinceAsk > 11 && !asks.isEmpty()) { var e = asks.entrySet().iterator().next(); asks.remove(e.getKey()); sinceAsk = 0; PacketDistributor.sendToServer(new GachaNet.Req(e.getKey(), e.getValue())); }
    }
    private void ask(int kind, int arg) { asks.put(kind, arg); }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (b != 0) return super.mouseClicked(x, y, b);
        float vx = (float) (x - ox) / s, vy = (float) (y - oy) / s; double t = now();
        if (wish != null && !wish.over()) { heldSince = t; return true; }
        if (wish == null && pages.drag(vx, vy, false)) { dragging = true; return true; }
        int hit = pages.hit(vx, vy);
        if (hit >= 0) act(hit / 1000, hit % 1000, t);
        return true;
    }
    @Override public boolean mouseReleased(double x, double y, int b) { dragging = false; if (b == 0 && heldSince >= 0 && wish != null && !wish.over()) wish.click(now()); heldSince = -1; return super.mouseReleased(x, y, b); }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { return dragging ? pages.drag((float) (x - ox) / s, (float) (y - oy) / s, true) : super.mouseDragged(x, y, b, dx, dy); }
    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (wish == null) pages.wheel((float) dy); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        double t = now();
        if (key == 256) {
            if (wish != null) { if (wish.over()) back(t); else wish.skip(t); return true; }
            if (pages.sheet >= 0) { pages.sheet = -1; return true; }
        }
        if ((key == 32 || key == 257) && wish != null) { if (wish.over()) back(t); else wish.click(t); return true; }      // space and enter: the show can be followed without a mouse
        return super.keyPressed(key, scan, mods);
    }
    private void back(double t) { wish = null; pages.since = t; }

    private void act(int what, int arg, double t) {
        switch (what) {
            case GachaPages.TAB -> { if (pages.tab != arg) { pages.tab = arg; pages.since = t; pages.scroll = 0; GachaSounds.cue("tab", 1); } }
            case GachaPages.ROLL, GachaPages.AGAIN -> { int n = arg > 1 ? 10 : 1; if (m.blocked(n) == null) ask(n > 1 ? GachaNet.ROLL10 : GachaNet.ROLL, 0); }
            case GachaPages.WIDE -> { ask(GachaNet.WIDE, 0); GachaSounds.cue("tab", 1.1f); }
            case GachaPages.CARD -> { if (arg == lastCard && t - lastClick < .45) { pages.openSheet(arg, t); lastCard = -1; } else { lastCard = arg; lastClick = t; } if (m.selected != arg) { m.selected = arg; ask(GachaNet.SELECT, arg); GachaSounds.cue("flip", 1); } }
            case GachaPages.SUMMON -> { if (m.owns(arg)) ask(m.out(arg) ? GachaNet.RECALL : GachaNet.SUMMON, arg); }
            case GachaPages.ORDER -> { m.order = arg; ask(GachaNet.ORDER, arg); GachaSounds.cue("tab", 1); }
            case GachaPages.SHEET -> { pages.openSheet(arg, t); GachaSounds.cue("tab", 1); }
            case GachaPages.FILTER -> { pages.filter = arg - 1; pages.scroll = 0; pages.since = t - 1; GachaSounds.cue("tab", 1); }
            case GachaPages.GROUP -> { pages.group = arg; pages.scroll = 0; GachaSounds.cue("tab", 1); }
            case GachaPages.DONE -> back(t);
            case GachaPages.CLOSE -> pages.sheet = -1;
            case GachaPages.MUSIC -> GachaStarConfig.turn(GachaStarConfig.MUSIC);
            case GachaPages.SOUNDS -> { GachaStarConfig.turn(GachaStarConfig.SOUNDS); GachaSounds.cue("tab", 1); }
            default -> { }
        }
    }
}
