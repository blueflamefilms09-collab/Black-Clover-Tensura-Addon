"""Emberwing Knight icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, PLATE, GILT, HAIR, SKIN, SCARF = (240, 100, 34), (62, 48, 80), (240, 176, 76), (238, 232, 246), (185, 117, 77), (222, 86, 30)
RED, HOT, YEL, PALE, CHAR, BLUE = (200, 44, 28), (255, 132, 34), (255, 206, 80), (255, 244, 196), (40, 18, 30), (90, 170, 255)
STILL = {"emberwing_falling_embers": 8, "emberwing_feather_fuses": 3}


def scene(kind, f=0, low=(116, 40, 44), high=(24, 14, 34), glow=1.0, floor=None):      # hot air: the ember light comes from below and fades up into violet smoke
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32):
            k = max(0, min(1, (y - 4 + 1.6 * sin(x * .55) + abs(x - 15.5) * -.18) / 26)) ** 1.6 * glow; q[x, y] = mix(high, low, round(k * 6) / 6) + (255,)
    if floor: d = ImageDraw.Draw(s.im); d.rectangle((3, floor, 28, 28), fill=(46, 26, 40)); d.line((3, floor, 28, floor), fill=(150, 66, 50))
    return s
def finish(s):                                           # a small gold wing in every corner
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 1, GILT), (3, 1, GILT), (1, 2, GILT), (1, 3, GILT), (2, 2, (255, 226, 150)), (4, 1, (150, 40, 30)), (1, 4, (150, 40, 30)))]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
RAMP = ((0, (255, 232, 150)), (.2, YEL), (.42, HOT), (.62, (226, 72, 28)), (.8, (150, 28, 30)), (.93, CHAR))
def ramp(u): return [c for v, c in RAMP if u >= v][-1]
def feather(p, x, y, a, ln, w, burn=0, dark=0, shaft=True, barbs=0):   # one flame feather, root at (x, y): pale root, red below, charred tip; burn 0..1 eats it from the tip with a glowing edge; barbs = ragged sides
    P = at(x, y, a); n = 14; h = lambda u: w / 2 * min(1, u * 3 + .25) * (1 - max(0, u - .55) / .45 * .9) if u < 1 else 0; end = 1 - burn
    for i in range(n):
        u, v = i / n, min(end, (i + 1) / n)
        if u >= end: break
        c = ramp(u); c = dim(c, dark) if dark else c
        if burn and v >= end - .001: c = PALE
        elif burn and v >= end - 1.2 / n: c = HOT
        q = barbs * ln / n; p.poly([P(u * ln + q, -h(u)), P(v * ln + q, -h(v)), P(v * ln), P(v * ln + q, h(v)), P(u * ln + q, h(u)), P(u * ln)], c)
        if barbs and i % 4 == 3 and u > .2: p.d.polygon([(X * Z, Y * Z) for X, Y in (P(u * ln + q, h(u) + .5), P(v * ln + q, h(v) + .5), P(u * ln, h(u) * .4))], fill=(0, 0, 0, 0)); p.d.polygon([(X * Z, Y * Z) for X, Y in (P(u * ln + q - 1.8, -h(u) - .5), P(v * ln + q - 1.8, -h(v) - .5), P(u * ln - 1.8, -h(u) * .4))], fill=(0, 0, 0, 0))
    if shaft: p.line([P(-1.6 if barbs else 0), P(ln * min(end, .8))], (150, 40, 24) if barbs else (255, 240, 190), 1.1 if barbs else .7)
def wing(p, x, y, sx, a0, a1, ln, w=4.4, burn=0, n=6, t=0):    # a fan of feathers; angles from the top feather (a0) to the lowest (a1), for the right side (sx = 1) or mirrored
    for i in range(n): u = i / (n - 1); feather(p, x, y, sx * (a0 + (a1 - a0) * u + .05 * sin(tau * (t + u))), ln * (1 - .28 * abs(u - .35)), w, burn * (.7 + .3 * ((i * 5) % 3) / 2), .22 * (i % 2), False)
def sword(s, x, y, a, k=1, blue=0, ln=17, t=0):          # Cinderflow: horned dark guard with the ember stone, a blade of flowing fire; blue = 1: trimmed down to a thin blue edge
    P = at(x, y, a, k); p = Pen()
    if blue < 1:
        for c, m in (((206, 48, 24), 1), (HOT, .72), (YEL, .46), (PALE, .2)):
            o = [P(1 + ln * i / 10, (2.5 * m * (1 - blue) + .3) * (1 if i < 9 else .6) * (1 + .26 * sin(i * 1.7 + tau * t)) if i < 10 else 0) for i in range(11)]; q = [P(1 + ln * i / 10, -(2.5 * m * (1 - blue) + .3) * (1 if i < 9 else .6) * (1 + .26 * sin(i * 1.7 + 2 + tau * t)) if i < 10 else 0) for i in range(11)]; p.poly(o + q[::-1], c)
    else: p.poly([P(1, -1.5), P(ln - 2, -1.2), P(ln + 1, 0), P(ln - 2, 1.2), P(1, 1.5)], BLUE); p.poly([P(1, -.6), P(ln - 1, 0), P(1, .6)], W)
    s.put(p); p = Pen(); p.line([P(-5), P(0)], (52, 36, 66), 2.2 * k); p.oval(*P(-5.6), 1.5 * k, GILT)
    for v in (-1, 1): p.poly([P(-1, 0), P(1.4, 0), P(1.6, v * 4), P(4.6, v * 6.4), P(1.4, v * 6.2), P(-1, v * 3.4)], GILT if v < 0 else dim(GILT, .3))
    p.poly([P(-2, 0), P(.6, -1.9), P(3.2, 0), P(.6, 1.9)], HOT); p.poly([P(-1, 0), P(.6, -.9), P(2.2, 0), P(.6, .5)], PALE); s.put(p)
FACE = ["....LHHLLHH.....", "..LLHHDLHHHLHD..", ".LHHDLHHDHHHHHD.", ".HHLHHHHHLHHDHHD", "LHHHDHHDHHHLHHHD", "HHDHSHHSHHDHHHDD", "GHSSSSSSSHSHDHHD", "GGKKKSSSKKKSHHD.", "gGSWEsSSWESsHDH.", "GGSWEsSSWEsSDHD.", ".gSSSSsSSSSsHD..", "..SSSSssSSss....", "..SSSmmmmSss....", "...sSSSSSss.....", "..OOosssssOOo...", ".OOOOOoooOOOOoo.", "GOOPOOOOOOOPOoGG", "PGPPPOOOOPPPPGPP"]
def face(s, x, y, shut=False, hot=0):
    r = [v.replace("WE", "SS") if shut and i == 8 else v.replace("WE", "KK") if shut and i == 9 else v for i, v in enumerate(FACE)]
    px(s.im, r, x, y, {"H": mix((214, 206, 230), YEL, .25 * hot), "L": W, "D": (150, 138, 178), "K": (92, 50, 46), "S": mix(SKIN, (240, 150, 80), .5 * hot), "s": (138, 78, 58), "W": W, "E": (255, 140, 20), "m": (110, 44, 44), "G": GILT, "g": dim(GILT), "O": SCARF, "o": (150, 46, 30), "P": PLATE})


# ---------------------------------------------------------------- Extra: still
def trimmed_wick(f):                                     # the sword lies flat, its flame pinched to a thin blue edge; the flare it held back rises from it as one curling wave of fire
    s = scene("Extra", glow=.7); p = Pen()
    for c, k in (((206, 48, 24), 1), (HOT, .74), (YEL, .46), (PALE, .2)):
        X = lambda v: 17.5 + (v - 17.5) * k; b = 22; p.poly([(X(8), b), (X(8.6), b - 6 * k), (X(12), b - 11 * k), (X(10.8), b - 17 * k), (X(16.6), b - 13.6 * k), (X(18.4), b - 19 * k), (X(22), b - 13 * k), (X(27), b - 14.6 * k), (X(25.8), b - 8 * k), (X(28), b - 4 * k), (X(27), b)], c)
    s.put(p); sword(s, 8.6, 23, pi / 2, 1, 1, 18); return finish(s)
def soft_landing(f):                                     # from behind: white curls, dark plate, and both wings hang down like a wide bell that holds the warm air; the feet are still off the ground
    s = scene("Extra", glow=1.15); s.e.ellipse((7, 24, 24, 29), fill=(110, 50, 14)); s.bake(); p = Pen(); [p.poly([(16 + v * .9, 19), (16 + v * 2.6, 19), (16 + v * 2.3, 24.4), (16 + v * 1.1, 25.6)], PLATE if v < 0 else dim(PLATE, .3)) for v in (-1.2, 1.2)]; s.put(p)
    p = Pen(); wing(p, 14, 11.4, -1, 1.75, .3, 14.4, 4.8); wing(p, 18, 11.4, 1, 1.75, .3, 14.4, 4.8); s.put(p); p = Pen(); p.poly([(12.6, 11), (19.4, 11), (18.4, 20), (13.6, 20)], PLATE); p.rect(15.2, 11, 16.8, 20, SCARF); p.rect(13, 17.6, 19, 18.8, GILT); s.put(p)
    px(s.im, ["..LLHHH..", ".LHHLHHD.", "LHLHHHHHD", "HHHDHLHHD", "HDHHHHDHD", ".HHDHHHD.", "..DHDDD.."], 11.6, 4, {"L": W, "H": (216, 208, 232), "D": (150, 138, 178)}); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def burn_down(f):                                        # their face before the open wings: the feathers burn down like candles (2-9), glow at the ends, and grow back (10-15); one blink
    s = scene("Unique", f); b = (0, 0, .06, .14, .22, .3, .38, .46, .52, .54, .5, .38, .26, .16, .08, .02)[f]; p = Pen(); wing(p, 11, 17, -1, 2.75, .7, 14.5, 5, b, 7, s.t); wing(p, 21, 17, 1, 2.75, .7, 14.5, 5, b, 7, s.t); s.put(p)
    face(s, 8, 8 + (f in (6, 7, 8, 9)), f in (11, 12), b * 1.6); r = random.Random(3)
    for i in range(7): u = (s.t + r.random()) % 1; s.e.point((4 + int((i * 6.3 + 2 * sin(tau * u)) % 24), 26 - int(22 * u)), fill=(255, 170, 60))
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def feather_fuses(f):                                    # one great feather flies up to the right, its lit end eats along it (0-8), the rest goes off (9-11), the next one glides in
    s = scene("Unique", f, glow=.6); b = (.1, .14, .2, .26, .32, .4, .5, .6, .72)[f] if f < 9 else 0
    if f < 9:
        o = .5 * f; p = Pen(); feather(p, 26 - .3 * f, 6.4 + .3 * f, -pi / 4 + .06 * sin(f), 27, 10, b, 0, True, 1.6); s.put(p); e = 27 * (1 - b); X, Y = 26 - .3 * f - .707 * e, 6.4 + .3 * f + .707 * e; p = Pen(); burst(p, X, Y, 4.4 + (f % 2), HOT, 7, f); s.put(p)
        for i in range(5): s.e.point((int(X - 1 - i * 1.4 + (f + i) % 2), int(Y + 1 + (i * 3 + f) % 4)), fill=(255, 160, 50))
    elif f < 13:
        r = (9, 13, 11, 6)[f - 9]; p = Pen(); burst(p, 20, 12, r, HOT, 9, .2 * f) if f < 12 else None; [p.oval(20 + r * sin(i * 1.26 + f), 12 + r * cos(i * 1.26 + f), 1.8 - .3 * (f - 9), YEL) for i in range(5)]; s.put(p)
    if f > 11: k = (12, 6, 2, .6)[f - 12]; p = Pen(); feather(p, 26 - k * 1.7, 6.4 + k * 1.7, -pi / 4, 27, 10, .08, 0, True, 1.6); s.put(p)
    return finish(s)
def ember_wake(f):                                       # seen from behind: they skim low over the dark plain, and the wing tips draw two furrows of fire that come towards us
    s = scene("Unique", f, (96, 34, 40), (28, 16, 40)); d = ImageDraw.Draw(s.im); d.rectangle((3, 15, 28, 28), fill=(44, 26, 40)); d.line((3, 15, 28, 15), fill=(196, 84, 48)); y = 10.4 + 1.2 * sin(tau * s.t)
    for i in range(3): u = ((i + s.t * 3) / 3) % 1; Y = 16 + 12 * u ** 2; d.line((8 - 4 * u, Y, 24 + 4 * u, Y), fill=(84, 44, 54))
    for i in range(6):
        u = (i + (s.t * 3) % 1) / 6
        for sx in (-1, 1): p = Pen(); tongue(p, 16 + sx * (7.6 + 3.4 * u), 17 + 12.6 * u ** 1.3, 4 + 7 * u, 2.6 + 3.6 * u, s.t * 2 + .2 * sx); s.put(p, u > .5)
    b = sin(tau * s.t); p = Pen(); [feather(p, 16 + sx * 1.6, y, sx * (2.15 - .36 * j + .2 * b), 12.4 - j * 1.9, 3.8, 0, .22 * (j % 2), False) for sx in (-1, 1) for j in range(4)]; s.put(p); p = Pen(); p.poly([(13.4, y - 1), (18.6, y - 1), (17.6, y + 6), (14.4, y + 6)], PLATE); p.rect(15.4, y, 16.6, y + 6, SCARF); s.put(p)
    p = Pen(); p.limb([(15, y + 5), (14.6, y + 8.6)], PLATE, 2); p.limb([(17, y + 5), (17.6, y + 8)], PLATE, 2); s.put(p); px(s.im, [".LHHL.", "LHLHHD", "HHHDHD", "HDHHDD", ".DHDD."], 13, y - 5, {"L": W, "H": (216, 208, 232), "D": (150, 138, 178)}); return finish(s)
def flint_and_steel(f):                                  # the blade scrapes down the plate of the forearm (0-6), white sparks jump, the blade takes fire (6-11), it goes back for the next stroke
    s = scene("Unique", f, glow=.5); o = (-5, -4, -2, 0, 2, 4, 5, 5, 5, 5, 4, 2, -1, -3, -5, -5.4)[f]; on = 1 <= f <= 7; fire = (1, 1, 1, 1, .5, .3, .1, 0, 0, 0, 0, .3, .5, 1, 1, 1)[f]
    P = at(5, 27, pi * .75); p = Pen(); p.limb([P(-2), P(26)], (92, 74, 118), 9.4); [p.line([P(v, -4.2), P(v + 1, 0), P(v, 4.2)], GILT, 1.5) for v in (4, 10, 16, 22)]; s.put(p)       # the arm plate, from the lower left
    Q = at(16 - o * .5, 15 - o * .1, pi * 1.25); a = pi * 1.25; sword(s, 24.6 - o * .55, 24.6 - o * .5, a, .9, fire, 24, s.t * 3)
    if on:
        X, Y = 15.4 - .3 * o, 14.6 + .1 * o; p = Pen(); burst(p, X, Y, 6 + f % 2, YEL, 8, f * .5); s.put(p); r = random.Random(f)
        for _ in range(9): u = r.uniform(4, 13); v = r.uniform(-1.2, 1.4); s.e.line((X + u * cos(v), Y + u * sin(v), X + (u + 1.4) * cos(v), Y + (u + 1.4) * sin(v)), fill=(255, 230, 150))
    return finish(s)
def lantern_of_wings(f):                                 # the wings close feather by feather to a tall lantern under a gold ring (0-6), it glows, then they open and throw the light off (11-13)
    s = scene("Unique", f, glow=.45, floor=26); c = (.35, .55, .75, .9, 1, 1, 1, 1, 1, 1, 1, .7, .2, 0, .05, .2)[f]; g = (.3, .4, .55, .7, .85, 1, .9, 1, .9, 1, 1, 1, .8, .4, .2, .2)[f]
    p = Pen(); p.oval(16, 17, 4 + 3 * g, mix((120, 40, 30), HOT, g), 5 + 4.4 * g); p.oval(16, 17.6, 2 + 3 * g, mix(HOT, YEL, g), 4 + 3 * g); p.oval(16, 18.4, 1 + 1.8 * g, PALE, 2.4 + 2.2 * g); s.put(p, False)
    px(s.im, [".LHHLH.", "LHHLHHD", "HHSHSHD", "HESSEsD", ".SSSss.", ".OOOoo.", "PPOOPPP", "PPPPPP.", ".GGGGG.", ".PPPPP.", ".P..PP.", ".P..PP."], 12.5, 14, {"L": W, "H": (216, 208, 232), "D": (150, 138, 178), "S": SKIN, "s": (138, 78, 58), "E": (255, 150, 20), "O": SCARF, "o": (150, 46, 30), "P": PLATE, "G": GILT})
    for sx in (-1, 1):                                   # panes: each feather bows from the foot up to the ring
        for i in range(4):
            w = (1.4 + 2.9 * i) * c + (1 - c) * (6 + 2.6 * i); top = 6.4 * c + (1 - c) * (9 + 4 * i); q = []; p = Pen(); x0 = 16 + sx * (1 + .7 * i) * (1 if c > .5 else 1.4)
            for j in range(9): u = j / 8; q.append((x0 + sx * w * sin(pi * (.12 + .74 * u)) ** .8 if c > .3 else x0 + sx * w * 1.2 * u, 26 + (top - 26) * u))
            if i: [p.line([q[j], q[j + 1]], ramp(.1 + .1 * j if c < .5 else .85 - .1 * j), 2.1) for j in range(8)]; s.put(p)
    p = Pen(); y = 4.4 + 2 * (1 - c); p.oval(16, y, 2, GILT, 1.7); p.cut(16, y, .8); p.poly([(11.4, y + 4.4), (13.4, y + 1.6), (18.6, y + 1.6), (20.6, y + 4.4)], GILT); p.poly([(16, y + 1.6), (18.6, y + 1.6), (20.6, y + 4.4), (16, y + 4.4)], dim(GILT, .3)); s.put(p) if c > .5 else None
    if 11 <= f <= 13: u = (f - 10) / 3; p = Pen(); ring(p, 16, 20, 5 + 12 * u, 2 + 5 * u, YEL, 1.8 - u * .6); s.put(p, False)
    return finish(s)
def thermal(f):                                          # the ground glows through its cracks; the air stands up in long soft waves of heat and lifts a foe off its feet
    s = scene("Unique", f, glow=1.2, floor=25); d = ImageDraw.Draw(s.im); [d.line(q, fill=c) for q, c in (((5, 28, 10, 26, 14, 28), YEL), ((27, 28, 22, 26, 18, 28), YEL), ((13, 27, 20, 27), PALE))]
    def wave(x, w, ph, cs):                              # one tongue of hot air: thick at the ground, thin and bent away at the top, its waves climb
        for c, k in cs: q = [(x + (x - 16) * .22 * u + (.4 + 1.5 * u) * sin(tau * (1.1 * u - s.t * 2 + ph)), 27 - 24 * u, w * k * (1 - .72 * u)) for u in (i / 16 for i in range(17))]; p.poly([(X - h, Y) for X, Y, h in q] + [(X + h, Y) for X, Y, h in q[::-1]], c)
    for x, w, ph in ((12, 2, .3), (20, 2, .8)): p = Pen(); wave(x, w, ph, ((RED, 1),)); s.put(p, False)
    s.paste(foe(16 + sin(tau * s.t), 23 - 1.6 * cos(tau * s.t), rot=18 * sin(tau * s.t), arms=(2.6, 2.2)))
    for x, w, ph in ((7.6, 3.4, 0), (24.4, 3.4, .5)): p = Pen(); wave(x, w, ph, ((RED, 1), (HOT, .7), (YEL, .36))); s.put(p)
    p = Pen(); [tongue(p, x, 28.4, 5 + 1.4 * sin(tau * (s.t * 2 + x * .2)), 4.4, s.t * 2 + x * .3) for x in (12, 16, 20)]; s.put(p); return finish(s)
def falling_embers(f):                                   # they dive head first, wings swept up (0-5), the wings break on the ground (6-7): feathers of fire stand in it like swords and burn down (8-14)
    s = scene("Unique", f, glow=.9, floor=25)
    if f < 6 or f == 15:
        y = {15: -3, 0: 2, 1: 5, 2: 8, 3: 11, 4: 14, 5: 17}[f]; p = Pen(); [tongue(p, x, y + 3, h, w, s.t * 4 + x) for x, h, w in ((16, 26, 12), (12, 20, 7), (20, 20, 7))]; s.put(p); p = Pen(); [feather(p, 16 + v * 1.6, y + 4, v * (pi - .22 - .24 * j), 17 - 2.4 * j, 4.4, 0, .2 * (j % 2), False) for v in (-1, 1) for j in (2, 1, 0)]; s.put(p)
        p = Pen(); p.poly([(13, y - 1), (19, y - 1), (18.6, y + 6), (13.4, y + 6)], PLATE); p.rect(13, y + 1, 19, y + 3, SCARF); s.put(p); px(s.im, [".SSSss.", "HESSEsD", "HHSHSHD", "LHHLHHD", ".LHHLD."], 12.5, y + 5, {"L": W, "H": (216, 208, 232), "D": (150, 138, 178), "S": SKIN, "s": (138, 78, 58), "E": (255, 200, 60)})
        s.e.ellipse((16 - y / 2, 24, 16 + y / 2, 28), fill=(140, 60, 10)) if y > 0 else None
    else:
        b = {6: 0, 7: 0, 8: 0, 9: .06, 10: .18, 11: .32, 12: .48, 13: .64, 14: .82}[f]; k = {6: .6, 7: 1}.get(f, 1)
        if f < 9: p = Pen(); burst(p, 16, 23, (15, 13, 7)[f - 6], HOT, 10, .16); s.put(p)
        for x, yy, a, L in ((9.4, 21, .1, 13), (22.6, 21, -.1, 13), (5.6, 25, .22, 14), (26.4, 25, -.22, 14), (16, 20, 0, 15), (11.4, 27, .1, 16), (20.6, 27, -.1, 16)): p = Pen(); feather(p, x, yy, pi + a, L * k, 4.8, b); s.put(p)
        if f in (8, 9, 10): p = Pen(); ring(p, 16, 25, (8, 12, 15)[f - 8], 3, YEL, 1.4); s.put(p, False)
    return finish(s)


ICONS = [("emberwing_trimmed_wick", "Trimmed Wick", "Extra", "Attack. The blade is pinched to a thin blue edge, the fire it held back rises from it.", trimmed_wick),
         ("emberwing_soft_landing", "Soft Landing", "Extra", "Passive. Both wings hang round them like a bell of warm air: slow falling.", soft_landing),
         ("emberwing_wings_that_burn_down", "Wings That Burn Down", "Unique", "The feathers behind them burn down like candles and grow back. Wakes five passives and holds six attacks.", burn_down),
         ("emberwing_feather_fuses", "Feather Fuses", "Unique", "Attack. A great feather flies with its end alight and goes off.", feather_fuses),
         ("emberwing_ember_wake", "Ember Wake", "Unique", "Attack. They skim over the ground, two burning furrows behind the wing tips.", ember_wake),
         ("emberwing_flint_and_steel", "Flint and Steel", "Unique", "Attack. The blade scrapes down the arm plate until it takes fire.", flint_and_steel),
         ("emberwing_lantern_of_wings", "Lantern of Wings", "Unique", "Attack. The wings close to a tall lantern round their light, then throw it off.", lantern_of_wings),
         ("emberwing_thermal", "Thermal", "Unique", "Attack. A turning column of hot air carries a foe off the ground.", thermal),
         ("emberwing_falling_embers", "Falling Embers", "Unique", "Attack, the big one. They dive, and the wings stand in the ground like burning swords.", falling_embers)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Emberwing Knight icons (scripted pixel art, preview only)", steps=(1, 4, 9, 12))
