"""Fenrir: eight skill icons (scripted pixel art, preview only). usage: python make_icons.py [out folder] [part of an id: only those, no sheet]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
icon_kit.lit = lambda c, k=.45: icon_kit.mix(c, (240, 250, 255) if c[2] > c[0] else (255, 250, 228), k); icon_kit.W = (248, 252, 255)      # cold light on ice, warm light on gold
from icon_kit import *
ICE, DEEP, SKY = (88, 224, 255), (34, 110, 220), (30, 78, 176)                       # 58E0FF is the card's own colour
WHITE, FUR, SHADE, DARK = (242, 247, 255), (198, 212, 242), (126, 148, 204), (66, 84, 156)
NAVY, IRON, BLOOD, MOUTH, TONGUE = (24, 30, 66), (120, 128, 158), (226, 44, 62), (104, 14, 42), (240, 96, 110)
TWILIGHT, SLEEVE = (92, 60, 170), (34, 40, 74)
PINK, PLATE, BLAZE, MANE = (222, 112, 138), (226, 158, 44), (116, 150, 226), (170, 186, 226)


# ---------------------------------------------------------------- the wolf
def face(s, x, y, k=1, jaw=0, eye=ICE, collar=True, white=0, mane=True, maw=0, bite=None):       # head from the front, (x, y) = between the eyes, about 20k wide; jaw 0..1 opens, maw 0..1 is the wide biting mouth (bite draws what is between the teeth)
    X = lambda q: [(x + a * k, y + b * k) for a, b in q]; T = lambda c: mix(c, W, white); put = s.put
    if mane:
        p = Pen(); o = [(-6, -5), (-11, -2.4), (-8.6, .4), (-12, 4), (-8.8, 5.6), (-10, 10.6), (-5.4, 10), (-3, 14), (0, 12), (3, 14), (5.4, 10), (10, 10.6), (8.8, 5.6), (12, 4), (8.6, .4), (11, -2.4), (6, -5)]
        p.poly(X(o), T(DARK)); p.poly(X([(a * .84 - .5, b * .86 - .5) for a, b in o]), T(MANE)); p.poly(X([(a * .74 - 1.2, b * .74 - .6) for a, b in o[:9]] + [(0, -4)]), T(WHITE)); put(p)
    if collar: p = Pen(); d = jaw * 2; [p.poly(X([(sd * 8, 8.4), (sd * 1, 10.6 + d), (sd * 1.4, 14 + d), (sd * 7.4, 12.2)]), T(dim(GOLD, .35) if sd > 0 else PLATE)) or p.poly(X([(sd * 8, 8.4), (sd * 1, 10.6 + d), (sd * 1.1, 12 + d), (sd * 7.8, 10)]), T(GOLD)) for sd in (-1, 1)]; put(p)
    p = Pen()
    for sd in (-1, 1): p.poly(X([(sd * 8, -1), (sd * 8.6, -11.4), (sd * 1.6, -5)]), T(WHITE if sd < 0 else FUR)); p.poly(X([(sd * 6.8, -4), (sd * 7.4, -8.6), (sd * 3.8, -5)]), T(PINK))
    p.poly(X([(-7.6, -4), (-3, -6.4), (0, -5.2), (3, -6.4), (7.6, -4), (9.2, 2.4), (6, 4), (5.4, 7), (-5.4, 7), (-6, 4), (-9.2, 2.4)]), T(WHITE)); p.poly(X([(1.4, -5.8), (3, -6.4), (7.6, -4), (9.2, 2.4), (6, 4), (5.4, 7), (1.4, 7)]), T(FUR)); p.poly(X([(6.4, -2), (9.2, 2.4), (6, 4), (5.4, 7), (4, 7)]), T(SHADE)); put(p)
    j = 6.4 * jaw; p = Pen()
    if jaw > .08:
        p.poly(X([(-4.4, 6), (4.4, 6), (3.6, 9 + j), (0, 10.6 + j), (-3.6, 9 + j)]), T(FUR)); p.poly(X([(-3.4, 6), (3.4, 6), (2.7, 7.6 + j), (0, 8.8 + j), (-2.7, 7.6 + j)]), T(MOUTH)); p.oval(x, y + (7 + j * .86) * k, 1.8 * k, T(TONGUE), 1.7 * k * min(1, jaw * 1.6)); put(p); p = Pen()
        for sd in (-1, 1): p.poly(X([(sd * 1.4, 7.6 + j), (sd * 3, 7.6 + j), (sd * 2.4, 4.8 + j)]), W)
        s.im.alpha_composite(shrink(p.im, False)); p = Pen()
        for sd in (-1, 1): p.poly(X([(sd * 1.5, 6.6), (sd * 3.7, 6), (sd * 2.8, 10.4)]), W)
        put(p); p = Pen()
    if maw:
        m = 5 * maw; p.poly(X([(-7, 3), (7, 3), (5.8, 10 + m), (3, 12.6 + m), (-3, 12.6 + m), (-5.8, 10 + m)]), T(WHITE)); p.poly(X([(2, 3), (7, 3), (5.8, 10 + m), (3, 12.6 + m), (2, 12.6 + m)]), T(SHADE)); p.poly(X([(-5.7, 4), (5.7, 4), (4.6, 9 + m), (2.2, 10.8 + m), (-2.2, 10.8 + m), (-4.6, 9 + m)]), T(MOUTH)); p.oval(x, y + (9.2 + m) * k, 2 * k, T(TONGUE), 1.5 * k); put(p)
        if bite: bite()
        p = Pen(); [p.poly(X([(sd * 1.7, 10.2 + m), (sd * 4.5, 9.4 + m), (sd * 3.5, 5 + m)]), W) for sd in (-1, 1)]; s.im.alpha_composite(shrink(p.im, False)); p = Pen(); [p.poly(X([(sd * 2.4, 5), (sd * 5.6, 4), (sd * 4.3, 10.6)]), W) for sd in (-1, 1)]; s.im.alpha_composite(shrink(p.im, False)); p = Pen()
    p.poly(X([(-2.2, 0), (2.2, 0), (3.9, 5), (2.8, 7.6), (0, 8.2), (-2.8, 7.6), (-3.9, 5)]), T(WHITE)); p.poly(X([(.8, 0), (2.2, 0), (3.9, 5), (2.8, 7.6), (.8, 8)]), T(FUR)); p.poly(X([(-1.5, -4.6), (1.5, -4.6), (1.2, 4), (-1.2, 4)]), T((116, 150, 226))); p.poly(X([(-2, 3.8), (2, 3.8), (1.1, 6.4), (-1.1, 6.4)]), T(NAVY)); p.oval(x - .7 * k, y + 4.5 * k, .5 * k, T(SHADE))
    for sd in (-1, 1): p.poly(X([(sd * 7.4, -3.4), (sd * 1.3, -.2), (sd * 1.6, 1.4), (sd * 7, -1)]), T(NAVY)); p.poly(X([(sd * 6.8, -1.6), (sd * 2, .7), (sd * 2.8, 2.4), (sd * 6, 1.4)]), eye)
    s.im.alpha_composite(shrink(p.im, False))
    for sd in (-1, 1): X0, Y0 = round(x + (sd * 3.6 - .5) * k), round(y + .7 * k); s.im.putpixel((max(0, min(31, X0)), max(0, min(31, Y0))), W + (255,))


def side(s, x, y, k=1, jaw=.5, up=0, eye=ICE, collar=True, neck=True, white=0, bite=None):      # head in profile looking right, (x, y) = the eye; up turns the muzzle to the sky (radians); bite draws what is between the jaws
    c, n = cos(up), sin(up); X = lambda q: [(x + (a * c + b * n) * k, y + (b * c - a * n) * k) for a, b in q]; T = lambda v: mix(v, W, white); at = lambda a, b: X([(a, b)])[0]
    c2, n2 = cos(up * .5), sin(up * .5); N = lambda q: [(x + (a * c2 + b * n2) * k, y + (b * c2 - a * n2) * k) for a, b in q]; p = Pen()      # the neck follows the head only half way
    if neck: p.poly(N([(-1, -4), (-8, -3.4), (-6.8, -.6), (-11.6, 1), (-8.6, 3.2), (-12.6, 6.6), (-8.6, 7.4), (-10, 12), (-4, 10), (-1, 12.4), (1, 6)]), T(DARK)); p.poly(N([(-1, -3.4), (-6.4, -2.6), (-5.6, 0), (-9.4, 1.8), (-6.6, 3.6), (-9.6, 6.4), (-6, 7), (-6.6, 10), (-2, 8), (1, 5)]), T(MANE)); p.poly(N([(-1, -3), (-4.6, -1.6), (-3.8, .6), (-6.6, 2.6), (-4, 4), (-5.6, 6.6), (0, 5)]), T(WHITE)); s.put(p); p = Pen()
    J = 5.6 * jaw; low = [(-2, 3), (8.8 - J * .4, 3.6 + J), (8.4 - J * .45, 6 + J), (4, 6.6 + J * .75), (-2, 6.4)]; p.poly(X(low), T(FUR)); p.poly(X([(0, 2.4), (9.4, 2.4), (8.4 - J * .4, 3.8 + J), (1, 4.4)]), T(MOUTH)); p.poly(X([(2, 3.4), (7 - J * .34, 2.8 + J * .8), (6.6 - J * .34, 4 + J * .9), (2, 4.6)]), T(TONGUE))
    if jaw > .2: [p.poly(X([(a - 1 - J * .4, 4.4 + J * b), (a + 1 - J * .4, 4.6 + J * b), (a - J * .36, 1.4 + J * b)]), W) for a, b in ((7.8, 1), (4.6, .6))]
    s.put(p)
    if bite: bite()
    p = Pen()
    if jaw > .2: [p.poly(X([(a - 1.1, 2.4), (a + 1.1, 2.4), (a + .1, q)]), W) for a, q in ((8.4, 6), (5, 4.6))]
    p.poly(X([(-4.6, -2), (-4.4, -9.4), (.4, -3.6)]), T(SHADE)); p.poly(X([(-5, 3.4), (-4.4, -2.6), (-1, -4.4), (3, -2.6), (4.4, -.8), (10.4, -.2), (10.8, 2), (9.4, 3.4), (3, 3.6), (.6, 5.6), (-3, 5.2)]), T(FUR)); p.poly(X([(-4.4, -2), (-1, -4.4), (3, -2.6), (4.4, -.8), (10.4, -.2), (10.6, .9), (4, 1), (-1, -.6), (-4.2, 1)]), T(WHITE)); p.poly(X([(-3.6, -2.4), (-3.8, -7), (-.8, -3.4)]), T(PINK))
    p.poly(X([(9, -1.2), (11.2, -.9), (11.4, 1.2), (9.6, 1.2)]), NAVY); p.poly(X([(-2.6, -1.8), (3, .1), (2.4, .9), (-2, -.4)]), T(NAVY)); p.poly(X([(-2.4, -.4), (2.8, .8), (1.6, 2.4), (-1.6, 1.7)]), eye); s.put(p); q = at(.2, .6); s.im.putpixel((max(0, min(31, int(q[0]))), max(0, min(31, int(q[1])))), W + (255,))
    if collar: p = Pen(); p.line(N([(-7.4, 3), (-5, 7.4), (-1, 9.4)]), dim(GOLD, .35), 2.6 * k); p.line(N([(-7.6, 2.6), (-5.2, 7), (-1.6, 8.8)]), GOLD, 1.5 * k); s.put(p)


SOLE = [".C..C...C..C.", ".C..C...C..C.", ".LL.LL.HH.HH.", "LLLLLLHHHHHHD", "LBBLBBLBBHBBD", "LBBLBBLBBHBBD", "LLLLLLLHHHHHD", "LLLLBBBBBHHHD", "LLLBBBBBBBHHD", "LLLBBBBBBBHHD", ".LLLBBLBBHHD.", "..LLLLHHHHD.."]
BACK = ["...LLLLHHH...", "..LLLLLLHHHH.", ".LLLLLLLLHHHD", "LLLLLLLLLHHHD", "LLLDLLLDHHDHD", "LLLDLLLDHHDHD", "LLHDLLHDHHDHD", ".LL.LLH.HH.DD", ".CC.CCC.CC.Cc", ".CC..CC.CC..c", "..C..C..C...c"]
PADS = [".C.C.C..", ".C.C.C.C", "LL.HH.HD", "LLLHHHHD", "LBBHBBHD", "LLLBBLHD", ".LBBBBHD", ".LLBBHD."]
CLAWS = ["..LLHH..", ".LLLHHD.", "LLLHHHHD", "LLDHDHHD", "LL.HH.HD", "C..C..C.", "C..C..C."]
FIST = ["..LLHH..", ".LLHHHH.", "LLHHHHHD", "DDDDHHHD", "LLHHHHDD", "DDDDHHD.", ".LHHHD.."]
STUMBLER = ["K.....K..", "KK...KK..", ".GGGGGg..", "GGGGGGGg.", "GYYGYYGg.", "GGGGGGgg.", ".GKKKGg..", "...GGgg.G", "GGGGGGgG.", "...GGgg..", "..GG..gg."]
SMALLFACE = ["L.........H", "LL.......HH", "LPL.LBH.HPH", "LPLLLBHHHPD", "LLLLLBHHHHD", ".NNNLBHNNN.", "LLEENBNEEHD", "MLWELBHWEDm", "MLLLNNNHHDm", ".LWLNNNHWD.", ".LWRRRRRWD.", "..WRTTTRW..", "..LWTTTWD..", "...LLHHD..."]
MAWFACE = ["L...........H", "LL.........HH", "LPL..LBH..HPH", "LPPLLLBHHHPPD", "LLLLLLBHHHHHD", ".NNLLLBHHHNN.", "LLNNLLBHHNNHD", "LEEENLBHNEEED", "MLWEELBHEEWDm", "MLLLLNNNHHHDm", "MLRLLNNNHHRDm", ".LRRLLNHHRRD.", ".LRRRRRRRRRD.", ".LRRRRRRRRRD.", ".LRRRRRRRRRD.", ".LRRRRRRRRRD.", ".LRRRRRRRRRD.", ".LLRRTTTRRHD.", "..LLRTTTRHD..", "...LLLHHHD..."]
MAWFANG = ["WWW.....WWH", "WWW.....WWH", ".WW.....WH.", ".WW.....WH.", "...........", "...........", ".WW.....WH.", ".WWW...WWH.", "..WW...WW.."]
WOLF = {"L": WHITE, "H": FUR, "D": SHADE, "M": (150, 168, 216), "m": (104, 124, 188), "B": BLAZE, "N": NAVY, "E": ICE, "W": W, "P": PINK, "R": MOUTH, "T": TONGUE, "C": W}
FLAKE = {7: ["...W...", "W..W..W", ".W.W.W.", "..WWW..", ".W.W.W.", "W..W..W", "...W..."], 5: ["W.W.W", ".WWW.", "WWWWW", ".WWW.", "W.W.W"]}
def leg(s, x0, y0, w0, x1, y1, w1): p = Pen(); q = lambda k: ((x0 + w0 * k, y0), (x1 + w1 * k, y1)); L, M, H, R = q(-1), q(-.3), q(.35), q(1); p.poly([L[0], R[0], R[1], L[1]], FUR); p.poly([L[0], M[0], M[1], L[1]], WHITE); p.poly([H[0], R[0], R[1], H[1]], SHADE); s.put(p)
def paw(s, rows, x, y): px(s.im, rows, x, y, {"L": WHITE, "H": FUR, "D": SHADE, "B": (74, 108, 214), "C": (214, 226, 246), "c": (150, 166, 206)})
def snow(s, x, y, n=7, c=W): px(s.im, FLAKE[n], x, y, {"W": c})


# ---------------------------------------------------------------- Gleipnir, light and weather
def path(q, n):                                          # n points at equal steps along a line of points, with their direction
    L = [0]
    for a, b in zip(q, q[1:]): L.append(L[-1] + hypot(b[0] - a[0], b[1] - a[1]))
    o = []
    for i in range(n):
        v = L[-1] * i / max(1, n - 1); j = max(k for k in range(len(q) - 1) if L[k] <= v + 1e-6); u = (v - L[j]) / (L[j + 1] - L[j] or 1); a, b = q[j], q[j + 1]; o.append((a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, b[0] - a[0], b[1] - a[1]))
    return o
def curve(a, b, c, n=12): return [((1 - t) ** 2 * a[0] + 2 * t * (1 - t) * b[0] + t * t * c[0], (1 - t) ** 2 * a[1] + 2 * t * (1 - t) * b[1] + t * t * c[1]) for t in [i / n for i in range(n + 1)]]
def link(p, x, y, dx, dy, k=1, flat=True, c=GOLD):       # one link: open ring, or seen on its edge (iron-dark)
    L = hypot(dx, dy) or 1; u, v = dx / L * k, dy / L * k
    if flat: p.line([(x - u * 1.5, y - v * 1.5), (x + u * 1.5, y + v * 1.5)], dim(c, .35), 3.2 * k); p.line([(x - u * 1.5 - .3 * k, y - v * 1.5 - .4 * k), (x + u * 1.5 - .3 * k, y + v * 1.5 - .4 * k)], lit(c, .25), 2.3 * k); p.line([(x - u, y - v), (x + u, y + v)], (70, 40, 30), 1.05 * k)
    else: p.line([(x - u * 1.6, y - v * 1.6), (x + u * 1.6, y + v * 1.6)], dim(c, .3), 1.5 * k)
def chain(s, q, n, k=1, c=GOLD, skip=()):
    o = path(q, n); p = Pen(); [link(p, *v, k, False, c) for i, v in enumerate(o) if i % 2 and i not in skip]; [link(p, *v, k, True, c) for i, v in enumerate(o) if i % 2 == 0 and i not in skip]; s.put(p); return o
def flyer(s, x, y, a, k=1, c=GOLD): p = Pen(); link(p, x, y, sin(a), cos(a), k, True, c); s.put(p)
def flake(p, x, y, r, c=W, a=0, w=.9, arms=True):       # six-armed snow crystal
    for i in range(6):
        t = a + i * pi / 3; d = (sin(t), -cos(t)); p.line([(x, y), (x + d[0] * r, y + d[1] * r)], c, w)
        if arms: [p.line([(x + d[0] * r * .66, y + d[1] * r * .66), (x + d[0] * r * .66 + sin(t + g) * r * .3, y + d[1] * r * .66 - cos(t + g) * r * .3)], c, w * .8) for g in (-.9, .9)]
def snowx(s, x, y, c=W): [s.im.putpixel((x + a, y + b), (c if a or b else mix(c, SKY, .4)) + (255,)) for a, b in ((0, 0), (1, 1), (-1, 1), (1, -1), (-1, -1))]
def crystal(s, x, y, r): p = Pen(); flake(p, x, y, r, (70, 160, 236), 0, 1.5, r > 3); s.put(p); p = Pen(); flake(p, x - .2, y - .2, r * .8, (150, 226, 255), 0, .8, False); p.oval(x, y, .9, W); s.im.alpha_composite(shrink(p.im, False))
def sickle(s, x, y):                                     # Brokenbond's blade: gold socket, dark blue back, ice edge, hooked like a fang
    p = Pen(); p.poly([(x + 1.6, y - 1.4), (x + 2, y + 2.6), (x, y + 6), (x - 4.6, y + 8.4), (x - 2.6, y + 4.6), (x - 2.2, y - 1)], (36, 96, 186)); p.poly([(x + .2, y - 1), (x + .2, y + 3), (x - 1.4, y + 5.8), (x - 4.6, y + 8.4), (x - 2.6, y + 4.6), (x - 2.2, y - 1)], ICE); p.poly([(x - 1.2, y), (x - 1.4, y + 4), (x - 4.6, y + 8.4), (x - 2.6, y + 4.6), (x - 2.2, y)], W); p.rect(x - 2, y - 2.4, x + 2, y - .6, GOLD); s.put(p)
def lash(s, q, n):                                       # the whip: light open links and dark solid ones, placed on whole pixels so they can be counted
    o = [(x - 1.5 * (i % 2 == 0) - i % 2, y - 1.5 * (i % 2 == 0) - i % 2, i % 2) for i, (x, y, *_) in enumerate(path(q, n))]
    for edge in (True, False):
        for d in (1, 0): [px(s.im, ["AA", "AB"] if d else ["LGG", "GKG", "GGA"], x, y, {"A": (196, 122, 32), "B": (140, 80, 26), "L": lit(GOLD, .7), "G": GOLD, "K": (54, 28, 24)} if d == 0 else {"A": (196, 122, 32), "B": (140, 80, 26)}, edge) for x, y, k in o if k == d]
def fullmoon(s, x, y, r, c=(210, 230, 255)): p = Pen(); moon(p, x, y, r, c, 0); p.oval(x + r * .16, y - r * .5, r * .13, dim(c, .16)); p.oval(x - r * .46, y + r * .4, r * .17, dim(c, .16)); s.put(p)
def thunder(s, q, w=2, c=ICE): p = Pen(); p.line(q, DEEP, w); p.line(q, c, w * .72); p.line(q, W, w * .34); s.put(p)
def fork(s, x, y, h, w=3.4):                             # the solid zigzag bolt of the old icons, now with a lit side
    p = Pen(); q = [(x + .6 * w, y), (x - .5 * w, y + h * .5), (x + .1 * w, y + h * .5), (x - .5 * w, y + h), (x + .8 * w, y + h * .38), (x + .15 * w, y + h * .38), (x + w * .9, y)]; p.poly(q, ICE); p.poly([q[0], q[1], q[2], q[5]], W); s.put(p)
def spikes(s, q): [(lambda p: (shard(p, *v), s.put(p)))(Pen()) for v in q]
def finish(s):                                           # family frame: the old gold rim with its cyan line, on the kit's frame shapes
    for x, y in ((5, 6), (26, 13), (6, 23), (22, 26)):                        # the old icons' few gold specks, only where the sky is empty
        if sum(s.im.getpixel((x, y))[:3]) in range(45, 170) and s.im.getpixel((x, y))[2] > s.im.getpixel((x, y))[0] * 1.3: s.im.putpixel((x, y), GOLD + (255,))
    b = s.done(); d = ImageDraw.Draw(b)
    if s.kind == "Extra":                                # closed, even and strong like the shipped one: gold, cyan line, four corner lights
        d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=(255, 188, 44)); d.rectangle((2, 2, 29, 29), outline=(96, 220, 226))
        for a in (1, 30): [d.point(q, fill=(255, 246, 196)) for b in (1, 30) for q in ((a, b), (a, b + (1 if b < 9 else -1)), (a + (1 if a < 9 else -1), b))]
    return b


# ---------------------------------------------------------------- the follower himself
def bust(s, x, y, up=0, jaw=0, eye=ICE, k=.72, tilt=0, white=0):       # wolf-man from the front, y = shoulder line; up 0 = arms at his sides, 1 = flung high
    p = Pen(); T = lambda c: mix(c, W, white); wide = .8 * up
    p.poly([(x - 6.6, y), (x + 6.6, y), (x + 4.6, y + 9), (x + 4.4, 33), (x - 4.4, 33), (x - 4.6, y + 9)], T(FUR)); p.poly([(x + 2.4, y), (x + 6.6, y), (x + 4.6, y + 9), (x + 4.4, 33), (x + 1.8, 33)], T(SHADE)); p.line([(x, y + 3), (x, y + 9)], T(SHADE), .8); p.line([(x - 4.4, y + 5), (x + 4, y + 5)], T(SHADE), .7); p.rect(x - 4.6, y + 9, x + 4.6, y + 10.4, GOLD); p.rect(x - 4.4, y + 10.4, x + 4.4, 33, (64, 104, 170)); p.rect(x - 1, y + 8.8, x + 1, y + 11, ICE); s.put(p)
    if up > .3: face(s, x + tilt, y - 5.4, k - .06 * up, jaw, eye, True, white)
    for sd in (-1, 1):
        S = (x + sd * (6.6 + wide), y + 1.4); a = .5 + 1.5 * up; b = -.7 + 3.8 * up; E = (S[0] + sd * sin(a) * 3.6, S[1] + cos(a) * 3.6); H = (E[0] + sd * sin(b) * 6, E[1] + cos(b) * 6); d = (H[0] - E[0], H[1] - E[1]); L = hypot(*d); d = (d[0] / L, d[1] / L)
        p = Pen(); p.limb([S, E, H], SLEEVE, 3); p.line([(E[0] + d[0] * 2.2, E[1] + d[1] * 2.2), (E[0] + d[0] * 3, E[1] + d[1] * 3)], GOLD if sd < 0 else PLATE, 3); s.put(p)
        p = Pen(); [p.poly([(H[0] + d[1] * w - d[1] * .6, H[1] - d[0] * w + d[0] * .6), (H[0] + d[1] * w + d[1] * .6, H[1] - d[0] * w - d[0] * .6), (H[0] + d[0] * 3.6 + d[1] * w * 1.4, H[1] + d[1] * 3.6 - d[0] * w * 1.4)], (214, 230, 255)) for w in (-1.3, 1.3)]; p.rect(H[0] - 1.6, H[1] - 1.5, H[0] + 1.6, H[1] + 1.5, T(WHITE if sd < 0 else FUR), .5); p.rect(H[0] - 1.6, H[1] + .6, H[0] + 1.6, H[1] + 1.5, T(SHADE)); s.put(p)
        X = x + sd * (6 + wide); p = Pen(); p.poly([(X - sd * 2.6, y - .4), (X + sd * 1.4, y - 1.6), (X + sd * 3, y + 1.6), (X + sd * 1.6, y + 3.4), (X - sd * 2, y + 2.6)], dim(GOLD, .4)); p.poly([(X - sd * 2.6, y - .4), (X + sd * 1.4, y - 1.6), (X + sd * 3, y + 1.6), (X - sd * 2.3, y + 1)], PLATE); s.put(p)
    if up <= .3: face(s, x + tilt, y - 5.4, k, jaw, eye, True, white)


# ---------------------------------------------------------------- the four extras (still)
def chain_lash(f):                                       # arm up, he whips the chain across the picture; Brokenbond's ice blade on its end bites a stumbling foe
    s = Scene("Extra", GOLD, sky=SKY); q = curve((11.4, 10), (15.4, 17.4), (18, 10.4), 6) + curve((18, 10.4), (19.6, 3.4), (25.4, 6), 6)[1:]
    p = Pen(); p.line([(a + .6, b + 3) for a, b in q[2:]], DEEP, 3); p.line([(a + .4, b + 2.6) for a, b in q[4:]], (54, 146, 232), 1.4); s.im.alpha_composite(shrink(p.im, False)); s.bake()
    px(s.im, STUMBLER, 19, 18, {"G": (204, 92, 82), "g": (128, 48, 66), "K": (238, 222, 196), "Y": (255, 224, 96)})
    p = Pen(); p.limb([(5.6, 19), (7.4, 11.4)], SLEEVE, 3.6); p.line([(5.4, 13), (8.4, 13.8)], GOLD, 1.7); s.put(p); side(s, 8.6, 20.8, .72, .6, .1); lash(s, q, 10)
    px(s.im, FIST, 4, 4, WOLF); sickle(s, 25.4, 9.4); p = Pen(); burst(p, 21, 17.6, 2.7, (150, 220, 255), 4); s.put(p); return finish(s)


def rending_pounce(f):                                   # he comes down out of the moon, pads up on one side, the other paw has just torn three cuts through the dark
    s = Scene("Extra", GOLD, sky=SKY); fullmoon(s, 15.5, 12.6, 11, (112, 208, 236)); s.bake()
    p = Pen(); p.limb([(9.6, 23), (12.4, 27.6)], SLEEVE, 3.2); p.limb([(7, 22.6), (4.8, 26.4)], SLEEVE, 3.2); s.put(p)
    p = Pen(); p.poly([(10, 16), (20.4, 16), (17.6, 20.4), (11.4, 25.4), (5.6, 23.6)], FUR); p.poly([(20.4, 16), (17.6, 20.4), (11.4, 25.4), (9.6, 24.8), (16, 18)], SHADE); p.line([(7, 21.6), (12, 24.4)], GOLD, 1.5); s.put(p)
    p = Pen(); p.limb([(11, 18), (7, 20.4), (6.8, 17)], SLEEVE, 3.2); p.line([(5.2, 18.6), (8.4, 18.6)], GOLD, 1.3); s.put(p); px(s.im, PADS, 3, 10, WOLF)
    p = Pen(); p.limb([(18.6, 17), (21.6, 15.4), (23.6, 13)], SLEEVE, 3.4); p.line([(20.8, 14.2), (22.6, 16)], GOLD, 1.3); s.put(p); px(s.im, CLAWS, 20, 10, WOLF)
    p = Pen(); [p.poly([(15.5 + sd * 1, 17), (15.5 + sd * 6, 15), (15.5 + sd * 6.6, 17.6), (15.5 + sd * 1.6, 19.6)], c) for sd, c in ((-1, GOLD), (1, PLATE))]; s.put(p); px(s.im, SMALLFACE, 10, 4, WOLF)
    for i in range(3): p = Pen(); a = 13.4 + i * 4.6; h = 7 - i * .5; p.line([(a, 28), (a + h, 28 - h)], (128, 10, 40), 2); p.line([(a + .6, 27.4), (a + h - .6, 28.6 - h)], (255, 120, 120), 1); s.im.alpha_composite(shrink(p.im, False))
    [s.im.putpixel(v, BLOOD + (255,)) for v in ((24, 18), (17, 21), (18, 28))]
    return finish(s)


def frost_howl(f):                                       # head thrown back; one whole ring of frost runs behind him and in front of him, two arcs leave his mouth
    s = Scene("Extra", GOLD, sky=SKY); c = (15.5, 19.4, 11, 6.8)
    hoop = lambda h: (lambda p: (ring(p, *c, (30, 104, 206), 2.8, h), ring(p, *c, (100, 200, 244) if h == "back" else (196, 246, 255), 1.2, h), s.put(p)))(Pen()); hoop("back")
    for r, k in ((8.6, 0), (5.2, .5)): a = [(19 + sin(v) * r, 9.6 + cos(v) * r) for v in [1.55 + 1.3 * j / 10 for j in range(11)]]; p = Pen(); p.line(a, (30, 104, 206), 2.7); p.line([(x - .3, y + .3) for x, y in a], mix(ICE, W, k), 1.2); s.im.alpha_composite(shrink(p.im, False))
    side(s, 11.8, 14.8, .82, 1, .72); hoop("front")
    crystal(s, 7, 6.6, 3.4); crystal(s, 15.4, 5.6, 2.2); return finish(s)


def storm_fang(f):                                       # his fangs clamp one thick bolt; it runs out of both sides of his mouth into three marks
    s = Scene("Extra", GOLD, sky=SKY); p = Pen(); p.oval(15.5, 13, 11.4, (28, 96, 160)); p.oval(15.5, 13, 9.6, (48, 146, 196)); s.im.alpha_composite(shrink(p.im, False)); s.bake(); fork(s, 4.6, 5, 8.4, 2.4); fork(s, 25, 5, 8.4, 2.4)
    p = Pen(); [p.poly([(15.5 + sd * 4, 11), (15.5 + sd * 8.6, 13), (15.5 + sd * 7.4, 15.4), (15.5 + sd * 9.4, 18.6), (15.5 + sd * 5, 21)], c) for sd, c in ((-1, MANE), (1, SHADE))]; s.put(p); px(s.im, MAWFACE, 9, 6, WOLF)
    for q in ([(22, 21.2), (25.6, 25)], [(5.4, 22.6), (8.6, 20), (12, 22), (15.5, 20), (19, 22), (22, 20.2), (25.8, 16.6)]): p = Pen(); p.line(q, (40, 176, 240), 3); p.line(q, W, 1.2); s.put(p)
    t = Image.new("RGBA", (32, 32)); px(t, MAWFANG, 10, 16, WOLF); q = t.load(); [q.__setitem__((x, y), (70, 8, 34, 255)) for x in range(32) for y in range(32) if q[x, y] == K + (255,)]; s.im.alpha_composite(t)
    for x, y in ((5.6, 22.6), (26, 16), (25.8, 25.6)): p = Pen(); burst(p, x, y, 3.2, ICE, 4); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- the two uniques (16 frames)
def chain_breakers_rage(f):                              # bound and straining, his eyes light up, the chain bursts, he roars; the links circle and close on him again
    s = Scene("Unique", ICE, f, sky=SKY); go = pop(span(f, 6, 9)); back = ease(span(f, 12, 15.6)); up = go * (1 - back); hold = 1 - go if f < 12 else 0; shake = (.6 if f % 2 else -.6) if 2 <= f <= 5 or 8 <= f <= 12 else 0
    if up > .1: p = Pen(); [p.oval(15.5, 14, q * min(1, up * 1.1), c) for q, c in ((12.6, (22, 62, 140)), (10.6, (34, 100, 190)))]; [p.poly([(15.5 + sin(a) * 9, 14 - cos(a) * 9), (15.5 + sin(a + .12 + .1 * (f % 2)) * 17 * up, 14 - cos(a + .12) * 17 * up), (15.5 + sin(a + .3) * 9, 14 - cos(a + .3) * 9)], (34, 100, 190)) for a in [i * pi / 5 for i in range(10)]]; s.im.alpha_composite(shrink(p.im, False)); s.bake()
    o = [(15.5 + 11 * cos(tau * (i / 4 + f / 32) + .5), 25 + 2 * sin(tau * (i / 4 + f / 32) + .5), i) for i in range(4)]      # what is left of the chain circles him: four links
    if up > .3 and f > 8: [flyer(s, x, y, pi / 2, .9) for x, y, i in o if y < 25]
    bust(s, 15.5 + shake, 18.8 + up * .6, up, up, W if f in (6, 7) else ICE if f >= 3 else (52, 120, 190), .66, 0, .7 if f == 6 else 0)
    if up > .3 and f > 8: [flyer(s, x, y, pi / 2, .9) for x, y, i in o if y >= 25]
    hot = mix(GOLD, W, span(f, 2, 6) * .85)
    if f <= 6: [chain(s, q, 9, .84, hot) for q in ([(3, 18.6), (15.5 + shake, 23), (28, 18.6)], [(3, 27.6), (15.5 + shake, 25.4), (28, 27.6)])]
    if f >= 13: k = (f - 12) / 3.4; [chain(s, [(a, y), (a + (15.5 - a) * k, y + d * k)], 5, .84) for a in (3, 28) for y, d in ((18.6, 4.4), (27.6, -2.2))]
    if 6 <= f <= 8: u = (f - 5) / 3; [flyer(s, 15.5 + sin(a) * 14 * u, 20 - cos(a) * 11 * u, a + f, .95) for a in (-2, -1.1, 1.1, 2)]
    if f == 6: p = Pen(); burst(p, 15.5, 22, 11, GOLD, 10, .2); s.put(p)
    return finish(s)


def wolf_of_final_winter(f):                             # he rises, takes the moon between his teeth and bites it off; a black disc stays and one great snow crystal freezes round it
    s = Scene("Unique", ICE, f, "stars", sky=(24, 60, 140)); rise = ease(span(f, 0, 3)); sink = ease(span(f, 12, 15.6)); drop = ease(span(f, 6, 8)); ice = pop(span(f, 6, 9)) * (1 - ease(span(f, 12, 14.4)))
    mx, my = 20.4 - 2.6 * drop * (1 - sink), 13.6 - 1.6 * drop * (1 - sink); howl = ease(span(f, 8, 9.6)) * (1 - ease(span(f, 11, 12.6)))
    if ice > .05:
        r = 9.6 * ice; p = Pen(); flake(p, mx, my, r, (62, 150, 232), 0, 2.4); s.put(p); p = Pen(); flake(p, mx - .2, my - .2, r - .2, (204, 244, 255), 0, 1); s.im.alpha_composite(shrink(p.im, False))
    def disc():
        p = Pen(); light = 1 if f < 6 else ease(span(f, 12, 14.4)); r = 5.2 - 1 * ice
        if light < .1: p.oval(mx, my, r, (150, 226, 255)); p.oval(mx, my, r - .9, (8, 8, 26)); s.put(p)
        else:
            if f < 6: moon(p, mx, my, r, (222, 236, 255), 0); p.oval(mx + 1.6, my - 1.8, .9, (176, 196, 238)); p.oval(mx - .6, my + 2.4, .8, (176, 196, 238))
            else: p.oval(mx, my, r, (150, 226, 255)); p.oval(mx, my, r - .9, (8, 8, 26)); s.put(p); p = Pen(); moon(p, mx, my, r, (222, 236, 255), max(0, 1.5 * (1 - light)))
            if f == 5: [p.cut(mx - 4.8, my + a, 2.3) for a in (-3, 0, 3)]
            s.put(p)
        if 9 <= f <= 11: [s.im.putpixel((round(mx) + a, round(my) + b), c + (255,)) for a, b, c in ((-3, -1, ICE), (-2, 0, W), (2, -1, ICE), (1, 0, W))]      # the old icon's idea: the wolf looks out of the dark moon
    pose = [(-3, 27, .3), (0, 22, .7), (5, 14, 1.3), (8.2, 10.6, 1.62), (9, 10.4, 1.56), (7.6, 11.6, .06), (7.4, 14, .06), (7.2, 18, .06), (7.2, 20.6, .3), (7.2, 21, .8), (7.2, 21, .9), (7.2, 20.8, .7), (6.6, 21, .3), (4.4, 22.4, .2), (1, 24.6, .2), (-2, 26.4, .2)][f]
    if f not in (3, 4): disc()
    g = lambda i: pop(span(f, 6.6 + i * .4, 8.6 + i * .4)) * (1 - ease(span(f, 12, 14.6)))
    for i, (x, h) in enumerate(((19.4, 3), (22.8, 4.4), (26.2, 3.6))): g(i) > .1 and spikes(s, [(x, 29, x + .5, 29 - h * g(i), 3.4)])
    side(s, *pose[:2], .98 if f < 7 else .84, pose[2], .5 * howl if f > 7 else .06, W if f in (5, 6) else ICE, bite=disc if f in (3, 4) else None)
    if f == 5: p = Pen(); burst(p, 18, 15, 3.4, ICE, 4); s.put(p); chunks(q := Pen(), 4, 4, 19, 17, .35, (222, 236, 255), 1, 7, 3); s.put(q)
    for x, y in ((5, 5), (26, 5)): f % 8 < 6 and snowx(s, x, y + f % 8 // 2)
    return finish(s)


# ---------------------------------------------------------------- the two ultimates (16 frames)
def gleipnir_breaks(f):                                  # four chains hold his collar; he pulls, one link cracks, everything snaps and he lunges out of the picture
    s = Scene("Ultimate", ICE, f, "rays", sky=SKY); go = pop(span(f, 5.4, 8)); back = ease(span(f, 12, 15.4)); u = go * (1 - back); pull = ease(span(f, 0, 4)) * (1 - go); shake = (.7 if f % 2 else -.7) if 2 <= f <= 5 else 0; lunge = 9 <= f <= 12
    p = Pen(); p.oval(15.5, 15, 8 + 4 * u, (40, 128, 190)); p.oval(15.5, 15, 7 + 4 * u, (64, 176, 220)); s.im.alpha_composite(shrink(p.im, False)); s.bake()
    k = .74 + .02 * pull + .06 * u; x, y = 15.5 + shake, 13.6 + 1.6 * pull - .8 * u
    ends = ((4, 4), (27, 4), (4, 27), (27, 27)); hot = mix(GOLD, W, .8 * span(f, 2, 5)); tie = lambda e: (x + (4.6 if e[0] > 15 else -4.6), y + (7.4 if e[1] > 15 else 6))
    if f <= 5: [chain(s, [e, tie(e)], 6, .9, hot) for e in ends[:2]]
    if 8 <= f <= 12:                                     # two real zigzags, one each side
        for sd in (-1, 1): m = sd * (1 if f % 2 else .4); thunder(s, [(15.5 + sd * 11 - m, 4), (15.5 + sd * 8.4 - m, 9), (15.5 + sd * 11.4, 11.4), (15.5 + sd * 8.8 + m, 17), (15.5 + sd * 11.4, 19.6), (15.5 + sd * 9.6, 27)], 2.4)
    if lunge: face(s, 15.5, 9.8 + (f % 2) * .6, 1.02, collar=False, maw=(.5, .9, 1, .7)[f - 9], eye=W if f == 9 else ICE)
    else: face(s, x, y, k, .95 * u, W if f in (5, 6) else ICE, True, .8 if f == 6 else 0)
    if f <= 5: [chain(s, [e, tie(e)], 5, .95, hot) for e in ends[2:]]
    if f == 5: p = Pen(); burst(p, x, y + 9, 5, GOLD, 8, .2); s.put(p)
    if f >= 13: g = span(f, 12, 15.6); [chain(s, [e, (e[0] + (tie(e)[0] - e[0]) * g, e[1] + (tie(e)[1] - e[1]) * g)], 5, .9) for e in ends[2:]]
    if 6 <= f <= 9: v = (f - 6) / 3; [flyer(s, 15.5 + sin(a) * (10.4 + 4.6 * v), 16 - cos(a) * (10 + 5 * v), a + f * 1.1, 1.15 - .35 * v) for a in ((-2.2, -1.25, 1.25, 2.2) if f < 8 else (-2.2, -1.1, 1.1, 2.2))]
    if f == 6: s.e.ellipse((6, 6, 25, 25), outline=(130, 170, 190), width=2)
    b = finish(s)
    if lunge: px(b, CLAWS, *((20, 24), (20, 22), (20, 22), (20, 24))[f - 9], {k: v for k, v in WOLF.items()})      # one paw over the frame: he is out
    return b


REST = ["....L.........", "...LPL........", "...LLLHH......", "..LLLLLHH.....", "..LLLLEHHHHN..", ".MLLLLLHHHHH..", ".MLLLLHHHWR...", "MMGGLLLHHHH...", "MMLGGGLLHG....", ".MLLLGGGGD....", ".LLLLLHHHDD...", ".LLLLHHHHDD...", "LLLLHHHHHDD...", "LLLLHHHDHDD...", "LLLHHHDDHHD...", "LLLHHHD.LHD...", ".LLHHD..LHD...", ".LLLHHD.LHHD.."]
HOWL = ["........N.....", ".......LHH..H.", ".......LHWRHH.", "......LLHRRHW.", "......LLHRTHH.", ".....LLEHRTHD.", ".LL..LLLHRHHD.", ".MPLLLLLHHHD..", "..MLLLLHHHHD..", "..MMLLLHHHD...", ".MMGGLLLHHG...", ".MLLGGGGGGD...", ".LLLLLHHHDD...", "LLLLLHHHHDD...", "LLLLHHHHHDD...", "LLLHHHDDHHD...", "LLLHHHD.LHD...", ".LLHHD..LHD...", ".LLLHHD.LHHD.."]
def ragnarok_howl(f):                                    # he sits before the moon, breathes in, throws his head back: the moon breaks in two and lightning falls beside it
    s = Scene("Ultimate", TWILIGHT, f, "stars", sky=TWILIGHT); howl = 5 <= f <= 12; br = pop(span(f, 5, 8)) * (1 - ease(span(f, 12, 14.6))); mx, my = 15.5, 12.6
    for i, t0 in enumerate((6, 8, 10)):                  # one bolt at a time, left, right, left, always beside the moon
        if t0 <= f <= t0 + 1: sd = -1 if i % 2 == 0 else 1; q = [(15.5 + sd * a, b) for a, b in ((9, 3.6), (11, 7), (10, 9.6), (11.4, 14), (9.6, 18), (11, 20.6), (9.4, 26))]; thunder(s, q, 2.6 if f == t0 else 1.7); f == t0 and s.e.ellipse((15.5 + sd * 10 - 3, 23, 15.5 + sd * 10 + 3, 28), fill=(40, 100, 130))
    m = Pen(); moon(m, mx, my, 9, mix((226, 234, 255), (226, 62, 84), br), 0); mk = mix((176, 186, 226), (156, 34, 70), br); m.oval(11.6, 16.6, 1.6, mk); m.oval(20.4, 8.6, 1.3, mk)
    if br > .06:
        q = [(16.4, 0), (16.4, 4), (14.8, 7.6), (17, 11), (15, 14.6), (16.4, 18), (15.6, 32)]
        for sd in (-1, 1):
            c = Image.new("L", (256, 256)); ImageDraw.Draw(c).polygon([((a + sd) * 8, b * 8) for a, b in q] + ([(0, 256), (0, 0)] if sd < 0 else [(256, 256), (256, 0)]), fill=255); h = Image.composite(m.im, Image.new("RGBA", (256, 256)), c).transform((256, 256), Image.AFFINE, (1, 0, -sd * int(9 * br), 0, 1, -sd * int(5 * br))); s.im.alpha_composite(shrink(h))
    else: s.put(m)
    s.bake(); p = Pen(); p.poly([(3, 25.6), (9, 25), (20, 25.4), (24, 26.4), (28, 27), (28, 29), (3, 29)], (52, 44, 104)); p.line([(4, 25.8), (9, 25.2), (20, 25.6), (23.4, 26.6)], (196, 206, 246), .9); s.put(p)
    lit_ = 6 <= f <= 12; col = WOLF if lit_ else {**{c: mix(v, (22, 18, 58), .72) for c, v in WOLF.items()}, "E": ICE, "G": mix(GOLD, (22, 18, 58), .3), "R": BLOOD, "W": W, "T": TONGUE}
    if howl: col = {**col, "R": (232, 36, 58)}
    w = (0, 1, 1, 0)[f // 2 % 4]; X, Y = 8, 26 - (19 if howl else 18) + (1 if 2 <= f <= 4 else 0)
    p = Pen(); p.poly([(10, 26), (6, 26), (4.4, 22 + w), (5.4, 18.4 + w), (7.4, 21), (10, 23)], col["H"]); p.poly([(10, 26), (6, 26), (4.8, 23.4 + w), (7.4, 23.8), (10, 24.8)], col["D"]); s.put(p); px(s.im, HOWL if howl else REST, X, Y, {"G": GOLD, **col})
    if 6 <= f <= 12:                                     # the blue breath of the old icon: two arcs that climb out of his mouth
        for i in range(2): v = ((f - 6) % 4 + 1) / 4 * .5 + i * .5; r = 2 + 6.4 * v; a = [(18.6 + sin(z) * r, 9.4 + cos(z) * r) for z in [2.1 + 1.5 * j / 10 for j in range(11)]]; p = Pen(); p.line(a, mix(W, ICE, v * .8), 1.3); s.put(p)
    return finish(s)


EXTRA = [("gleipnir_chain_lash", "Chain Lash", "He whips the broken chain Gleipnir over his head; what it hits is slowed.", chain_lash),
         ("gleipnir_rending_pounce", "Rending Pounce", "He leaps on the foe and his claws tear it; it keeps bleeding.", rending_pounce),
         ("gleipnir_frost_howl", "Frost Howl", "A howl of killing cold: a ring numbs and shoves everyone round him.", frost_howl),
         ("gleipnir_storm_fang", "Storm Fang", "His jaws close on lightning; the bite jumps to three foes.", storm_fang)]
UNIQUE = [("gleipnir_chain_breakers_rage", "Chain-Breaker's Rage", "Wakes eight passives and seven moves. Bound, he strains, bursts the chain and roars.", chain_breakers_rage),
          ("gleipnir_wolf_of_final_winter", "Wolf of the Final Winter", "Wakes five passives and five moves. He swallows the moon and the world freezes over.", wolf_of_final_winter)]
ULT = [("gleipnir_gleipnir_breaks", "Gleipnir Breaks", "Wakes two passives and three moves. The chain that held him snaps and the wolf is free.", gleipnir_breaks),
       ("gleipnir_ragnarok_howl", "Ragnarok Howl", "Wakes two passives and three moves. The howl that ends the world: the moon breaks, lightning falls.", ragnarok_howl)]
ALL = [(a, b, k, c, d) for k, q in (("Extra", EXTRA), ("Unique", UNIQUE), ("Ultimate", ULT)) for a, b, c, d in q]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; only = sys.argv[2] if len(sys.argv) > 2 else ""
    items = [(sid, name, kind, line, save(out, sid, kind, fn)) for sid, name, kind, line, fn in ALL if only in sid]
    if not only: sheet(items, os.path.join(out, "sheet"), "Fenrir icons (scripted pixel art, preview only)", steps=(1, 5, 8, 11))
