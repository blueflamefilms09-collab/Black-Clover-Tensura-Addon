from fix import edits
s=open('plain.txt').read(); assert s.rstrip().endswith('}')
s=s.rstrip()[:-1]+'''    /** Different Dimension Sphere: the place round the foe is folded up and closed over him; in the closed ball hangs a piece of land upside down, its tree pointing at the ground, and the clods fall up to it. At the end it comes down like a lid and everything snaps flat. */
    private static void sphere(MagicMesh m, float t, float dur, float size) {
        float off = smooth((t - dur + 7) / 6), shut = ease((t + 0.8f) / 5), R = 1.90f * size, cy = 1.15f, close = shut * (1 - off); Dome.glass(m, cy, R, close, 0.7f * (1 - smooth(t / 9)), 1 - smooth((t - dur + 3) / 3), VIOLET, 0x50170F38, PAPER);
        float hang = ease((t - 1.5f) / 5), drop = (float) Math.pow(clamp((t - dur + 7.5f) / 4.5f), 2), y = mix(cy + 1.4f * R, cy + 0.70f * R, hang) * (1 - drop) + 0.35f * drop + 0.05f * sin(0.35f * t), turn = 0.7f + 0.035f * t, W = 0.78f * R * (0.4f + 0.6f * hang) * (1 - smooth((t - dur + 2) / 2)), c = cos(turn), s = sin(turn), tilt = 0.10f * sin(0.21f * t);
        if (W > 0.1f && t > 1.2f) {
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= 4; i++) { float u = i / 2f - 1, v = j / 2f - 1, k = 1 - 0.26f * u * u * v * v, x = W * u * (float) Math.sqrt(1 - 0.42f * v * v) * k, z = W * v * (float) Math.sqrt(1 - 0.42f * u * u) * k; g(i, j, c * x - s * z, y + tilt * x + 0.16f * (u * u + v * v) + 0.12f * (rnd(i + 5 * j, 700) - 0.5f), s * x + c * z); }
            slab(m, 4, 4, -0.42f * hang, 9, 0.12f, 0.12f, 1.0f, 701);
            float tx = c * 0.58f * W, tz = s * 0.58f * W, h = 1.25f * hang * (1 - drop); if (h > 0.2f) { bone(m, -9, tx, y + 0.05f, tz, tx, y - h, tz, c, 0, s, 0.09f, 0.09f, soil(0xFF6B4A2C, 1.1f)); bone(m, -9, tx, y - h * 0.62f, tz, tx, y - h * 1.02f, tz, c, 0, s, 0.40f, 0.40f, bright(ground, 0.86f)); bone(m, -9, tx, y - h * 1.0f, tz, tx, y - h * 1.28f, tz, c, 0, s, 0.22f, 0.22f, bright(ground, 1.02f)); }
            for (int i = 0; i < 9; i++) { float a = TAU * rnd(i, 702), r = W * 0.8f * (float) Math.sqrt(rnd(i, 703)), x = cos(a) * r, z = sin(a) * r; pull(m, x, y, z, x + 0.06f * sin(t * 0.3f + i), y - 0.16f - 0.2f * rnd(i, 704), z, 0.035f, 0, bright(ground, 0.8f), bright(ground, 1.35f), 1); }
        }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float q = (t - 3 - 3 * rnd(i, 705)) / 15; if (q < 0 || off > 0.3f) continue; q = frac(q); float a = TAU * rnd(i, 706) + 0.5f * q, r = R * (0.35f + 0.42f * rnd(i, 707)); clod(m, cos(a) * r, mix(0.05f, y - 0.25f, q * q), sin(a) * r, 0.085f * (0.6f + rnd(i, 708)) * Math.min(1, 6 * (1 - q)), 5 * q, i); }
        for (int k = 0; k < 5; k++) { float a = TAU * (k + 0.35f * rnd(k, 710)) / 5 + 0.4f, ca = cos(a), sa = sin(a), th = (1.45f + 0.35f * rnd(k, 711)) * ease((t + 1 - 0.3f * k) / 2.6f) * (1 - smooth((t - dur + 6 - 0.5f * k) / 2.2f)), L = R * (0.72f + 0.42f * rnd(k, 712)), w = R * 0.44f, x = R * 1.05f, yy = 0.04f;
            for (int j = 0; j <= 3; j++) { float f = j / 3f, an = th + 0.75f * f * th * 0.6f; if (j > 0) { x += cos(an) * L / 3; yy += sin(an) * L / 3; } float ww = w * (1.05f - 0.55f * f * f) * (1 + 0.25f * (rnd(j + 5 * k, 713) - 0.5f)); for (int i = 0; i <= 3; i++) { float v = (i / 1.5f - 1) * ww, X = x - 0.18f * v * v * sin(th); g(i, j, ca * X - sa * v, yy, sa * X + ca * v); } }
            if (t < dur - 1.5f) slab(m, 3, 3, -0.24f * Math.min(1, 0.2f + th), 9, 0.14f, off > 0.2f ? 0.7f : 0.15f, 1.02f, 714 + 5 * k); }
        for (int i = 0; i <= 14; i++) { float a = TAU * i / 14; QX[i] = cos(a) * R * 1.05f; QZ[i] = sin(a) * R * 1.05f; QW[i] = 0.10f + 0.22f * rnd(i % 14, 720); } crack(m, 14, 0, 0.7f, ease((t + 1) / 2) * (1 - 0.88f * off), 721);
        for (int d = -1; d <= 1; d += 2) { m.facing(0, cy, 0, SEE); bent(m, SEE[3] * d * R * 1.03f, 0.3f, SEE[5] * d * R * 1.03f, SEE[3] * d * R * 0.75f, cy + 0.85f * R * shut, SEE[5] * d * R * 0.75f, 0.5f, 0.35f * close); }
        thrown(m, t, -R, 0, R, 0, 0, 1.0f, 0.10f, dur - 7, m.some(12, 6), 722); dust(m, t, -R * 0.7f, 0, R * 0.7f, 0, 0, 0.7f, 9, m.some(8, 4), 724); float hit = t - dur + 3; if (hit > 0) { dust(m, hit + 0.6f, -R * 0.7f, 0, R * 0.7f, 0, 0, 0.95f, 5, m.some(9, 5), 725); for (int k = 0; k < 3; k++) { float a = 1.1f * k + 0.3f; crease(m, -cos(a) * R, 0.06f, -sin(a) * R, cos(a) * R, 0.06f, sin(a) * R, 0.10f * (1 - hit / 3), 0.5f, 726 + k); } }
    }
    private static final int FLAPS = 9;
    /**
     * World's Edge Collapse, the great folds: the outer half of the whole field, in nine pieces of uneven size, stands up round the caster, bends over him in sharp folds and closes above his head.
     * {@code up} = how far they have risen, {@code shut} = how far they are bent in, {@code fall} = how far they have come down over the middle.
     */
    private static void edgeOfWorld(MagicMesh m, float R, float t, float up, float shut, float fall) {
        dusk = 0.55f;
        for (int k = 0; k < FLAPS; k++) {
            float a = TAU * (k + 0.30f * (rnd(k, 740) - 0.5f)) / FLAPS, c = cos(a), s = sin(a), own = smooth(up * 1.5f - 0.5f * rnd(k, 741)), hinge = R * (0.47f + 0.07f * rnd(k, 742)), L = R * (0.52f + 0.20f * rnd(k, 743)), half = 0.349f * (0.98f + 0.16f * rnd(k, 744)), over = mix(shut * (0.8f + 0.35f * rnd(k, 745)), 0, fall), th = mix(own * (1.32f + 0.16f * rnd(k, 746)) + 0.02f * sin(0.7f * t + 2 * k) * own * (1 - shut), 3.10f, fall), x = hinge, y = 0.06f;
            for (int j = 0; j <= 5; j++) { float f = j / 5f, kink = (j % 2 == 0 ? 1 : -1) * 0.20f * own * (1 - fall), an = th + kink + over * 1.75f * f * f; if (j > 0) { x += cos(an) * L / 5; y += sin(an) * L / 5; } float w = (float) Math.tan(half) * mix(hinge * (1 + 0.55f * f * (1 - own)), Math.max(R * 0.05f, Math.abs(x)), Math.max(0.7f * shut * f, fall)) * (1 + 0.14f * (rnd(j + 6 * k, 747) - 0.5f)); for (int i = 0; i <= 4; i++) { float v = (i / 2f - 1) * w, X = x + 0.06f * v * v / Math.max(1, w) * sin(th) + 0.35f * (rnd(i + 5 * j + 30 * k, 748) - 0.5f); g(i, j, c * X - s * v, Math.max(0.06f, y + 0.4f * (rnd(i + 5 * j, 749 + k) - 0.5f) * f), s * X + c * v); } }
            slab(m, 4, 5, -R * 0.058f * Math.min(1, 0.15f + own), 3, 0.09f, 0.12f + 0.8f * fall, k % 2 == 0 ? 1.04f : 0.88f, 750 + 11 * k);
            for (int i = 0; i < 3; i++) { float q = frac(t * 0.045f + rnd(i + 3 * k, 751)), v = (rnd(i + 3 * k, 752) - 0.5f) * hinge * 0.6f; if (own < 0.25f || fall > 0) break; clod(m, c * (hinge - 0.5f - 0.8f * q) - s * v, Math.max(0.2f, L * 0.75f * own * (1 - q * q)), s * (hinge - 0.5f - 0.8f * q) + c * v, 0.22f * (0.5f + rnd(i + 3 * k, 753)) * Math.min(1, 5 * (1 - q)), 7 * q, i + 3 * k); }
        }
        dusk = 0;
    }
    /** Pieces of the sky itself, broken loose above the field: they tip over and come down into the gaps between the folds. */
    private static void ceiling(MagicMesh m, float R, float t, float in, float fall) {
        dusk = 0.7f; for (int k = 0; k < 6; k++) { float own = smooth(in * 1.6f - 0.6f * rnd(k, 760)); if (own < 0.03f || fall > 0.95f) continue; float a = TAU * (k + 0.5f * rnd(k, 761)) / 6 + 0.02f * t * (k % 2 == 0 ? 1 : -1) * 0.5f, r = R * mix(0.52f, 0.16f + 0.14f * rnd(k, 762), own), y = R * mix(1.02f, 0.58f + 0.12f * rnd(k, 763), own) * (1 - fall) + 0.5f * fall, w = R * (0.13f + 0.08f * rnd(k, 764)) * Math.min(1, own * 3), tip = 0.5f + 1.5f * own * rnd(k, 765), c = cos(a), s = sin(a);
            for (int j = 0; j <= 2; j++) for (int i = 0; i <= 3; i++) { float u = (i / 1.5f - 1) * w * (1 + 0.5f * (rnd(i + 4 * j + 12 * k, 766) - 0.5f)), v = (j - 1) * w * (0.8f + 0.5f * rnd(i + 4 * j + 12 * k, 767)), X = r + v * cos(tip); g(i, j, c * X - s * u, Math.max(0.1f, y + v * sin(tip) + 0.25f * w * (j == 1 ? 1 : 0)), s * X + c * u); } slab(m, 3, 2, 0.5f, 0, 0.10f, 0.35f, 0.95f, 768 + 5 * k); }
        dusk = 0;
    }
    /** The wind-up, 170 ticks: creases run out from the feet to the edge, the rim of the field breaks along them and rises piece after piece, the chasm opens behind; at last the folds bend over and only a slit of day is left above. */
    private static void edgeRises(MagicMesh m, float t, float dur, float size) {
        float R = 1.5f * size, run = ease((t + 1) / 24), up = clamp((t - 16) / 88), shut = smooth((t - 92) / 74), tight = smooth((t - 120) / 50);
        for (int k = 0; k < FLAPS; k++) { float a = TAU * (k + 0.5f + 0.2f * (rnd(k, 770) - 0.5f)) / FLAPS, far = R * (0.55f + 0.42f * rnd(k, 771) * (1 - up)) * run, c = cos(a), s = sin(a), w = 0.12f + 0.10f * (1 - smooth(t / 26)) + 0.05f * sin(0.5f * t + 2 * k) * up; crease(m, c * 1.3f, 0.05f, s * 1.3f, c * far, 0.05f, s * far, w, 0.9f, 772 + k); if (t > 14 && k % 2 == 0) { line(c * R * 0.16f, s * R * 0.16f, c * R * 0.52f, s * R * 0.52f, 0.30f, 0.9f, 5, 780 + k); crack(m, 5, 0, 1.0f, smooth((t - 14 - 4 * k) / 20), 781 + k); } }
        for (int h = 0; h < 2; h++) { for (int i = 0; i <= 10; i++) { float a = PI * (h + i / 10f); QX[i] = cos(a) * R * 0.77f; QZ[i] = sin(a) * R * 0.77f; QW[i] = R * 0.215f * (0.9f + 0.25f * rnd((i + 10 * h) % 20, 790)); } crack(m, 10, 0, 9, smooth((t - 18) / 60), 791); }
        if (t > 14) edgeOfWorld(m, R, t, up, shut, 0.0f); if (t > 84) ceiling(m, R, t, clamp((t - 84) / 62), 0);
        for (int k = 0; k < 9; k++) { float beat = t - 18 - 9 * k; if (beat > 0 && beat < 12) { float a = TAU * k / 9, r = R * 0.5f; dust(m, beat, cos(a) * r, sin(a) * r, cos(a + 0.6f) * r, sin(a + 0.6f) * r, 0, 1.7f, 11, 4, 792 + k); } }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float at = 30 + 70 * rnd(i, 800), q = (t - at) / 60; if (q <= 0) continue; float a = TAU * rnd(i, 801) + 0.4f * q, r = R * (0.16f + 0.27f * rnd(i, 802)), y = Math.min(1, q) * R * (0.10f + 0.34f * rnd(i, 803)) + 0.15f * sin(0.2f * t + i); clod(m, cos(a) * r, 0.15f + y, sin(a) * r, (0.13f + 0.20f * rnd(i, 804)) * ease(q * 6), 0.05f * t, i); }   // what hangs over the middle has lost its weight
        if (tight > 0) for (int k = 0; k < 7; k++) { float a = TAU * rnd(k, 805), r = 2.2f + R * 0.25f * rnd(k, 806), q = frac(t * 0.16f + rnd(k, 807)); pull(m, cos(a) * r, R * 0.55f * (1 - q), sin(a) * r, cos(a) * r, R * 0.55f * (1 - q) + 1.6f, sin(a) * r, 0.045f * tight, 0, VIOLET, WHITE, 1); }
    }
    /** One ring of ground thrown up like a rug that is shaken: it runs from the middle to the edge and is slapped flat there. */
    private static void rug(MagicMesh m, float R, float q, float high, int seed) {
        if (q <= 0 || q >= 1) return; float r = mix(2.4f, R * 0.96f, 1 - (1 - q) * (1 - q)), h = high * sin(PI * (0.12f + 0.88f * q)) * (1 - 0.35f * q), wide = R * 0.115f;
        for (int k = 0; k < FLAPS; k++) { float a = TAU * (k + 0.25f * rnd(k, seed)) / FLAPS, own = h * (0.55f + 0.9f * rnd(k, seed + 1)), rr = r * (0.90f + 0.2f * rnd(k, seed + 2)), half = 0.349f * 1.02f; for (int j = 0; j <= 2; j++) for (int i = 0; i <= 3; i++) { float b = a + (i / 1.5f - 1) * half, x = rr + (j - 0.9f) * wide * (0.9f + 0.3f * rnd(i + 4 * k, seed + 3)); g(i, j, cos(b) * x, 0.05f + (j == 1 ? own * (0.8f + 0.4f * rnd(i + 4 * k, seed + 4)) : 0), sin(b) * x); } slab(m, 3, 2, -0.42f, 9, 0.05f, 0.45f * (1 - q), k % 2 == 0 ? 1.05f : 0.9f, seed + 5 + 3 * k); }
    }
    /** The release: the closed folds come down over the middle in two ticks; three times the field is shaken out from under them (the three beats of the damage), then it lies flat with its creases and its turned clods, and these close. */
    private static void collapse(MagicMesh m, float t, float dur, float R) {
        float fall = clamp((t + 0.3f) / 2.2f); fall *= fall; float heal = smooth((t - 38) / 20);
        if (t < 3.4f) edgeOfWorld(m, R, 170 + t, 1, 1, fall); if (t < 2) ceiling(m, R, 170 + t, 1, fall);
        for (int w = 0; w < 3; w++) { rug(m, R, (t - (w == 0 ? 2 : 10 * w)) / 13, 3.6f - 0.9f * w, 820 + 30 * w); float b = t - (w == 0 ? 2 : 10 * w); if (b > 0 && b < 12) for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + w, r = 2 + R * 0.75f * ease(b / 11); dust(m, b, cos(a) * r, sin(a) * r, cos(a + 0.8f) * r, sin(a + 0.8f) * r, 0, 1.6f, 11, m.some(3, 2), 830 + 7 * w + k); } }
        if (t > 1.6f) {
            for (int d = 0; d < 4; d++) { float a = d * PI / 2 + 0.6f, b = a + PI / 2; thrown(m, t - 1.6f, cos(a) * R * 0.25f, sin(a) * R * 0.25f, cos(b) * R * 0.45f, sin(b) * R * 0.45f, 0, 4.2f, 0.34f, 38, m.some(11, 5), 840 + 9 * d); }
            for (int k = 0; k < FLAPS; k++) { float a = TAU * (k + 0.5f + 0.2f * (rnd(k, 770) - 0.5f)) / FLAPS, c = cos(a), s = sin(a), far = R * (0.72f + 0.25f * rnd(k, 771)); crease(m, c * 1.3f, 0.06f, s * 1.3f, c * far, 0.06f, s * far, 0.30f * (1 - smooth((t - 3) / 7)) + 0.03f * (1 - heal), 0.9f, 772 + k); if (k % 2 == 0) { line(c * R * 0.12f, s * R * 0.12f, c * far, s * far, 0.42f, 1.1f, 6, 780 + k); crack(m, 6, 0, 1.1f, 1 - heal, 781 + k); } }
            for (int h = 0; h < 2; h++) { for (int i = 0; i <= 10; i++) { float a = PI * (h + i / 10f), w = R * (0.50f + 0.05f * rnd((i + 10 * h) % 20, 742)); QX[i] = cos(a) * w; QZ[i] = sin(a) * w; QW[i] = 0.75f * (0.5f + rnd((i + 10 * h) % 20, 790)); } crack(m, 10, 0, 1.6f, (1 - 0.6f * smooth((t - 2) / 9)) * (1 - heal), 791); }
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = (t - 1.4f - 0.8f * rnd(i, 850)) / 6; if (q <= 0 || q >= 1) continue; float a = TAU * (i + rnd(i, 851)) / n, r = 2.4f + R * 0.6f * ease(q), y = 0.5f + 3.5f * rnd(i, 852) * ease(q); pull(m, cos(a) * r, y, sin(a) * r, cos(a) * (r + 3 * (1 - q)), y + 1.2f * (1 - q), sin(a) * (r + 3 * (1 - q)), 0.13f * (1 - q), 0, i % 3 == 0 ? PAPER : INK, i % 3 == 0 ? WHITE : NIGHT, 2); }
    }
}
'''
open('plain.txt','w').write(s)
edits('plain.txt',[
 ("private static float gcx, gcy, gcz;","private static float gcx, gcy, gcz, dusk;                                    // dusk = how much darker the torn rim of a piece of sky is"),
 ("bright(blend(sky, deep(sky), (j - land + 0.6f) / nv), 0.40f + 0.60f * light)","bright(blend(blend(sky, deep(sky), (j - land + 0.6f) / nv), NIGHT, 0.30f * dusk), 0.40f + 0.60f * light)"),
 ("u = 14 * (i + q % 2) + 40 * rnd(seed, 3), v = 14 * (j + q / 2) + 30 * rnd(seed, 4); px(","u = 14 * (i + q % 2) + 40 * rnd(seed, 3), v = 14 * (j + q / 2) + 30 * rnd(seed, 4); boolean rag = face && !soil && dusk > 0 && (i + q % 2 == 0 || i + q % 2 == nu || j + q / 2 == nv); px("),
 ("u, v, face ? bright(col, q > 1 ? 1.05f : 0.94f) : col); }","u, v, rag ? blend(col, INK, dusk) : face ? bright(col, q > 1 ? 1.05f : 0.94f) : col); }"),
 ("bright(blend(deep(sky), NIGHT, 0.18f + 0.26f * s), light)","bright(blend(deep(sky), dusk > 0 ? INK : NIGHT, Math.min(1, 0.18f + 0.26f * s + 0.5f * dusk)), light)"),
 # gate strike: dark torn rims, the blade comes past the foe's side
 ("float yaw = 0.10f + 0.62f * open; for (int part","float yaw = 0.10f + 0.62f * open; dusk = 1; for (int part"),
 ("541 + 3 * part + 7 * d); } }","541 + 3 * part + 7 * d); } dusk = 0; }"),
 ("blade(m, -0.5f, -0.42f, -0.42f, L, -0.42f + 1.15f * out, -0.42f + 1.75f * out, 0.25f * p, t);","blade(m, -0.5f, -0.25f, -0.50f * p, L, -0.25f + 0.55f * out, -0.50f * p - 0.95f * out, 0.27f * p, t);"),
])
p=open('patch22.py').read()
p=p.replace("open('HqSpatial.java','w')","""r('"unopening_red_room", "crevice_men"}','"unopening_red_room", "crevice_men", "different_dimension_sphere", "ultimate_spatial"}')
r('case 17 -> redRoom(m, t, dur, r);','case 17 -> redRoom(m, t, dur, r); case 19 -> sphere(m, t, dur, r); case 20 -> edgeRises(m, t, dur, r);')
r('case 16 -> punched(m, t, dur, p);','case 16 -> punched(m, t, dur, p); case 20 -> collapse(m, t, dur, p);')
open('HqSpatial.java','w')""")
open('patch22.py','w').write(p)
S="const"
edits('SpaceFilm.java',[
 ('            default -> throw new IllegalArgumentException(p);','''            case "different_dimension_sphere" -> new Scene("Different Dimension Sphere", PLAIN, 68, 6, false, new float[][]{STAND, {.01f, .02f, 0, .1f, 0, .80f, .05f, .40f, .1f, -.95f, -.25f, .08f, .18f, -.10f, -.18f, 0, 0}, {2.5f, .05f, .05f, -.15f, 0, .95f, .10f, -.02f, .1f, -.95f, -.25f, .16f, .20f, -.16f, -.18f, 0, 0}, {12, .03f, .02f, -.1f, 0, .85f, .05f, .05f, .1f, -.95f, -.25f, .14f, .20f, -.14f, -.18f, 0, 0}, {50, .03f, .02f, -.1f, 0, .85f, .05f, .05f, .1f, -.95f, -.25f, .14f, .20f, -.14f, -.18f, 0, 0}, {55, .06f, .06f, .1f, .1f, .70f, -.55f, .10f, .1f, -.95f, -.25f, .16f, .20f, -.16f, -.18f, 0, 0}, at(64, STAND)},
                STILL, new Ev[]{new Ev("zone", 0, 8.5f, 0, .5f, false, false, 1, 1.5f, 60, 0)}, new float[][]{{57, .4f}}, new float[]{}, foes(8.5f, .5f, 999));
            case "ultimate_spatial" -> new Scene("World's Edge Collapse", PLAIN, 232, 7, false, new float[][]{STAND, {6, .06f, .10f, 0, .2f, .35f, -.90f, .10f, .35f, -.90f, -.10f, .10f, .22f, -.12f, -.22f, 0, 0}, {18, .10f, .06f, 0, .1f, .45f, -.75f, .30f, .45f, -.75f, -.30f, .12f, .26f, -.12f, -.26f, 0, 0}, {95, .04f, -.05f, 0, -.1f, .55f, .30f, .75f, .55f, .30f, -.75f, .12f, .26f, -.12f, -.26f, 0, 0}, {150, .02f, -.12f, 0, -.25f, .30f, .92f, .30f, .30f, .92f, -.30f, .12f, .26f, -.12f, -.26f, 0, 0}, {168, .02f, -.14f, 0, -.25f, .10f, .98f, .12f, .10f, .98f, -.12f, .12f, .26f, -.12f, -.26f, 0, 0}, {171, .22f, .22f, 0, .2f, .55f, -.80f, .20f, .55f, -.80f, -.20f, .16f, .28f, -.16f, -.28f, 0, 0}, {195, .16f, .14f, 0, .1f, .50f, -.80f, .25f, .50f, -.80f, -.25f, .16f, .28f, -.16f, -.28f, 0, 0}, at(226, STAND)},
                STILL, new Ev[]{new Ev("zone", 0, 0, 0, 0, false, false, 1, 12, 170, 0), burst(170, 0, 0, 0, 18, 60)}, new float[][]{{171.5f, 1f}, {180, .5f}, {190, .35f}}, new float[]{}, new float[][]{{7, 1.5f, 999}, {5.5f, -4, 999}, {11, 4, 999}, {-6, 3, 999}, {-4, -7, 999}});
            default -> throw new IllegalArgumentException(p);'''),
 ('        if (!first && page.equals("blackout"))','''        if (!first && page.equals("ultimate_spatial")) { if (near) { set(eye, -5.6f, 3.0f + sy, 2.4f + sx); set(fw, 13, -.35f + 3.2f * sm((t - 60) / 60) * (1 - sm((t - 169) / 3)), -3.2f); } else { set(eye, -27, 17 + sy, 21 + sx); set(fw, 28, -13.5f, -20.5f); } }
        if (first && page.equals("ultimate_spatial")) fw[1] += .42f * sm((t - 100) / 50) * (1 - sm((t - 169.5f) / 2.5f));                          // he looks up as they close over him
        if (!first && page.equals("different_dimension_sphere")) { set(eye, -.4f, 2.7f, 5.6f); set(fw, 8.9f, -.9f, -5.1f); }
        if (!first && page.equals("blackout"))'''),
 ("static float dark(float t) { ","static float dark(float t) { if (page.startsWith(\"ultimate\")) return .27f * sm((t - 90) / 60) * (1 - sm((t - 173) / 5)); "),
 ("static boolean first1;","static boolean first1, near;"),
 ('one(st, f(ts[c]), s[1].equals("1"), null)','{ near = s[1].equals("2"); one(st, f(ts[c]), s[1].equals("1"), null); }') ,
 ('w = words(s[3].replace("%", sc.name)); float','w = words(s[3].replace("%", sc.name)); near = s[1].equals("2"); float'),
])
s=open('SpaceFilm.java').read().replace('{ near = s[1].equals("2"); one(st, f(ts[c]), s[1].equals("1"), null); };','near = s[1].equals("2"); one(st, f(ts[c]), s[1].equals("1"), null);'); open('SpaceFilm.java','w').write(s)
