"""Ironvine Duelist icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
Frame 6 of every moving icon is its still picture."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
RIM, VINE, IRON, SILVER, TEAL, NAVY, SKIN, AMBER = (143, 196, 180), (84, 148, 124), (178, 190, 210), (226, 236, 240), (36, 92, 100), (38, 42, 70), (146, 88, 62), (255, 178, 50)
HOT, LEAF = (255, 104, 40), (190, 226, 206)
icon_kit.HEADS["duel"] = ["..LHHLHHLH..", ".LHLHHLHHLH.", "lHHHHLHHHHHl", "ClHHHSSHHHlC", "lHHHSSSSHHHl", "CHHSSSSSSHHC", ".HSWBSSSWBH.", ".HSWBSSSWBH.", ".HSSSSSSSsH.", "..SSSMMSss..", "...SSSSss..."]
DUEL = Look(skin=SKIN, hair=NAVY, eye=AMBER, top=IRON, leg=(196, 196, 206), trim=TEAL, boot=(40, 40, 58), front="duel", cape=TEAL)


def scene(kind, f=0, inner=(98, 60, 84), outer=(24, 16, 38), mid=(16, 15)):      # plum dusk behind garden railings: steel and green stand out on it
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): b = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 17); q[x, y] = mix(b, (14, 10, 24), .35 if (x + y) % 9 == 0 or (x - y) % 9 == 0 else 0) + (255,)
    return s
def finish(s):                                           # an iron leaf across each corner of the patina rim
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1):
            for a, b, c in ((1, 1, SILVER), (2, 1, IRON), (3, 1, IRON), (4, 1, VINE), (1, 2, IRON), (1, 3, IRON), (1, 4, VINE), (2, 2, (58, 66, 88)), (3, 2, VINE), (2, 3, VINE)): d.point((31 - a if sx else a, 31 - b if sy else b), fill=c)
    return im
def leaf(p, x, y, a, ln, c=IRON, w=.5):                  # iron leaf, root at (x, y): lit half, dark half
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + (dx * v + dy * u * w) * ln, y + (dy * v - dx * u * w) * ln); lo = 1 if dy * .5 - dx * .8 > 0 else -1
    p.poly([at(0), at(.4, .7), at(1), at(.4, -.7)], dim(c)); p.poly([at(0), at(.4, -.7 * lo), at(1)], lit(c, .6)); p.line([at(0), at(.8)], c, .5)
def vine(p, pts, w=2, c=VINE): p.line(pts, dim(c, .45), w); p.line([(x - w * .16, y - w * .2) for x, y in pts], c, w * .62); p.line([(x - w * .24, y - w * .3) for x, y in pts], lit(c, .6), w * .24)
def rapier(s, x, y, a, ln=24, k=1, leaves=True):           # Briar Oath: slim blade, ring guard of iron vine, dark grip; guard at (x, y)
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + (dx * v + dy * u) * k, y + (dy * v - dx * u) * k); W2 = 1.35
    p = Pen(); p.limb([at(-6), at(0)], (74, 48, 52), 2 * k); p.oval(*at(-6.4), 1.3 * k, IRON); s.put(p); p = Pen(); L = ln / k
    p.poly([at(0, -W2), at(L - 4, -W2 * .8), at(L), at(0)], W); p.poly([at(0, W2), at(L - 4, W2 * .8), at(L), at(0)], (146, 158, 186)); s.put(p)
    p = Pen(); q = [at(.6 + 1.7 * cos(tau * i / 20), 4.6 * sin(tau * i / 20)) for i in range(21)]; vine(p, q, 1.7 * k, IRON); leaves and [leaf(p, *at(.6, u * 4.4), a + u * b, 3.6 * k, LEAF) for u, b in ((-1, -.7), (1, -.7), (-1, 2.2), (1, 2.2))]; s.put(p); return at
FACE = [".....NLNNLN.....", "...LNNLNNLNNL...", "..NNLNNLNNNLNN..", ".gNLNNLNNLNNNLg.", "gGNNNNNSSNNNNNGg", "GgGNNNSSSSNNNGgG", "gGNNSSSSSSSSNNGg", ".gNNKKSSSSKKNNg.", "..NSWASSSSWAsN..", "..NSWASSSSWAsN..", "..NSSSSSSSSSsN..", "..N.SSSmmSSs.N..", "..N..SSSSSs.....", "...TTtssssTTT...", ".IITTWWgGWWTTii.", "IIIiTTWWWWTTiIIi", "IIiiIIIggIIIiiIi", "IIiiIIggggIIiiIi"]
def face(s, x, y, shut=False, glint=0):
    r = [v.replace("WA", "SS") if shut and i == 8 else v.replace("WA", "KK") if shut and i == 9 else v.replace("KK", "SS") if shut else v for i, v in enumerate(FACE)]
    px(s.im, r, x, y, {"N": NAVY, "L": (84, 94, 146), "S": SKIN, "s": dim(SKIN, .3), "K": (30, 18, 28), "W": W, "A": mix(AMBER, W, glint), "m": (104, 48, 48), "G": LEAF, "g": VINE, "T": TEAL, "t": dim(TEAL), "I": IRON, "i": dim(IRON)})


# ---------------------------------------------------------------- Extra: still
def riposte(f):                                          # three thrusts that look like one: the real rapier in the middle, two needles of light above and below, a star where each ends
    s = scene("Extra", mid=(20, 12)); a = 3 * pi / 4; tips = []
    def one(dx, dy, ln, ghost):
        q = Scene("Extra", RIM); q.im = Image.new("RGBA", (32, 32)); x, y = 8 + dx, 24 + dy
        if ghost: p = Pen(); d = (.707, -.707); n = (.707, .707); at = lambda v, u=0: (x + d[0] * v + n[0] * u, y + d[1] * v + n[1] * u); p.poly([at(-3), at(4, -2.2), at(ln), at(4, 2.2)], (96, 196, 170)); p.poly([at(0), at(5, -1), at(ln - 1), at(5, 1)], (226, 255, 244)); [p.line([at(v, -2.8), at(v + 2, 2.8)], VINE, 1.2) for v in (4, 9)]; q.put(p)
        else: p = Pen(); p.limb([(x - 9, y + 9), (x - 3.4, y + 3.4)], IRON, 5); q.put(p); rapier(q, x, y, a, ln, 1.2); p = Pen(); p.oval(x - 2.6, y + 2.6, 2.4, dim(IRON, .2)); p.oval(x - 3, y + 2, 1.4, lit(IRON, .5)); q.put(p)
        s.paste(q.im); p = Pen(); burst(p, x + .707 * ln, y - .707 * ln, 4.4 if ghost else 5.6, (255, 226, 140), 4); s.put(p)
    one(-1.4, -9.6, 14, 1); one(9.6, 1.4, 14, 1); one(0, 0, 22.4, 0)
    return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def iron_garden(f):                                      # they raise the bare arm: a vine of green iron winds up round it and opens its leaves over the fist (0-7), it stands, and winds back
    s = scene("Unique", f, mid=(12, 13)); g = .4 + .6 * ease(span(f, 0, 5.6)) * (1 - ease(span(f, 10.6, 15.6))); up = round(ease(span(f, 0, 3)) * (1 - ease(span(f, 12, 15))) * 5)
    face(s, 3, 6, f in (13, 14), .8 if f in (6, 7) else 0); X = 24; y0 = 15 - up; n = 40; at = lambda v: (X + 4 * sin(v * tau * 2.3), 33 - (24 + up) * v); lim = int(n * g * .8)
    def coil(front):
        p = Pen(); run = []
        for i in range(lim + 1):
            if (cos(i / n * tau * 2.3) > 0) == front and i < lim: run.append(at(i / n))
            else: len(run) > 1 and vine(p, run, 2.5, VINE if front else dim(VINE, .4)); run = []
        s.put(p)
    coil(False); p = Pen(); p.poly([(X - 2.4, y0 + 6), (X + 2.4, y0 + 6), (X + 4, 33), (X - 4, 33)], TEAL); p.poly([(X + .6, y0 + 6), (X + 2.4, y0 + 6), (X + 4, 33), (X + 1, 33)], dim(TEAL)); p.rect(X - 3, y0 + 5, X + 3, y0 + 7, IRON); s.put(p)
    px(s.im, ["..S.S...", "S.S.S.S.", "S.S.S.S.", "SSSSSSs.", ".SSLSSss", ".SSSSss.", "..SSss.."] if 3 <= f <= 12 else [".S.S.S..", ".S.S.SS.", ".SSSSSS.", "SSSLSSs.", ".SSSSss.", "..SSss.."], X - 4, y0 - (2 if 3 <= f <= 12 else 1), {"S": SKIN, "s": dim(SKIN, .35), "L": lit(SKIN, .3)}); coil(True)
    p = Pen()
    for v, a in ((.2, -2.2), (.38, 2.1), (.56, -2.3), (.7, 2.3)):
        z = max(0, min(1, (g * .8 - v) * 6)); q = at(v)
        if z > .1: leaf(p, q[0] + sin(a) * 1.4, q[1], a, 4.8 * z, (120, 190, 156))
    s.put(p)
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def basket_guard(f):                                     # the rapier stands upright; iron vines weave a basket round it knot by knot (0-5), it turns and shines (6-10), springs open (11-13)
    s = scene("Unique", f, mid=(16, 16)); g = (.3, .45, .6, .75, .9, 1, 1, 1, 1, 1, 1, 1, .8, .5, .3, .25)[f]; o = (0,) * 11 + (.25, .5, .3, .1, 0); o = o[f]; tw = f * tau / 6 / 16 * 2
    prof = lambda v: 11 * sin(pi * (.16 + .74 * v)) ** .7 * (1 + o * v * 1.2); H = lambda v: 27 - 22.4 * v
    if g > .85: p = Pen(); p.oval(16, 16.4, 9.8, (44, 92, 98), 10.6); p.oval(16, 16.4, 6.6, (78, 146, 140), 7.6); s.put(p, False)
    rapier(s, 16, 22.4, pi, 18, 1); q = Pen()             # six iron ribs like a birdcage, only the front three are drawn, and one green vine that winds up round them
    for i in range(6):
        a = (tau * i / 6 + tw) % tau
        if cos(a) > .12: p = Pen(); vine(p, [(16 + prof(v) * sin(a), H(v)) for v in [g * k / 14 for k in range(15)]], 2, IRON); s.put(p)
    for lap in (0, 1):
        run = [(16 + prof(v) * cos(u), H(v) + 1.5 * sin(u)) for u, v in [(pi * k / 12, .2 + .36 * lap + .16 * k / 12) for k in range(13)] if v <= g]
        if len(run) > 2: p = Pen(); vine(p, run, 2.2, (92, 176, 122)); s.put(p)
    p = Pen()
    for v, u in ((.3, 1), (.62, -1), (.93, 1)):
        if v < g + .05: leaf(p, 16 + prof(v) * u * .8, H(v), 1.9 * u, 5, LEAF)
    s.put(p); ring_ = Pen(); vine(ring_, [(9.6, 28), (16, 29), (22.4, 28)], 2.4, IRON); s.put(ring_)
    return finish(s)


def trellis_step(f):                                     # an iron trellis shoots up (0-1), they lunge in with the rapier (2-4), one cut (5), it falls apart along the cut in diamonds (6-10), the next panel rises
    s = scene("Unique", f, (120, 82, 92), (30, 22, 44)); up = {10: 24, 11: 19, 12: 13, 13: 7, 14: 2, 15: 0}.get(f, 0); lay = Pen()
    for i in range(-3, 5): x = 4 + i * 9.6; lay.line([(x, 3), (x + 27, 30)], dim(IRON, .25), 2.1); lay.line([(x + 27, 3), (x, 30)], IRON, 2.1); lay.line([(x + 26.6, 2.6), (x - .4, 29.6)], lit(IRON, .7), .7)
    lay.rect(3, 3, 32, 5.6, IRON); lay.rect(3, 3, 32, 4, SILVER); im = shrink(lay.im); im = tint(im, (44, 34, 62), .5) if 3 <= f <= 9 else im     # the panel steps back so the duelist reads
    fall = f - 4 if 5 <= f <= 9 else 0
    x = {1: -4, 2: 2, 3: 7, 4: 9, 5: 11, 6: 12, 7: 14, 8: 18, 9: 25, 10: 34}.get(f)
    if fall <= 0: s.paste(im, 0, up)
    else: A, B = halves(im, 25, 7); s.paste(A, -fall * .9, -1.8 * fall - (0 if fall < 2 else (fall - 1) ** 2)); s.paste(B, fall * .4, 2.2 * fall + 1.1 * fall * fall)
    if f in (4, 5): p = Pen(); cut(p, 16, 16, 2.1, 36, 5 if f == 4 else 3.4, (190, 255, 232), 0); s.put(p)
    if 6 <= f <= 10:
        r = random.Random(6); u = (f - 5) / 6
        for i in range(5): X, Y, z = r.uniform(5, 28), r.uniform(5, 20), 2.5 * (1 - .4 * u); Y += 22 * u * u * r.uniform(.7, 1.2); p = Pen(); p.poly([(X, Y - z * 1.3), (X + z, Y), (X, Y + z * 1.3), (X - z, Y)], SILVER); p.poly([(X, Y + z * 1.3), (X + z, Y), (X, Y - z * 1.3)], dim(IRON, .2)); s.put(p)
    if x is not None: body, h = figure(DUEL, x, 28, s.t, arms=(-1.2, (1.4, 1.7)), legs=(-.9, .9) if f >= 4 else (-.4, .5), lean=1, front=(1,)); s.paste(body); rapier(s, h[1][0] + 1.6, h[1][1], 1.75, 12, .7, False)
    return finish(s)


def garden_shears(f):                                    # two leaves of iron on one rivet open slowly round the foe (0-6), snap shut (7), one cut line crosses (8-9), they open again
    s = scene("Unique", f, mid=(16, 12)); a = (.42, .5, .58, .66, .74, .8, .84, .08, .02, .02, .06, .14, .22, .29, .35, .39)[f]; C = (16, 24.6); L = 21.4
    if f < 7 or f > 10: s.paste(foe(16, 23.4 - (f == 6) + (max(0, 14 - f) * 6 if f > 10 else 0)))
    if 7 <= f <= 9:
        A, B = halves(foe(16, 23.4), 16, 10); k = f - 6; s.paste(A, k * 2.4, -k * 1.6); s.paste(B, -k * 1.4, k * 2)
    for sx in (-1, 1):
        t = pi + sx * a * -1; dx, dy = sin(t), cos(t); at = lambda v, u=0: (C[0] + dx * v * L + dy * u * -sx, C[1] + dy * v * L + dx * u * sx); p = Pen()
        out = [at(0, 1.6), at(.18, 4.4), at(.45, 5.8), at(.75, 4), at(1, 0)]; p.poly(out + [at(.5, .2), at(0, -1.4)], IRON if sx < 0 else dim(IRON, .18)); p.poly([at(1, 0), at(.75, 4), at(.45, 5.8), at(.18, 4.4), at(0, 1.6), at(.45, 3), at(.8, 1.8)], VINE if sx < 0 else dim(VINE, .25)); p.poly([at(1, 0), at(.5, .2), at(0, -1.4), at(.4, 1.4)], W); [p.line([at(v, .9), at(v + .12, 3.6 - 1.4 * v)], dim(IRON, .5), .7) for v in (.2, .4, .6)]; s.put(p)
    p = Pen(); [p.oval(C[0] + sin(tau * i / 5) * 2.6, C[1] - cos(tau * i / 5) * 2.6, 1.9, LEAF) for i in range(5)]; p.oval(*C, 1.8, (206, 150, 60)); p.oval(C[0] - .4, C[1] - .4, .9, GOLD); s.put(p)
    if f in (7, 8): p = Pen(); cut(p, 16, 12, 1.36, 30, 4.6 if f == 7 else 3, RIM, 0); s.put(p)
    return finish(s)


def creeping_runner(f):                                  # a ridge runs under the earth towards the foe (0-4), a twisted iron spike shoots up and throws it (5-8), stands with open leaves, sinks back
    s = scene("Unique", f, (112, 72, 88), (26, 18, 40), (18, 10)); G = 24; h = (0, 0, 0, 0, 0, 10, 21, 21.4, 21, 21, 20.6, 20, 17, 11, 5, 0)[f]; X = 12
    fx, fy, ro = (X, G, 0) if f <= 4 else ((X + 3, 18, 12), (X + 9, 17, 34), (X + 11.4, 17, 60), (X + 14, 20, 90), (X + 19, 24, 130))[f - 5] if f <= 9 else (X + max(0, 15 - f) * 5.4, G, 0)
    if f <= 9 or f >= 12: s.paste(foe(fx, fy + 1, rot=-ro, hurt=.7 if f == 5 else 0, arms=(1.2, 1.4) if f < 5 or f > 9 else (2.6, 2.7)))
    if h:
        for k in (0, 1):
            p = Pen(); q = [(X + (1 - v) * 2.7 * sin(v * 9 + pi * k), G + 3 - (h + 3) * v) for v in [i / 24 for i in range(25)]]; vine(p, q, 3 if k else 2.6, IRON if k else VINE); s.put(p)
        p = Pen(); p.poly([(X - 1.8, G - h + 4), (X, G - h - 3), (X + 1.8, G - h + 4)], SILVER); p.poly([(X, G - h + 4), (X, G - h - 3), (X + 1.8, G - h + 4)], dim(IRON, .15)); z = ease(span(f, 4.6, 6.4)) * (1 - ease(span(f, 12, 14)))
        if z > .1: [leaf(p, X + sx * 1.6, G - h * v, sx * b, l * z, LEAF) for sx, v, b, l in ((-1, .3, 2.1, 7.4), (1, .44, 2.1, 7), (-1, .62, 2.3, 6), (1, .74, 2.4, 5))]
        s.put(p)
    p = Pen(); hx = -6 + 4.5 * f if f <= 4 else X; pts = [(3, G)]
    for x in range(3, 31): pts.append((x, G + .6 - (5 * max(0, 1 - abs(x - hx) / 5) if f <= 4 else 2.6 * max(0, 1 - abs(abs(x - X) - 3) / 3)) - (1.6 if f <= 4 and x < hx - 3 else 0) - (1.2 if 5 <= f < 13 and x < X - 4 else 0)))
    p.poly(pts + [(32, 32), (0, 32)], (112, 74, 58)); p.poly([(x, y + 2.4) for x, y in pts] + [(32, 32), (0, 32)], (76, 48, 50)); s.put(p); tip = hx if f <= 4 else X; p = Pen(); vine(p, [(x, G + 5.4 + .8 * sin(x * .8 - f)) for x in range(0, max(2, int(tip) + 1))] + ([(X, G + 3)] if f > 4 else []), 2, VINE); s.put(p)
    if f in (4, 5, 6): p = Pen(); chunks(p, 3, 6, X, G - 1, (f - 3) / 5, (150, 100, 70), 1.5, 9, 9); s.put(p)
    return finish(s)


def wreath_of_blades(f):                                 # a laurel of steel leaves spins out from a small ring (0-5), stops wide, its leaves flash one after another (6-9), and it comes back
    s = scene("Unique", f); g = ease(span(f, -.6, 5.2)) * (1 - ease(span(f, 9.4, 15.4))); R = 4.6 + 5 * g; ro = 2.6 * g + (0 if f < 6 else .06 * min(4, f - 6)); n = 8
    if .2 < g < .95:                                     # cut lines trail behind it
        p = Pen(); [slash(p, 16, 16, R + 3.4, b - ro, b + 1.3 - ro, 2.6, RIM) for b in (0, tau / 3, 2 * tau / 3)]; s.put(p)
    p = Pen(); vine(p, [(16 + sin(tau * i / 32) * R, 16 - cos(tau * i / 32) * R) for i in range(33)], 1.8, VINE); s.put(p)
    for ins in (1, 0):
        for i in range(n):
            a = tau * (i + .5 * ins) / n + ro; X, Y = 16 + sin(a) * R, 16 - cos(a) * R; fl = 6 <= f <= 9 and (f - 6) * 2 <= i < (f - 6) * 2 + 2; p = Pen(); dirn = pi - a - (.95 if not ins else 2.3); leaf(p, X, Y, dirn, (8.6 if not ins else 6) * (.6 + .4 * g), W if fl else (VINE if ins else IRON), .5); s.put(p)
    p = Pen(); k = (3.4, 2.6, 3.8, 3)[f % 4] * (1 if g > .5 else .7); burst(p, 16, 16, k, RIM, 4); s.put(p)
    return finish(s)


def iron_bloom(f):                                       # the thrust draws a bud (0-1), a rose of iron opens petal on petal with red-hot edges (2-6), cools to steel (7-10), bursts (11-12), one leaf floats down
    s = scene("Unique", f, (104, 54, 72), (24, 14, 32), (18, 14)); o = (.3, .4, .52, .7, .76, .92, 1, 1.02, 1.03, 1.03, 1.06, 0, 0, 0, .1, .2)[f]; heat = (1, 1, 1, 1, 1, 1, .9, .55, .2, 0, .1, 0, 0, 0, 1, 1)[f]; C = (17.4, 13.6)
    lay = rapier(s, 7, 28 - (f in (14, 15)), 2.52, 14, 1)
    if 0 < o < .6:
        z = .7 + o; p = Pen(); [leaf(p, C[0] - 1.6, C[1] + 2, a, 8 * z * k, c, .62) for a, k, c in ((2.0, .8, VINE), (3.1, .8, VINE), (2.56, 1.1, HOT))]; p.oval(C[0] - 1.6, C[1] + 2, 1.8, VINE); s.put(p)
    elif o:
        for j, (n, r, w) in enumerate(((6, 11.4, 6.4), (5, 8.4, 5.4), (4, 5.6, 4.4), (3, 3, 3.4))):       # outer ring first
            k = max(.3, min(1, o * 1.9 - (3 - j) * .28)); rr, ww = r * k * (.45 + .55 * o), w * (.5 + .5 * o) * (.6 + .4 * k)
            for i in range(n):
                a = tau * i / n + j * .52 + .2; X, Y = C[0] + sin(a) * rr * .56, C[1] - cos(a) * rr * .56; t = lambda v, u: (X + sin(a) * v + cos(a) * u, Y - cos(a) * v + sin(a) * u); shade = .5 - .5 * (sin(a) * .5 - cos(a) * -.8); base = mix(dim(IRON, .5), IRON, .25 + .16 * j + .4 * max(0, cos(a - 5.6)))
                edge = mix(lit(IRON, .75), mix(HOT, (255, 214, 120), .5 * (j > 1)), heat); p = Pen(); q = lambda m: [t(-ww * .5 * m, -ww * .4 * m), t(ww * .2 * m, -ww * .62 * m), t(ww * .56 * m, -ww * .3 * m), t(ww * .7 * m, 0), t(ww * .56 * m, ww * .3 * m), t(ww * .2 * m, ww * .62 * m), t(-ww * .5 * m, ww * .4 * m)]; p.poly(q(1), edge); p.poly([(x - sin(a) * .95, y + cos(a) * .95) for x, y in q(.86)], base); s.put(p)
        p = Pen(); p.oval(*C, 1.7, mix(lit(IRON, .4), (255, 220, 130), heat)); s.put(p)
    if f in (11, 12, 13):
        u = (f - 10) / 3.4; p = Pen(); burst(p, *C, (13, 8, 4)[f - 11], RIM, 10, .1 * f); s.put(p)
        for i in range(9): a = tau * i / 9 + .3; r = 6 + 11 * u; z = 6 * (1 - .4 * u); p = Pen(); leaf(p, C[0] + sin(a) * r, C[1] - cos(a) * r + 4 * u * u, pi - a + u, z, SILVER if i % 2 else LEAF, .7); s.put(p)
    if 12 <= f or f < 2: u = ((f - 12) % 16) / 6; p = Pen(); leaf(p, 24 + 2.6 * sin(u * 7), 6 + 20 * u, 1.2 + sin(u * 7), 5.6, LEAF); s.put(p)
    return finish(s)


ICONS = [("ironvine_riposte", "Thorn Riposte", "Extra", "Three thrusts that look like one, a star where each ends.", riposte),
         ("ironvine_the_iron_garden", "The Iron Garden", "Unique", "A vine of green iron winds up their raised arm. Wakes five passives and holds six attacks.", iron_garden),
         ("ironvine_basket_guard", "Basket Guard", "Unique", "Attack. Iron vines weave a basket round the upright rapier.", basket_guard),
         ("ironvine_trellis_step", "Trellis Step", "Unique", "Attack. They lunge through an iron trellis and it falls apart in diamonds.", trellis_step),
         ("ironvine_garden_shears", "Garden Shears", "Unique", "Attack. Two leaves of iron open round the foe and snap shut.", garden_shears),
         ("ironvine_creeping_runner", "Creeping Runner", "Unique", "Attack. A runner creeps under the earth and shoots up as a twisted spike.", creeping_runner),
         ("ironvine_wreath_of_blades", "Wreath of Blades", "Unique", "Attack. A laurel of steel leaves spins out wide and comes back.", wreath_of_blades),
         ("ironvine_iron_bloom", "Iron Bloom", "Unique", "Attack, the big one. A rose of iron opens at the point with red-hot edges and bursts.", iron_bloom)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Ironvine Duelist icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
