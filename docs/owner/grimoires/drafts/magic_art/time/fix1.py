import re
s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)
def block(start, end, new):
    global s
    i = s.index(start); j = s.index(end); s = s[:i] + new + s[j:]

# a thick arrow hand in any plane
block("    private static void arrowHand(", "    /** The wake a running hand leaves", '''    private static void arrowHand(MagicMesh m, float x, float y, float z, float a, float r0, float r1, int edge, int face, float left) {
        float c = cos(a), s = sin(a);
        hand(m, x, y, z, c, 0, s, -s, 0, c, 0, 0.02f, 0, r0, r1, edge, face, left);
    }
    /** The same in any plane: u along it, v across it, n a hair towards whoever looks. */
    private static void hand(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, float r0, float r1, int edge, int face, float left) {
        if (left < 0.04f) return;
        float l = r1 - r0, wide = Math.min(l, 3.4f) * 0.62f;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < HA_AT.length; i++) {
                float at = r0 + l * HA_AT[i] + (pass == 0 && i == 0 ? -0.06f : pass == 0 && i == 7 ? 0.12f : 0), w = HA_W[i] * wide + (pass == 0 ? 0.07f : 0);
                int col = alpha(pass == 0 ? edge : face, left);
                for (int k = -1; k <= 1; k += 2) m.node(x + ux * at + vx * w * k + nx * pass, y + uy * at + vy * w * k + ny * pass, z + uz * at + vz * w * k + nz * pass, 0.4f, 0.4f, col);
            }
            m.net(MOON, false, 2);
        }
    }
    /** A hand on a dial that looks along n (the eye): {@code turn} from twelve o'clock, clockwise as you see it. */
    private static void dialHand(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float r0, float r1, int edge, int face, float left) {
        float h = Math.max(0.01f, len(nx, 0, nz)), rx = nz / h, rz = -nx / h, upx = ny * rz, upy = nz * rx - nx * rz, upz = -ny * rx, c = cos(turn), q = sin(turn);
        float ux = upx * c + rx * q, uy = upy * c, uz = upz * c + rz * q, vx = rx * c - upx * q, vy = -upy * q, vz = rz * c - upz * q;
        hand(m, x, y, z, ux, uy, uz, vx, vy, vz, nx * 0.02f, ny * 0.02f, nz * 0.02f, r0, r1, edge, face, left);
    }
''')

# ---- Chrono Stasis: a bigger dial with thick hands that stick out past the ball
rep("big = r * 1.75f * open;", "big = r * 1.95f * open;")
block("            float run = Math.max(0, 8 - t), min = 10", "        }\n        float yaw = (float) Math.atan2(ez, ex) - 0.4f", '''            float run = Math.max(0, 8 - t), min = -1.05f - run * 0.95f, hor = 1.15f - run * 0.12f;      // whirling, then stopped
            dialHand(m, bx + nx * 0.14f, by + ny * 0.14f, bz + nz * 0.14f, nx, ny, nz, min, 0, big * 1.06f, DEEP, WHITE, left);
            dialHand(m, bx + nx * 0.10f, by + ny * 0.10f, bz + nz * 0.10f, nx, ny, nz, hor, 0, big * 0.80f, DEEP, ICE, left);
''')

# ---- Grigora: nothing solid on the line of the eyes, smaller stones
rep('''            float a = i * 2.39996f + 0.5f, d = r * (0.45f + 0.45f * rnd(i, 11)), h = (0.7f + 2.6f * rnd(i, 12)) * stopped * (1 - fall) + 0.25f, s = (0.32f + 0.28f * rnd(i, 13)) / 16''',
    '''            float a = i * 2.39996f + 0.5f, d = r * (0.58f + 0.34f * rnd(i, 11)), up = i % 2 == 0 ? 0.35f + 0.6f * rnd(i, 12) : 2.3f + 1.5f * rnd(i, 12), h = up * stopped * (1 - fall) + 0.25f, s = (0.24f + 0.22f * rnd(i, 13)) / 16''')
rep("h = (1.1f + 1.5f * rnd(i, 22)) * (1 - fall) + 0.1f, s = 1.5f / 24", "h = (i % 2 == 0 ? 0.9f : 2.3f + 0.6f * rnd(i, 22)) * (1 - fall) + 0.1f, s = 1.25f / 24")
rep("d = mix(r * 1.25f, 3.0f + 1.4f * rnd(i, 21), stopped)", "d = mix(r * 1.25f, 3.6f + 1.2f * rnd(i, 21), stopped)")

# ---- Age Breaker again, bigger: a broken clock across the way, a crescent blade seen from the side, a torn wake
block("    private static void shear(", "    // ================================================================ Moment Reprise", '''    private static void shear(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 9) / 9), go = clamp(t / 9), front = mix(2.2f, len, 1 - (1 - go) * (1 - go)), grow = 0.65f + 0.35f * ease(t / 4), ground = -1.55f, cut = 0.62f;
        float fly = 1 - smooth((t - 13) / 7), rad = 2.0f * grow;
        if (fly > 0.03f) {
            int n = m.some(18, 9);
            for (int half = 0; half < 2; half++) {                                    // the clock across the way, its halves slid past each other
                float s = half == 0 ? 1 : -1, oz = sin(cut) * s * 0.42f, oy = s * 0.3f, ox = half == 0 ? 0 : -0.5f;
                for (int pass = 0; pass < 3; pass++) {
                    float r0 = pass == 0 ? rad * 0.55f : pass == 1 ? rad * 0.96f : rad * 0.55f, r1 = pass == 0 ? rad : pass == 1 ? rad * 1.12f : rad * 0.63f;
                    for (int i = 0; i <= n; i++) {
                        float a = cut + (half == 0 ? 0 : PI) + PI * i / n, c = cos(a), q = sin(a), bow = front - 0.8f * q * q + ox - pass * 0.03f;
                        m.node(bow, oy + q * r0, oz + c * r0, 0.5f, 0.5f, alpha(pass == 0 ? DEEP : WHITE, fly * (pass == 0 ? 0.88f : 1))); m.node(bow, oy + q * r1, oz + c * r1, 0.5f, 0.5f, alpha(pass == 0 ? INK : ICE, fly));
                    }
                    m.net(SOFT, false, 2);
                }
                for (int i = 0; i < 6; i++) {                                         // the hours on that half
                    float a = cut + (half == 0 ? 0 : PI) + PI * (i + 0.5f) / 6, c = cos(a), q = sin(a), bow = front - 0.8f * q * q + ox - 0.1f;
                    line(m, false, bow, oy + q * rad * 0.68f, oz + c * rad * 0.68f, bow, oy + q * rad * 0.92f, oz + c * rad * 0.92f, i % 2 == 0 ? 0.11f : 0.065f, alpha(WHITE, fly), alpha(WHITE, fly));
                }
                float a = half == 0 ? 2.0f : 5.3f;
                hand(m, front + ox - 0.12f, oy, oz, -0.12f, sin(a), cos(a), 0, cos(a), -sin(a), -0.02f, 0, 0, 0, rad * 0.95f, DEEP, WHITE, fly);
            }
            for (int pass = 0; pass < 3; pass++) {                                    // the blade of the shear, upright along the way: a great crescent from the side
                int k = m.some(20, 10);
                for (int i = 0; i <= k; i++) {
                    float f = i / (float) k, a = mix(-1.25f, 1.25f, f), thick = sin(PI * f), y = sin(a) * rad * 1.15f + 0.15f, x = front + 0.45f - 2.2f * (1 - cos(a));
                    float in = pass == 0 ? 1.45f * thick : pass == 1 ? 0.75f * thick : 0.22f * thick, outw = pass == 2 ? 0.12f * thick : 0;
                    m.node(x + outw, y, 0.02f * pass, 0.5f, 0.5f, alpha(pass == 2 ? WHITE : pass == 1 ? ICE : BLUE, fly * (pass == 0 ? 0.8f : 1))); m.node(x - in, y, 0.02f * pass, 0.5f, 0.5f, alpha(pass == 0 ? DEEP : pass == 1 ? BLUE : ICE, fly * (pass == 0 ? 0.15f : 0.85f)));
                }
                m.net(SOFT, false, 2);
            }
            line(m, false, front, -sin(cut) * rad * 1.5f, -cos(cut) * rad * 1.5f, front, sin(cut) * rad * 1.5f, cos(cut) * rad * 1.5f, 0.13f, alpha(WHITE, fly), alpha(WHITE, fly));
            line(m, true, front, -sin(cut) * rad * 1.75f, -cos(cut) * rad * 1.75f, front, sin(cut) * rad * 1.75f, cos(cut) * rad * 1.75f, 0.28f, alpha(ICE, 0.5f * fly), alpha(ICE, 0.5f * fly));
        }
        for (int s = -1; s <= 1; s += 2) {                                            // the two walls of the rent it leaves
            for (int i = 0; i <= 14; i++) {
                float f = i / 14f, x = mix(1.8f, front - 0.8f, f), jag = 0.25f * sin(x * 3.1f + s), high = (0.35f + 1.1f * f) * (0.75f + 0.25f * sin(x * 5.3f)) * (1 - 0.7f * smooth((t - 10) / 12));
                m.node(x, ground + 0.03f, s * (1.25f + jag * 0.3f), 0.5f, 0.5f, alpha(INK, 0.9f * left * smooth(f * 3))); m.node(x - 0.2f, ground + high, s * (1.25f + jag), 0.5f, 0.5f, alpha(ICE, 0.35f * left * f));
            }
            m.net(SOFT, false, 2);
        }
        for (int i = 0; i <= 20; i++) { float x = mix(1.6f, Math.max(1.7f, front - 0.4f), i / 20f); m.point(x, ground + 0.05f, (rnd(i, 95) - 0.5f) * 1.0f, 0.34f * sin(PI * (0.05f + 0.9f * i / 20f)), alpha(0xFF241C3C, left)); } m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        for (int i = 0, n = m.some(40, 14); i < n; i++) {                             // what it passed grows old and falls
            float x = 2 + (len - 2) * rnd(i, 96), born = 9 * (x - 2.2f) / Math.max(1, len - 2.2f) * 0.7f, age = t - born; if (age < 0) continue;
            float z = (rnd(i, 97) - 0.5f) * 2.8f, y = Math.max(ground + 0.1f, 1.8f * (rnd(i, 98) - 0.35f) - 0.014f * age * age), s = (0.09f + 0.09f * rnd(i, 99)) * left;
            m.sprite(SOFT, false, x, y, z, s, 0, alpha(i % 3 == 0 ? ICE : i % 3 == 1 ? SAND : 0xFFA89070, left));
        }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float x = mix(3.2f, len - 2, i / 2f), born = 9 * (x - 2.2f) / Math.max(1, len - 2.2f) * 0.7f, a = clamp((t - born) / 4); if (a > 0) TimeFlow.numerals(m, x, ground + 0.2f, (i - 1) * 0.35f, sin(0.2f * (i - 1)), 1, 0, 1.15f * ease(a), 1.15f * ease(a), 0, i * 2.1f - t * 0.05f, 0.6f, 0.18f, 30, 0, left, 0); }
        if (t < 6) ripple(m, 2.3f, 0, 0, 1, 0, 0, 2.4f, t / 6, alpha(WHITE, 1));
    }

''')

# ---- Stolen Time: the cut falls from upper right to lower left, so it is seen from behind and by his own eyes
block("    private static void stolen(", "    // ================================================================ Chrono Anastasis", '''    private static void stolen(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3), swing = ease(t / (dur * 0.6f)), a = mix(-1.35f, 1.2f, swing), px = 0.15f, py = -0.55f, reach = len * 0.98f, span = Math.min(2.3f, a + 1.35f) * (1 - 0.5f * clamp((t - dur * 0.6f) / (dur * 0.4f)));
        float tilt = 0.5f, ct = cos(tilt), st = sin(tilt);                            // the plane of the cut leans: its right end high
        for (int pass = 0; pass < 3; pass++) {                                        // the wake: blue body, pale inner, white edge
            int n = m.some(16, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = a - span * f, c = cos(g), s = sin(g), q = (1 - f) * left, r0 = pass == 0 ? reach * 0.42f : pass == 1 ? reach * 0.78f : reach * 0.99f, r1 = pass == 2 ? reach * 1.1f : reach;
                m.node(px + c * r0, py + s * r0 * st, s * r0 * ct, 0.5f, 0.5f, alpha(pass == 2 ? ICE : INK, (pass == 0 ? 0.2f : pass == 1 ? 0.6f : 1) * q));
                m.node(px + c * r1, py + s * r1 * st, s * r1 * ct, 0.5f, 0.5f, alpha(pass == 0 ? ICE : WHITE, q));
            }
            m.net(SOFT, false, 2);
        }
        float c = cos(a), s = sin(a);
        hand(m, px, py, 0, c, s * st, s * ct, -s, c * st, c * ct, -0.02f, 0.01f, 0, 0.5f, reach * 1.12f, DEEP, WHITE, left);
        TimeFlow.numerals(m, px, py + 0.05f, 0, 0, ct, -st, reach * 0.88f, reach * 0.88f, 0, -a, Math.max(0.03f, span / TAU), 0.2f, 40, 0, left, 0.2f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                              // the stolen seconds come home
            float g = mix(-1.0f, 1.0f, (i + 0.5f) / n), at = 1.5f + 4 * ((i + 0.5f) / n), f = smooth((t - at) / (dur - at)), r = reach * (0.55f + 0.45f * rnd(i, 51));
            if (t < at || f >= 0.97f) continue;
            float sx = px + cos(g) * r, sy = py + sin(g) * r * st, sz = sin(g) * r * ct, up = 0.6f + 0.7f * rnd(i, 52), h = Math.max(0, f - 0.22f);
            float x = mix(sx, 0.7f, f), y = mix(sy, -0.5f, f) + sin(PI * f) * up, z = mix(sz, 0, f);
            line(m, false, mix(sx, 0.7f, h), mix(sy, -0.5f, h) + sin(PI * h) * up, mix(sz, 0, h), x, y, z, 0.08f, alpha(AMBER, 0), alpha(GOLD, left));
            glint(m, x, y, z, 0.28f, left);
        }
    }

''')

# ---- smaller hearts further out, quieter petals
rep("float a = i * 2.39996f + 1, d = 2.0f + (r - 2.4f) * rnd(i, 101)", "float a = i * 2.39996f + 1, d = 2.9f + (r - 3.2f) * rnd(i, 101)")
rep("s = 0.052f * ease((t - born) / 5)", "s = 0.034f * ease((t - born) / 5)")
rep("int col = alpha(pass == 0 ? i % 2 == 0 ? AMBER : INK : blend(CREAM, WHITE, f), left * (pass == 0 ? 0.9f : 0.85f));",
    "int col = alpha(pass == 0 ? i % 2 == 0 ? INK : BLUE : i % 2 == 0 ? blend(GOLD, CREAM, f) : blend(ICE, WHITE, f), left * (pass == 0 ? 0.8f : 0.8f));")

# ---- Pendulum: heavier bobs
rep("turn(-0.13f, 0.001f, BRASS, GOLD); turn(-0.13f, 0.66f, BRASS, GOLD); turn(-0.07f, 0.82f, BRASS, CREAM); turn(0.07f, 0.82f, BRASS, CREAM); turn(0.13f, 0.66f, BRASS, GOLD); turn(0.13f, 0.001f, BRASS, GOLD);",
    "turn(-0.16f, 0.001f, BRASS, GOLD); turn(-0.16f, 0.92f, BRASS, GOLD); turn(-0.08f, 1.14f, BRASS, CREAM); turn(0.08f, 1.14f, BRASS, CREAM); turn(0.16f, 0.92f, BRASS, GOLD); turn(0.16f, 0.001f, BRASS, GOLD);")
rep("disc(m, x, y, z + face * 0.15f, 0, 0, face, 0.6f,", "disc(m, x, y, z + face * 0.18f, 0, 0, face, 0.86f,")
rep("m.sigil(SIGIL_CLOCK, x, y, z + face * 0.17f, 0, 0, face, 0.62f,", "m.sigil(SIGIL_CLOCK, x, y, z + face * 0.20f, 0, 0, face, 0.88f,")
rep("TimeFlow.hand(m, false, x, y, z + face * 0.19f, 0, 0, face, t * 0.25f * face, 0.5f,", "TimeFlow.hand(m, false, x, y, z + face * 0.22f, 0, 0, face, t * 0.25f * face, 0.75f,")

# ---- Storm: a bigger glass, a thicker pour, a louder storm
rep("float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 9), high = 6.6f;", "float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 9), high = 6.8f;")
rep("0.085f * open", "0.115f * open")
rep("2.3f * open, 2.3f * open, 0, t * 0.06f, Math.max(0.03f, smooth(t / 12)) * left, 0.2f, 36", "2.9f * open, 2.9f * open, 0, t * 0.06f, Math.max(0.03f, smooth(t / 12)) * left, 0.27f, 36")
rep("high + 2.45f, 0, 0, -1, 0, 2.4f * open", "high + 3.25f, 0, 0, -1, 0, 3.0f * open")
rep("y = mix(high - 2.1f, 0.1f, f); m.point(0.06f * sin(y * 4 + t), y, 0.06f * cos(y * 3 + t * 1.3f), 0.09f + 0.07f * f, alpha(SAND, left)); } m.ribbon(STREAK, false, 3, -t * 0.2f); }",
    "y = mix(high - 2.8f, 0.1f, f); m.point(0.06f * sin(y * 4 + t), y, 0.06f * cos(y * 3 + t * 1.3f), 0.20f + 0.14f * f, alpha(SAND, left)); } m.ribbon(SOFT, false, 0, 0.5f); for (int i = 0; i <= 10; i++) { float f = i / 10f * pour, y = mix(high - 2.8f, 0.1f, f); m.point(0.1f * sin(y * 5 + t * 1.4f), y, 0.1f * cos(y * 4 + t), 0.07f, alpha(CREAM, left)); } m.ribbon(SOFT, false, 0, 0.5f); }")
rep("0.17f * (1 - f) + 0.01f, alpha(k % 3", "0.30f * (1 - f) + 0.01f, alpha(k % 3")
rep("m.ribbon(STREAK, false, 1, -t * 0.1f);", "m.ribbon(SOFT, false, 0, 0.5f);")

# ---- the strike: brighter, wider gold
rep("w = (HA_W[i] * 3.0f + (pass == 0 ? 0.07f : 0)) * s", "w = (HA_W[i] * 3.6f + (pass == 0 ? 0.09f : 0)) * s")
rep("int col = alpha(pass == 0 ? BRASS : i > 5 ? CREAM : GOLD, left);", "int col = alpha(pass == 0 ? AMBER : i > 5 ? WHITE : CREAM, left);")
rep("m.net(MOON, false, 2);\n            }\n        }\n        line(m, true, 0, tip + 3.5f * s", "m.net(SOFT, false, 2);\n            }\n        }\n        line(m, true, 0, tip, 0, 0, tip + 4.2f * s, 0, 0.55f * s, alpha(GOLD, 0.55f * left), alpha(GOLD, 0));\n        line(m, true, 0, tip + 3.5f * s")

# ---- borrowed second: a brighter hand
rep("arrowHand(m, 0, y, 0, a, 0.55f, r * 1.04f, BRASS, CREAM, left * run);", "arrowHand(m, 0, y, 0, a, 0.55f, r * 1.06f, AMBER, 0xFFFFFFE4, left * run);\n        line(m, true, cos(a) * 0.6f, y + 0.06f, sin(a) * 0.6f, cos(a) * r, y + 0.06f, sin(a) * r, 0.16f, alpha(GOLD, 0.6f * left * run), alpha(CREAM, 0.8f * left * run));")

# ---- frozen instant: a wider pane, heavier corners
rep("top = 1.45f * s, r = 1.0f * s * (1 + 0.9f * (1 - shut));", "top = 1.5f * s, r = 1.2f * s * (1 + 0.9f * (1 - shut));")
rep("float q = 0.95f * s * shut;", "float q = 1.15f * s * shut;")
rep("float wide = 1.55f * s * (1 + 1.2f * (1 - shut)), up = 1.95f * s", "float wide = 2.1f * s * (1 + 1.0f * (1 - shut)), up = 2.05f * s")
rep("cx - nz * i * 0.65f, cy, cz + nx * i * 0.65f, 0.11f, alpha(WHITE, left), alpha(ICE, left));", "cx - nz * i * 0.85f, cy, cz + nx * i * 0.85f, 0.17f, alpha(WHITE, left), alpha(WHITE, left));")
rep("cx, cy - j * 0.65f, cz, 0.11f, alpha(WHITE, left), alpha(ICE, left));", "cx, cy - j * 0.85f, cz, 0.17f, alpha(WHITE, left), alpha(WHITE, left));\n            line(m, true, cx, cy, cz, cx - nz * i * 0.85f, cy, cz + nx * i * 0.85f, 0.32f, alpha(BLUE, 0.6f * left), alpha(BLUE, 0.2f * left));\n            line(m, true, cx, cy, cz, cx, cy - j * 0.85f, cz, 0.32f, alpha(BLUE, 0.6f * left), alpha(BLUE, 0.2f * left));")

# ---- dial back: a taller, stronger wall
rep("high = 2.0f * (1 - 0.6f * f);", "high = 2.7f * (1 - 0.6f * f);")
rep("alpha(INK, 0.85f * q)); m.node(c * big * 1.04f, high, s * big * 1.04f, 0.5f, 0.5f, alpha(ICE, 0.55f * q));", "alpha(INK, q)); m.node(c * big * 1.04f, high, s * big * 1.04f, 0.5f, 0.5f, alpha(ICE, 0.9f * q));")
rep("high + 0.16f, s * big * 1.06f", "high + 0.3f, s * big * 1.06f")

# ---- slow hour: thicker drops
rep("line(m, false, x, y + 0.55f, z, x, y + 0.08f, z, 0.035f,", "line(m, false, x, y + 0.9f, z, x, y + 0.08f, z, 0.07f,")
rep("m.sprite(SOFT, false, x, y, z, 0.15f, 0,", "m.sprite(SOFT, false, x, y, z, 0.24f, 0,")
open('TimeSpells.java', 'w').write(s)
