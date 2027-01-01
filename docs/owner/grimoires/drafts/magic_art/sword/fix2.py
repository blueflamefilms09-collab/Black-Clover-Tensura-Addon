s = open('SwordSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:70], s.count(a)); s = s.replace(a, b)
def block(start, end, new):
    global s
    a = s.index(start); b = s.index(end); s = s[:a] + new + s[b:]
# origin: bigger, face-on, slower
rep("born = 3.2f, go = clamp((t - born) / (dur * 0.34f)), h = clamp((t - born - dur * 0.34f) / (dur - born - dur * 0.34f));",
    "born = 3.2f, go = clamp((t - born) / (dur * 0.45f)), h = clamp((t - born - dur * 0.45f) / (dur - born - dur * 0.45f));")
rep("crescent(m, x, 0.25f, 0, 0.6f, 0.41f, -0.69f, 0, uy, uz, 2.9f * s * size, 1.22f, 1.5f * s * size * thin,", "crescent(m, x, 0.25f, 0, 0.45f, 0.455f, -0.765f, 0, uy, uz, 3.5f * s * size, 1.25f, 1.9f * s * size * thin,")
rep("crescent(m, x - 1.1f * s, 0.25f, 0, 0.6f, 0.41f, -0.69f, 0, uy, uz, 2.3f * s * size, 1.1f, 0.6f * s * size * thin,", "crescent(m, x - 1.3f * s, 0.25f, 0, 0.45f, 0.455f, -0.765f, 0, uy, uz, 2.7f * s * size, 1.1f, 0.7f * s * size * thin,")
rep("float x = mix(1.6f, L + 0.4f, go) + 1.2f * ease(h)", "float x = mix(2.2f, L + 0.4f, go) + 1.2f * ease(h)")
# eon: a far larger slash that lingers
rep("go = clamp((t - born) / (dur * 0.38f))", "go = clamp((t - born) / (dur * 0.55f))")
rep("x = mix(1.8f, L, ease(go)), size = ease(go * 2.5f), h = clamp((t - born - dur * 0.38f) / (dur - born - dur * 0.38f))", "x = mix(3.0f, L, go * (1.4f - 0.4f * go)), size = ease(go * 3f), h = clamp((t - born - dur * 0.55f) / (dur - born - dur * 0.55f))")
rep("0.6f, 0.51f, -0.62f, 0, uy, uz, 4.4f * s * size, 1.25f, 2.3f * s * size * thin,", "0.45f, 0.57f, -0.69f, 0, uy, uz, 6.0f * s * size, 1.25f, 3.3f * s * size * thin,")
rep("float back = (1.0f + 0.8f * c) * s;", "float back = (1.1f + 0.9f * c) * s;")
rep("0.6f, 0.51f, -0.62f, 0, uy, uz, (4.1f - 0.42f * c) * s * size, 1.15f, 0.55f * s * size * thin,", "0.45f, 0.57f, -0.69f, 0, uy, uz, (5.6f - 0.55f * c) * s * size, 1.15f, 0.8f * s * size * thin,")
rep("i * 2.4f * s, 0.5f * x - 0.5f, 0, 0, 0.17f * s", "i * 3.0f * s, 0.5f * x - 0.5f, 0, 0, 0.24f * s")
# light edge hit: shows round the caster
rep("cut(m, 0, 0.1f, 0, 0.95f * s * open * spread, 1.45f * s * open * spread, -0.4f * s * open, 0.2f * s * left,", "cut(m, 0, 0.1f, 0, 0.55f * s * open * spread, 1.45f * s * open * spread, -0.95f * s * open * spread, 0.24f * s * left,")
# crescent wave: one broad moon, horns up, shaving the ground with its belly
block("    /** Crescent Wave: a low, wide wave", "    /** Light Thrust: a needle of light",
'''    /** Crescent Wave: a broad moon of cutting force lying across the path, horns up, its belly shaving the ground. */
    private void wave(MagicMesh m, float t, float dur, float L, float s) {
        float x = Math.max(1.6f, L * t / dur), size = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), R = 3.1f * s * size, y = -0.7f;
        crescent(m, x, y, 0, 0.55f, -0.835f, 0, 0, 0, 1, R, 1.3f, 1.55f * s * size, AZURE, NAVY, left);
        if (x > 2.6f) crescent(m, x - 1.6f * s, y + 0.1f, 0, 0.55f, -0.835f, 0, 0, 0, 1, R * 0.72f, 1.2f, 0.55f * s * size, ICE, AZURE, 0.9f * left);
        for (int i = -1; i < 2; i += 2) {                                        // the horns draw two threads
            m.streak(STREAK, false, x - 1.3f * s, y + 1.9f * s * size, i * R * 0.96f, -Math.min(x - 1.3f, 3.5f * s), 0.1f, 0, 0.12f * s, alpha(ICE, left), alpha(AZURE, 0));
        }
        cut(m, 0.5f * x + 0.4f, GROUND + 0.05f, 0, 0.5f * x - 0.4f, 0, 0, 0.28f * s, NAVY, left);
        for (int i = 0, k = m.some(10, 4); i < k; i++) { float f = frac(t / 7 + rnd(i, 4)), z = (i % 2 == 0 ? 1 : -1) * (0.3f + f * 1.6f * s + 0.6f * rnd(i, 5)); rock(m, x - 0.4f - f * 2.0f * s, GROUND + 4 * f * (1 - f) * 1.2f * s, z, 0.17f * s * (1 - f) * left, i + t * 0.5f, DIRT, CLAY); }
    }

''')
# breaker: a pinwheel of four moons
block("    /** Crescent Wave breaks:", "    /** Skyfall: a slit of night",
'''    /** Crescent Wave breaks: the moon splits into four that spin outward like a saw, to the two and a half blocks. */
    private void breaker(MagicMesh m, float t, float dur, float s) {
        float e = clamp(t / dur), k = ease(e * 2), left = 1 - smooth((e - 0.5f) / 0.5f), floor = -1;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 2.2f * k + 0.3f, c = cos(a), d = sin(a), R = (0.5f + 2.0f * k) * s, y = floor + 0.35f + (i % 2 == 0 ? 0.25f : 1.0f) * s * k;
            float fx = c * 0.85f - d * 0.52f, fz = d * 0.85f + c * 0.52f;                       // thrown outward and round
            crescent(m, c * R, y, d * R, fx, 0, fz, -fz, 0, fx, (0.6f + 0.8f * k) * s, 1.35f, 0.75f * s * (1 - 0.5f * e), i % 2 == 0 ? AZURE : ICE, i % 2 == 0 ? NAVY : AZURE, left);
            cut(m, c * R * 0.6f, floor + 0.05f, d * R * 0.6f, c * R * 0.5f, 0, d * R * 0.5f, 0.13f * s, NAVY, left);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.39996f, q = 1.4f * s * rnd(i, 3), up = (1.2f + 1.6f * rnd(i, 4)) * s * ease(e * 2.4f); cut(m, cos(a) * q, floor + up * 0.8f, sin(a) * q, 0, up * 0.7f, 0, 0.09f * s, AZURE, left); }
        sparks(m, 0, 0.3f, 0, 2.5f * s, clamp(e * 1.5f), 14, 23, WHITE, AZURE);
        chips(m, 0, floor, 0, 2.4f * s, 1.2f * s, e, 10, 61, 0.14f * s);
    }

''')
# cleave: no dark cloud
rep("0.42f, 0.91f, 0, 0, 0, 1, R, 1.35f, 1.25f * s, AZURE, NAVY, left);", "0.42f, 0.91f, 0, 0, 0, 1, R, 1.35f, 1.25f * s, ICE, AZURE, left);")
# sovereign: walls flare and pillars of light stand up one pair after another
rep("alpha(WHITE, out)); m.node(xx, GROUND + top * 0.4f, side * 1.75f * s,", "alpha(WHITE, out)); m.node(xx, GROUND + top * 0.4f, side * 2.0f * s,")
rep("m.node(xx, GROUND + top, side * 2.1f * s,", "m.node(xx, GROUND + top, side * 2.8f * s,")
rep("        for (int i = 0; i < 5; i++) chips(m, 3 + (L - 3) * i / 4f,",
'''        for (int i = 0; i < 5; i++) {                                            // pillars of light, pair after pair down the lane
            float k = ease((t - 5.5f - i * 0.7f) / 3), high = (3.0f + 0.45f * i) * s * k * (0.35f + 0.65f * out), xx = 3.6f + (L - 4.5f) * i / 4f;
            if (high > 0.1f) for (int side = -1; side < 2; side += 2) point3(m, xx, GROUND, side * 2.15f * s, 0, high, side * 0.25f * high, 0.34f * s * out + 0.02f, 0.26f * s * out, 0.55f, 0.5f, 4, 0.78f, AMBER, WHITE, 1);
        }
        for (int i = 0; i < 5; i++) chips(m, 3 + (L - 3) * i / 4f,''')
# skyfall: a slit of night with gold lips
a = s.index("            for (int pass = 0; pass < 2; pass++) {\n                for (int i = 0; i <= 10; i++) { float f = i / 5f - 1")
b = s.index("            m.sprite(SOFT, true, 0, sky, 0, 1.5f * s * open")
s = s[:a] + '''            for (int i = 0; i <= 8; i++) {                                       // the dark of it
                float f = i / 4f - 1, w = 0.55f * (1 - f * f) * open * s, jag = (i % 2 == 0 ? 0.16f : -0.16f) * s * (1 - f * f), px = f * 0.6f * s, pz = f * 2.1f * s * mix(0.4f, 1, open);
                m.node(px, sky + jag + w, pz, 0.4f, 0.4f, 0xFF3A1470); m.node(px, sky + jag, pz, 0.4f, 0.4f, 0xFF0C0418); m.node(px, sky + jag - w, pz, 0.4f, 0.4f, 0xFF3A1470);
            }
            m.net(MOON, false, 3);
            for (int lip = -1; lip < 2; lip += 2) {
                for (int i = 0; i <= 8; i++) { float f = i / 4f - 1, w = 0.6f * (1 - f * f) * open * s, jag = (i % 2 == 0 ? 0.16f : -0.16f) * s * (1 - f * f); m.point(f * 0.6f * s, sky + jag + lip * w, f * 2.1f * s * mix(0.4f, 1, open), 0.09f * s * (1 - f * f) + 0.01f, alpha(GOLD, open)); }
                m.ribbon(RIBBON, false, 1, t * 0.1f);
            }
''' + s[b:]
open('SwordSpells.java', 'w').write(s)
