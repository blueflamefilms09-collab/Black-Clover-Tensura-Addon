package com.newuniverse.nusmp.client.avatarpath;

import net.neoforged.neoforge.common.ModConfigSpec;

/** How this client draws avatars. */
public final class AvatarLookConfig {
    private AvatarLookConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PLAYER, UNDEAD, WINGS, FEATHERS, SWAY, COMBAT, MAGIC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("avatars");
        PLAYER = b.comment("Draw avatars as real players of their race, so the looks other mods give that race show on them. false = the plain way they were drawn before.").define("avatarPlayerLook", true);
        UNDEAD = b.comment("Wight avatars look undead: skull, bare ribs, torn hood. false = the plain hooded wight they were before.").define("avatarUndeadWight", true);
        WINGS = b.comment("Daemon avatars have wings that fold, flap and glide. false = no wings.").define("avatarDaemonWings", true);
        FEATHERS = b.comment("Harpy avatars have feathered wings that fold, flap and glide. false = no wings.").define("avatarHarpyWings", true);
        SWAY = b.comment("The long hairstyles of avatars swing as they walk, turn, fall and look up. false = stiff, as before.").define("avatarHairSway", true);
        COMBAT = b.comment("With Better Combat installed, avatars swing their weapons with its attack animations. false = the regular swing.").define("avatarBetterCombat", true);
        MAGIC = b.comment("The seven avatar effects: Create, Possession, Projection, Body Swap, Legion, Convergence and becoming the God of Avatars. false = none of them is drawn, as before.").define("avatarEffects", true);
        b.pop();
        SPEC = b.build();
    }

    static boolean playerLook() { return !SPEC.isLoaded() || PLAYER.get(); }

    static boolean undeadWight() { return !SPEC.isLoaded() || UNDEAD.get(); }

    static boolean daemonWings() { return !SPEC.isLoaded() || WINGS.get(); }

    static boolean harpyWings() { return !SPEC.isLoaded() || FEATHERS.get(); }

    static boolean hairSway() { return !SPEC.isLoaded() || SWAY.get(); }

    static boolean betterCombat() { return !SPEC.isLoaded() || COMBAT.get(); }

    public static boolean effects() { return !SPEC.isLoaded() || MAGIC.get(); }
}
