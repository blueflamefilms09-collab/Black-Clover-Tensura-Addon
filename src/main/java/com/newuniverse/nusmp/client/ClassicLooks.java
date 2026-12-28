package com.newuniverse.nusmp.client;

import net.neoforged.fml.ModList;

/**
 * 7.54.0: the old weapon, relic and follower looks are in the optional add-on "Anime Multiverse: Classic Looks" (src/classic, built by the classicJar task). Without it every old-look setting counts as off,
 * so nothing is drawn half old and half new. 7.67.0: the old skill icons, book covers, devil bodies and first voice takes are in it too.
 */
public final class ClassicLooks {
    private ClassicLooks() {}

    public static final String MOD_ID = "anime_multiverse_classic";
    private static Boolean present;
    private static boolean told;

    public static boolean present() {
        if (present == null) {
            if (ModList.get() == null) return false;
            present = ModList.get().isLoaded(MOD_ID);
        }
        return present;
    }

    /** An old-look setting as it counts: on only when the add-on is there (said once in the log when it is missing). */
    public static boolean on(boolean setting) {
        if (!setting || present()) return setting;
        if (!told) {
            told = true;
            com.mojang.logging.LogUtils.getLogger().info("[anime_multiverse] an old-look setting is on, but the add-on \"Anime Multiverse: Classic Looks\" is not installed: the new looks are drawn");
        }
        return false;
    }
}
