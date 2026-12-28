"""Runebound Scholar icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, PAPER, INK, PURP, LILAC, GILT, SKIN, HAIR, STEEL = (222, 178, 92), (244, 228, 190), (44, 24, 66), (92, 47, 120), (160, 104, 210), (240, 188, 78), (214, 160, 124), (59, 65, 155), (206, 200, 224)
PALE, GLOW = (255, 238, 176), (255, 214, 104)
STILL = {"runebound_ink_blot": 8, "runebound_bookmark": 6, "runebound_in_brackets": 6, "runebound_dust_jacket": 7, "runebound_pop_up_chapter": 8, "runebound_unwritten_page": 9}
RUNES = [[".XX", "X.X", "XX."], ["X.X", "XXX", ".X."], ["X..", "XXX", "..X"], [".X.", "X.X", "XXX"], ["XX.", ".XX", "XX."], ["X.X", ".X.", "XX."]]


def page(kind, f=0, inner=(255, 246, 214), outer=(204, 170, 122), mid=(15, 13)):   # an old page: fibres, a brown edge, a stain
    s = Scene(kind, RIM, f); q = s.im.load(); r = random.Random(5)
    for y in range(32):
        for x in range(32): c = mix(inner, outer, max(0, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 - 4) / 15); q[x, y] = (mix(c, (150, 108, 70), .18) if r.random() < .05 else mix(c, W, .3) if r.random() < .05 else c) + (255,)
    return s
def night(kind, f=0, inner=(92, 50, 118), outer=(28, 16, 48), mid=(16, 14)):       # the study by night: dark aubergine with rows of far, dim runes
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): c = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18); q[x, y] = c + (255,)
    for j in range(4):
        for i in range(5):
            for y, v in enumerate(RUNES[(i * 2 + j) % 6]):
                for x, k in enumerate(v):
                    if k == "X" and (X := 4 + i * 5 + x) < 28 and (Y := 5 + j * 6 + y) < 28: q[X, Y] = mix(q[X, Y][:3], LILAC, .22) + (255,)
    return s
def finish(s):                                           # the gold corner of a book cover with one violet stud
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in [(a, b, PALE if a + b < 3 else GILT if a + b < 5 else dim(GILT, .4)) for a in range(1, 6) for b in range(1, 6) if a + b < 6] + [(2, 2, PURP)]]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def rune(s, n, x, y, c, k=1):                            # a rune of 3x3 cells, each k pixels
    d = ImageDraw.Draw(s.im); [d.rectangle((x + i * k, y + j * k, x + i * k + k - 1, y + j * k + k - 1), fill=c) for j, v in enumerate(RUNES[n % 6]) for i, z in enumerate(v) if z == "X"]
def BIG(s, x, y, c): p = Pen(); [p.line([(x + a, y + b) for a, b in v], c, 2.2) for v in ([(-3.8, 6), (4, -1.6), (0, -6), (-4, -1.6), (3.8, 6)],)]; s.put(p, False)   # one tall sign
def quill(s, x, y, a, L=17, w=6.4):                      # gold nib at (x, y), the cream feather goes along angle a and bends at the end
    P = at(x, y, a); p = Pen(); p.poly([P(5, -.6), P(8, -w * .5), P(L * .7, -w * .62), P(L * .92, -w * .3), P(L + 1.6, w * .3), P(L * .84, w * .42), P(L * .62, w * .54), P(8, w * .3), P(5, .6)], PAPER); p.poly([P(5, .2), P(L * .95, .3), P(L + 1.6, w * .3), P(L * .84, w * .42), P(L * .62, w * .54), P(8, w * .3)], (226, 180, 104)); p.poly([P(L * .5, -w * .6), P(L * .56, -w * .2), P(L * .6, -w * .62)], (190, 140, 90)); p.line([P(4), P(L * .86, .2)], (150, 96, 50), .9); s.put(p); p = Pen(); p.poly([P(0), P(3, -1.6), P(6, -.9), P(6, .9), P(3, 1.6)], GILT); p.poly([P(0), P(3, -1.6), P(6, -.9), P(3, 0)], PALE); s.put(p)
def book(s, y, h, c=PURP, glow=0, w=12.4):               # an open book lying open towards us: cover, page block, two arched pages, light in the fold
    p = Pen(); p.poly([(16 - w - 1, y - 1), (16, y + 2), (16 + w + 1, y - 1), (16 + w + 1, y + h), (16, y + h + 2.6), (16 - w - 1, y + h)], c); s.put(p); p = Pen()
    for v in (-1, 1): p.poly([(16, y + 1.4), (16 + v * 4, y - .8), (16 + v * w, y - 2), (16 + v * w, y + h - 2), (16 + v * 4, y + h - 1), (16, y + h + 1)], PAPER if v < 0 else (250, 238, 206)); p.poly([(16, y + 1.4), (16 + v * 3, y - .4), (16 + v * 3, y + h - .6), (16, y + h + 1)], mix((206, 176, 130), GLOW, glow))
    s.put(p); d = ImageDraw.Draw(s.im)
    for x in (3, 27): d.rectangle((x, round(y + h) - 1, x + 1, round(y + h)), fill=GILT)
MINI = ["G.....G", "GGGGGGG", "GYGGGYG", "GKYKYKG", ".GGGGG.", "ddddddd", "..d.d.."]
FACE = ["....hHHhHHHh....", "..hHHhHHHHHHHh..", ".hHHhHHHhHHHHHh.", ".HHhHHHsHHhHHHH.", "hHHHHHsSsHHHhHHh", "HHHHHsSSSsHHHHHH", "HHhHsSSSSSsHHhHH", "HHHKKKSSSKKKSHHH", "HHSWYsSSGGGGGHHH", "HHSWYSSSGWYsGgHH", "HhSSSSssGWYSGgHH", "HH.SSSSsSGGGS.HH", "hH.sSSSSSSmSs.Hh", ".H..sSmmmmSs..H.", ".h...sSSSSs...h."]
FC = {"H": HAIR, "h": (104, 116, 214), "S": SKIN, "s": (170, 112, 96), "K": (38, 40, 104), "W": W, "Y": (232, 164, 40), "G": GILT, "g": dim(GILT, .3), "m": (136, 62, 66)}


# ---------------------------------------------------------------- Extra: still
def underline(f):                                        # a row of runes on an old page and, under it, one fat stroke of gold; the quill still stands at its end
    s = page("Extra", mid=(14, 10)); p = Pen(); p.line([(6, 14.6), (10.6, 9), (8.4, 6), (6.2, 9), (10.8, 14.6)], INK, 1.7); p.line([(15.6, 5.6), (15.6, 14.4)], INK, 1.7); p.line([(13, 9), (15.6, 5.8), (18.2, 9)], INK, 1.7); s.put(p, False); p = Pen(); q = bez((4, 20.6), (12, 17.4), (20.6, 21.2)); p.line(q, GILT, 4.2); p.line([(x, y - .9) for x, y in q[1:]], PALE, 1.4); [p.poly([(4 + i * 3, 21.4 - i * .5), (6.4 + i * 3, 21.2 - i * .5), (4.6 + i * 3, 25 - (i % 2) * 1.4)], GILT) for i in (0, 2, 3)]; s.put(p); quill(s, 20.4, 23.6, pi - .34, 19, 7.4); return finish(s)
def reading_glass(f):                                    # the one gold eyeglass on its chain: outside it the dark page is a tangle, inside the rune stands clear and bright
    s = night("Extra", mid=(14, 15)); d = ImageDraw.Draw(s.im); r = random.Random(4); [d.line((x, y, x + r.randrange(-2, 3), y + r.randrange(-2, 3)), fill=(132, 88, 164)) for y in range(5, 28, 4) for x in range(5, 28, 3)]; p = Pen(); q = bez((22, 20), (28, 30), (27.6, 14)) + bez((27.6, 14), (27, 6), (23, 3))[1:]; [p.oval(x, y, .95, GILT if i % 2 else dim(GILT, .3)) for i, (x, y) in enumerate(q)]; s.put(p)
    p = Pen(); p.oval(14, 15, 10.4, dim(GILT, .3)); p.oval(13.8, 14.8, 9.8, GILT); p.oval(14, 15, 8, (255, 244, 208)); s.put(p); p = Pen(); p.oval(23.2, 20, 1.9, GILT); s.put(p); d = ImageDraw.Draw(s.im); BIG(s, 14, 15, PURP); [d.line(v, fill=W) for v in ((8, 13, 11, 9), (8, 12, 10, 9))]; d.arc((4, 5, 23, 24), 190, 280, fill=PALE); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def reads_back(f):                                       # they look up from the book with a crooked smile; its light breathes, page after page turns by itself, the eyeglass flashes; one blink
    s = night("Unique", f, mid=(16, 24)); g = .5 + .5 * sin(tau * s.t); rows = [v.replace("WY", "sS") if f in (12, 13) and i == 8 else v.replace("SWYS", "SKKS").replace("GWYSG", "GKKSG") if f in (12, 13) and i in (9, 10) else v for i, v in enumerate(FACE)]; s.e.ellipse((4, 14, 27, 32), fill=(50 + int(50 * g), 34 + int(36 * g), 10)); s.bake(); px(s.im, rows, 8, 4 + (f in (3, 4, 5)), FC)
    if f in (7, 8): d = ImageDraw.Draw(s.im); [d.point(v, fill=W) for v in ((17, 13), (18, 12), (19, 14), (20, 12))]
    book(s, 21, 6, PURP, .4 + .6 * g); d = ImageDraw.Draw(s.im); [d.line((x, y, x + 1, y), fill=(120, 84, 130)) for x in (6, 9, 20, 23) for y in (21, 23, 25) if (x + y) % 5]
    u = (s.t * 2) % 1; a = pi * u; X, Y = 16 + 11 * cos(a), 20.6 - 8 * sin(a); p = Pen(); p.poly([(16, 22), ((16 + X) / 2, (22 + Y) / 2 - 2 * sin(a)), (X, Y), (X, Y + 6 - 1.4 * sin(a)), ((16 + X) / 2, (22 + Y) / 2 + 5), (16, 28)], W if a < pi / 2 else PAPER); s.put(p); r = random.Random(3)
    for i in range(5): v = (r.random() + s.t) % 1; rune(s, i, int(4 + r.random() * 3 + (i % 2) * 19), int(19 - 15 * v), mix(GLOW, (92, 50, 118), v)) if v < .85 else None
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def ink_blot(f):                                         # a drop falls on the page (0-3), a blot runs out with long fingers (4-7), two eyes blink in it (7-11), the page drinks it up
    s = page("Unique", f); g = (0, 0, 0, 0, .45, .8, 1.04, 1, 1, 1, 1, .98, .84, .6, .34, .12)[f]; [rune(s, n, 5 + (i % 4) * 6, 5 + i // 4 * 6, (190, 152, 116)) for i, n in enumerate((0, 2, 4, 1, 3, 5, 0, 2, 4, 3, 1, 0, 5, 2, 3, 4))]
    if f < 4 or f == 15: y = {15: 2, 0: 6, 1: 9.4, 2: 13, 3: 16}[f]; p = Pen(); p.poly([(16, y - 6), (18.8, y - .4), (13.2, y - .4)], INK); p.oval(16, y + .4, 3.1, INK); p.oval(15, y, .9, LILAC); s.put(p, False)
    if g:
        p = Pen(); r = random.Random(12); c = mix((190, 152, 116), INK, min(1, g + .25)); R = 7 * g
        for i in range(11): a = i * tau / 11 + r.uniform(-.2, .2); L = (R + r.uniform(1.6, 6) * g) * (1 + .03 * sin(f * 2.4 + i)); P = at(16, 16.4, a); p.poly([P(R * .5, -2.4 * g), P(L, -.7), P(L, .7), P(R * .5, 2.4 * g)], c); p.oval(*P(L), .5 + (i % 3) * .6 * g + .3, c)
        p.oval(16, 16.4, R + .4, c); p.oval(13.8, 13, 2 * g, mix(c, LILAC, .3), 1.1 * g); s.put(p, False); d = ImageDraw.Draw(s.im)
        if 7 <= f <= 11:
            for x in (12, 18): d.line((x, 17, x + 2, 17), fill=GLOW); f in (8, 10, 11) and (d.line((x, 16, x + 2, 16), fill=(255, 240, 180)), d.point((x + 1, 17), fill=INK))
        if f in (4, 5, 6): [d.point((round(16 + sin(a) * (f * 2.4)), round(15 + cos(a) * (f * 2))), fill=INK) for a in (.5, 1.7, 2.9, 4.1, 5.3)]
    return finish(s)
def bookmark(f):                                         # two tall gilt-edged pages stand close; a violet ribbon shoots up between them (2-5), stands with its gold tassel swinging, and is drawn down again (11-15)
    s = night("Unique", f, mid=(16, 12)); u = (0, .1, .3, .6, .9, 1.04, 1, 1, 1, 1, 1, .92, .7, .44, .2, .05)[f]; w = sin(tau * s.t * 2); op = 1.6 + 1.8 * min(1, u * 2)
    def leaf(v): p = Pen(); p.poly([(16 + v * op, 11), (16 + v * 12.4, 7), (16 + v * 12.4, 24), (16 + v * op, 28.6)], PAPER if v < 0 else (232, 206, 160)); p.poly([(16 + v * 11.2, 7.4), (16 + v * 12.4, 7), (16 + v * 12.4, 24), (16 + v * 11.2, 24.4)], GILT); s.put(p); d = ImageDraw.Draw(s.im); [d.line((16 + v * 5, 13 + i * 3 + (2 - i % 2), 16 + v * (8 + i % 2), 12 + i * 3 + (2 - i % 2)), fill=(150, 110, 130)) for i in range(4)]
    leaf(-1); leaf(1)
    if u > .02:                                          # the ribbon: folded twice, forked end up, tassel on a cord
        H = 24 * u; top = 28 - H; p = Pen(); pts = [(16 + 2.1 * sin(i * .55 + w * .8 + f * .4) * (i / 14) * u, 28 - H * i / 14) for i in range(15)]; [p.poly([(x0 - 3, y0), (x0 + 3, y0), (x1 + 3, y1), (x1 - 3, y1)], LILAC if i % 4 < 2 else (126, 70, 176)) for i, ((x0, y0), (x1, y1)) in enumerate(zip(pts, pts[1:]))]; [p.line([(x + o, y) for x, y in pts], GILT, .9) for o in (-2.4, 2.4)]; x, y = pts[-1]; s.put(p)
        if u > .5: p = Pen(); a = .7 + .35 * w; X, Y = x + 7 * sin(a) + 1, y + 6 * cos(a) + 1; p.line([(x + 1, y + 1.4), (x + 4, y - .4), (X, Y - 2)], GILT, 1.1); p.ball(X, Y, 1.7, GILT); p.poly([(X - 1.2, Y + 1), (X + 1.2, Y + 1), (X + 2.2 - w * .5, Y + 6), (X - 2 - w * .5, Y + 6)], GLOW); s.put(p)
        d = ImageDraw.Draw(s.im); u > .8 and [d.point((round(pts[7][0]) + o, round(pts[7][1]) + e), fill=PALE) for o, e in ((0, -1), (-1, 0), (1, 0), (0, 1), (0, 0))]
    return finish(s)
def in_brackets(f):                                      # two gold brackets as tall as the picture come in (0-4), clap shut round a foe (5) and shrink him to a small note (6-11), then spring open
    s = page("Unique", f, (236, 206, 226), (150, 104, 160)); u = (0, .1, .3, .62, .9, 1.08, 1, 1.03, 1, 1, 1, 1, .8, .45, .15, .02)[f]; [rune(s, i + j, 4 + i * 5, 5 + j * 18, (176, 130, 176)) for i in range(5) for j in range(2)]; sq = 5 <= f <= 11; k = 1 if not sq else (.88, .8, .76, .76, .76, .76, .76)[f - 5]; L = foe(16, 27.4, (196, 88, 80), arms=((2.4, 2.2) if not sq else (.3, .3)), hurt=.7 if f == 5 else 0); w, h = round(32 * (.92 if not sq else k * .92)), round(32 * .92 * (1 if not sq else min(1, k + .16))); L = L.resize((w, h), 0); s.im.paste(L, (16 - w // 2, 29 - h), L)
    for v in (-1, 1):
        x = 16 + v * (13.4 - 4.6 * u); p = Pen(); p.limb([(x - v * 3.4, 6), (x, 6), (x, 26), (x - v * 3.4, 26)], GILT, 3); p.line([(x - .6, 6), (x - .6, 25)], PALE, 1.1); s.put(p)
    if f in (5, 6): d = ImageDraw.Draw(s.im); [d.line((16 + v * 13, y, 16 + v * (13 - 2 * (f == 5)), y + e), fill=W) for v in (-1, 1) for y, e in ((9, 1), (16, 0), (23, -1))]
    return finish(s)
def dust_jacket(f):                                      # violet covers with gold corners and a star swing shut in front like two doors (0-5), the clasp snaps (6), a blow glances off (9-10), they open again
    s = night("Unique", f, (150, 96, 60), (44, 22, 50)); g = (.18, .34, .56, .78, .95, 1, 1, 1, 1, 1, 1, 1, .9, .66, .42, .24)[f]; p = Pen(); p.rect(7, 6, 25, 26, PAPER, .5); [p.line([(9, y), (23 - (y % 4), y)], (190, 150, 130), 1) for y in range(9, 25, 3)]; s.put(p); o = 1 if f == 9 else 0
    for v in (-1, 1):
        a, b = 16 + v * 11.6, 16 + v * (11.6 - 11.6 * g); e = 3 * (1 - g); T = lambda u, m: (a + (b - a) * u, 5 - e * u + m * (22 + 2 * e * u) + o); p = Pen(); p.poly([T(0, 0), T(1, 0), T(1, 1), T(0, 1)], PURP if v < 0 else dim(PURP, .14)); p.poly([T(0, 0), T(1, 0), T(1, .06), T(0, .06)], LILAC); p.poly([T(0, 0), T(.42, 0), T(0, .24)], GILT); p.poly([T(0, 1), T(.42, 1), T(0, .76)], GILT); p.line([T(.62, .16), T(.62, .84)], GILT, .9); g > .5 and (p.line([T(.2, .3), T(.2, .7)], GILT, .8)); s.put(p)
    if 5 <= f <= 11: k = (1.3, 1, 1, 1, 1.1, 1, 1)[f - 5]; p = Pen(); p.poly([(16 + sin(i * pi / 5) * 7 * k * (1 if i % 2 == 0 else .48), 16 + o - cos(i * pi / 5) * 7 * k * (1 if i % 2 == 0 else .48)) for i in range(10)], GILT); p.oval(16, 16 + o, 2.2, LILAC); p.oval(15.4, 15.4 + o, .8, W); s.put(p)
    if f in (9, 10): p = Pen(); burst(p, 23, 9, (6.4, 4.4)[f - 9], W, 8, .3); s.put(p); d = ImageDraw.Draw(s.im); [d.line(q, fill=PALE) for q in ((25, 5, 28, 3), (26, 12, 28, 13), (19, 5, 17, 3))]
    return finish(s)
def pop_up_chapter(f):                                   # an open book; out of the fold stands up a paper castle, layer behind layer (2-6), a dragon-red flag on it, little windows light up (7-10), it folds flat
    s = night("Unique", f, (84, 74, 156), (26, 18, 56), (16, 12)); H = lambda o: max(0, min(1, (f - 1 - o) / 3)) if f < 11 else max(0, 1 - (f - 11 + o * .3) / 3.4); k = 1 + .06 * (f == 6); book(s, 22, 5.4, PURP, .8 if 1 < f < 14 else .3); B = 24
    def wall(x0, x1, h, c, o, roof=0):
        g = H(o) * k
        if g < .06: return
        p = Pen(); y = B - h * g; p.poly([(x0, B), (x1, B), (x1, y), (x0, y)], c); p.poly([(x1 - 1.4, B), (x1, B), (x1, y), (x1 - 1.4, y)], dim(c, .25)); w = (x1 - x0) / 5
        if roof: p.poly([(x0 - 1.2, y), (x1 + 1.2, y), ((x0 + x1) / 2, y - roof * g)], LILAC); p.poly([((x0 + x1) / 2, y), (x1 + 1.2, y), ((x0 + x1) / 2, y - roof * g)], PURP)
        else: [p.rect(x0 + i * w, y - 2 * g, x0 + (i + 1) * w, y + .4, c) for i in (0, 2, 4)]
        s.put(p)
    wall(12.4, 19.6, 14, (250, 226, 176), 2); wall(5.6, 11, 9.6, PAPER, 1, 5.4); wall(21, 26.4, 9.6, PAPER, 1, 5.4); wall(9, 23, 6.4, W, 0); g = H(2) * k
    if g > .3: p = Pen(); y = B - 14 * g - 1; w = sin(f * 1.6); p.line([(16, y), (16, y - 5.4 * g)], GILT, 1); p.poly([(16, y - 5.4 * g), (21.6, y - 4.4 * g + w * .7), (16, y - 2 * g)], (222, 78, 74)); s.put(p)
    if H(0) > .8: d = ImageDraw.Draw(s.im); d.rectangle((14, 20, 17, 23), fill=PURP); d.point((14, 20), fill=W); d.point((17, 20), fill=W); L = GLOW if 6 <= f <= 11 else INK; [d.rectangle((x, 17, x, 18), fill=L) for x in (8, 23)]; H(2) > .8 and d.rectangle((15, 12, 16, 14), fill=L); 6 <= f <= 11 and [d.point(v, fill=PALE) for v in ((6 + f % 3, 7), (25, 8 + f % 2), (10, 5 + f % 2))]
    return finish(s)
WORD = [[(16, 6), (16, 26)], [(16, 9), (9, 13), (16, 17)], [(16, 9), (23, 13), (16, 17)], [(10, 22), (22, 22)]]
def unwritten_page(f):                                   # an empty page hangs in the dark; the quill writes one great sign on it (0-7), the sign blazes up (8-9) and the page burns away from its edges (10-14), a new page comes
    s = night("Unique", f, mid=(16, 16)); b = max(0, (f - 9.4) / 4.4) if f < 15 else 0; L = Image.new("RGBA", (32, 32)); d = ImageDraw.Draw(L); y0 = 0 if f < 15 else -6
    if b < 1:
        q = L.load(); r = random.Random(7); N = [[r.random() for _ in range(9)] for _ in range(9)]
        for y in range(3, 29):
            for x in range(6, 26):
                e = min(x - 5, 26 - x, y - 2, 29 - y) / 10 + .25 * N[y // 4][x // 4] + (.1 if (x * 7 + y * 3) % 5 == 0 else 0); v = e - b * 1.36
                if b and v < 0: continue
                c = mix(PAPER, (214, 178, 124), max(0, hypot(x - 15.5, y - 15) - 7) / 9); q[x, y] = (c if not b or v > .22 else (112, 48, 40) if v > .14 else (246, 124, 46) if v > .06 else (255, 226, 120)) + (255,)
        a = L.getchannel("A"); o = Image.new("RGBA", (32, 32), (24, 12, 34, 255)); [s.im.paste(o, v, a) for v in ((1, 0), (-1, 0), (0, 1), (0, -1))]; s.im.paste(L, (0, 0), a)
    seg = [(w[i], w[i + 1]) for w in WORD for i in range(len(w) - 1)]; tot = sum(hypot(B[0] - A[0], B[1] - A[1]) for A, B in seg); left = tot * min(1, (f + .6) / 7.4) if f < 15 else 0; tip = (16, 6); p = Pen(); hot = f in (8, 9, 10); c = INK if f < 7 else (150, 60, 190) if f < 11 else GLOW if f < 12 else (246, 124, 46)
    for A, B in seg:
        n = hypot(B[0] - A[0], B[1] - A[1]); u = min(1, left / n)
        if u <= 0: break
        tip = (A[0] + (B[0] - A[0]) * u, A[1] + (B[1] - A[1]) * u); p.line([A, tip], c, 2.8 if f != 9 else 3.6); hot and p.line([A, tip], W, 1.2); left -= n
    if f < 14: s.put(p, f >= 8)
    if hot: s.e.ellipse((5, 5, 26, 27), fill=(20, 6, 40)); [s.e.line((16 + sin(a) * 10, 16 + cos(a) * 10, 16 + sin(a) * 15, 16 + cos(a) * 15), fill=(150, 110, 40)) for a in [i * tau / 10 + f * .1 for i in range(10)]] if f == 9 else None
    if f < 8: quill(s, tip[0], tip[1], pi - .7, 15, 5.4) if f < 7 else quill(s, 24, 10, pi - .7, 15, 5.4)
    if f >= 10 and f < 15: r = random.Random(2); [s.e.point((int(5 + 22 * r.random()), int(26 - ((f - 9) * 5 + 20 * r.random()) % 22)), fill=(255, 160, 60)) for _ in range(12)]
    return finish(s)


ICONS = [("runebound_underline", "Underline", "Extra", "Attack. One fat stroke of gold under a line of runes; it bites the ones it underlines.", underline),
         ("runebound_reading_glass", "Reading Glass", "Extra", "Passive. The eyeglass makes the tangle clear: more magic, better sight.", reading_glass),
         ("runebound_book_that_reads_back", "The Book That Reads Back", "Unique", "Their pages turn by themselves and light the smile. Wakes five passives and holds six attacks.", reads_back),
         ("runebound_ink_blot", "Ink Blot", "Unique", "Attack. A drop falls, the blot reaches out with long fingers and blinks.", ink_blot),
         ("runebound_bookmark", "Bookmark", "Unique", "Attack. A violet ribbon shoots up between two pages.", bookmark),
         ("runebound_in_brackets", "In Brackets", "Unique", "Attack. Two gold brackets clap shut round a foe and make him small.", in_brackets),
         ("runebound_dust_jacket", "Dust Jacket", "Unique", "Attack. Book covers close in front like doors and turn a blow away.", dust_jacket),
         ("runebound_pop_up_chapter", "Pop-Up Chapter", "Unique", "Attack. A paper castle stands up out of the open book.", pop_up_chapter),
         ("runebound_unwritten_page", "The Unwritten Page", "Unique", "Attack, the big one. One great sign is written, blazes up and burns the page.", unwritten_page)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Runebound Scholar icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
