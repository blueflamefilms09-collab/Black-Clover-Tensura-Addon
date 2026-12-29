p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
def block(a,b,new):
    global s
    i=s.index(a); j=s.index(b,i); s=s[:i]+new+s[j:]
block('            float dx = x - ax, dy = y - ground, dz = z - az;\n', '            // the cuff that turns round', '''            float kx = ax * 0.9f, ky = y + 0.7f * p, kz = az * 0.9f;      // the bend of the whirlwind between its foot and the limb
            int rows = 8;
            for (int j = 0; j <= rows; j++) {      // its body: a horn of air from the ground over and down onto the limb
                float h = j / (float) rows * grow; bend(ax, ground, az, kx, ky, kz, x, y, z, h);
                float q = (0.05f + 0.42f * h * h) * p;
                for (int c = 0; c <= 8; c++) { float a = c * TAU / 8, cs = cos(a) * q, sn = sin(a) * q; m.node(G[0] + G[3] * cs + G[6] * sn, G[1] + G[4] * cs + G[7] * sn, G[2] + G[5] * cs + G[8] * sn, .5f, .5f, alpha(blend(DARK, GREEN, h), left * 0.5f * smooth(h * 4 + 0.2f) * (1 - 0.6f * smooth((h - 0.8f) * 5)))); }
            }
            m.net(SOFT, false, 9);
            for (int b = 0, nb = m.some(5, 4); b < nb; b++) {      // the bands that wind up it
                int n = m.some(16, 9);
                for (int j = 0; j < n; j++) {
                    float f = j / (n - 1f), h = clamp((b + 0.3f) / nb + 0.24f * (f - 0.4f)) * grow, q = (0.1f + 0.5f * h * h) * p, a = b * 2.5f - spin * 1.2f + f * 4.4f;
                    bend(ax, ground, az, kx, ky, kz, x, y, z, h);
                    float cs = cos(a) * q, sn = sin(a) * q;
                    set(j, G[0] + G[3] * cs + G[6] * sn, G[1] + G[4] * cs + G[7] * sn, G[2] + G[5] * cs + G[8] * sn, (0.07f + 0.14f * h) * p * sin(PI * clamp(f * 0.88f + 0.08f)), 1);
                }
                strip(m, n, 1, DARK, b % 2 == 0 ? MINT : GREEN, b % 2 == 0 ? EDGE : PALE, left);
            }
            float dx = x - kx, dy = y - ky, dz = z - kz, l2 = 1 / Math.max(1e-4f, len(dx, dy, dz)), ex = dx * l2, ey = dy * l2, ez = dz * l2;
            float ux = ey, uy = -ex, uz = 0, l = 1 / Math.max(1e-4f, len(ux, uy, uz)); ux *= l; uy *= l;
            float vx = ey * uz - ez * uy, vy = ez * ux - ex * uz, vz = ex * uy - ey * ux;
''')
sub('    /** Where each cuff holds (ahead, up, side)', '''    /** A point h of the way along a bent line through (b), and two sides square to it: G[0..2] the point, G[3..5] and G[6..8] the sides. */
    private static void bend(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float h) {
        float i = 1 - h, tx = i * (bx - ax) + h * (cx - bx), ty = i * (by - ay) + h * (cy - by), tz = i * (bz - az) + h * (cz - bz), l = 1 / Math.max(1e-4f, len(tx, ty, tz));
        tx *= l; ty *= l; tz *= l;
        float ux = ty, uy = -tx, ul = len(ux, uy, 0); if (ul < 0.01f) { ux = 1; uy = 0; ul = 1; } ux /= ul; uy /= ul;
        G[0] = i * i * ax + 2 * i * h * bx + h * h * cx; G[1] = i * i * ay + 2 * i * h * by + h * h * cy; G[2] = i * i * az + 2 * i * h * bz + h * h * cz;
        G[3] = ux; G[4] = uy; G[5] = 0; G[6] = -tz * uy; G[7] = tz * ux; G[8] = tx * uy - ty * ux;
    }
    /** Where each cuff holds (ahead, up, side)''')
# moon: the sickle smaller and calmer
sub('float up = 2.75f + 0.12f * sin(t * 0.13f);', 'float up = 2.3f + 0.12f * sin(t * 0.13f);')
sub('float q = 0.8f * in * (1 - 0.5f * j * f), u = c * q + 0.22f * j * f * in;', 'float q = 0.55f * in * (1 - 0.5f * j * f), u = c * q + 0.15f * j * f * in;')
sub('m.halo(0, up, 0, 0.3f, 1.6f * in, alpha(MTINT, 0.65f * left));', 'm.halo(0, up, 0, 0.3f, 0.9f * in, alpha(MTINT, 0.4f * left));')
open(p,'w').write(s)
