package com.newuniverse.nusmp.vfx.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** CLIENT settings of New Order's looks: nusmp/nusmp-neworder-client.toml. */
public final class OrderLookConfig {
    private OrderLookConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue SWORD_SIZE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("newOrder");
        SWORD_SIZE = b.comment("Size of the flag swords of the Weapon rule as you see them (1 = as designed).").defineInRange("swordSize", 1.0, 0.3, 1.5);
        b.pop();
        SPEC = b.build();
    }

    /** Before the config is loaded (tests) the default stands in. */
    public static float swordSize() {
        try { return SWORD_SIZE.get().floatValue(); } catch (IllegalStateException notLoaded) { return 1f; }
    }
}
