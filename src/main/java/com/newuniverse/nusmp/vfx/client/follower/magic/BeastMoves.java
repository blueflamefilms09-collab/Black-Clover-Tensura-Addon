package com.newuniverse.nusmp.vfx.client.follower.magic;

import java.util.Map;

/** How the magic of a move is fitted to a caster with an animal's body: {how much wider, how much higher, up to which radius, up and forward at the mouth or the paws, how far out that has worn off, only what is above this height}. */
public final class BeastMoves {
    private BeastMoves() {}

    private static final Map<String, float[]> ALL = Map.ofEntries(
            Map.entry("primordial_first_fire_breath", new float[]{1, 1, 1, 0.62f, 1.35f, 8, 1}),
            Map.entry("primordial_coal_spit", new float[]{1, 1.25f, 1, 0.5f, 0.6f, 6, -1}),
            Map.entry("primordial_king_silencer", new float[]{1.2f, 1.25f, 2, 0, 0.4f, 6, -1}),
            Map.entry("primordial_crescent_guard", new float[]{1.75f, 1.3f, 1.4f, 0, 0.4f, 5, -1}),
            Map.entry("primordial_shed_hide", new float[]{1.5f, 1.3f, 1.8f, 0, 0.3f, 5, -1}),
            Map.entry("primordial_last_ember", new float[]{1.65f, 1.35f, 1.7f, 0, 0, 5, -1}),
            Map.entry("primordial_kindle_the_age", new float[]{1, 1, 1, 0, 1.5f, 7, -1}),
            Map.entry("primordial_hoard_warmth", new float[]{1, 1, 1, 0, 0.9f, 6, -1}),
            Map.entry("primordial_pearl_fang", new float[]{1, 1, 1, 0.1f, 0.6f, 6, -1}),
            Map.entry("gleipnir_gjallar_howl", new float[]{1, 1, 1, 0.5f, 0.95f, 8, -1}),
            Map.entry("gleipnir_aurora_howl", new float[]{2.6f, 1, 1.4f, 0, 0, 5, -1}),
            Map.entry("gleipnir_iron_fang_bite", new float[]{1, 1, 1, 0.25f, 0.9f, 6, -1}),
            Map.entry("gleipnir_rending_pounce", new float[]{1, 1, 1, 0.05f, 0.6f, 6, -1}),
            Map.entry("gleipnir_glacial_claw", new float[]{1, 1, 1, 0, 0.8f, 6, -1}),
            Map.entry("gleipnir_chain_lash", new float[]{1, 1, 1, 0, 0.5f, 6, -1}),
            Map.entry("gleipnir_snap", new float[]{1.4f, 1.1f, 1.2f, 0, 0, 5, -1}));

    /** Null: the move fits as it is. */
    public static float[] of(String move) { return ALL.get(move); }
}
