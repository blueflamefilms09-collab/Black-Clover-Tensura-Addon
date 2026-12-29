"""The small icons of the avatar menus (races, powers, the hub, the cloud), same kit and frames as skill_icons.py (scripted pixel art, our own drawings).
usage: python tools/avatar/menu_icons.py <out folder> [--mod]     --mod also writes them into the mod's textures"""
import json, os, sys; sys.dont_write_bytecode = True
from skill_icons import *

SKINMAP = ["....SSSSSS....", "..SSSSSSSSSS..", ".SSSSSSSSSSSS.", ".SSSSSSSSSSSS.", "SSSSSSSSSSSSSS", "SSSSSSSSSSSSSs", "SSSSSSSSSSSSSs", "SSKKKSSSSKKKSs", "SSWEESSSSWEESs", "SSWEeSSSSWEeSs", "SSSSSSSSSSSSss", ".SSSSSMMSSSSs.", "..SSSSSSSSss..", "....ssssss...."]
SHUT = {8: "SSSSSSSSSSSSSs", 9: "SSKKKSSSSKKKSs", 7: "SSSSSSSSSSSSSs"}
TOP = ["....LLHHHHHH....", "..LLHHHHHHHHDD..", ".LLHHHHHHHHHHDD.", ".LHHHHHHHHHHHHD.", "LHHHHHHHHHHHHHHD", "LHHHHHDHHHHDHHDD"]
HAIR = {                                                  # 16 wide, drawn one pixel left and two above the face
    "fringe": TOP + ["LHHHD.HHD.HHDHDD", "LHHD..HD...HD.HD", "LHD...........HD", "LH............HD", "HH............DD", "H..............D"],
    "long": TOP + ["LHHHD.HHD.HHDHDD", "LHHD..HD...HD.HD"] + ["LHD..........DHD"] * 2 + ["LHH..........HHD"] * 4 + ["LHHH........HHHD"] * 3 + [".LHH........HHD."],
    "parted": ["....LLHHHHHH....", "..LLHHHHDHHHHD..", ".LLHHHHDDHHHHHD.", ".LHHHHD..DHHHHD.", "LHHHHD....DHHHHD", "LHHHD......DHHHD", "LHHD........DHHD", "LHD..........DHD"] + ["LHD..........DHD"] * 4 + ["LHH..........HHD"] * 4 + [".LH..........HD."],
    "spiky": ["..L....L....H...", "..LL..LLH..HH..H", ".LLHLLHHHHHHHDHD", "LLHHHHHHHHHHHHDD", ".LHHHHHHHHHHHHDD", "LHHHHDHHHDHHDHDD", "LHHD.HHD.HD.HHDD", "LHD...HD.....DHD", "LD............DD"],
    "swept": ["......LLHHHH....", "...LLLHHHHHHHD..", "..LLHHHHHHHHHHD.", ".LLHHHHHHHHHHHD.", "LLHHHHHHDDHHHHDD", "LHHHHD......HHHD", "LHHD.........HHD", "LHD...........HD", "LD............DD"],
}


def scene(f, kind="Extra", rim=TEAL, sky=(30, 104, 160), back="plain"): return Scene(kind, rim, f, back, sky=sky)


def coat(s, c, trim=GOLD): p = Pen(); p.poly([(10, 21), (22, 21), (27, 24.5), (28, 29), (4, 29), (5, 24.5)], c); p.poly([(16, 21), (22, 21), (27, 24.5), (28, 29), (16, 29)], dim(c, .3)); p.line([(11, 21.5), (16, 26.5), (21, 21.5)], trim, 1.4); s.put(p)


def face(s, skin, hair, eye, style, shut=False, y=9, mouth=(168, 72, 84), white=W, split=None):
    rows = [SHUT.get(i, r) if shut else r for i, r in enumerate(SKINMAP)]; tone = lambda c: {"S": c, "s": dim(c, .24), "K": dim(c, .72), "W": white, "E": eye, "e": lit(eye, .5), "M": mouth}
    px(s.im, rows, 9, y, tone(skin))
    if style: px(s.im, HAIR[style], 8, y - 2, {"H": hair, "L": lit(hair, .4), "D": dim(hair, .34)})


blink = lambda f: f in (9, 10)
def ears(s, c, up, ln=5, w=2.4, y=17):                    # pointed ears; up = how far the tips rise
    for q in (-1, 1): p = Pen(); x = 16 + q * 6.4; p.poly([(x, y - w), (x + q * ln, y - up), (x, y + w)], c if q < 0 else dim(c, .2)); p.poly([(x, y - w * .3), (x + q * ln * .7, y - up * .7), (x, y + w * .5)], dim(c, .4)); s.put(p)
def horns(s, c, h=6, x=5, lean=2, y=9):
    for q in (-1, 1): p = Pen(); p.poly([(16 + q * (x - 1.6), y + 1.5), (16 + q * (x + lean), y - h), (16 + q * (x + 1.8), y + 2)], c if q < 0 else dim(c, .25)); s.put(p)
def wings(s, c, u, feather=False):
    for q in (-1, 1):
        p = Pen(); X = lambda v: 16 + q * v; k = c if q < 0 else dim(c, .2)
        if feather: [p.poly([(X(5), 19 - i * 2), (X(12.4 - i * .7), 9 + i * 3.6 - u), (X(12.4 - i * 1.4), 13 + i * 3.6 - u)], (lit(k, .5), k, dim(k, .2), dim(k, .4))[i]) for i in (3, 2, 1, 0)]
        else: p.poly([(X(5), 20), (X(8), 8 - u), (X(12.6), 5 - u), (X(11.6), 11), (X(12.6), 14), (X(10), 15), (X(10.4), 19), (X(7), 18)], k); p.line([(X(6), 18), (X(8.4), 9 - u), (X(12.4), 5.5 - u)], lit(k, .35), .9)
        s.put(p)


def human(f): s = scene(f); coat(s, (58, 88, 140)); face(s, (240, 196, 160), (124, 78, 46), (60, 130, 220), "fringe", blink(f)); return s.done()
def elf(f): s = scene(f); coat(s, (46, 120, 74)); g = (248, 214, 180); ears(s, g, 5 + (f in (3, 4)), 5.6); face(s, g, (244, 206, 96), (54, 178, 96), "parted", blink(f)); return s.done()
def goblin(f): s = scene(f); coat(s, (126, 84, 50)); g = (116, 180, 68); ears(s, g, 3 + (f in (3, 4, 7, 8)), 6, 3.2); face(s, g, (62, 86, 40), (255, 206, 50), "swept", blink(f), white=(255, 240, 170)); px(s.im, ["W..W"], 14, 21, {"W": W}, False); return s.done()
def ogre(f): s = scene(f); coat(s, (80, 48, 72)); horns(s, BONE, 5.4, 4, .8, 8); face(s, (212, 82, 66), (34, 28, 44), (255, 214, 90), "spiky", blink(f), y=10); px(s.im, ["W....W"], 13, 21, {"W": W}, False); return s.done()
def orc(f):
    s = scene(f); coat(s, (96, 70, 58), STEEL); g = (112, 138, 82); ears(s, g, 2, 4, 2); face(s, g, (104, 40, 36), (232, 56, 48), None, blink(f)); p = Pen(); p.poly([(13, 13), (12, 4.5), (14.6, 6.4), (16, 3.6), (17.6, 6.4), (20, 4.5), (19, 13)], (150, 52, 42)); s.put(p)
    px(s.im, ["W......W", "W......W"], 12, 19 + (f in (12, 13)), {"W": (255, 246, 222)}, False); px(s.im, ["kkkkkk"], 13, 21, {"k": (62, 74, 48)}, False); return s.done()
def beastfolk(f):
    s = scene(f); coat(s, (110, 62, 46)); o = (232, 146, 66); tw = f in (4, 5)
    for q in (-1, 1): p = Pen(); x = 16 + q * 5; p.poly([(x - 3.2, 11), (x + q * (3 + tw), 3.6), (x + 3.2, 13)], o if q < 0 else dim(o, .22)); p.poly([(x - 1.3, 11), (x + q * (2 + tw), 6), (x + 1.4, 12)], (250, 190, 170)); s.put(p)
    face(s, o, (176, 92, 40), (255, 214, 60), "swept", blink(f)); px(s.im, ["..WKKW..", ".WWKKWW.", ".WWWWWW.", "..WKKW.."], 12, 18, {"W": (255, 238, 214), "K": (52, 28, 30)}, False); return s.done()
def lizardman(f):
    s = scene(f, sky=(96, 88, 40)); coat(s, (128, 84, 44)); g = (52, 158, 134); p = Pen()
    for i in range(5): x = 16 + (i - 2) * 3.4; p.poly([(x - 2.2, 14), (x + (i - 2) * .8, 3.6 + abs(i - 2) * 1.7), (x + 2.2, 14)], (238, 142, 60) if i % 2 == 0 else (206, 96, 44))
    s.put(p); face(s, g, g, (255, 210, 60), None, blink(f), white=(255, 236, 150)); px(s.im, ["l.l..l.l.l", ".l..l.l..l"], 11, 11, {"l": lit(g, .3)}, False); p = Pen(); p.oval(16, 21.4, 5.4, lit(g, .22), 2.2); s.put(p, False); px(s.im, ["kKkkKk", "......", "kkkkkkk", ".W...W"], 13, 20, {"K": (18, 52, 50), "k": dim(g, .3), "W": W}, False)
    if f in (4, 5, 6): px(s.im, ["R", "R", "R"], 16, 22, {"R": (240, 84, 100)}, False); px(s.im, ["R.R"], 15, 25, {"R": (240, 84, 100)}, False)
    return s.done()
def merfolk(f):
    s = scene(f, sky=(20, 60, 170)); coat(s, (238, 128, 130), (255, 230, 200)); g = (150, 214, 232); fin = (255, 140, 150); u = f in (3, 4, 5)
    for q in (-1, 1): p = Pen(); x = 16 + q * 6; [p.poly([(x, 14 + i * 2.4), (x + q * (6 - i * .5), 10.4 + i * 3.4 - u), (x, 17 + i * 1.6)], fin if i % 2 == 0 else dim(fin, .25)) for i in range(3)]; s.put(p)
    face(s, g, (36, 134, 190), (30, 90, 200), "long", blink(f))
    for i, x in enumerate((5, 26, 24)): px(s.im, ["b"], x, 27 - (f + i * 6) % 16 * 1.4, {"b": (214, 246, 255)}, False)
    return s.done()
def harpy(f): s = scene(f); wings(s, (244, 132, 178), 1.6 * sin(tau * s.t), True); coat(s, (250, 226, 214)); face(s, (250, 212, 190), (244, 108, 164), (240, 176, 40), "spiky", blink(f)); return s.done()
def slime(f):
    s = scene(f, sky=(120, 90, 30)); q = sin(tau * s.t); c = (62, 156, 240); w, h = 10 + .8 * q, 8.6 - .9 * q; b = 27.4; p = Pen(); p.oval(16, b - h * .86, w, dim(c, .32), h); p.poly([(16 - w * .62, b - h * 1.4), (16 + .8 * q, b - h * 2.45), (16 + w * .62, b - h * 1.4)], c); p.oval(15.5, b - h * .96, w * .9, c, h * .88); s.put(p)
    p = Pen(); p.oval(11.4, b - h * 1.5, 2.3, lit(c, .6), 1.7); p.oval(10.8, b - h * 1.55, 1, W); s.put(p, False); y = round(b - h * 1.02)
    px(s.im, ["......", "KK..KK"] if blink(f) else ["WK..WK", "KK..KK"], 13, y, {"K": (14, 34, 90), "W": W}, False); px(s.im, ["m..m", ".mm."], 14, y + 3, {"m": (18, 58, 134)}, False); return s.done()
def dwarf(f):
    s = scene(f); coat(s, (96, 82, 90)); face(s, (240, 186, 148), (206, 92, 34), (80, 120, 160), None, blink(f), y=8); b = (222, 104, 38); w = .5 * sin(tau * s.t); p = Pen()
    p.poly([(8, 16), (11, 18.4), (21, 18.4), (24, 16), (24, 22), (20 + w, 27.4), (16 + w, 29), (12 + w, 27.4), (8, 22)], b); p.poly([(16, 18.4), (21, 18.4), (24, 16), (24, 22), (20 + w, 27.4), (16 + w, 29)], dim(b, .22)); p.line([(12, 20), (13 + w, 26)], lit(b, .4), .9); p.line([(16, 21), (16 + w, 27)], lit(b, .3), .9); s.put(p); px(s.im, ["bbbbbbbb", ".b.MM.b."], 12, 18, {"b": lit(b, .25), "M": (130, 40, 44)}, False)
    p = Pen(); p.poly([(7.4, 13), (8, 8.4), (11, 5.2), (16, 4.2), (21, 5.2), (24, 8.4), (24.6, 13)], STEEL); p.poly([(16, 4.2), (21, 5.2), (24, 8.4), (24.6, 13), (16, 13)], dim(STEEL, .25)); p.rect(7, 11.4, 25, 13.4, GOLD); p.rect(15, 4, 17, 14, GOLD); s.put(p); return s.done()
def giant(f):
    s = scene(f, sky=(70, 110, 150)); g = (196, 158, 118); p = Pen(); p.poly([(8, 20), (24, 20), (29, 23), (29, 29), (3, 29), (3, 23)], (120, 92, 70)); s.put(p); face(s, g, (88, 70, 60), (96, 226, 255), "swept", blink(f)); p = Pen(); p.rect(8, 12.4, 24, 15.4, dim(g, .2)); p.rect(8, 12.4, 24, 13.2, lit(g, .3)); s.put(p)
    px(s.im, ["CC", ".CC", "..C"], 19, 9, {"C": dim(g, .55)}, False); p = Pen(); [p.box(x, y, 5, 4.4, (142, 146, 156)) for x, y in ((3.6, 21), (23.4, 21))]; s.put(p); return s.done()
def wight(f):
    s = scene(f, sky=(26, 90, 70)); p = Pen(); [tongue(p, x, 27, h + 1.6 * sin(tau * (s.t * 2 + i * .3)), 6, s.t * 2 + i * .3, ((20, 110, 70), (64, 220, 120), (210, 255, 190))) for i, (x, h) in enumerate(((8, 17), (24, 17), (16, 23)))]; s.put(p); b = (236, 230, 208)
    px(s.im, ["...LLBBBBB...", ".LLBBBBBBBBd.", "LLBBBBBBBBBBd", "LBBBBBBBBBBBd", "LBKKKBBBKKKBd", "LBKGKBBBKGKBd", "LBKKKBKBKKKBd", ".BBBBKKKBBBd.", "..BBBBBBBBd..", "...BKBKBKd...", "...BBBBBBd..."], 10, 10 + (f in (4, 5, 12, 13)), {"L": W, "B": b, "d": dim(b, .3), "K": (24, 30, 34), "G": (120, 255, 150) if not blink(f) else (30, 90, 54)})
    p = Pen(); p.poly([(10, 24), (22, 24), (28, 27), (28, 30), (4, 30), (4, 27)], (46, 48, 62)); s.put(p); return s.done()
def vampire(f):
    s = scene(f, sky=(120, 24, 44)); p = Pen(); [p.poly([(16 + q * 3, 27), (16 + q * 8, 12), (16 + q * 12.6, 9.6), (16 + q * 11.6, 27)], (190, 30, 48) if q < 0 else (138, 18, 40)) for q in (-1, 1)]; s.put(p); coat(s, (34, 28, 42), (200, 34, 52)); face(s, (240, 224, 226), (226, 226, 240), (232, 30, 50), "swept", blink(f)); px(s.im, ["W..W", "W..W"], 14, 21, {"W": W}, False); px(s.im, ["R"], 17, 23 + f % 8 // 2, {"R": (232, 30, 50)}, False); return s.done()
def daemon(f): s = scene(f, sky=(90, 30, 120)); wings(s, (196, 40, 56), 1.8 * sin(tau * s.t)); coat(s, (44, 34, 54), (214, 48, 66)); horns(s, (214, 190, 170), 5, 4.4, 2.6, 8); face(s, (232, 208, 224), (104, 62, 160), (240, 40, 60), "fringe", blink(f)); return s.done()


MINI = [".LLHHH.", "LHHHHHD", "HHSHHSD", "HKSSKSD", ".SSSSs.", "LHHHHHD", "SHHHHDs", ".HH.HD."]          # a tiny person: hair and clothes of its colour
def mini(s, x, y, c): px(s.im, MINI, x, y, {"H": c, "L": lit(c, .5), "D": dim(c, .32), "S": (250, 214, 184), "s": (206, 150, 130), "K": (30, 24, 50)})
def god(f, back="rays"): return scene(f, "Ultimate", VIOLET, (110, 40, 210), back)


def legion(f):                                            # five of them, marching in step
    s = god(f)
    for i, (x, y, c) in enumerate(((5, 7, VIOLET), (12, 5, GREEN), (20, 7, PINK), (7, 16, ORANGE), (17, 16, TEAL))): mini(s, x, y + (1 if (f // 4 + i) % 2 else 0) + (2 if i > 2 else 0), c)
    return s.done()
def barrage(f):                                           # blows of every colour rain on one foe
    s = god(f); hit = f % 4 == 3; s.paste(tint(foe(19.6, 27.4), W, .75) if hit else foe(19.6, 27.4), 1 if hit else 0)
    for i, c in enumerate((TEAL, ORANGE, PINK, GREEN)):
        u = ((f + i * 4) % 16) / 7
        if u <= 1.15: x1, y1 = -2 + 18 * u, (2, 9, 14, 20)[i] + (15 - (2, 9, 14, 20)[i]) * u; p = Pen(); p.line([(x1 - 8, y1 - (4, 2, 0, -2)[i]), (x1, y1)], c, 2.4); p.line([(x1 - 4, y1 - (2, 1, 0, -1)[i]), (x1, y1)], W, 1.2); s.put(p)
    if hit: p = Pen(); burst(p, 14.5, 15, 5.6, GOLD, 8, f); s.put(p)
    return s.done()
def body_swap(f):                                         # two bodies trade places round a gold ring
    s = god(f); a = pi * ease(span(f, 3, 8)) + pi * ease(span(f, 11, 16)); p = Pen(); ring(p, 16, 16, 10, 10, (255, 214, 110), 1.3); s.put(p)
    for q in (0, pi): b = a + q + pi / 2 + .5; x, y = 16 + 10 * sin(b), 16 - 10 * cos(b); p = Pen(); p.poly([(x + 3 * cos(b), y + 3 * sin(b)), (x - 2 * cos(b) + 2.6 * sin(b), y - 2 * sin(b) - 2.6 * cos(b)), (x - 2 * cos(b) - 2.6 * sin(b), y - 2 * sin(b) + 2.6 * cos(b))], GOLD); s.put(p)
    for q, c in ((0, TEAL), (pi, ORANGE)): mini(s, 12.5 + 6 * cos(a + q), 12 + 5 * sin(a + q), c)
    return s.done()
def two_faces(f):                                         # one head: half calm maker, half daemon
    s = god(f); coat(s, (70, 44, 120)); p = Pen(); p.poly([(19.4, 10), (24.4, 3.6), (23.4, 12)], BONE); s.put(p); a, b = s.im.copy(), s.im.copy(); keep = s.im
    s.im = a; face(s, FACE, (232, 230, 255), (60, 150, 230), "fringe", blink(f)); a = s.im; s.im = b; face(s, (206, 44, 58), (40, 26, 44), (255, 226, 80), "spiky", False, white=(255, 170, 60)); b = s.im
    a.paste(b.crop((16, 0, 32, 32)), (16, 0)); s.im = a; d = ImageDraw.Draw(s.im); d.line((16, 6, 16, 23), fill=(255, 236, 160) if f % 8 < 4 else W); s.e.rectangle((20, 17, 21, 18), fill=(70, 30, 0) if f % 8 < 4 else (120, 60, 0)); return s.done()
def power_lending(f):                                     # a ball of light passes from one to the other
    s = god(f); mini(s, 4, 18, ORANGE); u = ease(span(f, 1, 9)); got = f >= 9; mini(s, 20, 18, mix(TEAL, W, .6) if f in (9, 10) else TEAL); p = Pen()
    [p.oval(8 + 15 * v, 15 - 8 * sin(pi * v), .55, (255, 226, 130)) for v in (.0, .17, .34, .5, .66, .83, 1)]; s.put(p, False)
    if not got: x, y = 8 + 15 * u, 15 - 8 * sin(pi * u); s.e.ellipse((x - 5, y - 5, x + 5, y + 5), fill=(60, 40, 10)); s.bake(); p = Pen(); p.ball(x, y, 3.6, GOLD); s.put(p)
    else: v = span(f, 9, 14); s.e.ellipse((23 - 4 - 6 * v, 21 - 4 - 6 * v, 23 + 4 + 6 * v, 21 + 4 + 6 * v), outline=tuple(int(k * (1 - v)) for k in GOLD), width=2)
    return s.done()
def convergence(f):                                       # the souls spiral into one body and it flares
    s = scene(f, "Unique", TEAL, (30, 110, 190), "rays"); u = span(f, 0, 9); on = f >= 9; p = Pen(); ring(p, 16, 26, 9, 2, TEAL, 1); s.put(p, False)
    if on: s.e.ellipse((6, 5, 26, 27), fill=tuple(int(v * (1 - span(f, 9, 16)) * .6) for v in (200, 240, 220))); s.bake()
    px(s.im, [r.replace("t", "T") for r in AVATAR], 10, 11, BODY | ({"E": W} if on else {}))
    if not on: [px(s.im, SOUL, 14 + (12 - 9 * u) * sin(a), 14 - (11 - 8 * u) * cos(a), {"l": lit(c, .5), "x": c, "o": W}) for c, a in ((c, tau * (i / 5 + u * .6)) for i, c in enumerate(SOULS))]
    else: r = 6 + 9 * span(f, 9, 15); [s.im.putpixel((round(16 + r * sin(tau * i / 10)), round(16 - r * cos(tau * i / 10))), SOULS[i % 5] + (255,)) for i in range(10)]
    return s.done()
def mind_hub(f):                                          # the one mind: an eye that looks at each of its selves in turn
    s = scene(f, "Unique", TEAL, (30, 110, 190), "rays"); at = [(16 + 10 * sin(tau * i / 5), 16 - 10 * cos(tau * i / 5)) for i in range(5)]; n = f // 3 % 5; shut = f == 15
    for i, (x, y) in enumerate(at): p = Pen(); p.line([(16, 16), (x, y)], mix(SOULS[i], W, .5) if i == n else dim(SOULS[i], .35), 1.1); s.put(p, False)
    for i, (x, y) in enumerate(at): px(s.im, SOUL, x - 2, y - 2, {"l": lit(SOULS[i], .5), "x": SOULS[i], "o": W})
    p = Pen(); p.poly([(6.4, 16), (10, 12), (16, 10.4), (22, 12), (25.6, 16), (22, 20), (16, 21.6), (10, 20)], (240, 246, 255) if not shut else (222, 170, 140)); s.put(p); dx, dy = (at[n][0] - 16) * .22, (at[n][1] - 16) * .14
    if shut: p = Pen(); p.line([(7.5, 16.6), (16, 18.4), (24.5, 16.6)], K, 1.3); s.put(p, False)
    else: p = Pen(); p.oval(16 + dx, 16 + dy, 4.4, (16, 108, 128)); p.oval(16 + dx, 16 + dy, 3.4, TEAL); p.oval(16 + dx, 16 + dy, 1.9, K); p.oval(14.8 + dx, 14.8 + dy, 1, W); s.put(p, False)
    return s.done()
def avatar_cloud(f):                                      # things rise out of the chest into the cloud
    s = scene(f, sky=(40, 120, 200)); u = f / F
    for i, c in enumerate((GOLD, TEAL, PINK)): v = (u + i / 3) % 1; y = 22 - 10 * v; px(s.im, [".c.", "cWc", ".c."], 14 + (i - 1) * 4, y, {"c": c, "W": W})
    p = Pen(); c = (150, 92, 48); p.rect(8, 20, 24, 28, dim(c, .2)); p.rect(8, 20, 24, 23.4, c); p.rect(8, 23, 24, 24, GOLD); p.rect(14.6, 22, 17.4, 25.6, GOLD); p.rect(8, 20, 9.2, 28, GOLD); p.rect(22.8, 20, 24, 28, GOLD); s.put(p); w = .6 * sin(tau * u); p = Pen()
    [p.oval(x + w, y + 1, r, (150, 180, 224)) for x, y, r in ((9, 12, 3.8), (14, 9, 4.8), (20, 9.4, 4.4), (24, 12.4, 3.2))]; [p.oval(x + w, y, r, (244, 250, 255)) for x, y, r in ((9, 11.6, 3.4), (14, 8.4, 4.4), (20, 9, 3.9), (23.6, 12, 2.7))]; p.rect(8 + w, 11, 24 + w, 14, (244, 250, 255)); s.put(p); return s.done()


RACES = (human, goblin, orc, beastfolk, lizardman, merfolk, harpy, slime, elf, dwarf, ogre, giant, wight, vampire, daemon)
ALL = {"race_" + d.__name__: d for d in RACES} | {d.__name__: d for d in (mind_hub, legion, barrage, body_swap, two_faces, convergence, power_lending, avatar_cloud)}
if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True); mod = os.path.join(MOD_ICONS, "avatars_path"); fr = {}
    for n, d in ALL.items():
        fr[n] = [d(f).convert("RGB") for f in range(F)]; st = Image.new("RGB", (32, 32 * F)); [st.paste(x, (0, 32 * i)) for i, x in enumerate(fr[n])]
        for to in (out, mod) if "--mod" in sys.argv else (out,): st.save(os.path.join(to, n + ".png"), optimize=True)
    def page(f):
        s = Image.new("RGB", (8 * 176, 3 * 196 + 10), (24, 26, 38)); d = ImageDraw.Draw(s)
        for i, (n, a) in enumerate(fr.items()): x, y = i % 8 * 176 + 8, i // 8 * 196 + 8; s.paste(a[f].resize((160, 160), 0), (x, y)); d.text((x + 2, y + 164), n.replace("race_", "").replace("_", " "), font=font(15), fill=W)
        return s
    page(0).save(os.path.join(out, "sheet.png")); gif([page(f) for f in range(F)], os.path.join(out, "sheet.gif"))
