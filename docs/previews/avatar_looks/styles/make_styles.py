"""Hairstyles, outfits, the undead wight and the winged daemon, for the owner's yes. Original designs painted with the guide's kit. Nothing here is in the mod yet."""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(D, "..", "..", "..", "..", "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head, HEADS; from skin_render import skin_quads, geo_quads, draw, turnaround
from skin_check import check
from PIL import ImageDraw, ImageFont

HUMAN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]
R4 = lambda a, b, c, d: "|".join((a, b, c, d))
FULL = lambda ch, w=4: R4(ch * 4, ch * w, ch * 4, ch * w)
BODY = lambda ch: f"{ch*4}|{ch*8}|{ch*4}|{ch*8}"
NB, NL = "....|........|....|........", "....|....|....|...."

def base(cols, skin, hair, head, iris, slim=False):
    """cols: m main cloth, c shirt, a trim, n trousers, b boots."""
    s = Skin({"s": skin, "h": ramp(hair, .95), "m": ramp(cols[0], 1.1), "c": ramp(cols[1], 1.05), "a": ramp(cols[2]), "n": ramp(cols[3], 1.1), "b": ramp(cols[4], 1.1), "k": ramp("#2b2a35", 1.1)}, slim)
    paint_head(s, head, iris[0], iris[1], "#33303c", "#b4b6c6")
    return s

def arms(s, under, over):
    s.strip("arm_r", under, seed=5, folds=.14); s.cap("arm_r", "top", [under[0][0] * 4] * 4); s.cap("arm_r", "bottom", [under[-1][0] * 4] * 4)
    s.strip("arm_r", over, over=True, seed=7)
    if over[0][0] != ".": s.cap("arm_r", "top", [over[0][0] * 4] * 4, over=True)

def legs(s, under, over):
    s.strip("leg_r", under, seed=6); s.cap("leg_r", "top", [under[0][0] * 4] * 4); s.cap("leg_r", "bottom", [under[-1][0] * 4] * 4)
    s.strip("leg_r", over, over=True, seed=2, lift=1)

def torso(s, under, over, collar=None):
    s.strip("body", under, seed=3); s.cap("body", "top", [under[0][0] * 8] * 4); s.cap("body", "bottom", [under[-1][0] * 8] * 4)
    s.strip("body", over, over=True, seed=8)
    if collar: s.cap("body", "top", collar, over=True)

# ---------------------------------------------------------------- outfits: each paints one skin and returns its 3D parts
def kimono(s):
    torso(s, ["cccc|ccssssc c|cccc|cccccccc".replace(" ", ""), "cccc|cccsscc c|cccc|cccccccc".replace(" ", "")] + [BODY("c")] * 5 + [BODY("k")] * 2 + [BODY("n")] * 3,
          ["mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mmma.amm|mmmm|mmmmmmmm", "mmmm|mmmmaamm|mmmm|mmmaammm", "mmmm|mmmmmaam|mmmm|mmaaaamm", "mmmm|mmmmmmaa|mmmm|mmmaammm", "mmmm|mmmmmmma|mmmm|mmmmmmmm", BODY("a"), BODY("k"), BODY("a"), BODY("m"), BODY("m"), BODY("m")],
          ["mmmmmmmm"] * 3 + ["mma..amm"])
    arms(s, [FULL("c")] * 9 + [FULL("s")] * 3, [FULL("m")] * 8 + [FULL("a")] + [NL] * 3)
    legs(s, [FULL("n")] * 8 + [FULL("c")] * 2 + [FULL("b")] * 2, [R4("mmmm", "mmm.", ".mmm", "mmmm")] * 5 + [R4("mmmm", "mm..", "..mm", "mmmm"), R4("aaaa", "aa..", "..aa", "aaaa")] + [NL] * 5)
    a = Armour(s.mats, 64)
    a.box("armorRightArm", [-9, 13, -3], [5, 5, 6], {"left": ["m" * 6] * 4 + ["a" * 6], "right": ["m" * 6] * 4 + ["a" * 6], "front": ["m" * 5] * 4 + ["a" * 5], "back": ["m" * 5] * 4 + ["a" * 5]}, 0)
    a.box("armorBody", [-3, 13.5, 2.3], [6, 4, 1], "a", 0, mirror=False)
    return a

def knight(s):
    s.mats["i"] = ramp("#b4b9c9", 1.15)
    torso(s, ["cccc|ccccsccc|cccc|cccccccc".replace("ccccsccc", "cccsscc c".replace(" ", ""))] + [BODY("c")] * 7 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 3,
          ["iiii|ii....ii|iiii|iiiiiiii", "iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iiaaaaii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iiiiiiii|iiii|iiiiiiii", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", NB, NB, "iiii|i.mmmm.i|iiii|iimmmmii", "iiii|i.mmmm.i|iiii|iimmmmii", "....|..mmmm..|....|..mmmm.."],
          ["iiiiiiii"] * 3 + ["ii....ii"])
    arms(s, [FULL("m")] * 6 + [FULL("k")] * 6, [NL] * 6 + [FULL("a"), FULL("i"), FULL("i"), FULL("i"), FULL("a"), NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [R4("iiii", "i..m", "m..i", "iiii"), R4("iiii", "...m", "m...", "iiii"), R4("....", "...m", "m...", "...."), NL, R4(".ii.", "iiii", ".ii.", "...."), FULL("i"), R4("aaaa", "aaaa", "aaaa", "aaaa"), FULL("i"), FULL("i"), FULL("i"), NL, NL])
    a = Armour(s.mats, 64)
    a.box("armorRightArm", [-9.5, 21, -3], [6, 4, 6], "i", 0); a.box("armorRightArm", [-9.8, 20.2, -3], [5, 1, 6], "a", 0); a.box("armorRightArm", [-9, 25, -2], [4, 1, 4], "i", 0)
    return a

def noble(s):
    torso(s, ["cccc|cccccccc|cccc|cccccccc"] * 8 + ["kkkk|kkkaakkk|kkkk|kkkkkkkk"] + [BODY("n")] * 3,
          ["mmmm|mm.cc.mm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mmaaaamm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mmaaaamm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|ma....am|mmmm|mmmmmmmm", "mmmm|ma....am|mmmm|mmmmmmmm", "mmmm|a......a|mmmm|mmmaammm", "mmmm|........|mmmm|mmmaammm"],
          ["mmmmmmmm"] * 3 + ["mma..amm"])
    arms(s, [FULL("c")] * 11 + [FULL("s")], [FULL("m")] * 8 + [FULL("a"), FULL("m"), NL, NL])
    legs(s, [FULL("n")] * 5 + [FULL("b")] * 7, [R4("mmmm", "a...", "...a", "mmma")] * 5 + [R4("aaaa", "a...", "...a", "aaaa"), FULL("b"), R4("....", "a..a", "a..a", "....")] + [NL] * 4)
    a = Armour(s.mats, 64)
    a.box("armorBody", [-2, 21, -3.2], [4, 3, 1], "c", 0, mirror=False); a.box("armorBody", [-.5, 21.5, -3.6], [1, 1, 1], "a", 0, mirror=False)
    a.box("armorRightArm", [-9, 23.4, -2.5], [5, 1, 5], "a", .1)
    return a

def mage(s):
    torso(s, [BODY("c")] * 8 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("m")] * 3,
          ["mmmm|mmaaaamm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmaammm", "mmmm|mma..amm|mmmm|mmammamm", "mmmm|ma....am|mmmm|mammmmam", "mmmm|ma....am|mmmm|mammmmam", "mmmm|ma....am|mmmm|mmammamm", "mmmm|ma....am|mmmm|mmmaammm"] + ["mmmm|ma....am|mmmm|mmmmmmmm"] * 5,
          ["mmmmmmmm"] * 3 + ["mma..amm"])
    arms(s, [FULL("c")] * 10 + [FULL("s")] * 2, [FULL("m")] * 9 + [FULL("a")] + [NL] * 2)
    legs(s, [FULL("m")] * 8 + [FULL("b")] * 4, [R4("mmmm", "ma..", "..am", "mmmm")] * 9 + [R4("aaaa", "aa..", "..aa", "aaaa"), NL, NL])
    a = Armour(s.mats, 64)
    a.box("armorBody", [-4.5, 22, 1.6], [9, 4, 3], "m", 0, mirror=False); a.box("armorBody", [-4.5, 23, -2.6], [2, 2, 5], "m", 0, mirror=False); a.box("armorBody", [2.5, 23, -2.6], [2, 2, 5], "m", 0, mirror=False)
    a.box("armorBody", [-1, 22, -3.3], [2, 2, 1], "a", 0, mirror=False)
    a.box("armorRightArm", [-9, 13.6, -3], [5, 4, 6], {f: ["m" * w] * 3 + ["a" * w] for f, w in (("left", 6), ("right", 6), ("front", 5), ("back", 5))}, 0)
    return a

def rogue(s):
    torso(s, [BODY("c")] * 7 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 4,
          ["mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|bmmmmmmm|mmmm|mmmmmmmb", "mmmm|mbmmmmmm|mmmm|mmmmmmbm", "mmmm|mmbmmmmm|mmmm|mmmmmbmm", "mmmm|mmmbammm|mmmm|mmmmbmmm", "mmmm|mmmmbmmm|mmmm|mmmbmmmm", "aaaa|aaaaabaa|aaaa|aabaaaaa", NB, "mmmm|m.....bm|mmmm|bbmmmmmm", "mmmm|m......m|mmmm|mmmmmmmm", ".mm.|........|.mm.|mm.mm.mm", NB])
    arms(s, [FULL("c")] * 3 + [FULL("s")] * 4 + [FULL("k")] * 5, [NL] * 7 + [FULL("b"), R4("bbbb", "baab", "bbbb", "bbbb"), FULL("b"), NL, NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL, NL, FULL("b"), R4("bbbb", "...a", "....", "...."), R4("bb..", "....", "....", "...."), NL, FULL("b"), R4("....", "aa..", "..aa", "....")] + [NL] * 4)
    a = Armour({**s.mats, "f": s.mats["a"]}, 64)
    a.box("armorBody", [-5, 22.5, -3], [10, 3, 6], "f", 0, mirror=False); a.box("armorBody", [1.5, 12, 2.6], [3, 11, 1], {"back": ["fff"] * 9 + ["ff.", ".f."], "front": ["fff"] * 11, "left": ["f"] * 11, "right": ["f"] * 11}, 0, [-8, 0, 6], [3, 23, 3], mirror=False)
    a.box("armorRightLeg", [-4.8, 7, -1.5], [1, 4, 3], "b", 0, mirror=False)
    return a

def fighter(s):
    torso(s, ["ssss|sssssss s|ssss|ssssssss".replace(" ", "")] * 3 + [BODY("w")] * 4 + [BODY("k"), "aaaa|aaaaaaaa|aaaa|aaaaaaaa"] + [BODY("n")] * 3,
          ["mmmm|mm....mm|mmmm|mmmmmmmm"] * 2 + ["mmmm|m......m|mmmm|mmmaammm", "mmmm|m......m|mmmm|mmaaaamm", "mmmm|m......m|mmmm|mmmaammm", "mmmm|m......m|mmmm|mmmmmmmm", "aaaa|a......a|aaaa|aaaaaaaa", NB, "aaaa|aaaaaaaa|aaaa|aaaaaaaa", "....|.....aa.|....|........", "....|.....aa.|....|........", "....|......a.|....|........"],
          ["mmmmmmmm"] * 3 + ["mm....mm"])
    arms(s, [FULL("s")] * 7 + [FULL("w")] * 4 + [FULL("s")], [R4("mmmm", "mmmm", "....", "mmmm"), R4("m.m.", ".m.m", "....", "m.m.")] + [NL] * 5 + [FULL("a"), NL, NL, FULL("a"), NL])
    legs(s, [FULL("n")] * 9 + [FULL("w")] + [FULL("b")] * 2, [R4("nnnn", "n...", "...n", "nnnn")] * 3 + [NL] * 5 + [FULL("a")] + [NL] * 3)
    return None

OUTFITS = [("Traveller coat (now)", None, None), ("Kimono", kimono, ("#7a1f33", "#e6e0d4", "#d9a93c", "#3a3440", "#33281c")), ("Knight", knight, ("#2c4f86", "#4a4d5c", "#d9a93c", "#33364a", "#5b5d72")),
           ("Noble coat", noble, ("#26304f", "#e2e0ea", "#d9a93c", "#d5d3dc", "#1f1e26")), ("Mage robe", mage, ("#4b2f78", "#cfc6e0", "#e0b84a", "#2b2233", "#2a2036")),
           ("Rogue", rogue, ("#3b3a42", "#5a564e", "#a8322c", "#2f2c30", "#5a3d28")), ("Fighter", fighter, ("#c8642c", "#e8e2d0", "#2b2a35", "#e0d8c4", "#2b2a35"))]

# ---------------------------------------------------------------- hair
def locks(s): return Armour({"h": s.mats["h"], "a": ramp("#a8322c")}, 64)
def lock(a, o, sz, r, p, seed, cut=2, side=1):
    w, h, d = sz; f = lambda n: ["h" * n] * (h - cut) + [("h" * n)[:-1] + "." if n > 1 else "h"] * cut
    a.box("armorHead", o, sz, {"front": f(w), "back": f(w), "left": f(d), "right": f(d), "top": ["h" * w] * d}, .1, r, p, seed=seed, mirror=False)
def ponytail(s):
    a = locks(s); a.box("armorHead", [-1.5, 29, 4], [3, 3, 2], "a", 0, mirror=False); lock(a, [-2, 20, 5], [4, 11, 3], [-14, 0, 0], [0, 30, 5], 3); lock(a, [-1.5, 13, 6], [3, 8, 2], [-7, 0, 0], [0, 30, 5], 6, 3); return a
def twintails(s):
    a = locks(s)
    for x in (1, -1):
        X = 4.3 if x > 0 else -7.3; a.box("armorHead", [X, 29, -1], [3, 2, 3], "a", .1, mirror=False); lock(a, [X, 18, -1], [3, 11, 3], [0, 0, -9 * x], [X + 1.5, 29, .5], 3 + x, 1); lock(a, [X + .5, 11, -.5], [2, 8, 2], [0, 0, -6 * x], [X + 1.5, 29, .5], 6 + x, 3)
    return a
def longhair(s):
    a = locks(s)
    for n, (x, w, h) in enumerate(((-4.4, 3, 14), (-1.5, 3, 17), (1.4, 3, 15))): lock(a, [x, 27 - h, 3.2 + n % 2 * .5], [w, h, 2], [-4, 0, (n - 1) * -2], [0, 27, 4], 4 + n, 3)
    lock(a, [-5, 19, -3.5], [1, 9, 2], [0, 0, 0], [0, 0, 0], 9, 2); lock(a, [4, 19, -3.5], [1, 9, 2], [0, 0, 0], [0, 0, 0], 10, 2); return a
def buns(s):
    a = locks(s)
    for x in (2.2, -6.2): lx = x + (.5 if x > 0 else .5); a.box("armorHead", [lx, 30.2, 2], [3, 3, 3], "h", .2, [-20, 0, -18 if x > 0 else 18], [0, 30, 3], seed=5, mirror=False); a.box("armorHead", [lx, 29.4, 2], [3, 1, 3], "a", .3, [-20, 0, -18 if x > 0 else 18], [0, 30, 3], mirror=False)
    return a
def spikes(s):
    e = Armour({"h": s.mats["h"]}, 128)
    def spike(n, yaw, lean, sizes):
        a = math.radians(yaw); r = min(2.4 / max(abs(math.sin(a)), abs(math.cos(a))), 2.9) * min(1, lean / 45)
        x, y, z = round(-math.sin(a) * r, 2), round(30.9 - max(0, lean - 30) * .035, 2), round(-math.cos(a) * r, 2); top = y - 1
        for k, (w, t) in enumerate(sizes): e.box("armorHead", [x - w / 2, top, z - w / 2], [w, t, w], "h", 0, [lean, yaw, 0], [x, y, z], seed=n + k, mirror=False, lift=k - 1); top += t - .25
    big, mid, small = ((4, 3), (4, 2), (3, 2), (2, 2), (1, 2)), ((4, 2), (4, 2), (3, 2), (2, 1), (1, 2)), ((4, 2), (3, 1), (2, 1), (1, 2))
    for n, a in enumerate(((160, 6, big), (34, 30, big), (-30, 34, mid), (76, 44, big), (-72, 49, big), (178, 42, big), (126, 58, mid), (-128, 54, big), (2, 24, mid), (94, 74, mid), (-96, 78, mid), (150, 76, small), (-157, 72, mid), (-12, 46, small))): spike(n * 5, *a)
    return e
HAIRS = [("Short", "folgen", None), ("Layered", "hinata", None), ("Bob", "shizu", None), ("Soft", "noelle", None), ("Side-swept", "charlotte", None), ("Spiky", "asta", spikes), ("Ponytail", "hinata", ponytail), ("Twin tails", "noelle", twintails), ("Long", "charlotte", longhair), ("Buns", "shizu", buns)]

# ---------------------------------------------------------------- undead wight
def wight():
    bone, flesh = ramp("#d8d3bd", 1.15), ramp("#7f927f", 1.1)
    s = Skin({"s": flesh, "o": bone, "h": ramp("#8f9c98", .95), "m": ramp("#2f2b3a", 1.15), "c": ramp("#1d1b24"), "a": ramp("#6f7f58"), "n": ramp("#2a2830", 1.1), "b": ramp("#3b3530"), "x": ramp("#141218"), "r": ramp("#8a3a34")})
    paint_head(s, "folgen", "#0d5b66", "#5af0e8", "#141218", "#0d5b66")
    # the left half of the face is bare skull: socket, cheekbone, nose hole and teeth
    P = lambda x, y, m, l, over=False: s.px("head", "front", x, y, (m, l), over)
    for y in range(3, 8):
        for x in range(4, 8): P(x, y, "o", 3 if y in (3, 6) else 2)
    for x, y in ((5, 4), (6, 4), (5, 5), (6, 5)): P(x, y, "x", 0)
    s.px("head", "front", 5, 5, "#5af0e8"); s.px("head", "front", 6, 4, "#1a8a94")
    P(4, 6, "x", 1); P(3, 6, "x", 0)
    for x in range(8): P(x, 7, "o" if x % 2 else "x", 3 if x % 2 else 1)
    P(1, 6, "s", 0); P(0, 5, "r", 1); P(0, 6, "r", 2)
    for y in range(3, 8):
        for x in range(0, 6): s.px("head", "left", x, y, ("o", 2 if (x + y) % 3 else 1))
    # bare ribs with a dark hollow behind them, spine at the back, torn shroud over it
    ribs = ["cccc|oosooosoo".replace("oosooosoo", "ooooooo o".replace(" ", "")) + "|cccc|ccccoccc"]
    ribs += [("xxxx|xoooooox|xxxx|cccooccc" if y % 2 else "xxxx|xxxooxxx|xxxx|ccccoccc").replace("cccoocccc", "cccooccc") for y in range(1, 7)]
    ribs += ["xxxx|xxxooxxx|xxxx|cccccccc", "bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 3
    torso(s, ribs, ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|m......m|mmmm|mmm.mmmm", "mmmm|m......m|mmmm|mmmmmmmm", "mmmm|m......m|mmmm|mmmmm.mm", "mmm.|m......m|.mmm|mmmmmmmm", "mmmm|mm.....m|mmmm|m.mmmmmm", "m.mm|mm....mm|mm.m|mmmmmmmm", "aaaa|a......a|aaaa|aaaaaaaa", "mmmm|mm....mm|mmmm|mmmmm.mm", "mm.m|m.....mm|m.mm|mm.mmmmm", "m..m|m......m|m..m|m..mm.mm"], ["mmmmmmmm"] * 3 + ["mm....mm"])
    bonearm = [FULL("c")] * 4 + [R4("xoox", "xoox", "xoox", "xoox")] * 5 + [R4("oooo", "oooo", "oooo", "oooo"), R4("oxox", "oxox", "oxox", "oxox"), R4("oxox", "oxox", "oxox", "oxox")]
    s.strip("arm_r", bonearm, seed=5, folds=.1, mirror=False); s.cap("arm_r", "top", ["cccc"] * 4); s.cap("arm_r", "bottom", ["oooo"] * 4)
    s.strip("arm_l", [FULL("c")] * 5 + [FULL("s")] * 4 + [R4("srrs", "ssss", "ssss", "ssss"), FULL("s"), FULL("s")], seed=9, folds=.2)
    for p in ("arm_r", "arm_l"): s.strip(p, [FULL("m")] * 3 + [R4("mmmm", "mm.m", "m.mm", "mmmm"), R4("m.mm", "m..m", "..m.", "mm.m"), R4("m..m", "...m", "....", ".m..")] + [NL] * 2 + [FULL("a") if p == "arm_l" else NL] + [NL] * 3, over=True, seed=7, mirror=False)
    s.cap("arm_l", "top", ["mmmm"] * 4, over=True); s.cap("arm_r", "top", ["mmmm"] * 4, over=True)
    legs(s, [FULL("n")] * 6 + [R4("xoox", "xoox", "xoox", "xoox")] * 3 + [FULL("b")] * 3, [R4("mmmm", "mm..", "..mm", "mmmm")] * 4 + [R4("m.mm", "m...", "...m", "mm.m"), R4("m..m", "m...", "....", ".m.m"), R4("...m", "....", "....", ".m..")] + [NL] * 5)
    a = Armour({"m": s.mats["m"], "o": bone, "a": s.mats["a"], "g": ["#0d5b66", "#1a8a94", "#36c4c8", "#5af0e8", "#b8fffa"]}, 128)
    ragged = lambda w, h: ["m" * w] * (h - 2) + ["".join("m" if i % 3 else "." for i in range(w)), "".join("m" if i % 4 == 1 else "." for i in range(w))]
    a.box("armorHead", [-4.5, 32, -4.8], [9, 1, 10], "m", 0, mirror=False)
    a.box("armorHead", [-4.5, 23, 4.2], [9, 9, 1], {"back": ragged(9, 9), "front": ragged(9, 9), "top": ["m" * 9]}, 0, mirror=False)
    for x in (-5.2, 4.2): a.box("armorHead", [x, 23, -4.8], [1, 10, 10], {f: ragged(10, 10) for f in ("left", "right")} | {"front": ["m"] * 9 + ["."], "top": ["m"] * 10}, 0, mirror=False)
    a.box("armorHead", [-1, 33, -4.9], [2, 1, 1], "m", 0, mirror=False)
    for x, h in ((-4.2, 2), (-1.2, 3), (1.8, 2)): a.box("armorBody", [x, 22, 2.6], [2, h, 1], "o", 0, [-25, 0, 0], [0, 22, 3], mirror=False)      # vertebrae through the shroud
    a.box("armorRightArm", [-8.6, 23.4, -2.5], [4, 1, 5], "o", 0, mirror=False)
    a.box("armorBody", [-1, 17.5, -1.9], [2, 2, 1], "g", 0, mirror=False)                                                               # the soul light in the ribs
    return s, a

# ---------------------------------------------------------------- daemon wings: 2 segments a side, so they can flap in the game
def wings(flap, stem):
    W, img, y0 = 96, Image.new("RGBA", (96, 96)), 0; skin, bone = ramp("#6a1a34", 1.25), ramp("#3a3244", 1.2)
    def paint(u, v, w, h, reach, spines):
        for x in range(w):
            near = min(abs(x - q) for q in spines); lo = [q for q in spines if q <= x]; hi = [q for q in spines if q >= x]
            gap = (hi[0] - lo[-1]) if lo and hi and hi[0] != lo[-1] else 1; t = (x - lo[-1]) / gap if lo and hi else 0
            depth = round(reach(x) - 3.2 * math.sin(math.pi * t))
            for y in range(min(h, max(1, depth))):
                if near == 0: c = bone[3 if y % 4 else 2]
                else: c = skin[max(0, min(4, (3 if y < 2 else 2) - (1 if near == 1 else 0) - (1 if y > depth - 3 else 0) + (1 if (x * 3 + y) % 11 == 0 else 0)))]
                img.putpixel((u + x, v + y), (*c, 255)); img.putpixel((u + w + w - 1 - x, v + y), (*c, 255))
    paint(0, 0, 11, 15, lambda x: 11 + x * .35, (0, 5, 10)); paint(0, 16, 14, 16, lambda x: 15 - x * .55, (0, 4, 9, 13))
    for x in range(40):
        for y in range(8): img.putpixel((x, 40 + y), (*bone[1 + (x * 5 + y * 3) % 3], 255))
    bones = []
    for sx, n in ((-1, "r"), (1, "l")):
        mx = lambda x, w: x if sx > 0 else -x - w
        m = sx < 0
        bones.append({"name": f"wing_{n}", "pivot": [1.5 * sx, 21, 2.4], "rotation": [0, sx * -(26 - flap * 10), sx * -(24 + flap * 24)], "cubes": [
            {"origin": [mx(1.5, 11), 8, 3], "size": [11, 15, 0], "uv": [0, 0], "mirror": m}, {"origin": [mx(1, 12), 22, 2.1], "size": [12, 1, 1], "uv": [0, 40]}, {"origin": [mx(1, 3), 21, 1.8], "size": [3, 2, 2], "uv": [0, 43]}]})
        bones.append({"name": f"wing_{n}2", "parent": f"wing_{n}", "pivot": [12.5 * sx, 22.5, 2.6], "rotation": [0, sx * (14 + flap * 12), sx * (26 + flap * 26)], "cubes": [
            {"origin": [mx(12.5, 14), 7, 2.6], "size": [14, 16, 0], "uv": [0, 16], "mirror": m}, {"origin": [mx(12.5, 14), 22.2, 2.2], "size": [14, 1, 1], "uv": [0, 40]}, {"origin": [mx(11.8, 1), 23, 2], "size": [1, 3, 1], "uv": [12, 43]}]})
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.avatar_daemon_wings", "texture_width": W, "texture_height": W, "visible_bounds_width": 5, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": bones}]}, open(stem + ".geo.json", "w"))
    img.save(stem + ".png"); return geo_quads(stem + ".geo.json", img)

# ---------------------------------------------------------------- sheets
T = os.environ.get("AVATAR_TMP", D)
FONT = ImageFont.load_default(18)
def quads(s, a, stem):
    q = skin_quads(s.img, s.slim)
    if a: a.save(stem, kit=True); q += geo_quads(stem + ".geo.json", a.img)
    return q
def grid(cells, cols, path):
    w, h = cells[0][1].size; rows = -(-len(cells) // cols); out = Image.new("RGB", (w * cols, (h + 26) * rows), (40, 43, 52)); d = ImageDraw.Draw(out)
    for i, (n, im) in enumerate(cells): x, y = i % cols * w, i // cols * (h + 26); out.paste(im, (x, y + 26)); d.text((x + 8, y + 3), n, fill=(255, 225, 130), font=FONT)
    out.save(path); print(path, out.size)
def note(name, img):
    p = os.path.join(T, "_c.png"); img.save(p); F, W = check(p); os.remove(p); print(name, "ok" if not F else F)

if __name__ == "__main__":
    PLAIN = ("#3f6a8a", "#d8d6c0", "#d9a93c", "#46382c", "#5a4632"); own = Image.open(os.path.join(D, "..", "bodies", "human.png"))
    cells = []
    for i, (n, head, extra) in enumerate(HAIRS):
        hc = ("#6a4630", "#2b2a35", "#d9bb6a", "#c96a9a", "#d8d6de", "#a8402c", "#3a4fa8", "#d9bb6a", "#2b2a35", "#6a4630")[i]
        s = base(PLAIN, HUMAN, hc, head, ("#1f4f8a", "#5b9ad9")); s.img.paste(own.crop((0, 16, 64, 64)), (0, 16)); note("hair " + n, s.img)
        cells.append((f"{i+1} {n}", turnaround(quads(s, extra(s) if extra else None, os.path.join(D, "hair_" + n.lower().replace(" ", "_").replace("-", "_"))), 9, size=(22, 30), center=(0, 24, 0), yaws=(0, 40, 180)).convert("RGB")))
    grid(cells, 2, os.path.join(D, "sheet_hair.png"))
    cells = []
    for i, (n, f, c) in enumerate(OUTFITS):
        if f is None: q = skin_quads(own, False)
        else:
            s = base(c, HUMAN, "#6a4630", "folgen", ("#1f4f8a", "#5b9ad9")); s.mats["w"] = ramp("#e2ddcf", .8); a = f(s); note("outfit " + n, s.img); s.save(os.path.join(D, "outfit_" + n.split()[0].lower() + ".png")); q = quads(s, a, os.path.join(D, "outfit_" + n.split()[0].lower() + "_parts"))
        cells.append((f"{i} {n}", turnaround(q, 9, size=(24, 38), center=(0, 17, 0), yaws=(0, 40, 180)).convert("RGB")))
    SETS = [("Ember", ("#8a2a24", "#e8dcc4", "#e0b84a", "#3a2a2a", "#2a1c1a")), ("Forest", ("#3f6a3a", "#dcd6b8", "#b98a4a", "#4a3c2a", "#3a2a1c")), ("Night", ("#23222e", "#5a566a", "#9aa0b4", "#1c1b24", "#141319"))]
    im = []
    for n, c in SETS:
        s = base(c, HUMAN, "#6a4630", "folgen", ("#1f4f8a", "#5b9ad9")); im.append(draw(quads(s, noble(s), os.path.join(T, "_t")), 25, 6, 9, size=(24, 38), center=(0, 17, 0)))
    row = Image.new("RGB", (im[0].width * 3, im[0].height)); [row.paste(x.convert("RGB"), (k * x.width, 0)) for k, x in enumerate(im)]
    cells.append(("Any outfit, any colours: Ember / Forest / Night", row)); grid(cells, 2, os.path.join(D, "sheet_outfits.png"))
    B = os.path.join(D, "..", "bodies"); wide = dict(size=(56, 42), center=(0, 19, 0)); narrow = dict(size=(28, 42), center=(0, 19, 0))
    old = skin_quads(Image.open(os.path.join(B, "wight.png")), False) + geo_quads(os.path.join(B, "pmx_wight.geo.json"), Image.open(os.path.join(B, "pmx_wight.png")))
    s, a = wight(); note("wight", s.img); s.save(os.path.join(D, "wight_undead.png")); new = quads(s, a, os.path.join(D, "wight_undead_parts"))
    dq = skin_quads(Image.open(os.path.join(B, "daemon.png")), False) + geo_quads(os.path.join(B, "pmx_daemon.geo.json"), Image.open(os.path.join(B, "pmx_daemon.png")))
    w0 = wings(0, os.path.join(D, "daemon_wings"))
    grid([("Wight BEFORE", turnaround(old, 9, yaws=(0, 40, 180), **narrow).convert("RGB")), ("Wight AFTER", turnaround(new, 9, yaws=(0, 40, 180), **narrow).convert("RGB")),
          ("Daemon with wings, front", draw(dq + w0, 0, 4, 9, size=(84, 42), center=(0, 19, 0)).convert("RGB")), ("Daemon with wings, back", draw(dq + w0, 180, 4, 9, size=(84, 42), center=(0, 19, 0)).convert("RGB"))], 2, os.path.join(D, "sheet_races.png"))
    fr = []
    for k in range(12):
        f = math.sin(k / 12 * 2 * math.pi); q = dq + wings(f, os.path.join(T, "_w"))
        a, b = draw(q, 20, 6, 7, **wide).convert("RGB"), draw(q, 180, 6, 7, **wide).convert("RGB"); o = Image.new("RGB", (a.width * 2, a.height)); o.paste(a, (0, 0)); o.paste(b, (a.width, 0)); fr.append(o.quantize(64))
    fr[0].save(os.path.join(D, "daemon_flap.gif"), save_all=True, append_images=fr[1:], duration=90, loop=0)
