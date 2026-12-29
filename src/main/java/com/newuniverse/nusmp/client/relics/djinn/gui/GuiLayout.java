package com.newuniverse.nusmp.client.relics.djinn.gui;

/**
 * Where everything of the panel sits, in GUI pixels relative to the panel's top-left corner, and where the panel sits on the screen. Pure numbers.
 *
 * <pre>
 *  +------------------------------------------------------+
 *  | (  medallion  )  Name  -  title                       |
 *  | (   60 x 60   )  [pips] Phase 42s                     |
 *  | (  emblem and )  [==== Magoi ====]                    |
 *  | (    timer    )  [= assimilation =]                   |
 *  | (    ring     )  [==== timer =====]                   |
 *  |                  [lock] [cooldown]  Trust 40          |
 *  +------------------------------------------------------+
 * </pre>
 */
public final class GuiLayout {
    private GuiLayout() {}

    /** Where on the screen the panel is anchored. */
    public enum Anchor { BOTTOM_CENTER, BOTTOM_LEFT, BOTTOM_RIGHT, TOP_LEFT, TOP_RIGHT }      // 5.24.0: the two top corners are appended (the name is what the config stores)

    public static final int W = 206, H = 68;
    /** The medallion: a disc of 60 pixels at (MED_X, MED_Y). */
    public static final int MED_X = 4, MED_Y = 4, MED = 60;
    public static final int MED_CX = MED_X + MED / 2, MED_CY = MED_Y + MED / 2;
    /** The text and bar column. */
    public static final int COL_X = 70, COL_W = W - COL_X - 7;
    public static final int TITLE_Y = 5, PIPS_Y = 16, MAGOI_Y = 27, MAGOI_H = 7, ASSIM_Y = 36, ASSIM_H = 3, TIMER_Y = 41, TIMER_H = 5,
            LOCK_Y = 48, COOL_Y = 51, THIN_H = 2, FOOT_Y = 55;
    /** The named bars (the default since the Djinn rework): three rows of name, bar and number, then the next-step line. The numbers above place the older, unnamed bars. */
    public static final int ROW_PIPS_Y = 15, ROW_Y = 25, ROW_STEP = 9, ROW_BAR_X = COL_X + 57, ROW_BAR_W = 44, STEP_Y = 54;
    /** From this strain on, in percent, its bar turns red. */
    public static final int STRAIN_HOT = 70;
    /** Pixels the screen edge is kept clear. */
    public static final int EDGE = 4;
    /** How high the hotbar and the status icons reach when the game has not said so (the game's own start value), and the air between them and the panel. */
    public static final int HOTBAR = 39, AIR = 1;
    /** The top-right panel starts below the row of potion-effect icons. */
    public static final int TOP_RIGHT_DROP = 50;
    /** The top-left panel starts below Tensura's health, food and magicule bars; its skill slots begin SLOTS_UP above the middle of the left edge and are SLOTS_X wide. */
    public static final int TOP_LEFT_DROP = 69, SLOTS_UP = 20, SLOTS_X = 44;

    public static boolean top(Anchor a) { return a == Anchor.TOP_LEFT || a == Anchor.TOP_RIGHT; }

    /** The panel's size: about half, on whole screen pixels at every GUI scale, so its small letters stay sharp. */
    public static float scale(double guiScale) {
        return (float) (Math.max(1, Math.round(guiScale * 0.55)) / Math.max(1.0, guiScale));
    }

    public static int width(float k) { return Math.round(W * k); }
    public static int height(float k) { return Math.round(H * k); }

    /** The panel's x for a screen of the given GUI size, drawn at size {@code k}. */
    public static int originX(Anchor a, int guiW, int guiH, float k) {
        int x = switch (a == null ? Anchor.BOTTOM_CENTER : a) {
            case BOTTOM_LEFT -> EDGE;
            case TOP_LEFT -> TOP_LEFT_DROP + height(k) > guiH / 2 - SLOTS_UP ? SLOTS_X : EDGE;      // in the gap between the bars and the skill slots, or beside the slots where it is too low
            case BOTTOM_RIGHT, TOP_RIGHT -> guiW - width(k) - EDGE;
            default -> (guiW - width(k)) / 2;
        };
        return Math.max(0, x);
    }

    /** The panel's y: on top of what stands above the hotbar ({@code taken} pixels high) at the bottom centre, below the bars at the top left, in the corner otherwise. */
    public static int originY(Anchor a, int guiH, float k, int taken) {
        int h = height(k);
        int y = a == Anchor.TOP_LEFT ? Math.min(TOP_LEFT_DROP, guiH - h) : a == Anchor.TOP_RIGHT ? TOP_RIGHT_DROP : (a == null || a == Anchor.BOTTOM_CENTER) ? guiH - taken - AIR - h : guiH - h - EDGE;
        return Math.max(0, y);
    }

    /** The width of a bar's filled part. */
    public static int fillWidth(int w, float frac) {
        if (!(frac > 0f)) return 0;
        return Math.min(w, Math.round(w * Math.min(1f, frac)));
    }
}
