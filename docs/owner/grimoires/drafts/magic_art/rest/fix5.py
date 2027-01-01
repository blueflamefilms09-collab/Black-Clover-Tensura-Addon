p='WindLightSpells.java'; s=open(p).read()
def sub(a,b,c=1):
    global s
    assert s.count(a)==c,(a,s.count(a)); s=s.replace(a,b)
sub('GALE.draw(m, head - 2.4f, y,', 'GALE.draw(m, Math.max(2.2f, head - 2.4f), y,')
sub('float sx = 1.9f, sy = -1.45f + 0.15f * up, R = 1.55f * p * up;', 'float sx = 2.5f, sy = -1.45f + 0.15f * up, R = 1.4f * p * up;')
# first person: the sword and its light climb stay above the eyes of the one it is round
sub('rise = back(t / 9), sy = 1.7f + 0.5f * rise;', 'rise = back(t / 9), sy = 2.6f + 0.35f * rise;')
sub('DWELLER.draw(m, 0, sy, 0, 0.085f * (0.5f + 0.5f * clamp(rise))', 'DWELLER.draw(m, 0, sy, 0, 0.066f * (0.5f + 0.5f * clamp(rise))')
sub('float tip = sy + 3.7f;', 'float tip = sy + 3.0f;')
sub('set(i, cos(a) * q, 0.3f + (tip - 0.3f) * f, sin(a) * q,', 'set(i, cos(a) * q, 2.1f + (tip - 2.1f) * f, sin(a) * q,')
sub('clamp((t - born) / 13), far', 'clamp((t - born) / 18), far')
sub('if (t < born || o >= 1) continue;\n            for (int k = 0; k < 2; k++)', 'if (t < born || o >= 1) continue;\n            for (int k = 0; k < 2; k++)')
open(p,'w').write(s)
