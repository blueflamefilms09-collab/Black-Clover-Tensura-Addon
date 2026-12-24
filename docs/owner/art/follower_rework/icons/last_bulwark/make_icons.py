"""The Last Bulwark icons on the shared kit: four Extra (still), two Unique and two Ultimate (16 frames). Scripted pixel art, preview only.
usage: python make_icons.py [out dir]"""
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
CRIM, DEEP, SKY = (206, 52, 62), (172, 24, 36), (120, 34, 44)
CYAN, SIL, STONE, DARK = (92, 220, 244), (176, 176, 190), (134, 136, 150), (74, 76, 92)
MOSS, HOT, SHADOW = (104, 142, 62), (255, 238, 160), (104, 62, 184)
KNIGHT = Look(skin=(140, 146, 162), hair=(82, 86, 104), eye=(40, 200, 240), top=(212, 156, 48), leg=(104, 108, 124), trim=GOLD, boot=(196, 142, 44), front="fringe", emblem=CYAN, worn=("pads",))


def dusk(s, cx=16, cy=14, a=(110, 28, 36), b=(20, 8, 16)):   # the shipped icons' dark red battlefield sky
    q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(a, b, hypot(x - cx, y - cy) // 2 * 2 / 19) + (255,)
def knight(x, y, t, plume=False, **k):                    # the kit figure plus his gold crest, cyan cracks and moss
    lay, h = figure(KNIGHT, x, y, t, **k); X, Y = round(x + k.get("lean", 0) - 6), round(y - 20)
    px(lay, [".lTt.", "llTTt", ".lTt."], X + 4, Y - 1, {"l": lit(GOLD, .6), "T": GOLD, "t": dim(GOLD, .35)})
    px(lay, [".C", "CC", "C."], X + 7, Y + 2, {"C": CYAN}, False); px(lay, ["bbb..bbb"], X + 2, Y + 6, {"b": (44, 46, 60)}, False)
    px(lay, ["mM"], X + 1, Y + 10, {"m": MOSS, "M": lit(MOSS, .2)}, False)
    if plume: px(lay, ["..RRr...", "RRRRRRr.", "rrRr.rRr"], X - 1, Y - 2, {"R": CRIM, "r": DEEP})
    return lay, h


def gate(cx, top, w, h, steel=SIL):               # his gate shield: battlements, steel frame, gold line, crimson planks. w = half width
    p = Pen(); b = top + h; c = max(1.2, w * .22)
    for q in (-1, 0, 1): m = 1.5 if q == 0 and w < 6 else max(1, w * .22); X = cx + q * (w - m); p.rect(X - m, top, X + m, top + 4, lit(steel, .35 if q < 1 else 0)); p.rect(X - m, top, X + m, top + 1, GOLD)
    out = lambda i: [(cx - w + i, top + 2 + i), (cx + w - i, top + 2 + i), (cx + w - i, b - c * 1.6), (cx + w - c * 1.6 - i * .4, b - i), (cx - w + c * 1.6 + i * .4, b - i), (cx - w + i, b - c * 1.6)]
    p.poly(out(0), steel); p.poly([(cx + w * .2, b), (cx + w, b - c * 1.6), (cx + w, top + 2), (cx + w - 1.2, top + 2), (cx + w - 1.2, b - c), (cx, b - 1.2)], dim(steel)); p.rect(cx - w, top + 2, cx - w + .9, b - c * 1.6, lit(steel, .6))
    if w > 6: p.poly(out(1.3), dim(GOLD, .15)); i = 2.2
    else: i = 1.6
    p.poly(out(i), DEEP); p.poly([(cx, top + 2 + i), (cx + w - i, top + 2 + i), (cx + w - i, b - c * 1.6), (cx + w - c * 1.6 - i * .4, b - i), (cx, b - i)], mix(DEEP, (60, 6, 24), .5)); p.rect(cx - w + i, top + 2 + i, cx + w - i, top + 3 + i, lit(DEEP, .22))
    return p
SIG11 = ["....ggg....", "..gg.G.gg..", ".gr..G..rg.", ".g.r.G.r.g.", "g...rGr...g", "gGGGGCGGGGg", "g...rGr...g", ".g.r.G.r.g.", ".gr..G..rg.", "..gg.G.gg..", "....ggg...."]
SIG7 = ["..gGg..", ".g.G.g.", "g..G..g", "GGGCGGG", "g..G..g", ".g.G.g.", "..gGg.."]
SIG5 = ["..G..", ".gGg.", "GGCGG", ".gGg.", "..G.."]
def sigil(im, rows, x, y, hot=0): px(im, rows, x - len(rows[0]) // 2, y - len(rows) // 2, {"G": mix(GOLD, W, hot * .7), "g": mix(mix(GOLD, (120, 40, 20), .32), HOT, hot), "r": mix((178, 74, 32), HOT, hot * .8), "C": mix(CYAN, W, .3 + hot * .7)}, False)
def fist(s, x, y, flip=False):                            # gold gauntlet closing over an edge
    r = [".LLL.", "LGGGd", "GKKKd", "LGGGd", "GKKKd", ".ddd."]; px(s.im, [v[::-1] for v in r] if flip else r, x, y, {"L": lit(GOLD, .5), "G": (222, 164, 54), "d": (140, 88, 34), "K": (128, 132, 148)})
def rock(p, x, y, r, c=STONE): p.poly([(x - r, y + r * .5), (x - r * .6, y - r * .7), (x + r * .3, y - r), (x + r, y - r * .1), (x + r * .7, y + r * .8), (x - r * .4, y + r)], dim(c)); p.poly([(x - r, y + r * .5), (x - r * .6, y - r * .7), (x + r * .3, y - r), (x + r * .3, y)], lit(c, .4))
def spike(p, x, y, tx, ty, w): shard(p, x, y, tx, ty, w, STONE); mx, my = x + (tx - x) * .72, y + (ty - y) * .72; p.poly([(mx - w * .3, my), (tx, ty), (mx + w * .1, my + .6)], (238, 236, 240))
def ground(s, c=(112, 74, 74)): d = ImageDraw.Draw(s.im); d.rectangle((3, 27, 28, 28), fill=dim(c, .45)); d.line((3, 26, 28, 26), fill=c)


# ---------------------------------------------------------------- Extra, still
SHADE = ["..k...k..", "..kGGGGk.", "..GYGYGGg", "..GGGGGGg", "..GKYKGg.", "aa.VVVv..", "..aVVVv..", "...VVv...", ".VVVVv...", "VV.vV....", "..vv....."]


def gate_slam(f):                                         # he rams the gate shield into a shade: gold hit on the shield edge, the shade thrown back whole, feet off the ground
    s = Scene("Extra", CRIM); dusk(s, 21, 15); ground(s); ImageDraw.Draw(s.im).line((22, 27, 27, 27), fill=(34, 14, 24))
    px(s.im, SHADE, 20, 8, {"k": (70, 40, 104), "G": (164, 120, 206), "g": (104, 70, 150), "Y": (255, 214, 90), "K": (44, 18, 34), "V": (112, 76, 162), "v": (78, 48, 122), "a": (164, 120, 206)})
    lay, _ = knight(7.6, 28.4, 0, lean=1.4, legs=(-.6, .5), arms=(-.9, 1.2), front=(0,)); s.paste(lay)
    s.put(gate(14.5, 6, 4.5, 21.4)); sigil(s.im, SIG5, 14, 16, .1); p = Pen(); burst(p, 20, 22, 4, GOLD, 8, .2); s.put(p)
    p = Pen(); [p.box(x, y, z, z, SIL, .5) for x, y, z in ((26, 23.4, 1.2), (21, 4.6, 1.1))]; s.put(p)
    return s.done()


def bannerfall(f):                                        # he plants the torn war banner in the rubble; the flag covers him and the ground at his feet
    s = Scene("Extra", CRIM); dusk(s, 18, 12); ground(s); s.e.line((12, 26, 26, 26), fill=(60, 36, 8)); s.bake()
    p = Pen(); o = [(15, 4.6), (16, 4.4), (18, 5.4), (21, 6.4), (24, 5.2), (28, 5.6)]; u = [(28, 15), (26.4, 17.6), (25, 15.6), (23, 18.4), (21, 16), (19.4, 19), (17, 16.4), (15.4, 17.8), (15, 16)]
    p.poly(o + u, DEEP); p.poly([(17, 5.2), (21, 6.4), (24, 5.2), (24, 17), (23, 18.4), (21, 16), (19.4, 19), (17.6, 17)], lit(DEEP, .12)); p.poly([(19.6, 6), (22, 6.2), (22, 17), (21, 16), (19.6, 18.6)], mix(DEEP, (60, 6, 24), .5)); p.poly([(25.6, 5.4), (28, 5.6), (28, 15), (26.4, 17.6)], mix(DEEP, (60, 6, 24), .4)); p.line(o, (236, 160, 150), .9); s.put(p)
    px(s.im, ["..Y..", ".YYY.", "YYKYY", ".YYY.", ".Y.Y."], 19, 9, {"Y": GOLD, "K": (70, 10, 20)}, False)
    lay, _ = knight(8.6, 28.4, 0, legs=(-.3, .35), arms=(-.5, 1.7), front=(0,)); s.paste(lay)
    p = Pen(); p.limb([(15, 4.4), (15, 27)], SIL, 1.7); p.ball(15, 4.8, 1.3, GOLD); s.put(p)
    p = Pen(); rock(p, 13, 27.2, 1.6); rock(p, 18, 27, 2.1); rock(p, 15.4, 26.6, 1.9, SIL); s.put(p); px(s.im, ["LGG", "GKK", "dGG"], 14, 18, {"L": lit(GOLD, .5), "G": (222, 164, 54), "K": (128, 132, 148), "d": (140, 88, 34)})
    return s.done()


def sigil_wall(f):                                        # three iron panels shoot up in front of him, sigils lit; his face looks out over the middle one
    s = Scene("Extra", CRIM); dusk(s, 16, 12); lay, _ = knight(16, 25, 0, eyes=CYAN); s.paste(lay); ground(s)
    for x0, x1, t in ((4, 11, 13), (21, 28, 13), (12, 20, 16)):
        p = Pen(); c = (126, 128, 144); p.poly([(x0, t + 1), (x0 + 1, t), (x1 - 1, t), (x1, t + 1), (x1, 28), (x0, 28)], c); p.rect(x1 - 1, t + 1, x1, 28, dim(c)); p.rect(x0, t + 1, x0 + 1, 28, lit(c, .5)); p.rect(x0 + 1, t, x1 - 1, t + 1, lit(c, .7))
        for y in (t + 2, 26): p.rect(x0 + 1, y, x1 - 1, y + 1, dim(c, .5))
        [p.rect(a, t, a + 1, t + 1, GOLD) for a in (x0 + 1, x1 - 2)]; s.put(p)
    for x0, x1, y in ((5, 9, 20), (22, 26, 20), (13, 18, 21)): s.e.ellipse((x0 - 1, y - 3, x1 + 1, y + 3), fill=(44, 28, 4))
    s.bake()
    for x, y, m in ((5, 17, 0), (22, 17, 0), (13, 18, 1)): px(s.im, [v[:2] + v[2] * (1 + m) + v[3:] for v in ("..G..", ".GWG.", "GWCWG", "GWCWG", ".GWG.", "..G..")], x, y + 1, {"G": GOLD, "W": HOT, "C": CYAN}, False)
    s.e.line((4, 28, 27, 28), fill=(90, 50, 10)); return s.done()


def rubble_quake(f):                                      # he drops on one fist: the ground cracks in a gold ring and a crown of white tipped stone stands up on both sides
    s = Scene("Extra", CRIM); dusk(s, 16, 18, (120, 34, 34)); ground(s, (84, 48, 50)); s.e.ellipse((6, 21, 25, 28), fill=(50, 24, 4)); s.bake()
    lay, _ = knight(16, 25.6, 0, arms=(-.7, .7), legs=(-.7, .7), front=(), talk=True); s.paste(lay)
    for x, tx, ty, w in ((9.4, 8.6, 13, 3.6), (22.6, 23.4, 13, 3.6), (5.4, 4.8, 6, 4.4), (26.6, 27.2, 6, 4.4)):
        p = Pen(); shard(p, x, 25, tx, ty, w, (168, 168, 184)); m = ty + (25 - ty) * .3; p.poly([(tx - w * .42, m + 1), (tx, ty), (tx + w * .42, m + 1), (tx, m - .4)], (250, 248, 244)); s.put(p)
    p = Pen(); p.oval(16, 25, 12.4, GOLD, 3.9); p.oval(16, 25, 10, (74, 26, 26), 2); s.put(p)
    q = ImageDraw.Draw(s.im); q.line((9, 23, 22, 23), fill=lit(GOLD, .55)); [q.point(v, fill=GOLD) for v in ((10, 25), (9, 25), (22, 25), (23, 25), (8, 24), (24, 26))]
    p = Pen(); g = (222, 164, 54); p.limb([(11.6, 17), (12.8, 19), (15.4, 21)], g, 3.4); p.ball(11.4, 16.6, 2.4, GOLD); s.put(p)
    px(s.im, [".LLLLL.", "LGGGGGd", "SSSSSSs", "SkSkSkS", "SkSkSks", ".s.s.s."], 13, 20, {"L": lit(GOLD, .55), "G": g, "d": (128, 80, 34), "S": lit(STONE, .62), "s": STONE, "k": (74, 76, 96)})
    p = Pen(); [rock(p, x, y, r, SIL) for x, y, r in ((8.6, 6, 1.1), (23.4, 5.4, 1.2))]; s.put(p)
    return s.done()


# ---------------------------------------------------------------- Unbroken Gate
BLADE = (190, 198, 226)
def sword(p, x, y, a, broken=False):                      # a shade's arm and sword: hand at (x, y), blade along a (0 = down, pi = up)
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x + d[0] * v + n[0] * w, y + d[1] * v + n[1] * w); L = 5 if broken else 8.4; V = (150, 96, 206)
    p.line([(33, y + 4), (x, y)], dim(V, .45), 3); tip = [at(L + 1.6, -1.4), at(L - .6, -.3), at(L + .8, .5), at(L - .8, 1.4)] if broken else [at(L, -1.4), at(L + 2.8, 0), at(L, 1.4)]
    p.poly([at(1, -1.4)] + tip + [at(1, 1.4)], lit(BLADE, .7)); p.poly([at(1, 0), at(L if broken else L + 2.8, 0), at(L - (.8 if broken else 0), 1.4), at(1, 1.4)], dim(BLADE, .3)); p.line([at(2.7, -2.8), at(2.7, 2.8)], (112, 58, 60), 1.4); p.oval(*at(-1.8), .9, GOLD); p.ball(x, y, 1.9, V)
def tip(p, x, y, a):                                      # the broken point; (x, y) = its point, a = where it points
    d = (sin(a), cos(a)); n = (d[1], -d[0]); at = lambda v, w=0: (x - d[0] * v + n[0] * w, y - d[1] * v + n[1] * w); p.poly([at(0), at(3, -1.5), at(6.4, -1.5), at(5.4, 0), at(6.8, 1.5), at(3, 1.5)], lit(BLADE, .7)); p.poly([at(0), at(5.4, 0), at(6.8, 1.5), at(3, 1.5)], dim(BLADE, .3))
#        0    1    2    3    4    5    6    7    8    9   10   11   12   13   14   15
G_HOT = [0,   0,   0,   0,   .9,  1,   1,  .95, .9,  .8,  .65, .5,  .35, .2,  .1,  0]
G_JOG = {4: (-2, 1), 5: (-1, 1), 6: (-1, 0)}
ARMED = {13: (28.4, 16.4, 0), 14: (26.4, 16, 0), 15: (25.4, 15.8, -.05), 0: (25.2, 15.6, -.1), 1: (25.2, 14.8, -.24), 2: (25.6, 13.8, .25), 3: (25.6, 13, .7), 4: (25.8, 13, 1.1)}   # hand x, y and swing of the sword (+ = down on the gate)
FLUNG = {5: (26.2, 11.4, .5), 6: (28.6, 9, -.4)}
SPIN = {5: (18.6, 4.6, 4.4), 6: (22.4, 4.6, 2.6), 7: (25.6, 14, 1.2)}
RAY = {5: .75, 6: 1, 7: 1, 8: .6}
RAYS = [((15.5, 9), (15.5, 2.6)), ((9.6, 10), (3, 3.4)), ((21.4, 10), (28, 3.4)), ((10, 15.4), (2, 15.4)), ((21, 15.4), (29, 15.4)), ((9, 23), (3, 28)), ((22, 23), (28, 28))]      # foot and tip of each beam; the eighth points down, behind the gate


def unbroken_gate(f):                                     # a shade's sword swings down on the gate and snaps; the ring sigil answers with eight rays (eight passives)
    s = Scene("Unique", CRIM, f, sky=SKY); dusk(s, 15, 16); dx, dy = G_JOG.get(f, (0, 0)); hot = G_HOT[f]; cx, cy = 15 + dx, 16 + dy; ground(s)
    if f in RAY:                                          # eight tapered beams from behind the shield
        p = Pen()
        for c, k in ((GOLD, 1), (HOT, .5)):
            for (x0, y0), (x1, y1) in RAYS: q = RAY[f]; L = hypot(x1 - x0, y1 - y0); nx, ny = -(y1 - y0) / L * 1.9 * k * q, (x1 - x0) / L * 1.9 * k * q; p.poly([(x0 + nx + dx, y0 + ny + dy), (x0 + (x1 - x0) * q + dx, y0 + (y1 - y0) * q + dy), (x0 - nx + dx, y0 - ny + dy)], c)
        s.put(p, False)
    s.put(gate(cx + .5, 8 + dy, 6.2, 19))
    if hot: s.e.ellipse((cx - 5, cy - 5, cx + 5, cy + 5), fill=(int(40 * hot), int(25 * hot), int(4 * hot))); s.bake()
    sigil(s.im, SIG7, cx, cy + 1, hot); px(s.im, ["YYY", "YKY", "YYy"], cx - 1, cy + 7, {"Y": mix(GOLD, W, hot * .5), "y": dim(GOLD, .3), "K": (70, 20, 20)})
    fist(s, 6 + dx, 20 + dy); fist(s, 20 + dx, 20 + dy, True)
    if f == 4: p = Pen(); burst(p, 20, 9.6, 5, GOLD, 8, .2); s.put(p)
    if f in ARMED or f in FLUNG: x, y, a = (ARMED.get(f) or FLUNG[f]); p = Pen(); sword(p, x, y, pi + a, f in FLUNG); s.put(p)
    x, y, a = SPIN.get(f, (0, 0, 0))
    if f in SPIN: p = Pen(); tip(p, x, y, a); s.put(p)
    if 8 <= f <= 12: px(s.im, ["L.s", "LSs", "LSs", "LSs", ".S.", ".S."], 25, {8: 14, 12: 23}.get(f, 20), {"L": lit(BLADE, .75), "S": BLADE, "s": dim(BLADE, .35)})      # point down, stuck in the ground, then it sinks
    if f > 8: d = ImageDraw.Draw(s.im); d.rectangle((23, 26, 27, 28), fill=(62, 40, 50)); d.line((23, 26, 27, 26), fill=(112, 74, 74))
    if f == 9: p = Pen(); p.oval(23.2, 25.8, .9, (190, 170, 172)); p.oval(27, 25.4, .9, (190, 170, 172)); s.put(p, False)
    return s.done()


# ---------------------------------------------------------------- Siege Warden
#        0   1   2  3  4   5  6  7  8  9 10 11 12 13  14  15
KEEP = [22, 22, 12, 6, 0, -1, 0, 0, 0, 0, 0, 0, 0, 6, 12, 22]      # how deep the keep still is in the ground
CASTLE = ["...MM.MM.MM.MM...", "...CC.CC.CC.CC...", "...lCCCCCCCCCc...", "N.NeeeeeeeeeeeN.N", "uTvlCCwCCCwCCcuTv", "xxxlCCwCCCwCCcxxx", "uTvlCCCCCCCCCcuTv", "uTvlCCCKKKCCCcuTv", "uTvlCCKKKKKCCcuTv"] + ["uTvlCKKKKKKKCcuTv"] * 7
FLAG = [["RRRR...", "rrrrRR.", "rrrrrdd", "rrdd..."], ["RRR....", "rrrRRR.", "rrrrrrd", "rrrdd.."], ["RRR..R.", "rrrRRrd", "rrrrrd.", "rrdd..."], ["RR..RR.", "rrRRrrd", "rrrrrd.", "rrrd..."]]
UP = ["ss......", "sz......", "GG......", "Gg......", "Gg.lT...", "GgHHHHh.", "GHHHHHh.", ".HSSSSh.", ".HCSSCs.", ".tSSSSs.", ".GGGGGg.", ".tGCCGt.", "..GGGg..", "..S..s..", "..T..t.."]
MID = ["........"] * 4 + ["...lT...", "ssHHHHh.", "szHHHHh.", "GHSSSSh.", "GHCSSCs.", ".tSSSSs.", ".GGGGGg.", ".tGCCGt.", "..GGGg..", "..S..s..", "..T..t.."]
LOW = ["........"] * 4 + ["...lT...", "..HHHHh.", ".HHHHHh.", ".HSSSSh.", ".HCSSCs.", ".tSSSSs.", "GGGGGGg.", "GtGCCGt.", "ssGGGg..", "sz.S.s..", "..T..t.."]


def keep(f, on, k):                                       # the shipped castle, finished: four merlons, two side towers, dark gate with the gold sigil, red flag; the ground line cuts it off while it rises
    im = Image.new("RGBA", (32, 32)); c = (158, 158, 174); t = (124, 124, 142); y = 10 + KEEP[f]
    px(im, FLAG[f // 2 % 4], 19, y - 4, {"R": lit(CRIM, .35), "r": CRIM, "d": DEEP})
    px(im, ["G", "P", "P", "P", "P"], 18, y - 5, {"G": GOLD, "P": SIL})
    px(im, CASTLE, 10, y, {"M": GOLD if on else lit(c, .6), "C": c, "l": lit(c, .5), "c": dim(c, .3), "e": dim(c, .35), "N": GOLD if on else lit(t, .5), "u": lit(t, .4), "T": t, "v": dim(t, .35), "x": dim(t, .45), "w": CYAN if on else (44, 40, 60), "K": (34, 12, 22)}); sigil(im, SIG5, 18, y + 11, k)
    im.paste((0, 0, 0, 0), (0, 26, 32, 32)); return im


def siege_warden(f):                                      # he thrusts his fist up beside it and a whole keep rises out of the ground; gate sigil, battlements and windows light; it sinks when he lets go
    s = Scene("Unique", CRIM, f, sky=SKY); dusk(s, 18, 13, (92, 24, 34)); on = 5 <= f <= 12; k = [0, 0, 0, 0, 0, 1, 1, .8, .5, .8, .5, .8, .4, 0, 0, 0][f]
    if on: s.e.ellipse((9, 6, 27, 28), fill=(36, 14, 6)); s.bake()
    s.paste(keep(f, on, k)); ground(s); d = ImageDraw.Draw(s.im)
    [d.point((x, 27), fill=(214, 196, 190) if i % 3 else (168, 84, 60)) for i, x in enumerate(range(10, 28, 2))]      # the row of small stones at its foot
    if f in (1, 2): d.line((12, 26, 25, 26), fill=GOLD)    # the ground cracks open first
    if on: s.e.ellipse((15, 18, 21, 24), fill=(int(60 * k), int(34 * k), 0)); s.bake()
    if f in (2, 3, 4, 13, 14): p = Pen(); u = (.2, .5, .8)[(f - 2) % 11]; [p.oval(18 + q * (6.4 + 2 * u), 25.6 - u * 2, 1.9 - u, (190, 170, 172)) for q in ((-1, 1) if f > 2 else (1,))]; s.put(p)      # one puff at each foot
    rows = LOW if f in (0, 1, 15) else MID if f in (2, 14) else UP; j = (1 if f == 1 else 0) - (1 if f in (4, 5, 8, 9) else 0)
    px(s.im, rows[:13] if j > 0 else rows, 4, 11 + j + (1 if j > 0 else 0), {"l": W, "T": GOLD, "t": dim(GOLD, .3), "H": KNIGHT.hair, "h": dim(KNIGHT.hair), "S": KNIGHT.skin, "s": lit(STONE, .6) if rows is not UP else lit(STONE, .7), "z": STONE, "C": lit(CYAN, .5) if on else CYAN, "G": (232, 174, 60), "g": (150, 98, 36)})
    return s.done()


# ---------------------------------------------------------------- The Wall That Does Not Fall
MINI = ["...lTT...", "..HHHHh..", "..HHCHh..", "..SBSBs..", ".TSSSSst.", "TTGCCGttt", "SrGCCGtrs", "TrGGGGtrt", ".r.SSs.r.", "...G.g..."]
#        0   1   2   3   4   5  6  7  8  9 10 11  12  13  14  15
DOOR = [1,  1,  1, .75, .35, 0, 0, 0, 0, 0, 0, 0, 0, .12, .5, .85]
TEETH = [0, 0,  0,  0,  .2, .7, 1.15, 1, 1, 1, 1, 1, .9, .5, 0, 0]


def leaf(w, hot, right):                                  # one door: half of the gold ring on pale iron; squeezed as it swings
    p = Pen(); c = (112, 112, 130); p.rect(0, 0, 9, 32, c)
    for y in (9, 14, 20): p.rect(0, y, 9, y + 1, dim(c, .35))
    p.rect(8 if not right else 0, 0, 9 if not right else 1, 32, lit(c, .5)); im = shrink(p.im, False).crop((0, 0, 9, 32)); sg = Image.new("RGBA", (18, 32)); sigil(sg, [v[:5] + v[5] * 2 + v[6:] for v in SIG11], 9, 14, hot); half = sg.crop((9, 0, 18, 32) if right else (0, 0, 9, 32)); im.alpha_composite(half); return im.resize((max(2, round(w)), 32), 0)


def the_wall(f):                                          # a colossal gate: shadow things crowd the open doors, he lifts his arms, the doors slam and the two half sigils become one
    s = Scene("Ultimate", CRIM, f, sky=SKY); dusk(s, 16, 12); o = DOOR[f]; hot = [0, 0, 0, 0, .3, 1, 1, .9, .7, .8, .9, .7, .5, .3, .1, 0][f]; j = {5: 1, 6: -1}.get(f, 0)
    if 5 <= f <= 9: r = 8 + (f - 5) * 3.4; k = 1 - (f - 5) / 5; s.e.ellipse((16 - r, 15 - r, 16 + r, 15 + r), outline=tuple(int(v * k) for v in GOLD), width=2); s.bake()
    p = Pen(); c = (128, 126, 142); p.oval(16, 14 + j, 11.4, c, 10.6); p.rect(4.6, 14 + j, 27.4, 32, c); p.poly([(16, 3 + j), (22, 4.6 + j), (27.4, 12 + j), (27.4, 32), (24, 32), (24, 13 + j)], dim(c, .35)); p.line([(5.4, 30), (5.4, 13 + j), (8.6, 7 + j), (15, 4.4 + j)], lit(c, .6), 1); p.oval(16, 16 + j, 8.9, K, 9); p.rect(7.1, 16 + j, 24.9, 32, K); s.put(p)
    m = Image.new("L", (32, 32)); md = ImageDraw.Draw(m); md.ellipse((8, 8 + j, 23, 24 + j), fill=255); md.rectangle((8, 16 + j, 23, 31), fill=255)
    inner = Image.new("RGBA", (32, 32), (58, 10, 26, 255)); q = ImageDraw.Draw(inner); q.ellipse((9, 9, 22, 24), fill=(150, 30, 34)); q.ellipse((11, 12, 20, 24), fill=(222, 84, 40)); u = {0: 1, 1: 2, 2: 3, 3: 4, 15: 0, 14: 0}.get(f, 3)
    for x, y, c2 in ((8, 18, (52, 26, 78)), (18, 17, (52, 26, 78)), (13, 14, (34, 16, 54))): q.ellipse((x - 1, y - u - 1, x + 6, y + 14), fill=c2); [inner.putpixel((x + e, y - u + 2), (255, 226, 90, 255) if e % 3 else (255, 120, 60, 255)) for e in (0, 1, 4, 5)]
    for x0, right in ((8, False), (24, True)): w = 8 * (1 - .78 * o); l = leaf(w, hot, right); inner.paste(l, (x0 - l.width if right else x0, j))
    q = ImageDraw.Draw(inner); o == 0 and q.line((15, 0, 15, 9 + j), fill=K); s.im.paste(inner, (0, 0), m); d = ImageDraw.Draw(s.im)
    if o == 0: [s.im.putpixel((x, y), mix(s.im.getpixel((x, y)), (70, 66, 84), .55) + (255,)) for y in range(17, 26) for x in range(11, 21) if s.im.getpixel((x, y))[:3] != K]      # the sigil dims behind his head
    [d.point(v, fill=(150, 80, 54) if i % 3 else (190, 116, 82)) for i, v in enumerate((X, Y + j) for X, Y in ((6, 9), (5, 10), (7, 8), (25, 9), (26, 10), (24, 8)))]      # the shipped icon's rust-brown corner stones
    if hot > .3: s.e.ellipse((10, 8, 21, 19), fill=(int(20 * hot), int(12 * hot), 0)); s.bake()
    if f == 5: s.e.rectangle((14, 6, 17, 28), fill=(200, 170, 110)); s.bake()
    d = ImageDraw.Draw(s.im); d.rectangle((4, 27, 27, 28), fill=(58, 34, 44)); d.line((4, 26, 27, 26), fill=(120, 84, 88))
    if TEETH[f]: p = Pen(); [spike(p, x, 28, x, 28 - 8.4 * TEETH[f], 2.8) for x in (7, 10.4, 21.6, 25)]; s.put(p)
    if 5 <= f <= 8: p = Pen(); dust(p, 16, 27, (f - 4) / 5, (196, 184, 190), 6); s.put(p)
    up = 3 <= f <= 11; rows = MINI if not up else MINI[:4] + ["TTSSSSstt", ".TGCCGtt.", ".rGCCGtr.", ".rGGGGtr.", ".r.SSs.r.", "...G.g..."]
    if up: rows = ["S..lTT..s", "TrHHHHhrt"] + MINI[2:4] + rows[4:]
    px(s.im, rows, 12, 18 + (f in (5, 6)), {"l": W, "T": GOLD, "t": dim(GOLD, .3), "H": KNIGHT.hair, "h": dim(KNIGHT.hair), "C": CYAN, "S": KNIGHT.skin, "s": dim(KNIGHT.skin), "B": W if up else (40, 200, 240), "G": (222, 164, 54), "g": (150, 98, 36), "r": CRIM})
    return s.done()


# ---------------------------------------------------------------- Holding the Tide of Shadow
#       0  1  2  3   4   5   6   7   8  9 10 11 12 13 14 15
OX = [ 0, 0, 0, 0, -2, -2, -2, -2, -1, 2, 2, 1, 1, 0, 0, 0]      # he and the shield: driven back by the hit, then thrust forward
WAVE = [(24.6, 23, 17.6), (24.2, 21.4, 13), (23.6, 19, 8.6), (23, 16.4, 6), (21, 13.4, 5), (20.8, 12.6, 5.4), (20.8, 12.4, 5), (20.8, 12.6, 5.4), (21.6, 13.6, 5), None, None, None, (25, 25, 21.6), (24.4, 24, 21), (24.4, 24, 20.4), (24.6, 23.6, 19.4)]      # foot of the wave, tip of its hook, top


def tide(s, x, tx, top, t):                               # a curling wave: light violet rim, dark core, a hooked crest with foam that leans over the shield
    w = sin(tau * t * 2) * .5; h = min(1, (27 - top) / 18); rim, core = lit(SHADOW, .22), (44, 22, 88)
    p = Pen(); p.poly([(x - 1, 29), (x + 1.4 + w, 22), (x + 2, top + 9 * h), (x + .6, top + 5.4 * h), (x - 2 * h, top + 4 * h), (tx + 1.4, top + 4.4 * h), (tx - .2, top + 7.4 * h + w), (tx - .8, top + 3.6 * h), (tx + 1.6, top + 1 * h), (x - .6, top - .4), (x + 4, top), (34, top + 2), (34, 29)], rim)
    p.poly([(x + 1.6, 29), (x + 3.2 + w, 22), (x + 3.8, top + 9 * h), (x + 2.2, top + 4.8 * h), (x - 1, top + 2.6 * h), (x + 2, top + 1.7), (34, top + 4), (34, 29)], core); p.line([(x + 6.4, 28), (x + 7 + w, top + 11 * h + 2)], SHADOW, 1)
    p.line([(tx - .1, top + 5.6 * h + w), (tx, top + 3.4 * h), (tx + 2, top + 1.3 * h), (x, top + .3), (x + 3.4, top + .7)], (236, 230, 255), 1.3); s.put(p)
def eyes(s, x, y, big=True): px(s.im, ["R..R", "rR.Rr"[:4]] if not big else ["R...R", "rR.Rr"], x, y, {"R": (255, 84, 92), "r": (255, 176, 150)}, False)
def recoil(s, f):                                         # the wave thrown back: its crest bends over to the right, breaks off and falls
    rim, core, foam = lit(SHADOW, .22), (44, 22, 88), (236, 230, 255); x, top = [(24.6, 6), (25, 12), (24.6, 18)][f - 9]
    p = Pen(); p.poly([(x - .6, 29), (x - .6, top + 6), (x - 3 if f == 9 else x, top + 1.6), (x + 1, top - .4), (34, top + 4), (34, 29)], rim); p.poly([(x + 1, 29), (x + .8, top + 5), (x + 1.4, top + 2.2), (34, top + 6), (34, 29)], core); p.line([(x - 2.4 if f == 9 else x + .4, top + 1.2), (x + 1, top + .3), (29, top + 3)], foam, 1.3); s.put(p)
    if f == 10: p = Pen(); q = [(18.6, 7.6), (20.4, 5), (23.4, 4.4), (26, 6), (27, 9.6), (24.4, 7.6), (21.6, 7)]; p.poly(q, rim); p.line(q[:4], foam, 1); s.put(p)      # the hook, torn off, flips over to the right
    p = Pen(); [p.oval(X, Y, r, c) for X, Y, r, c in [((18, 6, 1.4, rim), (20, 4.8, .9, foam)), (), ((25.6, 11, 1.3, rim), (23.4, 13.6, .8, foam))][f - 9]]; s.put(p)


KNEEL = ["..RRRr......", ".RRRrlTt....", "RRr.HHHHH...", "Rr.LLHHHCh..", "r..LHHHHCh..", "...HHSSSSs..", "...HSWBSWB..", "...hSSSSSs..", "....SMMSs..."]
TORSO = ["..TTtGGGGg..", ".TLTtGGCCGGA", ".tTtTGCCGGGA", "..tGGGGGg..."]
LEGS = ["...TTTTTt...", "..dddLLLKK..", ".ddd.DDDKK..", ".ddd....LD..", "kddd....LD..", "kkddKK..KKK."]
def kneel(s, x, y, tuck, talk, glow):                     # down on one knee behind the shield: back knee and shin on the ground, front knee up, foot planted
    g = (222, 164, 54); leg = lit(KNIGHT.leg, .3); c = {"R": CRIM, "r": DEEP, "l": W, "T": GOLD, "t": dim(GOLD, .35), "H": KNIGHT.hair, "L": lit(KNIGHT.hair, .4), "h": dim(KNIGHT.hair), "S": KNIGHT.skin, "s": dim(KNIGHT.skin, .3), "C": CYAN, "W": CYAN if glow else W, "B": W if glow else KNIGHT.eye, "M": (110, 24, 40) if talk else KNIGHT.skin, "G": g, "g": dim(g), "A": (150, 156, 172)}
    px(s.im, LEGS, x, y + 13, c | {"D": leg, "L": lit(leg, .4), "d": dim(leg, .4), "K": GOLD, "k": dim(GOLD, .35)}); px(s.im, TORSO, x + tuck, y + 9, c | {"L": lit(GOLD, .6)}); px(s.im, KNEEL, x + tuck, y, c)


def holding_the_tide(f):                                  # on one knee behind the gate shield: the tide curls over and drives him back, he holds, then his sigil thrusts it back
    s = Scene("Ultimate", CRIM, f, sky=SKY); dusk(s, 20, 13, (62, 44, 122), (14, 8, 30)); press = 4 <= f <= 8; push = 9 <= f <= 11; hot = [.1, .1, .1, .2, .5, .5, .6, .8, 1, 1, .9, .7, .5, .3, .2, .1][f]; ox = OX[f]
    if push: s.e.ellipse((14, 8, 27, 28), fill=(40 - (f - 9) * 10, 26 - (f - 9) * 6, 4)); s.bake()
    ground(s, (96, 74, 104)); kneel(s, 4 + ox, 8, 1 if press or push else 0, f in (8, 9, 10), hot > .5)
    gx = 18 + ox; s.put(gate(gx + .5, 9, 4.3, 18)); sigil(s.im, SIG5, gx, 18, hot); px(s.im, ["w", "w", "w"], gx - 2, 21, {"w": (244, 226, 226)}, False)
    if WAVE[f]:
        x, tx, top = WAVE[f]; tide(s, x, tx, top, s.t)
        if 1 <= f <= 3: eyes(s, x + 1.6, top + 8, False)
        if 4 <= f <= 8: eyes(s, x + 2.4, top + 8)
        if 4 <= f <= 8: eyes(s, x + 2.4, top + 14)
    else: recoil(s, f); f == 9 and eyes(s, 25, 15, False)
    if f in (4, 5): p = Pen(); burst(p, gx + 3.6, 11, 4 - (f - 4) * 1.4, (190, 164, 255), 8, .2); s.put(p, False)
    if f in (6, 7, 8): p = Pen(); [p.oval(gx + a, 8.6 - (f - 6) * .5 * b, .9, (236, 230, 255)) for a, b in ((-3, 1), (2, 2))]; s.put(p, False)      # foam running over the rim
    if f in (9, 10): p = Pen(); slash(p, gx + 1, 17, 5 + (f - 9) * 1.6, .35, pi - .35, 2.4, GOLD); s.put(p, False)
    if hot > .6: s.e.ellipse((gx - 4, 14, gx + 4, 22), fill=(50, 32, 6))
    return s.done()


ICONS = [("bulwark_gate_slam", "Gate Slam", "Extra", "He rams the gate shield forward: foes in front are shoved back and held for a heartbeat.", gate_slam),
         ("bulwark_bannerfall", "Bannerfall", "Extra", "He plants a torn banner in the rubble: he and the allies near him stand firm (Resistance).", bannerfall),
         ("bulwark_sigil_wall", "Sigil Wall", "Extra", "Three panels of sigil-lit iron rise in front of him: absorption hearts, and foes close by are pushed off.", sigil_wall),
         ("bulwark_rubble_quake", "Rubble Quake", "Extra", "His gauntlet slams the ground: a ring of cracked stone slows and rattles every foe.", rubble_quake),
         ("bulwark_unbroken_gate", "Unbroken Gate", "Unique", "A foe's sword strikes the gate and snaps; the sigil answers with eight rays. One toggle, eight passives, seven actives.", unbroken_gate),
         ("bulwark_siege_warden", "Siege Warden", "Unique", "He thrusts his fist up and a whole keep rises beside him. One toggle, five passives, five actives.", siege_warden),
         ("bulwark_wall_that_does_not_fall", "The Wall That Does Not Fall", "Ultimate", "A colossal gate behind him slams shut on the horde; the two half sigils become one. Two passives, three actives.", the_wall),
         ("bulwark_holding_the_tide", "Holding the Tide of Shadow", "Ultimate", "On one knee behind the shield he holds back a tide of shadow, then throws it back. Two passives, three actives.", holding_the_tide)]
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else HERE; done = []
    for sid, name, kind, line, fn in ICONS: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "still")
    sheet(done, os.path.join(out, "sheet"), "The Last Bulwark icons (scripted pixel art, preview only)", steps=(3, 6, 9, 13))
