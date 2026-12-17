package com.newuniverse.nusmp.client.gacha;

/**
 * Why (ART-2): the sway of the follower tails (winterfang, fenrir). Pure maths, no Minecraft classes: a slow idle wag plus a swing that follows the walk, in radians about the tail root.
 * Cost: two sines per follower per frame, only for followers in view that have a tail.
 */
public final class GachaTailSway {
    private GachaTailSway() {}

    /** Idle wag amplitude and walk swing amplitude (radians), capped so a tail never leaves the body's silhouette by much. */
    public static final float IDLE = 0.12f, WALK = 0.30f, MAX = 0.45f;

    /** The yaw of the tail group: {@code age} in ticks (with partial), {@code limb} the walk phase, {@code limbAmt} the walk speed 0..1. */
    public static float yaw(float age, float limb, float limbAmt) {
        float amt = Math.max(0f, Math.min(1f, limbAmt));
        float a = (float) Math.sin(age * 0.14f) * IDLE + (float) Math.sin(limb * 0.6662f) * WALK * amt;
        return Math.max(-MAX, Math.min(MAX, a));
    }

    /** True for the cards whose body parts are a tail (their x_body group holds tail cubes only). */
    public static boolean hasTail(String cardId) { return cardId.equals("winterfang") || cardId.equals("fenrir"); }

    /** The tail root in vanilla units relative to the body pivot, in blocks (x, y, z): geo (0, 12, 3.5). */
    public static float[] root() { return new float[]{0f, 12f / 16f, 3.5f / 16f}; }
}
