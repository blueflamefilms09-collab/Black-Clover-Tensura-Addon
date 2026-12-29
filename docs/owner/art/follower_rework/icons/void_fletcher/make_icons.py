"""Void Fletcher icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
VIOLET, LIT, HOT, VOID, NIGHT, PINK, CYAN = (155, 92, 255), (196, 140, 255), (246, 234, 255), (24, 10, 48), (52, 74, 170), (238, 78, 222), (74, 214, 230)
# her new look: violet hood with a gold edge and gem, silver hair over her right eye, the left eye violet
HER = Look(skin=(238, 208, 196), hair=(204, 202, 228), eye=(168, 60, 255), top=(98, 62, 178), leg=(48, 38, 84), trim=(240, 186, 82))
FACE = ["..lCCC..", ".lCCCCc.", "lTTTTTCc", "tTLEHTTc", "tLHHSSTc", "tLHSBWTc", "tLHSBWTc", "tLHSSsTc", ".tHSMsT."]
def face(im, x, y, glow=False):                          # her head, 8 x 9, top left corner at (x, y)
    e = VIOLET if glow else HER.eye; T = HER.trim
    px(im, FACE, x, y, {"l": lit(HER.top), "C": HER.top, "c": dim(HER.top), "T": T, "t": dim(T, .3), "E": LIT, "L": lit(HER.hair, .6), "H": HER.hair, "S": HER.skin, "s": dim(HER.skin, .25), "B": e, "W": LIT if glow else W, "M": (190, 110, 120)})
STAR5, FULL5, STAR3 = ["..L..", "..L..", "LLWCD", "..C..", "..D.."], ["..L..", ".LWC.", "LWWCD", ".CCD.", "..D.."], [".L.", "LWD", ".D."]
def spark(im, x, y, c, m=STAR5, edge=True): px(im, m, x - len(m) // 2, y - len(m) // 2, {"L": lit(c, .55), "W": W, "C": c, "D": dim(c, .25)}, edge)   # four-point star, 5 or 3 pixels across
def accent(im, c):                                       # the colour of the old rim, kept in the corners
    for a, b in ((1, 2), (1, 3), (2, 1), (3, 1), (1, 4), (4, 1)): [im.putpixel((31 - a if i else a, 31 - b if j else b), c) for i in (0, 1) for j in (0, 1)]
    return im


def dark_star(p, x, y, r, a=0):                          # her arrow head: the old gold star with its pink heart, now burning round a black hole
    p.star(x, y, r * .7, VIOLET, a + pi / 4, n=4, inner=.55); p.star(x, y, r, GOLD, a, n=4, inner=.38)
    p.oval(x, y, r * .43, PINK); p.oval(x - r * .06, y - r * .08, r * .34, (255, 176, 246)); p.oval(x, y, r * .27, VOID)
def axis(x, y, a): d = (sin(a), cos(a)); return lambda v, w=0: (x + d[0] * v + d[1] * w, y + d[1] * v - d[0] * w)
def thread(s, tips, nock, c, hot=None):                  # bow string: exact pixels, one unbroken V from tip to nock to tip
    d = ImageDraw.Draw(s.im); I = lambda v: (int(v[0]), int(v[1])); d.line([I(tips[0]), I(nock), I(tips[1])], fill=c + (255,))
    if hot: d.line([I(mix2(tips[0], nock)), I(nock), I(mix2(tips[1], nock))], fill=hot + (255,))
def mix2(a, b): return (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
def bow(s, x, y, a, pull, half=6, w=1.5):                # one gold arc from tip to tip; (x, y) = grip, a = where it aims, pull = pixels; returns (tips, nock)
    at = axis(x, y, a); back = 3 + .12 * pull; q = [at(-back * abs(i / 8 - 1) ** 1.9, (i / 8 - 1) * (half - .1 * pull)) for i in range(17)]; nock = at(-back - pull)
    p = Pen(); p.line(q, dim(GOLD, .3), w + .5); p.line(q, GOLD, w); p.line(q[9:15] if q[0][1] > q[-1][1] else q[2:8], lit(GOLD, .6), w * .6); s.put(p); return (q[0], q[-1]), nock
def arrow(p, x, y, a, ln, r, w=1.4, vane=2.0):           # nock at (x, y); violet shaft, pink feathers, star head; returns the head
    at = axis(x, y, a); p.line([at(0), at(ln)], VIOLET, w); p.line([at(0, -w * .2), at(ln, -w * .2)], LIT, w * .5)
    for m, c in ((-1, lit(PINK, .35)), (1, dim(PINK, .3))): p.poly([at(-vane * .7, vane * m), at(vane * .9, vane * m), at(vane * 2), at(vane * .4)], c)
    h = at(ln); dark_star(p, *h, r); return h


def dark_star_arrow(f):                                  # still: her bow at full draw, the arrow on it, the black lance it leaves behind
    s = Scene("Extra", VIOLET, 5, sky=NIGHT); a = 2.356; hx, hy = 20.6, 11; at = axis(7, 24.6, a); L = hypot(hx - 7, hy - 24.6)
    FOE_ = (72, 104, 138); p = Pen(); p.rect(19, 4, 28, 12, FOE_); p.rect(20, 12.6, 27, 20.6, dim(FOE_, .3)); s.put(p); p = Pen(); p.rect(20, 21, 23, 29, dim(FOE_, .5)); p.rect(24, 21, 27, 29, dim(FOE_, .5)); s.put(p)
    px(s.im, ["R.R"], 24, 7, {"R": (255, 96, 120)}, False)       # the foe it goes through
    p = Pen(); p.poly([at(9, -2.6), at(L, -3.6), at(L, 3.6), at(9, 2.6)], LIT); p.poly([at(9, -1.7), at(L, -2.6), at(L, 2.6), at(9, 1.7)], (52, 20, 104)); s.put(p)
    g = axis(15, 16.6, a); q = [g(-5.2 * abs(i / 8 - 1) ** 1.8, (i - 8) * 1.18) for i in range(17)]
    p = Pen(); p.line(q, dim(GOLD, .32), 2.5); p.line([(x - .25, y - .3) for x, y in q], GOLD, 1.7); p.line([(x - .4, y - .5) for x, y in q[2:7]], lit(GOLD, .6), .9); s.put(p)
    p = Pen(); p.line([at(0), at(L)], VIOLET, 1.9); p.line([at(0, -.4), at(L, -.4)], LIT, 1); s.put(p, False); p = Pen(); arrow(p, *at(0), a, 1, 0, 1.7, 2.4); dark_star(p, hx, hy, 6.8); s.put(p); thread(s, (q[0], q[-1]), at(-.6), (255, 206, 248)); return accent(s.done(), GOLD)


def far_seeing_eye(f):                                   # still: close-up of her one open eye; the gold pupil is a foe, seen through the dark
    s = Scene("Extra", VIOLET, 5, sky=NIGHT); d = Pen(); skin = HER.skin; x, y = 16.5, 17.5
    d.rect(3, 3, 29, 29, dim(skin, .22)); d.oval(18, 27, 12, skin, 6); s.put(d, False)
    p = Pen(); p.poly([(3, 3), (29, 3), (29, 9), (22, 5.6), (15, 4.6), (3, 9)], HER.top); p.poly([(27.6, 6), (29, 6), (29, 29), (26.6, 29)], dim(HER.top)); p.line([(27.4, 28), (27.8, 10)], HER.trim, 1.2); s.put(p)
    p = Pen(); shape = [(4.4, y + .8), (8.4, y - 4.4), (13, y - 7), (18.6, y - 7), (23.6, y - 4.2), (27.4, y + .4), (23, y + 4.8), (18.4, y + 7), (13, y + 6.8), (8.4, y + 4.4)]
    p.poly(shape, VIOLET); p.poly([(8.4, y + 4.4), (13, y + 6.8), (18.4, y + 7), (23, y + 4.8), (27.4, y + .4), (22, y + 2.8), (16, y + 4.8), (10, y + 3)], dim(VIOLET, .35)); p.poly([(4.8, y + .4), (8.6, y - 3.8), (13, y - 6.2), (12, y - 3), (8, y)], lit(VIOLET, .5)); s.put(p)
    p = Pen(); p.oval(x, y, 6.3, dim(PINK, .4), 6.2); p.oval(x - .3, y - .3, 5.6, PINK, 5.6); p.oval(x - .6, y - .8, 4.7, lit(PINK, .4)); p.oval(x, y + .4, 4.3, VOID, 5.7); s.put(p, False)
    px(s.im, ["..yyy..", ".yGGGy.", ".yKGKy.", "..GGG..", "yGGGGGy", "yGGGGGy", "yGGGGGy", "..GGG..", ".yG.Gy.", ".yG.Gy."], 13, 13, {"G": (246, 170, 36), "y": (255, 242, 190), "K": (70, 20, 60)}, False)      # a standing foe, edged with light
    p = Pen(); p.poly([(3, y + 1), (8.2, y - 5.6), (13, y - 8.6), (19, y - 8.6), (24.2, y - 5.6), (28.4, y), (23.6, y - 3.9), (18.6, y - 6.5), (13, y - 6.5), (8.6, y - 4)], (62, 30, 110)); s.put(p, False)
    px(s.im, ["G.....G.....G", ".G....G....G.", ".G....G....G."], 10, 5, {"G": GOLD})      # three fine lashes, evenly spread
    p = Pen()
    for x0, x1, w, c in ((2, 4, 4.6, dim(HER.hair, .25)), (4.6, 6, 2.6, HER.hair), (3, 4, 1.6, lit(HER.hair, .7))): p.poly([(x0, 7), (x0 + w, 6), (x1 + w * .1, 28), (x0 + .4, 21)], c)
    s.put(p); px(s.im, ["W.", "WW"], 21, 13, {"W": W}, False); return accent(s.done(), GOLD)


SLOT = ((20, 6), (25, 7), (25, 13))                      # the three star-arrows in the quiver; the middle one gets shot
def starlit_quiver(f):                                   # she takes a star out of the quiver, draws, looses; it bursts away from her; a new star rises
    s = Scene("Unique", VIOLET, f, "stars", sky=NIGHT); g = sin(tau * s.t)
    pull = (0, 0, 0, 1, 2.6, 4.4, 6, 6.4)[f] if f < 8 else 0; aim = -(pi / 2 + (.06 if 4 <= f < 9 else 0)); kick = {8: 1, 9: 1}.get(f, 0)
    lean = 2 <= f < 9; grip = (9.6 + kick + 1.1 * (3 <= f < 9), 20 + (0 if f < 9 or f > 12 else 1)); hx = 14 + lean + (f == 9); fresh = ease(span(f, 11, 15)) if f > 10 else 0 if f > 1 else 1
    p = Pen(); p.poly([(19, 18), (22, 19), (24, 28.6), (12 - g * .5, 28.6), (15, 19)], dim(HER.top, .3)); s.put(p)     # cloak behind her
    for i, (x, y) in enumerate(SLOT):
        u = fresh if i == 1 else 1
        if u > .4: y = y + (18 - y) * (1 - u) + (.6 * sin(tau * (s.t * 2 - i / 3)) if u == 1 else 0); p = Pen(); p.line([((22.8, 24, 25.5)[i], 20), (x + (1.6 if i == 0 else .5), y + .5)], VIOLET, 1.1); s.put(p); spark(s.im, x, round(y), (GOLD, PINK, GOLD)[i])
    p = Pen(); p.poly([(21, 20), (28, 20), (27.4, 29), (22, 29)], (46, 26, 84)); p.poly([(21, 20), (23, 20), (23.6, 29), (22, 29)], (92, 58, 158)); p.line([(21.6, 19.8), (27.4, 19.8)], GOLD, 1.7); p.line([(22, 24.5), (27.4, 24.5)], GOLD, 1); s.put(p)
    b = hx + 4; p = Pen(); p.rect(b - 3, 26, b + 3, 29, HER.leg); p.rect(b - 3, 19, b + 3, 26, HER.top); p.rect(b + 1, 19, b + 3, 26, dim(HER.top)); p.rect(b - 3, 25, b + 3, 26, HER.trim); s.put(p)
    p = Pen(); p.limb([(b - 2, 21), grip], HER.top, 2.3); s.put(p); face(s.im, hx, 10, 4 <= f < 10)
    tips, nock = bow(s, *grip, aim, pull); hold = 3 <= f < 8
    q = nock if hold else {1: (24, 16), 2: (17, 21), 8: (19, 20)}.get(f, (20, 23))      # her left hand: to the quiver, over to the string, back to the cheek
    if f == 1: p = Pen(); p.line([(24, 16), (25, 9)], LIT, 1.2); s.put(p); spark(s.im, 25, 6, PINK)
    if f == 2: p = Pen(); arrow(p, 18.4, 22, aim - .3, 11, 3.6, 1.3, 1.3); s.put(p)
    p = Pen(); p.limb([(b + 2, 21), ((b + 2 + q[0]) / 2 + 1.2, max(21, q[1]) + 1.4), q], dim(HER.top, .15), 2.2); s.put(p)
    if hold: p = Pen(); arrow(p, *nock, aim, hypot(nock[0] - grip[0], nock[1] - grip[1]) + 4.3, 3.7 + .4 * (f == 7), 1.2, .5); s.put(p)
    thread(s, tips, nock, PINK, HOT if pull > 2 else None); p = Pen(); p.oval(*q, 1.2, HER.skin); p.oval(*grip, 1.2, HER.skin); s.put(p)
    if f == 8: p = Pen(); p.line([(9.4, 14.6), (7.2, 11.4)], LIT, 1.4); dark_star(p, 6.8, 9.8, 4); s.put(p)
    elif f in (9, 10): p = Pen(); burst(p, 7.4, 9.4, (5.8, 4.8)[f - 9], PINK, a=.4 * (f - 9)); s.put(p); f == 10 and [spark(s.im, u, v, c, STAR3) for u, v, c in ((12, 6, GOLD), (5, 15, LIT))]
    elif f == 11: spark(s.im, 7, 9, PINK)
    elif f == 12: spark(s.im, 7, 9, LIT, STAR3)
    return accent(s.done(), CYAN)


NODE = ((5.5, 15), (5.5, 10), (9.5, 6.5), (15.5, 8.5), (21.5, 6.5), (25.5, 10), (25.5, 15))
def heart(s, r, dark):                                   # the big gold star with the pink heart; it goes black as she draws
    p = Pen(); p.star(16, 9, r, GOLD, 0, n=4, inner=.5); p.oval(16, 9, r * .4, PINK); dark > .4 and p.oval(16, 9, r * .3 * dark, VOID); s.put(p)
def eternal_constellation(f):                            # seven linked stars are a bow over her; she draws it, looses; a black star opens and rains; the stars link again
    s = Scene("Ultimate", VIOLET, f, sky=NIGHT); pull = (0, .1, .3, .5, .7, .88, 1)[f] if f < 7 else 0; cx = 15.5
    P = [(x + (cx - x) * (.2 * pull if i in (0, 6) else 0), y + (.7 * pull if i in (0, 6) else 0)) for i, (x, y) in enumerate(NODE)]
    on = [f < 8 or f >= 16 - abs(i - 3) for i in range(7)]; low = round(pull); nock = (cx, 14.8 + 4.6 * pull)
    hole = {8: 5.6, 9: 7.2, 10: 7.6, 11: 7.6, 12: 6.8, 13: 5.6}.get(f, 0)
    if f == 7: s.e.rectangle((4, 4, 27, 27), fill=(56, 26, 84)); s.bake()
    for x in range(5, 28, 3): s.im.putpixel((x, 27), (HOT if (x // 3 + f) % 4 else GOLD) + (255,))                  # the old row of white dots: stars along the ground
    nodes = lambda edge: [spark(s.im, round(x), round(y), VIOLET if i % 2 else GOLD, FULL5, edge) for i, (x, y) in enumerate(P) if on[i] and i != 3]
    nodes(True)
    for edge in (True, False):                           # links 2 px wide; the second pass goes over the stars' outlines
        p = Pen()
        for i in range(6):
            if (on[i] and on[i + 1]) or (f == 15 and i in (2, 3)): u, v = P[i], P[i + 1]; p.line([(u[0] + .5 + (v[0] - u[0]) * k, u[1] + .5 + (v[1] - u[1]) * k) for k in (.3, .7)], PINK, 1.6)
        s.put(p, edge)
    nodes(False)
    if on[0] and (f < 7 or f > 14): p = Pen(); p.line([P[0], nock, P[6]], HOT, 1.1); s.put(p)
    up = 1 if f < 7 else (.9, .45, 0, 0, 0, 0, .3, .65, .9)[f - 7]; y0 = 17 + low
    p = Pen(); p.poly([(11, 26 + low * .5), (20, 26 + low * .5), (22, 29), (9, 29)], HER.top); p.line([(12, 26.4 + low * .5), (19, 26.4 + low * .5)], HER.trim, 1); s.put(p)
    if f < 7: p = Pen(); p.line([(cx + .5, nock[1]), (cx + .5, 9)], LIT, 1.6); s.put(p); heart(s, 5 + .7 * pull, pull)
    elif f >= 14: heart(s, 4.2 + .6 * (f - 14), 0)
    elif f == 7: p = Pen(); beam(p, cx + .5, 16, cx + .5, 9, 4, PINK, 0); burst(p, cx + .5, 9.5, 8, PINK); s.put(p)
    face(s.im, 12, y0, 3 <= f < 12); hy = nock[1] + .6 if f < 7 else 26 - 10.6 * up
    for m in (-1, 1):                                    # both arms, joined at the shoulder, up to the nock or down at her sides
        q = (cx + .5 + m * (1.2 + 5 * (1 - up) ** .4), hy); p = Pen(); p.limb([(cx + m * 5, 27), (cx + .5 + m * 7, 22 + 1.6 * (1 - up) + low), q], HER.top if m < 0 else dim(HER.top, .2), 2); s.put(p); p = Pen(); p.oval(*q, 1.2, HER.skin); s.put(p)
    if hole and f > 7: p = Pen(); x, y = cx + .5, 11.5 - (f == 13); p.star(x, y, hole, GOLD, 0, n=4, inner=.56); p.oval(x, y, hole * .55, PINK); p.oval(x, y, hole * .42, VOID); s.put(p)
    for m, st in ((-1, 9), (1, 10), (-1, 11)):           # three dark meteors, one after another, and one hit each
        u = f - st; X = cx + m * (8 + u) + .5
        if u in (0, 1): Y = 15.5 + 5 * u; p = Pen(); p.poly([(X - 1.9, Y - .6), (X - m * 2.6, Y - 8), (X + 1.9, Y - .6)], PINK); p.poly([(X - .9, Y - 1), (X - m * 1.6, Y - 5), (X + .9, Y - 1)], lit(PINK, .7)); p.oval(X, Y, 2.5, LIT); p.oval(X, Y, 1.5, VOID); s.put(p)
        elif u == 2: p = Pen(); burst(p, X - m, 24, 5, PINK); s.put(p)
    return s.done()


ICONS = [("dark_star_arrow", "Dark Star Arrow", "Extra", "She looses an arrow made of a dark star. It pierces everything in a long line and leaves it withering.", dark_star_arrow),
         ("far_seeing_eye", "Far-Seeing Eye", "Extra", "Her one open eye finds foes within sixteen blocks, even through walls; they glow.", far_seeing_eye),
         ("starlit_quiver", "Starlit Quiver", "Unique", "Her quiver is full of stars: she takes one, draws and shoots. Wakes five passives and holds six bow attacks.", starlit_quiver),
         ("eternal_constellation", "Eternal Constellation", "Ultimate", "Seven stars become a bow over her. The shot opens a black star that rains meteors. Two passives and three huge attacks.", eternal_constellation)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Void Fletcher icons (scripted pixel art, preview only)", steps=(0, 6, 9, 11))
