"""Paints the two pictures of the Sovereign of Hollow Stars' second set of attacks: the sheet of the solid things (magic_kit_hollowb.png, 512 x 512, pixel art) and her casting sigil (magic_sign_hollowb.png, white on clear).
  python3 paint_kit_hollowb.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"crust": (0, 0, 64, 64), "night": (64, 0, 64, 64), "lens": (128, 0, 64, 64), "feather": (192, 0, 32, 64), "glass": (224, 0, 32, 64),
      "stone": (0, 64, 48, 48), "silver": (48, 64, 48, 48), "iron": (96, 64, 48, 48), "burnt": (144, 64, 48, 48), "earth": (192, 64, 64, 48),
      "grass": (0, 112, 48, 48), "black": (48, 112, 48, 48), "glaze": (96, 112, 64, 48), "gold": (160, 112, 32, 48), "core": (192, 112, 32, 48), "void": (224, 112, 32, 48),
      "cloth": (0, 160, 64, 64), "band": (64, 160, 96, 16), "bandb": (64, 176, 96, 16), "step": (64, 192, 48, 48), "horn": (112, 192, 32, 48), "jewel": (160, 160, 32, 32), "inlay": (192, 160, 64, 64), "seam": (144, 192, 16, 48), "white": (160, 192, 32, 32)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    STONE = (0x0C0818, 0x19122C, 0x292042, 0x3B305A, 0x524576, 0x706096, 0x9488B8); SILVER = (0x23243C, 0x3F4364, 0x666B90, 0x9299BA, 0xBCC3DC, 0xE0E5F4, 0xFFFFFF); IRON = (0x08070C, 0x12101A, 0x1E1B28, 0x2D2938, 0x413C4E, 0x5C566C, 0x8A839C)
    BURNT = (0x1C1624, 0x382E44, 0x584C66, 0x7C6F8C, 0xA398B2, 0xCCC2D6, 0xF6F0FA); EARTH = (0x1C100A, 0x311C11, 0x4A2C1A, 0x664026, 0x825636, 0x9E6F4A); GRASS = (0x1E3A12, 0x2E541A, 0x3F6E24, 0x528A30, 0x6CA840, 0x8CC458); GOLD = (0x5A3208, 0x8A5410, 0xBC7E1C, 0xE4AC34, 0xFFD464, 0xFFF0B0); GLASS = (0x080618, 0x100C2C, 0x1C1548, 0x2E2270, 0x4836A4, 0x7A5CE0, 0xBCA4FF)
    LIGHT = (0x4A1EB0, 0x7A3CF0, 0xA672FF, 0xD0B0FF, 0xF6ECFF)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(idx, (h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); a[on, :3] = v[on]; a[..., 3] = 255
    def blobs(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    def cells(w, h, n, seed):
        """how near a pixel is to the border of the shards the cell is broken into (0 on it), and which shard it is in; it repeats at the edges"""
        g = np.random.RandomState(seed); p = g.rand(n, 2) * (w, h); yy, xx = np.mgrid[0:h, 0:w]; d = np.stack([np.hypot((xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2) for a, b in p]); s = np.sort(d, 0); return s[1] - s[0], d.argmin(0)
    def stars(n, count, seed, big=0):
        x, y, w, h = AT[n]; g = np.random.RandomState(seed)
        for i in range(count):
            a, b = g.randint(2, w - 2), g.randint(2, h - 2); c = [(0xFF, 0xFF, 0xFF), (0xD8, 0xC8, 0xFF), (0x9C, 0x84, 0xF0)][min(2, i * 3 // count)]; P[y + b, x + a, :3] = c
            if i < big:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): P[y + b + dy, x + a + dx, :3] = (0xB4, 0x98, 0xFF)
    # the crust of a dead star: dark shards, light in the cracks between them
    w, h, xx, yy, e = grid("crust"); d, who = cells(w, h, 13, 5); g = np.random.RandomState(3); v = 2.2 + g.rand(13)[who] * 1.5 + (blobs(w, h, 10, 4) - .5) * 1.8 - (d < 3.4) * 1.0; put("crust", v, STONE); put("crust", np.where(d < .7, 4, np.where(d < 1.3, 2.4, 1)), LIGHT, (d < 1.9) & (blobs(w, h, 16, 9) > .22))
    w, h, xx, yy, e = grid("stone"); d, who = cells(w, h, 8, 15); g = np.random.RandomState(13); v = 2.5 + g.rand(8)[who] * 1.3 + (blobs(w, h, 8, 14) - .5) * 1.8; v = np.where(d < 1, .8, v); v = np.where((d >= 1) & (d < 2), v + .8, v); put("stone", v, STONE)
    # metals
    for n, ramp, s, mid in (("silver", SILVER, 3, 3.7), ("iron", IRON, 21, 2.2), ("burnt", BURNT, 27, 2.6), ("gold", GOLD, 31, 3.2)):
        w, h, xx, yy, e = grid(n); g = np.random.RandomState(s); v = mid + (blobs(w, h, 12, s) - .5) * 2.0 + (g.rand(h)[:, None] - .5) * .8 + (blobs(w, h, 4, s + 1) > .84) * .9 - (blobs(w, h, 6, s + 2) > .86) * 1.0; put(n, v, ramp)
    x, y, w, h = AT["burnt"]; q = blobs(w, h, 10, 47) > .74; put("burnt", 3 + 2 * blobs(w, h, 6, 48), (0x1A1030, 0x2E1C54, 0x482E80, 0x6A48B4, 0x9A78E0, 0xC0A8F4), q)      # blued by the heat
    w, h, xx, yy, e = grid("band"); v = np.where((yy == 0) | (yy == 15), 1, np.where((yy == 1) | (yy == 14), 5.4, np.where((yy == 2) | (yy == 13), 2, 3.4))); u = xx % 16 - 7.5; b = yy - 7.5; st = np.abs(u) ** .6 + np.abs(b) ** .6 < 2.9; v = np.where(st, 5.8, v); v = np.where((np.abs(np.abs(u) - 7) < .8) & (np.abs(b) < 2), 1.6, v); put("band", v, SILVER)
    w, h, xx, yy, e = grid("bandb"); v = np.where((yy == 0) | (yy == 15), .6, np.where((yy == 1) | (yy == 14), 4.6, np.where((yy == 2) | (yy == 13), 1.2, 2.6 + (blobs(w, h, 6, 8) - .5)))); u = xx % 24 - 11.5; dd = np.abs(u) + np.abs(yy - 7.5); v = np.where(dd < 6.2, 5, v); put("bandb", v, BURNT); put("bandb", 3.6 - dd * .7 + (u < 0), LIGHT, dd < 4.6)
    # the night: a dark sky with a violet cloud across and stars
    w, h, xx, yy, e = grid("night"); c = blobs(w, h, 20, 61); band = np.exp(-((xx * .5 + yy - 46 + 14 * (c - .5)) / 13.) ** 2); v = .6 + 2.4 * c * .6 + 3.2 * band * (.4 + .8 * blobs(w, h, 8, 62)); put("night", v, (0x07051A, 0x0E0930, 0x1A1050, 0x2E1A7C, 0x4C2AAE, 0x7E4EE0, 0xB890FF)); stars("night", 54, 63, 7)
    # the sky in a lens, hung upside down: dark hills on top, the glow of the horizon under them, then night and stars with a moon; the rim bends dark
    w, h, xx, yy, e = grid("lens"); r = np.hypot(xx - 31.5, yy - 31.5) / 32; hill = 15 + 4 * np.sin(xx * .22 + 1) + 3 * np.sin(xx * .47); f = (yy - hill) / 40; v = np.where(f < 0, 0, np.clip(6.2 - 8.5 * f, .8, 6)) + (blobs(w, h, 10, 71) - .5) * 1.1 * (f > 0); put("lens", v, (0x0A0820, 0x140E3C, 0x24186A, 0x40289C, 0x7048D8, 0xAE80FF, 0xF0D8FF)); stars("lens", 0, 1)
    g = np.random.RandomState(72)
    for i in range(34):
        a, b = g.randint(4, 60), g.randint(32, 62)
        P[b, 128 + a, :3] = (255, 255, 255) if i < 14 else (190, 170, 255)
    q = np.hypot(xx - 41, yy - 44); put("lens", 5 - (q > 4) - .4 * (xx < 40), (0x4A3A90, 0x7A68C0, 0xA898E0, 0xD0C4F4, 0xF0EAFF, 0xFFFFFF), (q < 5.6) & (np.hypot(xx - 38, yy - 42) > 4.4)); x, y, *_ = AT["lens"]; P[y:y + h, x:x + w, :3] = (P[y:y + h, x:x + w, :3] * np.clip(1.6 - .8 * r ** 3, 0, 1)[..., None]).astype(np.uint8); put("lens", 5, SILVER, (np.abs(np.hypot(xx - 31.5, yy - 31.5) - 27) < .9) & (xx < 22) & (yy > 14) & (yy < 40))
    # night glass: long facets, an edge that catches light, stars inside
    w, h, xx, yy, e = grid("glass"); d, who = cells(w, h, 9, 81); g = np.random.RandomState(82); v = 1.3 + g.rand(9)[who] * 1.7 + (d < 1) * 1.8; put("glass", v, GLASS); stars("glass", 20, 83, 3)
    w, h, xx, yy, e = grid("feather"); bar = np.abs(xx - 15.5); v = 1.7 + (((xx > 15) * 2 - 1) * 0 + (yy + bar * .9) % 7 < 1.2) * -1.0 + (blobs(w, h, 6, 85) - .5) * .8 + (bar > 12.5) * 2.2 + (bar > 14.4) * 1.4 + (yy > 56) * 1.3 + (yy > 60) * 1.4; put("feather", v, GLASS); put("feather", 4.6 + (bar < .7), GLASS, bar < 1.6); stars("feather", 12, 86, 2)
    # ground: earth in layers with roots and stones, grass with a ragged lower edge, black glass, the cloth of the gravity well
    w, h, xx, yy, e = grid("earth"); v = 2.6 + (blobs(w, h, 8, 91) - .5) * 2.6 - (yy > 32) * .7 - (yy > 42) * .7; put("earth", v, EARTH); q = blobs(w, h, 5, 92) > .83; put("earth", 3.5 + (yy % 3 == 0), STONE, q)
    w, h, xx, yy, e = grid("grass"); g = np.random.RandomState(93); v = 2.6 + (blobs(w, h, 8, 94) - .5) * 1.8 + (g.rand(h, w) - .5) * 1.5; put("grass", v, GRASS)
    w, h, xx, yy, e = grid("black"); d, who = cells(w, h, 7, 95); g = np.random.RandomState(96); v = .7 + g.rand(7)[who] * 1.4 + ((xx + yy) % 23 < 2) * 1.0; put("black", v, GLASS); put("black", 2.6, GOLD, (d < .8) & (blobs(w, h, 10, 109) > .5))
    w, h, xx, yy, e = grid("cloth"); v = 1.5 + (blobs(w, h, 10, 97) - .5) * 1.6; put("cloth", v, (0x0C0716, 0x180E2A, 0x281A42, 0x3A2760, 0x543C84)); q = np.minimum(np.minimum(xx % 16, 15 - xx % 16), np.minimum(yy % 16, 15 - yy % 16)); put("cloth", np.where(q == 0, 3.4, 1.2), LIGHT, q < 2)
    w, h, xx, yy, e = grid("glaze"); v = 1.5 + (blobs(w, h, 12, 98) - .5) * 1.4 + (yy < 3) * 1.6 + 1.6 * np.exp(-((yy - 14 - 5 * np.sin(xx * .1)) / 5.) ** 2); put("glaze", v, (0x0A0A24, 0x14143E, 0x20205C, 0x323282, 0x4C4CAE, 0x7A7AD8)); stars("glaze", 26, 99, 4)
    # lights: the fire under the crust, blue-black nothing, a jewel, a lit step, starlight that is laid into stone
    w, h, xx, yy, e = grid("core"); put("core", 1.2 + 3.2 * blobs(w, h, 8, 101), LIGHT)
    w, h, xx, yy, e = grid("void"); put("void", .4 + 1.6 * blobs(w, h, 12, 102), (0x020106, 0x07040F, 0x0E081C, 0x180E2E))
    w, h, xx, yy, e = grid("jewel"); d = np.maximum(np.abs(xx - 15.5), np.abs(yy - 15.5)); v = 3.6 - (yy > xx) * 1.2 - (yy + xx > 31) * .9 + (d < 8) * 1.0 - (d > 14) * 1.4; put("jewel", v, (0x2A0E70, 0x4A1EB0, 0x7440EC, 0xA47CFF, 0xDCC8FF, 0xFFFFFF))
    w, h, xx, yy, e = grid("step"); v = 2.6 + (blobs(w, h, 8, 103) - .5) * 1.4 + (e < 2) * 1.2 - (e == 2) * 1.8; put("step", v, STONE); u, b = np.abs(xx - 23.5), np.abs(yy - 23.5); st = u ** .62 + b ** .62; put("step", 4.4 - (st - 2.2) * .8, LIGHT, st < 6.4)
    w, h, xx, yy, e = grid("horn"); v = 5.6 - yy * .085 + (blobs(w, h, 6, 104) - .5) * 1.2 - (yy > 44) * 1.4; put("horn", v, SILVER)
    w, h, xx, yy, e = grid("inlay"); u, b = np.abs(xx - 31.5), np.abs(yy - 31.5); st = u ** .6 + b ** .6; v = 1.6 + (blobs(w, h, 10, 105) - .5) * 1.2; put("inlay", v, STONE); put("inlay", 3.4 - (st > 6) * 1.2, SILVER, st < 8); put("inlay", 4.2 - (st - 2) * .6, LIGHT, st < 5)
    w, h, xx, yy, e = grid("seam"); put("seam", 4.4 - np.abs(xx - 7.5) * .5 + (blobs(w, h, 4, 106) - .5) * 1.2, GOLD); w, h, xx, yy, e = grid("white"); put("white", 4 - blobs(w, h, 8, 107), LIGHT)
    P = P.repeat(2, 0).repeat(2, 1)                      # twice as fine, so that the tongues of black fire get a clean outline; the rest stays as it is
    for f, (X, Y) in enumerate(((0, 448), (64, 448), (384, 448), (448, 448))):
        yy, xx = np.mgrid[0:64, 0:64]; v = (63 - yy) / 63; u = (xx + .5) / 64; d = np.full((64, 64), -9.)
        for c, h, w, sway in ((.50, .97, .27, .10), (.27, .52 + .12 * (f % 2), .19, .07), (.74, .66 - .10 * (f % 2), .19, .08), (.62, .40, .16, .05)):
            q = np.clip(v / h, 0, 1); mid = c + sway * np.sin(q * 5.2 + f * 1.6 + c * 9) * q; wide = w * (1 - q) ** .75 * (1 + .55 * q); d = np.maximum(d, np.where(v <= h, wide - np.abs(u - mid), -9))
        d += .008 * np.sin(yy * .28 + f * 1.6 + xx * .1); C4 = (0xF4ECFF, 0xB48CFF, 0x7A42EE, 0x431C9C, 0x1A0A44, 0x06030C)
        idx = np.digitize(d, (.014, .034, .056, .078, .104)); cell = np.zeros((64, 64, 4), np.uint8); cell[..., :3] = np.array([H(c) for c in C4])[idx]; cell[..., 3] = np.where(d > 0, 255, 0); P[Y:Y + 64, X:X + 64] = cell
    Image.fromarray(P).save(OUT + "/magic_kit_hollowb.png")
    # her sigil: the cage of the black sun. A broken outer ring with eight plates that stand apart, orbits with dead stars on them, a script of falling stars, and in the middle the sun with eight cracks
    N = 1024; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); k = N / 2; C = lambda r, a: (k + r * k * math.sin(a), k - r * k * math.cos(a)); T = math.tau
    def arc(r, a, b, w): D.line([C(r, a + (b - a) * i / 48) for i in range(49)], fill=255, width=w, joint="curve")
    def star(r, a, s, thin=.28, n=4, turn=0.): c = C(r, a); D.polygon([(c[0] + s * (1 if i % 2 == 0 else thin) * math.sin(a + turn + math.pi * i / n), c[1] - s * (1 if i % 2 == 0 else thin) * math.cos(a + turn + math.pi * i / n)) for i in range(2 * n)], fill=255)
    for i in range(8):
        a = T * i / 8; arc(.975, a + .05, a + T / 8 - .05, 9); arc(.90, a + .09, a + T / 8 - .09, 4)
        for q in (.05, T / 8 - .05): D.line([C(.975, a + q), C(.90, a + q + (.04 if q < .1 else -.04))], fill=255, width=6)
        star(.935, a, 30); D.line([C(.915, a + T / 16 - .12), C(.955, a + T / 16), C(.915, a + T / 16 + .12)], fill=255, width=6, joint="curve")
    arc(.80, 0, T, 6); arc(.62, 0, T, 6)
    for i in range(16):
        a = T * (i + .5) / 16; g = i * 5 % 8
        if g % 2 == 0: star(.71, a, 26, .3); D.line([C(.745, a), C(.785, a)], fill=255, width=5)
        else: arc(.71, a - .045, a + .045, 5); D.line([C(.66, a - .05), C(.71, a + .02), C(.70, a - .03), C(.765, a + .05)], fill=255, width=5)
    for i, (r, n) in enumerate(((.53, 3), (.43, 5))):
        arc(r, .4 * i, T * .82 + .4 * i, 5)
        for j in range(n): c = C(r, .4 * i + T * .82 * (j + .5) / n); s = 13 + 5 * (j % 2); D.ellipse([c[0] - s, c[1] - s, c[0] + s, c[1] + s], fill=255); D.ellipse([c[0] - s * .4, c[1] - s * .4, c[0] + s * .6, c[1] + s * .6], fill=0)
    r = .25 * k; D.ellipse([k - r, k - r, k + r, k + r], fill=255); r = .222 * k; D.ellipse([k - r, k - r, k + r, k + r], fill=0)
    for i in range(8): a = T * i / 8 + .2; D.line([C(.235, a), C(.17, a + .16), C(.12, a - .10), C(.05, a + .2)], fill=255, width=6, joint="curve"); star(.32, T * i / 8 + T / 16, 34, .2, 4)
    im = im.resize((256, 256), Image.LANCZOS); halo = im.filter(ImageFilter.GaussianBlur(3)); a = np.maximum(np.array(im, int), np.array(halo, int) * 7 // 10); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.minimum(255, a); Image.fromarray(o).save(OUT + "/magic_sign_hollowb.png")
