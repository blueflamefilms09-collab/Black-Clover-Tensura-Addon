package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.ui.art.ArtInk;

import java.util.Map;

/**
 * The live half of the Veldanava hall: the camera of the Blender picture, the dragon's neck and head, and the stands. Space: x right, y away from the viewer, z up. The head follows a point on the screen, the neck
 * follows the head a little later. Pure numbers, no game class. His wings, claws and smoke follow {@link HallLife}. Cost: at most about 3,000 small squares, three draw calls, only while the screen is open.
 */
final class HallScene {
    static final int NECK = 9;
    static final String SKIN = "veldanava_menu/parts", GUESTS = "veldanava_menu/guests", WING = "veldanava_menu/wing";
    private static final double CY = -20.2, CZ = 3.7, FOCAL = 240 / .72, FL = Math.hypot(20.2, 1.3), FY = 20.2 / FL, FZ = 1.3 / FL;

    private final GachaCanvas c;
    private final Map<String, float[]> parts = HallMesh.parts();
    /** The hall is made bigger, around the middle of the screen, when the window is not 16:9. */
    float zoom = 1;
    // the pose, each value on its way to where it should be
    private double yaw, pitch = 22, lean, dip, last = -1;
    private float[] buf = new float[2100 * 20]; private int[] tint = new int[2100]; private int n;
    private final double[] R = new double[9], O = new double[3], H = new double[9], N = new double[3];
    private final double[][] pts = new double[NECK + 1][3];

    HallScene(GachaCanvas c) { this.c = c; }

    // ---------------------------------------------------------------- the camera
    /** Screen place (menu units) and distance of a point of the hall. */
    void project(double x, double y, double z, float[] to) {
        double dy = y - CY, dz = z - CZ, d = dy * FY + dz * FZ, up = dz * FY - dy * FZ, k = FOCAL / d * zoom;
        to[0] = (float) (240 + x * k); to[1] = (float) (135 - up * k); to[2] = (float) d;
    }
    private final float[] at = new float[3];
    private void part(String name, int rgb) {
        float[] m = parts.get(name); if (m == null) return;
        for (int i = 0; i < m.length; i += 20) {
            room(); int o = n * 20;
            for (int j = 0; j < 4; j++) {
                float x = m[i + j * 5], y = m[i + j * 5 + 1], z = m[i + j * 5 + 2];
                project(O[0] + R[0] * x + R[1] * y + R[2] * z, O[1] + R[3] * x + R[4] * y + R[5] * z, O[2] + R[6] * x + R[7] * y + R[8] * z, at);
                buf[o + j * 5] = at[0]; buf[o + j * 5 + 1] = at[1]; buf[o + j * 5 + 2] = at[2]; buf[o + j * 5 + 3] = m[i + j * 5 + 3]; buf[o + j * 5 + 4] = m[i + j * 5 + 4];
            }
            if (area(o) < 0) tint[n++] = 0xFF000000 | rgb;               // only what faces the viewer
        }
    }
    void begin() { n = 0; }
    void end() { end(SKIN); }
    void endGuest() { end(GUESTS); }
    private void end(String skin) { if (n > 0) c.mesh(skin, buf, n, tint); n = 0; }
    private static int rgb(float k) { int v = Math.round(255 * Math.max(0, Math.min(1, k))); return v << 16 | v << 8 | v; }

    // ---------------------------------------------------------------- wings and claws
    /** Both wings, drawn between the wall and the pillars. They turn around the shoulder; the outer half comes a little later. */
    void wings(HallLife l, float room) { begin(); wing("skin0", l, room, -1); wing("skin1", l, room, 1); end(WING); wing("arm0", l, room, -1); wing("arm1", l, room, 1); end(SKIN); }
    private void wing(String name, HallLife l, float room, int s) {
        float[] m = parts.get(name); if (m == null) return; boolean both = name.startsWith("skin"); int col = 0xFF000000 | rgb(room);
        for (int i = 0; i < m.length; i += 20) {
            room(); int o = n * 20;
            for (int j = 0; j < 20; j += 5) {
                double x = m[i + j] - s * 1.7, y = m[i + j + 1] - 6.8, z = m[i + j + 2] - 6.2, d = Math.min(1, Math.hypot(x, z) / 14), a = Math.toRadians(l.lift + (l.late - l.lift) * d) * (.35 + .65 * d), f = Math.toRadians(l.fold) * (.6 + .4 * d), ca = Math.cos(a), sa = Math.sin(a), cf = Math.cos(f), sf = Math.sin(f);
                double u = x * ca - s * z * sa, h = s * x * sa + z * ca; project(s * 1.7 + u * cf - s * y * sf, 6.8 + y * cf + s * u * sf, 6.2 + h, at);
                buf[o + j] = at[0]; buf[o + j + 1] = at[1]; buf[o + j + 2] = Math.min(39, at[2]); buf[o + j + 3] = m[i + j + 3]; buf[o + j + 4] = m[i + j + 4];
            }
            float area = area(o); if (area >= 0 && both) for (int k = 0; k < 5; k++) { float q = buf[o + 5 + k]; buf[o + 5 + k] = buf[o + 15 + k]; buf[o + 15 + k] = q; }      // a wing's skin is seen from both sides
            if (area < 0 || both) tint[n++] = col;
        }
    }
    private void room() { if ((n + 1) * 20 > buf.length) { buf = java.util.Arrays.copyOf(buf, buf.length * 2); tint = java.util.Arrays.copyOf(tint, tint.length * 2); } }
    private float area(int o) { return (buf[o + 5] - buf[o]) * (buf[o + 11] - buf[o + 1]) - (buf[o + 6] - buf[o + 1]) * (buf[o + 10] - buf[o]); }
    private void claws(HallLife l, int rgb) {
        for (int i = 0; i < 6; i++) { turn(-38 * l.claw[i], 0, 0, R); O[0] = (i < 3 ? -1 : 1) * 2.42 + (i % 3 - 1) * .46; O[1] = -.78; O[2] = 3.98 + .05 * l.claw[i]; part("finger" + i, rgb); }
    }

    // ---------------------------------------------------------------- smoke: from his nose, and dust under his wings
    static final int PUFFS = 56;
    /** Per puff: place x y z, speed x y z, age, life, size. */
    final float[][] puffs = new float[PUFFS][9];
    private int nextPuff; private double owed, puffT = -1;
    private void puff(double x, double y, double z, double vx, double vy, double vz, double life, double size) { float[] p = puffs[nextPuff++ % PUFFS]; double[] v = {x, y, z, vx, vy, vz, 0, life, size}; for (int i = 0; i < 9; i++) p[i] = (float) v[i]; }
    private static double rnd(int i) { double v = Math.sin(i * 127.1 + 3.7) * 43758.5453; return v - Math.floor(v); }
    void smoke(double t, HallLife l) {
        double dt = puffT < 0 ? 0 : Math.max(0, Math.min(.1, t - puffT)); puffT = t; float drag = (float) Math.exp(-dt * 1.7);
        for (float[] p : puffs) if (p[6] < p[7]) { p[6] += (float) dt; for (int i = 0; i < 3; i++) { p[i] += p[i + 3] * (float) dt; p[i + 3] *= drag; } p[5] += (float) (dt * .35); }
        owed = l.blow <= 0 ? 0 : owed + dt * (l.blow > 2 ? 46 : 5 + 9 * l.blow);
        for (; owed >= 1; owed--) { int i = nextPuff, side = i % 2 == 0 ? -1 : 1; double x = side * .34, y = -5.05, z = -.1, hard = .7 + 2.6 * l.blow, r = rnd(i) - .5, q = rnd(i + 99) - .5, dx = side * .85 + r * .4, dy = -.75, dz = -.45 + q * .3;
            puff(N[0] + H[0] * x + H[1] * y + H[2] * z, N[1] + H[3] * x + H[4] * y + H[5] * z, N[2] + H[6] * x + H[7] * y + H[8] * z, (H[0] * dx + H[1] * dy + H[2] * dz) * hard, (H[3] * dx + H[4] * dy + H[5] * dz) * hard, (H[6] * dx + H[7] * dy + H[8] * dz) * hard, .9 + .7 * rnd(i + 7), .22 + .10 * l.blow); }
    }
    /** A strong beat of his wings blows dust over the floor. */
    void dust() { for (int i = 0; i < 16; i++) { int s = i % 2 == 0 ? -1 : 1; puff(s * (3.6 + 5 * rnd(i)), -2.5 - 3 * rnd(i + 31), .3 + .5 * rnd(i + 5), s * (2.5 + 3 * rnd(i + 3)), -1.6 - 1.5 * rnd(i + 8), .5 + .8 * rnd(i + 1), 1.4 + .8 * rnd(i + 2), .42 + .3 * rnd(i + 6)); } }

    // ---------------------------------------------------------------- turning
    /** Turn x (nod), then y (tilt), then z (look aside), in degrees: the same order as in Blender. */
    private static void turn(double x, double y, double z, double[] m) {
        double a = Math.toRadians(x), b = Math.toRadians(y), g = Math.toRadians(z), sa = Math.sin(a), ca = Math.cos(a), sb = Math.sin(b), cb = Math.cos(b), sg = Math.sin(g), cg = Math.cos(g);
        m[0] = cg * cb - sg * sa * sb; m[1] = -sg * ca; m[2] = cg * sb + sg * sa * cb; m[3] = sg * cb + cg * sa * sb; m[4] = cg * ca; m[5] = sg * sb - cg * sa * cb; m[6] = -ca * sb; m[7] = sa; m[8] = ca * cb;
    }
    /** Lays -y along (dx, dy, dz), z as near to (0, uy, uz) as it can. */
    private void along(double dx, double dy, double dz, double uy, double uz) {
        double l = -1 / Math.sqrt(dx * dx + dy * dy + dz * dz), yx = dx * l, yy = dy * l, yz = dz * l, xx = yy * uz - yz * uy, xy = -yx * uz, xz = yx * uy; l = 1 / Math.sqrt(xx * xx + xy * xy + xz * xz); xx *= l; xy *= l; xz *= l;
        R[0] = xx; R[3] = xy; R[6] = xz; R[1] = yx; R[4] = yy; R[7] = yz; R[2] = xy * yz - xz * yy; R[5] = xz * yx - xx * yz; R[8] = xx * yy - xy * yx;
    }
    private static double spline(double a, double b, double c, double d, double f) { return .5 * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f * f * f); }

    // ---------------------------------------------------------------- the dragon
    /** Looks at (tx, ty) on the screen, with {@code nod} (0 to 1) bowing his head; {@code quick}: at once (first picture). */
    void look(double t, double tx, double ty, double nod, boolean quick) {
        double dt = last < 0 || quick ? 9 : Math.min(.1, t - last); last = t;
        double wantYaw = 46 * Math.tanh((tx - 240) / 130), wantPitch = 12 + 20 * ArtInk.clamp((float) ((ty - 40) / 200)) + 16 * nod, k = 1 - Math.exp(-dt * 4.2), slow = 1 - Math.exp(-dt * 2.3);
        yaw += (wantYaw - yaw) * k; pitch += (wantPitch - pitch) * k; lean += (Math.sin(Math.toRadians(wantYaw)) * 2.6 - lean) * slow; dip += (nod * .8 + Math.abs(wantYaw) * .008 - dip) * slow;
    }
    private double breath;
    void dragon(double t, boolean blink, HallLife l) {
        int col = rgb(l.room); double jaw = l.jaw, up = pitch + l.nod, side = -yaw * .10 + l.tilt; claws(l, col);
        breath = Math.sin(t * 1.15); double b = breath * .07, hx = lean;
        double[][] p = {{0, 5.9, 5.6}, {0, 5.3, 7.6 + b * .4}, {hx * .4, 3.9, 9.1 + b * .8 - dip * .3}, {hx * .9, 1.7, 9.4 + b - dip * .8}, {hx * 1.02, -.2, 8.6 + b - dip}};
        for (int i = 0; i <= NECK; i++) {
            double q = i / (double) NECK * 4; int s = Math.min((int) q, 3); double f = q - s;
            for (int a = 0; a < 3; a++) pts[i][a] = spline(s == 0 ? 2 * p[0][a] - p[1][a] : p[s - 1][a], p[s][a], p[s + 1][a], s == 3 ? 2 * p[4][a] - p[3][a] : p[s + 2][a], f);
        }
        for (int i = 0; i < NECK; i++) {
            double[] a = pts[i], e = pts[i + 1]; double f = (i + .5) / NECK; along(e[0] - a[0], e[1] - a[1], e[2] - a[2], 1 - f, .2 + f); for (int j = 0; j < 3; j++) O[j] = (a[j] + e[j]) / 2;
            part("neck" + i, col);
        }
        System.arraycopy(pts[NECK], 0, O, 0, 3); System.arraycopy(O, 0, N, 0, 3); turn(up + breath * .8, side, yaw, R); System.arraycopy(R, 0, H, 0, 9);
        part("head", col); part(blink ? "lid" : "eye", blink ? col : rgb(Math.max(l.room, l.eyes)));
        double[] j = new double[9]; turn(up + breath * .8 + 3 + jaw * 13, side, yaw, j); System.arraycopy(j, 0, R, 0, 9); part("jaw", col);      // the shut mouth keeps a thin dark line
    }
    /** Where one of his eyes is on the screen; false while the head hides it. */
    boolean eye(int side, float[] to) {
        double x = side * 1.2, y = -2.05, z = .28; project(N[0] + H[0] * x + H[1] * y + H[2] * z, N[1] + H[3] * x + H[4] * y + H[5] * z, N[2] + H[6] * x + H[7] * y + H[8] * z, to);
        return side * yaw < 26;
    }

    // ---------------------------------------------------------------- the guests
    private final double[] B = new double[9], J = new double[3], W = {0, 1.75, 3.15};
    /** R and O for something that hangs in the joint {@code (x, y, z)} of what (M, P) describes. */
    private void joint(double[] M, double[] P, double x, double y, double z) { double a = P[0] + M[0] * x + M[1] * y + M[2] * z, b = P[1] + M[3] * x + M[4] * y + M[5] * z, c = P[2] + M[6] * x + M[7] * y + M[8] * z; O[0] = a; O[1] = b; O[2] = c; }
    /** Body, head and hair of a guest behind the stone table: drawn before the table. He turns with the pointer, the hair hangs and comes later. */
    void guest(String g, double t, boolean blink, HallLife l) {
        float[] at = parts.get(g + ".at"); if (at == null) return; int col = rgb(l.room);
        breath = Math.sin(t * 1.15); W[0] = lean * .16; W[2] = 3.15 + .035 * breath; turn(-1.2 * breath - 5 * l.up, lean * .7, yaw * .16, B);
        System.arraycopy(B, 0, R, 0, 9); System.arraycopy(W, 0, O, 0, 3); part(g + ".body", col);
        joint(B, W, at[0], at[1], at[2]); System.arraycopy(O, 0, N, 0, 3); turn((pitch - 13) * .8 + l.nod + breath * .7, -yaw * .06 + l.tilt, yaw * .82, H); System.arraycopy(H, 0, R, 0, 9);
        part(g + ".head", col); part(g + (blink ? ".lid" : ".face"), col);
        for (int s = 0; s < 2; s++) { joint(H, N, (2 * s - 1) * at[9], at[10], at[11]); turn(-l.hair * .8 - 2, (2 * s - 1) * -1.5 - l.hair * .7 + lean * -1.2, yaw * .7, R); part(g + ".tail" + s, col); }
    }
    /** His arms, resting on the table, and Miren's cards: drawn after the table. {@code give}: 0 to 1, the hand reaches out with the gift. */
    void guestArms(String g, double t, HallLife l, double give) {
        float[] at = parts.get(g + ".at"); if (at == null) return; int col = rgb(l.room);
        for (int s = 0; s < 2; s++) {
            int q = 2 * s - 1; double wave = s == 1 ? l.wave : 0, r = Math.max(l.up, wave), out = s == (yaw > 0 ? 1 : 0) ? give : 0, tap = l.claw[s == 0 ? 1 : 4];
            joint(B, W, q * at[3], at[4], at[5]); System.arraycopy(O, 0, J, 0, 3); turn(-15 - 118 * r - 32 * out + breath * .8, q * (7 - 34 * r), yaw * .10, R); part(g + ".arm" + s, col);
            joint(R, J, q * at[6], at[7], at[8]); turn(-47 - 122 * r - 28 * out - 17 * tap, q * (20 - 26 * r) + 20 * wave * Math.sin(t * 9), yaw * .10, R); part(g + ".fore" + s, col);
        }
        for (int i = 0; i < 5; i++) { double a = (i - 2) * (.62 + .2 * give); turn(5 * Math.sin(t * .9 + i * 2), 6 * Math.sin(t * 1.1 + i), 14 * Math.sin(t * .7 + i * 1.7), R); O[0] = W[0] + 3.5 * Math.sin(a); O[1] = W[1] - 3.3 * Math.cos(a); O[2] = 5.0 + .75 * Math.abs(i - 2) + .14 * Math.sin(t * 1.4 + i * 1.3) + (i == 2 ? -.8 : .5) * give + 1.2 * l.up; part(g + ".card" + i, col); }
    }

    // ---------------------------------------------------------------- the stands
    static final double SY = -7.2;
    /** {@code lift}: how high the frame floats above its place; {@code down}: how deep it still stands in the floor. */
    void stand(double x, boolean star, double lift, double down, int rgb) {
        turn(0, 0, 0, R); O[0] = x; O[1] = SY; O[2] = -down; part(star ? "base_star" : "base", rgb); O[1] = SY - .3; O[2] = 3.02 + lift - down; part(star ? "frame_star" : "frame", rgb);
    }
}
