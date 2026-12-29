"""Paints the two pictures of nine newer attacks of the Last Bulwark: the sheet of the solid things (magic_kit_bulwarkb.png, 256 x 256, pixel art) and the seal of his gate (magic_sign_bulwarkb.png, white on clear).
  python3 bulwarkb_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"stone": (0, 0, 64, 64), "moss": (64, 0, 64, 64), "rock": (128, 0, 48, 48), "dark": (176, 0, 16, 48), "iron": (192, 0, 32, 48), "gold": (224, 0, 32, 48), "rivet": (128, 48, 64, 16), "goldband": (192, 48, 64, 16),
      "face": (0, 64, 64, 64), "beard": (64, 64, 64, 64), "paving": (128, 64, 48, 48), "earth": (176, 64, 48, 48), "wood": (224, 64, 32, 64), "horn": (0, 128, 64, 48), "shadow": (64, 128, 64, 64), "cloth": (128, 112, 48, 64), "root": (176, 112, 48, 24),
      "glow": (176, 136, 24, 24), "coal": (200, 136, 24, 24), "plate": (224, 128, 32, 48), "rag": (0, 176, 64, 80), "crack": (64, 192, 64, 64), "statue": (128, 176, 48, 48), "tuft": (176, 160, 32, 32), "grass": (208, 176, 48, 32), "slate": (176, 208, 80, 48), "link": (128, 224, 48, 32)}
STONE = (0x2B2E33, 0x474B52, 0x646970, 0x7F858C, 0x989EA4, 0xB3B8BC, 0xD0D4D6); IRON = (0x0C0D11, 0x17191F, 0x262930, 0x383C45, 0x50555F, 0x747A85, 0xA6ACB5); GOLD = (0x4A2A08, 0x7A4A10, 0xAE7418, 0xDC9E28, 0xF8C44A, 0xFFE07E, 0xFFF6C8); MOSS = (0x26401A, 0x3A5E22, 0x54802C, 0x74A03C, 0x98C054)
PALE = (0x4E4F4C, 0x70726E, 0x92948E, 0xB0B2AA, 0xCACCC2, 0xE2E4DA, 0xF6F6EE); EARTH = (0x24160E, 0x3A2416, 0x543520, 0x704A2E, 0x8E623E, 0xAC7E54); WOOD = (0x24130A, 0x3C2212, 0x56331C, 0x724728, 0x8E5E36, 0xAC7A4A); RED = (0x3A0610, 0x5C0A18, 0x801022, 0xA41A2C, 0xC82E3C, 0xE8545A); SHADE = (0x05040C, 0x0B0A1A, 0x15132E, 0x231F4C, 0x382F78, 0x5A4CB0, 0x9A8CF0); HORN = (0x0E0B0D, 0x1C1618, 0x2C2324, 0x413334, 0x5E4B48, 0x8A7268, 0xC4AC98)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(np.broadcast_to(idx, (h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else np.broadcast_to(on, (h, w)); a[on, :3] = v[on]; a[on, 3] = 255
    def blobs(w, h, size, seed, sx=1.):
        """soft noise that repeats at the edges"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, int(w / s / sx))); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def grid(n): x, y, w, h = AT[n]; yy, xx = np.mgrid[0:h, 0:w]; return w, h, xx, yy
    def veins(w, h, cells, seed):
        """how near a pixel is to the border between two cells: cracks"""
        g = np.random.RandomState(seed); p = g.rand(cells, 2) * (w, h); yy, xx = np.mgrid[0:h, 0:w]; xx = xx + 4 * (blobs(w, h, 8, seed + 5) - .5); yy = yy + 4 * (blobs(w, h, 8, seed + 6) - .5)
        d = np.sort(np.stack([np.hypot((xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2) for a, b in p]), 0); return d[1] - d[0]
    # hewn blocks: every one its own grey, a light upper edge, a dark joint, chipped corners; the second sheet has moss growing out of the joints
    def ashlar(n, seed, mid):
        w, h, xx, yy = grid(n); bh = 16; row = yy // bh; g = np.random.RandomState(seed); v = np.zeros((h, w))
        for r in range(h // bh):
            cuts = (0, 20, 43, 64) if r % 2 == 0 else (0, 11, 34, 53, 64)
            for a, b in zip(cuts, cuts[1:]):
                m = (row == r) & (xx >= a) & (xx < b); y = yy - r * bh; x = xx - a; e = b - a; q = mid + g.uniform(-.75, .75) + (blobs(w, h, 8, seed + r) - .5) * 1.5 + (g.rand(h, w) - .5) * .5
                q = np.where((y == 1) | (x == 1), q + 1.15, q); q = np.where((y == bh - 1) | (x == e - 1), q - 1.3, q); q = np.where((y == 0) | (x == 0), 0, q)
                for cx, cy in ((1, 1), (e - 1, 1), (1, bh - 1), (e - 1, bh - 1)):
                    if g.rand() < .4: q = np.where(np.abs(x - cx) + np.abs(y - cy) < g.randint(3, 5), .6, q)
                v[m] = q[m]
        put(n, v, STONE); return v
    ashlar("stone", 11, 3.9); ashlar("moss", 21, 3.6); w, h, xx, yy = grid("moss"); b = blobs(w, h, 16, 24) + .16 * (yy % 16 > 11) - .10 * ((yy % 16 > 3) & (yy % 16 < 9)); put("moss", 1 + b * 2.6 + (np.random.RandomState(4).rand(h, w) - .5) * 1.6, MOSS, b > .60)
    w, h, xx, yy = grid("rock"); c = veins(w, h, 7, 31); v = 3.7 + (blobs(w, h, 12, 32) - .5) * 2.6 + (np.random.RandomState(33).rand(h, w) - .5) * .8; v = np.where(c < 1.0, 1.0, np.where(c < 2.2, v + .8, v)); put("rock", v, STONE)
    put("dark", 0, (0x08070B,))
    for n, ramp, s, mid in (("iron", IRON, 41, 2.7), ("gold", GOLD, 47, 3.4)):
        w, h, xx, yy = grid(n); g = np.random.RandomState(s); put(n, mid + (blobs(w, h, 12, s) - .5) * 2.0 + (g.rand(h)[:, None] - .5) * .6 + (blobs(w, h, 4, s + 1) > .86) * 1.2 - (blobs(w, h, 6, s + 2) > .86) * 1.1, ramp)
    w, h, xx, yy = grid("rivet"); v = 2.6 + (blobs(w, h, 8, 51) - .5) * 1.4; v = np.where((yy == 0) | (yy == 15), .4, np.where((yy == 1), 4.4, np.where(yy == 14, 1.2, v))); d = np.hypot((xx % 16) - 7.5, yy - 7.5); v = np.where(d < 3.4, 4.9 - ((xx % 16) - 7.5 + yy - 7.5) * .45, np.where(d < 4.5, .3, v)); put("rivet", v, IRON)
    w, h, xx, yy = grid("goldband"); v = 3.5 + (blobs(w, h, 8, 55) - .5) * 1.2; v = np.where((yy == 0) | (yy == 15), .3, np.where(yy == 1, 5.6, np.where(yy == 14, 1.4, v))); a = np.abs((xx % 16) - 7.5); b = np.abs(yy - 7.5); v = np.where((np.abs(a + b - 5) < .8), .6, np.where(a + b < 2.6, 5.7, v)); put("goldband", v, GOLD)
    # the carved face: fine-grained stone, chisel marks; the beard: long strands side by side
    w, h, xx, yy = grid("face"); c = veins(w, h, 5, 61); v = 4.7 + (blobs(w, h, 16, 62) - .5) * 1.8 + (np.random.RandomState(63).rand(h, w) - .5) * .7 - ((xx + yy * 2) % 11 == 0) * .5; put("face", np.where(c < .8, 1.6, v), STONE)
    w, h, xx, yy = grid("beard"); s = (xx + 2.2 * np.sin(yy * math.tau / 32 + .4 * np.sin(xx * math.tau / 64))) % 8; v = 1.0 + 4.6 * np.sin(np.pi * s / 8) ** .8 + (blobs(w, h, 12, 65) - .5) * 1.4; put("beard", np.where(s < 1, .5, v), PALE)
    w, h, xx, yy = grid("paving"); e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy)); c = veins(w, h, 5, 71); v = 4.1 + (blobs(w, h, 12, 72) - .5) * 1.7 + (np.random.RandomState(73).rand(h, w) - .5) * .6; v = np.where(c < 1, 1.2, v); v = np.where(e == 0, .5, np.where((e == 1) & (xx + yy < w), 5.6, np.where(e == 1, 2.2, v))); put("paving", v, STONE); b = blobs(w, h, 12, 74); put("paving", b * 3, MOSS, (b > .66) & (e < 9))
    w, h, xx, yy = grid("earth"); g = np.random.RandomState(81); v = .8 + blobs(w, h, 8, 82) * 3.4 + g.rand(h, w) * 1.0; put("earth", v, EARTH)
    for i in range(9): a, b = g.randint(3, w - 5), g.randint(6, h - 4); d = np.hypot(xx - a, (yy - b) * 1.3); put("earth", 4.4 - (xx - a + yy - b) * .5, STONE, d < g.uniform(1.6, 3.0))
    w, h, xx, yy = grid("wood"); b = xx // 8; g = np.random.RandomState(84); v = 2.4 + g.rand(5)[b] * 1.2 + (blobs(w, h, 8, 85) - .5) * 1.0 + np.sin(yy * .5 + 5 * blobs(w, h, 16, 86)) * .5; v[xx % 8 == 0] = .2; v[xx % 8 == 1] += .9; put("wood", v, WOOD)
    w, h, xx, yy = grid("horn"); v = 2.0 + 1.5 * np.sin(xx * math.tau / 16 + 1.5 * np.sin(yy * math.tau / 48)) + (blobs(w, h, 12, 91, 2) - .5) * 2.0 + 2.4 * np.exp(-((yy - 12) / 4.) ** 2); put("horn", v, HORN)
    # shadow water: ink with long bright veins that run downward
    w, h, xx, yy = grid("shadow"); q = blobs(w, h, 32, 93) * 5 + (xx + 4 * np.sin(yy * math.tau / 64)) * math.tau / 16; r = np.abs(np.sin(q)); put("shadow", 1.1 + (blobs(w, h, 12, 94) - .5) * 2.2 + 4.6 * np.clip(r - .80, 0, 1) * 5 * blobs(w, h, 16, 95), SHADE)
    # the red banner: folds, a gold hem, the gate as its field sign, a torn foot
    w, h, xx, yy = grid("cloth"); v = 2.7 + 1.1 * np.sin(xx * math.tau / 16 + yy * .05) + (blobs(w, h, 8, 96) - .5) * 1.2; put("cloth", v, RED); put("cloth", 3.4 + (xx + yy) % 3 * .6, GOLD, (xx < 3) | (xx >= w - 3) | (yy < 4)); g_ = ((np.abs(xx - 23.5) < 12) & (yy > 18) & (yy < 40)) & ~((np.abs(xx - 23.5) < 5) & (yy > 27)) & ~((yy < 23) & ((xx - 12) % 8 < 3)); put("cloth", 4.2, GOLD, g_)
    x, y, _, _ = AT["cloth"]; tear = 55 + 6 * np.abs(((np.arange(w) * 3) % 24) / 12. - 1) + np.random.RandomState(5).randint(0, 3, w); P[y:y + h, x:x + w][yy > tear[None, :]] = 0
    w, h, xx, yy = grid("root"); put("root", 1.2 + 2.6 * np.sin(np.pi * (yy + .5) / h) + np.sin(xx * .5 + yy * .8) * .7, EARTH)
    w, h, xx, yy = grid("glow"); put("glow", 5.6 - np.hypot(xx - 11.5, yy - 11.5) * .16 + (blobs(w, h, 6, 97) - .5) * 1.0, (0xB85A08, 0xE07E10, 0xF8A420, 0xFFC440, 0xFFDC70, 0xFFF0A8))
    w, h, xx, yy = grid("coal"); c = veins(w, h, 7, 98); put("coal", 1.0 + (blobs(w, h, 6, 99) - .5) * 2, IRON); put("coal", 5.0 - c * 1.5, (0x7A1C04, 0xB43206, 0xE85A0A, 0xFF8E1E, 0xFFC040, 0xFFE890), c < 2.4)
    w, h, xx, yy = grid("plate"); e = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy)); v = 4.2 + (blobs(w, h, 12, 101) - .5) * .9 - yy / h * 1.0; v = np.where(e == 0, 1.2, np.where(e == 1, 6, np.where(e == 3, 2.2, v))); put("plate", v, GOLD)
    # a torn rag of shadow: ragged, with holes
    w, h, xx, yy = grid("rag"); v = 1.2 + 1.5 * np.sin(xx * math.tau / 21 + yy * .06) + (blobs(w, h, 12, 103) - .5) * 2.2; edge = 5 + 9 * blobs(w, h, 12, 104); on = (xx > edge * .7) & (w - 1 - xx > edge * .7) & (yy > 3 * blobs(w, h, 6, 106)) & (yy < h - 24 * np.abs(((xx * 2.6) % 32) / 16. - 1) - 2 * blobs(w, h, 6, 107)); on &= ~((blobs(w, h, 12, 108) > .80) & (yy > 20)); on[:2] = on[-2:] = False; put("rag", v, SHADE, on)
    # cracks full of light, white-gold on nothing
    w, h, xx, yy = grid("crack"); c = veins(w, h, 6, 111); x, y, _, _ = AT["crack"]; a = np.clip(1 - c / 2.6, 0, 1) * np.clip((1 - np.hypot(xx - 31.5, yy - 31.5) / 34) * 3, 0, 1); P[y:y + h, x:x + w, :3] = 255; a[0] = a[-1] = 0; a[:, 0] = a[:, -1] = 0; P[y:y + h, x:x + w, 3] = np.round(255 * a)
    w, h, xx, yy = grid("statue"); c = veins(w, h, 4, 113); v = 4.0 + (blobs(w, h, 12, 114) - .5) * 2.0 + (np.random.RandomState(115).rand(h, w) - .5) * .6; put("statue", np.where(c < .7, 1.8, v), PALE); b = blobs(w, h, 12, 116); put("statue", b * 3.4, MOSS, b > .80)
    w, h, xx, yy = grid("tuft"); on = np.zeros((h, w), bool); v = np.zeros((h, w)); g = np.random.RandomState(119)
    for i in range(13):
        x0 = 4 + i * 2 + g.randint(0, 2); top = g.randint(2, 18); lean = (i - 6) * .55 + g.uniform(-2, 2)
        for y_ in range(top, h): f = 1 - (y_ - top) / (h - top); q = 2 if f < .55 else 1; a = min(w - q, max(0, int(round(x0 + lean * f * f)))); on[y_, a:a + q] = True; v[y_, a:a + q] = 1 + 2.6 * f + (i % 3) * .4
    put("tuft", v, MOSS, on)
    w, h, xx, yy = grid("grass"); put("grass", g.rand(h, w) * 2.6 + blobs(w, h, 8, 121) * 1.8 - .2, MOSS)
    w, h, xx, yy = grid("slate"); row = yy // 12; o = (xx + (row % 2) * 8) % 16; idx = (xx + (row % 2) * 8) // 16; g = np.random.RandomState(123); v = 2.2 + g.rand(5, 7)[np.minimum(row, 4), idx] * 1.4 + (yy % 12 == 10) * 1.1; v[(yy % 12 == 11) | (o == 0)] = .2; put("slate", v, (0x14181F, 0x232A35, 0x35404E, 0x4A586A, 0x647488, 0x8494A8))
    w, h, xx, yy = grid("link"); put("link", 2.2 + 2.6 * np.sin(np.pi * (yy % 16 + .5) / 16) + (blobs(w, h, 8, 125) - .5) * 1.4, IRON)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_bulwarkb.png"))
    # ------------------------------------------------ the seal of the gate: two rails with battlements between them; a band of keys and slits; in the middle his gate, barred, with a key under it, over a ground of rays. Drawn four times as big
    N = 1024; S = Image.new("L", (N, N), 0); D = ImageDraw.Draw(S); c = N / 2; P2 = lambda r, a: (c + r * c * math.cos(a), c + r * c * math.sin(a)); T = math.tau
    def circle(r, w_, v=255): D.ellipse((c - r * c, c - r * c, c + r * c, c + r * c), outline=v, width=int(w_ * c))
    def poly(pts, v=255): D.polygon([tuple(p) for p in pts], fill=v)
    def arc(r0, r1, a0, a1, v=255): n = 6; poly([P2(r0, a0 + (a1 - a0) * i / n) for i in range(n + 1)] + [P2(r1, a1 - (a1 - a0) * i / n) for i in range(n + 1)], v)
    circle(.985, .022); circle(.825, .014)
    for i in range(24): a = T * i / 24; arc(.89, .963, a, a + T / 24 * .56, 215 if i % 2 else 255); arc(.84, .892, a - .01, a + T / 24, 150)
    for i in range(12):                                                          # the script: a key, a slit, a key, a slit
        a = T * (i + .5) / 12
        if i % 2: arc(.63, .79, a - .018, a + .018); arc(.69, .73, a - .06, a + .06)
        else:
            q = P2(.755, a); D.ellipse((q[0] - 17, q[1] - 17, q[0] + 17, q[1] + 17), outline=255, width=8); d = (math.cos(a), math.sin(a)); n = (-d[1], d[0]); L = lambda r, s: (c + r * c * d[0] + s * n[0], c + r * c * d[1] + s * n[1]); poly([L(.735, -5), L(.735, 5), L(.62, 5), L(.62, -5)]); poly([L(.66, 5), L(.66, 24), L(.645, 24), L(.645, 5)]); poly([L(.635, 5), L(.635, 20), L(.62, 20), L(.62, 5)])
        for s in (-1, 1): q = P2(.71, a + s * T / 48 * .98); D.ellipse((q[0] - 6, q[1] - 6, q[0] + 6, q[1] + 6), fill=220)
    circle(.605, .010); circle(.578, .020)
    for i in range(32): a = T * i / 32; poly([P2(.56, a - .022), P2(.56, a + .022), P2(.50 if i % 2 else .455, a)], 170)
    X = lambda x, y: (c + x * c, c + y * c)
    R_ = lambda x0, y0, x1, y1, v=255: poly([X(x0, y0), X(x1, y0), X(x1, y1), X(x0, y1)], v)
    for s in (-1, 1):                                                            # towers with merlons, a wall between them, the arch cut out
        a, b = sorted((s * .20, s * .36)); R_(a, -.20, b, .24); R_(a - .02, -.25, b + .02, -.19); [R_(a - .02 + .075 * k, -.31, a + .03 + .075 * k, -.24) for k in range(3)]; R_((a + b) / 2 - .012, -.10, (a + b) / 2 + .012, .04, 0)
    R_(-.20, -.13, .20, .24); [R_(-.17 + .10 * k, -.18, -.11 + .10 * k, -.12) for k in range(4)]; D.pieslice((c - .135 * c, c - .08 * c, c + .135 * c, c + .19 * c), 180, 360, fill=0); R_(-.135, .055, .135, .25, 0)
    for k in range(4): x = -.095 + .063 * k; R_(x - .009, -.045 if k in (1, 2) else 0, x + .009, .20); poly([X(x - .02, .20), X(x + .02, .20), X(x, .245)])
    for y in (.045, .125): R_(-.13, y - .007, .13, y + .007)
    R_(-.40, .275, .40, .30); poly([X(-.05, .33), X(.05, .33), X(0, .44)]); poly([X(-.045, -.36), X(.045, -.36), X(0, -.46)])
    S = S.resize((256, 256), Image.LANCZOS); A = np.zeros((256, 256, 4), np.uint8); A[..., :3] = 255; A[..., 3] = np.array(S); Image.fromarray(A).save(os.path.join(OUT, "magic_sign_bulwarkb.png"))
