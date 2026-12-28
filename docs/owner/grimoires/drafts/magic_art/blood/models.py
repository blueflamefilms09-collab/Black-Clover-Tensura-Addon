"""Blood Magic figures: the Red Beast (upper body, eyeless, gaping mouth, clawed hands), a small running one, a scythe, the puppet hand, a cross and a spike of hardened blood. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['blood'] = ramp('1E0105 320308 4C050F 6C0915 8E0E1E B41A2E')
R['clot'] = ramp('150003 240207 37040B 500711 6C0D18')
R['hard'] = ramp('560610 800C1C AE1A2E DC3446 FF6A74')
R['edge'] = ramp('C8182C EE3448 FF6A72 FF9CA0 FFD8DA')
R['tooth'] = ramp('A89290 CCB8B4 EEDFD8 FFF6EE')
R['maw'] = ramp('0A0002 140004 200207 2E030B')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light)
    h, w = light.shape
    if f['mat'] in ('blood', 'clot') and min(h, w) > 2:            # the painted bright rim of the liquid
        c = np.array((214, 38, 60) if f['mat'] == 'blood' else (196, 28, 48), float)
        out[0, :] = out[0, :] * .25 + c * .75; out[:, 0] = out[:, 0] * .55 + c * .45
        if h > 6 and w > 4: out[2:h // 2, 2] = out[2:h // 2, 2] * .4 + np.array((236, 112, 126)) * .6
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='blood', art='flow', rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

# ------------------------------------------------ the Red Beast: upper body only, no eyes, a mouth that gapes
model('blood_beast')
body = bone('body', -1, 0, 0, 0)
b(body, 0, 0, 0, 6, 6, 5, 'clot'); b(body, 0, 4, 0, 9, 7, 7); b(body, 0, 9, .5, 15, 9, 9); b(body, 0, 16, -.5, 21, 5, 8)
for s in (1, -1):
    b(body, s * 4, 11, 4.2, 6.5, 6, 2, rot=(8, 0, -s * 8)); b(body, s * 11, 19, -1, 4, 5, 4, 'hard', rot=(0, 0, -s * 30), at=(s * 11, 19, -1))      # a shard out of each shoulder
    b(body, s * 2.6, -5, 0, 2.6, 7, 2.6, 'clot', rot=(0, 0, s * 14), at=(s * 2, 1, 0))
b(body, 0, -7, 0, 2.5, 8, 2.5, 'clot')
for k, (y, z) in enumerate(((10, -4.6), (15, -5.0), (20, -4.4))): b(body, 0, y, z, 2.6, 4, 2.6, 'hard', rot=(-35, 0, 0), at=(0, y, z))   # spine
head = bone('head', body, 0, 21, 1.5)
b(head, 0, 24.5, 3, 11, 6, 10); b(head, 0, 29.5, 2, 9, 2.5, 8); b(head, 0, 23.0, -1.0, 9, 4, 5); b(head, 0, 27.0, 8.0, 9, 2.6, 2.6, rot=(-12, 0, 0))
b(head, 0, 23.4, 2.0, 9, 1.4, 9, 'maw', 'throat')
for x in (-4.2, -2.4, -.8, .8, 2.4, 4.2): b(head, x, 22.0 if abs(x) < 4 else 21.0, 7.6, 1.1, 2.6 if abs(x) < 4 else 3.6, 1.1, 'tooth', None)
for s in (1, -1):
    for z in (5.4, 3.2, 1.0): b(head, s * 4.8, 22.2, z, 1.0, 2.4, 1.1, 'tooth', None)
jaw = bone('jaw', head, 0, 23, -1.0)
b(jaw, 0, 17.6, 3, 10, 3, 9.6); b(jaw, 0, 20.2, 2.6, 8, .8, 8, 'maw', 'throat'); b(jaw, 0, 18.4, -1.6, 8, 5, 3, 'clot')
for x in (-3.8, -1.9, 0, 1.9, 3.8): b(jaw, x, 20.6, 7.0, 1.1, 2.2 if abs(x) < 3 else 3.2, 1.1, 'tooth', None)
for s in (1, -1):
    for z in (4.6, 2.2): b(jaw, s * 4.4, 20.6, z, 1.0, 1.8, 1.0, 'tooth', None)
b(jaw, 0, 14.5, 6, 2, 3.5, 2, 'blood')
for s, n in ((1, 'A'), (-1, 'B')):
    arm = bone('arm' + n, body, s * 11, 19, 0)
    b(arm, s * 11.5, 15, 0, 6, 6, 6); b(arm, s * 12.5, 7, 0, 4.4, 9, 4.4)
    fore = bone('fore' + n, arm, s * 12.5, 8, 0)
    b(fore, s * 12.5, -4, 0, 6, 12, 6); b(fore, s * 12.5, -1, -3.4, 2, 7, 2, 'hard', rot=(28, 0, 0), at=(s * 12.5, 4, -3))
    hand = bone('hand' + n, fore, s * 12.5, -4, 0)
    b(hand, s * 12.5, -9, .5, 8, 6, 6)
    for k, x in enumerate((-3, -1, 1, 3)):
        b(hand, s * 12.5 + x, -14, 1.6, 1.6, 6, 1.8, 'hard', None, rot=(-12, 0, x * 4), at=(s * 12.5 + x, -8, 1.6))
        b(hand, s * 12.5 + x * 1.25, -18, 3.0, 1.0, 5, 1.2, 'edge', None, rot=(-30, 0, x * 5), at=(s * 12.5 + x * 1.25, -13, 3.0))
    b(hand, s * 8.5, -10, 2.5, 2, 5, 2, 'hard', None, rot=(-30, 0, s * 35), at=(s * 8.5, -6, 2.5))

# ------------------------------------------------ a small one that runs on its two great hands, its body running out into a tail
model('blood_pup')
body = bone('body', -1, 0, 8, 0)
b(body, 0, 5.5, 1, 8, 7, 7); b(body, 0, 5, -3.5, 6, 5.5, 4, rot=(-14, 0, 0)); b(body, 0, 11, 0, 2, 3, 4, 'hard', rot=(-30, 0, 0))
b(body, 0, 8.5, 6, 7, 5, 6)                                   # head: no eyes, the upper jaw
b(body, 0, 8.0, 9.4, 6, 1.0, .8, 'edge', None)
for x in (-2.6, -.9, .9, 2.6): b(body, x, 6.4, 8.6, 1.0, 2.2, 1.0, 'tooth', None)
jaw = bone('jaw', body, 0, 7, 3.5)
b(jaw, 0, 3.4, 6, 6, 2, 5.6, 'clot'); b(jaw, 0, 5.2, 5.8, 4.8, .6, 4.6, 'maw', 'throat')
for x in (-2.2, 0, 2.2): b(jaw, x, 5.4, 8.4, .9, 1.8, .9, 'tooth', None)
for s, n in ((1, 'A'), (-1, 'B')):
    arm = bone('arm' + n, body, s * 4.5, 10, 1.5)
    b(arm, s * 5.4, 5, 1.5, 3.4, 6, 3.6); b(arm, s * 5.8, 0, 2.5, 4.4, 6, 4.4); b(arm, s * 5.8, -.4, 4.4, 5, 2.4, 3)
    for x in (-1.6, 0, 1.6): b(arm, s * 5.8 + x, -.4, 6.6, 1.0, 1.4, 2.6, 'edge', None)
tail = bone('tail', body, 0, 7, -5)
b(tail, 0, 5, -7, 4.4, 4, 5); b(tail, 0, 5.2, -11, 3, 2.8, 4.4, 'clot'); b(tail, 0, 5.6, -14.6, 1.8, 1.8, 3.6, 'clot'); b(tail, 0, 6, -18, 1.2, 1.2, 2, 'blood')

# ------------------------------------------------ the scythe: a shaft of clotted blood, a blade like a crescent with a bright edge
model('blood_scythe')
s0 = bone('body', -1, 0, 0, 0)
b(s0, 0, 0, 0, 2.4, 46, 2.4, 'clot'); b(s0, 0, -3, 0, 3.6, 4, 3.6, 'hard', None); b(s0, 0, -6.5, 0, 1.4, 4, 1.4, 'edge', None)
for y in (6, 9, 12, 15, 30): b(s0, 0, y, 0, 3.2, 1.4, 3.2, 'blood')
b(s0, 0, 41, 0, 5, 8, 4.4); b(s0, 0, 49, 0, 2, 5, 2, 'hard', None)
# the blade leaves along +z in steps that fall away: a thick back, a thin bright edge under it
blade = [(2, 40.5, 6, 8), (7, 40.0, 6, 8.5), (12, 38.6, 5.5, 8), (16.6, 36.4, 4.6, 7.4), (20.6, 33.4, 4, 6.8), (23.8, 29.8, 3.2, 6.0), (26.2, 25.8, 2.4, 5.2), (27.8, 21.8, 1.6, 4.2), (28.6, 18.4, 1, 3)]
for i, (z, y, w, h) in enumerate(blade):
    d = blade[i + 1][0] - z if i + 1 < len(blade) else 1.6
    b(s0, 0, y + h * .45, z, 1.6, h * .55, d + .8, 'blood'); b(s0, 0, y + h * .12, z, 1.1, h * .36, d + .8, 'hard', None); b(s0, 0, y - h * .08, z, .7, h * .22, d + .8, 'edge', None)
for z, y in ((5, 49), (11, 47.6)): b(s0, 0, y, z, 1.2, 3.4, 2.2, 'hard', None, rot=(-35, 0, 0), at=(0, y, z))
b(s0, 0, 41, -4.5, 2, 4, 6, 'blood'); b(s0, 0, 42, -8.5, 1.2, 2, 3, 'edge', None)

# ------------------------------------------------ the hand that holds the strings: palm down, fingers forward and down
model('blood_hand')
p = bone('palm', -1, 0, 0, 0)
b(p, 0, -2, 0, 14, 3.6, 10); b(p, 0, 1.6, -.5, 9, 1.6, 7, 'blood'); b(p, 0, -1.6, -8, 7, 4, 7, 'clot'); b(p, 0, -.6, -13, 3.4, 3, 4, 'clot')
for k, x in enumerate((-6.3, -2.1, 2.1, 6.3)):
    f = bone('finger%d' % k, p, x, -.5, 5)
    ln = 1.0 if k in (1, 2) else .82
    b(f, x, -2, 5 + 3.5 * ln, 2.4, 2.8, 7 * ln); b(f, x, -7 * ln - 1, 5 + 7 * ln, 2.1, 7 * ln, 2.3); b(f, x, -7 * ln - 4, 5 + 7 * ln, 1.3, 3, 1.3, 'edge', None)
t = bone('thumb', p, -6, -1, 0)
b(t, -9.4, -2.4, 1, 5.6, 2.8, 3, rot=(0, 20, 0)); b(t, -12, -7, 2.4, 2.3, 6, 2.5); b(t, -12, -9.6, 2.4, 1.3, 2.8, 1.3, 'edge', None)

# ------------------------------------------------ a cross of blood
model('blood_cross')
c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 4, 32, 3, 'clot'); b(c, 0, 20, 0, 20, 4, 3.4, 'clot'); b(c, 0, 31.5, 0, 5.4, 3, 4, 'hard', None)
for s in (1, -1): b(c, s * 10.6, 19.4, 0, 2.4, 5.2, 4, 'hard', None); b(c, s * 6.8, 15.4, 0, 1.2, 4.6, 1.2, 'edge', None); b(c, s * 3, 0, 0, 2.6, 5, 3.4, 'clot', rot=(0, 0, s * 24), at=(s * 3, 5, 0))
b(c, 3.2, 16.8, 0, 1.0, 3.2, 1.0, 'edge', None); b(c, 0, 0, 0, 10, 1.6, 8, 'clot'); b(c, 0, 20.4, 0, 3.2, 3.2, 4.4, 'hard', None, rot=(0, 0, 45))

# ------------------------------------------------ a spike of hardened blood
model('blood_spike')
k = bone('body', -1, 0, 0, 0)
b(k, 0, 0, 0, 8, 6, 8, 'clot', rot=(0, 20, 0)); b(k, 0, 5, 0, 6, 7, 6, 'blood', rot=(0, 45, 0)); b(k, 0, 11, 0, 4.2, 7, 4.2, 'blood', rot=(0, 15, 0)); b(k, 0, 17, 0, 2.6, 6, 2.6, 'hard', None, rot=(0, 40, 0)); b(k, 0, 22.4, 0, 1.2, 5, 1.2, 'edge', None)
b(k, 3.4, 2, 1, 2.6, 9, 2.6, 'blood', rot=(0, 0, -24), at=(3.4, 2, 1)); b(k, -3.2, 1, -1, 2.2, 7, 2.2, 'hard', None, rot=(10, 0, 28), at=(-3.2, 1, -1))

finish(sys.argv[1], 'magic_kit_draft', 512)
