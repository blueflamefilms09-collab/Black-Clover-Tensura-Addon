"""Paints the two pictures of the Clockwork Golem's newer attacks: the sheet of its solid things (magic_kit_clock.png, 256 x 256, pixel art) and its casting sigil (magic_sign_clock.png, white on clear).
  python3 paint_kit_clock.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"brass": (0, 0, 48, 48), "plate": (48, 0, 48, 48), "copper": (96, 0, 48, 48), "steel": (144, 0, 48, 48), "iron": (192, 0, 48, 48), "amber": (240, 0, 16, 48),
      "dial": (0, 48, 96, 96), "wood": (96, 48, 48, 48), "roof": (144, 48, 48, 48), "stone": (192, 48, 64, 48),
      "brick": (96, 96, 48, 48), "gauge": (144, 96, 48, 48), "window": (192, 96, 32, 48), "crimson": (224, 96, 32, 48),
      "horn": (0, 144, 48, 48), "bronze": (48, 144, 48, 48), "band": (96, 144, 96, 16), "belt": (96, 160, 96, 16), "door": (192, 144, 48, 64), "white": (240, 144, 16, 16), "dark": (240, 160, 16, 48),
      "slate": (96, 176, 96, 48), "face": (0, 192, 64, 64), "rope": (64, 192, 32, 64), "rib": (96, 224, 96, 32), "hoop": (192, 208, 64, 16), "tooth": (192, 224, 64, 32)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    BRASS = (0x4E2F10, 0x74491A, 0x9C6A24, 0xC08C32, 0xDCAE48, 0xF2CE6E, 0xFFECAA); COPPER = (0x4A1E10, 0x6E3018, 0x964824, 0xBA6434, 0xD6854C, 0xEEA96E, 0xFFD2A0); STEEL = (0x2E3440, 0x465060, 0x646F80, 0x8693A2, 0xA9B5C0, 0xCDD6DC, 0xF2F6F8)
    IRON = (0x15131A, 0x221F28, 0x322E38, 0x45404A, 0x5C5660, 0x7A737C, 0xA39CA2); WOOD = (0x24120C, 0x371D12, 0x4E2B1A, 0x683B22, 0x84502E, 0xA26A40); CREAM = (0x8E7C5C, 0xB4A27C, 0xD4C49E, 0xEADFBE, 0xF8F1DA); STONE = (0x3E3630, 0x5A5048, 0x776B60, 0x93867A, 0xAEA294, 0xCABFB0, 0xE4DCCE)
    BRONZE = (0x3A200E, 0x5A3516, 0x7E4E20, 0xA26A2C, 0xC38840, 0xE2AC60, 0xFFDC9C)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(idx, (h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); a[on, :3] = v[on]; a[..., 3] = 255
    def blobs(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy, np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    # plain metals: soft brushed bands, a few worn bright pixels, a scratch or two
    for n, ramp, s, mid in (("brass", BRASS, 3, 3.5), ("copper", COPPER, 9, 3.2), ("steel", STEEL, 15, 3.3), ("iron", IRON, 21, 2.4), ("bronze", BRONZE, 27, 3.1)):
        w, h, xx, yy, e = grid(n); g = np.random.RandomState(s); v = mid + (blobs(w, h, 12, s) - .5) * 2.0 + (g.rand(h)[:, None] - .5) * .8 + (blobs(w, h, 4, s + 1) > .84) * .9 - (blobs(w, h, 6, s + 2) > .88) * 1.0; put(n, v, ramp)
    x, y, w, h = AT["copper"]; q = blobs(w, h, 8, 44) > .80; P[y:y + h, x:x + w][q, :3] = (P[y:y + h, x:x + w][q, :3] * .45 + H(0x5E9A84) * .55).astype(np.uint8)                       # a breath of verdigris
    # a riveted plate: bright rim, dark groove, a rivet in each corner and in the middle of each side
    w, h, xx, yy, e = grid("plate"); v = 3.3 + (blobs(w, h, 12, 61) - .5) * 1.8; v = np.where(e == 0, 5, np.where(e == 1, 4.2, np.where(e == 8, 1.0, np.where(e == 9, 4.6, v)))); put("plate", v, BRASS)
    for cx in (4, 24, 43):
        for cy in (4, 24, 43):
            if cx == cy == 24: continue
            r = np.hypot(xx - cx, yy - cy); put("plate", 5.6 - (xx - cx + yy - cy) * .8, BRASS, r < 2.3); put("plate", 1, BRASS, (r >= 2.3) & (r < 3.1) & (xx + yy > cx + cy))
    w, h, xx, yy, e = grid("amber"); put("amber", 3.0 + 1.6 * np.sin(yy * .5) * 0 + 2.6 * (1 - np.abs(xx - 7.5) / 8) + (blobs(w, h, 6, 5) - .5) * 1.6, (0x8E3408, 0xC05408, 0xE87C10, 0xFF9E22, 0xFFBE44, 0xFFDC7C, 0xFFF4C8))
    w, h, xx, yy, e = grid("wood"); g = np.random.RandomState(4); b = xx // 12; v = 2.2 + g.rand(9)[b] * 1.2 + (blobs(w, h, 6, 7) - .5) * .8 + np.sin(xx * 2.1 + 3 * blobs(w, h, 24, 8)[..., :] * 4) * .55; v[(xx % 12) == 0] = 0; v[(xx % 12) == 1] += 1; put("wood", v, WOOD)
    for i in range(4):
        for cy in (3, 44): put("wood", 4, IRON, (np.abs(xx - 12 * i - 6) < 1) & (np.abs(yy - cy) < 1))
    # shingles of old copper, green in the joints
    w, h, xx, yy, e = grid("roof"); row = yy // 8; o = (xx + (row % 2) * 4) % 8; idx = (xx + (row % 2) * 4) // 8; g = np.random.RandomState(12); v = 2.6 + g.rand(6, 8)[row, idx % 8] * 1.8 - (yy % 8) * .02 + (yy % 8 == 6) * 1.2; v[(yy % 8 == 7) | (o == 0)] = .2; v[(yy % 8 == 0)] -= 1.2; put("roof", v, (0x3A1C14, 0x5E3020, 0x84482C, 0xA8623A, 0xC6804E, 0xE4A872)); q = (blobs(w, h, 8, 13) > .62) & (yy % 8 > 3); x, y, *_ = AT["roof"]; P[y:y + h, x:x + w][q, :3] = (P[y:y + h, x:x + w][q, :3] * .55 + H(0x4E8C78) * .45).astype(np.uint8)
    def ashlar(n, bw, bh, ramp, s, mid=3.3):
        w, h, xx, yy, e = grid(n); row = yy // bh; o = (xx + (row % 2) * (bw // 2)) % bw; idx = ((xx + (row % 2) * (bw // 2)) % w) // bw; g = np.random.RandomState(s); v = mid + g.rand(16, 16)[row, idx] * 1.3 - .6 + (blobs(w, h, 6, s) - .5) * 1.5; v[(yy % bh == 1) | (o == 1)] += 1.1; v[(yy % bh == bh - 1) | (o == bw - 1)] -= .9; v[(yy % bh == 0) | (o == 0)] = 0; put(n, v, ramp)
    ashlar("stone", 16, 12, STONE, 31); ashlar("brick", 12, 6, (0x33180F, 0x5A2A1A, 0x7C3E26, 0x98543A, 0xB26C4C, 0xCC8C68), 33, 2.8); ashlar("slate", 24, 16, STONE, 35, 3.6)
    # the dials: numerals drawn big, then brought down
    def dial(n, size, full):
        N = 1024; k = N / 2; im = Image.new("RGB", (N, N), tuple(H(0x4A2A16))); D = ImageDraw.Draw(im); C = lambda r, a: (k + r * k * math.sin(a), k - r * k * math.cos(a)); disc = lambda r, c: D.ellipse([k - r * k, k - r * k, k + r * k, k + r * k], fill=tuple(H(c)))
        disc(1.0, 0x74491A); disc(.985, 0xF2CE6E); disc(.95, 0xC08C32); disc(.90, 0x5A3516); disc(.875, 0xF4EACB); disc(.80, 0x2A1810); disc(.785, 0xF8F1DA); disc(.44, 0xB4A27C); disc(.425, 0xEADFBE); disc(.14, 0x9C6A24); disc(.10, 0xF2CE6E)
        INK = tuple(H(0x24120C)); 
        for i in range(60): D.line([C(.80, math.tau * i / 60), C(.86, math.tau * i / 60)], fill=INK, width=14 if i % 5 == 0 else 6)
        NUM = ["XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI"]; wide = {"I": .055, "V": .12, "X": .12}
        for i, s in enumerate(NUM):
            a = math.tau * i / 12; tot = sum(wide[c] for c in s) * 1.05; u = -tot / 2; f = 1.0 if len(s) < 4 else .82
            at = lambda u_, v: (k + k * ((.615 + v) * math.sin(a) + u_ * math.cos(a)), k - k * ((.615 + v) * math.cos(a) - u_ * math.sin(a)))
            for c in s:
                w_ = wide[c] * 1.05; m = u + w_ / 2; W = 26
                for (x0, y0, x1, y1, t) in {"I": ((0, -.13, 0, .13, W),), "V": ((-.042, .13, 0, -.13, W), (.042, .13, 0, -.13, 14)), "X": ((-.042, .13, .042, -.13, W), (.042, .13, -.042, -.13, 14))}[c]: D.line([at((m + x0) * f, y0), at((m + x1) * f, y1)], fill=INK, width=t)
                u += w_
        for i in range(12): c = C(.35, math.tau * (i + .5) / 12); D.line([C(.18, math.tau * i / 12), C(.40, math.tau * i / 12)], fill=tuple(H(0xD4C49E)), width=16)
        if full:                                                                       # gold flowers in the four corners of the square
            for sx in (-1, 1):
                for sy in (-1, 1): c = (k + sx * .86 * k, k + sy * .86 * k); D.ellipse([c[0] - 62, c[1] - 62, c[0] + 62, c[1] + 62], fill=tuple(H(0xDCAE48))); D.ellipse([c[0] - 30, c[1] - 30, c[0] + 30, c[1] + 30], fill=tuple(H(0x74491A)))
        x, y, w, h = AT[n]; o = np.array(im.resize((w, h), Image.LANCZOS)).astype(float); o = np.clip((o - 128) * 1.12 + 130, 0, 255); P[y:y + h, x:x + w, :3] = o; P[y:y + h, x:x + w, 3] = 255
    dial("dial", 96, True); dial("face", 64, False)
    # a pressure gauge: white face, scale, the last quarter red
    N = 768; k = N / 2; im = Image.new("RGB", (N, N), tuple(H(0x74491A))); D = ImageDraw.Draw(im); disc = lambda r, c: D.ellipse([k - r * k, k - r * k, k + r * k, k + r * k], fill=tuple(H(c))); disc(1, 0xDCAE48); disc(.9, 0x4E2F10); disc(.84, 0xF8F1DA); D.pieslice([k * .2, k * .2, k * 1.8, k * 1.8], -35, 45, fill=tuple(H(0xD82A18))); D.pieslice([k * .2, k * .2, k * 1.8, k * 1.8], -70, -35, fill=tuple(H(0xF0A030))); disc(.50, 0xF8F1DA)
    for i in range(13): a = math.radians(-135 + 270 * i / 12); D.line([(k + math.sin(a) * k * (.58 if i % 3 else .50), k - math.cos(a) * k * (.58 if i % 3 else .50)), (k + math.sin(a) * k * .82, k - math.cos(a) * k * .82)], fill=tuple(H(0x24120C)), width=26 if i % 3 == 0 else 14)
    x, y, w, h = AT["gauge"]; P[y:y + h, x:x + w, :3] = np.array(im.resize((w, h), Image.LANCZOS)); P[y:y + h, x:x + w, 3] = 255
    # a lit window with a pointed head and lead bars
    w, h, xx, yy, e = grid("window"); put("window", 2.6 + (blobs(w, h, 6, 50) - .5), STONE); r = np.abs(xx - 15.5); arch = np.where(yy < 18, r < 11 * np.sqrt(np.clip(1 - ((18 - yy) / 15.) ** 2, 0, 1)), (r < 11) & (yy < 43)); ins = np.where(yy < 18, r < 9 * np.sqrt(np.clip(1 - ((18 - yy) / 12.5) ** 2, 0, 1)), (r < 9) & (yy < 41)); put("window", 1, WOOD, arch); put("window", 6 - np.hypot(xx - 15.5, (yy - 26) * .6) * .34, (0xB04A0A, 0xD86C10, 0xF89422, 0xFFB440, 0xFFD070, 0xFFEAA8, 0xFFF8DA), ins); put("window", 1, WOOD, ins & ((r < 1) | (yy % 10 == 4)))
    w, h, xx, yy, e = grid("crimson"); put("crimson", 2.4 + np.sin(xx * .8) * 1.1 + (blobs(w, h, 8, 70) - .5) * 1.4, (0x3E0A10, 0x5E1018, 0x861A22, 0xAA2A2C, 0xCC4438))
    # a ram's horn: rings across, lighter to the outer curve
    w, h, xx, yy, e = grid("horn"); put("horn", 3.4 + (yy % 6 == 5) * -2.4 + (yy % 6 == 0) * 1.4 + (blobs(w, h, 6, 73) - .5) * 1.2 + np.sin(xx * .26) * .5, BRONZE)
    w, h, xx, yy, e = grid("band"); v = 3.2 + (blobs(w, h, 8, 76) - .5) * 1.4; v[0:2] = 5; v[2] = 1.4; v[-1] = .6; v[-2] = 4.4; v[-3] = 1.6; put("band", v, BRASS)
    for c in range(6, 96, 12): r = np.hypot(xx - c, yy - 7.5); put("band", 5.8 - (xx - c + yy - 7.5) * .9, BRASS, r < 2.4); put("band", .8, BRASS, (r >= 2.4) & (r < 3.2) & (xx + yy > c + 7.5))
    w, h, xx, yy, e = grid("belt"); v = 2.2 + (blobs(w, h, 8, 77) - .5) * 1.2; v[0:2] = 4.4; v[-2:] = .6; put("belt", v, IRON)
    for c in range(8, 96, 16): put("belt", 5.6 - (yy - 5) * .5, BRASS, (np.abs(xx - c) + np.abs(yy - 7.5) * .8) < 4.5)
    # a double door: planks, iron straps, an arch over it
    w, h, xx, yy, e = grid("door"); put("door", 3.0 + (blobs(w, h, 6, 80) - .5) * 1.4, STONE); r = np.abs(xx - 23.5); arch = np.where(yy < 24, r < 19 * np.sqrt(np.clip(1 - ((24 - yy) / 20.) ** 2, 0, 1)), r < 19); v = 2 + (xx // 5 % 3) * .5 + (blobs(w, h, 6, 81) - .5); v[:, ::5] = .4; put("door", v, WOOD, arch); put("door", 4.4, BRASS, arch & ((np.abs(yy - 28) < 1.6) | (np.abs(yy - 50) < 1.6))); put("door", 0, WOOD, arch & (r < 1)); put("door", 5.6, BRASS, (np.abs(r - 4) < 1.5) & (np.abs(yy - 39) < 1.8))
    put("white", 0, (0xFFFFFF,)); w, h, xx, yy, e = grid("dark"); put("dark", 1 + (blobs(w, h, 6, 82) - .5) * 1.6, (0x0E0A0C, 0x1A1316, 0x281E20))
    w, h, xx, yy, e = grid("rope"); put("rope", 2.4 + ((xx + yy) % 8 < 2) * -1.6 + ((xx + yy) % 8 == 4) * 1.2, CREAM)
    w, h, xx, yy, e = grid("rib"); put("rib", 3.6 + np.sin(xx * math.tau / 8) * 1.7 + (blobs(w, h, 6, 84) - .5) * .8, STEEL)
    w, h, xx, yy, e = grid("hoop"); v = 3.4 - np.abs(yy - 6) * .34 + (blobs(w, h, 6, 85) - .5); v[-1] = .4; put("hoop", v, BRASS)
    w, h, xx, yy, e = grid("tooth"); v = 4.2 + (blobs(w, h, 6, 86) - .5) * 1.4; v = np.where(e == 0, 6, np.where(e == 1, 5, v)); put("tooth", v, BRASS)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_clock.png"))

    # ------------------------------------------------------------------ the sigil: the plan of a great clock. A toothed wheel as the rim, the hours in Roman figures, in the middle a clock tower on its foot, its two weights at their chains, small pinions that drive the rim
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k); pol = lambda r, a: (r * math.sin(a), r * math.cos(a))
    def line(p, w, close=False):
        p = [C(*q) for q in p]; p = p + [p[0]] if close else p; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in p]
    def gear(c, r0, r1, n, w, turn=0.):
        p = []
        for i in range(n):
            a = math.tau * i / n + turn; s = math.tau / n
            for o, r in ((-.28, r0), (-.17, r1), (.17, r1), (.28, r0)): q = pol(r, a + o * s); p.append((c[0] + q[0], c[1] + q[1]))
        line(p, w, True)
    circ = lambda c, r, w, n=120: line([(c[0] + pol(r, math.tau * i / n)[0], c[1] + pol(r, math.tau * i / n)[1]) for i in range(n)], w, True)
    gear((0, 0), .905, .975, 48, .014); circ((0, 0), .855, .012, 200); circ((0, 0), .825, .005, 200)
    for i in range(12): a = math.tau * (i + .5) / 12; circ(pol(.88, a), .014, .010, 14)
    circ((0, 0), .605, .014, 200); circ((0, 0), .583, .005, 200)
    NUM = ["XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI"]; wide = {"I": .030, "V": .062, "X": .062}
    for i, s in enumerate(NUM):
        a = math.tau * i / 12; u = -sum(wide[c] for c in s) * 1.12 / 2; q = lambda u_, v: ((.70 + v) * math.sin(a) + u_ * math.cos(a), (.70 + v) * math.cos(a) - u_ * math.sin(a))
        for c in s:
            w_ = wide[c] * 1.12; m = u + w_ / 2; u += w_
            for x0, y0, x1, y1 in {"I": ((0, -.055, 0, .055),), "V": ((-.024, .055, 0, -.055), (.024, .055, 0, -.055)), "X": ((-.024, .055, .024, -.055), (.024, .055, -.024, -.055))}[c]: line([q(m + x0, y0), q(m + x1, y1)], .013)
        b = a + math.tau / 24; line([pol(.63, b), pol(.80, b)], .006); line([pol(.715 + .022, b), (lambda p: (p[0] + .012 * math.cos(b), p[1] - .012 * math.sin(b)))(pol(.715, b)), pol(.715 - .022, b), (lambda p: (p[0] - .012 * math.cos(b), p[1] + .012 * math.sin(b)))(pol(.715, b))], .008, True)
    line([(-.20, -.42), (-.16, -.36), (-.145, .06), (.145, .06), (.16, -.36), (.20, -.42)], .016, True); line([(-.19, .06), (-.19, .10), (.19, .10), (.19, .06)], .012); line([(-.17, .10), (-.13, .27), (0, .50), (.13, .27), (.17, .10)], .016); circ((0, -.09), .095, .014, 60); line([(0, -.09), (0, -.025)], .012); line([(0, -.09), (.045, -.115)], .012); line([(-.055, .11), (-.055, .19), (0, .25), (.055, .19), (.055, .11)], .010); line([(-.06, -.42), (-.06, -.30), (0, -.24), (.06, -.30), (.06, -.42)], .010)
    for s in (1, -1):
        gear((s * .36, .20), .085, .115, 10, .010, .1 * s); circ((s * .36, .20), .035, .010, 30); line([(s * .36, .085), (s * .36, -.10)], .007); line([(s * .32, -.10), (s * .40, -.10), (s * .385, -.27), (s * .335, -.27)], .011, True); gear((s * .24, .335), .040, .058, 7, .007); line([(s * .22, -.42), (s * .42, -.32)], .007)
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(13)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.15 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a[::-1, ::-1]; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_clock.png"))
