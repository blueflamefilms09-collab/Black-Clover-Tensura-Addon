"""Frostweaver icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]
The still picture of each moving icon is named in STILL (6 where it is not)."""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
RIM, VIO, DEEP, ICE, SNOW, HAIR, GILT = (176, 160, 244), (125, 108, 196), (62, 40, 106), (170, 214, 246), (244, 246, 255), (150, 190, 214), (222, 184, 104)
MID, WOOD = (208, 199, 248), (120, 78, 62)
STILL = {"frostweaver_running_stitch": 0, "frostweaver_winters_weave": 9, "frostweaver_warp_and_weft": 7, "frostweaver_cross_stitch": 7, "frostweaver_snow_globe": 9, "frostweaver_skaters_figure": 1}


def scene(kind, f=0, inner=(84, 66, 134), outer=(30, 20, 56), mid=(16, 15), cloth=1):   # everything hangs on a dark violet cloth: over and under, thread by thread
    s = Scene(kind, RIM, f); q = s.im.load()
    for y in range(32):
        for x in range(32):
            c = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 18); q[x, y] = (mix(c, (200, 190, 250), .1) if cloth and (x // 2 + y // 2) % 2 and (x + y) % 2 else c) + (255,)
    return s
def finish(s):                                           # a small white snow star in every corner
    im = s.done(); d = ImageDraw.Draw(im)
    for sx in (0, 1):
        for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((2, 2, W), (1, 2, ICE), (3, 2, ICE), (2, 1, ICE), (2, 3, ICE), (1, 1, VIO), (3, 3, VIO), (3, 1, VIO), (1, 3, VIO), (5, 2, W), (2, 5, W))]
    return im
def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def thread(s, pts, c=SNOW, w=1.1, o=True): p = Pen(); p.line(pts, c, w); s.put(p, o)
def needle(s, tip, a, ln=24):                            # a needle of ice as long as an arm: point at tip, a round eye at the other end
    P = at(*tip, a + pi); p = Pen(); p.poly([P(0), P(6, -1.5), P(ln - 6, -1.8), P(ln - 6, 1.8), P(6, 1.5)], (110, 160, 224)); p.poly([P(0), P(6, -1.5), P(ln - 6, -1.8), P(ln - 6, 0), P(6, .2)], (230, 244, 255)); e = P(ln - 4); p.poly([P(ln - 9, -1.8), P(ln - 4, -3.4), P(ln - 1, -2.6), P(ln + .6, 0), P(ln - 1, 2.6), P(ln - 4, 3.4), P(ln - 9, 1.8)], (190, 222, 250)); p.poly([P(ln - 9, -1.8), P(ln - 4, -3.4), P(ln - 1, -2.6), P(ln + .6, 0), P(ln - 4, -1.6)], W); p.cut(*e, 1.6); s.put(p); return e
def flake(p, x, y, r, a=0, arms=6, web=0, k=1, core=True):    # the loom: six rays with spear heads and side needles, a violet star in the middle, threads from ray to ray; arms = how many rays are drawn
    if web:
        for q in (.42, .72):
            for i in range(6):
                if web >= (i + 1) / 6: u, v = a + i * pi / 3, a + (i + 1) * pi / 3; m = (u + v) / 2; p.line(bez((x + sin(u) * r * q, y - cos(u) * r * q), (x + sin(m) * r * q * .66, y - cos(m) * r * q * .66), (x + sin(v) * r * q, y - cos(v) * r * q), 6), MID, .95 * k)
    for i in range(6):
        g = max(0, min(1, arms - i)); u = a + i * pi / 3
        if g <= 0: continue
        P = at(x, y, pi - u); R = r * g; p.line([P(0), P(R * .8)], ICE, 1.5 * k); p.poly([P(R * .66), P(R * .8, -1.7 * k), P(R * 1.02), P(R * .8, 1.7 * k)], SNOW)
        if g > .6: [p.line([P(R * .46), P(R * .64, v * 2.7 * k)], SNOW, 1.1 * k) for v in (-1, 1)]
    if core: p.poly([(x + sin(a + i * pi / 6) * (r * .34 if i % 2 else r * .15), y - cos(a + i * pi / 6) * (r * .34 if i % 2 else r * .15)) for i in range(12)], VIO); p.oval(x, y, r * .12, W)
FACE = [".......II.......", "...I...IB...I...", "...I.I.IB.I.IB..", "I..IBIBIBIB.IB.I", "IB.IBIBIBIBIIBIB", "VIVVIVVGGVVIVVIV", "LHHHHHLSSLHHHHHD", "LHHHHLSSSSLHHHHD", "LHHHLSSSSSSLHHHD", "LHHKKKSSSSKKKHHD", "LHHSWESSSSWESHHD", "LHHSWESSSSWESHHD", "LHHSSSSssSSSSHHD", "LHHsSSSSSSSSsHHD", "LHHDsSSmmSSsDHHD", "LHDFFsSSSSsFFDHD", "LFFffVVssVVffFFD", "FFfFFfVGGVfFFfFF", "FfFFfFfGGfFfFFfF"]
FC = {"I": SNOW, "B": (160, 160, 226), "V": VIO, "G": GILT, "H": HAIR, "L": (214, 236, 246), "D": (96, 134, 166), "S": (236, 206, 204), "s": (196, 156, 170), "K": (84, 104, 140), "W": W, "E": (122, 76, 214), "m": (176, 104, 128), "F": SNOW, "f": (206, 200, 230)}


# ---------------------------------------------------------------- Extra: still
def running_stitch(f):                                   # one long needle of ice dives into the cloth: big even stitches behind it, the thread in its round eye
    s = scene("Extra", mid=(20, 10)); p = Pen(); p.rect(3, 20.6, 29, 29, (138, 120, 206)); p.rect(3, 20.6, 29, 22, (206, 198, 246)); s.put(p); d = ImageDraw.Draw(s.im)
    for x in (4, 11, 18): d.rectangle((x, 24, x + 4, 25), fill=W); d.line((x, 26, x + 4, 26), fill=(70, 52, 130))
    e = needle(s, (27.6, 22.4), pi * .29, 25.4); p = Pen(); p.rect(22, 21, 29, 23.4, (206, 198, 246)); s.put(p, False); ImageDraw.Draw(s.im).line((23, 21, 28, 21), fill=(52, 36, 96)); ImageDraw.Draw(s.im).rectangle((25, 24, 28, 25), fill=W); thread(s, bez((e[0], e[1]), (4, 15), (13, 16)) + bez((13, 16), (21, 17), (20, 24))[1:], (255, 224, 150), 1.2); return finish(s)
def first_snow_fur(f):                                   # the mantle alone: a wide collar of white fur, dark violet cloth in the neck, the gold brooch in the middle
    s = scene("Extra", mid=(16, 10)); p = Pen(); p.poly([(11, 3), (21, 3), (22.6, 12), (16, 19), (9.4, 12)], DEEP); p.poly([(11, 3), (13, 3), (15, 12), (13.6, 15), (9.4, 12)], VIO); p.poly([(21, 3), (19, 3), (17, 12), (18.4, 15), (22.6, 12)], dim(VIO, .2)); s.put(p)
    for layer, (R, c) in enumerate((((14.6), (150, 142, 196)), (12.6, (206, 200, 232)), (10.2, SNOW))):
        p = Pen(); n = 15
        for i in range(n):                               # tufts in rows round the shoulders; the outer row is darkest
            a = -1.95 + 3.9 * i / (n - 1); rr = 1 + .12 * (i % 2); X, Y = 16 + sin(a) * R * .98 * rr, 11.4 + cos(a) * R * .92 * rr
            if abs(sin(a) * R) > 4.2 - layer or cos(a) > 0: nx, ny = cos(a) * 2.6, -sin(a) * 2.6; q = .62; p.poly([(X, Y), (16 + sin(a) * R * q + nx, 11.4 + cos(a) * R * q * .92 + ny), (16 + sin(a) * R * .3, 11.4 + cos(a) * R * .3), (16 + sin(a) * R * q - nx, 11.4 + cos(a) * R * q * .92 - ny)], c)
        s.put(p, layer == 0)
    p = Pen(); p.poly([(11.2, 3), (20.8, 3), (20.4, 9), (16, 14.6), (11.6, 9)], DEEP); p.line([(11.4, 3), (11.8, 8.8), (16, 14.2), (20.2, 8.8), (20.6, 3)], GILT, 1.1); s.put(p)
    p = Pen(); p.poly([(16, 11.4), (20.4, 16.4), (16, 21.4), (11.6, 16.4)], GILT); p.poly([(16, 11.4), (20.4, 16.4), (16, 21.4)], dim(GILT, .28)); p.poly([(16, 14), (18.2, 16.4), (16, 18.8), (13.8, 16.4)], (190, 150, 255)); p.oval(15.4, 15.8, .9, W); s.put(p); return finish(s)


# ---------------------------------------------------------------- Unique row: 16 frames
def patient_loom(f):                                     # calm violet eyes under the crown of ice needles, looking down at the snow star that turns on threads before them; one slow blink
    s = scene("Unique", f, mid=(16, 12)); shut = f in (10, 11); r = [v.replace("WE", "SS") if shut and i == 10 else v.replace("WE", "KK") if shut and i == 11 else v for i, v in enumerate(FACE)]; px(s.im, r, 8, 3, FC)
    b = .6 * sin(tau * s.t); Y = 23.6 + b; [thread(s, bez((x, 28), (x + (16 - x) * .3, 22), (16 + (x - 16) * .44, Y + 1)), SNOW, .9, False) for x in (4, 6.4, 25.6, 28)]
    p = Pen(); flake(p, 16, Y, 5.8, pi / 3 * s.t, 6, 0, .8); s.put(p); r = random.Random(6)
    for i in range(6): u = (r.random() + s.t) % 1; s.e.point((4 + int(r.random() * 24 + sin(tau * u)) % 24, 4 + int(20 * u)), fill=(190, 200, 240))
    return finish(s)


# ---------------------------------------------------------------- the six attacks of the wheel: 16 frames
def snow_globe(f):                                       # a glass globe on a carved foot, a house and two firs in thick snow; it is tipped to the left and right and the snow whirls up
    s = scene("Unique", f, mid=(16, 14)); a = (0, 0, -.1, -.26, -.36, -.26, 0, .24, .34, .24, .08, 0, 0, 0, 0, 0)[f]; q = lambda x, y: (16 + (x - 16) * cos(a) - (y - 26) * sin(a), 26 + (x - 16) * sin(a) + (y - 26) * cos(a)); Q = lambda pts: [q(*v) for v in pts]
    p = Pen(); c = q(16, 13.6); p.oval(*c, 10.6, (70, 104, 172)); p.oval(c[0], c[1], 9.6, (44, 62, 122)); p.poly(Q([(16 + 9.6 * cos(v / 10 * pi + .0), 16.6 + 6.6 * sin(v / 10 * pi)) for v in range(11)]), SNOW); s.put(p)
    p = Pen(); p.poly(Q([(12.6, 13), (19.4, 13), (19.4, 18.6), (12.6, 18.6)]), (196, 104, 92)); p.poly(Q([(11, 13.6), (16, 8), (21, 13.6)]), SNOW); p.poly(Q([(15, 15), (17.2, 15), (17.2, 18.6), (15, 18.6)]), (255, 214, 110)); s.put(p)
    for x in (9.4, 22.8): p = Pen(); p.poly(Q([(x - 2.4, 18.4), (x, 11), (x + 2.4, 18.4)]), (58, 132, 116)); p.poly(Q([(x - 1.2, 14.6), (x, 11), (x + 1.2, 14.6)]), SNOW); s.put(p)
    r = random.Random(2); st = (.25, .2, .3, .6, .9, 1, 1, 1, 1, 1, .95, .8, .65, .5, .4, .3)[f]; d = ImageDraw.Draw(s.im)
    for i in range(24):                                  # flakes: each has its own height, blown up when the globe is tipped
        X, Y = r.uniform(-8, 8), r.random(); y = -8 + 14 * ((Y + s.t * 2) % 1); x = X + 1.6 * sin(tau * (s.t + Y)); u = r.random()
        if hypot(x, y) < 8.6 and u < st: d.point([int(v) for v in q(16 + x, 13.6 + y)], fill=W)
    p = Pen(); p.poly(Q([(8, 22), (24, 22), (26, 25.4), (6, 25.4)]), lit(WOOD, .3)); p.poly(Q([(6, 25.4), (26, 25.4), (25, 28.6), (7, 28.6)]), WOOD); p.line(Q([(7, 25.4), (25, 25.4)]), GILT, 1.1); s.put(p); g = q(10, 9); s.e.line((g[0], g[1] + 2, g[0] + 2, g[1] - 1), fill=(170, 200, 240)); s.e.point((int(g[0] + 4), int(g[1] - 3)), fill=(170, 200, 240)); return finish(s)
def cross_stitch(f):                                     # two broad bands of ice thread cross over a foe (0-5), are pulled tight (6-8), crack (9) and fall as frost
    s = scene("Unique", f, mid=(16, 16)); u1, u2 = ease(span(f, -.4, 2.6)), ease(span(f, 2, 5)); sq = f in (6, 7, 8); fall = max(0, (f - 9) / 5); im = foe(16, 28.4, (190, 86, 78), arms=((2.4, 2.4) if f < 5 else (.6, .6)), hurt=.6 if f == 6 else 0); big = im.resize((44, 44), 0); L = Image.new("RGBA", (32, 32)); L.paste(big, (-6, -11 + (f in (6, 7)))); s.paste(L)
    for (x0, y0, x1, y1), u in (((3, 3.6, 29, 28.4), u1), ((29, 3.6, 3, 28.4), u2)):
        if u <= 0 or f > 13 or f == 15: continue
        w = 2 if sq else 2.7; dx, dy = x1 - x0, y1 - y0; L_ = hypot(dx, dy); nx, ny = -dy / L_, dx / L_
        if f < 9:
            e = (x0 + dx * u, y0 + dy * u); p = Pen(); p.poly([(x0 + nx * w, y0 + ny * w), (e[0] + nx * w, e[1] + ny * w), (e[0] - nx * w, e[1] - ny * w), (x0 - nx * w, y0 - ny * w)], (150, 186, 240)); p.line([(x0, y0), e], SNOW, w * .9); s.put(p); d = ImageDraw.Draw(s.im)
            for i in range(1, 9): k = i / 9; k < u and d.line((x0 + dx * k - 1, y0 + dy * k, x0 + dx * k + 1, y0 + dy * k), fill=VIO)
        else:
            r = random.Random(int(x0)); p = Pen()
            for i in range(8): k = (i + .5) / 8; X, Y = x0 + dx * k + r.uniform(-2, 2) * fall, y0 + dy * k + (4 + 16 * r.random()) * fall ** 1.6; z = 2.4 * (1 - fall * .8); p.poly([(X - z, Y), (X, Y - z), (X + z, Y), (X, Y + z)], SNOW if i % 2 else ICE)
            s.put(p)
    if f in (5, 6): p = Pen(); burst(p, 16, 16, 6 + 3 * (f == 6), ICE, 8); s.put(p)
    return finish(s)
def frost_shawl(f):                                      # two hands hold up a three-cornered shawl: the lace grows row by row (0-6), it swings with its fringes, and flakes away from the point up (12-15)
    s = scene("Unique", f, (70, 54, 120), (28, 18, 54), (16, 10)); g = (.2, .34, .5, .66, .82, .94, 1, 1, 1, 1, 1, 1, .84, .6, .4, .24)[f]; sw = 1.5 * sin(tau * s.t * 2); top = lambda v: 7 + 3.2 * (1 - v * v); H = 19.5; X = lambda v, u: 16 + 12.6 * v * (1 - u * .92) + sw * u * u; Y = lambda v, u: top(v) + (H - 3.2 * (1 - v * v)) * u
    lim = lambda v: min(1, g * 1.02); p = Pen()
    if g == 1: [p.line([(X(v, 0) * 0 + 16 + 12.6 * v + sw * (1 - abs(v)) ** 2, 7 + H * (1 - abs(v)) * .96), (16 + 12.9 * v + sw * 1.4 * (1 - abs(v)), 11.4 + H * (1 - abs(v)) * .9)], (150, 190, 244), 1) for v in (-.94, -.76, -.58, -.4, -.22, 0, .22, .4, .58, .76, .94)]; s.put(p, False); p = Pen()
    n = 16; vs = [-1 + 2 * i / n for i in range(n + 1)]; p.poly([(X(v, 0), Y(v, 0)) for v in vs] + [(X(v, lim(v)), Y(v, lim(v))) for v in vs[::-1]], SNOW); s.put(p); q = s.im.load()
    for j in range(6):                                   # the lace: rows of diamond holes, a violet band of flowers in the third row
        u = .1 + j * .155
        if u + .06 > g: break
        m = 6 - j
        for i in range(m):
            v = 0 if m == 1 else -.8 + 1.6 * i / (m - 1); x, y = round(X(v, u)), round(Y(v, u)) + 1; c = (178, 128, 240) if j in (1, 3) else (112, 100, 186)
            for a, b in ((0, 0), (1, 0), (0, 1), (1, 1)) if j % 2 == 0 else ((0, 0), (-1, 0), (1, 0), (0, -1), (0, 1)):
                if 3 < x + a < 28 and y + b < 28: q[x + a, y + b] = (W if (a, b) == (0, 0) and j % 2 else c) + (255,)
    if f > 11: [s.e.point((int(6 + (i * 5.7) % 20), int(8 + H * g + (i * 3.1 + f * 2) % 8)), fill=(230, 236, 255)) for i in range(12)]
    for sx in (-1, 1): p = Pen(); p.limb([(16 + sx * 13.4, 3), (16 + sx * 12.6, 5)], VIO, 4); p.oval(16 + sx * 11.6, 7, 2.2, (236, 206, 204)); s.put(p)
    return finish(s)
def skaters_figure(f):                                   # pale ice from above; they glide a figure of eight, the skate line sharp and dark behind them
    s = scene("Unique", f, (204, 228, 248), (128, 156, 218), (13, 11), 0); q = lambda u: (16 + 8.6 * sin(tau * u), 21.4 + 4.6 * sin(2 * tau * u)); d = ImageDraw.Draw(s.im)
    for a, b in (((5, 9), (9, 6)), ((21, 8), (27, 4)), ((24, 11), (27, 9)), ((4, 24), (7, 27))): d.line(a + b, fill=(236, 246, 255))
    m = 32; pts = [q(s.t - i / m) for i in range(m + 1)]
    for i in range(m, 0, -1): p = Pen(); p.line([pts[i], pts[i - 1]], mix((64, 74, 160), (150, 176, 228), max(0, i / m * 1.5 - .5)), 2.2); s.put(p, False)
    x, y = q(s.t); v = cos(tau * s.t); r = random.Random(f); p = Pen(); [p.oval(x - 5 * v * (.7 + i * .4), y + 1 - r.uniform(0, 3), 1.7 - .3 * i, W) for i in range(3)]; s.put(p, False)
    A = ["..W.W.W....", "..WWWWW....", ".LHHHHHD...", "LHHSSSSD...", "HHHESSED...", "DHHSSSs..SS", ".DHFFFFFFFS", "DHFFGFFff..", "D.FFVFFf...", "..FVVVFf...", ".FFVVVVFf..", ".FFVVVVFFf."]; A = [v_[::-1] for v_ in A] if v < 0 else A; k = round(v * 1.2)
    px(s.im, A, round(x) - 5, round(y) - 11, {"W": W, "L": (220, 240, 250), "H": HAIR, "D": (96, 134, 166), "S": (236, 206, 204), "s": (196, 156, 170), "E": (110, 60, 210), "F": SNOW, "f": (196, 190, 226), "G": GILT, "V": VIO}); return finish(s)
def warp_and_weft(f):                                    # upright threads shoot up (0-3), cross threads run through them from both sides (3-8), the bright cloth stands whole (9), then it is torn from top to bottom
    s = scene("Unique", f, cloth=0); d = ImageDraw.Draw(s.im); xs = [5, 8, 11, 14, 17, 20, 23, 26]; ys = [5, 8, 11, 14, 17, 20, 23, 26]; tear = max(0, f - 9)
    for i, x in enumerate(xs):
        h = 24 * ease(span(f + 1, i % 3 * .6, 2.2 + i % 3 * .6)) if f < 10 else 24; dx = 0
        for y in range(28 - int(h), 29): g = max(0, tear * 1.35 - (y - 4) / 7) if tear else 0; dx = (1 if x > 15.5 else -1) * min(12, g * 2.6); X = x + dx; 3 < X < 27 and d.line((X, y, X + 1, y), fill=mix((178, 190, 250), W, .4 * (i % 2)))
    for j, y in enumerate(ys):
        k = ease(span(f, 2 + j * .6, 4.6 + j * .6)) if f < 10 else 1; g = max(0, tear * 1.35 - (y - 4) / 7) if tear else 0; o = min(12, g * 2.6)
        for i, x in enumerate(range(4, 28)):
            t = i / 23 if j % 2 == 0 else 1 - i / 23
            if t > k: continue
            over = ((x - 4) // 3 + j) % 2; X = x + (o if x > 15 else -o)
            if 3 < X < 28 and (over or (x - 5) % 3 > 1): d.point((X, y), fill=(118, 92, 214)); d.point((X, y + 1), fill=(96, 72, 186))
        if f < 9 and 0 < k < 1: hx = 4 + 23 * (k if j % 2 == 0 else 1 - k); s.e.ellipse((hx - 1, y - 1, hx + 1, y + 1), fill=(160, 190, 255))
    if f == 9: s.e.rectangle((4, 4, 27, 27), fill=(60, 60, 80))
    if 10 <= f <= 14: Y = min(27, 4 + (f - 9) * 5.2); p = Pen(); burst(p, 16, Y, 5, ICE, 7, f); s.put(p)
    if f == 15: s.im = Image.blend(s.im, scene("Unique", f, cloth=0).im, .5)
    return finish(s)
def winters_weave(f):                                    # the loom as wide as a house: its arms are drawn one after another (0-5), threads run round them like a web (6-9), it flashes and breaks softly
    s = scene("Unique", f, (96, 92, 170), (26, 18, 52)); arms = (.6, 1.6, 2.8, 4, 5.2, 6)[f] if f < 6 else 6; web = (.34, .67, 1)[f - 6] if 6 <= f < 9 else f >= 9; u = max(0, (f - 11) / 4)
    if f in (9, 10): p = Pen(); p.poly([(16 + sin(i * pi / 3) * 12.4, 16 - cos(i * pi / 3) * 12.4) for i in range(6)], (112, 96, 196)); s.put(p, False)
    if f < 12: p = Pen(); flake(p, 16, 16, 12.4, 0, arms, web, 1.25); s.put(p)
    else:
        r = random.Random(8); p = Pen()
        for i in range(6):
            a = i * pi / 3; R = 2 + 7 * u; P = at(16 + sin(a) * R, 16 - cos(a) * R + 9 * u * u, pi - a + (i % 2 - .5) * u * 1.4); z = 1 - .55 * u; p.poly([P(-3 * z), P(3 * z, -2 * z), P(8.4 * z), P(3 * z, 2 * z)], SNOW if i % 2 else ICE); X, Y = 16 + sin(a + .5) * (6 + 8 * u), 16 - cos(a + .5) * (6 + 8 * u) + 8 * u * u; p.poly([(X - 1.7 * z, Y), (X, Y - 1.7 * z), (X + 1.7 * z, Y), (X, Y + 1.7 * z)], (160, 130, 240))
        s.put(p)
    if f >= 9 and f < 12: [small_star(s.im, 16 + sin(a) * 9, 16.4 - cos(a) * 9, (190, 160, 255), 5) for a in (pi / 6, pi / 6 + tau / 3, pi / 6 + 2 * tau / 3)]
    if f == 11: s.e.ellipse((6, 6, 26, 26), fill=(90, 90, 120))
    return finish(s)


ICONS = [("frostweaver_running_stitch", "Running Stitch", "Extra", "Attack. A needle of ice sews its way across with big even stitches.", running_stitch),
         ("frostweaver_first_snow_fur", "First-Snow Fur", "Extra", "Passive. The thick white mantle with the gold brooch: resistance.", first_snow_fur),
         ("frostweaver_the_patient_loom", "The Patient Loom", "Unique", "They watch the snow star turn on its threads. Wakes five passives and holds six attacks.", patient_loom),
         ("frostweaver_snow_globe", "Snow Globe", "Unique", "Attack. A glass globe with a house and firs is tipped, and the snow whirls up.", snow_globe),
         ("frostweaver_cross_stitch", "Cross-Stitch", "Unique", "Attack. Two bands of ice thread cross over a foe and are pulled tight.", cross_stitch),
         ("frostweaver_frost_shawl", "Frost Shawl", "Unique", "Attack. A shawl of frost lace grows row by row and swings.", frost_shawl),
         ("frostweaver_skaters_figure", "Skater's Figure", "Unique", "Attack. They glide a figure of eight over pale ice.", skaters_figure),
         ("frostweaver_warp_and_weft", "Warp and Weft", "Unique", "Attack. A standing cloth of ice is woven, then torn from top to bottom.", warp_and_weft),
         ("frostweaver_winters_weave", "Winter's Weave", "Unique", "Attack, the big one. A snowflake as wide as a house is drawn arm by arm and webbed.", winters_weave)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Frostweaver icons (scripted pixel art, preview only)", steps=(1, 5, 9, 12))
