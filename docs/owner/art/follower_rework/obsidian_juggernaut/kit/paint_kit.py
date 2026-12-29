"""Paints the two pictures of the Obsidian Juggernaut's attacks: the sheet of their solid things (magic_kit_juggernaut.png, 256 x 256, pixel art) and their casting sigil (magic_sign_juggernaut.png, white on clear).
Rows F and T hold whole facets of volcanic glass (one tile = one face): sharp bright edges, shell-shaped breaks, violet-grey shine. The rest are plain surfaces.
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {**{f"F{i}": (32 * i, 0, 32, 32) for i in range(8)}, **{f"T{i}": (32 * i, 32, 32, 64) for i in range(8)},      # 0-3 four corners, 4-7 three corners (point at v 0)
      "basalt": (0, 96, 48, 64), "gold": (48, 96, 48, 48), "lava": (96, 96, 64, 48), "crust": (160, 96, 48, 48), "ember": (208, 96, 48, 64),
      "loaf": (0, 160, 64, 48), "brick": (64, 160, 48, 48), "door": (112, 144, 48, 80), "smoke": (160, 144, 48, 48), "iron": (208, 160, 48, 24), "white": (208, 184, 16, 16), "coal": (224, 184, 32, 32), "joint": (0, 208, 64, 16), "mirror": (160, 192, 48, 48), "root": (208, 216, 48, 32), "band": (0, 224, 112, 24), "clear": (112, 224, 48, 32), "earth": (48, 144, 64, 16), "cool": (64, 208, 48, 16)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    GLASS = (0x130D18, 0x211827, 0x31253A, 0x46364F, 0x614D6B, 0x8A7296, 0xB49EBF, 0xE0D0E6, 0xFFF6FF); LAVA = (0x7A1408, 0xB82C0C, 0xE8500F, 0xFF7C1C, 0xFFA636, 0xFFCF62, 0xFFF0B0)
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else on; a[on, :3] = v[on]; a[..., 3] = 255
    def blobs(w, h, size, seed):
        """soft noise 0..1 that repeats"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
            o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    def veins(w, h, seed, many, long_, wide=.7):
        """how near each pixel is to a branching crack (0 on it)"""
        g = np.random.RandomState(seed); d = np.full((h, w), 99.); yy, xx = np.mgrid[0:h, 0:w]; ways = [(g.rand() * w, g.rand() * h, g.rand() * 6.28, long_) for _ in range(many)]
        while ways:
            x, y, a, l = ways.pop()
            for i in range(l):
                d = np.minimum(d, np.hypot((xx - x + w / 2) % w - w / 2, (yy - y + h / 2) % h - h / 2)); a += (g.rand() - .5) * .9; x += math.cos(a); y += math.sin(a)
                if g.rand() < .06 and l > 10: ways.append((x, y, a + (1.1 if g.rand() < .5 else -1.1), l // 2))
        return d
    for i in range(8):                                                            # facets: a slanted light half, ripples of a shell-shaped break from one corner, bright edges
        for kind, h in (("F", 32), ("T", 64)):
            g = np.random.RandomState(i * 7 + h); yy, xx = np.mgrid[0:h, 0:32]; u, v = (xx + .5) / 32, (yy + .5) / h; cx, cy = g.choice([-.15, 1.15]), g.uniform(-.1, 1.1); r = np.hypot((u - cx) * 32, (v - cy) * h * (.75 if h == 64 else 1)) / 32
            lean = g.uniform(-.7, .7); half = (u - .5) + lean * (v - .5) + (blobs(32, h, 16, i + h) - .5) * .25; n = 1.6 + 1.3 * (half > .06) + (blobs(32, h, 16, i + 40 + h) - .5) * 1.4 + 1.1 * (1 - v)
            rip = (np.sin(r * (17 + 5 * g.rand()) * (1.4 - .4 * r)) > .82) & (r < 1.05) & (r > .25); n += rip * (1.9 - 1.3 * r)
            if i < 4: e = np.minimum(np.minimum(xx, 31 - xx), np.minimum(yy, h - 1 - yy)); lit = np.minimum(xx, yy)
            else: w = np.maximum(.5, (yy + 1) / h * 16); q = np.abs(xx - 15.5); e = np.minimum((w - q), h - 1 - yy); lit = np.where(xx < 16, w - q, 9)
            wear = blobs(32, h, 8, i + 3); n = np.where(e < 1.0, np.maximum(n - .8, .6), n); n = np.where((lit < 1.0) & (e < 1), 4.6 + 2.6 * (wear > .45), n); n = np.where((lit < 2) & (lit >= 1) & (e < 2), n + .8, n); n = np.where((lit < 1) & (e < 1) & (wear > .72), 8, n)
            put(f"{kind}{i}", n, GLASS)
    # basalt: long grooves down the column, a few lighter chips
    n = np.zeros((64, 48)); yy, xx = np.mgrid[0:64, 0:48]; n += 2.5 + (blobs(48, 64, 12, 5) - .5) * 2.4 + np.repeat((np.random.RandomState(2).rand(48) - .5)[None] * 1.8, 64, 0); n[:, [0, 47]] = 6; n[:, [1, 46]] = 4.6; n[0] = 6; n[1] = 5; n[-1] = 1; n[blobs(48, 64, 6, 8) > .86] += 2; put("basalt", n, GLASS)
    au = (0x4A240C, 0x7A4414, 0xB07422, 0xDCA63C, 0xF6CE68, 0xFFF0B8); n = 2.6 + (blobs(48, 48, 12, 51) - .5) * 2.2; n[::12] += 1.6; n[11::12] -= 1.4; put("gold", n, au)
    n = blobs(64, 48, 16, 12); f = np.abs(blobs(64, 48, 24, 13) - .5); put("lava", 1.5 + 2.6 * n + 1.7 * (f < .045) + .9 * (f < .10) - 1.2 * (blobs(64, 48, 8, 14) > .80), LAVA)
    CR = (0x120C10, 0x20161A, 0x332528, 0x4A3838, 0x665250, 0x8A7470); d = veins(48, 48, 21, 3, 34); n = 2.2 + (blobs(48, 48, 6, 22) - .5) * 3.4; put("crust", n, CR); put("crust", 4.6 - d * 2.4, LAVA, d < 1.25)
    d = veins(48, 64, 33, 3, 30); n = 2.2 + (blobs(48, 64, 10, 34) - .5) * 2.6; put("ember", n, GLASS); put("ember", 6.2 - d * 2.3, LAVA, d < 2.1)
    # a bread crust: burnt brown-black, blistered, ash like flour along the cuts
    d = veins(64, 48, 43, 5, 24); n = 2.6 + (blobs(64, 48, 6, 44) - .5) * 4.2; put("loaf", n, (0x1C100C, 0x331C12, 0x512C18, 0x754222, 0x9C6234, 0xC89058)); fl = blobs(64, 48, 8, 45); put("loaf", 3 + fl * 2, (0x9C8878, 0xB4A294, 0xCCBCAE, 0xE2D6C8, 0xF2EAE0), (fl > .80)); put("loaf", 5 - d * 2.6, LAVA, d < 1.0)
    yy, xx = np.mgrid[0:48, 0:48]; row = yy // 8; off = (xx + (row % 2) * 8) % 16; n = 2.2 + (blobs(48, 48, 6, 61) - .5) * 1.4 + ((row * 5 + (xx + (row % 2) * 8) // 16 * 3) % 4) * .5; n[(yy % 8 == 0) | (off == 0)] = 0; put("brick", n, (0x3A0E08, 0x7A200C, 0xB83A10, 0xE8621C, 0xFF9432, 0xFFC860))
    # the inside of a furnace door: a slab with a sunk panel, a burning grate of seven slits
    n = 2 + (blobs(48, 80, 12, 71) - .5) * 1.8; yy, xx = np.mgrid[0:80, 0:48]; e = np.minimum(np.minimum(xx, 47 - xx), np.minimum(yy, 79 - yy)); n[e == 0] = 7; n[e == 1] = 5; n[e == 6] = 0; n[e == 7] = 5; put("door", n, GLASS)
    for k in range(7): m = (np.abs(yy - (16 + 8 * k) - (np.abs(xx - 23.5) * .22)) < 1.7) & (e > 10); put("door", 6 - np.abs(xx - 23.5) * .16, LAVA, m)
    n = blobs(48, 48, 16, 81); put("smoke", 1.6 + 2.0 * n + 1.6 * (np.abs(blobs(48, 48, 24, 82) - .5) < .035), (0x241A20, 0x3A2A2E, 0x5C4238, 0x86603E, 0xB88A54, 0xE8C48C, 0xFFF4DC))
    n = np.zeros((24, 48)) + 3 + (blobs(48, 24, 6, 95) - .5) * 1.6; n[0:3] = 5; n[-3:] = 1; put("iron", n, LAVA); put("white", np.zeros((16, 16)), (0xFFFFFF,)); put("coal", 1 + blobs(32, 32, 8, 91) * 2.4, GLASS)
    n = np.zeros((16, 64)) + 5 - np.abs(np.arange(16) - 7.5)[:, None] * .55 + (blobs(64, 16, 8, 99) - .5) * 2; put("joint", n, LAVA)
    n = 1.0 + 2.2 * (np.sin((np.mgrid[0:48, 0:48].sum(0)) * .13 + blobs(48, 48, 24, 7) * 4) > .72) + (blobs(48, 48, 16, 17) - .5) * 1.3; put("mirror", n, GLASS)
    # the root of a crystal: dark red glass, light inside
    n = np.linspace(4.2, .2, 32)[:, None] + (blobs(48, 32, 8, 18) - .5) * 1.6; put("root", n, (0x1C0A10, 0x3E0E10, 0x6E1610, 0xA82A10, 0xE2561A, 0xFFA23C))
    n = 2.6 + (blobs(112, 24, 8, 27) - .5) * 1.6; n[0:3] = 4.6; n[3] = 1; n[-3:] = 1.6; n[-4] = 0.6; put("band", n, au); x, y, *_ = AT["band"]                # the shackle's band: a rim, rivets, a row of mountain signs
    for c in range(7, 112, 14):
        for k in range(5): P[y + 15 - (4 - abs(k - 2) * 2), x + c + k - 2:x + c + k - 1, :3] = H(0x4A240C)
        P[y + 9:y + 12, x + c + 6:x + c + 9, :3] = H(0xFFF0B8); P[y + 12, x + c + 6:x + c + 9, :3] = H(0x4A240C)
    n = 1.6 + 2.6 * blobs(48, 32, 16, 71) + 2.6 * (np.abs(blobs(48, 32, 24, 72) - .5) < .06); put("clear", n, (0x6A6AA6, 0x8690C6, 0xA8B8E0, 0xCADAF2, 0xE8F2FB, 0xFFFFFF))
    n = 2.2 + (blobs(64, 16, 6, 73) - .5) * 3.6; put("earth", n, (0x2C1A12, 0x44291A, 0x5E3B24, 0x7A5032, 0x946844))
    d = veins(48, 16, 74, 3, 22); n = 1.8 + (blobs(48, 16, 6, 75) - .5) * 3; put("cool", n, (0x1C0C0C, 0x34120E, 0x541A10, 0x7A2410)); put("cool", 4 - d * 2, LAVA, d < 1.2)
    # how high the stuff stands (alpha): it burns away along these heights; the colours are lifted by as much as the drawing darkens them
    for name in AT:
        x, y, w, h = AT[name]; a = .70 + .30 * blobs(w, h, 8, 200 + len(name) * 7 + x); k = .35 + .65 * a; P[y:y + h, x:x + w, :3] = np.clip(P[y:y + h, x:x + w, :3] / k[..., None], 0, 255); P[y:y + h, x:x + w, 3] = (a * 255).astype(int)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_juggernaut.png"))

    # ---------------------------------------------------------------- the sigil, cast like a mould: a ring that has been broken in four places with chain links lying across the breaks, foundry signs between, in the middle a fist standing under a mountain, lava runs down from the summit
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k)
    def line(p, w, close=False):
        p = [C(*q) for q in p]; p = p + [p[0]] if close else p; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in p]
    def fill(p, c=255): D.polygon([C(*q) for q in p], fill=c)
    pol = lambda r, a: (r * math.sin(a), r * math.cos(a)); arc = lambda r, a, b, w, n=60: line([pol(r, a + (b - a) * i / n) for i in range(n + 1)], w)
    for q in range(4):
        a = math.tau * q / 4; arc(.955, a + .17, a + math.tau / 4 - .17, .022); arc(.905, a + .20, a + math.tau / 4 - .20, .009)
        for s in (1, -1): line([pol(.955, a + s * .17), pol(.93, a + s * .145), pol(.905, a + s * .20)], .014)                                                             # the ragged ends
        for j, (o, tilt) in enumerate(((-.098, .5), (.098, -.5))):                                                                                                           # two links, torn apart, over each break
            c0 = V = pol(.915, a + o); u = (math.cos(a + tilt), -math.sin(a + tilt)); w = (-u[1], u[0]); P0 = [(c0[0] + u[0] * .068 * math.cos(g) + w[0] * .040 * math.sin(g), c0[1] + u[1] * .068 * math.cos(g) + w[1] * .040 * math.sin(g)) for g in np.linspace(.6 + (0 if j else math.pi), .6 + (0 if j else math.pi) + 5.3, 26)]; line(P0, .017)
    arc(.80, 0, math.tau, .010, 200); arc(.605, 0, math.tau, .018, 200); arc(.578, 0, math.tau, .006, 200)
    SIGNS = [[(-1, -1, 0, 1, 1, -1), (-.5, 0, .5, 0)], [(-1, 1, 1, 1, 0, -1, -1, 1)], [(-1, -1, -1, 1, 1, 1, 1, -1), (0, -1, 0, .3)], [(-1, 0, 1, 0), (0, 1, 0, -1), (-.6, -1, .6, -1)], [(-1, -1, 0, 0, 1, -1), (-1, .3, 0, 1, 1, .3)], [(-1, 1, -1, -.2, 0, -1, 1, -.2, 1, 1)]]
    for i in range(24):
        a = math.tau * (i + .5) / 24; o = pol(.7025, a); ux, uy = math.cos(a), -math.sin(a); vx, vy = math.sin(a), math.cos(a)
        for s in SIGNS[i * 5 % 6]: line([(o[0] + ux * s[j] * .036 + vx * s[j + 1] * .048, o[1] + uy * s[j] * .036 + vy * s[j + 1] * .048) for j in range(0, len(s), 2)], .013)
    line([(-.50, -.20), (-.36, .02), (-.29, -.03), (-.13, .30), (-.07, .26), (0, .47), (.08, .28), (.13, .32), (.30, .0), (.36, .05), (.50, -.20)], .020)                         # the mountain
    line([(-.01, .40), (-.045, .30), (.0, .23), (-.03, .15)], .012); line([(.03, .37), (.06, .27), (.03, .20)], .009); line([(-.23, .02), (-.19, -.06)], .008); line([(.21, .10), (.25, .0)], .008)
    for i in range(4): x = -.195 + .13 * i; line([(x - .058, -.13), (x - .05, .055 + .02 * (i in (1, 2))), (x + .05, .055 + .02 * (i in (1, 2))), (x + .058, -.13)], .014)          # the fist: four fingers, thumb, wrist, shackle
    line([(-.27, -.10), (-.27, -.235), (.215, -.235), (.27, -.13), (.255, -.05)], .016); line([(.26, -.12), (.10, -.175), (-.10, -.165), (-.13, -.13), (-.09, -.10), (.06, -.115)], .014)
    line([(-.17, -.235), (-.15, -.32)], .014); line([(.13, -.235), (.12, -.32)], .014); line([(-.20, -.32), (.17, -.32), (.17, -.40), (-.20, -.40)], .014, True)
    for x in (-.14, -.015, .11): fill([(x - .02, -.36), (x, -.34), (x + .02, -.36), (x, -.38)])
    for s, g0 in ((-1, 2.0), (1, -.8)): line([(s * .27 + .055 * math.cos(g), -.40 + .038 * math.sin(g)) for g in np.linspace(g0, g0 + 5.0, 22)], .013)
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(13)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.12 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_juggernaut.png"))
