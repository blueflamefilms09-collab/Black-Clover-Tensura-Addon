"""Paints the two pictures of the Hearthguard's attacks: the sheet of their solid things (magic_kit_hearthguard.png, 256 x 128, pixel art, 24 pixels a block) and their casting sigil (magic_sign_hearthguard.png, white on clear).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"brick": (0, 0, 128, 64), "one": (128, 0, 32, 16), "top": (160, 0, 32, 16), "stone": (128, 16, 64, 48), "soot": (192, 0, 64, 64), "plank": (0, 64, 64, 64), "beam": (64, 64, 64, 16), "dark": (64, 80, 64, 16), "iron": (64, 96, 32, 32),
      "band": (96, 96, 32, 8), "black": (96, 104, 32, 24), "glass": (128, 64, 32, 32), "clock": (160, 64, 16, 16), "copper": (176, 64, 32, 32), "bark": (208, 64, 32, 16), "end": (240, 64, 16, 16), "pale": (160, 80, 16, 16), "loaf": (208, 80, 16, 16),
      "coal": (128, 96, 32, 32), "crack": (160, 96, 32, 32), "clay": (192, 96, 32, 16), "wax": (224, 80, 16, 16), "gold": (240, 80, 16, 16), "earth": (224, 96, 32, 32)}
if __name__ == "__main__":
    OUT = sys.argv[1]; R = np.random.RandomState(11); P = np.zeros((128, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, a=255):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(idx, 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = a
    def bricks(w, h, ramp, mortar, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w, 3), int)
        for r in range(h // 4):
            for c in range(-1, w // 8 + 1):
                x0 = c * 8 + 4 * (r % 2); k = g.choice([1, 2, 2, 2, 3, 3], 1)[0]
                for y in range(4):
                    for x in range(8):
                        X = (x0 + x) % w
                        if y == 3 or x == 7: v = mortar[1 if g.rand() < .3 else 0]
                        else: v = ramp[min(4, max(0, k + (1 if y == 0 and x < 6 else 0) - (1 if y == 2 and x > 0 else 0) + (g.rand() < .05) - (g.rand() < .05)))]
                        o[r * 4 + y, X] = H(v)
        return o
    B = (0x78302A, 0x8E3C2E, 0xA64A36, 0xB85A40, 0xCC7450); x, y, w, h = AT["brick"]; P[y:y + h, x:x + w, :3] = bricks(w, h, B, (0x8E7464, 0x7A6054), 3); P[y:y + h, x:x + w, 3] = 255
    x, y, w, h = AT["soot"]; P[y:y + h, x:x + w, :3] = bricks(w, h, (0x24181A, 0x30201E, 0x402A24, 0x54342A, 0x683E2E), (0x1C1416, 0x261A1A), 5); P[y:y + h, x:x + w, 3] = 255
    def grain(w, h, k=.5, base=2, rows=1):
        n = np.zeros((h, w), int) + base
        for r in range(h):
            v = R.randint(-1, 2); i = 0
            while i < w: l = R.randint(4, 14); n[r, i:i + l] += v if R.rand() < k else 0; i += l; v = R.randint(-1, 2)
        return n
    n = np.zeros((16, 32), int) + 2; n[0] = 4; n[1, 1:] = 3; n[-1] = 0; n[:, 0] = 3; n[:, -1] = 1; n += (R.rand(16, 32) < .14).astype(int) - (R.rand(16, 32) < .14); put("one", n, B); n = np.zeros((16, 32), int) + 3; n[4:12, 7:25] = 1; n[4, 7:25] = 0; n[11, 7:25] = 2; n += (R.rand(16, 32) < .12).astype(int) - (R.rand(16, 32) < .12); put("top", n, B)
    n = grain(64, 48, .35, 2); S = (0x6E6A72, 0x8C8890, 0xA8A4A6, 0xC4BEB8, 0xE0D8CC)
    for yy in range(0, 48, 12): n[yy] = 3; n[yy + 11] = 0
    for i, yy in enumerate(range(0, 48, 12)): n[yy:yy + 11, (17 + 26 * i) % 64] = 0
    put("stone", n, S); OAK = (0x4E2C1C, 0x6E4028, 0x8E5834, 0xAC7242, 0xC89058)
    n = grain(64, 64, .5, 2).T.copy()
    for c in range(0, 64, 10): n[:, c] = 0; n[:, min(63, c + 1)] += 1
    put("plank", n, OAK); n = grain(64, 16, .5, 2); n[0] = 4; n[-1] = 0; put("beam", n, OAK); n = grain(64, 16, .5, 1); n[0] = 2; put("dark", n, OAK)
    I = (0x2E2E38, 0x44444E, 0x5E5E6A, 0x80808C, 0xACACB4); n = grain(32, 32, .35, 2); n[0] = 3; put("iron", n, I); n = grain(32, 24, .3, 1); n[0] = 2; put("black", n, I)
    n = np.zeros((8, 32), int) + 2; n[0] = 3; n[-1] = 0
    for c in range(3, 32, 8): n[3:5, c:c + 2] = 4; n[5, c:c + 2] = 1
    put("band", n, I)
    yy, xx = np.mgrid[0:32, 0:32]; r = np.hypot(xx - 15.5, yy - 15.5); n = np.clip(4 - (np.hypot(xx - 15.5, yy - 19) / 4.2 + R.rand(32, 32) * .7).astype(int), 0, 4); put("glass", n, (0xC8501C, 0xE87420, 0xFF9C34, 0xFFC858, 0xFFECA8)); P[64:96, 143:145, :3] = H(0x44444E); P[79:81, 128:160, :3] = H(0x44444E)
    n = np.zeros((16, 16), int) + 3; rr = np.hypot(np.arange(16)[None] - 7.5, np.arange(16)[:, None] - 7.5); n[rr > 6.3] = 1; n[rr > 7.4] = 0; put("clock", n, (0x6A4420, 0xD8A040, 0xE8D8B0, 0xFFF4DC)); P[67:73, 167:168, :3] = H(0x3A2A22); P[72:73, 167:172, :3] = H(0x3A2A22)
    for k in range(4): a = k * math.pi / 2; P[int(64 + 7.5 + 5.4 * math.sin(a)), int(160 + 7.5 + 5.4 * math.cos(a)), :3] = H(0x8A5A2A)
    n = np.zeros((32, 32), int) + 2 + (R.rand(32, 32) < .12) - (R.rand(32, 32) < .12); n[:, 6:9] += 1; n[:, 20:26] -= 1; put("copper", n, (0x7A3418, 0xA24E22, 0xC86E30, 0xE8984C, 0xFFC884))
    n = grain(32, 16, .7, 2); put("bark", n, (0x2A1A16, 0x3C261E, 0x523428, 0x6A4632, 0x845C40)); n = (rr / 1.7).astype(int); put("end", np.where(n >= 4, 4, n % 2), (0xE0B070, 0xC08A50, 0xC08A50, 0xC08A50, 0x4A2E22))
    n = np.zeros((16, 16), int) + 2; n[rr > 4.4] = 1; n[rr > 5.4] = 2; n[rr > 7.2] = 0; put("pale", n, (0xB8A890, 0x4A78A8, 0xF4ECDC)); n = np.zeros((16, 16), int) + 1; n[0:4] = 2; n[-3:] = 0; n[3:9, 3] = n[3:9, 7] = n[3:9, 11] = 3; put("loaf", n, (0x8A4E22, 0xBE7C38, 0xDCA050, 0xF4D494))
    n = np.zeros((16, 16), int) + 1; n[:, 0:4] = 2; n[:, -4:] = 0; put("wax", n, (0xD8C4A0, 0xF0E4C8, 0xFFFAEA)); n = np.zeros((16, 16), int) + 1 + (R.rand(16, 16) < .15) - (R.rand(16, 16) < .15); n[0:3] = 3; put("gold", n, (0x8A5420, 0xC8862E, 0xE8B04A, 0xFFDC84)); n = grain(32, 16, .4, 2); n[0:2] = 4; n[-1] = 0; put("clay", n, (0x7A3A28, 0x984C30, 0xB6623C, 0xCE7C4C, 0xE49C68))
    # coal: facets with hot seams; the seams once more alone, as light
    pts = R.rand(14, 2) * 32; d = np.stack([np.min([np.hypot(xx - px + a, yy - py + b) for a in (-32, 0, 32) for b in (-32, 0, 32)], 0) for px, py in pts]); o = np.sort(d, 0); seam = o[1] - o[0]; who = d.argmin(0)
    n = who % 3; put("coal", n, (0x2A2226, 0x3A2E30, 0x4C3C3A)); m = seam < 1.5; P[96:128, 128:160][m] = (*H(0xFF9434), 255); m = (seam >= 1.5) & (seam < 2.6); P[96:128, 128:160][m] = (*H(0xB03C18), 255)
    a = np.clip(1.15 - seam / 3.4, 0, 1); P[96:128, 160:192, :3] = 255; P[96:128, 160:192, 3] = (a * 255).astype(np.uint8)
    # earth, for the clods of the chimney: crumbs, darker pockets, small stones and a few roots
    g = np.random.RandomState(23); n = np.zeros((32, 32), int) + 2
    for _ in range(46): x, y = g.randint(0, 31, 2); n[y:y + g.randint(1, 4), x:x + g.randint(2, 5)] = g.choice([1, 1, 3])
    n += (g.rand(32, 32) < .10).astype(int) - (g.rand(32, 32) < .10); n[0] = 4
    put("earth", n, (0x3A281E, 0x523A2A, 0x6C4E38, 0x866448, 0xA07C5A))
    for _ in range(9): x, y = g.randint(1, 29, 2); P[96 + y:98 + y, 224 + x:226 + x, :3] = H(0x8C8480); P[97 + y, 224 + x:226 + x, :3] = H(0x625C5C)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_hearthguard.png"))

    # ---------------------------------------------------------------- the sigil: a wall of bricks with flames on it, hearth runes, and the kettle over the fire in the middle
    N = 1536; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda r, a: (k + math.cos(a) * r * k, k + math.sin(a) * r * k); T = math.tau
    def ring(r, w): D.ellipse([k - r * k, k - r * k, k + r * k, k + r * k], outline=255, width=int(w * k))
    def line(p, w): p = [tuple(map(float, q)) for q in p]; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in (p[0], p[-1])]
    def soft(p):
        """a smooth line through the points"""
        p = [np.array(q, float) for q in p]; e = [2 * p[0] - p[1], *p, 2 * p[-1] - p[-2]]; return [.5 * (2 * b + (c - a) * u + (2 * a - 5 * b + 4 * c - d) * u * u + (3 * b - a - 3 * c + d) * u ** 3) for a, b, c, d in zip(e, e[1:], e[2:], e[3:]) for u in np.linspace(0, 1, 9)]
    def tongue(at): line(soft([at(-.7, 0), at(-1, .28), at(-.55, .55), at(-.1, .78), at(-.12, 1)]), THIN); line(soft([at(-.12, 1), at(.5, .72), at(.62, .5), at(1, .3), at(.72, 0)]), THIN)
    THIN, FAT = .011, .017
    ring(.905, FAT); ring(.858, .008); ring(.812, FAT)
    for i in range(36): a = T * i / 36; line([C(.858, a), C(.902, a)], .009); a += T / 72; line([C(.815, a), C(.858, a)], .009)
    for i in range(12):                                         # twelve flames on the wall, a tall one and a small one by turns
        a = T * i / 12; h = .092 if i % 2 == 0 else .062; w = .062 if i % 2 == 0 else .042; tongue(lambda s, f: C(.905 + h * f, a + w * s))
    ring(.612, FAT); ring(.585, .008)
    RUNES = [[(0, 1, 0, -1), (0, -1, .5, -.4), (0, -.2, .5, .4)], [(-.4, 1, -.4, -1), (.4, 1, .4, -1), (-.4, -.2, .4, .3)], [(-.45, 1, 0, .2, .45, 1), (0, .2, 0, -1), (-.3, -.5, .3, -.5)], [(0, -1, .45, -.3, 0, .4, -.45, -.3, 0, -1), (0, .4, 0, 1)], [(-.45, -1, .45, -1), (0, -1, 0, 1), (-.45, .2, 0, .9, .45, .2)],
             [(-.4, 1, -.4, -.2, 0, -1, .4, -.2, .4, 1), (-.4, .2, .4, .2)], [(-.4, -1, .4, -.3, -.4, .3, .4, 1)], [(-.45, -1, .45, 1), (.45, -1, -.45, 1), (-.5, 0, -.25, 0)], [(-.45, .9, -.45, -.4, 0, -1), (.45, .9, .45, -.4, 0, -1), (0, 0, 0, .9)]]
    for i in range(18):
        a = T * (i + .5) / 18
        if i % 3 == 1:                                         # a small ember between two pairs of runes
            c = C(.712, a); r = .024 * k; D.ellipse([c[0] - r, c[1] - r, c[0] + r, c[1] + r], outline=255, width=int(.010 * k)); [line([C(.712 + s * .042, a), C(.712 + s * .066, a)], THIN) for s in (1, -1)]; continue
        for l in RUNES[(i * 5) % 9]: line([C(.712 - v * .058, a + u * .068) for u, v in zip(l[::2], l[1::2])], .013)
    # the middle: a house gable with a hearth in it, the kettle on its hook, three flames below, seen upright
    X = lambda x, y: (k + x * k, k - y * k)
    line([X(-.40, -.36), X(-.40, .10), X(0, .47), X(.40, .10), X(.40, -.36)], FAT); line([X(-.345, -.36), X(-.345, .075), X(0, .395), X(.345, .075), X(.345, -.36)], .009); line([X(-.46, -.36), X(.46, -.36)], FAT); line([X(.22, .27), X(.22, .42), X(.31, .42), X(.31, .185)], THIN)
    line([X(0, .39), X(0, .22), X(.03, .19)], THIN); th = [T * i / 24 for i in range(25)]
    line([X(.17 * math.cos(a), .01 + .115 * math.sin(a)) for a in th], .014); line([X(-.10, .10), X(-.115, .17), X(-.06, .215), X(.06, .215), X(.115, .17), X(.10, .10)], THIN); line([X(.155, .03), X(.225, .06), X(.265, .115)], .014); line([X(-.05, .125), X(.05, .125)], .02)
    for x, h, w in ((-.17, .15, .055), (0, .21, .07), (.17, .15, .055)): tongue(lambda s, f: X(x + w * s, -.345 + h * f))
    im = im.resize((256, 256), Image.LANCZOS); g = im.filter(ImageFilter.GaussianBlur(1.6)); a = np.clip(np.asarray(im, float) * 1.25 + np.asarray(g, float) * .35, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_hearthguard.png"))
