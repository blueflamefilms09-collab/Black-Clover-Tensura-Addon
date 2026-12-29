s=open('HqSpatial.java').read()
def r(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:110]); s=s.replace(a,b)
def block(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]
r("STEP = {1, 0.80f, 0.60f, 0.40f}, SHINE = {0.92f, 0.55f, 0.27f};","STEP = {1, 0.78f, 0.56f, 0.34f}, THIN = {1, 0.93f, 0.86f, 0.80f}, SHINE = {1.30f, 1.15f, 0.80f};")
# steps: sharp light edge, dark foot
r("lit = SHINE[k] * (0.78f - 0.36f * up) * (0.9f + 0.2f * rnd(i + 17 * k, seed));","lit = SHINE[k] * (0.72f - 0.42f * up) * (0.88f + 0.24f * rnd(i + 17 * k, seed));")
r("d = wall(m, h, k, lit * 0.45f); float in0","d = wall(m, h, k, lit * (k == 2 ? 0.12f : 0.40f)); float in0")
s=s.replace("STEP[k]","cut[k]").replace("STEP[k + 1]","cut[k + 1]").replace("STEP[3]","cut[3]")
r("hn = sly ? 11 : m.some(16, 11);","hn = sly ? 11 : m.some(16, 11); float[] cut = sly ? THIN : STEP;")
r("float a = TAU * i / hn, s = sin(a), j = f * (1 + 0.13f * (rnd((int) i % hn, hseed) - 0.5f))","float a = TAU * i / hn, s = sin(a), j = f * (1 + (sly ? 0.42f : 0.13f) * (rnd((int) i % hn, hseed) - 0.5f))")
# sly openings: a torn slit, one wall of it seen
r("sly = true; pointed = 0.55f; hollow(m, x, y, z, r, r * open * (0.45f + 0.25f * rnd(seed, 231)),","sly = true; pointed = 1; hollow(m, x, y, z, 1.25f * r, r * open * (0.36f + 0.16f * rnd(seed, 231)),")
r("sly ? blend(c, SMUT, 0.80f) : c;","sly ? blend(c, SMUT, 0.72f) : c;")
# spikes: blades
r("(k == 0 ? 0.125f : 0.028f) * p * (1 - b)","(k == 0 ? 0.20f : 0.035f) * p * (1 - b)")
# through light
r("float h = clamp((m.eye(1) - y) / Math.max(0.05f, ry * 0.26f) * 0.5f + 0.5f), f = 0.26f,","float h = clamp((m.eye(1) - y) / Math.max(0.05f, ry * 0.36f) * 0.5f + 0.5f), f = 0.36f,")
r("alpha(c, 0.75f * f)","alpha(c, 0.85f * f)")
# swallow: the shot itself, drawn long
i=s.index("        for (int i = 0; i < 7; i++) { float q = (t - 0.35f * i * 0.8f) / 3.2f;"); j=s.index("\n",i)
s=s[:i]+'''        for (int i = 0; i < 4; i++) { float q = clamp((t - 0.3f * i) / 4.5f), a = 0.5f + (i == 0 ? 0 : 0.8f * (rnd(i, 342) - 0.5f)), d0 = 1.05f * (1 - q), b = a + 1.5f * q, l0 = d0 * d0, l1 = 0.04f, u0 = cos(a) * l0 + 0.03f, v0 = sin(a) * l0 * 0.8f - 0.10f; if (q <= 0 || q >= 1) continue; for (int o = 0; o < 2; o++) pull(m, SEE[3] * u0 + SEE[6] * v0, SEE[7] * v0, SEE[5] * u0 + SEE[8] * v0, SEE[3] * l1 * cos(b), -0.14f, SEE[5] * l1 * cos(b), (i == 0 ? 0.17f : 0.05f) * (1 - q) * (o == 0 ? 1 : 0.5f), 0.12f * d0, o == 0 ? CLAY : CREAM, o == 0 ? LOAM : WHITE, 5); }'''+s[j:]
r("rx = (0.42f + 0.20f * rnd(s, 177)) * end","rx = (0.42f + 0.20f * rnd(s, 177)) * end * (first ? 0.75f : 1)")
# tunnel: a groove cut out of the air: overhang black, lower lip in the light, marks of the drill
block("    /** A narrow round tunnel through the air,","    /** Archangel Shootdown: three",'''    /** A narrow round tunnel through the air, looked into from the side: black under its upper edge, the far wall in cut layers, the lower lip in the light; broken edges, uneven marks of the drill; it runs out into a point. */
    private static void tunnel(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, boolean tail, int seed) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; if (dx < 0.3f) return; int n = 10;
        for (int band = 0; band < 12; band++) { boolean line = band == 4 || band == 5, mark = band > 5; float at = (band - 5.6f + 0.6f * rnd(band, seed + 5)) / 6.6f, slope = 0; for (int i = 0; i <= (mark ? 4 : n); i++) {
            float f = mark ? at + 0.35f * r / dx * sin(PI * i / 4f) : i / (float) n, x = x0 + dx * f, y = y0 + dy * f, z = z0 + dz * f, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, A = dy * ez - dz * ey, B = dz * ex - dx * ez, G = dx * ey - dy * ex, ends = Math.min(1, (1 - f) * dx / 1.3f) * (tail ? Math.min(1, f * dx / 2.5f) : 0.45f + 0.55f * Math.min(1, f * dx / 1.5f)), k = r * ends * (1 + 0.20f * (rnd(mark ? 0 : i, seed) - 0.5f)) * (B < 0 ? -1 : 1) / Math.max(1e-4f, (float) Math.sqrt(A * A + B * B + G * G)), e = i == 0 || i == n ? 0 : rnd(i + 11 * band, seed + 2) < 0.4f ? 0 : 0.05f + 0.13f * rnd(i + 11 * band, seed + 1);
            float s0 = mark ? 0.62f - 1.30f * i / 4 : band == 0 ? 1 : band == 1 ? 0.55f : band == 2 ? -0.02f : band == 3 ? -0.55f : band == 4 ? 1 : -1, s1 = mark ? s0 : band == 0 ? 0.55f : band == 1 ? -0.02f : band == 2 ? -0.55f : band == 3 ? -1 : band == 4 ? 1 + 0.7f * e : -1 - e, w = mark ? 0.025f / dx : 0; int c0 = line ? band == 4 ? STEEL : WHITE : mark ? alpha(VOID, 0.75f) : band == 0 ? VOID : band == 1 ? bright(deep(sky), 0.38f) : band == 2 ? soil(ROCK, 0.45f) : soil(LOAM, 0.85f), c1 = line ? band == 4 ? STEEL : ICE : mark ? alpha(VOID, 0) : band == 0 ? VOID : band == 1 ? bright(sky, 0.85f) : band == 2 ? soil(CLAY, 0.95f) : bright(ground, 1.45f);
            flat(m, x + A * k * s0, y + B * k * s0, z + G * k * s0, c0); flat(m, x + dx * 3 * w + A * k * s1, y + B * k * s1, z + G * k * s1, c1); } m.net(SOFT, false, 2); }
    }
''')
r("if (first && x < len) { r *= mix(0.55f, 1, f); } tunnel(m, b, y0, z0, x, y1, z1, tail ? 0.03f : r * (first ? 0.6f : 0.85f), r, 350 + k);","if (!first) tunnel(m, b, y0, z0, x, y1, z1, 1.25f * r, tail, 350 + k); else { r *= mix(0.60f, 1.35f, f); pull(m, mix(x, b, 0.5f), mix(y1, y0, 0.5f), mix(z1, z0, 0.5f), x, y1, z1, 0.05f, 0, STEEL, ICE, 3); }")
r("if (raw < len + 1) hollow(m, x, y1, z1, r * 1.12f, r * 1.12f, 0, 354 + k, 0.5f, first ? 0.42f : -0.42f, 0, 0, false);","if (first && raw < len + 1) hollow(m, x, y1, z1, r * 1.12f, r * 1.12f, 0, 354 + k, 0.5f, 0.42f, 0, 0, false);")
r("r = p * (0.285f - 0.03f * k) * ease","r = p * (0.36f - 0.045f * k) * ease"); r("u = cos(w) * 0.30f * p, v = sin(w) * 0.27f * p, x = SEE","u = cos(w) * 0.38f * p, v = sin(w) * 0.34f * p, x = SEE")
# scoop: one bite through air and ground
r("bowl(m, 0, g, 0, r * 1.22f * (1","bowl(m, 0, g, 0, r * 1.24f * (1")
r("hollow(m, 0, g + h * 0.86f, 0, r * (1 - 0.35f * down), h, 0, 383,","hollow(m, 0, g + h * 0.40f, 0, r * 1.20f * (1 - 0.25f * down), h * 1.30f, 0, 383,")
# black cloth falls off
r("up * off * (1 - 0.35f * open), mix(1, -1.1f, open), p)","up * (1 - open) * (1 - 0.5f * rnd(k, 241) * open), mix(1, 0.05f, open), p)")
r("open = smooth((t - 4.5f) / 5);\n","open = smooth((t - 4.5f) / 8);\n")
s=s.replace(" * (1 - smooth((t - 4) / 5)), off = 1 - smooth((t - 13) / 8)","")
r("off = 1 - smooth((t - 13) / 8), ","")
r("stands up again at the other end and is thrown open there.","stands up again at the other end and falls off them.")
r("1 = shut over the head, -1 = thrown open.","1 = shut over the head.")
open('HqSpatial.java','w').write(s)
f=open('SpaceFilm.java').read()
f=f.replace("{{12, .1f, 999, .3f}, {14, .1f, 999, .3f}, {17, -1.5f, 999}}","{{12.9f, -1.15f, 999, .3f}, {12.7f, 1.15f, 999, .3f}, {19, -1.5f, 999}}")
f=f.replace('set(eye, -3.4f, 3.6f, 8.6f); set(fw, 11.5f, -2.6f, -8.8f);','set(eye, -2.0f, 4.4f, 12.5f); set(fw, 9.2f, -3.6f, -12.5f);')
f=f.replace('''        if (!first && page.equals("blackout"))''','''        if (!first && page.endsWith("destruction")) { set(eye, -4.6f, 6.2f, 4.6f); set(fw, 15, -5.2f, -5.2f); }
        if (!first && page.equals("blackout"))''')
i=f.index('        if (!first && page.endsWith("destruction"))'); line=f[i:f.index("\n",i)+1]; f=f.replace(line,"",1); k=f.index("        unit(fw); cross(rt, fw"); f=f[:k]+line+f[k:]
open('SpaceFilm.java','w').write(f)
