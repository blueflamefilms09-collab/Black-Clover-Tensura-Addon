"""Paints the two pictures of Ravenshot's magic: magic_sign_ravenshot.png (the raven sigil, white on transparent) and magic_kit_ravenshot.png (the sheet of the solid things, 256x256).
  python3 -B paint.py <folder of the pictures>
The alpha of the sheet is a height map: what is low burns away first (shaders/core/follower_magic.fsh)."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
tau = 2 * math.pi
# where a thing lies on the sheet: x, y, wide, high
AT = {"great": (0, 0, 48, 192), "quill": (48, 0, 16, 64), "wing": (64, 0, 64, 32), "tail": (128, 0, 32, 32), "plume": (64, 32, 64, 32), "head": (128, 32, 32, 32), "beak": (160, 0, 32, 16), "horn": (160, 16, 32, 16), "scale": (160, 32, 32, 32), "gem": (192, 0, 32, 32), "gold": (224, 0, 32, 32),
      "coin": (192, 32, 64, 64), "small": (48, 64, 24, 48), "shaft": (72, 64, 56, 8), "relief": (128, 64, 32, 32), "rim": (128, 96, 64, 8), "arm": (72, 80, 56, 16), "bark": (0, 192, 256, 16), "twig": (0, 208, 256, 8), "down": (72, 96, 48, 48)}

def sigil():
    N = 1024; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); c = N / 2; P = lambda r, a: (c + math.cos(a) * r * c, c + math.sin(a) * r * c)
    def line(pts, w): d.line(pts, fill=255, width=int(w), joint="curve"); [d.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=255) for x, y in (pts[0], pts[-1])]
    def ring(r, w): d.ellipse((c - r * c, c - r * c, c + r * c, c + r * c), outline=255, width=int(w))
    # outside: a wreath of 26 feathers that lie over each other, all one way
    ring(.835, 8)
    for i in range(26):
        a = tau * i / 26; q = lambda r, s: P(r, a + s); tip = q(.985, .20)
        d.polygon([q(.845, 0), q(.90, .015), q(.955, .09), tip, q(.93, .165), q(.875, .115)], outline=255, width=6); line([q(.85, .02), q(.915, .09), tip], 5)
        if i % 13 == 0: d.polygon([q(.845, 0), q(.90, .015), q(.955, .09), tip, q(.93, .165), q(.875, .115)], fill=255)
    ring(.79, 5); ring(.607, 9)
    # the script: twelve signs scratched by claws and beaks, small stars between them
    for i in range(12):
        a = tau * (i + .5) / 12; q = lambda x, y: P(.70 + y, a + x / .7); k = i * 5 % 6
        if k == 0: [line([q(0, -.055), q(s * .05, .055)], 9) for s in (-1, 0, 1)]
        if k == 1: line([q(-.045, .05), q(.045, .05), q(0, -.055)], 9); line([q(-.045, -.02), q(.045, -.02)], 7)
        if k == 2: line([q(0, .06), q(0, -.06)], 9); line([q(0, .02), q(.05, .055)], 9); line([q(0, -.03), q(-.05, .01)], 9)
        if k == 3: line([q(-.04, .055), q(.035, .0), q(-.04, -.055)], 9); x, y = q(.045, .045); d.ellipse((x - 9, y - 9, x + 9, y + 9), fill=255)
        if k == 4: line([q(-.05, 0), q(0, .055), q(.05, 0), q(0, -.055), q(-.05, 0)], 8); x, y = q(0, 0); d.ellipse((x - 8, y - 8, x + 8, y + 8), fill=255)
        if k == 5: [line([q(s * .025, -.055), q(s * .025, .055)], 8) for s in (-1, 1)]; line([q(-.055, .03), q(.055, -.01)], 8)
        b = tau * i / 12; d.polygon([P(.725, b), P(.70, b + .018), P(.675, b), P(.70, b - .018)], fill=255)
    # the figure: a crescent that holds two ravens, breast to breast, their wings up along it, one star between the beaks
    cr = [P(.55, a) for a in np.linspace(.13 * tau / 2, .87 * tau / 2, 60)]; inn = [(c + math.cos(a) * .47 * c, c - .13 * c + math.sin(a) * .50 * c) for a in np.linspace(.86 * tau / 2, .14 * tau / 2, 60)]; d.line(cr + inn + cr[:1], fill=255, width=9, joint="curve"); [d.polygon([P(.535, a - .035), P(.52, a + .06), P(.44, a + .16), P(.46, a + .03)], fill=255) for a in np.linspace(.22 * tau / 2, .72 * tau / 2, 9)]
    for s in (1, -1):
        B = lambda x, y: (c + s * x * c, c - y * c)
        d.polygon([B(*p) for p in ((.045, .115), (.085, .155), (.13, .175), (.175, .155), (.20, .10), (.235, .03), (.25, -.06), (.27, -.15), (.33, -.27), (.255, -.245), (.215, -.265), (.19, -.20), (.125, -.13), (.095, -.03), (.10, .07), (.09, .105))], fill=255)      # head, beak, body, tail
        d.ellipse((*sorted((B(.143, 0)[0], B(.119, 0)[0])),)[:1] + (B(0, .138)[1],) + (*sorted((B(.143, 0)[0], B(.119, 0)[0])),)[1:] + (B(0, .114)[1],), fill=0)
        for j in range(6):                                          # the wing: six feathers from the shoulder
            g = math.radians(96 - 17 * j); l = .43 - .035 * j; x0, y0 = .195 + .008 * j, .06 - .035 * j; e = (x0 + math.cos(g) * l, y0 + math.sin(g) * l); n = (-math.sin(g) * .021, math.cos(g) * .021)
            r = math.hypot(*e); k = min(1, .555 / r); e = (e[0] * k, e[1] * k); m = (mix(x0, e[0], .62), mix(y0, e[1], .62)); d.polygon([B(x0, y0), B(m[0] + n[0], m[1] + n[1]), B(*e), B(m[0] - n[0], m[1] - n[1])], fill=255)
    d.polygon([(c, c - .27 * c), (c + 13, c - .195 * c), (c + .06 * c, c - .18 * c), (c + 13, c - .165 * c), (c, c - .09 * c), (c - 13, c - .165 * c), (c - .06 * c, c - .18 * c), (c - 13, c - .195 * c)], fill=255)
    im = im.transpose(Image.FLIP_TOP_BOTTOM)                            # MagicMesh.sigil has v 0 at the bottom of a sign that faces along z
    small = im.resize((256, 256), Image.LANCZOS); glow = im.filter(ImageFilter.GaussianBlur(9)).resize((256, 256), Image.LANCZOS); A = np.maximum(np.asarray(small, float), np.asarray(glow, float) * .42)
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = A.clip(0, 255); Image.fromarray(o, "RGBA").save(os.path.join(OUT, "magic_sign_ravenshot.png"))

mix = lambda a, b, k: a + (b - a) * k
S = np.zeros((256, 256, 4)); hexc = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float)
def ramp(cols, k): return hexc(cols[max(0, min(len(cols) - 1, int(k * len(cols))))])
def paint(name, f):
    x0, y0, w, h = AT[name]
    for y in range(h):
        for x in range(w):
            q = f(x, y, w, h)
            if q is not None: S[y0 + y, x0 + x] = (*q[0], 255 * q[1])
def noise(w, h, sx, sy, seed): g = np.random.RandomState(seed).rand(h // sy + 1, w // sx + 1); return np.kron(g, np.ones((sy, sx)))[:h, :w]
RAVEN = (0x0A0916, 0x12101F, 0x1B1830, 0x272346, 0x37325F, 0x4A4A84, 0x6B72B4); GOLD = (0x6E4312, 0x94601C, 0xBE8A30, 0xDDB04A, 0xF4D677, 0xFFF2B4); AME = (0x4A1C86, 0x6A30B8, 0x8E4CE2, 0xB478FF, 0xD9B6FF, 0xF8ECFF); BARK = (0x0B0911, 0x13101B, 0x1C1727, 0x282036, 0x382D49, 0x4C3E60); HORN = (0x15131D, 0x221F2D, 0x343041, 0x4C4759, 0x6C6678, 0x9A94A4)

def feather(splits, seed, edge, pale=.0):
    """a feather that stands on its quill (at the bottom): a pale shaft, barbs that run up and outward in pixels, slits at the rim. edge(k) = half its width at the height k (0 foot, 1 tip), 0..1"""
    def f(x, y, w, h):
        n = noise(w, h, 1, 3, seed); c = (w - 1) / 2; k = 1 - (y + .5) / h; u = (x - c) / (w / 2); a = abs(u); e = edge(k) * (1.0 if u > 0 else .84)
        if a < 1.15 / w * 2 * (1.25 - .7 * k) and k < .96: return ramp((0x5B4A66, 0x8C7898, 0xC7B4C8), .95 - .6 * k + .2 * n[y, x]), 1.
        if k < .10 or a > e: return None
        for q, s, d in splits:                                      # a slit runs in from the rim, down towards the shaft
            if s * u > 0 and a > .35 and 0 <= (k - q) - .10 * (a - .35) < d * (a - .35): return None
        b = (y + a * w * .62) % 5; t = .30 + .22 * (b < 1.5) - .16 * (b >= 4) + .16 * n[y, x] + .20 * (a > e - .16) - .14 * (a < .16) + pale * k
        if u > 0: t += .06
        return ramp(RAVEN, t), .80 + .2 * n[y, x] * (1 - a)
    return f
full = lambda k: 0 if k < .10 else min(1, (k - .10) / .16) ** .6 * (1 if k < .72 else max(0, 1 - ((k - .72) / .28) ** 1.9)) * (.80 + .2 * k)
slim = lambda k: 0 if k < .04 else (.70 + .3 * min(1, k * 2)) * (1 if k < .80 else max(.0, 1 - ((k - .80) / .20) ** 1.6))
def wing(x, y, w, h):
    """the whole wing of a small bird: the arm at the top, long feathers hang from it on the left half; on the right six pointed ones fan out from the wrist"""
    n = noise(w, h, 1, 2, 5)[y, x]; v = (y + .5) / h
    if x < 34:
        low = .60 + .30 * (x / 34) + .07 * (1 - abs((x % 6) - 2.5) / 2.5)
        if v < .05 or v > low: return None
        return ramp(RAVEN, .44 - .22 * (x % 6 == 5 and v > .42) + .34 * (v < .16) + .16 * (.36 < v < .44) - .12 * (.44 < v < .50) + .16 * n), 1.
    best = None; px, py = x - 32.5, y - 4.
    if math.hypot(px, py) < 9 and py > -2: best = .50 + .25 * (py < 2)
    for i in range(6):                                              # the front one last: it lies on top
        g = math.radians(76 - 14.5 * i); l = (21, 25, 28.5, 31, 31.5, 29)[i]; a, b = px * math.cos(g) + py * math.sin(g), -px * math.sin(g) + py * math.cos(g); k = a / l
        if 0 < k < 1 and abs(b) < 3.0 * (1 if k < .62 else (1 - (k - .62) / .38) ** .7): best = .36 + .26 * (abs(b + .3) < .7) + .20 * (b < -1.7) - .20 * (b > 1.8) - .10 * k
    return None if best is None or y < 1 else (ramp(RAVEN, best + .16 * n), 1.)
def tail(x, y, w, h):
    u = (x + .5) / w * 2 - 1; v = 1 - (y + .5) / h; r = math.hypot(u * .9, v); g = math.atan2(u, max(.01, v)) / .62
    if abs(g) > 1 or r > 1.02 - .22 * abs(g) or v < .02: return None
    s = (g * 2.5 + 2.5) % 1
    if s < .12 and r > .55: return None
    return ramp(RAVEN, .34 - .2 * (s < .15) + .22 * (.45 < s < .6) + .12 * noise(w, h, 1, 2, 9)[y, x]), 1.
def plume(x, y, w, h):
    n = noise(w, h, 2, 2, 3); r = y // 4; q = (x + (r % 2) * 4) % 8; e = 4 - abs(q - 3.5); v = y % 4
    return ramp(RAVEN, .26 + .26 * (v == 3) * (e > 1.2) - .16 * (v == 0) + .12 * (e > 2.6) + .16 * n[y, x]), .9
def head(x, y, w, h): n = noise(w, h, 2, 1, 8); return ramp(RAVEN, .26 + .30 * (y < 7) * n[y, x] + .16 * ((x + 2 * y) % 6 < 2) + .10 * n[y, x]), .95
def horn(x, y, w, h): n = noise(w, h, 4, 1, 12); return ramp(HORN, .30 + .5 * (y in (3, 4)) + .25 * n[y, x] + .15 * x / w), 1.
def beak(x, y, w, h): n = noise(w, h, 3, 1, 13); return ramp(HORN, .42 + .35 * (y < 4) - .3 * (y == 8) + .25 * n[y, x]), 1.
def scale(x, y, w, h): n = noise(w, h, 2, 2, 14); v = y % 4; q = (x + (y // 4 % 2) * 3) % 6; return ramp(HORN, .34 + .25 * (v == 1) - .28 * (v == 3) - .16 * (q == 0) + .2 * n[y, x]), 1.
def gem(x, y, w, h): k = (x + y) / (w + h); s = (x - y) // 6 % 3; return ramp(AME, .25 + .55 * k + .16 * s * (1 - k)), 1.
def gold(x, y, w, h): n = noise(w, h, 3, 1, 15); return ramp(GOLD, .34 + .36 * (y % 11 < 3) + .32 * n[y, x]), 1.
def rim(x, y, w, h): return ramp(GOLD, .30 + .45 * (x % 4 < 2) + .15 * (y < 2) - .1 * (y > 5)), 1.
def coin(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1; r = math.hypot(u, v); n = noise(w, h, 2, 2, 16)[y, x]; a = math.atan2(v, u); t = .42 + .14 * n
    if r > .90: t = .78 + .2 * (u + v < 0)
    elif r > .80: t = .20 + .1 * n
    elif r > .62: s = (a / tau * 22) % 1; t = .72 + .2 * n if .25 < s < .72 and .65 < r < .77 and int(a / tau * 22) % 3 else .34 + .1 * n         # letters round the rim, worn
    elif r > .585: t = .72
    else: t = .24 + .16 * n + .08 * (u - v)
    return ramp(GOLD, t), 1.
def relief(x, y, w, h): n = noise(w, h, 2, 2, 17); return ramp(GOLD, .52 + .22 * ((x + 2 * y) % 7 < 3) + .22 * n[y, x]), 1.
def shaft(x, y, w, h): n = noise(w, h, 4, 1, 18); return ramp(BARK, .30 + .45 * (y in (2, 3)) + .25 * n[y, x]), 1.
def arm(x, y, w, h):
    """little feathers laid like tiles along the arm of a wing"""
    n = noise(w, h, 3, 2, 19)[y, x]; a = (x + 3.5 * (y // 4 % 2)) % 7; b = y % 4
    return ramp(RAVEN, .30 + .10 * (b == 0) - .16 * (b == 3 or a < 1) + .16 * (2.5 < a < 4) + .18 * n), 1.
def bark(name, seed, knots):
    a, b, c = noise(256, 16, 10, 1, seed), noise(256, 16, 5, 2, seed + 1), noise(256, 16, 2, 1, seed + 2)
    def f(x, y, w, h):
        k = .18 + .44 * a[y, x] + .2 * b[y, x] + .12 * c[y, x]; n = (x + 3) % knots; k += -.2 if n < 2 else .2 if n < 4 else 0; return ramp(BARK, k), .62 + .2 * c[y, x] + .18 * a[y, x]
    paint(name, f)
def down(x, y, w, h):
    u, v = (x + .5) / w * 2 - 1, 1 - (y + .5) / h; n = noise(w, h, 1, 1, 21)[y, x]; r = math.hypot(u * .95, v - .42)
    if abs(u) < .05 and v < .7: return hexc(0xA795B4), 1.
    a = math.atan2(u, v - .12); s = math.sin(a * 17 + v * 3)
    if r > .52 + .08 * s or s < -.25 and r > .18: return None
    return ramp(RAVEN, .55 + .3 * n + .25 * r), .95 - .5 * r
if __name__ == "__main__":
    OUT = sys.argv[1]; sigil()
    paint("great", feather(((.20, 1, .30), (.36, -1, .22), (.50, 1, .20), (.63, -1, .26), (.79, 1, .22)), 1, full)); paint("quill", feather(((.55, 1, .16),), 2, slim)); paint("small", feather(((.32, -1, .3), (.58, 1, .3)), 4, full, .12))
    for n, f in dict(wing=wing, tail=tail, plume=plume, head=head, beak=beak, horn=horn, scale=scale, gem=gem, gold=gold, coin=coin, relief=relief, rim=rim, shaft=shaft, arm=arm, down=down).items(): paint(n, f)
    bark("bark", 30, 29); bark("twig", 40, 17)
    # the colour of a place that is cut out goes on under its rim, or a dark line shows
    Image.fromarray(np.dstack([np.where(S[..., 3:] > 0, S[..., :3], hexc(0x1B1830)), S[..., 3:]]).clip(0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "magic_kit_ravenshot.png"))
