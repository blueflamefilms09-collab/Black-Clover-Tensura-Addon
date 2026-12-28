package com.newuniverse.nusmp.client.motion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The ball of a morning star hangs, swings through and never stretches its chain. */
class HangMathTest {
    private static final int N = 8;
    private static final float DT = 1f / 60f;
    private final float[] len = {.06f, .06f, .06f, .06f, .06f, .06f, .06f, .25f}, pos = new float[(N + 1) * 3], vel = new float[(N + 1) * 3];

    private void links() {
        for (int i = 0; i < N; i++) {
            double d = 0;
            for (int k = 0; k < 3; k++) d += Math.pow(pos[i * 3 + 3 + k] - pos[i * 3 + k], 2);
            assertEquals(len[i], Math.sqrt(d), 1e-3, "link " + i);
        }
    }

    @Test
    void atRestItHangsStraightDownAndStaysThere() {
        HangMath.rest(pos, vel, N, len);
        float[] was = pos.clone();
        for (int f = 0; f < 300; f++) HangMath.step(pos, vel, N, len, 12f, 0, 0, 0, DT);
        assertArrayEquals(was, pos, 1e-3f);
    }

    @Test
    void aSwingLeavesTheBallBehindThenItSwingsThroughAndSettles() {
        HangMath.rest(pos, vel, N, len);
        for (int f = 0; f < 12; f++) { HangMath.step(pos, vel, N, len, 12f, .08f, 0, 0, DT); links(); }
        assertTrue(pos[N * 3] < -.2f, "lags behind the hand: " + pos[N * 3]);
        float most = -9;
        for (int f = 0; f < 60; f++) { HangMath.step(pos, vel, N, len, 12f, 0, 0, 0, DT); links(); most = Math.max(most, pos[N * 3]); }
        assertTrue(most > .1f, "swings through: " + most);
        for (int f = 0; f < 900; f++) HangMath.step(pos, vel, N, len, 12f, 0, 0, 0, DT);
        assertTrue(Math.abs(pos[N * 3]) < .03f && pos[N * 3 + 1] < -.6f, "settles under the haft");
    }

    @Test
    void theBonesFollowTheChainWhateverTheHandDoes() {
        SwingRig rig = new SwingRig();
        for (int i = 0; i < 3; i++) rig.addBone(("bone " + i + " " + (i - 1) + " 0 " + (40 + i * 5) + " 0 1 0 0 0 0 1 1 9 .3 5").split(" "));
        rig.addHang("hang 0 70 0 12".split(" "));
        org.joml.Matrix4f[] mat = {new org.joml.Matrix4f(), new org.joml.Matrix4f(), new org.joml.Matrix4f()};
        org.joml.Matrix3f[] nrm = {new org.joml.Matrix3f(), new org.joml.Matrix3f(), new org.joml.Matrix3f()};
        float[] l = new float[3], at = new float[12], v = new float[12];
        for (float turn : new float[] {0f, .7f, 2f, 3.1415927f}) {                        // 0: modelled straight up, the chain must turn right round
            org.joml.Matrix4f base = new org.joml.Matrix4f().translation(3, 1, -2).rotateX(turn).scale(.01f);
            org.joml.Vector3f root = base.transformPosition(new org.joml.Vector3f(0, 40, 0));
            assertEquals(.3f, HangMath.lengths(rig, base, l), 1e-5);
            HangMath.rest(at, v, 3, l);
            HangMath.bones(rig, at, base, new org.joml.Matrix3f().rotateX(turn), mat, nrm);
            for (int i = 0; i < 3; i++) {
                org.joml.Vector3f p = mat[i].transformPosition(new org.joml.Vector3f(0, i == 2 ? 70 : 45 + i * 5, 0));
                assertEquals(0f, p.distance(new org.joml.Vector3f(root).add(0, at[i * 3 + 4], 0)), 1e-4, "bone " + i + " at turn " + turn);
                assertEquals(-1f, nrm[i].transform(new org.joml.Vector3f(0, 1, 0)).y, 1e-3);
            }
        }
    }

    @Test
    void badInputNeverLeavesTheChainBroken() {
        HangMath.rest(pos, vel, N, len);
        HangMath.step(pos, vel, N, len, 12f, 500, 0, 0, DT); links();
        HangMath.step(pos, vel, N, len, 12f, Float.NaN, 0, 0, DT); links();
        HangMath.step(pos, vel, N, len, 12f, .2f, .3f, 0, 5f); links();
        float[] was = pos.clone();
        HangMath.step(pos, vel, N, len, 12f, .1f, 0, 0, 0f);
        assertArrayEquals(was, pos, 0f);
        for (float v : pos) assertTrue(Float.isFinite(v));
    }
}
