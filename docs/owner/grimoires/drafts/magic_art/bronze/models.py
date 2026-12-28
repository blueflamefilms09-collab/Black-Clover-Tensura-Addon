"""Bronze Magic figures (own designs, cube built, Minecraft-like old bronze: squared-spiral relief, verdigris in the hollows, worn golden edges, turquoise light in the engravings):
giant fist, forearm brace, elbow cap, great gong with a beast mask, gong frame, mallet, bell, stamp ring, floor tile. Run: bv/bin/python -W ignore models.py out. Front +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['brz'] = ramp('24160C 422C14 66461E 8C682C B28A42 D6B066')          # old bronze
R['deep'] = ramp('140C08 2A1C0E 422E16 5C4220 76582C 947238')          # the shadowed bronze behind the relief
R['worn'] = ramp('6A4416 94662A C09046 E6BC68 FFDC96 FFF4CC')          # rubbed gold edges
R['verd'] = ramp('0C2620 17453A 25705E 3A9A80 62C0A4 98E0C6')          # patina
R['aqua'] = ramp('0E7A80 1CAAB0 34D8D4 48F0EA B8FFFB F4FFFC')          # the light in the engravings
R['wood'] = ramp('140A06 24140C 382012 503018 6A4424 865C34')
MINE = ('brz', 'deep', 'worn', 'verd', 'aqua', 'wood')
# the squared spiral of old bronze vessels, 7 wide
SP = ['#######', '......#', '#####.#', '#...#.#', '#.###.#', '#.....#', '#######']
plain = L.paint
def paint(f, light):
    m = f['mat']
    if m not in MINE: return plain(f, light)
    h, w = light.shape; g = seed(f['id']); art = f['art']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    two = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]; dent = noise(g, h, w, 4)
    v = .50 + (two - .5) * .14 + (dent - .5) * .24 + (g.random((h, w)) - .5) * .08
    top = (y < 1) | (x < 1); low = (up < 1) | (x > w - 2); v += .30 * top - .26 * low
    aq = np.zeros((h, w), bool); gold = np.zeros((h, w), bool)
    if art == 'spiral' and min(h, w) >= 5:
        ox, oy = (w % 8) // 2, (h % 8) // 2
        on = np.zeros((h, w), bool)
        for a in range(h):
            for b in range(w):
                i, j = (a - oy) % 8, (b - ox) % 8
                if i < 7 and j < 7: on[a, b] = SP[i][j] == '#'
        on &= (x > 0) & (x < w - 1) & (y > 0) & (up > 0)
        v = np.where(on, v + .22, v - .14); v = v - .12 * (np.roll(on, 1, 0) & ~on)
    if art == 'band' and h >= 5:          # raised rims and a row of rivets
        v += .28 * ((y == 1) | (up == 1)) - .30 * ((y == 2) | (up == 2))
        if h >= 9: gold |= (np.abs(y - (h - 1) / 2) < 1) & (x % 5 == 2)
    if art == 'rune' and min(h, w) >= 7:
        cx, cy = (w - 1) / 2, (h - 1) / 2; dx, dy = np.abs(x - cx), np.abs(y - cy); d = dx + dy; q = min(h, w) / 2
        aq |= (np.abs(d - q * .78) < .8) | (d < q * .28) | ((dy < .6) & (dx < q * .9)) | ((dx < .6) & (dy < q * .9))
        v -= .10
    if art == 'line': aq |= (np.abs(y - (h - 1) / 2) < .9) & ((x // 4) % 3 != 2); v += .12 * (np.abs(y - (h - 1) / 2) < 2)
    if art == 'vline': aq |= (np.abs(x - (w - 1) / 2) < .9) & ((y // 4) % 3 != 2)
    if art == 'knuckle': v += .26 * np.sin(np.pi * (x + .5) / w) - .18 * (up < 3) - .1; gold |= (y < 2)
    if art == 'mask' and f['side'] in ('front', 'back') and min(h, w) >= 12:      # the beast face of old bronze: heavy brows, lit eyes, a nose ridge, fangs
        c = (w - 1) / 2; qx = np.abs(x - c) / w; qy = y / h
        brow = (np.abs(qy - (.26 - qx * .30)) < .075) & (qx > .06)
        eye = (np.abs(qx - .23) < .10) & (np.abs(qy - .40) < .09); pupil = (np.abs(qx - .23) < .04) & (np.abs(qy - .40) < .06)
        nose = (qx < .06) & (qy > .24) & (qy < .66); nostril = (np.abs(qx - .10) < .045) & (np.abs(qy - .63) < .05)
        mouth = (np.abs(qy - .80) < .085) & (qx < .34); fang = mouth & ((np.abs(qx - .25) < .05) | (np.abs(qx - .09) < .035))
        curl = (np.abs(np.hypot(qx - .38, qy - .62) - .09) < .035)
        v = np.where(brow | nose | curl, v + .30, v); v = np.where(mouth | nostril, v - .42, v); v = np.where(np.roll(brow, 2, 0) & ~brow & ~eye, v - .2, v)
        aq |= eye & ~pupil; gold |= fang | pupil
    if m == 'worn' and art is None and min(h, w) >= 6: e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up)); v -= .26 * (e == 2); v += .12 * (e == 3); v -= .16 * ((e > 3) & (dent < .42))
    r = R[m]; k = np.clip(v + (light - .5) * .9, 0, .999) * len(r); out = r[k.astype(int)].copy()
    if m in ('brz', 'deep'):          # verdigris settles in the hollows and along the lower edges
        n = noise(g, h, w, 6) + .28 * (up < h * .30) + (two - .5) * .5; green = (n > .80) & ~top
        vk = np.clip(.40 + (light - .5) * .8 + (two - .5) * .5, 0, .999) * 6; out[green] = R['verd'][vk.astype(int)][green]
    if gold.any(): gk = np.clip(.62 + (light - .5) * .8 + (two - .5) * .3, 0, .999) * 6; out[gold] = R['worn'][gk.astype(int)][gold]
    if aq.any(): ak = np.clip(.62 + (two - .5) * .5, 0, .999) * 6; out[aq] = R['aqua'][ak.astype(int)][aq]
    return np.clip(out, 0, 255)
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- the giant fist: punches to +z, knuckles up, four fingers with dark gaps, the thumb wrapped across, a wrist narrower than the hand
model('bronze_fist'); b = bone('fist', -1, 0, 0, 0)
cube(b, 0, 0, -1, 18.6, 11, 9, 'brz', 'spiral'); cube(b, 0, -.4, 5, 17.6, 9, 4, 'deep')
for i, x in enumerate((-7.2, -2.4, 2.4, 7.2)):
    d = (.9, 0, 0, 1.4)[i]
    cube(b, x, 6.4 - d, 4.6, 3.8, 3.8, 7.6, 'brz', 'band')                       # the first bone of the finger, over the top
    cube(b, x, 9.6 - d, 3.6, 3.4, 3.4, 4.4, 'worn')                                # the knuckle standing up
    cube(b, x, .8 - d, 9.8, 3.8, 9.6, 3.8, 'brz', 'knuckle')                     # down the front
    cube(b, x, -5 - d * .3, 6.8, 3.6, 3.2, 6, 'deep', 'band')                    # the tip curled back under
    cube(b, x, 3.4 - d, 12, 2.2, 2.2, 1.2, 'aqua')                               # a jade stud on every finger
cube(b, -10.6, -2.2, 2, 4.4, 6.4, 8, 'brz', 'spiral'); cube(b, -8.2, -3.6, 9.4, 4.6, 5, 6, 'worn'); cube(b, -3, -4, 13, 9, 4.2, 3.6, 'brz', 'band', rot=(0, 0, -7)); cube(b, 2.6, -4.4, 13.2, 3, 3.2, 3, 'worn')      # the thumb, wrapped across the front
cube(b, 0, 6, -1.6, 13, 1.4, 7, 'deep', 'rune')                                                                                                                  # the engraved plate on the back of the hand
cube(b, 0, -.4, -7.6, 13, 9.4, 4.4, 'deep', 'line')                                                                                                              # the wrist
cube(b, 0, -1.6, -11.4, 14, 9.6, 3.4, 'brz', 'spiral'); cube(b, 0, -1.6, -9.2, 15, 10.6, 1.2, 'worn'); cube(b, 0, -1.6, -13.4, 9, 6, .8, 'deep', 'rune')          # the cuff
for s in (-1, 1): cube(b, s * 6, 3.6, -11.4, 2.6, 2.4, 2.6, 'worn', rot=(0, 45, 0))

# ---------------------------------------------------------------- one piece of the forearm, 12 long along z
model('bronze_brace'); b = bone('brace', -1, 0, 0, 0)
cube(b, 0, 0, 0, 12.6, 11, 9, 'brz', 'spiral'); cube(b, 0, 0, 0, 10, 13.4, 8, 'deep', 'vline'); cube(b, 0, 0, 0, 14.6, 8, 8, 'deep', 'line')
cube(b, 0, 0, 5.4, 15, 13.4, 1.8, 'worn'); cube(b, 0, 0, -5.4, 13, 11.4, 1.8, 'brz', 'band')
for s in (-1, 1): cube(b, 0, s * 7.2, 0, 3, 1.4, 9.6, 'worn')

# ---------------------------------------------------------------- the elbow: a shoulder of three layered plates swept back
model('bronze_elbow'); b = bone('elbow', -1, 0, 0, 0)
for k, (w, z) in enumerate(((17, 4), (15, -1), (12, -5.4))):
    cube(b, 0, 0, z, w, w * .86, 3.6, 'brz', 'spiral' if k == 0 else 'band'); cube(b, 0, 0, z + 2.2, w + 1.6, w * .86 + 1.6, 1.2, 'worn')
for a in (45, 135, 225, 315):
    c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
    cube(b, c * 9.4, s * 8.4, -5, 3, 6, 9, 'brz', 'line', rot=(0, 0, a - 90)); cube(b, c * 10.6, s * 9.6, -10.6, 1.8, 3.6, 5, 'worn', rot=(0, 0, a - 90))
cube(b, 0, 0, -8.2, 6, 6, 2.4, 'aqua')

# ---------------------------------------------------------------- the giant's shoulder the arm grows from: three lames of a pauldron over a round joint, open to +z
model('bronze_shoulder'); b = bone('shoulder', -1, 0, 0, 0)
cube(b, 0, 0, -1, 11, 11, 11, 'deep', 'spiral')
cube(b, 0, 7.4, -1, 15, 4, 14, 'brz', 'band'); cube(b, 0, 10, -1, 9, 2, 11, 'brz', 'spiral'); cube(b, 0, 12, -2, 3, 3, 9, 'worn')
for s in (-1, 1):
    for k, (x, y, a) in enumerate(((8.6, 3.6, 24), (9.8, -.6, 12), (10.4, -4.6, 4))):
        cube(b, s * x, y, -1, 3.4, 5.2, 13 - k * 1.6, 'brz', 'line' if k == 1 else 'band', rot=(0, 0, -s * a)); cube(b, s * (x + .5), y - 2.8, -1, 4, 1, 13.6 - k * 1.6, 'worn', rot=(0, 0, -s * a))
cube(b, 0, 0, -7.6, 9, 9, 2, 'worn'); cube(b, 0, 0, -8.8, 6, 6, 1, 'deep', 'rune')

# ---------------------------------------------------------------- the great gong: a disc 41 across in the xy plane, the beast mask on both sides
model('bronze_gong'); b = bone('gong', -1, 0, 0, 0)
for y, wd in ((0, 37), (6, 35), (11, 29), (15.5, 20)):
    for s in ((1,) if y == 0 else (1, -1)): cube(b, 0, s * y, 0, wd, 7.4 if y == 0 else (4.6 if y > 14 else 5.4), 2.6, 'deep', 'spiral')
for i in range(16):                                                                 # the thick rim
    a = 2 * math.pi * i / 16; c, s = math.cos(a), math.sin(a)
    cube(b, 19.2 * c, 19.2 * s, 0, 8.2, 3.8, 5.4 + (i % 2) * .3, 'worn' if i % 4 == 0 else 'brz', 'band' if i % 4 else None, rot=(0, 0, math.degrees(a) + 90))
    if i % 4 == 0: cube(b, 21.8 * c, 21.8 * s, 0, 3.4, 3.4, 4, 'worn', rot=(0, 0, math.degrees(a) + 45))
for i in range(12):                                                                 # the inner ring of relief
    a = 2 * math.pi * (i + .5) / 12; c, s = math.cos(a), math.sin(a)
    cube(b, 13.2 * c, 13.2 * s, 0, 7.2, 2.2, 4.4 + (i % 2) * .3, 'brz', None, rot=(0, 0, math.degrees(a) + 90))
    if i % 2 == 0:
        for z in (-1.9, 1.9): cube(b, 16.2 * c, 16.2 * s, z, 2.2, 2.2, 1.4, 'aqua' if i % 4 == 0 else 'worn', rot=(0, 0, math.degrees(a) + 45))
cube(b, 0, 0, 0, 16, 16, 5.6, 'brz', 'mask')                                        # the boss with its face
cube(b, 0, 9.2, 0, 12, 2.4, 6.4, 'worn', 'line')
for s in (-1, 1):
    cube(b, s * 9, 7.6, 0, 3, 7, 4.8, 'worn', rot=(0, 0, -s * 32)); cube(b, s * 11.4, 11.4, 0, 2.2, 4, 4, 'brz', rot=(0, 0, -s * 62))      # horns
    cube(b, s * 9, -2, 0, 2.4, 9, 4.6, 'brz', 'band')

# ---------------------------------------------------------------- the frame the gong hangs in: its middle is the gong's; feet at y -37
model('bronze_frame'); b = bone('frame', -1, 0, 0, 0)
for s in (-1, 1):
    cube(b, s * 26, -35, 0, 9, 4, 13, 'brz', 'band'); cube(b, s * 26, -31.6, 0, 7, 3, 9, 'worn')
    cube(b, s * 26, -4, 0, 4.6, 54, 4.6, 'deep', 'vline')
    for y in (-18, 4, 20): cube(b, s * 26, y, 0, 6.2, 2.4, 6.2, 'worn')
    cube(b, s * 26, 25, 0, 7, 5, 7, 'brz', 'mask')
    cube(b, s * 31, 29.6, 0, 8, 3.6, 4.6, 'brz', 'band', rot=(0, 0, s * 24)); cube(b, s * 35.4, 33, 0, 3, 5, 3, 'worn', rot=(0, 0, s * 8))      # the upturned ends of the beam
    cube(b, s * 26, 31.6, 0, 3.4, 3, 3.4, 'aqua', rot=(0, 45, 0))
cube(b, 0, 27.8, 0, 58, 4.4, 5.4, 'brz', 'spiral'); cube(b, 0, 30.6, 0, 40, 1.4, 6.4, 'worn')

# ---------------------------------------------------------------- the mallet: head 18 long along z (it strikes with +z), handle to -x, the head's middle at 0
model('bronze_mallet'); b = bone('mallet', -1, 0, 0, 0)
cube(b, 0, 0, 0, 13, 13, 13, 'brz', 'spiral'); cube(b, 0, 0, 0, 15.6, 9, 12, 'deep', 'line'); cube(b, 0, 0, 0, 9, 15.6, 12, 'deep', 'vline')
for s in (-1, 1): cube(b, 0, 0, s * 7.6, 15, 15, 2.6, 'worn'); cube(b, 0, 0, s * 9.6, 10, 10, 1.8, 'brz', 'rune')
cube(b, -20, 0, 0, 28, 3.4, 3.4, 'wood'); cube(b, -8.6, 0, 0, 3, 5.4, 5.4, 'worn'); cube(b, -25, 0, 0, 2.4, 4.6, 4.6, 'brz', 'band'); cube(b, -34.6, 0, 0, 3.4, 6, 6, 'worn'); cube(b, -37, 0, 0, 2, 3, 3, 'aqua')

# ---------------------------------------------------------------- a temple bell, hung at y 0: narrow crown, wide flaring mouth
model('bronze_bell'); b = bone('bell', -1, 0, 0, 0)
cube(b, 0, -1.4, 0, 3, 3.4, 2, 'worn'); cube(b, 0, -4, 0, 6.4, 2.4, 6.4, 'brz', 'band'); cube(b, 0, -9.4, 0, 8.6, 8.8, 8.6, 'brz', 'spiral')
cube(b, 0, -13.8, 0, 9.6, 1.4, 9.6, 'worn'); cube(b, 0, -15.6, 0, 11.6, 2.4, 11.6, 'brz', 'line'); cube(b, 0, -18, 0, 14.6, 2.6, 14.6, 'brz', 'band'); cube(b, 0, -19.8, 0, 17, 1.4, 17, 'worn')
cube(b, 0, -22.4, 0, 3.4, 4, 3.4, 'aqua')

# ---------------------------------------------------------------- the stamp a blow leaves in the air: eight plates of a broken ring facing +z, 40 across
model('bronze_stamp'); b = bone('stamp', -1, 0, 0, 0)
for i in range(8):
    a = 2 * math.pi * (i + .5) / 8; c, s = math.cos(a), math.sin(a); d = math.degrees(a)
    cube(b, 14 * c, 14 * s, 0, 4.6, 9.6, 2.4, 'brz', 'spiral', rot=(0, 0, d)); cube(b, 17.2 * c, 17.2 * s, 0, 2, 11, 3.2, 'worn', rot=(0, 0, d))
    cube(b, 20.4 * math.cos(a + math.pi / 8), 20.4 * math.sin(a + math.pi / 8), 0, 6, 2.6, 2, 'brz', 'line', rot=(0, 0, d + 22.5))

# ---------------------------------------------------------------- a floor tile of bronze, lifted by the sound
model('bronze_tile'); b = bone('tile', -1, 0, 0, 0)
cube(b, 0, 0, 0, 14, 2.6, 14, 'brz', 'spiral'); cube(b, 0, 1.8, 0, 6, 1.4, 6, 'deep', 'rune')

# ---------------------------------------------------------------- the little stand a bell hangs in: top at y 0, feet at y -44
model('bronze_stand'); b = bone('stand', -1, 0, 0, 0)
for s in (-1, 1):
    cube(b, s * 11.6, -42.6, 0, 5, 2.8, 8, 'brz', 'band'); cube(b, s * 11.6, -21, 0, 2.6, 42, 2.6, 'deep', 'vline'); cube(b, s * 11.6, -4, 0, 4, 2, 4, 'worn')
    cube(b, s * 15.6, 2.2, 0, 4.6, 2.4, 3, 'brz', 'band', rot=(0, 0, s * 26))
cube(b, 0, 1, 0, 27, 2.8, 3.4, 'brz', 'line'); cube(b, 0, 3.4, 0, 4, 2.4, 4, 'aqua', rot=(0, 45, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)
