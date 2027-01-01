package com.newuniverse.nusmp.vfx.client.follower;

/**
 * Where every group of a {@link FollowerLookData} is at one moment: twelve numbers a group (three rows of a turn and a shift) inside the space of its limb. One of these is reused for all followers, so a frame
 * allocates nothing. Pure maths, no Minecraft classes.
 */
public final class FollowerLookPose {
    /** The most groups a look has; the bake checks it. */
    public static final int MAX = 64;
    private static final float TAU = (float) (Math.PI * 2);
    public final float[] m = new float[MAX * 12];
    /** What the move that is being cast adds to the turn of every group; whoever fills it empties it again. */
    public final float[] cast = new float[MAX * 3];
    /** ... and what an animal's own movement adds to the place of every group, in blocks ({@link BeastMotion}); emptied the same way. */
    public final float[] shift = new float[MAX * 3];
    private final float[] r = new float[9], s = new float[9], t = new float[9];

    /**
     * @param limb  xRot, yRot, zRot of the six limbs as they are drawn now
     * @param age   ticks with the part of the tick
     * @param speed how fast it walks, 0 to 1
     * @param idle  false: the groups rest (far away, and in the tests)
     */
    public void set(FollowerLookData d, float[] limb, float age, float speed, boolean idle) {
        for (int i = 0; i < d.groups.length; i++) {
            FollowerLookData.Group g = d.groups[i];
            float right = -limb[FollowerFxData.LEG_R * 3], left = -limb[FollowerFxData.LEG_L * 3];      // a leg that goes forward has a negative xRot
            float walk = switch (g.source) {
                case 1 -> Math.max(0f, right);
                case 2 -> Math.max(0f, left);
                case 3 -> Math.max(Math.abs(right), Math.abs(left));
                case 4 -> Math.max(0f, speed);
                case 5 -> right;
                case 6 -> -limb[FollowerFxData.HEAD * 3 + 1];     // where the head looks: an animal's neck shares the turn (the bake turns a yaw round)
                case 7 -> limb[FollowerFxData.HEAD * 3];
                default -> 0f;
            };
            walk = Math.max(-g.cap, Math.min(g.cap, walk));
            float wave = idle ? (float) Math.sin((age - g.late) / g.period * TAU) : 0f, bob = idle ? (float) Math.sin((age - g.bobLate) / g.bobPeriod * TAU) : 0f;
            if (g.out && idle) wave = 0.5f + 0.5f * wave;
            if (g.up) bob = Math.max(0f, bob);
            euler(r, g.sway[0] * wave + g.walk[0] * walk + cast[i * 3], g.sway[1] * wave + g.walk[1] * walk + cast[i * 3 + 1], g.sway[2] * wave + g.walk[2] * walk + cast[i * 3 + 2]);
            if (g.speed != 0f && idle) {
                float a = g.step == 0 ? age : clicks(age, g.step);
                axis(s, g.axis, g.speed * a % TAU);
                mul(t, r, s);
                System.arraycopy(t, 0, r, 0, 9);
            }
            if (g.hang != 0) {
                int l = g.limb * 3;
                float w = g.hang == 2 ? 1f : Math.max(0f, Math.min(1f, (Math.abs(limb[l]) - 0.17f) / 0.52f));      // hangs with the limb up to 10 degrees, straight down from 40
                euler(s, limb[l] * w, limb[l + 1] * w, limb[l + 2] * w);
                for (int a = 0; a < 3; a++) for (int b = 0; b < 3; b++) t[a * 3 + b] = s[a] * r[b] + s[3 + a] * r[3 + b] + s[6 + a] * r[6 + b];      // the limb's turn undone, then its own
                System.arraycopy(t, 0, r, 0, 9);
            }
            int o = i * 12;
            for (int a = 0; a < 3; a++) {
                float x = r[a * 3], y = r[a * 3 + 1], z = r[a * 3 + 2];
                m[o + a * 4] = x;
                m[o + a * 4 + 1] = y;
                m[o + a * 4 + 2] = z;
                m[o + a * 4 + 3] = g.pivot[a] + g.bob[a] * bob + shift[i * 3 + a] - x * g.pivot[0] - y * g.pivot[1] - z * g.pivot[2];
            }
            if (g.parent >= 0) under(g.parent * 12, o);
        }
    }

    /** A wheel that turns one click at a time: still, then a quick quarter of the click's time. */
    static float clicks(float age, int step) {
        float n = (float) Math.floor(age / step), f = Math.min(1f, (age / step - n) * 4f);
        return (n + f * f * (3f - 2f * f)) * step;
    }

    /** m[o] = m[p] * m[o] */
    private void under(int p, int o) {
        for (int c = 0; c < 4; c++) {
            float x = m[o + c], y = m[o + 4 + c], z = m[o + 8 + c];
            for (int a = 0; a < 3; a++) m[o + a * 4 + c] = m[p + a * 4] * x + m[p + a * 4 + 1] * y + m[p + a * 4 + 2] * z + (c == 3 ? m[p + a * 4 + 3] : 0f);
        }
    }

    /** The turn of a vanilla ModelPart: z after y after x. */
    public static void euler(float[] out, float x, float y, float z) {
        float cx = (float) Math.cos(x), sx = (float) Math.sin(x), cy = (float) Math.cos(y), sy = (float) Math.sin(y), cz = (float) Math.cos(z), sz = (float) Math.sin(z);
        out[0] = cz * cy; out[1] = cz * sy * sx - sz * cx; out[2] = cz * sy * cx + sz * sx;
        out[3] = sz * cy; out[4] = sz * sy * sx + cz * cx; out[5] = sz * sy * cx - cz * sx;
        out[6] = -sy; out[7] = cy * sx; out[8] = cy * cx;
    }

    private static void axis(float[] out, float[] n, float angle) {
        float c = (float) Math.cos(angle), k = (float) Math.sin(angle), i = 1f - c, x = n[0], y = n[1], z = n[2];
        out[0] = c + x * x * i; out[1] = x * y * i - z * k; out[2] = x * z * i + y * k;
        out[3] = y * x * i + z * k; out[4] = c + y * y * i; out[5] = y * z * i - x * k;
        out[6] = z * x * i - y * k; out[7] = z * y * i + x * k; out[8] = c + z * z * i;
    }

    private static void mul(float[] out, float[] a, float[] b) {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) out[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
    }
}
