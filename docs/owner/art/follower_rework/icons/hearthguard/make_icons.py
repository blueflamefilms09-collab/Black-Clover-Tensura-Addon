"""Hearthguard Squire icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
FIRE, BRICK, IRON, SOOT, CREAM, COPPER, WOOD = (232, 121, 58), (176, 62, 42), (150, 156, 172), (38, 26, 28), (255, 240, 200), (222, 150, 62), (124, 78, 46)
HOT, YEL = (255, 132, 34), (255, 222, 110)


def scene(kind, f=0, wall=(74, 44, 40), mid=(16, 16)):   # a dark brick wall in firelight: no other family has it
    s = Scene(kind, FIRE, f); q = s.im.load()
    for y in range(32):
        for x in range(32):
            r = hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18; m = y % 5 == 0 or (x + (y // 5 % 2) * 4) % 8 == 0
            q[x, y] = mix(dim(wall, .25) if m else wall, (16, 9, 14), r) + (255,)
    return s
def finish(s):                                           # iron rivets in the corners of the orange rim
    im = s.done(); d = ImageDraw.Draw(im)
    for x in (1, 29):
        for y in (1, 29): d.rectangle((x, y, x + 1, y + 1), fill=IRON); d.point((x, y), fill=W); d.point((x + 1, y + 1), fill=dim(IRON))
    return im
def rot(cx, cy, a): return lambda x, y: (cx + x * cos(a) - y * sin(a), cy + x * sin(a) + y * cos(a))
def brick(s, x, y, w=5, h=3, c=BRICK, glow=1): p = Pen(); p.box(x - w / 2, y - h / 2, w, h, mix(c, HOT, .45 * glow), 1.4); p.rect(x - w / 2, y + h / 2 - .8, x + w / 2, y + h / 2, mix(c, YEL, .7 * glow)); s.put(p)
def coal(s, x, y, r=2.3): p = Pen(); p.oval(x, y, r, (62, 40, 44)); p.oval(x + r * .1, y + r * .15, r * .62, HOT); p.oval(x - r * .1, y, r * .32, YEL); s.put(p)
def flames(s, xs, y, h, t, w=6): p = Pen(); [tongue(p, x, y, h * k, w, t + x * .13) for x, k in xs]; s.put(p)
FACE = ["......HLHH......", ".....HLHHHD.....", ".....HHHHDD.....", "...HLHHDLHHHD...", "..HLHHLHHHHLHD..", ".HLHHHHHLHHHHHD.", ".HHLHSHHHSHHLHD.", ".HDHSSSSSSSSHDD.", "..HKKKKSSKKKKD..", "..SSWESSSSEWss..", "..SSWESSSSEWss..", "..SSSSSssSSSss..", "...SSKKKKKKss...", "...SSKmmmKKss...", "....sKKKKKKs....", "..RRrsKKKKsRRr..", ".RRRRrrrrrRRRRr.", "RRrRRRRRRRRRrRRr", "RRRRrRRRRRrRRRRr"]
def face(s, x, y, shut=False, hot=0):
    r = [v.replace("WE", "KK").replace("EW", "KK") if shut and i == 10 else v.replace("WE", "SS").replace("EW", "SS") if shut and i == 9 else v for i, v in enumerate(FACE)]
    px(s.im, r, x, y, {"H": (84, 52, 38), "L": (134, 88, 58), "D": (50, 30, 28), "K": (44, 26, 24), "S": mix((186, 116, 72), (240, 160, 90), hot), "s": (134, 78, 52), "W": W, "E": (255, 170, 40), "m": (150, 70, 56), "R": (200, 44, 42), "r": (122, 22, 34)})


# ---------------------------------------------------------------- Extra: still
def open_grate(f):                                       # the shield itself from the front: both grate doors stand open and a wave of house fire rolls out over the floor
    s = scene("Extra", mid=(16, 18)); p = Pen(); p.oval(16, 14, 12.6, dim(IRON), 12); p.oval(15.6, 13.6, 12, IRON, 11.4); p.oval(16, 14, 10, BRICK, 9.6); p.rect(13, 25, 19, 27, IRON)
    for sx in (-1, 1): p.poly([(16 + sx * 2, 11), (16 + sx * 6, 10.4), (16 + sx * 7, 5.4), (16 + sx * 4.4, 7.4)], COPPER)
    p.poly([(16, 2.4), (18.4, 7), (17, 11), (15, 11), (13.6, 7)], lit(IRON, .7)); s.put(p); d = ImageDraw.Draw(s.im); [d.point((round(16 + sin(a) * 11.2), round(14 - cos(a) * 10.8)), fill=W) for a in (-2.2, -1.6, -1, -.5, .5, 1, 1.6, 2.2)]
    p = Pen(); p.rect(9.4, 11.6, 22.6, 27, lit(IRON, .5), 5); p.rect(11, 13.2, 21, 27, (70, 14, 14), 4); s.put(p)
    p = Pen()                                            # the wave: a flat tongue that runs to the front and curls there
    for c, k in (((206, 48, 24), 1), (HOT, .74), (YEL, .42)):
        p.poly([(16 - 4.8 * k, 17.6), (16 + 4.8 * k, 17.6), (16 + 6 * k, 21.4), (16 + 13 * k, 26), (16 + 13 * k, 29), (16 - 13 * k, 29), (16 - 13 * k, 26), (16 - 6 * k, 21.4)], c); [p.oval(16 + v * k, 26.4 + (1 - k) * 2, 3 * k, c) for v in (-10, -5, 0, 5, 10)]
    tongue(p, 13.4, 19, 5, 4, .2); tongue(p, 18.8, 19, 4.4, 4, .7); tongue(p, 16, 20, 6, 4.6, .5); s.put(p)
    for sx in (-1, 1):                                   # doors: a frame of iron with bars, swung out to the sides
        X = lambda v: 16 + sx * v
        p = Pen(); [p.line([(X(v), y0), (X(v), y1)], lit(IRON, .55) if sx < 0 else IRON, 1) for v, y0, y1 in ((6.5, 13.4, 22.4), (8.5, 12.6, 23), (10.5, 11.6, 23.4), (12.5, 10.6, 23.8))]; p.line([(X(6.5), 13.4), (X(12.5), 10.6)], lit(IRON, .7), 1.3); p.line([(X(6.5), 22.4), (X(12.5), 23.8)], dim(IRON, .2), 1.3); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def keeper(f):                                           # they look at us over their own fire: it burns low, leaps up in front of them (6), and settles; one blink
    s = scene("Unique", f, mid=(16, 22)); hot = .5 - .5 * cos(tau * (f + 2) / 16); face(s, 8, 4 + (f in (10, 11, 12, 13)), f in (12, 13), .6 * hot)
    h = (6, 7, 9, 11, 12, 13, 13, 12, 13, 12, 11, 9, 8, 7, 6, 6)[f]; flames(s, ((6.4, .95), (25.6, 1.05), (11, .62), (21, .66), (16, .46)), 28, h * 1.25, s.t * 3, 7.4)
    p = Pen(); p.rect(3, 25.6, 29, 28.6, IRON); p.rect(3, 25.6, 29, 26.4, lit(IRON, .6)); s.put(p); d = ImageDraw.Draw(s.im); [d.point((x, 27), fill=W) for x in range(6, 28, 5)]
    for i in range(4): u = (s.t + i / 4) % 1; s.e.point((5 + (i * 7 + int(2 * sin(tau * u))) % 23, 24 - int(20 * u)), fill=(255, 190, 90))
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def hammer(s, x, y, a=0, k=1):                           # the head at (x, y): iron block, red panel with a copper flame, handle upwards
    q = rot(x, y, a); P = lambda pts: [q(u * k, v * k) for u, v in pts]; p = Pen(); p.limb(P([(0, -4), (0, -18)]), WOOD, 2.6 * k); p.line(P([(-1.2, -8), (1.2, -8)]), IRON, 1.6 * k); s.put(p); p = Pen()
    p.poly(P([(-8, -4.4), (8, -4.4), (8, 4.4), (-8, 4.4)]), IRON); p.poly(P([(-8, -4.4), (8, -4.4), (8, -2.6), (-8, -2.6)]), lit(IRON, .6)); p.poly(P([(-8, 2.8), (8, 2.8), (8, 4.4), (-8, 4.4)]), dim(IRON)); p.poly(P([(-4.4, -3), (4.4, -3), (4.4, 3.2), (-4.4, 3.2)]), BRICK)
    p.poly(P([(-2.6, 2.4), (-3, -1), (-1.2, .4), (0, -2.6), (1.2, .4), (3, -1), (2.6, 2.4)]), COPPER); s.put(p)
def brick_by_brick(f):                                   # the hammer lands (0), one brick after another jumps out of the ground round it (1-9), they drop and crumble (10-12), the hammer goes up again
    s = scene("Unique", f, mid=(16, 24)); y = (18, 19, 19, 19, 19, 19, 19, 19, 19, 19, 18, 16, 12, 8, 7, 11)[f]; back, front = [], []; n = 9
    p = Pen(); p.oval(16, 23, 11.4, (70, 34, 30), 4.6); p.oval(16, 23, 9.6, (232, 96, 34) if f < 9 else (120, 50, 34), 3.6); p.oval(16, 23, 7.8, (58, 30, 30), 2.8); s.put(p)
    for i in range(n):
        a = tau * (i + .5) / n; u = (f - .2 - i * .42) / 9; h = 12 * sin(pi * u) ** .7 if 0 < u < 1 else 0
        if h: (back if cos(a) > 0 else front).append((16 + sin(a) * 9.8, 23.6 - cos(a) * 3.4 - h))
    [brick(s, *q) for q in back]; hammer(s, 16, y, 0, .8); [brick(s, *q) for q in front]
    if f in (0, 15): p = Pen(); burst(p, 16, 24, 7 if f == 0 else 4, HOT, 8); s.put(p)
    if 10 <= f <= 13: p = Pen(); chunks(p, 5, 9, 16, 22, (f - 9) / 5, BRICK, 1.4, 11, 6); s.put(p)
    return finish(s)


def coal_scuttle(f):                                     # the scuttle hangs full (0-1), tips (2-4), the glowing coals fly out in one high arc (3-10), land and burst into fire (8-12), it swings back
    s = scene("Unique", f, mid=(20, 20)); a = (0, -.16, .3, .7, .85, .9, .9, .85, .75, .6, .4, .2, 0, -.12, .06, 0)[f]; q = rot(10.6, 17.6, a); P = lambda pts: [q(u * .84, v * .84) for u, v in pts]
    burn = {7: 4, 8: 7, 9: 10, 10: 13, 11: 12, 12: 9, 13: 6, 14: 3}.get(f)
    if burn: flames(s, ((24, 1), (19.4, .7), (28, .75)), 28, burn, s.t * 3, 7)
    p = Pen(); p.line(P([(-6, -4), (-8, -8), (-5, -11), (0, -11), (5, -8), (7, -5)]), dim(IRON, .2), 1.4); s.put(p)
    if f < 3 or f > 10: [coal(s, *P([(v, -4.8 - (v == 0))])[0], 2.4) for v in (-3.8, 3.8, 0)]
    for i in range(6):                                   # flight: from the lip up and over to the right
        u = (f - .8 - i * .78) / 5.6
        if 0 < u < 1: coal(s, 14.6 + 10.4 * u + .8 * (i % 2), 12.6 - 34 * u * (.74 - u) + 5 * u * u, 3 - .3 * (i % 3))
    p = Pen(); p.poly(P([(-7, -4.4), (9, -6), (5.4, 8), (-5, 8)]), IRON); p.poly(P([(2, -5.4), (9, -6), (5.4, 8), (2, 8)]), dim(IRON)); p.poly(P([(-7, -4.4), (-4.4, -4.6), (-3, 8), (-5, 8)]), lit(IRON, .5)); p.line(P([(-6.8, -4.2), (8.8, -5.8)]), lit(IRON, .7), 1.5); p.line(P([(-5.8, 2), (6.8, 2)]), BRICK, 1.8); s.put(p)
    return finish(s)


def mind_the_door(f):                                    # a burning house door runs at the foe (0-6), slams (7-8), the foe is thrown out, the door falls to sparks (10-12) and a new one drops in
    s = scene("Unique", f, mid=(12, 16)); x = (7, 6, 7, 8, 9, 10, 11, 14, 15, 14, 14, 14, 8, 8, 8, 7)[f]; dy = (0, -1, 0, -1, 0, -1, 0, 0, 0, 0, 1, 0, -17, -8, -1, 0)[f]; gone = (0,) * 10 + (.12, .5, 0, 0, 0, 0); g = gone[f]
    if f <= 6: s.paste(foe(27 + (f < 3), 27.6, hurt=0), 0, 0)
    elif f <= 10: s.paste(foe(27 + (f - 6) * 2, 27 - (f - 6) * 2, hurt=.7 if f < 9 else 0, rot=-18 * (f - 6)))
    if f <= 8:                                           # fire streams back round the edges
        p = Pen(); w = 1 + .12 * (f % 3)
        for yy, ln, k in ((6, 11, 1), (12, 8, 1.1), (18, 11, .9), (24, 9, 1)):
            for c, m in (((206, 48, 24), 1), (HOT, .72), (YEL, .4)): e = x - 3 - ln * m * w + 2 * sin(tau * (s.t * 4 + yy)); p.poly([(x + 2, yy - 4.4 * m * k), (e, yy + 1.6 * sin(f * 2 + yy)), (x + 2, yy + 4.4 * m * k)], c)
        s.put(p)
    if g:
        p = Pen(); r = random.Random(4)
        for _ in range(16): X, Y = r.uniform(-7, 7), r.uniform(-10, 11); p.rect(x + X * (1 + g) - 1.6 * (1.2 - g), 15.5 + Y * (1 + .5 * g) + 9 * g * g - 2.4 * (1.2 - g), x + X * (1 + g) + 1.6 * (1.2 - g), 15.5 + Y * (1 + .5 * g) + 9 * g * g + 2.4 * (1.2 - g), r.choice((WOOD, HOT, YEL, (92, 54, 36))))
        s.put(p); return finish(s)
    p = Pen(); y0, y1 = 4 + dy, 27.6 + dy; p.rect(x - 1, y0, x + 13, y1, WOOD); p.rect(x + 11.4, y0, x + 13, y1, dim(WOOD, .55)); [p.rect(x + v, y0, x + v + .9, y1, dim(WOOD, .45)) for v in (3, 7)]; p.rect(x - 1, y0, x, y1, lit(WOOD, .3))
    for v in (y0 + 13.2, y0 + 19): p.rect(x - 1, v, x + 13, v + 2.2, IRON); p.rect(x - 1, v, x + 13, v + .9, lit(IRON, .6))
    p.oval(x + 6, y0 + 6.8, 4.6, IRON); p.oval(x + 6, y0 + 6.8, 3.5, (255, 120, 30)); p.oval(x + 6, y0 + 7.6, 2.3, YEL); p.rect(x + 5.6, y0 + 3, x + 6.5, y0 + 10.6, dim(IRON)); p.oval(x + 9.8, y0 + 17.2, 1.2, GOLD); s.put(p)
    if f in (7, 8): p = Pen(); burst(p, x + 13, 15, 8 - (f - 7) * 2, HOT, 9, .2); s.put(p)
    return finish(s)


def chimney_smoke(f):                                    # a crooked chimney grows row by row (0-3), thick smoke rolls out over its rim and down both sides (4-11), it sinks back and the smoke thins
    s = scene("Unique", f, (84, 62, 74), (16, 14)); g = (.45, .6, .85, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .7, .5)[f]; top = 28 - 14 * g; am = (.12, .3, .5, .68, .82, .94, 1, 1, 1, 1, 1, .95, .8, .6, .35, .15)[f]; GREY = (148, 138, 156)
    def smoke(puffs):                                    # one soft mass: all shadows, then all bodies, then all lights
        p = Pen(); [p.oval(x, y, r, dim(GREY, .5)) for x, y, r in puffs]; [p.oval(x - .5, y - .8, r * .8, GREY) for x, y, r in puffs]; [p.oval(x - r * .25, y - r * .42, r * .42, (206, 200, 210)) for x, y, r in puffs]; s.put(p)
    w = lambda i, k=1: k * sin(tau * (s.t * 2 + i * .23)); b = .35 + .65 * am
    smoke([(16 + (x - 16) * b + w(i), top - 2 + (y - 9) * b + w(i + 1, .7), r * (.35 + .65 * am)) for i, (x, y, r) in enumerate(((6, 7, 5), (26, 6, 5), (11, 2, 5.4), (21, 1.6, 5.4), (16, 5, 5.4), (16, -2, 5)))])
    if am > .6: p = Pen(); p.oval(16 + w(4), top - 3.4, 4.4, (232, 126, 62), 3); p.oval(16 + w(4), top - 2.8, 2.8, (255, 200, 110), 2); s.put(p, False)
    r = 0; y = 28
    while y > top + .5:                                  # rows of brick, each a little off the last
        o = (0, 1, .3, -1.2, .2, 1.4, .5, 0)[r % 8]; p = Pen(); p.rect(10.6 + o, y - 3, 21.4 + o, y, BRICK); p.rect(10.6 + o, y - 3, 21.4 + o, y - 2.2, lit(BRICK, .3)); p.rect(18.4 + o, y - 3, 21.4 + o, y, dim(BRICK)); [p.rect(v + o, y - 3, v + o + .8, y, (74, 28, 26)) for v in ((13.6, 17.8) if r % 2 else (15.8,))]; p.rect(10.6 + o, y - .6, 21.4 + o, y, (74, 28, 26)); s.put(p); y -= 3; r += 1
    p = Pen(); p.rect(8.6, top - 1, 23.4, top + 2.4, (204, 88, 58)); p.rect(8.6, top - 1, 23.4, top, (255, 170, 80) if am > .3 else lit(BRICK, .4)); s.put(p)
    if am > .6:                                          # the part that pours over the rim, in front: far down on the left, only just over on the right
        k = (am - .5) * 2
        smoke([(16 + x + w(i, .8), top + y * k + w(i + 2, .7), r * k) for i, (x, y, r) in enumerate(((-8, 0, 4), (-10, 5.4, 4.6), (-7.6, 10, 3.2), (9.4, 1.4, 4.4)))])
    return finish(s)


def red_poker(f):                                        # the poker is drawn back and heats from the tip (0-4), stabs through the foe (5-7), a burning stripe stays (8-11), it cools on the way back
    s = scene("Unique", f, mid=(20, 12)); o = (0, -.6, -1.4, -2.4, -3, 1, 4.6, 5, 4.4, 3.4, 2, 1, .4, 0, 0, 0)[f]; h = (.3, .4, .6, .8, 1, 1, 1, 1, .95, .9, .8, .7, .6, .5, .4, .35)[f]; d = (.72, -.69); at = lambda v, u=0: (5.6 + d[0] * (v + o) + d[1] * u, 26.4 + d[1] * (v + o) - d[0] * u)
    hit = 5 <= f <= 8; X = {5: 21, 6: 21, 7: 21.6, 8: 22}.get(f, 24 if f < 5 else 34 - (f - 12) * 2.6 if f > 11 else 40)
    if f < 5 or f > 11 or hit: s.paste(foe(X, 26.4, (206, 84, 76), hurt=.75 if f == 5 else 0, arms=(1.2, 1.4) if not hit else (2.4, 2.2)))
    if 8 <= f <= 12: p = Pen(); u = (f - 8) / 5; [p.poly([(4, 30 - w), (29 - w, 4), (29, 4 + w), (5 + w, 30)], c) for w, c in ((4.4 * (1 - u) + 1.2, (206, 48, 24)), (3 * (1 - u) + .8, HOT), (1.6 * (1 - u), YEL))]; s.put(p)
    p = Pen(); n = 12; w = 1.9
    for i in range(n):                                   # shaft in steps: iron, red, orange, white
        v0, v1 = 1.4 + i * 1.65, 1.4 + (i + 1.15) * 1.65; k = max(0, min(1, (h * 1.45 - (1 - i / n)) * 1.5)); c = mix(IRON, (214, 44, 28), k * 2) if k < .5 else mix((255, 110, 30), (255, 246, 200), (k - .5) * 2); p.poly([at(v0, -w), at(v1, -w), at(v1, w), at(v0, w)], dim(c, .34)); p.poly([at(v0, -.2), at(v1, -.2), at(v1, w), at(v0, w)], c)
    c = mix(IRON, (255, 246, 200), h); p.poly([at(20.6, -2.9), at(26.4, 0), at(20.6, 2.9)], c); s.put(p)
    if f in (6, 7): p = Pen(); burst(p, X - .6, 14, 4.4, HOT, 8, .3 * f); s.put(p); p = Pen(); p.poly([at(17, -w), at(20.6, -2.9), at(26.4, 0), at(20.6, 2.9), at(17, w)], (255, 250, 220)); s.put(p)
    p = Pen(); p.oval(*at(-.6, 1.8), 3.4, dim(IRON, .2)); p.oval(*at(-.4, 2), 2.7, lit(IRON, .3)); p.cut(*at(-.6, 1.8), 1.5); s.put(p); p = Pen(); p.limb([at(3.4), at(7.6)], WOOD, 4.2); s.put(p)
    return finish(s)


def fireside_stand(f):                                   # a fireplace with mantel and kettle rises (0-3), a house of light closes round it (3-6), the fire roars, the light sinks again
    s = scene("Unique", f, (60, 40, 56), (16, 20)); g = .55 + .45 * ease(span(f, 0, 3)) * (1 - ease(span(f, 12, 15.6))); L = ease(span(f, 2, 5.6)) * (1 - ease(span(f, 10.6, 14))); dy = 18 * (1 - g); fire = (3, 4, 5, 6, 8, 9, 10, 9, 10, 9, 8, 7, 6, 5, 4, 3)[f]
    if L > .05:                                          # the gable: walls first, then the roof
        c = mix((120, 70, 50), (255, 236, 170), L); b = 28; t = b - 14 * L; p = Pen(); p.poly([(3, b), (3, t), (16, t - 10.6 * L), (29, t), (29, b)], mix((92, 52, 48), (232, 146, 66), L * .75)); s.put(p); p = Pen()
        p.line([(4.8, b), (4.8, t)], c, 2); p.line([(27.2, b), (27.2, t)], c, 2); p.line([(3, t + 1), (16, t - 9.4 * L), (29, t + 1)], c, 2.6); s.put(p)
    p = Pen(); p.rect(7.6, 14 + dy, 24.4, 28 + dy, BRICK); [p.rect(7.6, v + dy, 24.4, v + .7 + dy, (92, 32, 30)) for v in (17, 20, 23, 26)]; p.rect(6, 12 + dy, 26, 14.6 + dy, WOOD); p.rect(6, 12 + dy, 26, 12.9 + dy, lit(WOOD, .5)); p.rect(10.4, 16.6 + dy, 21.6, 28 + dy, SOOT, 3); p.rect(10.4, 23 + dy, 21.6, 28 + dy, SOOT); s.put(p)
    if g > .5: flames(s, ((13.4, .75), (18.6, .8), (16, 1)), 28 + dy, fire, s.t * 3, 5.4)
    k = 1 if f % 4 < 2 and 4 < f < 11 else 0; p = Pen(); p.line([(16, 16.6 + dy), (16, 18 + dy)], IRON, .9); p.oval(16, 20 + dy - k, 2.8, dim(IRON, .3), 2.4); p.oval(15.4, 19.4 + dy - k, 1.6, IRON); s.put(p)
    if L > .8:
        p = Pen(); p.oval(16, 8.6, 2.2, YEL, 2.2); p.poly([(14, 8.6), (16.3 + .5 * sin(f * 1.6), 3.9), (18, 8.6)], YEL); p.oval(16, 9, 1.2, W); s.put(p)
    return finish(s)


ICONS = [("hearthguard_open_grate", "Open the Grate", "Extra", "The grate of the shield stands open and house fire rolls out over the floor.", open_grate),
         ("hearthguard_keeper_of_the_hearth", "Keeper of the Hearth", "Unique", "They look at us over their own fire. Wakes five passives and holds six attacks.", keeper),
         ("hearthguard_brick_by_brick", "Brick by Brick", "Unique", "Attack. The hammer lands and a ring of hot bricks jumps up one after another.", brick_by_brick),
         ("hearthguard_coal_scuttle", "Coal Scuttle", "Unique", "Attack. The iron scuttle tips and throws glowing coals.", coal_scuttle),
         ("hearthguard_mind_the_door", "Mind the Door", "Unique", "Attack. A burning house door runs the foe over.", mind_the_door),
         ("hearthguard_chimney_smoke", "Chimney Smoke", "Unique", "Attack. A crooked chimney grows and its smoke rolls over the rim.", chimney_smoke),
         ("hearthguard_red_poker", "Red Poker", "Unique", "Attack. A white-hot poker goes through the foe.", red_poker),
         ("hearthguard_fireside_stand", "Fireside Stand", "Unique", "Attack, the big one. A fireplace rises and a house of light closes round it.", fireside_stand)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Hearthguard Squire icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
