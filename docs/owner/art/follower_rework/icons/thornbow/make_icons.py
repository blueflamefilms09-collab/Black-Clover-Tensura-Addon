"""Thornbow Scout icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
RIM, BARK, LEAF, ROSE, BERRY, STRING = (127, 180, 232), (142, 86, 62), (106, 172, 70), (250, 244, 240), (214, 40, 58), (176, 228, 255)
COPPER, SKIN, LEATHER, CLOAK, SCARF, HEART = (206, 92, 48), (236, 180, 144), (132, 66, 56), (76, 98, 116), (104, 156, 220), (255, 200, 60)
icon_kit.HEADS["scout"] = ["...LLHHHH...", "..LHHLHHHHD.", ".LLHLHHLHHHD", "HLHLHHLHHHHD", "SHHLSHHSHHDS", "SSHSSSHSSHSS", ".SSWBSSSWBS.", ".HSWBSSSWBS.", ".HSSSSSSSsD.", ".HSSSMMSsHD.", ".H..SSSs..D."]
SCOUT = Look(skin=SKIN, hair=COPPER, eye=(190, 30, 50), top=LEATHER, leg=(66, 50, 56), trim=SCARF, boot=(86, 52, 44), front="scout", cape=CLOAK)


def scene(kind, f=0, inner=(40, 74, 50), outer=(12, 24, 28), mid=(16, 15)):      # the green dark inside a hedge
    s = Scene(kind, RIM, f); q = s.im.load(); r = random.Random(11)
    for y in range(32):
        for x in range(32): q[x, y] = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 17) + (255,)
    for _ in range(16): x, y = r.randrange(4, 27), r.randrange(4, 27); c = mix(q[x, y][:3], (70, 120, 64), .3) + (255,); q[x, y] = q[x + 1, y] = q[x, y + 1] = c
    return s
def finish(s):                                           # a red berry with a leaf in each corner of the rim
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1):
            for a, b, c in ((1, 1, BERRY), (2, 1, BERRY), (1, 2, BERRY), (2, 2, dim(BERRY)), (3, 1, LEAF), (4, 1, LEAF), (1, 3, LEAF), (1, 4, LEAF)): d.point((31 - a if sx else a, 31 - b if sy else b), fill=c)
            d.point((31 - 1 if sx else 1, 30 if sy else 1), fill=(255, 150, 150))
    return im
def leaf(p, x, y, a, ln, c=LEAF, w=.5):                  # one leaf, root at (x, y): lit half, dark half
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + (dx * v + dy * u * w) * ln, y + (dy * v - dx * u * w) * ln); lo = 1 if dy * .5 - dx * .8 > 0 else -1
    p.poly([at(0), at(.4, .7), at(1), at(.4, -.7)], dim(c)); p.poly([at(0), at(.4, -.7 * lo), at(1)], lit(c, .3))
def briar(p, pts, w=2, step=4, c=BARK, th=2.6, seed=0):  # a thorny branch along points
    p.line(pts, dim(c, .5), w); p.line([(x - w * .15, y - w * .2) for x, y in pts], c, w * .62); d = 0; k = seed
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        L = hypot(x1 - x0, y1 - y0) or 1; d += L
        if d >= step: d = 0; k += 1; g = 1 if k % 2 else -1; nx, ny = -(y1 - y0) / L * g, (x1 - x0) / L * g; ux, uy = (x1 - x0) / L, (y1 - y0) / L; p.poly([(x1 - ux * 1.1, y1 - uy * 1.1), (x1 + nx * (th + w / 2) + ux, y1 + ny * (th + w / 2) + uy), (x1 + ux * 1.1, y1 + uy * 1.1)], lit(c, .45))
def rose(s, x, y, r, o=1, a=0):                          # wild rose, five white petals, golden heart; o 0 (bud) .. 1 (open)
    p = Pen()
    if o < .25: p.oval(x, y, r * .32, dim(LEAF, .2), r * .4); p.oval(x, y - r * .14, r * .22, ROSE, r * .3); s.put(p); return
    R = r * (.4 + .6 * o)
    for i in range(5):                                   # one after the other, so each petal keeps its own edge
        b = a + tau * i / 5; X, Y = x + sin(b) * R * .56, y - cos(b) * R * .56; p.oval(X, Y, R * .47, (150, 124, 176)); p.oval(X - .03 * R, Y - .04 * R, R * .36, ROSE); p.oval(X - sin(b) * R * .16, Y + cos(b) * R * .16, R * .16, (255, 206, 214))
    p.oval(x, y, R * .3, (206, 128, 30)); p.oval(x - .04 * R, y - .05 * R, R * .22, HEART); s.put(p)
def arrow(p, x, y, a, ln, w=1.5, hw=2.6, fl=True):       # point at (x, y): ice-blue head, dark shaft, blue vanes
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + dx * v + dy * u, y + dy * v - dx * u); p.line([at(-ln), at(-4)], (196, 150, 104), w); p.poly([at(0), at(-5.6, hw), at(-4.2)], (112, 178, 236)); p.poly([at(0), at(-5.6, -hw), at(-4.2)], (230, 248, 255))
    if fl: [p.poly([at(-ln + 5), at(-ln + 3, u), at(-ln - 1, u), at(-ln + 1)], c) for u, c in ((-2.4, lit(SCARF, .6)), (2.4, SCARF))]
def leaves(s, pts, seed=0, c=LEAF, sz=6):                # a mass of hedge leaves, each with its own light
    p = Pen(); r = random.Random(seed)
    for x, y in pts: k = r.uniform(-.15, .2); leaf(p, x, y, r.uniform(0, tau), sz * r.uniform(.8, 1.15), mix(c, (190, 214, 90) if k > 0 else (24, 60, 48), abs(k) * 3), .62)
    s.put(p)


# ---------------------------------------------------------------- Extra: still
def briar_shot(f):                                       # the arrow in flight, a briar growing round its shaft like a corkscrew
    s = scene("Extra", inner=(52, 92, 66), mid=(18, 14)); d = (.707, -.707); at = lambda v, u=0: (4 + d[0] * v + d[1] * u, 28 + d[1] * v - d[0] * u); w = tau * 1.62 / 21; q = [at(1 + i * .5, 5.4 * sin(i * .5 * w)) for i in range(43)]; fr = [cos(i * .5 * w) > 0 for i in range(43)]; V = (190, 104, 78)
    def part(front):
        p = Pen(); run = []
        for i in range(44):
            if i < 43 and fr[i] == front: run.append(q[i])
            elif run: len(run) > 1 and briar(p, run, 2.6, 3.4, V if front else dim(V, .5), 2.8, i); run = []
        s.put(p)
    part(False); p = Pen(); p.line([at(-2), at(22)], (244, 214, 160), 2.2); p.poly([at(32.4), at(22, 5.4), at(24.4)], (104, 172, 236)); p.poly([at(32.4), at(22, -5.4), at(24.4)], (236, 250, 255)); s.put(p); part(True)
    p = Pen(); [leaf(p, *at(v, u), a, 6) for v, u, a in ((3.4, 5.6, 3.6), (9.6, -5.4, .1), (16, 5.6, 3.6), (21, -4, 1.1))]; s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
FACE = [".....LLHHHHH......", "...LLHHLHHHHHD....", "..LHHHLHHLHHHHD...", ".rLHHLHHLHHHLHHD..", "rRHHLHHHLHHHHLHD..", "RrGHLHHLHHSHHHHD..", "SSGHHHSLHSSSHHHDSS", ".SSHHKKSSSSKKHHSS.", "..SSHWESSSSWEHHs..", "...HHWESSSSWEHHD..", "...HHfSSSSSSfHHD..", "...HHSfSSSSfSHHD..", "...HHSSSMMSSsHD...", "...HD.SSSSSs.HD...", "...H...ssss...D...", "...cCCUUUUUUCCc...", "..CCCUUuUUuUUCCCc.", ".CCCCCUUUUUWWCCCcc", "CCCCCCLLLLWIIWCCcc", "CCCCCcLLLLLWWCCccc"]
def hedge_walker(f):                                     # the leaves part and there they are (3-9), the ponytail swings, one look; then the hedge closes again
    s = scene("Unique", f, mid=(16, 13)); o = ease(span(f, .5, 4.5)) * (1 - ease(span(f, 10, 14.6))); w = 2.2 * sin(tau * s.t)
    p = Pen(); [p.line([(18, 6), (22, 4 + i * .4), (25.4 + w * .4, 7 + i), (26 + w - i * .7, 15 + i)], c, b) for i, (c, b) in enumerate(((dim(COPPER, .45), 5), (COPPER, 3.4), (lit(COPPER, .35), 1.3)))]; p.rect(17, 4, 20, 7, (56, 60, 76)); s.put(p)
    r = [v.replace("WE", "HH" if i == 8 else "KK").replace("fS", "fS") if f in (11, 12) and i in (8, 9) else v for i, v in enumerate(FACE)] if f in (11, 12) else FACE
    if f in (11, 12): r = [v.replace("SWES", "SSSS") for v in r]
    px(s.im, r, 6, 6 + (f in (5, 6, 7) and -1), {"L": lit(COPPER, .4), "H": COPPER, "D": dim(COPPER, .4), "S": SKIN, "s": dim(SKIN, .25), "K": (70, 26, 36), "W": W, "E": (206, 28, 48), "f": (206, 128, 96), "M": (190, 84, 84), "R": BERRY, "r": (255, 110, 110), "G": LEAF, "C": CLOAK, "c": dim(CLOAK), "U": SCARF, "u": lit(SCARF, .5), "I": STRING})
    for sx in (-1, 1):
        k = (1 - o) * 12 - 2.4; r = random.Random(3 + sx); leaves(s, [(16 + sx * (12.6 - k + (y % 3) * 1.1 + r.uniform(-1, 1)), y) for y in range(3, 31, 3) for _ in range(2)] + [(16 + sx * (17 - k * .8), y) for y in range(3, 31, 4)] + ([(16 + sx * (11 - k - 1), y) for y in range(4, 30, 4)] if k > 3 else []) + ([(16 + sx * (15 - k * .3), y) for y in range(4, 30, 4)] if k > 3 else []), 5 + sx)
    p = Pen(); [p.oval(x, y, 1.5, BERRY) or p.oval(x - .4, y - .5, .6, (255, 170, 170)) for x, y in ((5 + 8 * (1 - o), 25), (6.6 + 8 * (1 - o), 27), (27 - 8 * (1 - o), 27))]; s.put(p)
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def three_roses(f):                                      # three arrows strike (0-1), at each a white wild rose opens, the biggest in front (2-6), they stand (6-10), fold and fade
    s = scene("Unique", f, mid=(15, 17))
    for i, (x, y, r, a) in enumerate(((7.6, 8.6, 5.2, .3), (24.4, 9, 5.6, .9), (15.6, 18.6, 10.4, 0))):
        t = i * .7; back = 16 * (1 - pop(span(f, t - 2, t + .6))) if f < 12 else 0; o = .4 + .6 * ease(span(f, t + .4, t + 4)) * (1 - ease(span(f, 11 + t * .5, 14.4 + t * .5))); g = .94 + .06 * sin(tau * s.t * 2)
        if f == 15: back = 14 - i * 3
        p = Pen(); dx, dy = (-.45, .3, .5)[i], -1; L = (9, 9, 17)[i]; p.line([(x + dx * back, y + dy * back), (x + dx * (L + back), y + dy * (L + back))], (206, 158, 110), 1.6); X, Y = x + dx * (L + back), y + dy * (L + back); [p.poly([(X, Y), (X + dx * -5 + u, Y + 5), (X + dx * -2 + u * 1.2, Y + 1)], c) for u, c in ((-2.6, lit(SCARF, .5)), (2.6, SCARF))]; s.put(p)
        if o > .1: p = Pen(); [leaf(p, x, y, a + b, r * 1.25 * o) for b in (.9, 2.4, -1.6, -2.7)]; s.put(p)
        o > .05 and rose(s, x, y, r * g, o, a + .25 * sin(tau * s.t))
    return finish(s)


def snare_root(f):                                       # a foe's legs from close by: two loops of root stand up wide (0-3), close like a noose and tighten (4-6), it tugs (7-10), they let go
    s = scene("Unique", f, mid=(16, 14)); p = Pen(); p.rect(0, 25, 32, 32, (92, 62, 46)); p.rect(0, 25, 32, 26.2, (140, 96, 60)); s.put(p); C, c = (214, 88, 80), (190, 134, 82)
    t = ease(span(f, 1.4, 5.4)) * (1 - ease(span(f, 11.6, 15))); tug = {7: 1, 8: -1, 9: 1, 10: -1}.get(f, 0)
    loops = [(20.6 - .6 * t, 12 - 3.6 * t, 3.6 - .8 * t, .26 * (.3 + .7 * t)), (15.4 - 1.4 * t, 10.6 - 2.8 * t, 3.2 - .8 * t, -.3 * (.3 + .7 * t))]
    def half(i, a, b, col, w): y, r, ry, k = loops[i]; p = Pen(); q = [(16 + tug * .5 + r * cos(tau * v / 32), y + ry * sin(tau * v / 32) + k * r * cos(tau * v / 32)) for v in range(a, b + 1)]; briar(p, q, w, 5, col, 2.8, i); s.put(p)
    p = Pen(); [p.limb(q, dim(c, .25), 3) for q in ([(2.6, 30), (3, 24), (16 - loops[0][1], 19)], [(29.6, 30), (29, 20), (16 + loops[1][1], 13)])]; s.put(p)
    [half(i, 16, 32, dim(c, .4), 2.6) for i in (0, 1)]
    for x in (11, 21):                                   # two horned-shade legs with claws
        X = x + (16 - x) * .22 * t; k = tug * .7; p = Pen(); p.poly([(X - 3 + k, 0), (X + 3 + k, 0), (X + 2.4, 24), (X - 2.6, 24)], C); p.poly([(X + 1 + k, 0), (X + 3 + k, 0), (X + 2.4, 24), (X + .8, 24)], dim(C)); p.poly([(X - 2.6, 22), (X + 2.6, 22), (X + 3, 27.8), (X - 5, 27.8), (X - 4.6, 24.6)], C); p.poly([(X - 5, 26.4), (X + 3, 26.4), (X + 3, 27.8), (X - 5, 27.8)], dim(C)); [p.rect(X - 5 + v, 26.2, X - 3.8 + v, 27.8, BONE) for v in (0, 2.6, 5.2)]; s.put(p)
    [half(i, 0, 16, c, 3) for i in (0, 1)]
    p = Pen(); leaf(p, 16 - loops[0][1], 18, 3.6, 6); leaf(p, 16 + loops[1][1] - 1, 11.4, 2.6, 6); s.put(p)
    return finish(s)


def hedge_gap(f):                                        # a clipped hedge under the evening sky (0), it parts like a curtain (1-4), they fly through it (3-9), it falls shut behind them
    s = scene("Unique", f, (150, 170, 196), (66, 88, 136), (16, 10)); o = ease(span(f, .2, 4)) * (1 - ease(span(f, 9.6, 14))); x = -7 + 38 * span(f, 1.2, 11.8)
    p = Pen(); p.rect(0, 26, 32, 32, (74, 58, 44)); p.rect(0, 26, 32, 27, (120, 150, 70)); s.put(p)
    def side(sx):
        k = 10.6 * o; r = random.Random(8 + sx); p = Pen(); X = 16 + sx * k; p.rect(min(X, X + sx * 20), 11, max(X, X + sx * 20), 27, (30, 66, 42)); s.put(p); leaves(s, [(16 + sx * (1 + k + v * 3.2 + r.uniform(-1, 1)), y + r.uniform(-1, 1)) for v in range(5) for y in range(12, 28, 3)], 20 + sx, mix(LEAF, (40, 120, 60), .2), 5.4)
    side(-1)
    for i in range(5): u = (s.t * 2 + i / 5) % 1; o > .3 and s.e.line((30 - 28 * u, 6 + i * 4, 33 - 28 * u, 6 + i * 4), fill=(90, 110, 90))
    s.bake()
    if 2 <= f <= 11:
        b = -2.6 * sin(pi * span(f, 2, 10)); X = x; p = Pen(); q = [(X + 3, 9.6 + b), (X - 2, 7 + b), (X - 8, 9 + b + sin(f)), (X - 12, 7.6 + b - sin(f))]; p.line(q, dim(COPPER, .4), 4.4); p.line(q, COPPER, 3); p.line(q[:3], lit(COPPER, .4), 1.1); s.put(p)
        run = ((-1, 1), (-.5, .7), (.8, -1))[f % 3]; body, _ = figure(SCOUT, X, 27.4 + b, s.t, arms=((-1.3, -1.7), (1.5, 1.9)), legs=run, lean=2.6); px(body, [".R", "RR"], X + 2.6 - 6, 27 + b - 18, {"R": BERRY}, False); s.paste(body)
    side(1)
    return finish(s)


def thistledown(f):                                      # the thistle swells (0-6), bursts (7-8), its down floats off in all directions (8-13), a small one grows again
    s = scene("Unique", f, (56, 60, 88), (18, 20, 44), (16, 13)); k = (.62, .68, .74, .82, .9, .97, 1.04, 1.12, .0, 0, 0, .2, .3, .42, .5, .56)[f]; P = (182, 84, 214); cy = 28 - 12 * (max(k, .8) if k else .8) ; sh = (f in (5, 7)) * .8
    p = Pen(); p.line([(16, 32), (16, cy + 3)], dim(LEAF, .2), 2.6); p.line([(15.6, 32), (15.6, cy + 3)], LEAF, 1.2); leaf(p, 15.4, 29, -2, 8); leaf(p, 16.6, 29, 2, 8); s.put(p)
    if k:
        X = 16 + sh; p = Pen()
        for j, (c, m, n) in enumerate(((dim(P, .45), 1, 11), (P, .84, 9), (lit(P, .4), .6, 6))):
            for i in range(n): a = -1.15 + 2.3 * i / (n - 1); r = 13.4 * k * m * (1 if i % 2 else .86); p.poly([(X - 3 * k, cy), (X + sin(a - .1) * r * .8, cy - cos(a - .1) * r * .8), (X + sin(a) * r, cy - cos(a) * r), (X + sin(a + .1) * r * .8, cy - cos(a + .1) * r * .8), (X + 3 * k, cy)], c)
        s.put(p); p = Pen(); p.oval(X, cy + 3 * k, 6.6 * k, dim(LEAF, .3), 5.6 * k); p.oval(X - .6, cy + 2.6 * k, 5.4 * k, LEAF, 4.4 * k); [p.poly([(X + v * k - 1, cy + w * k), (X + v * 1.35 * k, cy + (w - 3) * k), (X + v * k + 1, cy + w * k)], lit(LEAF, .55)) for v, w in ((-5, 3.4), (-1.8, 2), (1.8, 2), (5, 3.4), (-3.2, 6), (3.2, 6), (0, 5.4))]; s.put(p)
    if f in (8, 9): p = Pen(); burst(p, 16, cy - 2, 11 if f == 8 else 6, P, 9, .2 * f); s.put(p)
    if 8 <= f <= 14:
        u = (f - 7) / 7
        for i in range(9):                               # seeds under silver parachutes
            a = -2 + 4 * i / 8 + (i % 2) * .15; r = 5 + 8.6 * pop(u) * (1 if i % 2 else .62); X, Y = 16 + sin(a) * r, cy - 2 - cos(a) * r + 3 * u; z = 2.9 * (1 - .45 * u); p = Pen(); p.oval(X, Y, z, (238, 240, 255)); p.cut(X, Y + z * .9, z * 1.2, z * .7); p.line([(X, Y), (X, Y + z * 1.3)], (150, 100, 60), .9); p.line([(X - z * .8, Y - .2), (X, Y + z * .8), (X + z * .8, Y - .2)], (190, 196, 226), .6); s.put(p, z > 1.6)
    return finish(s)


def berry_poultice(f):                                   # a hand full of red berries (0-2), it presses (3-5), warm red juice winds up out of it in a spiral (5-11) and sinks in; new berries
    s = scene("Unique", f, mid=(16, 12)); sq = ease(span(f, 2, 5)) * (1 - ease(span(f, 11, 14))); n = 28 * ease(span(f, 3, 6)); fade = ease(span(f, 9, 13))
    q = []
    for i in range(33): v = i / 32; a = .6 + v * tau * 1.7 + s.t * tau; q.append((16 + sin(a) * (4.6 + 6 * v), 19 - 15 * v + cos(a) * (1.4 + 1.6 * v), cos(a) > 0, v))
    def juice(front):
        p = Pen()
        for i in range(32):
            if q[i][2] == front and n * fade * 1.2 <= i < n * 1.15: w = 3.4 - 1.6 * q[i][3]; p.line([q[i][:2], q[i + 1][:2]], BERRY if front else (128, 20, 48), w)
        for i in range(32):
            if front and q[i][2] and n * fade * 1.2 <= i < n * 1.15: p.line([(q[i][0], q[i][1] - .7), (q[i + 1][0], q[i + 1][1] - .7)], (255, 140, 130), 1)
        s.put(p)
    juice(False)
    k = 1 - .45 * sq; new = 1 if f < 11 else .3 + .7 * span(f, 11, 15); p = Pen(); leaf(p, 14, 19 + 2 * sq, 3.9, 7 * new); leaf(p, 18, 19 + 2 * sq, 2.4, 7 * new); s.put(p)
    for x, y in ((11.6, 17), (20.4, 17), (16, 14.6), (13.6, 20), (18.6, 20)): p = Pen(); p.ball(16 + (x - 16) * (1 - .1 * sq), 21 + (y - 21) * k, 3.4 * k ** .5 * new, BERRY); s.put(p)
    p = Pen(); c = SKIN; g = 1.8 * sq                    # the cupped hand: thumb left, four fingers right, bracer below
    p.limb([(8, 25), (6 + g, 21), (6.6 + g * 1.3, 17.6)], c, 3.6); [p.limb([(20 + i * .8, 26), (24.4 - i * .1, 23.6 - i * 1.3), (25.4 - g + .2 * i, 20.4 - i * 1.5 + g * .5)], mix(c, dim(c), .16 * i), 3) for i in (2, 1, 0)]; s.put(p)
    p = Pen(); p.poly([(7, 23), (12, 24.6), (20, 24.6), (25, 23), (21, 29), (11, 29)], c); p.poly([(12, 26), (20, 26), (25, 23), (21, 29), (11, 29)], dim(c, .22)); p.rect(9.4, 27.4, 22.6, 32, LEATHER); s.put(p); juice(True)
    return finish(s)


def bramble_volley(f):                                   # thorn arrows hail down (0-3), arches of thick bramble shoot up, one behind the foe, two across its body (2-6), white roses open on them (4-10), all withers
    s = scene("Unique", f, (66, 74, 104), (18, 20, 40), (16, 14)); g = ease(span(f, 1.2, 5.4)) * (1 - ease(span(f, 11.6, 15))); p = Pen(); p.rect(0, 26.6, 32, 32, (74, 54, 44)); p.rect(0, 26.6, 32, 27.6, (116, 140, 70)); s.put(p); V = (176, 100, 74)
    def arch(x0, x1, h, c, w=3):
        q = []
        for i in range(25): a = pi * i / 24 * g; q.append(((x0 + x1) / 2 - (x1 - x0) / 2 * cos(a), 28.6 - h * sin(a) ** .8))
        p = Pen(); briar(p, q, w, 4.2, c, 2.8, x0); s.put(p)
    if g > .05: arch(28, 4, 21.6, dim(V, .15), 3.4)
    s.paste(foe(16 + (f in (7, 9)), 28, (206, 84, 76), arms=(.5, .6) if g < .5 else (.2, .2), hurt=.55 if f == 3 else 0))
    if g > .05: arch(3, 22.4, 9.4, V); arch(29, 9.6, 9.4, lit(V, .1))
    for x, t in ((6, 0), (25, 1), (11, 2), (20.6, 1.4)):
        y = -4 + 11 * (f - t) if f < 5 else -20 + 11 * (f - 13 - t * .5) if f >= 14 else 99
        if y < 34: p = Pen(); arrow(p, x, min(y, 27), 0, 14, 1.5, 2.6); s.put(p)
    o = ease(span(f, 3, 5.6)) * (1 - ease(span(f, 11, 13.4)))
    if o > .1: rose(s, 16, 7.4, 4.6, o, .2); rose(s, 5.8, 15, 4.2, o, .5); rose(s, 26.2, 15, 4.2, o, 0)
    return finish(s)


ICONS = [("thornbow_briar_shot", "Briar Shot", "Extra", "An arrow with a briar growing round it like a corkscrew.", briar_shot),
         ("thornbow_walker_of_the_hedge", "Walker of the Hedge", "Unique", "The hedge parts and there they are. Wakes five passives and holds six attacks.", hedge_walker),
         ("thornbow_three_wild_roses", "Three Wild Roses", "Unique", "Attack. Three arrows strike, a white wild rose opens at each.", three_roses),
         ("thornbow_snare_root", "Snare Root", "Unique", "Attack. Loops of root close like a noose round the foe's legs.", snare_root),
         ("thornbow_hedge_gap", "Hedge Gap", "Unique", "Attack. A hedge opens like a curtain and they fly through.", hedge_gap),
         ("thornbow_thistledown", "Thistledown", "Unique", "Attack. A thistle swells, bursts, and its down drifts away.", thistledown),
         ("thornbow_berry_poultice", "Berry Poultice", "Unique", "Attack. Berries are pressed in the hand, warm red juice winds up out of it.", berry_poultice),
         ("thornbow_bramble_volley", "Bramble Volley", "Unique", "Attack, the big one. Thorn arrows fall and arches of bramble close over the foe.", bramble_volley)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Thornbow Scout icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
