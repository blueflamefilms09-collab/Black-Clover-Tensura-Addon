package com.newuniverse.nusmp.client.avatarpath;

import net.neoforged.neoforge.common.ModConfigSpec;

/** How this client draws avatars. */
public final class AvatarLookConfig {
    private AvatarLookConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PLAYER, UNDEAD, WINGS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("avatars");
        PLAYER = b.comment("Draw avatars as real players of their race, so the looks other mods give that race show on them. false = the plain way they were drawn before.").define("avatarPlayerLook", true);
        UNDEAD = b.comment("Wight avatars look undead: skull, bare ribs, torn hood. false = the plain hooded wight they were before.").define("avatarUndeadWight", true);
        WINGS = b.comment("Daemon avatars have wings that fold, flap and glide. false = no wings.").define("avatarDaemonWings", true);
        b.pop();
        SPEC = b.build();
    }

    static boolean playerLook() { return !SPEC.isLoaded() || PLAYER.get(); }

    static boolean undeadWight() { return !SPEC.isLoaded() || UNDEAD.get(); }

    static boolean daemonWings() { return !SPEC.isLoaded() || WINGS.get(); }
}
