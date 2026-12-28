"""Song Magic figures (own designs, blocky): notes, a treble clef, a harp, a sleeping crescent moon, a brass trumpet, an open hymn book and piano keys.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.6

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['brass'] = ramp('5A2E06 96580C D08C18 F4BC34 FFE272 FFF8C4')
R['rosy'] = ramp('4E0A34 861C5C C0408C EE6CB8 FFA8DC FFE4F4')
R['silver'] = ramp('26304A 4C5A7C 7E8EB0 B4C4E0 E4EEFC FFFFFF')
R['wine'] = ramp('1E0416 360A28 54123E 781E58 9E3478')
R['ivory'] = ramp('6E6258 A89C8C D6CCBA F4EEDE FFFCF2 FFFFFF')
R['ebony'] = ramp('08060C 141018 221C2A 342C40 4C4060')
R['moon'] = ramp('8A5A20 C89038 F0C45C FFE08C FFF2BC FFFCE8')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light); h, w = light.shape
    if min(h, w) > 2:                                     # a pixel bevel: lit along the top and left, dark along the bottom and right
        r = R.get(f['mat'])
        if r is not None:
            out[0, :] = out[0, :] * .4 + r[-1] * .6; out[1:, 0] = out[1:, 0] * .55 + r[-2] * .45
            out[-1, :] = out[-1, :] * .45 + r[0] * .55; out[1:-1, -1] = out[1:-1, -1] * .6 + r[1] * .4
    if f['mat'] == 'ivory' and f['art'] == 'score':       # a page of music: five dark lines and note heads
        ink = np.array((96, 34, 70), float)
        for k in range(5):
            y = int(h * (.22 + .13 * k))
            if 0 < y < h - 1: out[y, 1:w - 1] = ink
        g = seed(f['id'], 'n')
        for x in range(3, w - 3, 4):
            y = int(h * (.22 + .065 * g.integers(0, 9)))
            out[max(0, y - 1):y + 1, x:x + 2] = ink; out[max(0, y - 5):y, x + 1] = ink
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='brass', art=None, rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

# ------------------------------------------------ notes: foot at y 0, about 18 high, the flat face to +z
def head(bn, x, y, mat):
    b(bn, x - .6, y, 0, 4.6, 1.2, 3.0, mat); b(bn, x - .2, y + 1.0, 0, 6.6, 2.4, 3.6, mat); b(bn, x + .4, y + 3.2, 0, 4.8, 1.3, 3.0, mat)

for colour in ('brass', 'rosy', 'silver'):
    model('song_note_' + colour); n = bone('body', -1, 0, 0, 0)
    head(n, 0, 0, colour); b(n, 2.4, 3.0, 0, 1.5, 14.6, 1.7, colour)
    b(n, 4.0, 14.6, 0, 2.2, 2.6, 1.5, colour); b(n, 5.4, 12.6, 0, 2.0, 3.2, 1.3, colour); b(n, 6.2, 9.6, 0, 1.6, 4.0, 1.1, colour); b(n, 5.4, 8.0, 0, 1.4, 2.0, 1.0, colour)

for colour in ('brass', 'rosy', 'silver'):
    model('song_beam_' + colour); n = bone('body', -1, 0, 0, 0)
    head(n, -6, 0, colour); head(n, 5, 1.6, colour)
    b(n, -3.6, 3.0, 0, 1.4, 13.4, 1.6, colour); b(n, 7.4, 4.6, 0, 1.4, 13.4, 1.6, colour)
    for k in range(4): b(n, -2.2 + k * 2.9, 14.8 + k * .45, 0, 3.2, 2.8, 1.9, colour)

# ------------------------------------------------ a treble clef bent from one bar, about 36 high, its foot at y 0
KX = [0.02, -0.26, -0.27, 0.02, 0.38, 0.46, 0.18, -0.28, -0.60, -0.58, -0.28, 0.10, 0.32, 0.26, 0.06, -0.12, -0.12, 0.00, 0.13, 0.22, 0.12, -0.14, -0.30, -0.16]
KY = [-0.40, -0.28, 0.04, 0.27, 0.12, -0.28, -0.60, -0.62, -0.26, 0.20, 0.64, 1.02, 1.46, 1.86, 2.00, 1.70, 1.20, 0.40, -0.48, -1.08, -1.42, -1.48, -1.28, -1.16]
model('song_clef'); c = bone('body', -1, 0, 0, 0)
pts = [(x * 10.0, (y + 1.5) * 10.0) for x, y in zip(KX, KY)]
for i in range(len(pts) - 1):
    (x0, y0), (x1, y1) = pts[i], pts[i + 1]
    l = math.hypot(x1 - x0, y1 - y0); t = i / (len(pts) - 2); thick = 1.5 + 1.5 * abs(math.sin(i * .55 + .4))
    mx, my = (x0 + x1) / 2, (y0 + y1) / 2
    b(c, mx, my - (l + thick * .6) / 2, (i % 2) * .12, thick, l + thick * .6, 2.4 + (i % 3) * .1, 'brass', rot=(0, 0, math.degrees(math.atan2(-(x1 - x0), y1 - y0))))
b(c, pts[-1][0] + .4, pts[-1][1] - 1.8, 0, 3.6, 3.6, 3.0, 'brass'); b(c, pts[0][0], pts[0][1] - 1.2, 0, 2.6, 2.4, 2.6, 'brass')

# ------------------------------------------------ a harp: pillar on the right, curved neck on top, slanted sound board, strings between; about 32 high
model('song_harp'); h = bone('body', -1, 0, 0, 0)
b(h, 10, 0, 0, 3.4, 30, 3.4, 'brass', 'bands'); b(h, 10, 29, 0, 5.2, 3.2, 5.2, 'brass'); b(h, 10, -1.2, 0, 5.6, 2.6, 5.6, 'brass')
for x, y in ((7, 29.6), (3.8, 28.0), (.6, 27.0), (-2.6, 27.4), (-5.8, 28.8), (-8.6, 30.0)): b(h, x, y, 0, 3.6, 3.0, 2.6, 'brass')
for k in range(7): b(h, -9.2 + k * 2.55, 27.2 - k * 4.55, 0, 4.0, 5.6, 4.0, 'brass' if k % 3 else 'rosy', rot=(0, 0, 29))
b(h, 5.8, 0, 0, 8, 2.8, 3.6, 'brass')
for x, lo in ((-6.4, 24.0), (-3.6, 19.4), (-.8, 14.6), (2.0, 9.8), (4.8, 5.0), (7.4, 2.6)): b(h, x, lo, 0, .6, 28.4 - lo, .6, 'ivory')

# ------------------------------------------------ a crescent moon that sleeps: the arc opens to +x, about 30 high, eyes shut, a soft mouth
model('song_moon'); mo = bone('body', -1, 0, 0, 0)
for i in range(17):
    a = math.radians(62 + i * (236 / 16)); w = math.sin(math.pi * (i + .6) / 17.2); r = 12.5 + 1.8 * (1 - w)
    x, y = r * math.cos(a), 15 + r * math.sin(a); s = 2.2 + 7.0 * w
    b(mo, x + (1 - w) * .5, y - 2.1, (i % 2) * .15, s, 4.2, 3.0 + 2.4 * w + (i % 3) * .1, 'moon', rot=(0, 0, math.degrees(a) - 180))
for z in (2.95, -2.95):
    b(mo, -11.0, 17.6, z, 3.4, 1.0, .5, 'wine'); b(mo, -12.6, 18.2, z, 1.0, 1.0, .5, 'wine'); b(mo, -9.4, 18.2, z, 1.0, 1.0, .5, 'wine')
    b(mo, -10.2, 11.0, z, 2.2, 1.2, .5, 'wine'); b(mo, -12.6, 13.6, z, 2.0, 1.8, .4, 'rosy')

# ------------------------------------------------ a brass trumpet lying along +z: mouth piece at z 0, the square bell at z 30, about its own middle at y 0
model('song_horn'); ho = bone('body', -1, 0, 0, 0)
b(ho, 0, -1.6, 1.0, 3.2, 3.2, 2.0); b(ho, 0, -1.0, 9, 2.0, 2.0, 16); b(ho, 0, -1.6, 17.5, 3.2, 3.2, 2.4); b(ho, 0, -2.4, 20.5, 4.8, 4.8, 3.8); b(ho, 0, -3.6, 24.2, 7.2, 7.2, 3.8); b(ho, 0, -5.4, 27.6, 10.8, 10.8, 3.2)
b(ho, 0, -6.6, 29.6, 13.2, 13.2, 1.4); b(ho, 0, -4.4, 30.5, 8.8, 8.8, .5, 'wine')
for k in range(3): b(ho, 0, 0, 7 + 3.0 * k, 1.9, 4.6, 1.9); b(ho, 0, 4.4, 7 + 3.0 * k, 2.4, 1.4, 2.4, 'ivory')
b(ho, 0, -3.6, 10, 1.4, 1.4, 14); b(ho, 0, -3.6, 3.4, 1.4, 3.2, 1.4); b(ho, 0, -3.6, 16.6, 1.4, 3.2, 1.4)

# ------------------------------------------------ an open hymn book lying open towards +z (stands upright), two halves that hinge at the middle
model('song_book'); bk = bone('body', -1, 0, 0, 0)
lf = bone('left', bk, 0, 8, 0); rt = bone('right', bk, 0, 8, 0)
for s, j in ((-1, lf), (1, rt)):
    b(j, s * 8.4, -.6, -1.4, 16.8, 18.4, 1.6, 'wine'); b(j, s * 7.8, .4, -.3, 15.4, 16.2, 1.0, 'ivory'); b(j, s * 7.6, 1.0, .5, 14.6, 15.2, .7, 'ivory', 'score')
    for y in (-.6, 15.8): b(j, s * 15.6, y, -1.0, 2.6, 2.0, 2.2, 'brass')
b(bk, 0, -1.0, -1.6, 2.2, 19.2, 2.2, 'brass'); b(bk, 1.2, -5.0, .6, 1.4, 5.0, .6, 'rosy')

# ------------------------------------------------ piano keys, lying along +z, a white and a black one
model('song_key'); k_ = bone('body', -1, 0, 0, 0); b(k_, 0, 0, 0, 4, 3, 14, 'ivory'); b(k_, 0, -1.2, 0, 4.2, 1.2, 14.2, 'brass')
model('song_ebony'); k_ = bone('body', -1, 0, 0, 0); b(k_, 0, 0, 0, 2.6, 2.6, 8.4, 'ebony')

finish(sys.argv[1], 'magic_kit_draft', 512)
