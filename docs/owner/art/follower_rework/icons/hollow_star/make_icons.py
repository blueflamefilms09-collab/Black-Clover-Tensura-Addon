"""Sovereign of Hollow Stars icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [frames.png: big picture of every frame]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from math import radians as radians_
import icon_kit
from icon_kit import *
VIOLET, LAV, PINK, SILVER, VOID, NIGHT, HOT = (140, 84, 250), (190, 164, 255), (244, 112, 208), (206, 202, 230), (9, 5, 20), (54, 62, 168), (246, 238, 255)
INDIGO, HAIR, BRASS = (74, 54, 172), (200, 176, 236), (240, 186, 82)
# her proposed look: long pale violet hair, star-pointed hat with a gold brim, indigo robe with gold, a hole full of stars in her chest
icon_kit.HEADS["hollow"] = ["LLHHLHHHHHHD", "LHHDHHHDHHHD", "LHDSDHSSDHHD", "LHSWBSSSWBHD", "HHSWBSSSWBHD", "HDSSSSSSSsHD", "HD.SSMMSs.HD", "HD..SSSs..HD"]
HER = Look(skin=(244, 208, 190), hair=HAIR, eye=(96, 58, 214), top=INDIGO, leg=(34, 26, 84), trim=BRASS, front="hollow", back="long", worn=("robe",))
HAT = ["...AA...........", "..aAAV..........", ".aa.VVVV........", ".....VVYVv......", "....lVVVVvv.....", "....lVYVVVvv....", "....GGGWGGGg....", "lGGGGGWWWGGGGGgg"]
HATC = {"A": (206, 160, 255), "a": (150, 104, 226), "V": (92, 66, 200), "v": (56, 38, 138), "l": (255, 232, 160), "Y": (255, 236, 176), "G": BRASS, "g": (176, 118, 52), "W": W}
SHADEC = {"G": (214, 88, 78), "g": (136, 44, 66), "K": (44, 18, 34), "Y": (255, 220, 96)}


def her(s, x, y, glow=False, **k):
    """Paste her into the scene, feet at (x, y), top of the hat 25 higher. Returns the hands."""
    im, h = figure(HER, x, y, s.t, eyes=(172, 84, 255) if glow else None, **k); hx = x + k.get("lean", 0)
    px(im, ["GVVG", "VKWV", "VKKV", "GVVG"], hx - 2, y - 8.6, {"G": BRASS, "K": VOID, "V": LAV if glow else VIOLET, "W": W}, False)
    px(im, HAT, hx - 8, y - 25, HATC)
    s.paste(im); return h
def dead_star(p, x, y, r, a=0, c=SILVER):                # the pointed silver star with a hollow violet heart, from the shipped set
    p.star(x, y, r, c, a, inner=.48); p.oval(x, y + r * .04, r * .36, (72, 34, 170)); p.oval(x - r * .03, y, r * .27, VIOLET); p.oval(x - r * .08, y - r * .06, r * .12, W)
def mini(s, x, y, size=5, c=SILVER, heart=True):         # the same star, small
    small_star(s.im, x, y, c, size); X, Y = round(x - size / 2) + size // 2, round(y - {9: 9, 7: 6, 5: 4}[size] / 2) + {9: 4, 7: 3, 5: 1}[size]
    if heart and 0 < X < 32 and 0 < Y < 32: s.im.putpixel((X, Y), VIOLET + (255,))
def halo(s, x, y, rs, c, ry=1): [s.e.ellipse((x - r, y - r * ry, x + r, y + r * ry), fill=mix(K, c, .10 + .09 * i)) for i, r in enumerate(rs)]
# whole small foes: STAND (size M is for the snare), then the same shade stretched and thin while something pulls it in; the eyes stay
FOES = {"M": [".g.....g.", ".gg...gg.", ".gGGGGgg.", ".GGGGGgg.", ".GGGGGgg.", ".GYKGKYg.", ".GYKGKYg.", ".GGGGGgg.", "..GKKKg..", "...GGg...", "GKGGGggKg", "GKGGGggKg", "GKGGGggKg", "..GG.gg..", "..GG.gg..", "..GG.gg.."],
        "S": ["K....K", "GGGGGg", "GYGGYg", "GYGGYg", "GGKKgg", ".GGGg.", "GGGGgg", "G.Gg.g", "..Gg..", ".GG.gg"], "stretch": ["K...K", "GGGGg", "YGGGY", "YGGGY", ".GGg.", ".GGg.", "G.G.g", "..G..", "..g..", ".G.g."], "thin": ["K.K", "GGg", "YGY", ".G.", ".G.", ".g."]}
def small_foe(s, x, y, pose="S", hurt=0): r = FOES[pose]; im = Image.new("RGBA", (32, 32)); px(im, r, x - len(r[0]) / 2, y - len(r), {k: mix(c, W, hurt * (k != "K")) for k, c in SHADEC.items()}); s.im.alpha_composite(im)     # feet at y
def pulled(s, x, y, u, hurt=0): small_foe(s, x, y, "S" if u < .3 else "stretch" if u < .72 else "thin", hurt)
# her at two smaller sizes, whole figure: M is 12 wide and 17 high, S is 8 wide and 12 high; STEP is M turned to the right, in mid stride
TINY = {"M": ["....AA......", "...aVVV.....", "....VVYVv...", "....lVVVvv..", ".GGGGWWGGGGg", "..LHHHHHHD..", "..LHSHSSHD..", "..HWBSSWBD..", "..HWBSSWBD..", "..HSSSSSsD..", "..HHSMMsHD..", "..HCGGGGcD..", "..CCEKKEcc..", "..CCEKKEcc..", "..CCCGGccc..", "..CCCGCccc..", ".CCCCGCcccc.", ".GGGGGGGGgg."],
        "S": [".AA.....", ".aVVV...", "..VVYv..", "GGGWWGGg", ".LHHHHD.", ".HBSSBD.", ".HBSSBD.", ".HSSSsD.", "..CEKc..", ".CCEKcc.", ".CCCGcc.", ".GGGGgg."],
        "STEP": ["....AA.......", "...aVVV......", "....VVYVv....", "....lVVVVv...", ".GGGGGGWWGGGg", "..LLHHHHHHD..", "..HHHHHSSHS..", "..HHHSWBSWB..", "..HHHSWBSWB..", "..HHHSSSSSs..", "..HHHSSSMs...", "...HCCGGGc...", "..CCCCEKEc...", "..CCCCEKEc...", ".CCCCCGGcc...", ".CCCCCcc.....", "CCCCCcc......", "GGGGGg......."]}
def tiny(x, y, size="M", hands=(None, None), glow=False, talk=False):
    """Small whole figure, robe hem on row y - 1. hands = where the left and right fist are; each arm is one sleeve from shoulder to fist. Returns a layer."""
    im = Image.new("RGBA", (32, 32)); r = TINY[size]; e = (172, 84, 255) if glow else HER.eye; m = size != "S"
    px(im, r, x - len(r[0]) / 2, y - len(r), {**HATC, "L": lit(HAIR, .42), "H": HAIR, "D": dim(HAIR, .38), "S": HER.skin, "s": dim(HER.skin, .2), "W": W, "B": e, "M": (130, 24, 44) if talk else (196, 120, 126), "C": INDIGO, "c": dim(INDIGO), "K": VOID, "E": LAV if glow else VIOLET})
    for i, h in enumerate(hands):
        if h: k = -1 if i == 0 else 1; arm(im, (x + k * (3 if m else 2), y - (5.6 if m else 3.4)), h, 2.2 if m else 1.8, k)
    return im
def arm(im, a, h, w, k):
    e = ((a[0] + h[0]) / 2 + k * .5, (a[1] + h[1]) / 2 + .7); p = Pen(); p.line([a, e, h], lit(INDIGO, .16), w); L = hypot(h[0] - e[0], h[1] - e[1]) or 1; p.oval(h[0] - (h[0] - e[0]) / L * 1.1, h[1] - (h[1] - e[1]) / L * 1.1, w * .55, BRASS); im.alpha_composite(shrink(p.im)); fist(im, h)
def fist(im, h): x, y = int(h[0]), int(h[1]); [im.putpixel((x + i, y + j), (HER.skin if i + j < 2 else dim(HER.skin, .25)) + (255,)) for i in (0, 1) for j in (0, 1) if 0 <= x + i < 32 and 0 <= y + j < 32]
def dots(im, q, c, outline=True):                        # exact one pixel wide line; q = pixels
    q = [(x, y) for x, y in q if 3 < x < 28 and 3 < y < 28]
    if outline: [im.putpixel((x + i, y + j), K + (255,)) for x, y in q for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (x + i, y + j) not in q]
    [im.putpixel(v, (c(n, len(q)) if callable(c) else c) + (255,)) for n, v in enumerate(q)]
def path(pts):                                           # pixels along a bent line, each once
    out = []
    for (a, b), (c, d) in zip(pts, pts[1:]):
        n = max(1, int(max(abs(c - a), abs(d - b))) + 1); out += [v for v in ((round(a + (c - a) * i / n), round(b + (d - b) * i / n)) for i in range(n + 1)) if v not in out]
    return out
ORB = [".GGg.", "GVVVg", "GVKVg", "GVVVg", ".ggg."]
def staff(im, h, a, up=8, down=4):                       # the Starless Orrery, small: one unbroken pole through her fist, gold bands, ring head round a black hole
    x, y = int(h[0]), int(h[1]); at = lambda v: (x + sin(a) * v, y + cos(a) * v); q = path([at(-down), at(up)]); dots(im, q, lambda n, m: BRASS if n in (0, m - 4) else (178, 146, 246)); px(im, ORB, at(up + 1)[0] - 2, at(up + 1)[1] - 2, {"G": (255, 214, 110), "g": HATC["g"], "V": VIOLET, "K": VOID})

# ---------------------------------------------------------------- Extra: still
def bolt_icon(f):                                        # the star has just left her open palm: big, pointed, its violet tail still starts in her hand
    s = Scene("Extra", LAV, 5, "stars", sky=NIGHT); x, y = 20.4, 12; halo(s, x, y, (11, 9.4, 8), VIOLET); s.bake(); hx, hy = 16.5, 24.5
    s.paste(tiny(8.6, 30, hands=((5, 28), None), glow=True)); p = Pen(); q = [(hx + 1 + 6.4 * sin(u * pi * .62), hy - 1 + (y - hy + 1) * u) for u in [i / 12 for i in range(13)]]
    for c, w in ((dim(VIOLET, .3), 3), (VIOLET, 2.2), (LAV, 1)):
        n = len(q); a, b = [], []
        for i, (u, v) in enumerate(q): t = q[min(n - 1, i + 1)]; o = q[max(0, i - 1)]; L = hypot(t[0] - o[0], t[1] - o[1]) or 1; k = w * (.2 + .8 * i / n); a.append((u - (t[1] - o[1]) / L * k, v + (t[0] - o[0]) / L * k)); b.append((u + (t[1] - o[1]) / L * k, v - (t[0] - o[0]) / L * k))
        p.poly(a + b[::-1], c)
    s.put(p); p = Pen(); dead_star(p, x, y, 9.2); s.put(p)
    arm(s.im, (11, 25.4), (14, 25), 2.4, 1); px(s.im, ["S..S", "SSSs", ".Ss."], 14, 23, {"S": HER.skin, "s": dim(HER.skin, .25)}); return s.done()


def snare_icon(f):                                       # five stars joined by thin silver lines with the dark between them; a whole foe is pinned behind the lines, on one violet ring
    s = Scene("Extra", LAV, 5, sky=NIGHT); cx, cy = 15, 15; halo(s, 15.5, 16, (11, 8), VIOLET); s.bake()
    p = Pen(); ring(p, 15.5, 25, 11, 2.2, VIOLET, 1.2); s.put(p); small_foe(s, 15.5, 26, "M")
    P = [(cx + sin(i * tau / 5) * 10, cy + .8 - cos(i * tau / 5) * 10) for i in range(5)]
    for i in range(5): dots(s.im, path([P[i], P[(i + 2) % 5]]), SILVER, False)
    [mini(s, x + .5, y + .5, 5, HOT) for x, y in P]; return s.done()


def ward_icon(f):                                        # she stands inside; four dead stars circle her on one tilted violet track, small behind her and big in front
    s = Scene("Extra", LAV, 5, "stars", sky=NIGHT); halo(s, 16, 17, (9, 7), (60, 42, 130)); s.bake(); X, Y, rx, ry, tilt = 15.8, 16.4, 11, 7.6, .45
    at = lambda u: (X + rx * cos(tau * u) * cos(tilt) + ry * sin(tau * u) * sin(tilt), Y + ry * sin(tau * u) * cos(tilt) - rx * cos(tau * u) * sin(tilt)); track = lambda a, b: [at(a + (b - a) * i / 24) for i in range(25)]
    p = Pen(); p.line(track(.5, 1), dim(VIOLET, .1), 1.5); s.put(p); [mini(s, *at(u), 5) for u in (.6, .87)]; s.paste(tiny(16, 27, glow=True))
    p = Pen(); p.line(track(0, .5), VIOLET, 2); p.line([(x - .3, y - .5) for x, y in track(.02, .48)], LAV, 1); s.put(p); mini(s, *at(.08), 7); mini(s, *at(.37), 7); return s.done()


def step_icon(f):                                        # the whole tall tear; her body is cut off by its rim, one arm and one leg are already out, the rest is still in the void
    s = Scene("Extra", LAV, 5, sky=NIGHT, floor=(92, 84, 170)); x, y = 13.6, 15.6; halo(s, x, y, (8, 6), VIOLET, 1.5); s.bake()
    s.paste(tint(tiny(7, 27, "S"), (132, 92, 236), .85), alpha=.85); s.paste(tint(tiny(25, 27, "S"), VIOLET, .85), alpha=.36); p = Pen(); wob = lambda k, l: [(x + sin(a) * k * (1 + .05 * sin(a * 5)), y + cos(a) * l * (1 + .03 * sin(a * 7))) for a in [i * tau / 40 for i in range(40)]]
    for c, k, l in ((dim(VIOLET, .25), 6, 11.8), (VIOLET, 5.5, 11.3), (LAV, 4.9, 10.7), (HOT, 4.2, 10), (VOID, 3.4, 9.2)): p.poly(wob(k, l), c)
    s.put(p); im = Image.new("RGBA", (32, 32)); p = Pen(); p.line([(18, 21), (21.4, 23), (22.4, 26)], lit(HER.leg, .12), 2.8); p.rect(21.2, 25.6, 25.4, 27.6, BRASS, .4); im.alpha_composite(shrink(p.im))
    im.alpha_composite(tiny(19.5, 24, "STEP", glow=True)); arm(im, (19.6, 18), (25.6, 17), 2.4, 1); p = Pen(); p.poly(wob(5, 10.8), W); m = np.asarray(shrink(p.im, False))[..., 3] > 0; a = np.array(im); a[m] = 0; a[:, :14] = 0; s.im.alpha_composite(Image.fromarray(a, "RGBA"))
    [s.im.putpixel(q, c + (255,)) for q, c in (((13, 8), W), ((14, 11), LAV), ((12, 13), PINK), ((14, 16), W), ((12, 19), LAV), ((14, 22), W))]; return s.done()


# ---------------------------------------------------------------- Unique
def cosmos_icon(f):                                      # the hole in her chest opens like an eye, swallows two shades and closes; seven stars turn on the silver ring
    s = Scene("Unique", VIOLET, f, "stars", sky=NIGHT); o = ease(span(f, 1, 4)) * (1 - ease(span(f, 11, 13))); c = (16, 16.4); y = round(31 - 2 * o); R = 11.2 - 1.6 * (span(f, 9, 11) * (1 - span(f, 12, 14)))
    p = Pen(); p.line([(c[0] + sin(i * tau / 40) * R, c[1] - cos(i * tau / 40) * R) for i in range(41)], (150, 142, 196), 1); s.put(p, False); halo(s, 16, y - 7, (12 * o + .1, 10 * o + .1), VIOLET); s.bake()
    for i in range(7): a = tau * (i / 7 + s.t * 3 / 7); mini(s, c[0] + sin(a) * R, c[1] - cos(a) * R, 5)
    her(s, 16, y, arms=((-.4 - 1.1 * o, -.4), (.4 + 1.1 * o, .4)), glow=o > .5, talk=f in (12, 13), front=())
    hy = y - 5.8 + 1.7 * o
    for j, (sx, st) in enumerate(((1, 4), (-1, 6.6))):   # dragged in feet first, drawn out long and thin, eyes to the last
        u = (f - st) / 5
        if 0 <= u < 1: v = u ** 1.5; pulled(s, 16 + sx * (9.4 - 5.4 * u ** 5), hy - 9 + 9 * u, u)
    if o > .05:
        p = Pen(); w, h = 8.2 * o, 4.1 * o; w += .4 * (f % 2)
        for col, k in ((dim(VIOLET, .35), 1), (VIOLET, .9), (PINK, .76), ((255, 206, 246), .64), (VOID, .56)): p.poly([(16 + sin(a) * w * k ** (.6 if col != VOID else 1), hy + cos(a) * h * k) for a in [i * tau / 36 for i in range(36)]], col)
        s.put(p)
        for k in (-1, 1): p = Pen(); p.line([(16 + k * w * .98, hy - .9), (16 + k * w * .98, hy + .5)], HER.skin, 1.7); s.put(p)      # her hands hold the rim
        if o > .8: a = -tau * s.t * 3; [px(s.im, ["W"], 16 + k * cos(a) * 2.6, hy + k * sin(a) * 1.2, {"W": q}, False) for k, q in ((1, W), (-1, LAV))]
    if f in (12, 13): p = Pen(); burst(p, 16, hy, (7.6, 5)[f - 12], LAV, a=.2 * f); s.put(p)
    return s.done()


CROWN = ((6, 13.4), (9, 7.6), (16, 6.8), (22.6, 7.6), (25.6, 13.4))     # one dark pixel or more between any two stars, the hat and the frame
def crown_icon(f):                                       # five dead stars rise and close over her as a crown; she throws her arms up, they flare, she sweeps down and star beams hit both foes
    s = Scene("Unique", (176, 188, 255), f, "stars", sky=NIGHT); lit_ = 6 <= f < 12; P = []
    for i, (ax, ay) in enumerate(CROWN):
        d = abs(i - 2); u = ease(span(f, d * .8 - 1, d * .8 + 2)) if f < 9 else 1 - ease(span(f, 12 + (2 - d) * .4, 15.8)); rest = (ax, ay + (7, 9, 9)[d]); P.append((ax, rest[1] + (ay - rest[1]) * u, u))
    halo(s, 16, 15, (12.4, 10.6, 8.6) if f in (8, 9) else (9, 6), VIOLET); s.bake(); hit = 8 <= f < 11; foes = (6.5, 25.5)
    pose = 0 if f < 2 else 1 if f == 2 else 2 if f == 3 else 3 if f < 8 else 4 if f < 12 else 0; dx, dy = ((4.6, 26), (6.2, 22), (7.4, 17.6), (6.4, 13), (5.6, 22.6))[pose]
    if 1 < f < 8: z = max(0, 6 - 3 * (f - 2)); [small_foe(s, x + (1 if x > 16 else -1) * z, 28 - (f // 2 % 2)) for x in foes]
    if hit:                                              # white core, violet edge, dark outline, and it ends in a hit on the foe
        if f < 10: [small_foe(s, x, 28 + (f == 9), hurt=(.55, .3)[f - 8]) for x in foes]
        for x in foes: p = Pen(); w, y1 = ((1.9, 20), (1.9, 23), (1, 25))[f - 8]; p.rect(x - w, 14, x + w, y1, (112, 58, 240)); p.rect(x - w * .5, 14, x + w * .5, y1, W); s.put(p)
        p = Pen(); [burst(p, x, (20, 23.4, 25)[f - 8], (3.4, 5, 3.8)[f - 8], VIOLET, a=.35 * f) for x in foes]; s.put(p)
    elif f == 11: p = Pen(); [burst(p, x, 25, 2.4, VIOLET) for x in foes]; s.put(p)
    up = (0, 0, 0, 0, 0, 1, 1, 2, 0)[min(f, 8)]; s.paste(tiny(16, 29 - up, hands=((16 - dx - 1, dy - up), (16 + dx - 1, dy - up)), glow=lit_, talk=8 <= f < 11))
    for i, (x, y, u) in enumerate(P):
        if f in (6, 7): p = Pen(); burst(p, x, y, (4, 4.8)[f - 6], ((150, 110, 255), LAV)[f - 6], n=4, a=(0, pi / 4)[f - 6]); s.put(p, False)
        mini(s, x, y, 7 if i == 2 else 5, HOT if lit_ else SILVER)
    return s.done()


# ---------------------------------------------------------------- Ultimate
def black_sun(im, x, y, r, a, k=1.0):                    # black disc, white ring, sixteen even rays (white to violet, pink between) with white beads; a = 0 or 1 is the turn, so the ring stays clean
    for i in range(16):
        b, long = i * tau / 16, (i + a) % 2 == 0; pt = lambda d: (round(x + sin(b) * d), round(y - cos(b) * d)); end = r + (4.6 if long else 3) * k
        q = path([pt(r + 1.6), pt(end)]); dots(im, q, (lambda n, m: HOT if n < m / 2 else LAV) if long else PINK, False)
        if long: dots(im, [pt(end)], W, False)
    for j in range(32):
        for i in range(32):
            d = hypot(i - x, j - y)
            if d < r + 1.9: im.putpixel((i, j), (VOID if d < r else HOT if d < r + 1 else VIOLET) + (255,))
def sun_icon(f):                                         # the black sun turns, drags a shade up into itself, falls in to a point, bursts in a ring and opens again
    s = Scene("Ultimate", VIOLET, f, "plain", sky=NIGHT); x, y = 19, 12; a = f // 2 % 2
    r = 4.2 if f < 8 else (4.8, 2.6, 0, 0, 0, 1.2, 2.6, 3.6)[f - 8]
    if f in (11, 12): s.e.rectangle((4, 4, 27, 27), fill=((96, 70, 140), (40, 24, 74))[f - 11])
    elif r: halo(s, x, y, (r + 6.4, r + 4.4), VIOLET)
    s.bake()
    if r: black_sun(s.im, x, y, r, a, .6 if f in (9, 13) else 1)
    if f in (4, 5, 6, 7, 8):                             # rubble goes up with the shade
        for i in range(4): u = (span(f, 3, 9) + i * .17) % 1; p = Pen(); X, Y = 14 + 4.4 * i, 27; p.box(X + (x - X) * u ** 2 - 1, Y + (y - Y) * u - 1, 1.8, 1.8, (118, 108, 176), .8); s.put(p)
    u = span(f, 3, 9) ** 1.3
    if f < 9: pulled(s, 23.6 + (x + .5 - 23.6) * u, 28 + (y + 3 - 28) * u - (f % 2 if f < 3 else 0), u)
    elif f > 13: small_foe(s, 23.6 + 3 * (15.5 - f), 28)
    if f == 10: p = Pen(); burst(p, x + .5, y + .5, 5, HOT, n=4); s.put(p)
    if f in (11, 12, 13):                                # the ring of void light
        k = (6, 10.4, 14)[f - 11]; p = Pen()
        for col, w in ((VIOLET, 3.4), (PINK, 2), (HOT, 1)): p.line([(x + sin(i * tau / 36) * k, y + cos(i * tau / 36) * k) for i in range(37)], col, w * (1.2, 1, .6)[f - 11])
        if f < 13: burst(p, x, y, (7, 3.4)[f - 11], PINK if f == 12 else LAV, a=.3)
        s.put(p)
    g = (16, 21) if f < 7 or f > 14 else (15, 18) if f in (7, 14) else (16, 24.6)      # she reaches up to it, then pulls it down hard
    s.paste(tiny(9 - (f in (11, 12)), 32 + (f in (10, 11)), hands=(None, g), glow=6 <= f < 14, talk=9 <= f < 13)); return s.done()


GX, GY, GR = 17.6, 13.4, 11
CRACK = path([(18, 3), (18, 5), (16, 8), (16, 9), (18, 11), (18, 14), (16, 16), (16, 18), (18, 20), (18, 22), (17, 23), (17, 27)])       # the shipped gold crack: thin, jagged, top to bottom
def galaxy(a, gap=0):                                    # three arms (pink, violet, white) round a bright heart; gap = how far each half moves away from the crack
    p = Pen(); p.oval(GX, GY, GR, (26, 18, 74)); p.oval(GX, GY, GR * .66, (50, 32, 124))
    for j, c in enumerate((PINK, VIOLET, HOT)):
        q = [(GX + sin(a + j * tau / 3 - u * 4) * GR * (.1 + .86 * u), GY - cos(a + j * tau / 3 - u * 4) * GR * (.1 + .86 * u)) for u in [i / 28 for i in range(29)]]
        p.line(q[:20], c, 1.9); p.line(q[19:], dim(c, .18), 1.4)
    p.oval(GX, GY, 2.7, (255, 214, 214)); p.oval(GX, GY, 1.7, W); g = shrink(p.im)
    if not gap: return g
    cx = {}; [cx.setdefault(y, x) for x, y in CRACK]; n = np.asarray(g); yy, xx = np.mgrid[:32, :32]; m = xx < np.array([cx.get(y, 17) for y in range(32)])[:, None]; out = Image.new("RGBA", (32, 32))
    for keep, d in ((m, -gap), (~m, gap)):
        h = n.copy(); h[~keep] = 0; q = Image.new("RGBA", (32, 32)); q.paste(Image.fromarray(h, "RGBA"), (d, 0)); out.alpha_composite(q)
    return out
REST = ((13, 23), 3.3)
SWING = [REST, ((13, 22), 3.4), ((12, 17), 4.1), ((13, 18), 3.0), ((13, 19), 1.95), ((13, 22), 1.4), ((13, 22), 1.7), ((13, 23), 2.5)] + [REST] * 8      # fist and angle of the staff: wound back, over her head, down on the galaxy, back upright
def galaxy_icon(f):                                      # she swings the staff: the hairline crack lights up, the galaxy parts in two halves, three stars fall on the foe, it heals to a hairline again
    s = Scene("Ultimate", PINK, f, "stars", sky=NIGHT); gap = 0 if f < 6 or f > 12 else (1, 2, 2, 2, 2, 2, 1)[f - 6]
    halo(s, GX, GY, (12, 10.6), VIOLET); s.bake(); a = -radians_(27 * min(f, 5) + 15 * max(0, min(f, 11) - 5) + 27 * max(0, f - 11)); s.paste(galaxy(a, gap))
    if gap: dots(s.im, [(x + i, y) for x, y in CRACK for i in range(1 - gap, gap - 1)], VOID, False); dots(s.im, [(x - gap, y) for x, y in CRACK], (255, 206, 96), False); dots(s.im, [(x + gap - 1, y) for x, y in CRACK], (226, 164, 66), False)
    else: k = {4: 1, 5: 1, 13: .8, 14: .6}.get(f, .45); base = s.im.copy(); dots(s.im, CRACK, (255, 240, 176) if k == 1 else (255, 206, 96), False); s.im = Image.blend(base, s.im, k)
    [px(s.im, [".l.", "lWl", ".l."], x, y, {"l": (120, 110, 180), "W": W}, False) for x, y in ((5, 5), (25, 4), (26, 24) if not 6 < f < 13 else (5, 5))]
    if 7 <= f < 12: small_foe(s, 24, 28 + (f == 11), hurt=.5 if f == 10 else 0)
    for i, (X, st) in enumerate(((21, 6.4), (26, 7.6), (22, 8.8))):       # the rain
        u = (f - st) / 3
        if 0 < u < 1: Y = 4 + 15 * u; x = X; p = Pen(); p.poly([(x - .9, Y), (x - .5, Y - 5.4), (x + .5, Y - 5.4), (x + .9, Y)], (LAV, PINK, LAV)[i]); s.put(p, False); mini(s, x, Y, 5, HOT)
    if f in (10, 11): p = Pen(); burst(p, 24, 19, (5, 3)[f - 10], PINK, a=.2 * f); s.put(p, f == 10)
    h, w = SWING[f]; im = tiny(8, 28, "S", glow=3 <= f < 12); arm(im, (10, 24.4), h, 1.9, 1); staff(im, h, w, 8, 4); fist(im, h)
    if f in (4, 5): p = Pen(); slash(p, 14, 20, 11, (2.9, 2.3)[f - 4], (2, 1.4)[f - 4], 2.6, LAV); s.put(p, False)
    s.paste(im); return s.done()


ICONS = [("hollow_dead_star_bolt", "Dead Star Bolt", "Extra", "A dead star leaves her palm, seeks out two foes, hits and slows them.", bolt_icon),
         ("hollow_constellation_snare", "Constellation Snare", "Extra", "Five stars join in silver lines and hold every foe inside still.", snare_icon),
         ("hollow_orbit_ring_ward", "Orbit Ring Ward", "Extra", "Four dead stars circle her, soak up blows and fling off foes that press in.", ward_icon),
         ("hollow_void_step", "Void Step", "Extra", "She steps through a tear in space; foes near the exit are slowed.", step_icon),
         ("hollow_cosmos", "Hollow Cosmos", "Unique", "The hole in her chest opens and swallows foes. Wakes eight passives and holds seven attacks.", cosmos_icon),
         ("hollow_sovereign_of_stars", "Sovereign of Stars", "Unique", "Dead stars rise as her crown and star beams fall. Wakes five passives and holds five attacks.", crown_icon),
         ("hollow_collapse_of_the_hollow_sun", "Collapse of the Hollow Sun", "Ultimate", "A black sun drags foes in, falls in on itself and bursts. Two passives and three huge attacks.", sun_icon),
         ("hollow_the_cracked_galaxy", "The Cracked Galaxy", "Ultimate", "She cracks a galaxy open and it rains stars, then heals. Two passives and three huge powers.", galaxy_icon)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Sovereign of Hollow Stars icons (scripted pixel art, preview only)", steps=(0, 4, 9, 11))
    if len(sys.argv) > 1:
        big = Image.new("RGB", (8 * 164, 9 * 164), (20, 22, 32)); [big.paste(i[4][0].resize((160, 160), 0), (k * 164, 0)) for k, i in enumerate(done[:4])]
        [big.paste(v.resize((160, 160), 0), (j % 8 * 164, (1 + 2 * k + j // 8) * 164)) for k, i in enumerate(done[4:]) for j, v in enumerate(i[4])]; big.save(sys.argv[1])
