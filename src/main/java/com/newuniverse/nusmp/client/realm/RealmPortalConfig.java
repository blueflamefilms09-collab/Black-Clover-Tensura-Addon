package com.newuniverse.nusmp.client.realm;

import net.neoforged.neoforge.common.ModConfigSpec;

/** CLIENT looks only (config/anime_multiverse/realm-portal-client.toml): {@code realm.frameStyle} draws the realm tears and gates as an End-portal-frame ring; false = the older rift slit. */
public final class RealmPortalConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue FRAME_STYLE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("realm");
        FRAME_STYLE = b.comment("6.1.0: the Witches' Forest and Hidden Sea Temple portals are drawn like an End portal: a ring of 12 End-portal frames with glowing Eyes, a 3x3 portal surface and a light column in the realm's colour. false = the older jagged rift slit.")
                .define("frameStyle", true);
        b.pop();
        SPEC = b.build();
    }

    private RealmPortalConfig() {}

    public static boolean frames() {
        try { return FRAME_STYLE.get(); } catch (IllegalStateException notLoaded) { return true; }
    }
}
