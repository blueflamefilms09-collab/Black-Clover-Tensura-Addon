import re
L=open('HqSpatial.java').read().split('\n')
def find(p,a=0):
    for i in range(a,len(L)):
        if p in L[i]: return i
    raise SystemExit('missing '+p)
def swap(name,new,doc=True):
    """replace a whole method (with the comment above it)"""
    i=find('private static void '+name+'(MagicMesh'); j=i
    if L[i].rstrip().endswith('}') and L[i].count('{')==L[i].count('}'): j=i
    else:
        d=0
        for j in range(i,len(L)):
            d+=L[j].count('{')-L[j].count('}')
            if d==0: break
    k=i-1
    while L[k].strip().startswith(('/**','*')) and doc: k-=1
    L[k+1:j+1]=new.strip('\n').split('\n')
s='\n'.join(L)
s=s.replace('STEEL = 0xFF1B4B61, ICE = 0xFF8FDCF0;','STEEL = HqGate.INDIGO, ICE = HqGate.HAIR;                                 ').replace('ABYSS = 0xFF07131C','ABYSS = 0xFF0C0718')
L=s.split('\n')
# --- the long hole
swap('bore','''
    /** The hole wiped into the air: straight clean sides along the stroke and a round end, one outline. {@code more} grows it for the rim that is drawn first; {@code grit} 0..3 = the static in it, below 0 plain colour. */
    private static void bore(MagicMesh m, float more, float head, float open, int c, int c1, int grit) {
        int tex = grit < 0 ? SOFT : HqGate.OWN, sides = c == c1 ? 2 : 3; float cell = grit * 128 + 64;
        for (int i = 0; i <= CUTS; i++) {
            int a = Math.max(0, i - 1), b = Math.min(CUTS, i + 1); float dx = CX[b] - CX[a], dy = CY[b] - CY[a], dz = CZ[b] - CZ[a], ex = m.eye(0) - CX[i], ey = m.eye(1) - CY[i], ez = m.eye(2) - CZ[i];
            float X = dy * ez - dz * ey, Y = dz * ex - dx * ez, Z = dx * ey - dy * ex, w = CR[i]; w = (w < 0.01f ? 0 : w + more) / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)); if (Y > 0) w = -w; float u = (cell - 62 + 124 * Math.abs((i / 3f) % 2 - 1)) / 1024;
            for (int j = 0; j < sides; j++) { float s = sides == 2 ? 1 - 2 * j : 1 - j; m.node(CX[i] + X * w * s, CY[i] + Y * w * s, CZ[i] + Z * w * s, grit < 0 ? 0.5f : u, grit < 0 ? 0.5f : (576 - 62 * s) / 1024, sides == 2 ? c : j == 0 ? c : j == 1 ? blend(c, c1, 0.75f) : c1); }
        }
        m.net(tex, false, sides); if (head < 0.03f || open <= 0.01f) return;
        m.facing(CX[CUTS], 0, 0, SEE); int n = m.some(18, 10); float r = head + more; for (int i = 0; i <= n; i++) { float g = PI * i / n, u = -cos(g), h = sin(g); for (int j = 0; j < sides; j++) { float v = sides == 2 ? 1 - 2 * j : 1 - j, H = h * v * Math.max(more, r * open); m.node(CX[CUTS] + SEE[3] * u * r + SEE[6] * H, SEE[7] * H, SEE[5] * u * r + SEE[8] * H, grit < 0 ? 0.5f : (cell + 62 * u) / 1024, grit < 0 ? 0.5f : (576 - 62 * h * v) / 1024, sides == 2 ? c : j == 0 ? c : j == 1 ? blend(c, c1, 0.75f) : c1); } } m.net(tex, false, sides);
    }''')
i=find('float e = 0.030f + 0.030f * hot; bore(m, e * 2.1f'); j=find('// the air falls back into the gap'); 
L[i:j]=['        float e = 0.030f + 0.030f * hot; for (int o = 3; o > 0; o--) bore(m, e * 1.6f + (0.05f + 0.07f * hot) * o, head, end, alpha(HqGate.HAZE, 0.26f), alpha(HqGate.HAZE, 0.26f), -1);',
 '        bore(m, e * 1.6f, head, end, STEEL, STEEL, -1); bore(m, e * 0.45f, head, end, ICE, ICE, -1); bore(m, 0, head, end, 0xFF0A0714, 0xFF4A4258, -1); bore(m, 0, head, end, alpha(0xFF6A5E8C, 0.6f), HqGate.GRIT, (int) (t / 1.6f) & 3);']
s='\n'.join(L).replace('0.018f + 0.016f * r, 0, i % 3 == 0 ? WHITE : STEEL, i % 3 == 0 ? ICE : VOID','0.018f + 0.016f * r, 0, i % 3 == 0 ? WHITE : STEEL, i % 3 == 0 ? ICE : STEEL').replace('0.040f, 0, i % 3 == 0 ? WHITE : STEEL, i % 3 == 0 ? ICE : VOID','0.040f, 0, i % 3 == 0 ? WHITE : STEEL, i % 3 == 0 ? ICE : STEEL')
# trench: clean cut, dark earth at the bottom
a=s.index('private static void trench('); b=s.index('/** How wide the bore'); T=s[a:b].replace('VOID','0xFF17141A').replace('flat(m, x, y + 0.006f, z, WHITE)','flat(m, x, y + 0.006f, z, ICE)').replace('z + nz * w, ICE)','z + nz * w, STEEL)'); s=s[:a]+T+s[b:]
a=s.index('private static void wipe('); b=s.index('/** Archangel\'s Annihilation, one'); s=s[:a]+s[a:b].replace('j < 0 ? VOID : STEEL','j < 0 ? HqGate.HOLE : HqGate.GRIT')+s[b:]
L=s.split('\n')
# annihilation: the wall
i=find('for (int o = 0; o < 4; o++) { float e = (0.030f + 0.03f * hot)'); L[i:i+2]=['''        int grit = (int) (t / 1.6f) & 3; for (int o = 0; o < 5; o++) { float e = (0.030f + 0.03f * hot) * (o == 0 ? 5 : o == 1 ? 1.8f : o == 2 ? 0.6f : 0); for (int i = 0; i <= 8; i++) { float f = i / 8f, x = mix(x0, x1, f), g = (x - x0) / Math.max(1, len - x0), top = H * (float) Math.pow(g, 0.75f) * shut, foot = -Math.min(1.45f, 0.2f + 4.5f * g) * shut, u = (grit * 128 + 2 + 124 * Math.abs((i / 2f) % 2 - 1)) / 1024;
            if (o < 4) { int c = o == 0 ? alpha(HqGate.HAZE, 0.45f) : o == 1 ? STEEL : o == 2 ? ICE : HqGate.HOLE; flat(m, x, Math.max(-1.45f, foot - e), 0, c); flat(m, x, top + e, 0, o == 3 ? 0xFF0A0714 : c); } else { m.node(x, foot, 0, u, 638f / 1024, HqGate.GRIT); m.node(x, top, 0, u, 514f / 1024, alpha(0xFF8A7EB0, 0.7f)); } } m.net(o == 4 ? HqGate.OWN : SOFT, false, 2); }'''.lstrip('\n')]
swap('threefold','''
    /** What the three strokes have cut loose is taken away: three round bites land in one place, one after the other, and run together into one hole; then they shrink to points in the same order. */
    private static void threefold(MagicMesh m, float t, float dur, float p) {
        float g = -1.45f, all = 1 - smooth((t - 12) / 5); HqGate.floor = g + 0.03f; HqGate.scoop(m, 0, g, 0, 1.30f * p * ease(t / 1.4f), 0.42f, 1 - all, 1 - smooth(t / 5));
        for (int pass = 0; pass < 2; pass++) for (int k = 0; k < 3; k++) { float a = t - 0.9f * k, w = 1.35f + 2.09f * k, r = 0.80f * p * ease(a / 1.2f) * (1 - smooth((a - 9) / 3.2f)); if (a < 0) continue; m.facing(0, 0, 0, SEE); float u = cos(w) * 0.50f * p, v = sin(w) * 0.42f * p; HqGate.bite(m, SEE[3] * u, 0.25f * p + v, SEE[5] * u, r, t, 3 * k, 1 - smooth(a / 4), pass); }
        HqGate.floor = -99; rush(m, 0, 0.3f * p, 0, 1.4f * p, t - 8.5f, m.some(22, 11), 161, g + 0.03f);
        for (int k = 0; k < 3; k++) { float q = (t - 11.6f - 0.9f * k) / 5; if (q <= 0 || q >= 1) continue; float w = 1.35f + 2.09f * k; m.facing(0, 0, 0, SEE); float u = cos(w) * 0.50f * p, v = 0.25f * p + sin(w) * 0.42f * p; snap(m, SEE[3] * u, v, SEE[5] * u, 0.8f * p * (1 - q), 0.3f + k, 0.05f * (1 - q)); }
    }''')
swap('guard','''
    /** The space round him guards itself: round bites blink open about him, grey static in a thin violet edge, and close to a point and open somewhere else. First a clean line runs out over the ground and shows how far they reach. */
    private static void guard(MagicMesh m, float t, float dur, float r) {
        float end = clamp((dur - t) / 8), q = t / 11; if (q < 1) for (int o = 0; o < 2; o++) { float R = 5 * ease(q), w = (o == 0 ? 0.16f : 0.030f) * (1 - q * q); int n = m.some(40, 24); for (int i = 0; i <= n; i++) { float a = TAU * i / n; flat(m, cos(a) * (R - w), 0.03f, sin(a) * (R - w), o == 0 ? alpha(STEEL, 0) : ICE); flat(m, cos(a) * (R + w * 0.4f), 0.03f, sin(a) * (R + w * 0.4f), o == 0 ? STEEL : ICE); } m.net(SOFT, false, 2); }
        for (int i = 0; i < 6; i++) {
            float every = 17 + 9 * rnd(i, 171), k = (t + 30 * rnd(i, 172)) / every, step = (float) Math.floor(k), c = (k - step) * every; int s = i + 9 * (int) step; float a = TAU * i / 6 + 2.1f * step + 0.9f * rnd(s, 173), R = r * (first ? 1.8f : 1.15f + 0.45f * rnd(s, 175)), y = first ? 0.35f + 0.35f * rnd(s, 174) : 0.45f + 1.65f * rnd(s, 174), rx = (0.30f + 0.20f * rnd(s, 177)) * end, x = cos(a) * R, z = sin(a) * R;
            float o = ease(c / 1.8f) * (1 + 0.18f * sin(PI * clamp(c / 4))) * ease((t + 0.3f) / 3) * (1 - smooth((c - every * 0.62f) / 1.8f)), last = c - every * 0.62f - 1.5f; HqGate.bite(m, x, y, z, rx * o, t, s & 15, 1 - smooth(c / 4), -1);
            for (int j = 0; j < 3 && o > 0.4f; j++) { float g = TAU * rnd(s + 7 * j, 178) + 0.05f * t; m.facing(x, y, z, SEE); float u = cos(g) * rx * 1.45f, v = sin(g) * rx * 1.45f; HqGate.bite(m, x + SEE[3] * u + SEE[6] * v, y + SEE[7] * v, z + SEE[5] * u + SEE[8] * v, rx * o * (0.16f + 0.10f * rnd(s + j, 179)), t, j, 0, 0); }
            if (last > 0 && last < 4) snap(m, x, y, z, rx * 1.1f * (1 - last / 4), 0.4f, 0.030f);
        }
    }''')
swap('swallow','''
    /** An enemy spell came in: a round bite opens wide over it, it is drawn thin and long into the static, and the bite closes on its tail. */
    private static void swallow(MagicMesh m, float t, float dur, float p) {
        float o = ease((t + 0.8f) / 1.5f) * (1 - smooth((t - 5.5f) / 1.6f)), r = 0.80f * p; HqGate.bite(m, 0, 0, 0, r * o, t, 5, 1 - smooth(t / 4), -1); m.facing(0, 0, 0, SEE);
        for (int i = 0; i < 2; i++) { float q = clamp((t - 0.6f * i) / 4.5f), a = 0.5f + (i == 0 ? 0 : 0.8f * (rnd(i, 342) - 0.5f)), d0 = 1.05f * (1 - q), b = a + 1.5f * q, l0 = d0 * d0, l1 = 0.04f, u0 = cos(a) * l0, v0 = sin(a) * l0 * 0.8f; if (q <= 0 || q >= 1) continue; for (int e = 0; e < 2; e++) pull(m, SEE[0] * 0.05f + SEE[3] * u0 + SEE[6] * v0, SEE[1] * 0.05f + SEE[7] * v0, SEE[2] * 0.05f + SEE[5] * u0 + SEE[8] * v0, SEE[0] * 0.05f + SEE[3] * l1 * cos(b), 0, SEE[2] * 0.05f + SEE[5] * l1 * cos(b), (i == 0 ? 0.13f : 0.045f) * (1 - q) * (e == 0 ? 1 : 0.5f), 0.12f * d0, e == 0 ? CLAY : CREAM, e == 0 ? LOAM : WHITE, 5); }
        if (t > 6.2f) snap(m, 0, 0, 0, r * 1.3f * (1 - smooth((t - 6.2f) / (dur - 6.2f))), 0.32f, 0.045f);
    }''')
swap('shootdown','''
    /** The way of one of the three balls: from its side of him in one long loop to the foe. 0 height, 1 sideways. */
    private static float loop(int k, float x, float far, int what) { float f = clamp(x / far), h = sin(PI * f), r = 0.35f + 0.25f * k; return what == 0 ? ROWY[k] * (1 - f) + h * r * sin(6.5f * f + 2.1f * k) : ROWZ[k] * (1 - f) + h * (r * cos(6.5f * f + 2.1f * k) + 0.6f * (k == 0 ? 0.3f : k == 1 ? -1 : 1)); }
    /** Archangel Shootdown, from before the elf: three rose balls in dark violet light, from the left, the right and above the hand, fly in loops and meet at the foe, 1.6 blocks a tick; their thin violet trails stay a while. */
    private static void shootdown(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.min(len, 16);
        for (int k = 0; k < 3; k++) {
            float x0 = first ? 1.9f : 0.8f, raw = 1.0f + 1.6f * (t - 0.5f * k), x = Math.min(len, Math.max(raw, x0)), b = Math.max(x0, raw - 13), left = 1 - smooth((raw - len) / 16);
            if (x - b > 0.4f && left > 0.02f) for (int o = 0; o < 2; o++) { for (int i = 0, n = 18; i <= n; i++) { float f = i / (float) n, u = mix(b, x, f); m.point(u, loop(k, u, far, 0), loop(k, u, far, 1), (o == 0 ? 0.075f : 0.022f) * p * (0.15f + 0.85f * f), o == 0 ? alpha(HqGate.HAZE, 0.75f * left * f) : alpha(blend(STEEL, ICE, f), left)); } edge(m); }
            if (raw < len + 1) { float u = x - 0.4f, dx = x - u, dy = loop(k, x, far, 0) - loop(k, u, far, 0), dz = loop(k, x, far, 1) - loop(k, u, far, 1), l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); HqGate.rose(m, x, loop(k, x, far, 0), loop(k, x, far, 1), 0.34f * p * ease((t + 0.6f - 0.3f * k) / 1.5f), t, 350 + 9 * k, -dx / l, -dy / l, -dz / l); }
        }
        if (!first && t < 5) wipe(m, t, true);
    }''')
swap('struck','''
    /** It hits: in three jolts three round pieces are gone out of the place of the foe and run together into one hole as big as a man. It stands, then the pieces close, the lowest first. */
    private static void struck(MagicMesh m, float t, float dur, float p) {
        for (int pass = 0; pass < 2; pass++) for (int k = 0; k < 3; k++) { float a = t + 0.5f - 1.3f * k, r = p * (0.44f - 0.05f * k) * ease(a / 1.2f) * (1 - smooth((t - 12 - 1.5f * k) / 3.5f)); if (a > 0) { m.facing(0, 0, 0, SEE); float u = p * (k == 0 ? -0.10f : k == 1 ? 0.14f : -0.06f); HqGate.bite(m, SEE[3] * u, p * (0.40f * k - 0.42f), SEE[5] * u, r, t, 2 * k, 1 - smooth(a / 5), pass); } }
        for (int k = 0; k < 3; k++) { float q = (t - 15 - 1.5f * k) / 4; if (q > 0 && q < 1) snap(m, 0, p * (0.40f * k - 0.42f), 0, 0.5f * p * (1 - q), 0.3f + k, 0.04f); } m.facing(0, 0, 0, SEE);
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float q = (t - 1.2f * (i % 3)) / 6; if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 364)) / n, d = p * (0.62f + 0.8f * ease(q)), e = 0.6f * (1 - q); pull(m, SEE[3] * cos(a) * d + SEE[6] * sin(a) * d, SEE[7] * sin(a) * d, SEE[5] * cos(a) * d + SEE[8] * sin(a) * d, SEE[3] * cos(a) * (d + e) + SEE[6] * sin(a) * (d + e), SEE[7] * sin(a) * (d + e), SEE[5] * cos(a) * (d + e) + SEE[8] * sin(a) * (d + e), 0.06f * (1 - q), 0, STEEL, i % 2 == 0 ? WHITE : ICE, 2); }
    }''')
i=find('for (int k = 0; k < 4; k++) { float f = q - 0.09f * (k + 1), g = f - 0.10f;'); L[i]='''            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 10; k++) { float f = Math.max(0, q - 0.045f * (10 - k)); m.point(len * f, high(f), side * 4 * f * (1 - f), r * (o == 0 ? 0.55f : 0.10f) * k / 10f, o == 0 ? alpha(HqGate.HAZE, 0.05f * k) : alpha(ICE, 0.09f * k)); } edge(m); }'''
i=find('hollow(m, len * q, high(q)'); L[i]='''            HqGate.bite(m, len * q, high(q), side * 4 * q * (1 - q), 0.80f * r, t, (int) (len * 7.3f) % 9, 0.5f, -1); }'''
swap('fallen','''
    /** Where it falls: a round piece is gone out of the foe's place and out of the ground. The part in the air sinks into the bowl, then the ground rises and is whole. */
    private static void fallen(MagicMesh m, float t, float dur, float p) {
        float g = -0.97f, in = ease((t + 0.5f) / 1.5f), down = smooth((t - 4.5f) / 5), r = 3.7f * p * in; HqGate.scoop(m, 0, g, 0, r * 1.15f * (1 - 0.25f * smooth((t - 14) / 6)), 0.62f, smooth((t - 11) / 8.5f), 1 - smooth(t / 9));
        if (down < 0.99f) { HqGate.floor = g + 0.03f; HqGate.bite(m, 0, g + r * mix(0.42f, -0.75f, down), 0, r * 1.05f, t, 6, 1 - smooth(t / 3), -1); HqGate.floor = -99; }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float q = (t - 0.6f * rnd(i, 384)) / (8 + 4 * rnd(i, 385)); if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 386)) / n, d = r * (1.25f + 0.25f * q), y = g + 0.06f + 1.6f * q * (1 - q) * rnd(i, 387), k = 0.10f * (1 - q), u = t * 0.4f + i; int c = soil(i % 3 == 0 ? ROCK : LOAM, 0.9f); m.node(cos(a) * d - k * cos(u), y, sin(a) * d - k * sin(u), 0.1f, 0.1f, c); m.node(cos(a) * d + k * sin(u), y + k, sin(a) * d - k * cos(u), 0.12f, 0.1f, c); m.node(cos(a) * d - k * sin(u), y + k * 0.3f, sin(a) * d + k * cos(u), 0.1f, 0.12f, bright(c, 0.7f)); m.node(cos(a) * d + k * cos(u), y + k, sin(a) * d + k * sin(u), 0.12f, 0.12f, bright(c, 0.7f)); m.net(KIT, false, 2); }
    }''')
open('HqSpatial.java','w').write('\n'.join(L))
f=open('film.sh').read().replace('work/hq_spatial;','work/hq_spatial2;').replace('$D/*.java $M','$D/*.java $M').replace('scale=1280:720','scale=${SIZE:-854:480}'); 
f=f.replace('for i in 1 2 3; do exec 9>$M/lock$i; flock -n 9 && break; [ $i = 3 ] && flock 9; done','if [ "$2" = still ]; then exec 9>$M/lock4; flock 9; else exec 8>$M/gate; flock 8; while :; do for i in 1 2 3; do exec 9>$M/lock$i; flock -n 9 && break 2; done; sleep 1; done; exec 8>&-; fi')
open('film.sh','w').write(f)
