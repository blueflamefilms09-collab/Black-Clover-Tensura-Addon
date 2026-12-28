"""Blocky forged-steel models for Steel Magic (lances, drill, gears, rampart, coffin ...), built, lit and baked in Blender through spell_lib.
Run: python -W ignore models.py out     Weapons point along +y; things with a face have it to +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1.5                                        # pixels a unit: the whole set fits one 512 sheet
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['steel'] = ramp('10141B 1D2430 303A49 4C596C 74839A A9B7C9 E6EEF7')
R['iron'] = ramp('090B10 141821 222935 353F4F 525F73 8392A6')
R['bright'] = ramp('3A4454 5C6A7E 8796AA B2C0D2 DCE6F2 FFFFFF')
R['hot'] = ramp('7A1C06 B83A08 F06A1A FFA53C FFD884 FFF7DC FFFFFF')
R['wrap'] = ramp('140C0A 2A1812 44281A 623C26 825436')
R['quill'] = ramp('55688C 8EA2C4 C4D4EA EAF2FC FFFFFF')

# ---- forged steel: a bevel round every plate, a polished slant of light, brush strokes; 'rivet' has bright rivets along its edges
_paint = spell_lib.paint
def forged(f, light):
    if f['art'] not in ('forge', 'rivet'): return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    v = .37 + (noise(g, h, w, 9) - .5) * .18 + (grain(g, h, w, 14, 1.6) - .5) * .16
    v += .34 * (y < 1) + .15 * ((y >= 1) & (y < 2)) + .22 * (x < 1) - .30 * (up < 1) - .24 * (x >= w - 1) - .12 * ((up >= 1) & (up < 2))
    s = (x + y * 1.0) % 31; v += .27 * (s < 5) + .14 * ((s >= 8) & (s < 10))
    k = np.clip(v + (light - .5) * .62, 0, .999); ramp_ = R[f['mat']]; out = ramp_[(k * len(ramp_)).astype(int)].copy()
    if f['art'] == 'rivet' and min(w, h) >= 7:
        ys = [2, h - 4] if h >= 12 else [h // 2 - 1]
        xs = list(range(2, w - 3, 9)) + [w - 4]
        for a in ys:
            for b in xs:
                out[a:a + 2, b:b + 2] = R['bright'][3]; out[a, b] = R['bright'][5]; out[a + 1, b + 1] = R[f['mat']][1]
    return np.clip(out, 0, 255)
spell_lib.paint = forged

def stepped(b, y, w, t, mat, steps=((.82, 3), (.60, 2.6), (.40, 2.4), (.20, 2.2), (.08, 1.6)), art='forge'):
    for k, h in steps: box(b, 0, y, 0, w * k, h, t * max(.35, k), mat, art=art); y += h

# ---- a war lance (grip at y 0, point up)
model('steel_lance'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -12, 0, 4.2, 3, 4.2, 'bright', art='forge')
box(r, 0, -9, 0, 2.4, 9, 2.4, 'wrap', art='bands')
box(r, 0, 0, 0, 15, 1.8, 3, 'steel', art='forge'); box(r, 0, 0, 0, 3, 1.7, 9, 'steel', art='forge'); box(r, 0, 1.8, 0, 7, 2.2, 7, 'steel', rot=(0, 45, 0), art='forge'); box(r, 0, 4, 0, 6, 2.4, 6, 'steel', art='forge')
y = 6.4
for w, h, m in ((5, 9, 'steel'), (4.2, 9, 'steel'), (3.4, 8, 'steel'), (2.6, 6, 'steel'), (1.8, 5, 'bright'), (0.9, 4, 'bright')):
    box(r, 0, y, 0, w, h, w, m, art='forge'); y += h
for yy, w in ((15, 6), (24, 5.2), (32, 4.4)): box(r, 0, yy, 0, w, 1.4, w, 'bright', art='forge')
for s in (1, -1): box(r, s * 3.0, 6.4, 0, 1.2, 12, 1.6, 'bright', art='forge')

# ---- the Blazing Piercing Lance: very long, a wide round guard, four barbs behind a white-hot head
model('steel_piercer'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -10, 0, 2.6, 10, 2.6, 'wrap', art='bands'); box(r, 0, -13, 0, 4.4, 3, 4.4, 'bright', art='forge')
box(r, 0, 0, 0, 18, 1.6, 2.2, 'steel', art='forge'); box(r, 0, 0, 0, 2.2, 1.7, 18, 'steel', art='forge'); box(r, 0, 1.6, 0, 5.6, 2, 5.6, 'steel', rot=(0, 45, 0), art='forge')
for s in (1, -1): box(r, s * 9, 0, 0, 1.8, 5, 1.8, 'bright'); box(r, 0, 0, s * 9, 1.8, 5, 1.8, 'bright'); box(r, 0, 3.6, 0, 7, 3, 7, 'bright', art='forge')
box(r, 0, 6, 0, 3.8, 36, 3.8, 'steel', art='forge')
for s in (1, -1): box(r, s * 2.2, 8, 0, .9, 32, 1.4, 'bright'); box(r, 0, 8, s * 2.2, 1.4, 32, .9, 'bright')
for yy in (18, 30): box(r, 0, yy, 0, 5.4, 1.6, 5.4, 'bright', art='forge')
for s in (1, -1):
    box(r, s * 4.2, 36, 0, 2, 9, 1.4, 'steel', rot=(0, 0, s * 28), art='forge'); box(r, 0, 36, s * 4.2, 1.4, 9, 2, 'steel', rot=(-s * 28, 0, 0), art='forge')
box(r, 0, 42, 0, 6.6, 4, 6.6, 'bright', rot=(0, 45, 0), art='forge'); box(r, 0, 46, 0, 6, 5, 6, 'hot', art='forge')
stepped(r, 51, 6, 6, 'hot', ((.80, 4), (.60, 3.6), (.42, 3.4), (.26, 3), (.12, 3)))

# ---- the Returning Lance: a point at both ends and two swept blades in the middle
model('steel_returner'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -18, 0, 2.6, 36, 2.6, 'steel', art='forge')
box(r, 0, -4, 0, 3.6, 8, 3.6, 'wrap', art='bands')
for yy in (-13, 11): box(r, 0, yy, 0, 4.4, 2, 4.4, 'bright', art='forge')
for u in (1, -1):
    y = 18 * u
    for w, h in ((6.4, 3), (5, 3.4), (3.6, 3.4), (2.2, 3), (1, 2.6)):
        box(r, 0, y if u > 0 else y - h, 0, w, h, w * .34, 'bright', art='forge'); y += h * u
    box(r, 0, 16.4 * u - 1, 0, 8, 2, 2.6, 'steel', art='rivet')
for s in (1, -1):
    box(r, s * 6, -1.8, 0, 9, 3.6, 1.6, 'steel', art='rivet'); box(r, s * 6, -2.3, 0, 9, .8, 1.2, 'bright')
    box(r, s * 12.4, -4.6, 0, 6, 3.2, 1.4, 'bright', rot=(0, 0, -s * 30), art='forge'); box(r, s * 16.2, -8, 0, 4.4, 2.2, 1.1, 'bright', rot=(0, 0, -s * 45), art='forge')

# ---- the Violent Spiral Lance: a drill as big as a man, its flutes wound round it
model('steel_drill'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -12, 0, 3.4, 8, 3.4, 'wrap', art='bands'); box(r, 0, -4, 0, 10, 4, 10, 'bright', art='forge')
box(r, 0, 0, 0, 17, 3, 17, 'steel', art='rivet'); box(r, 0, 0, 0, 17, 2.8, 17, 'bright', rot=(0, 45, 0), art='rivet')
y, H = 3, 52
for i, (w, h) in enumerate(((19, 7), (16.6, 7), (14, 7), (11.6, 6.6), (9.2, 6), (7, 5.6), (5, 5), (3.2, 4.4), (1.6, 4))):
    box(r, 0, y, 0, w * .78, h, w * .78, 'steel', rot=(0, 26 * i, 0), art='forge'); y += h
for k in range(2):
    for i in range(30):
        t = i / 30; a = k * math.pi + t * 3.2 * math.pi; yy = 3 + t * 50; q = max(.3, 10.2 * (1 - t * .96)); s = 1 - .7 * t
        box(r, math.cos(a) * q * .84, yy, math.sin(a) * q * .84, 6.2 * s, 3.4 * s + .8, 3.4 * s, 'bright', rot=(0, 90 - math.degrees(a), -18), art='forge')
stepped(r, y, 2.4, 2.4, 'bright', ((.6, 3), (.3, 2.4)))

# ---- a saw gear (flat in x y, turns round z)
model('steel_gear'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -7, 0, 20, 14, 2.6, 'steel', art='forge'); box(r, 0, -10, 0, 14, 20, 2.5, 'steel', art='forge'); box(r, 0, -8.5, 0, 17, 17, 2.4, 'steel', rot=(0, 0, 45), art='forge')
for i in range(8):
    a = i * 45; c = (0, 0, 0)
    box(r, 0, 9, 0, 5.2, 5, 2.2, 'steel', rot=(0, 0, a), at=c, art='forge')
    box(r, -1.6, 13, 0, 3.6, 2.4, 1.6, 'bright', rot=(0, 0, a), at=c, art='forge')
    box(r, -2.8, 15, 0, 1.8, 1.8, 1.2, 'bright', rot=(0, 0, a), at=c)
for i in range(4): box(r, 0, 3.6, 0, 3.2, 4.6, 3.2, 'iron', rot=(0, 0, i * 90 + 45), at=(0, 0, 0))
box(r, 0, -3.4, 0, 6.8, 6.8, 3.8, 'bright', art='rivet'); box(r, 0, -1.6, 0, 3.2, 3.2, 4.6, 'iron')

# ---- a cannonball of hardened steel
model('steel_ball'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -5, 0, 17, 10, 10, 'steel', art='forge'); box(r, 0, -8.5, 0, 10, 17, 10, 'steel', art='forge'); box(r, 0, -5, 0, 10, 10, 17, 'steel', art='forge')
box(r, 0, -7, 0, 14, 14, 14, 'iron', art='forge')
box(r, 0, -1.4, 0, 18, 2.8, 14.6, 'bright', art='rivet'); box(r, 0, -1.4, 0, 14.6, 2.8, 18, 'bright', art='rivet')

# ---- a forged cannon (breech at y 0, muzzle up)
model('steel_barrel'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -3, 0, 6, 3, 6, 'bright', art='forge'); box(r, 0, 0, 0, 13, 9, 13, 'steel', art='rivet'); box(r, 0, 9, 0, 10.6, 16, 10.6, 'steel', art='forge'); box(r, 0, 9, 0, 10.4, 15.8, 10.4, 'steel', rot=(0, 45, 0), art='forge')
box(r, 0, .2, 0, 12.6, 8.6, 12.6, 'iron', rot=(0, 45, 0), art='forge'); box(r, 0, -5.4, 0, 3.4, 2.6, 3.4, 'bright', rot=(0, 45, 0), art='forge')
for yy, w in ((9, 14), (17, 12.4)): box(r, 0, yy, 0, w, 2.4, w, 'bright', art='rivet')
box(r, 0, 25, 0, 13.6, 5, 13.6, 'steel', art='rivet'); box(r, 0, 29, 0, 15, 2.4, 15, 'bright', art='forge'); box(r, 0, 31.4, 0, 8, .6, 8, 'hot')
for s in (1, -1): box(r, s * 8, 10, 0, 3, 4, 4, 'bright', art='forge')

# ---- a piece of the Steel Castle's wall (40 wide, its outside to +z)
def rampart(name, gate):
    model(name); r = bone('root', -1, 0, 0, 0)
    box(r, 0, 0, 0, 40, 3, 8, 'iron', art='rivet')
    box(r, 0, 3, 0, 40, 11, 4.6, 'steel', art='rivet')
    box(r, 0, 14, 0, 41, 2.4, 7, 'bright', art='forge')
    for x in (-14.6, -4.9, 4.9, 14.6): box(r, x, 16.4, 0, 6.6, 6.4, 5, 'steel', art='rivet'); box(r, x, 22.8, 0, 7.4, 1.4, 5.8, 'bright', art='forge')
    for x in (-19, 19):
        box(r, x, 0, 2.6, 4.4, 12, 3.4, 'steel', art='forge'); box(r, x, 12, 2.4, 3.6, 3, 2.6, 'bright', art='forge')
    if gate:
        box(r, 0, 3, 2.3, 14, 9, 1, 'iron'); box(r, 0, 12, 2.3, 10, 1.6, 1, 'iron')
        for x in (-4.4, -1.5, 1.5, 4.4): box(r, x, 3, 3.0, 1.2, 9, .8, 'bright', art='forge')
        for x in (-8, 8): box(r, x, 3, 2.8, 2.4, 12, 1.8, 'bright', art='rivet')
    else:
        for x in (-9.5, 9.5):
            box(r, x, 4.5, 2.6, 9, 8, 1.2, 'steel', art='rivet'); box(r, x, 6.2, 3.4, 1.4, 4.6, .8, 'bright'); box(r, x, 7.8, 3.4, 4.6, 1.4, .9, 'bright')
        box(r, 0, 3, 2.4, 2.4, 11, 1.4, 'bright', art='forge')
rampart('steel_wall', False); rampart('steel_gate', True)

model('steel_tower'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 0, 0, 16, 4, 16, 'iron', art='rivet'); box(r, 0, 4, 0, 12, 22, 12, 'steel', art='rivet'); box(r, 0, 14, 0, 13, 2, 13, 'bright', art='forge')
box(r, 0, 26, 0, 15.6, 3.4, 15.6, 'bright', art='forge')
for s in (1, -1):
    for u in (1, -1): box(r, s * 5.8, 29.4, u * 5.8, 4, 5, 4, 'steel', art='rivet')
    box(r, s * 6.1, 18, 0, .6, 6, 1.8, 'iron'); box(r, 0, 18, s * 6.1, 1.8, 6, .6, 'iron')
y = 29.4
for w, h in ((9, 4), (7, 3.6), (5, 3.4), (3.2, 3.2), (1.6, 4)): box(r, 0, y, 0, w, h, w, 'steel', art='forge'); y += h
box(r, 0, y, 0, .7, 6, .7, 'bright')

# ---- a steel gauntlet (the arm below, the knuckles up)
model('steel_fist'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -18, 0, 7.4, 13, 7.4, 'iron', art='rivet'); box(r, 0, -15, 0, 8.6, 2.2, 8.6, 'bright', art='forge'); box(r, 0, -10.4, 0, 8.6, 2.2, 8.6, 'bright', art='forge'); box(r, 0, -20, 0, 9.6, 3, 9.6, 'bright', art='forge'); box(r, 0, -19.8, 0, 9.4, 2.6, 9.4, 'steel', rot=(0, 45, 0), art='forge'); box(r, 0, -6, 0, 13, 4, 12, 'bright', art='rivet'); box(r, 0, -2, 0, 9, 2, 8, 'iron')
box(r, 0, 0, -.6, 15, 9, 9, 'steel', art='forge')
for x in (-6.3, -2.1, 2.1, 6.3):
    box(r, x, 8.4, 0, 3.0, 6, 9.4, 'steel', art='forge'); box(r, x, 13.4, 1.4, 2.6, 3, 5.6, 'bright', art='forge'); box(r, x, 16.4, 2.4, 1.6, 2.2, 1.6, 'bright', rot=(0, 45, 0))
    box(r, x, 4.4, 5.6, 2.9, 9.6, 2.8, 'steel', art='forge'); box(r, x, 2.8, 4.4, 2.6, 2.4, 4.6, 'iron')
box(r, -8.6, -.4, 3.4, 4, 7, 4.6, 'steel', rot=(0, 0, 18), art='forge'); box(r, -6, 4.6, 5.4, 6, 3.6, 3.2, 'bright', rot=(0, 0, -12), art='forge')
box(r, 0, 2, -5.6, 10, 6, 1.6, 'bright', art='rivet')

# ---- a war chariot (front +z, wheels turn round x)
model('steel_chariot'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 6, -3, 17, 2, 28, 'iron', art='rivet')
for s in (1, -1):
    box(r, s * 8.2, 8, -3, 1.8, 10, 22, 'steel', art='rivet'); box(r, s * 8.2, 18, -2, 2.6, 1.8, 20, 'bright', art='forge')
    box(r, s * 8.2, 18, 6, 2.2, 7, 6, 'steel', art='forge'); box(r, s * 8.2, 25, 7, 1.6, 4, 3, 'bright', art='forge')
    box(r, s * 6.4, 18, -15, 1.4, 17, 1.4, 'iron'); box(r, s * 6.4, 35, -15, 2.2, 3.2, 2.2, 'bright'); box(r, s * 6.4, 27, -20.5, .8, 7, 10, 'steel', art='rivet')
box(r, 0, 6, 11, 18, 17, 2.4, 'steel', art='rivet'); box(r, 0, 23, 11, 12, 4, 2.6, 'steel', art='forge'); box(r, 0, 27, 11, 6, 3, 2.8, 'bright', art='forge')
box(r, 0, 11, 12.8, 9, 8, 1.4, 'bright', rot=(0, 0, 45), art='rivet')
for x, y_, l in ((0, 7, 16), (-6.4, 7, 10), (6.4, 7, 10), (0, 17, 8)):
    box(r, x, y_, 12 + l * .3, 3.6, 3.6, l * .6, 'steel', art='forge'); box(r, x, y_ + .7, 12 + l * .75, 2.2, 2.2, l * .4, 'bright', art='forge'); box(r, x, y_ + 1.3, 12 + l * 1.05, 1, 1, l * .25, 'bright')
box(r, 0, 6.6, 0, 26, 1.8, 1.8, 'bright')
for s, n in ((1, 'wheelR'), (-1, 'wheelL')):
    w = bone(n, r, s * 12, 7.5, 0); c = (s * 12, 7.5, 0)
    for i in range(8):
        box(w, s * 12, 7.5 + 6, 0, 2.8, 2.2, 6, 'steel', rot=(i * 45, 0, 0), at=c, art='forge')
        box(w, s * 12, 7.5, 0, 1.3, 7, 1.3, 'bright', rot=(i * 45 + 22.5, 0, 0), at=c)
        box(w, s * 12.6, 7.5 + 7.6, 0, 1, 2.8, 1.5, 'bright', rot=(i * 45 + 14, 0, 0), at=c)
    box(w, s * 12.6, 5, 0, 3, 5, 5, 'bright', art='rivet'); box(w, s * 15.4, 6, 0, 3, 3, 3, 'steel', art='forge'); box(w, s * 18, 6.6, 0, 2.6, 1.8, 1.8, 'bright', art='forge'); box(w, s * 20.2, 7, 0, 2, 1, 1, 'bright')

# ---- the Steel Coffin: the lid (faces +z) and the shell behind it, two models so that they can slam shut
PLAN = ((0, 7, 11), (7, 8, 14), (15, 8, 17), (23, 8, 21), (31, 4, 18), (35, 8, 13), (43, 3, 9))
for part, s in (('steel_lid', 1), ('steel_shell', -1)):
    model(part); b = bone('root', -1, 0, 0, 0)
    for y_, h, w in PLAN:
        box(b, 0, y_, s * 3.2, w, h, 6.4, 'iron' if s < 0 else 'steel', art='rivet')
        for e in (1, -1): box(b, e * (w / 2 - .6), y_, s * 6.8, 1.6, h, 1, 'bright', art='forge')
    box(b, 0, 46, s * 3.2, 9.6, 1.2, 6.8, 'bright', art='forge'); box(b, 0, -1.2, s * 3.2, 11.8, 1.4, 6.8, 'bright', art='forge')
    for y_, w in ((12, 16), (28, 22.4)): box(b, 0, y_, s * 7.2, w, 2.8, 1.2, 'bright', art='rivet')
    for y_, w in ((12, 17), (28, 22.6)):
        for e in (1, -1): box(b, e * (w / 2 - .2), y_, s * 3.2, 1.2, 2.8, 6.6, 'bright', art='rivet')
    if s > 0:
        box(b, 0, 16, 7.0, 2.6, 16, 1.4, 'bright', art='forge'); box(b, 0, 24.6, 7.2, 10, 2.6, 1.4, 'bright', art='forge')
        box(b, 0, 36, 6.8, 9, 5.4, 1.4, 'iron', art='forge')
        for x in (-2.4, 2.4): box(b, x, 38.4, 7.6, 2.8, 1, .4, 'hot')
        for x in (-2.6, 0, 2.6): box(b, x, 36.4, 7.6, .8, 1.6, .4, 'bright')

# ---- one blade of the iron cage, in three joints that curl inward (towards -z)
model('steel_fang'); r = bone('root', -1, 0, 0, 0)
a = bone('a', r, 0, 0, 0); b = bone('b', a, 0, 17, 0); c = bone('c', b, 0, 31, 0)
box(r, 0, 0, 0, 9, 3, 6, 'iron', art='rivet')
box(a, 0, 1, 0, 5.2, 17, 2.4, 'steel', art='rivet'); box(a, 0, 1, -1.4, 2, 17, 1, 'bright', art='forge')
box(b, 0, 16, 0, 4.2, 16, 2.2, 'steel', art='rivet'); box(b, 0, 16, -1.3, 1.8, 16, 1, 'bright', art='forge')
box(c, 0, 30, 0, 3.2, 8, 1.9, 'steel', art='forge'); box(c, 0, 38, 0, 2.8, 5, 1.4, 'bright', art='forge'); box(c, 0, 43, 0, 1.2, 4, 1, 'bright')
for bb, ys in ((a, (6, 12)), (b, (21, 27)), (c, (33,))):
    for y_ in ys: box(bb, 0, y_, -3.6, 1.8, 1.8, 5, 'bright', art='forge'); box(bb, 0, y_ + .4, -6.8, .9, .9, 2, 'bright')

# ---- a restraining bar with a spear head
model('steel_bar'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 0, 0, 6, 2.4, 6, 'iron', art='rivet'); box(r, 0, 2.4, 0, 3.4, 30, 3.4, 'steel', art='forge')
for y_ in (7, 26): box(r, 0, y_, 0, 5, 2, 5, 'bright', art='forge')
box(r, 0, 32.4, 0, 5.6, 2, 5.6, 'bright', art='forge'); box(r, 0, 34.4, 0, 4, 3, 2, 'bright', art='forge'); box(r, 0, 37.4, 0, 2.6, 2.6, 1.6, 'bright', art='forge'); box(r, 0, 40, 0, 1, 2.6, 1, 'bright')

# ---- a plate of armour (outside to +z)
model('steel_plate'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -8, 1.2, 9, 17, 2, 'steel', art='rivet')
for s in (1, -1): box(r, s * 6.4, -7, 0, 4.6, 15, 1.8, 'steel', rot=(0, s * 32, 0), art='rivet'); box(r, s * 2.8, -11, 1.2, 3.6, 3, 1.8, 'steel', art='forge')
box(r, 0, -12.6, 1.2, 4.4, 3, 1.8, 'bright', art='forge'); box(r, 0, 9, 1.4, 13, 1.8, 2.4, 'bright', art='forge')
box(r, 0, -8, 2.6, 1.8, 17, .8, 'bright', art='forge'); box(r, 0, -2.6, 2.8, 5.4, 5.4, 1.2, 'bright', rot=(0, 0, 45), art='rivet')

# ---- the Thunder Arrow: a great steel arrow with two wings
model('steel_arrow'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -26, 0, 3.4, 52, 3.4, 'steel', art='forge')
for yy in (-16, 0, 16): box(r, 0, yy, 0, 5, 2, 5, 'bright', art='forge')
y = 26
for w, h, m in ((17, 3.4, 'steel'), (13.6, 3.6, 'bright'), (10.2, 3.8, 'bright'), (7, 3.8, 'bright'), (4, 3.8, 'bright'), (1.6, 3.6, 'bright')):
    box(r, 0, y, 0, w, h, max(1.2, w * .22), m, art='forge'); box(r, 0, y, 0, max(1, w * .2), h, w * .55, 'steel', art='forge'); y += h
box(r, 0, 23, 0, 7, 3, 5, 'bright', art='rivet')
for s in (1, -1):
    box(r, s * 8, 21, 0, 3, 7, 1.4, 'steel', rot=(0, 0, -s * 30), art='forge')
    box(r, s * 3.4, -28, 0, 4, 12, 1, 'bright', rot=(0, 0, s * 22), art='forge'); box(r, 0, -28, s * 3.4, 1, 12, 4, 'bright', rot=(-s * 22, 0, 0), art='forge')
for s, n in ((1, 'wingR'), (-1, 'wingL')):
    w = bone(n, r, s * 2, 8, 0)
    box(w, s * 8, 8, 0, 13, 3.6, 2, 'bright', rot=(0, 0, s * 20), art='forge'); box(w, s * 18.4, 12, 0, 10, 3, 1.8, 'bright', rot=(0, 0, s * 8), art='forge'); box(w, s * 27, 12, 0, 8, 2.4, 1.5, 'quill', rot=(0, 0, -s * 14))
    for k, (x, y_, l, a) in enumerate(((6, -2, 11, 18), (10.4, -3.4, 13, 24), (15, -3, 15, 32), (19.6, -1.6, 14, 40), (24, .4, 12, 50), (28.6, 1.4, 10, 62))):
        box(w, s * x, y_, -.1 * k, 4, l, 1, 'quill', rot=(0, 0, -s * a), art='feather' if False else None)

# ---- the launcher of the Thunder Arrow: two steel limbs out to the sides (flight along +y)
model('steel_bow'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -10, 0, 7, 18, 5, 'steel', art='rivet'); box(r, 0, 4, 0, 10, 5, 7, 'bright', art='rivet'); box(r, 0, -12, 0, 8, 3, 6, 'bright', art='forge')
for s in (1, -1):
    for x, y_, w, h, a, z in ((8, 3, 10, 5.4, -6, .6), (16, 1.4, 9, 5, -14, 2.8), (23.6, -1.4, 8.6, 4.4, -24, 5), (30.6, -5.2, 8, 3.8, -34, 5.8), (36.6, -10, 7, 3.2, -44, 4.4)):
        box(r, s * x, y_, s * z, w, h, 4.6 - x * .05, 'steel', rot=(0, 0, s * a), art='rivet'); box(r, s * x, y_ + h - .8, s * z, w * .92, 1.6, 3.6 - x * .03, 'bright', rot=(0, 0, s * a))
    box(r, s * 41, -15, s * 1.6, 3.4, 6, 3.4, 'bright', rot=(0, 0, s * 20), art='forge')

# ---- a quarrel of white-hot steel
model('steel_dart'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -10, 0, 3.2, 14, 3.2, 'hot', art='forge'); box(r, 0, 4, 0, 5, 2, 5, 'bright', art='forge')
box(r, 0, 6, 0, 8, 3.4, 8, 'hot', art='forge'); box(r, 0, 9.4, 0, 6, 3, 6, 'hot', rot=(0, 45, 0), art='forge'); stepped(r, 12.4, 5, 5, 'hot', ((.80, 3), (.52, 2.6), (.26, 2.4)))
for s in (1, -1):
    box(r, s * 3.2, -12, 0, 4, 8, 1, 'steel', rot=(0, 0, s * 24), art='forge'); box(r, 0, -12, s * 3.2, 1, 8, 4, 'steel', rot=(-s * 24, 0, 0), art='forge')

# ---- the Steel Needle: a great needle, its eye behind, the point ahead (+y)
model('steel_pin'); r = bone('root', -1, 0, 0, 0)
for s in (1, -1): box(r, s * 2.6, -22, 0, 1.8, 14, 2.2, 'bright', art='forge')
box(r, 0, -24, 0, 6.8, 2.4, 2.4, 'bright', art='forge'); box(r, 0, -8.4, 0, 6.8, 3, 2.6, 'bright', art='forge')
box(r, 0, -5.4, 0, 4.2, 20, 4.2, 'steel', art='forge'); box(r, 0, 14.6, 0, 3.4, 12, 3.4, 'bright', art='forge'); box(r, 0, 26.6, 0, 2.4, 8, 2.4, 'bright', art='forge'); box(r, 0, 34.6, 0, 1.4, 6, 1.4, 'bright', art='forge'); box(r, 0, 40.6, 0, .6, 4, .6, 'bright')
box(r, 0, -2, 0, 5.4, 2, 5.4, 'bright', art='forge')

finish(sys.argv[1], 'magic_kit_draft', 512)
