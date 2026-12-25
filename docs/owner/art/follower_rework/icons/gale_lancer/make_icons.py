"""Gale Lancer skill icons (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
JADE, MINT, SCARF, SKY, SHAFT = (79, 208, 138), (150, 240, 196), (74, 150, 62), (40, 150, 158), (30, 122, 84)
LANCER = Look(skin=(238, 196, 164), hair=(168, 206, 172), eye=(20, 140, 80), top=(232, 236, 226), leg=(52, 54, 66), trim=GOLD, boot=(226, 228, 218), front="fringe", back="ponytail")


def lance(p, x, y, a, tail, tip, k=1):                    # Zephyr's Sigh: green shaft with a silver middle, gold wings, leaf blade; tip = distance hand to point
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); b = tip - 8 * k
    p.limb([at(-tail), at(b)], SHAFT, 1.5 * k); p.limb([at(-tail * .6), at(b * .62)], (214, 232, 224), 1.5 * k); p.oval(*at(-tail), .9 * k, GOLD)
    leaf = lambda s: [at(b, .5 * k * s), at(b + 2.4 * k, 2.2 * k * s), at(b + 4.6 * k, 1.8 * k * s), at(tip)]
    p.poly(leaf(1) + leaf(-1)[::-1], JADE); p.poly(leaf(1) + [at(b)], lit(MINT, .75)); p.line([at(b), at(tip - 1.6 * k)], W, .5 * k)
    for s in (-1, 1): p.poly([at(b - 1.4 * k), at(b + 1.4 * k, 2.9 * k * s), at(b + .6 * k)], GOLD if s > 0 else dim(GOLD, .25))
def feather(p, x, y, a, ln, w, c=JADE, veins=3):           # the shipped leaf: lit half, dark half, white quill and veins; quill foot at (x, y)
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, q=0: (x + d[0] * v * ln + n[0] * q * w, y + d[1] * v * ln + n[1] * q * w); prof = ((.1, .25), (.26, .85), (.48, 1), (.72, .84), (.9, .42)); up = 1 if n[1] < 0 else -1
    for q, k in ((up, c), (-up, dim(c, .3))): p.poly([at(0)] + [at(v, q * b) for v, b in prof] + [at(1)], k)
    p.poly([at(v, up * b) for v, b in prof] + [at(1)] + [at(v, up * b * .66) for v, b in prof[::-1]], lit(c, .55))
    for i in range(veins): v = .3 + .2 * i; [p.line([at(v), at(v + .13, .55 * q)], W if q == up else lit(c, .3), .8) for q in (-1, 1)]
    p.line([at(-.04), at(.86)], W, 1.1)
MINI = ["..LLHHH.", ".LLHHHHD", "LHHLHHHD", "TTTTTGTT", "HHDHSDHS", "HSWESSWE", "DSWESSWE", ".SSSMSs."]
def mini(x, y, t=0, arms=(-.4, .4), legs=(-.25, .25), lean=0, up=False, shut=False, talk=False):
    """16 high, head 8 wide, feet at (x, y), looks right: small enough to leave room for the power. Returns (layer, right hand)."""
    im = Image.new("RGBA", (32, 32)); hx = x + lean; put = lambda p: im.alpha_composite(shrink(p.im)); X, Y = round(hx), round(y); p = Pen(); H = LANCER.hair; wh, bk = LANCER.top, LANCER.leg
    if up: px(im, ["..H...h..", ".LH..hh..", ".LHH.hh.D", "..LHHhhDD", "...LHHhD.", "..LHHh...", "..LHh....", "..TTT...."], X - 4, Y - 24, {"H": H, "L": lit(H, .5), "h": dim(H, .18), "D": dim(H, .35), "T": GOLD})      # the falling wind pulls the ponytail up in an S that ends in three strands
    else: lock(p, X - 2, Y - 14, 9, 2, 1.8, dim(H, .15), t, 0, 5); lock(p, X - 2, Y - 7.4, 9.5, 1, 1.5, SCARF, t, 1)
    up or p.oval(X - 3.6, Y - 14.4, 1, GOLD); put(p); p = Pen()
    for i in (1, 0): q = legs[i]; u = x - 1.2 + 2.4 * i; e = (u + sin(q) * 2.6, y - 3.4 + cos(q) * 2.4); p.line([(u, y - 3.6), e], bk, 1.8); p.rect(e[0] - 1, e[1] - .3, e[0] + 1.4, e[1] + 1, wh if i == 0 else dim(wh, .3))
    def arm(i): q = arms[i]; u = (x * .3 + hx * .7) + (-2.2 if i == 0 else 2.2); h = (u + sin(q) * 3.8, y - 6.2 + cos(q) * 3.8); p.line([(u, y - 6.2), ((u + h[0]) / 2, (y - 6.2 + h[1]) / 2)], wh if i == 0 else dim(wh, .2), 1.8); p.oval(*h, 1.05, LANCER.skin); return h
    hand = arm(1); p.poly([(hx - 2.4, y - 7.4), (hx + 2.4, y - 7.4), (x + 2.3, y - 3), (x - 2.3, y - 3)], wh); p.poly([(hx + .9, y - 7.4), (hx + 2.4, y - 7.4), (x + 2.3, y - 3), (x + .8, y - 3)], dim(wh, .25)); p.rect(x - 2.4, y - 4.4, x + 2.4, y - 3.2, GOLD); arm(0); put(p)
    rows = [r if not (shut and j in (5, 6)) else ("HSSSSSSS" if j == 5 else "DSKKSSKK") for j, r in enumerate(MINI)]; rows = rows[:7] + [".SSMMSs."] if talk else rows
    px(im, rows, X - 4, Y - 16, {"H": H, "L": lit(H, .5), "D": dim(H, .35), "T": GOLD, "G": (90, 255, 176), "S": LANCER.skin, "s": dim(LANCER.skin, .25), "W": W, "E": (12, 120, 70), "K": (70, 44, 44), "M": (150, 50, 56)}); px(im, ["lSSSSSd"], X - 3, Y - 8, {"S": SCARF, "l": lit(SCARF), "d": dim(SCARF)}, False)
    return im, hand
def grip(s, h, r=1.1): p = Pen(); p.oval(*h, r, LANCER.skin); s.put(p)


SILVER, CYAN, PALE, FOE_RED = (216, 226, 230), (80, 220, 240), (206, 244, 222), (206, 74, 74)
def rim(im):                                              # one dark outline round a whole layer, so its parts stay joined
    a = np.asarray(im).copy(); m = np.pad(a[..., 3] > 0, 1); a[(m[:-2, 1:-1] | m[2:, 1:-1] | m[1:-1, :-2] | m[1:-1, 2:]) & ~m[1:-1, 1:-1]] = K + (255,); return Image.fromarray(a, "RGBA")
def spear(s, x, y, a, tail, tip, k=1, w=2):                    # Zephyr's Sigh as on the shipped icons: unbroken silver shaft, gold wings and butt, green leaf blade; (x, y) = hand
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); b = tip - 6.6 * k; p = Pen()
    p.line([at(-tail), at(b)], dim(SILVER, .35), w); p.line([(u - .15 * w, v - .2 * w) for u, v in (at(-tail), at(b))], W, .55 * w); p.oval(*at(-tail), 1.1, GOLD)
    L = lambda q: [at(b), at(b + 2.2 * k, 2.3 * k * q), at(tip)]
    p.poly(L(1) + L(-1), JADE); p.poly(L(1 if n[1] < 0 else -1), lit(MINT, .6)); p.line([at(b - .3, -1.6 * k), at(b - .3, 1.6 * k)], GOLD, 1); s.put(p)
def studs(im, kind):                                      # the shipped rank colours, back as corner studs: gold = Extra, cyan = Unique
    c = CYAN if kind == "Unique" else GOLD; q = ((1, 1), (2, 1), (1, 2), (3, 1), (1, 3), (2, 2)) if kind == "Unique" else ((1, 1), (2, 1), (1, 2), (3, 1), (1, 3))
    [im.putpixel((31 - x if sx else x, 31 - y if sy else y), lit(c, .5) if (x, y) == (1, 1) else c) for x, y in q for sx in (0, 1) for sy in (0, 1)]
    if kind == "Unique": [im.putpixel(v, c) for v in ((15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16))]
    return im
CODES = {"H": LANCER.hair, "L": lit(LANCER.hair, .5), "D": dim(LANCER.hair, .35), "T": GOLD, "G": (90, 255, 176), "S": LANCER.skin, "s": dim(LANCER.skin, .25), "W": W, "E": (12, 120, 70), "M": (150, 50, 56)}


def gust_thrust(f):                                       # still: side-on lunge, the spear one clean diagonal, a drill of wind wrapped round its blade and shooting into the corner
    s = Scene("Extra", JADE, 5, floor=(60, 130, 120), sky=SKY); A = pi * .75; hx, hy = 11, 18; r2 = .7071; at = lambda v, w=0: (hx + r2 * (v - w), hy - r2 * (v + w))      # v along the spear, w to its upper left side
    s.e.polygon([at(4, 5), at(10, 9), at(26, 5), at(26, -5), at(10, -9), at(4, -5)], fill=(8, 34, 32)); s.bake()
    p = Pen(); p.poly([(15.5, 9), (12.6, 5), (9, 3), (6, 3.1), (3, 5.4), (6, 4.8), (9, 5), (11.6, 7), (13, 10.6)], GOLD); s.put(p)      # gold and white arc: the wake that peels off the back of the thrust, gold over his head, white under the shaft
    p = Pen(); p.poly([at(10, 5), at(6.8, 4), at(5.8, 0), at(6, -4), at(3.4, -8.6), at(8, -6), at(9, -3), at(9, 3)], W); s.put(p); wh, bk = LANCER.top, LANCER.leg
    end = 22.4; prof = lambda v: 5.4 * max(0, (end - v) / (end - 8.6)) ** .85; U = [8.6 + i * .4 for i in range(35)]; p = Pen()      # the drill of wind: white with slanted mint turns, one point in the corner
    p.poly([at(u, prof(u)) for u in U] + [at(u, -prof(u)) for u in U[::-1]], W); p.poly([at(u, -.35 * prof(u)) for u in U] + [at(u, -prof(u)) for u in U[::-1]], lit(MINT, .6))
    for v in (9.6, 13.4, 17): g = lambda u: prof(max(u, 8.6)); p.poly([at(v, g(v)), at(v + 1.5, g(v + 1.5)), at(v + 3.9, -g(v + 3.9)), at(v + 2.2, -g(v + 2.2))], mix(MINT, JADE, .25))
    s.put(p); wind = s.im.copy()
    p = Pen(); p.line([(9.6, 22.4), (6.2, 25.4)], lit(bk, .1), 2.6); p.rect(3.4, 25.6, 6.8, 28, dim(wh, .25)); s.put(p); p = Pen(); p.line([(11.6, 22.6), (16.4, 22.4), (16.4, 25.6)], lit(bk, .22), 2.8); p.rect(15, 25.4, 19, 28, wh); s.put(p)      # back leg straight behind, front knee bent, two boots
    p = Pen(); lock(p, 6.4, 8, 5, 0, 1.6, dim(LANCER.hair, .15), .1, 0, 6); s.put(p)
    p = Pen(); p.poly([(6.4, 14.4), (13.6, 14.4), (14, 22), (6, 22), (5.4, 19)], wh); p.poly([(12.4, 17), (14, 17), (14, 22), (11.6, 22)], dim(wh, .25)); p.line([(12.6, 15.6), at(4.6)], wh, 2); p.rect(5, 20, 14, 21, GOLD); s.put(p)      # one white coat, one belt line
    px(s.im, ["..LLHHH.", ".LLHHHHD", "LHHLHHHD", "TTTTTGTT", "HHDHSDHS", "HSWESSWE", "DSWESSWE", ".SSMMMs."], 5, 6, CODES); px(s.im, ["lSSSSd"], 7, 14, {"S": SCARF, "l": lit(SCARF), "d": dim(SCARF)}, False)
    q = Scene("Extra", JADE); q.im = Image.new("RGBA", (32, 32)); spear(q, hx, hy, A, 6.6, 14.6, .9)
    for X in range(16, 32):                               # inside the wind the blade gets a green outline, so the drill stays one shape
        for Y in range(13): q.im.getpixel((X, Y)) == K + (255,) and wind.getpixel((X, Y)) != K + (255,) and q.im.putpixel((X, Y), dim(JADE, .72) + (255,))
    s.im.alpha_composite(q.im)
    for v in (4.6, -2.4): X, Y = at(v); px(s.im, ["aa", "ab"], X - 1, Y - 1, {"a": LANCER.skin, "b": dim(LANCER.skin, .25)}, False)      # both hands closed round the shaft
    return studs(s.done(), "Extra")


def featherfall(f):                                       # still: the leaf feathers of his shoulders open like a parasol; eyes closed, scarf and hair pulled up, he sinks past the clouds
    s = Scene("Extra", JADE, 5, sky=SKY); s.e.ellipse((5, 2, 26, 24), fill=(10, 34, 34)); s.bake()
    for x, y, r in ((4, 28, 3.6), (9, 29.6, 2.6), (28, 27.6, 3.6), (23, 29.6, 2.6)): p = Pen(); p.oval(x, y, r, (140, 178, 210), r * .8); p.oval(x - .5, y - .7, r * .75, (222, 238, 242), r * .5); s.put(p, False)
    for q in (-1, 1): p = Pen(); feather(p, 16 + 1.4 * q, 20.4, 2.36 * q, 18, 5); s.put(p)
    for q in (0, 1): px(s.im, [r[::-1] if q == 0 else r for r in ("......WW", "...WWWWG", ".WWWQQG.", "WQQQGG..", ".GG.....")], 21 if q else 3, 18, {"W": W, "Q": (112, 152, 146), "G": (186, 212, 204)})      # small white pair: tips up, quill line
    for x, y, h in ((4, 4, 4), (27, 4, 4), (8, 25, 3), (23, 25, 3)): px(s.im, ["w"] * h, x, y, {"w": (196, 240, 226)}, False)      # air rushing up past him
    lay, h = mini(16, 28.2, .1, up=True, arms=(-.75, .75), legs=(-.5, .15), shut=True); s.paste(lay); return studs(s.done(), "Extra")


HORSE = [".............W...", "...........mWWW..", "..........mMWWWW.", ".........mMWWKWWW", ".........mMWWWWWW", "........mMMWWWsWs", "........mMWWWW...", "tt......mMWWWW...", "tttWWWWWWWWWWWW..", "t.WWWWWWWWWWWWW..", "t.WWWWWWWWWWWWs..", "..WWWWWWWWWWWWs..", "..WWWssssssWWs..."]
LEGS = ((((5, 12), (4, 15), (3, 17)), ((12, 11), (14, 12), (14, 14)), ((2, 11), (2, 14), (0, 16)), ((11, 11), (12, 14), (14, 17))),        # stretched
        (((4, 12), (7, 14), (7, 15)), ((12, 12), (12, 13), (10, 15)), ((2, 11), (4, 15), (5, 18)), ((12, 12), (14, 14), (12, 17))))         # gathered
RIDER = ["..LLHH.", ".LHHHHD", "LHLHHHD", "TTTTGTT", "HDSHSDS", "HSWESWE", "DSWESWE", ".SSMMs."]
def steed(x, y, pose, white=0):                           # one pale horse of wind, tail to muzzle in one outline; (x, y) = its top left corner, 17 x 19
    im = Image.new("RGBA", (32, 32)); c, c2 = mix(PALE, W, white), mix((132, 204, 172), W, white); d = ImageDraw.Draw(im)
    for i, leg in enumerate(LEGS[pose]):
        q = [(x + a, y + b) for a, b in leg]; k = (dim(c2, .35), dim(c2, .35), c, c)[i]; [d.line([(a + o, b) for a, b in q], fill=k + (255,)) for o in (0, 1)]; a, b = q[-1]; d.rectangle((a, b + 1, a + 1, b + 1), fill=GOLD + (255,))
        if i == 1: im = rim(im); d = ImageDraw.Draw(im)
    px(im, HORSE, x, y, {"W": c, "s": c2, "m": mix(MINT, W, white), "M": mix(JADE, W, white), "t": mix(JADE, W, white), "K": K}, False); return rim(im)
def rider(s, x, y, t):                                    # sits on the horse whose corner is (x, y): own head and coat, leg over the flank
    p = Pen(); lock(p, x + 3, y - 1, 5, 1, 1.5, dim(LANCER.hair, .15), t, 0, 3); s.put(p)
    p = Pen(); p.poly([(x + 3.4, y + 3.8), (x + 8, y + 3.8), (x + 8, y + 9), (x + 3.4, y + 9)], LANCER.top); p.rect(x + 3, y + 7, x + 8, y + 8, GOLD); s.put(p)
    p = Pen(); p.line([(x + 6, y + 9.4), (x + 7.6, y + 12)], LANCER.leg, 1.8); p.rect(x + 6.8, y + 12.4, x + 9.6, y + 14, LANCER.top); s.put(p)
    px(s.im, RIDER, x + 2, y - 4, CODES); px(s.im, ["lSSSd"], x + 3, y + 4, {"S": SCARF, "l": lit(SCARF), "d": dim(SCARF)}, False)
SHADE = ["R......r", "RRRRRRRr", "RYRRYRRr", "RYRRYRRr", "RRRRRRRr", ".RRRRRr.", ".RRRRRr.", ".RR..rr.", ".RR..rr."]
BENT = [".R....R..", ".RRRRRRR.", ".RYRRYRRr", ".RYRRYRRr", ".RRRRRRRr", "...RRRRRr", "....RRRRr", "...RRRRr.", ".RRRRRr..", ".RR.rr..."]
TINY = ["R...r", "RRRRr", "YRYRr", "RRRRr", ".RRr.", ".R.r."]
LEAVES = (["....LLL", "..LLWLL", ".LLWGGG", ".LWGGG.", "WWGG..."], ["..LLL", ".LWGG", ".WGG.", "W...."])
def shade(s, x, y, rows=SHADE, turns=0, hurt=0):          # one plain foe, 8 x 9; turns = clean quarter turns to the right
    for _ in range(turns): rows = ["".join(r[i] for r in rows[::-1]) for i in range(len(rows[0]))]
    c = mix(FOE_RED, W, hurt); px(s.im, rows, x, y, {"R": c, "r": dim(c, .3), "Y": (255, 236, 120)})
def leaf(s, x, y, small, fx=0, fy=0):                     # a piece of the horse: green leaf, white quill
    rows = LEAVES[small][::-1 if fy else 1]; px(s.im, [r[::-1] if fx else r for r in rows], x, y, {"L": lit(MINT, .2), "G": JADE, "W": W})


def zephyr_lance(f):                                      # the wind circles his spear, becomes a steed, one charge throws the foe, then the steed breaks into leaves
    s = Scene("Unique", JADE, f, floor=(60, 130, 120), sky=SKY); done = lambda: studs(s.done(), "Unique")
    if f < 4 or f >= 13:                                  # on foot, the spear stands in its wind ring
        j = (f - 13) % 16; cx, cy, r, ry = 20, 15.6 - (0, 0, .5, .5, .5, 0, 0)[(f - 13) % 16], 7, 4.2; lift = (0, 0, 1, 1, 1, 0, -1)[j]
        if j == 6: s.e.ellipse((11, 7, 29, 25), fill=(20, 60, 46)); s.bake()
        def half(front):                                  # one tilted ring round the shaft: green half and gold half chase each other; the far side is behind the shaft, the near side in front, both clear of the blade
            for q, c in ((0, JADE), (pi, GOLD)):
                p = Pen(); run = [((cx + r * cos(b) * .97 - ry * sin(b) * .24, cy + r * cos(b) * .24 + ry * sin(b) * .97), sin(b) > 0) for b in (j * tau / 7 + q + i * .15 for i in range(18))]
                for (u, on), (v, on2) in zip(run, run[1:]): on == front and p.line([u, v], c if front else dim(c, .12), 1.9)
                for (u, on), (v, on2) in zip(run[3:-3], run[4:-2]): on == front and p.line([(u[0], u[1] - .4), (v[0], v[1] - .4)], lit(c, .6), .9)
                s.put(p)
        half(False)
        lay, h = mini(8.6, 28.2, s.t * 2, arms=(-.35, 1.35), legs=(-.3, .3), talk=j > 4); s.paste(lay)
        h = (15.6, 22.6 - lift * .6); a = pi - .4; spear(s, *h, a, 4.6, 20.4, 1); half(True); p = Pen(); p.line([(11.8, 22.4), h], LANCER.top, 1.7); s.put(p); grip(s, h, 1.3)
        p = Pen(); cut(p, 25, 25 - (0, .5, 1, 1.5, 1, .5, 0)[j], .5, 5, 1.9, (226, 240, 234), 1); s.put(p); return done()      # the small white shard
    g = f - 4
    for i in range(5): X = 30 - ((g * 6 + i * 11) % 36); Y = (6, 24, 11, 22, 15)[i]; g < 6 and s.e.line((X, Y, X + 5, Y), fill=(40, 90, 84))     # ground and air rush past
    s.bake()
    if g < 5:                                             # the charge
        x, y = ((6, 8), (5, 7), (3, 8), (3, 7), (3, 8))[g]; pose = (1, 0, 1, 0, 1)[g]
        if g in (2, 3): shade(s, 20, 19)
        if g == 4: shade(s, 19, 13, BENT)
        nag = steed(x, y, pose, .6 if g == 0 else 0); s.paste(nag); rider(s, x, y, s.t * 2)
        h = (x + 8, y + 7.6); a = pi / 2 - (.36 if g == 4 else 0); q = Scene("Unique", JADE); q.im = Image.new("RGBA", (32, 32)); spear(q, *h, a, 8, 14.6 if g < 4 else 11.4, .8, 1.3)
        for X in range(32):                               # over the horse the spear's outline is a soft shadow, so neck and chest stay joined
            for Y in range(32):
                if q.im.getpixel((X, Y)) == K + (255,) and nag.getpixel((X, Y))[1] > 90 and X > x + 8: q.im.putpixel((X, Y), (84, 150, 126, 255))
        s.im.alpha_composite(q.im); p = Pen(); p.line([(x + 6.4, y + 6), h], LANCER.top, 1.6); s.put(p); grip(s, h, 1.1)
        if g == 4: px(s.im, ["Y...Y", ".WWY.", "WWWWYY", ".WWY.", "Y...Y"], 20, 17, {"Y": (255, 222, 110), "W": W}, False)      # the burst sits only on the spear tip
        return done()
    v = g - 5                                             # 0..3: the foe flies off, the steed is leaves, he lands
    for q in (((4, 21, 0, 1), (12, 23, 0), (20, 21, 0, 1, 1)), ((4, 23, 0), (13, 24, 1, 0, 1), (20, 23, 0, 1)), ((21, 24, 1, 0, 1),), ())[v]: leaf(s, *q)
    if v < 3: shade(s, (18, 20, 22)[v], (4, 4, 4)[v], SHADE if v < 2 else TINY, v + 1, .15 if v == 0 else 0)
    else: px(s.im, [".w.", "www", ".w."], 24, 5, {"w": (255, 236, 160)}, False)
    x, y = ((9, 20.4), (9, 22.4), (8.6, 28.2), (8.6, 28.2))[v]; lay, h = mini(x, y, s.t * 2, arms=(-.9, 1.2), legs=((-.9, .5), (-.6, .4), (-.6, .6), (-.3, .3))[v], talk=v < 2); s.paste(lay)
    h = (x + 6, y - 5.4); spear(s, *h, (pi / 2, pi / 2, pi / 2 + .3, pi / 2 + .7)[v], (5, 5, 5, 5)[v], (10.6, 11.6, 12.4, 14)[v], .9); p = Pen(); p.line([(x + 2.6, y - 6), h], LANCER.top, 1.7); s.put(p); grip(s, h, 1.2)
    return done()


ICONS = [("gust_thrust", "Gust Thrust", "Extra", "One perfect lunge: a narrow gale runs down a line, hurts every foe in it and throws them back.", gust_thrust),
         ("featherfall_coat", "Featherfall Coat", "Extra", "While it is on, his wind feathers catch the air and he floats down gently from any height.", featherfall),
         ("zephyr_lance", "Zephyr Lance", "Unique", "The wind rides with him: speed, high jumps, strength, glowing foes, a slowing draft, and six spear moves.", zephyr_lance)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, len(fr), f"{moves(fr):.0%}" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Gale Lancer icons (scripted pixel art, preview only)", steps=(0, 5, 8, 10))
    show = (0, 3, 5, 7, 8, 10, 12); page = Image.open(os.path.join(out, "sheet.png")).convert("RGB"); big = Image.new("RGB", (page.width, page.height + 186), (20, 22, 32)); big.paste(page, (0, 0)); d = ImageDraw.Draw(big); y = page.height
    d.text((20, y), "Zephyr Lance: start, charge, hit, end (below: real sizes 32 and 16)", font=font(13), fill=W)      # the kit's sheet has room for four frames only
    for i, n in enumerate(show):
        fr = done[2][4][n]; x = 20 + i * 139; big.paste(fr.resize((128, 128), 0), (x, y + 22)); d.text((x, y + 158), f"frame {n}", font=font(12, False), fill=(190, 194, 206)); big.paste(fr, (x + 66, y + 152)); big.paste(fr.resize((16, 16), Image.BOX), (x + 106, y + 160))
    big.save(os.path.join(out, "sheet.png"), optimize=True)
