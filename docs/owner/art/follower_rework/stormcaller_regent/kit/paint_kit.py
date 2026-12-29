"""Paints the two pictures of the Stormcaller Regent's attacks: the sheet of their solid things (magic_kit_stormcaller.png, 256 x 256, pixel art) and their royal seal (magic_sign_stormcaller.png, white on clear, SQUARE: it fills the whole picture).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"gold": (0, 0, 64, 48), "band": (64, 0, 64, 32), "red": (128, 0, 64, 64), "hem": (64, 32, 64, 16), "drum": (192, 0, 64, 64), "cloud": (0, 48, 96, 80), "wisp": (96, 48, 32, 48), "lacq": (128, 64, 64, 48), "slate": (192, 64, 64, 48),
      "glass": (96, 96, 32, 48), "kite": (0, 128, 64, 64), "wood": (128, 112, 48, 24), "plume": (176, 112, 32, 48), "comb": (208, 112, 24, 24), "ruby": (232, 112, 16, 16), "light": (232, 128, 16, 16), "iron": (208, 136, 24, 24), "wheel": (64, 144, 64, 64),
      "letters": (128, 144, 48, 24), "cushion": (128, 168, 48, 40), "horse": (176, 160, 80, 48), "inner": (0, 192, 64, 32), "sand": (0, 224, 64, 32), "eye": (232, 144, 16, 16), "rope": (64, 208, 64, 16), "breast": (128, 208, 64, 48), "lining": (64, 224, 64, 32), "pale": (192, 208, 64, 48)}
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    def dot(n, mask, colour): x, y, w, h = AT[n]; P[y:y + h, x:x + w, :3][mask] = H(colour)
    def blobs(w, h, size, seed):
        g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
        o -= o.min(); return o / o.max()
    grid = lambda w, h: np.mgrid[0:h, 0:w][::-1]
    def mask(w, h, draw, scale=4): im = Image.new("L", (w * scale, h * scale)); draw(ImageDraw.Draw(im), scale); return np.array(im.resize((w, h), Image.BOX)) > 110
    AU = (0x5A3414, 0x8A5A20, 0xBC862C, 0xE0B044, 0xF6D674, 0xFFF2BC); RED = (0x3E0814, 0x5C0E20, 0x86162A, 0xAE2034, 0xCE3A44, 0xE8686A); INK = (0x0C0A12, 0x17121E, 0x241C2C, 0x342A3E, 0x4E4258)
    CLD = (0x232A44, 0x303B5E, 0x43527E, 0x5D70A2, 0x8093C2, 0xA9BADF, 0xD6E1F5, 0xF6FAFF)
    x, y = grid(64, 48); n = 2.9 + (blobs(64, 48, 12, 51) - .5) * 1.8; n[::16] += 1.3; n[15::16] -= 1.8; n[(y % 16 == 7) & (x % 8 < 5)] += .9; n[(y % 16 == 8) & (x % 8 < 5)] -= 1.1; put("gold", n, AU)
    # the band of the crown: two rails, a row of rolling cloud scrolls between them
    x, y = grid(64, 32); n = 2.2 + (blobs(64, 32, 8, 5) - .5); n[(y < 4) | (y > 27)] = 4; n[(y == 4) | (y == 31)] = 1; n[(y == 0) | (y == 28)] = 5; n[y == 27] = 1
    for c in range(4): cx = 8 + 16 * c; r = np.hypot(x - cx, (y - 16) * 1.0); a = np.arctan2(y - 16, x - cx); s = np.abs((r - 1.4 - (a + math.pi) / (2 * math.pi) * 4) % 4 - 2); m = r < 8; n[m & (s < .9)] = 5; n[m & (s >= .9)] = 1.2
    put("band", n, AU)
    def cloth(w, h, seed): x, y = grid(w, h); return 2.4 + 1.3 * np.sin(x / w * 6 * math.pi + 1.4 * np.sin(y / h * 3 + 1)) + (blobs(w, h, 12, seed) - .5) * 1.5
    put("red", cloth(64, 64, 11), RED); n = cloth(64, 32, 12) - 1.2; put("lining", n, RED)
    x, y = grid(64, 16); n = cloth(64, 16, 13); put("hem", n, RED); m = np.zeros((16, 64), bool)
    for c in range(4): cx = 8 + 16 * c; r = np.hypot(x - cx, y - 7); a = np.arctan2(y - 7, x - cx); m |= (r < 5.6) & (np.abs((r - (a + math.pi) / (2 * math.pi) * 3.2) % 3.2 - 1.6) < .75)
    dot("hem", m | (y > 12), 0xE0B044); dot("hem", y == 15, 0x8A5A20); dot("hem", y == 13, 0xF6D674)
    # drum skin: pale hide, a storm in three blue commas on it, tacks round the edge
    x, y = grid(64, 64); r = np.hypot(x - 31.5, y - 31.5); a = np.arctan2(y - 31.5, x - 31.5); n = 3.4 - (r / 32) ** 3 * 1.6 + (blobs(64, 64, 16, 21) - .5) * 1.4; put("drum", n, (0x8C7450, 0xB49A70, 0xD4BE94, 0xEAD9B4, 0xF8EED4))
    b = ((a / (2 * math.pi) * 3 + r / 22) % 1) < (1 - r / 24) * .62; dot("drum", b & (r > 3) & (r < 22), 0x2E4A9C); dot("drum", (np.abs(r - 24.5) < .8), 0x2E4A9C); dot("drum", (r > 29.4), 0xBC862C); dot("drum", (np.abs(r - 30.5) < 1.1) & ((a * 16 / math.pi) % 2 < .7), 0xFFF2BC)
    # the body of a thundercloud: round heaps, each bright on top and dark below; soft pixels
    def heaps(w, h, seed, many, size, lift=0.):
        g = np.random.RandomState(seed); x, y = grid(w, h); n = np.zeros((h, w)) + .8; z = np.zeros((h, w)) - 9
        for i in range(many):
            cx, cy, s = g.rand() * w, g.rand() * h, size * (.6 + .8 * g.rand())
            for ox in (-w, 0, w):
                for oy in (-h, 0, h): d = np.hypot(x - cx - ox, (y - cy - oy) * 1.15) / s; t = np.sqrt(np.maximum(0, 1 - d * d)) * s * .2 + i * .012; m = (d < 1) & (t > z); z[m] = t[m]; e = -(y - cy - oy) / s; n[m] = (2.2 + lift + 2.5 * e + .7 * -(x - cx - ox) / s + 1.0 * (d > .84) * (e > 0))[m]
        n = sum(np.roll(n, (i, j), (0, 1)) for i in (-1, 0, 1) for j in (-1, 0, 1)) / 9      # soft creases: heaps of vapour, not boulders
        return .9 + n * .9 + (blobs(w, h, 6, seed + 1) - .5) * .9
    put("cloud", heaps(96, 80, 31, 46, 14), CLD); put("horse", heaps(80, 48, 41, 40, 9, .1), CLD); put("pale", heaps(64, 48, 51, 26, 12, 1.2), (0x9AA2B4, 0xACB3C3, 0xBEC4D1, 0xCFD4DE, 0xDFE3EA, 0xEDF0F4, 0xF8F9FB, 0xFFFFFF))      # a cloud gets its colours from the game, here are only its curls
    x, y = grid(32, 48); put("wisp", 5.6 - y / 48 * 4.2 + (blobs(32, 48, 12, 61) - .5) * 2.4, CLD)
    x, y = grid(64, 48); n = 1.3 + (blobs(64, 48, 14, 71) - .5) * 1.4; n[:, ::16] = 3; put("lacq", n, INK); m = np.zeros((48, 64), bool)
    for c in range(2):
        cx = 16 + 32 * c
        for ox, oy, s in ((-5, 2, 4.2), (0, -1, 5.6), (6, 2, 4.4)): r = np.hypot(x - cx - ox, y - 18 - oy); m |= np.abs(r - s) < .75
        m |= (np.abs(y - 23) < .8) & (np.abs(x - cx) < 10)
        for k in range(12): m |= (np.abs(x - cx - (2.5 - k * .55 if k < 5 else -1 + (k - 5) * .7 if k < 8 else 1 - (k - 8) * .9)) < 1) & (np.abs(y - 26 - k) < .6)
    dot("lacq", m, 0xE0B044); dot("lacq", (y < 2) | (y > 45), 0xBC862C)
    x, y = grid(64, 48); row = y // 8; n = 2.2 + (blobs(64, 48, 8, 81) - .5) * 1.6; col = (x + 5 * (row % 2)) // 10; g = np.random.RandomState(9); tone = g.rand(8, 9); n += (tone[row, col] - .5) * 1.8; n[y % 8 == 7] = 0; n[y % 8 == 0] += 1; n[(x + 5 * (row % 2)) % 10 == 0] = .4; put("slate", n, (0x1E222E, 0x303646, 0x444C60, 0x5A6478, 0x747F94, 0x94A0B2))
    x, y = grid(32, 48); put("glass", 2.6 + (blobs(32, 48, 10, 91) - .5) * 3 + 1.4 * np.sin(x / 32 * 4 * math.pi), (0x3C7484, 0x5FA0A8, 0x8CC8C6, 0xBCE6DC, 0xE2F8EE, 0xFFFFFF))
    # the kite: scarlet silk in four fields, a gold sun with a calm face, a gold hem
    x, y = grid(64, 64); n = 3 + (blobs(64, 64, 14, 101) - .5) * 1.4 + .5 * np.sign((x - 31.5) * (y - 26)); put("kite", n, RED); dx, dy = x - 31.5, y - 30; r = np.hypot(dx, dy); a = np.arctan2(dy, dx); ray = np.abs(((a * 12 / (2 * math.pi)) % 1) - .5) * 2
    dot("kite", (r < 10 + 8.5 * ray) & (r > 9), 0xE0B044); dot("kite", (r < 9 + 5 * ray) & (r > 9), 0xF6D674); dot("kite", r <= 9.4, 0xBC862C); dot("kite", r <= 8.4, 0xF6D674); dot("kite", (r < 8) & (dy + dx * .4 < -3.4), 0xFFF2BC)
    dot("kite", (np.abs(np.abs(dx) - 3.5) < 1.6) & (np.abs(dy + 1.5) < .9), 0x86162A); dot("kite", (np.abs(dy - 3.6 + dx * dx * .08) < .8) & (np.abs(dx) < 4), 0x86162A)
    x, y = grid(48, 24); n = 2 + (blobs(48, 24, 8, 111) - .5) * 1.4; n[y % 6 == 0] = .6; n[y % 6 == 1] += .8; put("wood", n, (0x3A2214, 0x54321C, 0x744826, 0x946034, 0xB47E48))
    x, y = grid(32, 48); n = 2.8 + (blobs(32, 48, 10, 121) - .5) * 1.2; n[(np.abs(x - 15.5) < 1)] = 5; n[((x - 15.5).__abs__() * .9 + y) % 6 < 1.4] -= 1.7; n[((x - 15.5).__abs__() * .9 + y) % 6 > 4.8] += 1; put("plume", n, AU)
    x, y = grid(64, 48); n = 3 + (blobs(64, 48, 10, 125) - .5) * 1.0; q = (x + 4 * ((y // 6) % 2)) % 8 - 3.5; d = np.abs(np.hypot(q, y % 6) - 4.2); n[d < .8] = 1.2; n[(y % 6 < 2) & (np.abs(q) < 2)] = 4.6; put("breast", n, AU)
    put("comb", 3 + (blobs(24, 24, 8, 131) - .5) * 2, RED); x, y = grid(16, 16); put("ruby", 4.6 - np.hypot(x - 5, y - 5) / 3 + ((x + y) % 7 == 0), (0x6A0A1C, 0xA8142C, 0xE82A3E, 0xFF6A64, 0xFFC0B0, 0xFFFFFF)); put("light", np.zeros((16, 16)), (0xFFFFFF,))
    put("iron", 2 + (blobs(24, 24, 6, 141) - .5) * 2, (0x20222C, 0x343848, 0x4C5266, 0x6E768C, 0x9AA4B8)); x, y = grid(16, 16); put("eye", 5 - np.hypot(x - 7.5, y - 7.5) / 1.7, (0x2A50C8, 0x4E88F0, 0x8FC4FF, 0xDCF0FF, 0xFFFFFF))
    # a wheel seen from its side: red lacquer felloe with gold tyre, eight gold spokes, a boss
    x, y = grid(64, 64); r = np.hypot(x - 31.5, y - 31.5); a = np.arctan2(y - 31.5, x - 31.5); put("wheel", 2.6 + (blobs(64, 64, 10, 151) - .5) * 1.4 - (y - 32) / 40, AU); dot("wheel", (r > 22.5) & (r < 27.5), 0x86162A); dot("wheel", (np.abs(r - 23) < .7), 0x3E0814); dot("wheel", (np.abs(r - 25) < .8) & ((a * 16 / math.pi) % 4 < .8), 0xFFF2BC); dot("wheel", (r > 27.4) & (r < 28.4), 0x5A3414); dot("wheel", (np.abs(r - 8) < .7), 0x5A3414)
    # the letters of the winds, gold on lacquer: N E S W, 12 pixels each; two rows, so that both sides of a sign can be read
    put("letters", np.zeros((24, 48)) + 4, AU); L = ([(2, 9, 2, 1), (2, 1, 9, 9), (9, 9, 9, 1)], [(9, 1, 2, 1), (2, 1, 2, 9), (2, 9, 9, 9), (2, 5, 7, 5)], [(9, 1, 2, 1), (2, 1, 2, 5), (2, 5, 9, 5), (9, 5, 9, 9), (9, 9, 2, 9)], [(1, 1, 3, 9), (3, 9, 5.5, 3), (5.5, 3, 8, 9), (8, 9, 10, 1)])
    for i, s in enumerate(L): m = mask(48, 24, lambda D, k: [D.line([(12 * i + .6 + q[0]) * k, (1 + q[1]) * k, (12 * i + .6 + q[2]) * k, (1 + q[3]) * k], 255, int(1.9 * k)) for q in s]); dot("letters", m, 0x3E0814)
    x, y = grid(48, 40); n = 3 + (blobs(48, 40, 10, 161) - .5) * 1.2; d = np.minimum((x + y) % 16, (x - y) % 16); n[d == 0] = 1; n[d == 1] = 4.6; put("cushion", n, RED); dot("cushion", ((x + y) % 16 < 2) & ((x - y) % 16 < 2), 0xF6D674)
    put("inner", 1.2 + (blobs(64, 32, 8, 171) - .5) * 1.4, AU); put("sand", 2.4 + (blobs(64, 32, 4, 181) - .5) * 3, (0x6A5A34, 0x8E7A48, 0xB49E62, 0xD4C084, 0xEADCA8)); x, y = grid(64, 16); put("rope", 2.5 + 1.6 * np.sin((x + y * 1.4) * .8), RED)
    X0, Y0, w, h = AT["pale"]; P[Y0:Y0 + h, X0:X0 + w, 3] = (150 + 105 * blobs(w, h, 12, 57)).astype(np.uint8)      # how long each speck of cloud stays while it thins out
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_stormcaller.png"))

    # ------------------------------------------------------------ the royal seal, all of it straight-edged: a double frame with letters of its own, notched corners with a drop in each; the crown on top, the cloud under it, and the fork of lightning out of the cloud
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda x, y: (k + x * k, k - y * k)
    def line(p, w, close=False): p = [C(*q) for q in p]; p = p + [p[0]] if close else p; D.line(p, fill=255, width=int(w * k), joint="curve"); [D.ellipse([q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2], fill=255) for q in p]
    def fill(p, c=255): D.polygon([C(*q) for q in p], fill=c)
    def frame(s, c, w): line([(-s + c, s), (s - c, s), (s - c, s - c), (s, s - c), (s, -s + c), (s - c, -s + c), (s - c, -s), (-s + c, -s), (-s + c, -s + c), (-s, -s + c), (-s, s - c), (-s + c, s - c)], w, True)
    frame(.955, .20, .026); frame(.905, .20, .010); frame(.665, .0, .010); frame(.625, .0, .022)
    GL = [[(0, -1, 0, 1), (-1, .2, 0, 1, 1, .2)], [(-1, -1, -1, 1, 1, 1), (-1, 0, .6, 0)], [(-1, 1, 1, 1), (1, 1, -1, -1, 1, -1)], [(-1, -1, 0, 1, 1, -1), (0, -1, 0, -.2)], [(-1, 1, -1, -.4, 0, -1, 1, -.4, 1, 1)], [(0, 1, 0, -1), (-1, .4, 1, .4), (-.6, -.5, .6, -.5)], [(-1, -1, 1, 0, -1, 1), (.9, -1, .9, 1)]]
    for a in range(4):
        q = lambda x, y, a=a: [(x, y), (y, -x), (-x, -y), (-y, x)][a]
        for i in range(8):
            x0 = -.525 + .15 * i
            for s in GL[(i * 3 + a * 2) % 7]: line([q(x0 + s[j] * .040, .785 + s[j + 1] * .058) for j in range(0, len(s), 2)], .018)
        fill([q(.87, .945), q(.935, .83), q(.90, .79), q(.84, .79), q(.805, .83)]); fill([q(.87, .87), q(.895, .83), q(.87, .815), q(.845, .83)], 0)
    # crown
    line([(-.33, .22), (-.40, .50), (-.20, .36), (-.11, .55), (0, .37), (.11, .55), (.20, .36), (.40, .50), (.33, .22)], .022, True); line([(-.31, .275), (.31, .275)], .012); [fill([(x, .245 + .05), (x + .022, .25), (x, .225), (x - .022, .25)]) for x in (-.2, 0, .2)]
    for x, y in ((-.40, .535), (-.11, .585), (.11, .585), (.40, .535)): D.ellipse([*C(x - .026, y + .026), *C(x + .026, y - .026)], fill=255)
    # cloud: arcs of its heaps, a flat foot
    heap = [(-.36, -.03, .13), (-.17, .06, .15), (.05, .07, .16), (.25, .03, .14), (.40, -.05, .10)]; body = Image.new("L", (N, N)); B = ImageDraw.Draw(body)
    for x, y, r in heap: B.ellipse([*C(x - r, y + r), *C(x + r, y - r)], fill=255)
    B.rectangle([*C(-.42, -.02), *C(.44, -.15)], fill=255); B.ellipse([*C(-.50, -.02), *C(-.34, -.15)], fill=255); B.ellipse([*C(.36, -.02), *C(.52, -.15)], fill=255)
    b = np.array(body); e = np.array(body.filter(ImageFilter.MinFilter(3))); inner = np.array(body.resize((512, 512)).filter(ImageFilter.MinFilter(11)).resize((N, N))); im = Image.fromarray(np.maximum(np.where(b > 0, 0, np.array(im)), np.where((b > 128) & (inner < 128), 255, 0)).astype(np.uint8)); D = ImageDraw.Draw(im)
    for x, y, r, a0, a1 in ((-.17, .02, .10, 200, 330), (.05, .02, .11, 210, 340), (.25, -.01, .09, 200, 330)): D.arc([*C(x - r, y + r), *C(x + r, y - r)], a0, a1, fill=255, width=int(.012 * k))
    # the fork: one stem that breaks twice, two arms with barbs
    fill([(-.035, -.16), (.075, -.16), (.03, -.29), (.10, -.29), (-.055, -.59), (-.01, -.37), (-.075, -.37)])
    for s in (-1, 1): line([(s * .17, -.17), (s * .23, -.28), (s * .16, -.33), (s * .25, -.47)], .024); fill([(s * .27, -.55), (s * .215, -.45), (s * .29, -.45)]); line([(s * .34, -.17), (s * .39, -.27), (s * .33, -.31), (s * .38, -.40)], .013)
    [line([(s * .49, y), (s * .56, y - .05), (s * .49, y - .10)], .012) for s in (-1, 1) for y in (.42, .28, -.28, -.42)]
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(14)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.12 + np.array(soft, float) * .45, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o).save(os.path.join(OUT, "magic_sign_stormcaller.png"))
