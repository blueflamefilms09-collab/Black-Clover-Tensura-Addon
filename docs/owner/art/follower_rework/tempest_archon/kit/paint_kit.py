"""Paints the two pictures of the Tempest Archon's attacks: the sheet of their solid things (magic_kit_archon.png, 256 x 256, pixel art; its alpha is a height map: what is low burns away first) and their casting sigil (magic_sign_archon.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"cloud": (0, 0, 64, 64), "marble": (64, 0, 48, 64), "flute": (112, 0, 32, 64), "skin": (144, 0, 48, 64), "wash": (192, 0, 64, 64), "wind": (0, 64, 128, 24), "wave": (0, 88, 128, 16), "jar": (128, 64, 96, 40), "clay": (224, 64, 32, 24), "wax": (224, 88, 16, 16), "light": (240, 88, 16, 16),
      "water": (0, 104, 32, 32), "ice": (32, 104, 24, 24), "red": (56, 104, 16, 16), "leaf": (72, 104, 56, 32), "fleece": (128, 104, 64, 64), "horn": (192, 104, 32, 48), "gold": (224, 104, 32, 48), "hide": (0, 136, 64, 48), "iris": (64, 136, 16, 16), "maw": (80, 136, 16, 16), "tooth": (96, 136, 16, 16),
      "white": (112, 136, 16, 16), "thatch": (64, 152, 48, 32), "blue": (112, 152, 16, 32), "pole": (128, 168, 16, 56), "sail": (144, 168, 40, 64), "door": (184, 168, 28, 40), "sun": (212, 152, 44, 44), "wisp": (0, 184, 64, 48), "band": (64, 184, 64, 16), "belly": (64, 200, 64, 24), "gale": (0, 232, 128, 24)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float)
def fbm(w, h, sx, sy, seed, octaves=3):
    """soft noise that repeats at every edge, 0..1"""
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; yy, xx = np.mgrid[0:h, 0:w]
    for _ in range(octaves):
        nx, ny = max(1, round(w / sx)), max(1, round(h / sy)); a = g.rand(ny, nx); fx, fy = xx / w * nx, yy / h * ny; x0, y0 = fx.astype(int), fy.astype(int); fx, fy = fx - x0, fy - y0; fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy); q = lambda i, j: a[(y0 + i) % ny, (x0 + j) % nx]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; sx, sy = max(1.5, sx / 2), max(1.5, sy / 2)
    o -= o.min(); return o / o.max()
def drawn(w, h, f, s=6, cut=.45):
    im = Image.new("L", (w * s, h * s)); f(ImageDraw.Draw(im), s); return np.array(im.resize((w, h), Image.BOX)) / 255. > cut
def spiral(d, s, cx, cy, r, turns, a0, width, way=1):
    p = [(s * (cx + math.cos(a0 + way * k / 40 * turns * math.tau) * r * (1 - k / 44)), s * (cy + math.sin(a0 + way * k / 40 * turns * math.tau) * r * (1 - k / 44))) for k in range(41)]; d.line(p, fill=255, width=max(1, round(width * s)), joint="curve")
def kit(folder):
    P = np.zeros((256, 256, 4)); P[..., 3] = 1
    def put(n, idx, ramp, height=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx * (len(ramp) - 1)).astype(int), 0, len(ramp) - 1)]
        P[y:y + h, x:x + w, 3] = 1 if height is None else np.clip(height, .05, 1)
    def dot(n, mask, c, k=1.): x, y, w, h = AT[n]; q = P[y:y + h, x:x + w, :3]; q[mask] = q[mask] * (1 - k) + H(c) * k
    size = lambda n: AT[n][2:]; g = lambda n: np.mgrid[0:AT[n][3], 0:AT[n][2]][::-1]
    burn = lambda n, sx=9, sy=9, seed=0, lo=.72: lo + (1 - lo) * fbm(*size(n), sx, sy, seed + 50)
    # cloud: white, with a few engraved curls as on old maps
    w, h = size("cloud"); put("cloud", .35 + .65 * fbm(w, h, 20, 16, 1), (0xC6D1EC, 0xDDE5F6, 0xF1F4FC, 0xFFFFFF), burn("cloud", 14, 12, 1, .66))
    dot("cloud", drawn(w, h, lambda d, s: [spiral(d, s, *q) for q in ((14, 14, 8, 1.4, 2.6, 1.3), (45, 11, 6, 1.2, .4, 1.2, -1), (32, 33, 9, 1.5, 3.4, 1.3), (54, 43, 7, 1.3, 2.2, 1.2), (12, 47, 7, 1.3, 5.2, 1.2, -1), (37, 56, 5, 1.1, 3, 1.1))]), 0x9FB1DC, .8)
    # marble with lilac veins, the fluted shaft, gold and its leaves
    w, h = size("marble"); v = fbm(w, h, 24, 30, 2); vein = np.abs(fbm(w, h, 22, 26, 3) - .5) < .022; put("marble", .3 + .7 * v, (0xBDB6D2, 0xD3CFE2, 0xE6E4EF, 0xF4F3F8, 0xFFFFFF), burn("marble", 7, 7, 2)); dot("marble", vein, 0x9D92BE, .8)
    w, h = size("flute"); xx, yy = g("flute"); f = xx % 8; put("flute", np.array((.05, .35, .62, .8, .95, 1, .8, .4))[f] - .22 * fbm(w, h, 8, 12, 4), (0x8C84AC, 0xB3ADCB, 0xD0CCDF, 0xE6E4EF, 0xF6F5FA, 0xFFFFFF), burn("flute", 6, 8, 3))
    AU = (0x5E3512, 0x8E5B1C, 0xC08A2C, 0xE4B446, 0xF8DA7C, 0xFFF4C8)
    w, h = size("gold"); xx, yy = g("gold"); put("gold", .35 + .5 * fbm(w, h, 9, 7, 5) + .15 * ((xx + yy) % 11 == 0), AU, burn("gold", 6, 6, 4))
    w, h = size("leaf"); xx, yy = g("leaf"); q = np.abs((xx % 14) - 6.5) / 7; put("leaf", .95 - .55 * q - .35 * ((yy + (np.abs((xx % 14) - 6.5)).astype(int)) % 6 < 2), AU, burn("leaf", 6, 6, 5)); dot("leaf", (xx % 14 == 6) | (xx % 14 == 7), 0xFFF4C8)
    # the old man's skin of weather, red cheeks, ice, eye
    w, h = size("skin"); put("skin", .25 + .75 * fbm(w, h, 16, 13, 6), (0xA9B9DC, 0xC4D0EA, 0xDCE4F4, 0xEEF2FA, 0xFAFCFF), burn("skin", 9, 9, 6, .68)); dot("skin", np.abs(fbm(w, h, 40, 7, 7) - .5) < .03, 0x93A6D0, .6)
    w, h = size("red"); put("red", .2 + .8 * fbm(w, h, 8, 8, 8), (0xC9485A, 0xDB6470, 0xE98489, 0xF3A6A6)); w, h = size("ice"); xx, yy = g("ice"); put("ice", ((xx * 2 + yy) // 6 % 4 / 3 * .6 + .4 * fbm(w, h, 6, 6, 9)), (0x4C8FD0, 0x7DB9EA, 0xB4E0FA, 0xE8F8FF))
    w, h = size("iris"); xx, yy = g("iris"); r = np.hypot(xx - 7.5, yy - 7.5); put("iris", np.where(r < 2.6, 0, np.where(r < 5.5, .4, 1)), (0x0E1636, 0x2E6BE0, 0xF4F8FF)); dot("iris", (np.abs(r - 5.4) < .7), 0x17307E); dot("iris", np.hypot(xx - 5, yy - 5) < 1.5, 0xFFFFFF)
    w, h = size("maw"); put("maw", fbm(w, h, 6, 6, 10), (0x141B42, 0x232C62, 0x3A3F86)); put("tooth", 1 - g("tooth")[1] / 15, (0xB9C6E6, 0xE4EBFA, 0xFFFFFF)); put("white", .5 + .5 * fbm(16, 16, 6, 6, 11), (0xEDEDED, 0xFFFFFF), burn("white", 5, 5, 11)); put("light", .3 + .7 * fbm(16, 16, 8, 8, 12), (0xFFC93C, 0xFFE27A, 0xFFF6CF))
    # wind: a broad blue band with a white edge, combed lengthwise
    w, h = size("wind"); xx, yy = g("wind"); s = fbm(w, h, 40, 3, 13); e = np.minimum(yy, h - 1 - yy); put("wind", .15 + .75 * s + .1 * np.sin(yy / h * math.pi), (0x173A9C, 0x2352C4, 0x3570E2, 0x5C96F4, 0x9CC4FF), .30 + .70 * fbm(w, h, 34, 4, 14)); dot("wind", e < 2 + (s > .62), 0xFFFFFF); dot("wind", e == 3 + (s > .62), 0x0F2B80, .8)
    # a wave of sound: five strings of gold on blue cloth
    w, h = size("gale"); xx, yy = g("gale"); s = fbm(w, h, 40, 3, 43); e = np.minimum(yy, h - 1 - yy); put("gale", .25 + .85 * s, (0x9DB8F0, 0xC6D7FA, 0xE6EEFE, 0xFFFFFF, 0xFFFFFF), .30 + .70 * fbm(w, h, 34, 4, 44)); dot("gale", e < 2 + (s > .6), 0x2352C4); dot("gale", e == 6 + (s > .55), 0x7FA2EC, .8)
    w, h = size("wave"); xx, yy = g("wave"); put("wave", .2 + .7 * fbm(w, h, 32, 6, 15), (0x1B3FA6, 0x2A5ACF, 0x4A82F0, 0x86B2FF), .35 + .65 * fbm(w, h, 24, 5, 16)); dot("wave", yy % 4 == 1, 0xFFD25E); dot("wave", yy % 4 == 2, 0x9A6414, .7); dot("wave", yy < 1, 0xFFFFFF)
    # water: deep blue with a bright window; hide of the weather serpent; its belly of rain
    w, h = size("water"); xx, yy = g("water"); put("water", .75 - .6 * yy / h + .3 * fbm(w, h, 12, 9, 17), (0x123A9A, 0x1E58C8, 0x3480EA, 0x66ACFA, 0xA8D6FF), burn("water", 7, 7, 17, .5)); dot("water", ((xx - 9) / 4.) ** 2 + ((yy - 8) / 5.) ** 2 < 1, 0xEAF7FF); dot("water", ((xx - 14) / 1.6) ** 2 + ((yy - 15) / 1.6) ** 2 < 1, 0xEAF7FF)
    w, h = size("hide"); xx, yy = g("hide"); o = (yy // 8 % 2) * 8; cx, cy = (xx + o) % 16 - 7.5, yy % 8; r = np.hypot(cx, cy * 1.1); put("hide", np.clip(.95 - r / 10 + .25 * (fbm(w, h, 12, 10, 18) - .5), 0, 1), (0x46578C, 0x6075AE, 0x8296CA, 0xA8B8E2, 0xD4DDF4), burn("hide", 10, 8, 18, .62)); dot("hide", (r > 7) & (r < 8.3), 0x33437C, .8)
    w, h = size("belly"); xx, yy = g("belly"); put("belly", .9 - .8 * (yy % 6) / 6 + .2 * (fbm(w, h, 14, 4, 19) - .5), (0x5C6EA6, 0x93A5D2, 0xC2CFEC, 0xE6ECFA), burn("belly", 10, 6, 19, .62))
    w, h = size("wisp"); xx, yy = g("wisp"); s = fbm(w, h, 34, 3.2, 20); put("wisp", .1 + .95 * s, (0x8D9FCC, 0xB9C6E6, 0xDDE5F6, 0xF6F8FE, 0xFFFFFF), .4 + .6 * fbm(w, h, 26, 4, 21))
    # painted clay: three running horses between a meander and a row of breaking waves
    w, h = size("jar"); put("jar", .2 + .7 * fbm(w, h, 14, 10, 22), (0xA8481E, 0xC25E2A, 0xD87A3C, 0xE99A58), burn("jar", 7, 7, 22)); xx, yy = g("jar"); INK = 0x1B1014
    dot("jar", (yy < 2) | (yy == 9) | (yy == 28) | (yy == 39), INK); m = (xx % 8, yy - 3); dot("jar", (yy >= 3) & (yy < 8) & ((m[1] == 0) | ((m[0] == 0)) | ((m[1] == 4) & (m[0] < 6)) | ((m[0] == 5) & (m[1] >= 2)) | ((m[1] == 2) & (m[0] >= 2) & (m[0] <= 5))), INK)
    def horse(d, s, ox, up): q = lambda *p: [(s * (ox + a), s * (10.5 + b)) for a, b in p]; d.polygon(q((7, 6), (10, 5), (17, 5.4), (20, 2.6), (22.4, .6), (24, 1), (27, 4), (26, 5.2), (23.6, 4.4), (21.8, 8), (20.5, 10.4), (13, 10), (8, 10.6), (6.4, 9)), fill=255); [d.line(q(*l), fill=255, width=int(1.5 * s), joint="curve") for l in (((20, 9.6), (24.5, 11 - up), (26.6, 14 - up)), ((19, 9.6), (22, 13), (25, 14.6)), ((8, 9.6), (5.6, 13), (2, 14 + .4 * up)), ((9.4, 9.8), (8.4, 13.6), (4.8, 15.8)), ((7.4, 6.4), (4, 5), (1, 7.2)))]
    dot("jar", drawn(w, h, lambda d, s: [horse(d, s, 2 + 32 * i, i % 2) for i in range(3)], 8, .4), INK); dot("jar", drawn(w, h, lambda d, s: [(spiral(d, s, 6 + 12 * i, 34, 3.6, 1.15, 1.2, 1.4), d.line([(s * (2 + 12 * i), s * 38), (s * (13 + 12 * i), s * 38)], fill=255, width=int(1.6 * s))) for i in range(8)], 8, .4), 0x1D3F9E)
    w, h = size("clay"); put("clay", .1 + .8 * fbm(w, h, 9, 6, 23), (0x8E3A18, 0xAE4E22, 0xC8662E, 0xDE8848), burn("clay", 5, 5, 23)); put("wax", .1 + .9 * fbm(16, 16, 7, 7, 24), (0x7E1220, 0xA81E2C, 0xD03A40, 0xEE7468))
    # wool: rows of rolled locks; horn with its ridges
    w, h = size("fleece"); xx, yy = g("fleece"); q = np.zeros((h, w)); 
    for j in range(-1, 9):
        for i in range(-1, 9): cx, cy = 8 * i + 4 * (j % 2) + 4, 7.2 * j + 4; dx, dy = (xx - cx), (yy - cy) * 1.1; r = np.hypot(dx, dy); a = np.arctan2(dy, dx); c = np.where(r < 5.0, .72 + .16 * np.sin(r * 2.5 - a) - .22 * dy / 5 - .10 * (r > 4.2), 0); q = np.where(r < 5.0, c, q)
    put("fleece", np.clip(q, 0, 1), (0xB8700E, 0xDB9716, 0xF6B41E, 0xFFC830, 0xFFDA5C, 0xFFF0B0), burn("fleece", 9, 9, 25, .6))
    w, h = size("horn"); xx, yy = g("horn"); put("horn", .85 - .6 * (yy % 6 >= 4) - .22 * (yy % 6 == 0) + .3 * (fbm(w, h, 14, 5, 26) - .5), (0x5C3E22, 0x94703F, 0xCBA772, 0xEBD2A4, 0xFFF0D0), burn("horn", 6, 6, 26))
    # the windmill: whitewash with bricks looking through, thatch, door, cloth, pole
    w, h = size("wash"); xx, yy = g("wash"); put("wash", .3 + .7 * fbm(w, h, 20, 16, 27), (0xC9C6C0, 0xDEDCD6, 0xEEEDE8, 0xFBFAF6, 0xFFFFFF), burn("wash", 8, 8, 27)); b = fbm(w, h, 18, 14, 28) > .74; br = b & (yy % 5 != 4) & ((xx + (yy // 5 % 2) * 5) % 10 != 9); dot("wash", b, 0xB9A894); dot("wash", br, 0xB4694A); dot("wash", yy > 58, 0x9FA79A, .45)
    w, h = size("thatch"); xx, yy = g("thatch"); put("thatch", .2 + .7 * fbm(w, h, 2.2, 14, 29) - .3 * (yy % 11 == 10), (0x5C3D16, 0x8A6324, 0xB98F3C, 0xDCB860, 0xF2DA92), burn("thatch", 3, 9, 29))
    w, h = size("sail"); xx, yy = g("sail"); put("sail", .45 + .55 * fbm(w, h, 16, 10, 30) - .3 * (yy % 13 == 12), (0xC9BD9E, 0xE2D8BE, 0xF3ECDA, 0xFFFDF4), burn("sail", 8, 8, 30)); dot("sail", (xx > 28) & (xx < 34), 0x2A55C8)
    w, h = size("door"); xx, yy = g("door"); put("door", .5 + .35 * fbm(w, h, 3, 18, 31) - .4 * (xx % 7 == 6), (0x122A78, 0x1D44A8, 0x2C62D2, 0x5890F0)); dot("door", ((yy // 1 == 8) | (yy == 9) | (yy == 29) | (yy == 30)) & (xx < 18), 0x20222E); dot("door", np.hypot(xx - 23, yy - 20) < 2.2, 0xF0C250); dot("door", (xx < 1) | (xx > 26) | (yy < 1), 0xE9E4DA)
    w, h = size("pole"); xx, yy = g("pole"); put("pole", .25 + .65 * fbm(w, h, 3, 20, 32), (0x38220F, 0x5E3C1C, 0x865A2C, 0xAC8046), burn("pole", 3, 8, 32)); w, h = size("blue"); put("blue", .2 + .7 * fbm(w, h, 5, 12, 33), (0x14297A, 0x1F41AA, 0x3160D6, 0x5C8CF2), burn("blue", 5, 8, 33)); w, h = size("band"); xx, yy = g("band"); put("band", .75 + .2 * fbm(w, h, 8, 6, 34), AU); dot("band", drawn(w, h, lambda d, s: [spiral(d, s, 8 + 16 * i, 8, 5.6, 1.3, 2.4, 1.7) for i in range(4)] + [d.line([(0, s * k), (w * s, s * k)], fill=255, width=s) for k in (.6, 15.4)], 8, .4), 0x1B3FA6)
    # the sun on the crossbar has a face, and it looks pleased
    w, h = size("sun"); xx, yy = g("sun"); r = np.hypot(xx - 21.5, yy - 21.5); a = np.arctan2(yy - 21.5, xx - 21.5); put("sun", np.where(r < 14, .95 - .028 * r - .16 * (yy - 21.5) / 14, .52 + .33 * np.sin(a * 12)), AU, burn("sun", 9, 9, 35))
    def face(d, s): e = lambda x, y, u, v: d.ellipse([s * (x - u), s * (y - v), s * (x + u), s * (y + v)], fill=255); d.ellipse([s * 7.5, s * 7.5, s * 35.5, s * 35.5], outline=255, width=int(1.3 * s)); [(d.arc([s * (x - 3.6), s * 13.6, s * (x + 3.6), s * 20], 200, 340, fill=255, width=int(1.4 * s)), e(x, 19.4, 2.1, 1.5)) for x in (16, 27)]; d.line([(s * 21.5, s * 18), (s * 20.3, s * 24.4), (s * 23, s * 24.8)], fill=255, width=int(1.2 * s)); d.arc([s * 14.5, s * 19.5, s * 28.5, s * 30.5], 25, 155, fill=255, width=int(1.7 * s))
    dot("sun", drawn(w, h, face, 8, .4), 0x6A3A10)
    o = P.copy(); o[..., 3] = .22 + .78 * o[..., 3]; k = .35 + .65 * o[..., 3:]; o[..., :3] /= k; o[..., :3] *= np.minimum(1, 255 / np.maximum(1, o[..., :3].max(-1, keepdims=True))); o[..., 3] *= 255; Image.fromarray(np.round(o).astype(np.uint8), "RGBA").save(os.path.join(folder, "magic_kit_archon.png"))      # the game darkens what is low: painted against it
def sign(folder):
    """four wind faces that blow on a compass star, a spiral of cloud whose middle stays empty, old letters of the weather between two rails"""
    S = 1024; C = S / 2; im = Image.new("L", (S, S)); d = ImageDraw.Draw(im); P = lambda a, r: (C + math.cos(a) * r * C, C + math.sin(a) * r * C); L = lambda p, w=5: d.line(p, fill=255, width=w, joint="curve"); circ = lambda r, w: d.ellipse([C - r * C, C - r * C, C + r * C, C + r * C], outline=255, width=w); R = np.random.RandomState(4)
    circ(.985, 9); circ(.945, 4); circ(.815, 4); circ(.79, 8); circ(.60, 5)
    for i in range(64): a = math.tau * i / 64; L([P(a, .945), P(a, .92 if i % 4 else .885)], 5 if i % 4 == 0 else 3)
    for i in range(40):                                                          # letters: each a stem with one or two strokes blown to the side
        a = math.tau * (i + .5) / 40; q = lambda u, v: P(a + u * .055 / 1.0, .835 + v * .062); k = R.randint(6)
        L([q(-.3, 0), q(-.3, 1)], 5); L([[q(-.3, 1), q(.5, .75)], [q(-.3, .5), q(.5, 1)], [q(-.3, 0), q(.5, .35), q(.4, .8)], [q(-.3, .9), q(.2, .6), q(-.3, .3)], [q(.45, 0), q(.45, 1), q(-.3, .5)], [q(-.3, .7), q(.5, .1)]][k], 5)
    for i in range(4):                                                           # the four winds: a round face in a wreath of cloud that blows along the ring (its brow looks outward)
        b = math.pi / 2 * i + math.pi / 4; cx, cy = P(b, .695); s_ = .118 * C; U, V_ = (-math.sin(b), math.cos(b)), (math.cos(b), math.sin(b)); f = lambda x, y: (cx + (U[0] * x + V_[0] * y) * s_, cy + (U[1] * x + V_[1] * y) * s_); dot = lambda x, y, r, c, w=0: (lambda p: d.ellipse([p[0] - r * s_, p[1] - r * s_, p[0] + r * s_, p[1] + r * s_], **(dict(outline=c, width=w) if w else dict(fill=c))))(f(x, y)); D_ = lambda p, w: d.line([f(*q) for q in p], fill=0, width=w, joint="curve")
        for k in range(3): L([P(b + .22 + .075 * j, .695 + (k - 1) * (.035 + .004 * j) + .012 * math.sin(j * .9 + k)) for j in range(11 - 2 * abs(k - 1))], 11 - 3 * abs(k - 1))
        for k in range(2): e = P(b + (.95, .82)[k] - .02, (.70, .745)[k]); d.arc([e[0] - 17, e[1] - 17, e[0] + 17, e[1] + 17], 0, 300, fill=255, width=6)
        for k in range(9): g = math.tau * k / 9; dot(math.cos(g) * .92, math.sin(g) * .92, .36, 255)
        dot(0, 0, 1.0, 0); dot(0, 0, .90, 255); [D_([(x - .30 * z, .42 + .02), (x, .56), (x + .28 * z, .38)], 9) for x, z in ((-.36, 1), (.36, -1))]; [dot(x, .20, .11, 0) for x in (-.34, .34)]; D_([(0, .22), (.07, -.10), (-.08, -.12)], 6); [dot(x, -.26, .22, 0, 6) for x in (-.55, .55)]; dot(0, -.47, .17, 0)
    for i in range(8):                                                           # the star of the compass, half of every point filled
        a = math.tau * i / 8; r = .585 if i % 2 == 0 else .44; w = .20 if i % 2 == 0 else .13; t, l, m, n = P(a, r), P(a - w * 1.7, .24), P(a + w * 1.7, .24), P(a, .21); d.polygon([t, l, n], fill=255); L([t, m, n, t], 5)
    d.ellipse([C - .27 * C] * 2 + [C + .27 * C] * 2, fill=0); d.ellipse([C - .27 * C] * 2 + [C + .27 * C] * 2, outline=255, width=6)
    for k in range(3): L([P(k * math.tau / 3 + j * .16, .255 - .0065 * j) for j in range(22)], 9 - 2 * k)
    a = np.array(im.resize((256, 256), Image.BOX)).astype(float); soft = np.array(im.filter(ImageFilter.GaussianBlur(7)).resize((256, 256), Image.BOX)).astype(float); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.clip(np.maximum(a * 1.15, soft * .55), 0, 255); Image.fromarray(o, "RGBA").save(os.path.join(folder, "magic_sign_archon.png"))
if __name__ == "__main__": kit(sys.argv[1]); sign(sys.argv[1])
