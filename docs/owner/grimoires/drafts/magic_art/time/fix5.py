s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)
rep("ghost(m, 0.2f + (0.9f + 0.9f * k) * f, s * (0.55f + (0.55f + 0.22f * k) * f),", "ghost(m, 0.9f + (0.8f + 0.85f * k) * f, s * (1.05f + (0.35f + 0.22f * k) * f),")
rep("(a == 2 ? 2 * h * cube : 0), 0.055f,", "(a == 2 ? 2 * h * cube : 0), 0.085f,")
open('TimeSpells.java', 'w').write(s)
