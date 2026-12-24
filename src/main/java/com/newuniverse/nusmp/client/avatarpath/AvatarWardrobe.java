package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.blaze3d.platform.NativeImage;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import com.newuniverse.nusmp.client.playermodel.ExtraModels;
import com.newuniverse.nusmp.skill.avatarpath.AvatarLooks;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Puts a look together: the race's body, a hairstyle and an outfit laid over it, all in the chosen colours, as one 64x64 skin plus the textures of its 3D pieces.
 * Made once per look and kept; past 256 textures (about 5 MB) everything is dropped between frames and made again when seen.
 */
final class AvatarWardrobe {
    private AvatarWardrobe() {}

    /** {@code outfit}, {@code hat}, {@code cut}: model names, null when there is none. {@code cape}: the part of the outfit that sways, or null. {@code floats}: what circles a sorcerer, or null. {@code raceHead}, {@code cutHead}: what is left of the race's head pieces and of the hair with the hat on, or null. {@code joints}: where that hair swings. */
    record Dress(String race, ResourceLocation body, ResourceLocation raceTexture, String outfit, ResourceLocation outfitTexture, String hat, ResourceLocation hatTexture, String cut, ResourceLocation cutTexture, GeoModelData cape, GeoModelData floats, GeoModelData raceHead, GeoModelData cutHead, java.util.List<AvatarHair.Joint> joints) {}

    private static final Map<AvatarPathNet.Look, Dress> DRESSES = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    /** The setting the dresses were made under. */
    private static boolean undead;

    static Dress of(AvatarPathNet.Look look) {
        if (undead != AvatarLookConfig.undeadWight()) {
            undead = !undead;
            DRESSES.clear();
        }
        Dress d = DRESSES.get(look);
        if (d == null) DRESSES.put(look, d = make(look));
        return d;
    }

    static void trim(int most) {
        if (TEXTURES.size() <= most && DRESSES.size() <= Math.max(most, 1)) return;
        DRESSES.clear();
        TEXTURES.values().forEach(Minecraft.getInstance().getTextureManager()::release);
        TEXTURES.clear();
    }

    private static Dress make(AvatarPathNet.Look look) {
        AvatarLooks.Body body = AvatarCloneRenderer.paint(look.family());
        AvatarLooks.Style s = look.style();
        String file = AvatarCloneRenderer.file(look.family()), race = model(file), colours = "#" + file + "#" + look.hair() + "#" + look.eyes() + "#" + s;
        int[][] palette = AvatarLooks.palette(body, look.hair(), look.eyes(), s);
        String outfit = s.outfit() == 0 ? null : model("wear_" + AvatarLooks.file(AvatarLooks.OUTFITS[s.outfit()])), cut = s.cut() == 0 ? null : model("cut_" + AvatarLooks.file(AvatarLooks.CUTS[s.cut()]));
        String hat = s.hatFrom() == null ? null : model("hat_" + AvatarLooks.file(s.hatFrom()));
        AvatarLooks.Fit fit = s.fit();
        GeoModelData hair = fit == AvatarLooks.Fit.FULL ? null : bone(cut, fit == AvatarLooks.Fit.HAT ? "head_hat" : fit == AvatarLooks.Fit.BAND ? "head_band" : "x_head");
        return new Dress(race, kept("body" + colours, () -> skin(look, body, file, palette)),
                race == null ? null : look.hair() == 0 && s.main() == 0 && s.trim() == 0 ? at("textures/entity/" + race + ".png") : kept(race + colours, () -> {
                    NativeImage i = read("textures/entity/" + race + ".png");
                    each(i, 0, rgb -> AvatarLooks.recolour(body, look.hair(), 0, s, rgb));
                    return i;
                }),
                outfit, outfit == null ? null : painted(outfit, colours, palette), hat, hat == null ? null : painted(hat, colours, palette), cut, cut == null ? null : painted(cut, colours, palette), bone(outfit, "sway_body"), bone(outfit, "float_body"),
                bone(race, fit == AvatarLooks.Fit.HAT || fit == AvatarLooks.Fit.FULL ? "head_hat" : "x_head"),
                hair, AvatarHair.joints(hair));
    }

    private static GeoModelData bone(String model, String name) {
        if (model == null) return null;
        GeoModelData v = ExtraModels.of(model).model.view(b -> b.name.equals(name));
        return v.roots.isEmpty() ? null : v;
    }

    /** The name of a pieces model, or null for a style that is only painted. */
    private static String model(String style) {
        String m = "pmx_avatar_" + style;
        return Minecraft.getInstance().getResourceManager().getResource(ExtraModels.modelRl(m)).isPresent() ? m : null;
    }

    private static ResourceLocation painted(String model, String colours, int[][] palette) {
        return kept(model + colours, () -> {
            NativeImage i = read("textures/entity/" + model + ".png");
            each(i, 0, rgb -> AvatarLooks.paint(palette, rgb));
            return i;
        });
    }

    private static NativeImage skin(AvatarPathNet.Look look, AvatarLooks.Body body, String file, int[][] palette) throws IOException {
        AvatarLooks.Style s = look.style();
        NativeImage own = read("textures/entity/avatar/" + file + ".png");
        if (s.outfit() > 0) over(own, "wear_" + AvatarLooks.file(AvatarLooks.OUTFITS[s.outfit()]) + (body.slim() ? "_slim" : ""), 16, 64, palette, false);
        each(own, 0, rgb -> AvatarLooks.recolour(body, look.hair(), look.eyes(), s.outfit() > 0 ? AvatarLooks.Style.NONE : s, rgb));
        if (s.cut() > 0) over(own, "cut_" + AvatarLooks.file(AvatarLooks.CUTS[s.cut()]), 0, 16, palette, body == AvatarLooks.UNDEAD);
        return own;
    }

    /** Lays the rows of a baked style over a skin. {@code face}: the skin keeps its own face (the undead wight's bare skull); only hair is laid on it. */
    private static void over(NativeImage skin, String style, int from, int to, int[][] palette, boolean face) throws IOException {
        try (NativeImage top = read("textures/entity/avatar/" + style + ".png")) {
            for (int y = from; y < to; y++)
                for (int x = 0; x < 64; x++) {
                    int c = top.getPixelRGBA(x, y), rgb = rgb(c), m = AvatarLooks.material(rgb);
                    if (face && y >= 11 && x >= 8 && x < 22 && m != AvatarLooks.KEY_HAIR && m != AvatarLooks.KEY_SHAVED) {
                        int was = rgb(skin.getPixelRGBA(x, y));
                        for (int h : palette[AvatarLooks.KEY_HAIR]) if (h == was) skin.setPixelRGBA(x, y, abgr(palette[AvatarLooks.KEY_SKIN][2]));       // no old hair on the face
                    } else skin.setPixelRGBA(x, y, c >>> 24 == 0 ? 0 : abgr(AvatarLooks.paint(palette, rgb)));
                }
        }
    }

    private static void each(NativeImage i, int from, java.util.function.IntUnaryOperator to) {
        for (int y = from; y < i.getHeight(); y++)
            for (int x = 0; x < i.getWidth(); x++) {
                int c = i.getPixelRGBA(x, y);
                if (c >>> 24 != 0) i.setPixelRGBA(x, y, c & 0xFF000000 | abgr(to.applyAsInt(rgb(c))) & 0xFFFFFF);
            }
    }

    private static int rgb(int abgr) { return (abgr & 0xFF) << 16 | abgr & 0xFF00 | abgr >> 16 & 0xFF; }

    private static int abgr(int rgb) { return 0xFF000000 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF; }

    private static ResourceLocation at(String path) { return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, path); }

    private static NativeImage read(String path) throws IOException {
        try (var in = Minecraft.getInstance().getResourceManager().open(at(path))) {
            return NativeImage.read(in);
        }
    }

    private interface Maker { NativeImage make() throws IOException; }

    private static ResourceLocation kept(String key, Maker maker) {
        ResourceLocation have = TEXTURES.get(key);
        if (have != null) return have;
        try {
            have = Minecraft.getInstance().getTextureManager().register("avatar_look", new DynamicTexture(maker.make()));
            TEXTURES.put(key, have);
            return have;
        } catch (IOException missing) {
            return at("textures/entity/avatar/human.png");        // a race without pieces has no pieces texture, and nothing is drawn with it
        }
    }
}
