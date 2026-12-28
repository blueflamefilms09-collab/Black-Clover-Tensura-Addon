"""Granite Warden icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, STONE, GILT, PLUM, GEM, FUR, BEARD, SKIN, HAFT = (170, 160, 172), (146, 138, 148), (238, 184, 76), (122, 50, 134), (172, 104, 255), (232, 222, 206), (236, 230, 238), (128, 80, 58), (74, 46, 58)
PALE = (255, 232, 156)
STILL = {"granite_keystone_drop": 7, "granite_purple_vein": 8, "granite_lions_greeting": 6, "granite_lion_of_the_mountain": 8, "granite_runaway_millstone": 9}


def scene(kind, f=0, inner=(96, 78, 92), outer=(32, 24, 38), mid=(16, 14), ground=None):   # inside the mountain: slanting layers of old stone, here and there a violet speck
    s = Scene(kind, RIM, f); q = s.im.load(); r = random.Random(9)
    for y in range(32):
        for x in range(32):
            c = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18); b = (y + x * .35 + 1.4 * sin(x * .5)) % 9; q[x, y] = (mix(c, (0, 0, 0), .22) if b < 1.1 else mix(c, W, .05) if b < 4 else c) + (255,)
    for _ in range(6): x, y = r.randrange(4, 28), r.randrange(4, 24); q[x, y] = (112, 72, 168, 255)
    if ground: d = ImageDraw.Draw(s.im); d.rectangle((3, ground, 28, 28), fill=(70, 58, 70)); d.line((3, ground, 28, ground), fill=(132, 118, 128))
    return s
def finish(s):                                           # a square gold stud with a violet stone in every corner
    im = s.done(); d = ImageDraw.Draw(im)
    for x in (1, 28):
        for y in (1, 28): d.rectangle((x, y, x + 2, y + 2), fill=GILT); d.point((x, y), fill=PALE); d.point((x + 1, y + 1), fill=GEM); d.point((x + 2, y + 2), fill=dim(GILT)); d.point((x + 2, y), fill=GILT)
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def hewn(s, pts, c=STONE, k=.72, speck=0):               # a hewn stone: dark rim low right, lit rim high left, flat face
    cx, cy = sum(x for x, _ in pts) / len(pts), sum(y for _, y in pts) / len(pts); g = lambda m, o: [(cx + (x - cx) * m + o, cy + (y - cy) * m + o) for x, y in pts]; p = Pen(); p.poly(pts, dim(c, .45)); p.poly(g(.9, -.7), lit(c, .5)); p.poly(g(k, 0), c); s.put(p)
    if speck: r = random.Random(speck); d = ImageDraw.Draw(s.im); [d.point((round(cx + r.uniform(-1, 1) * 3), round(cy + r.uniform(-1, 1) * 2.4)), fill=dim(c, .35) if i % 2 else lit(c, .4)) for i in range(4)]
def gem(p, x, y, a, ln, w, c=GEM): P = at(x, y, a); p.poly([P(0, -w / 2), P(ln * .7, -w / 2), P(ln), P(ln * .7, w / 2), P(0, w / 2)], dim(c, .35)); p.poly([P(0, -w / 2), P(ln * .7, -w / 2), P(ln), P(0, 0)], c); p.poly([P(ln * .1, -w / 2), P(ln * .7, -w / 2), P(ln), P(ln * .6, -w * .16)], (232, 210, 255))
def hammer(s, x, y, a, k=1):                             # middle of the head at (x, y); a = where the haft points
    P = at(x, y, a, k); p = Pen(); p.limb([P(4), P(20)], HAFT, 2.6 * k); p.line([P(12, -1.4), P(12, 1.4)], GILT, 1.8 * k); s.put(p); p = Pen(); [gem(p, *P(-4, u), a + pi + o, 5 * k, 2.6 * k) for u, o in ((-1.8, -.2), (1.8, .25), (0, 0))]; s.put(p); p = Pen()
    p.poly([P(-4.6, -8), P(4.6, -8), P(4.6, 8), P(-4.6, 8)], STONE); p.poly([P(-4.6, -8), P(-2.6, -8), P(-2.6, 8), P(-4.6, 8)], lit(STONE, .5)); p.poly([P(2.8, -8), P(4.6, -8), P(4.6, 8), P(2.8, 8)], dim(STONE, .45)); [p.poly([P(-5.2, u - 1), P(5.2, u - 1), P(5.2, u + 1), P(-5.2, u + 1)], GILT) for u in (-4.2, 4.2)]; p.poly([P(-3, 0), P(-.6, -2.4), P(3, -.6), P(.8, 2.4)], GEM); p.poly([P(-3, 0), P(-.6, -2.4), P(.4, 0)], (232, 210, 255)); s.put(p)
FACE = [".......GGGGGG.......", ".....GGPPPPPPGG.....", "...GGPPqPPPPqPPGG...", "..GPPPGGGGGGGGPPPG..", "..GPGGddddddddGGPG..", ".GPqGdSSSSSSSSdGqPG.", ".GPGWWWSSSSSSWWWGPG.", ".GPGSWWWWSSWWWWSGPG.", ".GqGSwVKSssSKVwSGqG.", ".GPGsSSSsSSsSSSsGPG.", "GPPbBSSSSssSSSSBbPPG", "GqPBBBWWWWWWWWBBBPqG", "GPbBWWWWBmmBWWWWBbPG", "GPBbWWBbBBBBbBWWbBPG", "FBBbBBBbBBBBbBBBbBBF", "FgBgBBbBBbbBBbBBgBgF", "FBgBFBBbBBBBbBBFBgBF", "FFBgFFBBbBBbBBFFgBFF"]
FC = {"G": GILT, "P": PLUM, "q": (84, 32, 98), "d": (56, 30, 44), "S": SKIN, "s": (92, 54, 46), "W": W, "w": W, "V": (178, 96, 255), "K": (46, 24, 60), "B": (214, 206, 220), "b": (156, 146, 168), "m": (90, 36, 44), "g": GILT, "F": FUR}
MINI = ["G.....G", "GGGGGGG", "GYGGGYG", "GKYKYKG", ".GGGGG.", "ddddddd", "..d.d.."]
def mini(s, x, y, hit=0): c = mix((196, 88, 80), W, hit); px(s.im, MINI, x, y, {"G": c, "d": dim(c), "Y": (255, 224, 110), "K": (50, 18, 34)})
def mane(p, x, y, r, n, c, a=0, sy=1, k=.62): p.poly([(x + sin(a + i * pi / n) * r * (1 if i % 2 == 0 else k), y - cos(a + i * pi / n) * r * sy * (1 if i % 2 == 0 else k)) for i in range(2 * n)], c)


# ---------------------------------------------------------------- Extra: still
def quarry_blow(f):                                      # the hammer has just hit: the slab opens like a fan of long grey wedges, gold chalk lines still on them
    s = scene("Extra", mid=(12, 16)); p = Pen(); [p.oval(x, y, r, (120, 106, 116)) for x, y, r in ((8, 27, 3), (13, 28, 3), (19, 28, 2.6))]; s.put(p, False)
    for a, L, w in ((pi * .9, 13, 5), (pi * .7, 16, 5.6), (pi * .5, 16, 5.8), (pi * .3, 16, 5.6), (pi * .1, 14, 5)):
        P = at(14, 14.6, a); p = Pen(); p.poly([P(4, -w * .28), P(L * .78, -w / 2), P(L), P(L * .84, w / 2), P(4, w * .28)], dim(STONE, .4)); p.poly([P(4, -w * .28), P(L * .78, -w / 2), P(L), P(4, 0)], lit(STONE, .3)); p.poly([P(6, -w * .2), P(L * .76, -w * .3), P(L * .9), P(6, .2)], STONE); p.line([P(5, .3), P(L * .7, .5)], GILT, .9); s.put(p)
    p = Pen(); burst(p, 14.4, 14.6, 5.4, GEM, 9, .2); s.put(p); hammer(s, 5.6, 14, 0, .98); return finish(s)
def mountains_weight(f):                                 # a mountain made like a weight for the scales: snow on its shoulders, a gold ring on top, a gold band round its foot; the ground cracks under it
    s = scene("Extra", mid=(16, 10), ground=25); d = ImageDraw.Draw(s.im); [d.line(q, fill=(30, 20, 34)) for q in ((9, 26, 5, 28), (23, 26, 27, 28), (16, 26, 14, 28), (19, 26, 21, 28))]; p = Pen(); p.oval(16, 7, 4.4, GILT); p.cut(16, 7, 2.6); s.put(p)
    p = Pen(); p.poly([(12, 10), (20, 10), (23, 15), (26, 18), (28.6, 26), (3.4, 26), (6, 18), (9, 14)], STONE); p.poly([(20, 10), (23, 15), (26, 18), (28.6, 26), (19, 26), (21, 18), (17, 13)], dim(STONE, .4)); p.poly([(9, 14), (12, 10), (14, 15), (10, 20), (8, 26), (3.4, 26), (6, 18)], lit(STONE, .32))
    p.poly([(12, 10), (20, 10), (23, 15), (21, 14.6), (19.6, 17), (17.4, 14.4), (15.6, 18), (13.4, 14.6), (11, 16.4), (9, 14)], W); p.poly([(20, 10), (23, 15), (21, 14.6), (19.6, 17), (17.6, 14.4), (17, 10)], (196, 190, 220)); s.put(p); p = Pen(); p.rect(4.6, 21, 27.4, 24.4, GILT); p.rect(4.6, 21, 27.4, 22, PALE); s.put(p, False); p = Pen(); p.poly([(16, 18.6), (19.4, 22.6), (16, 26.6), (12.6, 22.6)], dim(GEM, .3)); p.poly([(16, 18.6), (19.4, 22.6), (16, 23), (12.6, 22.6)], GEM); p.oval(15, 21.4, .8, W); s.put(p); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def old_as_the_mountain(f):                              # they look out from under the plum hood; crystals grow behind the shoulders (0-7) and draw back, the brows rise, one slow blink
    s = scene("Unique", f, mid=(16, 10)); g = .5 - .5 * cos(tau * s.t); b = 1 if 4 <= f <= 11 else 0; p = Pen(); [gem(p, 16 + v * x, 27, pi - v * o, (L + 9 * g) * (1 if v < 0 else .84), 4.4) for v in (-1, 1) for x, o, L in ((8, .34, 13), (11.4, .62, 8), (5.4, .12, 14))]; s.put(p)
    r = [v.replace("w", "S").replace("V", "S") if f in (13, 14) and i == 8 else v for i, v in enumerate(FACE)]
    if b: r[6], r[7] = ".GPSWWWWSSSSWWWWSPG.".replace("PS", "PG", 1).replace("SP", "GP"), ".GPGSSSSSSSSSSSSGPG."; r[5] = ".GPqGWWSSSSSSWWGqPG."; r[6] = ".GPGSSWWSSSSWWSSGPG."
    px(s.im, r, 6, 9 - b, FC); rd = random.Random(2)
    for i in range(6): u = (rd.random() + s.t) % 1; s.e.point((4 + i * 4 + (i > 2) * 2, 4 + int(22 * u)), fill=(150, 110, 200))
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def runaway_millstone(f):                                # a millstone with an iron band rolls past, grooves turning, over its own pressed track; it bounces once (8-11)
    h = (0, 0, 0, 0, 0, 0, 0, 0, 2.2, 3, 2.2, .4, 0, .6, 0, 0)[f]; s = scene("Unique", f, ground=26, mid=(16, 12)); d = ImageDraw.Draw(s.im); [d.line((X, 27, X + 3, 27), fill=(38, 28, 42)) for i in range(4) for X in (3 + (i * 8 - f * 2) % 32,) if X < 27]; x, y, a = 15, 15.6 - h, pi * s.t
    p = Pen(); p.oval(x + 3, y, 10.8, dim(STONE, .6)); p.oval(x + 1.6, y, 10.8, (84, 78, 92)); s.put(p); p = Pen(); p.oval(x, y, 10.8, (104, 108, 124)); p.oval(x - .5, y - .5, 10.2, (188, 192, 208)); p.oval(x, y, 9.2, lit(STONE, .22)); s.put(p, False); p = Pen()
    for i in range(8):                                   # grooves: each sector has one long and one short furrow
        u = a + i * pi / 4; [p.line([(x + sin(u + o) * r0, y - cos(u + o) * r0), (x + sin(u + o + .16) * 8.8, y - cos(u + o + .16) * 8.8)], dim(STONE, .5), 1.1) for o, r0 in ((0, 3), (.36, 5.6))]
    p.oval(x, y, 3.4, STONE); s.put(p, False); p = Pen(); p.poly([(x + sin(a + i * pi / 2) * 2.7, y - cos(a + i * pi / 2) * 2.7) for i in range(4)], (30, 20, 34)); s.put(p, False)
    if f in (0, 11, 12, 13, 14, 15): k = {11: 0, 12: .25, 13: .45, 14: .65, 15: .8, 0: .9}[f]; p = Pen(); chunks(p, 7, 7, 14, 25, k, STONE, 1.6, 13, 9); s.put(p)
    p = Pen(); [p.oval(5 - 1.4 * ((f + i) % 3) + i * .6, 25.4 - ((f + 2 * i) % 4) * .9, 1.9 - .3 * ((f + i) % 3), (170, 156, 160)) for i in range(3)]; s.put(p, False); return finish(s)
def keystone_drop(f):                                    # hewn stones lean together to an arch over a foe (0-5), the keystone with the gold lion slides in (6-7), drops out (8-9), and the arch comes down (10-13)
    s = scene("Unique", f, ground=26, mid=(16, 18)); hit = f >= 9; f < 13 and mini(s, 12.6, 20 + (1 if hit else 0), .7 if f in (9, 10) else 0); fall = max(0, (f - 9.4) / 3.6); y0 = 22; ks = (-16, -14, -12, -9, -6, -3, -1, 0, 6, 9.6, 10, 10.4, 13, 18, -20, -18)[f]
    for v in (-1, 1):
        for i in range(4):
            u = min(1, max(0, (f + 1.6 - i * 1.25) / 1.6)) if f < 14 else (.7 if i == 0 and f == 15 else 0)
            if u <= 0: continue
            a0, a1 = pi / 2 - i * .36, pi / 2 - (i + 1) * .36 + .02; dx, dy = v * (1 - u) * 5, -(1 - u) * 6 + fall * fall * (9 + (3 - i) * -1.4 + i * 5); o = v * fall * (3 - i) * 1.4
            if y0 + dy - 10 * sin(pi / 2 - a0) > 34: continue
            hewn(s, [(16 + v * sin(A) * R + dx + o, y0 + 3 * (i == 0 and A == a0) - cos(A) * R * 1.24 + dy) for A, R in ((a0, 7.4), (a0, 13), (a1, 13), (a1, 7.4))], mix(STONE, (130, 116, 140), .3 * (i % 2)))
    if f < 14: y = 8 + ks; pts = [(12.2, y - 4.6), (19.8, y - 4.6), (18.4, y + 4.6), (13.6, y + 4.6)]; hewn(s, pts, (170, 160, 170)); p = Pen(); mane(p, 16, y, 3.6, 7, GILT); p.oval(16, y + .2, 1.7, PALE); s.put(p, False); d = ImageDraw.Draw(s.im); [d.point((x, round(y)), fill=(110, 40, 160)) for x in (15, 16)]
    if f in (9, 10, 11): p = Pen(); burst(p, 16, 23, (9, 7, 4)[f - 9], PALE, 9, .2); s.put(p)
    if 11 <= f <= 14: p = Pen(); [p.oval(6 + i * 5, 26 - (f - 10) * (.6 + i % 2), 3.4 - .6 * (f - 11), (150, 136, 144)) for i in range(5)]; s.put(p, False)
    return finish(s)
def purple_vein(f):                                      # cut through the ground: violet light runs down and branches (0-5), where it ends amethyst breaks out of the floor (5-9), rings, goes dark and crumbles
    s = scene("Unique", f, mid=(16, 6)); Y = 17; p = Pen(); p.rect(3, Y, 29, 29, (62, 50, 62)); p.rect(3, Y, 29, Y + 1.4, (132, 118, 128)); s.put(p); d = ImageDraw.Draw(s.im); [d.point(v, fill=(88, 74, 86)) for v in ((6, 22), (11, 27), (19, 21), (25, 25), (22, 27), (8, 25), (27, 20))]
    L = (.1, .3, .5, .7, .9, 1, 1, 1, 1, 1, 1, .8, .55, .3, .1, .04)[f]; run = 1 if f > 5 else (f + 1) / 6; V = [[(16, 18), (15, 21), (17, 23), (16, 27)], [(15, 21), (11, 22.6), (9, 20.6), (6, 18)], [(17, 23), (21, 23.6), (23, 20.6), (26, 18)], [(11, 22.6), (8, 26), (4, 27)], [(21, 23.6), (24, 26.6), (28, 26)]]
    for q in V:                                          # the vein: dark crack first, light inside it
        d.line([(int(x), int(y)) for x, y in q], fill=(34, 20, 44)); n = max(2, round(len(q) * run)); p = Pen(); p.line(q[:n], mix((62, 50, 62), GEM, L), 2); p.line(q[:n], mix((62, 50, 62), (244, 226, 255), L), .9); s.put(p, False)
    g = (0, 0, 0, 0, .15, .5, .85, 1.08, 1, 1, 1, .96, .8, .5, .2, 0)[f]; c = mix((78, 60, 100), GEM, min(1, L + .15))
    if g:
        for x, o, H, w in ((6, .3, 9, 3.6), (26, -.3, 9, 3.6), (9.6, .12, 11, 3.8), (22.4, -.12, 11, 3.8), (12.6, .24, 10, 3.6), (19.4, -.24, 10, 3.6), (16, 0, 14, 5)): p = Pen(); gem(p, x, Y + 1, pi + o, H * g, w, c); s.put(p)
    if f in (8, 9, 10): [s.e.arc((16 - r, 11 - r, 16 + r, 11 + r), 190, 350, fill=(120, 90, 180)) for r in (4 + (f - 8) * 4, 9 + (f - 8) * 4)]
    if 12 <= f <= 14: p = Pen(); chunks(p, 5, 8, 16, 14, (f - 11) / 4, (110, 80, 160), 1.4, 13, 3); s.put(p)
    if f in (15, 0, 1): p = Pen(); y = {15: 10, 0: 13.4, 1: 8}[f]; p.limb([(16, y - 3), (16, y - 14)], HAFT, 2.4); p.box(11.4, y - 3, 8.6, 5.6, STONE, 1.4); p.rect(13, y - 3, 14.4, y + 2.6, GILT); p.rect(17.4, y - 3, 18.8, y + 2.6, GILT); s.put(p)
    return finish(s)
def lions_greeting(f):                                   # the gold lion on the shield wakes: eyes light up (1-3), the jaw opens (4-6), it roars and the mane blows back (6-11), waves of air roll out, it closes again
    s = scene("Unique", f, (92, 58, 122), (36, 22, 50), (16, 15)); o = (0, 0, 0, .1, .4, .8, 1, .94, 1, .92, 1, .9, .55, .2, 0, 0)[f]; e = (.2, .5, .9, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .7, .4, .2)[f]; j = (f % 2) * .5 * (o > .85)
    if o > .8: p = Pen(); [ring(p, 16, 16, 9 + ((f * 2 + i * 5) % 10), 9 + ((f * 2 + i * 5) % 10), (206, 184, 236), 1.1) for i in range(2)]; s.put(p, False)
    y = 13.6 - .8 * o; w = .1 * sin(tau * s.t * 2) * (1 + o); p = Pen(); mane(p, 16, y + 1.6, 13.6 + 1 * o + j, 13, dim(GILT, .42), w + pi / 13, 1, .74); s.put(p); p = Pen(); mane(p, 16, y + 1.4, 12.2 + .6 * o, 13, GILT, w, 1, .68); s.put(p); p = Pen(); mane(p, 16, y + 1, 9.2, 11, PALE, -w, 1, .7); s.put(p, False)
    m = y + 5.4; p = Pen(); p.oval(16, m + 1.6 + 5 * o, 5, (206, 150, 58), 2.8); p.oval(16, m + 2.4 + 1.8 * o, 4.3, (70, 18, 40), .4 + 4.2 * o) if o > .15 else None; s.put(p)                                       # jaw and throat
    if o > .5: p = Pen(); p.oval(16, m + 5.4 * o, 2.5, (214, 92, 96), 1.7); [p.poly([(16 + v * 3.5, m + 5.4 * o + 2), (16 + v * 2.2, m + 5.4 * o + 2), (16 + v * 2.8, m + 5.4 * o - 1)], W) for v in (-1, 1)]; s.put(p, False)
    p = Pen(); [p.oval(16 + v * 5.6, y - 5, 2, (206, 150, 58)) for v in (-1, 1)]; p.poly([(10, y - 4), (13, y - 5.6), (19, y - 5.6), (22, y - 4), (21.4, y + 1.6), (19, y + 3), (20.6, m + 1.6), (11.4, m + 1.6), (13, y + 3), (10.6, y + 1.6)], (246, 198, 92)); p.poly([(14.4, y - 5.4), (17.6, y - 5.4), (17.4, y + 3), (14.6, y + 3)], PALE); p.poly([(17.6, y - 5.4), (19, y - 5.6), (22, y - 4), (21.4, y + 1.6), (18, y + 1)], (222, 164, 66)); p.oval(13.7, m, 2.6, PALE, 1.9); p.oval(18.3, m, 2.6, (250, 214, 130), 1.9); p.poly([(13.8, y + 2.4), (18.2, y + 2.4), (16, y + 5)], (92, 36, 52)); s.put(p)
    if o > .5: p = Pen(); [p.poly([(16 + v * 3.6, m + 1), (16 + v * 1.8, m + 1), (16 + v * 2.6, m + 4)], W) for v in (-1, 1)]; s.put(p, False)
    d = ImageDraw.Draw(s.im); Y = round(y - 1)
    for x0, x1, xi in ((11, 13, 13), (18, 20, 18)): d.line((x0, Y - 1, x1, Y - 1), fill=(120, 64, 40)); d.line((x0, Y, x1, Y), fill=mix((90, 50, 60), GEM, e)); e > .8 and d.point((xi, Y), fill=W)
    return finish(s)
def the_old_road(f):                                     # worn slabs flip over and fall into place one after another; the warden charges along them, lion shield first, a milestone goes by
    s = scene("Unique", f, mid=(12, 10)); st = (s.t * 4) % 1; d = ImageDraw.Draw(s.im); d.rectangle((3, 25, 28, 28), fill=(48, 38, 48)); mx = 36 - ((f * 2 + 6) % 32); hewn(s, [(mx - 2.6, 22), (mx - 2.6, 13), (mx, 11), (mx + 2.6, 13), (mx + 2.6, 22)], mix(STONE, (60, 46, 58), .45)); d = ImageDraw.Draw(s.im); 4 < mx < 27 and [d.line((mx - 1, y, mx + 1, y), fill=(60, 46, 58)) for y in (15, 18)]
    for i in range(-1, 5):                               # one slab = 4 frames
        X = 4 + 8 * (i - st); k = (i + int(s.t * 4)) % 4
        if i < 3: hewn(s, [(X - 3.9, 21.6), (X + 3.9, 21.6), (X + 3.9, 28), (X - 3.9, 28)], (178, 168, 174) if k % 2 else (152, 142, 152)); d = ImageDraw.Draw(s.im); [d.point((round(X + v), y), fill=(110, 152, 78)) for v, y in ((-3, 21), (-2, 21), (-3, 22), (2, 21)) if 3 < X + v < 28 and k != 2]; d.point((round(X), 24), fill=dim(STONE))
        elif i == 3: u = st; P = at(X - 4 * (1 - u) + 1, 24.6 - 9 * sin(pi * u) - (1 - u) * 0, pi / 2 + pi * (1 - u)); hewn(s, [P(-3.9, -3), P(3.9, -3), P(3.9, 3), P(-3.9, 3)], (190, 180, 186))
    leg = sin(tau * s.t * 2); p = Pen(); p.limb([(9.6, 16), (9.4 - 3 * leg, 20.4)], (104, 96, 110), 3.2); p.limb([(13, 16), (13.4 + 3 * leg, 20.4)], (82, 74, 88), 3.2); s.put(p); y = 4 - round(abs(leg) * 1.2)
    px(s.im, ["....GGGG....", "..GGPPPPG...", ".GPPPGGGG...", ".GPPGdddd...", "GPqPGWWSWW..", "GPqPGSVSSV..", "GPPGBSSSSs..", "GPPBWWWWWW..", "FFqBBBBBbB..", "FFFSbBBBB...", ".SSSSBBb....", ".gggggggg...", ".PqGPSSS...."], 4, y, {**FC, "F": FUR}); p = Pen(); x, y2 = 18.6, y + 9.4; p.oval(x, y2, 6.9, dim(STONE, .35)); p.oval(x - .3, y2 - .3, 6.3, lit(STONE, .35)); p.oval(x, y2, 4.9, (110, 58, 180)); mane(p, x, y2, 5, 9, GILT, 0, 1, .7); p.oval(x, y2 + .2, 2.4, PALE); s.put(p); d = ImageDraw.Draw(s.im); X, Y = round(x - .5), round(y2); [d.point((X + v, Y - 1), fill=(90, 30, 110)) for v in (-1, 1)]; d.line((X, Y + 1, X, Y + 2), fill=(110, 50, 50)); return finish(s)
def lion_of_the_mountain(f):                             # the ground swells (0-2) and a sitting lion of living rock rises out of it (3-7), gold mane, crystal eyes; violet light goes out of it (7-11), it sinks back to a hill
    g = (.12, .2, .34, .56, .8, .95, 1, 1, 1, 1, 1, 1, .9, .62, .34, .18)[f]; s = scene("Unique", f, (98, 66, 122), (34, 22, 44), (16, 12)); y = 22 * (1 - g); br = .4 * sin(tau * s.t * 2); L = max(0, 1 - abs(f - 9) / 3.2)
    if L: s.e.ellipse((16 - 13 * L, 13 - 12 * L, 16 + 13 * L, 13 + 12 * L), fill=(70, 34, 110)); s.bake()
    p = Pen(); p.poly([(8.6, 15 + y), (23.4, 15 + y), (27.4, 28 + y), (4.6, 28 + y)], STONE); p.poly([(18, 15 + y), (23.4, 15 + y), (27.4, 28 + y), (19, 28 + y)], dim(STONE, .42)); p.poly([(8.6, 15 + y), (12, 15 + y), (9, 28 + y), (4.6, 28 + y)], lit(STONE, .35)); s.put(p)
    for v in (-1, 1): p = Pen(); X = 16 + v * 6; p.rect(X - 2.8, 17 + y, X + 2.8, 30 + y, lit(STONE, .3) if v < 0 else STONE, .6); p.rect(X + 1.4, 17 + y, X + 2.8, 30 + y, dim(STONE, .25)); p.oval(X, 27.4 + y, 3.7, lit(STONE, .4) if v < 0 else lit(STONE, .1), 2.5); [p.rect(X + o, 26.4 + y, X + o + .9, 30 + y, dim(STONE, .6)) for o in (-1.7, .7)]; s.put(p)
    hy = 11.6 + y + br; p = Pen(); mane(p, 16, hy, 11.4, 11, dim(GILT, .42), pi / 11, .9, .8); s.put(p); p = Pen(); mane(p, 16, hy, 10, 11, GILT, 0, .92, .74); mane(p, 16, hy + .4, 6.8, 11, PALE, pi / 11, .95, .8); s.put(p, False)
    Y = round(hy) - 7; on = g > .5; px(s.im, [".LL......DD.", "LdLlllllSdDS", "LlllWWSSSSDS", ".lKKWWSSKKD.", ".lVwWWSSwVD.", ".llKWWSSKDD.", "..llWWSSSD..", "..lWKKKKSS..", ".lWWWKKSSSD.", ".lWWWKSSSSD.", "..KKKWSKKK..", "...lWWSSD...", "....KKKK...."], 10, Y, {"L": lit(STONE, .3), "l": lit(STONE, .22), "S": lit(STONE, .08), "D": dim(STONE, .22), "d": dim(STONE, .5), "W": lit(STONE, .62), "K": (52, 34, 56), "V": (196, 110, 255) if on else (70, 56, 78), "w": W if on else (90, 76, 96)})
    if g > .7: px(s.im, [".GGG.", "GPPPG", "GWSWG", "GBBBG", "PBBBP", "PPBPP"], 13.5, 23 + round(y), {**FC, "B": W})
    d = ImageDraw.Draw(s.im); q = [(3, 26), (9, 28 - 6 * (1 - g)), (16, 29 - 8.4 * (1 - g)), (23, 28 - 6 * (1 - g)), (28, 26)]; d.polygon([(3, 28)] + q + [(28, 28)], fill=(74, 60, 72)); g < .95 and d.line(q, fill=(136, 122, 130))
    if f in (2, 3, 4, 13, 14): p = Pen(); chunks(p, 4, 6, 16, 24, .5 if f in (3, 14) else .25, STONE, 1.6, 14, 8); s.put(p)
    return finish(s)


ICONS = [("granite_quarry_blow", "Quarry Blow", "Extra", "Attack. The slab breaks under the hammer and its wedges fly out like a fan.", quarry_blow),
         ("granite_mountains_weight", "Mountain's Weight", "Extra", "Passive. A mountain made like a weight for the scales: resistance.", mountains_weight),
         ("granite_old_as_the_mountain", "Old as the Mountain", "Unique", "They look out from under the hood while crystals grow. Wakes five passives and holds six attacks.", old_as_the_mountain),
         ("granite_runaway_millstone", "Runaway Millstone", "Unique", "Attack. A millstone rolls by, grooves turning, and bounces once.", runaway_millstone),
         ("granite_keystone_drop", "Keystone Drop", "Unique", "Attack. An arch builds itself, then the stone that holds it falls out.", keystone_drop),
         ("granite_purple_vein", "Purple Vein", "Unique", "Attack. Light runs through the ground and amethyst breaks out of the floor.", purple_vein),
         ("granite_lions_greeting", "Lion's Greeting", "Unique", "Attack. The gold lion on the shield opens its mouth and roars.", lions_greeting),
         ("granite_the_old_road", "The Old Road", "Unique", "Attack. Slabs lay themselves down ahead and the warden charges along.", the_old_road),
         ("granite_lion_of_the_mountain", "Lion of the Mountain", "Unique", "Attack, the big one. A lion of living rock rises and guards everyone between its paws.", lion_of_the_mountain)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Granite Warden icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
