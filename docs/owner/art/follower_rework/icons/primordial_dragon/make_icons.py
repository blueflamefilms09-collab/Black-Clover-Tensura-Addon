"""Primordial Dragon: eight skill icons on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
# the colours of the model (primordial_dragon/DESIGN.md); the hide is one step lighter, or its plates would close to one blot at 32 pixels
HIDE, HIDE_L, HIDE_D = (56, 44, 92), (108, 90, 156), (32, 24, 58)
G, G_L, G_D = (252, 194, 68), (255, 236, 160), (172, 104, 28)
PINK, CYAN, PEARL = (232, 146, 216), (127, 224, 234), (244, 232, 250)
FIRE, HOT, HEART, MAW, IVORY = (240, 106, 18), (255, 176, 40), (255, 251, 226), (122, 20, 44), (240, 230, 206)
RIM, NIGHT = (166, 118, 236), ((92, 54, 122), (24, 14, 44))
DUSK = ((224, 120, 88), (66, 26, 78))
C = {"H": HIDE, "L": HIDE_L, "D": HIDE_D, "G": G, "Y": G_L, "g": G_D, "p": PINK, "c": CYAN, "E": HOT, "W": HEART, "O": FIRE, "R": MAW, "T": IVORY, "t": dim(IVORY, .3), "F": FIRE, "K": K}


def scene(kind, f=0, sky=NIGHT, at=(15.5, 14), floor=None):           # a warm dusk behind the black hide, a violet night behind gold and fire
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(sky[0], sky[1], hypot(x - at[0], y - at[1]) // 2 * 2 / 18) + (255,)
    if floor: d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=dim(floor, .4)); d.line((3, 27, 28, 27), fill=floor)
    return s
def finish(s):                                                         # mother-of-pearl: pink and cyan run through the violet rim, gold in the corners
    b = s.done(); d = ImageDraw.Draw(b)
    if s.kind == "Extra":
        for i in range(6, 26): c = (PINK, RIM, CYAN, RIM)[i // 3 % 4]; d.point((i, 1), fill=lit(c, .35)); d.point((1, i), fill=c); d.point((31 - i, 30), fill=dim(c, .25)); d.point((30, 31 - i), fill=dim(c, .25))
    if s.kind != "Ultimate":
        for sx in (0, 1):
            for sy in (0, 1):
                for x, y, c in ((1, 1, G_L), (2, 1, G), (3, 1, G), (4, 1, G), (1, 2, G), (1, 3, G), (1, 4, G), (2, 2, G_D)): d.point((31 - x if sx else x, 31 - y if sy else y), fill=c)
    return b
def flat(s, p): s.im.alpha_composite(shrink(p.im, False))
def frame_of(x, y, a, k=1): c, n = cos(a), sin(a); return lambda q: [(x + (u * c + v * n) * k, y + (v * c - u * n) * k) for u, v in q]


# ---------------------------------------------------------------- the dragon
FACE = ["..LLHHGY", ".LLHHHGY", "LYGHHHGY", "pLDGGHGY", "cLDDDGGY", ".LEWDDGY", "pLHEWDGY", "cLHHDHGG", ".LHHHHHG", "..LHOHHH", "..LHOHHH", "..LHHHHH", "..TTHTTT", "..HTRRTR", "..HRFFEE", "..HREEWW", "..HRFEWW", "..HTRFFE", "..GTTRRR", "...GHHHH", ".....GGG"]
def mirror(rows): return [r + r[::-1].translate(str.maketrans("LYcT", "HGpt")) for r in rows]
FACE = mirror(FACE)
CLOSED = FACE[:12] + mirror(["..TtHHHH", "..HTHTHH", "...HHHHH", "....GHHH", ".....GGG"])
MINI = ["Y....YG....Y", "YG.Y.YG.G.GG", ".GG.GYG.GGG.", "..GGHYGHGg..", "..LHHYGHHD..", "..LEWYGWED..", "..LHHGGHHD..", "...LOHHOD...", "...THHHHT...", "....THHT...."]
def horns(s, x, y, up=1):                                              # their crown from the front: two great swept horns with prongs (one broken and glowing), three spikes; (x, y) = middle of the brow
    p = Pen()
    for sd in (-1, 1):
        X = lambda q: [(x + sd * a, y + b * up) for a, b in q]; c = G if sd < 0 else mix(G, G_D, .3)
        p.poly(X([(2.6, 1), (6, 1.4), (9.2, -1.6), (11.6, -6.4), (8.6, -4.8), (6, -2.6)]), c); p.poly(X([(2.6, 1), (6, -2.6), (8.6, -4.8), (11.6, -6.4), (8, -3.4), (5, .4)]), lit(c, .55)); p.poly(X([(6.6, -2), (6.6, -7), (8.6, -3.8)]), lit(c, .4))
        if sd > 0: p.poly(X([(9, -5), (12, -8), (12, -3.8), (10, -3)]), HEART)
    s.put(p); p = Pen()
    for sd in (-1, 1): p.poly([(x + sd * 1.4, y), (x + sd * 4, y), (x + sd * 4.4, y - 5.4 * up)], G if sd < 0 else G_D)
    p.poly([(x - 1.3, y + 1), (x - .9, y - 7.4 * up), (x + .9, y - 7.4 * up), (x + 1.3, y + 1)], G); p.rect(x - .9, y - 7.4 * up, x, y + 1, G_L); s.put(p)


def throat(s, neck, k, fire=0):                                        # the neck from the skull down: black, with gold belly plates in front and gold spines behind
    p = Pen(); p.line(neck, HIDE_D, 8.4 * k); p.line([(a - k, b - k * .6) for a, b in neck], HIDE, 6 * k); s.put(p); p = Pen()
    o = [(a + (c - a) * j / 4, b + (d - b) * j / 4, c - a, d - b) for (a, b), (c, d) in zip(neck, neck[1:]) for j in range(4)][1:]
    for a, b, c, d in o: L = hypot(c, d); u, v = c / L, d / L; p.line([(a + v * 1.4 * k, b - u * 1.4 * k), (a + v * 4 * k, b - u * 4 * k)], mix(G, FIRE, fire * .7), 1.2 * k)     # belly plates up the throat
    flat(s, p); p = Pen()
    for a, b, c, d in o[1::3]: L = hypot(c, d); u, v = c / L, d / L; p.poly([(a - v * 3.4 * k - u * 1.4 * k, b + u * 3.4 * k - v * 1.4 * k), (a - v * 6.8 * k + u * 1.6 * k, b + u * 6.8 * k + v * 1.6 * k), (a - v * 3.4 * k + u * 1.4 * k, b + u * 3.4 * k + v * 1.4 * k)], G)
    s.put(p)
def profile(s, x, y, k=1, jaw=.5, up=0, eye=HEART, neck=None, fire=0, shut=False, crown=True):     # head from the side, looking right, (x, y) = the eye; neck = points of the neck from the skull on; fire 0..1 lights the throat
    X = frame_of(x, y, up, k)
    if neck: throat(s, neck, k, fire)
    p = Pen(); q = [(0, -3.6), (-3, -8), (-8, -10.6), (-13.4, -10.4), (-9.6, -7.8), (-6, -4.4), (-4, -1.6)]; p.poly(X(q), G_D); p.poly(X([(0, -3.6), (-3, -8), (-8, -10.6), (-13.4, -10.4), (-8.2, -9), (-4, -5.4), (-2.4, -2.6)]), G); p.poly(X([(-3, -8), (-8, -10.6), (-13.4, -10.4), (-8, -9.8)]), G_L); p.poly(X([(-6.4, -8.6), (-9, -13.4), (-9.4, -9)]), G_L)
    if crown: p.poly(X([(.4, -3.4), (-1.4, -10), (2.8, -3.6)]), G_L); p.poly(X([(-1.6, -9), (1, -3.4), (-.6, -3.4)]), G)
    s.put(p); p = Pen(); J = 6.4 * jaw
    p.poly(X([(-3, 2), (-1, 6.4), (8.4 - J * .3, 6 + J), (9.8 - J * .3, 3.6 + J), (2, 2.6)]), HIDE); p.poly(X([(-1, 6.4), (8.4 - J * .3, 6 + J), (8.8 - J * .3, 4.8 + J), (-.6, 5)]), HIDE_D)
    if jaw > .15:
        p.poly(X([(0, 2.4), (10, 2.4), (9.4 - J * .3, 3.8 + J), (2, 4.6)]), mix(MAW, FIRE, fire)); fire and p.poly(X([(1.6, 2.6), (10, 2.6), (8.6 - J * .3, 3 + J * .8), (3, 4)]), mix(FIRE, HOT, fire)); fire > .5 and p.poly(X([(3, 3), (10, 3), (8.6 - J * .3, 2.6 + J * .6)]), HEART)
    p.poly(X([(5.6 - J * .3, 5.8 + J * .9), (7.6 - J * .3, 6 + J), (5.6 - J * .3, 9.4 + J)]), G); s.put(p); p = Pen()                                                                          # the gold beard spike
    if jaw > .15: [p.poly(X([(a - 1 - J * .3, 4 + J * b), (a + .8 - J * .3, 4.2 + J * b), (a - J * .28, 1.4 + J * b)]), IVORY) for a, b in ((9, 1), (6, .72))]; flat(s, p); p = Pen()
    [p.poly(X([(a - 1.1, 2), (a + 1.1, 2), (a + .2, b)]), IVORY) for a, b in ((10.6, 5.4), (7.6, 4.2), (4.6, 4))]
    p.poly(X([(-4.4, 3.4), (-4, -2.4), (-1, -4), (2.6, -3.4), (5, -1.8), (11.4, -1.6), (12.4, .4), (11.8, 2.8), (3.4, 3), (0, 5.4), (-3, 5.2)]), HIDE); p.poly(X([(-3.4, -2.4), (-1, -4), (2.6, -3.4), (5, -1.8), (11.4, -1.6), (12, -.2), (5, -.4), (1.6, -1.8), (-3, -.8)]), HIDE_L); p.poly(X([(3.6, -2.8), (5, -1.8), (9.4, -1.7), (9.8, -.8), (4.6, -.8), (2.4, -2.2)]), G); p.poly(X([(10, -1.4), (10.8, -3.8), (12, -1)]), G_L)
    for a, b in ((-5.8, .4), (-5, 3.2)): p.poly(X([(-1.6, b - .6), (a - 2.4, b - 1.6), (-1.6, b + 1.4)]), CYAN if b > 1 else PINK)                                                              # pearl frill
    s.put(p); p = Pen(); p.oval(*X([(10.6, .6)])[0], .7 * k + .2, FIRE)
    if shut: p.line(X([(-.8, .8), (2.4, 1)]), G, .9)
    else: p.poly(X([(-1.6, -1.6), (3.4, .6), (2.2, 1.6), (-.8, 1.4)]), HOT); p.poly(X([(-1, -1), (1.8, .4), (1.2, 1.2), (-.6, 1)]), eye)
    p.line(X([(-2.4, -2.2), (3, .1)]), K, .8); flat(s, p)


def firstfang(s, x, y, a, k=1):                                       # the greatsword: a bent ivory tooth with a gold crack in it, black scale guard with gold horns; (x, y) = the grip, a = where the point goes (0 down, pi up)
    d = (sin(a), cos(a)); n = (d[1], -d[0]); A = lambda q: [(x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k) for v, w in q]
    p = Pen(); p.line(A([(-4, 0), (1, 0)]), HIDE_D, 2 * k); p.line(A([(-3.4, -.3), (1, -.3)]), HIDE_L, .8 * k); p.oval(*A([(-5.2, 0)])[0], 1.9 * k, G); s.put(p); p = Pen()
    p.poly(A([(3, 2.4), (6, 4.6), (7, 2.8), (10, 4.4), (11, 2.6), (13.6, 3), (12, .6), (3, .6)]), HIDE); p.poly(A([(7, 2), (10, 4.4), (11, 2)]), PINK); s.put(p); p = Pen()
    edge = [(2, -2.8), (7, -3.4), (12, -2.8), (17, -.6), (21.4, 3.4)]; back = [(17.6, 2.8), (12, 2.4), (7, 2), (2, 2.4)]
    p.poly(A(edge + back), dim(IVORY, .22)); p.poly(A(edge + [(16.6, 1.2), (12, 0), (7, -.6), (2, -.4)]), (250, 246, 234)); p.line(A([(4, .2), (7.4, -.6), (10, .8), (14.4, .6)]), G_D, 1.7 * k); p.line(A([(4, .2), (7.4, -.6), (10, .8), (14.4, .6)]), HOT, 1 * k); p.line(A([(7.4, -.6), (9.8, -1.8)]), HOT, .9 * k); s.put(p); p = Pen()
    p.poly(A([(.2, -3.2), (2.6, -3.2), (2.6, 3.2), (.2, 3.2)]), HIDE); p.line(A([(2.6, -3), (2.6, 3)]), G, 1.1 * k); [p.poly(A([(.2, sd * 2.8), (2, sd * 2.8), (3.8, sd * 6), (.8, sd * 5)]), G if sd < 0 else G_L) for sd in (-1, 1)]; s.put(p)


# ---------------------------------------------------------------- Extra: still
def hoard_cleave(f):                                                   # the cut comes down from above and has just stopped: three black blades with gold edges stand in the air behind it, gold bars drop out in front
    s = scene("Extra", 5, DUSK, (20, 10)); c = (8.6, 23.6)
    for r, a, b in ((19.4, 2.36, 3.42), (14.4, 2.4, 3.44), (9.4, 2.46, 3.5)):
        p = Pen(); slash(p, *c, r, a, b, 4.6, G, False); s.put(p); p = Pen(); slash(p, *c, r, a + .1, b - .1, 1.2, HEART, False); slash(p, *c, r - 1.5, a + .05, b - .05, 2.8, HIDE, False); flat(s, p)
    firstfang(s, *c, 2.02, 1)
    for x, y in ((16, 25), (22.6, 21.4), (23.4, 26)): p = Pen(); p.box(x, y, 3, 1.7, G, 1.2); s.put(p)
    p = Pen(); p.limb([(2.6, 28.6), (7, 24.8)], HIDE, 5); s.put(p); p = Pen(); [p.poly([(6 + i * 1.5, 21.4 + i * 1.7), (7.4 + i * 1.5, 20.4 + i * 1.7), (10.6 + i * 1.2, 24.4 + i * 1.5)], G_L if i == 0 else G) for i in range(3)]; s.put(p)
    return finish(s)


def wing(s, sd, top=10, x=15.7):                                       # one wing folded in front of them like a door leaf, sd -1 = our left
    X = lambda q: [(x + sd * a * .8, b) for a, b in q]; p = Pen()
    p.poly(X([(.2, 13), (4, top + 2), (9.6, top), (11.6, 15), (10.4, 24), (8.6, 21.6), (6.8, 26), (4.6, 23.4), (2.4, 27.6), (.2, 24.6)]), HIDE if sd < 0 else dim(HIDE, .2))
    for a, b, c in ((9.4, 21, CYAN), (6.4, 23.4, PINK), (2.4, 24.8, CYAN)): p.poly(X([(a - 1.6, b - 2.4), (a + 1.4, b - 3), (a + .6, b + 3), (a - 1.2, b + 1)]), c); p.poly(X([(a - 1.4, b - 5), (a + 1.2, b - 5.4), (a + 1.2, b - 2.6), (a - 1.4, b - 2)]), (150, 96, 190))
    for a, b in ((10.2, 22), (7, 24.6), (3.4, 25.6)): p.line(X([(9.4, top + .8), (a, b)]), G_D if sd > 0 else mix(G, G_D, .5), .9)
    p.line(X([(.8, 13.6), (4, top + 2.2), (9.6, top + .4)]), G, 1.8); s.put(p)
    p = Pen(); p.poly(X([(8, top + .4), (11.6, top - 3.4), (11, top + 1.4)]), G_L); s.put(p)


def wingclap(f):                                                       # both wings are shut in front of them; the clap throws pearl slabs out on every side
    s = scene("Extra", 5, DUSK, (15.7, 14))
    for i, a in enumerate((-2.15, -1.72, -1.3, 1.3, 1.72, 2.15)):
        d = (sin(a), -cos(a)); n = (-d[1], d[0]); at = lambda v, w: (15.7 + d[0] * v + n[0] * w, 15 + d[1] * v + n[1] * w); p = Pen(); p.poly([at(9.8, -1.5), at(12.6, -2), at(12.6, 2), at(9.8, 1.5)], (PINK, PEARL, CYAN)[i % 3]); s.put(p)
    wing(s, -1); wing(s, 1); p = Pen(); p.line([(15.7, 14.4), (15.7, 25)], HOT, 2.6); p.line([(15.7, 13.6), (15.7, 26)], HEART, 1.3); flat(s, p)
    px(s.im, MINI, 10, 4, C); return finish(s)


def low_flight(f):                                                     # stretched out just over the ground: wing up, tail behind, two rails of gold flame, shed scales
    s = scene("Extra", 5, DUSK, (20, 14), (122, 62, 60))
    p = Pen(); [p.poly([(4, y), (l, y - .7), (l, y + .7)], HEART) for y, l in ((8, 9), (11.6, 7))]; flat(s, p)
    p = Pen(); p.poly([(17, 17), (14.6, 9), (9, 3.6), (4.4, 4.4), (6.6, 7), (4.6, 9.4), (7.6, 11), (6.6, 14), (11, 14.4), (12, 18)], HIDE); [p.poly(q, c) for q, c in (([(4.4, 4.4), (8, 5), (7.8, 7), (6.6, 7)], CYAN), ([(4.6, 9.4), (8.4, 7.6), (9.6, 10), (7.6, 11)], PINK), ([(6.6, 14), (10, 11.4), (11.6, 13), (11, 14.4)], CYAN))]
    [p.line([(14.4, 9.4), q], mix(G, G_D, .5), .9) for q in ((4.8, 9.2), (7, 13.6))]; p.line([(16.4, 17), (14.6, 9.2), (9, 4)], G, 1.7); s.put(p)
    p = Pen(); p.line([(4.6, 17.6), (8, 19.6), (12, 20)], HIDE_D, 2.6); p.line([(11, 19.6), (15, 19.4), (18, 17.6)], HIDE, 5.4); p.line([(6, 18), (9, 18.8), (13, 18.2), (17, 15.8)], HIDE_L, 1.2); [p.line([(a, 20.4), (a + 1, 22)], G, 1.1) for a in (11.4, 13.6, 15.8, 18)]; p.poly([(3.4, 14.6), (6, 17), (4, 19)], G); s.put(p)
    p = Pen(); p.limb([(17, 21), (20, 22.4), (22.6, 21.4)], HIDE, 2.2); p.poly([(21.8, 20.4), (26, 21.2), (22, 22.8)], G); s.put(p)
    profile(s, 19.4, 13.6, .66, .5, -.12, fire=.8, crown=False)
    for i in range(6): p = Pen(); tongue(p, 5.4 + i * 3.4, 28, (6.4, 5.4, 4.6, 3.8, 3, 2.2)[i], 3.6, .1 + i * .3, (FIRE, HOT, HEART)); s.put(p)
    return finish(s)


def shed_hide(f):                                                      # they break out of the old hide: the egg of black scales has burst at the top and splits down the front, two pieces fly off
    s = scene("Extra", 5, NIGHT, (15.5, 13)); p = Pen(); p.oval(15.7, 12, 10.4, (150, 62, 40)); p.oval(15.7, 12, 8.4, (226, 122, 46)); flat(s, p)
    lay = Image.new("RGBA", (32, 32)); q = lay.load(); edge = (2, 1, 0, 1, 2, 3, 4, 3, 2, 3, 4, 3, 2, 1, 0, 1, 2, 3); jag = (0, 1, 1, 0, -1, -1); OLD, OLD_D = (122, 104, 148), (78, 62, 104)      # the shed hide is dull and pale, the new one dark
    for y in range(12, 28):
        for x in range(7, 25):
            u, v = x - 15.5, y - 16
            if (u / 9) ** 2 + (max(0, v) / 12) ** 2 > 1 or y < 12 + edge[x - 7]: continue
            r = (y - 12) // 4; a = (x + 1 + 3 * (r % 2)) % 6; b = (y - 12) % 4; c = G if b == 3 and a in (2, 3) else OLD_D if b == 3 or (b == 2 and a in (0, 5)) else HIDE_L if b == 0 and a in (2, 3) else OLD
            if c == HIDE_L and u < 0 and (x // 6 + r) % 3 == 0: c = PINK
            if u > 4 + abs(v) * .1: c = dim(c, .3)
            k = abs(x - 15 - jag[y % 6])
            g = (26 - y) / 4      # the split is wide at the top and closes downwards
            if y < 26: c = HEART if k < g else HOT if k < g + 1 else c
            q[x, y] = c + (255,)
    a = np.asarray(lay).copy(); m = np.pad(a[..., 3] > 0, 1); ed = (m[:-2, 1:-1] | m[2:, 1:-1] | m[1:-1, :-2] | m[1:-1, 2:]) & ~m[1:-1, 1:-1]; a[ed] = K + (255,)
    px(s.im, MINI, 10, 5, C); s.im.alpha_composite(Image.fromarray(a, "RGBA"))
    for sd in (-1, 1): p = Pen(); X = lambda q: [(15.7 + sd * i, j) for i, j in q]; p.poly(X([(8, 7), (11.4, 5.4), (11.8, 10), (9.6, 12.4), (7.6, 10.4)]), HIDE); p.line(X([(8, 10.6), (9.6, 12), (11.4, 9.8)]), G, 1.1); p.poly(X([(8.4, 7.4), (10.8, 6.2), (10.6, 7.6)]), HIDE_L); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Unique: 16 frames
def elder_hide(f):                                                     # they sleep on their own rolled-up body; light runs through the plates from the tail to the neck, the head comes up with open eyes, then lies down again
    s = scene("Unique", f, DUSK, (17, 11), (122, 62, 60)); up = ease(span(f, 4, 7)) * (1 - ease(span(f, 11, 15))); br = .5 * sin(tau * s.t)
    def coil(cy, rx, w, a0, g0):                                       # one turn of the body: the front half, with plates and a light that runs along it
        P = lambda u, d=0: (16 + (rx + d) * sin(-pi / 2 + pi * u), cy + (rx * .3 + d * .3) * cos(-pi / 2 + pi * u)); q = [P(i / 16) for i in range(17)]; p = Pen(); p.line(q, HIDE_D, w); p.line([(x, y - w * .1) for x, y in q], HIDE, w * .78); p.line([(x, y - w * .32) for x, y in q[1:-1]], HIDE_L, w * .18); s.put(p); p = Pen()
        for i in range(a0):
            u = (i + .5) / a0; x, y = P(u); hot = max(0, 1 - abs(g0 + u - (f - .5) / 2.6) * 2.2) if f < 9 else 0; h = w * .3; b = (u - .5) * -2
            p.poly([(x - 1.1 - .5 * hot, y - w * .5), (x + 1.1 + .5 * hot, y - w * .5), (x + b * .6, y + h * (.5 + .5 * hot))], mix(G, HEART, hot))      # short gold spines on the upper edge: the turns stay whole and read as a body
        flat(s, p)
    p = Pen(); [p.poly([(x - 1.4, y + 1), (x + (x - 16) * .16, y - 3.4), (x + 1.4, y + 1)], G if x < 16 else G_D) for x, y in ((21, 16.6 - br), (24.4, 18 - br), (26.2, 21.6))]; s.put(p)
    p = Pen(); p.line([(22, 26), (26, 25), (27, 21)], HIDE, 2.2); s.put(p)
    coil(22.4, 9.4, 5.6, 7, 0); e = (13.2, 13.6 - 4.6 * up - br * .6); up > .15 and throat(s, [(e[0] - .6, e[1] + 1), (13.4, 20)], .82, up); coil(17.6 - br * .6, 6.8, 5.2, 5, 1)
    profile(s, *e, .78, .6 * ease(span(f, 6, 8)) * (1 - ease(span(f, 10, 12))), .14 * up, shut=not 5 <= f <= 12, fire=up)
    return finish(s)


def moon_rows(r=8.4):                                                  # the broken gold moon in banded steps, cut into four pieces; a bite is missing at the top right
    o = {}
    for y in range(-9, 9):
        for x in range(-9, 9):
            u, v = x + .5, y + .5
            if hypot(u, v) > r or hypot(u - 6, v + 5) < 3.3: continue
            a = u - (.9 if v % 4 < 2 else -.9) - v * .25; b = v + (1 if u % 5 < 2.5 else -.8) + u * .2; k = (a > 0) + 2 * (b > 0); l = -u * .5 - v * .8
            hole = hypot(u + 3.6, v - 1.4) < 1.8 or hypot(u - 2.6, v - 4.6) < 1.5
            o[x, y] = (k, mix(G, G_D, .6 if l > 0 else 1) if hole else G_L if l > 4 else mix(G_L, G, .6) if l > 2 and (y // 2) % 2 else G if l > -3 else mix(G, G_D, .5) if (y // 2) % 2 or l > -5 else G_D, abs(a) < 1 or abs(b) < .8)
    return o
MOON = moon_rows()
def moonbreaker(f):                                                    # a hand as big as a tower closes round the moon that follows them; it cracks, bursts, and its pieces come back together
    s = scene("Unique", f, NIGHT, (15.5, 12)); grip = ease(span(f, 1, 4)) * (1 - ease(span(f, 11, 14))); out = pop(span(f, 6, 9)) * (1 - ease(span(f, 11, 15))); crack = 0 if f < 3 else span(f, 3, 6) if f < 7 else 1 - span(f, 13, 15.6); fist = ease(span(f, 6, 8)) * (1 - ease(span(f, 11, 13.6))); sh = (1 if f % 2 else 0) if 4 <= f <= 6 else 0
    cx, cy = 15.5 + sh, 13
    if f in (6, 7, 8): r = {6: 12, 7: 14, 8: 11}[f]; p = Pen(); burst(p, 15.5, 13, r, G, 8, .2 * f); flat(s, p)
    lay = Image.new("RGBA", (32, 32)); q = lay.load(); D = ((-1, -.8), (1.1, -.55), (-1.1, .45), (1, .8))
    for (x, y), (k, c, e) in MOON.items():
        X, Y = int(cx + .5) + x + round(D[k][0] * 5.6 * out), cy + y + round(D[k][1] * 5.6 * out)
        if 0 <= X < 32 and 0 <= Y < 32: q[X, Y] = (mix(mix(c, G_D, .5), HEART, crack) if e else c) + (255,)
    if out > .3: r = 3.4 * out + .4 * (f % 2); p = Pen(); p.poly([(15.5, 13 - r), (15.5 + r, 13), (15.5, 13 + r), (15.5 - r, 13)], HOT); p.poly([(15.5, 13 - r * .7), (15.5 + r * .6, 13), (15.5, 13 + r * .7), (15.5 - r * .6, 13)], PEARL); p.poly([(15.5 - r, 13), (15.5, 13), (15.5, 13 + r)], PINK); p.poly([(15.5 + r, 13), (15.5, 13 + r), (15.5, 13)], CYAN); s.put(p)      # its pearl core stays in the air
    p = np.asarray(lay)[..., 3] > 0; b = np.pad(p, 1); ed = (b[:-2, 1:-1] | b[2:, 1:-1] | b[1:-1, :-2] | b[1:-1, 2:]) & ~p; a = np.asarray(lay).copy(); a[ed] = K + (255,); s.im.alpha_composite(Image.fromarray(a, "RGBA"))
    y0 = 30 - 2.4 * grip + .4 * fist; w = 10.8 - .8 * grip - 4.4 * fist; h = 1 - .3 * fist
    p = Pen(); p.limb([(15.5, 34), (15.5, y0 - 1)], HIDE, 6.6); p.line([(12.8, y0 + 1.4), (18.2, y0 + 1.4)], G, 1.2); s.put(p)
    for sd, a, t in ((-1, 1, 0), (1, 1, 0), (-1, .52, 1), (1, .52, 1)):
        B = (15.5 + sd * 2.4, y0 - 1.6); M = (15.5 + sd * w * a, y0 - (5.6 - t * .6) * h); E = (15.5 + sd * (w * a - .6 + 1.4 * (1 - grip)), y0 - (10.4 - t * 2.8) * h); T = (15.5 + sd * (w * a - 5 * grip * a + 1.4 * (1 - grip)), y0 - (15 - t * 3.4) * h)
        p = Pen(); p.limb([B, M, E], HIDE if sd < 0 else mix(HIDE, HIDE_D, .4), 3); p.oval(*M, 1.2, HIDE_L); s.put(p); p = Pen(); dx, dy = T[0] - E[0], T[1] - E[1]; L = hypot(dx, dy) or 1; n = (-dy / L * 1.7, dx / L * 1.7); p.poly([(E[0] + n[0], E[1] + n[1]), T, (E[0] - n[0], E[1] - n[1])], IVORY); p.poly([(E[0] + n[0] * -sd, E[1] + n[1] * -sd), T, E], HEART if sd < 0 else dim(IVORY, .3)); p.line([(E[0] - n[0] * .8, E[1] - n[1] * .8), (E[0] + n[0] * .8, E[1] + n[1] * .8)], G, 1.1); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Ultimate: 16 frames
def first_fire(f):                                                     # the broken moon hangs behind; its light goes into the throat, the head rears, and the first fire goes out in one burning line
    rear = ease(span(f, 1, 4)) * (1 - ease(span(f, 4.4, 6))); go = pop(span(f, 5, 7)) * (1 - ease(span(f, 11, 13))); jaw = max(.95 * ease(span(f, 4, 6)) * (1 - ease(span(f, 12, 15))), .25 * rear); glow = ease(span(f, 1, 4)) * (1 - ease(span(f, 12, 15)))
    s = scene("Ultimate", f, (mix(NIGHT[0], (214, 84, 62), go), NIGHT[1]), (18 + 4 * go, 12 + 9 * go)); mr = 1 - .35 * go; lay = {}
    for (x, y), (k, c, e) in MOON.items(): lay[round(21 + x * .72 * mr), round(10.4 + y * .72 * mr)] = mix(c, HEART, .9) if e and f < 6 else mix(c, G_D, .25 + .3 * go)
    q = s.im.load(); [q.__setitem__(v, c + (255,)) for v, c in lay.items() if 4 <= v[0] < 28 and 4 <= v[1] < 28]
    up = -.42 + .75 * rear - .1 * go; e = (11 - 1.4 * rear + (.5 if 6 <= f <= 11 and f % 2 else 0), 13 - 1.6 * rear)
    X = frame_of(*e, up, .86); m = X([(8.6, 5.6)])[0]
    if 1 <= f <= 4:
        for i in range(3): u = span(f + i * .5, 1, 5); p = Pen(); p.oval(20 + (m[0] - 18) * u, 12 + (m[1] - 10) * u + 3 * sin(pi * u), 1.2, HEART); u < .95 and flat(s, p)
    profile(s, *e, .86, jaw, up, HEART if f > 1 else HOT, neck=[(e[0] - 1.6, e[1] + 1), (6.4, 20), (6.4, 30)], fire=glow)
    if go > .05:
        a = -up + .12; L = 30 * go; t = f / 16 * 4
        for c, k in ((FIRE, 1), (HOT, .7), (HEART, .38)):
            o, n = [], []
            for i in range(13): u = i / 12; w = (1.6 + 6.4 * u) * k * min(1, .3 + go) * (1 + .26 * sin(tau * (t - u * 1.6) + (0 if c != HOT else .8))); v = 1 + L * u; P = (m[0] + cos(a) * v, m[1] + sin(a) * v); o.append((P[0] - sin(a) * w, P[1] + cos(a) * w)); n.append((P[0] + sin(a) * w, P[1] - cos(a) * w))
            p = Pen() if k == 1 else p; p.poly(o + n[::-1], c)
        s.put(p)
    return finish(s)


CROWN = ["y.y.y", "GyGyg", "GGGgg"]
FLATC = ["y.G.y.g", "GGGGGgg"]
def before_all_crowns(f):                                              # dead kings' crowns stand on the ground; behind them the old shape rises, larger than the picture; it roars and the paws crush them; new crowns fall
    s = scene("Ultimate", f, DUSK, (15.5, 12)); up = ease(span(f, 0, 5)) * (1 - ease(span(f, 11.4, 16))); roar = 6 <= f <= 10; hit = 7 <= f <= 11; y = 30 - 20.6 * up + (1 if f == 7 else 0)
    X = 15.6
    for sd in (-1, 1):                                                 # wings behind
        P = lambda q: [(X + sd * a, y + b) for a, b in q]; p = Pen(); p.poly(P([(3, 12), (8, 3), (13, 1), (15, 20), (11, 17), (9, 22), (5, 18)]), dim(HIDE, .1)); p.poly(P([(11, 11), (15, 9), (15, 20), (11, 17)]), PINK if sd < 0 else (150, 96, 190)); p.line(P([(4, 12), (8, 3), (14, 1.4)]), G_D, 1.4); s.put(p)
    horns(s, X, y + .6, .9); lay = Image.new("RGBA", (32, 32)); px(lay, FACE if roar else CLOSED, 8, y, {**C, "E": HOT if 3 <= f <= 13 else G_D, "W": HEART if 3 <= f <= 13 else HOT}); s.im.alpha_composite(lay)
    d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=(58, 30, 58)); d.line((3, 27, 28, 27), fill=HEART if f == 7 else (150, 84, 70))
    cc = {"y": (226, 168, 88), "G": (176, 112, 48), "g": (120, 70, 44)}
    fall = {12: -20, 13: -13, 14: -5, 15: -1}.get(f, 0)
    for i, x in enumerate((4, 13, 22)):
        dy = fall - (3 - i if f in (12, 13, 14) else 0)
        if hit: px(s.im, FLATC[1:] if i != 1 else CROWN, x - 1 if i != 1 else 13, 26 if i != 1 else 24, cc)
        elif f != 12: px(s.im, CROWN, x, 24 + dy, cc)
    py = 26 - {5: 13, 6: 8}.get(f, 0) if 5 <= f <= 10 else 26 + (f - 10) * 3 if f in (11,) else None
    if py is not None:
        for sd in (-1, 1): x = X + sd * 9; p = Pen(); p.limb([(x + sd * 3, py - 7), (x, py - 2)], HIDE, 5); s.put(p); p = Pen(); [p.poly([(x + a - 1.3, py - 2), (x + a + 1.3, py - 2), (x + a * 1.15, py + 2)], G_L if a < 0 else G) for a in (-2.6, 0, 2.6)]; s.put(p)
    return finish(s)


ICONS = [("primordial_hoard_cleave", "Hoard Cleave", "Extra", "A wide cut with Firstfang: three black blades with gold edges, and gold bars drop out of it.", hoard_cleave),
         ("primordial_wingclap", "Wingclap", "Extra", "Both wings slam shut and throw close foes back.", wingclap),
         ("primordial_low_flight", "Low Flight", "Extra", "They shoot forward just above the ground and leave two rails of gold flame.", low_flight),
         ("primordial_shed_hide", "Shed Hide", "Extra", "An old layer of hide takes the next blows, then splits down the front.", shed_hide),
         ("primordial_elder_hide", "Elder Hide", "Unique", "The body from before armour had a name wakes. Eight passives and seven attacks.", elder_hide),
         ("primordial_moonbreaker", "Moonbreaker", "Unique", "They crush the gold moon that follows them. Five passives and five attacks.", moonbreaker),
         ("primordial_first_fire", "The First Fire", "Ultimate", "The moon's light goes through the throat and out in one burning line. Two passives and three attacks.", first_fire),
         ("primordial_before_all_crowns", "Before All Crowns", "Ultimate", "As large as they used to be: they rise behind the crowns of dead kings and crush them. Two passives and three attacks.", before_all_crowns)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Primordial Dragon icons (scripted pixel art, preview only)")
