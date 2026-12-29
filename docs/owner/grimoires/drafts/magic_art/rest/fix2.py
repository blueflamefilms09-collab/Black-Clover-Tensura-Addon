p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
def block(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]

# ---- gale: the sword is seen; two sheets of wind thrown wide at the launch
sub('GALE.draw(m, head + 0.2f, y, 0, 0.11f * p', 'GALE.draw(m, head - 1.9f, y, 0, 0.078f * p')
sub('left * smooth(f * 3) * 0.95f)); }', 'left * smooth(f * 3) * (layer == 0 ? 0.5f : 0.6f))); }')
sub('        // the mass of wind that goes on into what it strikes\n', '''        // the launch: two great sheets of wind thrown off to the sides
        if (t < 10) for (int s = -1; s <= 1; s += 2) slash(m, 2.4f + t * 0.16f, -0.1f, s * (1.5f + 0.16f * t) * p, -0.75f, 0.45f * s * s, s * 0.45f, 0.4f, 0.2f, s, 4.0f * p * ease((t + 1) / 3), 0.8f, 0.7f * p, 1 - smooth((t - 4) / 6), EDGE, PALE, MINT, DEEP);
        // the mass of wind that goes on into what it strikes
''')

# ---- gust lane: taller arches that show over the caster
sub('y = ground + 0.1f + 2.55f * p * sin(a)', 'y = ground + 0.1f + 3.3f * p * sin(a)') if False else None
sub('ground + 0.1f + 2.55f * p * sin(a), W * cos(a), 0.17f * p', 'ground + 0.1f + 3.4f * p * sin(a), W * 1.15f * cos(a), 0.26f * p')

# ---- the breaker: thinner body so it reads as air, not water; a fainter ripple
sub('e * (j == 1 || j == 2 ? 0.88f : 1) * smooth', 'e * (j == 1 || j == 2 ? 0.66f : j == 3 || j == 4 ? 0.74f : 1) * smooth')
sub('m.wave(0, ground + 0.08f, 0, 0, 1, 0, len * 1.05f, clamp(t / 13), PALE);', 'm.wave(0, ground + 0.08f, 0, 0, 1, 0, len * 1.05f, clamp(t / 13), alpha(PALE, 0.45f));')

# ---- whirlwind: four real funnels of turning arcs, staked well apart
sub('{0f, 0.45f, 0.62f, 0.5f, 2.5f, 0f, 0.45f, -0.62f, -0.5f, -2.5f, 0f, -0.62f, 0.3f, -2.0f, 1.3f, 0f, -0.62f, -0.3f, 2.0f, -1.3f}', '{0f, 0.45f, 0.65f, 0.6f, 3.0f, 0f, 0.45f, -0.65f, -0.6f, -3.0f, 0f, -0.62f, 0.32f, -2.4f, 1.7f, 0f, -0.62f, -0.32f, 2.4f, -1.7f}')
block('            // the whirlwind: a point boring', '            // the cuff that turns round', '''            // the whirlwind: a point boring into the ground, its mouth round the limb; turning arcs stacked up it
            float l2 = 1 / Math.max(1e-4f, len(dx, dy, dz)), ex = dx * l2, ey = dy * l2, ez = dz * l2;
            float ux = ey, uy = -ex, uz = 0, l = 1 / Math.max(1e-4f, len(ux, uy, uz)); ux *= l; uy *= l;
            float vx = ey * uz - ez * uy, vy = ez * ux - ex * uz, vz = ex * uy - ey * ux;
            int rows = m.some(8, 5);
            for (int j = 0; j <= rows; j++) { float h = j / (float) rows; m.ring(len(dx, dy, dz) * h * grow, (0.04f + 0.4f * h * h) * p, alpha(blend(DARK, GREEN, h), left * 0.45f * smooth(h * 4 + 0.2f) * (1 - 0.6f * smooth((h - 0.8f) * 5)))); }
            m.turned(SOFT, false, ax, ground, az, dx, dy, dz, 12, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int b = 0, nb = m.some(7, 5); b < nb; b++) {
                float h = (b + 0.6f) / nb * grow, q = (0.1f + 0.48f * h * h) * p; int n = m.some(14, 8);
                for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = b * 2.4f - spin * 1.2f + f * 4.6f; set(j, ax + dx * h + (ux * cos(a) + vx * sin(a)) * q + ex * 0.12f * f, ground + dy * h + (uy * cos(a) + vy * sin(a)) * q + ey * 0.12f * f, az + dz * h + (uz * cos(a) + vz * sin(a)) * q + ez * 0.12f * f, (0.06f + 0.11f * h) * p * sin(PI * clamp(f * 0.88f + 0.08f)), 1); }
                strip(m, n, 1, DARK, b % 2 == 0 ? MINT : GREEN, b % 2 == 0 ? EDGE : PALE, left);
            }
''')

# ---- needle: flies in from beside the shoulder so it is seen from behind
block('        float head = Math.min(len + 0.6f, 3.0f + 3.6f * t)', '        // the muzzle: three arms', '''        float head = Math.min(len + 0.6f, 3.0f + 3.6f * t), left = env(t, 1, dur, 6), gone = smooth((t - 7) / 4), spin = t * 1.5f;
        float sl = 1 / Math.max(3, len - 2), zk = 1.6f * p * sl, yk = 0.9f * p * sl;      // the line runs in from beside the shoulder to the aim
''')
sub('set(j, 2.1f + 0.8f * f, y + sin(a) * q, cos(a) * q,', 'set(j, 2.1f + 0.8f * f, -0.2f + yk * (len - 2.5f) + sin(a) * q, zk * (len - 2.5f) + cos(a) * q,')
block('        // the needle: a sharp point', '        // the little tornado that stands', '''        // the needle: a sharp point, a slim body, the eye at its end
        float nx = head, back = Math.min(5.5f, head - 1.2f), a = left * (1 - gone), mid = nx - back * 0.45f, ahead = back * 0.45f + 0.9f, rear = back * 0.55f;
        if (a > 0.03f && back > 0.3f) {
            float my = -0.2f + yk * Math.max(0, len - mid), mz = zk * Math.max(0, len - mid);
            point3(m, mid, my, mz, ahead, -yk * ahead, -zk * ahead, 0.28f * p, 0.24f * p, 0.15f, 1, 6, spin, GREEN, EDGE, a);
            point3(m, mid, my, mz, -rear, yk * rear, zk * rear, 0.24f * p, 0.24f * p, 0.2f, 1, 6, spin, DEEP, PALE, a);
            float ex = nx - back - 0.3f, ey = -0.2f + yk * Math.max(0, len - ex), ez = zk * Math.max(0, len - ex);
            for (int plane = 0; plane < 2; plane++) { int n = m.some(16, 10); for (int j = 0; j < n; j++) { float g = TAU * j / (n - 1); set(j, ex + cos(g) * 0.55f, ey + (plane == 0 ? sin(g) * 0.28f : 0), ez + (plane == 1 ? sin(g) * 0.28f : 0), 0.07f * p, 1); } strip(m, n, 1, DEEP, PALE, EDGE, a); }
            float hy = -0.2f + yk * Math.max(0, len - head), hz = zk * Math.max(0, len - head), from = Math.max(1.6f, head - 8);
            m.halo(head, hy, hz, 0.3f, 0.8f * p, alpha(PALE, 0.6f * a));
            m.streak(SOFT, true, from, -0.2f + yk * Math.max(0, len - from), zk * Math.max(0, len - from), head - from, -yk * (head - from), -zk * (head - from), 0.12f * p, alpha(MINT, 0), alpha(EDGE, 0.9f * a));
        }
        // the drill: three threads of wind wound tight at the point and opening behind
        for (int k = 0; k < 3; k++) {
            float tail = Math.max(1.8f, head - 9.5f), front = head + 0.3f; int n = m.some(36, 18);
            if (front - tail < 0.6f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(front, tail, f), R = (0.14f + 1.2f * (float) Math.sqrt(f)) * p, g = k * TAU / 3 + x * 1.7f - spin, far = Math.max(0, len - x); set(i, x, -0.2f + yk * far + sin(g) * R, zk * far + cos(g) * R, 0.2f * p * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }
            strip(m, n, 1, DARK, GREEN, k == 0 ? EDGE : PALE, left * (1 - smooth((t - 11) / 8)));
        }
        // the bore it leaves: rings that widen after it has gone by
        for (int i = 0; i < 6; i++) {
            float x = 4.0f + (len - 4.5f) * i / 5.4f, born = (x - 3.0f) / 3.6f, o = clamp((t - born) / 13), far = Math.max(0, len - x);
            if (t < born || o >= 1) continue;
            for (int k = 0; k < 2; k++) { int n = m.some(12, 7); float R = (1.0f + 0.9f * ease(o)) * p; for (int j = 0; j < n; j++) { float f = j / (n - 1f), g = k * PI + i * 1.1f + t * 0.35f + f * 2.3f, q = R * (0.75f + 0.25f * f); set(j, x, -0.2f + yk * far + sin(g) * q, zk * far + cos(g) * q, 0.22f * p * f * (j == n - 1 ? 0.3f : 1), smooth(f * 2)); } strip(m, n, 1, DARK, i % 2 == 0 ? MINT : GREEN, EDGE, left * (1 - o * o)); }
        }
''')

# ---- photon: the same slant
sub('float x = Math.min(len - 0.2f, 3.2f + 1.6f * t), left = env(t, 0.8f, dur, 3), y = -0.2f;', '''float x = Math.min(len - 0.2f, 3.2f + 1.6f * t), left = env(t, 0.8f, dur, 3);
        float sl = 1 / Math.max(3, len - 2), zk = 1.3f * p * sl, yk = 0.75f * p * sl, y = -0.2f + yk * (len - 2), z = zk * (len - 2);      // fired from beside the shoulder''')
block('            hex(m, 2.0f, y, 0, 1, 0, 0, (0.5f + 1.5f', '    private static void photonHit', '''            hex(m, 2.0f, y, z, 1, 0, 0, (0.5f + 1.5f * ease(o)) * p, 0.12f * p * (1 - o), PI / 6, GOLD, WARM, 1 - o * o);
            hex(m, 2.15f, y, z, 1, 0, 0, (0.3f + 0.8f * ease(o)) * p, 0.08f * p * (1 - o), 0, AMBER, WHITE, 1 - o * o);
            m.streak(SOFT, true, 2.0f, y, z - 2.6f * p * (1 - o * 0.5f), 0, 0, 5.2f * p * (1 - o * 0.5f), 0.09f * p * (1 - o), alpha(GLOW, 0), alpha(GLOW, 0));
            for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, 2.0f, y, z, 0, 0, s * 2.6f * p, 0.13f * p * (1 - o), alpha(WHITE, 1 - o), alpha(GOLD, 0));
            glint(m, 2.0f, y, z, 1.4f * p * (1 - o), t * 0.2f, GLOW, 1);
        }
        // the trail: a hard straight line, gold round white
        float tail = Math.max(1.9f, x - 9), ty = -0.2f + yk * (len - tail), tz = zk * (len - tail), gy = -0.2f + yk * (len - x), gz = zk * (len - x);
        float run = Math.max(0, x - tail - 1.5f);
        m.streak(SOFT, false, tail, ty, tz, run, -yk * run, -zk * run, 0.45f * p, alpha(AMBER, 0), alpha(GOLD, 0.85f * left));
        m.streak(SOFT, true, tail, ty, tz, run + 0.5f, -yk * (run + 0.5f), -zk * (run + 0.5f), 0.16f * p, alpha(GLOW, 0), alpha(WHITE, left));
        // the needle itself
        float cx = x - 0.9f, cy = -0.2f + yk * (len - cx), cz = zk * (len - cx), fore = 2.6f * p, aft = Math.min(2.8f, x - 1.3f) * p;
        point3(m, cx, cy, cz, fore, -yk * fore, -zk * fore, 0.32f * p, 0.26f * p, 0.18f, 1, 4, PI / 4 + t * 0.3f, AMBER, WHITE, left);
        point3(m, cx, cy, cz, -aft, yk * aft, zk * aft, 0.26f * p, 0.26f * p, 0.1f, 1, 4, PI / 4 + t * 0.3f, AMBER, LEMON, left);
        hex(m, cx, cy, cz, 1, -yk, -zk, 0.75f * p, 0.1f * p, t * 0.5f, GOLD, WHITE, left);
        m.halo(x + 0.4f, gy, gz, 0.3f, 1.0f * p, alpha(GLOW, 0.75f * left));
        // the frames of glare it leaves standing
        for (int i = 0; i < 4; i++) {
            float at = 4.6f + (len - 5.6f) * i / 3.2f, born = (at - 3.2f) / 1.6f, a = clamp((t - born) / 8);
            if (t < born || a >= 1 || at > len) continue;
            hex(m, at, -0.2f + yk * (len - at), zk * (len - at), 1, -yk, -zk, (1.0f + 0.6f * ease(a) - 0.08f * i) * p, 0.12f * p * (1 - 0.6f * a), PI / 6 * i + a, GOLD, WARM, (1 - a) * left);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.12f + rnd(i, 1)), at = x - 6 * f, g = i * 2.4f; if (at > 2) m.sprite(SPARK, true, at, -0.2f + yk * (len - at) + sin(g) * (0.3f + 0.7f * f), zk * (len - at) + cos(g) * (0.3f + 0.7f * f), 0.13f * p * (1 - f), g, alpha(WARM, left)); }
    }
''')

# ---- dawn: a standing curtain of morning above the band
sub('        // from the side it is a bar of sunlight with a white heart\n', '''        // the sky that opens above it: rose over orange over gold
        { int n = m.some(20, 10);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(2.2f, head, f), h = (0.55f + 0.75f * smooth(f * 2) + 0.14f * sin(x * 1.1f - t * 0.9f)) * p * up, a = left * smooth(f * 5) * smooth((1 - f) * 6);
                m.node(x, y, 0, .5f, .5f, alpha(GLOW, a * 0.85f)); m.node(x, y + h * 0.4f, 0, .5f, .5f, alpha(ORANGE, a * 0.6f)); m.node(x, y + h * 0.75f, 0, .5f, .5f, alpha(ROSE, a * 0.42f)); m.node(x, y + h, 0, .5f, .5f, alpha(DUSK, 0));
            }
            m.net(SOFT, false, 4);
        }
        // from the side it is a bar of sunlight with a white heart
''')

# ---- protecting light: a greater sword
sub('DWELLER.draw(m, 0, sy, 0, 0.07f * (0.5f + 0.5f * clamp(rise))', 'DWELLER.draw(m, 0, sy, 0, 0.085f * (0.5f + 0.5f * clamp(rise))')
sub('float tip = sy + 3.0f;', 'float tip = sy + 3.7f;')
sub('rise = back(t / 9), sy = 1.9f + 0.55f * rise;', 'rise = back(t / 9), sy = 1.7f + 0.5f * rise;')

# ---- cutting breeze: tilted further so the three show from behind
sub('y = -0.2f + (k == 0 ? 0.55f : -0.1f)', 'y = -0.2f + (k == 0 ? 0.95f : -0.1f)')
sub('roll = k == 0 ? 0.3f : -k * 0.72f;', 'roll = k == 0 ? 0.45f : -k * 1.0f;')

# ---- moon: the sickle high up; the jaws are thin dark bands set with great white teeth that cross as they close
sub('float up = 1.9f + 0.12f * sin(t * 0.13f);', 'float up = 2.75f + 0.12f * sin(t * 0.13f);')
sub('float q = 0.52f * in * (1 - 0.5f * j * f), u = c * q + 0.14f * j * f * in;', 'float q = 0.8f * in * (1 - 0.5f * j * f), u = c * q + 0.22f * j * f * in;')
sub('m.halo(0, up, 0, 0.3f, 1.1f * in,', 'm.halo(0, up, 0, 0.3f, 1.6f * in,')
block('            // the jaw: a half hoop hinged', '            box(m, s * R * hx, ground + 0.16f', '''            // the jaw: a flat iron-blue band hinged on the ground, a pale rim outside
            int n = m.some(22, 12);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = PI * f, w = 0.3f * p;
                for (int j = 0; j < 4; j++) {
                    float q = R + (j == 0 ? 0.07f : j == 1 ? 0 : j == 2 ? -w * 0.55f : -w), along = q * cos(a), o = Math.max(0, q * sin(a)), side = s * o * cp;
                    m.node(along * hx - side * hz, ground + o * sp, along * hz + side * hx, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MDARK : j == 2 ? MDARK : NIGHT, left));
                }
            }
            m.net(MOON, false, 4);
            // its teeth: long white fangs standing straight out of the band towards the other jaw
            for (int i = 0; i < 7; i++) {
                float a = PI * (i + 0.75f + 0.25f * s) / 8.0f, q = R - 0.14f * p, along = q * cos(a), o = q * sin(a), side = s * o * cp, x = along * hx - side * hz, y = ground + o * sp, z = along * hz + side * hx;
                float h = (0.8f + 0.45f * sin(a)) * p * (i % 2 == 0 ? 1.15f : 0.8f), iy = cp * h, iside = -s * sp * h;      // square to the band
                point3(m, x, y, z, -iside * hz, iy, iside * hx, 0.24f * p, 0.14f * p, 0.04f, 0.15f, 4, a, MTINT, WHITE, left);
            }
''')
open(p,'w').write(s)
