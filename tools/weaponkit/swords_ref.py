"""Longswords redone on the owner's word (2026-12-26). Greed and Envy follow Berserk of Gluttony, Ea follows Fate; Deliverance, Flamecutter and the Delver's Longsword follow their own text in the mod.
python -B swords_ref.py <model dir> <sheet.png>     now / front / angled / in the hand"""
import math, os, sys
from crossbows import *

P = lambda *p: (lambda u: float(np.interp(u, [a for a, _ in p], [b for _, b in p])))


def slab(w, y0, y1, a, b, c, fn=None, th=2.4, bend=0, glow=None, seg=26, part="blade", z=0, rim=None, **kw):
    """A flat shape by its two outlines: a = (y, reach to the cutting side), b = the same for the back. fn(x, y) paints a pixel: colour or (colour, glow strength)."""
    n = lambda ps: P(*[((y - y0) / (y1 - y0), max(.01, k)) for y, k in ps]); wa, wb = n(a), n(b)
    def lore(t, g, R):
        h, m = t.shape[:2]
        for i in range(m):
            u = (i + .5) / m; A, B = wa(u), wb(u)
            for r in range(h):
                v = fn(-A + (r + .5) / h * (A + B), y0 + (y1 - y0) * u) if fn else None
                if v: 
                    v = v if isinstance(v, tuple) else (v, 0); t[r, i, :3] = mix(rgb(v[0]), BLACK, .1 * ((i * 7 + r * 5) % 4 == 0))
                    if v[1]: g[r, i] = [*rgb(v[0]), v[1]]
            if rim: t[0, i, :3] = t[h - 1, i, :3] = rgb(rim)
    w.blade([(bend * (i / 6) ** 2, y0 + (y1 - y0) * i / 6) for i in range(7)], wa, wb, edge=kw.pop("edge", ""), th=th, seg=seg, pal=c if isinstance(c, dict) else C(c), hamon=kw.pop("hamon", 0), glow=glow or "FFFFFF", lore=lore, z=z, part=part, **kw)


def greed():
    w = X(601); K, D, L, S_, B = "312A40", "17121F", "57486E", "E4C8FF", "C04CFF"
    w.gem(3, 8.6, D, L, glow=False); w.cube(0, 6, 8.4, 6.6, -3.3, 3.3, B, "metal", glow=120)                        # round black pommel, blue ring
    w.hold(12, 40); w.cube(0, 8.4, 24, 6.2, -3, 3, K, "metal", w1=5.4); w.cube(0, 24, 40, 5.4, -2.8, 2.8, K, "metal", w1=6.8)
    w.cube(0, 39, 42, 9, -4.2, 4.2, D, "metal"); w.cube(0, 42, 44.4, 7.4, -3.6, 3.6, L, "metal")
    for s in (1, -1): w.beam("body", (s * 2, 50), (s * 24, 50), 8, 7, D, "metal", -3.5, 5, 0, 5); w.beam("body", (s * 2, 50), (s * 22, 50), 3, 8.2, S_, "metal", -4.1, 2.4, 40, 6.2); w.beam("body", (s * 22, 50), (s * 25.4, 50), 5.4, 7.6, B, "crystal", -3.8, 2, 120, 4); w.beam("body", (s * 7, 50), (0, 60 if s > 0 else 40), 4, 5, K, "metal", -2.5, 3)
    w.cube(0, 41, 62, 6.4, -4, 4, D, "metal"); w.cube(0, 40.5, 60.5, 2.8, -4.7, 4.7, S_, "metal", glow=40)            # the silver cross
    w.beam("body", (-4, 60), (4, 63), 3, 8, L, "metal", -4); w.beam("body", (-4, 66), (4, 63.5), 2.6, 7.4, K, "metal", -3.7)
    def paint(x, y):
        a = A(y)
        if x < -a + 2.1: return ("FFE2FF", 235) if x < -a + 1.1 else ("D06CFF", 190)
        if y < 104 and abs(x + 1.2 - (y - 66) * .06) < 1.3 * (1 - (y - 66) / 40): return S_                              # the white split at the root
        if 142 < y < 170 and abs(x - 1.2 + (y - 142) * .07) < 1: return B, 210                                            # the blue slit
        if y > 100 and abs((x + 2) - (y - 135) * .16) < 1.6: return L, 0
        v = (y * .9 + 3.1 * math.sin(y * .21) - x * 2.6) % 27                                                                  # purple cracks run through the black, as on the old one
        if y > 72 and v < 1.4 and x < 5: return ("B63CFF", 200) if v < .8 else ("5A1E86", 90)
        return D if x > 2.2 else K
    ea_ = [(64, 5.4), (70, 6.6), (74, 5.2), (78, 7), (130, 8.2), (156, 9), (172, 7), (184, 3), (192, 0)]; A = lambda y: float(np.interp(y, *zip(*ea_)))
    slab(w, 64, 192, ea_, [(64, 4), (72, 5.6), (120, 6), (156, 6), (176, 4), (192, 0)], K, paint, 2.3, bend=7, glow=B); w.gem(50, 7.4, B, "FFE6FF"); return w, 192


def envy():
    w = X(602); K, D, L, S_, G = "2A3034", "14181B", "4A545A", "C8D2D4", "2CE07A"
    w.hold(12, 38); w.beam("body", (-7, 3), (-1, 24), 9, 7.4, D, "metal", -3.7, 7.6); w.beam("body", (-1, 23), (1, 46), 7.6, 7, K, "metal", -3.5, 9)                # the bent gun grip
    w.beam("body", (-8.4, 0), (-7, 4), 10.4, 8.6, L, "metal", -4.3); [w.beam("body", (-6 + k * 1.5, 7 + k * 5.4), (-5.6 + k * 1.5, 8.6 + k * 5.4), 9.2, 8.2, L, "metal", -4.1) for k in range(3)]
    for p, q in (((-4, 41), (-13, 40)), ((-13, 39), (-15, 50)), ((-15, 49), (-9, 57))): w.beam("body", p, q, 2, 3, S_, "metal", -1.5)                      # trigger guard and trigger
    w.beam("body", (-6, 50), (-9.4, 43), 2, 2.4, L, "metal", -1.2, 1.2)
    fa = [(44, 5), (52, 8), (58, 13), (74, 15), (79, 14), (86, 9), (100, 7), (114, 8.4), (119, 14), (122, 14.6), (150, 13), (172, 8.6), (186, 3.4), (194, 0)]; A = lambda y: float(np.interp(y, *zip(*fa)))
    fb = [(44, 5), (56, 7), (66, 8), (74, 11), (80, 11.6), (150, 9.6), (170, 7.4), (186, 3), (194, 0)]
    def paint(x, y):
        a = A(y); e = ((y - 72) / 12.5) ** 2 + ((x + 4.2) / 5.2) ** 2
        if e < 1:                                                                                                     # the green eye
            if abs(y - 72 - (x + 4.2) * .5) < 1.4: return "04130A"
            return ("B6FFD2" if e < .16 else G if int(y + x) % 5 else "128A48"), 225
        if e < 1.75: return D
        if y > 116 and x < -a + 2.6: return "B9C4C8" if x < -a + 1.3 else "7E8A90"                                      # the edge
        if y < 92 and (e < 3 or (x > 1 and abs(x - 3.4) < 1.7)) and y > 47: return S_
        if 80 <= y < 140 and abs(x - 1.4) < max(.7, 2.6 - (y - 80) * .034): return S_                                    # the long silver spike
        if 86 < y < 112 and x < -a + 1.8: return L
        return K if x < 4 else D
    slab(w, 44, 194, fa, fb, K, paint, 3.6, bend=3, glow=G, seg=34)
    w.beam("body", (3, 52), (12, 56), 5, 5, S_, "metal", -2.5, 4); w.beam("body", (11, 54.6), (13, 45), 4.4, 4, S_, "metal", -2, .8)                              # the silver spur on the back
    w.cube(9, 72, 126, 6.4, -4.4, 4.4, D, "metal"); w.cube(9, 126, 150, 5, -3.2, 3.2, K, "metal"); w.cube(9.2, 148, 153, 6.4, -4, 4, L, "metal"); w.cube(9.2, 153, 153.4, 3, -1.8, 1.8, G, "plain", glow=150)      # the barrel
    [w.cube(9, q, q + 2, 7.4, -5, 5, L, "metal") for q in (78, 100, 122)]; [w.beam("body", (-13 + k * 1.7, 79 + k * 3.6), (-17.4 + k * 1.9, 81.4 + k * 3.6), 2.6, 2.6, S_, "metal", -1.3, .8) for k in range(4)]
    return w, 194


def glyph(H, W_, seed):
    """Black stone with crimson lines that run straight, then on the slant, like the drawing."""
    R = np.random.default_rng(seed); a = np.zeros((H, W_, 4)); a[..., 3] = 255; g = np.zeros((H, W_, 4))
    for y in range(H):
        for x in range(W_): a[y, x, :3] = mix(rgb("1C0A0E"), BLACK, .35 * ((x * 3 + y * 5) % 7 == 0))
    for k in range(2):                                                     # bold lines: a straight run, a slant, a straight run
        lo = 1 + k * (W_ // 2); x, y, d = lo + 1, 1, 0
        while y < H - 1:
            for _ in range(int(R.integers(3, 6)) if d else int(R.integers(5, 10))):
                for o in (0, 1):
                    j = int(x) + o
                    if y < H - 1 and 0 <= j < W_: a[int(y), j, :3] = rgb("FF6A70" if o == 0 else "E01E34"); g[int(y), j] = [*rgb("FF2A3C"), 225]
                y += 1; x += d; d = 0 if d and not lo <= x + d <= lo + W_ // 2 - 2 else d
            d = 0 if d else (1 if x < lo + W_ // 4 - 1 else -1)
            if R.random() < .35: y += 2
    a[0, :, :3] = a[-1, :, :3] = rgb("4A1218"); return a, g


def ea():
    w = X(603); G, H_, D, B = "D8BC68", "FFF0B4", "8A6A2C", "2A2490"
    w.hold(14, 40); w.beam("body", (0, 10), (-3, -5), 7, 5, G, "metal", -2.5, 14, 0, 3); [w.beam("body", (x * .4, 7), (x - 2.4, -4), .9, 5.6, D, "metal", -2.8) for x in (-3.6, 0, 3.6)]                    # the fishtail
    w.gem(12.5, 9.4, G, H_, glow=False); w.cube(0, 11.4, 13.4, 9.6, -4.8, 4.8, B, "metal"); w.cube(0, 16, 30, 7, -3.5, 3.5, G, "metal", w1=5.8, d1=6); w.cube(0, 30, 62, 5.8, -3, 3, G, "metal", w1=7.4, d1=7)
    for k, (y0, y1, wd) in enumerate(((60, 112, 13.4), (112.6, 150, 12.4), (150.6, 182, 11.4))):                            # three rolls, each turning against the next
        with turning(w, speed=2.4 if k % 2 else -2.4): head(w, y0, y1, wd, wd, wd * .29, *glyph(int(y1 - y0), int(wd), 5 + k))
    w.cube(0, 181.6, 184, 8, -4, 4, D, "metal"); w.beam("body", (-3.6, 184), (3.4, 188), 3, 5, H_, "metal", -2.5, 2.4); w.beam("body", (3.6, 185), (-3.2, 190.4), 2.8, 4, G, "metal", -2, 1.8)
    def shell(seed, text=False):
        def f(x, y):
            if text and (int(y * 1.0 + x * .55) % 11 in (0,)) and int(x) % 3: return "3A2E7A"
            q = (x * .62 - y * .42 + seed) % 11
            if not text and 3 < q < 6.2 and abs(x) > 1: return B if q > 3.7 else "181250"
            return H_ if (x - y * .5 + seed) % 23 < 1.5 else G
        return f
    #  back skirt with writing, middle cloak, upper petal: every layer flares to the back (+x), over the hand
    slab(w, 38, 78, [(38, -14), (50, -3), (62, 6), (78, 5)], [(38, 23), (48, 20), (62, 14), (78, 7)], G, shell(0, True), 5.6, seg=10, part="shell", rim="5E4618")
    slab(w, 53, 97, [(53, 4), (57, 13), (66, 12), (82, 8), (97, 1)], [(53, 23), (56, 22), (70, 14), (86, 9), (97, 4)], G, shell(3), 8.6, seg=12, part="shell", rim="5E4618")
    slab(w, 70, 116, [(70, 10), (76, 11), (90, 8.4), (104, 4), (116, -5)], [(70, 16), (76, 14), (92, 10), (106, 9), (116, 7)], H_, shell(8), 10, seg=12, part="shell", rim="5E4618")
    return w, 192


def flamecutter():
    w = X(604); I, D, G, H_, F = "3A3230", "201A1A", "D9A03A", "FFD98A", "FF8A20"
    # dwarf work: square blocks of black iron and gold, an ember in the middle, the shackle of the fire lord hanging open
    w.cube(0, 0, 7, 12, -6, 6, I, "metal"); w.cube(0, 1.8, 5.2, 13, -6.6, 6.6, G, "metal"); w.cube(0, -2, 0, 7, -3.5, 3.5, G, "metal"); w.hold(11, 38)
    w.cube(0, 7, 40, 6.6, -3.3, 3.3, "5A1E14", "plain"); [w.cube(0, q, q + 3, 7.8, -4, 4, "7A2A18" if k % 2 else "46160E", "wood") for k, q in enumerate(range(9, 38, 5))]
    w.cube(0, 39, 43, 11, -5.4, 5.4, G, "metal")
    for s in (1, -1): w.cube(s * 13, 43, 53, 14, -4.6, 4.6, I, "metal"); w.cube(s * 13, 46.4, 49.4, 14.6, -5.2, 5.2, G, "metal"); w.cube(s * 21, 41, 58, 6, -5.4, 5.4, I, "metal"); w.cube(s * 21, 55.6, 58.6, 7, -6, 6, G, "metal"); w.cube(s * 21, 40.4, 43, 7, -6, 6, G, "metal"); w.beam("body", (s * 21, 58), (s * 22, 65), 4, 5, D, "metal", -2.5, .8)
    w.cube(0, 42, 61, 14, -6.4, 6.4, I, "metal"); [w.cube(0, q, q + 2, 15, -7, 7, G, "metal") for q in (42, 59)]; w.cube(0, 46.6, 56.6, 8, -7.6, 7.6, F, "crystal", glow=230)
    for k, (x, y) in enumerate(((21, 38.6), (22, 34.4), (21, 30.2))): w.cube(x, y - 2.6, y + 1.8, 3.6 if k % 2 else 1.6, -1 if k % 2 else -2, 1 if k % 2 else 2, "8A8078", "metal")
    [w.beam("body", p, q, 1.8, 2.4, "8A8078", "metal", -1.2) for p, q in (((21, 28), (17, 25)), ((17, 25), (17, 20)), ((21, 28), (25, 25)))]
    lick = lambda y: 3.4 * ((y - 60) % 27 / 27)                                                                         # tongues that climb: each one opens, then leaves the blade
    fa = [(58, 6)]; fb = [(58, 6)]
    for f, off in ((fa, 0), (fb, 13)):
        for y in range(62, 178, 3): t = ((y + off) % 29) / 29; k = 1 - max(0, y - 120) / 74; f.append((y, (6 + 5.4 * t ** 1.4) * k + 1))
        f += [(184, 2.6), (194, 0)]
    A, B_ = (lambda y, f=f: float(np.interp(y, *zip(*f))) for f in (fa, fb))
    def paint(x, y):
        a = A(y) if x < 0 else B_(y); r = abs(x + 1.4 * math.sin(y * .16)) / max(a, 1); n = ((int(x * 1.3) * 13 + int(y / 2) * 7) % 5) * .035
        if y < 84 and abs(x) < 4.6 - (y - 58) * .13: return (H_, 200) if int(y) % 7 < 2 and abs(x) < 2 else I                 # an iron tongue with runes holds the root
        return [("FFF6C8", 235), ("FFD04A", 220), ("FF9420", 190), ("E8501A", 150), ("A02412", 90)][min(4, int((r + n) * 5))]
    slab(w, 58, 194, fa, fb, "C03A16", paint, 3, bend=0, glow=F, seg=44)
    for s, y, x in ((1, 98, 9), (-1, 114, 9), (1, 136, 7)): w.beam("body", (s * x, y), (s * (x + 5), y + 11), 4, 2.6, "FF9420", "crystal", -1.3, .7, 200, .8)
    with turning(w, at=(0, 120, 0)): [cross(w, 15 * math.cos(a), 95 + i * 19, "flame", F, .9) for i, a in enumerate((0, 2.1, 4.2, .9))]
    return w, 194


def deliverance():
    w = X(605); T, D, L, G, H_, F = "2F9C86", "10403A", "A8F0DC", "D9B04A", "FFEFB0", "6FFFC8"
    # the sword of justice: its guard is a pair of scales, the needle of the scales is the blade's gold spine
    w.cube(0, -3, 0, 5, -2.5, 2.5, G, "metal"); w.cube(0, 0, 6, 10, -5, 5, D, "metal"); w.cube(0, 1.6, 4.4, 5, -5.8, 5.8, F, "crystal", glow=190); w.cube(0, 6, 8, 7.6, -3.8, 3.8, G, "metal"); w.hold(12, 40)
    w.cube(0, 8, 41, 6, -3, 3, D, "plain"); [w.beam("body", (-3.3, q), (3.3, q + 3.4), 1.5, 7, G, "metal", -3.5) for q in (11, 17.4, 23.8, 30.2, 36.6)]
    w.cube(0, 41, 45, 9, -4.4, 4.4, G, "metal"); w.cube(0, 45, 60, 9, -4.4, 4.4, D, "metal"); w.cube(0, 48, 56, 6, -5.6, 5.6, F, "crystal", glow=220)
    for s in (1, -1):
        w.beam("body", (s * 4, 54), (s * 14, 58), 4.4, 5, G, "metal", -2.5, 3.6); w.beam("body", (s * 13.4, 58), (s * 25, 55), 3.6, 4.4, G, "metal", -2.2, 2.4); w.cube(s * 25, 52.6, 58, 4, -2.6, 2.6, H_, "metal")
        for z in (-1, 1): w.beam("body", (s * 25, 53), (s * (25 - 5), 40), .8, .8, "B8923A", "metal", z * 2 - .4); w.beam("body", (s * 25, 53), (s * (25 + 5), 40), .8, .8, "B8923A", "metal", z * 2 - .4)
        w.cube(s * 25, 38, 40.4, 12, -5, 5, G, "metal"); w.cube(s * 25, 35.6, 38, 8, -3.4, 3.4, "A87E2E", "metal"); w.cube(s * 25, 40.4, 45.4, 4.6, -2.3, 2.3, F, "crystal", glow=200, w1=.8, d1=.8)
    ed = [(58, 5), (62, 8), (68, 6.6), (150, 7.6), (172, 7), (192, 0)]; A = lambda y: float(np.interp(y, *zip(*ed)))
    def paint(x, y):
        r = A(y) - abs(x)
        if abs(x) < 1.1 and y < 160: return (H_ if int(y) % 12 < 2 else G), 60
        if abs(x) < 2.2 and y < 164: return D
        if r < 1.4: return "E8FFF8", 120
        if r < 2.6: return L
        return T if (int(y) + int(abs(x)) * 2) % 17 > 3 else "57C4AC"
    slab(w, 58, 192, ed, ed, T, paint, 2.8, glow=F)
    for s, y, h in ((1, 64, 24), (-1, 74, 20), (1, 92, 16)): w.beam("flame", (s * 7, y), (s * 12, y + h * .55), 4.6, 2.6, "3FD8A0", "crystal", -1.3, 3.4, 170); w.beam("flame", (s * 12, y + h * .5), (s * 9.6, y + h), 3.4, 2, "B8FFE4", "crystal", -1, .5, 210, .6)
    return w, 192


def delver():
    w = X(606); S_, D, L, I, H_, W_ = "9AA3B0", "5E6672", "D6DCE6", "565048", "5A3C24", "B9AE96"
    # a plain working sword that many hands have carried: straight steel, tally scratches, blank name tags on a thong
    w.cube(0, -1, 7, 10, -4, 4, I, "metal"); w.cube(0, 1, 5, 11.4, -4.8, 4.8, "7A7266", "metal"); w.hold(11, 40); w.cube(0, 7, 42, 6.2, -3.1, 3.1, H_, "wood")
    [w.beam("body", (-3.5, 10 + k * 4.6), (3.5, 12.4 + k * 4.6), 3, 7.4, "7A5432" if k % 2 else "6A4628", "plain", -3.7) for k in range(4)]; [w.beam("body", (-3.7, 29 + k * 3.2), (3.7, 30.4 + k * 3.2), 2.8, 7.8, W_ if k % 2 else "A2977E", "plain", -3.9) for k in range(4)]       # leather, and a rag where it wore through
    w.cube(0, 43, 50, 40, -3.4, 3.4, I, "metal"); [w.cube(s * 19, 42, 51, 5, -4.2, 4.2, "7A7266", "metal") for s in (1, -1)]; w.cube(0, 41, 54, 10, -4.6, 4.6, "7A7266", "metal"); [w.cube(x, 45.6, 47.6, 2, 3.2, 4.1, "2E2A26", "plain") for x in (-11, 11)]
    for k, (x, y, z) in enumerate(((12, 41, 3.8), (15.4, 38.6, 3), (9.6, 36.4, 4.4))): w.beam("body", (13, 44), (x, y - 1), .8, .8, H_, "plain", z); w.cube(x, y - 9, y - 1, 4.2, z - .4, z + .5, ("C2C8D0", "A89A6A", "8E99A8")[k], "metal")
    fa = [(50, 7), (76, 7.4), (77, 5.6), (79.6, 5.6), (81, 7.2), (131, 6.6), (132.4, 4.8), (134, 6.6), (168, 6), (190, 0)]; fb = [(50, 7), (108, 7), (109, 5.4), (111, 5.4), (112, 6.9), (168, 6), (190, 0)]; A, B_ = (lambda y, f=f: float(np.interp(y, *zip(*f))) for f in (fa, fb))
    def paint(x, y):
        r = (A(y) if x < 0 else B_(y)) - abs(x)
        if 60 < y < 74 and abs(x) > 2.4 and r > 2 and int(y) % 3 == 0: return "4A525E"                                     # tallies: five and a stroke
        if abs(x) < 2 and y < 140: return D if x < 0 else "7A828E"
        if r < 1.5: return "EEF2F8"
        return L if (int(y * 2) + int(x) * 9) % 31 < 2 else S_
    slab(w, 50, 190, fa, fb, S_, paint, 2.7); return w, 192


# Final Fantasy VII, put in on the owner's yes (2026-12-27)
def buster():                                                                   # Final Fantasy VII: a flat steel slab, slanted chisel point, bright bevelled edge, bolted hand guard, two materia holes, red wrapped two-hand grip
    w = X(67); E, B, T, Z = -14, 13, 200, 2.1; low = 176; y0 = 53                  # cutting side, back, top of the point, half thickness, top of the straight edge
    top = lambda x: low + (x - E) * (T - low) / (B - E)
    bev = 6.0; ix = E + bev; it = lambda x: top(x) - 7.5                             # the flat starts here, the edge slopes away from it
    holes = ((3.2, 65.0, "2FE08A", "D8FFE8", "0E7A48"), (3.2, 79.0, "FFA63C", "FFF0C8", "A85A10"))
    H, W = T - y0, B - E; a = np.zeros((H * 1, W, 4)); a[..., 3] = 255
    R = np.random.default_rng(67); streak = R.random((H // 29 + 2, W)).repeat(29, 0); streak = np.stack([np.roll(streak[:, j], j * 11 % 29) for j in range(W)], 1)
    for i in range(H):
        for j in range(W):
            x, y = E + j + .5, T - i - .5; d = min(x - E, (top(x) - y) * .75); v = rgb("8D96A6")
            if d < 1.2: v = rgb("FFFFFF")
            elif d < bev - 1: v = mix(rgb("F4F8FF"), rgb("CBD5E4"), (d - 1) / 5)
            elif d < bev: v = rgb("5C6474")                                       # the grind line
            else:
                v = mix(v, rgb("727A8B"), .4 * (streak[i, j] > .7)); v = mix(v, rgb("B4BECE"), .35 * (streak[i, j] < .1))      # rolled steel, long streaks
                if x > B - 1.2: v = rgb("C3CCDA")
                elif x > B - 2.4: v = rgb("626A7A")
            for k, (hx, hy, *_c) in enumerate(holes):
                q = math.hypot(x - hx, y - hy)
                if q < 3.4: a[i, j, 3] = 0
                elif q < 4.7: v = rgb("D5DCE8") if y > hy - x + hx else rgb("4A5160")
            a[i, j, :3] = v
    for (cx, cy), n in (((-7, 121), 5), ((-6, 150), 4), ((6, 170), 6)):              # honest dents and scratches of a used sword
        for k in range(n): i, j = int(T - cy - k), int(cx - E + k * .6); a[i, j, :3] = rgb("565E6E"); a[i, j + 1, :3] = rgb("D0D8E4")
    at = w.alloc(a); uv = lambda p: (at[0] + min(W - .02, max(.02, p[0] - E)), at[1] + min(H - .02, max(.02, T - p[1])))
    def f(p, out): w.quad("blade", p, [uv(v) for v in p], out, 0)
    for s in (1, -1):
        z = s * Z
        f([(ix, y0, z), (B, y0, z), (B, it(B), z), (ix, it(ix), z)], (0, 0, s))
        f([(E, y0, 0), (ix, y0, z), (ix, it(ix), z), (E, low, 0)], (-.4, 0, s)); f([(E, low, 0), (ix, it(ix), z), (B, it(B), z), (B, T, 0)], (-.2, .5, s))
    f([(B, y0, -Z), (B, y0, Z), (B, it(B), Z), (B, it(B), -Z)], (1, 0, 0)); f([(B, it(B), -Z), (B, it(B), Z), (B, T, 0), (B, T, 0)], (1, 0, 0))
    for hx, hy, c, hi, lo in holes: w.orb(hy, 3.3, c, hi, lo, x=hx, part="materia")
    M, HI, LO = "7C8596", "C8D0DE", "454C5A"
    w.cube(0, 42, 54, 32, -4.2, 4.2, M, "metal", part="guard"); w.cube(0, 52.6, 55, 33.4, -4.9, 4.9, HI, "metal", part="guard"); w.cube(0, 41, 43.4, 33.4, -4.9, 4.9, LO, "metal", part="guard")
    for k in range(6): w.cube(-12.5 + 5 * k, 46.6, 49.8, 3, -5.3, 5.3, "DCE3EE", "metal", part="bolt")
    w.cube(0, 38, 41.5, 9, -3.6, 3.6, M, "metal", part="collar"); w.grip(5, 38, 6.4, ("7A1A20", "5E1218"), ("5E1016", "A3262E", "C94A4A")); w.cube(0, 0, 5.4, 8, -3.6, 3.6, M, "metal", part="pommel"); w.cube(0, -1.4, 1, 6, -2.6, 2.6, HI, "metal", part="pommel")
    return w, T


R = dict(buster_sword=buster, black_gunblade_of_envy=envy, black_sword_greed=greed, deliverance=deliverance, delvers_longsword=delver, ea_sword_of_rupture=ea, flamecutter=flamecutter)
NAMES = dict(buster_sword="67. Buster Sword", black_gunblade_of_envy="15. Black Gunblade of Envy", black_sword_greed="17. Black Sword Greed", deliverance="18. Deliverance", delvers_longsword="19. Delver's Longsword", ea_sword_of_rupture="20. Ea, Sword of Rupture", flamecutter="21. Flamecutter")

def turned(m, k, w, h, deg):
    """The weapon alone, upright, turned about its own length."""
    ly, Q, _, _ = m["quads"]; q = Q[ly == 0].reshape(-1, 3); c = (q.min(0) + q.max(0)) / 2; f = 1 / max(np.ptp(q[:, 1]), np.ptp(q[:, 0]) * h / w); a = math.radians(deg); T = np.array(((math.cos(a), 0, math.sin(a)), (0, 1, 0), (-math.sin(a), 0, math.cos(a))))
    s = V.Scene(w, h, np.array((0, 1e-3, 3.0)), (0, 0, 0), 20, (.36, .39, .46), up=(0, 1, 0)); V.put(s, m, k, lambda p, d: p @ T.T if d else ((p - c) * f) @ T.T); return s.image()


if __name__ == "__main__":
    import all_run, compare as CP
    from PIL import Image, ImageDraw, ImageFont
    out, png = sys.argv[1:3]; only = sys.argv[3].split(",") if len(sys.argv) > 3 else list(R); all_run.RS.update(R); W_, H_ = 300, 760; F_ = lambda n: ImageFont.load_default(n); cw = W_ * 3 + 520 + 40
    im = Image.new("RGB", (cw * 2, 50 + (len(only) + 1) // 2 * (H_ + 60)), (16, 18, 26)); d = ImageDraw.Draw(im)
    for n, i in enumerate(only):
        m, quads = all_run.build(i, out); print(i, quads); x0, y0 = n % 2 * cw, 50 + n // 2 * (H_ + 60); k = os.path.join(out, i); now = os.path.join(V.A, "weapon_meshes", i + ".txt"), os.path.join(V.A, "textures/entity/weapon", i)
        cells = [turned(V.load(now[0]), now[1], W_, H_, 0)] + [turned(m, k, W_, H_, d) for d in (0, 55)] + [CP.hand(m, k, i, 520, H_, yaw=150, dist=2.5, target=(.45, .75, -.6), bg=(.36, .39, .46), bright=1)]
        for c, a in enumerate(cells): im.paste(a, (x0 + c * W_ + (20 if c else 0), y0))
        d.text((x0 + 10, y0 + H_ + 8), NAMES[i], font=F_(34), fill=(255, 255, 255)); [d.text((x0 + q * W_ + 30 * (q > 0) + 8, y0 + 8), t, font=F_(26), fill=(255, 214, 110)) for q, t in enumerate(("NOW", "NEW", "", ""))]
    im.save(png)
