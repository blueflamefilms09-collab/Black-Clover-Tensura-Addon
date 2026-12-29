"""Blocky figures of Curse Magic, built, lit and baked in Blender through spell_lib (front +z, up +y)."""
import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(k, s): R[k] = np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in s.split()], float)
ramp('void', '0A0410 140A20 201032 2E1A46 3E265C')
ramp('hex', '24084A 42107A 6A1EB0 9636DC BE66F4 E4B0FF')
ramp('bog', '060C07 0E1A0E 182A18 263E24 3A5634')
ramp('sick', '1C3A08 36660E 5A9A16 8AD030 C4F25A F0FFB0')
ramp('bone', '5C5648 8A826A B8B092 DED6BA F4EED8')
ramp('bronze', '120E0A 261C10 3E2C18 5A4222 7C5E30 A48448')
ramp('veye', 'B048FF D088FF E8BCFF F6E4FF FFFFFF')
ramp('geye', '9CF020 C4FF40 E4FF80 F4FFC8 FFFFFF')
ramp('straw', '4A3410 72541C 9C7A2C C4A040 E2C866')
ramp('burlap', '2A1C12 443220 624A30 826644 A28660')
ramp('pin', '3A0610 6E0C1C A81830 E03848 FF8088')
ramp('ash', '141218 2C2830 4A4550 6E6874 98929E C8C2CE')
ramp('wood', '0E0809 1C1012 2C1A1C 40282A 58383A')
ramp('mouth', '24021A 4A082E 74144A 9E2866 C85088')
ramp('meat', '2E1208 56200C 823814 A85620 CC8038')
ramp('iron', '141218 26222E 3A3446 524A60 70667E')

def mark(b, x, y, z, s, up=False, mat='veye'):
    """the curse mark as little blocks: an eye in a broken triangle with three hooks; flat on top (up) or standing on a front face"""
    cells = ('....#....', '...#.#...', '..#...#..', '.#.###.#.', '#.##.##.#', '#..###..#', '#.......#', '.###.###.', '#.......#')
    for j, row in enumerate(cells):
        for i, c in enumerate(row):
            if c != '#': continue
            u, v = (i - 4) * s, (4 - j) * s
            if up: box(b, x + u, y, z + v, s, s * .5, s, mat)
            else: box(b, x + u, y + v, z, s, s, s * .5, mat)

# ---- the badger (Aufwachen Dachs): black violet, green drips, the mark on its back
model('curse_badger'); body = bone('body', -1, 0, 9, 0)
box(body, 0, 6, -3, 13, 10, 17, 'void', art='hairs'); box(body, 0, 7, 6, 11, 10, 6, 'void', art='hairs')
for k, z in enumerate((-9, -4, 1, 6)): box(body, 0, 16, z, 2, 4 - (k == 0), 2.4, 'hex', rot=(-28, 0, 0))
mark(body, 0, 16, -4, 1.2, up=True)
for x, z, h in ((-6.6, 2, 3.4), (6.6, 4, 5)): box(body, x, 7 - h, z, 1.4, h + 2, 1.6, 'sick', art='drip')
head = bone('head', body, 0, 11, 8)
box(head, 0, 7, 12.5, 11, 9, 8, 'bone', art='hairs'); box(head, 0, 7, 18.5, 7, 5, 5, 'bone'); box(head, 0, 10.4, 21.2, 3.4, 2.4, 1.2, 'void')
for s in (-1, 1):
    box(head, s * 3.6, 9.4, 12.6, 3.4, 7.2, 8.6, 'void'); box(head, s * 2.4, 11.6, 19, 1.6, 1.0, 5, 'void')
    box(head, s * 5.0, 12.4, 16.6, 1.0, 2.2, 1.8, 'veye'); box(head, s * 3.6, 12.4, 17.1, 2.0, 2.2, .6, 'veye')
    box(head, s * 4.2, 16, 10, 3, 3, 2, 'void'); box(head, s * 2.2, 4.4, 19.6, 1.0, 3, 1.0, 'bone')
jaw = bone('jaw', head, 0, 7, 11)
box(jaw, 0, 4.6, 15.6, 6.4, 2.6, 9, 'void'); box(jaw, 0, 7.0, 15.6, 5.2, .5, 8, 'mouth'); box(jaw, 0, 7.4, 16, 2, .6, 9, 'sick')
for s in (-1, 1): box(jaw, s * 2.4, 7.2, 19, .9, 2, .9, 'bone')
for n, x, z in (('fl', 5.6, 6), ('fr', -5.6, 6), ('bl', 5.8, -9), ('br', -5.8, -9)):
    g = bone(n, body, x, 9, z)
    box(g, x, 2, z, 4.6, 8, 5, 'void', art='hairs'); box(g, x, 0, z + 1, 5.2, 2.6, 6.4, 'bog')
    box(g, x, 0, z + 5, 3.8, 1.2, 2.4, 'bone')
tail = bone('tail', body, 0, 12, -11)
box(tail, 0, 9, -13.5, 6, 6, 6, 'void', art='hairs'); box(tail, 0, 9.6, -17.5, 4, 4.6, 3, 'hex', art='hairs')

# ---- the lizard of dark bronze (Sekke)
model('curse_lizard'); body = bone('body', -1, 0, 6, 0)
box(body, 0, 3, -1, 12, 7, 18, 'bronze', art='scales'); box(body, 0, 2.4, -1, 9, 1, 16, 'bog')
for z in (-7, -3, 1, 5): box(body, 0, 10, z, 2.2, 3.4, 2.4, 'hex', rot=(-30, 0, 0))
for s in (-1, 1):
    for z in (-6, 0, 5): box(body, s * 6.1, 6, z, .5, 2.4, 2.4, 'veye', rot=(45, 0, 0))
mark(body, 0, 10.1, -9, .9, up=True)
head = bone('head', body, 0, 7, 8)
box(head, 0, 5, 12, 11, 6, 9, 'bronze', art='scales'); box(head, 0, 5.6, 18.5, 8, 4, 5, 'bronze', art='scales')
for s in (-1, 1):
    box(head, s * 4.6, 9.4, 12.5, 3.6, 3.6, 3.8, 'bronze'); box(head, s * 5.0, 10.2, 14.3, 2.6, 2.4, .7, 'veye'); box(head, s * 5.0, 10.4, 14.8, .7, 2, .3, 'void')
    box(head, s * 6.3, 10.2, 12.4, .5, 2.2, 2.4, 'veye')
    for z in (14, 17, 20): box(head, s * 3.6, 4, z, .8, 1.6, .8, 'bone')
jaw = bone('jaw', head, 0, 5, 8)
box(jaw, 0, 2.6, 14.5, 9, 2.4, 13, 'bronze', art='bands'); box(jaw, 0, 4.9, 15, 7, .5, 11, 'mouth'); box(jaw, 0, 5.2, 19, 1.6, .5, 9, 'sick')
box(jaw, 0, 5.0, 24, 3.2, .6, 2, 'sick')
prev = body
for k, (w, h, z) in enumerate(((8, 5.4, -13.5), (6, 4.2, -20), (3.8, 3, -26))):
    t = bone('t%d' % k, prev, 0, 6, z + 3.4); box(t, 0, 3.6, z, w, h, 7.4, 'bronze', art='scales'); box(t, 0, 3.6 + h, z, 1.4, 2.4 - k * .5, 1.8, 'hex', rot=(-30, 0, 0)); prev = t
box(prev, 0, 4.2, -31, 2, 1.8, 4, 'veye')
for n, x, z in (('fl', 6, 5), ('fr', -6, 5), ('bl', 6, -7), ('br', -6, -7)):
    g = bone(n, body, x, 5, z); s = 1 if x > 0 else -1
    box(g, x + s * 2.6, 3, z, 6.4, 3.4, 3.8, 'bronze', art='scales'); box(g, x + s * 5.4, 0, z + .5, 3.2, 5, 3.4, 'bronze'); box(g, x + s * 5.6, 0, z + 2.4, 4.4, 1.2, 4.6, 'bog')
    for k in (-1.4, 0, 1.4): box(g, x + s * 5.6 + k, 0, z + 5.2, .8, .9, 2, 'bone')

# ---- the cursed neighbour: a stitched black doll with the mark on its chest
model('curse_doll'); body = bone('body', -1, 0, 6, 0)
box(body, 0, 5, 0, 8, 9, 5, 'void', art='wall'); mark(body, 0, 9.6, 2.6, .8)
for s in (-1, 1): box(body, s * 2.4, 0, 0, 3.2, 5.4, 3.4, 'bog'); box(body, s * 2.4, 0, .6, 3.6, 1.6, 4.2, 'void')
for y in (6, 8, 10, 12): box(body, 4.1, y, 0, .5, .6, 3, 'bone'); box(body, -4.1, y, 0, .5, .6, 3, 'bone')
head = bone('head', body, 0, 14, 0)
box(head, 0, 14, 0, 12, 10, 8.4, 'burlap', art='wall'); box(head, 0, 22.6, 0, 12.8, 2.2, 9.2, 'void', art='hairs')
for a in (45, -45): box(head, -3, 18.4, 4.4, 4.6, 1.1, .5, 'void', rot=(0, 0, a))
box(head, 3, 17, 4.4, 4, 4, .5, 'void'); box(head, 3, 17.8, 4.7, 2.4, 2.4, .5, 'veye'); box(head, 3, 18.4, 5, .6, 1.2, .3, 'void')
box(head, 0, 15.6, 4.4, 8, .8, .5, 'void')
for x in (-3, -1, 1, 3): box(head, x, 15, 4.5, .6, 2.2, .4, 'void')
box(head, 4, 23, 1, .7, 7, .7, 'iron', rot=(0, 0, -34), at=(4, 23, 1)); box(head, 8, 28, 1, 2.2, 2.2, 2.2, 'pin')
for n, s in (('armL', 1), ('armR', -1)):
    g = bone(n, body, s * 4, 12.4, 0); box(g, s * 7.6, 10.8, 0, 7.6, 3, 3, 'void'); box(g, s * 11.8, 10.6, 0, 2, 3.4, 3.4, 'hex')

# ---- the dwelling: a crooked black hut, an eye over its door
model('curse_house'); h = bone('house', -1, 0, 0, 0)
box(h, 0, 0, 0, 22, 2.4, 20, 'bog', art='wall'); box(h, 0, 2.4, 0, 18, 14, 16, 'wood', art='wall')
for x in (-9.4, 9.4):
    for z in (-8.4, 8.4): box(h, x, 1, z, 2.2, 17, 2.2, 'void', art='bands', rot=(0, 0, -x * .45), at=(x, 1, z))
box(h, 0, 15.6, 0, 20, 1.6, 18, 'void')
box(h, 0, 2.4, 8.4, 7, 9.4, .8, 'void'); box(h, 0, 2.8, 8.9, 5.2, 8.2, .4, 'bog'); box(h, 0, 3.4, 9.2, 3, 5.4, .3, 'geye')
box(h, 0, 12.4, 8.6, 6.4, 4, .8, 'void'); box(h, 0, 13, 9.1, 5, 2.8, .4, 'veye'); box(h, 0, 13, 9.4, 1.2, 2.8, .3, 'void')
for s in (-1, 1):
    box(h, s * 6.2, 7, 8.2, 4, 4.6, .8, 'void'); box(h, s * 6.2, 7.6, 8.8, 2.8, 3.4, .3, 'geye'); box(h, s * 6.2, 7, 9.1, .6, 4.6, .3, 'void')
    box(h, s * 9.3, 7, 0, .8, 6, 6, 'void'); box(h, s * 9.8, 7.8, 0, .4, 4.4, 4.4, 'geye'); box(h, s * 10.1, 7.8, 0, .3, 4.4, .7, 'void')
for k, (w, d, hh, ox, t) in enumerate(((25, 23, 3.4, 0, 0), (20, 19, 3.4, .5, 2), (15.4, 15, 3.6, 1.2, 5), (11, 11, 3.8, 2.2, 10), (7, 7, 4, 3.8, 18), (3.8, 3.8, 4.4, 6.4, 38))):
    y = (17, 20.2, 23.4, 26.8, 30.3, 33.6)[k]; box(h, ox, y, 0, w, hh, d, 'bog', art='tiles', rot=(0, 0, -t))
    if k < 4: box(h, ox, y - .4, d / 2 + .2, w + 1, .8, 1, 'void', rot=(0, 0, -t), at=(ox, y + hh / 2, d / 2 + .2))
box(h, -7, 17, -4, 4.4, 14, 4.4, 'iron', art='wall', rot=(0, 0, 10)); box(h, -8.6, 30.4, -4, 5.8, 2, 5.8, 'void')
box(h, 8.6, 2.4, 10.4, 5, 4, 5, 'iron'); box(h, 8.6, 6.2, 10.4, 3.8, .6, 3.8, 'sick')
for x in (-11.6, -8.8): box(h, x, 0, 11, 1.2, 8, 1.2, 'wood', rot=(0, 0, 4)); box(h, x, 8, 11, 2.8, 2.6, 2.6, 'bone'); box(h, x, 8.8, 12.4, .8, .8, .3, 'void')

# ---- the bull of cursed matter: a bull first (hump, lowered head, sweeping horns, hooves), built out of the house: tiled roof on its back, lit windows, cannons on its flanks
ramp('snout', '1E1428 2E2240 42325A 584674 725E90')
model('curse_bull')
r = bone('root', -1, 0, 0, 0)
box(r, 0, 16, 4, 24, 17, 16, 'void', art='wall')                                     # the chest
box(r, 0, 32, 3, 20, 6, 13, 'void', art='hairs'); box(r, 0, 37.5, 4.5, 13, 5, 8, 'void', art='hairs')      # the hump over the shoulders
box(r, 0, 18.5, -7, 17, 12, 8, 'void', art='wall')                                     # the narrow waist
box(r, 0, 17, -15, 20, 15, 10, 'void', art='wall')                                   # the rump
box(r, 0, 15.6, -6, 15, 3, 22, 'bog', art='wall'); box(r, 0, 12, 9, 11, 8, 7, 'void', art='hairs')       # belly and dewlap
for s in (-1, 1):
    box(r, s * 6, 32.4, -10.5, 14.5, 2.6, 20, 'bog', art='tiles', rot=(0, 0, -s * 27))                 # the roof along its back
    for y in (16, 30.6): box(r, s * 12.3, y, 4, 1.2, 2.4, 18, 'wood')
    for z in (-4, 4, 12): box(r, s * 12.3, 16, z, 1.6, 17, 2, 'wood')
    for z in (0, 8):                                                                 # lit windows
        box(r, s * 12.2, 19, z, .8, 7.6, 5, 'veye'); box(r, s * 12.7, 19, z, .5, 7.6, 1, 'void'); box(r, s * 12.7, 22.4, z, .5, 1, 5, 'void')
    box(r, s * 10.2, 20, -15, .8, 7, 6, 'veye'); box(r, s * 10.7, 20, -15, .5, 7, 1, 'void'); box(r, s * 10.7, 23, -15, .5, 1, 6, 'void')
    for z in (4, -12):                                                               # the cannons
        box(r, s * 15, 26.4, z, 8, 5, 5, 'iron', art='bands'); box(r, s * 20, 25.6, z, 2.6, 6.6, 6.6, 'iron'); box(r, s * 21.5, 27.2, z, .5, 3.4, 3.4, 'geye')
box(r, 0, 40, -10.5, 3, 2.4, 21, 'wood'); box(r, 0, 32, -20.4, 12, 6, 1.4, 'wood', art='wall')
box(r, -6, 33, -14, 5, 9, 5, 'wood', art='wall'); box(r, -6, 42, -14, 7, 2.2, 7, 'void')              # the chimney
h = bone('head', r, 0, 25, 12)
box(h, 0, 17, 18, 16, 15, 12, 'void', art='hairs', rot=(16, 0, 0))                    # the neck
box(h, 0, 13, 27.5, 18, 16, 11, 'void', art='wall'); box(h, 0, 28, 27.5, 12, 4, 9, 'void', art='hairs')
box(h, 0, 7, 35, 14, 11, 8, 'snout', art='wall'); box(h, 0, 4, 32, 11, 4, 10, 'void')                  # muzzle and jaw
mark(h, 0, 28, 33.6, .8)
for s in (-1, 1):
    box(h, s * 3.6, 13.4, 39.1, 3.4, 3.2, .6, 'void'); box(h, s * 3.6, 14.2, 39.5, 1.6, 1.6, .3, 'geye')      # nostrils breathing
    box(h, s * 5.8, 20.2, 33.2, 5.4, 3.2, .8, 'veye'); box(h, s * 4.6, 20.2, 33.7, 1.2, 3.2, .3, 'void')
    box(h, s * 5.6, 23, 33.6, 8.4, 3, 2.2, 'wood', rot=(0, 0, s * 20), at=(s * 5.6, 24.5, 33.6))              # the angry brow
    box(h, s * 11.4, 20.4, 25, 6, 3.2, 3, 'snout', rot=(0, 0, -s * 24))                                       # ears
    box(h, s * 13, 24.4, 27, 10, 6.4, 6.4, 'bone', art='bands'); box(h, s * 21.5, 26.8, 27.6, 10, 5.8, 5.8, 'bone', rot=(0, 0, s * 34))      # horns: out, up, then forward
    box(h, s * 26.8, 30, 28.6, 5, 13, 5, 'bone', rot=(14, 0, -s * 8)); box(h, s * 27.4, 41, 31.6, 3.6, 8.6, 3.6, 'bone', rot=(38, 0, 0))
    box(h, s * 27.4, 48, 35.6, 2.4, 6, 2.4, 'hex', rot=(58, 0, 0))
    box(h, s * 3.4, 5.4, 40, 1.6, 7, 1.6, 'bronze')                                  # the ring through its nose
box(h, 0, 4, 40, 8.4, 1.8, 1.8, 'bronze')
for name, x, z in (('legFL', 10, 8), ('legFR', -10, 8), ('legBL', 8, -14), ('legBR', -8, -14)):
    b = bone(name, r, x, 19, z); front = z > 0
    box(b, x, 10, z, 8.6 if front else 7.6, 11, 9.4 if front else 10, 'void', art='hairs'); box(b, x, 3, z + (0 if front else -1.2), 5.6, 8, 6, 'wood', art='wall')
    box(b, x, 0, z + .4, 8.4, 3.6, 8.8, 'iron'); box(b, x, 0, z + 4.9, 1, 3, .5, 'void')
t = bone('tail', r, 0, 31, -20); box(t, 0, 17, -21.5, 2.6, 14.6, 2.6, 'wood', rot=(24, 0, 0), at=(0, 31, -20)); box(t, 0, 12, -28.4, 5.4, 7, 5.4, 'hex', art='hairs')

# ---- the withered hand (Wasting Touch): black, bony, a toothed mouth in the palm
model('curse_hand'); arm = bone('arm', -1, 0, 0, -12)
box(arm, 0, -2.6, -14, 5.6, 5.2, 13, 'void', art='wall'); box(arm, 0, -3.4, -20, 9, 6.8, 5, 'bog', art='hairs')
for s in (-1, 1): box(arm, s * 2.9, -1, -13, .8, 1.4, 11, 'bone')
palm = bone('palm', arm, 0, 0, -7)
box(palm, 0, -2.2, -3, 11, 4.4, 9, 'void', art='wall')
box(palm, 0, -2.8, -3, 7, .8, 5.6, 'mouth')
for x in (-2.6, -.9, .9, 2.6): box(palm, x, -3.6, -.6, .9, 1.6, .9, 'bone'); box(palm, x, -3.6, -5.4, .9, 1.6, .9, 'bone')
mark(palm, 0, 2.2, -3, .8, up=True)
for k, x in enumerate((-4.2, -1.4, 1.4, 4.2)):
    l = (6.4, 8, 7.4, 5.6)[k]
    a = bone('f%d' % k, palm, x, 0, 1.4); box(a, x, -1.3, 1.4 + l / 2, 2.2, 2.4, l, 'void'); box(a, x, -1.7, 1.4 + l - .4, 2.9, 3.2, 1.8, 'bone')
    b = bone('g%d' % k, a, x, 0, 1.4 + l); box(b, x, -1.1, 1.4 + l + l * .36, 1.8, 2.0, l * .7, 'bog'); box(b, x, -1.4, 1.4 + l + l * .7 + 1.5, 1.1, 1.4, 4, 'hex', rot=(26, 0, 0))
th = bone('thumb', palm, -5, -1, -4); box(th, -7.4, -2.4, -1.4, 2.8, 2.8, 7.4, 'void', rot=(0, -32, 0)); box(th, -9.8, -2.2, 3.4, 1.5, 1.8, 5.4, 'hex', rot=(20, -10, 0))

# ---- a black heart (Withering Hex)
model('curse_heart'); r = bone('r', -1, 0, 0, 0)
for j, row in enumerate(('.##.##.', '#######', '#######', '.#####.', '..###..', '...#...')):
    i = 0
    while i < 7:
        if row[i] == '#':
            k = i
            while k < 7 and row[k] == '#': k += 1
            box(r, (i + k - 1) / 2 * 2 - 6, 4 - 2 * j, 0, 2 * (k - i), 2, 3, 'void'); box(r, (i + k - 1) / 2 * 2 - 6, 3.2 - 2 * j, 0, 2 * (k - i) + 2, 3.6, 1.6, 'hex'); i = k
        else: i += 1
box(r, -3, 4.4, 1.7, 2, 1.6, .5, 'hex'); box(r, 0, 0, 1.7, 1, 4, .5, 'sick', rot=(0, 0, 25)); box(r, 1.6, -3.4, 1.7, 1, 4.4, .5, 'sick', rot=(0, 0, -20))

# ---- the black cat (Jinx)
model('curse_cat'); body = bone('body', -1, 0, 9, 0)
box(body, 0, 7, 0, 7, 7, 16, 'void', art='hairs'); box(body, 0, 13.6, 0, 1.4, 1.6, 14, 'hex')
head = bone('head', body, 0, 12, 7)
box(head, 0, 10, 11, 10, 8, 7, 'void', art='hairs'); box(head, 0, 10.4, 15, 5, 3, 1.6, 'bog')
for s in (-1, 1):
    box(head, s * 2.6, 13.2, 14.6, 2.8, 2.4, .6, 'geye'); box(head, s * 2.6, 13.2, 15, .7, 2.4, .3, 'void')
    box(head, s * 3.4, 18, 10, 2.8, 3, 2, 'void'); box(head, s * 3.4, 20.6, 10, 1.4, 1.6, 1.4, 'void'); box(head, s * 3.4, 18.4, 11.1, 1.4, 2, .4, 'mouth')
    box(head, s * 1.4, 9, 15.2, .7, 2, .7, 'bone')
for n, x, z in (('fl', 2.6, 6), ('fr', -2.6, 6), ('bl', 2.8, -6), ('br', -2.8, -6)):
    g = bone(n, body, x, 9, z); box(g, x, 0, z, 2.8, 9, 3, 'void', art='hairs'); box(g, x, 0, z + .8, 3, 1.6, 3.6, 'bog')
t0 = bone('t0', body, 0, 12, -8); box(t0, 0, 11, -11, 2.4, 2.4, 7, 'void')
t1 = bone('t1', t0, 0, 12, -14); box(t1, 0, 11, -15, 2.2, 8, 2.2, 'void'); box(t1, 0, 19, -14, 2.4, 3, 2.4, 'hex')

# ---- the straw effigy with its name tag, and the long pins
model('curse_effigy'); body = bone('body', -1, 0, 6, 0)
box(body, 0, 6, 0, 8, 10, 5.4, 'straw', art='hairs'); box(body, 0, 8, 0, 8.6, 1.4, 6, 'pin'); box(body, 0, 13.6, 0, 8.6, 1.4, 6, 'burlap')
box(body, 0, 9.4, 3, 5, 4.4, .5, 'bone', art='wall'); mark(body, 0, 11.6, 3.4, .48, mat='void')
for s in (-1, 1): box(body, s * 2.4, 0, 0, 3, 7, 3.4, 'straw', art='hairs', rot=(0, 0, s * 9), at=(s * 2, 6, 0)); box(body, s * 3, 1, 0, 3.6, 1.2, 4, 'burlap', rot=(0, 0, s * 9), at=(s * 2, 6, 0))
head = bone('head', body, 0, 16, 0)
box(head, 0, 16, 0, 10, 9, 8, 'burlap', art='wall'); box(head, 0, 24.6, 0, 6, 4, 5, 'straw', art='hairs'); box(head, 0, 16, 0, 10.6, 1.2, 8.6, 'pin')
for s in (-1, 1):
    for a in (45, -45): box(head, s * 2.4, 20.4, 4.2, 3.4, .9, .4, 'void', rot=(0, 0, a))
box(head, 0, 18, 4.2, 5, .7, .4, 'void')
for x in (-1.6, 0, 1.6): box(head, x, 17.4, 4.3, .5, 1.9, .3, 'void')
for n, s in (('armL', 1), ('armR', -1)):
    g = bone(n, body, s * 4, 14, 0); box(g, s * 8, 12.4, 0, 8.4, 2.8, 2.8, 'straw', art='bands'); box(g, s * 12.8, 11.8, 0, 2.4, 4, 3.6, 'straw', art='hairs')
model('curse_pin'); r = bone('r', -1, 0, 0, 0)
box(r, 0, -.5, 9, 1, 1, 18, 'bone'); box(r, 0, -.3, 19, .6, .6, 3, 'iron'); box(r, 0, -2.4, -2, 4.8, 4.8, 4.8, 'pin', art='gem')

# ---- the hex needle: a long thin needle of old bone, barbed, a living eye held in its loop
model('curse_needle'); r = bone('r', -1, 0, 0, 0)
box(r, 0, -.4, 21, .8, .8, 6, 'bone'); box(r, 0, -.8, 14, 1.6, 1.6, 8.4, 'bone'); box(r, 0, -1.1, 0, 2.2, 2.2, 20, 'iron', art='bands')
for k, (z, a) in enumerate(((15, 30), (7, -30), (-1, 30))):
    for s in (-1, 1): box(r, s * 2.0, -.4, z - 1.6, .8, .8, 4.6, 'hex', rot=(0, s * 34, 0)) if k != 1 else box(r, 0, s * 2.0 - .4, z - 1.6, .8, .8, 4.6, 'hex', rot=(-s * 34, 0, 0))
for s in (-1, 1): box(r, s * 2.2, -.6, -14, 1.0, 1.2, 9, 'hex'); box(r, s * 1.4, -.6, -9.4, 2.2, 1.2, 1.2, 'hex', rot=(0, -s * 28, 0))
box(r, 0, -.6, -18.9, 5.4, 1.2, 1.2, 'hex')
box(r, 0, -1.7, -14.2, 3.0, 3.4, 4.4, 'hex'); box(r, 1.55, -1, -14.2, .2, 2, 2.4, 'veye'); box(r, -1.55, -1, -14.2, .2, 2, 2.4, 'veye'); box(r, 1.7, -1.1, -14.2, .2, 2.2, .7, 'void'); box(r, -1.7, -1.1, -14.2, .2, 2.2, .7, 'void'); box(r, 0, 1.8, -14.2, 1.0, .3, 3.0, 'void')

# ---- the little hex of the swarm: one eye, bat wings, a sting
model('curse_imp'); body = bone('body', -1, 0, 0, 0)
box(body, 0, -4.5, 0, 9, 9, 8, 'void', art='wall'); box(body, 0, -3, 4.1, 6, 6, .5, 'veye'); box(body, 0, -3, 4.5, 1.4, 6, .3, 'void')
for s in (-1, 1): box(body, s * 3, 4.5, 2, 1.6, 4, 1.6, 'hex', rot=(0, 0, -s * 30), at=(s * 3, 4.5, 2)); box(body, s * 2, -6, 3, 1, 2.4, 1, 'bone')
box(body, 0, -1.5, -6, 3, 3, 5, 'hex'); box(body, 0, -.7, -10, 1.4, 1.4, 4, 'sick')
for n, s in (('wingL', 1), ('wingR', -1)):
    g = bone(n, body, s * 4.5, 1, 0)
    box(g, s * 9, 1, 0, 9, 1, 2, 'hex'); box(g, s * 8, 1.1, -3, 6.6, .6, 5, 'bog'); box(g, s * 13.6, 1.1, -2, 3.6, .6, 3, 'bog'); box(g, s * 6, 1.1, -6.2, 2, .6, 2.4, 'bog')

# ---- the laughing face of ash (Joyful Destructive Ash)
model('curse_mask'); head = bone('head', -1, 0, 0, 0)
box(head, 0, -1, -3, 20, 14, 8, 'ash', art='wall'); box(head, 0, 13, -3, 16, 3, 7, 'ash', art='wall')
def F(z): return (z, -6 - z)                  # it grins both ways: the face is on the front and again on the back
for s in (-1, 1):
    for z in F(1.2): box(head, s * 5, 5, z, 7.4, 5.4, .6, 'void')
    for dx, dy in ((-2.4, 6), (-1.2, 7.4), (0, 8), (1.2, 7.4), (2.4, 6)):
        for z in F(1.7): box(head, s * 5 + dx, dy, z, 1.4, 1.4, .5, 'veye')      # eyes shut in laughter, two bright arcs
    for z in F(1.4): box(head, s * 5, 11.2, z, 8.4, 2.2, 1.6, 'void', rot=(0, 0, -s * 14), at=(s * 5, 12, z))
    box(head, s * 9.2, 1.4, 1.2, 2.4, 3, 1, 'hex')
    box(head, s * 7.4, 16, -3, 3.4, 3.4, 3.4, 'hex', rot=(0, 0, -s * 45), at=(s * 7.4, 17.4, -3))
box(head, 0, 2.6, 2.4, 3, 4, 2.4, 'ash')
for z in F(1.4): box(head, 0, -1.6, z, 15, 3, .8, 'void')
for x in (-6, -3.6, -1.2, 1.2, 3.6, 6):
    for z in F(1.8): box(head, x, -2.4, z, 1.7, 2.6, 1, 'bone')
jaw = bone('jaw', head, 0, -1, -4)
box(jaw, 0, -10, -3, 17, 5, 8, 'ash', art='wall'); box(jaw, 0, -5.4, -3, 13, 4, 6.4, 'mouth'); box(jaw, 0, -5, -3, 7, 1, 6.8, 'sick')
for x in (-4.8, -2.4, 0, 2.4, 4.8):
    for z in F(1.4): box(jaw, x, -5.6, z, 1.7, 2.6, 1, 'bone')

# ---- a die that only rolls ones (Jinx)
model('curse_die'); r = bone('r', -1, 0, 0, 0)
box(r, 0, -5, 0, 10, 10, 10, 'bone', art='wall')
for z in (5.2, -5.2): box(r, 0, -1.8, z, 3.6, 3.6, .4, 'pin')
for x in (5.2, -5.2): box(r, x, -1.8, 0, .4, 3.6, 3.6, 'pin')
box(r, 0, 5, 0, 3.6, .4, 3.6, 'pin'); box(r, 0, -5.4, 0, 3.6, .4, 3.6, 'pin')

# ---- a drumstick gone bad (the appetite wasting)
model('curse_meat'); r = bone('r', -1, 0, 0, 0)
box(r, 0, -2, 0, 10, 9, 8, 'bog', art='wall'); box(r, -1, 7, 0, 7, 2.4, 6, 'bog'); box(r, 1, -4, 0, 6, 2, 6, 'bog')
box(r, 2, 3, 4.1, 3, 3, .5, 'sick'); box(r, -3, 0, 4.1, 2, 2, .5, 'sick')
box(r, 0, -10, 0, 3, 6, 3, 'bone'); box(r, -2, -12.4, 0, 3, 3, 3, 'bone'); box(r, 2, -12.4, 0, 3, 3, 3, 'bone')

# ---- a plague fly
model('curse_fly'); body = bone('body', -1, 0, 0, 0)
box(body, 0, -2, -1, 4.4, 4, 7, 'bog'); box(body, 0, -1.4, 3.6, 3.4, 3, 2.6, 'void')
for s in (-1, 1): box(body, s * 1.6, -.4, 4.6, 1.6, 1.8, 1, 'geye')
for n, s in (('wingL', 1), ('wingR', -1)):
    g = bone(n, body, s * 1.6, 2, 0); box(g, s * 5.4, 2, -1.4, 8, .4, 4, 'ash')

# ---- a skull for the plague
model('curse_skull'); r = bone('r', -1, 0, 0, 0)
box(r, 0, -3, 0, 12, 10, 10, 'bone', art='wall')
for f in (1, -1):                             # a face on both sides
    box(r, 0, -6, f * 1.4, 8, 3.4, 7, 'bone')
    for s in (-1, 1): box(r, s * 2.9, -1, f * 5.1, 3.8, 4, .5, 'void'); box(r, s * 2.9, 0, f * 5.4, 1.6, 1.8, .4, 'geye')
    box(r, 0, -3, f * 5.1, 1.8, 2, .5, 'void')
    for x in (-2.8, -.9, .9, 2.8): box(r, x, -6.1, f * 5.0, .6, 2.6, .4, 'void')
finish(sys.argv[1], 'magic_kit_draft', 512)
