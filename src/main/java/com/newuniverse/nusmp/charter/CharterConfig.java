package com.newuniverse.nusmp.charter;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config of the Charter Grimoires: world/serverconfig/anime_multiverse/charter-server.toml. */
public final class CharterConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, MIRROR, AS_GRIMOIRE, ONE_OF_ONE;
    public static final ModConfigSpec.DoubleValue DROP_CHANCE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("charter");
        ENABLED = b.comment("The first-kill Canon Grimoire drops. false = no boss leaves one and nothing is locked (grimoires can still be given with /multiverse canon give).")
                .define("enabled", true);
        DROP_CHANCE = b.comment("Multiplies each boss's chance to leave its Canon Grimoire (25% for the four Zogratis, 40% for the floor bosses). It only rolls while the grimoire is unclaimed in this world; 0 = never, 4 = four times as likely (capped at 100%).")
                .defineInRange("dropChance", 1.0, 0.0, 10.0);
        MIRROR = b.comment("A held Canon Grimoire lends its boss's skills for as long as it is held. false = the grimoires lend nothing.")
                .define("mirror", true);
        AS_GRIMOIRE = b.comment("5.69.0: a Canon Grimoire is a real grimoire: right-click binds it and gives the magic of the character it is named after (and their book's look); it no longer lends Tensura skills. false = the old behaviour (lends the boss's Tensura skills while held; see mirror).")
                .define("asGrimoire", true);
        ONE_OF_ONE = b.comment("Character grimoires are one of one: each belongs to the first player who binds it in this world, and nobody else can bind the same one (the basic grimoire of its magic stays open to everybody). false = the old behaviour: any number of players may bind the same character's grimoire.")
                .define("oneOfOne", true);
        b.pop();
        SPEC = b.build();
    }

    private CharterConfig() {}

    public static boolean enabled() { return get(ENABLED); }

    public static boolean mirror() { return get(MIRROR); }

    public static boolean asGrimoire() { return get(AS_GRIMOIRE); }

    public static boolean oneOfOne() { return get(ONE_OF_ONE); }

    public static double dropChance() { return get(DROP_CHANCE); }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
