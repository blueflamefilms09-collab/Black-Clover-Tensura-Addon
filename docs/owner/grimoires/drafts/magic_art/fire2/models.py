# Blocky flame figures for the second half of Fire Magic: a running lion, a great lion head, a blazing fist and a bat of flame. Run: python models.py out
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(c): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)
R['fur'] = ramp('5A0A02 8E1602 C4310A EE5E0C FF9418 FFC63C')      # hide of flame: strands of fire
R['pelt'] = ramp('A41E04 E0480A FF8412 FFB82C FFE266 FFF6C0')     # the bright tips of the mane
R['hair'] = ramp('2C0402 540802 861404 B82A08 E44E0C FF7A14')     # the deep red of the mane
R['mud'] = ramp('36060A 68100A A2200A D84408 FF7A10 FFB830 FFE878')  # molten: the fist and the bat
R['rock'] = ramp('140404 260806 3E0E08 5C160A 82240C')            # charred claws and seams

def lionbits(b, hx, hy, hz, s=1.0):
    """muzzle, eyes, ears on a head box standing at hy"""
    box(b, hx, hy + 1 * s, hz + 6.6 * s, 7 * s, 4.4 * s, 4.4 * s, 'pelt')
    box(b, hx, hy + 4.4 * s, hz + 8.9 * s, 3 * s, 2 * s, 1.2 * s, 'rock')
    for q in (-1, 1):
        box(b, hx + q * 2.9 * s, hy + 6.2 * s, hz + 5.1 * s, 2.6 * s, 1.8 * s, .9 * s, 'light')
        box(b, hx + q * 2.9 * s, hy + 8 * s, hz + 5.2 * s, 3.4 * s, 1.1 * s, 1.2 * s, 'hair', rot=(0, 0, q * 16))
        box(b, hx + q * 4.6 * s, hy + 9.4 * s, hz + 1 * s, 2.8 * s, 3.4 * s, 2 * s, 'fur', rot=(0, 0, -q * 18))
        box(b, hx + q * 2.4 * s, hy - .6 * s, hz + 7.6 * s, 1 * s, 1.8 * s, 1 * s, 'fang')

# ---------------- the running lion: 0 body, 1 head, 2 jaw, 3 4 forelegs, 5 6 hind legs, 7 tail
model('fire2_lion')
body = bone('body', -1, 0, 12, 0)
head = bone('head', body, 0, 17, 8)
jaw = bone('jaw', head, 0, 15, 11)
fl = bone('frontL', body, 4, 13, 6); fr = bone('frontR', body, -4, 13, 6)
bl = bone('backL', body, 4, 13, -9); br = bone('backR', body, -4, 13, -9)
tail = bone('tail', body, 0, 17, -12)
box(body, 0, 9.5, 3, 11, 11, 10, 'fur'); box(body, 0, 10.5, -6, 9, 8.6, 11, 'fur')
box(head, 0, 14, 12, 10, 10, 8, 'fur'); lionbits(head, 0, 14, 12)
box(jaw, 0, 12.6, 16.6, 5.6, 1.8, 5, 'fur')
# the mane: a collar and flames that stream back from it
box(head, 0, 11.6, 8.6, 14.5, 15, 4.6, 'hair', art=None)
for x, y, a, l, w in ((-6, 22, 62, 9, 4), (6, 22, -62, 9, 4), (-7, 17, 92, 9, 4.4), (7, 17, -92, 9, 4.4), (-6, 12, 124, 7, 4), (6, 12, -124, 7, 4), (-3, 25.4, 24, 8, 3.6), (3, 25.4, -24, 8, 3.6), (0, 26, 0, 10, 4.2)):
    lock(head, x, y, 8, a, l, w, 3.4, 'pelt', lean=-58, curl=12 if a > 0 else -12, n=3)
for b, x, z, f in ((fl, 4.4, 6, 1), (fr, -4.4, 6, 1), (bl, 4.2, -9, 0), (br, -4.2, -9, 0)):
    box(b, x, 6, z, 4.2 if f else 4.6, 8.5, 4.6 if f else 6, 'fur'); box(b, x, 1.6, z + (.4 if f else -1), 3.4, 5.4, 3.6, 'fur'); box(b, x, 0, z + (1.4 if f else 0), 4.4, 2.2, 5.6, 'pelt')
    box(b, x, 0, z + (4.6 if f else 3.2), 3.6, 1.2, 1.4, 'rock')
box(tail, 0, 16, -15, 2.4, 2.4, 7, 'fur', rot=(28, 0, 0), at=(0, 17, -12)); box(tail, 0, 16, -20.6, 2.2, 2.2, 5, 'fur', rot=(12, 0, 0), at=(0, 17, -12))
lock(tail, 0, 18.4, -22.6, 0, 8, 4.4, 4.4, 'pelt', lean=-66, curl=14, n=3)

# ---------------- the great lion head of Hellfire Incarnate: 0 head, 1 jaw, 2 mane
model('fire2_lionhead')
h = bone('head', -1, 0, 0, 0)
jw = bone('jaw', h, 0, 1.5, 2)
mn = bone('mane', h, 0, 7, -2)
box(h, 0, 2, 0, 12, 11, 9, 'fur'); lionbits(h, 0, 3, .1)
box(h, 0, 12.6, 3.6, 9, 2, 2.6, 'fur')
box(jw, 0, -1.8, 5.2, 7, 2.4, 6.4, 'fur')
for q in (-1, 1):
    box(jw, q * 2.4, .4, 7.8, 1, 1.8, 1, 'fang')
    box(h, q * 6.2, 2.4, 2.4, 2.6, 5, 4, 'pelt', rot=(0, 0, q * 12))
box(mn, 0, -.6, -3.4, 15.5, 16, 4, 'hair')
for k in range(18):                                   # the outer flames of the mane, swept back
    a = -180 + (k + .5) * 20; c, s = math.cos(math.radians(a + 90)), math.sin(math.radians(a + 90))
    long = 9 if k % 2 == 0 else 6.4
    if s < -.82: long *= .7
    lock(mn, c * 7.6, 7.4 + s * 8, -3, a, long, 3.8 if k % 2 == 0 else 3.2, 2.6, 'pelt' if k % 2 == 0 else 'fur', lean=-34, curl=12 if a > 0 else -12, n=3)
for k in range(9):                                    # and a second row behind them
    a = -160 + k * 40; c, s = math.cos(math.radians(a + 90)), math.sin(math.radians(a + 90))
    lock(mn, c * 5, 7 + s * 5.4, -5.6, a, 9, 3.8, 2.6, 'fur' if k % 2 else 'pelt', lean=-56, curl=10 if a > 0 else -10, n=3)

# ---------------- the blazing arm: punches toward +z, its knuckles at z = 12
model('fire2_fist')
a = bone('arm', -1, 0, 0, 0)
box(a, 0, -4.5, 3, 11, 10, 8, 'mud', art='chip')                       # the hand
for k in range(4):
    x = -4.1 + k * 2.75
    box(a, x, 1.2, 8.6, 2.5, 4.6, 4.6, 'mud', art='knuckle'); box(a, x, -3.6, 8.2, 2.5, 4.8, 3.4, 'mud', art='finger')
box(a, -6.4, -3.6, 4.6, 3, 4.2, 7, 'mud', art='finger', rot=(0, 16, 0))
box(a, 0, -3.4, -4, 8, 8, 6, 'mud'); box(a, 0, -4, -10, 9.6, 9.6, 6, 'fur'); box(a, 0, -3, -15, 7.4, 7.6, 4, 'hair')
for x, y, ang, l in ((-4.6, 4, 38, 8), (4.6, 4, -38, 8), (0, 5.4, 0, 9), (-5, -1, 92, 6), (5, -1, -92, 6)):
    lock(a, x, y, -8, ang, l, 4, 3, 'pelt', lean=-68, curl=12, n=3)

# ---------------- the bat of flame: grip at 0, the barrel toward +z
model('fire2_bat')
b0 = bone('bat', -1, 0, 0, 0)
box(b0, 0, -1.5, -1, 3, 3, 2, 'mud', art='belt')
box(b0, 0, -.9, 4, 1.8, 1.8, 8, 'mud', art='bands')
box(b0, 0, -1.4, 10, 2.8, 2.8, 4, 'mud')
box(b0, 0, -2.1, 20, 4.2, 4.2, 16, 'mud', art='chip')
box(b0, 0, -1.6, 28.6, 3.2, 3.2, 1.4, 'pelt')
box(b0, 0, -2.5, 16, 5, 5, 1.6, 'pelt', art='belt'); box(b0, 0, -2.5, 24.4, 5, 5, 1.6, 'pelt', art='belt')
lock(b0, 0, 1.4, 27, -20, 4, 2, 1.8, 'pelt', lean=-60, curl=20, n=2)

finish(sys.argv[1], 'magic_kit_draft', 512)
