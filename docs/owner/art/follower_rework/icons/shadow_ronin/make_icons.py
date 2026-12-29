"""Shadow Ronin icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "abyss_harpooner"))
from sssr_tools import *
RIM, BLOOD, RED, HOT = (208, 192, 164), (196, 34, 44), (222, 40, 44), (255, 96, 70)
INK, INK2, INK3 = (18, 14, 24), (44, 34, 52), (84, 66, 92)                                # black cloth and shadow
B0, B1, B2, B3 = (124, 100, 88), (180, 156, 128), (226, 210, 180), (255, 248, 226)       # bone
GILT = (224, 170, 70)
STILL = {"ronin_no_master_no_shadow": 4, "ronin_half_a_moon": 8, "ronin_the_shadow_leaves_first": 4, "ronin_the_mask_mends": 9, "ronin_five_cuts_one_sound": 7, "ronin_bamboo_waits": 11, "ronin_lilies_at_the_roadside": 8, "ronin_the_road_ends_here": 7, "ronin_one_breath_one_cut": 8, "ronin_the_shadow_draws_too": 5, "ronin_thousand_gates": 4}
def done(s): return finish(s, BLOOD)
def bone(kind, f=0, hi=(250, 236, 204), lo=(156, 116, 104), mid=(16, 12), R=22): return sky(kind, RIM, f, hi, lo, mid, R)
def dusk(kind, f=0, hi=(214, 84, 76), lo=(58, 26, 52), mid=(16, 14), R=21): return sky(kind, RIM, f, hi, lo, mid, R)
def katana(p, x, y, a, L, w=1.5, c=(206, 214, 232), k=1): P = at(x, y, a, k); q = [(P(L * i / 8, -.6 * sin(pi * i / 8) * L / 12)) for i in range(9)]; p.line(q, c, w); p.line([(u - .3, v - .3) for u, v in q], W, w * .45); p.limb([P(-1, 0), P(-5.4, .4)], (74, 24, 34), w * 1.25); p.line([P(-.3, -w * 1.3), P(-.3, w * 1.3)], GILT, w * .8)
def scarf(p, x, y, L, t, w=2.4, v=1, c=BLOOD): [(band(p, q := [(x + v * i, y + j * 1.6 + (1.2 + i * .12) * sin(tau * t - i * .5 + j)) for i in range(int(L * (1 - .25 * j)))], w, w * .7, cc), p.line([(a, b - .5) for a, b in q[1:-1]], dd, .8)) for j, cc, dd in ((1, INK, INK2), (0, c, HOT))]
MINI = ["...kk.....", "..krkkk...", ".kkhhkkB..", ".RRRRRRBB.", ".ksyssyeB.", ".kssssdB..", "..RRRRRR..", ".kkSkkkkG.", ".kkkSkkkk.", ".kkRrRkkk.", ".hkkkkkkh.", "..kk..kk.."]
MC = {"k": (34, 26, 38), "h": (92, 62, 62), "r": RED, "R": BLOOD, "s": (232, 178, 132), "d": (188, 126, 94), "y": (70, 34, 24), "B": B2, "e": (255, 40, 40), "S": B2, "G": GILT}
FACE = ["......kkk.............", "....kkhhkkr...........", "...khh.krRrkk.........", "....kkhhkkkhhkkk.BB...", "...khhkkhhkkhkkkBBBb..", "..khhkkhkkkhkkkBWBBBb.", "..khkkkkkkkkkkkBBBBBBb", "..RRRRRRRRRRRRkBBBrBBb", "..kksskssskssskKKBrKKb", "..kkssssssssdkBKeKBeKb", "..kbbbssssbbbkBBKBBKBb", "..kkgwysssgwykBBBBrBBb", "..kkgKysssgKydkbBBBrb.", "..kksssssdsssdkBKBKBK.", "..kkdssssdsssdkbBbBbB.", "...kksssssssd.kbKbKb..", "...kk.ssmmms..k.......", "...k...dssd...k.......", ".......dddd..........."]
FC = {"k": (32, 24, 34), "h": (104, 68, 62), "r": RED, "R": BLOOD, "s": (236, 184, 138), "d": (190, 130, 98), "b": B1, "B": B2, "W": W, "K": INK, "e": (255, 44, 40), "y": (250, 200, 84), "g": (150, 92, 72), "w": W, "m": (128, 54, 50)}
FACE = [r.replace("b", "q", 6) if i == 10 else r for i, r in enumerate(FACE)]; FC["q"] = (30, 20, 28)
def ghost(s, x, y, k=1, eye=(255, 44, 40), c=INK, sway=0):          # the shadow that stands up by itself: head with topknot, shoulders, long rags, one red eye
    p = Pen(); P = lambda u, v: (x + u * k + sway * (6 - v) * .12, y + v * k); p.oval(*P(0, 0), 5 * k, c, 5.4 * k); p.poly([P(-2, -4), P(-3.4, -9), P(.6, -8), P(4.4, -10), P(3, -4)], c); p.poly([P(-3, 3), P(3, 3), P(9.4, 7), P(11, 13), P(10, 22), P(-10, 22), P(-11, 13), P(-9.4, 7)], c); s.put(p, False); p = Pen(); p.poly([P(1, -1.6), P(4.4, -.6), P(3.6, 1.2), P(1.6, .8)], eye); s.put(p, False); dots(s, [P(2.6, -.4)], W)


# ---------------------------------------------------------------- Extra: still
def roof_to_roof(f):                                     # a small black figure with a long red scarf high over the upturned corner of a great roof
    s = bone("Extra", hi=(255, 244, 208), lo=(232, 140, 104), mid=(20, 10), R=24); p = Pen(); p.oval(20.4, 10, 7, (255, 252, 236)); s.put(p, False)
    top = bez((31, 15), (22, 22.4), (8, 23.4), 12); eave = bez((31, 28), (15, 29), (3.6, 19.4), 12); p = Pen(); p.poly(top + [(3, 19.6)] + eave[::-1], (112, 62, 78)); s.put(p); p = Pen(); [p.line([a, b], (170, 104, 104) if i % 2 else (78, 44, 62), 1.7) for i, (a, b) in enumerate(zip(top, eave))]; s.put(p, False); p = Pen(); p.line(eave, (92, 34, 46), 2.4); [p.oval(x, y, 1.25, (240, 190, 130)) for x, y in eave[1::2]]; s.put(p); p = Pen(); p.line(top, (206, 134, 118), 2.2); p.line(bez((8, 23.4), (4.4, 22.6), (3.6, 18.4), 6), (206, 134, 118), 2.2); p.ball(3.8, 17.4, 1.5, GILT); s.put(p)
    p = Pen(); band(p, bez((17, 8.4), (10, 4), (4.6, 9.4), 10), 2.6, 1.6, BLOOD); s.put(p); p = Pen(); p.limb([(17.6, 14), (13, 15.4), (10.8, 18)], INK2, 2.6); p.limb([(19.6, 14), (23.6, 14.4), (26, 11.6)], INK2, 2.6); s.put(p); p = Pen(); p.poly([(15.6, 9), (21.2, 8.6), (21.6, 14.8), (15.6, 14.8)], INK2); p.poly([(17.4, 8.6), (19.8, 8.6), (18.8, 12)], B2); p.line([(15.4, 13.4), (21.8, 13.4)], RED, 1.5); s.put(p); px(s.im, ["kk.....", ".kkkk..", "BRRRRR.", "BBksys.", ".Bsss.."], 15, 3, MC); return done(s)
def masterless(f):                                       # the banner of a house that no longer is: black cloth, the crest a moon with a red eye, cut clean through; the lower piece slips away
    s = bone("Extra", hi=(240, 116, 90), lo=(128, 34, 54), mid=(17, 14), R=20); p = Pen(); p.poly([(8, 5), (26, 5), (26, 25), (17, 21), (8, 25)], INK2); p.poly([(8, 5), (11, 5), (11, 24), (8, 25)], INK3); p.poly([(23.6, 5), (26, 5), (26, 25), (23.6, 24)], INK); p.oval(17.4, 13.6, 6.2, B2); p.oval(16.8, 13, 5.2, B3); p.oval(17.8, 13.6, 4, INK2); p.oval(17.8, 13.6, 2, RED); a = shrink(p.im); up, lo = halves(a, 21, 5.4)
    s.paste(lo, 1, 4); s.paste(up); p = Pen(); p.limb([(5.6, 2), (5.6, 30)], (128, 78, 62), 2.6); s.put(p); p = Pen(); p.limb([(3.6, 5), (27, 5)], (168, 108, 76), 2.4); p.ball(4, 5, 1.7, GILT); s.put(p); d = ImageDraw.Draw(s.im); d.line((22, 13, 23, 17), fill=INK2 + (255,)); return done(s)


# ---------------------------------------------------------------- Unique row
def no_master(f):                                        # the half smile, the broken mask at the side of the head; behind them the shadow on the wall, that does as it likes: it leans, looks round, its eye lights up
    s = bone("Unique", f, (255, 244, 214), (190, 136, 116), (14, 10), 23); a = sin(tau * s.t); X = 14 + 8 * a; ghost(s, X, 8 - 1 * abs(a), 1.3, eye=mix(RED, (255, 120, 90), .5 + .5 * sin(tau * s.t * 2)), c=(74, 40, 60), sway=5 * a); b = 3 + round(.5 + .5 * sin(tau * s.t * 1 - 1))
    p = Pen(); p.poly([(4, 30), (5, 25.4), (10, 23), (20, 23), (26, 25), (28, 30)], INK2); p.poly([(10, 23), (13, 23), (17, 30), (13, 30)], BLOOD); p.poly([(11.6, 23), (16, 28), (20, 23), (17.6, 22), (13.6, 22)], B2); p.poly([(21, 23.4), (28, 25), (29, 30), (22, 30)], (128, 26, 36)); p.line([(21.6, 24), (28, 26)], GILT, 1.4); s.put(p); p = Pen(); scarf(p, 6, 23.6, 5, s.t, 3.4, -1); p.line([(7, 23), (12, 25), (20, 23.6)], BLOOD, 3); p.line([(7, 22.4), (12, 24.2), (20, 22.8)], HOT, .9); s.put(p)
    shut = f in (12, 13); rows = [r.replace("w", "s").replace("g", "s").replace("y", "s") if shut and i == 11 else r.replace("g", "K").replace("y", "K") if shut and i == 12 else r for i, r in enumerate(FACE)]; px(s.im, rows, 5, 4 + b, FC | {"e": mix((150, 20, 30), (255, 90, 60), .5 + .5 * sin(tau * s.t * 2 + 2))}); return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def half_moon(f):                                        # a big red moon (13-3), one cut goes through it (4), the upper half slides off along the cut and is gone (5-11)
    o = (0, 0, 0, 0, 0, .8, 2, 3.4, 5, 7.4, 11, 16, 24, 40, 0, 0)[f]; y = (0, 0, 0, 0, 0, 0, 0, 0, 0, .6, 2, 5, 9, 14, 22, 8)[f]; new = f > 13; s = sky("Unique", RIM, f, (252, 232, 200), (172, 110, 104), (16, 13), 22); p = Pen(); y = (18, 6)[f - 14] if new else y
    p.oval(16, 13.6 + y, 10.4, (150, 22, 38)); p.oval(15.4, 13 + y, 9.6, RED); p.oval(13.4, 11 + y, 6.4, HOT); [p.oval(u, v + y, r, (178, 28, 40)) for u, v, r in ((19.6, 9.6, 2), (12.6, 17.8, 2.2), (20.4, 17, 1.5), (13, 8, 1.2))]; im = shrink(p.im); up, lo = halves(im, 21, 6)
    if o: s.paste(lo, 0, round(o * .16)); s.paste(up, -round(o * .9), round(o * .42) - round(min(o, 5) * .3)); d = ImageDraw.Draw(s.im); f < 8 and d.line((3, 20, 29, 7), fill=W + (255,), width=1)
    else: s.paste(im)
    if f == 4: p = Pen(); cut(p, 16, 13.4, 2.02, 34, 2.6, (255, 236, 220), bend=.6); s.put(p)
    p = Pen(); p.poly([(2, 30), (2, 27), (10, 25.6), (22, 25.6), (30, 27), (30, 30)], INK); s.put(p); u = f in (4, 5, 6, 7, 8); p = Pen(); katana(p, 19 if u else 12.6, 22.4, 1.95 if u else -1.9, 8.4, 1.3); s.put(p); px(s.im, ["..kk...", ".kkkk..", "RRRRRB.", ".kssBB.", ".RRRR..", "kkkkkk.", "kkRkkk.", "kkkkkkk", "kk...kk"], 12, 18, MC); return done(s)
def tall_grass(f):                                       # silver-red plumes of grass sway shut; for a moment they part and two pale gold eyes look out
    s = dusk("Unique", f, (250, 150, 96), (92, 32, 56), (16, 12), 20); o = (0, 0, .2, .6, 1, 1, 1, 1, 1, .8, .4, .1, 0, 0, 0, 0)[f]; T = tau * s.t; ghost(s, 16, 13.4, 1.15, eye=INK, c=INK)
    for i, (x, h, c) in enumerate(((9.4, 25, 1), (22.6, 25, 1), (4.6, 22, 0), (27.4, 23, 0), (12.6, 18, 2), (19.6, 19, 2), (7, 14, 2), (25, 15, 2))):
        w = 1.6 * sin(T + i * .8) + (-1 if x < 16 else 1) * o * (4.4 if c != 0 else 1.5); hi, mi, lo = (((250, 214, 196), (208, 120, 112), (132, 50, 70)), ((255, 236, 214), (232, 156, 134), (156, 62, 74)), ((255, 250, 236), (246, 196, 168), (184, 84, 84)))[c]; q = bez((x + (-w if c == 2 else 0) * -.2, 31), (x, 30 - h * .5), (x + w, 30 - h), 12); p = Pen(); band(p, q, 1.6, 1.2, INK2); a = q[5:]; n = len(a) - 1
        [p.oval(u + w * .1 * j, v, 2.5 * sin(pi * (.16 + .8 * j / n)) + .5, lo) for j, (u, v) in enumerate(a[::-1])]; [p.oval(u - .5, v - .4, 1.8 * sin(pi * (.16 + .8 * j / n)) + .3, mi) for j, (u, v) in enumerate(a[::-1])]; p.line([(u - .9, v - .6) for u, v in a[1:]], hi, 1.2); s.put(p)
    if o > .3: p = Pen(); k = 1.5 * o; [p.poly([(16 + v * 1, 15), (16 + v * 4.6, 12.6 - k * .5), (16 + v * 5, 14 + k * .5), (16 + v * 2.4, 15 + k)], (255, 206, 80)) for v in (-1, 1)]; s.put(p); dots(s, [(12, 14), (13, 14), (18, 14), (19, 14)] if o > .5 else [], (255, 246, 190)); dots(s, [(13, 15), (18, 15)] if o > .5 else [], INK)
    return done(s)
def shadow_first(f):                                     # the shadow lets go of the feet and runs ahead with its red eye open (1-5); the man sinks into the ground (5-7) and rises where it stands (8-10); then the road moves on
    pan = round(14 * ease((f - 10) / 5)) if f > 10 else 0; s = bone("Unique", f, (255, 240, 206), (186, 122, 104), (16, 6), 24); d = ImageDraw.Draw(s.im); d.rectangle((4, 18, 27, 27), fill=(206, 164, 132)); d.line((4, 18, 27, 18), fill=(140, 88, 80)); [d.line((x - pan, 18, x - pan - 5, 27), fill=(180, 134, 112)) for x in range(-6, 60, 7)]; [(d.rectangle((x - pan, 4, x - pan + 2, 18), fill=(150, 60, 58)), d.line((x - pan, 4, x - pan, 18), fill=(210, 104, 84))) for x in (3, 17, 31, 45)]
    k = (0, .25, .5, .8, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1)[f]; X = 10 + 14 * k; rise = (0, 0, 0, 0, 0, 4, 9, 14, 14, 8, 3, 0, 0, 0, 0, 0)[f]; at_ = 10 if f < 8 else 24 - pan
    X = X - pan if f > 10 else X; r = 1 if f < 10 else max(0, 1 - (f - 9) / 3); run_ = 1.6 * sin(f * 2.2) * (0 < f < 5)
    p = Pen(); p.oval(at_, 24.6, 5.4, INK, 1.8); s.put(p, False); p = Pen(); q = [(X - 5, 25.4), (X - 6 - run_, 19.4), (X - 4.6, 14), (X - 3, 11), (X - 4.6, 6.4), (X - 1.4, 7.6), (X + 1.6, 6), (X + 3.4, 11), (X + 5.4, 14.6), (X + 6 + run_, 20), (X + 4, 25.4)]
    if r > 0 and f < 11: [p.poly([(a, 25.4 + (b - 25.4) * r * (1 if f else .8)) for a, b in q], INK), f and p.line([(at_ if f < 8 else X, 25), (X, 25)], INK, 2.6)]; s.put(p, False); y = 25.4 - 13 * r; f and dots(s, [(X + 1, y), (X + 2, y), (X, y)], (255, 50, 44)); f and dots(s, [(X + 1, y)], (255, 214, 190))
    n = int(12 - rise * .86); n > 0 and px(s.im, MINI[:n], round(at_ - 5), 25 - n, MC); return done(s)
MASK = [".bBBBBBBBBBBBBb.", "bBWWBBBBBBBBBBBb", "BWWBBBBBBBBBBBbb", "BWBBBBBBBBBBBBbb", "BRRBBBBBBBBBRRbb", "BBKKKBBBBBBKKKbb", "BBKKKKKBBKKKKKbb", "BBKKeeKBBKeeKKbb", "BBBKKKKBBKKKKBbb", "BBBBBBBBBBBBBBbb", "bBBBBBKBBKBBBbbb", "bBBBBBBBBBBBBbb.", ".BKKKKKKKKKKKbb.", ".BWKWKWKWKWKWbb.", ".BKWKWKWKWKWKbb.", "..bWKKKKKKKWbb..", "..bbBBBBBBbbb...", "...bbbbbbbbb...."]
def mask_mends(f):                                       # the broken mask: four shards of bone find each other (0-5), gold runs through the cracks and shines (6-8), the red eyes open; then it cracks again
    o = (1.6, 1.4, 1, .6, .25, 0, 0, 0, 0, 0, 0, 0, 0, .4, 1, 1.4)[f]; g = (0, 0, 0, 0, .3, .9, 1, 1, 1, .9, .8, .7, .5, .2, 0, 0)[f]; e = (0, 0, 0, 0, 0, 0, .4, 1, 1, 1, 1, 1, .9, .5, .2, 0)[f]; s = dusk("Unique", f, mix((172, 74, 78), (236, 116, 88), g), (62, 26, 52), (16, 15), 20); im = Image.new("RGBA", (32, 32)); p = Pen()
    [p.poly([(16 + v * 4, 8), (16 + v * 8, 7.4), (16 + v * (11 if v < 0 else 9), 2 if v < 0 else 4.4), (16 + v * 9.4, 9.4)], B2 if v < 0 else B1) for v in (-1, 1)]; im.alpha_composite(shrink(p.im)); px(im, MASK, 8, 8, {"B": B2, "b": B1, "W": B3, "K": INK, "R": BLOOD, "e": mix((60, 14, 28), (255, 60, 44), e)}); L, R = Image.new("RGBA", (32, 32)), Image.new("RGBA", (32, 32)); up, lo = halves(im, 13, 20)
    zz = lambda y: 17 + (0, 1, 2, 1, 0, -1, -2, -1)[int(y) % 8]; A = lambda q, side: Image.fromarray(np.where((np.mgrid[:32, :32][1] < np.array([[zz(y)] for y in range(32)]))[..., None] == side, np.asarray(q), 0).astype("uint8"), "RGBA")
    for q, side, dx, dy, a in ((up, True, -2.4, -2, 9), (up, False, 2.6, -1.6, -11), (lo, True, -2, 2.4, -8), (lo, False, 2.4, 2, 12)): s.paste(turn(A(q, side), a * o, 16, 17), round(dx * o), round(dy * o))
    if g: d = ImageDraw.Draw(s.im); c = mix(GILT, (255, 246, 190), g if f in (6, 7) else .2) + (255,); [d.line(q, fill=c) for q in ([(zz(y), y) for y in range(8, 26)], [(8, 15), (23, 18)])]; f in (6, 7, 8) and [glow(s, zz(y), y, 3, (30, 18, 2)) for y in (11, 17, 23)]
    e > .5 and [glow(s, x, 15.6, 3.4, (90, 10, 6), e) for x in (12.6, 19.4)]; return done(s)
def five_cuts(f):                                        # on pale paper a foe stands still while one black stroke after another crosses them (1-5); a red seal (6); then all five open white at one stroke (8, 9)
    s = sky("Unique", RIM, f, (255, 244, 216), (214, 178, 150), (16, 14), 22); n = min(5, f) if f < 10 else 0; op = f in (8, 9); a = foe(16, 28, (236, 110, 92), arms=(.5, .5), hurt=.9 if f == 8 else 0)
    if f >= 10: k = (f - 10); im = a; [(s.paste(q, round(dx * k * .9), round((dy + k * .5) * k * .8), max(0, 1 - k / 5)) if f < 15 else None) for q, dx, dy in zip(halves(a, 12, 20) , (-1, 1.2), (-.6, .4))]; f > 13 and s.paste(a, 0, 0, (f - 13) / 3)
    else: s.paste(a)
    C = (((3, 8), (29, 12)), ((28, 5), (15, 28)), ((3, 22), (29, 18)), ((5, 4), (18, 28)), ((3, 28), (29, 5)))
    for i, ((x0, y0), (x1, y1)) in enumerate(C[:n]):
        mx, my = (x0 + x1) / 2 + (y1 - y0) * .07, (y0 + y1) / 2 - (x1 - x0) * .07; q = bez((x0, y0), (mx, my), (x1, y1), 12); p = Pen(); m = len(q) - 1; w = 2.2 if op else 1.5; [p.line([q[j], q[j + 1]], INK if not op else BLOOD, w * (.35 + 1.1 * sin(pi * min(1, (j + .8) / m)) * (1 - .3 * j / m))) for j in range(m)]; op and [p.line([q[j], q[j + 1]], W, w * .6 * sin(pi * (j + .5) / m) + .2) for j in range(m)]; s.put(p, False)
    if 6 <= f < 12: p = Pen(); p.rect(21, 20.6, 27, 26.6, RED, .8); p.line([(22.6, 22.4), (25.6, 22.4)], B3, 1); p.line([(24, 22.4), (24, 25.4)], B3, 1); p.line([(22.6, 25), (25.6, 25)], B3, .9); s.put(p, False)
    return done(s)
def bamboo(f):                                           # three thick stems: one flash low through all (4), nothing happens (5), then one after another the tops slide off along the slant
    s = sky("Unique", RIM, f, (246, 238, 186), (110, 146, 110), (16, 10), 22); d = ImageDraw.Draw(s.im); p = Pen(); [p.limb([(x, 2), (x, 30)], (126, 164, 112), 2) for x in (4.4, 11.4, 21, 27.6)]; s.put(p, False); p = Pen(); p.poly([(2, 30), (2, 27.4), (30, 26.6), (30, 30)], (70, 74, 66)); s.put(p, False)
    front = []
    for i, (x, w, dl) in enumerate(((8, 5.4, 6), (24, 5.4, 7.6), (16, 6.6, 9))):
        u = max(0, f - dl); g = f >= 14; o = 0 if g else .5 * u * u; dx, dy = (o * .9 + (.5 if u else 0), o * .75) ; im = Image.new("RGBA", (32, 32)); p = Pen(); h = w / 2; top = 0 if not g else (15 - f) * 16
        p.rect(x - h, top, x + h, 31, (44, 110, 62)); p.rect(x - h, top, x + h * .5, 31, (92, 168, 82)); p.rect(x - h * .7, top, x - h * .1, 31, (186, 226, 130)); im.alpha_composite(shrink(p.im)); p = Pen(); [(p.rect(x - h - .5, y, x + h + .5, y + 1.6, (60, 122, 64), .7), p.rect(x - h, y, x + h * .3, y + .8, (214, 238, 160), .4)) for y in ((5, 14, 25) if i < 2 else (9, 24)) if y > top]; im.alpha_composite(shrink(p.im))
        cy = lambda X: 19.6 - (X - 16) * .3; up, lo = halves(im, cy(0), cy(31)); (dy < 40 or g) and s.paste(up, round(dx) if not g else 0, round(dy) if not g else 0)
        if u: p = Pen(); Y = cy(x); p.poly([(x - h, Y + h * .3 - 1), (x + h, Y - h * .3 - 1), (x + h, Y - h * .3 + 1.6), (x, Y + 2.2), (x - h, Y + h * .3 + 1.6)], (250, 246, 206)); lo.alpha_composite(shrink(p.im))
        front.append(lo)
    [s.paste(q) for q in front]
    if f in (3, 4, 5): p = Pen(); cut(p, 16, 19.4, 1.86, 36 if f != 3 else 18, 2.4 if f == 4 else 1.2, (255, 250, 230), bend=.4); s.put(p, f == 4)
    return done(s)
def lilies(f):                                           # one red spider lily stands at the roadside and opens (0-7): petals roll back, long threads spring out; it trembles, folds and sinks
    g = (.05, .12, .3, .55, .8, .95, 1, 1.04, 1, 1, 1, 1, .85, .55, .3, .12)[f]; s = sky("Unique", RIM, f, (250, 226, 196), (128, 72, 90), (16, 13), 22); w = .5 * sin(tau * s.t * 2); cx, cy = 16 + w, 16.4 - 2 * g; p = Pen(); p.poly([(2, 30), (2, 27), (30, 27.4), (30, 30)], (74, 48, 62)); s.put(p, False); p = Pen(); band(p, bez((15, 31), (17.4, 24), (cx, cy + 1), 10), 2.6, 2, (92, 142, 84)); s.put(p)
    p = Pen()                                            # threads behind
    for i in range(8): a = -2.45 + i * .7; q = bez((cx, cy), (cx + sin(a) * 9 * g, cy - cos(a) * 6 * g + 4 * (1 - g)), (cx + sin(a) * (4 + 8 * g), cy - cos(a) * (6 + 3 * g) - 4.6 * g), 9); p.line(q, (214, 60, 70), 1.1); p.oval(*q[-1], 1.4, (255, 226, 140))
    s.put(p)
    for i in (0, 6, 1, 5, 2, 4, 3):
        a = (i - 3) * .82 * (.18 + .82 * g); L = 5.6 + 3.8 * g; tip = (cx + sin(a) * L * 1.06, cy - cos(a) * L * .84 + 6.4 * g * abs(sin(a)) - 2 * (1 - g)); mid = (cx + sin(a) * L * .95 + 0, cy - cos(a) * L * .8 - 5.4 * g); p = Pen(); q = bez((cx, cy + .6), mid, tip, 9); m = 9
        for c, k in (((150, 18, 36), 1), (RED, .72)): [p.line([q[j], q[j + 1]], c, k * (1.2 + 2.4 * sin(pi * (j + .6) / 10.4))) for j in range(m)]
        p.line([(x - .3, y - .5) for x, y in q[2:7]], HOT if i % 2 else (255, 140, 110), .9); s.put(p)
    p = Pen(); p.ball(cx, cy + .8, 2.1, (255, 128, 92)); s.put(p); f in (7, 9, 11) and dots(s, [(6, 8), (25, 7), (16, 4)], W); return done(s)


# ---------------------------------------------------------------- Ultimate row
def road_ends(f):                                        # as close as breath: hair, brow, the pale gold eyes, and the blade that is drawn across under them (1-6); a gleam runs along it, the red eye of the mask answers
    d_ = (0, .18, .42, .7, .92, 1, 1, 1, 1, 1, 1, 1, .9, .6, .3, .08)[f]; g = (0, 0, 0, 0, 0, .1, .35, .6, .85, 1.1, 0, 0, 0, 0, 0, 0)[f]; o = 1 if 4 < f < 12 else .55; r = .5 + .5 * sin(tau * s_t(f) * 2); s = sky("Ultimate", RIM, f, (240, 188, 142), (184, 118, 90), (13, 14), 16); S, D = (240, 188, 142), (186, 122, 92)
    p = Pen(); [p.poly([(13 + v * 2.4, 13.6), (13 + v * 9.6, 11), (13 + v * 10, 13), (13 + v * 2.6, 15.8)], (34, 22, 30)) for v in (-1, 1)]; s.put(p, False)
    for v in (-1, 1): p = Pen(); X = 13 + v * 5.8; h = 2.3 * o; p.poly([(X - v * 3.4, 18 + .6), (X - v * 1, 17.6 - h * .5), (X + v * 3.6, 16.4 - h * .3), (X + v * 3, 18 + h * .6), (X, 18.6 + h * .7), (X - v * 2.4, 18.6 + h * .3)], W); s.put(p); p = Pen(); p.oval(X, 17.8, 1.9, (252, 196, 70), min(1.9, h)); p.oval(X, 17.8, .9, (60, 26, 26), min(1.6, h * .8)); s.put(p, False); dots(s, [(X - 1, 17)], W)
    p = Pen(); p.poly([(12.4, 15), (14, 15), (14.6, 21), (11.6, 21)], (208, 146, 110)); s.put(p, False); p = Pen(); [p.poly([(x, 2), (x + 5, 2), (x + 2.6 + b, y), (x + .6 + b, y - 3)], c) for x, y, b, c in ((2, 15, .6, (34, 24, 34)), (5.4, 11.6, 0, (74, 48, 52)), (9, 13.4, .6, (34, 24, 34)), (13, 11.6, 1, (74, 48, 52)), (17, 13, 1.4, (34, 24, 34)))]; s.put(p); p = Pen(); p.poly([(2, 9), (26, 6.6), (26, 9.6), (2, 12)], BLOOD); p.line([(2, 9.8), (26, 7.4)], HOT, .9); s.put(p)
    p = Pen(); p.poly([(23, 3), (30, 3), (30, 30), (24.4, 30), (22, 24), (23.4, 17), (21.6, 11)], B2); p.poly([(23, 3), (25, 3), (24, 10), (25, 17), (23.6, 24), (26, 30), (24.4, 30), (22, 24), (23.4, 17), (21.6, 11)], B3); p.poly([(24.4, 12.6), (30, 15), (30, 19), (26, 18)], INK); p.poly([(25.6, 14.4), (30, 16), (30, 18), (26.6, 17)], mix(BLOOD, (255, 110, 70), r)); p.line([(26, 4), (27.4, 7), (26, 9), (28, 12)], BLOOD, 1); s.put(p); glow(s, 27, 16, 3.4, (70, 12, 6), r)
    p = Pen(); p.line([(9.6, 25.6), (13, 26.4), (17, 25)], (128, 54, 50), 1.2); s.put(p, False); p = Pen(); L = 30 * d_; tip = 31 - L; y = lambda x: 25.6 - .2 * x + .01 * (x - 16) ** 2
    if d_ > .05: q = [(tip + (31 - tip) * i / 10, y(tip + (31 - tip) * i / 10)) for i in range(11)]; p.poly([(tip, q[0][1] - 1.4)] + [(a, b - 1.9) for a, b in q[1:]] + [(a, b + 1.7) for a, b in q[::-1]], (104, 118, 160)); p.poly([(tip, q[0][1] - 1.4)] + [(a, b - 1.9) for a, b in q[1:]] + [(a, b - .1) for a, b in q[::-1]], (226, 234, 250)); s.put(p)
    if g and g < 1.1: x = 30 - 30 * g; p = Pen(); p.star(x, y(x) - .6, 5, W, a=0, sq=1, n=4, inner=.2); s.put(p, False); glow(s, x, y(x), 3, (50, 46, 40))
    return done(s)
def s_t(f): return f / F


# ---------------------------------------------------------------- the three attacks of the Ultimate
def one_breath(f):                                       # something as large as a house bends over them; they kneel with their back to it and push the blade home (0-3); one line (4), and the whole picture slips along it, red light stands in the gap; it closes again
    o = (0, 0, 0, 0, 0, 1, 2, 3, 4, 4, 4, 4, 3, 2, 1, 0)[f]; s = sky("Ultimate", RIM, f, (150, 150, 206), (52, 38, 92), (16, 12), 21); j = .7 * sin(tau * s.t); C, D, L = (190, 66, 92), (110, 34, 72), (240, 130, 124)
    p = Pen(); [p.poly([(16 + v * 5, 7 + j), (16 + v * 9.6, 9 + j), (16 + v * 13.4, 1 + j)], B2 if v < 0 else B1) for v in (-1, 1)]; s.put(p); p = Pen(); p.poly([(0, 31), (1, 19 + j), (8, 15 + j), (24, 15 + j), (31, 19 + j), (32, 31)], D); p.poly([(0, 31), (1, 19 + j), (8, 15 + j), (12, 19 + j), (8, 31)], C); s.put(p); p = Pen(); p.poly([(6, 9 + j), (10, 5 + j), (22, 5 + j), (26, 9 + j), (25, 17 + j), (20, 22 + j), (12, 22 + j), (7, 17 + j)], C); p.poly([(6, 9 + j), (10, 5 + j), (16, 5 + j), (12, 9 + j), (9, 17 + j), (7, 17 + j)], L); p.poly([(26, 9 + j), (25, 17 + j), (20, 22 + j), (22, 11 + j)], D); s.put(p)
    p = Pen(); [p.poly([(16 + v * 8, 8.6 + j), (16 + v * 1.4, 12 + j), (16 + v * 3, 14 + j), (16 + v * 7, 13 + j)], INK) for v in (-1, 1)]; [p.poly([(16 + v * 7, 10 + j), (16 + v * 2.6, 12.2 + j), (16 + v * 6, 12.8 + j)], (255, 214, 84)) for v in (-1, 1)]; p.poly([(9.6, 15.6 + j), (22.4, 15.6 + j), (20, 20 + j), (12, 20 + j)], INK); [p.poly([(x, 15.6 + j), (x + 2.2, 15.6 + j), (x + 1.1, 18 + j)], B3) for x in (10, 13.2, 16.6, 19.8)]; s.put(p, False); s.bake()
    p = Pen(); p.poly([(2, 30), (2, 27), (30, 26), (30, 30)], (36, 26, 60)); s.put(p); k = (5, 3.4, 1.6, 0)[f] if f < 4 else 0; p = Pen(); scarf(p, 11, 20.6, 7, s.t, 2, -1); s.put(p); p = Pen(); p.limb([(10, 28), (19, 23.4)], (150, 30, 44), 2.2); k and p.line([(19, 23.4), (19 + k, 23.4 - k * .5)], W, 1.8); p.limb([(19.4 + k, 23.2 - k * .5), (23.4 + k, 21.2 - k * .5)], (74, 24, 34), 2); p.line([(18.8 + k, 21.6 - k * .5), (20 + k, 24.4 - k * .5)], GILT, 1.5); s.put(p)
    px(s.im, ["..kk....", ".kkkkB..", "RRRRRBB.", ".kssyBe.", "..RRRR..", ".kkSkkk.", "kkkRkkkk", "kkkkkkkk", "RRkkkkkk"], 10, 18, MC); s.bake()
    if f == 4: p = Pen(); cut(p, 16, 16, 2.1, 40, 2.6, (255, 236, 220), bend=.3); s.put(p)
    if o:
        a = np.asarray(s.im).copy(); b = np.zeros_like(a); b[...] = (255, 70, 56, 255); yy, xx = np.mgrid[:32, :32]; ln = 23 - xx * .5; up = lambda Y, X: Y < 23 - X * .5
        for sg, sel in ((1, True), (-1, False)):         # up and to the right, down and to the left, and a little apart
            dx = round(sg * o * .7); dy = round(-sg * (o * .35 + .7 + o * .3)); sy, sx = yy - dy, xx - dx; m = (sy >= 0) & (sy < 32) & (up(sy, sx) == sel); src = a[np.clip(sy, 0, 31), np.clip(sx, 0, 31)]; b[m] = src[m]
        gap = (b[..., :3] == (255, 70, 56)).all(-1); q = np.abs(yy - ln); b[gap & (q < o * .25)] = (255, 236, 200, 255); s.im = Image.fromarray(b, "RGBA"); f in (6, 7, 8, 9) and dots(s, [(4 + i * 3.4 + f % 3, 21 - i * 1.7 - (f % 4)) for i in range(7)], (255, 214, 170))
    return done(s)
def draws_too(f):                                        # from the black water rises the shadow, as tall as the moon is high, sword overhead (0-6); it comes down as he draws (7, 8), the water flies; it sinks
    u = (.3, .5, .7, .86, .96, 1, 1, 1, 1, 1, 1, .96, .85, .66, .46, .3)[f]; a = (2.7, 2.8, 2.9, 3, 3.1, 3.3, 3.45, 2.5, 1.35, 1.2, 1.2, 1.25, 1.35, 1.5, 1.8, 2.3)[f]; s = sky("Ultimate", RIM, f, (250, 150, 104), (176, 58, 70), (17, 10), 20); p = Pen(); p.oval(17, 11.4, 10, (255, 176, 124)); p.oval(16.4, 10.8, 8.8, (255, 224, 176)); s.put(p, False); y = 25 - 15.4 * u; e = 1 if 4 < f < 12 else .5
    ghost(s, 16.4, y, 1.02, eye=mix(BLOOD, (255, 70, 50), e)); H = (23.4, y + 8.4 + (0 if a > 2 else 3)); p = Pen(); p.line([(22, y + 9), (25.4, y + 10), H], INK, 3.6); s.put(p, False)
    if f in (7, 8): p = Pen(); slash(p, H[0], H[1], 13, 1.4, 3.3 if f == 7 else 2.6, 5 if f == 7 else 3, (255, 90, 70)); s.put(p)
    p = Pen(); katana(p, *H, a, 15, 2.6, (60, 40, 62)); P = at(*H, a); p.line([P(1, -.8), P(8, -1.4), P(15, -.2)], RED, 1.2); s.put(p); glow(s, 19, y, 2.4, (40, 8, 6), e)
    p = Pen(); p.poly([(2, 30), (2, 25), (30, 25), (30, 30)], (92, 30, 54)); s.put(p); d = ImageDraw.Draw(s.im); [d.line((x0 + (f + i) % 3, Y, x0 + w + (f + i) % 3, Y), fill=c) for i, (x0, w, Y, c) in enumerate(((5, 6, 25, (220, 90, 80)), (19, 5, 25, (220, 90, 80)), (12, 4, 27, (150, 50, 66)), (22, 3, 27, (150, 50, 66))))]
    if 8 <= f <= 11: k = f - 7; p = Pen(); [p.oval(23 + v * (1 + k * i * .8), 23 - (4 - i) * 2.4 + (k - 1.2) ** 2 * 1.4, 1.1 - k * .15, (255, 214, 180)) for v in (-1, 1) for i in (1, 2, 3)]; s.put(p)
    b = f in (7, 8, 9, 10, 11); p = Pen(); katana(p, 11.6 if b else 6, 22.4, 1.5 if b else -1, 7 if b else 5, 1.2); s.put(p); px(s.im, ["..kk..", ".khkB.", "RRRRB.", ".kssB.", ".RRRR.", "kkSkkk", "kkRkkk", "kkkkkk", ".k..k."], 5, 18, MC); return done(s)
def gates(f):                                            # through one red gate after another, faster than the eye; they run in the middle and the gates fly past; light at the end
    s = sky("Ultimate", RIM, f, (255, 244, 214), (120, 44, 66), (16, 15), 19); T = s.t * 2; p = Pen(); p.poly([(13, 17), (19, 17), (34, 34), (-2, 34)], (214, 176, 150)); p.poly([(15, 17), (17, 17), (21, 34), (11, 34)], (244, 218, 186)); s.put(p, False)
    for z in sorted(((i - T) % 6 for i in range(6)), reverse=True):
        k = 1.75 ** (2.1 - z); w, h = 7.4 * k, 7.6 * k; cx, cy = 16, 16; t = 2.1 * k; far = min(1, z / 5.6); C = lambda c: mix(c, (250, 214, 184), far * .72)
        if w > 40: continue
        p = Pen(); [(p.poly([(cx + v * w * .86, cy - h), (cx + v * (w * .86 + t), cy - h), (cx + v * (w * .98 + t), cy + h * 1.2), (cx + v * w * .98, cy + h * 1.2)], C((158, 22, 38) if v > 0 else RED)), p.poly([(cx + v * w * .86, cy - h), (cx + v * (w * .86 + t * .4), cy - h), (cx + v * (w * .98 + t * .4), cy + h * 1.2), (cx + v * w * .98, cy + h * 1.2)], C(RED if v > 0 else HOT)), p.rect(cx + v * (w * .98 + t * .5) - t * .7, cy + h * 1.02, cx + v * (w * .98 + t * .5) + t * .7, cy + h * 1.2 + .5, C(INK2))) for v in (-1, 1)]
        p.poly([(cx - w * 1.36, cy - h * 1.2), (cx, cy - h * 1.06), (cx + w * 1.36, cy - h * 1.2), (cx + w * 1.26, cy - h * .9), (cx, cy - h * .82), (cx - w * 1.26, cy - h * .9)], C(RED)); p.poly([(cx - w * 1.42, cy - h * 1.34), (cx, cy - h * 1.16), (cx + w * 1.42, cy - h * 1.34), (cx + w * 1.36, cy - h * 1.14), (cx, cy - h * 1.02), (cx - w * 1.36, cy - h * 1.14)], C(INK2)); p.rect(cx - w * 1.02 - t * .4, cy - h * .7, cx + w * 1.02 + t * .4, cy - h * .7 + t * .7 + .3, C(BLOOD)); s.put(p, z < 3)
    b = round(abs(sin(tau * s.t * 4))); p = Pen(); scarf(p, 14, 18 - b, 7, s.t * 3, 2, -1); s.put(p); px(s.im, ["...kk...", "..kkkkB.", ".RRRRBB.", ".kkkkkB.", ".RRRRR..", "kkkkkkk.", "kkRRkkkk", ".kkkkkk.", ".kk.kk.." if f % 4 < 2 else "..kkkk..", ".k...kk." if f % 4 < 2 else ".kk..k.."], 12, 14 - b, MC); return done(s)


ICONS = [
    ("ronin_roof_to_roof", "Roof to Roof", "Extra", "Passive. A leap over the great curved roof, the scarf flies.", roof_to_roof),
    ("ronin_masterless", "Masterless", "Extra", "Passive. The banner of a house that no longer is, cut through.", masterless),
    ("ronin_no_master_no_shadow", "No Master, No Shadow", "Unique", "The half smile and the broken mask; the shadow on the wall does as it likes. Wakes five passives and holds seven attacks.", no_master),
    ("ronin_half_a_moon", "Half a Moon", "Unique", "Attack. One cut goes through the red moon, the upper half slides off.", half_moon),
    ("ronin_tall_grass", "Tall Grass", "Unique", "Attack. The plumes part, two pale gold eyes look out.", tall_grass),
    ("ronin_the_shadow_leaves_first", "The Shadow Leaves First", "Unique", "Attack. The shadow runs ahead, the man comes up where it stands.", shadow_first),
    ("ronin_the_mask_mends", "The Mask Mends", "Unique", "Attack. The shards of the mask find each other, gold in the cracks.", mask_mends),
    ("ronin_five_cuts_one_sound", "Five Cuts, One Sound", "Unique", "Attack. Five black strokes one by one, a red seal, then all open at once.", five_cuts),
    ("ronin_bamboo_waits", "Bamboo Waits", "Unique", "Attack. One flash through three stems, a while later the tops slide off.", bamboo),
    ("ronin_lilies_at_the_roadside", "Lilies at the Roadside", "Unique", "Attack. A red spider lily opens.", lilies),
    ("ronin_the_road_ends_here", "The Road Ends Here", "Ultimate", "Eye to eye: the blade is drawn across, the mask looks too. Wakes two passives and holds three attacks.", road_ends),
    ("ronin_one_breath_one_cut", "One Breath, One Cut", "Ultimate", "Attack, the big one. The blade goes home and the whole picture slips apart.", one_breath),
    ("ronin_the_shadow_draws_too", "The Shadow Draws Too", "Ultimate", "Attack. The shadow rises out of black water, tall as the moon, and strikes as he strikes.", draws_too),
    ("ronin_thousand_gates", "Thousand Gates", "Ultimate", "Attack. Through one red gate after another, faster than the eye.", gates),
]
if __name__ == "__main__": run(HERE, ICONS, "Shadow Ronin")
