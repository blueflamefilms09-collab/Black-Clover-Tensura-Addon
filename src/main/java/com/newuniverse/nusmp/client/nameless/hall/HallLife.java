package com.newuniverse.nusmp.client.nameless.hall;

import java.util.function.Consumer;

import static com.newuniverse.nusmp.client.ui.art.ArtInk.*;

/**
 * What the dragon does by himself: how the hall wakes up when it opens, and the small things he does while he waits (drums his claws, sneezes smoke, shakes his wings, yawns, tilts his head).
 * All of it follows from the time alone, so it is the same on every computer. Pure numbers, no game class.
 */
final class HallLife {
    /** Seconds until the words are there. */
    static final double BOOT = 3.7;
    static final int NONE = -1, TAP = 0, SNEEZE = 1, FLUTTER = 2, TILT = 3, YAWN = 4;
    /** Seconds between two of the small things. */
    static final double SLOT = 5.5;
    private static final int[] ORDER = {TAP, SNEEZE, FLUTTER, TILT, TAP, YAWN, FLUTTER, SNEEZE};
    private static final double[] LENGTH = {2.0, 1.7, 1.5, 2.6, 2.8};

    /** Told once at the right moment: rumble, candle, wing, stand, tap, sneeze, flutter, breath. */
    Consumer<String> cue = s -> { };
    // the wake-up, each 0 to 1
    float eyes, room, head, wings, words;
    // now: claws lifted 0 to 1, his wings up and folded in degrees, his head up (-) or down (+) and tilted, his mouth open, his eyes shut, how hard he blows
    /** True for the one step in which his wings beat hard. */
    boolean gust;
    final float[] claw = new float[6];
    float lift, late, fold, nod, tilt, jaw, blow;
    boolean shut;
    /** A guest (Miren, Asta, Noelle) instead of the dragon: no wings, smoke or sneezes; both arms up 0 to 1, the right hand waving 0 to 1, the hair in the wind in degrees. */
    boolean guest;
    float up, wave, hair;
    private double before = -1;

    private static float bump(double x) { return x <= 0 || x >= 1 ? 0 : sin(x * Math.PI); }
    private boolean at(double t, double when) { return before < when && t >= when; }
    static float candle(double t, int i) { return smooth((float) ((t - .85 - .24 * i) / .2)); }
    static float stand(double since, int i) { return smooth((float) ((since - .13 * i) / .55)); }
    /** What he does at second {@code t} after the wake-up, and how far he is (0 to 1), as act + progress; NONE between two things. */
    static double act(double t) {
        if (t < 0) return NONE; int a = ORDER[(int) (t / SLOT) % ORDER.length]; double q = (t % SLOT - 1.4) / LENGTH[a]; return q <= 0 || q >= 1 ? NONE : a + q;
    }
    private static float beat(double t) {      // two strong beats when his wings open, then only his breath
        return t < 1.3 || t > 3.9 ? 0 : 19 * sin((t - 1.9) * 5.2) * bump((t - 1.3) / 2.6);
    }

    /** {@code t}: seconds since the hall opened; {@code busy}: he is giving a skill and does nothing else. */
    void step(double t, boolean busy) {
        if (t < before) before = t;
        eyes = smooth((float) ((t - .3) / .45)); room = .05f + .95f * smooth((float) ((t - .85) / 1.5)); head = smooth((float) ((t - 1.0) / 1.2)); float o = clamp((float) ((t - 1.3) / 1.0)); wings = 1 - (1 - o) * (1 - o) * (1 - o); words = smooth((float) ((t - 3.1) / .55));
        double w = t - BOOT, a = busy ? NONE : act(w), q = a < 0 ? 0 : a - Math.floor(a); int what = a < 0 ? NONE : (int) a; float air = sin(t * 1.15), stir = 0, stirLate = 0;
        nod = 34 * (1 - head); tilt = jaw = 0; shut = false; blow = air < 0 && Math.cos(t * 1.15) < 0 && t > BOOT ? .35f : 0; for (int i = 0; i < 6; i++) claw[i] = 0;
        if (t > 2.35 && t < 3.0) { float b = bump((t - 2.35) / .65); jaw = .8f * b; nod -= 9 * b; blow = 1; }
        switch (what) {
            case TAP -> { int hand = (int) (w / SLOT) % 16 < 8 ? 3 : 0; for (int k = 0; k < 3; k++) { double p = q * 3.4 - k * .17; claw[hand + (hand == 0 ? 2 - k : k)] = p < 0 || p >= 3 ? 0 : bump((p % 1) / .42); } }
            case SNEEZE -> { shut = q > .22 && q < .72; float in = bump(Math.min(1, q / .45)), out = bump((q - .42) / .4); nod += -13 * in + 21 * out; jaw = .5f * in + .35f * out; if (q > .43 && q < .62) blow = 3; stir = 5 * out; stirLate = 7 * out; }
            case FLUTTER -> { float e = bump(q); stir = 7 * e * sin(q * 27); stirLate = 11 * e * sin(q * 27 - 1.1); }
            case TILT -> { tilt = 13 * bump(q) * (w % 11 < 5.5 ? 1 : -1); }
            case YAWN -> { float e = bump(q); jaw = 1.5f * e * e; nod -= 15 * e; shut = q > .25 && q < .7; stir = 12 * e; stirLate = 17 * e; if (q > .72 && q < .85) blow = .8f; }
            default -> { }
        }
        lift = 2.2f * sin(t * 1.15 - .5) + beat(t) + stir - 42 * (1 - wings); late = 3.4f * sin(t * 1.15 - 1.1) + 1.25f * beat(t - .13) + stirLate - 58 * (1 - wings); fold = 5 + 2.5f * sin(t * .5) + 74 * (1 - wings);
        if (guest) guest(t, what, (float) q);
        if (at(t, .3)) cue.accept("rumble"); for (int i = 0; i < 3; i++) if (at(t, .85 + .24 * i)) cue.accept("candle"); gust = !guest && (at(t, 1.75) || at(t, 2.95)); if (gust) cue.accept("wing"); if (!guest && at(t, 2.35)) cue.accept("breath");
        if (what >= 0) { double s = t - q * LENGTH[what]; if (what == TAP) { for (int r = 0; r < 3; r++) for (int k = 0; k < 3; k++) if (at(t, s + LENGTH[TAP] * (r + .42 + k * .17) / 3.4)) cue.accept("tap"); } else if (guest) { if (what == YAWN && at(t, s + .4)) cue.accept("flutter"); } else if (what == SNEEZE && at(t, s + LENGTH[SNEEZE] * .43)) cue.accept("sneeze"); else if (what == FLUTTER && at(t, s + .1)) cue.accept("flutter"); else if (what == YAWN && at(t, s + .5)) cue.accept("breath"); }
        before = t;
    }
    /** The same moments for a person: a wave when the hall is awake, a look up at the moon, wind in the hair, a long stretch. */
    private void guest(double t, int what, float q) {
        float e = what < 0 ? 0 : bump(q), wide = what < 0 ? 0 : smooth(Math.min(1, q * 3.5f)) * smooth(Math.min(1, (1 - q) * 3.5f)); nod = 26 * (1 - head); jaw = blow = up = 0; shut = t < 1.5;
        wave = smooth((float) ((t - 2.2) / .4)) * (1 - smooth((float) ((t - 3.7) / .45))); hair = 2.5f * sin(t * 1.15 - 1);
        switch (what) { case SNEEZE -> { nod = -20 * wide; tilt = 5 * wide; } case FLUTTER -> hair += 13 * wide + 5 * wide * sin(t * 6); case YAWN -> { up = wide; nod = -13 * wide; shut = q > .2 && q < .78; } case TAP -> nod = 3 * e; default -> { } }
    }
}
