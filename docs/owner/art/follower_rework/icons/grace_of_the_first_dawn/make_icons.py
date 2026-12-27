"""Grace of the First Dawn skill icons (preview only, scripted pixel art). usage: python make_icons.py [frames.png]
Shared kit for pen, frames and sheet; the Grace, the crystal crown, the wings, the lotus and the small sun are drawn here."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *

RIM, DUSK, NIGHT = (255, 160, 136), (44, 112, 176), (86, 60, 190)
HAIR, SKIN, GREEN, AQUA, LILAC = (232, 108, 126), (252, 214, 186), (112, 150, 24), (92, 196, 234), (196, 150, 232)
DOWN, PETAL, TIP, SUN = (238, 236, 246), (255, 226, 226), (246, 122, 146), (255, 196, 56)
C = {"H": HAIR, "L": lit(HAIR, .4), "D": dim(HAIR, .36), "S": SKIN, "s": dim(SKIN, .2), "K": (70, 22, 48), "W": W, "E": GREEN, "e": (206, 216, 70), "p": (250, 160, 150), "M": (200, 72, 92),
     "G": GOLD, "g": dim(GOLD, .3), "b": AQUA, "l": (186, 238, 255), "v": LILAC}
FACE = ["..LLHHHHHH..", ".LLHHHHHHHD.", "LLHHHGGHHHHD", "LHHHSlbSHHHD", "LHHSSbbSSHHD", "LHSKKSSKKSHD", "HDSWESSEWSHD", "HDSWeSSeWSHD", "HDpSSSSSSpHD", "HD.SSMMSS.HD", "H...SSSS...D"]
CROWN = ["......lb......", "..l...Wv...l..", "..Wb..Wv..Wb..", "l..vgGGGGg.v.b", "Wb.gG....Gg.Wv", ".vgG......Ggv."]


SPLASH = ["W.....................l", ".......................", ".W...................A.", ".lA.................AB.", ".lAA..W.........A..AAB.", "..lAA.lA.......AB.AAB..", "..lAAAlAAAAAAAAABAAAB..", "...lAAAAWWWWWWWAAAAB...", "....BBAAAAAAAAAAABB...."]      # the low crown of splashed light


# ---------------------------------------------------------------- her parts
def crystal(p, x, y, a, ln, w):                            # one crown petal of cut glass: lilac side, white middle, aqua side, as on the model
    d, n = (sin(a), cos(a)), (-cos(a), sin(a)); at = lambda v, o: (x + d[0] * v * ln + n[0] * o * w, y + d[1] * v * ln + n[1] * o * w)
    p.poly([at(0, -.35), at(.6, -.5), at(1, 0), at(.6, .5), at(0, .35)], W); p.poly([at(0, -.35), at(.6, -.5), at(1, 0), at(.6, -.16), at(0, -.1)], LILAC); p.poly([at(0, .35), at(.6, .5), at(1, 0), at(.6, .16), at(0, .1)], AQUA)
def petal(p, x, y, a, ln, w, c=PETAL, tip=TIP, bend=0.0, at0=.62):  # foot at (x, y), points along a; light left half, dark right half, coloured tip
    d, n = (sin(a), cos(a)), (cos(a), -sin(a)); q = ((0, .3), (.2, .74), (.45, 1), (.68, .92), (.86, .55), (1, 0))
    if n[0] > 0: n = (-n[0], -n[1])
    at = lambda v, o: (x + d[0] * v * ln + n[0] * (o * w / 2 + bend * v * v), y + d[1] * v * ln + n[1] * (o * w / 2 + bend * v * v))
    p.poly([at(v, o) for v, o in q] + [at(v, -o) for v, o in q[::-1]], c); p.poly([at(v, 0) for v, o in q] + [at(v, -o) for v, o in q[::-1]], dim(c, .2))
    p.poly([at(at0 + .08, .95), at(.86, .55), at(1, 0), at(at0, 0)], tip); p.poly([at(at0 + .08, -.95), at(.86, -.55), at(1, 0), at(at0, 0)], dim(tip, .22))
def wing(s, x, y, q, up, k=1.0):                           # q = side, up 0..1 = low .. raised; six flight feathers with a shadow line between them, a short row of down on top
    p = Pen()
    for i in (5, 4, 3, 2, 1, 0):
        a = 2.02 + .62 * up - i * .33; ln = (13, 13.6, 13, 11.4, 9.4, 7.4)[i] * k; X, Y = x + q * sin(a) * ln, y + cos(a) * ln; c = (DOWN, (250, 206, 218))[i % 2]; p.line([(x, y), (X, Y)], (112, 104, 150), 4.2 * k); p.line([(x, y - .5), (X, Y - .4)], c, 2.7 * k)
    for i in range(4): a = 2.1 + .6 * up - i * .42; p.line([(x, y), (x + q * sin(a) * 5.4 * k, y + cos(a) * 5.4 * k)], W, 2.6 * k)
    s.put(p)
def small_face(im, x, y, rows=FACE, shut=False, glow=None, crown=True, dy=0):
    q = [r if not shut or i not in (5, 6, 7) else "".join("S" if c in "KWEe" and i < 7 else "K" if c in "WEe" else c for c in r) for i, r in enumerate(rows)]
    if crown: px(im, CROWN, x - 7, y - 4 + dy, C)
    px(im, q, x - 6, y, {**C, **({"E": glow, "e": W} if glow else {})})
def small_sun(p, x, y, r, a=0.0):                          # the faceted ember of the lotus: an eight-sided ball, every side its own gold
    q = [(x + r * sin(a + i * tau / 8), y - r * cos(a + i * tau / 8)) for i in range(9)]
    for i in range(8): m = a + (i + .5) * tau / 8; k = cos(m) * .7 - sin(m) * .6; p.poly([(x, y), q[i], q[i + 1]], lit(SUN, .55) if k > .5 else lit(SUN, .2) if k > -.1 else mix(SUN, (246, 120, 40), .45) if k > -.6 else mix(SUN, (226, 84, 50), .7))
    p.oval(x - r * .14, y - r * .14, r * .5, (255, 240, 170)); p.oval(x - r * .24, y - r * .26, r * .24, W)
def rays(s, x, y, r0, r1, n, a, c):                        # short solid rays round the sun
    for i in range(n): b = a + tau * i / n; R = r1 if i % 2 == 0 else (r0 + r1) / 2; p = Pen(); u, v = sin(b), -cos(b); p.poly([(x + u * r0 - v * 1.2, y + v * r0 + u * 1.2), (x + u * R, y + v * R), (x + u * r0 + v * 1.2, y + v * r0 - u * 1.2)], c); s.im.alpha_composite(shrink(p.im, False))
def plus(s, x, y, c=(255, 240, 170)): px(s.im, [".c.", "cWc", ".c."], x - 1, y - 1, {"c": c, "W": W})
def band(s, y0, y1, c): ImageDraw.Draw(s.im).rectangle((3, y0, 28, y1), fill=c)


# ---------------------------------------------------------------- Extra
def dewdrop_mending(f):
    """Still. One fat faceted drop, the little sun inside it, stands over a low crown of splashed light."""
    s = Scene("Extra", RIM, 0, "rays", sky=DUSK)
    px(s.im, SPLASH, 5, 19, {"W": W, "l": (186, 238, 255), "A": AQUA, "B": dim(AQUA, .35)})
    q = [(16, 2.6), (19.4, 8), (22.4, 12.4), (22.8, 16), (20.6, 19.6), (16, 21.2), (11.4, 19.6), (9.2, 16), (9.6, 12.4), (12.6, 8)]; p = Pen(); m = (15.4, 14.4); cs = [AQUA, dim(AQUA, .12), dim(AQUA, .3), dim(AQUA, .42), dim(AQUA, .3), dim(AQUA, .1), lit(AQUA, .1), lit(AQUA, .4), lit(AQUA, .7), lit(AQUA, .9)]
    for i in range(10): p.poly([m, q[i], q[(i + 1) % 10]], cs[i])
    s.put(p); p = Pen(); small_sun(p, 16, 14.6, 3.9, .2); s.im.alpha_composite(shrink(p.im, False)); [s.im.putpixel(v, W + (255,)) for v in ((12, 10), (12, 11), (11, 12), (13, 9))]
    plus(s, 6, 8); plus(s, 26, 8); return s.done()


def sepal_shelter(f):
    """Still. They look out of a bud of gold sepals: one behind, two folding in from the sides, three low in front."""
    s = Scene("Extra", RIM, 0, "rays", sky=DUSK); d = mix(GOLD, (150, 70, 40), .55)
    p = Pen(); sepal(p, 16, 27, 16, 12, 16, 2.6, 15, d); s.put(p)
    s.im.alpha_composite(bust(16, 12, 0, False, 0))
    for q in (-1, 1): p = Pen(); sepal(p, 16 + q * 4, 31, 16 + q * 18, 22, 16 + q * 7.4, 3, 8); s.put(p)
    for q in (-1, 1): p = Pen(); sepal(p, 16 + q, 31, 16 + q * 7, 30, 16 + q * 8.6, 20.6, 6); s.put(p)
    p = Pen(); sepal(p, 16, 33, 16, 28, 16, 22.4, 7.4); s.put(p); return s.done()
def sepal(p, x0, y0, x1, y1, x2, y2, w, c=GOLD):           # foot, belly, tip: a thick gold leaf with a lit edge, a dark side and a ridge
    a, b, m = [], [], []
    for i in range(17):
        u = i / 16; X = (1 - u) ** 2 * x0 + 2 * u * (1 - u) * x1 + u * u * x2; Y = (1 - u) ** 2 * y0 + 2 * u * (1 - u) * y1 + u * u * y2; dx, dy = 2 * (1 - u) * (x1 - x0) + 2 * u * (x2 - x1), 2 * (1 - u) * (y1 - y0) + 2 * u * (y2 - y1); L = hypot(dx, dy) or 1; h = w / 2 * sin(pi * (.2 + .8 * u)) ** .75
        a.append((X + dy / L * h, Y - dx / L * h)); b.append((X - dy / L * h, Y + dx / L * h)); m.append((X, Y))
    p.poly(a + b[::-1], c); p.poly(m + b[::-1], mix(c, (170, 76, 30), .42)); p.poly(a + [(X + (u - X) * .5, Y + (v - Y) * .5) for (X, Y), (u, v) in zip(a, m)][::-1], lit(c, .6)); p.line(m[2:-2], mix(c, (150, 60, 30), .6), .7)


LITTLE = [".LLHHHH..", "LLHHHHGH.", "LHHHHSbSH", "HHHDKKSKK", "HHDSWESWE", "HHDSWeSWe", "HHDpSSSSp", "DHD.SMMS."]      # their head at three quarters of the size: the ribbons need the room
def ribbon_glide(f):
    """Still. They glide off to the right with stretched arms; two long ribbons, white and pale blue with a gold hem, wave behind them in one unbroken S each, their ends cut like swallow tails."""
    s = Scene("Extra", RIM, 0, "rays", sky=DUSK); x, y = 20, 13; d = ImageDraw.Draw(s.im); [d.line((a, b, a + n, b), fill=lit(DUSK, .4)) for a, b, n in ((4, 5, 5), (23, 24, 5), (20, 27, 5))]
    for y0, dy, k, c in ((20.4, 5, -1, AQUA), (17, -2.4, 1, W)):
        q = [(19.6 - 16 * u, y0 + dy * u + k * 1.8 * sin(tau * u * 1.15)) for u in (i / 48 for i in range(49))]; p = Pen()
        p.poly([(a, b - 1.9) for a, b in q] + [(a, b + 1.9) for a, b in q[::-1]], c); p.poly([(a, b - 1.9) for a, b in q[16:34]] + [(a, b + .9) for a, b in q[16:34][::-1]], dim(c, .22)); p.poly([(a, b + .8) for a, b in q] + [(a, b + 1.9) for a, b in q[::-1]], GOLD)
        a, b = q[-1]; p.d.polygon([(int(v * Z), int(w * Z)) for v, w in ((a - 1, b - 1.6), (a + 3, b), (a - 1, b + 1.6))], fill=(0, 0, 0, 0)); s.put(p)
    p = Pen(); lock(p, x, y - 4, 13, 1.6, 2.6, dim(HAIR, .25), .1, 0, 1); lock(p, x, y - 5, 11, 1.8, 1.3, lit(HAIR, .25), .1, 1, 0); s.put(p)
    p = Pen(); p.poly([(x - 1.6, y), (x + 2.6, y), (x + 2.6, y + 4.4), (x + 1.4, y + 9), (x - 1.4, y + 13.6), (x - 3, y + 7)], DOWN); p.poly([(x + 1, y + 1), (x + 2.6, y), (x + 2.6, y + 4.4), (x + 1.4, y + 9), (x - 1.4, y + 13.6), (x, y + 7)], dim(DOWN, .28)); p.line([(x + 2.2, y + 4.6), (x + 1, y + 9), (x - 1.2, y + 13)], GOLD, 1.2); p.line([(x - 2, y + 4.4), (x + 2.2, y + 4.4)], GOLD, 1); p.rect(x, y + 1.4, x + 1.2, y + 3, AQUA); s.put(p)
    p = Pen(); p.limb([(x + 1, y + 1.6), (x + 4, y + 3.4), (x + 6, y + 2.4)], DOWN, 2.3); p.oval(x + 4.8, y + 3, 1.1, GOLD); p.oval(x + 6.6, y + 2, 1.2, SKIN); s.put(p)
    px(s.im, ["b...l...v", "Wb..W..lv", ".gGGGGGg."], x - 3, y - 10, C); px(s.im, LITTLE, x - 3, y - 7, C); return s.done()


def glass_petal_fan(f):
    """Still. Seven petals of cut glass open like a hand fan from both palms."""
    s = Scene("Extra", RIM, 0, "rays", sky=NIGHT); cs = [LILAC, AQUA, (255, 170, 196)]
    for i in (0, 6, 1, 5, 2, 4, 3): a = pi - (i - 3) * .39; p = Pen(); glass(p, 16 + sin(a) * 3, 24.6 + cos(a) * 3, a, 17.4 - .5 * abs(i - 3), 7, cs[min(i, 6 - i) % 3]); s.put(p)
    for q in (-1, 1): p = Pen(); p.poly([(16 + q * 3, 25), (16 + q * 6, 24), (16 + q * 13, 27), (16 + q * 13, 30), (16 + q * 6, 30)], DOWN); p.line([(16 + q * 5.4, 24.4), (16 + q * 6.4, 29.6)], GOLD, 1.5); p.limb([(16 + q * 4, 26.6), (16 + q * 1.4, 25)], SKIN, 3); s.put(p)
    return s.done()
def glass(p, x, y, a, ln, w, c):
    d, n = (sin(a), cos(a)), (-cos(a), sin(a)); at = lambda v, o: (x + d[0] * v * ln + n[0] * o * w / 2, y + d[1] * v * ln + n[1] * o * w / 2)
    p.poly([at(0, -.3), at(.62, -1), at(1, 0), at(.62, 1), at(0, .3)], c); p.poly([at(0, -.3), at(.62, -1), at(1, 0), at(.6, -.25)], lit(c, .75)); p.poly([at(0, .3), at(.62, 1), at(.7, .2)], dim(c, .35)); p.poly([at(.62, 1), at(1, 0), at(.7, .1)], lit(c, .35))


# ---------------------------------------------------------------- Unique
def bud(s, x, y, h, w, o, c, tip, heart=True):             # flower seen from the side: o = 0 closed .. 1 open. One pen for the whole flower: a dark edge in its own colour parts the petals, only the flower gets the black outline
    p = Pen(); edge = mix(dim(tip, .5), (50, 20, 80), .35)
    def leaf(i, a, ln, wd, c, tip): petal(p, x + i, y + .3, a, ln + .9, wd + 1.5, edge, edge); petal(p, x + i, y, a, ln, wd, c, tip)
    for i in (-2, 2) if w > 6 else (): leaf(i * .5, pi - i * (.08 + .66 * o), h * (1 - .2 * o), w * .72, dim(c, .2), dim(tip, .15))
    if heart and o > .35: small_sun(p, x, y - h * .52, w * .3)
    for i in (-1, 1): leaf(i * .7, pi - i * (.12 + .74 * o), h * (.94 - .06 * o), w * .72, c, tip)
    leaf(0, pi, h * (1 - .22 * o), w * .84, lit(c, .15), tip); s.put(p)
def garden_before_sunrise(f):
    """0-2 night, three closed violet buds; 3-8 the sun climbs in gold steps behind them and they open one after the other; 9-11 morning; 12-15 the sun sinks, they close"""
    s = Scene("Unique", RIM, f, "stars", sky=NIGHT); u = ease(span(f, 1, 7)) * (1 - ease(span(f, 11, 16))); hy = 22
    lay = Image.new("RGBA", (32, 32)); p = Pen(); cy = 26 - 13 * u
    for r, c in ((13, (196, 74, 130)), (10.6, (250, 128, 104)), (8.2, GOLD), (5.8, W)): p.oval(16, cy, r * (.55 + .45 * u), c)
    lay = shrink(p.im, False); lay.paste((0, 0, 0, 0), (0, hy, 32, 32)); s.im.alpha_composite(lay)
    band(s, hy, 28, mix((26, 34, 92), (52, 110, 150), u)); band(s, hy, hy, mix((110, 90, 200), (255, 214, 130), u))
    for r in range(2, 7): q = 5 - r // 2 + (r + f // 2) % 2; ImageDraw.Draw(s.im).line((16 - q, hy + r, 15 + q, hy + r), fill=mix((70, 80, 170), (255, 206, 140), u)) if r % 2 == 0 else None
    for x, y, h, w, a, m, c1, t1 in ((6, 15.4, 8, 5, 1, .3, (214, 184, 255), (150, 96, 226)), (26, 15.4, 8, 5, 2.6, .3, (214, 184, 255), (150, 96, 226)), (16, 22, 12.4, 7.4, 4, .56, (255, 232, 238), TIP)):
        o = ease(span(f, a, a + 3)) * (1 - ease(span(f, 12 - a * .3, 15 - a * .2))); p = Pen(); p.limb([(x, y - 1), (x + .4, 29)], (52, 142, 96), 1.7); s.put(p); bud(s, x, y, h, w, o * m, mix((118, 78, 200), c1, o), mix((84, 44, 170), t1, o))
    for x, w in ((9.6, 4.4), (23.4, 4)): p = Pen(); p.oval(x, 27, w, (40, 120, 88), 1.5); p.oval(x - .4, 26.7, w * .8, (86, 190, 120), .8); s.put(p)
    return s.done()


def hands_that_carry(f):
    """0-2 two hands closed over something bright; 3-6 they open and the small sun lifts out; 7-10 it beats like a heart, twice; 11-15 it sinks back and the fingers close"""
    s = Scene("Unique", RIM, f, "plain", sky=DUSK); o = pop(span(f, 2, 6)) * (1 - ease(span(f, 11, 15.5))); beat = {7: .9, 8: 0, 9: .9, 10: .2}.get(f, 0); sy = 16 - 6 * o; r = 4 + 1.2 * o + beat
    g = int(26 + 34 * o); s.e.ellipse((16 - r - 5, sy - r - 5, 16 + r + 4, sy + r + 4), fill=(g, int(g * .7), int(g * .3))); s.bake()
    def sun():
        if o > .3: rays(s, 16, sy, r + .6, r + 2.6 + 1.8 * o + beat, 12, tau * s.t / 3, lit(SUN, .25))
        p = Pen(); small_sun(p, 16, sy, r, .2); s.put(p)
    def fingers():
        for i in (3, 2, 1, 0):
            for q in (-1, 1):
                b = (16 + q * (2 + 2.2 * i), 24); k = (16 + q * mix1(4.4 + 1.7 * i, 3 + 2.7 * i, o), mix1(15.4 + 1.2 * i, 21 - .4 * i, o)); t = (16 + q * mix1(.9 + 1 * i, 3 + 2.8 * i, o), mix1(10 + 2.4 * i, 17.6 - .9 * i, o)); p = Pen(); p.limb([b, k, t], SKIN, 2.5); s.put(p)
    o > .45 or sun(); fingers(); o > .45 and sun()
    for q in (-1, 1):
        p = Pen(); p.poly([(16 + q * .3, 22.4), (16 + q * 4, 20.6), (16 + q * 9, 19.4), (16 + q * 11, 21), (16 + q * 9.6, 25), (16 + q * 4, 28), (16 + q * .3, 28)], SKIN); p.poly([(16 + q * .3, 25), (16 + q * 5, 24.4), (16 + q * 10.4, 22), (16 + q * 9.6, 25), (16 + q * 4, 28), (16 + q * .3, 28)], C["s"]); p.line([(16 + q * 3, 23.4), (16 + q * 7, 22)], C["p"], 1); s.put(p)
        p = Pen(); p.poly([(16 + q * 3, 26), (16 + q * 9, 23.4), (16 + q * 13, 26), (16 + q * 13, 30), (16 + q * 2, 30)], DOWN); p.line([(16 + q * 3, 26), (16 + q * 9.4, 23.4)], GOLD, 1.5); s.put(p)
    return s.done()
def mix1(a, b, u): return a + (b - a) * u


# ---------------------------------------------------------------- Ultimate
def every_wound(f):
    """0-1 a tall closed lotus; 2-6 it opens in rings, they stand in it; 5-8 the small sun climbs out over them, their crown turning round it; 8-11 it sends a drop of dawn to both sides; 12-15 it sinks and the lotus closes"""
    s = Scene("Ultimate", RIM, f, "rays", sky=DUSK); o = ease(span(f, 1, 6)) * (1 - ease(span(f, 11.5, 16))); v = ease(span(f, 4, 8)) * (1 - ease(span(f, 11, 14))); sy = 17 - 9.6 * v
    for i in (-3, 3, -2, 2, -1, 1): p = Pen(); petal(p, 16 + i * .8, 27, pi - i * (.09 + .33 * o), 20 - 5 * o, 7, mix(PETAL, TIP, .3), TIP); s.put(p)
    if v > .05:
        pts = [(tau * (i / 6 + s.t * 1.5)) for i in range(6)]
        def orbit(front):
            for i, a in enumerate(pts):
                if (sin(a) > 0) == front: X, Y = 16 + 9 * cos(a), sy + 2.2 * sin(a); px(s.im, [["l", "b"], ["W", "v"], ["W", "l"]][i % 3], X, Y - 1, C)
        orbit(False); p = Pen(); small_sun(p, 16, sy, 2 + 2.3 * v, .2); s.put(p); orbit(True)
    if o > .25: s.im.alpha_composite(bust(16, 12, f, o < .6, v if o > .6 else 1))
    for i in (-2, 2, -1, 1, 0): p = Pen(); petal(p, 16 + i * 1.6, 28.6, pi - i * (.1 + .42 * o), 18 - 10.2 * o - (1.2 * o if i == 0 else 0), 8, PETAL, TIP, 0, .62 + .14 * o); s.put(p)
    if 8 <= f <= 11:
        w = (f - 7) / 4
        for q in (-1, 1): px(s.im, [".W.", "WGW", "GGG", ".g."], 15 + q * (5 + 5.5 * w), 6 + 14 * w * w, C)
    return s.done()
def bust(x, y, f, shut, v):
    im = Image.new("RGBA", (32, 32)); p = Pen(); p.poly([(x - 6, y + 6), (x + 6, y + 6), (x + 7, 28), (x - 7, 28)], dim(HAIR, .2)); im.alpha_composite(shrink(p.im)); p = Pen(); p.poly([(x - 3, y + 10), (x + 3, y + 10), (x + 4, 28), (x - 4, 28)], DOWN); im.alpha_composite(shrink(p.im)); small_face(im, x, y, shut=shut, crown=v < .05); return im


SPOKE = [(-.35, 15.5), (.62, 14), (1.45, 15), (2.4, 16), (3.2, 14), (4.05, 15.5), (5.0, 15)]
def plates(s, seam, out):                                  # the night: a broken dome of violet plates; seam = width of the gold cracks, out = thrown away
    cx, cy = 15, 15; P = lambda a, r: (cx + sin(a) * r, cy - cos(a) * r); n = len(SPOKE); R = 24; sh = Image.new("RGBA", (32, 32))
    for i in range(n):
        a, b = SPOKE[i][0], SPOKE[(i + 1) % n][0] + (tau if i == n - 1 else 0); ra, rb = SPOKE[i][1] * .52, SPOKE[(i + 1) % n][1] * .52; m = (a + b) / 2
        for j, q in enumerate(([(cx, cy), P(a, ra), P(m, (ra + rb) / 2 + 1.4), P(b, rb)], [P(a, ra), P(m, (ra + rb) / 2 + 1.4), P(b, rb), P(b, R), P(a, R)])):
            gx, gy = sum(v[0] for v in q) / len(q), sum(v[1] for v in q) / len(q); k = max(0, 1 - seam * (.17 if j == 0 else .1)) * (1 - .35 * out); dx, dy = sin(m) * out * (15 if j == 0 else 11), -cos(m) * out * (15 if j == 0 else 11)
            q = [(gx + (x - gx) * k + dx, gy + (y - gy) * k + dy) for x, y in q]; c = [(84, 54, 168), (46, 30, 108), (112, 76, 200), (62, 40, 134)][(i * 2 + j) % 4]; p = Pen(); p.poly(q, c); L = -sin(m) * .5 + cos(m); p.line([q[1], q[2]] if j == 0 else q[:3], lit(c, .35) if out < .05 else GOLD, .9); sh.alpha_composite(shrink(p.im, out > .05))
    s.im.alpha_composite(sh)
def no_night(f):
    """0-3 a dome of night, gold cracks run through it; 4 light; 5-10 the plates fly off, they stand with wide wings before the morning, one beat; 11-15 the plates come back and close"""
    s = Scene("Ultimate", RIM, f, "plain", sky=(250, 140, 70)); out = pop(span(f, 3.4, 7)) * (1 - ease(span(f, 11, 15.4))); seam = {0: .25, 1: .6, 2: 1, 3: 1.6}.get(f, 1.2 if f < 15 else .4)
    band(s, 3, 28, mix((255, 150, 80), GOLD, .5)); p = Pen()
    for r, c in ((17, (250, 150, 104)), (13.4, (255, 190, 96)), (10, (255, 232, 150))): p.oval(16, 16, r, c)
    s.im.alpha_composite(shrink(p.im, False))
    if out > .15:
        up = .5 - .5 * cos(tau * (f - 4) / 4.5); [wing(s, 16 + q * 3, 19, q, up) for q in (-1, 1)]; p = Pen(); p.poly([(11, 15), (21, 15), (22.5, 25), (9.5, 25)], dim(HAIR, .15)); s.put(p)
        p = Pen(); p.poly([(13, 19), (19, 19), (22, 30), (10, 30)], DOWN); p.poly([(17, 19), (19, 19), (22, 30), (18.4, 30)], dim(DOWN, .25)); p.line([(16, 19), (16, 29)], GOLD, 1.3); p.rect(15, 21, 17, 23, AQUA); s.put(p)
        small_face(s.im, 16, 9, shut=f in (5, 12, 13), glow=(255, 180, 40) if f in (6, 7) else None)
    if f != 4: plates(s, seam, out) if out < .97 else None
    if f == 4: p = Pen(); burst(p, 16, 16, 15, (255, 222, 120)); s.im.alpha_composite(shrink(p.im, False))
    return s.done()


ICONS = [("firstdawn_dewdrop_mending", "Dewdrop Mending", "Extra", "A drop of light falls on the hurt and closes their wounds.", dewdrop_mending),
         ("firstdawn_sepal_shelter", "Sepal Shelter", "Extra", "Gold sepals fold round the Grace and take the blows for them.", sepal_shelter),
         ("firstdawn_ribbon_glide", "Ribbon Glide", "Extra", "They let the wind take their ribbons and slide away from danger.", ribbon_glide),
         ("firstdawn_glass_petal_fan", "Glass Petal Fan", "Extra", "A fan of crystal petals sweeps the foes in front of them.", glass_petal_fan),
         ("firstdawn_garden_before_sunrise", "Garden Before Sunrise", "Unique", "The garden that waits in the dark for morning. Wakes eight passives and holds seven moves.", garden_before_sunrise),
         ("firstdawn_hands_that_carry_the_morning", "Hands That Carry the Morning", "Unique", "What they hold is never dropped. Wakes five passives and holds five moves.", hands_that_carry),
         ("firstdawn_every_wound_before_sunrise", "Every Wound Before Sunrise", "Ultimate", "Nobody they care for is hurt when morning comes. Two passives and three moves.", every_wound),
         ("firstdawn_no_night_without_morning", "No Night Without Morning", "Ultimate", "The night may be long, it is never the end. Two passives and three moves.", no_night)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(HERE, "sheet"), "Grace of the First Dawn icons (scripted pixel art, preview only)", steps=(1, 4, 7, 9))
    if len(sys.argv) > 1:                                  # every frame enlarged, then the stills, then real size on dark and light
        big = [d[4] for d in done if len(d[4]) > 1]; im = Image.new("RGB", (8 * 196, len(big) * 392 + 300), (90, 90, 100)); [im.paste(v.resize((192, 192), 0), (i % 8 * 196, r * 392 + i // 8 * 196)) for r, fr in enumerate(big) for i, v in enumerate(fr)]
        [im.paste(d[4][0].resize((256, 256), 0), (i * 260, len(big) * 392)) for i, d in enumerate(v for v in done if len(v[4]) == 1)]; y = len(big) * 392
        for k, bg in enumerate(((20, 22, 32), (232, 232, 236))): im.paste(bg, (1060, y + k * 60, 1560, y + 60 + k * 60)); [im.paste(d[4][min(8, len(d[4]) - 1)], (1070 + i * 44, y + 14 + k * 60)) for i, d in enumerate(done)]
        im.save(sys.argv[1])
