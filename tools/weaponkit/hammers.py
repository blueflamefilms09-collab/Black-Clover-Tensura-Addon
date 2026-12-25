"""Relic redesign, batch 2: five hammers, each keeping what the old one is known by. PREVIEW ONLY.   python -B hammers.py <out dir>"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from samples import *
from kit import mix


def P(*c): return pal(*c)


def face(col, hi, lo, seed, H=30, W=48):
    """Pixel metal: a lit top edge, a dark bottom edge, blotches."""
    R = np.random.default_rng(seed); a = np.zeros((H, W, 4)); a[..., 3] = 255
    n = R.random((H // 3 + 1, W // 3 + 1)).repeat(3, 0).repeat(3, 1)[:H, :W]
    for y in range(H):
        for x in range(W):
            v = rgb(col)
            if n[y, x] < .25: v = mix(v, rgb(lo), .5)
            elif n[y, x] > .82: v = mix(v, rgb(hi), .4)
            if y < 2 or x < 2: v = mix(v, rgb(hi), .55)
            if y > H - 3 or x > W - 3: v = mix(v, rgb(lo), .7)
            a[y, x, :3] = v
    return a


def line(a, g, pts_, col, glow, th=1):
    """A jagged line painted on a face, in (x, y) fractions."""
    H, W = a.shape[:2]
    for (x0, y0), (x1, y1) in zip(pts_, pts_[1:]):
        for t in np.linspace(0, 1, 60):
            x, y = int((x0 + (x1 - x0) * t) * (W - 1)), int((y0 + (y1 - y0) * t) * (H - 1))
            for dx in range(th):
                for dy in range(th):
                    if 0 <= y + dy < H and 0 <= x + dx < W:
                        a[y + dy, x + dx, :3] = rgb(col); g[y + dy, x + dx] = [*rgb(glow), 230]


def head(w, y0, y1, W, D, c, tex, glow=None, cx=0.0, W1=None):
    """A chamfered block; glow is painted the same size as tex and lit in layer 2."""
    start, orig, first = len(w.q), w.alloc, []
    def alloc(a, g=None):
        if not first: first.append(1); return orig(a, glow)
        return orig(a, g)
    w.alloc = alloc
    w.prism("head", y0, y1, W, D, c, tex, tex, w1=W1, cx=cx)
    w.alloc = orig
    if glow is not None: w.q += [("head_glow", 2, None, q[3], q[4]) for q in w.q[start:]]


def spike(w, path, width, col, th=2.0, glow=None):
    w.blade(path, pts((0, width), (1, 0)), edge="a", th=th, seg=10, pal=col, hamon=1.0, glow=glow, part="spike")


def haft(w, wood, fit, ito, y1=84):
    w.pole(6, y1, 6.5, *wood); w.grip(9, 40, 8, *ito); w.band(3, 6, 10, fit, d=8); w.band(40, 4, 9.5, fit, d=8); w.band(y1 - 5, 5, 10, fit, d=8)


def doom_hammer():                                                       # black iron, the orange doom eye, one hooked claw, a top spike
    w = Weapon(31)
    iron = P("08080C", "26242E", "5A5668", "9A94A8"); fit = ("3A3644", "6A6478", "14121A")
    haft(w, ("1C1418", "3A2A30", "0C080A"), fit, (("2A2024", "181014"), ("0C0808", "24140C", "6A3410")))
    a = face("24222C", "6A6478", "0A0A10", 1); g = np.zeros_like(a)
    ring = [(.5 + .14 * math.cos(t), .5 + .24 * math.sin(t)) for t in np.linspace(0, 2 * math.pi, 9)]
    line(a, g, ring, "FF8A30", "FF5A10", 2); line(a, g, [(.5, .24), (.5, .58)], "FFD080", "FF7A20", 2); line(a, g, [(.41, .74), (.5, .56), (.59, .74)], "FFD080", "FF7A20", 2)     # the old eye: bar and chevron
    for x in (.12, .84): line(a, g, [(x, .14), (x + .02, .16)], "8A8498", "000000", 2); line(a, g, [(x, .8), (x + .02, .82)], "8A8498", "000000", 2)
    head(w, 80, 108, 34, 20, 3, a, g)
    head(w, 83, 105, 8, 24, 2, face("34303E", "7A748A", "100E16", 2, 22, 24), cx=19)
    spike(w, [(-16, 100), (-27, 98), (-33, 86), (-31, 70)], 12, iron, 3.0, "FF5A10")
    spike(w, [(23, 94), (36, 94)], 5, iron, 3.0, "FF5A10")
    spike(w, [(0, 107), (0, 122)], 4.5, iron, 2.6, "FF5A10")
    return w


def hammer_of_thunderbolts():                                            # a giant's gold-bound block of storm steel, white bolts on the faces
    w = Weapon(32); gold = GOLD
    haft(w, ("3A4254", "8B94A6", "1B1E29"), gold, (("6B4A2E", "54391F"), ("12182C", "24345C", "5A78B8")))
    a = face("66769A", "C8D8F4", "2A344C", 3); g = np.zeros_like(a)
    line(a, g, [(.66, .02), (.42, .42), (.56, .46), (.3, .98)], "FFFFFF", "9AD8FF", 3)
    head(w, 79, 112, 40, 24, 5, a, g)
    for x in (-22, 22): head(w, 77, 114, 7, 28, 2, face("B88A2C", "FFE9A0", "6A4814", 4, 37, 30), cx=x)
    head(w, 112, 116, 16, 16, 3, face("B88A2C", "FFE9A0", "6A4814", 5, 4, 20))
    w.gem(121, 8, "70C8FF", "F0FAFF")
    for s in (1, -1):
        w.blade([(s * 27, 100), (s * 33, 104), (s * 30, 110), (s * 37, 118)], pts((0, 1.3), (1, .3)), edge="", th=.6, seg=9, pal=P("70C8FF", "D8F4FF", "FFFFFF", "FFFFFF"), hamon=0, glow="70C8FF", part="arc")
    return w


def starsplitter_hammer():                                               # a fallen star: a boulder of night rock cracked through with gold light
    w = Weapon(33); w.mote_scale = 1.0
    violet = ("7A5AB8", "C0A0F0", "3A2860")
    haft(w, ("2A1E44", "5A4488", "140C24"), GOLD, (("8A78A8", "6A5888"), ("140C24", "34205C", "8A68D0")))
    for y0, y1, W, D in ((78, 84, 24, 16), (84, 92, 36, 24), (92, 104, 44, 28), (104, 112, 34, 22), (112, 117, 22, 14)):
        a = face("3A2E5C", "8A74C0", "160E2C", y0, max(2, y1 - y0), 48); g = np.zeros_like(a)
        t0, t1 = (y0 - 78) / 39, (y1 - 78) / 39                          # one crack running up through every slab
        crack = lambda t: .5 + .13 * math.sin(t * 9) + (t - .5) * .2
        line(a, g, [(crack(t1), 0), (crack((t0 + t1) / 2), .5), (crack(t0), 1)], "FFF0A0", "FFB020", 3)
        for sx, sy in ((.3, .4), (.72, .6)): line(a, g, [(sx, sy), (sx + .01, sy)], "FFFFFF", "C0A0FF", 2)
        head(w, y0, y1, W, D, min(W, D) * .28, a, g)
    spike(w, [(0, 116), (0, 132)], 6, P("5A3A10", "D9A93F", "FFE9A0", "FFF6D0"), 2.6, "FFB020")
    for s in (1, -1): spike(w, [(s * 20, 98), (s * 33, 98)], 5, P("2A1E44", "7A5AB8", "C0A0F0", "F0E0FF"), 2.6, "8A68FF")
    for x, y in ((-27, 114), (29, 82), (19, 124)):
        star = sprite(["..c..", "..W..", "cWWWc", "..W..", "..c.."], {"c": "FFD050", "W": "FFFFF0"}); at = w.alloc(star, glow_of(star, lambda a: a[..., 3] > 0, "FFD050", 110))
        for side in (1, -1):
            w.quad("star", [np.array((x + 3.5 * i, y + 3.5 * j, .3 * side)) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 5, 5), np.array((0, 0, side)), 0)
    return w


def vanguard_hammer():                                                   # banded steel block, top spike, crimson cross-strap and the wound ribbon
    w = Weapon(34)
    steel = ("8B94A6", "E0E8F4", "4A5266"); red = P("4A0810", "A81828", "E03848", "FF8890")
    haft(w, ("8B94A6", "E0E8F4", "4A5266"), steel, (("B7A49C", "8A7870"), ("2A060A", "5A0F18", "B02838")))
    a = face("8E99AE", "F2F8FF", "4A5266", 6); g = np.zeros_like(a)
    for x in (.1, .86):
        for y in (.12, .8): line(a, np.zeros_like(a), [(x, y), (x + .02, y)], "3A3F52", "000000", 3)
    for d in (-.05, 0, .05): line(a, np.zeros_like(a), [(.32 + d, .96), (.68 + d, .04)], "A81828", "000000", 2)
    head(w, 80, 110, 36, 22, 3, a)
    for y in (78, 108): head(w, y, y + 4, 39, 25, 2, face("6A7488", "D0D8E8", "30384A", y, 4, 48))
    spike(w, [(0, 112), (0, 130)], 6, P("3A3F52", "8E99AE", "F2F8FF", "FFFFFF"), 3.0)
    turns = [(9 * math.sin((y - 42) * .24), y) for y in range(42, 77, 3)]
    w.blade(turns, pts((0, 1.6), (1, 1.6)), edge="", th=.7, seg=30, pal=red, hamon=0, part="ribbon", z=4.5)
    w.blade([(0, 76), (16, 74), (21, 62), (30, 55)], pts((0, 2.4), (.8, 2), (1, 0)), edge="", th=.6, seg=12, pal=red, hamon=0, part="ribbon")
    return w


def ignareths_forge_hammer():                                            # black iron that never cooled: an anvil head split with molten seams, a small crown
    w = Weapon(35); w.mote_scale = 1.3
    fit = ("C87828", "FFD890", "5A2A08")
    haft(w, ("241A1C", "4A3438", "100A0C"), fit, (("3A2420", "241410"), ("140A06", "3A1A08", "C85A18")))
    def hot(seed, H, W_):
        a = face("2A1E1E", "6A5450", "0E0808", seed, H, W_); g = np.zeros_like(a)
        line(a, g, [(0, .55), (.2, .45), (.38, .62), (.55, .42), (.74, .6), (1, .48)], "FFB040", "FF5A10", 3)
        line(a, g, [(.38, .62), (.3, 1)], "FF7A20", "FF4000", 2); line(a, g, [(.55, .42), (.66, 0)], "FF7A20", "FF4000", 2)
        return a, g
    head(w, 80, 86, 26, 20, 3, face("2A1E1E", "6A5450", "0E0808", 7, 6, 36))
    head(w, 86, 110, 46, 26, 4, *hot(8, 24, 56))
    for x in (-25, 25): head(w, 88, 108, 6, 30, 2, face("C87828", "FFD890", "5A2A08", 9, 20, 34), cx=x)
    head(w, 110, 114, 24, 18, 2, face("C87828", "FFD890", "5A2A08", 10, 4, 30))
    for x, h in ((-10, 9), (-5, 6), (0, 13), (5, 6), (10, 9)):
        spike(w, [(x, 113), (x, 113 + h)], 2.2, P("5A2A08", "C87828", "FFD890", "FFF0C0"), 1.6, "FF8A20")
    ember = sprite(["cW", "Wc"], {"c": "FF5A10", "W": "FFD080"})
    for x, y in ((-30, 116), (-18, 130), (22, 124), (33, 108), (14, 136)):
        at = w.alloc(ember, glow_of(ember, lambda a: a[..., 3] > 0, "FF7A20", 160))
        for side in (1, -1):
            w.quad("ember", [np.array((x + 2 * i, y + 2 * j, .3 * side)) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 2, 2), np.array((0, 0, side)), 0)
    return w


def main(out):
    models = os.path.join(out, "models"); cells = []
    for f in (doom_hammer, hammer_of_thunderbolts, starsplitter_hammer, vanguard_hammer, ignareths_forge_hammer):
        i = f.__name__; base = os.path.join(V.A, "weapon_meshes", i + ".txt"); sz = os.path.join(V.A, "weapon_meshes_sz", i + ".txt")
        old = V.load(sz if os.path.exists(sz) else base); skin = os.path.join(V.A, "textures/entity/weapon", i)
        grip = V.grip_of(old, "hammer"); y = old["quads"][1][..., 1]; y0, y1 = y.min(), y.max()
        q, _ = export(f(), i, models, old, grip, (grip[1] - y0) / (y1 - y0) * 128, 128)
        new = V.load(os.path.join(models, i + ".txt")); sc = V.gl.read_display(A.display(i), "thirdperson_righthand")[2]
        span = lambda m: max(np.ptp(m["quads"][1][..., 1]), np.ptp(m["quads"][1][..., 0]) * 2.4) * m["place"][3] * sc * 1.08
        sp = max(span(old), span(new)); name = i.replace("_", " ")
        cells.append([V.label(A.side(old, skin, sc, 620, 260, sp, bg=V.DARK), "NOW  " + name), V.label(A.side(new, os.path.join(models, i), sc, 620, 260, sp, bg=V.DARK), "NEW  %d  %s" % (len(cells) + 1, name))])
        print(i, q)
    V.grid(cells).save(os.path.join(out, "hammers.png"), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1])
