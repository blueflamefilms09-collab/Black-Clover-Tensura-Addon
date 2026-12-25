"""Wavecaller Adept (tidecaller): three skill icons made with the shared kit. usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
SEA, DEEP, MID, LITE, FOAM = (58, 196, 214), (14, 66, 112), (28, 132, 178), (86, 210, 232), (238, 253, 255)
NAVY, CORAL, PEARL, ORB = (52, 72, 160), (255, 122, 88), (246, 232, 246), (70, 190, 255)
SKIN, HAIR, EYE, BLUE = (246, 216, 196), (150, 200, 238), (20, 150, 220), (40, 92, 226)            # BLUE = the old icons' dark blue background


def curve(q, n=6):                                        # smooth line through the points
    e = [q[0]] + list(q) + [q[-1]]; o = []
    for i in range(1, len(e) - 2):
        a, b, c, d = e[i - 1:i + 3]
        for j in range(n): u = j / n; o.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u * u + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u ** 3) for k in (0, 1)))
    return o + [tuple(q[-1])]


def ribbon(p, q, w, side=1, foam=1.4):                    # living water: dark belly, body, shine, foam teeth on one edge. w(u) = half width
    q = curve(q, 10); n = len(q) - 1; N = []
    for i in range(n + 1): a, b = q[max(0, i - 1)], q[min(n, i + 1)]; L = hypot(b[0] - a[0], b[1] - a[1]) or 1; N.append((-(b[1] - a[1]) / L * side, (b[0] - a[0]) / L * side))
    edge = lambda k: [(q[i][0] + N[i][0] * w(i / n) * k, q[i][1] + N[i][1] * w(i / n) * k) for i in range(n + 1)]
    for col, lo, hi in ((DEEP, -1, 1), (MID, -.45, 1), (LITE, .25, 1), (FOAM, .72, 1)): p.poly(edge(lo) + edge(hi)[::-1], col)
    if foam:
        for i in range(5, n, 7): x, y = edge(1)[i]; p.oval(x, y, foam * min(1, w(i / n) / 2), FOAM)


def splash(p, x, y, r, n=9, a=0, up=1):                   # crown of water with a foam heart
    for col, k in ((MID, 1), (LITE, .8), (FOAM, .6)): p.poly([(x + sin(a + i * pi / n) * r * k * (1 if i % 4 == 0 else .8 if i % 2 == 0 else .48), y - cos(a + i * pi / n) * up * r * k * (1 if i % 4 == 0 else .8 if i % 2 == 0 else .48)) for i in range(2 * n)], col)


COL = {"N": NAVY, "n": dim(NAVY), "l": lit(NAVY, .35), "L": lit(GOLD, .6), "G": GOLD, "g": dim(GOLD, .3), "C": CORAL, "c": dim(CORAL, .25), "P": PEARL, "H": HAIR, "h": dim(HAIR, .3), "S": SKIN, "s": dim(SKIN, .2), "T": SEA, "t": lit(SEA, .5), "W": W, "B": EYE, "M": (120, 26, 44)}
# his hat: an upright pipe with a flat gold top, a wider crown with gold prongs, the wide gold brim, coral and a pearl on it
SMALL = ["...LGGg...", "...lNNn...", "...lNNn...", "...lNNn...", "..lNNNnnC.", "..GNGNGnPC", "LGGGGGGGGg", ".HWBSSWBh.", ".HWBSSWBh.", ".HSSMMSsh.", "cCCCtTCCCc", ".CNNtTNnC.", "..NNtTNn..", ".lNNtTNnn.", ".GGGGGGgg."]
BUST = ["...LGGGg....", "...lNNNn....", "...lNNNn....", "...lNNNn..C.", "..GNGNGnG.C.", "..GNGNGnGCC.", "..NNNNNnnPC.", "LGGGGGGGGGGg", ".gggggggggg.", ".HhhhhhhhhH.", ".HSWBSSSWBh.", ".HSWBSSSWBh.", ".HSSSSSSSsh.", ".HsSSMMSsh..", "cH.sSSSss.hc", "CCcCtTTCcCCc", "CCCCtTTCCCc.", ".CNNtTTNnCc.", ".lNNtTTNnn..", ".lNNtTTNnn..", ".GGGGGGGgg..", ".lNNtTTNnn..", ".lNNtTTNnn..", ".lNNtTTNnn.."]
def small(im, x, y, talk=False, eyes=None, calm=False):   # the whole adept, 10 wide and 15 high, feet at (x, y)
    c = dict(COL); rows = SMALL
    if not talk: c["M"] = SKIN
    if eyes: c["W"], c["B"] = eyes, W
    if calm: c["W"] = c["B"] = (60, 70, 120); rows = SMALL[:3] + SMALL[4:7] + [".HSSSSSSh."] + SMALL[8:11] + SMALL[12:]         # eyes shut, one row shorter in pipe and robe
    px(im, rows, x - 5, y - len(rows), c)
def arm(p, x, y, hx, hy): p.limb([(x, y), (hx, hy)], NAVY, 2.2); p.oval(hx, hy, 1.3, GOLD); p.oval(hx + (.7 if hx > x else -.7), hy - .4, 1.15, SKIN)
# the approved staff, straight up: three slim tines, a drop of sea at their foot, the coral star, one navy shaft down to the gold foot
STAFF = ["..L..", "..G..", "L.G.G", "G.G.G", "GoOog", ".gGg."] + ["..lN."] + ["..C..", ".CWC.", "..C.."] + ["..lN."] * 8 + ["..Gg.", "..Gg."]
def trident(im, x, y, orb=ORB): px(im, STAFF, x - 2, y, {**COL, "l": (112, 140, 236), "N": (62, 86, 190), "o": orb, "O": lit(orb, .75)})     # x = middle, y = tip


REEL = ["..k.....k", "..Kk...kK", "..RRRRRrr", "..RYYRYYr", ".RRYKRYKr", ".RRRRRRrr", ".RKYKYRr.", ".RRRRRrr.", "..RRRrr..", ".RRRRr...", ".RR.rr...", ".kk.kk..."]     # knocked back: the head leans away from the hit
IMP7 = ["k.....k", "Kk...kK", "RRRRRrr", "RYYRYYr", "RKYRKYr", "RRRRRrr", "RKYKYrr", ".RRRrr.", ".RRRrr.", ".kk.kk."]
def imp(x, y, rot=0, hurt=0, rows=IMP7):                   # a small horned foe, feet at (x, y), looks left
    im = Image.new("RGBA", (32, 32)); c = (222, 92, 74); q = Image.new("RGBA", (32, 32)); px(q, rows, 16 - len(rows[0]) // 2 - 1, 22 - len(rows), {"R": c, "r": dim(c), "Y": (255, 224, 100), "K": (50, 18, 34), "k": (240, 206, 170)})
    if hurt: q = tint(q, W, hurt)
    if rot: q = turn(q, rot, 15.5, 16)
    im.paste(q, (round(x - 15.5), round(y - 22))); return im


def wave_lash(f):                                         # still: the whip leaves his fist, rears up in one big curl and its tip cracks into the foe's face
    s = Scene("Extra", SEA, 0, floor=(44, 96, 160), sky=BLUE)
    s.e.ellipse((16, 5, 27, 18), fill=(4, 18, 24)); s.bake(); s.paste(imp(24.5, 29, rows=REEL))
    q = Image.new("RGBA", (32, 32)); px(q, BUST, 2, 5, COL); s.paste(q)
    p = Pen(); ribbon(p, [(16.4, 21.4), (17.2, 16), (16.6, 11), (18.2, 6.9), (22, 5.4), (26, 7.4), (26.2, 12.6), (22.8, 18.6)], lambda u: 1.35 * (1 - u) + .8 * u + .85 * sin(pi * u) ** .8, -1, 1); s.put(p); px(s.im, ["l.W.l", ".WWW.", "WWWWW", ".WWW.", "l.W.l"], 20, 17, {"W": W, "l": LITE}, False)      # the hit, right on its brow
    p = Pen(); p.limb([(9.6, 22), (13.6, 23.2)], NAVY, 3.2); s.put(p)
    q = Image.new("RGBA", (32, 32)); px(q, ["GSSS", "GSsS", "gsss"], 14, 21, COL); s.paste(q)      # gold cuff and fist, the water starts on top of it
    p = Pen(); p.oval(16.4, 27.2, 1.5, FOAM); p.oval(18.4, 27.8, 1.1, LITE); s.put(p, False); return s.done()     # the foam foot of the old wave, beside and under the fist


def pearl_ward(f):                                        # still: he stands inside one closed shining pearl; a thin ring of sea with six foam crests runs round it, three small pearls sit on the ring
    s = Scene("Extra", (214, 190, 236), 0, sky=BLUE); cx, cy, R = 16, 16, 9; at = lambda a, r: (cx + sin(a) * r, cy - cos(a) * r)
    p = Pen(); p.oval(cx, cy, 12.5, MID); p.oval(cx - .3, cy - .3, 12.2, SEA); p.cut(cx, cy, 11.2)
    for k in range(6): a = (k + .5) * tau / 6; p.poly([at(a - .17, 11.2), at(a - .04, 12.7), at(a + .13, 13.1), at(a + .1, 11)], FOAM)
    s.put(p, False)
    p = Pen(); p.oval(cx, cy, R, (250, 246, 254)); p.oval(cx + .2, cy + .2, R - 1.1, (208, 194, 232)); p.oval(cx - .8, cy - .8, R - 1.7, (232, 230, 248)); s.put(p)
    q = Image.new("RGBA", (32, 32)); small(q, 16, 23, calm=True); s.paste(tint(q, (236, 230, 250), .33))
    p = Pen(); slash(p, cx, cy, R - .1, pi + .2, pi + 1.65, 2.6, W, False); p.oval(cx - 4.6, cy - 4.8, 1.8, W); s.put(p, False)      # the shine lies over him
    for a in (2, 3, 4): x, y = at(a * tau / 6, 11.6); p = Pen(); p.ball(x, y, 1.75, (240, 222, 240)); s.put(p)
    return s.done()


BASE = 26
# the great wave stands behind him: five points up its back to the lip, five down the hollow side to its foot
FLAT = [(0, 31), (1, 27.4), (5, 27), (9, 27), (13, 27.2), (16, 28), (18, 28.4), (20, 28.8), (22, 29), (32, 31)]
SWELL = [(0, 31), (1, 18), (7, 13), (14, 11.4), (22, 14), (25, 17), (27, 20), (28.4, 23), (30, 26), (32, 31)]
TALL = [(0, 31), (0, 10), (7, 5.6), (17, 4.4), (25.4, 9), (24.4, 10.6), (22.6, 13), (22.6, 18), (24, 24), (32, 31)]
CURL = [(0, 31), (0, 6.4), (8, 3), (19, 2.8), (27, 14), (24.4, 10.6), (21.4, 8), (18.4, 11), (18.4, 20), (22, 31)]
CRASH = [(0, 31), (3, 14), (11, 7), (22, 8), (31, 25), (30.6, 26), (30, 27), (30, 28), (30, 29), (30, 31)]
SPENT = [(0, 31), (2, 20.4), (9, 18.4), (19, 17.4), (31, 23), (30.6, 26), (30, 27), (30, 28), (30, 29), (30, 31)]
LOW = [(0, 31), (1, 25.6), (10, 23.6), (21, 21.4), (31, 24), (30.6, 26), (30, 27), (30, 28), (30, 29), (30, 31)]
KEYS = [(0, FLAT), (1, FLAT), (3, SWELL), (5, TALL), (6.6, CURL), (8, CRASH), (9, SPENT), (11, LOW), (13, FLAT), (16, FLAT)]


def dominion(f):                                          # he lifts the trident, the sea climbs behind him and arches over, he plants the trident and it falls on the foe; the tide goes back
    s = Scene("Unique", SEA, f, sky=BLUE); t = s.t
    i = max(j for j in range(len(KEYS) - 1) if KEYS[j][0] <= f); (a, A), (b, B) = KEYS[i], KEYS[i + 1]; u = (f - a) / (b - a); q = [(x0 + (x1 - x0) * u, y0 + (y1 - y0) * u) for (x0, y0), (x1, y1) in zip(A, B)]
    big = span(BASE - q[3][1], 0, 15); wade = 1 - ease(span(f, 12, 15)); out = span(f, 8, 12); fx = 24.5
    def wave():
        if big <= 0: return
        if 5 <= f < 8:                                                                                       # the hollow under the lip: shaded, with the water drawn up through it
            p = Pen(); p.poly(curve(q[4:]) + [(32, 31), (32, q[4][1])], (16, 76, 124))
            for k in (.3, .62): p.line(curve([(q[j][0] + (30 - q[j][0]) * k, q[j][1] + 3 * k + (0, 0, 1)[j - 6]) for j in (6, 7, 8)]), LITE, .8)
            s.put(p, False)
        p = Pen(); body = curve(q); p.poly(body, LITE); skin = p.im.split()[3]                               # bands by depth under the crest: light, mid, dark, the same on both sides of him
        for col, d in ((MID, 3.4), (DEEP, 8)): v = Pen(); v.poly([(X - .5, Y + d) for X, Y in body], col); v.im.putalpha(ImageChops.darker(v.im.split()[3], skin)); p.im.alpha_composite(v.im)
        crest = curve(q[1:5]); p.line(crest, FOAM, .6 + .8 * big)
        for j, n in enumerate((6, 9, 12, 15, 18)): v = crest[min(len(crest) - 1, n)]; p.oval(v[0], v[1] + .4, (.4 + (.7 + .2 * j) * big) * (1 if (j + f // 2) % 2 else .8), FOAM)
        if 6 <= f < 8: [p.oval(q[4][0] + X, q[4][1] + Y, r, FOAM) for X, Y, r in ((-.6, .2, 1.4), (-2.6, -2, .8))]      # the lip hangs over the foe
        s.put(p)
    if f != 8: wave()
    if f < 8: s.paste(imp(fx, 28))
    elif 9 <= f < 12: s.paste(imp(fx + 4 * out, 27 - 12 * sin(pi * out), rot=-90 * out))
    elif f > 13: s.paste(imp(fx + 9 * wade, 28))
    if f == 8: wave()
    p = Pen(); L = lambda x, k, h: BASE + h + .9 * sin(tau * (x / 9 - t * k))                                 # the sea he stands on, foam on every crest like the old icon
    for col, k, h in ((FOAM, 1, -.6), (LITE, 1, .5), (MID, 1, 1.6), (DEEP, 1, 2.8)): p.poly([(x, L(x, k, h)) for x in range(2, 31)] + [(30, 30), (2, 30)], col)
    s.put(p, False)
    if 8 <= f <= 10: p = Pen(); splash(p, 24, 27, (8.5, 10.5, 6)[f - 8], 7, .1 * (f - 9), 1.15); s.put(p, f == 8)
    back = ease(span(f, 11, 15)); up, slam = ease(span(f, 0, 4)) * (1 - back), ease(span(f, 6, 8)) * (1 - back)
    x, y = 15, 27; rise = round(3 * up * (1 - slam) - slam); top = 7 - rise; hx, hy = 8.4, 21.4 - rise                          # the trident goes up and down, his fist stays on it
    q2 = Image.new("RGBA", (32, 32))
    if 8 <= f < 12: p = Pen(); arm(p, x + 2.8, y - 4, x + 5.2, y - 6.4); q2.alpha_composite(shrink(p.im))      # free hand flung out only while the foe is in the air
    small(q2, x, y, talk=6 <= f < 11, eyes=(60, 230, 255) if 4 <= f < 11 else None); trident(q2, 7, top, lit(ORB, .4) if 3 <= f < 9 else ORB)
    p = Pen(); p.limb([(x - 2.6, y - 4), (hx + 1.6, hy)], NAVY, 1.7); q2.alpha_composite(shrink(p.im)); px(q2, ["SSG", "ssg"], 7, round(hy - .5), COL); s.bake(); s.paste(q2)
    if 3 <= f < 9: s.e.point((7, top + 4), fill=(60, 80, 70))
    return s.done()


ICONS = [("wave_lash", "Wave Lash", "Extra", "He cracks a whip of living water into the foe: it is hurt, shoved, soaked and slowed.", wave_lash),
         ("pearl_ward", "Pearl Ward", "Extra", "A great pearl closes round him: extra absorption hearts, resistance and a short regeneration.", pearl_ward),
         ("tidecallers_dominion", "Tidecaller's Dominion", "Unique", "He lifts his trident, the sea climbs behind him and falls on the foe. Five passives and six sea spells in one skill.", dominion)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Wavecaller Adept icons (scripted pixel art, preview only)", steps=(0, 6, 8, 10))
