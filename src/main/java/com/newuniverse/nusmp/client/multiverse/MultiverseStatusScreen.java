package com.newuniverse.nusmp.client.multiverse;

import com.newuniverse.nusmp.client.beastwill.BeastWillMenu;
import com.newuniverse.nusmp.client.ui.theme.MagicCircle;
import com.newuniverse.nusmp.client.ui.theme.SageBlock;
import com.newuniverse.nusmp.client.ui.theme.ThemedButton;
import com.newuniverse.nusmp.client.ui.theme.UiBar;
import com.newuniverse.nusmp.client.ui.theme.UiLang;
import com.newuniverse.nusmp.client.ui.theme.UiMath;
import com.newuniverse.nusmp.client.ui.theme.UiPanel;
import com.newuniverse.nusmp.client.ui.theme.UiTheme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Full Multiverse status screen, in the look of the Tensura menus (dark panels, thin borders, gold headings). Read-only: every
 * value comes from the server's last status message (rank, stars, squad, social class, race, grimoire, spirit lord, anti-magic,
 * ceremony). {@link #drawCompact} draws the short version inside the Tensura menu's former "Coming Soon" area.
 * <p>
 * 1.27.0: the anime look (config ui.theme, default) draws the same blocks as translucent analysis panels with glowing edges, an animated bar
 * under the grimoire, spirit and corruption blocks, a magic circle behind them and a typed Great-Sage readout; the classic look is the old drawing.
 */
public class MultiverseStatusScreen extends Screen {
    static final int BG = 0xE0101016, BORDER = 0xFF3B3B4C, GOLD = 0xFFE8C468, TEXT = 0xFFE6E6EE, DIM = 0xFF9A9AAE, RED = 0xFFE05050;

    private final Screen parent;
    /** 3.52.0: the Beast Will page of the menu (also opened straight by an absorb ask). */
    private boolean beastView;
    private ThemedButton tab;
    /** 4.63.0: the Weapon page of the menu (the hub's Weapons tab through shared code), appended after the Beast Will page; off with the client setting {@code weaponpage.statusPage}. */
    private boolean weaponView;
    private ThemedButton weaponTab;
    private final WeaponStatusPage weaponPage = new WeaponStatusPage();
    private int[] weaponArea = new int[] {0, 26, 100, 40};
    /** This screen showed an absorb ask, so closing it unanswered declines (a screen it replaced must not decline the new ask). */
    private boolean asking;
    private final List<ThemedButton> beastButtons = new ArrayList<>();

    public MultiverseStatusScreen(Screen parent) {
        this(parent, false);
    }

    public MultiverseStatusScreen(Screen parent, boolean beastView) {
        super(Component.literal("Multiverse Status"));
        this.parent = parent;
        this.beastView = beastView;
    }

    public Screen parent() { return parent; }

    @Override
    protected void init() {
        addRenderableWidget(new ThemedButton(width / 2 - 40, height - 26, 80, 18, Component.literal("Back"), b -> onClose()));
        addRenderableWidget(new ThemedButton(8, height - 26, 88, 18, Component.translatableWithFallback("anime_multiverse.gui_scale.button", "GUI Size"),
                b -> minecraft.setScreen(new com.newuniverse.nusmp.client.ui.GuiSizeScreen(this, null))));
        addRenderableWidget(new ThemedButton(width - 96, height - 26, 88, 18, Component.literal("Grimoire Slot"), b -> com.newuniverse.nusmp.client.grimoire.GrimoireSlotClient.open()));
        // 3.52.0: the Beast Will page: a tab button (the status grid and the page share the screen) and the page's own buttons
        boolean wide = width >= 450;
        tab = addRenderableWidget(new ThemedButton(104, wide ? height - 26 : height - 46, 80, 18, Component.empty(), b -> { beastView = !beastView; refreshBeast(); }));
        beastButtons.clear();
        if (asking = BeastWillMenu.asking()) beastView = true;
        int bx = width / 2 - 90, by = height - 50;
        if (asking) {
            beastButtons.add(addRenderableWidget(new ThemedButton(bx, by, 88, 18, Component.translatable("anime_multiverse.beastwill.confirm.absorb"), b -> { BeastWillMenu.answer(true); rebuild(); })));
            beastButtons.add(addRenderableWidget(new ThemedButton(bx + 92, by, 88, 18, Component.translatable("anime_multiverse.beastwill.confirm.decline"), b -> { BeastWillMenu.answer(false); rebuild(); })));
            beastButtons.get(0).active = BeastWillMenu.askOk();
        } else {
            beastButtons.add(addRenderableWidget(new ThemedButton(bx, by, 58, 18, Component.translatable("anime_multiverse.beastwill.menu.acquire"), b -> BeastWillMenu.acquire())));
            beastButtons.add(addRenderableWidget(new ThemedButton(bx + 61, by, 58, 18, Component.translatable("anime_multiverse.beastwill.menu.integrate"), b -> BeastWillMenu.integrate())));
            beastButtons.add(addRenderableWidget(new ThemedButton(bx + 122, by, 58, 18, Component.translatable("anime_multiverse.beastwill.menu.swap"), b -> BeastWillMenu.swap())));
            for (ThemedButton t : beastButtons) t.active = BeastWillMenu.has();
        }
        weaponTab = null;
        weaponArea = WeaponStatusPage.area(width, height);
        if (MultiverseClientConfig.get(MultiverseClientConfig.WEAPON_STATUS_PAGE)) {          // 4.63.0: the Weapon tab, left of the Grimoire Slot button (the old buttons keep their places)
            weaponTab = addRenderableWidget(new ThemedButton(Math.max(188, width - 184), wide ? height - 26 : height - 46, 80, 18, Component.empty(), b -> toggleWeapons()));
        }
        refreshBeast();
    }

    private void toggleWeapons() {
        weaponView = !weaponView;
        if (weaponView) {
            beastView = false;
            weaponPage.opened();
        }
        refreshBeast();
    }

    private void refreshBeast() {
        if (beastView) weaponView = false;
        tab.setMessage(Component.translatable(beastView ? "anime_multiverse.beastwill.menu.back" : "anime_multiverse.beastwill.menu.tab"));
        tab.active = !asking;                                                               // an unanswered ask keeps the page until Absorb / Decline / close
        for (ThemedButton t : beastButtons) t.visible = beastView;
        if (weaponTab != null) {
            weaponTab.setMessage(Component.translatable(weaponView ? "anime_multiverse.beastwill.menu.back" : "anime_multiverse.weaponpage.status.tab"));
            weaponTab.visible = !beastView;                                                 // the Beast Will page's own buttons use that row
            weaponTab.active = !asking;
        }
    }

    private void rebuild() { if (minecraft != null) minecraft.setScreen(new MultiverseStatusScreen(parent, true)); }

    /** Closing with an absorb ask unanswered declines it, same as closing the old pop-up. */
    @Override
    public void removed() { if (asking) BeastWillMenu.declineIfOpen(); }

    private void renderBeast(GuiGraphics g) {
        g.drawCenteredString(font, Component.translatable("anime_multiverse.beastwill.menu.title"), width / 2, 10, UiTheme.GOLD);
        int h = BeastWillMenu.height();
        BeastWillMenu.draw(g, font, width / 2 - BeastWillMenu.W / 2, Math.max(24, (height - 56 - h) / 2 + 12));
    }

    private void renderWeapons(GuiGraphics g, int mouseX, int mouseY) {
        g.drawCenteredString(font, Component.translatable("anime_multiverse.weaponpage.title"), width / 2, 10, UiTheme.GOLD);
        String tip = weaponPage.draw(g, font, weaponArea, mouseX, mouseY);
        if (tip != null) g.renderTooltip(font, Component.literal(tip), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (weaponView && button == 0 && weaponPage.click(font, weaponArea, mx, my)) return true;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (weaponView && weaponPage.scrolled(font, weaponArea, sy)) return true;
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        if (UiTheme.anime()) MagicCircle.draw(g, width / 2f, height / 2f, Math.min(width, height) * 0.5f, UiTheme.now(), UiTheme.VIOLET, 0.20f, MagicCircle.CALM, 1f);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }

    record Block(String title, List<String> lines, boolean warn) {}

    /** 0.100: the status blocks for the Codex ({@code client.ui}): each entry is {title, lines joined by '\n', "warn" or ""}. */
    public static List<String[]> summary(CompoundTag s) {
        List<String[]> out = new ArrayList<>();
        for (Block b : blocks(s)) out.add(new String[]{b.title(), String.join("\n", b.lines()), b.warn() ? "warn" : ""});
        return out;
    }

    static List<Block> blocks(CompoundTag s) {
        List<Block> out = new ArrayList<>();
        String knight = s.getString("Rank").isEmpty() ? "5th Class Junior Magic Knight" : s.getString("Rank");
        String knightCard = com.newuniverse.nusmp.tooltip.RankCards.knightText(knight);                                  // the relic card line (stars, grade) unless rankDisplayClassic
        out.add(new Block("Magic Knight Rank", knightCard == null ? List.of(knight) : List.of(knight, knightCard), false));
        out.add(new Block("Stars", List.of("Gold " + s.getInt("Gold") + "   Black " + s.getInt("Black"), "Net " + s.getInt("Net")), false));
        CompoundTag sq = s.getCompound("Squad");
        if (sq.contains("Name")) out.add(new Block("Squad", List.of(sq.getString("Name"), sq.getString("Role") + "  " + sq.getString("Standing"), "Score " + sq.getInt("Score")), false));
        else out.add(new Block("Squad", List.of(sq.getString("State").isEmpty() ? "No squad" : sq.getString("State")), sq.getString("State").startsWith("Requires")));
        out.add(new Block("Social Class", List.of(s.getString("Social").isEmpty() ? "Commoner" : s.getString("Social")), false));
        out.add(new Block("Race", List.of(s.getString("Race").isEmpty() ? "Human" : s.getString("Race")), false));
        CompoundTag g = s.getCompound("Grimoire");
        if (g.contains("Cover")) {
            List<String> l = new ArrayList<>();
            l.add(g.getString("Cover"));
            l.add(g.getString("Magic"));
            if (g.contains("Pages")) l.add("Pages " + g.getInt("Unlocked") + "/" + g.getInt("Pages") + "  slots " + g.getInt("Slots") + "  mastery " + g.getInt("Mastery") + "%");
            out.add(new Block("Grimoire", l, false));
        } else out.add(new Block("Grimoire", List.of("None yet"), false));
        CompoundTag mn = s.getCompound("Mana");                                                  // 1.5.0
        if (mn.contains("Stage")) {
            List<String> ml = new ArrayList<>();
            ml.add(mn.getString("Stage") + "  |  " + mn.getString("Affinity"));
            ml.add("Spells cost " + mn.getInt("Cost") + "%, hit for " + mn.getInt("Power") + "%");
            ml.add("Mana density " + mn.getString("Density") + (mn.getBoolean("Grand") ? " (Grand Magic Zone)" : "")
                    + (mn.getBoolean("Zone") ? "  |  Mana Zone ON" : "") + (mn.getBoolean("Negative") ? "  |  Negative mana" : ""));
            if (mn.contains("SocialName")) { ml.add("Social class: " + mn.getString("SocialName")); ml.add("  + " + mn.getString("SocialBuff")); ml.add("  - " + mn.getString("SocialDebuff")); }
            if (mn.contains("Signature") && !mn.getString("Signature").isEmpty()) ml.add("Signature: " + mn.getString("Signature"));   // 1.16.0
            if (mn.contains("Kingdom")) { ml.add("Hails from the " + mn.getString("Kingdom")); ml.add("  + " + mn.getString("KingdomBuff")); ml.add("  - " + mn.getString("KingdomDebuff")); }
            if (mn.contains("Blood")) { ml.add("Blood of the " + mn.getString("Blood") + " mixed into yours"); ml.add("  + " + mn.getString("BloodBuff")); ml.add("  - " + mn.getString("BloodDebuff")); }
            if (mn.getInt("Corruption") > 0) ml.add("Corruption " + mn.getInt("Corruption") + "/100");
            if (!mn.getString("Offer").isEmpty()) ml.add("A grimoire waits: choose your magic (see chat, /multiverse choose)");
            out.add(new Block("Mana", ml, mn.getInt("Corruption") >= 70));
        }
        CompoundTag sp = s.getCompound("Spirit");
        if (sp.contains("Type")) out.add(new Block("Spirit Lord", List.of(sp.getString("Type") + "  trust " + sp.getInt("Trust") + "/100",
                "Energy " + sp.getInt("Energy") + "%", sp.getBoolean("Incarnated") ? "Incarnated: " + sp.getString("Name") : "Not incarnated"), false));
        else out.add(new Block("Spirit Lord", List.of("No spirit bond"), false));
        CompoundTag a = s.getCompound("Anti");
        if (a.contains("Mode")) out.add(new Block("Anti-Magic", List.of(a.getString("Mode"), a.contains("Aura") ? "Aura " + a.getInt("Aura") + "%" : "Runs on Tensura Aura"), false));   // 1.94.0: Aura, not the AMP bar
        else out.add(new Block("Anti-Magic", List.of("-"), false));
        CompoundTag c = s.getCompound("Ceremony");
        List<String> cl = new ArrayList<>();
        cl.add(c.getBoolean("Accepted") ? "Accepted" + (c.getString("Where").isEmpty() ? "" : " at " + c.getString("Where")) : "Not accepted");
        if (!c.getBoolean("Accepted")) cl.add(c.getBoolean("Eligible") ? "Eligible: go to a Grimoire Tower" : "Not eligible");
        cl.add(c.getBoolean("Active") ? "Ceremony in progress" : "Ceremony closed");
        out.add(new Block("Ceremony", cl, false));
        CompoundTag soul = s.getCompound("Soul");                                                // 3.50.0
        if (soul.contains("Ep")) {
            long need = soul.getInt("Need");
            List<String> sl = new ArrayList<>();
            sl.add("EP " + soul.getLong("Ep") + (need > 0 ? " / " + need + " for a grimoire" : ""));
            if (need > 0 && soul.getLong("Ep") < need) sl.add("A grimoire calls a stronger soul");
            out.add(new Block("Soul", sl, false));
        }
        CompoundTag dj = s.getCompound("Djinn");
        if (dj.contains("Name")) out.add(new Block("Djinn", List.of(dj.getString("Name"), "Phase " + dj.getInt("Phase") + "  trust " + dj.getInt("Trust")), false));
        String[] bw = BeastWillMenu.summary();                                                  // 3.52.0: read from the client's Beast Will cache, not from the status tag
        if (bw != null) out.add(new Block("Beast Will", List.of(bw), false));
        return out;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (beastView) { renderBeast(g); return; }
        if (weaponView) { renderWeapons(g, mouseX, mouseY); return; }
        if (UiTheme.anime()) { renderAnime(g, mouseX, mouseY); return; }
        g.drawCenteredString(font, "MULTIVERSE STATUS", width / 2, 10, GOLD);
        List<Block> blocks = blocks(MultiverseStatusClient.status());
        int cols = 3, gap = 6;
        int pw = Math.min(160, (width - 20 - gap * (cols - 1)) / cols), ph = 52;
        int x0 = (width - (pw * cols + gap * (cols - 1))) / 2, y0 = 26;
        for (int i = 0; i < blocks.size(); i++) {
            int x = x0 + (i % cols) * (pw + gap), y = y0 + (i / cols) * (ph + gap);
            panel(g, font, x, y, pw, ph, blocks.get(i));
        }
        int my = y0 + ((blocks.size() + cols - 1) / cols) * (ph + gap);
        com.newuniverse.nusmp.client.lords.LordClient.drawMastery(g, font, x0, my, Math.min(200, width - 2 * x0), height - 4);
        wholeBlock(g, blocks, x0, y0, pw, ph, cols, gap, mouseX, mouseY);
    }

    /** 7.24.0: a panel has room for three short lines, so pointing at it shows the whole block (the social class, kingdom and blood lines among them). */
    private void wholeBlock(GuiGraphics g, List<Block> blocks, int x0, int y0, int pw, int ph, int cols, int gap, int mouseX, int mouseY) {
        for (int i = 0; i < blocks.size(); i++) {
            int x = x0 + (i % cols) * (pw + gap), y = y0 + (i / cols) * (ph + gap);
            if (mouseX < x || mouseX >= x + pw || mouseY < y || mouseY >= y + ph) continue;
            List<net.minecraft.util.FormattedCharSequence> tip = new ArrayList<>();
            for (String line : blocks.get(i).lines()) tip.addAll(font.split(Component.literal(line), 240));
            g.renderTooltip(font, tip, mouseX, mouseY);
        }
    }

    private final SageBlock sage = new SageBlock(), sageLine = new SageBlock();
    private static final java.util.Map<String, UiBar> BARS = new java.util.HashMap<>();

    /** The anime look of the whole screen: title, the block panels, the Great-Sage readout. */
    private void renderAnime(GuiGraphics g, int mouseX, int mouseY) {
        float now = UiTheme.now();
        g.drawCenteredString(font, "MULTIVERSE STATUS", width / 2, 10, UiTheme.GOLD);
        g.fill(width / 2 - 52, 21, width / 2 + 52, 22, UiMath.withAlpha(UiTheme.CYAN, 0.3f));
        g.fill(width / 2 - 14, 21, width / 2 + 14, 22, UiMath.withAlpha(UiTheme.CYAN, 0.95f));
        List<Block> blocks = blocks(MultiverseStatusClient.status());
        int cols = 3, gap = 6;
        int pw = Math.min(160, (width - 20 - gap * (cols - 1)) / cols), ph = 56;
        int x0 = (width - (pw * cols + gap * (cols - 1))) / 2, y0 = 26;
        boolean warn = false;
        for (int i = 0; i < blocks.size(); i++) {
            int x = x0 + (i % cols) * (pw + gap), y = y0 + (i / cols) * (ph + gap);
            panelAnime(g, font, x, y, pw, ph, blocks.get(i), now);
            warn |= blocks.get(i).warn();
        }
        CompoundTag s = MultiverseStatusClient.status();
        String rank = s.getString("Rank").isEmpty() ? "5th Class Junior Magic Knight" : s.getString("Rank");
        int sw = Math.max(120, width / 2 - 56);
        int bottom = y0 + ((blocks.size() + cols - 1) / cols) * (ph + gap);                  // where the last row of panels ends
        String body = warn ? UiLang.get(UiLang.WARNING, UiLang.get("anime_multiverse.ui.status.warn")) : UiLang.get("anime_multiverse.ui.status.read");
        sage.set(font, UiLang.get(UiLang.ANALYSIS_COMPLETE), body, UiLang.get(UiLang.RESULT, rank), sw, now);
        com.newuniverse.nusmp.client.lords.LordClient.drawMastery(g, font, width / 2 + 6, Math.max(bottom + 2, height - 70), Math.min(180, width / 2 - 16), height - 4);       // the weapon masteries, right of the readout
        int sy = Math.max(bottom + 2, height - 38);
        if (sy + sage.height(font) <= height - 3) {
            sage.draw(g, font, 10, sy, now, 1f);
        } else {                                                                             // a small window: the panels fill it, so one line in the top left corner
            int tw = Math.max(60, width / 2 - 80);
            sageLine.set(font, "", font.plainSubstrByWidth(UiLang.get(UiLang.ANALYSIS_COMPLETE) + " " + UiLang.get(UiLang.RESULT, rank), tw), "", tw, now);
            sageLine.draw(g, font, 10, 10, now, 1f);
        }
        wholeBlock(g, blocks, x0, y0, pw, ph, cols, gap, mouseX, mouseY);
    }

    /** One status block as an analysis panel: glowing edge, gold heading, light lines, and a bar for grimoire mastery, spirit trust and corruption. */
    static void panelAnime(GuiGraphics g, Font font, int x, int y, int w, int h, Block b, float now) {
        UiPanel.panel(g, x, y, w, h, b.warn() ? UiTheme.RED : UiTheme.CYAN, b.warn() ? 0.9f : 0.5f, 1f);
        UiPanel.heading(g, font, b.title(), x + 6, y + 4, w - 12, b.warn() ? UiTheme.RED : UiTheme.GOLD);
        int ly = y + 18;
        for (String line : b.lines()) {
            if (ly + 9 > y + h - 6) break;
            g.drawString(font, font.plainSubstrByWidth(line, w - 12), x + 6, ly, b.warn() ? UiTheme.RED : UiTheme.TEXT, false);
            ly += 10;
        }
        CompoundTag s = MultiverseStatusClient.status();
        float frac = -1f;
        int rgb = UiTheme.VIOLET;
        switch (b.title()) {
            case "Grimoire" -> { if (s.getCompound("Grimoire").contains("Mastery")) frac = s.getCompound("Grimoire").getInt("Mastery") / 100f; }
            case "Spirit Lord" -> { if (s.getCompound("Spirit").contains("Trust")) { frac = s.getCompound("Spirit").getInt("Trust") / 100f; rgb = UiTheme.GREEN; } }
            case "Mana" -> { int c = s.getCompound("Mana").getInt("Corruption"); if (c > 0) { frac = c / 100f; rgb = UiTheme.RED; } }
            default -> { }
        }
        if (frac >= 0f) {
            UiBar bar = BARS.computeIfAbsent(b.title(), k -> new UiBar());
            bar.update(frac, now, true);
            bar.draw(g, x + 6, y + h - 7, w - 12, 3, rgb, now, 1f);
        }
    }

    static void panel(GuiGraphics g, Font font, int x, int y, int w, int h, Block b) {
        g.fill(x, y, x + w, y + h, BG);
        g.renderOutline(x, y, w, h, BORDER);
        g.drawString(font, b.title(), x + 5, y + 4, GOLD, false);
        g.hLine(x + 4, x + w - 5, y + 14, BORDER);
        int ly = y + 18;
        for (String line : b.lines()) {
            if (ly + 9 > y + h) break;
            g.drawString(font, font.plainSubstrByWidth(line, w - 10), x + 5, ly, b.warn() ? RED : TEXT, false);
            ly += 10;
        }
    }

    /** The short panel inside the Tensura menu: the most important lines, scaled to fit the area. Click opens the full screen. */
    public static void drawCompact(GuiGraphics g, Font font, int x, int y, int w, int h, CompoundTag s, boolean hover) {
        boolean anime = UiTheme.anime();
        if (anime) {
            float now = UiTheme.now();
            UiPanel.panel(g, x, y, w, h, hover ? UiTheme.GOLD : UiTheme.CYAN, hover ? 1f : 0.4f, 1f);
            g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
            MagicCircle.draw(g, x + w - h * 0.42f, y + h / 2f, h * 0.55f, now, hover ? UiTheme.GOLD : UiTheme.CYAN, hover ? 0.55f : 0.28f, MagicCircle.STANDARD, 1f);
            g.disableScissor();
        } else {
        g.fill(x, y, x + w, y + h, BG);
        g.renderOutline(x, y, w, h, hover ? GOLD : BORDER);
        }
        List<Block> blocks = blocks(s);
        List<String[]> rows = new ArrayList<>();
        for (Block b : blocks) {
            if (b.title().equals("Social Class") || b.title().equals("Anti-Magic") && b.lines().get(0).equals("-")) continue;
            rows.add(new String[]{b.title(), b.lines().get(0)});
        }
        List<int[]> bars = new ArrayList<>();                                                                              // a thin mastery bar under a row: {percent, rgb}; null for an ordinary row
        for (int i = 0; i < rows.size(); i++) bars.add(null);
        com.newuniverse.nusmp.client.lords.LordClient.masteryRows(rows, bars);                                             // the Lord weapons' and Greed's mastery, appended (empty unless the player wields one)
        int lineH = 10, needed = 14;
        for (int[] bar : bars) needed += lineH + (bar == null ? 0 : 3);
        float scale = Math.min(1f, (h - 4) / (float) needed);
        g.pose().pushPose();
        g.pose().translate(x + 4, y + 3, 0);
        g.pose().scale(scale, scale, 1f);
        int inner = (int) ((w - 8) / scale);
        g.drawString(font, "MULTIVERSE", 0, 0, anime ? UiTheme.GOLD : GOLD, false);
        String more = hover ? "click for more" : "";
        g.drawString(font, more, inner - font.width(more), 0, anime ? UiTheme.TEXT_DIM : DIM, false);
        int ly = 14;
        int labelW = 0;
        for (String[] r : rows) labelW = Math.max(labelW, font.width(r[0]));
        labelW = Math.min(labelW, inner / 2);
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            g.drawString(font, font.plainSubstrByWidth(r[0], labelW), 0, ly, anime ? UiTheme.TEXT_DIM : DIM, false);
            g.drawString(font, font.plainSubstrByWidth(r[1], inner - labelW - 6), labelW + 6, ly, anime ? UiTheme.TEXT : TEXT, false);
            ly += lineH;
            int[] bar = bars.get(i);
            if (bar != null) {                                                                                             // the second bar of the status menu: the mastery of the weapon, filling over time
                g.fill(0, ly - 1, inner, ly + 2, 0xAA000000);
                g.fill(0, ly - 1, Math.max(0, Math.min(inner, inner * bar[0] / 100)), ly + 2, 0xFF000000 | bar[1]);
                ly += 3;
            }
        }
        g.pose().popPose();
    }
}
