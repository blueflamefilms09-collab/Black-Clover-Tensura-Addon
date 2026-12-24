package com.newuniverse.nusmp.client.ui.kit;

import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Style;

/**
 * Why: smooth text for the new menu (owner: not glitchy or pixelated). A {@link Font} whose default font is the mod's TTF (Carlito, OFL) instead of the pixel font; text that names another font keeps it, and a
 * glyph the TTF lacks falls back to Minecraft's. Font textures are sampled without smoothing, so there is one definition per pixel density (assets/anime_multiverse/font/ui2..ui6.json) and the nearest is used.
 */
public final class SealFont {
    private SealFont() {}

    static final int[] SAMPLES = {2, 3, 4, 6};
    private static final Font[] FONTS = new Font[SAMPLES.length];
    private static Font base;

    /** The index of the definition nearest to {@code pixelsPerUnit} (gui scale times the stage scale). */
    public static int nearest(double pixelsPerUnit) {
        int best = 0;
        for (int i = 1; i < SAMPLES.length; i++) if (Math.abs(SAMPLES[i] - pixelsPerUnit) < Math.abs(SAMPLES[best] - pixelsPerUnit)) best = i;
        return best;
    }

    public static Font of(Font vanilla, double pixelsPerUnit) {
        if (base != vanilla) {
            base = vanilla;
            java.util.Arrays.fill(FONTS, null);
        }
        int i = nearest(pixelsPerUnit);
        if (FONTS[i] == null) {
            ResourceLocation ui = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ui" + SAMPLES[i]);
            FONTS[i] = new Font(id -> vanilla.fonts.apply(Style.DEFAULT_FONT.equals(id) ? ui : id), false);
        }
        return FONTS[i];
    }
}
