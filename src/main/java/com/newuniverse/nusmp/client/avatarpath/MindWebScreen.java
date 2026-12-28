package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.platform.NativeImage;
import com.newuniverse.nusmp.client.veldanava.AnimatedIconOptions;
import com.newuniverse.nusmp.client.veldanava.AnimatedIconTexture;
import java.io.IOException;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Mind Web (docs/owner/handoff/avatars_path/images/screen_creator.png): your body in the middle, every place a crystal on a soul thread, the ladder
 * along the bottom, a glass panel for the chosen avatar. Fixed 384x232 layout, scaled down on small windows. It draws what the server sent and asks.
 */
public final class MindWebScreen extends Screen {
    private static final int W = 384, H = 232;
    private static final int TEXT = 0xFFE4F0FC, RED = 0xFFC84650;
    /** Night blue and silver for the Creator, black violet and gold for the God. */
    private int INK = 0xFF050A16, RIM = 0xFFCEDCEC, RIM2 = 0xFF5A7896, ACC = 0xFF78DEFF, DIM = 0xFF849CB8, GLASS = 0xD7142E48;
    /** What each ladder step gives, in the ladder's order. */
    private static final String[] STEPS = {"A dismissed avatar keeps all the gear it carries.", "No more dizziness when an avatar you watch is hurt.",
            "+1 place. New avatars are born with a trait.", "+1 place.", "+1 place. Personas shape how they fight.", "+1 place. Other races, and hair, eyes, height, build.",
            "Wear an avatar's strength on your own body.", "+1 place. A store you and all avatars share.", "+1 place. Choose a new avatar's trait from three."};
    private static final String[] TABS = {"Avatar", "Orders", "Skills", "Cloud"};

    private record Btn(int x, int y, int w, int h, Runnable run) {}

    private CompoundTag state;
    private final List<Btn> buttons = new ArrayList<>();
    private int tab;
    private net.minecraft.client.gui.components.EditBox naming;
    private int skillPage;
    private float scale;
    private int age;
    private boolean branches;
    private int left, top;
    private Component note;
    private long noteUntil;

    public MindWebScreen(CompoundTag state) {
        super(Component.translatable("anime_multiverse.screen.mind_web"));
        this.state = state;
        hear();
    }

    void update(CompoundTag s) {
        state = s;
        hear();
    }

    /** What the server answered to the last click; shown on the screen for 5 s, because the action bar is hidden behind it. */
    private void hear() {
        if (!state.contains("note")) return;
        note = Component.Serializer.fromJson(state.getString("note"), minecraftAccess());
        noteUntil = System.currentTimeMillis() + 5000;
        state.remove("note");
    }

    private static net.minecraft.core.HolderLookup.Provider minecraftAccess() {
        return net.minecraft.client.Minecraft.getInstance().level.registryAccess();
    }

    /** For the screenshot run. */
    public void showTab(int t) {
        tab = t;
        if (t == 5) ask("map", 0, "");
    }

    /** The map is live: ask again every 2 s while it is open. */
    @Override
    public void tick() {
        if (tab == 5 && ++age % 40 == 0) ask("map", 0, "");
    }

    /** Enter gives the chosen avatar the typed name; Escape closes the box. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (naming != null) {
            if (key == 256) { naming = null; return true; }
            if (key == 257 || key == 335) {
                if (!naming.getValue().isBlank()) ask("name", Math.max(1, state.getInt("selected")), naming.getValue());
                naming = null;
                return true;
            }
            naming.keyPressed(key, scan, mods);
            return true;                                             // typing an E must not shut the screen
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        return naming != null ? naming.charTyped(c, mods) : super.charTyped(c, mods);
    }

    @Override public boolean isPauseScreen() { return false; }

    private static void ask(String action, int number, String word) {
        PacketDistributor.sendToServer(new AvatarPathNet.Act(action, number, word));
    }

    // ------------------------------------------------------------------ drawing
    /** A filled shape with cut corners. */
    private static void cut(GuiGraphics g, int x, int y, int w, int h, int c, int color) {
        for (int i = 0; i < c; i++) {
            g.fill(x + c - i, y + i, x + w - c + i, y + i + 1, color);
            g.fill(x + c - i, y + h - 1 - i, x + w - c + i, y + h - i, color);
        }
        g.fill(x, y + c, x + w, y + h - c, color);
    }

    private void box(GuiGraphics g, int x, int y, int w, int h, int c, int fill, int rim) {
        cut(g, x, y, w, h, c, rim);
        cut(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, c - 1), INK);
        cut(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, c - 1), fill);
    }

    /** A pointed hexagon, the crystals and gems. */
    private static void hex(GuiGraphics g, int x, int y, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.round(Math.min(r * 0.866, (r - Math.abs(dy)) * 1.732));
            g.fill(x - half, y + dy, x + half + 1, y + dy + 1, color);
        }
    }

    private static void thread(GuiGraphics g, int ax, int ay, int bx, int by, int color, int size, int dash, boolean broken) {
        int n = Math.max(1, (int) Math.hypot(bx - ax, by - ay));
        for (int i = 0; i < n; i++) {
            float t = i / (float) n;
            if (dash > 0 && (i / dash) % 2 == 1) continue;
            if (broken && t > 0.42f && t < 0.58f) continue;
            int x = Math.round(ax + (bx - ax) * t), y = Math.round(ay + (by - ay) * t);
            g.fill(x, y, x + size, y + size, color);
        }
    }

    /** The old hexagon pictures (icon style CLASSIC in icons-client.toml). */
    private static boolean classic() { return com.newuniverse.nusmp.client.ClassicLooks.on(AnimatedIconOptions.style() == AnimatedIconOptions.Style.CLASSIC); }

    /** The holder behind a picture, in the shape of the picture: a square frame, a hexagon for the old ones. */
    private static void holder(GuiGraphics g, int x, int y, int r, int color) {
        if (classic()) hex(g, x, y, r, color);
        else cut(g, x - r, y - r, 2 * r, 2 * r, 1, color);
    }

    /** The pictures are strips with an .mcmeta, which the game cuts to one frame on a plain blit, so each is shown through the animated texture. */
    private void icon(GuiGraphics g, String name, int x, int y, int size) {
        ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/avatars_path/" + (classic() ? "classic/" : "") + name + ".png");
        var textures = minecraft.getTextureManager();
        if (!(textures.getTexture(at, null) instanceof AnimatedIconTexture)) {
            try (var in = minecraft.getResourceManager().open(at)) {
                var made = AnimatedIconTexture.of(NativeImage.read(in), 3, false);
                if (made == null) return;
                textures.register(at, made);
            } catch (IOException missing) {
                return;
            }
        }
        g.blit(at, x, y, size, size, 0, 0, 64, 64, 64, 64);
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
        centred(g, label, x + w / 2, y + (h - 6) / 2, TEXT, 0.75f);
        buttons.add(new Btn(x, y, w, h, run));
    }

    private static String nice(String s) {
        String t = s.substring(s.indexOf(':') + 1).replace('_', ' ').toLowerCase(Locale.ROOT);
        return t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.renderBackground(g, mouseX, mouseY, partial);
        buttons.clear();
        scale = Math.min(1f, Math.min(width / (float) W, height / (float) H));
        left = (int) ((width - W * scale) / 2);
        top = (int) ((height - H * scale) / 2);
        int mx = (int) ((mouseX - left) / scale), my = (int) ((mouseY - top) / scale);
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(scale, scale, 1);

        boolean god = state.getBoolean("god");
        INK = god ? 0xFF0B0512 : 0xFF050A16;
        RIM = god ? 0xFFF2D98A : 0xFFCEDCEC;
        RIM2 = god ? 0xFF8A6A2A : 0xFF5A7896;
        ACC = god ? 0xFFC9A0FF : 0xFF78DEFF;
        DIM = god ? 0xFFA896BC : 0xFF849CB8;
        GLASS = god ? 0xD72A1540 : 0xD7142E48;
        box(g, 2, 2, W - 4, H - 4, 11, INK, RIM);
        g.fill(13, 5, W - 13, 6, RIM2);
        g.fill(13, H - 6, W - 13, H - 5, RIM2);
        for (int s = 0; s < 55; s++) {                                        // stars
            int x = 8 + (s * 97 + 31) % 210, y = 8 + (s * 53 + 17) % (H - 40);
            g.fill(x, y, x + 1, y + 1, 0x30FFFFFF + ((s % 4) << 28));
        }
        for (int[] gem : new int[][]{{8, 8}, {W - 9, 8}, {8, H - 9}, {W - 9, H - 9}}) {
            hex(g, gem[0], gem[1], 4, RIM);
            hex(g, gem[0], gem[1], 2, ACC);
        }
        centred(g, god ? "GOD OF AVATARS" : "CREATOR OF AVATARS", 115, 12, god ? RIM : TEXT, 1f);
        g.fill(56, 23, 175, 24, RIM2);
        hex(g, 115, 23, 2, ACC);
        text(g, state.getString("you"), 16, 30, TEXT, 0.75f);
        text(g, state.getBoolean("projecting") ? "projecting" : "real body", 16, 38, DIM, 0.6f);

        button(g, 180, 28, 40, 12, "Quests", tab == 6, mx, my, () -> tab = 6);
        button(g, 180, 42, 40, 12, "Map", tab == 5, mx, my, () -> showTab(5));
        if (god) button(g, 180, 56, 40, 12, "Powers", tab == 4, mx, my, () -> tab = 4);
        ListTag avatars = state.getList("avatars", Tag.TAG_COMPOUND);
        int places = Math.max(state.getInt("places"), avatars.size()), sel = Math.max(1, state.getInt("selected"));
        int cx = 113, cy = 118, rx = 78, ry = 56;
        for (int n = 0; n < places; n++) {
            double a = -Math.PI / 2 + n * 2 * Math.PI / places;
            int x = cx + (int) (rx * Math.cos(a)), y = cy + (int) (ry * Math.sin(a));
            if (n >= avatars.size()) {
                thread(g, cx, cy, x, y, 0x60849CB8, 1, 3, false);
                holder(g, x, y, 10, 0xFF2A3A52);
                holder(g, x, y, 9, INK);
                centred(g, "+", x, y - 4, DIM, 1f);
                buttons.add(new Btn(x - 10, y - 10, 20, 20, () -> minecraft.setScreen(new AvatarCreatorScreen(state, 0, true))));
                continue;
            }
            CompoundTag v = avatars.getCompound(n);
            String st = v.getString("state");
            switch (st) {
                case "focus" -> {
                    thread(g, cx - 1, cy - 1, x - 1, y - 1, 0x4078DEFF, 3, 0, false);
                    thread(g, cx, cy, x, y, 0xFFFFFFFF, 1, 0, false);
                    float t = System.currentTimeMillis() % 900 / 900f;
                    hex(g, (int) (cx + (x - cx) * t), (int) (cy + (y - cy) * t), 2, 0xFFFFFFFF);
                }
                case "out" -> thread(g, cx, cy, x, y, 0xB078DEFF, 1, 0, false);
                case "stored" -> thread(g, cx, cy, x, y, 0x8078DEFF, 1, 2, false);
                default -> thread(g, cx, cy, x, y, RED, 1, 0, true);
            }
            int size = places > 9 ? 20 : 28;                          // twelve places need smaller pictures
            if (n + 1 == sel) holder(g, x, y, classic() ? 16 : size / 2 + 2, 0xB078DEFF);
            icon(g, "race_" + icon(v.getString("family")), x - size / 2, y - size / 2, size);
            if (!st.equals("out") && !st.equals("focus")) g.fill(x - size / 2, y - size / 2, x + size / 2, y + size / 2, st.equals("stored") ? 0x70050A16 : 0x90500010);
            centred(g, v.getString("name"), x, y + size / 2 + 3, TEXT, 0.6f);
            if (places <= 9) centred(g, v.getString("line"), x, y + size / 2 + 9, st.equals("lost") || st.equals("dying") ? RED : DIM, 0.55f);
            int number = n + 1;
            buttons.add(new Btn(x - 14, y - 14, 28, 34, () -> {
                naming = null;                                          // a half typed name belongs to the one it was opened for
                branches = false;
                ask("select", number, "");
            }));
        }
        if (classic()) {
            hex(g, cx, cy, 21, RIM);
            hex(g, cx, cy, 19, INK);
            icon(g, "mind_hub", cx - 14, cy - 17, 28);
            centred(g, "YOU", cx, cy + 10, TEXT, 0.6f);
        } else {
            holder(g, cx, cy, 18, RIM);
            icon(g, "mind_hub", cx - 16, cy - 16, 32);
            centred(g, "YOU", cx, cy + 21, TEXT, 0.6f);
        }

        // the ladder: nine knots
        int got = state.getInt("bought"), ly = H - 27;
        for (int k = 0; k < 9; k++) {
            int x = 22 + k * 17;
            if (k > 0) g.fill(x - 17, ly, x, ly + 1, k < got ? ACC : 0x60849CB8);
            hex(g, x, ly, 4, k < got ? ACC : DIM);
            if (k >= got) hex(g, x, ly, 3, INK);
        }
        long price = state.getLong("next");
        text(g, "Karma " + String.format(Locale.ROOT, "%,d", state.getLong("karma")) + (price < 0 ? "  ·  complete" : "  ·  " + nice(state.getString("nextName")) + " " + String.format(Locale.ROOT, "%,d", price)),
                18, H - 19, DIM, 0.6f);
        if (price >= 0) button(g, 172, H - 33, 40, 12, "Unlock", state.getLong("karma") >= price, mx, my, () -> ask("buy", 0, ""));

        panel(g, avatars, sel, mx, my);
        for (int k = 0; k < 9; k++) {
            if (Math.abs(mx - (22 + k * 17)) > 6 || Math.abs(my - ly) > 6) continue;
            var step = AvatarRules.Unlock.values()[k];
            box(g, 14, ly - 30, 206, 22, 4, 0xC0000000, ACC);
            text(g, (k + 1) + ". " + nice(step.name()) + (k < got ? "  (yours)" : k == got ? String.format(Locale.ROOT, "  %,d Karma", price) : "  (later)"), 20, ly - 27, TEXT, 0.65f);
            text(g, STEPS[k], 20, ly - 19, DIM, 0.6f);
        }
        if (note != null && System.currentTimeMillis() < noteUntil) {
            var lines = font.split(note, 300);
            int h = 8 + Math.min(3, lines.size()) * 7;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            box(g, 14, ly - 8 - h, 206, h, 4, 0xD0000000, RIM);
            for (int k = 0; k < Math.min(3, lines.size()); k++) {
                g.pose().pushPose();
                g.pose().translate(20, ly - 3 - h + k * 7, 0);
                g.pose().scale(0.65f, 0.65f, 1);
                g.drawString(font, lines.get(k), 0, 0, TEXT, false);
                g.pose().popPose();
            }
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    /** Another mod's race has no picture of ours: the plain one. */
    private static String icon(String family) { return family.contains(":") ? "human" : family.toLowerCase(Locale.ROOT); }

    private static final ResourceLocation MAP = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "dynamic/avatar_map");
    private CompoundTag mapped;

    /** The server's ground colours as one small texture, made again only when a new answer came. */
    private boolean mapTexture() {
        int[] ground = state.getIntArray("map");
        if (ground.length != 48 * 48) return false;
        if (mapped == state) return true;
        NativeImage image = new NativeImage(48, 48, false);
        for (int k = 0; k < ground.length; k++) {
            int c = ground[k] == 0 ? 0xFF0A1220 : ground[k];
            image.setPixelRGBA(k % 48, k / 48, c & 0xFF00FF00 | (c & 0xFF) << 16 | c >> 16 & 0xFF);
        }
        minecraft.getTextureManager().register(MAP, new net.minecraft.client.renderer.texture.DynamicTexture(image));
        mapped = state;
        return true;
    }

    @Override
    public void removed() {
        if (mapped != null) minecraft.getTextureManager().release(MAP);
        mapped = null;
    }

    private static String way(int dx, int dz) {
        String[] names = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
        return names[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45), 8)];
    }

    private void quests(GuiGraphics g, ListTag avatars, int sel, int px, int y, int mx, int my) {
        if (avatars.isEmpty()) { text(g, "No avatar yet.", px + 8, y, TEXT, 0.8f); return; }
        for (int k = 0; k < Math.min(avatars.size(), 6); k++) {
            int n = avatars.size() <= 6 ? k : Math.min(Math.max(0, sel - 3), avatars.size() - 6) + k, row = y + k * 27, number = n + 1;
            CompoundTag v = avatars.getCompound(n);
            box(g, px + 6, row, 132, 26, 4, number == sel ? 0x5078DEFF : 0x50000000, number == sel ? RIM : RIM2);
            text(g, v.getString("name") + "  (" + v.getInt("questsDone") + " done)", px + 11, row + 3, TEXT, 0.6f);
            boolean has = !v.getString("quest").isEmpty();
            long wait = v.getLong("questWait");
            text(g, has ? "\"" + v.getString("quest") + "\"" : wait > 0 ? "Content. A new wish in " + (wait / 60 + 1) + " min." : "Thinking of a wish...", px + 11, row + 11, has ? ACC : DIM, 0.55f);
            if (!has) continue;
            text(g, v.getString("questHint"), px + 11, row + 19, DIM, 0.5f);
            button(g, px + 112, row + 2, 24, 9, "Skip", false, mx, my, () -> ask("quest", number, ""));
        }
        text(g, "Bring it there, walk there inside it, or let it follow", px + 8, y + 165, DIM, 0.5f);
        text(g, "you through a portal. Reward: Karma and EP.", px + 8, y + 171, DIM, 0.5f);
    }

    private void map(GuiGraphics g, CompoundTag v, int px, int y) {
        int size = 132, x = px + 6;
        box(g, x - 1, y - 1, size + 2, size + 2, 2, 0x60000000, RIM);
        if (mapTexture()) g.blit(MAP, x, y, size, size, 0, 0, 48, 48, 48, 48);
        else centred(g, "Looking...", x + size / 2, y + size / 2, DIM, 0.7f);
        int cx = x + size / 2, cy = y + size / 2;
        boolean you = state.getBoolean("mapYou"), sameWorld = v != null && v.contains("dx");
        hex(g, cx, cy, 4, 0xFF000000);
        hex(g, cx, cy, 3, you ? RIM : v != null && v.getBoolean("danger") ? RED : ACC);
        text(g, "N", cx - 2, y + 2, TEXT, 0.6f);
        if (v == null) { text(g, "This is you. No avatar yet.", px + 8, y + size + 5, TEXT, 0.65f); return; }
        if (!you && sameWorld) {                                            // you, where you are, or at the edge on your side
            double tx = -v.getInt("dx") * size / 96.0, ty = -v.getInt("dz") * size / 96.0, far = Math.max(Math.abs(tx), Math.abs(ty)), room = size / 2.0 - 6;
            if (far > room) { tx *= room / far; ty *= room / far; }
            hex(g, cx + (int) tx, cy + (int) ty, 4, 0xFF000000);
            hex(g, cx + (int) tx, cy + (int) ty, 3, RIM);
            text(g, "you", cx + (int) tx - 5, cy + (int) ty + 5, TEXT, 0.5f);
        }
        int line = y + size + 5;
        text(g, v.getString("name") + ": " + (v.getString("doing").isEmpty() ? v.getString("line") : v.getString("doing")) + (v.getString("sees").isEmpty() ? "" : " " + v.getString("sees")), px + 8, line, TEXT, 0.65f);
        if (sameWorld) {
            int dx = v.getInt("dx"), dz = v.getInt("dz"), blocks = (int) Math.hypot(dx, dz);
            text(g, String.format(Locale.ROOT, "%,d blocks %s of you", blocks, way(dx, dz)), px + 8, line + 8, DIM, 0.6f);
        } else text(g, you ? "The map shows you: it is not in a loaded place." : "In another world: " + nice(v.getString("where")), px + 8, line + 8, DIM, 0.6f);
        if (v.contains("health")) {
            g.fill(px + 8, line + 17, px + 138, line + 20, 0x90000000);
            g.fill(px + 8, line + 17, px + 8 + (int) (130 * Math.max(0, Math.min(1, v.getFloat("health")))), line + 20, 0xFFD23C46);
        }
        text(g, "Order: " + nice(v.getString("order")) + (v.getBoolean("danger") ? "   monsters near" : ""), px + 8, line + 23, v.getBoolean("danger") ? RED : DIM, 0.6f);
        if (!v.getString("quest").isEmpty()) text(g, "Wish: " + v.getString("quest"), px + 8, line + 31, ACC, 0.55f);
    }

    private static final String[] BASES = {"Cabin", "Longhouse", "Tower", "Keep", "Pavilion", "You pick"};
    /** Choosing which base to ask for. */
    private boolean basing;

    /** For the picture tool. */
    public void showBases() { basing = true; }
    private static final String[] NEEDS = {"Food", "Rest", "Fun", "Company"}, DRIVES = {"Bold", "Curious", "Diligent", "Greedy", "Social", "Gentle"};
    private static final int[] NEED_COLORS = {0xFFE09A4A, 0xFF6AA8F0, 0xFF9ADC6A, 0xFFE08AC0};

    /** Who it is, what it needs and what it is at. */
    private void mind(GuiGraphics g, CompoundTag v, int px, int y) {
        boolean hunting = v.getBoolean("hunting");
        text(g, v.getString("first") + " and " + v.getString("second").toLowerCase(Locale.ROOT) + ", level " + v.getInt("level"), px + 8, y, TEXT, 0.65f);
        text(g, hunting ? "It is hunting you!" : v.getString("feeling"), px + 8, y + 8, hunting ? RED : ACC, 0.65f);
        int[] needs = v.getIntArray("needs"), drives = v.getIntArray("drives");
        for (int k = 0; k < Math.min(NEEDS.length, needs.length); k++) {
            int x = px + 8 + (k % 2) * 67, at = y + 18 + (k / 2) * 11;
            text(g, NEEDS[k], x, at, DIM, 0.55f);
            g.fill(x + 27, at, x + 64, at + 4, 0x90000000);
            g.fill(x + 27, at, x + 27 + 37 * Math.clamp(needs[k], 0, 100) / 100, at + 4, needs[k] < 25 ? RED : NEED_COLORS[k]);
        }
        for (int k = 0; k < Math.min(DRIVES.length, drives.length); k++)
            text(g, DRIVES[k] + " " + drives[k], px + 8 + (k % 3) * 45, y + 41 + (k / 3) * 7, DIM, 0.55f);
        text(g, font.plainSubstrByWidth("Now: " + (v.getString("busy").isEmpty() ? v.getString("doing").isEmpty() ? nice(v.getString("order")) : v.getString("doing") : v.getString("busy")), 215), px + 8, y + 58, TEXT, 0.6f);
        text(g, font.plainSubstrByWidth(v.getString("home").isEmpty() ? "It has no home yet." : v.getString("home"), 235), px + 8, y + 66, DIM, 0.55f);
        text(g, "Live free: it makes its own life until you call it.", px + 8, y + 74, DIM, 0.5f);
    }

    private void panel(GuiGraphics g, ListTag avatars, int sel, int mx, int my) {
        int px = 228, py = 12, pw = W - 12 - px, ph = H - 24;
        box(g, px, py, pw, ph, 7, GLASS, RIM);
        for (int k = 0; k < TABS.length; k++) {
            int tx = px + 4 + k * 35, which = k;
            button(g, tx, py + 5, 34, 12, TABS[k], tab == k, mx, my, () -> tab = which);
        }
        boolean full = avatars.size() >= state.getInt("places");
        CompoundTag v = sel <= avatars.size() ? avatars.getCompound(sel - 1) : null;
        int y = py + 22;
        if (tab == 4) {
            String[] powers = {"Legion", "Barrage", "Body Swap", "Two Faces", "Convergence"};
            text(g, v == null ? "No avatar yet." : "Chosen: " + v.getString("name"), px + 8, y, TEXT, 0.75f);
            if (v == null) return;
            for (int k = 0; k < powers.length; k++) {
                String mode = String.valueOf(6 + k);
                button(g, px + 25, y + 13 + k * 18, 115, 14, powers[k], false, mx, my, () -> { ask("power", sel, mode); onClose(); });
                icon(g, powers[k].toLowerCase(Locale.ROOT).replace(' ', '_'), px + 6, y + 12 + k * 18, 16);
            }
            icon(g, "power_lending", px + 124, y + 103, 16);
            text(g, "Lend it the race power of:", px + 8, y + 109, DIM, 0.65f);
            for (int k = 0, row = 0; k < avatars.size() && row < 8; k++) {
                if (k + 1 == sel) continue;
                String from = String.valueOf(k + 1);
                button(g, px + 8 + (row % 2) * 67, y + 120 + (row / 2) * 14, 65, 12, avatars.getCompound(k).getString("name"), false, mx, my, () -> ask("lend", sel, from));
                row++;
            }
            return;
        }
        if (tab == 5) { map(g, v, px, y); return; }
        if (tab == 6) { quests(g, avatars, sel, px, y, mx, my); return; }
        if (tab == 3) {
            int slots = state.getInt("cloudSlots");
            text(g, slots == 0 ? "The Cloud opens on the ladder." : "Cloud  " + state.getInt("cloudUsed") + " / " + slots + " slots used", px + 8, y, TEXT, 0.7f);
            icon(g, "avatar_cloud", px + pw / 2 - 20, y + 12, 40);
            if (slots == 0 || v == null) return;
            button(g, px + 8, y + 58, 132, 14, "Open the Cloud", false, mx, my, () -> ask("cloud", 0, ""));
            String held = v.getString("held");
            text(g, held.isEmpty() ? v.getString("name") + "'s hand is empty" : v.getString("name") + " holds " + held, px + 8, y + 80, DIM, 0.65f);
            button(g, px + 8, y + 90, 132, 14, "Send its held item", false, mx, my, () -> ask("send", sel, ""));
            text(g, "Click an item to put it into its hand:", px + 8, y + 112, DIM, 0.65f);
            for (int k = 0; k < Math.min(slots, 27); k++) {
                int slot = k + 1;
                CompoundTag item = state.getList("cloud", Tag.TAG_COMPOUND).getCompound(k);
                int ix = px + 8 + (k % 9) * 15, iy = y + 122 + (k / 9) * 15;
                button(g, ix, iy, 14, 14, "", false, mx, my, () -> { if (item.contains("id")) ask("take", sel, String.valueOf(slot)); });
                if (item.contains("id")) AvatarCreatorScreen.item(g, font, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(item.getString("id"))), item.getInt("n"), ix + 1, iy + 1, 0.75f);
            }
            return;
        }
        if (v == null) {
            text(g, "No avatar yet.", px + 8, y, TEXT, 0.8f);
        } else {
            if (naming != null) naming.render(g, mx, my, 0);
            else text(g, v.getString("name"), px + 8, y, TEXT, 1.1f);
            button(g, px + pw - 42, y - 1, 36, 11, naming == null ? "Name" : "OK", naming != null, mx, my, () -> {
                if (naming != null) { keyPressed(257, 0, 0); return; }
                naming = new net.minecraft.client.gui.components.EditBox(font, px + 8, y - 1, 90, 12, Component.literal("Name"));
                naming.setMaxLength(24);
                naming.setValue(v.getString("name"));
                naming.setFocused(true);
            });
        }
        if (tab == 2) {
            if (v == null) return;
            ListTag all = state.getList("pickable", Tag.TAG_STRING), on = v.getList("skills", Tag.TAG_STRING);
            java.util.Set<String> has = new java.util.HashSet<>();
            for (int k = 0; k < on.size(); k++) has.add(on.getString(k));
            text(g, all.isEmpty() ? "You have no skill that can be given." : "Click to give or take a skill:", px + 8, y + 14, DIM, 0.65f);
            int pages = Math.max(1, (all.size() + 9) / 10), at = Math.floorMod(skillPage, pages);
            for (int k = 0; k < 10 && at * 10 + k < all.size(); k++) {
                String id = all.getString(at * 10 + k);
                button(g, px + 8, y + 23 + k * 13, 132, 12, (has.contains(id) ? "\u2714 " : "") + AvatarCreatorScreen.skillName(id), has.contains(id), mx, my, () -> ask("skill", sel, id));
            }
            if (pages > 1) button(g, px + 8, y + 156, 132, 12, "More " + (at + 1) + "/" + pages, false, mx, my, () -> skillPage++);
            return;
        }
        if (tab == 1) {
            if (v == null) return;
            text(g, basing ? "Which base?" : "Order", px + 8, y + 16, DIM, 0.7f);
            String[] orders = {"follow", "hold", "guard", "retreat", "train", "work", "free"};
            for (int k = 0; k < orders.length && !basing; k++) {
                String o = orders[k];
                button(g, px + 8 + (k % 3) * 45, y + 25 + (k / 3) * 16, 43, 14, o.equals("free") ? "Live free" : nice(o), v.getString("order").equalsIgnoreCase(o), mx, my, () -> ask("order", sel, o));
            }
            if (!basing && v.getBoolean("mayBase")) {
                boolean going = v.contains("base"), now = v.getString("order").equalsIgnoreCase("base");
                button(g, px + 53, y + 57, 88, 14, now ? "Building your base " + v.getInt("base") + "%" : going ? "Go on with my base" : "Build me a base", now, mx, my, () -> { if (going) ask("base", sel, "-1"); else basing = true; });
            }
            if (basing) for (int k = 0; k < BASES.length; k++) {
                String word = k == BASES.length - 1 ? "-1" : String.valueOf(k);
                button(g, px + 8 + (k % 3) * 45, y + 25 + (k / 3) * 16, 43, 14, BASES[k], false, mx, my, () -> { basing = false; ask("base", sel, word); });
            }
            if (basing) {
                text(g, "Where you look, 21 x 18 blocks", px + 8, y + 61, DIM, 0.55f);
                button(g, px + 98, y + 57, 43, 13, "Back", false, mx, my, () -> basing = false);
            }
            text(g, "Persona", px + 8, y + 75, DIM, 0.6f);
            String[] personas = {"calm", "proud", "fierce", "quiet"};
            int[] at = {35, 58, 84, 115, 141};                      // each button as wide as its word
            for (int k = 0; k < 4; k++) {
                String o = personas[k];
                button(g, px + at[k], y + 72, at[k + 1] - at[k] - 1, 11, nice(o), v.getString("persona").equalsIgnoreCase(o), mx, my, () -> ask("persona", sel, o));
            }
            mind(g, v, px, y + 90);
            if (v.getString("state").equals("dying")) button(g, px + 8, y + 172, 132, 15, "Give a vessel (off hand)", true, mx, my, () -> ask("vessel", sel, ""));
            return;
        }
        if (v != null) {
            String race = v.getString("race").isEmpty() ? v.getString("familyName") : nice(v.getString("race"));
            String[][] rows = {{"Race", race + ", stage " + v.getInt("stage")}, {"EP", v.contains("ep") ? String.format(Locale.ROOT, "%,d", v.getLong("ep")) : "-"},
                    {"Persona", nice(v.getString("persona"))}, {"Doing", v.contains("where") ? nice(v.getString("order")) + ", " + v.getString("where") : v.getString("line")}};
            for (int k = 0; k < rows.length; k++) {
                text(g, rows[k][0], px + 8, y + 14 + k * 9, DIM, 0.65f);
                text(g, rows[k][1], px + 40, y + 14 + k * 9, TEXT, 0.65f);
            }
            int hw = v.contains("health") ? (int) (132 * Math.max(0, Math.min(1, v.getFloat("health")))) : 0;
            g.fill(px + 8, y + 52, px + 140, y + 56, 0x90000000);
            g.fill(px + 8, y + 52, px + 8 + hw, y + 56, 0xFFD23C46);
            ListTag traits = v.getList("traits", Tag.TAG_STRING), offer = v.getList("offer", Tag.TAG_STRING);
            StringBuilder own = new StringBuilder();
            for (int k = 0; k < traits.size(); k++) own.append(k > 0 ? ", " : "").append(AvatarCreatorScreen.skillName(traits.getString(k)));
            text(g, "Traits", px + 8, y + 60, DIM, 0.65f);
            text(g, own.isEmpty() ? "-" : font.plainSubstrByWidth(own.toString(), 165), px + 30, y + 60, ACC, 0.65f);
            ListTag into = v.getList("next", Tag.TAG_STRING);
            if (branches && into.size() > 1) {
                text(g, "Evolve into:", px + 8, y + 69, TEXT, 0.65f);
                for (int k = 0; k < into.size(); k++) {
                    String id = into.getString(k);
                    button(g, px + 8, y + 77 + k * 13, 132, 12, nice(id), false, mx, my, () -> { ask("evolve", sel, id); branches = false; });
                }
                return;
            }
            String st = v.getString("state");
            int by = y + 70;
            boolean inside = state.getBoolean("possessing"), here = st.equals("out") || st.equals("focus"), gone = st.equals("lost") || st.equals("dying");
            if (inside || !gone) {
                button(g, px + 8, by, 65, 14, inside ? "Return" : "Possess", inside || here, mx, my, () -> {
                    ask("possess", sel, "");
                    if (inside || here) onClose();
                });
                button(g, px + 75, by, 65, 14, st.equals("stored") ? "Deploy" : "Dismiss", !inside && st.equals("stored"), mx, my, () -> ask(st.equals("stored") ? "deploy" : "dismiss", sel, ""));
                button(g, px + 8, by + 16, 65, 14, st.equals("focus") ? "Stop watching" : "Watch", false, mx, my, () -> {
                    ask(st.equals("focus") ? "return" : "focus", sel, "");
                    if (st.equals("out")) onClose();
                });
                button(g, px + 75, by + 16, 65, 14, "Customize", false, mx, my, () -> minecraft.setScreen(new AvatarCreatorScreen(state, sel, true)));
                button(g, px + 8, by + 32, 65, 14, state.getBoolean("projecting") ? "End projection" : "Project", state.getBoolean("projecting"), mx, my, () -> ask("project", sel, ""));
                button(g, px + 75, by + 32, 65, 14, "Evolve", false, mx, my, () -> { if (into.size() > 1) branches = true; else ask("evolve", sel, ""); });
            }
            if (st.equals("dying")) button(g, px + 8, by, 132, 14, "Give a vessel (off hand)", true, mx, my, () -> ask("vessel", sel, ""));
            else if (!offer.isEmpty() && !gone) {
                text(g, "Choose a trait:", px + 8, by + 50, TEXT, 0.65f);
                for (int k = 0; k < offer.size(); k++) {
                    int pick = k + 1;
                    button(g, px + 8, by + 57 + k * 12, 132, 11, AvatarCreatorScreen.skillName(offer.getString(k)), false, mx, my, () -> ask("trait", sel, String.valueOf(pick)));
                }
            }
        }
        if (!full && tab == 0) {
            int by = py + ph - 24;
            button(g, px + 8, by, 132, 17, "Create a new avatar", true, mx, my, () -> minecraft.setScreen(new AvatarCreatorScreen(state, 0, true)));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = (mouseX - left) / scale, y = (mouseY - top) / scale;
        if (button == 0)
            for (Btn b : new ArrayList<>(buttons))
                if (x >= b.x && x < b.x + b.w && y >= b.y && y < b.y + b.h) {
                    b.run.run();
                    return true;
                }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
