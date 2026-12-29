"""Paints the sheet of the solid things of Fenrir's nine smaller attacks (magic_kit_fenrira.png, 256 x 256, pixel art): fur, storm hide, blue-black ice, frost, Gleipnir's gold and its runes, moon-lit rock, torn earth.
  python3 paint_kit_fenrira.py <magic_kit_fenrira.png to write>"""
import sys
import numpy as np
from PIL import Image
AT = {"fur": (0, 0, 48, 48), "furmid": (48, 0, 48, 48), "furdark": (96, 0, 48, 48), "storm": (144, 0, 64, 64), "hot": (208, 0, 24, 24), "ink": (232, 0, 24, 24), "tooth": (208, 24, 24, 24), "volt": (232, 24, 24, 24), "eye": (208, 48, 16, 16), "light": (224, 48, 16, 16), "tongue": (240, 48, 16, 16),
      "crys": (0, 48, 48, 64), "frost": (48, 48, 48, 48), "gold": (96, 48, 48, 48), "rune": (144, 64, 64, 16), "goldd": (144, 80, 48, 24), "pad": (208, 64, 24, 24), "claw": (232, 64, 24, 48), "iced": (48, 96, 64, 48), "rock": (112, 104, 64, 64), "snow": (176, 112, 48, 48),
      "earth": (0, 144, 48, 48), "turf": (48, 144, 48, 48), "ghost": (176, 160, 48, 48), "furrow": (0, 192, 64, 64), "stormface": (64, 192, 48, 48)}
GOLD = (0x5A3410, 0x8A561C, 0xBC822C, 0xE4AE44, 0xF8D474, 0xFFF2B8); FUR = (0x5E6AA8, 0x8E9CD6, 0xB4C0E8, 0xD4DEF6, 0xEAF0FC, 0xFFFFFF); STORM = (0x141838, 0x20285A, 0x323C7C, 0x4A56A0, 0x6E7CC4, 0x9CAAE6)
ICE = (0x050B1E, 0x0A1838, 0x12305E, 0x1E5490, 0x3C8ECC, 0x8AD4F4, 0xE8FBFF); EARTH = (0x2E1E16, 0x452F22, 0x5E4230, 0x7A583E, 0x967050)
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    def dots(n, mask, c): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(c)
    def blobs(w, h, size, seed):
        """soft noise 0..1 that repeats"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def locks(w, h, seed, base, tip=1.6):
        """hair that runs along v: strands of uneven width, dark between them, paler towards the tip (v 0)"""
        g = np.random.RandomState(seed); n = np.zeros((h, w)) + base; x = 0
        while x < w:
            k = g.randint(4, 7); tone = (g.rand() - .5) * .9; n[:, x:x + k] += tone; n[:, x] -= 1.5; n[:, min(w - 1, x + 1)] -= .6
            if x + k - 2 < w: n[:, x + k - 2] += .8
            x += k
        return n + tip * (.5 - np.arange(h)[:, None] / h) + (blobs(w, h, 12, seed + 1) - .5) * 1.3
    put("fur", locks(48, 48, 3, 3.4), FUR); put("furmid", locks(48, 48, 5, 2.2, 2.2), (0x2E3768, 0x46508E, 0x626EB0, 0x8390CC, 0xA4B0E0)); put("furdark", locks(48, 48, 7, 2.0, 1.4), (0x0E1226, 0x161C3A, 0x20284E, 0x2E3866, 0x424E86))
    put("ghost", locks(48, 48, 9, 2.6, 2.4), (0x1C5E7A, 0x2A9298, 0x4CC8B0, 0x86EACC, 0xC4FBE4, 0xF2FFF8))
    # storm hide: heaps of cloud, bright on their upper rims, and thin veins of lightning
    for n, seed in (("storm", 21), ("stormface", 27)):
        x, y, w, h = AT[n]; b = blobs(w, h, 16, seed); rim = np.clip((b - np.roll(b, 2, 0)) * 9, -1.2, 1.6); put(n, 1.9 + (b - .5) * 3.2 + rim, STORM); v = blobs(w, h, 32, seed + 2); m = (np.abs(v - .52) < .013) & (blobs(w, h, 16, seed + 3) > .5); dots(n, np.roll(m, 1, 1) | np.roll(m, -1, 1), 0x5A86E0); dots(n, m, 0xE2FBFF)
    yy, xx = np.mgrid[0:24, 0:24]; put("hot", 5 - yy / 5 + (blobs(24, 24, 6, 31) - .5) * 1.4, (0xBC822C, 0xF0B040, 0xFFE27A, 0xFFF8D0, 0xFFFFFF)); put("ink", 1 + (blobs(24, 24, 6, 33) - .5) * 2, (0x05060E, 0x0C1020, 0x1A2036)); put("tooth", 2.6 - yy / 12 + (blobs(24, 24, 6, 34) - .5), (0xAEBCD8, 0xDCE6F6, 0xFFFFFF)); put("volt", 4.4 - yy / 6 + (blobs(24, 24, 6, 35) - .5), (0x5AA8F0, 0x9AE0FF, 0xFFF0A8, 0xFFFBE0, 0xFFFFFF))
    put("tongue", 1.4 + (blobs(16, 16, 6, 36) - .5) * 2, (0x5C1C34, 0x92304E, 0xC25670)); put("pad", 1.2 + (blobs(24, 24, 6, 37) - .5) * 2, (0x141428, 0x26243C, 0x3C3652)); yy, xx = np.mgrid[0:48, 0:24]; put("claw", 4.6 - yy / 48 * 4.6 + (xx % 8 == 3) * .8 + (blobs(24, 48, 12, 38) - .5), (0x1C2C58, 0x3C6EB0, 0x86C8EE, 0xD8F2FF, 0xFFFFFF))
    yy, xx = np.mgrid[0:16, 0:16]; r = np.hypot(xx - 7.5, yy - 7.5); put("eye", 5 - r / 1.6, (0x1C78C8, 0x3AB4F0, 0x7CECFF, 0xD8FCFF, 0xFFFFFF)); put("light", np.zeros((16, 16)), (0xFFFFFF,))
    # ice: long facets, almost black at the foot, white along the edges and at the tip (v 0)
    yy, xx = np.mgrid[0:64, 0:48]; n = 3.9 - yy / 64 * 3.2 + ((xx // 8) * 7 % 3) * .55 + (blobs(48, 64, 16, 41) - .5) * 1.8; n[xx % 8 == 0] = 6; n[(xx % 8 == 1) & (yy < 40)] += 1; n[(xx + yy // 2) % 19 == 0] += 1; put("crys", n, ICE)
    b = blobs(64, 48, 16, 43); yy, xx = np.mgrid[0:48, 0:64]; n = 1.5 + (b - .5) * 2.6 + 1.6 * (1 - yy / 48); put("iced", n, ICE); v = blobs(64, 48, 24, 44); dots("iced", np.abs(v - .5) < .016, 0xC8F0FF); dots("iced", np.abs(v.T[:48, :48].repeat(2, 1)[:, :64] - .62) < .01, 0x8AD4F4)
    put("frost", locks(48, 48, 13, 2.7, 2.2), (0x7C9CD2, 0xA8C6EA, 0xCFE4F8, 0xECF6FF, 0xFFFFFF)); put("snow", 2.6 + (blobs(48, 48, 8, 45) - .5) * 2.6, (0x9CB4DC, 0xBCD0EC, 0xDCE9F8, 0xF2F8FF, 0xFFFFFF))
    # Gleipnir: worn gold with hammered marks, bright scratches and dark pits
    n = 2.8 + (blobs(48, 48, 12, 51) - .5) * 2.2; g = np.random.RandomState(5); n[g.rand(48, 48) > .97] += 1.5; n[g.rand(48, 48) < .03] -= 1.6; put("gold", n, GOLD); put("goldd", 1.6 + (blobs(48, 24, 8, 52) - .5) * 2.2, GOLD)
    # eight runes, white on clear, for the light in the carving
    x, y, w, h = AT["rune"]; R = ("4,2 4,13|4,3 9,6|4,7 9,10", "3,2 3,13|3,2 9,8|9,2 9,13", "6,2 6,13|2,6 6,2|10,6 6,2", "3,2 3,13|3,3 8,6|8,6 3,9", "3,2 9,13|9,2 3,13", "3,2 3,13|3,7 9,2|3,7 9,13", "6,2 2,7|2,7 6,12|6,2 10,7|10,7 6,12", "3,13 3,5|3,5 6,2|6,2 9,5|9,5 9,13")
    from PIL import ImageDraw
    im = Image.new("L", (w, h)); D = ImageDraw.Draw(im)
    for i, s in enumerate(R):
        for l in s.split("|"): a, b = (tuple(int(c) for c in q.split(",")) for q in l.split()); D.line([(a[0] * .6 + i * 8, a[1]), (b[0] * .6 + i * 8, b[1])], 255, 1)
    P[y:y + h, x:x + w, :3] = 255; P[y:y + h, x:x + w, 3] = np.array(im)
    n = 2.4 + (blobs(64, 64, 16, 61) - .5) * 3.4; b = blobs(64, 64, 16, 61); n += np.clip((b - np.roll(b, 2, 0)) * 7, -1, 1.4); put("rock", n, (0x1A1F3A, 0x2A3254, 0x3F4A70, 0x5A688F, 0x7F8EB2, 0xAAB8D4))
    put("earth", 2 + (blobs(48, 48, 6, 62) - .5) * 3.4, EARTH); put("turf", 2 + (blobs(48, 48, 4, 63) - .5) * 4, (0x3E6A26, 0x4E7E2E, 0x5F9238, 0x72A644, 0x88BA54))
    # a furrow seen across (u): torn turf at both sides, a lip of earth, the dark cut in the middle; it repeats along v
    yy, xx = np.mgrid[0:64, 0:64]; u = np.abs(xx - 31.5) / 32; n = 2.4 + (blobs(64, 64, 8, 64) - .5) * 2.6 - np.clip((.36 - u) * 9, 0, 2.6) + np.exp(-((u - .55) / .16) ** 2) * 1.1; put("furrow", n, EARTH); e = u + (blobs(64, 64, 8, 65) - .5) * .3; t = blobs(64, 64, 4, 66); dots("furrow", (e > .84) & (t > .5), 0x5F9238); dots("furrow", (e > .84) & (t <= .5), 0x4E7E2E)
    # hair, cloud and ice can burn away along their picture (Props.thing's gone): a fine height in the alpha; the colour makes up for what the shader darkens there
    for i, n in enumerate(("fur", "furmid", "furdark", "storm", "stormface", "frost", "ghost", "crys", "iced", "claw", "snow", "volt", "tooth")):
        x, y, w, h = AT[n]; a = 176 + 79 * blobs(w, h, 6 if min(w, h) > 24 else 4, 90 + i); c = P[y:y + h, x:x + w]; c[..., :3] = np.minimum(255, c[..., :3] / (.35 + .65 * a / 255)[..., None]); c[..., 3] = a
    Image.fromarray(P).save(sys.argv[1])
