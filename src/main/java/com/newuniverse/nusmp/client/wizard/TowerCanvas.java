package com.newuniverse.nusmp.client.wizard;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.MagicType;

/** What {@link TowerPage} draws on: a picture of 1280 x 720 units. The game draws on a GuiGraphics ({@link TowerChoiceScreen}), the preview on an image, the fit test on a list. Colours are 0xAARRGGBB, text 0xRRGGBB. */
interface TowerCanvas {
    /** A place on {@code textures/gui/tower/choice.png} (tools/gui/gen_tower_choice.py). */
    enum Part {
        LEAF(0, 0, 487, 610), SCROLL(496, 0, 380, 254), BOOKMARK(496, 264, 148, 64), BOOKMARK_LINE(656, 264, 148, 64), GLOW(496, 340, 128, 128), BEAM(640, 340, 240, 280), RING(0, 640, 300, 64);

        final int u, v, w, h;
        Part(int u, int v, int w, int h) { this.u = u; this.v = v; this.w = w; this.h = h; }
    }

    void fill(int x1, int y1, int x2, int y2, int argb);

    /** The menus' plate with cut corners ({@code SealKit.plate}). */
    void plate(int x, int y, int w, int h, int cut, int fill, int line);

    /** A small diamond of radius {@code r}. */
    void gem(int cx, int cy, int r, int rgb);

    /** A part of the sheet stretched over the rectangle, tinted; {@code mirror} swaps left and right. */
    void part(Part p, int x, int y, int w, int h, boolean mirror, int argb);

    /** The golden corner of the menus, 92 units, turned to the corner it is for. */
    void corner(int x, int y, boolean right, boolean bottom);

    /** The 32 px picture of a grimoire skill. */
    void icon(String name, int x, int y, int size);

    /** The real grimoire of this magic, {@code h} units high. */
    void book(GrimoireCover cover, MagicType magic, float cx, float cy, float h);

    void text(String s, int x, int y, float size, int rgb);

    int width(String s, float size);

    /** Everything after this lies above the books. */
    void lift();
}
