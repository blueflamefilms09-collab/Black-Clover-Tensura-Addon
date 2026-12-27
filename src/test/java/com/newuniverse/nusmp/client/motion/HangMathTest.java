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
