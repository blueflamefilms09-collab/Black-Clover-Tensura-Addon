"""Draft looks of dungeon monster group 2 (floors 21 to 50): orc, lizardman, dead knight, cultist, golem, bat. Picture only, nothing of it is in the mod yet.
    python3 -B tools/dungeon_monsters/group2.py <out folder> [name ...]
Same kit and files as group1.py. Made by script, not in Blockbench."""
import os, random, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from group1 import Model, draw, geo_quads  # noqa: E402

FB = ("front", "back")


def st(w, h, base, *marks):
    """Rows of one letter with stamps (x, y, row, row ...) on it; a space in a stamp keeps what is there. base may be a function (x, y) -> letter."""
    g = [[base(i, j) if callable(base) else base for i in range(w)] for j in range(h)]
    for x, y, *rows in marks:
        for j, r in enumerate(rows):
            for i, c in enumerate(r):
                if c != " " and 0 <= y + j < h and 0 <= x + i < w: g[y + j][x + i] = c
    return ["".join(q) for q in g]


def torn(w, h, a, depth, seed):
    """Cloth with a ragged lower edge."""
    r = random.Random(seed); cut = [r.randint(0, depth) for _ in range(w)]
    return st(w, h, lambda i, j: "." if j >= h - cut[i] else a)


def orc():
    m = Model({"g": ("#66765a", 1.1), "p": "#8d9a72", "k": "#15110d", "y": "#ff9d2e", "w": "#e6dab4", "i": ("#70767c", 1.25), "d": ("#454b52", 1.2), "s": "#8a4e2c", "l": "#5c3a24", "f": ("#4a3b30", 1.2), "b": "#cfc3a0", "r": "#7d2a24", "o": "#b98a3e", "h": "#1d1a1c", "c": "#9b5b4c"}, 256)
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 14, 0), (17, 0, 0), "root"); m.bone("head", (0, 29, -5), (-15, 10, 0), "body")
    m.bone("arm_r", (-10, 27, 0), (-46, 0, 10), "body"); m.bone("arm_l", (10, 27, 0), (-30, 0, -14), "body"); m.bone("leg_r", (-4.5, 14, 0), (-12, 0, 5), "root"); m.bone("leg_l", (4.5, 14, 0), (13, 0, -5), "root")
    m.box("leg_r", (-8, 6, -3), (7, 8, 7), {"*": "l", "front": st(7, 8, "l", (1, 3, " f", "fff", " f")), "right": st(7, 8, "l", (2, 1, "ff", "ff"))}, twin="leg_l")
    m.box("leg_r", (-8.5, 1, -4), (8, 7, 8), {k: st(8, 7, "f", (0, 2, "ssssssss"), (0, 5, "ssssssss"), (0, 0, "f.ff.f.f")) for k in ("front", "back", "left", "right")}, twin="leg_l"); m.box("leg_r", (-8, 0, -7), (7, 3, 10), {"*": "l", "front": st(7, 3, "i", (0, 2, "ddddddd")), "top": st(7, 10, "l", (0, 7, *["iiiiiii"] * 3))}, plate=True, twin="leg_l")
    m.box("body", (-7, 12, -5), (14, 8, 10), {"*": "g", "front": st(14, 8, "g", (2, 0, "pppppppppp", "pppppppppp", "ppppkppppp", "pppppppppp", " pppppppp "), (0, 5, "llllllllllllll", "lololllllololl", "llllllllllllll")), "back": st(14, 8, "g", (0, 5, "l" * 14, "l" * 14, "l" * 14)), "left": st(10, 8, "g", (0, 5, "l" * 10, "lloollooll", "l" * 10)), "right": st(10, 8, "g", (0, 5, "l" * 10, "lloollooll", "l" * 10))})
    m.box("body", (-10, 19, -6), (20, 11, 12), {"*": "g", "front": st(20, 11, "g", (2, 4, " ppppppp  ppppppp ", "ppppppppgggpppppppp"[:16], "pppppppp ppppppp", " ppppppk kpppppp ", "  kkkkk   kkkkk  "), (11, 1, "c", " c", " cc", "  c", "   c", "   c"), (0, 0, "ll", "lll", "llll", " llll", "  llll", "   llll", "    llll", "     llll", "      llll", "       llll", "        llll")), "back": st(20, 11, "g", (8, 1, "kppk", "kppk", "kppk", "kppk", "kppk", "kppk", "kppk", "kppk"), (3, 3, "cc", " ccc", "   cc"))})
    m.box("body", (-1.5, 21, -7.5), (4, 4, 2), {"*": "i", "front": ["iiii", "ikki", "ikki", "iiii"]}, plate=True)                                                                     # the ring of the harness
    m.box("body", (-8, 27, -5), (17, 5, 12), {k: torn(17 if k in FB else 12, 5, "f", 3, i) for i, k in enumerate(("front", "back", "left", "right"))} | {"top": st(17, 12, "f")}, inflate=.5, folds=.8)
    for i, (x, z) in enumerate(((-6, -5), (-1, -6), (4, -5), (7, -1), (6, 4), (0, 5), (-5, 4))): m.box("body", (x, 29, z), (4, 4, 3), {k: torn(4 if k in FB else 3, 4, "f", 2, 40 + i) for k in ("front", "back", "left", "right")} | {"top": st(4, 3, "f")}, rot=(0, 25 * i, 8 - 5 * (i % 4)), pivot=(x + 2, 30, z + 1), folds=.8)
    m.box("body", (-8, 24, 5), (16, 7, 3), {"*": "f", "back": torn(16, 7, "f", 3, 5)}, folds=.6)
    m.box("body", (-2.5, 11, -8), (5, 5, 3), {"*": "b", "front": ["bbbbb", "kkbkk", "kkbkk", "bbkbb", "b.b.b"]}); m.box("body", (-5, 2, -6), (10, 11, 1), {f: st(10, 11, "r", (0, 0, *torn(10, 11, "r", 4, 8)), (2, 3, " oo  oo ", "oo oo oo", "   oo   ")) for f in FB}, rot=(-14, 0, 0), pivot=(0, 13, -6)); m.box("body", (-6, 3, 5), (12, 10, 1), {f: torn(12, 10, "f", 4, 9) for f in FB}, rot=(-10, 0, 0), pivot=(0, 13, 5))
    m.box("body", (-19, 25, -6), (11, 7, 12), {"*": "i", "front": st(11, 7, "i", (0, 5, "d" * 11, "s d  ss d d"), (2, 2, "k   s  k")), "right": st(12, 7, "i", (0, 5, "d" * 12, "d s d dd s d"), (1, 2, "k    s   k")), "top": st(12 - 1, 12, "i", (3, 3, "ss", " s"))}, rot=(0, 0, 14), pivot=(-10, 28, 0), plate=True)
    m.box("body", (-18, 22, -5), (9, 4, 10), {"*": "d", "front": st(9, 4, "d", (0, 3, "d.dd.dd.d")), "right": st(10, 4, "d", (0, 3, "dd.dd.dd.d"))}, rot=(0, 0, 14), pivot=(-10, 28, 0), plate=True)
    for x, z in ((-17, -4), (-17, 2), (-12, -4), (-12, 2)): m.box("body", (x, 32, z), (2, 4, 2), {"*": "i", "top": None}, rot=(0, 0, 14 + (8 if x < -14 else 0)), pivot=(-10, 28, 0)); m.box("body", (x + .5, 36, z + .5), (1, 2, 1), "i", rot=(0, 0, 14 + (8 if x < -14 else 0)), pivot=(-10, 28, 0), lift=1)
    m.box("head", (-5, 27, -13), (10, 9, 9), {"*": "g", "front": st(10, 9, "g", (0, 3, "kkkkggkkkk", "kyyyggyyyk", "gkyyggyykg"), (7, 0, "c", "c", " ", " ", " ", " c", " c")), "right": st(9, 9, "g", (5, 3, "ppp", "pcp", "ppp"))})
    m.box("head", (-5.5, 33, -14), (11, 2, 3), {"*": "g", "front": ["ggggggggggg", "gggggkggggg"]}, lift=-1); m.box("head", (-1.5, 29.5, -15), (3, 3, 3), {"*": "p", "front": ["ppp", "ppp", "kpk"]}, lift=-1)
    m.box("head", (-6, 24, -15), (12, 5, 9), {"*": "i", "top": st(12, 9, "g", (0, 6, *["pppppppppppp"] * 3)), "front": st(12, 5, "i", (0, 0, "wkwkkkkkwkwk"), (0, 2, " k   dd   k", "     dd", " k   dd   k")), "right": st(9, 5, "i", (0, 0, "ggggggggg"), (2, 3, "k  s  k")), "left": st(9, 5, "i", (0, 0, "ggggggggg"), (2, 3, "k  s  k"))}, plate=True)
    for x in (-7.5, 5.5): m.box("head", (x, 25, -15), (2, 5, 2), {"*": "w", "front": ["ww", "ww", "ww", "oo", "oo"], "right": ["ww", "ww", "ww", "oo", "oo"], "left": ["ww", "ww", "ww", "oo", "oo"]}, rot=(8, 0, -9 if x < 0 else 9), pivot=(x + 1, 25, -14))
    for k in (-1, 1): m.box("head", (-10 if k < 0 else 5, 30, -8), (5, 4, 1), {"*": "g", "front": st(5, 4, "g", (0, 1, " ccc " if k < 0 else " ccc "), (0, 3, "..gg." if k < 0 else ".gg..")), "back": st(5, 4, "g", (0, 3, "..gg."))}, rot=(0, -26 * k, -20 * k), pivot=(5 * k, 32, -8))
    m.box("head", (-1.5, 35, -8), (3, 5, 3), {k: ["hhh", "hhh", "ooo", "ooo", "hhh"] for k in ("front", "back", "left", "right")} | {"top": ["hhh"] * 3}, rot=(-10, 0, 0), pivot=(0, 35, -7))
    m.box("head", (-2, 39, -8), (4, 4, 5), {k: torn(4 if k in FB else 5, 4, "h", 1, 4) for k in ("front", "back", "left", "right")} | {"top": ["hhhh"] * 5}, rot=(-22, 0, 0), pivot=(0, 39, -6), folds=.6); m.box("head", (-1.5, 30, -3), (3, 12, 2), {k: torn(3 if k in FB else 2, 12, "h", 3, 6) for k in ("front", "back", "left", "right")} | {"top": ["hhh"] * 2}, rot=(-16, 0, 0), pivot=(0, 42, -3), folds=.6)
    m.box("arm_r", (-16, 16, -3.5), (7, 12, 7), {"*": "g", "front": st(7, 12, "g", (0, 3, " pppp", "pppppp", "pppppp", " pppp"), (0, 9, "lllllll"))}, twin="arm_l"); m.box("arm_r", (-16.5, 6, -4.5), (8, 11, 9), {k: st(8 if k in FB else 9, 11, "l", (0, 0, "f" * 10, "f.ff.fff.f"), (0, 3, "i" * 10, "iiiiiiiiii"), (0, 7, "i" * 10, "iiiiiiiiii"), (3, 3, "k"), (6, 7, "k"), (0, 10, "g" * 10)) for k in ("front", "back", "left", "right")} | {"top": st(8, 9, "f"), "bottom": st(8, 9, "g")}, twin="arm_l")
    m.box("arm_r", (-16, 2, -3.5), (7, 5, 7), {"*": "g", "front": st(7, 5, "g", (0, 2, "g k k k", "g k k k"))}, twin="arm_l"); m.box("arm_l", (8, 1, -5), (2, 3, 2), "g")
    m.bone("axe", (-13, 4, 0), (-34, 10, 0), "arm_r"); m.box("axe", (-14, 3, -30), (2, 2, 42), {"*": "l", "right": st(42, 2, "l", (4, 0, "ssss", "ssss"), (14, 0, "ssss", "ssss"))}); m.box("axe", (-14.5, 2.5, 11), (3, 3, 3), "d")
    bl = st(17, 15, ".", (0, 0, ".......iiiiii....", "....iiiiiiiiiii..", "..iiiiiiiiiiiiii.", ".iiidddddddiiiiii", "iiiddddddddddiiii", "iiddddkddddddddii", "iidddddddsssddddi", ".iiddddddddsddddd", ".wiiddddddddddddd", "wwiiddddddddddkdd", ".wwiiddddddddddd.", "..wwiiiiddddddi..", "...wwwwiiiiiii...", ".....wwwwwww.....", ".......www......."))
    m.box("axe", (-13.8, -6, -31), (2, 15, 17), {"right": bl, "left": [q[::-1] for q in bl], "top": st(2, 17, "."), "bottom": st(2, 17, ".")}, folds=.08)
    return m


def lizard():
    sc = lambda i, j: "G" if (i + (j // 2 % 2) * 2) % 4 == 0 and j % 2 else "g"
    be = lambda i, j: "Y" if j % 3 == 2 else "y"
    m = Model({"g": ("#2f7d78", 1.1), "G": "#1f5a5c", "y": "#d9c583", "Y": "#b2985a", "k": "#0e1517", "e": "#ffb52e", "w": "#efe6c8", "r": ("#d9582b", 1.15), "R": "#a43a22", "b": "#d6caa6", "t": "#7a5a34", "l": "#5a3d27", "o": "#d3a13f", "s": ("#7b6a45", 1.2), "S": "#54482f", "c": "#6fd0c0"}, 256)
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 14, 1), (14, 0, 0), "root"); m.bone("head", (0, 29, -1), (-12, 12, 0), "body"); m.bone("jaw", (0, 28, -5), (12, 0, 0), "head"); m.bone("arm_r", (-6, 26, 0), (-58, 0, 12), "body"); m.bone("arm_l", (6, 26, 0), (-52, 0, -14), "body"); m.bone("leg_r", (-3.5, 14, 1), (-10, 0, 6), "root"); m.bone("leg_l", (3.5, 14, 1), (16, 0, -6), "root"); m.bone("tail", (0, 14, 4), (0, 0, 0), "root")
    m.box("leg_r", (-6, 7, -2), (5, 9, 6), {k: st(5 if k in FB else 6, 9, sc) for k in ("front", "back", "left", "right")}, rot=(-24, 0, 0), pivot=(-3.5, 14, 1), twin="leg_l"); m.box("leg_r", (-5.5, 1, 1), (4, 9, 3), {k: st(4 if k in FB else 3, 9, sc, (0, 3, "tttt", "llll", "tttt")) for k in ("front", "back", "left", "right")}, rot=(20, 0, 0), pivot=(-3.5, 8, -1), twin="leg_l")
    m.box("leg_r", (-6, 0, -5), (5, 2, 8), {"*": "g", "front": ["ggggg", "wGwGw"], "top": st(5, 8, sc)}, twin="leg_l"); m.box("leg_r", (-4.5, 1, 5), (2, 2, 2), "w", rot=(-20, 0, 0), pivot=(-3.5, 2, 5), twin="leg_l")
    m.box("body", (-5, 13, -3), (10, 6, 7), {k: st(10 if k in FB else 7, 6, sc) for k in ("back", "left", "right")} | {"front": st(10, 6, sc, (2, 0, *st(6, 6, be)))}); m.box("body", (-6, 18, -4), (12, 9, 8), {k: st(12 if k in FB else 8, 9, sc) for k in ("back", "left", "right", "top")} | {"top": st(12, 8, sc), "front": st(12, 9, sc, (2, 0, *st(8, 9, be)))})
    m.box("body", (-6, 12, -4), (12, 3, 9), {k: st(12 if k in FB else 9, 3, "l", (0, 1, "tottottottot")) for k in ("front", "back", "left", "right")}, inflate=.2)
    m.box("body", (-3, 3, -5), (6, 10, 1), {f: st(6, 10, lambda i, j: "c" if j in (2, 3) else "l", (0, 0, *torn(6, 10, " ", 3, 4))) for f in FB}, rot=(-16, 0, 0), pivot=(0, 13, -4))
    for i, x in enumerate((-5, 4)): m.box("body", (x, 6, -5), (1, 7, 1), {"*": "t"}, rot=(-16, 0, 0), pivot=(0, 13, -4)); m.box("body", (x - .5, 4, -5.5), (2, 3, 2), "wb"[i], rot=(-16, 0, 0), pivot=(0, 13, -4))
    strap = lambda n: st(n, 13, ".", *[(j if n > 9 else 0, j, "ll") for j in range(13)])
    m.box("body", (-6, 15, -4), (12, 12, 8), {"front": st(12, 12, ".", *[(j - 1, j, "lll") for j in range(12)]), "back": st(12, 12, ".", *[(11 - j, j, "lll") for j in range(12)])}, inflate=.3)
    for i, (x, y) in enumerate(((-4, 24), (-1, 21), (2, 18))): m.box("body", (x - .5, y, -5), (2, 2, 1), "wow"[i])
    m.box("body", (-10, 24, -4), (6, 4, 8), {"*": "s", "front": st(6, 4, "s", (0, 1, "sSssSs"), (0, 3, "S.SS.S")), "right": st(8, 4, "s", (0, 1, "sSssSssS"), (0, 3, "S.SS.S.S")), "top": st(6, 8, "s", (0, 2, "SSSSSS"), (0, 5, "SSSSSS"))}, rot=(0, 0, 16), pivot=(-6, 27, 0), plate=True)
    fin = st(3, 13, "r", (0, 0, "..r", ".rr", "rrr", "RRR", ".rr", "rrr", "RRR", ".rr", "rrr", "RRR", ".rr", "rrr", ".RR"))
    m.box("body", (-.5, 15, 4), (1, 13, 3), {"left": [q[::-1] for q in fin], "right": fin})
    m.box("head", (-3, 25, -3), (6, 6, 6), {k: st(6, 6, be if k == "front" else sc) for k in ("front", "back", "left", "right")}); m.box("head", (-4, 28, -7), (8, 7, 8), {"*": "g", "top": st(8, 8, sc), "back": st(8, 7, sc), "front": st(8, 7, sc), "right": st(8, 7, sc, (3, 1, "GGGG", "keek", "kekk", " yy")), "left": st(8, 7, sc, (1, 1, "GGGG", "keek", "kkek", "  yy"))})
    m.box("head", (-3, 29, -14), (6, 4, 7), {"*": "g", "front": st(6, 4, "g", (0, 1, " k  k"), (0, 3, "yyyyyy")), "top": st(6, 7, sc), "right": st(7, 4, sc, (0, 3, "yyyyyyy")), "left": st(7, 4, sc, (0, 3, "yyyyyyy"))}); m.box("head", (-3, 28, -14), (6, 1, 7), {"front": ["w.ww.w"], "right": [".w.w.ww"], "left": ["ww.w.w."]}); m.box("head", (-4.5, 33.5, -6), (3, 2, 4), "g", lift=-1); m.box("head", (1.5, 33.5, -6), (3, 2, 4), "g", lift=-1)
    m.box("jaw", (-2.5, 26.5, -13), (5, 2, 8), {"*": "y", "top": st(5, 8, "R"), "front": ["wyyyw", "yyyyy"], "right": st(8, 2, "y", (0, 0, "  w w w")), "left": st(8, 2, "y", (0, 0, " w w w"))})
    crest = st(11, 8, ".", (0, 0, "......rrr..", "...rrRrrrr.", ".rrrRrrRrrr", "rrrRrrRrrrr", "rrRrrRrrRrr", ".rrrRrrRrr.", "..rrrrRrr..", "....rrrr..."))
    m.box("head", (-.5, 32, -5), (1, 8, 11), {"left": crest, "right": [q[::-1] for q in crest], "top": st(1, 11, ".")}, folds=.4)
    for k in (-1, 1): f = st(6, 7, ".", (0, 0, ".rr...", "rRrrr.", "rrRrrr", "rRrrRr", "rrRrr.", "rRrr..", ".rr...")); m.box("head", (4 if k > 0 else -10, 27, 0), (6, 7, 1), {"front": f if k > 0 else [q[::-1] for q in f], "back": [q[::-1] for q in f] if k > 0 else f, "top": st(6, 1, "."), "bottom": st(6, 1, ".")}, rot=(0, -38 * k, 0), pivot=(4 * k, 30, 0), folds=.4)
    m.box("arm_r", (-9, 19, -2), (4, 9, 4), {k: st(4, 9, sc, (0, 4, "oooo")) for k in ("front", "back", "left", "right")}, twin="arm_l"); m.box("arm_r", (-9.5, 12, -2.5), (5, 8, 5), {k: st(5, 8, sc, (0, 2, "lllll", "ltltl", "lllll")) for k in ("front", "back", "left", "right")}, twin="arm_l"); m.box("arm_r", (-9.5, 10, -3), (5, 3, 6), {"*": "g", "front": ["ggggg", "GgGgG", "wGwGw"]}, twin="arm_l")
    fin2 = st(4, 6, ".", (0, 0, "r...", "rrr.", "RrRr", "rrrr", "RrR.", "r...")); m.box("arm_r", (-7.5, 13, 2.5), (1, 6, 4), {"right": [q[::-1] for q in fin2], "left": fin2}, twin="arm_l")
    m.bone("spear", (-7, 11, 0), (-20, 8, 0), "arm_r"); m.box("spear", (-7.5, 10.5, -24), (1, 1, 44), {"*": "t"}); m.box("spear", (-8, 10, -25), (2, 2, 4), "l")
    tip = st(13, 7, ".", (0, 0, ".......bb....", "....bbbbbb...", "..wbbbbbbbbb.", "wwbbbbbbbbbbb", "..wbbbbbbbbb.", "....bbbSbb...", ".......bb....")); m.box("spear", (-7.5, 7.5, -36), (1, 7, 13), {"left": tip, "right": [q[::-1] for q in tip]}, folds=.08)
    for i, (y, z) in enumerate(((7.5, -22), (12, -21))): f = ["cc.....", "crrRr..", "rRrrrrr"] if i else ["rRrrrrr", "crrRr..", "cc....."]; m.box("spear", (-7.5, y, z), (1, 3, 7), {"left": f, "right": [q[::-1] for q in f]}, rot=(8 - 16 * i, 0, 0), pivot=(-7, 11, z), folds=.3)
    m.bone("shell", (7, 13, -3), (52, -30, 0), "arm_l"); sh = st(15, 17, "s", (0, 0, "....sssssss....", "..sssssssssss..", ".sssssSSSsssss.", ".ssssSsssSssss.", "sSSSSsssssSSSSs", "sssssSsssSsssss", "ssssssSSSssssss", "sssssSsssSsssss", "sSSSSsssssSSSSs", "sssssSsssSsssss", "ssssssSSSssssss", "sssssSsssSsssss", "sSSSSsssssSSSSs", ".ssssSsssSssss.", ".sssssSSSsssss.", "..sssssssssss..", "....sssssss...."))
    m.box("shell", (0, 3, -6), (15, 17, 1), {f: sh for f in FB}, plate=True); m.box("shell", (2, 6, -8), (11, 11, 2), {"*": "s", "front": st(11, 11, "s", (3, 0, "SSSSS"), (0, 3, "SSS     SSS", "  S     S", "  S  o  S", "  S ooo S", "  S  o  S", "  S     S", "SSS     SSS"), (3, 10, "SSSSS"))}, plate=True)
    for i, (z, y, w, a) in enumerate(((3, 10, 6, -36), (10, 5, 5, -24), (17, 2.5, 4, -8), (24, 2, 2, 4))): m.box("tail", (-w / 2, y, z), (w, w, 9), {"*": "g", "top": st(w, 9, sc), "right": st(9, w, sc), "left": st(9, w, sc), "bottom": st(w, 9, "y")}, rot=(a, 0, 0), pivot=(0, y + w / 2, z)); m.box("tail", (-.5, y + w, z + 1), (1, 3, 6), {"left": ["r..r..", "rr.rr.", "RrRRrR"], "right": ["..r..r", ".rr.rr", "RrRRrR"]}, rot=(a, 0, 0), pivot=(0, y + w / 2, z))
    return m


def deadknight():
    m = Model({"e": ("#363b47", 1.35), "d": ("#23262f", 1.25), "o": "#8f7344", "k": "#08080c", "b": "#d0c6ab", "v": ("#8a5cff", 1.1), "V": "#dccbff", "p": "#3b2452", "t": "#262833", "w": "#aeb4c4", "s": "#5b5f70", "r": "#6e4330"}, 256)
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 14, 0), (6, 0, 0), "root"); m.bone("head", (0, 30, -1), (10, 12, 0), "body"); m.bone("arm_r", (-8, 27, 0), (-40, 0, 10), "body"); m.bone("arm_l", (8, 27, 0), (-14, 0, -12), "body"); m.bone("leg_r", (-3, 14, 0), (-14, 0, 4), "root"); m.bone("leg_l", (3, 14, 0), (13, 0, -4), "root")
    m.box("leg_r", (-5, 0, -2), (4, 14, 4), "t", folds=.5, twin="leg_l"); m.box("leg_r", (-6, 8, -3), (6, 6, 6), {"*": "e", "front": st(6, 6, "e", (2, 0, "dd", "dd", "dd", "dd", "dd"), (0, 5, "oooooo"))}, plate=True, twin="leg_l"); m.box("leg_r", (-6, 5, -5), (6, 4, 3), {"*": "e", "front": ["eeooee", "eoeeoe", "eeooee", ".eeee."]}, plate=True, twin="leg_l"); m.box("leg_r", (-3.5, 8, -7), (1, 3, 3), "e", rot=(-30, 0, 0), pivot=(-3, 8, -5), twin="leg_l")
    m.box("leg_r", (-6, 1, -3), (6, 5, 6), {"*": "e", "front": st(6, 5, "e", (2, 0, "dd", "dd", "dd", "dd", "dd"))}, plate=True, twin="leg_l"); m.box("leg_r", (-6, 0, -7), (6, 3, 9), {"*": "d", "front": ["eeeeee", "deeeed", "oooooo"], "top": st(6, 9, "e", (0, 2, "dddddd"), (0, 5, "dddddd"))}, twin="leg_l"); m.box("leg_r", (-4, 0, -9), (2, 2, 2), "e", twin="leg_l")
    # the chest is open: ribs round a soul fire
    m.box("body", (-3, 13, -2), (6, 6, 4), {"*": "b", "front": st(6, 6, "b", (0, 1, "k    k", "kk  kk", "k    k", "kk  kk"))}); m.box("body", (-6, 19, 1), (12, 11, 4), {"*": "e", "back": st(12, 11, "e", (5, 0, *["oo"] * 11), (1, 2, "ddd    ddd", "", " ddd  ddd", "", "ddd    ddd"))}, plate=True); m.box("body", (-3, 19, -2), (6, 8, 3), {"*": "v", "front": st(6, 8, "v", (0, 0, ".v..v.", "vv.vvv", "vvVVvv", "vVVVVv", "vVVVVv", "vVVVVv", ".vVVv.", "..vv.."))}, folds=.1, lift=1)
    for i, y in enumerate((20, 22.5, 25)): m.box("body", (-5, y, -5), (10, 1, 7), {"front": ["bbbb..bbbb"], "top": ["b" * 10] + ["b" + "." * 8 + "b"] * 5 + ["bbbb..bbbb"], "bottom": ["b" * 10] + ["b" + "." * 8 + "b"] * 5 + ["bbbb..bbbb"], "right": ["bbbbbbb"], "left": ["bbbbbbb"]}, rot=(8, 0, 0), pivot=(0, y, 2))
    for k in (-1, 1): m.box("body", (-8 if k < 0 else 3, 19, -5), (5, 11, 8), {"*": "e", "front": st(5, 11, "e", (0, 0, "ooooo", "eeeee", "eedee", "eeeo.", "eeo..", "eeo..", "eeo..", "eeeo.", "eedeo", "eeeee", "ooooo") if k < 0 else (0, 0, "ooooo", "eeeee", "eedee", ".oeee", "..oee", "..oee", "..oee", ".oeee", "oedee", "eeeee", "ooooo"))}, plate=True)
    m.box("body", (-6, 27, -5), (12, 4, 9), {"*": "d", "front": st(12, 4, "d", (0, 0, "oooooooooooo"), (4, 2, "bbbb", "bkkb"))}, plate=True); m.box("body", (-6, 12, -4), (12, 3, 8), {k: st(12 if k in FB else 8, 3, "o", (0, 1, "dododododododo")) for k in ("front", "back", "left", "right")}, inflate=.3, plate=True)
    for x, z in ((-8, 11), (4, -11)): m.box("body", (x, 5, -4), (4, 9, 8), {"*": "e", "front": st(4, 9, "e", (0, 2, "oooo"), (0, 5, "oooo"), (0, 8, ".ee.")), "right": st(8, 9, "e", (0, 2, "oooooooo"), (0, 5, "oooooooo"), (0, 8, ".eeeeee.")), "left": st(8, 9, "e", (0, 2, "oooooooo"), (0, 5, "oooooooo"), (0, 8, ".eeeeee.")), "top": None, "bottom": None}, rot=(0, 0, z), pivot=(x + 2, 14, 0), plate=True)
    m.box("body", (-4, 2, -6), (8, 11, 1), {f: st(8, 11, "p", (0, 0, *torn(8, 11, " ", 4, 6)), (2, 3, "vvvv", "vVVv", " vv ", " vv ")) for f in FB}, rot=(-10, 0, 0), pivot=(0, 13, -5))
    cape = torn(20, 27, "p", 9, 12); m.box("body", (-10, 2, 5), (20, 27, 1), {"front": cape, "back": [q[::-1] for q in st(20, 27, "p", (0, 0, *[q.replace("p", " ") for q in cape]), (9, 6, "ss", "ss", "ss", "ss", "ss", "ss", "ss"), (6, 8, "ssssssss"))]}, rot=(13, 0, 0), pivot=(0, 29, 5), folds=.6)
    m.box("body", (-9, 27, 1), (18, 5, 6), {k: torn(18 if k in ("front", "back") else 6, 5, "s", 2, 7) for k in ("front", "back", "left", "right")} | {"top": st(18, 6, "s")}, folds=.7)
    for k in (-1, 1):
        x = -15 if k < 0 else 6; m.box("body", (x, 25, -5), (9, 6, 10), {"*": "e", "front": st(9, 6, "e", (0, 5, "ooooooooo"), (2, 1, "bbbbb", "kkbkk", "bbkbb", " bbb ")), "right": st(10, 6, "e", (0, 5, "o" * 10)), "left": st(10, 6, "e", (0, 5, "o" * 10))}, rot=(0, 0, -14 * k), pivot=(8 * k, 28, 0), plate=True)
        m.box("body", (x + (1 if k < 0 else 5), 31, -2), (3, 5, 3), {"*": "e", "top": None}, rot=(0, 0, -30 * k), pivot=(8 * k, 28, 0)); m.box("body", (x + (2 if k < 0 else 6), 36, -1), (1, 3, 1), "w", rot=(0, 0, -30 * k), pivot=(8 * k, 28, 0))
    m.box("head", (-4, 30, -5), (8, 8, 8), {"*": "k", "front": st(8, 8, "b", (0, 0, "bbbbbbbb", "bbbbbbbb", "kkkbbkkk", "kVVkkVVk", "kVVkkVVk", "bkkbbkkb", "kbkbkbkb", "kkkkkkkk"))}); m.box("head", (-3, 28, -5), (6, 3, 5), {"*": "b", "front": ["bkbkbk", "bbbbbb", ".bbbb."]})
    m.box("head", (-4, 30, -5), (8, 9, 9), {"*": "e", "front": st(8, 9, ".", (0, 0, "eeeooeee", "eeeooeee", "ooeooeoo", "e..oo..e", "e......e", "ee....ee", "ee....ee", "ee....ee", "de....ed")), "right": st(9, 9, "e", (0, 2, "ooooooooo"), (0, 8, "d.dd.dddd")), "left": st(9, 9, "e", (0, 2, "ooooooooo"), (0, 8, "dddd.dd.d")), "back": st(8, 9, "e", (3, 0, *["oo"] * 9)), "bottom": None}, inflate=.6, plate=True)
    for k in (-1, 1):                                                                                                                      # antlers of black iron, all parts in one frame
        for (a, b, c), z, l in (((4, 36, -2), (4, 3, 3), "d"), ((6, 38, -2), (3, 6, 3), "d"), ((7, 43, -1.5), (2, 6, 2), "d"), ((7.5, 48, -1), (1, 4, 1), "w"), ((9, 41, -1.5), (4, 2, 2), "d"), ((11, 42, -1.5), (2, 4, 2), "d"), ((11.5, 45, -1), (1, 3, 1), "w"), ((4, 42, -1), (3, 1, 1), "d"), ((4, 42, -1), (1, 4, 1), "w")):
            m.box("head", (a if k > 0 else -a - z[0], b, c), z, l, rot=(8, 0, -9 * k), pivot=(4 * k, 36, -1), lift=1)
    m.box("arm_r", (-11, 15, -2), (4, 13, 4), "t", folds=.5, twin="arm_l"); m.box("arm_r", (-12, 14, -3), (6, 8, 6), {k: st(6, 8, "e", (0, 0, "oooooo"), (2, 2, "dd", "dd", "dd", "dd"), (0, 7, "oooooo")) for k in ("front", "back", "left", "right")}, plate=True, twin="arm_l"); m.box("arm_r", (-12.5, 19, 2), (2, 2, 5), "e", rot=(-24, 0, 0), pivot=(-11, 20, 3), twin="arm_l"); m.box("arm_r", (-11.5, 11, -3), (5, 4, 6), {"*": "d", "front": ["ddddd", "eeeee", "dkdkd", "eeeee"]}, twin="arm_l")
    m.bone("sword", (-9, 13, 0), (-26, 0, 0), "arm_r"); m.box("sword", (-9.5, 12, -3), (1, 2, 13), {"*": "r"}); m.box("sword", (-10, 11.5, 10), (2, 3, 3), "o", plate=True); m.box("sword", (-10, 7, -6), (2, 12, 3), {"*": "o", "right": st(3, 12, "o", (0, 5, "vVv", "vVv"))}, plate=True)
    bl = st(38, 7, "e", (0, 0, "....wwwwwww..wwwwwwwwwwwwwwwwww.wwwwww", "..wwwwsssssswwsssssssssssssssswwssssss", ".wwssvvsvssvvsvvsvsvvssvvsvsvvsvssvvss", "wwsvVsVvVsVvsVsvVsVsvVsVsvVsVvsVvVsVvv", ".wwssvvsvssvvsvvsvsvvssvvsvsvvsvssvvss", "..wwwwwssssswwsssssssssswwssssssssssss", "....wwww.wwww..wwwwwwwwww..wwwwwwwwwww"))
    m.box("sword", (-9.5, 9.5, -44), (1, 7, 38), {"left": bl, "right": [q[::-1] for q in bl]}, folds=.05)
    return m


def cultist():
    m = Model({"r": ("#6e1c2c", 1.15), "R": "#47121f", "k": "#0d0a0f", "o": "#c99b45", "w": "#ece4d2", "W": "#c9bda3", "e": "#ff4a3a", "f": "#ffd76a", "F": "#ff8a2a", "s": "#c9a18a", "t": "#5a4330", "b": "#3a2550", "p": "#e8ddb8", "n": "#6b7078", "g": "#9b8f7e"}, 256)
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 14, 0), (6, 0, 0), "root"); m.bone("head", (0, 26, -1), (4, 14, 0), "body"); m.bone("arm_r", (-6, 25, 0), (-52, 0, 14), "body"); m.bone("arm_l", (6, 25, 0), (-62, 0, -10), "body"); m.bone("book", (0, 0, 0), None, "root")
    hem = lambda w, h, s: st(w, h, "r", (0, 0, *torn(w, h, " ", 3, s)), (0, h - 6, "o" * w), *[(x, h - 9, " o ", "o o", " o ") for x in range(1, w - 2, 5)])
    m.box("body", (-8, 0, -6), (16, 8, 14), {k: hem(16 if k in FB else 14, 8, i) for i, k in enumerate(("front", "back", "left", "right"))}, folds=.6); m.box("body", (-7, 6, -5), (14, 6, 12), {"*": "r", "top": None, "bottom": None}, folds=.6); m.box("body", (-6, 11, -4), (12, 5, 9), {"*": "r"}, folds=.6); m.box("body", (-5, 15, -3), (10, 11, 6), {"*": "r"}, folds=.5)
    m.box("body", (-3, 1, -7.5), (6, 15, 1), {f: st(6, 15, "k", (0, 0, *torn(6, 15, " ", 3, 5)), (0, 0, *["o    o"] * 12), (1, 3, " ee", "ewwe", "ewke", " ee"), (2, 8, "oo", "oo", "oo")) for f in FB}, rot=(-7, 0, 0), pivot=(0, 15, -4)); m.box("body", (-5.5, 14, -4), (11, 2, 8), {k: st(11 if k in FB else 8, 2, "o", (0, 1, "tttttttttttt")) for k in ("front", "back", "left", "right")}, plate=True)
    m.box("body", (-8, 21, -5), (16, 6, 10), {k: st(16 if k in FB else 10, 6, "R", (0, 4, "o" * 16), (0, 5, "R.RR.R.RR.RR.R.R")) for k in ("front", "back", "left", "right")} | {"top": st(16, 10, "R")}, folds=.5); m.box("body", (-7, 5, 5), (14, 20, 1), {f: st(14, 20, "R", (0, 0, *torn(14, 20, " ", 5, 21)), (5, 5, " ee ", "ewwe", "ewke", " ee ")) for f in FB}, rot=(9, 0, 0), pivot=(0, 25, 5), folds=.6)
    m.box("body", (-1.5, 20, -6), (3, 4, 1), {"*": "o", "front": ["ooo", "oeo", "ooo", ".o."]}, plate=True)
    for i, (x, h) in enumerate(((-7, 5), (-4.5, 3), (3, 4), (5.5, 6))):                                                                                                                                 # candles burn on the shoulders
        m.box("body", (x, 27, -1 + i % 2 * 2), (2, h, 2), {"*": "w", "front": st(2, h, "w", (i % 2, 1, "W")), "right": st(2, h, "w", (0, 0, "W", "W"))}); m.box("body", (x + .5, 27 + h, -.5 + i % 2 * 2), (1, 2, 1), {"*": "F", "front": ["f", "F"], "top": ["f"]}, lift=1); m.box("body", (x - .5, 26.4, -1.5 + i % 2 * 2), (3, 1, 3), "w")
    # hood and mask
    m.box("head", (-4, 26, -4), (8, 8, 8), "k"); m.box("head", (-5, 26, -4), (10, 10, 10), {"*": "r", "front": st(10, 10, "r", (1, 2, "oooooooo", "o......o", "o......o", "o......o", "o......o", "o......o", "o......o", "o......o")), "bottom": None, "right": st(10, 10, "r", (9, 2, *["o"] * 8)), "left": st(10, 10, "r", (0, 2, *["o"] * 8))}, folds=.5)
    m.box("head", (-4, 35, -3), (8, 3, 8), "r", folds=.5); m.box("head", (-3, 24, 5), (6, 9, 2), {"*": "R", "back": torn(6, 9, "R", 3, 14)}, rot=(12, 0, 0), pivot=(0, 33, 5), folds=.5)
    m.box("head", (-5, 36, -4), (10, 2, 10), {k: st(10, 2, "o", (1, 1, "e  e  e")) for k in ("front", "back", "left", "right")}, inflate=.4, plate=True)
    for i, (x, z, h) in enumerate(((-5, -4, 4), (-1, -4.5, 6), (3, -4, 3), (-5, 4, 5), (3, 4, 6), (-5.5, 0, 3), (3.5, 0, 4))):
        m.box("head", (x, 38, z), (2, h, 2), {"*": "w", "front": st(2, h, "w", (i % 2, 1, "W", "W"))}); m.box("head", (x + .5, 38 + h, z + .5), (1, 2, 1), {"*": "F", "front": ["f", "F"], "top": ["f"]}, lift=1)
    for i, x in enumerate((-5.6, 4.6)): m.box("head", (x, 33 - i, -4.7), (1, 4 + i, 1), "w")                                                # wax runs down the hood
    ring = st(21, 21, lambda i, j: "o" if 72 < (i - 10) ** 2 + (j - 10) ** 2 < 104 or (abs(i - 10) < 1 or abs(j - 10) < 1 or abs(abs(i - 10) - abs(j - 10)) < 1) and 40 < (i - 10) ** 2 + (j - 10) ** 2 < 80 else ".")
    m.box("head", (-10.5, 23, 7), (21, 21, 1), {f: ring for f in FB}, folds=.1)
    m.box("head", (-3.5, 24.5, -6), (7, 10, 2), {"*": "w", "front": st(7, 10, "w", (0, 0, ".wwwww.", "wwwowww", "wwkkkww", "wkeeekw", "keeFeek", "wkeeekw", "wwkkkww", "Wwwewww", "WWwewwW", "..WWW..")), "left": st(2, 10, "W"), "right": st(2, 10, "w")}, plate=False, folds=.1)
    for k in (-1, 1): m.box("arm_r" if k < 0 else "arm_l", (-10 if k < 0 else 5, 16, -3), (5, 10, 6), {"*": "r"}, folds=.6)
    for k, a in ((-1, "arm_r"), (1, "arm_l")):
        x = -11 if k < 0 else 4; m.box(a, (x, 11, -4), (7, 7, 9), {q: st(7 if q in FB else 9, 7, "r", (0, 5, "ooooooooo", "R.RR.RRR.")) for q in ("front", "back", "left", "right")} | {"bottom": st(7, 9, "k")}, folds=.6); m.box(a, (x + 2, 9, -2), (3, 4, 3), {"*": "s", "front": ["sss", "sks", "sss", "s.s"]})
    # staff with a swinging censer
    m.bone("staff", (-7.5, 10, 0), (46, 0, -14), "arm_r"); m.box("staff", (-8, -8, -1.5), (1, 40, 1), {"*": "t"}); m.box("staff", (-9, 28, -2), (3, 2, 2), "o", plate=True); hoop = st(11, 11, ".", (0, 0, "...ooooo...", "..oo...oo..", ".oo........", "oo.........", "oo.........", "oo.........", "oo.......o.", ".oo.....oo.", "..oo...oo..", "...ooooo...", ".....o.....")); m.box("staff", (-13, 30, -1.5), (11, 11, 1), {"front": hoop, "back": [q[::-1] for q in hoop]}, folds=.1)
    m.bone("censer", (-4, 38, -1), (0, 0, 12), "staff"); m.box("censer", (-4.5, 31, -1.5), (1, 6, 1), {k: ["n", ".", "n", ".", "n", "."] for k in ("front", "back", "left", "right")}); m.box("censer", (-6.5, 26, -3.5), (5, 5, 5), {k: ["ooooo", "ofFfo", "oFfFo", "ofFfo", "ooooo"] for k in ("front", "back", "left", "right")} | {"top": st(5, 5, "o"), "bottom": st(5, 5, "o")}); m.box("censer", (-5.5, 31, -2.5), (3, 1, 3), "o"); m.box("censer", (-5, 25, -2), (2, 1, 2), "o")
    # an open book hangs in the air before the left hand
    pg = lambda s: st(8, 10, "p", (1, 1, "kkkk k", " ", "kk kkk", " ", "kkk kk") if s else (1, 1, "  ee", " ekke", "  ee", " ", "kkk kk"), (1, 7, "k kkk"))
    for k in (-1, 1): m.box("book", (8 if k < 0 else 16, 22, -15), (8, 10, 1), {"front": pg(k > 0), "back": st(8, 10, "b", (0, 0, "oo    oo", "o      o"), (0, 8, "o      o", "oo    oo")), "*": "p"}, rot=(-24, -18 * k, 0), pivot=(16, 22, -14), folds=.05)
    m.box("book", (15.5, 18, -16), (1, 6, 0), {f: ["e"] * 5 + ["."] for f in FB}, rot=(-10, 0, 0), pivot=(16, 22, -14))
    return m


def golem():
    def br(seed, moss=2):
        r = random.Random(seed); gr = {}
        def f(i, j):
            if i not in gr: gr[i] = r.randint(0, moss)
            if j < gr[i]: return "g"
            return "m" if j % 5 == 4 or (i + (j // 5 % 2) * 4) % 8 == 7 else "s"
        return f
    def blk(w, h, d, seed, moss=2, **o):
        return {k: st(w if k in FB else d, h, br(seed + i, moss)) for i, k in enumerate(("front", "back", "left", "right"))} | {"top": st(w, d, lambda i, j: "g" if moss and (i * 7 + j * 5 + seed) % 5 else "s"), "bottom": st(w, d, "m")} | o
    m = Model({"s": ("#8b8a80", 1.2), "m": "#4c4c49", "g": ("#5f7f3c", 1.15), "i": ("#565a60", 1.2), "k": "#101418", "c": ("#46d3e8", 1.0), "C": "#d8fbff", "o": "#b98d3f", "r": "#86502f", "b": "#a7aeb6", "u": "#5b3d26", "f": "#e6dccb", "F": "#c2493a"}, 256)
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 16, 0), (8, 0, 0), "root"); m.bone("head", (0, 36, -5), (6, 10, 0), "body"); m.bone("arm_r", (-15, 33, 0), (-26, 0, 6), "body"); m.bone("arm_l", (15, 33, 0), (-6, 0, -8), "body"); m.bone("leg_r", (-6, 14, 0), (-8, 0, 0), "root"); m.bone("leg_l", (6, 14, 0), (8, 0, 0), "root")
    m.box("leg_r", (-10, 8, -4), (8, 7, 8), blk(8, 7, 8, 3, 0), twin="leg_l"); m.box("leg_r", (-11.5, 0, -6), (11, 9, 11), blk(11, 9, 11, 9, 1, front=st(11, 9, br(4, 1), (0, 3, "iiiiiiiiiii", "iiiiiiiiiii"), (2, 3, "k     k"))), plate=True, twin="leg_l")
    m.box("body", (-7, 13, -4), (14, 7, 9), blk(14, 7, 9, 21, 0)); m.box("body", (-13, 19, -8), (26, 17, 16), blk(26, 17, 16, 30, 3, front=st(26, 17, br(31, 3), (7, 3, "...oooooo...", "..okkkkkko..", ".okkkkkkkko.", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "okkkkkkkkkko", "oooooooooooo"), (7, 3, "ss ", "s"), (16, 3, " ss", "  s"))), plate=True)
    # the vault in its chest: crystal behind bars
    m.box("body", (-3, 21, -9), (6, 8, 2), {"*": "c", "front": st(6, 8, "c", (0, 0, "..CC..", ".cCCc.", "ccCCcc", "cCCCCc", "cCCCCc", "ccCCcc", ".cCCc.", "..cc.."))}, folds=.1, lift=1)
    for x in (-5, -2, 1, 4): m.box("body", (x, 20, -10), (1, 11 if abs(x + .5) < 3 else 9, 1), "i", plate=True)
    m.box("body", (-6, 24, -10.5), (12, 1, 1), "i"); m.box("body", (-1.5, 22.5, -11.5), (4, 4, 1), {"*": "o", "front": ["oooo", "okko", "okko", "oooo"]}, plate=True)
    m.box("body", (-14, 21, -8.5), (28, 2, 17), {k: st(28 if k in FB else 17, 2, "i", *[(x, 0, "k") for x in range(1, 28, 5)]) if k != "front" else st(28, 2, "i", (8, 0, "............", "............"), (2, 0, "k"), (25, 0, "k")) for k in ("front", "back", "left", "right")} | {"top": st(28, 17, "."), "bottom": st(28, 17, ".")}, plate=True)
    m.box("head", (-5, 35, -12), (10, 9, 9), blk(10, 9, 9, 50, 2, front=st(10, 9, "s", (0, 0, "gggsgggggg", " g  g gg", "", "kkkkkkkkkk", "kCCkkkkCCk", "kcckkkkcck", "    kk", "    cc", "    cc")))); m.box("head", (-6, 40, -13), (12, 3, 4), {"*": "s", "front": st(12, 3, "s", (5, 0, "oo", "oo", "oo")), "top": st(12, 4, "g")}, plate=True); m.box("head", (-4, 32, -11), (8, 4, 7), blk(8, 4, 7, 61, 0))
    for k in (-1, 1): m.box("head", (-8 if k < 0 else 5, 38, -9), (3, 8, 3), {"*": "s", "front": st(3, 8, "s", (0, 5, "ccc"))}, rot=(0, 0, -8 * k), pivot=(5 * k, 38, -8))
    for a, k in (("arm_r", -1), ("arm_l", 1)):
        x = lambda v, w: v if k > 0 else -v - w; big = k < 0
        m.box(a, (x(13, 12), 28, -7), (12, 11, 14), blk(12, 11, 14, 70 + k, 4), plate=True); m.box(a, (x(16, 6), 22, -3), (6, 6, 6), {"*": "c", "front": st(6, 6, "c", (2, 0, *["CC"] * 6))}, folds=.1, lift=1)           # light holds the arm, there is no joint
        for j, (dx, dy, dz) in enumerate(((13, 25, -4), (23, 23, 2), (15, 23, 4))): m.box(a, (x(dx, 2), dy, dz), (2, 2, 2), "s", rot=(20 * j, 30, 15), pivot=(x(dx, 2) + 1, dy + 1, dz + 1))
        w = 15 if big else 12; h = 17 if big else 14; m.box(a, (x(12, w), 23 - h, -8), (w, h, 14), blk(w, h, 14, 80 + k, 1, front=st(w, h, br(90 + k, 1), (0, h - 7, "i" * w, "i" * w), (2, h - 7, "k"), (w - 3, h - 7, "k"), (w // 2 - 2, 2, " cc ", "c  c", "c  c", " cc "))), plate=True)
        for q in range(3): m.box(a, (x(12 + q * w // 3 + .5, w // 3 - 1), 19 - h, -9), (w // 3 - 1, 5, 8), {"*": "s", "front": st(w // 3 - 1, 5, "s", (0, 2, "mmmm"))}, plate=True)
        m.box(a, (x(11, 3), 20 - h, -5), (3, 6, 5), "s", plate=True)
    # what the last ones left in it: a sword in the shoulder, mushrooms
    m.box("body", (7, 34, 1), (1, 14, 2), {"*": "b"}, rot=(-16, 0, -22), pivot=(8, 36, 2), folds=.05); m.box("body", (5, 48, .5), (5, 1, 3), "o", rot=(-16, 0, -22), pivot=(8, 36, 2)); m.box("body", (7, 49, 1), (1, 4, 2), "u", rot=(-16, 0, -22), pivot=(8, 36, 2))
    for x, z, h in ((-8, -5, 3), (-11, -2, 2), (-6, 1, 2)): m.box("body", (x, 36, z), (1, h, 1), "f"); m.box("body", (x - 1, 36 + h, z - 1), (3, 2, 3), {"*": "F", "top": ["FfF", "FFF", "fFF"], "front": ["FFf", "FFF"]})
    m.box("body", (12, 15, -9), (1, 7, 0), {f: ["g", "g", "g", "g", "g", "g", "g"] for f in FB}); m.box("body", (-11, 13, -8.5), (3, 7, 0), {f: ["ggg", "ggg", "g.g", "g.g", "g.g", "..g", "..g"] for f in FB})
    return m


def bat():
    m = Model({"f": ("#4a3a4c", 1.2), "l": ("#7a6272", 1.15), "k": "#120d14", "w": "#f1e8d0", "e": "#ff5a3c", "m": ("#7b3442", 1.15), "M": "#9e4a52", "b": "#cbb79a", "n": "#b07c80", "y": "#ffb84a", "Y": "#fff0b4", "i": "#3c3f46", "o": "#c08a3c"}, 256)
    m.alpha = {"y": 95}
    m.bone("root", (0, 0, 0)); m.bone("body", (0, 22, 0), (10, 0, 0), "root"); m.bone("head", (0, 30, -4), (6, 12, 0), "body"); m.bone("wing_r", (-5, 29, 1), (0, 16, 14), "body"); m.bone("wing_l", (5, 29, 1), (0, -16, -14), "body"); m.bone("tip_r", (-21, 31, 1), (0, 22, -26), "wing_r"); m.bone("tip_l", (21, 31, 1), (0, -22, 26), "wing_l"); m.bone("lamp", (0, 18, -3), None, "body"); m.bone("belly", (0, 18, -3), None, "body")
    # the lantern it swallowed, seen through the thin skin of the belly
    m.box("lamp", (-2.5, 14, -6), (5, 7, 5), {k: ["iiiii", "iYYYi", "iYYYi", "iYYYi", "iYYYi", "iYYYi", "iiiii"] for k in ("front", "back", "left", "right")} | {"top": st(5, 5, "i"), "bottom": st(5, 5, "i")}, folds=.05, lift=1); m.box("lamp", (-1, 21, -4), (2, 2, 1), "i")
    m.box("belly", (-6, 11, -8), (12, 11, 10), {"front": st(12, 11, "y", (0, 0, "ffyyyyyyyyff", "fyyyyyyyyyyf"), (0, 9, "fyyyyyyyyyyf", "fffyyyyyyfff")), "left": st(10, 11, "f", (0, 2, *["yyyyy"] * 7)), "right": st(10, 11, "f", (5, 2, *["yyyyy"] * 7)), "back": st(12, 11, "f"), "top": st(12, 10, "f"), "bottom": st(12, 10, "f")}, folds=.3)
    m.box("body", (-6, 21, -5), (12, 11, 10), {"*": "f", "front": st(12, 11, "l", (0, 0, "ffflllllllff", "ffllllllllff"), (0, 7, " l  l  l  l ", "f lf lf lf l".replace(" ", "l")))}, folds=.6); m.box("body", (-7, 25, -7), (14, 6, 12), {k: torn(14 if k in FB else 12, 6, "l", 3, 30 + i) for i, k in enumerate(("front", "back", "left", "right"))} | {"top": st(14, 12, "l")}, folds=.7)
    m.box("body", (-4, 9, -3), (8, 4, 6), "f", folds=.6)
    for x in (-5, 2): m.box("body", (x, 5, -2), (3, 6, 3), "f"); m.box("body", (x - .5, 3, -4), (4, 3, 2), {"*": "l", "front": ["llll", "wlwl", "w.w."]}); m.box("body", (x, 3, 1), (2, 3, 1), "w")
    m.box("head", (-6, 28, -13), (12, 10, 10), {"*": "f", "front": st(12, 10, "f", (0, 1, " kkk    kkk", " keeek keeek"[:12], " keek  keek ", " kkk    kkk"), (0, 2, " keek  keek "), (3, 6, "llllll", "llllll", "kkkkkk", "mmmmmm")), "right": st(10, 10, "f", (6, 7, "lll", "kkk")), "left": st(10, 10, "f", (0, 7, " lll", " kkk"))}, folds=.4)
    m.box("head", (-2.5, 30, -14.5), (5, 4, 2), {"*": "n", "front": ["n.n.n".replace(".", "n"), "nkkkn".replace("kkk", "knk"), "nknkn", ".nnn."]}, lift=1); m.box("head", (-1.5, 33.5, -14), (3, 2, 1), {"*": "n", "front": [".n.", "nnn"]}, lift=1); m.box("head", (-4, 27, -13.5), (8, 3, 7), {"*": "l", "front": st(8, 3, "l", (0, 0, "kkkkkkkk")), "top": st(8, 7, "m")})
    for x in (-3.5, 2.5): m.box("head", (x, 25, -14.5), (1, 5, 1), "w")
    m.box("head", (-.5, 28, -14.2), (1, 1, 1), "w")
    for k in (-1, 1):
        ear = st(8, 14, ".", (0, 0, "......f.", ".....ff.", "....fff.", "...ffnf.", "..ffnnf.", ".ffnnnf.", ".fnnMnff", "ffnnMnnf", "ffnMMnnf", "ffnMnnnf", "ffnMnnff", ".fnnnnf.", ".ffnnff.", "..ffff.."))
        if k < 0: ear = [q[::-1] for q in ear]
        m.box("head", (1.5 if k > 0 else -9.5, 36, -8), (8, 14, 2), {"front": ear, "back": [q[::-1].replace("n", "f").replace("M", "f") for q in ear], "top": st(8, 2, "."), "bottom": st(8, 2, "f"), "right": st(2, 14, "." ), "left": st(2, 14, ".")}, rot=(-10, -16 * k, -16 * k), pivot=(4 * k, 37, -7), folds=.3)
        m.box("head", (9 if k > 0 else -10, 39, -8.5), (1, 3, 3), {"*": "o", "left": ["ooo", "o.o", "ooo"], "right": ["ooo", "o.o", "ooo"]}, rot=(-10, -16 * k, -16 * k), pivot=(4 * k, 37, -7)) if k < 0 else None
    # wings: arm, then the hand with three fingers and a hook; the skin between them is torn
    for k in (-1, 1):
        a, t = ("wing_r", "tip_r") if k < 0 else ("wing_l", "tip_l"); X = lambda v, w: v if k > 0 else -v - w; fl = (lambda q: q) if k > 0 else (lambda q: [r[::-1] for r in q])
        def skin(w, h, low, ribs, hole):
            def f(i, j):
                if j > low(i) or any((i - x) ** 2 + (j - y) ** 2 < q for x, y, q in hole): return "."
                return "M" if any(abs(i - x - (j * sl)) < .6 for x, sl in ribs) or (i * 3 + j * 5) % 17 == 0 else "m"
            return st(w, h, f)
        s1 = skin(17, 20, lambda i: 14 + 5 * abs(((i / 8.5) % 1) - .5) * 2 - (i < 2) * 3, ((8, 0), (3, .1)), ((12, 11, 2.2),)); s2 = skin(26, 28, lambda i: 26 - i * .55 - 6 * (1 - abs(((i / 8.7) % 1) - .5) * 2), ((8, .25), (0, .05), (15, .5)), ((13, 13, 2.6), (6, 20, 1.6)))
        m.box(a, (X(5, 17), 12, 1), (17, 20, 1), {"front": fl(s1), "back": fl(s1)[::1] and [r[::-1] for r in fl(s1)], "top": st(17, 1, "."), "bottom": st(17, 1, "."), "left": st(1, 20, "."), "right": st(1, 20, ".")}, folds=.3)
        m.box(t, (X(21, 26), 4, 1), (26, 28, 1), {"front": fl(s2), "back": [r[::-1] for r in fl(s2)], "top": st(26, 1, "."), "bottom": st(26, 1, "."), "left": st(1, 28, "."), "right": st(1, 28, ".")}, folds=.3)
        m.box(a, (X(4, 18), 30, 0), (18, 3, 3), {"*": "f"}, folds=.5); m.box(t, (X(21, 14), 30.5, .5), (14, 2, 2), {"*": "f"}, folds=.5); m.box(t, (X(35, 12), 31, .5), (12, 1, 2), "b")
        m.box(t, (X(20, 3), 32, -1), (3, 3, 3), "f"); m.box(t, (X(21, 1), 35, -1), (1, 4, 2), "w", rot=(14, 0, 0), pivot=(21 * k, 35, 0))
        for v, z, n in ((21.5, 6, 22), (28, 20, 19), (36, 34, 13)): m.box(t, (X(v, 1), 31 - n, .4), (1, n, 1), "b", rot=(0, 0, z * k * .8), pivot=(v * k, 31, 1))
    return m


ALL = {f.__name__: f for f in (orc, lizard, deadknight, cultist, golem, bat)}
HIGH = {"orc": 46, "lizard": 46, "deadknight": 54, "cultist": 54, "golem": 58, "bat": 58}
if __name__ == "__main__":
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for n in sys.argv[2:] or ALL:
        m = ALL[n](); m.save(os.path.join(out, n)); q = geo_quads(os.path.join(out, n + ".geo.json"), m.img); print(n, sum(len(b["cubes"]) for b in m.bones.values()), "boxes")
        h = HIGH[n]; k = 520 / h; w = 1.55 if n == "bat" else 1.15; ims = [draw(q, yaw, 10, k, size=(h * w, h), center=(0, h / 2 - 2, 0)) for yaw in (-32, 32, 150)]
        o = Image.new("RGB", (sum(i.width for i in ims), 520)); x = 0
        for i in ims: o.paste(i, (x, 0)); x += i.width
        o.save(os.path.join(out, n + "_view.png"))
