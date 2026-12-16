package com.newuniverse.nusmp.client.ui.system;

/** The few things a pop-up window draws with. In the game this is GuiGraphics (SystemWindow); in the preview tool it is a plain picture, so every menu can be looked at without starting Minecraft. Colours are ARGB. */
public interface UiInk {
    void fill(int x, int y, int w, int h, int argb);
    void gradient(int x, int y, int w, int h, int top, int bottom);
    void text(String s, int x, int y, int argb);
    int width(String s);
    /** A square picture, turned by degrees round its middle. id = path under textures/gui/, for example "system/rune_ring". */
    void picture(String id, float midX, float midY, float size, float degrees, float alpha);
}
