package com.newuniverse.nusmp.client.ofa;

/** Debug screenshots only: opens the screen without the key. */
public final class OfaShot {
    private OfaShot() {}

    public static void open(net.minecraft.client.Minecraft mc) { mc.setScreen(new OfaScreen()); }
}
