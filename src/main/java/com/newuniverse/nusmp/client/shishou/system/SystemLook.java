package com.newuniverse.nusmp.client.shishou.system;

/** The kill switches of the System screen's looks (CLIENT config keys {@code visual.systemBoot}, {@code visual.systemTilt}, {@code visual.systemPopOut}; owner request 5). All default on; off = the plain screen of before. Mirrored here by {@code FlatPropsConfig}. */
public final class SystemLook {
    private SystemLook() {}

    private static volatile boolean boot = true, tilt = true, popOut = true;

    public static boolean boot() { return boot; }
    public static boolean tilt() { return tilt; }
    public static boolean popOut() { return popOut; }
    public static void set(boolean b, boolean t, boolean p) { boot = b; tilt = t; popOut = p; }
}
