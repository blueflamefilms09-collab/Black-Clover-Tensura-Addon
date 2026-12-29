package com.newuniverse.nusmp.relics.djinn;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Why (5.36.0): server switches of the household upgrade (file {@code anime_multiverse/household-server.toml}). Each answers its default while the spec is not loaded, so a unit test sees the new behaviour. */
public final class HouseholdConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue HALF, LINK, STEADY;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("household");
        HALF = b.comment("A household member may rise from the Lesser Summon to a HALF Equip of the lent Djinn (45 seconds, its Half skills, faster assimilation). false = Lesser Summon only, as before.").define("halfEquip", true);
        LINK = b.comment("While the owner is in a Half, Full or Extreme Equip, each household member within 48 blocks is lifted by the link: Speed, then Resistance and Regeneration, then Strength. false = no link boon.").define("link", true);
        STEADY = b.comment("A household member's assimilation recedes four times faster while the owner stands within 48 blocks. false = the old slow recovery.").define("steady", true);
        b.pop();
        SPEC = b.build();
    }

    private HouseholdConfig() {}

    private static boolean on(ModConfigSpec.BooleanValue v) { try { return v.get(); } catch (RuntimeException notLoaded) { return v.getDefault(); } }

    public static boolean halfEquip() { return on(HALF); }
    public static boolean link() { return on(LINK); }
    public static boolean steady() { return on(STEADY); }
}
