"""Paints the two pictures of the Aurora Maid's attacks: the sheet of their solid things (magic_kit_maid.png, 256 x 256, pixel art, alpha 0 = cut out) and the lace her light leaves on the ground (magic_sign_maid.png, white on clear).
  python3 -B paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"porc": (0, 0, 64, 64), "aurora": (64, 0, 64, 64), "silver": (128, 0, 64, 64), "gold": (192, 0, 64, 32), "rim": (192, 32, 64, 16), "band": (192, 48, 64, 16),
      "cloth": (0, 64, 64, 64), "lace": (64, 64, 64, 32), "inside": (64, 96, 64, 32), "slats": (128, 64, 64, 48), "cork": (128, 112, 32, 16), "tea": (160, 112, 32, 16), "label": (192, 64, 64, 64),
      "draught": (0, 128, 64, 64), "crystal": (64, 128, 64, 64), "lens": (128, 128, 64, 64), "lensp": (192, 128, 64, 64), "roof": (0, 192, 64, 64), "glove": (64, 192, 64, 64), "orb": (128, 192, 64, 64), "teal": (192, 192, 32, 32), "pink": (224, 192, 32, 32), "brass": (192, 224, 64, 32)}
PORC = (0x7C8CB4, 0xABBAD8, 0xCFDCEE, 0xE9F1F8, 0xF9FCFD, 0xFFFFFF); GOLD = (0x623808, 0x9C6218, 0xD4962A, 0xF4C24C, 0xFFE086, 0xFFF6CC); SILVER = (0x2E3C5C, 0x5A6C92, 0x8E9FC0, 0xBCC9DF, 0xE2EAF5, 0xFFFFFF); BRASS = (0x4A2A08, 0x7C4C12, 0xB47A22, 0xDCA43A, 0xF6CC68, 0xFFF0B4)
TEAL = (0x06405C, 0x0A6E84, 0x14A2A8, 0x2ED2C2, 0x82F2DC, 0xE2FFF8); PINK = (0x7A1660, 0xB8287E, 0xE84E9C, 0xFF84BC, 0xFFBEDC, 0xFFF0F8); BLUE = (0x16205E, 0x24369A, 0x3A5CD8, 0x5C8CF6, 0x98C0FF, 0xE4F0FF); NIGHT = (0x0A0E34, 0x121A52, 0x1C2A74)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); P[..., 3] = 255; H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def view(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, :3]
    def high(n): x, y, w, h = AT[n]; return P[y:y + h, x:x + w, 3]
    def put(n, idx, ramp): view(n)[:] = np.array([H(c) for c in ramp])[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]
    def grid(n): _, _, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def blobs(n, size, seed):
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .5; s //= 2
        o -= o.min(); return o / o.max()
    S = lambda a: np.sin(a * 2 * math.pi)
    ng = np.array([5, 4, 4, 3, 3, 3, 3, 2, 3, 2, 2, 2, 2, 1, 2, 1])
    def ramp3(k, cols):
        """colours along k 0..1"""
        k = np.clip(k, 0, 1) * (len(cols) - 1); i = np.minimum(k.astype(int), len(cols) - 2); C = np.array([H(c) for c in cols]); f = (k - i)[..., None]; return C[i] * (1 - f) + C[i + 1] * f
    def steps(img, n=10): return np.round(img / 255 * n) / n * 255
    y, x = grid("porc"); put("porc", 4.4 - 1.3 * (y / 63) + (blobs("porc", 16, 3) - .5) * .7 + .8 * ((x + 2 * y) % 61 < 3), PORC)
    # her painted porcelain: a night sky, an aurora of soft standing folds in it, stars, gold lines; it closes round the pot
    y, x = grid("aurora"); u = x / 64; w = view("aurora"); w[:] = np.array([H(c) for c in NIGHT])[np.clip(((y - 10) / 18 + (blobs("aurora", 16, 5) - .5)).astype(int), 0, 2)]
    for base, amp, ph, cols, tall in ((40, 5, .1, (0xFF84BC, 0x9A5CF0, 0x3A5CD8), 20), (47, 4, .55, (0xE2FFF8, 0x2ED2C2, 0x0A6E84), 24)):
        foot = base + amp * S(u + ph) + 2.2 * S(3 * u + ph * 2); k = (foot - y) / (tall + 5 * S(2 * u + ph)); on = (k > 0) & (k < 1); fold = .72 + .28 * S(8 * u + ph + .06 * S(2 * u)); a = np.where(on, np.clip(k * 9, 0, 1) * np.clip(1 - k, 0, 1) ** .7 * fold, 0)[..., None]; w[:] = np.clip(w * (1 - a) + steps(ramp3(k, cols)) * a, 0, 255)
    g = np.random.RandomState(7)
    for _ in range(16): a, b = g.randint(64), g.randint(10, 26); w[b, a] = H(0xFFFFFF)
    for a, b in ((9, 14), (40, 12), (55, 20)): w[b, a - 1:a + 2] = H(0xBFE8FF); w[b - 1:b + 2, a] = H(0xBFE8FF); w[b, a] = H(0xFFFFFF)
    for r, c in ((0, 4), (1, 3), (2, 1), (6, 3), (54, 3), (59, 4), (60, 3), (61, 1)): w[r] = H(GOLD[c])
    for r in (3, 4, 5, 55, 56, 57, 58, 62, 63): w[r] = H(PORC[4 if r < 60 else 2])
    w[56:58, ::4] = H(TEAL[2]); w[4, 2::4] = H(TEAL[2])
    # silver: a polished bowl, sky above, a dark horizon, light again underneath
    y, x = grid("silver"); v = y / 63; n = np.interp(v, (0, .10, .22, .34, .46, .52, .58, .72, .86, 1), (5, 4.6, 3.6, 4.8, 4.2, 1.4, .8, 2.4, 3.6, 2.2)) + .35 * S(x / 64 * 2 + v) + (blobs("silver", 16, 11) - .5) * .8; put("silver", n, SILVER); w = view("silver")
    for c, r in ((0, 26), (32, 26)):                                 # an engraved garland
        d = np.abs(y - (r + 5 * np.sin((x - c) / 32 * math.pi))) < .8; q = d & (x >= c) & (x < c + 32); w[q] = H(SILVER[1]); w[np.roll(q, 1, 0) & ~q] = H(SILVER[5]); d = np.hypot(x - c - 1, y - r + 1) < 3; w[d] = H(GOLD[3]); w[np.hypot(x - c - 1, y - r + 1) < 1.5] = H(TEAL[4])
    y, x = grid("gold"); put("gold", ng[y % 16] + (blobs("gold", 8, 21) - .5) * 1.1, GOLD)
    y, x = grid("rim"); put("rim", np.array([5, 4, 3, 1, 3, 3, 3, 3, 3, 3, 3, 3, 1, 3, 2, 1])[y], GOLD); w = view("rim"); d = np.hypot(x % 16 - 7.5, y - 7.5)
    for i in range(4): q = d[:, i * 16:i * 16 + 16]; z = w[:, i * 16:i * 16 + 16]; R_ = TEAL if i % 2 == 0 else PINK; z[q < 4] = H(R_[0]); z[q < 3.2] = H(R_[2]); z[q < 1.7] = H(R_[4])
    y, x = grid("band"); put("band", np.array([4, 3, 1, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3, 1, 3, 2])[y] + 0 * x, GOLD); w = view("band"); w[4:12] = H(PORC[4]); d = np.abs(np.abs((x % 16) - 7.5) + np.abs(y - 7.5) - 4) < .8; w[d] = H(TEAL[2]); w[np.hypot(x % 16 - 7.5, y - 7.5) < 1.4] = H(PINK[2])
    # a white table cloth, woven with pale blue flowers; its gold line near the hem is painted on the lace
    y, x = grid("cloth"); d = np.hypot((x % 32) - 15.5, (y % 32) - 15.5); a = np.arctan2((y % 32) - 15.5, (x % 32) - 15.5); n = 4.3 + (blobs("cloth", 16, 31) - .5) * .8 + .25 * ((x + y) % 2); n[(d < 6 + 5 * np.abs(np.cos(2.5 * a)))] = 3.0; n[d < 3] = 4.6; q = (np.abs((x % 32) - (y % 32)) < 1) | (np.abs((x % 32) + (y % 32) - 31) < 1); n[q & (d > 12)] = 2.6; put("cloth", n, PORC)
    # lace: hangs down from v 0, cut out
    y, x = grid("lace"); put("lace", 4.4 - .8 * (y / 31) + 0 * x, PORC); w = view("lace"); A = high("lace"); w[2:4] = H(GOLD[3]); w[4] = H(GOLD[1]); c = (x % 16) - 7.5; edge = 21 + 9 * np.sqrt(np.clip(1 - (c / 8) ** 2, 0, 1)); A[y > edge] = 0; hole = ((np.hypot(c, y - 20) < 5.4) & (np.hypot(c, y - 20) > 3.2) & ((np.abs(c) > .9) & (np.abs(y - 20) > .9))) | ((np.hypot(((x + 8) % 16) - 7.5, y - 12) < 2.2)) | ((y == 8) & (x % 4 < 2)); A[hole] = 0; w[(y > edge - 1.4)] = H(PORC[2])
    # the hollow of the silver dome
    y, x = grid("inside"); put("inside", 2.7 - 1.7 * (y / 31) + .5 * S(x / 64 * 2) + (blobs("inside", 16, 41) - .5) * .7, SILVER)
    # shutter: brass slats with dark gaps
    y, x = grid("slats"); put("slats", np.array([4, 3, 2, 1, 0, 0])[y % 6] + (blobs("slats", 8, 43) - .5) * .7, BRASS); w = view("slats"); q = (x < 4) | (x > 59) | (y < 3) | (y > 44); w[q] = np.array([H(c) for c in BRASS])[np.clip(3 + ((x + y) % 7 == 0).astype(int), 0, 5)][q]; w[(x == 4) | (x == 59)] = H(BRASS[0])
    y, x = grid("cork"); n = 2.4 + (blobs("cork", 8, 47) - .5) * 2.0; g = np.random.RandomState(9); n[g.rand(16, 32) < .10] = 0; put("cork", n, (0x5A3414, 0x8C5A2A, 0xB98246, 0xD8A866, 0xECC88C, 0xFFE8B8))
    y, x = grid("tea"); w = view("tea"); w[:] = steps(ramp3(.5 + .5 * S(x / 32 + y / 16 * .5) * .8 + (blobs("tea", 8, 49) - .5) * .5, (0xE84E9C, 0xFFB45C, 0xFFE8A8)), 9)
    # the label of the medicine: cream paper, gold frame, a heart in the aurora's colours, a line of writing
    y, x = grid("label"); put("label", 3.6 - .6 * (y / 63) + (blobs("label", 16, 51) - .5) * 1.0, (0xA88A5C, 0xD2B684, 0xEBD8AC, 0xF9EDCC, 0xFFF9E6, 0xFFFFFF)); w = view("label"); d = np.minimum(np.minimum(x, 63 - x), np.minimum(y, 63 - y)); w[d < 1] = H(0x8C6A3A); w[(d == 3) | (d == 4)] = H(GOLD[2]); w[d == 3] = H(GOLD[4])
    hx, hy = (x - 31.5) / 17, (30 - y) / 17 + .02; heart = (hx ** 2 + hy ** 2 - .62) ** 3 - 1.2 * hx ** 2 * hy ** 3 < 0; ring = heart & ~(np.roll(heart, 2, 0) & np.roll(heart, -2, 0) & np.roll(heart, 2, 1) & np.roll(heart, -2, 1)); w[heart] = steps(ramp3((y - 14) / 32 + .10 * S(x / 24), (0x2ED2C2, 0x5C8CF6, 0xFF6CB0)), 8)[heart]; w[ring] = H(BLUE[0]); w[(np.abs(x - 31.5) < 3) & (np.abs(y - 28) < 9) & heart] = H(0xFFFFFF); w[(np.abs(x - 31.5) < 9) & (np.abs(y - 28) < 3) & heart] = H(0xFFFFFF)
    for r, l in ((50, 20), (54, 14)):
        for i in range(-l, l, 5): w[r:r + 2, 32 + i:32 + i + 3 + (i % 2)] = H(BLUE[1])
    # the draught: teal at the foot, blue, pink on top, slow swirls and round bubbles in it, dark at the sides of the glass
    def brew(n, cols, seed, bub):
        y, x = grid(n); k = y / 63 + .10 * S(x / 64 * 2 + y / 63) + (blobs(n, 16, seed) - .5) * .30; w = view(n); w[:] = steps(ramp3(k, cols), 12); g = np.random.RandomState(seed)
        for _ in range(bub): a, b, r = g.randint(4, 60), g.randint(6, 60), g.choice((1.3, 2.2, 3.1)); d = np.hypot(x - a, y - b); q = np.abs(d - r) < .7; w[q] = np.clip(w[q] * .45 + H(0xFFFFFF) * .55, 0, 255); w[int(b - r * .4), int(a - r * .4)] = H(0xFFFFFF)
        for c in (9, 10, 41, 42): w[4:58, c] = np.clip(w[4:58, c] * .55 + H(0xFFFFFF) * .45, 0, 255)
    brew("draught", (0xFF7CB8, 0xE84E9C, 0x7A5CF0, 0x2C86E8, 0x14A2A8, 0x0A6E84), 61, 12)
    # cut crystal: diamonds, each with a light and a dark side
    y, x = grid("crystal"); a, b = (x + y) % 32, (x - y) % 32; n = 2.9 + .9 * S(x / 32) - .5 * (y / 63) + (blobs("crystal", 16, 63) - .5) * 1.0; n[(a == 1) | (b == 31)] -= 1.2; n[(a == 0) | (b == 0)] = 5; w = view("crystal"); w[:] = np.array([H(c) for c in (0x3C86B8, 0x6CB4DC, 0x9AD6EE, 0xC4ECF8, 0xE8FAFF, 0xFFFFFF)])[np.clip(np.round(n).astype(int), 0, 5)]
    # the eight great lenses: rings of ground glass round a bull's eye, teal or pink
    for n, R_ in (("lens", TEAL), ("lensp", PINK)):
        y, x = grid(n); d = np.hypot(x - 31.5, y - 31.5); w = view(n); k = np.where(d < 9, 5 - d / 9 * 1.2, 3.9 - (d - 9) / 34 * 2.9 + 1.1 * ((d % 6) < 2) - .9 * ((d % 6) > 4.6)); put(n, k, R_); w = view(n); w[d < 6] = H(0xFFFFFF); w[(d >= 6) & (d < 9)] = H(0xFFF0B8); w[d > 41] = H(R_[0])
    # her roof: scales of teal enamel under gold ribs
    y, x = grid("roof"); r_ = y // 8; c = (x + (r_ % 2) * 4) % 8 - 3.5; q = y % 8; n = 2.7 - .22 * q + (blobs("roof", 16, 71) - .5) * .9; n[(np.hypot(c, q - 1.5) > 5.2)] = .3; n[(q == 0)] += .9; put("roof", n, TEAL); w = view("roof"); w[:, :3] = H(GOLD[3]); w[:, 1] = H(GOLD[5]); w[:, 3] = H(TEAL[0]); w[60:] = H(GOLD[3]); w[59] = H(GOLD[1])
    # the glove of light: v 0 = finger tips pink, blue, teal to the wrist, with folds
    y, x = grid("glove"); k = y / 63 + (blobs("glove", 16, 73) - .5) * .25; w = view("glove"); w[:] = steps(ramp3(k, (0xFFBEDC, 0xFF7CB8, 0xA070F6, 0x5C8CF6, 0x2ED2C2, 0xA8FFE8)), 12); q = (x + (3 * S(y / 32)).astype(int)) % 16; w[q == 0] = np.clip(w[q == 0] * .7, 0, 255); w[q == 1] = np.clip(w[q == 1] * .6 + 102, 0, 255); w[56:58] = H(GOLD[4])
    # a round drop with a little aurora in it: v 0 = its top
    y, x = grid("orb"); w = view("orb"); w[:] = ramp3(y / 63, (0x7FD8F4, 0x4C9CEC, 0x4A60DC, 0x6A48C8))
    for base, ph, cols in ((44, .2, (0xFFD0E8, 0xFF6CB0, 0x8A4CE8)), (54, .7, (0xF0FFFA, 0x34E0C6, 0x2088D8))): foot = base + 5 * S(x / 64 + ph) + 2 * S(3 * x / 64); k = (foot - y) / 26; a = np.where((k > 0) & (k < 1), np.clip(k * 9, 0, 1) * np.clip(1 - k, 0, 1) ** .6 * (.75 + .25 * S(8 * x / 64)), 0)[..., None]; w[:] = np.clip(w * (1 - a) + steps(ramp3(k, cols)) * a, 0, 255)
    d = np.hypot((x - 20) / 1.4, y - 12); w[d < 5] = H(0xFFFFFF); w[np.hypot(x - 30, y - 18) < 1.6] = H(0xFFFFFF); w[:2] = H(0xD8F6FF); w[62:] = H(0xD8F6FF)
    for n, R_, s in (("teal", TEAL, 81), ("pink", PINK, 83)): y, x = grid(n); put(n, 3.0 - 1.2 * (y / 31) + (blobs(n, 8, s) - .5) * 1.2, R_)
    y, x = grid("brass"); put("brass", ng[y % 16] - .1 + (blobs("brass", 8, 85) - .5) * 1.2, BRASS)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_maid.png"))
    # ------------------------------------------------------------------ the lace of light: a round doily, twelve petals, scallops; in the corners the small pictures
    K = 4; im = Image.new("L", (256 * K, 256 * K), 0); D = ImageDraw.Draw(im); C = 128 * K; pt = lambda r, a: (C + r * K * math.cos(a), C + r * K * math.sin(a)); T = 2 * math.pi
    def circ(r, wd, f=255, c=(0, 0)): D.ellipse([C + (c[0] - r) * K, C + (c[1] - r) * K, C + (c[0] + r) * K, C + (c[1] + r) * K], outline=f, width=round(wd * K))
    def curve(ps, wd, f=255): D.line(ps, fill=f, width=round(wd * K), joint="curve")
    for r, wd, f in ((98, 3, 255), (92, 1.4, 200), (62, 2.2, 255), (30, 2.4, 255), (25, 1.2, 180)): circ(r, wd, f)
    for i in range(24):                                              # scallops with an eye each
        a = T * i / 24; x_, y_ = 103 * math.cos(a), 103 * math.sin(a); circ(13, 2.4, 255, (x_, y_)) ; circ(5, 1.8, 220, (107 * math.cos(a), 107 * math.sin(a)))
    D.ellipse([C - 96.6 * K, C - 96.6 * K, C + 96.6 * K, C + 96.6 * K], fill=0); circ(98, 3); circ(92, 1.4, 200); circ(62, 2.2); circ(30, 2.4); circ(25, 1.2, 180)
    for i in range(12):
        a = T * i / 12
        for s in (1, -1): curve([pt(31 + 58 * f, a + s * .235 * math.sin(math.pi * f ** .8)) for f in np.linspace(0, 1, 22)], 2.6); curve([pt(38 + 34 * f, a + s * .10 * math.sin(math.pi * f)) for f in np.linspace(0, 1, 14)], 1.4, 200)
        circ(3.2, 2.6, 255, tuple(np.array(pt(78, a)) / K - 128)); b = a + T / 24
        for s in (1, -1): curve([pt(64 + 24 * f, b + s * .07 * math.sin(math.pi * f)) for f in np.linspace(0, 1, 10)], 1.6, 230)
        for r in np.arange(66, 90, 6): curve([pt(r, b - .02), pt(r + 2, b + .02)], 1.2, 170)
    for i in range(6): a = T * i / 6; curve([pt(0, 0), pt(23, a)], 2.2); [curve([pt(12, a), pt(18, a + s * .42)], 1.6) for s in (1, -1)]
    im = im.resize((256, 256), Image.LANCZOS); A = np.array(im).astype(float); A = np.maximum(A, np.array(im.filter(ImageFilter.GaussianBlur(2.2))) * .55)
    q = np.mgrid[0:36, 0:36]; yy, xx = (q[0] - 17.5) / 17.5, (q[1] - 17.5) / 17.5; r = np.hypot(xx, yy); corner = lambda cy, cx, v: A.__setitem__((slice(cy, cy + 36), slice(cx, cx + 36)), np.clip(v, 0, 1) * 255)
    corner(0, 0, np.clip(1 - r, 0, 1) ** 1.6 * 1.25); corner(0, 220, np.clip(1.15 - 1.15 * (np.abs(xx) ** .55 + np.abs(yy) ** .55), 0, 1) * 1.9 + np.clip(1 - r * 3.2, 0, 1))
    corner(220, 0, np.clip(1.1 - np.abs(r - .72) * 9, 0, 1) * (.75 + .25 * np.cos(np.arctan2(yy, xx) + 2.3)) + np.clip(1 - np.hypot(xx + .32, yy + .36) * 5, 0, 1) + np.clip(.16 - .2 * (r - .72), 0, .16) * (r < .72))      # a bubble
    hx, hy = xx * 1.28, -yy * 1.28 + .10; corner(220, 220, np.clip(np.cbrt(hx ** 2 * hy ** 3 - (hx ** 2 + hy ** 2 - 1) ** 3) * 4, 0, 1))      # a heart
    out = np.full((256, 256, 4), 255, np.uint8); out[..., 3] = np.clip(A, 0, 255); Image.fromarray(out).save(os.path.join(OUT, "magic_sign_maid.png"))
