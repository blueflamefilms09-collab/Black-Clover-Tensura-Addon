"""Winterfang: the seven attacks of Pack Alpha as moving icons (scripted pixel art, preview only).
usage: python make_moving.py            all icons + sheet
       python make_moving.py look DIR   only enlarged contact sheets of all 16 frames, into DIR"""
import os, sys; sys.dont_write_bytecode = True; OUT = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(OUT, "..", "..", "winterfang"))
import make_icons as wf                                   # the approved stills: same face, blades, wolves and prey (importing writes nothing)
from make_icons import *


# ---------------------------------------------------------------- helpers
def layer(fn): s = Scene("Extra", ICE); s.im = Image.new("RGBA", (32, 32)); fn(s); return s.im          # draw on a clear sheet, so it can be moved, mirrored or tinted
def mirror(im): return im.transpose(Image.FLIP_LEFT_RIGHT)
def scene(f, sky=SKY): return Scene("Unique", MOVE, f, sky=sky)
def ice_floor(s, y, off): ground(s, y); d = ImageDraw.Draw(s.im); [d.line((x, y + 1, x + 2, y + 1), fill=PALE) for x in range(-8 - off % 8, 32, 8)]
def shatter(s, x, y, u):                                  # a frozen foe breaks: five clear pieces fly apart and fall, one still holds a bit of the prey
    for i, (dx, dy, z) in enumerate(((-7, -5, 1), (6, -6, 1.1), (-6, 3, .9), (7, 2, 1), (0, -8, .9))):
        X, Y, z = x + dx * (.3 + u), y + dy * (.3 + u) + 9 * u * u, 2.9 * z * (1 - .5 * u); p = Pen(); q = [(X + sin(i + u * 3 + j * tau / 4) * z * (1 if j % 2 else 1.25), Y + cos(i + u * 3 + j * tau / 4) * z) for j in range(4)]; p.poly(q, (120, 204, 250)); p.poly([q[0], q[1], (X, Y)], W); p.poly([q[2], q[3], (X, Y)], (214, 96, 84) if i in (1, 2) else (52, 134, 220)); s.put(p)
def spot(p, x, y, r, c, w): p.oval(x, y, r, c); p.cut(x, y, r - w)


# ---------------------------------------------------------------- 1 Glacier Fang Slash
TAIL = (([(14, 12), (8.6, 12), (4, 14.6)], 4.4), ([(14, 11), (9, 10), (5, 11)], 3))
def hang(hd, k=0): x, y = hd; return (([(x + 2, y + 4), (x - 2, y + 7 - k), (x - 4.4, y + 12 - 3 * k)], 4.4), ([(x + 1, y + 3), (x - 2.4, y + 5 - k), (x - 4, y + 9 - 2 * k)], 3))
GP = {"ready": dict(hip=(9.6, 20.4), neck=(11, 16.4), hd=(8.6, 7), arms=(((8.4, 18.4), (7.4, 20.4)), ((14, 18.2), (15.4, 16.6))), legs=(((7.4, 22.6), (6, 25)), ((12.4, 22), (12.6, 25.2))), hold=(-.9, 1.9), hair=hang((8.6, 7))),
      "coil": dict(hip=(9, 21.6), neck=(11.4, 18.6), hd=(9.4, 9.4), arms=(((8.6, 20), (6.6, 20.8)), ((8.6, 17.4), (6.4, 15.6))), legs=(((6.4, 22.6), (5, 25)), ((12.8, 22.4), (12.4, 25.4))), hold=(-1.2, -2.5), hair=hang((9.4, 9.4))),
      "dash": dict(hip=(10.4, 19.4), neck=(14.8, 17.2), hd=(13.6, 8.2), arms=(((11, 17), (8.6, 17)), ((14, 13.6), (11.6, 11))), legs=(((7.6, 20.6), (4.4, 22)), ((11.6, 22.4), (8.4, 24.6))), hold=(-1.5, -2.2), hair=(([(15, 12), (9, 11.6), (3, 12.6)], 4.4), ([(14, 11), (9, 9.4), (4, 9)], 3))),
      "cut": dict(hip=(11.4, 20), neck=(14.6, 16.8), hd=(12.4, 7.4), arms=(((12, 17.6), (10.4, 18.6)), ((17.4, 18.2), (19.8, 18))), legs=(((8.6, 22), (6, 24.8)), ((15.6, 21.8), (16, 25.4))), hold=(-1.35, 1.6), hair=TAIL),
      "run": dict(hip=(10.6, 18.8), neck=(13.6, 15.4), hd=(11.6, 6), arms=(((13.6, 18), (16, 17.6)), ((11.4, 17.6), (9, 18.8))), legs=(((13, 21.4), (11, 24)), ((9.6, 21.6), (6.6, 22.6))), hold=(1.2, -1.2), hair=(([(13, 10), (7.4, 11), (3, 9.4)], 4.4), ([(12, 9), (7, 8), (4, 9.4)], 3))),
      "skid": dict(hip=(11.4, 21.4), neck=(12.6, 17.8), hd=(9.8, 8.6), arms=(((9.6, 18.2), (7, 16.8)), ((15.4, 20), (17, 21.6))), legs=(((9, 23.2), (7, 25)), ((15.4, 22.6), (18.4, 25.2))), hold=(-2, .9), hair=(([(12, 12), (7, 11), (3.6, 8)], 4.4), ([(11, 11), (7, 9), (4.6, 5.4)], 3)))}
def glacier_slash(f):                                     # ready (0), coil (1-2), dash (3), the great cut (4-5 = still), through the foe (6-7), skid while the foe stands frozen behind (8-9) and breaks (10); the view catches up, the next foe comes (11-15)
    s = scene(f); name, dx = (("ready", 0), ("coil", 2), ("coil", 1), ("dash", 0), ("dash", 2), ("cut", 0), ("cut", 4), ("skid", 7), ("skid", 9), ("skid", 9), ("skid", 8), ("dash", 5), ("run", 6), ("dash", 4), ("run", 3), ("ready", 1))[f]
    pan = (0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 5, 9, 12, 14, 16)[f]; ice_floor(s, 26, pan); k = (0, 0, 0, .4, .8, 1, 1, 1, 1, 1, .9, .7, .5, .2, 0, 0)[f]
    if k: p = Pen(); e = 5 + 20 * k - pan; p.poly([(3, 27.4), (3, 24.6), (max(4, e - 9), 25.2), (max(4, e), 27)], ICE); p.poly([(3, 26.4), (3, 25.2), (max(3.6, e - 5), 26.4)], W); s.put(p)
    if f in (3, 4): [s.paste(tint(layer(lambda q: pose(q, **GP["dash"], bk=.6)), c, .8), dx - o, 0, .5) for o, c in ((5, DEEP),)]
    if f <= 5: prey(s, 23 if f else 24, 20 + (f == 2))
    if 12 <= f: prey(s, (31, 28, 26, 25)[f - 12], 20 - (f % 2))
    if f == 5: p = Pen(); p.line([(27.6, 20), (22.6, 26.4)], W, .9); s.put(p, False)
    if 6 <= f <= 9: block(s, (22, 13, 10, 9)[f - 6], 22, (0, 0, .4, .8)[f - 6])
    a = {4: (4.35, 2.9, 5), 5: (4.35, 1.38, 7.4), 6: (3.7, 1.3, 5.4), 7: (2.7, 1.3, 3)}.get(f)
    if a: p = Pen(); slash(p, 13.6 + (f - 5) * (f > 5) * 1.4, 17.4, 14, *a, ICE); s.put(p)
    if f in (10, 11, 12): shatter(s, 11 - pan * .5, 20, (.1, .45, .85)[f - 10])
    s.paste(layer(lambda q: pose(q, **GP[name], bk=.6)), dx, (0, 0, 1)[f] if f < 3 else 0); return s.done()


# ---------------------------------------------------------------- 2 Frost Barrage
FAN = ((2.75, 9.6, 6.4), (2.3, 9, 8.6), (1.9, 9, 9.6), (1.52, 9, 9.8), (1.14, 9, 9.2), (.72, 9.4, 7))
SHUT = [r.replace("B", "S") if "WBB" in r or "BBW" in r else r.replace("bb", "KK").replace("W", "K") if "bb" in r else r.replace("KKK", "SSS") if "KKKSS" in r else r for r in FACE]
def frost_barrage(f):                                     # eyes shut, shards push out of her mane one after another (0-5), full fan (5 = still), head back (6-7), thrown forward: all six fly (8), curve round and home onto the foe (9-11), it freezes (12-13) and breaks (14), she breathes out (15)
    s = scene(f); x = (1, 1, 1, 1, 1, 1, 0, -1, 2, 1, 0, -1, -1, -1, 0, 1)[f]; y = (10, 9, 9, 8, 9, 8, 9, 10, 8, 8, 8, 8, 8, 8, 9, 9)[f]; tx, ty = 23.2, 14
    if f in (12, 13): block(s, tx - (f - 12), ty + 1, (0, 1)[f - 12])
    if f in (14, 15): shatter(s, tx, ty, (.12, .5)[f - 14])
    wf.FACE = SHUT if f in (0, 1, 14, 15) else FACE; face(s, x, y, hair=False, eyes=ICE if 2 <= f <= 13 else None, talk=8 <= f <= 10); wf.FACE = FACE
    for i, (a, r, l) in enumerate(FAN):
        q = at_(10.4 + x, 8.6 + y, a)
        if f <= 7:
            g = pop(span(f, i * .8 - 1.2, i * .8 + 1)); r -= {6: 1, 7: 2.4}.get(f, 0)
            if g > .2: p = Pen(); shard(p, *q(r - 1), *q(r - 1 + (l + 1) * g), 2.9, ICE); s.put(p)
        elif f <= 11:                                     # flight: out of the mane, round the bend, into the foe
            u = (f - 7.4 - .12 * (i % 3)) / 3.5; b = q(r + 2); m = q(r + l + 6); at = lambda v: tuple((1 - v) ** 2 * b[j] + 2 * v * (1 - v) * m[j] + v * v * (tx, ty)[j] for j in (0, 1)); c = at(min(u, .94)); e = at(min(u, .94) + .05); n = hypot(e[0] - c[0], e[1] - c[1]) or 1; d = ((e[0] - c[0]) / n, (e[1] - c[1]) / n)
            p = Pen(); shard(p, c[0] - d[0] * 3.4, c[1] - d[1] * 3.4, c[0] + d[0] * 3, c[1] + d[1] * 3, 2.7, ICE); s.put(p)
    if f in (8, 9, 10): prey(s, (29, 25, 22)[f - 8], 11 + f % 2)
    if f == 11: p = Pen(); burst(p, tx, ty, 5, ICE, 8, .2); s.put(p)
    return s.done()


# ---------------------------------------------------------------- 3 Blizzard Circle
def blizzard(f):                                          # the first snow (0-1), four arms wind in (2-5), the whiteout closes over the foe's feet (6 = still, 7), lifts it and rolls it over (8-11), drops it (12); the storm blows out to the edge (13-15)
    s = scene(f, (20, 60, 140)); cx, cy = 15.5, 15.5; g = (.34, .45, .6, .75, .9, 1, 1, 1, 1, 1, 1, .95, .8, .62, .46, .36)[f]; turn_ = tau / 16 * (f - 6)
    def arm(a0, c, w, o0):
        p = Pen(); o, n = [], []
        for i in range(25): v = i / 24; u = 1 - g + g * v; a = a0 + o0 + u * 3.5; r = 4.4 + 13 * u; h = w * (.35 + u) * min(1, v * 5 + (g > .97)); o.append((cx + sin(a) * r, cy + cos(a) * r)); n.append((cx + sin(a) * (r - h), cy + cos(a) * (r - h)))
        p.poly(o + n[::-1], c); return p
    for i in range(4): a = tau * i / 4 + turn_; q = arm(a, DEEP, 5, 0); [q.im.alpha_composite(arm(a, *v).im) for v in ((ICE, 3.6, .02), (W, 1.9, .05))]; s.put(q)
    if g > .7: p = Pen(); p.oval(cx, cy, 6.6, (22, 50, 120)); s.put(p)
    rot = {8: 45, 9: 90, 10: 180, 11: 270}.get(f, 0); arms = {0: (.4, .5), 1: (.6, .5), 2: (1.6, 1.9), 13: (.7, .8), 14: (.3, .4), 15: (.2, .4)}.get(f, (2.4, 2.6)); y = 24.4 + {4: -1, 7: -2, 8: -2, 12: 1, 13: 2, 14: 1}.get(f, 0); x = 16 + {2: 1, 3: -1, 5: 1, 7: -1, 14: -1}.get(f, 0)
    s.paste(foe(x, y, mix((190, 86, 78), PALE, .3 if 8 <= f <= 12 else .15 if f in (7, 13) else 0), arms=arms, rot=rot), 0, {9: -1, 10: -3, 11: -1}.get(f, 0))      # numb with cold: its skin pales
    for r, w in ((8.4, 2.6), (11.4, 3)):
        if g > .85: b = .5 * sin(tau * (f - 6) / 5); p = Pen(); slash(p, cx, cy, r, -1.15 + b, 1.15 + b, w, PALE); s.put(p)
    return s.done()


# ---------------------------------------------------------------- 4 Pounce Rend
R1, RD, HK = (226, 90, 80), (140, 44, 60), (90, 26, 50)
GASH = {"a": (11.4, 22.4, 15.4, 29, W, 1.7), "b": (16.6, 15.4, 21, 28.6, W, 1.9), "c": (28, 22, 22.6, 29, ICE, 1.9)}
def bigfoe(q, gash="", hurt=False):
    p = Pen(); [p.poly(v, HK) for v in ([(12, 18), (10, 11), (16, 16)], [(24, 17), (28, 11), (28, 19)])]; p.poly([(11, 17.6), (14, 15.4), (24, 15.4), (28, 18), (28, 31), (12, 31), (10.6, 23)], R1); p.poly([(25, 15.4), (28, 18), (28, 31), (23.4, 31)], RD); p.poly([(13, 25), (26, 25), (24, 28), (15, 28)], HK); [p.poly([(a - 1, 25), (a + 1, 25), (a, 27)], W) for a in (15.4, 19.4, 23.4)]; q.put(p)
    E = (["YK..", ".YYK", "YK.."], ["..KY", "KYY.", "..KY"]) if hurt else (["YY..", "YYYY", ".YKK"], ["..YY", "YYYY", "KKY."])
    [px(q.im, v, x, 19, {"Y": (255, 226, 96), "K": HK}, False) for x, v in ((13, E[0]), (22, E[1]))]
    for g in gash:
        x0, y0, x1, y1, c, w = GASH[g]; m = ((x0 + x1) / 2, (y0 + y1) / 2); p = Pen(); [p.poly([(x0, y0), (m[0] + w * k, m[1]), (x1, y1), (m[0] - w * k, m[1])], v) for k, v in ((1, HK), (.55, c))]; q.put(p, False)
def paw(s, x, y, a=pi / 4):                               # her wolf paw, claws towards a (0 = right, pi/2 = down)
    T = lambda u, v: (x + cos(a) * u - sin(a) * v, y + sin(a) * u + cos(a) * v)
    p = Pen(); p.poly([T(-16, -3.4), T(-4, -3.4), T(-4, 3.4), T(-16, 3.4)], STRAP); s.put(p); p = Pen(); p.poly([T(-7.4, -5.4), T(-5.6, -3.6), T(-3, -5.4), T(-3, 5.4), T(-5.4, 3.8), T(-7.6, 5.4), T(-6.4, 1.8), T(-8.4, 0), T(-6.4, -1.8)], FUR); s.put(p)
    for v in (-4.8, 4.8, 0): p = Pen(); p.poly([T(4, v - 1.3), T(11 - abs(v) * .25, v * 1.25), T(4, v + 1.3)], W); p.poly([T(4, v), T(11 - abs(v) * .25, v * 1.25), T(4, v + 1.3)], PALE); s.put(p)
    p = Pen(); p.oval(*T(-.8, .4), 4.6, FURD); p.oval(*T(-.8, -.5), 4.2, W); [p.oval(*T(4 - abs(v) * .16, v), 2.1, c) for v, c in ((4.8, FUR), (0, W), (-4.8, W))]; s.put(p)
    p = Pen(); p.oval(*T(-1.4, 0), 2.2, (70, 106, 200)); [p.oval(*T(4.2 - abs(v) * .16, v), 1.05, (70, 106, 200)) for v in (-4.8, 0, 4.8)]; s.put(p, False)
def fist(s, x, y, a): rime(s, x, y, a, .85, -1); p = Pen(); p.limb([(x + 3.6, y - 5.8), (x + .6, y - 1.2)], STRAP, 3.2); p.oval(x, y - .2, 1.8, SKIN); s.put(p)
def pounce(f):                                            # the foe snarls (0), paw back (1), claws one (2-3), blade back (4), blade two (5-6), paw high (7), claws three from above (8), all three cuts open (9 = still, 10), the foe goes down (11-13), the next one comes up (14-15)
    s = scene(f); gash = ("", "", "", "a", "a", "a", "ac", "ac", "ac", "acb", "acb", "acb", "acb", "", "", "")[f]; dy = (0, 0, 1, 1, 0, 1, 1, 0, 3, 0, 1, 5, 9, 10, 6, 2)[f]; dx = (0, 0, 2, 1, 0, -2, -1, 0, 0, 0, 1, 0, 0, 0, 0, 0)[f]
    s.paste(layer(lambda q: bigfoe(q, gash, 2 <= f <= 3 or f in (5, 6) or f in (8, 11, 12))), dx, dy)
    if f == 2: p = Pen(); slash(p, 7, 10, 18, .2, 1.5, 5, W); s.put(p)
    if f == 5: p = Pen(); slash(p, 27, 9, 19, -1.3, .1, 5.4, ICE); s.put(p)
    fx, fy, fa = {2: (28, 4, -.2), 3: (27, 5, -.3), 8: (28, 4, -.2), 4: (27, 5, .5), 5: (20, 14, -1), 6: (22, 10, -1), 11: (26, 5, -.4), 12: (26, 6, -.5), 13: (25, 7, -.6)}.get(f, (25.4, 6, -.5)); px_, py_, pa = {1: (6, 5, .6), 2: (15, 15, .95), 3: (11, 14, 1.1), 4: (8, 9, .8), 5: (6, 7, .8), 6: (7, 6, .8), 7: (13, 3, 1.3), 8: (16.4, 13, 1.45), 11: (10, 10, .8), 12: (12, 11, .9), 13: (9, 9, .6), 14: (8, 7, .7)}.get(f, (9.6, 9.6, pi / 4))
    fist(s, fx, fy, fa); paw(s, px_, py_, pa); return s.done()


# ---------------------------------------------------------------- 5 Ice Prison
HEXA = [(15.5, 3.2), (25.4, 8.6), (25.4, 22.4), (15.5, 27.8), (5.6, 22.4), (5.6, 8.6)]; INN = [(15.5, 8.4), (21.6, 11.4), (21.6, 20), (15.5, 23.2), (9.4, 20), (9.4, 11.4)]
def prison(f):                                            # a foe walks up (0-1), ice teeth shoot out of the ground (2), six slabs close in from all sides (3-4), shut (5), it darkens and freezes (6-7 = still, 8), cracks run (9-10), the crystal bursts (11), the slabs fly off (12-13), it shakes itself and walks on (14-15)
    s = scene(f); ground(s, 26); d = {3: 5, 4: 2.2, 11: 2.2, 12: 4.6, 13: 7}.get(f, 0 if 5 <= f <= 10 else None); shut = 5 <= f <= 10; cs = (lit(ICE, .4), (54, 132, 216), (34, 92, 184), (54, 136, 220), ICE, W)
    if d is not None:
        for i in range(6):
            q = [HEXA[i], HEXA[(i + 1) % 6], INN[(i + 1) % 6], INN[i]]; m = (sum(v[0] for v in q) / 4 - 15.5, sum(v[1] for v in q) / 4 - 15.5); L = hypot(*m); p = Pen() if not shut or i == 0 else p; g = .03 * d * d if f > 10 else 0; p.poly([(a + m[0] / L * d, b + m[1] / L * d + g) for a, b in q], cs[i])
            if not shut: s.put(p)
        if shut: p.poly(INN, (150, 218, 250)); s.put(p); over = Image.new("RGBA", (32, 32)); ImageDraw.Draw(over).polygon([HEXA[0], HEXA[5], HEXA[4], (15.5, 15)], fill=(214, 244, 255, 90)); s.im.alpha_composite(over)
    x = 16 + (2, 1, 0, 0, 1, 0, 1, 0, -1, 0, 1, 0, 0, 0, 2, 3)[f]; arms = {0: (.3, .8), 1: (.9, .2), 2: (1.8, 1.9), 13: (.4, .3), 14: (.2, .5), 15: (.5, .6), 6: (1.9, 2.7), 8: (2.1, 2.7)}.get(f, (2.5, 2.7)); y = 25 + {1: -1, 11: -1, 12: 1, 13: 2, 14: 1, 15: -1, 2: -2}.get(f, 0); k = (0, 0, 0, 0, .1, .45, .84, .84, .84, .84, .84, .5, .3, .15, 0, 0)[f]
    v = foe(x, y, arms=arms); s.paste(tint(v, (18, 26, 84), k) if k else v)
    if 5 <= f <= 11: [s.im.putpixel((i + x - 16, j + y - 25), ((255, 244, 150) if (i + j) % 2 else (255, 214, 90)) + (255,)) for i in (12, 13, 17, 18) for j in (11, 12)]
    d = ImageDraw.Draw(s.im)
    if shut: d.line((7, 13, 10, 7), fill=W); d.line((7, 16, 9, 12), fill=PALE); d.line([(23, 13), (24, 16), (22, 19), (23, 21)], fill=W)
    if f == 6: v = 9; [d.line((v + i, 22, v + 6 + i, 7), fill=W) for i in (0, 1)]        # a gleam slides over the crystal
    if f in (9, 10): d.line([(15, 4), (17, 8), (14, 11), (18, 15), (15, 19)], fill=W); d.line([(8, 21), (11, 18), (9, 15)], fill=W)
    if f == 10: d.line([(18, 15), (21, 13), (25, 9)], fill=W); d.line([(15, 19), (18, 22), (17, 26)], fill=W); d.line([(14, 11), (10, 10), (6, 11)], fill=W)
    if 8 <= f <= 12: g = (3.5, -.6, 1.4, 1, 7)[f - 8]; q = at_(29.4, .6, -.8 + pi); rime(s, *q(g), -.8, 1.25); p = Pen(); p.oval(*q(g), 1.8, SKIN); s.put(p)        # her fang blade comes in from the corner and breaks it
    h = (0, .3, .6, 1.25, 1.1, 1, 1, 1, 1, 1, 1, .9, .7, .45, .25, 0)[f]
    if h: spikes(s, [(a, b, a + (c - a) * h, b + (e - b) * h, w) for a, b, c, e, w in ((6, 27.6, 4.6, 19.6, 4), (25, 27.6, 27.4, 18.8, 4.4), (10, 28, 9, 23, 3.4), (21, 28, 22, 23.4, 3.4))])
    return s.done()


# ---------------------------------------------------------------- 6 Pack Call
RUN2 = [".......H.H..", ".......HHH..", "........LbLH", ".DLLLLLLLWWK", "D.HLLLLLHH..", "..HHHHHHH...", "...HDDHD....", "...DHDH....."]
def wolf(s, x, y, c, eye, k): px(s.im, RUN2 if k else RUN, x, y - k, {"H": c, "L": lit(c, .5), "D": dim(c, .4), "K": (20, 24, 60), "W": lit(c, .8), "b": eye})
CALL = (([(14, 10), (9.6, 12.4), (7.6, 17)], 4.4), ([(13, 9), (9.4, 10), (6.4, 12.6)], 3)); LEGS = (((14.2, 23), (14.4, 26)), ((16.8, 23), (16.8, 26)))
PP = {"stand": dict(hip=(15, 20.4), neck=(15.4, 15.8), hd=(12, 6.4), arms=(((12, 18.2), (12, 20.8)), ((18.4, 18.4), (19, 20.8))), legs=LEGS, hair=(([(14, 10), (10.4, 13), (9.4, 18)], 4.4), ([(13, 9), (9.8, 11), (8, 14.6)], 3))),
      "breath": dict(hip=(15.4, 20.4), neck=(13.8, 15.8), hd=(9.4, 6.4), arms=(((10, 17), (7.6, 18.6)), ((17.4, 18.4), (20, 19.6))), legs=LEGS, hair=(([(11, 10), (7.4, 13), (6.6, 18)], 4.4), ([(11, 9), (6.8, 11), (5.4, 14.6)], 3))),
      "call": dict(hip=(15, 20.4), neck=(15.4, 15.8), hd=(11.4, 6), arms=(((11.4, 18), (13, 20.4)), ((20.6, 17.4), (19.8, 14.6))), legs=LEGS, hair=CALL, talk=True),
      "brake": dict(hip=(13.4, 21), neck=(13.4, 16.6), hd=(10.4, 7.2), arms=(((10, 17), (8, 15)), ((17, 18), (19.4, 16.4))), legs=(((11.4, 23), (12, 26)), ((17, 23), (19.4, 26))), hair=(([(12, 11), (14, 6), (19, 4.6)], 4.4), ([(11, 11), (8, 15), (8.4, 19)], 3))),
      "run0": dict(hip=(14, 19.4), neck=(17.6, 16), hd=(15.4, 6.6), arms=(((14, 18.4), (12, 16.6)), ((18.6, 19), (21.6, 18.4))), legs=(((11, 20.6), (8, 23)), ((17.6, 21), (18.6, 24.6))), hair=(([(16, 10), (10.4, 10), (5, 11.6)], 4.4), ([(15, 9), (10.4, 8), (6, 8)], 3))),
      "run1": dict(hip=(14, 18.8), neck=(17.4, 15.4), hd=(15.2, 6), arms=(((17.6, 18.6), (20.4, 18.6)), ((15, 18.4), (12.6, 19.6))), legs=(((16, 21.6), (13.6, 24)), ((14, 22), (11, 23.6))), hair=(([(16, 9.4), (10.4, 10.4), (5, 9.6)], 4.4), ([(15, 8.4), (10.4, 7), (6, 9)], 3)))}
def pack_call(f):                                         # she stands under the moon (0), breathes in, leaning back (1-2), calls: the rings go out (3-8), two wolves race in (4-7 = still), she runs between them, one ahead, one at her heel (9-11), the dark one overtakes (12-13) and slows down again (14-15)
    s = scene(f); p = Pen(); p.oval(15.5, 11.4, 9.4, PALE); p.oval(15.5, 11.6, 8.4, (74, 122, 206)); p.oval(18.6, 6.6, 1.4, (58, 100, 184)); s.put(p); ice_floor(s, 26, f * 5 % 8 if 9 <= f <= 13 else 0)
    name = ("stand", "breath", "breath", "call", "call", "call", "call", "call", "call", "run0", "run1", "run0", "run1", "run0", "brake", "stand")[f]; dx = (0, 0, -1, 0, 1, 0, 1, 0, 1, 1, 2, 1, 2, 3, 2, 1)[f]
    if 9 <= f <= 13: d = ImageDraw.Draw(s.im); [d.line((a - (f * 5 + a) % 7, b, a - (f * 5 + a) % 7 + 5, b), fill=c) for a, b, c in ((7, 8, PALE), (9, 13, W), (6, 18, PALE))]
    s.paste(layer(lambda q: pose(q, **PP[name])), dx, 0)
    if 4 <= f <= 8:
        for r in (2 + (f - 7) % 3 * 2.4, 2 + (f - 7) % 3 * 2.4 + 5):
            if r > 8 or f == 4 and r > 5: continue
            p = Pen(); p.line([(18.6 + sin(1.9 + (i - 4) * .17) * (r + 2), 12.6 + cos(1.9 + (i - 4) * .17) * (r + 2)) for i in range(9)], W if r < 5 else PALE, 1.1); s.put(p, False)
    a = {5: -8, 6: -3, 7: 3, 8: 2, 9: 0, 10: 1, 11: 3, 12: 16, 13: 25}.get(f); b = {4: -5, 5: 3, 6: 11, 7: 17, 8: 21, 9: 22, 10: 21, 11: 22, 12: 26}.get(f)
    if a is not None: wolf(s, a, 19, (62, 96, 190), ICE, (f + 1) % 2)
    if b is not None: wolf(s, b, 19, FUR, DEEP, (f + 1) % 2)
    return s.done()


# ---------------------------------------------------------------- 7 White Hunt
HP = {"stalk": dict(hip=(10.4, 22), neck=(12.4, 19.8), hd=(6.6, 11.4), arms=(((10, 20.4), (8, 22)), ((15.4, 21), (17.6, 20.6))), legs=(((8.6, 23.6), (6.6, 23.4)), ((13.2, 23.6), (13.8, 25.8))), hold=(None, 1.5), hair=(([(8, 15), (5.4, 17), (4, 20)], 4),)),
      "leap": dict(hip=(10.6, 20), neck=(14, 17), hd=(10.4, 8.2), arms=(((11, 18.6), (8.8, 20)), ((17, 15.6), (18.4, 13))), legs=(((8, 21.6), (5.4, 23.4)), ((12, 23), (9, 25))), hold=(None, 2.4), hair=(([(11, 12), (7, 14), (4, 18)], 4),)),
      "run": dict(hip=(12, 21), neck=(15, 18), hd=(12, 8.6), arms=(((12, 19.6), (9.8, 21)), ((17.6, 19.6), (20, 19))), legs=(((9.4, 22.4), (6.6, 23.6)), ((15, 22.6), (16.4, 25))), hold=(None, 1.6), hair=(([(13, 12), (8, 12), (4, 14)], 4),))}
def white_hunt(f):                                        # inside the storm ring the prey runs and she prowls (0-1), the red mark closes on it (2-3), locked (4 = still, 5), she springs (6), cuts through it (7), lands beyond while it breaks (8-9), runs back along the ring (10-13), the next prey falls in (12-15)
    s = scene(f, (20, 56, 140)); back = s.im.copy(); cx, cy = 15.5, 15.5; X, Y = {0: (22, 10), 1: (22, 7), 12: (21, 3), 13: (20, 5), 14: (20, 8), 15: (22, 11)}.get(f, (20, 8)); r = {1: 10.4, 2: 8.6, 3: 7.4, 4: 6.2, 5: 5.8, 6: 6.2, 7: 7}.get(f)
    if r: p = Pen(); spot(p, 20, 11, r, RED, 1.2); m = Pen(); m.oval(cx, cy, 12, W); p.im.putalpha(ImageChops.darker(p.im.getchannel("A"), m.im.getchannel("A"))); s.put(p)
    if r and 3 <= f < 7: p = Pen(); spot(p, 20, 11, r - 2, (255, 176, 180), 1); s.put(p, False)
    if f <= 7 or f >= 12: prey(s, X, Y + (1 if f in (3, 5) else 0))
    name, dx, dy, flip = (("stalk", 0, 1, 0), ("stalk", 1, 0, 0), ("stalk", 0, 1, 0), ("stalk", 0, 0, 0), ("stalk", 0, 0, 0), ("stalk", -1, 1, 0), ("leap", -1, 1, 0), ("leap", 4, -1, 0), ("run", 5, -1, 0), ("run", 6, 0, 1), ("run", 4, 1, 1), ("run", 1, 1, 1), ("run", -2, 1, 1), ("stalk", -2, 1, 0), ("stalk", -1, 0, 0), ("stalk", 0, 0, 0))[f]
    if f in (6, 7): s.paste(tint(layer(lambda q: pose(q, **HP["leap"], eyes=ICE, bk=.55)), DEEP, .8), dx - 4, dy + 3, .6)
    if f in (8, 9, 10): shatter(s, 11.4, 10, (.1, .4, .75)[f - 8])
    if f in (7, 8): p = Pen(); cut(p, 17, 14, 2.35, 24, 4.4 - 1.8 * (f - 7), ICE, 3); s.put(p)
    v = layer(lambda q: pose(q, **HP[name], eyes=ICE, bk=.55)); s.paste(mirror(v) if flip else v, dx, dy); m = Image.new("L", (32, 32)); ImageDraw.Draw(m).ellipse((3, 3, 28, 28), fill=255); s.im = Image.composite(s.im, back, m)       # nothing sticks out of the storm ring
    p = Pen(); p.oval(cx, cy, 13, ICE); p.oval(cx + .4, cy + .4, 12.2, DEEP); p.cut(cx, cy, 11.2); s.put(p)
    for i in range(3): a = tau * i / 3 + tau * (f - 4) / F; p = Pen(); slash(p, cx, cy, 13.2, a + .3, a + 1.7, 2 + (.8 if i == f % 3 else 0), W, False); s.put(p, False)
    return s.done()


ICONS = [("winter_glacier_fang_slash", "Glacier Fang Slash", "She coils, dashes low and cuts in one great crescent; the foe stands frozen behind her and breaks.", glacier_slash, 5),
         ("winter_frost_barrage", "Frost Barrage", "Six shards push out of her mane; she throws her head forward and they curve onto the foe.", frost_barrage, 5),
         ("winter_blizzard_circle", "Blizzard Circle", "Four white arms wind in, lift the foe and roll it over, then drop it and blow out.", blizzard, 6),
         ("winter_pounce_rend", "Pounce Rend", "Three hits from three sides: claws, fang blade, claws from above. The foe goes down.", pounce, 9),
         ("winter_ice_prison", "Ice Prison", "Slabs of ice close round the foe from all sides, freeze it, crack and burst.", prison, 7),
         ("winter_pack_call", "Pack Call", "She breathes in and calls; two wolves race past and she runs with them.", pack_call, 7),
         ("winter_white_hunt", "White Hunt", "The red mark closes on the prey inside the storm ring; she springs and cuts through it.", white_hunt, 4)]
if __name__ == "__main__":
    if sys.argv[1:2] == ["look"]:
        for sid, _, _, fn, _ in ICONS:
            o = Image.new("RGB", (8 * 230, 2 * 262), (30, 30, 34)); fr = [fn(f) for f in range(F)]
            for f, v in enumerate(fr): o.paste(v.resize((224, 224), 0), (f % 8 * 230, f // 8 * 262)); o.paste(v.resize((16, 16), Image.BOX), (f % 8 * 230 + 4, f // 8 * 262 + 230)); o.paste(v, (f % 8 * 230 + 40, f // 8 * 262 + 226))
            o.save(os.path.join(sys.argv[2], sid + ".png"))
        sys.exit()
    done = []
    for sid, name, line, fn, still in ICONS: fr = save(OUT, sid, "Unique", fn); assert len(fr) == F; done.append((sid, name, "Unique", line, fr)); print(sid, "still =", still, f"{moves(fr):.0%} moves")
    sheet(done, os.path.join(OUT, "sheet"), "Winterfang's attacks, moving (scripted pixel art, preview only)", steps=(2, 5, 8, 11))
