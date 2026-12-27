package com.newuniverse.nusmp.client.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarLooks;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The avatar workshop: the races on the left, the body turning on its pedestal in the middle, its looks or skills on the right and, under them, everything it will be able to do.
 * With {@code number} 0 it makes a new avatar and nothing happens until Create; otherwise it edits that avatar and each click applies at once. The server decides everything.
 */
public final class AvatarCreatorScreen extends Screen {
    private static final int W = 384, H = 232;
    private static final int TEXT = 0xFFE4F0FC, RED = 0xFFE0606A;
    /** The Mind Web's own colours: night blue and silver, or the God's black violet and gold. */
    private final int INK, RIM, RIM2, ACC, DIM, GLASS;
    private static final int PREVIEW_ID = -7_700_001;

    private record Btn(int x, int y, int w, int h, Runnable run) {}

    private final List<Btn> buttons = new ArrayList<>();
    private final int number;
    private CompoundTag state;
    /** A race of the server's list: one of Tensura's by its short name, another mod's by its id. */
    private String family = "HUMAN", essence = "";
    private final boolean fromMenu;
    private int hair, eyes, size = 100, build = 100, weapon, tab, skillPage, abilityPage, racePage, left, top;
    private int armed = -1;
    private AvatarLooks.Style style = AvatarLooks.Style.NONE;
    /** The rows of the two looks tabs, by the name the server knows them by. */
    private static final String[] BODY_ROWS = {"cut", "hair", "eyes", "height", "build"}, CLOTH_ROWS = {"outfit", "main", "trim", "hat", "weapon", "quality"};
    private final Set<String> picks = new LinkedHashSet<>();
    private EditBox name;
    private String typed = "";
    private CloneEntity preview;
    private float scale = 1, turn = 25;
    private Component note;
    private long noteUntil;
    /** How many avatars there were when Create was pressed; -1 = not waiting. */
    private int before = -1;

    /** {@code fromMenu}: closing goes back to the Avatar Menu; else straight back to the game. */
    public AvatarCreatorScreen(CompoundTag state, int number, boolean fromMenu) {
        super(Component.literal("Avatar workshop"));
        this.state = state;
        this.number = number;
        this.fromMenu = fromMenu;
        boolean god = state.getBoolean("god");
        INK = god ? 0xFF0B0512 : 0xFF050A16;
        RIM = god ? 0xFFF2D98A : 0xFFCEDCEC;
        RIM2 = god ? 0xFF8A6A2A : 0xFF5A7896;
        ACC = god ? 0xFFC9A0FF : 0xFF78DEFF;
        DIM = god ? 0xFFA896BC : 0xFF849CB8;
        GLASS = god ? 0xD72A1540 : 0xD7142E48;
        ListTag defaults = state.getList("defaults", Tag.TAG_STRING);
        for (int k = 0; k < defaults.size(); k++) picks.add(defaults.getString(k));
        read();
    }

    void update(CompoundTag s) {
        state = s;
        if (before >= 0 && s.getList("avatars", Tag.TAG_COMPOUND).size() > before) {       // it is born
            minecraft.setScreen(fromMenu ? new MindWebScreen(s) : null);
            return;
        }
        before = -1;                                               // refused: the choices stay, and the server says why
        if (s.contains("note")) {
            note = Component.Serializer.fromJson(s.getString("note"), minecraft.level.registryAccess());
            noteUntil = System.currentTimeMillis() + 6000;
            s.remove("note");
        }
        read();
    }

    /** For the screenshot run. */
    public void show(AvatarRules.Family f, int tab, int... style) {
        this.style = AvatarLooks.Style.of(style);
        if (number == 0) pick(f.name());
        this.tab = tab;
    }

    private CompoundTag avatar() {
        ListTag all = state.getList("avatars", Tag.TAG_COMPOUND);
        return number >= 1 && number <= all.size() ? all.getCompound(number - 1) : null;
    }

    private void read() {
        CompoundTag v = avatar();
        if (v == null) return;
        family = v.getString("family");
        hair = v.getInt("hair");
        eyes = v.getInt("eyes");
        style = AvatarLooks.Style.of(v.getIntArray("style"));
        if (armed != v.getInt("weapon")) weapon = armed = v.getInt("weapon");      // a choice not given yet stays
        size = v.getInt("size");
        build = v.getInt("build");
        picks.clear();
        ListTag on = v.getList("skills", Tag.TAG_STRING);
        for (int k = 0; k < on.size(); k++) picks.add(on.getString(k));
    }

    private void pick(String f) {
        family = f;
        size = f.equals("GOBLIN") ? 85 : f.equals("DWARF") ? 92 : f.equals("GIANT") ? 115 : 100;
        abilityPage = 0;
    }

    @Override
    protected void init() {
        CompoundTag v = avatar();
        String text = name != null ? name.getValue() : v != null ? v.getString("name") : typed;
        scale = Math.min(1f, Math.min(width / (float) W, height / (float) H));
        left = (int) ((width - W * scale) / 2);
        top = (int) ((height - H * scale) / 2);
        name = new EditBox(font, 128, 30, 104, 14, Component.literal("Name"));
        name.setMaxLength(24);
        name.setHint(Component.literal("Name, or auto"));
        name.setValue(text);
    }

    @Override public boolean isPauseScreen() { return false; }

    private static void ask(String action, int number, String word) {
        PacketDistributor.sendToServer(new AvatarPathNet.Act(action, number, word));
    }

    private CompoundTag race() {
        ListTag races = state.getList("races", Tag.TAG_COMPOUND);
        for (int k = 0; k < races.size(); k++) if (races.getCompound(k).getString("key").equals(family)) return races.getCompound(k);
        return new CompoundTag();
    }

    /** Back to where it was opened from; an edited avatar keeps the typed name. */
    private void back() {
        CompoundTag v = avatar();
        if (v != null && !name.getValue().isBlank() && !name.getValue().equals(v.getString("name"))) ask("name", number, name.getValue());
        minecraft.setScreen(fromMenu ? new MindWebScreen(state) : null);
    }

    @Override public void onClose() { back(); }

    private void confirm() {
        PacketDistributor.sendToServer(new AvatarPathNet.Create(family, name.getValue(), hair, eyes, size, build, weapon, essence, List.copyOf(picks).subList(0, Math.min(64, picks.size())), style));
        before = state.getList("avatars", Tag.TAG_COMPOUND).size();
    }

    // ------------------------------------------------------------------ drawing
    private void box(GuiGraphics g, int x, int y, int w, int h, int c, int fill, int rim) {
        cut(g, x, y, w, h, c, rim);
        cut(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, c - 1), INK);
        cut(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, c - 1), fill);
    }

    private static void cut(GuiGraphics g, int x, int y, int w, int h, int c, int color) {
        for (int i = 0; i < c; i++) {
            g.fill(x + c - i, y + i, x + w - c + i, y + i + 1, color);
            g.fill(x + c - i, y + h - 1 - i, x + w - c + i, y + h - i, color);
        }
        g.fill(x, y + c, x + w, y + h - c, color);
    }

    private void text(GuiGraphics g, String s, int x, int y, int color, float size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size, size, 1);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    private void centred(GuiGraphics g, String s, int x, int y, int color, float size) {
        text(g, s, x - (int) (font.width(s) * size / 2), y, color, size);
    }

    private void button(GuiGraphics g, int x, int y, int w, int h, String label, boolean on, int mx, int my, Runnable run) {
        boolean over = mx >= x && mx < x + w && my >= y && my < y + h;
        box(g, x, y, w, h, 3, on ? 0x7078DEFF : over ? 0x4078DEFF : 0x60000000, on || over ? RIM : RIM2);
        centred(g, label, x + w / 2, y + (h - 6) / 2, TEXT, Math.min(0.7f, (w - 6f) / font.width(label)));   // a long word shrinks to its button
        buttons.add(new Btn(x, y, w, h, run));
    }

    private static String nice(String s) {
        String t = s.substring(s.indexOf(':') + 1).replace('_', ' ').toLowerCase(Locale.ROOT);
        return t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    /** An item picture inside a scaled screen. */
    static void item(GuiGraphics g, net.minecraft.client.gui.Font font, net.minecraft.world.item.Item what, int count, int x, int y, float size) {
        var stack = new net.minecraft.world.item.ItemStack(what, Math.max(1, count));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size, size, 1);
        g.renderItem(stack, 0, 0);
        g.renderItemDecorations(font, stack, 0, 0);
        g.pose().popPose();
    }

    static String skillName(String id) {
        var skill = SkillAPI.getSkillRegistry().get(ResourceLocation.parse(id));
        var shown = skill == null ? null : skill.getName();
        return shown == null ? nice(id) : shown.getString();
    }

    private static List<String> strings(CompoundTag t, String key) {
        ListTag l = t.getList(key, Tag.TAG_STRING);
        List<String> out = new ArrayList<>();
        for (int k = 0; k < l.size(); k++) out.add(l.getString(k));
        return out;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        buttons.clear();
        int mx = (int) ((mouseX - left) / scale), my = (int) ((mouseY - top) / scale);
        boolean fresh = number == 0, custom = state.getBoolean("custom");
        ListTag races = state.getList("races", Tag.TAG_COMPOUND);
        CompoundTag race = race(), v = avatar();

        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(scale, scale, 1);
        box(g, 2, 2, W - 4, H - 4, 11, INK, RIM);
        centred(g, fresh ? "SHAPE A NEW AVATAR" : "CUSTOMIZE AVATAR", W / 2, 10, TEXT, 1f);
        g.fill(100, 21, W - 100, 22, RIM2);

        // races
        box(g, 8, 26, 112, 176, 6, GLASS, RIM2);
        text(g, fresh ? "Race" : "Race (set at birth)", 14, 31, DIM, 0.65f);
        int perPage = races.size() > 16 ? 14 : 16, racePages = Math.max(1, (races.size() + perPage - 1) / perPage), page = Math.floorMod(racePage, racePages);
        if (racePages > 1) button(g, 12, 181, 104, 15, "More races " + (page + 1) + "/" + racePages, false, mx, my, () -> racePage++);
        for (int k = 0; k < perPage && page * perPage + k < races.size(); k++) {
            CompoundTag r = races.getCompound(page * perPage + k);
            String f = r.getString("key"), shown = font.plainSubstrByWidth(r.getString("name"), 66);
            int x = 12 + (k % 2) * 53, y = 40 + (k / 2) * 20;
            boolean ok = r.getBoolean("ok"), on = f.equals(family);
            if (fresh) button(g, x, y, 51, 18, shown, on, mx, my, () -> pick(f));
            else {
                box(g, x, y, 51, 18, 3, on ? 0x7078DEFF : 0x60000000, on ? RIM : 0x402A3A52);
                centred(g, shown, x + 25, y + 6, on ? TEXT : RIM2, 0.7f);
            }
            if (fresh && !ok) g.fill(x + 45, y + 3, x + 48, y + 6, RED);
        }

        // pedestal
        box(g, 124, 26, 112, 176, 6, 0x50000000, RIM2);
        for (int r = 0; r < 4; r++) g.fill(146 + r * 5, 178 + r * 2, 214 - r * 5, 180 + r * 2, 0x6078DEFF);
        preview(g);
        button(g, 130, 186, 20, 12, "<", false, mx, my, () -> turn -= 45);
        button(g, 210, 186, 20, 12, ">", false, mx, my, () -> turn += 45);
        centred(g, "drag to turn", 180, 190, DIM, 0.55f);

        // looks or skills
        box(g, 240, 26, 136, 98, 6, GLASS, RIM2);
        int tabs = fresh ? 4 : 3, tw = 128 / tabs;
        for (int k = 0; k < tabs; k++) {
            int which = new int[]{0, 3, 1, 2}[k];
            button(g, 244 + k * (tw + 1), 29, tw - 1, 12, new String[]{"Looks", "Outfit", "Skills", "Essence"}[k], tab == which, mx, my, () -> tab = which);
        }
        if (tab == 0 || tab == 3) {
            String[] rows = tab == 0 ? BODY_ROWS : CLOTH_ROWS;
            var body = state.getBoolean("painted") ? AvatarCloneRenderer.paint(family) : null;
            for (int k = 0; k < rows.length; k++) {
                String row = rows[k];
                boolean weapons = row.equals("weapon") || row.equals("quality"), on = custom || weapons;
                int y = 43 + k * 13;
                if (on) {
                    button(g, 245, y, 14, 12, "<", false, mx, my, () -> change(row, -1));
                    button(g, 357, y, 14, 12, ">", false, mx, my, () -> change(row, 1));
                }
                centred(g, label(row), 304, y + 3, on ? TEXT : DIM, 0.7f);
                if (body == null) continue;
                switch (row) {
                    case "hair" -> swatch(g, 344, y + 1, hair == 0 ? body.hair()[2] : AvatarLooks.HAIR[hair - 1][2]);
                    case "eyes" -> swatch(g, 344, y + 1, eyes == 0 ? body.eyes()[1] : AvatarLooks.EYES[eyes - 1][1]);
                    case "main" -> swatch(g, 344, y + 1, AvatarLooks.shown(body, style, 0));
                    case "trim" -> swatch(g, 344, y + 1, AvatarLooks.shown(body, style, 1));
                    default -> { }
                }
            }
            if (tab == 3 && !fresh && weapon != v.getInt("weapon"))
                button(g, 130, 170, 100, 13, "Give it: " + String.format(Locale.ROOT, "%,d", Math.max(500, weaponPrice())) + " magicule", true, mx, my, () -> ask("arm", number, String.valueOf(weapon)));
            if (!custom) centred(g, "Unlock Customize (ladder step 6) to change", 308, 120, RED, 0.5f);
        } else if (tab == 2) {
            ListTag all = state.getList("essences", Tag.TAG_COMPOUND);
            button(g, 245, 44, 126, 12, "None", essence.isEmpty(), mx, my, () -> essence = "");
            for (int k = 0; k < Math.min(4, all.size()); k++) {
                CompoundTag e = all.getCompound(k);
                int have = e.getInt("have");
                button(g, 245, 57 + k * 13, 126, 12, e.getString("name") + (have == 2 ? " (heart)" : have == 1 ? " (parts)" : ""), essence.equals(e.getString("id")), mx, my, () -> beast(e.getString("id")));
                if (have == 0) g.fill(366, 60 + k * 13, 369, 63 + k * 13, RED);
            }
            text(g, "Uses 1 heart or 6 to 8 parts that you carry.", 246, 112, DIM, 0.5f);
        } else {
            List<String> all = strings(state, "pickable");
            java.util.Set<String> uniques = new java.util.HashSet<>(strings(state, "uniques"));
            if (all.isEmpty()) text(g, "You have no skill that can be given.", 246, 48, DIM, 0.6f);
            int pages = Math.max(1, (all.size() + 4) / 5), at = Math.floorMod(skillPage, pages);
            for (int k = 0; k < 5 && at * 5 + k < all.size(); k++) {
                String id = all.get(at * 5 + k);
                button(g, 245, 44 + k * 13, 126, 12, (picks.contains(id) ? "\u2714 " : "") + skillName(id) + (uniques.contains(id) ? " \u2605" : ""), picks.contains(id), mx, my, () -> {
                    if (!picks.contains(id) && uniques.contains(id) && picks.stream().filter(uniques::contains).count() >= state.getInt("uniqueLimit")) {
                        note = Component.literal("At most " + state.getInt("uniqueLimit") + " Unique Skills (\u2605) for one avatar.");
                        noteUntil = System.currentTimeMillis() + 4000;
                        return;
                    }
                    if (!picks.remove(id)) picks.add(id);
                    if (!fresh) ask("skill", number, id);
                });
            }
            if (pages > 1) button(g, 245, 110, 126, 11, "More " + (at + 1) + "/" + pages, false, mx, my, () -> skillPage++);
        }

        // what it will be able to do
        box(g, 240, 128, 136, 74, 6, GLASS, RIM2);
        text(g, fresh ? "It will have" : "It has", 246, 132, ACC, 0.7f);
        List<String> lines = new ArrayList<>();
        if (v != null && v.contains("abilities")) strings(v, "abilities").forEach(id -> lines.add(skillName(id)));
        else {
            strings(race, "abilities").forEach(id -> lines.add(skillName(id) + " (race)"));
            picks.forEach(id -> lines.add(skillName(id) + " (yours)"));
            if (v != null) strings(v, "traits").forEach(id -> lines.add(skillName(id) + " (trait)"));
        }
        if (fresh && !essence.isEmpty()) lines.add("Skills of the " + nice(essence) + (essence.equals("CHIMERA") ? "" : " dragon"));
        lines.add("Signature strike (in fights)");
        if (fresh) lines.add(state.getBoolean("traitChoice") ? "Then: choose 1 of 3 traits" : state.getBoolean("second") ? "+ 1 random trait, perhaps a Unique Skill" : "No trait yet (ladder step 3)");
        int rows = 7, pages = Math.max(1, (lines.size() + rows - 1) / rows), at = Math.floorMod(abilityPage, pages);
        for (int k = 0; k < rows && at * rows + k < lines.size(); k++) text(g, font.plainSubstrByWidth(lines.get(at * rows + k), 200), 246, 142 + k * 8, TEXT, 0.6f);
        if (pages > 1) button(g, 342, 130, 30, 10, (at + 1) + "/" + pages, false, mx, my, () -> abilityPage++);

        // bottom: price and confirm
        if (fresh) {
            int medium = race.getInt("medium");
            long ep = race.getLong("ep");
            var what = medium > 0 ? medium() : null;
            String need = String.format(Locale.ROOT, "%,d magicule", state.getLong("cost") + weaponPrice()) + (what != null ? ", " + medium + "x " + what.getDescription().getString() + " in off hand" : "") + (ep > 0 ? String.format(Locale.ROOT, ", %,d EP", ep) : "");
            text(g, font.plainSubstrByWidth(need, what != null ? 340 : 368), what != null ? 26 : 10, 206, race.getBoolean("ok") ? DIM : RED, 0.65f);
            if (what != null) item(g, font, what, medium, 9, 206, 0.9f);
            if (!family.equals("HUMAN") && !custom) text(g, "Other races need Customize (ladder step 6).", 26, 215, RED, 0.65f);
            boolean room = state.getList("avatars", Tag.TAG_COMPOUND).size() < state.getInt("places");
            if (!room && (custom || family.equals("HUMAN"))) text(g, "No free place: all " + state.getInt("places") + " are used.", what != null ? 26 : 10, 215, RED, 0.65f);
            button(g, 252, 207, 70, 17, before >= 0 ? "..." : "Create", race.getBoolean("ok") && room, mx, my, () -> confirm());
            button(g, 326, 207, 50, 17, "Cancel", false, mx, my, this::back);
        } else {
            text(g, "Changes apply at once. The name is saved on Done.", 10, 212, DIM, 0.65f);
            button(g, 306, 207, 70, 17, "Done", true, mx, my, this::back);
        }
        name.render(g, mx, my, partial);
        if (note != null && System.currentTimeMillis() < noteUntil) {
            var said = font.split(note, 330);
            int h = 8 + Math.min(2, said.size()) * 7;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            box(g, 8, 226 - h, 236, h, 4, 0xD0000000, RIM);
            for (int k = 0; k < Math.min(2, said.size()); k++) {
                g.pose().pushPose();
                g.pose().translate(14, 230 - h + k * 7, 0);
                g.pose().scale(0.65f, 0.65f, 1);
                g.drawString(font, said.get(k), 0, 0, TEXT, false);
                g.pose().popPose();
            }
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    /** One item of the race's medium, a new one each second when several will do. */
    private net.minecraft.world.item.Item medium() {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(com.newuniverse.nusmp.skill.avatarpath.AvatarGrowth.medium(AvatarRules.Family.valueOf(race().getString("mediumOf")))).filter(set -> set.size() > 0)
                .map(set -> set.get((int) (System.currentTimeMillis() / 1000 % set.size())).value()).orElse(null);
    }

    private void swatch(GuiGraphics g, int x, int y, int rgb) {
        g.fill(x, y, x + 11, y + 11, RIM2);
        g.fill(x + 1, y + 1, x + 10, y + 10, 0xFF000000 | rgb);
    }

    /** A dragonborn starts from the scaled body in its dragon's colour; every choice can still be changed. */
    private void beast(String id) {
        essence = id;
        if (id.equals("CHIMERA")) { pick("BEASTFOLK"); return; }
        pick("LIZARDMAN");
        hair = id.equals("FIRE") ? 4 : id.equals("ICE") ? 6 : 3;
        eyes = id.equals("FIRE") ? 4 : id.equals("ICE") ? 1 : 5;
    }

    private String label(String row) {
        return switch (row) {
            case "cut" -> "Hairstyle: " + AvatarLooks.CUTS[style.cut()];
            case "hair" -> "Hair: " + AvatarLooks.HAIR_NAMES[hair];
            case "eyes" -> "Eyes: " + AvatarLooks.EYE_NAMES[eyes];
            case "height" -> "Height: " + size + "%";
            case "build" -> "Build: " + build + "%";
            case "outfit" -> "Outfit: " + AvatarLooks.OUTFITS[style.outfit()];
            case "main" -> "Cloth: " + AvatarLooks.CLOTH_NAMES[style.main()];
            case "trim" -> "Trim: " + AvatarLooks.CLOTH_NAMES[style.trim()];
            case "hat" -> "Hat: " + AvatarLooks.HAT_NAMES[style.hat()];
            case "quality" -> "Quality: " + AvatarLooks.QUALITIES[AvatarLooks.weaponTier(weapon)] + (weaponPrice() > 0 ? String.format(Locale.ROOT, " (+%,d)", weaponPrice()) : "");
            default -> "Weapon: " + AvatarLooks.WEAPONS[AvatarLooks.weaponType(weapon)];
        };
    }

    /** What the chosen quality costs on top. */
    private long weaponPrice() {
        long[] prices = state.getLongArray("weaponPrices");
        int tier = AvatarLooks.weaponTier(weapon);
        return tier < prices.length ? prices[tier] : 0;
    }

    private void change(String row, int by) {
        int[] sizes = AvatarLooks.SIZES;
        int part = AvatarLooks.Style.PARTS.indexOf(row), choice;
        if (part >= 0) {
            style = style.with(part, style.ints()[part] + by);
            choice = style.ints()[part];
        } else switch (row) {
            case "hair" -> choice = hair = Math.floorMod(hair + by, AvatarLooks.HAIR_NAMES.length);
            case "eyes" -> choice = eyes = Math.floorMod(eyes + by, AvatarLooks.EYE_NAMES.length);
            case "height" -> size = sizes[choice = Math.floorMod(Math.max(0, java.util.Arrays.binarySearch(sizes, size)) + by, sizes.length)];
            case "build" -> build = sizes[choice = Math.floorMod(Math.max(0, java.util.Arrays.binarySearch(sizes, build)) + by, sizes.length)];
            default -> {                                               // an avatar that is already born gets it with "Give it"
                boolean quality = row.equals("quality");
                weapon = AvatarLooks.weapon(AvatarLooks.weaponType(weapon) + (quality ? 0 : by), AvatarLooks.weaponTier(weapon) + (quality ? by : 0));
                return;
            }
        }
        if (number != 0) ask(row, number, String.valueOf(choice));
    }

    /** A body that only this screen sees, dressed the way the choices stand. */
    private void preview(GuiGraphics g) {
        if (minecraft.level == null) return;
        if (preview == null || preview.level() != minecraft.level) {
            preview = new CloneEntity(HumanEntityTypes.CLONE.get(), minecraft.level);
            preview.setId(PREVIEW_ID);
        }
        boolean painted = state.getBoolean("painted") && AvatarLooks.BODIES.containsKey(family);
        AvatarCloneRenderer.LOOKS.put(PREVIEW_ID, new AvatarPathNet.Look(PREVIEW_ID, painted ? family : "", hair, eyes, race().getString("id"), style));
        preview.setHeight(size / 100f);
        preview.setWidth(size * build / 10000f);
        float angle = 180 + turn;
        preview.yBodyRot = preview.yBodyRotO = angle;
        preview.yHeadRot = preview.yHeadRotO = angle;
        preview.setYRot(angle);
        InventoryScreen.renderEntityInInventory(g, 180, 178, 62, new Vector3f(), new Quaternionf().rotationZ((float) Math.PI), null, preview);
    }

    @Override
    public void removed() {
        AvatarCloneRenderer.LOOKS.remove(PREVIEW_ID);
        AvatarPuppet.forget(PREVIEW_ID);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        double x = (mouseX - left) / scale;
        if (x < 124 || x > 236) return false;
        turn += (float) dx * 2;
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = (mouseX - left) / scale, y = (mouseY - top) / scale;
        name.setFocused(name.mouseClicked(x, y, button));
        if (button == 0)
            for (Btn b : new ArrayList<>(buttons))
                if (x >= b.x && x < b.x + b.w && y >= b.y && y < b.y + b.h) {
                    b.run.run();
                    return true;
                }
        return name.isFocused();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (name.isFocused() && key != 256) {
            name.keyPressed(key, scan, mods);
            return true;                                             // typing an E must not shut the screen
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        typed = name.getValue();
        return name.charTyped(c, mods);
    }
}
