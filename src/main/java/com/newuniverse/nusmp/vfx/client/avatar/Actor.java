package com.newuniverse.nusmp.vfx.client.avatar;

/** One body in a scene: where it stands (in the frame of the effect: +z runs from its first end to its second), how it is held, and how much of it is there. Written anew each frame, never allocated in one. */
public final class Actor {
    public static final int HEAD = 0, BODY = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5;
    private static final float[][] PIVOT = {{0, 24, 0}, {0, 12, 0}, {-5, 22, 0}, {5, 22, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}};

    /** It is in the world; feet, turn (radians) and size (1 = two blocks tall). */
    public boolean there;
    public float x, y, z, yaw, scale = 1;
    /** What is drawn of it, in blocks above its feet at size 1; how far it hangs over them, leans forward, is dimmed, and stands behind its own place. */
    public float lo, hi, lift, lean, dark, back;
    /** Radians: x lifts a hanging limb forward (the head: up), y turns it, z spreads it outward; {@code hold} 0..1 is how much of that replaces the game's own pose. */
    public final float[][] limb = new float[6][3];
    public float hold;
    private final float[] o = new float[3];
    final float[] handR = new float[3], handL = new float[3], heart = new float[3], eyeR = new float[3], eyeL = new float[3];

    public Actor at(float x, float y, float z, float yaw, float scale) { this.x = x; this.y = y; this.z = z; this.yaw = yaw; this.scale = scale; there = true; return this; }

    public Actor rest() {
        lo = -9; hi = 99; dark = 1; lift = lean = back = hold = 0;
        for (float[] l : limb) l[0] = l[1] = l[2] = 0;
        return this;
    }

    Actor set(int l, float rx, float rz) { limb[l][0] = rx; limb[l][2] = rz; return this; }
    Actor arms(float rx, float rz) { return set(ARM_R, rx, rz).set(ARM_L, rx, rz); }
    /** Down is positive. */
    Actor head(float down) { limb[HEAD][0] = -down; return this; }

    /** Nothing about it differs from what the game draws anyway. */
    public boolean plain() { return hold <= 0.001f && lo < 0 && hi > 9 && Math.abs(lift) < 0.001f && Math.abs(lean) < 0.001f && dark > 0.999f && back < 0.001f; }

    /** The points the magic takes hold of, for the pose it has now. */
    void points() {
        point(handR, ARM_R, -6, 11, 0); point(handL, ARM_L, 6, 11, 0); point(heart, BODY, 0, 19, 1); point(eyeR, HEAD, -2, 27.5f, 4.4f); point(eyeL, HEAD, 2, 27.5f, 4.4f);
    }

    private void point(float[] to, int l, float px, float py, float pz) {
        float[] v = PIVOT[l], a = limb[l];
        int side = l == ARM_R || l == LEG_R ? -1 : 1;
        float X = (px - v[0]) / 16, Y = (py - v[1]) / 16, Z = (pz - v[2]) / 16, c = cos(a[0] * hold), s = sin(a[0] * hold), b = Y * c + Z * s;
        Z = -Y * s + Z * c; Y = b;
        c = cos(a[2] * hold); s = sin(a[2] * hold) * side; b = X * c - Y * s; Y = Y * c + X * s; X = b;
        o[0] = X + v[0] / 16; o[1] = Y + v[1] / 16; o[2] = Z + v[2] / 16 - back / scale;
        c = cos(lean); s = sin(lean);
        Y = (o[1] * c - o[2] * s) * scale; Z = (o[1] * s + o[2] * c) * scale; X = o[0] * scale;
        c = cos(yaw); s = sin(yaw);
        to[0] = x + X * c + Z * s; to[1] = y + lift + Y; to[2] = z - X * s + Z * c;
    }

    private static float sin(float x) { return (float) Math.sin(x); }
    private static float cos(float x) { return (float) Math.cos(x); }
}
