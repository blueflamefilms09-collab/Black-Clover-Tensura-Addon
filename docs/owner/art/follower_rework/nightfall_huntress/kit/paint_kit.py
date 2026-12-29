"""Paints the two pictures of the Nightfall Huntress's attacks: the sheet of their solid things and of the night cloth (magic_kit_huntress.png, 256 x 256, pixel art; "night" and "hem" run right across and repeat along u) and their casting sigil (magic_sign_huntress.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"night": (0, 0, 256, 56), "hem": (0, 56, 256, 16), "moon": (0, 72, 128, 64), "cres": (128, 72, 96, 48), "gold": (224, 72, 32, 48), "fur": (128, 120, 64, 40), "wing": (192, 120, 64, 40), "iron": (0, 136, 32, 32), "glass": (32, 136, 16, 32), "dead": (48, 136, 16, 32),
      "bark": (64, 136, 48, 48), "silver": (112, 136, 16, 24), "white": (112, 160, 16, 16), "wood": (0, 168, 64, 24), "stone": (128, 160, 64, 48), "moss": (192, 160, 32, 32), "batfur": (224, 160, 32, 24), "shingle": (0, 192, 64, 32), "leaf": (64, 184, 48, 40), "lone": (112, 224, 16, 32), "eye": (192, 192, 16, 16), "bone": (208, 192, 16, 16),
      "mouth": (224, 184, 32, 24), "coat": (128, 208, 64, 48), "rope": (0, 224, 64, 16), "shaft": (64, 224, 48, 16), "vane": (0, 240, 64, 16), "leather": (64, 240, 48, 16), "tassel": (192, 208, 32, 48), "plate": (224, 208, 32, 32), "water": (224, 240, 32, 16), "dawn": (112, 176, 16, 48)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, alpha=255): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = alpha
    def dot(n, mask, colour): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(colour)
    def blobs(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    grid = lambda w, h: np.mgrid[0:h, 0:w][::-1]
    AU = (0x4A2A10, 0x7A4E1A, 0xAE7A26, 0xD8A63C, 0xF2CE6C, 0xFFEFB4); NI = (0x140E3C, 0x1E1656, 0x2C2276, 0x3C3094, 0x5042B4, 0x6A5CD0, 0x9486EC)
    FE = (0x0E0E16, 0x191A26, 0x272938, 0x383B4E, 0x50556C, 0x767C96)
    # ---- the night: heavy cloth, its folds are drawn by the game; here the weave, a few long soft creases, and what is stitched on it in gold: stars and a running thread between some of them
    x, y = grid(256, 56); n = 2.6 + 1.1 * np.sin(x / 256 * math.tau * 5 + 1.2 * np.sin(y / 56 * 4)) * .6 + (blobs(256, 56, 24, 3) - .5) * 1.8 + .25 * ((x + y) % 2); put("night", n, NI, (150 + 105 * blobs(256, 56, 12, 4)).astype(np.uint8))
    g = np.random.RandomState(12); im = Image.new("L", (256, 56)); D = ImageDraw.Draw(im); X0, Y0, *_ = AT["night"]
    figs = ([(10, 40), (24, 28), (38, 20), (52, 26), (60, 40)], [(86, 12), (96, 24), (112, 28), (126, 22), (120, 38)], [(150, 44), (164, 34), (160, 18), (176, 10), (190, 20), (184, 36)], [(212, 14), (226, 22), (240, 16), (246, 32), (230, 42)])
    for f in figs:
        for (a, b), (c, d) in zip(f, f[1:]):
            l = int(math.hypot(c - a, d - b))
            for i in range(3, l - 2): (i // 2) % 2 or D.point((round(a + (c - a) * i / l), round(b + (d - b) * i / l)), 120)
        for i, (a, b) in enumerate(f): D.point([(a, b), (a - 1, b), (a + 1, b), (a, b - 1), (a, b + 1)], 200); i % 2 or D.point([(a, b), (a - 2, b), (a + 2, b), (a, b - 2), (a, b + 2)], 255)
    for _ in range(46): D.point((int(g.rand() * 256), int(2 + g.rand() * 52)), 160)
    s = np.array(im); dot("night", s > 100, 0x9A7630); dot("night", s > 150, 0xE0B24A); dot("night", s > 220, 0xFFF0B8); P[Y0:Y0 + 56, X0:X0 + 256, 3][s > 100] = 255
    # ---- its hem: a gold cord, the moon in all its shapes, a cord again, and a fringe
    x, y = grid(256, 16); n = 2.2 + (blobs(256, 16, 8, 5) - .5) * 1.2; put("hem", n, NI); dot("hem", (y < 2) | (y == 10), 0xD8A63C); dot("hem", (y == 0) & (x % 4 < 2), 0xFFEFB4); dot("hem", (y == 10) & (x % 3 == 0), 0x7A4E1A)
    for c in range(16): cx = 8 + 16 * c; q = (c % 8 - 4) / 4 * 7; r = np.hypot(x - cx, y - 5.7); m = (r < 3.6) & (np.hypot(x - cx - q, y - 5.7) > 3.2 if c % 8 != 0 else r < 9); dot("hem", m, 0xF2CE6C)
    f = y > 10; dot("hem", f, 0xAE7A26); dot("hem", f & (x % 4 == 1), 0xF2CE6C); P[56 + 11:72, :, 3] = np.where((x % 4 != 3) & (y <= 13 + (x // 4) % 3), 255, 0)[11:]
    # ---- the moon, unrolled: pale gold, dark seas, craters with a lit rim, rays round the young ones
    x, y = grid(128, 64); la = (y + .5) / 64 * math.pi; lo = (x + .5) / 128 * math.tau; S = np.stack([np.sin(la) * np.cos(lo), np.cos(la), np.sin(la) * np.sin(lo)], -1); n = 4.0 + (blobs(128, 64, 16, 7) - .5) * 1.7; sea = blobs(128, 64, 32, 21); n -= 1.5 * np.clip((sea - .52) * 7, 0, 1); g = np.random.RandomState(4)
    CR = []
    for i in range(34):
        v = g.normal(size=3); v[1] *= .8; v /= np.linalg.norm(v); r = (.34, .27, .24, .2)[i] if i < 4 else .07 + .11 * g.rand() ** 2; d = np.arccos(np.clip(S @ v, -1, 1)) / r; CR.append((v, r)); up = (S[..., 1] - v[1]) / r
        n = np.where(d < .82, n * .4 + .6 - .7 * up, n); n = np.where((d >= .82) & (d < 1.10), 5.2 + .6 * up, n)
        if i % 5 == 0: ang = np.arctan2(S @ np.cross(v, (.3, .9, .2)), S @ np.cross(v, (.9, -.3, .1))); n += np.where((d >= 1.08) & (d < 3) & ((ang * 9 / math.pi) % 2 < .5), .8 * (1 - d / 3), 0)
    put("moon", n, (0x7A5224, 0xA8762E, 0xD0A04A, 0xECC470, 0xFADE98, 0xFFF0BE, 0xFFFBE2), 255 - (50 * blobs(128, 64, 10, 8)).astype(np.uint8))
    # ---- the blade of the swinging moon: v 0 the inner rim, v 1 the edge; engraved: leaves and small moons between two lines
    x, y = grid(96, 48); n = 3.1 + (blobs(96, 48, 10, 31) - .5) * 1.2; n[y < 4] = 4.6; n[(y == 4) | (y == 6)] = .6; n[(y > 27) & (y < 30)] = .6; n[y == 30] = 4.8; n += np.where(y > 30, (y - 30) / 9, 0); n[y > 43] = 5; put("cres", n, AU)
    for c in range(4):
        cx = 12 + 24 * c; r = np.hypot(x - cx, y - 17); dot("cres", (r < 7.5) & (r > 6.3), 0x4A2A10); dot("cres", (r < 5) & (np.hypot(x - cx - 2.4, y - 15.5) > 3.8), 0x4A2A10); dot("cres", (r < 5) & (np.hypot(x - cx - 2.4, y - 15.5) > 3.8) & (y > 19), 0x7A4E1A)
        for k in range(-1, 2): dot("cres", (np.abs((x - cx - 12)) < 4 - np.abs(y - 17 - 6 * k) * 1.2) & (np.abs(y - 17 - 6 * k) < 3), 0x7A4E1A)
        dot("cres", (np.abs(((x - cx) % 24) - 12) < 1) & (np.abs(y - 17) < 9), 0x4A2A10)
    dot("cres", (y > 45), 0xFFFBE6)
    x, y = grid(32, 48); n = 3 + (blobs(32, 48, 10, 41) - .5) * 2; n[(y % 16) == 0] -= 1.2; n[(y % 16) == 1] += 1; put("gold", n, AU)
    # ---- the panther's coat: blue-black, a violet sheen in it, faint gold rosettes
    x, y = grid(64, 40); n = 2.2 + (blobs(64, 40, 14, 51) - .5) * 2.2 + .35 * np.sin(x * .9 + y * .35); put("fur", n, (0x0A0A18, 0x12122A, 0x1C1A3E, 0x2A2558, 0x40377A)); g = np.random.RandomState(8); R_ = np.zeros((40, 64))
    for i in range(15): cx, cy = (i % 5) * 13 + 5 + 5 * (i // 5 % 2) + g.rand() * 2, (i // 5) * 13 + 6 + g.rand() * 3; dx, dy = (x - cx + 32) % 64 - 32, y - cy; r = np.hypot(dx, dy * 1.15); a = np.arctan2(dy, dx); R_[(np.abs(r - 3.3) < .8) & (np.sin(a * 3 + i) > -.45)] = 1
    dot("fur", R_ > 0, 0x6A5030); dot("fur", (R_ > 0) & ((x + y) % 3 == 0), 0x94703A)
    # ---- a bat's wing: violet skin with the light behind it; the fingers are modelled, here only fine veins and a darker edge
    x, y = grid(64, 40); n = 2.6 + (blobs(64, 40, 14, 61) - .5) * 1.8 + 1.5 * (1 - y / 40); v = blobs(64, 40, 10, 62); n[np.abs(v - .5) < .025] -= 1.4; put("wing", n, (0x24124C, 0x3C1E74, 0x5A30A0, 0x7E4AC6, 0xA470E4, 0xCFA4FA))
    x, y = grid(32, 24); put("batfur", 1.6 + (blobs(32, 24, 6, 71) - .5) * 2.6 + .5 * ((x * 3 + y) % 5 == 0), (0x100A20, 0x1E1236, 0x30204E, 0x483068, 0x664890))
    x, y = grid(32, 32); n = 2.3 + (blobs(32, 32, 8, 81) - .5) * 2.4; n[(x % 16 == 3) & (y % 16 == 3)] = 5; put("iron", n, FE)
    x, y = grid(16, 32); n = 5.4 - np.hypot(x - 7.5, (y - 18) * .62) / 2.0 + (blobs(16, 32, 6, 82) - .5); put("glass", n, (0xB45A14, 0xE08420, 0xF8AE34, 0xFFD060, 0xFFEB9C, 0xFFFBE0)); put("dead", 1.6 + (blobs(16, 32, 6, 83) - .5) * 1.6 + (((x - y) % 14) < 2) * 1.6, (0x0A0A16, 0x141428, 0x22223C, 0x3A3C5C, 0x606888))
    x, y = grid(48, 48); n = 1.6 + (blobs(48, 48, 12, 91) - .5) * 1.6 + .8 * np.sin(x * .9 + 2 * np.sin(y * .16)); n[(y + (x // 5) * 7) % 19 == 0] = .2; put("bark", n, (0x0C0A14, 0x17131F, 0x241D2E, 0x352B40, 0x4C3F58))
    x, y = grid(16, 24); put("silver", 3.2 + (blobs(16, 24, 8, 101) - .5) * 2 - np.abs(x - 5) * .18, (0x4C5470, 0x767F9E, 0xA2ACC8, 0xCCD5E8, 0xEEF3FC, 0xFFFFFF)); put("white", np.zeros((16, 16)), (0xFFFFFF,))
    x, y = grid(64, 24); n = 2 + (blobs(64, 24, 8, 111) - .5) * 1.8 + .5 * np.sin(y * 1.7 + np.sin(x * .13)); n[y % 8 == 0] = .3; n[y % 8 == 1] += .9; put("wood", n, (0x2C1A12, 0x46291A, 0x624026, 0x7E5634, 0x9C7046))
    # ---- old stones laid in rows, moss in the joints
    x, y = grid(64, 48); row = y // 12; off = (row % 2) * 8; g = np.random.RandomState(13); tone = g.rand(4, 5); u = (x + off) % 16; n = 2.4 + (blobs(64, 48, 8, 121) - .5) * 1.8 + (tone[row, ((x + off) // 16) % 4] - .5) * 1.6; n[(y % 12 == 11) | (u == 15)] = 0; n[(y % 12 == 0) | (u == 0)] += .9; put("stone", n, (0x2A2834, 0x46444F, 0x64626E, 0x82808C, 0xA3A1AB, 0xC2C0C6))
    m = (blobs(64, 48, 12, 122) > .66) | (((y % 12 == 11) | (u == 15)) & (blobs(64, 48, 10, 123) > .45)); dot("stone", m, 0x3E5A34); dot("stone", m & ((x * 5 + y * 3) % 7 < 2), 0x648244)
    x, y = grid(32, 32); n = 2 + (blobs(32, 32, 6, 124) - .5) * 3; put("moss", n, (0x64626E, 0x3E5A34, 0x4E6C3A, 0x648244, 0x86A252))
    x, y = grid(64, 32); row = y // 8; u = (x + 5 * (row % 2)) % 10; g = np.random.RandomState(9); n = 2.2 + (blobs(64, 32, 8, 131) - .5) * 1.6 + (g.rand(4, 8)[row, (x + 5 * (row % 2)) // 10] - .5) * 2; n[y % 8 == 7] = 0; n[y % 8 == 0] += 1; n[u == 0] = .3; put("shingle", n, (0x211630, 0x36254A, 0x4E3866, 0x684E84, 0x8468A4)); m = blobs(64, 32, 8, 132) > .8; dot("shingle", m, 0x4E6C3A)
    # ---- bundles of violet leaves, cut out
    im = Image.new("L", (48 * 4, 40 * 4)); D = ImageDraw.Draw(im); g = np.random.RandomState(6); col = np.zeros((40, 48))
    for i in range(30):
        a = i * 2.4; r_ = math.sqrt((i + .5) / 30); cx, cy, l = 24 + 17 * r_ * math.cos(a), 20 + 13.5 * r_ * math.sin(a), 6.2 + g.rand() * 1.6; a += (g.rand() - .5) * 1.4; one = Image.new("L", im.size); O = ImageDraw.Draw(one); c, s = math.cos(a), math.sin(a); pts = [(cx + c * q * l - s * w * l, cy + s * q * l + c * w * l) for q, w in ((-1, 0), (-.4, .42), (.2, .44), (1, 0), (.2, -.44), (-.4, -.42))]; O.polygon([(p * 4, q * 4) for p, q in pts], 255); m = np.array(one.resize((48, 40), Image.BOX)) > 110; xx, yy = grid(48, 40); mid = np.abs(-(xx - cx) * s + (yy - cy) * c) < .7; col[m] = 2 + 2.4 * g.rand(); col[m & mid] = 5.4; D.bitmap((0, 0), one, 255)
    a = np.array(im.resize((48, 40), Image.BOX)) > 110; put("leaf", col, (0x1E1038, 0x2C1850, 0x43266E, 0x5E3A92, 0x7C54B4, 0xA682D6), np.where(a & (col > 0), 255, 0).astype(np.uint8))
    x, y = grid(16, 32); w_ = 6.4 * np.sin(np.clip((y + .5) / 27, 0, 1) * math.pi) ** .8 * (1.15 - y / 60); put("lone", 3.4 - np.abs(x - 7.5) * .2 - 2.2 * (np.abs(x - 7.5) < .8) + 1.0 * ((y + np.abs(x - 7.5) * 1.2) % 6 < 1.5), (0x1E1038, 0x2C1850, 0x43266E, 0x5E3A92, 0x7C54B4, 0xA682D6), np.where((np.abs(x - 7.5) <= w_) | ((y > 25) & (np.abs(x - 7.5) < 1)), 255, 0).astype(np.uint8))
    x, y = grid(16, 16); r = np.hypot(x - 7.5, y - 7.5); put("eye", 5.3 - r / 1.7, AU); dot("eye", np.abs(x - 7.5) * 1.9 + np.abs(y - 7.5) * .42 < 3.2, 0x0A0818); dot("eye", (np.abs(x - 5) < 1) & (np.abs(y - 4) < 1), 0xFFFFFF)
    put("bone", 2.6 + (blobs(16, 16, 6, 141) - .5) * 2, (0x9C8A6A, 0xC4B48E, 0xE4D8B6, 0xF8F0D8, 0xFFFFFF)); x, y = grid(32, 24); put("mouth", 1.8 + (blobs(32, 24, 6, 142) - .5) * 2, (0x3A0A24, 0x5E1438, 0x8A2450, 0xB83E68))
    # ---- plain night without stars: the coat that closes on the lanterns, the bands that go into the well; violet folds, a gold thread along both edges
    x, y = grid(64, 48); n = 2.2 + 1.2 * np.sin(y / 48 * math.tau * 3 + .5 * np.sin(x / 64 * math.tau)) + (blobs(64, 48, 12, 151) - .5) * 1.4; put("coat", n, NI, (150 + 105 * blobs(64, 48, 10, 152)).astype(np.uint8)); dot("coat", (y == 2) | (y == 45), 0xD8A63C); dot("coat", ((y == 2) | (y == 45)) & (x % 4 == 0), 0xFFEFB4)
    x, y = grid(64, 16); put("rope", 2.5 + 1.7 * np.sin((x + y * 1.4) * .8), (0x5A4426, 0x7C6238, 0xA2844E, 0xC6A86A, 0xE6CE92)); n = 2.4 + (blobs(64, 16, 6, 161) - .5) * 1.4 - np.abs(y - 6) * .16; n[(x % 16) < 2] = 5; put("shaft", n[:, :48], (0x170E38, 0x271858, 0x3A267C, 0x5438A2, 0x7452CC, 0xF2CE6C))
    n = 2.8 - np.abs(y - 7.5) * .3 + .8 * ((x + np.abs(y - 7.5)) % 5 < 1.5) * -1; put("vane", n, (0x271858, 0x43308A, 0x654CB8, 0x8C70DC, 0xD8A63C)); put("leather", 2 + (blobs(64, 16, 6, 162)[:, :48] - .5) * 2.4, (0x140E1C, 0x241A2E, 0x382A40, 0x524054, 0x72606C))
    x, y = grid(32, 48); n = 3 + 1.3 * np.sin(x * 1.6) - (y / 48) * 1.2; put("tassel", n, AU); x, y = grid(32, 32); r = np.hypot(x - 15.5, y - 15.5); n = 3.4 - r / 9 + (blobs(32, 32, 8, 163) - .5); n[np.abs(r - 12.5) < .8] = .8; n[np.abs(r - 14) < .8] = 5; put("plate", n, AU); dot("plate", (r < 9) & (np.hypot(x - 20, y - 12) > 8), 0x4A2A10)
    x, y = grid(32, 16); put("water", 2 + 1.6 * np.sin(y * 1.1 + np.sin(x * .4)), (0x120E34, 0x261C62, 0x5446AC, 0xD8B45C, 0xFFF0BC)); x, y = grid(16, 48); put("dawn", 5 - y / 9, AU)
    for n in ("leaf", "lone"): x, y, w, h = AT[n]; q = P[y:y + h, x:x + w, 3]; q[:2] = q[-2:] = 0; q[:, :2] = q[:, -2:] = 0     # an empty edge round the cut-outs
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_huntress.png"))

    # ------------------------------------------------------------ the sigil. Outer ring: twelve small moons on a thread between two lines, from new to full and back; middle ring: hunting marks, an arrowhead and three pricks of the needle in turn;
    # inside: a crescent for a bow, drawn, its arrow points up; under it an eye that closes, lashes down; two small stars
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k)
    def circ(x, y, r, w=None, f=255): D.ellipse([*C(x - r, y + r), *C(x + r, y - r)], fill=f if w is None else None, outline=None if w is None else 255, width=int((w or 0) * k))
    def line(p, w): p = [C(*q) for q in p]; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in (p[0], p[-1])]
    fill = lambda p, f=255: D.polygon([C(*q) for q in p], fill=f)
    circ(0, 0, .985, .022); circ(0, 0, .945, .008); circ(0, 0, .825, .010)
    for i in range(12):
        a = math.tau * i / 12; x, y = math.sin(a) * .885, math.cos(a) * .885; circ(x, y, .060, None, 0); circ(x, y, .050); q = 1 - abs(i - 6) / 6; s = 1 if i <= 6 else -1
        if i != 6: d = .018 + .085 * q; X, Y = x - s * d * math.cos(a), y + s * d * math.sin(a); circ(X, Y, .046, None, 0) if i else circ(x, y, .036, None, 0)
        for j in (-1, 0, 1): b = a + math.tau / 24 + j * .06; circ(math.sin(b) * .885, math.cos(b) * .885, .009)
    circ(0, 0, .775, .006); circ(0, 0, .625, .012)
    for i in range(24):
        a = math.tau * (i + .5) / 24; e = lambda r, d, a=a: (math.sin(a + d / r) * r, math.cos(a + d / r) * r)
        if i % 2 == 0: fill([e(.755, 0), e(.70, .035), e(.715, 0), e(.70, -.035)]); line([e(.70, 0), e(.65, 0)], .010); line([e(.672, .02), e(.65, 0)], .008); line([e(.672, -.02), e(.65, 0)], .008)
        else: line([e(.74, -.028), e(.70, .028)], .010); line([e(.715, -.028), e(.675, .028)], .010); line([e(.69, -.028), e(.65, .028)], .010)
    arc = [(math.cos(b) * .50, math.sin(b) * .50 - .04) for b in np.linspace(.10, math.pi - .10, 60)]; ins = [(math.cos(b) * .52, math.sin(b) * .40 - .09) for b in np.linspace(math.pi - .04, .04, 60)]; fill(arc + ins); line([(math.cos(b) * .455, math.sin(b) * .43 - .04) for b in np.linspace(.35, math.pi - .35, 40)], .007)
    line([arc[0], (0, -.20), arc[-1]], .010); line([(0, -.20), (0, .50)], .016); fill([(0, .585), (.055, .47), (0, .50), (-.055, .47)]); [line([(0, y), (s * .045, y - .05)], .010) for s in (1, -1) for y in (-.10, -.13, -.16)]
    line([(x, -.33 - .10 * (1 - (x / .27) ** 2)) for x in np.linspace(-.27, .27, 40)], .016); line([(x, -.33 + .045 * (1 - (x / .27) ** 2)) for x in np.linspace(-.27, .27, 40)], .008); [line([(x, -.33 - .10 * (1 - (x / .27) ** 2)), (x * 1.28, -.43 - .10 * (1 - (x / .27) ** 2))], .010) for x in (-.2, -.12, -.04, .04, .12, .2)]
    D.pieslice([*C(-.06, -.33 + .055), *C(.06, -.33 - .065)], 0, 180, fill=255)
    for s in (-1, 1): X, Y = s * .40, -.28; fill([(X, Y + .06), (X + .012, Y + .012), (X + .06, Y), (X + .012, Y - .012), (X, Y - .06), (X - .012, Y - .012), (X - .06, Y), (X - .012, Y + .012)])
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(14)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.15 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_huntress.png"))
