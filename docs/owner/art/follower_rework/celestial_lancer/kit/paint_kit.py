"""Paints the two pictures of the Celestial Lancer's attacks: the sheet of their solid things (magic_kit_lancer.png, 256 x 256, pixel art; its alpha is a height map, 0 = cut out) and their casting sigil (magic_sign_lancer.png, white on clear;
in its four corners, outside the circle: satin, a star, sugar dust, a soft bead).      python3 -B paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"crys": (0, 0, 64, 64), "gold": (64, 0, 64, 32), "trim": (64, 32, 64, 16), "scal": (64, 48, 64, 16), "stripe": (128, 0, 64, 64), "velvet": (192, 0, 64, 32), "blue": (192, 32, 64, 32),
      "mirror": (0, 64, 64, 64), "rose": (64, 64, 32, 32), "white": (96, 64, 32, 32), "wax": (64, 96, 32, 32), "paper": (96, 96, 32, 32), "feather": (128, 64, 64, 64), "down": (128, 68, 64, 48), "pleat": (192, 64, 32, 32), "bpleat": (224, 64, 32, 32), "sugar": (192, 96, 32, 32), "brass": (224, 96, 32, 32),
      "flame": (0, 128, 16, 32), "lamp": (16, 128, 16, 16), "plain": (16, 144, 16, 16), "hole": (32, 128, 16, 16), "sapph": (48, 128, 16, 16), "eye": (32, 144, 16, 16), "beak": (48, 144, 16, 16), "pennr": (64, 128, 48, 32), "pennb": (112, 128, 48, 32), "planks": (160, 128, 64, 32), "tassel": (224, 128, 16, 32), "rope": (240, 128, 16, 32),
      "horse": (0, 160, 32, 32), "saddle": (32, 160, 32, 32), "mane": (64, 160, 32, 32), "plate": (96, 160, 48, 48), "lacq": (144, 160, 48, 32), "bag": (192, 160, 64, 64), "glass": (0, 192, 32, 32), "note": (32, 192, 32, 32), "drum": (144, 192, 48, 32), "notes": (0, 224, 128, 32), "ribr": (64, 192, 32, 16), "ribb": (64, 208, 32, 16)}
ROSE = (0x6E1C3E, 0xA6305C, 0xD94F80, 0xF27BA4, 0xFFA9C6, 0xFFD9E6); WHITE = (0xA895BC, 0xC9BBD6, 0xE6DCEB, 0xF6F0F6, 0xFFFFFF); BLUE = (0x10153F, 0x1B2566, 0x2A3B9C, 0x3F5AC8, 0x6C8CF0, 0xB4C8FF); GOLD = (0x5A300C, 0x91581A, 0xC98A2A, 0xEDB745, 0xFDDC78, 0xFFF6CC); BRASS = (0x3E220C, 0x6E4214, 0x9E6A20, 0xC8923A, 0xE8BC62, 0xFFEBB0)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def high(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, 3]
    def grid(n): _, _, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def blobs(n, size, seed):
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    # cut crystal: long upright facets, each its own tone, a bright ridge between them, slanted glints
    y, x = grid("crys"); k = x // 8; tone = np.array((3.4, 2.2, 3.9, 1.7, 3.1, 2.5, 3.8, 2.0))[k]; n = tone + (blobs("crys", 16, 3) - .5) * .9 - .5 * (y / 63) + .9 * ((y + 2 * x + 9 * k) % 37 < 3); n[x % 8 == 0] = 5; n[x % 8 == 7] -= 1.2; put("crys", n, (0xB79BD6, 0xDDB4DE, 0xFFC6DE, 0xFFE3EE, 0xF6F2FF, 0xFFFFFF))
    y, x = grid("gold"); put("gold", np.array([4, 5, 5, 4, 4, 3, 3, 3, 3, 2, 3, 2, 2, 2, 1, 2] * 2)[y] + (blobs("gold", 8, 21) - .5) * 1.1, GOLD)
    y, x = grid("trim"); n = np.array([5, 4, 2, 1, 1, 2, 2, 2, 2, 2, 2, 1, 1, 3, 4, 1])[y].astype(float); put("trim", n, GOLD); w = view("trim"); d = np.hypot(x % 16 - 7.5, y - 7.5); w[d < 5] = H(GOLD[4]); w[d < 3.8] = H(ROSE[2]); w[d < 2.4] = H(ROSE[4]); f = (x // 16 % 2 == 1) & (d < 3.8); w[f] = H(BLUE[3]); w[f & (d < 2.4)] = H(BLUE[5])
    y, x = grid("scal"); put("scal", np.array([5, 4, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3])[y], ROSE); w = view("scal"); d = np.hypot(x % 16 - 7.5, y - 6); w[y < 3] = H(GOLD[4]); w[y == 3] = H(GOLD[1]); w[(d > 6.4) & (y > 5)] = H(GOLD[4]); w[(d < 2.6)] = H(GOLD[5]); f = x // 16 % 2 == 1; w[f & (d < 6.4) & (d >= 2.6) & (y > 3)] = H(BLUE[3]); high("scal")[(d > 8.4) & (y > 6)] = 0
    y, x = grid("stripe"); s = x // 16 % 2; n = np.where(s == 0, 2.7, 3.2) + (blobs("stripe", 16, 5) - .5) * .9 - .9 * (y / 63); put("stripe", n, ROSE); w = view("stripe"); m = np.array([H(c) for c in WHITE])[np.clip(np.round(3.5 - 1.2 * y / 63 + (blobs("stripe", 16, 6) - .5)).astype(int), 0, 4)]; w[s == 1] = m[s == 1]; w[x % 16 == 0] = H(GOLD[3]); w[x % 16 == 15] = (w[x % 16 == 15] * .82).astype(int)
    y, x = grid("velvet"); put("velvet", 2.0 + (blobs("velvet", 12, 9) - .5) * 1.4 - .3 * ((x + y) % 2), BLUE)
    y, x = grid("blue"); n = 2.4 + (blobs("blue", 12, 11) - .5) * 1.2; put("blue", n, BLUE); w = view("blue"); v = np.abs(y - 15.5 - 7 * np.sin(x / 64 * math.tau * 2)) < 1; w[v] = H(GOLD[4]); d = np.hypot(x % 32 - 7.5, y - 24); w[d < 2.4] = H(GOLD[4]); w[(y < 2) | (y > 29)] = H(GOLD[3])
    y, x = grid("mirror"); n = 2.2 + 1.8 * (y / 63) + (blobs("mirror", 32, 13) - .5) * 1.0; b = (x + y) % 64; n[(b > 20) & (b < 32)] += 1.3; n[(b > 36) & (b < 40)] += 1.3; put("mirror", n, (0x5A78C2, 0x7C9CE0, 0xA4C2F4, 0xC9DEFC, 0xE8F2FF, 0xFFFFFF))
    y, x = grid("rose"); put("rose", 3.0 + (blobs("rose", 12, 15) - .5) * 1.0 + 1.3 * (y < 3) - .8 * (y > 27), ROSE)
    y, x = grid("white"); put("white", 3.3 + (blobs("white", 12, 17) - .5) * 1.2 - .7 * (y > 26), WHITE)
    y, x = grid("wax"); n = 3.2 - 1.2 * (y / 31) + (blobs("wax", 8, 19) - .5) * .8; dr = np.array([9, 5, 13, 7, 4, 11, 6, 15])[x // 4]; n[(y < dr) & (x % 4 < 3)] += 1.1; put("wax", n, ROSE)
    y, x = grid("paper"); n = 3.5 + (blobs("paper", 8, 23) - .5) * .8 - .9 * (np.abs((x + y) % 16 - 8) < 1) - .6 * (y > 28); put("paper", n, (0xB48E86, 0xDDB9A6, 0xF3DCC6, 0xFFF1DE, 0xFFFCF2))
    # feathers of milky crystal: they hang down, tip at the bottom; eight in a row, rose at the root, blue at the tip
    y, x = grid("feather"); u = x % 8 - 3.5; row = y // 21; yy = y % 21.34; tip = np.sqrt(np.clip(1 - (np.abs(u) / 4.2) ** 2, 0, 1)); n = 3.2 - .8 * (np.abs(u) > 2.6) + .8 * (np.abs(u) < 1) - 1.4 * (yy > 21.3 - 5 * (1 - tip) - 1.6); put("feather", n, (0x8C9BE0, 0xC3C4F2, 0xF1D6EC, 0xFFF0F6, 0xFFFFFF)); w = view("feather"); f = (y < 6); w[f] = (w[f] * .5 + H(ROSE[4]) * .5).astype(int); high("feather")[(y > 63 - 7 * (1 - tip) - 1)] = 0
    for nme, ramp in (("pleat", ROSE), ("bpleat", BLUE)):
        y, x = grid(nme); n = np.array([1.2, 2.2, 3.0, 3.6, 4.2, 3.6, 2.8, 1.8])[x % 8] - .5 * (y > 24); put(nme, n, ramp); w = view(nme); w[y < 3] = H(GOLD[4]); w[y == 3] = H(GOLD[2])
    y, x = grid("sugar"); g = np.random.RandomState(27).rand(16, 16); n = 3.0 + (g[y // 2, x // 2] - .5) * 2.6; put("sugar", n, (0xA9A2B8, 0xC9C3D4, 0xE3DEEA, 0xF6F3FA, 0xFFFFFF))
    y, x = grid("brass"); n = 2.8 + (blobs("brass", 8, 29) - .5) * 1.4; n[y % 16 == 0] = 5; n[y % 16 == 1] = .8; n[(y % 16 == 8) & (x % 4 < 2)] = 4.6; put("brass", n, BRASS)
    y, x = grid("flame"); t = y / 31; wd = 6.8 * np.sin(np.clip(t, 0, 1) ** 1.35 * math.pi * .92 + .16) * np.clip(t * 5, 0, 1); d = np.abs(x - 7.5 - 1.1 * np.sin(t * 4 + 1)) / np.maximum(wd, .1); w = view("flame"); w[:] = H(0xFF6A3C); w[d < .78] = H(0xFFB038); w[d < .5] = H(0xFFE98C); w[(d < .3) & (t > .35)] = H(0xFFFFF0); w[(t > .86) & (d < .7)] = H(0x7FA0FF); high("flame")[d > 1] = 0
    y, x = grid("lamp"); d = np.hypot(x - 7.5, y - 7.5); w = view("lamp"); w[:] = H(0xFFC24A); w[d < 6] = H(0xFFE68E); w[d < 3.6] = H(0xFFFFE8); view("plain")[:] = 255; view("hole")[:] = H(0x2A1430)
    y, x = grid("sapph"); w = view("sapph"); put("sapph", 3 - 1.6 * (np.abs(x - 7.5) + np.abs(y - 7.5) > 8) + 1.5 * (np.hypot(x - 5, y - 5) < 2.5), BLUE)
    y, x = grid("eye"); d = np.hypot(x - 7.5, y - 7.5); w = view("eye"); w[:] = H(0xFFFFFF); w[d < 7] = H(0x35204A); w[d < 5.4] = H(0x6B3FA0); w[d < 3] = H(0x1A0E2A); w[np.hypot(x - 10, y - 5) < 2.2] = H(0xFFFFFF)
    y, x = grid("beak"); put("beak", 3.4 - 1.6 * (y / 15) + 1.2 * (y < 3), (0x8A2E18, 0xC94F1E, 0xF2842C, 0xFFB04A, 0xFFD68A))
    # two pennants, the pole on the left, two points on the right, a gold hem and a star
    for nme, ramp in (("pennr", ROSE), ("pennb", BLUE)):
        y, x = grid(nme); cut = 47 - 13 * (1 - np.abs(np.abs(y - 15.5) - 8.5) / 8.5 * 1.0); hem = np.minimum(np.minimum(y, 31 - y), (cut - x) * .8); put(nme, 2.8 + (blobs(nme, 12, 31) - .5) * 1.2, ramp); w = view(nme); w[hem < 4] = H(GOLD[4]); w[(hem >= 3) & (hem < 4)] = H(GOLD[1])
        a = np.arctan2(x - 15, y - 15.5) ; d = np.hypot(x - 15, y - 15.5); r = 4.2 + 3.6 * np.abs(((a / math.tau * 5) % 1) - .5) * 2; w[d < r] = H(GOLD[5]); w[(d < r) & (d > r - 1.2)] = H(GOLD[3]); high(nme)[x > cut] = 0
    y, x = grid("planks"); n = 2.9 + (np.random.RandomState(33).rand(8)[x // 8] - .5) * 1.4 + (blobs("planks", 8, 34) - .5) * .8; n[x % 8 == 0] = .8; put("planks", n, (0x7A4A50, 0xB27C74, 0xDDAF9C, 0xF3D5BE, 0xFFEFDD)); w = view("planks"); w[y < 3] = H(GOLD[4]); w[y == 3] = H(GOLD[1])
    y, x = grid("tassel"); n = np.where(x % 4 < 2, 3.4, 2.2) + (y < 6) * 1.2 - (y == 7) * 2; put("tassel", n, GOLD); high("tassel")[(y > 27) & (x % 4 == 3)] = 0
    y, x = grid("rope"); put("rope", 2.9 + 1.9 * np.sin((x * .5 + y) / 8 * math.tau) - .9 * (np.abs(x - 7.5) > 6), GOLD)
    y, x = grid("horse"); n = 3.4 + (blobs("horse", 8, 35) - .5) * 1.6 - .6 * (y > 27); put("horse", n, WHITE)
    y, x = grid("saddle"); put("saddle", 2.4 + (blobs("saddle", 8, 37) - .5), ROSE); w = view("saddle"); q = (x + y) % 8 == 0; w[q | ((x - y) % 8 == 0)] = H(ROSE[1]); w[((x + y) % 8 == 0) & ((x - y) % 8 == 0)] = H(GOLD[5]); w[(y < 3) | (y > 28)] = H(GOLD[4])
    y, x = grid("mane"); put("mane", np.array([4, 3, 2, 4, 5, 3, 2, 3])[(x + (np.sin(y / 5) * 2).astype(int)) % 8], (0xB87A2C, 0xD9A040, 0xF2C45C, 0xFFE088, 0xFFF0B8, 0xFFFAE0))
    # the round plate: a sun of rose and white with a gold rim
    y, x = grid("plate"); d = np.hypot(x - 23.5, y - 23.5); a = (np.arctan2(y - 23.5, x - 23.5) / math.tau * 12) % 1; put("plate", np.where(a < .5, 2.6, 4.7) + (blobs("plate", 12, 39) - .5) * .7, ROSE); w = view("plate"); w[d > 19] = H(GOLD[3]); w[d > 21.5] = H(GOLD[1]); w[(d > 20) & (d < 21)] = H(GOLD[5]); w[d < 6] = H(GOLD[4]); w[d < 4] = H(BLUE[4])
    y, x = grid("lacq"); put("lacq", 2.5 + (blobs("lacq", 12, 41) - .5) * 1.0, ROSE); w = view("lacq"); e = np.minimum(np.minimum(x, 47 - x), np.minimum(y, 31 - y)); w[e < 2] = H(GOLD[4]); w[e == 2] = H(GOLD[1]); v = np.abs(y - 15.5 - 5 * np.sin(x / 48 * math.tau * 2)) < .8; w[v & (e > 5)] = H(GOLD[4]); d = np.hypot((x % 24) - 11.5, y - 15.5); w[(d < 4) & (e > 2)] = H(WHITE[4]); w[(d < 1.6) & (e > 2)] = H(GOLD[4])
    # the bag of sweets: cream paper with rose stripes, a blue star on it
    y, x = grid("bag"); put("bag", 3.6 + (blobs("bag", 12, 43) - .5) * .9, (0xB48E86, 0xDDB9A6, 0xF3DCC6, 0xFFF1DE, 0xFFFCF2)); w = view("bag"); s = x % 16 < 7; m = np.array([H(c) for c in ROSE])[np.clip(np.round(2.9 + (blobs("bag", 8, 44) - .5) * 1.4).astype(int), 0, 5)]; w[s] = m[s]; a = np.arctan2(x - 32, -(y - 34)); d = np.hypot(x - 32, y - 34); r = 8 + 8 * np.abs((((a / math.tau * 5) + .0) % 1) - .5) * 2; w[d < 19] = H(0xFFFCF2); w[(d < 19) & (d > 17)] = H(GOLD[3]); w[d < r] = H(BLUE[3]); w[d < r - 3] = H(BLUE[4])
    y, x = grid("glass"); e = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)); n = 3.2 + (blobs("glass", 12, 45) - .5) * 1.6 + 1.6 * ((x + y) % 40 < 5); n[e < 2] = 5; put("glass", n, (0x9A90A8, 0xBDB4C8, 0xDCD6E4, 0xF0ECF4, 0xFFFFFF, 0xFFFFFF))
    y, x = grid("note"); put("note", 2.2 + (blobs("note", 8, 47) - .5) * 1.4 + 1.5 * (y < 6), BLUE)
    y, x = grid("drum"); put("drum", np.array([4, 5, 4, 3, 3, 2, 2, 1] * 4)[y] + (blobs("drum", 8, 49) - .5), GOLD); w = view("drum"); g = np.random.RandomState(51)
    for _ in range(26): a, b = g.randint(1, 15) * 2, g.randint(1, 23) * 2; w[a, b] = H(0xFFFFFF); w[a + 1, b:b + 2] = H(GOLD[0]); w[a, b + 1] = H(GOLD[5])
    for nme, ramp in (("ribr", ROSE), ("ribb", BLUE)): y, x = grid(nme); put(nme, np.array([0, 0, 2, 3, 3, 4, 4, 3, 3, 3, 2, 2, 2, 2, 0, 0])[y] + .7 * np.sin(x / 32 * math.tau * 2), ramp); w = view(nme); w[(y < 2) | (y > 13)] = H(GOLD[4])
    # four notes, dark rimmed: rose, blue, gold (two joined), rose (two joined)
    N4 = Image.new("RGBA", (128, 32), (0, 0, 0, 0)); D4 = ImageDraw.Draw(N4); rgb = lambda c: ((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)
    for i, (ramp, two) in enumerate(((ROSE, 0), (BLUE, 0), (GOLD, 1), (ROSE, 1))):
        for g_, c_ in ((2, rgb(ramp[0])), (0, rgb(ramp[3 if ramp is not GOLD else 4]))):
            X4 = 32 * i; heads = ((8, 24), (22, 21)) if two else ((11, 24),)
            for hx, hy in heads: D4.ellipse([X4 + hx - 5 - g_ // 2, hy - 4 - g_ // 2, X4 + hx + 5 + g_ // 2, hy + 4 + g_ // 2], fill=c_); D4.rectangle([X4 + hx + 3 - g_ // 2, hy - 18, X4 + hx + 5 + g_ // 2, hy], fill=c_)
            if two: D4.polygon([(X4 + 11 - g_ // 2, 5 - g_ // 2), (X4 + 27 + g_ // 2, 2 - g_ // 2), (X4 + 27 + g_ // 2, 7 + g_ // 2), (X4 + 11 - g_ // 2, 10 + g_ // 2)], fill=c_)
            else: D4.polygon([(X4 + 14 - g_ // 2, 6 - g_ // 2), (X4 + 24 + g_ // 2, 12), (X4 + 22 + g_ // 2, 19 + g_ // 2), (X4 + 20, 14 + g_ // 2), (X4 + 15, 12 + g_ // 2)], fill=c_)
        for hx, hy in heads: D4.ellipse([X4 + hx - 3, hy - 3, X4 + hx, hy - 1], fill=rgb(ramp[5]))
    P[224:256, 0:128] = np.array(N4)
    Image.fromarray(P, "RGBA").save(os.path.join(OUT, "magic_kit_lancer.png"), optimize=True)

    # ------------------------------------------------------------------ the sigil: a double ring with a beaded rim, a script of small signs from the fair, and in the middle a lane that tilts up, a comet with three tails on it, a crown of small stars over it
    N = 1024; C = N / 2; im = Image.new("L", (N, N), 0); D = ImageDraw.Draw(im); at = lambda r, a: (C + r * C * math.sin(a), C - r * C * math.cos(a)); T = math.tau
    def circle(r, w, f=255): D.ellipse([C - r * C, C - r * C, C + r * C, C + r * C], outline=f, width=w)
    def dot(p, r, f=255): D.ellipse([p[0] - r, p[1] - r, p[0] + r, p[1] + r], fill=f)
    def star(p, r, k=5, inner=.42, turn=0., f=255): D.polygon([(p[0] + (r if j % 2 == 0 else r * inner) * math.sin(turn + math.pi * j / k), p[1] - (r if j % 2 == 0 else r * inner) * math.cos(turn + math.pi * j / k)) for j in range(2 * k)], fill=f)
    def line(p, w, f=255): D.line(p, fill=f, width=w, joint="curve"); [dot(q, w / 2 - .5, f) for q in p]
    circle(.985, 9); circle(.945, 5); circle(.835, 8)
    for i in range(48): dot(at(.966, T * i / 48), 5)
    for i in range(24):      # a garland between the rings, a bell or a star under every hook
        a, b = T * i / 24, T * (i + 1) / 24; line([at(.93 - .055 * math.sin(math.pi * j / 10), a + (b - a) * j / 10) for j in range(11)], 5); (star(at(.875, a), 17, 4, .35, a) if i % 2 else dot(at(.88, a), 8))
    circle(.79, 5); circle(.615, 7)
    g = np.random.RandomState(8)
    for i in range(20):      # the script: pennants, horseshoes, hearts, lances, keys: each drawn in its own small frame
        a = T * i / 20; q = lambda u, v: (at(.70 + v, a + u / .70)); k = i % 5
        if k == 0: line([q(-.03, -.055), q(-.03, .06)], 6); D.polygon([q(-.03, .06), q(.055, .03), q(-.03, 0)], fill=255)
        elif k == 1: line([q(.045 * math.cos(b), .045 * math.sin(b)) for b in np.linspace(-.6, math.pi + .6, 14)], 8)
        elif k == 2: D.polygon([q(.052 * math.sin(b) ** 3, .0032 * (13 * math.cos(b) - 5 * math.cos(2 * b) - 2 * math.cos(3 * b) - math.cos(4 * b))) for b in np.linspace(0, T, 26)], fill=255)
        elif k == 3: line([q(0, -.06), q(0, .0)], 5); D.polygon([q(-.022, -.01), q(0, .068), q(.022, -.01)], fill=255); line([q(-.032, -.02), q(.032, -.02)], 5)
        else: star(q(0, 0), 26, 6, .30, a)
    # the lane: two lines that run up to the right and close in the distance, with rungs
    lane = lambda s, f: (C + (-.44 + .80 * f) * C + s * (.17 * (1 - .72 * f)) * C * .45, C + (.36 - .46 * f) * C + s * (.17 * (1 - .72 * f)) * C)
    for s in (1, -1): line([lane(s, f / 12) for f in range(13)], 6)
    for f in (.04, .16, .29, .43, .58, .74): line([lane(-1, f), lane(1, f)], 4)
    # the comet over it: head to the upper right, three tails that swing
    hx, hy = C + .27 * C, C - .16 * C
    for i, (b, l) in enumerate(((-.20, .60), (.0, .74), (.20, .60))):
        pts = [(hx - (l * f) * C * math.cos(.50 + b * .9) + .035 * C * math.sin(f * 7 + i * 1.6) * f, hy + (l * f) * C * math.sin(.50 + b * .9) + .05 * C * math.sin(f * 6 + i * 2) * f - i * .02 * C + .02 * C) for f in np.linspace(.08, 1, 18)]
        for p0, p1, f in zip(pts, pts[1:], np.linspace(1, .12, 17)): D.line([p0, p1], fill=255, width=max(3, int(24 * f)))
    dot((hx, hy), 62, 0); dot((hx, hy), 54); dot((hx, hy), 40, 0); star((hx, hy), 36, 4, .4, .3)
    for i in range(7): a = -.95 + 1.9 * i / 6; star((C + .50 * C * math.sin(a), C - .50 * C * math.cos(a) + .02 * C), 26 if i == 3 else 19 if i % 2 else 15, 5, .42, a)
    f_ = np.array(im.resize((256, 256), Image.LANCZOS), float); soft = np.array(im.filter(ImageFilter.GaussianBlur(9)).resize((256, 256), Image.LANCZOS), float); A = np.clip(f_ + .55 * soft, 0, 255); y, x = np.mgrid[0:256, 0:256]; A[np.hypot(x - 127.5, y - 127.5) > 127.5] = 0
    s = 36; y, x = np.mgrid[0:s, 0:s] / (s - 1.)
    A[:s, :s] = 255 * np.clip((.50 + .26 * np.sin(x * 9 + 1.2 * np.sin(y * math.pi)) + .20 * np.sin(x * 21 + 2 + 1.6 * np.cos(y * math.pi)) + .06 * np.sin(x * 44)) * np.clip(np.minimum(x, 1 - x) * 7, 0, 1) ** .7, 0, 1)      # satin: folds along v, soft at both hems
    u, v = np.abs(x - .5) * 2, np.abs(y - .5) * 2; A[:s, -s:] = 255 * np.clip(np.clip(1.05 - (u ** .55 + v ** .55) * .92, 0, 1) * 2.4 + .9 * np.exp(-((u * u + v * v) * 9)), 0, 1) * (np.maximum(u, v) < .97)      # a star of four rays
    g = np.random.RandomState(3); d = np.hypot(x - .5, y - .5) * 2; lob = sum(np.exp(-(((x - .5 - .27 * math.cos(k * 1.05) * (k > 0)) ** 2 + (y - .5 - .27 * math.sin(k * 1.05) * (k > 0)) ** 2) * 34)) for k in range(7)); A[-s:, :s] = 255 * np.clip(np.clip(lob * 1.0, 0, 1) * (.72 + .36 * g.rand(s, s)) * np.clip((1 - d) * 4, 0, 1), 0, 1)      # sugar dust: a grainy puff
    A[-s:, -s:] = 255 * np.clip((1 - d) * 1.8, 0, 1) ** 1.3 * (d < 1)      # a soft bead
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.clip(A, 0, 255); Image.fromarray(o, "RGBA").save(os.path.join(OUT, "magic_sign_lancer.png"), optimize=True)
