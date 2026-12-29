package com.newuniverse.nusmp.client.saiyan;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Looks only (client config): the Saiyan readout in the screen corner. */
public final class SaiyanHudConfig {
    private SaiyanHudConfig() {}

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue ALWAYS = B.comment("true = the Saiyan readout is always in the screen corner, as before. false = the panel is gone; a charge shows a small bar under the crosshair and the rest is in the Saiyan Prodigy's Status menu.")
            .define("saiyanHud.alwaysShow", false);
    public static final ModConfigSpec.BooleanValue FLAT_BARRIER = B.comment("true = the Ki Barrier is the old flat picture. false = a dome around the body.")
            .define("saiyanHud.flatBarrier", false);
    public static final ModConfigSpec SPEC = B.build();
}
