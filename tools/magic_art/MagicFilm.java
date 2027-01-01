import com.newuniverse.nusmp.vfx.client.follower.*;
import com.newuniverse.nusmp.vfx.client.flow.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/** Films a flowing spell. Arguments: spell out.rgb width height eye(x,y,z) at(x,y,z) focal from to step dummies ; textures in -Dpaint. */
public class MagicFilm {
    static final String R = "src/main/resources/assets/anime_multiverse/";
    static final String L = System.getProperty("looks", R);
    static final int SS = 2; static final float WALK = Float.parseFloat(System.getProperty("walk", "0")); static float bodyTurn, pulled; static boolean arrow;
    static int W, H; static float[] rgb, depth;
    static float[] eye = new float[3], rt = new float[3], up = new float[3], fw = new float[3]; static float focal;
    record Tex(int w, int h, int[] p) {}
    static Tex load(String f) throws IOException { BufferedImage i = ImageIO.read(new File(f)); int w = i.getWidth(), h = i.getHeight(); return new Tex(w, h, i.getRGB(0, 0, w, h, null, 0, w)); }
    enum Mode { SOLID, SOFT, MAGIC, FIRM }
    static java.awt.image.BufferedImage BG; static { try { String b = System.getProperty("bg"); if (b != null) BG = javax.imageio.ImageIO.read(new File(b)); } catch (Exception e) { throw new RuntimeException(e); } }
    /** one textured face: 4 corners x,y,z,u,v and colours; tex null = plain */
    record Q(float[] p, int[] c, Tex t, Mode mode, boolean add, boolean smooth, float shade) {}

    static Tex[] magic; static final MagicMesh m = new MagicMesh();
    static Tex any(String f) throws IOException { return new File(f).exists() ? load(f) : new Tex(1, 1, new int[1]); }
    /** One picture. */
    static int frame(com.newuniverse.nusmp.vfx.client.flow.MagicStage st, String[] r, float t, float[] e, float[] g, float lift, String who, OutputStream out) throws Exception {
        set(eye, e[0], e[1], e[2]); set(fw, g[0] - e[0], g[1] - e[1], g[2] - e[2]); unit(fw); cross(rt, fw, new float[]{0, 1, 0}); unit(rt); cross(up, rt, fw); focal = .402f * W;
        sky(); List<Q> q = new ArrayList<>(); dummies(q, who, null); draw(q); q.clear();
        m.begin(eye[0], eye[1] - lift, eye[2], rt[0], rt[1], rt[2], up[0], up[1], up[2], 1f, 1f);
        if (!st.draw(m, r[0], r[1], t, f(r[2]), f(r[3]), f(r[4]), r.length > 5 ? Integer.parseInt(r[5], 16) : 0xFFFFFF)) System.out.println("NOTHING DRAWN: " + r[0] + " " + r[1]);
        for (int i = 0; i < m.quads() * 12; i += 3) m.pos[i + 1] += lift;
        LinkedHashMap<Integer, List<Q>> batch = new LinkedHashMap<>();
        for (int i = 0; i < m.quads(); i++) { int x = m.tex[i]; boolean add = m.add[i]; float[] v = new float[20]; int[] c = new int[4]; for (int k = 0; k < 4; k++) { c[k] = m.col[i * 4 + k]; v[k * 5 + 3] = m.uv[i * 8 + k * 2]; v[k * 5 + 4] = m.uv[i * 8 + k * 2 + 1]; System.arraycopy(m.pos, i * 12 + k * 3, v, k * 5, 3); }
            batch.computeIfAbsent(x * 2 + (add ? 1 : 0), z -> new ArrayList<>()).add(new Q(v, c, magic[x], x == MagicMesh.SOFT ? Mode.SOFT : Mode.MAGIC, add, true, 1)); }
        for (int f = 0; f < magic.length; f++) if (MagicMesh.firm(f)) { List<Q> firm = batch.remove(f * 2); if (firm != null) for (Q z : firm) q.add(new Q(z.p, z.c, z.t, Mode.FIRM, false, !MagicMesh.NAMES[Arrays.asList(magic).indexOf(z.t)].contains("kit_painting") && !MagicMesh.NAMES[Arrays.asList(magic).indexOf(z.t)].contains("kit_draft"), 1)); }
        for (int p = 0; p < 2; p++) for (var b : batch.entrySet()) if (b.getKey() % 2 == p) q.addAll(b.getValue());
        draw(q); if (out != null) write(out); return m.quads();
    }
    /** class, sheet file, out.png, own texture folder, only (page id or -) */
    public static void main(String[] a) throws Exception {
        int w = 400, h = 225; W = w * SS; H = h * SS; rgb = new float[W * H * 3]; depth = new float[W * H];
        magic = new Tex[MagicMesh.NAMES.length]; for (int i = 0; i < magic.length; i++) { String n = MagicMesh.NAMES[i] + ".png"; magic[i] = new File(a[3] + "/" + n).exists() ? load(a[3] + "/" + n) : any(System.getProperty("paint") + n); }
        var st = com.newuniverse.nusmp.vfx.client.flow.MagicStage.of(a[0]); List<String[]> rows = new ArrayList<>(); Set<String> shown = new HashSet<>();
        for (String l : Files.readAllLines(Path.of(a[1]))) { l = l.strip(); if (l.isEmpty() || l.startsWith("#")) continue; String[] r = l.split("\\s+"); shown.add(r[0]); if (a[4].equals("-") || Arrays.asList(a[4].split(",")).contains(r[0])) rows.add(r); }
        for (String p : st.pages()) if (!shown.contains(p)) System.out.println("NOT ON THE SHEET: " + p);
        BufferedImage all = new BufferedImage(w * 5, h * rows.size(), BufferedImage.TYPE_INT_RGB); var g2 = all.createGraphics(); g2.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 15));
        for (int y = 0; y < rows.size(); y++) {
            String[] r = rows.get(y); float dur = f(r[2]), size = f(r[3]), len = f(r[4]); int most = 0; float[] at = {.12f, .35f, .65f, .35f, .75f};
            boolean cast = r[1].equals("cast"), zone = r[1].equals("zone"); float lift = cast ? 1.5f : zone ? 0 : 1, away = zone ? len : cast ? 0 : Math.max(0, len); // zone and burst: len = how far the caster stands from it, 0 = round the caster
            for (float t = 0; t < dur; t += Math.max(1, dur / 40)) { m.begin(-4 - away, 1.62f - lift, 0, 0, 0, 1, 0, 1, 0, 1, 1); st.draw(m, r[0], r[1], t, dur, size, len, r.length > 5 ? Integer.parseInt(r[5], 16) : 0xFFFFFF); most = Math.max(most, m.quads()); }
            for (int k = 0; k < 5; k++) {
                float reach = zone ? size : cast ? len / 2 : 2.5f * size, d = Math.max(4, reach * 1.55f); float[] e, g;
                if (k < 3) { e = new float[]{-4 - away, 1.62f + (k * 0f), 0}; g = new float[]{9 - away, 1.62f, 0}; } else { float c = cast ? len / 2 : 0; e = new float[]{c + d * .25f, 1.6f + d * .30f, d}; g = new float[]{c, zone ? .6f : 1.2f, 0}; }
                var o = new ByteArrayOutputStream(); frame(st, r, dur * at[k], e, g, lift, cast ? "0,0;" + len + ",0" : away > 0 ? -away + ",0;0,0" : "0,0", o); byte[] b = o.toByteArray();
                for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) { int p = (j * w + i) * 3; all.setRGB(k * w + i, y * h + j, (b[p] & 255) << 16 | (b[p + 1] & 255) << 8 | b[p + 2] & 255); }
            }
            String s = r[0] + "  " + r[1] + "  faces " + most; g2.setColor(java.awt.Color.BLACK); g2.drawString(s, 7, y * h + 19); g2.setColor(most > 2600 ? java.awt.Color.RED : java.awt.Color.WHITE); g2.drawString(s, 6, y * h + 18);
            System.out.println(s + (most > 2300 ? "  TOO MANY, stay under 2300" : ""));
        }
        ImageIO.write(all, "jpg", new File(a[2]));
    }
    static float f(String s) { return Float.parseFloat(s); }
    static Q spot(Tex t, float x, float y, float z, float h, int c) { float[] v = new float[20]; float[][] s = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}}; for (int k = 0; k < 4; k++) { for (int j = 0; j < 3; j++) v[k * 5 + j] = (j == 0 ? x : j == 1 ? y : z) + (rt[j] * s[k][0] + up[j] * s[k][1]) * h; v[k * 5 + 3] = s[k][2]; v[k * 5 + 4] = s[k][3]; } return new Q(v, new int[]{c, c, c, c}, t, Mode.SOFT, true, true, 1); }
    /** Plain practice dummies, so the size is clear. */
    static void dummies(List<Q> q, String at, Tex any) {
        if (at.isBlank()) return;
        for (String s : at.split(";")) { String[] n = s.split(","); float x = f(n[0]), z = f(n[1]); float[][] b = {{-.25f, 1.5f, -.25f, .25f, 2f, .25f}, {-.25f, .75f, -.125f, .25f, 1.5f, .125f}, {-.5f, .8f, -.12f, -.25f, 1.5f, .12f}, {.25f, .8f, -.12f, .5f, 1.5f, .12f}, {-.24f, 0, -.12f, -.01f, .75f, .12f}, {.01f, 0, -.12f, .24f, .75f, .12f}}; int i = 0;
            for (float[] c : b) box(q, x + c[0], c[1], z + c[2], x + c[3], c[4], z + c[5], i++ == 0 ? 0xFFC9A66B : 0xFF9A7B4C); }
    }
    static void box(List<Q> q, float a, float b, float c, float d, float e, float g, int col) { float[][] f = {{a, b, c, d, b, c, d, e, c, a, e, c}, {a, b, g, d, b, g, d, e, g, a, e, g}, {a, b, c, a, b, g, a, e, g, a, e, c}, {d, b, c, d, b, g, d, e, g, d, e, c}, {a, e, c, d, e, c, d, e, g, a, e, g}}; float[] s = {.62f, .55f, .48f, .48f, .74f}; for (int i = 0; i < 5; i++) { float[] v = new float[20]; for (int k = 0; k < 4; k++) System.arraycopy(f[i], k * 3, v, k * 5, 3); q.add(new Q(v, new int[]{col, col, col, col}, null, Mode.SOLID, false, false, s[i])); } }

    // ------------------------------------------------------------------ the renderer
    static void sky() {
        boolean day = Boolean.getBoolean("day"); IntStream.range(0, H).parallel().forEach(y -> { for (int x = 0; x < W; x++) { float a = (x + .5f - W / 2f) / focal, b = (y + .5f - H / 2f) / focal, dx = fw[0] + rt[0] * a - up[0] * b, dy = fw[1] + rt[1] * a - up[1] * b, dz = fw[2] + rt[2] * a - up[2] * b; int i = y * W + x; float k = Math.max(0, Math.min(1, dy * 2.2f + .12f)), r = 60 + (18 - 60) * k, g = 56 + (20 - 56) * k, c = 86 + (40 - 86) * k; if (day) { r = 178 + (122 - 178) * k; g = 206 + (166 - 206) * k; c = 255; } depth[i] = Float.MAX_VALUE;
            if (dy < -1e-3f) { float s = -eye[1] / dy, X = eye[0] + dx * s, Z = eye[2] + dz * s, fog = Math.min(1, s / 70); int px = (int) Math.floor(X * 16), pz = (int) Math.floor(Z * 16), h = px * 374761393 + pz * 668265263; h = (h ^ h >>> 13) * 1274126177; float n = .82f + ((h >>> 16 & 255) / 255f) * .3f, e = ((int) Math.floor(X) + (int) Math.floor(Z) & 1) == 0 ? 1 : .955f; r += ((day ? 92 : 44) * n * e - r) * (1 - fog); g += ((day ? 138 : 62) * n * e - g) * (1 - fog); c += ((day ? 56 : 48) * n * e - c) * (1 - fog); depth[i] = s; }
            rgb[i * 3] = r; rgb[i * 3 + 1] = g; rgb[i * 3 + 2] = c; } });
    }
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
                if (q.mode == Mode.FIRM) { if (o[3] <= 1 - a) continue; depth[i] = z; float k = .35f + .65f * o[3]; r *= k * o[0]; g *= k * o[1]; b *= k * o[2]; a = 1; }
                else if (q.mode == Mode.MAGIC) { float d = o[3] - (1 - a); if (d <= 0) continue; float e = 1.7f - 1.35f * Math.min(d * 1.3f, 1), h = step(.62f, 1, d) * .7f * Math.max(r, Math.max(g, b)); r = pow(r, e); g = pow(g, e); b = pow(b, e); r += (1 - r) * h; g += (1 - g) * h; b += (1 - b) * h; a = step(0, .3f, d) * Math.min(1, .35f + a); }
                else { r *= o[0]; g *= o[1]; b *= o[2]; a *= o[3]; } }
            if (q.mode == Mode.SOLID) { if (a < .1f) continue; rgb[i * 3] = r * 255 * q.shade; rgb[i * 3 + 1] = g * 255 * q.shade; rgb[i * 3 + 2] = b * 255 * q.shade; depth[i] = z; }
            else { float k = q.add ? q.mode == Mode.MAGIC ? 1 - .9f * a : 1 : 1 - a; rgb[i * 3] = Math.min(255, rgb[i * 3] * k + r * a * 255); rgb[i * 3 + 1] = Math.min(255, rgb[i * 3 + 1] * k + g * a * 255); rgb[i * 3 + 2] = Math.min(255, rgb[i * 3 + 2] * k + b * a * 255); }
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
