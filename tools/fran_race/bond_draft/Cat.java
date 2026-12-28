package com.newuniverse.nusmp.vfx.client.flow;

import java.io.File; import java.nio.file.*; import java.util.*; import javax.imageio.ImageIO; import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
/** The Black Cat (rank 5 parts of the mod) in a plain stand-in skin, posed for the awakening: gathers, throws the arms open at the roar, stands in the storm. */
class Cat {
    record Bone(String n, float[] p, float rot, List<float[]> cubes) {}
    static List<Bone> bones = new ArrayList<>(); static CatFilm.Tex skin; static final int[] COL = {0xFF181520, 0xFF594D73, 0xFF74425E, 0xFFFAC428, 0xFFBB75FC};
    static void load() throws Exception { more(); skin = CatFilm.of(ImageIO.read(new File("skin.png"))); for (String s : Files.readAllLines(Path.of("parts.txt"))) { String[] n = s.split(" "); if (n[0].equals("B")) bones.add(new Bone(n[1], new float[]{f(n[2]), f(n[3]), f(n[4])}, f(n[5]), new ArrayList<>())); else { float[] c = new float[7]; for (int i = 0; i < 7; i++) c[i] = f(n[i + 1]); bones.get(bones.size() - 1).cubes.add(c); } } }
    static float f(String s) { return Float.parseFloat(s); }
    static float s(float a) { return (float) Math.sin(a); } static float c(float a) { return (float) Math.cos(a); }
    static float claw, down, forth, lift, lean, crouch, sway, sink;
    /** pitch forward (x), then out sideways (z), about a pivot in pixels; then the lean of the whole body about the hips */
    static void put(float[] v, int k, float x, float y, float z, float[] piv, float rx, float rz, boolean upper) {
        x -= piv[0]; y -= piv[1]; z -= piv[2]; float a = y * c(rx) - z * s(rx), b = z * c(rx) + y * s(rx); y = a; z = b; a = x * c(rz) - y * s(rz); b = y * c(rz) + x * s(rz); x = a + piv[0]; y = b + piv[1]; z += piv[2];
        if (upper) { y -= 12; a = y * c(lean) - z * s(lean); b = z * c(lean) + y * s(lean); y = a; z = b; a = x * c(sway) - y * s(sway); b = y * c(sway) + x * s(sway); x = a; y = b + 12 - crouch; }
        v[k * 5] = x / 16 * .9375f; v[k * 5 + 1] = (y / 16 + lift - sink) * .9375f; v[k * 5 + 2] = z / 16 * .9375f;
    }
    static void box(List<CatFilm.Q> q, float x, float y, float z, float w, float h, float d, int u, int v, float[] piv, float rx, float rz, boolean upper, int col) {
        float X = x + w, Y = y + h, Z = z + d; float[][] p = {{x, Y, Z, X, Y, Z, X, y, Z, x, y, Z}, {x, Y, z, x, Y, Z, x, y, Z, x, y, z}, {X, Y, Z, X, Y, z, X, y, z, X, y, Z}, {X, Y, z, x, Y, z, x, y, z, X, y, z}, {x, Y, z, X, Y, z, X, Y, Z, x, Y, Z}, {x, y, Z, X, y, Z, X, y, z, x, y, z}};
        float[][] t = {{u + d, v + d, w, h}, {u, v + d, d, h}, {u + d + w, v + d, d, h}, {u + 2 * d + w, v + d, w, h}, {u + d, v, w, d}, {u + d + w, v, w, d}}; float day = CatFilm.DAY, dim = .82f + .18f * CatFilm.DIM; float[] sh = {.80f, .62f, .62f, .80f, 1f, .5f};
        for (int i = 0; i < 6; i++) { float[] o = new float[20]; for (int k = 0; k < 4; k++) { put(o, k, p[i][k * 3], p[i][k * 3 + 1], p[i][k * 3 + 2], piv, rx, rz, upper); o[k * 5 + 3] = (t[i][0] + (k == 1 || k == 2 ? t[i][2] : 0)) / 64; o[k * 5 + 4] = (t[i][1] + (k > 1 ? t[i][3] : 0)) / 64; } q.add(new CatFilm.Q(o, col == 0 ? null : new int[]{col, col, col, col}, col == 0 ? skin : null, CatFilm.Mode.SOLID, false, false, sh[i] * (.72f + .28f * day) * dim)); }
    }
    static float ra, rz, la, lz;
    static final int G = -1;
    static float sm(float x) { return MagicMesh.smooth(x); }
    /** ra: how far the sword arm is lifted forward (0 hangs, pi/2 level). */
    static void pose(String sc, float t, float hit) {
        ra = .55f; rz = .16f; la = -.10f; lz = .22f; lean = .04f; sway = 0; crouch = .4f; lift = 0; sink = 0;
        if (sc.equals("meet")) { ra = .5f + .75f * sm(t / 5) * (1 - sm((t - 24) / 6)); }
        float up = sm((t - hit + 5) / 4), dn = sm((t - hit + .4f) / 1.8f), back = sm((t - hit - 5) / 7);
        if (hit < 900) { ra = m(m(ra, 2.75f, up), .75f, dn); ra = m(ra, .55f, back); rz = m(rz, -.35f, dn * (1 - back)); lean += .22f * dn * (1 - back) - .10f * up * (1 - dn); la += -.5f * dn * (1 - back); crouch += 1.2f * dn * (1 - back); }
        if (sc.equals("armour")) { float h = sm((t - 5) / 2) * (1 - sm((t - 14) / 8)), g = sm((t - 33) / 3) * (1 - sm((t - 44) / 6)); lean = .04f - .22f * h; crouch += 1.6f * h; la += .35f * h; ra += .35f * h + .35f * g; }
        float[] o = new float[15], piv = {-5, 22, 0}; float e = .62f; put(o, 0, -6, 12.6f, .6f, piv, G * ra, -rz, true); put(o, 1, -6, 12.6f + 16 * s(e), .6f + 16 * c(e), piv, G * ra, -rz, true); put(o, 2, -6, 12.6f - 16 * c(e), .6f + 16 * s(e), piv, G * ra, -rz, true);
        SwordBond.gx = o[0]; SwordBond.gy = o[1]; SwordBond.gz = o[2]; hand(o[5] - o[0], o[6] - o[1], o[7] - o[2], o[10] - o[0], o[11] - o[1], o[12] - o[2]);
    }
    static float m(float a, float b, float k) { return a + (b - a) * k; }
    static void hand(float a, float b, float d, float x, float y, float z) { float l = (float) Math.sqrt(a * a + b * b + d * d); SwordBond.dx = a / l; SwordBond.dy = b / l; SwordBond.dz = d / l; l = (float) Math.sqrt(x * x + y * y + z * z); SwordBond.sx = x / l; SwordBond.sy = y / l; SwordBond.sz = z / l; }
    static void ownHand(float t, float hit) {
        float up = sm((t - hit + 4) / 3), dn = sm((t - hit + .4f) / 1.8f), back = sm((t - hit - 4) / 6), k = dn * (1 - back), r = up * (1 - dn);
        SwordBond.gx = -.58f + .55f * k - .05f * r; SwordBond.gy = 1.02f + .18f * r - .10f * k; SwordBond.gz = .74f; float a = .16f + .55f * k - .15f * r, b = .80f - .55f * k + .15f * r, d = .55f + .1f * k - .5f * r;
        hand(a, b, d, 0, -d, b);
    }
    // ------------------------------------------------------------------ the sword itself and its armour, from the mod's own files
    static CatFilm.Tex steel, steelGlow, plate, plateGlow; static List<float[]> body = new ArrayList<>(), glow = new ArrayList<>();
    record Cube(String bone, float[] o, float[] s, float[] uv, float inf, float[] rot, float[] piv) {}
    static List<Cube> cubes = new ArrayList<>();
    static void more() throws Exception {
        steel = CatFilm.of(ImageIO.read(new File("sword.png"))); steelGlow = CatFilm.of(ImageIO.read(new File("sword_glow.png"))); plate = CatFilm.of(ImageIO.read(new File("arm.png"))); plateGlow = CatFilm.of(ImageIO.read(new File("arm_glow.png")));
        for (String l : Files.readAllLines(Path.of("sword.txt"))) { String[] n = l.split(" "); if (!n[0].equals("q")) continue; float[] v = new float[23]; for (int i = 0; i < 23; i++) v[i] = f(n[i + 2]); (n[1].equals("0") ? body : glow).add(v); }
        for (String l : Files.readAllLines(Path.of("cubes.txt"))) { String[] n = l.split(" "); float[] v = new float[15]; for (int i = 0; i < 15; i++) v[i] = f(n[i + 1]); cubes.add(new Cube(n[0], new float[]{v[0], v[1], v[2]}, new float[]{v[3], v[4], v[5]}, new float[]{v[6], v[7]}, v[8], new float[]{v[9], v[10], v[11]}, new float[]{v[12], v[13], v[14]})); }
    }
    /** on > 0: steel; on < 0: the double, that solid. */
    static void sword(List<CatFilm.Q> q, float[] g, float[] d, float on) {
        float k = .01222f * .9375f, sx = SwordBond.sx, sy = SwordBond.sy, sz = SwordBond.sz; if (on < 0) { sx = 0; sy = -d[2]; sz = d[1]; }
        float dt = sx * d[0] + sy * d[1] + sz * d[2]; sx -= dt * d[0]; sy -= dt * d[1]; sz -= dt * d[2]; float l = (float) Math.sqrt(sx * sx + sy * sy + sz * sz); sx /= l; sy /= l; sz /= l; float nx = d[1] * sz - d[2] * sy, ny = d[2] * sx - d[0] * sz, nz = d[0] * sy - d[1] * sx;
        for (int pass = 0; pass < 2; pass++) for (float[] v : pass == 0 ? body : glow) {
            float[] o = new float[20]; for (int i = 0; i < 4; i++) { float x = v[i * 5] * k, y = (v[i * 5 + 1] - 16.48f) * k, z = v[i * 5 + 2] * k; o[i * 5] = g[0] + d[0] * y + sx * x + nx * z; o[i * 5 + 1] = g[1] + d[1] * y + sy * x + ny * z; o[i * 5 + 2] = g[2] + d[2] * y + sz * x + nz * z; o[i * 5 + 3] = v[i * 5 + 3] / 128; o[i * 5 + 4] = v[i * 5 + 4] / 128; }
            float ny2 = sy * v[20] + d[1] * v[21] + ny * v[22]; int a = Math.round(255 * Math.abs(on) * (on < 0 ? pass == 0 ? .50f : .9f : .75f)) << 24, c = on < 0 ? a | (pass == 0 ? 0x6C9CFF : 0x66E0FF) : pass == 0 ? 0xFFFFFFFF : a | 0x73BFFF;
            q.add(new CatFilm.Q(o, new int[]{c, c, c, c}, pass == 0 ? steel : steelGlow, on < 0 || pass == 1 ? CatFilm.Mode.SOFT : CatFilm.Mode.SOLID, pass == 1, false, (.78f + .22f * ny2) * (.72f + .28f * CatFilm.DAY)));
        }
    }
    static float[] limb(String b) { return switch (b) { case "x_arm_r" -> new float[]{-5, 22, 0, G * ra, -rz, 1}; case "x_arm_l" -> new float[]{5, 22, 0, la, lz, 1}; case "x_leg_r" -> new float[]{-2, 12, 0, -.10f, -.08f, 0}; case "x_leg_l" -> new float[]{2, 12, 0, .10f, .08f, 0}; default -> new float[]{0, 12, 0, 0, 0, 1}; }; }
    static float[] corner(Cube c, float x, float y, float z) {                                       // geo space, z turned round
        float[] p = {c.piv[0], c.piv[1], -c.piv[2]}; x -= p[0]; y -= p[1]; z -= p[2]; double a = Math.toRadians(c.rot[0]), b = -Math.toRadians(c.rot[2]);  // the way GeoDraw turns it
        float y1 = y * c((float) a) + z * s((float) a), z1 = z * c((float) a) - y * s((float) a), x1 = x * c((float) b) + y1 * s((float) b), y2 = y1 * c((float) b) - x * s((float) b); return new float[]{x1 + p[0], y2 + p[1], z1 + p[2]};
    }
    static float[] places() { float[] r = new float[cubes.size() * 3]; int i = 0; for (Cube c : cubes) { float[] m = mid(c); for (int k = 0; k < 3; k++) r[i++] = m[k]; } return r; }
    static float[] mid(Cube c) { float[] p = corner(c, c.o[0] + c.s[0] / 2, c.o[1] + c.s[1] / 2, -c.o[2] - c.s[2] / 2), l = limb(c.bone), o = new float[5]; put(o, 0, p[0], p[1], p[2], new float[]{l[0], l[1], l[2]}, l[3], l[4], l[5] > 0); return o; }
    static void armour(List<CatFilm.Q> q, float t, float until) {
        if (t < 0) return; int n = cubes.size();
        for (int i = 0; i < n; i++) {
            Cube c = cubes.get(i); float out = SwordBond.away(i, n, t, until); if (out >= .97f) continue; float[] m = mid(c), l = limb(c.bone), piv = {l[0], l[1], l[2]}; SwordBond.path(i, n, out, m[0], m[1], m[2]); float X = SwordBond.at(0), Y = SwordBond.at(1), Z = SwordBond.at(2);
            float e = c.inf, x = c.o[0] - e, y = c.o[1] - e, z = -c.o[2] - c.s[2] - e, w = c.s[0] + 2 * e, h = c.s[1] + 2 * e, d = c.s[2] + 2 * e, x2 = x + w, y2 = y + h, z2 = z + d, u = c.uv[0], v = c.uv[1], W = c.s[0], H = c.s[1], D = c.s[2];
            float[][] p = {{x, y2, z2, x2, y2, z2, x2, y, z2, x, y, z2}, {x, y2, z, x, y2, z2, x, y, z2, x, y, z}, {x2, y2, z2, x2, y2, z, x2, y, z, x2, y, z2}, {x2, y2, z, x, y2, z, x, y, z, x2, y, z}, {x, y2, z, x2, y2, z, x2, y2, z2, x, y2, z2}, {x, y, z2, x2, y, z2, x2, y, z, x, y, z}};
            float[][] uv = {{u + D, v + D, W, H}, {u, v + D, D, H}, {u + D + W, v + D, D, H}, {u + 2 * D + W, v + D, W, H}, {u + D, v, W, D}, {u + D + W, v, W, D}}; float[] sh = {.92f, .70f, .70f, .92f, 1f, .5f}; float size = m(1, .55f, sm(out * 2)), sp = out * 9 + i;
            for (int pass = 0; pass < 2; pass++) for (int j = 0; j < 6; j++) { float[] o = new float[20]; for (int k = 0; k < 4; k++) { float[] r = corner(c, p[j][k * 3], p[j][k * 3 + 1], p[j][k * 3 + 2]); put(o, k, r[0], r[1], r[2], piv, l[3], l[4], l[5] > 0);
                    if (out > 0) { float a = (o[k * 5] - m[0]) * size, b = (o[k * 5 + 1] - m[1]) * size, g = (o[k * 5 + 2] - m[2]) * size, ca = c(sp * sm(out * 3)), sa = s(sp * sm(out * 3)); o[k * 5] = X + a * ca - g * sa; o[k * 5 + 1] = Y + b; o[k * 5 + 2] = Z + g * ca + a * sa; }
                    o[k * 5 + 3] = (uv[j][0] + (k == 1 || k == 2 ? uv[j][2] : 0)) / 128; o[k * 5 + 4] = (uv[j][1] + (k > 1 ? uv[j][3] : 0)) / 128; }
                q.add(new CatFilm.Q(o, new int[]{-1, -1, -1, -1}, pass == 0 ? plate : plateGlow, pass == 0 ? CatFilm.Mode.SOLID : CatFilm.Mode.SOFT, pass == 1, false, sh[j] * (.70f + .30f * CatFilm.DAY))); }
        }
    }
    static void draw(List<CatFilm.Q> q, float t) {
        float head = -lean * .8f, burst = 0, gather = 0, bend = .10f, wide = .08f;
        float[] H = {0, 24, 0}, B = {0, 12, 0}; box(q, -4, 24, -4, 8, 8, 8, 0, 0, H, head, 0, true, 0); box(q, -4, 12, -2, 8, 12, 4, 16, 16, B, 0, 0, true, 0);
        box(q, -8, 12, -2, 4, 12, 4, 40, 16, new float[]{-5, 22, 0}, G * ra, -rz, true, 0); box(q, 4, 12, -2, 4, 12, 4, 32, 48, new float[]{5, 22, 0}, la, lz, true, 0);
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
