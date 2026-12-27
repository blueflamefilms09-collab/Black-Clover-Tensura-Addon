package com.newuniverse.nusmp.vfx.client.flow;

import java.io.File; import java.nio.file.*; import java.util.*; import javax.imageio.ImageIO; import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
/** The Black Cat (rank 5 parts of the mod) in a plain stand-in skin, posed for the awakening: gathers, throws the arms open at the roar, stands in the storm. */
class Cat {
    record Bone(String n, float[] p, float rot, List<float[]> cubes) {}
    static List<Bone> bones = new ArrayList<>(); static CatFilm.Tex skin; static final int[] COL = {0xFF181520, 0xFF594D73, 0xFF74425E, 0xFFFAC428, 0xFFBB75FC};
    static void load() throws Exception { skin = CatFilm.of(ImageIO.read(new File("skin.png"))); for (String s : Files.readAllLines(Path.of("parts.txt"))) { String[] n = s.split(" "); if (n[0].equals("B")) bones.add(new Bone(n[1], new float[]{f(n[2]), f(n[3]), f(n[4])}, f(n[5]), new ArrayList<>())); else { float[] c = new float[7]; for (int i = 0; i < 7; i++) c[i] = f(n[i + 1]); bones.get(bones.size() - 1).cubes.add(c); } } }
    static float f(String s) { return Float.parseFloat(s); }
    static float s(float a) { return (float) Math.sin(a); } static float c(float a) { return (float) Math.cos(a); }
    static float claw, lift, lean, crouch;
    /** pitch forward (x), then out sideways (z), about a pivot in pixels; then the lean of the whole body about the hips */
    static void put(float[] v, int k, float x, float y, float z, float[] piv, float rx, float rz, boolean upper) {
        x -= piv[0]; y -= piv[1]; z -= piv[2]; float a = y * c(rx) - z * s(rx), b = z * c(rx) + y * s(rx); y = a; z = b; a = x * c(rz) - y * s(rz); b = y * c(rz) + x * s(rz); x = a + piv[0]; y = b + piv[1]; z += piv[2];
        if (upper) { y -= 12; a = y * c(lean) - z * s(lean); b = z * c(lean) + y * s(lean); y = a + 12 - crouch; z = b; }
        v[k * 5] = x / 16 * .9375f; v[k * 5 + 1] = (y / 16 + lift) * .9375f; v[k * 5 + 2] = z / 16 * .9375f;
    }
    static void box(List<CatFilm.Q> q, float x, float y, float z, float w, float h, float d, int u, int v, float[] piv, float rx, float rz, boolean upper, int col) {
        float X = x + w, Y = y + h, Z = z + d; float[][] p = {{x, Y, Z, X, Y, Z, X, y, Z, x, y, Z}, {x, Y, z, x, Y, Z, x, y, Z, x, y, z}, {X, Y, Z, X, Y, z, X, y, z, X, y, Z}, {X, Y, z, x, Y, z, x, y, z, X, y, z}, {x, Y, z, X, Y, z, X, Y, Z, x, Y, Z}, {x, y, Z, X, y, Z, X, y, z, x, y, z}};
        float[][] t = {{u + d, v + d, w, h}, {u, v + d, d, h}, {u + d + w, v + d, d, h}, {u + 2 * d + w, v + d, w, h}, {u + d, v, w, d}, {u + d + w, v, w, d}}; float day = CatFilm.DAY, dim = .82f + .18f * CatFilm.DIM; float[] sh = {.80f, .62f, .62f, .80f, 1f, .5f};
        for (int i = 0; i < 6; i++) { float[] o = new float[20]; for (int k = 0; k < 4; k++) { put(o, k, p[i][k * 3], p[i][k * 3 + 1], p[i][k * 3 + 2], piv, rx, rz, upper); o[k * 5 + 3] = (t[i][0] + (k == 1 || k == 2 ? t[i][2] : 0)) / 64; o[k * 5 + 4] = (t[i][1] + (k > 1 ? t[i][3] : 0)) / 64; } q.add(new CatFilm.Q(o, col == 0 ? null : new int[]{col, col, col, col}, col == 0 ? skin : null, CatFilm.Mode.SOLID, false, false, sh[i] * (.72f + .28f * day) * dim)); }
    }
    static void draw(List<CatFilm.Q> q, float t) {
        float gather = MagicMesh.smooth(t / 12) * (1 - MagicMesh.smooth((t - 41) / 4)), burst = MagicMesh.smooth((t - 42) / 3.5f) * (1 - MagicMesh.smooth((t - 62) / 12)), stay = MagicMesh.smooth((t - 62) / 12), tremble = gather * MagicMesh.smooth((t - 18) / 14) * .025f * s(t * 4);
        lift = 0; crouch = 1.2f * gather + .5f * stay; lean = .30f * gather - .20f * burst + .05f * stay; float head = .32f * gather - .55f * burst, arm = .55f * gather + .35f * burst - .10f * stay + tremble, out = .20f + .30f * gather + 1.05f * burst + .10f * stay + tremble; float bend = .22f * gather + .10f * stay, wide = .10f * gather + .16f * burst + .08f * stay;
        float[] H = {0, 24, 0}, B = {0, 12, 0}; box(q, -4, 24, -4, 8, 8, 8, 0, 0, H, head, 0, true, 0); box(q, -4, 12, -2, 8, 12, 4, 16, 16, B, 0, 0, true, 0);
        box(q, -8, 12, -2, 4, 12, 4, 40, 16, new float[]{-5, 22, 0}, arm + claw, -out * (1 - Math.min(1, claw)), true, 0); box(q, 4, 12, -2, 4, 12, 4, 32, 48, new float[]{5, 22, 0}, arm, out, true, 0);
        box(q, -4, 0, -2, 4, 12, 4, 0, 16, new float[]{-2, 12, 0}, -bend, -wide, false, 0); box(q, 0, 0, -2, 4, 12, 4, 16, 48, new float[]{2, 12, 0}, bend, wide, false, 0);
        float A = 0, yaw = 0, y = 0, z = 0, x = 0; int i = 0; float[] last = null; float wild = .5f * burst + .25f * gather + .2f;
        for (Bone b : bones) {
            if (b.n.startsWith("ear")) { for (float[] c : b.cubes) box(q, c[0], c[1], -c[2] - c[5], c[3], c[4], c[5], 0, 0, H, head, 0, true, COL[(int) c[6] / 16]); continue; }
            if (last == null) { x = 0; y = b.p[1]; z = b.p[2]; } else { float L = b.p[2] - last[2]; y += L * s(A); x += L * c(A) * s(yaw); z += L * c(A) * c(yaw); }
            A += (float) Math.toRadians(b.rot) + (i == 0 ? .5f * burst : .06f * burst) + .03f * s(t * .3f - i * .5f); yaw += (.05f + .06f * wild) * s(t * (.16f + .10f * burst) - i * .6f); last = b.p; i++;
            for (float[] c : b.cubes) tail(q, c, b.p, x, y, z, A, yaw);
        }
    }
    static void tail(List<CatFilm.Q> q, float[] c, float[] p, float x, float y, float z, float A, float yaw) {
        float[][] n = new float[8][]; for (int i = 0; i < 8; i++) { float a = c[0] + (i & 1) * c[3], b = c[1] + (i >> 1 & 1) * c[4] - p[1], d = c[2] + (i >> 2) * c[5] - p[2], Y = b * c(A) + d * s(A), Z = d * c(A) - b * s(A), X = a * c(yaw) + Z * s(yaw); Z = Z * c(yaw) - a * s(yaw); n[i] = new float[]{x + X, y + Y, -(z + Z)}; }
        int[][] f = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}, {2, 3, 7, 6}, {0, 1, 5, 4}}; float[] sh = {.7f, .8f, .62f, .62f, 1f, .5f}; int col = COL[(int) c[6] / 16];
        for (int i = 0; i < 6; i++) { float[] o = new float[20]; for (int k = 0; k < 4; k++) { float[] v = n[f[i][k]]; put(o, k, v[0], v[1], v[2], new float[]{0, 12, 0}, 0, 0, true); } q.add(new CatFilm.Q(o, new int[]{col, col, col, col}, null, CatFilm.Mode.SOLID, false, false, sh[i] * (.8f + .2f * CatFilm.DAY) * (.82f + .18f * CatFilm.DIM))); }
    }
}
