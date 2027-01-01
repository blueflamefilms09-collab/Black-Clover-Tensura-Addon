"""Nightfall Huntress icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "dragonbane_templar"))
from ur_tools import *
RIM, VIOL = (222, 188, 100), (150, 96, 206)
V0, V1, V2, V3 = (38, 24, 66), (70, 44, 118), (112, 74, 172), (170, 128, 224)                # violet cloth
G0, G1, G2, G3 = (150, 96, 40), (222, 162, 60), (252, 212, 104), (255, 246, 196)          # gold of the bow
M0, M1, M2 = (196, 190, 214), (240, 232, 226), (255, 252, 236)                            # moon
SK, SKD = (236, 202, 188), (194, 146, 146)
STILL = {"huntress_the_dark_hunts_with_me": 6, "huntress_put_out_the_lanterns": 4, "huntress_a_bat_for_every_hat": 2, "huntress_snare_with_silver_bells": 7, "huntress_a_black_cat_crosses": 6, "huntress_hunters_blind": 7, "huntress_moon_in_the_well": 7, "huntress_twelve_arrows_at_midnight": 6, "huntress_before_the_moon_is_up": 7, "huntress_night_without_moon": 6, "huntress_pull_down_the_sky": 5, "huntress_the_moon_swings_low": 5}
def done(s): return finish(s, VIOL)
def dusk(kind, f=0, hi=(214, 190, 240), lo=(92, 76, 168), mid=(16, 12), R=21): return sky(kind, RIM, f, hi, lo, mid, R)      # violet evening, light enough for black things
def moonlit(kind, f=0, hi=(255, 244, 214), lo=(140, 120, 206), mid=(16, 14), R=20): return sky(kind, RIM, f, hi, lo, mid, R)
def moon_(p, x, y, r, c=(M0, M1, M2)):
    p.oval(x, y, r, c[0]); p.oval(x - r * .08, y - r * .08, r * .9, c[1]); p.oval(x - r * .22, y - r * .22, r * .62, c[2]); [p.oval(x + a * r, y + b * r, q * r, c[0]) for a, b, q in ((.42, .3, .2), (-.36, .44, .15), (.3, -.42, .13), (-.5, -.16, .1))]
def crescent(p, x, y, r, a, c=(G0, G1, G2), t=.62):     # golden crescent; a turns it (0 = open to the right)
    P = loc(x, y, r, a); o = [(-cos(u), sin(u)) for u in (-1.9 + 3.8 * i / 22 for i in range(23))]; n = [(-cos(u) * t + (1 - t) * .9, sin(u) * .9) for u in (1.75 - 3.5 * i / 22 for i in range(23))]; p.poly(P(*o, *n), c[1])
    p.line(P(*[(q * .95, w * .95) for q, w in o[2:14]]), c[2], r * .13); p.line(P(*n[3:12]), c[0], r * .1)
FACE = ["...V..............V...", "..VFV............VFV..", "..VFFV..GGGGGG..VFFV..", "..VFFVGGVVVVVVGGVFFV..", "..VVGGVVhhhhhhVVGGVV..", "..VGVVhhhHhhhHhhVVGV..", ".VVGVhhHHhhhHHhhhVGVv.", ".VGVhhHhhhhhHhShhhVGv.", ".VGhhHggSSSSSSkkkkhGv.", ".VGhhPPPPgSSSSKKKKhGv.", ".VGhSPgPPPSSSKYYWKhGv.", ".VGhSPggPPSsSKYKYKhGv.", ".VGhSPPPPsSsSSYYYShGv.", ".VGhHSPPsSSsSSSSSShGv.", ".VVGhHSSSSSSSSSSshGVv.", ".VVGhhSSSRRRRSSshhGVv.", "..VVGhhvSSSSSsvhhGVv..", "..VVVGOvvvvvvvvOGVVv..", ".VVVVVOGGvvvvGGOVVVVv."]
FC = {"V": V2, "v": V1, "F": (236, 216, 230), "G": G2, "h": (64, 40, 96), "H": (104, 70, 148), "S": SK, "s": SKD, "P": (92, 52, 150), "g": G2, "k": (40, 22, 56), "K": (60, 30, 40), "Y": (255, 206, 66), "R": (176, 72, 108), "M": (206, 210, 232), "m": (140, 144, 186), "O": G1}
MINI = [".V......V.", "VFV.vv.VFV", "VVVVVVVVVv", ".VGhhhhGv.", ".VhPShShv.", ".VhPPKYhv.", ".VhSSSshv.", "..vVVVVv..", ".VMMOMMmV.", "VVmMOMmmvV", "VvVMMMmVvv", ".v.hhhh.v.", "...hh.hh..", "...h...h.."]
def bow(s, x, y, r, a, pull=0, arrow=True, c=(G0, G1, G2)):  # her crescent bow, string to the right of its own frame, a = turn
    P = loc(x, y, r, a); n = P((.30 + .62 * pull, 0))[0]; t = P((.32, -.92), (.32, .92))
    with obj(s) as p: p.line([t[0], n, t[1]], G3, 1.1)
    with obj(s) as p: crescent(p, x, y, r, a, c, .66)
    with obj(s) as p: [p.line(P((-1.02, v), (-.6, v)), V1, r * .16) for v in (-.12, .04, .16)]
    if arrow:
        with obj(s) as p: p.line([n, P((-1.36, 0))[0]], W, 1.6); p.poly(P((-1.7, 0), (-1.2, -.24), (-1.3, 0), (-1.2, .24)), G3)
    return P


# ---------------------------------------------------------------- Extra: still
def one_eye(f):                                          # half her face, very near: the violet patch with its gold thread, and one gold eye that is enough
    s = sky("Extra", RIM, 0, (250, 226, 224), (226, 186, 200), (18, 14), 20)
    with obj(s) as p: p.poly([(2, 2), (30, 2), (30, 9), (24, 6.6), (18, 9.4), (12, 6), (6, 10), (4, 30), (2, 30)], (64, 40, 96)); p.line([(5, 4), (12, 4.4)], (124, 86, 172), 1.2); p.line([(18, 5.4), (24, 4)], (124, 86, 172), 1.2)
    with obj(s) as p: p.line([(3, 9), (9, 13)], V1, 2); p.line([(14, 12), (29, 5.4)], V1, 1.8); p.poly([(4.6, 12), (13.6, 11), (15, 16), (12.4, 21), (8.4, 22.4), (4.6, 20)], V1); p.poly([(5.4, 13), (12.8, 12), (13.8, 16), (11.6, 20), (8.4, 21), (5.4, 19)], V2); 
    with obj(s, False) as p: p.line([(5.6, 13.2), (12.6, 12.2), (13.6, 16), (11.4, 20), (8.4, 21), (5.6, 19.2)], G2, .9); moon_(p, 9.4, 16.4, 2.4, (G1, G2, G3)); p.oval(10.6, 15.6, 1.7, V2)
    with obj(s) as p: p.poly([(16.4, 17.4), (19, 13.4), (23, 12.2), (27, 13.4), (29.4, 16.6), (26, 19.8), (21, 20)], W)
    with obj(s, False) as p: p.oval(23, 16, 3.7, G0); p.oval(23, 16, 3.3, G1); p.oval(22.6, 16.8, 2.5, (255, 224, 90)); p.oval(23, 15.8, 1.5, K, 2); p.rect(21, 13.8, 22.2, 15, W)
    with obj(s, False) as p: p.line([(16, 17.2), (19, 13), (23, 11.8), (27, 12.8), (29.4, 15)], (40, 22, 56), 1.8); p.line([(17, 10), (22, 8.6), (28, 9.6)], (64, 40, 96), 1.4); p.line([(15.4, 21.4), (14.6, 24), (16.6, 24.6)], SKD, 1.1); p.poly([(12.4, 27.4), (16, 26.6), (20, 27.4), (16, 29)], (186, 82, 116))
    return done(s)
def gate(f):                                             # an iron garden gate stands ajar against the moon, and nobody has heard it
    s = dusk("Extra", hi=(198, 170, 232), lo=(96, 78, 172)); I0, I1 = (46, 34, 72), (104, 90, 150)
    with obj(s) as p: moon_(p, 17, 14, 11.6)
    with obj(s) as p: p.rect(2, 26.4, 30, 31, (74, 96, 92)); p.poly([(9, 31), (15, 26.4), (22, 26.4), (25, 31)], (232, 220, 224))
    def wing(q, w=1.7):
        with obj(s) as p: [p.line([q(u, 0), q(u, .74 + .2 * u)], I1, w) for u in (.02, .34, .66, 1)]; p.line([q(0, .74), q(.5, .82), q(1, .96)], I1, w); p.line([q(0, .3), q(1, .3)], I1, w); [p.poly([(q(u, .74 + .2 * u)[0] - 1.4, q(u, .74 + .2 * u)[1]), (q(u, .74 + .2 * u)[0], q(u, .74 + .2 * u)[1] - 3.4), (q(u, .74 + .2 * u)[0] + 1.4, q(u, .74 + .2 * u)[1])], G2) for u in (.34, 1)]
    wing(lambda u, h: (3.4 + 11 * u, 28 - 20 * h)); wing(lambda u, h: (28.6 - 5.4 * u, 28 - 20 * h + 3.6 * u * (1 - 1.8 * h)), 1.5)
    return done(s)
def tracks(f):                                           # one paw print in wet grass, as large as a hand, full of water, and the moon already in it
    s = sky("Extra", RIM, 0, (112, 158, 146), (48, 84, 108), (14, 12), 20); R = random.Random(5); d = ImageDraw.Draw(s.im)
    for _ in range(34): x, y = R.randrange(4, 28), R.randrange(6, 28); d.line((x, y, x + R.choice((-1, 1)), y - 2), fill=R.choice(((142, 190, 160), (74, 120, 122))) + (255,))
    toes = [(6.8, 14.4, -.5), (12, 8, -.16), (20, 8, .16), (25.2, 14.4, .5)]; pad = [(16, 13.6), (20, 15.6), (24, 20.4), (23.6, 25), (20, 26.4), (16, 25.2), (12, 26.4), (8.4, 25), (8, 20.4), (12, 15.6)]
    with obj(s) as p: [p.poly(loc(x, y, 1, a)((0, -4.4), (2.7, -1), (2.4, 2.4), (0, 3.8), (-2.4, 2.4), (-2.7, -1)), V1) for x, y, a in toes]; [p.poly(loc(x, y, 1, a)((-1, -4), (0, -8), (1, -4)), V0) for x, y, a in toes]; p.poly(pad, V1)
    with obj(s, False) as p: [p.poly(loc(x + .2, y + .4, .72, a)((0, -4), (2.7, -1), (2.4, 2.4), (0, 3.8), (-2.4, 2.4), (-2.7, -1)), V2) for x, y, a in toes]; p.poly([(16 + (x - 16) * .82, 20.6 + (y - 20.4) * .8) for x, y in pad], V2); crescent(p, 16.6, 20.6, 4.6, -.5, (G1, G2, G3), .5)
    dots(s, [(12, 7), (20, 7), (6, 14), (25, 13), (10, 20)], (214, 200, 250)); return done(s)


# ---------------------------------------------------------------- Unique row
def dark_hunts(f):                                       # her face in the wolf-eared hood, the thin gold ring turns behind it, her eye lights up, and in the dark round her others open theirs
    T = tau * f / F; g = max(0, sin(T - .6)); s = sky("Unique", RIM, f, (206, 180, 244), (96, 72, 164), (16, 13), 20); y = 5 + round(.6 * sin(T))
    with obj(s) as p: p.d.ellipse((2.6 * Z, .4 * Z, 29.4 * Z, 27.2 * Z), outline=G1 + (255,), width=round(1.6 * Z)); [p.poly(loc(16, 13.8, 1, T / 4 + tau * i / 4)((-2, -11.4), (0, -15), (2, -11.4)), G2) for i in range(4)]
    r = [v.replace("KYYWK", "KKKKK").replace("KYKYK", "KKKKK") if f == 14 else v for v in FACE]; px(s.im, r, 5, y, {**FC, "Y": mix((240, 176, 50), S_HOT, g), "W": W})
    for i, (x, yy) in enumerate(((5, 25.4), (27, 25.4))):
        o = max(0, sin(T - .5 - i * .7)) ** .5
        if o > .3:
            with obj(s) as p: p.oval(x, yy, 3.4, V0, 2.6); [p.oval(x + v * 1.5, yy, 1.1, (255, 214, 80), 1.4 * o) for v in (-1, 1)]
    return done(s)
S_HOT = (255, 244, 150)


# ---------------------------------------------------------------- the seven attacks of the wheel
def lanterns(f):                                         # an old street lantern swings in warm light; one arrow, one crash (5), and where it was the dark keeps two gold eyes; then somebody lights it again
    lit_ = {0: 1, 1: 1, 2: 1, 3: 1, 4: 1, 14: .5, 15: .85}.get(f, 0); br = 5 <= f <= 13; s = sky("Unique", RIM, f, mix((150, 124, 206), (255, 222, 160), lit_), mix((58, 44, 112), (120, 78, 150), lit_), (16, 15), 19); a = .1 * sin(tau * f / F * 2) + {5: .4, 6: .5, 7: .1, 8: -.2}.get(f, 0); P = loc(15.4, 1, 1, a); I0, I1 = (44, 34, 66), (104, 90, 150)
    with obj(s) as p:
        if not br: p.poly(P((-7.6, 10), (7.6, 10), (5.4, 23), (-5.4, 23)), mix((120, 96, 150), (255, 196, 80), lit_)); lit_ and p.poly(P((-5.4, 10), (5.4, 10), (3.6, 23), (-3.6, 23)), (255, 236, 156)); lit_ and flame(p, *P((0, 23))[0], 10 + f % 2, 6, s.t * 3, ((250, 140, 50), (255, 206, 80), W))
        [p.line(P((v * 7.8, 10), (v * 5.4, 23)), I1 if v < 0 else I0, 1.5) for v in (-1, 1)]
    with obj(s) as p: p.poly(P((-3, 5), (3, 5), (9.4, 10.4), (-9.4, 10.4)), I0); p.poly(P((-3, 5), (0, 5), (-2, 10), (-8.6, 10)), I1); p.poly(P((-7, 22.8), (7, 22.8), (4.6, 26.4), (-4.6, 26.4)), I0); p.poly(P((-6.4, 23), (0, 23), (-1, 25.8), (-4.4, 25.8)), I1); p.oval(*P((0, 3.6))[0], 1.6, G1)
    if f in (2, 3, 4):
        x = {2: 31, 3: 28, 4: 25}[f]
        with obj(s) as p: p.line([(x, 16.4), (x + 14, 15)], W, 1.8); p.poly([(x - 4, 16.8), (x + 1, 13.6), (x + 1, 19.4)], G2)
    if 5 <= f <= 8:
        with obj(s) as p: u = (f - 4) / 4; R = random.Random(4); [p.poly(loc(16 + cos(b) * 12 * u, 17 + sin(b) * 9 * u + 8 * u * u, 1, b + u * 4)((-2, -1.4), (1.8, -.6), (-.6, 2)), (255, 226, 130) if i % 2 else (214, 190, 240)) for i, b in enumerate((R.uniform(0, tau) for _ in range(9)))]
        if f == 5:
            with obj(s) as p: p.star(16, 17, 11, G2, a=.3, n=8, inner=.5); p.star(16, 17, 6, W, a=.1, n=8, inner=.5)
    if br and f > 6:
        o = min(1, (f - 6) / 2) * (.1 if f == 11 else 1)
        with obj(s) as p: [p.oval(15.4 + v * 3.2 + dx_(f), 17, 2.4, (255, 210, 70), 2.6 * o + .2) for v in (-1, 1)]
        with obj(s, False) as p: o > .5 and [p.oval(15.4 + v * 3.2 + dx_(f) * 1.3, 17, .6, K, 1.9) for v in (-1, 1)]
    return done(s)
def dx_(f): return {9: -.6, 10: -.6, 12: .6, 13: .6}.get(f, 0)
def bat(f):                                              # one bat as big as an owl comes straight at your hat: wings beat twice, the mouth opens at the lowest beat
    T = tau * f / F * 2; b = sin(T); s = moonlit("Unique", f, (255, 240, 206), (134, 108, 202), (16, 12), 19); y = 15.6 + 1.6 * b; k = 1 + .08 * sin(T / 2)
    with obj(s) as p: moon_(p, 16, 12, 9.4, ((232, 206, 176), (255, 240, 200), (255, 250, 228)))
    for v in (-1, 1):
        P = loc(16 + v * 3, y, k, -v * 0 , v); w = -9 * b
        with obj(s) as p: q = [(0, -2), (5, -5 + w * .5), (13, -4 + w), (12, 1 + w * .7), (10, 6 + w * .4), (8.4, 2.6 + w * .4), (5.6, 7 + w * .2), (4, 3), (0, 6)]; p.poly(P(*q), V1); p.poly(P((0, -1.4), (5, -4 + w * .5), (11.6, -3 + w), (8, 0 + w * .5), (4, 1.6), (0, 3)), V2 if v < 0 else dim(V2, .15)); [p.line(P((4.6, -4.4 + w * .5), q[i]), V3 if v < 0 else V2, .9) for i in (3, 5, 7)]; p.line(P(*q[:3]), V3, 1.1)
    with obj(s) as p: [p.poly(loc(16 + v * 3, y - 4, k, 0, v)((-2, 1.6), (.6, -6.4), (3.4, 1)), V1) for v in (-1, 1)]; [p.poly(loc(16 + v * 3, y - 4, k, 0, v)((-.6, .6), (.7, -4), (2, .6)), (222, 142, 190)) for v in (-1, 1)]
    with obj(s) as p: p.oval(16, y, 5.6 * k, V1, 5.4 * k); p.oval(15.6, y - .6, 4.8 * k, V2, 4.4 * k); p.oval(15.4, y - 2, 2.4, V3, 1.4)
    m = max(0, b)
    with obj(s) as p: p.oval(16, y + 2.4, 2.8, (150, 30, 70), .7 + 1.7 * m); [p.poly([(16 + v * 1.6 - .8, y + 1.6 - m), (16 + v * 1.6 + .8, y + 1.6 - m), (16 + v * 1.6, y + 4.4 - m)], W) for v in (-1, 1)]
    with obj(s) as p: [p.oval(16 + v * 2.7, y - 1.4, 1.6, (255, 206, 60)) for v in (-1, 1)]
    with obj(s, False) as p: [p.oval(16 + v * 2.4, y - 1.2, .7, K) for v in (-1, 1)]; p.oval(16, y + .5, .8, V0)
    return done(s)
def snare(f):                                            # a silver bell in the grass, a loop below it; somebody steps in (4), the branch snaps up (6) and the bell rings and rings over the feet in the air
    up = key(f, (3, 0), (4, -.1), (6, 1.08), (8, 1), (12, 1), (15, 0)); r = {6: 1, 7: -1, 8: 1, 9: -.8, 10: .6, 11: -.4, 12: .2}.get(f, 0); s = dusk("Unique", f, (240, 220, 250), (124, 106, 196), (18, 12)); ground(s, 27, (150, 190, 160), (84, 122, 130)); y = 16 - 11 * up; x = 17 + 1.6 * r; air = up > .6
    with obj(s) as p: q = bez((3, 30), (2, 7 - 7 * up), (17 + r * .6, y + .4), 12); band(p, q, 4.4, 1.5, (84, 56, 72)); band(p, [(a - .7, b - .3) for a, b in q], 1.8, .6, (164, 122, 122))
    if air: q = Image.new("RGBA", (32, 32)); q.paste(turn(foe(16, 26, (232, 92, 104), arms=(2.7, 2.7)), 180, 16, 17).crop((5, 7, 27, 28)).resize((17, 16), 0), (round(8.6 + 2 * r), round(y + 8.6))); s.paste(turn(q, 14 * r, 17, 12))
    elif f in (3, 4): s.paste(foe(17, 28, (232, 92, 104)))
    with obj(s) as p: p.line([(17 + r * .6, y), (x, y + (9 if air else 13))], (220, 214, 240), 1.1)
    P = loc(17 + r * .6, y, .74 if air else 1.05, .4 * r)
    with obj(s) as p: p.oval(*P((-1.8 * r, 11.6))[0], 1.7, G2)
    with obj(s) as p: p.poly(P((-2, .4), (2, .4), (4.4, 3), (5.2, 7), (7.4, 10.6), (-7.4, 10.6), (-5.2, 7), (-4.4, 3)), (170, 172, 208)); p.poly(P((-1.8, .8), (.4, .8), (1.2, 4), (1.2, 9.6), (-5.4, 9.6), (-4.2, 6.6), (-3.6, 3)), (226, 230, 246)); p.line(P((-2.4, 2.4), (-3, 8)), W, 1.4); p.line(P((-7.4, 10.4), (7.4, 10.4)), G2, 1.6); p.oval(*P((0, -.4))[0], 1.6, (206, 208, 232))
    if air:
        with obj(s) as p: p.line([(x - 2.4, y + 10), (x + 2.4, y + 10)], (220, 214, 240), 1.8)
    else:
        with obj(s) as p: p.oval(17, 28, 7.4, (220, 214, 240), 1.8); p.oval(17, 28, 5.8, (84, 122, 130), .9)
    if abs(r) > .5:
        with obj(s) as p: [p.line([(17 + v * 7.6, y + 1.6), (17 + v * 9, y + 4.4), (17 + v * 7.6, y + 7.2)], G3, 1.5) for v in (-1, 1)]
    return done(s)
def panther(f):                                          # a panther, black as lacquer, gold rosettes on the flanks, runs through in long leaps and strikes without stopping
    T = tau * f / F * 2; e = cos(T); s = moonlit("Unique", f, (255, 244, 220), (150, 124, 212), (16, 12)); y = 15 - 1.4 * abs(e) + 1; C0, C1, C2 = (30, 20, 50), (56, 40, 92), (110, 84, 160)
    with obj(s) as p: moon_(p, 22, 9, 6.4, ((240, 210, 170), (255, 240, 200), (255, 250, 228)))
    ground(s, 27, (186, 166, 226), (112, 90, 172)); dots(s, [((i * 7 - f * 4) % 26 + 3, 28) for i in range(4)], (220, 206, 244))
    leg = lambda x, a, L, c: [(x, y + 2), (x + sin(a) * L * .55, y + 2 + cos(a) * L * .55), (x + sin(a * 1.3) * L, y + 2 + cos(a * 1.25) * L)]
    with obj(s) as p: p.line(leg(10.4, -.5 - .7 * e, 9.6, 0), C0, 2.6); p.line(leg(21, .5 + .8 * e, 9.6, 0), C0, 2.6)
    with obj(s) as p: q = bez((8, y - 1), (3, y - 2 - 2 * e), (3.4, y - 10 + 2 * e), 8); p.line(q, C1, 2.2)
    with obj(s) as p: p.poly([(6.4, y - 2), (10, y - 4), (16, y - 3 + e), (21, y - 5), (24, y - 4), (24, y + 2), (20, y + 4.4), (15, y + 2.4 - e * .6), (10, y + 4.4), (6.6, y + 2.4)], C1); p.poly([(7.4, y - 2), (10, y - 3.4), (16, y - 2.4 + e), (21, y - 4.4), (16, y - .8 + e), (10, y - 1.4)], C2)
    with obj(s) as p: p.line(leg(8.6, -.2 - 1.0 * e, 10, 0), C1, 2.8); p.line(leg(22.4, .3 + 1.1 * e, 10, 0), C1, 2.8)
    with obj(s) as p: p.poly([(22, y - 9), (23.4, y - 5.6), (20.4, y - 5)], C1); p.poly([(27.4, y - 9), (27, y - 5.4), (25, y - 6)], C1); p.oval(25, y - 3.4, 4.2, C1, 3.8); p.oval(24.6, y - 4.4, 2.8, C2, 1.6); p.oval(27.6, y - 1.8, 2, C1, 1.6)
    with obj(s, False) as p: p.oval(26.2, y - 4, 1.2, (255, 214, 70)); p.oval(26.6, y - 4, .45, K, 1); p.line([(26, y - .8), (28.6, y - 1)], (226, 100, 120), .8)
    for x_, y_ in ((9.4, y + .4), (12.6, y + .8), (15.8, y + .2 + e * .5), (19, y + .2), (21.6, y - .6)):
        with obj(s, False) as p: p.oval(x_, y_, 1.15, G2); p.oval(x_, y_, .45, C0)
    return done(s)
def blind(f):                                            # a hide of woven branches with one gold eye in the slit; an arrowhead comes out of it, and goes (8), and the leaves tremble
    T = tau * f / F; bl = {2: .1, 13: .1}.get(f, 1); a = key(f, (3, -1), (6, 1), (7, 1), (8, 0)) if f < 8 else -1; s = dusk("Unique", f, (246, 226, 240), (142, 118, 196), (16, 8)); ground(s, 27, (134, 170, 146), (76, 108, 116)); j = {8: .8, 9: -.6, 10: .4}.get(f, 0); L = ((44, 60, 84), (78, 106, 118), (132, 164, 146)); R = random.Random(8)
    with obj(s) as p: p.poly([(3, 30), (4.4, 18), (8, 10), (13, 5.6), (19, 5.6), (24, 10), (27.6, 18), (29, 30)], (62, 44, 66))
    with obj(s) as p: [p.line([(4 + i * 4.4 + j, 30), (9 + i * 2.6 + j, 5.4)], (132, 96, 104) if i % 2 else (104, 74, 92), 1.7) for i in range(6)]; [p.line([(5 - (y - 10) * .1, y + (i % 2)), (27 + (y - 10) * .1, y + 1 - (i % 2))], (160, 122, 118), 1.4) for i, y in enumerate((10, 23, 27))]
    pts = [(5 + j, 21, -1.1), (6 + j, 13, -.7), (11 + j, 7.6, -.3), (17 + j, 6.6, .2), (23 + j, 9, .7), (27 + j, 15, 1), (27.6 + j, 23, 1.3), (9 + j, 28, -.8), (22 + j, 28, .8)]
    for i, (x, y, r) in enumerate(pts):
        with obj(s) as p: k = .56; P = loc(x, y + 3, k, r + .1 * sin(T + i) + .1 * j); p.poly(P((0, 0), (-4.4, -4), (-3, -10), (0, -13), (3, -10), (4.4, -4)), L[1]); p.poly(P((0, -1), (-3.4, -4.4), (-2.4, -9.4), (0, -12)), L[2])
    with obj(s) as p: p.poly([(6 + j, 17), (10 + j, 13.4), (22 + j, 13.4), (26 + j, 17), (22 + j, 20.6), (10 + j, 20.6)], (30, 18, 50))
    with obj(s) as p: p.oval(20 + j, 17, 3.2, (255, 206, 66), 3 * bl + .3); bl > .5 and p.oval(19.6 + j, 17, 1, K, 2.4)
    with obj(s, False) as p: p.oval(11.6 + j, 17, 2.7, V2, 2.6); p.oval(11.2 + j, 16.6, 1, G2)
    if a > -1:
        x = 9 - 5 * (a + 1) / 2 * 1.0
        with obj(s) as p: p.line([(x, 23.6), (17, 22.4)], W, 1.8); p.poly([(x - 4, 24.2), (x + 2, 20.8), (x + 1.2, 23.6), (x + 2.4, 26.4)], G2)
    if f in (8, 9):
        with obj(s) as p: p.line([(3, 24), (3 + 11 * (10 - f) / 2, 23.4)], G3, 2.4)
    return done(s)
def well(f):                                             # an old well: the crank turns, and up comes the whole full moon in a bucket; the water runs off it, it looks round, and goes down again
    h = key(f, (0, 0), (6, 1), (10, 1), (15, .04)); g = h > .85; s = sky("Unique", RIM, f, mix((170, 146, 222), (236, 214, 240), h), mix((74, 58, 140), (104, 84, 180), h), (16, 14), 19); S0, S1, S2_ = (112, 100, 146), (164, 152, 194), (216, 208, 234)
    y = 30 - 16 * h
    if g: rays(s, 16, y, 17, f * .1, 10, (255, 246, 210), .5)
    with obj(s) as p: [p.rect(x - 1.4, 4, x + 1.4, 24, (110, 76, 84) if x > 16 else (164, 120, 110)) for x in (5.4, 26.6)]
    with obj(s) as p: p.line([(16, 5), (16, y)], (222, 196, 170), 1.4)
    with obj(s) as p: moon_(p, 16, y, 8, ((232, 206, 176), (255, 240, 196), (255, 252, 230)))
    if h > .5:
        with obj(s, False) as p: [p.oval(16 + v * 2.8, y - .8, 1, (120, 84, 110), 1.3 if f != 9 else .3) for v in (-1, 1)]; p.line([(14, y + 2), (16, y + 3), (18, y + 2)], (120, 84, 110), 1)
    with obj(s) as p: p.poly([(8.6, y + 4), (23.4, y + 4), (21.6, y + 12), (10.4, y + 12)], (140, 94, 86)); p.poly([(8.6, y + 4), (14, y + 4), (14, y + 12), (10.4, y + 12)], (196, 144, 116)); p.line([(8.6, y + 4.8), (23.4, y + 4.8)], G1, 1.6)
    if 3 < f < 13:
        with obj(s) as p: [p.oval(16 + v * 8.6, y + 6 + ((f * 2 + v * 3) % 8), 1, (160, 200, 255), 1.5) for v in (-1, 1)]
    with obj(s) as p: p.poly([(4, 24), (28, 24), (27, 32), (5, 32)], S0); [p.rect(5 + i * 5.8 + (r % 2) * -2.6, 25 + r * 3.2, 9.6 + i * 5.8 + (r % 2) * -2.6, 27.6 + r * 3.2, S1 if (i + r) % 2 else S2_, .6) for r in range(2) for i in range(5) if 4 < 5 + i * 5.8 + (r % 2) * -2.6 < 24]
    with obj(s) as p: p.oval(16, 23.8, 13.4, S2_, 1.7)
    with obj(s) as p: p.rect(3.6, 3.4, 28.4, 6.6, (132, 90, 92), 1); p.rect(4, 3.6, 28, 4.8, (186, 140, 124), .5); p.rect(12.6, 2.4, 19.4, 7.4, (222, 196, 170), 1.4); [p.line([(x, 3.4), (x + 1, 7)], (164, 134, 126), .7) for x in (14 + f % 2 * .8, 16.4 + f % 2 * .8)]
    return done(s)
def rays(s, x, y, r, a, n, c, k=.35):
    q = s.im.load()
    for Y in range(3, 29):
        for X in range(3, 29):
            if (np.arctan2(Y + .5 - y, X + .5 - x) + a) * n / tau % 1 < .5 and hypot(X + .5 - x, Y + .5 - y) < r: q[X, Y] = mix(q[X, Y][:3], c, k) + (255,)
def dial(s, a):
    with obj(s) as p: p.oval(16, 16, 5.8, G1); p.oval(16, 16, 4.7, (255, 250, 226)); p.poly(loc(16, 16, 1, a)((-1.3, .8), (0, -4.6), (1.3, .8)), V1); p.oval(16, 16, 1, V1)
    return s
def twelve(f):                                           # a clock face without a clock: twelve arrows, one at each hour, wait with the points out while the one hand goes round (0-9), then all go off at once (10)
    n = {13: 0, 14: 1, 15: 2}.get(f, min(12, 3 + f * 2)); u = {10: .22, 11: .6, 12: 1.3}.get(f, 0); s = dusk("Unique", f, (214, 188, 246), (82, 64, 156), (16, 16))
    if f == 13: return done(dial(s, 0))
    for i in range(n):
        P = loc(16, 16, 1, tau * i / 12); z = 22 * u; big = i % 3 == 0
        with obj(s) as p: p.line(P((0, -2 - z), (0, -10.6 - z)), W, 1.5); p.poly(P((-1.7 - .4 * big, -9.6 - z), (0, -13.8 - z), (1.7 + .4 * big, -9.6 - z)), G2 if big else (255, 136, 112))
    if u and u < 1:
        with obj(s, False) as p: R = 7 + 9 * u; p.d.ellipse([(16 - R) * Z, (16 - R) * Z, (16 + R) * Z, (16 + R) * Z], outline=G3 + (255,), width=Z)
    return done(dial(s, tau * min(1, f / 9.5) if f < 13 else 0))
# ---------------------------------------------------------------- Ultimate row
def before_moon(f):                                      # she draws the bow under the wolf hood; the great moon comes up behind her, just large enough to aim by, and the string goes (12)
    h = key(f, (0, 0), (9, 1), (12, 1), (15, .05)); d = key(f, (1, 0), (8, 1), (11, 1), (12, 0)); shot = f in (12, 13); s = sky("Ultimate", RIM, f, mix((180, 150, 226), (255, 236, 208), h), mix((66, 50, 130), (132, 104, 196), h), (16, 14), 20)
    with obj(s) as p: moon_(p, 15, 29 - 16 * h, 11.4, ((234, 208, 180), (255, 240, 200), (255, 252, 230)))
    with obj(s) as p: p.oval(6, 31, 8, V0, 4); p.oval(25, 31.4, 9, V0, 4)
    with obj(s) as p: p.poly([(17, 15), (27, 14 + sin(tau * s.t * 2)), (30, 22 + sin(tau * s.t * 2 + 1)), (28, 31), (15, 31)], V1); p.poly([(20, 17), (27, 16), (28, 22), (24, 28)], V2)
    px(s.im, [r for r in MINI[:12]], 15, 9, FC); P = loc(12.4, 19, 9.6, .0); n = (12.4 + 9.6 * (.3 + .62 * d), 19)
    bow(s, 12.4, 19, 9.6, 0, d, not shot and f != 14)
    with obj(s) as p: p.line([(20, 19.4), (n[0] + 1, 19)], (206, 210, 232), 2.4); p.oval(n[0], 19, 1.5, SK)
    if shot:
        with obj(s) as p: x = 3 if f == 13 else 0; p.poly([(2, 17.6), (12 - x * 2, 18.4), (12 - x * 2, 19.6), (2, 20.4)], G3)
        glow(s, 5, 19, 5, (70, 60, 20))
    elif d > .7: small_star(s.im, 4, 19, G3, 5 + 2 * (f % 2))
    return done(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def no_moon(f):                                          # she has shot the moon itself: it comes down whole on a shaft of light, the night tears round it and hangs in gold stitches
    T = tau * f / F; u = key(f, (0, 0), (8, 1), (15, .05)); s = sky("Ultimate", RIM, f, (116, 86, 178), (44, 32, 92), (10, 20), 22); R = random.Random(9); dots(s, [(R.randrange(4, 28), R.randrange(4, 28)) for _ in range(16)], (206, 184, 244)); x, y = 14.6 - 1.6 * sin(T), 17.4 + 1.6 * sin(T)
    with obj(s) as p: p.poly([(31, -2), (34, 4), (x + 5, y + 4), (x - 3, y - 6)], G1); p.poly([(31.4, -1), (33, 2), (x + 4, y + 2), (x - 1, y - 4)], G2); p.poly([(32, 0), (32, 1), (x + 3, y), (x + 1, y - 2)], W)
    for v in (-1, 1):
        with obj(s) as p: P = loc(x, y, 1, pi / 4); q = [(v * 9.6, 3), (v * (12.4 + sin(T * 2 + v)), -4), (v * (10.8 + sin(T * 2 + 1)), -12), (v * (13 + sin(T * 2 + 2)), -20)]; p.line(P(*q), G2, 2.6); p.line(P(*q), G3, 1)
    with obj(s) as p: moon_(p, x, y, 8.8)
    with obj(s) as p: p.poly(loc(x, y, 1, pi / 4)((-6.4, 6), (0, 8.4), (6.4, 6), (0, 17)), G2); p.poly(loc(x, y, 1, pi / 4)((-5.4, 6.6), (0, 8.4), (0, 16)), G3)
    with obj(s) as p: [p.line(loc(8 + i * 5, 6 + 0 * i, 1, .5)((-1.6, 0), (1.6, 0)), G3, 1.4) for i in ()]
    k = f % 8; dots(s, [(x + 7 + i * 2.6 + cos(i) * 2, y - 8 - i * 2.4 + ((f + i * 3) % 4)) for i in range(5)], W); glow(s, 8 - 1.6 * sin(T), 24 + 1.6 * sin(T), 3.4, (60, 50, 20)); return done(s)
def sky_down(f):                                         # she takes hold of the sky at one corner: it comes off like a cloth, gold stars and tassels and all, and lies down over the camp; behind it morning
    d = key(f, (0, 0), (2, .06), (7, 1), (11, 1), (15, 0)); T = tau * f / F; s = sky("Ultimate", RIM, f, (255, 244, 196), (246, 176, 150), (16, 10), 20)
    with obj(s) as p: p.star(16, 11, 9, (255, 206, 92), a=T / 8, n=12, inner=.7); p.oval(16, 11, 5.4, (255, 240, 170))
    ground(s, 27, (190, 160, 200), (130, 104, 170))
    e = 2 + 18 * d; W_ = lambda x: 1.6 * sin(x * .55 + T * 2) * (1 - d * .5); top = [(x, e + W_(x) + (3.4 * sin((x - 2) / 28 * pi) * -1 * d if d > .5 else 0) + (6 * (1 - d) * 0)) for x in range(1, 32, 2)]
    with obj(s) as p: p.poly(top + [(31, 25 + 5 * d), (1, 25 + 5 * d)], V1); [p.poly([(x, e + 2 + W_(x)), (x + 2.6, e + 2 + W_(x + 2)), (x + 3.4 + sin(T), 25 + 5 * d), (x - .6 + sin(T), 25 + 5 * d)], V2) for x in (4, 12, 20, 27)]; p.line(top, G2, 1.8)
    for i, (x, y) in enumerate(((7, 6), (16, 10), (25, 5.4), (11, 15), (21, 16), (6, 20), (27, 13))):
        Y = e + 2.4 + y * (1 - .45 * d)
        if Y < 28:
            with obj(s, False) as p: p.star(x, Y, 2.8 if i in (1, 3, 6) else 1.9, G2 if i % 2 else G3, a=.2 * sin(T + i), n=5, inner=.45)
    if d < .8:
        with obj(s) as p: b = 25 + 5 * d; [(p.line([(x, b - .4), (x + sin(T + x) * .6, b + 3)], G1, 1.8), p.oval(x, b, 1.1, G2)) for x in (4, 10, 16, 22, 28)]
    if d > .3:
        with obj(s) as p: p.line([(27, 3), (28 - 1.4 * d, e + 1)], (244, 224, 190), 1.4); p.oval(27.4 - 1.4 * d, e + 1.4, 1.8, SK)
    if f == 7: dots(s, [(4 + i * 3, 17 - (i * 5 % 4)) for i in range(9)], W)
    return done(s)
def swings(f):                                           # the crescent of the moon hangs on a gold chain and swings through the field like a pendulum, whetstone bright at the lowest point
    T = tau * f / F; a = .72 * cos(T); v = -sin(T); s = dusk("Ultimate", f, (214, 194, 246), (84, 68, 160), (16, 20)); P = loc(16, -3, 1, a); fast = abs(cos(T)) < .75
    if fast:
        for i in (3, 2, 1):
            b = a - .16 * i * (1 if v > 0 else -1); Q = loc(16, -3, 1, b)
            with obj(s, False) as p: c = Q((0, 20))[0]; q = [(9.4 * sin(u), 9.4 * cos(u) + 14.6) for u in (-1.25 + 2.5 * j / 12 for j in range(13))]; p.line(Q(*q), mix((150, 126, 204), (255, 246, 206), .75 - .2 * i), 3.4)
    with obj(s) as p: [p.oval(*P((0, 5 + i * 3))[0], 1.6, G1 if i % 2 else G2, 1.9) for i in range(4)]
    with obj(s) as p:
        o = [(11 * sin(u), 13.4 + 11 * cos(u)) for u in (-1.75 + 3.5 * j / 22 for j in range(23))]; n = [(9 * sin(u), 12 + 6.4 * cos(u) - 1) for u in (1.6 - 3.2 * j / 18 for j in range(19))]; p.poly(P(*o, *n), G1); p.line(P(*[(x * .95, y - .5) for x, y in o[3:-3]]), G3, 2); p.line(P(*[(x, y + .6) for x, y in n[3:-3]]), G0, 1); p.poly(P((-2.6, 16), (0, 13), (2.6, 16), (0, 20)), V2)
    with obj(s, False) as p: [p.oval(*P(q)[0], .9, G0) for q in ((-6.4, 19), (6, 19.4), (3.4, 21.6), (-3.6, 21.4))]
    if abs(cos(T)) < .45: small_star(s.im, *P((0, 24))[0], W, 7); 
    elif fast: small_star(s.im, *P((9 * (1 if v > 0 else -1), 18))[0], G3, 5)
    return done(s)


ICONS = [
    ("huntress_one_eye_is_enough", "One Eye Is Enough", "Extra", "Passive. The patch with its gold thread, and one gold eye.", one_eye),
    ("huntress_nobody_heard_the_gate", "Nobody Heard the Gate", "Extra", "Passive. An iron garden gate stands ajar against the moon.", gate),
    ("huntress_tracks_in_wet_grass", "Tracks in Wet Grass", "Extra", "Passive. One paw print full of water, the moon already in it.", tracks),
    ("huntress_the_dark_hunts_with_me", "The Dark Hunts With Me", "Unique", "Her face in the wolf-eared hood, the eclipse ring turns, others open their eyes. Six passives and seven attacks.", dark_hunts),
    ("huntress_put_out_the_lanterns", "Put Out the Lanterns", "Unique", "Attack. One arrow, one crash, and two gold eyes in the dark.", lanterns),
    ("huntress_a_bat_for_every_hat", "A Bat for Every Hat", "Unique", "Attack. A bat as big as an owl comes straight at your hat.", bat),
    ("huntress_snare_with_silver_bells", "Snare With Silver Bells", "Unique", "Attack. The branch snaps up, the bell rings over feet in the air.", snare),
    ("huntress_a_black_cat_crosses", "A Black Cat Crosses", "Unique", "Attack. A black panther with gold rosettes runs through.", panther),
    ("huntress_hunters_blind", "Hunter's Blind", "Unique", "Attack. A gold eye in the slit of a woven hide, then an arrow.", blind),
    ("huntress_moon_in_the_well", "Moon in the Well", "Unique", "Attack. The full moon comes up in a bucket.", well),
    ("huntress_twelve_arrows_at_midnight", "Twelve Arrows at Midnight", "Unique", "Attack. Twelve arrows, one at each hour, go off at once.", twelve),
    ("huntress_before_the_moon_is_up", "Before the Moon Is Up", "Ultimate", "She draws the crescent bow while the moon comes up. Two passives and three attacks.", before_moon),
    ("huntress_night_without_moon", "Night Without Moon", "Ultimate", "Attack, the big one. She has shot the moon itself.", no_moon),
    ("huntress_pull_down_the_sky", "Pull Down the Sky", "Ultimate", "Attack. The night comes off like a cloth, stars and tassels and all.", sky_down),
    ("huntress_the_moon_swings_low", "The Moon Swings Low", "Ultimate", "Attack. The crescent swings on a gold chain like a pendulum.", swings),
]
if __name__ == "__main__": run(HERE, ICONS, "Nightfall Huntress")
