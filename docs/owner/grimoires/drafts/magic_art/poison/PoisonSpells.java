package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Poison Magic (Gordon Agrippa): thick violet and sickly green poison, blocky poison animals, bubbling pools and fumes. One drawing for each page. */
final class PoisonSpells extends MagicArt {
    private static final String[] PAGES = {"venom_bolt", "toxic_cloud", "plague_nova", "acid_ball", "curse_workers_neighbor", "verbotenes_obst", "poison_clouds_abode", "venom_needle_volley", "blight_spit",
        "badger_burrow", "withering_touch", "miasma_mantle", "antidote_draught", "paralytic_sting", "poison_fog_bomb", "venom_rain", "pestilence_stream", "deluge_of_venom"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BADGER = new PaintFigure("poison_badger", KIT), BASILISK = new PaintFigure("poison_basilisk", KIT), TOAD = new PaintFigure("poison_toad", KIT), STING = new PaintFigure("poison_sting", KIT),
        CLAW = new PaintFigure("poison_claw", KIT), HOUSE = new PaintFigure("poison_house", KIT), DOLL = new PaintFigure("poison_doll", KIT), HAND = new PaintFigure("poison_hand", KIT), MASK = new PaintFigure("poison_mask", KIT),
        BOTTLE = new PaintFigure("poison_bottle", KIT), CAULDRON = new PaintFigure("poison_cauldron", KIT), BOMB = new PaintFigure("poison_bomb", KIT), NEEDLE = new PaintFigure("poison_needle", KIT);
    // violet and wine (the approved poison), then sickly green, lime acid, mustard blight and the clean mint of the cure
    private static final int DARK = 0xFF2E0B33, WINE = 0xFFA544A6, GLOSS = 0xFFFFC4F6, SMOKE0 = 0xFF3D1246, SMOKE1 = 0xFFB76BC4, SOOT = 0xFF14061A, EYE = 0xFFFF2E9A,
        GD = 0xFF1C3A08, GL = 0xFF74BC1C, GG = 0xFFEAFFB4, FUME0 = 0xFF2C4A14, FUME1 = 0xFF9CC84E, AD = 0xFF3A6600, AL = 0xFFB8EC14, AG = 0xFFFDFFD0,
        BD = 0xFF33280A, BL = 0xFFAE901A, BG = 0xFFFFEE9C, MD = 0xFF0E6E66, ML = 0xFF66F0C4, MG = 0xFFF4FFFC;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared parts
    private static void violet() { dye(DARK, WINE, GLOSS); }
    private static void green() { dye(GD, GL, GG); }
    private static void acid() { dye(AD, AL, AG); }
    private static void blight() { dye(BD, BL, BG); }
    private static int white(float a) { return alpha(0xFFFFFFFF, a); }
    private static void puff(MagicMesh m, float x, float y, float z, float r, int dark, int light, float thick, int seed, float t) { FlowSoft.puff(m, x, y, z, r, dark, light, thick, seed, t); }

    /** Drops that spring from a point and fall; dye first. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f, d = reach * (0.3f + 0.8f * rnd(i, salt)) * ease(e * 1.2f), v = 1.3f + rnd(i, salt + 1), py = y + reach * (v * e - 2.5f * e * e); if (py < ground) continue; glob(m, x + cos(a) * d, py, z + sin(a) * d, cos(a), v - 5f * e, sin(a), size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - 0.5f * e), 0.9f, i, i, 6, 1); }
    }

    /** A spiked star of splashed venom facing the flight, {@code e} 0..1. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float e, int dark, int light, int salt) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e * 1.4f), left = 1 - e * e;
        for (int k = 0, n = m.some(9, 6); k < n; k++) { float a = k * TAU / n + 0.3f * rnd(k, salt), c = cos(a), d = sin(a), from = reach * 0.6f * e, far = reach * o * (0.55f + 0.55f * rnd(k, salt + 1)); point3(m, x, y + d * from, z + c * from, -far * 0.25f, d * far, c * far, reach * 0.13f * (1 - e), reach * 0.05f * (1 - e), 0.3f, 0.6f, 4, a, dark, light, left); }
    }

    /** A bubble that swells on something wet and bursts; dye first. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float f, int seed) {
        if (f <= 0 || f >= 1 || r < 0.04f) return;
        if (f < 0.85f) { float k = smooth(f * 1.5f); glob(m, x, y + 0.25f * r * k, z, 0, 1, 0, r * k, 0, seed + f * 3, seed, 7, 1); } else ripple(m, x, y + 0.2f * r, z, 0, 1, 0, 1.7f * r, (f - 0.85f) / 0.15f, alpha(GG, 0.9f));
    }

    /** A flat pool with a ragged lip; dye first. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float t, int salt, float left) {
        if (r < 0.05f || left < 0.04f) return;
        int n = m.some(26, 12);
        for (int row = 0; row < 4; row++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, q = row == 0 ? 0.05f : row == 1 ? 0.6f : row == 2 ? 0.93f : 1, w = 1 + 0.12f * sin(a * 5 + salt) + 0.08f * sin(a * 9 - salt + t * 0.08f), rr = r * q * (row > 1 ? w : 1), up = row == 2 ? 0.10f : row == 3 ? 0.0f : 0.05f + 0.025f * sin(a * 3 + t * 0.2f + row * 2);
            float px = x + cos(a) * rr, pz = z + sin(a) * rr, tilt = row >= 2 ? (row == 2 ? 0.5f : 1.2f) : 0.15f * sin(a * 4 + t * 0.15f + row);
            m.node(px, y + up, pz, 0.4f, 0.4f, wet(m, px, y + up, pz, cos(a) * tilt, 1, sin(a) * tilt, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A thick run of poison from a to b that sags or arches by {@code arch}; dye first. */
    private static void run(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float arch, float wa, float wb, float t, int seed, int sides, float left) {
        for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = mix(ax, bx, f); Y[i] = mix(ay, by, f) + arch * 4 * f * (1 - f) + 0.06f * sin(i * 1.7f - t * 0.9f + seed); Z[i] = mix(az, bz, f) + 0.06f * cos(i * 2.1f - t * 0.8f + seed); W[i] = mix(wa, wb, f) * (1 + 0.2f * sin(i * 2.6f - t * 1.1f + seed)); }
        rope(m, 9, sides, left);
    }

    /** A little block skull of fumes with two burning eyes. */
    private static void skull(MagicMesh m, float x, float y, float z, float s, float yaw, int dark, int light, int eye, float left) {
        if (s < 0.03f || left < 0.05f) return;
        float c = cos(yaw), d = sin(yaw);                                    // its face looks along (c, d)
        box(m, x, y, z, c * s * 0.8f, 0, d * s * 0.8f, 0, s * 0.75f, 0, -d * s * 0.85f, 0, c * s * 0.85f, dark, light, left);
        box(m, x + c * s * 0.15f, y - s * 0.95f, z + d * s * 0.15f, c * s * 0.55f, 0, d * s * 0.55f, 0, s * 0.3f, 0, -d * s * 0.55f, 0, c * s * 0.55f, dark, light, left);
        for (int k = -1; k < 2; k += 2) for (int face = -1; face < 2; face += 2) box(m, x + c * s * 0.82f * face - d * s * 0.38f * k, y + s * 0.05f, z + d * s * 0.82f * face + c * s * 0.38f * k, c * s * 0.07f, 0, d * s * 0.07f, 0, s * 0.24f, 0, -d * s * 0.22f, 0, c * s * 0.22f, eye, eye, left);
    }

    // ------------------------------------------------------------------ the parts the game asks for
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowSoft.floor = -1.5f;
        switch (spell) {
            case 0 -> badgers(m, t, dur, len);
            case 1 -> umbrella(m, t, dur, len, p);
            case 2 -> basilisk(m, t, dur, len);
            case 3 -> acidBall(m, t, dur, len);
            case 5 -> fruitThrown(m, t, dur, len, p);
            case 7 -> needle(m, t, dur, len);
            case 8 -> toad(m, t, dur, len);
            case 9 -> burrow(m, t, dur, len);
            case 10 -> hand(m, t, dur, len);
            case 16 -> plague(m, t, dur, len);
            default -> { FlowSoft.floor = FlowSoft.AIR; return false; }
        }
        FlowSoft.floor = FlowSoft.AIR;
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = 0;
        switch (spell) {
            case 4 -> neighbours(m, t, dur, r);
            case 6 -> abode(m, t, dur, r);
            case 11 -> mantle(m, t, dur, r);
            case 12 -> draught(m, t, dur, r);
            case 13 -> scorpion(m, t, dur, r);
            case 14 -> fogBomb(m, t, dur, r);
            case 15 -> rain(m, t, dur, r);
            case 17 -> deluge(m, t, dur, r);
            default -> { FlowSoft.floor = FlowSoft.AIR; return false; }
        }
        FlowSoft.floor = FlowSoft.AIR;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1;
        switch (spell) {
            case 5 -> fruitBurst(m, t, dur, p);
            case 7 -> needleHit(m, t, dur, p);
            case 8 -> blightHit(m, t, dur, p);
            default -> { FlowSoft.floor = FlowSoft.AIR; return false; }
        }
        FlowSoft.floor = FlowSoft.AIR;
        return true;
    }

    // ------------------------------------------------------------------ Aufwachen Dachs: poison badgers leap out of a puddle at your side and pounce
    private void badgers(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 4) / 4), hit = 0.6f * dur, end = Math.max(3, len - 1.0f);
        violet(); pool(m, 1.7f, -1.5f, 2.1f, 1.4f * ease(t / 3) * out, t, 3, 1);
        drops(m, 1.7f, -1.3f, 2.1f, 2.0f, 0.16f, clamp(t / 9), 8, 4, -1.5f);
        for (int k = 0; k < 3; k++) {                                        // the big one and two young ones
            float lag = k == 0 ? 0 : 1.2f + 0.8f * k, f = clamp((t - lag) / (hit - 1)), side = k == 0 ? 1 : k == 1 ? -1 : 1.6f, size = k == 0 ? 0.118f : 0.070f;
            if (t < lag) continue;
            float x = mix(1.9f, k == 0 ? end : end - 0.8f, f), z = mix(k == 0 ? 2.2f : 2.0f * side, k == 0 ? 0.35f : 1.15f * side, smooth(f)), hop = Math.abs(sin(f * PI * (k == 0 ? 2 : 3))), y = -1.5f + (k == 0 ? 1.3f : 0.9f) * hop, g = t * 1.5f + k * 2;
            float pounce = smooth((t - hit) / 3);
            PaintFigure.rest();
            PaintFigure.bend(2, 0.55f + 0.3f * sin(t * 1.3f) - 0.6f * smooth((t - hit - 2) / 2), 0, 0);   // jaw
            PaintFigure.bend(1, -0.15f - 0.25f * pounce, 0.15f * sin(t * 0.5f) - (k == 0 ? 0.3f : side * 0.3f), 0);
            float reach = f < 1 ? 0.85f * sin(g) : -1.1f * pounce;
            PaintFigure.bend(3, f < 1 ? reach : -1.3f + 0.6f * smooth((t - hit - 3) / 2), 0, 0); PaintFigure.bend(4, f < 1 ? 0.85f * sin(g + 0.6f) : -1.3f + 0.6f * smooth((t - hit - 4) / 2), 0, 0);
            PaintFigure.bend(5, f < 1 ? -reach : 0.3f, 0, 0); PaintFigure.bend(6, f < 1 ? -0.85f * sin(g + 0.6f) : 0.3f, 0, 0); PaintFigure.bend(7, 0.4f * sin(t), 0.5f * sin(t * 0.7f), 0);
            float tip = f < 1 ? -0.3f * cos(f * PI * (k == 0 ? 2 : 3)) * (sin(f * PI * 2) >= 0 ? 1 : -1) : -0.35f * pounce;
            BADGER.draw(m, x, y + (f >= 1 ? 0.25f * sin(PI * clamp((t - hit) / 5)) : 0), z, size * (0.55f + 0.45f * ease((t - lag) / 3)), PI / 2 + (k == 0 ? 0.75f : 0.6f * Math.signum(side)) * (1 - 0.6f * smooth((t - hit + 4) / 5)), tip, -99, 99, 0.1f, white(out));
            violet(); run(m, Math.max(1.2f, x - 2.6f), -1.42f, mix(1.4f * Math.signum(side), z, 0.4f), x - (k == 0 ? 0.9f : 0.5f), y + 0.3f, z, 0.1f, 0.03f, k == 0 ? 0.24f : 0.13f, t, k, 6, out);
            for (int i = 0, n = m.some(k == 0 ? 4 : 2, 2); i < n; i++) { float b = (i + 1f) / n; puff(m, x - 0.6f - 2.4f * b * f, -1.0f + 0.5f * b + 0.3f * sin(i * 3f), z + 0.3f * cos(i * 2.2f), (k == 0 ? 0.55f : 0.32f) * (0.6f + b), i % 2 == 0 ? SMOKE0 : FUME0, i % 2 == 0 ? SMOKE1 : FUME1, 0.7f * out * (1 - 0.5f * b) * smooth(f * 5), i + k * 7, t); }
        }
        float h = (t - hit) / (dur - hit);                                   // the pounce: three rakes of claws and a splash
        if (h > 0) {
            for (int c = -1; c < 2; c++) { float e = smooth(h * 3.5f - 0.15f * (c + 1)), fade = 1 - smooth(h * 1.6f - 0.6f); if (e <= 0 || fade <= 0) continue; for (int i = 0; i < 7; i++) { float f = i / 6f * e, a = 1.15f - 2.3f * f; m.point(len - 0.45f - 0.3f * sin(PI * f), -0.35f + 1.5f * sin(a) * 0.95f + 0.3f * c, c * 0.55f + 0.9f * (cos(a) - 0.7f), 0.17f * sin(PI * Math.min(0.98f, 0.04f + 0.94f * i / 6f)) , alpha(c == 0 ? GG : AL, fade)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            green(); pool(m, len, -1.47f, 0, 1.5f * ease(h * 3), t, 5, out); violet(); drops(m, len, -0.2f, 0, 2.3f, 0.19f, clamp(h), 10, 9, -1.5f);
            for (int i = 0, n = m.some(5, 3); i < n; i++) puff(m, len + way(i, n, 0) * (0.5f + h), -0.5f + way(i, n, 1) * 0.6f + 0.9f * h, way(i, n, 2) * (0.5f + h), 0.55f + 0.5f * h, SMOKE0, SMOKE1, 0.85f * smooth(h * 6) * (1 - smooth(h * 1.8f - 0.8f)), i, t);
        }
    }

    // ------------------------------------------------------------------ Violett Schirm: a great umbrella of violet poison, its curtain pouring from the rim
    private void umbrella(MagicMesh m, float t, float dur, float len, float p) {
        FlowSoft.floor = 0;
        float open = ease(t / 10), close = smooth((t - dur + 14) / 14), live = 1 - smooth((t - dur + 7) / 7), mid = len * 0.5f, a = (len * 0.5f + 0.15f) * (0.15f + 0.85f * open) * (1 - 0.4f * close), b = 1.1f * (0.2f + 0.8f * open);
        float top = p * (1.55f - 0.35f * close) * (0.4f + 0.6f * open), rim = p * (0.84f - 0.35f * close) * (0.3f + 0.7f * open);
        violet();
        int ribs = 12, cols = m.some(ribs * 4, ribs * 2), rows = m.some(6, 4);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {       // the canopy, scalloped between its ribs
            float f = i / (float) rows, g = TAU * (k % cols) / cols, sc = Math.abs(sin(g * ribs * 0.5f)), q = sin(f * PI * 0.5f), c = cos(g), d = sin(g), pinch = 1 - 0.10f * f * sc;
            float x = mid + c * a * q * pinch, z = d * b * q * pinch, y = top - (top - rim) * (1 - cos(f * PI * 0.5f)) + 0.22f * sc * f * f * (p / 3.2f) - 0.10f * sc * sin(f * PI);
            int sector = (int) Math.floor((k % cols) / (float) cols * ribs);
            dye(sector % 2 == 0 ? DARK : 0xFF4A145C, sector % 2 == 0 ? WINE : 0xFFC06AD0, GLOSS);
            m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, c * q / Math.max(0.3f, a) * 1.6f, 0.45f + (1 - q) * 0.9f, d * q / b * 0.8f, live));
        }
        m.net(MOON, false, cols + 1);
        for (int r = 0, n = m.some(ribs, 8); r < n; r++) {                       // ribs and their drops
            float g = TAU * (r + 0.0f) / n, c = cos(g), d = sin(g);
            dye(SOOT, 0xFF7A3A86, GLOSS);
            for (int i = 0; i < 6; i++) { float f = i / 5f, q = sin(f * PI * 0.5f); X[i] = mid + c * a * q * 1.02f; Z[i] = d * b * q * 1.02f; Y[i] = top - (top - rim) * (1 - cos(f * PI * 0.5f)) + 0.03f; W[i] = 0.07f * (1 - 0.4f * f) * (p / 3.2f); }
            rope(m, 6, 4, live);
            dye(SOOT, 0xFF8A3E94, GLOSS); glob(m, mid + c * a * 1.04f, rim - 0.06f, d * b * 1.04f, 0, -1, 0, 0.12f, 0.9f, t, r, 6, live);
        }
        // the crooked stalk with its hook, and the ferrule on top
        dye(SOOT, 0xFF6E2E7C, GLOSS);
        for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = mid + 0.10f * sin(f * 3.2f); Y[i] = mix(0.55f, top + 0.45f, f) * (0.4f + 0.6f * open); Z[i] = 0; W[i] = 0.13f; }
        rope(m, 9, 6, live);
        for (int i = 0; i < 8; i++) { float g = PI * i / 7f; X[i] = mid + 0.34f - 0.34f * cos(g); Y[i] = (0.55f - 0.42f * sin(g)) * (0.4f + 0.6f * open); Z[i] = 0; W[i] = 0.14f; }
        green(); rope(m, 8, 6, live);
        glob(m, mid + 0.02f, (top + 0.5f) * (0.4f + 0.6f * open), 0, 0, 1, 0, 0.16f, 1.2f, t, 3, 8, live);
        // the curtain: runs of poison pour from the rim to the ground, green ones among the violet
        float fall = ease((t - 4) / 12);
        int n = m.some(17, 11);
        for (int k = 0; k < n; k++) {
            float g = TAU * (k + 0.5f) / n, x = mid + cos(g) * a * 0.98f, z = sin(g) * b * 0.98f, foot = mix(rim - 0.3f, 0.02f, clamp(fall * (1.1f + 0.3f * rnd(k, 2))) * (1 - 0.0f));
            if (k % 4 == 1) green(); else violet();
            for (int i = 0; i < 6; i++) { float f = i / 5f, wave = sin(f * 9 - t * 0.55f + k * 2.3f); X[i] = x + 0.05f * wave * f; Z[i] = z + 0.05f * cos(f * 7 - t * 0.4f + k) * f; Y[i] = mix(rim - 0.05f, foot, f); W[i] = (0.045f + 0.035f * Math.max(0, wave)) * (1 - 0.45f * close) * (p / 3.2f) * (i == 0 ? 1.6f : 1) * 1.15f; }
            rope(m, 6, 4, live);
            float d = frac(t / (13 + 4 * rnd(k, 5)) + rnd(k, 1)); if (fall > 0.9f && k % 2 == 0) glob(m, x, mix(rim - 0.2f, 0.15f, d * d), z, 0, -1, 0, 0.10f * (p / 3.2f) * (1 - 0.4f * d), 1.4f, t, k, 6, live);
        }
        // the veil between them, thin enough to see through
        int vc = m.some(20, 10);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= vc; i++) {
            float f = j / 4f, u = i / (float) vc, x = mix(mid - a * 0.96f, mid + a * 0.96f, u), h = rim + (top - rim) * 0.35f * sin(PI * u);
            float flow = 0.5f + 0.5f * sin(u * 31 + f * 6 - t * 0.35f) * sin(u * 13 - f * 9 + t * 0.2f);
            m.node(x, mix(h, 0.05f, f * fall), 0.20f * sin(u * 17 + t * 0.12f) * f, 0.5f, 0.5f, alpha(blend(0xFF5A1A70, 0xFFD07AE0, flow), (0.20f + 0.34f * flow) * live * fall));
        }
        m.net(SOFT, false, vc + 1);
        // a boiling gutter at its foot
        violet();
        for (int i = 0; i < 30; i++) { float u = i / 29f; X[i] = mix(mid - a, mid + a, u); Y[i] = 0.03f; Z[i] = 0.18f * sin(u * 23 + t * 0.1f); W[i] = 0.17f * sin(PI * (0.04f + 0.92f * u)) * (1 + 0.3f * sin(u * 40 - t * 0.3f)) * fall; }
        rope(m, 30, 5, live);
        for (int i = 0, c = m.some(4, 3); i < c; i++) { float f = frac(t / (16 + 5 * rnd(i, 4)) + rnd(i, 3)), u = (i + 0.5f) / c; green(); bubble(m, mix(mid - a, mid + a, u), 0.08f, 0.35f * sin(i * 2.6f), 0.26f * live * fall, f, i); }
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float f = frac(t / 30 + i * 0.381f), u = frac(i * 0.618f); puff(m, mix(mid - a, mid + a, u), 0.2f + 1.3f * f, 0.5f * sin(i * 2.4f), 0.35f + 0.5f * f, i % 2 == 0 ? SMOKE0 : FUME0, i % 2 == 0 ? SMOKE1 : FUME1, 0.55f * live * fall * sin(PI * f), i, t); }
    }

    // ------------------------------------------------------------------ Basilisk's Breath: the crowned head rears up at your side and pours its venom over a widening cone
    private void basilisk(MagicMesh m, float t, float dur, float len) {
        float up = ease(t / 6), down = smooth((t - dur + 7) / 7), live = 1 - smooth((t - dur + 5) / 5), blow = smooth((t - 5) / 4) * (1 - smooth((t - dur + 9) / 7)), s = 0.102f;
        float bx = 1.9f, bz = 2.4f, by = -1.5f - 2.6f * (1 - up) - 2.2f * down, rear = (1 - smooth((t - 5) / 3));
        violet(); pool(m, bx - 0.1f, -1.48f, bz, 1.35f * ease(t / 4) * live, t, 5, 1);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t / 11 + i * 0.37f); violet(); bubble(m, bx + cos(i * 2.4f) * 0.95f, -1.45f, bz + sin(i * 2.4f) * 0.95f, 0.24f * live, f, i); }
        PaintFigure.rest();
        PaintFigure.bend(1, -0.28f * rear - 0.04f, 0.04f * sin(t * 0.4f), -0.42f * up); PaintFigure.bend(2, -0.18f * rear + 0.10f * blow, 0.05f * sin(t * 0.4f + 1), -0.34f * up);
        PaintFigure.bend(3, 0.05f + 0.12f * blow, -0.55f, 0.62f * up); PaintFigure.bend(4, 0.68f * smooth((t - 3) / 4) * (1 - down) + 0.05f * sin(t * 2.1f) * blow, 0, 0);
        float yaw = PI / 2 + 1.15f;
        BASILISK.draw(m, bx, by, bz, s, yaw, 0.05f * blow, -1.5f - by, 99, 0.25f, white(live));
        // the breath
        float mx = bx + 1.0f, mz = bz - 2.0f, my = by + 22.0f * s, front = ease((t - 5) / 8);
        if (t < 5) return;
        green(); run(m, mx - 0.35f, my, mz + 0.05f, mx + 1.9f, my - 0.15f, mz - 0.55f, 0.1f, 0.16f, 0.50f, t, 2, 8, blow);
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                        // the rolling cone
            float f = frac(t / 13 + i * 0.618f), far = f * front, x = mx + 0.6f + (len - mx - 0.6f) * far, wide = 0.2f + 3.3f * far, a = i * 2.39996f + t * 0.05f, q = 0.25f + 0.75f * rnd(i, 3);
            float y = mix(my, -0.55f, far) + sin(a) * wide * q * 0.33f, z = mix(mz, 0, smooth(far * 1.6f)) + cos(a) * wide * q;
            boolean g = i % 3 == 0;
            puff(m, x, y, z, 0.42f + 1.35f * far, g ? FUME0 : i % 3 == 1 ? SOOT : SMOKE0, g ? FUME1 : SMOKE1, blow * (float) Math.sqrt(Math.max(0, sin(PI * clamp(0.08f + 0.9f * f)))), i, t);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                         // gouts of venom thrown through it
            float f = frac(t / 10 + i * 0.381f), far = f * front, a = i * 2.4f, wide = 3.0f * far, x = mx + (len - mx) * far, y = mix(my, -0.6f, far * far) + sin(a) * wide * 0.3f, z = mix(mz, 0, smooth(far * 1.6f)) + cos(a) * wide * (0.3f + 0.7f * rnd(i, 4));
            if (i % 2 == 0) green(); else violet();
            glob(m, x, y, z, len, -1.2f * far, z - mz, (0.13f + 0.13f * rnd(i, 7)) * (1 - 0.3f * f), 1.6f, t, i, 6, blow);
        }
        green(); for (int i = -2; i <= 2; i++) pool(m, len * 0.72f + 0.8f * (i & 1), -1.48f, i * 1.35f, 0.75f * smooth((t - 10 - Math.abs(i)) / 5) * live, t, i + 9, live);
        m.light(mx, my, mz, 0.7f, 0xFF86E018, 0.7f * blow);
    }

    // ------------------------------------------------------------------ Acid Ball: a seething lime ball that drips through the ground and bursts in a splash of acid
    private void acidBall(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.78f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = 1.6f + Math.max(0, len - 1.6f) * go, y = -0.1f - 0.25f * go + 1.7f * sin(PI * go), z = 1.8f * (1 - smooth(go * 5 - 4)), r = 1.35f * ease(t / 2.5f);
        if (t < 8) { acid(); float e = t / 8; splash(m, 1.7f, -0.1f, 1.8f, 1.7f, e, AD, AL, 4); acid(); drops(m, 1.6f, -0.2f, 1.8f, 2.2f, 0.15f, e, 10, 2, -1.5f); }
        if (h <= 0) {
            acid(); glob(m, x, y, z, 1, 0, 0, r, 0.25f, t * 1.4f, 1, 9, 1);
            dye(GD, GL, AG); for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.4f + t * 0.5f, b = i * 1.3f - t * 0.3f; glob(m, x + cos(a) * cos(b) * r * 0.85f, y + sin(b) * r * 0.85f, z + sin(a) * cos(b) * r * 0.85f, 0, 1, 0, r * (0.30f + 0.08f * sin(t + i * 2)), 0, t, i, 7, 1); }
            for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = t * 0.65f + i * TAU / n; acid(); glob(m, x - 0.2f + 0.2f * sin(a * 2), y + cos(a) * (r + 0.5f), z + sin(a) * (r + 0.5f), -1.6f, -sin(a), cos(a), 0.17f, 1.6f, t, i, 6, 1); }
            m.light(x, y, z, 1.6f, 0xFFB8F020, 0.45f);
            acid(); for (int k = -1; k < 2; k += 2) run(m, Math.max(1.5f, x - 3.6f), y - 0.7f, z + k * 0.65f, x - 0.5f, y, z + k * 0.32f, 0.15f, 0.02f, 0.30f, t, k + 2, 6, 1);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                         // fumes, and the holes its drips eat into the ground
            float at = (i + 0.5f) / n, px = 1.6f + Math.max(0, len - 1.6f) * at, age = t - arrive * at; if (age < 0) continue;
            float fade = 1 - smooth((t - dur + 5) / 5), hz = 0.5f * sin(i * 2.7f) + 1.8f * (1 - smooth(at * 5 - 4));
            puff(m, px, -0.1f + 1.7f * sin(PI * at) + 0.09f * age, hz, 0.4f + 0.06f * age, 0xFF4A6A08, 0xFFD8FF6A, 0.6f * fade * (1 - smooth(age / 11)), i, t);
            float fallen = smooth(age / 5);
            if (fallen < 1) { acid(); glob(m, px, mix(-0.3f + 1.6f * sin(PI * at), -1.45f, fallen * fallen), hz, 0, -1, 0, 0.15f, 1.2f, t, i, 6, 1); }
            else { dye(0xFF0A1400, 0xFF294000, 0xFF80B000); pool(m, px, -1.49f, hz, 0.45f * fade, t, i, 1); acid(); hoop(m, px, -1.45f, hz, 0, 1, 0, 0.45f * fade, 0.05f, 0.03f, i, 10, AD, AL, fade); puff(m, px, -1.2f + 0.05f * age, hz, 0.28f, 0xFF4A6A08, 0xFFD8FF6A, 0.5f * fade, i + 20, t); }
        }
        if (h > 0) {
            float fade = 1 - smooth(h * 2 - 1);
            acid(); crown(m, len, -1.45f, 0, 0, 1, 0, 2.1f, 3.4f, h, 9, 3, fade); drops(m, len, -0.4f, 0, 2.2f, 0.2f, h, 16, 7, -1.5f);
            pool(m, len, -1.47f, 0, 1.9f * ease(h * 3), t, 8, fade);
            for (int i = 0, n = m.some(8, 4); i < n; i++) puff(m, len + way(i, n, 0) * (0.6f + h), -0.4f + way(i, n, 1) * 0.5f + 1.4f * h, way(i, n, 2) * (0.6f + h), 0.6f + 0.6f * h, 0xFF4A6A08, 0xFFDCFF78, 0.8f * smooth(h * 5) * fade, i, t);
        }
    }

    // ------------------------------------------------------------------ Curse-Worker's Neighbor: stitched poison dolls take hands around you, drink the curses and throw them on your foes
    private void neighbours(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 8), live = 1 - smooth((t - dur + 7) / 7), out = ease((t - 9) / 14), rad = mix(1.7f, r * 0.5f, out);
        int n = m.some(6, 5);
        float turn = t * 0.035f;
        for (int i = 0; i < n; i++) {
            float a = turn + i * TAU / n, x = cos(a) * rad, z = sin(a) * rad, hop = Math.abs(sin(t * 0.55f + i * 0.9f)) * 0.28f * (1 - smooth((t - 26) / 6));
            PaintFigure.rest(); PaintFigure.bend(1, 0.2f * sin(t * 0.4f + i), 0, 0.22f * sin(t * 0.55f + i * 2));
            PaintFigure.bend(2, 0, 0, 0.25f * sin(t * 0.55f + i)); PaintFigure.bend(3, 0, 0, 0.25f * sin(t * 0.55f + i));
            DOLL.draw(m, x, -1.2f * (1 - up) + hop, z, 0.043f, PI / 2 - a, 0, 1.2f * (1 - up) - hop, 99, 0.1f, white(live));
            float b = turn + (i + 1) * TAU / n, nx = cos(b) * rad, nz = sin(b) * rad;       // the thread that ties neighbour to neighbour
            for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(mix(x, nx, f), 0.5f * up + hop * (1 - f) - 0.2f * sin(PI * f), mix(z, nz, f), 0.05f, alpha(EYE, live * up)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        violet(); for (int i = 0; i < n; i += 2) { float a = turn + i * TAU / n; pool(m, cos(a) * rad, 0.01f, sin(a) * rad, 0.6f * up * live, t, i, 1); }
        for (int i = 0, k = m.some(8, 6); i < k; i++) {                         // first the curses are drawn in from your friends, then flung out as burning skulls
            float a = i * TAU / k + 0.4f;
            float in = clamp((t - i % 3) / 11);
            if (in < 1) { float q = mix(r * 0.95f, 0.5f, in * in), aa = a + 2.2f * in; dye(SOOT, WINE, GLOSS); run(m, cos(aa - 0.55f) * (q + 1.1f), 0.9f, sin(aa - 0.55f) * (q + 1.1f), cos(aa) * q, 0.95f + 0.3f * sin(i * 2.2f), sin(aa) * q, 0.25f, 0.02f, 0.14f, t, i, 5, 1); }
            float fl = clamp((t - 14 - (i % 4)) / 14);
            if (fl > 0 && fl < 1) {
                float q = mix(0.9f, r, ease(fl)), y = 0.9f + 1.0f * sin(PI * fl), aa = a + 0.4f;
                dye(SOOT, WINE, GLOSS); run(m, cos(aa) * Math.max(0.6f, q - 1.8f), 0.7f, sin(aa) * Math.max(0.6f, q - 1.8f), cos(aa) * q, y, sin(aa) * q, 0.3f, 0.02f, 0.2f, t, i, 5, live);
                skull(m, cos(aa) * q, y, sin(aa) * q, 0.45f, aa, 0xFF1E0830, 0xFF9A4AB0, AL, live);
            }
        }
        m.wave(0, 0.1f, 0, 0, 1, 0, r, clamp((t - 14) / 18), 0xFFB040E0);
        for (int i = 0, k = m.some(8, 6); i < k; i++) { float a = i * TAU / k - turn, q = r * (0.88f + 0.08f * sin(i * 5f)); puff(m, cos(a) * q * out, 0.35f, sin(a) * q * out, 0.55f, SMOKE0, SMOKE1, 0.6f * out * live, i, t); }
    }

    // ------------------------------------------------------------------ Verbotenes Obst: the forbidden fruit, gathered between the hands and thrown, a green serpent wound round it
    private void fruitThrown(MagicMesh m, float t, float dur, float len, float p) {
        float form = ease(t / 3.5f), arrive = 0.82f * dur, go = clamp((t - 2.5f) / (arrive - 2.5f)), x = 2.7f + Math.max(0, len - 2.7f) * go, y = mix(1.2f, -0.1f, go) + 1.7f * sin(PI * go), r = 1.3f * p * (0.3f + 0.7f * form);
        float left = 1 - smooth((t - arrive) / 1.5f);
        violet();
        if (t < 7) for (int k = -1; k < 2; k += 2) { float thin = 1 - smooth((t - 3) / 4); run(m, 0.9f + 1.5f * smooth((t - 3) / 4), -0.65f, k * 1.35f, x - 0.1f, y, k * r * 0.5f, 0.25f, 0.20f * thin, 0.34f * thin, t, k + 3, 8, 1); }
        if (left <= 0) return;
        fruit(m, x, y, 0, r, t, 0.5f + 0.5f * sin(t * 0.6f), t * 0.22f, left);
        stalk(m, x, y, 0, r, t, left);
        green();                                                                 // the serpent that offers it
        float spin = t * 0.45f;
        for (int i = 0; i < 26; i++) { float f = i / 25f, a = spin + f * TAU * 1.55f, h = (f - 0.5f) * 1.25f * r, q = (float) Math.sqrt(Math.max(0.1f, r * r - h * h * 0.8f)) + 0.13f; X[i] = x + cos(a) * q * 0.9f; Y[i] = y + h; Z[i] = sin(a) * q; W[i] = (0.05f + 0.10f * smooth(f * 2.5f)) * p * form; }
        rope(m, 26, 7, left);
        float hx = X[25], hy = Y[25], hz = Z[25], dx = hx - X[23], dy = hy - Y[23], dz = hz - Z[23], l = Math.max(1e-4f, len3(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        glob(m, hx + dx * 0.18f, hy + dy * 0.18f + 0.06f, hz + dz * 0.18f, dx, dy + 0.15f, dz, 0.22f * form, 0.45f, t, 7, 9, left);
        for (int k = -1; k < 2; k += 2) m.sprite(SOFT, false, hx + dx * 0.30f - dz * 0.14f * k, hy + 0.16f, hz + dz * 0.30f + dx * 0.14f * k, 0.085f, 0, alpha(0xFFFFE040, left));
        violet(); for (int k = -1; k < 2; k += 2) run(m, Math.max(1.7f, x - 3.0f), y - 0.5f, k * 0.7f, x - r * 0.6f, y - 0.1f, k * 0.35f, 0.1f, 0.02f, 0.22f, t, k + 8, 6, left * smooth(go * 4));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t / 7 + i * 0.381f), a = i * 2.4f; violet(); glob(m, x - 2.6f * f * smooth(go * 3), y + sin(a) * (r + 0.5f * f) - 0.9f * f * f, cos(a) * (r + 0.7f * f), -2, -f, 0, 0.13f * (1 - f) * left, 1.4f, t, i, 6, 1); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) puff(m, x - 0.9f - 0.45f * i, y - 0.1f * i + 0.2f * sin(i * 2f), 0.4f * cos(i * 2.6f), 0.5f + 0.06f * i, SMOKE0, SMOKE1, 0.6f * left * smooth(go * 3) * (1 - i / 7f), i, t);
    }
    private static float len3(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** The fruit: a wet apple, dented at its stalk, black blotches wandering over it. {@code spin} rolls it forward. */
    private static void fruit(MagicMesh m, float x, float y, float z, float r, float t, float ripe, float spin, float left) {
        int n = m.some(20, 12), rows = m.some(12, 8);
        float ca = cos(spin * 0.35f), sa = sin(spin * 0.35f);                  // a lazy tumble forward
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), dent = 1 - 0.24f * (float) Math.exp(-13 * (1 - c)) - 0.10f * (float) Math.exp(-10 * (1 + c)), rib = 1 + 0.035f * cos(b * 5) * s, q = r * dent * rib * (1 + 0.025f * sin(b * 3 + t * 0.8f + a * 4)), nx = cos(b) * s, nz = sin(b) * s;
            float ox = nx * ca + c * sa, oy = -nx * sa + c * ca, px = x + (nx * ca + c * sa * 1.0f) * q * 1.05f, py = y + oy * q * 0.97f, pz = z + nz * q * 1.05f;
            float blot = smooth((sin(b * 2 + t * 0.12f + c * 3) + sin(b * 3 - t * 0.09f - c * 5) + 0.5f * sin(c * 9 + b)) * 1.1f - 0.2f);
            dye(blend(DARK, SOOT, blot), blend(blend(WINE, 0xFFD0308C, ripe), 0xFF40184A, 0.85f * blot), GLOSS); m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, ox, oy, nz, left));
        }
        m.net(MOON, false, n + 1);
    }
    private static void stalk(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = x + 0.45f * r * f * f; Y[j] = y + r * 0.72f + 0.75f * r * f; Z[j] = z + 0.10f * r * sin(f * 4); W[j] = r * (0.13f - 0.05f * f); }
        dye(0xFF1A0C04, 0xFF7A4A22, 0xFFE0B880); rope(m, 6, 6, left);
        green(); point3(m, x + 0.05f * r, y + 0.95f * r, z, -0.55f * r, 0.35f * r, 0.75f * r, 0.34f * r, 0.04f * r, 0.4f, 0.22f, 4, 0.4f, GD, GL, left);
    }

    /** The fruit splits in two and the poison inside it goes everywhere. */
    private void fruitBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e * 3), live = 1 - smooth((e - 0.65f) / 0.35f), R = 2.6f * p;
        if (e < 0.55f) {                                                            // the two halves fall apart, pale flesh and black seeds inside
            float gone = 1 - smooth((e - 0.3f) / 0.25f), rr = 1.25f * p;
            for (int side = -1; side < 2; side += 2) {
                int n = m.some(12, 8), rows = 5; float cz = side * (0.25f + 1.6f * open) * p, cy = 0.35f + 0.7f * sin(PI * clamp(e * 1.8f)) - 1.1f * smooth((e - 0.2f) * 2.5f), tilt = 0.9f * open;
                for (int inner = 0; inner < 2; inner++) {
                    for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
                        float f = k / (float) rows, b = TAU * (i % n) / n, a = f * PI * 0.5f;
                        float u = inner == 0 ? sin(a) : f, depth = inner == 0 ? cos(a) : 0;                    // the skin is a bowl, the cut face is flat
                        float lx = cos(b) * u * rr, ly = sin(b) * u * rr * (1 - 0.12f * (float) Math.exp(-8 * (1 - sin(b)))), lz = side * depth * rr * 0.85f;
                        float ct = cos(tilt * side), st = sin(tilt * side), y2 = ly * ct - lz * st, z2 = ly * st + lz * ct;
                        float nx = inner == 0 ? cos(b) * u : 0, ny = inner == 0 ? sin(b) * u : side * st, nz = inner == 0 ? side * depth : -side * ct;
                        if (inner == 0) dye(DARK, i % 4 == 0 ? 0xFF6A2070 : WINE, GLOSS);
                        else if (u > 0.82f) dye(DARK, WINE, GLOSS); else if (u > 0.3f) dye(0xFF5E8A1A, 0xFFD2F07A, 0xFFFFFFE0); else dye(0xFF3A5A0C, 0xFF9CC83A, GG);
                        m.node(lx, cy + y2, cz + z2, 0.4f, 0.4f, wet(m, lx, cy + y2, cz + z2, nx, ny, nz, gone));
                    }
                    m.net(MOON, false, n + 1);
                }
                for (int i = 0; i < 4; i++) { float b = i * 1.6f + 0.4f, ly = sin(b) * 0.42f * rr, ct = cos(tilt * side), st = sin(tilt * side); point3(m, cos(b) * 0.42f * rr, cy + ly * ct + side * 0.04f * st, cz + ly * st - side * 0.04f * ct, cos(b) * 0.3f * p, sin(b) * 0.3f * p, 0, 0.10f * p, 0.03f * p, 0.6f, 0.5f, 4, 0, SOOT, 0xFF5A2A18, gone); }
            }
        }
        green(); crown(m, 0, -1, 0, 0, 1, 0, R * 0.75f, 3.4f * p, clamp((e - 0.02f) * 1.25f), 6, 4, live);
        violet(); crown(m, 0, -0.95f, 0, 0, 1, 0, R * 0.30f, 4.6f * p, clamp(e * 1.1f), 5, 11, live);
        violet(); pool(m, 0, -0.98f, 0, R * ease(e * 2.6f), t, 4, live);
        green(); pool(m, 0.4f, -0.95f, -0.3f, R * 0.55f * ease(e * 2.2f), t, 9, live);
        drops(m, 0, 0, 0, R * 0.95f, 0.23f * p, clamp(e * 1.15f), 14, 8, -1);
        violet(); for (int i = 0, n = m.some(3, 2); i < n; i++) bubble(m, cos(i * 2.3f) * R * 0.6f, -0.95f, sin(i * 2.3f) * R * 0.6f, 0.3f * p * live, frac(e * 2 + i * 0.27f), i);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float q = R * (0.25f + 0.6f * ease(e * 1.6f)); puff(m, way(i, n, 0) * q, Math.max(-0.5f, way(i, n, 1) * q * 0.5f) + 0.6f * p * e, way(i, n, 2) * q, p * (0.55f + 0.55f * e), i % 3 == 0 ? FUME0 : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.75f * smooth((e - 0.1f) * 5) * live, i, t); }
        m.light(0, 0.2f, 0, 2.0f * p, EYE, 0.7f * (1 - smooth(e * 4)));
        ripple(m, 0, -0.85f, 0, 0, 1, 0, R * 1.05f, clamp(e * 2.2f), 0xFFD060E0);
    }

    // ------------------------------------------------------------------ Poison Cloud's Abode: a crooked house of poison rises and its chimney smothers the ground around it
    private void abode(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), end = smooth((t - dur + 14) / 14), live = 1 - smooth((t - dur + 8) / 8), sink = 6.6f * (1 - up) + 6.6f * smooth((t - dur + 16) / 16), s = 0.168f;
        violet(); pool(m, 0, 0.01f, 0, 2.0f * ease(t / 8) * live, t, 2, 1);
        dye(SOOT, 0xFF6A2A78, GLOSS);                                           // the wet rim of its ground
        int n = 39; for (int i = 0; i < n; i++) { float a = i * TAU / (n - 1), w = 0.04f * r * sin(a * 5 + 1); X[i] = cos(a) * (r + w); Z[i] = sin(a) * (r + w); Y[i] = 0.02f; W[i] = (0.20f + 0.12f * sin(a * 7 + t * 0.16f)) * ease(t / 9) * live; }
        rope(m, n, 5, 1);
        for (int i = 0, b = m.some(10, 5); i < b; i++) { float len = 15 + 6 * rnd(i, 5), f = frac(t / len + rnd(i, 1)), a = i * TAU / b + 0.7f * rnd(i, 3), q = r * (i % 2 == 0 ? 0.97f : 0.55f + 0.3f * rnd(i, 4)); if (i % 3 == 0) green(); else violet(); bubble(m, cos(a) * q, 0.05f, sin(a) * q, 0.42f * live * ease(t / 12), f, i); }
        float yaw = -PI / 2 + 0.28f, breathe = 1 + 0.012f * sin(t * 0.3f);
        PaintFigure.rest();
        HOUSE.draw(m, 0, -sink, 0, s * breathe, yaw, 0.015f * sin(t * 0.21f), sink, 99, 0.2f, white(live));
        for (int k = -1; k < 2; k += 2) { float lx = -3.6f, lz = 1.4f * k; m.light(lx * 0.55f, 1.8f - sink, lz * 0.55f, 0.8f, 0xFFA0F030, 0.5f * up * live); }
        // the chimney: heavy clouds climb, lean and come down again around the house
        float cx = sin(yaw) * -4 * s + cos(yaw) * -7 * s, cz = cos(yaw) * -4 * s - sin(yaw) * -7 * s, top = 30 * s - sink;
        for (int i = 0, c = m.some(9, 5); i < c; i++) { float f = frac(t / 36 + i / (float) c), a = i * 2.4f; puff(m, cx + cos(a) * 3.2f * f * f, top + 2.6f * sin(f * PI * 0.62f), cz + sin(a) * 3.2f * f * f, 0.55f + 1.35f * f, i % 3 == 0 ? FUME0 : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.95f * up * live * smooth(f * 8) * (1 - smooth((f - 0.65f) / 0.35f)), i, t); }
        // the fog that fills the abode: three rings of low heaps turning against each other
        float spread = ease((t - 4) / 18);
        for (int ring = 0; ring < 3; ring++) {
            float rr = r * (ring == 0 ? 0.90f : ring == 1 ? 0.62f : 0.36f);
            for (int i = 0, c = m.some(ring == 0 ? 16 : ring == 1 ? 11 : 6, ring == 0 ? 9 : 5); i < c; i++) {
                float a = i * TAU / c + t * (ring == 1 ? -0.012f : 0.009f) + ring, f = frac(t / 44 + i * 0.381f + ring * 0.3f);
                puff(m, cos(a) * rr * spread, 0.35f + 0.2f * ring + 0.5f * f, sin(a) * rr * spread, (0.75f + 0.5f * f) * (0.4f + 0.6f * spread), i % 4 == 0 ? FUME0 : ring == 2 ? SOOT : SMOKE0, i % 4 == 0 ? FUME1 : SMOKE1, (0.42f + 0.33f * sin(PI * f)) * live * spread, i + ring * 20, t);
            }
        }
        for (int i = 0, c = m.some(12, 5); i < c; i++) { float f = frac(t / 30 + i / (float) c), a = i * 2.1f, q = r * (0.3f + 0.65f * rnd(i, 9)); green(); glob(m, cos(a) * q, 0.2f + 2.4f * f, sin(a) * q, 0, 1, 0, 0.09f * sin(PI * f) * live * spread, 0.4f, t, i, 6, 1); }
        if (end < 1) { float f = frac(t / 40); skull(m, cos(2.4f + (float) Math.floor(t / 40) * 2.4f) * r * 0.6f, 0.8f + 1.8f * f, sin(2.4f + (float) Math.floor(t / 40) * 2.4f) * r * 0.6f, 0.42f * sin(PI * f), PI, 0xFF1C0A2A, 0xFF8E4AA8, AL, live * up); }
    }

    // ------------------------------------------------------------------ Venom Needle Volley: a thick barbed stinger with a corkscrew of venom (drawn for each of the four)
    private void needle(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.85f * dur, go = clamp(t / arrive), x = 1.8f + Math.max(0, len - 1.8f) * go, y = mix(0.6f, -0.3f, go) + 1.1f * sin(PI * go), z = 1.4f * (1 - smooth(go * 4 - 3)), live = 1 - smooth((t - arrive) / (dur - arrive));
        if (t < 7) { float e = t / 7; splash(m, 1.9f, 0.6f, 1.4f, 2.6f, e, GD, AL, 9); green(); drops(m, 1.8f, 0.55f, 1.3f, 2.6f, 0.22f, e, 7, 3, -1.5f); ripple(m, 2.0f, 0.6f, 1.4f, 1, 0, 0, 2.4f, e, AL); }
        if (live <= 0) return;
        PaintFigure.rest();
        NEEDLE.draw(m, x, y, z, 0.27f, PI / 2, 0, -99, 99, 0.1f, white(live));
        float back = Math.max(1.6f, x - 6.0f);
        green(); run(m, back, y - 0.15f, z, x - 2.6f, y, z, 0.1f, 0.05f, 0.6f, t, 1, 6, live);
        for (int k = 0; k < 2; k++) {                                              // two threads of venom wound round the flight
            violet();
            for (int i = 0; i < 18; i++) { float f = i / 17f, px = mix(back, x + 0.6f, f), a = px * 1.8f - t * 0.9f + k * PI, q = 1.5f * sin(PI * (0.1f + 0.85f * f)); X[i] = px; Y[i] = y + cos(a) * q; Z[i] = z + sin(a) * q; W[i] = 0.3f * (0.25f + 0.75f * f); }
            rope(m, 18, 4, live);
        }
        green(); for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = frac(t / 6 + i * 0.381f); glob(m, x - 0.6f - 2.2f * f, y - 0.2f - 1.0f * f * f, z + 0.9f * sin(i * 2.4f), -1, -1.4f * f, 0, 0.22f * (1 - f), 1.2f, t, i, 6, live); }
        m.light(x + 2.2f, y, z, 1.4f, 0xFFA8F020, 0.8f * live);
    }

    /** The stingers stand in their mark, the venom sprays out of it. */
    private void needleHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), live = 1 - smooth((e - 0.7f) / 0.3f), s = 0.125f * (0.6f + 0.4f * p);
        for (int k = 0; k < 3; k++) {
            float yaw = PI / 2 + (k - 1) * 0.95f, tip = 0.35f + 0.42f * (k == 1 ? 1 : 0.1f * k), in = ease((t - k * 0.7f) / 2.5f);
            if (t < k * 0.7f) continue;
            float away = 1.55f + 1.9f * (1 - in), dx = sin(yaw) * cos(tip), dz = cos(yaw) * cos(tip), dy = -sin(tip);       // tip > 0 noses it down
            PaintFigure.rest(); NEEDLE.draw(m, -dx * away, 0.25f - dy * away, -dz * away, s, yaw, tip, -99, 99, 0.1f, white(live));
        }
        splash(m, 0, 0.25f, 0, 2.2f * p, clamp(e * 1.2f), GD, AL, 2); green(); pool(m, 0, -0.98f, 0, 1.25f * p * ease(e * 2.5f), t, 6, live);
        violet(); drops(m, 0, 0.5f, 0, 2.0f * p, 0.16f * p, clamp(e * 1.2f), 10, 5, -1);
        float tall = ease(t / 3) * (1 - smooth((e - 0.45f) / 0.45f));
        if (tall > 0.04f) for (int k = 0; k < 7; k++) { float a = k * TAU / 7, lean = k == 0 ? 0 : 0.75f, h = (k == 0 ? 3.6f : 2.0f + 0.9f * rnd(k, 8)) * p * tall; point3(m, cos(a) * 0.3f * p, -0.6f, sin(a) * 0.3f * p, cos(a) * lean * p * tall, h, sin(a) * lean * p * tall, 0.3f * p * tall, 0.22f * p, 0.25f, 0.8f, 4, a, k % 2 == 0 ? GD : DARK, k % 2 == 0 ? AL : WINE, 1); }
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.3f, o = ease(e * 2.4f); point3(m, cos(a) * 0.35f, 0.3f + sin(a) * 0.35f * 1.2f, 0, cos(a) * 1.2f * p * o, sin(a) * 1.2f * p * o, 0, 0.13f * p * (1 - smooth(e * 1.8f)), 0.02f, 0.3f, 0.5f, 4, 0, GD, GG, 1 - smooth(e * 1.8f)); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) puff(m, way(i, n, 0) * p * (0.4f + 0.6f * e), 0.4f + way(i, n, 1) * 0.4f + e, way(i, n, 2) * p * (0.4f + 0.6f * e), p * (0.35f + 0.35f * e), FUME0, FUME1, 0.7f * smooth(e * 5) * live, i, t);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 1.6f * p, clamp(e * 2), AL);
    }

    // ------------------------------------------------------------------ Blight Spit: a warted toad squats at your side and spits a lumpy gob of blight
    private void toad(MagicMesh m, float t, float dur, float len) {
        float up = ease(t / 4), sit = 1 - smooth((t - 12) / 6), tx = 2.4f, tz = 2.2f, s = 0.096f, spit = smooth((t - 1.5f) / 2.5f);
        blight(); pool(m, tx, -1.48f, tz, 1.1f * up * sit, t, 4, 1);
        PaintFigure.rest(); PaintFigure.bend(1, 0.75f * spit * (1 - smooth((t - 9) / 4)), 0, 0);
        float squash = sin(PI * clamp((t - 2) / 4));
        if (sit > 0) TOAD.draw(m, tx - 0.25f * squash, -1.5f - 1.6f * (1 - up) - 1.6f * (1 - sit), tz, s * (1 + 0.06f * squash), PI + 0.45f, -0.18f * squash, -99, 99, 0.1f, white(Math.min(1, sit * 1.5f)));
        float go = clamp((t - 2.5f) / (dur - 2.5f)), x = tx + 1.0f + Math.max(0, len - tx - 1.0f) * go, lane = smooth(go * 1.4f), z = mix(tz - 0.7f, 0, lane), y = mix(-0.6f, -0.2f, go) + 2.0f * sin(PI * go), r = 0.82f * ease((t - 2.5f) / 2);
        if (t < 2.5f) return;
        float live = 1 - smooth((t - dur + 2) / 2);
        blight(); glob(m, x, y, z, 1, 0, 0, r, 0.35f, t * 1.1f, 3, 10, live);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f + t * 0.22f, b = i * 1.1f + t * 0.13f, q = r * 0.86f; if (i % 3 == 0) violet(); else dye(0xFF1E2404, 0xFF7A8A14, BG); glob(m, x + cos(a) * cos(b) * q, y + sin(b) * q, z + sin(a) * cos(b) * q, 0, 1, 0, r * (0.34f + 0.06f * sin(t * 0.8f + i)), 0, t, i, 7, live); }
        for (int k = -1; k < 2; k++) { if (k == 0) green(); else blight(); run(m, Math.max(tx + 0.9f, x - 3.4f), y - 0.3f - 0.1f * k, mix(tz - 0.4f, z, 0.7f) + 0.45f * k, x - 0.35f, y + 0.15f * k, z + 0.3f * k, -0.12f, 0.02f, k == 0 ? 0.22f : 0.14f, t, k + 5, 6, live); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t / 9 + i * 0.381f), a = i * 2.4f; blight(); glob(m, x - 2.8f * f, y + sin(a) * (0.45f + 0.5f * f) - 1.1f * f * f, z + cos(a) * (0.45f + 0.6f * f), -1, -f, 0, 0.11f * (1 - f), 1.0f, t, i, 6, live); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) puff(m, x - 0.8f - 0.5f * i, y + 0.15f * sin(i * 2f), z + 0.3f * cos(i * 2.6f), 0.42f + 0.07f * i, 0xFF3A3406, 0xFFD6C44A, 0.55f * live * (1 - i / 7f), i, t);
    }

    /** The gob breaks: a rotting splotch whose pustules swell and pop, spores going up. */
    private void blightHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), live = 1 - smooth((e - 0.68f) / 0.32f), R = p * 1.25f;  // p = the radius the server hurts
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                              // gobs flung up and out, each still tied to the splat by a string of it
            float a = i * TAU / n + 0.4f, f = clamp(e * 1.5f - 0.04f * (i % 3)), far = R * (0.7f + 0.6f * rnd(i, 6)) * ease(f * 1.3f), high = R * (2.0f + 1.5f * rnd(i, 7)), y = -0.8f + high * sin(PI * clamp(f * 0.85f));
            if (f >= 1) continue;
            float x = cos(a) * far, z = sin(a) * far;
            if (i % 3 == 0) dye(0xFF1E2404, 0xFF7A8A14, BG); else blight();
            float back = f * 0.45f + 0.3f, by = -0.8f + high * sin(PI * clamp(f * 0.85f * 0.72f));
            run(m, x * back / (0.3f + back), mix(by, y, 0.35f), z * back / (0.3f + back), x, y, z, 0.12f, 0.02f, 0.17f * R * (1 - 0.45f * f), t, i, 5, live);
            glob(m, x, y, z, cos(a), 1.5f - 3 * f, sin(a), (0.3f + 0.16f * rnd(i, 8)) * R * (1 - 0.4f * f), 0.5f, t, i, 8, live);
        }
        blight(); pool(m, 0, -0.98f, 0, 1.15f * R * ease(e * 3), t, 2, live);
        dye(0xFF1E2404, 0xFF7A8A14, BG); pool(m, -0.35f, -0.95f, 0.25f, 0.62f * R * ease(e * 2.6f), t, 7, live);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                              // pustules on the ground and up the body
            float a = i * 2.39996f, born = 0.03f + 0.035f * i, f = clamp((e - born) / 0.55f); if (f <= 0) continue;
            float q = i < 3 ? 0.42f : R * (0.55f + 0.5f * rnd(i, 2)), y = i < 3 ? -0.25f + 0.55f * i : -0.95f, s = (i < 3 ? 0.36f : 0.30f + 0.2f * rnd(i, 3)) * Math.min(1.2f, R) * smooth(f * 2.2f) * live;
            if (f < 0.85f) { if (i % 4 == 1) violet(); else blight(); glob(m, cos(a) * q, y + 0.4f * s, sin(a) * q, 0, 1, 0, s * (1 + 0.12f * sin(t * 1.3f + i)), 0, t, i, 8, 1); green(); glob(m, cos(a) * q, y + 1.2f * s, sin(a) * q, 0, 1, 0, s * 0.36f, 0, t, i + 30, 6, 1); }
            else { blight(); drops(m, cos(a) * q, y + 0.4f, sin(a) * q, 0.8f, 0.09f, (f - 0.85f) / 0.15f, 5, i, -1); }
        }
        blight(); drops(m, 0, 0.2f, 0, 1.6f * R, 0.17f, clamp(e * 1.25f), 14, 9, -1);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = clamp(e * 1.3f - 0.03f * i), a = i * 2.4f; puff(m, cos(a) * R * (0.2f + 0.6f * f), -0.4f + (2.6f + 3.2f * rnd(i, 4)) * f, sin(a) * R * (0.2f + 0.6f * f), 0.6f + 0.7f * f, 0xFF3A3406, 0xFFDCCC54, 0.8f * smooth(f * 5) * live, i, t); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 1.4f * R, clamp(e * 2.2f), 0xFFE8D040);
    }

    // ------------------------------------------------------------------ Poison Badger Burrow: the ground heaves along your path and the badger breaks out beside you
    private void burrow(MagicMesh m, float t, float dur, float len) {
        float live = 1 - smooth((t - dur + 7) / 7), front = ease(t / 9);
        int n = Math.max(6, Math.min(16, Math.round(len * 2)));
        for (int i = 0; i < n; i++) {                                             // thrown-up sods along the tunnel
            float at = (i + 0.5f) / n, age = t - 9 * at * 0.7f; if (age < 0 || at > front + 0.05f) continue;
            float x = at * len, z = 0.28f * sin(i * 2.1f), up = ease(age / 3) * live, hop = Math.max(0, sin(PI * clamp(age / 9)));
            for (int k = 0; k < 5; k++) {                                            // clods split apart along the furrow, turf still on some of them
                float side = k % 2 == 0 ? 1 : -1, q = k == 4 ? 0.1f : (0.45f + 0.28f * (k / 2) + 0.2f * rnd(i + k, 3)) * side, h = (k == 4 ? 0.16f : 0.12f + 0.13f * rnd(i + k, 4)) * up, a = i * 1.7f + k * 2.3f, b = (0.4f + 0.5f * rnd(i, k)) * side, c = cos(a), sn = sin(a), cb = cos(b), sb = sin(b);
                box(m, x + 0.2f * sin(a), -1.0f + 0.6f * h + (0.3f + 0.7f * rnd(i + k, 5)) * hop, z + q, h * c, 0, h * sn, -h * sn * sb, h * cb, h * c * sb, -h * sn * cb, -h * sb, h * c * cb, k == 1 ? 0xFF1E3A0C : 0xFF241008, k == 1 ? 0xFF6AA82C : 0xFF946A3C, 1);
            }
            puff(m, x, -0.75f + 0.06f * age, z, 0.32f + 0.02f * age, i % 3 == 0 ? FUME0 : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.7f * live * (1 - 0.6f * smooth(age / 16)), i, t);
        }
        violet(); run(m, 0.1f, -0.93f, 0, Math.max(0.4f, len * front), -0.93f, 0, 0.02f, 0.10f, 0.26f, t, 4, 6, live);
        float e = clamp((t - 5) / 7); if (t < 5) return;
        float bx = len + 1.4f, bz = 2.0f, leap = sin(PI * clamp((t - 5) / 13)), y = -1.0f - 1.6f * (1 - ease(e * 1.4f)) + 2.2f * leap;
        violet(); pool(m, bx, -0.99f, bz, 1.25f * ease(e * 2) * live, t, 3, 1);
        dye(0xFF241008, 0xFF8A6236, 0xFFD8B890); crown(m, bx, -1.0f, bz, 0, 1, 0, 1.15f, 0.95f, clamp((t - 5) / 12), 7, 4, live);
        PaintFigure.rest(); PaintFigure.bend(2, 0.75f, 0, 0); PaintFigure.bend(1, -0.2f, -0.25f, 0.1f * sin(t));
        PaintFigure.bend(3, -1.4f + 0.5f * sin(t * 1.2f), 0, -0.25f); PaintFigure.bend(4, -1.4f - 0.5f * sin(t * 1.2f), 0, 0.25f); PaintFigure.bend(5, 0.5f, 0, 0); PaintFigure.bend(6, 0.5f, 0, 0); PaintFigure.bend(7, 0.5f * sin(t), 0, 0);
        BADGER.draw(m, bx, y, bz, 0.095f, PI / 2 + 0.55f, -0.55f * (1 - smooth((t - 12) / 8)), -1.0f - y, 99, 0.15f, white(live));
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * 2.4f, f = clamp((t - 5 - (i % 3)) / 14), d = 0.6f + 1.4f * f * (0.5f + rnd(i, 2)); if (f <= 0 || f >= 1) continue; float s = 0.12f * (1 - 0.5f * f); box(m, bx + cos(a) * d, -0.9f + 2.6f * f - 2.8f * f * f, bz + sin(a) * d, s * cos(f * 7), 0, s * sin(f * 7), 0, s, 0, -s * sin(f * 7), 0, s * cos(f * 7), i % 3 == 0 ? GD : 0xFF2E160A, i % 3 == 0 ? GL : 0xFF9A7442, 1); }
        for (int c = -1; c < 2; c++) { float q = clamp((t - 9) / 6), fade = 1 - smooth((t - 14) / 7); if (q <= 0 || fade <= 0) continue; for (int i = 0; i < 6; i++) { float f = i / 5f * q; m.point(bx + 0.9f + 0.5f * sin(PI * f), y + 1.9f - 1.8f * f, bz - 0.2f + 0.34f * c + 0.3f * f, 0.09f * sin(PI * (0.05f + 0.9f * i / 5f)), alpha(AL, fade)); } m.ribbon(RIBBON, false, 0, 0.5f); }
    }

    // ------------------------------------------------------------------ Withering Touch: a rotting hand reaches out of the murk, claws shut and everything it touches dies
    private void hand(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / 8), grab = smooth((t - 7) / 4), live = 1 - smooth((t - dur + 7) / 7);
        for (int side = -1; side < 2; side += 2) {
            float x = mix(1.9f, len - 0.5f, reach), z = side * mix(1.7f, 0.8f, grab), y = 0.25f - 1.5f * (1 - ease(t / 5)) + 0.1f * side, yaw = PI / 2 - side * 0.35f;
            PaintFigure.rest();
            PaintFigure.bend(1, -0.1f + 0.35f * grab, 0, side * 0.25f * (1 - grab));
            for (int k = 0; k < 4; k++) { float c = -0.1f + 0.75f * grab; PaintFigure.bend(2 + 2 * k, c * 0.8f + 0.1f * sin(t * 0.9f + k + side), (1.5f - k) * -0.3f * (1 - 0.6f * grab), 0); PaintFigure.bend(3 + 2 * k, c + 0.25f, 0, 0); }
            PaintFigure.bend(10, 0.3f * grab, -0.3f + 0.7f * grab, side * 0.4f);
            HAND.draw(m, x, y, z, 0.092f, yaw, -1.2f + 0.3f * grab, -99, 99, 0.1f, white(live));
            for (int i = 0, n = m.some(7, 4); i < n; i++) puff(m, x - 0.35f - 0.22f * i + 0.15f * sin(i * 2.4f + t * 0.2f), y - 1.15f - 0.08f * i + 0.15f * cos(i * 1.9f + t * 0.17f), z + side * 0.06f * i, 0.42f - 0.02f * i, SOOT, i % 2 == 0 ? 0xFF6E5A78 : 0xFF5E7A34, 0.9f * live * ease(t / 3), i + side, t);
            violet(); for (int i = 0; i < 3; i++) { float f = frac(t / 9 + i * 0.381f + side * 0.2f); glob(m, x + 0.3f * cos(i * 2.1f), y + 0.3f - 1.4f * f * f, z + 0.3f * sin(i * 2.4f), 0, -1, 0, 0.11f * (1 - f), 1.4f, t, i, 6, live); }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) {                            // dead leaves and black flecks drifting over the cone
            float f = frac(t / 15 + i * 0.618f), a = i * 2.4f + t * 0.12f, far = f * ease(t / 8), q = 0.3f + 1.3f * far, s = 0.12f * sin(PI * f) * live;
            box(m, mix(1.8f, len + 0.3f, far), -0.1f + sin(a) * q * 0.7f - 0.5f * far, cos(a) * q * 1.2f, s * cos(a * 3), s * 0.3f, s * sin(a * 3), 0, s * 0.18f, 0, -s * sin(a * 3) * 0.7f, s * 0.2f, s * cos(a * 3) * 0.7f, i % 3 == 0 ? SOOT : 0xFF2A1A06, i % 3 == 0 ? 0xFF4A3A50 : i % 3 == 1 ? 0xFF8A6A2A : 0xFF7A7A64, 1);
        }
        float h = clamp((t - 9) / (dur - 9));
        if (t < 9) return;
        for (int c = 0; c < 4; c++) { float fade = 1 - smooth(h * 1.7f - 0.6f), e = smooth(h * 4 - 0.1f * c); if (fade <= 0) break; for (int i = 0; i < 6; i++) { float f = i / 5f * e; m.point(len - 0.3f, 0.75f - 1.7f * f, -0.75f + 0.42f * c + 0.5f * f, 0.115f * sin(PI * (0.05f + 0.9f * i / 5f)), alpha(0xFF12061A, fade)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) puff(m, len + way(i, n, 0) * (0.4f + 0.6f * h), -0.6f + way(i, n, 1) * 0.5f + 1.5f * h, way(i, n, 2) * (0.5f + 0.8f * h), 0.45f + 0.45f * h, SOOT, i % 2 == 0 ? 0xFF7A6488 : 0xFF6A8840, 0.85f * smooth(h * 6) * live, i, t);
        skull(m, len, 0.75f + 1.0f * h, 0, 0.36f * smooth(h * 4) * (1 - smooth(h * 2 - 1.2f)), PI, 0xFF1A0E22, 0xFF8A7A90, AL, live);
    }

    // ------------------------------------------------------------------ Miasma Mantle: a ragged collar of poison on your shoulders, little fume skulls on guard
    private void mantle(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 8), live = 1 - smooth((t - dur + 10) / 10), k = on * live;
        if (k < 0.02f) return;
        int n = m.some(16, 9);
        dye(SOOT, 0xFF7A2E8A, GLOSS);                                                // the collar
        for (int i = 0; i < 25; i++) { float a = i * TAU / 24; X[i] = cos(a) * 0.46f; Z[i] = sin(a) * 0.46f; Y[i] = 1.30f + 0.04f * sin(a * 3 + t * 0.2f); W[i] = (0.10f + 0.03f * sin(a * 7 - t * 0.3f)) * k; }
        rope(m, 25, 6, 1);
        for (int i = 0; i < n; i++) {                                                // its tatters, hanging and swaying
            float a = i * TAU / n + 0.05f * sin(t * 0.13f), sway = 0.07f * sin(t * 0.24f + i * 1.9f), c = cos(a), d = sin(a), long_ = (0.72f + 0.38f * rnd(i, 1)) * k;
            point3(m, c * 0.44f, 1.31f, d * 0.44f, c * (0.34f + sway) * long_, -long_, d * (0.34f + sway) * long_, 0.15f, 0.12f, 0.3f, 0.28f, 4, PI / 2, i % 3 == 0 ? GD : DARK, i % 3 == 0 ? 0xFF5E8E22 : 0xFF86368E, 1);
            if (i % 3 == 0) { float f = frac(t / 17 + rnd(i, 4)); green(); glob(m, c * 0.82f, 0.55f - 0.55f * f * f, d * 0.82f, 0, -1, 0, 0.055f * k * (1 - 0.5f * f), 1.4f, t, i, 6, 1); }
        }
        for (int i = 0, c = m.some(9, 6); i < c; i++) {                              // the high spikes of the collar
            float a = i * TAU / c + 0.2f, cs = cos(a), d = sin(a), flare = (0.9f + 0.2f * sin(t * 0.2f + i * 2)) * k;
            point3(m, cs * 0.4f, 1.22f, d * 0.4f, cs * 0.62f * flare, 0.07f * flare, d * 0.62f * flare, 0.14f * k, 0.08f * k, 0.3f, 0.45f, 4, a, SOOT, i % 2 == 0 ? 0xFFA046B0 : 0xFF74B02A, 1);
        }
        for (int i = 0; i < 3; i++) {                                                // three little skulls circle and snap outward
            float a = t * 0.11f + i * TAU / 3, snap = Math.max(0, sin(t * 0.16f + i * 2.1f) - 0.72f) * 2.4f, q = r * (1.15f + 0.55f * snap), y = 0.78f + 0.22f * sin(t * 0.14f + i * 2);
            float x = cos(a) * q, z = sin(a) * q;
            skull(m, x, y, z, 0.30f * k, a + PI / 2, 0xFF22082E, 0xFF9A48B0, AL, 1);
            violet(); run(m, cos(a - 0.9f) * q, y - 0.15f, sin(a - 0.9f) * q, cos(a - 0.16f) * q, y, sin(a - 0.16f) * q, 0, 0.01f, 0.11f * k, t, i, 5, 1);
        }
        violet(); pool(m, 0, 0.01f, 0, 0.7f * r * k, t, 1, 0.9f);
        for (int i = 0, c = m.some(10, 6); i < c; i++) {                             // thorns of fume pricking up round the feet
            float a = i * TAU / c - t * 0.02f, f = Math.max(0, sin(t * 0.19f + i * 2.7f)), q = r * 1.05f;
            point3(m, cos(a) * q, 0, sin(a) * q, cos(a) * 0.35f * f, (0.12f + 0.55f * f) * k, sin(a) * 0.35f * f, 0.09f * k, 0.06f * k, 0.25f, 1, 4, a, SOOT, i % 2 == 0 ? 0xFF9A3EA8 : 0xFF6EA824, 1);
        }
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float f = frac(t / 26 + i * 0.381f), a = i * 2.4f + 0.03f * t; puff(m, cos(a) * r * 0.85f, 0.1f + 1.3f * f, sin(a) * r * 0.85f, 0.2f + 0.24f * f, i % 3 == 0 ? FUME0 : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.6f * k * sin(PI * f), i, t); }
    }

    // ------------------------------------------------------------------ Antidote Draught: a great flask pops its cork overhead and the clean cure sprays over your side
    private void draught(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6), live = 1 - smooth((t - dur + 8) / 8), pop = clamp((t - 7) / 10), y = 1.95f + 0.3f * up + 0.08f * sin(t * 0.3f), s = 0.062f * (0.35f + 0.65f * up);
        PaintFigure.rest();
        if (pop > 0) PaintFigure.bend(1, 0, 0, pop * 2.5f);                        // the cork spins off its own middle
        BOTTLE.draw(m, 0, y, 0, s, -PI / 2 + 0.55f, 0.05f * sin(t * 0.25f), -99, 18.4f * s, 0.05f, white(live));
        if (pop < 1) BOTTLE.part(m, 1, 0.8f * pop, y + 1.2f * sin(PI * pop * 0.7f), 0.5f * pop, s);
        float neck = y + 19 * s;
        dye(MD, ML, MG);
        if (t > 7) {
            float f = ease((t - 7) / 11);
            run(m, 0, neck - 0.2f, 0, 0, neck + 0.7f * f, 0, 0, 0.14f * live, 0.24f * live, t, 1, 7, 1);
            for (int i = 0, n = m.some(6, 5); i < n; i++) {                        // the arcs of it, out and down to the ground
                float a = i * TAU / n + 0.45f, q = r * 0.55f * f, ex = cos(a) * q, ez = sin(a) * q;
                dye(MD, ML, MG);
                for (int j = 0; j < 4; j++) {                                        // a string of drops along each arc, two flights of it
                    float g = clamp((t - 7 - 1.6f * j - (i % 2)) / 10); if (g <= 0) continue; if (g >= 1) g = frac((t - 17 - 1.6f * j) / 10); if (t > dur - 12) continue;
                    float q2 = r * 0.55f * g;
                    glob(m, cos(a) * q2, mix(neck + 0.6f, 0.05f, g * g) + 1.2f * g * (1 - g), sin(a) * q2, cos(a), 0.7f - 2.2f * g, sin(a), (0.22f - 0.025f * j) * live, 1.3f, t, i + j, 5, 1);
                }
                if (f > 0.9f) { float h = clamp((t - 17) / 14); if (i % 2 == 0) crown(m, ex, 0.0f, ez, 0, 1, 0, 0.8f, 0.7f, h, 4, i, live); }
            }
        }
        float wave = clamp((t - 10) / 22);
        dye(MD, ML, MG);
        if (wave > 0 && wave < 1) { int n = 39; float rr = r * ease(wave); for (int i = 0; i < n; i++) { float a = i * TAU / (n - 1); X[i] = cos(a) * rr; Z[i] = sin(a) * rr; Y[i] = 0.05f; W[i] = (0.22f * (1 - wave) + 0.03f) * (1 + 0.3f * sin(a * 9 - t)) * live; } rope(m, n, 5, 1); }
        m.wave(0, 0.15f, 0, 0, 1, 0, r, clamp((t - 9) / 20), 0xFF8AFFD8);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                           // green crosses of health rise among the friends
            float a = i * TAU / n + 0.1f, q = r * (0.32f + 0.55f * rnd(i, 3)), f = clamp((t - 11 - (i % 4) * 2) / 18); if (f <= 0 || f >= 1) continue;
            float x = cos(a) * q, z = sin(a) * q, yy = 0.4f + 2.0f * f, sz = 0.20f * smooth(f * 5) * (1 - smooth(f * 3 - 2));
            float fx = m.eye(0) - x, fz = m.eye(2) - z, l = Math.max(0.01f, len3(fx, 0, fz)); fx /= l; fz /= l;
            box(m, x, yy, z, fz * sz, 0, -fx * sz, 0, sz * 0.32f, 0, fx * sz * 0.2f, 0, fz * sz * 0.2f, 0xFF2AB86A, 0xFFD8FFE8, 1); box(m, x, yy, z, fz * sz * 0.32f, 0, -fx * sz * 0.32f, 0, sz, 0, fx * sz * 0.2f, 0, fz * sz * 0.2f, 0xFF2AB86A, 0xFFD8FFE8, 1);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.4f, f = clamp((t - 8 - (i % 5) * 2) / 17); if (f <= 0 || f >= 1) continue; float q = r * (0.2f + 0.7f * rnd(i, 7)); violet(); bubble(m, cos(a) * q, 0.2f + 1.7f * f, sin(a) * q, 0.24f * (1 - 0.6f * f), f, i); }       // the poison leaves them and pops
        m.light(0, y + 8 * s, 0, 1.6f, 0xFF5AF0C0, 0.55f * live * up);
    }

    // ------------------------------------------------------------------ Paralytic Sting: a scorpion's claws take the foe by the sides and its tail stabs down from behind (+x = away from the caster)
    private void scorpion(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 4), live = 1 - smooth((t - dur + 7) / 7), strike = smooth((t - 4) / 2.5f), back = smooth((t - 14) / 8), s = 0.135f;
        dye(SOOT, 0xFF6A2A78, GLOSS); crown(m, 1.6f, 0, 2.0f, 0, 1, 0, 1.0f, 1.0f, clamp(t / 10), 5, 2, 1); pool(m, 0.3f, 0.01f, 0.4f, 2.2f * up * live, t, 5, 1);
        float curl = strike - 0.28f * back + 0.04f * sin(t * 0.5f);
        PaintFigure.rest();
        PaintFigure.bend(0, mix(-0.30f, -0.16f, curl), 0, 0); PaintFigure.bend(1, mix(-0.15f, 0.08f, curl), 0, 0); PaintFigure.bend(2, mix(0.0f, 0.26f, curl), 0, 0);
        PaintFigure.bend(3, mix(0.15f, 0.55f, curl), 0, 0); PaintFigure.bend(4, mix(0.3f, 0.82f, curl), 0, 0); PaintFigure.bend(5, mix(0.1f, 0.85f, curl), 0, 0);
        STING.draw(m, 1.5f, -5.0f * (1 - up) - 6.0f * (1 - live), 1.8f, s, -2.45f, 0, 5.0f * (1 - up) + 6.0f * (1 - live), 99, 0.15f, 0xFFFFFFFF);
        for (int k = -1; k < 2; k += 2) {                                             // the claws close on its flanks
            float shut = smooth((t - 3) / 3);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, k * (-0.25f + 0.62f * shut)); PaintFigure.bend(1, 0, 0, k * 0.15f * shut); PaintFigure.bend(2, 0, 0, -0.42f * (1 - shut) + 0.04f * sin(t * 2)); PaintFigure.bend(3, 0, 0, 0.42f * (1 - shut) - 0.04f * sin(t * 2));
            CLAW.draw(m, 0.1f, -2.8f * (1 - up) - 3.4f * (1 - live), k * 1.8f, 0.078f, -PI / 2, 0, 2.8f * (1 - up) + 3.4f * (1 - live), 99, 0.1f, 0xFFFFFFFF);
        }
        float h = clamp((t - 6) / (dur - 6));
        if (t < 6) return;
        green(); drops(m, 0, 2.1f, 0, 2.2f, 0.18f, clamp((t - 6) / 16), 12, 6, 0);
        for (int i = 0; i < 3; i++) {                                                 // rings of numbness that hold it
            float y = 0.45f + 0.55f * i, shiver = 0.04f * sin(t * 3.1f + i * 2), q = 0.95f + shiver + 0.5f * (1 - ease((t - 6 - i * 1.5f) / 5));
            if (t < 6 + i * 1.5f) continue;
            for (int k = 0; k <= 16; k++) { float a = k * TAU / 16 + t * (i == 1 ? -0.25f : 0.25f), zig = k % 2 == 0 ? 0.11f : -0.11f; m.point(cos(a) * q, y + zig * (0.6f + 0.4f * sin(t * 2.2f + k)), sin(a) * q, 0.085f, alpha(k % 4 == 0 ? GG : 0xFFD8F000, live)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 3; i++) { if (((int) (t / 2) + i) % 3 != 0) continue; float a = i * 2.2f + (int) (t / 2); arc(m, cos(a) * 0.9f, 0.2f, sin(a) * 0.9f, cos(a + 2) * 0.6f, 1.9f, sin(a + 2) * 0.6f, 6, 0.5f, 0.035f, (int) t / 2 + i, 1, live, 0xFF4A6A00, 0xFFC8F000, 0xFFFFFFE0); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) puff(m, cos(i * 2.4f) * 0.9f, 0.2f + 0.9f * h, sin(i * 2.4f) * 0.9f, 0.38f + 0.3f * h, FUME0, FUME1, 0.6f * live * sin(PI * clamp(h * 1.2f)), i, t);
        m.light(0, 1.8f, 0, 1.1f, 0xFFC8F020, 0.8f * (1 - smooth((t - 7) / 6)));
    }

    // ------------------------------------------------------------------ Poison Fog Bomb: a black flask drops out of the air and bursts into a blinding mushroom of fog
    private void fogBomb(MagicMesh m, float t, float dur, float r) {
        float boom = 8, live = 1 - smooth((t - dur + 14) / 14);
        if (t < boom) {
            float f = t / boom, y = 0.55f + 4.6f * (1 - f * f), x = -1.6f * (1 - f);
            PaintFigure.rest(); BOMB.draw(m, x, y, 0, 0.095f, -PI / 2 + t * 0.5f, t * 0.25f, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int i = 0; i < 4; i++) puff(m, x - 0.25f * i, y + 0.8f + 0.5f * i, 0, 0.35f - 0.05f * i, SOOT, SMOKE1, 0.8f, i, t);
            m.light(x + 0.1f, y + 1.05f, 0, 0.6f, 0xFFFFD040, 1);
            hoop(m, 0, 0.05f, 0, 0, 1, 0, r * (1.0f - 0.5f * f), 0.09f, 0.03f, t * 0.1f, 24, DARK, EYE, smooth(f * 3));
            return;
        }
        float a = t - boom, e = clamp(a / (dur - boom)), grow = ease(a / 9);
        dye(SOOT, WINE, GLOSS);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = i * 2.4f, f = clamp(a / 12); if (f >= 1) break; float d = r * 1.05f * ease(f) * (0.6f + 0.4f * rnd(i, 2)); box(m, cos(g) * d, 0.3f + (2.8f + 2 * rnd(i, 4)) * f - 3.2f * f * f, sin(g) * d, 0.09f * cos(a + i), 0.05f * sin(a), 0.09f * sin(a + i), 0, 0.07f, 0, -0.09f * sin(a + i), 0, 0.09f * cos(a + i), 0xFF141018, 0xFF5A5068, 1); }
        m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.1f, clamp(a / 11), 0xFFD8A0FF);
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float g = i * TAU / n + 0.3f, f = ease(a / 7), go = 1 - smooth((a - 8) / 14); if (go <= 0) break; float q = r * 1.05f * f, rise = i % 2 == 0 ? 0.55f : 0.2f; point3(m, cos(g) * q * 0.35f, 0.2f, sin(g) * q * 0.35f, cos(g) * q * 0.75f, q * rise, sin(g) * q * 0.75f, 0.30f * go, 0.25f * go, 0.3f, 1, 4, g, SOOT, i % 3 == 0 ? 0xFF8CC832 : 0xFFB44CC8, 1); }
        violet(); pool(m, 0, 0.01f, 0, 0.8f * r * ease(a / 7) * live, t, 3, 1);
        m.light(0, 1.2f, 0, 3.0f * grow, 0xFFD060FF, 0.9f * (1 - smooth(a / 7)));
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                              // the stem
            float f = i / (float) (n - 1), y = 0.4f + 2.9f * f * grow, w = 0.35f * sin(i * 2.4f + t * 0.1f);
            puff(m, w * cos(i), y + 0.5f * e, w * sin(i), 0.95f - 0.25f * f, SOOT, i % 3 == 0 ? FUME1 : 0xFF8A5A9C, 0.95f * live * smooth(a / 2), i, t);
        }
        for (int i = 0, n = m.some(17, 10); i < n; i++) {                            // the cap, rolling outward
            float g = i * 2.39996f, q = (i < n / 3 ? 0.9f : 2.3f) * grow * (1 + 0.25f * e), y = 3.2f * grow + 0.7f * e + (i < n / 3 ? 0.8f : 0) + 0.3f * sin(i * 3f + t * 0.12f);
            puff(m, cos(g) * q, y, sin(g) * q, 0.7f + 0.75f * grow, i % 4 == 0 ? FUME0 : SMOKE0, i % 4 == 0 ? FUME1 : SMOKE1, 0.9f * live * smooth(a / 2), i + 20, t);
        }
        for (int i = 0, n = m.some(16, 10); i < n; i++) {                            // the skirt that rolls to the edge and blinds
            float g = i * TAU / n + t * 0.008f, q = r * (0.83f + 0.07f * sin(i * 5f)) * ease(a / 8);
            puff(m, cos(g) * q, 0.6f + 0.25f * sin(t * 0.1f + i * 2), sin(g) * q, 0.6f + 0.55f * grow, i % 3 == 0 ? FUME0 : i % 3 == 1 ? SOOT : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.85f * live * smooth(a / 3), i + 50, t);
        }
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + t * 0.05f, f = smooth((a - 4 - i * 2) / 7); skull(m, cos(g) * r * 0.95f, 2.0f + 0.5f * sin(t * 0.14f + i * 2) + 0.6f * e, sin(g) * r * 0.95f, 0.6f * f * live, g, 0xFF160A20, 0xFF9A8AA8, EYE, 1); }
    }

    // ------------------------------------------------------------------ Venom Rain: a low block cloud of poison and fat drops falling from it
    private void rain(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 9), live = 1 - smooth((t - dur + 9) / 9), H = 5.0f;
        for (int i = 0, n = m.some(19, 12); i < n; i++) {                            // the cloud, built as the sky's clouds are, in blocks
            float a = i * 2.39996f, q = i == 0 ? 0 : r * 0.93f * (float) Math.sqrt(i / (float) n), x = cos(a) * q + 0.15f * sin(t * 0.05f + i), z = sin(a) * q + 0.15f * cos(t * 0.04f + i * 2), hy = 0.22f + 0.2f * rnd(i, 3) + (i < 6 ? 0.22f : 0), w = (0.85f + 0.55f * rnd(i, 1)) * up, d = (0.75f + 0.55f * rnd(i, 2)) * up;
            boolean g = i % 4 == 1;
            box(m, x, H + 0.35f * rnd(i, 5) + (i < 6 ? 0.3f : 0), z, w, 0, 0, 0, hy * up, 0, 0, 0, d, g ? 0xFF22400C : 0xFF1E0A2C, g ? 0xFF86BA38 : i % 4 == 2 ? 0xFF6A2C7C : 0xFF9A4CAC, live);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + t * 0.006f, q = r * (0.72f + 0.2f * rnd(i, 9)); puff(m, cos(a) * q, H + 0.25f + 0.2f * sin(i * 3f), sin(a) * q, 0.95f, SOOT, i % 3 == 0 ? FUME1 : SMOKE1, 0.85f * up * live, i + 30, t); }
        for (int i = 0, n = m.some(62, 24); i < n; i++) {                            // the rain
            float rate = 7.5f + 2.5f * rnd(i, 4), f = (t - 4) / rate + rnd(i, 1), fr = frac(f); if (t < 4 + rate * (1 - rnd(i, 1)) * 0.3f) continue;
            int cycle = (int) Math.floor(f);
            float a = rnd(i, 2 + cycle) * TAU, q = r * (float) Math.sqrt(rnd(i, 7 + cycle)), x = cos(a) * q, z = sin(a) * q;
            boolean g = i % 3 == 0;
            if (fr < 0.82f) {
                float y = mix(H - 0.1f, 0.25f, fr / 0.82f);
                point3(m, x, y, z, 0, Math.min(1.0f, H - y), 0, 0.11f * live, 0.02f, 0.16f, 1, 4, 0.4f, g ? GD : DARK, g ? GG : 0xFFE08AF0, 1);
            } else if (i % 2 == 0) {
                float h = (fr - 0.82f) / 0.18f;
                for (int k = 0; k < 4; k++) { float b = k * TAU / 4 + i; point3(m, x + cos(b) * 0.25f * h, 0.02f, z + sin(b) * 0.25f * h, cos(b) * 0.3f, 0.45f * (1 - h) * live, sin(b) * 0.3f, 0.06f * (1 - h), 0.04f, 0.3f, 1, 3, 0, g ? GD : DARK, g ? GL : WINE, 1); }
            }
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.39996f + 1, q = i == 0 ? 0 : r * 0.82f * (float) Math.sqrt(i / (float) n); if (i % 2 == 0) violet(); else green(); pool(m, cos(a) * q, 0.01f + 0.004f * i, sin(a) * q, (0.7f + 0.7f * rnd(i, 8)) * ease((t - 8 - i) / 20) * live, t, i, 1); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.1f, q = r * (0.25f + 0.65f * rnd(i, 3)); violet(); bubble(m, cos(a) * q, 0.08f, sin(a) * q, 0.3f * live * ease((t - 15) / 10), frac(t / 16 + rnd(i, 6)), i); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + t * 0.01f; puff(m, cos(a) * r * 0.94f, 0.3f, sin(a) * r * 0.94f, 0.55f, i % 2 == 0 ? SMOKE0 : FUME0, i % 2 == 0 ? SMOKE1 : FUME1, 0.6f * up * live, i, t); }
        hoop(m, 0, 0.04f, 0, 0, 1, 0, r * ease(t / 8), 0.08f, 0.03f, 0, 28, DARK, 0xFFB050C0, live);
        if (frac(t / 20) < 0.3f) { int c = (int) (t / 20); float a = c * 2.6f; arc(m, cos(a) * r * 0.4f, H, sin(a) * r * 0.4f, cos(a + 1) * r * 0.6f, 0.2f, sin(a + 1) * r * 0.6f, 8, 1.2f, 0.05f, c * 3 + (int) (t / 2), 1, live * (1 - frac(t / 20) / 0.3f), 0xFF2A0848, 0xFFB060E8, 0xFFE8FFC0); }
    }

    // ------------------------------------------------------------------ Pestilence Stream: the plague doctor's beaked mask at your side pours a river of sickness and flies
    private void plague(MagicMesh m, float t, float dur, float len) {
        float up = ease(t / 4), live = 1 - smooth((t - dur + 8) / 8), front = ease((t - 2) / 7), mx = 1.8f, mz = 2.0f, my = 0.05f + 0.06f * sin(t * 0.5f), s = 0.08f * (0.5f + 0.5f * up), yaw = PI - 0.32f;
        PaintFigure.rest(); MASK.draw(m, mx, my, mz, s, yaw, 0.08f, -99, 99, 0.1f, white(Math.min(up, live)));
        for (int i = 0, n = m.some(6, 3); i < n; i++) puff(m, mx - 0.45f - 0.14f * i, my - 0.5f + 0.3f * sin(i * 2.4f + t * 0.2f), mz + 0.35f * cos(i * 1.7f), 0.36f, SOOT, FUME1, 0.75f * up * live, i, t);
        float bx = mx + sin(yaw) * 17 * s, bz = mz + cos(yaw) * 17 * s, by = my - 11 * s, lane = 0.45f;
        if (t < 2) return;
        float far = mix(bx + 0.5f, len, front), thin = 1 - 0.6f * smooth((t - dur + 10) / 10);
        for (int strand = 0; strand < 3; strand++) {                                  // three ropes of it braided together
            if (strand == 0) dye(0xFF081004, 0xFF3E5A10, 0xFFC8F080); else if (strand == 1) green(); else violet();
            for (int i = 0; i < 26; i++) {
                float f = i / 25f, x = mix(bx, far, f), along = clamp((x - bx) / 3.5f), q = strand == 0 ? 0 : (0.25f + 0.55f * along), a = x * 1.5f - t * 1.1f + strand * PI;
                X[i] = x; Y[i] = mix(by, -0.45f, smooth(along)) + sin(a) * q * 0.8f + 0.10f * sin(x * 2.3f - t); Z[i] = mix(bz, lane, smooth(along)) + cos(a) * q;
                W[i] = (strand == 0 ? 0.12f + 0.30f * along + 0.14f * sin(x * 3 - t * 1.4f) : 0.04f + 0.07f * along) * thin * (i == 25 ? 0.3f : 1);
            }
            rope(m, 26, strand == 0 ? 9 : 5, live);
        }
        for (int i = 0, n = m.some(40, 18); i < n; i++) {                             // its foul breath, as wide as what it hurts
            float f = frac(t / 12 + i * 0.618f), x = mix(bx, far, f), along = clamp((x - bx) / 3.5f), a = i * 2.4f + t * 0.14f, q = 0.35f + 0.85f * along;
            puff(m, x, mix(by, -0.45f, smooth(along)) + sin(a) * q * 0.85f, mix(bz, lane, smooth(along)) + cos(a) * q, 0.32f + 0.85f * along, i % 3 == 0 ? SOOT : i % 3 == 1 ? FUME0 : SMOKE0, i % 3 == 2 ? SMOKE1 : FUME1, 0.88f * live * sin(PI * clamp(0.1f + 0.85f * f)), i, t);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                             // the flies
            float f = frac(t / 19 + i * 0.381f) * front, x = mix(bx, len + 0.8f, f), along = clamp((x - bx) / 3.5f), a = i * 2.4f + t * (0.5f + 0.3f * rnd(i, 1)) * (i % 2 == 0 ? 1 : -1), q = (0.5f + 0.9f * rnd(i, 2)) * (0.4f + 0.7f * along), z = mix(bz, lane, smooth(along)) + cos(a) * q, y = mix(by, -0.3f, smooth(along)) + sin(a * 1.3f) * q * 0.8f, k = 0.12f * live, flap = 0.6f * sin(t * 2.9f + i);
            box(m, x, y, z, k * 1.2f, 0, 0, 0, k * 0.7f, 0, 0, 0, k * 0.7f, 0xFF050802, 0xFF2A3A10, 1);
            for (int w = -1; w < 2; w += 2) { m.point(x, y + k * 0.5f, z, 0.012f, alpha(0xFFE8FFD0, live)); m.point(x - 0.08f, y + k + 0.10f * (0.6f + flap), z + 0.24f * w, 0.085f, alpha(0xFFE8FFD0, 0.65f * live)); m.ribbon(SOFT, false, 0, 0.5f); }
        }
        green(); for (int i = 0; i < 4; i++) { float f = (i + 0.6f) / 4; if (f > front) break; pool(m, mix(3.2f, len, f), -1.48f, 0.3f * sin(i * 2.4f), 0.85f * live, t, i, 1); }
    }

    // ------------------------------------------------------------------ Deluge of Venom: a huge cauldron tips over the field and floods it, a wave running out with every pulse
    private void deluge(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 8), live = 1 - smooth((t - dur + 12) / 12), tip = 1.08f * smooth((t - 3) / 8) * (1 - 0.55f * smooth((t - dur + 14) / 10)), pour = ease((t - 9) / 6) * (1 - smooth((t - dur + 16) / 8));
        float H = 6.2f, s = 0.16f * (0.3f + 0.7f * up), yaw = 0.3f, sy = sin(yaw), cy = cos(yaw);
        // the cauldron turns about its middle: its foot swings behind as it tips; it hangs so that the pour lands in the middle
        float c = cos(tip), d = sin(tip), mid = 13 * s, lipY = H - mid * c + 23 * s * c - 12 * s * d, out = -mid * d + 23 * s * d + 12 * s * c, back = out + 1.2f;
        PaintFigure.rest();
        CAULDRON.draw(m, sy * (-mid * d - back), H + 0.5f * (1 - up) - mid * c, cy * (-mid * d - back), s, yaw, tip, -99, 99, 0.1f, white(live));
        float lx = sy * (out - back), lz = cy * (out - back);
        if (pour > 0) {
            for (int k = 0; k < 2; k++) {
                if (k == 0) green(); else violet();
                for (int i = 0; i < 14; i++) { float f = i / 13f, g = f * pour, a = f * 9 - t * 0.7f + k * PI, q = k == 0 ? 0 : 0.75f + 0.45f * f; X[i] = mix(lx, 0, ease(g)) + cos(a) * q * 0.9f; Z[i] = mix(lz, 0, ease(g)) + sin(a) * q * 0.7f; Y[i] = mix(lipY - 0.1f, 0.15f, g * g * 0.7f + g * 0.3f); W[i] = (k == 0 ? 1.15f + 0.5f * f * f : 0.32f + 0.3f * f) * (0.85f + 0.15f * sin(f * 17 - t * 1.3f)) * Math.min(1, pour * 2); }
                rope(m, 14, k == 0 ? 10 : 6, live);
            }
            for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = frac(t / 13 + i * 0.381f), a = i * 2.4f; if (i % 2 == 0) green(); else violet(); glob(m, mix(lx, 0, f) + cos(a) * (1.4f + 1.1f * f), mix(lipY, 0.3f, f * f), mix(lz, 0, f) + sin(a) * (1.2f + f), 0, -1, 0, 0.20f * (1 - 0.4f * f), 1.0f, t, i, 6, live * pour); }
        }
        float flood = ease((t - 12) / 16);
        violet(); pool(m, 0, 0.02f, 0, r * flood * live, t, 2, 1);
        green(); pool(m, 0.3f, 0.07f, 0.4f, r * 0.55f * ease((t - 16) / 16) * live, t, 6, 1);
        if (t > 13) { float e = frac((t - 13) / 20); if (e < 0.75f) { green(); crown(m, 0, 0.05f, 0, 0, 1, 0, 2.6f, 3.0f, e / 0.75f, 6, 4, live * pour); } }
        for (int w = 0; w < 2; w++) {                                                  // the waves of the flood
            float e = frac((t - 12) / 20 + 0.5f * w); if (t < 12 + 10 * w) continue;
            float rr = mix(1.6f, r * 0.98f, ease(e)), h = 0.50f * sin(PI * clamp(e * 0.85f + 0.1f)) * live;
            if (w == 0) violet(); else green();
            int n = 39; for (int i = 0; i < n; i++) { float a = i * TAU / (n - 1); X[i] = cos(a) * rr * (1 + 0.035f * sin(a * 7 + w)); Z[i] = sin(a) * rr * (1 + 0.035f * sin(a * 7 + w)); Y[i] = h * 0.7f; W[i] = h * (1 + 0.35f * sin(a * 11 - t * 0.6f)); }
            rope(m, n, 6, 1);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.39996f, q = r * (0.3f + 0.65f * rnd(i, 3)); if (i % 2 == 0) green(); else violet(); bubble(m, cos(a) * q, 0.1f, sin(a) * q, 0.55f * live * flood, frac(t / 17 + rnd(i, 6)), i); }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n - t * 0.012f, f = frac(t / 28 + i * 0.381f), q = r * (i % 2 == 0 ? 0.94f : 0.55f); puff(m, cos(a) * q * flood, 0.5f + 1.2f * f, sin(a) * q * flood, 0.8f + 0.6f * f, i % 3 == 0 ? FUME0 : SMOKE0, i % 3 == 0 ? FUME1 : SMOKE1, 0.55f * live * flood * sin(PI * f), i, t); }
        hoop(m, 0, 0.05f, 0, 0, 1, 0, r * ease(t / 10), 0.12f, 0.06f, t * 0.02f, 34, GD, 0xFF9AE028, live);
        m.light(0, 0.4f, 0, 2.6f, 0xFFA0F020, 0.4f * pour * live);
    }
}
