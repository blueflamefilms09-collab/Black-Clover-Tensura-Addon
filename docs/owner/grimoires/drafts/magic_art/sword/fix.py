import sys
s = open('SwordSpells.java').read()
def rep(a, b, n=1):
    global s
    assert s.count(a) == n, (a[:60], s.count(a)); s = s.replace(a, b)
# origin: the crescent bows sideways so it reads from behind
rep('''        crescent(m, x, 0.25f, 0, 1, 0, 0, 0, uy, uz, 2.9f * s * size, 1.22f, 1.5f * s * size * thin, GOLD, AMBER, thin);
        crescent(m, x - 1.1f * s, 0.25f, 0, 1, 0, 0, 0, uy, uz, 2.2f * s * size, 1.1f, 0.55f * s * size * thin, PALE, GOLD, 0.8f * thin);''',
'''        crescent(m, x, 0.25f, 0, 0.6f, 0.41f, -0.69f, 0, uy, uz, 2.9f * s * size, 1.22f, 1.5f * s * size * thin, GOLD, AMBER, thin);
        crescent(m, x - 1.1f * s, 0.25f, 0, 0.6f, 0.41f, -0.69f, 0, uy, uz, 2.3f * s * size, 1.1f, 0.6f * s * size * thin, PALE, GOLD, 0.8f * thin);''')
# barrage fin
rep('crescent(m, x, 0.15f, 0, 1, 0, 0, 0, 1, 0, 1.75f * s * size, 1.3f, 0.75f * s * size, GOLD, UMBER, left);',
    'crescent(m, x, 0.2f, 0, 0.72f, 0, -0.69f, 0, 1, 0, 2.1f * s * size, 1.25f, 0.95f * s * size, GOLD, UMBER, left);')
rep('0.15f + i * 1.45f * s * size, 0, -Math.min', '0.2f + i * 2.0f * s * size, 1.4f * s * size, -Math.min')
# eon
rep('crescent(m, x, 0.6f, 0, 1, 0, 0, 0, uy, uz, 4.4f * s * size,', 'crescent(m, x, 0.6f, 0, 0.6f, 0.51f, -0.62f, 0, uy, uz, 4.4f * s * size,')
rep('crescent(m, x - back, 0.6f, 0, 1, 0, 0, 0, uy, uz,', 'crescent(m, x - back, 0.6f, 0, 0.6f, 0.51f, -0.62f, 0, uy, uz,')
# ripper: bigger claws
rep('-side * 0.55f * (out - 0.3f), side > 0 ? 0 : PI, 0.052f * s', '-side * 0.55f * (out - 0.3f), side > 0 ? 0 : PI, 0.084f * s')
rep('side * 0.75f, side > 0 ? 0 : PI, 0.027f * s', 'side * 0.75f, side > 0 ? 0 : PI, 0.04f * s')
rep('cut(m, L * 0.9f, i * 0.42f * s, i * 0.42f * s, 0.25f, 1.25f * s * rake, -1.25f * s * rake, 0.085f * s', 'cut(m, L * 0.9f, i * 0.55f * s, i * 0.55f * s, 0.25f, 1.6f * s * rake, -1.6f * s * rake, 0.14f * s')
# flurry blades
rep('side * 0.5f, 0.043f * p, tone(fade, WHITE));', 'side * 0.5f, 0.05f * p, tone(fade, WHITE));')
# step: afterimages stand wider
rep('z = i % 2 == 0 ? 0.85f : -0.85f', 'z = i % 2 == 0 ? 1.35f : -1.35f')
rep('PI / 2, 0.055f * p, tone(keep', 'PI / 2, 0.07f * p, tone(keep')
# light edge: wider
rep('float half = 1.05f * s * born, back = x - 1.9f * s;', 'float half = 1.6f * s * born, back = x - 1.9f * s;')
rep('0.13f * s * (1 - f) + 0.01f, alpha(blend(WHITE, GOLD', '0.26f * s * (1 - f) + 0.01f, alpha(blend(WHITE, GOLD')
rep('glint(m, x + 0.2f * s, 0, 0, 1.05f * s * born, roll * 0.5f, PALE, 0.9f * left);', 'glint(m, x + 0.2f * s, 0, 0, 2.0f * s * born, roll * 0.5f, GOLD, 0.9f * left);')
rep('case EDGE -> edgeHit(m, t, dur, p * 2);', 'case EDGE -> edgeHit(m, t, dur, p * 2.7f);')
# wave: a toothed crest, lighter veins, bigger
rep('size = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), R = 2.3f * s * size, y = -0.55f;', 'size = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), R = 2.8f * s * size, y = -0.6f;')
rep('lift = 0.95f * s * k * size * k0;', 'lift = (i % 2 == 0 ? 1.6f : 0.95f) * s * k * size * k0;')
rep('m.node(c - 1.0f * s * k, y + lift * 0.25f - 0.3f * s * k, z, 0.4f, 0.4f, alpha(NAVY, left));\n            }', 'm.node(c - 1.0f * s * k, y + lift * 0.25f - 0.3f * s * k, z, 0.4f, 0.4f, alpha(NAVY, left));\n            }\n')
rep('''            m.ribbon(RIBBON, true, 1, -t * 0.1f);
        }
        for (int i = 0, k = m.some(9, 4);''', '''            m.ribbon(RIBBON, true, 1, -t * 0.1f);
            for (int v = -2; v <= 2; v++) {                                        // white veins over the face of the wave
                float a = v * 0.42f + 0.12f, c = lx + (cos(a) - 1) * R * 0.75f, z = sin(a) * R * k0, lift = 1.2f * s * size * k0 * cos(a / 1.25f * PI / 2);
                m.point(c, y, z, 0.01f, alpha(WHITE, left)); m.point(c - 0.35f * s, y + lift * 0.85f, z * 1.06f, 0.08f * s, alpha(WHITE, left)); m.point(c - 0.95f * s, y + lift * 0.8f, z * 1.14f, 0.005f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 1, 0);
            }
        }
        for (int i = 0, k = m.some(9, 4);''')
# breaker: five separate toothed lips
rep('w = (0.5f + 1.1f * k) * s;\n            int n = m.some(8, 5);', 'w = (0.35f + 0.65f * k) * s;\n            int n = m.some(8, 6);')
rep('float f = j * 2f / n - 1, hh = high * (1 - 0.55f * f * f), q = R - 0.55f * f * f * s,', 'float f = j * 2f / n - 1, hh = high * (1 - 0.8f * f * f) * (j % 2 == 0 ? 1.15f : 0.65f), q = R - 0.8f * f * f * s,')
rep('m.node(x + c * 0.35f * s, floor + hh * 0.78f, z + d * 0.35f * s,', 'm.node(x + c * 0.75f * s, floor + hh * 0.55f, z + d * 0.75f * s,')
# cleave: the lip is an upward crescent, not an arch
a = s.index('        int n = m.some(16, 8);\n        for (int i = 0; i <= n; i++) {                                           // the climbing lip')
b = s.index('        for (int i = 0, k = m.some(11, 5); i < k; i++) {')
s = s[:a] + '''        crescent(m, x, y + 0.5f * s, 0, 0.42f, 0.91f, 0, 0, 0, 1, R, 1.35f, 1.25f * s, AZURE, NAVY, left);      // the climbing edge, horns down
        for (int i = -1; i < 2; i++) crescent(m, x - 0.9f * s, y - 0.75f * s, i * 1.25f * s, 0.42f, 0.91f, 0, 0, 0, 1, 0.75f * s, 1.3f, 0.3f * s, ICE, AZURE, 0.9f * left);
''' + s[b:]
rep('float b = (i * 2f / (k - 1) - 1) * 1.1f, z = sin(b) * R, q = y - 1.0f * s * (1 - cos(b)) - 0.6f * s,', 'float b = (i * 2f / (k - 1) - 1) * 1.1f, z = sin(b) * R, q = y - 1.0f * s * (1 - cos(b)) - 0.4f * s,')
# barrage stand: a little smaller and lower
rep('d * 0.22f, -a, 0.052f, tone(gone, WHITE));', 'd * 0.22f, -a, 0.047f, tone(gone, WHITE));')
# summons bigger
rep('book(m, bx, by, bz, -cos(a), -sin(a), open, 0.031f * s, gone);', 'book(m, bx, by, bz, -cos(a), -sin(a), open, 0.043f * s, gone);')
rep('size = 0.036f * s;\n            PaintFigure.rest();', 'size = 0.046f * s;\n            PaintFigure.rest();')
rep('size = 0.039f * s, y = 0.85f;', 'size = 0.05f * s, y = 0.98f;')
rep('R = mix(1.45f, 0.65f, give) * s', 'R = mix(1.6f, 0.75f, give) * s')
# verdict bigger
rep('size = 0.1f * s;\n        float y = floor + 44 * size', 'size = 0.135f * s;\n        float y = floor + 44 * size')
rep('d = (0.7f + 1.9f * k) * s, left = 1 - smooth((h - 0.35f) / 0.5f), tall = (i % 2 == 0 ? 2.3f : 1.45f)', 'd = (0.8f + 2.0f * k) * s, left = 1 - smooth((h - 0.45f) / 0.5f), tall = (i % 2 == 0 ? 3.4f : 2.2f)')
rep('0.21f * s * left, 0.1f * s, 0.25f', '0.36f * s * left, 0.18f * s, 0.25f')
# skyfall: the rift stays and is larger
rep('sky = 5.4f;', 'sky = 4.9f;')
rep('float open = span(t, -1, 1.5f, 6, 11);', 'float open = span(t, -1, 1.2f, dur - 8, dur - 2);')
rep('m.point(f * 1.55f * s * mix(0.4f, 1, open), sky + jag, f * 0.5f * s, pass == 0 ? 0.62f * w + 0.01f : 0.34f * w + 0.005f,', 'm.point(f * 0.6f * s * mix(0.4f, 1, open), sky + jag, f * 2.1f * s * mix(0.4f, 1, open), pass == 0 ? 0.85f * w + 0.01f : 0.5f * w + 0.005f,')
rep('quiver + 0.0001f, -1, 0, PI / 2 + 0.6f, size,', 'quiver + 0.0001f, -1, 0, 0.55f, size,')
rep('size = 0.072f * s, sky', 'size = 0.08f * s, sky')
# sovereign: walls of light, taller and solid
rep('top = (0.9f + 1.5f * rnd(i + side * 40, 7) * (i % 2)) * s * grow * out * (f < 0.06f || f > 0.97f ? 0.3f : 1);', 'top = (1.7f + 2.2f * rnd(i + side * 40, 7) * (i % 2)) * s * grow * (0.3f + 0.7f * out) * (f < 0.06f || f > 0.97f ? 0.3f : 1);')
rep('''m.node(xx, GROUND, side * 1.35f * s, 0.4f, 0.4f, alpha(WHITE, out)); m.node(xx, GROUND + top * 0.45f, side * 1.4f * s, 0.4f, 0.4f, alpha(GOLD, out)); m.node(xx, GROUND + top, side * 1.55f * s, 0.4f, 0.4f, alpha(AMBER, 0.15f * out));''',
    '''m.node(xx, GROUND, side * 1.6f * s, 0.5f, 0.5f, alpha(WHITE, out)); m.node(xx, GROUND + top * 0.4f, side * 1.75f * s, 0.5f, 0.5f, alpha(GOLD, out)); m.node(xx, GROUND + top, side * 2.1f * s, 0.5f, 0.5f, alpha(AMBER, 0.25f * out));''')
rep('cut(m, (2 + L) / 2, GROUND + 0.12f, side * 1.35f * s,', 'cut(m, (2 + L) / 2, GROUND + 0.12f, side * 1.6f * s,')
rep('out = 1 - smooth((t - 11) / (dur - 11));', 'out = 1 - smooth((t - 13) / (dur - 13));')
open('SwordSpells.java', 'w').write(s)
m = open('models.py').read()
a = m.index("box(r, 0, -3, 0, 24, 5, 5, 'gold'"); b = m.index("box(r, 0, -3, 0, 6, 6, 6.4, 'gem'")
m = m[:a] + '''box(r, 0, -3, 0, 18, 5, 5, 'gold', art='plate')                  # the crown band
for x, h, w in ((0, 13, 3.4), (-5.4, 8, 2.8), (5.4, 8, 2.8)):
    box(r, x, 2, 0, w, h, 2.8, 'gold', art='plate'); box(r, x, 2 + h, 0, w * .55, 2.6, 2.4, 'light')
for s in (1, -1):
    box(r, s * 9.4, -2, 0, 3.0, 10, 3.6, 'gold', art='plate', rot=(0, 0, -s * 22))
    box(r, s * 11.4, 7, 0, 2.0, 3, 2.6, 'light')
    box(r, s * 11.4, -5, 0, 5, 3.0, 3.4, 'gold', rot=(0, 0, -s * 20))
''' + m[b:]
m = m.replace("box(r, 0, -18, 0, 4, 15, 4, 'bone', art='bands')\nbox(r, 0, -23, 0, 7, 5, 6, 'gold', art='plate')\nfor x in (-2.6, 0, 2.6): box(r, x, -26, 0, 1.6, 3, 4, 'gold')",
              "box(r, 0, -13, 0, 4, 10, 4, 'bone', art='bands')\nbox(r, 0, -17, 0, 6.4, 4.4, 5.6, 'gold', art='plate')")
open('models.py', 'w').write(m)
