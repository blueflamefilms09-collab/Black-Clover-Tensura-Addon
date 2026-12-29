s=open('HqSpatial.java').read()
def r(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:110]); s=s.replace(a,b)
i=s.index("float h = ease((t - 0.8f - late) / 1.5f), b = back * back;"); j=s.index("\n",i)
s=s[:i]+"float h = ease((t - 0.8f - late) / 1.5f) * (1 - back); if (h > 0.02f) { stab(m, x, y, z, x + dx * h, y + dy * h, z + dz * h, 0.24f * p, SOOT, SMUT); stab(m, x + dx * h * 0.25f, y + dy * h * 0.25f + 0.05f, z + dz * h * 0.25f, x + dx * h * 0.97f, y + dy * h * 0.97f + 0.01f, z + dz * h * 0.97f, 0.035f * p, ASH, PALE); } }"+s[j:]
r("back = smooth((t - 2.6f) / 3.4f);","back = smooth((t - 4) / 2.6f);")
r("(i + 0.55f * rnd(i + s, 251)) / 4 + len","(i + 0.95f * rnd(i + s, 251)) / 4 + len"); r("dy = 0.30f * (rnd(i + s, 255) - 0.5f) - y, dz = -z * 1.25f;","dy = 0.9f * (rnd(i + s, 255) - 0.5f) - y, dz = 0.9f * (rnd(i + s, 258) - 0.5f) - z;")
r("    /** Myriad Black, one of five:",'''    /** A spike, broad where it comes out and sharp at its end, turned to the eye. */
    private static void stab(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int c0, int c1) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; for (int i = 0; i <= 4; i++) { float f = i / 4f, x = x0 + dx * f, y = y0 + dy * f, z = z0 + dz * f, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, X = dy * ez - dz * ey, Y = dz * ex - dx * ez, Z = dx * ey - dy * ex, k = w * (i == 0 ? 0.6f : 1.15f * (1 - f)) / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)); int c = blend(c0, c1, f); flat(m, x - X * k, y - Y * k, z - Z * k, c); flat(m, x + X * k, y + Y * k, z + Z * k, c); } m.net(SOFT, false, 2);
    }
    /** Myriad Black, one of five:''')
r("open = smooth((t - 4.5f) / 8);","open = first ? ease((t - 0.6f) / 3.4f) : smooth((t - 4.5f) / 8);")
open('HqSpatial.java','w').write(s)
