package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.systems.RenderSystem;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemCastRules;
import com.newuniverse.nusmp.shishou.system.SystemEvolutionLines;
import com.newuniverse.nusmp.shishou.system.SystemLibraryRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemRules;
import com.newuniverse.nusmp.shishou.system.SystemSkillCatalogue;
import com.newuniverse.nusmp.shishou.system.SystemState;
import com.newuniverse.nusmp.shishou.system.SystemStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner, 7.x, rule 26): the System windows rebuilt on the Forge GUI art. Each page is one of the pictures ({@code textures/gui/system/panel/<name>.png}, 768 x 512, cut out of their background by
 * tools/shishou/build_forge_panels.py) and every number is drawn by the game's own font over the empty slots of that picture; the Authority bar and the notice strip are slices of the HUD sheet. The slot coordinates below are
 * in the 768 x 512 space of the pictures. Pages: Status, Skills (the evolver skills), Evolution (a real tree: the lines of the picture are the prerequisites), Sword (the sword's unlock cards), Casts, Library, Consolidation,
 * Log, Stats. It only draws and asks: every buy, scrap and offer is a packet the server checks. Draw cost: a handful of blits and strings a frame, no allocation beyond the strings. When a panel texture is missing (or the
 * client switch {@code visual.systemForgeArt} is off) {@link #available()} is false and the plain {@link SystemScreen} opens instead.
 */
public class ForgeSystemScreen extends SystemScreen {
    private static final String NS = "anime_multiverse";
    private static final String[] PAGES = {"status", "skills", "evolution", "consolidation", "library", "record", "record", "skills", "orders"};
    private static final String[] LABELS = {"Status", "Skills", "Evolve", "Merge", "Library", "Log", "Stats", "Sword", "Casts"};
    /** Lane shinso-ui: with the merged window the Skills page is the one "Sword skills" tab and the old Sword tab is not offered (it still opens when the setting is off). */
    private static final String MERGED_LABEL = "Sword skills";
    private static final int[] TABS_ALL = {0, 1, 2, 3, 4, 5, 6, 7, 8}, TABS_MERGED = {0, 1, 2, 3, 4, 5, 6, 8};
    private static int[] tabPages() { return SystemLook.merged() ? TABS_MERGED : TABS_ALL; }
    private static String label(int page) { return page == PAGE_SKILLS && SystemLook.merged() ? MERGED_LABEL : LABELS[page]; }
    private static int mapPage(int page) { return page == PAGE_SWORD && SystemLook.merged() ? PAGE_SKILLS : page; }
    private static final int PAGE_STATUS = 0, PAGE_SKILLS = 1, PAGE_EVOLVE = 2, PAGE_MERGE = 3, PAGE_LIBRARY = 4, PAGE_LOG = 5, PAGE_STATS = 6, PAGE_SWORD = 7, PAGE_CASTS = 8;
    private static final int PW = 768, PH = 512, DW = 432, DH = 288;
    private static final float K = DW / (float) PW;
    private static final int WHITE = 0xFFEAF4FF, CYAN = 0xFF78DCF5, GOLD = 0xFFEFE589, GREY = 0xFF96AAC8, DARK = 0xFF282840;
    /** The evolver skills in the order the tree is read: the root, then the three branches, each with two leaves. Positions are the circles of the picture. */
    private static final SystemRules.Node[] TREE = {SystemRules.Node.PARALLEL_THOUGHT, SystemRules.Node.HIGH_SPEED_THOUGHT, SystemRules.Node.SPACE_TIME, SystemRules.Node.DOPPELGANGER_MAX,
            SystemRules.Node.FORM_TRANSFORMATION, SystemRules.Node.HEAVENSIGHT, SystemRules.Node.FINISHING_FLASH, SystemRules.Node.INFERNO_BURST, SystemRules.Node.DOPPELGANGER_SP, SystemRules.Node.SKILL_TAKER_SP};
    /** Centres and radii of the circles, measured by fitting the rings of the picture (a hand estimate was up to 8 px off): {x, y, radius} in tenths of a panel pixel. */
    private static final int[][] TREE_POS = {{3825, 3836, 585}, {1690, 2467, 332}, {3832, 2470, 333}, {5964, 2466, 331}, {1165, 1493, 321}, {2152, 1497, 320}, {3375, 1496, 320}, {4294, 1495, 320}, {5517, 1492, 321}, {6498, 1496, 322}};
    private static final ResourceLocation[] PANEL = new ResourceLocation[PAGES.length];
    private static final ResourceLocation BAR_FILL = tex("hud/bar_fill"), BAR_FRAME = tex("hud/bar_frame"), NOTICE = tex("hud/notice"), EMBLEM = tex("hud/emblem"), ANGEL = tex("angel"), TOGGLE_ON = tex("hud/toggle_on"), TOGGLE_OFF = tex("hud/toggle_off");
    private static final ResourceLocation FRAME = tex("panel/frame");
    private static Boolean present;

    static {
        for (int i = 0; i < PAGES.length; i++) PANEL[i] = tex("panel/" + PAGES[i]);
    }

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(NS, "textures/gui/system/" + n + ".png"); }

    /** True when the art is in the jar and the setting is on. */
    public static boolean available() {
        if (!SystemLook.forge()) return false;
        if (present == null) {
            boolean ok = true;
            try {
                var rm = Minecraft.getInstance().getResourceManager();
                for (ResourceLocation r : PANEL) ok &= rm.getResource(r).isPresent();
                ok &= rm.getResource(BAR_FILL).isPresent() && rm.getResource(NOTICE).isPresent();
            } catch (RuntimeException e) { ok = false; }
            present = ok;
        }
        return present;
    }

    private int x0, y0;                                                            // top left of the panel on the screen
    private int hoverTree = -1;
    private final String[] tip = new String[6];

    public ForgeSystemScreen(SystemNet.View v) {
        super(v);
        this.page = mapPage(Math.max(0, Math.min(PAGES.length - 1, v.page())));
        this.booting = SystemLook.boot() && !bootShown;                            // the boot lines: typed once per session, any click or key skips
    }

    // ---------------------------------------------------------------- drawing helpers (panel space -> screen)
    private int sx(double px) { return x0 + (int) Math.round(px * K); }
    private int sy(double py) { return y0 + (int) Math.round(py * K); }
    private int sw(double w) { return Math.max(1, (int) Math.round(w * K)); }

    private void text(GuiGraphics g, String t, double px, double py, int color, boolean right, int maxPanelW) {
        String s = font.plainSubstrByWidth(t, Math.max(8, (int) (maxPanelW * K)));
        int x = sx(px) - (right ? font.width(s) : 0);
        g.drawString(font, s, x, sy(py) - 4, color, false);
    }

    /** A label never gets cut off now (owner: "needs the system lady" was clipped): too wide for its box, it shrinks to fit (down to 55 %), and only then is it trimmed. */
    private void centred(GuiGraphics g, String t, double cx, double cy, int color, int maxPanelW) {
        small(g, t, cx, cy, color, 1f, maxPanelW);
    }

    private void small(GuiGraphics g, String t, double cx, double cy, int color, float scale, int maxPanelW) {
        g.pose().pushPose();
        g.pose().translate(sx(cx), sy(cy), 0);
        float fit = scale;
        int limit = Math.max(8, (int) (maxPanelW * K)), full = font.width(t);
        if (full * fit > limit) fit = Math.max(0.55f * scale, limit / (float) full);          // shrink to fit instead of cutting the end off
        g.pose().scale(fit, fit, 1f);
        String s = font.plainSubstrByWidth(t, (int) (limit / fit));
        g.drawString(font, s, -font.width(s) / 2, -4, color, false);
        g.pose().popPose();
    }

    /** A long name goes on two lines instead of shrinking until nobody can read it. */
    private void twoLines(GuiGraphics g, String name, double cx, double y, int color) {
        int cut = name.indexOf(' ') >= 0 ? name.indexOf(' ') : name.indexOf('-') >= 0 ? name.indexOf('-') + 1 : -1;
        if (cut < 0) { small(g, name, cx, y + 5, color, 0.8f, 55); return; }
        small(g, name.substring(0, cut).trim(), cx, y, color, 0.8f, 55);
        small(g, name.substring(cut).trim(), cx, y + 10, color, 0.8f, 55);
    }

    /** A picture for a skill, by what its name says. */
    private static net.minecraft.world.item.Item skillIcon(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        String[] keys = {"doppel", "form", "armour", "jump", "space", "spatial", "sword", "blade", "flash", "pierce", "inferno", "fire", "flame", "wind", "earth", "water", "ice", "dark", "heal", "purif", "poison", "lightning", "vibration",
                "barrier", "shield", "repair", "regener", "eye", "sense", "sensory", "apprais", "conceal", "stealth", "thought", "telekin", "nennou", "zone", "converg", "taker", "eater", "sharing", "storage", "stomach", "index", "sanctuary", "evolution", "haki", "element", "regist", "authority"};
        net.minecraft.world.item.Item[] items = {Items.ARMOR_STAND, Items.SMITHING_TABLE, Items.IRON_CHESTPLATE, Items.ENDER_PEARL, Items.ENDER_EYE, Items.ENDER_PEARL, Items.IRON_SWORD, Items.IRON_SWORD, Items.GLOWSTONE_DUST, Items.SPECTRAL_ARROW, Items.BLAZE_POWDER, Items.FIRE_CHARGE, Items.COAL,
                Items.FEATHER, Items.DIRT, Items.WATER_BUCKET, Items.SNOWBALL, Items.INK_SAC, Items.GLISTERING_MELON_SLICE, Items.MILK_BUCKET, Items.SPIDER_EYE, Items.LIGHTNING_ROD, Items.NOTE_BLOCK,
                Items.SHIELD, Items.SHIELD, Items.ANVIL, Items.GOLDEN_APPLE, Items.SPYGLASS, Items.COMPASS, Items.COMPASS, Items.WRITABLE_BOOK, Items.PHANTOM_MEMBRANE, Items.PHANTOM_MEMBRANE, Items.BOOK, Items.LEAD, Items.LEAD, Items.CLOCK, Items.MAGMA_CREAM, Items.FISHING_ROD, Items.BONE, Items.EMERALD, Items.CHEST, Items.CHEST, Items.BOOKSHELF, Items.BEACON, Items.EXPERIENCE_BOTTLE, Items.DRAGON_BREATH, Items.AMETHYST_SHARD, Items.NAME_TAG, Items.GOLD_INGOT};
        for (int i = 0; i < keys.length; i++) if (n.contains(keys[i])) return items[i];
        return Items.NETHER_STAR;
    }

    private static String shortName(String n) {
        return switch (n) {
            case "Convergence" -> "Converge";
            case "Doppelganger Creation" -> "Make Copy";
            case "Doppelganger" -> "Double";
            case "Stealth and Camouflage" -> "Stealth";
            case "Water and Ice Magic" -> "Water Ice";
            case "Spatial Motion (short)" -> "Short Hop";
            case "Divine Sword Release" -> "Divine Sword";
            case "Form Transformation" -> "Form";
            case "Parallel Thought" -> "Parallel";
            case "Heavensight" -> "Heaven";
            case "Doppelganger Creation (Max)" -> "Doppel";
            case "Complex Doppelganger SP" -> "Dop. SP";
            case "Inferno Burst" -> "Inferno";
            case "Skill Taker SP" -> "Taker SP";
            case "Space-Time Magic" -> "Space";
            case "Finishing Flash" -> "Flash";
            case "High-Speed Thought" -> "Hi-Spd";
            case "Borrowed Skills" -> "Borrow";
            default -> n;
        };
    }

    /** a three-letter tag drawn at the font's own size (crisp); the full name is in the detail strip and the tooltip */
    private static String tag(SystemRules.Node n) {
        return switch (n) {
            case FORM_TRANSFORMATION -> "FRM"; case PARALLEL_THOUGHT -> "PAR"; case HEAVENSIGHT -> "HVN"; case DOPPELGANGER_MAX -> "DPL";
            case DOPPELGANGER_SP -> "DSP"; case INFERNO_BURST -> "INF"; case SKILL_TAKER_SP -> "TKR"; case SPACE_TIME -> "SPC";
            case FINISHING_FLASH -> "FLS"; case HIGH_SPEED_THOUGHT -> "HST"; case SWORD_SENSORY -> "SEN"; case SWORD_DEFENCE -> "DEF";
            case SWORD_OFFENCE -> "OFF"; case SWORD_STORAGE -> "STO"; case SWORD_COUNSEL -> "CNS"; case SWORD_MAGIC -> "MAG";
            case SWORD_AKASHIC -> "AKA"; case SWORD_BORROWED -> "BOR";
        };
    }

    /** the strip at the bottom of Skills / Sword / Evolve: the full name, cost and state of what the cursor is on, crisp and inside the frame */
    private void detail(GuiGraphics g, String idle) {
        if (tip[0] != null) return;
        g.fill(sx(104), sy(438), sx(666), sy(472), argb(0x050A1C, 0.88f));
        g.renderOutline(sx(104), sy(438), sx(666) - sx(104), sy(472) - sy(438), argb(0xB89A4A, 0.6f));
        int x = sx(112), w = sx(660) - x;
        if (tip[0] == null) { g.drawString(font, font.plainSubstrByWidth(idle, w), x, sy(448), WHITE, false); return; }
        if (tip[0] != null) return;                                                                       // the hover tooltip already says it (owner: it was written twice, over the grid)
        g.drawString(font, font.plainSubstrByWidth(tip[0] + "  -  " + (tip[2] == null ? "" : tip[2]), w), x, sy(441) + 1, GOLD, false);
        g.drawString(font, font.plainSubstrByWidth(tip[1] == null ? "" : tip[1], w), x, sy(441) + 11, WHITE, false);
    }

    private boolean owns(SystemRules.Node n) { return (v.owned() & n.bit()) != 0L; }

    private boolean can(SystemRules.Node n) { return !owns(n) && v.points() >= n.cost && (n.requires < 0 || (v.owned() & (1L << n.requires)) != 0L); }

    // ---------------------------------------------------------------- render
    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        float tt = t();
        float open = Math.min(1f, tt / 5f);
        x0 = (width - DW) / 2;
        y0 = (height - (DH + 46)) / 2;
        fit = Math.min(1f, Math.min((height - 4f) / (DH + 46), (width - 4f) / DW));
        int rawX = mx, rawY = my;
        // lane shinso-ui (owner): the old window's side-to-side movement is back: the whole panel slides a few pixels toward the mouse and eases back (client setting visual.systemTilt, as before)
        float swayTarget = SystemLook.tilt() ? Math.max(-1f, Math.min(1f, (fx(mx, width) - width / 2f) / (DW / 2f))) : 0f;
        float swayTargetY = SystemLook.tilt() ? Math.max(-1f, Math.min(1f, (fx(my, height) - height / 2f) / (DH / 2f))) : 0f;
        swayX += (swayTarget * 7f - swayX) * 0.12f;
        swayY += (swayTargetY * 4f - swayY) * 0.12f;
        shiftX = Math.round(swayX);
        shiftY = Math.round(swayY);
        mx = fx(mx, width) - shiftX; my = fx(my, height) - shiftY;
        g.pose().pushPose();
        g.pose().translate(width / 2f, height / 2f, 0);
        g.pose().scale(fit, fit, 1f);
        g.pose().translate(-width / 2f + shiftX, -height / 2f + shiftY, 0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1f, 1f, 1f, open);
        g.blit(booting ? PANEL[PAGE_LOG] : ((page == PAGE_EVOLVE && SystemLook.evolveLines()) || (page == PAGE_LIBRARY && SystemLook.books() && openBook >= 0)) ? FRAME : PANEL[page], x0, y0, DW, DH, 0, 0, PW, PH, PW, PH);
        g.setColor(1f, 1f, 1f, 1f);
        if (booting) {
            boot(g, tt);
            g.pose().popPose();
            return;
        }
        hoverNode = -1;
        hoverTree = -1;
        hoverCast = -1;
        castPill = false;
        java.util.Arrays.fill(tip, null);
        switch (page) {
            case PAGE_STATUS -> status(g);
            case PAGE_SKILLS -> { if (SystemLook.merged()) skills(g, mx, my); else grid(g, mx, my, false); }
            case PAGE_SWORD -> grid(g, mx, my, true);
            case PAGE_EVOLVE -> { if (SystemLook.evolveLines()) evolveLines(g, mx, my); else evolve(g, mx, my); }
            case PAGE_MERGE -> merge(g, mx, my);
            case PAGE_LIBRARY -> library(g, mx, my);
            case PAGE_CASTS -> casts(g, mx, my);
            default -> record(g, mx, my);
        }
        centred(g, page == PAGE_STATUS && v.stage() >= SystemState.STAGE_LADY ? "THE SYSTEM LADY" : label(page).toUpperCase(java.util.Locale.ROOT) + (page == PAGE_EVOLVE ? "   " + v.points() + " points" : ""), 385, 57, GOLD, 330);
        tabs(g, mx, my);
        notice(g);
        if (picking) picker(g, mx, my);                                                     // inside the window's own transform, like every page
        g.pose().popPose();
        if (picking) return;
        if (hoverTree >= 0 || hoverNode >= 0 || hoverCast >= 0 || (page == PAGE_SKILLS && hoverSkill >= 0)) tooltip(g, rawX, rawY);
    }

    private float fit = 1f, swayX, swayY;
    private int shiftX, shiftY;

    /** a screen coordinate mapped back into the window's own (unscaled) space */
    private int fx(double c, int size) { return (int) Math.round((c - size / 2.0) / fit + size / 2.0); }

    private static final String[] BOOT_SHINSO = {"SHINSO SYSTEM", "Linking to Shishou ... OK", "Reading skills ... OK", "Reading magic stone value ... OK", "Evolution points ... OK", "Announce-san online."};
    private static final String[] BOOT_LADY = {"THE SYSTEM LADY", "Linking to Shishou ... OK", "Reading Authority ... OK", "Reading skills ... OK", "Evolution points ... OK", "Good morning, Master."};
    private static final float BOOT_TICKS = 64f;

    /** The boot-up on the Forge frame: the dark record panel with the lines typed one by one (crisp, at the font's own size), the Authority gauge filling as the loading bar, and the emblem; any click or key skips it. */
    private void boot(GuiGraphics g, float tt) {
        String[] lines = v.stage() >= SystemState.STAGE_LADY ? BOOT_LADY : BOOT_SHINSO;
        int shown = Math.min(lines.length, (int) (tt / 9f));
        for (int i = 0; i < shown; i++) {
            String s = lines[i];
            if (i == shown - 1 && shown < lines.length) s = s.substring(0, Math.min(s.length(), (int) ((tt - i * 9f) * 3f)));       // the newest line is typed out
            g.drawString(font, s, sx(100), sy(120 + i * 31), i == 0 ? CYAN : WHITE, false);
        }
        centred(g, "STARTING", 385, 57, GOLD, 330);
        float f = Math.min(1f, tt / BOOT_TICKS);
        int bw = sx(640) - sx(130), bh = bw * 66 / 738, by = sy(325);
        g.blit(BAR_FRAME, sx(130), by, bw, bh, 0, 0, 738, 66, 738, 66);
        int fx0 = sx(130) + bw * 30 / 738, fy0 = by + bh * 16 / 66, fwMax = bw * 678 / 738, fh = bh * 34 / 66;
        int fw = (int) (fwMax * f);
        if (fw > 0) g.blit(BAR_FILL, fx0, fy0, fw, fh, 0, 0, Math.max(1, (int) (678 * f)), 34, 678, 34);
        String pct = (int) (f * 100) + "%";
        g.drawString(font, pct, sx(385) - font.width(pct) / 2, fy0 + (fh - 8) / 2, DARK, false);
        if (tt >= BOOT_TICKS) { booting = false; bootShown = true; }
    }

    private void status(GuiGraphics g) {
        // the portrait slot: the wolf-and-sword emblem for the Unique, the Lady herself once she is here
        if (v.stage() >= SystemState.STAGE_LADY) g.blit(ANGEL, sx(172.5 - 85), sy(240 - 106), sw(170), (int) (170 * 1.25 * K), 0, 0, 160, 200, 160, 200);        // centred in the slot (x 61 to 284, y 100 to 410)
        else g.blit(EMBLEM, sx(172.5 - 62), sy(232 - 76), sw(124), (int) (124 * 1.217 * K), 0, 0, 184, 224, 184, 224);
        centred(g, "Rank " + v.rank(), 172, 392, WHITE, 200);
        String[][] rows = {{"Evolution points", String.valueOf(v.points())}, {"Magic stone value", v.stone() + " / " + v.nextStone()}, {"Mana (sword level " + v.level() + ")", v.mana() + " / " + v.maxMana()},
                {"Durability", v.durability() + " / " + v.durabilityMax()}, {v.releaseSecs() > 0 ? "Potential Release" : "Potential Release", v.releaseSecs() > 0 ? v.releaseSecs() + " s left" : v.masteryPct() >= 100 ? "ready" : "locked: mastery " + v.masteryPct() + "%"},
                {v.stage() >= SystemState.STAGE_LADY ? "Authority Transfer" : "Shinso System mastery", v.stage() >= SystemState.STAGE_LADY ? (v.authoritySecs() > 0 ? v.authoritySecs() + " s left" : "ready") : v.masteryPct() + " %"}};
        double[] cy = {131.8, 183.5, 235.5, 286.5, 338.3, 389.5};                      // the centres of the six rows of the picture, measured
        for (int i = 0; i < 6; i++) {
            text(g, rows[i][0], 360, cy[i], WHITE, false, 230);
            text(g, rows[i][1], 702, cy[i], CYAN, true, 190);
        }
        float f = Math.max(0f, Math.min(1f, v.authority() / (float) AuthorityRules.MAX));
        int bw = (int) (612 * K * f);
        if (bw > 0) g.blit(BAR_FILL, sx(84), sy(432.5), bw, sw(30), 0, 0, Math.max(1, (int) (678 * f)), 34, 678, 34);
        centred(g, "Authority " + v.authority() + " / " + AuthorityRules.MAX + (v.authLocked() ? "  (locked)" : ""), 390, 447.5, DARK, 560);
    }

    private void grid(GuiGraphics g, int mx, int my, boolean sword) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        int lo = sword ? SystemRules.Node.SWORD_SENSORY.ordinal() : 0, hi = sword ? ns.length : SystemRules.Node.SWORD_SENSORY.ordinal();
        for (int i = lo; i < hi; i++) {
            int k = i - lo;
            double px = 76.5 + (k % 9) * 69.6, py = 124.5 + (k / 9) * 70.75;                  // slot top-left, measured; the slots are 59 px wide
            SystemRules.Node n = ns[i];
            boolean own = owns(n);
            boolean hot = mx >= sx(px) && mx < sx(px + 59) && my >= sy(py) && my < sy(py + 59);
            if (hot) { hoverNode = i; tip[0] = n.english; tip[1] = n.blurb; tip[2] = own ? "owned" : n.cost + " Evolution points" + (can(n) ? "  (click to buy)" : ""); }
            if (own) g.fill(sx(px + 4), sy(py + 4), sx(px + 55), sy(py + 55), argb(0x1E8CA8, 0.55f));
            else if (can(n)) g.fill(sx(px + 4), sy(py + 4), sx(px + 55), sy(py + 55), argb(0xEFE589, hot ? 0.28f : 0.14f));
            icon(g, new net.minecraft.world.item.ItemStack(skillIcon(n.english)), px + 29.5, py + 14, 18);
            twoLines(g, shortName(n.english), px + 29.5, py + 29, own ? 0xFFA8F0D0 : WHITE);
            small(g, own ? "ok" : String.valueOf(n.cost), px + 29.5, py + 49, own ? CYAN : can(n) ? GOLD : GREY, 0.8f, 55);
        }
        detail(g, sword ? "Sneak + right click on the sword picks an ability." : "Hover a skill for its details, click it to buy.");
    }

    // ---------------------------------------------------------------- the merged "Sword skills" window (lane shinso-ui)
    private int skillScroll = 0, hoverSkill = -1;

    /** The 45 slots of the picture, filled from {@link SystemSkillCatalogue}: the System skills and their casts, then the sword's sections (Telekinesis, Sensory, Defence, Offence, Storage, Magic, Counsel, Akashic, Borrowed). The slot border takes the colour of its section; the wheel scrolls by a row. */
    private void skills(GuiGraphics g, int mx, int my) {
        List<SystemSkillCatalogue.Entry> all = SystemSkillCatalogue.all();
        skillScroll = Math.max(0, Math.min(SystemSkillCatalogue.maxScroll(all.size()), skillScroll));
        hoverSkill = -1;
        for (int k = 0; k < SystemSkillCatalogue.SLOTS; k++) {
            int idx = skillScroll * SystemSkillCatalogue.COLS + k;
            if (idx >= all.size()) break;
            SystemSkillCatalogue.Entry e = all.get(idx);
            double px = 76.5 + (k % 9) * 69.6, py = 124.5 + (k / 9) * 70.75;                  // slot top-left, measured; the slots are 59 px wide
            int rgb = SystemSkillCatalogue.COLOURS[e.section()];
            boolean open = SystemSkillCatalogue.open(e, v.owned(), v.level(), v.learned());
            boolean hot = mx >= sx(px) && mx < sx(px + 59) && my >= sy(py) && my < sy(py + 59);
            boolean buy = (e.kind() == SystemSkillCatalogue.Kind.NODE || e.kind() == SystemSkillCatalogue.Kind.MODE_NODE) && !open && can(SystemRules.Node.byOrdinal(e.ref()));
            boolean use = e.kind() == SystemSkillCatalogue.Kind.CAST && open;
            if (hot) { hoverSkill = idx; skillTip(e, open, buy); }
            g.fill(sx(px + 4), sy(py + 4), sx(px + 55), sy(py + 55), argb(rgb, open ? 0.30f : buy ? (hot ? 0.28f : 0.14f) : 0.06f));
            g.renderOutline(sx(px + 4), sy(py + 4), sx(px + 55) - sx(px + 4), sy(py + 55) - sy(py + 4), argb(rgb, open ? 0.85f : hot ? 0.8f : 0.35f));
            if (use && hot) g.renderOutline(sx(px + 2), sy(py + 2), sx(px + 57) - sx(px + 2), sy(py + 57) - sy(py + 2), argb(0xFFFFFF, 0.7f));
            icon(g, new net.minecraft.world.item.ItemStack(skillIcon(e.name())), px + 29.5, py + 14, 18);
            twoLines(g, shortName(e.name().replace("Open ", "")), px + 29.5, py + 29, open ? WHITE : GREY);
            String st = switch (e.kind()) {
                case NODE, MODE_NODE -> open ? "ok" : String.valueOf(SystemRules.Node.byOrdinal(e.ref()).cost);
                case CAST -> open ? "USE" : "lock";
                case SWORD -> open ? "ok" : "lock";
            };
            small(g, st, px + 29.5, py + 50, open ? (use ? GOLD : CYAN) : buy ? GOLD : GREY, 0.8f, 55);
        }
        int max = SystemSkillCatalogue.maxScroll(all.size());
        if (max > 0) {                                                                    // a small marker of the scroll: rows shown of the rows there are
            String pos = (skillScroll + 1) + "/" + (max + 1);
            small(g, pos, 700, 70, GREY, 1f, 60);
        }
        detail(g, "Hover a skill for its details. Gold = click to buy or use; the wheel scrolls.");
    }

    private void skillTip(SystemSkillCatalogue.Entry e, boolean open, boolean buy) {
        java.util.Arrays.fill(tip, null);
        tip[0] = e.name();
        String sec = SystemSkillCatalogue.SECTIONS[e.section()];
        switch (e.kind()) {
            case NODE -> {
                SystemRules.Node n = SystemRules.Node.byOrdinal(e.ref());
                tip[2] = sec + (open ? "  -  owned" : "  -  " + n.cost + " points" + (buy ? " (click to buy)" : ""));
                tip[1] = n.blurb;
            }
            case MODE_NODE -> {
                SystemRules.Node n = SystemRules.Node.byOrdinal(e.ref());
                tip[2] = sec + (open ? "  -  open" : "  -  " + n.cost + " points" + (buy ? " (click to buy)" : ""));
                tip[1] = n.blurb;
            }
            case CAST -> {
                SystemCastRules.Cast c = SystemCastRules.Cast.byIndex(e.ref());
                tip[2] = sec + (open ? "  -  click to use" : "  -  needs " + c.node.english);
                tip[1] = c.cost + " Authority (" + v.authority() / c.cost + " casts left), rests " + (c.cooldownTicks / 20) + " s" + (c.range > 0 ? ", range " + (int) c.range : "");
            }
            case SWORD -> {
                com.newuniverse.nusmp.shishou.ShishouSkill k = com.newuniverse.nusmp.shishou.ShishouSkill.byBit(e.ref());
                tip[2] = sec + (open ? "  -  ready" : k != null && k.absorbed() ? "  -  Skill Eater must take it" : "  -  from sword level " + (k == null ? 0 : k.unlockLevel()));
                tip[1] = k == null ? "" : (k.castable() ? k.manaCost() + " mana, rests " + (k.cooldown() / 20) + " s. Sneak + right click on the sword picks it." : "Always on once the sword has it.");
            }
        }
    }

    /** A click on the merged window: buy a node that is affordable, or use a cast that is owned (the server checks everything). */
    private boolean clickSkill() {
        List<SystemSkillCatalogue.Entry> all = SystemSkillCatalogue.all();
        if (hoverSkill < 0 || hoverSkill >= all.size()) return false;
        SystemSkillCatalogue.Entry e = all.get(hoverSkill);
        boolean open = SystemSkillCatalogue.open(e, v.owned(), v.level(), v.learned());
        switch (e.kind()) {
            case NODE, MODE_NODE -> { if (!open) PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_BUY, e.ref())); return !open; }
            case CAST -> {
                if (open && e.ref() == SystemCastRules.Cast.FORM_CHANGE.ordinal()) { picking = true; return true; }
                if (open) PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_CAST, e.ref()));
                return open; }
            default -> { return false; }
        }
    }

    // ---------------------------------------------------------------- the Evolve window as evolution lines (lane shinso-ui)
    private int hoverLine = -1;

    private void strip(GuiGraphics g, String a, String b) {
        g.fill(sx(104), sy(438), sx(666), sy(472), argb(0x050A1C, 0.88f));
        g.renderOutline(sx(104), sy(438), sx(666) - sx(104), sy(472) - sy(438), argb(0xB89A4A, 0.6f));
        int x = sx(112), w = sx(660) - x;
        g.drawString(font, font.plainSubstrByWidth(a, w), x, sy(441) + 1, GOLD, false);
        g.drawString(font, font.plainSubstrByWidth(b, w), x, sy(441) + 11, WHITE, false);
    }

    /** One form's box: a tag circle, the name and a state line; owned = cyan, the next step = a pulsing gold, the rest dim. */
    private void formBox(GuiGraphics g, double x, double top, SystemRules.Node n, boolean own, boolean next, boolean hot) {
        double w = 214, h = 40;
        float pulse = 0.16f + 0.10f * (float) Math.sin(t() * 0.2);
        g.fill(sx(x), sy(top), sx(x + w), sy(top + h), own ? argb(0x1E8CA8, 0.5f) : next ? argb(0xEFE589, hot ? 0.30f : pulse) : argb(0x0E1838, 0.7f));
        g.renderOutline(sx(x), sy(top), sx(x + w) - sx(x), sy(top + h) - sy(top), argb(own ? 0x78DCF5 : next ? 0xEFE589 : 0x5A6A90, own || next ? 0.9f : 0.5f));
        fillCircle(g, sx(x + 21), sy(top + 20), sw(14), own ? argb(0x1E8CA8, 0.9f) : argb(0x0A1230, 0.9f));
        String tg = tag(n);
        g.drawString(font, tg, sx(x + 21) - font.width(tg) / 2, sy(top + 20) - 4, own ? 0xFFA8F0D0 : next ? GOLD : GREY, false);
        text(g, shortLong(n.english), x + 44, top + 13, own ? WHITE : next ? GOLD : GREY, false, 164);
        text(g, own ? "evolved" : next ? n.cost + " points" : "locked", x + 44, top + 29, own ? CYAN : next ? 0xFFFFE9A8 : 0xFF7F8FB0, false, 164);
    }

    private static String shortLong(String n) { return n.replace(" (Max)", ""); }

    /** The Evolve window: every System skill is a line (its forms, left to right, joined by an arrow); the next step is lit and has its own button; the strip names what it needs and what it gives. The server does the evolving (a buy packet). */
    private void evolveLines(GuiGraphics g, int mx, int my) {
        List<SystemEvolutionLines.Line> lines = SystemEvolutionLines.lines();
        hoverLine = -1;
        for (int i = 0; i < lines.size(); i++) {
            SystemEvolutionLines.Line l = lines.get(i);
            double top = 111 + i * 47.5;
            int nf = SystemEvolutionLines.nextForm(l, v.owned());
            boolean hot = mx >= sx(70) && mx < sx(706) && my >= sy(top) && my < sy(top + 42);
            String why = SystemEvolutionLines.blocked(l, v.owned(), v.points());
            if (hot) hoverLine = i;
            formBox(g, 76, top, l.form(0), nf != 0, nf == 0, hot && nf == 0);
            int ax = sx(296), ay = sy(top + 20), aw = sx(346) - ax;
            boolean lit = nf == 1 || l.size() > 1 && nf == -1;
            g.fill(ax, ay, ax + aw - 5, ay + 1, argb(lit ? 0xEFE589 : 0x78DCF5, nf == -1 ? 0.9f : 0.55f));
            if (l.size() > 1) {                                                                  // the arrow head
                for (int k = 0; k < 4; k++) g.fill(ax + aw - 5 - k, ay - k, ax + aw - 4 - k, ay + k + 1, argb(lit ? 0xEFE589 : 0x78DCF5, 0.8f));
                formBox(g, 346, top, l.form(1), nf == -1, nf == 1, hot && nf == 1);
            } else {
                g.fill(sx(346), sy(top), sx(560), sy(top + 40), argb(0x0A1230, 0.45f));
                g.renderOutline(sx(346), sy(top), sx(560) - sx(346), sy(top + 40) - sy(top), argb(0x5A6A90, 0.35f));
                text(g, nf == -1 ? "Final form reached" : "Final form: no further evolution", 362, top + 21, 0xFF7F8FB0, false, 190);
            }
            boolean ready = why == null;
            String btn = nf == -1 ? "Complete" : ready ? SystemEvolutionLines.verb(l, nf).toUpperCase(java.util.Locale.ROOT) : "Locked";
            g.fill(sx(580), sy(top + 6), sx(700), sy(top + 34), ready ? argb(0xEFE589, hot ? 0.5f : 0.25f) : argb(0x0E1838, 0.7f));
            g.renderOutline(sx(580), sy(top + 6), sx(700) - sx(580), sy(top + 34) - sy(top + 6), argb(ready ? 0xEFE589 : nf == -1 ? 0x78DCF5 : 0x5A6A90, ready ? 0.95f : 0.55f));
            centred(g, btn, 640, top + 20, ready ? WHITE : nf == -1 ? CYAN : GREY, 110);
        }
        if (hoverLine >= 0) {
            SystemEvolutionLines.Line l = lines.get(hoverLine);
            int nf = SystemEvolutionLines.nextForm(l, v.owned());
            if (nf < 0) strip(g, l.name() + ": fully evolved.", "Result: " + SystemEvolutionLines.result(l.form(l.size() - 1)));
            else {
                SystemRules.Node n = l.form(nf);
                String why = SystemEvolutionLines.blocked(l, v.owned(), v.points());
                strip(g, (nf == 0 ? "Awaken " : l.form(0).english + " evolves into ") + shortLong(n.english) + ":  " + (why == null ? "ready, click to " + SystemEvolutionLines.verb(l, nf).toLowerCase(java.util.Locale.ROOT) : why),
                        "Result: " + SystemEvolutionLines.result(n));
            }
        } else strip(g, v.spFailed() ? "Complex Doppelganger SP: the first try failed, the retry will work." : "Each line is a skill and the form it evolves into.", "Hover a line for what it needs and what it gives; click the lit step to evolve.");
    }

    private boolean clickLine() {
        List<SystemEvolutionLines.Line> lines = SystemEvolutionLines.lines();
        if (hoverLine < 0 || hoverLine >= lines.size()) return false;
        SystemEvolutionLines.Line l = lines.get(hoverLine);
        int nf = SystemEvolutionLines.nextForm(l, v.owned());
        if (nf < 0) return false;
        PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_BUY, l.form(nf).ordinal()));       // the server checks the prerequisite and the points and says why when it refuses
        return true;
    }

    // ---------------------------------------------------------------- the form picker (owner: no more pressing through seven forms)
    private boolean picking;

    private void picker(GuiGraphics g, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        panel(g, 110, 190, 660, 330);
        centred(g, "CHOOSE A FORM   (click outside to close)", 385, 208, GOLD, 520);
        com.newuniverse.nusmp.shishou.ShishouForms[] f = com.newuniverse.nusmp.shishou.ShishouForms.values();
        for (int i = 0; i < f.length; i++) {
            double px = 124 + i * 75.5, py = 228;
            boolean hot = mx >= sx(px) && mx < sx(px + 70) && my >= sy(py) && my < sy(py + 88);
            g.fill(sx(px), sy(py), sx(px + 70), sy(py + 88), argb(0x2E8CAC, hot ? 0.55f : 0.2f));
            g.renderOutline(sx(px), sy(py), sx(px + 70) - sx(px), sy(py + 88) - sy(py), argb(hot ? 0xFFFFFF : 0x78DCF5, 0.9f));
            net.minecraft.world.item.ItemStack st = f[i] == com.newuniverse.nusmp.shishou.ShishouForms.ARMOUR ? new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE)
                    : new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.itemFor(f[i]));
            icon(g, st, px + 35, py + 34, 34);
            centred(g, f[i] == com.newuniverse.nusmp.shishou.ShishouForms.LONGSWORD ? "Base" : f[i].english, px + 35, py + 72, WHITE, 66);
        }
        g.pose().popPose();
    }

    private boolean pickerClick(double mx, double my) {
        com.newuniverse.nusmp.shishou.ShishouForms[] f = com.newuniverse.nusmp.shishou.ShishouForms.values();
        for (int i = 0; i < f.length; i++)
            if (mx >= sx(124 + i * 75.5) && mx < sx(194 + i * 75.5) && my >= sy(228) && my < sy(316)) PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_FORM, i));
        picking = false;
        return true;
    }

    /** An item icon centred on a panel point, {@code size} panel units wide. */
    private void icon(GuiGraphics g, net.minecraft.world.item.ItemStack st, double cx, double cy, double size) {
        float es = (float) (sw(size) / 16.0);
        g.pose().pushPose();
        g.pose().translate(sx(cx), sy(cy), 0);
        g.pose().scale(es, es, 1f);
        g.renderItem(st, -8, -8);
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- the Library as a bookshelf (lane shinso-ui)
    private int openBook = -1, hoverBook = -1;
    private float bookOpenAt;
    private static final double[] SHELF_Y = {187, 270, 352, 432};                 // the white shelf lines of the picture, measured

    // the shelf (owner, 2026-12-19): our own, drawn over the picture so no book overlaps its art: seven rows of four books, one concept per row (SystemLibraryRules.ROWS / LAYOUT)
    private static final int SH_X = 104, SH_Y = 112, SH_ROW = 46, SH_COL = 84, SH_BOOK_X = 206;
    private static double bookX(int slot) { return SH_BOOK_X + (slot % SystemLibraryRules.PER_ROW) * SH_COL; }
    private static double bookBase(int slot) { return SH_Y + (slot / SystemLibraryRules.PER_ROW) * SH_ROW + SH_ROW - 6; }
    private static int bookH(int book) { return 30 + (book * 7 % 9); }

    private int wrap(GuiGraphics g, String t, double px, double py, int widthPanel, int color, int maxLines, int lineH) {
        int n = 0;
        for (var l : font.split(Component.literal(t), Math.max(8, (int) (widthPanel * K)))) {
            if (n >= maxLines) break;
            g.drawString(font, l, sx(px), sy(py) + n * lineH, color, false);
            n++;
        }
        return n;
    }

    /** The bookshelf: seven rows of four real books (one concept per row, a gem on a book read through, a letter on some), drawn on a panel of its own; a book lifts when hovered, a click opens it; the desk card is on the right. */
    private void libraryBooks(GuiGraphics g, int mx, int my) {
        if (openBook >= 0) { openedBook(g, mx, my); return; }
        hoverBook = -1;
        panel(g, SH_X - 6, SH_Y - 6, 520, SH_Y + 7 * SH_ROW + 2);
        panel(g, 526, SH_Y - 6, 700, SH_Y + 7 * SH_ROW + 2);                                                    // the desk has its own card, so no text lies across the picture's boxes
        for (int r = 0; r < SystemLibraryRules.ROWS.length; r++) {
            int rgb = SystemSkillCatalogue.COLOURS[1 + r % (SystemSkillCatalogue.COLOURS.length - 1)];
            double base = SH_Y + r * SH_ROW + SH_ROW - 6;
            centred(g, SystemLibraryRules.ROWS[r].toUpperCase(java.util.Locale.ROOT), SH_X + 43, base - 14, rgb | 0xFF000000, 82);      // shrinks to fit, never cut
            g.fill(sx(SH_X + 92), sy(base), sx(508), sy(base + 3), argb(0xD2DCEB, 0.85f));                          // the shelf board
            g.fill(sx(SH_X + 92), sy(base + 3), sx(508), sy(base + 5), argb(0x283450, 0.9f));
        }
        for (int slot = 0; slot < SystemLibraryRules.LAYOUT.length; slot++) {
            int i = SystemLibraryRules.LAYOUT[slot];
            double bw = 24 + (i * 5) % 11, h = bookH(i), px = bookX(slot) + (34 - bw) / 2.0, py = bookBase(slot) - h;
            boolean hot = mx >= sx(px) && mx < sx(px + bw) && my >= sy(py - 8) && my < sy(py + h);
            if (hot) hoverBook = i;
            int n = SystemLibraryRules.learnedIn(v.libLearned(), i);
            int rgb = java.awt.Color.HSBtoRGB((i * 0.618034f) % 1f, 0.55f, hot ? 0.95f : 0.68f) & 0xFFFFFF;        // every book its own leather
            double lift = hot ? 6 : 0, top = py - lift;
            g.fill(sx(px + 2), sy(top + 3), sx(px + bw + 2), sy(py + h - lift + 2), argb(0x000000, 0.35f));
            g.fill(sx(px), sy(top), sx(px + bw), sy(top + h), argb(rgb, 1f));
            g.fill(sx(px), sy(top), sx(px + 4), sy(top + h), argb(0x000000, 0.3f));                                   // the rounded spine edge
            g.fill(sx(px + bw - 2), sy(top + 1), sx(px + bw), sy(top + h - 1), argb(0xF4EBD0, 0.9f));                  // the page edge
            g.renderOutline(sx(px), sy(top), sx(px + bw) - sx(px), sy(top + h) - sy(top), argb(hot ? 0xFFFFFF : 0x0A1230, 0.9f));
            int gold = argb(0xEFE589, 0.95f);
            switch (i % 4) {                                                                                           // four bindings
                case 0 -> { g.fill(sx(px + 2), sy(top + 3), sx(px + bw - 2), sy(top + 5), gold); g.fill(sx(px + 2), sy(top + h - 5), sx(px + bw - 2), sy(top + h - 3), gold); }
                case 1 -> { for (int k = 0; k < 3; k++) g.fill(sx(px + 4), sy(top + 3 + k * 3), sx(px + bw - 4), sy(top + 4 + k * 3), gold); }
                case 2 -> g.renderOutline(sx(px + 4), sy(top + 3), sx(px + bw - 4) - sx(px + 4), sy(top + h - 3) - sy(top + 3), gold);
                default -> { g.fill(sx(px), sy(top), sx(px + 6), sy(top + 6), gold); g.fill(sx(px + bw - 6), sy(top + h - 6), sx(px + bw), sy(top + h), gold); }
            }
            float es = Math.max(0.5f, sw(20) / 16f);                                                                   // its own emblem: what the book is about
            g.pose().pushPose();
            g.pose().translate(sx(px + bw / 2), sy(top + h / 2 + 1), 0);
            g.pose().scale(es, es, 1f);
            g.renderItem(new net.minecraft.world.item.ItemStack(EMBLEMS[slot % EMBLEMS.length]), -8, -8);
            g.pose().popPose();
            if (n >= SystemLibraryRules.SKILLS_PER_BOOK) fillCircle(g, sx(px + bw / 2), sy(top - 4), sw(4), argb(0x78DCF5, 0.95f));
            else if (n > 0) fillCircle(g, sx(px + bw / 2), sy(top - 4), sw(3), argb(0xEFE589, 0.95f));
        }
        long m = v.libLearned();
        centred(g, "READING DESK", 613, 124, GOLD, 160);
        centred(g, v.libCool() > 0 ? "resting " + v.libCool() + " s" : SystemLibraryRules.STUDY_COST + " points a try", 613, 146, v.libCool() > 0 ? GREY : 0xFFA8F0D0, 160);
        centred(g, SystemLibraryRules.learnedCount(m) + " / " + SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK + " skills read", 613, 168, CYAN, 160);
        centred(g, "Cast cost -" + (100 - (int) Math.round(SystemLibraryRules.discounted(100L, m, v.libXp()))) + "%", 613, 196, 0xFFA8F0D0, 160);
        centred(g, "Rest -" + (100 - (int) Math.round(SystemLibraryRules.restFactor(m, v.libXp()) * 100)) + "%", 613, 214, 0xFFA8F0D0, 160);
        centred(g, "Damage +" + SystemLibraryRules.damageBoost(m, v.libXp()) + "%", 613, 232, 0xFFA8F0D0, 160);
        if (hoverBook >= 0) {
            SystemLibraryRules.Book hb = SystemLibraryRules.book(hoverBook);
            wrap(g, hb.title(), 536, 268, 156, WHITE, 3, 10);
            centred(g, SystemLibraryRules.learnedIn(m, hoverBook) + " / " + SystemLibraryRules.SKILLS_PER_BOOK + " read", 613, 326, CYAN, 160);
            hoverCast = 0; tip[0] = hb.title(); tip[1] = hb.a().name() + " and " + hb.b().name();
        } else wrap(g, "Click a book to open it.", 536, 268, 156, GREY, 3, 10);
    }

    private void panel(GuiGraphics g, double x0, double y0, double x1, double y1) {
        g.fillGradient(sx(x0), sy(y0), sx(x1), sy(y1), argb(0x0B1530, 0.98f), argb(0x070E22, 0.98f));
        g.renderOutline(sx(x0), sy(y0), sx(x1) - sx(x0), sy(y1) - sy(y0), argb(0x78DCF5, 0.6f));
    }

    /** One emblem per shelf place, row by row (combat, defence, magic, skills, authority, evolution, forms). */
    private static final net.minecraft.world.item.Item[] EMBLEMS = {
            net.minecraft.world.item.Items.IRON_SWORD, net.minecraft.world.item.Items.BOW, net.minecraft.world.item.Items.CROSSBOW, net.minecraft.world.item.Items.TRIDENT,
            net.minecraft.world.item.Items.SHIELD, net.minecraft.world.item.Items.IRON_CHESTPLATE, net.minecraft.world.item.Items.TURTLE_HELMET, net.minecraft.world.item.Items.OBSIDIAN,
            net.minecraft.world.item.Items.BLAZE_POWDER, net.minecraft.world.item.Items.AMETHYST_SHARD, net.minecraft.world.item.Items.ENDER_PEARL, net.minecraft.world.item.Items.SNOWBALL,
            net.minecraft.world.item.Items.EXPERIENCE_BOTTLE, net.minecraft.world.item.Items.SPYGLASS, net.minecraft.world.item.Items.COMPASS, net.minecraft.world.item.Items.FEATHER,
            net.minecraft.world.item.Items.GOLDEN_HELMET, net.minecraft.world.item.Items.BELL, net.minecraft.world.item.Items.GOLD_INGOT, net.minecraft.world.item.Items.EMERALD,
            net.minecraft.world.item.Items.NETHER_STAR, net.minecraft.world.item.Items.EGG, net.minecraft.world.item.Items.TOTEM_OF_UNDYING, net.minecraft.world.item.Items.DRAGON_BREATH,
            net.minecraft.world.item.Items.NETHERITE_SWORD, net.minecraft.world.item.Items.IRON_AXE, net.minecraft.world.item.Items.FISHING_ROD, net.minecraft.world.item.Items.ARMOR_STAND};

    /** The open book: two pages unfold from the spine; the left page has the cover tag, the title and the lore, the right page the two skills the book can teach, the Study button and the Close button. */
    private void openedBook(GuiGraphics g, int mx, int my) {
        SystemLibraryRules.Book b = SystemLibraryRules.book(openBook);
        if (b == null) { openBook = -1; return; }
        float e = Math.min(1f, (t() - bookOpenAt) / 12f);
        float ease = 1f - (1f - e) * (1f - e) * (1f - e);
        int rgb = SystemSkillCatalogue.COLOURS[1 + openBook % (SystemSkillCatalogue.COLOURS.length - 1)];
        double half = 262 * ease;
        g.fillGradient(sx(385 - half), sy(104), sx(385), sy(430), argb(0x13244E, 0.97f), argb(0x08122C, 0.97f));
        g.fillGradient(sx(385), sy(104), sx(385 + half), sy(430), argb(0x13244E, 0.97f), argb(0x08122C, 0.97f));
        g.renderOutline(sx(385 - half), sy(104), sx(385 + half) - sx(385 - half), sy(430) - sy(104), argb(0xEFE589, 0.85f));
        g.fill(sx(384), sy(104), sx(386), sy(430), argb(0xEFE589, 0.7f));                                              // the spine
        for (int k = 0; k < 4; k++) g.fill(sx(385 - half) + 2, sy(112 + k * 3), sx(385 - 6), sy(113 + k * 3), argb(rgb, 0.10f * (4 - k)));     // the page edges
        if (ease < 0.9f) return;                                                                                     // the text appears once the pages are open
        fillCircle(g, sx(200), sy(180), sw(46), argb(rgb, 0.40f));
        g.renderOutline(sx(154), sy(134), sx(246) - sx(154), sy(226) - sy(134), argb(rgb, 0.0f));
        small(g, b.tag(), 200, 180, WHITE, 2.4f, 90);
        wrap(g, b.title(), 130, 244, 230, GOLD, 2, 10);
        wrap(g, b.lore(), 130, 282, 236, 0xFFB8D4F0, 9, 10);
        text(g, "Read " + SystemLibraryRules.learnedIn(v.libLearned(), openBook) + " of " + SystemLibraryRules.SKILLS_PER_BOOK, 130, 408, CYAN, false, 230);
        for (int i = 0; i < SystemLibraryRules.SKILLS_PER_BOOK; i++) {
            SystemLibraryRules.Skill sk = b.skill(i);
            boolean got = SystemLibraryRules.learned(v.libLearned(), openBook, i);
            double top = 124 + i * 84;
            g.fill(sx(412), sy(top), sx(646), sy(top + 74), got ? argb(0x1E8CA8, 0.45f) : argb(0x0A1230, 0.6f));
            g.renderOutline(sx(412), sy(top), sx(646) - sx(412), sy(top + 74) - sy(top), argb(got ? 0x78DCF5 : 0x5A6A90, got ? 0.9f : 0.5f));
            text(g, sk.name(), 424, top + 16, got ? WHITE : GREY, false, 210);
            wrap(g, sk.text(), 424, top + 28, 214, got ? 0xFFA8F0D0 : 0xFF7F8FB0, 2, 10);
            int idx = SystemLibraryRules.skillIndex(openBook, i), xp = v.libXp() != null && idx < v.libXp().length ? v.libXp()[idx] : 0, lv = got ? Math.max(1, SystemLibraryRules.levelOf(xp)) : 0;
            text(g, got ? "Level " + lv + " / " + SystemLibraryRules.MAX_LEVEL : "not yet read", 424, top + 62, got ? CYAN : GREY, false, 90);
            if (got) {
                int lo = lv <= 1 ? 0 : SystemLibraryRules.THRESH[lv - 2], hi = SystemLibraryRules.nextAt(xp);
                float share = xp >= SystemLibraryRules.MAX_XP ? 1f : (xp - lo) / (float) Math.max(1, hi - lo);
                g.fill(sx(506), sy(top + 58), sx(582), sy(top + 66), argb(0x0A1230, 0.9f));                                  // the XP bar
                g.fill(sx(506), sy(top + 58), sx(506 + 76 * share), sy(top + 66), argb(0x78DCF5, 0.9f));
                g.renderOutline(sx(506), sy(top + 58), sx(582) - sx(506), sy(top + 66) - sy(top + 58), argb(0xEFE589, 0.6f));
                boolean canTrain = xp < SystemLibraryRules.MAX_XP && v.points() >= 1, hotT = mx >= sx(590) && mx < sx(640) && my >= sy(top + 54) && my < sy(top + 70);
                g.fill(sx(590), sy(top + 54), sx(640), sy(top + 70), canTrain ? argb(0xEFE589, hotT ? 0.5f : 0.25f) : argb(0x0E1838, 0.7f));
                g.renderOutline(sx(590), sy(top + 54), sx(640) - sx(590), sy(top + 70) - sy(top + 54), argb(canTrain ? 0xEFE589 : 0x5A6A90, 0.8f));
                centred(g, xp >= SystemLibraryRules.MAX_XP ? "MAX" : "+XP 1pt", 615, top + 62, canTrain ? WHITE : GREY, 46);
            }
        }
        String why = SystemLibraryRules.refusal(openBook, v.libLearned(), v.points(), v.libCool() > 0 ? 1L : 1L, v.libCool() > 0 ? 1L + v.libCool() * 20L : 0L);
        boolean ready = why == null;
        boolean hotStudy = mx >= sx(430) && mx < sx(630) && my >= sy(300) && my < sy(334);
        g.fill(sx(430), sy(300), sx(630), sy(334), ready ? argb(0xEFE589, hotStudy ? 0.5f : 0.25f) : argb(0x0E1838, 0.7f));
        g.renderOutline(sx(430), sy(300), sx(630) - sx(430), sy(334) - sy(300), argb(ready ? 0xEFE589 : 0x5A6A90, ready ? 0.95f : 0.55f));
        centred(g, ready ? "STUDY  -  " + SystemLibraryRules.STUDY_COST + " points" : "STUDY", 530, 317, ready ? WHITE : GREY, 190);
        String note = ready ? (v.libFails() >= SystemLibraryRules.PITY ? "The next try is certain." : "A try teaches half the time.") : why.replace("《", "").replace("》", "");
        wrap(g, note, 430, 342, 200, ready ? 0xFFFFE9A8 : 0xFF9FB8D8, 2, 10);
        boolean hotClose = mx >= sx(430) && mx < sx(630) && my >= sy(380) && my < sy(412);
        g.fill(sx(430), sy(380), sx(630), sy(412), argb(0x0E1838, hotClose ? 0.95f : 0.75f));
        g.renderOutline(sx(430), sy(380), sx(630) - sx(430), sy(412) - sy(380), argb(0xEFE589, hotClose ? 0.9f : 0.5f));
        centred(g, "Close the book", 530, 396, hotClose ? WHITE : 0xFF9FB8D8, 190);
    }

    private boolean clickLibrary(double mx, double my) {
        if (openBook < 0) {
            if (hoverBook < 0) return false;
            openBook = hoverBook;
            bookOpenAt = t();
            return true;
        }
        for (int i = 0; i < SystemLibraryRules.SKILLS_PER_BOOK; i++) {
            double top = 124 + i * 84;
            if (SystemLibraryRules.learned(v.libLearned(), openBook, i) && mx >= sx(590) && mx < sx(640) && my >= sy(top + 54) && my < sy(top + 70)) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_TRAIN, SystemLibraryRules.skillIndex(openBook, i))); return true; }
        }
        if (mx >= sx(430) && mx < sx(630) && my >= sy(300) && my < sy(334)) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_STUDY, openBook)); return true; }
        if ((mx >= sx(430) && mx < sx(630) && my >= sy(380) && my < sy(412)) || mx < sx(123) || mx > sx(647)) { openBook = -1; return true; }
        return true;
    }

    private void evolve(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < TREE.length; i++) {
            SystemRules.Node n = TREE[i];
            double cx = TREE_POS[i][0] / 10.0, cy = TREE_POS[i][1] / 10.0, r = TREE_POS[i][2] / 10.0;
            boolean own = owns(n), canBuy = can(n);
            double dx = mx - sx(cx), dy = my - sy(cy);
            boolean hot = dx * dx + dy * dy <= (r * K) * (r * K);
            if (hot) { hoverTree = i; hoverNode = n.ordinal(); tip[0] = n.english; tip[1] = n.blurb; tip[2] = own ? "owned" : (n.requires >= 0 && (v.owned() & (1L << n.requires)) == 0L ? "needs " + SystemRules.Node.byOrdinal(n.requires).english : n.cost + " points" + (canBuy ? "  (click to buy)" : "  (not enough points)")); }
            int rr = (int) ((r - 4) * K);
            if (own) fillCircle(g, sx(cx), sy(cy), rr, argb(0x1E8CA8, 0.6f));
            else if (canBuy) fillCircle(g, sx(cx), sy(cy), rr, argb(0xEFE589, hot ? 0.3f : 0.15f));
            String tg = tag(n), c = own ? "ok" : String.valueOf(n.cost);
            g.drawString(font, tg, sx(cx) - font.width(tg) / 2, sy(cy) - 9, own ? 0xFFA8F0D0 : WHITE, false);
            g.drawString(font, c, sx(cx) - font.width(c) / 2, sy(cy) + 1, own ? CYAN : canBuy ? GOLD : GREY, false);
        }
        detail(g, v.spFailed() ? "Complex Doppelganger SP: the first try failed, the retry will work." : "Hover a skill for its details, click it to buy.");
    }

    private static void fillCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private void merge(GuiGraphics g, int mx, int my) {
        SystemRules.Node[] ns = SystemRules.Node.values();
        List<SystemRules.Node> own = new ArrayList<>();
        for (SystemRules.Node n : ns) if (owns(n)) own.add(n);
        double[] ys = {91, 176, 262, 348};                                              // slot tops (measured); slots are 76 wide and 74 high; the left column starts at x 63.5 and the right one at x 626.5
        for (int i = 0; i < 8; i++) {
            double px = i < 4 ? 63.5 : 626.5, py = ys[i % 4];
            if (i >= own.size()) continue;
            SystemRules.Node n = own.get(i);
            boolean hot = mx >= sx(px) && mx < sx(px + 76) && my >= sy(py) && my < sy(py + 74);
            if (hot) { hoverNode = n.ordinal(); tip[0] = n.english; tip[1] = "Click to scrap it for " + SystemRules.scrapValue(n) + " points."; }
            small(g, tag(n), px + 38, py + 27, hot ? GOLD : WHITE, 1f, 70);
            small(g, "+" + SystemRules.scrapValue(n), px + 38, py + 47, CYAN, 1f, 70);
        }
        centred(g, "Consolidation", 384, 190, GOLD, 190);
        if (v.stage() >= SystemState.STAGE_LADY) {
            small(g, "She lists skills you", 384, 218, GREY, 1f, 190);
            small(g, "have fully mastered,", 384, 238, GREY, 1f, 190);
            small(g, "you pick which to scrap.", 384, 258, GREY, 1f, 190);
        } else { small(g, "Needs the", 384, 224, GREY, 1f, 190); small(g, "System Lady.", 384, 244, GREY, 1f, 190); }
        centred(g, v.stage() >= SystemState.STAGE_LADY ? "Ask her to look" : "Locked", 384.5, 386, v.stage() >= SystemState.STAGE_LADY ? WHITE : GREY, 190);
    }

    private void library(GuiGraphics g, int mx, int my) {
        if (SystemLook.books()) { libraryBooks(g, mx, my); return; }
        SystemRules.Node[] ns = SystemRules.Node.values();
        int tree = 0, treeAll = 0, sword = 0, swordAll = 0;
        SystemRules.Node next = null;
        for (SystemRules.Node n : ns) {
            boolean isSword = n.ordinal() >= SystemRules.Node.SWORD_SENSORY.ordinal();
            if (isSword) { swordAll++; if (owns(n)) sword++; } else { treeAll++; if (owns(n)) tree++; else if (next == null || n.cost < next.cost) next = n; }
        }
        boolean eye = owns(SystemRules.Node.HEAVENSIGHT);
        String[] tag = {"HVN", "SWD", "SKL"};
        String[] title = {"Heavensight", "Sword abilities", "System skills"};
        String[] sub = {eye ? "open" : "to awaken", sword + " / " + swordAll + " open", tree + " / " + treeAll + " bought"};
        String[] body = {
                eye ? "Heavensight is open. Look at a creature with the sword in hand to read its level, mana and weak points. Core Pierce uses what it reads."
                    : "Awaken Heavensight on the Evolve page (" + SystemRules.Node.HEAVENSIGHT.cost + " points) and the sword can read any creature you look at.",
                "Telekinesis is always open. The rest open with points on the Sword page. Sneak + right click on the sword picks an ability.",
                next == null ? "Every System skill is bought. She has nothing left to teach you." : "Next cheapest: " + next.english + " for " + next.cost + " points. " + next.blurb};
        int[] ys = {168, 281, 394};
        boolean[] on = {eye, sword > 0, tree > 0};
        for (int i = 0; i < 3; i++) {
            small(g, tag[i], 421, ys[i], on[i] ? CYAN : GREY, 2f, 110);
            text(g, title[i], 498, ys[i] - 10, on[i] ? WHITE : GREY, false, 220);
            text(g, sub[i], 498, ys[i] + 10, on[i] ? 0xFFA8F0D0 : 0xFF7F8FB0, false, 220);
            if (mx >= sx(361) && mx < sx(722) && my >= sy(ys[i] - 50) && my < sy(ys[i] + 50)) { hoverCast = i; tipWrap(title[i], body[i]); }
        }
    }

    /** fills the three tooltip lines with a title and a body wrapped on spaces */
    private void tipWrap(String title, String body) {
        java.util.Arrays.fill(tip, null);
        tip[0] = title;
        StringBuilder cur = new StringBuilder();
        int line = 1;
        for (String word : body.split(" ")) {
            if (cur.length() + word.length() + 1 > 40 && cur.length() > 0) { if (line < tip.length) tip[line++] = cur.toString(); cur.setLength(0); }
            if (cur.length() > 0) cur.append(' ');
            cur.append(word);
        }
        if (cur.length() > 0 && line < tip.length) tip[line] = cur.toString();
    }

    private int hoverCast = -1;

    private static final String[] SW_NAME = {"Her chatter", "Top Priority", "Forecast", "Sword AI"};
    private static final String[] SW_COST = {"free", "40000 Authority", "150 Authority", "free"};
    private static final String[] SW_SHORT = {"She talks in chat now and then.", "Saves you from a killing hit.", "Dodges a quarter of the hits.", "He hunts the strongest foe alone."};
    private static final String[] SW_BODY = {
            "She speaks in chat now and then: greetings, new skills, warnings.",
            "A hit that would kill you leaves you at half health instead.",
            "A quarter of the hits from creatures are predicted and missed.", "When you are not controlling him, Shishou picks the highest-EP hostile in reach as his own target and attacks it, also when thrown by Telekinesis."};

    private void casts(GuiGraphics g, int mx, int my) {
        SystemCastRules.Cast[] cs = java.util.Arrays.stream(SystemCastRules.Cast.values()).filter(c -> !c.passive()).toArray(SystemCastRules.Cast[]::new);
        int total = cs.length + SystemCastRules.SW_COUNT, rows = 7, max = Math.max(0, total - rows);
        castScroll = Math.max(0, Math.min(max, castScroll));
        for (int k = 0; k < rows && castScroll + k < total; k++) {
            int e = castScroll + k;
            double top = 100 + 47 * k;                                                     // row tops of the picture, measured: 47 apart (the old 46.8 drifted); the pill of a row starts 9 below its top
            boolean isSw = e >= cs.length;
            String name, cost, d, help;
            boolean own, on;
            int id;
            if (!isSw) {
                SystemCastRules.Cast c = cs[e];
                own = owns(c.node);
                name = c.english; cost = c.cost + " Authority  (" + v.authority() / c.cost + " casts)";
                d = own ? "Ready  -  rests " + (c.cooldownTicks / 20) + " s" + (c.range > 0 ? "  -  range " + (int) c.range : "") : "Locked  -  needs " + c.node.english;
                on = own && !SystemCastRules.autoOff(v.castOff(), c.ordinal());
                help = own ? "Switch: may she use this on her own when she takes control? You can still cast it yourself." : "Locked: needs " + c.node.english;
                id = c.ordinal();
            } else {
                int w = e - cs.length;
                own = true;
                name = SW_NAME[w]; cost = SW_COST[w]; d = SW_SHORT[w];
                on = !SystemCastRules.switchOff(v.castOff(), w);
                help = "Switch: " + SW_BODY[w] + (w > 0 && w < 3 && v.stage() < SystemState.STAGE_LADY ? " Only the System Lady can do this." : "");
                id = 100 + w;
            }
            boolean row = mx >= sx(70) && mx < sx(706) && my >= sy(top) && my < sy(top + 46);
            boolean pill = mx >= sx(618) && mx < sx(692) && my >= sy(top + 9) && my < sy(top + 33);
            if (row) {
                hoverCast = id;
                castPill = pill;
                tipWrap(name, help);
                tip[5] = own ? (on ? "on  (click the switch to turn off)" : "off  (click the switch to turn on)") : null;
                g.fill(sx(120), sy(top + 2), sx(606), sy(top + 44), argb(0x2E8CAC, 0.12f));
            }
            String tg = isSw ? "AI" : SystemSkillCatalogue.tag(name);                    // the empty slot of every row of the picture carries the tag of its skill
            if (isSw) tg = w3(name);
            g.drawString(font, tg, sx(95) - font.width(tg) / 2, sy(top + 23) - 4, own ? (isSw ? 0xFFFFD98A : WHITE) : GREY, false);
            g.drawString(font, name, sx(128), sy(top + 14) - 4, own ? (isSw ? 0xFFFFD98A : WHITE) : GREY, false);
            g.drawString(font, cost, sx(598) - font.width(cost), sy(top + 14) - 4, own ? GOLD : GREY, false);
            g.drawString(font, font.plainSubstrByWidth(d, sx(560) - sx(128)), sx(128), sy(top + 32) - 4, own ? 0xFFA8F0D0 : 0xFF7F8FB0, false);
            g.blit(on ? TOGGLE_ON : TOGGLE_OFF, sx(618), sy(top + 9), sw(74), sw(24), 0, 0, on ? 268 : 260, on ? 124 : 120, on ? 268 : 260, on ? 124 : 120);       // exactly the pill of the picture (74 x 24)
            if (row && pill && own) g.renderOutline(sx(618), sy(top + 9), sw(74), sw(24), argb(0xFFFFFF, 0.7f));
        }
        small(g, "Scroll for more. Switch = she may do it on her own.", 385, 451, WHITE, 1f, 560);
    }

    private int castScroll = 0;
    private boolean castPill;

    private static String w3(String n) { return SystemSkillCatalogue.tag(n); }

    /** for the screenshot scene: scrolls the Casts rows */
    public void scrollCasts(int n) { castScroll = n; }

    /** the colour of an announcement by what it says: ranks gold, skills green, points cyan, losses red, the rest soft blue; the newest is brightest */
    private static int logColour(String t, boolean newest) {
        String s = t.toLowerCase(java.util.Locale.ROOT);
        if (s.contains("rank")) return GOLD;
        if (s.contains("fail") || s.contains("lost") || s.contains("scrapped")) return 0xFFFF9C8A;
        if (s.contains("skill") || s.contains("acquired") || s.contains("unlock")) return 0xFFA8F0D0;
        if (s.contains("point")) return CYAN;
        return newest ? WHITE : 0xFFB8D4F0;
    }

    private void record(GuiGraphics g, int mx, int my) {
        boolean stats = page == PAGE_STATS;
        List<String> l = stats ? v.stats() : v.log();
        if (l.isEmpty()) { text(g, stats ? "Reading the wielder ..." : "Nothing announced yet.", 90, 130, GREY, false, 500); }
        int rows = 11;
        int max = Math.max(0, l.size() - rows);
        scroll = Math.max(0, Math.min(max, scroll));
        for (int i = 0; i < rows && scroll + i < l.size(); i++) {
            String line = l.get(scroll + i);
            double cy = 124 + i * 26;
            if (mx >= sx(84) && mx < sx(632) && my >= sy(cy - 13) && my < sy(cy + 13)) {
                hoverCast = i;
                tipWrap(stats ? "Stats" : "Announcement", line);
                g.fill(sx(84), sy(cy - 12), sx(632), sy(cy + 12), argb(0x2E8CAC, 0.25f));
            }
            int colon = stats ? line.indexOf(": ") : -1;
            if (stats && line.startsWith(SystemStats.HEAD)) {                         // a heading of the Stats page: gold with a thin rule
                text(g, line.substring(SystemStats.HEAD.length()).replace(" ==", ""), 84, cy, GOLD, false, 548);
                g.fill(sx(84), sy(cy + 9), sx(632), sy(cy + 10), argb(0xB89A4A, 0.6f));
            } else if (colon > 0) {                                                       // Stats: the label dim, the value bright
                text(g, line.substring(0, colon + 1), 84, cy, 0xFF9FB8D8, false, 300);
                g.drawString(font, font.plainSubstrByWidth(line.substring(colon + 2), sx(632) - sx(300)), sx(300), sy(cy) - 4, CYAN, false);
            } else {
                text(g, line, 84, cy, logColour(line, scroll + i == 0), false, stats ? 548 : 500);
                if (!stats && scroll + i == 0) { String nw = "NEW"; g.drawString(font, nw, sx(632) - font.width(nw) - 2, sy(cy) - 4, GOLD, false); }
            }
        }
        if (max > 0) {                                                                // the scroll bar of the picture: a thumb in its track
            int th = Math.max(14, (int) (290 * rows / (float) l.size()));
            int ty = 108 + (int) ((290 - th) * (scroll / (float) max));
            g.fill(sx(675), sy(ty), sx(698), sy(ty + th), argb(0xEFE589, 0.8f));
        }
        centred(g, stats ? "Log" : "Stats", 234, 449, WHITE, 270);
        centred(g, "Close", 531, 449, WHITE, 270);
    }

    private void tabs(GuiGraphics g, int mx, int my) {
        int[] tp = tabPages();
        int n = tp.length, w = DW / n;
        int ty = y0 + DH + 2;
        hoverTab = -1;
        for (int k = 0; k < n; k++) {
            int i = tp[k];
            int tx = x0 + k * w;
            boolean on = i == page, hot = mx >= tx && mx < tx + w - 2 && my >= ty && my < ty + 16;
            if (hot) hoverTab = i;
            g.fill(tx, ty, tx + w - 2, ty + 15, argb(on ? 0x2E8CAC : hot ? 0x1F3A6C : 0x0E1838, on ? 0.9f : 0.85f));
            g.renderOutline(tx, ty, w - 2, 15, argb(on || hot ? 0xEFE589 : 0xB89A4A, on ? 0.95f : hot ? 0.9f : 0.55f));
            String s = label(i);
            float sc = Math.min(1f, (w - 6f) / Math.max(1, font.width(s)));                  // a long label (Sword skills) is drawn a little smaller instead of cut
            g.pose().pushPose();
            g.pose().translate(tx + (w - 2) / 2f, ty + 4 + (1f - sc) * 4f, 0);
            g.pose().scale(sc, sc, 1f);
            g.drawString(font, s, -font.width(s) / 2, 0, on || hot ? 0xFFFFFFFF : 0xFF9FB8D8, false);
            g.pose().popPose();
        }
    }

    private void notice(GuiGraphics g) {
        int ny = y0 + DH + 20;
        g.blit(NOTICE, x0, ny, DW, 26, 0, 0, 758, 114, 758, 114);
        String c = v.comment();
        if (c == null || c.isEmpty()) return;
        int n = Math.min(c.length(), (int) (Math.max(0f, t() - 6f) * 1.6f));
        g.drawString(font, font.plainSubstrByWidth(c.substring(0, n), DW - 40), x0 + 20, ny + 9, 0xFFFFF4C2, false);
    }

    private void tooltip(GuiGraphics g, int mx, int my) {
        List<Component> lines = new ArrayList<>();
        for (String s : tip) if (s != null) lines.add(Component.literal(s));
        if (!lines.isEmpty()) g.renderComponentTooltip(font, lines, mx, my);
    }

    // ---------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (booting) { booting = false; bootShown = true; return true; }
        mx = fx(mx, width) - shiftX; my = fx(my, height) - shiftY;
        if (picking) return pickerClick(mx, my);
        int[] tp = tabPages();
        int n = tp.length, w = DW / n, ty = y0 + DH + 2;
        if (my >= ty && my < ty + 16 && mx >= x0 && mx < x0 + DW) { int i = (int) ((mx - x0) / w); if (i >= 0 && i < n) { go(tp[i]); return true; } }
        if (page == PAGE_LIBRARY && SystemLook.books()) return clickLibrary(mx, my);
        if (page == PAGE_EVOLVE && SystemLook.evolveLines()) return clickLine();
        if (page == PAGE_SKILLS && SystemLook.merged()) return clickSkill();
        if ((page == PAGE_EVOLVE || page == PAGE_SKILLS || page == PAGE_SWORD) && hoverNode >= 0) {
            PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_BUY, hoverNode));
            return true;
        }
        if (page == PAGE_CASTS && castPill && hoverCast >= 100) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_TOGGLE, hoverCast)); return true; }
        if (page == PAGE_CASTS && castPill && hoverCast >= 0 && SystemCastRules.Cast.byIndex(hoverCast) != null && owns(SystemCastRules.Cast.byIndex(hoverCast).node)) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_TOGGLE, hoverCast)); return true; }
        if (page == PAGE_MERGE) {
            if (hoverNode >= 0) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_SCRAP, hoverNode)); return true; }
            if (mx >= sx(237) && mx < sx(532) && my >= sy(362) && my < sy(412)) { PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_CONSOLIDATE, 0)); onClose(); return true; }
        }
        if (page == PAGE_LOG || page == PAGE_STATS) {
            if (mx >= sx(95) && mx < sx(373) && my >= sy(423) && my < sy(478)) { go(page == PAGE_LOG ? PAGE_STATS : PAGE_LOG); return true; }
            if (mx >= sx(392) && mx < sx(670) && my >= sy(423) && my < sy(478)) { onClose(); return true; }
        }
        return false;
    }

    private void go(int i) {
        i = mapPage(i);
        if (i != PAGE_LIBRARY) openBook = -1;
        page = i;
        scroll = 0;
        if (i != PAGE_CASTS) PacketDistributor.sendToServer(new SystemNet.Req(SystemNet.KIND_REFRESH, i));      // the Casts page needs no data from the server
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sxd, double syd) {
        mx = fx(mx, width) - shiftX; my = fx(my, height) - shiftY;
        if (page == PAGE_LOG || page == PAGE_STATS) { scroll -= (int) Math.signum(syd) * 2; return true; }
        if (page == PAGE_CASTS && hoverTab < 0) { castScroll -= (int) Math.signum(syd); return true; }
        if (page == PAGE_SKILLS && SystemLook.merged() && hoverTab < 0) { skillScroll -= (int) Math.signum(syd); return true; }
        if (hoverTab >= 0) { int[] tp = tabPages(); int at = 0; for (int k = 0; k < tp.length; k++) if (tp[k] == page) at = k; go(tp[Math.floorMod(at + (syd > 0 ? -1 : 1), tp.length)]); return true; }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 && page == PAGE_LIBRARY && SystemLook.books() && openBook >= 0) { openBook = -1; return true; }         // Escape closes the open book first
        if ((page == PAGE_LOG || page == PAGE_STATS) && (key == 264 || key == 265)) { scroll += key == 264 ? 1 : -1; return true; }
        return super.keyPressed(key, scan, mods);
    }
}
