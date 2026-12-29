"""Abyss Harpooner icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *


# ---------------------------------------------------------------- small helpers
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def band(p, pts, w0, w1, c): n = len(pts) - 1; [p.line([pts[i], pts[i + 1]], c, w0 + (w1 - w0) * i / n) for i in range(n)]      # a line that gets thinner or thicker
def glow(s, x, y, r, c): s.e.ellipse((x - r, y - r, x + r, y + r), fill=c)
def dots(s, pts, c): d = ImageDraw.Draw(s.im); [d.point((round(x), round(y)), fill=c) for x, y in pts if 3 < x < 28 and 3 < y < 28]
def layer(*pens): im = Image.new("RGBA", (32, 32)); [im.alpha_composite(shrink(p.im)) for p in pens]; return im
def scene(kind, f, hi, lo, mid=(16, 14), R=19):          # banded light round a point
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(hi, lo, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / R) + (255,)
    return s
RIM, SEA, LIGHT, DEEP, HOOD = (64, 188, 164), (47, 165, 146), (150, 250, 220), (16, 74, 82), (40, 112, 106)
BRASS, SHELL, WOOD, SKIN, BEARD, RUST, IRON, CORAL = (214, 150, 60), (228, 216, 184), (112, 74, 52), (190, 130, 90), (58, 38, 36), (166, 92, 58), (150, 160, 172), (232, 84, 78)
STILL = {}


def sea(kind, f=0, hi=(44, 132, 136), lo=(8, 26, 46), mid=(16, 4), R=30):      # under water: light from above, slow wavering shafts, rising bubbles
    s = scene(kind, f, hi, lo, mid, R); q = s.im.load()
    for y in range(4, 28):
        for x in range(4, 28):
            if sin(x * .8 - y * .35 + 1.2 * sin(tau * s.t)) > .82 and y < 22: q[x, y] = mix(q[x, y][:3], LIGHT, .2 * (1 - y / 24)) + (255,)
    return s
def finish(s):                                           # a brass rivet in every corner
    im = s.done()
    if s.kind != "Ultimate":
        d = ImageDraw.Draw(im)
        for sx in (0, 1):
            for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 1, BRASS), (1, 2, BRASS), (2, 2, (255, 214, 130)), (3, 1, dim(BRASS)), (1, 3, dim(BRASS)), (3, 2, BRASS), (2, 3, BRASS), (3, 3, K))]
    return im
def bubble(s, x, y, r):
    if r < 1.2: return dots(s, [(x, y)], (190, 250, 236))
    p = Pen(); p.oval(x, y, r, (170, 236, 226)); p.oval(x + .2, y + .2, r - .8, (54, 140, 144)); p.oval(x - r * .35, y - r * .35, r * .3, W); s.put(p, False)
def chain(p, pts, c, r=1.5):                             # links, seen turn about from the side and the edge
    d, last, n = 0, (pts or [(0, 0)])[0], 0
    for q in pts[1:]:
        d += hypot(q[0] - last[0], q[1] - last[1]); last = q
        if d >= r * 1.55:
            d = 0; n += 1
            if n % 2: p.oval(*q, r, c); p.cut(*q, r * .42)
            else: p.oval(*q, r * .62, dim(c, .3))
def lure(s, x, y, r=2.6, g=1): p = Pen(); p.oval(x, y, r, mix(SEA, LIGHT, g)); p.oval(x - .2, y - .2, r * .62, mix(LIGHT, W, g)); s.put(p); glow(s, x, y, r + 1, tuple(int(v * .2 * g) for v in (60, 200, 170)))
FACE = ["......hhHHHHHHHd......", "T...hhHHHHHHHHHHHd...T", "FT.hHHHHHHHHHHHHHHd.TF", ".FThHHEEHHHHHHEEHHdTF.", "TFFhHEEEHHHHHHEEEHdFFT", ".FFhHHHHHHHHHHHHHHdFF.", "..FBbBBbBBbBBbBBbBbF..", "...B.BB.BB.BB.BB.Bb...", "...HkBkkBkkBkkBkkBd...", "...HkkkkkkkkkkkkkHd...",
        "...HkKKKKSSSKKKKkHd...", "...HkSWYYsSSYYWSkHd...", "...HkSSSSsSSSSSSkHd...", "...HHkSSSssSSSSkHHd...", "..HHHDDDDDDDDDDDHHHd..", "..HHHDeDDmmmDDeDHHHd..", ".HHHHDeDDDDDDDeDHHHHd.", ".HHHHGGDeDDDeDGGHHHHd.", ".HHHHDDDeDDDeDDDHHHHd.", "HHHHH.DDDeDeDDD.HHHHHd"]
FC = {"H": HOOD, "h": (74, 164, 150), "d": (22, 66, 70), "T": LIGHT, "F": (38, 130, 118), "E": LIGHT, "B": SHELL, "b": dim(SHELL, .3), "k": (20, 20, 30), "K": (30, 20, 24), "S": SKIN, "s": dim(SKIN, .3), "W": W, "Y": (236, 176, 50), "D": BEARD, "e": (104, 70, 58), "m": (150, 84, 72), "G": BRASS}
MINI = ["T..hHHH..T", ".FhEHHEdF.", "..BHBHBb..", "..kSSSSk..", "..kYSSYk..", "..DDSDDD..", "..HDDDDd..", ".HHDDDHHd.", ".HHGDGHHd.", ".HHHHHHHd."]


# ---------------------------------------------------------------- Extra: still
def fathomtooth(f):                                      # the barbed head shoots out of a sleeve of dark water on its chain (1-4), bites (5), the chain snaps straight (6-9) and winds it back
    o = (30, 21, 12, 4, -3, -4, 0, 0, .6, 0, 1.4, 5, 11, 18, 26, 33)[f]; m = (0, .3, .7, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .7, .4, .1)[f]; w = (0, 2, 2.6, 2.4, 2, 1, .2, .7, .2, .5, .3, .2, .2, .2, .2, .2)[f]
    s = sea("Unique", f, mid=(24, 6), hi=(66, 160, 156)); p = Pen(); P0 = at(5, 27.4, pi * .75); P = at(5 + .707 * o, 27.4 - .707 * o, pi * .75); S = lambda v, u: P0(v + 14 * (1 - m), u * (.35 + .65 * m)); r_ = lambda i: .3 * sin(tau * s.t * 2 + i)
    p.poly([S(13, -5.6), S(20, -7.4), S(36, -9), S(36, 9), S(20, 7.4), S(13, 5.6), S(16, 0)], (14, 58, 78)); p.poly([S(17, -4), S(24, -5.4), S(36, -6), S(36, 1), S(20, 0)], (30, 104, 118)); s.put(p); p = Pen(); [p.oval(*S(v + r_(i), u + r_(i + 2)), r, (206, 246, 236)) for i, (v, u, r) in enumerate(((14, -5.6, 1.4), (17.4, -7, 1.6), (14, 5.6, 1.4), (17.4, 7, 1.6), (22, -8, 1), (22, 8, 1)))]; s.put(p, False)
    p = Pen(); chain(p, [P(17 + i * .5, w * sin(i * .35 + f)) for i in range(44)], IRON, 2.1); s.put(p); p = Pen()
    for v0, L in ((14.4, 6.4), (9.6, 8)): [p.poly([P(v0 - 2.4, 0), P(v0 + 2.6, k * L), P(v0 + 1.6, 0)], SEA if k > 0 else LIGHT) for k in (-1, 1)]
    p.poly([P(0), P(9, -4.8), P(12, -1.8), P(17, -1.6), P(17, 1.6), P(12, 1.8), P(9, 4.8)], SEA); p.poly([P(0), P(9, -4.8), P(12, -1.8), P(17, -1.6), P(17, 0)], LIGHT); p.poly([P(4, 0), P(9, -2.4), P(9.6, 0)], W); p.poly([P(4, .4), P(9, 2.6), P(9.6, .4)], DEEP); s.put(p); p = Pen(); p.line([P(16.4, -2.4), P(16.4, 2.4)], BRASS, 2); s.put(p)
    if f in (5, 6, 7): u = f - 4; [bubble(s, 7 + dx * u, 25 + dy * u, 2.2 - u * .4) for dx, dy in ((-1.2, -3.4), (3.6, .4), (1.6, -3.6), (4.4, -1.6))]; f == 5 and glow(s, 6, 26, 6, (60, 110, 100))
    return finish(s)
def old_salt(f):                                         # the glass float from their hip, knotted in rope: a lungful of air that has been down for years; a small fish swims in it
    s = sea("Extra", hi=(60, 150, 146)); p = Pen(); p.oval(16, 16.6, 10.8, (24, 112, 108)); p.oval(15.4, 16, 10, (62, 178, 156)); p.oval(14.4, 14.8, 7.6, (112, 222, 194)); p.oval(13.2, 13.2, 4.4, (176, 250, 224)); s.put(p); p = Pen()
    for q in (bez((6, 12.6), (16, 6), (26, 12.6)), bez((6, 20.6), (16, 28.6), (26, 20.6)), bez((14, 6), (3.6, 16), (13, 27)), bez((18, 6), (28.4, 16), (19, 27))): p.line(q, (222, 178, 108), 1)
    s.put(p, False); p = Pen(); p.oval(15.4, 17, 5, (246, 140, 56), 3.4); p.oval(14.8, 16, 3.4, (255, 190, 96), 1.6); p.poly([(19, 17), (23.4, 13.2), (23.4, 20.8)], (220, 92, 44)); s.put(p); dots(s, [(12, 16)], K); dots(s, [(9, 13), (9, 12), (10, 11)], W); p = Pen(); p.oval(16, 5.8, 2.6, (232, 196, 132)); p.cut(16, 5.6, 1.1); s.put(p); [bubble(s, *v) for v in ((26, 7, 1.6), (5.6, 7, 1), (6, 25, 1.3))]; return finish(s)
def dark_water(f):                                       # black water, and in it the hood itself looks at you: two great round eyes that see down there, fins spread, bone teeth
    s = sea("Extra", hi=(26, 86, 104), lo=(4, 12, 32), mid=(16, 14), R=18); p = Pen()
    for v in (-1, 1): p.poly([(16 + v * 9, 9), (16 + v * 14.6, 3.6), (16 + v * 13.4, 9), (16 + v * 15.4, 13), (16 + v * 12.6, 15), (16 + v * 14, 20), (16 + v * 9, 18)], (38, 130, 118)); [p.line([(16 + v * 9, 13), (16 + v * x, y)], LIGHT, .8) for x, y in ((14, 4.4), (14.6, 13), (13.2, 19))]
    s.put(p); p = Pen(); p.oval(16, 15.4, 11.4, (20, 74, 80), 10.8); p.oval(16, 14, 10.4, HOOD, 9); p.poly([(13, 6), (16, 2.4), (19, 6)], (74, 164, 150)); s.put(p)
    for x in (10.8, 21.2): p = Pen(); p.oval(x, 13.4, 5, (10, 40, 50)); p.oval(x, 13.4, 4.4, (96, 230, 190)); p.oval(x - .3, 12.9, 3.4, (206, 255, 214)); p.oval(x, 13.4, .95, (8, 24, 36), 3.7); s.put(p); dots(s, [(x - 2.4, 11), (x - 1.4, 11)], W)
    p = Pen(); p.poly([(6.4, 20.4), (16, 22), (25.6, 20.4), (22, 27.4), (10, 27.4)], (10, 14, 26)); [p.poly([(x - 1.3, y), (x + 1.3, y), (x, y + 4.4)], SHELL) for x, y in ((8.6, 20.6), (12.2, 21.4), (16, 21.8), (19.8, 21.4), (23.4, 20.6))]; s.put(p); [glow(s, x, 13.4, 5.6, (10, 44, 36)) for x in (10.8, 21.2)]; return finish(s)


# ---------------------------------------------------------------- Unique row
def deep_keeps(f):                                       # the hunter under the fish hood; the lure sways beside the face on its stalk and its light breathes over it; one blink
    s = scene("Unique", f, (48, 128, 132), (10, 34, 54), (8, 18), 24); a = sin(tau * s.t); X, Y = 7.4 + 2.6 * a, 20 + 1.4 * cos(tau * s.t); g = .5 + .5 * sin(tau * s.t * 2); rows = [v.replace("SWYYs", "SkkSs").replace("SSYYWS", "SSSkkS") if f == 11 else v for v in FACE]
    px(s.im, rows, 7, 6, FC); q = s.im.load()
    for y in range(4, 28):
        for x in range(4, 28): k = max(0, 1 - hypot(x - X, y - Y) / 14) * (.5 + .5 * g); q[x, y] = mix(q[x, y][:3], LIGHT, .42 * k) + (255,)
    p = Pen(); p.line(bez((17, 7), (6 + a, -2), (X, Y - 2), 18), (190, 206, 160), 1.5); s.put(p); lure(s, X, Y, 3.3, .6 + .4 * g); return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel
def anglers_lamp(f):                                     # a small light, alone (0-3); behind it a dull eye opens, the anglerfish pushes in (4-8), the jaws snap shut round the light (9-10), it sinks back
    s = scene("Unique", f, (22, 72, 84), (4, 14, 28), (8, 16), 22); x = (17, 16, 14, 11, 7, 4, 2, 1, 0, 0, 0, 1, 4, 8, 13, 16)[f]; o = (.2, .2, .3, .5, .7, .9, 1, 1.1, 1, .1, 0, .05, .1, .1, .2, .2)[f]; L = f < 9 or f > 13; dark = min(1, x / 15)
    c = lambda v: mix(v, (10, 34, 48), dark * .8); B, D, H = c((86, 74, 96)), c((48, 42, 66)), c((132, 118, 130)); p = Pen(); p.poly([(26 + x, 14), (33 + x, 8), (33 + x, 25)], D); p.poly([(17 + x, 8), (21 + x, 2.6), (24 + x, 5), (27 + x, 3.6), (28 + x, 10)], D); s.put(p)
    p = Pen(); m = 16; p.poly([(9 + x, m - 5 * o - 1), (12 + x, 8.4 - o), (18 + x, 6), (26 + x, 8), (31 + x, 14), (30 + x, 21), (24 + x, 26.6), (15 + x, 27 + o), (8 + x, m + 7 * o + 2), (17 + x, m + 1)], B); p.poly([(12 + x, 8.4 - o), (18 + x, 6), (26 + x, 8), (28 + x, 11), (19 + x, 9.4), (13 + x, 11)], H); p.poly([(24 + x, 26.6), (15 + x, 27 + o), (9 + x, m + 7 * o + 3), (18 + x, 24), (28 + x, 21)], D); s.put(p)
    if o > .4: p = Pen(); p.poly([(9.6 + x, m - 4.6 * o), (18.6 + x, m), (8.6 + x, m + 6.4 * o), (12 + x, m + 1)], c((96, 26, 50))); s.put(p, False)
    p = Pen()
    for i in range(5): u = i / 5; tx = 9.2 + x + 8 * u; p.poly([(tx, m - 5 * o * (1 - u) - .6), (tx + 1.9, m - 5 * o * (1 - u) + .6), (tx + .6, m - 5 * o * (1 - u) + 4.6 * (1 - .4 * u))], c(SHELL)); p.poly([(tx - .4, m + 7 * o * (1 - u) + 1), (tx + 1.6, m + 7 * o * (1 - u) + 1), (tx + .4, m + 7 * o * (1 - u) - 4 * (1 - .4 * u))], c(W))
    s.put(p); p = Pen(); p.oval(19.4 + x, 11.8, 2.6, c((220, 226, 170))); p.oval(18.8 + x, 12, 1.2, K); s.put(p); p = Pen(); fx = min(18 + x, 27); lx, ly = 6.6 + (0 if f > 4 else sin(f) * .6), 15.4 + sin(tau * s.t)
    if L: p.line(bez((fx, 7), (8 + x * .4, -1), (lx, ly - 2), 16), (110, 130, 130), 1.3); s.put(p); lure(s, lx, ly, 2.7)
    elif f == 9: dots(s, [(5, 12), (4, 18), (7, 22), (6, 9)], LIGHT)
    return finish(s)
def drift_net(f):                                        # the net opens over a foe (0-4), falls and lies on him (5-8), the draw rope closes it to a bag and he is hauled off (9-13)
    s = sea("Unique", f); y = (-13, -11, -8, -4, 0, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, -14)[f]; w = (9, 11, 12, 12.4, 12.4, 12, 11.4, 11.4, 11.4, 10, 9, 9, 9, 9, 9, 9)[f]; dy = (0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -2, -5, -12, 14, 0)[f]; low = 24 if f < 9 or f == 15 else 26; bag = 9 <= f < 14
    s.paste(foe(16, 30, (226, 98, 84), arms=(2.5, 2.3) if not 4 < f < 14 else (.4, .4)), 0, dy)
    if f != 14:
        p = Pen(); C = lambda u, v: (16 + (u * w) * sin(pi * (.16 + .34 * v)) ** (.8 if bag else 1) * ((1 - .75 * max(0, v - .6) / .4) if bag else 1), y + dy * (f < 14) + 2 + (low - 2) * v - 3 * u * u * (1 - v))
        for i in range(5): u = -1 + i / 2; p.line([C(u, j / 10) for j in range(11)], (244, 206, 136), 1.3)
        for v in (.12, .42, .72, 1): p.line([C(-1 + i / 6, v) for i in range(13)], (206, 158, 92), 1.3)
        s.put(p, False); p = Pen(); [p.ball(*C(u, 1), 2.3, (250, 120, 60)) for u in (-1, -.5, 0, .5, 1)] if not bag else p.limb([C(-.8, .98), C(.8, .98)], BRASS, 2.6); s.put(p); p = Pen(); p.line([(16, -2), C(0, 0)], SHELL, 1.8); s.put(p)
    return finish(s)
def diving_bell(f):                                      # the brass bell comes down on its chain (0-3), knocks on the ground (4), air pours out under the rim, the hunter looks through the glass, up again (12-15)
    s = sea("Unique", f); y = (-14, -9, -5, -2, 0, -1, 0, 0, 0, 0, 0, 0, -1, -4, -10, -17)[f]; d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(74, 96, 88)); d.line((4, 26, 27, 26), fill=(128, 160, 132)); p = Pen(); chain(p, [(16, -8 + i * .5) for i in range(int((y + 13) * 2) + 4)], IRON, 1.9); s.put(p)
    p = Pen(); p.poly([(11.6, 6.4 + y), (20.4, 6.4 + y), (24.4, 11 + y), (26, 22.6 + y), (6, 22.6 + y), (7.6, 11 + y)], BRASS); p.poly([(18, 6.4 + y), (20.4, 6.4 + y), (24.4, 11 + y), (26, 22.6 + y), (21, 22.6 + y), (20.6, 11 + y)], dim(BRASS, .34)); p.poly([(11.6, 6.4 + y), (13.6, 6.4 + y), (10.4, 11 + y), (9.4, 22.6 + y), (7, 22.6 + y), (8.4, 11 + y)], lit(BRASS, .5)); p.rect(12, 4.6 + y, 20, 7 + y, dim(BRASS, .2), .6); s.put(p)
    p = Pen(); p.rect(4.6, 21.6 + y, 27.4, 25.4 + y, dim(BRASS, .15), 1); p.rect(5, 21.6 + y, 27, 22.8 + y, lit(BRASS, .5)); s.put(p); p = Pen(); p.oval(16, 14.4 + y, 6.2, (150, 96, 44)); p.oval(16, 14.4 + y, 5, (96, 226, 190) if 3 < f < 13 else (48, 150, 140)); s.put(p)
    if 20 > 14 + y > 3: r = [".BBBBBB.", "kkkkkkkk", "SYSSYSkk"[:8], "SSSSSSSk", ".DDDDDD.", "..DDDD.."]; r[2] = ".SYSSYS."; r[3] = ".SSssSS."; px(s.im, r, 12, 12 + y, {**FC, "k": HOOD}, False)
    dots(s, [(12, 11 + y), (13, 10 + y), (12, 12 + y)], W); dots(s, [(x, 24 + y) for x in range(7, 27, 3)], lit(BRASS, .7))
    if 4 <= f <= 14:
        for i in range(8): u = ((f - 4) / 10 * 1.6 + i / 8) % 1; sx = -1 if i % 2 else 1; bubble(s, 16 + sx * (11 - .4 * (i % 3)), 25 - 22 * u, 1.8 - 1 * u)
    return finish(s)
def manta_ride(f):                                       # from above: a manta of living water, the great wings beat, the long tail whips, the hunter kneels on its back
    s = scene("Unique", f, (96, 196, 188), (14, 66, 92), (16, 14), 20); b = cos(tau * s.t); d = ImageDraw.Draw(s.im); o = 1.2 * sin(tau * s.t)
    for i in range(6): x, y = (5, 26, 9, 23, 7, 25)[i], (i * 9 + f * 3) % 48 - 8; 3 < x < 28 and [d.point((x, yy), fill=(176, 238, 226)) for yy in range(int(y), int(y) + 4) if 3 < yy < 28]
    p = Pen(); q = [(16 + 2.4 * sin(tau * (s.t - i * .07)) * i / 10, 20 + i * .9) for i in range(11)]; band(p, q, 2.4, .8, (18, 78, 108)); s.put(p); W2 = 12.6 - 2.4 * (b < -.3) - 1.2 * (b < .3); tip = 16.4 - 3 * b; p = Pen()
    for v, c, l in ((-1, (30, 112, 142), (120, 222, 214)), (1, (18, 84, 116), (70, 178, 186))):
        p.poly([(16, 5 + o), (16 + v * 4, 6.4 + o), (16 + v * 8, 9.4 + o), (16 + v * W2, tip), (16 + v * (W2 - 3), tip + 1.6), (16 + v * 6, 18.6 + o), (16 + v * 2.4, 23 + o), (16, 23 + o)], c); p.poly([(16 + v * 4, 6.4 + o), (16 + v * 8, 9.4 + o), (16 + v * W2, tip), (16 + v * (W2 - 4), tip - 1.4), (16 + v * 5, 10.4 + o)], l)
    s.put(p); p = Pen(); [p.poly([(16 + v * 1.8, 7 + o), (16 + v * 4.2, 7.6 + o), (16 + v * 3.6, 2.8 + o), (16 + v * 2.2, 4 + o)], (120, 222, 214)) for v in (-1, 1)]; s.put(p); dots(s, [(11, 9 + o), (20, 9 + o)], W); dots(s, [(9, 15 + o), (22, 15 + o), (10, 17 + o), (21, 17 + o)], (170, 244, 230))
    px(s.im, ["T.hHd.T", "FhHHHdF", ".HHHHd.", "BHHHHdB", "BbGGGbB", ".HHHHd.", ".hHHHd.", "..HHd.."], 12, 10 + o, {**FC, "H": (64, 150, 136), "h": (130, 226, 200)}); lure(s, 16, 8.4 + o, 1.6); return finish(s)
def reef(f):                                             # a knock; antler coral, a fan, tubes and a brain stone shoot up (1-6), sway, bleach white from the tips (11-13) and sink to sand
    s = sea("Unique", f); g = (.06, .2, .45, .75, 1.02, 1.08, 1, 1, 1, 1, 1, 1, .9, .6, .3, .1)[f]; wh = (0,) * 10 + (.2, .5, .8, 1, 1, 1); wh = wh[f]; sw = .6 * sin(tau * s.t * 2); C = lambda c: mix(c, (240, 236, 224), wh)
    p = Pen(); p.poly([(16 + (x - 16) * 1, 27 - (27 - y) * g) for x, y in ((5, 27), (4.4, 16), (7, 11), (11.4, 12.4), (13.6, 18), (12, 27))], C((150, 84, 190))); [p.line([(9, 27), (4.8 + i * 2.2, 27 - (14 - abs(i - 1.4)) * g)], C((206, 140, 232)), .9) for i in range(4)]; s.put(p)
    p = Pen(); [(p.rect(x, 27 - h * g, x + 3.4, 28, C((240, 140, 60))), p.rect(x, 27 - h * g, x + 1.2, 28, C((255, 196, 110))), p.oval(x + 1.7, 27 - h * g, 1.7, C((255, 214, 140)), .9)) for x, h in ((19.6, 12), (23, 16.6), (26, 9))]; s.put(p); p = Pen()
    def br(x, y, a, ln, w, n): x2, y2 = x + sin(a) * ln, y - cos(a) * ln; p.limb([(x, y), (x2, y2)], C(CORAL), w); n and [br(x2, y2, a + v, ln * .76, w * .8, n - 1) for v in (-.55, .5)] or p.oval(x2, y2, w * .55, C(LIGHT) if n == 0 and wh < .5 else W)
    br(15.6, 28, .05 * sw, 8.6 * g, 3.6, 3) if g > .15 else None; s.put(p); p = Pen(); p.oval(21, 27, 4.4 * min(1, g + .1), C((236, 128, 156)), 4 * g); [p.line([(18.6 + i * 2, 27), (19 + i * 1.8, 27 - 2.4 * g)], C((176, 70, 110)), .8) for i in range(3)]; s.put(p)
    d = ImageDraw.Draw(s.im); d.rectangle((4, 27, 27, 27), fill=(206, 186, 140)); f in (1, 2, 13, 14) and dots(s, [(5 + i * 3, 25 - (i * 5 + f) % 3) for i in range(8)], (236, 216, 164))
    if 5 <= f <= 11: x = 4 + (f - 5) * 3.6; p = Pen(); p.oval(x, 7, 1.9, (255, 224, 90), 1.4); p.poly([(x - 1.4, 7), (x - 3.4, 5.4), (x - 3.4, 8.6)], (240, 170, 50)); s.put(p)
    return finish(s)
def hook_line(f):                                        # rings on the surface above, a big iron hook with a red float comes down (0-4), swings, a foe is on it (7), the line jerks him up (9-12)
    s = scene("Unique", f, (150, 222, 210), (14, 60, 80), (16, 1), 25); y = (-4, 0, 2, 1, 2, 2, 2, 2, 2, 3, 1, -5, -13, -21, -16, -9)[f]; x = 1.4 * sin(tau * f / 6) if f < 7 else 0; d = ImageDraw.Draw(s.im); r = 4 + (f % 8) * 1.4; [d.arc((16 - q, 5 - q * .22, 16 + q, 5 + q * .22), 0, 360, fill=mix(W, (90, 190, 186), q / 18)) for q in (r, r + 6) if q < 17]
    if 6 < f < 14: s.paste(foe(17, 31, (226, 98, 84), arms=(.2, .2), hurt=.8 if f == 7 else 0), 0, y + 1)
    p = Pen(); p.line([(16 + x * .3, -2), (16 + x, 6 + y)], W, 1.1); s.put(p); p = Pen(); q = [(18 + x, 9 + y), (18 + x, 19 + y)] + [(13 + x + 5 * cos(a), 19.6 + y + 5.6 * sin(a)) for a in (i * pi / 10 for i in range(11))] + [(8 + x, 15.4 + y)]
    p.line(q, (70, 78, 98), 3.8); p.line([(a - .5, b - .3) for a, b in q], IRON, 2.6); p.line([(a - 1, b - .5) for a, b in q[:9]], (226, 236, 240), 1.1); p.poly([(5.4 + x, 17 + y), (8.4 + x, 10.6 + y), (12.4 + x, 17.4 + y), (9 + x, 16 + y)], (200, 210, 220)); s.put(p)
    p = Pen(); p.poly([(18 + x, 9 + y), (24 + x, 6 + y), (27 + x, 9 + y), (25 + x, 14 + y), (20 + x, 13 + y)], CORAL); p.poly([(18 + x, 9 + y), (27 + x, 9 + y), (25 + x, 14 + y), (20 + x, 13 + y)], dim(CORAL)); s.put(p); p = Pen(); p.ball(17.6 + x, 6.6 + y, 3.6, (236, 60, 50)); p.rect(14 + x, 6.6 + y, 21.2 + x, 8 + y, W); s.put(p); return finish(s)


# ---------------------------------------------------------------- Ultimate row
def sea_stands_up(f):                                    # they lift the harpoon; behind them the sea stands up, higher and higher (0-7), hangs over with claws of foam (8-10), falls round them (11-13), runs out
    s = scene("Ultimate", f, (255, 236, 176), (216, 134, 96), (23, 17), 22); g = (.35, .45, .58, .7, .82, .94, 1, 1.05, 1.08, 1.08, 1.05, .9, .7, .5, .38, .32)[f]; c = max(0, min(1, (f - 5) / 4)) if f < 12 else 0
    p = Pen(); H = lambda y: 28 - (28 - y) * g
    p.poly([(2, 30), (2, H(12)), (6, H(5)), (13, H(2)), (20 + 2 * c, H(3 + 2 * c)), (24 + 2.4 * c, H(7 + 4 * c)), (22 + 1 * c, H(8 + 3 * c)), (17, H(8)), (12, H(12)), (10, H(20)), (14, H(26)), (30, H(25)), (30, 30)], (14, 74, 104)); p.poly([(2, 30), (2, H(15)), (7, H(8)), (13, H(5.4)), (17, H(6)), (10.4, H(10)), (8, H(17)), (9, H(24)), (14, 30)], (34, 138, 152)); p.poly([(3, H(24)), (4.6, H(15)), (8.4, H(10)), (6.4, H(17)), (6.4, H(26))], (122, 222, 206)); s.put(p); p = Pen()
    [p.oval(x + c * o, H(y + c * v), r * min(1, g + .2), W if i % 2 else (206, 240, 236)) for i, (x, y, o, v, r) in enumerate(((5, 6, 0, 0, 1.8), (9, 3.4, 0, 0, 2), (13, 2.4, 0, 0, 2), (17, 2.8, .6, 1, 2.2), (20.6, 4, 2, 2, 2.3), (23.4, 7, 2.6, 4, 2.2), (20.4, 9.4, 2, 4, 1.6)))]; s.put(p)
    if 8 <= f <= 11: dots(s, [(17 + i * 2.6, 14 + (i * 3 + f * 2) % 6) for i in range(4)], W)
    p = Pen(); p.limb([(24.4, 28), (24.4, 17)], WOOD, 1.8); p.poly([(24.4, 9.4), (21, 17), (24.4, 15.6), (27.8, 17)], LIGHT); p.poly([(24.4, 9.4), (24.4, 15.6), (27.8, 17)], SEA); s.put(p)
    px(s.im, ["T..hHHHH..T", "FT.hEHHEd.TF"[:11], ".FhHHHHHHF.", "..BHBBHBb..", "..kSSSSSk..", "..kYSSSYk..", "..DDSSSDD..", "..HDDDDDd..", ".HHDDDDDHd.", "HHHGDDDGHHd", "HHHHDDDHHHd"], 12, 17, {**FC, "H": (28, 96, 96)}); p = Pen(); p.limb([(21.6, 27), (24.4, 24)], HOOD, 2.4); p.oval(24.4, 23.4, 1.5, SKIN); s.put(p); lure(s, 11.4, 21 + sin(tau * s.t), 1.8); return finish(s)


# ---------------------------------------------------------------- the three attacks of the Ultimate
def krakens_anchor(f):                                   # the rusty anchor falls (0-2); arms with suckers rise round it (3-7), lay themselves over it (7-10), and drag it under (11-14)
    s = sea("Ultimate", f, (150, 220, 196), (22, 70, 88)); y = (-13, -6, 0, -1, 0, 0, 0, 0, 0, 0, 1, 2, 7, 14, 22, -22)[f]; g = (.1, .1, .2, .35, .55, .8, 1, 1.05, 1.08, 1.06, 1, 1, .95, .8, .5, .25)[f]; w = sin(tau * s.t * 2) * .8; DK, LT = (96, 36, 96), (190, 74, 138)
    def arm(q, r, c): p = Pen(); band(p, q, r, 1.5, dim(c, .35)); band(p, [(a - .4, b - .4) for a, b in q], r * .62, .8, c); [p.oval(a + .8, b + .6, .8, (255, 200, 206)) for a, b in q[2::3]]; s.put(p)
    G = lambda yy: 28 - (28 - yy) * g
    for v in (-1, 1): arm(bez((16 + v * 7, 30), (16 + v * (14.6 + w * .5), G(20)), (16 + v * 10.4, G(9)), 9) + [(16 + v * (10.4 - 2.6 * sin(i * .55)), G(9) - 2.6 * (1 - cos(i * .55)) + 1.4 * (i > 4)) for i in range(1, 6)], 4.6, DK)
    p = Pen(); chain(p, [(16, -8 + i * .5) for i in range(max(0, int((y + 13) * 2)))], IRON, 1.9); s.put(p); p = Pen(); p.limb([(16, 7.4 + y), (16, 24 + y)], RUST, 3.8); q = [(16 + 8.4 * sin(a), 15 + y + 9.4 * cos(a)) for a in (-1.45 + 2.9 * i / 12 for i in range(13))]; p.limb(q, RUST, 3.4); [p.poly([(16 + v * 4.6, 17.4 + y), (16 + v * 9.4, 10.4 + y), (16 + v * 11.6, 18 + y)], RUST if v > 0 else lit(RUST, .3)) for v in (-1, 1)]; p.limb([(10.4, 10.2 + y), (21.6, 10.2 + y)], (128, 86, 64), 2.8); p.oval(16, 6 + y, 2.8, RUST); p.cut(16, 6 + y, 1.2); s.put(p); dots(s, [(12, 23 + y), (19, 22 + y), (15, 17 + y), (8, 17 + y)], (96, 200, 130)); dots(s, [(16, 13 + y), (13, 10 + y)], SHELL)
    if f > 5 and f < 15: k = min(1, (f - 5) / 2); arm(bez((6, 31), (8, G(24)), (11 + 1 * k, 21), 6) + bez((12, 21), (16, 21), (12 + 9 * k, 14 - w * .3), 6)[1:], 3.8, LT)
    d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(6, 26, 44)); [d.line((5 + (i * 7 + f) % 20, 26, 8 + (i * 7 + f) % 20, 26), fill=(150, 236, 216)) for i in range(3)]; f in (2, 13, 14) and dots(s, [(9 + i * 2, 24 - (i * 3) % 5) for i in range(8)], W); return finish(s)
def whalefall(f):                                        # a whale of dark, clear water breaches (0-5), its heart like a lantern behind the ribs, hangs, turns on its side (6-8), falls (9-11): a wall of water
    s = scene("Ultimate", f, (250, 222, 160), (44, 108, 128), (23, 8), 22); y = (20, 13, 7, 2, -1, -2, -2, -1, 1, 5, 12, 20, 28, 30, 30, 26)[f]; a = (8, 6, 4, 0, -4, -10, -18, -30, -44, -58, -70, -80, -80, -80, 8, 8)[f]; p = Pen(); BODY, BACK, BEL = (34, 104, 128), (16, 60, 88), (196, 232, 220)
    p.poly([(8, 30), (7.6, 22), (9, 14), (13, 7.4), (18, 4.6), (22.4, 5.6), (24.4, 9.6), (24, 16), (21.4, 23), (19, 30)], BODY); p.poly([(8, 30), (7.6, 22), (9, 14), (13, 7.4), (18, 4.6), (14.6, 9), (11.6, 16), (11, 24), (12, 30)], BACK); p.poly([(24.4, 9.6), (24, 16), (21.4, 23), (19, 30), (17, 30), (19.4, 22), (20.6, 15), (20.4, 9.6)], BEL); [p.line([(20.8 + .1 * i, 11 + i * 3.4), (23.6 - .6 * i, 11.8 + i * 3.4)], (120, 176, 176), .8) for i in range(4)]; L = layer(p)
    p = Pen(); p.poly([(11, 16), (3.4, 18 - 2 * sin(tau * s.t)), (4, 23), (11.4, 20)], BACK); L.alpha_composite(shrink(p.im)); p = Pen(); h = 1 + .22 * sin(tau * s.t * 3); [p.line(bez((12.4, 15 + i * 3), (15, 13.6 + i * 3), (18, 16 + i * 3)), (134, 208, 200), 1) for i in range(4)]; p.oval(15.4, 18.4, 3 * h, (255, 176, 74)); p.oval(15.2, 18, 1.7 * h, (255, 246, 190)); L.alpha_composite(shrink(p.im, False)); d = ImageDraw.Draw(L); d.rectangle((18, 10, 19, 11), fill=K + (255,)); d.point((18, 10), fill=W + (255,))
    L = turn(L, a, 16, 19); s.paste(L, 0, y); u = (.5, .8, 1, .8, .6, .3, .1, 0, 0, .3, 1, 1.5, 1.7, 1.4, .8, .4)[f]; p = Pen()
    for i in range(9): x = 4 + i * 3; hh = u * (4 + 3.4 * ((i * 5) % 4) / 2) * (1.5 if f in (11, 12) and i in (0, 1, 7, 8) else 1); p.poly([(x - 2.4, 29), (x + sin(i + f) * .8, 27 - hh), (x + 2.4, 29)], (214, 246, 238) if i % 2 else (110, 200, 194))
    s.put(p, False); d = ImageDraw.Draw(s.im); d.rectangle((4, 26, 27, 27), fill=(20, 82, 104)); [d.line((4 + (i * 6 + f) % 22, 26, 7 + (i * 6 + f) % 22, 26), fill=W) for i in range(4)]; r = random.Random(4); u > .5 and dots(s, [(r.uniform(4, 27), 25 - r.uniform(0, 14) * u) for _ in range(9)], W); return finish(s)
def wreck(f):                                            # the bow of a drowned ship breaks up out of the ground (0-4) under torn, glowing green sails, ploughs on with a bow wave (5-11), dips and goes under
    s = scene("Ultimate", f, (156, 206, 196), (26, 66, 86), (10, 8), 24); y = (13, 6, 2, 0, -1, 0, 1, 0, -1, 0, 1, 0, 3, 9, 17, 22)[f]; a = (26, 22, 16, 9, 4, 2, 0, 2, 4, 2, 0, -2, -8, -16, -20, 24)[f]; w = sin(tau * s.t * 2)
    m = Pen(); m.limb([(12, 22), (12, 1)], WOOD, 2); m.limb([(6, 5), (18, 5)], WOOD, 1.6); m.limb([(19, 15), (29, 8)], WOOD, 2); L = layer(m); m = Pen(); m.poly([(6.4, 6), (17.6, 6), (19 + w, 10), (17 + w, 14), (15 + w, 11.4), (13 + w, 14.6), (10.6, 11.6), (8.4 + w, 14.4), (7 + w, 11), (5.8, 12)], (52, 196, 146)); m.poly([(8, 6.8), (12, 6.8), (12 + w, 11), (9 + w, 11)], (166, 255, 206)); m.poly([(18.6, 5), (27, 8.6), (20.4, 12.4)], (38, 150, 122)); L.alpha_composite(shrink(m.im))
    m = Pen(); m.poly([(2, 14), (8, 15.6), (19, 15.6), (28.4, 11.6), (26, 19), (21.6, 26), (3, 27)], WOOD); m.poly([(2, 14), (8, 15.6), (19, 15.6), (28.4, 11.6), (27.4, 14.4), (19.4, 18), (8, 18), (2, 16.6)], (190, 134, 84)); m.poly([(3, 23.4), (23.4, 23.4), (21.6, 26), (3, 27)], dim(WOOD, .4)); m.rect(6, 19.2, 10, 22.4, (18, 22, 34)); m.rect(13, 19.2, 17, 22.4, (18, 22, 34)); L.alpha_composite(shrink(m.im)); m = Pen(); m.ball(25.6, 16.4, 2.5, (150, 250, 190)); L.alpha_composite(shrink(m.im)); d = ImageDraw.Draw(L); [d.rectangle((q, 20, q + 1, 20), fill=(120, 250, 180, 255)) for q in (7, 14)]
    s.paste(turn(L, a, 14, 22), 0, y); p = Pen(); u = (1.2, 1.2, 1.1, 1, .9, 1, 1.1, 1, .9, 1, 1.1, 1, 1.3, 1.2, .8, .9)[f]
    for i in range(8): x = 3 + i * 3.6; h = u * (1 + 1.6 * ((i * 3 + f // 2) % 3) + (4.4 if i > 5 else 0)); p.poly([(x - 3, 30), (x - 1 + sin(f + i), 27 - h), (x + 3, 30)], (206, 244, 230) if (i + f // 2) % 2 else (56, 136, 142))
    s.put(p); return finish(s)


ICONS = [
    ("harpooner_old_salt", "Old Salt", "Extra", "Passive. Their glass float: a lungful of air, long under water.", old_salt),
    ("harpooner_eyes_for_the_dark_water", "Eyes for the Dark Water", "Extra", "Passive. The hood looks at you out of black water; it sees down there.", dark_water),
    ("harpooner_what_the_deep_keeps", "What the Deep Keeps", "Unique", "The hunter under the fish hood; the lure swings past the face. Wakes five passives and holds seven attacks.", deep_keeps),
    ("harpooner_fathomtooth", "Fathomtooth", "Unique", "Attack. The barbed head shoots out of a sleeve of dark water on its chain, bites and is wound back.", fathomtooth),
    ("harpooner_anglers_lamp", "Angler's Lamp", "Unique", "Attack. A small light, and then what it is hanging from.", anglers_lamp),
    ("harpooner_drift_net", "Drift Net", "Unique", "Attack. A net with cork floats falls over a foe, closes and is hauled in.", drift_net),
    ("harpooner_diving_bell", "Diving Bell", "Unique", "Attack. The brass bell is let down, the hunter looks out through the glass.", diving_bell),
    ("harpooner_manta_ride", "Manta Ride", "Unique", "Attack. A manta of living water carries them.", manta_ride),
    ("harpooner_reef_in_bloom", "Reef in Bloom", "Unique", "Attack. A whole reef shoots up out of the sand and bleaches.", reef),
    ("harpooner_hook_and_line", "Hook and Line", "Unique", "Attack. A big hook sinks down from above and jerks a foe up.", hook_line),
    ("harpooner_the_sea_stands_up", "The Sea Stands Up", "Ultimate", "They lift the harpoon and the sea stands up behind them. Wakes two passives and holds three attacks.", sea_stands_up),
    ("harpooner_krakens_anchor", "Kraken's Anchor", "Ultimate", "Attack, the big one. A rusty anchor falls, the arms that hold it drag everything under.", krakens_anchor),
    ("harpooner_whalefall", "Whalefall", "Ultimate", "Attack. A whale of clear dark water breaches, turns and falls.", whalefall),
    ("harpooner_the_wreck_sails_again", "The Wreck Sails Again", "Ultimate", "Attack. A drowned ship ploughs up out of the ground under torn green sails.", wreck),
]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Abyss Harpooner icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
