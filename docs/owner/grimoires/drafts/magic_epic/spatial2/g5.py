import re
s=open('HqSpatial.java').read()
# --- domination: a closed box, as in the story
a=s.index('        float cy = 1.0f, r = 2.45f * p * (1 + 0.03f'); b=s.index('        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = (t - 1.2f * rnd(i, 286)) / 4;')
s=s[:a]+'''        float r = 2.45f * p, H = r * 0.74f, tall = 1.62f * r * shutIn * (1 - off), seam = H * 1.15f, jolt = 0.05f * sin(t * 5) * (1 - smooth(t / 6)), lid = smooth((t - 1.2f) / 2) * (1 - smooth((t - 6) / 3)); float a0 = 0.4f;
        for (int k = 0; k < 5; k++) {                                          // four walls out of the ground and a lid: the air itself pressed flat, dark towards its edges, it buckles
            float a = a0 + k * PI / 2, c = cos(a), s = sin(a); if (k == 4 && lid < 0.03f) break; for (int i = 0; i <= 5; i++) for (int j = 0; j <= 4; j++) { float u = i / 2.5f - 1, v = j / 4f, rim = Math.max(Math.abs(u), Math.abs(2 * v - 1)), wave = 0.05f * sin(3.1f * u + 4 * v + t * 0.7f + k) * (1 - rim) + jolt * (1 - rim); int col = alpha(blend(0xFF6C5CB4, INK, rim * rim), (0.16f + 0.58f * rim * rim * rim) * (k == 4 ? lid : 1));
                if (k < 4) { float d = H * (1 + 0.35f * off * v) + wave; flat(m, c * d - s * u * H, 0.02f + v * tall, s * d + c * u * H, col); } else { float x = u * H, z = (2 * v - 1) * H * lid; flat(m, cos(a0) * x - sin(a0) * z, 0.02f + tall + wave, sin(a0) * x + cos(a0) * z, col); } } m.net(SOFT, false, 5); }
        for (int k = 0; k < 4; k++) { float a = a0 + PI / 4 + k * PI / 2, b = a + PI / 2, d = H * 1.414f, D = d * (1 + 0.35f * off); for (int o = 0; o < 2; o++) { float w = (o == 0 ? 0.075f : 0.024f) * (1 - 0.6f * off) * (1 + 0.6f * hot); int c0 = o == 0 ? INK : VIOLET, c1 = o == 0 ? NIGHT : PAPER; if (tall > 0.05f) { pull(m, cos(a) * d, 0, sin(a) * d, cos(a) * D, 0.02f + tall, sin(a) * D, w, 0, c0, c1, 4); pull(m, cos(a) * D, 0.02f + tall, sin(a) * D, cos(b) * D, 0.02f + tall, sin(b) * D, w * (1 - off), 0, c1, c1, 4); } pull(m, cos(a) * d, 0.03f, sin(a) * d, cos(b) * d, 0.03f, sin(b) * d, w * (1 - smooth((t - 9) / 5)), 0, c0, c0, 4); } }
'''+s[b:]
s=s.replace('A clear closed room out of the ground, five hard claws of folded air shut over it, it shivers, then it opens from the top.','Four walls of pressed air rise out of the ground and a lid slides shut over them: a closed box, dark at its edges; it buckles, then it opens from the top.')
# --- red room: no glass; between the doors hangs a thick red haze, closed at the top
s=re.sub(r'Dome\.glass\(m, 0\.95f, dr, close.*?PINK\); float lip','for (int k = 0; k < 3; k++) curtain(m, 0, 0.02f, dr * (0.94f - 0.10f * k), 2.5f * size * 0.72f * close, k == 0 ? -0.62f : -0.75f, (k % 2 == 0 ? 1 : -1) * t * 0.004f + 0.3f * k, 1, k == 0 ? COAL : k == 1 ? GARNET : BLOOD, 0.9f * close); float lip',s)
# --- sphere: no glass; only where one would look along the bend is the air darker
s=re.sub(r'Dome\.glass\(m, cy, R, close.*?PAPER\);','for (int k = 0; k < 2; k++) HqGate.bent(m, 0, cy, 0, R * (1 - 0.05f * k), close * (k == 0 ? 0.55f : 0.35f), k == 0 ? INK : VIOLET);',s)
# --- myriad: small black gates
s=s.replace('            peep(m, x, y, z, 0.42f + 0.18f * rnd(i + s, 256), o, 260 + i + s, -0.4f * dx, -0.4f * dy, -0.4f * dz);','            HqGate.peep(m, x, y, z, 0.42f + 0.18f * rnd(i + s, 256), o, 260 + i + s, t, dx, dy, dz, HqGate.VALTOS);')
s=s.replace('HqGate.stand(m, x, z, 0.5f * (rnd(i, 236) - 0.5f), false); HqGate.quick(m, y, a, 9, 0.42f + 0.18f * rnd(i, 237), 0.30f + 0.10f * rnd(i, 238), HqGate.VALTOS, false);','HqGate.peep(m, x, y + 0.5f, z, 0.50f + 0.15f * rnd(i, 237), smooth(a / 1.6f) * (1 - smooth((a - 6) / 2)), i, t, 1, 0, 0.4f * (rnd(i, 236) - 0.5f), HqGate.VALTOS);')
s=s.replace('for (int i = 0; i < 3; i++) { float f = (i + 0.7f * rnd(i, 233) + 0.3f) / 3.3f,','for (int i = 0; i < 5; i++) { float f = (i + 0.7f * rnd(i, 233) + 0.3f) / 5.3f,')
# --- strike, swap, step
s=s.replace('L = (len + 2.6f) * out','L = (len + 3.4f) * out').replace('(o == 0 ? 0.30f : o == 1 ? 0.19f : 0.09f) * (1 - 0.7f * back)','(o == 0 ? 0.42f : o == 1 ? 0.27f : 0.12f) * (1 - 0.7f * back)').replace('(o == 0 ? 0.55f : 0.22f) * p * (1 - 0.6f * q)','(o == 0 ? 1.3f : 0.6f) * p * (1 - 0.5f * q)')
s=s.replace('go = mine ? smooth(t / 7) : 0; if (mine && t > 8)','go = mine ? t / 10 : 0; if (mine && t > 10)').replace('(0.9f + 3.4f * go) * p, (0.9f + 4.2f * go) * p, 1 - go,','(0.85f + 1.1f * go) * p, (1.05f + 1.6f * go) * p, 0.85f * (1 - go * go),')
open('HqSpatial.java','w').write(s)
g=open('HqGate.java').read()
g=g.replace('(t < 20 ? 1 : 0.62f) * H / 1.42f','(t < 20 ? 1 : 0.62f) * H / 1.42f').replace('for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.7f * rnd(i, 41)) / 12,','int n = SEG == 24 ? 12 : t < 20 ? 8 : H > 1.2f ? 5 : 0; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 41)) / n,').replace('0.020f * (1 - 0.28f * j), ink[2]','0.014f * H * (1 - 0.28f * j), ink[2]')
g=g.replace('rim(m, -0.02f, y, 0, t, -0.05f, 1.1f, 0, 1, s, DARK','rim(m, -0.02f, y, 0, t, 0.30f, 1.4f, 0, 1, s, DARK')
i=g.index('    /** A gate laid flat')
g=g[:i]+'''    /** The smallest gate, for swarms: a ragged hole that looks along (dx, dy, dz), one shell of cloud deep in it, smoke round it. */
    static void peep(MagicMesh m, float x, float y, float z, float r, float open, int seed, float t, float dx, float dy, float dz, int[] ink) {
        if (open < 0.03f) return; float l = Math.max(1e-3f, len(dx, dy, dz)), h = Math.max(1e-3f, len(dx, 0, dz)); dx /= l; dy /= l; dz /= l; h /= l; float ax = -dz / h, az = dx / h, bx = -dy * dx / h, by = h, bz = -dy * dz / h, k = r * (0.75f + 0.25f * open), w = r * 0.78f * open; int n = 14;
        for (int o = 0; o < 5; o++) { float side = dx * (m.eye(0) - x) + dy * (m.eye(1) - y) + dz * (m.eye(2) - z) < 0 ? -1 : 1, off = side * 0.004f * o; for (int i = 0; i <= n; i++) { float a = TAU * i / n, e = edge(TAU * (i % n) / n, 3 * seed + 0.3f * t); for (int j = 0; j < 2; j++) { float f = o < 2 ? j : 1 + (j == 0 ? 0 : o == 2 ? 0.85f : o == 3 ? 0.34f : -0.30f), u = cos(a) * e * f * w + (f > 1 ? cos(a) * (f - 1) * (k - w) : 0), v = sin(a) * e * f * k, s = o == 0 ? 0.5f : o == 1 ? (256 + 250 * f * cos(a + 0.12f * t + seed)) * PX : (o < 4 ? 1 : 2) * i / (float) n + 0.02f * t * (o == 3 ? -1 : 1), q = o == 0 ? 0.5f : o == 1 ? (256 + 250 * f * sin(a + 0.12f * t + seed)) * PX : (j == 0 ? 895 : 769) * PX;
            m.node(x + dx * off + ax * u + bx * v, y + dy * off + by * v, z + dz * off + az * u + bz * v, s, q, o == 0 ? ink[6] : o == 1 ? alpha(j == 0 ? ink[5] : ink[3], 0.9f) : alpha(o == 2 ? ink[1] : ink[0], o == 2 ? 0.8f : 0.75f)); } } m.net(o == 0 ? SOFT : OWN, false, 2); }
    }
    /** Air that is bent into a ball, seen without any glass: only where one looks along the bend is it darker. */
    static void bent(MagicMesh m, float x, float y, float z, float r, float left, int c) { if (left < 0.03f) return; m.facing(x, y, z, F); floor = 0.02f; hoop(m, x, y, z, 0, m.some(30, 18), 0.80f * r, r, alpha(c, 0), alpha(c, left)); hoop(m, x, y, z, 0, m.some(30, 18), r, 1.06f * r, alpha(c, left), alpha(c, 0)); floor = -99; }
'''+g[i:]
open('HqGate.java','w').write(g)
f=open('SpaceFilm.java').read()
f=f.replace('(page.equals("gate_swap") || page.equals("rift_step"))','(page.equals("gate_swap") || page.equals("rift_step") || page.equals("gate_strike"))').replace('set(eye, -1.8f, 3.2f, 9.5f); set(fw, 8.2f, -2.5f, -9.8f); }','set(eye, -1.8f, 3.2f, 9.5f); set(fw, 8.2f, -2.5f, -9.8f); if (page.equals("gate_strike")) { set(eye, 1.6f, 2.6f, 6.4f); set(fw, 5.2f, -1.4f, -6.0f); } }')
open('SpaceFilm.java','w').write(f)
