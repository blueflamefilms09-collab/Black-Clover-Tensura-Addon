package com.newuniverse.nusmp.spiritcontrol;

/** Spirits update (6.2.0): the pure numbers that bring spirits up to Djinn level. No Minecraft types; every factor is bounded. */
public final class SpiritBoostRules {
    private SpiritBoostRules() {}
    /** Most the bond adds to a spirit's cast damage (trust 100 = +60 %); the per-cast cap of the config still stands. */
    public static final double MAX_DAMAGE_BONUS = 0.6;
    /** Most the bond takes off a spell's cooldown (trust 100 = -30 %). The server-wide casts per second ceiling still stands. */
    public static final double MAX_COOLDOWN_CUT = 0.3;
    /** Light beam: raw damage x1.5 (cub) / x1.6 (seraph), and the raw cap 5 -> 8 (Djinn acts are 5 to 12 raw); the Light Magic caps stay. */
    public static final float BEAM_BOOST = 1.5f, BEAM_BOOST_POWERED = 1.6f, BEAM_RAW_CAP = 8.0f;
    /** Spirit Dive: the dive lends its spells 0.8 of its attack bonus instead of 0.5. */
    public static final float DIVE_SPELL_SHARE = 0.8f, OLD_SPELL_SHARE = 0.5f;

    private static double trust01(int trust) { return Math.max(0, Math.min(100, trust)) / 100.0; }
    public static double damage(int trust) { return 1.0 + MAX_DAMAGE_BONUS * trust01(trust); }
    public static int cooldown(int ticks, int trust) { return Math.max(1, (int) Math.round(ticks * (1.0 - MAX_COOLDOWN_CUT * trust01(trust)))); }
    public static float beamRaw(float base, boolean powered) { return Math.min(BEAM_RAW_CAP, base * (powered ? BEAM_BOOST_POWERED : BEAM_BOOST)); }
    public static float diveSpellBoost(float attackBonus) { return 1f + Math.max(0f, attackBonus) * DIVE_SPELL_SHARE; }
}
