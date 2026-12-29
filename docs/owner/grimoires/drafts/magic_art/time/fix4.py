s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)

rep("        arrowHand(m, 0, 0.5f, 0, a, 0.7f, big * 1.02f, DEEP, WHITE, left);\n",
    "        arrowHand(m, 0, 0.5f, 0, a, 0.7f, big * 1.02f, DEEP, WHITE, left);\n        line(m, false, cos(a) * 0.9f, 0.46f, sin(a) * 0.9f, cos(a) * big * 0.8f, 0.46f, sin(a) * big * 0.8f, 0.3f, alpha(INK, 0.5f * left), alpha(ICE, 0.85f * left));\n")
open('TimeSpells.java', 'w').write(s)
