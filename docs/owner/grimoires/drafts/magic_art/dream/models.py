"""Dream Magic figures: the toy world of a sleeping witch. Blocky, own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'lamb': 'A593C8 C3B1E2 DCCEF2 F0E8FF FFFCFF', 'pink': 'C24E94 E170B0 F794C8 FFBADC FFE0F0', 'lilac': '5B44A8 7A62CC 9C86E8 BEACF8 E2D8FF',
             'sky': '2F7CC0 4EA6E0 7AC8F4 AEE4FF E0F6FF', 'mint': '1F8C74 3CB494 68D8B4 A4F0D4 DCFFF0', 'butter': 'C08A10 E8B424 FFD848 FFEC88 FFF9CC',
             'cream': 'C0A488 D8C0A2 ECDCC0 FAF0DC FFFDF4', 'plum': '14081E 281038 421C58 642C7C 8E48A4', 'night': '0C0C2C 161A48 242C6C 364494 5066BC',
             'ink': '0C0812 181022 241A32 342844 483A5C', 'white': 'C8CCE0 DEE2F0 EEF0FA FAFAFF FFFFFF', 'red': '8A0C30 B81C44 DC3460 F4607C FF98A4',
             'bear': '5A2C14 7E421E A2602E C48048 E0A268', 'gold': '5A3404 9A640A D49A18 FAC838 FFEA84 FFFBD0', 'skin': 'A0645C C4887C E0AC9C F4CCB8 FFE8DA',
             'glass': '3A8CB8 62B4D8 90D8F0 C4F2FF F4FFFF', 'wood': '3A1E16 5C3224 824C34 A86A48 CC8E66', 'choc': '24100C 3E1E14 5C2E1C 7C4428 9C603A',
             'mouth': '26000E 4A0420 780C34 A81C4C D83C68', 'grass': '1E6438 328C4C 52B464 80D880 B8F4A4'}.items():
    R[k] = ramp(c)

_paint = L.paint
def paint(f, light):
    art = f['art']; h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; g = seed('d', f['id'])
    plain = dict(f); plain['art'] = None if art in ('dots', 'stripes', 'stars', 'twist', 'puff', 'wool') else art
    out = _paint(plain, light)
    ramp_ = R[f['mat']]; base = lambda v, push=.7: ramp_[(np.clip(v + (light - .5) * push, 0, .999) * len(ramp_)).astype(int)].copy()
    if art == 'wool' and min(h, w) > 2:
        v = .68 + (np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w] - .5) * .2
        for k in range(max(1, w * h // 14)):
            a, b = int(g.integers(0, h - 1)), int(g.integers(0, w - 1)); v[a, b] += .18; v[a + 1, b + 1] -= .2
        v[0, :] += .1; v[h - 1, :] -= .14; out = base(v)
    if art == 'puff':                                 # a stuffed cushion: bright middle, seam round the edge, one tuck
        bulge = np.sin(np.pi * (x + .5) / w) * np.sin(np.pi * (y + .5) / h); edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
        v = .42 + .42 * bulge; v[edge == 1] += .22; v[edge == 0] -= .26
        if min(h, w) > 8: v -= .25 * ((np.abs(x - (w - 1) / 2) + np.abs(y - (h - 1) / 2)) < 1.6)
        out = base(v)
    if art == 'dots':
        out = base(.56 + (g.random((h, w)) - .5) * .08)
        d = ((x + (y // 5 % 2) * 2) % 5 < 2) & (y % 5 < 2); out[d] = np.clip(out[d] * .25 + np.array((255, 255, 255)) * .75, 0, 255)
    if art == 'stripes': out = base(.55 + np.where(((x + y) // 3) % 2 == 0, .3, -.14))
    if art == 'twist': out = base(.5 + .34 * np.sin((x * 1.0 + y * 1.3) * .9))
    if art == 'stars':
        out = base(.45 + (noise(g, h, w, 6) - .5) * .3 - .2 * (y > h * .8))
        for k in range(max(1, w * h // 60)):
            a, b = int(g.integers(1, max(2, h - 1))), int(g.integers(1, max(2, w - 1)))
            for da, db in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= a + da < h and 0 <= b + db < w: out[a + da, b + db] = (255, 238, 140) if (da or db) else (255, 255, 230)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

def eyes_shut(bn, y, z, gap=2.4, w=2.6):
    for s in (1, -1):
        b(bn, s * gap, y, z, w, .8, .5, 'ink'); b(bn, s * (gap + w / 2), y + .5, z, .8, .8, .5, 'ink'); b(bn, s * (gap - w / 2), y + .5, z, .8, .8, .5, 'ink')

# ---- the counted sheep: pastel wool, sleeping face, a star on its brow, a number cloth on each flank
def sheep(name, num):
    model(name); body = bone('body', -1, 0, 9, 0)
    b(body, 0, 5, 0, 12, 9, 13, 'lamb', art='wool'); b(body, 0, 14, -.5, 8.6, 2, 9, 'lamb', art='wool'); b(body, 0, 3.8, 0, 8.6, 1.4, 10, 'lamb', art='wool')
    b(body, 0, 10, -8, 4, 4, 3, 'lamb', art='wool')
    SEG = {1: ((0, 0, 1.4, 6), (-1.4, 4.4, 1.4, 1.4)), 2: ((0, 4.8, 4, 1.2), (1.4, 2.4, 1.2, 2.6), (0, 2.4, 4, 1.2), (-1.4, 0, 1.2, 2.6), (0, 0, 4, 1.2)),
           3: ((0, 4.8, 4, 1.2), (0, 2.4, 4, 1.2), (0, 0, 4, 1.2), (1.4, 0, 1.2, 6))}[num]
    for s in (1, -1):
        b(body, s * 6.4, 5.6, 0, .8, 8, 8, 'night', art='stars')
        for x, y, w, h in SEG: b(body, s * 7.0, 6.6 + y, -s * x, .5, h, w, 'butter', art='plate')
    h = bone('head', body, 0, 12, 6)
    b(h, 0, 10, 8.6, 7.4, 8, 5, 'lilac'); b(h, 0, 10.4, 11.4, 4.6, 3.4, 1.6, 'skin'); b(h, 0, 17, 8, 8.8, 3.2, 5.6, 'lamb', art='wool'); b(h, 0, 20, 7.6, 5, 1.6, 4, 'lamb', art='wool')
    eyes_shut(h, 15, 11.25, 2.0, 2.2); b(h, 0, 11.6, 12.4, 2.2, .7, .4, 'ink')
    b(h, 0, 17.6, 11, 2.6, 1, .5, 'butter'); b(h, 0, 16.8, 11, 1, 2.6, .5, 'butter')
    for s in (1, -1):
        b(h, s * 5.6, 13, 8, 3.8, 2, 1.8, 'lilac', rot=(0, 0, -s * 24)); b(h, s * 2.8, 12, 11.2, 1.6, 1.2, .5, 'pink')
        b(h, s * 5.2, 17.4, 7, 2.6, 2.4, 2.6, 'butter'); b(h, s * 6.6, 15.4, 7.4, 2.4, 2.8, 2.4, 'butter')
    for i, (x, z) in enumerate(((3.6, 4), (-3.6, 4), (3.6, -4.4), (-3.6, -4.4))):
        lg = bone('leg%d' % i, body, x, 6, z); b(lg, x, 1.6, z, 2.6, 5, 2.6, 'lilac'); b(lg, x, 0, z, 3, 1.8, 3.2, 'plum')
for n in (1, 2, 3): sheep('dream_sheep%d' % n, n)

# ---- a toy picket fence
model('dream_fence'); f = bone('body', -1, 0, 0, 0)
for x in (-7, -2.4, 2.4, 7):
    b(f, x, 0, 0, 2.2, 10, 1.6, 'white'); b(f, x, 10, 0, 2.2, 1.6, 1.6, 'pink', rot=(0, 0, 45), at=(x, 10.4, 0))
b(f, 0, 3, -.2, 18, 1.6, 1, 'pink'); b(f, 0, 7, -.2, 18, 1.6, 1, 'pink')

# ---- a crescent moon asleep, with a nightcap
model('dream_moon'); m = bone('body', -1, 0, 16, 0)
for k in range(13):
    a = math.radians(72 + 216 * k / 12); t = math.sin(math.pi * k / 12); s = 4 + 7.4 * t
    b(m, math.cos(a) * 12, 16 + math.sin(a) * 12 - s / 2, 0, s, s, 4.4 + 1.6 * t, 'butter', rot=(0, 0, math.degrees(a) + 90))
b(m, -13.6, 14.4, 2.6, 4, .9, 1.2, 'ink', rot=(0, 0, -14)); b(m, -11.8, 14.6, 2.6, .9, 1.4, 1.2, 'ink'); b(m, -10, 9.6, 2.6, 3, 1, 1.2, 'ink', rot=(0, 0, -42)); b(m, -13, 11.8, 2.8, 2, 1.6, .6, 'pink')
b(m, -15.8, 12.4, 1, 3, 3.4, 3, 'butter')
c = bone('cap', m, 4, 27, 0)
b(c, 3, 26.4, 0, 11, 2.6, 8, 'white', art='wool'); b(c, 4.4, 28.8, 0, 8.4, 3.4, 6.4, 'lilac', art='stripes', rot=(0, 0, -16))
b(c, 8, 30.6, 0, 6, 3, 4.6, 'lilac', art='stripes', rot=(0, 0, -44)); b(c, 11.6, 28.6, 0, 3.4, 5, 3, 'lilac', art='stripes', rot=(0, 0, -16))
b(c, 12, 23.6, 0, 4.6, 4.6, 4.6, 'white', art='wool', rot=(20, 20, 45))

# ---- a fat five point star
model('dream_star'); s = bone('body', -1, 0, 0, 0)
b(s, 0, -3.6, 0, 7.2, 7.2, 4.4, 'butter', art='puff'); b(s, 0, -3.6, 0, 7.2, 7.2, 4, 'butter', rot=(0, 0, 45), at=(0, 0, 0))
for k in range(5):
    a = k * 72; o = lambda x, y: (x, y, 0)
    b(s, 0, 2.6, 0, 5, 3.4, 3.4, 'butter', rot=(0, 0, a), at=(0, 0, 0)); b(s, 0, 5.8, 0, 3, 3, 2.6, 'butter', rot=(0, 0, a), at=(0, 0, 0)); b(s, 0, 8.6, 0, 1.4, 2, 1.8, 'butter', rot=(0, 0, a), at=(0, 0, 0))

# ---- a plump pillow with tasselled corners
def pillow(name, mat, trim):
    model(name); p = bone('body', -1, 0, 0, 0)
    b(p, 0, -3, 0, 14, 6, 10, mat, art='puff'); b(p, 0, -4, 0, 10, 8, 7, mat, art='puff')
    for x in (1, -1):
        for z in (1, -1):
            b(p, x * 7.4, -1.6, z * 5.2, 3, 3.2, 3, mat, rot=(0, 45, 0)); b(p, x * 9, -1.4, z * 6.6, 1.6, 2.4, 1.6, trim, rot=(0, 45, 0))
    b(p, 0, 4, 0, 2.2, 1, 2.2, trim)
pillow('dream_pillow', 'white', 'butter'); pillow('dream_pillowp', 'pink', 'white'); pillow('dream_pillowb', 'sky', 'white')

# ---- the stuffed bear: button eyes, stitched belly, a bow
model('dream_bear'); body = bone('body', -1, 0, 6, 0)
b(body, 0, 2, 0, 14, 13, 10, 'bear', art='wool'); b(body, 0, 4, 5.1, 9, 9, .6, 'cream', art='puff')
for k in range(5): b(body, 0, 5 + k * 1.7, 5.6, 1.8, .6, .3, 'ink')
h = bone('head', body, 0, 15, 0)
b(h, 0, 15.6, 0, 13, 11, 10, 'bear', art='wool'); b(h, 0, 17, 5.4, 6.4, 4.6, 2, 'cream', art='puff'); b(h, 0, 19.6, 6.5, 2.6, 1.8, .8, 'ink'); b(h, 0, 17.6, 6.45, .7, 2.2, .4, 'ink')
for x in (1, -1):
    b(h, x * 3.6, 21.4, 5.1, 2.6, 2.6, .6, 'ink'); b(h, x * 3.2, 22.6, 5.45, .9, .9, .3, 'white')
    b(h, x * 6, 25.4, 0, 4.8, 4.8, 3, 'bear', art='wool'); b(h, x * 6, 26.6, 1.6, 2.4, 2.4, .5, 'pink')
    arm = bone('arm%s' % ('R' if x > 0 else 'L'), body, x * 7, 13, 0)
    b(arm, x * 9, 5, 1.4, 5, 9.4, 5.4, 'bear', art='wool', rot=(-18, 0, x * 16), at=(x * 7, 13, 0))
    b(body, x * 6, 0, 4.6, 6, 6, 10, 'bear', art='wool', rot=(0, x * 20, 0), at=(x * 6, 3, 0)); b(body, x * 7.8, 1, 9.8, 4, 4, .6, 'cream', art='puff', rot=(0, x * 20, 0), at=(x * 6, 3, 0))
    b(body, x * 2.8, 13.4, 5.4, 4.2, 3, 1.6, 'red', rot=(0, 0, x * 14))
b(body, 0, 13.6, 5.8, 2, 2.4, 1.6, 'red')

# ---- a tiered party cake with candles
model('dream_cake'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 24, 1.2, 24, 'gold', art='plate')
b(c, 0, 1.2, 0, 19, 7, 19, 'pink', art='stripes'); b(c, 0, 8.2, 0, 20, 2, 20, 'white')
b(c, 0, 10.2, 0, 13, 6, 13, 'choc'); b(c, 0, 16.2, 0, 14, 1.8, 14, 'cream'); b(c, 0, 18, 0, 8, 4.6, 8, 'mint', art='dots'); b(c, 0, 22.6, 0, 9, 1.6, 9, 'white')
for x in (-9, -3, 3, 9):
    for z in (10, -10): b(c, x, 5.6 + (x % 2), z, 2.2, 3.2 - (x % 2), .8, 'white')
    b(c, x * 1.0, 10.2, 8.6, 2.2, 2.2, 2.2, 'red')
for x, z in ((-2.6, 2.6), (2.6, -2.6), (2.6, 2.6), (-2.6, -2.6)):
    b(c, x, 24.2, z, 1.2, 4.6, 1.2, 'sky', art='stripes'); b(c, x, 29, z, 1.6, 2.4, 1.6, 'butter', rot=(0, 45, 0)); b(c, x, 31, z, .8, 1.2, .8, 'butter')

# ---- a golden bird cage
model('dream_cage'); c = bone('body', -1, 0, 0, 0)
for k in range(14):
    a = 2 * math.pi * k / 14; x, z = math.cos(a) * 11, math.sin(a) * 11
    b(c, x, 1, z, 1.1, 22, 1.1, 'gold', art='plate')
    for q, (r, y) in enumerate(((10, 24), (7.6, 27), (4.4, 29))):
        b(c, math.cos(a) * r, y - .8, math.sin(a) * r, 1.1, 2.8, 1.1, 'gold', rot=(0, -math.degrees(a), 30 + q * 22))
    a2 = a + math.pi / 14
    for y, hh in ((0, 2), (11, 1.2), (21.6, 1.8)): b(c, math.cos(a2) * 11, y, math.sin(a2) * 11, 1.4, hh, 5.2, 'gold', art='plate', rot=(0, -math.degrees(a2), 0))
b(c, 0, 29.6, 0, 5, 2.4, 5, 'gold', art='gem'); b(c, 0, 32, 0, 1.6, 2, 1.6, 'gold')
for s in (1, -1): b(c, s * 2.2, 34, 0, 1.2, 3.6, 1.2, 'gold')
b(c, 0, 37.4, 0, 5.6, 1.2, 1.2, 'gold')
for s in (1, -1): b(c, s * 6, 0, 0, 3, 1.4, 14, 'gold', art='plate')

# ---- sweets
model('dream_candy'); c = bone('body', -1, 0, 0, 0)
b(c, 0, -3.4, 0, 8, 6.8, 6.8, 'pink', art='twist'); 
for s in (1, -1):
    b(c, s * 5.2, -1.4, 0, 2.4, 2.8, 2.8, 'white'); b(c, s * 7.6, -3.2, 0, 2.6, 6.4, 1.6, 'pink', art='twist', rot=(0, 0, 0)); b(c, s * 9.4, -2.2, 0, 1.4, 4.4, 1.2, 'white')
model('dream_candyb'); c = bone('body', -1, 0, 0, 0)
b(c, 0, -3.4, 0, 8, 6.8, 6.8, 'mint', art='dots')
for s in (1, -1): b(c, s * 5.2, -1.4, 0, 2.4, 2.8, 2.8, 'butter'); b(c, s * 7.6, -3.2, 0, 2.6, 6.4, 1.6, 'mint'); b(c, s * 9.4, -2.2, 0, 1.4, 4.4, 1.2, 'butter')
model('dream_macaron'); c = bone('body', -1, 0, 0, 0)
b(c, 0, .8, 0, 10, 2.6, 8, 'lilac', art='puff'); b(c, 0, .8, 0, 8, 2.6, 10, 'lilac', art='puff'); b(c, 0, -1, 0, 9, 1.8, 9, 'cream'); b(c, 0, -3.4, 0, 10, 2.4, 8, 'lilac'); b(c, 0, -3.4, 0, 8, 2.4, 10, 'lilac')
def lolly(name, a_, b_):
    model(name); c = bone('body', -1, 0, 0, 0)
    b(c, 0, 0, 0, 1.8, 20, 1.8, 'white')
    b(c, 0, 19, 0, 8, 12, 3, a_, art='twist'); b(c, 0, 21, 0, 12, 8, 2.8, a_, art='twist'); b(c, 0, 23, 0, 6, 4, 4, b_); b(c, 0, 24.2, 0, 2.4, 1.6, 4.8, a_)
    b(c, 3, 16.6, 1.4, 4, 2.4, 1, b_, rot=(0, 0, 20)); b(c, -3, 16.6, 1.4, 4, 2.4, 1, b_, rot=(0, 0, -20))
lolly('dream_lolly', 'pink', 'white'); lolly('dream_lollyb', 'sky', 'butter')
model('dream_cane'); c = bone('body', -1, 0, 0, 0)
for i in range(7): b(c, 0, i * 4, 0, 4, 4, 4, 'red' if i % 2 == 0 else 'white')
for i, (x, y, r) in enumerate(((1.4, 28.4, -35), (5, 30.4, -80), (8.8, 29, -130), (10.6, 25.6, -170))): b(c, x, y - 2, 0, 4, 4.4, 4, 'red' if i % 2 == 1 else 'white', rot=(0, 0, r))
model('dream_cupcake'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 10, 4, 10, 'butter', art='stripes'); b(c, 0, 4, 0, 12, 4, 12, 'butter', art='stripes'); b(c, 0, 8, 0, 14, 3.4, 14, 'pink'); b(c, 0, 11.4, 0, 10, 3, 10, 'pink', rot=(0, 20, 0)); b(c, 0, 14.4, 0, 6, 2.8, 6, 'pink', rot=(0, 45, 0)); b(c, 0, 17, 0, 3.6, 3.6, 3.6, 'red'); b(c, .6, 20.4, 0, .8, 2.6, .8, 'grass', rot=(0, 0, -20))
def flower(name, p_, c_):
    model(name); c = bone('body', -1, 0, 0, 0)
    b(c, 0, 0, 0, 1.6, 11, 1.6, 'grass')
    for s in (1, -1): b(c, s * 3, 3.6, 0, 5, 1.2, 3, 'grass', rot=(0, 0, s * 26))
    h = bone('head', c, 0, 12, 0)
    for k in range(5): b(h, 0, 13.6, 0, 5.4, 6, 1.6, p_, rot=(0, 0, k * 72), at=(0, 12.4, 0), art='puff')
    b(h, 0, 10, 1, 4.6, 4.6, 1.8, c_, art='puff'); eyes_shut(h, 12.4, 2, 1.1, 1.2)
flower('dream_flower', 'pink', 'butter'); flower('dream_flowerb', 'sky', 'white'); flower('dream_flowerc', 'lilac', 'butter')
model('dream_shroom'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 6, 9, 6, 'cream'); eyes_shut(c, 5, 3.1, 1.4, 1.6); b(c, 0, 9, 0, 17, 4, 17, 'pink', art='dots'); b(c, 0, 13, 0, 13, 3, 13, 'pink', art='dots'); b(c, 0, 16, 0, 7, 2.4, 7, 'pink', art='dots')

# ---- the witch's hat
model('dream_hat'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 30, 2, 22, 'night', art='stars'); b(c, 0, 0, 0, 22, 2, 30, 'night', art='stars')
b(c, 0, 2, 0, 17, 4, 17, 'pink', art='dots'); b(c, 0, 6, 0, 15, 6, 15, 'night', art='stars'); b(c, 1, 11.6, -.4, 11, 6, 11, 'night', art='stars', rot=(0, 0, -12))
b(c, 3.4, 16.8, -.8, 8, 6, 8, 'night', art='stars', rot=(0, 0, -30)); b(c, 7.6, 20, -1, 5.4, 6, 5.4, 'night', art='stars', rot=(0, 0, -68)); b(c, 12.4, 18.4, -1, 3.6, 5, 3.6, 'night', art='stars', rot=(0, 0, -128))
b(c, 13.6, 13, -1, 4.6, 4.6, 2.4, 'butter', rot=(0, 0, 45)); b(c, 0, 2.6, 8.8, 5, 4.6, .8, 'butter', art='gem')

# ---- a toy door in a cloud-shaped arch: two leaves that swing
model('dream_door'); c = bone('body', -1, 0, 0, 0)
for s in (1, -1):
    b(c, s * 9.6, 0, 0, 3.2, 24, 4, 'white'); b(c, s * 8, 23, 0, 5, 4, 4.2, 'white', rot=(0, 0, s * 40)); b(c, s * 4, 25.8, 0, 7, 3.4, 4, 'white', rot=(0, 0, s * 14))
    for y in (1, 9, 17): b(c, s * 10.4, y, 0, 4.4, 4.4, 4.8, 'lilac', art='puff')
    lf = bone('leaf%s' % ('R' if s > 0 else 'L'), c, s * 8, 0, 0)
    b(lf, s * 4, 0, 0, 7.8, 23, 1.6, 'pink', art='stripes'); b(lf, s * 4, 23, 0, 5, 2.4, 1.6, 'pink'); b(lf, s * 1.6, 10, 1.2, 1.4, 1.6, 1, 'gold'); b(lf, s * 4, 15, 1, 3.6, 3.6, .6, 'butter', rot=(0, 0, 45))
b(c, 0, 27.6, 0, 5.4, 5.4, 4.6, 'butter', art='puff', rot=(0, 0, 45))

# ---- the watching eye: a toy eyeball in a ring of lashes, its lids on joints
model('dream_eye'); c = bone('body', -1, 0, 0, 0)
b(c, 0, -7, 0, 24, 14, 5, 'white'); b(c, 0, -9, 0, 16, 18, 5.2, 'white'); b(c, 0, -5, 0, 28, 10, 4.6, 'white')
i = bone('iris', c, 0, 0, 2.6)
b(i, 0, -5.6, 2.8, 11.2, 11.2, .8, 'lilac', art='gem'); b(i, 0, -3, 3.4, 6, 6, .8, 'plum'); b(i, 0, -1.4, 4, 2.8, 2.8, .4, 'ink'); b(i, 2.6, 1.4, 4.2, 2.6, 2.6, .5, 'white'); b(i, -2.6, -3.2, 4.2, 1.2, 1.2, .5, 'white')
u = bone('lidU', c, 0, 0, 0)
for x, y, w, rr in ((0, 8.4, 14, 0), (10, 6.2, 9, -24), (-10, 6.2, 9, 24)):
    b(u, x, y, 1.6, w, 3.6, 7, 'pink', rot=(0, 0, rr)); b(u, x, y - 1.2, 5.2, w, 1.4, 1, 'plum', rot=(0, 0, rr), at=(x, y + 1.8, 1.6))
for x, rr in ((-11, 46), (-5.6, 18), (0, 0), (5.6, -18), (11, -46)): b(u, x, 11.4, 4, 1.6, 5.4, 1.4, 'plum', rot=(0, 0, rr), at=(x, 11, 4))
d = bone('lidD', c, 0, 0, 0)
for x, y, w, rr in ((0, -11.6, 14, 0), (10, -9.6, 9, 24), (-10, -9.6, 9, -24)): b(d, x, y, 1.6, w, 3.2, 7, 'pink', rot=(0, 0, rr))

# ---- the sleepwalker: a child's shape in a nightgown, arms out, eyes shut
model('dream_walker'); c = bone('body', -1, 0, 10, 0)
b(c, 0, 8, 0, 9, 11, 5, 'white', art='dots'); b(c, 0, 5, 0, 10.4, 5, 6.2, 'white', art='dots'); b(c, 0, 3, 0, 11.6, 2.4, 7, 'sky')
h = bone('head', c, 0, 19, 0)
b(h, 0, 19, 0, 8, 8, 8, 'skin'); eyes_shut(h, 22.4, 4.1, 2.0, 2.2); b(h, 0, 20.2, 4.1, 1.8, .8, .4, 'mouth')
b(h, 0, 26.2, -.4, 8.8, 2, 8.8, 'sky', art='stripes'); b(h, 0, 28, -1.4, 6, 3, 6, 'sky', art='stripes', rot=(-20, 0, 0)); b(h, 0, 28.4, -5.4, 3.6, 3, 5, 'sky', art='stripes', rot=(-50, 0, 0)); b(h, 0, 24.6, -8, 3.4, 3.4, 3.4, 'butter', art='puff')
b(h, 0, 21, -4.4, 8.6, 5.4, 1.2, 'choc')
for s in (1, -1):
    b(c, s * 5.8, 15, 4.6, 3, 3.2, 11, 'white', art='dots'); b(c, s * 5.8, 15.2, 11, 2.6, 2.8, 2.6, 'skin')
    lg = bone('leg%s' % ('R' if s > 0 else 'L'), c, s * 2.4, 5, 0); b(lg, s * 2.4, 0, 0, 3, 5, 3.2, 'skin'); b(lg, s * 2.4, 0, 1, 3.4, 2, 5, 'pink', art='puff')

# ---- the sleeping witch: a great head and shoulders under her hat, hands folded on a pillow
model('dream_witch'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, -1, 30, 9, 12, 'night', art='stars'); b(c, 0, 8, -1, 20, 4, 11, 'night', art='stars')
b(c, 0, -1, 8, 22, 6, 7, 'white', art='puff')
h = bone('head', c, 0, 12, 0)
b(h, 0, 11, 0, 16, 15, 12, 'skin')
b(h, 0, 23, 1, 18, 4.4, 12.6, 'lilac', art='wool'); b(h, 0, 9, -5, 22, 18, 5, 'lilac', art='wool')
for s in (1, -1):
    b(h, s * 9.4, 8, 1, 4.4, 17, 9, 'lilac', art='wool'); b(h, s * 11, 3, 2, 4, 8, 5, 'lilac', art='wool', rot=(0, 0, s * 18)); b(h, s * 4.8, 15.4, 6.2, 3.6, 2.4, .5, 'pink')
    b(h, s * 4, 19.4, 6.3, 5, 1.2, .6, 'ink'); b(h, s * 6.6, 20, 6.3, 1.2, 1.2, .6, 'ink'); b(h, s * 1.6, 20, 6.3, 1.2, 1.2, .6, 'ink'); b(h, s * 4, 18.2, 6.3, .7, 1.2, .5, 'ink'); b(h, s * 5.8, 18.6, 6.3, .7, 1.2, .5, 'ink')
    b(c, s * 5.4, 5, 10.4, 6, 4, 5, 'skin', rot=(0, s * 20, 0))
b(h, 0, 13.6, 6.3, 4.4, 1, .6, 'mouth'); b(h, 2.8, 14.2, 6.3, 1.2, 1, .6, 'mouth'); b(h, 0, 16, 6.6, 1.6, 2.2, 1, 'skin')
hat = bone('hat', h, 0, 26, 0)
b(hat, 0, 26, 0, 38, 2.4, 26, 'night', art='stars'); b(hat, 0, 26, 0, 28, 2.4, 34, 'night', art='stars')
b(hat, 0, 28.4, 0, 20, 3.6, 18, 'pink', art='dots'); b(hat, 0, 32, 0, 18, 6, 16, 'night', art='stars'); b(hat, 1.6, 37.4, 0, 13, 7, 12, 'night', art='stars', rot=(0, 0, -14))
b(hat, 5, 43.4, 0, 9, 7, 9, 'night', art='stars', rot=(0, 0, -36)); b(hat, 10.4, 46, 0, 6, 7, 6, 'night', art='stars', rot=(0, 0, -76)); b(hat, 16, 42.6, 0, 4, 7, 4, 'night', art='stars', rot=(0, 0, -140))
b(hat, 17.4, 36, 0, 6, 6, 3, 'butter', art='gem', rot=(0, 0, 45))

# ---- the bad-dream seed: a stitched plum pod with one eye and a crooked grin
model('dream_seed'); c = bone('body', -1, 0, 0, 0)
b(c, 0, -6, 0, 12, 12, 12, 'plum'); b(c, 0, -5, 0, 14, 10, 10, 'plum'); b(c, 0, -5, 0, 10, 10, 14, 'plum'); b(c, 0, -7, 0, 9, 14, 9, 'plum')
b(c, 0, -.4, 7, 6.4, 5.4, .8, 'butter'); b(c, 0, .6, 7.6, 1.6, 3.6, .5, 'ink')
for k, x in enumerate((-4, -2, 0, 2, 4)): b(c, x, -4 - (k % 2) * .9, 7.2, 2, 1.2, .6, 'white')
for y in (3, 5): b(c, 4.6, y, 6.6, 3, .7, .5, 'pink', rot=(0, 0, 30))
for s in (1, -1):
    b(c, s * 6, 5, 0, 3, 6, 3, 'plum', rot=(0, 0, -s * 40)); b(c, s * 8.6, 9, 0, 1.6, 4, 1.6, 'pink', rot=(0, 0, -s * 10))
b(c, 0, 7, 0, 2, 6, 2, 'grass', rot=(0, 0, 14)); b(c, 3, 11.6, 0, 6, 1.4, 3.4, 'grass', rot=(0, 0, 24))
# ---- a petal of the nightmare flower, toothed
model('dream_petal'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 0, 0, 6, 6, 2.4, 'plum'); b(c, 0, 5, 0, 10, 8, 2.2, 'plum'); b(c, 0, 12, .2, 8, 6, 2, 'plum'); b(c, 0, 17, .8, 5, 5, 1.8, 'plum'); b(c, 0, 21, 1.8, 2.4, 4, 1.6, 'pink')
b(c, 0, 3, 1.3, 2.4, 14, .7, 'pink')
for s in (1, -1):
    for y, x in ((6.6, 5.6), (11, 5.4), (15, 3.8)): b(c, s * x, y, 1, 1.8, 2.8, 1.2, 'white', rot=(0, 0, -s * 42))

# ---- a thought cloud, a music note, a Z, a candle
model('dream_cloud'); c = bone('body', -1, 0, 0, 0)
for x, y, z, w, h, d in ((0, -3, 0, 14, 8, 7), (-7, -3, 0, 7, 6, 6), (7.4, -3, 0, 7, 6.6, 6), (-2.4, 3, 0, 8, 5, 6), (3.6, 2.6, 0, 6, 4, 5.4), (0, -5, 0, 10, 3, 5)):
    b(c, x, y, z, w, h, d, 'white', art='puff')
model('dream_note'); c = bone('body', -1, 0, 0, 0)
for x, y in ((-3.6, 0), (4.4, 2)): b(c, x, y, 0, 5, 3.8, 2.6, 'lilac', art='puff', rot=(0, 0, 18)); b(c, x + 2, y + 2, 0, 1.2, 10, 1.6, 'lilac')
b(c, 2.4, 12.6, 0, 9.4, 2.4, 1.8, 'pink', rot=(0, 0, 14))
model('dream_zed'); c = bone('body', -1, 0, 0, 0)
b(c, 0, 6, 0, 10, 2.6, 2.6, 'sky'); b(c, 0, -.2, 0, 2.8, 9, 2.6, 'sky', rot=(0, 0, -48), at=(0, 4.3, 0)); b(c, 0, 0, 0, 10, 2.6, 2.6, 'sky')

finish(sys.argv[1], 'magic_kit_draft', 512)
