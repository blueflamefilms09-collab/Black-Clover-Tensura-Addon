"""Paints the two pictures of the Frostweaver's attacks: the sheet (magic_kit_frostweaver.png, 256 x 256, pixel art: four strips that repeat along v, and the skins of the solid things) and their casting sigil (magic_sign_frostweaver.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
# strips as high as the sheet: thread 0-15, gold 16-23, cloth 24-87, lace 88-151 (FrostweaverMoves knows these numbers)
AT = {"ice": (152, 0, 32, 64), "deep": (184, 0, 32, 64), "wood": (216, 0, 40, 32), "carve": (216, 32, 40, 32), "snow": (152, 64, 32, 32), "fir": (184, 64, 32, 32), "roof": (216, 64, 40, 32), "wall": (152, 96, 32, 32), "window": (184, 96, 16, 16), "door": (200, 96, 16, 24),
      "trunk": (216, 96, 16, 16), "gold": (232, 96, 16, 16), "petal": (152, 128, 32, 32), "fern": (184, 128, 32, 64), "core": (152, 160, 16, 16), "dark": (168, 160, 16, 16)}
if __name__ == "__main__":
    OUT = sys.argv[1]; R = np.random.RandomState(5); P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(x, y, idx, ramp, a=255): r = np.array([H(c) for c in ramp]); h, w = idx.shape; P[y:y + h, x:x + w, :3] = r[np.clip(idx, 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = a
    ICE = (0x6A5FC4, 0x8E93E6, 0xB4C8FA, 0xDCEAFF, 0xFFFFFF); DEEP = (0x3E2A92, 0x5B40BE, 0x7D62DC, 0xA78FF4, 0xDCD0FF)
    yy, xx = np.mgrid[0:256, 0:256]
    # a twisted thread: two strands, each lit on top, dark violet along both edges so it stays readable before the sky
    x, y = xx[:, :16], yy[:, :16]; ph = (y + 1.0 * x) % 16; n = np.where(ph < 2, 1, np.where(ph < 7, 4, np.where(ph < 9, 3, np.where(ph < 10, 1, np.where(ph < 14, 3, 2))))); n[:, (0, 1, 14, 15)] = 0; n[:, (2, 13)] = np.minimum(n[:, (2, 13)], 1); put(0, 0, n, ICE)
    x, y = xx[:, :8], yy[:, :8]; ph = (y + x) % 8; n = np.where(ph < 2, 1, np.where(ph < 5, 3, 2)); n[:, (0, 7)] = 0; put(16, 0, n, (0x7A5424, 0xB08038, 0xDDB45C, 0xFFEDB4))
    # the cloth: plain weave, eight pixels a crossing; its alpha is the height, so it frays along the threads when it goes
    x, y = xx[:, :64], yy[:, :64]; cx, cy = x % 8, y % 8; over = (x // 8 + y // 8) % 2 == 0; across = np.where(over, cy, cx); along = np.where(over, cx, cy); n = np.where(across == 0, 0, np.where(across < 3, 3, np.where(across < 5, 4, np.where(across < 7, 3, 1)))); n = n - (along == 0) - (along == 7); n = np.where(over, n, n - 1)
    a = 170 + 85 * np.sin(np.pi * (across + .5) / 8) * np.sin(np.pi * (along + .5) / 8); fr = R.randint(0, 45, (32, 8)).repeat(8, 0).repeat(8, 1); put(24, 0, n, (0x8C88DA, 0xA9B4F2, 0xC8D8FC, 0xE6F0FF, 0xFFFFFF), np.clip(a - fr * .8, 60, 255).astype(np.uint8))
    # the lace: a hexagonal net of threads with a snowflake in every repeat, a firm border on the left, a scalloped hem on the right
    k = 8; L = Image.new("L", (64 * k, 192 * k), 0); d = ImageDraw.Draw(L)
    for row in range(3):
        oy = 64 * row
        for j in range(-1, 10):
            for i in range(9):
                cx_, cy_ = 6 + i * 6 + (j % 2) * 3, oy + j * 7.11; pts = [(k * (cx_ + 3.5 * math.sin(q * math.pi / 3)), k * (cy_ + 4.1 * math.cos(q * math.pi / 3))) for q in range(7)]; d.line(pts, fill=170, width=int(.9 * k))
        c = (30 * k, (oy + 32) * k); d.ellipse((c[0] - 19 * k, c[1] - 19 * k, c[0] + 19 * k, c[1] + 19 * k), fill=0, outline=235, width=int(1.7 * k))
        for q in range(6):
            g = q * math.pi / 3; e = (math.cos(g), math.sin(g)); d.line((c[0], c[1], c[0] + e[0] * 18 * k, c[1] + e[1] * 18 * k), fill=255, width=2 * k)
            for r, l in ((7, 5), (12, 5)):
                for s in (1, -1): h = g + s * 1.0; d.line((c[0] + e[0] * r * k, c[1] + e[1] * r * k, c[0] + (e[0] * r + math.cos(h) * l) * k, c[1] + (e[1] * r + math.sin(h) * l) * k), fill=255, width=int(1.6 * k))
        for s in range(4): q = (oy + 8 + 16 * s) * k; d.pieslice((44 * k, q - 9 * k, 63 * k, q + 9 * k), -90, 90, fill=235); d.ellipse((52 * k, q - 3 * k, 58 * k, q + 3 * k), fill=0)
    d.rectangle((0, 0, 5 * k, 192 * k), fill=255); d.rectangle((50 * k, 0, 53 * k, 192 * k), fill=255)
    l = np.array(L.resize((64, 192), Image.BOX))[64:128].astype(int); l = np.tile(l, (4, 1)); n = np.clip(1 + l // 80 + (np.roll(l, 1, 0) < 60).astype(int), 1, 4); n[(yy[:, :64] % 4 == 0) & (xx[:, :64] < 6)] = 1; put(88, 0, n, ICE, np.where(l > 96, 255, 0).astype(np.uint8))
    def facets(w, h, ramp, seed):
        g = np.random.RandomState(seed); n = np.zeros((h, w), int) + 2
        for i in range(26):
            u, v, q = g.randint(-6, w), g.randint(-6, h), g.randint(6, 22); s = g.choice([-1, 1])
            for t in range(q):
                a_, b = v + t, u + int(t * .5 * s)
                if 0 <= a_ < h: n[a_, max(0, b):max(0, min(w, b + g.randint(1, 4)))] += s
        n += (g.rand(h, w) < .05); return n
    for name, ramp, seed in (("ice", (0x8C8AE4, 0xB0BCF8, 0xD2E2FF, 0xEEF6FF, 0xFFFFFF), 3), ("deep", DEEP, 4)): x, y, w, h = AT[name]; put(x, y, facets(w, h, ramp, seed), ramp)
    def grain(w, h, k=.5, base=2):
        n = np.zeros((h, w), int) + base
        for r in range(h):
            i = 0
            while i < w: l = R.randint(5, 16); n[r, i:i + l] += R.randint(-1, 2) if R.rand() < k else 0; i += l
        return n
    OAK = (0x3A2430, 0x56363C, 0x774C46, 0x986A54, 0xBC8E6C); x, y, w, h = AT["wood"]; n = grain(w, h, .55); n[0] = 4; n[-1] = 0; put(x, y, n, OAK)
    x, y, w, h = AT["carve"]; n = grain(w, h, .3, 1); n[:3] = 3; n[-3:] = 0; n[3] = 0; Q = Image.new("L", (w * 8, h * 8)); d = ImageDraw.Draw(Q); c = (w * 4, h * 4)
    for q in range(6): g = q * math.pi / 3 + math.pi / 6; e = (math.cos(g), math.sin(g)); d.line((*c, c[0] + e[0] * 88, c[1] + e[1] * 88), fill=255, width=13); [d.line((c[0] + e[0] * 50, c[1] + e[1] * 50, c[0] + e[0] * 50 + math.cos(g + s) * 34, c[1] + e[1] * 50 + math.sin(g + s) * 34), fill=255, width=11) for s in (1.1, -1.1)]
    for s in (0, w * 8): d.polygon(((s - 40, c[1]), (s, c[1] - 60), (s + 40, c[1]), (s, c[1] + 60)), fill=255)
    q = np.array(Q.resize((w, h), Image.BOX)) > 110; n[q] = 5; n[np.roll(q, 1, 0) & ~q] = 0; put(x, y, n, (*OAK, 0xF0D088))
    x, y, w, h = AT["snow"]; n = 3 + (R.rand(h, w) < .10) - (R.rand(h, w) < .16) - (R.rand(h, w) < .05); put(x, y, n, (0xA8B4E6, 0xC4D0F4, 0xDCE6FC, 0xF2F7FF, 0xFFFFFF)); x, y, w, h = AT["roof"]; n = 3 + (R.rand(h, w) < .1) - (R.rand(h, w) < .15); n[-5:] = 1; n[-3:, ::5] = 0; put(x, y, n, (0x8C96D0, 0xB4C0EE, 0xDCE6FC, 0xF2F7FF, 0xFFFFFF))
    x, y, w, h = AT["fir"]; g = np.random.RandomState(9); n = g.randint(0, 3, (h, w)); n[:8] = 5 - (g.rand(8, w) < .3); n[8:12] = np.where(g.rand(4, w) < .55, 4, 2); n[-3:] = 0; put(x, y, n, (0x1E3A4A, 0x2B5560, 0x3C7276, 0x5C9490, 0xDCE8FC, 0xFFFFFF))
    x, y, w, h = AT["wall"]; n = grain(w, h, .5, 2); n[::6] = 0; n[1::6] = 3; put(x, y, n, (0x4A2C34, 0x6C423E, 0x8E5C48, 0xB07C58, 0xCC9C70))
    n = np.zeros((16, 16), int) + 3; n[(0, 1, 14, 15), :] = 0; n[:, (0, 1, 14, 15)] = 0; n[7:9] = 0; n[:, 7:9] = 0; n[2:7, 2:7] = 4; n[9:14, 9:14] = 2; put(184, 96, n, (0x5A3838, 0, 0xFFB44C, 0xFFD070, 0xFFF0B8)); n = grain(24, 16, .5, 2).T.copy(); n[:, (0, 15)] = 0; n[0] = 0; n[:, 5] = n[:, 10] = 0; n[12:14, 12] = 5; put(200, 96, n, (0x33283E, 0x463A5C, 0x5E5080, 0x7A6CA6, 0x9A8CC8, 0xF0D088))
    n = grain(16, 16, .7, 1).T.copy(); put(216, 96, n, OAK); n = np.zeros((16, 16), int) + 1 + (R.rand(16, 16) < .2) - (R.rand(16, 16) < .15); n[:3] = 3; put(232, 96, n, (0x8A6430, 0xC89C50, 0xE8C478, 0xFFF0C0))
    # a petal of a frost flower: pale rim, violet root, veins; and a frond of rime, cut out
    x, y, w, h = AT["petal"]; v, u = np.mgrid[0:h, 0:w]; n = 1 + (h - 1 - v) * 3 // h; n[np.abs(u - 15.5) < 1.2] = 4; n[((v + np.abs(u - 15.5) * 1.0).astype(int) % 8 == 0)] = 4; n[:, (0, 1, w - 2, w - 1)] = 4; put(x, y, n, (0x6A52C8, 0x8E78E4, 0xB2A8F6, 0xD6DCFF, 0xFFFFFF))
    k = 8; x, y, w, h = AT["fern"]; F = Image.new("L", (w * k, h * k)); d = ImageDraw.Draw(F); d.line((16 * k, 64 * k, 16 * k, 1 * k), fill=255, width=int(2.6 * k))
    for i in range(8):
        v = 60 - i * 7.2; l = 15 * math.sin(math.pi * min(1, .25 + i / 9.4)) ** .8
        for s in (1, -1):
            e = (16 + s * l, v - l * .62); d.line((16 * k, v * k, e[0] * k, e[1] * k), fill=255, width=int(2.3 * k))
            for f in (.55,): b = (16 + s * l * f, v - l * .62 * f); d.line((b[0] * k, b[1] * k, b[0] * k, (b[1] - l * .30) * k), fill=230, width=int(1.4 * k))
    f = np.array(F.resize((w, h), Image.BOX)); n = 1 + (h - 1 - np.mgrid[0:h, 0:w][0]) * 3 // h; n[np.abs(np.arange(w) - 15.5) < 1.5 * np.ones((h, w))] = 4; put(x, y, n, ICE, np.where(f > 90, 255, 0).astype(np.uint8))
    put(152, 160, 3 + (R.rand(16, 16) < .4), (0, 0, 0, 0xF0E8FF, 0xFFFFFF)); put(168, 160, grain(16, 16, .5, 1), (0x241838, 0x32224C, 0x463264, 0x5C447E))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_frostweaver.png"))
    # ------------------------------------------------------------------ the sigil: a round of lace. Border: a hem that is stitched, 24 needles' eyes; band: the weaver's signs; figure: a flake with threads from arm to arm
    N = 1024; M = Image.new("L", (N, N)); d = ImageDraw.Draw(M); C = N / 2; q = lambda r, a: (C + math.cos(a) * r * C, C + math.sin(a) * r * C); T = math.tau
    line = lambda pts, w: d.line([q(*p) for p in pts], fill=255, width=w, joint="curve"); arc = lambda r, w: d.ellipse((C - r * C, C - r * C, C + r * C, C + r * C), outline=255, width=w)
    arc(.985, 7); arc(.835, 9); arc(.80, 4); arc(.60, 9)
    for i in range(24):
        a = T * i / 24; line([(.86, a - .1), (.955, a), (.86, a + .1)], 7); x, y = q(.905 if i % 2 else .90, a + T / 48); r = 11 if i % 2 else 17; d.ellipse((x - r, y - r, x + r, y + r), outline=255, width=6)
    def sign(a, strokes, s=.075):      # strokes in a little frame: x along the round, y outward
        for st in strokes: d.line([q(.70 + v * s, a + u * s / .70) for u, v in st], fill=255, width=9, joint="curve")
    SIGNS = [[((0, -1), (0, 1)), ((-.6, .3), (0, .9), (.6, .3)), ((-.5, -.6), (.5, -.6))], [((-.6, -1), (.6, 1)), ((.6, -1), (-.6, 1)), ((-.6, 0), (.6, 0))], [((-.6, -.9), (-.6, .9), (.6, .9), (.6, -.9)), ((-.6, 0), (.6, 0))], [((0, -1), (0, 1)), ((-.6, -.4), (.6, -.4)), ((-.6, .4), (.6, .4))],
             [((-.6, -.9), (0, .9), (.6, -.9)), ((-.3, 0), (.3, 0)), ((0, .9), (0, 1.1))], [((-.6, .6), (-.2, .9), (.2, -.9), (.6, -.6)), ((-.5, 0), (.5, 0))]]
    for i in range(12): sign(T * i / 12 + T / 24, SIGNS[i % 6]); a = T * i / 12; line([(.64, a), (.70, a + .035), (.76, a), (.70, a - .035), (.64, a)], 6)
    for k_ in range(6):
        a = T * k_ / 6; line([(.05, a), (.575, a)], 13); line([(.47, a), (.52, a + .07), (.585, a), (.52, a - .07), (.47, a)], 8)
        for r, l in ((.17, .10), (.29, .13), (.40, .10)):
            for s in (1, -1): p = q(r, a); b = a + s * T / 6; d.line((*p, p[0] + math.cos(b) * l * C, p[1] + math.sin(b) * l * C), fill=255, width=10)
        for r, w in ((.10, 6), (.235, 5), (.35, 5), (.46, 5), (.56, 5)): line([(r * (1 - .16 * math.sin(math.pi * f / 8)), a + T / 6 * f / 8) for f in range(9)], w)
    M = M.resize((256, 256), Image.LANCZOS); g = M.filter(ImageFilter.GaussianBlur(2.2)); m = np.array(M, float); g = np.array(g, float); al = np.clip(np.maximum(m * 1.15, g * .75), 0, 255); out = np.zeros((256, 256, 4), np.uint8) + 255; out[..., 3] = al; Image.fromarray(out).save(os.path.join(OUT, "magic_sign_frostweaver.png"))
