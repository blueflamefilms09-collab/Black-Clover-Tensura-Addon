package com.newuniverse.nusmp.book;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What the spells of single magics DO, one switch each, {@code anime_multiverse/magic-functions-server.toml}. All off until the owner has said yes to the numbers ({@link MagicWorkRules}). */
public final class MagicWorkConfig {
    private MagicWorkConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue COTTON;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("functions");
        COTTON = b.comment("Cotton Magic works as in the anime: the sheep carry a plate to every friend and eating it gives mana back, foes really fall asleep in the wool (a hit wakes them), thrown wool sticks and holds. false = as before.").define("cotton", false);
        b.pop();
        SPEC = b.build();
    }

    static boolean on(ModConfigSpec.BooleanValue v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return false; }
    }
}
