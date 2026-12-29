"""Paints the two pictures of the Runebound Scholar's attacks: the sheet of the solid things (128 big pixels, saved twice as large) and their casting sigil (white, the height is the alpha).
  python3 -B paint.py <out folder>      the drawing tools of the sigil are those of tools/followers/magic_textures.py. The cells are listed in models.py (AT)."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
sys.dont_write_bytecode = True
OUT = sys.argv[1]; HERE = os.path.dirname(os.path.abspath(__file__)); R = np.random.RandomState(7)
ramp = lambda s: [np.array([int(x[i:i + 2], 16) for i in (0, 2, 4)], float) for x in s.split()]
PLUM, GOLD, SILK, PAPER, INK, GLASS = map(ramp, ("1e0d2e 361a4c 50286a 6e3a88 8f54a6", "5e3614 97611f d39b36 f2c95e ffefae", "3c2278 5a36a6 7d55cf a582ea d8c2ff", "a5823f d2b578 ead7a4 f7e9c2 fffaea", "1c1030 33204f 4c3372 6a4c97 9478c4", "1a1028 32204c 5a3c86 9a78cc efe2ff"))
A = np.zeros((128, 128, 3)); H = np.full((128, 128), 255.)
def put(x, y, B): A[y:y + B.shape[0], x:x + B.shape[1]] = B
def flat(w, h, c, d=None, k=.12): B = np.empty((h, w, 3)); B[:] = c; d is not None and B.__setitem__(R.rand(h, w) < k, d); return B
grid = lambda w, h: np.mgrid[0:h, 0:w]
def leather(w=48, h=64):
    y, x = grid(w, h); B = flat(w, h, PLUM[2], PLUM[1], .13); e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); B[(R.rand(h, w) < .05)] = PLUM[3]
    B[e == 0] = GOLD[2]; B[e == 1] = GOLD[1]; B[e == 2] = PLUM[0]; B[e == 5] = GOLD[2]; B[e == 6] = PLUM[1]
    a, b = np.abs(x - (w - 1) / 2), np.abs(y - (h - 1) / 2); u, v = a / 17, b / 25                       # a long eight-pointed star in a lozenge
    q = u + v; B[(q < 1.0) & (q > .90)] = GOLD[2]; B[(q <= .90) & (q > .84)] = GOLD[0]; B[(q <= .84)] = PLUM[1]; r = np.hypot(a, b); B[(r > 9.2) & (r < 10.4)] = GOLD[3]
    star = np.minimum(a * 3.4 + b, a + b * 3.4); B[star < 9.5] = GOLD[2]; B[star < 7] = GOLD[3]; B[(np.abs(a - b) < .8) & (a < 6)] = GOLD[3]; B[r < 2.4] = SILK[3]; B[r < 1.2] = SILK[4]
    ca, cb = np.minimum(x, w - 1 - x) - 7, np.minimum(y, h - 1 - y) - 7; B[(ca >= 0) & (cb >= 0) & (ca + cb == 9)] = GOLD[2]; B[(ca >= 0) & (cb >= 0) & (ca + cb == 5)] = GOLD[1]; B[(ca == cb) & (ca >= 0) & (ca < 5)] = GOLD[3]; return B
put(0, 0, leather())
def inner(w=48, h=64):                                                                              # endpaper: parchment in a violet frame, combed ink
    y, x = grid(w, h); B = flat(w, h, PAPER[2], PAPER[3], .25); s = np.sin(x * .55 + 2.2 * np.sin(y * .28)) + np.sin(y * .7 + 1.6 * np.sin(x * .33)); B[s > 1.05] = SILK[3] * .5 + PAPER[2] * .5; B[s > 1.45] = SILK[2]; B[(s < -1.3)] = PAPER[1]
    e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); B[e < 4] = PLUM[2]; B[e == 0] = GOLD[1]; B[e == 3] = GOLD[2]; return B
put(48, 0, inner())
put(96, 0, np.array([GOLD[i] for i in (3, 4, 4, 3, 3, 3, 2, 2, 3, 2, 2, 2, 2, 1, 1, 1)])[:, None] * np.ones((1, 32, 1)))   # polished gold, one soft shine
B = np.array([GOLD[i] for i in (3, 2, 1, 2, 2, 3, 3, 2, 2, 3, 2, 2, 1, 1, 2, 0)])[:, None] * np.ones((1, 32, 1)); y, x = grid(32, 16); B[(np.abs(y - 7.5) + np.abs(x % 8 - 3.5) < 3.2)] = GOLD[0]; B[(np.abs(y - 7.5) + np.abs(x % 8 - 3.5) < 1.6)] = GOLD[4]; put(96, 16, B)      # chased gold
y, x = grid(16, 32); B = flat(16, 32, SILK[2], SILK[1], .08); B[:, 0] = B[:, 15] = GOLD[2]; B[:, 1] = B[:, 14] = SILK[0]; B[:, 5] = SILK[3]; B[:, 6] = SILK[3]; m = np.abs(x - 7.5) + np.abs(y % 16 - 7.5); B[(m < 4.6) & (m > 3)] = GOLD[3]; B[m < 1.6] = GOLD[4]; put(96, 32, B)      # the silk bookmark, it repeats every 16
B = flat(16, 16, PAPER[2]); B[::2] = PAPER[3]; B[::5] = PAPER[1]; B[R.rand(16, 16) < .07] = PAPER[1]; put(112, 32, B)                                                                                                      # cut pages
B = np.array([GLASS[i] for i in (3, 2, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 2, 2, 3, 1)])[None] * np.ones((16, 1, 1)); B[2:12, 4] = GLASS[4]; B[3:7, 5] = GLASS[3]; B[:2] = GLASS[2]; put(112, 48, B)      # ink behind glass
y, x = grid(16, 32); u = (x + .5) / 16; c = np.array([GOLD[1], GOLD[2], PAPER[1], PAPER[2], PAPER[3], PAPER[4]]); B = c[np.clip((u * 6 + .8 * ((x + 2 * y) % 5 == 0) + .5 * (R.rand(32, 16) - .5)).astype(int), 0, 5)]; B[(x + 2 * y) % 5 == 1] *= .93; put(0, 64, B)      # a vane: gold at the shaft, ivory outside, barbs that slant
# ---- pages. Their height is not even: a page burns along these clouds
def cloud(w, h, lo): n = sum(np.asarray(Image.fromarray((R.rand(k, k) * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC), float) / 255 * a for k, a in ((3, .5), (6, .3), (14, .2))); n = (n - n.min()) / (n.max() - n.min()); return 255 * (lo + (1 - lo) * n)
SIGNS = ("###.#.#", ".#.###.", "##..#.##", "#.#.#.###", "#.####.#", ".###.#.#.", "###..##.")
def script(B, x0, y0, x1, y1, ink, step=4, seed=1):
    r = np.random.RandomState(seed); y = y0
    while y + 3 <= y1:
        x = x0
        while x + 2 <= x1:
            if r.rand() < .84:
                g = r.rand(3, 3) < .5; g[r.randint(3)] = True; g[:, r.randint(3)] = True; g[r.randint(3), 0] = False
                for j in range(3):
                    for i in range(3):
                        if g[j, i] and x + i <= x1: B[y + j, x + i] = ink[(i + j) % len(ink)]
            x += 4
        y += step + 1
def page(w=48, h=48): B = flat(w, h, PAPER[3], PAPER[4], .2); B[R.rand(h, w) < .10] = PAPER[2]; return B
B = page(); script(B, 5, 5, 42, 42, (INK[2], INK[3])); B[4:12, 4:12] = PAPER[4]; y, x = grid(48, 48); m = np.maximum(np.abs(x - 7.5), np.abs(y - 7.5)); B[(m < 4) & (m > 3)] = GOLD[1]; B[(np.abs(x - 7.5) + np.abs(y - 7.5) < 3.2)] = GOLD[2]; put(16, 64, B); H[64:112, 16:64] = cloud(48, 48, .70)
B = page(); e = np.minimum(np.minimum(x, 47 - x), np.minimum(y, 47 - y)); B[e == 2] = GOLD[2]; B[e == 4] = GOLD[1] * .6 + PAPER[2] * .4; B[(e > 4) & (np.minimum(x, 47 - x) + np.minimum(y, 47 - y) < 13)] = PAPER[2]; B[(e > 4) & (np.minimum(x, 47 - x) + np.minimum(y, 47 - y) == 13)] = GOLD[2]; put(64, 64, B); H[64:112, 64:112] = cloud(48, 48, .70)
# ---- the paper castle and its dragon
y, x = grid(16, 32); B = flat(16, 32, PAPER[3], PAPER[4], .15); B[y % 8 == 7] = INK[4] * .6 + PAPER[1] * .4; B[(x + (y // 8 % 2) * 4) % 8 == 7] = INK[4] * .5 + PAPER[1] * .5; B[(y % 8 == 0) & ((x + (y // 8 % 2) * 4) % 8 != 7)] = PAPER[4]; put(112, 64, B)
y, x = grid(16, 16); B = flat(16, 16, SILK[1]); B[(y % 4 == 3)] = SILK[0]; B[((x + (y // 4 % 2) * 2) % 4 == 3)] = SILK[0]; B[(y % 4 == 0)] = SILK[2]; put(112, 96, B)
B = flat(16, 16, PAPER[3]); r = np.hypot(x - 7.5, np.minimum(y - 7, 0)); B[r < 6.6] = GOLD[1]; B[r < 5.6] = INK[1]; B[(r < 5.6) & (np.abs(x - 7.5) < 1)] = GOLD[2]; B[(r < 5.6) & (y == 9)] = GOLD[2]; B[14:] = GOLD[1]; put(0, 96, B)                                                     # a window
y, x = grid(16, 16); B = flat(16, 16, PAPER[3]); r = np.hypot(x - 7.5, np.minimum(y - 7, 0)); B[r < 8.2] = GOLD[2]; B[r < 7] = INK[0]; g = r < 7; B[g & (x % 3 == 0)] = GOLD[1]; B[g & (y % 4 == 2)] = GOLD[1]; put(0, 112, B)                                              # the gate with its grille
put(16, 112, flat(16, 16, PAPER[3], PAPER[4], .2))
y, x = grid(32, 16); B = flat(32, 16, SILK[1]); q = (x + (y // 4 % 2) * 4) % 8; B[(y % 4 == 3) | (q == 7)] = PLUM[1]; B[(y % 4 == 0) & (q < 6)] = SILK[3]; B[(y % 4 == 1) & (q < 6)] = SILK[2]; put(32, 112, B)                                                                       # its scales, in ink on violet paper
y, x = grid(16, 16); B = flat(16, 16, SILK[2], SILK[3], .12); B[x % 5 == 0] = PLUM[1]; B[y > 13] = GOLD[2]; put(64, 112, B)
B = flat(8, 8, GOLD[3]); B[2:7, 3:5] = INK[0]; B[1, 1] = 255; put(80, 112, B); put(88, 112, flat(8, 8, np.array((255., 255, 255)))); put(80, 120, flat(16, 8, SILK[4])); put(96, 112, flat(16, 16, INK[1], INK[0], .2))
B = np.array([GOLD[i] for i in (2, 3, 4, 3, 3, 2, 2, 3, 2, 2, 2, 1, 2, 1, 1, 0)])[None] * np.ones((16, 1, 1)); put(112, 112, B)                                                                                          # the nib
im = np.dstack([A, H]).clip(0, 255).astype(np.uint8); Image.fromarray(np.kron(im, np.ones((2, 2, 1), np.uint8))).save(os.path.join(OUT, "magic_kit_runebound.png"), optimize=True)

# ------------------------------------------------------------------ the sigil: a ring like a line that somebody has written, two rows of small script, and the one great rune (the same strokes as RuneboundMoves.RUNE)
src = open(os.path.join(HERE, *"../../../../../../tools/followers/magic_textures.py".split("/")), encoding="utf8").read(); src = src[src.index("# ---- the signs"):src.index("# heaven:")]; src = src.replace('s.save("', 'None and s.save("'); tau = 2 * np.pi
def save(name, a, size=None): a = np.round(np.clip(a, 0, 1) * 255 / 4) * 4; o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_runebound.png"), optimize=True)
exec(src)
RUNE = (((-.25, .95), (.15, .58), (-.32, -.10), (-.12, -.95)), ((-.16, -.34), (-1.0, -.62), (-1.0, .46), (-.42, .40)), ((-.10, .28), (.52, .78), (1.02, .10), (.42, -.14)), ((.42, -.14), (.02, -.34), (.48, -.98), (.95, -.66)), ((.16, .84), (.40, 1.0), (.60, .66), (.90, .90)))
bez = lambda p, u: sum(np.array(p[i]) * c for i, c in enumerate(((1 - u) ** 3, 3 * u * (1 - u) ** 2, 3 * u * u * (1 - u), u ** 3)))
HAND = [[[(-.5, .9), (-.5, -.4)], arc(.0, -.4, .5, 1.6, 4.7), [(-.9, .3), (.6, .6)]], [[(-.6, .9), (-.2, -.9)], arc(-.1, .3, .6, .2, 3.0), [(-.7, -.4), (.8, -.2)]], [arc(-.3, 0, .8, .3, 2.8), [(-.7, 0), (.7, .1)], [(.6, .9), (.6, .5)]], [[(-.8, .5), (.8, .8)], [(.1, .7), (-.5, -.9)], arc(.4, -.4, .4, 0, 4.7)], [[(0, .9), (0, -.9)], arc(-.4, .3, .4, 0, 4.6), arc(.4, -.3, .4, 3.1, 7.6)], [[(-.7, .9), (-.3, -.8), (.3, .4), (.8, -.8)], [(.3, .9), (.7, .7)]]]
s = Sigil()
s.circle(.975, 5)
for k in range(12):                                                                      # twelve pen strokes run into each other, thin, thick, thin
    a, w = tau * k / 12, tau / 12; up, lo = [], []
    for q in np.linspace(0, 1, 16): m = .895 + .035 * np.sin(q * tau); t = .004 + .026 * np.sin(q * np.pi) ** 1.6; up.append((a + q * w * 1.12, m + t)); lo.append((a + q * w * 1.12, m - t))
    s.fill(up + lo[::-1]); s.dot(a, .945, 7)
s.circle(.818, 3)
s.glyphs(20, .748, 27, HAND); s.glyphs(36, .640, 15, HAND[::-1]); s.circle(.684, 3)
s.circle(.585, 7); s.circle(.555, 3)
for st in RUNE:
    P = [bez(st, u) * .47 for u in np.linspace(0, 1, 40)]; up, lo = [], []
    for i, p in enumerate(P):
        d = P[min(i + 1, 39)] - P[max(i - 1, 0)]; d = d / max(1e-6, np.hypot(*d)); w = (.010 + .034 * abs(d[0] * .77 - d[1] * -.64)) * (.35 + .65 * np.sin(np.pi * min(1, max(0, i / 39 * .9 + .05))) ** .6); n = np.array((-d[1], d[0])); up.append(p + n * w); lo.append(p - n * w)
    s.d.polygon([(C + x * C, C - y * C) for x, y in up + lo[::-1]], fill=255)
for x, y in ((.30, .24),): s.d.polygon([(C + (x * .47 + a) * C, C - (y * .47 + b) * C) for a, b in ((0, .042), (.03, 0), (0, -.042), (-.03, 0))], fill=255)
s.save("runebound")
