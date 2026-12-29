"""Paints the two pictures of the Shadow Ronin's attacks: the sheet of the solid things (its cells stand in atlas.py) and their casting sigil (white, the height is the alpha).
  python3 -B paint.py <out folder>      the drawing tools of the sigil are those of tools/followers/magic_textures.py"""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
sys.dont_write_bytecode = True
OUT = sys.argv[1]; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); from atlas import AT
R = np.random.RandomState(11)
ramp = lambda s: [np.array([int(x[i:i + 2], 16) for i in (0, 2, 4)], float) for x in s.split()]
BONE, GOLD, RED, INK, GREEN, PALE, STEEL, PAPER, STRAW = map(ramp, ("8a7a68 b3a48e d6c9b0 efe5cd fffaea", "5e3a14 97641f d39b36 f2c95e fff0b4", "3a0a10 641018 9c1a20 c8302c ec5a44", "0c0810 17101c 251826 3a2636 5a3a48", "16301c 24482a 366a36 55904a 8cc060", "b09a58 d6c488 efe4b4 fbf6d8 ffffff", "3c3c48 6e7080 a4a8b4 d8dade ffffff", "b8b0a4 dcd6cc f2eee6 ffffff ffffff", "6e5228 9a7a40 c4a45c e2c884 f6e6b4"))
A = np.zeros((256, 256, 3)); H = np.zeros((256, 256))
def noise(w, h, s, seed=0):                                      # soft spots, 0..1
    q = np.random.RandomState(seed + w * 7 + h); g = q.rand(h // s + 3, w // s + 3); y, x = np.mgrid[0:h, 0:w] / s; i, j = y.astype(int), x.astype(int); f, e = y - i, x - j; f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
    return (g[i, j] * (1 - e) + g[i, j + 1] * e) * (1 - f) + (g[i + 1, j] * (1 - e) + g[i + 1, j + 1] * e) * f
def put(n, B, a=None):
    x, y, w, h = AT[n]; assert B.shape[:2] == (h, w), (n, B.shape); A[y:y + h, x:x + w] = B
    k = .62 + .38 * (.6 * noise(w, h, 7, x) + .4 * np.random.RandomState(x + y).rand(h, w))         # the height: a thing burns away in spots, not all at once
    H[y:y + h, x:x + w] = k if a is None else np.where(a, k, 0)
def flat(w, h, c, d=None, k=.12): B = np.empty((h, w, 3)); B[:] = c; d is not None and B.__setitem__(R.rand(h, w) < k, d); return B
def grid(n): _, _, w, h = AT[n]; y, x = np.mgrid[0:h, 0:w]; return y, x, w, h
def steps(f, cols): f = np.clip(f, 0, .9999) * len(cols); return np.array(cols, float)[f.astype(int)]          # a value to one of the colours: big clear steps
def big(n, k=4): _, _, w, h = AT[n]; im = Image.new("RGB", (w * k, h * k)); return im, ImageDraw.Draw(im), w, h
def small(im, w, h): return np.array(im.resize((w, h), Image.LANCZOS), float)
# bone-white lacquer: worn, hair cracks, darker in the hollows
y, x, w, h = grid("bone"); f = .55 * noise(w, h, 9, 1) + .3 * noise(w, h, 4, 2) + .15 * R.rand(h, w); B = steps(f * .95 + .02, [BONE[1], BONE[2], BONE[3], BONE[3], BONE[4]])
for i in range(7):
    u, v = R.randint(2, w - 2), R.randint(0, h - 14)
    for _ in range(12): B[v % h, u % w] = BONE[0] * (.8 if i % 2 else 1); u += R.randint(-1, 2); v += 1
put("bone", B)
# the great shadow: ink wash, dry strokes of dark red where the folds catch the moon
y, x, w, h = grid("shade"); f = np.sin(x * .55 + 2.2 * noise(w, h, 12, 4) * 2) * .5 + .5; B = steps(f, [INK[0], INK[1], INK[1], INK[2], INK[3]]); s = np.sin(x * .55 + 2.2 * noise(w, h, 12, 4) * 2 + .5); B[(s > .93) & (noise(w, h, 5, 5) > .42)] = RED[2]; B[(s > .985) & (noise(w, h, 5, 5) > .5)] = RED[4]; put("shade", B)
y, x, w, h = grid("robe"); B = flat(w, h, INK[1], INK[2], .25); B[(x + y // 5) % 8 == 0] = INK[0]; B[(x + y // 5) % 8 == 3] = INK[3]; B[y > 27] = RED[2]; B[y == 27] = GOLD[2]; put("robe", B)
# red lacquer: vermilion boards, dark seams, worn to the wood
y, x, w, h = grid("redlac"); f = noise(w, h, 6, 7) * .6 + .4 * R.rand(h, w); B = steps(f, [RED[2] * 1.05, RED[3], RED[3], RED[3] * 1.08, RED[4]]); B[x % 11 == 0] = RED[1]; B[x % 11 == 1] = RED[4]
for i in range(6): u, v = R.randint(1, w - 3), R.randint(0, h - 8); B[v:v + 7, u] = STRAW[0]; B[v + 1:v + 5, u + 1] = STRAW[1]
put("redlac", B)
y, x, w, h = grid("blacklac"); B = flat(w, h, INK[1], INK[2], .15); B[y == 3] = INK[4] * 1.5; B[y == 4] = INK[3]; B[y > 12] = INK[0]; put("blacklac", B)
put("gold", np.array([GOLD[i] for i in (3, 4, 4, 3, 3, 2, 3, 2, 2, 3, 2, 2, 1, 2, 1, 1)])[:, None] * np.ones((1, 16, 1)))
y, x, w, h = grid("rope"); B = np.array(STRAW)[1 + ((x + y) % 8 // 3) % 4]; B[(x + y) % 8 == 0] = STRAW[0]; put("rope", B)
put("paper", flat(16, 8, PAPER[2], PAPER[1], .06)); put("white", flat(16, 8, (255, 255, 255)))
y, x, w, h = grid("bamboo"); B = np.array([GREEN[i] for i in (1, 2, 3, 3, 4, 3, 2, 2, 1, 2, 3, 4, 3, 2, 2, 1)])[None] * np.ones((h, 1, 1)); B[R.rand(h, w) < .07] = GREEN[1]; B[28:30] = GREEN[4]; B[30:] = GREEN[0]; B[27] = PALE[1] * .7 + GREEN[3] * .3; B[:2] = GREEN[1]; put("bamboo", B)
y, x, w, h = grid("pale"); r = np.hypot(x - 7.5, y - 7.5); B = flat(16, 16, PALE[3]); B[r > 5.5] = PALE[2]; B[r > 7] = GREEN[3]; B[r < 3] = PALE[1]; B[r < 1.8] = PALE[0]; put("pale", B)
y, x, w, h = grid("leaf"); u = (y + .5) / h; a = np.abs(x - 7.5) < 7.5 * np.sin(np.pi * u ** .7) ** .8; B = flat(w, h, GREEN[2], GREEN[3], .2); B[np.abs(x - 7.5) < 1] = GREEN[4]; B[(x + y // 3) % 5 == 0] = GREEN[1]; B[x > 11] = GREEN[1]; put("leaf", B, a)
# the wall of water that the giant blade throws up: long brush lines that climb to the crest, foam with fingers that hang over
y, x, w, h = grid("wave"); u = (h - 1 - y) / (h - 1); f = np.sin((x + 26 * u ** 1.6) * .49 + 1.3 * noise(w, h, 16, 71) * 3); B = steps(u * 1.15 + .10 * f, [INK[0], INK[1], RED[0], RED[1], RED[2], RED[2], RED[3], RED[3]]); B[(f > .82) & (u > .12)] = RED[4]; B[(f < -.88) & (u > .1)] = INK[1]
q = 19.5 - 3.5 * np.abs(np.sin(x * .196 + .4)) - 2.2 * np.abs(np.sin(x * .41 + 1)); v = h - 1 - y; B[v > q - 1] = RED[4]; B[v > q] = BONE[3]; B[(v > q + 1.5) & (noise(w, h, 3, 9) > .35)] = BONE[4]; put("wave", B)
y, x, w, h = grid("under"); put("under", flat(w, h, INK[2], INK[1], .3))
# the moon: dull red, dark seas, a few craters with a bright lower lip
y, x, w, h = grid("moon"); f = .55 * noise(w, h, 17, 21) + .3 * noise(w, h, 7, 22) + .15 * R.rand(h, w); B = steps((f - .22) * 1.7, [(116, 20, 26), (150, 28, 30), (186, 40, 36), (208, 54, 42), (224, 74, 52), (238, 100, 68)])
for i in range(13):
    u, v, r = R.randint(5, 59), R.randint(5, 59), R.choice([2, 3, 3, 4, 6]); d = np.hypot(x - u, y - v); B[d < r] = B[d < r] * .72; B[(np.abs(d - r) < .8) & (y > v)] = (246, 128, 88); B[(np.abs(d - r) < .8) & (y <= v)] = (104, 16, 24)
put("moon", B)
y, x, w, h = grid("inside"); r = np.hypot(x - 31.5, y - 31.5) / 32; f = 1 - r + .16 * (noise(w, h, 6, 31) - .5); B = steps(np.clip(f, 0, 1) ** .8, [(150, 18, 24), (206, 34, 30), (236, 62, 40), (250, 104, 60), (255, 152, 92), (255, 200, 140), (255, 232, 190)]); B[np.abs((r * 7 + .5 * noise(w, h, 9, 32)) % 1 - .5) < .07] *= .82; put("inside", B)      # the cut through it: rings that glow towards the middle
# steel: dark back, wavy temper line, bright edge below
y, x, w, h = grid("steel"); B = flat(w, h, STEEL[2]); q = 7 + 1.4 * np.sin(x * .55) + .8 * np.sin(x * 1.3); B[y < 2] = STEEL[0]; B[(y >= 2) & (y < 4)] = STEEL[1]; B[y > q] = STEEL[4]; B[np.abs(y - q) < .8] = STEEL[3]; put("steel", B)
y, x, w, h = grid("hair"); B = flat(w, h, INK[1]); B[x % 4 == 0] = INK[0]; B[(x + y // 9) % 7 == 2] = INK[3]; B[(x * 3 + y // 5) % 23 == 0] = RED[1]; put("hair", B)
y, x, w, h = grid("scarf"); B = flat(w, h, RED[2], RED[3], .2); B[(y + x // 7) % 6 == 0] = RED[1]; B[(x % 16) < 3] = INK[1]; e = np.minimum(y, h - 1 - y); a = (e > 1) | ((x // 2) % 3 != 0); a &= ~((x > 40) & ((y // 3) % 2 == 0)); put("scarf", B, a)
for n, c in (("stalk", (INK[1], INK[2], INK[3], RED[1])), ("lstalk", (GREEN[0], GREEN[1], GREEN[2], INK[2]))): y, x, w, h = grid(n); put(n, np.array([c[i] for i in (3, 0, 1, 2, 1, 0, 1, 0)])[None] * np.ones((h, 1, 1)))
y, x, w, h = grid("petal"); u = (x + .5) / w; q = 7.5 * np.sin(np.pi * np.clip(.10 + .9 * u, 0, 1)) ** .7 * (1 - .13 * ((x // 2) % 2)); a = np.abs(y - 7.5) < q; B = flat(w, h, (222., 24, 34), (240., 46, 44), .2); B[np.abs(y - 7.5) < 1] = (255., 128, 90); B[np.abs(y - 7.5) > q - 1.6] = (255., 92, 70); B[x < 5] = (132., 14, 30); put("petal", B, a)
y, x, w, h = grid("thread"); a = np.zeros((h, w), bool); B = flat(w, h, (244., 60, 52))
for y0, bend, n in ((2, -1.5, 30), (6, -.4, 32), (10, .6, 32), (13, 1.8, 29)):
    for i in range(n): v = int(np.clip(round(y0 + bend * (i / 31) ** 2), 0, 15)); a[v, i] = True; B[v, i] = (255, 66, 60) if i > 20 else (226, 34, 42)
    v = int(np.clip(round(y0 + bend * ((n - 1) / 31) ** 2), 0, 14)); a[v:v + 2, n - 2:n] = True; B[v:v + 2, n - 2:n] = (255, 196, 110)
put("thread", B, a); put("bud", flat(16, 16, (190, 20, 34), (226, 50, 48), .3))
# a plume of pampas, root at the left: a slim fox-tail of soft tassels that all lean to the tip and hang apart at the end; silver bone in the light, the side to the moon deep red
y, x, w, h = grid("plume"); a = np.zeros((h, w), bool); B = flat(w, h, (178., 96, 92)); q = np.random.RandomState(5)
for i in range(46):
    s = i / 45; side = 1 if i % 2 else -1; x0 = 1 + 46 * s; l = (9 + 9 * np.sin(np.pi * min(1, .15 + s * .8))) * (.85 + .3 * q.rand()); wide = (4.5 + 8.5 * np.sin(np.pi * min(1, .10 + s * .75)) ** .8) * (.75 + .35 * q.rand()); tone = q.rand()
    for k in range(int(l) * 2):
        f = k / (l * 2); u, v = int(round(x0 + l * f)), int(round(15.5 + side * wide * f ** .75 * (1 - .22 * f)))
        if 0 <= u < w and 0 <= v < h:
            a[v, u] = True; c = np.array(BONE[4] if tone > .66 else BONE[3] if tone > .33 else (218, 176, 164) if tone > .12 else (170, 96, 92), float) * (.82 + .18 * f); B[v, u] = np.array((222, 58, 54) if tone > .5 else (166, 32, 40), float) if f > (.60 if side > 0 else .90) else c
B[15:17, :50] = (112, 40, 44); a[15:17, :52] = True; put("plume", B, a)
y, x, w, h = grid("blade"); q = (h / 2) * np.clip(1 - ((x + 1) / w) ** 2.2, 0, 1); a = np.abs(y - 4.5) < q; B = flat(w, h, INK[2], INK[3], .2); B[np.abs(y - 4.5) < .6] = INK[1]; B[y < 4.5 - q + 1.2] = RED[3]; put("blade", B, a)
# two brush strokes, wet at the left and dry at the right: black with a wet red edge
for n, seed in (("stroke", 3), ("stroke2", 8)):
    im = Image.new("L", (96 * 4, 24 * 4)); d = ImageDraw.Draw(im); q = np.random.RandomState(seed)
    for i in range(30):
        o = (i + .5) / 30 * 2 - 1; end = 384 * (1 - .42 * q.rand() ** 1.5) * (1 - .06 * o * o); pts = [(u * end, 48 + (o * (.60 + .40 * np.sin(np.pi * min(1, u * .9 + .12)) ** .6) * 40 + 2.5 * np.sin(u * 8 + seed + o)) * (min(1, u * 9 + .35))) for u in np.linspace(0.02 + .02 * o * o, 1, 60)]
        for p, r, u in zip(pts, pts[1:], np.linspace(0, 1, 59)): d.line([p, r], fill=255, width=int(4.6 - 2.6 * max(0, u - .45)))
    m = np.array(im.resize((96, 24), Image.LANCZOS), float) / 255; a = m > .42; y, x, w, h = grid(n); B = flat(w, h, INK[0], INK[1], .3); core = np.array(im.filter(ImageFilter.MaxFilter(13)).filter(ImageFilter.MinFilter(27)).resize((96, 24), Image.LANCZOS), float) / 255; B[(core < .5)] = RED[3]; B[(core < .5) & (R.rand(h, w) < .3)] = RED[4]; put(n, B, a)
# the seal: one house without a door and a moon in it (their own sign), carved white into red
im, d, w, h = big("seal"); red, wht = (196, 32, 30), (255, 244, 226); d.rectangle((0, 0, 96, 96), fill=red); d.rectangle((7, 7, 89, 89), outline=wht, width=6); d.line([(22, 46), (48, 22), (74, 46)], fill=wht, width=7); d.line([(28, 46), (28, 74)], fill=wht, width=7); d.line([(68, 46), (68, 74)], fill=wht, width=7); d.ellipse((37, 46, 59, 68), fill=wht); d.line([(34, 66), (62, 48)], fill=red, width=5); B = small(im, w, h); a = R.rand(h, w) > .03; put("seal", B, a)
y, x, w, h = grid("stone"); f = noise(w, h, 8, 41); B = steps(f, [(150, 160, 138), (178, 186, 158), (204, 208, 180), (224, 226, 200)]); B[(np.abs((x * .6 + y + 9 * noise(w, h, 9, 42)) % 13 - 6) < .8)] = (176, 60, 52); put("stone", B)          # soapstone with red veins
y, x, w, h = grid("grip"); B = flat(16, 16, INK[1]); B[((x % 8 - 3.5).__abs__() + (y % 8 - 3.5).__abs__()) < 2.6] = BONE[3]; put("grip", B)
y, x, w, h = grid("eye"); r = np.hypot(x - 7.5, y - 7.5); B = flat(16, 16, (214, 20, 24)); B[r < 6] = (255, 56, 36); B[r < 4] = (255, 150, 90); B[r < 2.2] = (255, 244, 210); put("eye", B)
put("dark", flat(16, 16, INK[0], INK[1], .3)); y, x, w, h = grid("fang"); put("fang", np.array([BONE[i] for i in (4, 4, 4, 3, 4, 4, 3, 3, 3, 2, 3, 2, 2, 2, 1, 1)])[None] * np.ones((h, 1, 1)))
put("throat", flat(16, 16, RED[0], RED[1], .3)); put("skin", flat(16, 16, INK[2], INK[3], .2))
im, d, w, h = big("shide"); d.rectangle((0, 0, 64, 128), fill=(250, 246, 238)); m = Image.new("L", im.size); dm = ImageDraw.Draw(m)                                                                                                       # a strip of white paper folded to a lightning shape
for i, (x0, x1) in enumerate(((18, 46), (4, 34), (26, 58), (10, 42))): dm.polygon([(x0, i * 32), (x1, i * 32), (x1 + (4 if i < 3 else 0), i * 32 + 33), (x0 + (4 if i < 3 else 0), i * 32 + 33)], fill=255); d.line([(x0, i * 32 + 31), (x1 + 4, i * 32 + 31)], fill=(170, 160, 150), width=4)
put("shide", small(im, w, h), np.array(m.resize((w, h), Image.LANCZOS)) > 120)
y, x, w, h = grid("glow"); put("glow", steps(1 - y / h, [(214, 30, 26), (244, 70, 42), (255, 120, 70), (255, 190, 130)]))
# the back of the screen: dark indigo silk with gold grass
im, d, w, h = big("silk"); d.rectangle((0, 0, 256, 192), fill=(30, 24, 52)); q = np.random.RandomState(9)
for i in range(18):
    x0 = q.randint(0, 256); b = q.randint(-50, 50); hh = q.randint(60, 150); pts = [(x0 + b * u * u, 192 - hh * u) for u in np.linspace(0, 1, 12)]; d.line(pts, fill=(196, 146, 60), width=4); d.line([(p[0] + 5, p[1] + 3) for p in pts[7:]], fill=(236, 196, 104), width=8)
B = small(im, w, h); B[(np.add(*np.mgrid[0:h, 0:w]) % 6 == 0) & (B.sum(2) < 160)] *= 1.35; put("silk", B)
y, x, w, h = grid("clouds"); put("clouds", steps(noise(w, h, 8, 51), [INK[0], INK[1], INK[2], INK[3]]))
y, x, w, h = grid("water"); f = noise(w, h, 9, 61) * .6 + .4 * np.sin(y * .8 + 3 * noise(w, h, 12, 62)) * .5 + .2; put("water", steps(f, [INK[0], INK[0], INK[1], INK[1], (56, 22, 40), RED[2]]))
# the picture on the screen, one long night: ink sky that turns dark red above the hills, a great red moon that has just come up, black ridges, a pale road, bent pampas, geese, and gold leaf clouds that cut across it all
K = 5; im = Image.new("RGB", (256 * K, 52 * K)); d = ImageDraw.Draw(im); W_, H_ = im.size; q = np.random.RandomState(17); sky = np.array([(20, 14, 38), (30, 18, 50), (52, 22, 58), (92, 26, 52), (140, 34, 44), (186, 54, 44)], float)
for j in range(H_): u = min(1, (j / H_ / .80)) ** 1.5 * 4.99; i = int(u); c = sky[i] + (sky[i + 1] - sky[i]) * (u - i); d.line([(0, j), (W_, j)], fill=tuple(int(v) for v in c))
for i in range(90): u, v = q.randint(0, W_), q.randint(0, int(H_ * .5)); r = q.choice([2, 2, 3, 4]); d.ellipse((u - r, v - r, u + r, v + r), fill=(236, 220, 214))
mx, my, mr = 158 * K, 27 * K, 17.5 * K; d.ellipse((mx - mr * 1.12, my - mr * 1.12, mx + mr * 1.12, my + mr * 1.12), fill=(150, 34, 40)); d.ellipse((mx - mr, my - mr, mx + mr, my + mr), fill=(226, 52, 40)); d.ellipse((mx - mr * .86, my - mr * .9, mx + mr * .7, my + mr * .66), fill=(242, 82, 54))
for u, v, r in ((-.3, -.2, .22), (.25, .1, .16), (-.05, .4, .2), (.35, -.4, .12), (-.5, .25, .1)): d.ellipse((mx + (u - r) * mr, my + (v - r) * mr, mx + (u + r) * mr, my + (v + r) * mr), fill=(204, 44, 40))
def ridge(base, high, c, seed, peak=()):
    r = np.random.RandomState(seed); ph = r.rand(6) * 6.28; X = np.arange(0, W_ + 1, 6); Y = [base - high * (.5 + .22 * np.sin(x_ / W_ * 9 + ph[0]) + .16 * np.sin(x_ / W_ * 23 + ph[1]) + .06 * np.sin(x_ / W_ * 71 + ph[2])) - sum(hh * max(0, 1 - abs(x_ / K - xx) / ww) ** 1.25 for xx, ww, hh in peak) for x_ in X]; d.polygon([(0, H_), *zip(X.tolist(), Y), (W_, H_)], fill=c); return X, Y
X, Y = ridge(40 * K, 8 * K, (104, 40, 74), 1, ((66, 40, 30 * K), (228, 34, 15 * K)))
cap = [(x_, y_) for x_, y_ in zip(X.tolist(), Y) if abs(x_ / K - 66) < 11]; d.polygon([*cap, *[(x_, y_ + max(0, 9 * K * (1 - abs(x_ / K - 66) / 11)) * (.55 if i % 4 < 2 else 1)) for i, (x_, y_) in enumerate(cap[::-1])]], fill=(240, 222, 214))                      # snow on the great mountain
ridge(45 * K, 9 * K, (40, 18, 42), 2, ((120, 30, 7 * K), (190, 30, 6 * K))); ridge(50 * K, 8 * K, (18, 10, 22), 3)
road = [(u, 47 * K + 2.6 * K * np.sin(u / W_ * 14) * (1 - u / W_ * .4)) for u in np.arange(0, W_ + 1, 8)]; d.line(road, fill=(214, 176, 150), width=int(2.0 * K), joint="curve"); d.line([(u, v + 5) for u, v in road], fill=(150, 90, 84), width=3)
for px_, s in ((20, 1.25), (32, .8), (100, 1.0), (196, 1.3), (208, .9), (246, 1.05)):                                                                                                                                                      # pines
    b = 47 * K; d.line([(px_ * K, b), (px_ * K + 6 * s, b - 14 * K * s), (px_ * K - 5 * s, b - 22 * K * s)], fill=(10, 6, 14), width=int(6 * s))
    for v, r, o in ((-13, 7.5, 2.5), (-17, 6, -3), (-21, 5, 1), (-24, 3, -1)): d.ellipse((px_ * K + (o - r) * K * s, b + (v - 1.6) * K * s, px_ * K + (o + r) * K * s, b + (v + 1.4) * K * s), fill=(14, 10, 20)); d.line([(px_ * K + (o - r * .7) * K * s, b + (v - 1.2) * K * s), (px_ * K + (o + r * .5) * K * s, b + (v - 1.4) * K * s)], fill=(120, 34, 44), width=3)
for i in range(7): u, v = (128 + i * 4.6 - (i > 3) * 0) * K, (8 + abs(i - 3) * 1.6) * K; d.line([(u - 9, v - 5), (u, v), (u + 9, v - 5)], fill=(8, 6, 12), width=4)                                                                       # geese
for i in range(46): x0 = q.randint(0, W_); hh = q.randint(5, 12) * K; b = q.randint(-22, 22); pts = [(x0 + b * u * u, H_ - hh * u) for u in np.linspace(0, 1, 9)]; d.line(pts, fill=(28, 12, 22), width=3); d.line([(p[0] + 2, p[1]) for p in pts[5:]], fill=(238, 216, 196), width=6)
def cloud(cx, cy, w_, n):                                                                                                                                                                                                                   # gold leaf: flat bars with round ends, one over the other
    for i in range(n): l = w_ * (1 - .22 * abs(i - n // 2)) * (.8 + .4 * q.rand()); x_ = cx + (q.rand() - .5) * w_ * .6; y_ = cy + (i - n / 2) * 3.0; [d.rounded_rectangle(((x_ - l / 2) * K, (y_ + e) * K, (x_ + l / 2) * K, (y_ + 3.6 - e) * K), 9, fill=c) for e, c in ((0, (120, 76, 26)), (.35, (232, 182, 78)))]; d.line([((x_ - l * .4) * K, (y_ + 1.1) * K), ((x_ + l * .3) * K, (y_ + 1.1) * K)], fill=(255, 230, 150), width=3)
for c in ((14, 6, 34, 3), (52, 40, 30, 2), (96, 9, 40, 3), (128, 36, 26, 2), (190, 7, 44, 3), (222, 34, 36, 3), (250, 12, 24, 2)): cloud(*c)
B = small(im, 256, 52); B[R.rand(52, 256) < .05] *= 1.12; put("screen", B)
A = A / (.35 + .65 * np.maximum(H, .3))[..., None]                                                                                  # the shader darkens thin places: made up for here
im = np.dstack([A, H * 255]).clip(0, 255).astype(np.uint8); Image.fromarray(im).save(os.path.join(OUT, "magic_kit_ronin.png"), optimize=True)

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
