s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)
rep('''        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < HA_AT.length; i++) {
                float at = r0 + l * HA_AT[i] + (pass == 0 && i == 0 ? -0.06f : pass == 0 && i == 7 ? 0.12f : 0), w = HA_W[i] * wide + (pass == 0 ? 0.07f : 0);''',
'''        for (int pass = -1; pass < 2; pass++) {                                       // the face on both sides of the edge
            int edged = pass == 0 ? 1 : 0;
            for (int i = 0; i < HA_AT.length; i++) {
                float at = r0 + l * HA_AT[i] + (edged == 1 && i == 0 ? -0.06f : edged == 1 && i == 7 ? 0.12f : 0), w = HA_W[i] * wide + edged * 0.07f;''')
rep("int col = alpha(pass == 0 ? edge : face, left);\n                for (int k", "int col = alpha(edged == 1 ? edge : face, left);\n                for (int k")
rep("        float c = cos(a), s = sin(a);\n        hand(m, px, py, 0, c, s * st,",
'''        for (int pass = 0; pass < 2; pass++) {                                        // the edge has a body, so it reads from behind as well
            int n = m.some(16, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = a - span * f, r = reach * (pass == 0 ? 0.97f : 1.0f), x = px + cos(g) * r, y = py + sin(g) * r * st, z = sin(g) * r * ct, high = (pass == 0 ? 0.6f : 0.14f) * (1 - f);
                m.node(x, y + high, z, 0.5f, 0.5f, alpha(pass == 0 ? ICE : WHITE, (1 - f) * left)); m.node(x, y - high, z, 0.5f, 0.5f, alpha(pass == 0 ? INK : WHITE, (1 - f) * left));
            }
            m.net(SOFT, false, 2);
        }
        float c = cos(a), s = sin(a);
        hand(m, px, py, 0, c, s * st,''')
open('TimeSpells.java', 'w').write(s)
