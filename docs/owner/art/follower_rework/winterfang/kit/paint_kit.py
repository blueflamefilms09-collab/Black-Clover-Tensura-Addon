"""Paints the two pictures of the Winterfang's ten newer attacks: the sheet of the solid things (magic_kit_winter.png, 256 x 256, pixel art: deep clear ice, glacier layers, frosted ice, heavy snow, white elk coat, snow leopard, carved wood, fir, bronze ...)
and the light drawing (magic_sign_winter.png, white on clear: her sigil of frost flowers with a tree, antlers and claws; in its four corners a puff of powder, a heavy lump of snow, a torn gust and a handful of flakes).
  python3 paint_kit.py <folder of the two pictures>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"glass": (0, 0, 96, 96), "berg": (96, 0, 96, 96), "frost": (192, 0, 64, 64), "gold": (192, 64, 16, 16), "eye": (208, 64, 16, 16), "lamp": (224, 64, 16, 16), "dark": (240, 64, 16, 16), "iron": (192, 80, 32, 16), "rope": (224, 80, 32, 16),
      "snow": (0, 96, 64, 64), "coat": (64, 96, 48, 48), "leo": (112, 96, 64, 48), "wood": (176, 96, 48, 48), "knot": (224, 96, 32, 48), "bone": (64, 144, 24, 16), "bronze": (88, 144, 24, 16), "cloth": (112, 144, 32, 32), "belly": (144, 144, 32, 32), "bark": (176, 144, 32, 48), "earth": (208, 144, 48, 48),
      "fir": (0, 160, 48, 48), "core": (48, 160, 48, 48), "horn": (96, 176, 16, 32), "shingle": (112, 176, 64, 32), "shade": (0, 208, 40, 48), "spirit": (40, 208, 72, 48), "beard": (112, 208, 48, 48), "deep": (160, 192, 48, 48), "sail": (208, 192, 48, 32), "rock": (208, 224, 48, 32)}
H = lambda *h: np.array([(x >> 16 & 255, x >> 8 & 255, x & 255) for x in h], float)
GLASS = H(0x0B2B52, 0x114274, 0x185C98, 0x2478B8, 0x3E98D2, 0x6CBCE6); PALE = H(0x3F86B8, 0x64A9D4, 0x8CC8E8, 0xB4DFF4, 0xD6F0FB, 0xF2FCFF); SNOW = H(0x7FA6CC, 0x9CBEDF, 0xBCD6EE, 0xD8E9F7, 0xEDF6FC, 0xFFFFFF)
WOOD = H(0x2A1A12, 0x3C261A, 0x543624, 0x6E4A30, 0x8A6040, 0xA67C54)
def wrap(n, w, h, cells, seed):
    """soft noise that repeats at the edges, 0..1"""
    r = np.random.RandomState(seed); o = np.zeros((h, w)); amp = 1.
    for k in range(n):
        cx, cy = max(1, round(cells * w / 64) << k), max(1, round(cells * h / 64) << k); g = r.rand(cy, cx); x = np.arange(w) * cx / w; y = np.arange(h) * cy / h; i, j = x.astype(int), y.astype(int); a, b = x - i, y - j; a = a * a * (3 - 2 * a); b = (b * b * (3 - 2 * b))[:, None]; q = lambda u, v: g[np.ix_((j + u) % cy, (i + v) % cx)]
        o += amp * ((q(0, 0) * (1 - a) + q(0, 1) * a) * (1 - b) + (q(1, 0) * (1 - a) + q(1, 1) * a) * b); amp *= .55
    return (o - o.min()) / (o.max() - o.min())
def chips(w, h, n, seed, squash=1.):
    """broken faces that repeat at the edges: distance to the joint, number of the face, how it is tipped"""
    r = np.random.RandomState(seed); p = np.stack([r.rand(n) * w, r.rand(n) * h], 1); y, x = np.mgrid[0:h, 0:w] + .5
    d = np.array([np.hypot((x - a + w / 2) % w - w / 2, ((y - b + h / 2) % h - h / 2) * squash) + r.rand() * 1.5 for a, b in p]); s = np.sort(d, 0); i = d.argmin(0); up = np.zeros((h, w))
    for k, (a, b) in enumerate(p): m = i == k; up[m] = (((x - a + w / 2) % w - w / 2) * -.5 + ((y - b + h / 2) % h - h / 2) * -.9)[m]
    return s[1] - s[0], i, up / math.sqrt(w * h / n)
def tone(v, ramp): return ramp[np.clip((np.clip(v, 0, .999) * len(ramp)).astype(int), 0, len(ramp) - 1)]
def ice(w, h, ramp, n, seed, squash=.6, light=0xCDF4FF, cracks=9, deep=.0):
    """clear ice: broken faces with a bright joint, darker in the depth, white cracks that run through"""
    r = np.random.RandomState(seed); e, i, up = chips(w, h, n, seed, squash); g = tone(.42 - deep + .22 * (r.rand(n)[i] - .5) + .42 * up + .22 * (wrap(3, w, h, 6, seed + 1) - .5), ramp); L = H(light)[0]
    lit = (e < .9) & (wrap(2, w, h, 5, seed + 7) > .38); g[lit] = g[lit] * .35 + L * .65; low = (np.roll(e, 1, 0) < .9) & ~lit; g[low] *= .74
    for _ in range(cracks):
        x, y, a = r.randint(w), r.randint(h), r.uniform(0, 6.3)
        for k in range(r.randint(6, 20)):
            q = g[int(y) % h, int(x) % w]; q[:] = q * .25 + L * .75; g[int(y + 1) % h, int(x) % w] *= .8; x += math.cos(a); y += math.sin(a)
            if r.rand() < .25: a += r.choice((-.9, .9))
    for _ in range(w * h // 300): g[r.randint(h), r.randint(w)] = L                                # bubbles
    return g
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); R = np.random.RandomState(3)
    def put(n, a): x, y, w, h = AT[n]; assert a.shape[:2] == (h, w), (n, a.shape); P[y:y + h, x:x + w, :3] = np.clip(a, 0, 255); P[y:y + h, x:x + w, 3] = 255
    def clear(w, h, ramp, seed, cracks, bubbles, wave=.06, bands=()):
        """one long piece of clear ice: its root below, deep blue, its tip above, pale; a bright rim at the left and at the tip, a few hair cracks, small bubbles"""
        r = np.random.RandomState(seed); y, x = np.mgrid[0:h, 0:w]; soft = wrap(1, w, h, 3 * 64 / w, seed) - .5; t = np.clip(1 - y / (h - 1) + wave * soft, 0, 1); C = H(*ramp); g = np.stack([np.interp(t, np.linspace(0, 1, len(C)), C[:, i]) for i in range(3)], -1)
        for at, wide, much in bands: g *= 1 + (much * np.exp(-((t + .10 * soft - at) / wide) ** 2))[..., None]
        L = np.array((240, 252, 255.)); g *= (1 - .10 * np.sin(np.pi * x / (w - 1)) * (1 - t))[..., None]
        for _ in range(cracks):
            a, b, way = r.uniform(.15, .9) * w, r.uniform(.35, 1) * h, r.uniform(-.5, .5)
            for i in range(int(h * r.uniform(.15, .34))):
                q = g[int(b - i) % h, int(a) % w]; q[:] = q * .45 + L * .55; a += way
                if r.rand() < .12: way = r.uniform(-.8, .8)
        for _ in range(bubbles): i, j = r.randint(2, h - 2), r.randint(w // 8, w - 2); g[i, j] = g[i, j] * .4 + L * .6
        rim = np.maximum(np.clip(1 - x / (w * .07), 0, 1), np.clip(1 - y / (h * .07), 0, 1))[..., None] * .8; return g * (1 - rim) + L * rim
    put("glass", clear(96, 96, (0x0F3A70, 0x1A5798, 0x2B7CC0, 0x4FA6DC, 0x8CCEEF, 0xD2F0FC), 5, 5, 16)); put("frost", clear(64, 64, (0x74B2DC, 0xA2D3EF, 0xCBE9F8, 0xE9F8FE, 0xFFFFFF), 11, 3, 6)); put("core", clear(48, 48, (0x2076B8, 0x3C9ED8, 0x6CC4EE, 0xA8E2F8, 0xE4F8FF), 21, 3, 8)); put("deep", ice(48, 48, H(0x061A38, 0x0A2850, 0x0F3868, 0x174C84, 0x2064A0), 8, 23, .5, 0x5FB4E4, 5))
    put("berg", clear(96, 96, (0x154478, 0x2465A4, 0x3F8CC8, 0x71B4E0, 0xACD9F1, 0xE2F4FC), 9, 6, 14, .10, ((.24, .018, -.20), (.41, .03, .10), (.55, .014, -.14), (.74, .012, -.10))))      # the glacier: a few thin soft layers
    v = wrap(4, 64, 64, 4, 31); t = np.clip(1 - np.arange(64)[:, None] / 63. + .10 * (v - .5), 0, 1); put("snow", np.stack([np.interp(t, (0, .25, .5, .75, 1), H(0x74A2D6, 0x98BEE6, 0xC4DBF2, 0xE8F2FB, 0xFFFFFF)[:, i]) for i in range(3)], -1))
    def hair(w, h, ramp, seed, n, long, way=0.):
        r = np.random.RandomState(seed); g = tone(.35 + .35 * wrap(3, w, h, 8, seed), ramp)
        for _ in range(n):
            x, y, l, c = r.randint(w), r.randint(h), r.randint(3, long), r.randint(1, len(ramp))
            for i in range(l): g[(y + i) % h, int(x + i * way) % w] = ramp[max(0, c - (i == l - 1) * 2)]
        return g
    put("coat", hair(48, 48, H(0x7C92AE, 0xA2B6CE, 0xC4D4E4, 0xDEE8F2, 0xF2F7FB, 0xFFFFFF), 41, 190, 7)); put("belly", hair(32, 32, H(0x5A7090, 0x7389A6, 0x90A5BE, 0xAEC0D4, 0xCAD8E6), 43, 80, 8))
    # the snow leopard, cut from ice: a smooth blue body, small dark rosettes in even rows, each open and with a blue heart
    w, h = 64, 48; y, x = np.mgrid[0:h, 0:w]; v = wrap(1, w, h, 5, 51)[..., None]; g = H(0x5CA8E0)[0] * (1 - v) + H(0x84C6EE)[0] * v
    for k in range(56):
        a, b = (k % 8) * 8 + (k // 8 % 2) * 4 + R.uniform(-.8, .8), (k // 8) * 6.86 + 3 + R.uniform(-.7, .7); d = np.hypot((x - a + w / 2) % w - w / 2, (y - b + h / 2) % h - h / 2); an = np.arctan2(y - b, x - a); ring = (d < 1.65) & (d >= .7) & (np.sin(an + k * 1.9) > -.80); g[ring] = H(0x143C70)[0]; g[d < .7] = H(0x3F8CC8)[0]
    put("leo", g)
    def planks(w, h, n, seed):
        r = np.random.RandomState(seed); v = wrap(3, w, h, 6, seed); g = np.zeros((h, w, 3)); s = h // n
        for y in range(h): k = y // s; t = .32 + .22 * (r.rand() - .5) * .4 + .3 * (v[y] - .5) + .12 * ((k * 7) % 3 - 1); g[y] = tone(t, WOOD) * (.55 if y % s == s - 1 else 1.18 if y % s == 0 else 1)
        return g
    put("wood", planks(48, 48, 4, 61))
    g = np.ones((48, 32, 3)) * WOOD[1]; yy = np.arange(48)                 # carved band: two cords that wind round each other, cut into the wood, rubbed with bronze and glacier blue
    for ph, c in ((0, 0xD08C46), (math.pi, 0x5AB8E0)):
        for y in yy:
            m = 15.5 + 8.5 * math.sin(y * math.tau / 24 + ph)
            for o in range(-3, 4): q = int(round(m + o)); over = math.cos(y * math.tau / 24 + ph) > -.2 or abs(m - 15.5) > 4; g[y, q] = H(c)[0] * (1.12 if o < -1 else .8 if o > 1 else 1) if abs(o) < 3 and over else g[y, q] if not over else WOOD[0]
    g[:, :2] = WOOD[4]; g[:, 30:] = WOOD[4]; g[:, 2] = WOOD[0]; g[:, 29] = WOOD[0]; put("knot", g)
    put("bone", tone(.35 + .5 * wrap(3, 24, 16, 10, 71), H(0xA8987C, 0xC6B898, 0xDED2B6, 0xEFE7D2, 0xFBF7EA))); put("bronze", tone(.2 + .6 * wrap(3, 24, 16, 12, 73), H(0x5C3416, 0x81501F, 0xA86D2C, 0xCB8D40, 0xE8B566))); put("horn", tone(.3 + .5 * wrap(3, 16, 32, 10, 75), H(0x6A5A48, 0x8A7860, 0xAC9A7E, 0xCCBD9F, 0xE6DBC2)))
    put("gold", tone(wrap(2, 16, 16, 12, 77), H(0xB87A24, 0xDCA23C, 0xF6CC66))); put("lamp", tone(.3 + .6 * wrap(2, 16, 16, 8, 79), H(0xFF9A2A, 0xFFBE4A, 0xFFE28A, 0xFFF6CE))); put("dark", tone(wrap(2, 16, 16, 12, 81), H(0x0A1626, 0x0F2036, 0x162C48)))
    g = np.ones((16, 16, 3)) * H(0x1FA8F4)[0]; d = np.hypot(*(np.mgrid[0:16, 0:16] - 7.5)); g[d < 6] = H(0x63D4FF)[0]; g[d < 3.4] = H(0xE4FBFF)[0]; put("eye", g)
    put("iron", tone(.15 + .6 * wrap(3, 32, 16, 12, 83), H(0x2A3038, 0x3E4650, 0x58626E, 0x788490, 0xA2AEB8))); g = np.array([[H(0x5E4326, 0x7E5E38, 0xA2804F, 0xC2A06C)[(x + y * 2) // 2 % 4] for x in range(32)] for y in range(16)]); put("rope", g)
    v = wrap(3, 32, 32, 8, 91); put("cloth", np.array([[H(0x14506E, 0x1C6A8C, 0x2886A8)[int(np.clip(v[y, x] * 2.4 + (x % 4 == 0) * .5, 0, 2))] if y % 16 > 3 else H(0xD8E6EC)[0] for x in range(32)] for y in range(32)]))
    v = wrap(3, 48, 32, 6, 93); g = np.array([[(H(0xE8E2D0)[0] if x // 8 % 2 else H(0x9C2F2A)[0]) * (.72 + .4 * v[y, x]) for x in range(48)] for y in range(32)]); put("sail", g)
    v = wrap(3, 32, 48, 8, 95); put("bark", np.array([[WOOD[int(np.clip(.6 + 3.0 * abs(math.sin(x * .8 + 1.2 * math.sin(y * .22))) + 1.2 * (v[y, x] - .5), 0, 5))] * np.array((.92, .96, 1.05)) for x in range(32)] for y in range(48)]))
    g = tone(.1 + .6 * wrap(4, 48, 48, 8, 97), H(0x1C1A20, 0x2A2628, 0x3B332F, 0x4F443A, 0x66594A)); [g.__setitem__((R.randint(48), R.randint(48)), H(0xBEE4F6)[0]) for _ in range(16)]; put("earth", g); g = ice(48, 32, H(0x26303E, 0x344152, 0x465568, 0x5C6C80, 0x788A9E), 8, 111, .9, 0x9FB4C8, 3); put("rock", g)
    g = hair(48, 48, H(0x0B2E2E, 0x0F3F3C, 0x16544C, 0x226A5A, 0x35846C), 99, 230, 6, .4); put("fir", g)
    # shingles: rows of round-ended wood, frost on every edge
    g = np.zeros((32, 64, 3))
    for y in range(32):
        for x in range(64): r = y // 8; k = (x + 4 * (r % 2)) % 8; low = y % 8 - (0 if 1 < k < 6 else -1); c = WOOD[1 + ((x + 4 * (r % 2)) // 8 * 5 + r * 3) % 3]; g[y, x] = c * (1.25 if y % 8 == 0 else 1) if k and low < 7 else WOOD[0]; g[y, x] = H(0xBFE2F4)[0] if low == 6 and k else g[y, x]
    put("shingle", g)
    # a foe caught in the ice: a dark shape behind a clear pane
    g = ice(40, 48, GLASS[1:], 6, 103, .5, 0xBEEEFF, 3, -.14); g = g * .55 + H(0xA6E6FC)[0] * .45; im = Image.new("L", (40, 48)); d = ImageDraw.Draw(im); d.rectangle((15, 5, 24, 14), fill=255); d.rectangle((13, 16, 26, 31), fill=255); d.polygon([(8, 10), (12, 8), (14, 18), (13, 24), (9, 20)], fill=255); d.polygon([(27, 17), (32, 24), (31, 32), (28, 32), (26, 24)], fill=255); d.rectangle((14, 32, 18, 46), fill=255); d.rectangle((21, 32, 25, 46), fill=255)
    a = np.array(im) / 255.; soft = (a + np.roll(a, 1, 0) + np.roll(a, 1, 1) + np.roll(a, -1, 0) + np.roll(a, -1, 1)) / 5; g = g * (1 - .82 * soft[..., None]) + H(0x06162E)[0] * .82 * soft[..., None]; put("shade", g)
    # driving snow: long slanted streaks, white over blue
    y, x = np.mgrid[0:48, 0:72]; v = wrap(4, 72, 48, 5, 105); s = .5 + .5 * np.sin((x * math.tau / 72 * 2 + y * math.tau / 48 * 4 + 5 * v)); put("spirit", tone(.18 + .5 * s + .35 * v, H(0x4F7FB2, 0x7AA5D0, 0xA6C8E6, 0xCCE1F3, 0xE8F3FB, 0xFFFFFF)))
    v = wrap(3, 48, 48, 8, 107); s = .5 + .5 * np.sin(np.arange(48) * math.tau / 8)[None, :] ; put("beard", tone(.12 + .55 * s + .4 * (v - .3), H(0x1E6CA8, 0x3A94CC, 0x6ABCE4, 0xA2DBF4, 0xD6F2FC, 0xFFFFFF)))
    Image.fromarray(P).save(f"{OUT}/magic_kit_winter.png")
    # ------------------------------------------------------------------ her sigil: outer ring of frost flowers, a ring of claw cuts, in the middle a tree that grows out of a pair of antlers
    S = 4; N = 256 * S; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); C = N / 2; P2 = lambda r, a: (C + math.sin(a) * r * C, C - math.cos(a) * r * C)
    def line(p, w): d.line([tuple(q) for q in p], fill=255, width=int(w * S), joint="curve"); [d.ellipse((q[0] - w * S / 2, q[1] - w * S / 2, q[0] + w * S / 2, q[1] + w * S / 2), fill=255) for q in p]
    def ring(r, w): d.ellipse((C - r * C, C - r * C, C + r * C, C + r * C), outline=255, width=int(w * S))
    def fern(x, y, a, l, w, n):
        """a frost flower: a bent rib with side ribs that have side ribs"""
        p = [(x, y)]; k = 9
        for i in range(k): a += .05 * n; x += math.sin(a) * l / k; y -= math.cos(a) * l / k; p.append((x, y))
        line(p, w)
        if l > 9 * S:
            for i in range(2, k): [fern(*p[i], a - .05 * n * (k - i) + s * 1.0, l * .40 * (1 - i / k * .75), max(.8, w * .66), s) for s in (-1, 1)]
    ring(.985, 2.6); ring(.93, 1.1)
    for i in range(12): a = math.tau * i / 12; x, y = P2(.925, a); fern(x, y, a + math.pi + .55, 27 * S, 1.9, -1); x, y = P2(.955, a + .26); d.ellipse((x - 5 * S, y - 5 * S, x + 5 * S, y + 5 * S), fill=255)
    ring(.79, 2.0); ring(.61, 2.0)
    for i in range(9):                                                    # three claw cuts, nine times round
        for k in (-1, 0, 1): a = math.tau * i / 9 + k * .10; q = [P2(.625 + .155 * u, a + .12 * math.sin(u * 2.4)) for u in np.linspace(.06 + .10 * abs(k), .94 - .10 * abs(k), 9)]; [line(q[j:j + 2], 1.2 + 3.0 * math.sin(math.pi * (j + .7) / 9)) for j in range(8)]
        a = math.tau * (i + .5) / 9; x, y = P2(.70, a); d.polygon([P2(.755, a), P2(.70, a + .05), P2(.645, a), P2(.70, a - .05)], fill=255)
    ring(.575, 1.2)
    def grow(x, y, a, l, w):                                              # the tree
        X, Y = x + math.sin(a) * l, y - math.cos(a) * l; line([(x, y), ((x + X) / 2 + math.cos(a) * l * .06, (y + Y) / 2), (X, Y)], w)
        if w > 1.1: grow(X, Y, a - .42, l * .76, w * .66); grow(X, Y, a + .38, l * .72, w * .66)
    grow(C, C + .30 * C, 0, .24 * C, 6.4)
    for s in (-1, 1):                                                     # the antlers that hold it
        q = [(C + s * (.03 + .40 * math.sin(u * 1.5)) * C, C + (.47 - .62 * u ** 1.6) * C) for u in np.linspace(0, 1, 14)]; [line(q[j:j + 2], 6 - .32 * j) for j in range(13)]
        for j, l in ((3, .13), (6, .17), (9, .15), (11, .10)): x, y = q[j]; line([(x, y), (x + s * l * .75 * C, y - l * .2 * C), (x + s * l * .95 * C, y - l * .85 * C)], 3.0)
        line([(C, C + .34 * C), (C + s * .05 * C, C + .44 * C), (C + s * .16 * C, C + .50 * C)], 3)
    F = np.array(im.resize((256, 256), Image.LANCZOS)) / 255.; yy, xx = np.mgrid[0:256, 0:256]; free = np.hypot(xx - 127.5, yy - 127.5) > 127.8
    r = np.random.RandomState(7); y, x = np.mgrid[0:36, 0:36].astype(float)
    def heap(seed, n, flat, top):
        q = np.random.RandomState(seed); o = np.zeros((36, 36)); wob = 3 * (wrap(3, 36, 36, 5, seed) - .5)
        for i in range(n): a = i * 2.4; dd = 8.5 * math.sqrt(i / n); X, Y, s = 18 + math.cos(a) * dd, 19 + math.sin(a) * dd * flat, q.uniform(5.0, 8.5); e = np.hypot(x + wob - X, y + wob.T - Y) / s; o = np.maximum(o, np.sqrt(np.clip(1 - e * e, 0, 1)) * (.85 - .35 * np.clip((y - Y) / s, -1, 1)) * top)
        return np.clip(o * (.8 + .35 * wrap(3, 36, 36, 8, seed + 1)), 0, 1) * np.clip((17 - np.hypot(x - 17.5, y - 17.5)) / 3, 0, 1)
    def corner(px, py, a): F[py:py + 36, px:px + 36] = np.where(free[py:py + 36, px:px + 36], a, F[py:py + 36, px:px + 36])
    corner(1, 1, heap(3, 9, .7, 1.)); corner(219, 1, heap(9, 6, .9, 1.25))
    # a gust: long torn strands; and flakes of different size
    v = wrap(3, 36, 36, 6, 13); g = np.clip(.5 + .7 * np.sin((y + 3 * np.sin(x * .17)) * 1.15 + 4 * v), 0, 1) * np.sin(np.clip((y + .5) / 36, 0, 1) * math.pi) * np.sin(np.clip((x + .5) / 36, 0, 1) * math.pi) ** .5; corner(1, 219, g)
    f = np.zeros((36, 36)); [np.maximum(f, np.clip(1.35 - np.hypot(x - a, y - b) / s, 0, 1), out=f) for a, b, s in ((8, 9, 2.6), (22, 6, 1.8), (28, 17, 2.4), (15, 19, 1.7), (6, 25, 1.9), (20, 29, 2.8), (30, 28, 1.5), (13, 32, 1.3))]; corner(219, 219, f)
    Z = np.full((256, 256, 4), 255, np.uint8); Z[..., 3] = np.clip(F * 255, 0, 255); Image.fromarray(Z).save(f"{OUT}/magic_sign_winter.png")
