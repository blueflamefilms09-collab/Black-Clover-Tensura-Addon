"""Beast Magic figures: blocky spectral animals of golden-brown mana. Own designs. Front +z, up +y.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['hide'] = ramp('3A1604 68300A A05A14 D48C24 F4BC48 FFE492')
R['mane'] = ramp('280A00 521A02 862E04 B84C08 E67612 FFA62C')
R['belly'] = ramp('6A3C14 A86C28 D8A04C F6CC7A FFEAB0')
R['horn'] = ramp('6A4A2A A8845A D8BC8A F4E4BC FFF8E0')
R['dark'] = ramp('100400 200A02 341204 4C1E08 683010')
R['maw'] = ramp('200000 3A0402 5E0A06 8A160C')
R['holy'] = ramp('4A2E04 84580C B88418 E0AE3C F4D470 FFF0B4')
R['white'] = ramp('8A7040 BCA470 E0CC98 F4E8C0 FFF8E4')
R['cheetah'] = ramp('5A3404 94600C C89418 EEC234 FFE270 FFF4B4')
R['tiger'] = ramp('5A1C00 96340200 CC5A06 F4861C FFAE44 FFD888'.replace('96340200', '963402'))
R['rhino'] = ramp('2A1A10 4A3220 6E5034 96724E BC9A70 DCC49A')
R['bogey'] = ramp('060208 10060E 1E0C16 32141A 4C2018 6E3016')
R['ember'] = ramp('8A1800 D03800 FF6A08 FFAA20 FFE060')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light); h, w = light.shape; m = f['mat']; g = seed('p', f['id'])
    if m == 'cheetah' and min(h, w) > 3:                                    # spots
        for _ in range(max(1, h * w // 22)):
            y, x = g.integers(0, h - 1), g.integers(0, w - 1); out[y:y + 2, x:x + 2] = (52, 24, 4)
    if m == 'tiger' and min(h, w) > 3:                                      # stripes, broken and slanting
        yy, xx = np.mgrid[0:h, 0:w]; s = ((xx + (yy // 2) + (g.random() * 7)) % 6 < 1.6) if w >= h else ((yy + (xx // 2) + (g.random() * 7)) % 6 < 1.6)
        out[s & (noise(g, h, w, 4) > .34)] = (44, 12, 0)
    if m in ('hide', 'holy', 'mane', 'rhino', 'horn', 'ember') and min(h, w) > 3:       # the bright edge of mana
        c = np.array({'hide': (255, 214, 110), 'holy': (255, 253, 232), 'mane': (255, 150, 40), 'rhino': (236, 204, 150), 'horn': (255, 250, 230), 'ember': (255, 230, 120)}[m], float)
        out[0, :] = out[0, :] * .35 + c * .65; out[:, 0] = out[:, 0] * .7 + c * .3
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='hide', art='flow', rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def _scale(bn, k):
    o = B[bn][3]
    for f in F:
        if f['bone'] == bn: f['p'] = [o + (q - o) * k for q in f['p']]
def eyes(bn, x, y, z, w=2.2, h=1.4):
    for s in (1, -1): b(bn, s * x, y, z, w, h, .5, 'ember', 'eye')

# ------------------------------------------------ a charging bull: head down, horns forward, a great hump
model('beast_bull')
body = bone('body', -1, 0, 12, 0)
b(body, 0, 9, 4, 15, 14, 11, 'hide'); b(body, 0, 21, 3, 11, 4, 9, 'mane'); b(body, 0, 10, -5, 12, 11, 9); b(body, 0, 10, -13, 11, 10, 8)
b(body, 0, 8, 4, 12, 2, 9, 'belly')
for z, y in ((2, 25), (-3, 21.5), (-8, 21)): b(body, 0, y, z, 2.6, 3.4, 3.6, 'mane', rot=(-30, 0, 0), at=(0, y, z))
for k, (y, z, a) in enumerate(((17, -18, 40), (21, -21, 70), (25, -21.5, 110))): b(body, 0, y, z, 2.2, 5.5, 2.2, 'mane', rot=(-a, 0, 0), at=(0, y, z))
head = bone('head', body, 0, 16, 9)
b(head, 0, 9, 13, 11, 11, 9); b(head, 0, 7, 18.5, 8, 7, 4, 'belly'); b(head, 0, 18, 12.5, 12, 4, 8, 'mane')
b(head, 0, 8, 20.6, 5, 2.6, 1, 'dark', None)
for s in (1, -1): b(head, s * 2.2, 11, 20.6, 1.6, 1.4, .8, 'ember', None)
eyes(head, 3.2, 15, 17.7, 2.6, 1.6)
for s in (1, -1):
    b(head, s * 8.6, 16, 13, 8, 4.6, 4.6, 'horn', None, rot=(0, 0, s * 10), at=(s * 5, 18, 13))
    b(head, s * 13.8, 18, 13.6, 4.4, 8, 4.2, 'horn', None, rot=(0, 0, -s * 22), at=(s * 13, 19, 13.6))
    b(head, s * 16.2, 24.6, 14.4, 3.0, 6, 3.0, 'horn', None, rot=(18, 0, s * 6), at=(s * 16, 25, 14.4))
    b(head, s * 15.6, 29.6, 16.8, 1.8, 4.6, 1.8, 'horn', None, rot=(36, 0, s * 20), at=(s * 16, 30, 16))
    b(head, s * 6.6, 12, 10, 4, 2.4, 2, 'mane', rot=(0, 0, -s * 25), at=(s * 5, 13, 10))
for name, x, z, th in (('legFR', 6, 6, 5.4), ('legFL', -6, 6, 5.4), ('legBR', 5, -13, 4.6), ('legBL', -5, -13, 4.6)):
    leg = bone(name, body, x, 12, z)
    b(leg, x, 5, z, th, 8, th + .6); b(leg, x, 1.6, z + .4, th - .8, 4, th - .6); b(leg, x, 0, z + .8, th, 2, th + .4, 'dark')

# ------------------------------------------------ the lion's head: a mane like a sunburst, jaws that open
model('beast_lion')
head = bone('head', -1, 0, 0, 0)
b(head, 0, -2, 1, 14, 13, 11); b(head, 0, 1, 12, 9, 6, 11, 'belly'); b(head, 0, 7.0, 12, 4, 3, 10, 'hide'); b(head, 0, 5.2, 18.2, 4.4, 2.4, 1.2, 'dark', None)
b(head, 0, 9.4, 6, 12, 2.6, 3.4, 'hide', rot=(14, 0, 0))
eyes(head, 3.6, 7.0, 6.8, 3.0, 1.8)
for s in (1, -1):
    b(head, s * 3.4, -2.6, 16.6, 1.5, 4.4, 1.5, 'horn', None); b(head, s * 1.4, -.8, 17.2, 1.0, 2.2, 1.0, 'horn', None)
    b(head, s * 8.6, 16.4, 1.4, 6, 6.4, 3, 'hide', rot=(0, 0, -s * 18), at=(s * 8, 17, 1.4)); b(head, s * 8.6, 17, 3.1, 3, 3.8, .6, 'maw', None, rot=(0, 0, -s * 18), at=(s * 8, 17, 1.4))
    b(head, s * 7.6, 0, 3.0, 2.6, 5, 3, 'belly', rot=(0, 0, s * 30), at=(s * 7, 2, 3))
b(head, 0, 1.2, 11, 8, 1.2, 11, 'maw', 'throat')
# the mane: a great block of hair round the face, stepping back, with a short ragged edge
b(head, 0, -7, -1.6, 24, 25, 6, 'mane'); b(head, 0, -4, -7, 19, 20, 5.4, 'ember'); 
for x, y, rz in ((-5, 9, 20), (4, 11, -15), (0, 2, 5), (-7, -1, 35), (7, 0, -35), (1, -6, 0)): b(head, x, y, -11, 6, 8, 3.4, 'mane' if x % 2 else 'ember', rot=(-14, 0, rz), at=(x, y + 4, -11))
for s in (1, -1):
    b(head, s * 9.6, -3, 2.2, 5.4, 17, 3, 'ember'); b(head, s * 13.4, 0, -2.4, 4, 13, 5, 'ember')
b(head, 0, 11.6, 2.4, 14, 5, 3.6, 'ember'); b(head, 0, -8.6, 1.4, 13, 5, 3.6, 'ember')
for k in range(12):
    a = 2 * math.pi * (k + .5) / 12; dx, dy = math.sin(a), math.cos(a); deg = -math.degrees(a)
    b(head, dx * 13.4, 3 + dy * 13.6, -3.4, 4.6, 6.4 + 2 * (k % 2), 3.4, 'mane' if k % 2 else 'ember', rot=(0, 0, deg), at=(dx * 13.4, 6 + dy * 13.6, -3.4))
jaw = bone('jaw', head, 0, 0, 1)
b(jaw, 0, -4.4, 11, 9, 3.4, 14, 'belly'); b(jaw, 0, -1.2, 11, 7, .7, 12.6, 'maw', 'throat'); b(jaw, 0, -6.6, 2.0, 7, 2.4, 6, 'mane')
for s in (1, -1):
    b(jaw, s * 3.2, -1.4, 17, 1.3, 3.2, 1.3, 'horn', None); b(jaw, s * 1.2, -1.2, 17.4, .9, 1.6, .9, 'horn', None)

# ------------------------------------------------ wolves: the pack (golden brown) and the hunting hound (holy white-gold)
def wolf(name, mat, dark, tip):
    model(name)
    body = bone('body', -1, 0, 9, 0)
    b(body, 0, 7, 3, 8, 8, 8, mat); b(body, 0, 7.6, -4, 6, 6, 7, mat); b(body, 0, 13, 4, 7, 3, 6, dark, rot=(-12, 0, 0))
    for z, y in ((2, 16), (-2.4, 13.6)): b(body, 0, y, z, 2, 2.6, 3, dark, rot=(-35, 0, 0), at=(0, y, z))
    head = bone('head', body, 0, 13, 7)
    b(head, 0, 11, 10, 7, 7, 6, mat); b(head, 0, 11.6, 15, 4, 3, 5, tip); b(head, 0, 14.2, 17.2, 2, 1.4, 1.2, 'dark', None)
    eyes(head, 1.9, 15, 13.0, 1.8, 1.2)
    for s in (1, -1):
        b(head, s * 2.6, 17.6, 9, 2.2, 4.4, 1.4, mat, rot=(-14, 0, -s * 16), at=(s * 2.4, 17.6, 9))
        b(head, s * 4.4, 11.4, 9.4, 2.4, 3.6, 3, dark, rot=(0, 0, s * 35), at=(s * 3.6, 13, 9.4))
        b(head, s * 1.5, 9.8, 16.8, .8, 2.0, .8, 'horn', None)
    jaw = bone('jaw', head, 0, 11.4, 11)
    b(jaw, 0, 9.2, 14, 3.6, 2, 6, tip); b(jaw, 0, 11.0, 14, 2.6, .5, 5.2, 'maw', 'throat')
    for s in (1, -1): b(jaw, s * 1.4, 11, 16.4, .8, 1.6, .8, 'horn', None)
    for nm, x, z in (('legFR', 3.2, 4.6), ('legFL', -3.2, 4.6), ('legBR', 2.6, -5.4), ('legBL', -2.6, -5.4)):
        leg = bone(nm, body, x, 9.5, z)
        b(leg, x, 4.4, z, 3.0, 5.6, 3.4, mat); b(leg, x, 1, z + .2, 2.4, 4, 2.6, mat); b(leg, x, 0, z + 1.0, 3.0, 1.8, 3.8, tip)
    tail = bone('tail', body, 0, 12, -7)
    b(tail, 0, 10.4, -10, 3.6, 3.6, 6, mat, rot=(18, 0, 0)); b(tail, 0, 12, -15, 4.2, 4.2, 5, dark, rot=(30, 0, 0)); b(tail, 0, 14.4, -18.8, 2.4, 2.4, 3.6, tip, rot=(38, 0, 0))
wolf('beast_wolf', 'hide', 'mane', 'belly')
wolf('beast_hound', 'holy', 'white', 'white')

# ------------------------------------------------ the howling wolf (holy white-gold): sat on its haunches, chest out, head thrown back to the sky
model('beast_howl')
body = bone('body', -1, 0, 0, 0)
b(body, 0, 2, -5, 9, 9, 10, 'holy', rot=(-22, 0, 0), at=(0, 6, -5)); b(body, 0, 7, -1, 9.4, 14, 8.6, 'holy', rot=(-32, 0, 0), at=(0, 12, 0)); b(body, 0, 14, 1.6, 11, 9, 8.4, 'holy', rot=(-20, 0, 0), at=(0, 18, 1.6))
b(body, 0, 12, 5.6, 7, 10, 2, 'white', rot=(-24, 0, 0), at=(0, 17, 5))
for s in (1, -1):
    b(body, s * 5.6, 0, -5, 4, 10, 9, 'holy', rot=(0, s * 8, 0)); b(body, s * 6.2, 0, .6, 3.6, 2.6, 7, 'white')
    b(body, s * 3.6, 2, 5.6, 3.4, 13, 3.8, 'holy', rot=(-6, 0, 0)); b(body, s * 3.6, 0, 6.6, 4, 2.4, 5.4, 'white')
for k, (y, z) in enumerate(((21, -4), (16, -6.6), (10.6, -9))): b(body, 0, y - 3, z, 3, 6, 3.4, 'white', rot=(-48, 0, 0), at=(0, y, z))
for k, (y, z, a) in enumerate(((3, -11, -62), (7, -15.6, -30), (13, -17, -4))): b(body, 0, y - 2, z, 4.6 - k, 8, 4.6 - k, 'white' if k == 2 else 'holy', rot=(a, 0, 0), at=(0, y, z))
head = bone('head', body, 0, 21, 3)
b(head, 0, 18, 4, 9, 9, 8.6, 'holy'); b(head, 0, 21.4, 11, 5.6, 4, 8, 'holy'); b(head, 0, 22, 16.6, 4, 3, 4.4, 'white'); b(head, 0, 24.6, 18.6, 2.4, 1.6, 1.4, 'dark', None)
eyes(head, 2.6, 25.4, 8.3, 2.2, 1.3)
for s in (1, -1):
    b(head, s * 3.4, 26.6, 2.4, 2.8, 6, 1.8, 'holy', rot=(-20, 0, -s * 18), at=(s * 3.2, 27, 2.4)); b(head, s * 3.8, 27, 3.2, 1.4, 4, .6, 'maw', None, rot=(-20, 0, -s * 18), at=(s * 3.2, 27, 2.4))
    b(head, s * 5.4, 16, 2.6, 2.4, 7, 4, 'white', rot=(-10, 0, s * 34), at=(s * 4.6, 22, 2.6))
    b(head, s * 1.8, 19.6, 17.8, .9, 2.6, .9, 'horn', None)
jaw = bone('jaw', head, 0, 20, 6)
b(jaw, 0, 17.4, 12, 4.8, 2.2, 11, 'holy'); b(jaw, 0, 19.5, 12.4, 3.4, .6, 9.6, 'maw', 'throat')
for s in (1, -1): b(jaw, s * 1.6, 19.6, 16.6, .9, 2.2, .9, 'horn', None)

# ------------------------------------------------ a bear's arm and paw, the claws long (Bear Claw, Primal form)
model('beast_bearpaw')
arm = bone('arm', -1, 0, 0, 0)
b(arm, 0, -5, 0, 8, 10, 8, 'mane', rot=(90, 0, 0), at=(0, 0, 0)); b(arm, 0, -5, 8, 10, 8, 10, 'hide', rot=(90, 0, 0), at=(0, -1, 8))
paw = bone('paw', arm, 0, 0, 12)
b(paw, 0, -6, 17.5, 16, 11, 10, 'hide'); b(paw, 0, 5, 16, 12, 2.6, 8, 'mane'); b(paw, 0, -7.6, 17.5, 10, 1.8, 7, 'dark')
for s in (1, -1):
    for k, (y, a) in enumerate(((3.5, -28), (-4.0, 28))): b(paw, s * 9.0, y - 2, 9 + k, 3, 3.4, 9, 'mane', rot=(a * .6, -s * 14, 0), at=(s * 8, y, 13))
for k, x in enumerate((-6, -2, 2, 6)):
    lift = 1.0 if abs(x) < 4 else 0
    b(paw, x, -4.0 + lift, 24, 3.6, 6.4, 5, 'hide'); b(paw, x, -5.6 + lift, 24.6, 2.6, 1.8, 3.6, 'dark')
    b(paw, x, -1.6 + lift, 28.4, 2.0, 3.0, 5.4, 'horn', None, rot=(14, 0, 0), at=(x, 0, 26))
    b(paw, x, -3.4 + lift, 32.6, 1.5, 2.4, 4.6, 'horn', None, rot=(36, 0, 0), at=(x, -.6, 30))
    b(paw, x, -6.4 + lift, 35.4, 1.0, 1.6, 3.6, 'horn', None, rot=(58, 0, 0), at=(x, -4, 34))
b(paw, -10.4, -5, 18, 3.4, 4.6, 7, 'hide', rot=(0, -26, 0), at=(-8, -3, 16)); b(paw, -12.6, -4.6, 23.4, 1.6, 2.4, 6, 'horn', None, rot=(30, -30, 0), at=(-11, -3, 21))

# ------------------------------------------------ a cheetah at full stretch
model('beast_cheetah')
body = bone('body', -1, 0, 13, 0)
b(body, 0, 10.4, 5, 7, 8, 8, 'cheetah'); b(body, 0, 11.6, -2, 5, 5.6, 8, 'cheetah'); b(body, 0, 11, -8.6, 6.4, 7, 7, 'cheetah'); b(body, 0, 10, 4, 5, 1.4, 14, 'belly', None)
head = bone('head', body, 0, 16, 9)
b(head, 0, 14.6, 11.6, 4, 4, 5, 'cheetah'); b(head, 0, 14.6, 14.6, 6.6, 6, 5.4, 'cheetah'); b(head, 0, 14.4, 18.4, 4, 3, 3, 'belly'); b(head, 0, 16.6, 19.9, 1.8, 1.2, .8, 'dark', None)
eyes(head, 1.8, 18.0, 17.5, 1.8, 1.2)
for s in (1, -1):
    b(head, s * 2.6, 20.4, 13, 2, 2.4, 1.4, 'cheetah'); b(head, s * 2.0, 15.0, 17.6, .7, 3.4, .6, 'dark', None, rot=(0, 0, s * 14))
jaw = bone('jaw', head, 0, 15, 16)
b(jaw, 0, 12.8, 18, 3.4, 1.6, 4, 'belly'); b(jaw, 0, 14.3, 18, 2.4, .4, 3.4, 'maw', 'throat')
for s in (1, -1): b(jaw, s * 1.2, 14.2, 19.6, .6, 1.2, .6, 'horn', None)
for nm, x, z, hind in (('legFR', 3, 6.4, 0), ('legFL', -3, 6.4, 0), ('legBR', 3, -9.6, 1), ('legBL', -3, -9.6, 1)):
    leg = bone(nm, body, x, 14, z)
    b(leg, x, 7.4, z, 2.8 + hind, 8, 3.6 + hind * 1.6, 'cheetah'); b(leg, x, 1.2, z - hind * 1.6, 2.0, 7, 2.2, 'cheetah'); b(leg, x, 0, z - hind * 1.6 + 1.0, 2.6, 1.6, 3.6, 'belly')
tail = bone('tail', body, 0, 16, -11)
b(tail, 0, 14.6, -14.6, 2.2, 2.2, 8, 'cheetah', rot=(8, 0, 0)); b(tail, 0, 16, -22, 2, 2, 8, 'cheetah', rot=(18, 0, 0)); b(tail, 0, 18.2, -28, 2.4, 2.4, 5, 'dark', rot=(28, 0, 0))

# ------------------------------------------------ a rhinoceros: slabs of armour, one great horn and a small one
model('beast_rhino')
body = bone('body', -1, 0, 12, 0)
b(body, 0, 7, 2, 17, 15, 11, 'rhino'); b(body, 0, 8, -8, 15, 12, 10, 'rhino'); b(body, 0, 22, 2, 13, 3, 9, 'hide')
b(body, 0, 9.4, -15, 16, 12, 4.6, 'rhino'); b(body, 0, 21.4, -15, 11, 2, 3.6, 'hide')
for s in (1, -1):
    b(body, s * 9, 9, 3, 2, 12, 9, 'hide'); b(body, s * 8.2, 9, -13.6, 2, 9, 7, 'hide')
head = bone('head', body, 0, 15, 8)
b(head, 0, 8, 12, 12, 12, 9, 'rhino'); b(head, 0, 7, 19, 9, 9, 7, 'rhino'); b(head, 0, 19, 12, 11, 3, 8, 'hide', rot=(14, 0, 0)); b(head, 0, 7, 22.8, 8, 3.4, 1, 'dark', None)
eyes(head, 4.6, 14.6, 16.6, 2.4, 1.5)
b(head, 0, 15.4, 20.6, 4.6, 6, 4.6, 'horn', None, rot=(24, 0, 0), at=(0, 16, 20.6)); b(head, 0, 20.4, 23.0, 3.2, 5.6, 3.2, 'horn', None, rot=(12, 0, 0), at=(0, 20.4, 22.8)); b(head, 0, 25.2, 23.8, 1.8, 4.6, 1.8, 'horn', None, rot=(2, 0, 0), at=(0, 25, 23.6))
b(head, 0, 17, 14.6, 2.8, 4.4, 2.8, 'horn', None, rot=(10, 0, 0))
# RHINOHEAD: the head and horns a size up, about the neck
_scale(head, 1.35)
for s in (1, -1):
    b(head, s * 5.4, 19.6, 9.6, 2.8, 5, 1.8, 'rhino', rot=(-10, 0, -s * 28), at=(s * 5, 20, 9.6))
for nm, x, z in (('legFR', 6.4, 4), ('legFL', -6.4, 4), ('legBR', 5.8, -13), ('legBL', -5.8, -13)):
    leg = bone(nm, body, x, 10, z)
    b(leg, x, 3, z, 6, 8, 6.4, 'rhino'); b(leg, x, 0, z + .4, 6.8, 3.4, 7.2, 'hide')
    for k in (-2, 0, 2): b(leg, x + k, 0, z + 4.2, 1.4, 1.8, 1, 'horn', None)

# ------------------------------------------------ a tiger in the pounce
model('beast_tiger')
body = bone('body', -1, 0, 11, 0)
b(body, 0, 7.6, 4, 9.6, 9.6, 9, 'tiger'); b(body, 0, 8.4, -4, 8, 8, 8, 'tiger'); b(body, 0, 8, -10.6, 8.6, 8.6, 6, 'tiger'); b(body, 0, 7, 0, 7, 1.4, 16, 'belly', None)
head = bone('head', body, 0, 14, 8.6)
b(head, 0, 9.6, 12.4, 10, 9, 7, 'tiger'); b(head, 0, 9.6, 17, 6, 4, 3.4, 'belly'); b(head, 0, 12.4, 18.9, 2.4, 1.6, .8, 'dark', None)
eyes(head, 2.7, 14.4, 16.1, 2.4, 1.5)
for s in (1, -1):
    b(head, s * 4.2, 18.2, 11, 3, 3.2, 1.6, 'tiger', rot=(0, 0, -s * 20)); b(head, s * 5.8, 9.4, 12, 2.4, 6, 4, 'belly', rot=(0, 0, s * 30), at=(s * 5, 12, 12))
    b(head, s * 2.0, 7.0, 18.2, 1.0, 3.2, 1.0, 'horn', None)
jaw = bone('jaw', head, 0, 10, 13)
b(jaw, 0, 6.2, 16, 5.6, 2.6, 6, 'belly'); b(jaw, 0, 8.6, 16, 4, .5, 5, 'maw', 'throat')
for s in (1, -1): b(jaw, s * 1.8, 8.6, 18.4, .9, 2.0, .9, 'horn', None)
for nm, x, z, hind in (('legFR', 4.4, 5.6, 0), ('legFL', -4.4, 5.6, 0), ('legBR', 4, -11, 1), ('legBL', -4, -11, 1)):
    leg = bone(nm, body, x, 12, z)
    b(leg, x, 5, z, 4 + hind * .6, 8, 4.6 + hind * 1.4, 'tiger'); b(leg, x, .8, z - hind * 1.2, 3.4, 5, 3.6, 'tiger'); b(leg, x, 0, z - hind * 1.2 + 1.4, 4.6, 2.4, 5.2, 'belly')
    for k in (-1.4, 0, 1.4): b(leg, x + k, -.2, z - hind * 1.2 + 4.6, .8, 1, 2, 'horn', None)
tail = bone('tail', body, 0, 15, -13)
b(tail, 0, 13.6, -16, 2.6, 2.6, 7, 'tiger', rot=(24, 0, 0)); b(tail, 0, 17.4, -20.6, 2.4, 2.4, 6, 'tiger', rot=(52, 0, 0)); b(tail, 0, 21.6, -21.6, 2.2, 5, 2.2, 'dark')

# ------------------------------------------------ a hawk with its wings out
model('beast_hawk')
body = bone('body', -1, 0, 0, 0)
b(body, 0, -3, 0, 6.4, 6, 11, 'hide'); b(body, 0, -4, 2, 5, 2, 7, 'belly')
head = bone('head', body, 0, 0, 5)
b(head, 0, -1, 7.6, 5, 5, 5, 'white'); b(head, 0, 0, 11, 2.2, 2.2, 2.4, 'cheetah', None); b(head, 0, -1.4, 12.4, 1.6, 2.2, 1.6, 'cheetah', None)
eyes(head, 1.6, 1.4, 10.2, 1.6, 1.3)
for s, n in ((1, 'A'), (-1, 'B')):
    wing = bone('wing' + n, body, s * 3, 0, 1)
    b(wing, s * 8.4, -.6, 2, 11, 1.8, 6.4, 'hide')
    for k in range(4): b(wing, s * (4.8 + k * 2.8), -.9, -3.4 - (k % 2), 2.6, 1.2, 6, 'mane' if k % 2 else 'hide')
    tip = bone('tip' + n, wing, s * 14, 0, 2)
    b(tip, s * 18.4, -.5, 2.6, 9, 1.4, 4.6, 'hide')
    for k in range(5): b(tip, s * (15.4 + k * 3.0), -.8, -1.6 - k * .8, 2.4, 1, 7.4 - k * .4, 'mane' if k % 2 else 'dark', rot=(0, -s * k * 7, 0), at=(s * (15.4 + k * 3), 0, 2))
    b(tip, s * 25, -.5, 2.2, 6, 1, 2, 'dark', rot=(0, s * 12, 0), at=(s * 22, 0, 3))
for k, a in enumerate((-22, 0, 22)): b(body, k * 2.6 - 2.6, -1.6, -9.6, 2.6, 1.2, 9, 'mane' if k != 1 else 'hide', rot=(0, a * -.6, 0), at=(0, -1, -5))
for s in (1, -1):
    b(body, s * 2, -6, -1, 1.2, 3.4, 1.2, 'cheetah', None)
    for k in (-1, 1): b(body, s * 2 + k, -6.8, .6, .7, .9, 2.8, 'dark', None)

# ------------------------------------------------ a great stag: the spirit of Beast Form (spring and bound)
model('beast_stag')
body = bone('body', -1, 0, 14, 0)
b(body, 0, 11, 3, 8, 9, 9, 'hide'); b(body, 0, 12, -5, 7, 7.4, 8, 'hide'); b(body, 0, 11, -.5, 5, 1.4, 12, 'belly', None); b(body, 0, 15, -10, 3, 4, 2.4, 'white', rot=(-30, 0, 0))
head = bone('head', body, 0, 18, 6)
b(head, 0, 17, 8, 4.4, 8, 4.6, 'mane', rot=(22, 0, 0), at=(0, 18, 7)); b(head, 0, 24, 10.6, 5.4, 5, 6, 'hide'); b(head, 0, 24.2, 15, 3.4, 3, 4, 'belly'); b(head, 0, 25.6, 17.2, 1.8, 1.4, .8, 'dark', None)
eyes(head, 1.8, 27.2, 13.7, 1.6, 1.2)
for s in (1, -1):
    b(head, s * 4, 27, 8.6, 3.4, 1.8, 1.2, 'hide', rot=(0, 0, s * 25), at=(s * 2.6, 28, 8.6))
    b(head, s * 2.6, 29, 10, 1.6, 6, 1.6, 'horn', None, rot=(0, 0, -s * 28), at=(s * 2.4, 29, 10))
    b(head, s * 5.6, 33.6, 10, 1.5, 6.4, 1.5, 'horn', None, rot=(0, 0, -s * 48), at=(s * 5, 34, 10))
    b(head, s * 9.6, 37, 10, 1.3, 6.4, 1.3, 'horn', None, rot=(0, 0, -s * 14), at=(s * 9.2, 37, 10))
    b(head, s * 4.4, 35.6, 12, 1.1, 5, 1.1, 'horn', None, rot=(34, 0, -s * 6), at=(s * 4.4, 34.6, 10))
    b(head, s * 7.0, 39, 9, 1.0, 5.4, 1.0, 'horn', None, rot=(-16, 0, s * 10), at=(s * 8, 38, 10))
    b(head, s * 11.4, 42, 10, .9, 4.4, .9, 'horn', None, rot=(0, 0, -s * 36), at=(s * 10.6, 41, 10))
for nm, x, z, hind in (('legFR', 3.2, 5.4, 0), ('legFL', -3.2, 5.4, 0), ('legBR', 3, -7, 1), ('legBL', -3, -7, 1)):
    leg = bone(nm, body, x, 14, z)
    b(leg, x, 7.6, z, 2.6 + hind, 7.4, 3.2 + hind * 1.6, 'hide'); b(leg, x, 1.4, z - hind * 1.4, 1.6, 7, 1.8, 'hide'); b(leg, x, 0, z - hind * 1.4 + .3, 2.2, 1.8, 2.6, 'dark')

# ------------------------------------------------ the great beast (Primal form): head and shoulders that hover over him, huge curled horns, sabre fangs, arms hanging
model('beast_primal')
body = bone('body', -1, 0, 0, 0)
b(body, 0, -4, -3, 22, 10, 10, 'mane'); b(body, 0, 4, -4, 17, 6, 9, 'mane'); b(body, 0, -10, -3, 14, 7, 8, 'dark')
for k, (y, z) in enumerate(((11, -5), (7, -9), (1, -10))): b(body, 0, y - 3, z, 4, 8, 3.6, 'ember', rot=(-30 - k * 24, 0, 0), at=(0, y, z))
for s in (1, -1):
    b(body, s * 14, -5, -3, 9, 11, 11, 'hide', rot=(0, 0, s * 12), at=(s * 14, 1, -3)); b(body, s * 16.6, 4, -3, 4, 6, 4, 'ember', rot=(0, 0, -s * 30), at=(s * 15, 5, -3))
    b(body, s * 12, -12, -5, 9, 9, 8, 'mane', rot=(0, 0, s * 24), at=(s * 12, -6, -5))
head = bone('head', body, 0, 4, 4)
b(head, 0, -2, .6, 20, 19, 5, 'ember'); b(head, 0, -4, -2, 24, 17, 4, 'mane')
for k in range(9):
    a = math.pi * (k / 8 * 1.6 + .2) + math.pi; dx, dy = math.sin(a), math.cos(a)
    b(head, dx * 12, 5 + dy * 11, 0, 4.4, 7, 3, 'ember', rot=(0, 0, -math.degrees(a)), at=(dx * 12, 8.5 + dy * 11, 0))
b(head, 0, 1, 5, 13, 12, 9, 'hide'); b(head, 0, 3, 11, 9, 6, 6, 'hide'); b(head, 0, 11, 8.6, 13, 3, 4, 'dark', rot=(18, 0, 0)); b(head, 0, 7.2, 14.4, 5, 2.4, 1, 'dark', None)
eyes(head, 3.6, 8.8, 9.7, 3.0, 1.6)
b(head, 0, 2.6, 10.4, 8.4, .9, 6, 'maw', 'throat')
for s in (1, -1):
    b(head, s * 3.6, -4.4, 13.2, 1.8, 8, 1.8, 'horn', None, rot=(-6, 0, s * 4), at=(s * 3.6, 3, 13.2)); b(head, s * 1.3, .8, 13.8, 1.0, 2.2, 1.0, 'horn', None)
    b(head, s * 9.4, 10.4, 4, 8, 4.6, 4.6, 'horn', None, rot=(0, 0, s * 22), at=(s * 6, 11, 4))
    b(head, s * 15.6, 13, 4, 6, 4, 4, 'horn', None, rot=(0, 0, s * 52), at=(s * 13, 13.6, 4))
    b(head, s * 18.4, 17, 4, 3.4, 8, 3.4, 'horn', None, rot=(0, 0, -s * 6), at=(s * 17.6, 16, 4))
    b(head, s * 17.6, 24.4, 4.4, 2.2, 7, 2.2, 'horn', None, rot=(10, 0, s * 26), at=(s * 18.4, 24, 4))
    b(head, s * 15.0, 29.6, 5.4, 1.3, 5, 1.3, 'horn', None, rot=(14, 0, s * 52), at=(s * 16.4, 30, 4.8))
    b(head, s * 6.6, -5, 6, 3, 8, 4, 'ember', rot=(0, 0, s * 30), at=(s * 6, 2, 6))
jaw = bone('jaw', head, 0, 1, 6)
b(jaw, 0, -4, 10, 9, 3.4, 9, 'hide'); b(jaw, 0, -.7, 10.4, 7, .6, 7.4, 'maw', 'throat'); b(jaw, 0, -6, 6, 6, 2.4, 5, 'ember')
for s in (1, -1):
    b(jaw, s * 2.8, -.8, 13.4, 1.3, 4.2, 1.3, 'horn', None); b(jaw, s * 1.0, -.8, 13.8, .9, 1.6, .9, 'horn', None)

# ------------------------------------------------ the bogeyman: a horned shape of dark mana, long arms with hooked hands
model('beast_bogey')
body = bone('body', -1, 0, 0, 0)
b(body, 0, 0, 0, 13, 10, 8, 'bogey'); b(body, 0, 9, .6, 19, 9, 9, 'bogey'); b(body, 0, 17, 0, 25, 6, 8, 'bogey')
for s in (1, -1):
    for k in range(3): b(body, s * (3 + k * .8), 2 + k * 4.4, 4.8 + k * .3, 6.4 - k * .4, 1.4, 1, 'ember', None, rot=(0, 0, s * 18), at=(s * 3, 3 + k * 4.4, 5))
    b(body, s * 10, 22, -1, 4.6, 6, 4.6, 'bogey', rot=(0, 0, -s * 28), at=(s * 9, 22, -1)); b(body, s * 12.4, 27, -1, 2, 5, 2, 'horn', None, rot=(0, 0, -s * 34), at=(s * 12, 27, -1))
    for k, a in enumerate((0, 16, -10)): b(body, s * (2.4 + k * 2.6), -9 - k, -1, 2.6, 10 + k, 2.6, 'bogey', rot=(0, 0, s * a), at=(s * (2.4 + k * 2.6), 0, -1))
head = bone('head', body, 0, 23, 2)
b(head, 0, 23, 3, 12, 11, 10, 'bogey'); b(head, 0, 31.4, 7.6, 13, 2.6, 2.4, 'dark', rot=(20, 0, 0))
for s in (1, -1):
    b(head, s * 3.2, 28.4, 8.2, 3.4, 2.4, .6, 'ember', None, rot=(0, 0, s * 20))
    b(head, s * 7.6, 31, 2, 5, 3.4, 3.4, 'horn', None, rot=(0, 0, s * 26), at=(s * 5.6, 32, 2)); b(head, s * 11.4, 36, 2, 2.8, 7, 2.8, 'horn', None, rot=(0, 0, -s * 8), at=(s * 11, 34, 2))
    b(head, s * 11.2, 42, 2.4, 1.6, 6, 1.6, 'horn', None, rot=(8, 0, s * 20), at=(s * 11.6, 42, 2))
for x in (-4.6, -2.8, -1, 1, 2.8, 4.6): b(head, x, 23.6, 8.1, 1.1, 2.6 if abs(x) < 4 else 3.6, .7, 'horn', None, rot=(0, 0, x * 3))
jaw = bone('jaw', head, 0, 23, 0)
b(jaw, 0, 17.6, 4, 11, 3.6, 9, 'bogey'); b(jaw, 0, 21.0, 4, 9, .7, 8, 'ember', None)
for x in (-4, -2, 0, 2, 4): b(jaw, x, 21.2, 8.3, 1, 2.0, .7, 'horn', None)
for s, n in ((1, 'A'), (-1, 'B')):
    arm = bone('arm' + n, body, s * 12, 21, 0)
    b(arm, s * 17, 18, 0, 11, 6.4, 6.4, 'bogey')
    fore = bone('fore' + n, arm, s * 22, 21, 0)
    b(fore, s * 27.6, 18.6, 0, 12, 5.2, 5.2, 'bogey'); b(fore, s * 27, 23, -1.6, 2, 4, 2, 'horn', None, rot=(0, 0, -s * 36), at=(s * 27, 23, -1.6))
    hand = bone('hand' + n, fore, s * 33.6, 21, 0)
    b(hand, s * 36, 17, 0, 6, 8, 8, 'bogey')
    for k, (y, z) in enumerate(((23.4, 0), (20.6, 2.4), (17.8, -.6))):
        b(hand, s * 41.6, y - 1.1, z, 7, 2.2, 2.2, 'bogey', rot=(0, 0, s * (14 - k * 14)), at=(s * 38.4, y, z))
        b(hand, s * 47.0, y - .8 + (1 - k) * 1.8 - 1.2, z, 6, 1.6, 1.6, 'horn', None, rot=(0, 0, -s * (18 + k * 14)), at=(s * 45, y + (1 - k) * 1.8, z))
    b(hand, s * 38, 24.6, 4, 2.2, 7, 2.2, 'horn', None, rot=(34, 0, -s * 30), at=(s * 37, 23, 3))

finish(sys.argv[1], 'magic_kit_draft', 512)
