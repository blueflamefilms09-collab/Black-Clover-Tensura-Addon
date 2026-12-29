package com.newuniverse.nusmp.relics;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 1.104.0: the two switches of the attune lock ({@link RelicPower}) in one plain ModConfigSpec, the SERVER file {@code anime_multiverse/relicpower-server.toml}:
 * {@code relics.attuneLock} (default true) and {@code relics.unattunedPower} (default 0.20, 0.05 to 1.0). Reads fall back to the defaults while the
 * config is not loaded (a client before it joined, a unit test).
 */
public final class RelicPowerConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ATTUNE_LOCK;
    public static final ModConfigSpec.DoubleValue UNATTUNED_POWER;
    public static final ModConfigSpec.BooleanValue HEAD_FEET_IN_CURIOS;
    public static final ModConfigSpec.IntValue MAX_ATTUNED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("relics");
        ATTUNE_LOCK = b.comment("A relic that needs attunement deals only a fraction of its damage to anyone it is not attuned to (melee, arrows, bolts, thrown weapons). false: full power for everyone, as before 1.104.0.")
                .define("attuneLock", true);
        UNATTUNED_POWER = b.comment("The fraction of its damage an unattuned relic deals (0.20 = 20%).")
                .defineInRange("unattunedPower", RelicPower.DEFAULT_UNATTUNED, RelicPower.MIN_UNATTUNED, RelicPower.MAX_UNATTUNED);
        HEAD_FEET_IN_CURIOS = b.comment("3.12.0: head and feet relics are worn in the Curios slots Head Relic / Feet Relic (the armour slot never drew them on the body): a right-click puts one there, and one found in the HEAD / FEET armour slot is moved there (once a second, only when the Curios place is free; they then add the armour points their armour form had). false: the armour slots as before 3.12.0.")
                .define("headFeetInCurios", true);
        MAX_ATTUNED = b.comment("7.45.0: how many relics one player (or mob) can keep attuned at once. 3 = the old limit.")
                .defineInRange("maxAttuned", AttuneRules.CAP, 1, 10);
        b.pop();
        SPEC = b.build();
    }

    private RelicPowerConfig() {}

    public static boolean lockOn() { try { return ATTUNE_LOCK.get(); } catch (IllegalStateException | NullPointerException e) { return true; } }

    public static double unattunedPower() { try { return UNATTUNED_POWER.get(); } catch (IllegalStateException | NullPointerException e) { return RelicPower.DEFAULT_UNATTUNED; } }

    /** 3.12.0: head and feet relics go to the Curios slots relic_head / relic_feet (true by default; the old armour-slot behaviour when false). */
    public static boolean headFeetInCurios() { try { return HEAD_FEET_IN_CURIOS.get(); } catch (IllegalStateException | NullPointerException e) { return true; } }

    /** 7.45.0: how many relics one bearer can keep attuned at once. */
    public static int maxAttuned() { try { return MAX_ATTUNED.get(); } catch (IllegalStateException | NullPointerException e) { return AttuneRules.CAP; } }

    /** The settings now. */
    public static RelicPower.Config current() { return new RelicPower.Config(lockOn(), unattunedPower()); }
}
