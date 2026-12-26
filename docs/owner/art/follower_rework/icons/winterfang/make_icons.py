"""Winterfang: twelve skill icons in her proposed new look (scripted pixel art, preview only). usage: python make_icons.py"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
import icon_kit
icon_kit.lit = lambda c, k=.45: icon_kit.mix(c, (240, 250, 255), k); icon_kit.W = (248, 252, 255)      # her light is cold: the kit's warm white turns ice green
from icon_kit import *
ICE, DEEP, PALE = (110, 224, 255), (46, 132, 224), (176, 232, 255)
FUR, FURD, NIGHT = (206, 220, 244), (120, 142, 192), (40, 62, 128)
SKIN, STRAP, SASH, STEEL2, PINK, RED = (222, 170, 134), (112, 72, 52), (44, 98, 206), (170, 186, 214), (226, 132, 152), (255, 74, 84)
SKY, MOON = (40, 84, 176), (214, 232, 255)
HAIR = {"L": (240, 246, 255), "H": FUR, "D": FURD, "W": W, "P": PINK, "S": SKIN, "s": (178, 122, 100), "B": (24, 84, 200), "b": (90, 214, 255), "K": (52, 58, 104), "M": (134, 52, 52), "t": ICE}
FACE = ["....LLLLHHHH....", "..LLLWWLHHHHHH..", ".LLLWWLHHLHHHHD.", ".LLWWLLHLLHHHHD.", "LLLWLLHLLHHHHHHD", "LLLLLHHLHHHDHHHD", "LLHDLHSLHHSDHHHD", "LLHSDHSSHSSSDHHD", "LHSSSSSSSSSSSSHD", "LHSKKKSSSSKKKSHD", "LHSWBBSSSSWBBSHD", "LHSWbbSSSSWbbSHD", "LHttSSSSSSSSSsHD", "LHDtSSSssSSSSDHD", "HHD.SSSMMSSS.DHD", "HHD..sSSSSs..DHD"]


def at_(x, y, a, k=1): d = (sin(a), cos(a)); n = (d[1], -d[0]); return lambda v, w=0: (x + (d[0] * v + n[0] * w) * k, y + (d[1] * v + n[1] * w) * k)


def rime(s, x, y, a, k=1, side=1, slim=1):                      # Rimefang: grip at (x, y), points along a; bellied honed edge on `side`, dark straight spine on the other
    q = at_(x, y, a, k); at = lambda v, w=0: q(v, w * side * slim); p = Pen()
    p.line([at(-2.2), at(1)], SASH, 1.5 * k); p.oval(*at(-2.8), 1 * k, ICE)
    p.poly([at(1.6, -1.5), at(8, -1.5), at(13.4, .4), at(9, 2.7), at(5, 2.9), at(1.6, 1.5)], (28, 86, 178)); p.poly([at(1.6, -.4), at(8, -.5), at(13.4, .4), at(9, 2.7), at(5, 2.9), at(1.6, 1.5)], ICE); p.poly([at(3, 1.4), at(8, 1.2), at(13.4, .4), at(9, 2.7), at(5, 2.9)], W)
    p.poly([at(.8, -2.4), at(2.6, -2.8), at(2, 0), at(2.6, 2.8), at(.8, 2.4)], STEEL2); s.put(p)


def mane(s, x, y, t=0, k=1, up=0): p = Pen(); [lock(p, x, y - 2 * k + i * 2.4 * k, (8.6 - i) * k, up, 2.3 * k, (FUR, FURD, dim(FURD, .3))[i], t, i, 4 * k) for i in (2, 1, 0)]; s.put(p)


SIDE = [".L....H.", "LPL..LPH", "LPLLLHPH", "LLWLLHLH", "LLLHSHSS", "LLHSBSSB", "LHHSbSSb", ".LHSSSSS", "..HsSMs."]
def strand(p, pts, w, c, tip=.3):                         # one tapering lock of hair or tail through the points
    q = [(pts[i][0] + (pts[i + 1][0] - pts[i][0]) * j / 8, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * j / 8) for i in range(len(pts) - 1) for j in range(8)] + [pts[-1]]
    for i, (x, y) in enumerate(q): p.oval(x, y, w / 2 * (1 - (1 - tip) * (i / len(q)) ** 1.6), c)
def pose(s, hip, neck, hd, arms, legs, hold=(None, None), hair=(), tl=(), front=(1,), rows=SIDE, eyes=None, talk=False, bk=.7, side=(-1, 1), flip=False):
    """Small Winterfang in a free pose: every joint is a point. arms / legs = (elbow or knee, hand or foot) for back and front; hold = blade angles; hair / tl = strands; hd = top left of her head."""
    if tl: p = Pen(); strand(p, tl, 4.6, FURD, .15); strand(p, [(x - .4, y - .5) for x, y in tl], 3.2, FUR, .15); strand(p, [(x - .7, y - .9) for x, y in tl[1:]], 1.5, W, .2); s.put(p)
    p = Pen(); [strand(p, q, w, (FURD, FUR, (240, 246, 255))[i % 3], .1) for i, (q, w) in enumerate(hair)]; s.put(p)
    d = (neck[0] - hip[0], neck[1] - hip[1]); L = hypot(*d) or 1; n = (-d[1] / L, d[0] / L); at = lambda u, w: (hip[0] + d[0] * u + n[0] * w, hip[1] + d[1] * u + n[1] * w); sh = (at(.86, -1.9), at(.86, 1.9))
    def arm(i):
        e, h = arms[i]
        if hold[i] is not None: rime(s, *h, hold[i], bk, side[i])
        p = Pen(); p.limb([sh[i], e, h], SKIN if i else dim(SKIN, .25), 2); p.line([((e[0] + h[0]) / 2, (e[1] + h[1]) / 2), h], STRAP, 1.9); p.oval(*h, 1.2, SKIN); s.put(p)
    [arm(i) for i in (0, 1) if i not in front]
    for i in (0, 1):
        k, f = legs[i]; p = Pen(); a = at(.05, (-1.1, 1.1)[i]); p.line([a, k], (dim(SASH, .35), SASH)[i], 2.7); p.line([k, f], (dim(STRAP, .3), STRAP)[i], 2.2); p.oval(*f, 1.35, (FURD, W)[i]); s.put(p)
    p = Pen(); p.poly([at(1, -2.6), at(1, 2.6), at(.1, 2.2), at(.1, -2.2)], SKIN); p.poly([at(1, -2.6), at(1, -.9), at(.1, -.9), at(.1, -2.2)], dim(SKIN, .3)); p.line([at(.95, -1.6), at(.2, 1.6)], STRAP, 1); p.line([at(.12, -2.3), at(.12, 2.3)], SASH, 1.6); p.line([at(.3, -2.1), at(.3, 2.1)], STEEL2, .7)
    [p.poly([at(.98, a), at(1.12, b), at(.62, c)], q) for a, b, c, q in ((-.9, -3.4, -3.3, FURD), (.9, 3.4, 3.3, W))]; s.put(p)
    c = dict(HAIR); c.update({"B": eyes, "b": W} if eyes else {}); r = [v[::-1] if flip else v for v in rows]
    if talk: r[-2:] = [".LHSSRRS", "..HsSRRs"]; c["R"] = (150, 30, 50)
    px(s.im, r, *hd, c); [arm(i) for i in front]


def face(s, x, y, t=0, eyes=None, talk=False, hair=True, shade=None):       # her face in close-up, 16 wide; ears stand 5 above y
    lay = Scene("Extra", ICE); lay.im = Image.new("RGBA", (32, 32)); hair and mane(lay, x + 6, y + 9, t, 1.5)
    for sd in (-1, 1):
        p = Pen(); X = x + 8 + sd * 5.4; p.poly([(X - 3, y + 4), (X + sd * 1.2, y - 5), (X + 3, y + 4)], FUR if sd < 0 else FURD); p.poly([(X - 1.2, y + 3), (X + sd * .9, y - 2.4), (X + 1.4, y + 3)], PINK); lay.put(p)
    p = Pen(); p.poly([(x + 4, y + 15), (x + 12, y + 15), (x + 19, y + 19), (x + 20, 33), (x - 5, 33), (x - 4, y + 19)], STRAP); [p.oval(x + a, y + b, 3.4, c) for a, b, c in ((-1, 19, FURD), (17, 19, FURD), (3, 20, FUR), (13, 20, FUR), (0, 18, W), (8, 21, W))]; lay.put(p)
    c = dict(HAIR); c.update({"B": eyes, "b": W, "W": eyes} if eyes else {}); px(lay.im, [r.replace("M", "K") if talk else r for r in FACE], x, y, c); s.paste(tint(lay.im, *shade) if shade else lay.im)


def fullmoon(s, x, y, r): p = Pen(); moon(p, x, y, r, MOON, 0); p.oval(x + r * .1, y - r * .52, r * .13, dim(MOON, .16)); p.oval(x - r * .45, y + r * .45, r * .17, dim(MOON, .16)); s.put(p)
def spikes(s, q): [(lambda p: (shard(p, *v), s.put(p)))(Pen()) for v in q]
def ground(s, y=26): d = ImageDraw.Draw(s.im); d.rectangle((3, y, 28, 28), fill=(118, 164, 222)); d.line((3, y, 28, y), fill=W)


RUN = [".......H.H..", ".......HHH..", "D.....HLbLH.", "HD.LLLLLLWWK", ".HLLLLLHHH..", "..HHHHHHD...", ".HD..D.HHD..", "HD..D....HD."]
def runner(s, x, y, c, eye=ICE): px(s.im, RUN, x, y, {"H": c, "L": lit(c, .5), "D": dim(c, .4), "K": (20, 24, 60), "W": lit(c, .8), "b": eye})


# ---------------------------------------------------------------- the three extras (still)
def fang_rend(f):                                         # close-up through her eyes: both fists, both fang blades crossed in one great X, rime sparking where they meet
    s = Scene("Extra", ICE, sky=SKY); [px(s.im, ["..i..", "..i..", "iiWii", "..i..", "..i.."], x, y, {"i": (92, 150, 220), "W": W}, False) for x, y in ((13, 4), (4, 13), (23, 13))]
    for sd in (1, -1):
        X = lambda v: 15.5 + sd * v
        rime(s, X(8.2), 23.4, pi + sd * .8, 1.95, sd, .72); p = Pen(); p.limb([(X(12.6), 31), (X(9.6), 26)], STRAP, 4.6); p.oval(X(11.6), 28.6, 2.6, W if sd < 0 else FUR, 1.5); s.put(p)
        p = Pen(); p.oval(X(8.4), 23.8, 2.8, dim(SKIN, .3)); p.oval(X(8.4) - .3, 23.4, 2.3, SKIN); s.put(p)
    p = Pen(); burst(p, 15.5, 16.2, 5, ICE, a=.4); s.put(p)
    [px(s.im, [".i.", "iWi", ".i."], x, 3, {"i": ICE, "W": W}) for x in (3, 26)]; return s.done()


def hoarfrost_leap(f):                                    # high in the air on a diagonal, knees tucked, mane and tail streaming up; under her the ground is already a flat ring of ice with a wolf's print
    s = Scene("Extra", ICE, sky=SKY); fullmoon(s, 25.8, 6.2, 3.2)
    spikes(s, [(a, 24, a + (a - 15.5) * .2, y, w) for a, y, w in ((10.6, 20, 1.6), (13.6, 20.4, 1.6), (17.4, 20.4, 1.6), (20.4, 20, 1.6), (6.4, 17.4, 3), (24.6, 17.4, 3))])
    p = Pen(); p.oval(15.5, 24.4, 12.4, W, 3.5); p.oval(15.5, 25, 12, ICE, 3.3); p.oval(15.5, 24.6, 9.8, (24, 74, 164), 2.4); s.put(p); px(s.im, [".W..W.", "W.WW.W", ".WWWW.", ".WWWW."], 13, 23, {"W": W}, False)
    pose(s, (10.6, 13.6), (13.4, 11.2), (12, 3), (((15.6, 14.4), (17.4, 15.8)), ((17.4, 12.6), (20, 12.2))), (((12.4, 16.2), (8.4, 16.4)), ((14.4, 15.4), (11.6, 17.4))), (1.4, 1.6), hair=(([(14, 8), (9.6, 7), (6.4, 3.4)], 5), ([(14, 7), (10.4, 5.6), (8, 3)], 3)), tl=[(10, 13.6), (6.6, 13.4), (4.4, 11), (4.4, 7.6)], bk=.58); return s.done()


HOWL = ["................K..", "...............WWK.", "..............WWL..", ".............WWLR..", "....LP......WWLR.L.", "....LLP....WWLRRLL.", ".....LLL..WeWRRLL..", "......LLWWWWWRLL...", ".......LWWWWWLL....", ".......LWWWWWL.....", "......LWLWWWWL.....", ".....LWWLWWWWL.....", ".....SSSSSSSSS.....", "....LsssssssssL....", "...LWWWLWWWWWWL....", "..LWWWWWLWWWWWL....", ".LWWWWWWWLWWWWL....", ".LWWLLLWWWLWWL.....", "LWWLWWWLWWLWWL.....", "LWWLWWWWLWLWWL.....", "LLWWWWWWLWLWWWL...."]
def howl(f):                                              # a night-blue wolf before the bright moon, head thrown back; the breath leaves the open jaws and widens in three joined bands to the edge
    s = Scene("Extra", ICE, sky=SKY); fullmoon(s, 11.8, 12, 9); ground(s, 27); m, d, w = (18.6, 11.6), 1.55, .74; o = lambda r, a: (m[0] + sin(d + a) * r, m[1] + cos(d + a) * r)
    p = Pen(); [p.poly([m] + [o(r + (1.6 if i % 2 else 0), w * (i - 4) / 4) for i in range(9)], c) for r, c in ((20, (52, 124, 214)), (8.4, (110, 200, 246)), (4, (224, 246, 255)))]; s.put(p)
    px(s.im, ["i.W.i", ".WWW.", "WWKWW", ".WWW.", "i.W.i"], 23, 10, {"i": W, "W": W, "K": DEEP}, False)
    px(s.im, HOWL, 3, 7, {"W": (38, 62, 142), "L": (142, 190, 246), "P": PINK, "K": (16, 24, 64), "e": ICE, "R": (226, 60, 90), "S": ICE, "s": SASH}); return s.done()


# ---------------------------------------------------------------- the seven moves of Pack Alpha that have an icon (still)
MOVE = (84, 150, 255)
def glacier_slash(f):                                     # she lunges low to the right; the crescent pours out of the leading blade over the foe she has just cut; an ice streak marks the way she came
    s = Scene("Extra", MOVE, sky=SKY); ground(s, 26); p = Pen(); p.poly([(3, 27.4), (3, 24.4), (9, 25.4), (21, 27)], ICE); p.poly([(3, 26.2), (3, 25), (16, 26.4)], W); s.put(p); spikes(s, [(4.4, 26, 3.4, 21.6, 2.2)])
    px(s.im, PREY, 23, 20, dict(PREYC)); p = Pen(); p.line([(27.6, 20), (22.6, 26.4)], W, .9); s.put(p, False)
    p = Pen(); slash(p, 13.6, 17.4, 14, 4.35, 1.38, 7.4, ICE); s.put(p)
    pose(s, (11.4, 20), (14.6, 16.8), (12.4, 7.4), (((12, 17.6), (10.4, 18.6)), ((17.4, 18.2), (19.8, 18))), (((8.6, 22), (6, 24.8)), ((15.6, 21.8), (16, 25.4))), (-1.35, 1.6), hair=(([(14, 12), (8.6, 12), (4, 14.6)], 4.4), ([(14, 11), (9, 10), (5, 11)], 3)), bk=.6); return s.done()


def frost_barrage(f):                                     # six shards tear loose from her mane and fly
    s = Scene("Extra", MOVE, sky=SKY); face(s, 1, 8, hair=False, eyes=ICE)
    for a, r, l in ((2.75, 9.6, 6.4), (2.3, 9, 8.6), (1.9, 9, 9.6), (1.52, 9, 9.8), (1.14, 9, 9.2), (.72, 9.4, 7)):
        p = Pen(); q = at_(11.4, 16.6, a); shard(p, *q(r), *q(r + l), 2.9, ICE); s.put(p)
    return s.done()


def blizzard(f):                                          # the whiteout seen from above: four white arms wind in on a foe
    s = Scene("Extra", MOVE, sky=(20, 60, 140)); cx, cy = 15.5, 15.5
    def arm(a0, c, w, g):
        p = Pen(); o, n = [], []
        for i in range(25): u = i / 24; a = a0 + g + u * 3.5; r = 4.4 + 13 * u; h = w * (.35 + u); o.append((cx + sin(a) * r, cy + cos(a) * r)); n.append((cx + sin(a) * (r - h), cy + cos(a) * (r - h)))
        p.poly(o + n[::-1], c); return p
    for i in range(4):
        a = tau * i / 4; q = arm(a, DEEP, 5, 0); r2 = arm(a, ICE, 3.6, .02); r3 = arm(a, W, 1.9, .05); q.im.alpha_composite(r2.im); q.im.alpha_composite(r3.im); s.put(q)
    p = Pen(); p.oval(cx, cy, 6.6, (22, 50, 120)); s.put(p); s.paste(foe(16, 24.4, arms=(2.4, 2.6)))
    for r, w in ((8.4, 2.6), (11.4, 3)): p = Pen(); slash(p, cx, cy, r, -1.15, 1.15, w, PALE); s.put(p)
    return s.done()


def pounce(f):                                            # her clawed wolf paw swipes down from one corner, the fang blade from the other: two claw gashes and one blade cut open the foe
    s = Scene("Extra", MOVE, sky=SKY); R1, RD, HK = (226, 90, 80), (140, 44, 60), (90, 26, 50); p = Pen()
    [p.poly(q, HK) for q in ([(12, 18), (10, 11), (16, 16)], [(24, 17), (28, 11), (28, 19)])]; p.poly([(11, 17.6), (14, 15.4), (24, 15.4), (28, 18), (28, 29), (12, 29), (10.6, 23)], R1); p.poly([(25, 15.4), (28, 18), (28, 29), (23.4, 29)], RD); p.poly([(13, 25), (26, 25), (24, 28), (15, 28)], HK); [p.poly([(a - 1, 25), (a + 1, 25), (a, 27)], W) for a in (15.4, 19.4, 23.4)]; s.put(p)
    [px(s.im, q, x, 19, {"Y": (255, 226, 96), "K": HK}, False) for x, q in ((13, ["YY..", "YYYY", ".YKK"]), (22, ["..YY", "YYYY", "KKY."]))]
    for x0, y0, x1, y1, c, w in ((11.4, 22.4, 15.4, 29, W, 1.7), (16.6, 15.4, 21, 28.6, W, 1.9), (28, 22, 22.6, 29, ICE, 1.9)):
        m = ((x0 + x1) / 2, (y0 + y1) / 2); p = Pen(); [p.poly([(x0, y0), (m[0] + w * k, m[1]), (x1, y1), (m[0] - w * k, m[1])], q) for k, q in ((1, HK), (.55, c))]; s.put(p, False)
    rime(s, 25.4, 6, -.5, .85, -1); p = Pen(); p.limb([(29, 0), (26, 4.6)], STRAP, 3.2); p.oval(25.4, 5.8, 1.8, SKIN); s.put(p)
    T = lambda u, v: (9.6 + .7 * (u - v), 9.6 + .7 * (u + v))            # u = towards the claws
    p = Pen(); p.poly([T(-13, -3.4), T(-4, -3.4), T(-4, 3.4), T(-13, 3.4)], STRAP); s.put(p); p = Pen(); p.poly([T(-7.4, -5.4), T(-5.6, -3.6), T(-3, -5.4), T(-3, 5.4), T(-5.4, 3.8), T(-7.6, 5.4), T(-6.4, 1.8), T(-8.4, 0), T(-6.4, -1.8)], FUR); s.put(p)
    for v in (-4.8, 4.8, 0): p = Pen(); p.poly([T(4, v - 1.3), T(11 - abs(v) * .25, v * 1.25), T(4, v + 1.3)], W); p.poly([T(4, v), T(11 - abs(v) * .25, v * 1.25), T(4, v + 1.3)], PALE); s.put(p)
    p = Pen(); p.oval(*T(-.8, .4), 4.6, FURD); p.oval(*T(-.8, -.5), 4.2, W); [p.oval(*T(4 - abs(v) * .16, v), 2.1, c) for v, c in ((4.8, FUR), (0, W), (-4.8, W))]; s.put(p)
    p = Pen(); p.oval(*T(-1.4, 0), 2.2, (70, 106, 200)); [p.oval(*T(4.2 - abs(v) * .16, v), 1.05, (70, 106, 200)) for v in (-4.8, 0, 4.8)]; s.put(p, False); return s.done()


def prison(f):                                            # a foe shut in one great crystal
    s = Scene("Extra", MOVE, sky=SKY); ground(s, 26); hexa = [(15.5, 3.2), (25.4, 8.6), (25.4, 22.4), (15.5, 27.8), (5.6, 22.4), (5.6, 8.6)]; I = [(15.5, 8.4), (21.6, 11.4), (21.6, 20), (15.5, 23.2), (9.4, 20), (9.4, 11.4)]
    p = Pen(); cs = (lit(ICE, .4), (54, 132, 216), (34, 92, 184), (54, 136, 220), ICE, W)
    for i in range(6): p.poly([hexa[i], hexa[(i + 1) % 6], I[(i + 1) % 6], I[i]], cs[i])
    p.poly(I, (150, 218, 250)); s.put(p); over = Image.new("RGBA", (32, 32)); d = ImageDraw.Draw(over); d.polygon([hexa[0], hexa[5], hexa[4], (15.5, 15)], fill=(214, 244, 255, 90)); s.im.alpha_composite(over)
    v = foe(16, 25, arms=(2.5, 2.7)); s.paste(tint(v, (18, 26, 84), .84))      # nearly a black shape in the bright ice, only the eyes burn
    [s.im.putpixel((i, j), ((255, 244, 150) if (i + j) % 2 else (255, 214, 90)) + (255,)) for i in (12, 13, 17, 18) for j in (11, 12)]
    d = ImageDraw.Draw(s.im); d.line((7, 13, 10, 7), fill=W); d.line((7, 16, 9, 12), fill=PALE); d.line([(23, 13), (24, 16), (22, 19), (23, 21)], fill=W)
    spikes(s, [(6, 27.6, 4.6, 19.6, 4), (25, 27.6, 27.4, 18.8, 4.4), (10, 28, 9, 23, 3.4), (21, 28, 22, 23.4, 3.4)]); return s.done()


def pack_call(f):                                         # hand cupped to her open mouth she calls under the moon; a dark and a white wolf race past her, one on each side
    s = Scene("Extra", MOVE, sky=SKY); p = Pen(); p.oval(15.5, 11.4, 9.4, PALE); p.oval(15.5, 11.6, 8.4, (74, 122, 206)); p.oval(18.6, 6.6, 1.4, (58, 100, 184)); s.put(p); ground(s, 27)
    pose(s, (15, 20.4), (15.4, 15.8), (11.4, 6), (((11.4, 18), (13, 20.4)), ((20.6, 17.4), (19.8, 14.6))), (((14.2, 23), (14.4, 26)), ((16.8, 23), (16.8, 26))), hair=(([(14, 10), (9.6, 12.4), (7.6, 17)], 4.4), ([(13, 9), (9.4, 10), (6.4, 12.6)], 3)), talk=True)
    [px(s.im, ["W..", ".W.", "..W", "..W", ".W."], x, y, {"W": c}, False) for x, y, c in ((21, 9, W), (24, 7, PALE))]
    d = ImageDraw.Draw(s.im); [d.line((a, b, a + n, b), fill=c) for a, b, n, c in ((3, 19, 4, PALE), (3, 17, 2, W), (18, 19, 3, PALE), (21, 17, 2, W))]
    runner(s, 3, 20, (62, 96, 190), ICE); runner(s, 17, 20, FUR, DEEP); return s.done()


def white_hunt(f):                                        # one closed storm ring round both: the prey wears the double red target, she is already running at it with burning eyes
    s = Scene("Extra", MOVE, sky=(20, 56, 140)); cx, cy = 15.5, 15.5
    p = Pen(); p.oval(20, 11, 6.2, RED); p.cut(20, 11, 5.1); s.put(p); p = Pen(); p.oval(20, 11, 4.2, (255, 176, 180)); p.cut(20, 11, 3.3); s.put(p, False); prey(s, 20, 8)
    pose(s, (10.4, 22), (12.4, 19.8), (6.6, 11.4), (((10, 20.4), (8, 22)), ((15.4, 21), (17.6, 20.6))), (((8.6, 23.6), (6.6, 23.4)), ((13.2, 23.6), (13.8, 25.8))), (None, 1.5), hair=(([(8, 15), (5.4, 17), (4, 20)], 4),), eyes=ICE, bk=.55)
    p = Pen(); p.oval(cx, cy, 13, ICE); p.oval(cx + .4, cy + .4, 12.2, DEEP); p.cut(cx, cy, 11.2); s.put(p)
    for i in range(3): p = Pen(); slash(p, cx, cy, 13.2, tau * i / 3 + .3, tau * i / 3 + 1.7, 2, W, False); s.put(p, False)
    return s.done()


# ---------------------------------------------------------------- unique and ultimate (16 frames)
FRONT = [".L....H.", "LPL..HPD", "LPLLLHPD", "LLWLHHHD", "LWLLHHHD", "LLHSHSHD", "LHBSSBSD", "HSbSSbsD", ".sSMMSs."]
def flake(s, x, y, r, a, k=0):                                 # six-armed snowflake
    p = Pen()
    for c, w in ((mix((40, 92, 190), (14, 26, 70), k), 2.6), (mix((96, 172, 240), (14, 26, 70), k), 1)):
        for i in range(6): q = at_(x, y, a + tau * i / 6); p.line([q(0), q(r)], c, w); [p.line([q(r * .56), q(r * .86, e * r * .3)], c, w * .8) for e in (-1, 1)]
    s.put(p)


MASK = ["L......F", "LL....FF", "LLLWWFFF", "LbbWWbbF", "LLbWWbFF", ".LLWWFF.", "..LWWF..", "...KK..."]
LEAP = {0: ["..H..H.....", ".HHHHH.....", "HWbHHHH....", "KWWHHHHH...", ".LTLHHHHHH.", "..LHHHHHHHH", "...HHHHHHHH", "WLLLLHHHHDD", "...HHHHHDD.", ".WLLL..DD.."],
        1: ["...H..H....", "KHHHHHH....", "WWWbHHHH...", ".TWWHHHHH..", "...RRHHHHH.", ".T.RHHHHHHH", "HLLHHHHHHHH", "...HHHHHHDD", "WLLLLHHHDD.", "......HDD..", ".WLLL..DD.."],
        2: ["K...H..H...", "WWHHHHHH...", "WWWWbHHHH..", ".T.TWHHHHH.", "...RRRHHHHH", "...RRHHHHHH", ".T.TRHHHHHH", "HLLLLHHHHHD", "....HHHHDDD", "WLLLLHHHDD.", "......HDD..", ".WLLL..DD.."]}
def leaper(s, x, y, jaw, c, eye, flip=False):        # a wolf in full leap, muzzle, teeth and front paws first; made facing left, flip = right
    m = {"H": c, "L": lit(c, .45), "D": dim(c, .4), "K": (16, 20, 54), "W": lit(c, .85), "b": eye, "R": (206, 48, 78), "T": W}; r = [v[::-1] if flip else v for v in LEAP[jaw]]
    px(s.im, r, x, y, m)
def pack_alpha(f):                                        # she kneels, eyes shut (0-1); the snowflake lights and a wolf's face wakes in it (2-4); it splits into two wolves that burst out over her (5-6), jaws wide at the rim (7), snap in a flash of ice (8), recoil and land beside her (9-11), home into the flake (12-15)
    a = (0, 0, .1, .3, .6, 1, 1, 1, .8, .9, .8, .7, .5, .3, .1, 0)[f]; lit_ = (0, .1, .4, .8, 1, .8, .2, 0, 0, 0, .1, .2, .5, .6, .3, .1)[f]; dark = (0, 0, 0, 0, 0, 0, .55, .7, .7, .7, .6, .5, .2, 0, 0, 0)[f]
    s = Scene("Unique", ICE, f, sky=SKY, floor=(150, 190, 236)); flake(s, 15.5, 11, 8.6 + 2.6 * lit_, tau / 6 * f / F, dark)
    if lit_ > .7: s.e.ellipse((8, 3, 23, 17), fill=(20, 60, 86)); s.bake()
    if f in (2, 3, 4, 12, 13): px(s.im, MASK, 12, {2: 6, 3: 5, 4: 4, 12: 5, 13: 6}[f], {"L": W, "F": FUR, "W": W, "b": ICE, "K": NIGHT} if f in (3, 4) else {"L": (120, 170, 232), "F": (86, 132, 206), "W": (150, 196, 246), "b": ICE, "K": NIGHT})
    if 5 <= f <= 11:
        x, y, j = {5: (7, 4, 0), 6: (5, 3, 1), 7: (4, 5, 2), 8: (6, 7, 0), 9: (5, 6, 1), 10: (5, 9, 0), 11: (6, 11, 0)}[f]
        leaper(s, 32 - 11 - x, y, j, (58, 92, 190), ICE, True); leaper(s, x, y, j, FUR, DEEP)
        if f == 8: [(lambda p: (burst(p, q, 10.6, 4.8, ICE, 8, .2), s.put(p)))(Pen()) for q in (5.6, 25.4)]
        if f == 9: spikes(s, [(15.5 + e * q, u, 15.5 + e * (q + 1.4), u - 3.4, 2) for e in (-1, 1) for q, u in ((9.6, 20), (7.6, 22.4))])
    y = 29.4 - 1.4 * a; hy = round(y - 15.4 + (1 if f == 1 else 0)); shut = f < 2 or f > 13; w = sin(tau * f / F)
    p = Pen(); [strand(p, [(15.5 + 2 * e, hy + 3), (15.5 + e * (5.4 + .6 * a), hy + 6 + w * e * .4), (15.5 + e * (6 + 1.4 * a), hy + 10.6 - 2 * a)], 3.8, c, .1) for e, c in ((-1, FUR), (1, FURD))]; s.put(p)
    for e in (-1, 1):
        h = (15.5 + e * (4.6 + .8 * a), y - 3.4 - 1.6 * a); rime(s, *h, e * (.7 + 1.1 * a), .52, e); sh = (15.5 + e * 2.6, y - 5.8); p = Pen(); p.limb([sh, (15.5 + e * 5, y - 4.2), h], SKIN, 1.9); p.oval(*h, 1.1, SKIN); s.put(p)
    p = Pen(); [p.line([(15.5 + e * 1.2, y - 2.6), (15.5 + e * 2.6, y - 1), (15.5 + e * 1.4, y + .6)], c, 2.2) for e, c in ((-1, STRAP), (1, dim(STRAP, .3)))]; s.put(p)
    p = Pen(); p.poly([(13, y - 6.6), (18, y - 6.6), (17.6, y - 2.4), (13.4, y - 2.4)], SKIN); p.line([(13.6, y - 6), (17.4, y - 3.4)], STRAP, 1); p.line([(13.4, y - 2.6), (17.6, y - 2.6)], SASH, 1.6); p.rect(15, y - 2.6, 16, y + .4, ICE); [p.poly([(15.5 + e * 2, y - 7), (15.5 + e * 5, y - 6.6), (15.5 + e * 4.6, y - 5.2), (15.5 + e * 3.4, y - 5.4), (15.5 + e * 3, y - 4.2)], c) for e, c in ((-1, W), (1, FUR))]; s.put(p)
    c = dict(HAIR); r = list(FRONT)
    if shut: r[6] = r[6].replace("B", "S"); r[7] = r[7].replace("b", "K")
    elif 2 < f < 13: c.update({"B": ICE, "b": W})
    if 5 <= f <= 8: r[-1] = "..SRRS.."; c["R"] = (150, 30, 50)
    px(s.im, r, 12, hy, c); return s.done()


PREY = ["K...K", "GGGGg", "GYGYg", "GGGGg", ".GGg.", "G.G.g", ".G.g."]
PREYC = {"G": (214, 96, 84), "g": (140, 48, 66), "K": (90, 26, 50), "Y": (255, 222, 100)}
def prey(s, x, y): px(s.im, PREY, x - 2, y, PREYC)
def block(s, x, y, u=0):                                  # the prey locked in one clear block of ice; u > 0 = more cracks
    X, Y = round(x), round(y); rows = [".IIIIIIII", "WWWIIIIID", "WIIIIIIID"] + ["WIIIIIIID"] * 5 + ["IIIIIIIDD"]; px(s.im, rows, X - 4, Y - 4, {"W": W, "I": (120, 204, 250), "D": (52, 134, 220)}); px(s.im, PREY, X - 2, Y - 3, PREYC, False); d = ImageDraw.Draw(s.im)
    if u > .3: d.line([(X + 3, Y - 4), (X + 2, Y - 2), (X + 3, Y)], fill=W)
    if u > .6: d.line([(X - 4, Y + 2), (X - 2, Y + 4)], fill=W)
def fimbul_maw(f):                                        # the prey stands alone (0-1); behind it ears and eyes rise out of the snow (2-3); the jaws open above and below it (4-6), snap (7-8); it hangs locked in a block of ice between the teeth (9-12), the block breaks as the head sinks (13-14), the next one comes (15)
    head = (0, 0, 7, 13, 17, 20, 21, 17, 18, 20, 20, 20, 19, 13, 6, 0)[f]; j = (0, 0, 0, 0, .55, 1, 1.15, .1, .3, .9, .9, .9, .9, .2, 0, 0)[f]; dx = {7: 1, 8: -1, 10: 1, 12: -1}.get(f, 0); mouth = 4 <= f <= 12
    s = Scene("Ultimate", ICE, f, "rays" if 4 <= f < 11 else "plain", sky=(24, 64, 150)); x, y = 15.5 + dx * .7, 24 - head
    P = lambda p, c, *v: [p.poly([(x + e * a, y + b) for a, b in v], c if e < 0 else dim(c, .2)) for e in (-1, 1)]
    spikes(s, [(a, 2, a + .3, 2 + h, 3) for a, h in ((7.5, 6), (11.4, 4.4), (15.6, 3.4), (20, 4.4), (24, 6.4))]) if head < 14 else None      # the crown of icicles from the old icon hangs above
    if head:
        p = Pen(); P(p, FURD, (0, 4), (9, 3), (12.6, 10), (11, 12), (13, 17), (10.4, 18), (11.6, 24), (0, 28)); s.put(p)          # ruff
        if mouth:                                         # throat and lower jaw stand under the skull, wider than it is
            m = 13 + 6.8 * j; p = Pen(); P(p, (176, 40, 66), (0, 9), (8.6, 10), (8.4, m), (0, m + 1)); P(p, (96, 18, 44), (0, 11), (4.8, 12), (4.4, m - 1.4), (0, m - 1)); s.put(p)
            p = Pen(); P(p, FUR, (0, m), (6, m - .6), (8, m - 3.4), (9.6, m - 2.4), (9, m + 2.4), (5, m + 5), (0, m + 5.4)); P(p, (246, 250, 255), (0, m + 1), (5, m + .8), (4, m + 3), (0, m + 3.6)); s.put(p)
        p = Pen(); P(p, FUR, (3.2, 5), (8.4, -2.4), (10, 8)); P(p, (74, 124, 200), (5.4, 5), (8, .6), (8.6, 7)); s.put(p)          # ears
        p = Pen(); P(p, FUR, (0, 2.6), (4, 2), (9.4, 5.6), (10.6, 10), (8.4, 12.4), (5, 12), (4, 13.2), (0, 13.6)); P(p, (246, 250, 255), (0, 3), (2.4, 4.4), (3, 8.4), (4.2, 10.6), (3.4, 12.8), (0, 13)); s.put(p)
        p = Pen(); P(p, (30, 70, 170), (2.6, 8.4), (8.2, 4.8), (8.2, 8), (5, 9.8)); s.put(p, False); p = Pen(); P(p, ICE, (3.6, 8.4), (7.4, 5.8), (7.2, 7.8), (5, 9)); s.put(p, False)
        [s.e.rectangle((round(x + e * 5.4) - 1, round(y + 6.4), round(x + e * 5.4) + 1, round(y + 7.6)), fill=(20, 90, 110)) for e in (-1, 1)]; s.bake()
        p = Pen(); P(p, NIGHT, (0, 10.2), (2.4, 10.2), (1.6, 12), (0, 12.8)); s.put(p, False)
    if 4 <= f <= 6: prey(s, 16, round(y + 12.6 + 1.5 * j))
    if mouth and j > .2:
        p = Pen(); [p.poly([(x + a - w, y + 11.8), (x + a + w, y + 11.8), (x + a * .96, y + 11.8 + h)], W if a < 0 else (222, 232, 250)) for a, w, h in ((-6.8, 1.5, 6), (6.8, 1.5, 6)) + (((-3, .9, 2.6), (3, .9, 2.6)) if f < 7 else ())]; s.put(p)
        if f > 8: block(s, x, y + 16, (f - 8.5) / 4)
        p = Pen(); [p.poly([(x + a - w, y + m + .8), (x + a + w, y + m + .8), (x + a, y + m + .8 - h)], W if a < 0 else (222, 232, 250)) for a, w, h in ((-5.8, 1.2, 4), (5.8, 1.2, 4), (-2, .9, 2), (2, .9, 2))]; s.put(p)
    if f in (7, 8): p = Pen(); burst(p, 15.5, 20.5, (12, 8)[f - 7], ICE, 10, .3 * f); s.put(p)
    L = 20.6 if not mouth else 27.4 + (f in (4, 12)) * -1.4; p = Pen(); p.poly([(2, 30), (2, L), (7, L - 1), (12, L + .4), (17, L - .4), (23, L - 1), (30, L + .2), (30, 30)], (150, 186, 234)); p.poly([(2, 30), (2, L + 1.6), (7, L + .4), (12, L + 1.8), (17, L + 1), (23, L + .4), (30, L + 1.6), (30, 30)], W); s.put(p)
    if f in (13, 14):                                     # the block breaks: two big halves, each with a piece of the prey, then small bits
        g = f - 13
        for e in (-1, 1): p = Pen(); X, Y, z = 15.5 + e * (3.6 + 4.6 * g), 21.4 + 2 * g, 1 - .4 * g; p.poly([(X - 2.6 * z, Y - 3.4 * z), (X + 2.4 * z, Y - 4.2 * z), (X + 2.8 * z, Y + 2.6 * z), (X - 1.6 * z, Y + 3.6 * z)], (120, 204, 250)); p.poly([(X - 2.6 * z, Y - 3.4 * z), (X + 2.4 * z, Y - 4.2 * z), (X - 1.6 * z, Y)], W); p.oval(X - e * .8, Y + .6, 1.3 * z, (214, 96, 84)); s.put(p)
        p = Pen(); chunks(p, 5, 4, 15.5, 22, .3 + .3 * g, (120, 204, 250), 1.1, 10, 7); s.put(p)
    if f < 4: prey(s, 16, (21, 20, 21, 21)[f])
    if f == 15: prey(s, 20, 20)
    return s.done()


M = "Extra", "Pack Alpha move"
ICONS = [("winter_fang_rend", "Fang Rend", "Extra", "Extra", "Both fang blades cross in an X: foes in the cone are cut and slowed by frostbite.", fang_rend),
         ("winter_hoarfrost_leap", "Hoarfrost Leap", "Extra", "Extra", "A great leap: where she lands the ground freezes in a ring and slows the foes round her.", hoarfrost_leap),
         ("winter_howl_of_the_white", "Howl of the White", "Extra", "Extra", "Head back, she howls a cone of freezing breath that throws foes back and numbs them.", howl),
         ("winter_pack_alpha", "Pack Alpha of the Eternal Winter", "Unique", "Unique", "Wakes the alpha: eight passives, seven moves. A wolf wakes in her snowflake, splits in two, and both leap out and bite.", pack_alpha),
         ("winter_fimbulwinter_maw", "Fimbulwinter Maw", "Ultimate", "Ultimate", "The winter that ends the world. A giant wolf's head rises from the snow, bites down and freezes all it holds.", fimbul_maw),
         ("winter_glacier_fang_slash", "Glacier Fang Slash", *M, "A dash-slash in a streak of ice that cuts every foe on the path.", glacier_slash),
         ("winter_frost_barrage", "Frost Barrage", *M, "Six ice shards peel off her mane and each homes onto a foe in sight.", frost_barrage),
         ("winter_blizzard_circle", "Blizzard Circle", *M, "A whiteout circle: foes inside are slowed hard and battered by the snow.", blizzard),
         ("winter_pounce_rend", "Pounce Rend", *M, "A pounce on one foe: three hits of claws and blades.", pounce),
         ("winter_ice_prison", "Ice Prison", *M, "A crystal closes round one foe and freezes it in place.", prison),
         ("winter_pack_call", "Pack Call", *M, "A call to the pack: she and her allies near her run faster.", pack_call),
         ("winter_white_hunt", "White Hunt", *M, "The domain: a snowstorm ring. Foes inside are slowed and marked, she runs like the wind.", white_hunt)]
if __name__ == "__main__":
    done = []
    for sid, name, kind, label, line, fn in ICONS: fr = save(HERE, sid, kind, fn); done.append((sid, name, label, line, fr)); print(sid, kind, len(fr), "frames", f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    assert len(done) == 12
    sheet(done, os.path.join(HERE, "sheet"), "Winterfang icons (scripted pixel art, preview only)", steps=(3, 6, 9, 13))
