package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/** The awakening, drawn by its own classes in the followers' small software renderer. NOT the game. args: out.rgb w h yaw pitch across cx cy cz orbit day(0/1) from to step only("tiger" = the head alone) */
public class CatFilm {
    static final int SS = 2; static int W, H; static float[] rgb, depth; static float[] eye = new float[3], rt = new float[3], up = new float[3], fw = new float[3]; static float focal, COVER, DAY, DIM = 1; static final boolean CAM = Boolean.getBoolean("cam");
    record Tex(int w, int h, int[] p) {}
    static Tex of(BufferedImage i) { int w = i.getWidth(), h = i.getHeight(); return new Tex(w, h, i.getRGB(0, 0, w, h, null, 0, w)); }
    enum Mode { SOLID, SOFT, MAGIC, FIRM }
    record Q(float[] p, int[] c, Tex t, Mode mode, boolean add, boolean smooth, float shade) {}
    public static void main(String[] a) throws Exception {
        W = Integer.parseInt(a[1]) * SS; H = Integer.parseInt(a[2]) * SS; rgb = new float[W * H * 3]; depth = new float[W * H];
        float yaw = f(a[3]), pitch = f(a[4]), across = f(a[5]), cx = f(a[6]), cy = f(a[7]), cz = f(a[8]), orbit = f(a[9]), from = f(a[11]), to = f(a[12]), step = f(a[13]); DAY = f(a[10]); COVER = 0.9f * DAY; boolean alone = a.length > 14;
        Tex[] magic = new Tex[MagicMesh.NAMES.length]; for (int i = 0; i < magic.length; i++) { File g = new File("tex/" + MagicMesh.NAMES[i] + ".png"); magic[i] = of(ImageIO.read(g)); }
        Cat.load(); MagicMesh flow = new MagicMesh(); int most = 0, ring = 0, bolt = 0; float when = 0;
        try (var out = new BufferedOutputStream(new FileOutputStream(a[0]), 1 << 20)) {
            for (float t = from; t <= to + 1e-3; t += step) {
                DIM = 1;
                double y = Math.toRadians(yaw + orbit * ((t - from) / Math.max(1, to - from) - .5f)), p = Math.toRadians(pitch); set(fw, (float) (Math.sin(y) * Math.cos(p)), (float) -Math.sin(p), (float) (-Math.cos(y) * Math.cos(p))); cross(rt, fw, new float[]{0, 1, 0}); unit(rt); cross(up, rt, fw);
                float wide = across, my = cy; if (CAM) { float near = 1 - MagicMesh.smooth((t - 3) / 13), end = MagicMesh.smooth((t - 62) / 13); wide = m(m(across, across * .60f, near), across * .46f, end); my = m(m(cy, cy * .62f, near), 1.25f, end); }
                float d = wide * 1.25f; focal = W / wide * d; set(eye, cx - fw[0] * d, my - fw[1] * d, cz - fw[2] * d);  sky();
                List<Q> q = new ArrayList<>(); boolean own = Boolean.getBoolean("own"); int jumps = Integer.getInteger("jumps", 1);
                if (own) focal = W * .47f;
                String sc = System.getProperty("scene"); float hit = sc.equals("twin") ? 30 : sc.equals("blade") ? t < 26 ? 18 : 34 : 999, hand = 0;
                Cat.pose(sc, t, hit); float foeSwing = sc.equals("armour") ? t < 20 ? t - 5 : t - 36 : -9, hurt = Math.max(0, 1 - Math.max(0, t - 38) / 8) * (t >= 38 ? 1 : 0);
                float[] ps = Cat.places(); float cast = 2, until = 58, start = 7; if (own) Cat.ownHand(t, hit);
                boolean foes = !sc.equals("meet"); if (foes) foe(q, sc.equals("armour") ? -9 : t - hit - (sc.equals("twin") ? 4 : 1) + 7.5f, 0, sc.equals("armour") ? 1.75f : 2.1f, foeSwing);
                if (!own) Cat.draw(q, 100 + t); Cat.sword(q, new float[]{SwordBond.gx, SwordBond.gy, SwordBond.gz}, new float[]{SwordBond.dx, SwordBond.dy, SwordBond.dz}, 1);
                if (sc.equals("armour") && !own) Cat.armour(q, t - start, until - start);
                draw(q); q.clear();
                LinkedHashMap<Integer, List<Q>> batch = new LinkedHashMap<>(); int sum = 0;
                flow.begin(eye[0], eye[1], eye[2], rt[0], rt[1], rt[2], up[0], up[1], up[2], 1f, 1f); SwordBond.DOUBLE[6] = 0;
                switch (sc) {
                    case "meet" -> SwordBond.meet(flow, t - 2, own);
                    case "twin" -> { if (t < hit) SwordBond.twin(flow, t - cast, 60, t, own); else SwordBond.cross(flow, t - hit, t, own); }
                    case "armour" -> SwordBond.armour(flow, t - start, until - start, hurt, ps, ps.length / 3, t, own);
                    default -> { SwordBond.blade(flow, MagicMesh.smooth((t - 1) / 8), t, own); SwordBond.foeZ = 2.1f; SwordBond.cut(flow, t - hit, hit > 20 ? 1 : -1, 1.2f, own, 0xFF05030B, 0xFF8A3DFF, 0xFFF0E2FF); }
                }
                sum += flow.quads();
                if (SwordBond.DOUBLE[6] > .02f) Cat.sword(q, new float[]{SwordBond.DOUBLE[0], SwordBond.DOUBLE[1], SwordBond.DOUBLE[2]}, new float[]{SwordBond.DOUBLE[3], SwordBond.DOUBLE[4], SwordBond.DOUBLE[5]}, -SwordBond.DOUBLE[6]);
                for (int i = 0; i < flow.quads(); i++) { int x = flow.tex[i]; boolean add = flow.add[i]; float[] v = new float[20]; int[] col = new int[4]; for (int k = 0; k < 4; k++) { col[k] = flow.col[i * 4 + k]; v[k * 5 + 3] = flow.uv[i * 8 + k * 2]; v[k * 5 + 4] = flow.uv[i * 8 + k * 2 + 1]; for (int e = 0; e < 3; e++) v[k * 5 + e] = flow.pos[i * 12 + k * 3 + e]; }
                    batch.computeIfAbsent(x * 2 + (add ? 1 : 0), z -> new ArrayList<>()).add(new Q(v, col, magic[x], x == MagicMesh.SOFT ? Mode.SOFT : Mode.MAGIC, add, true, 1)); }
                if (sum > most) { most = sum; when = t; }
                for (int g = 0; g < magic.length; g++) if (MagicMesh.firm(g)) { List<Q> firm = batch.remove(g * 2); if (firm != null) for (Q z : firm) q.add(new Q(z.p(), z.c(), z.t(), Mode.FIRM, false, true, 1)); }
                for (var e : batch.entrySet()) if (e.getKey() % 2 == 0) q.addAll(e.getValue()); for (var e : batch.entrySet()) if (e.getKey() % 2 == 1) q.addAll(e.getValue());
                draw(q); write(out);
            }
        }
        System.out.println("most faces at once: " + most + " at " + when + "");
    }
    /** The head alone, to judge the sculpture. */
    static void head(MagicMesh m, float t) { float o = t >= 50 ? 1 : 0; ThunderTiger.pose(0, 2, 0, 1.5f, 0, 0, 0.06f + 0.70f * o); ThunderTiger.draw(m, t, 1, 0.8f, o, 1); }
    static final float[][] FOES = {{-1.7f, 3.6f}, {1.9f, 4.8f}, {0.2f, 6.8f}, {-3.6f, -1.6f}};
    static final float REACH = 3; static final boolean LOW = Boolean.getBoolean("low");
    /** A stand-in foe two blocks high: it is thrown back by the bite, and red while it hurts. */
    static void foe(List<Q> q, float t, float px, float pz, float swing) {
        int first = q.size();
        float hurt = MagicMesh.span(t, 7.4f, 7.6f, 12, 18), jolt = t < 7.5f ? 0 : .10f * (float) Math.exp(-(t - 7.5f) * .2f), sh = jolt * MagicMesh.sin(t * 4);
        float[][] b = LOW ? new float[][]{{-.25f, .35f, -.75f, .25f, .85f, -.25f, 0}, {-.4f, .3f, -.25f, .4f, .85f, .65f, 0}, {-1, 0, -.35f, -.4f, .45f, .35f, 2}, {.4f, 0, -.35f, 1, .45f, .35f, 2}} : new float[][]{{-.25f, 1.41f, -.25f, .25f, 1.9f, .25f, 0}, {-.25f, .70f, -.125f, .25f, 1.41f, .125f, 1}, {-.49f, .70f, -.12f, -.25f, 1.41f, .12f, 0}, {.25f, .70f, -.12f, .49f, 1.41f, .12f, 0}, {-.24f, 0, -.12f, -.005f, .70f, .12f, 2}, {.005f, 0, -.12f, .24f, .70f, .12f, 2}}; int[] col = {0xFF6E9A5B, 0xFF3A8C94, 0xFF44428C};
        int arm = -1; for (float[] v : b) { arm++; if (!LOW && arm == 2) { limb(q, swing); continue; } solid(q, v[0] + sh, v[1], v[2] + jolt, v[3] + sh, v[4], v[5] + jolt, MagicMesh.blend(col[(int) v[6]], 0xFFD03A3A, .55f * hurt)); }
        for (int k = -1; k <= 1; k += 2) solid(q, k * .12f - .06f + sh, 1.62f, -.262f + jolt, k * .12f + .06f + sh, 1.69f, -.25f + jolt, 0xFF15151A);
        for (int i = first; i < q.size(); i++) for (int k = 0; k < 4; k++) { q.get(i).p()[k * 5] += px; q.get(i).p()[k * 5 + 2] += pz; }
    }
    /** Its arm with a sword: raised, then down across. */
    static void limb(List<Q> q, float k) { int a = q.size(); solid(q, -.49f, .70f, -.12f, -.25f, 1.41f, .12f, 0xFF6E9A5B); solid(q, -.41f, .66f, -.95f, -.33f, .78f, -.05f, 0xFFB9C4D6); float up = MagicMesh.smooth((k + 9) / 6), dn = MagicMesh.smooth((k - .4f) / 2.6f), back = MagicMesh.smooth((k - 9) / 6); double A = -.1 - 2.3 * up * (1 - dn) - .55 * dn * (1 - back), C = -.5 * up * (1 - dn) + .8 * dn * (1 - back); for (int i = a; i < q.size(); i++) for (int j = 0; j < 4; j++) { float[] p = q.get(i).p(); float y = p[j * 5 + 1] - 1.35f, z = p[j * 5 + 2], x = p[j * 5] + .37f; float Y = (float) (y * Math.cos(A) - z * Math.sin(A)), Z = (float) (z * Math.cos(A) + y * Math.sin(A)); float X = (float) (x * Math.cos(C) - Z * Math.sin(C)); Z = (float) (Z * Math.cos(C) + x * Math.sin(C)); p[j * 5] = X - .37f; p[j * 5 + 1] = Y + 1.35f; p[j * 5 + 2] = Z; } }
    static void solid(List<Q> q, float x, float y, float z, float X, float Y, float Z, int c) {
        float[][] f = {{x, y, z, X, y, z, X, Y, z, x, Y, z}, {x, y, Z, X, y, Z, X, Y, Z, x, Y, Z}, {x, y, z, x, y, Z, x, Y, Z, x, Y, z}, {X, y, z, X, y, Z, X, Y, Z, X, Y, z}, {x, Y, z, X, Y, z, X, Y, Z, x, Y, Z}}; float[] s = {.8f, .8f, .62f, .62f, 1};
        for (int i = 0; i < 5; i++) { float[] v = new float[20]; for (int k = 0; k < 4; k++) for (int j = 0; j < 3; j++) v[k * 5 + j] = f[i][k * 3 + j]; q.add(new Q(v, new int[]{c, c, c, c}, null, Mode.SOLID, false, false, s[i] * (.55f + .45f * DAY) * (.82f + .18f * DIM))); }
    }
    static void sky() {
        IntStream.range(0, H).parallel().forEach(y -> { for (int x = 0; x < W; x++) { float a = (x + .5f - W / 2f) / focal, b = (y + .5f - H / 2f) / focal, dx = fw[0] + rt[0] * a - up[0] * b, dy = fw[1] + rt[1] * a - up[1] * b, dz = fw[2] + rt[2] * a - up[2] * b; int i = y * W + x; float k = Math.max(0, Math.min(1, dy * 2.2f + .12f)), D = DAY;
            float r = m(60, 192, D) + (m(18, 122, D) - m(60, 192, D)) * k, g = m(56, 216, D) + (m(20, 168, D) - m(56, 216, D)) * k, c = m(86, 255, D) + (m(40, 255, D) - m(86, 255, D)) * k; depth[i] = Float.MAX_VALUE;
            if (dy < -1e-3f) { float s = -eye[1] / dy, X = eye[0] + dx * s, Z = eye[2] + dz * s, fog = Math.min(1, s / 70); int px = (int) Math.floor(X * 16), pz = (int) Math.floor(Z * 16), h = px * 374761393 + pz * 668265263; h = (h ^ h >>> 13) * 1274126177; float n = .82f + ((h >>> 16 & 255) / 255f) * .3f, e = ((int) Math.floor(X) + (int) Math.floor(Z) & 1) == 0 ? 1 : .955f; r += (m(44, 112, D) * n * e - r) * (1 - fog); g += (m(62, 158, D) * n * e - g) * (1 - fog); c += (m(48, 78, D) * n * e - c) * (1 - fog); depth[i] = s; }
            rgb[i * 3] = r * DIM; rgb[i * 3 + 1] = g * DIM; rgb[i * 3 + 2] = c * (DIM * .9f + .1f); } });
    }
    static float m(float a, float b, float k) { return a + (b - a) * k; }
    static float f(String s) { return Float.parseFloat(s); }
    static Q spot(Tex t, float x, float y, float z, float h, int c) { float[] v = new float[20]; float[][] s = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}}; for (int k = 0; k < 4; k++) { for (int j = 0; j < 3; j++) v[k * 5 + j] = (j == 0 ? x : j == 1 ? y : z) + (rt[j] * s[k][0] + up[j] * s[k][1]) * h; v[k * 5 + 3] = s[k][2]; v[k * 5 + 4] = s[k][3]; } return new Q(v, new int[]{c, c, c, c}, t, Mode.SOFT, true, true, 1); }

    static void box(List<Q> q, float a, float b, float c, float d, float e, float g, int col) { float[][] f = {{a, b, c, d, b, c, d, e, c, a, e, c}, {a, b, g, d, b, g, d, e, g, a, e, g}, {a, b, c, a, b, g, a, e, g, a, e, c}, {d, b, c, d, b, g, d, e, g, d, e, c}, {a, e, c, d, e, c, d, e, g, a, e, g}}; float[] s = {.62f, .55f, .48f, .48f, .74f}; for (int i = 0; i < 5; i++) { float[] v = new float[20]; for (int k = 0; k < 4; k++) System.arraycopy(f[i], k * 3, v, k * 5, 3); q.add(new Q(v, new int[]{col, col, col, col}, null, Mode.SOLID, false, false, s[i])); } }

    /** Faces in order; every thread draws its own stripes of the picture. */
    static void draw(List<Q> q) { int n = q.size(); float[][] s = new float[n][]; IntStream.range(0, n).parallel().forEach(i -> s[i] = project(q.get(i).p)); int T = 32; IntStream.range(0, T).parallel().forEach(b -> { int y0 = H * b / T, y1 = H * (b + 1) / T; for (int i = 0; i < n; i++) if (s[i] != null) { tri(q.get(i), s[i], 0, 1, 2, y0, y1); tri(q.get(i), s[i], 0, 2, 3, y0, y1); } }); }
    static float[] project(float[] v) { float[] o = new float[12]; for (int k = 0; k < 4; k++) { float x = v[k * 5] - eye[0], y = v[k * 5 + 1] - eye[1], z = v[k * 5 + 2] - eye[2], d = x * fw[0] + y * fw[1] + z * fw[2]; if (d < .05f) return null; o[k * 3] = W / 2f + (x * rt[0] + y * rt[1] + z * rt[2]) / d * focal; o[k * 3 + 1] = H / 2f - (x * up[0] + y * up[1] + z * up[2]) / d * focal; o[k * 3 + 2] = d; } return o; }
    static void tri(Q q, float[] s, int A, int B, int C, int lo, int hi) {
        float ax = s[A * 3], ay = s[A * 3 + 1], bx = s[B * 3], by = s[B * 3 + 1], cx = s[C * 3], cy = s[C * 3 + 1], den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy); if (Math.abs(den) < 1e-6f) return;
        int x0 = Math.max(0, (int) Math.min(ax, Math.min(bx, cx))), x1 = Math.min(W - 1, (int) Math.max(ax, Math.max(bx, cx)) + 1), y0 = Math.max(lo, (int) Math.min(ay, Math.min(by, cy))), y1 = Math.min(hi - 1, (int) Math.max(ay, Math.max(by, cy)) + 1); float[] p = q.p; float ia = 1 / s[A * 3 + 2], ib = 1 / s[B * 3 + 2], ic = 1 / s[C * 3 + 2]; boolean second = B == 2; float[] o = new float[4];
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float X = x + .5f - cx, Y = y + .5f - cy, w0 = ((by - cy) * X + (cx - bx) * Y) / den, w1 = ((cy - ay) * X + (ax - cx) * Y) / den, w2 = 1 - w0 - w1; if (w0 < 0 || w1 < 0 || w2 < 0 || second && w2 == 0) continue;
            float z = 1 / (w0 * ia + w1 * ib + w2 * ic); int i = y * W + x; if (z >= depth[i] - 1e-4f) continue; w0 *= ia * z; w1 *= ib * z; w2 *= ic * z; float r = 1, g = 1, b = 1, a = 1;
            if (q.c != null) { int c0 = q.c[A], c1 = q.c[B], c2 = q.c[C]; a = ((c0 >>> 24) * w0 + (c1 >>> 24) * w1 + (c2 >>> 24) * w2) / 255; r = ((c0 >> 16 & 255) * w0 + (c1 >> 16 & 255) * w1 + (c2 >> 16 & 255) * w2) / 255; g = ((c0 >> 8 & 255) * w0 + (c1 >> 8 & 255) * w1 + (c2 >> 8 & 255) * w2) / 255; b = ((c0 & 255) * w0 + (c1 & 255) * w1 + (c2 & 255) * w2) / 255; }
            if (q.t != null) { sample(q.t, p[A * 5 + 3] * w0 + p[B * 5 + 3] * w1 + p[C * 5 + 3] * w2, p[A * 5 + 4] * w0 + p[B * 5 + 4] * w1 + p[C * 5 + 4] * w2, q.smooth, o);
                if (q.mode == Mode.FIRM) { if (o[3] <= 1 - a) continue; depth[i] = z; float k = .35f + .65f * o[3]; r *= k; g *= k; b *= k; a = 1; }
                else if (q.mode == Mode.MAGIC) { float d = o[3] - (1 - a); if (d <= 0) continue; float e = 1.7f - 1.35f * Math.min(d * 1.3f, 1), h = step(.62f, 1, d) * .7f * Math.max(r, Math.max(g, b)); r = pow(r, e); g = pow(g, e); b = pow(b, e); r += (1 - r) * h; g += (1 - g) * h; b += (1 - b) * h; a = step(0, .3f, d) * Math.min(1, .35f + a); }
                else { r *= o[0]; g *= o[1]; b *= o[2]; a *= o[3]; } }
            if (q.mode == Mode.SOLID) { if (a < .1f) continue; rgb[i * 3] = r * 255 * q.shade; rgb[i * 3 + 1] = g * 255 * q.shade; rgb[i * 3 + 2] = b * 255 * q.shade; depth[i] = z; }
            else { float k = q.add ? q.mode == Mode.MAGIC ? 1 - a * COVER : 1 : 1 - a; rgb[i * 3] = Math.min(255, rgb[i * 3] * k + r * a * 255); rgb[i * 3 + 1] = Math.min(255, rgb[i * 3 + 1] * k + g * a * 255); rgb[i * 3 + 2] = Math.min(255, rgb[i * 3 + 2] * k + b * a * 255); }
        }
    }
    static float pow(float x, float e) { return (float) Math.pow(Math.max(.02f, x), e); }
    static float step(float a, float b, float x) { x = Math.max(0, Math.min(1, (x - a) / (b - a))); return x * x * (3 - 2 * x); }
    static void sample(Tex t, float u, float v, boolean smooth, float[] o) {
        float x = u * t.w, y = v * t.h; if (!smooth) { px(t, (int) Math.floor(x), (int) Math.floor(y), 1, o, true); return; }
        x -= .5f; y -= .5f; int a = (int) Math.floor(x), b = (int) Math.floor(y); float p = x - a, q = y - b; px(t, a, b, (1 - p) * (1 - q), o, true); px(t, a + 1, b, p * (1 - q), o, false); px(t, a, b + 1, (1 - p) * q, o, false); px(t, a + 1, b + 1, p * q, o, false);
    }
    static void px(Tex t, int x, int y, float k, float[] o, boolean first) { int c = t.p[Math.floorMod(y, t.h) * t.w + Math.floorMod(x, t.w)]; if (first) Arrays.fill(o, 0); k /= 255; o[0] += (c >> 16 & 255) * k; o[1] += (c >> 8 & 255) * k; o[2] += (c & 255) * k; o[3] += (c >>> 24) * k; }
    static void write(OutputStream out) throws IOException { byte[] b = new byte[W / SS * (H / SS) * 3]; IntStream.range(0, H / SS).parallel().forEach(y -> { for (int x = 0; x < W / SS; x++) for (int c = 0; c < 3; c++) { float s = 0; for (int j = 0; j < SS; j++) for (int i = 0; i < SS; i++) s += rgb[((y * SS + j) * W + x * SS + i) * 3 + c]; b[(y * (W / SS) + x) * 3 + c] = (byte) Math.min(255, (int) (s / SS / SS + .5f)); } }); out.write(b); }
    static void set(float[] v, float x, float y, float z) { v[0] = x; v[1] = y; v[2] = z; }
    static float dot(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    static void cross(float[] o, float[] a, float[] b) { set(o, a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]); }
    static void unit(float[] v) { float l = (float) Math.sqrt(dot(v, v)); if (l > 1e-9f) for (int i = 0; i < 3; i++) v[i] /= l; }
}
