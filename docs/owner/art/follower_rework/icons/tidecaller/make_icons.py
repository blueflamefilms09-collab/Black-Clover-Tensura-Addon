"""Wavecaller Adept (tidecaller): three skill icons made with the shared kit. usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
SEA, DEEP, MID, LITE, FOAM = (58, 196, 214), (14, 66, 112), (28, 132, 178), (86, 210, 232), (238, 253, 255)
NAVY, CORAL, PEARL, ORB = (52, 72, 160), (255, 122, 88), (246, 232, 246), (70, 190, 255)
ADEPT = Look(skin=(246, 216, 196), hair=(150, 200, 238), eye=(20, 150, 220), top=NAVY, leg=(230, 236, 246), trim=GOLD, boot=(40, 40, 60), front="fringe", worn=("robe",))


def curve(q, n=6):                                        # smooth line through the points
    e = [q[0]] + list(q) + [q[-1]]; o = []
    for i in range(1, len(e) - 2):
        a, b, c, d = e[i - 1:i + 3]
        for j in range(n): u = j / n; o.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u * u + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u ** 3) for k in (0, 1)))
    return o + [tuple(q[-1])]


def staff(p, x, y, a):                                    # his gold trident: navy shaft, coral grip, a drop of sea held between the tines
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w)
    p.limb([at(-9), at(4)], (70, 96, 196), 1.5); p.line([at(-1.6), at(1.6)], CORAL, 1.9); p.oval(*at(-9), 1.1, GOLD)
    for w in (-1, 1): p.line(curve([at(3.6), at(4.6, 2.6 * w), at(7.4, 3.5 * w), at(11.4, 3 * w)]), GOLD if w < 0 else dim(GOLD, .3), 1.35)
    p.line([at(8), at(12.8)], lit(GOLD, .4), 1.4); p.oval(*at(3.6), 1.3, GOLD); p.ball(*at(7.2), 2.3, ORB)


def adept(x, y, t=0, wide=1, **k):                        # kit figure, then his own coral mantle, teal stole and big gold-brimmed hat
    im, h = figure(ADEPT, x, y, t, **k); hx, top = x + k.get("lean", 0), y - 20
    p = Pen(); p.rect(x - .9, y - 8.2, x + 1.6, y + .3, SEA); p.rect(x - .9, y - 8.2, x, y + .3, lit(SEA, .5)); im.alpha_composite(shrink(p.im, False)); p = Pen()
    for s in (-1, 1): c = CORAL if s < 0 else dim(CORAL, .22); p.poly([(hx + s * 1.2, y - 9.2), (hx + s * 6.4, y - 11.2), (hx + s * 5, y - 8.6), (hx + s * 5.4, y - 6.6), (hx + s * 3.4, y - 7.4), (hx + s * 2.2, y - 6.4)], c)
    m = shrink(p.im); face = im.crop((0, 0, 32, max(0, round(y - 9)))); im.alpha_composite(m); im.paste(face, (0, 0))
    p = Pen(); b = top + 3.2; p.poly(curve([(hx - 5.2, b), (hx - 4.4, b - 4.4), (hx - 3.6, b - 7), (hx - 6.6, b - 8.4), (hx - 2, b - 9), (hx + 2.4, b - 7), (hx + 4.4, b - 3.8), (hx + 5.2, b)]), NAVY)
    p.poly([(hx + 1, b), (hx + 1.2, b - 7.4), (hx + 2.4, b - 7), (hx + 4.4, b - 3.8), (hx + 5.2, b)], dim(NAVY)); p.line([(hx - 3.2, b - 5.6), (hx - 3.6, b - 2.6)], lit(NAVY, .4), 1)
    p.oval(hx, b, 8.4 * wide, dim(GOLD, .3), 1.7); p.oval(hx - .3, b - .4, 8 * wide, GOLD, 1.1); p.oval(hx - 2, b - .7, 4.6, lit(GOLD, .6), .5)
    p.line([(hx + 3.4, b - 1.4), (hx + 4.6, b - 4.4)], CORAL, 1.2); p.line([(hx + 4, b - 2.8), (hx + 6.4, b - 3.8)], CORAL, 1.1); p.oval(hx + 2.4, b - 1.8, 1.1, PEARL); im.alpha_composite(shrink(p.im)); return im, h


def ribbon(p, q, w, side=1, foam=1.4):                    # living water: dark belly, body, shine, foam teeth on one edge. w(u) = half width
    q = curve(q, 10); n = len(q) - 1; N = []
    for i in range(n + 1): a, b = q[max(0, i - 1)], q[min(n, i + 1)]; L = hypot(b[0] - a[0], b[1] - a[1]) or 1; N.append((-(b[1] - a[1]) / L * side, (b[0] - a[0]) / L * side))
    edge = lambda k: [(q[i][0] + N[i][0] * w(i / n) * k, q[i][1] + N[i][1] * w(i / n) * k) for i in range(n + 1)]
    for col, lo, hi in ((DEEP, -1, 1), (MID, -.45, 1), (LITE, .25, 1), (FOAM, .72, 1)): p.poly(edge(lo) + edge(hi)[::-1], col)
    if foam:
        for i in range(5, n, 7): x, y = edge(1)[i]; p.oval(x, y, foam * min(1, w(i / n) / 2), FOAM)


def splash(p, x, y, r, n=9, a=0, up=1):                   # crown of water with a foam heart
    for col, k in ((MID, 1), (LITE, .8), (FOAM, .6)): p.poly([(x + sin(a + i * pi / n) * r * k * (1 if i % 4 == 0 else .8 if i % 2 == 0 else .48), y - cos(a + i * pi / n) * up * r * k * (1 if i % 4 == 0 else .8 if i % 2 == 0 else .48)) for i in range(2 * n)], col)


SMALL = ["..nNN.....", ".nNNNN....", "...lNNNn..", "..lNNNNnC.", "..lNNNPCn.", "LGGGGGGGGg", ".ggggggggg", ".HWBSSWBh.", ".HWBSSWBh.", ".HSSMMSsh.", "cCCCTTCCCc", ".CNNTTNnC.", "..NNTTNn..", "..NNTTNn..", ".lNNTTNnn.", ".GGGGGGgg."]
def small(im, x, y, talk=False, eyes=None, shut=False):   # the whole adept, 10 wide and 16 high, feet at (x, y)
    c = {"N": NAVY, "n": dim(NAVY), "l": lit(NAVY, .35), "L": lit(GOLD, .6), "G": GOLD, "g": dim(GOLD, .3), "C": CORAL, "c": dim(CORAL, .2), "P": PEARL, "H": ADEPT.hair, "h": dim(ADEPT.hair, .3), "S": ADEPT.skin, "s": dim(ADEPT.skin, .2), "M": (120, 26, 44) if talk else ADEPT.skin, "T": SEA, "W": eyes or W, "B": W if eyes else ADEPT.eye}
    if shut: c["W"] = c["B"] = (60, 70, 120)
    px(im, SMALL, x - 5, y - 16, c)
def arm(p, x, y, hx, hy): p.limb([(x, y), (hx, hy)], NAVY, 2.2); p.oval(hx, hy, 1.4, GOLD); p.oval(hx + (.7 if hx > x else -.7), hy - .3, 1.2, ADEPT.skin)
IMP = ["k.......k", "Kk.....kK", ".RRRRRRr.", "RRRRRRRrr", "RYYRRYYrr", "RKYRRKYrr", "RRRRRRRrr", "RKYKYKRrr", ".RRRRRrr.", "..RRRrr..", "..RRRrr..", "..RR.rr..", "..kk.kk.."]
def imp(x, y, rot=0, hurt=0):                             # a small horned foe, 9 wide and 13 high, feet at (x, y), looks left
    im = Image.new("RGBA", (32, 32)); c = (222, 92, 74); q = Image.new("RGBA", (32, 32)); px(q, IMP, 11, 9, {"R": c, "r": dim(c), "Y": (255, 224, 100), "K": (50, 18, 34), "k": (240, 206, 170)})
    if hurt: q = tint(q, W, hurt)
    if rot: q = turn(q, rot, 15.5, 16)
    im.paste(q, (round(x - 15.5), round(y - 22))); return im


def wave_lash(f):                                         # still: the whip leaves his hand, rears up in one big S and cracks into the foe
    s = Scene("Extra", SEA, 0, floor=(44, 96, 130)); s.paste(imp(24.2, 28.4, -14))
    lay, h = adept(8.6, 34.5, .1, arms=(-.7, (1.7, 2.2)), talk=True)
    p = Pen(); ribbon(p, [h[1], (17.6, 22.4), (18.2, 16), (15.4, 10.6), (17, 6.2), (22, 5.4), (25.4, 8.4), (24.4, 13)], lambda u: .8 + 2.2 * sin(pi * min(1, u * .98)) ** .8, -1, 1.1); s.put(p)
    p = Pen(); splash(p, 23.6, 14.2, 4.6, 8, .2); s.put(p); p = Pen()
    for x, y, r in ((18.6, 11.8, .9), (27, 19.6, .8), (18.4, 26, 1)): p.oval(x, y, r, LITE)
    s.put(p, False); s.paste(lay); return s.done()


def pearl_ward(f):                                        # still: he stands in one great pearl; a ring of sea with solid pearls runs round it
    s = Scene("Extra", (214, 190, 236), 0, sky=(40, 120, 190)); cx, cy, R = 16, 14.6, 10.9
    p = Pen(); ring(p, cx, 20, 12.6, 4.6, MID, 2.6, "back"); s.put(p)
    p = Pen(); p.oval(cx, cy, R, (150, 122, 190)); p.oval(cx - .6, cy - .6, R - .9, (226, 178, 214)); p.oval(cx - 1.1, cy - 1.1, R - 2, (196, 200, 240)); p.oval(cx - 1.6, cy - 1.8, R - 3.4, (150, 190, 236)); s.put(p)
    p = Pen(); slash(p, cx, cy, R - .8, pi + .3, pi + 1.6, 2.6, W, False); p.oval(23, 19.6, 1, (255, 220, 236)); s.put(p, False)
    q = Image.new("RGBA", (32, 32)); p = Pen(); arm(p, 13, 17.5, 10, 20); arm(p, 19, 17.5, 22, 20); q.alpha_composite(shrink(p.im)); small(q, 16, 22.6, shut=True); s.paste(q)
    p = Pen(); ring(p, cx, 20, 12.6, 5, SEA, 2.8, "front"); s.put(p)
    for x, y, r in ((5.4, 20.6, 2.3), (11, 24.2, 2.6), (18.4, 24.8, 3), (25.6, 21.4, 2.5)): p = Pen(); p.ball(x, y, r, (234, 206, 230)); s.put(p)
    return s.done()


BASE = 26.4
FLAT = [(9, 31), (10, 27.4), (12, 26.8), (14, 26.4), (16, 26.4), (18, 26.6), (19, 27), (20, 27.4), (22, 27.8), (26, 31)]
SWELL = [(7, 31), (10, 25.4), (13, 21), (16.5, 18.6), (20, 19), (22.6, 21.6), (21.4, 22.6), (21, 24), (22.4, 26), (26, 31)]
TALL = [(9, 31), (11, 21), (13, 12.6), (16, 7), (20, 5.4), (23.6, 8.6), (20.8, 9.6), (19, 14), (19.6, 21), (24, 31)]
CURL = [(9, 31), (11.4, 20), (13.6, 10.4), (17.6, 5), (23.4, 4.8), (28, 11.4), (24, 10), (20, 13.4), (19.6, 20.4), (23, 31)]
CRASH = [(9, 31), (12.4, 23.6), (15.4, 17), (19.4, 12), (25, 12.4), (29.4, 23), (26, 20.6), (23, 21), (21.6, 24.6), (24, 31)]
KEYS = [(0, FLAT), (2, SWELL), (5, TALL), (7, CURL), (8.6, CRASH), (11, SWELL), (13.4, FLAT), (16, FLAT)]


def dominion(f):                                          # he lifts the trident, the sea climbs behind it, curls and falls on the foe; the tide goes back
    s = Scene("Unique", SEA, f, sky=(66, 70, 170)); t = s.t; hit = 8 <= f <= 11
    p = Pen(); moon(p, 9, 10.5, 7, (214, 224, 250), 0); s.im.alpha_composite(tint(shrink(p.im, False), (120, 130, 190), .4))
    i = max(j for j in range(len(KEYS) - 1) if KEYS[j][0] <= f); (a, A), (b, B) = KEYS[i], KEYS[i + 1]; u = ease((f - a) / (b - a)); q = [(x0 + (x1 - x0) * u, y0 + (y1 - y0) * u) for (x0, y0), (x1, y1) in zip(A, B)]
    big = span(BASE - q[3][1], 1, 15)
    if big > 0:
        p = Pen(); c = curve(q); p.poly(c, DEEP); mid = lambda k: curve([(q[j][0] + (q[9 - j][0] - q[j][0]) * k, q[j][1] + (q[9 - j][1] - q[j][1]) * k) for j in range(5)])
        p.poly(mid(0) + mid(.72)[::-1], MID); p.poly(mid(.12) + mid(.34)[::-1], LITE); p.poly(mid(.5) + mid(.6)[::-1], lit(MID, .3))
        crest = curve(q[2:6]); p.line(crest, FOAM, .9 + 1.3 * big)
        for j in range(5): v = crest[min(len(crest) - 1, 3 + j * 4)]; p.oval(v[0] + .5 * j * big, v[1] + (.4 + .5 * j) * big, .7 + 1.1 * big * (1 if (j + f) % 2 else .75), FOAM)
        s.put(p)
    wade = 1 - ease(span(f, 12.4, 16)); out = span(f, 8, 11.6)
    if f < 9: s.paste(imp(24 + (.6 if 5 <= f < 8 and f % 2 else 0), 27.4, hurt=.8 if f == 8 else 0))
    elif f < 12: s.paste(imp(24 + 6 * out, 27.4 - 9 * sin(pi * min(1, out)), rot=-120 * out))
    elif f > 12: s.paste(imp(24 + 12 * wade, 27.4))
    p = Pen(); L = lambda x, k, h: BASE + h + .7 * sin(tau * (x / 13 - t * k))                                # the sea he stands on
    for col, k, h in ((LITE, 1, 0), (MID, 1, 1), (DEEP, 1, 2.4)): p.poly([(x, L(x, k, h)) for x in range(2, 31)] + [(30, 30), (2, 30)], col)
    s.put(p)
    if hit:
        v = (f - 8) / 3; p = Pen(); splash(p, 24, 24.6 - v, (7, 10, 8.4, 5)[f - 8], 9, .15 * f, 1.1); s.put(p); p = Pen(); chunks(p, 5, 7, 23.6, 19, .15 + .6 * v, LITE, 1.2, 11, 13); s.put(p)
        s.e.ellipse((17 - v * 3, 17 - v * 3, 30, 29), fill=mix((40, 90, 110), (0, 0, 0), v))
    s.bake(); up, slam = ease(span(f, 0, 5)), ease(span(f, 6.4, 8)); back = ease(span(f, 11, 15.6)); up, slam = up * (1 - back), slam * (1 - back)
    bob = round(.6 * sin(tau * t) - .7 * up + .4 * slam); x, y = 9 + round(slam), 26.6 + bob; hx, hy = x + 5.4 + 1.2 * slam, y - 5 - 4.6 * up + 4 * slam; sa = pi - .02 - .1 * up - 1.0 * slam
    q = Image.new("RGBA", (32, 32)); p = Pen(); arm(p, x - 3, y - 5, x - 4.4 - .4 * slam, y - 1.6 - 2 * slam); q.alpha_composite(shrink(p.im)); small(q, x, y, talk=6 <= f < 11, eyes=(60, 230, 255) if 4 <= f < 11 else None)
    p = Pen(); staff(p, hx, hy, sa); q.alpha_composite(shrink(p.im)); p = Pen(); arm(p, x + 2.6, y - 5, hx, hy); q.alpha_composite(shrink(p.im)); s.paste(q)
    if 3 <= f < 8: ox, oy = hx + sin(sa) * 7.2, hy + cos(sa) * 7.2; s.e.ellipse((ox - 2, oy - 2, ox + 2, oy + 2), fill=(30, 60, 70))
    return s.done()


ICONS = [("wave_lash", "Wave Lash", "Extra", "He cracks a whip of living water into the foe: it is hurt, shoved, soaked and slowed.", wave_lash),
         ("pearl_ward", "Pearl Ward", "Extra", "A great pearl closes round him: extra absorption hearts, resistance and a little healing.", pearl_ward),
         ("tidecallers_dominion", "Tidecaller's Dominion", "Unique", "He lifts his trident, the sea climbs behind it and falls on the foe. Five passives and six sea spells in one skill.", dominion)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Wavecaller Adept icons (scripted pixel art, preview only)", steps=(1, 5, 8, 10))
