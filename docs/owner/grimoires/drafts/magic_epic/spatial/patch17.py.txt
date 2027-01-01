s=open('HqSpatial.java').read()
def r(a,b):
    global s
    assert s.count(a)==1,(s.count(a),a[:90]); s=s.replace(a,b)
def block(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]
r("(sly ? 0.42f : 0.20f)","(sly ? 0.42f : torn)")
r("private static float pointed; private static boolean sly;","private static float pointed, torn = 0.20f; private static boolean sly;")
block("    /** A narrow round tunnel through the air,","    /** Archangel Destruction, one of five",'''    private static final float[] ROWY = {0.95f, 0.02f, -0.12f}, ROWZ = {0.10f, -1.15f, 1.10f};
    /**
     * A round tunnel through the air. Only the half of its inner wall that is turned to the eye is drawn, so one looks into it from outside and along it from its mouth:
     * sky above, loam and rock below, dark at the height of the eye, cut in steps on the way down.
     */
    private static void tunnel(MagicMesh m, float b, float x, float far, int k, float r, boolean tail) {
        int rings = m.some(9, 6), n = m.some(12, 9); if (x - b < 0.3f) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, mid = mix(b, x, 0.35f), f0 = 1 - clamp(mid / far); if ((m.eye(1) - ROWY[k] * f0 + sin(a) * r * -0.92f) * sin(a) + (m.eye(2) - ROWZ[k] * f0 - cos(a) * r * 0.92f) * cos(a) > 0) continue;
            float s = sin(a); int c = s > 0.7f ? bright(sky, 0.95f) : s > 0.2f ? bright(deep(sky), 0.62f) : s > -0.3f ? blend(ABYSS, soil(ROCK, 0.6f), 0.35f) : s > -0.8f ? soil(LOAM, 1.15f) : bright(ground, 1.15f);
            for (int j = 0; j < rings; j++) { for (int e = 0; e < 2; e++) { float q = (j + e) / (float) rings, u = b + (x - b) * q * (0.45f + 0.55f * q), f = 1 - clamp(u / far), w = r * (1 + 0.16f * (rnd(j, 370 + k) - 0.5f)) * (tail ? Math.min(1, 0.05f + (u - b) / 2.4f) : 1); for (int o = 0; o < 2; o++) { float g = TAU * (i + o) / n, v = w * (1 + 0.10f * (rnd(i + o == n ? 0 : i + o, 371 + k) - 0.5f)); flat(m, u, ROWY[k] * f + sin(g) * v, ROWZ[k] * f + cos(g) * v, bright(c, (e == 0 ? 1.12f : 0.50f) * (1 - 0.45f * q))); } } m.net(SOFT, false, 2); }
        }
        float ey = m.eye(1) - ROWY[k] * 0.5f, ez = m.eye(2) - ROWZ[k] * 0.5f, side = (float) Math.atan2(ey, ez);                              // its two broken edges, in the light
        for (int d = -1; d <= 1; d += 2) for (int j = 0; j < 4; j++) { float q0 = (j + 0.5f * rnd(j + 5 * d + 9, 374 + k)) / 4, q1 = q0 + 0.10f + 0.12f * rnd(j + 5 * d + 9, 375 + k); for (int i = 0; i <= 3; i++) { float u = mix(b, x, q0 + (q1 - q0) * i / 3), f = 1 - clamp(u / far), g = side + d * 1.5f, w = r * (tail ? Math.min(1, 0.05f + (u - b) / 2.4f) : 1), h = i == 0 || i == 3 ? 0 : 0.045f; flat(m, u, ROWY[k] * f + sin(g) * w, ROWZ[k] * f + cos(g) * w, j % 2 == 0 ? WHITE : ICE); flat(m, u, ROWY[k] * f + sin(g) * (w + h), ROWZ[k] * f + cos(g) * (w + h), ICE); } m.net(SOFT, false, 2); }
    }
    /** Archangel Shootdown: three broad holes are bored through the air, from the left, from the right and from above the hand; they run together at the foe, 1.6 blocks a tick. Behind them they shut from the hand on, like a seam that is pulled to. */
    private static void shootdown(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.min(len, 16);
        for (int k = 0; k < 3; k++) {
            float x0 = first ? 1.9f : 0.8f, raw = 1.0f + 1.6f * (t - 0.5f * k), x = Math.min(len, Math.max(raw, t > 0.1f ? x0 + 0.4f : 0)), b = Math.max(x0, raw - 11), r = 0.60f * p; if (x < x0 || b >= len - 0.1f) continue; float f = 1 - clamp(x / far); boolean tail = b > x0 + 0.01f;
            if (raw < len + 1) hollow(m, x, ROWY[k] * f, ROWZ[k] * f, r, r, 0, 354 + k, 0.5f, first ? 0.42f : -0.42f, 0, 0, false); tunnel(m, b, x, far, k, r, tail);
            if (tail) { f = 1 - clamp(b / far); snap(m, b, ROWY[k] * f, ROWZ[k] * f, 0.45f, 0.4f + k, 0.026f); }
        }
        if (!first && t < 5) wipe(m, t, true);
    }
    /** It hits: in three jolts one ragged hole as big as a man is torn through the place of the foe; one sees out at its far side. It stands, then it is torn shut from below. */
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float grow = 0.45f * ease((t + 0.5f) / 1.2f) + 0.30f * ease((t - 1.2f) / 1.2f) + 0.25f * ease((t - 2.4f) / 1.2f), end = smooth((t - 12) / 6), h = 0.52f * p * grow; torn = 0.62f; hollow(m, 0, -0.17f * p + h * 0.7f * end, 0, 0.36f * p * grow * (1 - 0.8f * end), h * (1 - 0.75f * end), 0.10f, 366, 1 - smooth(t / 6), 0.12f, -0.16f, 0.12f, true); torn = 0.20f;
        if (t > 16) snap(m, 0, -0.17f * p + h * 0.7f, 0, 0.5f * p * (1 - clamp((t - 16) / (dur - 16))), 1.5f, 0.045f); m.facing(0, 0, 0, SEE);
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float q = (t - 1.2f * (i % 3)) / 6; if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 364)) / n, d = p * (0.42f + 0.8f * ease(q)), e = 0.6f * (1 - q), v = -0.17f * p; pull(m, SEE[3] * cos(a) * d + SEE[6] * sin(a) * d, v + SEE[7] * sin(a) * d, SEE[5] * cos(a) * d + SEE[8] * sin(a) * d, SEE[3] * cos(a) * (d + e) + SEE[6] * sin(a) * (d + e), v + SEE[7] * sin(a) * (d + e), SEE[5] * cos(a) * (d + e) + SEE[8] * sin(a) * (d + e), 0.06f * (1 - q), 0, i % 2 == 0 ? STEEL : VOID, i % 2 == 0 ? WHITE : STEEL, 2); }
    }
''')
open('HqSpatial.java','w').write(s)
f=open('SpaceFilm.java').read()
def r(a,b):
    global f
    assert f.count(a)==1,(f.count(a),a[:90]); f=f.replace(a,b)
r("float dim = sm(t / 3) * (1 - sm((t - last * .94f + 7) / 7)) * weight * (sc.who == FINRAL ? .22f : 1);","float dim = dark(t);")
r("for (float at : sc.inks) if (t >= at && t < at + 1) ink = 1;","")
r("    static float ink; ",'''    /** The light rule: a quarter darker at the most, only round the hit and for eight ticks, then it is day again. */
    static float dark(float t) { float h = sc.hits.length > 0 ? sc.hits[0][0] : sc.inks.length > 0 ? sc.inks[0] : 999; if (h == 999) for (float[] o : sc.foes) if (o[2] < 900) h = Math.min(h, o[2]); if (h == 999) h = 1; return .37f * sm((t - h + 1) / 1.5f) * (1 - sm((t - h - 3) / 4)); }
    static float ink; ''')
open('SpaceFilm.java','w').write(f)
