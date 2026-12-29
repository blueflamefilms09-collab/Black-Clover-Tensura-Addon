s = open('SwordSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:70], s.count(a)); s = s.replace(a, b)
rep("side * 0.5f, 0.05f * p, tone(fade, WHITE));", "side * 0.5f, 0.062f * p, tone(fade, WHITE));")
rep("crescent(m, c * R, y, d * R, fx, 0, fz, -fz, 0, fx,", "crescent(m, c * R, y, d * R, fx, 0, fz, -fz * 0.82f, i % 2 == 0 ? 0.57f : -0.57f, fx * 0.82f,")
open('SwordSpells.java', 'w').write(s)
