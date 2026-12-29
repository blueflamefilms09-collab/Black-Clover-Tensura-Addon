package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.point3;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Thread Magic: braided red thread with a bright edge, woven into knots, webs, cages, looms, a cat, a spider and puppets. */
final class ThreadSpells extends MagicArt {
    private static final String[] PAGES = {"red_thread", "rouge", "arachnes_web", "dancing_doll", "thread_mending", "thread_whip", "tripwire_snare", "thread_needle", "thread_cocoon",
            "puppet_strings", "silk_swing", "razor_weave", "stitching_threads", "thousand_threads", "thread_cage", "crimson_loom"};
    private static final int BIND = 0, ROUGE = 1, WEB = 2, DOLL = 3, MEND = 4, WHIP = 5, TRIP = 6, NEEDLE = 7, COCOON = 8, PUPPET = 9, SILK = 10, RAZOR = 11, STITCH = 12, THOUSAND = 13, CAGE = 14, LOOM = 15;
    private static final int KIT = NAMES.length - 1;                       // the solid figures of this magic (magic_kit_draft.png)
    private static final PaintFigure CAT = new PaintFigure("thread_cat", KIT), SPIDER = new PaintFigure("thread_spider", KIT), CROSS = new PaintFigure("thread_cross", KIT), HAND = new PaintFigure("thread_hand", KIT),
            PIN = new PaintFigure("thread_needle", KIT), PEG = new PaintFigure("thread_stake", KIT), FRAME = new PaintFigure("thread_loom", KIT), SHUTTLE = new PaintFigure("thread_shuttle", KIT), SPOOL = new PaintFigure("thread_spool", KIT);
    private static final int DARK = 0xFF52040F, RED = 0xFFD21530, EDGE = 0xFFFF8C92, HOT = 0xFFFF3355, PALE = 0xFFFFE6E8, SILKLOW = 0xFFC9B8C6, SILKHIGH = 0xFFFFFFFF, WHITE = 0xFFFFFFFF;
    /** The path of the next thread, and how many of its points are set. */
    private static final float[] PX = new float[48], PY = new float[48], PZ = new float[48];
    private static int n;
    /** How much thicker than drawn the threads of the spell in hand are: the ones seen from far or along the look need a rope. */
    private static float fat = 1;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        fat = spell == NEEDLE ? 2.1f : spell == RAZOR ? 1.65f : spell == SILK ? 1.8f : spell == THOUSAND ? 1.5f : 1;
        switch (spell) {
            case BIND -> redThread(m, t, dur, len);
            case DOLL -> doll(m, t, dur, len);
            case MEND -> suture(m, t, dur, len);
            case WHIP -> whip(m, t, dur, len);
            case TRIP -> tripwire(m, t, dur, len);
            case NEEDLE -> needle(m, t, dur, len);
            case PUPPET -> puppet(m, t, dur, len);
            case SILK -> swing(m, t, dur, len);
            case RAZOR -> razor(m, t, dur, len);
            case THOUSAND -> thousand(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        fat = 1;
        switch (spell) {
            case WEB -> web(m, t, dur, r);
            case STITCH -> stitching(m, t, dur, r);
            case CAGE -> cage(m, t, dur, r);
            case LOOM -> loom(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        fat = spell == NEEDLE || spell == THOUSAND ? 2.1f : spell == ROUGE ? 1.8f : 1;
        switch (spell) {
            case ROUGE -> rouge(m, t, dur, p);
            case MEND -> mend(m, t, dur, p);
            case NEEDLE -> pinned(m, t, dur, p);
            case COCOON -> cocoon(m, t, dur, p);
            case THOUSAND -> snag(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the thread itself
    private static void pt(float x, float y, float z) { if (n < PX.length) { PX[n] = x; PY[n] = y; PZ[n++] = z; } }

    /** A braided thread along the path: a banded core, a bright strand that winds across it and a light along one edge. */
    private static void cord(MagicMesh m, float half, float left, int dark, int mid, int edge) {
        int k = n; n = 0;
        if (k < 2 || left < 0.04f) return;
        half *= fat;
        int step = m.detail() < 0.45f && k > 8 ? 2 : 1;
        for (int i = 0; ; i = Math.min(k - 1, i + step)) { m.point(PX[i], PY[i], PZ[i], half, alpha((i / step & 1) == 0 ? mid : dark, left)); if (i == k - 1) break; }
        m.ribbon(MOON, false, 0, 0.4f);
        for (int pass = 0; pass < (step > 1 ? 1 : 2); pass++) {
            for (int i = 0; ; i = Math.min(k - 1, i + step)) {
                int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1);
                float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i];
                float sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = Math.max(1e-5f, len(sx, sy, sz)), o = half * (pass == 0 ? (i / step & 1) == 0 ? 0.62f : -0.62f : 1.0f) / l;
                float near = half * 0.5f / Math.max(0.1f, len(vx, vy, vz));                  // a hair towards the eye, over the core
                m.point(PX[i] + sx * o + vx * near, PY[i] + sy * o + vy * near, PZ[i] + sz * o + vz * near, half * (pass == 0 ? 0.36f : 0.24f), alpha(edge, left));
                if (i == k - 1) break;
            }
            m.ribbon(MOON, false, 0, 0.4f);
        }
    }
    private static void red(MagicMesh m, float half, float left) { cord(m, half, left, DARK, RED, EDGE); }
    private static void silk(MagicMesh m, float half, float left) { cord(m, half, left, SILKLOW, SILKHIGH, HOT); }

    /** A straight thread that sags by {@code sag} and shivers by {@code wave}, {@code part} of the way from a to b, in pieces of about {@code piece} blocks. */
    private static void line(float x0, float y0, float z0, float x1, float y1, float z1, float sag, float wave, float t, float part, float piece) {
        n = 0;
        int k = Math.max(2, Math.min(30, (int) (len(x1 - x0, y1 - y0, z1 - z0) * clamp(part) / piece) + 2));
        for (int i = 0; i < k; i++) {
            float f = part * i / (k - 1), bow = 4 * f * (1 - f), w = wave * sin(f * 17 - t * 1.4f) * sin(PI * f);
            pt(mix(x0, x1, f), mix(y0, y1, f) - sag * bow + w, mix(z0, z1, f) + w * 0.7f);
        }
    }
    /** A ring of thread lying round a middle; its plane is level ({@code upright} 0) or stands across the way of the cast (1). */
    private static void loop(float x, float y, float z, float r, float turn, float open, int k, int upright) {
        n = 0;
        for (int i = 0; i <= k; i++) {
            float a = turn + TAU * open * i / k, c = cos(a) * r, s = sin(a) * r;
            if (upright == 0) pt(x + c, y + 0.03f * r * sin(a * 3 + turn), z + s);
            else pt(x, y + s, z + c);
        }
    }

    /** A bow of thread that faces you: two loops, two tails and a knot. */
    private static void bow(MagicMesh m, float x, float y, float z, float s, float t, float left) {
        if (s < 0.05f) return;
        float dx = m.eye(0) - x, dz = m.eye(2) - z, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), ax = dz / l, az = -dx / l;
        for (int side = -1; side <= 1; side += 2) {
            n = 0;
            for (int i = 0; i <= 12; i++) { float a = TAU * i / 12, u = side * s * (0.5f - 0.5f * cos(a)), v = s * 0.36f * sin(a) * (0.6f + 0.4f * (0.5f - 0.5f * cos(a))) + u * side * 0.22f; pt(x + ax * u, y + v, z + az * u); }
            red(m, 0.075f * s + 0.02f, left);
            n = 0;
            for (int i = 0; i <= 7; i++) { float f = i / 7f, u = side * s * (0.6f * f), v = -s * (0.95f * f) + 0.09f * s * sin(f * 9 - t * 0.35f + side); pt(x + ax * u, y + v, z + az * u); }
            red(m, 0.06f * s + 0.016f, left);
        }
        FlowParts.stone(m, x, y, z, s * 0.15f, t * 0.05f, 0.6f, DARK, HOT);
    }

    /** A glint where a thread is plucked. */
    private static void glint(MagicMesh m, float x, float y, float z, float s, float left) {
        if (left < 0.05f) return;
        m.sprite(SPARK, true, x, y, z, s, 0.4f, alpha(PALE, left));
        m.sprite(SOFT, true, x, y, z, s * 0.6f, 0, alpha(HOT, 0.7f * left));
    }

    /** A flat cross-stitch that faces the way (nx, nz). */
    private static void cross(MagicMesh m, float x, float y, float z, float nx, float nz, float s, float grown, float left) {
        float ax = nz, az = -nx;
        for (int side = -1; side <= 1; side += 2) {
            float g = clamp(grown * 2 - (side < 0 ? 0 : 1));
            if (g <= 0) continue;
            line(x - ax * s * side, y - s, z - az * s * side, x + ax * s * side, y + s, z + az * s * side, 0, 0, 0, g, s * 0.45f);
            red(m, 0.13f * s + 0.015f, left);
        }
    }

    /** The needle figure with its middle at x, y, z, pointing along (dx, dy, dz); {@code size} blocks for a unit, 36 units long. */
    private static void pin(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size) {
        float h = (float) Math.sqrt(dx * dx + dz * dz), yaw = (float) Math.atan2(dx, dz), tip = -(float) Math.atan2(dy, h);
        PaintFigure.rest(); PIN.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, WHITE);
    }

    // ------------------------------------------------------------------ Red Thread: one braided thread ties the foe to the spot with coils, pegs and the bow of fate
    private static void redThread(MagicMesh m, float t, float dur, float len) {
        float out = ease((t + 0.6f) / 6), on = 1 - smooth((t - dur + 6) / 6), tied = smooth((t - 5) / 7), shake = 0.3f * (1 - smooth((t - 4) / 8));
        float show = on * (1 - smooth((t - 30) / 8));                                       // the spool that pays it out, beside your shoulder
        PaintFigure.rest(); SPOOL.draw(m, 0.85f, -0.15f, 1.55f, 0.085f * ease((t + 2) / 4) * show, PI / 2, -t * 0.9f * (1 - smooth((t - 6) / 8)), -99, 99, 0.1f, WHITE);
        n = 0;
        for (int i = 0; i <= 14; i++) { float f = i / 14f, o = 1 - f; pt(o * o * 0.85f + 2 * o * f * 1.6f + f * f * 3.0f, o * o * 0.3f + 2 * o * f * 0.55f - 0.06f * f * f, o * o * 1.55f + 2 * o * f * 1.3f); }
        if (show > 0.04f) red(m, 0.085f, show); else n = 0;
        line(show > 0.5f ? 3.0f : 0, show > 0.5f ? -0.06f : 0, 0, len, -0.25f, 0, 0.35f * (1 - smooth((t - 6) / 6)), shake, t, out, 0.24f);
        red(m, 0.095f, on);
        for (int c = 0; c < 4; c++) {
            float g = smooth((t - 5 - c * 1.6f) / 5); if (g <= 0) continue;
            loop(len, -0.95f + 0.33f * c, 0, mix(2.0f, 0.72f, ease(g)), t * 0.04f + c * 1.9f, g, 20, 0);
            red(m, 0.09f, on);
        }
        for (int k = 0; k < 4; k++) {
            float a = TAU * (k + 0.5f) / 4, x = len + cos(a) * 2.2f, z = sin(a) * 2.2f, g = ease((t - 7 - k) / 5);
            if (g <= 0) continue;
            PaintFigure.rest(); PEG.draw(m, x, -1.5f, z, 0.095f, a, 0, -99, 99, 0.1f, alpha(WHITE, on));
            line(len + cos(a) * 0.68f, -0.1f, sin(a) * 0.68f, x, -0.85f, z, 0.06f, 0, t, g, 0.24f);
            red(m, 0.07f, on);
        }
        if (tied > 0) bow(m, len, 1.6f + 0.25f * (1 - tied), 0, 2.1f * ease((t - 8) / 6), t, on);
        for (int k = 0; k < 2; k++) { float u = frac((t - 14) / 22 + 0.5f * k); if (t > 14) glint(m, len * u, -0.25f * u, 0, 0.3f, on * sin(PI * u)); }
        glint(m, len, -0.2f, 0, 1.3f, 1 - smooth(Math.abs(t - 7) / 4));
    }

    // ------------------------------------------------------------------ Rouge: threads spiral up off the ground and knit a sitting red cat from its paws to its ears
    private static void rouge(MagicMesh m, float t, float dur, float p) {
        float reach = Math.min(1.25f, p / 1.6f), floor = -0.3f, on = 1 - smooth((t - dur + 5) / 5), knit = smooth((t - 3) / (dur * 0.42f)), undo = smooth((t - dur + 7) / 6);
        float high = 1.9f * reach, small = 1 - 0.68f * smooth((t - dur + 9) / 7), size = high / 18.5f * small, edge = (high + 0.3f) * small * knit;
        loop(0, floor + 0.05f, 0, 1.9f * reach * ease((t + 1) / 6), t * 0.12f, 1, 26, 0); red(m, 0.07f, on);
        for (int k = 0; k < 3; k++) {
            n = 0;
            float g = ease((t + 1 - k * 0.5f) / 9);
            for (int i = 0; i <= 16; i++) {
                float f = i / 16f * g, a = TAU * k / 3 + f * 4.6f + t * 0.1f, rad = mix(2.1f, 1.45f, smooth(f * 1.5f)) * reach * (1 + 0.4f * undo);
                pt(cos(a) * rad, floor + (0.05f + (high * 0.45f) * f * (float) Math.sqrt(f)) * (1 - 0.7f * undo), sin(a) * rad);
            }
            red(m, 0.04f, on * (1 - 0.55f * smooth((t - dur * 0.55f) / 4) * (1 - undo)));
        }
        PaintFigure.rest();
        float nod = 0.16f * sin(t * 0.4f);
        PaintFigure.bend(1, 0.05f, 0.25f * sin(t * 0.22f), nod); PaintFigure.bend(2, 0, 0.3f * sin(t * 0.5f), 0.2f * sin(t * 0.33f)); PaintFigure.bend(3, 0, 0, 0.35f * sin(t * 0.5f - 1));
        if (edge > 0.02f) CAT.draw(m, 0, floor, 0, size, -PI / 2 + 0.75f, 0, -99, edge, 0.05f, alpha(WHITE, on));
        if (knit > 0 && knit < 0.999f) { loop(0, floor + edge, 0, 0.8f * reach, t * 1.3f, 1, 18, 0); red(m, 0.06f, on); glint(m, cos(t * 1.3f) * 0.8f * reach, floor + edge, sin(t * 1.3f) * 0.8f * reach, 0.45f, on); }
        float tap = smooth((t - dur * 0.55f) / 3) * (1 - smooth((t - dur * 0.55f - 4) / 5));
        if (tap > 0) {
            glint(m, 0, floor + high + 0.25f, 0, 1.1f * tap, tap);
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.3f, o = 0.6f + 1.7f * ease((t - dur * 0.55f) / 7); line(cos(a) * o * reach, floor + high * 0.6f + sin(a * 2) * 0.3f, sin(a) * o * reach, cos(a) * (o + 0.75f) * reach, floor + high * 0.6f + sin(a * 2) * 0.55f, sin(a) * (o + 0.75f) * reach, -0.15f, 0.05f, t, 1, 0.2f); red(m, 0.045f, tap); }
        }
        float mark = ease((t - 6) / 7) * on;                                                // her mark drawn in the air: a cat's head in thread
        if (mark > 0.04f) catHead(m, 0, floor + high + 1.45f, 0, 0.82f * reach, t, mark);
        for (int k = 0; k < 2; k++) {                                                       // two tails of thread curling up
            float g = ease((t - 1 - k * 2) / 9); if (g <= 0) continue;
            n = 0;
            for (int i = 0; i <= 18; i++) { float f = i / 18f * g, a = k * PI + 0.8f + f * 2.2f + t * 0.05f, o = (1.7f - 0.3f * f + 0.6f * sin(f * PI)) * reach; pt(cos(a) * o, floor + 2.6f * f * reach + 0.25f * sin(f * 9 - t * 0.4f), sin(a) * o); }
            red(m, 0.085f, on);
        }
        float ball = 1 - smooth((t - 4) / 5);
        if (ball > 0) for (int k = 0; k < 3; k++) { loop(0, floor + 0.55f, 0, 0.45f * ball + 0.05f, t * 0.9f + k * 2.1f, 1, 14, k == 0 ? 0 : 1); red(m, 0.06f, ball); }
    }

    /** The outline of a cat's head that faces you, with eyes, nose and whiskers. */
    private static void catHead(MagicMesh m, float x, float y, float z, float s, float t, float left) {
        float dx = m.eye(0) - x, dz = m.eye(2) - z, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), ax = dz / l, az = -dx / l, g = left;
        n = 0;
        for (int i = 0; i <= 34; i++) {
            float a = -PI / 2 + TAU * i / 34 * clamp(g * 1.2f), c = cos(a), e = sin(a), ear = Math.max(0, 1 - Math.abs(Math.abs(a - PI / 2) - 0.75f) / 0.38f);
            if (a > PI * 1.5f) ear = 0;
            float u = c * s * (1.1f + 0.28f * ear), v = e * s * (0.82f + 0.75f * ear);
            pt(x + ax * u, y + v, z + az * u);
        }
        red(m, 0.085f * (0.5f + 0.5f * g), left);
        for (int side = -1; side <= 1; side += 2) {
            float ex = side * 0.45f * s;
            m.point(x + ax * (ex - 0.22f * s * side), y + 0.02f * s, z + az * (ex - 0.22f * s * side), 0.01f, alpha(0xFFFFC51E, left));
            m.point(x + ax * ex, y + 0.1f * s, z + az * ex, 0.15f * s, alpha(0xFFFFD23C, left));
            m.point(x + ax * (ex + 0.24f * s * side), y + 0.22f * s, z + az * (ex + 0.24f * s * side), 0.01f, alpha(0xFFFFF08A, left));
            m.ribbon(MOON, false, 0, 0.4f);
            for (int w = 0; w < 2; w++) { float u0 = side * 0.6f * s, u1 = side * 1.65f * s; line(x + ax * u0, y - 0.28f * s - 0.12f * s * w, z + az * u0, x + ax * u1, y - 0.2f * s - 0.4f * s * w, z + az * u1, -0.06f, 0, t, left, 0.3f); red(m, 0.03f, left); }
        }
        line(x - ax * 0.14f * s, y - 0.2f * s, z - az * 0.14f * s, x + ax * 0.14f * s, y - 0.2f * s, z + az * 0.14f * s, 0.1f * s, 0, t, 1, 0.08f); red(m, 0.05f, left);
    }

    // ------------------------------------------------------------------ Arachne's Web: a great orb web spreads, its rim hauled up on pins, and a red spider lets itself down over the middle
    private static final float RIM = 2.1f;
    private static void web(MagicMesh m, float t, float dur, float r) {
        float spread = ease((t + 1) / 14), on = 1 - smooth((t - dur + 8) / 8);
        int spokes = 12;
        for (int k = 0; k < spokes; k++) {
            float a = TAU * k / spokes + 0.13f, c = cos(a), s = sin(a);
            n = 0;
            for (int i = 0; i <= 12; i++) { float f = i / 12f * spread; pt(c * r * f, 0.07f + RIM * smooth((f - 0.72f) / 0.28f), s * r * f); }
            red(m, 0.075f, on);
            float g = ease((t - 9 - k * 0.5f) / 6);
            if (g > 0) {                                                                  // the pin that holds the rim up
                line(c * r, RIM + 0.07f, s * r, c * r * 1.15f, 0.02f, s * r * 1.15f, 0, 0, t, g, 0.3f); red(m, 0.06f, on);
                FlowParts.stone(m, c * r, RIM + 0.07f, s * r, 0.14f * g, a, 0.5f, DARK, HOT);
            }
        }
        for (int q = 1; q <= 5; q++) {
            float f = q == 5 ? 1f : 0.17f * q + 0.04f, g = smooth((spread - f * 0.75f) / 0.2f); if (g <= 0) continue;
            float y = 0.08f + RIM * smooth((f - 0.72f) / 0.28f);
            for (int k = 0; k < spokes; k++) {
                float a = TAU * k / spokes + 0.13f, b = a + TAU / spokes;
                line(cos(a) * r * f, y, sin(a) * r * f, cos(b) * r * f, y, sin(b) * r * f, q == 5 ? 0.35f : 0.05f, 0, t, g, q == 5 ? 0.3f : 0.55f);
                red(m, q == 5 ? 0.07f : 0.045f, on);
            }
        }
        for (int k = 0; k < 6; k++) {                                                      // feelers that climb whatever stands in it
            float a = TAU * k / 6 + 0.4f, rad = r * 0.43f, g = ease((t - 12 - k) / 10); if (g <= 0) continue;
            n = 0;
            for (int i = 0; i <= 10; i++) { float f = i / 10f * g, w = a + f * 3.4f + 0.3f * sin(t * 0.15f + k); float o = rad * (1 - 0.55f * f); pt(cos(w) * o, 0.08f + 1.5f * f, sin(w) * o); }
            red(m, 0.05f, on);
        }
        float pulse = (t % 20) / 20;                                                       // the cut, once a second
        if (t > 14) for (int k = 0; k < spokes; k += 2) { float a = TAU * k / spokes + 0.13f, f = 1 - pulse; glint(m, cos(a) * r * f, 0.15f + RIM * smooth((f - 0.72f) / 0.28f), sin(a) * r * f, 0.45f, on * sin(PI * pulse)); }
        float drop = ease((t - 4) / 16), y = 6.4f - 3.3f * drop + 0.12f * sin(t * 0.14f);
        line(0, y, 0, 0, 8.2f, 0, 0, 0.03f, t, 1, 0.4f); red(m, 0.06f, on * smooth(t / 5));
        PaintFigure.rest();
        for (int k = 0; k < 8; k++) PaintFigure.bend(1 + k, 0, 0.12f * sin(t * 0.45f + k * 1.7f), (k < 4 ? 1 : -1) * 0.1f * sin(t * 0.33f + k * 2.3f));
        SPIDER.draw(m, 0, y, 0, 0.105f * ease((t - 3) / 8), (float) Math.atan2(m.eye(0), m.eye(2)) + 0.2f * sin(t * 0.09f), 1.25f + 0.12f * sin(t * 0.13f), -99, 99, 0.1f, alpha(WHITE, on));
    }

    // ------------------------------------------------------------------ Dancing Doll: a wooden puppet cross rocks over the foe, strings on head, wrists and ankles, run from your fingers
    private static void doll(MagicMesh m, float t, float dur, float len) {
        float on = clamp(0.45f + t * 0.4f) * (1 - smooth((t - dur + 2) / 2)), w = TAU * t / 20;
        float cx = len, cy = 2.15f + 0.16f * sin(w * 2), cz = 0.18f * sin(w), tilt = 0.28f * sin(w), yaw = -PI / 2 + 0.3f * sin(w + 1.2f);
        PaintFigure.rest(); PaintFigure.bend(0, 0.12f * sin(w + 0.7f), 0, tilt);
        CROSS.draw(m, cx, cy, cz, 0.095f, yaw, 0, -99, 99, 0.1f, alpha(WHITE, on));
        for (int k = 0; k < 5; k++) {
            float bx = k == 4 ? 0 : k < 2 ? (k == 0 ? -1.14f : 1.14f) : 0, bz = k == 4 ? 0 : k < 2 ? 0 : k == 2 ? 0.95f : -0.76f;      // the ends of the two bars
            float ex = cos(yaw) * bx + sin(yaw) * bz, ez = -sin(yaw) * bx + cos(yaw) * bz, ey = cy + tilt * bx;
            float tx = len + (k >= 2 && k < 4 ? 0.1f * sin(w + k) : 0), ty = k == 4 ? 0.5f : k < 2 ? -0.45f + 0.3f * sin(w + k * PI) : -1.3f + 0.22f * Math.max(0, sin(w + k * PI)), tz = k == 4 ? 0 : k < 2 ? (k == 0 ? 0.55f : -0.55f) : k == 2 ? -0.2f : 0.2f;
            line(cx + ex, ey - 0.15f, cz + ez, tx, ty, tz, 0, 0.025f, t, 1, 0.26f); red(m, 0.065f, on);
            if (k < 4) { loop(tx, ty, tz, 0.22f, t * 0.2f, 1, 10, 0); red(m, 0.07f, on); }
        }
        for (int k = -2; k <= 2; k++) {                                                    // your five fingers
            float z0 = 0.34f * k, swing = 0.25f * sin(w + k);
            n = 0;
            for (int i = 0; i <= 18; i++) {
                float f = i / 18f, o = 1 - f, a = o * o, b = 2 * o * f, c = f * f;
                pt(a * 0.25f + b * len * 0.45f + c * cx, a * (-0.25f - 0.04f * k * k) + b * (3.1f + swing - 0.22f * k * k) + c * (cy + 0.3f), a * z0 + b * z0 * 4.2f + c * cz);
            }
            red(m, 0.045f, on);
            loop(0.3f, -0.25f - 0.04f * k * k, z0, 0.1f, 0, 1, 8, 1); red(m, 0.03f, on);
        }
        for (int k = 0; k < 2; k++) { n = 0; float a0 = w + k * PI; for (int i = 0; i <= 10; i++) { float a = a0 + i * 0.2f; pt(len + cos(a) * 1.15f, -1.4f + 0.05f * i * 0.3f, sin(a) * 1.15f); } red(m, 0.055f, on); }      // the steps it is made to dance
    }

    // ------------------------------------------------------------------ Mending: a golden needle circles you, sewing red stitches up the body while the poison is pulled out of you
    private static void mend(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 5) / 5), go = smooth((t + 1) / (dur * 0.7f));
        float head = go * 3.2f * PI + 0.6f, rad = 1.15f;
        n = 0;
        for (int i = 0; i <= 40; i++) { float f = i / 40f, a = head * f; pt(cos(a) * rad, -0.95f + 1.25f * f * go, sin(a) * rad); }
        red(m, 0.05f, on);
        float hy = -0.95f + 1.25f * go;
        pin(m, cos(head + 0.55f) * rad, hy + 0.1f, sin(head + 0.55f) * rad, -sin(head + 0.3f), 0.12f, cos(head + 0.3f), 0.065f);
        glint(m, cos(head) * rad, hy, sin(head) * rad, 0.4f, on);
        for (int k = 0; k < 7; k++) {                                                      // stitches that close as the needle passes
            float a = 1.1f + k * 1.45f, f = a / (3.2f * PI + 0.6f), g = smooth((head - a) / 0.8f); if (g <= 0 || f > 1) continue;
            cross(m, cos(a) * rad * 1.03f, -0.95f + 1.25f * f, sin(a) * rad * 1.03f, cos(a), sin(a), 0.2f, g, on);
        }
        for (int k = 0; k < 6; k++) {                                                      // the poison and the withering come out, dark
            float a = TAU * k / 6 + 0.5f, u = clamp((t - 5 - k * 1.3f) / (dur * 0.55f)); if (u <= 0 || u >= 1) continue;
            n = 0;
            for (int i = 0; i <= 9; i++) { float f = i / 9f, v = u * 1.4f - f * 0.45f, o = 0.45f + 1.5f * v; pt(cos(a + v * 1.6f) * o, -0.35f + 1.9f * v + 0.08f * sin(f * 12 + t), sin(a + v * 1.6f) * o); }
            boolean green = (k & 1) == 0;
            cord(m, 0.075f * (1 - 0.5f * u), on * (1 - smooth((u - 0.65f) / 0.35f)), 0xFF120718, green ? 0xFF2F5A14 : 0xFF2A0E38, green ? 0xFF9BD438 : 0xFF8A4AB8);
        }
        for (int k = 0; k < 5; k++) {                                                      // little red crosses of mended flesh
            float a = TAU * k / 5 + 1.1f, u = frac(t / 14 + rnd(k, 4)), g = smooth((t - 6) / 5);
            if (g > 0) plus(m, cos(a) * 1.45f, -0.6f + 1.6f * u, sin(a) * 1.45f, 0.19f, on * g * sin(PI * u));
        }
        loop(0, -0.92f, 0, 1.5f * ease((t + 1) / 5), -t * 0.15f, 1, 24, 0); red(m, 0.05f, on);
    }

    /** A small cross of healing: white edge, red middle. */
    private static void plus(MagicMesh m, float x, float y, float z, float s, float left) {
        if (left < 0.05f) return;
        float dx = m.eye(0) - x, dz = m.eye(2) - z, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), ax = dz / l, az = -dx / l, ex = dx / l * 0.02f, ez = dz / l * 0.02f;
        for (int k = 0; k < 2; k++) {
            float u = k == 0 ? 1 : 0.62f, w = s * (k == 0 ? 0.48f : 0.26f); int c = alpha(k == 0 ? PALE : RED, left);
            m.point(x + ex * k, y - s * u, z + ez * k, w, c); m.point(x + ex * k, y + s * u, z + ez * k, w, c); m.ribbon(MOON, false, 0, 0.4f);
            m.point(x + ex * k - ax * s * u, y, z + ez * k - az * s * u, w, c); m.point(x + ex * k + ax * s * u, y, z + ez * k + az * s * u, w, c); m.ribbon(MOON, false, 0, 0.4f);
        }
    }

    /** The mending thread to an ally: a needle leads a running seam over to them and ties it off. */
    private static void suture(MagicMesh m, float t, float dur, float len) {
        float out = ease((t + 0.6f) / (dur * 0.45f)), on = 1 - smooth((t - dur + 6) / 6);
        n = 0;
        for (int i = 0; i <= 36; i++) { float f = i / 36f * out; pt(len * f, -0.2f + 1.7f * sin(PI * f), (1.5f * sin(PI * f * 2) + 0.4f * sin(f * PI * 9)) * sin(PI * f)); }
        red(m, 0.085f, on);
        for (int k = 1; k <= 3; k++) {                                                     // big cross-stitches left along the seam
            float at = k * 0.25f; if (out < at) continue;
            cross(m, len * at, -0.2f + 1.7f * sin(PI * at), (1.5f * sin(PI * at * 2) + 0.4f * sin(at * PI * 9)) * sin(PI * at), 1, 0, 0.5f, clamp((out - at) * 5), on);
        }
        float f = out, dx = len, dy = 1.3f * PI * cos(PI * f);
        if (t < dur * 0.6f) pin(m, len * f, -0.2f + 1.7f * sin(PI * f), 1.5f * sin(PI * f * 2) * sin(PI * f), dx, dy, 0, 0.085f);
        float g = smooth((t - dur * 0.4f) / 6);
        if (g > 0) {
            for (int c = 0; c < 2; c++) { loop(len, -0.85f + 0.5f * c, 0, mix(1.7f, 0.75f, g), t * 0.2f + c * 3, g, 18, 0); red(m, 0.075f, on); }
            for (int c = 0; c < 4; c++) { float a = TAU * c / 4 + 0.2f; cross(m, len + cos(a) * 0.85f, 0.75f, sin(a) * 0.85f, cos(a), sin(a), 0.38f, g, on); }
            for (int k = 0; k < 4; k++) { float a = TAU * k / 4 + 0.7f, u = frac(t / 13 + k * 0.27f); plus(m, len + cos(a) * 0.9f, -0.8f + 1.9f * u, sin(a) * 0.9f, 0.2f, on * g * sin(PI * u)); }
        }
        glint(m, len, 0, 0, 1.1f, 1 - smooth(Math.abs(t - dur * 0.45f) / 4));
    }

    // ------------------------------------------------------------------ Thread Whip: a thick bundle of threads swings out wide, cracks ahead and drags back
    private static void whip(MagicMesh m, float t, float dur, float len) {
        float swing = smooth((t - 2) / 7), ext = 0.45f + 0.55f * ease((t - 1) / 7.5f), back = smooth((t - 11) / 6), on = 1 - smooth((t - dur + 3) / 3);
        float side = 4.2f * (1 - swing), reach = len * ext * (1 - 0.55f * back), splay = smooth((t - 6) / 3) * (1 - 0.7f * back);
        for (int k = 0; k < 7; k++) {
            float a = TAU * k / 7 + t * 0.25f, own = (k % 3 - 1);                            // three tails
            n = 0;
            for (int i = 0; i <= 20; i++) {
                float f = i / 20f, tail = smooth((f - 0.35f) / 0.65f), twist = a + f * 10, fan = 0.1f + 0.12f * tail;
                float z = side * sin(PI * f * 0.75f) + 1.1f * sin(PI * f) * cos(t * 0.55f - f * 3) * (1 - swing * 0.7f) + own * 1.7f * splay * tail * tail;
                float y = -0.35f + (1.7f - 0.5f * swing) * sin(PI * f) * (1 - 0.35f * swing) - 0.35f * f * swing + (own == 0 ? 1.0f : -0.1f) * splay * tail * tail;
                pt(mix(0.4f, reach - 0.25f * Math.abs(own), f) + cos(twist) * fan * 0.5f, y + sin(twist) * fan, z + cos(twist) * fan);
            }
            float ex = PX[n - 1], ey = PY[n - 1], ez = PZ[n - 1];
            if (k < 3) red(m, 0.12f, on); else cord(m, 0.065f, on, DARK, HOT, PALE);
            if (k < 3) { for (int b = 0; b < 4; b++) { float c = TAU * b / 4 + t * 0.3f; thorn(m, ex, ey, ez, 0.45f, sin(c) * 0.55f, cos(c) * 0.55f, 0.12f, DARK, HOT); } }      // barbs at the ends
        }
        float sweep = 1 - smooth((t - 8) / 5);
        if (sweep > 0.04f) for (int k = 0; k < 3; k++) {                                     // the swoosh its tips leave in the air
            float from = side, to = 4.2f * clamp((t + 1) / 3);
            for (int i = 0; i <= 12; i++) { float f = i / 12f, z = mix(from, to, f); m.point(len * ext - 0.35f * z * z * 0.25f - 0.4f * k, -0.5f + 0.45f * k + 0.5f * sin(PI * f), z, 0.14f * (1 - f) + 0.01f, alpha(k == 1 ? PALE : HOT, sweep * (1 - 0.7f * f))); }
            m.ribbon(STREAK, false, 1, t * 0.1f);
        }
        float crack = span(t, 5, 6.5f, 10, 15);
        if (crack > 0) for (int q = -1; q <= 1; q++) {
            float cz = q * 1.7f, cy = -0.55f + (q == 0 ? 1.0f : -0.1f);
            glint(m, len, cy, cz, 1.6f * crack, crack);
            for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + q, o = 0.3f + 1.0f * ease((t - 7.5f) / 5); line(len, cy + sin(a) * 0.3f, cz + cos(a) * 0.3f, len, cy + sin(a) * o, cz + cos(a) * o, 0, 0, t, 1, 0.3f); red(m, 0.06f, crack); }
        }
        if (back > 0) for (int k = 0; k < 3; k++) {                                        // dragged toward you
            float x = len - (len - 1.5f) * frac(back + k / 3f);
            line(x + 0.8f, -0.4f, -1.9f, x, -0.4f, 0, 0, 0, t, 1, 0.3f); red(m, 0.075f, on);
            line(x, -0.4f, 0, x + 0.8f, -0.4f, 1.9f, 0, 0, t, 1, 0.3f); red(m, 0.075f, on);
        }
    }

    // ------------------------------------------------------------------ Tripwire Snare: pegs burst from the ground in a fan and trip threads snap tight between them
    private static void tripwire(MagicMesh m, float t, float dur, float len) {
        float on = 1 - smooth((t - dur + 3) / 3), ground = -1.55f;
        for (int row = 0; row < 2; row++) {
            int pegs = row == 0 ? 4 : 5;
            float rad = len * (row == 0 ? 0.5f : 1f);
            for (int k = 0; k < pegs; k++) {
                float a = -1.0f + 2.0f * k / (pegs - 1) + row * 0.04f, x = cos(a) * rad, z = sin(a) * rad, up = ease((t + 0.8f - row * 1.2f - k * 0.25f) / 3.5f);
                PaintFigure.rest(); PEG.draw(m, x, ground - 1.1f * (1 - up), z, 0.105f, a, 0.16f * sin(k * 3.7f), ground - 0.05f, 99, 0.05f, WHITE);
                if (k + 1 >= pegs) continue;
                float b = -1.0f + 2.0f * (k + 1) / (pegs - 1) + row * 0.04f, X1 = cos(b) * rad, Z1 = sin(b) * rad;
                float snap = ease((t - 2.5f - row) / 2.5f), quiver = 0.16f * (1 - smooth((t - 4 - row) / 8)) * sin(t * 2.6f + k);
                if (snap <= 0) continue;
                line(x, ground + 0.75f * snap, z, X1, ground + 0.35f * snap, Z1, 0, quiver, t, 1, 0.24f); red(m, 0.07f, on);
                line(x, ground + 0.18f * snap, z, X1, ground + 0.9f * snap, Z1, 0, -quiver, t, 1, 0.24f); red(m, 0.055f, on);
                if ((k & 1) == row) glint(m, mix(x, X1, 0.5f), ground + 0.5f, mix(z, Z1, 0.5f), 0.45f, on * (1 - smooth(Math.abs(t - 5 - row) / 4)));
            }
        }
        for (int k = 0; k < 4; k++) {                                                      // four loops whip shut round the ankles
            float a = -0.75f + 0.5f * k, rad = len * (0.68f + 0.1f * (k & 1)), g = smooth((t - 4 - k * 0.5f) / 4); if (g <= 0) continue;
            float x = cos(a) * rad, z = sin(a) * rad;
            loop(x, ground + 0.12f + 0.75f * g, z, mix(1.0f, 0.3f, g), t * 0.3f + k, 1, 14, 0); red(m, 0.055f, on);
            line(x, ground + 0.02f, z, x, ground + 0.12f + 0.75f * g, z + mix(1.0f, 0.3f, g), 0, 0, t, 1, 0.3f); red(m, 0.04f, on);
        }
        float hand = 1 - smooth((t - 6) / 5);
        if (hand > 0) for (int k = 0; k < 5; k++) { float a = -1.0f + 0.5f * k; line(0.35f, -0.35f, 0.12f * (k - 2), cos(a) * len * 0.5f, ground + 0.5f, sin(a) * len * 0.5f, 0.3f, 0.04f, t, ease((t + 1) / 3), 0.3f); red(m, 0.035f, hand); }
    }

    // ------------------------------------------------------------------ Thread Needle: a great spun needle drills through the air, its thread winding behind it
    private static void needle(MagicMesh m, float t, float dur, float len) {
        float on = 1 - smooth((t - dur + 4) / 4), x = Math.min(len - 0.6f, 2.6f + 1.6f * Math.max(0, t - 1)), flying = 1 - smooth((t - 1 - len / 1.6f) / 3);
        float spin = 1 - smooth((t - 13) / 8);
        if (spin > 0) {                                                                    // the spindle it was spun on, a star of thread beside the shoulder
            for (int k = 0; k < 5; k++) {
                n = 0;
                for (int i = 0; i <= 12; i++) { float f = i / 12f, a = t * 0.9f + TAU * k / 5 + f * 2.6f, o = f * (0.45f + 1.05f * ease((t + 1) / 4)); pt(1.6f - 0.5f * f, 0.3f + sin(a) * o, 1.35f + cos(a) * o); }
                red(m, 0.065f, spin);
            }
        }
        n = 0;                                                                             // the thread back to the hand
        for (int i = 0; i <= 26; i++) { float f = i / 26f, u = 0.3f + (x - 2.0f) * f; pt(u, -0.15f + 0.5f * off(u) * f + 0.09f * flying * sin(f * 17 - t * 1.4f) * sin(PI * f), 1.35f * off(u) * smooth(f * 3)); }
        red(m, 0.08f, on);
        for (int k = 0; k < 2; k++) {                                                      // the hard twist round it
            float back = Math.min(x - 0.4f, 9f);
            n = 0;
            for (int i = 0; i <= 30; i++) { float f = i / 30f, u = x - 0.6f - back * f, a = u * 2.2f - t * 1.9f + k * PI, o = 0.22f + 0.85f * sin(PI * Math.min(1, f * 1.5f)) * (1 - f * 0.55f); pt(u, -0.1f + 0.5f * off(u) + sin(a) * o, 1.35f * off(u) + cos(a) * o); }
            red(m, 0.075f, on * Math.max(flying, 0.85f));
        }
        float z = 1.35f * off(x), y = -0.1f + 0.5f * off(x);
        pin(m, x - 0.4f, y, z, 1, -0.04f * off(x), -0.15f * off(x), 0.18f);
        for (int k = 1; k <= 3; k++) {                                                      // knots it leaves tied along the thread
            float at = len * (0.2f + 0.2f * k), g = smooth((x - at) / 2); if (g <= 0) continue;
            float age = t - 1 - at / 1.6f, o = 0.75f + 0.09f * Math.max(0, age);
            for (int w = 0; w < 4; w++) { float a = TAU * w / 4 + k * 0.7f + t * 0.2f; thorn(m, at, -0.1f + 0.5f * off(at), 1.35f * off(at), 0.1f, sin(a) * o * g, cos(a) * o * g, 0.11f * on, DARK, HOT); }
        }
        if (flying > 0) glint(m, x + 1.3f, y, z, 1.1f, flying);
    }
    /** How far beside the line of the cast something still is at x: it starts at your shoulder and closes on it. */
    private static float off(float x) { return 1 - smooth((x - 2.6f) / 9); }

    // ------------------------------------------------------------------ the needle's hit: three needles pin the foe to the spot and a knot winds round
    private static void pinned(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 5) / 5);
        for (int k = 0; k < 3; k++) {
            float a = TAU * k / 3 + 0.5f, g = ease((t + 1 - k * 1.3f) / 3.5f), c = cos(a), s = sin(a);
            if (g <= 0) continue;
            float o = 1.6f + 2.2f * (1 - g), h = 1.75f + 2.0f * (1 - g);
            pin(m, c * o * 0.8f, h * 0.8f - 0.1f, s * o * 0.8f, -c, -0.95f, -s, 0.135f * p);
            line(c * o * 1.55f, h * 1.55f, s * o * 1.55f, c * 2.6f, -0.95f, s * 2.6f, 0.1f, 0, t, g, 0.3f); red(m, 0.1f, on);      // the thread from its eye to the ground
        }
        for (int c = 0; c < 3; c++) { float g = smooth((t - 3 - c) / 5); if (g > 0) { loop(0, -0.55f + 0.35f * c, 0, mix(1.4f, 0.55f, g), t * 0.25f + c * 2, g, 16, 0); red(m, 0.055f, on); } }
        float ex = m.eye(0), ez = m.eye(2), el = Math.max(1e-4f, (float) Math.sqrt(ex * ex + ez * ez)); ex /= el; ez /= el;
        for (int side = -1; side <= 1; side += 2) {                                        // one great stitch pulled across it, on your side
            float g = ease((t - 3 - (side > 0 ? 2 : 0)) / 4), wx = ez * 1.3f * p * side, wz = -ex * 1.3f * p * side;
            if (g > 0) { line(ex * 0.6f - wx, 1.2f * p, ez * 0.6f - wz, ex * 0.6f + wx, -0.8f, ez * 0.6f + wz, 0, 0, t, g, 0.3f); red(m, 0.13f, on); }
        }
        float hit = 1 - smooth(Math.abs(t - 3) / 4);
        glint(m, 0, 0, 0, 2.0f * p * hit, hit);
        for (int k = 0; k < 8; k++) { float a = TAU * k / 8, o = 0.4f + 1.5f * p * ease((t - 2) / 7); line(cos(a) * o * 0.4f, -0.9f, sin(a) * o * 0.4f, cos(a) * o, -0.93f, sin(a) * o, 0, 0, t, 1, 0.3f); red(m, 0.05f, on * smooth((t - 2) / 2)); }
    }

    // ------------------------------------------------------------------ Thread Cocoon: an open lattice of thread winds up round you, bristling with barbs
    private static void cocoon(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 8) / 8), grow = smooth((t + 1.5f) / 14), turn = t * 0.035f;
        for (int k = 0; k < 10; k++) {
            float way = k < 5 ? 1 : -1, a0 = TAU * (k % 5) / 5 + turn;
            n = 0;
            for (int i = 0; i <= 12; i++) { float f = i / 12f * grow, a = a0 + way * f * 3.3f; float o = shape(f); pt(cos(a) * o, -1.0f + 1.4f * f, sin(a) * o); }
            red(m, 0.038f, on);
        }
        for (int q = 0; q < 3; q++) {
            float f = q == 0 ? 0.03f : q == 1 ? 0.45f : 0.97f; if (grow < f) continue;
            loop(0, -1.0f + 1.4f * f, 0, shape(f), -turn * 2 + q, 1, 22, 0); red(m, 0.055f, on);
        }
        for (int k = 0; k < 14; k++) {                                                     // the barbs that sting whoever strikes
            float f = 0.1f + 0.75f * frac(k * 0.382f), a = k * 2.4f + turn, o = shape(f), g = smooth((grow - f) / 0.15f) * (1 + 0.15f * sin(t * 0.3f + k));
            if (g > 0) thorn(m, cos(a) * o, -1.0f + 1.4f * f, sin(a) * o, cos(a) * 0.62f * g, 0.16f, sin(a) * 0.62f * g, 0.09f, DARK, PALE);
        }
        float wrap = 1 - smooth((t - 10) / 8);
        if (wrap > 0) for (int k = 0; k < 3; k++) { loop(0, -0.8f + 0.45f * k, 0, mix(2.4f, 1.05f, ease(t / 12)), t * 0.55f + k * 2, 0.8f, 20, 0); red(m, 0.05f, wrap); }
    }
    private static float shape(float f) { return (0.62f + 0.55f * sin(PI * (0.08f + 0.8f * f))) * (1 - 0.1f * f); }

    // ------------------------------------------------------------------ Puppet Strings: a giant gloved hand appears over the foe and pulls its five strings tight
    private static void puppet(MagicMesh m, float t, float dur, float len) {
        float on = 1 - smooth((t - dur + 6) / 6), in = ease((t + 1) / 7), yank = smooth((t - 7) / 3);
        float hx = len - 0.75f, hy = 3.05f + 1.6f * (1 - in) + 0.3f * yank + 0.05f * sin(t * 0.22f), s = 0.128f;
        PaintFigure.rest();
        PaintFigure.bend(0, 0.22f, 0, 0.06f * sin(t * 0.18f));
        for (int k = 0; k < 4; k++) { float c = 0.55f + 0.16f * sin(t * 0.35f + k * 1.4f) * yank - 0.3f * (1 - yank); PaintFigure.bend(1 + k * 2, c, 0, 0); PaintFigure.bend(2 + k * 2, c * 1.15f, 0, 0); }
        PaintFigure.bend(9, 0.6f, 0, 0); PaintFigure.bend(10, 0.5f, 0, 0);
        HAND.draw(m, hx, hy, 0, s * (0.5f + 0.5f * in), PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, on));
        for (int k = 0; k < 5; k++) {
            float fz = k == 0 ? 0.65f : k == 1 ? 0.23f : k == 2 ? -0.22f : k == 3 ? -0.65f : 1.25f;                                    // the finger tips
            float fx = hx + (k == 4 ? 0.76f : 1.8f), fy = hy - (k == 4 ? 0.62f : 1.32f) + 0.07f * sin(t * 0.35f + k * 1.4f);
            float tx = len + (k == 1 || k == 2 ? 0 : 0.05f), ty = k == 0 || k == 3 ? -0.3f : k == 4 ? -1.15f : k == 1 ? 0.5f : -1.15f, tz = k == 0 ? 0.55f : k == 3 ? -0.55f : k == 4 ? 0.22f : k == 2 ? -0.22f : 0;
            float g = ease((t - 1 - k * 0.6f) / 5);
            if (g <= 0) continue;
            line(fx, fy, fz, tx, ty, tz, 0.0f, 0.1f * (1 - yank), t, g, 0.24f); red(m, 0.072f, on);
            if (g > 0.95f) { loop(tx, ty, tz, mix(0.55f, 0.25f, yank), t * 0.1f + k, 1, 10, 0); red(m, 0.075f, on); }
        }
        n = 0;                                                                             // the line from your own hand up to it
        for (int i = 0; i <= 26; i++) { float f = i / 26f * ease((t + 0.6f) / 5), o = 1 - f; pt(o * o * 0.35f + 2 * o * f * len * 0.35f + f * f * (hx - 1.75f), o * o * -0.3f + 2 * o * f * 0.5f + f * f * (hy + 0.3f), 2 * o * f * 2.4f); }
        red(m, 0.095f, on);
        float flash = 1 - smooth((t - 4) / 7);
        if (flash > 0) for (int k = 0; k < 5; k++) { float a = TAU * k / 5 - PI / 2; line(0.8f, -0.15f, 0, 0.8f, -0.15f - sin(a) * 1.5f * ease((t + 1) / 4), cos(a) * 1.5f * ease((t + 1) / 4), 0.1f, 0, t, 1, 0.3f); red(m, 0.045f, flash); }
        glint(m, len, -0.2f, 0, 1.6f, 1 - smooth(Math.abs(t - 9) / 4));
    }

    // ------------------------------------------------------------------ Silk Swing: pale silk catches a point high ahead and you sweep down under it in a long arc
    private static void swing(MagicMesh m, float t, float dur, float len) {
        float u = ease((t + 0.8f) / (dur * 0.65f)), on = 1 - smooth((t - dur + 3) / 3);
        float ax = len * 0.62f, ay = 3.9f, az = 0.35f;
        float px = len * u, py = -1.05f * sin(PI * u), pz = 1.15f * sin(PI * u);
        line(px, py + 0.25f, pz, ax, ay, az, 0, 0.02f, t, 1, 0.26f); silk(m, 0.1f, on);
        for (int k = 0; k < 9; k++) {                                                      // where it has stuck
            float a = TAU * k / 9 + 0.2f, o = 1.25f * ease((t + 1) / 3);
            line(ax, ay, az, ax + cos(a) * o * 0.4f, ay + sin(a) * o * 0.7f, az + cos(a) * o * 0.8f, 0, 0, t, 1, 0.3f); silk(m, 0.035f, on);
        }
        loop(ax, ay, az, 0.55f * ease((t + 1) / 3), 0.3f, 1, 16, 1); silk(m, 0.035f, on);
        for (int k = 0; k < 4; k++) {                                                      // the sweep you leave behind you
            float lift = 0.32f * k - 0.45f, late = k * 0.035f;
            n = 0;
            for (int i = 0; i <= 26; i++) { float f = Math.max(0, u - late) * i / 26f; pt(len * f, -1.05f * sin(PI * f) + lift * (0.4f + 0.6f * sin(PI * f)), 1.15f * sin(PI * f) + 0.2f * (k - 1.5f) * sin(PI * f)); }
            silk(m, k == 1 ? 0.075f : 0.045f, on * (1 - smooth((t - dur * 0.55f - k) / 4)));
        }
        for (int k = 0; k < 4; k++) { float f = u * (0.25f + 0.2f * k), x = len * f, y = -1.05f * sin(PI * f), z = 1.15f * sin(PI * f); line(x, y + 0.2f, z, ax, ay, az, 0.25f, 0, t, 1, 0.4f); silk(m, 0.022f, on * 0.8f * (1 - smooth((t - 4) / 6))); }
        for (int k = -1; k <= 1; k += 2) { line(0.3f, -0.4f, 0.1f * k, 1.6f, 1.2f + 0.2f * k, 2.0f * k, 0.25f, 0.03f, t, ease((t + 1) / 3), 0.25f); silk(m, 0.06f, 1 - smooth((t - 4) / 6)); }      // two stays thrown out to the sides
        glint(m, px, py, pz, 0.8f, on * (1 - smooth((t - 7) / 3)));
    }

    // ------------------------------------------------------------------ Razor Weave: a wide diamond net of sharpened thread sweeps out over the cone
    private static void razor(MagicMesh m, float t, float dur, float len) {
        float go = ease((t + 1) / (dur * 0.7f)), on = 1 - smooth((t - dur + 4) / 4), rad = mix(2.2f, len, go);
        float half = 1.1f, lo = -1.45f, hi = 0.85f;
        for (int k = 0; k < 7; k++) for (int way = -1; way <= 1; way += 2) {
            float a0 = -half + 2 * half * k / 6f;
            n = 0;
            for (int i = 0; i <= 7; i++) { float f = i / 7f, a = a0 + way * (f - 0.5f) * 0.75f; if (a < -half - 0.02f || a > half + 0.02f) { if (n > 1) break; n = 0; continue; } net(a, mix(lo, hi, f), rad); }
            cord(m, 0.035f, on, DARK, RED, EDGE);
        }
        for (int row = 0; row < 2; row++) {                                                // the two hard edges
            n = 0;
            for (int i = 0; i <= 26; i++) net(-half - 0.08f + 2 * (half + 0.08f) * i / 26f, row == 0 ? lo : hi, rad);
            cord(m, 0.07f, on, RED, HOT, PALE);
        }
        for (int k = 0; k < 9; k++) {                                                      // blades tied in at the crossings
            float a = -half + 2 * half * k / 8f, y = (k & 1) == 0 ? mix(lo, hi, 0.3f) : mix(lo, hi, 0.72f), x = cos(a) * (rad + 0.05f), z = sin(a) * (rad + 0.05f), w = 0.55f * (0.5f + 0.5f * go);
            float tx = -sin(a), tz = cos(a);
            point3(m, x, y, z, tx * w, w * 0.9f, tz * w, 0.17f, 0.0f, 0.5f, 0.3f, 4, a, 0xFF8A2030, PALE, on);
            point3(m, x, y, z, -tx * w, -w * 0.9f, -tz * w, 0.17f, 0.0f, 0.5f, 0.3f, 4, a, 0xFF8A2030, PALE, on);
        }
        float cut = smooth((t - 5) / 2) * (1 - smooth((t - 9) / 4));
        if (cut > 0) for (int k = 0; k < 4; k++) {
            float a = -0.75f + 0.5f * k;
            float x = cos(a) * (rad + 0.3f), z = sin(a) * (rad + 0.3f), tx = -sin(a), tz = cos(a), s = (k & 1) == 0 ? 1 : -1;
            for (int i = 0; i <= 6; i++) { float f = i / 6f - 0.5f; m.point(x + tx * f * 2.2f, -0.3f + s * f * 1.6f, z + tz * f * 2.2f, 0.11f * (1 - 4 * f * f) + 0.005f, alpha(PALE, cut)); }
            m.ribbon(STREAK, true, 1, 0);
        }
        float hand = 1 - smooth((t - 4) / 7);
        if (hand > 0) for (int k = 0; k < 5; k++) { float a = -half + half * 0.5f * k; line(0.4f, -0.45f, 0.1f * (k - 2), cos(a) * rad, lo + (hi - lo) * frac(k * 0.4f), sin(a) * rad, 0.2f, 0.03f, t, 1, 0.35f); red(m, 0.03f, hand); }
    }
    private static void net(float a, float y, float rad) { pt(cos(a) * rad, y + 0.12f * sin(a * 4), sin(a) * rad); }

    // ------------------------------------------------------------------ Stitching Threads: two needles sew a great ring round everyone, cross-stitches stand up and wounds close
    private static void stitching(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 6) / 6), go = smooth((t + 1.5f) / (dur * 0.55f));
        int dashes = 24;
        for (int k = 0; k < dashes; k++) {                                                 // running stitches: over, under, over
            float f = k / (float) dashes, g = smooth((go * 0.5f - (f % 0.5f)) * 24 + 0.5f); if (g <= 0) continue;
            float a = TAU * f, b = a + TAU / dashes * 0.72f * g;
            n = 0;
            for (int i = 0; i <= 6; i++) { float u = i / 6f, w = mix(a, b, u); pt(cos(w) * r, 0.06f + 0.55f * sin(PI * u) * g, sin(w) * r); }
            red(m, 0.11f, on);
        }
        for (int k = 0; k < 2; k++) {                                                      // the needles, diving as they go round
            float f = 0.5f * k + 0.5f * go, a = TAU * f, hop = Math.abs(sin(a * 6)), y = 0.5f + 1.1f * hop, up = cos(a * 6) * (sin(a * 6) < 0 ? -1 : 1);
            if (go < 0.999f) {
                pin(m, cos(a) * r, y, sin(a) * r, -sin(a), up * 0.8f, cos(a), 0.085f);
                n = 0;
                for (int i = 0; i <= 14; i++) { float u = i / 14f, w = a - 0.75f * (1 - u) - 0.12f; pt(cos(w) * r, mix(0.1f, y, u * u), sin(w) * r); }
                red(m, 0.055f, on);
                glint(m, cos(a + 0.2f) * r, y + 0.1f, sin(a + 0.2f) * r, 0.6f, on);
            }
        }
        for (int k = 0; k < 8; k++) {                                                      // the seam's knots: crosses standing round the ring
            float a = TAU * k / 8 + 0.2f, g = smooth((t - 3 - (k % 4) * 2.2f) / 6); if (g <= 0) continue;
            float o = r * (1 - 0.14f * smooth((t - dur * 0.6f) / 6));
            cross(m, cos(a) * o, 1.1f, sin(a) * o, cos(a), sin(a), 0.9f, g, on);
            line(cos(a) * o, 0.1f, sin(a) * o, cos(a) * 1.4f, 0.05f, sin(a) * 1.4f, 0, 0.02f, t, g, 0.7f); red(m, 0.04f, on * 0.9f);
        }
        for (int k = 0; k < 14; k++) {
            float a = k * 2.4f, o = 1.6f + (r - 2.4f) * rnd(k, 2), u = frac((t - 6) / 18 + rnd(k, 8));
            if (t > 6) plus(m, cos(a) * o, 0.3f + 2.4f * u, sin(a) * o, 0.3f, on * sin(PI * u) * smooth((t - 6) / 4));
        }
        float close = smooth((t - dur * 0.55f) / 3) * (1 - smooth((t - dur * 0.55f - 5) / 6));
        if (close > 0) { loop(0, 0.5f, 0, r * (1 - 0.7f * ease((t - dur * 0.55f) / 9)), t * 0.1f, 1, 40, 0); red(m, 0.08f, close); }
    }

    // ------------------------------------------------------------------ Thousand Threads: five barbed threads leap out wide from both hands, close on the foe and haul
    private static void thousand(MagicMesh m, float t, float dur, float len) {
        float out = ease((t + 1) / (dur * 0.5f)), on = 1 - smooth((t - dur + 3) / 3), haul = smooth((t - dur * 0.55f) / 4), wide = 1 - 0.55f * haul;
        for (int k = 0; k < 5; k++) {
            float side = (k - 2) * 1.75f * wide, up = (k == 2 ? 2.7f : (k & 1) == 0 ? 0.9f : 1.9f) * wide;
            n = 0;
            for (int i = 0; i <= 26; i++) { float f = i / 26f * out, b = sin(PI * f); pt(mix(0.3f, len, f), mix(-0.3f, -0.35f + 0.22f * (k - 2), f) + up * b, mix(0.18f * (k - 2), 0.14f * (k - 2), f) + side * b * (1.15f - 0.3f * f)); }
            float hx = PX[n - 1], hy = PY[n - 1], hz = PZ[n - 1], dx = hx - PX[n - 3], dy = hy - PY[n - 3], dz = hz - PZ[n - 3], l = Math.max(1e-4f, len(dx, dy, dz));
            red(m, 0.08f, on);
            thorn(m, hx, hy, hz, dx / l * 0.7f, dy / l * 0.7f, dz / l * 0.7f, 0.13f, DARK, HOT);
            for (int b = -1; b <= 1; b += 2) thorn(m, hx, hy, hz, -dx / l * 0.3f, -dy / l * 0.3f + 0.35f * b, -dz / l * 0.3f, 0.08f, DARK, HOT);
        }
        for (int k = 0; k < 14; k++) {                                                     // hair-fine ones in between
            float a = k * 2.4f, o = (1.2f + 2.0f * rnd(k, 3)) * wide;
            n = 0;
            for (int i = 0; i <= 10; i++) { float f = i / 10f * ease((t + 1 - 2 * rnd(k, 5)) / (dur * 0.5f)), b = sin(PI * f); pt(mix(0.3f, len, f), -0.3f + Math.abs(sin(a)) * o * b * 0.85f, cos(a) * o * b); }
            cord(m, 0.022f, on * 0.9f, RED, HOT, PALE);
        }
        if (haul > 0) for (int k = 0; k < 3; k++) { float f = 1 - frac(haul * 1.2f + k / 3f); loop(len * f, -0.3f, 0, 0.5f + 0.5f * sin(PI * f), t * 0.5f + k, 1, 16, 1); red(m, 0.05f, on * sin(PI * f)); }
        float leap = 1 - smooth((t - 3) / 5);
        if (leap > 0) for (int k = -1; k <= 1; k += 2) glint(m, 0.9f, -0.2f, 0.8f * k, 0.7f, leap);
    }

    // ------------------------------------------------------------------ a homing thread bites: the loop cinches round the foe and the hooks set
    private static void snag(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 5) / 5), g = ease((t + 1) / 6), s = 1.2f + 0.9f * p;
        for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + 0.9f, u = ease((t - 1 - k) / 5); if (u > 0) { line(cos(a) * 1.7f * s, -0.95f, sin(a) * 1.7f * s, -cos(a) * 0.25f, 2.3f * s, -sin(a) * 0.25f, -0.25f, 0.03f, t, u, 0.3f); red(m, 0.12f, on); } }      // hauled up tight over its head
        for (int c = 0; c < 2; c++) { loop(0, -0.45f + 0.5f * c, 0, mix(2.1f, 0.55f, g) * s, t * 0.3f + c * 2.4f, ease((t + 2) / 5), 20, 0); red(m, 0.11f, on); }
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6, o = mix(2.0f, 0.55f, g) * s;
            thorn(m, cos(a) * o, -0.2f, sin(a) * o, -cos(a) * 0.45f, 0.1f, -sin(a) * 0.45f, 0.1f, DARK, HOT);
            float u = ease((t - 4) / 7);
            if (u > 0) { line(cos(a) * 0.6f * s, -0.2f, sin(a) * 0.6f * s, cos(a) * (0.6f + 1.3f * u) * s, -0.2f + (1.1f * u - 0.5f * u * u) * s, sin(a) * (0.6f + 1.3f * u) * s, -0.2f, 0.05f, t, 1, 0.25f); red(m, 0.04f, on * (1 - u * 0.6f)); }
        }
        glint(m, 0, 0, 0, 1.6f * s, 1 - smooth(Math.abs(t - 3) / 4));
    }

    // ------------------------------------------------------------------ Thread Cage: bars of thread shoot up in a ring and close over the top, then draw tighter
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float up = ease((t + 1) / 10), on = 1 - smooth((t - dur + 8) / 8), tight = 1 - 0.12f * smooth((t - 16) / 6), top = r * 0.95f;
        int bars = 14;
        for (int k = 0; k < bars; k++) {
            float a = TAU * k / bars;
            n = 0;
            for (int i = 0; i <= 14; i++) { float f = i / 14f * up; float o = r * tight * cageR(f); pt(cos(a) * o, cageY(f) * top, sin(a) * o); }
            red(m, 0.095f, on);
            float ex = cos(a) * r, ez = sin(a) * r;
            thorn(m, ex, 0, ez, cos(a) * 0.25f, 0.75f * ease((t + 1) / 4), sin(a) * 0.25f, 0.16f, DARK, HOT);
        }
        for (int q = 0; q < 3; q++) {
            float f = q == 0 ? 0.08f : q == 1 ? 0.36f : 0.66f, g = smooth((t - 6 - q * 2.5f) / 6); if (g <= 0) continue;
            loop(0, cageY(f) * top, 0, r * tight * cageR(f), q * 0.4f + t * (q == 1 ? -0.02f : 0.02f), g, 42, 0); red(m, q == 0 ? 0.09f : 0.07f, on);
        }
        float shut = smooth((t - 9) / 4);
        if (shut > 0) bow(m, 0, top + 0.35f, 0, 1.35f * shut, t, on);
        glint(m, 0, top, 0, 2.2f, 1 - smooth(Math.abs(t - 11) / 4));
        for (int k = 0; k < 4; k++) {                                                      // strands across the inside, weighing on them
            float a = TAU * k / 8 + 0.2f, g = smooth((t - 14 - k) / 5); if (g <= 0) continue;
            line(cos(a) * r * 0.82f, top * 0.55f, sin(a) * r * 0.82f, -cos(a) * r * 0.82f, top * 0.2f, -sin(a) * r * 0.82f, 0.4f, 0.02f, t, g, 0.55f); red(m, 0.04f, on);
        }
    }
    private static float cageR(float f) { float c = cos(f * PI / 2); return (float) Math.pow(Math.max(0, c), 0.55); }
    private static float cageY(float f) { return (float) Math.pow(sin(f * PI / 2), 0.85); }

    // ------------------------------------------------------------------ Crimson Loom: two loom frames stand up, the warp runs between them, the shuttle weaves, then the cloth is hauled in
    private static void loom(MagicMesh m, float t, float dur, float r) {
        float rise = ease((t + 1) / 8), warp = ease((t - 2) / 9), weave = clamp((t - 8) / (dur * 0.42f)), pull = smooth((t - dur * 0.66f) / (dur * 0.18f)), on = 1 - smooth((t - dur + 7) / 7);
        float shrink = 1 - 0.55f * pull;
        for (int side = -1; side <= 1; side += 2) {
            PaintFigure.rest();
            FRAME.draw(m, 0, -3.6f * (1 - rise), side * r * 0.98f * (1 - 0.3f * pull), r * 0.028f, 0, -side * 0.08f * pull, -0.05f, 99, 0.05f, alpha(WHITE, on));
        }
        int threads = 9;
        for (int k = 0; k < threads; k++) {                                                // the warp, from frame to frame
            float z = r * 0.86f * (-1 + 2f * k / (threads - 1)), reach = (float) Math.sqrt(Math.max(0, r * r - z * z)) * 0.98f;
            n = 0;
            for (int i = 0; i <= 18; i++) { float f = i / 18f * warp, x = mix(-r * 0.97f, r * 0.97f, f); float in = clamp(Math.abs(x) / Math.max(0.1f, reach)); float zz = mix(z, z * 0.5f, smooth((Math.abs(x) / r - 0.6f) / 0.4f));
                woven(zz, x, k, i, r, shrink, pull, smooth((in - 0.75f) / 0.25f) * 0.4f); }
            red(m, 0.085f, on);
        }
        for (int k = 0; k < threads; k++) {                                                // the weft, one pass of the shuttle each
            float g = clamp(weave * threads - k); if (g <= 0) continue;
            float x = r * 0.8f * (-1 + 2f * k / (threads - 1)), reach = (float) Math.sqrt(Math.max(0, r * r - x * x)) * 0.96f, way = (k & 1) == 0 ? 1 : -1;
            n = 0;
            for (int i = 0; i <= 16; i++) { float f = i / 16f * g; woven(way * mix(-reach, reach, f), x, k, i + 1, r, shrink, pull, 0); }
            cord(m, 0.075f, on, 0xFF3A020C, 0xFFA00C22, HOT);
            if (g < 1) {
                float z = way * mix(-reach, reach, g);
                PaintFigure.rest(); SHUTTLE.draw(m, z, 0.95f, x, r * 0.017f, way > 0 ? PI / 2 : -PI / 2, 0, -99, 99, 0.1f, WHITE);
                glint(m, z, 1.0f, x, 0.9f, on);
            }
        }
        loop(0, 0.1f, 0, r * ease((t + 1) / 8) * shrink, t * 0.02f, 1, 44, 0); red(m, 0.13f, on);
        if (pull > 0) {                                                                    // the whole cloth drawn to a knot in the middle
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.4f; line(cos(a) * r * shrink, 0.1f, sin(a) * r * shrink, 0, 0.3f + 2.6f * pull, 0, 0.5f * (1 - pull), 0.02f, t, 1, 0.55f); red(m, 0.07f, on * smooth(pull * 3)); }
            bow(m, 0, 0.6f + 2.9f * pull, 0, 2.2f * pull, t, on);
            glint(m, 0, 0.5f, 0, 4f * pull, on * (1 - smooth((pull - 0.5f) * 2)));
        }
    }
    /** One knot of the cloth: over and under, and drawn toward the middle when it is pulled. */
    private static void woven(float x, float z, int k, int i, float r, float shrink, float pull, float lift) {
        float d = (float) Math.sqrt(x * x + z * z) / r, y = 0.32f + 0.14f * (((i + k) & 1) == 0 ? 1 : -1) + lift + pull * 1.5f * clamp(1 - d * 1.2f);
        pt(x * shrink, y, z * shrink);
    }
}
