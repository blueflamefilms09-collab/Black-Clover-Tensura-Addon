"""Moving versions of the seven approved attack icons of the Archmage of Embers. Preview only.
usage: python make_moving.py            paints all seven and the sheet
       python make_moving.py peek.png id ...   only a contact sheet of the named icons (all 16 frames), nothing else is written"""
import os, sys; sys.dont_write_bytecode = True; STILLS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "ember_archmage"); sys.path.insert(0, STILLS)
from make_icons import *                                  # its painting runs only as a program, so this import writes nothing
HERE = os.path.dirname(os.path.abspath(__file__))           # must stay below the import: make_icons has its own HERE, and saving there would overwrite the stills
assert os.path.basename(os.path.dirname(HERE)) == "_moving_attacks", HERE
CREAM, GROUND = (255, 250, 214), (104, 50, 52)
IMPC = {"G": (188, 104, 146), "g": (120, 56, 100), "K": (36, 14, 34), "Y": WHITE}
HOT = {"G": (255, 150, 60), "g": (212, 70, 30), "K": (90, 14, 20), "Y": WHITE}
ASH = {"G": (92, 58, 74), "g": (62, 38, 56), "K": (30, 12, 26), "Y": ORANGE}
def scene(f): return Scene("Unique", RIM, f, sky=WINE)
def imp(s, x, y, col=IMPC, rows=IMP): px(s.im, rows, x - 3, y - 8, col)          # stands on y + 2


# ---------------------------------------------------------------- 1 Pyre Lance
def pyre_lance(f):
    """0-4 the staff stands up and leans back, fire is sucked into the orb; 5 it swings down at the imp; 6-7 the beam drills out and through it; 8-11 full beam, fire winds round it; 12-13 it leaves the staff and flies off; 14-15 the staff comes up again, next imp."""
    s = scene(f); A = lambda d, o: (10 + (d + o) * .7071, 22 - (d - o) * .7071)
    if f < 9 or f > 13:
        dx = {14: 3, 15: 1}.get(f, 0); imp(s, 23 + dx + (f == 8), 11 - (f == 8) - (f % 2 if f > 12 or f < 5 else 0), HOT if f in (7, 8) else IMPC)
    a, b = {6: (0, 13), 7: (0, 23), 8: (0, 23), 9: (0, 23), 10: (0, 23), 11: (0, 23), 12: (7, 24), 13: (15, 25)}.get(f, (0, 0))
    ph = -(f - 9) * tau / 6
    def coil(front, ph, c, w0):
        p = Pen(); q = [(u / 40, 3.6 * u / 40 * tau / 2 + ph) for u in range(41)]; h = lambda u: 5 * min(1, (1 - u) * 1.7) * min(1, .3 + u * 4)
        [p.line([A(21 * u, h(u) * sin(w)), A(21 * v, h(v) * sin(x))], c, w0 * (1.2 - .6 * u)) for (u, w), (v, x) in zip(q, q[1:]) if (cos(w) > 0) == front and a <= 21 * u <= b]; s.put(p, False)
    if b:
        coil(False, ph, RED, 2); coil(False, ph + pi, RED, 2); p = Pen(); m = a + (b - a) * .65; n = a + 2 if a else a
        for c, w in ((ORANGE, 2.5), (YELLOW, 1.9), (WHITE, 1.3)): p.poly([A(a, 0), A(n, -w * 1.2), A(m, -w * .9), A(b + w, 0), A(m, w * .9), A(n, w * 1.2)], c)
        s.put(p, False); coil(True, ph, ORANGE, 1.3); coil(True, ph + pi, ORANGE, 1.3); p = Pen(); p.poly([A(a + 1, -.8), A(m, -.7), A(b + 1.4, 0), A(m, .7), A(a + 1, .8)], WHITE); s.put(p, False)
    x, y, g, k = [(13, 24, .98, 1.15), (13.4, 24.4, 1.04, 1.15), (14, 25, 1.1, 1.2), (14, 25.6, 1.15, 1.25), (14, 26, 1.17, 1.3), (8.6, 24.6, .8, 1.15)][f] if f < 6 else (4.8, 27.2, .75, .95) if f < 12 else [(6, 26.4, .77, 1), (7.6, 25.4, .82, 1.05), (9.6, 24.6, .87, 1.1), (12, 24, .93, 1.15)][f - 12]
    orb(s, x, y, pi * g, 5.4, 6, k); p = Pen(); p.oval(x, y, 1.4, SKIN); s.put(p)
    if f in (0, 1, 2, 3, 4, 15):
        q = (f + 1) % 16; v = 5.4 + 2 * k; X, Y = x + sin(pi * g) * v, y + cos(pi * g) * v; p = Pen(); r = 10.5 - 1.7 * q
        for i in range(4):
            w = tau * i / 4 + q * .75; [p.line([(X + (r + e) * sin(w - e * .13), Y - (r + e) * cos(w - e * .13)) for e in (0, 1.5, 3)], c, z) for c, z in ((RED, 2), (YELLOW, 1.1))]
        s.put(p, False)
        if 1 < f < 5: p = Pen(); [p.oval(X, Y, (f + 1) * m, c) for m, c in ((1, RED), (.84, ORANGE), (.62, YELLOW), (.36, WHITE))]; s.put(p, False)
    if b: spark(s, [((8, 9), (25, 19), (14, 6), (20, 25))[(i + f) % 4] for i in range(3)], WHITE)
    return s.done()


# ---------------------------------------------------------------- 2 Meteor Rain
def meteor_rain(f):
    """The ring marks the spot. 1-5 the great rock comes down from the upper right; 6 it strikes (the still); 7-9 it bursts and throws its pieces up; 10-15 the crater burns down while two smaller rocks hit left and right of it."""
    s = scene(f); D = (.692, -.722)
    def fall(x, y, r, seed, n, step, tail):               # n frames before the hit
        X, Y = x + D[0] * n * step, y + D[1] * n * step; rock(s, X, Y, r, seed, X + D[0] * tail, Y + D[1] * tail)
    def strike(x, u, r):
        p = Pen(); [tongue(p, x + z * r * (.5 + .5 * u), 26, r * 1.7 * (1 - u) + 1, r * .9, z * .2 + u, (RED, ORANGE, YELLOW)) for z in (-1, 1, 0)]; s.put(p)
    if 3 <= f <= 7: rock(s, 7 - (f - 6) * 2.4, 8.6 + (f - 6) * 2.5, 1.9, 4, 14 - (f - 6) * 2.4, 1 + (f - 6) * 2.5)
    if 4 <= f <= 8: rock(s, 24.4 - (f - 6) * 2, 17 + (f - 6) * 3, 2.2, 5, 31 - (f - 6) * 2, 8.4 + (f - 6) * 3)
    ground(s, 25, GROUND); hit = 6 <= f <= 9
    p = Pen(); ring(p, 12.4, 25.8, 9 if f > 5 or f % 2 else 8, 2, YELLOW if f in (3, 4, 5, 6, 7, 8) else ORANGE, 1.2); s.put(p, False)
    if f == 6: p = Pen(); [p.poly([(12.4 + a - 1, 26), (12.4 + a * 1.55, 26 - h), (12.4 + a + 1, 26)], ORANGE) for a, h in ((-5.6, 4), (6, 4.6))]; s.put(p)
    if f <= 6: fall(12.6, 18, 5.6, 3, 6 - f, 3.3, 20.8)
    if f in (7, 8, 9):
        u = (f - 7) / 3; p = Pen(); wall(p, [(12.4 + z * (3 + 6 * u), 27, (19 - 7 * abs(z)) * (1 - .35 * u), 8, z * .3 + f * .3) for z in (-1, -.5, .5, 1, 0)]); s.put(p)
        for i, (vx, vy, r) in enumerate(((-9, -13, 2.6), (8, -16, 2.9), (-3, -20, 2.4), (13, -8, 2))):
            v = .3 + .75 * u; X, Y = 12.6 + vx * v, 19 + vy * v + 11 * v * v; p = Pen(); p.ball(X, Y, r, (116, 78, 84)); p.line([(X - r * .4, Y + r * .3), (X + r * .5, Y - r * .1)], ORANGE, .9); s.put(p)
    if f > 9 or f < 1:
        u = (f - 10) / 8 if f > 9 else .8; p = Pen(); [tongue(p, 12.4 + z * 5, 27, (13 - 4 * abs(z)) * (1 - .5 * u), 5.5, z * .3 + f * .35, (RED, ORANGE, YELLOW)) for z in (-1, 1, 0)]; s.put(p)
        p = Pen(); [p.box(12.4 + z, 25.6, w, 2, (92, 62, 72), 1) for z, w in ((-8, 3.4), (4.4, 3.8), (-1.6, 3))]; s.put(p)
    if 9 <= f <= 12: fall(8.2, 22.4, 3.1, 9, 12 - f, 5.4, 14)
    if f in (13, 14): strike(7.4, (f - 13) / 2, 4.6)
    if 12 <= f <= 15: fall(20.6, 21.6, 3.9, 6, 15 - f, 4, 15)
    if f in (0, 1): strike(20.6, f / 2, 5.6)
    return s.done()


# ---------------------------------------------------------------- 3 Phoenix Dive
def phoenix_dive(f):
    """0-2 the phoenix hangs over the imp and beats its wings; 3-5 it folds them and drops; 6 it strikes (the still); 7-9 a ball of fire; 10-15 it climbs out of the flames, wings wide, and the next imp walks in."""
    s = scene(f); t = f / F; G = (13, 26.4)
    ground(s, 25, GROUND); foe_x = 13 if f < 6 else {13: 5, 14: 8, 15: 11}.get(f)
    def bird(X, Y):
        d = (.42, -.907); T = lambda v, o: (X + d[0] * v - d[1] * o, Y + d[1] * v + d[0] * o); p = Pen(); [p.poly([T(15, -w * .6), T(15, w * .6), T(27, w), T(27, -w)], c) for c, w in ((RED, 2.4), (ORANGE, 1.3))]; s.put(p, False); p = Pen()
        for z in (-1, 1):
            for c, k in ((YELLOW, 1), (ORANGE, .66)): p.poly([T(4, 0), T(6, z * (1.6 + 2.6 * k)), T(12, z * (2 + 4.2 * k)), T(11 + 8 * k, z * (2 + 4.8 * k)), T(11 + 4 * k, z * (1.6 + 2.6 * k)), T(11 + 4.6 * k, z * (1.4 + 1.6 * k)), T(10, 0)], c)
        p.poly([T(3, 2.8), T(8, 2.5), T(18, 0), T(8, -2.5), T(3, -2.8)], (104, 14, 26)); p.poly([T(3, 2.1), T(8, 1.8), T(15, .5), T(15, -.5), T(8, -1.8), T(3, -2.1)], RED); p.oval(*T(3.4, 0), 2.9, RED); p.poly([T(-1.6, .6), T(1.6, 1.9), T(1.6, -1.9)], (255, 226, 110)); s.put(p); e = T(3.8, -1.2); s.im.putpixel((int(e[0]), int(e[1])), WHITE + (255,))
    if foe_x is not None: imp(s, foe_x, 24 - (f % 2 if f > 12 else 0))
    def hang(x, y, k, lift, open_=1): phoenix(s, x, y, k, lift, open_, t, 0); px(s.im, ["Y.YY.Y", "YYYYYY", "RRRRRR", "RWRRWR", "RRYYRR", ".RYYR."], int(x + .5) - 3, max(4, int(y - 9.5 * k + .5)), {"Y": YELLOW, "R": RED, "W": WHITE})  # crested head with eyes and beak
    if f == 3: hang(18, 11, .7, 1.35, .62)
    if f in (4, 5): n = 8 if f == 4 else 4; bird(13 + .42 * n, 22.6 - .907 * n)
    if f == 6: bird(13, 22.6)
    def flat(k, c=YELLOW): p = Pen(); p.oval(*G, 9.8 * k, c, 1.9); p.oval(*G, 7.4 * k, CREAM if c == YELLOW else YELLOW, .7); s.put(p)
    if f == 6: p = Pen(); [tongue(p, 13 + z * a, 26.4, h, 3.6, z * .2, (RED, ORANGE, YELLOW)) for z in (-1, 1) for a, h in ((8.4, 6), (5.2, 9))]; s.put(p); flat(1)
    if f in (7, 8, 9):
        u = f - 7; p = Pen(); wall(p, [(13 + z * (6 + 1.6 * u), 27, h - 2 * u, 8, z * .3 + f * .3) for z, h in ((-1.2, 12), (1.2, 13), (-.6, 18), (.6, 19), (0, 23))]); s.put(p)
        p = Pen(); burst(p, 13, 19, (9, 8, 6)[u], ORANGE, 8, .2 * u); s.put(p, False)
        for vx, vy in ((-7, -9), (8, -12), (11, -4)): X, Y = 13 + vx * (.7 + .45 * u), 20 + vy * (.7 + .3 * u); p = Pen(); p.poly([(X - 1.4, Y + 1), (X, Y - 2), (X + 1.4, Y + 1), (X, Y + 1.8)], (150, 104, 100)); s.put(p)
        flat(1 + .12 * u, YELLOW if f < 9 else ORANGE)
    if f > 9:
        u = f - 10; k = (.56, .62, .66, .7, .7, .7)[u]; low = Pen(); hang(13 + (0, 1, 2.4, 3.8, 5, 5.6)[u], (15.6, 15.6, 14, 12.6, 13.4, 12)[u], k, (.9, .1, 1.1, .1, 1.1, .2)[u])
        if u < 5: wall(low, [(13 + z * 6.4, 27, (14 - 3.4 * abs(z)) * (.7, .7, .62, .43, .24)[u], 5.6, z * .3 + f * .3) for z in (-1.1, -.4, .4, 1.1) if u < 3 or z > 0]); s.put(low)
        if u < 2: flat(1.2 - .3 * u, ORANGE)
    if f < 3: hang(19, (13, 11.8, 12.6)[f], .7, (1.1, .2, 1.1)[f])
    return s.done()


# ---------------------------------------------------------------- 4 Flame Wall
def flame_wall(f):
    """12-0 the dark foe walks in from the right while the old fire dies; 1-5 the wall shoots up from both edges and closes on the foe; 6-10 it stands from edge to edge, the foe throws up its arms and sinks; 11-14 the wall falls."""
    s = scene(f); XS = ((4.4, 18), (8.8, 22), (13, 19), (17.4, 23.4), (21.6, 19.6), (25.6, 22.4), (28.6, 17))
    def up(x):                                            # 0..1.1 height of the wall over x
        e = abs(x - 16.4) / 12.5; rise = span(f, 2.6 - 2.6 * e, 4.8 - 2.2 * e); fall_ = span(f, 11 + 2.4 * (1 - x / 32), 13.4 + 2.4 * (1 - x / 32)); return max(.34, ease(rise) * (1.12 if .5 < rise < 1 else 1) * (1 - ease(fall_)))  # a low fire always burns, so no frame is bare
    body = {"D": mix((168, 92, 134), (56, 14, 46), 1 if 5 <= f <= 12 else span(f, 1.5, 5) if f < 5 else 0), "W": WHITE}
    walk = ["D...D", "DDDDD", "DWDWD", "DDDDD", ".DDD.", "DDDDD", "D.D.D", "DDDDD", ".DDD.", ".D.D.", ".D.D.", ".D.D."]; step = walk[:9] + [".DDD.", "D...D", "D...D"]; arms = ["D...D", "DDDDD", "DWDWD", "DDDDD", "D...D", "DDDDD", "..D..", ".DDD.", ".DDD.", ".D.D.", ".D.D.", ".D.D."]; arms[4] = "DDDDD"; arms = ["D.....D", "D.D.D.D", "DDDDDDD", ".DWDWD.", ".DDDDD.", "..DDD..", "..DDD..", "..DDD..", "..DDD..", "..D.D..", "..D.D..", "..D.D.."]
    p = Pen()
    for c, k in ((RED, 1), (ORANGE, .8), (YELLOW, .6)):
        for i, (x, h) in enumerate(XS):
            u = up(x); j = (1.5 * sin(tau * (f / 8 + i * .37))) * k; h = h * u + abs(j) * u; w = 1.6 * sin(tau * (f / 8 + i * .29)) * u
            if u > .03: p.poly([(x - 3, 27), (x - 3, 27 - 10 * k * u), (x - 2.2 * k, 27 - h * .62 * k), (x + .5 + w * k, 27 - h * k), (x + 2.2 * k, 27 - h * .6 * k), (x + 3, 27 - 10 * k * u), (x + 3, 27)], c)
    [p.rect(x - 2.3, 27 - 4 * up(x), x + 2.4, 27, WHITE) for x, _ in XS if up(x) > .4]; s.put(p)
    if 5 <= f <= 10: p = Pen(); p.poly([(11.4, 25), (12, 16), (14, 12), (16.6, 8.6), (19, 12), (21, 16), (21.6, 25)], YELLOW); s.put(p, False)
    if f <= 11:
        d = {0: 4, 1: 1, 9: 0, 10: 0}.get(f, 0); y = 13 + {8: 1, 9: 3, 10: 6, 11: 9}.get(f, 0)
        r = arms if f in (3, 4, 5, 8, 9, 10, 11) else step if f == 0 else walk; px(s.im, r, 14 + d - (r is arms), y - (f == 3), body, f < 5)
    elif f >= 13: px(s.im, step if f % 2 else walk, 14 + {13: 13, 14: 10, 15: 7}[f], 13, body)
    p = Pen(); wall(p, [(x, 27, h * (.85 + .5 * ((i + f) % 2)) * max(.8, min(1, up(x) + .4)), 4.4, x * .17 + f * .25) for i, (x, h) in enumerate(((5, 6), (9.6, 5), (13.6, 5.4), (18.6, 5), (22.6, 6), (27, 5)))], (RED, ORANGE, WHITE if 4 < f < 12 else YELLOW)); s.put(p, False)
    p = Pen(); [p.box(x, y, w, 3.2, (86, 62, 78), 1.2) for x, y, w in ((3, 26.4, 5), (9, 27, 4.4), (14.4, 26.4, 5), (20.6, 27, 4), (25.6, 26.4, 5))]; s.put(p); return s.done()


# ---------------------------------------------------------------- 5 Phoenix Tears
def phoenix_tears(f):
    """0-2 the phoenix sees a wounded ally; 3-5 it bows its head and shuts its eye, a tear runs out; 6-8 the tear falls and grows round the ally (8 = the still); 9-10 it bursts into gold; 10-13 the ally jumps up healed, the phoenix lifts its head and cries out; 14-15 the ally runs off."""
    s = scene(f); b = ease(span(f, .5, 5)) * (1 - ease(span(f, 9.5, 12.5))); hx, hy = round(-2 * (1 - b)), round(-1 + 0 * b) if b < .5 else 0; up = 3 * (1 - b); H = lambda x, y: (x + hx, y - up)
    p = Pen(); [p.poly([H(12.4, 5.4 + 1.5 * (1 - b)), H(x, y + 2 * (1 - b)), H(x + a, y + c_ + 2 * (1 - b)), H(9, 11)], c) for x, y, a, c_, c in ((2.8, 10.6, 3, 1.4, ORANGE), (3, 6, 1.6, 2.8, YELLOW), (7, 2.8, .2, 3, ORANGE))]; s.put(p); p = Pen()
    neck = [H(11, 10), H(7.6, 14), (5.6 + hx * .4, 18.6 - up * .5), (6, 23), (9, 30)]; p.line(neck, dim(RED), 6); p.line([(x + 1, y) for x, y in neck], RED, 5); p.oval(*H(13.4, 10.2), 4.8, RED, 4.5); p.poly([(10, 19), (12.4, 23), (13.6, 31), (8, 31), (7, 22)], ORANGE); p.poly([(10.6, 24), (12, 27), (12.4, 31), (9.6, 31)], YELLOW)
    [p.poly([(x, y), (x + 3, y + .6), (x + 1, y + 3)], c) for x, y, c in ((4.6, 15.4, ORANGE), (6, 19, ORANGE), (4, 22, YELLOW), (8, 15, YELLOW))]; s.put(p)
    tip = -2.4 * (1 - b); cry = {11: 1.4, 12: 3, 13: 3.4, 14: 2.4}.get(f, 0); p = Pen()
    if cry: p.poly([H(17, 11), H(21, 11.4 + cry * .7), H(21.6, 12.4 + cry), H(17.4, 13 + cry * .5)], (196, 118, 34)); s.put(p); p = Pen()
    p.poly([H(18, 7.4), H(21, 8 + tip * .6), H(22.8, 10.2 + tip), H(22.6, 12.8 + tip), H(20.8, 11.2 + tip * .6), H(18, 12)], (255, 200, 60)); p.poly([H(18, 10.2), H(20.8, 10.4 + tip * .6), H(20.8, 11.4 + tip * .6), H(18, 12.4)], (196, 118, 34)); s.put(p)
    shut = 3 < f < 12; tear = f - 4 if 4 <= f <= 6 else 3 if f in (7, 8, 9) else 0
    eye = [".OOO.", "OOOOO", "KOOWK", ".KKK."] + ["..W..", "..W..", "..WW.", "...W."][:(0, 2, 3, 4)[tear]] if shut else [".OOO.", "OKKKO", "OWWKO", ".OOO."]
    x, y = H(11, 7); px(s.im, eye, x, y, {"O": (255, 160, 70), "K": K, "W": WHITE}, False)
    # the ally, 7 x 10: bent over and grey, or upright and gold
    ALLY = {"H": (140, 92, 66), "S": SKIN, "C": (84, 130, 176), "c": (50, 82, 128), "R": RED, "K": K, "Y": YELLOW}
    hurt = ["......", "...HHH", "..HHHH", ".CCHSK", "CCCSSS", "CRCcS.", "CCRc.S", "ccC..S", "cc.cc.", "cc..cc"]; hurt = [v[::-1] for v in hurt]; ok = ["S.HHH.S", "S.HHHHS", "C.SKSKC", "CCSSSCC", ".CCCCC.", "..CCC..", "..CCC..", "..ccc..", "..c.c..", "..c.c.."]; run = [".HHH...", ".HHHH..", ".SSKS..", ".SSSS.S", "CCCCCC.", "S.CCC..", "..CCC..", ".cccc..", "cc..cc.", "c....c."]
    at = lambda r, x, y: px(s.im, r, x, y, ALLY)
    if f in (0, 1, 2, 3, 4, 5, 6): at(hurt, 19 + (5, 3, 2, 0, 0, 0, 0)[f], 17 + (f in (1, 3)))
    def drop(x, y, k, cross=False):
        s.e.ellipse((x - 6 * k, y - 7 * k, x + 6 * k, y + 5 * k), fill=(60, 36, 8)); s.bake(); p = Pen()
        for c, m in ((dim(YELLOW, .3), k), (YELLOW, .84 * k)): p.oval(x, y + .6 * k, 4.7 * m, c); p.poly([(x - 4.5 * m, y - .6 * k), (x - m, y - 6 * m), (x, y - 8.2 * m), (x + m, y - 6 * m), (x + 4.5 * m, y - .6 * k)], c)
        s.put(p)
        if cross: px(s.im, ["..RR..", "..RR..", "RRRRRR", "RRRRRR", "..RR..", "..RR.."], 19, 19, {"R": RED}, False); s.im.putpixel((19, 20), WHITE + (255,))
    if f == 5: drop(16.6, 17, .3)
    if f == 6: drop(19.4, 14.6, .5)
    if f == 7: drop(22, 21, .84)
    if f in (8, 9): drop(22, 22, 1 if f == 8 else 1.1, True)
    if f == 8: spark(s, ((25, 14), (15, 21), (16, 27)), WHITE)
    if f in (10, 11, 12):
        u = f - 10; p = Pen(); ring(p, 22, 27, 4 + 2 * u, 1.4 + .5 * u, YELLOW, 1.3); s.put(p, False)
        p = Pen(); [p.poly([(22 + z * (3 + 1.7 * u) - 1, 27), (22 + z * (4.4 + 2.4 * u), 27 - h * (1, .8, .4)[u]), (22 + z * (3 + 1.7 * u) + 1.2, 27)], YELLOW) for z, h in ((-1, 9), (1, 9))]; s.put(p)
    if f in (10, 11, 12, 13): at(ok, 19, {10: 17, 11: 14, 12: 15, 13: 17}[f])
    if f in (11, 12, 13): px(s.im, [".R.", "RRR", ".R."], 24, {11: 9, 12: 7, 13: 6}[f], {"R": (255, 84, 64)})
    if f in (14, 15): at(run, 21 + 4 * (f - 14), 17 - (f - 14))
    return s.done()


# ---------------------------------------------------------------- 6 Inferno Chain
def inferno_chain(f):
    """1-9 the head of the chain leaps in arcs from imp to imp, each one is thrown up as it is struck (9 = the still); 10-13 the chain runs out at the top right and pulls its tail after it, the burnt imps drop; 12-15 new ones drop in; 14-0 the fire curls back under them."""
    s = scene(f); at = ((7, 24), (15, 13), (23, 24)); q = [(1, 30), at[0], (11, 18.4), (12, 19), at[1], (18, 19), (19, 18.4), at[2], (26.4, 18), (27, 18.6), (27.4, 6)]
    L = [0]; [L.append(L[-1] + hypot(b[0] - a[0], b[1] - a[1])) for a, b in zip(q, q[1:])]; hitL = (L[1], L[4], L[7])
    def P(d):
        for i in range(len(q) - 1):
            if d <= L[i + 1]: u = (d - L[i]) / (L[i + 1] - L[i]); return (q[i][0] + (q[i + 1][0] - q[i][0]) * u, q[i][1] + (q[i + 1][1] - q[i][1]) * u)
        return q[-1]
    head_ = (0, 5, L[1], 15, L[4], L[4] + 5, L[6] + 2, L[7], L[8], L[10])[min(f, 9)]; tail = L[10] * span(f, 9.4, 13.6); ht = ((2, 11), (4, 12), (7, 13))
    def body(i, face=False):
        a, g = ht[i]; x, y = at[i]
        if f < a or f >= g + 1: d = -min(7, max(0, (15 - f) * 3)) + (f == 15) if f > g else 0; c = IMPC
        else: d = {0: -2, 1: -3}.get(f - a, 0) if f < g else 5; c = HOT if f - a < 2 else IMPC if f < g else ASH
        px(s.im, IMP[:5] if face else IMP, x - 3, y - 8 + d, c)
    [body(i) for i in range(3)]
    if head_ > tail:
        pts = [P(tail)] + [v for v, d in zip(q, L) if tail < d < head_] + [P(head_)]; p = Pen(); [p.line(pts, c, w) for c, w in ((RED, 4.6), (ORANGE, 3.2), (YELLOW, 1.7))]; s.put(p)
        for i in range(3):
            if tail < hitL[i] <= head_: k = f - ht[i][0]; body(i, k > 1); p = Pen(); burst(p, at[i][0], at[i][1] + .6, 6.4 if k == 0 else 4.4 + (f % 2) * .4, YELLOW, 4, .785 * (k != 0)); s.put(p, False)
        if f < 9 and f not in (2, 4, 7) or f in (10, 11, 12):
            hx, hy = P(head_) if f < 9 else P(tail); p = Pen(); p.oval(hx, hy, 3, ORANGE); p.oval(hx, hy, 2.1, YELLOW); p.oval(hx, hy, 1.2, WHITE); s.put(p, False)
    if f in (14, 15, 0, 1):                                  # the fire curls round and comes back for the new three
        v = {14: ((28, 4), (26.4, 7), (23, 9.4)), 15: ((22, 11), (18.6, 15.4), (16, 20.6)), 0: ((16, 19), (15.4, 24), (11.6, 26.4)), 1: ((14.6, 24), (11, 26.4), (6, 26))}[f]; p = Pen()
        for c, w in ((RED, 4), (ORANGE, 2.8), (YELLOW, 1.4)): p.line(v, c, w)
        s.put(p); p = Pen(); [p.oval(*v[2], z, c) for z, c in ((3, ORANGE), (2.1, YELLOW), (1.2, WHITE))]; s.put(p, False)
    return s.done()


# ---------------------------------------------------------------- 7 Caldera Throne
def caldera_throne(f):
    """15-1 only the crowned head looks out of the lava; 2-6 the throne lifts its ruler out and the pool spreads; 7 seated (the still); 8-11 the arms go up and two columns of lava burst out beside the throne; 12-14 all of it sinks again."""
    s = scene(f); t = f / F; B = (104, 86, 102); E = (186, 174, 190); o = (7, 8, 6, 3, 1, 0, 1, 0, 0, 0, 0, 0, 1, 2, 4, 6)[f]; k = 1 - max(0, o) / 8; w = .62 + .38 * k; cast = 8 <= f <= 11
    p = Pen(); p.poly([(5, 19.6), (27, 19.6), (33, 31), (-1, 31)], B); p.poly([(21, 19.6), (27, 19.6), (33, 31), (24, 31)], dim(B)); p.line([(5, 20.4), (1, 28)], E, 1); s.put(p)
    def over(draw):                                       # paint on a layer and keep only what stands above the lava
        q = scene(0); q.im = Image.new("RGBA", (32, 32)); draw(q); q.im.paste((0, 0, 0, 0), (0, 21, 32, 32)); s.im.alpha_composite(q.im)
    def seat(q):
        p = Pen(); m = lambda pts: [(x, y + o) for x, y in pts]; p.poly(m([(7, 20), (6.6, 8), (8.6, 3), (10.4, 8), (21.6, 8), (23.4, 3), (25.4, 8), (25, 20)]), (92, 74, 96)); [p.line(m(v), E, z) for v, z in (([(7.5, 19), (7.2, 8), (8.6, 4.2)], 1), ([(22, 8), (23.4, 4.2)], 1), ([(10.6, 8.4), (21.6, 8.4)], .9))]; q.put(p)
    over(seat)
    p = Pen(); y = 21; p.oval(16, y, 11, E, 2.7); [p.oval(16, y + .1 + i * .1, r * w, c, r2 * w) for i, (r, c, r2) in enumerate(((10.2, RED, 2.2), (9.4, ORANGE, 1.8), (8.2, YELLOW, 1.2)))]; s.put(p)
    if cast:
        h = (13, 19, 20, 11)[f - 8]; p = Pen(); wall(p, [(16 + z * 8.6, 23, h, 6.4, f * .3 + z * .2) for z in (-1, 1)]); s.put(p)
    rows = ["..Y...Y...Y..", "..YO.YOY.OY..", "..GGGGRGGGG..", "..LHHHHHHHD..", "..LHHSSSHHD..", "..LHKKSKKHD..", "..LHSESESHD..", "..LHSSMSSHD..", "...RGSSSGr...", ".RRRRGGGRrrr.", "SRKRRRGRRrKrS", "SSKllRKllRKSS", "..KlRRKlRrK..", "...RRRKRRr...", "...GGGKGGG..."]
    if f % 2: rows[0] = "...Y.Y.Y.Y..."
    if cast: rows[4:12] = ["S.LHHSSSHHD.S", "S.LHKKSKKHD.S", "R.LHSESESHD.r", "RRLHSSMSSHDrr", ".RRRGSSSGrrr.", "..RRRGGGRrr..", "...RRRGRRr...", "...llRKllR..."]
    over(lambda q: px(q.im, rows, 10, 5 + o, SEAT))
    if o > 1: p = Pen(); [tongue(p, 16 + z, 23.4, 3.6 - abs(z) * .1, 4, f * .3 + z, (RED, ORANGE, YELLOW)) for z in (-6, 6, -2.8, 2.8, 0)]; s.put(p, False)
    run = 1 if cast else .45 + .55 * k                    # the lava runs down the slopes as the throne comes up
    p = Pen()
    for (x0, y0), (x1, y1), c in (((6.5, 23.6), (4, 29), ORANGE), ((10.6, 24), (9.8, 28), YELLOW), ((15.5, 24.4), (15.5, 27), ORANGE), ((20.5, 24), (21.4, 28.6), ORANGE), ((25.5, 23.6), (27, 28), RED)):
        p.line([(x0, y0), (x0 + (x1 - x0) * run, y0 + (y1 - y0) * run)], c, 1.9 if cast else 1)
    s.put(p, False); return s.done()


WHEEL = "Power on the Phoenix Covenant wheel"
ICONS = [("ember_pyre_lance", "Pyre Lance", "The staff drinks fire, swings down and drives a white-hot beam through the imp.", pyre_lance, 9),
         ("ember_meteor_rain", "Meteor Rain", "The great rock crashes into the marked ring and bursts, then two smaller ones hit.", meteor_rain, 6),
         ("ember_phoenix_dive", "Phoenix Dive", "The phoenix hangs over its target, folds its wings, drops, explodes and climbs out of the fire.", phoenix_dive, 6),
         ("ember_flame_wall", "Flame Wall", "The foe walks in, the wall shoots up from both sides, closes and burns them down.", flame_wall, 6),
         ("ember_phoenix_tears", "Phoenix Tears", "The phoenix bows and weeps; the golden tear closes round a wounded ally, who jumps up healed.", phoenix_tears, 8),
         ("ember_inferno_chain", "Inferno Chain", "The fire leaps from imp to imp and throws each one up, then whips out at the top.", inferno_chain, 9),
         ("ember_caldera_throne", "Caldera Throne", "The throne lifts its ruler out of the lava; the arms go up and two lava columns burst out.", caldera_throne, 7)]
def peek(out, ids):
    q = [i for i in ICONS if not ids or i[0][6:] in ids]; im = Image.new("RGB", (8 * 200, 400 * len(q)), (60, 60, 60))
    for r, i in enumerate(q):
        for f in range(F): im.paste(i[3](f).resize((192, 192), 0), (f % 8 * 200, r * 400 + f // 8 * 200))
    im.save(out)
if __name__ == "__main__":
    if len(sys.argv) > 1: peek(sys.argv[1], sys.argv[2:]); sys.exit()
    done = []
    for sid, name, line, fn, still in ICONS: fr = save(HERE, sid, "Unique", fn); done.append((sid, name, WHEEL, line, fr)); print(sid, f"{moves(fr):.0%} moves, still = frame {still}")
    sheet(done, os.path.join(HERE, "sheet"), "Archmage of Embers: the attack icons, moving (preview only)", old=STILLS, steps=(1, 5, 8, 12))
