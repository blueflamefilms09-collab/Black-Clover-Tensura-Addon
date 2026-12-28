"""Blocky figures of the Water drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out ; then python cards.py (torn pieces of water on the free part of the sheet)"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['deep'] = ramp('040C28 071C50 0C3484 1658B4 2A86DC 5CC0F8')
R['aqua'] = ramp('0A3C84 1268B8 1E98DC 48C8F6 98EAFF E4FBFF')
R['foam'] = ramp('5AA6DC 9AD2F4 CDEEFF ECFAFF FFFFFF FFFFFF')
R['glow'] = ramp('B0FFF4 E0FFFC FFFFFF FFFFFF FFFFFF')
R['maw'] = ramp('02061A 050F34 0A1C54 123078 1E4C9C')
R['silver'] = ramp('16264E 3A5C92 7CA6D6 BCDCF6 E8F6FF FFFFFF')

# ---------------------------------------------------------------- the sea dragon's head (front +z): long wedge of a snout, sunken eyes, a mane of fins swept back
model('water_dragon'); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -4, 4)
box(sk, 0, -7, -6, 15, 15, 12, 'deep', art='flow')
box(sk, 0, -5, 5, 19, 13, 13, 'deep', art='flow')
box(sk, 0, 5.4, 8, 12, 4, 16, 'deep', art='flow', rot=(9, 0, 0))
box(sk, 0, -4.4, 17, 15, 9, 14, 'deep', art='flow', rot=(6, 0, 0))
box(sk, 0, -4.8, 28, 11.6, 7.4, 13, 'deep', art='flow', rot=(4, 0, 0))
box(sk, 0, -5.4, 36, 8.6, 6.2, 8, 'aqua', art='flow')
box(sk, 0, -8, 39.4, 4.4, 6, 3.6, 'silver', rot=(-16, 0, 0))                 # the hooked beak
box(sk, 0, 3.2, 24, 3.4, 3.2, 26, 'aqua', art='flow', rot=(9, 0, 0))         # ridge of the nose
box(sk, 0, -5.8, 20, 12.6, 1.6, 34, 'maw')
for s in (1, -1):
    box(sk, s * 3.4, .6, 36.5, 2.6, 2.4, 5, 'foam', rot=(-14, 0, 0))
    box(sk, s * 8.6, 3.4, 13, 6.4, 4.2, 15, 'aqua', art='flow', rot=(14, s * 14, -s * 20))      # brow, drawn down to the nose
    box(sk, s * 8.5, .2, 14.6, 2.6, 4, 8, 'maw', rot=(10, s * 12, 0))
    box(sk, s * 9.3, 1.1, 15.4, 2, 2.4, 5.4, 'glow', rot=(16, s * 12, 0))
    box(sk, s * 9.4, -7, 8, 3, 9, 9, 'aqua', art='flow', rot=(0, s * 12, 0))
    box(sk, s * 7.4, -5.6, 21, 2.4, 3.2, 17, 'aqua', art='flow', rot=(4, s * 11, 0))            # lip
    p = V((s * 6, 8, 5)); a = -62                                                             # horns
    for k, (w, l, mm) in enumerate(((4.8, 9, 'deep'), (3.8, 10, 'aqua'), (2.8, 9, 'silver'), (1.6, 7, 'foam'))):
        e = (a, 0, -s * (20 - 6 * k)); box(sk, p.x, p.y, p.z, w, l + 1.4, w, mm, rot=e, at=tuple(p), art='flow' if k < 2 else None); p = p + Euler([math.radians(q) for q in e]).to_matrix() @ V((0, l, 0)); a -= 11
    for k, (yy, l, up, out) in enumerate(((3, 17, 20, 22), (-1, 20, 2, 30), (-5.4, 15, -18, 26))):   # the mane: each fin a dark blade with a bright edge and a torn white point
        at = (s * 9, yy, 4); box(sk, s * 9, yy - 2.6, 4 - l * .36, 1.4, 5.2, l * .72, 'deep', art='web', rot=(up, -s * out, 0), at=at)
        box(sk, s * 9, yy + 2.2, 4 - l * .44, 1.8, 1.4, l * .88, 'aqua', rot=(up, -s * out, 0), at=at)
        box(sk, s * 9, yy - 1.4, 4 - l * .84, 1.1, 2.6, l * .24, 'foam', rot=(up, -s * out, 0), at=at)
    for i, (z, h, l) in enumerate(((36, 7.6, 2.4), (31.5, 3.6, 1.8), (27.5, 5, 2), (23.5, 3.2, 1.8), (19.5, 4.2, 2), (15.8, 2.6, 1.6))):
        box(sk, s * (3.4 + (36 - z) * .19), -5.4 - h, z, l, h + .8, l, 'foam', rot=(10, 0, -s * 5))
    for i, (z, h, l) in enumerate(((33, 6.4, 2.2), (28.6, 3.4, 1.8), (24.4, 4.6, 2), (20, 3, 1.8), (16, 3.6, 1.8))):
        box(jw, s * (2.8 + (33 - z) * .18), -8.8, z, l, h, l, 'foam', rot=(8, 0, s * 6))
    box(jw, s * 6.6, -12, 10, 3.4, 8, 10, 'deep', art='flow', rot=(0, s * 6, 0))
    box(jw, s * 5.6, -11.4, 22, 1.8, 3.4, 20, 'aqua', art='flow', rot=(0, s * 7, 0))
    box(jw, s * 3.4, -16, 9, 1.2, 4.4, 16, 'aqua', rot=(26, -s * 14, 0), at=(s * 3.4, -12, 16))   # beard
for i, (z, h) in enumerate(((12, 7), (4, 11), (-4, 10))):
    box(sk, 0, 8 - i * .4, z, 1.5, h, 7, 'aqua' if i % 2 else 'deep', art='web', rot=(-48, 0, 0), at=(0, 8, z)); box(sk, 0, 8 + h - 1.6, z - .6, 1.2, 4.4, 4.4, 'foam', rot=(-48, 0, 0), at=(0, 8, z))
box(jw, 0, -13, 13, 12.4, 4.6, 16, 'deep', art='flow'); box(jw, 0, -12.2, 26, 9.4, 3.8, 14, 'deep', art='flow'); box(jw, 0, -11.6, 34, 6, 3.4, 4, 'aqua')
box(jw, 0, -8.8, 20, 9, .8, 26, 'maw'); box(jw, 0, -8.2, 19, 4.4, 1.2, 19, 'aqua', rot=(-5, 0, 0))

# ---------------------------------------------------------------- one fin of the back
model('water_fin'); b = bone('fin', -1, 0, 0, 0)
box(b, 0, -2, 0, 5, 5, 11, 'deep', art='flow'); box(b, 0, 1, -1, 1.6, 12, 7, 'deep', art='web', rot=(-46, 0, 0), at=(0, 2, 2)); box(b, 0, 1, 3, 1.9, 11, 1.8, 'aqua', rot=(-46, 0, 0), at=(0, 2, 2)); box(b, 0, 12, -1, 1.2, 5, 4, 'foam', rot=(-46, 0, 0), at=(0, 2, 2))

# ---------------------------------------------------------------- the Valkyrie's armour on a player's body (1 = a sixteenth of a block, feet at 0, front +z, her right hand at -x)
model('water_valkyrie'); bd = bone('body', -1, 0, 0, 0); ar = bone('armR', bd, -5.9, 22.7, 0); al = bone('armL', bd, 5.9, 22.7, 0); lr = bone('legR', bd, -2.1, 12, 0); ll = bone('legL', bd, 2.1, 12, 0)
box(bd, 0, 12.4, 0, 8.8, 5.4, 5.2, 'deep', art='flow')                                           # corset
for k in range(3): box(bd, 0, 12.6 + 1.9 * k, 2.6, 5.4 - k, 1.1, .8, 'silver')
box(bd, 0, 17.4, 0, 9.4, 5.6, 5.6, 'aqua', art='flow')
for s in (1, -1):
    box(bd, s * 2.3, 17.6, 2.9, 4.5, 4.8, 2.2, 'silver', art='plate', rot=(-10, s * 10, -s * 5)); box(bd, s * 2.6, 21.6, 2.2, 4.6, 1.2, 2.4, 'aqua', rot=(0, 0, s * 14))
    box(bd, s * 3.7, 22.6, 0, 2.6, 1.6, 5.8, 'silver', rot=(0, 0, -s * 10))
    for k, (a, l) in enumerate(((8, 6.6), (-14, 5.4), (-36, 4))): box(bd, s * 5.1, 29, -1.4, 1, 2.1, l, 'silver' if k == 0 else 'aqua' if k == 1 else 'deep', rot=(28 + a * -1.2, -s * 10, 0), at=(s * 4.8, 29.6 - k * 1.1, 1.4)) if False else None
    for k, (l, up) in enumerate(((9, 52), (7.4, 30), (5.4, 8))):                              # winged ear guards
        box(bd, s * (5 + .3 * k), 27.8 - k * .9, .6 - l / 2, 1, 2.3, l, ('silver', 'aqua', 'deep')[k], rot=(up, -s * 16, 0), at=(s * 4.8, 28.4 - k, 1.4))
    box(bd, s * 4.9, 26.6, 1, 1.4, 3, 3, 'glow')
box(bd, 0, 23.2, 0, 5.4, 1.8, 5.2, 'silver', art='bands'); box(bd, 0, 20, 4.2, 2, 2.6, 1, 'glow', rot=(0, 0, 45))
box(bd, 0, 30, 0, 8.9, 1.3, 8.9, 'silver'); box(bd, 0, 31, 4.3, 2.2, 1.8, .9, 'glow', rot=(0, 0, 45))      # the crown: a band and seven prongs
for k, a in enumerate((0, 38, -38, 78, -78, 122, -122)):
    g = math.radians(a); h = (6.6, 4.4, 4.4, 5.2, 5.2, 3.2, 3.2)[k]; q = 4.5; x, z = math.sin(g) * q, math.cos(g) * q; rr = (12 * math.cos(g), 0, -12 * math.sin(g)); box(bd, x, 30.6, z, 1.9, h * .55, 1.3, 'aqua', rot=(rr[0], 0, rr[2]), at=(x, 30.6, z)); box(bd, x, 30.6 + h * .5, z, 1.0, h * .7, .8, 'foam', rot=rr, at=(x, 30.6, z))
for lay, (n, l, w, mm, tilt, y) in enumerate(((8, 6.4, 4.2, 'deep', 26, 12.6), (8, 4.6, 3.6, 'aqua', 40, 13.2))):         # skirt of water petals
    for k in range(n):
        a = 360 * (k + .5 * lay) / n; g = math.radians(a); x, z = math.sin(g) * 3.9, math.cos(g) * 2.4
        if lay == 1 and False: continue
        box(bd, x, y - l, z, w, l, .9, mm, art='web', rot=(-tilt, a, 0), at=(x, y, z)); box(bd, x, y - l - 1, z + .1, w * .55, 1.6, .9, 'foam' if lay else 'silver', rot=(-tilt, a, 0), at=(x, y, z))
for s, b in ((-1, ar), (1, al)):
    X = s * 5.9
    for k, (w, y, t) in enumerate(((6.6, 21.2, 8), (6.0, 19.4, 16), (5.2, 17.8, 24))): box(b, X + s * (.7 + .2 * k), y, 0, w, 2.5, w, ('silver', 'aqua', 'deep')[k], art=('plate', 'flow', 'flow')[k], rot=(0, 0, s * t))
    for k in range(3): box(b, X + s * 3.2, 23 - k * .3, 1.8 - 2.2 * k, 1.2, 5.4 - k, 1.8, 'foam' if k == 0 else 'aqua', rot=(-18 * k, 0, -s * (38 + 8 * k)), at=(X + s * 2.6, 23, 1.8 - 2.2 * k))
    box(b, X, 12.8, 0, 5, 4.6, 5, 'aqua', art='flow'); box(b, X, 16.8, 0, 5.8, 1.2, 5.8, 'silver'); box(b, X, 12.2, 0, 5.4, 1.1, 5.4, 'silver')
    for k in range(2): box(b, X + s * 2.9, 15 + 1.4 * k, -.6 - k, 1, 5.4 - k, 2.4, ('silver', 'aqua')[k], rot=(-30 - 14 * k, 0, -s * 20), at=(X + s * 2.6, 15.6 + k, 0))
for s, b in ((-1, lr), (1, ll)):
    X = s * 2.35
    box(b, X, 1, 0, 5.0, 6.6, 5.0, 'aqua', art='flow'); box(b, X, 0, .7, 4.7, 1.6, 6.4, 'silver'); box(b, X, 7.2, 0, 5.6, 1.4, 5.6, 'silver'); box(b, X, 7, 2.6, 3.4, 3.6, 1.6, 'silver', art='plate', rot=(-8, 0, 0)); box(b, X, 1.8, 2.5, 1.4, 5.4, .8, 'silver')
    for k in range(3): box(b, X + s * 2.6, 6.6 - 1.2 * k, -1.2, 1, 2, 5.6 - k, ('silver', 'aqua', 'deep')[k], rot=(44 - 14 * k, -s * 14, 0), at=(X + s * 2.4, 7.4 - 1.2 * k, .6))
for s in (1, -1):                                                                             # roots of the wings
    box(bd, s * 2.6, 18.4, -3.4, 3, 4.6, 2, 'silver', art='plate', rot=(0, -s * 20, s * 18)); box(bd, s * 5.6, 21, -5, 7.6, 2.6, 2.2, 'silver', rot=(0, s * 22, s * 26))

# ---------------------------------------------------------------- her lance (points to +z, the hand at 0)
model('water_lance'); b = bone('lance', -1, 0, 0, 0)
box(b, 0, -1, -6, 2, 2, 16, 'silver', art='bands'); box(b, 0, -1.6, -15, 3.2, 3.2, 3, 'aqua'); box(b, 0, -.9, -18.5, 1.8, 1.8, 5, 'foam')
for k in range(4):                                                                            # the guard: four fins swept back over the hand
    a = 45 + 90 * k; box(b, 0, 2, 2, 3.6, 7.4, 1.4, 'silver', art='plate', rot=(-52, 0, a) if False else (0, 0, a), at=(0, 0, 2)); box(b, 0, 6.6, -1.4, 2.4, 2, 6.4, 'aqua', rot=(0, 0, a), at=(0, 0, 2)); box(b, 0, 7, -6, 1.2, 1.4, 4.6, 'foam', rot=(0, 0, a), at=(0, 0, 2))
for k, (w, z, l, mm) in enumerate(((6.6, 6, 7, 'aqua'), (7.2, 10, 1.8, 'silver'), (5.8, 15, 9, 'deep'), (4.9, 24, 10, 'aqua'), (5.5, 29, 1.6, 'silver'), (4, 34, 10, 'deep'), (3, 43, 9, 'aqua'), (2, 51, 8, 'silver'), (1.1, 57, 6, 'foam'))): box(b, 0, -w / 2, z, w, w, l, mm, rot=(0, 0, 45 * (k % 2)), art='flow' if mm in ('deep', 'aqua') else None)
finish(sys.argv[1], 'magic_kit_draft', 512)
