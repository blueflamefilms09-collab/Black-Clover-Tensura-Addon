import re
p='PainterOwnSpells.java'; s=open(p).read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n, (a, s.count(a))
    s=s.replace(a,b)
def method(name, new):
    global s
    i=s.index('    private void %s('%name); j=s.index('\n    }\n', i)+7
    s=s[:i]+new+s[j:]

method('bucketSplash', r'''    private void bucketSplash(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 7) / 7), k = r / 3.5f, e = ease((t - 1.5f) / 6), tail = smooth((t - 10) / (dur - 12));
        // the bucket: drops in tipped, hits, is thrown back up spinning
        float fall = clamp(t / 1.5f), hop = clamp((t - 1.5f) / (dur - 3)), by = fall < 1 ? mix(4.2f, 0.1f, fall * fall) : 0.1f + 5.0f * k * sin(PI * clamp(hop * 0.8f)), tip = fall < 1 ? 2.6f - fall * 0.5f : 2.1f + hop * 6;
        float bs = 0.135f * k * (1 - gone);
        if (bs > 0.01f) { put(m, BUCKET, 0, by + 1.0f * k, 0, bs, 0.6f + hop * 2, tip, WHITE); if (t < 2) put(m, FILL, 0, by + 1.0f * k, 0, bs, 0.6f, tip, HIGH[0]); }
        if (t < 1.5f) { for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(STREAK, false, cos(a) * 0.3f, by + 1.9f, sin(a) * 0.3f, 0, 2.2f, 0, 0.14f, HIGH[i], alpha(HIGH[i], 0)); } return; }
        // six ragged sheets of paint leap out and fall over, each ending in three fingers
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.35f, far = r * (0.78f + 0.24f * rnd(i, 1)), high = (i % 2 == 0 ? 4.2f : 2.5f) * k, head = e * (0.92f + 0.08f * clamp((t - 7) / 10)), from = tail * head * 0.92f;
            if (head - from < 0.04f) continue;
            int n = 10; float c = cos(a), s = sin(a);
            dye(LOW[i], HIGH[i], WHITE);
            for (int j = 0; j <= n; j++) {
                float u = j / (float) n;
                for (int q = 0; q < 7; q++) {
                    float v = q / 3f - 1, f = mix(from, head, u) + (j == n ? (q % 3 == 0 ? 0.11f : -0.05f) * e : 0), d = far * f, y = Math.max(0.06f, 0.15f + high * 4 * f * (1 - f * 0.86f) * (0.55f + 0.45f * e) - 3.4f * k * tail * tail * f) + 0.3f * k * v * v * sin(PI * u);
                    float hw = k * (0.28f + 0.62f * sin(PI * clamp(0.1f + 0.72f * u))) * smooth(u * 3 + 0.3f) * (1 - 0.8f * gone), w = v * hw * (1 + 0.12f * sin(j * 2.1f + q * 1.7f + i)), dy = high * 4 * (1 - 1.72f * f);
                    float x = c * d - s * w, z = s * d + c * w, nx = -c * dy, ny = far, nz = -s * dy;
                    if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0) { nx = -nx; ny = -ny; nz = -nz; }
                    m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, nx + 0.5f * c * v * v, ny, nz, 1));
                }
            }
            m.net(MOON, false, 7);
            float y1 = Math.max(0.1f, 0.15f + high * 4 * head * (1 - head * 0.86f) * (0.55f + 0.45f * e) - 3.4f * k * tail * tail * head), dy1 = high * 4 * (1 - 1.72f * head);
            for (int q = -1; q <= 1; q++) { float d = far * (head + 0.13f * e), w = q * 0.62f * k; glob(m, c * d - s * w, y1 + dy1 * 0.12f * e, s * d + c * w, c * far, dy1, s * far, k * (q == 0 ? 0.24f : 0.17f) * (1 - gone), 0.9f, t, i * 3 + q, 7, 1); }
            for (int d = 0, q = m.some(3, 1); d < q; d++) { float f = clamp((t - 3 - d) / 14), o = far * (0.7f + 0.55f * rnd(d, i)) * ease(f), b = a + (rnd(d, i + 9) - 0.5f) * 1.1f, y = 0.4f + (3.4f + 2.5f * rnd(d, i + 3)) * k * f - 4.8f * k * f * f; if (f > 0 && y > 0) glob(m, cos(b) * o, y, sin(b) * o, cos(b), 2 - 5 * f, sin(b), k * 0.17f * (1 - gone), 0.7f, t, d + i, 6, 1); }
            splat(m, c * far * 0.85f, 0.04f + 0.004f * i, s * far * 0.85f, r * 0.42f * ease((t - 5 - rnd(i, 4) * 2) / 4) * (1 - gone), i * 1.9f, HIGH[i]);
        }
        // the jet out of the middle, streaked with all the colours
        float jet = ease((t - 1.5f) / 5) * (1 - smooth((t - 8) / 9));
        if (jet > 0.04f) for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.9f, high = (2.2f + 1.3f * rnd(i, 8)) * k * ease((t - 1.5f) / 6);
            int n = 8; for (int j = 0; j < n; j++) { float u = j / (n - 1f), o = (0.25f + 0.55f * u * u) * k; X[j] = cos(a + u * 1.6f) * o; Z[j] = sin(a + u * 1.6f) * o; Y[j] = 0.05f + high * u; W[j] = k * (0.3f - 0.22f * u + (j == n - 1 ? 0.04f : 0)) * jet; }
            dye(LOW[i], HIGH[i], WHITE); rope(m, n, 6, 1); glob(m, X[n - 1], Y[n - 1] + 0.12f, Z[n - 1], 0, 1, 0, 0.19f * k * jet, 0.7f, t, i, 7, 1);
        }
        splat(m, 0, 0.07f, 0, r * 0.6f * e * (1 - gone), 0.4f, HIGH[0]); splat(m, 0, 0.09f, 0, r * 0.34f * e * (1 - gone), 2.4f, HIGH[1]);
        // the white heart of the blast, gone at once
        if (t < 8) { float f = clamp((t - 1.5f) / 6); m.halo(0, 1.1f * k, 0, 0.4f, 2.2f * k * (1 - f), alpha(0xFFFFF4FF, 0.8f * (1 - f))); ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, f, 0xFFFFFFFF); }
    }
''')

# ink darts: bigger, further to the side
rep("side = 1 - smooth(head / Math.max(4, L * 0.8f)), dy = -0.15f * side, dz = 0.85f * side;", "side = 1 - smooth(head / Math.max(4, L * 0.85f)), dy = -0.1f * side, dz = 1.3f * side;")
rep("o = (0.45f + 1.0f * ease(f)) * k; X[i] = 1.9f + 0.4f * f; Y[i] = sin(a) * o; Z[i] = cos(a) * o; W[i] = 0.13f * k", "o = (0.6f + 1.4f * ease(f)) * k; X[i] = 1.9f + 0.4f * f; Y[i] = sin(a) * o; Z[i] = cos(a) * o; W[i] = 0.3f * k")
rep("o = (0.55f + 1.15f * ease(f)) * k; glob(m, 1.9f + 0.4f * f, sin(a) * o, cos(a) * o, 0, cos(a), -sin(a), 0.14f * k", "o = (0.75f + 1.6f * ease(f)) * k; glob(m, 1.9f + 0.4f * f, sin(a) * o, cos(a) * o, 0, cos(a), -sin(a), 0.25f * k")
rep("        // the line it writes", "        if (t < 7) { float e = clamp(t / 7); m.sign(PAINT_SPLASH, false, 2.7f, 0, 1.1f * k, -1, 0, 0, 1.5f * k * back(t / 2.5f + 0.2f) * (1 - smooth((e - 0.5f) * 2)), 0.7f + e * 0.4f, 0xFF10123A); }\n        // the line it writes")
rep("o = 0.42f * k * (1 - u * u)", "o = 0.55f * k * (1 - u * u)")
rep("W[i] = k * (0.03f + 0.17f * Math.abs", "W[i] = k * (0.06f + 0.3f * Math.abs")
rep("float s = 0.062f * k * (1 - gone); if (s > 0.008f) put(m, DART, head - 24 * s, dy, dz, s, PI / 2, 0, WHITE);", "float s = 0.092f * k * (1 - gone); if (s > 0.008f) put(m, DART, head - 24 * s, dy, dz, s, PI / 2, 0, WHITE);")

# screen: lower and wider, so that his eyes stay free
rep("x = cos(a) * 1.75f * k, z = sin(a) * 1.75f * k, yaw = PI / 2 - a, s = 0.052f * k", "x = cos(a) * 2.0f * k, z = sin(a) * 2.0f * k, yaw = PI / 2 - a, s = 0.048f * k")
rep("cos(a) * 1.68f * k, -1.0f, sin(a) * 1.68f * k", "cos(a) * 1.93f * k, -1.0f, sin(a) * 1.93f * k")
rep("x = 1.75f * k, beat", "x = 2.0f * k, beat")

# gloss slide
rep("tail = L * smooth((t - 4.5f) / (dur - 4.5f)) * 0.96f", "tail = L * smooth((t - 6) / (dur - 6)) * 0.9f")
rep("high = k * (0.35f + 0.85f * u * u) * sin", "high = k * (0.8f + 1.7f * u * u) * sin")
rep("w = 1.2f * k;\n", "w = 1.25f * k;\n")
rep("            // the gloss: hard white gleams", "            // two arching bands of paint that twist along beside him at shoulder height\n            for (int s = -1; s <= 1; s += 2) {\n                int q = 20; for (int i = 0; i < q; i++) { float u = i / (q - 1f), x = mix(tail, head, u), g = x * 0.9f - t * 0.7f + s * 1.6f; X[i] = x; Y[i] = 0.25f + 0.55f * sin(g) * k; Z[i] = s * (2.0f + 0.3f * cos(g)) * k; W[i] = 0.22f * k * sin(PI * clamp(u * 0.9f + 0.05f)) * (1 - gone); }\n                dye(s < 0 ? 0xFF00707E : 0xFFA0105A, s < 0 ? 0xFF40E8F0 : 0xFFFF5CB0, WHITE); rope(m, q, 6, 1);\n            }\n            // the gloss: hard white gleams")

# wet paint: rollers bigger and slower, strands without knobs
rep("go = clamp((t - lane * 3f) / 6)", "go = clamp((t - lane * 4f) / 11)")
rep("float x = x1 * way, s = 0.066f * k", "float x = x1 * way, s = 0.095f * k")
rep("float born = 9 + (i * 7) % 13", "float born = 14 + (i * 7) % 13")
rep("rise = (1.0f + 0.9f * rnd(i, 5)) * k", "rise = (1.3f + 1.0f * rnd(i, 5)) * k")
rep("W[j] = k * (0.2f - 0.1f * u) * pinch * (1 - gone) + (j == 0 ? 0.14f * k : 0); }", "W[j] = k * (0.24f - 0.2f * u) * pinch * (1 - gone) + (j == 0 ? 0.22f * k : j == 1 ? 0.06f * k : 0); }")
rep("rope(m, n, 6, 1); glob(m, X[n - 1], Y[n - 1], Z[n - 1], 0, 1, 0, 0.17f * k * (1 - gone) * smooth((1 - f) * 4), 0.2f, t, i, 7, 1);", "rope(m, n, 6, 1);")

# azure wave
rep("private static final float[] CURL = {-3.4f, 0.02f, -2.3f, 0.35f, -1.5f, 1.05f, -0.95f, 1.95f, -0.45f, 2.7f, 0.2f, 3.15f, 0.95f, 3.2f, 1.6f, 2.85f, 1.95f, 2.25f, 1.9f, 1.65f};",
    "private static final float[] CURL = {-3.4f, 0.02f, -2.3f, 0.4f, -1.5f, 1.2f, -0.95f, 2.3f, -0.45f, 3.2f, 0.25f, 3.85f, 1.15f, 3.95f, 1.95f, 3.45f, 2.3f, 2.6f, 1.85f, 1.9f};\n    /** The inside of the curl, point for point under {@link #CURL}: what is between them is the wave's flank. */\n    private static final float[] INNER = {-3.4f, 0, -2.3f, 0, -1.5f, 0, -0.95f, 0, -0.3f, 0, 0.55f, 0, 0.15f, 2.1f, 0.85f, 2.95f, 1.6f, 2.7f, 1.85f, 1.9f};")
i=s.index('    private static float qx, qy;'); j=s.index('    private void azureWave(', i); j=s.rindex('    private',0,j+10) if False else j
s=s[:i]+'''    private static float qx, qy;
    private static void curl(float[] line, float s, float grow, float crash) {
        float f = clamp(s) * (line.length / 2 - 1); int i = Math.min((int) f, line.length / 2 - 2); f -= i;
        qx = mix(line[i * 2], line[i * 2 + 2], f); qy = mix(line[i * 2 + 1], line[i * 2 + 3], f) * grow;
        float over = smooth((s - 0.4f) * 1.7f); qx += over * crash * 1.6f; qy *= 1 - crash * (0.45f + 0.4f * over);
    }
    /** A claw of foam: a tapering finger that curls forward and down, from x y z, starting at this angle. */
    private static void claw(MagicMesh m, float x, float y, float z, float a0, float size, float left) {
        if (size < 0.03f || left < 0.04f) return;
        for (int q = 0; q < 6; q++) { float f = q / 5f, a = a0 + 2.3f * f * f, step = size * 0.24f; m.point(x, y, z, 0.2f * size * (1 - f) + 0.008f, alpha(q == 0 ? SKY : FOAM, left)); x += cos(a) * step; y -= sin(a) * step - 0.06f * size; }
        m.ribbon(MOON, false, 0, 0.5f);
    }
'''+s[j:]
rep("curl(s, grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k, crash);\n                    // flat bands", "curl(CURL, s, grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k, crash);\n                    // flat bands")
rep("if (s > 0.86f - 0.07f * Math.abs(sin(u * 13))) col = FOAM; else if (s < 0.1f) col = blend(SKY, FOAM, 0.6f);", "if (s > 0.84f - 0.09f * Math.abs(sin(u * 13))) col = FOAM; else if (s < 0.1f) col = AZURE;")
a=s.index('            // the claws of foam that hang from the lip'); b=s.index('            // the second wave under it')
s=s[:a]+'''            // its two flanks, so that from the side it is a whole wave with a hollow under the lip
            for (int side = -1; side <= 1; side += 2) {
                float body = 1 - 0.34f - 0.1f, g = grow * body * (0.93f + 0.07f * sin(side * 7 + t * 0.6f)) * k;
                for (int r = 0; r <= rows; r++) {
                    float s = r / (float) rows; curl(CURL, s, g, crash); float ox = foot + (qx - 0.9f) * k, oy = ground + qy + 0.03f; curl(INNER, s, g, crash); float ix = foot + (qx - 0.9f) * k, iy = ground + qy + 0.03f;
                    m.node(ox, oy, side * wide, 0.4f, 0.4f, alpha(s > 0.78f ? FOAM : AZURE, 1 - gone)); m.node(mix(ox, ix, 0.4f), mix(oy, iy, 0.4f), side * wide, 0.4f, 0.4f, alpha(r % 3 == 0 ? SKY : PRUSSIAN, 1 - gone)); m.node(ix, iy, side * wide, 0.4f, 0.4f, alpha(DEEP, 1 - gone));
                }
                m.net(MOON, false, 3);
            }
            // the claws of foam: hanging from the lip, standing on the crest, and curling off both ends
            for (int i = 0, n = m.some(9, 5); i < n; i++) {
                float u = (i + 0.5f) * 2f / n - 1, body = 1 - 0.34f * u * u * u * u - 0.1f * u * u, lag = -0.9f * u * u, g = grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k;
                curl(CURL, 1, g, crash); float ex = foot + (qx + lag) * k, ey = ground + qy + 0.03f;
                for (int j = 0; j < 3; j++) claw(m, ex - 0.2f * j * k, ey + 0.3f * j * k, u * wide + (j - 1) * 0.22f, -0.4f - 0.55f * j + 0.25f * sin(t * 0.5f + i + j), (1.05f - 0.22f * j) * k, 1 - gone);
                curl(CURL, 0.6f + 0.08f * (i % 2), g, crash);
                claw(m, foot + (qx + lag) * k, ground + qy, u * wide, -1.5f + 0.3f * sin(t * 0.6f + i * 2), (0.9f + 0.5f * (i % 2)) * k, 1 - gone);
                // white dots of spray flung ahead, as the prints draw them
                for (int d = 0, q = m.some(3, 1); d < q; d++) { float f = frac(t * 0.13f + rnd(i, d)); stone(m, ex + (0.2f + 1.5f * f) * k, ey + (0.9f * f - 1.2f * f * f + 0.25f * rnd(d, i)) * k, u * wide + 0.5f * sin(i * 2 + d), 0.1f * k * (1 - f) * (1 - gone), t * 0.4f + d, i, 0xFFA8D8FF, FOAM); }
            }
            for (int side = -1; side <= 1; side += 2) for (int j = 0; j < 4; j++) { float s = 0.35f + 0.17f * j; curl(CURL, s, grow * 0.56f * k, crash); claw(m, foot + (qx - 0.9f) * k, ground + qy, side * (wide + 0.04f), -1.1f + 0.3f * j, (0.7f + 0.15f * j) * k, 1 - gone); }
'''+s[b:]
rep("curl(s, grow * k * (0.36f + 0.1f * sin(u * 9 - t * 0.8f)), crash);", "curl(CURL, s, grow * k * (0.3f + 0.08f * sin(u * 9 - t * 0.8f)), crash);")

# the spark: off his shoulder, thicker, and it lasts
rep("float burnt = Math.max(0.9f, head - 8.5f + arrived * 2.2f);", "float burnt = Math.max(0.9f, head - 11 + arrived * 1.3f), side = 1 - smooth(head / Math.max(4, L * 0.9f));")
rep("o = 0.34f * k * smooth((x - 0.9f) / 2) * smooth((head - x) / 1.2f + 0.1f); X[i] = x; Y[i] = zig * o; Z[i] = zag * o; W[i] = 0.14f * k", "o = 0.7f * k * smooth((x - 0.9f) / 2) * smooth((head - x) / 1.2f + 0.1f), aside = 1.2f * (1 - smooth(x / Math.max(4, L * 0.9f))); X[i] = x; Y[i] = zig * o; Z[i] = zag * o + aside; W[i] = 0.27f * k")
rep("twinkle(m, X[0], Y[0], Z[0], 0.45f * k * (1 - gone)", "twinkle(m, X[0], Y[0], Z[0], 0.75f * k * (1 - gone)")
rep("o = (0.3f + 1.1f * f) * k; twinkle(m, at, sin(a) * o - 0.6f * f * f, cos(a) * o, 0.17f * k", "o = (0.4f + 1.5f * f) * k; twinkle(m, at, sin(a) * o - 0.6f * f * f, cos(a) * o + 1.2f * (1 - smooth(at / Math.max(4, L * 0.9f))), 0.3f * k")
rep("if (head < L - 0.2f) star(m, head, 0, 0, 0.72f * k * smooth(t / 2 + 0.3f), t);", "if (head < L - 0.2f) star(m, head, 0, 1.2f * side, 1.1f * k * smooth(t / 2 + 0.3f), t);")
rep("o = (0.35f + 0.9f * ease(f)) * k, l = 0.75f * k * (1 - f); m.streak(STREAK, false, 1.9f, sin(a) * o, cos(a) * o, 0.2f, sin(a) * l, cos(a) * l, 0.11f * k", "o = (0.5f + 1.4f * ease(f)) * k, l = 1.2f * k * (1 - f); m.streak(STREAK, false, 1.9f, sin(a) * o, cos(a) * o + 0.8f, 0.2f, sin(a) * l, cos(a) * l, 0.2f * k")

# firework: rays that arch over and fall, each with a hot thread in it
rep("droop = smooth((t - 6) / (dur - 6));", "droop = smooth((t - 1) / (dur - 3));")
a=s.index("            float ex = 0, ey = 0, ez = 0;"); b=s.index("            float flick = 0.7f")
s=s[:a]+'''            float ex = 0, ey = 0, ez = 0;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j < 8; j++) {
                    float u = mix(tail, 1, j / 7f), d = l * open * u, sag = 1.7f * p * droop * u * u * u;
                    ex = x * d; ey = 0.2f + y * d - sag; ez = z * d;
                    m.point(ex, ey, ez, p * (0.015f + 0.13f * j / 7f * (j == 7 ? 0.5f : 1)) * (o == 0 ? 1 : 0.34f) * (1 - gone), o == 0 ? blend(DARKRED, i % 3 == 0 ? 0xFFFF8818 : RED, j / 7f) : blend(RED, 0xFFFFF0B0, j / 7f));
                }
                m.ribbon(MOON, false, 0, 0.5f);
            }
'''+s[b:]

# pigment storm: taller
rep("(a % 2 == 0 ? 4.6f : 2.9f) * k * f * f * in", "(a % 2 == 0 ? 6.2f : 3.8f) * k * f * f * in")
rep("(a % 2 == 0 ? 4.4f : 2.8f) * k * in", "(a % 2 == 0 ? 6.0f : 3.7f) * k * in")
rep("y = 0.2f + 4.4f * k * rnd(i, 2) * in", "y = 0.2f + 5.8f * k * rnd(i, 2) * in")

# gallery: all five in front of him, giants larger than their frames
rep("float a = (i - 2) * 1.08f", "float a = (i - 2) * 0.66f")
rep("float fx = c * r * 0.92f, fz = s * r * 0.92f, fsize = 0.1f * k", "float fx = c * r * 1.05f, fz = s * r * 1.05f, fsize = 0.082f * k")
rep("put(m, FRAME, fx, -7 * k * (1 - up) - 8 * k * gone, fz, fsize, yaw, 0, WHITE);", "float sink = smooth((t - 13) / 8); if (sink < 0.99f) put(m, FRAME, fx, -7 * k * (1 - up) - 6 * k * sink, fz, fsize, yaw, 0, WHITE);")
rep("float d = mix(r * 1.02f, r * 0.55f, walk)", "float d = mix(r * 1.1f, r * 0.5f, walk)")
rep("float size = 0.096f * k, y = 1.6f * k * lift - 5.6f * k * gone", "float size = 0.118f * k, y = 1.6f * k * lift - 7 * k * gone")
rep("if (t < 9) { float e = clamp((t - 1.5f) / 6); ripple(m, c * r * 0.9f, 2.8f * k, s * r * 0.9f, c, 0, s, 2.4f * k, e, TONES[i]); }", "if (t < 9) { float e = clamp((t - 1.5f) / 6); ripple(m, c * r, 2.8f * k, s * r, c, 0, s, 2.4f * k, e, TONES[i]); }")
rep("for (int j = 0, n = m.some(7, 3); j < n; j++) {", "for (int j = 0, n = m.some(4, 2); j < n; j++) {")
rep("i < n; i++) { float a = i * 2.4f, o = r * (0.15f + 0.6f * rnd(i, 9))", "i < n; i += 2) { float a = i * 2.4f, o = r * (0.15f + 0.6f * rnd(i, 9))")

# menagerie: eyes and fangs of their own colour, and they stand sideways to him
rep("byaw = yaw + PI * smooth((go - 0.35f) / 0.55f)", "byaw = yaw + PI * 0.56f * smooth((go - 0.35f) / 0.55f)")
rep("pale = blend(paint, WHITE, 0.22f)", "pale = blend(paint, WHITE, 0.38f)")
rep("put(m, HOUND, x, y, z, size, byaw, pitch * 0.6f, tone);\n", "put(m, HOUND, x, y, z, size, byaw, pitch * 0.6f, tone); put(m, EYES, x, y, z, size, byaw, pitch * 0.6f, alpha(WHITE, 1 - leave));\n")
rep('STALK = fig("stalk");', 'STALK = fig("stalk"), EYES = fig("eyes");')
open(p,'w').write(s)
m=open('models.py').read()
m=m.replace("model('painter_wings')", """model('painter_eyes'); body = bone('body', -1, 0, 12, 0); head = bone('head', body, 0, 16, 8)
for s in (1, -1):
    box(head, s * 2.7, 18.2, 16.3, 2.8, 2.2, .8, 'heart'); box(head, s * 2.3, 18.4, 16.8, 1, 1.8, .6, 'dim'); box(head, s * 5.2, 17.8, 13.6, .8, 2.2, 2.8, 'heart')
    box(head, s * 2, 12.4, 19.8, 1.2, 2.6, 1.2, 'white')
model('painter_wings')""")
open('models.py','w').write(m)
