package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.zip.GZIPInputStream;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The great props that stand in the magic: the throne swords of Sword Rain, the rose columns of the Palace Garden, the bookcases of the Pyre. Firm bodies with one picture for all ({@link MagicMesh#PROPS}); the meshes come from Blender
 * ({@link PropModels}). Faces turned away are left out, small parts fade between 12 and 16 blocks. At most about 65 faces a sword, 95 a column, 190 a case; nothing is allocated while drawing. Render thread only.
 */
final class Props {
    /** How a face is lit; the same numbers as in props.py. GLOW is light over the face under it, LEAF a cut-out seen from both sides (with FRONT only from outside), UNDER a book's top with the next shelf over it, INNER the side of a case that lies on the ground when it has fallen. */
    private static final int METAL = 1, GEM = 2, GLOW = 3, LEAF = 4, KIND = 7, FINE = 8, FRONT = 16, UNDER = 32, INNER = 64;
    private static final float TAU = 6.2832f;

    /** Per face 12 places, 8 of the picture, 4 colours, its part and its kind; per part its middle. */
    static final class Model {
        final int faces;
        /** How tall it is. */
        float high;
        final float[] at, uv, mid;
        final int[] col;
        final byte[] part, kind;
        private Model(int faces, int parts) { this.faces = faces; at = new float[faces * 12]; uv = new float[faces * 8]; col = new int[faces * 4]; part = new byte[faces]; kind = new byte[faces]; mid = new float[parts * 4]; }
    }

    static Model read(int faces, int parts, String mesh) {
        Model o = new Model(faces, parts);
        try (var in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(mesh))))) {
            for (int i = 0; i < faces; i++) {
                for (int k = 0; k < 12; k++) o.at[i * 12 + k] = in.readShort() / 2000f;
                for (int k = 1; k < 12; k += 3) o.high = Math.max(o.high, o.at[i * 12 + k]);
                for (int k = 0; k < 8; k++) o.uv[i * 8 + k] = in.readShort() / 4096f;
                for (int k = 0; k < 4; k++) o.col[i * 4 + k] = 0xFF000000 | in.readUnsignedByte() << 16 | in.readUnsignedByte() << 8 | in.readUnsignedByte();
                int p = (o.part[i] = in.readByte()) * 4;
                o.kind[i] = in.readByte();
                for (int k = 0; k < 12; k++) o.mid[p + k % 3] += o.at[i * 12 + k];
                o.mid[p + 3] += 4;
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
        for (int p = 0; p < parts; p++) for (int k = 0; k < 3; k++) o.mid[p * 4 + k] /= Math.max(1, o.mid[p * 4 + 3]);
        return o;
    }

    private Props() {}

    // ------------------------------------------------------------------ where the next model stands and what is done to it
    private static float ox, oy, oz, xx, xy, xz, yx, yy, yz, zx, zy, zz;
    /** Only what lies between these heights of the model is drawn. */
    private static float lo, hi;
    /** It turns to this light (0..1), and is burnt away along its picture: how much is left at the height {@link #burnAt}, and how much more a block higher. */
    private static float hot, left, slope, burnAt;
    private static int light;
    /** How strong its glowing lines are, and the beat that runs up them. */
    private static float glow, run, wave;
    /** How bright it is by itself: marble more than steel. */
    private static float base;
    /** How much of the small parts is there. */
    private static float fine;
    /** The bookcase: how far it is charred, its number, and the moment. -1 = not a bookcase. */
    private static float charred, time;
    private static int number;
    private static boolean fallen;
    private static final float[] c = new float[12], w = new float[12], t = new float[8];
    private static final int[] q = new int[4];

    /** The model's y axis and x axis; z follows from them. */
    private static void stand(float x, float y, float z, float upX, float upY, float upZ, float sideX, float sideY, float sideZ, float scale) {
        ox = x; oy = y; oz = z; yx = upX * scale; yy = upY * scale; yz = upZ * scale; xx = sideX * scale; xy = sideY * scale; xz = sideZ * scale;
        zx = sideY * yz - sideZ * yy; zy = sideZ * yx - sideX * yz; zz = sideX * yy - sideY * yx;
        lo = -99; hi = 99; hot = 0; left = 1; slope = 0; burnAt = 0; glow = 1; run = 0; wave = 0; charred = -1; base = 0.80f; fine = 1; fallen = false;
    }

    // ------------------------------------------------------------------ the three
    /** A throne sword: {@code tip} is where its point is, {@code out} how much of it is out of its seal (from the point), {@code u} 0..1 how far it has turned to light and burnt away. */
    static void sword(MagicMesh m, float t, int k, float tipX, float tipY, float tipZ, float upX, float upY, float upZ, float sideX, float sideY, float sideZ, float length, float out, float u) {
        float scale = length / 5.2f, thin = 1 - 0.25f * u;
        stand(tipX, tipY, tipZ, upX, upY, upZ, sideX, sideY, sideZ, scale);
        xx *= thin; xy *= thin; xz *= thin; zx *= thin; zy *= thin; zz *= thin;
        hi = out / scale; vine = 99; glow = 0.90f; run = 1.7f; wave = t * 0.45f + k;
        hot = 0.8f * clamp(u * 2.2f) * clamp(u * 2.2f); light = 0xFFFFDC9C;
        if (u > 0) { float e = clamp((u - 0.15f) / 0.85f); left = 2.3f - 2.4f * e; slope = -0.26f; }                       // from the pommel down to the ground
        draw(m, PropModels.SWORD);
    }

    /** A rose column of the garden, {@code k} of six, on the circle {@code r}. PalaceGarden.blossoms counts the same moments. */
    static void column(MagicMesh m, float t, int k, float r) {
        final float H = 6.4f, HB = 2.6f;
        float a = TAU * (k + 0.5f) / 6, ca = cos(a), sa = sin(a), h = H * ease((t - 4 - k * 1.3f) / 13), q = clamp((t - 79 - 0.8f * (k % 3)) / 13), x = ca * r, z = sa * r;
        if (h < 0.1f || q >= 1) return;
        m.hold(z);
        if (q <= 0) {
            stand(x, h - H, z, 0, 1, 0, ca, 0, sa, 1);
            lo = H - h; beat(t, k); fine = 1 - smooth((t - 76) / 4); vine = 0.4f + 5.4f * smooth((t - 13 - k) / 20);
            draw(m, PropModels.COLUMN);
        } else {                                                                 // it breaks: the upper part tips over, and both turn to light and burn away from the break
            float g = q * q, th = 1.55f * g, ct = cos(th), st = sin(th), eaten = clamp((q - 0.1f) / 0.75f), on = 1 - (float) Math.pow(clamp((q - 0.5f) / 0.5f), 1.5), rest = 0.33f + (HB - 0.33f) * (1 - eaten), top = HB + (H - HB) * eaten;
            for (int half = 0; half < 2; half++) {
                if (half == 0) { stand(x, 0, z, 0, 1, 0, ca, 0, sa, 1); hi = rest; slope = -0.5f; burnAt = rest; }
                else { stand(x + ca * (0.9f * g - st * HB), HB * (1 - g) + 0.36f * g - ct * HB, z + sa * (0.9f * g - st * HB), ca * st, ct, sa * st, ca * ct, -st, sa * ct, 1); lo = top; slope = 0.5f; burnAt = top; }
                beat(t, k); fine = 0; vine = 99; light = 0xFFFFDCE8; hot = 0.72f * ease(q * 1.5f); left = on * 0.72f;
                draw(m, PropModels.COLUMN);
                if (eaten < 1 && (half == 0 ? 1 : -1) * ((m.eye(0) - ox) * yx + (m.eye(1) - oy) * yy + (m.eye(2) - oz) * yz - (half == 0 ? rest : top)) > 0) cap(m, half == 0 ? rest : top, on);
            }
        }
        m.hold(-1);
    }
    private static float vine = 99;
    private static void beat(float t, int k) { base = 0.95f; glow = 0.80f; run = 1.15f; wave = t * 0.14f + k * 1.7f; }

    /** The burning end of a broken column. */
    private static void cap(MagicMesh m, float y, float on) {
        float r = y > 5.4f ? 0.40f : 0.425f - 0.0147f * (y - 0.45f);
        for (int i = 0; i < 8; i++) {                                            // four rows of two: an octagon from edge to edge of the flutes
            float g = TAU * (i % 2 == 0 ? i / 2 : 7 - i / 2) / 8, a = cos(g) * r, b = sin(g) * r;
            m.node(ox + xx * a + yx * y + zx * b, oy + xy * a + yy * y + zy * b, oz + xz * a + yz * y + zz * b, 0.765f + a * 0.16f, 0.93f + b * 0.08f, alpha(0xFFFFE6F0, on));
        }
        m.net(PROPS, false, 2);
    }

    /** A bookcase of the library, {@code i} of five round {@code cz}: it rises, leans in, chars from tick 10 on while embers creep through it, and crumbles piece by piece from 35 to 42. */
    static void shelf(MagicMesh m, float t, int i, float cz) {
        if (t >= 42) return;
        float a = i * TAU / 5 - 1.5708f + TAU / 10, up = ease((t - 1.2f * i) / 9), lean = 1.12f * (float) Math.pow(clamp((t - 19 - 0.8f * i) / 7), 2.2), dx = cos(a), dz = sin(a), sl = sin(lean), cl = cos(lean);
        if (up <= 0.02f) return;
        m.hold(cz);
        stand(dx * 5.4f, -4.3f * (1 - up), cz + dz * 5.4f, -dx * sl, cl, -dz * sl, dz, 0, -dx, 1);
        lo = 4.3f * (1 - up); number = i; time = t; vine = 99; fallen = lean > 0.95f;
        charred = 0.38f * smooth((t - 9 - i) / 11) + 0.72f * ease((t - 20 - i) / 11);
        fine = 1 - clamp((charred - 0.45f) * 6);                                    // black covers and pages do not show in the fire
        draw(m, PropModels.CASE);
        m.hold(-1);
    }

    /** The sheet the model is painted with. */
    private static int sheet = PROPS;

    /**
     * Any solid thing of a follower's own sheet ({@code KIT_*}). It stands at x y z with its own y axis along up and its x axis along side (both of length 1, at right angles), {@code scale} times its size; only what lies between
     * {@code from} and {@code to} of its own height is there (it grows, or slides out of a gate). {@code turned} 0..1 = how far it has turned to {@code light}, {@code gone} 0..1 = how far it has burnt away from the top down.
     */
    static void thing(MagicMesh m, int kit, Model d, float x, float y, float z, float upX, float upY, float upZ, float sideX, float sideY, float sideZ, float scale, float from, float to, float shine, float turned, int light, float gone) {
        if (gone >= 1 || to <= from || scale <= 0) return;
        stand(x, y, z, upX, upY, upZ, sideX, sideY, sideZ, scale);
        lo = from; hi = to; glow = shine; vine = 99; hot = clamp(turned); Props.light = light;
        if (gone > 0) { slope = -1.2f / Math.max(0.1f, d.high); left = 1.1f * (1 - gone) + 1.2f * (1 - gone); }
        sheet = kit;
        draw(m, d);
        sheet = PROPS;
    }

    // ------------------------------------------------------------------ drawing
    private static void draw(MagicMesh m, Model d) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), mx = ex - ox, my = ey - oy, mz = ez - oz;
        float far = m.some(10, 0) * 0.4f, high = Math.max(0, Math.min(6, (mx * yx + my * yy + mz * yz) / (yx * yx + yy * yy + yz * yz))), qx = mx - yx * high, qy = my - yy * high, qz = mz - yz * high;      // how far you are from its axis
        float small = fine * (1 - clamp(((float) Math.sqrt(qx * qx + qy * qy + qz * qz) - 8 - far) / Math.max(1, far)));
        boolean shelf = charred >= 0;
        for (int i = 0; i < d.faces; i++) {
            int kind = d.kind[i] & KIND, part = d.part[i];
            if (small <= 0 && (d.kind[i] & FINE) != 0 || fallen && (d.kind[i] & INNER) != 0) continue;
            if ((d.kind[i] & UNDER) != 0 && (charred > 0.45f || mx * yx + my * yy + mz * yz - d.at[i * 12 + 1] > 0.9f * Math.abs(mx * zx + my * zy + mz * zz))) continue;      // the shelf hides it, or soot
            System.arraycopy(d.at, i * 12, c, 0, 12);
            if (c[1] >= hi && c[4] >= hi || c[7] <= lo && c[10] <= lo) continue;
            System.arraycopy(d.uv, i * 8, Props.t, 0, 8);
            for (int k = 0; k < 4; k++) q[k] = d.col[i * 4 + k];
            cut(3, 0); cut(2, 1);
            float gone = 0;
            if (shelf) {                                                          // the pieces go one after the other: burnt black, they shrink and sink into the fire
                gone = clamp((time - 35 - 3.2f * frac((number * 7 + part + 1) * 0.618f)) / 3.8f);
                if (gone >= 1) continue;
                if (gone > 0) { float z = 1 - 0.94f * smooth(gone); for (int k = 0; k < 12; k++) { float o = d.mid[part * 4 + k % 3]; c[k] = o + (c[k] - o) * z; } }
            }
            for (int k = 0; k < 12; k += 3) {
                w[k] = ox + xx * c[k] + yx * c[k + 1] + zx * c[k + 2]; w[k + 1] = oy + xy * c[k] + yy * c[k + 1] + zy * c[k + 2] - 1.3f * gone * gone; w[k + 2] = oz + xz * c[k] + yz * c[k + 1] + zz * c[k + 2];
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (l < 1e-7f) continue;
            nx /= l; ny /= l; nz /= l;
            if (nx * (ex - w[0]) + ny * (ey - w[1]) + nz * (ez - w[2]) <= 0) { if (kind != LEAF || (d.kind[i] & FRONT) != 0) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == GLOW ? 1 : kind == GEM ? 0.86f + 0.16f * ny : base + 0.15f * ny + 0.17f * (nx * 0.55f - nz * 0.83f);
            for (int k = 0; k < 4; k++) {
                float x = c[k * 3], y = c[k * 3 + 1], on = clamp(left + slope * (y - burnAt)), dim = lit;
                int col = q[k];
                if (kind == GLOW) on *= glow * (0.88f + 0.12f * sin(y * run - wave));
                if (kind == METAL || kind == GEM) {                              // a glint that wanders with your eye
                    float vx = ex - w[k * 3], vy = ey - w[k * 3 + 1], vz = ez - w[k * 3 + 2], v = 1 / Math.max(1e-3f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)), hx = vx * v + 0.36f, hy = vy * v + 0.78f, hz = vz * v - 0.51f, s = Math.max(0, (nx * hx + ny * hy + nz * hz) / (float) Math.sqrt(hx * hx + hy * hy + hz * hz));
                    s *= s; s *= s; s *= s; dim += 0.10f * s; col = blend(col, 0xFFFFFFFF, 0.55f * s * s);
                }
                if (part == 4 && !shelf && vine < 90) on *= clamp((vine - y) * 2.5f);
                if (shelf) {
                    float f = 0.5f + 0.27f * sin(x * 2.3f + number * 1.9f + part * 0.7f) + 0.23f * sin(y * 2.9f - number * 2.4f + c[k * 3 + 2] * 3), eaten = clamp((charred * 1.6f - f) * 1.9f);
                    if (kind == GLOW) on = (0.40f * smooth(eaten * 2.2f) + 0.24f * smooth(eaten * 3) * (1 - smooth(eaten * 1.4f - 0.2f))) * (0.86f + 0.14f * sin(time * 0.55f + f * 11)) * (1 + 0.5f * gone);      // thin cracks that run ahead at the edge of the char
                    else { col = blend(col, 0xFF33262A, 0.92f * eaten); if (gone > 0) col = blend(col, 0xFF6A2A16, 0.6f * gone); }
                }
                if ((d.kind[i] & FINE) != 0) on *= small;
                if (hot > 0 && kind != GLOW) { col = blend(col, light, hot); dim = mix(dim, 1, hot); }
                q[k] = (int) ((kind == LEAF ? 196 : 250) * clamp(on)) << 24 | Math.min(255, (int) ((col >> 16 & 255) * dim)) << 16 | Math.min(255, (int) ((col >> 8 & 255) * dim)) << 8 | Math.min(255, (int) ((col & 255) * dim));
            }
            m.node(w[0], w[1], w[2], Props.t[0], Props.t[1], q[0]); m.node(w[3], w[4], w[5], Props.t[2], Props.t[3], q[1]);
            m.node(w[9], w[10], w[11], Props.t[6], Props.t[7], q[3]); m.node(w[6], w[7], w[8], Props.t[4], Props.t[5], q[2]);
            m.net(sheet, kind == GLOW, 2);
        }
    }

    /** Cuts one side of a face (from the lower corner b to the upper corner a) at {@link #hi} and {@link #lo}; the picture and the colours stay where they were. */
    private static void cut(int a, int b) {
        float ya = c[a * 3 + 1], yb = c[b * 3 + 1];
        if (ya > hi && yb < hi) slide(a, b, (ya - hi) / (ya - yb));
        if (yb < lo && ya > lo) slide(b, a, (lo - yb) / (ya - yb));
    }
    private static void slide(int a, int b, float k) {
        for (int j = 0; j < 3; j++) c[a * 3 + j] += (c[b * 3 + j] - c[a * 3 + j]) * k;
        for (int j = 0; j < 2; j++) Props.t[a * 2 + j] += (Props.t[b * 2 + j] - Props.t[a * 2 + j]) * k;
        q[a] = blend(q[a], q[b], k);
    }
}
