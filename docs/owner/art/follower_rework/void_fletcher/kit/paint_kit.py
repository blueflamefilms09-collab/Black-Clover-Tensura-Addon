"""Paints the two pictures of the Void Fletcher's attacks: the sheet of their solid things (magic_kit_fletcher.png, 256 x 256, pixel art; "flow" and "comb" run right across and repeat along u) and her casting sigil (magic_sign_fletcher.png, white on clear: a drawn bow, a closed eye, the paths of the stars).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"flow": (0, 0, 256, 48), "cloth": (0, 48, 128, 64), "lining": (128, 48, 64, 64), "iris": (192, 48, 64, 64), "obel": (0, 112, 64, 48), "glass": (64, 112, 64, 48), "gold": (128, 112, 48, 48), "bottle": (176, 112, 48, 48), "sun": (224, 112, 32, 32), "white": (224, 144, 16, 16), "eye": (240, 144, 16, 16),
      "bone": (0, 160, 64, 48), "star": (64, 160, 48, 48), "spider": (112, 160, 48, 48), "turf": (160, 160, 32, 32), "dirt": (192, 160, 32, 32), "vane": (224, 160, 32, 32), "silk": (0, 208, 96, 16), "ray": (96, 208, 48, 48), "spool": (144, 208, 32, 32), "belly": (176, 208, 48, 48), "leg": (0, 224, 64, 16), "ink": (224, 192, 32, 32), "thread": (0, 240, 96, 16)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp, alpha=255): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = alpha
    def dot(n, mask, colour): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(colour)
    def noise(w, h, size, seed):
        """soft pixels that repeat at every edge"""
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; i, j = fy.astype(int), fx.astype(int); fy, fx = fy - i, fx - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda b, c: a[(i + b) % a.shape[0], (j + c) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    grid = lambda w, h: np.mgrid[0:h, 0:w][::-1]
    AU = (0x43230E, 0x744818, 0xA87424, 0xD8A23A, 0xF4D070, 0xFFF1BC); NI = (0x07040F, 0x0F0820, 0x1A0F36, 0x2A1950, 0x42267A, 0x643AAE, 0x9460E0, 0xCDA6FF)
    def stars(n, count, seed, big=.25, colours=(0xCDA6FF, 0xF6EEFF)):
        x, y, w, h = AT[n]; g = np.random.RandomState(seed)
        for i in range(count):
            a, b = int(g.rand() * w), int(1 + g.rand() * (h - 2)); P[y + b, x + a, :3] = H(colours[i % 2]); P[y + b, x + a, 3] = 255
            if g.rand() < big:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): b2 = min(h - 1, max(0, b + dy)); P[y + b2, x + (a + dx) % w, :3] = H(0x8C58D8)
    # ---- the void as a liquid: v 0 its bright lip, below it bands that run, deeper and deeper; small stars swim in it. It goes on over the sides
    x, y = grid(256, 48); n = 3.0 + 1.5 * np.sin(x / 256 * math.tau * 3 + y * .22 + 1.6 * np.sin(y * .13)) * .5 + (noise(256, 48, 24, 3) - .5) * 3.4 - y / 48 * 1.6; n = np.where(np.abs(noise(256, 48, 32, 5) - .5) < .022, n + 1.8, n); lip = 3 + 2.2 * np.sin(x / 256 * math.tau * 6); n = np.where(y < lip, 7, np.where(y < lip + 2.5, 6, np.where(y < lip + 5, 5, n))); put("flow", n, NI, (140 + 115 * noise(256, 48, 16, 4)).astype(np.uint8)); stars("flow", 60, 11)
    # ---- the heavy night cloth of the lids: v 1 its hem at the edge of the lid. Long folds that run along it, star paths sewn in gold
    x, y = grid(128, 64); n = 2.7 + 1.0 * np.sin(y * .62 + 1.1 * np.sin(x / 128 * math.tau)) + (noise(128, 64, 16, 21) - .5) * 1.7 + .3 * ((x + y) % 2) + .8 * y / 64; put("cloth", n, NI[1:], (150 + 105 * noise(128, 64, 12, 22)).astype(np.uint8)); stars("cloth", 34, 23, .3)
    X0, Y0, *_ = AT["cloth"]
    for f in ([(8, 40), (20, 28), (34, 34), (46, 20), (58, 26)], [(70, 14), (84, 24), (98, 18), (110, 34), (122, 26)], [(66, 50), (80, 44), (92, 52), (106, 46)], [(12, 12), (26, 8), (36, 14)]):
        for (a, b), (c, d) in zip(f, f[1:]):
            l = int(math.hypot(c - a, d - b))
            for i in range(3, l - 2):
                if i % 3: P[Y0 + round(b + (d - b) * i / l), X0 + round(a + (c - a) * i / l)] = (*H(0xA87424), 255)
        for a, b in f:
            for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)): P[Y0 + b + dy, X0 + a + dx] = (*H(0xFFF1BC if dx == dy == 0 else 0xE4B24C), 255)
    dot("cloth", y == 58, 0x0F0820); dot("cloth", (y > 58), 0xD8A23A); dot("cloth", (y == 59) | (y == 63), 0xF4D070); dot("cloth", (y == 61) & (x % 4 < 2), 0x744818)
    x, y = grid(64, 64); n = 3.4 + (noise(64, 64, 16, 31) - .5) * 3 + .9 * np.sin(y * .4); put("lining", n, (0x1A0F36, 0x2C1858, 0x47248A, 0x6A38C0, 0x8E58E6, 0xB98CFF), (150 + 105 * noise(64, 64, 12, 32)).astype(np.uint8)); stars("lining", 34, 33, .4, (0xF6EEFF, 0xFFF1BC))
    # ---- the iris, unrolled: v 0 at the pupil (white-hot), v 1 outside; long fibres
    x, y = grid(64, 64); fib = noise(64, 64, 4, 41)[7] * 1.0; fib = np.tile(fib, (64, 1)); n = 6.6 - y / 64 * 7.2 + (fib - .5) * 3.2 + (noise(64, 64, 16, 42) - .5) * 1.4; n[y < 4] = 7; put("iris", n, (0x12082A, 0x2A1458, 0x4C2496, 0x7438D0, 0xA25CF6, 0xCB92FF, 0xEACBFF, 0xFFFAFF))
    # ---- black obelisk glass, violet light in the cracks
    x, y = grid(64, 48); n = 1.3 + (noise(64, 48, 16, 51) - .5) * 2.0 + 1.2 * (((x * .7 + y) % 23) < 2); put("obel", n, (0x08050F, 0x120B20, 0x1E1432, 0x302248, 0x4A386A))
    c = noise(64, 48, 16, 52); d = noise(64, 48, 16, 53); m = np.minimum(np.abs(c - .5), np.abs(d - .5) * 1.3); dot("obel", m < .055, 0x5A24B0); dot("obel", m < .032, 0xA050FF); dot("obel", m < .012, 0xF0D2FF)
    # ---- dark night glass with depth: big facets of violet, stars deep in it (the animals)
    x, y = grid(64, 48); n = 2.4 + (noise(64, 48, 24, 61) - .5) * 3.4 + 1.2 * (((x + y * .8) % 19) < 2) + .5 * (((x - y * .6) % 31) < 4); put("glass", n, (0x0E0722, 0x1C0F42, 0x301C6C, 0x4A2C9C, 0x6E46CC, 0xA47CF4)); stars("glass", 22, 62, .4)
    x, y = grid(48, 48); n = 3 + (noise(48, 48, 12, 71) - .5) * 2; n[y % 16 == 0] -= 1.3; n[y % 16 == 1] += 1.1; put("gold", n, AU)
    # ---- blown violet glass: thick, lighter at the rim, two long reflections, small bubbles
    x, y = grid(48, 48); n = 2.5 + (noise(48, 48, 16, 81) - .5) * 1.6 + 1.0 * np.cos(x / 48 * math.tau); n[(np.abs(x - 11 - y * .05) < 2.2) & (y > 6) & (y < 40)] = 6; n[(np.abs(x - 16 - y * .05) < .8) & (y > 10) & (y < 30)] = 5; put("bottle", n, (0x25104E, 0x3E1C80, 0x5E30B4, 0x8450DC, 0xAC7CF6, 0xD8B6FF, 0xFFFFFF)); g = np.random.RandomState(8)
    for i in range(9): a, b = 20 + g.rand() * 26, 4 + g.rand() * 40; r = np.hypot(x - a, y - b); dot("bottle", (r < 2.2) & (r > 1.2), 0xBE94FF)
    x, y = grid(32, 32); n = 3.6 + (noise(32, 32, 8, 91) - .5) * 4.6; put("sun", n, (0xE07010, 0xF49A1C, 0xFFBE3A, 0xFFDA6E, 0xFFF0B0, 0xFFFCEC)); put("white", np.zeros((16, 16)), (0xFFFFFF,))
    x, y = grid(16, 16); r = np.hypot(x - 7.5, y - 7.5); put("eye", 5.6 - r / 1.6, AU); dot("eye", r < 2, 0xFFFFFF)
    # ---- the fish out of the deep sky: black glass bone, pale lilac along the ridges, fine growth lines
    x, y = grid(64, 48); n = 1.8 + (noise(64, 48, 16, 101) - .5) * 2.0 + .9 * (y % 9 == 0) + .5 * np.sin(x * .5 + y * .2); n[(noise(64, 48, 12, 102) > .80)] += 1.6; put("bone", n, (0x0C0818, 0x191230, 0x2A1F4C, 0x44346E, 0x6E569E, 0xAA8EDC))
    # ---- a star's facet: white-lilac, gold in the seams
    x, y = grid(48, 48); n = 4.2 + (noise(48, 48, 12, 111) - .5) * 2.4 - 1.6 * np.abs(y - 24) / 24; put("star", n, (0x7A4CD0, 0x9A70EA, 0xBC98FA, 0xD8C0FF, 0xEEE2FF, 0xFFFFFF)); dot("star", (x < 2), 0xF4D070)
    # ---- the spider: broad glass body, gold rimmed plates, stars in rows; the legs: joints in gold
    x, y = grid(48, 48); r = np.hypot(x - 23.5, (y - 23.5)); n = 3.2 - r / 14 + (noise(48, 48, 12, 121) - .5) * 1.8; put("spider", n, (0x0A0618, 0x160C32, 0x271658, 0x3E2484, 0x6038B8, 0x9664EC)); a = np.arctan2(y - 23.5, x - 23.5)
    dot("spider", np.abs(r - 21) < 1.1, 0xD8A23A); dot("spider", np.abs(r - 20) < .5, 0x744818); dot("spider", (np.abs(r - 13 - 2.5 * np.cos(a * 4)) < .8), 0xA87424); stars("spider", 14, 122, .5)
    for k in range(4): b = k * math.pi / 2; dot("spider", np.hypot(x - 23.5 - 8 * math.cos(b), y - 23.5 - 8 * math.sin(b)) < 1.8, 0xFFF1BC)
    x, y = grid(64, 16); n = 2.6 + (noise(64, 16, 8, 131) - .5) * 2 - np.abs(y - 6) * .15 + 1.2 * (y == 4); put("leg", n, (0x0E0722, 0x1C0F42, 0x301C6C, 0x4A2C9C, 0x7A54D8)); dot("leg", (x < 4) | (x > 60), 0xD8A23A); dot("leg", (x == 0) | (x == 4), 0x744818); dot("leg", (x % 12 == 8) & (np.abs(y - 8) < 2), 0xCDA6FF)
    x, y = grid(32, 32); put("turf", 2 + (noise(32, 32, 8, 141) - .5) * 3.6, (0x2E4A22, 0x3E6028, 0x507632, 0x66903E, 0x86AE54)); put("dirt", 2 + (noise(32, 32, 8, 142) - .5) * 3.4, (0x3A2618, 0x523722, 0x6C4A2E, 0x87603E, 0xA27A52)); dot("dirt", (y < 4 + 2 * np.sin(x * 1.3)), 0x507632)
    # ---- a feather of her arrows: dark at the quill, lilac at the edge, one gold bar
    x, y = grid(32, 32); n = 1.2 + 4.2 * y / 32 + .9 * (((x + y * .8) % 5) < 1.2) * -1 + (noise(32, 32, 8, 151) - .5); put("vane", n, (0x1A0F36, 0x2E1A60, 0x4C2C94, 0x7448CC, 0xA47CF4, 0xDCC4FF)); dot("vane", (np.abs(x - 22 - y * .3) < 1.1), 0xD8A23A)
    x, y = grid(96, 16); n = 3.2 + 1.8 * np.sin((x * .9 + y * 1.5) * .7) - np.abs(y - 7.5) * .22; put("silk", n, (0x4A2C8C, 0x7450C0, 0xA280E6, 0xC8AEFA, 0xE8DAFF, 0xFFFFFF)); n = 3.8 + 1.4 * np.sin((x * .9 + y * 1.5) * .6) - np.abs(y - 7.5) * .3; put("thread", n, AU)
    # ---- the thick rays of the star flower: v 0 the tip (lilac-white), v 1 the heart (gold)
    x, y = grid(48, 48); n = y / 48 * 5.4 + (noise(48, 48, 12, 161) - .5) * 1.0; put("ray", n, (0xFFFFFF, 0xEBDCFF, 0xC9A2FF, 0xB47AF4, 0xE2A24A, 0xFFD468)); dot("ray", np.abs(x - 23.5) < 1.2, 0xFFFFFF)
    x, y = grid(32, 32); n = 3 + 1.8 * np.sin(y * 1.6 + x * .10) + (noise(32, 32, 8, 171) - .5); put("spool", n, (0x4A2C8C, 0x7450C0, 0xA280E6, 0xC8AEFA, 0xF0E6FF))
    # ---- the burning belly of the fish: light through fog, white-gold in the middle, violet at the edge (v), it runs along u
    x, y = grid(48, 48); n = 5.6 - np.abs(y - 23.5) / 4.6 + (noise(48, 48, 16, 181) - .5) * 3; put("belly", n, (0x5A1E9C, 0x9A3CC8, 0xE0702A, 0xFF9C28, 0xFFC848, 0xFFE99A, 0xFFFDF0)); put("ink", np.zeros((32, 32)), (0x040208,))
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_fletcher.png"))

    # ------------------------------------------------------------ the sigil. Outer ring: two thin rounds, between them the paths of seven constellations, star by star; middle: sixteen feathers of an arrow, turned like the pages of a wheel;
    # inside: a drawn bow with a long arrow pointing up, and where the hand should be a closed eye with nine lashes, its seam sewn with five stitches
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k); g = np.random.RandomState(17)
    def circ(x, y, r, w=None, f=255): D.ellipse([*C(x - r, y + r), *C(x + r, y - r)], fill=f if w is None else None, outline=None if w is None else 255, width=int((w or 0) * k))
    def line(p, w): p = [C(*q) for q in p]; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in (p[0], p[-1])]
    fill = lambda p, f=255: D.polygon([C(*q) for q in p], fill=f)
    def star(x, y, r): fill([(x + math.sin(math.tau * i / 8) * (r if i % 2 == 0 else r * .3), y + math.cos(math.tau * i / 8) * (r if i % 2 == 0 else r * .3)) for i in range(8)])
    circ(0, 0, .985, .012); circ(0, 0, .822, .016); po = lambda a, r: (math.sin(a) * r, math.cos(a) * r)
    for i in range(7):
        a = math.tau * i / 7; pts = [po(a + math.tau / 7 * f, .903 + .045 * s) for f, s in zip((.06, .24, .42, .60, .78), g.choice([-1, -.3, .5, 1], 5))]; line(pts, .007)
        for j, p in enumerate(pts): star(*p, .034 if j % 2 else .052) if j != 2 else (circ(*p, .024, None, 0), circ(*p, .022, .007))
        line([po(a - .02, .965), po(a - .02, .842)], .008); line([po(a + .005, .965), po(a + .005, .842)], .004)
    circ(0, 0, .60, .010)
    for i in range(16): a = math.tau * i / 16; e = lambda r, d, a=a: po(a + d, r); fill([e(.625, 0), e(.66, .075), e(.77, .12), e(.735, .035)]); [line([e(.665 + .03 * j, .028 + .02 * j), e(.672 + .036 * j, .07 + .018 * j)], .004) for j in range(0)]; circ(*e(.70, .20), .010)
    bow = [(x, .22 + .20 * math.cos(x / .50 * math.pi / 2) - .16 * (abs(x) / .5) ** 3) for x in np.linspace(-.50, .50, 60)]; ins = [(x, y - .012 - .050 * math.cos(x / .5 * math.pi / 2) ** .7) for x, y in bow[::-1]]; fill(bow + ins)
    for s in (1, -1): line([(s * .50, .06), (s * .535, .10), (s * .525, .145)], .014)
    line([(-.50, .06), (0, -.13), (.50, .06)], .008); line([(0, -.13), (0, .49)], .014); fill([(0, .58), (.05, .455), (0, .49), (-.05, .455)]); [line([(0, y), (s * .045, y - .045)], .009) for s in (1, -1) for y in (-.03, -.06, -.09)]
    lid = lambda x: -.30 - .115 * (1 - (x / .34) ** 2); line([(x, lid(x)) for x in np.linspace(-.34, .34, 60)], .022); line([(x, -.30 + .07 * (1 - (x / .34) ** 2)) for x in np.linspace(-.34, .34, 60)], .008); line([(x, -.27 + .105 * (1 - (x / .40) ** 2)) for x in np.linspace(-.33, .33, 60)], .005)
    for i in range(9): x = -.29 + .0725 * i; l = .085 + .025 * math.cos(x * 5); line([(x, lid(x)), (x * 1.12, lid(x) - l * .6), (x * 1.32, lid(x) - l)], .010)
    for i in range(5): x = -.20 + .10 * i; line([(x - .012, lid(x) + .035), (x + .012, lid(x) - .030)], .009)
    for s in (1, -1): star(s * .43, -.17, .045); star(s * .30, .47, .030)
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(14)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.15 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_fletcher.png"))
