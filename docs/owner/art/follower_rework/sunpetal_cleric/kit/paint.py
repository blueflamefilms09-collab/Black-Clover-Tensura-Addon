"""Paints the two pictures of the Sunpetal Cleric's magic: magic_sign_sunpetal.png (the sunflower sigil, white on transparent) and magic_kit_sunpetal.png (the sheet of the solid things, 256x256).
  python3 -B paint.py <folder of the pictures>
The alpha of the sheet is a height map: what is low burns away first when a thing withers (shaders/core/follower_magic.fsh)."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
tau = 2 * math.pi
# where a thing lies on the sheet: x, y, wide, high. A cut-out has its foot at the bottom
AT = {"stem": (0, 0, 256, 16), "rib": (0, 16, 64, 8), "cream": (64, 16, 16, 8), "petal": (0, 24, 32, 64), "low": (32, 24, 32, 64), "disc": (64, 24, 64, 64), "leaf": (128, 24, 48, 64), "sepal": (176, 24, 64, 32), "ring": (176, 56, 64, 32),
      "shell": (0, 88, 64, 40), "bee": (64, 88, 64, 32), "face": (64, 120, 24, 24), "heart": (88, 120, 16, 16), "wax": (128, 88, 48, 32), "daisy": (176, 88, 64, 16), "gold": (176, 104, 64, 16), "cloth": (0, 144, 48, 80), "plum": (48, 144, 48, 80), "under": (96, 144, 48, 80), "sprout": (144, 128, 32, 32), "soil": (176, 128, 32, 32), "blade": (208, 128, 32, 32)}
S = np.zeros((256, 256, 4)); hexc = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float)
def ramp(cols, k): return hexc(cols[max(0, min(len(cols) - 1, int(k * len(cols))))])
def paint(name, f):
    x0, y0, w, h = AT[name]
    for y in range(h):
        for x in range(w):
            q = f(x, y, w, h)
            if q is not None: S[y0 + y, x0 + x] = (*q[0], 255 * q[1])
def noise(w, h, sx, sy, seed): g = np.random.RandomState(seed).rand(-(-h // sy), -(-w // sx)); return np.kron(g, np.ones((sy, sx)))[:h, :w]
SUN = (0xB4500F, 0xD9761A, 0xF09A22, 0xFBB72E, 0xFFCF45, 0xFFE27A); GREEN = (0x23401F, 0x33592A, 0x477634, 0x619440, 0x86B453, 0xAFCF6E); SEED = (0x24110F, 0x3A1D17, 0x56301C, 0x774826, 0x9C6830); CREAM = (0xC9A98C, 0xE0C8A8, 0xF2E2C4, 0xFBF2DC, 0xFFFBEE); PLUM = (0x35122C, 0x4F1B3B, 0x6E284B, 0x8C3A5A, 0xAB5570); WAX = (0xA8641A, 0xCB8424, 0xE6A636, 0xF5C558, 0xFFE08C)

def stem(x, y, w, h):
    n, m = N1[y, x], N2[y, x]; k = .22 + .5 * n + .22 * m
    if (y * 5 + 3) % 16 < 3: k -= .16                                            # long furrows
    if (x * 7 + y * 13) % 41 == 0: return hexc(0xD6E8A0), 1                        # hairs
    return ramp(GREEN, k), .7 + .3 * m
N1, N2 = noise(256, 16, 16, 1, 3), noise(256, 16, 5, 1, 4); paint("stem", stem)
paint("rib", lambda x, y, w, h: (ramp((0x7A431A, 0xB06F22, 0xDD9F36, 0xF6CB5E, 0xFFEDAA), .95 - y / 8 * .8 - (.2 if x % 16 < 2 else 0)), 1)); paint("cream", lambda x, y, w, h: (ramp(CREAM, .5 + .4 * noise(16, 8, 3, 2, 5)[y, x]), 1))
def petal(cols, seed, deep):
    n = noise(32, 64, 2, 7, seed)
    def f(x, y, w, h):
        u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; wide = min(1, .42 + 1.5 * v) * (1 if v < .45 else max(0, 1 - ((v - .45) / .56) ** 2.1)) * .97
        if abs(u) > wide: return None
        e = wide - abs(u); vein = abs((u / max(.2, wide)) * 3.2 % 1 - .5) < .10 and v < .84; k = deep + .30 + .44 * min(1, v * 1.7) - (.13 if vein else 0) + .12 * (n[y, x] - .5) + (.14 if e < .1 and v > .3 else 0) - (.12 if u > .55 * wide else 0)
        return ramp(cols, k), .68 + .32 * min(1, e * 2) * (.6 + .4 * n[y, x])
    return f
paint("petal", petal(SUN, 7, .13)); paint("low", petal(SUN, 8, -.08))
def disc(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1; r = math.hypot(u, v)
    if r > 1: return ramp(SEED, .3), 1                                                # the corners lie outside the round body but its edge may touch them
    a = math.atan2(v, u); g = (math.cos(21 * a + 15 * math.sqrt(r) * 2.4) + math.cos(-13 * a + 15 * math.sqrt(r) * 3.6)) / 2      # the two families of spirals a sunflower really has
    if r < .30: return ramp((0x5F7A2C, 0x86A03A, 0xB5BF52, 0xE0D06A), .5 + .45 * g), 1
    if r > .80: return ramp((0x8A4A12, 0xC4741C, 0xE99A2A, 0xFFC850), .5 + .48 * g), 1
    return ramp(SEED, .46 + .5 * g + (.12 if r > .62 else 0)), 1
paint("disc", disc)
def leaf(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; n = noise(48, 64, 3, 3, 12)[y, x]
    if v < .10: return (ramp(GREEN, .75), 1) if abs(u) < .08 else None
    q = (v - .10) / .90; wide = min(1, (q * 5.5) ** .55) * (1 - max(0, q - .22) / .78) ** .72 * .98; wide -= .07 * ((y // 3) % 2) * (q > .12)      # a heart with a toothed rim
    if abs(u) > wide: return None
    side = abs((v - abs(u) * .55) * 6.5 % 1 - .5) < .09; k = .42 + .2 * (n - .5) + (.10 if u < 0 else -.06) - .1 * abs(u)
    if abs(u) < .05 or side: k += .26
    return ramp(GREEN, k), .72 + .28 * min(1, (wide - abs(u)) * 2)
paint("leaf", leaf)
def teeth(cols, many, low, seed, over=.0, pointy=1.4):
    """a strip of petals side by side: it goes round a cup"""
    def f(x, y, w, h):
        p = x / w * many; i = int(p); u = (p - i) * 2 - 1 + 2 / w * many / 2; v = 1 - (y + .5) / h; tall = .97 - .10 * ((i * 3 + seed) % 3) / 2; q = (v - low) / (tall - low)
        if q >= 1: return None
        if q > 0 and abs(u) > (1 - q ** pointy) ** .62 + over: return None
        k = .30 + .52 * v + .14 * (1 - abs(u)) - (.22 if abs(u) > .8 else 0) + .10 * (((i * 5) % 3) - 1); return ramp(cols, k), .72 + .28 * (1 - abs(u))
    return f
paint("sepal", teeth(GREEN, 6, .25, 1)); paint("ring", teeth(SUN, 6, .22, 2)); paint("daisy", teeth((0xE2B8A0, 0xF2E2C4, 0xFBF2DC, 0xFFFBEE, 0xFFFFFF), 8, .15, 1, 0, 3.)); paint("gold", teeth((0xA83E10, 0xCF5A14, 0xEE7F1C, 0xFCA32E, 0xFFC858), 9, .5, 0, .1, 2.2))
def shell(x, y, w, h):
    a = x / w * 8 % 1; v = (y + .5) / h; n = noise(64, 40, 1, 5, 9)[y, x]; dark = abs(a - .5) < .27 + .07 * math.sin(v * 9 + int(x / 8) * 2); return ((ramp(SEED, .10 + .35 * n) if dark else ramp(CREAM, .55 + .4 * n)), 1)
paint("shell", shell)
def bee(x, y, w, h):
    v = (y + .5) / h; n = noise(64, 32, 2, 2, 14)[y, x]; band = int(v * 7); furry = (x % 3 == 0) and (y % 5 == 0)      # y runs from the head (0) to the sting
    if band in (2, 4, 6): return ramp((0x1E0F18, 0x35122C, 0x4A2030), .3 + .6 * n), 1
    return ramp((0xE08A1C, 0xF8AE28, 0xFFC93E, 0xFFE27A), .35 + .45 * n + (.2 if furry else 0) + (.15 if band < 2 else 0)), 1
paint("bee", bee)
def face(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1; c = ramp((0x3A1C14, 0x54301C, 0x7A4A24), .5 - v * .4 + .2 * ((x + y) % 3 == 0))
    for s in (-1, 1):
        r = math.hypot((u - s * .52) / .36, (v + .08) / .50)
        if r < 1: c = hexc(0x120A14)
        if math.hypot(u - s * .44, v + .30) < .14: c = hexc(0xFFFFFF)
    if abs(u) < .28 and .42 < v < .56 or .22 < abs(u) < .36 and .30 < v < .44: c = hexc(0xFFD25A)      # it smiles
    return c, 1
paint("face", face)
paint("heart", lambda x, y, w, h: (ramp((0xB4600F, 0xE08A1C, 0xFFC93E, 0xFFE88C), .75 - .5 * math.hypot(x - 7.5, y - 7.5) / 8 + .25 * ((x + y) % 2)), 1))
def wax(x, y, w, h):      # smooth and buttery: broad soft bands, a pale lip, a few drops of shine
    if (x, y) in ((7, 11), (8, 11), (8, 12), (23, 20), (24, 20), (39, 13), (40, 13), (15, 26)): return (255, 246, 208), 1
    k = .46 + .15 * math.sin((x + .6 * y) * .16) + .10 * math.sin(y * .33 + 1) + .10 * noise(48, 32, 4, 4, 31)[y, x] + (.24 if y < 3 else 0); return ramp((0xD98A1E, 0xE9A22A, 0xF4B63A, 0xFBC850, 0xFFDC78, 0xFFEBA6), k), 1
paint("wax", wax)
def cloth(cols, hem, seed, inside=False):
    n = noise(48, 80, 2, 9, seed)
    def f(x, y, w, h):
        u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; top = 1 - .17 * abs(u) ** 2.4 - .05 * math.exp(-(u / .10) ** 2)      # one petal: a round end with a notch
        if v > top: return None
        e = top - v; vein = abs(((u * (1.15 - .15 * v)) * 3.5) % 1 - .5) < .07 and .06 < v < .86; k = .50 + .28 * v + .16 * (n[y, x] - .5) - (.17 if vein else 0) - .16 * abs(u) ** 3
        if e < .045 or abs(u) > .955: return hexc(hem if e > .02 else 0xFFE79A), 1
        if not inside and .10 < e < .125: return hexc(hem), .95                      # a fine line of gold along the hem
        if not inside and abs(v - .66) < .10 and abs(u) < .24:                        # one small sunflower stitched on every petal
            r = math.hypot(u / .22, (v - .66) / .088); a = math.atan2(v - .66, u * .5)
            if r < .38: return hexc(0x5F3420), 1
            if r < .72 + .28 * math.cos(8 * a): return hexc(0xF9B42A if r < .7 else 0xFFDC74), 1
        return ramp(cols, k), .78 + .22 * n[y, x]
    return f
paint("cloth", cloth(CREAM, 0xE0A336, 21)); paint("plum", cloth(PLUM, 0xE0A336, 22)); paint("under", cloth((0xE0B878, 0xF0CE90, 0xFADFA8, 0xFFEBC0, 0xFFF4D8), 0xD99A3A, 23, True))
def sprout(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; wide = math.sqrt(max(0, 1 - ((v - .55) / .45) ** 2)) * .80 if v > .12 else .13
    if abs(u) > wide: return None
    return ramp((0x477634, 0x619440, 0x86B453, 0xAFCF6E, 0xD2E896), .55 + (.3 if abs(u) < .08 else 0) - .3 * abs(u) + .2 * v), .8 + .2 * (1 - abs(u))
paint("sprout", sprout); paint("soil", lambda x, y, w, h: (ramp((0x2E1E16, 0x432C1E, 0x5A3D28, 0x755238), .15 + .8 * noise(32, 32, 3, 3, 30)[y, x]), 1))
def blade(x, y, w, h):
    v = 1 - (y + .5) / h
    for i, (a, b, t) in enumerate(((.10, -.10, .75), (.30, .02, .95), (.52, .04, 1.), (.72, .10, .85), (.88, .10, .6))):
        q = v / t
        if q < 1 and abs((x + .5) / w - a - b * q * q) < .075 * (1 - q) ** .7 + .012: return ramp(GREEN, .25 + .6 * q), .8
    return None
paint("blade", blade)

def sigil():
    """a sunflower written as a circle: a wreath of petals with a ring of seeds, a band of sun letters, and the two families of spirals of its seeds in the middle"""
    N = 1024; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); c = N / 2; P = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c)
    def line(pts, w): d.line(pts, fill=255, width=int(w), joint="curve")
    ring = lambda r, w: d.ellipse((c - r * c, c - r * c, c + r * c, c + r * c), outline=255, width=int(w))
    for i in range(24):                                                             # wreath: pointed petals, long and short in turn
        a = tau * i / 24; top = .985 if i % 2 == 0 else .935; w = .125
        line([P(.835 + (top - .835) * (1 - abs(q) ** 1.5), a + w * q) for q in np.linspace(-1, 1, 19)], 8 if i % 2 == 0 else 5)
        if i % 2 == 0: line([P(.86, a), P(.935, a)], 5)
    ring(.832, 9); ring(.808, 4)
    for i in range(36):                                                             # the band (0.595 to 0.805): seeds that stand like letters, every third with rays
        a = tau * (i + .5) / 36
        if i % 3 == 0: d.polygon([P(.70 + .062 * math.cos(q), a + .036 * math.sin(q) * (1.25 - .25 * math.cos(q))) for q in np.linspace(0, tau, 20)], fill=255); d.line([P(.655, a), P(.745, a)], fill=0, width=5)
        elif i % 3 == 1: line([P(.655, a), P(.745, a)], 7); line([P(.70, a - .045), P(.70, a + .045)], 6); [d.ellipse((x - 6, y - 6, x + 6, y + 6), fill=255) for x, y in (P(.765, a),)]
        else: line([P(.675 + .06 * q, a + .05 * math.sin(3 * q)) for q in np.linspace(0, 1.25, 18)], 7); line([P(.665, a - .05), P(.665, a + .05)], 6); x, y = P(.73, a - .035); d.ellipse((x - 6, y - 6, x + 6, y + 6), fill=255)
    ring(.612, 8); ring(.590, 3)
    for i in range(16): a = tau * i / 16; line([P(.44 + .135 * (1 - abs(q) ** 1.7), a + .17 * q) for q in np.linspace(-1, 1, 17)], 7)          # the inner flower
    ring(.43, 9)
    for i in range(3, 150): r = .034 * math.sqrt(i); a = i * 2.399963; x, y = P(r, a); s = 3.5 + 9 * r / .42; d.ellipse((x - s, y - s, x + s, y + s), fill=255)      # its seeds, each a golden angle on from the last
    small = im.resize((256, 256), Image.LANCZOS); glow = im.filter(ImageFilter.GaussianBlur(9)).resize((256, 256), Image.LANCZOS); A = np.maximum(np.asarray(small, float), np.asarray(glow, float) * .42); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = A.clip(0, 255); return Image.fromarray(o, "RGBA")
if __name__ == "__main__": sigil().save(os.path.join(sys.argv[1], "magic_sign_sunpetal.png")); Image.fromarray(S.clip(0, 255).astype(np.uint8), "RGBA").save(os.path.join(sys.argv[1], "magic_kit_sunpetal.png"))
