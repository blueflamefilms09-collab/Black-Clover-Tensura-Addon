"""Demon Beast Magic: beasts of the underworld, blocky, built, lit and baked in Blender through spell_lib; then the pictures of the black-violet aura (fur, claw strokes, circles, scales, quills). Own designs, no character.
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path[:0] = ['/home/user/Black-Clover-Tensura-Addon/tools/blender', '/tmp/claude-0/s/965077976365/scratchpad/magic/work/lib']
import spell_lib
from spell_lib import *
import pic; from pic import c, fbm, rgba, pick, tile2, equal
spell_lib.K = 1
for k, v in {'hide': '130E1F 1F1731 2D2247 403063 564281 7560AA', 'mane': '1A0E30 301858 4A2584 6A3AB0 9460D6 C8A2F6', 'bone': '3E3248 6E6070 A4978E D2C8B2 F4EEDA', 'maw': '14040E 2C0A20 4A1230 6E1E42 93345A', 'scute': '0A0A16 131428 1E2140 2C325C 40497E 6470A8',
          'quill': '120C1C 2A1E3C 5A4A66 A09088 DCD2BC FAF4E2', 'iron': '101016 22222E 383848 565668 7C7C90', 'eyeball': 'E08A10 FFC428 FFF09A', 'venom': '1E3A10 3E7A1C 7ED03A'}.items(): R[k] = np.stack([c(h) for h in v.split()])
def skin(f, light):
    """short coat in big pixels, combed along the face; light above, dark below; no drawn outline"""
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; m, side = f['mat'], f['side']; n1 = noise(g, h, w, 4); st = g.random((h//3+2, w+1))[(y+(x % 3)).astype(int)//3, x]; s = 1-(y+.5)/h
    if m == 'eyeball':
        o = np.zeros((h, w, 3)); o[:] = R[m][1]; o[0, :] = R[m][2]; o[np.abs(x-(w-1)/2) < .6] = c('2A0A08'); return o
    if m == 'mane': v = .16+.50*s+(st-.5)*.34+(n1-.5)*.16
    elif m == 'bone': v = .42+.36*s+(n1-.5)*.22-.10*(y % 4 == 3)
    elif m == 'quill': v = .30+.4*((y//3) % 2)+(n1-.5)*.14
    elif m == 'scute': v = .30+.20*s+(n1-.5)*.20+.24*((y % 3 == 0) & ((x+2*(y//3 % 2)) % 4 != 0))-.14*(y % 3 == 2)
    elif m == 'maw': v = .30+(n1-.5)*.4+.16*(x % 3 == 0)
    else: v = .30+.16*s+(st-.5)*.30+(n1-.5)*.24
    o = R[m][(np.clip(v+(light-.55)*.62, 0, .999)*len(R[m])).astype(int)].copy()
    if m == 'hide' and side != 'bottom' and min(h, w) > 4: o[(st > .93) & (s > .3)] = R['mane'][2]
    return o
spell_lib.paint = skin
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

# ------------------------------------------------ the hound of the underworld: deep chest, thin waist, long jaw, two horns swept back (joints: body head jaw legFR legFL legBR legBL shinFR shinFL shinBR shinBL tail)
def dog(name, fine):
    model(name); body = bone('body', -1, 0, 14, 0)
    b(body, 0, 9, 4, 9, 11, 9); b(body, 0, 11.4, -3.4, 7, 8, 7); b(body, 0, 11, -9.4, 8, 9, 6); b(body, 0, 18.6, 5, 6, 4, 8, 'mane')
    if fine:
        for y, z, h in ((21, 7.4, 6), (20.6, 3.4, 7), (18.4, -1, 5), (18.4, -5, 4)): b(body, 0, y, z, 1.8, h, 3, 'mane', rot=(-48, 0, 0), at=(0, y, z))
    head = bone('head', body, 0, 18, 8.4)
    b(head, 0, 15, 11.4, 7, 9, 7, rot=(-24, 0, 0)); b(head, 0, 18.4, 15.4, 7.4, 7, 7); b(head, 0, 19, 21.4, 4.6, 3.6, 7); b(head, 0, 21.4, 24.6, 2.6, 1.6, 1, 'iron')
    for s in (1, -1):
        b(head, s*2.5, 22.4, 18.8, 2, 1.4, .5, 'eyeball', None, rot=(0, 0, s*16)); fang(head, s*1.7, 16.2, 24, 3.2, 1.1)
        if fine: b(head, s*2.8, 24, 18.6, 3, 1, 1.4, rot=(0, 0, s*20)); horn(head, s, 2.8, 24.6, 13.6, (5, 4.6, 4), lean=52, curl=18, out=20, w=2.6); fang(head, s*2, 17.4, 20.8, 2, .9)
        else: b(head, s*2.8, 24, 13.6, 1.8, 9, 1.8, 'bone', rot=(-58, 0, -s*14), at=(s*2.8, 24.6, 13.6))
    jaw = bone('jaw', head, 0, 19, 16.4); b(jaw, 0, 16, 20, 4, 2.4, 9); 
    if fine: b(jaw, 0, 18.3, 20.4, 2.8, .5, 8, 'maw')
    for s in (1, -1): fang(jaw, s*1.4, 18.2, 23.6, 2.6, 1)
    hips = []
    for nm, x, z in (('legFR', 3.6, 6), ('legFL', -3.6, 6), ('legBR', 3.4, -10), ('legBL', -3.4, -10)): g = bone(nm, body, x, 13, z); hips.append(g); b(g, x, 6.4, z+(0 if z > 0 else .6), 3.4, 8, 4.4 if z > 0 else 5.4)
    for g, nm, x, z in zip(hips, ('shinFR', 'shinFL', 'shinBR', 'shinBL'), (3.6, -3.6, 3.4, -3.4), (6, 6, -10, -10)):
        q = bone(nm, g, x, 7, z); b(q, x, 1, z-.4, 2.4, 6.6, 2.8); b(q, x, 0, z+.8, 3.2, 1.8, 4.6)
        if fine: b(q, x, 0, z+3.7, 2.6, 1.1, 1.6, 'bone')
    tail = bone('tail', body, 0, 18, -12); b(tail, 0, 16.4, -16, 2.4, 2.4, 9, rot=(24, 0, 0)); b(tail, 0, 19, -23, 2.8, 2.8, 7, 'mane', rot=(14, 0, 0))
dog('demon_beast_hound', True); dog('demon_beast_pup', False)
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

model('demon_beast_hydra')
head = bone('head', -1, 0, 27, 0)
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

finish(sys.argv[1], 'magic_kit_draft', 512)
exec(open(__file__.replace('models.py','pictures.py')).read())
