package com.newuniverse.nusmp.client.motion;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Why: the ball of a morning star must hang from its haft, not float in the shape it was modelled in. A chain of points in the world (blocks): point 0 is the haft's end, the last one the ball.
 * Gravity pulls them, the links keep their length, and because the points live in the world the ball stays behind when the hand moves and swings through. Pure maths, no Minecraft class.
 * <p>
 * Cost: one call is at most {@link SwingMath#MAX_SUBSTEPS} x {@link #PASSES} x {@link SwingMath#MAX_BONES} link corrections, allocation free.
 */
public final class HangMath {
    private HangMath() {}

    /** Blocks per second squared: heavier than the game's own fall, so a short chain does not look like it floats. */
    public static final float GRAVITY = 22f;
    /** Share of the speed lost per second (air and rubbing links). */
    public static final float DRAG = 1.6f;
    public static final float MAX_SPEED = 24f;
    public static final int PASSES = 10;
    /** The haft's end moved further than this in one frame: a teleport or another camera, the chain hangs anew. */
    public static final float JUMP = 1.5f;

    /** A chain drawn longer than this (blocks) is not in a hand but in a menu. */
    public static final float LONGEST = 4f;
    private static final Vector3f A = new Vector3f(), B = new Vector3f(), AT = new Vector3f();
    private static final Matrix4f LINEAR = new Matrix4f();
    private static final Quaternionf Q = new Quaternionf();

    /** The modelled chain as {@code base} draws it: link i's start in {@link #A}, its end in {@link #B}. */
    private static void link(SwingRig rig, int i, Matrix4f base) {
        base.transformPosition(rig.px[i], rig.py[i], rig.pz[i], A);
        boolean ball = i + 1 == rig.n;
        base.transformPosition(ball ? rig.hangX : rig.px[i + 1], ball ? rig.hangY : rig.py[i + 1], ball ? rig.hangZ : rig.pz[i + 1], B);
    }

    /** Fills {@code len} with the links' lengths in blocks and returns their sum. Render thread only, like {@link #bones}. */
    public static float lengths(SwingRig rig, Matrix4f base, float[] len) {
        float sum = 0f;
        for (int i = 0; i < rig.n; i++) {
            link(rig, i, base);
            sum += len[i] = A.distance(B);
        }
        return sum;
    }

    /** The bone matrices: each link turned the short way from where it was modelled to where the chain runs now, one after the other from the haft's end. */
    public static void bones(SwingRig rig, float[] pos, Matrix4f base, Matrix3f baseN, Matrix4f[] mat, Matrix3f[] nrm) {
        LINEAR.set(base).setTranslation(0f, 0f, 0f);
        base.transformPosition(rig.px[0], rig.py[0], rig.pz[0], AT);
        for (int i = 0; i < rig.n; i++) {
            link(rig, i, base);
            float len = A.distance(B);
            B.sub(A);
            int k = i * 3;
            A.set(pos[k + 3] - pos[k], pos[k + 4] - pos[k + 1], pos[k + 5] - pos[k + 2]);
            Q.rotationTo(B, A);
            mat[i].translation(AT).rotate(Q).mul(LINEAR).translate(-rig.px[i], -rig.py[i], -rig.pz[i]);
            nrm[i].rotation(Q).mul(baseN);
            AT.add(A.normalize(len));
        }
    }

    /** The chain at rest: straight down. {@code pos} = x y z per point relative to point 0, n + 1 points. */
    public static void rest(float[] pos, float[] vel, int n, float[] len) {
        pos[0] = pos[1] = pos[2] = 0f;
        for (int i = 1; i <= n; i++) {
            pos[i * 3] = 0f;
            pos[i * 3 + 1] = pos[i * 3 - 2] - len[i - 1];
            pos[i * 3 + 2] = 0f;
        }
        java.util.Arrays.fill(vel, 0, (n + 1) * 3, 0f);
    }

    /**
     * Advances the chain by {@code dt} seconds while point 0 moves by {@code (dx, dy, dz)} blocks.
     *
     * @param len   length of link i (point i to i + 1), blocks
     * @param heavy how many times heavier the ball is than one link
     */
    public static void step(float[] pos, float[] vel, int n, float[] len, float heavy, float dx, float dy, float dz, float dt) {
        if (!(dt > 0f)) return;
        if (!(dx * dx + dy * dy + dz * dz <= JUMP * JUMP)) {
            rest(pos, vel, n, len);
            return;
        }
        int sub = SwingMath.substeps(dt);
        float h = Math.min(dt, SwingMath.MAX_STEP) / sub, keep = Math.max(0f, 1f - DRAG * h), light = 1f / heavy;
        dx /= sub; dy /= sub; dz /= sub;
        for (int s = 0; s < sub; s++) {
            for (int i = 1; i <= n; i++) {
                int k = i * 3;
                vel[k] *= keep;
                vel[k + 1] = vel[k + 1] * keep - GRAVITY * h;
                vel[k + 2] *= keep;
                pos[k] += vel[k] * h - dx;                                         // relative to the haft's end, which has moved on
                pos[k + 1] += vel[k + 1] * h - dy;
                pos[k + 2] += vel[k + 2] * h - dz;
            }
            for (int k = 3; k < (n + 1) * 3; k++) vel[k] -= pos[k] / h;             // with the line after the passes: what the links corrected becomes speed
            for (int p = 0; p <= PASSES; p++) {
                boolean last = p == PASSES;                                        // the last pass walks outwards and only moves the far point: no link is ever stretched
                for (int i = 0; i < n; i++) {
                    int a = i * 3, b = a + 3;
                    float x = pos[b] - pos[a], y = pos[b + 1] - pos[a + 1], z = pos[b + 2] - pos[a + 2];
                    float d = (float) Math.sqrt(x * x + y * y + z * z);
                    if (!(d > 1e-6f)) { x = 0f; y = -1f; z = 0f; d = 1f; }
                    float wa = last || i == 0 ? 0f : 1f, wb = last || i + 1 < n ? 1f : light;
                    float c = (float) (Math.sqrt(x * x + y * y + z * z) - len[i]) / (d * (wa + wb));
                    pos[a] += x * c * wa; pos[a + 1] += y * c * wa; pos[a + 2] += z * c * wa;
                    pos[b] -= x * c * wb; pos[b + 1] -= y * c * wb; pos[b + 2] -= z * c * wb;
                }
            }
            pos[0] = pos[1] = pos[2] = 0f;
            for (int k = 3; k < (n + 1) * 3; k++) vel[k] = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, vel[k] + pos[k] / h));
        }
    }
}
