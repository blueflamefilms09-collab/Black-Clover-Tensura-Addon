"""Shakudo Magic figures (own designs, cube built, Minecraft-like: black-violet lacquered alloy with gold inlay): sword guard, gold-line dragon (head and body piece), jackal, crane, kiln,
colossus fist, samurai armour pieces, cross spear, knife dart, gold cloud curl. Run: bv/bin/python -W ignore models.py out. Flying things point to +z; standing things stand on y 0 with their front to +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['lac'] = ramp('0B0712 140E20 221833 34264C 4C386C 7458A0')          # black-violet lacquer
R['edge'] = ramp('3A2A52 56407A 7C60A8 A68CD0 D2C0EE FFFFFF')         # ground edges
R['gild'] = ramp('5A3008 915A0C CC9018 F4C032 FFE46E FFF8C8')         # gold inlay
R['hot'] = ramp('8A2404 C44A08 F07C14 FFAE2A FFE060 FFF8C8')          # molten
GOLD = [R['gild'][i] for i in range(6)]
plain = L.paint
def paint(f, light):
    m = f['mat']
    if m not in ('lac', 'edge', 'gild', 'hot'): return plain(f, light)
    h, w = light.shape; g = seed(f['id']); art = f['art']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    two = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]; dent = noise(g, h, w, 4)
    v = .44 + (two - .5) * .16 + (dent - .5) * .22 + (g.random((h, w)) - .5) * .06
    top = (y < 1) | (x < 1); low = (up < 1) | (x > w - 2)
    if m == 'lac': v += .46 * top - .24 * low + .16 * np.exp(-(((x + y) % 19 - 6) / 2.2) ** 2)      # a polish glint across
    if m == 'gild': v += .18 + .30 * top - .34 * low + .14 * (((x - y) % 7) < 2)
    if m == 'edge': v += .14 + .40 * top - .2 * low + .2 * (np.abs(x - (w - 1) / 2) < 1)
    if m == 'hot': n = noise(g, h, w, 4); v = .62 + (two - .5) * .24 + (n - .5) * .6 + .2 * top; light = light * 0 + .6
    gold = np.zeros((h, w), bool)
    if art in ('inlay', 'waves') and min(h, w) >= 5:
        gold |= ((y == 1) | (up == 1) | (x == 1) | (x == w - 2)) & (min(h, w) >= 9)          # a gold frame
        if art == 'waves':
            q = 8
            for r0 in range(-1, h // (q // 2) + 2):
                cy = r0 * q // 2; cx0 = (r0 % 2) * q // 2
                for c0 in range(-1, w // q + 2):
                    d = np.hypot(x - (cx0 + c0 * q), y - cy); hit = (y <= cy) & ((np.abs(d - 3.6) < .55) | (np.abs(d - 1.5) < .5)); gold |= hit & (edge_(h, w) > 2)
        else:                                                                                 # cloud curls
            for k in range(max(1, w * h // 150)):
                cx, cy = g.integers(3, max(4, w - 3)), g.integers(3, max(4, h - 3)); d = np.hypot(x - cx, y - cy); a = np.arctan2(y - cy, x - cx)
                gold |= (np.abs(d - (1.0 + (a + math.pi) * .45)) < .55) & (edge_(h, w) > 1)
                gold |= (np.abs(y - cy - 3) < .5) & (x > cx) & (x < cx + 7) & (edge_(h, w) > 1)
    if art == 'bands': gold |= (y % 6 == 1)
    if art == 'trim': gold |= (up < 1) & (h >= 3)
    if art == 'stud' and min(h, w) >= 4:
        cx, cy = (w - 1) / 2, (h - 1) / 2; gold |= np.hypot(x - cx, y - cy) < min(h, w) * .22 + .4
    r = R[m]; k = np.clip(v + (light - .5) * .7, 0, .999) * len(r); out = r[k.astype(int)].copy()
    if gold.any():
        gk = np.clip(.66 + (light - .5) * .8 + (two - .5) * .3 + .2 * top, 0, .999) * 6; out[gold] = R['gild'][gk.astype(int)][gold]
    return np.clip(out, 0, 255)
def edge_(h, w): y, x = np.mgrid[0:h, 0:w]; return np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def aim(b, p, q, t, mat, art=None, u=None):
    """a square bar from p to q, t thick (u thick the other way)"""
    p, q = V(p), V(q); d = q - p; l = d.length; c = (p + q) / 2; u = u or t
    yaw = math.atan2(d.x, d.z); pit = -math.atan2(d.y, math.hypot(d.x, d.z))
    cube(b, c.x, c.y, c.z, t, u, l, mat, art, rot=(math.degrees(pit), math.degrees(yaw), 0), at=tuple(c))

# ---------------------------------------------------------------- the sword guard: a mokko tsuba in the xy plane, 34 across
model('shakudo_tsuba'); t = bone('tsuba', -1, 0, 0, 0)
for i in range(4):
    a = math.pi / 4 + i * math.pi / 2; c, s = math.cos(a), math.sin(a)
    cube(t, 9.2 * c, 9.2 * s, 0, 10, 10, 3.0, 'lac', 'inlay', rot=(0, 0, 45))                                   # the four lobes
    for k in range(-2, 3):
        b_ = a + k * .34; r = 15.6 - abs(k) * .9
        cube(t, r * math.cos(b_), r * math.sin(b_), 0, 3.4, 5.8, 4.2, 'gild', rot=(0, 0, math.degrees(b_)))        # the gold rim of each lobe
for i in range(4):
    a = i * math.pi / 2; c, s = math.cos(a), math.sin(a)
    cube(t, 11.2 * c, 11.2 * s, 0, 3.0, 4.4, 3.6, 'gild', rot=(0, 0, math.degrees(a)))                          # the four bridges between the lobes
    cube(t, 7.6 * c, 7.6 * s, 0, 5.4, 2.4, 2.4, 'lac', rot=(0, 0, math.degrees(a)))
    cube(t, 9.6 * math.cos(a + math.pi / 4), 9.6 * math.sin(a + math.pi / 4), 0, 3, 3, 4.4, 'gild', rot=(0, 0, 45))
for s_ in (-1, 1): cube(t, s_ * 3.6, 0, 0, 2.6, 10.4, 4.6, 'gild', 'stud'); cube(t, 0, s_ * 5.6, 0, 9.8, 2.4, 4.6, 'gild')

# ---------------------------------------------------------------- the dragon of gold line: head (jaw on a joint) and one body piece
model('shakudo_dragon'); h = bone('head', -1, 0, 0, 0); jaw = bone('jaw', h, 0, -3, 0)
cube(h, 0, 2, -1, 15, 12, 13, 'lac', 'inlay'); cube(h, 0, .6, 10, 11, 7.4, 11, 'lac', 'inlay'); cube(h, 0, 1.6, 18, 12, 8, 6, 'lac', 'trim'); cube(h, 0, 5, 10, 3.4, 1.6, 11, 'gild'); cube(h, 0, -3.6, 12, 9, 1.2, 15, 'edge')
for s_ in (-1, 1):
    cube(h, s_ * 3.8, 6.4, 19, 3, 2.4, 3, 'gild'); cube(h, s_ * 7.7, 4, 3, 1.2, 4.4, 5, 'hot'); cube(h, s_ * 6.6, 8.6, 2.6, 4, 2.6, 8, 'gild', rot=(10, s_ * 8, s_ * 14))        # nostrils, eyes, brows
    aim(h, (s_ * 4.6, 8, -2), (s_ * 8, 16, -9), 3.4, 'gild'); aim(h, (s_ * 8, 16, -9), (s_ * 8.6, 17.4, -20), 2.2, 'gild'); aim(h, (s_ * 7, 13.6, -7), (s_ * 8, 21, -8), 1.8, 'gild')  # antlers
    aim(h, (s_ * 6, 1, 20), (s_ * 13, -3, 13), 1.5, 'gild'); aim(h, (s_ * 13, -3, 13), (s_ * 14, 0, 3), 1.0, 'gild')                                                            # whiskers
    cube(h, s_ * 9, -.6, -5.6, 1.6, 8, 9, 'gild', 'waves', rot=(0, s_ * -26, 0)); cube(h, s_ * 10.6, -1.4, -10.4, 1.2, 5, 6, 'lac', 'trim', rot=(0, s_ * -30, 0))                    # cheek frills
    for z in (8, 12, 16): cube(h, s_ * 4.4, -4.8, z, 1.4, 2.6, 1.4, 'gild')
for k, (y, z) in enumerate(((10, -5), (9, -10), (7.4, -14))): cube(h, 0, y, z, 2.4, 6 - k, 3.8, 'gild', rot=(-34, 0, 0))
cube(h, 0, 1, -10, 11, 10, 7, 'lac', 'waves')
cube(jaw, 0, -7, 9, 9.4, 3.4, 18, 'lac', 'trim', rot=(13, 0, 0), at=(0, -4, 0)); cube(jaw, 0, -5.2, 8.6, 6.4, 1, 15, 'hot', rot=(13, 0, 0), at=(0, -4, 0))
for s_ in (-1, 1):
    for z in (10, 16): cube(jaw, s_ * 3.8, -4.2, z, 1.4, 3, 1.4, 'gild', rot=(13, 0, 0), at=(0, -4, 0))
cube(jaw, 0, -12.6, 9, 2, 4, 5, 'gild', rot=(34, 0, 0))

model('shakudo_scale'); s = bone('scale', -1, 0, 0, 0)
cube(s, 0, 0, 0, 9.4, 9.4, 11, 'lac'); cube(s, 0, 0, 0, 9.2, 9.2, 9.6, 'lac', rot=(0, 0, 45)); cube(s, 0, -5.8, 0, 5, 1.8, 11.2, 'gild', 'bands')
cube(s, 0, 8.2, -1.4, 1.6, 7, 4.4, 'gild', rot=(-32, 0, 0)); cube(s, 0, 7.4, -4.8, 1.2, 4.4, 3.4, 'edge', rot=(-46, 0, 0))
for s_ in (-1, 1): cube(s, s_ * 6.3, 0, 0, 1, 4.4, 4.4, 'gild', rot=(45, 0, 0))

# ---------------------------------------------------------------- Chase Jackals: a chunky hunting jackal of the alloy in Minecraft build, standing on y 0
model('shakudo_jackal'); body = bone('body', -1, 0, 16, 0); head = bone('head', body, 0, 19, 9)
legs = [bone(n, body, x, 14, z) for n, x, z in (('fr', -4.4, 7), ('fl', 4.4, 7), ('hr', -4.4, -10), ('hl', 4.4, -10))]; tail = bone('tail', body, 0, 18, -12)
cube(body, 0, 17.5, 4, 13, 12, 11, 'lac', 'inlay'); cube(body, 0, 17, -7, 10, 9.6, 12, 'lac', 'waves')
cube(body, 0, 24.4, 4, 5, 2.4, 11, 'gild'); cube(body, 0, 22.4, -7, 2.4, 1.8, 12, 'gild'); cube(body, 0, 11.6, 4, 9, 1.2, 9, 'gild')
cube(head, 0, 23, 13, 11, 10, 9, 'lac', 'inlay'); cube(head, 0, 21, 21, 6, 5, 8, 'lac', 'trim'); cube(head, 0, 22.4, 25.4, 3.4, 2.6, 1.6, 'gild'); cube(head, 0, 17.8, 20, 5, 2, 7, 'edge', rot=(10, 0, 0))
cube(head, 0, 19, 19.6, 4.4, 1, 6.4, 'hot'); cube(head, 0, 28.6, 14, 2.6, 1.4, 7, 'gild')
for s_ in (-1, 1):
    cube(head, s_ * 5.6, 24.6, 16, .9, 2.6, 3.4, 'hot'); cube(head, s_ * 3.8, 30, 11.6, 3.6, 5, 2.6, 'lac', rot=(0, 0, s_ * 10)); cube(head, s_ * 4.3, 33.4, 11.6, 2.2, 2.8, 1.8, 'gild', rot=(0, 0, s_ * 10))
    cube(head, s_ * 2.2, 18.6, 23.6, 1.2, 2.4, 1.2, 'gild')
for j, s_, z in ((legs[0], -1, 7), (legs[1], 1, 7), (legs[2], -1, -10), (legs[3], 1, -10)):
    x = s_ * 4.6
    cube(j, x, 9, z, 4.6, 12, 5, 'lac'); cube(j, x, 9.6, z, 5.4, 2, 5.8, 'gild'); cube(j, x, 1.8, z + 1, 5.2, 3.6, 6.6, 'gild')
aim(tail, (0, 19, -12), (0, 22, -20), 4.6, 'lac'); aim(tail, (0, 22, -20), (0, 27, -23), 4.0, 'lac'); aim(tail, (0, 27, -23), (0, 31, -23), 3.0, 'gild')

# ---------------------------------------------------------------- the gold crane: flies to +z, wings on joints, 52 across
model('shakudo_crane'); c = bone('body', -1, 0, 0, 0); wr = bone('wr', c, -3, 1, 1); wl = bone('wl', c, 3, 1, 1)
cube(c, 0, 0, 0, 7, 5.4, 13, 'gild', 'bands'); cube(c, 0, 1.6, -1, 5, 3, 9, 'lac', 'trim')
aim(c, (0, 1, 5), (0, 5, 12), 2.8, 'gild'); aim(c, (0, 5, 12), (0, 6, 16), 2.4, 'lac'); cube(c, 0, 6.4, 17.6, 3.6, 3.6, 4, 'gild'); cube(c, 0, 8.6, 17, 2, 1.2, 2.6, 'hot'); aim(c, (0, 6, 19), (0, 5, 26), 1.4, 'lac')
for k in (-1, 0, 1): aim(c, (k * 1.6, 0, -6), (k * 4.4, 1 - abs(k), -15 + abs(k) * 2), 2.4, 'lac' if k else 'gild', u=.9)
for s_ in (-1, 1): aim(c, (s_ * 1.6, -2.4, -5), (s_ * 1.8, -3, -19), .9, 'gild')
for j, s_ in ((wr, -1), (wl, 1)):
    cube(j, s_ * 8.5, 1, 1, 11, 1.4, 9, 'gild', 'waves'); cube(j, s_ * 17, 1, -.6, 8, 1.1, 7.4, 'gild', 'bands')
    for k in range(4): aim(j, (s_ * (19 - k * 1.2), 1, 2.6 - k * 2.4), (s_ * (27 - k * 1.8), 1, .4 - k * 3.8), 2.2, 'lac', 'trim', u=.8)
    for k in range(3): cube(j, s_ * (5 + k * 4), .8, -5 - k * .4, 3.2, .9, 4.6, 'gild' if k % 2 else 'edge')

# ---------------------------------------------------------------- the kiln: a squat furnace of the alloy with a glowing mouth on every side, 30 across, 40 high
model('shakudo_kiln'); k_ = bone('kiln', -1, 0, 0, 0)
cube(k_, 0, 2.5, 0, 30, 5, 30, 'lac', 'trim'); cube(k_, 0, 6, 0, 27, 2.4, 27, 'gild'); cube(k_, 0, 16, 0, 24, 18, 24, 'lac', 'waves'); cube(k_, 0, 26.4, 0, 28, 3, 28, 'gild', 'bands')
cube(k_, 0, 30, 0, 21, 4.4, 21, 'lac', 'inlay'); cube(k_, 0, 34, 0, 15, 4, 15, 'lac', 'inlay'); cube(k_, 0, 39, 0, 8, 7, 8, 'lac', 'bands'); cube(k_, 0, 43.4, 0, 10, 2, 10, 'gild'); cube(k_, 0, 44.8, 0, 6, 1, 6, 'hot')
for dx, dz in ((0, 1), (0, -1), (1, 0), (-1, 0)):
    q = lambda a, y, o, w, hh, d, m, art=None: cube(k_, dx * o + dz * a, y, dz * o + dx * a, w if dz else d, hh, d if dz else w, m, art)
    q(0, 13, 12.2, 11, 10, 1.2, 'hot'); q(0, 19, 12.2, 7, 2.4, 1.2, 'hot')
    for s_ in (-1, 1): q(s_ * 6.6, 14, 12.8, 2.4, 13, 1.8, 'gild'); q(s_ * 4.6, 20.4, 12.8, 2.4, 2.4, 1.8, 'gild'); q(s_ * 2, 13, 13, 1, 9, .8, 'lac')
    q(0, 21.8, 12.8, 9.4, 2.2, 1.8, 'gild'); q(0, 7.8, 13.6, 16, 1.8, 3.4, 'gild')
for x in (-13, 13):
    for z in (-13, 13): cube(k_, x, 16, z, 3.4, 20, 3.4, 'gild', 'bands'); cube(k_, x, 29.6, z, 4.6, 3.6, 4.6, 'lac', 'stud')

# ---------------------------------------------------------------- the colossus fist: comes down little finger first, fingers to +z, lowest point y 0; the hand far wider than the arm
model('shakudo_fist'); f = bone('fist', -1, 0, 0, 0)
cube(f, 0, 41, -1, 12, 14, 12, 'lac', 'waves'); cube(f, 0, 49, -1, 15, 3.4, 15, 'gild', 'bands'); cube(f, 0, 33, -1, 16, 4, 15, 'gild', 'trim'); cube(f, 0, 29.6, -1, 11, 3, 11, 'lac')
cube(f, 0, 16, -3, 24, 25, 13, 'lac', 'inlay'); cube(f, 0, 18, -10.4, 16, 17, 2.4, 'gild', 'stud'); cube(f, 0, 29, -2, 22, 2.4, 11, 'gild', 'trim')
for i in range(4):
    y = 25 - i * 6.6; w = 23 - (i == 3) * 2.4
    cube(f, -.6, y, 7.2, w, 6.0, 8, 'lac', 'trim'); cube(f, -w / 2 - .4, y, 6.4, 3.2, 5, 7, 'gild', 'stud'); cube(f, -1, y, 11.8, w - 5, 4.2, 2.2, 'gild' if i % 2 == 0 else 'edge', 'bands' if i % 2 == 0 else None)
cube(f, 9.6, 19, 13, 8, 8, 6, 'lac', 'trim', rot=(0, 0, 28)); cube(f, 4.6, 12.6, 14, 8.4, 6, 5, 'gild', 'stud', rot=(0, 0, 28))

# ---------------------------------------------------------------- samurai armour pieces, each centred on its own joint
model('shakudo_suit'); helm = bone('helm', -1, 0, 0, 0); chest = bone('chest', -1, 0, 0, 0); sr = bone('soder', -1, 0, 0, 0); sl = bone('sodel', -1, 0, 0, 0); waist = bone('waist', -1, 0, 0, 0); arm = bone('kote', -1, 0, 0, 0)
cube(helm, 0, 3, 0, 14, 7, 14, 'lac', 'inlay'); cube(helm, 0, 7.6, 0, 10, 2.6, 10, 'lac', 'trim'); cube(helm, 0, 9.6, 0, 4, 1.6, 4, 'gild'); cube(helm, 0, -1, 1, 16, 2, 16, 'gild', 'trim'); cube(helm, 0, -.6, 9.6, 12, 1.4, 4, 'lac', rot=(18, 0, 0))
cube(helm, 0, 3, 7.8, 4.6, 4.6, 1.6, 'gild', 'stud', rot=(0, 0, 45))
for s_ in (-1, 1):
    aim(helm, (s_ * 1.6, 4, 8), (s_ * 7, 9, 8.6), 2.2, 'gild'); aim(helm, (s_ * 7, 9, 8.6), (s_ * 9.4, 17, 8.4), 1.6, 'gild'); cube(helm, s_ * 8.4, -3.4, 1, 1.8, 7, 9, 'lac', 'trim', rot=(0, 0, s_ * 20))
for k in range(3): cube(helm, 0, -2.4 - k * 2.8, -7.4 - k * 1.3, 15 + k * 2.6, 3, 2, 'lac', 'trim', rot=(16, 0, 0))
cube(chest, 0, 1, 0, 15, 13, 9, 'lac', 'inlay'); cube(chest, 0, -6.6, 0, 13.4, 3, 8.4, 'gild', 'bands'); cube(chest, 0, 8.6, 0, 12, 2.4, 9.6, 'gild', 'trim')
cube(chest, 0, 2, 5.2, 6.4, 6.4, 1.6, 'gild', 'stud', rot=(0, 0, 45)); cube(chest, 0, 2, -5.2, 6.4, 6.4, 1.6, 'gild', 'stud', rot=(0, 0, 45))
for s_ in (-1, 1): cube(chest, s_ * 5.4, 9.8, 0, 3, 3, 9.8, 'lac', 'trim')
for j, s_ in ((sr, -1), (sl, 1)):
    for k in range(3): cube(j, s_ * (k * 1.8 - 1.8), 4 - k * 4.4, 0, 6.4, 3.8, 12 + k * .8, 'lac', 'trim', rot=(0, 0, s_ * -22)); cube(j, s_ * (k * 1.8 - .2), 2.2 - k * 4.4, 0, 5.6, 1.1, 12.4 + k * .8, 'gild', rot=(0, 0, s_ * -22))
    cube(j, s_ * -3, 7, 0, 7, 2.6, 12, 'gild', 'stud', rot=(0, 0, s_ * -10))
cube(waist, 0, 4.4, 0, 16, 2.8, 11, 'gild', 'stud')
for s_ in (-1, 1):
    for x in (-5.4, 0, 5.4): cube(waist, x, -1.6, s_ * 6.4, 5, 8.6, 1.6, 'lac', 'inlay', rot=(s_ * -12, 0, 0))
    cube(waist, s_ * 9, -1.6, 0, 1.6, 8.6, 8, 'lac', 'inlay', rot=(0, 0, s_ * 14))
cube(arm, 0, 1.6, 0, 6.4, 11, 6.4, 'lac', 'bands'); cube(arm, 0, 7.6, 0, 7.6, 2, 7.6, 'gild'); cube(arm, 0, -5, 0, 7.4, 3, 7.4, 'gild', 'stud'); cube(arm, 0, -8, .4, 6.4, 4, 6, 'lac', 'trim')

# ---------------------------------------------------------------- the inlaid cross spear: point to +z, 100 long
model('shakudo_spear'); sp = bone('spear', -1, 0, 0, 0)
cube(sp, 0, 0, -16, 3.2, 3.2, 62, 'lac', 'bands'); cube(sp, 0, 0, -49, 5, 5, 5, 'gild', 'stud'); cube(sp, 0, 0, 14, 5.6, 5.6, 4, 'gild', 'trim'); cube(sp, 0, 0, -34, 4.4, 4.4, 2.4, 'gild')
cube(sp, 0, 0, 19, 8, 5, 7, 'lac', 'stud')
for i, (wd, l) in enumerate(((8, 9), (6.8, 7), (5, 6), (3.2, 5), (1.6, 4))):
    z = 22 + sum((9, 7, 6, 5, 4)[:i]); cube(sp, 0, 0, z + l / 2, wd, 2.6 - i * .3, l, 'edge', 'trim'); cube(sp, 0, 0, z + l / 2, 1.4, 3.2 - i * .4, l, 'gild')
for s_ in (-1, 1):
    aim(sp, (s_ * 3, 0, 19), (s_ * 12, 0, 21), 4.4, 'edge', u=2); aim(sp, (s_ * 12, 0, 21), (s_ * 17, 0, 30), 3.4, 'edge', u=1.6); aim(sp, (s_ * 17, 0, 30), (s_ * 17.6, 0, 37), 1.8, 'gild', u=1.2); aim(sp, (s_ * 3, 0, 19), (s_ * 12, 0, 21), 1.4, 'gild', u=2.8)

# ---------------------------------------------------------------- the knife dart: point to +z, 30 long, flat
model('shakudo_knife'); kn = bone('knife', -1, 0, 0, 0)
cube(kn, 0, 0, -9, 5, 3, 11, 'gild', 'bands'); cube(kn, 0, 0, -15.4, 6.4, 3.8, 2.4, 'lac', 'stud'); cube(kn, 0, 0, -2.6, 9.4, 4, 2, 'lac', 'trim')
cube(kn, 0, 0, 4, 6, 1.8, 11, 'edge', 'trim'); cube(kn, -.7, 0, 11.4, 4.4, 1.6, 4, 'edge'); cube(kn, -1.6, 0, 14.6, 2.4, 1.4, 3, 'edge'); cube(kn, 1.2, 0, 4, 1.6, 2.4, 11, 'gild')

# ---------------------------------------------------------------- a cloud curl of gold wire and lacquer, in the xy plane
model('shakudo_cloud'); cl = bone('cloud', -1, 0, 0, 0)
prev = None
for i in range(17):
    a = math.pi * 1.5 - i * .40; r = 1.6 + i * .55; p = (r * math.cos(a), r * math.sin(a), 0)
    if prev: aim(cl, prev, p, 2.6 if i > 4 else 2.0, 'gild', u=3.2)
    prev = p
aim(cl, prev, (prev[0] - 7, prev[1] - 1.6, 0), 2.2, 'gild', u=3.0); aim(cl, (prev[0] - 7, prev[1] - 1.6, 0), (prev[0] - 14, prev[1] - .6, 0), 1.4, 'gild', u=2.0)
for x, y, s_ in ((3.4, -7.4, 6), (-3.6, -6.6, 5)): cube(cl, x, y, -.6, s_, s_ * .62, 2.2, 'lac', 'trim')

# ---------------------------------------------------------------- a small firing mouth of the same furnace, for the ring: 16 across, 22 high
model('shakudo_mouth'); mm = bone('mouth', -1, 0, 0, 0)
cube(mm, 0, 1.5, 0, 17, 3, 17, 'lac', 'trim'); cube(mm, 0, 8, 0, 13, 10, 13, 'lac', 'waves'); cube(mm, 0, 14, 0, 16, 2.4, 16, 'gild', 'bands'); cube(mm, 0, 17, 0, 9, 4, 9, 'lac', 'inlay'); cube(mm, 0, 20.4, 0, 6, 3, 6, 'gild'); cube(mm, 0, 22.4, 0, 4, 1.4, 4, 'hot')
for dx, dz in ((0, 1), (0, -1), (1, 0), (-1, 0)): cube(mm, dx * 6.8, 7, dz * 6.8, 1.2 if dx else 7, 7, 7 if dx else 1.2, 'hot')

finish(sys.argv[1], 'magic_kit_draft', 512)
