package com.newuniverse.nusmp.classarmour;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of the class armours' set bonuses ({@code serverconfig/anime_multiverse/class-armour-server.toml}). They are sent to clients, so tooltips show the server's numbers. */
public final class ClassArmourConfig {
    private ClassArmourConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue BONUS;
    private static final ModConfigSpec.IntValue PERCENT, SMALL;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("classArmour");
        BONUS = b.comment("true: two and four worn pieces of a class armour give its bonus. false: the sets are plain armour.").define("setBonus", true);
        PERCENT = b.comment("How strong every set bonus is, in percent of the built-in numbers.").defineInRange("bonusPercent", 100, 0, 300);
        SMALL = b.comment("How much of the bonus two or three pieces give, in percent of the full set.").defineInRange("twoPiecePercent", 50, 0, 100);
        b.pop();
        SPEC = b.build();
    }

    private static double part(ModConfigSpec.IntValue v, int otherwise) {
        try { return v.get() / 100.0; } catch (RuntimeException notLoaded) { return otherwise / 100.0; }
    }

    /** 0 = off. */
    static double strength() {
        try { if (!BONUS.get()) return 0; } catch (RuntimeException notLoaded) { return 1; }
        return part(PERCENT, 100);
    }

    static double small() { return part(SMALL, 50); }
}
