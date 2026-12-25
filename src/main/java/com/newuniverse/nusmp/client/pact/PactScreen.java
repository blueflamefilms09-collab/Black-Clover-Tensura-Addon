package com.newuniverse.nusmp.client.pact;

import com.newuniverse.nusmp.skill.pact.PactDeal;
import com.newuniverse.nusmp.skill.pact.PactGood;
import com.newuniverse.nusmp.skill.pact.PactRules;
import com.newuniverse.nusmp.skill.pact.PactWords;
import com.newuniverse.nusmp.skill.pact.PactWorth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The open scroll of Silver Tongue (parchment) and Mephisto (burnt black): one screen class with two skins (pack, "The scroll screens"). Pages: the Deals home, the Deal Desk (what they give, what they get, the scale,
 * the switches, the one honest sentence, Write the book), the Contract Book (with End, Take back, Write again) and the Voice and help page. It is always open (no rolling up), and it scales down as a whole in a small
 * window. Every press is only an ask: the server decides. No typing of ids anywhere: every good is picked from a list. Not seen in a running game by its author.
 */
public class PactScreen extends Screen {
    public static final int DESK = 1, LIST = 2, END = 4, HOME = 0, VOICE = 3;

    private final PactArt.Skin skin;
    private final boolean maker;
    private int page, voice, lang, vol;
    private boolean offers;
    private int scroll;
    private long opened;
    private float sc = 1f, ox, oy;
    private double mxL, myL;

    // the desk
    private static final class Entry { PactGood good; int slot = -1; String label = ""; }
    private final List<Entry> gives = new ArrayList<>(), gets = new ArrayList<>();
    private String title = "", target = "", print = "";
    private int hoursStep, way, task;
    private static final String[] TASK_MOB = {"", "minecraft:zombie", "minecraft:skeleton", "minecraft:creeper", "minecraft:spider", "minecraft:enderman", "minecraft:blaze"};
    private static final int[] TASK_N = {0, 10, 10, 10, 10, 5, 10};
    private boolean noViolence, oneTime;
    private static final long[] HOURS = {0, 1, 6, 24, 72, 168, 720};
    private int focus = -1;                       // 0 title, 1 target, 2 print
    private boolean printOpen;

    // the picker overlay
    private record Row(String label, String sub, Runnable pick) {}
    private String overlayTitle = "";
    private List<Row> rows = List.of();
    private int overlayScroll;
    private boolean overlayAmount;
    private Supplier<String> amountLabel;
    private int amount, amountMin, amountMax;
    private Runnable amountOk;

    private final List<Object[]> hits = new ArrayList<>();       // {x, y, w, h, Runnable}

    public PactScreen(int page, boolean ultimate, boolean maker, int voice, int lang, int vol, boolean offersOff) {
        super(Component.literal(ultimate ? "Mephisto" : "Silver Tongue"));
        this.skin = PactArt.skin(ultimate);
        this.maker = maker;
        this.page = page == END ? LIST : page;
        this.endOnly = page == END;
        this.voice = voice; this.lang = lang; this.vol = vol; this.offers = !offersOff;
    }

    private boolean endOnly;

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    protected void init() {
        opened = System.currentTimeMillis();
        PactClient.ask("desk");
        PactClient.ask("list");
    }

    // ------------------------------------------------------------------ layout helpers

    private boolean inOverlay;

    private void hit(int x, int y, int w, int h, Runnable r) { (inOverlay ? overlayHits : hits).add(new Object[]{x, y, w, h, r}); }

    private boolean over(int x, int y, int w, int h) { return mxL >= x && mxL < x + w && myL >= y && myL < y + h; }

    private boolean button(GuiGraphics g, int x, int y, int x2, int y2, String label, int fill, boolean enabled, Runnable r) {
        boolean hot = enabled && over(x, y, x2 - x, y2 - y);
        boolean down = hot && mouseDown;
        PactArt.raised(g, x, y, x2, y2, enabled ? (hot ? PactArt.lighten(fill, 24) : fill) : 0xFF6A6258, down);
        PactArt.centered(g, font, label, (x + x2) / 2, y + (y2 - y - 8) / 2 + (down ? 1 : 0), enabled ? skin.buttonText() : 0xFFB8B0A4, false);
        if (enabled && r != null && (inOverlay || open())) hit(x, y, x2 - x, y2 - y, r);
        return hot;
    }

    private boolean mouseDown;

    private boolean open() { return !overlayActive(); }

    private boolean overlayActive() { return !rows.isEmpty() || overlayAmount; }

    private int ink() { return skin.ink(); }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, skin.ultimate() ? 0xE0060208 : 0xC00C0F18);
        sc = Math.min(2.5f, Math.min((width - 4) / (float) PactArt.W, (height - 4) / (float) PactArt.H));   // the scroll fills the window (up to 2.5x), so the small text stays readable
        ox = (width - PactArt.W * sc) / 2f; oy = (height - PactArt.H * sc) / 2f;
        mxL = (mx - ox) / sc; myL = (my - oy) / sc;
        hits.clear();
        overlayHits.clear();
        long ticks = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        float fade = Math.min(1f, (System.currentTimeMillis() - opened) / 150f);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(sc, sc, 1f);
        g.setColor(1f, 1f, 1f, fade);
        PactArt.paper(g, skin, ticks);
        PactArt.rods(g, skin, ticks);
        if (skin.ultimate() && !PactArt.fewer()) PactArt.blood(g, ticks);
        g.setColor(1f, 1f, 1f, 1f);
        g.enableScissor((int) Math.floor(ox + 34 * sc), (int) Math.floor(oy + 8 * sc), (int) Math.ceil(ox + 350 * sc), (int) Math.ceil(oy + 226 * sc));   // screen coordinates: the scissor ignores the pose, so the scale and offset are applied by hand   // nothing may be drawn outside the paper: everything below is cut at its edge
        header(g);
        switch (page) {
            case DESK -> desk(g, ticks);
            case LIST -> list(g);
            case VOICE -> voicePage(g);
            default -> home(g, ticks);
        }
        if (skin.ultimate() && page != DESK) eye(g);
        long since = System.currentTimeMillis() - PactClient.toastAt;
        if (since < 4000 && !PactClient.toast.isEmpty()) {
            String tt = font.plainSubstrByWidth(PactClient.toast, 280);
            int w = font.width(tt) + 12;
            PactArt.raised(g, PactArt.W / 2 - w / 2, 207, PactArt.W / 2 + w / 2, 221, skin.ultimate() ? 0xFF5A1020 : 0xFF7A3A22, false);
            PactArt.centered(g, font, tt, PactArt.W / 2, 211, 0xFFFFF0D8, false);
        }
        if (overlayActive()) overlay(g);
        g.disableScissor();
        g.pose().popPose();
    }

    private void header(GuiGraphics g) {
        if (skin.ultimate()) {
            PactArt.big(g, font, "MEPHISTO", PactArt.W / 2, 14, 2f, 0xFFFFE2BC);
            PactArt.centered(g, font, "Maestro of Bargains", PactArt.W / 2, 31, 0xFFFF5C54, false);
        } else {
            PactArt.big(g, font, "Silver Tongue", PactArt.W / 2, 14, 2f, 0xFFCE1E26);
        }
        int ty = skin.ultimate() ? 43 : 38;
        g.fill(72, ty - 1, PactArt.W - 72, ty, skin.trim());
        g.fill(72, ty, PactArt.W - 72, ty + 1, PactArt.darken(skin.trim(), 60));
        for (int x : new int[]{72, PactArt.W - 72}) { g.fill(x - 3, ty - 1, x + 3, ty + 1, skin.trim()); g.fill(x - 1, ty - 3, x + 1, ty + 3, skin.trim()); }
        if (page != HOME) button(g, 40, 14, 78, 26, "< Deals", skin.button(), true, () -> { page = HOME; endOnly = false; });
    }

    // ------------------------------------------------------------------ the Deals home

    private void home(GuiGraphics g, long ticks) {
        String[][] modes = {{"deal_creation", "Make a Deal"}, {"contract_book", "Contract Book"}, {"end_deal", "End a Deal"}, {"storage", "Storage"}};
        Runnable[] acts = {() -> { if (maker) { page = DESK; } else PactClient.toast("Only a deal maker can write a book."); }, () -> { page = LIST; endOnly = false; scroll = 0; },
                () -> { page = LIST; endOnly = true; scroll = 0; }, () -> Minecraft.getInstance().setScreen(new PactVaultScreen(skin.ultimate()))};
        int y = skin.ultimate() ? 65 : 62, f = PactArt.frame(ticks);
        for (int i = 0; i < modes.length; i++) {
            int x = 124 + 42 * i;
            String n = modes[i][0] + (skin.ultimate() && i < 4 ? "_mephisto" : "");
            ResourceLocation icon = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/silver_tongue/icons/" + n + ".png");   // a copy without the animation .mcmeta: the game cut the strip to one frame and smeared the rest into stripes
            boolean hot = over(x - 15, y - 15, 30, 30);
            g.blit(PactArt.smooth(icon), x - 15, y - 15 - (hot ? 1 : 0), 30, 30, 0f, (float) (f * 64), 64, 64, 64, 64 * PactArt.FRAMES);
            String[] words = modes[i][1].split(" ", 2);
            PactArt.small(g, font, words[0], x, y + 17, 0.85f, ink());
            if (words.length > 1) PactArt.small(g, font, words[1], x, y + 25, 0.85f, ink());
            hit(x - 18, y - 16, 36, 46, acts[i]);
        }
        PactArt.sunk(g, skin, 50, 143, PactArt.W - 50, 191);
        String[] h = PactClient.help();
        PactArt.text(g, font, "Make a Deal", 60, 148, ink(), skin.ultimate());
        List<net.minecraft.util.FormattedCharSequence> l0 = font.split(Component.literal(h[0].substring(13)), 268), l1 = font.split(Component.literal(h[1]), 268);
        for (int i = 0; i < Math.min(2, l0.size()); i++) g.drawString(font, l0.get(i), 60, 159 + i * 9, ink(), false);
        if (!l1.isEmpty()) g.drawString(font, l1.get(0), 60, 178, ink(), false);
        CompoundTag d = PactClient.desk;
        if (d.contains("running")) {
            PactArt.text(g, font, "Deals  " + d.getInt("running") + " of " + d.getInt("limit"), 60, 197, ink(), skin.ultimate());
            PactArt.text(g, font, "Power from deals  " + Math.round(d.getDouble("power")) + " %", 150, 197, ink(), skin.ultimate());
        }
        button(g, PactArt.W - 100, 194, PactArt.W - 52, 206, "Voice  ?", skin.button(), true, () -> page = VOICE);
    }

    // ------------------------------------------------------------------ the Deal Desk

    private Map<String, Integer> rankMap() {
        Map<String, Integer> m = new HashMap<>();
        for (Tag t : PactClient.desk.getList("skills", Tag.TAG_COMPOUND)) m.put(((CompoundTag) t).getString("id"), ((CompoundTag) t).getInt("rank"));
        for (Tag t : PactClient.peek.getList("skills", Tag.TAG_COMPOUND)) m.put(((CompoundTag) t).getString("id"), ((CompoundTag) t).getInt("rank"));
        return m;
    }

    private static String nameOfId(String id) {
        for (Tag t : PactClient.desk.getList("skills", Tag.TAG_COMPOUND)) if (((CompoundTag) t).getString("id").equals(id)) return ((CompoundTag) t).getString("name");
        for (Tag t : PactClient.peek.getList("skills", Tag.TAG_COMPOUND)) if (((CompoundTag) t).getString("id").equals(id)) return ((CompoundTag) t).getString("name");
        return id.contains(":") ? id.substring(id.indexOf(':') + 1).replace('_', ' ') : id;
    }

    private static List<PactGood> goods(List<Entry> l) { List<PactGood> o = new ArrayList<>(); for (Entry e : l) o.add(e.good); return o; }

    private void desk(GuiGraphics g, long ticks) {
        if (!maker) { PactArt.centered(g, font, "Only a deal maker can write a book.", PactArt.W / 2, 100, ink(), skin.ultimate()); return; }
        side(g, 46, "They give", gives, true);
        side(g, PactArt.W - 134, "They get", gets, false);
        Map<String, Integer> ranks = rankMap();
        java.util.function.Function<String, PactRules.Rank> rank = id -> { Integer r = ranks.get(id); return r == null ? PactRules.Rank.COMMON : PactRules.Rank.values()[Math.max(0, Math.min(3, r))]; };
        double a = PactWorth.side(goods(gives), rank, 1e6), b = PactWorth.side(goods(gets), rank, 1e6), bal = PactRules.balance(a, b);
        PactArt.scale(g, skin, 144, 46, 96, bal, ticks);
        String verdict = gives.isEmpty() && gets.isEmpty() ? "Add something to each side." : PactRules.needsSecondYes(a, b) ? "They are being robbed!" : bal > 0.5 ? "You are being generous." : "A fair deal.";
        PactArt.centered(g, font, verdict, PactArt.W / 2, 139, PactRules.needsSecondYes(a, b) ? skin.accent() : ink(), skin.ultimate());
        if (skin.ultimate()) eye(g);
        // the switches
        String[] names = {"Time limit" + (hoursStep > 0 ? ": " + PactWords.duration(HOURS[hoursStep]).substring(4) : ""), "No violence", "Way out" + (way > 0 ? ": " + new String[]{"", "you", "them", "both"}[way] : ""), "One time"};
        boolean[] on = {hoursStep > 0, noViolence, way > 0, oneTime};
        button(g, 244, 193, 340, 205, font.plainSubstrByWidth(task == 0 ? "Task: none" : "Task: " + TASK_N[task] + " " + TASK_MOB[task].substring(10), 88), skin.button(), true, () -> task = (task + 1) % TASK_MOB.length);
        Runnable[] acts = {() -> hoursStep = (hoursStep + 1) % HOURS.length, () -> noViolence = !noViolence, () -> way = (way + 1) % 4, () -> oneTime = !oneTime};
        for (int i = 0; i < 4; i++) {
            int x = 50 + i * 74;
            PactArt.sunk(g, skin, x, 152, x + 9, 161);
            if (on[i]) { g.fill(x + 2, 154, x + 7, 159, skin.ultimate() ? 0xFFFF2A3E : 0xFFE21828); }
            PactArt.text(g, font, font.plainSubstrByWidth(names[i], 60), x + 13, 153, ink(), skin.ultimate());
            hit(x, 150, 70, 12, acts[i]);
        }
        String sentence = PactWords.sentence(draftForSentence(), PactScreen::nameOfId);
        PactArt.centered(g, font, font.plainSubstrByWidth(sentence, 290), PactArt.W / 2, 167, ink(), skin.ultimate());
        // title and target
        field(g, 50, 176, 130, 188, title.isEmpty() && focus != 0 ? "Title (optional)" : title, focus == 0, 0);
        field(g, 50, 190, 130, 202, target.isEmpty() && focus != 1 ? "For (empty = anybody)" : target, focus == 1, 1);
        button(g, 140, 177, 236, 201, "Write the book", skin.accent() == 0xFFFF5458 ? 0xFFC4182C : 0xFFB01A22, !gives.isEmpty() || !gets.isEmpty(), this::writeBook);
        button(g, 244, 177, 304, 190, "Fine print", skin.button(), true, () -> { printOpen = true; focus = 2; });
        PactArt.text(g, font, "Your name goes in first.", 140, 206, ink(), skin.ultimate());
        if (printOpen) printBox(g);
    }

    private void field(GuiGraphics g, int x, int y, int x2, int y2, String text, boolean focused, int id) {
        PactArt.sunk(g, skin, x, y, x2, y2);
        boolean placeholder = (id == 0 && title.isEmpty() || id == 1 && target.isEmpty()) && !focused;
        PactArt.text(g, font, font.plainSubstrByWidth(text + (focused && System.currentTimeMillis() / 400 % 2 == 0 ? "_" : ""), x2 - x - 6), x + 3, y + 2, placeholder ? skin.soft() : ink(), skin.ultimate());
        hit(x, y, x2 - x, y2 - y, () -> focus = id);
    }

    private void printBox(GuiGraphics g) {
        g.fill(60, 70, 324, 150, 0xEE120A06);
        PactArt.raised(g, 60, 70, 324, 150, skin.ultimate() ? 0xFF2A0C14 : 0xFF5A3A1E, false);
        PactArt.text(g, font, "Fine print (plain text, at most " + PactDeal.MAX_PRINT + " letters)", 68, 76, 0xFFFFF0D8, false);
        List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(print + (System.currentTimeMillis() / 400 % 2 == 0 ? "_" : "")), 240);
        for (int i = 0; i < Math.min(5, ls.size()); i++) g.drawString(font, ls.get(i), 68, 90 + i * 10, 0xFFFFFFFF, false);
        button(g, 270, 132, 316, 144, "Done", skin.button(), true, () -> { printOpen = false; focus = -1; });
    }

    private void side(GuiGraphics g, int x, String head, List<Entry> list, boolean theyGive) {
        PactArt.sunk(g, skin, x, 47, x + 88, 143);
        PactArt.centered(g, font, head, x + 44, 52, ink(), skin.ultimate());
        for (int i = 0; i < list.size() && i < 5; i++) {
            Entry e = list.get(i);
            PactArt.text(g, font, font.plainSubstrByWidth(e.label, 72), x + 6, 64 + i * 11, ink(), skin.ultimate());
            int idx = i;
            PactArt.text(g, font, "x", x + 80, 64 + i * 11, skin.accent(), false);
            hit(x + 76, 62 + i * 11, 10, 11, () -> list.remove(idx));
        }
        button(g, x + 8, 123, x + 80, 137, "+ add", skin.button(), list.size() < PactDeal.MAX_GOODS && list.size() < 5, () -> addMenu(list, theyGive));
    }

    private PactDeal draftForSentence() {
        PactDeal d = new PactDeal(java.util.UUID.randomUUID());
        d.makerName = PactClient.desk.getString("name");
        for (Entry e : gives) d.targetGives.add(e.good);
        for (Entry e : gets) d.targetGets.add(e.good);
        return d;
    }

    private void eye(GuiGraphics g) {
        int cx = page == DESK ? 192 : 340, cy = page == DESK ? 56 : 62;
        double dx = mxL - cx, dy = myL - cy, l = Math.max(1.0, Math.hypot(dx, dy)), k = Math.min(1.0, l / 60.0);
        boolean idle = System.currentTimeMillis() - lastMove > 5000;
        boolean blink = System.currentTimeMillis() / 100 % 60 == 0 || idle;
        PactArt.eye(g, cx, cy, PactArt.fewer() ? 0 : dx / l * k, PactArt.fewer() ? 0 : dy / l * k, blink);
    }

    private long lastMove = System.currentTimeMillis();

    @Override public void mouseMoved(double x, double y) { lastMove = System.currentTimeMillis(); super.mouseMoved(x, y); }

    // ------------------------------------------------------------------ picking goods

    private void addMenu(List<Entry> list, boolean theyGive) {
        List<Row> r = new ArrayList<>();
        r.add(new Row("A skill", theyGive ? "one the partner has" : "one you have", () -> skillMenu(list, theyGive)));
        r.add(new Row("An attribute", "a share of health, magicule ...", () -> attributeMenu(list)));
        r.add(new Row("An item", theyGive ? "a kind of item they bring" : "from your inventory", () -> itemMenu(list, theyGive)));
        if (!theyGive) r.add(new Row("Deal power", "a share of your power from deals", () -> amountMenu("Deal power: % of yours", 1, 50, 10, v -> addGood(list, PactGood.dealPower(v), v + " % deal power"))));
        showRows("Add what?", r);
    }

    private void showRows(String t, List<Row> r) { overlayTitle = t; rows = r; overlayScroll = 0; overlayAmount = false; }

    private void closeOverlay() { rows = List.of(); overlayAmount = false; }

    private void addGood(List<Entry> list, PactGood good, String label) {
        Entry e = new Entry(); e.good = good; e.label = label;
        list.add(e);
        closeOverlay();
    }

    private void skillMenu(List<Entry> list, boolean theyGive) {
        ListTag sk = theyGive ? PactClient.peek.getList("skills", Tag.TAG_COMPOUND) : PactClient.desk.getList("skills", Tag.TAG_COMPOUND);
        if (theyGive && PactClient.peek.getList("skills", Tag.TAG_COMPOUND).isEmpty()) {
            PactClient.toast("Write the partner's name first, then add a skill they have.");
            closeOverlay();
            return;
        }
        String[] ranks = {"Common", "Extra", "Unique", "Ultimate"};
        List<Row> r = new ArrayList<>();
        for (Tag t : sk) {
            CompoundTag c = (CompoundTag) t;
            String id = c.getString("id"), nm = c.getString("name");
            r.add(new Row(nm, ranks[Math.max(0, Math.min(3, c.getInt("rank")))], () -> howMenu(list, id, nm)));
        }
        if (r.isEmpty()) { PactClient.toast("No skill to trade."); closeOverlay(); return; }
        showRows("Which skill?", r);
    }

    private void howMenu(List<Entry> list, String id, String nm) {
        PactRules.How[] hows = PactRules.How.values();
        String[] label = {"Copy", "Lend", "Give"}, sub = {"both have it", "you cannot use it meanwhile", "you lose it for good"};
        List<Row> r = new ArrayList<>();
        for (int i = 0; i < hows.length; i++) { PactRules.How h = hows[i]; int ii = i; r.add(new Row(label[i], sub[i], () -> addGood(list, PactGood.skill(id, h, HOURS[hoursStep]), nm + " (" + label[ii].toLowerCase() + ")"))); }
        showRows(nm + ":", r);
    }

    private void attributeMenu(List<Entry> list) {
        List<Row> r = new ArrayList<>();
        for (PactGood.Attr a : PactGood.Attr.values()) r.add(new Row(PactWords.attrName(a.id()), "percent of the giver's", () -> amountMenu(PactWords.attrName(a.id()) + ": % of the giver's", 1, 50, 5, v -> addGood(list, PactGood.attribute(a, v, HOURS[hoursStep]), v + " % " + PactWords.attrName(a.id())))));
        showRows("Which attribute?", r);
    }

    private void itemMenu(List<Entry> list, boolean theyGive) {
        List<Row> r = new ArrayList<>();
        for (Tag t : PactClient.desk.getList("items", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            int slot = c.getInt("slot"), have = c.getInt("count");
            String nm = c.getString("name");
            r.add(new Row(nm, "x" + have, () -> amountMenu(nm + ": how many?", 1, Math.max(1, have), Math.min(have, 1), v -> {
                Entry e = new Entry();
                net.minecraft.world.item.ItemStack st = Minecraft.getInstance().player == null ? net.minecraft.world.item.ItemStack.EMPTY : Minecraft.getInstance().player.getInventory().getItem(slot);
                String id = st.isEmpty() ? "minecraft:air" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
                e.good = PactGood.item(id, v, ""); e.slot = theyGive ? -1 : slot; e.label = v + " x " + nm;
                list.add(e); closeOverlay();
            })));
        }
        if (r.isEmpty()) { PactClient.toast("Your inventory is empty."); closeOverlay(); return; }
        showRows("Which item?", r);
    }

    private void amountMenu(String label, int min, int max, int start, java.util.function.IntConsumer ok) {
        amountMin = min; amountMax = max; amount = Math.max(min, Math.min(max, start));
        overlayTitle = label; overlayAmount = true; rows = List.of(new Row("", "", null));
        amountLabel = () -> String.valueOf(amount);
        amountOk = () -> ok.accept(amount);
    }

    private void overlay(GuiGraphics g) {
        inOverlay = true;
        try {
            overlayBody(g);
        } finally {
            inOverlay = false;
        }
    }

    private void overlayBody(GuiGraphics g) {
        g.fill(0, 0, PactArt.W, PactArt.H, 0x99000000);
        int x = 96, y = 52, x2 = PactArt.W - 96, y2 = 188;
        PactArt.raised(g, x, y, x2, y2, skin.ultimate() ? 0xFF2A0C14 : 0xFF6A4524, false);
        PactArt.centered(g, font, overlayTitle, PactArt.W / 2, y + 6, 0xFFFFF0D8, false);
        if (overlayAmount) {
            PactArt.big(g, font, amountLabel.get(), PactArt.W / 2, y + 40, 2.5f, 0xFFFFFFFF);
            int[] steps = {-10, -5, -1, 1, 5, 10};
            for (int i = 0; i < steps.length; i++) { int s = steps[i]; button(g, x + 12 + i * 28, y + 74, x + 36 + i * 28, y + 88, (s > 0 ? "+" : "") + s, skin.button(), true, () -> amount = Math.max(amountMin, Math.min(amountMax, amount + s))); }
            button(g, x + 12, y2 - 22, x + 76, y2 - 8, "OK", skin.accent() == 0xFFFF5458 ? 0xFFC4182C : 0xFFB01A22, true, () -> { Runnable ok = amountOk; if (ok != null) ok.run(); });
            button(g, x2 - 76, y2 - 22, x2 - 12, y2 - 8, "Back", skin.button(), true, this::closeOverlay);
            return;
        }
        int shown = 7;
        for (int i = 0; i < shown; i++) {
            int idx = overlayScroll + i;
            if (idx >= rows.size()) break;
            Row row = rows.get(idx);
            int ry = y + 20 + i * 14;
            boolean hot = over(x + 8, ry, x2 - x - 16, 13);
            g.fill(x + 8, ry, x2 - 8, ry + 13, hot ? 0x66FFFFFF : 0x33000000);
            PactArt.text(g, font, font.plainSubstrByWidth(row.label(), 110), x + 12, ry + 3, 0xFFFFF0D8, false);
            PactArt.text(g, font, font.plainSubstrByWidth(row.sub(), 60), x2 - 12 - Math.min(60, font.width(row.sub())), ry + 3, 0xFFD6B98C, false);
            hit(x + 8, ry, x2 - x - 16, 13, row.pick());
        }
        if (rows.size() > shown) PactArt.centered(g, font, (overlayScroll + 1) + "-" + Math.min(rows.size(), overlayScroll + shown) + " of " + rows.size() + "  (mouse wheel)", PactArt.W / 2, y2 - 22, 0xFFD6B98C, false);
        button(g, x2 - 56, y2 - 16, x2 - 8, y2 - 4, "Back", skin.button(), true, this::closeOverlay);
    }

    private final List<Object[]> overlayHits = new ArrayList<>();

    // ------------------------------------------------------------------ the Contract Book

    private List<CompoundTag> deals() {
        List<CompoundTag> out = new ArrayList<>();
        for (Tag t : PactClient.list.getList("deals", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (endOnly && !(c.getString("status").equals("RUNNING") && c.getBoolean("mayEnd"))) continue;
            out.add(c);
        }
        return out;
    }

    private void list(GuiGraphics g) {
        PactArt.centered(g, font, endOnly ? "End a Deal" : "Contract Book", PactArt.W / 2, 50, ink(), skin.ultimate());
        PactArt.sunk(g, skin, 46, 60, PactArt.W - 46, 190);
        List<CompoundTag> ds = deals();
        if (ds.isEmpty()) PactArt.centered(g, font, endOnly ? "No deal here has a way out for you." : "No deals yet.", PactArt.W / 2, 120, skin.soft(), false);
        for (int i = 0; i < 5; i++) {
            int idx = scroll + i;
            if (idx >= ds.size()) break;
            CompoundTag c = ds.get(idx);
            int y = 76 + i * 24;
            PactArt.text(g, font, font.plainSubstrByWidth(c.getString("title"), 230), 56, y - 8, ink(), skin.ultimate());
            String status = switch (c.getString("status")) {
                case "RUNNING" -> c.getInt("faults") > 0 ? "running, warned" : "running" + (c.getLong("left") >= 0 ? ", " + left(c.getLong("left")) + " left" : "");
                case "OPEN" -> "book not signed yet";
                case "KEPT" -> "kept"; case "BROKEN" -> "broken" + (c.getDouble("debt") > 0 ? ", debt " + Math.round(c.getDouble("debt")) : ""); case "ENDED" -> "ended";
                case "REFUSED" -> "refused"; default -> "taken back";
            };
            PactArt.text(g, font, font.plainSubstrByWidth("with " + c.getString("other") + ", " + status, 230), 56, y + 3, skin.soft(), false);
            java.util.UUID id = c.getUUID("id");
            String st = c.getString("status");
            String label = null; String op = null;
            if (st.equals("RUNNING") && c.getBoolean("mayEnd")) { label = "End"; op = "end"; }
            else if (st.equals("OPEN") && c.getBoolean("maker")) { label = "Take back"; op = "takeback"; }
            else if (!endOnly && c.getBoolean("maker") && !st.equals("OPEN") && !st.equals("RUNNING") && !c.getBoolean("one")) { label = "Write again"; op = "copy"; }
            if (label != null) {
                String o = op;
                button(g, PactArt.W - 112, y - 9, PactArt.W - 54, y + 7, label, st.equals("RUNNING") ? (skin.accent() == 0xFFFF5458 ? 0xFFC4182C : 0xFFB01A22) : skin.button(), true, () -> { CompoundTag t = new CompoundTag(); t.putString("op", o); t.putUUID("deal", id); PactClient.send(t); });
            }
            if (i < 4) g.fill(56, y + 13, PactArt.W - 56, y + 14, skin.soft());
        }
        if (ds.size() > 5) PactArt.centered(g, font, (scroll + 1) + "-" + Math.min(ds.size(), scroll + 5) + " of " + ds.size() + "  (mouse wheel)", PactArt.W / 2, 193, skin.soft(), false);
        PactArt.text(g, font, "Kept " + PactClient.list.getInt("kept") + "   Broken " + PactClient.list.getInt("broken") + (PactClient.list.getDouble("debt") > 0 ? "   Debt " + Math.round(PactClient.list.getDouble("debt")) + " points" : ""), 50, 199, ink(), skin.ultimate());
        PactArt.centered(g, font, "Only deals with a way out, or when both say yes, can be ended.", PactArt.W / 2, 211, skin.soft(), false);
    }

    private static String left(long ms) {
        long m = ms / 60000;
        return m >= 2880 ? (m / 1440) + " days" : m >= 120 ? (m / 60) + " hours" : Math.max(1, m) + " min";
    }

    // ------------------------------------------------------------------ voice and help

    private void voicePage(GuiGraphics g) {
        PactArt.centered(g, font, "Voice and help", PactArt.W / 2, 50, ink(), skin.ultimate());
        String[] v = {"D'Arby", "Akeno", "Master Wu", "Off"};
        PactArt.text(g, font, "Voice:", 56, 54, ink(), skin.ultimate());
        for (int i = 0; i < 4; i++) { int ii = i; button(g, 56 + i * 68, 64, 118 + i * 68, 78, v[i], voice == i ? (skin.ultimate() ? 0xFFC4182C : 0xFFB01A22) : skin.button(), true, () -> { voice = ii; sendSettings(); }); }
        button(g, 56, 88, 124, 102, "English", lang == 0 ? 0xFFB01A22 : skin.button(), true, () -> { lang = 0; sendSettings(); });
        button(g, 130, 88, 198, 102, "日本語", lang == 1 ? 0xFFB01A22 : skin.button(), true, () -> { lang = 1; sendSettings(); });
        button(g, 214, 88, 228, 102, "-", skin.button(), true, () -> { vol = Math.max(0, vol - 10); sendSettings(); });
        PactArt.text(g, font, "Loudness " + vol + " %", 234, 91, ink(), skin.ultimate());
        button(g, 310, 88, 324, 102, "+", skin.button(), true, () -> { vol = Math.min(100, vol + 10); sendSettings(); });
        button(g, 56, 108, 250, 122, offers ? "Others may press books on me" : "Nobody may press books on me", skin.button(), true, () -> { offers = !offers; sendSettings(); });
        PactArt.sunk(g, skin, 50, 130, PactArt.W - 50, 196);
        String[] h = PactClient.help();
        for (int i = 0; i < h.length; i++) {
            List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(h[i]), 262);
            g.drawString(font, ls.get(0), 58, 135 + i * 19, ink(), false);
            if (ls.size() > 1) g.drawString(font, ls.get(1), 58, 135 + i * 19 + 9, ink(), false);
        }
    }

    private void sendSettings() {
        CompoundTag t = new CompoundTag();
        t.putString("op", "set"); t.putInt("voice", voice); t.putInt("lang", lang); t.putInt("vol", vol); t.putBoolean("off", !offers);
        PactClient.send(t);
    }

    // ------------------------------------------------------------------ writing the book

    private void writeBook() {
        CompoundTag t = new CompoundTag();
        t.putString("op", "write");
        t.putString("title", title); t.putString("print", print); t.putString("target", target);
        t.putString("cmob", TASK_MOB[task]); t.putInt("cn", TASK_N[task]); t.putLong("hours", HOURS[hoursStep]); t.putBoolean("one", oneTime); t.putBoolean("nv", noViolence); t.putInt("way", way);
        ListTag gi = new ListTag(), ge = new ListTag(), it = new ListTag();
        for (Entry e : gives) gi.add(goodTag(e.good));
        for (Entry e : gets) { if (e.good.kind() == PactGood.Kind.ITEM && e.slot >= 0) { CompoundTag c = new CompoundTag(); c.putInt("slot", e.slot); c.putInt("n", (int) e.good.amount()); it.add(c); } else ge.add(goodTag(e.good)); }
        t.put("gives", gi); t.put("gets", ge); t.put("items", it);
        PactClient.send(t);
    }

    private static CompoundTag goodTag(PactGood g) {
        CompoundTag c = new CompoundTag();
        c.putString("k", g.kind().name()); c.putString("id", g.id()); c.putDouble("n", g.amount()); c.putInt("how", g.how().ordinal()); c.putLong("h", g.hours());
        return c;
    }

    // ------------------------------------------------------------------ input

    private double toLx(double mx) { return (mx - ox) / sc; }
    private double toLy(double my) { return (my - oy) / sc; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        mouseDown = true;
        if (button != 0) return super.mouseClicked(mx, my, button);
        double lx = toLx(mx), ly = toLy(my);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Object[] h = hits.get(i);
            if (lx >= (int) h[0] && lx < (int) h[0] + (int) h[2] && ly >= (int) h[1] && ly < (int) h[1] + (int) h[3]) { ((Runnable) h[4]).run(); return true; }
        }
        for (int i = overlayHits.size() - 1; i >= 0; i--) {
            Object[] h = overlayHits.get(i);
            if (lx >= (int) h[0] && lx < (int) h[0] + (int) h[2] && ly >= (int) h[1] && ly < (int) h[1] + (int) h[3]) { Runnable r = (Runnable) h[4]; if (r != null) r.run(); return true; }
        }
        if (!printOpen) focus = -1;
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int button) { mouseDown = false; return super.mouseReleased(mx, my, button); }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        int d = dy > 0 ? -1 : 1;
        if (overlayActive() && !overlayAmount) overlayScroll = Math.max(0, Math.min(Math.max(0, rows.size() - 7), overlayScroll + d));
        else if (page == LIST) scroll = Math.max(0, Math.min(Math.max(0, deals().size() - 5), scroll + d));
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (focus < 0 || c < 32 || c == 127 || c == '§') return false;
        switch (focus) {
            case 0 -> { if (title.length() < PactDeal.MAX_TITLE) title += c; }
            case 1 -> { if (target.length() < 32) { target += c; PactClient.peekFor(target); } }
            default -> { if (print.length() < PactDeal.MAX_PRINT) print += c; }
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 259 && focus >= 0) {                       // backspace
            switch (focus) {
                case 0 -> { if (!title.isEmpty()) title = title.substring(0, title.length() - 1); }
                case 1 -> { if (!target.isEmpty()) { target = target.substring(0, target.length() - 1); PactClient.peekFor(target); } }
                default -> { if (!print.isEmpty()) print = print.substring(0, print.length() - 1); }
            }
            return true;
        }
        if (key == 256 && overlayActive()) { closeOverlay(); return true; }
        if ((key == 257 || key == 335) && focus >= 0) { if (focus == 2) printOpen = false; focus = -1; return true; }
        if (focus >= 0 && key != 256) return true;           // typing: do not let the inventory key close the scroll
        return super.keyPressed(key, scan, mods);
    }
}
