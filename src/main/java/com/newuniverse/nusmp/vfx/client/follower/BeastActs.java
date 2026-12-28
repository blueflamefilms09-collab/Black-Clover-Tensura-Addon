package com.newuniverse.nusmp.vfx.client.follower;

import java.util.HashMap;
import java.util.Map;

/**
 * What the dragon and the wolf do with their whole body while they cast: every move is a row of acts on its ticks ("howl 2 36": it howls from tick 2 to tick 36), timed to where its magic breaks out. {@link BeastMotion} turns the sums into
 * joints with the feet on the ground. Read once, then a few sums a frame.
 */
final class BeastActs {
    private BeastActs() {}

    /** What an act moves: how far hips and shoulders sink and the trunk goes forward (pixels), neck, head and side (radians), jaw; each forepaw up, out and aside; the wings wide, down and folded in front; the tail up, aside and over the back; shaking, trembling, the trunk's own turn. */
    static final int HIPS = 0, FORE = 1, AHEAD = 2, LIFT = 3, HEAD = 4, YAW = 5, JAW = 6, UP_R = 7, UP_L = 8, OUT_R = 9, OUT_L = 10, SIDE_R = 11, SIDE_L = 12, WIDE = 13, FLAP = 14, WRAP = 15, TAIL = 16, CURL = 17, STING = 18, SHAKE = 19, TREMBLE = 20, TWIST = 21, SIZE = 22;

    private static final String[] NAMES = {"howl", "roar", "rear", "slam", "clawr", "clawl", "bite", "breath", "stab", "lash", "wide", "clap", "shake", "call", "low", "brace", "stomp", "stompl", "leap", "toss", "spin", "wrap", "fly"};

    private static final Map<String, String> ALL = Map.ofEntries(
            Map.entry("gleipnir_aurora_howl", "howl 12 54"),
            Map.entry("gleipnir_chain_lash", "toss 0 24, clawr 0 15"),
            Map.entry("gleipnir_chain_snap_nova", "brace 2 32, shake 12 30, rear 24 44, roar 38 68"),
            Map.entry("gleipnir_chain_web", "slam 0 26, brace 20 54"),
            Map.entry("gleipnir_fang_storm", "brace 0 20, spin 6 42"),
            Map.entry("gleipnir_fenrir_unleashed", "brace 0 20, shake 4 19, rear 13 36, howl 32 58"),
            Map.entry("gleipnir_frost_howl", "howl 1 38"),
            Map.entry("gleipnir_gjallar_howl", "breath 5 42 0.55"),
            Map.entry("gleipnir_glacial_claw", "clawr 1 16, clawl 9 25, clawr 18 35"),
            Map.entry("gleipnir_hunt_leap", "leap 0 16, slam 13 34 0.8"),
            Map.entry("gleipnir_ice_spear_rain", "call 1 30, toss 26 48"),
            Map.entry("gleipnir_iron_fang_bite", "bite 0 25"),
            Map.entry("gleipnir_lightning_maw", "breath 8 46"),
            Map.entry("gleipnir_ragnarok_bolts", "howl 0 24, stomp 18 32, stompl 28 42, stomp 38 52, stompl 48 64"),
            Map.entry("gleipnir_ragnarok_hunt", "slam 0 24, howl 20 74"),
            Map.entry("gleipnir_rending_pounce", "leap 0 16, clawr 7 24, clawl 7 24"),
            Map.entry("gleipnir_skolls_chase", "brace 0 12, bite 6 28"),
            Map.entry("gleipnir_snap", "brace 0 18, shake 3 17, rear 12 40"),
            Map.entry("gleipnir_spectral_lunge", "brace 0 14, bite 6 32"),
            Map.entry("gleipnir_storm_and_blizzard", "call 3 32, howl 28 78"),
            Map.entry("gleipnir_storm_fang", "bite 0 26, brace 21 38 0.6"),
            Map.entry("gleipnir_world_ending_howl", "low 0 34 0.8, howl 28 76"),
            Map.entry("primordial_age_coil", "lash 10 46, roar 34 74"),
            Map.entry("primordial_coal_spit", "breath 3 36 0.8"),
            Map.entry("primordial_crescent_guard", "wrap 2 46, brace 4 44 0.6, wide 40 53"),
            Map.entry("primordial_crossed_claws", "clawr 0 17, clawl 6 24, brace 20 38 0.6"),
            Map.entry("primordial_dead_crowns", "rear 6 38, roar 32 62"),
            Map.entry("primordial_first_fire_breath", "breath 8 70"),
            Map.entry("primordial_hoard_cleave", "lash 0 28, clawr 2 21"),
            Map.entry("primordial_hoard_warmth", "low 4 62, wide 18 50 0.5"),
            Map.entry("primordial_jaw_snare", "bite 3 24, toss 20 36 0.7, bite 28 48 0.8"),
            Map.entry("primordial_kindle_the_age", "breath 4 24 0.8, wide 18 56, call 22 54 0.7"),
            Map.entry("primordial_king_silencer", "roar 6 52"),
            Map.entry("primordial_last_ember", "low 1 32, wrap 4 32, rear 27 56, wide 28 60"),
            Map.entry("primordial_low_flight", "fly 0 32"),
            Map.entry("primordial_moonfall_bite", "bite 0 18, slam 16 40, brace 34 56 0.6"),
            Map.entry("primordial_nest_of_dusk", "slam 4 32, roar 24 56, low 52 88"),
            Map.entry("primordial_pearl_fang", "stab 1 30"),
            Map.entry("primordial_shard_flock", "wide 0 18, clap 8 34"),
            Map.entry("primordial_shed_hide", "low 0 14, shake 2 18, roar 12 40"),
            Map.entry("primordial_tail_reaper", "stab 2 42"),
            Map.entry("primordial_tidal_grip", "clawr 6 27, clawl 13 34, brace 28 54"),
            Map.entry("primordial_true_shape", "low 0 24, wrap 2 24, rear 18 54, roar 48 82"),
            Map.entry("primordial_wingclap", "clap 0 28, brace 24 44 0.7"));

    /** {act, from, to, how much} for each act of a move */
    private static final Map<String, float[][]> READ = new HashMap<>();
    static {
        ALL.forEach((move, says) -> {
            String[] parts = says.split(", ");
            float[][] rows = new float[parts.length][];
            for (int i = 0; i < rows.length; i++) {
                String[] w = parts[i].split(" ");
                rows[i] = new float[]{java.util.Arrays.asList(NAMES).indexOf(w[0]), Float.parseFloat(w[1]), Float.parseFloat(w[2]), w.length > 3 ? Float.parseFloat(w[3]) : 1f};
                if (rows[i][0] < 0) throw new IllegalStateException(move + ": " + w[0]);
            }
            READ.put(move, rows);
        });
    }
    static java.util.Set<String> moves() { return READ.keySet(); }
    /** Null: the move has no acts. */
    static float[][] of(String move) { return READ.get(move); }

    /** Adds what the acts of a move ask for at a moment to {@code c}. */
    static void at(float[][] rows, float t, float share, float[] c) {
        for (float[] r : rows) if (t > r[1] && t < r[2]) act((int) r[0], (t - r[1]) / (r[2] - r[1]), r[3] * share, t, c);
    }

    private static void act(int act, float x, float k, float t, float[] c) {
        switch (NAMES[act]) {
            case "howl" -> {
                float in = up(x, 0f, 0.1f, 0.12f, 0.25f) * k, e = up(x, 0.1f, 0.26f, 0.82f, 1f) * k;
                c[HIPS] += 5f * e; c[FORE] += 3f * in - 2f * e; c[LIFT] += 1.0f * e - 0.45f * in; c[HEAD] += 0.35f * e; c[JAW] += 0.7f * e; c[TREMBLE] += 0.6f * e; c[WIDE] += 0.5f * e; c[TAIL] -= 0.1f * e;
            }
            case "roar" -> {
                float in = up(x, 0f, 0.14f, 0.2f, 0.3f) * k, e = up(x, 0.2f, 0.31f, 0.84f, 1f) * k;
                c[AHEAD] += 3.5f * e - 3.5f * in; c[HIPS] += 2.5f * in; c[FORE] += 3.5f * e - 2f * in; c[LIFT] += 0.45f * in - 0.5f * e; c[HEAD] += 0.5f * e; c[JAW] += 0.95f * e; c[WIDE] += 0.9f * e; c[TREMBLE] += e; c[TAIL] += 0.35f * e;
                c[YAW] += 0.3f * e * (float) Math.sin((x - 0.3f) * 9f);
            }
            case "rear" -> rear(up(x, 0f, 0.3f, 0.72f, 1f) * k, t, c);
            case "slam" -> {
                rear(up(x, 0f, 0.42f, 0.48f, 0.62f) * k, t, c);
                float e = up(x, 0.52f, 0.62f, 0.74f, 1f) * k;
                c[FORE] += 7f * e; c[HIPS] += 1f * e; c[AHEAD] += 3f * e; c[LIFT] -= 0.1f * e; c[HEAD] += 0.3f * e; c[JAW] += 0.5f * e; c[FLAP] += 0.5f * e; c[TAIL] += 0.3f * e;
            }
            case "clawr" -> claw(UP_R, 1f, x, k, c);
            case "clawl" -> claw(UP_L, -1f, x, k, c);
            case "bite" -> {
                float in = up(x, 0f, 0.24f, 0.34f, 0.48f) * k, e = up(x, 0.36f, 0.48f, 0.62f, 1f) * k;
                c[AHEAD] += 7f * e - 5f * in; c[HIPS] += 3.5f * in - 0.5f * e; c[FORE] += 3f * e - 1f * in; c[LIFT] += 0.5f * in - 0.42f * e; c[HEAD] += 0.15f * e; c[JAW] += 1.0f * up(x, 0.08f, 0.28f, 0.45f, 0.52f) * k; c[WIDE] += 0.6f * e; c[TAIL] += 0.3f * e;
                c[YAW] += 0.35f * k * up(x, 0.55f, 0.62f, 0.8f, 1f) * (float) Math.sin(x * 50f);                   // it shakes what it has caught
            }
            case "breath" -> {
                float in = up(x, 0f, 0.15f, 0.2f, 0.29f) * k, e = up(x, 0.2f, 0.29f, 0.88f, 1f) * k;
                c[AHEAD] += 2.5f * e - 4.5f * in; c[HIPS] += 3.5f * in; c[FORE] += 2f * e - 3.5f * in; c[LIFT] += 0.6f * in - 0.25f * e; c[HEAD] += 0.2f * e - 0.25f * in; c[JAW] += 0.9f * e; c[WIDE] += 0.95f * in + 0.6f * e; c[TREMBLE] += 0.7f * e; c[TAIL] += 0.25f * e;
            }
            case "stab" -> {
                float e = up(x, 0f, 0.32f, 0.62f, 1f) * k, hit = up(x, 0.36f, 0.46f, 0.6f, 0.85f) * k;
                c[STING] += 0.72f * e + 0.38f * hit; c[FORE] += 4f * e + 2f * hit; c[HIPS] -= 1f * e; c[LIFT] += 0.2f * e - 0.3f * hit; c[AHEAD] += 3f * hit - 2f * e; c[JAW] += 0.6f * hit; c[WIDE] += 0.7f * e;
            }
            case "lash" -> {
                float s = up(x, 0.32f, 0.5f, 0.66f, 1f) * 1.25f * k - up(x, 0f, 0.22f, 0.3f, 0.45f) * k;
                c[CURL] += s; c[TWIST] -= 0.35f * s; c[YAW] -= 0.5f * s; c[HIPS] += 2f * Math.abs(s); c[FORE] += 1.5f * Math.abs(s); c[WIDE] += 0.4f * Math.abs(s);
            }
            case "wide" -> { float e = up(x, 0f, 0.25f, 0.75f, 1f) * k; c[WIDE] += 1.1f * e; c[FORE] -= 2.5f * e; c[LIFT] += 0.25f * e; }
            case "clap" -> {
                float in = up(x, 0f, 0.34f, 0.42f, 0.54f) * k, e = up(x, 0.43f, 0.53f, 0.66f, 1f) * k;
                c[WIDE] += 1.2f * in + 0.6f * e; c[FLAP] += 1.15f * e - 0.45f * in; c[FORE] += 5f * e - 5f * in; c[HIPS] += 2.5f * in; c[AHEAD] += 3f * e - 2f * in; c[LIFT] += 0.25f * in - 0.25f * e; c[HEAD] += 0.2f * e; c[JAW] += 0.7f * e;
            }
            case "shake" -> { float e = up(x, 0f, 0.2f, 0.8f, 1f) * k; c[SHAKE] += e; c[FORE] += 1.5f * e; }
            case "call" -> {
                float e = up(x, 0f, 0.22f, 0.78f, 1f) * k;
                c[LIFT] += 0.6f * e; c[HEAD] += 0.2f * e; c[JAW] += 0.3f * e; c[UP_R] += 11f * e; c[OUT_R] += 8f * e; c[FORE] -= 3.5f * e; c[HIPS] += 2f * e; c[YAW] += 0.2f * e * (float) Math.sin(x * 8f);
            }
            case "low" -> { float e = up(x, 0f, 0.3f, 0.75f, 1f) * k; c[HIPS] += 7.5f * e; c[FORE] += 8.5f * e; c[LIFT] -= 0.25f * e; c[HEAD] += 0.25f * e; c[CURL] += 0.75f * e; c[AHEAD] -= 1.5f * e; }
            case "brace" -> { float e = up(x, 0f, 0.25f, 0.72f, 1f) * k; c[HIPS] += 2.5f * e; c[FORE] += 5.5f * e; c[AHEAD] -= 3f * e; c[LIFT] -= 0.3f * e; c[HEAD] += 0.4f * e; c[JAW] += 0.2f * e; c[TAIL] += 0.4f * e; c[WIDE] += 0.3f * e; c[TREMBLE] += 0.35f * e; }
            case "stomp" -> stomp(UP_R, x, k, c);
            case "stompl" -> stomp(UP_L, x, k, c);
            case "leap" -> {
                float in = up(x, 0f, 0.3f, 0.36f, 0.52f) * k, e = up(x, 0.38f, 0.56f, 0.7f, 1f) * k;
                c[HIPS] += 7f * in; c[FORE] += 5f * in - 6f * e; c[AHEAD] += 6f * e - 3f * in; c[LIFT] += 0.1f * in; c[TAIL] += 0.5f * e; c[JAW] += 0.4f * e;
            }
            case "toss" -> {
                float s = up(x, 0.3f, 0.44f, 0.56f, 1f) * k - up(x, 0f, 0.2f, 0.28f, 0.42f) * k;
                c[YAW] += 1.0f * s; c[TWIST] += 0.2f * s; c[AHEAD] += 3f * s; c[LIFT] += 0.25f * Math.abs(s); c[FORE] += 1.5f * Math.abs(s); c[CURL] -= 0.35f * s;
            }
            case "spin" -> {
                float e = up(x, 0f, 0.2f, 0.85f, 1f) * k, w = (float) Math.sin(t * 1.3f);
                c[HIPS] += 3f * e; c[FORE] += 2f * e; c[CURL] += 1.1f * e; c[YAW] += 0.7f * e; c[UP_R] += e * Math.max(0f, w) * 9f; c[OUT_R] += e * Math.max(0f, w) * 7f; c[SIDE_R] += e * 0.5f; c[UP_L] += e * Math.max(0f, -w) * 9f; c[OUT_L] += e * Math.max(0f, -w) * 7f; c[SIDE_L] += e * 0.5f;
            }
            case "wrap" -> { float e = up(x, 0f, 0.22f, 0.78f, 1f) * k; c[WRAP] += e; c[LIFT] -= 0.15f * e; }
            case "fly" -> {
                float e = up(x, 0f, 0.2f, 0.78f, 1f) * k;
                c[WIDE] += 1.1f * e; c[FLAP] += 0.75f * e * (float) Math.sin(t * 0.75f); c[LIFT] -= 0.45f * e; c[HEAD] += 0.45f * e; c[AHEAD] += 3f * e; c[TAIL] += 0.2f * e; c[JAW] += 0.4f * e;
            }
            default -> { }
        }
    }
    /** Up on its hind legs, the forepaws beating the air. */
    private static void rear(float e, float t, float[] c) {
        float w = (float) Math.sin(t * 0.55f);
        c[HIPS] += 4f * e; c[FORE] -= 13f * e; c[AHEAD] -= 5f * e; c[LIFT] += 0.1f * e; c[JAW] += 0.55f * e; c[WIDE] += 0.9f * e; c[TAIL] += 0.3f * e;
        c[UP_R] += (16f + 2.5f * w) * e; c[UP_L] += (16f - 2.5f * w) * e; c[OUT_R] += (6f - 2f * w) * e; c[OUT_L] += (6f + 2f * w) * e;
    }
    /** One forepaw drawn high and aside, then across and down. */
    private static void claw(int paw, float side, float x, float k, float[] c) {
        float in = up(x, 0f, 0.3f, 0.36f, 0.5f) * k, e = up(x, 0.36f, 0.5f, 0.62f, 1f) * k;
        c[paw] += 17f * in + 5f * e; c[paw + 2] += 4f * in + 11f * e; c[paw + 4] += 0.65f * in - 0.6f * e;
        c[FORE] += 2.5f * e - 6f * in; c[HIPS] += 2f * in; c[AHEAD] += 4f * e - 2f * in; c[LIFT] += 0.2f * in - 0.2f * e; c[YAW] += side * (0.25f * in - 0.4f * e); c[TWIST] += side * (0.12f * in - 0.16f * e); c[JAW] += 0.4f * e; c[WIDE] += 0.45f * (in + e);
    }
    private static void stomp(int paw, float x, float k, float[] c) {
        float in = up(x, 0f, 0.35f, 0.42f, 0.56f) * k, e = up(x, 0.48f, 0.58f, 0.68f, 1f) * k;
        c[paw] += 14f * in; c[paw + 2] += 6f * in + 2f * e; c[FORE] += 4f * e - 4f * in; c[LIFT] += 0.35f * in; c[HEAD] += 0.15f * in; c[JAW] += 0.45f * in; c[TAIL] += 0.2f * e;
    }
    private static float smooth(float x) { x = Math.max(0f, Math.min(1f, x)); return x * x * (3f - 2f * x); }
    private static float up(float x, float a, float b, float c, float d) { return smooth((x - a) / (b - a)) * (1f - smooth((x - c) / (d - c))); }
}
