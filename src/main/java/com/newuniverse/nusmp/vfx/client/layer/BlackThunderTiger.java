package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.client.OrderMesh;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Why: the beast of the Black Thunder: a tiger's head of solid black blocks with a violet edge, gold eyes, a mane of lightning and a jaw that opens. Its own units: one = a pixel of a block model, x right, y up, z out of the face. About 170 faces. */
final class BlackThunderTiger {
    static final int FUR = 0xFF2A1B48, DARK = 0xFF180E2C, RIM = 0xFFA24BFF, STRIPE = 0xFFC08CFF, EYE = 0xFFFFCB2E, TOOTH = 0xFFF6EEFF, THROAT = 0xFF7A1FB0;
    /** The middle of the bite. */
    private static final float BITE_Y = 2.6f, BITE_Z = 11f, HINGE_Y = 3.5f, HINGE_Z = 1f;

    private final OrderMesh mesh;
    private final Vector3f o = new Vector3f(), r = new Vector3f(), u = new Vector3f(), f = new Vector3f();
    private float s, sin, cos;

    BlackThunderTiger(OrderMesh mesh) { this.mesh = mesh; }

    /** {@code at} = the middle of the bite when {@code bite}, else the middle of the head. {@code jaw} and {@code pitch} in degrees (pitch up is plus). */
    void draw(Vector3f at, Vector3f forward, float scale, float jaw, float pitch, float age, long seed, boolean bite) {
        if (scale <= 0.004f) return;
        s = scale;
        Vector3f flat = new Vector3f(forward.x, 0, forward.z).normalize();
        r.set(-flat.z, 0, flat.x);
        float a = pitch * Mth.DEG_TO_RAD;
        f.set(flat).mul(Mth.cos(a)).add(0, Mth.sin(a), 0);
        u.set(r).cross(f);
        o.set(at).sub(new Vector3f(u).mul((bite ? BITE_Y : 7f) * s)).sub(new Vector3f(f).mul(bite ? BITE_Z * s : 0f));

        still();
        mane(age, seed);
        box(0, 8.5f, 0, 6.6f, 5.5f, 5.6f, FUR, true);                        // skull
        box(-6.4f, 5.2f, 1.6f, 2f, 3.6f, 3.8f, DARK, true);                  // cheeks
        box(6.4f, 5.2f, 1.6f, 2f, 3.6f, 3.8f, DARK, true);
        box(0, 6f, 9f, 4.2f, 2.3f, 4.2f, FUR, true);                         // muzzle
        for (int k = -1; k <= 1; k += 2) {
            spike(k * 5f, 13.6f, -0.6f, 2.5f, 1.4f, k * 6.6f, 19f, -1.4f, FUR, true);      // ears
            mesh.before(0.97f);
            spike(k * 5f, 13.8f, 0.7f, 1.2f, 0.3f, k * 6.2f, 17.2f, -0.2f, THROAT, false);
            eye(k);
            box(k * 3.4f, 13.9f, 1.8f, 0.55f, 0.5f, 3.2f, STRIPE, false);     // stripes: brow and cheeks
            box(k * 7.9f, 7f, 2.4f, 0.7f, 0.5f, 2.2f, STRIPE, false);
            box(k * 7.9f, 4.4f, 2f, 0.7f, 0.5f, 1.8f, STRIPE, false);
            mesh.before(1f);
            tooth(k * 2.9f, 3.9f, 12.1f, 1.05f, -5.6f);                       // the two long fangs
            for (int i = 0; i < 2; i++) tooth(k * (0.7f + i * 1.0f), 3.8f, 12.7f, 0.45f, -1.7f);
            tooth(k * 3.4f, 3.8f, 8.6f, 0.7f, -2.2f);
        }
        mesh.before(0.97f);
        box(0, 13.9f, 2f, 0.7f, 0.6f, 3.6f, STRIPE, false);
        box(0, 7.6f, 13.1f, 1.7f, 0.9f, 0.5f, THROAT, false);                // nose
        mesh.before(1f);

        sin = Mth.sin(jaw * Mth.DEG_TO_RAD); cos = Mth.cos(jaw * Mth.DEG_TO_RAD);
        box(0, 1.6f, 6.6f, 3.7f, 1.3f, 5.8f, DARK, true);                    // lower jaw
        box(0, 3.1f, 6.4f, 2.4f, 0.4f, 4.6f, THROAT, false);
        for (int k = -1; k <= 1; k += 2) {
            tooth(k * 2.3f, 2.8f, 11.6f, 0.9f, 4.4f);
            tooth(k * 0.8f, 2.8f, 12f, 0.45f, 1.5f);
            tooth(k * 2.9f, 2.8f, 8f, 0.65f, 2f);
        }
        still();
    }

    private void still() { sin = 0f; cos = 1f; }

    /** Angry: the inner end lower than the outer one. */
    private void eye(int k) {
        Vector3f in = new Vector3f(point(k * 1.6f, 8.3f, 6.2f)), out = point(k * 5.6f, 10.5f, 6.0f);
        mesh.bright(true);
        mesh.rimmedBar(in, out, 0.85f * s, 0.4f * s, EYE, 0xFF0B0612);
        mesh.bright(false);
    }

    /** Tufts of lightning round the back of the head; they jump to new lengths every two ticks. */
    private void mane(float age, long seed) {
        int beat = (int) (age / 2);
        for (int i = 0; i < 9; i++) {
            float a = (-0.35f + 1.7f * i / 8f) * Mth.PI, c = Mth.cos(a), h = Mth.sin(a), len = 5f + 5f * ElementFx.hash(seed + beat, i, 3);
            spike(c * 5f, 7f + h * 4.6f, -4f, 2.1f, 2.1f, c * (6.5f + len), 7f + h * (6f + len), -8f - len * 0.7f, (i & 1) == 0 ? DARK : FUR, true);
        }
    }

    private Vector3f way(float x, float y, float z) {
        float dy = y * cos - z * sin, dz = z * cos + y * sin;
        return new Vector3f(r).mul(x * s).add(u.x * dy * s, u.y * dy * s, u.z * dy * s).add(f.x * dz * s, f.y * dz * s, f.z * dz * s);
    }

    private Vector3f point(float x, float y, float z) {
        Vector3f hinge = new Vector3f(o).add(new Vector3f(u).mul(HINGE_Y * s)).add(new Vector3f(f).mul(HINGE_Z * s));
        return way(x, y - HINGE_Y, z - HINGE_Z).add(hinge);
    }

    private void box(float x, float y, float z, float hx, float hy, float hz, int col, boolean rim) {
        Vector3f c = point(x, y, z), ax = way(hx, 0, 0), ay = way(0, hy, 0), az = way(0, 0, hz);
        if (rim) mesh.rim(c, ax, ay, az, 0.5f * s, RIM);
        mesh.box(c, ax, ay, az, col);
    }

    private void tooth(float x, float y, float z, float half, float len) {
        mesh.bright(half > 0.8f);
        spike(x, y, z, half, half, x * 0.86f, y + len, z + 0.35f, TOOTH, false);
        mesh.bright(false);
    }

    /** A four-sided point: base middle, half sizes (across and deep), tip. */
    private void spike(float x, float y, float z, float hx, float hz, float tx, float ty, float tz, int col, boolean rim) {
        for (int pass = rim ? 0 : 1; pass < 2; pass++) {
            float g = pass == 0 ? 0.55f : 0f;
            Vector3f c = point(x, y, z), t = point(tx + (tx - x) * g * 0.14f, ty + (ty - y) * g * 0.14f, tz + (tz - z) * g * 0.14f);
            Vector3f way = new Vector3f(t).sub(c).normalize();
            Vector3f ax = way(1, 0, 0).normalize();
            ax.sub(new Vector3f(way).mul(way.dot(ax))).normalize();
            Vector3f az = new Vector3f(way).cross(ax).mul((hz + g) * s);
            ax.mul((hx + g) * s);
            Vector3f[] b = {new Vector3f(c).sub(ax).sub(az), new Vector3f(c).add(ax).sub(az), new Vector3f(c).add(ax).add(az), new Vector3f(c).sub(ax).add(az)};
            Vector3f mid = new Vector3f(c).lerp(t, 0.25f);
            for (int i = 0; i < 4; i++) mesh.face(b[i], b[(i + 1) & 3], t, t, mid, pass == 0 ? RIM : col, pass == 0);
        }
    }
}
