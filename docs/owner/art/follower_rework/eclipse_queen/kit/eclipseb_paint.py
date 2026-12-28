"""Paints the sheet for the solid things of eclipseb (magic_kit_eclipseb.png, 256x256) and her casting sigil (magic_sign_eclipseb.png, white on clear).   python3 -B eclipseb_paint.py <folder>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {
    "day": (0, 0, 64, 64), "night": (64, 0, 64, 64), "moon": (128, 0, 96, 48), "crack": (128, 48, 48, 16), "rock": (176, 48, 48, 16), "obel": (224, 0, 16, 64), "obel2": (240, 0, 16, 64),
    "ph0": (0, 64, 48, 48), "ph1": (48, 64, 48, 48), "ph2": (96, 64, 48, 48), "ph3": (144, 64, 48, 48), "ph4": (192, 64, 48, 48), "goldv": (240, 64, 16, 48),
    "door": (0, 112, 40, 64), "bite": (40, 112, 48, 48), "ecl": (88, 112, 48, 48), "glass": (136, 112, 48, 48), "gem": (184, 112, 24, 24), "silver": (208, 112, 32, 24), "ebony": (240, 112, 16, 40),
    "gold": (184, 136, 24, 24), "trim": (208, 136, 32, 12), "white": (208, 148, 32, 12),
    "m0": (40, 160, 32, 16), "m1": (72, 160, 32, 16), "m2": (104, 160, 32, 16), "m3": (136, 160, 32, 16), "bell": (168, 160, 24, 24), "tent": (192, 160, 16, 32), "claw": (208, 160, 24, 16), "crystal": (232, 160, 24, 16),
    "gear": (0, 176, 40, 40), "step": (40, 176, 48, 16), "wing": (88, 176, 48, 24), "feather": (136, 176, 24, 16), "carve": (40, 192, 48, 16), "sunball": (208, 176, 32, 16), "fire": (240, 176, 16, 32), "smoon": (160, 192, 32, 16),
    "gl0": (0, 216, 20, 28), "gl1": (20, 216, 20, 28), "gl2": (40, 216, 20, 28), "gl3": (60, 216, 20, 28), "velvet": (80, 216, 24, 24), "slate": (104, 216, 32, 16), "rib": (136, 216, 16, 32), "cloudm": (152, 216, 32, 24), "chain": (184, 216, 24, 12),
}
R = np.random.RandomState(11); S = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array([h >> 16 & 255, h >> 8 & 255, h & 255], float)
def noise(w, h, n, wrap=True, seed=0):
    """soft noise that repeats along the width"""
    r = np.random.RandomState(seed + n * 7); g = r.rand(max(2, h * n // max(w, 1) + 2), n); y = np.linspace(0, g.shape[0] - 1.001, h); x = np.arange(w) / w * n; yi, xi = y.astype(int), x.astype(int); fy, fx = (y - yi)[:, None], (x - xi)[None]; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); a = lambda i, j: g[np.ix_((yi + i), (xi + j) % n)]
    return (a(0, 0) * (1 - fx) + a(0, 1) * fx) * (1 - fy) + (a(1, 0) * (1 - fx) + a(1, 1) * fx) * fy
def ramp(v, cols, levels=7):
    """a picture from a height map in few steps of colour, with a little dither, like painted pixels"""
    h, w = v.shape; d = (np.indices((h, w)).sum(0) % 2 - .5) * .45 / levels; v = np.clip(np.round((v + d) * levels) / levels, 0, 1) * (len(cols) - 1); i = np.minimum(v.astype(int), len(cols) - 2); f = (v - i)[..., None]; c = np.array([H(x) for x in cols]); return c[i] * (1 - f) + c[i + 1] * f
def put(n, rgb, a=255): x, y, w, h = AT[n]; S[y:y + h, x:x + w, :3] = np.clip(rgb, 0, 255); S[y:y + h, x:x + w, 3] = a
def edge(img, hi=1.18, lo=.68):
    img[0] *= hi; img[:, 0] *= (1 + hi) / 2; img[-1] *= lo; img[:, -1] *= (1 + lo) / 2; return img
def grid(n): _, _, w, h = AT[n]; y, x = np.mgrid[0:h, 0:w]; return (x + .5) / w, (y + .5) / h, w, h
GOLDS = (0x4A2808, 0x8A5414, 0xC88A26, 0xF0C052, 0xFFF0B0); SILVERS = (0x3A4058, 0x76809C, 0xB4BCCC, 0xE8ECF2, 0xFFFFFF); EB = (0x08060C, 0x15111C, 0x2A2230, 0x453A48); MOONS = (0x5E5E70, 0x8C8A98, 0xC2BDBE, 0xEAE4DC, 0xFFFDF2)

# ---- the two skies
u, v, w, h = grid("day"); im = ramp(v * .9 + .05, (0x1C5FC4, 0x2F86E4, 0x6FB8F6, 0xBFE4FF, 0xFFE9B8), 9)
for cx, cy, r in ((.30, .60, .13), (.42, .55, .15), (.54, .61, .12), (.72, .28, .09), (.82, .25, .11), (.92, .29, .08), (.10, .30, .08), (.18, .26, .09), (.80, .80, .13), (.92, .76, .11)):
    d = np.hypot(u - cx, (v - cy) * 1.5) / r; m = d < 1; im[m] = ramp(np.clip(1.15 - (v - cy) / r * .55 - d * .25, 0, 1), (0x8FB4DC, 0xD6E6F8, 0xFFFFFF), 4)[m]
d = np.hypot(u - .5, v - .27); a = np.arctan2(v - .27, u - .5); m = (d < .14 + .06 * (np.cos(a * 12) > .2)); im[m] = H(0xFFB52E); im[d < .13] = H(0xFFE06A); im[d < .09] = H(0xFFF8C8); put("day", im)
u, v, w, h = grid("night"); im = ramp(v * .8 + noise(w, h, 5, seed=3) * .25, (0x060716, 0x0D1238, 0x1C2466, 0x3A3590, 0x7A4C9C), 9)
for _ in range(46): x, y = R.randint(0, w), R.randint(0, h); im[y, x] = H([0xFFFFFF, 0xBFD4FF, 0xFFE8B0][R.randint(3)]) * R.uniform(.6, 1)
for x, y in ((8, 10), (52, 40), (14, 44), (54, 8), (30, 54)): im[y - 1:y + 2, x] = im[y, x - 1:x + 2] = H(0xCFE0FF); im[y, x] = H(0xFFFFFF)
d = np.hypot(u - .5, v - .30); e = np.hypot(u - .58, v - .27); m = (d < .19) & (e > .155); im[m] = ramp(np.clip(1.1 - d * 2.4 + noise(w, h, 9, seed=5) * .25, 0, 1), MOONS[1:], 5)[m]; put("night", im)
# ---- the full moon as a map (wraps round), the phases as round tops
def moonface(w, h, n, seed, craters):
    base = .84 + (noise(w, h, n * 2, seed=seed) - .5) * .22; sea = np.clip((noise(w, h, n, seed=seed + 1) - .52) * 6, 0, 1); base -= sea * .55; r = np.random.RandomState(seed); y, x = np.mgrid[0:h, 0:w]
    for _ in range(craters):
        cx, cy, q = r.randint(0, w), r.uniform(.1, .9) * h, r.choice([1.6, 2.2, 3.2, 4.6]); dx = (x - cx + w / 2) % w - w / 2; dy = y - cy; d = np.hypot(dx, dy) / q; base[d < .8] -= .28; m = (d >= .8) & (d < 1.25); base[m] += np.where((dx - dy)[m] > 0, .16, -.12)
    return np.clip(base, 0, 1)
b = moonface(96, 48, 6, 21, 44); put("moon", ramp(np.clip(b * 1.08 - .08, 0, 1), (0x4A4A60, *MOONS), 9)); b = moonface(32, 16, 4, 4, 5); put("smoon", ramp(b, MOONS, 6))
u, v, w, h = grid("crack"); n = noise(w, h, 8, seed=8); im = ramp(n * .5, (0x1A1624, 0x3A3444, 0x6E6878), 5); g = np.abs(v - .5 - .3 * np.sin(u * 14) * (n - .2)) < .09; im[g] = H(0xFFB845); put("crack", im)
u, v, w, h = grid("rock"); put("rock", ramp(np.clip(noise(w, h, 9, seed=12) * .7 + noise(w, h, 4, seed=13) * .4, 0, 1), MOONS[:4], 6))
face = moonface(48, 48, 5, 33, 9); u, v, w, h = grid("ph0"); X, Y = u * 2 - 1, 1 - v * 2; d = np.hypot(X, Y)
for i, k in enumerate((.62, 0., -.55, -2., 2.)):                 # where the shadow's edge lies: crescent, half, gibbous, full, and the dark moon with a burning rim
    lim = k * np.sqrt(np.clip(1 - Y * Y, 0, 1)); lit = X > lim; im = np.where(lit[..., None], ramp(face, MOONS, 7), ramp(face * .6, (0x0A0912, 0x1A1826, 0x343044), 5)); e = np.abs(X - lim) < .045; im[e & (d < .9)] = H(0x8E8A98)
    rim = d > .86; im[rim] = ramp(.45 + .45 * (Y - X) / 1.4 + .12 * (np.arctan2(Y, X) * 16 / math.pi % 2 > 1), GOLDS, 5)[rim]
    if i == 4: m = (d > .70) & ~rim; im[m] = ramp(np.clip((d - .70) / .16, 0, 1) * .8 + noise(w, h, 12, seed=6) * .3, (0x1A0A06, 0xA8380C, 0xE8701A, 0xFFD070), 6)[m]
    put(f"ph{i}", im)
# ---- metals, stones
def metal(n, cols, seed=1): u, v, w, h = grid(n); put(n, ramp(np.clip(.60 + .22 * np.sin((u * 1.6 + v) * 7) + (noise(w, h, 6, seed=seed) - .5) * .35, 0, 1), cols, 6))
metal("gold", GOLDS); metal("silver", SILVERS, 4); metal("white", (0x7A5C34, 0xB8925A, 0xECD09A, 0xFFF0CC, 0xFFFFFF), 2)
def carved(n, cols, motif, dark=.18):
    u, v, w, h = grid(n); b = .62 + .16 * (.5 - v); b[0] = .95; b[1] = .8; b[-1] = .15; b[-2] = .3; m = motif(u, v, w, h); s = np.roll(m, 1, 0); b[s & ~m] = .95; b[m] = dark; put(n, ramp(b, cols, 7))
def phases(u, v, w, h):
    k = np.floor(u * w / 8); x = u * w - k * 8 - 4; y = (v - .5) * h; d = np.hypot(x, y); lim = np.array([-2, -.5, .5, -9])[(k % 4).astype(int)]; return (d < 2.9) & (x > lim)
carved("trim", GOLDS, phases); carved("carve", SILVERS, lambda u, v, w, h: np.abs((v - .5) * h - 3 * np.sin(u * w * math.pi / 8)) < 1.1, .3)
u, v, w, h = grid("goldv"); im = ramp(np.clip(1 - np.abs(u - .42) * 1.5, 0, 1), GOLDS, 7); im[0] *= .6; im[-1] *= .6; im[1] *= 1.2; put("goldv", im)
u, v, w, h = grid("claw"); put("claw", ramp(np.clip(.75 - np.abs((u * 3) % 1 - .5) * .9 + .2 * (1 - v), 0, 1), GOLDS, 6))
def ebon(n, seed): u, v, w, h = grid(n); return ramp(np.clip(noise(w, h, 5, seed=seed) * .8 + .12, 0, 1), EB, 6)
put("ebony", edge(ebon("ebony", 2), 2.2, .5)); im = ebon("step", 9); im[0:2] = H(0xF0C052); im[2] = H(0x8A5414); im[13] = H(0x8A5414); im[8, ::2] = H(0xB07622); put("step", im); im = ebon("velvet", 5); put("velvet", im)
u, v, w, h = grid("slate"); put("slate", ramp(noise(w, h, 7, seed=31) * .8 + .1, (0x23202E, 0x45414F, 0x77727E, 0xA8A2A8), 6))
for n, sd in (("obel", 3), ("obel2", 6)):                         # black stone with gold signs of the sky cut in, from the top down
    u, v, w, h = grid(n); im = ebon(n, sd) * 1.25; im[:, 0] = im[:, 0] * 2.2 + 16; im[:, -1] *= .5; im[:, 1] = H(0x6A4412); im[:, -2] = H(0x4A2C0A); P = Image.fromarray(np.clip(im, 0, 255).astype(np.uint8)); D = ImageDraw.Draw(P); G, g = "#F0C052", "#B07622"
    for k in range(5):
        y = 7 + k * 12; z = (k + (sd == 6) * 2) % 5
        if z == 0: D.ellipse((4, y - 4, 11, y + 3), outline=G); D.rectangle((7, y - 1, 8, y), fill=G)
        elif z == 1: D.pieslice((4, y - 4, 11, y + 3), 90, 270, fill=G); D.pieslice((6, y - 3, 11, y + 2), 90, 270, fill="#120E16")
        elif z == 2: [D.line((4, y - 3 + 3 * j, 11, y - 3 + 3 * j), fill=(G, g, G)[j]) for j in range(3)]
        elif z == 3: D.line((7, y - 4, 7, y + 4), fill=G); D.line((8, y - 4, 8, y + 4), fill=g); D.line((4, y - 1, 11, y - 1), fill=G); D.point([(4, y - 4), (11, y - 4)], fill=G)
        else: D.line((4, y + 3, 7, y - 4, 8, y - 4, 11, y + 3), fill=G); D.line((6, y + 1, 9, y + 1), fill=g)
    put(n, np.array(P, float))
# ---- faces of suns
u, v, w, h = grid("bite"); X, Y = u * 2 - 1, 1 - v * 2; d = np.hypot(X, Y); a = np.arctan2(Y, X); put("bite", ramp(np.clip(1.15 - d * .55 + .10 * np.cos(a * 16) * (d > .55) + (noise(w, h, 9, seed=2) - .5) * .3 - .35 * ((d > .52) & (d < .58)), 0, 1), (0x8A3208, 0xE8701A, 0xFFB030, 0xFFE27A, 0xFFF9D8), 7))
im = ramp(np.clip(noise(w, h, 5, seed=7) * .5, 0, 1), EB, 4); c = np.clip((d - .60) / .12, 0, 1); m = d > .60; im[m] = ramp(np.clip(1.1 - (d - .60) * 2.3 + .16 * np.cos(a * 24), 0, 1), (0x5A1C06, 0xC84A10, 0xF08A20, 0xFFD060, 0xFFF6CC), 7)[m]; put("ecl", im)
u, v, w, h = grid("glass"); X, Y = u, 1 - v * 2; d = np.hypot(X, Y); f = moonface(48, 48, 4, 55, 5); im = ramp(np.clip(.36 + .30 * f + .24 * np.exp(-((X * .8 + Y * .6 - .25) / .10) ** 2) + .14 * np.exp(-((X * .8 + Y * .6 + .12) / .05) ** 2), 0, 1), (0x36507E, 0x7C9CC8, 0xBCD4EC, 0xF0F8FF, 0xFFFFFF), 8); put("glass", im)
u, v, w, h = grid("gem"); X, Y = u * 2 - 1, v * 2 - 1; a = np.arctan2(Y, X); d = np.maximum(np.abs(X), np.abs(Y)); k = np.floor(a / math.pi * 6); put("gem", ramp(np.clip(.45 + .4 * ((k * 5) % 3) / 2 + .15 * (d < .45), 0, 1), (0x4A86C0, 0x9CD8F4, 0xDDF8FF, 0xFFFFFF), 5))
u, v, w, h = grid("crystal"); put("crystal", ramp(np.clip(.25 + .5 * (np.floor(u * 4) % 2) + .25 * (1 - v), 0, 1), (0x140E20, 0x3A2C52, 0x7C68A0, 0xF0D8F8), 6))
u, v, w, h = grid("sunball"); put("sunball", ramp(np.clip(.55 + (noise(w, h, 6, seed=9) - .5) * .8, 0, 1), (0xC84A10, 0xF08A20, 0xFFC040, 0xFFF0B0), 6))
u, v, w, h = grid("fire"); put("fire", ramp(np.clip(v * .95 + (noise(w, h, 4, seed=2) - .5) * .4, 0, 1), (0xB02C08, 0xF06A14, 0xFFB030, 0xFFEFA8), 7))
for i, cols in enumerate(((0x4E4C5C, 0x8C8A98, 0xD0CCCC, 0xFFFDF2), (0x4A90B8, 0x9AD4EC, 0xE4FAFF, 0xFFFFFF), (0x5A1E10, 0xA84420, 0xE07A38, 0xFFC080), (0x100C18, 0x241C30, 0x40324C, 0xF0A830))): put(f"m{i}", ramp(moonface(32, 16, 4, 60 + i, 6) if i < 3 else np.clip(np.where(np.abs(noise(32, 16, 6, seed=77) - .5) < .06, 1, noise(32, 16, 6, seed=78) * .6), 0, 1), cols, 6))
# ---- the painted ceiling door: arched stars and gold nails on black boards
u, v, w, h = grid("door"); im = ramp(np.clip(.25 + noise(w, h, 5, seed=41) * .45 + .12 * v, 0, 1), (0x0A0A20, 0x151A44, 0x25306E, 0x3C4A94), 6); im[:, ::10] *= .55
P = Image.fromarray(np.clip(im, 0, 255).astype(np.uint8)); D = ImageDraw.Draw(P)
D.ellipse((9, 21, 31, 43), fill="#F0C052"); D.ellipse((14, 19, 34, 39), fill="#151A44"); st = lambda x, y, c: (D.line((x - 2, y, x + 2, y), fill=c), D.line((x, y - 2, x, y + 2), fill=c), D.point((x, y), fill="#FFFFFF"))
[st(x, y, "#F0C052") for x, y in ((8, 10), (27, 28), (31, 12), (10, 52), (30, 54), (20, 8), (20, 48))]; [D.point((x, y), fill="#CFE0FF") for x, y in ((14, 15), (25, 18), (34, 44), (6, 34), (15, 58), (25, 60), (34, 30), (5, 22))]
D.rectangle((0, 0, 39, 63), outline="#B07622"); D.rectangle((1, 1, 38, 62), outline="#F0C052"); [D.rectangle((x, y, x + 1, y + 1), fill="#FFF0B0") for x in (3, 19, 35) for y in (3, 59)]; [D.rectangle((x, y, x + 1, y + 1), fill="#FFF0B0") for x in (3, 35) for y in (17, 31, 45)]; put("door", np.array(P, float))
# ---- soft living things
u, v, w, h = grid("bell"); put("bell", ramp(np.clip(.35 + .35 * v + .25 * np.cos(u * tau) if False else .30 + .45 * v + .22 * (np.cos(u * 8 * 2 * math.pi) > .55), 0, 1), (0x5C7CC0, 0xA0C4EC, 0xDCF2FF, 0xFFFFFF), 6))
u, v, w, h = grid("tent"); m = (np.abs(((u * 4) % 1) - .5 + .22 * np.sin(v * 9 + np.floor(u * 4) * 2)) < .17) & (v < .55 + .45 * ((np.floor(u * 4) * 3) % 4) / 3); put("tent", ramp(np.clip(1 - v * .7, 0, 1), (0x6C8CD0, 0xB8D4F4, 0xFFFFFF), 5), np.where(m, 255, 0))
u, v, w, h = grid("rib"); m = np.abs(u - .5 + .18 * np.sin(v * 12)) < .30 + .10 * np.sin(v * 31); put("rib", ramp(np.clip(.9 - np.abs(u - .5) * 1.2, 0, 1), (0xA8B8E8, 0xF0E4F8, 0xFFFFFF), 5), np.where(m, 255, 0))
u, v, w, h = grid("wing"); k = u * 6; tip = .52 + .48 * np.sin(np.clip(u * 1.25, 0, 1) * 2.4) - .10 * ((k % 1 - .5) ** 2) * 4; im = ramp(np.clip(1.0 - v * .32 - .22 * (np.abs(k % 1 - .5) > .40) - .15 * (np.abs(v - .42) < .03), 0, 1), (0xE0A850, 0xF6DC9C, 0xFFF9E6, 0xFFFFFF), 6); put("wing", im, np.where(v < tip, 255, 0))
u, v, w, h = grid("feather"); put("feather", ramp(np.clip(.95 - .30 * ((np.floor(u * 6) + np.floor(v * 4)) % 2) * (v % .25 > .12), 0, 1), (0xE8C078, 0xFFF0D0, 0xFFFFFF), 5))
u, v, w, h = grid("cloudm"); put("cloudm", ramp(np.clip(1.1 - v * .7 + (noise(w, h, 6, seed=20) - .5) * .4, 0, 1), (0xD8A878, 0xF6E0C4, 0xFFFFFF), 5))
# ---- the gear face, the signs of judgement
u, v, w, h = grid("gear"); X, Y = u * 2 - 1, v * 2 - 1; d = np.hypot(X, Y); a = np.arctan2(Y, X); m = (d < .84 + .16 * (np.cos(a * 14) > 0)) & ~((d > .30) & (d < .62) & (np.abs(((a / (2 * math.pi) * 5) % 1) - .5) < .36)); put("gear", ramp(np.clip(.62 + .3 * (-X - Y) / 2 - .3 * ((d > .70) & (d < .75)) + (noise(w, h, 5, seed=4) - .5) * .2, 0, 1), GOLDS, 6), np.where(m, 255, 0))
u, v, w, h = grid("chain"); put("chain", ramp(np.clip(.5 + .4 * np.cos(u * 6 * math.pi), 0, 1), GOLDS, 5))
def sign(D, i, x, y, s, c, wd):
    L = lambda *p: D.line([(x + a * s, y + b * s) for a, b in zip(p[::2], p[1::2])], fill=c, width=wd, joint="curve"); O = lambda a, b, r: D.ellipse((x + (a - r) * s, y + (b - r) * s, x + (a + r) * s, y + (b + r) * s), outline=c, width=wd)
    if i == 0: L(0, -1, 0, 1); L(-.6, -.45, .6, -.45); L(-.6, -.45, -.6, .05); L(.6, -.45, .6, .05); L(-.4, 1, .4, 1)      # the scales
    elif i == 1: O(0, -.45, .42); L(0, 0, 0, 1); L(-.45, .5, .45, .5); D.ellipse((x - .1 * s, y - .55 * s, x + .1 * s, y - .35 * s), fill=c)
    elif i == 2: L(-.55, 1, 0, -1, .55, 1); L(-.55, .1, .55, .1); L(0, .1, 0, .75)
    else: L(.45, -1, -.35, -.35, .45, .25, -.45, 1); L(-.55, -.8, -.1, -1)
for i in range(4):
    P = Image.new("L", (20, 28), 0); D = ImageDraw.Draw(P); sign(D, i, 9.5, 13.5, 11, 255, 3); m = np.array(P) > 100; o = np.array(P.filter(__import__("PIL.ImageFilter", fromlist=["x"]).MaxFilter(3))) > 100; u, v, w, h = grid(f"gl{i}"); im = ramp(1 - v * .8, (0xE8701A, 0xFFC040, 0xFFF6CC), 5); im[o & ~m] = H(0x5A1C06); put(f"gl{i}", im, np.where(o, 255, 0))

# ---- the sigil: a judge's sun. Outer: two rings with rays that lean; script: her four signs between the faces of the moon; figure: scales of sun and moon in an eight-pointed star
def sigil():
    N = 1024; P = Image.new("L", (N, N), 0); D = ImageDraw.Draw(P); c = N / 2; ring = lambda r, wd, f=255: D.ellipse((c - r * c, c - r * c, c + r * c, c + r * c), outline=f, width=wd); at = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c); tau = 2 * math.pi
    ring(.985, 9); ring(.955, 4); ring(.83, 7)
    for k in range(48): a = tau * k / 48; big = k % 3 == 0; D.polygon([at(.84, a - .045 * (1.3 if big else .5)), at(.84, a + .045 * (1.3 if big else .5)), at(.94 if big else .885, a + .05)], fill=255 if big else 150)
    ring(.795, 5); ring(.61, 5)
    for k in range(16):
        a = tau * (k + .5) / 16; x, y = at(.70, a)
        if k % 2: sign(D, k // 2 % 4, x, y, 44, 255, 10)
        else:
            r = 34; D.ellipse((x - r, y - r, x + r, y + r), outline=255, width=6); q = (k // 2) % 4
            if q == 0: D.pieslice((x - r, y - r, x + r, y + r), 90, 270, fill=255)
            elif q == 1: D.ellipse((x - r, y - r, x + r, y + r), fill=255)
            elif q == 2: D.pieslice((x - r, y - r, x + r, y + r), -90, 90, fill=255)
            else: D.ellipse((x - 14, y - 14, x + 14, y + 14), fill=255)
    for k in range(8): a = tau * k / 8 + tau / 16; l = .575 if k % 2 == 0 else .44; D.line((at(.24, a - .32), at(l, a), at(.24, a + .32)), fill=255, width=8, joint="curve"); D.line((at(.30, a), at(l - .10, a)), fill=170, width=5)
    ring(.24, 9); D.ellipse((c - .19 * c, c - .19 * c, c + .19 * c, c + .19 * c), fill=235); D.ellipse((c - .10 * c, c - .21 * c, c + .24 * c, c + .13 * c), fill=0); ring(.24, 9)
    a = np.array(P.resize((256, 256), Image.LANCZOS)); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; return Image.fromarray(o)
if __name__ == "__main__":
    used = np.zeros((256, 256), int)
    for n, (x, y, w, h) in AT.items(): assert x + w <= 256 and y + h <= 256 and not used[y:y + h, x:x + w].any(), n; used[y:y + h, x:x + w] = 1
    Image.fromarray(S).save(os.path.join(sys.argv[1], "magic_kit_eclipseb.png")); sigil().save(os.path.join(sys.argv[1], "magic_sign_eclipseb.png"))
