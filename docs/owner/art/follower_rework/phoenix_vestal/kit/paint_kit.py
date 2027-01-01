"""Paints the two pictures of the Phoenix Vestal's attacks: the sheet of their solid things (magic_kit_vestal.png, 256 x 256, pixel art, two sheet pixels to one painted) and their casting sigil (magic_sign_vestal.png, white on clear: a sun, a nest, tail feathers).
The alpha of the sheet says what burns away first (paper, silk, feathers, bark, shell are uneven).   python3 paint_kit.py <folder of the two pictures>"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
K = 2
SIZE = {"shell": (40, 56), "paper": (12, 64), "script": (12, 64), "plume": (10, 64), "feather": (14, 56), "silk": (30, 40), "eye": (24, 32), "lantern": (24, 32), "bark": (16, 32), "crack": (16, 32), "ribbon": (12, 32), "covert": (12, 24), "down": (24, 24), "bronze": (24, 24), "gold": (16, 16), "coal": (16, 16), "ash": (16, 16), "inside": (16, 16), "pierced": (32, 14), "band": (32, 12), "engrave": (24, 12), "stick": (4, 16), "bone": (8, 8), "ruby": (8, 8), "dot": (4, 4)}
def pack():
    """tallest first, in shelves"""
    at, x, y, h = {}, 0, 0, 0
    for n, (a, b) in sorted(SIZE.items(), key=lambda e: (-e[1][1], -e[1][0])):
        a, b = a * K, b * K
        for sx, sy, sw, sh in at.setdefault("_free", []):                       # what is left under a short piece of an earlier shelf
            if a <= sw and b <= sh: at[n] = (sx, sy, a, b); at["_free"].remove((sx, sy, sw, sh)); at["_free"] += [(sx + a, sy, sw - a, b), (sx, sy + b, sw, sh - b)]; break
        else:
            if x + a > 256: at["_free"].append((x, y, 256 - x, h)); x, y, h = 0, y + h, 0
            if h == 0: h = b
            elif b < h: at["_free"].append((x, y + b, a, h - b))
            at[n] = (x, y, a, b); x += a
    del at["_free"]; assert max(y + h for _, y, _, h in at.values()) <= 256, {n: v for n, v in at.items() if v[1] + v[3] > 256}
    return at
AT = pack()
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
FIRE = [H(c) for c in (0x6A1414, 0x9C2416, 0xC83C18, 0xE8641E, 0xF98A28, 0xFFAE3A, 0xFFCB58, 0xFFE28A, 0xFFF4C8)]
def feather(w, h, seed, root=.30, wide=.42, tipped=7.2, cuts=5, tones=(1.0, 1.8, 2.8, 4.2, 5.6, 6.6)):
    """one feather, tip up: deep vermilion at the quill, gold in the middle, near white at the tip; barbs run up and out"""
    g = np.random.RandomState(seed); o = np.zeros((h, w, 4), np.uint8); c = (w - 1) / 2; notch = [(int(h * (.3 + .6 * i / cuts)), i % 2, 1 + i % 2) for i in range(cuts)]
    for r in range(h):
        v = (r + .5) / h; half = (root + (1 - root) * math.sin(min(1, v / wide) * math.pi / 2)) * (1 if v < .62 else math.sqrt(max(0, 1 - ((v - .62) / .40) ** 2)) ** .8) * (c + .5)
        for x in range(w):
            d = abs(x - c); s = int(x > c); cut = max([k - abs(r - 1.3 * d + 4 - y) * .9 for y, z, k in notch if z == s and d > c - 2.2] + [0])
            if d > half - .15 - (cut > .4) or v < .05 and d > .6: continue
            bar = int(r - 1.1 * d) + h; k = v - .05 * d / max(1, c); i = np.interp(k, (0, .10, .25, .45, .65, .82, 1), (*tones, tipped)); i += (.9 if bar % 4 == 0 else -.5 if bar % 4 == 2 else 0) * (d > .9); i += 1.4 if d < .6 else 0
            if d > half - 1.2: i = min(i - 1.6, 4.5)
            o[h - 1 - r, x] = (*FIRE[int(np.clip(round(i), 0, 8))], g.randint(214, 256))
    return bleed(o)
def bleed(o):
    """clear pixels take the colour beside them, so that no dark seam shines through"""
    for row in o:
        on = np.where(row[:, 3] > 0)[0]
        if len(on):
            for x in range(len(row)):
                if row[x, 3] == 0: row[x, :3] = row[on[np.argmin(abs(on - x))], :3]
    return o
def ramp(idx, cols, lo=255, seed=0):
    r = np.array([H(c) for c in cols]); idx = np.clip(np.round(idx).astype(int), 0, len(cols) - 1); a = np.random.RandomState(seed).randint(lo, 256, idx.shape); return np.dstack([r[idx], uneven(idx.shape, lo, seed) if lo < 255 else a]).astype(np.uint8)
def uneven(shape, lo, seed=1):
    """soft patches between lo and 255: cloth and shell burn in tongues, not in dots"""
    a = np.random.RandomState(seed).rand(*shape)
    for _ in range(2): a = (a + np.roll(a, 1, 0) + np.roll(a, -1, 0) + np.roll(a, 1, 1) + np.roll(a, -1, 1)) / 5
    a = (a - a.min()) / (a.max() - a.min()); return (lo + (255 - lo) * a).astype(np.uint8)
def paint(out):
    R = np.random.RandomState(4); P = np.zeros((256, 256, 4), np.uint8)
    def put(n, a): w, h = SIZE[n]; assert a.shape[:2] == (h, w), (n, a.shape); x, y, W_, H_ = AT[n]; P[y:y + H_, x:x + W_] = np.repeat(np.repeat(a, K, 0), K, 1)
    grid = lambda n: np.mgrid[0:SIZE[n][1], 0:SIZE[n][0]]
    noise = lambda n, k=1.: (R.rand(SIZE[n][1], SIZE[n][0]) - .5) * k
    put("feather", feather(14, 56, 3, tipped=7., tones=(.4, 1.0, 1.7, 2.4, 3.3, 5.2))); put("covert", feather(12, 24, 8, .5, .3, 7., 3, (1.6, 2.8, 4.0, 5.2, 6.2, 6.8)))
    # a tail plume: a slim band of barbs with a pale quill, open at both ends (it repeats)
    o = np.zeros((64, 10, 4), np.uint8)
    for r in range(64):
        for x in range(10):
            d = abs(x - 4.5); bar = int(r + 1.6 * d); half = 4.6 - (bar % 5 == 0) * 1.2 - (bar % 5 == 1) * .4
            if d > half: continue
            i = 7.4 if d < .8 else 5.6 - .75 * d + (.9 if bar % 5 == 3 else 0); o[r, x] = (*FIRE[int(np.clip(round(i), 0, 8))], R.randint(170, 256))
    put("plume", bleed(o))
    # the end of a plume: a broad drop of barbs with one calm eye of fire
    o = np.zeros((32, 24, 4), np.uint8)
    for r in range(32):
        for x in range(24):
            dx, y = x - 11.5, 31 - r; w = 11.8 * math.sin(min(1, (y + 1) / 19) * math.pi / 2) if y < 19 else 11.8 * math.sqrt(max(0, 1 - ((y - 19) / 13) ** 2)); bar = int(y - abs(dx) * .9) + 40
            if abs(dx) > w - (bar % 4 == 0) * 1.3: continue
            e = math.hypot(dx / 1., (y - 18.5) / 1.12); i = 3.2 + .10 * y + (.9 if bar % 4 == 2 else -.3) + (1.5 if abs(dx) < .8 else 0); col = FIRE[int(np.clip(round(i), 0, 8))]
            if e < 8.2: col = H(0xFFE28A)
            if e < 7: col = H(0xE8641E)
            if e < 5.8: col = H(0x9C2416)
            if e < 4.4: col = H(0xFFCB58)
            if e < 2.6: col = H(0xFFF8DC)
            o[r, x] = (*col, 255 if e < 8.2 else R.randint(180, 256))
    put("eye", bleed(o))
    y, x = grid("down"); n = (y % 6) / 1.6 + 2.2 + (((x + 3 * (y // 6 % 2)) % 6 - 2.5) ** 2 < 3) * 1.1 - ((x + 3 * (y // 6 % 2)) % 6 == 0) * 1.6; put("down", ramp(n + noise("down", .8), (0x9C2416, 0xC84A1A, 0xE8701E, 0xF98F28, 0xFFB03A, 0xFFCB58, 0xFFE28A)))
    y, x = grid("gold"); n = 2 + noise("gold", 1.3) + ((x + y) % 7 == 0) * 1.; n[0] = 4; n[-1] = 0; n[:, 0] = 3; put("gold", ramp(n, (0x7A3C16, 0xB4661E, 0xE69A30, 0xFFC650, 0xFFE89A)))
    y, x = grid("engrave"); n = 1.6 + noise("engrave", .9); n[0] = 4; n[1] = 3; n[-1] = 0; n[-2] = 3; s = (np.abs((x % 8) - 3.5) + np.abs(y - 6)); n = np.where((s > 2.2) & (s < 3.6), 0, np.where(s <= 1.2, 4, n)); put("engrave", ramp(n, (0x5E2814, 0x94501E, 0xCC802C, 0xF2B044, 0xFFDC84)))
    y, x = grid("bronze"); n = 1.8 + noise("bronze", 1.5) + .8 * np.sin(x * .8 + y * .25); n[0] = 4; n[-1] = 0; n = np.where(R.rand(24, 24) < .05, 5, n); put("bronze", ramp(n, (0x2C1A16, 0x4C2C1C, 0x74441F, 0x9C6428, 0xC88C3C, 0x5E8068)))
    y, x = grid("band"); n = 1.4 + noise("band", .8); n[0] = n[-1] = 4; n[1] = n[-2] = 0; u = x % 16; key = ((np.abs(y - 3) < 1) & (u > 1) & (u < 13)) | ((np.abs(u - 2) < 1) & (y > 2) & (y < 9)) | ((np.abs(y - 8) < 1) & (u > 1) & (u < 10)) | ((np.abs(u - 9) < 1) & (y > 5) & (y < 9)) | ((np.abs(u - 12) < 1) & (y > 2) & (y < 10)); n = np.where(key, 4, n); put("band", ramp(n, (0x2C1A16, 0x4C2C1C, 0x74441F, 0xB47A30, 0xE8B050)))
    y, x = grid("pierced"); u = (x % 8) - 3.5; hole = (np.hypot(u / 2.2, (y - 7) / 4.2) < 1); rim = (np.hypot(u / 3.2, (y - 7) / 5.4) < 1) & ~hole; n = 2 + noise("pierced", 1.); n[0] = 4; n[-1] = 1; put("pierced", ramp(np.where(hole, 5 + (y > 7), np.where(rim, 4, n)), (0x2C1A16, 0x4C2C1C, 0x74441F, 0x9C6428, 0xDCA048, 0x3A0E0C, 0xE8501C)))
    y, x = grid("bark"); n = 1.6 + 1.1 * np.sin(x * 1.9 + .6 * np.sin(y * .5)) + noise("bark", 1.4); n = np.where((np.abs((x + y * .5) % 16 - 7) < 1.1), 5 + (y % 3 == 0), n); put("bark", ramp(n, (0x1E100E, 0x341B16, 0x4C2A1E, 0x6A3C28, 0x8A5434, 0xF0A83C, 0xFFE08A), 165))
    o = np.zeros((32, 16, 4), np.uint8); o[..., :3] = H(0xFF8A2A)                             # what glows in the bark when it burns
    for i in range(15):
        a, b = R.randint(0, 16), R.randint(0, 32)
        for s in range(13): o[b % 32, a % 16] = (*(FIRE[7] if s in (3, 4, 5, 6) else FIRE[5]), 255); b += 1; a += R.randint(-1, 2)
    put("crack", o)
    y, x = grid("ribbon"); n = 2 + np.sin(x * 1.2 + y * .1) * .9 + noise("ribbon", .6); n = np.where((x == 0) | (x == 11), 5, np.where((np.abs(x - 5.5) + np.abs((y % 11) - 5) < 2.2), 4, n)); put("ribbon", ramp(n, (0x7A1016, 0x9C161C, 0xC02424, 0xDC3A30, 0xF0A83C, 0xFFD468), 170))
    y, x = grid("paper"); n = 1.6 + noise("paper", 1.) + .5 * np.sin(y * .35); n = np.where((x == 0) | (x == 11), 0, np.where((x == 1) | (x == 10), 4, n)); n[:2] = 4; n[-2:] = 4; n[2:4, 2:10] = 0; put("paper", ramp(n, (0x7A1014, 0xA8181C, 0xC62626, 0xDA3A32, 0xF2B040), 150))
    o = np.zeros((64, 12, 4), np.uint8); o[..., :3] = H(0xFFC850); G = np.random.RandomState(12)      # eight signs, each three or four strokes of a brush (invented, no real script)
    for k in range(8):
        y0 = 4 + 7 * k
        for a, b, l, v in ((3, 0, 6, 0), (5 + k % 2, 0, 6, 1), (2 + G.randint(0, 2), 3, 7, 0), (3 + G.randint(0, 5), 1 + G.randint(0, 2), 4, 1), (3, 5, 1 + G.randint(1, 5), 0)):
            for s in range(l): yy, xx = y0 + b + (s if v else 0), a + (0 if v else s); (2 <= xx < 10 and yy < y0 + 6) and o.__setitem__((yy, xx), (*(H(0xFFF0B0) if s == 0 else H(0xFFC850)), 255))
    put("script", o)
    # the painted egg: a quarter of it, which repeats. Foot below: waves; then a big lotus with a ruby heart, a phoenix feather to each side; a band; small suns; rays to the top
    o = Image.new("RGB", (40, 56), (0xF6, 0xE6, 0xC4)); d = ImageDraw.Draw(o); r_, g_, s_ = (0xC4, 0x30, 0x24), (0xE0, 0x9A, 0x34), (0x8A, 0x1C, 0x1C)
    for i in range(5): d.arc([i * 8 - 1, 47, i * 8 + 8, 58], 180, 360, r_); d.arc([i * 8 + 1, 50, i * 8 + 6, 58], 180, 360, g_)
    for yy, c in ((44, g_), (45, r_), (16, r_), (17, g_), (18, r_)): d.line([0, yy, 39, yy], c)
    for a in (0, 38, -38, 68, -68):
        q = lambda f, w: (19.5 + math.sin(math.radians(a)) * f + math.cos(math.radians(a)) * w, 38 - math.cos(math.radians(a)) * f + math.sin(math.radians(a)) * w); d.polygon([q(2, 0), q(7, 3), q(15 - abs(a) * .05, 0), q(7, -3)], fill=r_ if a % 76 == 0 and a else g_, outline=s_)
    d.ellipse([16, 34, 23, 41], fill=(0xE0, 0x24, 0x30), outline=s_); d.rectangle([18, 36, 19, 37], fill=(255, 190, 160))
    for x0 in (4, 35): d.line([x0, 24, x0, 42], g_); [d.line([x0, 25 + 3 * i, x0 + (3 if i % 2 else -3), 23 + 3 * i], r_ if i % 2 else g_) for i in range(6)]
    for i in range(5): c = 4 + 8 * i; d.line([c, 14, c, 4], g_); d.line([c - 2, 14, c, 9], r_); d.line([c + 2, 14, c, 9], r_); d.point((c, 2), r_)
    a = np.asarray(o, float); a = a + noise("shell", 14)[..., None]; put("shell", np.dstack([np.clip(a, 0, 255), uneven((56, 40), 185)]).astype(np.uint8))
    y, x = grid("inside"); put("inside", ramp(2 + noise("inside", 1.6), (0xD8A860, 0xE8BE78, 0xF4D090, 0xFCDDA4, 0xFFEBC0), 185))
    # white silk with folds, a red and gold hem along both long sides and a golden feather sewn on
    y, x = grid("silk"); n = 3.2 + 1.2 * np.sin(y * .5 + .5 * np.sin(x * .4)) + noise("silk", .5); a = ramp(n, (0xB8A8A0, 0xCFC2B8, 0xE4DAD0, 0xF2EBE2, 0xFFFAF2), 160)
    for w, c in ((0, 0xA01C20), (1, 0xD03028), (2, 0xE8A83C)): a[:, w, :3] = a[:, 29 - w, :3] = H(c)
    for yy in range(6, 35):
        f = (yy - 6) / 28; b = 5.4 * math.sin(min(1, f / .72) * math.pi / 2) ** .8 * math.sqrt(max(0, 1 - max(0, (f - .62) / .40) ** 2))        # a phoenix feather: narrow at the quill, a drop with an eye at its end
        for xx in range(30):
            e = math.hypot((xx - 14.5) * 1.0, yy - 26); q = abs(xx - 14.5)
            if q <= b: a[yy, xx, :3] = H(0xFFF0B8 if e < 1.3 else 0xC8281E if e < 2.7 else 0xFFD468 if e < 3.8 else 0xFFE08A if q < .8 else 0xF2B23C if (yy + int(q)) % 3 else 0xDE8E2A)
    put("silk", a)
    # a paper lantern's side: cream paper on thin ribs, one red brush stroke that rises like a flame
    y, x = grid("lantern"); n = 3.0 + noise("lantern", .7) - (y % 8 == 0) * 1.5 - ((x == 0) | (x == 23)) * 2; a = ramp(n, (0xC89858, 0xDDB478, 0xF0D29C, 0xFAE2B4, 0xFFF0CC), 170)
    for yy in range(5, 28): f = (yy - 5) / 22; c = 12 + 4.5 * math.sin(f * 4.4 + .4); w = .6 + 3.2 * math.sin(min(1, f * 1.15) * math.pi) ** .8; [a.__setitem__((yy, xx, slice(0, 3)), H(0xC4281E if abs(xx - c) < w - .8 else 0xDC5234)) for xx in range(24) if abs(xx - c) < w and not (f > .8 and (xx + yy) % 3 == 0)]
    put("lantern", a)
    put("ash", ramp(2 + noise("ash", 3.4), (0x4A4446, 0x6A6264, 0x8A8082, 0xA89E9C, 0xC8BEB8), 170)); y, x = grid("coal"); put("coal", ramp(3.4 + noise("coal", 2) - np.hypot(x - 7.5, y - 7.5) * .22, (0x8A2A14, 0xD8501C, 0xFF8A2A, 0xFFC04A, 0xFFE68A, 0xFFF6CC)))
    y, x = grid("stick"); put("stick", ramp(np.where(y < 2, 4, 1 + (x == 1) + (y % 5 == 0) * .8), (0x3A1612, 0x5C2418, 0x8A3A20, 0xA85028, 0xFFD070)))
    y, x = grid("bone"); put("bone", ramp(2.4 - y * .25 + noise("bone", .8), (0x8A3A16, 0xC86A20, 0xF2A83A, 0xFFD873))); y, x = grid("ruby"); put("ruby", ramp(3.6 - np.hypot(x - 2.5, y - 2) * .6, (0x7A0C1E, 0xB8182C, 0xEC3A3A, 0xFF8A70))); put("dot", ramp(np.full((4, 4), 0) + (np.mgrid[0:4, 0:4].sum(0) == 1), (0x4A0A12, 0xFFF0D0)))
    Image.fromarray(P).save(out + "/magic_kit_vestal.png")
def sigil(out):
    """outer ring: seven long tail feathers with one eye each, bent round the rim; script ring: a melody (notes of ash on five lines); middle: a sun over a woven nest"""
    k = 4; S = 256 * k; im = Image.new("L", (S, S)); d = ImageDraw.Draw(im); C = S / 2; tau = math.tau; lw = lambda x: max(1, int(round(x * k)))
    at = lambda a, r: (C + math.sin(a) * r * C, C - math.cos(a) * r * C); path = lambda p, w: d.line(p, fill=255, width=lw(w), joint="curve"); ring = lambda r, w: d.ellipse([C - r * C, C - r * C, C + r * C, C + r * C], outline=255, width=lw(w))
    ring(.985, 1.4); ring(.822, 1.6); ring(.787, 1.); ring(.612, 1.6)
    for i in range(7):                                                                   # the seven tail feathers, one after the other round the rim
        a0 = tau * i / 7; L = tau / 7 * .94; mid = lambda f: at(a0 + L * f, .895 + .018 * math.sin(f * 7)); path([mid(f) for f in np.linspace(0, .80, 24)], 1.5); e = mid(.86)
        for f in np.linspace(.08, .74, 15):
            for s in (1, -1): w = .052 * (.45 + .55 * f / .74); path([mid(f), at(a0 + L * (f + .035), .895 + .018 * math.sin(f * 7) + s * w)], .9)
        for r, w in ((.062, 1.4), (.040, 1.2)): d.ellipse([e[0] - r * C, e[1] - r * C, e[0] + r * C, e[1] + r * C], outline=255, width=lw(w))
        r = .018; d.ellipse([e[0] - r * C, e[1] - r * C, e[0] + r * C, e[1] + r * C], fill=255)
    for q in range(3): path([at(a, .66 + .04 * q + .010 * math.sin(a * 9 + q * .5)) for a in np.linspace(0, tau, 181)], .55)      # the melody
    G = np.random.RandomState(3)
    for i in range(28):
        a = tau * i / 28 + .03 * G.rand(); r = .655 + .095 * G.rand(); x, y = at(a, r); s = .013 * C; u = (math.sin(a + .5), -math.cos(a + .5)); d.ellipse([x - s, y - s, x + s, y + s], fill=255); g = 1 if r < .70 else -1; tip = at(a + .012, r + g * .07); path([(x, y), tip], .9)
        if i % 3 == 0: path([tip, at(a + .05, r + g * .045)], 1.3)
    XY = lambda x, y: (C + x * C, C - y * C)
    for i in range(16):                                                                  # the sun: long and short flames
        a = -math.pi / 2 + math.pi * (i + .5) / 16; l = .30 if i % 2 else .22; b = .055; p = [(math.sin(a - b * 1.7) * .19, math.cos(a - b * 1.7) * .19), (math.sin(a - b * .5) * (.19 + l * .5), math.cos(a - b * .5) * (.19 + l * .5)), (math.sin(a + b * .6) * (.19 + l), math.cos(a + b * .6) * (.19 + l)), (math.sin(a + b * .9) * (.19 + l * .45), math.cos(a + b * .9) * (.19 + l * .45)), (math.sin(a + b * 1.7) * .19, math.cos(a + b * 1.7) * .19)]; path([XY(x, y + .0) for x, y in p], 1.3)
    d.arc([*XY(-.165, .165), *XY(.165, -.165)], 180, 360, 255, lw(2)); d.arc([*XY(-.11, .11), *XY(.11, -.11)], 180, 360, 255, lw(1.1))
    for j in range(5):                                                                   # the nest: branches over and under, wider above
        y0 = -.05 - .085 * j; w = (.47, .45, .40, .32, .20)[j]
        for s in (0, 1): path([XY(w * u, y0 - .10 * (1 - u * u) * .6 + .024 * math.sin(u * 13 + s * math.pi + j)) for u in np.linspace(-1, 1, 40)], 1.5)
        for s in (1, -1): path([XY(s * w * .96, y0 - .005), XY(s * (w + .055), y0 + .045)], 1.2)
    a = np.array(im.resize((256, 256), Image.LANCZOS), float); g = np.array(im.filter(ImageFilter.GaussianBlur(5 * k)).resize((256, 256), Image.LANCZOS), float); a = np.clip(a * 1.05 + g * .38, 0, 255).astype(np.uint8); o = np.zeros((256, 256, 4), np.uint8) + 255; o[..., 3] = a; Image.fromarray(o).save(out + "/magic_sign_vestal.png")
if __name__ == "__main__": OUT = sys.argv[1].rstrip("/"); paint(OUT); sigil(OUT); print(AT)
