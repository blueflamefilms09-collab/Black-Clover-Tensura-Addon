package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.NUGameRules;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of New Order and Themis: nusmp/nusmp-neworder-server.toml. {@code newOrder = false} (the default until the owner has tried it) = the skills stay registered and do nothing. */
public final class OrderConfig {
    private OrderConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue NEW_ORDER, THEMIS, WORLD_PVP, REBEL;
    private static final ModConfigSpec.DoubleValue POWER, BODY_POWER, WORLD_RADIUS, EVOLVE_EP, BOSS_DROP;
    private static final ModConfigSpec.IntValue MAX_FIELDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("newOrder");
        NEW_ORDER = b.comment("New Order (Unique): touch a thing, say its name and set a rule on it. false = the skill does nothing.").define("newOrder", false);
        POWER = b.comment("Multiplies the damage of every rule (0 = none, 1 = as designed, up to 5).").defineInRange("power", 1.0, 0.0, 5.0);
        BODY_POWER = b.comment("Multiplies what the Body rule gives (0 = nothing, up to 2).").defineInRange("bodyPower", 1.0, 0.0, 2.0);
        THEMIS = b.comment("false = a mastered New Order does not evolve into Themis.").define("themis", true);
        EVOLVE_EP = b.comment("EP a mastered New Order needs to evolve into Themis (on top of the mod's own evolution setting).").defineInRange("evolveMinEp", 1_000_000.0, 0.0, 1.0E12);
        WORLD_RADIUS = b.comment("Radius of the World of Order in blocks, before the x1.2 of 25 % mastery.").defineInRange("worldRadius", 24.0, 8.0, 40.0);
        WORLD_PVP = b.comment("false = the World of Order ignores players.").define("worldInPvp", true);
        REBEL = b.comment("false = the Rebel rule cannot be set, so New Order can always be stolen.").define("rebel", true);
        BOSS_DROP = b.comment("Percent chance that the player who kills a boss learns New Order (0 = never). The shop never sells it.").defineInRange("bossDropPercent", 1.0, 0.0, 100.0);
        MAX_FIELDS = b.comment("Most rule fields (such as Vacuum) that may stand on the whole server at once.").defineInRange("maxFields", 40, 0, 400);
        b.pop();
        SPEC = b.build();
    }

    /** Reads a value; before the config is loaded (tests, the title screen) the default stands in. */
    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** The setting AND the live game rule {@code nusmpNewOrder}. */
    public static boolean enabled(Level level) { return get(NEW_ORDER) && NUGameRules.newOrder(level); }
    public static double power() { return get(POWER); }
    public static double bodyPower() { return get(BODY_POWER); }
    public static boolean themis() { return get(THEMIS); }
    public static double evolveMinEp() { return get(EVOLVE_EP); }
    public static double worldRadius() { return get(WORLD_RADIUS); }
    public static boolean worldInPvp() { return get(WORLD_PVP); }
    public static boolean rebel() { return get(REBEL); }
    public static double bossDropPercent() { return get(BOSS_DROP); }
    public static int maxFields() { return get(MAX_FIELDS); }
}
