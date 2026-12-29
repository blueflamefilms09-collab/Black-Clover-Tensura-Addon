"""Sunpetal Cleric icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, SUN, DEEPSUN, HONEY, CREAM, PLUM, GREEN, SEED, SKIN, CURL = (250, 188, 50), (255, 201, 62), (232, 142, 30), (255, 172, 40), (255, 244, 220), (116, 44, 80), (104, 150, 62), (92, 52, 40), (134, 78, 52), (84, 49, 52)
GLOW = (255, 250, 206)
STILL = {"sunpetal_seed_spitter": 7, "sunpetal_turning_heads": 8, "sunpetal_honeycomb_shelter": 7, "sunpetal_sunflower_field": 9, "sunpetal_golden_pour": 0}


def scene(kind, f=0, inner=(150, 74, 88), outer=(54, 22, 48), mid=(16, 12), field=0):   # late afternoon in plum; field: a green floor
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 19) + (255,)
    if field: d = ImageDraw.Draw(s.im); d.rectangle((3, field, 28, 28), fill=(58, 78, 48)); d.line((3, field, 28, field), fill=GREEN)
    return s
def finish(s):                                           # a yellow petal between two leaves in every corner
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 2, SUN), (2, 1, SUN), (1, 2, SUN), (3, 1, GREEN), (1, 3, GREEN), (4, 1, (60, 100, 50)), (1, 4, (60, 100, 50)), (3, 3, DEEPSUN))]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def petals(p, x, y, r, n=12, a=0, sx=1, sy=1, c=SUN, inner=.4, w=.56):
    for i in range(n):
        u = a + i * tau / n; v = pi / n * w * 2; q = lambda rr, o: (x + sin(u + o) * rr * sx, y - cos(u + o) * rr * sy); p.poly([q(r * inner, -v), q(r * .74, -v * .8), q(r, 0), q(r * .74, v * .8), q(r * inner, v)], c if i % 2 else mix(c, DEEPSUN, .45))
def flower(s, x, y, r, a=0, sx=1, sy=1, n=12, heart=True, o=True):       # a sunflower: dark petals behind, light ones in front, brown seeds, glowing heart
    p = Pen(); petals(p, x, y, r, n, a + pi / n, sx, sy, DEEPSUN); petals(p, x, y, r * .92, n, a, sx, sy); s.put(p, o); p = Pen(); p.oval(x, y, r * .48 * sx, SEED, r * .48 * sy)
    if heart: p.oval(x, y, r * .3 * sx, HONEY, r * .3 * sy); p.oval(x - r * .06, y - r * .06, r * .17 * sx, GLOW, r * .17 * sy)
    s.put(p, False)
def leaf(p, x, y, a, ln, w=2.4, c=GREEN): P = at(x, y, a); p.poly([P(0), P(ln * .4, -w), P(ln), P(ln * .4, w)], c); p.poly([P(0), P(ln * .4, -w), P(ln)], lit(c, .3))
def daisy(s, x, y, r=2, c=CREAM): p = Pen(); [p.oval(x + sin(i * tau / 5) * r * .75, y - cos(i * tau / 5) * r * .75, r * .55, c) for i in range(5)]; p.oval(x, y, r * .45, SUN); s.put(p)
FACE = ["....HhHhHHhH......", "..HhHHhHhHHhHhH...", ".HhHFHHhFHHHFHhHh.", "HhHFGFHFGFHFGFHHhH", "HHhHFHhHFHhHFHhHHh", "hHHhSSSSSSSSSHhHHH", "HhHSSSSSSSSSSShHhH", "HHhSKKKSSSKKKSHHHh", "hHHSWESSSSSWESHhHH", "HhHSWESSsSSWESHHhH", "HHHSSSSSsSSSSShHHH", "hHhSRSmWWWmSRSHhHh", "HHHhSSsmmmsSSHHHhH", "hHhHHsSSSSSsHhHHhH", "HhHHGGsSSSsGGHHhHH", "hHHCCGGGGGGGCCHhHh", "HhCCPCCGLGCCPCCHhH", "hCCPPPCCGCCPPPCCHh"]
FC = {"H": CURL, "h": (128, 82, 68), "F": SUN, "G": (224, 163, 54), "S": SKIN, "s": (96, 52, 44), "K": (52, 28, 34), "W": W, "E": (240, 160, 40), "m": (110, 28, 40), "R": (168, 86, 62), "C": CREAM, "P": PLUM, "L": GLOW}


# ---------------------------------------------------------------- Extra: still
def golden_pour(f):                                      # the round white jug tips over and a thick golden stream runs out of its mouth; where it lands daisies stand up
    s = scene("Extra", field=26); T = .62; q = lambda x, y: (12.6 + x * cos(T) - y * sin(T), 16 + x * sin(T) + y * cos(T)); Q = lambda pts: [q(*v) for v in pts]
    p = Pen(); st = bez((23.4, 10.4), (26.4, 13), (25.2, 26)); [p.line(st, c, w) for c, w in ((DEEPSUN, 4.6), (HONEY, 3.2), (GLOW, 1.3))]; p.oval(24.6, 27, 5, HONEY, 1.8); p.oval(24.6, 26.8, 2.8, GLOW, .9); s.put(p)
    p = Pen(); p.line(Q([(-2.4, -10.6), (-6.4, -11.4), (-9.4, -8.4), (-9, -3.6), (-6, -1)]), (206, 186, 166), 2); s.put(p)
    p = Pen(); p.poly(Q([(-2.6, -4), (-2.4, -10), (-.4, -13), (4.4, -14.6), (6.6, -10.6), (3, -8.8), (2.6, -4)]), CREAM); p.poly(Q([(.6, -8.6), (3, -8.8), (2.6, -4), (.6, -4)]), (206, 184, 164)); p.line(Q([(3.8, -15.4), (7.2, -9.6)]), SUN, 1.9); s.put(p)
    p = Pen(); p.oval(*q(0, 1), 7.6, (196, 172, 158)); p.oval(*q(-.9, .2), 6.5, CREAM); p.oval(*q(-3.6, -2.4), 1.7, W); p.line(Q([(-3.4, -5), (3.4, -5)]), SUN, 1.7); s.put(p); flower(s, *q(.4, 1.6), 4, .2, n=8, o=False)
    daisy(s, 6.4, 26.4, 2); daisy(s, 18.8, 25.6, 1.9); daisy(s, 12.6, 27.2, 1.9, SUN); return finish(s)
def sunny_side(f):                                       # a heart of honey light in the middle of a flower, warm rays behind it
    s = scene("Extra", mid=(16, 15), inner=(196, 104, 84)); p = Pen(); petals(p, 16, 15.8, 14.4, 10, pi / 10, 1, 1, DEEPSUN, .3, .5); s.put(p); p = Pen(); petals(p, 16, 15.8, 13.2, 10, 0, 1, 1, SUN, .3, .46); s.put(p); H = lambda k: [(16 + k * 6.6 * sin(v) ** 3, 15.4 - k * (5.4 * cos(v) - 2.1 * cos(2 * v) - .9 * cos(3 * v) - .4 * cos(4 * v))) for v in (tau * i / 40 for i in range(40))]
    p = Pen(); p.poly(H(1.12), (150, 54, 60)); p.poly(H(.94), (240, 112, 70)); p.poly([(x - .5, y - .6) for x, y in H(.66)], (255, 176, 96)); p.oval(13.2, 13, 1.4, W); s.put(p); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def sun_leans(f):                                        # an open laugh among big dark curls; the fan of petals behind the head turns slowly after the light, and they lean with it; one blink
    s = scene("Unique", f, mid=(16 + 8 * sin(tau * s_t(f)), 8), inner=(206, 124, 84)); k = sin(tau * s_t(f)); shut = f in (7, 8); p = Pen()
    for n, r, c, o in ((11, 14.6, DEEPSUN, .5), (11, 13.4, SUN, 0)):
        for i in range(n): u = -1.75 + 3.5 * (i + o) / (n - 1) + .16 * k; P = at(16 + k, 15, pi - u); p.poly([P(5, -1.6), P(r * .8, -2), P(r + (i % 2)), P(r * .8, 2), P(5, 1.6)], c if i % 2 else mix(c, DEEPSUN, .3))
    s.put(p); px(s.im, [v.replace("WE", "SS") if shut and i == 8 else v.replace("WE", "KK") if shut and i == 9 else v for i, v in enumerate(FACE)], 7 + round(1.3 * k), 9 + (f in (3, 4, 5, 11, 12)), FC); return finish(s)
def s_t(f): return f / F


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def seed_spitter(f):                                     # the flower on the staff draws back its petals, its cheeks swell (0-4), it spits a big striped seed (5-10) and pulls itself together again
    s = scene("Unique", f, mid=(20, 14)); b = (.1, .3, .6, .85, 1, 0, 0, 0, .1, .1, .05, 0, 0, 0, 0, 0)[f]; spit = 5 <= f <= 7; x = 12 - 2 * b + (1.6 if spit else 0); y = 13.6 + (f in (12, 13)); r = 10.6 - 1.4 * b + (1 if spit else 0)
    p = Pen(); p.limb(bez((9, 31), (7, 24), (x - 2, y + 2)), GREEN, 2.8); leaf(p, 8.4, 25, -1.9, 6, 2.2); leaf(p, 8.4, 27, 1.7, 7, 2.2); s.put(p); p = Pen(); petals(p, x - 1.6 * b, y, r, 12, .26, .86, 1, DEEPSUN); petals(p, x - 1.2 * b, y, r * .92, 12, 0, .86, 1); s.put(p)
    p = Pen(); p.oval(x + 1.2, y, 5.6 + b, SEED, 6 + .6 * b); p.oval(x + .8, y - .4, 4.8 + b, (128, 78, 50), 5.2 + .5 * b)
    if b > .5: p.oval(x + 4.4, y + 2.6, 2.6 * b, (214, 120, 70)); p.oval(x - 2, y + 2.8, 2.2 * b, (190, 100, 62))
    s.put(p); d = ImageDraw.Draw(s.im); X, Y = round(x), round(y)
    for ex in (X - 1, X + 4): d.rectangle((ex, Y - 3, ex, Y - 1), fill=GLOW) if b < .8 else d.line((ex - 1, Y - 2, ex + 1, Y - 2), fill=K)
    if spit: p = Pen(); p.oval(x + 3.6, y + 2.8, 2.3, (60, 22, 26)); s.put(p, False)
    elif b > .5: d.rectangle((X + 2, Y + 2, X + 3, Y + 3), fill=(60, 22, 26))
    else: d.line((X, Y + 3, X + 4, Y + 3), fill=(60, 22, 26)); d.point((X - 1, Y + 2), fill=(60, 22, 26)); d.point((X + 5, Y + 2), fill=(60, 22, 26))
    if 5 <= f <= 10:
        u = f - 5; gx, gy = 20 + 2.6 * u, y + 2.8 + .16 * u * u; p = Pen(); P = at(gx, gy, pi / 2 - .1 * u); p.poly([P(-4.4), P(-2, -3), P(2, -2.8), P(5.4), P(2, 2.8), P(-2, 3)], (54, 40, 48)); [p.poly([P(-3.4, v * .7), P(-1, v * 1.5 - .5), P(2, v * 1.4 - .4), P(4.4, v * .2), P(2, v * 1.4 + .4), P(-1, v * 1.5 + .5)], CREAM) for v in (-1, 1)]; s.put(p)
    return finish(s)
def turning_heads(f):                                    # a sunflower as tall as a lamp post looks out, then bows its face (3-6); a broad cone of daylight falls out of it on a small foe who covers its eyes (6-12)
    s = scene("Unique", f, (110, 60, 90), field=26, mid=(18, 8)); k = (0, .05, .2, .45, .75, .95, 1, 1, 1, 1, 1, 1, .9, .6, .3, .08)[f]; L = (0, 0, 0, 0, 0, .4, .8, 1, 1, .9, 1, .9, .5, .1, 0, 0)[f]; hx, hy = 15 + 2 * k, 11.6 - 1 * k
    if L: b = 5 + 5 * L; p = Pen(); p.poly([(hx - 5, hy + 2), (hx + 7, hy + 1), (20 + b, 28.4), (18 - b * .7, 28.4)], (244, 182, 92)); p.poly([(hx - 2.6, hy + 3), (hx + 5, hy + 2), (20 + b * .72, 28.4), (18 - b * .4, 28.4)], (255, 236, 164)); s.paste(shrink(p.im, False), alpha=.3 + .7 * L)
    c, d_ = ((120, 48, 62), (74, 28, 50)) if L > .3 else ((196, 88, 80), (120, 46, 60)); px(s.im, ["G.....G", "GGGGGGG", "dGGGGGd", "ddGGGdd", ".GGGGG.", "..ddd..", "..d.d.."] if L > .3 else ["G.....G", "GGGGGGG", "GYGGGYG", "GKYKYKG", ".GGGGG.", "ddddddd", "..d.d.."], 17, 21, {"G": c, "d": d_, "Y": (255, 224, 110), "K": (50, 18, 34)})
    p = Pen(); p.limb(bez((7, 31), (2.6, 13), (hx - 3, hy - 1)), GREEN, 2.6); leaf(p, 5.8, 25, 1.9, 7, 2); s.put(p); sy = 1 - .5 * k; a = -.12 * k; n = 13; P = lambda u, v: (hx + u * cos(a) - v * sin(a), hy + u * sin(a) + v * cos(a)); p = Pen()
    for r, c, o in ((9.8, DEEPSUN, .5), (9.2, SUN, 0)):   # the head: a disc that tips forward
        for i in range(n): u = (i + o) * tau / n; q = lambda rr, w: P(cos(u + w) * rr, sin(u + w) * rr * sy); p.poly([q(3.4, -.17), q(r * .75, -.19), q(r, 0), q(r * .75, .19), q(3.4, .17)], c if i % 2 else mix(c, DEEPSUN, .35))
    s.put(p); p = Pen(); D = lambda rr, o=0: [P(cos(i * tau / 16) * rr, sin(i * tau / 16) * rr * sy + o) for i in range(16)]; p.poly(D(5, 1.4 * k), SEED); p.poly(D(3.4, 2 * k), mix(HONEY, GLOW, L * .5)); p.poly(D(2, 2.2 * k), GLOW); s.put(p, False); return finish(s)
def bee_line(f):                                         # a fat bee of light flies dead straight, wings a blur, a looping dotted trail behind it and two more in its wake
    s = scene("Unique", f, inner=(176, 96, 84), mid=(20, 16)); st = s.t; [s.im.putpixel((x, y), (255, 224, 140, 255)) for i in range(14) for x, y in ((int(26 - (i * 2 + f) % 28), int(18.5 + 4.6 * sin((26 - (i * 2 + f) % 28) * .62 + f * .39 * 0))),) if 3 < x < 15]
    def bee(x, y, k, ph):
        fl = (f + ph) % 4; wa = (.5, .15, -.25, .15)[fl]; p = Pen(); P = at(x - 1 * k, y - 4 * k, pi - wa); [p.poly([P(0, -.6 * k), P(5 * k, -3.4 * k + o), P(8.6 * k, -1.6 * k + o), P(8 * k, 1.6 * k + o), P(3 * k, 1.8 * k)], c) for o, c in ((-3 * k, (206, 214, 236)), (1.4 * k, (240, 246, 255)))]; s.put(p)
        p = Pen(); p.poly([(x - 7 * k, y - 1.6 * k), (x - 10.6 * k, y + .6 * k), (x - 7 * k, y + 1.8 * k)], (60, 36, 40)); s.put(p); p = Pen(); p.oval(x - 1 * k, y, 7.4 * k, DEEPSUN, 5.6 * k); p.oval(x - 1.2 * k, y - .7 * k, 7 * k, SUN, 4.6 * k); p.oval(x - 1.4 * k, y - 2.4 * k, 4.6 * k, (255, 232, 140), 1.7 * k)
        m = Pen(); [m.rect(x + v * k, y - 7 * k, x + (v + 2.1) * k, y + 7 * k, (66, 36, 40)) for v in (-6.4, -2.6)]; m.im.putalpha(ImageChops.multiply(m.im.split()[3], p.im.split()[3])); p.im.alpha_composite(m.im); s.put(p)
        if k > .6: p = Pen(); p.ball(x + 6 * k, y - .4 * k, 4.3 * k, (110, 62, 46)); s.put(p); p = Pen(); p.oval(x + 7.4 * k, y - 1 * k, 1.5 * k, W, 1.9 * k); s.put(p, False); d = ImageDraw.Draw(s.im); d.point((round(x + 7.6 * k), round(y - .8 * k)), fill=K); d.line((x + 6 * k, y - 4.6 * k, x + 8 * k, y - 7.4 * k), fill=K); d.point((round(x + 8.4 * k), round(y - 7.6 * k)), fill=SUN)
        else: p = Pen(); p.oval(x + 6 * k, y, 3.4 * k, (110, 62, 46)); s.put(p)
    w = lambda i: 1.1 * sin(tau * (2 * st + i)); bee(8 + w(.4), 7.4 + w(.2) * .6, .42, 1); bee(8.4 + w(.8), 25.4 + w(.6) * .6, .42, 2); bee(16.6 + .8 * w(.1), 16.6 + 1.1 * w(0), 1, 0); return finish(s)
def honeycomb_shelter(f):                                # seven cells of wax are drawn one after another and fill with honey light from below (0-8), one runs over, then the wax melts down (12-15)
    s = scene("Unique", f, mid=(16, 16), inner=(120, 56, 60)); R = 4.7; w = R * 3 ** .5; cells = [(-.5, 1), (.5, 1), (-1, 0), (0, 0), (1, 0), (-.5, -1), (.5, -1)]; melt = max(0, (f - 11) / 5)
    hexa = lambda x, y, r: [(x + r * sin(i * pi / 3), y - r * cos(i * pi / 3)) for i in range(6)]
    for i, (a, b) in enumerate(cells):
        u = max(0, min(1, (f + 1.2 - i * .75) / 2.2)); x, y = 16 + a * w * 1.0, 16 + b * R * 1.56 + melt * melt * (10 + 5 * ((i * 3) % 4)); z = R * (1.06 - .5 * melt)
        if u <= 0 or y > 33: continue
        p = Pen(); p.poly(hexa(x, y, z), (255, 232, 160)); p.poly(hexa(x, y, z * .74), (112, 60, 34)); s.put(p)
        if u > .3: p = Pen(); p.poly(hexa(x, y, z * .74), HONEY); g = Pen(); lv = y + z * .8 - 1.6 * z * (u - .3) / .7; g.rect(0, max(0, lv), 32, 32, W); p.poly([(x - z * .55, y + z * .2), (x - z * .55, y - z * .28), (x - .2, y - z * .62), (x - .2, y - z * .3), (x - z * .28, y - z * .1), (x - z * .28, y + z * .2)], GLOW); p.im.putalpha(ImageChops.multiply(p.im.split()[3], g.im.split()[3])); s.put(p, False)
        if u == 1 and melt == 0 and (f + i * 3) % 8 < 2: s.e.polygon(hexa(x, y, R * .6), fill=(50, 40, 10))
    if 8 <= f <= 13: h = (2, 4.4, 6.6, 8, 8, 5)[f - 8]; y0 = 20.6 + 9 * melt; p = Pen(); p.line([(20, y0), (20, y0 + h)], HONEY, 2.2); p.oval(20, y0 + h, 1.7, HONEY); p.oval(19.6, y0 + h - .4, .7, GLOW); s.put(p)
    return finish(s)
def petal_parasol(f):                                    # a parasol of cream and plum petals snaps open (0-3), turns once in the sun (4-11), and closes like a bud
    s = scene("Unique", f, (214, 146, 96), (112, 48, 70), (16, 6)); g = (.3, .6, 1.06, 1, 1, 1, 1, 1, 1, 1, 1, 1, .9, .6, .3, .2)[f]; tn = (f - 3) / 8 * 2 if 3 <= f <= 11 else 0; b = .7 * sin(tau * s.t); top = 4 + b
    s.e.ellipse((16 - 12 * g, 25, 16 + 12 * g, 29), fill=(70, 50, 16)); s.bake(); p = Pen(); p.limb([(16, top + 3), (16, 27.4)], (224, 163, 54), 1.8); p.line([(16, 27), (17.4, 28.6), (19.4, 27.4)], (224, 163, 54), 1.5); s.put(p)
    R = 13.4 * g; H = 11 + 7 * (1 - g); n = 8; edge = lambda i: 16 + R * sin(max(-pi / 2, min(pi / 2, pi * (i / n - .5)))); p = Pen(); y1 = top + H
    for i in range(-1, n + 1):                           # petal panels: they slide round the dome
        a, c = edge(i + tn % 2), edge(i + 1 + tn % 2)
        if c - a < .3: continue
        col = (CREAM if i % 2 else (150, 62, 104)); m = (a + c) / 2; col = dim(col, .22) if m > 21 else col; dome = lambda x0: [(16 + (x0 - 16) * sin(j / 8 * pi / 2), top + H * (1 - cos(j / 8 * pi / 2))) for j in range(9)]
        p.poly(dome(a) + [(a + (c - a) * .25, y1 + 1.8), (m, y1 + 2.8), (a + (c - a) * .75, y1 + 1.8)] + dome(c)[::-1], col)
    s.put(p); p = Pen(); p.oval(16, top, 1.6, SUN); s.put(p); d = ImageDraw.Draw(s.im)
    if g > .9: [s.e.ellipse((x + 1.5 * sin(tau * s.t + x), y, x + 2 + 1.5 * sin(tau * s.t + x), y + 1), fill=(130, 100, 40)) for x, y in ((6, 22), (10, 25), (21, 24), (24, 21))]
    return finish(s)
def sunflower_field(f):                                  # rows of sunflowers stand with bowed heads; a small sun climbs over the field (1-6), all heads turn up to it together (4-8), light rolls over them, it sets again
    k = ease(span(f, .4, 6)) * (1 - ease(span(f, 11, 15.6))); up = ease(span(f, 3, 7.4)) * (1 - ease(span(f, 11.6, 15.4))); s = scene("Unique", f, mix((130, 62, 86), (250, 178, 96), k), mix((52, 22, 50), (170, 82, 76), k), (16, 14 - 6 * k)); y = 21 - 13 * k
    if k > .4: p = Pen(); [p.poly([(16 + sin(u - .09) * 5, y - cos(u - .09) * 5), (16 + sin(u) * (9.6 + (i % 2) * 2), y - cos(u) * (9.6 + (i % 2) * 2)), (16 + sin(u + .09) * 5, y - cos(u + .09) * 5)], (255, 232, 150)) for i in range(12) for u in (i * tau / 12 + s.t * tau / 6,)]; s.put(p, False)
    p = Pen(); p.oval(16, y, 5, HONEY); p.oval(16, y, 3.8, GLOW); s.put(p, False); d = ImageDraw.Draw(s.im); d.rectangle((3, 19, 28, 28), fill=(66, 92, 50)); d.line((3, 19, 28, 19), fill=(140, 170, 70))
    for x in range(4, 29, 4): d.rectangle((x - 1, 17 - round(up), x + 1, 18 - round(up)), fill=SUN if up > .4 else DEEPSUN); d.point((x, 18 - round(up)), fill=SEED)
    for x, yy, r in ((10.4, 20.4, 3.8), (21.6, 20.4, 3.8), (5.4, 25, 6), (26.6, 25, 6), (16, 24.6, 6.6)):
        h = yy + 2.2 * (1 - up) - 1.4 * up; sy = .5 + .5 * up; p = Pen(); p.line([(x, yy + 9), (x, h)], GREEN, 1.8); s.put(p); flower(s, x, h, r, .1, 1, sy, 10, up > .55)
        if up <= .55: p = Pen(); p.oval(x, h - r * .3 * (1 - up), r * .42, GREEN, r * .26); s.put(p, False)
    if 8 <= f <= 11: X = 4 + (f - 8) * 8; s.e.line((X, 28, X + 6, 14), fill=(90, 80, 30)); s.e.line((X + 1, 28, X + 7, 14), fill=(90, 80, 30))
    return finish(s)


ICONS = [("sunpetal_golden_pour", "Golden Pour", "Extra", "Attack row, heals. The round jug tips and golden water makes daisies stand up.", golden_pour),
         ("sunpetal_sunny_side", "Sunny Side", "Extra", "Passive. A heart in a ring of petals: friends beside them slowly heal.", sunny_side),
         ("sunpetal_where_the_sun_leans", "Where the Sun Leans", "Unique", "They laugh, and lean with the light. Wakes five passives and holds six attacks.", sun_leans),
         ("sunpetal_seed_spitter", "Seed Spitter", "Unique", "Attack. The flower fills its cheeks and spits a striped seed.", seed_spitter),
         ("sunpetal_turning_heads", "Turning Heads", "Unique", "Attack. A giant sunflower bows its face over a foe and blinds it.", turning_heads),
         ("sunpetal_bee_line", "Bee Line", "Unique", "Attack. Fat bees of light in one very straight line.", bee_line),
         ("sunpetal_honeycomb_shelter", "Honeycomb Shelter", "Unique", "Attack. Cells of wax fill with honey light, one after another.", honeycomb_shelter),
         ("sunpetal_petal_parasol", "Petal Parasol", "Unique", "Attack. A parasol of petals snaps open and turns in the sun.", petal_parasol),
         ("sunpetal_sunflower_field", "Sunflower Field", "Unique", "Attack, the big one. A sun rises and a whole field lifts its heads to it.", sunflower_field)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Sunpetal Cleric icons (scripted pixel art, preview only)", steps=(1, 5, 8, 12))
