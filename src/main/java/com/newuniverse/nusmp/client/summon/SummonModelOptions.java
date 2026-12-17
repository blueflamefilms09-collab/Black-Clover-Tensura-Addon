package com.newuniverse.nusmp.client.summon;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: the Summoner's followers have a new set of models (pack file 5, made with the creature designer). The old models stay in the mod and one CLIENT setting (a looks setting, nothing the server does changes)
 * picks which are drawn: {@code summoner.models} = new (default) or old. A follower that has no old model (the 43 that came with the new set) is always drawn with its new one.
 */
public final class SummonModelOptions {
    private SummonModelOptions() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue NEW_MODELS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("summoner");
        NEW_MODELS = b.comment("6.76.0: draw the Summoner's followers with the new models (true) or with the old ones (false). Followers that only exist with a new model are always drawn with it.").define("newModels", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean newModels() {
        try { return NEW_MODELS.get(); } catch (RuntimeException | IllegalStateException e) { return true; }
    }
}
