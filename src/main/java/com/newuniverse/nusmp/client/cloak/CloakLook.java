package com.newuniverse.nusmp.client.cloak;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.newuniverse.nusmp.client.gacha.GachaBodyParts;
import com.newuniverse.nusmp.client.gachaarmour.GachaArmourClient;
import com.newuniverse.nusmp.cloak.CloakRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Puts a cloak together from its parts (tools/armour/older/cloak_export.py): the boxes of the chosen parts and one 128 x 64 picture in the chosen dyes. Pictures are painted once per design (8 192 pixels) and kept for the 64 seen last. */
public final class CloakLook {
    private CloakLook() {}

    /** One part on a humanoid; {@code tail}: the lower cape, which swings. */
    record Piece(HumanoidModel<LivingEntity> model, boolean tail) {}
    private record Key(int cut, long badge) {}

    private static final int W = 128, KEEP = 64;
    private static JsonObject parts;
    private static NativeImage source, palette;
    private static int h;
    private static final Map<String, List<Piece>> BAKED = new HashMap<>();
    private static final LinkedHashMap<Key, ResourceLocation> PAINTED = new LinkedHashMap<>(16, .75f, true);
    private static int number;

    private static ResourceLocation at(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", path); }

    /** Resources were loaded anew. */
    static void clear() {
        parts = null; BAKED.clear(); if (source != null) source.close(); if (palette != null) palette.close(); source = palette = null;
        PAINTED.values().forEach(Minecraft.getInstance().getTextureManager()::release); PAINTED.clear();
    }

    private static boolean load() {
        if (parts != null) return source != null;
        var files = Minecraft.getInstance().getResourceManager(); parts = new JsonObject();
        try (var json = new InputStreamReader(files.open(at("cloak/parts.json")), StandardCharsets.UTF_8); InputStream a = files.open(at("textures/entity/cloak/parts.png")); InputStream b = files.open(at("textures/entity/cloak/palette.png"))) {
            JsonObject all = JsonParser.parseReader(json).getAsJsonObject(); h = all.get("h").getAsInt(); parts = all.getAsJsonObject("parts"); palette = NativeImage.read(b); source = NativeImage.read(a); return true;
        } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().error("The players' cloaks cannot be drawn", e); return false; }
    }

    private static List<String> names(int cut, boolean up) {
        List<String> n = new ArrayList<>(3); n.add("shape/" + CloakRules.NAMES[0][CloakRules.get(cut, CloakRules.SHAPE)]);
        String collar = CloakRules.NAMES[2][CloakRules.get(cut, CloakRules.COLLAR)], clasp = CloakRules.NAMES[3][CloakRules.get(cut, CloakRules.CLASP)];
        if (!collar.equals("none")) n.add("collar/" + collar + (up ? "_up" : "")); if (!clasp.equals("none")) n.add("clasp/" + clasp);
        return n;
    }

    /** The boxes of a cloak: 12 at most. {@code over}: a little wider, to go over armour. */
    static List<Piece> model(int cut, boolean up, boolean over) {
        if (!load()) return List.of();
        List<Piece> out = new ArrayList<>(4);
        for (String n : names(cut, up)) out.addAll(BAKED.computeIfAbsent(n + (over ? "+" : ""), k -> bake(n, over)));
        return out;
    }

    private static List<Piece> bake(String name, boolean over) {
        List<Piece> l = new ArrayList<>(2); JsonObject p = parts.getAsJsonObject(name);
        for (String g : new String[]{"geo", "tail"}) if (p.has(g)) {
            JsonObject geo = p.getAsJsonObject(g).deepCopy();
            if (over) for (JsonElement b : geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
                JsonArray cubes = b.getAsJsonObject().getAsJsonArray("cubes");
                if (!b.getAsJsonObject().get("name").getAsString().equals("armorHead")) for (JsonElement c : cubes) c.getAsJsonObject().addProperty("inflate", (c.getAsJsonObject().has("inflate") ? c.getAsJsonObject().get("inflate").getAsFloat() : 0) + .45f);
            }
            l.add(new Piece(new HumanoidModel<>(GachaArmourClient.root(GachaBodyParts.build("cloak", "", null, geo))), g.equals("tail")));
        }
        return l;
    }

    /** The picture of a cloak; painted the first time it is seen. */
    static ResourceLocation texture(int cut, long badge) {
        if (!load()) return null;
        Key k = new Key(cut, badge); ResourceLocation r = PAINTED.get(k);
        if (r != null) return r;
        NativeImage im = new NativeImage(W, h, true); int pattern = CloakRules.get(cut, CloakRules.PATTERN), mask = pattern == 0 ? 0 : 1 << pattern - 1;
        for (String n : names(cut, CloakRules.get(cut, CloakRules.UP) > 0)) {
            JsonObject p = parts.getAsJsonObject(n); int src = p.get("src").getAsInt(), dst = p.get("dst").getAsInt(), ph = p.get("h").getAsInt();
            for (int y = 0; y < ph; y++) for (int x = 0; x < W; x++) {
                int c = source.getPixelRGBA(x, src + y); if (c >>> 24 < 128) continue;
                int mat = c & 255, shade = c >> 8 & 255; if ((c >> 16 & mask) != 0) shade = Math.min(4, shade + 1);
                im.setPixelRGBA(x, dst + y, palette.getPixelRGBA(shade, mat > 3 ? 60 + mat : CloakRules.get(cut, CloakRules.CLOTH + mat) * 4 + mat));
            }
            if (p.has("badge")) {
                JsonArray b = p.getAsJsonArray("badge"); int row = CloakRules.get(cut, CloakRules.THREAD) * 4 + 3;
                for (int j = 0; j < b.get(3).getAsInt(); j++) for (int i = 0; i < b.get(2).getAsInt(); i++) if ((badge >>> j * 8 + i & 1) != 0) im.setPixelRGBA(b.get(0).getAsInt() + i, b.get(1).getAsInt() + j, palette.getPixelRGBA((i + j) % 3 == 0 ? 4 : 3, row));
            }
        }
        if (PAINTED.size() >= KEEP) { var old = PAINTED.entrySet().iterator(); Minecraft.getInstance().getTextureManager().release(old.next().getValue()); old.remove(); }
        r = at("dynamic/cloak_" + number++); Minecraft.getInstance().getTextureManager().register(r, new DynamicTexture(im)); PAINTED.put(k, r);
        return r;
    }
}
