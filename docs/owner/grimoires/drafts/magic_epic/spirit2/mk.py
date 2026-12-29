import re
p=open('/home/user/Black-Clover-Tensura-Addon/src/main/java/com/newuniverse/nusmp/vfx/client/flow/PaintFigure.java').read()
i=p.index('    static final PaintFigure WAR_GOD'); j=p.index('    private static final float[] Q'); p=p[:i]+p[j:]
p=p.replace('PaintFigure','SpiritFigure').replace('/** A jointed figure of Painting Magic, modelled in Blender ({@code tools/blender/painting_spells.py}), read once.','/** Armour and weapons of the wind spirit, half solid wind, half light: a figure that is brighter where it turns away from the eye, with a second coat of pure light over the faces towards it. Read once.')
p=p.replace('    private SpiritFigure(String name) { this(name, KIT_PAINTING); }\n','')
a=p.index('        for (int i = 0; i < faces; i++) {\n            int o = joint[i] * 12; boolean seen'); b=p.index('    /** Only what hangs on one joint')
p=p[:a]+'''        for (int i = 0; i < faces; i++) {
            int o = joint[i] * 12; boolean seen = false;
            for (int k = 0; k < 4; k++) {
                int v = i * 20 + k * 5; float a = at[v], b = at[v + 1], d = at[v + 2];
                float X = (M[o] * a + M[o + 1] * b + M[o + 2] * d + M[o + 3]) * size, Y = (M[o + 4] * a + M[o + 5] * b + M[o + 6] * d + M[o + 7]) * size, Z = (M[o + 8] * a + M[o + 9] * b + M[o + 10] * d + M[o + 11]) * size;
                float Y2 = Y * ct - Z * st, Z2 = Y * st + Z * ct, left = clamp((to - Y2) / soft) * clamp((Y2 - from) / soft);
                Q[k * 5] = x + X * c + Z2 * s; Q[k * 5 + 1] = y + Y2; Q[k * 5 + 2] = z - X * s + Z2 * c; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; W[k] = left; seen |= left > 0;
            }
            if (!seen) continue;
            if (glow <= 0) { for (int k = 0; k < 4; k++) C[k] = alpha(tone, W[k]); m.face(sheet, false, Q, C); continue; }
            float ax = Q[5] - Q[0], ay = Q[6] - Q[1], az = Q[7] - Q[2], bx = Q[10] - Q[0], by = Q[11] - Q[1], bz = Q[12] - Q[2], dx = Q[15] - Q[0], dy = Q[16] - Q[1], dz = Q[17] - Q[2];
            float nx = ay * bz - az * by + by * dz - bz * dy, ny = az * bx - ax * bz + bz * dx - bx * dz, nz = ax * by - ay * bx + bx * dy - by * dx, vx = m.eye(0) - (Q[0] + Q[10]) / 2, vy = m.eye(1) - (Q[1] + Q[11]) / 2, vz = m.eye(2) - (Q[2] + Q[12]) / 2;
            float look = (nx * vx + ny * vy + nz * vz) / Math.max(1e-9f, len(nx, ny, nz) * len(vx, vy, vz)); if (closed && look < -0.02f) continue;
            float edge = 1 - Math.abs(look); edge *= edge; float run = 0;
            for (int k = 0; k < 4; k++) { run = 0.5f + 0.5f * sin((Q[k * 5 + 1] - y) * 5 - beat); C[k] = alpha(blend(blend(DEEP, 0xFFFFFFFF, 0.62f + 0.30f * run), 0xFFFFFFFF, edge), W[k]); C[k] = mul(C[k], tone); } m.face(sheet, false, Q, C);
            if (look < 0 && closed) continue; float in = look < 0 ? -0.004f : 0.004f, l = in / Math.max(1e-9f, len(nx, ny, nz));
            for (int k = 0; k < 4; k++) { run = 0.5f + 0.5f * sin((Q[k * 5 + 1] - y) * 5 - beat); Q[k * 5] += nx * l; Q[k * 5 + 1] += ny * l; Q[k * 5 + 2] += nz * l; C[k] = alpha(0xFFFFFFFF, W[k] * glow * (0.10f + 0.30f * run * run + 0.65f * edge)); } if (coat) m.face(sheet, true, Q, C);
        }
    }
    private static final float[] W = new float[4];
    /** How the next figures are drawn: strength of the light in them (0 = plain), where the wave of light is that climbs through them, whether every body is closed (its back is not drawn), whether there is a second coat. */
    static float glow, beat; static boolean closed, coat = true; static int DEEP = 0xFF5FBE62;
    private static int mul(int a, int b) { return a & 0xFF000000 | (a >> 16 & 255) * (b >> 16 & 255) / 255 << 16 | (a >> 8 & 255) * (b >> 8 & 255) / 255 << 8 | (a & 255) * (b & 255) / 255; }
    private static float len(float a, float b, float c) { return (float) Math.sqrt(a * a + b * b + c * c); }
'''+p[b:]
open('SpiritFigure.java','w').write(p)
W=open('../hq_wind/HqWind.java').read().replace('PaintFigure','SpiritFigure'); S=open('../hq_wind/WindStage.java').read().replace('PaintFigure','SpiritFigure')
def r(a,b,n=1):
    global W
    assert W.count(a)==n,(W.count(a),a[:90]); W=W.replace(a,b)
r('"wind_sword_zephyr"','"spirit_item_zephyr"'); r('"wind_poleaxe"','"spirit_item_boreas"')
r('PLAIN = new SpiritFigure("wind_plain_sword", KIT);','PLAIN = new SpiritFigure("wind_plain_sword", KIT), HALF = new SpiritFigure("spirit_crown_half", KIT), RING = new SpiritFigure("spirit_crown_ring", KIT), CROSS = new SpiritFigure("spirit_cross", KIT), LONGBOW = new SpiritFigure("spirit_item_euros", KIT);')
# every wind of the four spirits is green
a=W.index('        if (kin < 3 || kin > 4) return c;'); b=W.index('    private static int alpha(int c, float k)')
W=W[:a]+'''        if (kin == 1 || kin == 12) return switch (c) { case INK -> 0xFF1E7A38; case DEEP -> 0xFF2C9447; case PINE -> 0xFF45B254; case GREEN -> 0xFF6BD067; case LEAFY -> 0xFFA6F08A; case PALE -> 0xFFE4FFC0; case AIR -> 0xFFECFFDC; case SAGE -> 0xFFBFEFA8; case SLATE -> 0xFF5DAE62; default -> c; };      // Zephyr: fresh green, no black in it
        if (kin == 2) return switch (c) { case NIGHT -> 0xFF0F5A34; case TEAL -> 0xFF23824A; case COLD -> 0xFF86D07A; case SNOW -> 0xFFF2FFD6; case INK -> 0xFF0F5A34; case DEEP -> 0xFF17683C; case PINE -> 0xFF23824A; case GREEN -> 0xFF4CA85A; case LEAFY -> 0xFF93D877; case AIR -> 0xFFE4F8C0; case SAGE -> 0xFFA9DC94; case SLATE -> 0xFF3F9458; default -> c; };      // Boreas: pale yellow green out of a deep one, as in his picture
        if (kin < 3 || kin > 4) return c; boolean e = kin == 3;
        return switch (c) {
            case INK -> e ? 0xFF3E6A14 : 0xFF07503F; case DEEP -> e ? 0xFF568A1E : 0xFF0C6A54; case PINE -> e ? 0xFF6E9E2A : 0xFF148468; case GREEN -> e ? 0xFF94C23C : 0xFF33AA88; case LEAFY -> e ? 0xFFC6E872 : 0xFF7ADDB6; case PALE -> e ? 0xFFF0FFB8 : 0xFFCDF9E0;
            case AIR -> e ? 0xFFF4FFD8 : 0xFFE0FFF0; case SAGE -> e ? 0xFFBFD98A : 0xFF90D8BC; case SLATE -> e ? 0xFF7EA644 : 0xFF3A927A; case 0xFFB8C23A -> e ? 0xFFB8D040 : 0xFF58C0A0; case 0xFFE6DE6A -> e ? 0xFFE6F07A : 0xFFB0F0D4; default -> c;
        };
    }
'''+W[b:]
# light
a=W.index('    /** A whole player figure in the pose;'); b=W.index('    /** One arm alone, for the eyes')
W=W[:a]+'''    /** A whole player figure in the pose; {@code from}..{@code to} the heights that are there. */
    static void figure(MagicMesh m, SpiritFigure f, float from, float to, float soft) { f.draw(m, P[1], P[0], 0, 0.0625f, PI / 2, 0, from, to, soft, 0xFFFFFFFF); }
    /** Armour of wind: lit from within, with its crown, and the light it throws on the ground and into the air round it. */
    private static void worn(MagicMesh m, SpiritFigure f, SpiritFigure crown, float t, float from, float to, float on) {
        lit(t, 1); SpiritFigure.closed = false; SpiritFigure.coat = (kin == 1 || kin == 4) && !strike; figure(m, f, from, to, 0.30f); SpiritFigure.coat = true; SpiritFigure.closed = true; if (crown != null) { lit(t, 1.2f); figure(m, crown, from, to, 0.30f); } plain();
        float breath = 0.85f + 0.15f * sin(t * 0.16f), side = kin == 1 ? 1 : 0; int hue = kin == 2 ? 0xFF8AE060 : kin == 3 ? 0xFFA0EC58 : kin == 4 ? 0xFF4FE0B0 : 0xFF7CF070;
        m.sign(SOFT, true, 0, 0.03f, -0.25f * side, 0, 1, 0, 1.7f, 0, alpha(hue, 0.34f * on * breath)); m.sprite(SOFT, true, P[1] - 0.25f, P[0] + 1.25f, -0.22f * side, 1.05f, 0, alpha(hue, 0.20f * on * breath)); m.sprite(SOFT, true, P[1] - 0.20f, P[0] + 2.05f, -0.10f * side, 0.55f, 0, alpha(hue, 0.22f * on * breath));
    }
    private static void lit(float t, float k) { SpiritFigure.glow = k * (0.9f + 0.1f * sin(t * 0.16f)); SpiritFigure.beat = t * 0.13f; SpiritFigure.DEEP = kin == 2 ? 0xFF5CB85E : kin == 3 ? 0xFF7CC048 : kin == 4 ? 0xFF4CC49C : 0xFF6CCB66; }
    private static void plain() { SpiritFigure.glow = 0; SpiritFigure.closed = false; }
    /** The wing: one great sail of light, thin and curved like the wing of a dragonfly, with a bright rim, long folds in it and gusts that stream off its back edge; the long cross hangs beside it in the air. k 0 left, 1 right. */
    private static final int LONG = 9;
    private static void sailAt(int k, float u, float v, float s, float t, float on, float thick) {
        float g = k == 0 ? 1 : -1, up = mix(1.16f, 0.72f, s) + 0.05f * sin(t * 0.13f), l = mix(33, 41, s) * on * u, bend = -0.42f * u * u, a = up + bend + 0.03f * sin(t * 0.3f - 3 * u) * u, half = mix(8.2f, 11.5f, s) * on * (0.13f * (1 - u) + 1.32f * (float) Math.pow(u, 0.85f) * (float) Math.sqrt(1 - u * u));
        float x = 2.6f + cos(a) * l - sin(a) * v * half, y = 21 + sin(a) * l + cos(a) * v * half, z = -3.4f - mix(15, 8, s) * u - 5 * u * u * P[15] + 2.4f * v * v - thick * (1 - v * v) + 0.7f * sin(t * 0.22f - 4 * u + v); onWing2(g * x, y, z);
    }
    /** A place on the chest, in pixels as it was modelled, to where it is now. */
    private static void onWing2(float x, float y, float z) { float yaw = -(P[2] + P[3]) * PI / 180, lean = P[4] * PI / 180; y -= 12; float a = y * cos(lean) - z * sin(lean); z = y * sin(lean) + z * cos(lean); y = a; a = x * cos(yaw) + z * sin(yaw); z = -x * sin(yaw) + z * cos(yaw); q[0] = P[1] + z / 16; q[1] = P[0] + (12 + y) / 16; q[2] = -a / 16; }
    private static void sail(MagicMesh m, float t, int k, float on) {
        if (on <= 0) return; boolean fine = kin != 1 || strike, cheap = kin != 1 && strike; float s = clamp(spread), beat = 0.9f + 0.1f * sin(t * 0.16f + k); int rim = kin == 2 ? 0xFFB6E88A : kin == 3 ? 0xFFC4F47C : 0xFFA8F48C, body = kin == 2 ? 0xFFEFFBC4 : kin == 3 ? 0xFFFAFFD0 : 0xFFF4FFDC, low = kin == 2 ? 0xFF9BD678 : kin == 3 ? 0xFFAEE86A : 0xFFB4F29A, halo = kin == 2 ? 0xFF7ED058 : kin == 3 ? 0xFF98E850 : 0xFF74F06C;
        if (!cheap) for (int j = 0; j <= LONG; j++) for (int c = -2; c <= 2; c++) { sailAt(k, j / (float) LONG, c * 0.72f, s, t, on, 0); m.node(q[0], q[1], q[2], 0.5f, 0.5f + 0.25f * c, alpha(halo, 0.55f * beat * smooth(j * 0.8f))); } if (!cheap) m.net(SOFT, true, 5);                     // the air shines round it
        for (int o = 0; o < (cheap ? 1 : 2); o++) { for (int j = 0; j <= LONG; j++) for (int c = -2; c <= 2; c++) { float u = j / (float) LONG, v = c / 2f; sailAt(k, u, v, s, t, on, o * 1.6f); m.node(q[0], q[1], q[2], 0.5f, 0.5f + 0.05f * c, alpha(blend(blend(low, body, smooth(u * 1.6f + 0.15f)), low, (c == 0 ? 0 : 0.35f * Math.abs(v)) * (0.6f + 0.4f * o)), (cheap ? 0.96f : o == 0 ? 0.80f : 0.62f) * smooth(on * 2))); } m.net(SOFT, false, 5); }      // front and back
        for (int e = 0; e < 2; e++) { for (int j = 0; j <= 12; j++) { sailAt(k, j / 12f, e == 0 ? 1 : -1, s, t, on, 0.6f); m.point(q[0], q[1], q[2], 0.030f * on * (0.5f + sin(PI * j / 12f)), alpha(rim, 1)); } m.ribbon(SOFT, false, 0, 0.5f); if (cheap) continue; for (int j = 0; j <= 12; j++) { sailAt(k, j / 12f, e == 0 ? 0.985f : -0.985f, s, t, on, 0.6f); m.point(q[0], q[1], q[2], 0.016f * on, alpha(0xFFFFFFFF, 0.9f)); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int i = 0; i < (cheap || kin == 12 ? 0 : fine ? 3 : 6); i++) { float v = -0.72f + 0.28f * i; for (int j = 0; j <= 7; j++) { float u = 0.06f + (0.80f + 0.1f * rnd(i, 351)) * j / 7f; sailAt(k, u, v * (0.55f + 0.45f * u), s, t, on, i % 2 == 0 ? 0 : 1.6f); m.point(q[0], q[1], q[2], 0.020f * on * sin(PI * (0.1f + 0.85f * j / 7f)), alpha(i % 2 == 0 ? 0xFF8EDC74 : 0xFFFFFFFF, 0.55f)); } m.ribbon(SOFT, false, 0, 0.5f); }      // folds
        for (int i = 0, n = m.some(kin == 1 ? 12 : 8, 4); i < (cheap ? 3 : n); i++) { float life = frac(t * (0.030f + 0.02f * rnd(i, 361)) + rnd(i, 362)), u0 = 0.25f + 0.72f * rnd(i, 363), v0 = i % 4 == 0 ? 0.9f : -0.96f; sailAt(k, u0, v0, s, t, on, 0.5f); float x = q[0], y = q[1], z = q[2], g = k == 0 ? -1 : 1, l = (0.5f + 0.9f * rnd(i, 364)); for (int j = 0; j <= 5; j++) { float f = j / 5f, d = life * 0.7f + f * l; m.point(x - d * (0.8f + 0.6f * P[15]), y - 0.32f * d + 0.10f * sin(f * 5 + i + t * 0.25f) * f, z + g * 0.30f * d, (0.020f + 0.05f * rnd(i, 365)) * sin(PI * (0.10f + 0.86f * f)), alpha(i % 3 == 0 ? 0xFFFFFFFF : i % 3 == 1 ? body : low, 0.75f * sin(PI * life) * on)); } m.ribbon(FLAME, false, 1, i * 0.37f - t * 0.08f); }
        if (cheap || kin == 12 && k > 0) return; sailAt(k, 0.72f, -1.35f, s, t + 2, on, 0); float x = q[0], y = q[1] + 0.05f * sin(t * 0.12f), z = q[2]; plain(); lit(t, 1.3f); SpiritFigure.closed = true; SpiritFigure.rest(); SpiritFigure.bend(0, 0.10f * sin(t * 0.1f), 0.25f * sin(t * 0.07f + k), 0.45f + 0.06f * sin(t * 0.09f)); CROSS.draw(m, x, y, z, 0.058f * on, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF); plain(); m.sprite(SOFT, true, x, y, z, 0.42f * on, 0, alpha(halo, 0.45f * beat)); bend(t, wingsAsked);
    }
    private static float wingsAsked; private static boolean strike;
    /** Loose wind off the shoulder, the hem of the cape and the forearm: it never stops, and there is little of it. */
    private static void wisps(MagicMesh m, float t, float on) {
        if (on <= 0) return; boolean both = kin != 1; for (int i = 0, n = m.some(kin == 12 ? 6 : both ? 16 : 14, 5); i < n; i++) {
            float life = frac(t * (0.035f + 0.025f * rnd(i, 371)) + rnd(i, 372)), g = both && i % 2 == 1 ? -1 : 1; int w = i % 4; float x, y, z; if (w == 0) { onWing2(g * (5 + 3 * rnd(i, 373)), 24, -1.5f); x = q[0]; y = q[1]; z = q[2]; } else if (w == 1) { float f = 0.4f + 0.6f * rnd(i, 374); x = mix(sl[0], left[0], f); y = mix(sl[1], left[1], f) + 0.08f; z = mix(sl[2], left[2], f); if (g < 0) { x = mix(sr[0], hand[0], f); y = mix(sr[1], hand[1], f) + 0.08f; z = mix(sr[2], hand[2], f); } } else { onWing2(g * 5 * rnd(i, 375), 9, -5 - 7 * P[15]); x = q[0]; y = q[1] - 0.2f; z = q[2]; }
            float l = 0.35f + 0.55f * rnd(i, 376); for (int j = 0; j <= 5; j++) { float f = j / 5f, d = life * 0.45f + l * f; m.point(x - d * (0.9f + 0.7f * P[15]), y + (w < 2 ? 0.45f : 0.10f) * d + 0.07f * sin(f * 6 + i + t * 0.3f) * (0.3f + f), z + 0.10f * sin(f * 4 + t * 0.2f + 2 * i) * f, (0.022f + 0.045f * rnd(i, 377)) * sin(PI * (0.10f + 0.86f * f)), alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? PALE : LEAFY, 0.8f * on * sin(PI * life))); } m.ribbon(FLAME, false, 1, i * 0.41f - t * 0.1f); }
        for (int i = 0; i < 7; i++) { float life = frac(t * 0.022f + rnd(i, 381)), a = TAU * rnd(i, 382) + life, r = 0.45f + 0.8f * rnd(i, 383); m.sprite(SPARK, true, P[1] + cos(a) * r, P[0] + 0.2f + 2.4f * life, sin(a) * r, 0.05f, a, alpha(PALE, on * sin(PI * life))); }
    }
    /** Two white ribbons of wind that lie in wide loops round the blade and trail off its point. */
    private static void ribbons(MagicMesh m, float t, float size, float reach, float on) {
        if (on <= 0) return; float l = (float) Math.sqrt(Math.max(1e-6f, wd[0] * wd[0] + wd[2] * wd[2])), sx = -wd[2] / l, sz = wd[0] / l, ux = -wd[1] * wd[0] / l, uy = l, uz = -wd[1] * wd[2] / l, thin = first ? 0.40f : 1;
        for (int i = 0; i < 2; i++) for (int o = 0; o < 2; o++) { for (int j = 0; j <= 18; j++) { float f = j / 18f, a = PI * i + 6.6f * f - t * 0.16f, r = size * (first ? 0.6f : 1) * (4 + 13 * f + 9 * f * f) * (1 + 0.12f * sin(t * 0.2f + 5 * f)), at = reach * (0.22f + 0.92f * f), c = cos(a) * r, d = 0.8f * sin(a) * r; m.point(hand[0] + wd[0] * at + sx * c + ux * d - 0.25f * f * f, hand[1] + wd[1] * at + uy * d - 0.10f * f * f, hand[2] + wd[2] * at + sz * c + uz * d, thin * (o == 0 ? 0.115f : 0.080f) * sin(PI * (0.03f + 0.93f * f)) * (0.7f + 0.3f * sin(4 * f + i)), alpha(o == 0 ? 0xFFB9CFC4 : 0xFFFFFFFF, on)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }
'''+W[b:]
# the arm of the caster in his own eyes is of light too
r('        f.part(m, j, s[0] - d[0] * 0.30f','        boolean spirit = kin <= 4 && kin > 0 || kin == 12; f.part(m, j, s[0] - d[0] * 0.30f')
r('SpiritFigure worn(int move)','SpiritFigure worn(int move)')
# the weapon
a=W.index('    /** The weapon, grown out from the grip'); b=W.index('    /** Wind is pressed together to a sword')
W=W[:a]+'''    /** The weapon, grown out from the grip as far as {@code reach} blocks. The owner's own sword and halberd (the items), lit from within. */
    private static void blade(MagicMesh m, SpiritFigure f, float size, float reach) {
        boolean spirit = f == SWORD || f == AXE; float unit = f == SWORD ? 0.62f : f == AXE ? 0.40f : 1, k = clamp(reach / (52 * size)), t = when;
        SpiritFigure.rest(); SpiritFigure.bend(0, 0, 0, wroll); if (spirit) { SpiritFigure.bend(1, 0, 0, 0.15f * t); SpiritFigure.bend(2, 0, 0, -0.11f * t); lit(t, 0.55f); SpiritFigure.closed = true; SpiritFigure.coat = false; }
        f.draw(m, hand[0], hand[1], hand[2], size * unit * (0.25f + 0.75f * k), (float) Math.atan2(wd[0], wd[2]), -(float) Math.asin(wd[1]), -99, 99, 0.1f, 0xFFFFFFFF); plain(); SpiritFigure.coat = true; if (!spirit) return;
        float L = Math.min(reach, f == SWORD ? 113 * size * unit : 163 * size * unit), from = f == SWORD ? 0.28f : 0.60f; int hue = f == SWORD ? 0xFF7CF070 : 0xFFA4E46A;      // the light round it
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 6; j++) { float g = mix(from, 1.04f, j / 6f); m.point(hand[0] + wd[0] * L * g, hand[1] + wd[1] * L * g, hand[2] + wd[2] * L * g, size * (o == 0 ? 11f : 6f) * (f == AXE ? 1.7f : 1), alpha(o == 0 ? hue : 0xFFE8FFC8, (o == 0 ? 0.40f : 0.18f) * smooth(4 * sin(PI * j / 6f)) * (0.88f + 0.12f * sin(t * 0.3f)))); } m.ribbon(SOFT, true, 0, 0.5f); }
    }
    private static float when;
'''+W[b:]
r('eyes(m, 0); float end = smooth((t - dur + 18) / 17), up = clamp((t - 1) / 11);','eyes(m, 0); when = t; strike = t > CUT - 1 && t < CUT + 18; float end = smooth((t - dur + 18) / 17), up = clamp((t - 1) / 11);')
r('n = m.some(78, 30)','n = m.some(62, 26)')
r('else { bend(t, P[16] * (1 - 0.3f * end)); figure(m, ZEPHYR, 4.4f * end * end, 4.4f * up * up - 0.2f, 0.30f); feathers(m, t, 0, false, smooth((up - 0.55f) / 0.45f) * (1 - smooth(end * 2.2f - 0.6f))); }',
  'else { wingsAsked = P[16] * (1 - 0.3f * end); bend(t, wingsAsked); float wing = smooth((up - 0.55f) / 0.45f) * (1 - smooth(end * 2.2f - 0.6f)); worn(m, ZEPHYR, HALF, t, 4.4f * end * end, 4.4f * up * up - 0.2f, smooth(up * 2) * (1 - end)); sail(m, t, 0, wing); if (!strike) wisps(m, t, wing); }')
r('blade(m, SWORD, size, 68 * size * clamp((made - 0.55f) / 0.45f) * (1 - end)); } sheen(m, t, size, clamp((made - 0.7f) * 3) * (1 - end)); }','blade(m, SWORD, size, 68 * size * clamp((made - 0.55f) / 0.45f) * (1 - end)); } ribbons(m, t, size, 68 * size, clamp((made - 0.7f) * 3) * (1 - end)); }')
r('kin = move; pose(move, t); if (arms) { bend(t, wings); figure(m, worn(move), -9, 9, 0.1f); if (move < 4) for (int k = 0; k < Math.min(2, move); k++) feathers(m, t, k, move == 2, 1);','kin = move; when = t; pose(move, t); if (arms) { wingsAsked = wings; bend(t, wings); worn(m, worn(move), move == 1 ? HALF : move == 2 ? RING : null, t, -9, 9, 1); if (move < 3) { for (int k = 0; k < Math.min(2, move); k++) sail(m, t, k, 1); blade(m, move == 1 ? SWORD : AXE, move == 1 ? 0.041f : 0.043f, 99); } wisps(m, t, 1); if (move == 3) for (int k = 0; k < 2; k++) feathers(m, t, k, false, 1);')
r('figure(m, BOREAS, 4.4f * end * end, 4.4f * up * up - 0.2f, 0.30f); for (int k = 0; k < 2; k++) feathers(m, t, k, true, smooth((up - 0.55f) / 0.45f) * (1 - smooth(end * 2.2f - 0.6f)));','{ float wing = smooth((up - 0.55f) / 0.45f) * (1 - smooth(end * 2.2f - 0.6f)); worn(m, BOREAS, RING, t, 4.4f * end * end, 4.4f * up * up - 0.2f, smooth(up * 2) * (1 - end)); for (int k = 0; k < 2; k++) sail(m, t, k, wing); if (!strike) wisps(m, t, wing); }')
r('eyes(m, 0); pose(2, t);','eyes(m, 0); when = t; strike = t > BLOW - 1; pose(2, t);')
r('else { bend(t, P[16] * (1 - 0.3f * end)); { float wing','else { wingsAsked = P[16] * (1 - 0.3f * end); bend(t, wingsAsked); { float wing')
r('figure(m, EUROS, base + 4.4f * end * end, base + 4.4f * up * up - 0.2f, 0.30f); for (int k = 0; k < 2; k++) feathers(m, t, k, false, smooth((up - 0.5f) / 0.5f) * (1 - smooth(end * 2.2f - 0.6f)));','wingsAsked = P[16] * (1 - 0.3f * end); worn(m, EUROS, null, t, base + 4.4f * end * end, base + 4.4f * up * up - 0.2f, smooth(up * 2) * (1 - end)); float wing = smooth((up - 0.5f) / 0.5f) * (1 - smooth(end * 2.2f - 0.6f)); for (int k = 0; k < 2; k++) sail(m, t, k, wing); if (!strike) wisps(m, t, wing);')
r('eyes(m, 1.5f); base = -1.5f; pose(3, t);','eyes(m, 1.5f); when = t; strike = t > LOOSE - 1 && t < LOOSE + 14; base = -1.5f; pose(3, t);')
r('figure(m, NOTOS, 4.4f * end * end, 4.4f * up * up - 0.2f, 0.25f);','wingsAsked = P[16]; worn(m, NOTOS, null, t, 4.4f * end * end, 4.4f * up * up - 0.2f, smooth(up * 2) * (1 - end)); if (t < RAM) wisps(m, t, smooth(up * 2 - 1));')
r('eyes(m, 0); pose(4, t);','eyes(m, 0); when = t; strike = t > RAM; pose(4, t);')
r('figure(m, ZEPHYR, from, to, 0.30f); figure(m, SAINT, from, to, 0.30f); for (int k = 0; k < 2; k++) feathers(m, t, k, false, smooth((up - 0.5f) / 0.5f) * (1 - smooth(end * 2.2f - 0.6f)));','wingsAsked = P[16] * (1 - 0.3f * end); worn(m, ZEPHYR, HALF, t, from, to, smooth(up * 2) * (1 - end)); lit(t, 1); figure(m, SAINT, from, to, 0.30f); plain(); float wing = smooth((up - 0.5f) / 0.5f) * (1 - smooth(end * 2.2f - 0.6f)); for (int k = 0; k < 2; k++) sail(m, t, k, wing); if (!strike) wisps(m, t, wing);')
r('eyes(m, 0); pose(12, t);','eyes(m, 0); when = t; strike = t < 18; pose(12, t);'); r('if (t > 18) sheen(m, t, size, 1 - end);','if (t > 18) ribbons(m, t, size, 68 * size, 1 - end);')
# the owner's bow
a=W.index('        if (on <= 0) return; float g = size * (0.3f + 0.7f * on), flex'); b=W.index('    /** The arrow on the string')
W=W[:a]+'''        if (on <= 0) return; float g = size * 0.44f * (0.3f + 0.7f * on), flex = 0.40f * clamp((string - BRACE) / 0.55f), a = 50.8f * cos(flex) - 15.2f * sin(flex), b = 50.8f * sin(flex) + 15.2f * cos(flex);
        SpiritFigure.rest(); SpiritFigure.bend(0, 0, 0, wroll); SpiritFigure.bend(1, -flex, 0, 0); SpiritFigure.bend(2, flex, 0, 0); lit(t, 0.5f); SpiritFigure.closed = true; SpiritFigure.coat = false;
        LONGBOW.draw(m, left[0], left[1], left[2], g, (float) Math.atan2(wd[0], wd[2]), -(float) Math.asin(wd[1]), -99, 99, 0.1f, 0xFFFFFFFF); plain(); SpiritFigure.coat = true;
        for (int o = 0; o < 3; o++) { for (int k = 0; k < 3; k++) { if (k == 1) spot(0, 0, -string / g, g); else spot(0, (k == 0 ? 1 : -1) * (12 + a), 4 - b, g); m.point(q[0], q[1], q[2], size * (o == 0 ? 0.55f : o == 1 ? 0.24f : 2.2f), alpha(o == 0 ? DEEP : o == 1 ? WHITE : LEAFY, o == 2 ? 0.45f * on : on)); } m.ribbon(SOFT, o == 2, 0, 0.5f); }
        for (int k = -1; k < 2; k += 2) { for (int j = 0; j <= 5; j++) { float f = j / 5f; spot(0, k * mix(4, 12 + a, f), mix(6, 6 - b, f * f) + 9 * sin(PI * f), g); m.point(q[0], q[1], q[2], size * 7 * sin(PI * (0.1f + 0.8f * f)), alpha(0xFF98EC60, 0.38f * on)); } m.ribbon(SOFT, true, 0, 0.5f); }
    }
'''+W[b:]
r('if (move < 3) { for (int k = 0; k < Math.min(2, move); k++) sail(m, t, k, 1); blade(','if (move < 4) for (int k = 0; k < Math.min(2, move); k++) sail(m, t, k, 1); if (move < 3) { blade(')
r(' if (move == 3) for (int k = 0; k < 2; k++) feathers(m, t, k, false, 1);','')
r('pose(12, t); bend(t, wings); figure(m, ZEPHYR, -9, 9, 0.1f); figure(m, SAINT, -9, 9, 0.1f); for (int k = 0; k < 2; k++) feathers(m, t, k, false, 1);','kin = 12; when = t; pose(12, t); wingsAsked = wings; bend(t, wings); worn(m, ZEPHYR, HALF, t, -9, 9, 1); lit(t, 1); figure(m, SAINT, -9, 9, 0.1f); plain(); for (int k = 0; k < 2; k++) sail(m, t, k, 1); wisps(m, t, 1);')
r('Dome.glass(m, HIGH, r * (1 + 0.10f * let), close, beat * 0.8f, left_, 0xFF2F9C88, 0x262A2038, 0xFFF4ECD2);','Dome.glass(m, HIGH, r * (1 + 0.10f * let), close, beat * 0.8f, left_, 0xFF33AA88, 0x260B5B4A, 0xFFE4FFF2);')
r('WALL.draw(m,','lit(when, 0.8f); SpiritFigure.closed = true; WALL.draw(m,'); r('-(float) Math.asin(wd[1]), -99, 99, 0.1f, 0xFFFFFFFF);\n    }\n    /** A place on the ward','-(float) Math.asin(wd[1]), -99, 99, 0.1f, 0xFFFFFFFF); plain();\n    }\n    /** A place on the ward')
r('first ? 40 : 84)','t > 8.5f ? 20 : 40)'); r('n = m.some(23, 10)','n = m.some(8, 6)')
r('drift(m, t, smooth((t - 16) / 6) * (1 - end), false); if (end > 0) shed(m, t, end, false);\n    }\n    // ------------------------------------------------------------------ the teacher','if (end > 0) shed(m, t, end, false);\n    }\n    // ------------------------------------------------------------------ the teacher')
open('HqWind.java','w').write(W); open('WindStage.java','w').write(S)
