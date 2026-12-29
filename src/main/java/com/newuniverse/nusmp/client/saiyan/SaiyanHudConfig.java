package com.newuniverse.nusmp.client.saiyan;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Looks only (client config): the Saiyan readout in the screen corner. */
public final class SaiyanHudConfig {
    private SaiyanHudConfig() {}

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue ALWAYS = B.comment("true = the Saiyan readout is always in the screen corner, as before. false = it shows only while charging or sensing; the rest is in the Saiyan Prodigy's Status menu.")
            .define("saiyanHud.alwaysShow", false);
    public static final ModConfigSpec SPEC = B.build();
}
