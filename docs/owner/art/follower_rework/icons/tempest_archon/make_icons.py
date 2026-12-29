"""Tempest Archon icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "dragonbane_templar"))
from ur_tools import *
RIM, GILT = (76, 116, 232), (246, 196, 76)
B0, B1, B2, B3 = (24, 32, 92), (44, 66, 170), (84, 124, 232), (170, 206, 255)            # royal blue
M0, M1, M2, M3 = (132, 122, 170), (184, 178, 212), (228, 224, 242), (255, 253, 250)      # marble, lilac shadow
SKIN, SKD, SKL = (140, 86, 58), (100, 58, 48), (178, 116, 78)
CLOUD, STORM = ((122, 132, 196), (200, 210, 242), (255, 255, 255)), ((40, 48, 104), (84, 98, 164), (150, 168, 222))
SHINE = (255, 232, 130)
STILL = {"archon_rule_of_the_four_winds": 8, "archon_one_column_then_the_next": 6, "archon_it_rains_upwards": 5, "archon_storm_kept_in_jars": 7, "archon_rainbow_out_of_turn": 6, "archon_wool_of_the_golden_ram": 6, "archon_a_windmill_no_hill": 5, "archon_the_lyre_plays_itself": 3, "archon_the_first_storm": 6, "archon_eye_of_the_tempest": 3, "archon_serpent_made_of_weather": 6, "archon_old_north_wind": 6}
def done(s): return finish(s, GILT)
def day(kind, f=0, hi=(222, 236, 255), lo=(86, 124, 220), mid=(16, 11), R=22): return sky(kind, RIM, f, hi, lo, mid, R)       # clear high sky
def dusk(kind, f=0, hi=(255, 226, 178), lo=(122, 104, 190), mid=(16, 16), R=20): return sky(kind, RIM, f, hi, lo, mid, R)     # warm light from one side, behind blue and white
def wind(p, pts, w, k=1): band(p, pts, w * k, w * .3 * k, B2); band(p, pts, w * .62 * k, w * .2 * k, W)      # a broad curling band: blue with a white heart
FACE = ["......m.....MM......", "..Mm..MMm..mMMm.Mm..", "..MMm.MMmM.MMBmMMmm.", "..MBmMMMBmMMBmmMMBm.", "..GGgGGGGGGGGGgGGgg.", "..WWWwWWWWwWWWwWWw..", ".WWWwWWWsSSWWWWwWww.", ".WWwWWWSSSSsWWWwWww.", ".WWwWkKKKSsKKKkwWww.", ".WwWSSYYVSsYYVssWww.", ".WwWSSYYVSsYYVssWww.",
        ".GgGSSSSSSssSssdGgg.", ".WwWSSSSHSssSssdWww.", ".WwWSsHmmmmmmssdWww.", ".WwWwsSSRRRssddwWww.", ".GgGwwWSSSSsswwwGgg.", ".WwW.wwWWWWwww..Www.", "..W....wwwww.....w.."]
FC = {"M": M3, "m": M1, "B": B2, "G": GILT, "g": dim(GILT, .3), "W": (250, 250, 255), "w": (186, 184, 222), "S": SKIN, "s": (120, 70, 52), "d": SKD, "H": SKL, "K": (32, 22, 40), "k": (150, 146, 190), "Y": SHINE, "V": (255, 253, 226), "R": (170, 96, 84)}; FC["m"] = M1
FM = {**FC}
MINI = ["...MmMmM...", "..GGgGGgg..", ".WWWWWWWww.", "WWSSSSSsWww", "WSKKSKKsWww", "WSYVSYVsGww", ".WSSSSsW.w.", "..WGGGGw...", ".BBPPPGbb..", "SBPPPGPbbs.", "GBPPGPPbbG.", ".BPGPPpbb..", ".BGPPPpbb..", "..GgGgGg...", "...S..s...."]
MC = {**FC, "B": B2, "b": B1, "P": M3, "p": M1}


# ---------------------------------------------------------------- Extra: still
def doors(f):                                            # two temple doors fly open by themselves and the wind walks out
    s = sky("Extra", RIM, 0, (255, 250, 226), (150, 184, 250), (16, 14), 15)
    with obj(s, False) as p: p.poly([(9, 8), (23, 8), (23, 24), (9, 24)], (255, 246, 214))
    for v in (-1, 1):
        X = lambda *q: [(16 + v * a, b) for a, b in q]; c = (B1, B2) if v < 0 else (B0, B1)
        with obj(s) as p: p.poly(X((5.4, 7), (14, 2), (14, 31), (5.4, 25)), GILT); p.poly(X((6.6, 8.4), (12.6, 4.8), (12.6, 14.6), (6.6, 14.8)), c[1]); p.poly(X((6.6, 16.4), (12.6, 16.6), (12.6, 27.6), (6.6, 23.6)), c[1]); p.poly(X((10.4, 6), (12.6, 4.8), (12.6, 14.6), (10.4, 14.7)), c[0]); p.poly(X((10.4, 16.5), (12.6, 16.6), (12.6, 27.6), (10.4, 26)), c[0])
        with obj(s) as p: x, y = X((7.4, 15.4))[0]; p.oval(x, y, 1.7, lit(GILT, .5))
    with obj(s) as p: wind(p, [(15 + 7.6 * (1 - i / 40) * cos(i * .3 + 2.2), 15.6 + 7 * (1 - i / 40) * sin(i * .3 + 2.2)) for i in range(28)], 4.4)
    with obj(s) as p: wind(p, bez((9, 21), (15, 28), (26, 23.6), 12), 4)
    return done(s)
def roof(f):                                             # the old temple's gable far below, and he comes down past it on his own mantle, in no hurry
    s = day("Extra", mid=(16, 6)); 
    with obj(s) as p: puffs(p, [(5, 21, 4), (27, 20, 4.4), (24, 23, 3)], CLOUD)
    with obj(s) as p: p.poly([(2, 24.6), (16, 17), (30, 24.6)], M1); p.poly([(2, 24.6), (16, 17), (16, 24.6)], M3); p.poly([(8, 24), (16, 19.8), (24, 24)], B1); p.oval(16, 22.6, 1.4, GILT); p.rect(2, 24.4, 30, 26.6, GILT); p.rect(2, 26.4, 30, 31, M1); [p.rect(x, 26.4, x + 3.4, 31, M3) for x in (4, 10, 18.4, 24.6)]
    with obj(s) as p: p.poly([(16, 10), (6, 6), (5, 9.6), (7.4, 14), (12, 17), (20, 17), (25, 13.6), (27.4, 9), (26, 5.6)], B1); p.poly([(16, 10), (6, 6), (5, 9.6), (7.4, 14), (11, 16)], B2); p.line([(5, 9.6), (7.4, 14), (12, 17), (20, 17), (25, 13.6), (27.4, 9)], GILT, 1.4)
    px(s.im, MINI[:14], 11, 3, MC); return done(s)
def glass(f):                                            # an old weather glass in a gold sun: the needle lies hard on the dark side, a cloud with it
    s = dusk("Extra")
    with obj(s) as p: [p.poly([(16 + sin(a - .24) * 9.6, 16 - cos(a - .24) * 9.6), (16 + sin(a) * (13.6 if i % 2 == 0 else 12), 16 - cos(a) * (13.6 if i % 2 == 0 else 12)), (16 + sin(a + .24) * 9.6, 16 - cos(a + .24) * 9.6)], GILT if i % 2 == 0 else dim(GILT, .3)) for i, a in ((i, tau * i / 12) for i in range(12))]
    with obj(s) as p: p.oval(16, 16, 10.4, dim(GILT, .3)); p.oval(15.6, 15.6, 9.8, GILT); p.oval(16, 16, 8.4, (250, 240, 210)); p.d.pieslice((7.6 * Z, 7.6 * Z, 24.4 * Z, 24.4 * Z), 90, 270, fill=B1 + (255,)); p.d.arc((8.6 * Z, 8.6 * Z, 23.4 * Z, 23.4 * Z), 200, 340, fill=(188, 150, 92, 255), width=Z)
    with obj(s) as p: puffs(p, [(8.4, 13.4, 2.4), (11.6, 11.4, 3), (14.6, 13.2, 2.4), (11.6, 14, 2.2)], STORM)
    with obj(s, False) as p: p.star(21, 12.6, 3, (255, 176, 40), n=8, inner=.6)
    with obj(s) as p: p.poly([(9, 21.4), (15.4, 14.8), (18.8, 13), (17, 16.8)], (206, 48, 52)); p.oval(16, 16, 1.9, GILT); p.oval(15.6, 15.6, .8, W)
    return done(s)


# ---------------------------------------------------------------- Unique row
def four_winds(f):                                       # his face under the broken crown: the white hair is torn to the right, stands up, is torn to the left; the gold eyes follow
    T = tau * f / F; k = cos(T); s = sky("Unique", RIM, f, (206, 226, 255), (66, 88, 196), (16 + 8 * k, 12), 24); ox = -3.4 * k
    with obj(s) as p: [wind(p, [(16 - k * 16 + k * 34 * i / 16, y + 2 * sin(i * .55 + a - T)) for i in range(17)], 3 * (abs(k) + .2)) for y, a in ((6, 0),)]
    for i, (y, L, c) in enumerate(((22, 13, M1), (17.6, 17, M2), (12.4, 16, W))):
        u = 1 - abs(k)
        with obj(s) as p: q = bez((16 + ox, y - 2), (16 + ox + k * L * .6, y - 6 * u - 1), (16 + ox + k * L + 9 * u * (i - 1), y - 9 * u - (3 - 3 * i) * abs(k) * .6 + 1.8 * sin(T * 2 + i * 1.4)), 14); band(p, q, 7, 1.6, dim(c, .3)); band(p, [(a, b - 1) for a, b in q[:-1]], 3.6, .8, c)
    with obj(s) as p: p.poly([(4, 30), (6, 25), (12, 22.6), (20, 22.6), (26, 25), (28, 30)], B1); p.poly([(4, 30), (6, 25), (12, 22.6), (14, 30)], M2); p.line([(9, 24), (13, 27.6), (19, 27.6), (23, 24)], GILT, 1.8); p.rect(14.6, 26, 17.4, 28.6, B3)
    r = [v.replace("YYV", "VYY") if k < -.35 else v.replace("YYV", "YVY") if abs(k) <= .35 else v for v in FACE]; r = [v if i < 5 else "..." + v[3:16] + "...." for i, v in enumerate(r)]; px(s.im, [v[2:18] for v in r], 8 + round(ox), 5, {**FC, "B": B3 if f % 5 < 2 else B2}); return done(s)
# ---------------------------------------------------------------- the seven attacks of the wheel
def column(s, x, y, a, k=1, H=21, c=(M1, M2, M3)):       # a fluted marble column, foot at (x, y), leaning right by a
    P = loc(x, y, k, a)
    with obj(s) as p: p.poly(P((-2.6, 0), (2.6, 0), (2.4, -H + 3), (-2.4, -H + 3)), c[1]); p.poly(P((-2.6, 0), (-1.2, 0), (-1.2, -H + 3), (-2.4, -H + 3)), c[2]); p.poly(P((1.4, 0), (2.6, 0), (2.4, -H + 3), (1.4, -H + 3)), M0); p.line(P((0, -1), (0, -H + 3)), c[0], .8); p.poly(P((-3.8, 0), (3.8, 0), (3.4, -2), (-3.4, -2)), c[2]); p.poly(P((-4.2, -H), (4.2, -H), (3, -H + 4), (-3, -H + 4)), GILT); p.poly(P((-4.2, -H), (0, -H), (0, -H + 3.6), (-3, -H + 4)), lit(GILT, .55))
def columns(f):                                          # three columns in a row: a finger taps the first (2), it falls against the second, that one against the third, drums break off, all becomes cloud and stands up again
    a = [(0, 0, .06, .2, .46, .62, .7, .8, .96, 1.2, 1.4, 1.5)[f] if f < 12 else 0, (0, 0, 0, 0, 0, .12, .3, .46, .66, .92, 1.2, 1.45)[f] if f < 12 else 0, (0, 0, 0, 0, 0, 0, 0, .1, .3, .6, 1, 1.4)[f] if f < 12 else 0]; up = {12: 20, 13: 12, 14: 5, 15: 1}.get(f, 0); s = day("Unique", f, (236, 238, 255), (96, 128, 220), (14, 10)); d = min(1, max(0, (f - 6) / 5)) if f < 12 else 1 - (f - 11) / 4
    for i in (2, 1, 0): column(s, (7, 16, 25)[i], 28 + up * (1 + .2 * i), a[i], 1, 21 + i)
    if 7 <= f <= 11:
        with obj(s) as p: chunks(p, 4, 5, 22, 18, (f - 6) / 6, M2, 1.8, 8, 5)
    with obj(s) as p: puffs(p, [(x + .8 * sin(tau * s.t * 2 + x), 29 - 4 * d * (1 if i % 2 else .6), 3.2 + 2.6 * d) for i, x in enumerate((4, 9, 14, 19, 24, 29))], CLOUD)
    return done(s)
def upwards(f):                                          # the puddle remembers: a drop as big as a house rises with a foe in it, strings of water run up into the cloud (0-8); the cloud is full (10) and lets everything fall
    y = (25, 23, 21.4, 20.2, 19.6, 19.2, 18.8, 18, 16.6, 14, 10, 40, 40, 40, 31, 28)[f]; h = f < 11 or f > 13; w = .9 * sin(tau * f / 8); s = day("Unique", f, (206, 226, 252), (78, 102, 190), (16, 20)); fill = min(1, f / 10) if f < 12 else (15 - f) / 5; fallu = {11: .35, 12: .8, 13: 1}.get(f)
    if h:
        with obj(s) as p: [p.line([(x, 31 - (f * 3 + i * 7) % 16), (x, 25 - (f * 3 + i * 7) % 16)], W if i % 2 else B3, 1.6) for i, x in enumerate((4.6, 27.4))]
        with obj(s) as p: p.poly([(16 - 7.6, y + 5), (16 + 7.6, y + 5), (16, y + 14)], B1); p.oval(16, y, 9 + w, B1, 8.6 - w); p.oval(16 - .5, y - .5, 8 + w, B2, 7.6 - w); p.oval(16 - 1, y - 1.4, 6 + w, (116, 158, 244), 5 - w)
        im = foe(16, 28, (246, 116, 100), arms=(2.4, 2.4)).crop((4, 8, 28, 28)).resize((18, 15), 0); q = Image.new("RGBA", (32, 32)); q.paste(im, (7, round(y - 7.4 + .8 * sin(tau * s.t * 2)))); s.paste(q)
        with obj(s, False) as p: p.line(bez((8.6 - w, y + 2), (8.4 - w, y - 5.4), (14, y - 7), 6), W, 1.4); p.oval(23, y + 4, 1, W)
    if fallu:
        with obj(s) as p: [p.line([(x, 8 + 10 * fallu), (x, 12 + 18 * fallu)], B2 if i % 2 else B3, 2.6) for i, x in enumerate((7, 11.6, 16, 20.6, 25))]
        if fallu > .5:
            with obj(s) as p: [p.poly([(16 + v * a - 1.6, 30), (16 + v * (a + 3), 30 - b), (16 + v * a + 1.6, 30)], B3) for v in (-1, 1) for a, b in ((2, 12), (6, 9), (10, 6))]
    with obj(s) as p: puffs(p, [(x, 5.4 - (1.6 if i % 2 else 0), r * (1 + .2 * fill)) for i, (x, r) in enumerate(((5, 3.4), (10, 4), (16, 4.4), (22, 4), (27, 3.4)))], [mix(a, b, fill) for a, b in zip(CLOUD, STORM)]); p.rect(3, 7.4, 29, 9, mix(CLOUD[0], STORM[0], fill), .6)
    return done(s)
def jar(f):                                              # an old clay jar with a black horse on it trembles, the wax lid jumps (5), the neck breaks off, and out of it stands a small complete storm with a blue heart
    j = (0, 1, -1, 1, -1, 0)[f] * .6 if f < 6 else 0; y = {13: 0, 14: 0, 15: 0}.get(f, 0); v = {5: .3, 6: .6, 7: .9, 8: 1, 9: 1.05, 10: 1, 11: .85, 12: .55}.get(f, 0); s = dusk("Unique", f, mix((255, 226, 178), (200, 212, 250), v), mix((128, 104, 186), (70, 78, 164), v), (16, 13)); C0, C1, C2 = (150, 70, 48), (214, 112, 66), (250, 164, 104); br = 5 < f < 13; P = loc(16 + j, 28.6, 1, j * .1); u = (f - 5) / 6
    if not br:
        for d in (-1, 1):
            with obj(s) as p: p.line(P((d * 3.4, -21), (d * 8.6, -21), (d * 9.6, -17), (d * 7, -12)), C1 if d < 0 else C0, 2.2)
    if v:
        with obj(s) as p: cy = 12.4 + 5 * (1 - v); q = [(16 + 9.6 * v * (1 - i / 34) * sin(i * .36 - f * .7), cy - 8 * v * (1 - i / 34) * cos(i * .36 - f * .7)) for i in range(30)]; puffs(p, [(a, b, (4.6 - i * .08) * v) for i, (a, b) in enumerate(q[::2])], STORM)
        with obj(s) as p: p.oval(16, cy, 3.8 * v, B2); p.oval(15.6, cy - .4, 2.3 * v, B3); p.oval(15.4, cy - .6, 1.1 * v, W)
        if f in (7, 8, 10):
            with obj(s) as p: spark(p, {7: [(21, 10), (25, 13), (23, 16), (27, 21)], 8: [(11, 11), (7, 14), (9, 17), (5, 22)], 10: [(22, 12), (24, 16), (27, 16), (25, 22)]}[f], 2, GILT, W)
    top = -11.6 if br else -21
    with obj(s) as p:
        body = [(-3.2, -21), (3.2, -21), (3, -17), (7, -14.4), (9, -10.4), (7, -4), (3.8, 0), (-3.8, 0), (-7, -4), (-9, -10.4), (-7, -14.4), (-3, -17)]; lite = [(-3.2, -21), (-1, -21), (-1, -17), (-4, -14), (-5.8, -10), (-4, -3), (-2, 0), (-3.8, 0), (-7, -4), (-9, -10.4), (-7, -14.4), (-3, -17)]; dark = [(3.2, -21), (3, -17), (7, -14.4), (9, -10.4), (7, -4), (3.8, 0), (1.8, 0), (5, -5), (6.4, -10.4), (3, -15), (1.6, -17)]
        p.poly(P(*body), C1); p.poly(P(*lite), C2); p.poly(P(*dark), C0); p.poly(P((-7.4, -4.4), (7.4, -4.4), (6.4, -2.8), (-6.4, -2.8)), (40, 28, 44))
        p.poly(P((-4.6, -5.4), (-5, -8.4), (-6.6, -7), (-5.4, -10.4), (0, -10.6), (2, -14), (3.4, -15), (6, -12.6), (5, -11.6), (3.8, -11.8), (3.4, -8.6), (4.4, -5.4), (3, -5.4), (1.4, -8), (-2.4, -8), (-3, -5.4)), (40, 28, 44))
        if br: a = P((-10, -11), (-6, -13), (-3, -9.4), (0, -12.4), (3, -9.6), (6.4, -13), (10, -11)); p.d.polygon([(x * Z, y_ * Z) for x, y_ in a + [(28, 0), (4, 0)]], fill=(0, 0, 0, 0))
    if br:
        with obj(s) as p:
            for a, r in ((-1.9, 1), (1.9, 1), (-1.2, .8), (1.3, .8)): X, Y = 16 + sin(a) * 14 * u * 1.3, 17 - cos(a) * 9 * u + 14 * u * u; p.poly(loc(X, Y, r, a + u * 3)((-3, -2), (2, -3), (3.4, 1), (-1, 3)), C1 if a < 0 else C2)
    ly = {5: -6}.get(f, 0)
    if not br:
        with obj(s) as p: p.poly(P((-4.2, -20 + ly), (4.2, -20 + ly), (3.4, -23 + ly), (-3.4, -23 + ly)), (206, 48, 60)); p.oval(*P((0, -23.4 + ly))[0], 1.4, (240, 92, 84))
        if 1 < f < 6: dots(s, [(9 - f % 2, 10), (23 + f % 2, 9), (8, 14 + f % 2)], W)
    return done(s)
BOW = ((226, 62, 72), (250, 142, 54), (255, 220, 84), (96, 204, 110), (72, 196, 226), (74, 104, 232), (156, 88, 214))
def rainbow(f):                                          # a rainbow, solid as a road, and he slides down it standing up; spray in all colours at the foot
    u = (f / F + .1) % 1; s = day("Unique", f, (240, 246, 255), (110, 150, 232), (22, 8)); C = (35, 6); R = lambda r, a: (C[0] - r * cos(a), C[1] + r * sin(a))
    with obj(s) as p: puffs(p, [(4, 6, 3), (8, 4, 3.4)], CLOUD)
    with obj(s) as p:
        for i, c in enumerate(BOW): r0, r1 = 31 - 1.8 * i, 29.2 - 1.8 * i; q = [j / 20 * pi / 2 for j in range(-6, 23)]; p.poly([R(r0, a) for a in q] + [R(r1, a) for a in q[::-1]], c)
    for k in range(4):                                   # light that runs down the bands
        a = ((k + f / F * 2) / 4 % 1) * 1.7 - .1
        for i, c in enumerate(BOW): dots(s, [R(30.2 - 1.8 * i, a - i * .03), R(30.2 - 1.8 * i, a - i * .03 + .04)], lit(c, .6))
    a = .1 + 1.3 * u; X, Y = R(18, a)
    with obj(s) as p: w = sin(tau * u * 3); p.poly([(X, Y - 7), (X - 5, Y - 9), (X - 10, Y - 9 + w), (X - 9, Y - 5 + w), (X - 4, Y - 2)], B1); p.poly([(X, Y - 7), (X - 5, Y - 9), (X - 10, Y - 9 + w), (X - 6, Y - 6.4)], B2)
    px(s.im, MINI, X - 4, Y - 14, MC)
    with obj(s) as p: puffs(p, [(24 + 6 * v, 29 + 1 * abs(v) + .6 * sin(tau * s.t * 2 + v * 3), 3.6) for v in (-1, -.4, .3, .9)], CLOUD)
    return done(s)
def ram(f):                                              # the golden ram: thick locks like small waves, two great curled horns; it breathes, shakes itself once (9-11) and looks at whoever comes near
    T = tau * f / F; sh = {9: .12, 10: -.14, 11: .12, 12: -.06}.get(f, 0); g = .5 - .5 * cos(T); s = sky("Unique", RIM, f, (214, 228, 255), (72, 96, 200), (16, 14), 20); F0, F1, F2, F3 = (190, 118, 38), (240, 176, 58), (255, 222, 122), (255, 248, 206); P = loc(16, 16, 1, sh); k = 1 + .1 * g
    with obj(s) as p: puffs(p, [(*P((sin(a) * 9.4 * k, 1.4 - cos(a) * 9 * k))[0], 4.4) for a in (tau * i / 12 + .2 * sin(T) for i in range(12))], (F0, F1, F2))
    with obj(s) as p: puffs(p, [(*P((x * k, y))[0], r) for x, y, r in ((-5, -6.4, 3.8), (5, -6.4, 3.8), (0, -8, 4.2), (-2.6, -4, 3), (2.6, -4, 3))], (F1, F2, F3))
    for d in (-1, 1):
        Q = loc(*P((d * 8.6, -.4))[0], 1, sh, d); q = Q(*[(r * cos(a) - 1, r * sin(a)) for r, a in ((5.6 - i * .2, -2.7 + i * .29) for i in range(21))])
        with obj(s) as p: band(p, q, 4.6, 1.8, (132, 84, 60)); band(p, [(a - .3, b - .5) for a, b in q[:-1]], 3, .9, (222, 180, 128)); [p.line([(q[i][0], q[i][1]), (q[i + 1][0], q[i + 1][1])], (132, 84, 60), 3) for i in ()]; [p.oval(q[i][0], q[i][1], .55, (132, 84, 60)) for i in range(2, 18, 3)]
    with obj(s) as p: p.poly(P((-4.6, -4), (4.6, -4), (4.4, 3), (3, 10), (0, 11.6), (-3, 10), (-4.4, 3)), (255, 240, 206)); p.poly(P((1.6, -4), (4.6, -4), (4.4, 3), (3, 10), (0, 11.6), (1.4, 4)), (222, 186, 140)); p.poly(P((-1.8, 8), (1.8, 8), (.6, 10), (-.6, 10)), (90, 50, 60)); p.poly(P((-4.8, -4.2), (0, -1.6), (4.8, -4.2), (3, -6), (-3, -6)), F2)
    with obj(s, False) as p: [p.oval(*P((d * 2.9, 1.4))[0], 1.35, K, 1.3 if f not in (13,) else .3) for d in (-1, 1)]; f != 13 and [p.oval(*P((d * 2.9 - .3, 1))[0], .7, B3) for d in (-1, 1)]
    return done(s)
def mill(f):                                             # a white windmill that was not there before; eight cloth sails turn faster and faster, and the wind goes in, not out
    a = tau / 8 * ((0, .2, .5, .9, 1.4, 2, 2.7, 3.4, 4.1, 4.8, 5.5, 6.1, 6.7, 7.2, 7.6, 7.85)[f]); s = day("Unique", f, (240, 246, 255), (104, 146, 228), (16, 11)); ground(s, 27, (150, 200, 120), (84, 146, 98)); g = (.2, .3, .5, .7, .9, 1, 1, 1, 1, 1, .9, .7, .5, .4, .3, .2)[f]
    with obj(s) as p: [wind(p, [(16 + v * (16 - 13 * i / 14), y - 4 * sin(i * .24 + .4) + .8 * sin(i - f * tau / 8 * 2)) for i in range(15)], 3.4 * g) for v, y in ((-1, 26), (1, 26), (-1, 9), (1, 9))]
    with obj(s) as p: p.poly([(10, 11), (22, 11), (24.6, 29), (7.4, 29)], M2); p.poly([(10, 11), (13.4, 11), (11.8, 29), (7.4, 29)], M3); p.poly([(19.4, 11), (22, 11), (24.6, 29), (21, 29)], M1); p.rect(13.4, 22, 18.6, 29, B1, 1.4); p.rect(14, 22.6, 15.6, 29, B2, .6); p.oval(17.4, 25.6, .7, GILT)
    with obj(s) as p: p.poly([(8.6, 12.4), (16, 3), (23.4, 12.4)], (196, 146, 78)); p.poly([(8.6, 12.4), (16, 3), (15, 12.4)], (238, 196, 116))
    for i in range(8):
        P = loc(16, 12.4, .8, a + tau * i / 8)
        with obj(s) as p: p.poly(P((.4, -2.6), (.4, -12.4), (6, -8.4)), (255, 250, 236) if i % 2 else B2); p.line(P((0, 0), (0, -12.6)), (122, 76, 50), 1.2)
    with obj(s) as p: p.ball(16, 12.4, 2.3, GILT)
    return done(s)
def lyre(f):                                             # a golden lyre taller than two men; the wind strokes the strings, three great chords go out as walls of blue and gold sound
    c = {2: 0, 3: 1, 4: 2, 5: 3, 6: 0, 7: 1, 8: 2, 9: 3, 10: 0, 11: 1, 12: 2, 13: 3}.get(f); s = sky("Unique", RIM, f, (222, 226, 255), (76, 84, 188), (16, 14), 20)
    if c is not None:
        for v in (-1, 1):
            for r, cc in ((8 + c * 3.4, B2), (12.6 + c * 3.4, GILT)):
                if r < 21:
                    with obj(s) as p: q = [(16 + v * r * cos(a) * .92, 16 + 12.4 * sin(a) + .8 * sin(a * 6 + f)) for a in (-.9 + 1.8 * i / 12 for i in range(13))]; p.line(q, cc, 2.6); p.line([(x - .5 * v, y) for x, y in q[1:-1]], lit(cc, .65), 1)
    with obj(s) as p:
        for v in (-1, 1): q = bez((16 + v * 2, 27), (16 + v * 13, 25), (16 + v * 6.4, 12), 10) + bez((16 + v * 6.4, 12), (16 + v * 4.6, 7.4), (16 + v * 9, 5.6), 8); band(p, q, 4, 2.4, dim(GILT, .28) if v > 0 else GILT); band(p, [(x - .6, y - .4) for x, y in q], 1.8, 1, lit(GILT, .5) if v < 0 else GILT); p.oval(16 + v * 9.4, 6.4, 1.4, GILT)
        p.rect(11, 24.6, 21, 28.4, GILT, 1.4); p.rect(11.4, 24.8, 18, 26, lit(GILT, .6), .6)
    with obj(s) as p: p.rect(7.6, 9, 24.4, 11.4, GILT, .6); p.rect(7.8, 9, 22, 10, lit(GILT, .6), .4)
    for i, x in enumerate((12.4, 14.8, 17.2, 19.6)):
        b = (1.3 * sin(f * 2.4 + i * 1.7) * ((3 - c) / 3) if c is not None else .5 * (i == 3 and f % 2) or 0); d = ImageDraw.Draw(s.im); q = [(round(x + b * sin(pi * u)), round(11.6 + 13 * u)) for u in (j / 6 for j in range(7))]; d.line(q, fill=W + (255,) if c in (0, 1) or i == f % 4 else B3 + (255,))
    with obj(s) as p: p.star(16, 8.4, 5, (255, 170, 50), a=.2 * sin(tau * s.t), n=8, inner=.66); p.oval(16, 8.4, 3, (255, 228, 120))
    dots(s, [(14.6, 7.6), (16.8, 7.6), (15, 9.4), (15.8, 9.6), (16.6, 9.4)], (120, 60, 40)); return done(s)


# ---------------------------------------------------------------- Ultimate row
def first_storm(f):                                      # the head of his staff, the Eye of the First Storm, in gold claws, held up into the weather it made: the eye looks left, looks right, and looks at us
    T = tau * f / F; lx = (0, 0, -1.4, -1.6, -1.6, -1.2, 0, 0, 0, 1.2, 1.6, 1.6, 1.4, .8, 0, 0)[f]; bl = (0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, .5)[f]; w = max(0, sin(T - .6)); s = sky("Ultimate", RIM, f, mix((196, 214, 255), (255, 232, 190), w), mix((62, 74, 172), (70, 62, 150), w), (16, 13), 20)
    with obj(s) as p: puffs(p, [(16 + sin(a) * 14.4, 14 - cos(a) * 13.4, 5.4 + (i % 2)) for i, a in enumerate(T / 5 + tau * i / 10 for i in range(10))], STORM)
    with obj(s) as p: p.limb([(16, 22), (16, 32)], B1, 3.4); [p.line([(14.4, y), (17.6, y - 1.4)], GILT, 1.1) for y in (26, 30)]; p.rect(13, 22, 19, 24.4, GILT, .8)
    with obj(s) as p:
        q = [(16 + 9.4 * sin(a), 13.4 - 9.4 * cos(a)) for a in (-.55 + (tau - .75) * i / 26 - 0 for i in range(27))]; q = [(16 + 9.2 * sin(a), 13.4 - 9.2 * cos(a)) for a in (.62 + (tau - .9) * i / 26 for i in range(27))]
        [p.poly(loc(16, 13.4, 1, a)((-1.8, -9), (0, -13.4), (1.8, -9)), GILT if sin(a) < 0 else dim(GILT, .25)) for a in (.7, 1.6, 2.5, 3.9, 4.7, 5.9)]; p.line(q, dim(GILT, .25), 3.4); p.line([(x - .4, y - .5) for x, y in q], GILT, 2.2); p.line([(x - .8, y - .9) for x, y in q[12:]], lit(GILT, .6), .8)
    with obj(s) as p: p.oval(16, 13.4, 6.6, (232, 240, 255), 6.6 * (1 - bl) + .5); bl < .9 and (p.oval(16 + lx, 13.4, 4.8, B1, 4.8 * (1 - bl)), p.oval(16 + lx, 13.4, 4, B2, 4 * (1 - bl)), p.oval(16 + lx, 13.4, 3, B3, 3 * (1 - bl)), p.oval(16 + lx * 1.2, 13.4, 1.7, B0, 1.9 * (1 - bl)), p.oval(15.2 + lx * 1.2, 12.4, .9, W, .9 * (1 - bl)))
    
    if f % 4 in (1, 2):
        with obj(s) as p: spark(p, zigzag(*[(20, 5, 27, 11), (25, 18, 21, 27), (6, 17, 11, 27), (5, 10, 11, 5)][f // 4], f, 3, 1.6), 1.9, B3, W)
    with obj(s) as p: p.rect(12, 26, 20.4, 30.6, SKIN, 1.6); [p.line([(12.4, y), (17.4, y)], SKD, .7) for y in (27.6, 29.2)]; p.rect(17.6, 25.4, 20.6, 28.4, SKL, 1)
    return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def tempest(f):                                          # a storm as wide as a town turns round him (0-6), closes in (7-8), goes over everything and flies out (10); where he stands not one hair moves
    r = (10.6, 11, 11, 11, 11, 11, 10.6, 9, 8.4, 10, 14, 18, 22, 8, 9, 10)[f]; h = (.9, 1, 1, 1, 1, 1, 1, 1, 1, 1, .95, .9, .8, .3, .55, .75)[f]; s = sky("Ultimate", RIM, f, (255, 246, 206), (84, 116, 216), (16, 10), 18); n = 8; T = tau * f / F * 2 / n
    cols = [((30, 38, 92), (64, 78, 152), (120, 138, 208)), ((54, 64, 134), (112, 128, 200), (190, 204, 246)), ((112, 118, 188), (212, 218, 246), (255, 252, 240))]
    def half(back):
        for l, (y, R, c) in enumerate(((27, .86, cols[0]), (27 - 8.4 * h, 1, cols[1]), (27 - 17 * h, 1.14, cols[2]))):
            q = [(16 + sin(a) * r * R, y - cos(a) * 3.2, 3.8 + .5 * (i % 2)) for i, a in ((i, T + tau * (i + l * .33) / n) for i in range(n)) if (cos(a) > 0) == back]
            if q:
                with obj(s) as p: puffs(p, q, c)
    half(True)
    with obj(s, False) as p: p.poly([(12.4, 3), (19.6, 3), (24, 28), (8, 28)], (255, 248, 208)); p.poly([(14, 3), (18, 3), (20, 28), (12, 28)], (255, 254, 236))
    px(s.im, MINI, 11, 9, MC); keep, s.im = s.im, Image.new("RGBA", (32, 32)); half(False); front, s.im = s.im, keep; a = np.asarray(front).copy(); a[:23, 10:22] = 0; s.paste(Image.fromarray(a, "RGBA"))
    if f in (2, 5, 8, 9):
        with obj(s) as p: spark(p, {2: [(6, 12), (9, 16), (6, 18), (8, 24)], 5: [(26, 11), (23, 15), (26, 18), (24, 24)], 8: [(9, 10), (6, 16), (9, 18), (6, 26)], 9: [(24, 8), (27, 14), (24, 17), (27, 25)]}[f], 2, GILT, W)
    return done(s)
def serpent(f):                                          # a serpent of storm cloud: it winds up out of the weather, opens its mouth and comes; gold lightning for eyes and tongue, rain under the belly
    T = tau * f / F; k = key(f, (0, 0), (6, 1), (9, 1), (13, 0)); hx, hy = 17.4 + 2.6 * k + .5 * sin(T * 2), 12 + 1.4 * sin(T) + 1.6 * k; s = dusk("Ultimate", f, (255, 232, 190), (104, 104, 200), (24, 12), 24); path = bez((-2, 20), (6, 34), (15, 25.4 + sin(T)), 9) + bez((15, 25.4 + sin(T)), (26, 16), (15, 14.6 + .6 * sin(T + 1)), 9) + bez((13, 14), (7, 11), (hx - 6, hy - 2), 7)[2:]
    with obj(s) as p: [p.line([(x, 24 + (f * 2 + i * 5) % 9), (x - .8, 27 + (f * 2 + i * 5) % 9)], B2, 1.2) for i, x in enumerate((19, 22, 25, 28, 4))]
    with obj(s) as p: puffs(p, [(x, y + .8 * sin(i * .9 - T * 2), 3.4 + 1.9 * i / len(path)) for i, (x, y) in enumerate(path)], ((44, 52, 116), (92, 108, 182), (160, 178, 234)))
    with obj(s, False) as p: puffs(p, [(x - 1.4, y - 3 + .8 * sin(i * .9 - T * 2), 1.6) for i, (x, y) in enumerate(path) if i % 2 and i > 7], ((170, 180, 230), (226, 232, 252), W))
    P = loc(hx, hy, 1.16, .1 + .06 * sin(T * 2)); j = .15 + .55 * k; J = lambda *q: P(*[(-4 + (a + 4) * cos(j) - (b - 1) * sin(j), 1 + (a + 4) * sin(j) + (b - 1) * cos(j)) for a, b in q])
    with obj(s) as p: puffs(p, [(*P((a, b + .5 * sin(T * 2 + a)))[0], r) for a, b, r in ((-6, -5, 3), (-9, -2, 3), (-8, 2.4, 2.8), (-5, 5, 2.4), (-3, -6.4, 2.4))], ((150, 160, 216), (222, 230, 252), W))
    with obj(s) as p: p.poly(J((-5, 1), (3, 1.6), (8, 1.4), (8.4, 3), (3, 5.4), (-4, 5.6)), (92, 108, 182)); p.poly(J((-2, 1.4), (7, 1.5), (3, 3), (-1, 3)), (60, 40, 96)); [p.poly(J((a, 1.8), (a + 1.6, 1.8), (a + .8, -.6)), W) for a in (4, 6.4)]
    if k > .3:
        with obj(s) as p: spark(p, P((0, 2.4), (5, 4.4), (4, 6), (9.4, 7.4)), 1.8, GILT, W)
    with obj(s) as p: p.poly(P((-7, 2), (-7, -3), (-3, -6), (1, -4), (6, -4), (9.4, -1.6), (9, 1), (3, 1.6), (-3, 3)), (118, 136, 208)); p.poly(P((-6.6, -2), (-3, -5.6), (1, -3.6), (6, -3.6), (8.6, -1.8), (2, -1.4), (-3, -2.4)), (206, 216, 250)); [p.poly(P((a, .8), (a + 1.7, .8), (a + .9, 3)), W) for a in (3.4, 6.4)]; p.poly(P((-2.6, -2.8), (1.4, -2.4), (.4, -.2), (-2, -.6)), SHINE); p.oval(*P((7.2, -1.8))[0], .6, B0)
    glow(s, *P((-.8, -1.4))[0], 1.6, (50, 40, 0)); return done(s)
def north_wind(f):                                       # the old north wind from the corner of the map: he draws in air, the red cheeks swell (0-6), the eyes go narrow, and he blows (7-12)
    c = (0, .1, .3, .5, .7, .9, 1, .9, .75, .6, .45, .3, .15, 0, 0, 0)[f]; b = {7: .5, 8: .85, 9: 1, 10: 1, 11: 1, 12: .7, 13: .3}.get(f, 0); s = sky("Ultimate", RIM, f, mix((196, 214, 250), (236, 244, 255), b), (74, 98, 196), (13, 13), 23); j = .5 * (-1) ** f if b == 1 else 0; H0, H1, H2 = (116, 124, 186), (198, 208, 240), W; F0, F1, F2 = (158, 146, 190), (222, 206, 226), (250, 236, 240); x, y = 13.4 + j - 3 * b, 14
    with obj(s) as p: puffs(p, [(x + a, y + d - .3 * c, r) for a, d, r in ((-9.6, -5, 4), (-7, -9, 4), (-1.6, -10.4, 4.6), (4.4, -9, 4), (8.4, -5, 3.6), (-10.4, 1, 4), (-9.6, 7, 4.4), (-5, 11.4, 5), (1, 13, 5), (6.4, 11, 4), (9.6, 0, 3))], (H0, H1, H2))
    with obj(s) as p: p.oval(x, y + 1, 9, F0, 9.6); p.oval(x - .5, y + .4, 8.2, F1, 8.8); p.oval(x - 2, y - 3, 5, F2, 4)
    with obj(s) as p: [p.oval(x + d * 6.4, y + 4.4, 2.8 + 1.5 * c, (206, 84, 108)) for d in (-1, 1)]; [p.oval(x + d * 6.4 - .4, y + 4, 2.1 + 1.4 * c, (246, 128, 134)) for d in (-1, 1)]; [p.oval(x + d * 6.4 - 1, y + 3, .8 + .6 * c, (255, 214, 206)) for d in (-1, 1)]
    e = .3 if b else 1 - .3 * c
    with obj(s, False) as p: [p.oval(x + d * 4.2, y - 1.4, 1.9, K, 1.7 * e + .3) for d in (-1, 1)]; e > .4 and [p.oval(x + d * 4.2 + .4, y - 1.6, 1, B3) for d in (-1, 1)]
    with obj(s) as p: [p.line([(x + d * 1.6, y - 4 + (b > 0)), (x + d * 5, y - 5.6), (x + d * 8.4, y - 4 - .6 * c)], H2 if d < 0 else H1, 2.8) for d in (-1, 1)]
    with obj(s) as p: p.oval(x, y + 2.4, 2.5, F1, 2.9); p.oval(x - .5, y + 1.6, 1.4, F2)
    with obj(s) as p: [puffs(p, [(x + d * (2 + i * 2), y + 6 + i * .8 - .4 * c, 1.9 - i * .3) for i in range(3)], (H1, H2, B3)) for d in (-1, 1)]
    m = (x + 1, y + 9.4)
    if b:
        with obj(s) as p:
            for c_, k in ((B2, 1), (B3, .7), (W, .36)): p.poly([(m[0] - 1.4 * k, m[1] - 1.6 * k), (m[0] + 8 * b, m[1] - 4.6 * k), (m[0] + 20 * b, m[1] - 9 * k + .8 * sin(f * 2)), (m[0] + 20 * b, m[1] + 12 * k), (m[0] + 7 * b, m[1] + 9 * k), (m[0] - 1.4 * k, m[1] + 1.8 * k)], c_)
        dots(s, [(m[0] + (i * 5 + f * 3) % 15, m[1] - 4 + (i * 3) % 9) for i in range(6)], B1)
    with obj(s) as p: p.oval(m[0], m[1], 2 + .5 * c, (120, 52, 88), 1.8 + (.4 if b else 0)); p.oval(m[0], m[1], 1, (60, 24, 60))
    return done(s)


ICONS = [
    ("archon_the_air_makes_room", "The Air Makes Room", "Extra", "Passive. Two temple doors fly open by themselves and the wind walks out.", doors),
    ("archon_older_than_the_roof", "Older Than the Roof", "Extra", "Passive. He comes down past the gable of the old temple on his own mantle.", roof),
    ("archon_pressure_drops", "Pressure Drops", "Extra", "Passive. An old weather glass in a gold sun, the needle hard on the dark side.", glass),
    ("archon_rule_of_the_four_winds", "Rule of the Four Winds", "Unique", "His face under the broken crown, the hair torn one way, then the other. Six passives and seven attacks.", four_winds),
    ("archon_one_column_then_the_next", "One Column, Then the Next", "Unique", "Attack. Marble columns fall against each other in a row.", columns),
    ("archon_it_rains_upwards", "It Rains Upwards", "Unique", "Attack. A foe rises in a giant drop into the cloud, then all of it falls.", upwards),
    ("archon_storm_kept_in_jars", "Storm Kept in Jars", "Unique", "Attack. The painted jar breaks and a small complete storm jumps out.", jar),
    ("archon_rainbow_out_of_turn", "Rainbow Out of Turn", "Unique", "Attack. He slides down a rainbow as solid as a road.", rainbow),
    ("archon_wool_of_the_golden_ram", "Wool of the Golden Ram", "Unique", "Attack. The golden ram, its horns forward, shakes its wool.", ram),
    ("archon_a_windmill_no_hill", "A Windmill, No Hill", "Unique", "Attack. A white windmill turns, and the wind goes in, not out.", mill),
    ("archon_the_lyre_plays_itself", "The Lyre Plays Itself", "Unique", "Attack. A golden lyre, three chords go out as walls of sound.", lyre),
    ("archon_the_first_storm", "The First Storm", "Ultimate", "The Eye of the First Storm in its gold claws looks left, right and at us. Two passives and three attacks.", first_storm),
    ("archon_eye_of_the_tempest", "Eye of the Tempest", "Ultimate", "Attack, the big one. A storm as wide as a town turns round him, he stands in one beam of sun.", tempest),
    ("archon_serpent_made_of_weather", "Serpent Made of Weather", "Ultimate", "Attack. A serpent of storm cloud, lightning for eyes and tongue.", serpent),
    ("archon_old_north_wind", "Old North Wind", "Ultimate", "Attack. The old man of the map swells his red cheeks and blows.", north_wind),
]
if __name__ == "__main__": run(HERE, ICONS, "Tempest Archon")
