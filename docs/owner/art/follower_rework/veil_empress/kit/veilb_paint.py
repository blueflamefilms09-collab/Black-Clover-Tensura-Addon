"""Paints the two pictures of the Veil-Dancer Empress's nine attacks of section veilb: magic_kit_veilb.png (256x256, the sheet of the solid things and the silk) and magic_sign_veilb.png (the sigil of Full Moon Draw, white on transparent; its four free corners hold soft pictures).
  python3 -B veilb_paint.py <folder>
The alpha of the kit (200 to 255) is the order in which the pixels go when a thing burns away; 0 = never there."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
# x, y, wide, high. rose, silver, night: bands that repeat every 32 rows; petals repeats both ways (64 x 32)
AT = {"rose": (0, 0, 32, 64), "silver": (32, 0, 32, 64), "petals": (64, 0, 64, 64), "moon": (128, 0, 64, 64), "night": (192, 0, 32, 64), "lamp": (224, 0, 32, 64),
      "panel0": (0, 64, 24, 56), "panel1": (24, 64, 24, 56), "panel2": (48, 64, 24, 56), "petal0": (72, 64, 32, 32), "petal1": (104, 64, 32, 32), "petal2": (136, 64, 32, 32), "gong": (168, 64, 32, 32), "shell": (200, 64, 32, 32), "lace": (232, 64, 24, 32),
      "eye": (72, 96, 32, 16), "lid": (104, 96, 32, 16), "lips": (136, 96, 24, 12), "face": (160, 96, 24, 24), "figure": (184, 96, 16, 24), "wing": (200, 96, 32, 24), "ray": (232, 96, 24, 24),
      "lacquer": (0, 120, 32, 32), "gold": (32, 120, 32, 32), "steel": (64, 120, 32, 32), "pearl": (96, 120, 32, 32), "bark": (128, 120, 32, 32), "stone": (160, 120, 32, 32), "rosep": (192, 120, 32, 32), "rosed": (224, 120, 32, 32),
      "pale": (0, 152, 32, 32), "skin": (32, 152, 32, 32), "hair": (64, 152, 32, 32), "copper": (96, 152, 32, 32), "plum": (128, 152, 32, 32), "brocade": (160, 152, 32, 32), "feather": (192, 152, 32, 32), "wood": (224, 152, 32, 32),
      "cloud": (0, 184, 32, 32), "bride": (32, 184, 32, 32), "nacre": (64, 184, 32, 32), "peony": (96, 184, 32, 32), "tide": (224, 184, 32, 64)}
hx = lambda s: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in s.split()], float)
RAMP = {"gold": hx("3c1c08 7a4612 b87c22 e2ae3e f6d272 fff0b8"), "steel": hx("2a2844 54587c 8890ac b6bccc dfe2ea ffffff"), "pearl": hx("5a4468 9c809c cdb0bc ecd6d2 f9ece2 fffaf2"), "lacquer": hx("08040a 140a12 22101c 3a1826 5e2434 a04a50"),
        "bark": hx("0c0608 1c1014 32201e 4a322c 6a4a3e 947060"), "stone": hx("3a2c3e 66546a 94849a bcb0be ded4d8 f8f0ee"), "rosep": hx("5a0c30 9a1a4c cc3a6c ea6a92 f8a0b8 ffd4dc"), "rosed": hx("2c0418 560a2a 84163e b02a56 d44c74 f08098"),
        "pale": hx("8a3a5c c46c8a e69cb0 f6c4cc fde2e0 fff4ee"), "skin": hx("8c5464 c48c90 e8bcb2 f6d8c8 fdeade fff6ee"), "hair": hx("040206 0c0810 181018 2a1c2a 44304a 6e5478"), "copper": hx("4a1420 86343c b85e58 dc8c7a f2b8a0 ffe2cc"),
        "plum": hx("12041a 260a30 3c1448 582462 7c3e84 aa6cac"), "wood": hx("2c1008 5a2814 86442a ac6440 cc8a5c ecb88a"), "cloud": hx("6c4270 a06a92 d096ac eec0c6 fbe0dc fffaf4"), "night": hx("06041a 100a34 1e1450 34206e 5a3c94 b0a0e0")}
def noise(w, h, step, seed, wrap=False):
    r = np.random.default_rng(seed); gx, gy = max(2, round(w / step)), max(2, round(h / step)); g = r.random((gy + 1, gx + 1))
    if wrap: g[-1] = g[0]; g[:, -1] = g[:, 0]
    y, x = np.mgrid[0:h, 0:w]; u, v = (x + .5) / w * gx, (y + .5) / h * gy; i, j = np.minimum(u.astype(int), gx - 1), np.minimum(v.astype(int), gy - 1); f, e = u - i, v - j; f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
    return (g[j, i] * (1 - f) + g[j, i + 1] * f) * (1 - e) + (g[j + 1, i] * (1 - f) + g[j + 1, i + 1] * f) * e
def ramp(a, r): r = RAMP[r] if isinstance(r, str) else r; i = np.clip(a, 0, len(r) - 1); lo = np.floor(i).astype(int); f = (i - lo)[..., None]; return r[lo] * (1 - f) + r[np.minimum(lo + 1, len(r) - 1)] * f
def grid(w, h): Y, X = np.mgrid[0:h, 0:w]; return (X + .5) / w, (Y + .5) / h
K = np.zeros((256, 256, 4))
def order(w, h, seed): n = .72 * noise(w, h, 5, seed) + .28 * np.random.default_rng(seed).random((h, w)); n = (n - n.min()) / (n.max() - n.min()); return 202 + 53 * n
def put(name, rgb, on=None):
    x, y, w, h = AT[name]; a = order(w, h, sum(map(ord, name))); K[y:y + h, x:x + w, :3] = np.clip(rgb, 0, 255); K[y:y + h, x:x + w, 3] = a if on is None else np.where(on, a, 0)
def size(name): return AT[name][2:]
def over(a, k, c): return a * (1 - k[..., None]) + np.array(c, float) * k[..., None]
G = RAMP["gold"]
# ------------------------------------------------------------------ silk: folds run along it, a gold hem on both sides, a small flower or moon woven in every tile
def cloth(name, body, hem, motif, seed):
    w, h = size(name); u, v = grid(w, 32); X = (u * w).astype(int); Y = (v * 32).astype(int); a = 2.7 + 1.0 * np.sin(u * math.tau * 2.5 + .6 * np.sin(v * math.tau)) + .5 * np.sin(u * math.tau * 5 + 1.2 + np.sin(v * math.tau + 1) * .7) + (noise(w, 32, 5, seed, True) - .5) * .7
    c = ramp(a, body)
    for cx, cy, s in ((.34, .27, 4.2), (.68, .77, 4.2)): x, y = (u - cx) * w, (v - cy) * 32; motif(c, x, y, s, a)
    e = np.minimum(X, w - 1 - X); c[e == 0] = hem[0]; c[e == 1] = hem[2]; c[e == 2] = hem[3 if True else 0]; c[e == 3] = hem[1]; k = (e == 5) & (Y % 4 < 2); c[k] = hem[2]
    put(name, np.tile(c, (2, 1, 1)))
def rose_(c, x, y, s, a): r, t = np.hypot(x, y), np.arctan2(y, x); k = r < s * (.72 + .28 * np.cos(5 * t)); c[k] = ramp(a[k] * .4 + 3.4, "gold"); c[r < 1.2] = RAMP["rosed"][1]
def moon_(c, x, y, s, a): k = (np.hypot(x, y) < s) & (np.hypot(x - 1.8, y + .6) > s * .82); c[k] = ramp(a[k] * .5 + 1.2, "rosed")
cloth("rose", "rosep", (G[0], G[2], G[4], RAMP["rosed"][0]), rose_, 3)
cloth("silver", "steel", (RAMP["rosed"][0], RAMP["rosed"][2], RAMP["rosed"][3], RAMP["steel"][1]), moon_, 4)
# lantern silk: warm light from inside, brighter in the middle
w, h = size("lamp"); u, v = grid(w, 32); a = 3.1 + 1.5 * (1 - np.abs(u * 2 - 1) ** 1.6) + (noise(w, 32, 6, 8, True) - .5) * .8 - .5 * (np.abs((v * 4) % 1 - .5) > .44); c = ramp(a, hx("5a0c30 a02250 dc4a68 f8907c ffd09a fff2cc")); e = np.minimum((u * w).astype(int), w - 1 - (u * w).astype(int)); c[e == 0] = G[0]; c[e == 1] = G[3]; c[e == 2] = G[1]; put("lamp", np.tile(c, (2, 1, 1)))
# a mass of petals, row over row like tiles of a roof; repeats 64 x 32
w, h = size("petals"); c = np.zeros((32, w, 3)); u, v = grid(w, 32); X, Y = u * w, v * 32
for j in range(-1, 9):
    for i in range(-1, 9):
        cx, cy = i * 9.15 + (j % 2) * 4.57, j * 5.34 + 2; tone = ("rosep", "rosed", "rosep", "pale")[(i * 5 + j * 3) % 4]; lean = math.sin(i * 7.1 + j * 3.3) * .35
        for ox in (-64, 0, 64):
            for oy in (-32, 0, 32):
                x, y = X - cx - ox, Y - cy - oy; x, y = x * math.cos(lean) - y * math.sin(lean), x * math.sin(lean) + y * math.cos(lean); r = np.hypot(x / 6.3, y / 6.6); k = (r < 1) & (y > -4)
                if j in (-1,) and False: continue
                val = 3.7 - 2.4 * np.clip(-y / 6 + .2, 0, 1) + .6 * np.cos(x * .9) - 2.8 * (r > .84); K_ = ramp(val, tone); c[k] = K_[k]
put("petals", np.tile(c, (2, 1, 1)))
# ------------------------------------------------------------------ the moon: along x from its back pole to its front pole, along y from its crown (top) down one side to its foot. A palace stands on it in relief
w, h = size("moon"); u, v = grid(w, h); a = 3.45 + (noise(w, h, 13, 21) - .5) * 2.0 + (noise(w, h, 5, 22) - .5) * .8 - .9 * np.abs(u * 2 - 1) ** 5 - 3 * np.clip(v - .55, 0, 1) * np.sin(u * math.pi) ** .7
for cx, cy, r in ((.20, .03, 4.6), (.34, .93, 3.4), (.77, .02, 5.4), (.88, .97, 3.0),): d = np.hypot((u - cx) * w, (v - cy) * h); a -= 1.2 * (d < r); a += 1.0 * ((d >= r) & (d < r + 1.3))
c = ramp(a, "pearl"); im = Image.new("L", (w * 4, h * 4)); d = ImageDraw.Draw(im); P = lambda *q: d.polygon([(x * 4, y * 4) for x, y in q], fill=255); O = lambda *q: d.polygon([(x * 4, y * 4) for x, y in q], fill=0)
for cx, y0, b, hh in ((32, 47, 15, 8), (32, 37, 10.5, 7), (32, 28.5, 7, 6)):                       # three roofs over each other
    P((cx - b * .62, y0), (cx + b * .62, y0), (cx + b * .62, y0 - 4), (cx - b * .62, y0 - 4)); P((cx - b - 1.5, y0 - 5), (cx - b * .72, y0 - 3.2), (cx + b * .72, y0 - 3.2), (cx + b + 1.5, y0 - 5), (cx + b * .55, y0 - hh), (cx - b * .55, y0 - hh))
P((31, 21), (33, 21), (32.4, 14), (31.6, 14)); P((17, 47), (47, 47), (51, 52), (13, 52)); O((30.4, 47), (33.6, 47), (33.6, 43.4), (30.4, 43.4))
for x in (25, 39): O((x - 1, 47), (x + 1, 47), (x + 1, 43.6), (x - 1, 43.6))
m = np.asarray(im.resize((w, h), Image.BOX), float) / 255; edge = np.clip(m - np.roll(m, 1, 0), 0, 1); foot = np.clip(np.roll(m, 1, 0) - m, 0, 1); c = over(c, m * .92, RAMP["rosed"][3]); c = c + (m * (.45 - v) * 60)[..., None]; c = over(c, edge * .9, (255, 236, 214)); c = over(c, foot * .6, RAMP["plum"][2]); put("moon", c)
# the bow wave: moonlit silk that is half water: deep violet at its foot (left), silver flow lines, a rose shimmer and a torn bright crest (right)
w, h = size("tide"); u, v = grid(w, 32); X = (u * w).astype(int); q = noise(w, 32, 8, 25, True); l = np.sin((u * 4.2 + v * 1. + q * 1.1) * math.tau); a = .3 + 4.1 * u ** .8 + .95 * l * (.4 + .6 * u) + (q - .5) * 1.2; c = ramp(a, hx("40306e 6a68a0 959cc2 bec6dc e2e6f2 ffffff")); c = over(c, np.clip(l * .6, 0, 1) * np.clip(1 - np.abs(u - .55) * 3, 0, 1) * .75, (240, 130, 170)); foam = u > .84 + .05 * np.sin(v * math.tau * 3) + .06 * (noise(w, 32, 4, 26, True) - .5); c[foam] = (255, 246, 244); e = (u > .80 + .05 * np.sin(v * math.tau * 3)) & ~foam; c[e] = (176, 72, 122); torn = u < .955 + .05 * np.sin(v * math.tau * 6 + 1); x, y, W_, H_ = AT["tide"]; c = np.tile(c, (2, 1, 1)); put("tide", c, np.tile(torn, (2, 1)))
# the dark behind a tear: night with stars
w, h = size("night"); u, v = grid(w, 32); c = ramp(1.2 + (noise(w, 32, 7, 31, True) - .4) * 3.0, "night"); r = np.random.default_rng(5); s = r.random((32, w)); c[s > .975] = (232, 220, 255); c[(s > .955) & (s <= .975)] = RAMP["night"][4]; put("night", np.tile(c, (2, 1, 1)))
# ------------------------------------------------------------------ single petals (base below, cut out), three tones
def petal(name, r, seed, vein):
    w, h = size(name); u, v = grid(w, h); x = u * 2 - 1; y = 1 - v; half = np.sqrt(np.clip(y * 1.05, 0, 1)) * .98 * np.sqrt(np.clip(1.03 - y ** 4.6, 0, 1)) * (.86 + .14 * np.sin(y * 3)); notch = .035 * np.clip(1 - np.abs(x) * 5, 0, 1) + .03 * np.sin(x * 9 + seed); on = (np.abs(x) < half) & (y < .98 - notch)
    a = 1.2 + 3.4 * y - 1.3 * np.abs(x) ** 2 + .55 * np.cos(x * 9) * (y > .15) + (noise(w, h, 6, seed) - .5) * .8; rim = np.abs(x) > half - .10; rim |= y > .90 - notch; a = np.where(rim, a - 2.0, a); c = ramp(a, r)
    if vein is not None: c = np.where(((np.abs(x) > half - .075) | (y > .925 - notch))[..., None], vein, c)
    put(name, c, on)
petal("petal0", "rosep", 41, None); petal("petal1", "rosed", 42, None); petal("petal2", "pale", 43, G[2])
# rose metal gong: rings round a boss, a crane stamped in it is too small to read, so a flower
w, h = size("gong"); u, v = grid(w, h); x, y = u * 2 - 1, v * 2 - 1; r, t = np.hypot(x, y), np.arctan2(y, x); a = 2.6 + 1.1 * np.cos(r * 17) * (r > .34) + 1.6 * (1 - r) + .9 * (-x - y) * .7 + (noise(w, h, 4, 51) - .5); fl = r < .60 + .10 * np.cos(8 * t); a = np.where((r > .30) & fl & (np.cos(4 * t) ** 2 > .12), a + .9, a); a = np.where(r > .92, 1, a); put("gong", ramp(a, "copper"))
# mother-of-pearl: slow bands of rose, green and blue on pearl
def nacre(name, seed, dark):
    w, h = size(name); u, v = grid(w, h); q = noise(w, h, 14, seed) * 1.7 + u * .8 + v * .5; c = np.stack([.5 + .5 * np.cos(math.tau * (q + o)) for o in (0, .37, .70)], -1); base = ramp(3.4 - dark + (noise(w, h, 5, seed + 1) - .5) * 2, "pearl"); c = base * .80 + c * np.array((84, 44, 70.)) * (.9 - .2 * dark); line = np.abs((q * 2) % 1 - .5) > .46; c[line] *= .80; return c, u, v
c, u, v = nacre("shell", 61, .7); e = np.minimum(np.minimum(u, 1 - u), np.minimum(v, 1 - v)) * 32; c[e < 1.6] = RAMP["plum"][3]; c[(e >= 1.6) & (e < 2.6)] = (255, 244, 238); put("shell", c)
c, u, v = nacre("nacre", 63, 0); put("nacre", c)
# lace with holes: a hem
w, h = size("lace"); u, v = grid(w, h); X, Y = (u * w).astype(int), (v * h).astype(int); x = (u * 3) % 1 * 2 - 1; hole = (np.hypot(x, (v - .42) * 5) < .55) | (np.hypot(((u * 3 + .5) % 1) * 2 - 1, (v - .70) * 6) < .45); on = ~hole & (v < .80 + .18 * np.sqrt(np.clip(1 - x * x, 0, 1))); a = 3.6 + (noise(w, h, 3, 71) - .5) * 1.6 - 1.6 * (v > .86); c = ramp(a, "pale"); c[Y < 3] = G[3]; c[Y == 3] = G[1]; put("lace", c, on)
# ------------------------------------------------------------------ the giant face: open eye, shut lid, lips; a small doll face; the shape of a foe; a wing; a ray of moonlight
w, h = size("eye"); u, v = grid(w, h); x, y = (u - .5) * w, (v - .54) * h; c = ramp(3.6 + 0 * u, "skin"); up = 6.2 * np.sqrt(np.clip(1 - (x / 15) ** 2, 0, 1)); lo = 5.6 * np.sqrt(np.clip(1 - (x / 14) ** 2, 0, 1)); white = (y > -up) & (y < lo); c[white] = (250, 240, 236); ir = np.hypot(x, y * 1.05); k = white & (ir < 5.8); c[k] = ramp(4.6 - ir[k] * .62, hx("ffe6a0 ffb8c8 f0689a c02a72 7a104e 3a0628")[::-1]); c[white & (ir < 2.3)] = (30, 4, 24); c[white & (np.hypot(x + 2, y + 2.4) < 1.5)] = (255, 255, 255); c[(y <= -up + .4) & (y > -up - 2.4) & (np.abs(x) < 15.4)] = (34, 10, 26); c[white & (y < -up + 2.2)] = np.where((ir < 5.8)[..., None], c, (206, 176, 190))[white & (y < -up + 2.2)]; c[(y >= lo - .7) & (y < lo + .5) & (np.abs(x) < 13)] = (156, 52, 88); put("eye", c, (y > -up - 2.4) & (y < lo + .5) & (np.abs(x) < 15.4) & ((np.abs(x) < 13.6) | (np.abs(y) < 2.4)))
w, h = size("lid"); u, v = grid(w, h); x, y = (u - .5) * w, (v - .5) * h; c = ramp(3.9 - .8 * v + 0 * u, "skin"); c = over(c, np.clip(1 - np.hypot(x / 15, (y + 1) / 6.5), 0, 1) * .75, (226, 96, 128)); b = 4.6 * np.sqrt(np.clip(1 - (x / 15) ** 2, 0, 1)); k = (y > b - 1.2) & (y < b + 1.2) & (np.abs(x) < 15); c[k] = (38, 10, 28); k = (y >= b + 1.0) & (y < b + 3.6) & ((np.abs(x).astype(int)) % 3 == 0) & (np.abs(x) < 14); c[k] = (60, 18, 42); put("lid", c, np.hypot(x / 15.6, (y - .4) / 7.4) < 1)
w, h = size("lips"); u, v = grid(w, h); x, y = (u - .5) * 2, (v - .5) * 2; top = -.66 * (1 - np.abs(x) ** 1.4) ** .9 * (1 - .28 * np.exp(-(x * 6) ** 2)) ; bot = .84 * np.sqrt(np.clip(1 - x * x * 1.02, 0, 1)) - .10; mid = .02 - .16 * np.abs(x) ** 2 + .07 * np.cos(x * 9); c = ramp(3.4 + 0 * u, "skin"); k = (y > top) & (y < bot) & (np.abs(x) < .92); c[k] = ramp(2.5 + 1.3 * (np.hypot(x[k] * 1.1, (y[k] - .36) * 2.2) < .5) - .5 * (y[k] < 0), "rosep"); k2 = k & (np.abs(y - mid) < .10); c[k2] = (112, 18, 52); put("lips", c, k)
w, h = size("face"); u, v = grid(w, h); X, Y = (u * w).astype(int), (v * h).astype(int); c = ramp(4.2 - 1.0 * v + (noise(w, h, 6, 81) - .5) * .6, "skin"); hair = (Y < 5) | (Y < 9 - np.abs(X - 11.5) * -.35) & (np.abs(X - 11.5) > 7.5); c[hair] = RAMP["hair"][2]
for s in (0, 1):
    q = lambda a, b: (slice(a[1], b[1]), slice(a[0], b[0]) if s == 0 else slice(w - b[0], w - a[0])); c[q((4, 11), (10, 12))] = (30, 8, 22); c[q((5, 12), (9, 15))] = (252, 240, 238); c[q((6, 12), (8, 15))] = (150, 26, 84); c[q((4, 8), (9, 9))] = (70, 30, 44); c[q((3, 16), (7, 18))] = (244, 156, 156)
c[18:20, 10:14] = RAMP["rosed"][2]; c[7:9, 11:13] = RAMP["rosed"][3]; put("face", c)
w, h = size("figure"); im = Image.new("L", (w * 8, h * 8)); d = ImageDraw.Draw(im); d.ellipse((40, 6, 88, 56), fill=255); d.polygon([(30, 62), (98, 62), (86, 128), (92, 188), (68, 188), (64, 136), (60, 188), (36, 188), (42, 128)], fill=255); d.polygon([(30, 62), (18, 130), (34, 132), (46, 80)], fill=255); d.polygon([(98, 62), (110, 130), (94, 132), (82, 80)], fill=255); m = np.asarray(im.resize((w, h), Image.BOX)) > 110; put("figure", np.full((h, w, 3), RAMP["plum"][1]), m)
w, h = size("wing"); u, v = grid(w, h); a = 3.2 + 1.2 * np.cos(u * math.tau * 5) - 2. * v + (noise(w, h, 4, 85) - .5); a = np.where((u * 5) % 1 < .12, .6, a); c = ramp(a, "rosep"); c[(v < .14)] = G[3]; put("wing", c, v < .82 + .18 * np.sqrt(np.clip(1 - ((u * 5) % 1 * 2 - 1) ** 2, 0, 1)))
w, h = size("ray"); u, v = grid(w, h); a = 4.6 - 3.6 * np.abs(u * 2 - 1) ** 1.3 + (noise(w, h, 5, 87) - .5); put("ray", ramp(a, "pale"), np.abs(u * 2 - 1) < .96)
# ------------------------------------------------------------------ stuffs of the models
def stuff(name, r, f, seed): w, h = size(name); u, v = grid(w, h); X, Y = (u * w).astype(int), (v * h).astype(int); n = lambda s, k=0: noise(w, h, s, seed + k) - .5; put(name, ramp(f(u, v, X, Y, n), r))
stuff("lacquer", "lacquer", lambda u, v, X, Y, n: 1.4 + n(9) * 1.6 + n(3, 1) * .5 + 2.2 * (np.abs(u - v * .5 - .28) < .035) + 1.0 * (np.abs(u - v * .5 - .40) < .02), 101)
stuff("gold", "gold", lambda u, v, X, Y, n: 3.0 + n(7) * 2.4 + n(3, 1) * 1.4 - 1.2 * (Y % 11 == 0) + .8 * (Y % 11 == 1), 102)
stuff("steel", "steel", lambda u, v, X, Y, n: 3.2 + n(8) * 2.4 + n(3, 1) * .9 + .9 * np.sin(u * 14 + v * 5), 103)
stuff("pearl", "pearl", lambda u, v, X, Y, n: 3.7 + n(8) * 2.2 + n(4, 1) * .8, 104)
stuff("bark", "bark", lambda u, v, X, Y, n: 2.4 + n(3) * 2.0 - 1.5 * ((X + (noise(32, 32, 6, 9) * 6).astype(int)) % 6 == 0) + 1.2 * (noise(32, 32, 4, 11) > .82), 105)
stuff("stone", "stone", lambda u, v, X, Y, n: 3.4 + n(7) * 1.8 + n(2.5, 1) * 1.2, 106)
stuff("rosep", "rosep", lambda u, v, X, Y, n: 1.2 + 3.2 * (1 - v) + .5 * np.cos(u * 26) + n(6) * 1.2 - 1.6 * (Y > 29), 107)
stuff("rosed", "rosed", lambda u, v, X, Y, n: 1.1 + 3.0 * (1 - v) + .5 * np.cos(u * 26) + n(6) * 1.2, 108)
stuff("pale", "pale", lambda u, v, X, Y, n: 1.4 + 3.2 * (1 - v) + .5 * np.cos(u * 26) + n(6) * 1.0, 109)
stuff("skin", "skin", lambda u, v, X, Y, n: 3.6 + n(10) * 1.5 + n(4, 1) * .4, 110)
stuff("hair", "hair", lambda u, v, X, Y, n: 1.7 + 1.2 * np.cos(u * 42 + n(8) * 4) + 1.6 * np.exp(-((v - .35) * 7) ** 2) + n(3) * .8, 111)
stuff("copper", "copper", lambda u, v, X, Y, n: 2.9 + n(7) * 2.4 + n(3, 1) * 1.2 + .8 * (Y % 9 == 1) - 1.1 * (Y % 9 == 0), 112)
stuff("plum", "plum", lambda u, v, X, Y, n: 2.0 + n(8) * 2.0 + .9 * np.sin(u * 19 + n(9) * 3), 113)
stuff("wood", "wood", lambda u, v, X, Y, n: 3.2 + n(3) * 1.3 - 1.1 * ((X + (noise(32, 32, 9, 12) * 5).astype(int)) % 8 == 0) + n(12, 3) * 1.2, 114)
stuff("feather", "rosep", lambda u, v, X, Y, n: 3.3 - 2.6 * np.abs(u * 2 - 1) ** 2 + .9 * np.sign(np.sin((v * 32 + np.abs(X - 15.5) * .8) * 1.5)) * .6 + n(6) - 2. * (np.abs(X - 15.5) < 1), 115)
stuff("cloud", "cloud", lambda u, v, X, Y, n: 1.0 + 4.2 * (1 - v) + n(7) * 1.6, 116)
w, h = size("brocade"); u, v = grid(w, h); c = ramp(2.0 + (noise(w, h, 8, 121) - .5) * 1.8, "rosed")
for cx, cy in ((.25, .25), (.75, .75)): x, y = (u - cx) * w, (v - cy) * h; r, t = np.hypot(x, y), np.arctan2(y, x); k = np.abs(r - 5 - np.cos(6 * t)) < .8; c[k] = G[3]; c[r < 1.8] = G[4]; k = (r < 3.6) & (r >= 1.8) & (np.cos(6 * t) > 0); c[k] = RAMP["pale"][2]
w, h = size("brocade"); u, v = grid(w, h); X, Y = (u * w).astype(int), (v * h).astype(int); c = ramp(2.6 + .9 * np.sin(u * math.tau * 2) + .5 * np.sin(v * math.tau) + (noise(w, h, 4, 47, True) - .5) * .8, "rosed")      # wine silk with fine gold blossoms
for by in range(4):
    for bx in range(4):
        x, y = bx * 8 + 4 * (by % 2) + 1, by * 8 + 2
        for dx, dy, k in ((0, -1, 4), (-1, 0, 4), (1, 0, 4), (0, 1, 2), (0, 0, 5)): c[(y + dy) % h, (x + dx) % w] = G[k] if k != 5 else RAMP["rosep"][5]
put("brocade", c)
w, h = size("bride"); u, v = grid(w, h); a = 3.5 + .9 * np.cos(u * math.tau * 4) + (noise(w, h, 7, 125) - .5) * 1.2; c = ramp(a, "pearl")
for cx, cy in ((.2, .2), (.7, .45), (.3, .75), (.85, .9)): r = np.hypot((u - cx) * w, (v - cy) * h); c[r < 2.2] = RAMP["pale"][1]; c[r < 1] = G[4]
put("bride", c)
w, h = size("peony"); u, v = grid(w, h); x, y = u * 2 - 1, v * 2 - 1; r, t = np.hypot(x, y), np.arctan2(y, x); a = 5.0 - 3.8 * r + 1.1 * np.cos(t * 7 + r * 9) * (r > .2) + .8 * np.cos(r * 24); c = ramp(a, "rosep"); c[r < .16] = G[4]; c[(r < .22) & (r >= .16)] = G[2]; put("peony", c, r < .90 + .09 * np.cos(t * 7))
# ------------------------------------------------------------------ the three painted ladies on lacquer
def panel(name, robe, trim, pose):
    w, h = size(name); S = 6; im = Image.new("RGB", (w * S, h * S), tuple(int(q) for q in RAMP["lacquer"][1])); d = ImageDraw.Draw(im); T = lambda c: tuple(int(q) for q in c); p = lambda q, c: d.polygon([(x * S, y * S) for x, y in q], fill=T(c)); R = RAMP[robe]; e = lambda x, y, a, b, c: d.ellipse(((x - a) * S, (y - b) * S, (x + a) * S, (y + b) * S), fill=T(c)); l = lambda q, wd, c: d.line([(x * S, y * S) for x, y in q], fill=T(c), width=int(wd * S), joint="curve")
    e(17 if pose != 1 else 7, 9, 5.4, 5.4, G[3]); e(17 if pose != 1 else 7, 9, 4.5, 4.5, RAMP["pale"][4])                                           # a moon behind her
    l([(0, 44), (6, 40), (5, 34)], 1, RAMP["bark"][4]); [e(x, y, 1.5, 1.5, RAMP["rosep"][3]) for x, y in ((5, 33), (2, 41), (7, 38))]
    s = (-1, 1, 1)[pose]; X = lambda x: 12 + s * (x - 12); q = lambda *v: [(X(x), y) for x, y in v]
    p(q((9.5, 21), (14.5, 21), (15.5, 30), (21, 50), (4, 52), (8.5, 30)), R[2]); p(q((11, 30), (13, 30), (16, 51), (9, 52)), R[4]); p(q((8.5, 30), (4, 52), (1, 49), (6.5, 33)), RAMP[trim][3])
    arm = ((9.5, 22), (4, 17), (3, 10)) if pose == 0 else ((9.5, 22), (4, 25), (2.5, 33)) if pose == 1 else ((9.5, 22), (3, 20), (1.5, 26)); l(q(*arm), 2.2, R[3]); e(X(arm[2][0]), arm[2][1], 1.1, 1.1, RAMP["skin"][4]); x, y = arm[1]; p(q((x - .8, y), (x + 2, y), (x + 1.6, y + 9), (x - 1.8, y + 8)), R[1])
    arm = ((14.5, 22), (20, 19), (21, 13)) if pose != 1 else ((14.5, 22), (19, 16), (17, 10)); l(q(*arm), 2.2, R[3]); e(X(arm[2][0]), arm[2][1], 1.1, 1.1, RAMP["skin"][4]); x, y = arm[1]; p(q((x - 1.6, y), (x + 1, y), (x + 1.8, y + 9), (x - 1, y + 9)), R[1])
    p(q((9.2, 28), (14.8, 28), (15.2, 31), (8.8, 31)), G[3]); e(X(12), 13.6, 4.1, 4.9, RAMP["hair"][1]); e(X(12), 15.9, 3.0, 3.6, RAMP["skin"][4]); e(X(12), 18., .8, .4, RAMP["rosed"][3]); e(X(8.6), 11.5, 1.9, 1.9, RAMP["hair"][1]); e(X(15.4), 11.5, 1.9, 1.9, RAMP["hair"][1]); p(q((9.6, 10.8), (14.4, 10.8), (14.8, 7.6), (13.2, 9), (12, 6.6), (10.8, 9), (9.2, 7.6)), G[4])
    c = np.asarray(im.resize((w, h), Image.LANCZOS), float).copy(); fx = int(X(12)) if s > 0 else 12
    for yy, row in enumerate(("hhhhh", "hsssh", "hssssh"[:5], "hdsdh", "hsssh", "hcrch", ".sss.", "..s..")):               # a small painted face: parted hair, two short lashes, red lips
        for xx, k in enumerate(row):
            if k != ".": c[12 + yy, fx - 2 + xx] = {"h": RAMP["hair"][1], "s": (253, 226, 210), "d": (122, 48, 66), "c": (246, 176, 176), "r": (196, 34, 72)}[k]
    Y, Xx = np.mgrid[0:h, 0:w]; b = np.minimum(np.minimum(Xx, w - 1 - Xx), np.minimum(Y, h - 1 - Y)); c[b == 0] = G[1]; c[b == 1] = G[3]; put(name, c)
panel("panel0", "rosep", "pale", 0); panel("panel1", "steel", "rosed", 1); panel("panel2", "pearl", "rosep", 2)
# ------------------------------------------------------------------ the sigil: double ring, band of knots and blossoms, and the figure (moon, hare, bow, blossoming bough)
def sigil():
    S = 4; n = 256 * S; im = Image.new("L", (n, n)); d = ImageDraw.Draw(im); C = n / 2; R = C * .99; pt = lambda r, a: (C + r * R * math.cos(a), C + r * R * math.sin(a))
    def circ(r, wd): d.ellipse((C - r * R, C - r * R, C + r * R, C + r * R), outline=255, width=int(wd * S))
    def dot(x, y, r, f=255): d.ellipse((C + (x - r) * R, C + (y - r) * R, C + (x + r) * R, C + (y + r) * R), fill=f)
    def way(q, wd, f=255): d.line([(C + x * R, C + y * R) for x, y in q], fill=f, width=int(wd * S), joint="curve"); [d.ellipse((C + x * R - wd * S / 2, C + y * R - wd * S / 2, C + x * R + wd * S / 2, C + y * R + wd * S / 2), fill=f) for x, y in q]
    circ(.985, 3.2); circ(.925, 1.6); circ(.80, 1.8); circ(.765, 1.); circ(.60, 2.6)
    for i in range(12):                                                                # pearls hung in cloth loops between the rings
        a = math.tau * i / 12; q = [pt(.925 - .075 * math.sin(math.pi * k / 10), a + math.tau / 12 * (k / 10)) for k in range(11)]; d.line(q, fill=255, width=int(1.8 * S), joint="curve"); x, y = pt(.875, a); d.ellipse((x - 4.2 * S, y - 4.2 * S, x + 4.2 * S, y + 4.2 * S), fill=255); x, y = pt(.955, a + math.tau / 24); d.ellipse((x - 2 * S, y - 2 * S, x + 2 * S, y + 2 * S), fill=255)
    for i in range(8):                                                                 # the eight faces of the moon in the second band
        a = math.tau * i / 8 + math.pi / 8; x, y = pt(.683, a); r = 8.2 * S; d.ellipse((x - r, y - r, x + r, y + r), fill=255); k = (i - 4) / 4 * 2 * r
        if i: d.ellipse((x - r * .9 + k, y - r * .9, x + r * .9 + k, y + r * .9), fill=0); d.ellipse((x - r, y - r, x + r, y + r), outline=255, width=int(1.2 * S))
        for k in (-1, 0, 1): b = a + math.pi / 8 + k * .055; p, q = pt(.655 - .012 * abs(k), b), pt(.715 + .012 * abs(k), b); d.line([p, q], fill=255, width=int(1.6 * S))
    dot(0, 0, .46); dot(.03, -.03, .425, 0); way([(.18 * math.cos(a), .46 * math.sin(a)) for a in np.linspace(-1.35, 1.35, 1)] or [(0, 0)], 1, 0) if False else None
    bow = [(-.02 + .36 * math.cos(a) - .20, .40 * math.sin(a)) for a in np.linspace(-1.25, 1.25, 24)]; way(bow, 5.4); way([bow[0], (-.24, 0), bow[-1]], 1.6); way([(-.24, 0), (.36, 0)], 2.2); way([(.27, -.05), (.37, 0), (.27, .05)], 2.4)       # bow with an arrow laid on
    [dot(.10 + x, .24 + y, r) for x, y, r in ((.07, .055, .072), (0, 0, .05))]; way([(.09, .21), (.045, .10)], 5); way([(.12, .21), (.105, .09)], 5); way([(.235, .33), (.25, .31)], 7); way([(.10, .355), (.21, .365)], 4)                                                      # the hare
    way([(-.52, .24), (-.40, .30), (-.28, .28), (-.17, .36), (-.05, .38)], 3.4); way([(-.40, .30), (-.36, .40)], 2.4); way([(.52, -.22), (.40, -.30), (.28, -.27), (.16, -.34)], 3.4); way([(.40, -.30), (.38, -.40)], 2.4)      # two blossoming boughs
    for x, y, r in ((-.45, .27, .05), (-.28, .26, .058), (-.35, .41, .044), (-.05, .38, .05), (.45, -.27, .05), (.29, -.28, .058), (.38, -.42, .044), (.15, -.35, .05)):
        for k in range(5): a = k * math.tau / 5 - 1.2; dot(x + r * .72 * math.cos(a), y + r * .72 * math.sin(a), r * .52)
        dot(x, y, r * .28, 0)
    core = im.resize((256, 256), Image.LANCZOS); a = np.asarray(core, float); soft = np.asarray(im.filter(ImageFilter.GaussianBlur(3.2 * S)).resize((256, 256), Image.LANCZOS), float); a = np.maximum(a, np.clip(soft * 1.0, 0, 90)); yy, xx = np.mgrid[0:256, 0:256]; a[np.hypot(xx - 127.5, yy - 127.5) > 127.6] = 0
    u, v = grid(36, 36); fold = 190 + 65 * (.5 + .5 * np.cos(u * math.tau * 2)) * (.7 + .3 * noise(36, 36, 9, 3)); a[0:36, 0:36] = fold                                       # corner 0 0: see-through silk
    r = np.hypot(u - .5, v - .5) * 2; a[0:36, 220:256] = 255 * np.clip(1 - r, 0, 1) ** 1.3                                                                           # corner 1 0: a soft round light
    a[220:256, 0:36] = 255 * np.clip(1 - np.abs(u * 2 - 1), 0, 1) ** 1.2 * (.75 + .25 * noise(36, 36, 6, 7, True))                                                    # corner 0 1: a soft band
    a[220:256, 220:256] = 255 * np.clip(np.clip((1 - r) * 1.35, 0, 1) ** 1.3 * (.45 + .95 * noise(36, 36, 9, 5)), 0, 1)                                                                       # corner 1 1: mist
    a = np.clip(a, 0, 255); return Image.fromarray(np.dstack([np.full((256, 256, 3), 255), a]).astype("uint8"), "RGBA")
if __name__ == "__main__":
    out = sys.argv[1]; Image.fromarray(np.clip(K, 0, 255).astype("uint8"), "RGBA").save(os.path.join(out, "magic_kit_veilb.png"), optimize=True); sigil().save(os.path.join(out, "magic_sign_veilb.png"), optimize=True)
