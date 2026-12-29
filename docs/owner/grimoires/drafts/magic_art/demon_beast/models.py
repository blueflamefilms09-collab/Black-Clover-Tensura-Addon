"""Demon Beast Magic figures: black-violet underworld beasts with crimson manes, bone horns and fangs, and a third eye that opens in the brow. Own designs. Front +z, up +y.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['hide'] = ramp('05020A 0E0716 1A0C24 291236 3C1B4C 542868')
R['mane'] = ramp('1E0210 420620 6E0A30 A01440 D42652 FF5A72')
R['bone'] = ramp('4A3A48 7A6670 AC9A9C DACCC4 FFF6E8')
R['maw'] = ramp('120004 30020C 560616 800C22 AA1830')
R['scute'] = ramp('040A0C 0A161A 12262A 1E3C3A 2E5A4C 458062')
R['quill'] = ramp('0A0410 24102C 4A2448 8A5A70 D4B8B8 FFF4E6')
R['eyeball'] = ramp('FF9A00 FFC400 FFE640 FFF8A0')
R['venom'] = ramp('062404 0E4A08 1E7C0E 46B616 90EC30')
R['iron'] = ramp('141018 2A2430 463E4C 6A6272 968EA0')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light); h, w = light.shape; m = f['mat']; g = seed('p', f['id'])
    if m in ('hide', 'scute') and min(h, w) > 2:                    # black outline family: a crimson glint on the upper edge, a dark seam below
        c = np.array({'hide': (168, 22, 78), 'scute': (86, 170, 120)}[m], float)
        out[0, :] = out[0, :] * .35 + c * .65; out[-1, :] *= .45; out[:, -1] *= .55
        if min(h, w) > 4:                                           # torn strands of fur
            for _ in range(max(1, h * w // 34)):
                y, x = g.integers(1, h - 2), g.integers(0, w); out[y:y + 2, x] = out[y:y + 2, x] * .4 + c * .35
    if m == 'mane' and min(h, w) > 2: out[0, :] = out[0, :] * .4 + np.array((255, 120, 96)) * .6; out[-1, :] *= .4
    if m == 'eyeball':                                              # a slit eye in a black lid
        y, x = np.mgrid[0:h, 0:w]; out[:] = (255, 196, 20); out[0, :] = (255, 244, 140)
        if w > h: out[np.abs(x - (w - 1) / 2) < .6] = (40, 0, 8)
        else: out[:] = (255, 40, 60); out[np.abs(x - (w - 1) / 2) < .6] = (255, 240, 120)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='hide', art='flow', rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def fang(bn, x, y, z, h, w=1.2, rot=(0, 0, 0)): b(bn, x, y, z, w, h, w, 'bone', None, rot=rot)
def eyes(bn, x, y, z, w=2.6, h=1.6, third=None):
    for s in (1, -1):
        b(bn, s * x, y, z, w, h, .5, 'eyeball', None, rot=(0, 0, s * 14), at=(s * x, y + h / 2, z)); b(bn, s * x, y + h, z - .2, w + 1.0, 1.0, .9, 'hide', None, rot=(0, 0, s * 20), at=(s * x, y + h, z))
    if third: ty, tz, th = third; b(bn, 0, ty, tz, 1.6, th, .5, 'eyeball', None); b(bn, 0, ty + th, tz - .2, 2.6, .8, .8, 'mane', None); b(bn, 0, ty - .8, tz - .2, 2.6, .8, .8, 'mane', None)
def horn(bn, s, x, y, z, seg, lean=30, curl=34, out=14, w=3.0, mat='bone'):
    """a horn of tapering pieces that sweeps back and curls"""
    p = V((s * x, y, z)); t = lean
    for k, l in enumerate(seg):
        q = w * (1 - k / (len(seg) + .4)); rot = (-t, 0, -s * out); box(bn, p.x, p.y - .6, p.z, q, l + 1.2, q, mat, rot=rot, at=tuple(p)); p = p + Euler([math.radians(r) for r in rot]).to_matrix() @ V((0, l, 0)); t += curl
def leg(nm, body, x, y, z, th, claws=True):
    g = bone(nm, body, x, y, z)
    b(g, x, y * .42, z, th, y * .62, th + .8); b(g, x, 1.6, z + .8, th - 1, y * .42, th - .6); b(g, x, 0, z + 1.6, th + .2, 2.2, th + 1, 'mane', None)
    for k in ((-1, 0, 1) if claws != 'none' else ()): b(g, x + k * th * .34, 0, z + 1.6 + th * .5 + 1.2, .9, 1.2, 2.2, 'bone', None)

# ------------------------------------------------ the hound of the underworld: long, low shoulders high, horns swept back, a barbed tail (joints: body head jaw legFR legFL legBR legBL tail)
model('demon_beast_hound')
body = bone('body', -1, 0, 12, 0)
b(body, 0, 8, 4, 12, 12, 10); b(body, 0, 9, -5, 8, 9, 9); b(body, 0, 8, -12, 9, 9, 7); b(body, 0, 19, 4, 8, 4, 9, 'mane')
for k, (y, z, h) in enumerate(((21, 7, 6), (21.5, 2, 8), (19, -3, 6), (17, -8, 5), (16, -13, 4))): b(body, 0, y, z, 2.2, h, 3.4, 'mane', rot=(-42, 0, 0), at=(0, y, z))
for s in (1, -1):
    for y, z in ((15, 5), (11, 3)): b(body, s * 6.4, y, z, 1.6, 2.4, 7, 'mane', rot=(0, s * 12, 0))
head = bone('head', body, 0, 15, 9)
b(head, 0, 11, 13, 10, 9, 8); b(head, 0, 12.4, 19.6, 6, 4.4, 7); b(head, 0, 16.8, 19, 4, 1.6, 6, 'mane'); b(head, 0, 15.0, 23.2, 3, 2, 1, 'iron', None)
eyes(head, 2.9, 16.2, 17.2, 2.8, 1.6, third=(19.6, 17.1, 3.0))
for s in (1, -1):
    horn(head, s, 3.8, 19, 12, (6, 5.5, 5, 4), lean=50, curl=26, out=24, w=3.6)
    b(head, s * 6.0, 11, 12, 2.2, 6, 4, 'mane', rot=(0, 0, s * 28), at=(s * 5, 14, 12))
    fang(head, s * 2.4, 9.4, 22.2, 3.6); fang(head, s * 2.6, 10.6, 19.4, 2.2, .9)
jaw = bone('jaw', head, 0, 12, 14)
b(jaw, 0, 8.4, 18, 5.4, 2.6, 10); b(jaw, 0, 10.9, 18, 3.8, .6, 9, 'maw', 'throat')
for s in (1, -1): fang(jaw, s * 1.9, 11, 22.2, 2.8, 1.1)
for nm, x, z, th in (('legFR', 5.4, 6, 4.4), ('legFL', -5.4, 6, 4.4), ('legBR', 4.4, -12, 3.8), ('legBL', -4.4, -12, 3.8)): leg(nm, body, x, 12, z, th, True if z > 0 else 'none')
tail = bone('tail', body, 0, 14, -15)
b(tail, 0, 12.4, -19, 3, 3, 8, rot=(22, 0, 0)); b(tail, 0, 16, -25, 2.4, 2.4, 7, rot=(40, 0, 0)); b(tail, 0, 19.4, -29.4, 4.4, 4.4, 3, 'mane', rot=(45, 0, 45)); b(tail, 0, 22.4, -31.6, 1.4, 4, 1.4, 'bone', None, rot=(40, 0, 0))

# ------------------------------------------------ the horned spirit beast: a demon stag, antlers of black thorn three blocks wide (joints: body head jaw legFR legFL legBR legBL)
model('demon_beast_elk')
body = bone('body', -1, 0, 16, 0)
b(body, 0, 12, 3, 12, 13, 11); b(body, 0, 13, -8, 10, 10, 12); b(body, 0, 24, 3, 9, 4, 9, 'mane')
for k, (y, z, h) in enumerate(((27, 4, 6), (25, -2, 5), (22, -7, 4.6), (21, -12, 4))): b(body, 0, y, z, 2, h, 3, 'mane', rot=(-40, 0, 0), at=(0, y, z))
b(body, 0, 14, -16, 3, 5, 4, 'mane', rot=(-40, 0, 0), at=(0, 18, -14))
head = bone('head', body, 0, 22, 8)
b(head, 0, 18, 10, 7, 10, 7, rot=(28, 0, 0), at=(0, 20, 9)); b(head, 0, 24, 14, 9, 9, 8); b(head, 0, 24.6, 20, 5.4, 5, 6); b(head, 0, 29, 20, 3.6, 1.2, 5, 'mane'); b(head, 0, 27, 23.2, 3, 2, 1, 'iron', None)
eyes(head, 2.8, 28.6, 18.2, 2.6, 1.6, third=(32.0, 18.1, 2.8))
for s in (1, -1):
    fang(head, s * 1.8, 22.4, 22.4, 3.0, 1.0); b(head, s * 6.6, 28, 10, 5, 2.4, 2, rot=(0, 0, s * 20), at=(s * 4, 29, 10)); b(head, s * 3.6, 19, 12, 2, 7, 3, 'mane', rot=(0, 0, s * 22), at=(s * 3, 24, 12))
    # the antler: a thick beam going out and up in joined steps, tines standing off every joint
    p = V((s * 3.4, 31.5, 12))
    for k, (dx, dy, l, w) in enumerate(((68, 0, 8, 3.2), (48, 0, 8, 2.8), (30, 0, 8, 2.4), (8, 0, 7, 1.9))):
        rot = (0, 0, -s * dx); box(head, p.x, p.y - .8, p.z, w, l + 1.6, w, 'bone', rot=rot, at=tuple(p)); q = p + Euler([math.radians(r) for r in rot]).to_matrix() @ V((0, l, 0))
        if k < 3:
            tr = (-8, 0, s * (6 - 12 * k)); box(head, q.x, q.y - 1.2, q.z, 1.9, 10 - k * 1.6, 1.9, 'bone', rot=tr, at=tuple(q))
        p = q
    b(head, s * 7.0, 33, 16, 1.9, 1.9, 9, 'bone', None, rot=(-28, s * 18, 0), at=(s * 6, 34, 12))
jaw = bone('jaw', head, 0, 24, 16)
b(jaw, 0, 22, 20, 4.6, 2.2, 8); b(jaw, 0, 24, 20, 3.2, .6, 7, 'maw', 'throat')
for nm, x, z, th in (('legFR', 4.4, 6, 3.8), ('legFL', -4.4, 6, 3.8), ('legBR', 3.8, -11, 3.6), ('legBL', -3.8, -11, 3.6)): leg(nm, body, x, 16, z, th, False)

# ------------------------------------------------ the underworld boar (joints: body head legFR legFL legBR legBL)
model('demon_beast_boar')
body = bone('body', -1, 0, 10, 0)
b(body, 0, 6, 1, 13, 13, 14); b(body, 0, 7, -10, 11, 10, 9); b(body, 0, 18, 2, 6, 3, 12, 'mane')
for k in range(5): b(body, 0, 19.5 - k * .7, 7 - k * 4.4, 2, 7 - k, 3, 'mane', rot=(-34, 0, 0), at=(0, 20, 7 - k * 4.4))
head = bone('head', body, 0, 12, 8)
b(head, 0, 6, 12, 10, 10, 8); b(head, 0, 6.6, 18, 7, 6, 5); b(head, 0, 7.4, 21, 5.4, 4, 1.4, 'maw', None)
eyes(head, 3.0, 13.0, 16.1, 2.4, 1.5, third=(16.2, 16.0, 2.6))
for s in (1, -1):
    horn(head, s, 3.4, 6.5, 18, (5, 4.4, 3.4), lean=-62, curl=-34, out=40, w=2.4)
    b(head, s * 5.6, 15, 10, 2.4, 6, 2, 'mane', rot=(-20, 0, -s * 30), at=(s * 4.6, 15, 10))
for nm, x, z in (('legFR', 5, 5), ('legFL', -5, 5), ('legBR', 4, -11), ('legBL', -4, -11)): leg(nm, body, x, 8, z, 4.2, False)

# ------------------------------------------------ the chimera's head: a lion's face, ram's horns, three eyes, a mane of black and crimson blades (joints: head jaw)
model('demon_beast_lion')
head = bone('head', -1, 0, 0, 0)
b(head, 0, -2, 1, 13, 13, 11); b(head, 0, 1, 10, 9, 6, 8); b(head, 0, 7.0, 10, 4, 3, 8, 'mane'); b(head, 0, 5.2, 14.2, 4.4, 2.4, 1.2, 'iron', None)
b(head, 0, 9.8, 5.4, 12, 2.6, 3.4, rot=(14, 0, 0))
eyes(head, 3.6, 6.8, 6.8, 3.6, 2.2, third=(10.6, 7.3, 4.4))
for s in (1, -1):
    fang(head, s * 3.6, -3.4, 13.0, 5.0, 1.6); fang(head, s * 1.4, -1.2, 13.4, 2.6, 1.0); fang(head, s * 4.2, -1.6, 10, 2.8, 1.0)
    horn(head, s, 6.0, 11, 1, (9, 8.5, 8, 7, 6), lean=4, curl=50, out=64, w=5.6)
    b(head, s * 7.8, -1, 2.0, 3, 6, 3, 'mane', rot=(0, 0, s * 30), at=(s * 7, 2, 2))
b(head, 0, 1.2, 8.6, 8, 1.2, 9, 'maw', 'throat')
b(head, 0, -7, -2.6, 19, 21, 6, 'hide')
for k in range(14):
    a = 2 * math.pi * (k + .5) / 14; dx, dy = math.sin(a), math.cos(a); deg = -math.degrees(a)
    b(head, dx * 10.6, 3 + dy * 11.0, -2.4 - 2 * (k % 2), 4.8, 6 + 3 * (k % 2), 3.4, 'mane' if k % 2 else 'hide', rot=(-10, 0, deg), at=(dx * 10.6, 3 + dy * 11.0, -3))
# the back of the mane: stepped shells of fur, so it reads as a lion's head from behind too
b(head, 0, -5, -7.6, 15, 17, 4.4, 'hide'); b(head, 0, -2.4, -11.4, 11, 12, 3.6); b(head, 0, .4, -14.2, 7, 7, 2.6, 'hide')
b(head, 0, 12, -7.6, 3, 3, 4.4, 'mane'); b(head, 0, 9.6, -11.4, 2.6, 2.6, 3.6, 'mane'); b(head, 0, 7.4, -14.2, 2.2, 2.2, 2.6, 'mane')
for s in (1, -1): b(head, s * 7.6, -8, -5, 3.4, 8, 3.4, 'mane', rot=(-18, 0, s * 20), at=(s * 7.6, -1, -5))
jaw = bone('jaw', head, 0, 0, 1)
b(jaw, 0, -4.8, 8.6, 9, 3.4, 11); b(jaw, 0, -1.5, 8.6, 7, .7, 10, 'maw', 'throat'); b(jaw, 0, -8.6, 5.6, 5, 4.4, 3, 'mane', rot=(20, 0, 0))
for s in (1, -1): fang(jaw, s * 3.4, -1.6, 12.6, 4.2, 1.4); fang(jaw, s * 1.2, -1.6, 13.0, 2.0, .9); fang(jaw, s * 4.0, -1.6, 8.4, 2.4, 1.0)

# ------------------------------------------------ the devouring maw: a long upper skull and a lower jaw that shut from above and below (joints: root upper lower)
model('demon_beast_maw')
root = bone('root', -1, 0, 0, 0)
up = bone('upper', root, 0, 0, 0)
b(up, 0, 3, 8, 16, 6, 16); b(up, 0, 9, 4, 12, 4, 9); b(up, 0, 4, 18, 11, 4, 6); b(up, 0, 2.4, 10, 13, .8, 17, 'maw', 'throat'); b(up, 0, 8, 16.6, 4, 2, 6, 'mane'); b(up, 0, 4.6, 21.2, 5, 2, 1, 'iron', None)
eyes(up, 4.6, 9.4, 12.4, 3.6, 2.2, third=(13.2, 8.6, 3.6))
for s in (1, -1):
    horn(up, s, 6, 11, 4, (7, 6, 5.4, 4.6), lean=62, curl=22, out=34, w=4.0)
    fang(up, s * 5.0, -4.6, 19.4, 8, 2.2); fang(up, s * 1.8, -.2, 20, 3.2, 1.4)
    for z, h in ((15, 4.2), (11, 3.2), (7, 4.4), (3.6, 2.8)): fang(up, s * 6.8, 3 - h, z, h, 1.5)
low = bone('lower', root, 0, 0, 0)
b(low, 0, -7, 8, 14, 4.4, 16); b(low, 0, -6.4, 17.6, 9, 3.4, 5); b(low, 0, -3, 9, 11, .8, 15, 'maw', 'throat'); b(low, 0, -10, 6, 8, 3, 9, 'mane')
for s in (1, -1):
    fang(low, s * 3.4, -2.6, 18.6, 7, 2.0); fang(low, s * 1.2, -2.6, 19.2, 3.0, 1.2)
    for z, h in ((13, 4.4), (9, 3.0), (5, 4.0)): fang(low, s * 6.0, -2.6, z, h, 1.5)

# ------------------------------------------------ a chimera's forepaw, three hooked talons (joints: arm paw)
model('demon_beast_paw')
arm = bone('arm', -1, 0, 0, 0)
b(arm, 0, -4, 0, 7, 8, 9); b(arm, 0, -5, 8, 9, 10, 8); b(arm, 0, 4.4, 2, 3, 3, 10, 'mane', rot=(10, 0, 0)); b(arm, 0, 5.4, 8, 2.4, 4, 3, 'mane', rot=(-30, 0, 0))
paw = bone('paw', arm, 0, 0, 12)
b(paw, 0, -6, 15, 13, 11, 8); b(paw, 0, 5, 14, 8, 2, 6, 'mane')
b(paw, 0, -2.2, 19.2, 3.2, 3.8, .6, 'eyeball', None)
for k, x in enumerate((-4.6, 0, 4.6)):
    lift = 1.4 if k == 1 else 0
    b(paw, x, -3.0 + lift, 20, 3.8, 6, 5, 'hide')
    b(paw, x, -.6 + lift, 25, 2.8, 3.4, 6.4, 'bone', None, rot=(12, 0, 0), at=(x, 1, 22))
    b(paw, x, -2.6 + lift, 30.2, 2.0, 2.8, 5.6, 'bone', None, rot=(36, 0, 0), at=(x, 0, 27.6))
    b(paw, x, -6.4 + lift, 33.6, 1.4, 2.0, 5.0, 'bone', None, rot=(64, 0, 0), at=(x, -4, 31.6))
for s in (1, -1): b(paw, s * 8.4, -5, 15, 2.6, 3, 6, 'mane', rot=(0, s * 20, 0)); b(paw, s * 9.4, -5.4, 19.6, 1.4, 1.6, 4, 'bone', None, rot=(20, s * 14, 0))

# ------------------------------------------------ a head of Cerberus: a black mastiff with cropped ears, three eyes and a spiked iron collar (joints: head jaw)
model('demon_beast_cerberus')
head = bone('head', -1, 0, 0, 0)
b(head, 0, -4, -5, 9, 9, 7); b(head, 0, -3, 2, 12, 11, 9); b(head, 0, -1, 9, 7.4, 5, 7); b(head, 0, 4.4, 8.6, 4.4, 1.4, 6, 'mane'); b(head, 0, 2.4, 12.6, 3.6, 2.4, 1, 'iron', None)
eyes(head, 3.4, 4.4, 6.8, 3.0, 1.8, third=(8.4, 6.7, 3.2))
for s in (1, -1):
    b(head, s * 4.8, 7, 0, 3.4, 7, 2.4, 'hide', rot=(-18, 0, -s * 24), at=(s * 4.4, 7.5, 0)); b(head, s * 5.6, 8.6, 1.3, 1.6, 4, .6, 'maw', None, rot=(-18, 0, -s * 24), at=(s * 4.4, 7.5, 0))
    fang(head, s * 2.8, -4.4, 11.4, 4.0, 1.4); fang(head, s * 3.4, -2.8, 8.4, 2.4, 1.0)
    b(head, s * 6.6, -2, 0, 2.4, 6, 4, 'mane', rot=(0, 0, s * 36), at=(s * 5.6, 2, 0))
b(head, 0, -5.4, -9, 12, 12, 3, 'iron', 'belt')
for k in range(8):
    a = 2 * math.pi * (k + .5) / 8; dx, dy = math.sin(a), math.cos(a); b(head, dx * 6.6, .6 + dy * 6.6, -9, 1.8, 4.6, 1.8, 'bone', None, rot=(0, 0, -math.degrees(a)), at=(dx * 6.6, .6 + dy * 6.6, -9))
b(head, 0, -3, -12.4, 8, 8, 4, 'hide')
jaw = bone('jaw', head, 0, -1, 3)
b(jaw, 0, -5, 7, 6.4, 2.8, 10); b(jaw, 0, -2.4, 7, 4.8, .6, 9, 'maw', 'throat')
for s in (1, -1): fang(jaw, s * 2.6, -2.4, 11, 3.4, 1.2); fang(jaw, s * .9, -2.4, 11.4, 1.6, .8)

# ------------------------------------------------ the demon porcupine: a squat black body under a crown of long quills (joints: body head quillC quillR quillL)
model('demon_beast_porcupine')
body = bone('body', -1, 0, 6, 0)
b(body, 0, 3, -1, 13, 10, 14); b(body, 0, 12, -2, 9, 3, 11, 'mane')
for s in (1, -1):
    for z in (4, -6): b(body, s * 5, 0, z, 3.4, 4, 3.6); b(body, s * 5, 0, z + 2.4, 3.4, 1.2, 1.6, 'bone', None)
head = bone('head', body, 0, 8, 6)
b(head, 0, 3, 9, 8, 7, 6); b(head, 0, 3.4, 13.4, 4.4, 3.6, 3.4); b(head, 0, 4.6, 15.4, 2.4, 1.8, .8, 'iron', None)
eyes(head, 2.4, 7.6, 12.1, 2.0, 1.3, third=(9.6, 12.0, 2.4))
for s in (1, -1): b(head, s * 3.4, 9, 7.6, 2, 3.4, 1.4, 'hide', rot=(0, 0, -s * 24), at=(s * 3, 9, 7.6)); fang(head, s * 1.2, 1.6, 14.6, 2.4, .8)
def quill(bn, x, y, z, l, rx, rz, w=1.3):
    b(bn, x, y, z, w, l * .72, w, 'quill', None, rot=(rx, 0, rz), at=(x, y, z))
    p = V((x, y, z)) + Euler((math.radians(rx), 0, math.radians(rz))).to_matrix() @ V((0, l * .70, 0)); box(bn, p.x, p.y, p.z, w * .5, l * .34, w * .5, 'bone', rot=(rx, 0, rz), at=tuple(p))
qc = bone('quillC', body, 0, 12, -2)
for k, z in enumerate((3, -1, -5)): quill(qc, 0, 13, z, 17 - k, -20 - 22 * k, 0, 1.6); quill(qc, 1.6, 12.6, z - 2, 14, -34 - 20 * k, -12); quill(qc, -1.6, 12.6, z - 2, 14, -34 - 20 * k, 12)
for nm, s in (('quillR', 1), ('quillL', -1)):
    q = bone(nm, body, s * 5, 10, -2)
    for k, z in enumerate((3, -2, -7)): quill(q, s * 3.6, 12, z, 14, -16 - 20 * k, -s * 34); quill(q, s * 6, 9, z + 1, 13, -20 - 18 * k, -s * 64); quill(q, s * 6.4, 6, z - 2, 10, -40 - 16 * k, -s * 92, 1.1)

# ------------------------------------------------ the chimera's serpent tail: a viper's head with brow horns (joints: head jaw)
model('demon_beast_serpent')
head = bone('head', -1, 0, 0, 0)
b(head, 0, -2, -3, 8, 6, 8, 'scute', 'scales'); b(head, 0, -1.6, 4, 11, 6, 8, 'scute', 'scales'); b(head, 0, -.8, 11, 8, 4.4, 7, 'scute', 'scales'); b(head, 0, 3.6, 4, 5, 2, 9, 'mane')
eyes(head, 3.2, 3.4, 8.1, 2.8, 1.8, third=(5.8, 8.0, 2.6))
for s in (1, -1):
    horn(head, s, 3.8, 4.6, 3, (5, 4.6, 4), lean=58, curl=22, out=30, w=2.4)
    fang(head, s * 2.6, -6.2, 12.6, 5.6, 1.3); b(head, s * 1.2, 1, 14.6, .8, .8, .6, 'iron', None)
jaw = bone('jaw', head, 0, -1, 0)
b(jaw, 0, -4.4, 6, 8, 2.4, 13, 'scute', 'scales'); b(jaw, 0, -2.1, 7, 6, .6, 11, 'maw', 'throat')
for s in (1, -1): fang(jaw, s * 2.4, -2, 11.6, 3.0, 1.0)
b(jaw, 0, -1.8, 15, .9, .5, 7, 'mane', None)
for s in (1, -1): b(jaw, s * 1.3, -1.8, 20, .7, .5, 4, 'mane', None, rot=(0, s * 30, 0), at=(0, -1.6, 18.4))

# ------------------------------------------------ a head of the hydra on its long neck (joints: n1 n2 n3 head jaw), standing up from y 0, looking +z
model('demon_beast_hydra')
n1 = bone('n1', -1, 0, 0, 0)
n2 = bone('n2', n1, 0, 9, -1.5)
n3 = bone('n3', n2, 0, 18, 0)
for bn, y, z, w in ((n1, -1, -1, 8.4), (n2, 8, -1.5, 7.2), (n3, 17, -.2, 6.4)):
    b(bn, 0, y, z, w, 11, w, 'scute', 'scales'); b(bn, 0, y + .5, z + w / 2, w * .7, 10, 1.4, 'quill', 'plates'); b(bn, 0, y + 3, z - w / 2 - 1, 1.6, 6, 3, 'mane', rot=(-34, 0, 0))
head = bone('head', n3, 0, 27, 0)
b(head, 0, 24.6, 2, 10, 7, 9, 'scute', 'scales'); b(head, 0, 26, 9.6, 8, 4.6, 7, 'scute', 'scales'); b(head, 0, 31.2, 2, 6, 1.6, 7, 'mane')
eyes(head, 3.2, 29.6, 6.7, 2.8, 1.8, third=(32.6, 6.6, 2.8))
for s in (1, -1):
    horn(head, s, 3.8, 30.4, 0, (5.4, 5, 4.4, 3.4), lean=52, curl=18, out=34, w=2.8)
    b(head, s * 7.0, 25, 0, 4, 6, 1.2, 'mane', rot=(0, s * 30, -s * 20), at=(s * 5, 27, 0))
    fang(head, s * 2.6, 22.4, 12, 4.0, 1.2); fang(head, s * 2.8, 24, 8.4, 2.2, .9)
jaw = bone('jaw', head, 0, 26, 2)
b(jaw, 0, 22, 7.4, 7, 2.4, 11, 'scute', 'scales'); b(jaw, 0, 24.3, 8, 5.4, .6, 10, 'maw', 'throat')
for s in (1, -1): fang(jaw, s * 2.4, 24.4, 12, 3.0, 1.0)
b(jaw, 0, 24.6, 13, .8, .5, 7, 'mane', None)

# ------------------------------------------------ the mantle: what he wears. Feet at y 0, a player 32 high, looking +z (joints: root hood pauldronR pauldronL cape tail)
model('demon_beast_pelt')
root = bone('root', -1, 0, 0, 0)
hood = bone('hood', root, 0, 24, 0)
b(hood, 0, 31.8, -.4, 10.4, 3, 10.4); b(hood, 0, 33.6, 3.4, 8, 2.6, 6.4); b(hood, 0, 23, -5.6, 10.4, 10, 2)
for s in (1, -1):
    b(hood, s * 5.4, 25, -1.6, 1.8, 8, 7); b(hood, s * 3.0, 29.8, 6.4, 1.2, 3.4, 1.2, 'bone', None); b(hood, s * 1.2, 31, 6.4, .8, 1.6, .8, 'bone', None)
    b(hood, s * 2.2, 34.0, 6.7, 2.4, 1.4, .4, 'eyeball', None)
    horn(hood, s, 5.0, 33, 1, (6, 5.6, 5, 4.4), lean=20, curl=40, out=52, w=3.4)
b(hood, 0, 34.0, 6.8, 1.2, 2.6, .4, 'eyeball', None)
for k in range(4): b(hood, 0, 34.4 - k * .4, 1.6 - k * 2.4, 2, 5 - k * .5, 2.4, 'mane', rot=(-44, 0, 0))
for nm, s in (('pauldronR', 1), ('pauldronL', -1)):
    q = bone(nm, root, s * 6, 24, 0)
    b(q, s * 7.0, 21.6, 0, 7, 5, 7.4); b(q, s * 8.6, 25.4, 0, 5, 2.6, 8, 'mane', rot=(0, 0, -s * 14), at=(s * 6, 26, 0))
    for z, h in ((2.4, 6), (-.6, 8), (-3.4, 5)): b(q, s * 9.6, 26, z, 1.8, h, 1.8, 'bone', None, rot=(0, 0, -s * 34), at=(s * 9.6, 26, z))
    b(q, s * 8.0, 17.6, 0, 5.4, 4, 5.6, 'mane')
    b(q, s * 6.4, 10.4, 0, 5.4, 6, 5.6); b(q, s * 6.4, 9.6, 0, 6, 1.4, 6.2, 'iron', 'belt')
    for x in (-1.6, .2, 2.0): b(q, s * (6.4 + x), 4.6, 3.4, 1.1, 6, 1.1, 'bone', None, rot=(-26, 0, 0), at=(s * (6.4 + x), 10, 2.6))
cape = bone('cape', root, 0, 24, -2)
b(cape, 0, 18, -3.4, 10, 7, 2.4); b(cape, 0, 12, -4.4, 11, 7, 1.6, 'hide'); b(cape, 0, 6.4, -5.4, 12, 7, 1.4)
for k in range(5): b(cape, (k - 2) * 2.6, 2.4 + 1.6 * (k % 2), -5.8, 2.2, 6, 1.2, 'mane', rot=(8, 0, (k - 2) * 9), at=((k - 2) * 2.6, 8, -5.8))
for k in range(4): b(cape, 0, 22 - k * 3.6, -5.6 - k * .5, 1.8, 4.6, 2, 'bone', None, rot=(-52, 0, 0))
tail = bone('tail', root, 0, 12, -3)
b(tail, 0, 10, -8, 3, 3, 8, rot=(-22, 0, 0)); b(tail, 0, 6.4, -13.6, 2.6, 2.6, 7, rot=(-34, 0, 0)); b(tail, 0, 4.6, -18, 2.2, 2.2, 5, rot=(8, 0, 0)); b(tail, 0, 5.8, -21.4, 3.6, 3.6, 3, 'mane', rot=(45, 0, 45))

# ------------------------------------------------ a plate of hydra hide: overlapping scales and a thorn, faces +z, middle at 0 (joint: plate)
model('demon_beast_scute')
p = bone('plate', -1, 0, 0, 0)
b(p, 0, -7, 0, 12, 14, 2, 'hide'); b(p, 0, 7, -.2, 8, 3, 1.8, 'hide'); b(p, 0, -11, -.2, 8, 4, 1.8, 'hide'); b(p, 0, -13, -.4, 4, 2, 1.6, 'mane')
for s in (1, -1): b(p, s * 7, -5, -.3, 3, 10, 1.8, 'mane'); b(p, s * 9, -2, -.4, 1.8, 6, 1.8, 'bone', None, rot=(0, 0, -s * 62), at=(s * 8.4, 0, 0))
b(p, 0, -5, 1.8, 7, 9, 1.8, 'scute', 'scales'); b(p, 0, -2.6, 3.2, 3.6, 4.4, 1.6, 'mane')
b(p, 0, -1.6, 5.6, 2.4, 2.6, 5, 'bone', None); b(p, 0, -1.0, 9.6, 1.2, 1.2, 4, 'bone', None)

finish(sys.argv[1], 'magic_kit_draft', 512)
