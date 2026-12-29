"""Verdant Oracle icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "dragonbane_templar"))
from ur_tools import *
RIM, PETAL, GILT = (126, 196, 74), (255, 248, 232), (248, 200, 82)
L0, L1, L2, L3, L4 = (18, 66, 50), (34, 110, 58), (76, 164, 62), (142, 212, 82), (212, 244, 136)      # leaf
S0, S1, S2 = (196, 170, 40), (238, 232, 96), (255, 255, 214)                               # sap, seed of light
W0, W1, W2 = (92, 62, 54), (150, 106, 74), (208, 164, 112)                               # wood, antler
SKIN, SKD, SKL = (164, 104, 70), (120, 72, 56), (202, 142, 98)
STILL = {"oracle_what_the_roots_said": 5, "oracle_two_leaves_open": 7, "oracle_an_apple_each": 9, "oracle_maple_keys": 1, "oracle_fairy_ring_after_rain": 7, "oracle_beanstalk_in_a_hurry": 8, "oracle_one_leaf_carries": 4, "oracle_under_the_willow": 6, "oracle_no_autumn_here": 8, "oracle_garden_without_winter": 7, "oracle_something_hungry_grows_here": 5, "oracle_the_owl_already_knows": 9}
def done(s): return finish(s, PETAL)
def morning(kind, f=0, hi=(255, 252, 214), lo=(126, 186, 128), mid=(16, 8), R=23): return sky(kind, RIM, f, hi, lo, mid, R)      # clear light from above
def deep(kind, f=0, hi=(150, 206, 132), lo=(28, 84, 76), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)           # inside the wood
def leaf(p, x, y, r, k=1, c=(L1, L2, L3), sx=1, w=1):    # one broad leaf from its stem at (x, y) upwards, turned by r
    P = loc(x, y, k, r); W_ = lambda q: [(a * w, b) for a, b in q]; p.poly(P(*W_([(0, 0), (-3.6, -2.4), (-4.8, -6), (-3, -10), (0, -13), (3, -10), (4.8, -6), (3.6, -2.4)])), c[0]); p.poly(P(*W_([(0, -.6), (-3, -2.8), (-4, -6), (-2.4, -9.6), (0, -12)])), c[2] if sx > 0 else c[1]); p.poly(P(*W_([(0, -.6), (3, -2.8), (4, -6), (2.4, -9.6), (0, -12)])), c[1] if sx > 0 else c[2]); p.line(P((0, 0), (0, -11)), c[0], .7 * k)
def bloom(p, x, y, r, o=1, a=0, heart=True, c=PETAL):    # white flower with a gold heart; o = how far it is open
    for i in range(5): q = a + tau * i / 5; p.oval(x + sin(q) * r * .62 * o, y - cos(q) * r * .62 * o, r * .5, c if i in (0, 4, 1) else dim(c, .16))
    heart and (p.oval(x, y, r * .36, GILT), p.oval(x - r * .1, y - r * .1, r * .16, S2))
def drop(p, x, y, k): p.poly([(x, y - 3.4 * k), (x + 1.8 * k, y), (x - 1.8 * k, y)], S1); p.oval(x, y + .4 * k, 1.9 * k, S1); p.oval(x - .5 * k, y, .8 * k, S2)
FACE = [".....DGGGGGGGGd.....", "...DGGLGGLGGGGGDd...", "..DGLGGLGGGLGGGGDd..", "..GLGGGGSGGGSGGLGd..", ".GLGGSGSSSGSSSGGLGd.", ".GLGSSSSSSSSSSSGGGd.", ".GGGOOOSSSSsOOOsGGd.", "EeGSkkkkSSskkkksGGeE", ".EeGSWgKSSsKgWSsGeE.", "..GGSWgKSSsKgWSsGG..", "..GGSSSSSSsSSSSsGG..", "..GLGSSSsssSSSsGLG..", "..GLGSSSRRRSSssGLG..", "..GLGGSSSSSSssGGLG..", "..GLGTGssssssTGGLG.."]
SHUT = {8: "..EeGSSSSSSsSSSSsGeE."[1:], 7: "EeGSSSSSSSsSSSSsGGeE", 9: "..GGkkkkSSskkkksGG.."}
FC = {"G": L2, "L": L3, "D": L1, "d": L0, "S": SKIN, "s": SKD, "E": SKL, "e": SKD, "O": SKL, "k": (54, 34, 34), "K": (24, 60, 44), "W": W, "g": (92, 214, 78), "R": (178, 76, 70), "T": GILT, "N": (24, 92, 74), "n": (16, 62, 58), "b": W2, "B": W1, "P": PETAL, "p": (206, 208, 190)}
MINI = ["bB......Bb", ".bB.PP.Bb.", "..bPTTPB..", ".GGLPPLGG.", "GLSSGSSSGG", "GSkkSkksGd", "GSWgSgWsGd", "GGSSSSssGd", "GLTNNNTGGd", "GPPNTNPPdd", "GPpNNNpPdd", "GGNNTNnGdd", "GNNNTnnnGd", "GNNNNnnnGd"]
def antlers(s, x, y, k=1, b=0):                          # small bare antlers; b = how many leaves have opened on them
    for v in (-1, 1):
        P = loc(x + v * 5 * k, y, k, 0, v)
        with obj(s) as p: p.line(P((0, 1), (1.6, -3), (5, -6)), W1 if v > 0 else W2, 1.9 * k); p.line(P((1.6, -3), (.6, -7)), W1 if v > 0 else W2, 1.5 * k)
        if b > .15:
            with obj(s) as p: leaf(p, *P((5, -5.4))[0], .9 * v, .42 * k * b); leaf(p, *P((.6, -6.4))[0], -.2 * v, .4 * k * b)


# ---------------------------------------------------------------- Extra: still
def moss(f):                                             # a bare footprint in thick moss: where the foot was it shines, and flowers come up round it
    s = sky("Extra", RIM, 0, L2, L0, (15, 15), 17); R = random.Random(3); dots(s, [(R.randrange(4, 28), R.randrange(4, 28)) for _ in range(60)], L1); dots(s, [(R.randrange(4, 28), R.randrange(4, 28)) for _ in range(40)], L3)
    T = [(9.6, 8.4, 2.5, 2.9), (14.6, 6, 1.6, 1.9), (18.6, 6.2, 1.5, 1.7), (22.4, 7.8, 1.4, 1.5), (25.4, 10.6, 1.3, 1.4)]; sole = [(9.6, 14.6), (13, 11.4), (18, 11), (22.6, 13.4), (23.4, 17), (21, 20), (20, 23.4), (18.6, 27), (14.4, 27.8), (11.6, 25.4), (12, 21), (10, 18)]
    with obj(s) as p: [p.oval(x, y, a, L3, b) for x, y, a, b in T]; p.poly(sole, L3)
    with obj(s, False) as p: [p.oval(x, y + .3, a * .66, L4, b * .66) for x, y, a, b in T]; p.poly([(11.2, 15), (13.6, 12.6), (18, 12.4), (21.4, 14.4), (21.4, 16.6), (19, 19.6), (18.2, 23.6), (17.2, 25.8), (14.8, 26.2), (13.2, 24.8), (13.6, 20.6), (11.6, 17.4)], L4); p.poly([(13, 15), (17, 13.8), (19.6, 15.6), (17, 18.6), (16.4, 23.6), (15, 24), (15, 19.4)], S2)
    for x, y, r in ((6.4, 22.4, 3.3), (25.4, 24, 3.2), (26, 17.6, 2.2)):
        with obj(s) as p: bloom(p, x, y, r, 1, .3)
    return done(s)
def shade_(f):                                           # the forest does not ask who is sitting under it: a fox asleep, rolled up, under one great leaf
    s = morning("Extra", hi=(255, 250, 200), lo=(104, 170, 116), mid=(16, 18), R=20); F0, F1, F2 = (170, 74, 40), (236, 124, 48), (255, 178, 92)
    with obj(s) as p: p.oval(16, 27.4, 13, L1, 4); p.oval(15, 26.8, 11, L2, 3)
    with obj(s) as p: p.oval(16.6, 21, 9.8, F0, 6.6); p.oval(16, 20.2, 9, F1, 5.8); p.oval(17, 17.6, 6, F2, 2.6)
    with obj(s) as p: q = bez((25.4, 19), (28, 27.4), (15, 26), 12); band(p, q, 5, 5.6, F0); band(p, [(x, y - .6) for x, y in q], 3.6, 4.2, F1); p.oval(13.4, 25.8, 3, W, 2.4)
    with obj(s) as p: p.poly([(6.4, 17.6), (6, 12.6), (9.6, 15), (12.6, 14.8), (16, 12.4), (16, 18), (17.4, 21), (12, 25), (7, 23.6), (4.6, 20.6)], F1); p.poly([(7, 13.8), (9, 15.6), (7.4, 17.4)], F0); p.poly([(15.2, 13.8), (13.4, 15.4), (15, 17.4)], F0); p.poly([(4.6, 20.6), (8, 20.4), (10.6, 22), (13.4, 20.6), (17, 21.2), (12, 25), (7, 23.6)], W); p.oval(8.4, 23.2, 1, K)
    with obj(s, False) as p: [p.line([(x, 19.4), (x + 1.2, 20), (x + 2.4, 19.4)], (70, 30, 40), .8) for x in (6, 11.8)]
    with obj(s) as p: p.line([(27, 12), (29.4, 20), (28.6, 30)], L1, 2.2)
    with obj(s) as p: p.poly([(2, 13), (3.4, 7), (9, 2), (18, 1), (26, 4), (29.4, 9), (28, 13), (24, 10.6), (20, 12), (15.6, 9.8), (11, 11.6), (7, 9.8)], L1); p.poly([(2.6, 12), (4, 7.4), (9.4, 3), (18, 2), (25.6, 5), (28.4, 9.4), (18, 6.6), (9, 7.4)], L2); p.poly([(4, 8.4), (9.4, 3.4), (18, 2.4), (24, 4.6), (14, 4.6)], L3); p.line([(28.4, 9.6), (18, 6.4), (8, 7.4), (3.6, 10)], L4, .8); [p.line([(x, 6.8), (x - 1.6, 10.4)], L4, .6) for x in (11, 16, 22)]
    return done(s)
def deer(f):                                             # a deer in full leap, a green leaf at the tip of its antlers, already somewhere else
    s = morning("Extra", hi=(255, 246, 190), lo=(96, 168, 116), mid=(18, 13), R=20); D0, D1, D2 = (126, 74, 54), (196, 126, 74), (240, 182, 116); C = (255, 240, 208)
    with obj(s) as p: p.oval(7, 30, 7, L1, 5); p.oval(25, 31, 8, L1, 5); p.oval(6.4, 29.4, 5, L2, 3); p.oval(24.4, 30.4, 6, L2, 3.4)
    with obj(s) as p: p.line([(8.4, 20), (5.4, 23), (3, 27)], D0, 2.2); p.line([(18, 19.4), (23, 22), (26.4, 20.6)], D0, 2)
    with obj(s) as p: p.poly([(5.4, 16.8), (8, 14.6), (14, 15), (17.6, 13), (18.4, 9), (22, 9), (22.6, 14), (20.6, 20), (16, 21.4), (11, 20.4), (8, 21.6), (5.6, 20.4)], D1); p.poly([(6, 16.4), (8, 15), (14, 15.4), (18, 13.4), (19, 9.4), (20.2, 9.4), (19.4, 15), (14, 17.4)], D2); p.poly([(11, 19.4), (16, 20.4), (20, 19), (16, 21.4), (11, 20.6)], C); [p.oval(x, y, .6, C) for x, y in ((8.4, 17.2), (11, 16.8), (9.6, 19), (13.4, 18))]
    with obj(s) as p: p.line([(7.4, 20), (7, 24), (4, 26.6)], D1, 2.4); p.line([(18.8, 19.4), (21.8, 23.8), (25.6, 24.6)], D1, 2.2); p.oval(4.6, 15.4, 1.8, C)
    for q, c in (([(20, 6), (22, 3.4), (26, 2.6)], W0), ([(19, 6.6), (17.6, 3.6), (13, 2.6)], W1), ([(17.4, 4), (12.6, 7)], W1), ([(15, 3), (15.4, 0)], W1)):
        with obj(s) as p: p.line(q, c, 1.5)
    with obj(s) as p: p.poly([(18, 9), (17.8, 6.2), (20.6, 5.8), (24, 7), (27.4, 10.2), (26.4, 12), (22, 12)], D1); p.poly([(18.6, 6.8), (20.6, 6.2), (24, 7.4), (26.8, 9.8), (22, 8.8)], D2); p.oval(26.8, 10.6, .9, K); p.poly([(18.4, 7.4), (14.6, 7.4), (16.4, 9.8), (19, 9.4)], D1); p.oval(22.6, 8.8, .9, K)
    with obj(s) as p: leaf(p, 13, 4.4, -2.1, .52)
    return done(s)
# ---------------------------------------------------------------- Unique row
def roots_said(f):                                       # Firstleaf on both palms: the seed beats like a heart, its two leaves breathe, and light runs down the roots between the fingers
    T = tau * f / F; g = max(0, sin(T * 2)) ** 1.5; o = .5 * sin(T); s = deep("Unique", f, mix((150, 200, 130), (232, 250, 170), g), (24, 80, 74), (16, 14), 20)
    for i, (x, e) in enumerate(((16, 32), (11.6, 31), (20.4, 31), (8, 29), (24, 29))):
        with obj(s) as p: q = bez((16 + (x - 16) * .5, 20), (x, 24), (x + (x - 16) * .5, e), 10); p.line(q, W2, 1.8); u = (f / 8 + i * .27) % 1; p.oval(*q[int(u * 10)], 1.4, S1); p.oval(*q[int(u * 10)], .7, S2)
    for v in (-1, 1):
        with obj(s) as p: leaf(p, 16 + v * 1, 10, v * (1.02 + .16 * o), 1.0, (GILT, L2, L3), v)
    with obj(s) as p: p.poly([(14.8, 9), (16, 2.6 - g), (17.2, 9)], S2)
    with obj(s) as p: r = 6 + .7 * g; p.oval(16, 14.6, r, S0, r * 1.04); p.oval(15.7, 14.2, r * .86, S1, r * .9); p.oval(15.2, 13.4, r * .56, S2, r * .6)
    glow(s, 16, 14, 3 + 2 * g, (40, 40, 10)); s.bake()
    for v in (-1, 1):
        with obj(s) as p: p.poly([(16 + v * 15, 20), (16 + v * 11, 18.6), (16 + v * 8, 23), (16 + v * 11, 31), (16 + v * 16, 31)], PETAL if v < 0 else (214, 218, 200)); p.line([(16 + v * 10.6, 19), (16 + v * 8, 23), (16 + v * 10.6, 30)], GILT, 1.5)
        with obj(s) as p: p.poly([(16 + v * 9.6, 20), (16 + v * 8, 14.4), (16 + v * 6.6, 14.6), (16 + v * 6.4, 18), (16 + v * 4, 20), (16 + v * .4, 20.4), (16 + v * .4, 23.6), (16 + v * 6, 24.6)], SKIN if v < 0 else SKD); p.line([(16 + v * 7.4, 15), (16 + v * 7, 19), (16 + v * 3, 21)], SKL if v < 0 else SKIN, 1.2)
    return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def two_leaves(f):                                       # a seedling as thick as an arm stands up, nods, and unfolds two round leaves over everybody like a green roof; sap runs off the tips in slow heavy drops
    h = key(f, (0, .3), (4, .95), (11, 1), (14, .5)); o = key(f, (2, .05), (6, 1), (11, 1), (14, .1)); s = morning("Unique", f, (255, 252, 206), (110, 178, 130), (16, 5), 25); n = 1.2 * sin(tau * s.t * 2) * (1 - o); y = 29 - 17 * h; ground(s, 27, L2, L1)
    with obj(s) as p: q = bez((16, 31), (16 + 3 * n, 20), (16 + n, y), 10); p.line(q, L1, 5); p.line([(a - .7, b) for a, b in q], L3, 2.4); p.line([(a - 1.3, b) for a, b in q], L4, .8)
    for v in (-1, 1):
        P = loc(16 + n, y + 1, 1, v * (-.15 + .15 * o), v); b = .4 + .6 * o; B = lambda *q: P(*[(u * b, w - 9 * (1 - o) * (u / 13)) for u, w in q])
        with obj(s) as p: p.poly(B((0, 0), (1, -5), (6, -8.4), (11, -7), (14, -1), (13.4, 4.6), (10, 2.6), (5, 2.4)), L1); p.poly(B((.6, -.6), (1.6, -4.6), (6, -7.6), (10.6, -6.4), (13.2, -1), (12.6, 3), (7, -1.6)), L2 if v > 0 else L3); p.poly(B((1.6, -4), (6, -7), (10, -6), (11.6, -3), (6, -3.6)), L3 if v > 0 else L4); p.line(B((.6, -.4), (7, -1.8), (13, 3)), L4 if v < 0 else L3, .9); [p.line(B((a, -1.6), (a + 1.6, -5)), L1, .6) for a in (4.4, 8)]
    if o > .5:
        for i, x in enumerate((3.8, 28.2, 9, 23)):
            u = ((f - 5) / 5 + i * .5) % 1 if 5 <= f <= 12 else None
            if u is not None:
                with obj(s) as p: drop(p, x, 15 + (i > 1) * -.4 + 12 * u * u, .9 + .3 * (1 - u))
    if 5 <= f <= 12: dots(s, [(8 + i * 5, 26) for i in range(4)], S1)
    return done(s)
def apple(f):                                            # a branch bends down out of nowhere: a white blossom (0-3) drops its petals, swells, and is a golden apple as big as a head (8); it shines, falls (13), and the next one opens
    r = {4: .32, 5: .5, 6: .74, 7: .92, 8: 1.03, 9: 1, 10: 1, 11: 1, 12: 1, 13: 1, 14: 1}.get(f, 0); fy = {13: 5, 14: 17}.get(f, 0); by = key(f, (0, 0), (9, 1.6), (12, 1.6), (13, -1)); s = morning("Unique", f, (255, 252, 214), (112, 184, 146), (16, 15), 20); g = f in (9, 10, 11)
    if g: rays(s, 16, 18.4, 18, f * .12, 9, S2, .45)
    with obj(s) as p: q = bez((33, 3 + by), (22, 3 + by), (15.4, 8 + by), 10); band(p, q, 5, 2.6, W0); band(p, [(a, b - .7) for a, b in q], 2.6, 1.2, W1)
    if r:
        with obj(s) as p:
            x, y = 16, 11 + by + 8.4 * r + fy; C0, C1, C2 = [mix(a, b, min(1, max(0, r - .5) * 2)) for a, b in (((92, 150, 60), (206, 116, 40)), ((150, 206, 84), (252, 192, 56)), ((220, 244, 150), (255, 240, 150)))]
            for c, k, a in ((C0, 1, 0), (C1, .86, -.7), (C2, .42, -2.8)): [p.oval(x + d * 3 * r * k + a * r, y + a * r * .8, 6.4 * r * k, c, 8 * r * k) for d in (-1, 1)]
            p.oval(x + 5.4 * r, y + 2 * r, 2.6 * r, mix(C1, (238, 84, 60), .7 if r > .8 else 0), 4 * r); p.oval(x - 4.6 * r, y - 4 * r, 1.3 * r, W)
            p.oval(x, y - 7.4 * r, 1.8 * r, C0, 1 * r)
        with obj(s) as p: p.line([(x, y - 6.6 * r), (x + .6, y - 10 * r)], W0, 1.6)
    if f < 5 or f > 14:
        o = {0: .9, 1: 1, 2: 1, 3: 1, 4: 1.3, 15: .45}[f]; 
        with obj(s) as p: bloom(p, 16, 15.4 + by, 8 if f < 4 else 5, o, .1 * f, True, (255, 246, 244))
        if f in (3, 4): [small_star(s.im, x, y + (f - 3) * 4, (255, 240, 240), 5) for x, y in ((8, 21), (24, 20))]
    with obj(s) as p: leaf(p, 17.4, 8 + by, 1.9, .92, (L0, L1, L2)); leaf(p, 22, 5 + by, 2.6, .7, (L0, L1, L2), -1)
    with obj(s) as p: leaf(p, 14.6, 8 + by, -1.5, .74, (L0, L2, L3), -1)
    if g: [small_star(s.im, *q, S2, 5) for q in (((9, 14), (24, 24), (22, 12))[f - 9:f - 8])]
    return done(s)
def rays(s, x, y, r, a, n, c, k=.35):
    q = s.im.load()
    for Y in range(3, 29):
        for X in range(3, 29):
            if (np.arctan2(Y + .5 - y, X + .5 - x) + a) * n / tau % 1 < .5 and hypot(X + .5 - x, Y + .5 - y) < r: q[X, Y] = mix(q[X, Y][:3], c, k) + (255,)
def keys(f):                                             # a winged maple key as long as an oar comes down, spinning like a propeller; the nut drills in first
    T = tau * f / F * 2; c = cos(T); w = c if abs(c) > .22 else (.22 if c >= 0 else -.22); y = 1.4 * sin(tau * f / F); s = morning("Unique", f, (255, 246, 196), (124, 190, 150), (18, 12), 21); K0, K1, K2 = (162, 122, 40), (228, 190, 70), (255, 238, 150)
    if abs(c) < .75:
        with obj(s, False) as p: [p.line([(16 - 12, yy + 2 * sin(T + i)), (16 + 12, yy + 2 * sin(T + i))], W, .9) for i, yy in enumerate((8, 13))]
    X = lambda *q: [(16 - 5 * w + a * w, b + y) for a, b in q]
    with obj(s) as p: p.poly(X((-3.4, 21), (-4, 14), (-1, 7), (5, 3), (13, 3.4), (16, 7.4), (14, 12), (8, 16), (4, 22)), K0); p.poly(X((-2.4, 20), (-2.8, 14), (0, 8), (5.6, 4.2), (12.6, 4.4), (14.8, 7.6), (12.6, 11.4), (6.4, 15), (2, 20)), K1 if c > 0 else dim(K1, .14)); p.poly(X((3.6, 6.4), (12, 5.4), (13.4, 7.6), (6, 12.4), (1, 17), (0, 12)), K2 if c > 0 else K1); [p.line(X(*bez((-1, 20), (a, 12), (b, d), 6)), K0, .8) for a, b, d in ((1, 13, 5.6), (3, 12.6, 10.4))]; p.line(X((-3.4, 21), (-4, 14), (-1, 7), (5, 3), (13, 3.4)), W1, 1.3)
    with obj(s) as p: x = 16 - 5 * w; p.ball(x, 23 + y, 4.6, (176, 116, 62)); p.line([(x - 3, 24.6 + y), (x, 26 + y), (x + 3, 24.4 + y)], W0, .8)
    return done(s)
def ring_(f):                                            # giant toadstools of a fairy ring: fat white stems, red caps; they sway, hold their breath (4), and puff out gold and violet spores (6)
    T = tau * f / F; q = (0, .1, .2, .5, .9, 1, -.8, -.5, -.2, 0, 0, 0, 0, 0, 0, 0)[f]; v = {6: .5, 7: .85, 8: 1, 9: 1, 10: .9, 11: .75, 12: .5, 13: .25}.get(f, 0); s = deep("Unique", f, mix((166, 214, 160), (240, 226, 190), v), (40, 92, 92), (16, 16), 20); ground(s, 27, L2, L1); R0, R1, R2 = (150, 30, 48), (222, 54, 58), (255, 122, 98)
    def stool(x, y, k, a, m=0):
        P = loc(x, y, k, a); e = 1 + .16 * m; h = 1 - .16 * m
        with obj(s) as p: p.poly(P((-2.6, 0), (-2.2, -10), (2.2, -10), (3, 0)), (244, 236, 214)); p.poly(P((.6, 0), (.8, -10), (2.2, -10), (3, 0)), (200, 184, 170)); p.poly(P((-4, -5.6), (-2, -8.6), (2, -8.6), (4, -5.6), (0, -4.8)), W)
        with obj(s) as p: D = [(11 * e * sin(u), -8.6 - 9.4 * h * cos(u)) for u in (-pi / 2 + pi * i / 14 for i in range(15))]; p.poly(P(*D, (8, -7), (-8, -7)), R1); p.poly(P(*D[1:9], (0, -14.4 * h), (-8, -10)), R2); p.poly(P(*D[10:], (8, -7), (2, -7), (6, -10.4)), R0); p.poly(P((-10.4 * e, -8.4), (10.4 * e, -8.4), (7.4, -6.6), (-7.4, -6.6)), (250, 230, 190)); [p.oval(*P((a_ * e, -8.6 - b * h))[0], r * k, (255, 246, 220), r * k * .86) for a_, b, r in ((-5.6, 4, 1.8), (.4, 6.6, 2), (6, 3.4, 1.7), (-1.6, 2.2, 1.2))]
    stool(6.4, 28, .56, -.12 + .06 * sin(T)); stool(26, 28, .5, .1 + .06 * sin(T + 1)); 
    if v:
        with obj(s) as p: puffs(p, [(16 + d * (6 + 7 * v), 21 - 2 * v + i * 2.4, (3 + 1.6 * (i % 2)) * (.6 + .5 * v)) for d in (-1, 1) for i in range(3)], ((120, 82, 170), (188, 140, 226), (244, 214, 250)))
    stool(16, 28, 1.12, .07 * sin(T), q)
    if v:
        with obj(s) as p: puffs(p, [(16 + a * (.5 + .6 * v), 24 + b - 2 * v, r * (.55 + .5 * v)) for a, b, r in ((-9.4, 0, 3), (-7, 3, 3.2), (7, 3.4, 3.2), (9.4, 0, 3))], ((206, 150, 50), (250, 214, 90), (255, 250, 200)))
        dots(s, [(6 + (i * 7 + f) % 20, 12 + (i * 5 - f) % 14) for i in range(9)], S2)
    return done(s)
def beanstalk(f):                                        # a beanstalk as thick as an arm winds itself up in one breath (0-7), leaves slap open, it stands with its head in a cloud; it turns yellow and sinks (12-15)
    g = key(f, (0, .12), (7, 1), (11, 1), (15, .02)); yel = {12: .4, 13: .8, 14: 1, 15: 1}.get(f, 0); c = [mix(a, b, yel) for a, b in ((L0, (110, 84, 36)), (L1, (176, 140, 50)), (L2, (228, 194, 80)), (L3, (252, 232, 140)))]; s = morning("Unique", f, (255, 252, 236), (128, 186, 232), (18, 10), 23); n = 40; m = max(3, int(n * g)); T = tau * f / 8
    q = [(16 + 5.6 * sin(i * .235) * min(1, i / 5) + .5 * sin(T + i * .3), 31 - i * .72) for i in range(m)]
    for i, v, k in ((6, -1, .78), (20, 1, .84), (33, -1, .7)):       # leaves on the inside of each bend
        if m > i + 1:
            x, y = q[i]
            with obj(s) as p: leaf(p, x + v * 1.4, y, v * (1.2 + .1 * sin(T + i)), k * min(1, (m - i) / 7), (c[1], c[2], c[3]), v)
    with obj(s) as p: band(p, q, 6.6, 4.2, c[1]); band(p, [(x - .9, y - .3) for x, y in q[:-1]], 3.8, 2.2, c[2]); band(p, [(x - 1.7, y - .6) for x, y in q[:-1]], 1.4, .8, c[3])
    if m > 16:
        with obj(s) as p: x, y = q[14]; a = min(1, (m - 15) / 8); P = loc(x + 3.4, y - 1, a, -.5 + .16 * sin(T)); p.poly(P((0, 0), (2.2, 3), (2, 8), (0, 10), (-2, 8), (-2.2, 3)), c[2]); [p.oval(*P((0, b))[0], 1.4 * a, c[3]) for b in (2.8, 5.4, 7.8)]
    if m > 34:
        with obj(s) as p: puffs(p, [(x, 4 + yy, r) for x, yy, r in ((7, 1, 2.6), (12, -.6, 3.2), (17, -1, 3.6), (22, 0, 3), (25, 1.2, 2.4))], ((150, 172, 214), (226, 236, 252), W))
    with obj(s) as p: p.oval(16, 31, 9, W1, 3); p.oval(15.4, 30.4, 7, W2, 1.6)
    return done(s)
def leaf_boat(f):                                        # a golden-red oak leaf as long as a rowing boat carries them in one long swaying glide
    T = tau * f / F; a = .16 * sin(T); y = 1.4 * cos(T); s = morning("Unique", f, (255, 250, 226), (128, 188, 210), (20, 10), 23); A0, A1, A2, A3 = (150, 52, 36), (222, 100, 40), (250, 164, 56), (255, 222, 122); P = loc(16, 23 + y, 1, a)
    with obj(s, False) as p: [p.line([((x - f * 4) % 34 - 1, yy), ((x - f * 4) % 34 + 6, yy)], W, 1) for x, yy in ((3, 8), (20, 13), (12, 28))]
    for i, (x, yy) in enumerate(((26, 9), (9, 11))):
        with obj(s) as p: leaf(p, (x - f * 2 + 14 * i) % 32, yy + 2 * sin(T + i * 2), T + i * 2, .4, (A1, A2, A3))
    with obj(s) as p: p.line(P((-11, -1), (-14, -5), (-12.4, -10)), A0, 2); p.line(P((-11, -1.6), (-13.6, -5)), A2, .8)
    px(s.im, MINI, 11 + 3.4 * a, 7 + y, FC)
    with obj(s) as p:
        q = [(-12, -2.6), (-9.4, -1.8), (-8.6, -4), (-5, -2), (-3, -3.8), (0, -1.6), (3, -3.6), (5, -1.8), (9, -3.8), (10, -2), (14.4, -5.4), (13, 0), (10, 2), (9.4, 5), (5, 4), (3, 6.8), (-1, 4.8), (-4, 6.8), (-6, 3.8), (-9.4, 4), (-10, 1)]; p.poly(P(*q), A1); p.poly(P((-11, -1.6), (0, -.6), (13.4, -4.4), (12, 0), (4, 2), (-6, 1.6)), A2); p.poly(P((-9, -1), (0, 0), (12, -3), (4, .8), (-4, .8)), A3); p.line(P((-11, -1.4), (0, 1.4), (13, -4)), A0, .8); [p.line(P((x, 1), (x - 1.6, 5)), A0, .7) for x in (-5, 0, 4.4, 8)]
    return done(s)
def willow(f):                                           # a weeping willow pours down its curtains all round, light green with silver undersides, moving like water; a gap opens and closes, and they sit inside
    T = tau * f / F; o = .5 - .5 * cos(T); s = sky("Unique", RIM, f, (255, 252, 196), (150, 206, 120), (16, 20), 18); ground(s, 27, L2, L1)
    px(s.im, MINI, 11, 13, FC)
    with obj(s) as p: puffs(p, [(16 + 11 * sin(a), 9 - 6 * cos(a) + 1.4, 4.4) for a in (-1.5, -.9, -.3, .3, .9, 1.5)] + [(16, 7, 5), (9, 7, 4), (23, 7, 4)], (L1, L2, L3))
    for i, (x, r) in enumerate(((13.4, 9), (18.6, 9), (9, 6), (23, 6), (4.6, 2), (27.4, 2))):
        v = -1 if x < 16 else 1; dx = v * r * o; e = 28 + sin(i * 2.4) - .5 * r * o; sw = .9 * sin(T + i * .8); q = bez((x, 8), (x + dx * .7, 14), (x + dx + sw, e), 10)
        with obj(s) as p: band(p, q, 5.6, 4, L1); band(p, [(a - .5, b) for a, b in q[:-1]], 4, 2.6, L2 if v > 0 else L3); [p.poly([(a - 2, b), (a + .2, b + 2.4), (a + .6, b)], (222, 240, 206) if v < 0 else L3) for a, b in q[3:-1:2]]
    return done(s)
# ---------------------------------------------------------------- Ultimate row
def no_autumn(f):                                        # they listen with closed eyes; leaves open on the antlers, the white flowers open, they look up (7), and a falling red leaf turns green in the air
    o = key(f, (1, 0), (7, 1), (11, 1), (15, .05)); look_ = 6 <= f <= 12; T = tau * f / F; s = sky("Ultimate", RIM, f, mix((226, 232, 176), (255, 250, 200), o), mix((124, 120, 88), (70, 150, 96), o), (16, 12), 21)
    rays(s, 16, 15, 20, T / 9, 9, S2, .1 + .3 * o); b = round(-1 * o)
    for v in (-1, 1):
        with obj(s) as p: q = bez((16 + v * 7, 14), (16 + v * 13, 18), (16 + v * (13 + .8 * sin(T + v)), 32), 10); band(p, q, 6, 4, L1); band(p, [(a - .8, c) for a, c in q], 3, 1.6, L2 if v > 0 else L3)
    antlers(s, 16, 10 + b, 1, o)
    with obj(s) as p: p.poly([(4, 31), (8, 25.4), (24, 25.4), (28, 31)], (24, 92, 74)); p.line([(9, 26), (16, 30), (23, 26)], GILT, 1.6)
    r = list(FACE)
    if not look_: 
        for k, v in SHUT.items(): r[k] = v
    px(s.im, r, 6, 10 + b, FC)
    for i, (x, y, z) in enumerate(((7.6, 11.4, 4.2), (24.4, 11.4, 4.2), (16, 8.8, 3.6))):
        with obj(s) as p: bloom(p, x, y + b, z * (.62 + .38 * o), .45 + .55 * o, .3 * i + .2 * o, o > .2)
    u = f / F; x, y = 26 - 5 * sin(T), 4 + 26 * u; g = min(1, max(0, (y - 11) / 6)); y < 29 and (lambda p: (leaf(p, x, y, T * 1.0 + .6, .62, tuple(mix(a, c, g) for a, c in zip(((140, 44, 36), (222, 84, 44), (252, 158, 64)), (L1, L2, L4)))), s.put(p)))(Pen())
    return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def garden(f):                                           # snow on the whole field, and in the middle of it an arbour of white flowers: the gate opens (3-6), and inside it is May
    o = key(f, (1, 0), (6, 1), (12, 1), (15, .05)); T = tau * f / F; s = sky("Ultimate", RIM, f, (206, 222, 250), (104, 130, 196), (16, 8), 22)
    with obj(s) as p: p.oval(5, 29, 8, (176, 194, 232), 6); p.oval(27, 29, 8, (176, 194, 232), 6); p.oval(4.4, 28.4, 6.6, W, 4); p.oval(27.4, 28.4, 6.6, W, 4)
    A = lambda r, top, bot=30: [(16 - r, bot), (16 - r, 14)] + [(16 - r * cos(a), 14 - (14 - top) * sin(a)) for a in (pi * i / 12 for i in range(1, 12))] + [(16 + r, 14), (16 + r, bot)]
    with obj(s) as p: p.poly(A(8, 5.6), mix((86, 104, 116), (134, 214, 246), o)); p.oval(16, 14, 4.4 * o + .01, (255, 226, 96)); p.oval(16, 13.6, 2.8 * o + .01, S2); p.poly([(8, 30), (8, 21.6), (12, 19), (16, 21), (20, 19), (24, 21.6), (24, 30)], mix((70, 92, 98), L2, o)); p.poly([(8, 30), (8, 25), (24, 25), (24, 30)], mix((70, 92, 98), L3, o)); p.poly([(12.4, 30), (15.2, 21.4), (16.8, 21.4), (19.6, 30)], mix((110, 116, 124), (255, 232, 170), o))
    if o > .5: dots(s, [(10, 26), (11, 23), (21, 23), (22, 26)], (240, 84, 120))
    for v in (-1, 1):
        w = 7.4 * (1 - .74 * o); a, b = 16 + v * 7.4, 16 + v * (7.4 - w)
        with obj(s) as p: p.poly([(a, 14), (b, 14 + 1.6 * o), (b, 30), (a, 30)], W1 if v > 0 else W2); [p.line([(a + (b - a) * u, 14), (a + (b - a) * u, 30)], W0, .7) for u in (.33, .66) if o < .5]; p.line([(a, 18), (b, 19)], W0, 1); p.line([(a, 25.6), (b, 26)], W0, 1)
    with obj(s) as p: q = A(9.6, 4); p.line(q, L0, 4.6); p.line(q, L1, 3.8); [p.oval(x + .8 * sin(i * 2.1), y + .8 * cos(i * 2.7), 1.4, (L2, L3)[i % 2]) for i, (x, y) in enumerate(q[1:-1])]; [p.oval(16 + v * 9.6, y, 1.5, L2 if v > 0 else L3) for v in (-1, 1) for y in (18, 22, 27)]
    for i, (x, y, r) in enumerate(((6.4, 24, 2.9), (7, 13, 3.1), (16, 4.8, 3.2), (25, 13, 3.1), (25.6, 24, 2.9))):
        k = min(1, max(.4, o * 1.7 - i * .12))
        with obj(s) as p: bloom(p, x, y, r * (.6 + .4 * k), k, i, k > .6)
    R = random.Random(2); dots(s, [(x + 1.2 * sin(T + x), 4 + (y + 24 * f / F * (1 + i % 2)) % 24) for i, (x, y) in enumerate((R.choice((R.uniform(4, 6), R.uniform(26, 28))), R.uniform(0, 24)) for _ in range(12))], W)
    return done(s)
def hungry(f):                                           # a flytrap as large as a house: honey on the pink cushions, a foe between them; it waits one breath (4) and claps shut (6), chews, swells, spits
    o = (.86, .92, .98, 1, 1.04, .7, 0, .08, 0, .1, 0, .1, .02, .5, .7, .8)[f]; ch = (0, 0, 0, 0, 0, 0, 0, .5, 0, .6, 0, .5, 0, 0, 0, 0)[f]; s = deep("Ultimate", f, (206, 230, 150), (44, 96, 84), (16, 14), 20); P0_, P1_, P2_ = (176, 38, 84), (240, 92, 124), (255, 176, 184); T = tau * f / F; cy = 17 - ch
    with obj(s) as p: q = bez((22, 33), (28, 26), (19, cy + 3), 9); p.line(q, L1, 4.6); p.line([(x - .6, y - .4) for x, y in q], L3, 1.8)
    with obj(s) as p: [p.line(bez((16 + v * 15, 31), (16 + v * 15, 22 + 2 * sin(T)), (16 + v * (9 + 3 * o), 26 + 2 * sin(T + v)), 9), L2, 2.2) for v in (-1, 1)]
    up, lo = 4 + 8 * o, 3.6 + 5 * o
    def pad(d, h, back):                                 # d = -1 upper, 1 lower cushion
        q = [(16 + 12.4 * cos(a), cy + d * h * sin(a) ** .85) for a in (pi * i / 16 for i in range(17))]; return q
    with obj(s) as p: p.poly(pad(-1, up + 2.6, 0), L1); p.poly(pad(-1, up + 2, 0), L2); 
    if o > .3:
        with obj(s) as p: p.poly(pad(-1, up, 0), P0_); p.poly([(16 + (x - 16) * .84, cy - (cy - y) * .86) for x, y in pad(-1, up, 0)], P1_); p.oval(12, cy - up * .5, 3, P2_, up * .22)
        s.paste(foe(16, cy + 8, (232, 176, 70), arms=(2.4, 2.4) if f > 3 else (.7, .7)), 0, -.5)
    with obj(s) as p: [p.poly([(16 + 11.4 * cos(a) - .9, cy - up * .96 * sin(a) ** .85 * (.2 if o < .3 else 1)), (16 + 11.4 * cos(a) + .9, cy - up * .96 * sin(a) ** .85 * (.2 if o < .3 else 1)), (16 + 10.6 * cos(a), cy - up * .96 * sin(a) ** .85 * (.2 if o < .3 else 1) + 4)], (240, 248, 190)) for a in (.3, .75, 1.2, 1.65, 2.1, 2.55, 2.9)]
    with obj(s) as p: p.poly(pad(1, lo + 2.4, 0), L1); p.poly(pad(1, lo + 1.4, 0), L2 if o > .3 else L3); o > .3 and (p.poly([(16 + (x - 16) * .9, cy + (y - cy) * .7) for x, y in pad(1, lo, 0)], P1_), p.poly([(16 + (x - 16) * .9, cy + (y - cy) * .34) for x, y in pad(1, lo, 0)], P0_)); o < .3 and p.oval(11, cy + 4, 4, L4, 1)
    with obj(s) as p: [p.poly([(16 + x - .9, cy + 1.4), (16 + x + .9, cy + 1.4), (16 + x * 1.06, cy - 3.4)], S2) for x in (-11, -7.4, -3.8, 0, 3.8, 7.4, 11)]
    if o < .3: 
        with obj(s) as p: p.poly(pad(-1, up + 1.4 + 3 * ch, 0), L2); p.poly([(16 + (x - 16) * .8, y - .6) for x, y in pad(-1, up + .2, 0)], L3); 
        with obj(s) as p: [p.poly([(16 + x - .9, cy - .6), (16 + x + .9, cy - .6), (16 + x, cy + 4)], (240, 248, 190)) for x in (-9.2, -5.6, -2, 2, 5.6, 9.2)]; [p.poly([(16 + x - .9, cy + 1.6), (16 + x + .9, cy + 1.6), (16 + x, cy - 3)], S2) for x in (-11, -7.4, -3.8, 0, 3.8, 7.4, 11)]
    if o > .5: [(lambda p: (drop(p, 16 + x, cy - up * .4 + ((f * .5 + i * 2) % 5), .7), s.put(p)))(Pen()) for i, x in enumerate((-7.4, 8))]
    if f in (13, 14): dots(s, [(16 + sin(i) * 12, cy - 6 - abs(cos(i)) * 7) for i in range(8)], L4)
    return done(s)
def owl(f):                                              # what looked like leaves on a stump is an owl: the head turns left, much too far right (1-6), two golden eyes open like lamps (7), and everything in their light stands still
    dx = (0, -1.6, -3, -3, 0, 2.4, 3.6, 3, 1, 0, 0, 0, 0, 0, 0, 0)[f]; e = (0, 0, 0, 0, 0, 0, .15, .5, 1, 1, 1, 1, 1, .6, .5, .06)[f]; e2 = e if f != 13 else 0; w = {10: 1, 11: .6}.get(f, 0); s = deep("Ultimate", f, mix((130, 176, 130), (206, 214, 140), e), mix((20, 60, 70), (40, 84, 70), e), (16, 13), 21)
    if e > .6:
        with obj(s, False) as p: [p.poly([(16 + v * 4, 12), (16 + v * 6, 12), (16 + v * 15, 32), (16 + v * 1, 32)], (255, 240, 150)) for v in (-1, 1)]
    with obj(s) as p:
        for v in (-1, 1): p.poly([(16 + v * 5, 15), (16 + v * (11.4 + 3 * w), 17 - 7 * w), (16 + v * (12.4 + 3 * w), 25 - 4 * w), (16 + v * 9, 31), (16, 31)], L1)
        p.oval(16, 25, 8.6, L1, 9)
        for r, y in enumerate((29, 25.6, 22.2)): [p.poly(loc(16 + (i - 2 + .5 * (r % 2)) * 3.6, y, 1, 0)((-1.9, -1.6), (1.9, -1.6), (1.4, 1.2), (0, 2.8), (-1.4, 1.2)), (L2, L3)[(i + r) % 2]) for i in range(5)]
    H = lambda *q: [(16 + dx + a, 12.4 + b) for a, b in q]
    with obj(s) as p: [p.line(H((v * 5, -5), (v * 9, -9.4)), W1, 1.8) or p.line(H((v * 7, -7), (v * 10.4, -6.8)), W1, 1.3) for v in (-1, 1)]
    with obj(s) as p: p.oval(*H((0, 0))[0], 10, L1, 8.6); p.oval(*H((-.4, -.6))[0], 9.2, L2, 7.6); [p.poly(H((a - 1.4, b), (a, b - 2.6), (a + 1.4, b)), L3) for a, b in ((-4, -5.4), (0, -6), (4, -5.4), (-7.4, -2.4), (7.4, -2.4))]
    fx = dx * .8
    with obj(s) as p: G = lambda a, b: (16 + dx + fx + a, 12.8 + b); p.oval(*G(-3.6, 0), 4.4, (232, 222, 178), 5); p.oval(*G(3.6, 0), 4.4, (206, 196, 152), 5); p.poly([G(-6.4, 3), G(6.4, 3), G(0, 7.6)], (232, 222, 178)); p.poly([G(-2, -5), G(2, -5), G(0, -1.4)], L2)
    with obj(s) as p:
        for v, k in ((-1, e), (1, e2)):
            c = G(v * 3.7, 0); p.oval(*c, 2.9, GILT if k > .1 else (180, 168, 126), 2.9 * max(k, .16)); k > .3 and (p.oval(*c, 2.1, (255, 244, 150), 2.1 * k), p.oval(*c, 1.05, K, 1.2 * k), p.rect(c[0] - .9, c[1] - 1, c[0] - .1, c[1] - .2, W))
    with obj(s) as p: p.poly([G(-1.2, 1.6), G(1.2, 1.6), G(0, 5)], (214, 142, 54))
    if e == 1: [glow(s, *G(v * 3.7, 0), 2, (40, 36, 0)) for v in (-1, 1)]
    return done(s)


ICONS = [
    ("oracle_moss_remembers_feet", "Moss Remembers Feet", "Extra", "Passive. A bare footprint in thick moss shines, and flowers come up round it.", moss),
    ("oracle_everyone_within_the_shade", "Everyone Within the Shade", "Extra", "Passive. A fox sleeps rolled up under one great leaf.", shade_),
    ("oracle_deer_know_the_way", "Deer Know the Way", "Extra", "Passive. A deer in full leap.", deer),
    ("oracle_what_the_roots_said", "What the Roots Said", "Unique", "Firstleaf on both palms beats like a heart, light runs down its roots. Six passives and seven attacks.", roots_said),
    ("oracle_two_leaves_open", "Two Leaves Open", "Unique", "Attack. A seedling unfolds two leaves like a roof, sap drips from the tips.", two_leaves),
    ("oracle_an_apple_each", "An Apple Each", "Unique", "Attack. A blossom swells into a golden apple.", apple),
    ("oracle_maple_keys", "Maple Keys", "Unique", "Attack. A giant winged maple key spins down.", keys),
    ("oracle_fairy_ring_after_rain", "Fairy Ring After Rain", "Unique", "Attack. Giant toadstools hold their breath and puff out spores.", ring_),
    ("oracle_beanstalk_in_a_hurry", "Beanstalk in a Hurry", "Unique", "Attack. A beanstalk as thick as a barrel leaps up.", beanstalk),
    ("oracle_one_leaf_carries", "One Leaf Carries", "Unique", "Attack. A golden-red oak leaf carries them like a boat.", leaf_boat),
    ("oracle_under_the_willow", "Under the Willow", "Unique", "Attack. A willow pours its curtains round them.", willow),
    ("oracle_no_autumn_here", "No Autumn Here", "Ultimate", "Their face: antlers and flowers open, they look up, a red leaf turns green in the air. Two passives and three attacks.", no_autumn),
    ("oracle_garden_without_winter", "Garden Without Winter", "Ultimate", "Attack, the big one. Snow outside, and behind the garden gate it is May.", garden),
    ("oracle_something_hungry_grows_here", "Something Hungry Grows Here", "Ultimate", "Attack. A flytrap as large as a house claps shut and chews.", hungry),
    ("oracle_the_owl_already_knows", "The Owl Already Knows", "Ultimate", "Attack. The moss owl turns its head and opens two eyes like lamps.", owl),
]
if __name__ == "__main__": run(HERE, ICONS, "Verdant Oracle")
