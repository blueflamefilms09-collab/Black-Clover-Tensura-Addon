"""Dragonbane Templar icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from ur_tools import *
RIM, GILT, AMB = (88, 176, 108), (236, 184, 72), (255, 176, 40)
G0, G1, G2, G3 = (14, 52, 44), (26, 94, 66), (48, 142, 84), (128, 206, 116)              # dragon scale
E0, E1, E2, E3 = (12, 92, 62), (34, 184, 88), (150, 236, 92), (248, 252, 190)            # dragonfire
B0, B1, B2, B3 = (128, 100, 82), (186, 160, 124), (228, 208, 170), (255, 246, 222)       # old bone
P0, P1, P2 = (150, 142, 172), (214, 210, 224), (252, 250, 246)                           # white plate
O0, O1, O2 = (84, 50, 44), (138, 86, 56), (194, 134, 84)                                 # oak
I0, I1, I2 = (34, 32, 48), (74, 72, 98), (142, 144, 176)                                 # black iron
FIRE = (E0, E1, E2)
STILL = {"templar_every_dragon_but_one": 6, "templar_the_shoulder_bites_first": 5, "templar_the_breath_in_the_box": 8, "templar_trap_for_something_bigger": 8, "templar_roll_call_of_the_order": 8, "templar_along_the_backbone": 4,
         "templar_one_barrel_of_dragon_oil": 7, "templar_the_string_breaks": 4, "templar_the_last_name_on_the_list": 6, "templar_last_dragons_fall": 5, "templar_bolt_for_a_dragon": 6, "templar_every_scale_they_ever_took": 4}
def done(s): return finish(s, GILT)
def gold(kind, f=0, hi=(255, 226, 160), lo=(142, 84, 66), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)      # evening light behind green things
def moss(kind, f=0, hi=(132, 190, 132), lo=(26, 66, 66), mid=(16, 13), R=21): return sky(kind, RIM, f, hi, lo, mid, R)       # green light behind white things
def plus(p, x, y, r, c, w=1.6): p.rect(x - w / 2, y - r, x + w / 2, y + r, c); p.rect(x - r, y - w / 2, x + r, y + w / 2, c)
FACE = [".......nBBBBn.......", "....bBBNBBBBNBBb....", "..bBBBBBBBBBBBBBBd..", ".bBBBBBBBBBBBBBBBdd.", ".bBKKKKBBBBBBKKKKdd.", ".bBKKoKKBBBBKKoKKdd.", ".bBBKKKKBBBBKKKKBdd.", ".dBBBBBBKBBKBBBBBdd.", ".dBBBBBBBBBBBBBBddd.",
        ".dNdNdNdNdNdNdNdNdd.", ".HhNsNsNsNsNsNsNtHh.", ".HhKKKKSSSSSKKKKtHh.", ".HhWYKSSRSSsKYWStHh.", ".HhSSSSRSSSsSSSttHh.", ".HhSSWWWSSsWWWtttHh.", ".HWWWWWWWWWWWWWWWh..", "..WWWWmmmmmmWWWWhh..", "..HWWWWWWWWWWWWWh...", "...HWWWWhWWWhWWh....", ".....WWhWWWhWh......"]
FC = {"B": B2, "b": B3, "d": B1, "n": B1, "N": B3, "K": (40, 26, 34), "o": (110, 70, 50), "H": (206, 208, 226), "h": (150, 150, 182), "S": (206, 146, 110), "s": (170, 108, 86), "t": (150, 92, 76), "W": (246, 244, 250), "Y": AMB, "R": (150, 72, 66), "m": (130, 60, 56)}
MINI = ["..bBBBBd..", ".bBBBBBBd.", "bKKBBBKKBd", "BKKBBBKKdd", "NdNdNdNdNd", "HsKSSSKsth", "HSYSSSYSth", "HWWWWWWWWh", ".WWmmmWWh.", "..WWWWhh.."]
def fin(s, x, y, v, k=1, w=0):                           # one torn wing of the helm: green skin between ribs of bone
    P = loc(x, y, k, w * v, v)
    with obj(s) as p: p.poly(P((0, 3), (2, -5), (8, -8), (7, -4), (8, -1), (5, 0), (5, 3), (2, 5)), G1); p.poly(P((1, 1), (2.6, -4), (7, -7), (5.4, -3), (5, 0), (3, 1)), G2); p.line(P((0, 4), (2, -5), (8, -8)), B2, 1.4); p.line(P((1, 2), (7, -1)), B2, 1); p.oval(*P((8, -8))[0], 1 * k, GILT)
def dragon(s, x, y, k=1, jaw=.3, r=0, sx=1, eye=1, fire=0, t=0, horns=True):        # the head in profile, looking right; jaw = how far the lower jaw hangs
    P = loc(x, y, k, r, sx); J = lambda *q: P(*[(-5 + (a + 5) * cos(jaw) - (b - 1) * sin(jaw), 1 + (a + 5) * sin(jaw) + (b - 1) * cos(jaw)) for a, b in q])
    if horns:
        with obj(s) as p: p.poly(P((-3, -5), (-9, -9.6), (-14, -9), (-10, -6), (-7, -2)), B2); p.poly(P((-6, -1), (-11, -2), (-14.6, 0), (-10, 1.6), (-6, 2)), B1)
    with obj(s) as p:
        p.poly(J((-7, 0), (0, 2), (8, 1.4), (10.6, 2), (10, 4), (4, 5.6), (-3, 6)), G1); p.poly(J((-5, 4), (9, 3), (4, 5.6), (-3, 6)), G0); p.poly(J((-3, 1.6), (9, 1.4), (8, 2.4), (-2, 2.8)), (176, 60, 70)); [p.poly(J((a, 2), (a + 1.7, 2), (a + .9, -1.2)), B3) for a in (1.4, 4, 6.8)]
    if fire: glow(s, *P((4, 3))[0], 4 * k, (20, 60, 16), fire)
    with obj(s) as p:
        p.poly(P((-8, 2), (-8.4, -3), (-5, -6.6), (0, -6), (3, -4), (8, -4.4), (11, -2.4), (11.6, 1), (8, 1.8), (2, 1.6), (-4, 3)), G2); p.poly(P((-8, -1), (-5, -6), (0, -5.6), (3, -3.6), (8, -4), (10.4, -2.6), (4, -2), (-2, -3)), G3); p.poly(P((-8, 2), (-7, 0), (2, 0), (11, .4), (8, 1.8), (2, 1.6), (-4, 3)), G1)
        [p.poly(P((a, 1), (a + 1.9, 1), (a + 1, 4)), B3) for a in (1.4, 4.6, 8)]; p.oval(*P((9.4, -2))[0], .7 * k, G0)
        e = P((-3.4, -3.4), (-.6, -4), (1, -1.6), (-2.4, -1)); p.poly(e, G0) if eye < .3 else p.poly(e, AMB); eye >= .3 and p.rect(*[v - .5 * k for v in P((-1, -2.4))[0]], *[v + .7 * k for v in P((-1, -2.4))[0]], K)


# ---------------------------------------------------------------- Extra: still
def thicker(f):                                          # his breastplate: a gold star, and three long claw scars that did not go through
    s = moss("Extra", hi=(120, 184, 122), lo=(20, 60, 58))
    with obj(s) as p: [(p.oval(16 + v * 9.4, 10.6, 4.8, P1 if v < 0 else P0, 5), p.oval(16 + v * 9.8, 9.6, 3.4, P2 if v < 0 else P1, 3.2), p.poly([(16 + v * 7, 13.6), (16 + v * 14.2, 12.4), (16 + v * 13.6, 16), (16 + v * 7.6, 17)], GILT)) for v in (-1, 1)]
    with obj(s) as p:
        q = [(8.6, 6), (11.4, 5), (13, 8.4), (19, 8.4), (20.6, 5), (23.4, 6), (24.8, 15), (22.6, 28), (9.4, 28), (7.2, 15)]; p.poly(q, P1); p.poly([(8.6, 6), (11.4, 5), (13, 8.4), (14.6, 8.4), (13, 28), (9.4, 28), (7.2, 15)], P2); p.poly([(21.4, 5.4), (23.4, 6), (24.8, 15), (22.6, 28), (20, 28), (22, 16)], P0)
        p.line([(8.8, 6), (11.4, 5.4), (13, 8.8), (19, 8.8), (20.6, 5.4), (23.2, 6)], GILT, 1.9); p.poly([(8.7, 25), (23.3, 25), (22.6, 28), (9.4, 28)], O1); p.rect(13.6, 24.4, 18.4, 28, GILT, .5)
    with obj(s, False) as p:
        p.star(16, 14.6, 5, GILT, n=4, inner=.42); p.rect(15.2, 13.8, 16.8, 15.4, W)
        for x in (10, 14.6, 19.2): p.poly([(x + 3.4, 15.6), (x + 4.4, 16.4), (x + .8, 24), (x - 1, 24.2), (x + .6, 19)], (70, 62, 96)); p.line([(x + 4.2, 17), (x + 1.4, 23.4)], W, .5)
    return done(s)
def lair(f):                                             # the mouth of a cave with teeth of stone; the whole hole is one amber eye
    s = sky("Extra", RIM, 0, (92, 66, 72), (30, 22, 38), (16, 16), 16)
    with obj(s) as p: p.oval(16, 17, 12.6, G0, 9); p.oval(16, 17, 11.8, G1, 7.6); p.poly([(5, 17.6), (10, 12), (16, 10.4), (22, 12), (27, 17.6), (22, 22.4), (16, 23.6), (10, 22.4)], (170, 92, 24)); p.oval(16, 17, 8, AMB, 6.2); p.oval(16, 17, 5.4, (255, 226, 110), 5.4)
    with obj(s) as p: p.poly([(16, 10.6), (18, 17), (16, 23.4), (14, 17)], (26, 14, 26))
    with obj(s, False) as p: p.oval(12.6, 13.8, 1.3, W)
    R0, R1, R2 = (88, 84, 92), (142, 136, 136), (204, 194, 178)
    with obj(s) as p:
        p.poly([(0, 0), (32, 0), (32, 32), (26, 32), (29, 24), (28.6, 14), (25.6, 9), (24, 14.4), (21.4, 8), (18.6, 6.6), (17, 11), (14.6, 6.4), (11, 7.4), (9, 14), (7, 9.4), (3.6, 15), (3.6, 24), (6, 32), (0, 32)], R1); p.poly([(0, 26), (5, 25), (7, 20.6), (9.4, 26), (13, 27), (15.4, 23.6), (18, 27), (22.6, 26.4), (25, 20.4), (27, 25), (32, 26), (32, 32), (0, 32)], R0)
        p.poly([(0, 0), (32, 0), (32, 5), (24, 7), (20, 5), (12, 5), (6, 8), (3, 13), (0, 14)], R2); [p.poly([(x, 5), (x + 1.6, 6), (x + .8, y)], R2) for x, y in ((8, 12), (15.6, 10), (22.6, 12))]
    return done(s)
BATH = {**{k: v for k, v in FC.items()}}
def bathed(f):                                           # an old tub full of dragon blood, a fire under it, and he sits in it with his helm on
    s = gold("Extra", hi=(255, 232, 178), lo=(150, 92, 80), mid=(16, 8))
    with obj(s) as p: [flame(p, x, 30, h, 6, x * .1, ((206, 62, 34), (255, 150, 44), (255, 230, 130))) for x, h in ((7, 8), (12.4, 9.4), (19.4, 9.4), (25, 8))]
    with obj(s) as p: p.oval(16, 16, 11.6, O1, 3.6); p.oval(16, 16.4, 10.2, (150, 24, 40), 2.7)
    fin(s, 10.6, 9, -1, .62); fin(s, 21.4, 9, 1, .62); px(s.im, MINI, 11, 5, FC)
    with obj(s) as p: p.oval(16, 17.2, 9.8, (206, 40, 48), 2); p.oval(14, 16.8, 5, (240, 90, 80), .9)
    with obj(s) as p:
        p.poly([(4.4, 16.4), (9, 19), (16, 20), (23, 19), (27.6, 16.4), (25.4, 25), (21, 26.6), (11, 26.6), (6.6, 25)], O1); [p.line([(x, 18.6), (x + (16 - x) * .12, 26)], O0, .9) for x in (8.6, 12.4, 16, 19.6, 23.4)]; p.poly([(4.6, 17), (9, 19.6), (13, 20.2), (13, 26.6), (11, 26.6), (6.6, 25)], O2); [p.line([(x, 19.4), (x + (16 - x) * .12, 26)], O1, .9) for x in (8.6, 11.6)]
        p.line([(5.4, 20.6), (10, 23), (22, 23), (26.6, 20.6)], GILT, 1.5); p.poly([(19, 18.8), (22, 18.6), (21.4, 23), (20.4, 25), (19.6, 22)], (206, 40, 48))
    return done(s)


# ---------------------------------------------------------------- Unique row
def every_dragon(f):                                     # his face under the skull; the green head on his shoulder sleeps, opens the amber eye (4), shows its teeth, and he only looks at it
    e = 1 if 3 <= f <= 12 else 0; j = key(f, (3, 0), (6, .5), (9, .12), (11, .42), (14, 0)); s = gold("Unique", f, mid=(18, 10)); b = round(key(f, (0, 0), (8, 1))); w = .1 * sin(tau * s.t)
    fin(s, 9, 9 + b, -1, .8, w); fin(s, 25, 9 + b, 1, .8, w)
    with obj(s) as p: p.poly([(3, 30), (5, 25), (12, 22), (24, 22), (28, 25), (30, 30)], P1); p.poly([(20, 22), (24, 22), (28, 25), (30, 30), (23, 30)], P0); p.line([(13, 26), (17, 28.4), (22, 26)], GILT, 1.6)
    r = FACE if e == 0 else FACE[:12] + [".HhYKWSSRSSsYKWStHh."] + FACE[13:]; px(s.im, r, 7, 4 + b, FC); dragon(s, 8.4, 23.6, .74, j, -.12 - .3 * j, 1, e, 0, 0, True); return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def bites(f):                                            # the green head as big as an ox: draws back with open jaws (4), snaps shut (7), fire squirts out between the teeth
    x = key(f, (0, 12), (4, 9.6), (7, 18), (10, 17.6), (14, 12.6)); j = {0: .2, 1: .4, 2: .66, 3: .85, 4: .95, 5: .9, 6: .5, 7: 0, 8: 0, 9: .04, 10: 0, 11: .14, 12: .06, 13: .04, 14: .06, 15: .12}[f]; r = key(f, (0, 0), (4, -.42), (7, .08), (12, .04)); y = key(f, (0, 16), (4, 18), (7, 15.4), (12, 16)); s = gold("Unique", f)
    with obj(s) as p:
        q = bez((2, 31), (0, 20), (x - 6, y + 1), 10); p.line(q, G0, 11); p.line(q, G1, 9); [p.oval(u - .5, v - .5, 2, G2) for u, v in q[1::2]]; p.line([(u - 3.4, v - 2) for u, v in q[3:]], B2, 1.4)
    if 7 <= f <= 11:
        u = (f - 6) / 5
        with obj(s) as p: [(p.oval(x + dx * (1 + .5 * u), y + dy * (1 + .7 * u) + 2, 4.4 * (1.15 - u), E1), p.oval(x + dx * (1 + .5 * u), y + dy * (1 + .7 * u) + 1.8, 2.8 * (1.15 - u), E2), p.oval(x + dx * (1 + .4 * u), y + dy * (1 + .6 * u) + 1.4, 1.3 * (1.15 - u), E3)) for dx, dy in ((9, 6), (4, 8), (11, -1.6), (-1, 7.4))]
    if 2 <= f <= 6:
        with obj(s) as p: P = loc(x - 3, y + 2, 1, r + j * .5); [p.poly(P((0, -3), (7, -3.6 * k), (12.4 * k, -.4), (7, 3.4 * k), (0, 3)), c) for c, k in ((E1, 1), (E2, .72), (E3, .4))]
    dragon(s, x, y, 1.14, j, r, 1, 1); return done(s)
def box(f):                                              # an iron-bound chest rattles, green light in every crack (0-3); the lid flies up (4) and a river of dragonfire as thick as a tree comes out
    o = (0, 0, .06, .1, .8, 1.15, 1.2, 1.2, 1.2, 1.16, 1.1, .9, .5, .1, 0, 0)[f]; v = (0, 0, 0, 0, .55, .9, 1, 1, 1, 1, .85, .5, .16, 0, 0, 0)[f]; j = (0, 1, -1, 1, 0, -1, -1, -1, -1, -1, 0, 0, 0, 0, 0, 0)[f] * .5; s = gold("Unique", f, mix((226, 196, 160), (244, 248, 178), v), mix((108, 66, 72), (60, 92, 84), v), (18, 12)); x = 4.6 + j
    with obj(s) as p: P = loc(x + 1.4, 16.6, 1, -o); p.poly(P((0, 0), (15, 0), (15, -3), (13, -6), (2, -6), (0, -3)), O1); p.poly(P((0, -3), (2, -6), (13, -6), (15, -3)), O2); [p.poly(P((a, 0), (a + 2, 0), (a + 2, -6), (a, -6)), I1) for a in (1.4, 11)]; p.line(P((0, -.4), (15, -.4)), I1, 1.4)
    if v:
        with obj(s) as p:
            for c, k in ((E0, 1), (E1, .8), (E2, .52), (E3, .24)): q = bez((10 + j, 17), (15, 5), (11 + 19 * v, 7 - 1 * v), 14); q = [(a, b + .9 * sin(i * .9 - tau * s.t * 3)) for i, (a, b) in enumerate(q)]; band(p, q, 7.6 * k, 13 * k * v, c)
            for i in range(4): u = (i / 4 + s.t * 2) % 1; X = 14 + 15 * u * v; Y = 13.4 - 2 * u + 3 * u; p.oval(X, Y, 1.9 * (1 - u * .4), E1); p.oval(X - .3, Y - .4, 1.1 * (1 - u * .4), E3)
    with obj(s) as p:
        p.rect(x, 17, x + 17, 28, O1, .8); p.rect(x, 17, x + 17, 20, O2, .8); [p.line([(x + 1, y), (x + 16, y)], O0, .8) for y in (20.4, 24.4)]; [(p.rect(x + a, 16.6, x + a + 2.4, 28.2, I1, .4), p.rect(x + a, 16.6, x + a + 1, 28.2, I2, .3)) for a in (1.6, 12.8)]; p.rect(x, 16.2, x + 17, 17.8, I1, .4); p.rect(x + 6, 18, x + 11, 23.6, GILT, 1); p.oval(x + 8.5, 20, 1.1, I0); p.rect(x + 8, 20, x + 9, 22.4, I0)
    if not v: dots(s, [(x + 5, 20), (x + 11.6, 20), (x + 5, 24), (x + 12, 24)] + [(x + a, 16) for a in range(1, 17, 2 if f % 2 else 1)], E2)
    elif v < .3 or v == 1: glow(s, x + 9, 16, 3, (20, 50, 14))
    return done(s)
def trap(f):                                             # an iron jaw trap, teeth as long as an arm: open round a foe (0-4), slams shut (5), shakes, lets go
    o = (.74, .74, .75, .76, .82, .2, .1, .16, .1, .13, .1, .1, .2, .45, .66, .72)[f]; j = (0, 0, 0, 0, 0, 0, .6, -.6, .5, -.4, .2, 0, 0, 0, 0, 0)[f]; s = moss("Unique", f, (206, 220, 150), (62, 92, 72), (16, 12)); ground(s, 26, (150, 120, 72), (98, 74, 58))
    s.paste(foe(16 + j, 27, (236, 104, 88), arms=(.6, .6) if f < 5 else (2.6, 2.6), hurt=.6 if f == 5 else 0))
    for v in (-1, 1):
        P = loc(16 + j, 27, 1, o * v, v); q = P(*[(1 + 9.4 * sin(pi * u) ** .8 + 1.2 * u, -21 * u) for u in (i / 12 for i in range(13))])
        with obj(s) as p: [p.poly(P((9.6 * sin(pi * u) ** .8 + 1.8 * u, -21 * u - 1.7), (9.6 * sin(pi * u) ** .8 + 1.8 * u, -21 * u + 1.7), (9.6 * sin(pi * u) ** .8 - 4.4 + 1.6 * u, -21 * u)), P2 if v < 0 else P1) for u in ((.2, .38, .56, .74, .9) if v < 0 else (.29, .47, .65, .82))]
        with obj(s) as p: p.line(q, I0, 3.6); p.line([(a - .3, b - .3) for a, b in q], I1, 2.4); p.line([(a - .8, b - .8) for a, b in q[2:-1]], I2, .9)
    with obj(s) as p: p.rect(8, 25, 24, 28.6, I1, 1); p.rect(8, 25, 24, 26.2, I2, .6); p.oval(16, 26.6, 2.4, GILT); p.oval(16, 26.6, 1.1, I0)
    if f in (5, 6): dots(s, [(16 + v * (3 + i * 2 + f - 5), 6 + i * 3 - (f - 5)) for v in (-1, 1) for i in range(4)], (255, 226, 120))
    return done(s)
GHOST = ["....WWWWww....", "..WWWWWWwwww..", ".WWWWWGWwwwww.", ".WWWWWGWwwwwg.", "WWWWWWGWwwwwgg", "WWWWWWGWwwwwgg", "KKKKKKGKKKKKKg", "KEEKKKGKKKEEKg", "KKKKKKGKKKKKKg", "WWWWWWGWwwwwgg", "WWKWWKGWKwwKgg", ".WWKWWGWwKwwg.", ".WWWWWGWwwwgg.", "..WWWWWwwwgg.."]
def roll_call(f):                                        # a knight of the order steps out of the mist, taller than life; the shields come together edge to edge with one knock (6), and a line of gold runs along the seam
    y = round(key(f, (0, 15), (5, 0), (12, 0), (15, 13))); g = key(f, (1, 9), (5, 5), (6, 0), (12, 0), (14, 7)); s = moss("Unique", f, (150, 206, 150), (24, 66, 70), (16, 10)); a = key(f, (0, .35), (5, .96), (12, .96), (15, .4)); L = Lay(); GC = {"W": (226, 246, 226), "w": (178, 214, 192), "g": (112, 160, 152), "G": GILT, "K": (16, 36, 44), "E": E2}
    px(L.im, GHOST, 9, 3, GC); s.paste(L.im, 0, y, a)
    def kite(x, y, w): return [(x - w, y - 7), (x, y - 8.4), (x + w, y - 7), (x + w, y + 2), (x + w * .5, y + 8), (x, y + 12), (x - w * .5, y + 8), (x - w, y + 2)]
    for v in (-1, 1):
        with obj(s) as p: X = 16 + v * (10.4 + g); p.poly(kite(X, 24 + y * .6, 4.4), GILT); p.poly(kite(X, 24.4 + y * .6, 3.2), P0); plus(p, X, 23.4 + y * .6, 3.4, G1, 1.8)
    with obj(s) as p: X, Y = 16, 24 + y * .7; p.poly(kite(X, Y, 6.4), GILT); p.poly(kite(X, Y + .3, 5), P2); p.poly([(X, Y - 8), (X + 5, Y - 6.7), (X + 5, Y + 2), (X + 2.5, Y + 8), (X, Y + 11)], P1); plus(p, X, Y - 1, 4.8, G1, 2.6); plus(p, X - .3, Y - 1.4, 4.2, G2, 1.2)
    if f == 6: glow(s, 9.6, 20, 3, (90, 74, 20)); glow(s, 22.4, 20, 3, (90, 74, 20))
    if 6 <= f <= 11: u = (f - 6) / 5; dots(s, [(16 + v * 6.6, 28 - i) for v in (-1, 1) for i in range(int(12 * u) + 1)], (255, 236, 130))
    with obj(s, False) as p: [p.oval(4 + i * 5 + 1.6 * sin(tau * s.t + i), 30, 3.6, (178, 222, 190), 2) for i in range(6)]
    return done(s)
RUN = ["..bBBBB.", ".bBKBBKd", ".NdNdNdN", ".HSKSSK.", ".HWWWWW.", "GGPWWPg.", "GGPPPPg.", "GGOOOO..", ".GP..Pg.", ".gg...g."]
def backbone(f):                                         # the bare bones of a buried dragon come up and dive again, skull first; he rides along on the neck
    s = gold("Unique", f, (255, 226, 160), (164, 110, 82), (12, 8)); T = tau * s.t; b = 1.3 * sin(T); r = .1 * sin(T + .6)
    q = bez((-3, 33), (7, -1 + b), (22, 17 + b), 26); V = [q[int((i + .999 - (1 - s.t)) * 4)] for i in range(0, 6)]
    with obj(s) as p: [p.line([(x + .4, y), (x + 2.6, y + 4), (x + 1.6, y + 8)], B1, 1.5) for x, y in V[1:]]
    for x, y in V:
        with obj(s) as p: p.poly([(x - 1.8, y), (x + 1.4, y - 1), (x - 3, y - 6)], B1); p.oval(x, y, 2.5, B2, 2.7); p.oval(x - .5, y - .8, 1.5, B3, 1.5)
    P = loc(21.6, 19.4 + b, 1, .5 + r)
    with obj(s) as p: p.poly(P((-4, -4), (-9, -9), (-12, -8.6), (-7, -3)), B1); p.poly(P((-3, 3), (7, 5), (8, 7.4), (1, 7.4), (-4, 5.4)), B1); [p.poly(P((a, 5.6), (a + 1.8, 5.8), (a + 1, 3)), B3) for a in (0, 3, 5.6)]
    with obj(s) as p: p.poly(P((-6, 2), (-6.4, -3), (-2, -6), (3, -4), (9, -2.4), (10, 1), (4, 2.6), (-2, 3)), B2); p.poly(P((-6, -1), (-2, -5.6), (3, -3.6), (9, -2.2), (4, -1.4)), B3); [p.poly(P((a, 1.6), (a + 1.9, 1.4), (a + 1, 4.4)), B3) for a in (2, 4.6, 7.2)]
    with obj(s, False) as p: p.oval(*P((-1.4, -1.6))[0], 2, (40, 26, 34), 1.7); p.oval(*P((-1, -1.6))[0], .8, E2); p.oval(*P((7.6, -.6))[0], .7, (40, 26, 34))
    y = round(b)
    with obj(s) as p: p.line([(9, 9 + y), (6, 10 + y), (1, 7 + y + sin(T * 2))], G2, 2.6); p.line([(8, 8.4 + y), (5, 9.2 + y), (1, 6.2 + y + sin(T * 2))], G3, .9)
    px(s.im, RUN, 7, 5 + y, {**FC, "G": G2, "g": G0, "P": P2, "O": O1})
    with obj(s) as p: p.poly([(0, 27), (8, 25.4), (16, 27.4), (22, 27), (28, 24), (32, 24), (32, 32), (0, 32)], (122, 84, 60)); p.poly([(0, 27), (8, 25.4), (16, 27.4), (22, 27), (28, 24), (32, 24), (28, 25.4), (22, 28.4), (16, 28.6), (8, 26.8), (0, 28.4)], (196, 148, 96))
    f % 4 < 2 and dots(s, [(24, 23), (27, 21), (3, 24)], (150, 104, 72)); return done(s)
def barrel(f):                                           # one barrel, burnt dragon mark: thumps down (1), the scaled sword splits it (5), and the oil goes up in a crown of green fire
    y = (-5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -28, -22, -13)[f]; o = (0, 0, 0, 0, 0, .16, .42, .6, .72, .82, .95, 1.1, 1.4, 0, 0, 0)[f]; v = (0, 0, 0, 0, 0, .35, .7, .95, 1, .95, .85, .65, .35, .1, 0, 0)[f]; s = gold("Unique", f, mix((255, 226, 160), (240, 246, 190), min(1, v)), mix((132, 80, 66), (72, 84, 80), min(1, v)), (16, 14)); ground(s, 27, (156, 116, 72), (100, 70, 58))
    if v:
        with obj(s) as p: [flame(p, 16 + x, 29, h * v, w, s.t * 2 + x * .13, FIRE) for x, h, w in ((-9.6, 13, 6), (9.6, 13, 6), (-4.6, 21, 8), (4.6, 21, 8), (0, 25, 9))]
        with obj(s, False) as p: [flame(p, 16 + x, 29, h * v, w, s.t * 2 + x * .2, (E2, E3, W)) for x, h, w in ((-3.6, 12, 5), (3.6, 12, 5), (0, 17, 6))]
    if f != 12:
        for v_ in (-1, 1):
            P = loc(16 + v_ * 5.6 * o, 27.4 + y + o * o, 1, v_ * .62 * o, v_); a = v_ > 0; c0, c1, c2 = (O1, O0, O2) if a else (O2, O1, (232, 178, 120))
            with obj(s) as p:
                p.poly(P((0, -19), (6, -18.6), (8.4, -14), (9.2, -9.4), (8.4, -4.6), (6.4, 0), (0, 0)), c0); p.poly(P((5, -18.6), (6, -18.6), (8.4, -14), (9.2, -9.4), (8.4, -4.6), (6.4, 0), (5, 0), (6.6, -9.4)), c1); p.line(P((3.2, -18), (4, -9.4), (3.2, 0)), c1, .8); not a and p.line(P((1.4, -18), (1.4, 0)), c2, .9)
                [p.poly(P((0, b - 1.1), (w, b - 1.1), (w, b + 1.1), (0, b + 1.1)), I1 if a else I2) for b, w in ((-15.4, 8), (-3.6, 8))]; p.poly(P((0, -12.4), (3.4, -13), (2, -10.4), (3.8, -9), (1.6, -8), (0, -5.8)), (70, 36, 34))
    if f in (2, 3, 4, 5, 6):
        h = {2: -13, 3: -9, 4: -5, 5: 9, 6: 5}[f]
        with obj(s) as p: P = loc(16, h, 1); p.poly(P((-2, -8), (2, -8), (2.2, 9), (0, 15), (-2.2, 9)), G2); p.poly(P((0, -8), (2, -8), (2.2, 9), (0, 15)), G1); [p.poly(P((v * 2, a), (v * 4.6, a + 2), (v * 2, a + 3)), B3) for v in (-1, 1) for a in (-6, -1, 4)]
    if f == 5: glow(s, 16, 14, 5, (70, 90, 30))
    return done(s)
def tooth(s, x, y, k, r=0):                              # one dragon tooth in its gold cap
    P = loc(x, y, k, r)
    with obj(s) as p: p.poly(P((-3.4, 0), (3.4, 0), (3, 5), (1.2, 10.6), (-1.6, 14.6), (-2.6, 9), (-3.4, 4)), B2); p.poly(P((-3.4, 0), (-.4, 0), (-.6, 6), (-1.6, 14.6), (-2.6, 9), (-3.4, 4)), B3); p.poly(P((1.4, 0), (3.4, 0), (3, 5), (1.2, 10.6), (-1.2, 14), (1, 6)), B1); p.poly(P((-3.8, -2.4), (3.8, -2.4), (4, 1.6), (0, 3), (-4, 1.6)), GILT); p.poly(P((-3.8, -2.4), (0, -2.4), (0, 1), (-4, 1)), lit(GILT, .55)); p.oval(*P((0, -3.4))[0], 1.5 * k, GILT)
def string(f):                                           # the necklace of dragon teeth: pulled (1-5), the leather creaks, tears (6), and the teeth shoot off with green tails
    pull = (0, .2, .5, .8, 1.1, 1.3)[f] if f < 6 else 0; up = 0 if f < 6 else 0; s = gold("Unique", f, (255, 232, 176), (136, 78, 66), (16, 10)); w = .1 * sin(tau * f / 6) if f < 6 else 0
    T = [(16, 14 + pull, 1, w), (6.6, 9.4 + pull * .4, .7, .22 + w), (25.4, 9.4 + pull * .4, .7, -.22 + w)]
    if f < 6:
        with obj(s) as p: q = [(2, 2), (6.6, 6.4 + pull * .4), (11, 9 + pull), (16, 10 + pull), (21, 9 + pull), (25.4, 6.4 + pull * .4), (30, 2)]; p.line(q, O0, 1.7); p.line([(a, b - .3) for a, b in q], O2, .8)
        [tooth(s, *t) for t in (T[1], T[2], T[0])]
        for x, y in ((11.2, 8.8 + pull), (20.8, 8.8 + pull)):
            with obj(s) as p: p.ball(x, y, 2, E1)
        if f == 5: glow(s, 11, 9.6, 3, (90, 80, 40))
    elif f < 12:
        u = (f - 5) / 6
        for (x, y, k, r), (dx, dy, dr) in zip((T[1], T[2], T[0]), ((-5, 14, -.9), (11, 6, -1.5), (3, 16, -.5))):
            X, Y = x + dx * u * 1.2, y + dy * u * 1.5 - 5 * sin(pi * min(1, u)); 
            with obj(s) as p: q = bez((x, y), ((x + X) / 2, y - 4), (X, Y), 8); band(p, q, .6, 4 * k * (1.2 - u), E1); band(p, q[3:], .4, 2 * k * (1.2 - u), E3)
            tooth(s, X, Y, k, r + dr * u)
        with obj(s) as p: [p.line([(2 if v < 0 else 30, 2), (16 + v * (10 - 2 * u), 6 + 3 * u), (16 + v * (7 + 4 * u), 10 + 5 * u)], O1, 1.6) for v in (-1, 1)]
        for i, v in enumerate((-1, 1)):
            with obj(s) as p: p.ball(16 + v * (4 + 6 * u), 9 - 10 * u + 24 * u * u, 1.8, E1)
    else:
        d = (15 - f) * 5 + 2; [tooth(s, x, y - d, k, r) for x, y, k, r in (T[1], T[2], T[0])]
        with obj(s) as p: q = [(2, 2 - d), (6.6, 6.4 - d), (11, 9 - d), (16, 10 - d), (21, 9 - d), (25.4, 6.4 - d), (30, 2 - d)]; p.line(q, O0, 1.7); p.line([(a, b - .3) for a, b in q], O2, .8)
    return done(s)


# ---------------------------------------------------------------- Ultimate row
def last_name(f):                                        # Wyrmspine stands upright in front of the last lair: the amber eye in the guard opens (3), green fire climbs on both sides, and behind it two wings unfold
    e = key(f, (0, .06), (3, 1), (11, 1), (14, .06)); w = key(f, (0, .1), (6, 1), (10, 1), (14, .15)); v = key(f, (1, .4), (6, 1), (11, .9), (15, .4)); s = gold("Ultimate", f, mix((255, 214, 140), (255, 240, 180), w), mix((140, 78, 66), (128, 66, 66), w), (16, 13), 20)
    for d in (-1, 1):
        with obj(s) as p: P = loc(16, 20, 1, .5 - .5 * w, d); p.poly(P((1, 2), (3, -10), (8, -15.6), (13.4, -11), (12.4, -7), (10.4, -8.6), (9, -4), (6.6, -6), (5, 0)), G1); p.poly(P((3.4, -8), (8, -14), (9, -9), (6, -7)), G2); p.line(P((2, 0), (3, -10), (8, -15.6), (13.4, -11)), G0, 1.3); p.line(P((8, -15.6), (9, -4)), G0, .9)
    with obj(s) as p: [flame(p, 16 + x, 31, h * v, a, s.t * 2 + x * .17, (E1, E2, E3)) for x, h, a in ((-10, 9, 6), (10, 9, 6), (-6.4, 13, 7), (6.4, 13, 7))]
    with obj(s) as p: [p.poly([(16 + d * 3, a), (16 + d * 7.6, a + 1.2), (16 + d * 3, a + 3.4)], B3 if d < 0 else B2) for d in (-1, 1) for a in (15.4, 19.6, 23.8)]
    with obj(s) as p: p.poly([(12, 12), (20, 12), (19.6, 27), (16, 32), (12.4, 27)], G2); p.poly([(12, 12), (14, 12), (14.2, 29), (12.4, 27)], G3); p.poly([(18.4, 12), (20, 12), (19.6, 27), (17.8, 29.6)], G1); [p.poly([(16 + a - 1.9, b), (16 + a + 1.9, b), (16 + a, b + 2.6)], G1) for b, a in ((15.4, -1), (18, 1), (20.6, -1), (23.2, 1), (25.8, -1))]
    with obj(s) as p: p.rect(14.4, 3, 17.6, 9, O1, .6); [p.line([(14.4, b), (17.6, b - .8)], O2, .8) for b in (5.4, 7.4)]; p.oval(16, 4.4, 2.3, GILT); p.oval(15.4, 3.8, 1, W)
    with obj(s) as p:
        for d in (-1, 1): P = loc(16, 11.4, 1, 0, d); p.poly(P((2, -2.4), (6, -1.6), (9, -4.4), (9.4, -8), (11.6, -4), (10, .6), (6, 2.8), (2, 2.4)), B2 if d < 0 else B1); p.line(P((3, -1.4), (6.6, -.6), (9.6, -3.4)), B3, .8)
        p.oval(16, 11.4, 4.4, GILT); p.oval(15.6, 11, 3.6, lit(GILT, .4)); p.oval(16, 11.4, 3.2, (60, 34, 30)); p.oval(16, 11.4, 3, AMB, 2.8 * e + .2)
    with obj(s, False) as p: e > .5 and (p.oval(16, 11.4, 1.6, (255, 236, 130), 2.2 * e), p.rect(15.5, 9.2, 16.5, 13.6, K, .4))
    e > .8 and glow(s, 16, 11, 2, (40, 22, 0)); return done(s)
# ---------------------------------------------------------------- the three attacks of the Ultimate
def wyrm(s, x, y, k, r, t=0, w=1, jaw=.4):               # the last dragon coming down head first, seen from the front: w = how far the wings trail up behind it
    L = Lay(); P = loc(x, y, k, r); fl = .8 * sin(tau * t)
    with obj(L) as p: q = P(*bez((0, -4), (4, -8), (-2 + fl, -12), 10)); band(p, q, 4, 1.4, G1); [p.poly([(a - .6, b - 1.4), (a - 2.6, b - .2), (a - .4, b + .8)], B2) for a, b in q[3:9:2]]
    for d in (-1, 1):
        X = loc(x, y, k, r + d * .5 * (1 - w), d)
        with obj(L) as p: p.poly(X((1, 0), (4, -6), (9, -10 + fl), (14.6, -5 + fl), (12.6, -4), (13, 1.4), (9.8, -1), (8.6, 4), (6, 1.4), (3, 5)), G1); p.poly(X((3, -1), (8.6, -8.4 + fl), (12, -4.6), (9, -2), (6, 0)), G2); p.line(X((1, -1), (4, -6), (9, -10 + fl), (14.6, -5 + fl)), G3 if d < 0 else G2, 1.5); [p.line(X((9, -10 + fl), q), G0, 1) for q in ((13, 1.4), (8.6, 4))]
    with obj(L) as p: p.oval(*P((0, -1))[0], 4.2 * k, G1, 5 * k); p.oval(*P((-.5, -1.4))[0], 3.2 * k, G2, 4 * k); [p.poly(P((-1.2, a), (1.2, a), (0, a + 2.4)), B2) for a in (-5, -2)]
    with obj(L) as p: [p.poly(P((d * 2, 5), (d * 6, 1), (d * 9, 2), (d * 8.4, 3.4), (d * 4.6, 8)), B3 if d < 0 else B2) for d in (-1, 1)]
    with obj(L) as p: p.poly(P((-3.8, 3), (3.8, 3), (5.4, 7.4), (3.6, 11), (2.8, 15), (-2.8, 15), (-3.6, 11), (-5.4, 7.4)), G2); p.poly(P((-3.8, 3), (0, 3), (-.8, 10), (-1.4, 15), (-2.8, 15), (-3.6, 11), (-5.4, 7.4)), G3); p.poly(P((2.4, 4), (3.8, 3), (5.4, 7.4), (3.6, 11), (2.8, 15), (1.6, 15)), G1); [p.poly(P((d * 1.4, 9), (d * 5, 6.4), (d * 4.2, 10)), AMB) for d in (-1, 1)]; [p.oval(*P((d * 1.4, 13))[0], .6 * k, G0) for d in (-1, 1)]
    with obj(L) as p: [p.poly(P((d * 3.4, 14), (d * .8, 14.6), (d * 2, 17.6)), B3) for d in (-1, 1)]
    return L.im
def fall(f):                                             # the last dragon folds its wings and falls head first (0-6): the ground jumps (7), a wall of emerald fire rolls out; it turns to green sparks and the sky is empty
    y = {13: -19, 14: -13, 15: -7, 0: -1, 1: 4, 2: 8, 3: 10.4, 4: 12.4, 5: 14, 6: 16, 7: 20, 8: 21, 9: 22, 10: 23}.get(f); v = (0, 0, 0, 0, 0, 0, .3, .8, 1, 1, .92, .8, .62, .4, .2, .06)[f]; s = sky("Ultimate", RIM, f, mix((255, 230, 160), (238, 252, 180), v), mix((168, 90, 66), (40, 98, 84), v), (16, 10), 22); ground(s, 27, (156, 116, 72), (96, 66, 58))
    if v > .1:
        with obj(s) as p: [flame(p, 16 + x, 31, h * v, w, s.t * 2 + x * .11, FIRE) for x, h, w in ((-11, 22, 9), (11, 22, 9), (-5, 17, 8), (5, 17, 8))]
    if 1 <= f <= 5 or f == 15 or f == 0:
        with obj(s, False) as p: [p.line([(x, 5), (x, 5 + h)], W, .9) for x, h in ((6, 6 + f % 3), (26, 4 + f % 4), (10, 3), (22, 3 + f % 2))]
    if y is not None: im = wyrm(s, 16, y, .94, .1 * sin(tau * f / 8) if y < 16 else 0, s.t * 4, 1 if y < 17 else .3); s.paste(im if y < 17 else tint(im, E3, (.5, .15, .3, .5)[f - 7]), 0, 0, 1 if f < 9 or f > 12 else (.8, .45)[f - 9])
    if v > .1:
        with obj(s) as p: [flame(p, 16 + x, 32, h * v, w, s.t * 2 + x * .23, (E1, E2, E3)) for x, h, w in ((-9, 11, 7), (9, 11, 7), (-3, 8, 6), (3.4, 8, 6))]
    if f in (7, 8): glow(s, 16, 25, 9 - f, (110, 120, 60))
    if 9 < f < 14: R = random.Random(5); dots(s, [(R.uniform(5, 27), R.uniform(6, 24) - (f - 9) * 1.6) for _ in range(16)], E2)
    return done(s)
def ballista(f):                                         # a ballista as big as a house, seen from behind its crew: the winch pulls the rope click by click (0-7), the horn arms bend, the bolt glows; it goes (8) and tears the air behind it
    b = (.1, .25, .4, .55, .7, .85, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0)[f]; fly = {8: 8, 9: 18}.get(f, 0); up = {11: 16, 12: 11, 13: 6, 14: 3, 15: 1}.get(f, 0); s = gold("Ultimate", f, (255, 232, 170), (150, 88, 70), (16, 6), 24); y0 = 1 if f == 8 else 0; hum = .9 * (-1) ** f if 8 <= f <= 11 else 0
    for d in (-1, 1):
        with obj(s) as p: p.limb([(16 + d * 3, 20), (16 + d * 9, 27)], O1, 3); 
        with obj(s) as p: p.ball(16 + d * 9.4, 26, 3.6, O2 if d < 0 else O1); p.oval(16 + d * 9.4, 26, 1.2, I0)
    if fly:
        with obj(s, False) as p: p.poly([(13, 27), (19, 27), (18, 3), (14, 3)], E2); p.poly([(14.6, 27), (17.4, 27), (16.8, 3), (15.2, 3)], E3)
    with obj(s) as p: p.rect(12.4, 13, 19.6, 31, O1, .6); p.rect(12.4, 13, 14.2, 31, O2, .6); p.rect(17.8, 13, 19.6, 31, O0, .6)
    tip = [(16 + d * (12 - 1.6 * b), 12.6 + 4 * b + y0) for d in (-1, 1)]; m = 15.4 + 8 * b + hum
    with obj(s) as p: p.line([tip[0], (16, m), tip[1]], (255, 244, 220), 1.5)
    for d, t in zip((-1, 1), tip):
        with obj(s) as p: q = bez((16 + d * 3, 15 + y0), (16 + d * 9.4, 6 + 2 * b + y0), t, 12); band(p, q, 5, 2.4, B1 if d > 0 else B2); band(p, [(x - d * .2, y - .9) for x, y in q[:-1]], 2.4, 1, B3 if d < 0 else B2)
    if f != 10:
        Y = 15 + 8 * b - fly * 1.3 + up * 1.3; g = max(b, 1 if fly else 0)
        with obj(s) as p: p.rect(14.4, Y - 12, 17.6, Y + 1, O2, .3); p.rect(16.4, Y - 12, 17.6, Y + 1, O1, .3); [p.poly([(16 + d * 1.4, Y - 4), (16 + d * 4.4, Y - 1), (16 + d * 4.4, Y + 3), (16 + d * 1.4, Y + 1)], G3 if d < 0 else G2) for d in (-1, 1)]
        with obj(s) as p: p.poly([(16, Y - 19), (21.4, Y - 9), (17.8, Y - 10.6), (14.2, Y - 10.6), (10.6, Y - 9)], mix(I1, E1, g)); p.poly([(16, Y - 19), (16, Y - 10.6), (14.2, Y - 10.6), (10.6, Y - 9)], mix(I2, E2, g)); g > .5 and p.poly([(16, Y - 16.4), (17.8, Y - 11.4), (14.2, Y - 11.4)], E3)
        b > .9 and glow(s, 16, Y - 13, 2, (30, 60, 14))
    with obj(s) as p: p.rect(10.6, 24.6, 21.4, 27.8, GILT, .6); p.rect(10.6, 24.6, 21.4, 25.6, lit(GILT, .5), .4); [p.rect(11.4 + (i * 3 + (f if f < 8 else 0) * 1.0) % 9, 24.6, 12.4 + (i * 3 + (f if f < 8 else 0) * 1.0) % 9, 27.8, O0) for i in range(3)]
    return done(s)
def scales(f):                                           # the scales of the cloak, each as large as a shield, turn round him like a dragon curling up, open outwards in three heavy beats, and fly home
    o = key(f, (0, .0), (3, .5), (4, .3), (7, .8), (8, .6), (10, 1), (12, .8), (15, .05)); s = gold("Ultimate", f, (255, 246, 196), (196, 120, 64), (16, 15), 20); n = 8
    def scale(p, x, y, th, k, a): P = loc(x, y, k, th); [p.poly(P(*[(u * v, w * v) for u, w in ((-3.4, -4), (0, -5), (3.4, -4), (4, .4), (0, 6), (-4, .4))]), c) for v, c in ((1, GILT), (.8, G1))]; p.poly(P((-2.7, -3.2), (0, -4), (0, 4.8), (-3.2, .3)), G2 if a else G3); a and p.poly(P((0, -4), (2.7, -3.2), (3.2, .3), (0, 4.8)), G0)
    for ring_, (R, k, d, off) in enumerate(((12.6, 1.12, 1, 0), (8.4, 1.04, 1, .5))):
        for i in range(n):
            q = tau * (s.t + i + off) / n; r = R * (.84 + .36 * o)
            with obj(s) as p: scale(p, 16 + sin(q) * r, 15.6 - cos(q) * r, q + .5, k, i % 2)
    b = round(key(f, (0, 0), (8, -1)))
    with obj(s) as p: p.poly([(9, 25), (11, 20), (21, 20), (23, 25)], G1); p.poly([(12.6, 19.6), (19.4, 19.6), (19, 25), (13, 25)], P1); p.rect(14.6, 21, 17.4, 24, GILT, .6)
    fin(s, 11, 13 + b, -1, .5); fin(s, 21, 13 + b, 1, .5); px(s.im, MINI, 11, 10 + b, {**FC, "Y": E2 if o > .6 else AMB}); return done(s)
ICONS = [
    ("templar_thicker_skin_than_theirs", "Thicker Skin Than Theirs", "Extra", "Passive. The breastplate with three claw scars that never went through.", thicker),
    ("templar_smells_a_lair", "Smells a Lair", "Extra", "Passive. A cave mouth with teeth of stone, and the whole hole is one amber eye.", lair),
    ("templar_bathed_in_the_blood", "Bathed in the Blood", "Extra", "Passive. He sits in a tub of dragon blood over a fire, with his helm on.", bathed),
    ("templar_every_dragon_but_one", "Every Dragon but One", "Unique", "His face under the skull; the green head on his shoulder wakes. Six passives and seven attacks.", every_dragon),
    ("templar_the_shoulder_bites_first", "The Shoulder Bites First", "Unique", "Attack. The green head draws back, snaps shut, fire between the teeth.", bites),
    ("templar_the_breath_in_the_box", "The Breath in the Box", "Unique", "Attack. The chest rattles, the lid flies up, a river of dragonfire.", box),
    ("templar_trap_for_something_bigger", "Trap for Something Bigger", "Unique", "Attack. The iron jaws slam shut over a foe.", trap),
    ("templar_roll_call_of_the_order", "Roll Call of the Order", "Unique", "Attack. A dead knight rises out of the mist, the shields close edge to edge.", roll_call),
    ("templar_along_the_backbone", "Along the Backbone", "Unique", "Attack. He runs along the bare backbone of a buried dragon.", backbone),
    ("templar_one_barrel_of_dragon_oil", "One Barrel of Dragon Oil", "Unique", "Attack. The sword splits the barrel, a crown of green fire.", barrel),
    ("templar_the_string_breaks", "The String Breaks", "Unique", "Attack. The necklace of dragon teeth tears and the teeth fly.", string),
    ("templar_the_last_name_on_the_list", "The Last Name on the List", "Ultimate", "Wyrmspine upright: the eye in the guard opens, fire climbs, wings unfold behind it. Two passives and three attacks.", last_name),
    ("templar_last_dragons_fall", "Last Dragon's Fall", "Ultimate", "Attack, the big one. The last dragon folds its wings and falls.", fall),
    ("templar_bolt_for_a_dragon", "Bolt for a Dragon", "Ultimate", "Attack. The ballista is cranked back, the bolt glows and goes.", ballista),
    ("templar_every_scale_they_ever_took", "Every Scale They Ever Took", "Ultimate", "Attack. The scales of the cloak turn round him and open in three beats.", scales),
]
if __name__ == "__main__": run(HERE, ICONS, "Dragonbane Templar")
