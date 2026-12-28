"""Paints the sheet of the solid things in Fenrir's second ten attacks (magic_kit_fenrirb.png, 256 x 256, pixel art): the end of the world in ice, black-blue sky, pale gold lightning.
  python3 fenrirb_paint_kit.py <folder of the picture>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"furn": (0, 0, 48, 48), "furw": (48, 0, 48, 48), "furs": (96, 0, 48, 48), "iron": (144, 0, 48, 48), "gold": (192, 0, 64, 48),
      "horn": (0, 48, 64, 48), "ice": (64, 48, 48, 48), "stone": (112, 48, 48, 48), "cloud": (160, 48, 48, 48), "snow": (208, 48, 48, 48),
      "grune": (0, 96, 128, 16), "srune": (0, 112, 128, 16), "star": (128, 96, 64, 64), "knot": (192, 96, 32, 48), "cloth": (224, 96, 32, 48),
      "ink": (0, 128, 16, 16), "tooth": (16, 128, 16, 32), "eyec": (32, 128, 16, 16), "eyes": (48, 128, 16, 16), "light": (64, 128, 16, 16), "pink": (80, 128, 16, 16), "edge": (96, 128, 32, 16),
      "leather": (0, 160, 48, 32), "wood": (48, 160, 80, 32), "sky": (128, 160, 64, 64), "frost": (192, 144, 64, 48), "bolt": (192, 192, 64, 64), "earth": (0, 192, 64, 48), "silver": (64, 192, 64, 48)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    def blobs(w, h, size, seed):
        """soft noise 0..1 that repeats"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def fur(seed, base):
        """hair that runs along v (v 0 = the tip): strands of their own length, light at the tips"""
        g = np.random.RandomState(seed); n = np.zeros((48, 48)) + base; yy, xx = np.mgrid[0:48, 0:48]
        for c in range(0, 48, 2): n[:, c:c + 2] += (g.rand() - .5) * 1.4
        for _ in range(70): x, y, l = g.randint(48), g.randint(48), g.randint(6, 16); s = (1, -1)[g.randint(2)]; n[np.arange(y, y + l) % 48, x] += s * (.7 + .5 * g.rand()); n[(y) % 48, x] += .8
        return n + (1 - yy / 47) * 1.5 - .75
    def cracks(n, seed, many, long_, up=1):
        g = np.random.RandomState(seed); h, w = n.shape
        for _ in range(many):
            x, y, a = g.rand() * w, g.rand() * h, g.rand() * 6.28
            for _ in range(g.randint(long_ // 2, long_)): n[int(y) % h, int(x) % w] = 0; n[(int(y) + 1) % h, int(x) % w] += up; a += (g.rand() - .5) * 1.0; x += math.cos(a); y += math.sin(a)
        return n
    def stars(name, seed, many):
        x, y, w, h = AT[name]; g = np.random.RandomState(seed)
        for i in range(many):
            a, b = g.randint(2, h - 2), g.randint(2, w - 2); c = H((0xBFE8FF, 0xFFFFFF, 0xFFE9B0, 0x7FB4F0)[i % 4]); P[y + a, x + b, :3] = c
            if i % 7 == 0: [P.__setitem__((y + a + p, x + b + q, slice(0, 3)), (c * .55 + H(0x24407C) * .45).astype(int)) for p, q in ((1, 0), (-1, 0), (0, 1), (0, -1))]
    put("furn", fur(3, 2.2), (0x0E1428, 0x18223E, 0x24325A, 0x344878, 0x4A639A, 0x7C97C8)); put("furw", fur(4, 3.0), (0x5A6CA0, 0x8496C4, 0xA8B8DC, 0xC8D4EC, 0xE4ECF8, 0xFFFFFF))
    put("furs", fur(5, 2.2), (0x3A1A12, 0x5E2C18, 0x8E461C, 0xC06A22, 0xE89838, 0xFFD070))
    n = 2 + (blobs(48, 48, 12, 11) - .5) * 2.6; g = np.random.RandomState(6)
    for _ in range(26): a, b = g.randint(1, 45), g.randint(1, 45); n[a:a + 2, b:b + 3] += .9; n[a + 2, b:b + 3] -= .9          # the hammer's dents
    put("iron", n, (0x14181F, 0x222833, 0x343C4A, 0x4A5566, 0x67758A, 0x93A3B8))
    AU = (0x6A4212, 0x94641E, 0xC08E30, 0xE2B64C, 0xF6DA82, 0xFFF4C4); n = 2.8 + (blobs(64, 48, 16, 51) - .5) * 2.4; n[::16] += 1; n[15::16] -= 1.2; put("gold", n, AU)
    # the old horn: growth rings across (v runs along the horn, 0 = the mouth), dark and pale streaks along it
    yy, xx = np.mgrid[0:48, 0:64]; n = 2.6 + (blobs(64, 48, 16, 21) - .5) * 2 + .9 * np.sin(yy * .9 + 1.2 * np.sin(xx * .2)) + np.where(yy > 34, -.7, 0); g = np.random.RandomState(8)
    for _ in range(26): x, y, l = g.randint(64), g.randint(48), g.randint(8, 26); n[np.arange(y, y + l) % 48, x] -= .9
    put("horn", n, (0x3E2C22, 0x634A36, 0x8C6E50, 0xB8986E, 0xDCC294, 0xF6E6C2))
    yy, xx = np.mgrid[0:48, 0:48]; n = np.zeros((48, 48))
    for c in range(0, 48, 8): n[:, c:c + 8] = (c // 8 * 7 % 3) * .7
    n += 3.7 - yy / 48 * 2.6 + (blobs(48, 48, 12, 6) - .5) * 2.2; n[(xx + yy // 2) % 16 == 0] += 1; put("ice", n, (0x10406E, 0x1C68A4, 0x3098D4, 0x5CC4F0, 0x9AE6FC, 0xD6F8FF, 0xFFFFFF))
    put("stone", cracks(2.4 + (blobs(48, 48, 12, 13) - .5) * 2.8, 5, 6, 18), (0x282C3A, 0x3E4454, 0x565E70, 0x727C8E, 0x929CAC, 0xB6C0CC))
    n = 2 + (blobs(48, 48, 24, 71) - .5) * 4.6; put("cloud", n, (0x10162C, 0x1C2646, 0x2C3A66, 0x40528A, 0x5C72AC, 0x8AA0CE))
    put("snow", 2.6 + (blobs(48, 48, 12, 72) - .5) * 3.2, (0xA6BCE0, 0xC4D6EE, 0xDCE9F8, 0xF0F7FF, 0xFFFFFF))
    # two bands of runes: cut into gold and into silver, a rail above and below
    R8 = [((0, 0, 0, 7), (0, 0, 4, 3), (4, 3, 0, 5)), ((0, 0, 0, 7), (0, 1, 4, 4), (0, 4, 4, 7)), ((2, 0, 2, 7), (0, 3, 2, 0), (4, 3, 2, 0)), ((0, 0, 0, 7), (4, 0, 4, 7), (0, 2, 4, 5)), ((0, 7, 2, 0), (2, 0, 4, 7)), ((4, 0, 0, 3), (0, 3, 4, 7)), ((0, 0, 4, 7), (4, 0, 0, 7)), ((0, 0, 0, 7), (0, 0, 4, 0), (0, 3, 3, 3)), ((2, 0, 2, 7), (0, 2, 4, 5)), ((0, 0, 4, 3), (4, 3, 0, 7), (0, 0, 0, 7))]
    for name, ramp, dark, hot in (("grune", AU, 0x4A2A08, 0xFFF9DC), ("srune", (0x3C465C, 0x5E6A84, 0x8894AE, 0xB2BED2, 0xD8E2EE, 0xFFFFFF), 0x16304C, 0xAEF0FF)):
        n = 3 + (blobs(128, 16, 8, 31) - .5) * 1.6; n[0] = 5; n[1] = 1; n[14] = 4; n[15] = 0; put(name, n, ramp); x, y, *_ = AT[name]
        for i in range(16):
            for a, b, c, d in R8[(i * 7) % 10]:
                for k in np.linspace(0, 1, 12): u, v = int(round(a + (c - a) * k)), int(round(b + (d - b) * k)); P[y + 4 + v, x + 2 + 8 * i + u, :3] = H(dark); 
    put("star", 1.4 + (blobs(64, 64, 32, 81) - .5) * 3.6, (0x050816, 0x0A1026, 0x121C3C, 0x1C2C58, 0x2A4078)); stars("star", 9, 74)
    n = cracks(2.6 + (blobs(32, 48, 8, 33) - .5) * 1.4, 3, 1, 8); put("knot", n, (0x282C3A, 0x3E4454, 0x565E70, 0x727C8E, 0x929CAC, 0xB6C0CC)); x, y, *_ = AT["knot"]          # two bands that cross, cut into the stone
    for i in range(48):
        for s in (0, 1):
            c = 15.5 + 9 * math.sin(i * math.pi / 12 + s * math.pi); over = (i // 12 + s) % 2 == 0
            for u in range(-3, 4):
                if over or abs(9 * math.sin(i * math.pi / 12)) > 4: P[y + i, x + int(c + u) % 32, :3] = H(0x282C3A if abs(u) == 3 else 0xB6C0CC if u == -2 else 0x8690A2)
    n = 2.5 + (blobs(32, 48, 8, 41) - .5) * 1.8; n[:, ::6] -= 1; n[:6] += 2.2; n[40:] += 1.4; put("cloth", n, (0x14264E, 0x20407A, 0x3460A6, 0x5E94D0, 0xA6D8F4, 0xF0FCFF))
    put("ink", (blobs(16, 16, 8, 3) > .55) * 1., (0x080A14, 0x181420)); yy, xx = np.mgrid[0:32, 0:16]; put("tooth", 3.4 - yy / 12 + (blobs(16, 32, 4, 4) - .5) * 1.4, (0xC8C0B4, 0xE8E2D8, 0xF8F4EE, 0xFFFFFF, 0xFFFFFF)); put("pink", 1 + (blobs(16, 16, 4, 5) - .5) * 2, (0x6A2430, 0x9A3C48, 0xC25C64))
    yy, xx = np.mgrid[0:16, 0:16]; r = np.hypot(xx - 7.5, yy - 7.5); put("eyec", 5 - r / 1.6, (0x1866B8, 0x2EA4EC, 0x6CE4FF, 0xC8FAFF, 0xFFFFFF)); put("eyes", 5 - r / 1.6, (0xC04808, 0xF08A18, 0xFFC040, 0xFFEE9C, 0xFFFFFF)); put("light", np.zeros((16, 16)), (0xFFFFFF,))
    yy, xx = np.mgrid[0:16, 0:32]; put("edge", 4.2 - yy / 5 + (blobs(32, 16, 4, 7) - .5) * 1.6, (0x5A6880, 0x8492AC, 0xB0BED2, 0xDCE6F2, 0xFFFFFF))
    n = 2 + (blobs(48, 32, 6, 61) - .5) * 2; n[::5] -= 1.4; n[1::5] += .8; put("leather", n, (0x120E1C, 0x221A30, 0x362A48, 0x4E3E62, 0x6C587E))
    n = 2.2 + (blobs(80, 32, 8, 62) - .5) * 1.4; g = np.random.RandomState(12)
    for r_ in range(0, 32, 2): n[r_:r_ + 2] += (g.rand() - .5) * 1.6
    put("wood", n, (0x1C1418, 0x322228, 0x4C343A, 0x6A4C4C, 0x8C6A62))
    put("sky", cracks(1.8 + (blobs(64, 64, 32, 83) - .5) * 3.4, 17, 5, 26, 2.2), (0x0A1430, 0x122450, 0x1C3A78, 0x2C58A4, 0x4C86D0, 0x9CD4F8)); stars("sky", 19, 40)
    n = 2.2 + (blobs(64, 48, 24, 91) - .5) * 5; put("frost", n, (0x1C3A78, 0x3466AC, 0x68A4DC, 0xA8DAF6, 0xE0F6FF, 0xFFFFFF))
    yy, xx = np.mgrid[0:64, 0:64]; n = 2.6 + (blobs(64, 64, 16, 92) - .5) * 3 + .8 * np.sin(xx * .8 + 2 * np.sin(yy * .12)); put("bolt", n, (0x8A5A14, 0xC48A26, 0xECBC4A, 0xFFE28A, 0xFFF6CC, 0xFFFFFF))
    put("earth", 2 + (blobs(64, 48, 8, 93) - .5) * 4, (0x241C22, 0x3A2C2C, 0x54403A, 0x6E564A, 0x8A7060)); n = 3 + (blobs(64, 48, 16, 94) - .5) * 2.4; n[::12] += 1; n[11::12] -= 1.4; put("silver", n, (0x3C465C, 0x5E6A84, 0x8894AE, 0xB2BED2, 0xD8E2EE, 0xFFFFFF))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_fenrirb.png"))
