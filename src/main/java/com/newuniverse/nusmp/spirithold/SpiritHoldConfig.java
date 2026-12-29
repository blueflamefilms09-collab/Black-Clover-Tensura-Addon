package com.newuniverse.nusmp.spirithold;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Why: the server owner decides whether spirit pages and summons need the spirit, and how rare the Spirit Scrolls are. */
public final class SpiritHoldConfig {
    private SpiritHoldConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue GATE;
    private static final ModConfigSpec.DoubleValue CHANCE;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("spirits");
        GATE = b.comment("Sylph, Undine, Salamander and Gnome: their summon, their forms and their pages work only for a player who really holds the spirit.",
                "false = the old way: the grimoire alone is enough.").define("needTheSpirit", true);
        CHANCE = b.comment("The chance that a cleared dungeon (a Guardian of the Mega Dungeon, the Peak boss of the Labyrinth) leaves one Spirit Scroll behind. One roll per clear, not per player; which of the four",
                "it is is even chance. 0 = never.").defineInRange("scrollChance", SpiritHoldRules.SCROLL_CHANCE, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    public static boolean gate() { try { return GATE.get(); } catch (IllegalStateException notLoaded) { return true; } }
    public static double chance() { try { return CHANCE.get(); } catch (IllegalStateException notLoaded) { return SpiritHoldRules.SCROLL_CHANCE; } }
}
