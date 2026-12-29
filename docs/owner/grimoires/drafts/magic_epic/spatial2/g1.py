import re
s=open('gate/HqGate.java').read()
# one frame for all: where the gate stands and how it is turned, or laid on the ground
s=s.replace('m.eye(0)','vx').replace('m.eye(1)','vy').replace('m.eye(2)','vz')
s=s.replace('m.node(','nod(m, ').replace('m.facing(x, y, z, F)','look(x, y, z)')
s=s.replace('float vx = vx - x, vz = vz - z, l = Math.max(0.01f, len(vx, 0, vz)), sx = -vz / l, sz = vx / l, cx = vx / l * (rz + 0.1f), cz = vz / l * (rz + 0.1f)','float px = vx - x, pz = vz - z, l = Math.max(0.01f, len(px, 0, pz)), sx = -pz / l, sz = px / l, cx = px / l * (rz + 0.1f), cz = pz / l * (rz + 0.1f)')
s=s.replace('vx = vx - x, vy = vy - y, vz = vz - z, d = len(vx, vy, vz), sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx','px = vx - x, py = vy - y, pz = vz - z, d = len(px, py, pz), sx = dy * pz - dz * py, sy = dz * px - dx * pz, sz = dx * py - dy * px')
s=s.replace('Q[i * 5] = x + ax * a + bx * b; Q[i * 5 + 1] = y + ay * a + by * b; Q[i * 5 + 2] = z + az * a + bz * b;','float X = x + ax * a + bx * b, Y = y + ay * a + by * b, Z = z + az * a + bz * b; Q[i * 5] = lies ? ox + Y : ox + X * ca - Z * sa; Q[i * 5 + 1] = lies ? X : Y; Q[i * 5 + 2] = lies ? oz + Z : oz + X * sa + Z * ca;')
s=s.replace('''    static float len(float x''','''    private static float ox, oz, ca = 1, sa, vx, vy, vz; private static boolean lies;
    /** Everything after this stands at (x, z), its face turned by {@code a}; {@code flat} lays it down: then "off its face" is upwards. */
    static void stand(MagicMesh m, float x, float z, float a, boolean flat) { ox = x; oz = z; ca = cos(a); sa = sin(a); lies = flat; float dx = m.eye(0) - x, dz = m.eye(2) - z; vx = flat ? m.eye(1) : dx * ca + dz * sa; vy = flat ? dx : m.eye(1); vz = flat ? dz : dz * ca - dx * sa; }
    private static void nod(MagicMesh m, float x, float y, float z, float u, float v, int c) { if (lies) m.node(ox + y, x, oz + z, u, v, c); else m.node(ox + x * ca - z * sa, y, oz + x * sa + z * ca, u, v, c); }
    private static void look(float x, float y, float z) { float dx = vx - x, dy = vy - y, dz = vz - z, l = Math.max(1e-3f, len(dx, dy, dz)), h = len(dx, 0, dz); dx /= l; dy /= l; dz /= l; float ax = h < 1e-3f ? 1 : dz * l / h, az = h < 1e-3f ? 0 : -dx * l / h; F[3] = ax; F[4] = 0; F[5] = az; F[6] = dy * az; F[7] = dz * ax - dx * az; F[8] = -dy * ax; }
    /** The gates of this drawing, for the step that bends the picture round them: middle x y z, the way it faces x z, half height, half width, its time. */
    static final float[] BENDS = new float[64]; static int bends;
    static float len(float x''')
# finer or coarser
s=s.replace('private static final int SEG = 24, RINGS = 4;','private static final int MOST = 48;\n    private static int SEG = 24, RINGS = 4;')
s=s.replace('O = new float[SEG * 2 + 1]','O = new float[MOST + 1]').replace('O[(i % SEG) * 2]','O[(i % SEG) * MOST / SEG]').replace('O[i % n]','O[(i % n) * MOST / n]')
s=s.replace('O[i] = edge(TAU * i / (SEG * 2), t)','O[i] = edge(TAU * i / MOST, t)')
s=s.replace('{ gate(m, 0, -0.1f, 0, t, dur, 1.42f * p, 1.02f * p, FINRAL); return true; }','{ stand(m, 0, 0, 0, false); gate(m, 0, -0.1f, 0, t, dur, 1.42f * p, 1.02f * p, FINRAL); return true; }')
a=s.index('        size(t, dur, H, W); float cut = '); 
s=s.replace('        size(t, dur, H, W); float cut = smooth(t / 2.2f), rest = dur - t, shut = clamp((rest - 9) / 4.5f); shut = shut * shut; float gone','''        size(t, dur, H, W); body(m, gx, g, gz, t, dur - t, H, W, ink, 1, true);
    }
    /** A small or short gate: the same one with fewer faces, all of it in {@code dur} ticks. */
    static void quick(MagicMesh m, float g, float t, float dur, float H, float W, int[] ink, boolean pulls) { float k = Math.max(1, 34 / dur); SEG = 14; RINGS = 3; size(t * k, dur * k, H, W); body(m, 0, g, 0, t * k, (dur - t) * k, H, W, ink, 0.6f, pulls); SEG = 24; RINGS = 4; }
    /** The gate as wide open as {@link #ry} and {@link #rz} say. */
    static void body(MagicMesh m, float gx, float g, float gz, float t, float rest, float H, float W, int[] ink, float clear, boolean pulls) {
        float cut = smooth(t / 2.2f), shut = clamp((rest - 9) / 4.5f); shut = shut * shut; float gone''')
s=s.replace('        float ax = vx - x; face =','''        if (bends < 8) { int b = bends++ * 8; BENDS[b] = lies ? ox + y : ox + x * ca - z * sa; BENDS[b + 1] = lies ? x : y; BENDS[b + 2] = lies ? oz + z : oz + x * sa + z * ca; BENDS[b + 3] = lies ? 9 : ca; BENDS[b + 4] = sa; BENDS[b + 5] = ry; BENDS[b + 6] = rz; BENDS[b + 7] = t; }
        float ax = vx - x; face =''')
s=s.replace('        ground(m, x, g, z, t, H, W, stand);','        if (pulls) ground(m, x, g, z, t, H, W, stand);').replace('t, 0.45f + 0.55f * calm);','t, clear * (0.45f + 0.55f * calm));').replace('pulled(m, x, y, g, z, t, H, W, stand, ink);','if (pulls) pulled(m, x, y, g, z, t, H, W, stand, ink);')
s=s.replace('private static final int[] FINRAL','static final int[] FINRAL')
s=s.replace('    private static final int DARK','''    /** Black matter (Valtos): the same gate, its cloud and smoke black, a dull violet light in the cut. */
    static final int[] VALTOS = {0xFF8E78BE, 0xFF1C1226, 0xFF24143A, 0xFF4B3D5E, 0xFF2A2036, 0xFF120C1A, 0xFF040206};
    private static final int DARK''')
s=s.replace('new int[4]','new int[4]')
# sheets joined: landscape and grass moved in the kit
s=s.replace('0.262f - v * 0.42f)), blend','0.262f - v * 0.42f)) + 0.25f, blend')
s=s.replace('(288 + 14 * Z) * KX','(32 + 14 * Z) * KX').replace('4, 260, 24, 24','4, 4, 24, 24').replace('4, 260, 8, 8','4, 4, 8, 8')
open('HqGate.java','w').write(s)
