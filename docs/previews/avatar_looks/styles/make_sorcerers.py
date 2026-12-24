"""Sorcerer types: the magic decides the marks, which arms are bare and what floats round them. Six types, for the owner's yes, not in the mod yet. (The crystal sorcerer of group 2 stays.)"""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_classes2 import *
SK = lambda ch="s": FULL(ch)
def glow(*c): return [hexrgb(x) for x in c]
def tile(a, x, y, z, rows, rot=(0, 0, 0), t=0):
    """a flat floating sign, readable from both sides"""
    w, h = len(rows[0]), len(rows); a.box(B, [x, y, z], [w, h, t], {"front": rows, "back": [r[::-1] for r in rows]} | ({f: [r[0] * t for r in rows] for f in ("left", "right")} if t else {}), 0, list(rot), [x + w / 2, y + h / 2, z], **J)
def arm(s, part, under, over=None):
    s.strip(part, under, seed=5, folds=.1, mirror=False); s.cap(part, "top", [under[0][0] * 4] * 4, mirror=False); s.cap(part, "bottom", [under[-1][0] * 4] * 4, mirror=False)
    s.strip(part, over or [NL] * 12, over=True, seed=7, mirror=False); top = (over or ["."])[0][0]
    if top != ".": s.cap(part, "top", [top * 4] * 4, over=True, mirror=False)
SLEEVE = [FULL("c")] * 11 + [SK()]
def coat(a, m="m", t="a", h=10):
    lo = 12 - h
    a.box(RL, [-4.7, lo, 1.8], [5, h, 1], {f: hem(5, h, m, t) for f in ("front", "back")} | {"left": [m] * h, "right": [t] * h}, 0, [9, 0, 0], [-2, 12, 2]); a.box(RL, [-5.1, lo, -2.5], [1, h, 5], {f: hem(5, h, m, t) for f in ("left", "right")} | {"front": [t] * h, "back": [m] * h}, 0, [0, 0, 8], [-4, 12, 0])

def rune(s):
    """long robe, right sleeve to the wrist, left arm bare and written over from shoulder to hand; stone tablets with runes stand round the shoulders"""
    s.mats["g"] = glow("#0f4a6a", "#1f86a8", "#46c8dc", "#a4f4ff", "#ffffff"); s.mats["i"] = ramp("#6f7484", 1.2)
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["mmmm|mm...mmm|mmmm|mmmmmmmm", "mmmm|mmm.ammm|mmmm|mmmggmmm", "mmmm|mmmaammm|mmmm|mmgmmgmm", "mmmm|mmmamgmm|mmmm|mmgggmmm", "mmmm|mmmammmm|mmmm|mmgmmgmm", "mmmm|mmmamgmm|mmmm|mmgggmmm", "mmmm|mmmammmm|mmmm|mmmmmmmm", BODY("a"), "bbbb|bbbggbbb|bbbb|bbbbbbbb", "mmmm|mmma.mmm|mmmm|mmmmmmmm", "mmmm|mmma.mmm|mmmm|mmmmmmmm", "mmmm|mmma.mmm|mmmm|mmmmmmmm"], ["mmmmmmmm"] * 3 + ["mm...mmm"])
    arm(s, "arm_r", SLEEVE, [FULL("m")] * 9 + [FULL("a")] + [NL] * 2)
    arm(s, "arm_l", [SK(), R4("sggs", "sgsg", "sggs", "gsgs"), R4("sgss", "sggs", "sgss", "ggss"), R4("gggs", "sgss", "gggs", "sgsg"), SK(), R4("gsgs", "ggsg", "gsgs", "sggs"), R4("sggs", "gsgg", "sggs", "sgsg"), R4("gsgs", "sgss", "gsgs", "gggs"), SK(), FULL("a"), R4("sgsg", "gsgs", "sgsg", "gsgs"), SK()])
    legs(s, [FULL("n")] * 7 + [FULL("b")] * 5, [NL] * 6 + [FULL("a")] + [NL] * 5); a = Armour({**s.mats, "g": s.mats["g"]}, 128)
    a.box(RA, [-8, 13, -2], [4, 4, 4], ring((4, 4, 4, 4), 4, "m", "a"), .55, **J); a.box(B, [-5, 22.4, -3], [10, 2, 6], ring((10, 10, 6, 6), 2, "m", "a") | {"top": solid(10, 6, "m")}, 0, **J)
    signs = (["iiii", "igii", "iggi", "igii", "iiii"], ["iiii", "iggi", "igii", "iggi", "iiii"], ["iiii", "igii", "iigi", "iggi", "iiii"], ["iiii", "iigi", "iggi", "igii", "iiii"])
    for (x, y, z, r), g in zip(((-13, 21, -1, 24), (9.4, 22, -1, -24), (-10.4, 27, 5, 12), (6.6, 28, 5, -12)), signs): tile(a, x, y, z, g, (0, r, r / 4), 1)
    coat(a); return a

def swarm(s):
    """no sleeves at all: hive lines run down both arms; beetles and moths circle"""
    s.mats["g"] = glow("#5a4a08", "#a08a18", "#d9c83a", "#f4ee7a", "#ffffd0"); s.mats["w"] = ramp("#cfd8a0", 1.2); s.mats["x"] = ramp("#1f1c18", 1.4)
    torso(s, [BODY("s")] * 2 + [BODY("c")] * 7 + [BODY("n")] * 3, ["...m|mg....gm|m...|mm.gg.mm", "mm.m|mmg..gmm|m.mm|mmmggmmm", "mmmm|mmmggmmm|mmmm|mmgmmgmm", "mgmm|mmgmmgmm|mmgm|mmmggmmm", "mmmm|mmmggmmm|mmmm|mmgmmgmm", "mgmm|mmgmmgmm|mmgm|mmmggmmm", "mmmm|mmmggmmm|mmmm|mmmmmmmm", BODY("a"), "bbbb|bbbaabbb|bbbb|bbbbbbbb", "mmmm|mmm..mmm|mmmm|mmmmmmmm", "m.mm|mm....mm|mm.m|mmmmm.mm", "m..m|m......m|m..m|mm.mm..m"], ["mm....mm"] * 4)
    comb = [SK(), R4("sgsg", "gsgs", "sgsg", "gsgs"), R4("gsgs", "sgsg", "gsgs", "sgsg"), R4("sgsg", "gsgs", "sgsg", "gsgs"), R4("ssgs", "sgss", "ssgs", "sgss"), R4("sgss", "ssgs", "sgss", "ssgs"), R4("ssss", "sgss", "ssss", "ssgs")]
    for p in ("arm_r", "arm_l"): arm(s, p, comb + [FULL("b"), FULL("b"), FULL("b"), SK(), SK()], [NL] * 6 + [FULL("a"), NL, R4("bbbb", "bggb", "bbbb", "bbbb"), FULL("a"), NL, NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("a"), R4("bbbb", "bggb", "bbbb", "bbbb")] + [NL] * 5); a = Armour(s.mats, 128)
    for sx in (1, -1): a.box(B, [1 if sx > 0 else -5, 23.4, 2.4], [4, 4, 1], {"back": ["m..m", "mmmm", "mgmm", "mmmm"], "front": ["m..m", "cccc", "cccc", "cccc"]}, 0, [-16, 0, 10 * -sx], [0, 23.4, 3], **J)      # collar like wing cases
    for x, y, z, r in ((-11.6, 26, -2, 20), (9.4, 20, -3, -30), (7.4, 30.4, 2, -14), (-9.6, 17, 4, 40)):                                                  # beetles
        P = [x + 1, y + .5, z + 1.5]; a.box(B, [x, y, z], [2, 1, 3], {"top": ["gg", "xx", "xx"], "bottom": ["xx"] * 3, "front": ["gg"], "back": ["xx"], "left": ["xxg"], "right": ["gxx"]}, 0, [12, r, 0], P, **J)
        for sx in (1, -1): a.box(B, [x + (1.6 if sx > 0 else -1.6), y + 1, z + 1], [2, 0, 2], {f: ["ww", "w."] for f in ("top", "bottom")}, 0, [12, r, 28 * sx], P, **J)
    for x, y, z, r in ((-9.4, 31, 1, 10), (10, 25.4, 2, -20)):                                                                                            # moths
        P = [x + .5, y + 1, z]; a.box(B, [x, y, z - .5], [1, 2, 1], "x", 0, [0, r, 0], P, **J)
        for sx in (1, -1): a.box(B, [x + 1 if sx > 0 else x - 3, y - .4, z], [3, 3, 0], {f: ((["gg.", "wgw", ".w."] if (f == "front") == (sx > 0) else [".gg", "wgw", ".w."])) for f in ("front", "back")}, 0, [0, r + 28 * sx, 0], P, **J)
    skirt(a, "m", "a", 7, 12.2, 9, n=3); return a

def ember(s):
    """bare arms and open chest, fire climbs both hands; half skirt of a dancer; flames hang in the air"""
    s.mats["g"] = glow("#8a1c08", "#d8481a", "#ff8a2a", "#ffc85a", "#fff4c0")
    torso(s, [BODY("s")] * 7 + [BODY("b"), BODY("b")] + [BODY("n")] * 3, ["mm..|m......m|..mm|mmmmmmmm", "mm..|mm....mm|..mm|mmmggmmm", ".m..|am.gg.ma|..m.|mmgggmmm", "....|.a.gg.a.|....|ammggmma", "....|........|....|.ammmma.", "....|........|....|..aaaa..", "....|........|....|........", "aaaa|aaaggaaa|aaaa|aaaaaaaa", "bbbb|bbbaabbb|bbbb|bbbbbbbb", NB, NB, NB], ["mmmmmmmm"] * 2 + ["mm....mm"] * 2)
    fire = [SK(), SK(), FULL("a"), SK(), R4("sgss", "sssg", "ssgs", "ssss"), R4("sgsg", "ssgs", "gsgs", "gsss"), R4("gggs", "gsgg", "ggsg", "ggsg"), R4("gggg", "ggsg", "gggg", "gggs")] + [FULL("g")] * 4
    for p in ("arm_r", "arm_l"): arm(s, p, fire)
    legs(s, [FULL("n")] * 8 + [FULL("b")] * 4, [NL] * 7 + [FULL("a")] + [NL] * 4); a = Armour(s.mats, 128)
    a.box(B, [-4.6, 22.6, -2.8], [9, 2, 6], ring((9, 9, 6, 6), 2, "m", "a") | {"top": solid(9, 6, "m")}, 0, **J)
    flame = lambda k: [[".g.", ".gg", "ggg", "gag", ".g."], ["g..", "gg.", "ggg", "gga", ".gg"]][k % 2]
    for k, (x, y, z, r) in enumerate(((-12, 25, 0, 30), (9, 24, 0, -30), (-9, 31, 4, 10), (6.4, 32, 4, -10), (-1.5, 35, 5, 0))): tile(a, x, y, z, flame(k), (0, r, 0)); tile(a, x, y, z, flame(k + 1), (0, r + 90, 0))
    a.box(RL, [-4.7, 1.6, 1.8], [5, 10, 1], {f: rag(5, 10, "m", 3, 3) for f in ("front", "back")} | {"left": ["m"] * 10, "right": ["a"] * 10}, 0, [11, 0, 0], [-2, 12, 2]); a.box(RL, [-5.1, 3.6, -2.4], [1, 8, 5], {f: rag(5, 8, "m", 4, 6) for f in ("left", "right")} | {"front": ["a"] * 8, "back": ["m"] * 8}, 0, [0, 0, 9], [-4, 12, 0], **J)
    return a

def storm(s):
    """left arm armoured in cloth, right arm bare with a lightning scar that runs over the chest; bolts and small clouds"""
    s.mats["g"] = glow("#3a4a8a", "#6a8ae0", "#9ac8ff", "#d8f0ff", "#ffffff"); s.mats["w"] = ramp("#aab4c8", 1.0); s.mats["i"] = ramp("#7a8298", 1.2)
    torso(s, [BODY("s")] * 1 + [BODY("c")] * 8 + [BODY("n")] * 3, ["....|gg....mm|mmmm|mmmmm...", "mm..|.ggammmm|mmmm|mmmmmm.m", "mmmm|mmgammmm|mmmm|mmmgmmmm", "mmmm|mmaggmmm|mmmm|mmggmmmm", "mmmm|mmammgmm|mmmm|mmmggmmm", "mmmm|mammmmgm|mmmm|mmggmmmm", "mmmm|ammmmmmm|mmmm|mmmgmmmm", BODY("i"), "bbbb|bbbggbbb|bbbb|bbbbbbbb", "mmmm|m.....mm|mmmm|mmmmmmmm", "mmmm|......mm|mmmm|mmmmmmmm", "aaaa|......aa|aaaa|aaaaaaaa"], ["mmmmmmmm"] * 2 + ["....mmmm"] * 2)
    arm(s, "arm_r", [R4("ssss", "ssgs", "ssss", "ssss"), R4("ssss", "sggs", "ssss", "ssgs"), R4("sssg", "ggss", "ssss", "sggs"), R4("ssgg", "sgss", "ssss", "ggss"), R4("sggs", "ssgg", "ssss", "sgss"), R4("ssgs", "sssg", "gsss", "ssgg"), R4("ssss", "ssgg", "ggss", "ssss"), R4("ssss", "sggs", "ssgs", "ssss"), FULL("k"), FULL("k"), FULL("k"), SK()], [NL] * 7 + [FULL("a"), NL, NL, FULL("a"), NL])
    arm(s, "arm_l", SLEEVE, [FULL("m")] * 4 + [FULL("a"), FULL("m"), FULL("i"), FULL("i"), R4("iggi", "iigi", "iiii", "iiii"), FULL("i"), FULL("a"), NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("i"), R4("iiii", "iggi", "iiii", "iiii"), FULL("i")] + [NL] * 4); a = Armour(s.mats, 128)
    a.box(LA, [4, 21, -2], [4, 3, 4], ring((4, 4, 4, 4), 3, "i", "a") | {"top": solid(4, 4, "i")}, .5, **J)
    bolt = ["..gg", ".gg.", "gggg", ".gg.", "gg..", "g..."]
    for x, y, z, r in ((-12.6, 21, 0, 20), (8.6, 25, 1, -24), (5, 32.4, 4, -8)): tile(a, x, y, z, bolt, (0, r, 0), 1)
    for x, y, z in ((-11, 28, 2), (8.6, 31.4, 1)): a.box(B, [x, y, z], [4, 1, 3], "w", .1, **J); a.box(B, [x + 1, y + 1, z + .5], [2, 1, 2], "w", .1, **J)
    coat(a, h=9); sheetbox(a, B, [.5, 8, 2.9], [5, 14, 1], rag(5, 14, "a", 4, 5), [9, 0, 0], [3, 22, 3], False); return a

def star(s):
    """long wide sleeves; the marks sit on the hands, the throat and under the eyes; moon, stars and one ringed planet"""
    s.mats["g"] = glow("#6a5a1a", "#c8a83a", "#ffe07a", "#fff4b8", "#ffffff"); s.mats["w"] = ramp("#b8a8e8", 1.2); s.mats["o"] = ramp("#7a5ad0", 1.2)
    sky = lambda w, k: "".join("g" if (x * 7 + k * 5) % 17 == 0 else "m" for x in range(w))
    torso(s, ["ssss|ssgggsss|ssss|ssssssss"] + [BODY("c")] * 8 + [BODY("n")] * 3, ["mmmm|mm....mm|mmmm|mmmmmmmm"] + ["|".join((sky(4, k), sky(3, k + 3) + ("g." if k == 2 else "..") + sky(3, k + 6), sky(4, k + 1), ("mmggmmmm", "mgmmmmmm", "mgmmmmgm", "mmggmmmm")[k - 2] if 2 <= k <= 5 else sky(8, k + 2))) for k in range(1, 7)] + [BODY("a"), "mmmm|mmaggamm|mmmm|mmmmmmmm"] + ["|".join((sky(4, k), "mma..amm", sky(4, k + 2), sky(8, k))) for k in (9, 10, 11)], ["mmmmmmmm"] * 3 + ["mm....mm"])
    for p in ("arm_r", "arm_l"): arm(s, p, [FULL("c")] * 9 + [FULL("a"), R4("sgss", "ggsg", "ssgs", "sgsg"), R4("ggsg", "sggs", "gsgs", "sggs")], ["|".join(sky(4, k + q) for q in range(4)) for k in range(8)] + [NL] * 4)
    legs(s, [FULL("n")] * 8 + [FULL("b")] * 4, [NL] * 12); a = Armour(s.mats, 128)
    for A, x in ((RA, -8), (LA, 4)): a.box(A, [x, 13.6, -2], [4, 3, 4], {f: [sky(4, n), sky(4, n + 2), "aaaa"] for n, f in enumerate(("front", "back", "left", "right"))}, .55, **J)
    a.box(B, [-5, 22, -3], [10, 2, 6], ring((10, 10, 6, 6), 2, "m", "a") | {"top": solid(10, 6, "m")}, 0, **J)
    tile(a, -12.4, 27, 1, [".ggg.", "gg...", "g....", "gg...", ".ggg."], (0, 24, 0), 1)
    for x, y, z, r in ((9, 21, -1, -20), (-11, 20, 1, 20), (-4, 36, 4, 0)): tile(a, x, y, z, [".g.", "ggg", ".g."], (0, r, 12)); tile(a, x, y, z, [".g.", "ggg", ".g."], (0, r + 90, 0))
    a.box(B, [8.6, 29, 1], [3, 3, 3], {f: ["owo", "wow", "owo"] for f in ("front", "back", "left", "right", "top", "bottom")}, 0, [14, 20, 18], [10, 30.5, 2.5], **J); a.box(B, [7.1, 30.5, -.5], [6, 0, 6], {f: ["gggggg", "g....g", "g....g", "g....g", "g....g", "gggggg"] for f in ("top", "bottom")}, 0, [14, 20, 18], [10, 30.5, 2.5], **J)
    skirt(a, "m", "a", 10, 12.2, 7); return a

def bone(s):
    """a hex sorcerer: right arm wrapped in strips, left arm bare with blackened fingers; small skulls and candles"""
    s.mats["g"] = glow("#0d5b46", "#1a9470", "#36c890", "#5af0b0", "#c8ffe4"); s.mats["w"] = ramp("#d8d0b8", 1.2); s.mats["x"] = ramp("#15131a", 1.2)
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mmw..wmm|mmmm|mmwwwwmm", "mmmm|mm.ww.mm|mmmm|mmwggwmm", "mmmm|mmw..wmm|mmmm|mmwwwwmm", "mmmm|mm.ww.mm|mmmm|mmmwwmmm", "mm.m|mmw..wmm|m.mm|mmmmmmmm", "mmmm|mm.ww.mm|mmmm|mmmmmmmm", BODY("a"), "bbbb|bbbwwbbb|bbbb|bbbbbbbb", "mmmm|mm....mm|mmmm|mmmmmmmm", "m.mm|mm....mm|mm.m|mm.mmm.m", "m..m|.m....m.|m..m|m..m.m.."], ["mmmmmmmm"] * 3 + ["mm....mm"])
    arm(s, "arm_r", [FULL("w"), FULL("w"), R4("wwxw", "wxww", "wwww", "wwwx")] * 3 + [FULL("w"), SK(), SK()], [FULL("m")] * 3 + [R4("m.mm", "mm.m", "m..m", ".mm.")] + [NL] * 8)
    arm(s, "arm_l", [SK(), SK(), R4("sgss", "ssss", "ssgs", "ssss"), R4("gggs", "ssgs", "sggg", "sgss"), R4("sgss", "sggg", "ssgs", "gggs"), R4("ssss", "ssgs", "ssss", "sgss"), SK(), R4("sxss", "ssxs", "sssx", "xsss"), R4("xxsx", "sxxs", "xsxx", "xxss"), FULL("x"), FULL("x"), FULL("x")])
    legs(s, [FULL("n")] * 7 + [FULL("b")] * 5, [NL] * 5 + [R4("wwww", "wwww", "wwww", "wwww"), NL, R4("wwww", "wwww", "wwww", "wwww")] + [NL] * 4); a = Armour(s.mats, 128)
    a.box(B, [-5, 22, -3], [10, 3, 6], {"front": rag(10, 3, "m", 1, 4), "back": rag(10, 3, "m", 1, 6), "left": rag(6, 3, "m", 1, 2), "right": rag(6, 3, "m", 1, 3), "top": solid(10, 6, "m")}, 0, **J)
    for x, y, z, r in ((-12, 26, -1, 24), (9, 23, -1, -24), (6.4, 32, 4, -10)):
        P = [x + 1.5, y + 1.5, z + 1.5]; a.box(B, [x, y, z], [3, 2, 3], {"front": ["gwg", "wxw"], "back": ["www"] * 2, "left": ["www"] * 2, "right": ["www"] * 2, "top": ["www"] * 3, "bottom": ["www"] * 3}, 0, [0, r, 0], P, **J); a.box(B, [x + .5, y - 1, z], [2, 1, 2], "w", 0, [0, r, 0], P, **J)
    for x, y, z in ((-9.6, 19, 3), (8.4, 29.4, 2), (-7.6, 32.6, 3)): a.box(B, [x, y, z], [1, 3, 1], "w", 0, **J); a.box(B, [x, y + 3, z], [1, 2, 1], "g", -.2, **J)
    for x in (-3, -1, 1): a.box(B, [x + .4, 20.4, -3.4], [1, 1, 1], "w", 0, **J)
    skirt(a, "m", "m", 8, 12.2, 8, n=4); return a

TYPES = [("Rune sorcerer", rune, ("#2a3f5a", "#3a3f4c", "#b98a4a", "#262c38", "#2a2430"), "folgen", "#2b2a35", "#1f86a8"), ("Swarm sorcerer", swarm, ("#4a4a24", "#2f2c20", "#8a6a2a", "#2f2a20", "#2a2018"), "shizu", "#4a3a2a", "#a08a18"),
         ("Ember sorcerer", ember, ("#8a2418", "#4a1a18", "#d9a93c", "#3a1f1c", "#2a1816"), "asta", "#a8402c", "#d8481a"), ("Storm sorcerer", storm, ("#2f3f6a", "#262a3a", "#b9c0d4", "#23283a", "#1f2230"), "hinata", "#d8d6de", "#6a8ae0"),
         ("Star sorcerer", star, ("#2a2458", "#4a3f7a", "#d9b84a", "#1f1c3a", "#1c1830"), "noelle", "#5a4a9a", "#c8a83a"), ("Hex sorcerer", bone, ("#2b2a30", "#4a4a44", "#4f6a4a", "#26242a", "#1f1c1f"), "folgen", "#8f9c98", "#1a9470")]
if __name__ == "__main__": sheet(TYPES, os.path.join(D, "sheet_sorcerers.png"))
