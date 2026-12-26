package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.NUGameRules;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of New Order and Themis: anime_multiverse/neworder-server.toml. {@code newOrder = false} (the default until the owner has tried it) = the skills stay registered and do nothing. */
public final class OrderConfig {
    private OrderConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue NEW_ORDER, THEMIS, WORLD_PVP, REBEL, BODY_GEAR, BIND_CHAINS, CHAT_LINE, WORN_RUNES, GRAVITY_JUMP, SANCTUARY_BUFFS, FLAG_SWORDS;
    private static final ModConfigSpec.DoubleValue POWER, BODY_POWER, WORLD_RADIUS, EVOLVE_EP, BOSS_DROP;
    private static final ModConfigSpec.IntValue MAX_FIELDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("newOrder");
        NEW_ORDER = b.comment("New Order (Unique): touch a thing, say its name and set a rule on it. false = the skill does nothing.").define("newOrder", false);
        POWER = b.comment("Multiplies the damage of every rule (0 = none, 1 = as designed, up to 5).").defineInRange("power", 1.0, 0.0, 5.0);
        BODY_POWER = b.comment("Multiplies what the Body rule gives (0 = nothing, up to 2).").defineInRange("bodyPower", 1.0, 0.0, 2.0);
        BODY_GEAR = b.comment("Body: Strong also adds the damage of a sword and Tough the armor of a full suit, from iron up to Hihi'irokane with mastery. false = only the percentages, as before 7.24.").define("bodyGear", true);
        BIND_CHAINS = b.comment("Bind chains its target to the ground at once (Tensura paralysis and silence, no walking, jumping or flying). false = as before 7.24: it waits and holds the target when it moves.").define("bindChains", true);
        CHAT_LINE = b.comment("A new rule also stands in the chat: for everybody within 24 blocks, and a great rule of Themis for the whole server. false = only over the hotbar.").define("chatLine", true);
        WORN_RUNES = b.comment("The runes of Body, Weapon, Hazard, Footing, Sanctuary, Refuse and the Giant stay round the player while the rule stands, and players who come near later see standing fields too (one small packet per rule every 5 s). false = they show for three seconds.").define("wornRunes", true);
        GRAVITY_JUMP = b.comment("Gravity: foes can still jump, they only cannot fly. false = as before 7.25: every foe is twice as heavy and cannot jump.").define("gravityJump", true);
        SANCTUARY_BUFFS = b.comment("Sanctuary also gives its owner and friends Regeneration I and Resistance I. false = only less damage, as before 7.25.").define("sanctuaryBuffs", true);
        FLAG_SWORDS = b.comment("Weapon: flag swords circle the owner and fight on their own for a while. false = as before: the named weapon strikes a second time, until dropped.").define("flagSwords", true);
        THEMIS = b.comment("false = a mastered New Order does not evolve into Themis.").define("themis", true);
        EVOLVE_EP = b.comment("EP a mastered New Order needs to evolve into Themis (on top of the mod's own evolution setting).").defineInRange("evolveMinEp", 1_000_000.0, 0.0, 1.0E12);
        WORLD_RADIUS = b.comment("Radius of the World of Order in blocks, it grows to twice this at 100 % mastery, 48 at most.").defineInRange("worldRadius", 24.0, 8.0, 40.0);
        WORLD_PVP = b.comment("false = the World of Order ignores players.").define("worldInPvp", true);
        REBEL = b.comment("New Order and Themis cannot be stolen or copied, and a thief loses every skill until they give it back (a button in the chat). false = both can be stolen like any other skill.").define("rebel", true);
        BOSS_DROP = b.comment("Percent chance that the player who kills a boss learns New Order (0 = never). The shop never sells it.").defineInRange("bossDropPercent", 1.0, 0.0, 100.0);
        MAX_FIELDS = b.comment("Most rule fields (such as Vacuum) that may stand on the whole server at once.").defineInRange("maxFields", 40, 0, 400);
        b.pop();
        SPEC = b.build();
    }

    /** Reads a value; before the config is loaded (tests, the title screen) the default stands in. */
    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** The setting AND the live game rule {@code animeMultiverseNewOrder}. */
    public static boolean enabled(Level level) { return NUGameRules.newOrder(level); }   // the game rule alone (owner): the config switch below no longer counts
    public static double power() { return get(POWER); }
    public static double bodyPower() { return get(BODY_POWER); }
    public static boolean bodyGear() { return get(BODY_GEAR); }
    public static boolean bindChains() { return get(BIND_CHAINS); }
    public static boolean wornRunes() { return get(WORN_RUNES); }
    public static boolean gravityJump() { return get(GRAVITY_JUMP); }
    public static boolean sanctuaryBuffs() { return get(SANCTUARY_BUFFS); }
    public static boolean flagSwords() { return get(FLAG_SWORDS); }
    public static boolean chatLine() { return get(CHAT_LINE); }
    public static boolean themis() { return get(THEMIS); }
    public static double evolveMinEp() { return get(EVOLVE_EP); }
    public static double worldRadius() { return get(WORLD_RADIUS); }
    public static boolean worldInPvp() { return get(WORLD_PVP); }
    public static boolean rebel() { return get(REBEL); }
    public static double bossDropPercent() { return get(BOSS_DROP); }
    public static int maxFields() { return get(MAX_FIELDS); }
}
