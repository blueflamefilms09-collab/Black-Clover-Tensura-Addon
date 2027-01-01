s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)
# stolen: the numerals lie in the leaning plane of the cut; the hand's face lies over its edge from above
rep("hand(m, px, py, 0, c, s * st, s * ct, -s, c * st, c * ct, -0.02f, 0.01f, 0,", "hand(m, px, py, 0, c, s * st, s * ct, -s, c * st, c * ct, -0.01f, ct * 0.03f, -st * 0.03f,")
rep("        TimeFlow.numerals(m, px, py + 0.05f, 0, 0, ct, -st, reach * 0.88f, reach * 0.88f, 0, -a, Math.max(0.03f, span / TAU), 0.2f, 40, 0, left, 0.2f);\n",
'''        for (int i = 0, n = m.some(16, 8); i <= n; i++) {                             // the hours it cuts through
            float f = i / (float) n, g = a - span * f, k = cos(g), q = sin(g), u = f * span * 0.5f;
            m.node(px + k * reach * 0.82f, py + q * reach * 0.82f * st + 0.04f, q * reach * 0.82f * ct, u, 0, alpha(INK, (1 - f) * left)); m.node(px + k * reach * 0.96f, py + q * reach * 0.96f * st + 0.04f, q * reach * 0.96f * ct, u, 1, alpha(INK, (1 - f) * left));
        }
        m.net(NUMERALS, false, 2);
''')
# age breaker: taller and fuller (its width stays the width that hurts)
rep("fly = 1 - smooth((t - 13) / 7), rad = 2.0f * grow;", "fly = 1 - smooth((t - 13) / 7), rad = 2.5f * grow, narrow = 0.72f;")
rep("m.node(bow, oy + q * r0, oz + c * r0, 0.5f,", "m.node(bow, oy + q * r0, oz + c * r0 * narrow, 0.5f,")
rep("m.node(bow, oy + q * r1, oz + c * r1, 0.5f,", "m.node(bow, oy + q * r1, oz + c * r1 * narrow, 0.5f,")
rep("line(m, false, bow, oy + q * rad * 0.68f, oz + c * rad * 0.68f, bow, oy + q * rad * 0.92f, oz + c * rad * 0.92f, i % 2 == 0 ? 0.11f : 0.065f,", "line(m, false, bow, oy + q * rad * 0.68f, oz + c * rad * 0.68f * narrow, bow, oy + q * rad * 0.92f, oz + c * rad * 0.92f * narrow, i % 2 == 0 ? 0.15f : 0.09f,")
rep("x = front + 0.45f - 2.2f * (1 - cos(a));", "x = front + 0.8f - 3.2f * (1 - cos(a));")
rep("in = pass == 0 ? 1.45f * thick : pass == 1 ? 0.75f * thick : 0.22f * thick, outw = pass == 2 ? 0.12f * thick : 0;", "in = pass == 0 ? 2.6f * thick : pass == 1 ? 1.4f * thick : 0.4f * thick, outw = pass == 2 ? 0.2f * thick : 0;")
rep("-sin(cut) * rad * 1.5f, -cos(cut) * rad * 1.5f, front, sin(cut) * rad * 1.5f, cos(cut) * rad * 1.5f, 0.13f", "-sin(cut) * rad * 1.3f, -cos(cut) * rad * 1.3f, front, sin(cut) * rad * 1.3f, cos(cut) * rad * 1.3f, 0.17f")
rep("-sin(cut) * rad * 1.75f, -cos(cut) * rad * 1.75f, front, sin(cut) * rad * 1.75f, cos(cut) * rad * 1.75f, 0.28f", "-sin(cut) * rad * 1.45f, -cos(cut) * rad * 1.45f, front, sin(cut) * rad * 1.45f, cos(cut) * rad * 1.45f, 0.4f")
rep("high = (0.35f + 1.1f * f)", "high = (0.5f + 1.8f * f)")
# hearts a little further out
rep("d = 2.9f + (r - 3.2f) * rnd(i, 101)", "d = 3.4f + (r - 3.6f) * rnd(i, 101)")
open('TimeSpells.java', 'w').write(s)
