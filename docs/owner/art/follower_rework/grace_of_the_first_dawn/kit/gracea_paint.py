"""Paints magic_kit_gracea.png (256x256): the sheet of the solid things of Grace of the First Dawn's first eleven attacks. Pixel pictures in a few flat tones each.   python3 gracea_paint.py <out.png>"""
import math, sys
import numpy as np
from PIL import Image
# name: x, y, w, h (v 0 = top)
AT = {"stem": (0, 0, 256, 10), "silk": (0, 10, 256, 40), "sky": (0, 50, 128, 48), "pad": (128, 50, 48, 48), "stone": (176, 50, 32, 32), "cut": (208, 50, 32, 32), "gold": (240, 50, 16, 16), "dark": (240, 66, 16, 16), "sun": (176, 82, 32, 16), "wick": (208, 82, 16, 16), "lamp": (224, 82, 16, 16), "vein": (240, 82, 16, 16),
      "sepal": (0, 98, 32, 64), "petal": (32, 98, 32, 64), "feather": (64, 98, 24, 64), "koi": (88, 98, 40, 64), "willow": (128, 98, 40, 64), "root": (168, 98, 32, 64), "bud": (200, 98, 32, 64), "blade": (232, 98, 8, 64), "reed": (240, 98, 8, 64), "cattail": (248, 98, 8, 64),
      "leaf": (0, 162, 32, 32), "cloud": (32, 162, 32, 32), "fin": (64, 162, 24, 24), "roof": (88, 162, 32, 32), "lily": (120, 162, 24, 40), "down": (144, 162, 24, 40), "roll": (168, 162, 24, 24), "heart": (192, 162, 24, 24)}
C = lambda h: np.array([h >> 16 & 255, h >> 8 & 255, h & 255], float)
def ramp(k, *cols):
    k = np.clip(k, 0, .9999) * len(cols); return np.stack([C(c) for c in cols])[k.astype(int)]
def main(out):
    img = np.zeros((256, 256, 4)); rng = np.random.default_rng(7)
    def cell(n): x, y, w, h = AT[n]; v, u = np.mgrid[0:h, 0:w]; return (slice(y, y + h), slice(x, x + w)), (u + .5) / w, (v + .5) / h, u, v
    def put(n, rgb, a=None): s = cell(n)[0]; img[s][..., :3] = rgb; img[s][..., 3] = 255 if a is None else np.where(a, 255, 0)
    speck = lambda shape, k: rng.random(shape) * k - k / 2
    # bark of the lotus stalk, runs along u: green, with little thorns
    s, u, v, U, V_ = cell("stem"); c = ramp(.5 + .32 * np.sin(v * 6.28 + .6) + speck(u.shape, .22), 0x2F6B4A, 0x3E8357, 0x57A06A, 0x7BBB7E); c[(U % 16 == 5) & (V_ % 5 == 2)] = C(0xD9E8B0); put("stem", c)
    # silk: warm white, a gold hem at both sides, an embroidered border of lotus flowers and a row of beads (32 pixels a repeat)
    s, u, v, U, V_ = cell("silk"); H = 40; d = np.minimum(V_, H - 1 - V_); sheen = .5 + .5 * np.sin(U * math.tau / 64 + V_ * .25); c = ramp(.35 + .6 * sheen, 0xF2B9C0, 0xF9D0D0, 0xFFE6E0, 0xFFF4EA)
    c[d <= 1] = C(0xD79A3A); c[d == 0] = C(0xF4CE72); c[d == 2] = C(0xC0506E)
    band = (d >= 3) & (d <= 13); c[band] = ramp((.4 + .5 * sheen)[band], 0xB8486C, 0xCB5C7C, 0xD8708C); c[d == 14] = C(0xF4CE72)
    X = (U % 32) - 15.5
    for (cx, wide, high, lean, col) in ((0, 2.6, 8.5, 0, 0xFFF6E4), (0, 2.4, 7.5, .75, 0xFFD9D2), (0, 2.4, 7.5, -.75, 0xFFD9D2), (0, 2.0, 6.0, 1.55, 0xF9B9BE), (0, 2.0, 6.0, -1.55, 0xF9B9BE)):      # a lotus of five petals seen from the side
        y = (d - 3.4); x = X - lean * y; f = np.clip(y / high, 0, 1); m = band & (y >= 0) & (y < high) & (np.abs(x) < wide * np.sin(math.pi * np.clip(f * .8 + .15, 0, 1))); c[m & ~((np.abs(x) < .6) & (f > .3))] = C(col); c[m & (np.abs(x) < .6) & (f > .3) & (lean == 0)] = C(0xF4CE72)
    c[band & (np.abs(np.abs(X) - 14) < 1.6) & (np.abs(d - 7) < 1.6)] = C(0xF4CE72); c[(np.abs(V_ - 19.5) < 1.1) & (U % 8 < 2)] = C(0xEFC46A); put("silk", c)
    # a strip of dawn sky: blue on top, lilac, rose, gold at the bottom, in bands, with small lit clouds
    s, u, v, U, V_ = cell("sky"); w = v + .02 * np.sin(u * 19) + speck(u.shape, .03); c = ramp(w, 0x3E5FA8, 0x5A78BE, 0x7F8CCB, 0xA996CE, 0xCF9BC4, 0xEE9FB0, 0xFBAE98, 0xFFC583, 0xFFDD88, 0xFFF0B4)
    for k in range(26):
        cx, cy, l = rng.random() * 128, 5 + rng.random() * 34, 5 + rng.random() * 11; x = (U - cx + 64) % 128 - 64; e = (x / l) ** 2 + ((V_ - cy) / 1.6) ** 2; c[e < 1] = C(0xFFD9CF if cy < 24 else 0xFFEFC8); c[(e < 1) & (V_ > cy)] = C(0xF0A0AE if cy < 24 else 0xFFC480)
    put("sky", c)
    # a lily pad from above
    s, u, v, U, V_ = cell("pad"); x, y = u * 2 - 1, v * 2 - 1; r = np.hypot(x, y); a = np.arctan2(y, x); vein = np.abs(np.sin(a * 6.5)) < .10 + .06 * r; c = ramp(.25 + .5 * r + speck(u.shape, .16), 0x2C7A5C, 0x3B9068, 0x52A874, 0x74BF80); c[vein & (r > .08)] = C(0xA9DC98); c[r > .90] = C(0xD98A8E); c[r > .96] = C(0xF1B6A6); c[r < .10] = C(0xD6EDB0); put("pad", c)
    s, u, v, U, V_ = cell("stone"); n = np.zeros(u.shape)
    for k in range(9): n += np.sin((u * rng.integers(1, 5) + v * rng.integers(1, 5) + rng.random()) * 6.28) / 9
    c = ramp(.5 + 1.1 * n + speck(u.shape, .25), 0x7C7C92, 0x90909F, 0xA7A5AE, 0xBFB9BB); c[(v < .22 + .1 * np.sin(u * 14)) & (speck(u.shape, 1) > -.15)] = C(0x7FA878); put("stone", c)
    # a lotus root cut through: nine holes
    s, u, v, U, V_ = cell("cut"); x, y = u * 2 - 1, v * 2 - 1; r = np.hypot(x, y); c = ramp(.3 + .5 * r + speck(u.shape, .1), 0xFFF6E2, 0xFBEBD0, 0xF0D8B6); c[r > .86] = C(0xC79A72); holes = [(0, 0, .13)] + [(.56 * math.cos(k * math.tau / 8), .56 * math.sin(k * math.tau / 8), .19 if k % 2 else .15) for k in range(8)]
    for hx, hy, hr in holes: e = np.hypot(x - hx, y - hy); c[e < hr + .07] = C(0xD9B48C); c[e < hr] = C(0x5A3A3E)
    put("cut", c)
    s, u, v, U, V_ = cell("gold"); c = ramp(.5 + .4 * np.sin((u + v) * 6.28) + speck(u.shape, .3), 0xB9812E, 0xDCA63F, 0xF2C75E, 0xFFE59A); put("gold", c)
    s, u, v, U, V_ = cell("dark"); put("dark", ramp(.5 + speck(u.shape, .8), 0x0E1230, 0x141A3C, 0x1B2348))
    s, u, v, U, V_ = cell("sun"); put("sun", ramp(v + speck(u.shape, .12), 0xFFF9DC, 0xFFEFAE, 0xFFE07A, 0xFFC852))
    s, u, v, U, V_ = cell("wick"); r = np.hypot(u - .5, v - .6); put("wick", ramp(r * 1.7, 0xFFFFF0, 0xFFEFAE, 0xFFC95A, 0xF79A3C))
    s, u, v, U, V_ = cell("lamp"); c = ramp(np.hypot(u - .5, v - .5) * 1.5, 0xFFF4C4, 0xFFD877, 0xF5A848); c[(U % 5 == 2) | (V_ % 8 == 3)] = C(0x1B2348); put("lamp", c)
    s, u, v, U, V_ = cell("vein"); put("vein", ramp(v, 0xFFE59A, 0xF2C75E))
    # the golden sepal: thick veins that run up from the root and meet in the point
    s, u, v, U, V_ = cell("sepal"); x = np.abs(u * 2 - 1); up = 1 - v; c = ramp(.30 + .45 * up + .22 * (1 - x) + speck(u.shape, .10), 0xA66A24, 0xC4852F, 0xDCA244, 0xEDBB5C, 0xF9D47E, 0xFFE8A8)
    for k in (0, .34, .68): line = np.abs(x - k * np.sqrt(np.clip(1.15 - up, 0, 1))) < .035 + .02 * (k == 0); c[line] = C(0xFFF0BE); c[np.abs(x - k * np.sqrt(np.clip(1.15 - up, 0, 1)) - .10) < .035] *= .86
    c[(np.abs((up * 9 + x * 2.2) % 1) < .10) & (x > .08)] *= .92; c[x > .93] = C(0xFFF0BE); put("sepal", c)
    # rose petals: pale foot, deep tip, fine lines
    for n, cols in (("petal", (0xFFF3E2, 0xFFE4DA, 0xFCCBCB, 0xF5A9B8, 0xEA87A2, 0xD9698E)), ("bud", (0xE8F0C4, 0xFFF1E4, 0xFFDDD8, 0xF9B9C2, 0xEE8FA8, 0xD96C90)), ("lily", (0xFFF8E6, 0xFFEFE8, 0xFFDFE2, 0xFFC6D2, 0xF6A6BE))):
        s, u, v, U, V_ = cell(n); x = np.abs(u * 2 - 1); up = 1 - v; c = ramp(up * .92 + .10 * x + speck(u.shape, .07), *cols); c[np.abs((x * 4.2 * (1.1 - .5 * up)) % 1 - .5) < .09] *= .94; c[x < .05] = c[x < .05] * .5 + C(0xFFF6EA) * .5; c[x > .93] = c[x > .93] * .4 + C(0xFFF6EA) * .6; put(n, c)
    # one long wing feather: the shaft in the middle, barbs that lean up, a few splits cut out at the edge
    for n in ("feather", "down"):
        s, u, v, U, V_ = cell(n); x = u * 2 - 1; up = 1 - v; ax = np.abs(x); b = (V_ + ax * 9) % 4; c = ramp(.42 + .45 * (b / 4) + .12 * (1 - ax), 0xE7C6CC, 0xF4DCDC, 0xFFF0EA, 0xFFFCF6); c[up > .80] = c[up > .80] * .75 + C(0xF9C983) * .25; c[ax < .07] = C(0xF1CD84)
        wide = np.where(up < .12, .35 + up * 5, np.where(up > .72, np.sqrt(np.clip(1 - ((up - .72) / .29) ** 2, 0, 1)), .95)) if n == "feather" else .55 + .45 * np.sin(up * 9.5 + ax) ** 2; a = ax < wide
        if n == "feather":
            for y0, sd in ((.30, 1), (.52, -1), (.64, 1), (.43, -1)): a &= ~((x * sd > .42) & (np.abs(up - y0 - (ax - .5) * .10) < .016))
        put(n, c, a | (ax < .07))
    # koi: warm white with rose and gold patches, scales; v runs from nose (top) to tail
    s, u, v, U, V_ = cell("koi"); back = .5 + .5 * np.cos((u - .5) * math.tau); c = ramp(.25 + .7 * back + speck(u.shape, .05), 0xFFE6B8, 0xFFF1D6, 0xFFF9EC); p = np.sin(v * 15 + 2 * np.sin(u * 6.28)) + .8 * np.sin(u * 12.6 + v * 6) + 1.1 * back - .55; c[p > .55] = C(0xF2768A); c[p > 1.1] = C(0xE8566F); c[(p <= .55) & (p > .40)] = C(0xFFC36A); c[((U + (V_ // 3 % 2) * 2) % 4 == 0) & (V_ % 3 == 0) & (v > .22)] *= .90
    for cx in (.30, .70): e = np.hypot((U + .5) / 40 - cx, ((V_ + .5) / 64 - .105) * 1.6); c[e < .060] = C(0xFFE9A8); c[e < .036] = C(0x2A2140)
    put("koi", c)
    # the hanging strands of a willow, black against the night, cut out; a little moonlight at the leaf edges
    s, u, v, U, V_ = cell("willow"); a = np.zeros(u.shape, bool); lit = a.copy()
    for k in range(11):
        cx = 1.8 + 3.6 * k; l = 64 * (.55 + .45 * rng.random()); sway = cx + 1.1 * np.sin(V_ * .09 + k * 1.7); a |= (np.abs(U - sway) < 1.3 * np.clip((l - V_) / 14, .35, 1)) & (V_ < l); a |= V_ < 16 + 5 * np.sin(U * .7 + 1); lit |= (np.abs(U - sway + 1) < .5) & (V_ < l - 6) & (np.sin(V_ * .33 + k * 2) > .55)
    c = ramp(.5 + .3 * np.sin(U * 1.75) + speck(u.shape, .25), 0x10152F, 0x161D40, 0x1E2850); c[lit] = C(0x3A4C88); put("willow", c, a)
    # skin of the lotus root: pale, rings and pores; u goes round, v along
    s, u, v, U, V_ = cell("root"); c = ramp(.45 + .28 * np.sin(u * 6.28) + speck(u.shape, .20) + .12 * np.sin(v * 25), 0xC7A07C, 0xDDBE98, 0xEFD8B6, 0xFBECD2); pore = (rng.random(u.shape) > .955); c[pore] = C(0x9A7258); c[V_ % 16 == 0] = C(0xA67C5E); c[V_ % 16 == 1] = C(0xB98F6C); put("root", c)
    s, u, v, U, V_ = cell("blade"); put("blade", ramp((1 - v) * .95 + speck(u.shape, .1), 0x2F6B4A, 0x4C9460, 0x7DBB74, 0xBFDD8E, 0xF4E6A0))
    s, u, v, U, V_ = cell("reed"); put("reed", ramp((1 - v) * .95 + speck(u.shape, .1), 0x3A7A58, 0x4F9466, 0x74B07A, 0x9CCB8E))
    s, u, v, U, V_ = cell("cattail"); put("cattail", ramp(.5 + .4 * np.sin(u * 6.28) + speck(u.shape, .3), 0x6B3B34, 0x8A5040, 0xA96A4C))
    s, u, v, U, V_ = cell("leaf"); x = np.abs(u * 2 - 1); c = ramp(.3 + .35 * (1 - v) + .25 * (1 - x) + speck(u.shape, .1), 0x2C7A5C, 0x3F946A, 0x5DB07A, 0x8CCB8C); c[(np.abs((v * 6 + x * 1.6) % 1 - .5) < .10) | (x < .06)] = C(0xB9E29C); put("leaf", c)
    s, u, v, U, V_ = cell("cloud"); put("cloud", ramp(v + .05 * np.sin(u * 12) + speck(u.shape, .06), 0xFFFAF2, 0xFFEAE4, 0xFDD0D2, 0xF6B2BE, 0xFFC78E, 0xFFDF96))
    s, u, v, U, V_ = cell("fin"); c = ramp((1 - v) * .9, 0xFFC98A, 0xFFDDB8, 0xFFF0DE); c[(U % 4) == 1] = C(0xF59AA0); put("fin", c, v > .12 + .10 * np.abs(np.sin(u * 9.4)))
    s, u, v, U, V_ = cell("roof"); c = ramp(.4 + speck(u.shape, .5), 0x0F1533, 0x161E44, 0x202B58); c[(U % 6 == 0)] = C(0x2C3A72); c[V_ >= 30] = C(0x5068B0); put("roof", c)
    s, u, v, U, V_ = cell("roll"); x, y = u * 2 - 1, v * 2 - 1; r = np.hypot(x, y); a = np.arctan2(y, x) / math.tau; w = (r * 5 - a) % 1; c = ramp(w, 0xFFF4EA, 0xF9D0D0, 0xCB5C7C, 0xF4CE72); c[r < .16] = C(0xF2C75E); put("roll", c)
    s, u, v, U, V_ = cell("heart"); x, y = u * 2 - 1, v * 2 - 1; r = np.hypot(x, y); c = ramp(r + speck(u.shape, .1), 0xFFE07A, 0xF9C95A, 0xE9A640); c[(np.abs(np.sin(np.arctan2(y, x) * 5)) < .3) & (r > .4)] = C(0xFFF6D2); put("heart", c)
    Image.fromarray(np.clip(img, 0, 255).round().astype(np.uint8), "RGBA").save(out)
if __name__ == "__main__": main(sys.argv[1])
