"""Eyeball Magic figures: blocky floating eyes, lids, nerves, an open grimoire, stone. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'white': '9A7486 C4A6A8 DECBBE F2E6D6 FFF8EA', 'iris': '4A0008 8E0614 D4141E FF4230 FF8A4C', 'ink': '050205 0C0408 160810 24101C 38202C',
             'flesh': '3A0A1C 6A1C30 9C3248 C85866 EC8C8A', 'nerve': '46081A 7C162A B02C3C D85254 F48A7C', 'gray': '32323A 505058 74747C 98989E C0C0C2',
             'paper': 'B49A78 D4BC94 E8D6B0 F6E9CA FFF8E4', 'cover': '1C040C 3A0A18 5A1224 7C1E32 A03444', 'gold': '4A2A08 8A5510 C98A1C F0BC34 FFE070'}.items():
    R[k] = ramp(c)

_paint = L.paint
def paint(f, light):
    art = f['art']; h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; g = seed('e', f['id'])
    plain = dict(f); plain['art'] = None
    out = _paint(plain, light)
    ramp_ = R[f['mat']]; base = lambda v, push=.6: ramp_[(np.clip(v + (light - .5) * push, 0, .999) * len(ramp_)).astype(int)].copy()
    flat = lambda v: ramp_[(np.clip(v, 0, .999) * len(ramp_)).astype(int)].copy()
    if art in ('sclera', 'back'):
        v = .80 + (g.random((h, w)) - .5) * .16
        edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); v -= .08 * (edge < 1)
        out = base(v, .5)
        if min(h, w) > 2:                      # red veins that creep in from the edges, forking
            for k in range(max(1, (w + h) // (6 if art == 'back' else 9))):
                side = g.integers(4); a, b = {0: (0, g.integers(w)), 1: (h - 1, g.integers(w)), 2: (g.integers(h), 0), 3: (g.integers(h), w - 1)}[int(side)]
                a, b = int(a), int(b); da, db = (h / 2 - a), (w / 2 - b)
                for s in range(int(max(w, h) * (.55 if art == 'back' else .38))):
                    if not (0 <= a < h and 0 <= b < w): break
                    out[a, b] = (176, 26, 40) if s < 3 else (214, 88, 92)
                    if g.random() < .5: a += int(np.sign(da)) if g.random() < .7 else int(g.integers(-1, 2))
                    else: b += int(np.sign(db)) if g.random() < .7 else int(g.integers(-1, 2))
    if art == 'iris':
        r = np.maximum(np.abs(x - (w - 1) / 2) / (w / 2), np.abs(y - (h - 1) / 2) / (h / 2)); v = np.where(r > .88, .1, np.where(r > .5, .55, .74)) + (g.random((h, w)) - .5) * .22 + .12 * (y > h / 2) * (r <= .76)
        out = flat(v)
    if art == 'pupil':
        out = flat(.1 + (g.random((h, w)) - .5) * .1)
    if art == 'glint': out[:] = (255, 255, 250)
    if art == 'lid':
        v = .52 + (noise(g, h, w, 3) - .5) * .34 + (g.random((h, w)) - .5) * .12 - .20 * ((y % 3 == 2) & (noise(g, h, w, 5) > .45)) + .12 * (y < 1)
        out = base(v)
        for k in range(max(1, w // 6)):
            b = int(g.integers(w))
            for a in range(int(g.integers(1, h + 1))):
                out[a, max(0, min(w - 1, b + int(g.integers(-1, 2))))] = (120, 20, 44)
    if art == 'margin': out = base(.2 + (g.random((h, w)) - .5) * .2)
    if art == 'nerve':
        v = .55 + .26 * np.sin((x * 2.1 + y * .7)) + (g.random((h, w)) - .5) * .18; out = base(v)
    if art == 'stone':
        c = noise(g, h, w, 2); v = .48 + (c - .5) * .8 + (g.random((h, w)) - .5) * .16 - .22 * (np.abs(noise(g, h, w, 4) - .5) < .05) + .14 * (y < 1) - .14 * (y > h - 2); out = base(v)
    if art == 'page':
        v = .8 + (g.random((h, w)) - .5) * .1 - .2 * (x < 1) - .2 * (x > w - 2); out = base(v)
        if h > 6 and w > 5:
            for a in range(2, h - 2, 2):
                for b in range(1, w - 1):
                    if g.random() < .6: out[a, b] = (110, 40, 40)
    if art == 'cover':
        edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); v = .5 + (g.random((h, w)) - .5) * .2 + .2 * (edge < 1) - .2 * (edge == 1); out = base(v)
        if min(h, w) > 8: out[edge == 2] = (201, 138, 28)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def c(bn, cx, cy, cz, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(bn, cx, cy - h / 2, cz, w, h, d, mat, rot=rot, at=at, art=art)   # from its middle

def ball(body, caps=2):
    c(body, 0, 0, 0, 10, 10, 10, 'white', 'sclera')
    steps = [(5.0, 1.2, 8.0)] + ([(6.2, .8, 5.0)] if caps == 2 else [])
    for off, t, s in steps:
        m = off + t / 2
        for sx in (1, -1):
            c(body, sx * m, 0, 0, t, s, s, 'white', 'sclera'); c(body, 0, sx * m, 0, s, t, s, 'white', 'sclera')
        c(body, 0, 0, m, s, s, t, 'white', 'sclera'); c(body, 0, 0, -m, s, s, t, 'white', 'back')

def iris(gz, z):
    c(gz, 0, 0, z + .25, 7.8, 7.8, .5, 'iris', 'iris'); c(gz, 0, 0, z + .7, 4.6, 5.6, .4, 'ink', 'pupil'); c(gz, 1.7, 1.8, z + 1.0, 1.8, 1.8, .3, 'white', 'glint')

def nerve(body, n, z0):
    p = body; z = z0
    for i in range(n):
        s = (3.4, 2.5, 1.7)[i]; l = (5.0, 4.6, 4.2)[i]
        p = bone('nerve%d' % (i + 1), p, 0, 0, z)
        c(p, 0, 0, z - l / 2, s, s, l, 'nerve', 'nerve')
        if i == 0: c(p, 1.9, 1.0, z - 2.6, 1.0, 1.0, 3.4, 'nerve', 'nerve', rot=(20, -34, 0))
        z -= l - .5

# the great eye: ball, a gaze that can rove, three lengths of nerve   joints 0 body, 1 gaze, 2 3 4 nerve
model('eyeball_big'); body = bone('body', -1, 0, 0, 0); ball(body); gz = bone('gaze', body, 0, 0, 0); iris(gz, 7.0); nerve(body, 3, -6.6)
# the plain flying eye (several shown)   joints 0 body, 1 gaze, 2 3 nerve
model('eyeball_mid'); body = bone('body', -1, 0, 0, 0); ball(body, 1); gz = bone('gaze', body, 0, 0, 0); iris(gz, 6.2); nerve(body, 2, -5.8)
# the tiny eye of the swarm   joints 0 body, 1 nerve
model('eyeball_tiny'); body = bone('body', -1, 0, 0, 0); c(body, 0, 0, 0, 10, 10, 10, 'white', 'back'); c(body, 0, 0, 5.3, 8, 8, .6, 'iris', 'iris'); c(body, 0, 0, 5.9, 4.8, 5.8, .5, 'ink', 'pupil'); c(body, 1.7, 1.8, 6.3, 1.9, 1.9, .3, 'white', 'glint')
t = bone('nerve1', body, 0, 0, -5); c(t, 0, 0, -8, 3, 3, 6, 'nerve', 'nerve'); c(t, 0, 0, -13, 1.8, 1.8, 5, 'nerve', 'nerve')

# an eye with lids that open and close   joints 0 body, 1 gaze, 2 upper lid, 3 lower lid   (turn lid: upper +x closes, lower -x closes)
model('eyeball_lidded'); body = bone('body', -1, 0, 0, 0); ball(body); gz = bone('gaze', body, 0, 0, 0); iris(gz, 7.0)
up = bone('lidU', body, 0, 0, 0); lo = bone('lidD', body, 0, 0, 0)
for bn, s in ((up, 1), (lo, -1)):
    # three heights of lid from the middle to the corners: the opening is an almond, not a slot
    for x, wd, first, last in ((0, 6.4, 50, 80), (4.7, 3.0, 40, 72), (-4.7, 3.0, 40, 72), (7.0, 1.6, 22, 60), (-7.0, 1.6, 22, 60)):
        r = 8.0 if abs(x) < 6 else 7.3
        a = first + 8.0; k = 0
        while a < last + 1:
            t = math.radians(a); c(bn, x, s * r * math.sin(t), r * math.cos(t), wd, 3.4, 1.1, 'flesh', 'lid', rot=(-s * a, 0, 0)); a += 22
        t = math.radians(first - 1); c(bn, x, s * (r + .4) * math.sin(t), (r + .4) * math.cos(t), wd, 1.0, 1.2, 'flesh', 'margin', rot=(-s * (first - 1), 0, 0))

# the open grimoire the roving eyes slip out of   joints 0 spine, 1 left half, 2 right half
model('eyeball_book'); sp = bone('body', -1, 0, 0, 0)
c(sp, 0, -.4, 0, 2.0, 1.2, 14.4, 'cover', 'cover')
for s in (1, -1):
    half = bone('half%d' % s, sp, s * .6, 0, 0)
    c(half, s * 6.0, 0, 0, 11, 1.0, 14.4, 'cover', 'cover'); c(half, s * 5.6, 1.1, 0, 10, 1.4, 13, 'paper', 'page'); c(half, s * 4.6, 2.1, 0, 8, .5, 12, 'paper', 'page')
    for z in (-6.6, 6.6): c(half, s * 10.8, .1, z, 1.8, 1.4, 1.6, 'gold', 'plate')

# a chunk of stone that the gaze makes: a block with knobs
model('eyeball_stone'); s = bone('body', -1, 0, 0, 0)
c(s, 0, 0, 0, 9, 9, 9, 'gray', 'stone'); c(s, 2.4, 4.4, -1.4, 5, 3, 5, 'gray', 'stone', rot=(0, 18, 6)); c(s, -3.8, -2.2, 2.6, 4.4, 4.4, 4.4, 'gray', 'stone', rot=(10, 30, 0)); c(s, 3.6, -3, 3.2, 3.4, 3, 3.4, 'gray', 'stone', rot=(0, -20, 14))

finish(sys.argv[1], 'magic_kit_draft', 512)
