package com.newuniverse.nusmp.vfx.client;

import org.joml.Vector3f;

/**
 * The flag sword of the Weapon rule: a layered blade (white core, red edges, a raised red ridge), winged blue guard with gold tips, a raised gold star and a striped grip. Only boxes through {@link OrderMesh},
 * so tools/neworder/sword_from_java.py can draw the very same shapes offline. At most {@link #QUADS} faces seen at once, {@link #LITE_QUADS} without the trim.
 */
public final class FlagSword {
    private FlagSword() {}

    public static final int BOXES = 29, QUADS = BOXES * 3, LITE_QUADS = (BOXES - 4) * 3;
    private static final int RED = 0xFFD6182B, WHITE = 0xFFF4F7FF, BLUE = 0xFF1B46C4, NAVY = 0xFF0E2670, GOLD = 0xFFFFC233, SHINE = 0xFFFFF0B0;

    /**
     * {@code hilt} = the middle of the guard, {@code up} = the way the blade points, {@code across} = the way the guard's wings reach (square to up), {@code s} = size (1 = 1.5 blocks long),
     * {@code alpha} 0..255, {@code trim} = the small gold details.
     */
    public static void draw(OrderMesh m, Vector3f hilt, Vector3f up, Vector3f across, float s, int alpha, boolean trim) {
        if (s <= 0.01f) return;
        Vector3f u = new Vector3f(up).normalize(), a = new Vector3f(across).normalize(), d = new Vector3f(u).cross(a).normalize();
        // blade: white core, red edges, a red ridge that stands out of both faces, and a true point made of three layered diamonds
        part(m, hilt, u, a, d, s, alpha, 0, 0.52f, 0, 0.080f, 0.45f, 0.030f, WHITE);
        for (int k = -1; k <= 1; k += 2) part(m, hilt, u, a, d, s, alpha, 0.108f * k, 0.52f, 0, 0.030f, 0.45f, 0.020f, RED);
        part(m, hilt, u, a, d, s, alpha, 0, 0.48f, 0, 0.028f, 0.41f, 0.054f, RED);
        diamond(m, hilt, u, a, d, s, alpha, 0.97f, 0.138f, 0.019f, RED);
        diamond(m, hilt, u, a, d, s, alpha, 0.95f, 0.088f, 0.031f, WHITE);
        diamond(m, hilt, u, a, d, s, alpha, 0.91f, 0.044f, 0.053f, RED);
        // guard: a deep middle block and two swept wings of three layered feathers, blue, white and red
        part(m, hilt, u, a, d, s, alpha, 0, 0.005f, 0, 0.115f, 0.085f, 0.068f, NAVY);
        for (int k = -1; k <= 1; k += 2) {
            feather(m, hilt, u, a, d, s, alpha, k, 8, 0.000f, 0.40f, 0.048f, 0.040f, BLUE);
            feather(m, hilt, u, a, d, s, alpha, k, 27, 0.045f, 0.33f, 0.036f, 0.052f, WHITE);
            feather(m, hilt, u, a, d, s, alpha, k, 48, 0.085f, 0.24f, 0.028f, 0.062f, RED);
            if (trim) part(m, hilt, u, a, d, s, alpha, 0.450f * k, 0.060f, 0, 0.034f, 0.034f, 0.046f, GOLD);
        }
        // the star: five raised arms round a lit heart, standing out of both faces
        for (int i = 0; i < 5; i++) {
            float t = (float) (Math.PI * 2 * i / 5), x = (float) Math.sin(t), y = (float) Math.cos(t);
            Vector3f arm = new Vector3f(a).mul(x).add(u.x * y, u.y * y, u.z * y), side = new Vector3f(a).mul(y).sub(u.x * x, u.y * x, u.z * x);
            Vector3f c = new Vector3f(arm).mul(0.068f * s).add(hilt);
            m.box(c, arm.mul(0.072f * s), side.mul(0.025f * s), new Vector3f(d).mul(0.092f * s), col(GOLD, alpha));
        }
        diamond(m, hilt, u, a, d, s, alpha, 0, 0.052f, 0.106f, SHINE);
        // grip: red, white, red between gold collars, then a gold pommel with a lit stone
        for (int i = 0; i < 3; i++) part(m, hilt, u, a, d, s, alpha, 0, -0.130f - 0.080f * i, 0, 0.040f, 0.040f, 0.040f, (i & 1) == 0 ? RED : WHITE);
        if (trim) for (int i = 0; i < 2; i++) part(m, hilt, u, a, d, s, alpha, 0, -0.092f - 0.236f * i, 0, 0.054f, 0.014f, 0.054f, GOLD);
        diamond(m, hilt, u, a, d, s, alpha, -0.405f, 0.085f, 0.055f, GOLD);
        diamond(m, hilt, u, a, d, s, alpha, -0.405f, 0.040f, 0.072f, SHINE);
    }

    /** A box stood on its corner: it reaches {@code r} up, down and to both sides, {@code deep} to the front and back. */
    private static void diamond(OrderMesh m, Vector3f hilt, Vector3f u, Vector3f a, Vector3f d, float s, int alpha, float up, float r, float deep, int colour) {
        float h = r * s * 0.5f;
        m.box(new Vector3f(u).mul(up * s).add(hilt), new Vector3f(a).add(u).mul(h), new Vector3f(u).sub(a).mul(h), new Vector3f(d).mul(deep * s), col(colour, alpha));
    }

    /** One bar of a wing: from the guard outwards ({@code side} -1 or 1), {@code degrees} upwards. */
    private static void feather(OrderMesh m, Vector3f hilt, Vector3f u, Vector3f a, Vector3f d, float s, int alpha, int side, float degrees, float from, float length, float half, float deep, int colour) {
        float t = (float) Math.toRadians(degrees), x = (float) Math.cos(t) * side, y = (float) Math.sin(t);
        Vector3f along = new Vector3f(a).mul(x).add(u.x * y, u.y * y, u.z * y), across = new Vector3f(u).mul((float) Math.cos(t)).sub(new Vector3f(a).mul(y * side));
        Vector3f c = new Vector3f(a).mul(0.06f * side * s).add(new Vector3f(u).mul(from * s)).add(new Vector3f(along).mul(length * 0.5f * s)).add(hilt);
        m.box(c, along.mul(length * 0.5f * s), across.mul(half * s), new Vector3f(d).mul(deep * s), col(colour, alpha));
    }

    private static void part(OrderMesh m, Vector3f hilt, Vector3f u, Vector3f a, Vector3f d, float s, int alpha, float across, float up, float deep, float hw, float hh, float hd, int colour) {
        Vector3f c = new Vector3f(hilt).add(new Vector3f(a).mul(across * s)).add(new Vector3f(u).mul(up * s)).add(new Vector3f(d).mul(deep * s));
        m.box(c, new Vector3f(a).mul(hw * s), new Vector3f(u).mul(hh * s), new Vector3f(d).mul(hd * s), col(colour, alpha));
    }

    private static int col(int argb, int alpha) { return (alpha << 24) | (argb & 0xFFFFFF); }
}
