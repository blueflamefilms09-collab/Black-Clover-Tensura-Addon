package com.newuniverse.nusmp.core.magic.grimoire;

/**
 * Where a carried grimoire is, and how open it is, as pure maths (no Minecraft imports, unit-tested): dormant at the right hip, summoned in front of
 * the right hand, and the smooth trip between the two. Also the page-flip curve played when the owner switches spells.
 *
 * <p>Positions are in the owner's body frame, in blocks from their feet: {@code right}, {@code up}, {@code forward}. Rotations are
 * degrees relative to the body yaw (0 = cover facing forward, -90 = cover facing out to the right).
 */
public final class GrimoireCarry {
    /** Ticks for the hip -> hand (summon) and hand -> hip (stow) trip. */
    public static final float TRAVEL_TICKS = 12f;

    /** One placement of the book. */
    public record Pose(float right, float up, float forward, float yaw, float pitch, float roll, float scale) {
        /** The same place on a body {@code k} times as tall. */
        public Pose sized(float k) { return new Pose(right * k, up * k, forward * k, yaw, pitch, roll, scale * k); }
    }

    /** How big an open book is for everybody who looks at its owner, third person included ({@code HAND}'s 1.6 is what the owner's own view needs: from outside it was as wide as two bodies). */
    public static final float OUTSIDE = 0.85f;

    /** A book of {@code scale} on its way between hip and hand, as it is seen from outside. {@code setting}: visual.grimoireOpenSize. */
    public static float seenFromOutside(float scale, float setting) { return HIP.scale + (scale - HIP.scale) * (OUTSIDE * setting - HIP.scale) / (HAND.scale - HIP.scale); }

    /** Dormant: hanging against the right hip / thigh, cover out to the side, slightly tilted, smaller. */
    public static final Pose HIP = new Pose(0.27f, 0.53f, 0.0f, -90f, 0f, -8f, 0.84f);          // 1.27.0: tucked against the torso (was right 0.42, up 0.55; 0.29 had put it out to clear the leg)
    /** Dormant while sneaking (the hips drop). */
    public static final Pose HIP_SNEAK = new Pose(0.27f, 0.39f, -0.1f, -90f, 0f, -8f, 0.84f);   // 1.27.0: was right 0.42, up 0.41
    /** Summoned: beside the owner's right side, open and tilted steeply so its pages face up at them. */
    // 0.36: floats low beside the owner, lying open at a steep tilt (pages up toward the owner, reclining away), after the
    // owner's floating-grimoire references; 0.29's upright pose in front of the hand was (0.6, 1.12, 0.9, 15, -10, 0)
    // 0.38: the 0.36 numbers turned the pages outward (yaw +28 swings the reading side away from the owner) and the 1.13-block-wide
    // book sat on the right arm, so in third person it read as a flat card stuck to the hand, facing the camera. Now it hovers in
    // front of the right shoulder, clear of the body, turned in toward the owner and leaning back like a lectern: the same
    // relation to the eye as the first-person book (right 0.75, down 0.42, yaw -18, pitch +22, scale 1.6), seen from outside.
    // 0.36 was (0.78, 0.82, 0.5, 28, 55, -10, 1.7).
    public static final Pose HAND = new Pose(0.62f, 0.92f, 0.85f, -20f, 28f, 0f, 1.6f);
    /** Summoned while sneaking. */
    public static final Pose HAND_SNEAK = new Pose(0.62f, 0.72f, 0.85f, -20f, 28f, 0f, 1.6f);

    /** 7.41.0, an NPC that reads: open in the middle, just above both forearms, half as large as a player's summoned book so the face stays free. */
    public static final Pose READ = new Pose(0f, 1.16f, 0.62f, 0f, 40f, 0f, 0.8f);

    private GrimoireCarry() {}

    /** Ease-in-out cubic over {@link #TRAVEL_TICKS}: 0 at the start of the trip, 1 on arrival. */
    public static float travel(float age) {
        float t = age / TRAVEL_TICKS;
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    /** Linear blend of two poses ({@code t} 0 = a, 1 = b). A little lift in the middle so the book arcs up out of the hip. */
    public static Pose blend(Pose a, Pose b, float t) {
        float arc = 0.18f * (float) Math.sin(Math.PI * t);
        return new Pose(lerp(a.right, b.right, t), lerp(a.up, b.up, t) + arc, lerp(a.forward, b.forward, t),
                lerp(a.yaw, b.yaw, t), lerp(a.pitch, b.pitch, t), lerp(a.roll, b.roll, t), lerp(a.scale, b.scale, t));
    }

    /** The book's pose {@code age} ticks after a summon ({@code toHand}) or a stow (not {@code toHand}). */
    public static Pose trip(boolean toHand, float age, boolean sneaking) {
        Pose hip = sneaking ? HIP_SNEAK : HIP, hand = sneaking ? HAND_SNEAK : HAND;
        float t = travel(age);
        return toHand ? blend(hip, hand, t) : blend(hand, hip, t);
    }

    // ---------------------------------------------------------------- smooth crouch (5.8.1)
    /** Ticks a crouch takes to move a floating book between its standing and crouching pose (before 5.8.1 it jumped at once, which read as glitching when shift is used as a modifier key). */
    public static final float SNEAK_TICKS = 4f;

    /** Straight blend of two poses ({@code t} 0 = a, 1 = b), no lift. */
    public static Pose mix(Pose a, Pose b, float t) {
        return new Pose(lerp(a.right, b.right, t), lerp(a.up, b.up, t), lerp(a.forward, b.forward, t),
                lerp(a.yaw, b.yaw, t), lerp(a.pitch, b.pitch, t), lerp(a.roll, b.roll, t), lerp(a.scale, b.scale, t));
    }

    /** The dormant pose for a crouch amount 0 (standing) .. 1 (crouching). */
    public static Pose hip(float sneak) { return mix(HIP, HIP_SNEAK, clamp01(sneak)); }

    /** The summoned pose for a crouch amount 0 (standing) .. 1 (crouching). */
    public static Pose hand(float sneak) { return mix(HAND, HAND_SNEAK, clamp01(sneak)); }

    /** {@link #trip(boolean, float, boolean)} with a smooth crouch amount (0..1) instead of a yes / no. */
    public static Pose trip(boolean toHand, float age, float sneak) {
        return trip(toHand, age, hip(sneak), hand(sneak));
    }

    public static Pose trip(boolean toHand, float age, Pose hip, Pose hand) {
        float t = travel(age);
        return toHand ? blend(hip, hand, t) : blend(hand, hip, t);
    }

    /** Moves a crouch amount towards 1 (crouching) or 0 over {@link #SNEAK_TICKS}; {@code dt} is the ticks since the last call, a bad or huge gap snaps to the target. */
    public static float sneakStep(float current, boolean sneaking, float dt) {
        float target = sneaking ? 1f : 0f;
        if (!(dt > 0f) || dt > 3f * SNEAK_TICKS) return target;
        float step = dt / SNEAK_TICKS;
        return current < target ? Math.min(target, current + step) : Math.max(target, current - step);
    }

    /** How close and how far a player can hold the open book in their own view, times the usual place. */
    public static final float NEAREST = 0.6f, FURTHEST = 3f;

    /** One tick of pushing the book away (way 1) or pulling it in (way -1): 3 % a tick, whole percents, inside the limits. */
    public static float nudge(float distance, int way) {
        int step = way * Math.max(1, Math.round(distance * 3f));
        return Math.max(NEAREST, Math.min(FURTHEST, (Math.round(distance * 100) + step) / 100f));
    }

    private static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }

    static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    // ---------------------------------------------------------------- opening into the V (0.23)
    /** Opening steps of the summoned book (matches GrimoireBookPlan.OPEN_STEPS) and ticks per step. */
    public static final int OPEN_STEPS = 3;
    public static final float OPEN_STEP_TICKS = 2f;
    /** On a stow the book first closes in front of the hand (this many ticks), then floats back to the hip. */
    public static final float CLOSE_TICKS = OPEN_STEPS * OPEN_STEP_TICKS;

    /** Opening step {@code age} ticks after the summon: 0 (closed) while it travels, then 1, 2, 3 (fully open V). */
    public static int openStep(float age) {
        float since = age - TRAVEL_TICKS;
        if (since < 0f) return 0;
        return Math.min(OPEN_STEPS, 1 + (int) (since / OPEN_STEP_TICKS));
    }

    /** Opening step {@code back} ticks after a stow: 3, 2, 1 while it closes, then 0 (closed, travelling home). */
    public static int closeStep(float back) {
        if (back < 0f) return OPEN_STEPS;
        if (back >= CLOSE_TICKS) return 0;
        return OPEN_STEPS - (int) (back / OPEN_STEP_TICKS);
    }

    /**
     * Heading of a turning page inside the open book, in degrees in the book's X/Z plane (page runs along (cos, sin) from the
     * spine): it starts on the right-hand page block ({@code -openDeg}), swings through the reader's side (-90) and lands on the
     * left-hand block ({@code -(180 - openDeg)}); {@code reverse} turns it back the other way.
     */
    public static float pageHeading(int k, float age, float openDeg, boolean reverse) {
        float t = pageAngle(k, age) / FLIP_MAX_DEG;
        if (reverse) t = 1f - t;
        return -openDeg - t * (180f - 2f * openDeg);
    }

    // ---------------------------------------------------------------- page flip
    /** Pages turned per spell switch. */
    public static final int FLIP_PAGES = 3;
    /** Ticks one page takes to turn. */
    public static final float FLIP_TICKS = 6f;
    /** Ticks between one page starting and the next. */
    public static final float FLIP_STAGGER = 2.2f;
    /** Furthest a page swings, in degrees, before it fades out. */
    public static final float FLIP_MAX_DEG = 170f;

    /** How long a whole flip lasts. */
    public static float flipDuration() { return (FLIP_PAGES - 1) * FLIP_STAGGER + FLIP_TICKS; }

    /** Progress 0..1 of page {@code k} at {@code age} ticks into the flip (0 before it starts, 1 once turned). */
    public static float pageProgress(int k, float age) {
        float t = (age - k * FLIP_STAGGER) / FLIP_TICKS;
        return t <= 0f ? 0f : t >= 1f ? 1f : t;
    }

    /** Hinge angle of page {@code k} in degrees: a quick ease-out swing from 0 (lying on the cover) to {@link #FLIP_MAX_DEG}. */
    public static float pageAngle(int k, float age) {
        float t = pageProgress(k, age);
        float u = 1f - t;
        return FLIP_MAX_DEG * (1f - u * u);
    }

    /** Extra bend of the page's outer half, in degrees: the free edge lags behind mid-turn, then catches up. */
    public static float pageBend(int k, float age) {
        return -28f * (float) Math.sin(Math.PI * pageProgress(k, age));
    }

    /** Opacity of page {@code k}: fades in as it lifts and out as it lands, so the flip never pops. */
    public static float pageAlpha(int k, float age) {
        float t = pageProgress(k, age);
        if (t <= 0f || t >= 1f) return 0f;
        return Math.min(1f, Math.min(t / 0.15f, (1f - t) / 0.25f));
    }
}
