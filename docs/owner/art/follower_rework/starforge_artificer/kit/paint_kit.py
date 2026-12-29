"""Paints the two pictures of the Starforge Artificer's attacks: the sheet of their solid things (magic_kit_artificer.png, 256 x 256, pixel art, 16 pixels a block) and their casting sigil (magic_sign_artificer.png, white on clear).
  python3 -B paint_kit.py <folder of the two pictures>      the drawing tools of the sigil are those of tools/followers/magic_textures.py"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"steel": (0, 0, 64, 64), "copper": (64, 0, 64, 48), "plate": (128, 0, 64, 64), "brass": (192, 0, 64, 32), "face": (192, 32, 32, 32), "white": (224, 32, 16, 16), "lens": (240, 32, 16, 16), "eye": (224, 48, 16, 16), "hole": (240, 48, 16, 16),
      "oak": (0, 64, 96, 48), "oakend": (0, 112, 48, 16), "band": (64, 48, 64, 16), "leather": (96, 64, 48, 48), "black": (144, 64, 64, 64), "draw": (208, 64, 48, 48), "iron": (48, 112, 48, 16), "grip": (96, 112, 48, 16), "board": (208, 112, 48, 48), "night": (0, 128, 128, 128), "hoof": (128, 128, 32, 32), "badge": (160, 128, 48, 48), "seal": (128, 176, 64, 64), "ingot": (192, 176, 64, 64), "gold": (128, 176, 64, 48), "sand": (128, 224, 64, 32)}
if __name__ == "__main__":
    OUT = sys.argv[1]; HERE = os.path.dirname(os.path.abspath(__file__)); P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def blobs(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    grid = lambda w, h: np.mgrid[0:h, 0:w]
    STEEL = (0x12152A, 0x1B2140, 0x262E54, 0x33406C, 0x465789, 0x6479AA, 0x93A7CC); COPPER = (0x3C1A10, 0x6B3216, 0x9C5320, 0xC97A34, 0xEAA552, 0xFFD894); BRASS = (0x4A2C0C, 0x7E5216, 0xB07E24, 0xDCAE3E, 0xF6D66E, 0xFFF3B4); OAK = (0x2E1A0E, 0x4A2C16, 0x6A4222, 0x885A30, 0xA57544, 0xC2935E)
    BLACK = (0x0C0C16, 0x161724, 0x222436, 0x31344A, 0x454962, 0x666C88); LEATHER = (0x2C0A10, 0x4A1218, 0x6E1E22, 0x93302C, 0xB84C3A)
    # night steel: hammered, with a few long scratches
    n = 2.4 + (blobs(64, 64, 10, 3) - .5) * 2.8; g = np.random.RandomState(5)
    for _ in range(16): a, b, l = g.randint(1, 62), g.randint(0, 50), g.randint(4, 14); n[a, b:b + l] += 1.2
    put("steel", n, STEEL)
    n = 2.6 + (blobs(64, 48, 12, 7) - .5) * 2.6; put("copper", n, COPPER)
    # riveted copper sheets, 16 x 16 each, laid like masonry, one or two gone green
    y, x = grid(64, 64); r = y // 16; X = (x + 8 * (r % 2)) % 64; c = X // 16; tone = np.random.RandomState(2).rand(4, 4)[r, c]; n = 2.5 + (tone - .5) * 1.1 + (blobs(64, 64, 8, 11) - .5) * 1.5; u, v = X % 16, y % 16; n[(v == 0)] += 1.2; n[v == 15] = .6; n[u == 15] = .8; n[u == 0] += .8
    for a in (2, 12):
        for b in (2, 7, 12): n[(u == a) & (v == b)] = 5; n[(u == a + 1) & (v == b)] = 3.4; n[((u == a) | (u == a + 1)) & (v == b + 1)] = 1
    put("plate", n, COPPER); w = view("plate"); gr = (blobs(64, 64, 16, 19) > .70) & (np.random.RandomState(4).rand(64, 64) < .7); w[gr] = (w[gr] * .45 + H(0x3E8E7C) * .55).astype(int)
    y, x = grid(64, 32); put("brass", np.array([4, 5, 5, 4, 4, 3, 3, 3, 2, 3, 3, 2, 2, 2, 1, 1] * 2)[y] + (blobs(64, 32, 8, 21) - .5) * .9 - .3, BRASS)
    # the pale face of a hammer or a table: worn, a sun struck into it
    y, x = grid(32, 32); q = 4.9 + (blobs(32, 32, 8, 23) - .5) * 2; d = np.hypot(x - 15.5, y - 15.5); e = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)); q[e == 0] = 2; put("face", q, STEEL); w = view("face"); a = np.arctan2(y - 15.5, x - 15.5); ray = np.abs(((a / math.tau * 8) + .5) % 1 - .5) * d < 1.1
    w[(d > 5) & (d < 7) | (d < 2) | ray & (d > 8) & (d < 13)] = H(0x9C5320)
    view("white")[:] = 255; y, x = grid(16, 16); d = np.hypot(x - 7.5, y - 7.5); w = view("lens"); w[:] = H(0x1B2E66); w[d < 6.5] = H(0x3C6CC0); w[d < 5] = H(0x8FC4F4); w[(np.abs(x - y) < 1.5) & (d < 5)] = H(0xF4FCFF); w[d >= 6.5] = H(0xB07E24)
    w = view("eye"); w[:] = H(0xFFB347); w[d < 5] = H(0xFFF6D0); view("hole")[:] = H(0x0C0C16)
    # oak: four planks of twelve pixels with grain, knots and iron nails
    y, x = grid(96, 48); g = blobs(96, 48, 24, 31); n = 2.7 + 1.1 * np.sin(y * 1.9 + g * 9 + .12 * x * (g - .5)) + (np.random.RandomState(6).rand(4, 1)[y // 12, 0] - .5) * 1.2
    for a, b in ((18, 17), (62, 41), (80, 6), (40, 30)): d = np.hypot((x - a) / 1.8, y - b); n[d < 3.6] = 2 + np.sin(d[d < 3.6] * 3.2); n[d < 1.1] = 0
    n[y % 12 == 11] = 0; n[y % 12 == 0] += .9; put("oak", n, OAK); y, x = grid(48, 16); put("oakend", 3.4 + 1.1 * np.sin(np.hypot((x % 16) - 8, y - 9) * 2.1) - 2 * (x % 16 == 15), OAK)
    y, x = grid(64, 16); n = np.array([4, 5, 4, 3, 3, 2, 3, 3, 2, 2, 3, 2, 2, 1, 1, 0])[y] + (blobs(64, 16, 6, 37) - .5); n[(np.hypot(x % 16 - 7.5, y - 7.5) < 2.6)] = 5; n[(np.hypot(x % 16 - 8.5, y - 9) < 2.0)] = 3; put("band", n, COPPER)
    y, x = grid(48, 48); n = 2 + (blobs(48, 48, 6, 41) - .5) * 2.4 + 1.1 * np.cos(y / 12 * math.tau); n[y % 12 == 6] = 0; put("leather", n, LEATHER)
    n = 2 + (blobs(64, 64, 8, 43) - .5) * 3; g = np.random.RandomState(9)
    for _ in range(40): a, b = g.randint(0, 62, 2); n[a, b:b + 2] = 0; n[a + 1, b:b + 2] = 4
    put("black", n, BLACK)
    # the drawplate: rows of holes, each a little smaller, and a copper frame
    y, x = grid(48, 48); n = 3.0 + (blobs(48, 48, 8, 47) - .5) * 1.8; e = np.minimum(np.minimum(x, 47 - x), np.minimum(y, 47 - y)); put("draw", n, STEEL); w = view("draw")
    for j, b in enumerate((11, 23, 35)):
        for i, a in enumerate((11, 23, 35)): d = np.hypot(x - a - .5, y - b - .5); s = 3.6 - .28 * (i + 3 * j); w[d < s + 1.3] = H(0x6479AA); w[(d < s + 1.3) & (y > b)] = H(0x1B2140); w[d < s] = H(0x0C0C16)
    w[e < 4] = np.array([H(c) for c in COPPER])[np.clip(np.round(2.8 + (blobs(48, 48, 8, 48)[e < 4] - .5) * 2).astype(int), 0, 5)]; w[e == 0] = H(0xEAA552); w[e == 3] = H(0x3C1A10)
    y, x = grid(48, 16); n = np.array([4, 5, 4, 3, 3, 2, 3, 3, 2, 2, 2, 2, 1, 1, 1, 0])[y] + (blobs(48, 16, 6, 49) - .5) * 1.4; put("iron", n, STEEL)
    y, x = grid(48, 16); n = 2 + (blobs(48, 16, 6, 50) - .5) * 1.6; q = ((x + y) % 8 < 2) | ((x - y) % 8 < 2); put("grip", n, LEATHER); view("grip")[q] = H(0xC97A34)
    # the board of the bellows: dark oak, a copper star inlaid
    y, x = grid(48, 48); g = blobs(48, 48, 16, 51); put("board", 2.0 + 1.0 * np.sin(x * 1.5 + g * 7), OAK); w = view("board"); w[x % 12 == 11] = H(0x2E1A0E); d, a = np.hypot(x - 23.5, y - 23.5), np.arctan2(y - 23.5, x - 23.5); s = 6 + 9 * np.abs(((a / math.tau * 5 + .25) % 1) * 2 - 1) ** 1.6; w[d < s + 1.5] = H(0x3C1A10); w[d < s] = H(0xC97A34); w[(d < s) & (np.sin(a * 5) > 0)] = H(0xEAA552); w[d < 2.5] = H(0xFFD894)
    # the night: clouds of deep blue and violet, stars of three sizes, a few crosses
    q = blobs(128, 128, 48, 61); v = blobs(128, 128, 32, 62); put("night", .4 + q * 4.6, (0x080B22, 0x0C1230, 0x121A44, 0x1A265E, 0x25367C, 0x35509E)); w = view("night"); m = v > .62; w[m] = (w[m] * .62 + H(0x5A2E86) * .38).astype(int); g = np.random.RandomState(12)
    for i in range(150): a, b = g.randint(2, 126, 2); w[a, b] = H((0x7E94D8, 0xC6D4FF, 0xFFF1C8)[i % 3])
    for i in range(26):
        a, b = g.randint(3, 124, 2); c = H((0xFFFFFF, 0xFFE2A0)[i % 2]); w[a, b] = c
        for da, db in ((1, 0), (-1, 0), (0, 1), (0, -1)): w[a + da, b + db] = (c * .55 + w[a + da, b + db] * .45).astype(int)
    y, x = grid(32, 32); put("hoof", 1.4 + (blobs(32, 32, 6, 71) - .5) * 1.6 + 1.6 * (y > 24), COPPER)
    # a badge for the anvil's side: a copper ring, in it the star
    y, x = grid(48, 48); d, a = np.hypot(x - 23.5, y - 23.5), np.arctan2(y - 23.5, x - 23.5); put("badge", 2.2 + (blobs(48, 48, 8, 73) - .5) * 2.4, STEEL); w = view("badge"); w[(d < 21) & (d > 17)] = H(0xC97A34); w[(d < 21) & (d > 19.6)] = H(0xEAA552); w[(d < 17) & (d > 16)] = H(0x3C1A10)
    s = 4.5 + 11 * np.abs(((a / math.tau * 8) % 1) * 2 - 1) ** 2.2 * (.72 + .28 * np.cos(a * 4)); w[d < s + 1] = H(0x3C1A10); w[d < s] = H(0xFFB347); w[d < s * .6] = H(0xFFF3B4)
    # hot metal: almost white, with flakes of scale; its colour comes from the drawing (white, yellow, orange, cherry red, blue black)
    INGOT = (0x8E8A88, 0xB4AEA8, 0xD2CCC4, 0xE8E4DC, 0xF8F6F0, 0xFFFFFF); y, x = grid(64, 64); n = 3.5 + (blobs(64, 64, 10, 81) - .5) * 3.0; g = np.random.RandomState(14)
    for _ in range(26): a, b, l = g.randint(1, 62), g.randint(0, 54), g.randint(2, 7); n[a, b:b + l] = 1; n[a + 1, b:b + l] += .8
    put("ingot", n, INGOT)
    # star gold: warm, bright in the middle of every blot
    put("gold", 2.0 + (blobs(64, 48, 12, 83) - .3) * 3.4, (0xC25A12, 0xE8841C, 0xFFAE34, 0xFFCF5E, 0xFFE99A, 0xFFF8D8))
    # the moulding box: burnt black sand between small bricks
    y, x = grid(64, 32); r = y // 8; n = 2.2 + (blobs(64, 32, 8, 85) - .5) * 2; n[y % 8 == 7] = .2; n[(x + 8 * (r % 2)) % 16 == 15] = .2; n[y % 8 == 0] += 1; put("sand", n, (0x1A1416, 0x2E2226, 0x46343A, 0x5E464A, 0x7A5C5A, 0x9A7870))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_artificer.png"), optimize=True)

    # ------------------------------------------------------------------ the sigil: a workshop drawing. Outside a protractor with measures, between a scale with dividers' arcs and numbers, inside an anvil under a star, with its compass lines
    src = open(os.path.join(HERE, *"../../../../../../tools/followers/magic_textures.py".split("/")), encoding="utf8").read(); src = src[src.index("# ---- the signs"):src.index("# heaven:")].replace('s.save("', 'None and s.save("'); tau = math.tau
    def save(name, a, size=None): a = np.round(np.clip(a, 0, 1) * 255 / 4) * 4; o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_artificer.png"), optimize=True)
    exec(src); s = Sigil(); s.circle(.975, 9); s.circle(.845, 6)
    for i in range(72): s.line([s.p(tau * i / 72, .975), s.p(tau * i / 72, .90 if i % 6 else .865)], 5 if i % 6 else 9)
    for i in range(4):                                                         # four rivets on the ring, each a small cross-hair
        a = tau * (i + .5) / 4; x, y = s.p(a, .905); s.oval(x, y, 34, 7, 0); s.oval(x, y, 13, 6, 255)
    s.circle(.80, 4); MARKS = [[[(-.6, .8), (-.6, -.8), (.6, -.8)]], [arc(0, 0, .8, .4, 5.9)], [[(-.8, -.7), (0, .8), (.8, -.7)], [(-.4, 0), (.4, 0)]], [[(0, .9), (0, -.9)], arc(0, .3, .5, 0, tau)], [[(-.7, .7), (.7, .7), (-.7, -.7), (.7, -.7)]], [[(-.7, 0), (.7, 0)], [(0, .8), (0, -.8)]], [arc(-.1, -.3, .5, 0, tau), [(.4, -.3), (.5, .9)]]]
    s.glyphs(24, .70, 30, MARKS); s.circle(.61, 5)
    s.circle(.575, 5)
    for a0 in (0, tau / 3, 2 * tau / 3): s.arc(.50, a0 + .25, a0 + 1.6, 5)
    for i in range(3): q = tau * (i + .5) / 3; s.line([s.p(q, .575), s.p(q + math.pi, .575)], 3)
    X = lambda x, y: (C + x * C, C - y * C); poly = lambda pts, f=None, w=9: s.d.polygon([X(*p) for p in pts], fill=f, outline=255, width=w)
    body = [(-.40, .02), (.18, .02), (.18, -.01), (.46, .0), (.30, -.11), (.14, -.16), (.09, -.25), (.20, -.33), (.22, -.40), (-.24, -.40), (-.22, -.33), (-.11, -.25), (-.15, -.14), (-.27, -.11), (-.40, -.10)]; poly(body, 0, 11); s.line([X(-.27, -.055), X(.18, -.055)], 5); s.line([X(-.16, -.365), X(.15, -.365)], 5)
    st = [(math.sin(tau * i / 16) * r, .27 + math.cos(tau * i / 16) * r) for i in range(16) for r in [.215 if i % 4 == 0 else .13 if i % 4 == 2 else .062]]; poly(st, 0, 8); s.oval(*X(0, .27), 20, 6, 255)
    s.line([X(-.30, .02), X(0, .55), X(.30, .02)], 4)                       # the dividers stand over it
    s.save("artificer")
