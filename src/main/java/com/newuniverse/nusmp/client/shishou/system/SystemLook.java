package com.newuniverse.nusmp.client.shishou.system;

/** The kill switches of the System screen's looks (CLIENT config keys {@code visual.systemBoot}, {@code visual.systemTilt}, {@code visual.systemPopOut}; owner request 5). All default on; off = the plain screen of before. Mirrored here by {@code FlatPropsConfig}. */
public final class SystemLook {
    private SystemLook() {}

    private static volatile boolean boot = true, tilt = true, popOut = true, forge = true, merged = true, evolveLines = true, books = true;

    public static boolean boot() { return boot; }
    public static boolean tilt() { return tilt; }
    public static boolean popOut() { return popOut; }
    /** The windows built on the Forge GUI art (7.x). Off = the plain drawn windows of before; also used automatically when the art is missing. */
    public static boolean forge() { return forge; }
    /** Lane shinso-ui: one merged "Sword skills" tab (default). Off = the old Skills and Sword tabs. */
    public static boolean merged() { return merged; }
    public static void setMerged(boolean m) { merged = m; }
    /** Lane shinso-ui: the Evolve window as evolution LINES (skill, next form, requirement, result). Off = the old tree of circles. */
    public static boolean evolveLines() { return evolveLines; }
    /** Lane shinso-ui: the Library as a bookshelf you open and study. Off = the old three cards. */
    public static boolean books() { return books; }
    public static void setBooks(boolean b) { books = b; }
    private static volatile boolean ladySkinV2 = true;
    /** The System Lady's new skin (textures/entity/system_lady/skin_v2.png). Off = the old skin. */
    public static boolean ladySkinV2() { return ladySkinV2; }
    public static void setLadySkinV2(boolean b) { ladySkinV2 = b; }
    public static void setEvolveLines(boolean m) { evolveLines = m; }
    public static void setForge(boolean f) { forge = f; }
    public static void set(boolean b, boolean t, boolean p) { boot = b; tilt = t; popOut = p; }
}
