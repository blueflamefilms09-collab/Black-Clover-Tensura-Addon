"""Blocky figures of the Water drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out ; then python cards.py (torn pieces of water on the free part of the sheet)"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['deep'] = ramp('040C28 071C50 0C3484 1658B4 2A86DC 5CC0F8')
R['aqua'] = ramp('0A3C84 1268B8 1E98DC 48C8F6 98EAFF E4FBFF')
R['foam'] = ramp('5AA6DC 9AD2F4 CDEEFF ECFAFF FFFFFF FFFFFF')
R['glow'] = ramp('B0FFF4 E0FFFC FFFFFF FFFFFF FFFFFF')
R['eye'] = ramp('A86A10 E8A820 FFD84A FFF0A0 FFFBE0')
R['maw'] = ramp('02061A 050F34 0A1C54 123078 1E4C9C')
R['silver'] = ramp('16264E 3A5C92 7CA6D6 BCDCF6 E8F6FF FFFFFF')

# ---------------------------------------------------------------- the sea dragon's head (front +z): few big parts that read from afar: long snout, heavy brow, one eye a side, two swept horns, seven large fins as a mane
model('water_dragon'); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -4, 2)
box(sk, 0, -8, 0, 21, 17, 18, 'deep', art='flow')                            # skull
box(sk, 0, -4.6, 15, 16, 10.4, 18, 'deep', art='flow', rot=(5, 0, 0))        # snout, in two steps
box(sk, 0, -4.8, 30, 12, 8, 16, 'deep', art='flow', rot=(3, 0, 0))
box(sk, 0, 3.0, 27, 5, 2.6, 24, 'aqua', rot=(5, 0, 0))                       # one light ridge down the nose
box(sk, 0, -5.4, 21, 13, 1.4, 34, 'maw')
box(sk, 0, -4.4, 38.6, 9, 6.4, 3.4, 'aqua')
for s in (1, -1):
    box(sk, s * 4.2, 2.0, 35, 3.6, 3, 5, 'aqua', rot=(-10, 0, 0))            # nostril
    box(sk, s * 9.8, -1.6, 10, 2.8, 8.6, 14, 'maw')                          # deep socket, the eye in it, a slit in the eye
    box(sk, s * 10.6, -.4, 11, 2.4, 5.6, 8.4, 'eye', rot=(12, 0, 0))
    box(sk, s * 10.9, -.2, 11.6, 2.3, 5.2, 1.9, 'maw', rot=(12, 0, 0))
    box(sk, s * 9.4, 6.6, 9, 6, 4, 20, 'deep', art='flow', rot=(15, s * 8, -s * 12)); box(sk, s * 9.4, 10, 9, 4, 1.4, 20, 'aqua', rot=(15, s * 8, -s * 12))  # brow
    box(sk, s * 10.4, -9, 0, 3, 9, 11, 'deep', art='flow')                  # cheek
    p = V((s * 6.4, 8, 1)); a = -50                                          # horn: three thick steps, swept back
    for k, (w, l, mm) in enumerate(((7, 14, 'silver'), (5, 13, 'silver'), (2.8, 12, 'foam'))):
        e = (a, 0, -s * (20 - 8 * k)); box(sk, p.x, p.y, p.z, w, l + 2, w, mm, rot=e, at=tuple(p), art='bands' if k == 0 else None); p = p + Euler([math.radians(q) for q in e]).to_matrix() @ V((0, l, 0)); a -= 19
    for k, (yy, l, h, up, out) in enumerate(((4, 26, 12, 24, 34), (-4, 28, 13, -4, 42), (-11, 21, 11, -34, 32))):      # mane: large blades, dark root, bright front edge, white torn end
        at = (s * 9, yy, -4)
        for j, (hh, z0, z1) in enumerate(((1, 0, .40), (.74, .40, .70), (.40, .70, 1))):
            box(sk, s * 9, yy + h / 2 - h * hh, -4 - l * (z0 + z1) / 2, 2.2 - .4 * j, h * hh, l * (z1 - z0), 'aqua' if j == 2 else 'deep', art='web', rot=(up, -s * out, 0), at=at)
        box(sk, s * 9, yy + h / 2 - 1, -4 - l * .52, 2.8, 2, l * 1.04, 'foam', rot=(up, -s * out, 0), at=at)
    box(sk, s * 5.0, -16.5, 35.4, 3.6, 13, 3.6, 'foam', rot=(8, 0, -s * 4))  # few fangs, large
    box(sk, s * 6.6, -12.4, 23.6, 3, 8.6, 3.4, 'foam', rot=(8, 0, -s * 4))
    box(jw, s * 4.4, -9.6, 31, 3, 9, 3, 'foam', rot=(8, 0, s * 4))
    box(jw, s * 5.6, -9.6, 18, 2.6, 5.6, 3, 'foam', rot=(8, 0, s * 4))
    box(jw, s * 7.6, -13.4, 14, 2.4, 6.4, 22, 'deep', rot=(0, s * 5, 0)); box(jw, s * 8, -8.4, 14, 2.4, 1.4, 22, 'aqua', rot=(0, s * 5, 0))
for j, (hh, z0, z1) in enumerate(((14, 2, -10), (10, -10, -19), (6, -19, -28))): box(sk, 0, 20 - hh, (z0 + z1) / 2, 2.4 - .4 * j, hh, z0 - z1, 'aqua' if j == 2 else 'deep', art='web', rot=(28, 0, 0), at=(0, 8, 0))
box(sk, 0, 19, -14, 3, 2, 32, 'foam', rot=(28, 0, 0), at=(0, 8, 0))
box(jw, 0, -15, 10, 15, 6, 20, 'deep', art='flow'); box(jw, 0, -14, 27, 11, 5, 16, 'deep', art='flow'); box(jw, 0, -13, 35.6, 7, 3.6, 3, 'aqua')
box(jw, 0, -9.4, 19, 11, 1, 28, 'maw'); box(jw, 0, -8.6, 18, 5.4, 1.6, 20, 'aqua', rot=(-5, 0, 0))

# ---------------------------------------------------------------- the sea serpent's head (Solid): narrow, flat, smooth, a long upper lip, no horns, no mane; two thin fins laid back
model('water_viper'); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -2, 2)
box(sk, 0, -3, 1, 13, 9, 14, 'deep', art='scales'); box(sk, 0, -2.4, 13, 11, 6.4, 14, 'deep', art='scales', rot=(6, 0, 0)); box(sk, 0, -2.6, 23, 8, 4.6, 9, 'aqua', art='flow', rot=(9, 0, 0)); box(sk, 0, 4.2, 9, 3, 1.4, 24, 'silver', rot=(6, 0, 0)); box(sk, 0, -3.2, 14, 9, 1, 22, 'maw')
for s in (1, -1):
    box(sk, s * 6.3, 1.2, 8, 1.6, 3.2, 5.6, 'eye', rot=(14, 0, 0)); box(sk, s * 6.6, 1.2, 8.4, 1.5, 3, 1.3, 'maw', rot=(14, 0, 0)); box(sk, s * 5.6, 4.6, 8, 3.4, 1.8, 11, 'deep', rot=(16, s * 6, 0))
    box(sk, s * 7, -1, -10, 1, 6, 16, 'aqua', art='web', rot=(10, -s * 24, 0), at=(s * 6, 0, -2)); box(sk, s * 3, -11, 23, 1.7, 9, 1.8, 'foam', rot=(14, 0, 0)); box(jw, s * 3, -5, 21, 1.4, 4, 1.4, 'foam')
box(jw, 0, -6, 9, 9.6, 3, 18, 'deep', art='flow'); box(jw, 0, -5.6, 21, 6.6, 2.4, 7, 'aqua'); box(jw, 0, -3.2, 14, 1.6, .8, 20, 'maw')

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
    box(b, X, 1, 0, 5.0, 6.6, 5.0, 'aqua', art='flow'); box(b, X, 0, .7, 4.7, 1.6, 6.4, 'silver'); box(b, X, 7.2, 0, 5.6, 1.4, 5.6, 'silver'); box(b, X, 8.4, 0, 4.8, 3, 4.8, 'deep', art='flow'); box(b, X, 7, 2.6, 3.4, 3.6, 1.6, 'silver', art='plate', rot=(-8, 0, 0)); box(b, X, 1.4, 2.5, 3.6, 5.6, .8, 'silver', art='plate')
    for k in range(3): box(b, X + s * 2.6, 6.6 - 1.2 * k, -1.2, 1, 2, 5.6 - k, ('silver', 'aqua', 'deep')[k], rot=(44 - 14 * k, -s * 14, 0), at=(X + s * 2.4, 7.4 - 1.2 * k, .6))
for s in (1, -1):                                                                             # roots of the wings
    box(bd, s * 2.6, 18.4, -3.4, 3, 4.6, 2, 'silver', art='plate', rot=(0, -s * 20, s * 18)); box(bd, s * 5.6, 21, -5, 7.6, 2.6, 2.2, 'silver', rot=(0, s * 22, s * 26))

# ---------------------------------------------------------------- one gauntlet for her own view (forearm along z, the fist at 0, an arm is 4 wide)
model('water_gauntlet'); b = bone('glove', -1, 0, 0, 0)
box(b, 0, -2.5, -4.6, 5, 5, 6.4, 'aqua', art='flow'); box(b, 0, -2.9, -1.6, 5.8, 5.8, 1.2, 'silver'); box(b, 0, -2.9, -8.2, 5.8, 5.8, 1.6, 'silver', art='bands'); box(b, 0, 2.3, -4.8, 2.8, 1.1, 5, 'deep', art='flow'); box(b, 0, 3.0, -4.4, 1.2, .8, 1.2, 'glow', rot=(0, 45, 0))
for s in (1, -1):
    for k in range(3): box(b, s * (2.8 + .3 * k), -.6 - k, -8 - k, 1, 2.6 - .4 * k, 6 - k, ('silver', 'aqua', 'deep')[k], rot=(14 - 16 * k, -s * 18, 0), at=(s * 2.6, 0, -5))

# ---------------------------------------------------------------- her lance (points to +z, the hand at 0)
model('water_lance'); b = bone('lance', -1, 0, 0, 0)
box(b, 0, -1, -6, 2, 2, 16, 'silver', art='bands'); box(b, 0, -1.6, -15, 3.2, 3.2, 3, 'aqua'); box(b, 0, -.9, -18.5, 1.8, 1.8, 5, 'foam')
for k in range(4):                                                                            # the guard: four fins swept back over the hand
    a = 45 + 90 * k; box(b, 0, 2, 2, 3.6, 7.4, 1.4, 'silver', art='plate', rot=(-52, 0, a) if False else (0, 0, a), at=(0, 0, 2)); box(b, 0, 6.6, -1.4, 2.4, 2, 6.4, 'aqua', rot=(0, 0, a), at=(0, 0, 2)); box(b, 0, 7, -6, 1.2, 1.4, 4.6, 'foam', rot=(0, 0, a), at=(0, 0, 2))
for k, (w, z, l, mm) in enumerate(((6.6, 6, 7, 'aqua'), (7.2, 10, 1.8, 'silver'), (5.8, 15, 9, 'deep'), (4.9, 24, 10, 'aqua'), (5.5, 29, 1.6, 'silver'), (4, 34, 10, 'deep'), (3, 43, 9, 'aqua'), (2, 51, 8, 'silver'), (1.1, 57, 6, 'foam'))): box(b, 0, -w / 2, z, w, w, l, mm, rot=(0, 0, 45 * (k % 2)), art='flow' if mm in ('deep', 'aqua') else None)

# ================================================================ the other forms of Noelle
R['ink'] = ramp('020308 070B16 0E1526 1A2540 30406A 5A74A8'); R['coal'] = ramp('05070F 101829 1E2B47 34486E 5674A6 8AA8D4'); R['flame'] = ramp('0A2C9C 1660F0 3CA8FF 9CE4FF F0FEFF'); R['red'] = ramp('7A0610 C81420 FF3428 FF8A6A FFD8C8')
R['hide'] = ramp('07204E 0C3A84 1660B4 2C8CD8 5CC4F2 B0EEFF'); R['pearl'] = ramp('5C7CA8 94B4D8 C8E0F4 EAF6FF FFFFFF FFFFFF'); R['nacre'] = ramp('6E86B8 A6B8E0 D8DCF6 F6EEFC FFFFFF'); R['lock'] = ramp('34508A 5E80BA 94B4DE C4DCF4 E8F4FE FFFFFF'); R['trim'] = ramp('6A4A10 A87A1C E0B03C FFE088 FFF8D0'); R['body'] = ramp('1C5CA8 3C94D8 74C8F2 B4EAFF E8FCFF')

# ---------------------------------------------------------------- the scale mail: a coat of overlapping scales, a coif with a fish's crest, nothing of a dragon
def fall(b, y, rx, rz, n, l, w, mat, tilt, turn=0, tip=None):
    """a row of hanging scales round a body"""
    for k in range(n):
        a = 360 * (k + turn) / n; g = math.radians(a); x, z = math.sin(g) * rx, math.cos(g) * rz; box(b, x, y - l, z, w, l, .9, mat, rot=(-tilt, a, 0), at=(x, y, z), art='plate' if mat != 'foam' else None)
        if tip: box(b, x, y - l - .7, z, w * .6, 1.2, .9, tip, rot=(-tilt, a, 0), at=(x, y, z))
model('water_scales'); bd = bone('body', -1, 0, 0, 0); ar = bone('armR', bd, -5.9, 22.7, 0); al = bone('armL', bd, 5.9, 22.7, 0); lr = bone('legR', bd, -2.1, 12, 0); ll = bone('legL', bd, 2.1, 12, 0)
box(bd, 0, 12, 0, 9, 12.2, 5.2, 'hide', art='scales'); box(bd, 0, 11.6, 0, 9.5, 1.7, 5.7, 'silver', art='bands'); box(bd, 0, 11.3, 2.9, 2.8, 2.6, .9, 'glow', rot=(0, 0, 45))
fall(bd, 24, 3.8, 2.9, 8, 4.6, 3.6, 'silver', 24, .5); fall(bd, 21, 4.2, 2.6, 8, 4.2, 3.4, 'aqua', 14); fall(bd, 11.8, 4.2, 2.6, 8, 4.8, 3.5, 'aqua', 20, .5, 'foam'); fall(bd, 11.2, 4.0, 2.4, 8, 6.8, 3.4, 'deep', 9, 0, 'silver')
box(bd, 0, 27.8, -4.2, 9, 5, .9, 'hide', art='scales'); box(bd, 0, 32, 0, 9.2, .9, 9.2, 'hide', art='scales'); box(bd, 0, 30.6, 4.3, 9.4, 1.7, .9, 'silver')
for q in (1, -1):
    box(bd, q * 4.3, 24.2, -.6, .9, 8, 8, 'hide', art='scales'); box(bd, q * 4.8, 25, -2, .8, 5.6, 4.6, 'aqua', rot=(-24, q * 24, 0), at=(q * 4.6, 27, 0))
for k, (h, z) in enumerate(((3.6, 2.6), (5.4, 0), (6.2, -2.8), (4.6, -5.4))): box(bd, 0, 32.4 - .5 * k, z, 1.1, h, 3, ('aqua', 'aqua', 'deep', 'deep')[k], art='web', rot=(-22 - 14 * k, 0, 0), at=(0, 32.4 - .5 * k, z)); box(bd, 0, 32.4 - .5 * k + h, z, .9, 1.4, 2.2, 'foam', rot=(-22 - 14 * k, 0, 0), at=(0, 32.4 - .5 * k, z))
for q, b in ((-1, ar), (1, al)):
    X = q * 5.9; box(b, X, 12.6, 0, 4.9, 11, 4.9, 'hide', art='scales'); box(b, X, 12.2, 0, 5.5, 1.4, 5.5, 'silver'); fall_x = X
    for k, (y, w, a) in enumerate(((22.4, 6.6, 12), (20.2, 6, 20), (18, 5.5, 28))): box(b, X + q * .8, y, 0, w, 2.7, w, ('silver', 'aqua', 'deep')[k], art='plate', rot=(0, 0, q * a))
    for k in range(2): box(b, X + q * 2.8, 14.2 + 2.2 * k, -.4, .9, 4.6 - k, 2.6, ('silver', 'aqua')[k], rot=(-34, 0, -q * 24), at=(X + q * 2.4, 14.6 + 2 * k, 0))
for q, b in ((-1, lr), (1, ll)):
    X = q * 2.35; box(b, X, .6, 0, 4.9, 9, 4.9, 'hide', art='scales'); box(b, X, 0, .6, 5, 1.7, 6.2, 'silver'); box(b, X, 7, 2.5, 3.6, 3.4, 1, 'silver', art='plate')
    for k in range(2): box(b, X + q * 2.5, 3 + 3 * k, -1.4, .9, 3.4, 3.6, 'aqua', rot=(30, -q * 16, 0))

# ---------------------------------------------------------------- Undine, the spirit: half a player's size bigger than a doll, cloud of hair, fin ears, a fish tail of four joints
model('water_undine'); bd = bone('body', -1, 0, 0, 0); hd = bone('head', bd, 0, 12, 0); ar = bone('armR', bd, -4.4, 10.6, 0); al = bone('armL', bd, 4.4, 10.6, 0); t1 = bone('tail1', bd, 0, 0, 0); t2 = bone('tail2', t1, 0, -6, 0); t3 = bone('tail3', t2, 0, -12, 0); t4 = bone('tail4', t3, 0, -17, 0)
box(hd, 0, 12.4, 0, 8, 8, 8, 'body', art='sirenface'); box(hd, 0, 20, -.4, 9.4, 2.4, 9.6, 'lock', art='hairs'); box(hd, 0, 12.6, -4.6, 9.4, 8, 2, 'lock', art='hairs'); box(hd, 0, 18.8, 4.3, 8.8, 2.2, 1, 'lock', art='hairs')
for k, (x, y, z, w, h, d) in enumerate(((5.4, 15.6, -1.6, 3.4, 8.6, 7), (6.6, 9.4, -3.6, 4.6, 8, 6), (6.0, 3.0, -4.8, 5, 7.4, 5.2), (4.6, -2.4, -5.6, 4, 6, 4), (3, 10, -6.4, 6, 12, 4.4), (2.2, -1, -7.2, 5, 11, 3.8))):      # the hair stands off like a cloud and hangs long behind her
    for q in (1, -1): box(hd, q * x, y, z, w, h, d, ('lock', 'lock', 'lock', 'lock', 'sea', 'sea')[k], art='hairs', rot=(0, 0, -q * (4 + 3 * (k % 3))))
for q in (1, -1):
    for k, (l, up) in enumerate(((7, 40), (6, 14), (4.6, -10))): box(hd, q * 5.6, 15.6 - k, .6 - l / 2, .9, 2.2, l, ('aqua', 'sea', 'deep')[k], art='web', rot=(up, -q * 42, 0), at=(q * 5.2, 16.4 - k, 1.6))
box(bd, 0, 5.4, 0, 6.4, 6.6, 4, 'body'); box(bd, 0, 0, 0, 5.4, 5.8, 3.6, 'body'); box(bd, 0, 11, 0, 3, 1.8, 3, 'body'); box(bd, 0, 7.4, .5, 7, 3.6, 4.4, 'pearl', art='plate'); box(bd, 0, 10.2, 2.4, 1.6, 1.6, .8, 'glow', rot=(0, 0, 45))
for q, b in ((-1, ar), (1, al)): box(b, q * 4.7, 5, 0, 2.8, 6, 2.8, 'body'); box(b, q * 4.7, .4, 0, 2.6, 5, 2.6, 'body'); box(b, q * 4.7, 1.6, 0, 3.4, 1, 3.4, 'pearl'); box(b, q * 6.2, .6, -1, .8, 5, 3.6, 'aqua', art='web', rot=(-24, 0, -q * 18), at=(q * 5.8, 4.6, 0))
fall(bd, 1.4, 2.8, 2.0, 6, 3.4, 3.2, 'pearl', 26, .5)
for b, y, w, h, d, mm in ((t1, -6.4, 6.6, 6.8, 5, 'hide'), (t2, -12.4, 5.2, 6.8, 4.2, 'hide'), (t3, -17.4, 3.6, 5.6, 3.2, 'hide')): box(b, 0, y, 0, w, h, d, mm, art='scales')
for q in (1, -1): box(t1, q * 3.6, -5, -.6, .9, 5.4, 3.4, 'aqua', art='web', rot=(24, 0, q * 26), at=(q * 3.2, 0, 0))
for q in (1, -1):
    for k, (l, w, a) in enumerate(((11, 3.4, 58), (9, 3.2, 34), (6, 2.6, 12))): box(t4, q * .6, -17 - l, -.3 * k, w, l, .9, ('aqua', 'sea', 'pearl')[k], art='web', rot=(0, 0, q * a), at=(q * .6, -17, 0)); box(t4, q * .6, -17 - l - 1, -.3 * k, w * .6, 1.6, .9, 'foam', rot=(0, 0, q * a), at=(q * .6, -17, 0))

# ---------------------------------------------------------------- the mermaid's dress on a player: tail over both legs, shell top, fin ears, two long tails of hair
model('water_mermaid'); bd = bone('body', -1, 0, 0, 0); ar = bone('armR', bd, -5.9, 22.7, 0); al = bone('armL', bd, 5.9, 22.7, 0); tl = bone('tail', bd, 0, 12, 0); fl = bone('fluke', tl, 0, 1.4, -1); hr = [bone('hairR', bd, -5, 30, -2), bone('hairL', bd, 5, 30, -2)]; h2 = [bone('hairR2', hr[0], -7.6, 20, -3), bone('hairL2', hr[1], 7.6, 20, -3)]
for k, (y, w, d) in enumerate(((8.4, 9.8, 6.2), (4.6, 9.8, 7.0), (.8, 9.6, 7.6))): box(tl, 0, y, 0, w, 4.2, d, 'hide', art='scales'); box(tl, 0, y + 3.4, 0, w + .5, .9, d + .5, ('silver', 'aqua', 'aqua')[k])
fall(tl, 12.4, 4.2, 2.6, 8, 4, 3.6, 'nacre', 24, .5)
for q in (1, -1):
    box(tl, q * 4.6, 4.6, -.6, .9, 7.4, 4.4, 'aqua', art='web', rot=(26, 0, -q * 30), at=(q * 4.4, 11, 0)); box(tl, q * 4.6, 4, -2.4, .8, 1.6, 4, 'foam', rot=(26, 0, -q * 30), at=(q * 4.4, 11, 0))
    for k, (l, w, a) in enumerate(((17, 5, 66), (14.5, 5, 42), (10.5, 4.4, 17))):                       # the great fluke lies out behind her on the ground
        for j, (f0, f1, ww, mm) in enumerate(((0, .45, .72, 'deep'), (.45, .8, 1, 'aqua'), (.8, 1, .62, 'foam'))): box(fl, q * 1, 1, -1 - l * (f0 + f1) / 2, w * ww, .9, l * (f1 - f0) + .3, mm, art='web' if j < 2 else None, rot=(-7 - 5 * k, -q * a, 0), at=(q * 1, 1.4, -1))
    box(bd, q * 2.4, 17.6, 2.5, 4.5, 4.4, 2.2, 'nacre', art='plates', rot=(-6, q * 10, -q * 8)); box(bd, q * 2.4, 21.4, 2.6, 1.8, 1.4, 2, 'silver')
    for k, (l, up) in enumerate(((8.4, 46), (7.2, 20), (5.4, -6))): box(bd, q * (5 + .2 * k), 26.6 - k, .6 - l / 2, .9, 2.6, l, ('aqua', 'sea', 'deep')[k], art='web', rot=(up, -q * 40, 0), at=(q * 4.7, 27.6 - k, 1.4)); box(bd, q * (5 + .2 * k), 27.8 - k, .6 - l, 1.1, .9, l * .5, 'foam', rot=(up, -q * 40, 0), at=(q * 4.7, 27.6 - k, 1.4))
    j = 0 if q < 0 else 1; box(bd, q * 4.6, 29, -2, 3, 3.2, 3.2, 'nacre', art='plate')
    for k, (y, x, w, h) in enumerate(((25, 6.4, 4, 6.4), (19.6, 7.4, 5, 6.4))): box(hr[j], q * x, y, -2.6 - .6 * k, w, h, w * .8, 'lock', art='hairs', rot=(0, 0, q * 12))
    for k, (y, x, w, h) in enumerate(((13.6, 8.2, 4.8, 6.6), (8.2, 8.4, 3.6, 6), (4, 8.2, 2, 4.8))): box(h2[j], q * x, y, -3.4 - .4 * k, w, h, w * .8, 'lock' if k < 2 else 'sea', art='hairs', rot=(0, 0, q * (4 - 6 * k)))
box(bd, 0, 12, 0, 8.7, 12.2, 4.7, 'hide', art='scales')
for q, b in ((-1, ar), (1, al)): box(b, q * 5.9, 17.6, 0, 4.6, 6.6, 4.6, 'hide', art='scales')
box(bd, 0, 21.4, 0, 9, 2, 5, 'silver', art='bands'); box(bd, 0, 12, 0, 8.8, 1.5, 5.2, 'silver'); box(bd, 0, 11.2, 2.8, 2.4, 2.4, 1, 'glow', rot=(0, 0, 45)); box(bd, 0, 32, 0, 8.8, 1.2, 8.8, 'lock', art='hairs'); box(bd, 0, 24.4, -4.4, 8.8, 8, 1, 'lock', art='hairs'); box(bd, 0, 30.4, 4.3, 8.9, 2, .9, 'lock', art='hairs')
for k, a in enumerate((0, 32, -32, 62, -62)): box(bd, 0, 32.4, 4.2, 1.7, (5.4, 4.4, 4.4, 3, 3)[k], .9, 'nacre', art='plates', rot=(8, 0, a), at=(0, 31.6, 4.2))      # a scallop for a crown
for q, b in ((-1, ar), (1, al)): X = q * 5.9; box(b, X, 12.6, 0, 4.7, 1.2, 4.7, 'silver'); box(b, X, 16.4, 0, 4.8, 1.2, 4.8, 'aqua'); box(b, X + q * 2.5, 12.4, -1, .9, 6.4, 4.4, 'aqua', art='web', rot=(-28, 0, -q * 14), at=(X + q * 2.2, 17, 0)); box(b, X + q * .6, 21.4, 0, 5.4, 1.6, 5.4, 'nacre', art='plate')

model('water_trident'); b = bone('shaft', -1, 0, 0, 0)
box(b, 0, -1, 4, 2, 2, 44, 'silver', art='bands'); box(b, 0, -1.7, -19, 3.4, 3.4, 3.4, 'aqua'); box(b, 0, -1, -23, 2, 2, 5, 'foam'); box(b, 0, -1.8, 26, 3.6, 3.6, 5, 'deep', art='flow'); box(b, 0, -1.4, 30, 15, 2.8, 2.6, 'aqua', art='flow'); box(b, 0, -1.2, 37, 2.4, 2.4, 13, 'aqua'); box(b, 0, -.8, 46, 1.4, 1.6, 6, 'foam')
for q in (1, -1): box(b, q * 6.8, -1.2, 35.6, 2.2, 2.4, 11, 'aqua', rot=(0, q * 7, 0)); box(b, q * 7.8, -.8, 43, 1.3, 1.6, 6, 'foam', rot=(0, q * 7, 0)); box(b, q * 4.9, -.9, 38, 2.6, 1.6, 2, 'silver', rot=(0, -q * 34, 0)); box(b, q * 2.6, -1, 25, 1, 5.4, 6, 'aqua', art='web', rot=(0, q * 40, 0))
box(b, 0, 1.4, 30, 2.6, 1, 2.6, 'glow', rot=(0, 45, 0))

# ---------------------------------------------------------------- the two dragon forms. god: horned scale armour, the face looks out of the dragon's open mouth, a dragon's head round the right forearm. black: a closed mask, bull horns, claws, torn wings, veins of blue flame
def dragon(name, black):
    model(name); bd = bone('body', -1, 0, 0, 0); ar = bone('armR', bd, -5.9, 22.7, 0); al = bone('armL', bd, 5.9, 22.7, 0); lr = bone('legR', bd, -2.1, 12, 0); ll = bone('legL', bd, 2.1, 12, 0); T = [bone('tail1', bd, 0, 12.5, -2)]; T.append(bone('tail2', T[0], 0, 12.5, -9)); T.append(bone('tail3', T[1], 0, 12.5, -17)); T.append(bone('tail4', T[2], 0, 12.5, -25)); W = [bone('wingR', bd, -2.6, 20.5, -3), bone('wingL', bd, 2.6, 20.5, -3)]
    skin, dark, lit, plate, tip = ('ink', 'ink', 'coal', 'coal', 'flame') if black else ('hide', 'deep', 'aqua', 'silver', 'foam')
    box(bd, 0, 12, 0, 9, 6.4, 5.2, skin, art='scales'); box(bd, 0, 18, 0, 9.8, 5.8, 6, skin, art='scales'); box(bd, 0, 11.4, 0, 9.6, 1.8, 5.8, plate, art='bands'); box(bd, 0, 23.2, -.2, 8, 1.6, 5.6, plate)
    for q in (1, -1): box(bd, q * 2.5, 18, 3, 4.8, 5, 1.8, plate, art='plate', rot=(-10, q * 10, -q * 8))
    for k in range(3): box(bd, 0, 12.8 + 1.8 * k, 2.8, 6 - k, 1.4, .9, lit, art='plate')
    box(bd, 0, 19.2, 4, 2.4, 2.4, 1.1, 'flame' if black else 'glow', rot=(0, 0, 45))
    fall(bd, 12.4, 4.4, 2.7, 6, 6.4, 4.2, dark, 16, .5, tip)
    box(bd, 0, 32, -1, 9.4, 2, 9.4, skin, art='scales'); box(bd, 0, 24.4, -4.4, 9.2, 8.4, 1.4, skin, art='scales')
    for q in (1, -1): box(bd, q * 4.5, 24.4, -1.4, 1.2, 8.6, 6.2, skin, art='scales')
    if black:
        box(bd, 0, 24.2, 4.4, 9, 8.4, 1.2, skin, art='plate'); box(bd, 0, 24, 5.4, 5.6, 3, 2, lit, art='plate')
        for q in (1, -1):
            box(bd, q * 2.3, 28, 5, 2.8, 1.3, .8, 'red', rot=(0, 0, q * 16)); box(bd, q * 1.2, 23, 6, 1, 2.2, 1, 'pearl')
            for k, (l, w, a, up) in enumerate(((7, 3.6, 84, 0), (6, 2.7, 34, 12), (5, 1.7, -4, 20))): p = [(4.4, 31.2), (11, 31.8), (14.2, 36.6)][k]; box(bd, q * p[0], p[1], 0, w, l, w, (lit, lit, tip)[k], rot=(up, 0, -q * a), at=(q * p[0], p[1], .4 * k), art='bands' if k == 0 else None)
    else:
        box(bd, 0, 31.6, 5.4, 7.6, 2.8, 5.2, skin, art='scales'); box(bd, 0, 34, 5, 3, 1, 5.6, lit)      # the upper jaw stands out over her brow
        for q in (1, -1):
            box(bd, q * 3, 28.6, 7, 1.3, 3.2, 1.3, 'pearl'); box(bd, q * 3.6, 34, 3.2, 1.4, 1.6, 2.6, 'eye'); box(bd, q * 4.4, 23.8, 3.4, 1.4, 3, 4, lit, rot=(-16, 0, 0))
            for k, (l, w, a) in enumerate(((9, 3.8, -38), (8.4, 2.9, -56), (8, 1.8, -74))): p = [(3.6, 33, -2), (4.6, 39.6, -7.6), (5.4, 44, -14.4)][k]; box(bd, q * p[0], p[1], p[2], w, l, w, ('silver', 'silver', 'foam')[k], rot=(a, 0, -q * 9), at=(q * p[0], p[1], p[2]), art='bands' if k == 0 else None)
            for k, (l, up) in enumerate(((8, 34), (6.6, 6))): box(bd, q * 5, 27 - 2 * k, -l / 2 + .4, 1, 3, l, (lit, dark)[k], art='web', rot=(up, -q * 34, 0), at=(q * 4.8, 28 - 2 * k, 1))
    for k in range(4): box(bd, 0, 12.6 + 3.4 * k, -4, 1.2, 4.6 + (k == 2), 3, tip if black else lit, rot=(-52, 0, 0), at=(0, 13 + 3.4 * k, -2.8))
    for q, b in ((-1, ar), (1, al)):
        X = q * 5.9
        for k, (y, w, a) in enumerate(((21.8, 7.6, 10), (19.2, 6.8, 20), (16.9, 5.9, 28))): box(b, X + q * (1 + .2 * k), y, 0, w, 3, w, (plate, lit, dark)[k], art='plate' if k == 0 else 'scales' if k == 2 and not black else 'plate', rot=(0, 0, q * a))
        for k in range(2): box(b, X + q * 3.2, 23.4 - k, 1.6 - 3 * k, 1.7, 7 - 1.6 * k, 1.7, tip, rot=(-10 - 16 * k, 0, -q * 36), at=(X + q * 2.8, 23.4, 1.6 - 3 * k))
        if black or q > 0:
            box(b, X, 12.6, 0, 5.1, 5.4, 5.1, skin, art='scales'); box(b, X, 16.6, 0, 5.8, 1.2, 5.8, plate)
            for k in range(3): box(b, X + (k - 1) * 1.7, 8.6, 1.6, 1.2, 4.6, 1.3, tip if black else 'pearl', rot=(16, 0, 0), at=(X, 12.8, 1.4))
            box(b, X + q * 2.8, 12.8, -1.6, 1, 6.6, 3, lit, rot=(-26, 0, -q * 12), at=(X + q * 2.6, 13, 0))
        else:                                                                     # the cannon: a dragon's head whose neck is her forearm (it looks along the arm, down)
            box(b, X, 12.4, 0, 6.6, 6, 6.6, skin, art='scales'); box(b, X, 17.6, 0, 7.2, 1.4, 7.2, plate, art='bands'); box(b, X, 5, 2.4, 6, 8, 2.8, skin, art='scales'); box(b, X, 4.6, 3.6, 2.4, 7.6, 1.2, lit); box(b, X, 6.4, -2.6, 5.4, 6.8, 2.2, skin, art='scales', rot=(14, 0, 0), at=(X, 12.6, -2.6)); box(b, X, 9.8, 0, 4.4, 3, 3, 'glow')
            for g in (1, -1): box(b, X + g * 3.4, 10.6, 2, 1, 2.2, 2, 'eye'); box(b, X + g * 2.2, 4.4, 1, 1.2, 1.2, 2.4, 'pearl'); box(b, X + g * 2.2, 6.4, -1.4, 1.2, 1.2, 2.2, 'pearl'); box(b, X + g * 3.4, 13.4, 1.4, 1.4, 8, 1.6, 'silver', rot=(24, 0, -g * 22), at=(X + g * 3, 13.6, 1.6)); box(b, X + g * 3.8, 13, -1.4, .9, 6, 3.4, lit, art='web', rot=(-14, 0, -g * 34), at=(X + g * 3.2, 13, -1))
    for q, b in ((-1, lr), (1, ll)):
        X = q * 2.35; box(b, X, .6, 0, 5, 9.6, 5, skin, art='scales'); box(b, X, 6.8, 2.6, 4, 4, 1.4, plate, art='plate'); box(b, X, 0, .8, 5.2, 1.8, 6.4, plate)
        for k in range(3): box(b, X + 1.6 * (k - 1), 0, 4.6, 1.1, 1.2, 2.4, tip)
        box(b, X, 9.6, 3, 1.4, 4, 1.4, tip, rot=(-24, 0, 0))
    for k, (w, l) in enumerate(((5.4, 8), (4.4, 9), (3.4, 9), (2.4, 9))):
        z = (-2, -9, -17, -25)[k]; box(T[k], 0, 12.5 - w / 2, z - l / 2, w, w, l + 1, skin, art='scales'); box(T[k], 0, 12.5 + w / 2 - .4, z - l / 2, 1.1, 3.4 - .3 * k, 3.4, tip if black else lit, rot=(-40, 0, 0))
    if black:
        for k, (x, l) in enumerate(((0, 9), (3.2, 7), (-3.2, 7), (1.6, 5), (-1.6, 5))): box(T[3], x * .4, 12.2, -33 - l / 2, 1.2, 1.2, l, tip if k < 3 else lit, rot=(0, x * 9, 0), at=(0, 12.5, -33))
    else:
        for q in (1, -1):
            for k, (l, a) in enumerate(((13, 62), (10, 34))): box(T[3], 0, 12.2, -32 - l / 2, 4.6, .9, l, (dark, lit)[k], art='web', rot=(0, -q * a, 0), at=(0, 12.5, -32)); box(T[3], 0, 12.1, -32 - l, 2.8, 1.1, 3, 'foam', rot=(0, -q * a, 0), at=(0, 12.5, -32))
    for q, b in ((-1, W[0]), (1, W[1])):                                           # wings: an arm, a wrist with a claw, three fingers, skin between them (black: only rags of it)
        o = (q * 2.6, 20.5, -3); g = math.radians(48); wr = (q * (2.6 + 17 * math.sin(g)), 20.5 + 17 * math.cos(g), -4.4); box(b, *o, 2.8, 17.6, 2.8, plate, rot=(-5, 0, -q * 48), at=o); box(b, wr[0], wr[1] - .6, wr[2], 3.4, 3.4, 3.4, lit); box(b, *wr, 1.6, 5, 1.6, tip, rot=(12, 0, -q * 8), at=wr)
        for k, (a, l) in enumerate(((72, 27), (108, 25), (142, 21))):
            box(b, *wr, 1.7, l * .62, 1.7, dark, rot=(-6, 0, -q * a), at=wr); e = math.radians(a); box(b, wr[0] + q * math.sin(e) * l * .60, wr[1] + math.cos(e) * l * .60, wr[2] - .8, 1.2, l * .42, 1.2, tip, rot=(-6, 0, -q * (a + 5)), at=(wr[0] + q * math.sin(e) * l * .60, wr[1] + math.cos(e) * l * .60, wr[2] - .8))
        for k, (a, l, w) in enumerate(((82, 22, 8), (97, 22, 8), (118, 21, 8), (133, 18.5, 8), (156, 17, 9), (176, 15, 8))):
            if black: l *= (.95, .45, .8, .35, .9, .55)[k]; w *= (.62, .9, .5, .8, .55, .7)[k]
            at = (wr[0], wr[1], wr[2] + .2 + .25 * (k % 2)); box(b, *at, w * .62, l * .55, .7, dark, art='web', rot=(-6, 0, -q * a), at=at); e = math.radians(a); at2 = (at[0] + q * math.sin(e) * l * .5, at[1] + math.cos(e) * l * .5, at[2] - 1); box(b, *at2, w, l * .5, .7, dark if black else 'hide', art='web', rot=(-6, 0, -q * a), at=at2)
            if black and k % 2 == 0: box(b, at[0], at[1], at[2] + .1, .9, l * .9, 1.1, 'flame', rot=(-6, 0, -q * a), at=at)
    if black:                                                                     # blue fire runs in the cracks
        for x, y, z, w, h, rz in ((-2.6, 13, 2.75, .8, 5, 24), (2.4, 14, 2.75, .8, 4.6, -30), (-1.6, 18.4, 4.1, .8, 4.6, 34), (3.2, 18.2, 3.9, .8, 4.6, -16), (0, 26.6, 5.1, .7, 5, 4), (-3.4, 29.6, 5.1, .7, 3, 40), (3.4, 29.6, 5.1, .7, 3, -40)): box(bd, x, y, z, w, h, .7, 'flame', rot=(0, 0, rz))
        for q, b in ((-1, ar), (1, al)): box(b, q * 8.6, 12.8, 0, .7, 5, .9, 'flame', rot=(20, 0, 0)); box(b, q * 5.9, 13, 2.7, .8, 4.8, .7, 'flame', rot=(0, 0, 18))
        for q, b in ((-1, lr), (1, ll)): box(b, q * 2.4, 2, 2.6, .8, 4.8, .7, 'flame', rot=(0, 0, -q * 22)); box(b, q * 4.95, 3, 0, .7, 5, .8, 'flame', rot=(-24, 0, 0))
dragon('water_god', False); dragon('water_black', True)

# ---------------------------------------------------------------- the end of the sea god's tail: a huge forked fluke (the tail comes in along +z, the fluke lies flat)
model('water_fluke'); b = bone('fluke', -1, 0, 0, 0)
box(b, 0, -4, -3, 9, 8, 12, 'deep', art='flow'); box(b, 0, -2.6, 7, 6, 5.2, 12, 'deep', art='flow'); box(b, 0, 2.4, 3, 2, 3, 18, 'aqua', rot=(8, 0, 0))
for q in (1, -1):
    for k, (l, w, a) in enumerate(((34, 11, 68), (29, 10, 48), (21, 9, 27), (12, 7, 9))):
        for j, (f0, f1, ww, mm) in enumerate(((0, .4, .78, 'deep'), (.4, .76, 1, 'aqua'), (.76, 1, .6, 'foam'))): box(b, 0, -.9 + .25 * k, 8 + l * (f0 + f1) / 2, w * ww, 1.8 - .4 * j, l * (f1 - f0) + .4, mm, art='web' if j < 2 else None, rot=(0, q * a, q * 4), at=(q * 2, 0, 8))
    box(b, q * 5.4, -.6, -4, 1.4, 1.4, 10, 'aqua', art='web', rot=(0, -q * 28, 0))
# one plate of the scale mail while it still flies: hangs from its root, front +z
model('water_scale'); b = bone('plate', -1, 0, 0, 0); box(b, 0, -3, 0, 8, 3, 1.2, 'deep'); box(b, 0, -9, .3, 11, 6.4, 1.4, 'hide', art='web'); box(b, 0, -12.4, .3, 7.6, 3.6, 1.4, 'aqua'); box(b, 0, -14.8, .3, 4, 2.6, 1.4, 'foam'); box(b, 0, -11, 1.1, 1.4, 10, .8, 'aqua')
# the Valkyrie blessed by the spirit: the same armour in white, blue and gold
back = dict(deep='pearl', aqua='sea', foam='pearl', silver='trim', maw='sea', glow='glow', eye='eye'); joint = {}
for i, q in enumerate(list(B)):
    if q[0] == 'water_valkyrie': joint[i] = len(B); B.append(('water_saint', q[1], joint.get(q[2], -1), q[3]))
for f in [f for f in F if f['model'] == 'water_valkyrie']: F.append({**f, 'model': 'water_saint', 'bone': joint[f['bone']], 'mat': back[f['mat']], 'id': len(F) + 5000})
# what nobody sees is left out: the thin edges of skins and fins, the inner side of hanging scales
NEW = ('water_scales', 'water_undine', 'water_mermaid', 'water_god', 'water_black')
def thin(f): return f['model'] in NEW and f['box'] and ((f['art'] == 'web' and min(f['box'][1]) < .52 and min(f['size']) <= 2) or (f['side'] in ('back', 'top') and f['box'][1][2] < .46 and f['art'] == 'plate' and f['rot'][0] < 0 and f['rot'][2] == 0))
F[:] = [f for f in F if not thin(f)]
# the left and the right half of a new model share their pixels: that keeps everything on one sheet
twin = {}
for f in F:
    if f['model'] in ('water_scales', 'water_undine', 'water_mermaid', 'water_trident', 'water_god', 'water_black', 'water_fluke', 'water_saint', 'water_scale') and f['art'] != 'sirenface':
        k = (f['model'], {'left': 'right'}.get(f['side'], f['side']), f['mat'], f['art'], f['size'], round(f['y0'], 1), round(abs(f['x0']), 1), tuple(round(abs(r)) for r in f['rot'])); f['id'] = twin.setdefault(k, f['id'])
finish(sys.argv[1], 'magic_kit_draft', 1024)
# the sheet is kept 1024 x 512: only its upper half is used, so v counts double
import glob
for f in glob.glob(sys.argv[1] + '/water_*.txt'):
    rows = []
    for l in open(f):
        w = l.split()
        if w and w[0] == 'q':
            for k in range(4): w[6 + 5 * k] = '%.5f' % (float(w[6 + 5 * k]) * 2)
        rows.append(' '.join(w))
    open(f, 'w').write('\n'.join(rows) + '\n')
from PIL import Image
Image.open(sys.argv[1] + '/magic_kit_draft.png').crop((0, 0, 1024, 512)).save(sys.argv[1] + '/magic_kit_draft.png')
