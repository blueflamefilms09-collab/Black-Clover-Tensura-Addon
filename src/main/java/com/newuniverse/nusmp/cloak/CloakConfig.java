package com.newuniverse.nusmp.cloak;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of the players' own cloaks ({@code serverconfig/anime_multiverse/cloak-server.toml}); sent to clients, so the table shows the real prices. */
public final class CloakConfig {
    private CloakConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED, SQUAD_GEAR;
    private static final ModConfigSpec.IntValue WOOL, STRING, CORES, PERCENT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("cloaks");
        ENABLED = b.comment("Players can sew their own cloaks at the Cloak Table and wear them. Off = no sewing, and cloaks that are there are neither seen nor do anything (they are kept).").define("enabled", true);
        WOOL = b.comment("Wool (any colour) for a new cloak.").defineInRange("wool", 8, 0, 64);
        STRING = b.comment("String for a new cloak, and for changing one.").defineInRange("string", 4, 0, 64);
        CORES = b.comment("How many cores (or special monster parts) one cloak can hold. 0 = cloaks are only for looks.").defineInRange("maxCores", 3, 0, CloakCores.MOST);
        PERCENT = b.comment("How strong the cores in a cloak are, in percent of the built-in numbers.").defineInRange("corePercent", 100, 0, 300);
        SQUAD_GEAR = b.comment("The Cloak Table also sews squad hoods, robes, leggings and boots, at the price of their crafting recipes. Off = cloaks only.").define("squadGear", true);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v, T otherwise) { try { return v.get(); } catch (RuntimeException notLoaded) { return otherwise; } }
    public static boolean on() { return get(ENABLED, true); }
    public static boolean squadGear() { return on() && get(SQUAD_GEAR, true); }
    public static int wool() { return get(WOOL, 8); }
    public static int string() { return get(STRING, 4); }
    public static int cores() { return get(CORES, 3); }
    public static double strength() { return get(PERCENT, 100) / 100.0; }
}
