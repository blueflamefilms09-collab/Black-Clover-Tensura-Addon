package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** One drawing for every Lightning spell, in the blue-white of {@link LightningFlow}; Gadjah's two carry his gold arrays. */
final class LightningSpells extends MagicArt {
    private static final String[] PAGES = {"chain", "thunder_lance", "pulsaranta", "rising_salim", "thunderbird_cavalry", "raging_lightning", "thunder_drum", "lightning_surge", "thunderclap_crumbling_orb", "keraunos",
        "tenjiolia", "apocalypra_astrauza", "spark_shot", "volt_step", "thunder_arrow", "lightning_stomp", "static_aegis", "volt_barrage", "thunderstorm_field", "judgment_bolt"};
    private static final int CHAINS = 0, LANCE = 1, PULSAR = 2, SALIM = 3, BIRDS = 4, RAGING = 5, DRUMS = 6, SURGE = 7, ORB = 8, KERAUNOS = 9, TENJI = 10, APOCA = 11, SPARK_SHOT = 12, STEP = 13, ARROW = 14, STOMP = 15, AEGIS = 16, BARRAGE = 17, STORM = 18, JUDGMENT = 19;
    private static final int DEEP = 0xFF0E3CC8, BLUE = 0xFF46B4FF, CYAN = 0xFFA8F0FF, WHITE = 0xFFFFFFFF, NIGHT = 0xFF081444, GOLD = 0xFFFFCE3C, AMBER = 0xFFB86A08;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure GOD = new PaintFigure("lightning_god", KIT), BIRD = new PaintFigure("lightning_bird", KIT), LANCE_F = new PaintFigure("lightning_lance", KIT), DRUM = new PaintFigure("lightning_drum", KIT), MAN = new PaintFigure("lightning_man", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case CHAINS -> chainCast(m, t, dur, len, p);
            case LANCE -> lanceCast(m, t, dur, len, p);
            case PULSAR -> pulsarCast(m, t, dur, len, p);
            case SALIM -> salimPillar(m, t, dur, len, p);
            case BIRDS -> birdCast(m, t, dur, len, p);
            case RAGING -> ragingStrike(m, t, dur, len, p);
            case DRUMS -> drumStrike(m, t, dur, len, p);
            case SURGE -> surgeCast(m, t, dur, len, p);
            case ORB -> orbCast(m, t, dur, len, p);
            case KERAUNOS -> keraunosCast(m, t, dur, len, p);
            case TENJI -> tenjiCast(m, t, dur, len, p);
            case APOCA -> apocaCast(m, t, dur, len, p);
            case SPARK_SHOT -> sparkCast(m, t, dur, len, p);
            case STEP -> stepCast(m, t, dur, len, p);
            case ARROW -> arrowCast(m, t, dur, len, p);
            case BARRAGE -> barrageCast(m, t, dur, len, p);
            case JUDGMENT -> judgmentCast(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case SALIM -> salimGod(m, t, dur, r);
            case DRUMS -> drumZone(m, t, dur, r);
            case STOMP -> stompZone(m, t, dur, r);
            case STORM -> stormZone(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case CHAINS -> chainBurst(m, t, dur, p);
            case LANCE -> lanceBurst(m, t, dur, p);
            case PULSAR -> pulsarBurst(m, t, dur, p);
            case SALIM -> salimBurst(m, t, dur, p);
            case BIRDS -> birdBurst(m, t, dur, p);
            case RAGING -> { if (p > 0.8f) ragingForge(m, t, dur, p); else ragingClaw(m, t, dur, p); }
            case SURGE -> surgeBurst(m, t, dur, p);
            case ORB -> orbBurst(m, t, dur, p);
            case KERAUNOS -> { if (p < 1.4f) keraunosLaunch(m, t, dur, p); else keraunosLand(m, t, dur, p); }
            case TENJI -> tenjiBurst(m, t, dur, p);
            case APOCA -> apocaBurst(m, t, dur, p);
            case SPARK_SHOT -> sparkBurst(m, t, dur, p);
            case AEGIS -> aegis(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    private static void arc(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int n, float wild, float half, int seed, float upTo, float on) { FlowSolids.arc(m, x0, y0, z0, x1, y1, z1, n, wild, half, seed, upTo, on, DEEP, BLUE, WHITE); }

    /** A straight hot line: dark sleeve, coloured glow, white heart; thin at the tail. */
    private static void beam(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float tail, float head, int glow, float on) {
        if (on < 0.03f) return;
        for (int o = 0; o < 3; o++) {
            float w = o == 0 ? 2.3f : o == 1 ? 1.25f : 0.5f; int c = alpha(o == 0 ? DEEP : o == 1 ? glow : WHITE, on * (o == 0 ? 0.8f : 1));
            for (int i = 0; i <= 4; i++) { float f = i / 4f, x = mix(x0, x1, f), y = mix(y0, y1, f), z = mix(z0, z1, f); m.point(x, y, z, mix(tail, head, f) * w * smooth(len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) / 2.5f), c); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 1, 0.3f);
        }
    }

    /** A closed jagged loop round (cx,cy,cz) spanned by the half axes u and v: a link of a chain, a ring, a coil. */
    private static void loop(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, int n, float jag, float half, int seed, int glow, float on) {
        if (on < 0.03f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) { int k = i % n; float a = TAU * k / n, c = cos(a), s = sin(a), j = 1 + jag * (rnd(k, seed) - 0.5f) * 2; float x = cx + (ux * c + vx * s) * j, y = cy + (uy * c + vy * s) * j, z = cz + (uz * c + vz * s) * j; m.point(x, y, z, half * (o == 0 ? 2.2f : 0.85f) * smooth(len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) / 2f), alpha(o == 0 ? DEEP : glow, on * (o == 0 ? 0.85f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 2, 0.2f);
        }
    }

    /** A ball of thunder (the one of the Lightning grimoire): white heart, blue shell, arcs jumping over it. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float t, int seed, int arcs, float on) {
        if (r < 0.02f || on < 0.03f) return;
        m.halo(x, y, z, 0.2f, 2.4f * r, alpha(BLUE, 0.55f * on)); m.orb(SOFT, false, x, y, z, r, 0, alpha(DEEP, 0.85f * on), EVEN, 14); m.orb(FLAME, true, x, y, z, r * 1.02f, t * 0.1f, alpha(CYAN, on), RIM, 14); m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(WHITE, on));
        int roll = (int) (t / 2);
        for (int i = 0; i < arcs; i++) { float a = rnd(i + roll * 7, seed) * TAU, b = a + 1.2f + rnd(i + roll * 5, seed + 1), u = rnd(i + roll * 3, seed + 2) * 2 - 1; arc(m, x + cos(a) * r, y + u * r, z + sin(a) * r, x + cos(b) * r * 1.5f, y + (u * 0.4f + 1.2f * (rnd(roll + i, 9) - 0.5f)) * r * 1.4f, z + sin(b) * r * 1.5f, 5, 0.35f * r, 0.05f * r, seed + roll * 13 + i, 1, on); }
    }

    private static float fade(float t, float dur, float from) { return 1 - smooth((t - from * dur) / ((1 - from) * dur)); }

    /** A picture ring on the ground, and a dark stain under it. */
    private static void scorch(MagicMesh m, float y, float r, float on) { m.sign(SOFT, false, 0, y, 0, 0, 1, 0, r * 1.25f, 0, alpha(NIGHT, 0.6f * on)); m.sign(CRACK, true, 0, y + 0.02f, 0, 0, 1, 0, r, 0.4f, alpha(BLUE, 0.8f * on)); }

    // ------------------------------------------------------------------ Chain Lightning: a chain of electric links that hops in an arc, and snaps shut round the foe
    private static void chainCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / 3f), on = fade(t, dur, 0.55f), k = 1.2f + p, step = 0.4f * k, high = Math.min(1.6f, 0.2f * len), wide = Math.min(2.4f, 0.3f * len); int roll = (int) (t / 2);
        int n = Math.max(4, Math.min(m.some(24, 10), Math.round(len / step))); float d = len / n;
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n; if (f > go) break;
            float x = f * len, bow = 4 * f * (1 - f), y = bow * high, z = bow * wide, slope = 4 * (1 - 2 * f) / len, sy = slope * high, sz = slope * wide, l = len(1, sy, sz), tx = 1 / l, ty = sy / l, tz = sz / l, a = d * 0.82f, b = 0.26f * k;
            boolean flat = i % 2 == 0; float side = len(tx, 0, tz);
            loop(m, x, y, z, tx * a, ty * a, tz * a, flat ? -tz / side * b : -ty * b, flat ? 0 : tx * b, flat ? tx / side * b : 0, 9, 0.14f, 0.06f * k, roll * 31 + i, CYAN, on * ((i + roll) % 5 == 0 ? 0.65f : 1));
        }
        float hx = go * len, bow = 4 * go * (1 - go);
        if (go < 1) ball(m, hx, bow * high, bow * wide, 0.3f * k, t, 9, 3, 1); else { m.light(len, 0, 0, 0.9f * k * on, BLUE, on); sparks(m, len, 0, 0, 1.3f * k, clamp((t - 3) / (dur - 3)), 14, 3, WHITE, BLUE); }
        float o = 1 - smooth((t - 3) / 3f), r = 1.6f * (0.6f + 0.4f * ease(t / 3f));       // two huge links lock together before the hand
        loop(m, 2.1f, 0, -0.55f, 0, r, 0, 0, 0, r * 0.65f, 14, 0.07f, 0.11f, roll * 3, CYAN, o);
        loop(m, 2.1f, 0, 0.75f, 0, 0, r, 0.5f, r * 0.55f, 0, 14, 0.07f, 0.11f, roll * 3 + 1, CYAN, o);
    }

    private static void chainBurst(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 3f), on = fade(t, dur, 0.55f), r = (3.4f - 1.9f * in) * (0.4f + p), out = smooth((t - 0.65f * dur) / (0.35f * dur)); r *= 1 + out * 0.7f; int roll = (int) (t / 2);
        for (int ring = 0; ring < 2; ring++) {
            float y = ring == 0 ? -0.25f : 0.35f, tilt = ring == 0 ? 0.28f : -0.34f; int links = 9;
            for (int i = 0; i < links; i++) {
                float a = TAU * i / links + ring * 0.4f + t * (ring == 0 ? 0.09f : -0.09f), c = cos(a), s = sin(a), w = r * PI / links * 1.05f;
                boolean flat = i % 2 == 0;
                loop(m, c * r, y + c * r * tilt, s * r, -s * w, -s * w * tilt, c * w, flat ? c * 0.26f : 0, flat ? 0 : 0.26f, flat ? s * 0.26f : 0, 8, 0.18f, 0.06f, roll * 17 + i + ring * 40, CYAN, on);
            }
        }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + roll; arc(m, cos(a) * r, i % 2 == 0 ? -0.2f : 0.3f, sin(a) * r, 0, 0, 0, 6, 0.3f, 0.028f, roll * 7 + i, 1, on); }
        for (int k = -1; k <= 1; k += 2)                                                    // two chains drop from above and pin it
            for (int i = 0; i < 6; i++) { float f = (i + 0.5f) / 6f, x = k * (0.25f + 2.1f * f), y = 0.4f + 3.6f * f + (1 - in) * 2, b = 0.2f; boolean flat = i % 2 == 0; loop(m, x, y, 0, k * 0.21f, 0.36f, 0, flat ? 0 : -k * b * 0.86f, flat ? 0 : b * 0.5f, flat ? b : 0, 8, 0.16f, 0.055f, roll * 23 + i + k, CYAN, on); }
        m.light(0, 0, 0, 1.2f * on, BLUE, on * (1 - in * 0.5f));
    }

    // ------------------------------------------------------------------ Thunder Lance: a great blocky lance, a corkscrew of lightning round it and speed rings behind
    private static void lanceCast(MagicMesh m, float t, float dur, float len, float p) {
        float s = 0.75f + 0.8f * p, u = 0.052f * s, head = Math.min(len, 1.6f + 2.4f * t), mid = head - 30 * u, on = fade(t, dur, 0.75f); int roll = (int) (t / 2);
        if (mid < 2.0f) mid = 2.0f;
        PaintFigure.rest(); LANCE_F.draw(m, mid, 0, 0, u, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, on));
        m.halo(mid + 12 * u, 0, 0, 0.3f, 1.1f * s, alpha(BLUE, 0.6f * on));
        for (int i = 0; i < 3; i++) beam(m, mid + (30 - i * 9) * u, 0, 0, mid + 36 * u, 0, 0, 0.09f * s, 0.01f, CYAN, i == 0 ? on : 0);
        float from = Math.max(1.6f, mid - 9 * s);
        for (int k = -1; k <= 1; k += 2) {                                                 // wings of current swept back from the shaft
            arc(m, mid + 12 * u, 0, 0, mid - 4 * u, 0.25f * s, k * 2.1f * s, 7, 0.2f, 0.09f, roll * 5 + k, 1, on);
            arc(m, mid - 4 * u, 0.25f * s, k * 2.1f * s, Math.max(1.6f, mid - 30 * u), -0.1f, k * 1.2f * s, 6, 0.25f, 0.05f, roll * 7 + k, 1, on);
        }
        if (t < 6) { float o = 1 - smooth((t - 3) / 3f), r = 1.6f + 0.25f * t; for (int i = 0; i < 4; i++) { float a = i * PI / 2, b = a + PI / 2; arc(m, 2.0f, sin(a) * r * 1.15f, cos(a) * r, 2.0f, sin(b) * r * 1.15f, cos(b) * r, 5, 0.1f, 0.09f, roll + i, 1, o); } }
        for (int k = 0; k < 2; k++) {                                                      // the corkscrew
            for (int i = 0; i <= 20; i++) { float f = i / 20f, x = mix(from, mid + 14 * u, f), a = x * 2.1f - t * 1.3f + k * PI, q = (0.55f - 0.32f * f) * s * (0.85f + 0.3f * rnd(i + roll * 3, k)); m.point(x, cos(a) * q, sin(a) * q, 0.07f * s * f, alpha(k == 0 ? CYAN : BLUE, on * smooth(f * 3))); }
            m.ribbon(RIBBON, true, 2, 0.1f);
        }
        arc(m, from, 0, 0, mid - 14 * u, 0, 0, 14, 0.45f * s, 0.075f * s, roll * 13, 1, on);
        for (int i = 0; i < 3; i++) { float x = 4 + i * 6.5f, age = (head - x) / 2.4f; if (x > len - 1 || age < 0) continue; ripple(m, x, 0, 0, 1, 0, 0, (1.5f - i * 0.2f) * s, clamp(age / 6f), CYAN); }
        if (t < 3) m.light(1.8f, 0, 0, 0.7f * s * (1 - t / 3), BLUE, 1);
    }

    private static void lanceBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 4f), on = fade(t, dur, 0.4f), q = 3.3f * p;
        for (int i = 0; i < 8; i++) {                                                      // eight long blades of light: up, down, ahead, behind, both sides and the two shoulders
            float dx = i == 0 ? 1 : i == 1 ? -1 : 0, dy = i == 2 ? 1 : i == 3 ? -0.45f : i > 5 ? 0.75f : 0, dz = i == 4 ? 1 : i == 5 ? -1 : i == 6 ? 0.8f : i == 7 ? -0.8f : 0, l = q * o * (i == 2 ? 1.35f : 1);
            point3(m, dx * 0.1f, dy * 0.1f, dz * 0.1f, dx * l, dy * l, dz * l, 0.44f * p * on, 0.08f, 0.2f, 1, 4, t * 0.25f + 0.78f, BLUE, WHITE, on);
        }
        for (int i = 0; i < 8; i++) { int roll = (int) (t / 2); float a = TAU * i / 8 + 0.39f; arc(m, 0, 0, 0, cos(a) * q * o * 0.8f, (i % 2 == 0 ? 0.6f : -0.3f) * q * o * 0.6f, sin(a) * q * o * 0.8f, 7, 0.35f * p, 0.075f * p, roll * 9 + i, 1, on); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, q, clamp(t / 9f), BLUE); ball(m, 0, 0, 0, 0.55f * p * (1 - smooth(e * 2.2f)), t, 5, 3, 1); sparks(m, 0, 0, 0, q, e, 22, 9, WHITE, BLUE); m.light(0, 0, 0, 1.6f * p * (1 - e) * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Pulsaranta: a ball that spins two jets like a pulsar, with a ring round it; bursts in three pulses
    private static void jets(MagicMesh m, float x, float y, float z, float l, float spin, float half, float on) {
        float ax = 0.35f * cos(spin), ay = sin(spin), az = cos(spin) * 0.94f;
        for (int k = -1; k <= 1; k += 2) point3(m, x, y, z, ax * l * k, ay * l * k, az * l * k, half, half * 0.35f, 0.14f, 1, 4, spin * 2, BLUE, WHITE, on);
    }

    private static void pulsarCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.95f)), x = 2.4f + (len - 2.4f) * go, z = 2.0f * sin(PI * (0.12f + 0.88f * go)), r = 0.55f + 0.55f * p, on = 1 - smooth((t - dur + 1.5f) / 1.5f); int roll = (int) (t / 2);
        ball(m, x, 0, z, r, t, 11, 2, on);
        jets(m, x, 0, z, r * 4.8f * smooth(0.3f + t / 3f), t * 1.15f + 0.3f, r * 0.62f, on);
        loop(m, x, 0, z, r * 0.45f, r * 1.8f * sin(t * 0.3f), r * 1.8f * cos(t * 0.3f), r * 1.9f, -r * 0.4f, 0, 14, 0.06f, 0.08f, roll, CYAN, on);
        float from = Math.max(1.4f, x - 5), back = (from - 2.4f) / Math.max(1, len - 2.4f), bz = 2.0f * sin(PI * (0.12f + 0.88f * clamp(back))) * clamp((from - 1.4f) / 1.5f);
        beam(m, from, 0, bz, x - r, 0, z, 0.01f, r * 0.3f, BLUE, on); arc(m, from, 0, bz, x - r, 0, z, 12, 0.45f, 0.06f, roll * 7 + 2, 1, on);
        for (int i = 1; i <= 3; i++) { float q = x - i * 1.3f; if (q > 1.5f) ripple(m, q, 0, z, 1, 0, 0, r * (1.6f + i * 0.3f), i * 0.24f, BLUE); }
    }

    private static void pulsarBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), q = 3.5f * p;
        for (int i = 0; i < 3; i++) { float u = (t - i * 3) / 8f; if (u <= 0 || u >= 1) continue; float r = q * ease(u); m.orb(SOFT, false, 0, 0, 0, r, 0, alpha(DEEP, 0.9f * (1 - u)), RIM, 18); m.orb(FLAME, true, 0, 0, 0, r * 1.02f, i + t * 0.1f, alpha(CYAN, 1 - u * u), RIM, 18); loop(m, 0, 0, 0, r, 0, 0, 0, 0, r, 20, 0.07f, 0.22f * p, (int) t + i, BLUE, 1 - u * u); loop(m, 0, 0, 0, 0, r, 0, r * 0.3f, 0, r * 0.95f, 20, 0.05f, 0.18f * p, (int) t + i + 5, CYAN, 1 - u); }
        ball(m, 0, 0, 0, 0.5f * p * (1 - smooth(e * 1.8f)), t, 14, 4, 1);
        jets(m, 0, 0, 0, q * 1.45f * ease(t / 4f), 1.3f + t * 0.35f, 0.55f * p * (1 - e), fade(t, dur, 0.5f));
        sparks(m, 0, 0, 0, q, e, 20, 4, WHITE, BLUE); m.light(0, 0, 0, 1.3f * p * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ God of Lightning Rising Salim: the pillar falls, a god of thunder rises out of it, the ground flies
    private static void salimPillar(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.6f) / 4f), on = fade(t, dur, 0.55f), r = 0.62f * p * (t < 4 ? 0.35f + 0.1f * t : 1 - 0.45f * smooth((t - 6) / (dur - 6))), end = len * go; int roll = (int) (t / 2);
        for (int o = 0; o < 3; o++) {
            float k = o == 0 ? 1.25f : o == 1 ? 0.82f : 0.36f;
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.ring(f * end, r * k * (1 + 0.14f * sin(f * 23 - t * 1.9f + o)) * (i == 0 ? 0.3f : 1), alpha(o == 0 ? DEEP : o == 1 ? BLUE : WHITE, on * (o == 0 ? 0.6f : o == 1 ? 0.75f : 1) * smooth(f * 6))); }
            m.turned(o == 0 ? SOFT : FLAME, o != 0, 0, 0, 0, 1, 0, 0, 14, 3, len * 0.18f, -t * 0.22f, o, 0.25f, o == 2 ? CORE : EVEN);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = TAU * i / n + t * 0.4f; arc(m, len * 0.05f, cos(a) * r * 1.5f, sin(a) * r * 1.5f, end, cos(a + 1.5f) * r * 1.1f, sin(a + 1.5f) * r * 1.1f, 16, 1.1f, 0.075f, roll * 11 + i, 1, on); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = 0.25f + 0.65f * rnd(i + roll, 3), a = rnd(i + roll, 4) * TAU; if (f > go) continue; arc(m, f * len, cos(a) * r, sin(a) * r, f * len + 2.2f, cos(a) * (r + 2.6f), sin(a) * (r + 2.6f), 7, 0.6f, 0.045f, roll + i * 5, 1, on); }
        if (t < 4) ball(m, end, 0, 0, r * 1.3f, t, 8, 3, 1);
        else m.light(len, 0, 0, 2.6f * p * on, BLUE, on);
    }

    private static void salimGod(MagicMesh m, float t, float dur, float r) {
        float come = smooth(t / 3), left = fade(t, dur, 0.82f), on = come * left; if (on < 0.03f) return;
        scorch(m, 0.04f, r, on);
        int roll = (int) (t / 2);
        loop(m, 0, 0.12f, 0, r, 0, 0, 0, 0, r, 40, 0.045f, 0.09f, roll, BLUE, on);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n + t * 0.015f; point3(m, cos(a) * r, 0, sin(a) * r, cos(a) * 0.35f, 1.3f * on * (0.7f + 0.6f * rnd(i + roll, 2)), sin(a) * 0.35f, 0.16f, 0.14f, 0.3f, 1, 4, i, BLUE, WHITE, on); }
        float rise = t - 4; if (rise <= 0) return;
        float up = ease(rise / 9f), u = r * 0.025f, y = -46 * u * (1 - up) + 0.15f * sin(t * 0.3f), yaw = (float) Math.atan2(m.eye(0), m.eye(2)), gone = smooth((t - 0.84f * dur) / (0.16f * dur)), from = 0.02f + gone * 68 * u;
        PaintFigure.rest(); float roar = smooth((rise - 7) / 4); PaintFigure.bend(1, -0.25f * roar, 0, 0); PaintFigure.bend(2, 0, 0, 0.18f * (1 - roar)); PaintFigure.bend(4, 0, 0, -0.18f * (1 - roar));
        GOD.draw(m, 0, y, 0, u, yaw, 0, from, 99, 0.6f, 0xFFC4E2FF);
        float c = cos(yaw), s = sin(yaw), hy = y + 62 * u;
        if (hy > 1 && gone < 0.5f) { arc(m, c * 29 * u, hy, -s * 29 * u, -c * 29 * u, hy, s * 29 * u, 20, r * 0.28f, 0.09f, roll * 5, 1, on); arc(m, c * 29 * u, hy, -s * 29 * u, -c * 29 * u, hy, s * 29 * u, 14, r * 0.45f, 0.045f, roll * 5 + 3, 1, on); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = rnd(i + roll, 21) * TAU, b = a + 1.4f; arc(m, cos(a) * r * 0.5f, 0.1f, sin(a) * r * 0.5f, cos(b) * r * 0.45f, y + 24 * u, sin(b) * r * 0.45f, 10, 0.8f, 0.05f, roll * 3 + i, 1, on); }
        m.halo(0, y + 30 * u, 0, 1.2f, r * 1.2f, alpha(BLUE, 0.34f * on));
    }

    private static void salimBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), on = fade(t, dur, 0.5f), q = 2.2f * p, up = ease(t / 7f); int roll = (int) (t / 2);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                    // the ground thrown up
            float a = i * 2.4f, v = 0.35f + 0.65f * rnd(i, 5), h = -0.8f + (2.2f + 2.6f * rnd(i, 6)) * p * 4 * e * (1.15f - e), d = q * v * ease(e * 1.3f), s = (0.12f + 0.11f * rnd(i, 7)) * p * smooth((1 - e) * 4);
            rock(m, cos(a) * d, h, sin(a) * d, s, t * 0.3f + i, 0xFF1C2038, 0xFF7C86B0);
            if (i % 2 == 0) arc(m, cos(a) * d * 0.9f, -0.9f, sin(a) * d * 0.9f, cos(a) * d, h, sin(a) * d, 7, 0.3f, 0.028f, roll + i, 1, on);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = TAU * i / n + 0.2f, d = q * (0.35f + 0.55f * rnd(i + roll, 8)); arc(m, cos(a) * d * 0.4f, -0.9f, sin(a) * d * 0.4f, cos(a) * d, -0.9f + q * (0.6f + 0.7f * rnd(i, 9)) * up, sin(a) * d, 10, 0.55f, 0.06f * p, roll * 19 + i, up, on); }
        ripple(m, 0, -0.95f, 0, 0, 1, 0, q * 1.3f, clamp(t / 11f), CYAN); ripple(m, 0, -0.95f, 0, 0, 1, 0, q, clamp((t - 4) / 11f), BLUE);
        m.light(0, 0, 0, 1.5f * p * (1 - e) * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Thunderbird Cavalry: a lightning bow flashes before you and blocky thunderbirds fly from it; each splits the sky where it lands
    private static void birdCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), x = 2.2f + (len - 2.2f) * go, u = 0.088f + 0.032f * p, flap = 0.85f + 0.35f * sin(t * 1.5f + len), on = 1 - smooth((t - dur + 2) / 2); int roll = (int) (t / 2);
        float y = 0.12f * sin(t * 0.8f);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, flap); PaintFigure.bend(2, 0, 0, -flap);
        BIRD.draw(m, x, y, 0, u, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, on));
        m.halo(x, y, 0, 0.3f, 18 * u, alpha(BLUE, 0.3f * on));
        for (int k = -1; k <= 1; k += 2) beam(m, Math.max(1.6f, x - 3.2f), y, k * 14 * u, x - 4 * u, y + sin(flap) * 12 * u, k * 16 * u, 0.004f, 0.04f, BLUE, on * 0.8f);
        arc(m, Math.max(1.6f, x - 4.5f), y, 0, x - 12 * u, y, 0, 10, 0.4f, 0.06f, roll * 3 + (int) len, 1, on);
        if (t < 7) {                                                                       // the great bow that loosed it, held aslant
            float o = 1 - smooth((t - 4) / 3f);
            for (int q = 0; q < 2; q++) { for (int i = 0; i <= 12; i++) { float a = -1.4f + 2.8f * i / 12, c = 2.5f * sin(a), b = 1.7f * cos(a) - 0.5f, w = (q == 0 ? 0.3f : 0.11f) * (0.3f + cos(a)); m.point(2.0f, c * 0.82f + b * 0.57f, -c * 0.57f + b * 0.82f, w, alpha(q == 0 ? DEEP : CYAN, o)); } m.ribbon(q == 0 ? SOFT : RIBBON, q != 0, 1, 0.2f); }
            float c = 2.46f, b = -0.21f;
            arc(m, 2.0f, -c * 0.82f + b * 0.57f, c * 0.57f + b * 0.82f, 2.0f, c * 0.82f + b * 0.57f, -c * 0.57f + b * 0.82f, 8, 0.08f, 0.05f, roll, 1, o);
        }
    }

    private static void birdBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), on = fade(t, dur, 0.45f), q = 1.4f + 2.2f * p, up = clamp(t / 3f); int roll = (int) (t / 2);
        arc(m, 0, -0.9f, 0, 0.3f, q * 3.2f, 0, 18, 0.5f, 0.24f, roll * 7, up, on);
        for (int k = -1; k <= 1; k += 2) { arc(m, 0, -0.6f, 0, k * q * 0.35f, q * 1.7f, k * q * 1.1f, 10, 0.4f, 0.14f, roll * 3 + k, up, on); arc(m, k * q * 0.2f, q * 0.9f, k * q * 0.6f, k * q * 0.9f, q * 1.1f, k * q * 1.2f, 6, 0.2f, 0.07f, roll * 5 + k, up, on); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.78f; point3(m, 0, 0, 0, cos(a) * q * ease(t / 3f), 0.1f, sin(a) * q * ease(t / 3f), 0.34f * p * on, 0.03f, 0.25f, 0.4f, 4, 0, BLUE, WHITE, on); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, q * 1.2f, clamp(t / 8f), BLUE); sparks(m, 0, 0, 0, q, e, 14, 6, WHITE, BLUE); m.light(0, 0, 0, 1.2f * p * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Raging Lightning: eight wild horns of lightning tear out of the ground round you; after that three-pronged strikes punish
    private static void ragingForge(MagicMesh m, float t, float dur, float p) {
        float on = fade(t, dur, 0.55f), up = ease(t / 6f), r = 1.25f * p; int roll = (int) (t / 2);
        scorch(m, -0.96f, r * 1.7f, on * clamp(t / 3f));
        for (int i = 0, n = 8; i < n; i++) {
            float a = TAU * i / n + 0.39f, c = cos(a), s = sin(a), high = (i % 2 == 0 ? 3.4f : 2.3f) * p * up;
            float mx = c * r * 1.7f, my = -0.9f + high * 0.45f, mz = s * r * 1.7f;                 // each horn leans out, then hooks up
            arc(m, c * r * 0.8f, -0.95f, s * r * 0.8f, mx, my, mz, 6, 0.3f, 0.075f * p, roll * 13 + i, 1, on);
            arc(m, mx, my, mz, c * r * (1.25f + 0.5f * rnd(i + roll, 3)), -0.9f + high, s * r * (1.25f + 0.5f * rnd(i + roll, 4)), 6, 0.3f, 0.052f * p, roll * 17 + i, clamp(t / 4f), on);
            if (i % 2 == 0) point3(m, c * r * 0.8f, -0.95f, s * r * 0.8f, c * 0.5f, 1.1f * up * p, s * 0.5f, 0.17f * on, 0.15f, 0.3f, 1, 4, i, BLUE, WHITE, on);
        }
        for (int i = 0; i < 3; i++) { float y = -0.6f + 1.5f * frac(t * 0.11f + i / 3f); loop(m, 0, y, 0, 1.05f, 0, 0, 0, 0.12f, 1.05f, 18, 0.14f, 0.03f, roll * 5 + i, CYAN, on * 0.9f); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.4f * p, clamp(t / 10f), CYAN); sparks(m, 0, -0.5f, 0, 2.6f * p, t / dur, 24, 2, WHITE, BLUE);
    }

    private static void ragingClaw(MagicMesh m, float t, float dur, float p) {
        float on = fade(t, dur, 0.45f), go = clamp(t / 3f), q = 2.7f * (0.4f + p); int roll = (int) (t / 2);
        m.facing(0, 0, 0, FACE);
        for (int i = -1; i <= 1; i++) {                                                    // three gashes, like claws
            float sx = FACE[3], sz = FACE[5], o = i * 0.42f;
            arc(m, -sx * q * 0.6f + sx * o, q * 0.75f, -sz * q * 0.6f + sz * o, sx * q * 0.6f + sx * o, -q * 0.55f, sz * q * 0.6f + sz * o, 6, 0.14f, 0.13f * (i == 0 ? 1.3f : 1), roll * 3 + i, go, on);
        }
        sparks(m, 0, 0, 0, q, t / dur, 12, 8, WHITE, BLUE); m.light(0, 0, 0, 0.9f * on, BLUE, on);
    }

    private static final float[] FACE = new float[10];

    private static void ragingStrike(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.5f) / 2.5f), on = fade(t, dur, 0.5f), s = 0.5f + 0.7f * p; int roll = (int) (t / 2);
        float fork = len * 0.45f;
        arc(m, 0, 0, 0, fork, 0, 0, 9, 0.7f, 0.11f * s, roll * 23, clamp(go * 2), on);
        for (int k = 0; k < 3; k++) {                                                      // a trident: three prongs that spread and stab round the foe
            float a = TAU * k / 3 + 1.2f, c = cos(a), d = sin(a);
            arc(m, fork, 0, 0, len * 0.74f, c * 1.9f * s, d * 1.9f * s, 5, 0.25f, 0.095f * s, roll * 5 + k, clamp(go * 2 - 0.6f), on);
            arc(m, len * 0.74f, c * 1.9f * s, d * 1.9f * s, len + 0.3f, c * 1.1f * s, d * 1.1f * s, 3, 0.1f, 0.07f * s, roll * 9 + k, clamp(go * 2 - 1.2f), on);
        }
        if (go >= 1) { ripple(m, len, 0, 0, 1, 0, 0, 2 * s, clamp((t - 2) / (dur - 2)), BLUE); m.light(len, 0, 0, 1.1f * on, BLUE, on); }
        m.light(0, 0, 0, 0.8f * on, DEEP, on);
    }

    // ------------------------------------------------------------------ Raijin's Thunder Drums: a ring of eight drums turns over the field; every beat brings bolts down
    private static void drumZone(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 8), left = fade(t, dur, 0.9f), on = come * left; if (on < 0.03f) return;
        float beat = t % 10, hit = 1 - smooth(beat / 4), high = 3.3f + 0.1f * r, q = r * 0.78f * (0.5f + 0.5f * come); int roll = (int) (t / 2);
        scorch(m, 0.03f, r, on * 0.85f);
        loop(m, 0, 0.1f, 0, r, 0, 0, 0, 0, r, 40, 0.02f, 0.06f, roll, BLUE, on);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r, clamp(beat / 8), CYAN);
        hoop(m, 0, high, 0, 0, 1, 0, q, 0.07f, 0.07f, t * 0.03f, 32, AMBER, GOLD, on);
        for (int i = 0, n = 8; i < n; i++) {
            float a = TAU * i / n + t * 0.03f, c = cos(a), s = sin(a), mine = (int) (t / 10) % 2 == i % 2 ? hit : hit * 0.25f, u = 0.082f * (0.6f + 0.08f * r) * (1 + 0.22f * mine) * come;
            float x = c * q, z = s * q;
            PaintFigure.rest(); DRUM.draw(m, x, high, z, u, (float) Math.atan2(c, s), 0, -99, 99, 0.1f, alpha(WHITE, on));
            if (mine > 0.05f) { m.halo(x, high, z, 0.6f, 12 * u, alpha(BLUE, 0.7f * mine * on)); ripple(m, x + c * 6 * u, high, z + s * 6 * u, c, 0, s, 13 * u, clamp(beat / 6), WHITE); }
            float b = TAU * (i + 1) / n + t * 0.03f;
            if ((roll + i) % 3 == 0) arc(m, x, high, z, cos(b) * q, high, sin(b) * q, 8, 0.4f, 0.035f, roll * 7 + i, 1, on);
        }
        if (beat < 4) for (int i = 0; i < 3; i++) { float a = rnd((int) (t / 10) * 3 + i, 17) * TAU, d = q * 0.75f * rnd((int) (t / 10) * 3 + i, 18); arc(m, cos(a) * q, high - 0.4f, sin(a) * q, cos(a) * d, 0.05f, sin(a) * d, 12, 0.6f, 0.06f, roll + i, clamp(beat), hit * on); }
    }

    private static void drumStrike(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.6f) / 1.6f), on = fade(t, dur, 0.4f), s = 0.5f + 0.7f * p; int roll = (int) (t / 2);
        arc(m, 0, 0, 0, len, 0, 0, 14, 1.0f * s, 0.15f * s, roll * 31 + 5, go, on);
        for (int i = 0; i < 2; i++) ripple(m, 0.2f + i * 0.9f, 0, 0, 1, 0, 0, (1.4f - 0.3f * i) * s, clamp((t + 1 - i) / 6f), GOLD);      // the beat of the drum above
        ripple(m, len - 0.1f, 0, 0, 1, 0, 0, 2.2f * s, clamp(t / 6f), BLUE);
        if (go >= 1) { for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + roll; arc(m, len, 0, 0, len - 0.5f * s, cos(a) * 1.3f * s, sin(a) * 1.3f * s, 5, 0.2f, 0.035f, roll * 3 + i, 1, on); } m.light(len, 0, 0, 1.2f * s * on, BLUE, on); }
    }

    // ------------------------------------------------------------------ Lightning Surge: three afterimages of you streak to the foe, and a cross is cut into it
    private static void surgeCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.8f) / 2.5f), s = 0.6f + 0.55f * p, u = s / 12.5f, on = fade(t, dur, 0.45f), px = 0.8f, pz = 0; int roll = (int) (t / 2);
        for (int i = 0; i < 4; i++) {                                                      // the path of the dash, side to side
            float f = i < 3 ? 0.22f + 0.27f * i : 1, x = Math.max(1.6f, len * f), z = i == 3 ? 0 : (i % 2 == 0 ? 1.5f : -1.5f), part = clamp((go * len - px) / Math.max(0.1f, x - px));
            if (part > 0) { float ex = mix(px, x, part), ez = mix(pz, z, part); beam(m, px, -0.05f, pz, ex, -0.05f, ez, 0.07f * s, 0.14f * s, BLUE, on); arc(m, px, 0, pz, ex, 0, ez, 8, 0.4f, 0.05f, roll * 7 + i, 1, on); }
            px = x; pz = z;
            float left = f <= go && i < 3 ? 1 - smooth((t - 3 - i * 1.3f) / (dur - 3.6f - i * 1.3f + 0.001f)) : 0;
            if (left < 0.05f) continue;
            float step = i % 2 == 0 ? 1 : -1;
            PaintFigure.rest(); PaintFigure.bend(2, -1.0f * step, 0, 0.2f); PaintFigure.bend(4, 1.0f * step, 0, -0.2f); PaintFigure.bend(3, 0.9f * step, 0, 0); PaintFigure.bend(5, -0.9f * step, 0, 0);
            MAN.draw(m, x, -0.9f, z, u, PI / 2, 0.55f, -99, 99, 0.1f, alpha(i == 2 ? WHITE : 0xFFB8D8FF, left * (0.65f + 0.17f * i)));
            m.halo(x, 0, z, 0.3f, 1.2f * s, alpha(BLUE, 0.45f * left));
        }
    }

    private static void surgeBurst(MagicMesh m, float t, float dur, float p) {
        float go = clamp(t / 2.5f), on = fade(t, dur, 0.45f), q = 2.1f + 1.7f * p;
        m.facing(0, 0, 0, FACE); float sx = FACE[3], sz = FACE[5];
        for (int k = -1; k <= 1; k += 2) {                                                 // the two strokes of the cross, the second a beat later
            float o = k < 0 ? go : clamp((t - 1.5f) / 2.5f); if (o <= 0) continue;
            float ax = sx * k * q * 0.75f, ay = q * 0.72f, az = sz * k * q * 0.75f, up = 0.7f;
            point3(m, -ax, up - ay, -az, ax * 2 * o, ay * 2 * o, az * 2 * o, 0.75f * on, 0.01f, 0.5f, 0.35f, 4, 0, DEEP, CYAN, on);
            beam(m, -ax, up - ay, -az, -ax + ax * 2 * o, up - ay + ay * 2 * o, -az + az * 2 * o, 0.08f, 0.2f, BLUE, on);
            arc(m, -ax, up - ay, -az, -ax + ax * 2 * o, up - ay + ay * 2 * o, -az + az * 2 * o, 9, 0.5f, 0.06f, (int) (t / 2) * 3 + k, 1, on);
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, q, clamp(t / 8f), BLUE); sparks(m, 0, 0, 0, q, t / dur, 14, 5, WHITE, BLUE); m.light(0, 0, 0, 1.0f * on, BLUE, on);
    }

    // ------------------------------------------------------------------ Thunderclap Crumbling Orb: claws of lightning gather a heavy cracked ball; it breaks into falling pieces with a clap
    private static void orbCast(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 1.7f + 2.2f * t), r = (0.45f + 0.55f * p) * (0.55f + 0.45f * ease(t / 3f)), on = 1 - smooth((t - (len - 1.7f) / 2.2f) / 3f); int roll = (int) (t / 2);
        if (t < 9) { float o = 1 - smooth((t - 6) / 3f); for (int i = 0; i < 5; i++) { float a = -0.5f + i * 1.256f, c = cos(a), s = sin(a); arc(m, 1.5f, s * 0.6f, c * 0.6f, 2.5f, s * 2.3f, c * 2.3f, 5, 0.12f, 0.11f, roll + i, 1, o); arc(m, 2.5f, s * 2.3f, c * 2.3f, 4.0f, s * 0.7f, c * 0.7f, 5, 0.12f, 0.08f, roll + i + 9, 1, o); } }
        ball(m, x, 0, 0, r, t, 31, 6, x < len ? 1 : 0);
        for (int i = 0; i < 3 && x < len; i++) { float a = t * 0.55f + i * 1.05f; loop(m, x, 0, 0, cos(a) * r * 1.04f, 0, sin(a) * r * 1.04f, 0, r * 1.04f, 0, 12, 0.13f, 0.055f, roll * 7 + i, WHITE, on); }   // the cracks over it
        float from = Math.max(1.3f, x - 7);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(from, x, f), 0, 0, r * (o == 0 ? 0.95f : 0.42f) * f, alpha(o == 0 ? DEEP : CYAN, on * f * (o == 0 ? 0.65f : 0.8f))); } m.ribbon(o == 0 ? SOFT : FLAME, o == 1, 1.5f, t * 0.2f); }
        for (int i = 0; i < 3; i++) arc(m, from, 0, 0, x, 0, 0, 12, 0.9f * r, 0.04f, roll * 11 + i, 1, on);
    }

    private static void orbBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), q = 2.5f * p, o = ease(t / 6f), left = fade(t, dur, 0.55f); int roll = (int) (t / 2);
        ball(m, 0, 0, 0, 0.75f * p * (1 - smooth((t - 1) / 4f)), t, 33, 5, 1);
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                    // it crumbles: hard pieces of light that fall
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = q * (0.5f + 0.5f * rnd(i, 4)) * o, fall = e * e * 2.2f * p, s = (0.17f + 0.13f * rnd(i, 5)) * p * left;
            float x = dx * d, y = Math.max(-0.9f, dy * d * 0.8f - fall), z = dz * d;
            rock(m, x, y, z, s, t * 0.35f + i * 2, 0xFF081C78, 0xFF62D4FF);
            if ((i + roll) % 3 == 0) arc(m, x, y, z, x * 0.4f, y * 0.4f, z * 0.4f, 5, 0.3f, 0.03f, roll + i, 1, left);
        }
        m.facing(0, 0, 0, FACE); ripple(m, 0, 0, 0, FACE[0], FACE[1], FACE[2], q * 1.25f, clamp(t / 7f), WHITE);       // the clap
        ripple(m, 0, -0.85f, 0, 0, 1, 0, q * 1.3f, clamp((t - 2) / 10f), BLUE);
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7; arc(m, 0, 0, 0, cos(a) * q * 0.9f, sin(a * 2.3f) * q * 0.45f, sin(a) * q * 0.9f, 8, 0.45f * p, 0.04f * p, roll * 13 + i, clamp(t / 3f), 1 - smooth(e * 2 - 0.4f)); }
        sparks(m, 0, 0, 0, q, e, 20, 12, WHITE, BLUE); m.light(0, 0, 0, 1.6f * p * (1 - e) * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Keraunos: five mana arrays fling you as a bolt; a figure of lightning dives inside a spearhead of light
    private static void array(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, int glow, float on) {
        if (on < 0.03f || r < 0.05f) return;
        m.sigil(SIGIL_STORM, x, y, z, nx, ny, nz, r, turn, 0, 1, 0, alpha(glow, on), alpha(WHITE, on));
        FlowParts.axes(nx, ny, nz);
        loop(m, x, y, z, F[3] * r, F[4] * r, F[5] * r, F[6] * r, F[7] * r, F[8] * r, 20, 0, 0.035f, 0, glow, on);
    }

    private static void keraunosCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 4f), head = 2.5f + (Math.max(3f, len - 2.5f) - 2.5f) * go, on = fade(t, dur, 0.5f), s = 0.45f + 0.45f * p; int roll = (int) (t / 2);
        for (int i = 0; i < 5; i++) array(m, 1.8f + i * 1.15f, 0, 0, 1, 0, 0, (1.3f - 0.13f * i) * s, t * (i % 2 == 0 ? 0.18f : -0.18f), BLUE, fade(t - i * 0.6f, dur, 0.4f) * clamp(t + 1 - i * 0.4f));
        float tail = 1.8f;
        for (int o = 0; o < 3; o++) {                                                       // the bolt you have become: thin behind, a wide blade at the head
            for (int i = 0; i <= 12; i++) { float f = i / 12f, x = mix(tail, head, f), j = i == 0 || i == 12 ? 0 : (rnd(i, roll * 7 + 3) - 0.5f) * 0.55f * s; m.point(x, j, (rnd(i, roll * 7 + 9) - 0.5f) * 0.4f * s * (i == 0 || i == 12 ? 0 : 1), (o == 0 ? 0.75f : o == 1 ? 0.38f : 0.13f) * s * (0.25f + 0.75f * f), alpha(o == 0 ? DEEP : o == 1 ? BLUE : WHITE, on * (o == 0 ? 0.8f : 0.95f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 2, t * 0.3f);
        }
        float tip = on * (1 - smooth((t - 6) / 4f));
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.78f * 0; point3(m, head + 1.4f * s, 0, 0, -2.6f * s, cos(a) * 1.1f * s, sin(a) * 1.1f * s, 0.2f * s, 0.02f, 0.3f, 0.45f, 4, 0, BLUE, WHITE, tip); }      // the barbs of the spearhead
        PaintFigure.rest(); PaintFigure.bend(2, -2.9f, 0, 0.1f); PaintFigure.bend(4, -2.9f, 0, -0.1f);
        MAN.draw(m, head - 1.9f * s, 0, 0, s / 12f, PI / 2, PI / 2, -99, 99, 0.1f, alpha(WHITE, tip));
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t * 0.7f; arc(m, tail, 0, 0, head, cos(a) * 0.3f, sin(a) * 0.3f, 20, 1.1f * s, 0.04f * s, roll * 29 + i, 1, on); }
        m.light(head, 0, 0, 1.3f * s * on, BLUE, on);
    }

    private static void keraunosLaunch(MagicMesh m, float t, float dur, float p) {
        float on = fade(t, dur, 0.45f);
        for (int i = 0; i < 5; i++) array(m, 0, -0.95f + i * 0.2f * clamp(t / 4f), 0, 0, 1, 0, (2.1f - 0.24f * i) * p * ease((t - i * 0.5f) / 3f), t * (i % 2 == 0 ? 0.2f : -0.2f), i % 2 == 0 ? BLUE : CYAN, on * 0.75f);
        int roll = (int) (t / 2);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8; arc(m, cos(a) * 1.4f * p, -0.9f, sin(a) * 1.4f * p, cos(a) * 0.9f, 0.4f + 0.7f * rnd(i + roll, 3), sin(a) * 0.9f, 7, 0.3f, 0.035f, roll * 5 + i, clamp(t / 3f), on); }
        sparks(m, 0, -0.6f, 0, 2.2f * p, t / dur, 18, 14, WHITE, BLUE); m.light(0, -0.8f, 0, 1.2f * p * on, BLUE, on);
    }

    private static void keraunosLand(MagicMesh m, float t, float dur, float p) {
        float on = fade(t, dur, 0.45f), o = ease(t / 5f), q = 2.1f * p; int roll = (int) (t / 2);
        scorch(m, -0.96f, q, on);
        for (int i = 0, n = 9; i < n; i++) {
            float a = TAU * i / n + 0.3f, c = cos(a), s = sin(a);
            arc(m, c * 0.5f, -0.9f, s * 0.5f, c * q * 1.35f * o, -0.88f, s * q * 1.35f * o, 8, 0.45f, 0.055f, roll * 3 + i, 1, on);
            point3(m, c * q * 0.75f * o, -1f, s * q * 0.75f * o, c * 0.9f, (1.1f + 0.9f * rnd(i, 3)) * o, s * 0.9f, 0.2f * on, 0.18f, 0.28f, 1, 4, i, DEEP, CYAN, on);
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, q * 1.5f, clamp(t / 9f), WHITE); sparks(m, 0, -0.5f, 0, q, t / dur, 20, 15, WHITE, BLUE); m.light(0, -0.6f, 0, 1.5f * p * (1 - t / dur), BLUE, on);
    }

    // ------------------------------------------------------------------ Tenjiolia: a gold array at the palm, a drilling double helix far too fast to follow, a six-pointed gold flash
    private static void hexagon(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float half, float on) {
        if (on < 0.03f) return;
        FlowParts.axes(nx, ny, nz);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 6; i++) { float a = turn + TAU * i / 6, c = cos(a) * r, s = sin(a) * r; m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, half * (o == 0 ? 2.2f : 0.8f), alpha(o == 0 ? AMBER : GOLD, on * (o == 0 ? 0.9f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 3, 0.1f);
        }
    }

    private static void tenjiCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.5f) / 2.5f), on = fade(t, dur, 0.55f), s = 0.35f + 0.55f * p, end = 1.8f + (len - 1.8f) * go; int roll = (int) (t / 2);
        float ring = fade(t, dur, 0.6f) * clamp((t + 1) / 2);
        hexagon(m, 2.0f, 0, 0, 1, 0, 0, 1.65f * s, t * 0.25f, 0.09f, ring); hexagon(m, 2.0f, 0, 0, 1, 0, 0, 1.0f * s, -t * 0.3f, 0.065f, ring); hexagon(m, 2.7f, 0, 0, 1, 0, 0, 1.15f * s, t * 0.25f + 0.52f, 0.065f, ring);
        beam(m, 1.8f, 0, 0, end, 0, 0, 0.28f * s, 0.4f * s, BLUE, on);
        int n = Math.max(20, Math.min(36, Math.round(len * 1.4f)));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(1.8f, end, f), a = x * 2.3f - t * 2.1f + k * PI, q = 0.95f * s * smooth(f * 5); m.point(x, cos(a) * q, sin(a) * q, 0.18f * s * smooth(f * 8), alpha(k == 0 ? GOLD : CYAN, on)); }
            m.ribbon(RIBBON, true, 3, 0.2f);
        }
        for (int i = 1; i <= 4; i++) { float x = 1.8f + i * (len - 1.8f) / 5f; if (x < end) ripple(m, x, 0, 0, 1, 0, 0, 1.2f * s, clamp((t - i * 0.5f) / 7f), GOLD); }
        arc(m, 1.8f, 0, 0, end, 0, 0, 24, 0.55f * s, 0.028f, roll * 7, 1, on);
    }

    private static void tenjiBurst(MagicMesh m, float t, float dur, float p) {
        float o = ease(t / 4f), on = fade(t, dur, 0.45f), q = 2.1f * p;
        m.facing(0, 0, 0, FACE);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.52f, c = cos(a) * q * o, s = sin(a) * q * o; point3(m, 0, 0, 0, FACE[3] * c + FACE[6] * s, FACE[7] * s, FACE[5] * c + FACE[8] * s, 0.3f * p * on, 0.05f, 0.22f, 0.35f, 4, 0, AMBER, 0xFFFFDC50, on); arc(m, 0, 0, 0, FACE[3] * c * 0.8f - FACE[6] * s * 0.4f, FACE[7] * c * 0.4f, FACE[5] * c * 0.8f - FACE[8] * s * 0.4f, 7, 0.4f, 0.05f, (int) (t / 2) * 9 + i, 1, on); }
        hexagon(m, 0, 0, 0, FACE[0], FACE[1], FACE[2], q * (0.35f + 0.85f * ease(t / 9f)), 0.52f + t * 0.04f, 0.055f, on);
        hexagon(m, 0, 0, 0, FACE[0], FACE[1], FACE[2], q * 0.45f * o, -t * 0.08f, 0.04f, on);
        ball(m, 0, 0, 0, 0.42f * p * (1 - smooth(t / 9f)), t, 51, 4, 1);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, q, clamp(t / 10f), GOLD); sparks(m, 0, 0, 0, q, t / dur, 18, 16, WHITE, GOLD); m.light(0, 0, 0, 1.3f * p * (1 - t / dur), BLUE, on);
    }

    // ------------------------------------------------------------------ Apocalypra Astrauza: linked arrays gather while life flows into them, then a beam as wide as a house
    private static void apocaCast(MagicMesh m, float t, float dur, float len, float p) {
        float s = 0.4f + 0.3f * p, fire = t - 12, on = fade(t, dur, 0.8f), rs = clamp(t / 6f); int roll = (int) (t / 2);
        array(m, 2.6f, 0, 0, 1, 0, 0, 1.55f * s * ease(t / 7f), t * 0.1f, GOLD, on);
        for (int i = 0; i < 5; i++) {                                                       // the smaller arrays, each tied to the great one and to its neighbours
            float a = TAU * i / 5 + t * 0.035f + 0.3f, b = a + TAU / 5, c = ease((t - 2 - i) / 5f), q = 2.25f * s;
            array(m, 2.1f, sin(a) * q, cos(a) * q, 1, 0, 0, 0.55f * s * c, -t * 0.2f + i, BLUE, on * c);
            if (c > 0.3f) { arc(m, 2.1f, sin(a) * q, cos(a) * q, 2.6f, 0, 0, 6, 0.14f, 0.03f, roll * 3 + i, 1, on); arc(m, 2.1f, sin(a) * q, cos(a) * q, 2.1f, sin(b) * q, cos(b) * q, 6, 0.14f, 0.02f, roll * 5 + i, c, on); }
        }
        if (fire < 0) {                                                                     // life force drawn in
            for (int i = 0; i < 18; i++) { float f = frac(t * 0.09f + rnd(i, 2)), a = i * 2.4f, q = (2.6f - 2.4f * f) * s * 1.3f; m.streak(SPARK, true, 2.6f, sin(a) * q, cos(a) * q, -0.1f, -sin(a) * 0.5f * s, -cos(a) * 0.5f * s, 0.06f, alpha(GOLD, rs), alpha(WHITE, 0.2f)); }
            ball(m, 2.6f, 0, 0, 0.55f * s * smooth(t / 12f), t, 61, 4, 1);
            return;
        }
        float go = clamp(fire / 3f), thin = 1 - 0.75f * smooth((t - 0.75f * dur) / (0.25f * dur)), w = 0.95f * p * thin * (0.6f + 0.4f * clamp(fire / 4f)), end = 2.6f + (len - 2.6f) * go;
        for (int o = 0; o < 4; o++) {
            float k = o == 0 ? 1.3f : o == 1 ? 1.0f : o == 2 ? 0.7f : 0.36f;
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(2.6f, end, f * f * 0.5f + f * 0.5f), flare = 0.22f + 0.78f * smooth((x - 2.6f) / 6f); m.ring(x - 2.6f, w * k * flare * (1 + 0.09f * sin(x * 1.3f - t * 2.4f + o)) * (i == 14 ? 0.55f : 1), alpha(o == 0 ? DEEP : o == 1 ? GOLD : o == 2 ? BLUE : WHITE, on * (o == 0 ? 0.5f : o == 1 ? 0.55f : o == 2 ? 0.8f : 1))); }
            m.turned(o == 0 ? SOFT : FLAME, o != 0, 2.6f, 0, 0, 1, 0, 0, 14, 3, len * 0.12f, -t * (0.25f + 0.05f * o), o * 0.3f, 0.3f, o == 3 ? CORE : EVEN);
        }
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 36; i++) { float f = i / 36f, x = mix(3.4f, end, f), a = x * 0.55f - t * 0.9f + k * TAU / 3, q = w * 1.45f * smooth((x - 2.6f) / 5f); m.point(x, cos(a) * q, sin(a) * q, 0.1f * thin, alpha(k == 0 ? WHITE : CYAN, on * smooth(f * 5))); }
            m.ribbon(RIBBON, true, 4, 0.2f);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float x = 4 + (len - 6) * rnd(i + roll * 3, 7), a = rnd(i + roll, 8) * TAU; if (x > end) continue; arc(m, x, cos(a) * w, sin(a) * w, x + 2.5f, cos(a) * (w + 2.4f), sin(a) * (w + 2.4f), 7, 0.6f, 0.05f, roll * 11 + i, 1, on); }
        for (int i = 0; i < 4; i++) ripple(m, 3 + i * 1.4f + fire * 0.6f, 0, 0, 1, 0, 0, (2.2f + i * 0.2f) * s, clamp((fire - i * 2) / 12f), GOLD);
        if (go >= 1) m.light(len, 0, 0, 3.2f * p * on, BLUE, on);
    }

    private static void apocaBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 6f), on = fade(t, dur, 0.5f), q = 2.2f * p; int roll = (int) (t / 2);
        float r = q * 0.62f * o;
        m.orb(SOFT, false, 0, 0, 0, r, 0, alpha(DEEP, 0.65f * on), EVEN, 20); m.orb(FLAME, true, 0, 0, 0, r * 1.02f, t * 0.12f, alpha(BLUE, on), RIM, 20); m.orb(FLAME, true, 0, 0, 0, r * 1.14f, -t * 0.09f, alpha(GOLD, on), RIM, 20); m.sprite(SOFT, true, 0, 0, 0, r * 0.75f * (1 - e), 0, alpha(WHITE, on));
        for (int i = 0, n = m.some(14, 8); i < n; i++) arc(m, way(i, n, 0) * r, way(i, n, 1) * r * 0.8f, way(i, n, 2) * r, way(i, n, 0) * q * 1.5f * o, way(i, n, 1) * q * o, way(i, n, 2) * q * 1.5f * o, 9, 0.7f, 0.08f, roll * 29 + i, 1, on);
        for (int i = 0; i < 3; i++) { float u = clamp((t - i * 3) / 14f); ripple(m, 0, -0.9f + i * 0.9f, 0, 0, 1, 0, q * (1.6f - 0.2f * i), u, i == 1 ? GOLD : CYAN); }
        sparks(m, 0, 0, 0, q * 1.3f, e, 30, 21, WHITE, GOLD); m.light(0, 0, 0, 1.6f * p * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Spark Shot: a small hard four-pointed spark with a comet tail; bursts into a spiny star
    private static void sparkCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), left = 1 - smooth((t - dur + 1.5f) / 1.5f), x = 2.4f + (len - 2.4f) * go, z = 1.9f * (float) Math.sqrt(1 - go), y = 0.45f * (1 - go), r = (0.62f + 0.3f * p) * (1 + 0.15f * sin(t * 2.6f)) * left; int roll = (int) (t / 2);
        m.facing(x, y, z, FACE);
        for (int i = 0; i < 4; i++) { float a = t * 0.7f + i * PI / 2, c = cos(a) * r * 2.3f, s = sin(a) * r * 2.3f; point3(m, x, y, z, FACE[3] * c + FACE[6] * s, FACE[7] * s, FACE[5] * c + FACE[8] * s, r * 0.5f, r * 0.45f, 0.1f, 0.4f, 4, 0, DEEP, CYAN, 1); }
        ball(m, x, y, z, r, t, 71, 3, 1);
        float from = Math.max(1.4f, x - 5), bz = 1.9f * (float) Math.sqrt(1 - clamp((from - 2.4f) / Math.max(1, len - 2.4f))) * clamp(from - 1.4f);
        beam(m, from, y, bz, x, y, z, 0.01f, r * 0.55f, BLUE, left);
        arc(m, from, y, bz, x, y, z, 10, 0.6f, 0.06f, roll * 3, 1, left);
        for (int i = 0; i < 6; i++) { float f = frac(t * 0.17f + i / 6f), q = x - f * 3.4f; if (q < 1.6f) continue; float a = i * 2.4f + roll; m.streak(SPARK, true, q, y + cos(a) * f * 1.6f, z + sin(a) * f * 1.6f, 0.9f * (1 - f), 0, 0, 0.13f * (1 - f), alpha(BLUE, 0.3f), alpha(WHITE, 1 - f)); }
    }

    private static void sparkBurst(MagicMesh m, float t, float dur, float p) {
        float o = ease(t / 3.5f), e = clamp(t / dur), on = fade(t, dur, 0.4f), q = 1 + 2.1f * p;
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                   // straight spines all round
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), l = q * (0.6f + 0.55f * rnd(i, 3)) * (1 + 0.5f * Math.max(0, dy)) * o, in = q * 0.75f * smooth((t - 4) / (dur - 4));
            if (l > in) point3(m, dx * in, dy * in, dz * in, dx * (l - in), dy * (l - in), dz * (l - in), 0.27f * on, 0.01f, 0.3f, 1, 3, i, DEEP, CYAN, on);
        }
        ball(m, 0, 0, 0, 0.8f * p * (1 - smooth(e * 1.6f)), t, 73, 4, 1); ripple(m, 0, -0.9f, 0, 0, 1, 0, q, clamp(t / 9f), BLUE); sparks(m, 0, 0, 0, q, e, 16, 23, WHITE, CYAN); m.light(0, 0, 0, 1.0f * p * (1 - e), BLUE, 1 - e);
    }

    // ------------------------------------------------------------------ Volt Step: one huge sharp zigzag, the sign of lightning itself, drawn where you ran
    private static float stepX(int i, float len) { return len * (i == 0 ? 0 : i == 5 ? 1 : (i - (i % 2 == 0 ? 0.75f : 0.2f)) / 4.3f); }
    private static float stepY(int i) { return i == 0 || i == 5 ? 0 : i % 2 == 1 ? 0.85f : -0.75f; }
    private static float stepZ(int i) { return i == 0 || i == 5 ? 0 : i % 2 == 1 ? -0.7f : 0.7f; }

    private static void stepCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.7f) / 3f) * 5, on = fade(t, dur, 0.45f); int roll = (int) (t / 2);
        for (int i = 0; i < 5; i++) {
            float f = clamp(go - i); if (f <= 0) break;
            float x0 = stepX(i, len), y0 = stepY(i), x1 = x0 + (stepX(i + 1, len) - x0) * f, y1 = y0 + (stepY(i + 1) - y0) * f, z0 = stepZ(i), z1 = z0 + (stepZ(i + 1) - z0) * f, w = (i == 4 ? 0.07f : 0.17f) * (0.45f + 0.55f * i / 4f) * (roll % 3 == 2 ? 0.8f : 1);
            beam(m, x0, y0, z0, x1, y1, z1, i % 2 == 0 ? w * 0.55f : w * 1.25f, i % 2 == 0 ? w * 1.25f : w * 0.55f, BLUE, on);
            beam(m, x0 - 0.35f, y0, z0 + 0.25f, x1 - 0.35f, y1, z1 + 0.25f, 0.02f, 0.02f, CYAN, on * 0.7f);
            if (i % 2 == 0 && i > 0) { ripple(m, x0, -0.95f, z0, 0, 1, 0, 1.1f, clamp((t - i * 0.5f) / 8f), BLUE); arc(m, x0, -0.95f, z0, x0, y0, z0, 5, 0.2f, 0.03f, roll + i, 1, on); }
        }
        arc(m, 0, 0, 0, len, 0, 0, 16, 0.5f, 0.025f, roll * 5, clamp(go / 5), on * 0.8f);
        sparks(m, len, -0.3f, 0, 1.2f, t / dur, 12, 25, WHITE, BLUE);
    }

    // ------------------------------------------------------------------ Thunder Arrow: a true arrow of light (barbed head, feathered tail) that is already at the far end
    private static void arrowCast(MagicMesh m, float t, float dur, float len, float p) {
        float tip = Math.min(len, 3 + 8 * t), s = 0.95f + 0.7f * p, on = fade(t, dur, 0.6f), nock = tip - 3.4f * s; int roll = (int) (t / 2);
        for (int i = 0; i < 3; i++) {                                                      // the loosing: three pairs of great chevrons thrown out to the sides
            float u = t - i * 1.3f, o = 1 - smooth((u - 4) / 5f); if (u < -1 || o < 0.05f) continue;
            float x = 2.2f + 2.3f * i, out = 0.7f + 1.7f * ease((u + 1) / 4f) - 0.2f * i, high = 1.7f - 0.3f * i;
            for (int k = -1; k <= 1; k += 2) { arc(m, x, high, k * out, x, 0, k * (out + 1.3f), 3, 0.06f, 0.1f, roll + i, 1, o); arc(m, x, 0, k * (out + 1.3f), x, -high * 0.6f, k * out, 3, 0.06f, 0.1f, roll + i + 7, 1, o); }
        }
        beam(m, 1.2f, 0, 0, Math.max(1.3f, nock), 0, 0, 0.02f, 0.2f * s, BLUE, fade(t, dur, 0.4f));
        beam(m, nock, 0, 0, tip - 0.6f * s, 0, 0, 0.085f * s, 0.085f * s, CYAN, on);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 0.35f, c = cos(a), d = sin(a);
            point3(m, tip, 0, 0, -1.25f * s, c * 0.72f * s, d * 0.72f * s, 0.17f * s, 0.03f, 0.32f, 0.3f, 4, 0, BLUE, WHITE, on);       // barbs
            for (int k = 0; k < 2; k++) point3(m, nock + k * 0.42f * s, 0, 0, -0.75f * s, c * 0.55f * s, d * 0.55f * s, 0.1f * s, 0.08f * s, 0.35f, 0.25f, 4, 0, DEEP, CYAN, on);     // fletching
        }
        point3(m, tip - 0.9f * s, 0, 0, 1.35f * s, 0, 0, 0.24f * s, 0.06f, 0.3f, 1, 4, 0.78f, BLUE, WHITE, on);
        m.halo(tip - 0.4f * s, 0, 0, 0.3f, 1.1f * s, alpha(BLUE, 0.55f * on));
        arc(m, nock, 0, 0, tip, 0, 0, 10, 0.4f * s, 0.028f, roll * 7, 1, on);
        for (int i = 0; i < 3; i++) { float x = 4 + i * 6f; if (x < tip) ripple(m, x, 0, 0, 1, 0, 0, 0.95f * s, clamp((t - i) / 7f), CYAN); }
        if (tip >= len) for (int i = 0; i < 5; i++) { float a = i * 1.26f; arc(m, len, 0, 0, len + 0.3f, cos(a) * 2.2f * s, sin(a) * 2.2f * s, 7, 0.35f, 0.08f, roll + i, 1, fade(t, dur, 0.4f)); }
    }

    // ------------------------------------------------------------------ Lightning Stomp: a stamp; the ground breaks outward in a ring and current runs in the cracks
    private static void stompZone(MagicMesh m, float t, float dur, float r) {
        float o = ease(t / 6f), on = fade(t, dur, 0.55f), front = r * o; int roll = (int) (t / 2);
        scorch(m, 0.03f, r * (0.45f + 0.55f * o), on);
        for (int i = 0, n = 8; i < n; i++) {
            float a = TAU * i / n + 0.2f, c = cos(a), s = sin(a), b = a + 0.39f;
            arc(m, c * 0.5f, 0.1f, s * 0.5f, c * front, 0.08f, s * front, 9, 0.4f, 0.085f, i * 7 + 1, o, on);
            if (i % 2 == 0) arc(m, c * front * 0.55f, 0.08f, s * front * 0.55f, cos(b + 0.25f) * front * 0.95f, 0.07f, sin(b + 0.25f) * front * 0.95f, 7, 0.3f, 0.045f, i + 40, o, on);
            float up = span(t, 1, 5, dur * 0.6f, dur), rise = 0.55f + 0.5f * rnd(i, 4);                 // slabs of ground heaved up
            rock(m, cos(b) * front * 0.82f, 0.12f + 0.5f * up * rise, sin(b) * front * 0.82f, 0.36f * on * (0.7f + 0.5f * rnd(i, 5)), i + t * 0.04f, 0xFF2A2630, 0xFF8C86A0);
            if (i % 2 == 1) arc(m, cos(b) * front, 0.05f, sin(b) * front, cos(b) * front * 1.05f, 1.3f * up * rise, sin(b) * front * 1.05f, 6, 0.25f, 0.035f, roll * 7 + i, 1, on);
        }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, clamp(t / 8f), WHITE); ripple(m, 0, 0.1f, 0, 0, 1, 0, r, clamp((t - 3) / 12f), BLUE);
        if (t < 6) for (int i = 0; i < 6; i++) { float a = TAU * i / 6; point3(m, cos(a) * 0.4f, 0, sin(a) * 0.4f, cos(a) * 0.9f, 0.9f * (1 - t / 6), sin(a) * 0.9f, 0.16f, 0.1f, 0.3f, 1, 4, i, BLUE, WHITE, 1); }
        m.light(0, 0.2f, 0, 1.6f * (1 - smooth(t / 9f)), BLUE, 1);
    }

    // ------------------------------------------------------------------ Static Aegis: four hexagonal shields of current circle you, coils of static crawl between them
    private static void aegis(MagicMesh m, float t, float dur, float p) {
        float come = ease(t / 8f), on = come * (1 - smooth((t - dur + 10) / 10f)); if (on < 0.03f) return;
        int roll = (int) (t / 2); float r = 1.15f * (1.5f - 0.5f * come);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + t * 0.07f, nx = cos(a), nz = sin(a), x = nx * r, z = nz * r, y = -0.1f + 0.14f * sin(t * 0.11f + i * 1.7f), h = 0.46f, flash = (roll + i * 3) % 11 == 0 ? 1 : 0;
            for (int k = 0; k <= 6; k++) { float g = TAU * k / 6 + 0.52f, c = cos(g) * h, s = sin(g) * h; m.node(x, y, z, 0.5f, 0.5f, alpha(flash > 0 ? CYAN : DEEP, on * 0.3f)); m.node(x - nz * c, y + s, z + nx * c, 0.5f, 0.5f, alpha(BLUE, on * (0.5f + 0.3f * flash))); }
            m.net(SOFT, false, 2);
            FlowParts.axes(nx, 0, nz);
            for (int o = 0; o < 2; o++) {
                for (int k = 0; k <= 6; k++) { float g = TAU * k / 6 + 0.52f, c = cos(g), s = sin(g), q = o == 0 ? h : h * 0.55f; m.point(x - nz * c * q, y + s * q, z + nx * c * q, o == 0 ? 0.045f : 0.02f, alpha(o == 0 ? CYAN : WHITE, on)); }
                m.ribbon(RIBBON, true, 3, t * 0.05f);
            }
            float b = a + TAU / 4;
            if ((roll + i) % 3 == 0) arc(m, x, y, z, cos(b) * r, -0.1f, sin(b) * r, 7, 0.3f, 0.025f, roll * 9 + i, 1, on);
        }
        for (int i = 0; i < 2; i++) { float y = i == 0 ? -0.8f : -0.45f, a = t * (i == 0 ? 0.13f : -0.17f); loop(m, 0, y, 0, cos(a) * 0.85f, 0.14f, sin(a) * 0.85f, -sin(a) * 0.85f, -0.1f, cos(a) * 0.85f, 20, 0.16f, 0.024f, roll * 3 + i, BLUE, on * 0.9f); }
        if (t < 10) { ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.4f, t / 10f, CYAN); sparks(m, 0, 0, 0, 1.8f, t / 10f, 14, 27, WHITE, BLUE); }
    }

    // ------------------------------------------------------------------ Volt Barrage: five diamond darts that swing wide out of your hands and hook in on their marks
    private static void barrageCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (0.7f * dur)), a = frac(len * 0.737f) * TAU, amp = 0.9f + Math.min(1.6f, len * 0.1f), cy = cos(a) * amp * 0.7f, cz = sin(a) * amp, on = 1 - smooth((t - 0.72f * dur) / (0.28f * dur)); int roll = (int) (t / 2);
        for (int o = 0; o < 2; o++) {                                                       // the hooked trail: a tight saw line along the curve
            for (int i = 0; i <= 18; i++) { float f = go * (0.05f + 0.95f * i / 18f), w = sin(PI * f) * (1 - 0.35f * f), jag = o == 1 && i % 2 == 0 && i < 18 ? 0.14f : 0; m.point(f * len, cy * w + jag, cz * w - jag, (o == 0 ? 0.55f : 0.18f) * (i / 18f) * smooth(f * len / 2), alpha(o == 0 ? DEEP : CYAN, on)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 2, 0.2f);
        }
        float f = go, w = sin(PI * f) * (1 - 0.35f * f), x = f * len, y = cy * w, z = cz * w, g = Math.min(0.999f, f + 0.04f), u = sin(PI * g) * (1 - 0.35f * g), dx = 0.04f * len, dy = cy * (u - w), dz = cz * (u - w), l = Math.max(1e-4f, len(dx, dy, dz));
        if (f >= 0.96f) { dx = len * 0.04f; dy = -cy * 0.08f; dz = -cz * 0.08f; l = Math.max(1e-4f, len(dx, dy, dz)); }
        dx /= l; dy /= l; dz /= l;
        float s = 1.45f + 1.0f * p, k = clamp(x / 2.5f) * on;
        if (t < 5) arc(m, 1.3f, cy * 0.15f, cz * 0.15f, 2.4f, cy * 1.1f, cz * 1.1f, 6, 0.3f, 0.09f, roll, 1, 1 - smooth((t - 2) / 3f));
        point3(m, x, y, z, dx * 0.55f * s, dy * 0.55f * s, dz * 0.55f * s, 0.24f * s, 0.2f * s, 0.2f, 1, 4, t, BLUE, WHITE, k); point3(m, x, y, z, -dx * 0.95f * s, -dy * 0.95f * s, -dz * 0.95f * s, 0.24f * s, 0.2f * s, 0.15f, 1, 4, t, DEEP, CYAN, k);
        m.halo(x, y, z, 0.2f, 0.9f * s, alpha(BLUE, 0.6f * k));
        if (go >= 1) { sparks(m, len, 0, 0, 1.2f, clamp((t - 0.7f * dur) / (0.3f * dur)), 10, 29, WHITE, BLUE); for (int i = 0; i < 4; i++) { float b = i * PI / 2 + a; arc(m, len, 0, 0, len, cos(b) * 0.9f, sin(b) * 0.9f, 5, 0.2f, 0.028f, roll + i, 1, on); } }
    }

    // ------------------------------------------------------------------ Thunderstorm Field: a black thunderhead turns over the ground, rain falls, every second it strikes
    private static void stormZone(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 10), on = come * fade(t, dur, 0.88f); if (on < 0.03f) return;
        float high = 4.6f + 0.2f * r, beat = t % 20, flash = beat < 7 ? 1 - beat / 7 : 0; int roll = (int) (t / 2);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF04081C, 0.5f * on));
        loop(m, 0, 0.1f, 0, r, 0, 0, 0, 0, r, 40, 0.03f, 0.055f, roll, BLUE, on * 0.9f);
        for (int i = 0, n = m.some(22, 12); i < n; i++) {                                   // the cloud: a dark belly, a paler crown
            float q = i < 6 ? 0.42f : 0.9f, a = i * TAU / (i < 6 ? 6 : n - 6) + t * (i < 6 ? -0.012f : 0.018f), x = cos(a) * r * q * come, z = sin(a) * r * q * come;
            FlowSoft.puff(m, x, high + 0.45f * rnd(i, 3) + (i < 6 ? 0.35f : 0), z, r * (i < 6 ? 0.46f : 0.3f) * (0.85f + 0.3f * rnd(i, 4)) * (0.5f + 0.5f * come), blend(0xFF0C1030, 0xFF2C58C0, flash * 0.6f), blend(0xFF3E4A72, 0xFFA8D8FF, flash * 0.7f), 0.95f * on, i, t);
        }
        for (int i = 0, n = m.some(44, 16); i < n; i++) { float a = i * 2.4f, q = r * 0.9f * (float) Math.sqrt((i + 0.5f) / n), f = frac(t * 0.09f + rnd(i, 6)), y = (high - 0.5f) * (1 - f); m.streak(STREAK, false, cos(a) * q, y, sin(a) * q, 0.07f, -1.1f, 0, 0.045f, alpha(0xFF86B0FF, 0), alpha(0xFF86B0FF, 0.9f * on)); }
        for (int i = 0; i < 3; i++) { if ((roll + i) % 2 != 0) continue; float a = rnd(roll + i, 31) * TAU, b = a + 1.7f; arc(m, cos(a) * r * 0.8f, high - 0.2f, sin(a) * r * 0.8f, cos(b) * r * 0.5f, high - 0.4f, sin(b) * r * 0.5f, 9, 0.7f, 0.05f, roll * 3 + i, 1, on); }
        for (int i = 0; i < 3; i++) { float a = rnd(roll + i * 5, 61) * TAU, b = a + 0.5f, q = r * (0.35f + 0.6f * rnd(roll + i, 62)); arc(m, cos(a) * q, 0.07f, sin(a) * q, cos(b) * q, 0.07f, sin(b) * q, 7, 0.4f, 0.035f, roll * 3 + i, 1, on); }
        if (beat < 12) {
            int nr = (int) (t / 20); float g = (1 - smooth((beat - 6) / 6f)) * on;
            for (int i = 0, n = m.some(6, 4); i < n; i++) {
                float a = TAU * i / n + rnd(nr, 41) * TAU, q = r * (i == 0 ? 0.15f : 0.35f + 0.55f * rnd(nr * 7 + i, 42)), x = cos(a) * q, z = sin(a) * q;
                arc(m, x * 0.6f, high - 0.3f, z * 0.6f, x, 0.05f, z, 13, 0.85f, 0.11f, nr * 11 + i + (int) (beat / 2) * 37, clamp((beat + 0.7f) / 1.7f), g);
                if (beat >= 1) { ripple(m, x, 0.08f, z, 0, 1, 0, 1.8f, clamp((beat - 1) / 8f), CYAN); m.light(x, 0.3f, z, 1.0f * g, BLUE, g); for (int k = 0; k < 3; k++) { float b = a + k * 2.1f; arc(m, x, 0.08f, z, x + cos(b) * 1.3f, 0.07f, z + sin(b) * 1.3f, 5, 0.2f, 0.028f, nr + i * 3 + k, 1, g); } }
            }
        }
    }

    // ------------------------------------------------------------------ Judgment Bolt: a verdict ring, one trunk as thick as a man down the lane, and pillars from the sky falling into it one after another
    private static void judgmentCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t + 0.5f) / 3f), on = fade(t, dur, 0.55f), s = 0.3f + 0.6f * p, end = len * go, thick = (t < 3 ? 0.6f + 0.2f * t : 1 - 0.55f * smooth((t - 8) / (dur - 8))) * s; int roll = (int) (t / 2);
        float ring = fade(t, dur, 0.5f);
        array(m, 2.0f, 0, 0, 1, 0, 0, 1.35f * s, t * 0.09f, CYAN, ring);
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(1.6f, Math.max(1.7f, end), f), k = i == 0 || i == 14 ? 0 : 1, j = ((i % 2) * 2 - 1) * (0.12f + 0.25f * rnd(i + roll, 5)) * k, h = (rnd(i + roll, 6) - 0.5f) * 0.3f * k; m.point(x, j * s * 0.8f, h * s, (o == 0 ? 1.7f : o == 1 ? 1.05f : 0.45f) * thick * (0.4f + 0.6f * smooth((x - 1.5f) / 6f)), alpha(o == 0 ? DEEP : o == 1 ? BLUE : WHITE, on * (o == 0 ? 0.75f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 3, t * 0.25f);
        }
        for (int i = 0; i < 2; i++) arc(m, 1.6f, 0, 0, end, 0, 0, 24, 2.2f * s, 0.065f, roll * 13 + i, 1, on);
        for (int i = 0; i < 4; i++) {                                                       // the sky agrees: a pillar at every fifth of the lane, ever further on
            float x = len * (0.3f + 0.22f * i), u = t - 1 - i * 1.6f; if (u < 0) continue;
            float g = 1 - smooth((u - 4) / 6f); if (g < 0.04f) continue;
            arc(m, x + 0.8f, 6.5f, 0.3f, x, -0.4f, 0, 12, 0.9f, 0.22f * s, roll * 7 + i * 3, clamp((u + 0.6f) / 1.6f), g);
            if (u >= 1) { ripple(m, x, -1.2f, 0, 0, 1, 0, 2.3f * s, clamp((u - 1) / 8f), CYAN); m.light(x, -0.6f, 0, 1.3f * s * g, BLUE, g); for (int k = 0; k < 4; k++) { float a = k * PI / 2 + i; arc(m, x, -0.9f, 0, x + cos(a) * 1.8f, -1.2f, sin(a) * 1.8f, 6, 0.3f, 0.035f, roll + k, 1, g); } }
        }
        if (go >= 1) { sparks(m, len, 0, 0, 3 * s, clamp((t - 3) / (dur - 3)), 20, 33, WHITE, BLUE); m.light(len, 0, 0, 2.2f * s * on, BLUE, on); }
    }
}
