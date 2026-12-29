"""Stormcaller Regent icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "abyss_harpooner"))
from sssr_tools import *
RIM, RED, RUBY, GILT, PALE = (124, 150, 240), (178, 34, 50), (255, 79, 72), (226, 164, 58), (255, 234, 160)
HAIR, HSH, SKIN, BLACK, BLUE, VIO = (240, 238, 250), (168, 160, 204), (158, 98, 62), (34, 20, 30), (134, 168, 255), (140, 104, 236)
STORM = ((40, 44, 84), (78, 90, 146), (142, 160, 214)); PUFF = ((104, 116, 170), (176, 190, 226), (238, 242, 255)); NIGHT = ((26, 24, 52), (50, 50, 96), (92, 98, 156))
STILL = {"stormcaller_first_strike": 5, "stormcaller_a_cloud_each": 7, "stormcaller_kettledrum_march": 4, "stormcaller_gilded_cage": 7, "stormcaller_the_weathercock_turns": 8, "stormcaller_kite_and_key": 6,
         "stormcaller_the_sky_kneels": 5, "stormcaller_coronation_storm": 8, "stormcaller_thrown_by_hand": 6, "stormcaller_throne_of_weather": 8}
def done(s): return finish(s, (214, 60, 60))
FACE = [".........GG.........", "....G....GG....G....", "...GGg..GGGg..GGg...", "..hGGGggGRRGggGGGh..", "..GkkGGkGRrGkGGkkG..", ".hGkkkkkGGGGkkkkkGh.", ".HHGGGGGGggGGGGGGHH.", "HHhHHSSSSSSSSSSHHhHH", "HhHHSSSSSSSSSSSSHHhH", "HhHBBBBSSSSSSBBBBHhH", "HhHSKKKBSSSSBKKKSHhH", "HhHSWYYsSSSSsYYWSHhH",
        "HHhSSSSSSssSSSSSSHhH", ".HhsSSSSSssSSSSSsHh.", ".Hh.sSSSMMMMSSSs.hH.", ".RRRssSSsSSsSSssRRR.", "RRrRRRssSSSSssRRRrRR", "RRrrRRGGssssGGRRrrRR", "RRRrGGGkGGGGkGGGrRRR", "RRRGGGkGGRRGGkGGGRRR"]
FC = {"H": HAIR, "h": HSH, "S": SKIN, "s": (120, 68, 48), "G": GILT, "g": dim(GILT, .4), "k": BLACK, "K": (44, 24, 30), "B": (206, 200, 226), "W": W, "Y": (255, 176, 40), "R": RED, "r": dim(RED, .4), "M": (104, 40, 40)}
MINI = ["..G.GG.G..", ".HGGRRGGH.", "HHGkGGkGHH", "HhSSSSSShH", "HhYSSSSYhH", ".hSSMMSSh.", ".RRGGGGRR.", "RRRGkkGRRR", "RRrGRRGrRR", "RRrGkkGrRR"]
def spikes(p, x, y, t, k=1, pts=((-9, 8, -8.4, -1), (-6.4, 7, -6.4, -5.4), (-3, 6, -2.6, -8), (1, 6, 2, -7), (4, 7, 6, -6), (7, 8, 9, -2))):       # the white hair that stands up in the storm
    for i, (a, b, c, d) in enumerate(pts):
        w = .8 * sin(tau * (t + i * .23)); p.poly([(x + (a - 2) * k, y + b * k), (x + (c - .3) * k + w, y + d * k), (x + (c + 1) * k + w, y + (d + .4) * k), (x + (a + 2.4) * k, y + b * k)], HAIR if i % 2 else (206, 200, 228)); p.poly([(x + a * k, y + b * k), (x + (c + 1) * k + w, y + (d + .4) * k), (x + (a + 2.4) * k, y + b * k)], HSH)
def jag(a, b, seed, n=5, amp=2.2): return zigzag(*a, *b, seed, n, amp)
def flash(s, k): s.im = Image.blend(s.im.convert("RGB"), Image.new("RGB", (32, 32), (214, 226, 255)), k).convert("RGBA")


# ---------------------------------------------------------------- Extra: still
def wind_holds(f):                                       # the Regent from behind, coming down: the wide red mantle with the storm crest, and two hands of wind that carry its hem
    s = sky("Extra", RIM, f, (150, 178, 226), (62, 78, 146), (16, 8), 22); p = Pen()
    for i, (tx, ty, w) in enumerate(((6.4, 8.4, 4), (25.6, 8.4, 4), (9.4, 4.6, 4), (22.6, 4.6, 4), (13, 2.6, 4), (19, 2.6, 4), (16, .8, 4.4))): a = (tx - 16) * .28 + 16; p.poly([(a - w / 2, 10), (tx, ty), (a + w / 2, 10)], HAIR if i % 2 == 0 else HSH)
    p.poly([(12, 7), (20, 7), (20.4, 11), (11.6, 11)], HAIR); s.put(p); p = Pen(); p.poly([(11, 11), (21, 11), (24, 15), (29.4, 19), (28, 25), (22, 23.4), (16, 25.6), (10, 23.4), (4, 25), (2.6, 19), (8, 15)], RED); p.poly([(16, 11), (21, 11), (24, 15), (29.4, 19), (28, 25), (24, 23.8), (20, 16)], dim(RED, .28)); p.poly([(11, 11), (8, 15), (3, 19), (4, 21), (10, 17)], (232, 76, 78)); [p.line([(16 + v * 3.6, 15), (16 + v * 6, 23)], dim(RED, .5), .8) for v in (-1, 1)]; p.line([(4, 24.6), (10, 23), (16, 25), (22, 23), (28, 24.6)], GILT, 2.2); s.put(p)
    p = Pen(); p.rect(10.4, 9.6, 21.6, 12, GILT, .6); p.rect(10.8, 9.6, 20.4, 10.6, PALE, .4); s.put(p); p = Pen(); p.line([(17.8, 13.6), (14.2, 17.6), (18, 17.6), (14.8, 21.8)], GILT, 1.7); s.put(p, False)
    for v in (-1, 1):
        p = Pen(); puffs(p, [(16 + v * x, y, r) for x, y, r in ((9.4, 28, 3.6), (12.6, 27, 3))], PUFF); s.put(p)
        for x, y in ((12.6, 22), (9.8, 22.4), (7.2, 23.4)): p = Pen(); puffs(p, [(16 + v * x, y, 1.9), (16 + v * (x - .2), y + 2.6, 1.8)], PUFF); s.put(p)
    return done(s)
def static_air(f):                                       # the forked head of the sceptre with its storm glass; every spark in the air sticks to it
    s = sky("Extra", RIM, f, (118, 96, 206), (38, 30, 84), (16, 13), 18)
    for i, (a, b) in enumerate((((13, 12), (3, 6)), ((19, 11), (29, 5)), ((13, 15), (3, 20)), ((19, 15), (29, 19)), ((16, 7), (14, 2)))): p = Pen(); spark(p, jag(a, b, i + 3, 4, 2), 2.2, (150, 130, 255)); s.put(p, False)
    p = Pen(); p.limb([(16, 30), (16, 21)], GILT, 3.4); p.rect(11.6, 21, 20.4, 23.4, GILT, .8); p.rect(11.6, 21, 20, 22, PALE, .4); p.rect(13, 25.4, 19, 27, dim(GILT, .3), .5); s.put(p)
    for v in (-1, 1): p = Pen(); p.poly([(16 + v * x, y) for x, y in ((1.4, 21.6), (6, 20), (8.8, 15.4), (7.6, 11.4), (10, 9.4), (6.2, 3.6), (6.8, 8.4), (4.8, 10.4), (6, 15), (4, 18))], GILT if v < 0 else dim(GILT, .22)); p.poly([(16 + v * x, y) for x, y in ((6, 20), (8.8, 15.4), (7.6, 11.4), (10, 9.4), (6.2, 3.6), (8, 9), (6.4, 11), (7.4, 15.4))], PALE if v < 0 else GILT); s.put(p)
    p = Pen(); p.poly([(16, 4), (20, 11.6), (16, 20), (12, 11.6)], (126, 178, 250)); p.poly([(16, 4), (16, 20), (12, 11.6)], (206, 232, 255)); p.poly([(16, 4), (20, 11.6), (16, 11.6)], (170, 208, 255)); p.poly([(15.4, 7), (15.4, 12), (13.6, 11.6)], W); s.put(p); glow(s, 16, 12, 4, (30, 40, 70)); return done(s)


# ---------------------------------------------------------------- Unique row
def on_loan(f):                                          # the old ruler; hair stands up and sways, the borrowed cloud hangs beside the face and lights it with every flash
    b = {3: 1, 4: .5, 9: 1, 10: .6, 11: .25}.get(f, 0); s = sky("Unique", RIM, f, mix((86, 98, 164), (214, 226, 255), b * .6), (32, 32, 74), (24, 18), 22); p = Pen(); spikes(p, 14, 7, s.t, 1.05, ((-10, 6, -11, 1), (-8, 5, -8.6, -3), (8.6, 5, 9.4, -3), (10, 6, 12.6, .6), (-5, 4, -5, -4.6), (5.4, 4, 6, -4.6), (0, 4, .6, -5.4))); s.put(p); px(s.im, FACE, 4, 8, FC)
    y = 24 + .9 * sin(tau * s.t); p = Pen(); b > .4 and (spark(p, jag((26, y - 2), (22, 10), f, 4, 1.8), 2), spark(p, jag((27, y - 3), (28, 13), f + 5, 4, 1.4), 1.8)); s.put(p); p = Pen(); puffs(p, [(20, y + 1.4, 2.7), (23.2, y - 1.4, 3.6), (27, y - .4, 3.6), (24, y + 2, 3)], [mix(c, W, b * .75) for c in STORM]); s.put(p)
    if b: q = s.im.load(); [q.__setitem__((x, yy), mix(q[x, yy][:3], (220, 232, 255), b * .5 * max(0, 1 - hypot(x - 24, yy - 20) / 16)) + (255,)) for x in range(4, 28) for yy in range(4, 28)]
    if f in (13, 14): d = ImageDraw.Draw(s.im); [d.rectangle((a, 19, a + 2, 19), fill=(120, 68, 48)) for a in (8, 16)]
    return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def glass_tree(s, g, heat, crack=0):                     # melted sand, frozen in the shape of the stroke
    A, B = mix((126, 170, 214), (255, 120, 40), heat), mix((224, 244, 255), (255, 240, 170), heat); p = Pen()
    for q, w in (([(16, 27), (15.4, 22), (17, 18), (15.6, 12), (16.4, 5)], 4.4), ([(16, 20), (11, 16.6), (9.6, 11), (6, 8)], 3), ([(16.6, 17.6), (21, 14.6), (22, 9.4), (26, 6)], 3), ([(11, 16.6), (6.4, 16.4), (4.6, 14)], 2.2), ([(21, 14.8), (25, 15), (27.4, 12.6)], 2.2)):
        r = [(16 + (x - 16) * g, 27 - (27 - y) * g) for x, y in q]; band(p, r, w, w * .5, A); band(p, [(x - .4, y - .2) for x, y in r], w * .5, w * .2, B)
    p.poly([(9, 28), (11, 25.6), (16, 23.6), (21, 25.6), (23, 28)], A); p.poly([(11.6, 26), (16, 24), (17, 26)], B); s.put(p)
def first_strike(f):                                     # a thread feels its way down (0-2), the stroke (3-5), a glowing tree of glass stands where it hit (5-9), cools and breaks (12-15)
    s = sky("Unique", RIM, f, (92, 104, 172), (26, 26, 62), (16, 2), 26); d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(196, 168, 122)); d.line((4, 26, 27, 26), fill=(236, 214, 164)); p = Pen(); puffs(p, [(x, 4 + (i % 2), 3.6) for i, x in enumerate((4, 9, 14, 19, 24, 28))], STORM if f not in (3, 4) else PUFF); s.put(p)
    if f < 3: p = Pen(); q = jag((16, 6), (16, 26), 5, 6, 3); p.line(q[:f * 2 + 2], (190, 204, 255), 1.3); f and p.line([(16, 27), (15, 25 - f * 2)], (190, 204, 255), 1.3); s.put(p)
    if 4 <= f < 14: glass_tree(s, 1, (1, 1, .9, .75, .55, .35, .15, 0, 0, 0)[f - 4])
    if 3 <= f <= 6:
        p = Pen(); q = jag((17, -1), (16, 26), 5, 6, 3); w = (7, 6, 4.4, 2)[f - 3]; f < 5 and [spark(p, jag(q[i], (q[i][0] + v * 10, q[i][1] + 6), i + f, 3, 1.6), 2.2) for i, v in ((2, -1), (3, 1))]; p.line(q, VIO, w); p.line(q, BLUE, w * .74); p.line(q, W, w * .5); s.put(p, f < 5)
        f == 3 and flash(s, .45)
    if 11 <= f <= 13: dots(s, [(15, 21), (16, 20), (17, 19), (11, 15), (21, 13), (16, 14), (14, 15)][:(f - 10) * 3], BLACK)
    if f >= 14: p = Pen(); [p.poly([(x, y), (x + 3, y - 2.4), (x + 2.4, y + 1.6)], (190, 224, 250)) for x, y in ((7, 26 - (15 - f) * 4), (12, 25 - (15 - f) * 2), (17, 26 - (15 - f) * 5), (22, 25 - (15 - f) * 3))]; s.put(p)
    return done(s)
GRUMP = ["KK......KK", ".KK....KK.", "WWK....KWW", "KW......WK", "..........", "...KKKK...", "..K....K.."]
def cloud_each(f):                                       # a grumpy small cloud drifts over a foe (0-4), swells, rains on him (5-12), one short stroke (9, 10), goes thin and drifts on
    s = sky("Unique", RIM, f, (150, 170, 220), (62, 74, 132), (16, 6), 24); x = (-26, -18, -11, -5, -1, 0, 0, 0, 0, 0, 0, 0, 1, 6, 14, 24)[f]; k = (.9, .9, .92, .95, 1, 1.04, 1.08, 1.1, 1.12, 1.14, 1.06, 1, .95, .9, .85, .8)[f]; b = f in (9, 10); s.paste(foe(16, 34, (224, 96, 84), arms=(.3, .3), hurt=.7 if f == 9 else 0))
    p = Pen(); f in (9, 10) and spark(p, [(16, 15), (13, 18.4), (18, 19.6), (15, 24)], 3.4); s.put(p); d = ImageDraw.Draw(s.im)
    if 4 < f < 14: [d.line((X, Y, X, Y + 2), fill=(206, 228, 255)) for i in range(9) if 15 < (Y := 14 + (i * 7 + f * 4) % 15) < 27 for X in [round(5 + i * 2.7 + x)] if 3 < X < 28]
    p = Pen(); puffs(p, [(16 + x + a * k, 10 + b2 * k, r * k) for a, b2, r in ((-8, 2, 4), (-4, -2, 5), (2.6, -3, 5.4), (8, 1, 4.2), (0, 3, 4.6), (4.6, 3, 4))], PUFF if b else ((74, 84, 140), (146, 160, 206), (218, 226, 248))); s.put(p); rows = GRUMP if not b else GRUMP[:3] + ["KKK....KKK"[:10]] + GRUMP[4:]; px(s.im, rows, 11 + x, 8, {"K": (36, 34, 70), "W": (255, 238, 150)}, False); return done(s)
def kettledrum(f):                                       # one great drum of the sky: black lacquer, gold rim, red cords; three strokes, each throws a ring of pressed air
    hit = {1: 0, 2: 1, 3: 2, 6: 0, 7: 1, 8: 2, 11: 0, 12: 1, 13: 2, 14: 3}.get(f, 9); up = (4, 0, 2, 4, 5, 4, 0, 2, 4, 6, 4, 0, 2, 5, 6, 6)[f]; big = (0, .7, .7, .7, .7, 0, 1, 1, 1, 1, 0, 1.3, 1.3, 1.3, 1.3, 0)[f]; s = sky("Unique", RIM, f, (136, 128, 206), (44, 38, 92), (16, 12), 22)
    if hit < 4: d = ImageDraw.Draw(s.im); r = 8 + hit * 4 * max(big, .7); [d.ellipse((16 - r - o, 12 - (r + o) * .5, 16 + r + o, 12 + (r + o) * .5), outline=mix((226, 234, 255), (120, 120, 200), hit / 5)) for o in (0, 3)]
    p = Pen(); puffs(p, [(5, 26.6, 3), (27, 26.6, 3), (10, 28, 3), (22, 28, 3)], PUFF); s.put(p); p = Pen(); p.poly([(5, 13), (27, 13), (25.6, 20), (21, 25.6), (16, 27), (11, 25.6), (6.4, 20)], (42, 30, 48)); p.poly([(5, 13), (8, 13), (9, 20), (13, 26), (11, 25.6), (6.4, 20)], (104, 86, 122)); s.put(p); p = Pen(); q = [(6 + i * 3.35, 14.6 if i % 2 == 0 else 21.6 + (3 - abs(i - 3)) * .8) for i in range(7)]; p.line(q, (214, 52, 60), 1.1); s.put(p, False); dots(s, q[1::2], PALE)
    p = Pen(); p.oval(16, 12.6, 11.6, dim(GILT, .3), 5); p.oval(16, 12, 11.4, GILT, 4.8); p.oval(16, 11.8, 9.6, (228, 208, 180) if hit else W, 3.7); p.oval(16, 12.2 + (hit == 0) * .6, 6, (206, 178, 146) if hit else (190, 214, 255), 2); s.put(p); hit < 3 and dots(s, [(6 + hit, 14), (25 - hit, 14), (13 - hit, 16), (18 + hit, 16)], (170, 206, 255))
    L = Pen(); X, Y = 17.4, 10.4 - up; L.limb([(30, Y - 4.6), (X, Y)], (196, 128, 70), 1.9); L.ball(X, Y, 2.9, (226, 60, 60)); s.put(L); hit == 0 and [glow(s, 17, 11, 5, (90, 100, 150))]; return done(s)
def gilded_cage(f):                                      # the ring comes down on its hook, the bars bend out to a bird cage (0-4); lightning runs down them, the Regent sits calmly inside; the bars fold up (13-15)
    g = (.15, .4, .7, .95, 1.04, 1, 1, 1, 1, 1, 1, 1, 1, .85, .5, .2)[f]; b = {6: 1, 7: 1, 8: .4, 10: 1, 11: .5}.get(f, 0); s = sky("Unique", RIM, f, mix((90, 100, 170), (190, 204, 255), b * .7), (36, 36, 84), (16, 15), 20)
    if g > .6: p = Pen(); [p.line(bez((16, 5.4), (16 + u * 6, 7), (16 + u * 6, 14), 8) + [(16 + u * 6, 26)], dim(GILT, .45), 1.2) for u in (-1, 1)]; s.put(p); px(s.im, MINI, 11, 15, FC)
    p = Pen(); B = 7 + 19 * g; p.line([(16, 0), (16, 6)], GILT, 1.4)
    for i, u in enumerate((-1, 1) if g > .6 else (-1, -.5, 0, .5, 1)): W2 = 10.6 * min(1, g + .1); q = bez((16, 5.4), (16 + u * W2 * 1.08, 6), (16 + u * W2, 7 + 7 * g), 10) + [(16 + u * W2, B)]; p.line(q, GILT if u < 0 else dim(GILT, .22), 1.7)
    p.line([(16 - 10.4 * min(1, g + .1), 14.4)] * 1 + [(16 - 10.4 * min(1, g + .1), 7 + 6.4 * g), (16 + 10.4 * min(1, g + .1), 7 + 6.4 * g)], GILT, 1.4); s.put(p); p = Pen(); p.rect(16 - 11.6 * min(1, g + .1), B - 1.2, 16 + 11.6 * min(1, g + .1), B + 1.6, GILT, .8); p.rect(16 - 11 * min(1, g + .1), B - 1.2, 16 + 11 * min(1, g + .1), B - .2, PALE, .4); p.ball(16, 5.6, 2.4, GILT); s.put(p)
    if b > .3: p = Pen(); spark(p, [(18, -1), (15, 3), (16.4, 6)], 2.6); [spark(p, bez((16, 5.4), (16 + v * 11.6, 6), (16 + v * 10.6, 14), 8) + [(16 + v * (10 + (f % 2)), 18), (16 + v * 11, 22), (16 + v * 10.6, 26)], 1.9) for v in (-1, 1)]; s.put(p, False)
    return done(s)
def carriage(f):                                         # the leading horse of the carriage: dark cloud, mane of light, red and gold harness; it gallops through the rain
    s = sky("Unique", RIM, f, (168, 128, 196), (54, 44, 104), (26, 12), 26); a = tau * s.t * 2; x, y = 1.2 * cos(a), 1.6 * sin(a); d = ImageDraw.Draw(s.im)
    for i in range(9): X, Y = 30 - (i * 11 + f * 6) % 32, 5 + i * 2.7; d.line((X, Y, X + 3, Y), fill=(190, 170, 226)) if X < 25 else 0
    p = Pen(); [lock(p, 15 + x - i * 1.4, 5.4 + y + i * 3.5, 13 - i * .8, -1.4, 2.5, c, s.t * 2, i) for i, c in enumerate(((255, 255, 255), (150, 186, 255), (214, 228, 255), (126, 150, 250), (190, 210, 255), (120, 140, 240)))]; s.put(p)
    p = Pen(); q = lambda pts: [(u + x, v + y) for u, v in pts]; p.poly(q([(14, 4.6), (15.6, 2.4), (17.6, 5.4), (21.6, 7), (25.6, 13.6), (27, 17.6), (25.6, 20), (22, 20), (19.4, 16.8), (17.4, 18), (18.6, 24), (20.4, 31), (6, 31), (8, 22), (10.6, 12), (12, 7)]), STORM[1]); p.poly(q([(14, 4.6), (12, 7), (10.6, 12), (8, 22), (6, 31), (11, 31), (12.4, 21), (13.4, 12)]), STORM[0]); p.poly(q([(17.6, 5.4), (21.6, 7), (25.6, 13.6), (27, 17.6), (24.4, 16), (20.6, 9.6)]), STORM[2]); s.put(p)
    p = Pen(); p.line(q([(13.4, 8.4), (19.6, 13), (22.4, 18.6)]), RED, 1.7); p.line(q([(20.4, 15.8), (25.4, 12.4)]), GILT, 1.5); p.line(q([(9, 24), (19, 21.4)]), RED, 2.2); s.put(p, False); dots(s, q([(20, 13), (13, 23), (17, 22)]), PALE); dots(s, q([(18.4, 9), (19.4, 9)]), W); dots(s, q([(19.4, 9.8)]), (150, 190, 255)); dots(s, q([(25.4, 17.6)]), BLACK)
    if f % 8 in (2, 3): p = Pen(); puffs(p, [(26.6 + x + (f % 8 - 2) * 1.4, 21 + y, 2)], PUFF); s.put(p)
    if f % 8 == 5: p = Pen(); spark(p, jag((9, 26), (4, 21), f, 3, 1.4), 1.8); s.put(p, False)
    return done(s)
def weathercock(f):                                      # the golden cock creaks round on its rod: slow, fast, the other way; rain sweeps in from the side it looks away from
    a = (0, .1, .35, .9, 1.7, 2.6, 3.14, 3.3, 3.14, 3.14, 3.0, 2.4, 1.6, .7, .1, -.1)[f]; c = cos(a); s = sky("Unique", RIM, f, (156, 176, 226), (66, 78, 140), (16, 8), 24); d = ImageDraw.Draw(s.im); v = -1 if c > 0 else 1
    for i in range(8): X, Y = (i * 9 + v * f * 5) % 26 + 3, (i * 5 + f * 3) % 26 + 3; d.line((X, Y, X + v * 3, Y + 2), fill=(224, 234, 255)) if 3 < Y < 26 else 0
    p = Pen(); [p.poly([(x, 28), (x + 2.5, 23.6 + abs(i - 3) * .9), (x + 5, 28)], (74, 78, 112) if i % 2 else (104, 110, 150)) for i, x in enumerate(range(1, 31, 4))]; s.put(p); p = Pen(); p.limb([(16, 27), (16, 18)], (120, 124, 160), 1.9); p.line([(16 - 9.4 * abs(sin(a * .5 + .8)) - .6, 22), (16 + 9.4 * abs(sin(a * .5 + .8)) + .6, 22)], GILT, 1.5); s.put(p)
    w = c if abs(c) > .16 else .16 * (1 if c >= 0 else -1); X = lambda u: 16 + u * w; G1, G2 = (GILT, PALE) if c > 0 else (lit(GILT, .15), PALE); p = Pen(); [p.poly([(X(-3), 14 + i), (X(-7.4 - i * .7), 3.4 + i * 3.2), (X(-11.4 + i * .4), 4.4 + i * 3.6), (X(-8), 12 + i * 1.6), (X(-3), 17)], (dim(GILT, .28), GILT, dim(GILT, .16))[i]) for i in range(3)]; s.put(p)
    p = Pen(); p.poly([(X(u), y) for u, y in ((-6, 12), (-1, 13), (2, 9), (3.4, 5.6), (7, 4.6), (8.8, 7.6), (7.6, 11.6), (7, 16), (3.4, 19.6), (-2, 19.6), (-6, 16.4))], GILT); p.poly([(X(u), y) for u, y in ((2, 9), (3.4, 5.6), (7, 4.6), (6, 9), (3.4, 14), (-3, 15.4), (-1, 13))], PALE); p.poly([(X(u), y) for u, y in ((-5, 15.4), (3, 15), (0, 18.4), (-4, 17.6))], dim(GILT, .34)); s.put(p)
    p = Pen(); p.poly([(X(u), y) for u, y in ((3, 6), (2.6, 2.6), (4.6, 4), (5.4, 1.8), (6.8, 3.8), (8.8, 2.6), (8, 6))], RUBY); p.poly([(X(8.4), 6.8), (X(11.6), 8.4), (X(8), 9.4)], (255, 250, 220)); p.oval(X(8), 11.4, 1.3 * max(.5, abs(w)), RUBY, 1.8); s.put(p); abs(c) > .5 and dots(s, [(X(6.6), 7)], BLACK); return done(s)
def kite_key(f):                                         # the red kite with the gold sun tugs at its string; the stroke goes into it (6), runs down to the brass key (7-9), the kite burns from the tail
    b = {5: .5, 6: 1, 7: .7, 8: .4}.get(f, 0); s = sky("Unique", RIM, f, mix((120, 134, 200), (230, 238, 255), b * .7), (44, 48, 104), (12, 8), 24); x, y = 1.2 * sin(tau * s.t), 1 * cos(tau * s.t * 2); q = bez((13 + x, 9 + y), (21, 12), (30, 6), 12); p = Pen(); p.line(q, W if f in (7, 8, 9) else (250, 226, 180), 1.6); s.put(p)
    p = Pen(); P = lambda u, v: (11.8 + x * .7 + u, 13.4 + y + v); K1, K2 = (226, 52, 58), (168, 30, 52); p.poly([P(2, -9.6), P(9.4, -1.6), P(0, 10.6), P(-8.4, -3.4)], K1); p.poly([P(2, -9.6), P(9.4, -1.6), P(0, 10.6)], K2); p.line([P(2, -9.4), P(0, 10.2)], (120, 74, 46), 1); p.line([P(-8, -3.4), P(9, -1.6)], (120, 74, 46), 1); s.put(p); p = Pen(); burst(p, *P(.6, -2.6), 5, GILT, 8, s.t * pi / 4); p.oval(*P(.6, -2.6), 2.2, PALE); s.put(p, False)
    k = at(25, 11.6, .16 * sin(tau * s.t * 2)); hot = f in (8, 9, 10); C = W if hot else (240, 186, 76); p = Pen(); p.oval(*k(0), 3.1, C); p.cut(*k(0), 1.3); p.line([k(2.8), k(13)], C, 2.1); p.line([k(8.6), k(8.6, -3.4)], C, 1.6); p.line([k(12.2), k(12.2, -3.6)], C, 1.7); s.put(p); hot and glow(s, 24, 18, 6, (60, 70, 120))
    if f in (5, 6, 7): p = Pen(); q = [(24, -1), (17, 4), (20, 6), (13, 11)]; p.line(q, VIO, (2, 5, 3)[f - 5]); p.line(q, W, (1, 2.8, 1.6)[f - 5]); s.put(p, f == 6)
    if f in (7, 8, 9): u = ((16, 11), (21, 10.6), (24.6, 9))[f - 7]; glow(s, *u, 2, (150, 170, 255))
    if 9 <= f <= 12: p = Pen(); [tongue(p, *P(-5 + i * 3.6, 2 + (i % 2) * 3 - (f - 9)), 5 + (f % 2), 3.4, f / 5 + i * .3) for i in range(4)]; s.put(p, False)
    return done(s)


# ---------------------------------------------------------------- Ultimate row
def giant(p, y, t, shut, L):                             # head and shoulders of the sky itself: brow, nose, beard of rain
    puffs(p, [(4, 15 + y, 6), (28, 15 + y, 6), (9, 8 + y, 5.4), (23, 8 + y, 5.4), (16, 4.4 + y, 6), (12, 13 + y, 6), (20, 13 + y, 6), (16, 17 + y, 5)], L)
def sky_kneels(f):                                       # the sky, a giant of cloud with eyes of lightning, sinks and bows its head (4-9) before the small ruler; its eyes close, its brow lies under the raised hand; then it lifts again
    y = (-5, -5, -5, -4, -3, -1, 0, 1, 2, 2, 2, 2, 1, -1, -3, -4)[f]; shut = 7 <= f <= 12; b = f in (1, 4); s = sky("Ultimate", RIM, f, (255, 214, 150), (196, 96, 96), (16, 27), 24); p = Pen(); L = PUFF if b else ((46, 42, 88), (84, 84, 146), (134, 142, 204)); giant(p, y, s.t, shut, L); s.put(p); d = ImageDraw.Draw(s.im)
    p = Pen(); [p.poly([(16 + v * 2.2, 11.4 + y), (16 + v * 9.4, 8.4 + y), (16 + v * 9, 10.6 + y), (16 + v * 3, 13 + y)], (32, 28, 66)) for v in (-1, 1)]; p.poly([(14.6, 12 + y), (17.4, 12 + y), (18.4, 16.4 + y), (13.6, 16.4 + y)], L[2]); s.put(p, False); Y = round(13 + y)
    for v in (9, 19): d.rectangle((v, Y, v + 3, Y + (0 if shut else 1)), fill=(32, 28, 66) if shut else W); shut or d.line((v, Y + 2, v + 3, Y + 2), fill=(130, 170, 255))
    p = Pen(); [spark(p, jag((x, 1 + y), (x + dx, -3.6 + y), f // 2 + x, 3, 1), 1.8, GILT, PALE) for x, dx in ((9, -2), (16, 0), (23, 2))]; s.put(p)
    [d.line((x, yy, x, yy + 2), fill=(170, 190, 240)) for i in range(8) if 16 + y < (yy := 17 + (i * 5 + f * 2) % 11) < 27 for x in [5 + i * 3 + (i > 3)]]; d.rectangle((3, 27, 28, 28), fill=(112, 44, 60)); p = Pen(); p.poly([(10.6, 28), (12.4, 21.4), (19.6, 21.4), (21.4, 28)], RED); p.poly([(16, 21.4), (19.6, 21.4), (21.4, 28), (16, 28)], dim(RED, .3)); p.line([(10.8, 27.6), (21.2, 27.6)], GILT, 1.2); s.put(p)
    a = min(1, max(0, (f - 3) / 4)) if f < 13 else (15 - f) / 4; p = Pen(); h = (22.6 + .4 * a, 21 - 4.4 * a); p.limb([(18.6, 23), h], RED, 2); p.oval(*h, 1.3, SKIN); s.put(p); p = Pen(); p.limb([(9.4, 28), (9.4, 17)], GILT, 1.2); p.poly([(9.4, 12.4), (11.4, 15.4), (9.4, 18), (7.4, 15.4)], (214, 236, 255)); s.put(p); px(s.im, ["H..HH..H", "HH.HH.HH", "HHhHHhHH", ".HHHHHH.", ".GGGGGG.", "..hHHh.."], 12, 17, FC); return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def coronation(f):                                       # the storm crown sinks out of the turning clouds (0-5), is set down and every spike strikes at once (6-8), a red mantle of light falls out of it (8-12), it goes up in rain
    y = (-15, -11, -7, -4, -1, 1, 3, 3, 3, 3, 3, 3, 3, 1, -6, -13)[f]; b = {6: .9, 7: .5, 8: .2}.get(f, 0); s = sky("Ultimate", RIM, f, mix((128, 112, 200), (230, 236, 255), b), (36, 28, 74), (16, 16), 22); d = ImageDraw.Draw(s.im)
    if f > 7 and f < 14: k = min(1, (f - 7) / 3); p = Pen(); p.poly([(7, 18), (25, 18), (25 + 5 * k, 19 + 10 * k), (7 - 5 * k, 19 + 10 * k)], (190, 30, 60)); [p.poly([(x, 18), (x + 2, 18), (x + 1 + (x - 15) * .4 * k, 19 + 10 * k), (x - 1.4 + (x - 15) * .4 * k, 19 + 10 * k)], (255, 96, 96)) for x in (9, 14, 19)]; s.put(p, False)
    p = Pen()
    for i, (x, tx, ty) in enumerate(((7, 4, 5.4), (11, 9.4, 3), (16, 16, .4), (21, 22.6, 3), (25, 28, 5.4))): c = jag((x, 15 + y), (tx, ty + y), i * 3 + f // 2, 4, 1.7); p.line(c, VIO, 3.6); p.line(c, BLUE, 2.6); p.line(c, W, 1.4)
    s.put(p); p = Pen(); p.poly([(5, 13 + y), (27, 13 + y), (25.4, 20.6 + y), (16, 22.4 + y), (6.6, 20.6 + y)], GILT); p.poly([(5, 13 + y), (27, 13 + y), (26.6, 15 + y), (16, 16.4 + y), (5.4, 15 + y)], PALE); p.poly([(6.2, 18.8 + y), (16, 20.4 + y), (25.8, 18.8 + y), (25.4, 20.6 + y), (16, 22.4 + y), (6.6, 20.6 + y)], dim(GILT, .34)); s.put(p); p = Pen(); [p.ball(x, 17.4 + v + y, r, RUBY) for x, v, r in ((9, -.2, 1.5), (16, .8, 2.2), (23, -.2, 1.5))]; s.put(p)
    if 6 <= f <= 8: p = Pen(); [(p.line(c := jag((x, 24), (x + dx, 29), f + x, 3, 1.4), BLUE, 2.6), p.line(c, W, 1.3)) for x, dx in ((6, -3), (11, -1), (16, 0), (21, 1), (26, 3))]; s.put(p, False)
    if f > 12 or f < 4: p = Pen(); puffs(p, [(3 + i * 4.4, 3.4 + (i % 2), 3.6) for i in range(7)], NIGHT); s.put(p); f > 13 and [d.line((5 + i * 3, 12 + i * 5 % 13, 5 + i * 3, 14 + i * 5 % 13), fill=(206, 222, 255)) for i in range(8)]
    return done(s)
def thrown(f):                                           # the fist of thundercloud with its gold cuff: a bolt grows in it (0-4), it draws back (5-7), throws (8-10), the bolt sticks and branches; the hand opens
    x = (0, 0, 0, 0, 1, 2, 3, 4, 0, -5, -7, -6, -5, -3, -2, -1)[f]; y = (0, 0, 0, 0, -1, -2, -2, -3, 0, 3, 4, 4, 3, 2, 1, 0)[f]; n = (.15, .35, .6, .85, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, .05)[f]; op = 9 <= f <= 14; b = f in (10, 11); s = sky("Ultimate", RIM, f, mix((196, 160, 220), W, .5 * b), (58, 46, 108), (8, 22), 26)
    if n > .1: p = Pen(); c = [(17 + x + (u - 17) * n, 14 + y + (v - 14) * n) for u, v in ((-3, 29), (4, 22), (5, 25), (11, 17.6), (12, 20), (18, 12), (19, 15), (25, 7), (26, 9.4), (33, 1))]; p.line(c, VIO, 6.4 * min(1, n + .3)); p.line(c, BLUE, 4.6 * min(1, n + .3)); p.line(c, W, 2.6 * min(1, n + .3)); s.put(p)
    if 9 <= f <= 12: w = (5, 4.4, 3, 1.4)[f - 9]; p = Pen(); [(p.line(q, VIO, w), p.line(q, BLUE, w * .7), p.line(q, W, w * .4)) for q in ([(18, 16), (12, 19), (12.6, 21.6), (3, 28)], [(8, 24), (4, 20), (3, 16)], [(9, 23.6), (11, 27), (16, 29)])]; s.put(p); f == 9 and glow(s, 6, 25, 6, (90, 100, 150))
    p = Pen(); P = lambda a, b: (a + x, b + y); puffs(p, [(*P(29, 27), 6), (*P(25, 23), 5.4)], NIGHT); s.put(p); p = Pen(); p.line([P(18, 25.6), P(26.4, 17.4)], dim(GILT, .3), 5.2); p.line([P(17.8, 25), P(25.8, 17)], GILT, 3.8); p.line([P(17.6, 24.2), P(25, 16.8)], PALE, 1.4); s.put(p); p = Pen(); puffs(p, [(*P(17, 16.4), 5.6), (*P(20.6, 19), 5)], STORM); s.put(p)
    if not op: [(p := Pen(), puffs(p, [(*P(a, b2), r), (*P(a + 2, b2 - 1.4), r * .8)], ((66, 72, 126), (112, 126, 184), (186, 200, 240))), s.put(p)) for a, b2, r in ((11.4, 17.6, 2.5), (12.6, 13.4, 2.6), (15.6, 10.2, 2.6), (19.4, 9, 2.4))]
    else: [(p := Pen(), puffs(p, [(*P(a, b2), 2.4), (*P(a + u, b2 + v), 2.1), (*P(a + 2 * u, b2 + 2 * v), 1.8)], ((66, 72, 126), (112, 126, 184), (186, 200, 240))), s.put(p)) for a, b2, u, v in ((12, 19, -2.4, .8), (12.4, 14.6, -2.6, -.8), (15.4, 11.4, -1.6, -2.2), (20, 11, .4, -2.6))]
    return done(s)
def throne(f):                                           # a throne of cloud swells up with gold arms and a red canopy (0-4), the Regent sits, the sceptre knocks (6); sheet light rolls down the steps in waves; it pours away
    g = (.1, .35, .65, .9, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .55, .25)[f]; s = sky("Ultimate", RIM, f, (236, 200, 214), (92, 82, 156), (16, 10), 24); D = 27 * (1 - g); d = ImageDraw.Draw(s.im); L = Image.new("RGBA", (32, 32)); put = lambda p: L.alpha_composite(shrink(p.im))
    p = Pen(); puffs(p, [(6, 12, 4), (26, 12, 4), (8, 7, 4), (24, 7, 4), (12, 5, 4), (20, 5, 4), (7, 17, 4.4), (25, 17, 4.4), (16, 14, 7)], STORM); put(p); p = Pen(); p.poly([(8, 9), (16, 3), (24, 9), (24, 12), (22, 10.6), (20, 12.4), (18, 10.6), (16, 12.4), (14, 10.6), (12, 12.4), (10, 10.6), (8, 12)], RED); p.poly([(16, 3), (24, 9), (24, 12), (22, 10.6), (20, 12.4), (18, 10.6), (16, 12.4)], dim(RED, .3)); p.line([(8, 9.4), (24, 9.4)], GILT, 1.2); p.ball(16, 3.4, 1.7, GILT); put(p)
    px(L, MINI, 11, 12, FC); p = Pen(); [(p.rect(16 + v * 8.6 - 1.6, 17.6, 16 + v * 8.6 + 1.6, 22, GILT, .6), p.rect(16 + v * 8.6 - 1.6, 17.6, 16 + v * 8.6 + 1.2, 18.6, PALE, .3)) for v in (-1, 1)]; put(p); s.paste(L, 0, D * .9)
    for i, (w, y) in enumerate(((8.4, 21.6), (10.6, 23.8), (13, 26))):
        k = (f - 6 - i) % 5 if 6 <= f <= 13 else 9; c = W if k == 0 else (170, 204, 255) if k in (1, 2) else (96, 106, 170); p = Pen(); p.rect(16 - w, y + D, 16 + w, y + 2.8 + D, dim(c, .3), .8); p.rect(16 - w, y + D, 16 + w, y + 1.5 + D, c, .6); s.put(p)
    if 6 <= f <= 13: k = (f - 6) % 5; p = Pen(); [spark(p, jag((16 + v * (8 + k * 1.4), 21 + k * 1.6), (16 + v * (12 + k * 1.6), 24 + k * 1.4), f + v, 3, 1.2), 1.8) for v in (-1, 1)]; s.put(p, False)
    if f in (0, 14, 15): [d.line((5 + i * 3, 6 + (i * 7 + f * 4) % 18, 5 + i * 3, 9 + (i * 7 + f * 4) % 18), fill=(224, 234, 255)) for i in range(8)]
    return done(s)


ICONS = [
    ("stormcaller_the_wind_holds_the_hem", "The Wind Holds the Hem", "Extra", "Passive. They come down slowly: two hands of wind carry the red mantle.", wind_holds),
    ("stormcaller_static_in_the_air", "Static in the Air", "Extra", "Passive. The forked head of the sceptre; every spark in the air sticks.", static_air),
    ("stormcaller_thunder_on_loan", "Thunder on Loan", "Unique", "The old ruler; the borrowed cloud flashes beside the face. Wakes five passives and holds seven attacks.", on_loan),
    ("stormcaller_first_strike", "First Strike", "Unique", "Attack. One stroke, and a glowing tree of glass stands where it hit.", first_strike),
    ("stormcaller_a_cloud_each", "A Cloud Each", "Unique", "Attack. A grumpy small cloud finds its foe and rains on him.", cloud_each),
    ("stormcaller_kettledrum_march", "Kettledrum March", "Unique", "Attack. A drum of the sky, three strokes, three rings of pressed air.", kettledrum),
    ("stormcaller_gilded_cage", "Gilded Cage", "Unique", "Attack. A gold bird cage closes round them, the lightning runs down outside.", gilded_cage),
    ("stormcaller_cloud_carriage", "Cloud Carriage", "Unique", "Attack. The leading horse: thundercloud, mane of light, red harness.", carriage),
    ("stormcaller_the_weathercock_turns", "The Weathercock Turns", "Unique", "Attack. A golden weathercock spins, and the rain turns with it.", weathercock),
    ("stormcaller_kite_and_key", "Kite and Key", "Unique", "Attack. Lightning goes into the red kite and down the string to the key.", kite_key),
    ("stormcaller_the_sky_kneels", "The Sky Kneels", "Ultimate", "The sky, a giant of cloud, bows its head to the small ruler. Wakes two passives and holds three attacks.", sky_kneels),
    ("stormcaller_coronation_storm", "Coronation Storm", "Ultimate", "Attack, the big one. A crown of lightning is set down, a red mantle of light falls out of it.", coronation),
    ("stormcaller_thrown_by_hand", "Thrown by Hand", "Ultimate", "Attack. A fist of thundercloud grows a bolt, draws back and throws.", thrown),
    ("stormcaller_throne_of_weather", "Throne of Weather", "Ultimate", "Attack. A throne of cloud; sheet light rolls down its steps.", throne),
]
if __name__ == "__main__": run(HERE, ICONS, "Stormcaller Regent")
