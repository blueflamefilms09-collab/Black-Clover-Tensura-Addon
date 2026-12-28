package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The one dome of the mod: the glass ball of the Sealing Barrier (SealBoxes.glass) and Chrono Stasis (TimeFlow), in any colours. Every dome, bubble or closed space of every magic is this, plus what belongs to its magic. */
public final class Dome {
    private Dome() {}

    /**
     * Clear in the middle, coloured along its outline, a bright lip while it closes upwards out of the ground, one soft light on its upper left.
     * cy = height of the middle, r = radius, close 0..1, heat 0..1 = flares up, left 1..0 = fades, edge = colour of the outline, tint = colour of the clear middle WITH its strength in the alpha (0x20 clear .. 0xC0 night), lip = colour of the rim and the light.
     */
    public static void glass(MagicMesh m, float cy, float r, float close, float heat, float left, int edge, int tint, int lip) {
        float top = PI * close, foot = (float) Math.acos(clamp(cy / r)); if (top <= foot + 0.02f || left <= 0.01f) return;
        boolean in = len(m.eye(0), m.eye(1) - cy, m.eye(2)) < r; float even = (tint >>> 24) / 255f;
        for (int pass = in ? 1 : 0; pass < 2; pass++) {
            int n = pass == 0 ? m.some(12, 6) : 7; for (int i = 0; i <= n; i++) { float g = mix(foot, top, i / (float) n); m.ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(edge, (0.80f + 0.2f * heat) * left) : alpha(tint, (even + 0.12f * heat) * left)); }
            m.turned(SOFT, false, 0, cy, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? RIM : EVEN);
        }
        if (close < 0.98f) { float q = Math.max(0.02f, sin(top) * r), y = -cos(top) * r; m.ring(y - 0.10f, q * 1.004f, alpha(lip, 0)); m.ring(y, q, alpha(lip, left)); m.ring(y + 0.05f, q * 0.98f, alpha(lip, 0)); m.turned(SOFT, true, 0, cy, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        if (in) return;
        axes(m.eye(0), m.eye(1) - cy, m.eye(2)); float up = F[7] < 0 ? -1 : 1, lit = left * clamp((close - 0.75f) * 5), a = -0.40f, b = 0.44f * up, c = 0.80f;
        for (int k = 0; k < 2; k++) m.sprite(SOFT, true, (F[0] * c + F[3] * a + F[6] * b) * r, cy + (F[1] * c + F[4] * a + F[7] * b) * r, (F[2] * c + F[5] * a + F[8] * b) * r, r * (k == 0 ? 0.34f : 0.14f), 0, alpha(k == 0 ? lip : 0xFFFFFFFF, lit * (k == 0 ? 0.35f : 0.8f)));
    }
}
