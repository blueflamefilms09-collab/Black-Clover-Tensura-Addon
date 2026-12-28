import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['fur'] = ramp('8A1604 C02E06 E8580A FF8414 FFAC24 FFD658')      # flame lion body
R['hair'] = ramp('A01C04 DC3C06 FF6E0C FFA01C FFCE3C FFF29A')     # its mane
R['skin'] = ramp('B44806 E67A10 FFAC2A FFD260 FFEEB0 FFFBE4')     # muzzle, belly
R['mud'] = ramp('2E0404 5A0806 8E0E08 C41E0A EE3E0E FF7A1C')      # crimson, brush-painted
R['pelt'] = ramp('4E0604 8A0E06 C8220A F2500E FF9420 FFD24A')     # crimson mane with gold ends
R['gold'] = ramp('5A2604 9A5408 DA9012 FFC22C FFE466 FFF8C0')
R['rock'] = ramp('120A0C 1E1012 2E181A 442224 5E302C')
R['light'] = ramp('F0520C FF8414 FFB424 FFDC54 FFF4B0')
R['eye'] = ramp('FFE88A FFF8D0 FFFFFF FFFFFF')
R['fang'] = ramp('C89A60 F0D8A0 FFF4D8 FFFFFF')
R['scale'] = ramp('2A0304 520808 82100A B4200C E24410 FF7E1E')    # salamander
R['belly'] = ramp('8A3004 C25A0A EE8A18 FFB832 FFE27A')
R['pane'] = ramp('5A0410 9A0C1C E0243A FF7A70 FFD0C0')

def lion(name, body, mane, king):
    model(name)
    b = bone('body', -1, 0, 13, 0)
    box(b, 0, 10, -5, 10, 10, 13, body, art='flow')              # hips
    box(b, 0, 9, 5, 13, 13, 10, body)                             # chest
    box(b, 0, 8.4, 3, 8, 2, 14, 'skin')                           # belly
    for i, z in enumerate((-9, -4.5, 0)): lock(b, 0, 19.4, z, 0, 6 - i * .3, 3, 3, mane, lean=-55, curl=0, n=2)   # flames along the back
    h = bone('head', b, 0, 17, 9)
    box(h, 0, 13.5, 15, 10, 10, 8, body)
    box(h, 0, 15, 20.5, 7, 4.5, 4, 'skin')                        # muzzle
    box(h, 0, 18.6, 22.2, 3, 1.6, 1.4, 'scale')                   # nose
    box(h, 0, 21.6, 19.2, 11, 2, 2, body, rot=(0, 0, 0))          # brow
    for s in (-1, 1):
        box(h, s * 3, 20, 19.3, 2.6, 1.6, 1, 'eye')
        box(h, s * 5.2, 23, 13, 3, 3.5, 2, mane)                  # ears
        box(h, s * 2.2, 13.4, 21.4, 1.2, 2, 1.2, 'fang')
    # the mane: a collar of tongues swept back
    box(h, 0, 11.5, 11.5, 15, 15, 5, mane)
    n = 13
    for i in range(n):
        a = 2 * math.pi * i / n + .12
        x, y = math.sin(a) * 7.0, 19 + math.cos(a) * 7.0
        low = math.cos(a) < -.6
        ln = (8 if low else 11 + (i * 5 % 4)) * (1.18 if king else 1)
        lock(h, x, y, 12.6, -math.degrees(a), ln, 5, 4, mane, lean=-34 - (i % 3) * 8, curl=0, n=2)
    for i in range(7):                                            # inner ring, shorter and brighter
        a = 2 * math.pi * (i + .5) / 7
        lock(h, math.sin(a) * 6, 19 + math.cos(a) * 6, 14, -math.degrees(a), 7, 4, 3, 'hair', lean=-48, curl=0, n=1)
    j = bone('jaw', h, 0, 15, 15)
    box(j, 0, 11.6, 19.2, 6, 2.2, 7, 'skin')
    box(j, 0, 13.6, 18.6, 3.4, .5, 5, 'pane')                     # tongue
    for s in (-1, 1): box(j, s * 2.2, 13.6, 22, 1.1, 1.8, 1.1, 'fang')
    box(j, 0, 7.6, 17.5, 4, 4.4, 3, mane)                         # beard
    for nm, x, z in (('fl', 4.6, 6.5), ('fr', -4.6, 6.5), ('bl', 4.2, -8), ('br', -4.2, -8)):
        g = bone(nm, b, x, 12, z)
        box(g, x, 6, z, 4.6, 8, 5.4, body)
        box(g, x, 2.4, z + .2, 3.8, 4.4, 4.4, body, art='flow')
        box(g, x, 0, z + 1.2, 5.4, 2.8, 6.6, 'skin')
        for c in (-1.7, 0, 1.7): box(g, x + c, 0, z + 4.9, 1, 1.2, 1.2, 'fang')
    t = bone('tail', b, 0, 17, -11)
    box(t, 0, 16, -15, 2.8, 2.8, 9, body, rot=(22, 0, 0), at=(0, 17, -11))
    u = bone('tip', t, 0, 20.4, -19)
    box(u, 0, 19.2, -22, 2.4, 2.4, 7, body, rot=(48, 0, 0), at=(0, 20.4, -19))
    for a, ln in ((0, 10), (50, 7), (-50, 7)): lock(u, 0, 25, -23.4, a, ln, 4.4, 4.4, mane, lean=-38, curl=0, n=2)
    if king:                                                     # the crown
        box(h, 0, 23.5, 15.5, 8.6, 2.2, 8.6, 'gold', art='plate')
        for x, z, tall in ((0, 19.2, 6), (-3.6, 19.2, 4), (3.6, 19.2, 4), (-3.6, 11.8, 4.5), (3.6, 11.8, 4.5), (-3.8, 15.5, 4), (3.8, 15.5, 4)):
            box(h, x, 25.7, z, 1.8, tall, 1.6, 'gold'); box(h, x, 25.7 + tall, z, 1, 1.4, 1, 'eye')
        box(h, 0, 23.7, 19.9, 2, 1.8, .6, 'pane')

lion('fire_lion', 'fur', 'hair', False)
lion('fire_king', 'mud', 'pelt', True)

# ---------------- the phoenix (middle at 0,0,0, flies along +z): crimson at the root, orange, gold at the ends
model('fire_phoenix')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -4.5, 1, 9, 9, 13, 'mud', art='flow')
box(b, 0, -3.5, -7, 6, 6, 5, 'mud')
box(b, 0, -5.4, 3, 6, 2, 9, 'skin')
h = bone('head', b, 0, 2, 7)
box(h, 0, 0, 9.5, 5, 5, 7, 'fur', rot=(-34, 0, 0), at=(0, 1, 7))
box(h, 0, 5, 13.5, 6.4, 6, 7, 'hair')
box(h, 0, 6.4, 19, 3, 2.6, 5, 'gold'); box(h, 0, 5.2, 20.5, 2, 1.8, 2.4, 'gold')
for s in (-1, 1): box(h, s * 3.3, 8, 15, .6, 1.8, 2, 'eye')
for a, ln, m in ((0, 14, 'hair'), (26, 11, 'fur'), (-26, 11, 'fur')): lock(h, 0, 10.5, 12, a, ln, 3, 3, m, lean=-64, curl=0, n=2)
for s, nm in ((1, 'L'), (-1, 'R')):
    w = bone('wing' + nm, b, s * 4.5, 1, 2)
    box(w, s * 11.5, -.6, 3.6, 14, 3.6, 5.4, 'mud')
    box(w, s * 11.5, .6, -.2, 14, 1.8, 4, 'fur', art='flow')
    for i in range(4):
        x = s * (6.2 + i * 3.6); box(w, x, -.2 - (i % 2) * .5, -6 - i * .7, 3.7, 1.6, 10 + i * 1.4, 'fur' if i % 2 else 'hair', art='flow')
    o = bone('tip' + nm, w, s * 18.5, 1, 2)
    box(o, s * 22.5, -.4, 3.8, 10, 3, 4, 'fur')
    for i in range(6):
        x0 = s * (19.5 + i * 2.4); ln = 15 + i * 2.8; yaw = -s * (3 + i * 12)
        box(o, x0, -.2 + (i % 2) * .7, 2.8 - ln / 2, 3.4, 1.2, ln, 'fur' if i % 2 else 'mud', rot=(0, yaw, 0), at=(x0, 0, 2.8), art='flow')
        a = math.radians(yaw); e = ln + 2
        box(o, x0 - math.sin(a) * e, -.1 + (i % 2) * .7, 2.8 - math.cos(a) * e, 2.6, 1, 6, 'hair', rot=(0, yaw, 0), art='flow')
t0 = bone('tail1', b, 0, -1, -9)
for x, ry, m in ((0, 0, 'fur'), (2.8, -14, 'mud'), (-2.8, 14, 'mud')): box(t0, x, -1.6, -15.5, 3.2, 1.6, 14, m, rot=(0, ry, 0), at=(x, -1.6, -9), art='flow')
t1 = bone('tail2', t0, 0, -1, -21)
for x, ry, ln in ((0, 0, 18), (6, -19, 14), (-6, 19, 14)):
    box(t1, x, -1.5, -21 - ln / 2, 2.6, 1.2, ln, 'fur', rot=(0, ry, 0), at=(x, -1.5, -21), art='flow')
    a = math.radians(ry); box(t1, x - math.sin(a) * (ln + 1), -2, -21 - math.cos(a) * (ln + 1), 5.4, 2.2, 5.4, 'hair', rot=(0, ry + 45, 0))
    box(t1, x - math.sin(a) * (ln + 1), -2.2, -21 - math.cos(a) * (ln + 1), 2.4, 2.8, 2.4, 'light', rot=(0, ry + 45, 0))

# ---------------- Leo Palma: the paw, palm down, fingers toward +z, thumb behind; middle of the palm at 0,0,0
model('fire_paw')
p = bone('palm', -1, 0, 0, 0)
box(p, 0, -3, 0, 20, 7, 14, 'mud', art='flow')
box(p, 0, 3.6, 0, 14, 2, 10, 'fur')
box(p, 0, -4.6, -1.5, 13, 1.8, 7.5, 'light')                      # the big pad: a heart with three lobes behind
for x, w, h in ((-4.6, 5, 3.6), (0, 5, 4.6), (4.6, 5, 3.6)): box(p, x, -4.6, -5.2 - h / 2 + 1, w, 1.8, h, 'light')
w = bone('wrist', p, 0, 3, -2)
box(w, 0, 5, -2, 10, 6, 8, 'fur')
box(w, 0, 10, -3, 12, 4, 10, 'hair')
for a, ln in ((0, 10), (42, 8), (-42, 8), (80, 7), (-80, 7)): lock(w, math.sin(math.radians(a)) * 4, 13, -3, -a, ln, 4.4, 4.4, 'hair', lean=-18, curl=0, n=2)
for i, x in enumerate((-7.8, -2.6, 2.6, 7.8)):
    z = 0 if i in (1, 2) else -2.2
    f = bone('toe%d' % i, p, x, 1, 7 + z)
    box(f, x, -2, 10 + z, 5, 6, 6.4, 'fur')                       # a fat round toe
    box(f, x, 2.6, 9.6 + z, 3.6, 1.4, 4, 'hair')
    box(f, x, -5.4, 10.4 + z, 3.8, 1.4, 4.4, 'light')             # its bean
    e = bone('end%d' % i, f, x, .6, 13 + z)
    box(e, x, -1.6, 14.8 + z, 4.2, 4.8, 3.8, 'mud')
    box(e, x, -1.4, 18 + z, 2.2, 3, 3.4, 'fang'); box(e, x, -3.6, 20 + z, 1.5, 3.4, 2.4, 'fang')
f = bone('thumb', p, 0, 1, -6)
box(f, 0, -2.2, -10.2, 5.6, 5.4, 8.8, 'fur'); box(f, 0, 2.8, -9.6, 4, 1.4, 5.4, 'hair')
e = bone('thumbend', f, 0, .6, -14.6)
box(e, 0, -1.8, -17.8, 4.8, 4.6, 6.4, 'mud')
box(e, 0, -1.4, -22.8, 3.2, 3.8, 4.4, 'fang'); box(e, 0, -4, -25.4, 2, 4, 3, 'fang')

# ---------------- Calidos Brachium: an arm of fire, front +z, wrist at 0,0,0
model('fire_arm')
a0 = bone('arm', -1, 0, 0, -6)
box(a0, 0, -4, -21, 7, 8, 13, 'mud')
box(a0, 0, -5.2, -8.5, 9.6, 10.4, 13, 'mud')
box(a0, 0, -5.8, -3.4, 10.8, 11.6, 3, 'gold', art='plate')       # a bracer of gold
for x, y, z, ww, hh, dd in ((4.9, 1.2, -11, .5, 1.4, 9), (4.9, -2.6, -7, .5, 1.4, 5), (-4.9, -1, -10, .5, 1.6, 10), (1.4, 5.1, -11, 1.6, .5, 9), (-2.4, 5.1, -7, 1.4, .5, 5), (3.6, 1, -20, .5, 1.2, 8), (-3.6, -2, -19, .5, 1.2, 8), (0, 3.9, -21, 1.4, .5, 9)):
    box(a0, x, y, z, ww, hh, dd, 'light')
h = bone('fist', a0, 0, 0, -1)
box(h, 0, -6.5, 3, 15, 12, 8, 'mud')
for i, x in enumerate((-5.6, -1.9, 1.8, 5.5)):
    box(h, x, -.4, 9, 3.2, 7, 4.6, 'fur')                          # a finger: knuckle, then folded down
    box(h, x, -6.6, 8.2, 3.2, 6, 3.4, 'mud')
    box(h, x, 1.4, 11.5, 2.4, 3.2, .8, 'light')
    box(h, x, -5.4, 10.1, 2.4, 2.6, .8, 'hair')
box(h, -5, -8.4, 7, 9, 3.6, 4.4, 'fur', rot=(0, 0, 0))              # the thumb across them
box(h, 0, 5.6, 2, 11, .6, 1.4, 'light'); box(h, 7.6, -2, 2, .5, 1.4, 6, 'light'); box(h, -7.6, -2, 2, .5, 1.4, 6, 'light')

# ---------------- Salamander: head and a bit of neck, front +z, the throat at 0,0,0
model('fire_salamander')
nk = bone('neck', -1, 0, -2, -6)
box(nk, 0, -8.6, -12, 6.8, 6.8, 10, 'scale', rot=(-28, 0, 0), art='scales')
box(nk, 0, -14, -18, 5.4, 5.4, 10, 'scale', rot=(-46, 0, 0), art='scales')
box(nk, 0, -5.4, -6, 9.4, 9.4, 9, 'scale', art='scales')
h = bone('head', nk, 0, 0, -3)
box(h, 0, -1.6, 2, 13, 8, 10, 'scale', art='scales')              # skull
box(h, 0, -1.2, 11.5, 9, 4.6, 11, 'scale', art='scales')          # snout
box(h, 0, -.8, 19, 6.4, 3.8, 5, 'scale', art='scales')
box(h, 0, 3.4, 10, 3, 1.6, 11, 'mud')
for s in (-1, 1):
    box(h, s * 2, 3, 20, 1.6, 1.4, 2, 'gold'); box(h, s * 1.6, -3.2, 20.6, 1.1, 2.4, 1.1, 'fang'); box(h, s * 7.1, 2.4, 5.6, .5, 2.4, 1, 'rock')
for s in (-1, 1):
    box(h, s * 6.6, 2.2, 5, .7, 2.6, 4, 'eye'); box(h, s * 5.6, 4.8, 4.6, 3.4, 2.2, 7, 'mud')   # eye and brow
    box(h, s * 3, 3.2, 15, 2, 1.8, 2, 'mud')
    box(h, s * 4.6, 5, -4, 3.2, 3.2, 9, 'gold', rot=(24, -s * 10, 0), at=(s * 4.6, 5, 0)); box(h, s * 6, 9.2, -11, 2, 2, 8, 'gold', rot=(32, -s * 14, 0), at=(s * 6, 9.2, -8))
    box(h, s * 8.4, -.5, -1, 5, 6, .8, 'hair', rot=(0, s * 38, 0)); box(h, s * 9.6, 2, -4, 5, 5, .8, 'hair', rot=(0, s * 48, 0))  # frills of fire
    for z in (7.5, 10.8, 14): box(h, s * 3.8, -3, z, 1.2, 2.2, 1.2, 'fang')
    box(h, s * 2, -3.6, 15.6, 1.2, 2.6, 1.2, 'fang')
for i, z in enumerate((2, -3, -8)): lock(nk, 0, 5.6 - i * 2, z, 0, 8 - i, 3, 3.4, 'hair', lean=-58, curl=0, n=2)
j = bone('jaw', h, 0, -2, -1)
box(j, 0, -5.4, 10, 8.4, 2.8, 20, 'belly', art='plates')
box(j, 0, -2.8, 7.4, 5, .6, 11, 'light')                          # the glow in its throat
for s in (-1, 1):
    for z in (8.5, 12, 15): box(j, s * 3.6, -2.8, z, 1, 1.8, 1, 'fang')

# ---------------- Calderos: a cauldron mouth of broken black stone, glowing in its cracks; radius 16
model('fire_cauldron')
c = bone('rim', -1, 0, 0, 0)
n = 11
for i in range(n):
    a = 360 * i / n; h = (6.5, 4.5, 8, 5)[i % 4]; rr = math.radians(a)
    box(c, math.sin(rr) * 14.5, 0, math.cos(rr) * 14.5, 8.4, h, 5.4, 'rock', rot=(12 + i % 3 * 4, a, (i % 3 - 1) * 7), art='chip')
    box(c, math.sin(rr) * 11.6, 0, math.cos(rr) * 11.6, 5.6, 1.4 + (i % 2), 3, 'light', rot=(0, a, 0))
    am = math.radians(a + 180 / n); box(c, math.sin(am) * 14.6, 0, math.cos(am) * 14.6, 1.3, 3.2, 4, 'light', rot=(0, a + 180 / n, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)
