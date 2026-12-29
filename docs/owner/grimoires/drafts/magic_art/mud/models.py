"""Mud Magic figures (a ball and clods of mud, a great mud hand, a mud man, bog armour plates, a mud wall, shackle cuffs, crust spikes) and the pixel tiles of the sheet. Own designs, blocky.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
from PIL import Image
L.K = 1.1                                      # texture pixels a unit: coarse on purpose, as Minecraft is

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['wet'] = ramp('2A1406 4A250C 6E3A16 945424 BA7636 E2A862')
R['mud'] = ramp('40260E 64401A 8C5E2A B07C3C D29C58 F4CA88')
R['packed'] = ramp('6A4A28 8A663C AC8450 C8A066 E2BC80 FADCA8')
R['deep'] = ramp('1A0C04 2E1606 482208 66340F 86481A')
R['crust'] = ramp('36261A 54402C 745C40 927656 B29470 D2B48C')
R['bone'] = ramp('6A5A40 8C7A58 B09C74 D0BE94 E8DAB4')
R['stone'] = ramp('26262C 42424A 606068 828088 A6A4AE D0CED8')
R['grass'] = ramp('1E3A12 30561A 467424 5E9230 7CB040')
R['eye'] = ramp('B86A04 F09A10 FFC22C FFE266 FFF6B0')

_paint = L.paint
def wet_paint(f, light):
    """wet mud: a few hard white-tan glints on the upper part of every face and a dark sag along its foot"""
    out = _paint(f, light)
    if f['art'] == 'bricks':                 # mud bricks as the block has them: four courses, broken joints, a lit upper edge
        h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; row = y // 4; sx = (x + row % 2 * 4) % 9; m = (y % 4 == 3) | (sx == 8)
        out = np.where(m[..., None], out * .55, out); out = np.where(((y % 4 == 0) & ~m)[..., None], np.clip(out * 1.18, 0, 255), out)
    if f['mat'] in ('wet', 'mud', 'deep'):
        h, w = light.shape; g = seed('gl', f['id']); y, x = np.mgrid[0:h, 0:w]
        if f['side'] != 'bottom' and h > 3 and w > 3:
            for k in range(max(1, w * h // 70)):
                a, b = int(g.integers(0, max(1, h // 2))), int(g.integers(0, w - 2)); n = int(g.integers(2, 4))
                out[a, b:b + n] = out[a, b:b + n] * .35 + np.array((228, 238, 250)) * .65
                if a + 1 < h: out[a + 1, b] = out[a + 1, b] * .4 + np.array((236, 190, 130)) * .6
            out[y > h - 2] *= .65; out[0] = np.clip(out[0] * 1.35 + 24, 0, 255); out[1:, 0] = np.clip(out[1:, 0] * 1.18 + 10, 0, 255)     # a lit upper and side edge, a dark foot
    return out
L.paint = wet_paint

def cube(b, x, y, z, s, mat='wet', rot=(0, 0, 0), art='dirt'): box(b, x, y - s / 2, z, s, s, s, mat, rot=rot, art=art)

# ---------------------------------------------------------------- the ball of mud: its middle at 0, 16 units wide
model('mud_ball')
b = bone('body', -1, 0, 0, 0)
cube(b, 0, 0, 0, 12, 'wet')
for k, (x, y, z, s) in enumerate(((5, 2, 1, 7), (-5, -1, 2, 7.5), (1, 5.5, -1, 7), (0, -5, -1, 8), (2, 1, 5.5, 7), (-1, 0, -5.5, 8), (4, 4, 4, 5), (-4.5, 4.5, -3, 5.5), (4, -4, -4, 5), (-4, -4, 4, 5.5), (6, -1, -4, 4), (-6, 3, 2, 4))):
    cube(b, x, y, z, s, ('mud', 'wet', 'deep', 'wet')[k % 4], rot=(k * 23 % 50 - 25, k * 41 % 90, k * 17 % 40 - 20))

# ---------------------------------------------------------------- loose things, each in its own joint round 0 (drawn alone and tumbled)
model('mud_bits')
b = bone('clod', -1, 0, 0, 0)          # 0: a wet clod
cube(b, 0, 0, 0, 8, 'wet'); cube(b, 3.2, 1.6, 1, 5, 'mud', (18, 30, -12)); cube(b, -2.6, -2, -1.4, 5, 'deep', (-20, 10, 24)); cube(b, -.6, 2.4, 2.6, 4, 'mud', (8, 48, 6))
b = bone('stone', -1, 0, 0, 0)         # 1: a stone with mud on it
cube(b, 0, 0, 0, 8, 'stone', art='chip'); cube(b, 2, 2.6, 0, 5, 'stone', (0, 30, 14), art='chip'); box(b, -1, 3, -1, 7, 2.2, 7, 'wet', art='dirt')
b = bone('turf', -1, 0, 0, 0)          # 2: a torn block of turf
box(b, 0, -5, 0, 10, 8, 10, 'mud', art='dirt'); box(b, 0, 3, 0, 10.4, 2.4, 10.4, 'grass'); box(b, 3, -7, 2, 3, 3, 3, 'deep', art='dirt')
b = bone('brick', -1, 0, 0, 0)         # 3: a block of packed mud
box(b, 0, -5, 0, 10, 10, 10, 'packed', art='bricks')
b = bone('log', -1, 0, 0, 0)           # 4: a rotten log, lying along x
box(b, 0, -3, 0, 26, 6, 6, 'deep', art='plates'); box(b, 14, -2, 0, 2.6, 4, 4, 'bone'); box(b, -5, 2, 1, 3, 7, 3, 'deep', rot=(0, 0, 24), art='plates'); box(b, 6, -1, 4, 3, 3, 6, 'deep', rot=(16, 20, 0), art='plates'); box(b, -9, 2, -1, 7, 2, 5, 'grass')
b = bone('reed', -1, 0, 0, 0)          # 5: a clump of cattails, foot at 0
for k, (x, z, h, t) in enumerate(((0, 0, 24, 4), (3, 2, 18, -14), (-3.4, 1, 15, 17), (1, -3, 20, -6))):
    box(b, x, 0, z, 1.1, h, 1.1, 'grass', rot=(0, 0, t), at=(x, 0, z))
    if k != 2: box(b, x, h - 7, z, 2.6, 6, 2.6, 'mud', rot=(0, 0, t), at=(x, 0, z))
    box(b, x + 1.4, 0, z - .6, 2.4, h * .55, .7, 'grass', rot=(0, 30 * k, t * 1.6 - 8), at=(x, 0, z))

# ---------------------------------------------------------------- the great hand: the wrist at 0, palm towards +z, fingers up, the thumb out to +x
model('mud_hand')
w = bone('wrist', -1, 0, 0, 0)
box(w, 0, -6, 0, 11, 9, 8, 'wet', art='dirt'); box(w, 0, -9, 0, 9, 5, 6.6, 'deep', art='dirt')
box(w, 0, 1.5, 0, 17, 13, 6.4, 'mud', art='dirt'); box(w, 0, 3, -2.4, 13, 9, 3, 'wet', art='dirt'); box(w, -4, 3, 3, 6, 8, 2, 'deep', art='dirt'); box(w, 4.6, 2, 3, 5, 6, 2, 'wet', art='dirt')
cube(w, 7, 1, -1, 5, 'wet', (20, 30, 10)); cube(w, -8, 8, 0, 4.4, 'deep', (10, 0, 30))
for k, (x, h) in enumerate(((-6.6, 9), (-2.2, 11.6), (2.2, 12), (6.6, 10))):
    f = bone('f%d' % k, w, x, 14.5, 0); t = bone('t%d' % k, f, x, 14.5 + h, 0)
    box(f, x, 14, 0, 4.0, h + .6, 4.8, 'mud', art='finger'); box(f, x, 13.4, 0, 4.4, 3, 5.4, 'wet', art='knuckle')
    box(t, x, 14.5 + h - .4, 0, 3.6, h * .7, 4.2, 'wet', art='finger'); box(t, x, 14.5 + h * 1.7 - 1.4, .2, 2.6, 3, 2.8, 'deep', art='dirt')
    box(t, x + .8, 14.5 + h * .1 - 4, -1.8, 1.4, 4.4, 1.4, 'wet', art='drip')
a = bone('thumb', w, 8, 5, 0)
box(a, 10.6, 3, .4, 5, 11, 5.2, 'mud', rot=(0, 0, -38), at=(9, 4, .4), art='finger')
e = bone('thumbtip', a, 15.6, 12.4, .4)
box(e, 16, 11, .4, 4, 8, 4.4, 'wet', rot=(0, 0, -20), at=(15.6, 12.4, .4), art='finger')

# ---------------------------------------------------------------- the mud man, from the waist up (the waist at y 0): a heaped body, a sunken head with two amber eyes, long heavy arms
model('mud_man')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -8, 0, 22, 12, 17, 'deep', art='dirt'); box(b, 0, 3, 0, 18, 9, 13, 'wet', art='dirt'); box(b, 0, 11, .6, 22, 10, 14, 'mud', art='dirt'); box(b, 0, 19, -.6, 27, 7, 15, 'wet', art='dirt')
box(b, -5, 12, 7.4, 9, 8, 2.4, 'deep', art='dirt'); box(b, 6, 9, 7, 8, 7, 2.6, 'wet', art='dirt')
for k, (x, y, z, s) in enumerate(((10, 27, -2, 8), (-11, 26, 0, 9), (-5, 28, -6, 7), (6, 25, -7, 8), (11, -5, 8, 7), (-11, -6, 6, 8), (0, -6, 10, 7), (-9, 4, 6, 5), (9, 2, -7, 6))):
    cube(b, x, y, z, s, ('mud', 'wet', 'deep')[k % 3], (k * 19 % 40 - 20, k * 37 % 90, k * 29 % 36 - 18))
h = bone('head', b, 0, 24, 2)
box(h, 0, 23, 3, 13, 12, 12, 'mud', art='dirt'); box(h, 0, 33.6, 2.4, 14, 3, 13, 'wet', art='dirt'); box(h, 4, 36, 0, 6, 3, 6, 'wet', art='dirt')
box(h, 0, 30, 9.1, 12, 2.6, 1.6, 'deep', art='dirt'); box(h, -3, 27.4, 9, 3.4, 2.6, .8, 'eye'); box(h, 3, 27.4, 9, 3.4, 2.6, .8, 'eye'); box(h, 0, 23.6, 9, 8, 2.6, .8, 'deep')
box(h, -5.6, 17, 8, 2, 8, 2, 'wet', art='drip'); box(h, 2, 19, 9, 1.8, 5, 1.8, 'wet', art='drip'); box(h, 5.6, 16, 7.6, 2.2, 9, 2.2, 'wet', art='drip')
for s, n in ((1, 'R'), (-1, 'L')):
    a = bone('arm' + n, b, s * 13, 22, 0)
    box(a, s * 16.4, 11, 0, 8.4, 14, 8.6, 'mud', art='dirt'); cube(a, s * 15.6, 23, 0, 10.4, 'wet', (10, s * 30, s * -16))
    f = bone('fore' + n, a, s * 17, 12, 0)
    box(f, s * 17.4, -2, .6, 9.6, 15, 10, 'wet', art='dirt'); box(f, s * 17.6, -8, 1.4, 12, 8, 12.6, 'mud', art='dirt')
    for k in range(3): box(f, s * 17.6 + (k - 1) * 3.9, -13, 4.4, 3.2, 6, 4.4, 'deep', art='finger')
    box(f, s * 21, -12, 0, 2, 6, 2, 'wet', art='drip'); box(a, s * 19, 4, -2, 2.2, 8, 2.2, 'wet', art='drip')

# ---------------------------------------------------------------- the Bogplate armour, each piece in its own joint round 0 (sixteen units a block)
model('mud_plate')
b = bone('chest', -1, 0, 0, 0)         # 0
box(b, 0, -5, 0, 10.4, 11, 6.4, 'mud', art='dirt'); box(b, -2.4, -1, 2.6, 4.8, 6.4, 2.4, 'packed', rot=(0, 0, 8), art='chip'); box(b, 2.8, -2, 2.6, 4.4, 6, 2.4, 'packed', rot=(0, 0, -10), art='chip'); box(b, 0, -6.6, .4, 9, 3, 6.8, 'wet', art='dirt'); box(b, 0, -2, 3.6, 1, 6, .7, 'eye')
b = bone('pauldron', -1, 0, 0, 0)      # 1
box(b, 0, -3, 0, 8, 6, 8, 'wet', art='dirt'); box(b, 0, 2, 0, 6, 3, 6, 'mud', art='dirt'); cube(b, 1.6, 4.4, .6, 4, 'deep', (14, 30, 12)); box(b, 3.6, -5, 1, 1.4, 4, 1.4, 'wet', art='drip'); box(b, -2, -6, 2.4, 1.4, 4.6, 1.4, 'wet', art='drip')
b = bone('fist', -1, 0, 0, 0)          # 2
box(b, 0, -5.5, 0, 7.4, 7, 7.4, 'mud', art='knuckle'); box(b, 0, 1, 0, 6, 5, 6, 'wet', art='dirt'); box(b, 0, -3, 3.6, 7.8, 2, 1.6, 'packed', art='chip'); box(b, 1.6, -9, 1, 1.4, 4, 1.4, 'wet', art='drip')
b = bone('greave', -1, 0, 0, 0)        # 3
box(b, 0, -6, 0, 6, 12, 6, 'mud', art='dirt'); box(b, 0, -6.6, .8, 7.6, 3.6, 8.6, 'deep', art='dirt'); box(b, 0, 1, 2.8, 5, 4.4, 1.8, 'packed', art='chip'); box(b, 0, 5, 0, 6.8, 2, 6.8, 'wet', art='dirt')
b = bone('helm', -1, 0, 0, 0)          # 3 + 1 = 4: a crown of clods worn above the head
for k in range(8):
    a = k * math.pi / 4; cube(b, math.cos(a) * 6, (k % 2) * 1.6, math.sin(a) * 6, 3.8 - (k % 2), ('wet', 'mud', 'deep', 'packed')[k % 4], (k * 17 % 30, k * 45, k * 11 % 30))
b = bone('hump', -1, 0, 0, 0)          # 5
box(b, 0, -4, 0, 12, 9, 5, 'deep', art='dirt'); cube(b, -3, 3, -1.6, 6, 'wet', (20, 20, 12)); cube(b, 3.4, 1, -2, 5.4, 'mud', (-14, 40, -10))

# ---------------------------------------------------------------- the wall: three kinds of column (a block wide along z, three high), its face bulging and running
model('mud_wall')
for v in range(3):
    b = bone('c%d' % v, -1, 0, 0, 0); g = seed('wall', v)
    for r in range(3):
        box(b, 0, r * 16, 0, 19, 16, 16.2, ('packed', 'mud', 'packed')[(r + v) % 3], art='bricks' if (r + v) % 3 != 1 else 'dirt')
    for k in range(9):
        y = float(g.uniform(2, 45)); z = float(g.uniform(-5, 5)); s = float(g.uniform(4, 8)); sx = 1 if k % 3 else -1
        cube(b, sx * 9.4, y, z, s, ('mud', 'wet', 'deep')[k % 3], (float(g.uniform(-25, 25)), float(g.uniform(0, 90)), float(g.uniform(-25, 25))))
    top = 48 + (v - 1) * 2
    box(b, 0, 47, -3.6, 20, 4 + v * 1.6, 8.6, 'wet', art='dirt'); box(b, 1, 47.6, 4.4, 17, 6 - v * 1.4, 7, 'mud', art='dirt')
    for k in range(4):
        z = -6 + k * 4 + float(g.uniform(-1, 1)); ln = float(g.uniform(7, 19))
        box(b, 9.9, 47 - ln, z, 1.4, ln, 2.2, 'wet', art='drip'); box(b, 10.1, 46 - ln, z, 1.8, 2.6, 2.8, 'wet', art='dirt')
    box(b, 0, 0, 0, 25, 5 + v, 17, 'deep', art='dirt'); cube(b, 13, 2, float(g.uniform(-5, 5)), 7, 'wet', (10, 30, 14))

# ---------------------------------------------------------------- the shackle: a thick iron-less cuff of hardened mud round a leg (its middle at 0), lugs and a knot where the rope takes it
model('mud_cuff')
b = bone('ring', -1, 0, 0, 0)
for k in range(8):
    a = k * math.pi / 4; box(b, math.sin(a) * 7.4, -3, math.cos(a) * 7.4, 6.8, 6 + (k % 2), 3.8, ('wet', 'mud')[k % 2], rot=(0, math.degrees(a), 0), art='plate' if k % 2 else 'dirt')
    box(b, math.sin(a) * 9.6, -1.6, math.cos(a) * 9.6, 2.4, 3.2, 2.2, 'crust', rot=(0, math.degrees(a), 0), art='chip')
cube(b, 0, 0, 10.6, 5.4, 'deep', (20, 45, 10)); cube(b, 0, 0, -10.6, 5.4, 'deep', (-10, 45, 20))

# ---------------------------------------------------------------- a spike of hardened crust, foot at 0, pointing up
model('mud_spike')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -2, 0, 7, 6, 7, 'deep', art='dirt'); box(b, 0, 3, 0, 5.4, 6, 5.4, 'deep', rot=(0, 20, 0), art='dirt'); box(b, 0, 8.4, 0, 3.6, 5.4, 3.6, 'deep', rot=(0, 40, 0), art='dirt'); box(b, 0, 13, 0, 2.2, 4.4, 2.2, 'mud', rot=(0, 15, 0)); box(b, 0, 16.6, 0, 1.1, 3, 1.1, 'mud')

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---------------------------------------------------------------- the pixel tiles, 64 x 64 (four blocks each way), in the bottom row
def tile(k, kind):
    g = seed('tile', kind); n = 64
    def speck(sc): return np.kron(g.random((n // sc, n // sc)), np.ones((sc, sc)))
    v = .50 + (speck(1) - .5) * .26 + (speck(2) - .5) * .30 + (noise(g, n, n, 9) - .5) * .42
    y, x = np.mgrid[0:n, 0:n]
    def pick(m, val): return ramp(m)[(np.clip(val, 0, .999) * len(ramp(m))).astype(int)]
    if kind == 'wet':                       # deep wet mud: slow dark swirls, a few short bright glints
        sw = noise(g, n, n, 13); v = .48 + (speck(2) - .5) * .22 + (noise(g, n, n, 9) - .5) * .30 + .17 * np.sin(sw * 22)
        out = pick('341A08 50290E 70401A 945A28 B87A38 DCA258', v)
        for _ in range(17):
            a, b = int(g.integers(0, n - 2)), int(g.integers(0, n - 4)); w = int(g.integers(2, 4)); out[a, b:b + w] = (236, 244, 255); out[a + 1, b + 1:b + w] = (188, 134, 76)
    elif kind == 'slick':                   # a pale skin for round wet things: the corner colours make it mud, and light it up to a shine
        v2 = .78 + (speck(1) - .5) * .16 + (speck(2) - .5) * .22 + (noise(g, n, n, 7) - .5) * .26
        out = (np.clip(v2, .45, 1)[..., None] * np.array((255, 246, 232))).astype(int)
        for _ in range(22):
            a, b = int(g.integers(0, n - 2)), int(g.integers(0, n - 3)); out[a, b:b + 2] = (255, 255, 250); out[a + 1, b:b + 2] = (150, 128, 106)
    elif kind == 'crack':                   # drying crust: plates with dark seams and a lit edge
        pts = [((i % 6) * 13 - 4 + g.uniform(-3, 3), (i // 6) * 13 - 4 + g.uniform(-3, 3)) for i in range(36)]
        d = np.stack([np.hypot(x - a, y - b) for a, b in pts]); order = np.sort(d, 0); who = d.argmin(0); tone = g.random(36)[who]
        v2 = .50 + (tone - .5) * .26 + (speck(1) - .5) * .24; seam = order[1] - order[0] < 1.3; v2 = np.where(seam, .03, v2); v2 += .2 * (~seam & np.roll(seam, 1, 0))
        out = pick('2A1808 4A2C12 70481F 98692F BE8C48 E4B470', v2)
    else:                                   # the broken lip of a wave or a splash: wet mud gone light, with clots and small bubbles
        v2 = v + .06 * (speck(2) > .72)
        out = pick('6A4018 8A5824 AA7434 C8924A E2B268 F8D898', v2)
        for _ in range(20):
            a, b = int(g.integers(1, n - 3)), int(g.integers(1, n - 3)); out[a, b:b + 2] = (250, 244, 232); out[a + 1, b - 1] = (250, 244, 232); out[a + 2, b:b + 2] = (60, 38, 18)
    img = np.zeros((n, n, 4), np.uint8); img[..., :3] = np.clip(out, 0, 255); img[..., 3] = np.kron(g.integers(232, 256, (32, 32)), np.ones((2, 2)))
    sheet.paste(Image.fromarray(img), (k * 64, 448))

sheet = Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')
assert not np.array(sheet)[448:, :, 3].any(), 'the models reach into the tile row'
for k, kind in enumerate(('wet', 'slick', 'crack', 'foam')): tile(k, kind)
sheet.save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
