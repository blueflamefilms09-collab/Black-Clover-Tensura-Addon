s = open('SwordSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:70], s.count(a)); s = s.replace(a, b)
# sovereign: the guard lands further out, the lane stays in sight; taller colonnade
rep("keep = 1 - smooth((t - dur + 4) / 4), size = L / 98.5f * s;", "keep = 1 - smooth((t - dur + 4) / 4), size = (L - 4.6f) / 94f * s;")
rep("x = mix(1.4f, 3.5f, fall)", "x = mix(1.4f, 4.6f, fall)")
rep("(a > 1.5f ? 1 : mix(0.62f, 1, fall))", "mix(1.3f, 1, fall)")
rep("high = (3.0f + 0.45f * i) * s * k", "high = (4.2f + 0.8f * i) * s * k")
rep("top = (1.7f + 2.2f * rnd", "top = (2.0f + 2.6f * rnd")
rep("xx = 3.6f + (L - 4.5f) * i / 4f;", "xx = 5.0f + (L - 6) * i / 4f;")
# breaker: shorter up-cuts
rep("up = (1.2f + 1.6f * rnd(i, 4)) * s", "up = (0.9f + 1.0f * rnd(i, 4)) * s")
# ward: under the eyes
rep("y = 0.18f + 0.1f * sin(t * 0.13f + i * 2) - 0.5f * (1 - in);", "y = 0.14f + 0.08f * sin(t * 0.13f + i * 2) - 0.5f * (1 - in);")
rep("spectre(m, c * q, y, d * q, -d, c, 1.4f, gone * in);", "spectre(m, c * q, y, d * q, -d, c, 1.3f, gone * in);")
rep("R = mix(1.6f, 0.75f, give) * s", "R = mix(1.6f, 1.15f, give) * s")
open('SwordSpells.java', 'w').write(s)
