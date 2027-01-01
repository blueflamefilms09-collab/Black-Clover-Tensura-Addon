p='PainterOwnSpells.java'; s=open(p).read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n, (a, s.count(a))
    s=s.replace(a,b)
def cut(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]

# colour splash: a low ragged ring of paint at the foot, twelve sharp spikes of it above
rep("put(m, FILL, 0, by + 1.0f * k, 0, bs, 0.6f, tip, HIGH[0]); }", "put(m, FILL, 0, by + 1.0f * k, 0, bs, 0.6f + hop * 2, tip, HIGH[0]); }")
rep("if (t < 2) put(m, FILL", "put(m, FILL") if False else None
rep("tip, WHITE); if (t < 2) put(m, FILL", "tip, WHITE); put(m, FILL")
cut("        // six ragged sheets of paint", "        // the jet out of the middle", '''        // the splash: twelve spikes of paint, long and short by turns, each throwing its drop on ahead
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12 + 0.35f, c = cos(a), s = sin(a), long_ = i % 2 == 0 ? 1 : 0.55f, far = r * (long_ > 0.9f ? 0.82f : 0.95f) * (0.85f + 0.3f * rnd(i, 1)), high = (long_ > 0.9f ? 3.6f + 1.0f * rnd(i, 2) : 1.5f + 0.8f * rnd(i, 2)) * k;
            float head = e * (0.9f + 0.1f * clamp((t - 7) / 10)), from = tail * head * 0.9f, drop = 3.0f * k * tail * tail;
            if (head - from < 0.04f) continue;
            int n = 9, col = (i / 2 + (i % 2) * 3) % 6;
            for (int j = 0; j < n; j++) {
                float u = j / (n - 1f), f = mix(from, head, u), d = far * f;
                X[j] = c * d; Z[j] = s * d; Y[j] = Math.max(0.08f, 0.1f + high * f * (2.1f - 1.1f * f) - drop * f);
                W[j] = k * long_ * (0.62f * (float) Math.pow(1 - u, 1.6f) + 0.10f + 0.20f * smooth((u - 0.7f) / 0.2f) * smooth((1.04f - u) / 0.14f) - (j == n - 1 ? 0.07f : 0)) * (1 - 0.8f * gone);
            }
            dye(LOW[col], HIGH[col], WHITE); rope(m, n, 7, 1);
            float go = ease((t - 4) / 9), d = far * (head + 0.34f * go), y = Math.max(0.1f, Y[n - 1] + (0.55f * go - drop * 0.4f) * k);
            glob(m, c * d, y, s * d, c * far, high * (0.3f - 0.9f * go), s * far, 0.23f * k * long_ * smooth(e * 2) * (1 - gone), 0.8f, t, i, 7, 1);
            if (i % 2 == 0) splat(m, c * far * 0.9f, 0.04f + 0.004f * i, s * far * 0.9f, r * 0.42f * ease((t - 5 - rnd(i, 4) * 2) / 4) * (1 - gone), i * 1.9f, HIGH[col]);
        }
        // the ragged ring at the foot, every colour running into the next
        float lip = ease((t - 1.5f) / 5) * (1 - smooth((t - 9) / (dur - 11)));
        if (lip > 0.03f) {
            int cols = m.some(48, 30);
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= cols; i++) {
                int w = i % cols; float a = w * TAU / cols + 0.35f, f = j / 4f, tooth = w % 4 == 0 ? 1 : w % 2 == 0 ? 0.55f : 0.3f, d = r * (0.14f + 0.4f * f * (0.6f + 0.4f * e)), y = 0.04f + 1.5f * k * lip * f * f * (0.35f + tooth * f), x = cos(a) * d, z = sin(a) * d;
                dye(LOW[w * 6 / cols], HIGH[w * 6 / cols], WHITE);
                m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, m.eye(0) - x > 0 ? 0.6f : -0.6f, 0.5f, m.eye(2) - z > 0 ? 0.6f : -0.6f, 1));
            }
            m.net(MOON, false, cols + 1);
        }
''')

# the dart's fins are ink all over (white ones looked like a cross from behind)
# the slide: a trough with glossy rims, not a flat strip
cut("    private void glossSlide(", "        // the push off, and the spray where he stops", '''    private void glossSlide(MagicMesh m, float t, float dur, float L, float p) {
        float head = L * ease(t / 3.5f), tail = L * smooth((t - 6) / (dur - 6)) * 0.9f, gone = smooth((t - dur + 4) / 4), k = p;
        if (head - tail > 0.3f) {
            int n = m.some(26, 10), across = 11;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, x = mix(tail, head, u), end = smooth((x - tail) / 1.4f + 0.2f) * smooth((head - x) / 0.9f + 0.45f), w = 1.55f * k * (0.35f + 0.65f * end) * (1 - 0.5f * gone), bend = 0.5f * sin(x * 0.55f) * sin(PI * clamp(x / L)), rim = k * (1.15f + 0.5f * sin(x * 1.1f - t * 0.9f)) * end * (1 - gone);
                for (int j = 0; j < across; j++) { float v = j * 2f / (across - 1) - 1, q = v * v; m.node(x, -0.94f + rim * q * q, bend + v * w, 0.4f, 0.4f, blend(marble(x, v, t), j == 0 || j == across - 1 ? WHITE : 0xFF0C1E60, j == 0 || j == across - 1 ? 0.85f : 0.35f * q)); }
            }
            m.net(MOON, false, across);
            // the two rims, thick and shining, that run over into a curl at the front
            for (int s = -1; s <= 1; s += 2) {
                int q = 18; for (int i = 0; i < q; i++) { float u = i / (q - 1f), x = mix(tail, head, u), end = smooth((x - tail) / 1.4f + 0.2f) * smooth((head - x) / 0.9f + 0.45f), w = 1.55f * k * (0.35f + 0.65f * end) * (1 - 0.5f * gone), bend = 0.5f * sin(x * 0.55f) * sin(PI * clamp(x / L)), rim = k * (1.15f + 0.5f * sin(x * 1.1f - t * 0.9f)) * end * (1 - gone); X[i] = x; Y[i] = -0.92f + rim; Z[i] = bend + s * w; W[i] = (0.06f + 0.12f * sin(PI * clamp(u * 0.9f + 0.05f))) * k * (1 - gone); }
                dye(s < 0 ? 0xFF00808E : 0xFFB0146A, s < 0 ? 0xFF60F0F8 : 0xFFFF6CB8, WHITE); rope(m, q, 6, 1);
            }
            // the gloss: hard white gleams that race along it
            for (int i = 0, q = m.some(5, 3); i < q; i++) { float f = frac(t * 0.11f + i / (float) q), x = mix(tail, head, f), z = (rnd(i, 2) - 0.5f) * 1.5f * k; m.streak(STREAK, true, x - 1.3f, -0.82f, z, 1.9f, 0, 0, 0.11f, alpha(WHITE, 0), alpha(WHITE, 0.95f * (1 - gone))); }
            for (int i = 0; i < 3; i++) { float z = (i - 1) * 0.9f * k; m.streak(STREAK, false, mix(tail, head, 0.15f), i == 1 ? 0.6f : 0.15f, z, (head - tail) * 0.75f, 0, 0, 0.06f, alpha(0xFF9CE8FF, 0), alpha(WHITE, 0.9f * (1 - gone))); }
        }
''')

# wet paint strands: long thin necks
rep("W[j] = k * (0.24f - 0.2f * u) * pinch * (1 - gone) + (j == 0 ? 0.22f * k : j == 1 ? 0.06f * k : 0); }", "float v = (1 - u) * (1 - u); W[j] = k * (0.3f * v * v + 0.045f + 0.08f * u * u * u * u) * (0.5f + 0.5f * pinch) * (1 - gone); }")

# the wave: foam that curls sideways, so that it shows from behind, and white lines down its back
cut("    /** A claw of foam", "    private void azureWave(", '''    /** A claw of foam: a tapering finger that curls forward, aside and down, from x y z, starting at this angle. */
    private static void claw(MagicMesh m, float x, float y, float z, float a0, float aside, float size, float left) {
        if (size < 0.03f || left < 0.04f) return;
        for (int q = 0; q < 7; q++) { float f = q / 6f, a = a0 + 2.9f * f * f, step = size * 0.21f; m.point(x, y, z, 0.26f * size * (1 - f) + 0.008f, alpha(q == 0 ? SKY : FOAM, left)); x += cos(a) * step * (1 - 0.6f * Math.abs(aside)); z += cos(a) * step * aside * 1.3f; y -= sin(a) * step - 0.04f * size; }
        m.ribbon(MOON, false, 0, 0.5f);
        stone(m, x, y - 0.1f * size, z, 0.1f * size * left, aside * 7, 2, SKY, FOAM);
    }
''')
rep("claw(m, ex - 0.2f * j * k, ey + 0.3f * j * k, u * wide + (j - 1) * 0.22f, -0.4f - 0.55f * j + 0.25f * sin(t * 0.5f + i + j), (1.05f - 0.22f * j) * k, 1 - gone);", "claw(m, ex - 0.2f * j * k, ey + 0.3f * j * k, u * wide + (j - 1) * 0.22f, -0.4f - 0.55f * j + 0.25f * sin(t * 0.5f + i + j), (j - 1) * 0.3f, (1.05f - 0.22f * j) * k, 1 - gone);")
rep("claw(m, foot + (qx + lag) * k, ground + qy, u * wide, -1.5f + 0.3f * sin(t * 0.6f + i * 2), (0.9f + 0.5f * (i % 2)) * k, 1 - gone);", "claw(m, foot + (qx + lag) * k, ground + qy, u * wide, -1.25f + 0.25f * sin(t * 0.6f + i * 2), (i % 2 == 0 ? 1 : -1) * 0.75f, (1.0f + 0.5f * (i % 2)) * k, 1 - gone);")
rep("claw(m, foot + (qx - 0.9f) * k, ground + qy, side * (wide + 0.04f), -1.1f + 0.3f * j, (0.7f + 0.15f * j) * k, 1 - gone);", "claw(m, foot + (qx - 0.9f) * k, ground + qy, side * (wide + 0.04f), -1.1f + 0.3f * j, side * 0.35f, (0.7f + 0.15f * j) * k, 1 - gone);")
rep("            // the claws of foam: hanging", '''            // white lines of the print that follow the water up its back and over
            for (int i = 0; i < 6; i++) {
                float u = -0.82f + i * 0.33f, body = 1 - 0.34f * u * u * u * u - 0.1f * u * u, lag = -0.9f * u * u, g = grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k, top = 0.55f + 0.25f * rnd(i, 6), start = 0.12f + 0.2f * rnd(i, 7);
                for (int j = 0; j < 9; j++) { float f = j / 8f, s = mix(start, top, f); curl(CURL, s, g, crash); m.point(foot + (qx + lag) * k - 0.07f, ground + qy + 0.1f, u * wide + 0.3f * sin(f * 3.4f + i) * (u < 0 ? -1 : 1), (0.02f + 0.11f * f * f) * k, alpha(blend(SKY, FOAM, f), 1 - gone)); }
                m.ribbon(MOON, false, 0, 0.5f);
                curl(CURL, top, g, crash); claw(m, foot + (qx + lag) * k - 0.1f, ground + qy + 0.1f, u * wide + 0.3f * sin(3.4f + i) * (u < 0 ? -1 : 1), -1.2f, u < 0 ? -0.85f : 0.85f, 0.75f * k, 1 - gone);
            }
            // the claws of foam: hanging''')
rep("private static final float[] CURL = {-3.4f, 0.02f, -2.3f, 0.4f,", "private static final float[] CURL = {-2.7f, 0.02f, -2.0f, 0.45f,")
rep("private static final float[] INNER = {-3.4f, 0, -2.3f, 0,", "private static final float[] INNER = {-2.7f, 0, -2.0f, 0,")

# the spark: a star of flat rays, a taller zigzag
cut("    private void star(", "    private void spark(MagicMesh m", '''    private void star(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.03f) return;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + t * 0.42f, l = r * (i % 2 == 0 ? 1.7f : 0.95f) * (1 + 0.16f * sin(t * 1.9f + i * 2)), c = cos(a), d = sin(a);
            m.point(x - 0.12f, y, z, r * 0.3f, 0xFFFFE8A0); m.point(x, y + d * l * 0.45f, z + c * l * 0.45f, r * 0.17f, i % 2 == 0 ? RED : FLARE); m.point(x, y + d * l, z + c * l, 0.006f, i % 2 == 0 ? DARKRED : RED);
            m.ribbon(MOON, false, 0, 0.5f);
        }
        thorn(m, x, y, z, r * 1.2f, 0, 0, r * 0.26f, RED, FLARE);
        m.halo(x, y, z, 0.4f, r * 1.9f, alpha(0xFFFF5A20, 0.65f)); m.light(x - 0.2f, y, z, r * 0.36f, 0xFFFFE080, 1);
    }
''')
rep("o = 0.7f * k * smooth((x - 0.9f) / 2) * smooth((head - x) / 1.2f + 0.1f), aside = 1.2f * (1 - smooth(x / Math.max(4, L * 0.9f))); X[i] = x; Y[i] = zig * o; Z[i] = zag * o + aside; W[i] = 0.27f * k", "o = 0.9f * k * smooth((x - 0.9f) / 2) * smooth((head - x) / 1.2f + 0.1f), aside = 0.3f + 1.0f * (1 - smooth(x / Math.max(4, L * 0.9f))); X[i] = x; Y[i] = zig * o; Z[i] = zag * o * 0.6f + aside; W[i] = 0.2f * k")
rep("if (head < L - 0.2f) star(m, head, 0, 1.2f * side, 1.1f * k * smooth(t / 2 + 0.3f), t);", "if (head < L - 0.2f) star(m, head, 0, 0.3f + side, 1.15f * k * smooth(t / 2 + 0.3f), t);")

# ink darts stay a little to the side all the way
rep("dy = -0.1f * side, dz = 1.3f * side;", "dy = -0.1f * side, dz = 0.35f + side;")

# gallery: further apart
rep("float a = (i - 2) * 0.66f", "float a = (i - 2) * 0.8f")
open(p,'w').write(s)
m=open('models.py').read()
a="box(b, c * r * .5, s * r * .5 - .5, z, r, 1.0, l, 'ink' if i < 3 else 'white', art='impasto' if i == 3 else 'flow'"
assert a in m
m=m.replace(a,"box(b, c * r * .5, s * r * .5 - .5, z, r, 1.0, l, 'ink' if i < 3 else 'gilt', art='plate' if i == 3 else 'flow'")
open('models.py','w').write(m)
