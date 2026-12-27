"""Sparkwright Apprentice icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
SPARK, COPPER, BRASS, COAT, CYAN, STEEL_, HAIR, SKIN = (255, 154, 60), (198, 112, 62), (232, 178, 84), (52, 82, 190), (110, 226, 255), (190, 200, 216), (216, 96, 40), (238, 190, 154)
RED, SOOT, WOOL = (222, 48, 52), (66, 46, 50), (240, 234, 220)


def scene(kind, f=0, inner=(28, 84, 116), outer=(8, 26, 50), mid=(16, 16)):      # a blueprint: every plan of theirs starts on this paper
    s = Scene(kind, SPARK, f); q = s.im.load()
    for y in range(32):
        for x in range(32): b = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18); q[x, y] = mix(b, (150, 210, 232), .2 if x % 6 == 3 or y % 6 == 3 else 0) + (255,)
    return s
def finish(s):                                           # copper corner plates with a slotted screw
    im = s.done(); d = ImageDraw.Draw(im)
    for x in (1, 28):
        for y in (1, 28): d.rectangle((x, y, x + 2, y + 2), fill=BRASS); d.line((x, y, x + 2, y), fill=lit(BRASS, .7)); d.line((x + 2, y + 1, x + 2, y + 2), fill=COPPER); d.line((x, y + 2, x + 2, y), fill=SOOT)
    return im
def arc(p, x0, y0, x1, y1, seed, bend=2, w=2, c=SPARK):  # soft living bolt: a curve with a slow wave, no zigzag sticks
    r = random.Random(seed); ph, n = r.uniform(0, tau), 14; L = hypot(x1 - x0, y1 - y0) or 1; nx, ny = -(y1 - y0) / L, (x1 - x0) / L; q = [(x0 + (x1 - x0) * i / n + nx * k, y0 + (y1 - y0) * i / n + ny * k) for i in range(n + 1) for k in [bend * sin(pi * i / n) * (sin(ph + i * .9) + .5 * sin(ph * 2 + i * 1.9))]]; p.line(q, c, w); p.line(q, (255, 250, 226), w * .5); return q
def orb(s, x, y, r, t=0, hot=0):                         # the ball of orange-white light with its cyan sparks
    p = Pen(); p.oval(x, y, r, (236, 104, 34)); p.oval(x, y, r * .82, (255, 176, 62)); p.oval(x - r * .1, y - r * .1, r * .58, (255, 232, 140)); p.oval(x - r * .15, y - r * .15, r * (.3 + .2 * hot), W); s.put(p); p = Pen()
    for i in range(3): a = t * tau + i * tau / 3; arc(p, x + sin(a) * r * .8, y - cos(a) * r * .8, x + sin(a + .6) * r * 1.55, y - cos(a + .6) * r * 1.55, int(t * 16) + i, 1, 1.1, CYAN)
    s.put(p, False)
def glove(s, x, y, k=1, up=1):                           # gauntlet from the side, fingers to the right; up = 1: thumb below
    P = lambda q: [(x + u * k, y + v * k * up) for u, v in q]; p = Pen(); p.poly(P([(-12, -4.4), (-7, -4.6), (-7, 4.6), (-12, 4.4)]), WOOL); p.poly(P([(-12, 1), (-7, 1), (-7, 4.6), (-12, 4.4)]), dim(WOOL, .25)); s.put(p)
    p = Pen(); [p.limb(P(q), c, 2.5 * k) for q, c in (([(3, -3.4), (7, -4.4), (10, -3)], COPPER), ([(3, -.8), (8, -1.2), (11, 0)], COPPER), ([(3, 2), (7, 2.2), (9.6, 3.2)], dim(COPPER, .2)), ([(0, 4), (3, 6.4), (6, 6.4)], dim(COPPER, .15)))]; s.put(p)
    p = Pen(); p.poly(P([(-8, -5.2), (2, -5.4), (4.6, -3.4), (4.6, 3.4), (1, 5.4), (-8, 5.2)]), BRASS); p.poly(P([(-8, -5.2), (2, -5.4), (4.6, -3.4), (-8, -3.4)]), lit(BRASS, .5)); p.poly(P([(-8, 2.6), (4.6, 2.2), (1, 5.4), (-8, 5.2)]), COPPER); p.oval(*P([(-2, -.4)])[0], 2.7 * k, SOOT); p.oval(*P([(-2, -.4)])[0], 1.7 * k, (255, 170, 70)); s.put(p)
FACE = ["....H..HL..H....", ".H.HLHHLLHHLH.H.", ".HHHLHHLLHHLHHD.", "HHLHHLHLLHLHHLHD", "HLLHLLHLHHLLHLHD", ".HLHLLHHLHLHHHD.", "HHLHHHHHHHHHHLHD", "HLHHSHHSSHHSHHHD", ".HHKKKSSSSKKKHD.", "HHSSWASSSSWASsHD", ".HSSWASSSSWASsH.", "HHSSSSSSSSSSuuHD", ".HSKKWWWWWWKusH.", "..SSKWWWWWKSSs..", "...SSKKKKKSSs...", ".CCC.SSSSss.CCc.", "CClCTWWggWWTClCc", "CClCCTgGGgTCClCc", "CCCCCgGGGGgCCCcc"]
def face(s, x, y, gog, glow=0, t=0):                     # gog = how far the goggles are down: 0 on the forehead, 4 over the eyes
    px(s.im, FACE, x, y, {"H": HAIR, "L": (255, 158, 84), "D": dim(HAIR, .4), "S": SKIN, "s": dim(SKIN, .25), "K": (84, 34, 32), "W": W, "A": (232, 146, 30), "u": (110, 78, 74), "C": COAT, "c": dim(COAT), "l": lit(COAT, .35), "T": BRASS, "g": (176, 140, 100), "G": (206, 172, 128)})
    B = mix((40, 100, 220), (190, 255, 255), glow); px(s.im, ["tttttttttttt", ".oooo..oooo.", "oBwBBooBwBBo", "oBBBBooBBBBo", ".oooo..oooo."], x + 2, y + 4 + gog, {"t": SOOT, "o": BRASS, "B": B, "w": W})
def coil(s, x, y0, y1, w=5, ball=3, lean=0):             # Tesla coil: riveted foot at y0, copper windings, steel ball on top at y1
    p = Pen(); n = int((y0 - y1) / 1.5)
    for i in range(n): u = i / n; X = x + lean * u; ww = w / 2 * (1.15 - .35 * u); Y = y0 - (y0 - y1) * u; p.rect(X - ww, Y - 1.5, X + ww, Y, (COPPER, dim(COPPER, .42))[i % 2]); i % 2 == 0 and p.rect(X - ww, Y - 1.5, X - ww * .2, Y, lit(COPPER, .45))
    s.put(p); p = Pen(); p.ball(x + lean, y1 - ball * .5, ball, STEEL_); s.put(p)


# ---------------------------------------------------------------- Extra: still
def test_discharge(f):                                   # both gauntlets held out one above the other, a thick smooth beam leaves between them, soft side branches
    s = scene("Extra", mid=(22, 16)); p = Pen(); beam(p, 13, 16, 34, 16, 10.4, (255, 140, 40), .3); s.put(p); p = Pen(); p.line([(19, 12), (21.6, 8.4), (25, 7.4), (27.6, 4.6)], CYAN, 1.7); p.line([(19, 20), (21.6, 23.6), (25, 24.6), (27.6, 27.4)], CYAN, 1.7); p.line([(19, 12), (21.6, 8.4), (25, 7.4)], W, .7); p.line([(19, 20), (21.6, 23.6), (25, 24.6)], W, .7); s.put(p)
    glove(s, 10.6, 8.4, .82, 1); glove(s, 10.6, 23.6, .82, -1); p = Pen(); p.oval(14.4, 16, 4.6, (255, 196, 90)); p.oval(14.4, 16, 3.4, W); s.put(p, False)
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def genius(f):                                           # the goggles drop over the eyes (3-5) and light up, lightning jumps between the two coils on their back over the wild hair (5-10), goggles up again, grin
    s = scene("Unique", f); g = round(3 * ease(span(f, 1.6, 4.4)) * (1 - ease(span(f, 11, 14)))); on = 5 <= f <= 10; hop = 1 if f in (5, 7) else 0
    coil(s, 7.6, 28, 9.6, 3.4, 2.5, -1.6); coil(s, 24.4, 28, 9.6, 3.4, 2.5, 1.6); face(s, 8, 9 - hop, g, 1 if on else 0, s.t)
    if on: p = Pen(); q = arc(p, 6.4, 7.4, 25.6, 7.4, f * 3, 1.6, 2.6 if f % 2 == 0 else 1.9, SPARK); s.put(p); p = Pen(); arc(p, 6, 8, 5, 16, f, .8, 1.2, CYAN); arc(p, 26, 8, 27, 16, f + 5, .8, 1.2, CYAN); s.put(p, False)
    else: [s.e.point((x + (f * 3 + i * 5) % 5 - 2, 5 + (f + i) % 4), fill=(255, 200, 110)) for i, x in enumerate((6, 26))]
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def twin_coils(f):                                       # two coil towers screw out of the ground (0-2), arcs climb between them three times (3-11), a clap (12), they sink a little
    s = scene("Unique", f, mid=(16, 12)); g = (.45, .7, .92, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .85, .6, .45)[f]; top = 28 - 20 * g; p = Pen(); p.rect(0, 26.6, 32, 32, (70, 66, 84)); p.rect(0, 26.6, 32, 27.6, (130, 128, 150)); s.put(p); u = ((f - 2) % 3) / 2 if 2 <= f <= 10 else None
    s.paste(foe(16, 27.6, hurt=(0, .15, .35)[(f - 2) % 3] if u is not None else .8 if f == 11 else 0, arms=(2.3, 2.5) if 2 <= f <= 11 else (.6, .8)))
    for x in (7, 25): coil(s, x, 28, top, 6.4, 3.6)
    if u is not None:
        for k in (0, 1):
            v = u - .42 * k
            if v > -.2: y = 25 - max(0, v) * (24 - top + 3); p = Pen(); arc(p, 8, y, 24, y, f * 7 + k, 2, 3.2 if k == 0 else 1.8, SPARK if k == 0 else CYAN); s.put(p)
    if f == 11: p = Pen(); burst(p, 16, 10, 11, SPARK, 9, .2); s.put(p)
    return finish(s)


def magnet_trick(f):                                     # the magnet comes down humming (0-2), nut, nail and foe rise along the field lines (2-6), stick (7-11), it switches off and all falls (12-14)
    s = scene("Unique", f, mid=(16, 10)); on = 1 <= f <= 11; y = (-1, 0, 0)[f % 3] * on + (-2 if f in (0, 15) else 0); u = ease(span(f, 1, 6.4)) if f < 12 else 1 - span(f, 11.4, 14.6) ** 1.6
    if on:
        for i, x in enumerate((-1, 1)):                  # field lines: from pole to pole, running
            p = Pen()
            for r in (3.4, 7.4): ph = (f * .25 + r * .1) % 1; p.line([(16 + x * (6.4 + (r + 1) * sin(pi * v) * .9), 17 + r * 1.5 * (1 - cos(pi * v)) * .9) for v in [j / 10 for j in range(11)]], mix(CYAN, (60, 130, 190), ph), 1.1)
            s.put(p, False)
    im = foe(16, 30, arms=(2.6, 2.8) if on else (.6, .8)); s.paste(im, 0, 8 - 7.4 * u + (1 if f % 2 and 7 <= f <= 11 else 0))
    p = Pen(); q = [(16 - 8 * cos(pi * v / 16), 11.6 + y - 7 * sin(pi * v / 16)) for v in range(17)]; q = [(8, 17 + y)] + q + [(24, 17 + y)]; p.line(q, dim(RED, .45), 6.4); p.line(q, RED, 5); p.line([(a - .9, b - 1) for a, b in q[1:11]], (255, 134, 120), 1.3); [p.rect(x - 3.2, 14.4 + y, x + 3.2, 19 + y, STEEL_) or p.rect(x - 3.2, 14.4 + y, x - 1.4, 19 + y, W) or p.rect(x + 1.6, 14.4 + y, x + 3.2, 19 + y, dim(STEEL_)) for x in (8, 24)]; s.put(p)
    for i, (x0, x1, kind) in enumerate(((5, 7, "nut"), (27, 25.4, "nail"), (23, 22.6, "nut"), (9.4, 10, "nail"))):
        X, Y = x0 + (x1 - x0) * u, 27 - 7 * u + i % 2 * .8; p = Pen();
        if kind == "nut": p.poly([(X + sin(tau * j / 6 + u * 4) * 2.4, Y + cos(tau * j / 6 + u * 4) * 2.4) for j in range(6)], BRASS); p.cut(X, Y, 1)
        else: p.line([(X, Y - 2), (X, Y + 2.4)], STEEL_, 1.2); p.line([(X - 1.4, Y - 2.2), (X + 1.4, Y - 2.2)], W, 1)
        s.put(p)
    return finish(s)


def screw(s, x, y, a, k, turn_, hot=0):                  # brass screw, point at (x, y), flies along a; the thread runs with turn_
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x - dx * v * k + dy * u * k, y - dy * v * k - dx * u * k); p = Pen(); p.poly([at(0), at(4, 2.2), at(15, 2.9), at(15, -2.9), at(4, -2.2)], BRASS); p.poly([at(0), at(4, 2.2), at(15, 2.9), at(15, .8)], dim(BRASS, .3)); p.poly([at(1, 0), at(4, -1.6), at(15, -2.4), at(15, -1.3)], lit(BRASS, .7)); s.put(p); p = Pen()
    for i in range(4):                                   # the thread: four clear ridges that travel up the shaft
        v = 2.6 + ((i + turn_) % 4) * 3; w = 2.1 + .12 * v + .5; p.line([at(v, w), at(v + 1.2, -w)], lit(BRASS, .75), max(1, 1.5 * k)); p.line([at(v + 1.3, w - .8), at(v + 2.5, -w + .8)], dim(COPPER, .55), max(.9, 1.2 * k))
    s.put(p); p = Pen(); p.poly([at(14.6, -4.6), at(18, -5), at(19.4, -3), at(19.4, 3), at(18, 5), at(14.6, 4.6)], mix(COPPER, SPARK, hot)); p.poly([at(14.6, -4.6), at(18, -5), at(19.4, -3), at(19.4, -1), at(14.6, -1.6)], lit(BRASS, .5)); p.line([at(19, -2.6 * cos(turn_ * tau)), at(19, 2.6 * cos(turn_ * tau))], SOOT, 1.3 * k); s.put(p)
def loose_screws(f):                                     # a charged brass screw flies in (0-3), bores itself into the foe, thread running (4-10), pops (11-12); two small ones whirl past
    s = scene("Unique", f, mid=(20, 12)); a = 3 * pi / 4; t = (-16, -11, -6, -2, 0, .6, 1.2, 1.8, 2.4, 3, 3.6)[f] if f < 11 else None; shake = (f % 2) * (4 <= f <= 10)
    if f != 12: s.paste(foe(22 + shake + (max(0, 15 - f) * 5 if f > 12 else 0), 21.4, hurt=.7 if f in (4, 11) else 0, rot=-10 if 4 <= f <= 11 else 0, arms=(1.2, 1.4) if f < 4 else (2.4, 2.5)))
    for i, (y0, ph) in enumerate(((8, 0), (27, 8))):
        u = ((f + ph) % 16) / 11
        if u < 1: X = -4 + 42 * u; Y = y0 + 2 * sin(u * 9); p = Pen(); p.line([(X - 9 + j, Y + 1.6 * sin((X + j) * .9)) for j in range(9)], CYAN, .9); s.put(p, False); screw(s, X, Y, pi / 2, .42, f * .4)
    if t is not None: d = t * .707; p = Pen(); p.line([(4 + d + j * 1.0 - 6, 28 - d - j * 1.0 + 6 + 2.6 * sin(j * 1.1 + f * 1.6)) for j in range(9)], CYAN, 1.2); s.put(p, False); screw(s, 20.4 + d, 11.6 - d, a, .94, f * .37, span(f, 4, 10))
    if 4 <= f <= 10: p = Pen(); burst(p, 20.6 + (t or 0) * .5, 11.4 - (t or 0) * .5, 3.6 + (f % 2), SPARK, 7, f * .5); s.put(p)
    if f in (11, 12, 13): p = Pen(); burst(p, 18, 14, (12, 9, 5)[f - 11], SPARK, 10, .3 * f); s.put(p); p = Pen(); chunks(p, 7, 6, 18, 14, (f - 10) / 4, BRASS, 1.6, 12, 8); s.put(p)
    return finish(s)


TRACES = (((0, -4), (0, -10)), ((4, -3), (6, -5), (6, -7), (9.6, -10)), ((4, 0), (10.4, 0)), ((4, 3), (6, 5), (6, 7), (9.6, 10)), ((0, 4), (0, 10)), ((-4, 3), (-6, 5), (-6, 7), (-9.6, 10)), ((-4, 0), (-10.4, 0)), ((-4, -3), (-6, -5), (-6, -7), (-9.6, -10)))
def short_circuit(f):                                    # copper lines draw themselves out from the fuse in the middle (0-3), lights run along them (4-7), every node blows (8-10), blue smoke (11-14)
    s = scene("Unique", f, (18, 56, 70), (6, 22, 36)); g = ease(span(f, -1.4, 3.4)) if f < 14 else (.3, .12)[f - 14]; dead = 9 <= f
    def along(q, u):
        L = [hypot(b[0] - a[0], b[1] - a[1]) for a, b in zip(q, q[1:])]; d = u * sum(L)
        for (a, b), l in zip(zip(q, q[1:]), L):
            if d <= l: return (16 + a[0] + (b[0] - a[0]) * d / l, 16 + a[1] + (b[1] - a[1]) * d / l)
            d -= l
        return (16 + q[-1][0], 16 + q[-1][1])
    p = Pen(); [p.line([along(q, (.3 + .7 * g) * v / 8) for v in range(9)], (90, 74, 76) if dead else mix(COPPER, (255, 206, 96), span(f, 2, 6)), 1.9) for q in TRACES]; s.put(p)
    if g > .9: p = Pen(); [p.oval(16 + q[-1][0], 16 + q[-1][1], 2.1, SOOT if dead else BRASS) or p.oval(16 + q[-1][0], 16 + q[-1][1], 1, (110, 130, 150) if dead else (255, 246, 200) if f >= 6 else COPPER) for q in TRACES]; s.put(p)
    if 3 <= f <= 7: p = Pen(); [p.oval(*along(q, (f - 2.4 - (i % 3) * .3) / 4.4), 1.1, W if i % 2 else CYAN) for i, q in enumerate(TRACES)]; s.put(p, False)
    p = Pen(); h = 0 if dead else span(f, 2, 7); p.rect(11.6, 11.6, 20.4, 20.4, (74, 66, 92), 1); p.rect(12.2, 12, 19.8, 13, (150, 140, 170)); p.rect(12.6, 13.4, 19.4, 19.4, mix((60, 60, 74), (255, 220, 120), h), 1); s.put(p); p = Pen(); p.poly([(16.8, 13.6), (13.4, 17), (15.6, 17), (14.6, 20), (18.6, 16), (16.4, 16)], (90, 90, 110) if dead else mix(SPARK, W, h)); s.put(p)
    if f in (8, 9, 10):
        for i, q in enumerate(TRACES):
            if (f, i % 2) != (10, 0): p = Pen(); burst(p, 16 + q[-1][0], 16 + q[-1][1], 5.6 - (f - 8) * 1.2, SPARK if i % 2 else CYAN, 6, i); s.put(p)
    if 10 <= f <= 14:
        u = (f - 9) / 6; p = Pen()
        for i, q in enumerate(TRACES): p.oval(16 + q[-1][0] + sin(i + f), 16 + q[-1][1] - 5 * u, 2.8 * (1 - u) + 1, mix((130, 170, 226), (50, 74, 120), u)); p.oval(15.6 + q[-1][0] + sin(i + f), 15.4 + q[-1][1] - 5 * u, 1.5 * (1 - u) + .3, (206, 226, 255))
        s.put(p, u < .6)
    return finish(s)


def spring_boots(f):                                     # boots press a coil spring flat (0-4), it lets go (5) and throws them up and off (6-8), the spring still swings (9-11), they come down on it again
    s = scene("Unique", f, mid=(18, 12)); p = Pen(); p.rect(0, 27, 32, 32, (70, 66, 84)); p.rect(0, 27, 32, 28, (130, 128, 150)); s.put(p)
    H = (8, 6.6, 5.2, 4.2, 3.6, 8, 10, 14, 15.4, 12.6, 14.4, 13, 13.6, 12, 10.4, 9)[f]; lean = {5: 2, 6: 4.4, 7: 4, 8: 1, 9: 2.4, 10: 1.2, 11: 1.8}.get(f, .6); by = {6: -1.6, 7: -7, 8: -13, 9: -22, 10: -28, 11: -18, 12: -9, 13: -2}.get(f, 0); X = 14
    if 5 <= f <= 8:
        p = Pen(); [p.line([(x, 28), (x + lean * .5, 17 + 3 * (i % 2))], (255, 210, 120), 1) for i, x in enumerate((5, 24, 27.6))]; s.put(p, False)
    n = 3; pts = [(X + lean * u - 1.4 + 5.8 * cos(tau * n * u), 27.4 - (H - 1.4) * u + 1.1 * sin(tau * n * u), sin(tau * n * u) < 0) for u in [i / 80 for i in range(81)]]
    for front in (0, 1):
        p = Pen(); run = []
        for x, y, b in pts + [(0, 0, None)]:
            if b is not None and (not b) == bool(front): run.append((x, y))
            else:
                if len(run) > 1: p.line(run, dim(STEEL_, .5) if not front else dim(STEEL_, .15), 1.7 if front else 1.2); front and p.line([(a, c - .4) for a, c in run], W, .8)
                run = []
        s.put(p, bool(front))
    p = Pen(); p.poly([(X - 7.4 + lean, 27.4 - H), (X + 5 + lean, 27.4 - H), (X + 5 + lean, 25.4 - H), (X - 7.4 + lean, 25.4 - H)], SPARK); s.put(p)
    for o, c in ((3.4, dim(COPPER, .35)), (-1.4, COPPER)):    # two boots
        x, y = X + lean + o + (-by * .3 if by else 0), 25 - H + by; p = Pen(); p.limb([(x - 1, y - 6), (x - 2.4, y - 13)], (222, 196, 154) if c == COPPER else (150, 128, 104), 4.4); p.poly([(x - 4.4, y - 8), (x + 1.6, y - 8), (x + 1.8, y - 4.4), (x + 6.6, y - 3), (x + 6.8, y), (x - 4.4, y)], c); p.poly([(x - 4.4, y - 8), (x - 2.6, y - 8), (x - 2.6, y - .8), (x - 4.4, y - .8)], lit(c, .5)); p.rect(x - 4.8, y - 1.3, x + 7, y + .3, SOOT); p.rect(x - 4.8, y - 8.8, x + 2, y - 7.2, BRASS); p.rect(x - 4.2, y - 5, x + 1.8, y - 4, BRASS); s.put(p)
    if f in (5, 6): p = Pen(); burst(p, X + lean - 1, 26 - H, 5 - (f - 5) * 1.6, SPARK, 9, .3); s.put(p)
    return finish(s)


def overcharged_orb(f):                                  # the ball is fed far too long: gauge rings race, needles go into the red (0-6), it swallows its own light (7-8), goes off as a flower of lightning (9-12), smoke, a new spark
    s = scene("Unique", f, (54, 50, 110), (12, 14, 44)); r = (4, 4.8, 5.6, 6.4, 7.2, 8, 8.8, 5, 1.8, 0, 0, 0, 0, 1.6, 2.6, 3.4)[f]; hot = span(f, 1, 6) if f < 9 else 0; j = (f % 2) * .8 * (3 <= f <= 6); C = (14.6 + j, 14.6)
    rings = f <= 8 or f >= 13
    def rg(half):
        for i, (R, ry, tilt) in enumerate(((13, 4.6, -.42),)):
            a, b = {"back": (pi, tau), "front": (0, pi)}[half]; q = []
            for v in range(17): w = a + (b - a) * v / 16; X, Y = R * cos(w), ry * sin(w); q.append((C[0] + X * cos(tilt) - Y * sin(tilt), C[1] + X * sin(tilt) + Y * cos(tilt)))
            p = Pen(); p.line(q, dim(BRASS, .5) if half == "back" else BRASS, 2.2); half == "front" and p.line([(x, y - .5) for x, y in q], lit(BRASS, .7), .8)
            w = f * (.5 + .1 * f if f < 9 else .5) + i * 2; X, Y = R * cos(w), ry * sin(w); s.put(p)
            if (sin(w) > 0) == (half == "front"): p = Pen(); p.oval(C[0] + X * cos(tilt) - Y * sin(tilt), C[1] + X * sin(tilt) + Y * cos(tilt), 2.1, mix((110, 220, 130), RED, hot)); p.oval(C[0] + X * cos(tilt) - Y * sin(tilt) - .4, C[1] + X * sin(tilt) + Y * cos(tilt) - .5, .9, W); s.put(p)
    rings and rg("back")
    if r: orb(s, C[0], C[1], r, s.t * 3, hot)
    rings and rg("front")
    if rings:                                            # the gauge: its needle climbs into the red
        p = Pen(); p.oval(23.4, 23.6, 5, BRASS); p.oval(23.4, 23.6, 3.9, (244, 240, 226)); p.poly([(23.4, 23.6), (23.4, 19.8), (26.2, 20.8), (27.2, 23.6)], RED); a = -2.2 + 3.4 * hot + (.25 if f % 2 else 0); p.line([(23.4, 23.6), (23.4 + sin(a) * 3.2, 23.6 - cos(a) * 3.2)], SOOT, 1.1); s.put(p)
    if 9 <= f <= 12:
        u = (f - 9) / 3; p = Pen(); n = 8; R = (9, 13, 13.6, 13)[f - 9]
        for i in range(n): a = tau * i / n + .12 * f; w = (3.6, 3.2, 2.2, 1.2)[f - 9]; x1, y1 = 16 + sin(a) * R, 16 - cos(a) * R; arc(p, 16, 16, x1, y1, i * 5 + f, 1.6, w, SPARK if i % 2 else CYAN); f < 12 and p.oval(x1, y1, w * .6, W)
        s.put(p); p = Pen(); burst(p, 16, 16, (12, 8, 5, 3)[f - 9], SPARK, 10, f * .3); s.put(p)
    if 11 <= f <= 14:
        u = (f - 10) / 5; p = Pen(); [p.oval(16 + sin(tau * i / 9) * (8 + 5 * u), 16 - cos(tau * i / 9) * (8 + 5 * u), 2.8 * (1 - u) + .5, mix((180, 190, 220), (60, 70, 110), u)) for i in range(9)]; s.put(p, f < 13)
    return finish(s)


ICONS = [("sparkwright_test_discharge", "Test Discharge", "Extra", "Both gauntlets are held out and a thick bolt leaves between them.", test_discharge),
         ("sparkwright_unlicensed_genius", "Unlicensed Genius", "Unique", "Goggles down, lightning jumps between their coils. Wakes five passives and holds six attacks.", genius),
         ("sparkwright_twin_coils", "Twin Coils", "Unique", "Attack. Two coil towers rise and arcs climb between them.", twin_coils),
         ("sparkwright_magnet_trick", "Magnet Trick", "Unique", "Attack. A big magnet hums and pulls nuts, nails and the foe up to it.", magnet_trick),
         ("sparkwright_loose_screws", "Loose Screws", "Unique", "Attack. A charged brass screw bores into the foe and pops.", loose_screws),
         ("sparkwright_short_circuit", "Short Circuit", "Unique", "Attack. Copper lines run out, meet, and every node blows its fuse.", short_circuit),
         ("sparkwright_spring_boots", "Spring Boots", "Unique", "Attack. A pressed coil spring lets go under their boots.", spring_boots),
         ("sparkwright_overcharged_orb", "Overcharged Orb", "Unique", "Attack, the big one. The ball is fed until the gauges are red, shrinks to a dot, and goes off.", overcharged_orb)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Sparkwright Apprentice icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
