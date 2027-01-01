package com.newuniverse.nusmp.relics.djinn.weapon;

import com.newuniverse.nusmp.anim.CastAnim;

import java.util.Map;

/**
 * 5.25.0: which body clip (cast.animation.json, tools/gen_cast_animations.py --append-djinn) a Djinn weapon act plays (pure). The server picks the name, every client that sees the bearer plays it
 * ({@link CastAnim#play}: one small packet to the players tracking the bearer, at most once per act, so at most one per 8 ticks and in practice one per cooldown).
 */
public final class DjinnAnim {
    private DjinnAnim() {}

    /** The clip names added in 5.25.0 (all in cast.animation.json). */
    public static final String THRUST = "djinn_thrust", SLASH = "djinn_slash", SPIN = "djinn_spin", SLAM = "djinn_slam", RAISE = "djinn_raise", DASH = "djinn_dash",
            EXTREME_CHARGE = "djinn_extreme_charge", EXTREME_RELEASE = "djinn_extreme_release";

    /** The twelve first acts and the Belial acts, by key. */
    private static final Map<String, String> BY_KEY = Map.ofEntries(
            Map.entry("thunder_throw", THRUST), Map.entry("judgement_step", DASH), Map.entry("sun_cleave", SLASH), Map.entry("ember_wall", SLAM),
            Map.entry("tide_spear", THRUST), Map.entry("frost_surge", RAISE), Map.entry("cyclone_sweep", SPIN), Map.entry("updraft_leap", DASH),
            Map.entry("bloom_heal", RAISE), Map.entry("thorn_snare", RAISE), Map.entry("titan_slam", SLAM), Map.entry("rock_breaker", SLAM),
            Map.entry("resonance_wave", RAISE), Map.entry("dissonance", SPIN), Map.entry("ember_rush", DASH), Map.entry("brand", THRUST),
            Map.entry("dawn_arrow", THRUST), Map.entry("radiant_burst", RAISE), Map.entry("chain_lightning", RAISE), Map.entry("storm_pillars", RAISE),
            Map.entry("crescent_wind", SLASH), Map.entry("heavenly_dash", DASH), Map.entry("abyssal_reap", SLASH), Map.entry("drowning_pull", SPIN),
            Map.entry("spirit_sever", SLASH), Map.entry("exile", SLASH), Map.entry("belior_zakera", RAISE));

    /** The clip for an act: its own row, else by the shape of a generic act (null kind = a slash). */
    public static String forAct(String key, ActLibrary.Kind kind) {
        String own = BY_KEY.get(key);
        if (own != null) return own;
        if (kind == null) return SLASH;
        return switch (kind) {
            case BEAM -> THRUST;
            case CONE -> SLASH;
            case NOVA -> SPIN;
            case DASH -> DASH;
            case WALL -> SLAM;
            default -> RAISE;                                                                  // pillars, chain, heal, pull, shield: a hand raised to cast
        };
    }
}
