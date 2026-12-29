"""Song Magic figures (own designs, blocky): notes, a treble clef, a harp, a sleeping crescent moon, a brass trumpet, an open hymn book and piano keys.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
TAU_ = 2 * math.pi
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

sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal, noise
from PIL import Image
def voice(u, e, R):
    """a sung note: flat glossy steps, a white window high up, a hard contour between them"""
    q = e+.09*np.sin(u*4+.8)+.03*np.sin(u*15); o = np.zeros(e.shape+(3,)); o[:] = R[1]
    for lo, k in ((-.55, 2), (-.05, 3), (.56, 4), (.92, 5)): o[q > lo] = R[k]
    for at, k in ((-.55, 0), (-.05, 1)): o[np.abs(q-at) < .04] = R[k]
    o[(q > .22) & (q < .30) & (u > -.5)] = R[4]; o[(q > .40) & (q < .50) & (np.abs(u+.3) < .34)] = R[5]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, voice, '3A0830 7A1758 D8489E FF8CCB FFC9E8 FFFFFF'); s.env(1, voice, '05303E 0A5A72 1FA3B4 63DAD6 B8F6EC FFFFFF'); s.env(2, voice, '3A0830 1FA3B4 63DAD6 FF8CCB FFC9E8 FFFFFF'); s.env(3, metal, '1A2036 3E4A6C 7282A8 A8B8D8 DCE6F8 FFFFFF')
# the soap bubble: open in the middle of what it mirrors, a coloured rim and two windows of light
a = np.array(s.im); y, x = np.mgrid[0:128, 0:128]//4*4+1.5; u, e = x/64-1, 1-y/64; d = np.hypot(u, e); c = a[384:512, 256:384]
hole = (d < .60) & ~((np.abs(u+.26) < .12) & (np.abs(e-.30) < .16)) & ~((np.abs(u-.24) < .06) & (np.abs(e+.30) < .06)); c[hole] = 0; c[(d < .60) & ~hole] = 255
# written silk, 256 x 48, three kinds: rose, sea, night
note = [(0, 3), (3, 1), (5, 4), (8, 2), (11, 0), (13, 3)]
for row, tones in enumerate(('4A0C3A 9C2470 E45CAC FF96D0 FFCDEA FFF3FB 5A1244', '063844 0C6A80 2AAEBA 72E0D8 BDF7EE F4FFFC 0A4258', '0E0716 220F38 3C1C5C 5A2F84 7C4CAC FFE272 FFE9A0')):
    R = [np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float) for h in tones.split()]; h, w = 24, 128; p = np.zeros((h, w, 4)); p[..., 3] = 255; yy, xx = np.mgrid[0:h, 0:w]
    v = np.sin(xx*TAU_/64+yy*.16)+.5*np.sin(xx*TAU_/32-yy*.3+1); p[..., :3] = R[2]; p[v > .1, :3] = R[3]; p[v > .95, :3] = R[4]; p[v < -1.0, :3] = R[1]
    ink = R[6]
    for l in range(5): p[6+3*l, :, :3] = ink
    for k in range(9):
        X = 20+k*12; Y = 6+3*((k*3+1) % 5); p[Y-1:Y+2, X:X+4, :3] = ink; p[max(5, Y-9):Y, X+3, :3] = ink
        if k % 3 == 0: p[max(5, Y-9):max(5, Y-9)+2, X+3:X+7, :3] = ink
        if k % 3 == 1 and k < 8: Z = 6+3*(((k+1)*3+1) % 5); p[5:7, X+3:X+16, :3] = ink; p[5:Y, X+3, :3] = ink
    for (cx, cy) in ((8, 4), (9, 4), (10, 5), (10, 6), (9, 8), (8, 9), (7, 10), (6, 12), (6, 13), (6, 15), (7, 16), (9, 17), (11, 16), (12, 14), (11, 12), (9, 12), (8, 14), (9, 6), (9, 10), (9, 14), (9, 18), (8, 20), (7, 19)): p[cy:cy+2, cx:cx+2, :3] = ink
    G_ = [np.array(z, float) for z in ((90, 46, 6), (208, 140, 24), (255, 226, 114))]
    for y0, k in ((0, 0), (1, 2), (2, 1), (3, 0), (20, 0), (21, 2), (22, 1), (23, 0)): p[y0, :, :3] = G_[k]
    p[1, ::4, :3] = G_[1]; p[22, 2::4, :3] = G_[2]
    a[108+48*row:156+48*row, 0:256] = np.kron(p, np.ones((2, 2, 1)))
s.im = Image.fromarray(a.astype(np.uint8))
own = np.full((32, 32, 4), 255.); own[..., :3] = (90, 46, 6); own[2:30, 2:30, :3] = (208, 140, 24); own[2:20, 2:28, :3] = (244, 188, 52); own[4:8, 4:24, :3] = (255, 226, 114); own[4:6, 4:14, :3] = (255, 248, 196)   # brass
s.tiles(own); s.smear('3A0830 7A1758 FF8CCB FFC9E8 FFFFFF'); s.save()
