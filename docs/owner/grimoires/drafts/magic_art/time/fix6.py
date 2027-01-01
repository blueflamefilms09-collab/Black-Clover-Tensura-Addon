s = open('TimeSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:80], s.count(a))
    s = s.replace(a, b)
# the doorway he steps out of stands behind where he lands, not across his eyes
rep("        float open = ease((t - 5) / 5), q = 1.55f", "        float door = Math.max(0.6f, len - 1.7f);\n        float open = ease((t - 5) / 5), q = 1.55f")
i = s.index("float door = "); j = s.index("float land = clamp((t - 8) / 8);", i)
seg = s[i:j].replace("len, 0.25f, 0", "door, 0.25f, 0").replace("len - 0.05f", "door - 0.05f").replace("len - 0.12f", "door - 0.12f")
s = s[:i] + seg + s[j:]
rep("if (t > 8) { band(m, false, len, -0.95f", "if (t > 8) { band(m, false, len, -0.95f")
rep("glint(m, len, 0.25f, 0, 0.9f, 1 - land); }", "glint(m, door, 0.25f, 0, 0.9f, 1 - land); }")
# the borrowed drop comes in from below the eyes
rep("float x = mix(cx, 0, f), dy = mix(cy, 1.1f, f) + 0.5f * sin(PI * f), g", "float x = mix(cx, 0.3f, f) + 0.6f * sin(PI * f), dy = mix(cy, 0.75f, f), g")
rep("line(m, false, mix(cx, 0, g), mix(cy, 1.1f, g) + 0.5f * sin(PI * g), 0,", "line(m, false, mix(cx, 0.3f, g) + 0.6f * sin(PI * g), mix(cy, 0.75f, g), 0,")
# the wall grows with the dial instead of standing through the caster on the first tick
rep("high = 2.7f * (1 - 0.6f * f);", "high = 2.7f * (1 - 0.6f * f) * open;")
rep("1.05f, 0.62f, 1.15f, -turn * 1.3f", "1.05f, 0.7f, 0.9f, -turn * 1.3f")
open('TimeSpells.java', 'w').write(s)
