"""Heavenpiercer icons, built on the shared kit (scripted pixel art, preview only). usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
from icon_kit import *
SKY, GILT, UMBER, CREAM, RED, WINE = (104, 172, 255), (246, 178, 50), (176, 102, 28), (255, 246, 208), (212, 40, 56), (126, 18, 40)
SKIN, COAT, NIGHT, ICE = (198, 128, 82), (238, 234, 244), (44, 32, 48), (150, 222, 255)
# their look (heavenpiercer/look_details.png): dark skin, crimson hair in a high ponytail, gold tie, gold diamond on the brow, gold eyes, mantle of gold feathers, bare chest with a gold crack, white coat, gold wing bow with a red grip
icon_kit.HEADS["archer"] = ["...LHHHHHH..", ".LLHHHHHHHD.", "LLHHLHHHLHHD", "LHHDHSTSHDHD", "LHHDSTTTSDHD", "HHSDDSTSDDHD", "HDSWBSSSWBHD", "HDSWBSSSWBHD", "HDSSSSSSSsHD", "HD.SSMMSs.HD", "H...SSSs...D"]
ARCHER = Look(skin=SKIN, hair=RED, eye=(255, 176, 20), top=COAT, leg=(58, 44, 60), trim=GILT, boot=UMBER, front="archer")


def scene(kind, f=0, inner=(58, 116, 206), outer=(12, 24, 84), mid=(16, 14)):    # open sky by day: no other family has it, and red and gold stand out on it
    s = Scene(kind, SKY, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(inner, outer, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / 17) + (255,)
    return s
def finish(s):                                           # gold corners on the sky-blue rim
    im = s.done(); d = ImageDraw.Draw(im)
    if s.kind != "Ultimate":
        for sx in (0, 1):
            for sy in (0, 1):
                for a, b, c in ((1, 1, CREAM), (2, 1, GILT), (3, 1, GILT), (4, 1, GILT), (1, 2, GILT), (1, 3, GILT), (1, 4, GILT), (2, 2, UMBER)): d.point((31 - a if sx else a, 31 - b if sy else b), fill=c)
    return im
def feather(p, x, y, a, ln, w=2.4, c=GILT, tip=CREAM, quill=False):    # root at (x, y), points along a: lit half, dark half, pale tip
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + dx * v * ln + dy * u * w, y + dy * v * ln - dx * u * w); lo, hi = (1, -1) if dy * .5 - dx * .8 > 0 else (-1, 1)
    for u, col, t in ((hi, c, tip), (lo, mix(c, UMBER, .75), mix(tip, c, .5))):
        p.poly([at(0, .25 * u), at(.45, .5 * u), at(.8, .5 * u), at(1), at(0)], col); p.poly([at(.72, .5 * u), at(.8, .5 * u), at(1), at(.72)], t)
    if quill: p.line([at(-.14), at(.7)], CREAM, .7)
def plume(p, root, mid, tip, w=3, c=GILT, end=CREAM, sep=.55):     # one feather of a wing, bent through mid. Wings share one Pen: a brown edge parts the feathers, only the wing gets the black outline
    B = lambda u, m=mid, t=tip: tuple((1 - u) ** 2 * root[i] + 2 * u * (1 - u) * m[i] + u * u * t[i] for i in (0, 1)); us = (0, .2, .4, .6, .78, .9, 1); H = (.3, .42, .5, .52, .5, .36, 0)
    def side(k, o=0, us_=range(7)):
        out = []
        for j in us_: a, b = B(max(0, us[j] - .05)), B(min(1, us[j] + .05)); L = hypot(b[0] - a[0], b[1] - a[1]) or 1; n = ((a[1] - b[1]) / L, (b[0] - a[0]) / L); q = B(us[j]); h = (H[j] * w + o) * k; out.append((q[0] + n[0] * h, q[1] + n[1] * h))
        return out
    mids = [B(u) for u in us]; l, r = side(1), side(-1); up = l if sum(y * 1 + x * .5 for x, y in l) < sum(y * 1 + x * .5 for x, y in r) else r; lo = r if up is l else l
    p.poly(side(1, sep) + side(-1, sep)[::-1], (92, 44, 26)); p.poly(up + mids[::-1], c); p.poly(lo + mids[::-1], mix(c, UMBER, .75)); p.poly(up[4:] + mids[4:][::-1], end); p.poly(lo[4:] + mids[4:][::-1], mix(end, c, .5))
def ray(x, y, a, ln): return (x, y), (x + sin(a) * ln * .5, y + cos(a) * ln * .5), (x + sin(a) * ln, y + cos(a) * ln)
class Lay:                                               # the same put(), on a loose layer
    def __init__(s): s.im = Image.new("RGBA", (32, 32))
    def put(s, p, outline=True): s.im.alpha_composite(shrink(p.im, outline))
def arrow(p, x, y, a, ln, w=1.5, head=5, hw=2.3, vane=True):    # arrow of white light, point at (x, y)
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + dx * v + dy * u, y + dy * v - dx * u)
    p.line([at(-ln), at(-head * .7)], W, w); p.poly([at(0), at(-head * .72, hw), at(-head)], (255, 226, 130)); p.poly([at(0), at(-head * .72, -hw), at(-head)], W)
    if vane: [p.poly([at(-ln + 4.4), at(-ln + 2.4, u), at(-ln - 1.2, u), at(-ln + .6)], c) for u, c in ((-hw, CREAM), (hw, GILT))]
def bow(s, x, y, a, k=1, nock=None, glow=0):     # First Feather: grip at (x, y), shoots along a. Two wings for limbs, red grip, white string. nock = how far the string is pulled
    dx, dy = sin(a), cos(a); at = lambda v, u=0: (x + (dx * v + dy * u) * k, y + (dy * v - dx * u) * k); q = [at(1 - 5.6 * abs(i / 8) ** 2, i * 1.02) for i in range(-8, 9)]
    p = Pen(); pull = at(-4.6 - (nock or 0)); p.line([q[0], pull, q[-1]], W, max(.9, .5 * k)); s.put(p, k > 1.2); c = mix(GILT, CREAM, glow)
    p = Pen()
    for sg in (-1, 1):
        for i, v, ln, o in ((7.8, -4.6, 3.6, -1.8), (6.2, -2.4, 3.8, .3), (4.6, -.6, 3.4, 1.9), (3.2, .4, 2.2, 2.8)): b = at(v, sg * i); e = at(v + o, sg * (i + ln)); plume(p, b, ((b[0] + e[0]) / 2, (b[1] + e[1]) / 2), e, 2.4 * k, c)
    s.put(p); p = Pen(); p.line(q[1:-1], UMBER, 1.9 * k); p.line(q[1:-1], c, 1 * k); p.line([at(1, -1.7), at(1, 1.7)], RED, 1.9 * k); [p.oval(*at(.9, u), 1 * k, CREAM) for u in (-2.5, 2.5)]; s.put(p)
    return pull
def tail(p, x, y, w=0, k=1):                             # the high ponytail: up from the tie, over, and down behind
    for pts, c, b in (([(0, -1), (-3, -4), (-6.6, -2.6), (-8.2 + w, 3), (-8 + w, 9)], dim(RED, .4), 3.8), ([(0, -1.4), (-3, -4.4), (-6.2, -3), (-7.6 + w, 2), (-7.8 + w, 6.4)], RED, 2.6), ([(-1, -2.4), (-3.4, -5), (-6, -3.8), (-7.6 + w * .5, .6)], lit(RED, .35), 1.1), ([(1.4, -1), (3.4, -3.6)], RED, 1.6)): p.line([(x + a * k, y + q * k) for a, q in pts], c, b * k)
def archer(s, x, y, blow=0, fx=None, **k):               # behind them: the ponytail and white coat tails; in front: feather mantle, chest with the crack
    g = k.get("lean", 0); hx, top, t = x + g, y - 20, s.t; lay = Lay(); p = Pen(); w = .6 * sin(tau * t)
    p.poly([(x - 2.6, y - 6), (x + 2.8, y - 6), (x + 4.6 + w, y - .6), (x + 1.2 + w, y - 1.4), (x - 1.4 + w, y - 1.4), (x - 5 + w, y - .6)], COAT); p.poly([(x - 1, y - 6), (x + 1.6, y - 6), (x + 1.8 + w, y - .4), (x - 1.4 + w, y - .4)], RED); lay.put(p); p = Pen()
    tail(p, hx, top, w); lay.put(p); p = Pen(); p.rect(round(hx) - 1, round(top) - 2, round(hx) + 2, round(top) + .6, GILT); p.rect(round(hx) - 1, round(top) - 2, round(hx) + 1, round(top) - 1, CREAM); lay.put(p)
    body, h = figure(ARCHER, x, y, t, **k); lay.im.alpha_composite(body); X, Y = round(x + g * .5), round(y - 9); N = {"S": SKIN, "s": dim(SKIN, .3), "K": NIGHT, "G": GILT, "C": CREAM, "B": ICE, "g": UMBER}
    px(lay.im, ["KSGs", "SKCG", "SGCs", "sCGs", "GCBG"], X - 2, Y, N, False)
    for sx, col in ((-1, GILT), (1, mix(GILT, UMBER, .35))):
        p = Pen(); [feather(p, X + sx * 2.2, Y - .4, sx * b, 4.4, 2, col) for b in (.35, .8, 1.25)]; lay.put(p)
    if fx: lay.im = fx(lay.im)
    s.paste(lay.im); return h
def cloud(im, x, y, big=True, c=((250, 252, 255), (186, 214, 246), (122, 164, 224))):    # blocky cloud, flat below
    px(im, ["...ww.....", ".wwwwww.w.", "wwwwwwwwww", "sswwsswwss", ".dsssdssd."] if big else ["..ww..", "wwwwww", "ssdsss"], x, y, dict(zip("wsd", c)), False)
EAGLE = {"up": ["...........CG.", ".........CGGg.", "........CGGgCG", ".......CGGgGGg", "..WWW..GGgGGgC", ".WWWWWGGgGGgC.", "ooRWWWGGGgGGg.", "oWWWWGGGGGgC..", ".o.WWbGGGgb...", "...WbbbGbbbWW.", "....bbbbbbWWWW", ".....bbbb..WW.", ".....o.o......"],
         "mid": ["..WWW..........", ".WWWWWbGGGGGGC.", "ooRWWWGGGgggGGC", "oWWWWGGGGGGGgC.", ".o.WWbGGGgggC..", "...Wbbbbbbb....", "....bbbbbWWWW..", ".........WWW..."],
         "down": ["..WWW.........", ".WWWWW........", "ooRWWWbbb.....", "oWWWWGGGbbWW..", ".o.WGGGGGbWWWW", "...bGGgGGgWW..", "....GgGGgGg...", ".....gGGgGgC..", "......GgGGgC..", ".......GgCgC..", "........C.C..."],
         "rest": ["..WWW........", ".WWWWW.......", "ooRWWWb......", "oWWWWGGb.....", ".o.WWGGGb....", "...WbGgGGb...", "....bGGgGGb..", "....bbGGgGg..", ".....bbGGgGC.", "......bbbWgC.", ".....o.o.WW..", ".........WW.."]}
def eagle(im, x, y, pose): px(im, EAGLE[pose], x, y + (0 if pose == "up" else 2 if pose == "rest" else 4), {"W": W, "R": RED, "o": (255, 150, 30), "G": GILT, "g": UMBER, "C": CREAM, "b": (138, 74, 34)})      # from the side; the head stays in the same place in all but the resting pose


# ---------------------------------------------------------------- Extra: still
def white_shaft(f):                                      # one long white arrow through the chests of two foes in a row; gold collars break open on the shaft
    s = scene("Extra", mid=(20, 19)); Y = 19.5
    for x, c in ((20.4, (150, 48, 84)), (10.6, (212, 70, 78))): s.paste(foe(x, 27.6, c, arms=()))
    def collar(x, r, front):
        p = Pen(); q = [(x + (1 if front else -1) * sin(pi * i / 12) * r * .5, Y - cos(pi * i / 12) * r) for i in range(13)]; p.line(q, GILT if front else UMBER, 1.7); front and p.line(q[2:7], CREAM, .8); s.put(p)
    C = ((5, 5), (15.2, 6)); [collar(*c, 0) for c in C]; p = Pen(); p.rect(0, Y - 1.5, 24, Y + 1.5, W); p.rect(0, Y + .5, 24, Y + 1.5, (176, 206, 255)); p.poly([(28.6, Y), (21, Y - 5.6), (22.6, Y)], W); p.poly([(28.6, Y), (21, Y + 5.6), (22.6, Y)], (255, 214, 104)); s.put(p); [collar(*c, 1) for c in C]
    for q in ((8, 7, 5), (5, 9, 3)): ImageDraw.Draw(s.im).line((q[0] - q[2] // 2, q[1] - 2, q[0] + q[2], q[1] - 2), fill=(170, 206, 255))
    return finish(s)


def covey_of_quills(f):                                  # five thick gold quills leave their fist (low left) together and spread over the sky, the nearest one is the longest
    s = scene("Extra", mid=(10, 20))
    for i in (0, 4, 1, 3, 2):
        j = i - 2; b = pi * .75 - j * .42; r0, ln = (6.4, 7.4, 8.6, 7.4, 6.4)[i], (13.4, 13.4, 17, 13.4, 13.4)[i]; O = (7 + sin(b) * r0, 24.6 + cos(b) * r0); at = lambda v, u=0: (O[0] + sin(b) * v + cos(b) * u, O[1] + cos(b) * v - sin(b) * u); p = Pen(); plume(p, *ray(*O, b, ln), 4.6, sep=0); p.line([at(-1.4), at(ln * .72)], CREAM if j else W, .8)
        for v, u in ((.5, 2.1), (.36, -1.8)): p.d.polygon([(X * 8, Y * 8) for X, Y in (at(ln * v, u * 1.5), at(ln * v + 1.3, u * 1.5), at(ln * v - 1.2, u * .3))], fill=(0, 0, 0, 0))      # nicks in the vane
        s.put(p)
    p = Pen(); p.limb([(1, 30.6), (6.4, 25.4)], NIGHT, 5); p.line([(3.6, 25), (7, 28.4)], GILT, 1.6); s.put(p); px(s.im, [".LSLS.", "LSsSsS", "SSsSsS", "LSSSSs", ".SSss."], 6, 21, {"L": lit(SKIN, .4), "S": SKIN, "s": dim(SKIN, .3)})
    return finish(s)


def updraft_vault(f):                                    # only the leap itself: their boots off the ground, a great wing sprung open at the heel, and a ring of dust pushed away below
    s = scene("Extra", mid=(14, 16)); p = Pen(); ring(p, 16.5, 26, 10.6, 1.8, (214, 232, 255), 1.5); s.put(p); [cloud(s.im, x, y, False) for x, y in ((4, 24), (23, 24))]
    p = Pen(); p.poly([(19, 2), (27, 2), (28.6, 12.6), (25.6, 10.6), (23.4, 13), (20, 9)], COAT); p.poly([(19, 2), (22, 2), (23.6, 13), (20, 10)], RED); s.put(p)
    p = Pen(); p.limb([(22, 3), (23.4, 10), (22.6, 14)], dim((92, 70, 96), .3), 4); p.poly([(20.6, 13), (25, 13), (24.8, 17), (28.6, 18.6), (28.6, 20.4), (21, 20.4)], (118, 62, 32)); p.rect(20.4, 12.6, 25.2, 14, UMBER); s.put(p)
    p = Pen()
    for b, ln in ((3.0, 9), (2.66, 13), (2.32, 14.4), (1.98, 13), (1.64, 10)): plume(p, *ray(15.4, 19.4, -b, ln), 4.4)
    s.put(p); p = Pen(); p.limb([(18, 2), (17.4, 8), (17.6, 13)], (92, 70, 96), 5); s.put(p)
    p = Pen(); p.poly([(14.8, 12), (20.6, 12), (20.4, 18.6), (25.6, 20.6), (25.6, 23.4), (14.6, 23.4)], (168, 94, 40)); p.poly([(14.8, 12), (16.6, 12), (16.4, 22), (14.6, 22)], (222, 146, 72)); p.rect(14.6, 22.4, 25.8, 23.6, (92, 44, 26)); p.rect(14.2, 11.4, 21.2, 13.4, GILT); p.rect(14.2, 11.4, 18, 12.2, CREAM); p.rect(14.6, 17.6, 20.4, 18.8, GILT); s.put(p); px(s.im, [".I.", "IWI", ".I."], 16, 14, {"I": ICE, "W": W}, False)
    return finish(s)


def pinion_screen(f):                                    # two great wings shut like a gate in front of them: three rows of thick feather plates, each over the one below; a blow knocks one plate out
    s = scene("Extra", mid=(16, 12)); p = Pen(); tail(p, 16, 7.6, 0, .9); s.put(p); archer(s, 16, 27.4)
    for y, x1 in ((25.4, .5), (19.6, 5), (13, 6.8)):       # (lower edge of the row, how near its tips come to the middle)
        for sx in (1, -1):
            if (y, sx) == (19.6, 1): continue
            c = GILT if sx < 0 else mix(GILT, UMBER, .3); X = lambda q: [(16 + sx * a, b) for a, b in q]; p = Pen()
            p.poly(X([(14, y - 6), (x1 + 4, y - 4), (x1, y + .6), (x1 + .6, y + 2.6), (14, y + 1.4)]), c); p.poly(X([(x1 + 1.8, y - 1.6), (x1, y + .6), (x1 + .6, y + 2.6), (x1 + 2.6, y + 2.4)]), CREAM); p.poly(X([(14, y - .6), (x1 + 2.4, y + .6), (x1 + 2.6, y + 2.4), (14, y + 1.4)]), UMBER); p.line(X([(13, y - 4.8), (x1 + 4.4, y - 3)]), lit(c, .45), .9); s.put(p)
    p = Pen(); burst(p, 23.6, 18, 5, (255, 110, 50), 8); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Unique: 16 frames
def high_air(f):                                         # the eagle comes in from the right, lands on the raised fist with open wings, rests, leaves behind their back and comes round again; the clouds run under them
    s = scene("Unique", f, mid=(20, 11)); [cloud(s.im, (x - f * 2) % 32 + q, 22, c=((160, 198, 246), (112, 158, 226), (80, 126, 204))) for x in (2, 18) for q in (-32, 0)]
    x, y = ((22, 1), (18, 2), (15, 3), (14, 4), (14, 5), (14, 4), (14, 4), (14, 4), (14, 4), (14, 4), (14, 5), (12, 2), (5, 1), (-4, 0), (40, 0), (26, 0))[f]
    pose = "mid down up up up up up rest rest rest up down up mid down down".split()[f]; on = 3 <= f <= 10; bob = f == 4 or f == 10
    on or eagle(s.im, x, y, pose); archer(s, 9, 31, arms=(-.35, 1.2), front=(), legs=(-.25, .3), eyes=W if 4 <= f <= 6 else None); on and eagle(s.im, x, y, pose)
    lift = 0 if on else 1.4; p = Pen(); h = (19.8, 18.6 + bob + lift); p.limb([(12.6, 24.6), (16.4, 23.4), h], NIGHT, 2.8); p.line([(17.4, 20.6 + bob + lift), (19.4, 21.8 + bob + lift)], GILT, 1.2); p.oval(h[0] + .4, h[1] - .2, 1.7, SKIN); s.put(p)
    [cloud(s.im, (x - f * 4) % 32 + q, 25) for x in (4, 20) for q in (-32, 0)]
    return finish(s)


def unbroken_string(f):                                  # the wing bow itself: the string is drawn back, the arrow of light grows, it flies, and the string sings
    s = scene("Unique", f, mid=(17, 15.5)); d = 5 * ease(span(f, 0, 6)) if f < 8 else 0; hum = {8: -1.6, 9: 1.4, 10: -1.1, 11: .8, 12: -.4}.get(f, 0); gl = span(f, 3, 7) * .6 if f < 8 else {8: .8, 9: .4}.get(f, 0)
    if 8 <= f < 14:
        for i in range(3):
            v = f - 8 - i * 1.3
            if 0 <= v < 4.2: r = 3 + v * 2.6; p = Pen(); q = [(19 + r * .5, 15.5 - r), (19 + r, 15.5 - r * .5), (19 + r, 15.5 + r * .5), (19 + r * .5, 15.5 + r)]; p.line(q, mix(W, SKY, v / 5), 1.3); s.put(p, v < 2)
    pull = bow(s, 17, 15.5, pi / 2, 1.24, (d if f < 8 else hum) - .8, gl); hx = pull[0] if f < 8 else pull[0] - 0
    if f < 8: ln = 9 + 10.4 * ease(span(f, -1, 4)); p = Pen(); arrow(p, hx + ln, 15.5, pi / 2, ln, 1.8, 5.4, 3, False); f > 2 and [p.poly([(hx + 5, 15.5), (hx + 2.6, 15.5 + u), (hx - .6, 15.5 + u), (hx + 1.4, 15.5)], c) for u, c in ((-2.4, CREAM), (2.4, GILT))]; s.put(p)
    elif f == 8: p = Pen(); p.poly([(12, 15.5), (22, 13.6), (32, 13.4), (32, 17.6), (22, 17.4)], W); s.put(p)
    back = 5 * (1 - ease(span(f, 12, 16))) if f >= 8 else d; X = 9.6 - back * 1.05 + .4; p = Pen(); p.limb([(X - 9, 21), (X - 2.4, 16.8)], NIGHT, 3.4); p.line([(X - 4.4, 16.4), (X - 3, 19)], GILT, 1.2); s.put(p); p = Pen(); p.oval(X - .4, 15.8, 2, SKIN); p.oval(X - .9, 15.2, 1, lit(SKIN, .3)); s.put(p)
    return finish(s)


# ---------------------------------------------------------------- Ultimate: 16 frames
SCAR = [(16, 2.6), (18.8, 6.6), (23, 4.6), (23.4, 9), (27.6, 9.4), (25.4, 13.4), (29, 16), (25, 18.8), (27, 23), (22, 22.8), (20, 27), (17.4, 24.4), (15, 28.6), (12.8, 24), (8, 26), (8.4, 21.6), (4, 21), (7, 17), (2.8, 14.6), (7, 12), (5.4, 7.4), (10, 8), (11.4, 4)]
def eagle_front(s, x, y, k, spread, c=(255, 206, 92), tip=W):      # flies at us: spread 0 (wings folded back) .. 1 (wide)
    for sx in (-1, 1):
        p = Pen()
        for i in (4, 3, 2, 1, 0): plume(p, *ray(x + sx * 1.6 * k, y - .6 * k, sx * (pi / 2 - .75 + (4 - i) * (.24 + .1 * spread)), (9.6 + (4 - i) * 1.1) * k * (.55 + .45 * spread)), 4.2 * k, c, tip)
        s.put(p)
    p = Pen(); [plume(p, *ray(x, y + 1 * k, b, 10.6 * k), 3.2 * k, RED, (255, 140, 130)) for b in (-.4, .4, 0)]; s.put(p)
    p = Pen(); p.oval(x, y + 1.4 * k, 2.9 * k, mix(CREAM, GILT, .5), 4.2 * k); p.oval(x - .7 * k, y + 1 * k, 2 * k, W, 3.4 * k); s.put(p)
    if k > .75: px(s.im, ["..www..", ".wwwww.", "wRwowRw", "wwoooww", ".woOow.", "...O..."], x - 3, y - 6 * k, {"w": W, "R": RED, "o": GILT, "O": UMBER})
    else: px(s.im, [".www.", "wRoRw", ".wow."], x - 2, y - 4.6 * k, {"w": W, "R": RED, "o": GILT})
def breach(f):                                           # the night sky is a pane: it cracks, breaks open on bright day, the eagle of light comes through and bursts into feathers; the wound closes
    s = scene("Ultimate", f, (40, 38, 112), (14, 12, 46), (16, 15.5)); d = ImageDraw.Draw(s.im); d.polygon([(3, 3), (16, 3), (16, 15), (3, 20)], fill=(30, 34, 100)); d.polygon([(16, 15), (28, 9), (28, 28), (20, 28)], fill=(50, 36, 110)); d.polygon([(3, 20), (16, 15), (12, 28), (3, 28)], fill=(20, 18, 66))
    [d.point(q, fill=(200, 214, 255)) for q in ((6, 9), (11, 5), (24, 6), (26, 13), (6, 24), (25, 25), (21, 5), (8, 15))]
    o = pop(span(f, 4, 6.6)) * (1 - ease(span(f, 11.6, 15.4))); ln = span(f, 0, 4) if f < 5 else 1; sc = lambda k, m=1: [(16 + (x - 16) * k, 15.5 + (y - 15.5) * k * m) for x, y in SCAR]
    if o < .3:                                           # the crack: thin gold light along the points of the star to come
        p = Pen(); w = 1 if f < 5 else .9; L = .3 + .7 * ln if f < 5 else .3 + o
        for a, b in ((0, 8), (12, 8), (18, 7), (6, 7), (8, 6), (20, 6), (2, 5), (14, 5)):
            e = SCAR[a]; mx, my = 16 + (e[0] - 16) * .5 * L + (1.2 if a % 2 else -1.2), 15.5 + (e[1] - 15.5) * .5 * L; p.line([(16, 15.5), (mx, my), (16 + (e[0] - 16) * L, 15.5 + (e[1] - 15.5) * L)], GILT, 1.4 if a in (0, 12) else 1)
        p.line([(16, 15.5 - 7 * L), (15.2, 13), (16.6, 17), (16, 15.5 + 7 * L)], W, 1.3); s.put(p, False)
    if f in (12, 13, 14): p = Pen(); r = (6.4, 5, 3)[f - 12]; p.oval(16, 15.5, r, GILT); p.oval(16, 15.5, r - .9, (92, 176, 255)); p.oval(16, 15.5, r - 2.2, (150, 214, 255)); s.put(p)
    elif o > .05:
        p = Pen(); p.poly(sc(o * 1.12), GILT); p.poly(sc(o * 1.02), (92, 176, 255)); p.poly(sc(o * .72), (150, 214, 255)); s.put(p)
    if f == 4: p = Pen(); burst(p, 16, 15.5, 9, GILT, 8); s.put(p)
    if 5 <= f <= 11: g = pop(span(f, 4, 8)); spread = (0, .3, .75, 1, .7, .35, 1)[f - 5]; eagle_front(s, 16, 15.4, .45 + .37 * g, spread)
    if 5 <= f <= 10:
        u = span(f, 4, 10.5)
        for i, (a, c) in enumerate(((.8, (60, 70, 180)), (2.3, (96, 70, 176)), (4, (84, 90, 200)), (5.5, (70, 54, 150)))):
            r = 7 + 12 * u; x, y = 16 + sin(a) * r, 15.5 - cos(a) * r + 5 * u * u; z = 2.8 * (1 - .5 * u); b = a + u * 3; p = Pen(); q = [(x + sin(b + j * 2.1) * z, y + cos(b + j * 2.1) * z) for j in range(3)]; p.poly(q, c); p.line(q[:2], (170, 200, 255), .8); s.put(p)
    if 12 <= f <= 14:
        u = f - 12; r = 6.6 + u * 1.8
        for i in range(8): a = tau * i / 8 + u * .16; p = Pen(); feather(p, 16 + sin(a) * r, 15.5 + cos(a) * r, a, 6.4 - u * 1.4, 3 - u * .5); s.put(p)
    return finish(s)


def sun_eagle(f):                                        # the old eagle sits folded round its sun like an egg; the wings open, the sun blazes in its claws, the wings close
    s = scene("Ultimate", f, (150, 60, 70), (36, 16, 62), (16, 19)); o = ease(span(f, 2, 6.4)) * (1 - ease(span(f, 11, 15.4))); hot = ease(span(f, 5, 8)) * (1 - ease(span(f, 9.6, 12.6))); cy = 20.4
    r = 5.2 + 1.5 * hot; p = Pen()
    if o > .5:
        for i in range(12): a = tau * i / 12 + tau * s.t / 3; z = r + (3.4 + 4 * hot if i % 2 else 2 + hot) * o; p.poly([(16 + sin(a - .24) * r, cy + cos(a - .24) * r), (16 + sin(a) * z, cy + cos(a) * z), (16 + sin(a + .24) * r, cy + cos(a + .24) * r)], (255, 150, 40) if i % 2 else (255, 96, 40))
        s.put(p, False)
    p = Pen(); n = 10; rot = tau * s.t / n * 2
    for i in range(n):
        a, b = rot + tau * i / n, rot + tau * (i + 1) / n; m = (a + b) / 2; L = -sin(m) * .5 - cos(m) * -.0 + (-cos(m)) * .7; c = mix((255, 112, 30), (255, 214, 90), .5 + L * .6); p.poly([(16, cy), (16 + sin(a) * r, cy + cos(a) * r), (16 + sin(b) * r, cy + cos(b) * r)], c)
    p.oval(16, cy, r * .52, (255, 238, 150)); p.oval(16, cy, r * .3, W); s.put(p)
    def chest(): p = Pen(); p.oval(16, 12.6, 3.7, UMBER, 4.2); p.oval(15.5, 12.2, 2.9, GILT, 3.5); s.put(p); d = ImageDraw.Draw(s.im); [d.line((x, y, x, y + 1), fill=CREAM) for x, y in ((14, 12), (16, 13), (18, 12), (15, 15), (17, 15))]; [px(s.im, [".G.", "GGG", "G.G", "C.C"], 16 + v, cy - r - .8, {"G": GILT, "C": CREAM}) for v in (-5, 2)]      # both feet hold the sun
    o > .5 or chest()
    for sx in (-1, 1):                                   # wing: five long feathers; folded they bend round the sun, open they stand out to the sides
        p = Pen()
        for i in range(5):
            a = 1.02 + i * .33; R0 = (2.8, 11.4); L = 12.6 - abs(i - 1.6) * .5; q = (R0, (4.6 + 2.5 * i, 17 + .6 * i), (.6 + 1.9 * i, 28.4 - .9 * i)), (R0, (3.2 + sin(a) * L * .5, 11.4 + cos(a) * L * .5 - .8), (3.2 + sin(a) * L, 11.4 + cos(a) * L)); v = [(16 + sx * (m[0] + (n[0] - m[0]) * o), m[1] + (n[1] - m[1]) * o) for m, n in zip(*q)]
            plume(p, *v, 4.2, mix(GILT, (255, 214, 110), hot * .5))
        s.put(p)
    o > .5 and chest()
    if o < .1: d = ImageDraw.Draw(s.im); g = .5 + .5 * sin(tau * s.t * 2 + 1); d.line((15, 15, 15, 26), fill=mix((255, 110, 30), (255, 220, 110), g)); d.line((16, 14, 16, 27), fill=mix((255, 160, 60), (255, 236, 150), g))      # the sun shows through the seam
    y = 4.4 + (1 if .1 < o < .6 else 0)
    px(s.im, ["..gGLGg..", ".GGLLLGG.", "GKKGLGKKG", "GYYKoKYYG", ".GGooOGG.", "..GooOG..", "...oO....", "....O...."], 11, y, {"G": GILT, "g": mix(GILT, UMBER, .6), "L": CREAM, "K": (92, 34, 24), "Y": W if hot > .3 else (255, 70, 50), "o": W, "O": (206, 178, 140)})
    return finish(s)


ICONS = [("heavenpiercer_white_shaft", "White Shaft", "Extra", "One arrow of white light goes straight through every foe in a thin line.", white_shaft),
         ("heavenpiercer_covey_of_quills", "Covey of Quills", "Extra", "Five feather arrows leave together and each looks for a foe.", covey_of_quills),
         ("heavenpiercer_updraft_vault", "Updraft Vault", "Extra", "They leap backwards on a gust and land ready to shoot.", updraft_vault),
         ("heavenpiercer_pinion_screen", "Pinion Screen", "Extra", "Two great wings close in front of them and take the next blows.", pinion_screen),
         ("heavenpiercer_high_air", "Lord of the High Air", "Unique", "The eagle's side: sight, wind and wings. Wakes eight passives and holds seven attacks.", high_air),
         ("heavenpiercer_unbroken_string", "The Unbroken String", "Unique", "One bow, one string, no second try. Wakes five passives and holds five attacks.", unbroken_string),
         ("heavenpiercer_breach", "Heaven's Open Wound", "Ultimate", "They drew once and heaven broke. Two passives and three huge attacks.", breach),
         ("heavenpiercer_sun_eagle", "The Eagle That Carried the Sun", "Ultimate", "The old eagle of their bow wakes and fights beside them. Two passives and three huge attacks.", sun_eagle)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), "Heavenpiercer icons (scripted pixel art, preview only)", steps=(2, 5, 9, 12))
