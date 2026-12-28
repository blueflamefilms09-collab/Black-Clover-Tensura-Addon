"""Paints the two pictures of the Titan of Ash's attacks: the sheet of their solid things (magic_kit_titan.png, 256 x 256, pixel art: weathered statue stone, squared city blocks, old bronze, oak, hides, faded cloth, ash) and their casting sigil
(magic_sign_titan.png, white on clear: a city plan with towers, a sun wheel, an open hand; in its four free corners the ash of this follower: a heap, a second heap, a fall, a drift).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"marble": (0, 0, 96, 96), "ashlar": (96, 0, 64, 64), "voussoir": (160, 0, 48, 32), "moss": (208, 0, 48, 48), "pale": (160, 32, 48, 48), "meander": (96, 64, 64, 16), "letters": (96, 80, 112, 16), "gold": (208, 48, 24, 24), "dark": (232, 48, 24, 24), "light": (208, 72, 48, 24),
      "bronze": (0, 96, 48, 48), "plate": (48, 96, 48, 48), "oak": (96, 96, 48, 64), "hide": (144, 96, 48, 48), "cloth": (192, 96, 32, 64), "grass": (224, 96, 32, 32), "straw": (224, 128, 32, 32), "ash": (0, 144, 64, 48), "iron": (64, 144, 32, 32), "log": (144, 144, 32, 32), "bark": (176, 144, 16, 48),
      "fig": (0, 192, 64, 48), "cobble": (64, 176, 48, 48), "ember": (112, 176, 48, 32), "glass": (112, 208, 32, 32), "green": (144, 208, 32, 32), "rim": (192, 160, 64, 16), "shield": (192, 176, 48, 48), "eye": (240, 176, 16, 16), "crust": (176, 224, 64, 32), "bread": (240, 192, 16, 16), "fur": (240, 208, 16, 32), "strap": (64, 224, 48, 16), "sand": (112, 240, 48, 16)}
HEAP, HEAP2, FALL, DRIFT = (0, 0, 36, 36), (0, 220, 36, 36), (220, 0, 36, 36), (220, 220, 36, 36)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
    STONE = (0x3A322C, 0x574D45, 0x776C61, 0x968A7D, 0xB2A698, 0xCAC0B2, 0xDED6C9, 0xF0EADF); WARM = (0x4A3C30, 0x6B5847, 0x8B745E, 0xA88F76, 0xC0A98F, 0xD5C3AB, 0xE8DBC7, 0xF6EEDF); BRONZE = (0x2E1E12, 0x52361C, 0x7A5227, 0xA27236, 0xC6954C, 0xE2BC70, 0xF6E2A6); VERDI = (0x23443C, 0x376A5A, 0x559079, 0x7FB69A)
    WOOD = (0x24160E, 0x3B2616, 0x553921, 0x714E2E, 0x8C663F, 0xA98256); GOLD = (0xB87820, 0xE0A038, 0xF8C860, 0xFFE498, 0xFFF6D2)
    def grid(n): x, y, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(idx * np.ones((h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else on; a[on, :3] = v[on]; a[..., 3] = 255
    def cloud(n, size, seed):
        """soft spots 0..1 that repeat"""
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); o = np.zeros((h, w)); k, s = 1., size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; i, j = fy.astype(int), fx.astype(int); fy, fx = fy - i, fx - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda u, v: a[(i + u) % a.shape[0], (j + v) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    def cracks(n, seed, many, long_):
        """the way of a branching crack: how far each pixel is from it, and whether it lies right under it (the lit lower lip)"""
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); d = np.full((h, w), 99.); yy, xx = np.mgrid[0:h, 0:w]; ways = [(g.rand() * w, g.rand() * h, g.rand() * 6.28, long_) for _ in range(many)]
        while ways:
            x, y, a, l = ways.pop()
            for i in range(l):
                d = np.minimum(d, np.hypot((xx - x + w / 2) % w - w / 2, (yy - y + h / 2) % h - h / 2)); a += (g.rand() - .5) * 1.1; x += math.cos(a); y += math.sin(a)
                if g.rand() < .05 and l > 12: ways.append((x, y, a + (1 if g.rand() < .5 else -1), l // 2))
        return d
    def stone(n, seed, ramp, base=4.4, size=24, amp=2.0, many=3, long_=34, pits=.92):
        c = base + (cloud(n, size, seed) - .5) * amp + (cloud(n, 4, seed + 1) - .5) * 1.1; put(n, c, ramp)
        p = cloud(n, 4, seed + 2); put(n, c - 1.6, ramp, p > pits); put(n, c + 1.2, ramp, np.roll(p > pits, 1, 0) & ~(p > pits))
        if many: d = cracks(n, seed + 3, many, long_); put(n, c * 0 + 1.2, ramp, d < .62); put(n, c + 1.4, ramp, np.roll(d < .62, 1, 0) & ~(d < .62))
        return c
    stone("marble", 3, STONE, 5.0, 32, 2.0, 5, 46); stone("pale", 11, WARM, 5.6, 16, 1.6, 1, 20); stone("fig", 17, WARM, 6.0, 16, 1.4, 0, 0, .97); stone("cobble", 23, STONE, 3.6, 12, 2.4, 3, 26)
    def blocks(n, seed, rows, ramp, base, wide):
        """squared stones in rows, every one of its own shade, its upper edge light and its lower edge dark"""
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); c = base + (cloud(n, 12, seed) - .5) * 1.5; yy, xx = np.mgrid[0:h, 0:w]; y0 = 0
        for r in range(rows):
            y1 = h * (r + 1) // rows; x0 = -(wide // 2) * (r % 2)
            while x0 < w:
                x1 = x0 + wide; m = (yy >= y0) & (yy < y1) & (xx >= x0) & (xx < x1); c[m] += g.uniform(-.9, .7); c[m & (yy == y0)] += 1.3; c[m & (xx == x0)] += .7; c[m & (yy == y1 - 1)] = .8; c[m & (xx == x1 - 1)] = 1.3
                if g.rand() < .5: cx, cy = (x0, x1 - 1)[g.randint(2)], (y0, y1 - 1)[g.randint(2)]; c[m & (np.abs(xx - cx) + np.abs(yy - cy) < g.randint(3, 6))] = 1.6          # a corner is off
                x0 = x1
            y0 = y1
        put(n, c, ramp); return c
    blocks("ashlar", 31, 4, WARM, 4.8, 32); d = cracks("ashlar", 33, 2, 30); put("ashlar", 1, WARM, d < .6); gr = cloud("ashlar", 16, 35); put("ashlar", 1 + 2 * cloud("ashlar", 4, 36), (0x3E4A2A, 0x566438, 0x72824A, 0x90A060), gr > .86)
    yy, xx = grid("voussoir"); c = 5 + (cloud("voussoir", 12, 41) - .5) * 1.6; c[(xx % 16) == 0] = 6.6; c[(xx % 16) == 15] = 1; c[0] += 1; c[-1] = 1; put("voussoir", c + ((xx // 16) % 2) * -.6, WARM)
    stone("moss", 47, STONE, 4.4, 16, 2, 2, 20); gr = cloud("moss", 12, 49); put("moss", .4 + 3.2 * cloud("moss", 4, 50), (0x36401F, 0x4E5D2C, 0x6A7C3C, 0x8A9C52, 0xAABA70), gr > .42)
    # bands: a key pattern cut into stone, letters nobody can read in bronze
    yy, xx = grid("meander"); c = 5.4 + (cloud("meander", 8, 53) - .5) * 1.4; put("meander", c, WARM); K = ["1111111111111110", "1000000000000010", "1011111111111010", "1010000000001010", "1010111111101010", "1010100000101010", "1010111110101010", "1010000000101011"]
    m = np.array([[int(K[min(7, max(0, (y - 2) * 8 // 12))][x % 16]) for x in range(64)] for y in range(16)], bool); m[:2] = m[14:] = False; put("meander", 1.2, WARM, m); put("meander", 7, WARM, np.roll(m, 1, 0) & ~m); put("meander", 7, WARM, yy == 0); put("meander", .6, WARM, yy == 15)
    yy, xx = grid("letters"); put("letters", 2.6 + (cloud("letters", 8, 57) - .5) * 1.6, BRONZE); put("letters", 5, BRONZE, yy <= 1); put("letters", 0, BRONZE, yy >= 14); im = Image.new("L", (112, 16)); q = ImageDraw.Draw(im); G = [[(1, 0, 1, 9), (1, 0, 6, 4), (6, 4, 1, 5)], [(0, 9, 3, 0), (3, 0, 6, 9), (1, 6, 5, 6)], [(0, 0, 3, 3), (6, 0, 3, 3), (3, 3, 3, 9), (0, 9, 6, 9)], [(0, 0, 6, 0), (6, 0, 0, 9), (0, 9, 6, 9)], [(0, 0, 0, 9), (6, 0, 6, 9), (0, 5, 6, 5)], [(3, 0, 0, 5), (0, 5, 3, 9), (3, 9, 6, 5), (6, 5, 3, 0)], [(0, 0, 3, 5), (6, 0, 3, 5), (3, 5, 3, 9)]]
    for i in range(12):
        for a, b, e, f in G[(i * 3 + i // 7) % 7]: q.line((3 + 9.2 * i + a, 3 + b, 3 + 9.2 * i + e, 3 + f), fill=255)
    m = np.array(im) > 0; put("letters", 6, BRONZE, m); put("letters", 0, BRONZE, np.roll(np.roll(m, 1, 0), 1, 1) & ~m)
    # bronze: dull gold, green where the rain stays
    def bronze(n, seed, base=3.2, green=.80): c = base + (cloud(n, 16, seed) - .5) * 2 + (cloud(n, 4, seed + 1) - .5) * .8; put(n, c, BRONZE); g = cloud(n, 12, seed + 2); put(n, 4 * cloud(n, 4, seed + 3), VERDI, g > green); return c
    bronze("bronze", 61); c = bronze("plate", 65, 3.4, .84); yy, xx = grid("plate"); e = np.minimum(np.minimum(xx % 24, 23 - xx % 24), np.minimum(yy % 24, 23 - yy % 24)); put("plate", c + 1.8, BRONZE, ((xx % 24 == 0) | (yy % 24 == 0))); put("plate", 0, BRONZE, (xx % 24 == 23) | (yy % 24 == 23)); r = np.hypot(np.minimum(xx % 24, 23 - xx % 24) - 4, np.minimum(yy % 24, 23 - yy % 24) - 4); put("plate", 6, BRONZE, r < 1.5); put("plate", 1, BRONZE, (r >= 1.5) & (r < 2.3))
    c = bronze("rim", 71, 3.6, .9); yy, xx = grid("rim"); put("rim", 6, BRONZE, yy < 2); put("rim", 1, BRONZE, yy == 2); put("rim", 1, BRONZE, yy >= 13); put("rim", 5.4, BRONZE, (np.hypot(xx % 8 - 3.5, yy - 7.5) < 2.4)); put("rim", 1, BRONZE, (np.hypot(xx % 8 - 3.5, yy - 7.5) >= 2.4) & (np.hypot(xx % 8 - 3.5, yy - 7.5) < 3.2))
    bronze("green", 75, 2.4, .45)
    # oak planks with two bronze bands, a log's end, bark, iron
    yy, xx = grid("oak"); g = np.random.RandomState(81); c = 2.6 + np.repeat((g.rand(48) - .5)[None] * 1.4, 64, 0) + (cloud("oak", 12, 82) - .5) * 1.2 + np.repeat(np.repeat(g.uniform(-.6, .6, 6), 8)[None], 64, 0); c[:, ::8] = 0; c[:, 1::8] += 1; put("oak", c, WOOD)
    for y0 in (8, 44): b = (yy >= y0) & (yy < y0 + 10); put("oak", 3.4 + (cloud("oak", 8, 84) - .5) * 1.6, BRONZE, b); put("oak", 6, BRONZE, yy == y0); put("oak", .4, BRONZE, yy == y0 + 9); put("oak", 6, BRONZE, b & (np.hypot(xx % 16 - 7.5, yy - y0 - 4.5) < 1.7)); put("oak", 0, WOOD, yy == y0 + 10)
    yy, xx = grid("log"); r = np.hypot(xx - 15.5, yy - 15.5); put("log", 3.4 + np.sin(r * 1.9) * 1.1 - (r > 13) * 3 + (cloud("log", 8, 86) - .5), WOOD); yy, xx = grid("bark"); put("bark", 1.8 + np.repeat((np.random.RandomState(88).rand(16) - .5)[None] * 3, 48, 0) + (cloud("bark", 8, 89) - .5) * 2, WOOD); stone("iron", 91, (0x15110F, 0x241E1A, 0x38302A, 0x50453C, 0x6E6153, 0x92836F), 2.4, 8, 2.2, 0, 0)
    # hides sewn together; faded red cloth with a pale stripe and a torn hem
    yy, xx = grid("hide"); s = cloud("hide", 16, 93); c = 2.6 + (s - .5) * 2.4 + (cloud("hide", 4, 94) - .5); put("hide", c, (0x33241A, 0x4E3826, 0x6A4E36, 0x876A4B, 0xA48662, 0xC2A680)); put("hide", 2, (0x2A1C14, 0x3E2A1D, 0x5A3E2A), (np.abs(yy - 23 - 2 * np.sin(xx * .4)) < 1) | (np.abs(xx - 23 - 2 * np.sin(yy * .3)) < 1)); put("hide", 5, (0x33241A, 0x4E3826, 0x6A4E36, 0x876A4B, 0xA48662, 0xE0CCA4), ((np.abs(yy - 23 - 2 * np.sin(xx * .4)) < 3) & (xx % 5 == 0)) | ((np.abs(xx - 23 - 2 * np.sin(yy * .3)) < 3) & (yy % 5 == 0)))
    RED = (0x3E1512, 0x64211B, 0x8A3127, 0xA84636, 0xC2624B, 0xD98A6C); yy, xx = grid("cloth"); put("cloth", 2.6 + np.sin(xx * .55) * 1.1 + (cloud("cloth", 12, 97) - .5) * 1.4, RED); put("cloth", 3 + np.sin(xx * .55), BRONZE, (xx > 3) & (xx < 6)); put("cloth", 3 + np.sin(xx * .55), BRONZE, (xx > 25) & (xx < 28)); put("cloth", 1, RED, yy > 60)
    stone("grass", 101, (0x2F3D1C, 0x455926, 0x5F7833, 0x7E9845, 0xA0B862), 2.2, 6, 3.6, 0, 0); yy, xx = grid("straw"); put("straw", 2.6 + 1.8 * np.sin(xx * 1.3 + yy * .6) + 1.6 * np.sin(yy * 1.7 - xx * .5), (0x4A3520, 0x6E5230, 0x94744A, 0xB8986A, 0xD8BE90)); stone("ash", 105, (0x4C443E, 0x6A6159, 0x887E75, 0xA39A91, 0xBBB4AB, 0xD0CAC2), 3.2, 24, 2.6, 0, 0, .95); stone("crust", 109, (0x4C443E, 0x6A6159, 0x887E75, 0xA39A91, 0xBBB4AB, 0xD0CAC2), 2.6, 8, 3, 3, 24)
    # light: the pale gold in the cracks, a glow with a hot middle, darkness in a hole, an eye
    yy, xx = grid("gold"); put("gold", 2.6 + (cloud("gold", 8, 111) - .5) * 2, GOLD); yy, xx = grid("light"); put("light", 4.4 - np.abs(yy - 11.5) * .28 + (cloud("light", 12, 113) - .5) * 1.2, GOLD); put("dark", 1.2 + (cloud("dark", 8, 115) - .5) * 2, (0x120C08, 0x1C130D, 0x2A1E15, 0x3A2A1E)); yy, xx = grid("eye"); r = np.hypot(xx - 7.5, yy - 7.5); put("eye", 4.6 - r * .42, GOLD)
    n_ = grid("ember"); put("ember", 2.4 + (cloud("ember", 12, 117) - .5) * 2, STONE); d = cracks("ember", 119, 3, 30); put("ember", 4.6 - d * 1.9, GOLD, d < 1.9)
    put("glass", 1.4 + 2 * cloud("glass", 12, 121), (0x7E9AA0, 0x9CB6B8, 0xBCD0CE, 0xDCE8E2)); stone("bread", 123, (0x6A3E1C, 0x96602E, 0xBE8846, 0xDEB068), 1.8, 6, 2.4, 0, 0); stone("fur", 125, (0x50463C, 0x6C6052, 0x8A7C6A, 0xA69886), 1.8, 6, 2.6, 0, 0); yy, xx = grid("strap"); c = 2.6 + (cloud("strap", 8, 127) - .5) * 1.6; c[0] = 4.6; c[-1] = .6; put("strap", c, BRONZE); put("strap", 6, BRONZE, (np.hypot(xx % 12 - 5.5, yy - 7.5) < 2)); put("strap", .4, BRONZE, (np.hypot(xx % 12 - 5.5, yy - 7.5) >= 2) & (np.hypot(xx % 12 - 5.5, yy - 7.5) < 3)); stone("sand", 129, (0x8A7A64, 0xA89880, 0xC4B69C, 0xDCD0B8, 0xEEE6D2), 2.6, 6, 2.6, 0, 0)
    # a round shield seen from the front: a rim with studs, a sun wheel, a boss
    yy, xx = grid("shield"); x, y = xx - 23.5, yy - 23.5; r = np.hypot(x, y); a = np.arctan2(y, x); c = 3.0 + (-(x + y) / 24) * .9 + (cloud("shield", 12, 131) - .5) * 1.4; put("shield", c, BRONZE); put("shield", 2.4 + 1.5 * cloud("shield", 6, 133), VERDI, cloud("shield", 12, 132) > .86)
    put("shield", c + 1.6, BRONZE, r > 19.5); put("shield", .2, BRONZE, (r > 18.4) & (r <= 19.5)); put("shield", 5.6, BRONZE, (np.abs((a * 8 / math.tau) % 1 - .5) < .10 + .5 / np.maximum(r, 1)) & (r < 17) & (r > 6)); put("shield", .6, BRONZE, (r > 16.4) & (r < 17.4)); put("shield", 5 - r * .3, BRONZE, r < 6); put("shield", .2, BRONZE, (r >= 5.6) & (r < 6.8)); put("shield", 6, BRONZE, (np.hypot(r - 21.6, (((a * 12 / math.tau) % 1) - .5) * r * math.tau / 12) < 1.3))
    # how high the stuff stands (alpha): it burns away along these heights; the colours are lifted by as much as the drawing darkens them
    for name in AT:
        x, y, w, h = AT[name]; a = .72 + .28 * cloud(name, 8, 200 + x + y); k = .35 + .65 * a; P[y:y + h, x:x + w, :3] = np.clip(P[y:y + h, x:x + w, :3] / k[..., None], 0, 255); P[y:y + h, x:x + w, 3] = np.round(a * 255)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_titan.png"))

    # ------------------------------------------------------------------ the sigil: outside the ring wall with sixteen towers and four gates, in the middle the streets and houses of the plan, inside a sun wheel, on it an open hand
    S = 1024; im = Image.new("L", (S, S)); q = ImageDraw.Draw(im); C = lambda x, y: (S / 2 + x * S / 2, S / 2 - y * S / 2); PO = lambda r, a: (r * math.cos(a), r * math.sin(a))
    def line(p, w, close=False): p = [C(*v) for v in p]; p = p + [p[0]] if close else p; q.line(p, fill=255, width=max(1, int(w * S / 2)), joint="curve"); [q.ellipse((x - w * S / 4, y - w * S / 4, x + w * S / 4, y + w * S / 4), fill=255) for x, y in p]
    def fill(p, c=255): q.polygon([C(*v) for v in p], fill=c)
    def arc(r, a, b, w): line([PO(r, a + (b - a) * i / 40) for i in range(41)], w)
    T = math.tau
    for g in range(4):                                                              # the wall, open at four gates
        a, b = T * g / 4 + .10, T * (g + 1) / 4 - .10; arc(.965, a, b, .016); arc(.885, a, b, .010)
        for i in range(26): t = a + (b - a) * (i + .5) / 26; line([PO(.965, t), PO(.965 + .022, t)], .014) if i % 2 else None
        for i in range(4): t = a + (b - a) * i / 3; x, y = PO(.925, t); q.ellipse((*C(x - .052, y + .052), *C(x + .052, y - .052)), fill=0); line([(x + .046 * math.cos(u), y + .046 * math.sin(u)) for u in np.linspace(0, T, 24)], .013); x0, y0 = C(x, y); q.ellipse((x0 - 8, y0 - 8, x0 + 8, y0 + 8), fill=255)
        t = T * g / 4; line([PO(.84, t - .05), PO(.98, t - .05)], .012); line([PO(.84, t + .05), PO(.98, t + .05)], .012)
    arc(.825, 0, T, .008); G = np.random.RandomState(5)
    for g in range(24):                                                             # the houses in their quarters
        a = T * g / 24
        if g % 6 == 0: line([PO(.80, a - .035), PO(.62, a - .035)], .006); line([PO(.80, a + .035), PO(.62, a + .035)], .006); continue
        for r0, r1 in ((.725, .79), (.635, .70)):
            w = G.uniform(.055, .095); s = G.uniform(-.015, .015); p = [PO(r0, a - w + s), PO(r0, a + w + s), PO(r1, a + w * .92 + s), PO(r1, a - w * .92 + s)]; line(p, .007, True)
            if G.rand() < .4: m_ = PO((r0 + r1) / 2, a + s); line([PO(r0, a + s), PO(r1, a + s)], .005)
            elif G.rand() < .5: fill([PO(r0 + .018, a - w * .55 + s), PO(r0 + .018, a + w * .55 + s), PO(r1 - .018, a + w * .5 + s), PO(r1 - .018, a - w * .5 + s)])
    arc(.595, 0, T, .014); arc(.545, 0, T, .006)
    for i in range(16): a = T * (i + .5) / 16; fill([PO(.545, a - .10), PO(.545, a + .10), PO(.44, a)]) if i % 2 else line([PO(.54, a), PO(.43, a)], .012)
    arc(.405, 0, T, .010)
    hand = [(-.155, -.36), (-.15, -.17), (-.21, -.10), (-.30, .02), (-.335, .09), (-.315, .125), (-.275, .115), (-.20, .035), (-.165, .02), (-.175, .20), (-.165, .235), (-.13, .235), (-.115, .20), (-.105, .06), (-.09, .06), (-.075, .28), (-.055, .305), (-.02, .305), (-.005, .28), (-.005, .07), (.010, .07), (.030, .27), (.05, .295), (.08, .29), (.092, .265), (.082, .06), (.098, .055), (.135, .19), (.155, .21), (.185, .20), (.192, .175), (.165, .02), (.160, -.10), (.12, -.18), (.115, -.36)]
    q.polygon([C(x * 1.02 + .035, y * 1.02 + .02) for x, y in hand], fill=0); line([(x + .035, y + .02) for x, y in hand], .015); line([(-.10, -.10), (-.02, -.02), (.06, .0), (.15, -.01)], .009); line([(-.08, -.16), (.0, -.09), (.06, -.10)], .008); line([(-.06, .03), (-.03, -.06), (-.05, -.14)], .008); line([(-.12, -.27), (.15, -.27)], .010); line([(-.12, -.31), (.15, -.31)], .010)
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(12)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.12 + np.array(soft, float) * .45, 0, 255); yy, xx = np.mgrid[0:256, 0:256]; a[np.hypot(xx - 127.5, yy - 127.5) > 129] = 0
    # the four corners: ash. A heap = many soft round lumps, high in the middle, flat below; a fall = threads that hang and thin out; a drift = long flat wisps
    def spots(cell, rows, soft=1.0):
        o = np.zeros((144, 144)); yy, xx = np.mgrid[0:144, 0:144] / 144.
        for x, y, rx, ry, k in rows: o = np.maximum(o, k * np.sqrt(np.clip(1 - ((xx - x) / rx) ** 2 - ((yy - y) / ry) ** 2, 0, 1)))
        e = np.minimum(np.minimum(xx, 1 - xx), np.minimum(yy, 1 - yy)); o *= np.clip(e * 14, 0, 1); v = Image.fromarray((o * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(2.2 * soft)).resize((36, 36), Image.LANCZOS); x, y, w, h = cell; a[y:y + h, x:x + w] = np.array(v, float)
    g = np.random.RandomState(9)
    for cell in (HEAP, HEAP2): spots(cell, [(.5 + .30 * math.cos(i * 2.4) * math.sqrt(i / 16), .54 + .27 * math.sin(i * 2.4) * math.sqrt(i / 16) * (.8 if math.sin(i * 2.4) > 0 else 1.1), g.uniform(.13, .21), g.uniform(.11, .18), g.uniform(.62, 1) * (1 - .25 * i / 16)) for i in range(16)])
    spots(FALL, [(x, .10 + l / 2, g.uniform(.020, .050), l * .62, g.uniform(.5, 1)) for x in np.linspace(.08, .92, 17) for l in [g.uniform(.35, .85)]], 1.2); spots(DRIFT, [(.5 + .12 * math.sin(i * 1.7), .5 + (i - 5) * .055, .36 - .035 * abs(i - 5), .055, .55 + .45 * abs(math.sin(i * 2.3))) for i in range(11)], 1.1)
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255).astype(np.uint8); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_titan.png"))
