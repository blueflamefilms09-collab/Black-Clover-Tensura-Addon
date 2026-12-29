src=open('g3.py').read(); pre=src[:src.index("s='\\n'.join(L)")]
exec(pre)
swap('gate','''
    private static void gate(MagicMesh m, float t, float dur, float len, float p) { HqGate.stand(m, 0, 0, 0, false); HqGate.gate(m, 0, -0.1f, 0, t, dur, 1.42f * p, 1.02f * p, HqGate.FINRAL); }''')
swap('wingbeat','''
    /** Where one of the balls of the Wingbeat is on its way from him to the foe: out in a wide loop, then in. 0 along, 1 up, 2 sideways. */
    private static float flight(int k, float f, float len, int what) { float a = TAU * (k + 0.4f * rnd(k, 131)) / 9, w = sin(PI * f), r = (0.9f + 0.9f * rnd(k, 132)) * w + (first ? 1.5f : 0.75f) * (1 - f) * (1 - f), g = a + 3.6f * f * (k % 2 == 0 ? 1 : -1); return what == 0 ? mix(first ? 1.5f : 0.5f, len, f) + 0.5f * w * sin(9 * f + k) : what == 1 ? Math.max(-1.25f, sin(g) * r - 0.35f * f) : cos(g) * r; }
    /** Fallen Angel Wingbeat, the way there: a swarm of blazing green balls with pale hearts shoots out from round him in loops and is on the foe within a tick or two; their long looping trails stay in the air and fade. */
    private static void wingbeat(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 0; k < 9; k++) { float go = clamp((t + 0.5f - 0.35f * rnd(k, 133)) / 2.2f), left = 1 - smooth((t - 1.5f) / 8), b = clamp((t - 2) / 9);
            if (left > 0.03f && go > b) for (int o = 0; o < 2; o++) { int n = 13; for (int i = 0; i <= n; i++) { float f = mix(b, go, i / (float) n); m.point(flight(k, f, len, 0), flight(k, f, len, 1), flight(k, f, len, 2), (o == 0 ? 0.085f : 0.026f) * p * (0.2f + 0.8f * i / n) * (0.4f + 0.6f * left), o == 0 ? alpha(0xFF22D95C, 0.55f * left) : alpha(0xFFD8FFC0, left)); } edge(m); }
            if (go < 1 || t < 3.2f) HqGate.blaze(m, flight(k, go, len, 0), flight(k, go, len, 1), flight(k, go, len, 2), (0.17f + 0.12f * rnd(k, 134)) * p * (go < 1 ? 1 : 1 - clamp((t - 1.8f) / 1.4f)), t, k); }
    }''')
swap('wings','''
    /** Where the foe was, and where it comes out: the balls run together into a whirl with five bent arms of green light round a gate; it takes one turn, then the gate closes on it. From the feet. */
    private static void wings(MagicMesh m, float t, float dur, float p) {
        float H = 0.95f * p, cy = H * 1.02f, in = ease((t + 0.6f) / 2.6f), out = smooth((t - 7) / 9), turn = 0.55f * t * (1 - 0.35f * smooth(t / dur)), a0 = (float) Math.atan2(m.eye(2), m.eye(0)); a0 = Math.round(a0 / (PI / 2)) * PI / 2; HqGate.stand(m, 0, 0, a0, false); HqGate.quick(m, 0, t + 1, dur + 1, H, 0.74f * p, HqGate.FINRAL, false); if (out > 0.98f) return;
        m.facing(0, cy, 0, SEE); for (int k = 0; k < 5; k++) { float a = TAU * k / 5 - turn, big = p * mix(0.35f, 1.55f, in) * (1 - 0.35f * out); for (int o = 0; o < 3; o++) { int n = 10; for (int i = 0; i <= n; i++) { float f = i / (float) n, r = big * mix(0.40f, 1, f), b = a - 1.9f * (1 - f) * (1 - f), w = p * (o == 0 ? 0.26f : o == 1 ? 0.15f : 0.07f) * sin(PI * Math.min(1, 0.12f + 0.95f * f)) * (1 - out) * (1 + 0.25f * rnd(i + 11 * k + (int) (t * 0.7f), 145)), deep = 0.25f * p * sin(b * 2 + k) * (1 - f); m.point(SEE[3] * cos(b) * r + SEE[6] * sin(b) * r + SEE[0] * (deep + 0.02f * o), Math.max(0.05f, cy + SEE[7] * sin(b) * r + SEE[1] * deep), SEE[5] * cos(b) * r + SEE[8] * sin(b) * r + SEE[2] * (deep + 0.02f * o), w, o == 0 ? alpha(0xFF18C850, 0.45f * (1 - out)) : o == 1 ? 0xFF4AF27C : 0xFFF0FFD8); } edge(m); } }
        for (int k = 0, n = m.some(9, 5); k < n; k++) { float q = clamp((t - 0.4f * rnd(k, 146)) / (7 + 4 * rnd(k, 147))); if (q >= 1) continue; float a = TAU * (k + 0.5f * rnd(k, 148)) / n - turn * 1.2f, r = p * mix(1.25f, 0.55f, q * q); HqGate.blaze(m, SEE[3] * cos(a) * r + SEE[6] * sin(a) * r, Math.max(0.12f, cy + SEE[7] * sin(a) * r), SEE[5] * cos(a) * r + SEE[8] * sin(a) * r, p * (0.09f + 0.06f * rnd(k, 149)) * (1 - q * q), t, k); }
    }''')
s='\n'.join(L)
# dead: feathers
for n in ('private static float armZ','private static float armY','/** A point of a wing, swung','private static void wing('):
    pass
s=s.replace('stand(m, 0, cy, 0, m.eye(0) < 0 ? -1 : 1, 0); tip = 1; if (ry < 0.05f) { tip = 0; return; }\n        opening(m, t, end, ry, rz, mix(9, 1.4f, come), mix(0.45f, 0.92f, come), 0.60f);',
 'stand(m, 0, cy, 0, m.eye(0) < 0 ? -1 : 1, 0); tip = 0; if (ry < 0.05f) return;\n        HqGate.stand(m, 0, 0, 0, false); HqGate.wide(ry, rz); HqGate.body(m, 0, 0.02f * p, 0, t, end, 1.22f * p, 0.98f * p, HqGate.FINRAL, 0.5f + 0.5f * come, true);')
L=s.split('\n')
swap('blackout','''
    /** A round curtain of black matter that wells up out of the ground, high as {@code h}, torn to smoke at its top. */
    private static void curtain(MagicMesh m, float x, float g, float r, float h, float lean, float slide, int turns, int c, float left) {
        if (h < 0.05f || left < 0.03f) return; int n = m.some(22, 14); for (int i = 0; i <= n; i++) { float a = TAU * i / n, w = 1 + 0.10f * sin(3 * a + slide * 20); for (int j = 0; j < 3; j++) { float f = j / 2f, R = r * w * (1 + lean * f * f); m.node(x + cos(a) * R, g + h * f * (0.9f + 0.2f * sin(5 * a + slide * 31)), sin(a) * R, turns * i / (float) n + slide, (895 - 125 * f) / 1024, alpha(c, left)); } } m.net(HqGate.OWN, false, 3);
    }
    /** Blackout: a gate of black matter opens flat under all of them and wells up round them; small black gates open and shut on the way; at the other end the same matter stands up and falls off them. */
    private static void blackout(MagicMesh m, float t, float dur, float len, float p) {
        p *= 1.4f; float g = -0.96f, in = ease((t + 1.2f) / 2.6f), sink = 1 - smooth((t - 4) / 5), up = ease((t + 1.5f) / 3), open = first ? smooth((t - 0.2f) / 5.5f) : smooth((t - 4.5f) / 8);   // wide enough for the friends who are taken along
        for (int e = 0; e < 2; e++) { float X = e * len, R = p * (e == 0 ? in * (1 - smooth((t - 9) / 7)) : up * (1 - smooth((t - 16) / 7))), h = p * 1.75f * (e == 0 ? in * sink : up * (1 - open)), left = e == 0 ? 1 - smooth((t - 6) / 4) : 1 - smooth((t - 9) / 5);
            if (R > 0.05f) { HqGate.stand(m, X, 0, 0, true); HqGate.lie(m, g + 0.05f, t + 6, 60, R, HqGate.VALTOS); }
            boolean mine = first && e == 1; for (int k = 0; k < 4; k++) curtain(m, X, g + 0.03f, 0.86f * R * (k % 2 == 0 ? 1.05f : 0.84f) + (mine ? 0.9f * open : 0), h * (k < 2 ? 1 : 0.7f), mix(k < 2 ? -0.45f : -0.2f, 0.7f, e == 0 ? 0 : open), (k % 2 == 0 ? 1 : -1) * t * 0.012f + 0.27f * k, 1 + k % 2, k == 0 ? 0xFF0A0610 : k == 1 ? 0xFF1C1226 : k == 2 ? 0xFF38294C : 0xFF120B1C, left * (mine ? 0.75f : 1)); }
        for (int i = 0; i < 4; i++) { float f = (i + 0.7f * rnd(i, 233) + 0.3f) / 4.3f, a = t - 0.5f - 6 * f, x = mix(1.6f, len - 1.6f, f), z = (i % 2 == 0 ? 1 : -1) * (0.25f + 1.0f * rnd(i, 234)), y = -0.75f + 0.7f * rnd(i, 235), d = clamp(a / 3); if (a <= 0 || a >= 9) continue; HqGate.stand(m, x, z, 0.5f * (rnd(i, 236) - 0.5f), false); HqGate.quick(m, y, a, 9, 0.42f + 0.18f * rnd(i, 237), 0.30f + 0.10f * rnd(i, 238), HqGate.VALTOS, false); if (a < 5) pull(m, x - 1.5f * (1 - d), g + 0.03f, z * 0.4f, x + 1.5f * d, g + 0.03f, z * 0.4f, 0.10f * (1 - a / 5), 0.05f, SOOT, SMUT, 4); }
    }''')
swap('strike','''
    /** Gate Strike: behind the foe a gate tears open, and out of it comes the blow: a long spike of white light in a shell of bent, darkened air, four-sided, sharp; it is through before the gate shuts. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        HqGate.stand(m, 0, 0, 0, false); HqGate.quick(m, -1.12f, t + 0.8f, dur + 0.8f, 1.12f * p, 0.80f * p, HqGate.FINRAL, true);
        float out = ease((t - 0.6f) / 1.4f), back = smooth((t - 5.5f) / 3), L = (len + 2.6f) * out, x0 = mix(-0.1f, L, back * 0.9f), y0 = 0.02f, y1 = -0.10f; if (out < 0.02f || back > 0.97f) return;
        for (int o = 0; o < 3; o++) for (int s = 0; s < 4; s++) { float w = p * (o == 0 ? 0.30f : o == 1 ? 0.19f : 0.09f) * (1 - 0.7f * back), a = PI / 2 * s + 0.35f * t, b = a + PI / 2; for (int i = 0; i <= 5; i++) { float f = i / 5f, r = w * (0.35f + 2.2f * f) * (1 - f * f) * (1 + 0.12f * sin(9 * f - t)), x = mix(x0, L, f), y = mix(y0, y1, f); int c = o == 0 ? alpha(0xFF10182A, 0.55f * (1 - f * 0.5f)) : o == 1 ? alpha(blend(0xFF8FA8CC, 0xFFE4EEFA, f), 0.85f) : WHITE; flat(m, x, y + sin(a) * r, cos(a) * r, c); flat(m, x, y + sin(b) * r, cos(b) * r, c); } m.net(SOFT, false, 2); }
        for (int i = 0; i < 6; i++) { float q = clamp((t - 0.8f) / 5), a = TAU * (i + rnd(i, 541)) / 6, r = p * (0.25f + 0.5f * q); pull(m, L * 0.25f, sin(a) * r, cos(a) * r, L * 0.95f, sin(a) * r * 0.5f, cos(a) * r * 0.5f, 0.030f * (1 - q), 0, 0xFF8FA8CC, WHITE, 3); }
    }''')
swap('stabbed','''
    /** The foe of Gate Strike: the blow goes through and out on the far side; the air behind him breaks open in a small ragged gate, a ring of white smoke runs out from it. */
    private static void stabbed(MagicMesh m, float t, float dur, float p) {
        HqGate.stand(m, 0.45f, 0, 0, false); HqGate.quick(m, -0.55f * p, t + 1.2f, dur + 1.2f, 0.55f * p, 0.42f * p, HqGate.FINRAL, false);
        float q = clamp(t / 9), r = p * mix(0.4f, 1.9f, ease(q)); if (q < 1) for (int o = 0; o < 2; o++) { int n = m.some(24, 14); for (int i = 0; i <= n; i++) { float a = TAU * i / n; for (int j = 0; j < 2; j++) { float R = r + (j == 0 ? 0 : (o == 0 ? 0.55f : 0.22f) * p * (1 - 0.6f * q)), x = 0.3f + 0.35f * j * p * (1 - q); m.node(x, Math.max(-0.93f, sin(a) * R), cos(a) * R, (1 + o) * i / (float) n, (j == 0 ? 895 : 770) / 1024f, alpha(o == 0 ? 0xFFB8C6DA : WHITE, 1 - q)); } } m.net(HqGate.OWN, false, 2); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float b = (t - 0.5f * rnd(i, 555)) / (4 + 4 * rnd(i, 556)); if (b <= 0 || b >= 1) continue; float a = TAU * (i + rnd(i, 557)) / n, d = p * (0.4f + 1.4f * ease(b)); pull(m, 0.4f + 0.8f * ease(b), Math.max(-0.92f, sin(a) * d * 0.8f), cos(a) * d, 0.5f + 1.1f * ease(b), Math.max(-0.92f, sin(a) * (d + 0.4f) * 0.8f), cos(a) * (d + 0.4f), 0.05f * (1 - b), 0, i % 3 == 0 ? 0xFF33466E : 0xFF8FA8CC, WHITE, 2); }
    }''')
swap('swap','''
    /** Gate Swap: at both places a gate is torn open over the one who stands there, swallows them, and gives the other one back; between the two the air is drawn out in long threads. */
    private static void swap(MagicMesh m, float t, float dur, float len, float p) {
        float g = -0.97f; for (int e = 0; e < 2; e++) { boolean mine = e == 1 && first; float X = e == 0 ? 0 : len, go = mine ? smooth(t / 7) : 0; if (mine && t > 8) continue;
            HqGate.stand(m, mine ? X + 1.3f : X, 0, mine ? 0 : e == 0 ? 0.35f : -0.35f, false); if (mine) HqGate.wreath(m, 0.65f, t, (0.9f + 3.4f * go) * p, (0.9f + 4.2f * go) * p, 1 - go); else HqGate.quick(m, g, t + 1.5f, dur + 1.5f, 1.40f * p, 1.05f * p, HqGate.FINRAL, true); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float q = (t - 5 * rnd(i, 412)) / 8; if (q <= 0 || q >= 1) continue; boolean back = i % 2 == 0; float a = TAU * rnd(i, 414), y0 = g + 0.9f + sin(a) * 0.7f, z0 = cos(a) * 0.7f; for (int o = 0; o < 2; o++) { for (int k = 0; k <= 7; k++) { float f = clamp(smooth(q) * 1.35f - 0.35f + 0.35f * k / 7), b = back ? 1 - f : f, w = sin(PI * f); m.point(mix(0.3f, len - 0.3f, b), y0 + 0.5f * w * sin(4 * f + i), z0 * (1 - 0.3f * w) + 0.7f * w * cos(3 * f + 2 * i), (o == 0 ? 0.075f : 0.026f) * sin(PI * k / 7f) * sin(PI * q), o == 0 ? alpha(0xFF33466E, 0.7f) : 0xFFF2F7FF); } edge(m); } }
    }''')
swap('step','''
    /** Rift Step: a gate opens in front of him, he is through, and a second one lets him out ahead; the ground between them is still drawn long. Through his own eyes the rim of the gate rushes past at the edges of the view. */
    private static void step(MagicMesh m, float t, float dur, float len, float p) {
        float g = -0.97f; HqGate.stand(m, 0.55f, 0, 0, false); if (!first) HqGate.quick(m, g, t + 2.5f, 18, 1.30f * p, 0.92f * p, HqGate.FINRAL, true);
        if (first) { for (int k = 0; k < 2; k++) { float q = (t - 2.2f * k) / 6.5f; if (q <= 0 || q >= 1) continue; HqGate.stand(m, len + mix(4.2f, 0.9f, q), 0, 0, false); HqGate.wreath(m, 0.62f, t + 9 * k, (1.2f + 1.6f * q) * p, (1.3f + 2.2f * q) * p, sin(PI * Math.min(1, 0.25f + q))); } }
        else { HqGate.stand(m, len - 0.55f, 0, 0, false); HqGate.quick(m, g, t + 0.8f, 24, 1.30f * p, 0.92f * p, HqGate.FINRAL, true); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float q = (t - 0.5f * i) / 7; if (q <= 0 || q >= 1) continue; float a = PI * (0.05f + 0.9f * rnd(i, 602)), r = 0.55f + 0.6f * rnd(i, 603), x0 = first ? len + 6 - 5 * q : 0.6f + (len - 1.6f) * smooth(q), x1 = first ? x0 + 2.2f : Math.min(len - 0.6f, x0 + 1.6f), k = first ? 1.7f : 1; for (int o = 0; o < 2; o++) pull(m, x0, g + 0.25f + sin(a) * r * 1.5f * k, cos(a) * r * k, x1, g + 0.25f + sin(a) * r * 1.5f * k, cos(a) * r * k, (o == 0 ? 0.060f : 0.022f) * sin(PI * q), 0, o == 0 ? alpha(0xFF33466E, 0.6f) : 0xFFDCE8F6, o == 0 ? alpha(0xFF33466E, 0.6f) : WHITE, 3); }
    }''')
open('HqSpatial.java','w').write('\n'.join(L))
s=open('HqGate.java').read()
i=s.index('    /** The gate as wide open as')
s=s[:i]+'''    static void wide(float high, float broad) { ry = high; rz = broad; }
    /** Only the smoking white rim, for eyes that are just coming out of a gate: {@code high} and {@code broad} are half its size, {@code left} its strength. */
    static void wreath(MagicMesh m, float y, float t, float high, float broad, float left) {
        if (left < 0.03f) return; ry = high; rz = broad; for (int i = 0; i < O.length; i++) O[i] = edge(TAU * i / MOST, t); float s = t * 0.006f; rim(m, -0.02f, y, 0, t, -0.05f, 1.1f, 0, 1, s, DARK, 0.5f * left, 705, 767, false); rim(m, -0.04f, y, 0, t, 0.02f, 1.3f, 0, 1, -s, FINRAL[1], 0.6f * left, 769, 895, false); rim(m, -0.06f, y, 0, t, 0.02f, 0.6f, 0, 2, s, WHITE, left, 769, 895, false); rim(m, -0.08f, y, 0, t, 0.04f, -0.3f, 0, 2, s, WHITE, 0.8f * left, 769, 895, false);
    }
    /** A gate laid flat on the ground at height {@code g}, round, {@code r} wide. */
    static void lie(MagicMesh m, float g, float t, float dur, float r, int[] ink) { SEG = 16; RINGS = 3; ry = rz = r; body(m, g, -r * 1.02f, 0, t, dur - t, r, r, ink, 0.12f, false); SEG = 24; RINGS = 4; }
'''+s[i:]
open('HqGate.java','w').write(s)
