"""Paints the two pictures of the second half of the Crimson Sovereign's attacks (class CrimsonBMoves): the sheet of the solid things (magic_kit_crimsonb.png, 256 x 256, pixel art: black steel, old gold, ruby, ermine, velvet, a red moon,
grave stone) and the ruby ink of Blade Throne's sigil (magic_sign_crimsonb.png, white on clear: a throne of blades between crossed swords, a crowned heart; in its free corners his own thick mist and molten ruby).
  python3 crimsonb_paint.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
AT = {"banner": (0, 0, 72, 96), "moon": (72, 0, 96, 48), "engraved": (72, 48, 48, 48), "black": (120, 48, 48, 48), "stone": (168, 0, 48, 48), "carved": (168, 48, 48, 48), "ermine": (216, 0, 40, 40), "velvet": (216, 40, 40, 56),
      "blade1": (0, 96, 16, 96), "blade2": (16, 96, 16, 96), "blade3": (32, 96, 16, 96), "gold": (48, 96, 32, 32), "band": (48, 128, 64, 16), "fringe": (48, 144, 64, 16), "ruby": (80, 96, 32, 32), "deep": (112, 96, 32, 32), "wine": (112, 128, 32, 32),
      "oak": (144, 96, 32, 48), "iron": (176, 96, 32, 32), "skin": (176, 128, 32, 32), "grip": (144, 144, 32, 16), "grass": (208, 96, 32, 32), "earth": (208, 128, 32, 32), "helm": (48, 160, 32, 32), "plume": (80, 160, 32, 32), "cloak": (112, 160, 48, 64),
      "coin": (176, 160, 16, 16), "dark": (192, 160, 16, 16), "hot": (208, 160, 16, 16), "eye": (224, 160, 16, 16), "mark": (0, 192, 48, 48), "thorn": (160, 176, 32, 48), "fur": (48, 192, 32, 32), "seam": (80, 192, 32, 32), "robe": (192, 176, 48, 48), "beard": (240, 96, 16, 64), "wood": (48, 224, 64, 16), "gem": (112, 224, 48, 32), "strap": (0, 240, 48, 16), "blood": (192, 224, 48, 32), "pale": (240, 160, 16, 64)}
MIST, MIST2, FLOW, VEIL = (0, 0, 36, 36), (0, 220, 36, 36), (220, 0, 36, 36), (220, 220, 36, 36)
def H(h): return np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
BLACK = (0x0B090D, 0x16131A, 0x221E28, 0x312C39, 0x45404F, 0x645E70, 0x8D889A); GOLD = (0x3A2108, 0x6A4210, 0x9A691C, 0xC6922E, 0xE4B750, 0xF8DC86, 0xFFF4C8); RUBY = (0x24020A, 0x46040F, 0x720A1A, 0xA31226, 0xCF2436, 0xF05050, 0xFFA090)
STEEL = (0x35363F, 0x555865, 0x7B8090, 0xA2A8B6, 0xC6CBD6, 0xE4E8EF, 0xFBFCFF); STONE = (0x211F27, 0x36343E, 0x4E4B57, 0x686570, 0x83808B, 0x9F9CA6, 0xBDBAC2); CLOTH = (0x2A040C, 0x4C0812, 0x74101D, 0x9A1A28, 0xBC2A34, 0xDA4648); WHITE = (0x9C94A0, 0xBEB6BE, 0xDCD6DA, 0xEFEBED, 0xFFFFFF)
WOOD = (0x150C08, 0x271610, 0x3C2418, 0x553524, 0x704A32, 0x8E6446)
def star(n, r0, r1, turn=0.): return [((r0 if i % 2 else r1) * math.sin(math.pi * i / n + turn), (r0 if i % 2 else r1) * math.cos(math.pi * i / n + turn)) for i in range(2 * n)]
def crown(x, y, s):
    """his crown as a drawing: a band and five fanned prongs, the middle one tall; x y = middle of the band's lower edge"""
    P = [(-1, 0), (1, 0), (1.12, .42), (1.02, .42), (1.46, 1.22), (.74, .62), (.62, 1.42), (.32, .62), (0, 1.85), (-.32, .62), (-.62, 1.42), (-.74, .62), (-1.46, 1.22), (-1.02, .42), (-1.12, .42)]; return [(x + a * s, y + b * s) for a, b in P]
def blade(x, y, a, l, w):
    """a sword as polygons (blade, guard, grip, pommel): hilt at x y, the point towards the angle a (0 = up)"""
    c, s = math.cos(a), math.sin(a); T = lambda p: [(x + u * c + v * s, y - u * s + v * c) for u, v in p]
    return [T([(-w, 0), (w, 0), (w * .82, l * .86), (0, l), (-w * .82, l * .86)]), T([(-w * 4, -w * .7), (w * 4, -w * .7), (w * 4.4, w * 1.4), (w * 3, w * .8), (-w * 3, w * .8), (-w * 4.4, w * 1.4)]), T([(-w * .55, -w * 6), (w * .55, -w * 6), (w * .55, 0), (-w * .55, 0)]), T([(-w * 1.1, -w * 7), (0, -w * 8.4), (w * 1.1, -w * 7), (0, -w * 5.6)])]
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8)
    def grid(n): x, y, w, h = AT[n]; return np.mgrid[0:h, 0:w]
    def put(n, idx, ramp, on=None):
        x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); v = r[np.clip(np.round(idx * np.ones((h, w))).astype(int), 0, len(ramp) - 1)]; a = P[y:y + h, x:x + w]; on = np.ones((h, w), bool) if on is None else on; a[on, :3] = v[on]; a[..., 3] = 255
    def cloud(n, size, seed):
        _, _, w, h = AT[n] if isinstance(n, str) else n; g = np.random.RandomState(seed); o = np.zeros((h, w)); k, s = 1., size
        while s >= 2:
            a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; i, j = fy.astype(int), fx.astype(int); fy, fx = fy - i, fx - j; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
            q = lambda u, v: a[(i + u) % a.shape[0], (j + v) % a.shape[1]]; o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .55; s //= 2
        o -= o.min(); return o / o.max()
    def cracks(n, seed, many, long_):
        _, _, w, h = AT[n]; g = np.random.RandomState(seed); d = np.full((h, w), 99.); yy, xx = np.mgrid[0:h, 0:w]; ways = [(g.rand() * w, g.rand() * h, g.rand() * 6.28, long_) for _ in range(many)]
        while ways:
            x, y, a, l = ways.pop()
            for i in range(l):
                d = np.minimum(d, np.hypot((xx - x + w / 2) % w - w / 2, (yy - y + h / 2) % h - h / 2)); a += (g.rand() - .5) * 1.1; x += math.cos(a); y += math.sin(a)
                if g.rand() < .05 and l > 12: ways.append((x, y, a + (1 if g.rand() < .5 else -1), l // 2))
        return d
    def mask(n, polys, lines=(), k=8, unit_=None):
        """drawn big, then as pixels: polygons in the cell's own units (0..1 across, y up, 0..h/w)"""
        x, y, w, h = AT[n]; im = Image.new("L", (w * k, h * k)); q = ImageDraw.Draw(im); C = lambda p: (p[0] * w * k, (h / w - p[1]) * w * k)
        for p in polys: q.polygon([C(v) for v in p], fill=255)
        for p, t in lines: q.line([C(v) for v in p], fill=255, width=max(1, int(t * w * k)), joint="curve")
        return np.array(im.resize((w, h), Image.BOX), float) / 255 > .45
    def relief(n, m, ramp, c=4.): put(n, c, ramp, m); put(n, c + 1.7, ramp, m & ~np.roll(m, 1, 0)); put(n, c - 1.8, ramp, m & ~np.roll(m, -1, 0))
    def around(n, m, ramp, c=.4): o = m.copy(); [o.__ior__(np.roll(np.roll(m, i, 0), j, 1)) for i in (-1, 0, 1) for j in (-1, 0, 1)]; put(n, c, ramp, o & ~m)
    # ------------------------------------------------------------------ the banner: heavy crimson with a gold border, his crown over crossed swords, a heart of ruby under them
    yy, xx = grid("banner"); put("banner", 2.9 + (cloud("banner", 24, 3) - .5) * 1.1 + (((xx + yy) % 4 == 0) * .35), CLOTH); d = np.minimum(np.minimum(xx, 71 - xx), np.minimum(yy, 95 - yy)); put("banner", 1, CLOTH, (d >= 8) & (d < 9)); put("banner", 3.4 + (cloud("banner", 6, 5) - .5) * 1.8, GOLD, d < 6); put("banner", 5, GOLD, d == 5); put("banner", 1, GOLD, (d == 2) & ((xx + yy) % 6 < 3)); put("banner", 5.4, GOLD, (d == 3) & ((xx + yy) % 6 < 3)); put("banner", .8, GOLD, d == 0)
    m = mask("banner", [q for s in (1, -1) for q in blade(.5 - .30 * s, .20, .60 * s, .78, .026)]); around("banner", m, CLOTH); relief("banner", m, GOLD, 4); w_ = mask("banner", [blade(.5 - .30 * s, .20, .60 * s, .78, .026)[0] for s in (1, -1)]); relief("banner", w_, STEEL, 4.4)
    m = mask("banner", [crown(.5, .80, .175)]); around("banner", m, CLOTH); relief("banner", m, GOLD, 4.2); g_ = mask("banner", [[(.5, .775), (.545, .835), (.5, .895), (.455, .835)]]); put("banner", 5, RUBY, g_); put("banner", 1, GOLD, mask("banner", [], [([(.33, .815), (.44, .815)], .012), ([(.56, .815), (.67, .815)], .012)]))
    ht = [(.5 + .0098 * 16 * math.sin(t) ** 3 * .82, .335 + .0098 * (13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)) * .9) for t in np.linspace(0, 6.28, 40)]; m = mask("banner", [ht]); around("banner", m, GOLD, 4.6); put("banner", 3.8, RUBY, m); put("banner", 5.6, RUBY, m & ~np.roll(np.roll(m, 2, 0), 2, 1))
    # ------------------------------------------------------------------ the red moon: lit highlands, dark seas with soft shores, craters with a bright lip
    yy, xx = grid("moon"); sea = cloud("moon", 32, 11); fine = cloud("moon", 6, 12); c = 3.9 + (fine - .5) * 1.7 - 2.5 * np.clip((sea - .50) * 7, 0, 1); g = np.random.RandomState(13)
    for i in range(24): cx, cy, r = g.randint(96), g.uniform(8, 40), g.uniform(1.4, 4.4); q = np.hypot((xx - cx + 48) % 96 - 48, yy - cy); c = np.where(q < r - .8, c - 1.1, np.where(q < r + .5, c + 1.3, c))
    put("moon", c, (0x3A0610, 0x5C0B17, 0x86121F, 0xB0202A, 0xD43A38, 0xEE6450, 0xFFA078))
    # ------------------------------------------------------------------ steel
    def plate(n, seed, base, amp=1.3, ramp=BLACK): c = base + (cloud(n, 16, seed) - .5) * amp + (cloud(n, 3, seed + 1) - .5) * .7; put(n, c, ramp); return c
    c = plate("black", 21, 2.5); yy, xx = grid("black"); put("black", c + 1.8, BLACK, (yy % 24 == 1)); put("black", .3, BLACK, yy % 24 == 0); put("black", 5.4, BLACK, (np.hypot(xx % 12 - 5.5, yy % 24 - 4.5) < 1.1))
    c = plate("engraved", 25, 2.3); m = mask("engraved", [star(4, .035, .11, 0)] and [[(x + cx, y + cy) for x, y in star(4, .05, .17)] for cx, cy in ((.25, .25), (.75, .75))], [([(cx + r * math.cos(a) , cy + r * math.sin(a)) for a in np.linspace(0, 6.28, 20)], .030) for cx, cy, r in ((.25, .75, .13), (.75, .25, .13))] + [([(.0, .5), (1, .5)], .024), ([(.5, 0), (.5, 1)], .024)]); around("engraved", m, BLACK, .2); relief("engraved", m, GOLD, 3.6)
    plate("helm", 29, 3.4, 1.4); yy, xx = grid("helm"); put("helm", 5.4, BLACK, xx % 16 == 0); put("helm", .6, BLACK, xx % 16 == 15); c = plate("iron", 31, 2.2, 1.8); yy, xx = grid("iron"); put("iron", 4.6, BLACK, (yy < 2)); put("iron", .2, BLACK, yy > 29); r = np.hypot(xx % 16 - 7.5, yy - 15.5); put("iron", 5.6, BLACK, r < 2.4); put("iron", .2, BLACK, (r >= 2.4) & (r < 3.6))
    # three blades, the point up: bright with a ruby fuller; black with a gold script; rippled steel with a dark ridge
    for n, sd in (("blade1", 35), ("blade2", 37), ("blade3", 39)):
        yy, xx = grid(n); u = np.abs(xx - 7.5); base = np.where(xx < 8, 4.7, 3.1); edge = u > 5.5
        if n == "blade1": put(n, base + (cloud(n, 8, sd) - .5) * 1.0, STEEL); put(n, 6, STEEL, edge); put(n, 1.6, STEEL, (u > 2) & (u < 3)); put(n, 3.4 + 1.4 * np.sin(yy * .5) + (u < 1) * 1.0, RUBY, u < 2)
        elif n == "blade2": put(n, np.where(xx < 8, 3.4, 2.2) + (cloud(n, 8, sd) - .5), BLACK); put(n, 5.6, BLACK, edge); G = ["0110", "1001", "0010", "0100", "1111", "0000", "1010", "1110", "0010", "0101", "0000", "0110", "0100", "1110", "1001", "0000"]; gl = np.array([[G[(y // 1) % 16][x - 6] == "1" if 6 <= x < 10 else False for x in range(16)] for y in range(96)]); put(n, 5, GOLD, gl); put(n, 3, GOLD, (np.abs(u - 3.5) < .6))
        else: put(n, base + 1.2 * np.sin(yy * .55 + 1.6 * np.sin(xx * .8) + 5 * cloud(n, 16, sd)) - .4, STEEL); put(n, 6, STEEL, edge); put(n, 2.2, STEEL, u < 1); put(n, 3.6, RUBY, (u < 1) & (yy % 12 < 5))
    # gold, a band of set rubies and thorns, fringe, ruby
    yy, xx = grid("gold"); put("gold", 3.4 + (cloud("gold", 12, 41) - .5) * 2.0 + (cloud("gold", 3, 42) - .5) * .8, GOLD); d = cracks("gold", 43, 2, 18); put("gold", 1.4, GOLD, d < .6)
    yy, xx = grid("band"); put("band", 3.2 + (cloud("band", 6, 45) - .5) * 1.4, GOLD); put("band", 5.6, GOLD, (yy == 1) | (yy == 13)); put("band", .6, GOLD, (yy == 0) | (yy == 15) | (yy == 2) | (yy == 12)); q = np.abs(xx % 16 - 7.5) + np.abs(yy - 7.5) * 1.05; put("band", .6, GOLD, q < 5.8); put("band", 3.2 + (8 - yy) * .35, RUBY, q < 4.6); put("band", 6, RUBY, (q < 4.6) & (xx % 16 < 7) & (yy < 7) & (q > 1.6)); put("band", 5.4, GOLD, np.hypot((xx + 8) % 16 - 7.5, yy - 7.5) < 1.6)
    yy, xx = grid("fringe"); put("fringe", 3.4 + 1.6 * np.sin(xx * 1.57) - yy * .06, GOLD); put("fringe", 5.2, GOLD, (yy < 3) & ((xx + yy) % 4 < 2)); put("fringe", 1.2, GOLD, (yy == 3) | (yy == 14) & (xx % 4 < 2)); put("fringe", .4, GOLD, xx % 4 == 3)
    def facets(n, seed, k, lo, hi, ramp=RUBY):
        g = np.random.RandomState(seed); yy, xx = grid(n); w, h = AT[n][2:]; p = np.stack([g.rand(k) * w, g.rand(k) * h], 1); D = np.stack([np.hypot((xx - a + w / 2) % w - w / 2, (yy - b + h / 2) % h - h / 2) for a, b in p]); o = np.argsort(D, 0); s = np.sort(D, 0); v = g.uniform(lo, hi, k)[o[0]] + (.9 - s[0] / 6); put(n, v, ramp); put(n, v + 1.5, ramp, s[1] - s[0] < .9)
    facets("ruby", 47, 9, 2.2, 4.6); facets("gem", 49, 16, 1.4, 4.0); put("deep", 1.6 + (cloud("deep", 16, 51) - .5) * 2.0, RUBY); put("wine", 2.7 + 1.5 * np.sin(cloud("wine", 16, 53) * 11), RUBY); yy, xx = grid("blood"); put("blood", 2.4 + 1.1 * np.sin(cloud("blood", 24, 55) * 9), RUBY)
    # ermine with its black tails, white fur, velvet with folds, the guards' cloak with a gold hem
    for n, sd in (("ermine", 57), ("fur", 59)): put(n, 2.9 + (cloud(n, 10, sd) - .5) * 1.8 + (cloud(n, 2, sd + 1) - .5) * 1.4, WHITE)
    yy, xx = grid("ermine"); [put("ermine", 1.2, BLACK, (np.abs(xx - cx) < np.clip((yy - cy + 5) / 3., 0, 1.7)) & (yy >= cy - 4) & (yy <= cy + 3)) for i in range(16) for cx, cy in [((i % 4) * 10 + 5 * (i // 4 % 2) + 2, (i // 4) * 10 + 5)]]
    yy, xx = grid("velvet"); put("velvet", 2.8 + 1.0 * np.sin(xx * .52 + 2 * cloud("velvet", 20, 61)) + (cloud("velvet", 6, 62) - .5) * 1.2, CLOTH); yy, xx = grid("cloak"); put("cloak", 2.5 + 1.35 * np.sin(xx * .785 + 1.2 * cloud("cloak", 24, 63)) + (cloud("cloak", 6, 64) - .5) * .9, CLOTH); put("cloak", 3.6 + 1.2 * np.sin(xx * .785), GOLD, yy > 57); put("cloak", .8, GOLD, (yy == 57) | (yy == 63)); put("cloak", 5.6, GOLD, (yy == 59))
    # wood, skins, small things
    yy, xx = grid("oak"); g = np.random.RandomState(65); c = 2.4 + np.repeat((g.rand(32) - .5)[None] * 1.5, 48, 0) + (cloud("oak", 12, 66) - .5) * 1.2; c[:, ::8] = 0; c[:, 1::8] += 1.2; put("oak", c, WOOD); yy, xx = grid("wood"); c = 2.6 + np.repeat((g.rand(16) - .5)[:, None] * 1.8, 64, 1) + (cloud("wood", 12, 67) - .5); put("wood", c, WOOD)
    yy, xx = grid("skin"); r = np.hypot(xx - 15.5, yy - 15.5); put("skin", 3.6 - r * .09 + (cloud("skin", 10, 68) - .5) * 1.0, (0x7A5A3A, 0x9C7A52, 0xC09C6E, 0xDABD8E, 0xEEDAB2)); em = mask("skin", [crown(.5, .36, .20)]); put("skin", 3, RUBY, em); put("skin", 4, GOLD, r > 14.2); put("skin", 1, GOLD, (r > 13.2) & (r <= 14.2))
    yy, xx = grid("grip"); put("grip", 2.2 + 1.4 * np.sin((xx + yy) * .9), (0x1A0408, 0x34080F, 0x541019, 0x7A1C26)); yy, xx = grid("coin"); r = np.hypot(xx - 7.5, yy - 7.5); put("coin", 4.4 - r * .1, GOLD); put("coin", 1.6, GOLD, (r > 4.6) & (r < 5.8)); put("coin", 6, GOLD, r < 2)
    yy, xx = grid("strap"); put("strap", 2.4 + (cloud("strap", 8, 69) - .5) * 1.4, WOOD); put("strap", 4.6, WOOD, (yy == 1) | (yy == 14)); put("strap", 5, GOLD, np.hypot(xx % 12 - 5.5, yy - 7.5) < 2.2); put("strap", 1, GOLD, (np.hypot(xx % 12 - 5.5, yy - 7.5) >= 2.2) & (np.hypot(xx % 12 - 5.5, yy - 7.5) < 3.1))
    put("dark", .4 + (cloud("dark", 8, 71) - .5), BLACK); yy, xx = grid("hot"); put("hot", 5.3 + (cloud("hot", 8, 72) - .5), RUBY); yy, xx = grid("eye"); r = np.hypot(xx - 7.5, yy - 7.5); put("eye", 6.4 - r * .5, RUBY)
    yy, xx = grid("plume"); put("plume", 3.2 + 1.5 * np.sin(xx * 1.4 + yy * .16) - yy * .03, CLOTH)
    put("grass", 1.8 + (cloud("grass", 6, 73) - .5) * 3.2, (0x2F4A1C, 0x42642A, 0x587E36, 0x729A48)); put("earth", 2.4 + (cloud("earth", 8, 75) - .5) * 3, (0x2A1A12, 0x412A1C, 0x5A3C28, 0x755237, 0x906C4C)); yy, xx = grid("earth"); put("earth", 4, (0x4E4B57, 0x686570, 0x83808B, 0x9F9CA6, 0xBDBAC2), cloud("earth", 6, 77) > .84)
    # grave stone, carved stone with ruby in its cracks, the king's robe and beard
    def rock(n, seed, base, many=3, ramp=STONE, amp=1.8):
        c = base + (cloud(n, 20, seed) - .5) * amp + (cloud(n, 3, seed + 1) - .5) * 1.0; put(n, c, ramp); p = cloud(n, 4, seed + 2); put(n, c - 1.5, ramp, p > .92)
        if many: d = cracks(n, seed + 3, many, 26); put(n, .4, ramp, d < .62); put(n, c + 1.4, ramp, np.roll(d < .62, 1, 0) & ~(d < .62))
        return c
    rock("stone", 81, 3.6); rock("carved", 87, 4.2, 1); rock("pale", 91, 4.8, 0, amp=1.0); yy, xx = grid("robe"); c = 3.5 + 1.2 * np.sin(xx * .52 + 1.5 * cloud("robe", 24, 93)) + (cloud("robe", 4, 94) - .5) * 1.0; put("robe", c, STONE); yy, xx = grid("beard"); put("beard", 4.1 + 1.5 * np.sin(xx * 1.57 + 1.2 * np.sin(yy * .35)) + (cloud("beard", 6, 95) - .5), STONE)
    n = "seam"; put(n, 1.6 + (cloud(n, 12, 97) - .5) * 1.2, STONE); d = cracks(n, 98, 4, 30); put(n, 5.8 - d * 2.0, RUBY, d < 2.2)
    yy, xx = grid("thorn"); put("thorn", 1.9 + (cloud("thorn", 8, 99) - .5) * 1.6 + .8 * np.sin(xx * .9), (0x160509, 0x2A0A10, 0x430F18, 0x621822, 0x84262E)); d = cracks("thorn", 101, 2, 40); put("thorn", 4.6 - d, RUBY, d < .9)
    # the royal mark on the signet and in the ground: a crown over a heart in a ring of thorns
    n = "mark"; yy, xx = grid(n); x, y = xx - 23.5, yy - 23.5; r = np.hypot(x, y); put(n, 1.9 + (cloud(n, 12, 103) - .5), RUBY); put(n, 3.6 - (x + y) * .03, GOLD, r > 18.5); put(n, .6, GOLD, (r > 17.5) & (r <= 18.5)); put(n, 5.4, GOLD, (np.hypot(r - 20.8, ((np.arctan2(y, x) * 12 / math.tau) % 1 - .5) * r * math.tau / 12) < 1.3)); m = mask(n, [crown(.5, .50, .155), [(.5 + (a - .5) * .62, .28 + (b - .335) * .62) for a, b in ht]]); relief(n, m, GOLD, 4.4)
    for name in AT:
        x, y, w, h = AT[name]; a = .72 + .28 * cloud(name, 8, 200 + x + y); k = .35 + .65 * a; P[y:y + h, x:x + w, :3] = np.clip(P[y:y + h, x:x + w, :3] / k[..., None], 0, 255); P[y:y + h, x:x + w, 3] = np.round(a * 255)
    Image.fromarray(P).save(os.path.join(OUT, "magic_kit_crimsonb.png"))

    # ------------------------------------------------------------------ the sigil: a wreath of thorns between two strong rings, a band of blades and rubies, in the middle the throne, the crossed swords, the crowned heart
    S = 1024; im = Image.new("L", (S, S)); q = ImageDraw.Draw(im); C = lambda x, y: (S / 2 + x * S / 2, S / 2 - y * S / 2); PO = lambda r, a: (r * math.sin(a), r * math.cos(a)); T = math.tau
    def line(p, w, c=255): q.line([C(*v) for v in p], fill=c, width=max(1, int(w * S / 2)), joint="curve")
    def fill(p, c=255): q.polygon([C(*v) for v in p], fill=c)
    def ring(r, w): line([PO(r, T * i / 160) for i in range(161)], w)
    ring(.965, .026); ring(.835, .016)
    for i in range(48): a = T * i / 48; line([PO(.90 + .024 * math.sin(k * math.pi / 8 + i * math.pi), a + T / 48 * k / 8) for k in range(9)], .015); s = 1 if i % 2 else -1; fill([PO(.90 + s * .010, a - .020), PO(.90 + s * .010, a + .020), PO(.90 + s * .058, a + .042)])
    for i in range(12):
        a = T * i / 12; b = a + T / 24; fill([PO(.615, a - .035), PO(.760, a - .030), PO(.815, a), PO(.760, a + .030), PO(.615, a + .035)]); line([PO(.63, a), PO(.76, a)], .010, 0); line([PO(.655, a - .10), PO(.640, a - .05), PO(.640, a + .05), PO(.655, a + .10)], .020)
        for r0, r1, c in ((.078, .052, 255), (.056, .038, 0), (.034, .023, 255)): x, y = PO(.715, b); X = lambda u, v: (x + u * math.cos(b) + v * math.sin(b), y - u * math.sin(b) + v * math.cos(b)); fill([X(0, r0), X(r1, 0), X(0, -r0), X(-r1, 0)], c)
    ring(.592, .022); ring(.550, .009)
    for s in (1, -1): [fill(p) for p in blade(-.385 * s, -.33, .80 * s, 1.03, .024)]
    fill([(-.27, -.40), (.27, -.40), (.27, .06), (.20, .40), (-.20, .40), (-.27, .06)], 0)
    for i in range(7): u = (i - 3) / 3; x = .165 * u; [fill([(x - .021, -.02), (x + .021, -.02), (x * 1.35 + .017, .40 - .13 * u * u), (x * 1.42, .47 - .14 * u * u), (x * 1.35 - .017, .40 - .13 * u * u)])]
    for s in (1, -1): line([(s * .25, .03), (s * .25, -.24), (s * .29, -.39)], .030); line([(s * .30, .045), (s * .155, .045)], .034)
    fill([(-.225, -.13), (.225, -.13), (.250, -.215), (-.250, -.215)]); line([(-.24, -.26), (.24, -.26)], .012); fill([(-.13, -.02), (.13, -.02), (.10, -.10), (-.10, -.10)], 0); hp = [(.0082 * 16 * math.sin(t) ** 3, .08 + .0080 * (13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))) for t in np.linspace(0, 6.28, 50)]; fill([(x * 1.35, .08 + (y - .08) * 1.35) for x, y in hp], 0); fill(hp); fill([(x, y) for x, y in crown(0, .20, .11)], 0); fill(crown(0, .205, .085))
    big = im.resize((256, 256), Image.LANCZOS); soft = im.filter(ImageFilter.GaussianBlur(12)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.12 + np.array(soft, float) * .40, 0, 255); yy, xx = np.mgrid[0:256, 0:256]; a[np.hypot(xx - 127.5, yy - 127.5) > 129] = 0
    # the corners: two banks of thick mist (round lumps, one over the other), molten ruby that runs in broad folds, and a torn veil
    def cell(c, v, blur=1.2): e = np.mgrid[0:144, 0:144] / 143.; e = np.minimum(np.minimum(e[0], 1 - e[0]), np.minimum(e[1], 1 - e[1])); x, y, w, h = c; a[y:y + h, x:x + w] = np.array(Image.fromarray((np.clip(v * np.clip(e * 9, 0, 1), 0, 1) * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(blur * 2)).resize((w, h), Image.LANCZOS), float)
    yy, xx = np.mgrid[0:144, 0:144] / 144.
    for c, sd in ((MIST, 5), (MIST2, 8)):
        g = np.random.RandomState(sd); o = np.zeros((144, 144))
        for i in range(30): u = math.sqrt((i + .5) / 30); x, y, r = .5 + .33 * u * math.cos(i * 2.4), .55 + .27 * u * math.sin(i * 2.4) * (1.15 if math.sin(i * 2.4) < 0 else .8), g.uniform(.11, .19) * (1.15 - .4 * u); b = np.sqrt(np.clip(1 - ((xx - x) ** 2 + (yy - y) ** 2) / r ** 2, 0, 1)); o = np.maximum(o, b * g.uniform(.62, 1) * (1 - .25 * u) * (.75 + .5 * np.clip((y - yy) / r, -.6, .5)))
        cell(c, o)
    n_ = cloud((0, 0, 144, 144), 72, 21); n_ = np.array(Image.fromarray((n_ * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(9)), float) / 255; cell(FLOW, .42 + .58 * np.abs(np.sin((xx * 1.6 + n_ * 1.7) * math.pi)) ** .8, .8); cell(VEIL, np.clip(cloud((0, 0, 144, 144), 36, 23) * 1.5 - .25, 0, 1), 1)
    o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255).astype(np.uint8); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_crimsonb.png"))
