"""Paints the two pictures of the Thornbow Scout's magic: magic_sign_thornbow.png (the hedge-rose sigil, white on transparent) and magic_kit_thornbow.png (the sheet of the solid things, 256x256).
  python3 -B paint.py <folder of the pictures>
The alpha of the sheet is a height map: what is low burns away first when a thing withers (shaders/core/follower_magic.fsh)."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]; tau = 2 * math.pi; R = np.random.RandomState(11)
# where a thing lies on the sheet: x, y, wide, high. The three stems run round the sheet along x
AT = {"bark": (0, 0, 256, 16), "green": (0, 16, 256, 16), "root": (0, 32, 256, 16), "petal": (0, 48, 48, 48), "heart": (48, 48, 32, 32), "leaf": (80, 48, 48, 48), "rust": (128, 48, 48, 48), "berry": (176, 48, 16, 16), "thorn": (192, 48, 16, 16), "wood": (208, 48, 48, 16), "ice": (176, 64, 16, 16),
      "hedge": (0, 96, 64, 64), "fringe": (64, 96, 64, 32), "tuft": (128, 96, 64, 48), "bract": (64, 128, 64, 32), "spine": (192, 96, 32, 64), "seed": (0, 160, 48, 48), "petal2": (48, 160, 48, 48), "soil": (96, 160, 32, 32), "down": (128, 160, 64, 48), "round": (0, 208, 16, 16)}

def sigil():
    N = 1024; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); c = N / 2; P = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c)
    def line(pts, w): d.line(pts, fill=255, width=int(w), joint="curve"); [d.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=255) for x, y in (pts[0], pts[-1])]
    def ring(r, w): d.ellipse((c - r * c, c - r * c, c + r * c, c + r * c), outline=255, width=int(w))
    # outside: two bramble stems that cross ten times, a thorn on every bow, a leaf at every second crossing
    for s in (0, 1): line([P(.905 + .042 * math.sin(5 * a + s * math.pi), a) for a in np.linspace(0, tau, 400)], 9)
    for i in range(10):
        for s in (1, -1): a = tau * (i + .5) / 10; r = .905 + s * .042; a0 = a - .035; a1 = a + .03; d.polygon([P(r - s * .004, a0), P(r - s * .004, a1), P(r + s * .05, a + .07)], fill=255)
    for i in range(10): a = tau * i / 10; d.polygon([P(.905 + math.sin(q) * .030, a + math.cos(q) * .055 * (1 if math.cos(q) > 0 else 1.15)) for q in np.linspace(0, tau, 24)], fill=255); line([P(.905, a - .05), P(.905, a + .045)], 0) if 0 else d.line([P(.905, a - .045), P(.905, a + .035)], fill=0, width=5)
    ring(.795, 7); ring(.612, 7); ring(.628, 3)
    # the script: hedge letters, one upright twig with branches, berries and buds
    for i in range(16):
        a = tau * (i + .5) / 16; q = lambda r, x: P(r, a + x / .7); k = i * 7 % 8; line([q(.655, 0), q(.765, 0)], 9)
        for j in range(1 + k % 3): r = .68 + .032 * j; s = 1 if (k >> 1) & 1 else -1; line([q(r, 0), q(r + .026, s * .034)], 7); (k & 4) and line([q(r, 0), q(r + .026, -s * .034)], 7)
        x, y = q(.75 if k & 1 else .665, .04 * (1 if k & 2 else -1)); d.ellipse((x - 8, y - 8, x + 8, y + 8), fill=255)
        a = tau * i / 16; x, y = P(.71, a); d.polygon([P(.71 + .022, a), P(.71, a + .02), P(.71 - .022, a), P(.71, a - .02)], fill=255) if i % 4 == 0 else None
    # the figure: an open wild rose, five notched petals over five long sepals, stamens
    for i in range(5):
        a = tau * i / 5 - tau / 4; b = a + tau / 10
        line([P(.40, b), P(.575, b)], 7); d.polygon([P(.595, b), P(.52, b + .055), P(.47, b), P(.52, b - .055)], outline=255, width=6)
        pts = []
        for u in np.linspace(-1, 1, 41): w = .60 * u; r = .52 * (1 - .10 * abs(u) ** 3) - .075 * math.exp(-(u / .20) ** 2); e = abs(u) ** 6; pts.append(P(r * (1 - .30 * e), a + w * (1 - .06 * e)))
        line([P(.15, a - .55)] + pts + [P(.15, a + .55)], 11)
        for u in (-.26, 0, .26): line([P(.20, a + u * .7), P(.36 - .05 * abs(u) * 3, a + u)], 4)
    ring(.145, 8); ring(.06, 7)
    for i in range(15): a = tau * i / 15; r = .195 if i % 3 else .215; line([P(.10, a), P(r - .015, a)], 3); x, y = P(r, a); d.ellipse((x - 7, y - 7, x + 7, y + 7), fill=255)
    small = im.resize((256, 256), Image.LANCZOS); glow = im.filter(ImageFilter.GaussianBlur(9)).resize((256, 256), Image.LANCZOS); A = np.maximum(np.asarray(small, float), np.asarray(glow, float) * .42)
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = A.clip(0, 255); Image.fromarray(o, "RGBA").save(os.path.join(OUT, "magic_sign_thornbow.png"))

S = np.zeros((256, 256, 4)); hexc = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float)
def ramp(cols, k): cols = [hexc(c) for c in cols]; i = max(0, min(len(cols) - 1, int(k * len(cols)))); return cols[i]
def paint(name, f):
    x0, y0, w, h = AT[name]
    for y in range(h):
        for x in range(w):
            q = f(x, y, w, h)
            if q is not None: S[y0 + y, x0 + x] = (*q[0], 255 * q[1])
def noise(w, h, sx, sy, seed):
    """round the edges, in big pixels"""
    r = np.random.RandomState(seed); g = r.rand(max(1, h // sy), max(1, w // sx)); return np.kron(g, np.ones((sy, sx)))[:h, :w]
def stem(name, cols, seed, knots):
    a, b, c = noise(256, 16, 8, 1, seed), noise(256, 16, 4, 2, seed + 1), noise(256, 16, 2, 1, seed + 2)
    def f(x, y, w, h):
        k = .28 + .42 * a[y, x] + .2 * b[y, x] + .1 * c[y, x]; n = (x + 3) % knots
        if n < 2: k -= .15
        elif n < 4: k += .18
        return ramp(cols, k * .98), .62 + .38 * c[y, x] * .5 + .19 * a[y, x]
    paint(name, f)
stem("bark", (0x2E1712, 0x45241B, 0x5C3226, 0x774334, 0x955A43, 0xB27757), 3, 32); stem("green", (0x26401F, 0x36592A, 0x4A7634, 0x629343, 0x86B357, 0x8A5A44), 6, 32); stem("root", (0x3A2819, 0x523A24, 0x6C5033, 0x896945, 0xA9885C, 0xC4A677), 9, 64)
def petal(cols, blush):
    n = noise(48, 48, 2, 4, 21)
    def f(x, y, w, h):
        u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h                                              # v 0 = the foot
        wide = .20 + .80 * math.sin(min(1, v * 1.28) * 1.45) ** .9 if v < .72 else math.sqrt(max(0, 1 - ((v - .66) / .34) ** 2 * .82)); top = 1 - .10 * math.exp(-(u / .20) ** 2)
        if abs(u) > wide * .97 or v > top - .01: return None
        edge = min(wide * .97 - abs(u), top - v); vein = abs(math.sin(u / (.25 + v) * 7)) < .20 and .15 < v < .8; k = .86 - .22 * abs(u) + .10 * (n[y, x] - .5) - (.12 if vein else 0) + (.12 if edge < .07 else 0); c = ramp(cols, max(0, min(.99, k)))
        if v < .20: c = c * .45 + hexc(0xE8D27A) * .55
        elif edge < .10 and n[y, x] > .35 and v > .4: c = c * .72 + hexc(blush) * .28
        return c, .72 + .28 * min(1, edge * 2.2) * (.7 + .3 * n[y, x])
    return f
paint("petal", petal((0xC9B8BE, 0xDCCFD2, 0xEBE3E2, 0xF6F1EC, 0xFFFDF6), 0xF3A8B8)); paint("petal2", petal((0x9FA88A, 0xBFC3A4, 0xDCDCC6, 0xECEBDC, 0xF7F5EA), 0xE2A7A0))      # the outside of a petal is greener
def heart(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1; r = math.hypot(u, v); a = math.atan2(v, u); ray = math.cos(a * 11) > (.1 if r < .72 else .45)
    if r < .30: return ramp((0x6E8A3C, 0x93AE4E, 0xC2D070), .5 - v * .4 + .3 * (int(x + y) % 2)), 1
    if r < .52: return ramp((0xA86A1C, 0xC98A26, 0xE2A838), .5 - v * .5), 1
    if r < .97 and (ray or r < .60): return (hexc(0xFFE27A) if r > .76 else hexc(0xF0BC48) if r > .6 else hexc(0xC98A26)), .95
paint("heart", heart)
def leaf(cols, vein):
    n = noise(48, 48, 3, 3, 33)
    def f(x, y, w, h):
        u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; wide = .86 * math.sin(math.pi * min(1, max(0, v - .02)) ** .72) ** .8; tooth = .13 * ((v * 9 + abs(u) * 1.5) % 1)
        if v < .07 and abs(u) < .07: return hexc(vein) * .8, 1
        if abs(u) > wide - tooth: return None
        side = ((v * 6.0 - abs(u) * 2.6) % 1) < .16; k = .62 - .20 * (u > 0) + .30 * (n[y, x] - .5) + .10 * v
        return (hexc(vein) if abs(u) < .06 else ramp(cols, k + .22) if side else ramp(cols, k)), .55 + .45 * n[y, x]
    return f
paint("leaf", leaf((0x24481E, 0x32602A, 0x457C34, 0x5F9A42, 0x82B955), 0xB4D37C)); paint("rust", leaf((0x5A2418, 0x7C3420, 0xA04A28, 0xC2643A, 0xD98A50), 0xE8B47C))
paint("berry", lambda x, y, w, h: (ramp((0x5C0C18, 0x8A1220, 0xB81C2C, 0xDC3440, 0xF2636A, 0xFFD8D0), max(0, min(.99, 1.02 - math.hypot(x / 15 - .34, y / 15 - .30) * 1.15))), .8 + .2 * ((x * 7 + y * 5) % 4 / 3)))
paint("thorn", lambda x, y, w, h: (ramp((0x5A1E18, 0x7E3222, 0xA85234, 0xD08A58, 0xF0CFA0), .95 - y / 16 + .12 * ((x // 3) % 2)), .9))
nw = noise(48, 16, 6, 2, 41); paint("wood", lambda x, y, w, h: (ramp((0x4A2A1E, 0x6A3E2C, 0x8A5840, 0xA87656), nw[y, x]), .75 + .25 * nw[y, x]))
paint("round", lambda x, y, w, h: (ramp((0x5C0C18, 0x8A1220, 0xB81C2C, 0xDC3440, 0xF2636A, 0xFFD8D0), max(0, min(.99, 1.02 - math.hypot(x / 15 - .34, y / 15 - .30) * 1.15))), 1 if math.hypot(x - 7.5, y - 7.5) < 7.7 else 0))
paint("ice", lambda x, y, w, h: (ramp((0x5A9BE8, 0x7FB4E8, 0xA9D2FF, 0xD8ECFF, 0xF6FBFF), max(0, min(.99, .5 + (8 - y) / 20 + .2 * ((x // 4) % 2)))), 1))
# the hedge: leaves in three depths, each with a lit edge and a vein; dark holes between them
def leaves(w, h, n, seed, fringe=False):
    r = np.random.RandomState(seed); im = np.zeros((h, w, 4)); pal = (((0x14290F, 0x1D3A16, 0x264A1C),), ((0x264A1C, 0x35642A, 0x457C34),), ((0x3D7030, 0x569140, 0x7FB452),))
    if not fringe: im[..., :3] = hexc(0x142812); im[..., 3] = 170
    for d in range(1 if fringe else 0, 3):
        for _ in range(n):
            x, y, a, s = r.rand() * w, r.rand() * h, r.rand() * tau, 3.4 + 2.2 * r.rand(); c = pal[d][0]
            if fringe: y = h - abs(r.normal()) * h * (.36 + .10 * d) if d < 2 else h - r.rand() ** 1.4 * h * .62
            for j in range(-6, 7):
                for i in range(-6, 7):
                    p, q = (i * math.cos(a) + j * math.sin(a)) / s, (-i * math.sin(a) + j * math.cos(a)) / (s * .62); e = p * p + q * q * (1 + .7 * p)
                    if e > 1: continue
                    X, Y = int(x + i) % w, int(y + j)
                    if fringe and (not 0 <= Y < h or not 0 <= int(x + i) < w or Y < h * (1 - math.sin(math.pi * (X + .5) / w) ** .6) + 1.5 * math.sin(X * 1.3)): continue          # a heap of leaves that runs out on both sides, no straight cut
                    Y %= h; im[Y, X, :3] = hexc(c[1] if abs(q) < .16 else c[2] if q < 0 else c[0] if e > .62 else c[1]); im[Y, X, 3] = 150 + 35 * d
    return im
x, y, w, h = AT["hedge"]; S[y:y + h, x:x + w] = leaves(64, 64, 95, 51); x, y, w, h = AT["fringe"]; S[y:y + h, x:x + w] = leaves(64, 32, 44, 52, True)
for bx, by in ((9, 14), (13, 17), (40, 44), (44, 41), (52, 9), (22, 52)):                          # red berries in it
    for j in range(4):
        for i in range(4):
            if (i in (0, 3)) + (j in (0, 3)) < 2: S[96 + by + j, bx + i] = (*(hexc(0xFFB0A0) if (i, j) == (1, 1) else hexc(0xD02C38) if i + j < 4 else hexc(0x8A1220)), 235)
# the thistle: a tuft of purple threads that stands free at its top, a bulb of overlapping scales with a pale spine each, a spiny leaf
nt = [(.62 + .38 * R.rand(), R.rand()) for _ in range(64)]
def tuft(x, y, w, h):
    v = 1 - (y + .5) / h; top, s = nt[x]
    if v > top * (1 if x % 3 else .86): return None
    k = v * .75 + .25 * s - (.25 if x % 3 == 0 else 0); return (hexc(0xF6D8FF) if v > top - .06 else ramp((0x4A1E6E, 0x6B2C98, 0x8C3FC0, 0xAE5CDC, 0xD08CF2, 0xE8BCFF), max(0, min(.99, k)))), .7 + .3 * (1 - v)
paint("tuft", tuft)
def bract(x, y, w, h):
    j = y // 8; u = (x + (j % 2) * 4) % 8; v = y % 8; lit = abs(u - 3.5) < 3.6 - v * .45
    return (hexc(0xA9C07E) if abs(u - 3.5) < 1 and v >= 6 else ramp((0x2C4A2A, 0x3E6636, 0x568245, 0x76A259), .85 - v * .09 - .08 * abs(u - 3.5)) if lit else hexc(0x263F26)), .85
paint("bract", bract)
def spine(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; wide = (.30 + .62 * abs(((v * 5) % 1) - .15)) * math.sin(math.pi * min(1, v * .93 + .05)) ** .7
    if abs(u) > wide: return None
    return (hexc(0xC8D8A0) if abs(u) < .09 else hexc(0xE8E8C0) if abs(u) > wide - .10 and wide > .5 else ramp((0x33543A, 0x466E48, 0x5F8C5A, 0x7FAA72), .7 - .4 * abs(u) + .15 * ((x + y) % 2))), .8
paint("spine", spine)
# a seed on its parachute: fine silver hairs, side view; the seed hangs under it
d_ = Image.new("RGBA", (48, 48)); d = ImageDraw.Draw(d_); O = (24, 31)
for i in range(13):
    a = math.pi * (1.06 + .88 * i / 12); r = 21 + 2 * (i % 2); p = (O[0] + math.cos(a) * r, O[1] + math.sin(a) * r * .95); d.line((O, p), fill=(214, 226, 240, 235)); d.point([(p[0] + j, p[1]) for j in (-1, 1)] + [(p[0], p[1] - 1)], fill=(255, 255, 255, 255)); q = (O[0] + math.cos(a) * r * .66, O[1] + math.sin(a) * r * .62); d.point([(q[0] - 1, q[1]), (q[0] + 1, q[1])], fill=(240, 246, 255, 220))
d.line((24, 31, 24, 40), fill=(205, 190, 160, 255)); d.rectangle((23, 40, 25, 46), fill=(120, 74, 52, 255)); d.point([(23, 41), (23, 42)], fill=(190, 130, 90, 255)); d.rectangle((22, 30, 26, 32), fill=(235, 226, 250, 255))
S[160:208, 0:48] = np.asarray(d_, float)
ns = noise(32, 32, 2, 2, 71); paint("soil", lambda x, y, w, h: (ramp((0x2C1D14, 0x40291B, 0x553825, 0x6E4B31), ns[y, x]), .7 + .3 * ns[y, x]))
# silver down: what the burst head is full of
nd = [((.70 + .30 * R.rand()) * (1 if k % 3 == 1 else .82 if k % 3 == 0 else .30), R.rand()) for k in range(64)]                      # loose silver hairs with air between them, a white tip on each
paint("down", lambda x, y, w, h: None if 1 - (y + .5) / h > nd[x][0] else (hexc(0xFFFFFF) if 1 - (y + 2.5) / h > nd[x][0] else ramp((0x8C86A8, 0xB4B4D0, 0xDCE2F2, 0xF6FAFF), .30 * nd[x][1] + .75 * (1 - y / h)), .8))
if __name__ == "__main__":
    for _ in range(24):                                                       # the clear pixels take the colour beside them, or the smoothing of the picture draws a black line round every cut-out
        clear = S[..., 3] == 0; known = (~clear | (S[..., :3].sum(-1) > 0)).astype(float); near = [(0, 1), (0, -1), (1, 0), (-1, 0)]; n = sum(np.roll(known, k, (0, 1)) for k in near); c = sum(np.roll(S[..., :3] * known[..., None], k, (0, 1)) for k in near); take = clear & (known == 0) & (n > 0); S[take, :3] = c[take] / n[take][:, None]
    sigil(); Image.fromarray(S.clip(0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "magic_kit_thornbow.png"))
