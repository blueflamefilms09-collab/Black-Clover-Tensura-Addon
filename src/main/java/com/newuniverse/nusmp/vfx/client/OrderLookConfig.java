package com.newuniverse.nusmp.vfx.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** CLIENT settings of New Order's looks: nusmp/nusmp-neworder-client.toml. */
public final class OrderLookConfig {
    private OrderLookConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue SWORD_SIZE;
    private static final ModConfigSpec.BooleanValue GIANT_COPY, FLAG_WAVES, OWN_RINGS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("newOrder");
        SWORD_SIZE = b.comment("Size of the flag swords of the Weapon rule as you see them (1 = as designed).").defineInRange("swordSize", 1.0, 0.3, 1.5);
        GIANT_COPY = b.comment("The Giant rule: a see-through copy of its owner. false = the plain figure of air and its block fist.").define("giantCopy", true);
        FLAG_WAVES = b.comment("The flag on the Orders screen waves. false = it hangs still.").define("flagWaves", true);
        OWN_RINGS = b.comment("Show the rings of your own orders round you in first person. false = hidden (others still see them).").define("ownRingsFirstPerson", false);
        b.pop();
        SPEC = b.build();
    }

    public static boolean giantCopy() {
        try { return GIANT_COPY.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    public static boolean flagWaves() {
        try { return FLAG_WAVES.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    public static boolean ownRings() {
        try { return OWN_RINGS.get(); } catch (IllegalStateException notLoaded) { return false; }
    }

    /** Before the config is loaded (tests) the default stands in. */
    public static float swordSize() {
        try { return SWORD_SIZE.get().floatValue(); } catch (IllegalStateException notLoaded) { return 1f; }
    }
}
