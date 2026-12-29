p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
def method(name, new):
    """replace a whole method (from its signature line to the next blank-line-closed brace)"""
    global s
    i=s.index('    private static void '+name+'('); j=s.index('\n    }\n',i)+7; s=s[:i]+new+s[j:]

# ---- cutting breeze: thick bright sickles that show from behind
method('breeze', r'''    private static void breeze(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 2.2f + 1.8f * t), left = env(t, 0.8f, dur, 3);
        for (int k = -1; k <= 1; k++) {
            float z = k * (1.45f + 0.09f * x) * p, y = -0.2f + (k == 0 ? 0.55f : -0.1f), born = back((t + 1.2f) / 3), turn = k * 0.3f, roll = k == 0 ? 0.3f : -k * 0.72f;
            float fx = cos(turn), fz = sin(turn), sx = -fz * cos(roll), sy = sin(roll), sz = fx * cos(roll), nx = -sy * fz, ny = sz * fx - sx * fz, nz = sy * fx, R = 1.35f * p * born;
            int n = m.some(18, 10);
            for (int i = 0; i <= n; i++) {      // the blade: a sickle with a ridge, white at its edge, dark behind
                float u = i / (float) n, th = 3.0f * (u - 0.5f), c = cos(th), sn = sin(th), f = (float) Math.pow(Math.max(0, sin(PI * u)), 0.8f), w = 0.78f * p * f;
                for (int j = 0; j < 5; j++) {
                    float q = R - w * (j == 0 || j == 4 ? 0 : j == 2 ? 1 : 0.34f), h = (j == 1 ? 0.17f : j == 3 ? -0.17f : 0) * p * f;
                    if (j == 4) q = R - w * 0.02f;
                    m.node(x - fx * R + (fx * c + sx * sn) * q + nx * h, y + sy * sn * q + ny * h, z - fz * R + (fz * c + sz * sn) * q + nz * h, .5f, .5f, alpha(j == 0 || j == 4 ? WHITE : j == 2 ? DARK : j == 1 ? MINT : GREEN, left));
                }
            }
            m.net(SOFT, false, 5);
            m.halo(x - fx * 0.3f, y, z, 0.3f, 1.1f * p * born, alpha(MINT, 0.3f * left));
            // behind it the breeze: a waving line that ends in a curl
            int c = m.some(30, 18); float lead = x - 0.7f * p, run = Math.min(3.8f * p, lead - 1.4f);
            if (run < 0.4f) continue;
            for (int i = 0; i < c; i++) {
                float f = i / (c - 1f), wave = sin(f * 5.5f + k * 2 - t * 0.5f) * 0.22f * p, bx = lead - run * Math.min(1, f / 0.6f), by = y + wave, bz = z - (k * 0.07f) * run * f;
                if (f > 0.6f) { float g = (f - 0.6f) / 0.4f * TAU * 0.95f, q = 0.62f * p * (1 - 0.55f * (f - 0.6f) / 0.4f), cx = lead - run, side = k == 0 ? 1 : k; bx = cx - sin(g) * q; by = y + sin(3.3f + k * 2 - t * 0.5f) * 0.22f * p + q * (1 - cos(g)) * 0.75f; bz = z - (k * 0.07f) * run * 0.6f + side * q * (1 - cos(g)) * 0.55f; }
                set(i, bx, by, bz, 0.2f * p * (1 - 0.6f * f), 1 - 0.45f * f);
            }
            strip(m, c, 1, DARK, MINT, EDGE, left);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {      // leaves tumbling along
            float f = frac(t * 0.08f + rnd(i, 1)), at = x - 4.5f * f, a = i * 2.4f + t * 0.5f, q = (0.9f + 1.4f * f) * p;
            if (at < 2) continue;
            int col = alpha(i % 2 == 0 ? 0xFFB9E84A : 0xFF4FA23A, left * (1 - f * f));
            m.streak(LEAF, false, at, sin(a) * q * 0.6f - 0.2f, cos(a) * q, 0.42f * cos(a * 2), 0.22f * sin(a), 0.42f * sin(a * 2), 0.2f, col, col);
        }
        if (t < 8) for (int k = -1; k <= 1; k += 2) slash(m, 2.0f, -0.1f, k * 1.7f * p, 1, 0.2f, k * 0.35f, 0, k * 0.4f, k, 2.8f * p * ease((t + 1) / 3), 0.6f, 0.4f * p, 1 - t / 8, EDGE, PALE, MINT, GREEN);
    }
''')

# ---- whirlwind: four tornadoes out of the ground, one on each limb
sub('whirl(m, x, y, z, 1, 0, 0, 0.42f * p * ease(t / 3), 0.5f, t * 1.4f + i, left);', 'whirl(m, x, y, z, 1, 0, 0, 0.72f * p * ease((t + 1) / 3), 0.8f, t * 1.4f + i, left);')
sub('0.16f * p * g, g); }\n            strip(m, n, 1, DEEP, MINT, EDGE, left);', '0.3f * p * g, g); }\n            strip(m, n, 1, DEEP, MINT, EDGE, left);')
sub('z = sz * (0.9f + 1.2f * bow) * p * mix(1, 0.6f, go), y = sy * (0.5f + 0.5f * bow)', 'z = sz * (1.2f + 1.2f * bow) * p * mix(1, 0.55f, go), y = sy * (0.75f + 0.5f * bow)')
i=s.index('    /** Where the four cuffs hold'); j=s.index('    // ================================================================ Killing Kakara')
s=s[:i]+r'''    /** Where each cuff holds (ahead, up, side) and where its whirlwind stands on the ground (ahead, side). */
    private static final float[] LIMB = {0f, 0.45f, 0.62f, 0.5f, 2.5f, 0f, 0.45f, -0.62f, -0.5f, -2.5f, 0f, -0.62f, 0.3f, -2.0f, 1.3f, 0f, -0.62f, -0.3f, 2.0f, -1.3f};
    private static void limbs(MagicMesh m, float t, float dur, float p) {
        float left = env(t, 2, dur, 10), ground = -1.05f;
        for (int i = 0; i < 4; i++) {
            float x = LIMB[i * 5] * p, y = LIMB[i * 5 + 1] * p, z = LIMB[i * 5 + 2] * p, ax = LIMB[i * 5 + 3] * p, az = LIMB[i * 5 + 4] * p, grow = ease((t - i * 1.2f) / 8), spin = t * 0.85f * (i % 2 == 0 ? 1 : -1) + i * 1.7f;
            if (grow <= 0) continue;
            y += 0.05f * sin(t * 0.9f + i * 2);
            float dx = x - ax, dy = y - ground, dz = z - az;
            // the whirlwind: a point boring into the ground, wide where it grips the limb
            int rows = m.some(10, 6);
            for (int j = 0; j <= rows; j++) { float h = j / (float) rows; m.ring(len(dx, dy, dz) * h * grow, (0.05f + 0.36f * h * h) * p, alpha(blend(DARK, GREEN, h), left * 0.8f * smooth(h * 6 + 0.2f))); }
            m.turned(SOFT, false, ax, ground, az, dx, dy, dz, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
            axes(dx, dy, dz);      // any two sides of it
            float ux = dy, uy = -dx, uz = 0; if (Math.abs(ux) + Math.abs(uy) < 0.01f) { ux = 1; }
            float l = 1 / Math.max(1e-4f, len(ux, uy, uz)); ux *= l; uy *= l; uz *= l;
            float l2 = 1 / Math.max(1e-4f, len(dx, dy, dz)), ex = dx * l2, ey = dy * l2, ez = dz * l2, vx = ey * uz - ez * uy, vy = ez * ux - ex * uz, vz = ex * uy - ey * ux;
            for (int b = 0; b < 3; b++) {      // the stripes wound up it
                int n = m.some(20, 12);
                for (int j = 0; j < n; j++) {
                    float f = j / (n - 1f), h = f * grow, a = b * TAU / 3 + f * 8 - spin, q = (0.08f + 0.4f * h * h) * p;
                    set(j, ax + dx * h + (ux * cos(a) + vx * sin(a)) * q, ground + dy * h + (uy * cos(a) + vy * sin(a)) * q, az + dz * h + (uz * cos(a) + vz * sin(a)) * q, (0.05f + 0.1f * f) * p * (j == n - 1 ? 0.3f : 1), smooth(f * 6 + 0.3f));
                }
                strip(m, n, 1, DARK, b == 0 ? PALE : MINT, EDGE, left);
            }
            // the cuff that turns round the limb
            float shut = back((t - 3 - i * 1.2f) / 6), open = 1 + 1.6f * (1 - ease((t - 3 - i * 1.2f) / 6));
            if (shut > 0) for (int k = 0; k < 2; k++) {
                float q = (0.33f + 0.09f * k) * p * open; int n = m.some(16, 9);
                for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = spin * (1.3f + 0.2f * k) + k * PI + f * TAU * 0.85f; set(j, x + (ux * cos(a) + vx * sin(a)) * q + ex * k * 0.1f, y + (uy * cos(a) + vy * sin(a)) * q + ey * k * 0.1f, z + (uz * cos(a) + vz * sin(a)) * q + ez * k * 0.1f, 0.14f * p * f * (j == n - 1 ? 0.3f : 1), smooth(f * 2)); }
                strip(m, n, 1, DARK, MINT, WHITE, left * clamp(shut));
            }
            m.sprite(SMOKE, false, ax, ground + 0.15f, az, 0.5f * p * grow, t * 0.1f + i, alpha(0xFFDCEFE2, 0.6f * left));
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f, q = (0.35f + 0.4f * rnd(i, 2)) * p; m.streak(RIBBON, true, cos(a) * q, ground + 2.6f * f * p, sin(a) * q, 0, 0.8f, 0, 0.045f, alpha(MINT, 0), alpha(EDGE, left * sin(PI * f))); }
        if (t < 12) m.wave(0, ground + 0.1f, 0, 0, 1, 0, 2.8f * p, t / 12, PALE);
    }

'''+s[j:]

# ---- kakara: heavier blades and a great crossed stroke at the start
sub('float L = (3.6f + 0.6f * rnd(s * 4 + b, 3)) * p * draw', 'float L = (4.4f + 0.7f * rnd(s * 4 + b, 3)) * p * draw')
sub('0.55f * p, 0.46f * p * (1 - 0.5f * fly)', '0.7f * p, 0.8f * p * (1 - 0.5f * fly)')
sub('        for (int s = 0; s < 3; s++) {      // the three places', '''        if (t < 9) for (int s = -1; s <= 1; s += 2) slash(m, 2.2f + 0.4f * s + t * 0.15f, -0.2f, 0, 0, s * 0.62f, 0.78f, 0.25f, 0.78f, -s * 0.62f, 4.6f * p * ease((t + 0.7f) / 2.5f), 0.8f, 0.55f * p, 1 - smooth((t - 4) / 5), EDGE, PALE, MINT, DARK);
        for (int s = 0; s < 3; s++) {      // the three places''')

# ---- needle: a wound pinwheel at the muzzle, a wider drill, a bore of turning arcs, a taller end tornado
a=s.index('        // the muzzle: rings of wind'); b=s.index('        // the needle: a sharp point')
s=s[:a]+'''        // the muzzle: three arms of wind wound tight into the needle's root
        float wind = 1 - smooth((t - 4) / 6);
        if (wind > 0.03f) for (int i = 0; i < 3; i++) {
            int n = m.some(22, 12); float R = (2.5f - 1.3f * ease(t / 8)) * p * ease((t + 1) / 2);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = i * TAU / 3 + f * 3.6f + spin * 0.45f, q = R * (1 - 0.85f * f); set(j, 2.1f + 0.8f * f, y + sin(a) * q, cos(a) * q, 0.3f * p * sin(PI * clamp(0.12f + 0.8f * f)), 1); }
            strip(m, n, 1, DARK, MINT, EDGE, left * wind);
        }
'''+s[b:]
sub('R = (0.12f + 0.85f * (float) Math.sqrt(f)) * p', 'R = (0.14f + 1.2f * (float) Math.sqrt(f)) * p')
sub('0.14f * p * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }\n            strip(m, n, 1, DARK, GREEN, k == 0 ? EDGE : PALE, left * (1 - smooth((t - 9) / 7)));', '0.2f * p * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }\n            strip(m, n, 1, DARK, GREEN, k == 0 ? EDGE : PALE, left * (1 - smooth((t - 11) / 8)));')
sub('point3(m, nx - back * 0.45f, y, 0, back * 0.45f + 0.7f, 0, 0, 0.19f * p, 0.17f * p', 'point3(m, nx - back * 0.45f, y, 0, back * 0.45f + 0.9f, 0, 0, 0.28f * p, 0.24f * p')
sub('point3(m, nx - back * 0.45f, y, 0, -back * 0.55f, 0, 0, 0.17f * p, 0.17f * p', 'point3(m, nx - back * 0.45f, y, 0, -back * 0.55f, 0, 0, 0.24f * p, 0.24f * p')
sub('m.wave(x, y, 0, 1, 0, 0, (0.8f + 1.0f * o) * p, clamp(0.25f + o * 0.75f), MINT);', '''for (int k = 0; k < 2; k++) { int n = m.some(12, 7); float R = (1.0f + 0.9f * ease(o)) * p; for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = k * PI + i * 1.1f + t * 0.35f + f * 2.3f, q = R * (0.75f + 0.25f * f); set(j, x, y + sin(a) * q, cos(a) * q, 0.22f * p * f * (j == n - 1 ? 0.3f : 1), smooth(f * 2)); } strip(m, n, 1, DARK, i % 2 == 0 ? MINT : GREEN, EDGE, left * (1 - o * o)); }''')
sub('high = 3.1f * p * ease(u / 6)', 'high = 3.9f * p * ease(u / 6)')
sub('(0.14f + 0.75f * h * h) * p * grow', '(0.18f + 1.15f * h * h) * p * grow')
sub('R = (0.18f + 0.8f * h * h) * p * grow', 'R = (0.22f + 1.22f * h * h) * p * grow')
sub('(0.07f + 0.13f * h) * p * sin', '(0.1f + 0.18f * h) * p * sin')
sub('m.turned(SOFT, false, x, -1.45f, 0, 0, 1, 0, 18,', 'm.turned(SOFT, false, x, -1.45f, 0, 0, 1, 0, 14,')

# ---- gale: the sword leads clearly
sub('GALE.draw(m, head - 0.9f, y, 0, 0.088f * p', 'GALE.draw(m, head + 0.2f, y, 0, 0.11f * p')
sub('tip = head + (layer == 0 ? 2.1f : 1.4f)', 'tip = head + (layer == 0 ? 1.6f : 0.9f)')
sub('x = mix(head + 2.0f, tail - 0.4f, f)', 'x = mix(head + 1.5f, tail - 0.4f, f)')

# ---- the breaker: ribs of spray down its back
sub('        float go = ease(t / 11), R = 1.5f + (len - 1.6f) * go;\n', '''        float go = ease(t / 11), R = 1.5f + (len - 1.6f) * go, H0 = 2.9f * p * smooth(0.25f + t / 6) * (1 - 0.55f * smooth((t - 11) / 8)), e0 = left * (1 - smooth((t - 13) / 7));
        for (int i = 0, n = m.some(18, 10); i < n; i++) {      // streaks that run up its back to the lip
            float f = (i + 0.5f) / n, a = arc * (2 * f - 1), taper = (float) Math.pow(Math.max(0, sin(PI * clamp(0.04f + 0.92f * f))), 0.45f), c = cos(a), sn = sin(a), run = frac(t * 0.09f + rnd(i, 9));
            for (int j = 0; j < 6; j++) { float g = clamp(run * 0.7f + j * 0.1f), at = 1 + 3.99f * g; int k = (int) at; float u = at - k, q = Math.max(0.6f, R + mix(WQ[k], WQ[k + 1], u) * p * (0.55f + 0.45f * go)) - 0.06f; m.point(c * q, ground + mix(WH[k], WH[k + 1], u) * H0 * taper + 0.07f, sn * q, 0.075f * p * sin(PI * (j + 0.5f) / 6), alpha(i % 3 == 0 ? WHITE : PALE, e0 * sin(PI * (j + 0.5f) / 6))); }
            m.ribbon(RIBBON, true, 1, 0.1f);
        }
''')

# ---- photon: a heavier needle
sub('point3(m, x - 0.9f, y, 0, 2.3f * p, 0, 0, 0.2f * p, 0.17f * p', 'point3(m, x - 0.9f, y, 0, 2.6f * p, 0, 0, 0.32f * p, 0.26f * p')
sub('point3(m, x - 0.9f, y, 0, -Math.min(2.6f, x - 1.3f) * p, 0, 0, 0.17f * p, 0.17f * p', 'point3(m, x - 0.9f, y, 0, -Math.min(2.8f, x - 1.3f) * p, 0, 0, 0.26f * p, 0.26f * p')
sub('x - tail - 1.5f, 0, 0, 0.3f * p', 'x - tail - 1.5f, 0, 0, 0.45f * p')
sub('x - tail - 1.0f, 0, 0, 0.1f * p', 'x - tail - 1.0f, 0, 0, 0.16f * p')
sub('(0.75f + 0.55f * ease(a) - 0.08f * i) * p, 0.085f * p', '(1.0f + 0.6f * ease(a) - 0.08f * i) * p, 0.12f * p')
sub('0.52f * p, 0.07f * p, t * 0.5f', '0.75f * p, 0.1f * p, t * 0.5f')

# ---- dawn: a taller bar seen from the side, stronger shafts
sub('m.streak(SOFT, false, 1.9f, y, 0, head - 1.9f, 0, 0, 0.3f * W, alpha(ORANGE, left), alpha(GLOW, 0.9f * left));', '''m.streak(SOFT, false, 1.9f, y, 0, head - 1.9f, 0, 0, 0.62f * W, alpha(ORANGE, left), alpha(ORANGE, left));
        m.streak(SOFT, false, 1.9f, y + 0.05f, 0, head - 1.9f, 0, 0, 0.36f * W, alpha(GLOW, left), alpha(GLOW, left));''')
sub('0.13f * W, alpha(WHITE, left), alpha(WHITE, left));', '0.22f * W, alpha(WHITE, left), alpha(WHITE, left));')
sub('h = (1.6f + 1.5f * rnd(i, 2)) * p * a', 'h = (2.2f + 1.6f * rnd(i, 2)) * p * a')
sub('z * 0.55f, 0.24f * p, alpha(i % 3 == 0 ? ROSE : GLOW, 0.85f * e)', 'z * 0.55f, 0.46f * p, alpha(i % 3 == 0 ? ROSE : i % 3 == 1 ? ORANGE : GLOW, e)')
sub('z * 0.4f, 0.08f * p', 'z * 0.4f, 0.15f * p')

# ---- protecting light: the sword lower so it is seen, bigger shields
sub('rise = back(t / 9), sy = 2.5f + 1.0f * rise;', 'rise = back(t / 9), sy = 1.9f + 0.55f * rise;')
sub('0.042f * p * back((t - k) / 7)', '0.058f * p * back((t - k) / 7)')
sub('q = (1.05f + 1.4f * (1 - come)) * p, x = cos(a) * q', 'q = (1.2f + 1.4f * (1 - come)) * p, x = cos(a) * q')

# ---- moon trap: a sickle moon hangs over the pool; the jaws stand at a slant so both views see them
sub('        // the two hinges: what will snap\n', '''        // a sickle moon hanging over the middle
        float up = 1.9f + 0.12f * sin(t * 0.13f);
        m.facing(0, up, 0, G);
        for (int i = 0, n = m.some(16, 9); i <= n; i++) {
            float g = (i * 2f / n - 1) * 2.1f, f = cos(g / 2.1f * PI / 2), c = cos(g), sn = sin(g);
            for (int j = 0; j < 3; j++) { float q = 0.52f * in * (1 - 0.5f * j * f), u = c * q + 0.14f * j * f * in; m.node(G[3] * u + G[6] * sn * q, up + G[7] * sn * q, G[5] * u + G[8] * sn * q, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MTINT : MDARK, left)); }
        }
        m.net(MOON, false, 3);
        m.halo(0, up, 0, 0.3f, 1.1f * in, alpha(MTINT, 0.65f * left));
        // the two hinges: what will snap
''')
sub('h = (0.55f + 0.2f * (i % 2)) * in;', 'h = (0.85f + 0.3f * (i % 2)) * in;')
method('trapShut', r'''    private static void trapShut(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 8) / 8), ground = -1.0f, R = 2.25f * p, snap = back(t / 4.5f), shut = 0.12f + 1.22f * snap, hx = 0.707f, hz = 0.707f;      // the hinge line, on a slant to the look
        for (int s = -1; s <= 1; s += 2) {
            float cp = cos(shut), sp = sin(shut);
            // the jaw: a half hoop hinged on the ground that swings up and over
            int n = m.some(22, 12);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = PI * f, w = 0.36f * p * (0.45f + 0.55f * sin(a));
                for (int j = 0; j < 4; j++) {
                    float along = (R - w * (j - 1) * 0.8f) * cos(a), o = Math.max(0, (R - w * (j - 1)) * sin(a)), side = s * o * cp;
                    m.node(along * hx - side * hz, ground + o * sp, along * hz + side * hx, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MTINT : j == 2 ? MDARK : NIGHT, left));
                }
            }
            m.net(MOON, false, 4);
            // its fangs, turned in on whoever is caught
            for (int i = 0; i < 7; i++) {
                float a = PI * (i + 0.75f + 0.25f * s) / 8.0f, along = R * cos(a) * 0.96f, o = R * sin(a) * 0.96f, side = s * o * cp, x = along * hx - side * hz, y = ground + o * sp, z = along * hz + side * hx;
                float h = (0.75f + 0.35f * sin(a)) * p * (i % 2 == 0 ? 1.15f : 0.85f), inx = -x, iny = ground + 0.9f * p - y, inz = -z, l = h / Math.max(1e-4f, len(inx, iny, inz));
                point3(m, x, y, z, inx * l, iny * l, inz * l, 0.2f * p, 0.18f * p, 0.1f, 0.5f, 4, a, MDARK, MPALE, left);
            }
            box(m, s * R * hx, ground + 0.16f, s * R * hz, 0.22f * hx, 0, 0.22f * hz, 0, 0.16f, 0, -0.3f * hz, 0, 0.3f * hx, MDARK, MTINT, left);
        }
        disc(m, 0, ground + 0.03f, 0, 0.05f, R, NIGHT, MDARK, 0.6f * left);
        hoop(m, 0, ground + 0.07f, 0, 0, 1, 0, R, 0.07f, 0.04f, 0, 32, MDARK, MPALE, left);
        float c = t - 3.5f;
        if (c > 0) {      // the clap, and the cords of moonlight that hold on
            float o = clamp(c / 9);
            glint(m, 0, ground + R * 0.95f, 0, 1.6f * p * (1 - o), c * 0.2f, MTINT, left);
            ripple(m, 0, ground + 0.12f, 0, 0, 1, 0, 3.5f, o, MPALE);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, q = R * (0.2f + 1.0f * ease(o)) * (0.6f + 0.6f * rnd(i, 1)), y = ground + R * 0.9f * (1 - o * o * rnd(i, 2)); m.sprite(SPARK, true, cos(a) * q * 0.7f, y + sin(a) * 0.4f, sin(a) * q * 0.35f, 0.2f * p * (1 - o), a, alpha(MPALE, left)); }
            for (int k = 0; k < 3; k++) {
                int n = m.some(20, 12); float y = ground + (0.25f + 0.55f * k) * p, q = (0.85f - 0.08f * k) * p * (1 + 0.8f * (1 - ease(c / 5)));
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = t * (k % 2 == 0 ? 0.3f : -0.3f) + k * 2 + f * TAU; set(i, cos(a) * q, y + 0.22f * sin(a) * (k % 2 == 0 ? 1 : -1), sin(a) * q, 0.09f * p, 1); }
                strip(m, n, 1, NIGHT, MTINT, MPALE, left * smooth(c / 3));
            }
            m.halo(0, ground + 1.2f * p, 0, 0, 2.2f * p, alpha(MTINT, 0.6f * (1 - o) * left));
        }
    }
''')

# ---- cloud: a wider wake and a burst of puffs where it gathers
sub('k * 0.85f * p + 0.14f * w, (0.3f - 0.08f * Math.abs(k)) * p * f', 'k * 1.5f * p + 0.14f * w, (0.46f - 0.1f * Math.abs(k)) * p * f')
sub('        PaintFigure.rest();\n        CLOUD.draw', '''        if (t < 16) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, o = ease(t / 14), q = (0.8f + 2.0f * o) * p; m.sprite(SMOKE, false, cos(a) * q, -1.25f + 0.3f * o, sin(a) * q, (0.35f + 0.35f * o) * p, a, alpha(0xFFE8FFF4, 0.85f * (1 - t / 16))); }
        PaintFigure.rest();
        CLOUD.draw''')
open(p,'w').write(s)
