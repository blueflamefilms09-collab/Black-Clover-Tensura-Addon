package com.newuniverse.nusmp.client.nameless.hall;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;
import com.newuniverse.nusmp.client.ui.art.ArtInk;

import java.util.Map;

/**
 * The live half of the Veldanava hall: the camera of the Blender picture, the dragon's neck and head, and the stands. Space: x right, y away from the viewer, z up. The head follows a point on the screen, the neck
 * follows the head a little later. Pure numbers, no game class. Cost: at most about 2,000 small squares, one draw call, only while the screen is open.
 */
final class HallScene {
    static final int NECK = 9;
    static final String SKIN = "veldanava_menu/parts";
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
            if ((n + 1) * 20 > buf.length) { buf = java.util.Arrays.copyOf(buf, buf.length * 2); tint = java.util.Arrays.copyOf(tint, tint.length * 2); }
            int o = n * 20;
            for (int j = 0; j < 4; j++) {
                float x = m[i + j * 5], y = m[i + j * 5 + 1], z = m[i + j * 5 + 2];
                project(O[0] + R[0] * x + R[1] * y + R[2] * z, O[1] + R[3] * x + R[4] * y + R[5] * z, O[2] + R[6] * x + R[7] * y + R[8] * z, at);
                buf[o + j * 5] = at[0]; buf[o + j * 5 + 1] = at[1]; buf[o + j * 5 + 2] = at[2]; buf[o + j * 5 + 3] = m[i + j * 5 + 3]; buf[o + j * 5 + 4] = m[i + j * 5 + 4];
            }
            float area = (buf[o + 5] - buf[o]) * (buf[o + 11] - buf[o + 1]) - (buf[o + 6] - buf[o + 1]) * (buf[o + 10] - buf[o]);
            if (area < 0) tint[n++] = 0xFF000000 | rgb;               // only what faces the viewer
        }
    }
    void begin() { n = 0; }
    void end() { if (n > 0) c.mesh(SKIN, buf, n, tint); }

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
    void dragon(double t, boolean blink, double jaw) {
        breath = Math.sin(t * 1.15); double b = breath * .07, hx = lean;
        double[][] p = {{0, 5.9, 5.6}, {0, 5.3, 7.6 + b * .4}, {hx * .4, 3.9, 9.3 + b * .8 - dip * .3}, {hx * .9, 1.7, 9.9 + b - dip * .8}, {hx * 1.02, -.2, 9.2 + b - dip}};
        for (int i = 0; i <= NECK; i++) {
            double q = i / (double) NECK * 4; int s = Math.min((int) q, 3); double f = q - s;
            for (int a = 0; a < 3; a++) pts[i][a] = spline(s == 0 ? 2 * p[0][a] - p[1][a] : p[s - 1][a], p[s][a], p[s + 1][a], s == 3 ? 2 * p[4][a] - p[3][a] : p[s + 2][a], f);
        }
        for (int i = 0; i < NECK; i++) {
            double[] a = pts[i], e = pts[i + 1]; double f = (i + .5) / NECK; along(e[0] - a[0], e[1] - a[1], e[2] - a[2], 1 - f, .2 + f); for (int j = 0; j < 3; j++) O[j] = (a[j] + e[j]) / 2;
            part("neck" + i, 0xFFFFFF);
        }
        System.arraycopy(pts[NECK], 0, O, 0, 3); System.arraycopy(O, 0, N, 0, 3); turn(pitch + breath * .8, -yaw * .10, yaw, R); System.arraycopy(R, 0, H, 0, 9);
        part("head", 0xFFFFFF); part(blink ? "lid" : "eye", 0xFFFFFF);
        double[] j = new double[9]; turn(pitch + breath * .8 + 3 + jaw * 13, -yaw * .10, yaw, j); System.arraycopy(j, 0, R, 0, 9); part("jaw", 0xFFFFFF);      // the shut mouth keeps a thin dark line
    }
    /** Where one of his eyes is on the screen; false while the head hides it. */
    boolean eye(int side, float[] to) {
        double x = side * 1.2, y = -2.05, z = .28; project(N[0] + H[0] * x + H[1] * y + H[2] * z, N[1] + H[3] * x + H[4] * y + H[5] * z, N[2] + H[6] * x + H[7] * y + H[8] * z, to);
        return side * yaw < 26;
    }

    // ---------------------------------------------------------------- the stands
    static final double SY = -7.2;
    /** {@code lift}: how high the frame floats above its place. */
    void stand(double x, boolean star, double lift, int rgb) {
        turn(0, 0, 0, R); O[0] = x; O[1] = SY; O[2] = 0; part(star ? "base_star" : "base", rgb); O[1] = SY - .3; O[2] = 3.02 + lift; part(star ? "frame_star" : "frame", rgb);
    }
}
