"""Paints the two pictures of the first nine newer attacks of the Veil-Dancer Empress: the sheet of their solid things (magic_kit_veila.png, 256 x 256, pixel art; "silk" runs right across and repeats along u) and, because none of the nine opens with a sigil, a drawing
of light instead of one (magic_sign_veila.png, white on clear: the fine spreading ripples and moon road of a still lake).
  python3 veila_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"silk": (0, 0, 256, 40), "weave": (0, 40, 40, 64), "hole": (40, 40, 40, 64), "glass": (80, 40, 56, 64), "garden": (136, 40, 56, 64), "water": (192, 40, 64, 64),
      "petal": (0, 104, 48, 48), "dark": (48, 104, 48, 48), "nacre": (96, 104, 64, 48), "shell": (160, 104, 64, 48), "leaf": (224, 104, 32, 48),
      "lacquer": (0, 152, 48, 48), "roof": (48, 152, 48, 48), "pot": (96, 152, 64, 48), "feather": (160, 152, 32, 48), "moth": (192, 152, 32, 48), "cane": (224, 152, 32, 48),
      "gold": (0, 200, 48, 32), "silver": (48, 200, 48, 32), "pearl": (96, 200, 32, 32), "red": (128, 200, 32, 32), "stone": (160, 200, 32, 32), "wood": (192, 200, 32, 32), "moon": (224, 200, 32, 32),
      "beam": (0, 232, 64, 24), "ink": (64, 232, 16, 24), "white": (80, 232, 16, 24), "thread": (96, 232, 64, 24), "rosegold": (160, 232, 48, 24), "honey": (208, 232, 48, 24)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, alpha=255): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = alpha
    def dot(n, mask, colour): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(colour)
    def noise(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; i, j = fy.astype(int), fx.astype(int); fy, fx = fy - i, fx - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda b, c: a[(i + b) % a.shape[0], (j + c) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    grid = lambda w, h: np.mgrid[0:h, 0:w][::-1]; burn = lambda w, h, s, seed: (185 + 70 * noise(w, h, s, seed)).astype(np.uint8)
    def pic(n, f):
        """a drawing over a cell, made four times as large and brought down to whole pixels: f(draw, scale) draws in cell pixels"""
        x, y, w, h = AT[n]; im = Image.new("RGBA", (w * 4, h * 4)); f(ImageDraw.Draw(im), 4); s = np.array(im.resize((w, h), Image.BOX)); m = s[..., 3] > 118; c = s[m][:, :3].astype(float) * 255 / np.maximum(1, s[m][:, 3:]); P[y:y + h, x:x + w, :3][m] = np.clip(c, 0, 255)
    AU = (0x4A2410, 0x7E4E16, 0xB07A22, 0xDCA63A, 0xF6D475, 0xFFF3C4); AG = (0x2A2438, 0x4C4660, 0x7E7A98, 0xAEB0C8, 0xD8DAEA, 0xFFFFFF)
    ROSE = (0x5A0E30, 0x8A1C46, 0xB8305E, 0xDC4E7A, 0xF07A9C, 0xFFA8BE, 0xFFD6DE); LAC = (0x0A060C, 0x140C18, 0x201424, 0x34203A, 0x573458, 0x8E5C88)
    # ---- the silk of her sleeves: silver-white in the middle, folds that run along it, deep rose hems with a gold line, small sewn blossoms; it goes on over the sides
    x, y = grid(256, 40); n = 3.7 + 1.0 * np.sin(y * .55 + 1.2 * np.sin(x / 256 * math.tau * 2)) + (noise(256, 40, 16, 3) - .5) * 1.5; put("silk", n, (0x6E5A86, 0x9A86B0, 0xC2B0D0, 0xDECFE2, 0xF2E6F0, 0xFFFAFC), burn(256, 40, 16, 4))
    e = np.minimum(y, 39 - y); dot("silk", e < 8, 0xA8264F); dot("silk", (e < 8) & ((x * 2 + y) % 7 < 2), 0xC94470); dot("silk", (e == 8) | (e == 1), 0xE8B84C); dot("silk", e == 0, 0x6A1034); dot("silk", (e == 4) & (x % 8 < 3), 0xFFC2D2)
    for i in range(16):
        a, b = 8 + 16 * i, 16 + 7 * (i % 2)
        for k in range(5): q = math.tau * k / 5 + i; dot("silk", np.hypot(x - a - 2.4 * math.cos(q), y - b - 2.4 * math.sin(q)) < 1.35, 0xD8547E)
        dot("silk", np.hypot(x - a, y - b) < 1.1, 0xF6D475)
    # ---- woven light: rose and gold cloth with one arrow in it that points down; the same with the arrow gone (a hole with a singed rim)
    def arrow(d, s, c, grow=0.):
        p = lambda *q: [(a * s, b * s) for a, b in q]; g = grow; d.polygon(p((20, 60 + g * 1.6), (9 - g, 45 - g), (16.5 - g, 47), (16.5 - g, 14), (10 - g, 5 - g), (10 - g, 1), (20, 9 - g), (30 + g, 1), (30 + g, 5 - g), (23.5 + g, 14), (23.5 + g, 47), (31 + g, 45 - g)), fill=c)
    for name in ("weave", "hole"):
        x, y = grid(40, 64); n = 2.2 + 1.0 * ((x // 2 + y // 2) % 2) + (noise(40, 64, 8, 9) - .5) * 1.2 + .7 * (y % 8 == 0); put(name, n, (0x5C1236, 0x861E4C, 0xAE3264, 0xCE4E7C, 0xE8789A))
        dot(name, (x < 2) | (x > 37), 0xD8A23A); dot(name, (y < 2) | (y > 61), 0x5C1236); dot(name, ((x - 20) % 32 == 0) & (y % 6 < 3), 0xF6D475)
        for a, b in ((5, 32), (35, 32), (5, 20), (35, 20)): dot(name, np.abs(x - a) + np.abs(y - b) < 3, 0xF6D475)
    pic("weave", lambda d, s: (arrow(d, s, (92, 18, 54, 255), 3), arrow(d, s, (246, 206, 104, 255), 1), arrow(d, s, (255, 250, 224, 255), -.8)))
    pic("hole", lambda d, s: arrow(d, s, (255, 214, 120, 255), 2.4)); im = Image.new("L", (160, 256)); arrow(ImageDraw.Draw(im), 4, 255, .8); X, Y, w, h = AT["hole"]; P[Y:Y + h, X:X + w, 3][np.array(im.resize((40, 64), Image.BOX)) > 110] = 0
    # ---- mirror glass: deep plum at the foot, silver-rose above, three long slanting reflections, a faint moon
    x, y = grid(56, 64); n = 4.7 - y / 64 * 4.2 + (noise(56, 64, 16, 13) - .5) * 1.0; s = x + y * .55; n += 1.6 * ((s % 46) < 7) + 1.2 * (((s - 11) % 46) < 2); put("glass", n, (0x2C1C4A, 0x463070, 0x6C4E96, 0x9A7CBC, 0xC6ACD8, 0xEBD8EE, 0xFFFFFF)); r = np.hypot(x - 38, y - 15); dot("glass", r < 7, 0xFFF6E4); dot("glass", (r < 7) & (np.hypot(x - 35, y - 13) > 7), 0xE8CDE0)
    # ---- its back: black lacquer with a garden in gold: moon, bent pine, bridge, crane, waves
    x, y = grid(56, 64); put("garden", 1.2 + (noise(56, 64, 16, 15) - .5) * 1.6 + 1.2 * (((x + y * .7) % 40) < 3), LAC)
    def garden(d, s):
        G, B, L = (222, 168, 58, 255), (250, 222, 130, 255), (150, 98, 30, 255); p = lambda *q: [(a * s, b * s) for a, b in q]; d.ellipse(p((30, 6), (49, 25)), fill=B); d.ellipse(p((27, 8), (32, 13)), fill=(20, 12, 24, 255)); d.line(p((6, 50), (12, 38), (10, 28), (18, 20), (28, 17)), fill=G, width=11, joint="curve"); d.line(p((11, 33), (22, 31)), fill=G, width=7)
        for a, b, r in ((20, 17, 7), (29, 15, 5), (9, 24, 6), (23, 29, 6)): d.ellipse(p((a - r, b - r * .5), (a + r, b + r * .5)), fill=G); d.ellipse(p((a - r * .7, b - r * .5), (a + r * .4, b)), fill=B)
        d.arc(p((22, 40), (52, 60)), 180, 360, fill=G, width=12); [d.line(p((a, 41 + abs(a - 37) * .35), (a, 47 + abs(a - 37) * .2)), fill=L, width=5) for a in range(25, 51, 5)]
        for j in range(3): [d.arc(p((a, 51 + j * 4), (a + 8, 57 + j * 4)), 180, 360, fill=(G, L, G)[j], width=5) for a in range(-4 + j * 3, 56, 8)]
        d.polygon(p((38, 33), (44, 30), (50, 26), (46, 32), (51, 33), (44, 35)), fill=B)
    pic("garden", garden); dot("garden", (x < 2) | (x > 53) | (y < 2) | (y > 61), 0xD8A23A)
    # ---- still water: dark plum-blue, long level lights, one moon road
    x, y = grid(64, 64); n = 1.7 + (noise(64, 64, 32, 17) - .5) * 2.0 + 1.5 * (np.abs(((y + 2.2 * np.sin(x / 64 * math.tau) + 5 * noise(64, 64, 16, 18)) % 13) - 6) < .7); put("water", n, (0x1C1E48, 0x29306A, 0x3A4A8C, 0x5670AE, 0x8AA4D2, 0xCFDDF2), burn(64, 64, 16, 19))
    # ---- petals: v 0 the outer rim (lightest, rolled), v 1 the foot; fine veins that spread. One rose-pink, one dark red like wine
    for name, ramp, seed in (("petal", (0x8A1C46, 0xB02C58, 0xD0446E, 0xE8658A, 0xF88EA8, 0xFFB9C8, 0xFFE2E6), 21), ("dark", (0x2A0410, 0x46081C, 0x6A0E28, 0x901A36, 0xB62C48, 0xD84C60, 0xF07A84), 23)):
        x, y = grid(48, 48); a = (x - 23.5) / (6 + (48 - y) * .55); n = 4.6 - y / 48 * 3.8 + (noise(48, 48, 12, seed) - .5) * 1.6 - .8 * (np.abs(np.sin(a * 7)) < .16) - np.abs(a) * .5; n[y < 5] += 1.5; put(name, n, ramp, burn(48, 48, 12, seed + 1)); dot(name, (y < 3) | (x < 2) | (x > 45), ramp[0]); dot(name, (y == 0) & (name == "petal"), 0x5A0E30)
    # ---- mother-of-pearl: bands that run like the growth of a shell, rose, lilac, a little sea green; and its outside: plum ridges, frilled, pale at every growth line
    x, y = grid(64, 48); n = (np.hypot(x - 32, y - 70) / 5.2 + noise(64, 48, 16, 31) * 2.4) % 6; put("nacre", n, (0xF6D8E4, 0xE9A9C6, 0xC99AD6, 0xA9A6E2, 0xA8D2DC, 0xFFF4EE)); dot("nacre", noise(64, 48, 8, 33) > .82, 0xFFFFFF)
    x, y = grid(64, 48); d = np.hypot(x - 32, y - 62) + 2.6 * np.sin(np.arctan2(y - 62, x - 32) * 22); n = 2.6 + (noise(64, 48, 12, 35) - .5) * 2 + 1.1 * np.sin(np.arctan2(y - 62, x - 32) * 22); n[(d % 9) < 1.6] += 1.8; n[(d % 9) > 7.6] -= 1.4; put("shell", n, (0x2C1530, 0x4A2648, 0x6E3E64, 0x966084, 0xC290A8, 0xECC8D4))
    x, y = grid(32, 48); n = 2.4 + (noise(32, 48, 8, 41) - .5) * 1.4 + .9 * (np.abs(((y - np.abs(x - 15.5) * .8) % 8) - 4) < .8); put("leaf", n, (0x10281C, 0x1C4028, 0x2C5C34, 0x44803E, 0x6EA850), burn(32, 48, 8, 42)); dot("leaf", np.abs(x - 15.5) < 1, 0xC8B45A)
    # ---- black lacquer with depth; roof tiles in glazed plum; porcelain with a rose vine; swan feathers; a moth's wing; the green cane
    x, y = grid(48, 48); n = 1.4 + (noise(48, 48, 16, 51) - .5) * 1.6 + 1.7 * (((x + y * .5) % 31) < 2) + .7 * (((x + y * .5 + 5) % 31) < 1); put("lacquer", n, LAC); dot("lacquer", (y < 2) | (y > 45), 0xD8A23A)
    x, y = grid(48, 48); u = x % 8; v = (y + 4 * ((x // 8) % 2)) % 8; n = 2.2 + 1.5 * np.sin(u / 8 * math.pi) - 1.9 * (v > 6) + 1.1 * (v < 2) + (noise(48, 48, 8, 53) - .5); put("roof", n, (0x1C0E2C, 0x32194A, 0x4C2A68, 0x6E4488, 0x9A6CB0, 0xCDA6DC))
    x, y = grid(64, 48); put("pot", 3.2 + (noise(64, 48, 16, 55) - .5) * 1.2 + 1.2 * np.cos(x / 64 * math.tau), (0x141A4C, 0x1E2A6C, 0x2C3E8E, 0x4460B0, 0x6C8CD0)); pots = lambda d, s: ([d.line([((i - 1) * s, (26 + 7 * math.sin((i - 1) / 64 * math.tau * 2)) * s), (i * s, (26 + 7 * math.sin(i / 64 * math.tau * 2)) * s)], fill=(246, 214, 118, 255), width=6) for i in range(65)],
        [d.ellipse([(a - r) * s, (b - r) * s, (a + r) * s, (b + r) * s], fill=c) for a, b in ((8, 24), (24, 30), (40, 22), (56, 30)) for r, c in ((7, (250, 236, 240, 255)), (5, (224, 92, 130, 255)), (2, (255, 214, 224, 255)))]); pic("pot", pots); dot("pot", (y < 4) | (y > 44), 0xDCA63A); dot("pot", (y == 1) | (y == 46), 0xFFF3C4); dot("pot", ((y == 6) | (y == 42)) & (x % 4 < 2), 0xFFF3C4)
    x, y = grid(32, 48); n = 1.6 + (noise(32, 48, 8, 57) - .5) * 1.3 + 1.7 * (((y + 3.4 * np.cos((x % 8) / 8 * math.tau)) % 8) < 1.6); put("feather", n, (0x0C0812, 0x181022, 0x281C38, 0x453258, 0x745C8E))
    x, y = grid(32, 48); r = np.hypot(x - 14, y - 22); n = 3.4 + (noise(32, 48, 8, 59) - .5) * 1.8 - (y > 40) * 2 - (x > 27) * 2; put("moth", n, (0x4A3A7A, 0x7466A8, 0xA49AD0, 0xD2CCEC, 0xF2EEFF, 0xFFFFFF)); dot("moth", r < 7, 0x34265E); dot("moth", r < 5, 0xF0A8C4); dot("moth", r < 2.4, 0xFFF3C4)
    x, y = grid(32, 48); n = 2.3 + (noise(32, 48, 8, 61) - .5) * 1.6 + 1.1 * np.sin(x / 32 * math.tau); n[y % 16 < 2] -= 1.5; put("cane", n, (0x18140C, 0x26301A, 0x3A4C24, 0x567034, 0x86984C, 0xC0B870), burn(32, 48, 8, 62))
    for name, ramp, seed in (("gold", AU, 71), ("silver", AG, 73)): x, y = grid(48, 32); n = 3 + (noise(48, 32, 12, seed) - .5) * 2.2; n[y % 11 == 0] -= 1.4; n[y % 11 == 1] += 1.1; put(name, n, ramp)
    x, y = grid(32, 32); r = np.hypot(x - 11, y - 10); n = 5.2 - r / 6.2 + (noise(32, 32, 8, 75) - .5) * .8; put("pearl", n, (0x8A5E88, 0xB886A6, 0xDDB2C4, 0xF2D6DC, 0xFFF0EC, 0xFFFFFF)); dot("pearl", r < 3.2, 0xFFFFFF); dot("pearl", (np.hypot(x - 21, y - 23) < 6) & (np.hypot(x - 20, y - 21) > 5.5), 0xF2A8C0)
    x, y = grid(32, 32); n = 2.6 + (noise(32, 32, 8, 77) - .5) * 1.4 + 1.2 * np.cos(x / 32 * math.tau); put("red", n, (0x4A0A16, 0x74121E, 0x9E1E28, 0xC43636, 0xE8604E)); dot("red", (y < 3) | (y > 28), 0xDCA63A)
    x, y = grid(32, 32); n = 2.4 + (noise(32, 32, 12, 79) - .5) * 3.4; put("stone", n, (0x2E2C3C, 0x474458, 0x66627A, 0x8A869C, 0xB4B0C2)); dot("stone", noise(32, 32, 8, 80) > .83, 0x5C7C44)
    x, y = grid(32, 32); n = 2.2 + (noise(32, 32, 8, 81) - .5) * 1.4 + .8 * np.sin(y * 1.4 + np.sin(x * .3)); put("wood", n, (0x22101C, 0x3A1C2C, 0x56303E, 0x784A50, 0xA27068))
    x, y = grid(32, 32); n = 3.9 + (noise(32, 32, 12, 83) - .5) * 2.6; put("moon", n, (0xB8A8D6, 0xD6C8EA, 0xECE0F4, 0xFCF4FA, 0xFFFFFF))
    # ---- light with a body: v 0 and 1 its dark blue edges, the middle moon-white; ropes; rose gold; honey
    x, y = grid(64, 24); n = 5.6 - np.abs(y - 11.5) / 1.9 + (noise(64, 24, 8, 85) - .5) * 1.4; put("beam", n, (0x1A1E5C, 0x33409A, 0x6078CC, 0x9CB2EC, 0xD8E2FF, 0xFFFFFF)); put("ink", np.zeros((24, 16)), (0x120818,)); put("white", np.zeros((24, 16)), (0xFFFFFF,))
    x, y = grid(64, 24); n = 3.2 + 1.7 * np.sin((x * .9 + y * 1.4) * .7) - np.abs(y - 11.5) * .16; put("thread", n, (0x7A1C40, 0xB03A5E, 0xDC6E8A, 0xF6B0BE, 0xFFE6E0, 0xFFF8E8))
    x, y = grid(48, 24); n = 3 + (noise(48, 24, 8, 87) - .5) * 2.2; n[y % 12 == 1] += 1.2; put("rosegold", n, (0x5C2024, 0x90403C, 0xC06A58, 0xE49A80, 0xF8C8AC, 0xFFEEDC)); x, y = grid(48, 24); n = 4.4 - np.abs(y - 11.5) / 3.4 + (noise(48, 24, 8, 89) - .5) * 1.6; put("honey", n, (0x9A3A1E, 0xCE6A2C, 0xF09C48, 0xFFC978, 0xFFE8B4, 0xFFFBEA))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_veila.png"))
    # ------------------------------------------------------------ the light drawing: ripples of a still lake that lie over each other, broken where the moon road crosses them
    N = 1024; yy, xx = np.mgrid[0:N, 0:N]; X, Y = xx / N * 2 - 1, yy / N * 2 - 1; r = np.hypot(X, Y); a = np.arctan2(Y, X); w = r + .010 * np.sin(a * 5 + 1) + .006 * np.sin(a * 11 + r * 9); o = np.zeros((N, N))
    for c, th, k in ((.94, .010, 1), (.80, .006, .7), (.63, .012, .9), (.47, .006, .7), (.30, .009, .9), (.14, .007, .8)): o = np.maximum(o, k * np.exp(-((w - c) / th) ** 2) * (.55 + .45 * np.sin(a * 3 + c * 17)))
    road = np.exp(-(X / (.10 + .10 * np.abs(Y))) ** 2) * (np.sin(Y * 70 + 4 * np.sin(X * 14)) > .25) * (r < .9) * .9; o = np.maximum(o, road); o = np.clip(np.array(Image.fromarray((np.clip(o, 0, 1) * 255).astype(np.uint8)).resize((256, 256), Image.LANCZOS), float), 0, 255).astype(np.uint8)
    # 512 x 512: the ripples top left; below them two bands that repeat along u: v .50 to .75 a soft veil with fine threads in it (clear at both edges), v .75 to 1 the upright folds of a curtain of light
    q = np.full((512, 512, 4), 255, np.uint8); q[..., 3] = 0; q[:256, :256, 3] = o; yy, xx = np.mgrid[0:128, 0:512]; u, v = xx / 512 * math.tau, (yy + .5) / 64 - 1
    veil = (1 - v ** 2) ** 1.3 * (.62 + .16 * np.sin(u * 2 + v * 3) + .10 * np.sin(u * 5 - v * 7))
    for i in range(7): veil += .55 * np.exp(-((v - (i - 3) * .23 - .10 * np.sin(u * (1 + i % 3) + i * 1.7)) / .022) ** 2) * (.55 + .45 * np.sin(u * (2 + i % 2) + i * 2.3)) * (1 - v ** 2)
    q[256:384, :, 3] = np.clip(veil, 0, 1) * 255; s = u + .06 * v; f = lambda k, p, e: (.5 + .5 * np.sin(s * k + p + .7 * np.sin(s * 2 + p))) ** e; q[384:, :, 3] = np.clip(.64 + .20 * f(5, 0, 1.5) + .12 * f(11, 1.3, 3) + .06 * f(23, 2.1, 5), 0, 1) * 255
    Image.fromarray(q).save(os.path.join(OUT, "magic_sign_veila.png"))
