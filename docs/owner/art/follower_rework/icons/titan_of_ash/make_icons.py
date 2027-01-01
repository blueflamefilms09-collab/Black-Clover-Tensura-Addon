"""Titan of Ash icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "dragonbane_templar"))
from ur_tools import *
RIM, VERD = (196, 160, 112), (112, 176, 150)
S0, S1, S2, S3 = (74, 70, 86), (122, 118, 130), (170, 166, 170), (216, 212, 206)          # old stone
B0, B1, B2, B3 = (100, 62, 42), (164, 106, 56), (216, 156, 80), (250, 214, 142)           # bronze
A0, A1, A2 = (118, 106, 112), (172, 160, 158), (220, 210, 200)                            # ash
GOLD, HOT, RED = (255, 204, 84), (255, 246, 190), (170, 62, 58)
STILL = {"titan_last_watch_of_the_city": 6, "titan_the_hand_says_no": 8, "titan_ram_for_the_gate": 6, "titan_one_foot_of_the_colossus": 5, "titan_hourglass_of_ash": 4, "titan_drawbridge_up": 8, "titan_a_statue_falls_over": 4, "titan_masks_of_the_old_theatre": 2, "titan_city_under_the_ash": 7, "titan_the_walls_remember": 7, "titan_the_aqueduct_comes_down": 3, "titan_the_buried_head_speaks": 7}
def done(s): return finish(s, VERD)
def haze(kind, f=0, hi=(255, 236, 190), lo=(168, 130, 126), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)          # low sun through ash
def grey(kind, f=0, hi=(232, 226, 222), lo=(122, 124, 150), mid=(16, 10), R=21): return sky(kind, RIM, f, hi, lo, mid, R)
def snowash(s, f, n=16, c=A2, seed=3): R = random.Random(seed); dots(s, [(4 + (R.uniform(0, 24) + 1.4 * sin(tau * f / F + i)) % 24, 4 + (R.uniform(0, 24) + 24 * f / F * (1 + i % 2)) % 24) for i in range(n)], c)
def block(p, pts, c, l=.35): p.poly(pts, c); p.line([pts[0], pts[1]], lit(c, l), 1.1)                 # one cut stone with a light upper edge
def cracks(p, *ls, w=1.3): [(p.line(q, (226, 128, 48), w), p.line(q, HOT, w * .45)) for q in ls]
FACE = ["...N....NN....N....", "..NNn..NNNn..NNn.N.", "N.NNn.NNNNn.NNNnNNn", "NnNNnnNNNNnnNNNnNNn", "NnNNnnNNNNnnNNNnNNn", "bBCBBBBBCBBBBBCBBbb", "SHHHHHHSSSSSssssssd", "SHHHHHHHHSssssssssd", "SkkkkkkHSSskkkkkkkd", "SkKYYKkHSSskKYYKksd", "SSkkkkSHSSssSkkkssd", "SHSSSSHHSSssSSSsssd", "LLLMMMMHHSsMMMmmmmm", "LMMMMMMMMMMMMMmMMmm", "LMMmkkkkkkkkkkkmMMm", ".LMMmMMMmMMMmMMmMm.", ".LMMmMMMmMMMmMMmMm.", "..LMmMMMmMMMmMMmm..", "..LMmMMMmMMMmMmm...", "...MmMMMmMMMmMm....", "....mMMMmMMMmm.....", ".....MMMmMMm......."]
FC = {"N": S1, "n": S0, "B": B2, "b": B1, "C": B3, "S": S2, "s": S1, "d": S0, "H": S3, "k": S0, "K": (40, 34, 48), "Y": GOLD, "L": (240, 236, 228), "M": (204, 198, 194), "m": (150, 144, 150)}
MINI = ["..nNnNNn..", ".NNNnNNNn.", ".bBCBCBbb.", ".SSSSSSsd.", ".SkkSskkd.", ".SYYSsYYd.", ".MMMMMMmm.", ".MMMMMmmm.", "SMMMMMmmsd", "SSMMMmmssd", "SSrMMmrssd", ".SSrrrsss.", ".SSSSssss.", ".SS...sss."]


# ---------------------------------------------------------------- Extra: still
def not_mind(f):                                         # a forearm of stone in a bronze bracer, held up; the best sword of the day breaks on it
    s = haze("Extra", mid=(12, 10)); Q = loc(1.2, 3.4, 1.0, .0)
    with obj(s) as p: p.poly([(11, 31), (9, 22), (17, 19), (21, 31)], S1); p.poly([(11, 31), (9, 22), (13, 20.6), (15.6, 31)], S2)
    with obj(s) as p: p.poly([(8, 23), (18, 20.4), (20.6, 28), (10, 31)], B1); p.poly([(8, 23), (13.6, 21.6), (15.4, 29.6), (10, 31)], B2); p.line([(8.2, 23.4), (18, 20.8)], B3, 1.4); p.oval(14, 25.6, 1.8, VERD)
    with obj(s) as p: p.poly([(4.6, 11), (6, 6.4), (10, 4.4), (15.4, 5), (18.6, 8.6), (18.8, 15), (17.4, 20), (9, 22), (5.6, 18)], S1); p.poly([(5, 11), (6.4, 6.8), (10, 5), (13.6, 5.2), (13, 12), (12, 20.4), (9, 21.4), (6, 17.6)], S2); [p.line([(x, y), (x + .8, y + 6)], S0, 1.1) for x, y in ((8.4, 5.2), (11.8, 4.8), (15, 5.4))]; p.poly([(5, 13), (11.4, 11.4), (13, 14), (6, 17)], S3); cracks(p, [(18.4, 10), (15.4, 12.6), (17.4, 15), (15, 18)], w=1.7)
    with obj(s) as p: p.poly([(31, 7), (31, 15), (21.6, 14.4), (23.4, 12), (21, 10.4), (23, 8)], (206, 214, 234)); p.poly([(31, 7), (31, 10.6), (22, 10.6), (23, 8)], W)
    with obj(s) as p: p.poly(loc(23.4, 24, 1, .9)((-4.4, -2.6), (5.6, 0), (-3, 2.6), (-2, 0)), (206, 214, 234)); p.poly(loc(23.4, 24, 1, .9)((-4, -2.2), (5.2, 0), (-2, 0)), W)
    with obj(s) as p: p.star(20, 11, 4.4, GOLD, n=8, inner=.45); p.oval(20, 11, 1.4, W)
    return done(s)
def warm(f):                                             # under the grey ash it is still warm: gold light in the cracks, and one green shoot that believes it
    s = grey("Extra", hi=(236, 226, 220), lo=(146, 136, 158), mid=(16, 14))
    with obj(s) as p: p.poly([(1, 31), (3, 25), (8, 20), (13, 18), (19, 18), (24, 20), (29, 25), (31, 31)], A0); p.poly([(2, 30), (4, 25), (8.4, 20.8), (13, 18.8), (18, 18.8), (20, 22), (13, 25), (8, 31)], A1); p.poly([(5, 24.4), (9, 21), (13, 19), (17, 19.4), (12, 21.4)], A2)
    with obj(s, False) as p: [(p.line(q, (214, 104, 40), 2.4), p.line(q, GOLD, 1.5), p.line(q, HOT, .7)) for q in ([(16, 19), (15, 22.6), (18, 25), (16.4, 30)], [(15, 22.6), (10, 25), (8, 29)], [(18, 25), (23, 25.4), (26, 29)])]
    glow(s, 16, 23, 8, (60, 30, 6)); s.bake()
    with obj(s) as p: p.line(bez((16, 20), (15, 15), (16.4, 11), 8), (70, 130, 62), 2.2)
    for v, c in ((-1, ((44, 110, 62), (104, 184, 80), (176, 230, 120))), (1, ((36, 92, 58), (76, 154, 70), (130, 204, 94)))):
        with obj(s) as p: P = loc(16.2, 12, 1, 0, v); p.poly(P((0, 0), (1.6, -5), (6, -7.6), (10, -7), (9.4, -2.4), (5.4, 1)), c[0]); p.poly(P((.6, -.6), (2, -4.6), (6, -6.8), (9.4, -6.4)), c[2]); p.poly(P((.6, -.6), (9.4, -6.4), (8.6, -2.8), (5.2, .2)), c[1])
    return done(s)
def winters(f):                                          # his crown of broken rock: snow on the points, fire round the bronze hoop, and he feels neither
    s = sky("Extra", RIM, 0, (255, 206, 130), (112, 132, 188), (16, 27), 19)
    for x, h, w in ():
        with obj(s) as p: flame(p, x, 31, h, w, x * .13, ((220, 74, 40), (252, 156, 52), (255, 232, 130)))
    for x, y, w, a in ((7, 9, 5, -.2), (25, 9.4, 5, .2), (11.4, 6, 5.4, -.08), (20.8, 6.6, 5.4, .1), (16, 3.6, 6.4, 0)):
        P = loc(x, y, 1, a); H = 21 - y
        with obj(s) as p: p.poly(P((-w / 2, 4), (-1, 0), (w / 2, 3), (w / 2, H), (-w / 2, H)), S1); p.poly(P((-w / 2, 4), (-1, 0), (0, 4), (-.4, H), (-w / 2, H)), S2); p.line(P((.6, 9), (1.8, 12), (.8, 15)), S0, .9)
        with obj(s) as p: p.poly(P((-w / 2 - .6, 5.4), (-w / 2, 2.6), (-1, -1), (1.4, .4), (w / 2 + .6, 3), (w / 2 + .4, 6), (1.4, 4.6), (0, 6.4), (-1.4, 5)), W); p.poly(P((1, 2), (w / 2 + .6, 3), (w / 2 + .4, 6), (1.4, 4.6)), (190, 208, 240))
    with obj(s) as p: p.poly([(3, 17), (29, 17), (28, 23), (4, 23)], B1); p.poly([(3, 17), (29, 17), (28.8, 18.6), (3.2, 18.6)], B3); p.poly([(3.2, 18.6), (16, 18.6), (16, 22), (4, 22)], B2); [p.oval(x, 20.2, 1.5, VERD if x != 16 else GOLD) for x in (8, 16, 24)]
    for x, h, w in ((5, 8, 6), (27, 8, 6), (10.4, 9.4, 7), (21.6, 9.4, 7), (16, 8.4, 7)):
        with obj(s) as p: flame(p, x, 31.4, h, w, x * .13, ((220, 74, 40), (252, 156, 52), (255, 232, 130)))
    return done(s)


# ---------------------------------------------------------------- Unique row
def last_watch(f):                                       # the last watchman: the stone face sleeps, the eyes light up, he looks left and right over a city that is no longer there; ash falls
    T = tau * f / F; o = key(f, (0, 0), (4, 1), (12, 1), (15, 0)); lx = -1 if 6 <= f <= 8 else 1 if 9 <= f <= 11 else 0; s = haze("Unique", f, mix((226, 206, 180), (255, 236, 184), o), mix((140, 118, 128), (196, 132, 100), o)); snowash(s, f, 14, (255, 246, 232), 5)
    with obj(s) as p: p.poly([(1, 31), (3, 24), (10, 21), (22, 21), (29, 24), (31, 31)], S0); p.poly([(1, 31), (3, 24), (10, 21), (14, 31)], S1); [p.oval(x, 26.6, 2.8, B1) for x in (5.4, 26.6)]; [p.oval(x, 26.6, 1.5, B3) for x in (5.4, 26.6)]
    r = list(FACE); r[9] = "SkkkkkkHSSskkkkkksd" if o < .2 else {0: r[9], -1: "SkYYKKkHSSskYYKKksd", 1: "SkKKYYkHSSskKKYYksd"}[lx]; y = 5 + (o < .5); px(s.im, r, 7, y, {**FC, "Y": mix((206, 132, 56), (255, 250, 206), o), "k": (66, 58, 74)})
    if o > .5: d = ImageDraw.Draw(s.im); [d.point((7 + x + lx + (1 if x < 9 else 0) * 0, y + 8), fill=GOLD + (255,)) for x in (3, 4, 13, 14)]
    return done(s)
# ---------------------------------------------------------------- the seven attacks of the wheel
def says_no(f):                                          # a hand of stone, flat, as large as a door: it comes out of the ash, halts right before you (5), pushes once (7), the lines in the palm glow, and sinks
    h = key(f, (0, .3), (4, 1), (12, 1), (15, .34)); k = key(f, (4, 1), (6, 1), (7, 1.16), (9, 1.1), (12, 1)); g = max(0, min(1, (f - 4) / 3)) if f < 12 else (15 - f) / 4; s = haze("Unique", f, (255, 238, 196), (182, 138, 120), (16, 14)); y = 30 + 22 * (1 - h); P = loc(13.4, y, k, 0)
    if f in (7, 8, 9):
        with obj(s, False) as p: R = 12 + (f - 7) * 3; p.d.ellipse([(15 - R) * Z, (16 - R) * Z, (15 + R) * Z, (16 + R) * Z], outline=(255, 250, 226) + (255,), width=round(1.4 * Z))
    with obj(s) as p: p.poly(P((5, -3), (9, -8), (12, -13), (14.4, -13.6), (15, -11), (13, -5), (8, 1)), S1); p.poly(P((6, -5), (9.4, -8.6), (12.4, -12.8), (14, -12.8), (11.4, -7)), S2)
    for i, (x, t, w, a) in enumerate(((-5.4, -21, 1.9, -.12), (-1.6, -24, 2, -.03), (2.4, -23.4, 2, .05), (6.2, -20.4, 1.8, .13))):
        Q = loc(*P((x, -11))[0], k, a); L = -t - 11
        with obj(s) as p: p.poly(Q((-w, 2), (-w, -L + 1.4), (-w * .5, -L), (w * .5, -L), (w, -L + 1.4), (w, 2)), S1); p.poly(Q((-w, 2), (-w, -L + 1.4), (-w * .5, -L), (.2, -L), (.4, 2)), S2); [p.line(Q((-w, -L * u), (w, -L * u)), S0, .9) for u in (.38, .72)]
    with obj(s) as p: p.poly(P((-7.6, -12), (8.2, -12), (8.8, -5), (6.6, 1), (-5.6, 1), (-8, -5)), S1); p.poly(P((-7.6, -12), (4, -12), (4.6, -5), (2, 1), (-5.6, 1), (-8, -5)), S2); p.poly(P((-6.8, -11.2), (-1, -11.2), (-4, -7), (-7, -6)), S3)
    q = [P((-7, -7.6), (-2, -6.4), (3, -8.4), (7.4, -8)), P((-3, -10.6), (-4.4, -5), (-1, .4)), P((2, -5), (4.6, -2.6), (5, .2))]
    with obj(s, False) as p: [p.line(z, mix(S0, (240, 140, 46), g), 1.9) for z in q]; g > .3 and [p.line(z, mix(S1, HOT, g), 1) for z in q]
    with obj(s) as p: p.poly(P((-8.4, -.6), (9, -.6), (9.4, 4), (-9, 4)), B1); p.line(P((-8.4, 0), (9, 0)), B3, 1.4)
    with obj(s) as p: puffs(p, [(x, 30.8, 2.6 + .5 * (i % 2)) for i, x in enumerate((5, 10, 16, 22, 27))], (A0, A1, A2))
    return done(s)
def battering(f):                                        # a battering ram hangs in its frame, the head a fist of bronze as large as an ox; it swings back (4), comes, and knocks (7), and a second time (12)
    x = (0, 1.6, 3.4, 5, 5.6, 4, 0, -2.6, -2.2, 1, 4, 2, -2.4, -2, -1, -.4)[f]; hit = f in (7, 8, 12); j = .6 * (-1) ** f if hit else 0; s = haze("Unique", f, (255, 236, 194), (186, 136, 116), (22, 10)); ground(s, 27, A1, A0); w = -1.6 if hit else 0
    with obj(s) as p: p.rect(0 + w, 3, 6.4 + w, 29, S1); [p.rect(0 + w, 4 + i * 6, 5.8 + w, 9 + i * 6, S2 if i % 2 else S3, .6) for i in range(5)]
    cy = 16.6 - abs(x) * .16
    with obj(s) as p: p.line([(25, 3), (30, 29)], B0, 2.6); p.line([(25, 3), (20, 28)], (154, 108, 80), 2.6)
    with obj(s) as p: p.line([(25, 4), (23 + x, cy)], (240, 226, 196), 1.3)
    with obj(s) as p: p.rect(17 + x, cy - 3, 36 + x, cy + 3.4, (126, 84, 66)); p.rect(17 + x, cy - 3, 36 + x, cy - .8, (196, 146, 104)); [p.rect(a + x, cy - 3.6, a + 1.8 + x, cy + 4, GOLD) for a in (20.4, 27)]
    X = 13 + x + j
    with obj(s) as p: p.rect(X - 5.8, cy - 7.4, X + 5.4, cy + 7.4, B1, 2.6); p.rect(X - 5.6, cy - 7.2, X + 3, cy + 5, B2, 2.4); p.poly([(X - 3.4, cy - 7), (X + 4, cy - 7), (X + 1.6, cy - 4.2), (X - 3.6, cy - 4.2)], B3); [p.line([(X - 5.8, cy + a), (X + 1.4, cy + a)], B0, 1.2) for a in (-3.4, 0, 3.4)]; p.oval(X - 4.4, cy - 5.4, 1, W)
    with obj(s) as p: p.poly([(X + .6, cy - 4), (X + 5, cy - 4.6), (X + 5.4, cy + 1.4), (X + .4, cy + 2.8), (X - 3, cy + 2)], B1); p.poly([(X + .8, cy - 3.6), (X + 4, cy - 4), (X + 3, cy), (X - 2, cy + 1.2)], B3)
    if hit:
        with obj(s) as p: [p.poly([(6, cy + a * .4), (7 + 1.4 * (f != 8), cy + a), (6.4, cy + a * .7)], W) for a in (-12, 12)]; p.line([(5.4, cy - 7), (3.6, cy - 10)], K, 1); p.line([(4, cy + 1), (2, cy + 4), (4, cy + 8)], K, 1)
        with obj(s) as p: chunks(p, 4, 6, 7, cy - 6, .3 + .25 * (f % 5), S3, 1.9, 6, 7)
    return done(s)
def colossus(f):                                         # nothing of it but one foot: it steps down out of the clouds (0-4), the ground rings, it stands, and goes on to where its other foot is (13)
    y = (-22, -13, -4, 0, 0, 0, 0, 0, 0, 0, 0, -.6, -3, -10, -18, -25)[f]; n = f - 3; hit = 0 <= n <= 4; j = .8 * (-1) ** f if 0 <= n <= 1 else 0; s = haze("Unique", f, (255, 238, 200), (186, 142, 124), (10, 10)); ground(s, 27, A1, A0); P = loc(18, 28.4 + y + j, .8)
    if f < 3 or f == 15: s.paste(foe(12, 28, (214, 96, 96), arms=(2.6, 2.6)))
    with obj(s) as p: p.poly(P((-1, -12), (-1.4, -34), (10.6, -34), (11.4, -12), (12.4, -2), (-1, -2)), S1); p.poly(P((-1, -12), (-1.4, -34), (5.4, -34), (5, -12), (0, -6)), S2); p.poly(P((-.8, -13), (-1, -34), (1.6, -34), (1.6, -13)), S3); p.line(P((8, -28), (6.6, -24), (8.6, -20)), S0, 1)
    with obj(s) as p: p.poly(P((-14, -3), (-14, -6), (-9, -9), (-3, -13), (2, -15), (10, -14), (12.6, -8), (12.6, -3)), S1); p.poly(P((-14, -3), (-14, -6), (-9, -9), (-3, -13), (2, -14.6), (-1, -7), (-6, -3)), S2)
    with obj(s) as p: [(p.oval(*P((-13 + i * 2.7, -4.8 - .3 * i))[0], 1.7, S1, 2.2), p.oval(*P((-13.4 + i * 2.7, -5.2 - .3 * i))[0], 1.2, S3, 1.7)) for i in range(3, -1, -1)]
    with obj(s) as p: p.poly(P((-4, -12.6), (0, -14.6), (-1, -2), (-5.4, -2)), B2); p.line(P((-3.4, -12.6), (-5, -2.4)), B3, 1); p.poly(P((-2, -20), (11.6, -20), (11.6, -16), (-2, -16)), B2); p.line(P((-2, -19.6), (11.6, -19.6)), B3, 1.1); p.oval(*P((0, -17.6))[0], 1.9, VERD); p.poly(P((6, -16), (9, -16), (13, -4), (10, -3)), B1)
    with obj(s) as p: p.poly(P((-15.4, -3), (13.4, -3), (13.4, .8), (-15.4, .8)), B1); p.line(P((-15, -2.6), (13, -2.6)), B3, 1.1)
    if hit:
        with obj(s) as p: puffs(p, [(16 + v * (8 + n * 1.6 + i * 2.4), 28 - i * 1.4 - n * .4, 3.4 - n * .4) for v in (-1, 1) for i in range(3)], (A0, A1, A2))
    return done(s)
def hourglass(f):                                        # an hourglass as tall as a man, not sand in it but ash, glowing as it falls; when it is empty it turns over (12-15)
    u = min(1, f / 11); r = {12: .5, 13: 1.4, 14: 2.4, 15: 3.0}.get(f, 0); P = loc(16, 16, 1, r); s = haze("Unique", f, (255, 234, 192), (166, 122, 124), (16, 16), 18); ash_, em = (150, 134, 136), (255, 170, 70)
    with obj(s) as p: [p.line(P((v * 8, -10), (v * 8, 10)), B1 if v > 0 else B2, 2) for v in (-1, 1)]
    with obj(s) as p: p.poly(P((-6.4, -10), (6.4, -10), (6, -5), (1.2, 0), (6, 5), (6.4, 10), (-6.4, 10), (-6, 5), (-1.2, 0), (-6, -5)), (206, 226, 232)); 
    with obj(s, False) as p:
        if u < 1: a = -9.4 + 7 * u; w = 5.6 if a < -5 else 5.6 * (-a / 5); p.poly(P((-w, a), (0, a + 1), (w, a), (min(5.4, w), max(a, -4.8)), (.6, 0), (-.6, 0), (-min(5.4, w), max(a, -4.8))), ash_); p.poly(P((-w, a), (0, a + 1), (w, a), (w * .8, a + 1.4), (0, a + 2.4), (-w * .8, a + 1.4)), A2); p.line(P((0, -2), (0, 9)), em, 1.2); p.line(P((0, -1), (0, 7)), HOT, .6)
        b = 9.6 - 7 * u; p.poly(P((-5.8, 9.6), (-5.6, min(9, b + 3)), (0, b), (5.6, min(9, b + 3)), (5.8, 9.6)), ash_); p.poly(P((-4, min(9.4, b + 2.4)), (0, b), (4, min(9.4, b + 2.4)), (0, b + 2.6)), em if u < 1 else A2); p.line(P((-4.6, -9), (-4.4, -5.6)), W, 1.1); p.line(P((-4.4, 5.4), (-4.8, 8)), W, 1.1)
    with obj(s) as p: [(p.poly(P((-10.4, v * 9.6), (10.4, v * 9.6), (10, v * 13), (-10, v * 13)), B1), p.line(P((-10, v * 10.4), (10, v * 10.4)), B3, 1.4), p.oval(*P((0, v * 11.6))[0], 1.3, VERD)) for v in (-1, 1)]
    if u < 1: glow(s, *P((0, 6))[0], 3, (50, 26, 0))
    return done(s)
def drawbridge(f):                                       # two thick towers, and between them the bridge comes up on its chains (3-8) and stands like a door; it falls down again with a bang (12)
    h = key(f, (0, 0), (2, 0), (8, 1), (11, 1), (12, .3), (13, 0)); s = haze("Unique", f, (255, 236, 190), (150, 134, 170), (16, 12)); L_ = h > .8; top = 28 - 20 * h
    with obj(s) as p: p.rect(8, 7, 24, 29, S1); p.poly([(10.4, 29), (10.4, 14), (13, 10.6), (19, 10.6), (21.6, 14), (21.6, 29)], (70, 50, 64)); p.poly([(12, 29), (12, 16), (20, 16), (20, 29)], (112, 78, 74) if not L_ else K)
    if h < .75: s.paste(foe(16, 27, (214, 96, 96)), 0, 0, .9) if h < .4 else None
    with obj(s) as p: q = [(9.6 - 3 * (1 - h), 29.4), (22.4 + 3 * (1 - h), 29.4), (21.8 + 1.4 * (1 - h), min(27.6, top)), (10.2 - 1.4 * (1 - h), min(27.6, top))]; p.poly(q, (138, 90, 62)); [p.line([(q[0][0] + (q[1][0] - q[0][0]) * u, 29.4), (q[3][0] + (q[2][0] - q[3][0]) * u, q[3][1])], (196, 140, 92), 1.2) for u in (.14, .4, .66, .9)]; h > .3 and [p.line([(q[3][0], q[3][1] + a), (q[2][0], q[2][1] + a)], B1, 1.4) for a in (3, 14) if q[3][1] + a < 28]; h > .6 and p.oval(16, q[3][1] + 8.6, 2, GOLD)
    for v in (-1, 1):
        x = 16 + v * 9.6
        with obj(s) as p: p.line([(16 + v * 5.4, 9), (16 + v * (5.6 + 1.4 * (1 - h)), min(27, top + 1))], B3, 1.4)
        with obj(s) as p: p.rect(x - 4.4, 8, x + 4.4, 30, S1); p.rect(x - 4.4, 8, x + .4, 30, S2); p.rect(x - 3.8, 9, x - 2.4, 29, S3); [p.line([(x - 4.4, y), (x + 4.4, y)], S0, .7) for y in (16, 24)]
        with obj(s) as p: p.rect(x - 5.4, 6, x + 5.4, 9.8, S2); [p.rect(x - 5.4 + i * 3.9, 3, x - 2.4 + i * 3.9, 7, S3 if i < 2 else S2) for i in range(3)]
        with obj(s) as p: p.rect(x - 1.3, 12.4, x + 1.3, 17, mix(K, HOT, 1 if L_ else .12), 1)
        if L_: glow(s, x, 14.6, 2.4, (60, 40, 6))
    if f in (13, 14):
        with obj(s) as p: puffs(p, [(16 + v * (5 + 2 * i + (f - 13) * 2), 28 - i, 2.8 - (f - 13) * .8) for v in (-1, 1) for i in range(2)], (A0, A1, A2))
    return done(s)
def statue(f):                                           # a statue on its pedestal, twice as large as life, has had enough: it leans (3), falls stiff as a board (6) and breaks into ash (8)
    a = (0, 0, .06, .16, .32, .56, .9, 1.3, 1.5)[f] if f < 9 else 0; up = {12: 22, 13: 12, 14: 4, 15: 1}.get(f, 0); d = {8: .5, 9: 1, 10: .9, 11: .6, 12: .4, 13: .2}.get(f, 0); s = haze("Unique", f, (255, 236, 194), (176, 140, 132), (18, 10)); ground(s, 27, A1, A0); vis = f < 9 or f > 11; V0, V1, V2 = (54, 98, 92), (100, 158, 138), (172, 218, 190)
    if f < 7: s.paste(foe(24.4, 28, (214, 96, 96), arms=(2.6, 2.6) if a > .1 else (1.2, 1.4)), 0, 0)
    if vis:
        L = Lay(); X, Y = 11, 23 + up
        with obj(L) as p: p.poly([(X - 4, Y), (X + 4, Y), (X + 3.4, Y - 9), (X + 4.6, Y - 13), (X - 4.6, Y - 13), (X - 3.4, Y - 9)], V1); p.poly([(X - 4, Y), (X - .6, Y), (X - .4, Y - 13), (X - 4.6, Y - 13), (X - 3.4, Y - 9)], V2); [p.line([(X + i, Y - .6), (X + i * .7, Y - 8)], V0, .9) for i in (-1, 1.6)]; p.poly([(X - 4.6, Y - 13), (X + 4.6, Y - 13), (X + 3.4, Y - 7), (X - 1, Y - 9)], V0)
        with obj(L) as p: p.line([(X + 4, Y - 12), (X + 6.4, Y - 9), (X + 4.6, Y - 6)], V1, 2.6)
        with obj(L) as p: p.line([(X - 4, Y - 12), (X - 6.6, Y - 15), (X - 5.6, Y - 19.4)], V2, 2.6); p.oval(X - 5.6, Y - 20, 1.6, V2)
        with obj(L) as p: p.oval(X, Y - 16.4, 3.4, V1, 3.8); p.oval(X - .6, Y - 16.8, 2.6, V2, 3); p.poly([(X - 3.8, Y - 17), (X - 3, Y - 21), (X + 3, Y - 21), (X + 3.8, Y - 17), (X, Y - 18.6)], B2)
        with obj(L, False) as p: p.oval(X - 1.4, Y - 16.4, .6, V0); p.oval(X + 1.2, Y - 16.4, .6, V0)
        s.paste(turn(L.im, -a * 180 / pi, 15.6, 23) if a else L.im)
    with obj(s) as p: p.rect(4.6, 24, 17.4, 30, S1); p.rect(4.6, 24, 17.4, 26, S3); p.rect(5, 26, 10, 29.6, S2)
    if d:
        with obj(s) as p: puffs(p, [(x, 27 - 5 * d * (1 if i % 2 else .6), 2 + 3 * d) for i, x in enumerate((13, 18, 23, 27))], (A0, A1, A2))
        if 8 <= f <= 10:
            with obj(s) as p: chunks(p, 4, 7, 22, 23, (f - 7) / 5, V1, 2.2, 9, 8)
    return done(s)
def masks(f):                                            # one great theatre mask, and it cannot keep one face: it laughs, it turns, it weeps, it turns, it stares with its mouth open
    k, w = [(0, 1), (0, 1), (0, 1), (0, 1), (0, .35), (1, .35), (1, 1), (1, 1), (1, 1), (1, .35), (2, .35), (2, 1), (2, 1), (2, 1), (2, .35), (0, .35)][f]; y = .7 * sin(tau * f / F * 2); s = sky("Unique", RIM, f, (255, 220, 170), (150, 66, 70), (16, 15), 21); C = [(B0, B1, B2, B3), ((54, 78, 92), (92, 134, 142), (150, 196, 190), (214, 238, 222)), ((110, 90, 84), (182, 166, 150), (232, 222, 200), (255, 252, 238))][k]; X = lambda *q: [(16 + a * w, 15.4 + y + b) for a, b in q]
    with obj(s) as p: [p.poly([(16 + v * 15, 2), (16 + v * 10, 2), (16 + v * 12.4, 12), (16 + v * 10.6, 24), (16 + v * 15, 30)], RED if v < 0 else dim(RED, .25)) for v in (-1, 1)]
    with obj(s) as p: [p.poly(X((v * 8, 2), (v * 11.4, 8), (v * 10, 15), (v * 7, 9)), (206, 60, 62)) for v in (-1, 1)]
    with obj(s) as p: q = [(-9, -8), (-6, -11), (0, -12), (6, -11), (9, -8), (9.6, -1), (7.6, 6), (3.4, 10.6), (0, 11.6), (-3.4, 10.6), (-7.6, 6), (-9.6, -1)]; p.poly(X(*q), C[1]); p.poly(X(*[(a * .86 - .7, b * .88 - .4) for a, b in q]), C[2]); p.poly(X((-7, -8), (-2, -10), (4, -9.6), (0, -7), (-6, -4)), C[3]); p.poly(X((-1.2, -3), (1.2, -3), (1.8, 2), (-1.8, 2)), C[3]); [p.oval(*X((a, -10.6 + abs(a) * .2))[0], 1.7 * max(w, .5), C[1]) for a in (-7, -3.5, 0, 3.5, 7)]
    if w == 1:
        with obj(s, False) as p:
            D = (44, 22, 34)
            if k == 0: [p.poly(X((v * 2, -2.4), (v * 4.6, -5.4), (v * 7.4, -2.6), (v * 4.6, -3.6)), D) for v in (-1, 1)]; p.poly(X((-6.6, 2.4), (-3, 3.6), (3, 3.6), (6.6, 2.4), (4.6, 7), (0, 9), (-4.6, 7)), D); p.poly(X((-4.4, 3.8), (4.4, 3.8), (3.6, 5), (-3.6, 5)), W); [p.line(X((v * 2.4, -6.6), (v * 5, -8), (v * 7.4, -6)), C[0], 1.2) for v in (-1, 1)]
            if k == 1: [p.poly(X((v * 1.8, -3.6), (v * 7, -1.6), (v * 6, .6), (v * 3, -.6)), D) for v in (-1, 1)]; p.poly(X((-5.4, 9), (-3.6, 5), (0, 3.8), (3.6, 5), (5.4, 9), (2, 6.8), (-2, 6.8)), D); [p.line(X((v * 1.6, -7.4), (v * 7.4, -4.6)), C[0], 1.3) for v in (-1, 1)]; [p.oval(*X((v * 4.8, 2.4 + (f - 6) * 1.6))[0], 1.1, (120, 200, 255), 1.7) for v in (-1, 1)]
            if k == 2: [p.oval(*X((v * 4.2, -2.4))[0], 2.4, D, 2.7) for v in (-1, 1)]; [p.oval(*X((v * 4.2, -2.4))[0], .9, GOLD) for v in (-1, 1)]; p.oval(*X((0, 6))[0], 2.6, D, 3.4); [p.line(X((v * 2, -7), (v * 4.6, -8), (v * 7, -6.4)), C[0], 1.2) for v in (-1, 1)]
    return done(s)


# ---------------------------------------------------------------- Ultimate row
def city(f):                                             # Ashen Keep, his shield, is the city: the lights come on one after another, the portcullis goes up, ash falls on it and it stands
    T = tau * f / F; s = sky("Ultimate", RIM, f, (255, 236, 184), (142, 98, 116), (16, 14), 20); rays(s, 16, 15, 20, -T / 9, 9, (255, 246, 206), .35); on = lambda i: 1 if (1 + i) <= f <= (11 + i * .6) else .08; g = key(f, (3, 0), (6, 1), (11, 1), (14, 0)); C0, C1, C2, C3 = B0, B1, B2, B3
    with obj(s) as p: p.poly([(2, 31), (4, 26), (28, 26), (30, 31)], A1)
    with obj(s) as p: p.poly([(8, 10), (24, 10), (24.6, 28), (16, 30), (7.4, 28)], C1); p.poly([(8, 10), (15, 10), (14, 29.4), (7.4, 28)], C2); p.poly([(8.6, 10), (10.6, 10), (10, 28), (8, 27.4)], C3)
    with obj(s) as p: p.rect(5.6, 9, 26.4, 12.4, C1); p.rect(5.8, 9, 26, 10.2, C3); p.rect(5.8, 10.2, 17, 12, C2); [(p.rect(5.6 + i * 5.7, 5, 9.4 + i * 5.7, 9.4, C2 if i > 1 else C3), p.rect(8 + i * 5.7, 5.6, 9.4 + i * 5.7, 9, C1)) for i in range(4)]
    with obj(s) as p: p.oval(16, 16.4, 3.9, C0); p.oval(16, 16.4, 3, mix(K, GOLD, on(1))); [p.line([(16, 16.4), (16 + 3 * cos(q), 16.4 + 3 * sin(q))], C1, .9) for q in (T / 4 + pi / 2 * j for j in range(4))]; p.oval(16, 16.4, .9, C3)
    for i, (x, y) in enumerate(((10.2, 15.4), (21.8, 15.4), (10, 22.6), (22, 22.6))):
        with obj(s, False) as p: p.rect(x - .9, y - 1.8, x + .9, y + 1.8, C0); p.rect(x - .5, y - 1.6, x + .5, y + 1.6, mix(K, HOT, on(i)))
    with obj(s) as p: p.poly([(12.2, 30), (12.2, 24), (14, 21.8), (18, 21.8), (19.8, 24), (19.8, 30)], (176, 168, 166)); p.poly([(13.2, 30), (13.2, 24.4), (14.6, 22.8), (17.4, 22.8), (18.8, 24.4), (18.8, 30)], mix((60, 40, 50), HOT, g))
    with obj(s, False) as p: e = 30 - 6 * g; [p.line([(x, 23), (x, e)], (100, 80, 84), .8) for x in (14.6, 16, 17.4)]; [p.line([(13.4, y), (18.6, y)], (100, 80, 84), .7) for y in (24.6, 27) if y < e]
    g > .5 and glow(s, 16, 26, 4, (50, 34, 6)); snowash(s, f, 16, (250, 242, 232), 6); return done(s)
def rays(s, x, y, r, a, n, c, k=.35):
    q = s.im.load()
    for Y in range(3, 29):
        for X in range(3, 29):
            if (np.arctan2(Y + .5 - y, X + .5 - x) + a) * n / tau % 1 < .5 and hypot(X + .5 - x, Y + .5 - y) < r: q[X, Y] = mix(q[X, Y][:3], c, k) + (255,)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def walls(f):                                            # a wall with a carved procession as high as a house; the carved soldiers lift their shields, one after another, and step out of the stone in gold light
    s = sky("Ultimate", RIM, f, (255, 238, 186), (176, 126, 110), (16, 4), 24)
    with obj(s) as p: p.rect(1, 6, 31, 31, S0); p.rect(1, 6, 31, 27, (146, 134, 134)); [p.rect(1 + i * 6 + (r % 2) * -3, 7 + r * 5.2, 6.4 + i * 6 + (r % 2) * -3, 11.6 + r * 5.2, (158, 146, 144), .4) for r in range(4) for i in range(6)]
    with obj(s) as p: p.rect(1, 3, 31, 6.6, B1); p.rect(1, 3, 31, 4.6, B3); [p.oval(x, 5.4, 1.2, VERD) for x in (7, 13, 19, 25)]
    for i, x in enumerate((26.4, 5.6, 16)):               # the middle one last and nearest
        u = key(f, (1 + i * 1.6, 0), (4 + i * 1.6, 1), (12, 1), (15, 0)); u *= 1 if i == 2 else .45; k = .86 + (.3 if i == 2 else 0) * u; P = loc(x, 31, k); c = [mix(a, b, u) for a, b in ((S0, B0), (S1, B1), (S2, B2), (S3, B3))]
        if u > .3: 
            with obj(s, False) as p: p.oval(x, 18, 7.6 * k, mix((170, 150, 140), (255, 232, 150), u), 11 * k)
        with obj(s) as p: p.line(P((3.4, -10), (5.4, -26 - 2 * u)), c[0], 1.7); p.poly(P((3.8, -25 - 2 * u), (5.5, -29.4 - 2 * u), (7, -25 - 2 * u)), c[3])
        with obj(s) as p: p.poly(P((-3.6, 0), (3.6, 0), (4.4, -14), (-4.4, -14)), c[1]); p.poly(P((-3.6, 0), (-.6, 0), (-.4, -14), (-4.4, -14)), c[2])
        with obj(s) as p: p.oval(*P((0, -17))[0], 3.2 * k, c[2], 3.6 * k); p.poly(P((-3.6, -17.4), (-2.8, -21), (0, -22), (2.8, -21), (3.6, -17.4), (1, -18.4), (1, -15), (-1, -15), (-1, -18.4)), c[1]); p.poly(P((-1, -21.4), (0, -25), (2.6, -24), (1.4, -21)), mix(S1, (206, 66, 60), u))
        with obj(s, False) as p: [p.oval(*P((v * 1.9, -17))[0], .7 * k, mix(S0, HOT, u)) for v in (-1, 1)]
        y = -5.6 - 4 * u
        with obj(s) as p: p.oval(*P((-1.4, y))[0], 5 * k, c[0]); p.oval(*P((-1.6, y - .2))[0], 4.3 * k, c[2]); p.oval(*P((-1.6, y - .2))[0], 2.7 * k, c[1]); p.star(*P((-1.6, y - .2))[0], 2.6 * k, c[3], n=8, inner=.5)
    if f in (9, 10, 11): small_star(s.im, *((13, 18), (16, 14), (20, 20))[f - 9], W, 7)
    return done(s)
def aqueduct(f):                                         # an aqueduct in two storeys, straight across the field: it breaks at the keystone (4), the halves lean away and fall, the water comes with them (7); then the stones go back up
    s = haze("Ultimate", f, (255, 240, 206), (116, 138, 196), (16, 10)); ground(s, 27, A1, A0); w = key(f, (4, 0), (7, 1), (10, 1), (13, 0)); C, D, E = (228, 204, 168), (170, 136, 118), (255, 242, 212); u = (0, 0, 0, 0, .08, .2, .4, .65, 1, 1, 1, .85, .6, .3, .1, 0)[f]; j = .5 * (-1) ** f if f in (2, 3) else 0
    L = Lay()
    with obj(L) as p:
        p.poly([(1, 7), (31, 7), (31, 31), (1, 31)], C); p.poly([(1, 7), (31, 7), (31, 9.4), (1, 9.4)], (84, 152, 224)); p.line([(1, 7.6), (31, 7.6)], (214, 240, 255), 1.1); p.rect(1, 9.6, 31, 11, E); p.rect(1, 17.4, 31, 19, E); p.line([(1, 19.2), (31, 19.2)], D, .8)
        for x, r, y0, y1 in ((5.6, 2.3, 14, 17.4), (12.4, 2.3, 14, 17.4), (19.6, 2.3, 14, 17.4), (26.4, 2.3, 14, 17.4), (16, 6.6, 27, 32), (1.4, 4.4, 26, 32), (30.6, 4.4, 26, 32)):
            q = lambda g: [(x - r - g, y1)] + [(x - (r + g) * cos(a), y0 - (r + g) * (1 if r < 3 else .92) * sin(a)) for a in (pi * i / 12 for i in range(13))] + [(x + r + g, y1)]
            p.line(q(.5), D, 1.1); p.d.polygon([(a * Z, b * Z) for a, b in q(0)], fill=(0, 0, 0, 0))
        p.poly([(14.8, 19), (17.2, 19), (16.8, 21), (15.2, 21)], E)
    if w:
        with obj(s) as p: p.poly([(16 - 3.6 * w, 6), (16 + 3.6 * w, 6), (16 + 4.6 * w, 30), (16 - 4.6 * w, 30)], (74, 142, 216)); p.poly([(16 - 2 * w, 6), (16 + 1 * w, 6), (16 + .6, 30), (16 - 3.4 * w, 30)], (150, 210, 250)); p.line([(17.6, 8), (18.4, 29)], W, 1)
    if u < 1:
        a = np.asarray(L.im); z = np.array([(y * 7 % 5) - 2 if u else 0 for y in range(32)]); m = np.arange(32)[None, :] < (16 + z)[:, None]
        for left in (True, False):
            h = a.copy(); h[m != left] = 0; v = u * u; s.paste(turn(Image.fromarray(h, "RGBA"), (28 if left else -28) * u ** 1.4, 6 if left else 26, 30), (-5 if left else 5) * v, 20 * v + j)
    if 5 <= f <= 13:
        with obj(s) as p: k = min(1, u * 1.4); chunks(p, 5, 6, 16, 14, k, C, 2.6, 13, 6)
        k = sin((f - 4) / 10 * pi)
        with obj(s) as p: puffs(p, [(x, 29 - k, 1.6 + 2.6 * k) for x in (4, 9, 23, 28)], (A0, A1, A2)); w and puffs(p, [(16 + a * w, 29, 3 * w + .4) for a in (-4, 0, 4)], ((74, 142, 216), (170, 220, 252), W))
    return done(s)
def buried(f):                                           # the head of an old colossus comes up out of the ash as far as the mouth, bigger than a hut: the eyes open (5), the mouth says one word (7), the word rolls over the field in rings
    h = key(f, (0, .1), (4, 1), (12, 1), (15, .12)); e = min(1, max(0, (f - 4) / 2)) if f < 12 else 0; m = {7: .7, 8: 1, 9: .8, 10: 1, 11: .5}.get(f, 0); s = sky("Ultimate", RIM, f, mix((230, 212, 196), (255, 236, 176), e), mix((130, 112, 134), (176, 104, 88), e), (16, 14), 21); y = 15 + 18 * (1 - h) + (.5 * (-1) ** f if m else 0); C0, C1, C2, C3 = (110, 98, 108), (164, 150, 148), (210, 198, 186), (246, 238, 220); P = loc(16, y, 1, -.1)
    if m:
        for k in (0, 1):
            R = (f - 6) * 3 + 9 + k * 5
            if R < 24:
                with obj(s, False) as p: p.d.ellipse([(16 - R) * Z, (y + 7 - R) * Z, (16 + R) * Z, (y + 7 + R) * Z], outline=(255, 246, 200) + (255,), width=round(1.5 * Z))
    with obj(s) as p: p.poly(P((-9.6, -6), (-6, -11), (0, -12.4), (6, -11), (9.6, -6), (10, 3), (8, 11), (3, 15), (-3, 15), (-8, 11), (-10, 3)), C1); p.poly(P((-9, -5), (-5.6, -10), (0, -11.4), (3, -8), (2, 2), (1, 14), (-3, 14), (-7.4, 10.4), (-9.4, 3)), C2); p.poly(P((7, -2), (9.6, -5), (9.8, 3), (7.6, 10.6), (5, 12)), C0)
    with obj(s) as p: puffs(p, [(*P((9.8 * sin(a), -4.4 - 7.4 * cos(a)))[0], 2.9) for a in (-1.9, -1.35, -.8, -.27, .27, .8, 1.35, 1.9)], (C0, C1, C2))
    with obj(s) as p: p.poly(P((-1.4, -2), (1.4, -2), (2.4, 3), (.6, 3.4), (-.4, 2.4), (-2.4, 3.6)), C3); p.poly(P((.4, -2), (1.4, -2), (2.4, 3), (.6, 3.4)), C0)
    with obj(s, False) as p:
        [p.line(P((v * 2, -3.4), (v * 5, -4.4), (v * 7.6, -3)), C0, 1.5) for v in (-1, 1)]; [p.oval(*P((v * 4.8, -.4))[0], 2.4, mix(C3, HOT, e), .5 + 1.5 * e) for v in (-1, 1)]; [p.line(P((v * 2.6, -.4 - 1.6 * e), (v * 4.8, -.9 - 1.8 * e), (v * 7.2, -.2 - 1.4 * e)), (70, 56, 70), 1) for v in (-1, 1)]; e > .5 and [p.oval(*P((v * 4.8, -.2))[0], 1, (240, 140, 40), 1.4) for v in (-1, 1)]
        p.line(P((-3.8, 7.6), (0, 7 - m), (3.8, 7.6)), (96, 74, 84), 1.3); m and (p.oval(*P((0, 8))[0], 3.6, (70, 40, 50), .6 + 2.6 * m), p.oval(*P((0, 8.6))[0], 2.2, GOLD, .2 + 1.4 * m)); p.line(P((6, -9), (4.6, -5.4), (7, -2), (5.4, 2)), (80, 66, 78), .9)
    if e > .5: [glow(s, *P((v * 4.8, 0))[0], 2.4, (56, 36, 0)) for v in (-1, 1)]
    with obj(s) as p: puffs(p, [(x, 30 - (1 - h) * 0 + (i % 2) * .8, 3.6) for i, x in enumerate((3, 8, 13, 19, 24, 29))], (A0, A1, A2))
    snowash(s, f, 10, (255, 248, 236), 8); return done(s)


ICONS = [
    ("titan_stone_does_not_mind", "Stone Does Not Mind", "Extra", "Passive. The best sword of the day breaks on a stone forearm.", not_mind),
    ("titan_warm_under_the_ash", "Warm Under the Ash", "Extra", "Passive. Gold light in the cracks of the ash, and one green shoot.", warm),
    ("titan_two_thousand_winters", "Two Thousand Winters", "Extra", "Passive. The rock crown: snow on its points, fire round its hoop.", winters),
    ("titan_last_watch_of_the_city", "Last Watch of the City", "Unique", "The stone face wakes and looks left and right. Six passives and seven attacks.", last_watch),
    ("titan_the_hand_says_no", "The Hand Says No", "Unique", "Attack. A stone hand as large as a door halts before you and pushes.", says_no),
    ("titan_ram_for_the_gate", "Ram for the Gate", "Unique", "Attack. A battering ram with a bronze fist knocks twice.", battering),
    ("titan_one_foot_of_the_colossus", "One Foot of the Colossus", "Unique", "Attack. One foot steps down out of the clouds.", colossus),
    ("titan_hourglass_of_ash", "Hourglass of Ash", "Unique", "Attack. Glowing ash runs through a bronze hourglass, then it turns over.", hourglass),
    ("titan_drawbridge_up", "Drawbridge Up", "Unique", "Attack. The bridge goes up between two towers, their windows light.", drawbridge),
    ("titan_a_statue_falls_over", "A Statue Falls Over", "Unique", "Attack. A green bronze statue falls stiff as a board.", statue),
    ("titan_masks_of_the_old_theatre", "Masks of the Old Theatre", "Unique", "Attack. One mask, three faces: it laughs, weeps and stares.", masks),
    ("titan_city_under_the_ash", "City Under the Ash", "Ultimate", "His shield, Ashen Keep, is the city: windows light up, the portcullis goes up. Two passives and three attacks.", city),
    ("titan_the_walls_remember", "The Walls Remember", "Ultimate", "Attack, the big one. Carved soldiers lift their shields and step out of the wall.", walls),
    ("titan_the_aqueduct_comes_down", "The Aqueduct Comes Down", "Ultimate", "Attack. Two storeys of arches fall, and the water with them.", aqueduct),
    ("titan_the_buried_head_speaks", "The Buried Head Speaks", "Ultimate", "Attack. A colossal head rises from the ash and says one word.", buried),
]
if __name__ == "__main__": run(HERE, ICONS, "Titan of Ash")
