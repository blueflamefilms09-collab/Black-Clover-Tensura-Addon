package com.newuniverse.nusmp.book;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What the spells of single magics DO, one switch each, {@code anime_multiverse/magic-functions-server.toml}. All off until the owner has said yes to the numbers ({@link MagicWorkRules}). */
public final class MagicWorkConfig {
    private MagicWorkConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue COTTON, FOOD, BLOOD, AIM;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("functions");
        COTTON = b.comment("Cotton Magic works as in the anime: the sheep carry a plate to every friend and eating it gives mana back, foes really fall asleep in the wool (a hit wakes them), thrown wool sticks and holds. false = as before.").define("cotton", false);
        FOOD = b.comment("Food Magic works as in the anime: the wolf also swallows the flying spells of grimoires and turns them into mana, bites take mana, a plate gives some back, eaten magic is served back. false = as before.").define("food", false);
        BLOOD = b.comment("Blood Magic works as the Witch Queen uses it: Puppet Bloodflow steers a foe's body for up to 3 seconds (a player's too), the Scaffold stands and holds whoever steps in, the Cocoon can be laid round a friend. false = as before.").define("blood", false);
        AIM = b.comment("A spell that falls on the point you look at falls on the creature you look at (allies too), not on the ground far behind it. false = as before: only blocks count.").define("aim", false);
        b.pop();
        SPEC = b.build();
    }

    static boolean on(ModConfigSpec.BooleanValue v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return false; }
    }
}
