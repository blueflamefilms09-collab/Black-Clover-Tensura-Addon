package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** What a drawing does for the one it is drawn round. {@link FlowTrios#near} hides everything within 1.7 blocks of the eye, and what lies along a dash lies behind who dashed. No allocation, render thread only. */
final class OwnEye {
    private OwnEye() {}

    /** Moves what is nearer than 2.4 blocks away along the line of sight, to 1.8 blocks and more: the picture stays exactly the same, but it is seen. Nothing goes under the ground at the height {@code g}. */
    static void out(MagicMesh m, int from, float g) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = from * 12, n = m.quads() * 12; i < n; i += 3) {
            float x = m.pos[i] - ex, y = m.pos[i + 1] - ey, z = m.pos[i + 2] - ez, d = (float) Math.sqrt(x * x + y * y + z * z); if (d >= 2.4f || d < 0.01f) continue;
            float k = (1.8f + 0.25f * d) / d; if (y < 0) k = Math.max(1, Math.min(k, (g + 0.03f - ey) / y));
            m.pos[i] = ex + x * k; m.pos[i + 1] = ey + y * k; m.pos[i + 2] = ez + z * k;
        }
    }
    /** Has the one who looks just dashed to the end of this cast? */
    static boolean arrived(MagicMesh m, float len) { return len > 3 && Math.abs(m.eye(0) - len) < 0.9f && Math.abs(m.eye(2)) < 0.7f; }
    /** Who dashed sees the drawing of the way run on ahead, from {@code gap} blocks before them. */
    static void ahead(MagicMesh m, int from, float len, float gap) { if (arrived(m, len)) for (int i = from * 12, n = m.quads() * 12; i < n; i += 3) m.pos[i] += len + gap; }
    /** A look that is worn for long: whole for twenty ticks, then half see-through for its wearer, and whole once more just before it ends. */
    static void calm(MagicMesh m, float t, float dur) {
        if (Math.abs(m.eye(0)) > 0.9f || Math.abs(m.eye(2)) > 0.9f) return;
        float k = 1 - 0.5f * MagicMesh.clamp((t - 20) / 12) * (1 - MagicMesh.clamp((t - dur + 14) / 5)); if (k < 1) for (int i = 0, n = m.quads() * 4; i < n; i++) m.col[i] = m.col[i] & 0xFFFFFF | (int) ((m.col[i] >>> 24) * k) << 24;
    }
}
