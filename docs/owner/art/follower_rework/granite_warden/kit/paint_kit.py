"""Paints the two pictures of the Granite Warden's attacks: the sheet of their solid things (magic_kit_granite.png, 256 x 256, pixel art, 16 pixels a block) and their casting sigil (magic_sign_granite.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"stone": (0, 0, 96, 96), "dark": (96, 0, 48, 48), "pave": (144, 0, 64, 48), "gold": (208, 0, 48, 48), "earth": (96, 48, 48, 48), "mill": (144, 48, 64, 64), "iron": (208, 48, 48, 24), "ink": (208, 72, 24, 24), "tooth": (232, 72, 24, 24),
      "crys": (0, 96, 48, 48), "turf": (48, 96, 48, 48), "hewn": (96, 96, 48, 64), "mark": (144, 112, 32, 48), "eye": (176, 112, 16, 16), "cut": (192, 112, 64, 48), "moss": (0, 144, 48, 48), "mane": (48, 144, 48, 48), "sod": (0, 192, 128, 64), "soil": (128, 192, 128, 64), "light": (176, 128, 16, 16)}
if __name__ == "__main__":
    OUT = sys.argv[1]; R = np.random.RandomState(4); P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(idx.astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    def blobs(w, h, size, seed):
        """soft noise 0..1 that repeats"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    GR = (0x4A4250, 0x625A68, 0x7C7480, 0x969098, 0xAEA8AE, 0xC6C0C4); DK = (0x2A2430, 0x3A3340, 0x4A4350, 0x5C5562, 0x70697A)
    def granite(w, h, seed, base=2.4, wide=2.6):
        n = base + (blobs(w, h, 16, seed) - .5) * wide; g = np.random.RandomState(seed + 1); s = g.rand(h, w); return np.round(n - (s > .982) * 1.2 + (s < .025) * 1.0)
    def cracks(n, seed, many, long_):
        g = np.random.RandomState(seed); h, w = n.shape
        for _ in range(many):
            x, y, a = g.rand() * w, g.rand() * h, g.rand() * 6.28
            for _ in range(g.randint(long_ // 2, long_)): n[int(y) % h, int(x) % w] = 0; n[(int(y) + 1) % h, int(x) % w] += 1; a += (g.rand() - .5) * 1.1; x += math.cos(a); y += math.sin(a)
        return n
    n = cracks(granite(96, 96, 3, 2.5, 3.2), 9, 14, 26); put("stone", n, GR); g = blobs(96, 96, 24, 31); x, y, w, h = AT["stone"]; v = blobs(96, 96, 48, 78); m = (np.abs(v - .60) < .006) & (v.T > .62); P[y:y + h, x:x + w, :3][m] = H(0xB98A3A)      # a thin vein of gold
    put("dark", cracks(granite(48, 48, 13, 1.9, 2.2), 5, 4, 14), DK)
    # paving: slabs worn pale in the middle, two ruts of the carts (along v), moss in the corners
    n = granite(64, 48, 23, 2.9, 1.8); yy, xx = np.mgrid[0:48, 0:64]
    for c in (17, 46): n[:, c - 3:c + 4] -= 1; n[:, c - 1:c + 2] -= 1; n[:, c + 4] += 1
    n[0] = n[-1] = 1; n[:, 0] = n[:, -1] = 1; n[1, 1:-1] += 1; put("pave", n, (0x4C4650, 0x68606A, 0x847C80, 0x9E9692, 0xB8B0A8, 0xD0C8BC)); b = blobs(64, 48, 16, 41) + .55 * np.maximum(np.abs(xx - 31.5) / 32, np.abs(yy - 23.5) / 24) ** 3; x, y, w, h = AT["pave"]; c = P[y:y + h, x:x + w, :3]; c[b > .98] = H(0x5E7A34); c[b > 1.08] = H(0x47622A); c[b > 1.2] = H(0x7A9642)
    au = (0x5E3816, 0x8A5A20, 0xB8842E, 0xDCAC44, 0xF4D070, 0xFFEFB0); n = 2.7 + (blobs(48, 48, 12, 51) - .5) * 2; n[::12] += 1; n[11::12] -= 1; put("gold", np.round(n), au)
    # a lock of the mane: grooves that run along it (v), bright at the ridge
    n = np.zeros((48, 48)) + 2.6; g = np.random.RandomState(8)
    for c in range(0, 48, 6): n[:, c] = 1; n[:, c + 1] = 2; n[:, c + 3] += 1.4; n[:, c + 4] += .6
    n += (blobs(48, 48, 12, 9) - .5) * 1.6; put("mane", np.round(n), au)
    n = 2 + (blobs(48, 48, 6, 61) - .5) * 3.4; put("earth", np.round(n), (0x3A281E, 0x523A2A, 0x6C4E38, 0x866448, 0xA07C5A)); g = np.random.RandomState(23); x, y, *_ = AT["earth"]
    for _ in range(12): a, b = g.randint(1, 45, 2); P[y + a:y + a + 2, x + b:x + b + 3, :3] = H(0x8C8480); P[y + a + 1, x + b:x + b + 3, :3] = H(0x625C5C)
    n = 2 + (blobs(48, 48, 4, 71) - .5) * 4; put("turf", np.round(n), (0x3E6A26, 0x4E7E2E, 0x5F9238, 0x72A644, 0x88BA54)); n = 2 + (blobs(48, 48, 6, 72) - .5) * 4; put("moss", np.round(n), (0x34501E, 0x466628, 0x5A7C32, 0x70923E, 0x8AAA50))
    # the ground that swells: turf, and beside it the earth under it
    put("sod", 2 + (blobs(128, 64, 6, 81) - .5) * 4.4, (0x3E6A26, 0x4E7E2E, 0x5F9238, 0x72A644, 0x88BA54)); put("soil", 2 + (blobs(128, 64, 10, 82) - .5) * 4.2, (0x3A281E, 0x523A2A, 0x6C4E38, 0x866448, 0xA07C5A)); x, y, *_ = AT["soil"]; g = np.random.RandomState(29)
    for _ in range(34): a, b = g.randint(1, 61, 1)[0], g.randint(1, 124, 1)[0]; P[y + a:y + a + 2, x + b:x + b + 3, :3] = H(0x8C8480); P[y + a + 1, x + b:x + b + 3, :3] = H(0x625C5C)
    # the face of the millstone: a round picture; the grooves fan out from the eye in eight harps
    yy, xx = np.mgrid[0:64, 0:64]; dx, dy = xx - 31.5, yy - 31.5; r = np.hypot(dx, dy); a = np.arctan2(dy, dx); n = granite(64, 64, 91, 3.1, 1.6)
    s = (a + math.pi) / (2 * math.pi) * 8; k = s.astype(int); f0 = (k + .02) / 8 * 2 * math.pi - math.pi; d = np.abs(-np.sin(f0) * dx + np.cos(f0) * dy)
    for off in (0, 7, 14): n[(np.abs(d - off) < 1.0) & (r > 9) & (r < 29)] = 0; n[(np.abs(d - off - 1.8) < .7) & (r > 9) & (r < 29)] += 1
    n[(r > 28.6)] = 1; n[(r > 7.5) & (r < 9.6)] = 4; n[r < 7.5] = 1; put("mill", np.round(n), GR)
    n = np.zeros((24, 48)) + 2 + (blobs(48, 24, 6, 95) - .5) * 2; n[0] = 4; n[-1] = 0; put("iron", np.round(n), (0x2C2A34, 0x403E4A, 0x585664, 0x767484, 0x9C9AA8)); x, y, *_ = AT["iron"]
    for c in range(6, 48, 12): P[y + 9:y + 14, x + c:x + c + 4, :3] = H(0x9C9AA8); P[y + 13, x + c:x + c + 4, :3] = H(0x2C2A34)
    put("ink", np.zeros((24, 24)) + (blobs(24, 24, 6, 3) > .6), (0x1A0C14, 0x34141E)); put("tooth", 1 + np.round((blobs(24, 24, 6, 4) - .5) * 2), (0xC9B48A, 0xEFE0B8, 0xFFF8E0))
    # amethyst: long facets, light towards the tip (v 0)
    n = np.zeros((48, 48)); yy, xx = np.mgrid[0:48, 0:48]
    for c in range(0, 48, 8): n[:, c:c + 8] = (c // 8 * 7 % 3) * .8
    n += 3.6 - yy / 48 * 3.4 + (blobs(48, 48, 12, 6) - .5) * 1.8; n[(xx + yy // 3) % 16 == 0] += 1; put("crys", np.round(n), (0x3C1286, 0x5A22B4, 0x7C3CDC, 0x9C62F2, 0xC08CFF, 0xE2C2FF, 0xF8ECFF))
    n = granite(48, 64, 33, 2.9, 1.7); n[0:2] = 5; n[-2:] = 0; n[:, 0:2] = 4; n[:, -2:] = 1; n[2, 2:-2] = 4; g = np.random.RandomState(3)
    for _ in range(26): a, b = g.randint(4, 60), g.randint(4, 42); n[a, b:b + 3] = 1; n[a + 1, b:b + 3] = 4              # chisel marks
    put("hewn", np.round(n), GR); put("cut", np.round(granite(64, 48, 43, 3.9, 1.6)), GR); x, y, w, h = AT["cut"]; v = blobs(64, 48, 24, 87); P[y:y + h, x:x + w, :3][(np.abs(v - .5) < .012) & (blobs(64, 48, 16, 88) > .55)] = H(0xDCAC44)
    n = granite(32, 48, 53, 3, 1.6); put("mark", np.round(n), GR); x, y, *_ = AT["mark"]; im = Image.new("L", (32, 48)); D = ImageDraw.Draw(im); D.line([(6, 22), (13, 10), (17, 16), (20, 12), (26, 22)], 255, 2); D.line([(6, 26), (26, 26)], 255, 1)
    for c in (9, 14, 19): D.line([(c, 31), (c, 39)], 255, 2)
    D.line([(23, 31), (25, 39)], 255, 2); m = np.array(im) > 100; P[y:y + 48, x:x + 32, :3][m] = H(0x3A3340); m = np.roll(m, 1, 0) & ~m; P[y:y + 48, x:x + 32, :3][m] = H(0xC6C0C4)
    yy, xx = np.mgrid[0:16, 0:16]; r = np.hypot(xx - 7.5, yy - 7.5); put("eye", np.clip(5 - r / 1.6, 0, 5), (0x6A2AD0, 0x9650F5, 0xC58CFF, 0xF0DCFF, 0xFFFFFF)); put("light", np.zeros((16, 16)), (0xFFFFFF,))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_granite.png"))

    # ---------------------------------------------------------------- the sigil: a stone frame, square, with its corners cut; runes of the masons along its four sides; in the middle the mountain and the head of the lion under it. Everything lies inside a circle, as MagicMesh.sigil draws it
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k)
    def line(p, w, close=False):
        p = [C(*q) for q in p]; p = p + [p[0]] if close else p; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in p]
    def fill(p): D.polygon([C(*q) for q in p], fill=255)
    def frame(s, c, w): line([(-s + c, s), (s - c, s), (s, s - c), (s, -s + c), (s - c, -s), (-s + c, -s), (-s, -s + c), (-s, s - c)], w, True)
    frame(.735, .16, .020); frame(.690, .15, .009); frame(.485, .06, .016); frame(.455, .05, .007)
    for a in range(4):
        q = lambda x, y, a=a: [(x, y), (y, -x), (-x, -y), (-y, x)][a]
        line([q(-.30, .735), q(-.22, .80), q(.22, .80), q(.30, .735)], .010); line([q(-.14, .80), q(0, .93), q(.14, .80)], .013); fill([q(-.05, .82), q(0, .875), q(.05, .82)])          # a gable on each side
        line([q(.485, .485), q(.655, .655)], .012); fill([q(.60, .545), q(.655, .60), q(.60, .655), q(.545, .60)])                                                                     # a peg in each corner
        RUNES = [[(-1, -1, -1, 1, .6, 0, -1, 0)], [(-1, -1, 0, 1, 1, -1), (-.5, 0, .5, 0)], [(-.8, 1, .8, 1), (0, 1, 0, -1), (-.8, -1, .8, -1)], [(-1, 0, 0, 1, 1, 0, 0, -1, -1, 0)], [(-.8, -1, -.8, 1), (-.8, 1, .8, .2, -.8, -.2)], [(-1, 1, 1, -1), (-1, -1, 0, 0)], [(-.9, -1, -.9, .3, 0, 1, .9, .3, .9, -1)]]
        for i in range(7):
            x0 = -.42 + .14 * i; y0 = .5875
            for s in RUNES[(i + 2 * a) % 7]: line([q(x0 + s[j] * .036, y0 + s[j + 1] * .052) for j in range(0, len(s), 2)], .013)
    line([(-.42, .02), (-.26, .20), (-.19, .14), (0, .40), (.13, .24), (.19, .30), (.42, .02)], .016); line([(-.075, .30), (-.03, .24), (.0, .29), (.04, .22), (.085, .30)], .010)                      # the mountain with its snow
    line([(-.30, .08), (-.22, .14)], .008); line([(.28, .16), (.36, .06)], .008)
    M = lambda r0, r1, a, w: fill([(r0 * math.sin(a - w), -.13 + r0 * math.cos(a - w)), (r1 * math.sin(a), -.13 + r1 * math.cos(a)), (r0 * math.sin(a + w), -.13 + r0 * math.cos(a + w))])
    for i in range(15): a = math.tau * i / 15 + math.pi; M(.205, .315 if i % 2 == 0 else .265, a, .13)                                                                                       # the lion under it: mane, brows, eyes, nose, mouth
    line([(.17 * math.sin(math.tau * i / 24), -.13 + .17 * math.cos(math.tau * i / 24)) for i in range(24)], .008, True)
    for s in (1, -1): line([(s * .025, -.095), (s * .075, -.055), (s * .125, -.07)], .013); fill([(s * .045, -.115), (s * .080, -.090), (s * .112, -.108), (s * .078, -.122)]); line([(0, -.20), (s * .03, -.235), (s * .075, -.215)], .010); line([(s * .025, -.095), (s * .03, -.165)], .008)
    fill([(-.038, -.165), (.038, -.165), (0, -.202)])
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(13)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.12 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_granite.png"))
