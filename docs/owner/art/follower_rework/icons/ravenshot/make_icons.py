"""Ravenshot icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, INK, NIGHT, SHEEN, PLUM, OLD, VIO, SKIN = (138, 92, 178), (26, 20, 40), (44, 36, 66), (92, 84, 150), (92, 42, 118), (222, 172, 78), (190, 130, 255), (232, 204, 206)
STILL = {"ravenshot_one_feather_falls": 10, "ravenshot_dead_tree_roost": 8, "ravenshot_shiny_thing": 0, "ravenshot_folded_cloak": 5, "ravenshot_unkindness_of_ravens": 3}


def scene(kind, f=0, inner=(196, 172, 210), outer=(88, 62, 122), mid=(16, 13), ground=None):   # a pale dusk sky: the one family where black shapes stand before light
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(inner, outer, (hypot((x + .5 - mid[0]) * .8, (y + .5 - mid[1]) * 1.15) // 2.5 * 2.5) / 17) + (255,)
    if ground: d = ImageDraw.Draw(s.im); d.rectangle((3, ground, 28, 28), fill=(58, 42, 82)); d.line((3, ground, 28, ground), fill=(112, 84, 142))
    return s
def finish(s):                                           # a gold beak over a black feather in every corner
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, OLD), (2, 1, OLD), (1, 2, OLD), (2, 2, (255, 226, 150)), (3, 1, INK), (1, 3, INK), (4, 1, NIGHT), (1, 4, NIGHT), (3, 3, INK), (4, 2, SHEEN), (2, 4, SHEEN))]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def quill(p, x, y, a, ln, w, stem=.16, c=NIGHT, l=SHEEN):  # one raven feather, quill end at (x, y): dark vane with a lit half, notches in the edge, old gold shaft
    P = at(x, y, a); h = lambda u: w / 2 * min(1, (u - stem) * 5 + .3) * (1 - max(0, u - .7) / .3 * .85); n = 12; us = [stem + (1 - stem) * i / n for i in range(n + 1)]
    p.poly([P(u * ln, -h(u)) for u in us] + [P(ln * 1.02)] + [P(u * ln, h(u)) for u in us[::-1]], c); p.poly([P(u * ln, -h(u)) for u in us] + [P(ln * 1.02), P(stem * ln)], l)
    for i, u in enumerate((.36, .56, .74)): v = -1 if i % 2 else 1; p.d.polygon([(X * Z, Y * Z) for X, Y in (P(u * ln, v * (h(u) + .6)), P(u * ln + 2, v * (h(u) + .6)), P(u * ln - 1.4, v * h(u) * .3))], fill=(0, 0, 0, 0))
    p.line([P(0), P(ln * .82)], OLD, max(.9, w * .13))
def wing(p, x, y, a, ln, w, n=5, flip=1):                # a spread wing: arm along a, long feathers fan out behind it
    for i in range(n):
        u = i / (n - 1); b = a - flip * (.05 + 1.5 * (1 - u)); r = ln * (.55 + .45 * u); X, Y = x + sin(a) * ln * .42 * u, y + cos(a) * ln * .42 * u; P = at(X, Y, b); p.poly([P(0, -w / 2), P(r * .8, -w / 2), P(r), P(r * .8, w / 2), P(0, w / 2)], (NIGHT, INK)[i % 2] if u < 1 else SHEEN)
    p.line([(x, y), (x + sin(a) * ln * .5, y + cos(a) * ln * .5)], SHEEN, w * .9)
def raven(s, x, y, k=1, beat=0, tilt=0, gem=0, eye=VIO):   # flies to the right; beat 1 = wings up, -1 = down, 0 = edge on
    L = Scene("Extra", RIM); L.im = Image.new("RGBA", (32, 32)); q = lambda u, v: (x + (u * cos(tilt) - v * sin(tilt)) * k, y + (u * sin(tilt) + v * cos(tilt)) * k); Q = lambda pts: [q(*v) for v in pts]; up = beat > 0; m = abs(beat); a = (3.3 if up else -.25); fl = -1 if up else 1
    p = Pen(); wing(p, *q(2.4, -1.6), a - .3 * (1 if up else -1.6), (5 + 6.5 * m) * k, 3 * k, 4, fl); L.put(p)
    p = Pen(); p.poly(Q([(-4, -1.4), (-12.6, -2.6), (-12, .2), (-13, 2.4), (-4, 2)]), INK); p.poly(Q([(-4, -1.4), (-12.6, -2.6), (-12, -.6), (-4, .4)]), SHEEN); L.put(p)
    p = Pen(); p.poly(Q([(-6, -.4), (-2, -3.2), (4, -3.6), (7, -1), (5, 2.4), (-1, 3.4), (-5, 2)]), NIGHT); p.poly(Q([(-5, -1), (-2, -3.2), (4, -3.6), (5, -2.6), (0, -1.6)]), SHEEN); p.oval(*q(6.6, -2.8), 3.5 * k, NIGHT); p.oval(*q(6, -4), 1.9 * k, SHEEN, 1.4 * k); p.poly(Q([(8.8, -4.6), (14, -1.6), (12.4, -.8), (8.6, -.8)]), OLD); p.poly(Q([(8.6, -1.9), (13.4, -1.4), (12.4, -.8), (8.6, -.8)]), dim(OLD, .4)); L.put(p)
    if gem: p = Pen(); X, Y = q(13, 2.4); p.poly([(X, Y - 4.2 * gem), (X + 3 * gem, Y), (X, Y + 5 * gem), (X - 3 * gem, Y)], VIO); p.poly([(X, Y - 4.2 * gem), (X - 3 * gem, Y), (X, Y + .4)], (244, 226, 255)); L.put(p)
    p = Pen(); wing(p, *q(-.4, -1.6), a, (5.4 + 8.4 * m) * k, 3.4 * k, 5, fl); L.put(p); X, Y = q(7.2, -3.2); d = ImageDraw.Draw(L.im); d.rectangle((round(X), round(Y), round(X) + 1, round(Y)), fill=eye); d.point((round(X), round(Y)), fill=W); s.paste(L.im)
FACE = ["....hHHHHHHHh....", "..hHHhHHHHhHHHh..", ".hHHhHHHhHHHHHHh.", ".HHhHHHhHHHHhHHHh", "hHHHHHhHHHHhHHHHH", "HHhHHhHHHHhSSHhHH", "HHhHhHHHHhSSSSHhH", "HhHHHHHhSSSSSSHHH", "HhHhHhSKKSSSKKHhH", "HHhHSSWESSSSWEHhH", "hHhHSSWESSSSWEhHH", ".HHhSSSSSsSSSSHHh", ".hHHsSSSSSSSSsHh.", "..hHHsSSmmMSsHh..", "..hHhGsSSSSsGhH..", ".IIhIGGPPPPGGIhI.", "NIINIIGGOGGIINIIN", "INNIINIGVGINIINNI"]
FC = {"H": (36, 28, 50), "h": (82, 70, 122), "S": SKIN, "s": (184, 148, 166), "K": (52, 36, 66), "W": W, "E": (150, 84, 226), "m": (150, 84, 104), "M": (120, 60, 86), "G": OLD, "P": PLUM, "I": INK, "N": (70, 60, 110), "O": (255, 226, 150), "V": VIO}


# ---------------------------------------------------------------- Extra: still
def black_quill(f):                                      # one black feather with a gold point, shot like an arrow; behind it the daylight has a cut with stars in it, gold at the rims
    s = scene("Extra", inner=(240, 228, 238), outer=(160, 138, 188), mid=(22, 9)); P = at(2, 30, pi * .75); p = Pen(); e = lambda w: [P(u * 25, -w * sin(pi * min(1, .12 + u * .88)) ** .7 - .5 * sin(u * 19)) for u in (i / 18 for i in range(19))] + [P(u * 25, w * sin(pi * min(1, .12 + u * .88)) ** .7 + .5 * sin(u * 23)) for u in (i / 18 for i in range(18, -1, -1))]
    p.poly(e(6), OLD); p.poly(e(4.6), (52, 22, 78)); p.poly(e(2.6), (34, 14, 54)); s.put(p); d = ImageDraw.Draw(s.im)
    for v, w, c in ((7, -2.6, W), (10, 2.4, W), (13, -3, (220, 180, 255)), (5, 1.6, (220, 180, 255)), (15, 3, W), (9, 0, (255, 226, 150))): d.point([int(c_) for c_ in P(v, w)], fill=c)
    p = Pen(); quill(p, *P(30), pi * 1.75, 19, 6.4, .2); s.put(p); p = Pen(); p.poly([P(35.6), P(28.4, -3.6), P(30, 0)], (255, 226, 150)); p.poly([P(35.6), P(28.4, 3.6), P(30, 0)], OLD); s.put(p); return finish(s)
def night_plumage(f):                                    # one wing of the feather cloak spread against the dusk: the night sky, stars and a thin moon, lives in its feathers
    s = scene("Extra", inner=(226, 206, 230), outer=(130, 104, 166), mid=(22, 22))
    for n, L, w, x0, dx, cs in ((6, 23, 5.4, 7, 2.6, ((52, 46, 122), (30, 24, 72))), (5, 13, 5.4, 7.4, 3, ((84, 72, 168), (56, 46, 120)))):
        for i in range(n)[::-1]: a = -.12 + 1.6 * i / (n - 1); P = at(x0 + dx * i / 2, 7 - .3 * i, a); p = Pen(); p.poly([P(0, -w / 2), P(L * .82, -w / 2), P(L, 0), P(L * .82, w / 2), P(0, w / 2)], cs[1]); p.poly([P(0, -w / 2), P(L * .82, -w / 2), P(L, 0), P(0, 0)], cs[0]); s.put(p)
    p = Pen(); p.line([(5, 9), (8, 5.6), (15, 4.8), (22, 5)], OLD, 2.6); p.line([(5, 8.6), (8, 5), (15, 4.2), (22, 4.4)], (255, 226, 150), 1); s.put(p); d = ImageDraw.Draw(s.im); [d.point(v, fill=W) for v in ((7, 23), (12, 25), (17, 23), (22, 19), (25, 13), (26, 8), (20, 25), (9, 27))]; [d.point(v, fill=(214, 170, 255)) for v in ((14, 21), (23, 16), (6, 19), (19, 20))]
    small_star(s.im, 21, 11, (255, 236, 180), 5); p = Pen(); moon(p, 12.4, 14.4, 4.4, (255, 236, 190)); s.put(p, False); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def two_omens(f):                                        # they and the raven on their left shoulder: it turns its head to them (3-6), says something, looks at us again; both blink at the same moment
    s = scene("Unique", f, mid=(12, 9)); shut = f in (12, 13); px(s.im, [v.replace("WE", "SS") if shut and i == 9 else v.replace("WE", "KK") if shut and i == 10 else (v.replace("WE", "EW") if 4 <= f <= 9 else v) for i, v in enumerate(FACE)], 4, 9 + (f in (7, 8, 9, 10, 11)), FC); left = 3 <= f <= 9; talk = f in (5, 7); hop = f in (10, 15)
    y = 9.6 - hop; p = Pen(); p.poly([(22, y + 4), (29, y + 4), (31, 29), (23.4, 29)], NIGHT); p.poly([(27, y + 4), (29, y + 4), (31, 29), (28, 29)], INK); [p.line([(24, y + 9 + i * 3.4), (28.4, y + 10.4 + i * 3.4)], SHEEN, .9) for i in range(4)]; s.put(p); p = Pen(); p.ball(25, y + 1.6, 4.7, NIGHT); p.im = p.im; s.put(p); p = Pen(); p.oval(24, y - .4, 2.6, SHEEN, 1.6); s.put(p, False); p = Pen()
    if left: p.poly([(22, y), (15.4, y + 2.6), (17, y + 3.6), (22, y + 3)], OLD); p.poly([(22, y + (4.4 if talk else 3)), (17, y + (6 if talk else 3.8)), (22, y + 2.4)], dim(OLD, .35))
    else: p.poly([(23.4, y + 1.4), (27, y + 1.4), (25.6, y + 7.4), (24.6, y + 7.4)], OLD); p.poly([(25.2, y + 1.4), (27, y + 1.4), (25.6, y + 7.4)], dim(OLD, .3))
    s.put(p); d = ImageDraw.Draw(s.im); Y = round(y)
    for ex in ((23,) if left else (22, 27)): d.rectangle((ex, Y, ex + 1, Y + 1), fill=VIO) if not shut else d.line((ex, Y + 1, ex + 1, Y + 1), fill=SHEEN); shut or d.point((ex, Y), fill=W)
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def thiefs_errand(f):                                    # the raven carries a stolen shard of violet light home: big slow wing beats, the shard glows
    s = scene("Unique", f, mid=(18, 14)); b = cos(tau * s.t * 2); d = ImageDraw.Draw(s.im)
    for i in range(3): X = 30 - ((i * 11 + f * 2) % 32); d.line((X, 8 + i * 8, X + 5, 8 + i * 8), fill=(220, 202, 230))
    y = 17.6 + 1.6 * b; g = .5 + .5 * sin(tau * s.t * 2); s.e.ellipse((20 - g, y - 3 - g, 28 + g, y + 6 + g), fill=(70, 30, 100)); s.bake(); raven(s, 13, y, .92, b, -.08, 1 + .14 * g); return finish(s)
def one_feather_falls(f):                                # one black feather as long as a boat rocks down (0-5), stands on its quill for a heartbeat (6-7), a dark crescent cut runs out over the ground (8-11), it bursts to down
    s = scene("Unique", f, ground=22, mid=(16, 10)); sw = (.62, .4, -.1, -.5, -.2, .1, 0, 0, 0, 0, .04, -.04)[f] if f < 12 else 0; y = (12, 15.4, 18.6, 20, 22, 23, 24, 24, 24, 24, 24, 24)[f] if f < 12 else 24; w = {8: 7, 9: 9.4, 10: 11.6, 11: 13.4}.get(f)
    if f < 12: s.e.ellipse((16 - 6, 23, 16 + 6, 26), fill=(0, 0, 0)); p = Pen(); quill(p, 16 + sw * 12 * (1 if f < 6 else 0), y, pi - sw, 22, 9, .16); s.put(p)
    if w:
        for v in (-1, 1): p = Pen(); cx = 16 + v * (w - 9); slash(p, cx, 15.4, 9.6, v * pi / 2 - 1.25, v * pi / 2 + 1.25, 4.6, OLD, False); slash(p, cx - v * .9, 15.4, 9.6, v * pi / 2 - 1.15, v * pi / 2 + 1.15, 3.6, INK, False); s.put(p)
    if 12 <= f < 15:
        r = random.Random(3); u = (f - 11) / 4; p = Pen()
        for i in range(11): X, Y = 16 + r.uniform(-4, 4) * (1 + 2.4 * u), 24 - i * 2 + 5 * u; a = r.uniform(0, 6) + u; P = at(X, Y, a); p.poly([P(-2.6 * (1.2 - u)), P(0, 1.3), P(2.6 * (1.2 - u)), P(0, -1.3)], NIGHT if i % 2 else SHEEN)
        s.put(p)
    if f in (14, 15): p = Pen(); quill(p, 16 + 8.4 + (15 - f) * 1.4, 8 if f == 15 else 2, pi - .7, 22, 9, .16); s.put(p)
    return finish(s)
def dead_tree_roost(f):                                  # a crooked black tree before the pale sky; pairs of violet eyes open one after another along its branches (1-8), all of them blink, all of them close
    s = scene("Unique", f, ground=26, mid=(16, 11)); p = Pen(); g = (.86, .95, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .95, .88)[f]; Y = lambda y: 27 - (27 - y) * g
    T = lambda pts, w0, w1: [p.line([(pts[i][0], Y(pts[i][1])), (pts[i + 1][0], Y(pts[i + 1][1]))], c, max(.9, w0 + (w1 - w0) * i / (len(pts) - 1)) * k) for c, k in ((INK, 1),) for i in range(len(pts) - 1)]
    T([(15.4, 28), (14.6, 22), (17, 17), (15, 11), (17, 5)], 6, 1.4); T([(16, 19), (21, 15.6), (24, 16.4), (28, 13)], 3, 1); T([(15, 21), (9.6, 18.6), (7.6, 14), (4, 13)], 3, 1); T([(15.6, 12), (10.6, 9), (9.4, 5), (6, 4)], 2.2, .9); T([(16, 12.6), (21, 9.6), (21.6, 6), (26, 4.4)], 2.2, .9); T([(24, 16.4), (26.4, 20)], 1.6, .9); T([(7.6, 14), (4.6, 18)], 1.6, .9); p.poly([(11, 28.4), (14, 24), (18, 24), (21, 28.4)], INK); s.put(p); d = ImageDraw.Draw(s.im); d.line((15, int(Y(20)), 15, 27), fill=NIGHT)
    for i, (x, y) in enumerate(((14, 20), (23, 14), (7, 15), (20, 7), (10, 7), (26, 11), (4, 11), (15, 11))):
        o = 1 + i * .95 <= f <= 14 - i * .22; y = int(Y(y))
        if not o or f == 11: continue
        d.rectangle((x - 1, y - 1, x + 5, y + 2), fill=INK); [d.rectangle((X, y, X + 1, y + 1), fill=(206, 140, 255)) for X in (x, x + 3)]; [d.point((X, y), fill=W) for X in (x, x + 3)]
    return finish(s)
def folded_cloak(f):                                     # a cloak folded like a paper bird: a great raven of flat folds shoots by, feathers peel off its tail (0-10); it opens to a cloak (12-13) and folds again
    s = scene("Unique", f, mid=(22, 15)); d = ImageDraw.Draw(s.im); [d.line((X, y, X + 7, y), fill=(222, 204, 232)) for y, o in ((7, 0), (13, 13), (22, 6), (26, 20)) for X in (28 - (f * 4 + o) % 32,)]; y = 16 + 1.1 * sin(tau * s.t * 2); w = 1.4 * sin(tau * s.t * 4); o = (0,) * 11 + (.5, 1, 1, .6, .25); o = o[f]; x = -2 * o
    if o < .55:                                          # folds: far wing, tail, body, near wing, head
        p = Pen(); p.poly([(12 + x, y - 1), (6 + x, y - 11 + w), (20 + x, y - 3)], (66, 54, 104)); s.put(p); p = Pen(); p.poly([(13 + x, y - 1), (3, y - 3), (6, y + .6), (3, y + 4), (14 + x, y + 3)], INK); p.poly([(13 + x, y - 1), (3, y - 3), (6, y + .6)], SHEEN); s.put(p)
        p = Pen(); p.poly([(10 + x, y), (21 + x, y - 4), (28 + x, y - 1), (20 + x, y + 5)], NIGHT); p.poly([(10 + x, y), (21 + x, y - 4), (22 + x, y)], SHEEN); p.poly([(23.4 + x, y - 3.2), (29.4 + x, y + .6), (23 + x, y + 2)], OLD); s.put(p); p = Pen(); p.poly([(11 + x, y + 1), (21 + x, y - 1), (9 + x, y + 12 - w)], PLUM); p.poly([(16 + x, y), (21 + x, y - 1), (9 + x, y + 12 - w)], (56, 26, 78)); s.put(p); d = ImageDraw.Draw(s.im); d.rectangle((21 + x, round(y - 2), 22 + x, round(y - 1)), fill=VIO)
        p = Pen(); [p.poly([P(-2.4), P(0, 1), P(2.4), P(0, -1)], NIGHT) for i in range(3) for u in ((s.t * 2 + i / 3) % 1,) for P in (at(8 - 7 * u, y + (i - 1) * 5 + 2 * u, 1.2 + i + 3 * u),)]; s.put(p)
    else:
        k = o; h = 11 * k; p = Pen(); p.poly([(16 - 4, 5), (16 + 4, 5), (16 + 11 * k, 25), (16 + 6, 28), (16, 25.6), (16 - 6, 28), (16 - 11 * k, 25)], NIGHT)
        for j in range(4): [p.poly([(X - 1.8, 9 + j * 4.6), (X + 1.8, 9 + j * 4.6), (X, 13.4 + j * 4.6)], SHEEN if (i + j) % 2 else INK) for i in range(-2, 3) for X in (16 + i * (2 + j * .8) * k,)]
        p.rect(11.4, 4, 20.6, 6.4, OLD); s.put(p); small_star(s.im, 16, 6, (255, 226, 150), 5)
    return finish(s)
def shiny_thing(f):                                      # a gold coin with a raven's head turns on a fine chain and throws light (0-8); dark claws come up and close on it (9-12), and let go
    s = scene("Unique", f, (120, 92, 150), (40, 26, 66), (16, 16)); a = tau * s.t; c = cos(a); w = max(.13, abs(c)); y = 16.4 + .5 * sin(2 * a); g = (0, 0, 0, 0, 0, 0, 0, 0, .2, .55, .9, 1, .9, .5, .2, 0)[f]
    p = Pen(); [p.oval(16 + (.7 if i % 2 else -.7), 3.4 + i * 1.6, .9, OLD) for i in range(3)]; s.put(p); p = Pen(); p.oval(16 + 1.4 * (1 if c > 0 else -1) * (1 - w), y, 9.6 * w + .8, dim(OLD, .45), 9.6); p.oval(16, y, 9.4 * w, OLD, 9.4); p.oval(16, y, 7.8 * w, dim(OLD, .3), 7.8); p.oval(16, y, 7.2 * w, (240, 196, 104), 7.2); s.put(p)
    if w > .35:                                          # the raven's head, struck into the gold
        X = lambda v: 16 + v * c; p = Pen(); p.poly([(X(-5), y + 5.4), (X(-4.4), y - 1), (X(-2), y - 4.4), (X(1.4), y - 4), (X(5.8), y - .6), (X(2), y + .4), (X(2.4), y + 5.4)], (96, 52, 60)); s.put(p, False); d = ImageDraw.Draw(s.im); d.point((round(X(-.4)), round(y - 2)), fill=(255, 236, 170))
    if w > .8 or w < .3: [s.e.line(v, fill=(255, 230, 150)) for v in (((9, 7, 9, 13), (6, 10, 12, 10)) if w > .8 else ((16, 5, 16, 27), (13, 16, 19, 16)))]
    for i in range(3): u = a + i * tau / 3; s.e.rectangle((15.5 + 12 * sin(u), 24.6 + 2 * cos(u), 17 + 12 * sin(u), 25.6 + 2 * cos(u)), fill=(200, 160, 80))
    if g:
        s.bake()
        for sx, bx in ((-1, 9), (1, 23), (0, 16)): h = 28.4 - (24.6 if sx else 13) * g * .74; p = Pen(); q = bez((16 + sx * 4, 31), (16 + sx * 15.6, 24 - 4 * g), (16 + sx * (9 - 4.4 * g), h)) if sx else bez((16, 31), (16, 26), (16, h)); [p.line([q[i], q[i + 1]], NIGHT if i < 9 else INK, 4.4 - 3.4 * i / 14) for i in range(14)]; p.line([(x_ - .6, y_) for x_, y_ in q[2:9]], SHEEN, .9); s.put(p)
    return finish(s)
def unkindness_of_ravens(f):                             # out of a gold ring with a violet night in it pours the flock: the first raven flies straight at us with beating wings, the others spread to both sides
    s = scene("Unique", f, (236, 218, 234), (128, 100, 164), (16, 8)); b = cos(tau * s.t * 2); p = Pen(); ring(p, 16, 9, 5.6, 5.6, OLD, 1.7); p.oval(16, 9, 4.7, (70, 30, 100)); s.put(p); it = sorted(((i / 6 + s.t) % 1, i) for i in range(6))
    for u, i in it:                                      # the flock: small double hooks that grow
        v = 1 if i % 2 else -1; X, Y = 16 + v * (1 + 14.6 * u), 9 - 5 * sin(pi * u * .9) + 16 * u ** 2.4; z = 1.4 + 3.6 * u; h = z * (.3 + .6 * sin(tau * (s.t * 3 + i * .3))); p = Pen(); p.poly([(X, Y + z * .3), (X - z * .7, Y - h), (X - z * 1.6, Y + h * .3), (X - z * .7, Y - h + z * .5), (X, Y + z * .9), (X + z * .7, Y - h + z * .5), (X + z * 1.6, Y + h * .3), (X + z * .7, Y - h)], NIGHT); s.put(p, u > .55)
    y = 18.4 - .9 * b; p = Pen(); p.poly([(13.4, y + 4), (18.6, y + 4), (20.4, y + 10), (16, y + 9), (11.6, y + 10)], INK); s.put(p); p = Pen()
    for v in (-1, 1):                                    # wings: arm up and out, five fingers at the trailing edge
        S_, E, T = (16 + v * 2, y - 1), (16 + v * 7.4, y - 2.6 - 5 * b), (16 + v * 12.6, y - .6 - 7.4 * b); q = [(16 + v * 12.4, y + 4 - 6.4 * b), (16 + v * 10.4, y + 2.4 - 4.6 * b), (16 + v * 9.6, y + 6.4 - 4.4 * b), (16 + v * 7.4, y + 3.6 - 2.8 * b), (16 + v * 6.4, y + 7.4 - 2 * b), (16 + v * 4.6, y + 4.4), (16 + v * 2, y + 5)]
        p.poly([S_, E, T] + q, NIGHT); p.line([S_, E, T], SHEEN, 1.7)
    s.put(p); p = Pen(); p.oval(16, y + 2, 3.7, INK, 5.2); p.oval(16, y + 1, 2.6, NIGHT, 3.6); [p.line([(16 + v * 1.6, y + 6), (16 + v * 2, y + 8.6)], OLD, 1.2) for v in (-1, 1)]; s.put(p); px(s.im, [".hNNNNh.", "hNNNNNNh", "NVWNNWVN", "NVVOOVVN", ".NNOOoN.", "...OOo..", "....o..."], 12, y - 7, {"h": SHEEN, "N": NIGHT, "V": VIO, "W": W, "O": OLD, "o": dim(OLD, .4)}); return finish(s)


ICONS = [("ravenshot_black_quill", "Black Quill", "Extra", "Attack. A feather shot like an arrow leaves a cut with stars in the daylight.", black_quill),
         ("ravenshot_night_plumage", "Night Plumage", "Extra", "Passive. The night sky lives in the feathers of the cloak: night vision.", night_plumage),
         ("ravenshot_two_omens", "Two Omens", "Unique", "They and the raven on their shoulder. Wakes five passives and holds six attacks.", two_omens),
         ("ravenshot_thiefs_errand", "Thief's Errand", "Unique", "Attack. The raven carries a stolen shard of light home.", thiefs_errand),
         ("ravenshot_one_feather_falls", "One Feather Falls", "Unique", "Attack. A feather as long as a boat rocks down; where it stands, everything is cut.", one_feather_falls),
         ("ravenshot_dead_tree_roost", "Dead Tree Roost", "Unique", "Attack. Violet eyes open on every branch of a bare black tree.", dead_tree_roost),
         ("ravenshot_folded_cloak", "Folded Cloak", "Unique", "Attack. The cloak folds like paper to a raven and shoots by.", folded_cloak),
         ("ravenshot_shiny_thing", "Shiny Thing", "Unique", "Attack. A gold coin turns on its chain until the claws close.", shiny_thing),
         ("ravenshot_unkindness_of_ravens", "Unkindness of Ravens", "Unique", "Attack, the big one. A stream of ravens pours out of a far ring and over our heads.", unkindness_of_ravens)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Ravenshot icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
