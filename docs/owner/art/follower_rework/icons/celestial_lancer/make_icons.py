"""Celestial Lancer icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "dragonbane_templar"))
from ur_tools import *
RIM, ROYAL = (250, 138, 172), (66, 98, 226)
P0, P1, P2, P3 = (150, 48, 92), (226, 92, 132), (250, 146, 172), (255, 206, 214)           # rose
B0, B1, B2, B3 = (26, 36, 112), (44, 68, 184), (84, 124, 236), (170, 204, 255)            # royal blue
G0, G1, G2, G3 = (166, 108, 44), (232, 176, 68), (252, 220, 116), (255, 248, 206)          # gold
C0, C1, C2 = (146, 158, 214), (204, 222, 250), (244, 250, 255)                           # crystal
SK, SKD = (255, 220, 200), (232, 166, 156)
STILL = {"lancer_champion_of_the_sky_fair": 2, "lancer_twelve_paces_of_crystal": 6, "lancer_swan_in_a_paper_crown": 0, "lancer_handful_of_sugar_stars": 4, "lancer_the_music_box_opens": 7, "lancer_kaleidoscope": 5, "lancer_firework_with_a_heart": 7, "lancer_first_prize_for_everyone": 6, "lancer_grand_finale": 7, "lancer_comet_charge": 6, "lancer_the_chandelier_comes_down": 1, "lancer_last_ride_of_the_carousel": 0}
def done(s): return finish(s, ROYAL)
def rosy(kind, f=0, hi=(255, 240, 232), lo=(246, 158, 184), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)       # sunrise pink
def blue(kind, f=0, hi=(240, 246, 255), lo=(120, 162, 240), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)      # fair-weather blue
def heart(p, x, y, r, c, a=0): P = loc(x, y, r, a); p.poly(P((0, 1), (-.98, -.02), (-1, -.5), (-.72, -.86), (-.34, -.86), (0, -.46), (.34, -.86), (.72, -.86), (1, -.5), (.98, -.02)), c)
def rays(s, x, y, r, a, n, c, k=.35):
    q = s.im.load()
    for Y in range(3, 29):
        for X in range(3, 29):
            if (np.arctan2(Y + .5 - y, X + .5 - x) + a) * n / tau % 1 < .5 and hypot(X + .5 - x, Y + .5 - y) < r: q[X, Y] = mix(q[X, Y][:3], c, k) + (255,)
def ribbon(p, pts, w, w1=None): w1 = w1 or w; band(p, pts, w, w1, G1); band(p, pts, w * .66, w1 * .66, B1); band(p, [(x - .3, y - w * .16) for x, y in pts], w * .24, w1 * .24, B2)       # royal blue satin, gold edges
FACE = [".C...............C..", ".CC......R......cC..", "CcCC....RR.....CCcC.", "CCcC..RRRRRRR..CcCC.", ".CCcRRQRRRRRRRRcCC..", ".CCRRQRRRRRRRRrrCC..", "..CGGGGGGBGGGGGGC...", "..gRRRRGBbBGRRrrg...", "..RRQRRRGBGRRRRrr...", "..RQRRSSRRSSSRRrr...", ".RRQRkkkSSSkkkRrrr..", ".RQRSWAKSSSKAWSRrr..", ".RQRSWEKSSSKEWSRrrR.", ".RQRPSSSSsSSSSPRrrR.", "RRQRSSMMMMMMMSSRrrRR", "RQQRSSSMWWWMSSsRrr.R", ".RRRrSSSMMMSSsrRrr..", "..RR.rssssssrr.Rr...", "...R..BGWGWGB...r..."]
WINK = {10: ".RRQRSSSSSSkkkRrrr..", 11: ".RQRSkSkSSSKAWSRrr..", 12: ".RQRSSkSSSSKEWSRrrR."}
FC = {"C": W, "c": (190, 214, 250), "R": P1, "Q": P2, "r": P0, "G": G1, "g": G0, "B": B2, "b": W, "S": SK, "s": SKD, "k": (150, 40, 70), "K": (120, 44, 60), "A": (240, 120, 60), "E": (255, 190, 90), "W": W, "P": (255, 160, 170), "M": (190, 44, 74)}
MINI = ["C...RR...C", "cC.RRRR.Cc", ".GGGBGGGG.", "RRSSRSSRRr", "RSKSSKSSRr", "RSASSASSRr", ".RSSMSSRr.", "..WGBGWw..", ".GWWBWWGG.", "SWWGBGWwS.", "..WGGGWw..", ".WBWWBWWw.", "WWBWWBWwBw", "..GW.GW..."]
MC = {**FC, "w": (206, 206, 226), "K": (120, 44, 60), "A": (240, 130, 60)}
def lance(s, x, y, L, a, w=3, bands=3, guard=True):       # the crystal lance: grip at (x, y), tip L away, a = turn from upright
    P = loc(x, y, 1, a)
    with obj(s) as p: p.poly(P((-w, 0), (0, -L), (w, 0)), C1); p.poly(P((0, 0), (0, -L), (w, 0)), C0); p.poly(P((-w * .8, 0), (0, -L), (-w * .1, 0)), C2); [p.line(P((-w * (1 - u) - .3, -L * u + .9), (w * (1 - u) + .3, -L * u - .9)), G1, 1.4) for u in ((i + .6) / (bands + .6) for i in range(bands))]
    if guard:
        with obj(s) as p: p.poly(P((-w - 2.4, 1.6), (-w - .6, -1.2), (w + .6, -1.2), (w + 2.4, 1.6)), W); p.line(P((-w - 2.4, 1.6), (w + 2.4, 1.6)), G1, 1.5); p.line(P((0, 2), (0, 6)), B1, 2); p.oval(*P((0, 6.6))[0], 1.2, G1)
    return P((0, -L))[0]


# ---------------------------------------------------------------- Extra: still
def bow_(f):                                             # the ribbon her sister tied: royal blue satin, gold edge, one big proud bow
    s = rosy("Extra", hi=(255, 244, 238), lo=(248, 150, 180))
    for v in (-1, 1):
        with obj(s) as p: ribbon(p, bez((16 + v, 15), (16 + v * 6, 20), (16 + v * 5.4, 30), 8), 5.4, 6.4)
    for v in (-1, 1):
        P = loc(16, 13, 1, 0, v)
        with obj(s) as p: p.poly(P((1, 0), (4, -5), (9, -8.6), (13.4, -7.6), (14, -1), (12.6, 6), (8.6, 6.6), (4, 4)), G1); p.poly(P((1.6, 0), (4.6, -4), (9, -7.2), (12.4, -6.2), (12.8, -1), (11.6, 4.8), (8.4, 5.2), (4.4, 3)), B1); p.poly(P((3, -1), (6, -4), (9.6, -6), (11.4, -5), (8, -2)), B2 if v > 0 else B3); p.poly(P((2, .6), (7, .4), (11.6, 1), (8.6, 3.6), (4.6, 2.4)), B0); p.line(P((2, 0), (8, -.6)), B2, .9)
    with obj(s) as p: p.rect(12.6, 9, 19.4, 17, G1, 2); p.rect(13.4, 9.8, 18.6, 16.2, B1, 1.6); p.rect(13.6, 10, 16, 15, B2, 1.2); heart(p, 16, 13, 2.2, W)
    return done(s)
def buckle(f):                                           # the buckle of her belt: gold, and a real star has moved into it
    s = sky("Extra", RIM, 0, (255, 236, 236), (244, 164, 188), (16, 14), 20)
    with obj(s) as p: p.rect(0, 9.6, 32, 22.4, G1); p.rect(0, 11, 32, 21, W); p.rect(0, 17, 32, 21, (214, 212, 232)); [p.oval(x, 16, 1.2, G1) for x in (4.6, 27.4)]
    with obj(s) as p: q = [(16 + 11.4 * cos(a), 16 + 11.4 * sin(a)) for a in (tau * (i + .5) / 8 for i in range(8))]; p.poly(q, G1); p.poly([(16 + (x - 16) * .9 - .4, 16 + (y - 16) * .9 - .5) for x, y in q], G2); p.poly([(16 + (x - 16) * .74, 16 + (y - 16) * .74) for x, y in q], B1); p.poly([(16 + (x - 16) * .74, 16 + (y - 16) * .74) for x, y in q[3:7]], B2)
    with obj(s) as p: p.star(16, 16.4, 8, C1, n=5, inner=.48); p.star(16, 16.4, 4, W, n=5, inner=.5)
    glow(s, 16, 16, 7, (24, 24, 30)); return done(s)
def toes(f):                                             # up on the toes: a white boot with gold heel and cap, seen from the side, stands on nothing but one small cloud
    s = blue("Extra", hi=(255, 236, 242), lo=(120, 164, 244), mid=(14, 18))
    with obj(s) as p: puffs(p, [(9, 29.4, 3.4), (26, 29.4, 3), (13.6, 28.8, 4), (22.4, 28.8, 4), (18, 29, 4.4)], ((236, 150, 186), (255, 214, 226), W))
    with obj(s) as p: p.poly([(6.6, 17.6), (10.6, 18.8), (8.2, 23.4), (6, 22.6)], G1)
    with obj(s) as p: p.poly([(8, 2), (17, 2), (16.6, 8), (17.6, 11.4), (21.4, 15), (23, 19), (22.4, 24), (21, 27), (18.4, 26.6), (17, 23), (14.4, 20.4), (10.4, 19.4), (6.4, 18.4), (5.6, 15.6), (7.4, 12), (8, 7)], (200, 200, 234)); p.poly([(8, 2), (13.6, 2), (13.4, 8), (14.6, 12.4), (18.4, 16), (20, 20), (19.8, 26), (18.4, 26.6), (17, 23), (14.4, 20.4), (10.4, 19.4), (6.4, 18.4), (5.6, 15.6), (7.4, 12), (8, 7)], W); p.poly([(17, 23), (22.6, 22), (22.4, 24), (21, 27.4), (18.4, 27)], G1); [p.line([(x, y), (x + 4.6, y - 2.6)], P1, 1.3) for x, y in ((12.6, 11.6), (14.4, 14.6), (16.6, 17.8))]
    with obj(s) as p: p.poly([(6.4, 3), (19, 3), (18.2, 7.4), (7, 7.4)], G1); p.line([(6.8, 3.8), (18.4, 3.8)], G3, 1.4)
    with obj(s) as p: [p.poly([(18, 5.4), (22, 5.4 + v * 3 - 1), (26, 5.4 + v * 2.4), (23, 5.4 + v * .4 + .4)], B1 if v > 0 else B2) for v in (-1, 1)]
    dots(s, [(26, 14), (5, 25), (25, 20), (10, 24)], W); return done(s)
# ---------------------------------------------------------------- Unique row
def champion(f):                                         # the champion of the sky fair: a big smile, a wink (6-8), the crystal wings flutter and confetti comes down
    T = tau * f / F; w = 6 <= f <= 8; y = 5 + round(.7 * sin(T * 2)); s = rosy("Unique", f, (255, 246, 230), (250, 160, 186)); rays(s, 16, 15, 21, T / 10, 10, W, .35)
    for v in (-1, 1):
        with obj(s) as p: ribbon(p, bez((16 + v * 4, 28), (16 + v * 10, 22 + 2 * sin(T + v)), (16 + v * 15, 29 + 2 * sin(T + v)), 8), 4.6)
    r = list(FACE)
    if w:
        for k, v in WINK.items(): r[k] = v
    fl = sin(T * 4) > 0; r = [("." if fl and i < 5 and c in "Cc" and abs(j - 9) == 9 else c) for i, l in enumerate(r) for j, c in enumerate(l)]; r = ["".join(r[i * 20:i * 20 + 20]) for i in range(len(FACE))]; px(s.im, r, 6, y, FC)
    if w: small_star(s.im, 7, 15, G2, 7 if f == 7 else 5)
    q = random.Random(4); d = ImageDraw.Draw(s.im)
    for i in range(12): x, yy = q.choice((q.uniform(4, 8), q.uniform(24, 28))), 4 + (q.uniform(0, 24) + 24 * f / F) % 24; d.point((round(x + sin(T + i)), round(yy)), fill=(B2, G2, W, P1)[i % 4] + (255,))
    return done(s)


# ---------------------------------------------------------------- the seven attacks of the wheel
def paces(f):                                            # the lance grows, pace by pace, until it goes right across the field (5): clear as glass, gold bands round it; then it breaks into light (9)
    u = key(f, (0, .22), (5, 1), (8, 1), (15, .18)) if f < 9 or f > 12 else 0; b = (f - 8) / 5 if 9 <= f <= 12 else 0; s = rosy("Unique", f, (255, 244, 240), (246, 150, 188), (22, 10)); A = (4, 27); D = (24, -23); L = 33 * u; a = 1.571 - .7845
    if f in (5, 6): rays(s, 25, 7, 12, f * .2, 8, W, .5)
    if b:
        with obj(s) as p: shards(p, 15, 17, b, 17, 14, (C1, W, P3, G2), 3.4)
        return done(s)
    P = loc(4.6, 27.4, 1, a); w = 4.8
    with obj(s) as p: p.poly(P((-w, -3), (0, -L), (w, -3)), C1); p.poly(P((0, -3), (0, -L), (w, -3)), C0); p.poly(P((-w * .8, -3), (0, -L), (-w * .2, -3)), W); [p.line(P((-w * (1 - t) - .5, -L * t + 1), (w * (1 - t) + .5, -L * t - 1)), G1, 1.7) for t in (.28, .5, .72) if u > .5]
    with obj(s) as p: p.poly(P((-8, 0), (-5.6, -4), (5.6, -4), (8, 0)), W); p.line(P((-8, 0), (8, 0)), G1, 2); p.star(*P((0, -2))[0], 2.6, B2, n=4, inner=.45)
    x, y = P((0, -L))[0]
    if u > .9: 
        with obj(s) as p: p.star(min(x, 26), max(y, 6), 4.4 + (f % 2), G2, n=4, inner=.35); p.oval(min(x, 26), max(y, 6), 1.4, W)
    return done(s)
def swan(f):                                             # a swan of clear glass with a crown a little too big for it: three beats of the wings, and it bows
    T = tau * f / F; b = sin(T * 2); s = blue("Unique", f, (255, 236, 240), (110, 154, 240), (20, 14)); bow = max(0, sin(T - 2.6)) * 2.4; y = 20 - .8 * b
    @contextmanager
    def part(outline=True):                              # drawn at full size, set 14 percent smaller and further in
        p = Pen(); yield p; k = .86; w = round(256 * k); im = p.im.resize((w, w), 0); p.im.paste((0, 0, 0, 0), (0, 0, 256, 256)); p.im.paste(im, (round(4.6 * 8), round(4.4 * 8))); s.put(p, outline)
    with obj(s) as p: p.oval(16, 29, 13, B2, 3); p.line([(5, 28.6), (11, 29.2)], W, 1); p.line([(20, 29.2), (27, 28.4)], W, 1)
    def wing(dx, c):
        with part() as p: q = [(0, 2), (2, -5 - 3 * b), (7, -11 - 5 * b), (13, -12 - 6 * b), (12, -8 - 4 * b), (13.4, -6 - 2 * b), (10.6, -3 - b), (11, 0), (7, 1), (6, 3.6)]; p.poly([(15 + dx + a, y + d) for a, d in q], c[0]); p.poly([(15 + dx + a * .84 + .4, y + d * .84) for a, d in q[:5]] + [(20 + dx, y - 3)], c[1]); [p.line([(17 + dx, y - 1), (15 + dx + a * .9, y + d * .9)], c[2], .9) for a, d in (q[3], q[5], q[7])]
    wing(1.6, (C0, (178, 190, 236), C1))
    with part() as p: p.poly([(6, y + 1), (10, y - 1.4), (18, y - 1), (25, y + 1), (28, y - .4), (26, y + 5), (21, y + 8), (12, y + 8), (7, y + 5.4)], C1); p.poly([(6.6, y + 1.4), (10, y - .6), (18, y), (23, y + 2), (14, y + 4), (8, y + 4)], W); p.poly([(10, y + 6), (22, y + 5.6), (20, y + 7.6), (12, y + 7.6)], C0)
    nx, ny = 6.6 - bow * .6, 9.4 + bow * 2
    with part() as p: q = bez((9, y + 3), (3.4, y - 5), (nx + 2.4, ny + 1), 10); band(p, q, 5, 3.8, C1); band(p, [(a - .6, d) for a, d in q], 2.6, 1.6, W); p.oval(nx + 2, ny, 3.3, C1); p.oval(nx + 1.6, ny - .4, 2.5, W); p.poly([(nx - .4, ny - 1), (nx - 4, ny + 1.8), (nx + .2, ny + 2.2)], P1)
    with part(False) as p: p.oval(nx + 1.4, ny - .3, .9, B0)
    with part() as p: p.poly([(nx - .8, ny - 2), (nx - 1.6, ny - 6.8), (nx + .7, ny - 4.6), (nx + 2.2, ny - 7.6), (nx + 3.8, ny - 4.6), (nx + 6, ny - 6.8), (nx + 5.2, ny - 2)], G2); p.line([(nx - .8, ny - 2.4), (nx + 5.2, ny - 2.4)], G1, 1.3)
    wing(-1.4, (C1, W, B3)); return done(s)
def sugar(f):                                            # a handful of sugar stars: the big pink one hops twice, is delighted, bursts into sparks (9), and there is always another one
    y = (0, -3.6, -5, -3.6, 0, -4, -5.6, -4, 0)[f] if f < 9 else 0; sq = 1.14 if f in (0, 4, 8) else .96; g = min(1, (f - 11) / 4) if f > 11 else 1; u = (f - 8) / 4 if 9 <= f <= 12 else 0; s = sky("Unique", RIM, f, (255, 250, 226), (252, 178, 176), (16, 14), 21)
    def konpeito(x, y, r, c, a=0, sx=1, face=True):
        with obj(s) as p: [p.oval(x + sin(q) * r * .86 * sx, y - cos(q) * r * .86 / sx, r * .27, dim(c, .28) if cos(q - .8) < -.2 else lit(c, .25)) for q in (a + tau * i / 8 for i in range(8))]; p.oval(x, y, r * .74 * sx, c, r * .74 / sx); p.oval(x - r * .12, y - r * .16, r * .54 * sx, lit(c, .4), r * .46 / sx); p.oval(x - r * .34, y - r * .42, r * .17, W)
        if face and r > 6:
            with obj(s, False) as p: [p.oval(x + v * r * .3, y + .4, 1, P0, 1.4) for v in (-1, 1)]; [p.oval(x + v * r * .58, y + 2.6, 1.1, (255, 110, 140), .7) for v in (-1, 1)]; p.poly([(x - 1.6, y + 2.4), (x + 1.6, y + 2.4), (x, y + 4.4)], P0)
    konpeito(7, 24.6 - max(0, sin(tau * f / 8)) * 3, 4.6, B2, .2); konpeito(25.4, 24.8 - max(0, sin(tau * f / 8 + 2)) * 3, 4.4, G2, .5); 
    if u:
        with obj(s) as p: shards(p, 16, 17, u, 17, 14, (P2, W, G2, P1), 3.6)
        if u < .3:
            with obj(s) as p: p.star(16, 16, 10, W, n=9, inner=.6)
        return done(s)
    if g > .1: konpeito(16, 27.4 - 10.6 * g + y * .8, 11 * g, P2, .1 * sin(tau * f / 8), sq)
    return done(s)
def music_box(f):                                        # a music box as large as a chest opens (1-4): a mirror in the lid, and she turns in there on one toe to four notes
    o = key(f, (0, 0), (4, 1), (12, 1), (15, .04)); T = tau * f / 8; s = rosy("Unique", f, (255, 244, 226), (238, 150, 190)); y0 = 21.6
    if o > .1:
        with obj(s) as p: h = 18.4 * o; p.poly([(5, y0), (27, y0), (28.4, y0 - h), (3.6, y0 - h)], G1); p.poly([(6.4, y0), (25.6, y0), (26.8, y0 - h + 1.4), (5.2, y0 - h + 1.4)], (128, 160, 236)); p.poly([(6.4, y0), (12, y0), (19, y0 - h + 1.4), (9, y0 - h + 1.4)], (186, 212, 255))
    if o > .6:
        L = Lay(); px(L.im, MINI, 11, 0, MC); k = cos(T); w = max(3, round(10 * abs(k))); im = L.im.crop((11, 0, 21, 14)); im = (im if k > 0 else im.transpose(0)).resize((w, 14), 0); q = Image.new("RGBA", (32, 32)); q.paste(im, (16 - w // 2, 8 + (f % 4 == 0))); s.paste(q)
        for i in range(2):
            v = (f / 8 + i * .5) % 1; x = 6.6 + 17 * i + sin(tau * v) * .8; yy = 19 - 11 * v
            with obj(s) as p: c = P0 if i else B0; p.oval(x, yy + 2, 1.6, c); p.line([(x + 1.2, yy + 2), (x + 1.2, yy - 2), (x + 2.8, yy - 1)], c, 1.1)
    with obj(s) as p: p.rect(3.4, y0, 28.6, 30, P0, 1); p.rect(3.4, y0, 28.6, 28.8, P1, 1); p.rect(3.8, y0 + .4, 28.2, y0 + 2.2, G1); [p.oval(x, 26.4, 1.1, G2) for x in (8, 24)]; heart(p, 16, 26, 2.6, G2)
    if o <= .1:
        with obj(s) as p: p.rect(3, y0 - 4.4, 29, y0, P1, 1.6); p.rect(3.4, y0 - 4, 28.4, y0 - 2.6, P2, .6)
    return done(s)
def kaleido(f):                                          # a round window of coloured glass, pink, blue and gold, that turns with a click every four frames and never shows the same star twice
    c, k = f // 4, f % 4; a = (0, .06, .2, .42)[k] * tau / 6; s = rosy("Unique", f); al = (0, 0, .25, .7)[k]; lead = (52, 36, 92)
    S = [(P2, B2, 9.6, 5.4, G2), (B2, G2, 8.4, 7, W), (G2, P1, 9.8, 4.6, B2), (W, (150, 110, 226), 8.8, 6.2, P1)]; A, B = S[c], S[(c + 1) % 4]; m = lambda i: mix(A[i], B[i], al); r, w = [A[i] + (B[i] - A[i]) * al for i in (2, 3)]
    with obj(s) as p: p.oval(16, 16, 12.6, G0); p.oval(15.6, 15.6, 12.1, G1); p.oval(15.2, 15.2, 11.4, G2); p.oval(16, 16, 10.6, m(1))
    with obj(s, False) as p:
        for i in range(6): P = loc(16, 16, 1, a + tau * i / 6); p.poly(P((0, -5), (-2.4, -8.4), (0, -10.6), (2.4, -8.4)), lit(m(1), .55)); p.line(P((0, -5), (0, -10.6)), lead, .7)
    for h in (0, 1):
        with obj(s) as p:
            for i in range(h, 6, 2): P = loc(16, 16, 1, a + tau * (i + .5) / 6); p.poly(P((0, 0), (-w / 2, -r * .6), (0, -r), (w / 2, -r * .6)), dim(m(0), .18)); p.poly(P((0, 0), (-w / 2, -r * .6), (0, -r)), lit(m(0), .4))
    with obj(s) as p: p.oval(16, 16, 2.6, m(4)); p.oval(15.6, 15.6, 1.1, W)
    with obj(s) as p: [p.oval(16 + 12 * sin(q), 16 - 12 * cos(q), 1.4, B2 if i % 2 else P1) for i, q in enumerate(tau * i / 8 + .39 for i in range(8))]
    if k == 0: small_star(s.im, *((10, 10), (22, 10), (21, 22), (10, 21))[c], W, 7)
    return done(s)
def firework(f):                                         # a fat rocket in pink and white stripes goes up (0-4), and the sky answers with a great pink heart and a small blue one in it
    s = sky("Unique", RIM, f, (206, 190, 250), (92, 96, 200), (16, 14), 20); T = tau * f / F
    if f < 5 or f == 15:
        y = {15: 20, 0: 17, 1: 14, 2: 9, 3: 3, 4: -4}[f]; P = loc(16, y, 1, .12 * sin(f * 2))
        with obj(s) as p: p.line(P((3.4, 0), (3.4, 19)), G0, 1.4); flame(p, *P((0, 10))[0], -11 - 2 * (f % 2), 6, s.t * 3, (P1, G1, G3))
        with obj(s) as p: p.rect(16 - 4, y - 4, 16 + 4, y + 10, W); [p.poly([(12, y + a + 3), (20, y + a - 1), (20, y + a + 1.6), (12, y + a + 5.6)], P1) for a in (-3, 2, 7) if a < 5]; p.rect(18.4, y - 4, 20, y + 10, P0, .4); p.poly([(10.4, y - 3.4), (16, y - 11), (21.6, y - 3.4)], B1); p.poly([(10.4, y - 3.4), (16, y - 11), (15, y - 3.4)], B2); p.rect(12, y + 8.4, 20, y + 10.6, G1)
        return done(s)
    u = min(1, (f - 4) / 3); u = u * (2 - u); fade = max(0, (f - 10) / 5); fall = 3 * fade; R = 11.4 * u; y = 15.4 + fall
    if f == 5:
        with obj(s) as p: p.star(16, 14, 11, W, n=10, inner=.5)
    if fade < .5:
        with obj(s, fade < .3) as p: heart(p, 16, y, R, P1); heart(p, 15.6, y - .6, R * .88, P2); heart(p, 16, y - .2, R * .66, mix((120, 112, 216), (92, 96, 200), .5)); [p.oval(16 + v * R * .55, y - R * .62, R * .13, W) for v in (-1,)]
        if f > 5:
            with obj(s) as p: k = min(1, (f - 5) / 2); heart(p, 16, y, 5.4 * k, B2); heart(p, 15.5, y - .6, 3.2 * k, B3)
        for i in range(10):                              # sparks that leave the heart
            q = tau * i / 10 + .3; r = R * (1.12 + .05 * (f % 2))
            f > 6 and dots(s, [(16 + sin(q) * r, 14 - cos(q) * r * .95 + fall)], (G2, W, P3)[i % 3])
    else:
        with obj(s) as p: [p.oval(16 + sin(q) * 11, y - cos(q) * 9 + (i % 3), 1.8 * (1.5 - fade), (P2, W, B2)[i % 3]) for i, q in enumerate(tau * i / 11 for i in range(11))]
    return done(s)
def prize(f):                                            # a rosette as big as a cartwheel: pink and white pleats open like a fan, the gold star in the middle turns, two tails flutter; first prize, for everyone
    o = key(f, (0, .3), (5, 1), (11, 1), (15, .34)); T = tau * f / F; s = blue("Unique", f, (250, 246, 255), (130, 168, 244), (16, 13)); n = 14
    for v in (-1, 1):
        w = 1.2 * sin(T * 2 + v)
        with obj(s) as p: q = [(16 + v * .6, 16), (16 + v * 6, 17), (16 + v * (8.4) + w, 30), (16 + v * 5.4 + w, 27.4), (16 + v * 2.2 + w, 30)]; p.poly(q, G1); p.poly([(16 + v * 1.4, 16), (16 + v * 5.2, 17), (16 + v * 7 + w, 28), (16 + v * 5.2 + w, 26.2), (16 + v * 3 + w, 28.4)], B1 if v > 0 else B2)
    R = 5 + 5.8 * o
    if o > .8: rays(s, 16, 13.4, 19, T / 6, 9, W, .4)
    with obj(s) as p:
        for i in range(n): a = tau * i / n + .5 * (1 - o); P = loc(16, 12.6, 1, a); w = R * .27; p.poly(P((0, 0), (-w, -R + 1.4), (0, -R), (w, -R + 1.4)), P1 if i % 2 else W); p.line(P((w * .8, -R + 2), (0, -5)), P0 if i % 2 else P3, .6)
    with obj(s) as p: p.oval(16, 12.6, 6, G1); p.oval(15.7, 12.2, 5.3, G2); p.oval(16, 12.6, 4.7, B1); p.oval(15.6, 12, 3.8, B2)
    with obj(s) as p: p.star(16, 12.8, 4.6, G2, a=.35 * sin(T), n=5, inner=.48)
    if 5 <= f <= 10: small_star(s.im, *((7, 7), (25, 8), (24, 21), (8, 20), (7, 7), (25, 8))[f - 5], W, 5 + 2 * (f % 2))
    return done(s)


# ---------------------------------------------------------------- Ultimate row
def shards(p, x, y, u, r, n, cs, k=3): R = random.Random(11); [p.poly(loc(x + sin(q) * r * v * u, y - cos(q) * r * v * u + 9 * u * u, k * (1.15 - u), q + u * 4)((0, -1.5), (.95, 0), (0, 1.5), (-.95, 0)), cs[i % len(cs)]) for i, (q, v) in enumerate((R.uniform(-1.9, 1.9), R.uniform(.35, 1)) for _ in range(n))]
def finale(f):                                           # the grand finale: she holds First Light up as far as she can, and at its tip a star opens in pink, gold and blue as wide as the picture
    T = tau * f / F; u = key(f, (0, .3), (6, 1), (10, 1), (15, .36)); s = sky("Ultimate", RIM, f, mix((255, 214, 224), (255, 250, 232), u), mix((150, 126, 214), (244, 140, 186), u), (20, 11), 22); tx, ty = 20.4, 11
    with obj(s, False) as p: [p.poly(loc(tx, ty, 1, T / 12 + tau * i / 12)((0, 0), (-3.4, -26), (3.4, -26)), (mix(P1, P2, .4), G2, B2)[i % 3]) for i in range(12)] if u > .85 else None
    with obj(s) as p: [p.poly(loc(tx, ty, 1, T / 12 + tau * (i + .5) / 6)((-3.4 * u, -3), (0, -4 - 9.4 * u), (3.4 * u, -3)), (B2, P1)[i % 2]) for i in range(6)]
    with obj(s) as p: [p.poly(loc(tx, ty, 1, T / 12 + tau * i / 6)((-2.8 * u, -2), (0, -4 - 7.4 * u), (2.8 * u, -2)), G2) for i in range(6)]; p.oval(tx, ty, 1.6 + 3.2 * u, W)
    P = loc(13.4, 22.6, 1, .54)
    with obj(s) as p: p.poly(P((-2.2, 0), (0, -13), (2.2, 0)), C1); p.poly(P((-1.8, 0), (0, -12.6), (0, 0)), W); p.line(P((-1.8, -3.4), (1.8, -4.6)), G1, 1.4)
    with obj(s) as p: p.poly(P((-3.8, 1.4), (-2.6, -1), (2.6, -1), (3.8, 1.4)), G1)
    px(s.im, MINI, 4, 14 + round(.5 * sin(T * 2)), MC)
    with obj(s) as p: p.line([(12, 25), (14, 23.4)], W, 2.2)
    glow(s, tx, ty, 5, (30, 28, 24)); return done(s)
# ---------------------------------------------------------------- the three attacks of the Ultimate
def comet(f):                                            # she is the comet: a head of white light with a crystal heart in it, three broad satin tails, pink, gold and blue; it rushes straight across the sky
    T = tau * f / F; s = sky("Ultimate", RIM, f, (190, 176, 246), (76, 78, 190), (22, 20), 23); x, y = 20 + 1 * sin(T * 2), 20 + 1 * sin(T * 2); d = ImageDraw.Draw(s.im); R = random.Random(2)
    for i in range(7): a, b = R.uniform(0, 30), R.uniform(0, 30); k = (f * 3.75 * (1 + i % 2)) % 30; X, Y = (a - k) % 30 + 1, (b - k) % 30 + 1; d.line((X, Y, X + 2, Y + 2), fill=(230, 222, 255, 255))
    for i, (c0, c1, off) in enumerate(((B1, B2, 7.4), (G1, G2, -7.4), (P1, P2, 0))):
        with obj(s) as p:
            q = [(x - 1.6 * t + (off * .5 + 1.5 * sin(t * .5 - T * 2 + i)) * min(1, t / 5) * .7, y - 1.6 * t - (off * .5 + 1.5 * sin(t * .5 - T * 2 + i)) * min(1, t / 5) * .7) for t in range(0, 15)]; band(p, q, 9.6, 3.6, c0); band(p, q, 5.6, 1.8, c1); band(p, [(a - .4, b - .4) for a, b in q], 1.8, .6, W)
    with obj(s) as p: p.oval(x, y, 8, P2); p.oval(x + .5, y + .5, 7, (255, 236, 236)); p.oval(x + .8, y + .8, 5.8, W)
    with obj(s) as p: heart(p, x + .6, y + .8, 4.6 + .5 * sin(T * 4), P1, -.78); heart(p, x + .1, y + .3, 2.6, P3, -.78)
    [small_star(s.im, *q, W, 5) for q in (((26, 27), (28, 22), (22, 28))[f % 3:f % 3 + 1])]; glow(s, x, y, 9, (24, 22, 26)); return done(s)
def chandelier(f):                                       # a chandelier of gold and crystal, wide as a dance floor: it sways (0-3), the chain says one short word (4), it comes down and bursts like a glass bell (8); a new one is let down
    y = {5: 3, 6: 9, 7: 16, 13: -26, 14: -12, 15: -3}.get(f, 0); a = .12 * sin(tau * f / 4) if f < 5 else .06 * (f - 4) if f < 8 else 0; cr = 8 <= f <= 12; u = (f - 7) / 5; s = sky("Ultimate", RIM, f, (255, 246, 222), (226, 130, 176), (16, 18), 21); P = loc(16, 4 + y, 1, a); d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=(250, 214, 226, 255))
    if cr:
        with obj(s) as p: u < .5 and (p.star(16, 24, 15 * (1 - u) + 3, G2, n=11, inner=.55), p.star(16, 24, 9 * (1 - u) + 2, W, n=11, inner=.6))
        with obj(s) as p: shards(p, 16, 24, u, 22, 16, (C2, P2, C1, G2, B3), 3.4)
        return done(s)
    with obj(s) as p: [p.oval(*P((0, -4 + i * 2.6))[0], 1.2, G1 if i % 2 else G2, 1.5) for i in range(4 if f < 4 or f > 12 else 1)]
    with obj(s) as p: p.oval(*P((0, 6))[0], 2.4, G1); p.line(P((0, 6), (0, 19)), G1, 2.6); p.line(P((-.6, 6), (-.6, 18)), G3, .9); [p.line(P((0, 7), (v * 12, 15)), C1, 1.2) for v in (-1, 1)]
    with obj(s) as p: p.poly(P((-12.6, 14), (12.6, 14), (9.4, 18.4), (-9.4, 18.4)), G1); p.poly(P((-12.6, 14), (12.6, 14), (12, 15.4), (-12, 15.4)), G3); p.poly(P((-7, 18), (7, 18), (4, 21), (-4, 21)), G1); p.line(P((-6.6, 18.6), (6.6, 18.6)), G2, 1)
    for i, x in enumerate((-10.8, -5.4, 5.4, 10.8)):
        with obj(s) as p: p.poly(P((x - 1.2, 14), (x + 1.2, 14), (x + 1.2, 9.6), (x - 1.2, 9.6)), P1 if i % 2 else P2)
        with obj(s) as p: X, Y = P((x, 9.8))[0]; flame(p, X, Y, 5.4 + .6 * ((f + i) % 2), 3.2, s.t * 3 + i * .3, ((250, 150, 60), G2, W))
    with obj(s) as p: [p.poly(P((x, h), (x + 1.4, h + 2.2), (x, h + 4.6), (x - 1.4, h + 2.2)), (C2, B3)[i % 2]) for i, (x, h) in enumerate(((-10.4, 17.4), (-6.4, 20), (0, 21), (6.4, 20), (10.4, 17.4)))]
    return done(s)
def carousel(f):                                         # the last ride of the carousel: under a striped canopy the white horse goes up and down on its golden pole, another one passes behind, the lamps run round
    T = tau * f / F; s = sky("Ultimate", RIM, f, (255, 244, 224), (246, 156, 190), (16, 16), 20); y = 18.6 + 1.6 * cos(T * 2); d = ImageDraw.Draw(s.im)
    bx = 34 - 36 * f / F
    with obj(s) as p: p.line([(bx, 8), (bx, 28)], G1, 1.2)
    with obj(s) as p: q = 17 - 1.6 * cos(T * 2); p.poly([(bx - 5, q - 1), (bx + 4, q - 1), (bx + 5, q + 3), (bx - 4, q + 3.4)], B2); p.poly([(bx - 6, q - 6), (bx - 2.6, q - 5), (bx - 2, q), (bx - 5, q), (bx - 5.4, q - 3), (bx - 8, q - 2.6)], B2); [p.line([(bx + a, q + 2), (bx + a + b, q + 6.6)], B1, 1.6) for a, b in ((-3, -1.6), (3, 1.6))]
    with obj(s) as p: p.poly([(2, 31), (3, 27.4), (29, 27.4), (30, 31)], G1); p.line([(3, 28), (29, 28)], G3, 1.1)
    with obj(s) as p: p.line([(16.6, 6), (16.6, 28)], G1, 2); p.line([(16.2, 6), (16.2, 28)], G3, .8)
    P = loc(16, y, 1, -.08 * sin(T * 2))
    with obj(s) as p: q = bez(P((8, -2))[0], P((13, -2 + sin(T * 2)))[0], P((11.6, 6))[0], 7); band(p, q, 3.4, 1.8, P1); band(p, [(a - .5, b - .3) for a, b in q[:-1]], 1.5, .8, P2)
    with obj(s) as p: [p.line(P((a, 2), (a + b, 5.4), (a + b + c, 8)), (206, 204, 228), 2.2) for a, b, c in ((-5, -3.4, 2), (6, 2, 2.6))]
    with obj(s) as p: p.poly(P((-7, -2), (-3, -3.6), (4, -3), (8.6, -3.4), (9.6, 0), (8, 3.4), (2, 3), (-4, 4), (-7, 2)), (214, 212, 234)); p.poly(P((-7, -2), (-3, -3.6), (4, -3), (8.4, -3), (6, .4), (-2, .8), (-7, .8)), W); [p.line(P((a, 2.4), (a + b, 6), (a + b + c, 9)), W, 2.4) for a, b, c in ((-3.6, -2.4, 3), (7.6, 1, -2))]
    with obj(s) as p: p.poly(P((-3.4, -2), (-7.4, 1), (-9.4, -4), (-9.4, -7.4), (-13, -5), (-14.4, -7), (-11, -11.4), (-8, -13), (-7.2, -11), (-4.4, -8)), W); p.poly(P((-3.4, -2), (-6, -2), (-7.4, -8), (-7.2, -11), (-4.4, -8)), (214, 212, 234))
    with obj(s) as p: p.poly(P((-7.6, -12.6), (-4.6, -11.4), (-1.6, -7), (-.6, -2.4), (-3, -3), (-4.4, -7.4), (-7, -10.4)), P1); p.poly(P((-7, -12), (-4.6, -10.6), (-2.6, -7), (-4, -7)), P2)
    with obj(s) as p: p.poly(P((-3, -4), (4.6, -3.6), (4, 1.4), (-2.6, 1.4)), G1); p.poly(P((-2.2, -3.8), (3.8, -3.4), (3.2, .6), (-1.8, .6)), B1); p.line(P((-9.4, -6.6), (-12.4, -8.8)), B1, 1); p.star(*P((-8.6, -12.4))[0], 2, G2, n=5, inner=.5)
    with obj(s, False) as p: p.oval(*P((-10.4, -9))[0], .7, K, 1)
    n = 8; k = f / F * 2
    with obj(s) as p: p.poly([(2, 9), (2, 3), (30, 3), (30, 9)], W); [p.poly([(2 + (i + k % 1 * 2 - 2) * 28 / n + 0, 2), (2 + (i + 1 + k % 1 * 2 - 2) * 28 / n, 2), (2 + (i + 1 + k % 1 * 2 - 2) * 28 / n, 7), (2 + (i + .5 + k % 1 * 2 - 2) * 28 / n, 9.8), (2 + (i + k % 1 * 2 - 2) * 28 / n, 7)], P1 if i % 2 else W) for i in range(n + 3)]; p.line([(2, 6.6), (30, 6.6)], G1, 1.4)
    dots(s, [(x, 6) for x in range(4 + f % 2, 28, 2)], G3); return done(s)


ICONS = [
    ("lancer_lucky_ribbon", "Lucky Ribbon", "Extra", "Passive. The royal blue satin bow with its gold edge.", bow_),
    ("lancer_star_in_the_buckle", "Star in the Buckle", "Extra", "Passive. A real star has moved into her gold belt buckle.", buckle),
    ("lancer_up_on_the_toes", "Up on the Toes", "Extra", "Passive. A white boot stands on its toe on one small cloud.", toes),
    ("lancer_champion_of_the_sky_fair", "Champion of the Sky Fair", "Unique", "Her face: a big smile and a wink, confetti comes down. Six passives and seven attacks.", champion),
    ("lancer_twelve_paces_of_crystal", "Twelve Paces of Crystal", "Unique", "Attack. The crystal lance grows right across the field.", paces),
    ("lancer_swan_in_a_paper_crown", "Swan in a Paper Crown", "Unique", "Attack. A glass swan with a crown too big for it beats its wings.", swan),
    ("lancer_handful_of_sugar_stars", "Handful of Sugar Stars", "Unique", "Attack. A big pink sugar star hops twice and bursts.", sugar),
    ("lancer_the_music_box_opens", "The Music Box Opens", "Unique", "Attack. The box opens and she turns in it on one toe.", music_box),
    ("lancer_kaleidoscope", "Kaleidoscope", "Unique", "Attack. A round window of coloured glass clicks from star to star.", kaleido),
    ("lancer_firework_with_a_heart", "Firework With a Heart", "Unique", "Attack. A striped rocket, then a pink heart with a blue one in it.", firework),
    ("lancer_first_prize_for_everyone", "First Prize for Everyone", "Unique", "Attack. A rosette as big as a cartwheel opens its pleats.", prize),
    ("lancer_grand_finale", "Grand Finale", "Ultimate", "She holds up the lance, and at its tip opens a star in pink, gold and blue. Two passives and three attacks.", finale),
    ("lancer_comet_charge", "Comet Charge", "Ultimate", "Attack, the big one. A comet with a crystal heart and three satin tails.", comet),
    ("lancer_the_chandelier_comes_down", "The Chandelier Comes Down", "Ultimate", "Attack. A gold and crystal chandelier falls and bursts.", chandelier),
    ("lancer_last_ride_of_the_carousel", "Last Ride of the Carousel", "Ultimate", "Attack. The white horse goes up and down under the striped canopy.", carousel),
]
if __name__ == "__main__": run(HERE, ICONS, "Celestial Lancer")
