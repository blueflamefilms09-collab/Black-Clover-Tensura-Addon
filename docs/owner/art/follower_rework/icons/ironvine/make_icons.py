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
def iron_garden(f):                                      # they raise the bare arm: bands of green iron vine wind up round it (0-6) and open three leaves, it stands, and winds back
    s = scene("Unique", f, mid=(12, 13)); g = ease(span(f, -1, 5.6)) * (1 - ease(span(f, 10.6, 15.6))); up = round(ease(span(f, 0, 3)) * (1 - ease(span(f, 12, 15))) * 5); grn = (104, 184, 140)
    face(s, 2, 6, f in (13, 14), .8 if f in (6, 7) else 0); top = 9 - up; rows = ["..S.S.S.", "S.S.S.S.", "S.SSSSS.", "SSSLLSSs", ".SSLLSSs", "..SSSSs."] if 3 <= f <= 12 else ["........", "..S.S.S.", "S.SSSSS.", "SSSLLSSs", ".SSLLSSs", "..SSSSs."]
    for y in range(top + 6, 32): h = 32 - y; w = [((h + x // 2) % 6) for x in range(5)]; rows.append(".." + "".join(("k", "G", "l")[b] if b < 3 and 2 < h < 4 + 17 * g else "s" if x > 2 else "S" for x, b in enumerate(w)) + ".")
    px(s.im, rows, 20, top, {"S": lit(SKIN, .12), "s": dim(SKIN, .3), "L": lit(SKIN, .4), "l": LEAF, "G": grn, "k": (30, 44, 48)})
    for y, r in ((24, 1), (18, 0)):
        if 32 - y < 2 + 17 * g: px(s.im, ["..LL", ".LLG", "GGG.", "g..."] if r else ["LL..", "GLL.", ".GGG", "...g"], 27 if r else 18, y, {"L": LEAF, "G": grn, "g": dim(VINE, .3)})
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def basket_guard(f):                                     # bars of iron grow up round a golden heart and close over it (0-5), a blow glances off (7-8), the heart beats on, the basket opens again (12-15)
    s = scene("Unique", f, mid=(16, 16)); g = (.25, .4, .58, .76, .92, 1, 1, 1, 1, 1, 1, 1, .85, .6, .4, .25)[f]; o = (0,) * 12 + (.12, .24, .2, .06); hit = -1 if f == 7 else 0; X = 16 + hit
    bar = lambda r: [(X + r * (1 + o[f] * v) * sin(pi * (.24 + .76 * v)) ** .55 if v < .999 else X, 24 - 17.4 * v) for v in [g * k / 16 for k in range(17)]]
    for r in (-6, 6): p = Pen(); p.line(bar(r), dim(IRON, .3), 1.6); s.put(p)
    big = f in (2, 6, 7, 10, 14); heart = ["..HH...HH..", ".HWWG.HGGG.", "HWWGGHGGGGG", "HWGGGGGGGGD", "HGGGGGGGGGD", ".GGGGGGGGD.", "..GGGGGGD..", "...GGGGD...", "....GGD....", ".....D....."] if big else ["..HH.HH..", ".HWGHGGG.", "HWGGGGGGD", "HGGGGGGGD", ".GGGGGGD.", "..GGGGD..", "...GGD...", "....D...."]
    px(s.im, heart, X - (5 if big else 4), 11 if big else 12, {"H": lit(GOLD, .5), "W": W, "G": GOLD, "D": (206, 124, 40)})
    for r in (-10.6, 10.6): p = Pen(); vine(p, bar(r), 2.6, IRON); s.put(p)
    p = Pen(); p.poly([(X - 9.6, 22), (X + 9.6, 22), (X + 7.4, 28), (X - 7.4, 28)], dim(VINE)); [p.poly([(X - 9.6 + i * 4.8, 22), (X - 7 + i * 4.8, 22), (X - 5.4 + i * 4.2, 28), (X - 8 + i * 4.2, 28)], (104, 184, 140)) for i in range(4)]; s.put(p)
    p = Pen(); vine(p, [(X - 10.4, 22.4), (X + 10.4, 22.4)], 2.4, SILVER); s.put(p)  # the woven foot of the basket
    if g == 1: p = Pen(); leaf(p, X - .6, 7.6, pi + 1.1, 7, (104, 184, 140), .5); leaf(p, X + .6, 7.6, pi - 1.1, 7, (104, 184, 140), .5); s.put(p); p = Pen(); p.oval(X, 7, 1.7, SILVER); s.put(p)
    if f in (7, 8): p = Pen(); burst(p, 25.6, 13, 5.4 if f == 7 else 3.4, RIM, 6, .3); s.put(p)
    return finish(s)


def trellis_step(f):                                     # a garden trellis stands in the way (0-1), they dash through (2-4), one cut (5), it slides apart along the cut (6-9), the next one rises
    s = scene("Unique", f, (120, 82, 92), (30, 22, 44)); up = {10: 21, 11: 16, 12: 11, 13: 6, 14: 2}.get(f, 0); green = (92, 172, 130); p = Pen()
    for x in range(-19, 32, 8): p.line([(x, 4), (x + 24, 28)], dim(green, .4), 2)
    for x in range(-11, 48, 8): p.line([(x, 4), (x - 24, 28)], green, 2); p.line([(x - .4, 3.6), (x - 24.4, 27.6)], lit(green, .5), .7)
    hold = p.im; m = Pen(); m.rect(5, 5, 27, 29, W); hold.putalpha(ImageChops.multiply(hold.split()[3], m.im.split()[3])); lay = shrink(hold); p = Pen()
    for q, c in (([(5.6, 30), (5.6, 5.6)], SILVER), ([(26.4, 30), (26.4, 5.6)], dim(IRON, .2)), ([(5.6, 5.6), (26.4, 5.6)], SILVER)): p.line(q, dim(IRON, .35), 3); p.line(q, c, 2)
    lay.alpha_composite(shrink(p.im)); gap = (0, .9, 1.8, 3, 4.6)[f - 5] if 5 <= f <= 9 else 0
    if f < 5 or f > 9: s.paste(lay, 0, up)
    else:
        A, B = halves(lay, 25, 6); s.paste(A, -1.5 * gap, -1.2 * gap); s.paste(B, 1.5 * gap, 1.2 * gap + .3 * gap * gap * (f > 7))
        if f < 9: p = Pen(); cut(p, 16, 15.6, 2.12, 38, (6, 3.8, 2.6, 1.4)[f - 5], (150, 255, 214), 0); s.put(p)
    if 2 <= f <= 4: x = (1, 12, 25)[f - 2]; body, h = figure(DUEL, x, 28, s.t, arms=(-1.2, (1.4, 1.7)), legs=(-.9, .9), lean=1, front=(1,)); s.paste(body); rapier(s, h[1][0] + 1.6, h[1][1], 1.75, 12, .7, False)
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


def creeping_runner(f):                                  # a ridge runs under the earth towards the foe (0-4), one great twisted spike of iron breaks out and throws it (5-7), stands with a vine round its foot, sinks back
    s = scene("Unique", f, (112, 72, 88), (26, 18, 40), (16, 12)); G = 25; h = (0, 0, 0, 0, 0, 12, 21, 21.6, 21, 21, 21, 21, 17, 11, 5, 0)[f]; X = 15
    if f <= 5 or f >= 13: s.paste(foe(X + (0 if f < 5 else 7 if f == 5 else (15 - f) * 7), G + 1 - 8 * (f == 5), rot=-26 if f == 5 else 0, hurt=.6 if f == 5 else 0))
    if h:                                                # the spike: a bent horn, lit left side, dark right side, grooves that twist round it
        w = lambda v: 6 * (1 - v) ** .75 + .1; cx = lambda v: X - 2 + 7 * v ** 2.2; y = lambda v: G + 3 - (h + 3) * v; V = [i / 24 for i in range(25)]; p = Pen()
        p.poly([(cx(v) - w(v), y(v)) for v in V] + [(cx(v) + w(v), y(v)) for v in V[::-1]], IRON); p.poly([(cx(v) + w(v) * .25, y(v)) for v in V] + [(cx(v) + w(v), y(v)) for v in V[::-1]], dim(IRON, .4)); p.poly([(cx(v) - w(v), y(v)) for v in V] + [(cx(v) - w(v) * .4, y(v)) for v in V[::-1]], W)
        [p.line([(cx(v) - w(v), y(v) + .6), (cx(v + .1) + w(v + .1), y(v + .1))], (58, 62, 92), 1.1) for v in (.42, .6, .76)]; s.put(p); p = Pen(); vine(p, [(cx(.2) - w(.2) - .8, y(.2) + 1), (cx(.32) + w(.32) + .8, y(.32))], 2.4, (92, 176, 122)); s.put(p)
        z = ease(span(f, 4.6, 6)) * (1 - ease(span(f, 12, 14)))
        if z > .1: p = Pen(); leaf(p, cx(.32) + w(.32), y(.32), 2.2, 7 * z, (120, 200, 150), .6); s.put(p)
    p = Pen(); hx = -4 + 5 * f if f <= 4 else X - 1; pts = [(3, G)]
    for x in range(3, 31): pts.append((x, G + 1 - (5 * max(0, 1 - abs(x - hx) / 5) if f <= 4 else 3.4 * max(0, 1 - abs(abs(x - X + 1) - 7) / 3.4) * (h > 0))))
    p.poly(pts + [(32, 32), (0, 32)], (150, 98, 70)); p.poly([(x, y_ + 2) for x, y_ in pts] + [(32, 32), (0, 32)], (92, 56, 52)); s.put(p)
    if f in (5, 6): p = Pen(); [p.box(X + u * (f - 3.6) * 2.2, G - 5 - 2.4 * (f - 4) + abs(u) * .8, 2.4, 2.4, (150, 98, 70), 1) for u in (-4, 3)]; s.put(p)
    return finish(s)


def wreath_of_blades(f):                                 # seven leaves of steel spin out from a small ring of vine (0-5), stop wide and flash one after another (6-9), and come back
    s = scene("Unique", f, (84, 54, 82)); g = ease(span(f, -.6, 5.2)) * (1 - ease(span(f, 9.4, 15.4))); R = 2.6 + 1.6 * g; ro = 2.6 * g + (0 if f < 6 else .06 * min(4, f - 6)); n = 7
    for i in range(n):                                   # every leaf leans the same way: lit half, dark half
        a = tau * i / n + ro; ln = 5.4 + 4.4 * g; at = lambda r, t: (16 + sin(a + t) * r, 16 - cos(a + t) * r); fl = 6 <= f <= 9 and (f - 6) * 2 <= i < (f - 6) * 2 + 2; spine = [at(R, 0), at(R + ln * .5, .1), at(R + ln, .42)]
        p = Pen(); p.poly([at(R, 0), at(R + ln * .5, .48), at(R + ln, .42), at(R + ln * .5, .1)], W if fl else dim(IRON, .3)); p.poly([at(R, 0), at(R + ln * .3, -.42), at(R + ln * .62, -.14), at(R + ln, .42), at(R + ln * .5, .1)], W if fl else SILVER); s.put(p)
    p = Pen(); q = [(16 + sin(tau * i / 32) * R, 16 - cos(tau * i / 32) * R) for i in range(33)]; vine(p, q, 2.4, (104, 184, 140)); s.put(p)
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
         ("ironvine_basket_guard", "Basket Guard", "Unique", "Attack. Bars of iron close over a golden heart like a basket.", basket_guard),
         ("ironvine_trellis_step", "Trellis Step", "Unique", "Attack. They dash through a garden trellis and one cut parts it.", trellis_step),
         ("ironvine_garden_shears", "Garden Shears", "Unique", "Attack. Two leaves of iron open round the foe and snap shut.", garden_shears),
         ("ironvine_creeping_runner", "Creeping Runner", "Unique", "Attack. A runner creeps under the earth and breaks out as one great twisted spike.", creeping_runner),
         ("ironvine_wreath_of_blades", "Wreath of Blades", "Unique", "Attack. Seven leaves of steel spin out from a ring of vine and come back.", wreath_of_blades),
         ("ironvine_iron_bloom", "Iron Bloom", "Unique", "Attack, the big one. A rose of iron opens at the point with red-hot edges and bursts.", iron_bloom)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Ironvine Duelist icons (scripted pixel art, preview only)", steps=(2, 6, 9, 12))
