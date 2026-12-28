"""Paints the two pictures of the Shadow Ronin's attacks: the sheet of the solid things (128 big pixels, saved twice as large) and their casting sigil (white, the height is the alpha).
  python3 -B paint.py <out folder>      the cells are listed in models.py (AT); the drawing tools of the sigil are those of tools/followers/magic_textures.py"""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
sys.dont_write_bytecode = True
OUT = sys.argv[1]; HERE = os.path.dirname(os.path.abspath(__file__)); R = np.random.RandomState(11)
ramp = lambda s: [np.array([int(x[i:i + 2], 16) for i in (0, 2, 4)], float) for x in s.split()]
BONE, GOLD, RED, INK, GREEN, PALE, STEEL, PAPER, STRAW = map(ramp, ("8a7a68 b3a48e d6c9b0 efe5cd fffaea", "5e3a14 97641f d39b36 f2c95e fff0b4", "3a0a10 641018 8f1a20 b8302c dc5a44", "0c0810 17101c 251826 3a2636 5a3a48", "16301c 24482a 366a36 55904a 86b868", "b09a58 d6c488 efe4b4 fbf6d8 ffffff", "3c3c48 6e7080 a4a8b4 d8dade ffffff", "b8b0a4 dcd6cc f2eee6 ffffff ffffff", "6e5228 9a7a40 c4a45c e2c884 f6e6b4"))
A = np.zeros((128, 128, 3)); H = np.full((128, 128), 255.)
def put(x, y, B, a=None): A[y:y + B.shape[0], x:x + B.shape[1]] = B; a is not None and H.__setitem__((slice(y, y + B.shape[0]), slice(x, x + B.shape[1])), np.where(a, 255., 0.))
def flat(w, h, c, d=None, k=.12): B = np.empty((h, w, 3)); B[:] = c; d is not None and B.__setitem__(R.rand(h, w) < k, d); return B
grid = lambda w, h: np.mgrid[0:h, 0:w]
def walk(B, x, y, n, c, down=True):                             # a crack that wanders
    for _ in range(n):
        if 0 <= x < B.shape[1] and 0 <= y < B.shape[0]: B[y, x] = c
        x += R.randint(-1, 2); y += 1 if down else R.randint(0, 2)
# bone-white lacquer: worn, a few hair cracks, darker in the hollows
y, x = grid(32, 32); B = flat(32, 32, BONE[3], BONE[4], .18); B[(np.sin(x * .5 + y * .23) + np.sin(y * .41 - x * .2)) > 1.25] = BONE[4]; B[(np.sin(x * .33 - y * .37) + np.sin(y * .29 + 1)) < -1.35] = BONE[2]
for i in range(4): walk(B, R.randint(3, 28), R.randint(0, 20), 9, BONE[1])
put(0, 0, B)
put(32, 0, flat(16, 16, INK[2], INK[1], .25))                                                                                # the hollow behind the mask
put(48, 0, np.array([GOLD[i] for i in (3, 4, 4, 3, 3, 2, 3, 2, 2, 2, 1, 2, 1, 1, 1, 0)])[:, None] * np.ones((1, 16, 1)))     # polished gold
y, x = grid(32, 32); B = flat(32, 32, RED[2], RED[3], .10); B[(x + (y // 11) * 3) % 9 == 0] = RED[1]; B[R.rand(32, 32) < .05] = RED[1]; B[x % 9 == 4] = RED[3]
for i in range(5): u, v = R.randint(0, 29), R.randint(0, 28); B[v:v + 4, u] = STRAW[0]; B[v + 1:v + 3, u + 1] = STRAW[1]     # the wood shows through
put(64, 0, B)
y, x = grid(32, 16); B = flat(32, 16, INK[1], INK[2], .15); B[y == 3] = INK[4]; B[y == 4] = INK[3]; B[y > 12] = INK[0]; put(96, 0, B)       # black lacquer with one shine
y, x = grid(32, 8); B = np.array(STRAW)[1 + ((x + y * 2) % 8 // 3) % 4]; B[(x + y * 2) % 8 == 0] = STRAW[0]; put(96, 16, B)                 # straw rope
put(96, 24, flat(16, 8, PAPER[2], PAPER[1], .06)); put(112, 24, flat(16, 8, RED[3], RED[2], .2))
y, x = grid(16, 32); B = np.array([GREEN[i] for i in (1, 2, 3, 3, 4, 3, 2, 2, 1, 2, 3, 4, 3, 2, 2, 1)])[None] * np.ones((32, 1, 1)); B[R.rand(32, 16) < .06] = GREEN[1]; B[28:30] = GREEN[4]; B[30:] = GREEN[0]; B[27] = PALE[1] * .7 + GREEN[3] * .3; B[:2] = GREEN[1]; put(0, 32, B)      # one length of bamboo, its knot below
y, x = grid(16, 16); r = np.hypot(x - 7.5, y - 7.5); B = flat(16, 16, PALE[3]); B[r > 5.5] = PALE[2]; B[r > 7] = GREEN[3]; B[r < 3] = PALE[1]; B[r < 1.8] = PALE[0]; put(16, 32, B)                                                        # the clean cut
y, x = grid(32, 16); a = np.abs(y - 7.5) < 7.5 * np.sin(np.pi * np.clip((x + .5) / 32, 0, 1) ** .75) ** .9; B = flat(32, 16, GREEN[2], GREEN[3], .15); B[np.abs(y - 7.5) < 1] = GREEN[4]; B[(y + x // 3) % 5 == 0] = GREEN[1]; B[y > 10] = GREEN[1]; put(32, 32, B, a)          # a long leaf, stalk at the left
y, x = grid(32, 16); u = (x + .5) / 32; w = 7.5 * np.sin(np.pi * np.clip(.10 + .9 * u, 0, 1)) ** .7 * (1 - .15 * ((x // 2) % 2)); a = np.abs(y - 7.5) < w; B = flat(32, 16, np.array((214., 26, 30)), np.array((236., 52, 40)), .2); B[np.abs(y - 7.5) < 1] = np.array((255., 128, 84)); B[np.abs(y - 7.5) > w - 1.6] = np.array((255., 88, 62)); B[x < 5] = np.array((132., 14, 26)); put(64, 32, B, a)      # a petal with a curled edge, root at the left
y, x = grid(32, 16); a = np.zeros((16, 32), bool); B = flat(32, 16, np.array((244., 60, 48)))
for y0, bend, n in ((3, -2.2, 30), (7.5, .4, 32), (12, 2.4, 29)):                                                             # three threads with a dust-bearing tip
    for i in range(n): v = int(round(y0 + bend * (i / 31) ** 2)); a[v, i] = True; B[v, i] = (255, 132, 96) if i > 20 else (226, 40, 40)
    v = int(round(y0 + bend * ((n - 1) / 31) ** 2)); a[max(0, v - 1):v + 2, n - 2:n] = True; B[max(0, v - 1):v + 2, n - 2:n] = (255, 214, 120)
put(64, 48, B, a)
B = np.array([GREEN[0], INK[2], GREEN[1], GREEN[2], GREEN[1], GREEN[0], INK[1], INK[1]])[None] * np.ones((16, 1, 1)); put(16, 48, B)
y, x = grid(8, 8); r = np.hypot(x - 3.5, y - 3.5); B = flat(8, 8, np.array((255., 40, 30))); B[r < 2.3] = (255, 150, 90); B[r < 1.2] = (255, 240, 200); put(24, 48, B); put(24, 56, flat(8, 8, INK[0], INK[1], .3))
# the great shadow: ink wash with a few dry strokes of dark red in the folds
y, x = grid(64, 64); B = flat(64, 64, INK[1], INK[0], .25); s = np.sin(x * .42 + 1.5 * np.sin(y * .07)) + .6 * np.sin(x * .17 - y * .05); B[s > 1.15] = INK[3]; B[s > 1.42] = RED[1]; B[s < -1.2] = INK[0]; B[(s > 1.42) & (R.rand(64, 64) < .35)] = RED[2]; put(0, 64, B)
y, x = grid(64, 16); B = flat(64, 16, STEEL[2]); w = 8 + 1.6 * np.sin(x * .55) + .9 * np.sin(x * 1.3); B[y < 3] = STEEL[0]; B[(y >= 3) & (y < 5)] = STEEL[1]; B[y > w] = STEEL[4]; B[np.abs(y - w) < .8] = STEEL[3]; B[y == 15] = PALE[3]; put(64, 64, B)      # steel: dark back, wavy temper line, bright edge
y, x = grid(32, 32); B = flat(32, 32, INK[1]); B[x % 4 == 0] = INK[0]; B[(x + y // 9) % 7 == 2] = INK[3]; B[(x * 3 + y // 5) % 23 == 0] = INK[4]; put(64, 80, B)                                                                             # hair
put(96, 80, flat(16, 16, RED[0], RED[1], .3)); B = np.array([BONE[i] for i in (4, 4, 3, 4, 3, 2, 2, 1)])[None] * np.ones((16, 1, 1)); put(112, 80, B)                                                                                     # throat, fang
y, x = grid(32, 32); B = flat(32, 32, RED[1], RED[2], .2); B[(x + y // 6) % 6 == 0] = RED[0]; B[(y % 13) < 3] = INK[1]; e = np.minimum(y, 31 - y); a = (e > 1) | ((x // 2) % 3 != 0); a &= ~((x > 26) & ((y // 3) % 2 == 0)); put(96, 96, B, a)                                       # the torn scarf, its end at the right
y, x = grid(16, 16); B = flat(16, 16, INK[1]); B[((x % 8 - 3.5).__abs__() + (y % 8 - 3.5).__abs__()) < 2.6] = BONE[2]; put(96, 32, B)                                                                                                                  # the wound grip
put(112, 32, np.array([GOLD[i] for i in (4, 3, 2, 3, 2, 1, 2, 3, 2, 1, 2, 2, 1, 1, 0, 0)])[None] * np.ones((16, 1, 1)))
im = np.dstack([A, H]).clip(0, 255).astype(np.uint8); Image.fromarray(np.kron(im, np.ones((2, 2, 1), np.uint8))).save(os.path.join(OUT, "magic_kit_ronin.png"), optimize=True)

# ------------------------------------------------------------------ the sigil: one open brush ring that does not close, a thin ring of small signs, in the middle a moon that is cut in two, with pampas before it
src = open(os.path.join(HERE, *"../../../../../../tools/followers/magic_textures.py".split("/")), encoding="utf8").read(); src = src[src.index("# ---- the signs"):src.index("# heaven:")]; src = src.replace('s.save("', 'None and s.save("'); tau = 2 * np.pi
def save(name, a, size=None): a = np.round(np.clip(a, 0, 1) * 255 / 4) * 4; o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_ronin.png"), optimize=True)
exec(src)
s = Sigil(); P = lambda x, y: (C + x * C, C - y * C)
def brush(a0, a1, r, wide, hairs, seed):                        # a wet stroke round the middle: full at first, then it runs dry in single hairs
    q = np.random.RandomState(seed)
    for h in range(hairs):
        o = (h + .5) / hairs * 2 - 1; end = a1 - (a1 - a0) * (.34 * q.rand() ** 1.3 + .05 * o * o); n = 90; up, lo = [], []
        for u in np.linspace(0, 1, n):
            a = a0 + (end - a0) * u; w = wide * (.55 + .75 * np.sin(np.pi * min(1, u * .8 + .12)) ** .8); m = r + o * w + .006 * np.sin(u * 9 + seed); t = w / hairs * (1.35 if u < .55 else 1.35 - 1.1 * (u - .55) / .45); up.append((a, m + t)); lo.append((a, m - t))
        s.fill(up + lo[::-1])
brush(.55 * tau / 6, tau * 1.045, .885, .060, 13, 3)
s.circle(.800, 3)
HAND = [[[(-.6, .8), (.6, .8)], [(0, .8), (0, -.9)], [(-.8, 0), (.8, 0)]], [[(-.7, .7), (.7, .5)], [(.2, .9), (-.5, -.9)], [(-.1, 0), (.7, -.8)]], [arc(0, .1, .7, .4, 5.2), [(-.2, .1), (.5, -.9)]], [[(-.8, .2), (.8, .2)], [(-.4, .9), (-.4, -.9)], [(.4, .9), (.4, -.6)]], [[(0, .9), (-.8, -.8)], [(0, .9), (.8, -.8)], [(-.4, -.1), (.4, -.1)]], [[(-.6, .9), (-.6, -.7), (.6, -.7)], [(.6, .8), (.1, .1)]]]
s.glyphs(24, .705, 27, HAND); s.circle(.615, 3)
sl = np.radians(24); n_ = np.array((-np.sin(sl), np.cos(sl))); t_ = np.array((np.cos(sl), np.sin(sl)))                          # the slant of every cut of theirs
for side in (1, -1):
    r = .46; pts = [np.array((np.cos(a), np.sin(a))) * r for a in np.linspace(sl + (.10 if side > 0 else np.pi + .10), sl + (np.pi - .10 if side > 0 else tau - .10), 60)]; pts = [p + t_ * .055 * side for p in pts]; s.d.polygon([P(*p) for p in pts], fill=255)
for x0, h, b in ((-.34, .54, .16), (-.22, .40, .20), (.30, .50, -.18), (.40, .34, -.10), (-.44, .30, .06)):                    # grass before it: black where it crosses the moon, white outside
    for fill, grow in ((0, .016), (255, .004)):
        q = [np.array((x0 + b * u * u, -.52 + h * u)) for u in np.linspace(0, 1, 24)]
        s.d.line([P(*p) for p in q], fill=fill, width=int(C * (.012 + 2 * grow)) if fill == 0 else int(C * .014))
        for u in np.linspace(.62, 1, 11):
            p = np.array((x0 + b * u * u, -.52 + h * u)); l = .085 * np.sin(np.pi * (.12 + .8 * (u - .62) / .38)); d = np.array((np.sign(b) * .8, .55)); d /= np.hypot(*d)
            for e in (d, np.array((-d[0] * .7, d[1]))): s.d.line([P(*p), P(*(p + e * l))], fill=fill, width=int(C * (.010 + 2 * grow)))
s.save("ronin")
