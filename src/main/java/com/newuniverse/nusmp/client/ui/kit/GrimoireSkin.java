package com.newuniverse.nusmp.client.ui.kit;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Why: the Black Clover grimoire skin of the Skills tab (mock-up docs/owner/handoff/ui/mockups/skin_black_clover_v2.png): leather cover, parchment, a spine fold between two pages, red ribbons, a clover seal.
 * A skin changes material and colour only; the controls stay where they are. Flat fills, no texture; about 1,300 fills a frame on top of the page.
 */
public final class GrimoireSkin {
    private GrimoireSkin() {}

    public static final int LEATHER = 0x4A2A18, PARCHMENT = 0xE8DAB4, CARD = 0xD6C498, BRASS = 0xB0863A, HI = 0xFFE8A0, INK = 0x342012, DIM = 0x5C4830, GREEN = 0x247A48,
            TITLE = 0x962828, RIBBON = 0x78221E, RIBBON_HOT = 0x962828, CREAM = 0xFFF8E6;

    /** The open book over (x, y, w, h); {@code fold} is the x of the spine between the two pages, from {@code top} to {@code bottom}. */
    public static void window(GuiGraphics g, int x, int y, int w, int h, int fold, int top, int bottom, float a) {
        int al = Math.round(255 * a) << 24;
        SealKit.plate(g, x - 4, y - 4, w + 8, h + 8, 20, LEATHER, BRASS, a);
        SealKit.plate(g, x, y, w, h, 17, PARCHMENT, BRASS, a);
        for (int i = 4; i >= 1; i--) g.fill(fold - i, top, fold + i + 1, bottom, Math.round(22 * a) << 24 | 0x6E5028);   // the shadow of the gutter
        g.fill(fold, top, fold + 1, bottom, al | 0x967646);
        for (int sy = y + 30; sy < y + h - 16; sy += 12) g.fill(x + 93, sy, x + 95, sy + 6, al | BRASS);              // the stitches, right of the ribbons
        SealKit.jewel(g, x + w - 3, y + 3, 5, GREEN, a);
        SealKit.jewel(g, x + 3, y + h - 3, 5, GREEN, a);
    }

    /** The clover seal in place of the World Seal. */
    public static void seal(GuiGraphics g, int cx, int cy, int r, float a) {
        for (int row = -r; row <= r; row++) {
            int half = (int) Math.sqrt(r * r - row * row);
            g.fill(cx - half, cy + row, cx + half + 1, cy + row + 1, Math.round(255 * a) << 24 | 0x1E120C);
        }
        for (int i = 0; i < 48; i++) {
            double t = i * Math.PI / 24;
            int px = cx + (int) Math.round(Math.cos(t) * r), py = cy + (int) Math.round(Math.sin(t) * r);
            g.fill(px, py, px + 1, py + 1, Math.round(255 * a) << 24 | BRASS);
        }
        GrimoireBoot.clover(g::fill, cx, cy - 1, r * 3 / 5, GREEN, a);
    }
}
