package com.newuniverse.nusmp.vfx.client.layer;

/**
 * Why: the pure half of the Dragon Ball Ki look ({@link KiLayer}): the texture list the generator ({@code tools/gen_ki_vfx_textures.py}) makes and the asset test pins, and the client switch
 * {@code saiyan.classicVfx} ({@code anime_multiverse/saiyan-look-client.toml}, mirrored here by {@code SaiyanLookClientConfig}). No game type, so the asset test and the headless preview read it without Minecraft.
 */
public final class KiVfx {
    private KiVfx() {}

    public static final String PREFIX = "ki_";
    /** Every Ki texture, in the generator's order (the generator lists the same names with their sizes). */
    public static final String[] TEXTURE_NAMES = {"core", "halo", "beam", "beam_edge", "ring", "dust", "flash", "spark", "streak", "slash", "swirl", "hex", "dragon_head", "dragon_body", "afterimage"};

    /** The most quads (4 vertices each) one Ki effect writes at full detail; the engine's own cap is 100 (400 vertices). Pinned by KiVfxAssetTest against the layer's budget. */
    public static final int MAX_QUADS = 100;

    /** true: the Saiyan techniques show only the old particles of 3.66-3.89 (the server still sends them); the Ki layer draws nothing. A client setting, looks only. */
    private static volatile boolean classic = false;

    /** true (default, 5.12.0): Ki Blast, Rapid Barrage and the Flight Trail are drawn by the redone {@code KiBlastFx}; false: the older Ki look (the toolkit or the 3.x shapes), no trail. Client setting {@code saiyan.kiBlast2}. */
    private static volatile boolean blast2 = true;

    public static boolean blast2() { return blast2; }

    public static void setBlast2(boolean on) { blast2 = on; }

    public static boolean classic() { return classic; }

    public static void setClassic(boolean on) { classic = on; }

    /** true (default): Goku's and the Saiyans' ki is drawn as real 3D models by {@link KiSolidLayer}; false: the older flat look. Client setting {@code saiyan.solidKi}. */
    private static volatile boolean solid = true;

    public static boolean solid() { return solid && !classic; }

    public static void setSolid(boolean on) { solid = on; }

    /** Where a ki beam comes from and until which game time: the body that fires it holds its arms out ({@link #firing}). Eight are enough; the oldest is written over. */
    private static final double[][] FIRED = new double[8][4];
    private static int next;

    public static void fire(double x, double y, double z, double until) { double[] f = FIRED[next++ & 7]; f[0] = x; f[1] = y; f[2] = z; f[3] = until; }

    /** Does a beam start here (within 1.6 blocks of these eyes) at this game time? */
    public static boolean firing(double x, double y, double z, double now) {
        for (double[] f : FIRED) { double a = f[0] - x, b = f[1] - y, c = f[2] - z; if (now < f[3] && now > f[3] - 200 && a * a + b * b + c * c < 2.6) return true; }
        return false;
    }

    public static String fileName(String name) { return PREFIX + name; }

    /** "ki_core.png", ... : the files the folder must hold. */
    public static String[] allTextures() {
        String[] out = new String[TEXTURE_NAMES.length];
        for (int i = 0; i < out.length; i++) out[i] = "textures/particle/" + fileName(TEXTURE_NAMES[i]) + ".png";
        return out;
    }
}
