package com.newuniverse.nusmp.client.gacha.menu;

/** Where the Gacha menu draws: the game ({@link GachaMenuCanvas}) or the preview without the game (tools/gacha_ui/GachaPreview.java). All numbers are menu units (the menu is 480 x 270, whatever the GUI size). No game class. */
public interface GachaCanvas {
    /** One four-cornered picture: x and y hold the corners top left, bottom left, bottom right, top right; colours are 0xAARRGGBB per corner. {@code add}: light, added to what is there. {@code tex}: atlas, gate_unique, sky_night, ... or card:&lt;id&gt; / back:&lt;rarity&gt;; other menus (client.ui.art.ArtInk): a path with a / below textures/gui, or icon:&lt;resource&gt;. */
    void quad(String tex, boolean add, float[] x, float[] y, float u0, float v0, float u1, float v1, int c0, int c1, int c2, int c3);
    /** The game's own icon of an item, its middle at (cx, cy). */
    void item(Object stack, float cx, float cy, float size);
    /** The item's real model the way a hand holds it, turning a little: its middle at (cx, cy), at most {@code size} long. {@code t}: seconds. */
    void held(Object stack, float cx, float cy, float size, double t);
    /** {@code n} squares that hide each other by distance (a small 3D model, already on the screen): five numbers per corner (x, y, distance 0 to 40, u, v), one solid colour per square; corners as in {@link #quad}. */
    default void mesh(String tex, float[] corners, int n, int[] rgb) { }
    /** Loads a picture that is needed soon. */
    default void warm(String tex) { }
    /** The game's plain letters, for long texts and for names our letters cannot write. {@code y} is their top, {@code size} their height. */
    void plain(String s, float x, float y, float size, int argb);
    float plainWidth(String s, float size);
    void clip(float x, float y, float w, float h);
    void unclip();
    /** Real pixels per menu unit: picks the letter size that stays sharp. */
    float pixels();
}
