package com.newuniverse.nusmp.vfx.client.flow;

import java.io.File;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderTiger.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Paints thunder_fur.png and thunder_stripe.png on the tiger's own surface. args: the folder to write to */
public final class Paint {
    public static void main(String[] a) throws Exception { javax.imageio.ImageIO.write(paint(true), "png", new File(a[0], "thunder_fur.png")); javax.imageio.ImageIO.write(paint(false), "png", new File(a[0], "thunder_stripe.png")); }

    static float grain(float x, float y, float z) { int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); float s = 0; for (int i = 0; i < 8; i++) { int p = a + (i & 1), q = b + (i >> 1 & 1), r = c + (i >> 2); s += rnd(p * 57 + q * 131 + r * 311, 5) * wt(1 - Math.abs(x - p)) * wt(1 - Math.abs(y - q)) * wt(1 - Math.abs(z - r)); } return s; }
    private static float wt(float x) { return x * x * (3 - 2 * x); }
    /** Where a stripe runs (0..1), painted once into a picture. */
    static float stripe(float x, float y, float z) {
        float ax = Math.abs(x), w = 0.10f * (grain(x * 3 + 9, y * 3, z * 3) - 0.5f), top = smooth((y - 0.30f) / 0.18f) * smooth((0.95f - z) / 0.25f), side = smooth((ax - 0.34f) / 0.2f) * smooth((0.75f - z) / 0.3f) * (1 - top);
        float f = Math.abs(frac((z - 0.75f * ax * ax + w * 1.5f) * 3.6f) - 0.5f) * 2, g = Math.abs(frac((z * 0.8f + 0.55f * (y + 0.2f) + w * 1.5f) * 3.3f) - 0.5f) * 2;
        float a = clamp((f - 0.60f) * 5) * clamp((ax - 0.05f) * 14) * (1 - 0.5f * smooth((ax - 0.55f) / 0.2f)), b = clamp((g - 0.60f) * 5) * clamp(1.6f - 1.4f * grain(x * 5, y * 5, z * 5));
        float mid = clamp((0.045f - ax) * 40) * smooth((y - 0.45f) / 0.1f) * smooth((0.6f - z) / 0.2f);
        float cheek = clamp(1 - Math.abs(hy(ax - 0.41f, (y - 0.24f) * 1.2f, z - 0.82f) - 0.31f) * 28) * smooth((0.20f - y) / 0.15f) * smooth((ax - 0.35f) / 0.1f);
        return Math.max(Math.max(a * top, b * side), Math.max(mid, cheek * 0.9f));
    }
    static java.awt.image.BufferedImage paint(boolean fur) {
        int n = 256; var im = new java.awt.image.BufferedImage(n, n, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.util.stream.IntStream.range(0, n).parallel().forEach(j -> { float[] o = new float[3]; for (int i = 0; i < n; i++) { at((j + .5f) / n, (i + .5f) / n, false, o); float x = o[0], y = o[1], z = o[2], h;
            if (fur) { float s = grain(x * 26, y * 26, z * 5), q = grain(x * 9, y * 9, z * 2.5f + 40); h = 0.42f + 0.38f * s + 0.30f * q; if (z > 1.29f && y > 0.02f) h = 0.30f; } else h = Math.min(1, stripe(x, y, z)) * (0.8f + 0.2f * grain(x * 20, y * 20, z * 20));
            im.setRGB(i, j, (int) (clamp(h) * 63 + .5f) * 255 / 63 << 24 | 0xFFFFFF); } });
        return im;
    }
}
