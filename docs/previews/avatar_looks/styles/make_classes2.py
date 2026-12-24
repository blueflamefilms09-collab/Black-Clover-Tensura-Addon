"""Class outfits, group 2 of 3: archer, ranger, warrior, sorcerer, ninja, thief. Own designs; each has its own outline. For the owner's yes, not in the mod yet."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_classes import *
J = dict(mirror=False); H, B, RA, LA, RL, LL = "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"
ring = lambda ws, h, m, t, k=1: {f: hem(w, h, m, t, k) for f, w in zip(("front", "back", "left", "right"), ws)}

def archer(s):
    torso(s, [BODY("c")] * 8 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + [BODY("n")] * 3,
          ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mmm..mmm|mmmm|mmmmmmmm", "mmmm|mmma.mmm|mmmm|mmmmmmmm", "mmmm|mmm.ammm|mmmm|mmmmmmmm", "mmmm|mmma.mmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "bbbb|bbbaabbb|bbbb|bbbbbbbb", BODY("m"), "mmmm|mmm..mmm|mmmm|mmmmmmmm", "aaaa|aaa..aaa|aaaa|aaaaaaaa"], ["mmmmmmmm"] * 3 + ["mm....mm"])
    arms(s, [FULL("c")] * 9 + [FULL("b")] * 2 + [FULL("s")], [FULL("m")] * 3 + [FULL("a")] + [NL] * 3 + [FULL("b"), R4("bbbb", "baab", "bbbb", "bbbb"), FULL("b"), NL, NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("a"), R4("bbbb", "bbbb", "bbbb", "bbbb")] + [NL] * 5)
    a = Armour({**s.mats, "x": ramp("#e9e4d6"), "o": ramp("#7a5434", 1.2), "i": ramp("#9aa0b4", 1.2), "f": ramp("#c8443c", 1.1)}, 128)
    # a peaked hat with one long feather
    a.box(H, [-5, 30.6, -4.6], [10, 2, 10], ring((10, 10, 10, 10), 2, "m", "a") | {"top": solid(10, 10, "m")}, 0, [-6, 0, 0], [0, 31, 0], **J); a.box(H, [-3.6, 32.4, -2.6], [7, 2, 7], "m", 0, [-12, 0, 0], [0, 32, 0], **J); a.box(H, [-2.5, 30.2, -8], [5, 1, 4], "m", 0, [8, 0, 0], [0, 31, -4], **J)
    a.box(H, [4.5, 30.8, -3.5], [1, 2, 9], {"left": ["ffffffff.", "xxfffff.."], "right": [".ffffffff", "..fffffxx"], "top": ["f"] * 9, "front": ["f", "x"]}, 0, [24, 0, 0], [5, 31.5, -3], **J)
    # quiver across the back, five arrows
    a.box(B, [-1.8, 12, 2.8], [4, 11, 3], {f: ["a" * w] + ["o" * w] * 3 + ["a" * w] + ["o" * w] * 5 + ["a" * w] for f, w in (("front", 4), ("back", 4), ("left", 3), ("right", 3))} | {"bottom": solid(4, 3, "o")}, 0, [0, 0, 28], [0, 17, 4], **J)
    for k, (x, z, y) in enumerate(((-1.6, 3, 23), (-.4, 4.4, 23.6), (.6, 3.2, 22.6), (1.2, 4.6, 23.2))): a.box(B, [x, y - 1, z], [1, 4, 1], {f: ["x", "f" if k % 2 else "x", "f", "o"] for f in ("front", "back", "left", "right")} | {"top": ["x"]}, 0, [0, 0, 28], [0, 17, 4], **J)
    a.box(B, [-.5, 12.2, -2.9], [1, 13, 1], "b", 0, [0, 0, 40], [0, 18.4, -2.5], **J)
    # one leather shoulder on the bow arm, capelet on the other
    a.box(LA, [4, 21, -3], [5, 4, 6], {f: ["b" * w, "b" * w, "a" * w, "b" * w] for f, w in (("front", 5), ("back", 5), ("left", 6), ("right", 6))} | {"top": solid(5, 6, "b")}, 0, [0, 0, -8], [5, 22, 0], **J); a.box(LA, [4, 18.8, -2.8], [5, 2, 6], "b", 0, [0, 0, -4], [5, 22, 0], **J)
    a.box(RA, [-9.2, 16.4, -3], [5, 9, 6], {"right": rag(6, 9, "m", 3, 4), "front": rag(5, 9, "m", 3, 7), "back": rag(5, 9, "m", 3, 2), "top": solid(5, 6, "m")}, 0, [0, 0, 5], [-5, 22, 0], **J)
    skirt(a, "m", "a", 5, 12.2, 9)
    return a

def ranger(s):
    s.mats["l"] = ramp("#7a5a3a", 1.2)
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3,
          ["llll|ll....ll|llll|mmmmmmmm", "llll|lll..lll|llll|mmmmmmmm", "llll|llllllll|llll|mmmmmmmm", "llll|lallllal|llll|mmmmmmmm", "llll|llllllll|llll|mmmmmmmm", "llll|lallllal|llll|mmmmmmmm", "llll|llllllll|llll|mmmmmmmm", "bbbb|bbbaabbb|bbbb|bbbbbbbb", "bbbb|bbbaabbb|bbbb|bbbbbbbb", "llll|lll..lll|llll|mmmmmmmm", "llll|ll....ll|llll|mmmmmmmm", NB], ["llllllll"] * 3 + ["ll....ll"])
    arms(s, [FULL("c")] * 7 + [FULL("b")] * 4 + [FULL("s")], [NL] * 6 + [FULL("l"), R4("llll", "laal", "llll", "llll"), FULL("l"), R4("llll", "laal", "llll", "llll"), FULL("l"), NL])
    legs(s, [FULL("n")] * 5 + [FULL("b")] * 7, [NL] * 3 + [FULL("l"), FULL("a"), R4("bbbb", "bllb", "bbbb", "bbbb"), NL, FULL("l")] + [NL] * 4)
    a = Armour({**s.mats, "f": ramp("#8b7a64", 1.3), "i": ramp("#9aa0b4", 1.2), "g": ["#7a4a10", "#d98a2c", "#ffc65a", "#fff0b0", "#ffffff"]}, 128)
    # wide flat hat worn low, one side pinned up
    a.box(H, [-7, 30.2, -7], [13, 1, 14], "m", 0, [-4, 0, 0], [0, 30, 0], **J); a.box(H, [5.4, 30.2, -5], [1, 4, 10], {"left": hem(10, 4, "m", "m"), "right": hem(10, 4, "m", "m"), "front": ["m"] * 4, "back": ["m"] * 4, "top": ["m"] * 10}, 0, [-4, 0, -14], [6, 30, 0], **J)
    a.box(H, [-4.5, 31, -4.5], [9, 3, 9], ring((9, 9, 9, 9), 3, "m", "a") | {"top": solid(9, 9, "m")}, 0, [-4, 0, 0], [0, 30, 0], **J); a.box(H, [-3.5, 33.6, -3], [7, 1, 6], "m", 0, [-4, 0, 0], [0, 30, 0], **J)
    # collar, long cloak in two layers, bedroll
    for z, w in ((-3.4, 9), (2.4, 10)): a.box(B, [-w / 2, 21.8, z], [w, 4 if z > 0 else 2, 1], {f: rag(w, 4 if z > 0 else 2, "f", 1, 5) for f in ("front", "back")} | {"top": ["f" * w], "left": ["f"] * (4 if z > 0 else 2), "right": ["f"] * (4 if z > 0 else 2)}, 0, **J)
    a.box(RA, [-9.2, 17, -3.1], [5, 8, 6], {"right": rag(6, 8, "m", 2, 4), "front": rag(5, 8, "m", 2, 3), "back": rag(5, 8, "m", 2, 9), "top": solid(5, 6, "m")}, 0, [0, 0, 6], [-5, 22, 0])
    cl = rag(11, 20, "m", 4, 13); sheetbox(a, B, [-5.5, 2.6, 2.9], [11, 20, 1], cl, [9, 0, 0], [0, 22.5, 3], False)
    a.box(B, [-5, 12.6, 3.8], [10, 3, 3], {"back": ["llallllall"] * 3, "top": ["llallllall"] * 3, "bottom": ["llallllall"] * 3, "left": ["lfl", "fff", "lfl"], "right": ["lfl", "fff", "lfl"]}, 0, [9, 0, 0], [0, 22.5, 3], **J)
    # two short blades at the hips, a lantern
    for x, b in ((-5.8, RL), (4.8, LL)): a.box(b, [x, 4.6, -.5], [1, 6, 2], "l", 0, [-22, 0, 0], [x, 11, 0], **J); a.box(b, [x, 10.6, -.5], [1, 3, 1], "a", 0, [-22, 0, 0], [x, 11, 0], **J)
    a.box(LL, [2.6, 7.6, -4], [2, 3, 2], {f: ["aa", "gg", "aa"] for f in ("front", "back", "left", "right")} | {"top": ["aa"] * 2, "bottom": ["aa"] * 2}, 0, **J)
    return a

def warrior(s):
    s.mats["i"] = ramp("#8e96a8", 1.3)
    scale = lambda k: ["mmmm|mimimimi|mmmm|mimimimi", "iiii|iiiiiiii|iiii|iiiiiiii"][k % 2]
    torso(s, [BODY("c")] * 8 + [BODY("b")] + [BODY("n")] * 3, ["iiii|ii....ii|iiii|iiiiiiii"] + [scale(k) for k in range(6)] + ["bbbb|bbbaabbb|bbbb|bbbbbbbb", "bbbb|bbaaaabb|bbbb|bbbbbbbb", scale(1), scale(0), NB], ["iiiiiiii"] * 3 + ["ii....ii"])
    arms(s, [FULL("c")] * 5 + [FULL("s")] * 2 + [FULL("b")] * 5, [NL] * 6 + [FULL("a"), R4("iiii", "iiii", "iiii", "iiii"), R4("iiii", "iaai", "iiii", "iiii"), R4("iiii", "iiii", "iiii", "iiii"), FULL("a"), NL])
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 4 + [R4(".ii.", "iiii", ".ii.", "...."), R4("iiii", "iaai", "iiii", "...."), FULL("i"), R4("iiii", "immi", "iiii", "iiii"), R4("iiii", "immi", "iiii", "iiii"), FULL("a"), NL, NL])
    a = Armour({**s.mats, "f": ramp("#5a4636", 1.3), "t": ramp("#e2d8c0", 1.2), "o": ramp("#7a5434", 1.2)}, 128)
    # open helm: brow band, nose guard, crest ridge, two curved horns
    a.box(H, [-5, 29.4, -5], [10, 4, 10], {f: ["i" * 10, "i" * 10, "i" * 10, "a" * 10] for f in ("front", "back", "left", "right")} | {"top": solid(10, 10, "i")}, 0, **J); a.box(H, [-1, 26.6, -5.5], [2, 7, 1], "a", 0, **J); a.box(H, [-1, 33, -5], [2, 1, 10], "a", 0, **J)
    for x in (-5.4, 4.4): a.box(H, [x, 24, -3], [1, 6, 4], {f: ["iiii", "iiii", "iiii", "iiii", "aiia", ".aa."] for f in ("left", "right")} | {"front": ["i"] * 5 + ["."], "back": ["i"] * 5 + ["."]}, 0, **J)
    a.box(H, [-5, 24.6, 4.4], [10, 5, 1], {f: rag(10, 5, "f", 2, 3) for f in ("front", "back")}, 0, **J)
    for x in (1, -1):
        for o, z, r in (([4.6, 30.6], [3, 3, 3], 0), ([6.8, 31.2], [2, 4, 2], 32), ([9.2, 34.2], [1, 3, 1], -10)): X = o[0] if x > 0 else -o[0] - z[0]; a.box(H, [X, o[1], -z[2] / 2 - .5], z, "a" if z[0] == 3 else "t", 0, [0, 0, r * x], [X + z[0] / 2, o[1], 0], **J)
    # one huge layered shoulder, a smaller fur one
    for k, (o, z, r) in enumerate((([-10.6, 21, -3.8], [7, 4, 8], 10), ([-10.4, 18.6, -3.3], [6, 3, 7], 6), ([-9.8, 16.6, -3], [5, 3, 6], 3))): a.box(RA, o, z, {f: hem(w, z[1], "i", "a") for f, w in (("front", z[0]), ("back", z[0]), ("left", z[2]), ("right", z[2]))} | {"top": solid(z[0], z[2], "i")}, 0, [0, 0, r], [-5, 22, 0], **J)
    a.box(RA, [-9.4, 25, -.5], [2, 3, 2], "t", 0, [0, 0, 26], [-8, 25, 0], **J)
    a.box(LA, [3.8, 20.4, -3.5], [6, 5, 7], {"front": rag(6, 5, "f", 2, 1), "back": rag(6, 5, "f", 2, 2), "left": rag(7, 5, "f", 2, 3), "right": rag(7, 5, "f", 2, 4), "top": solid(6, 7, "f")}, 0, [0, 0, -8], [5, 22, 0], **J)
    # round shield on the back
    sh = ["...aaaaaa...", ".aammmmmmaa.", ".ammmoommmma"[:11] + "a", "ammmmoommmma", "ammmaaaammma", "aoooaiiaoooa", "aoooaiiaoooa", "ammmaaaammma", "ammmmoommmma", ".ammmoommma.", ".aammmmmmaa.", "...aaaaaa..."]; sh[2] = ".ammmoommma."
    a.box(B, [-6, 10.6, 3.2], [12, 12, 1], {"back": sh, "front": sh}, 0, [6, 0, 0], [0, 22, 3], **J); a.box(B, [-1.5, 15.1, 4.2], [3, 3, 1], "i", 0, [6, 0, 0], [0, 22, 3], **J)
    skirt(a, "f", "f", 6, 12.4, 10, n=2)
    a.box(RL, [-2.2, 5.6, -3.4], [2, 6, 1], {"front": ["mm"] * 4 + ["aa", "mm"], "back": ["mm"] * 6, "left": ["m"] * 6, "right": ["m"] * 6}, 0, [-9, 0, 0], [-1, 12, -2])
    return a

def sorcerer(s):
    G = ["#5a1060", "#a02ab0", "#e05af0", "#ffb0ff", "#ffffff"]
    s.mats["g"] = [hexrgb(c) for c in G]
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3,
          ["mmmm|m......m|mmmm|mmmmmmmm", "mmmm|mm....mm|mmmm|mmmaammm", "mmmm|mma..amm|mmmm|mmaggamm", "mmmm|mmma.amm|mmmm|mmaggamm", "mmmm|mmmmaamm|mmmm|mmmaammm", "mmmm|mmmmmaam|mmmm|mmmmmmmm", "mmmm|mmmmmmaa|mmmm|mmmmmmmm", BODY("a"), "mmmm|mmmggmmm|mmmm|mmmmmmmm", "mmmm|mmm....m|mmmm|mmmmmmmm", "mmmm|mm.....m|mmmm|mmmmmmmm", "mmmm|mm......|mmmm|mmmmmmmm"], ["mmmmmmmm"] * 3 + ["m......m"])
    s.strip("arm_r", [FULL("s")] * 2 + [R4("sgss", "ssgs", "sgss", "ssgs"), R4("ggss", "sggs", "ssgs", "sgss"), R4("sgss", "gssg", "sggs", "ggss"), R4("ssgs", "ssgs", "sssg", "sgss"), R4("sggs", "sggs", "ssgg", "sssg"), FULL("s")] + [FULL("k")] * 4, seed=5, folds=.1, mirror=False); s.cap("arm_r", "top", ["ssss"] * 4, mirror=False); s.cap("arm_r", "bottom", ["kkkk"] * 4, mirror=False)      # the bare, rune-marked arm
    s.strip("arm_l", [FULL("c")] * 11 + [FULL("s")], seed=6, folds=.14); s.cap("arm_l", "top", ["cccc"] * 4); s.cap("arm_l", "bottom", ["ssss"] * 4)
    s.strip("arm_l", [FULL("m")] * 9 + [FULL("a"), NL, NL], over=True, seed=7); s.cap("arm_l", "top", ["mmmm"] * 4, over=True); s.strip("arm_r", [NL] * 7 + [FULL("a"), NL, NL, FULL("a"), NL], over=True, seed=7, mirror=False)
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("a"), R4("bbbb", "baab", "bbbb", "bbbb"), NL, NL, FULL("a"), NL, NL])
    a = Armour(s.mats, 128)
    # tall standing collar behind the head
    col = ["a........a", "ma......am", "mma....amm", "mmmaaaammm", "mmmmmmmmmm", "mmmmmmmmmm"]
    a.box(B, [-5, 22.6, 3.6], [10, 6, 1], {"back": col, "front": [r.replace("m", "c") for r in col]}, 0, [-12, 0, 0], [0, 23, 3], **J)
    for x in (1, -1): sd = ["a.....", "maa...", "mmmaa.", "mmmmma"]; X = 4.6 if x > 0 else -5.6; a.box(B, [X, 22.6, -2], [1, 4, 6], {"left": [r[::-1] for r in sd], "right": sd} if x > 0 else {"left": [r[::-1] for r in sd], "right": sd}, 0, [0, 0, -14 * x], [X + .5, 23, 0], **J)
    # a thin circlet with a stone, crystals floating at the shoulders and over the head
    a.box(H, [-4.8, 29, -4.8], [10, 1, 10], {f: ["a" * 10] for f in ("front", "back", "left", "right")}, 0, **J); a.box(H, [-1, 28.6, -5.4], [2, 2, 1], "g", 0, **J); a.box(H, [-.5, 30.6, -5.2], [1, 2, 1], "a", 0, **J)
    for x, y, z, h in ((-9.5, 27, 1, 3), (8.5, 28, 1, 3), (-7.5, 32, 3.5, 2), (6.5, 33, 3.5, 2)): a.box(B, [x, y, z], [1, h, 1], "g", 0, [0, 45, 14 if x < 0 else -14], [x + .5, y + 1, z + .5], **J); a.box(B, [x, y + h - .3, z], [1, 1, 1], "a", -.2, [0, 45, 14 if x < 0 else -14], [x + .5, y + 1, z + .5], **J)
    # one wide sleeve, long coat tails open in front
    a.box(LA, [3.9, 12.6, -3.2], [6, 6, 6], ring((6, 6, 6, 6), 6, "m", "a"), 0, **J); a.box(LA, [3.8, 22.4, -3], [6, 3, 6], ring((6, 6, 6, 6), 3, "m", "a") | {"top": solid(6, 6, "m")}, 0, [0, 0, -10], [5, 22, 0], **J)
    a.box(RL, [-4.7, 1.6, 1.8], [5, 10, 1], {f: hem(5, 10, "m", "a") for f in ("front", "back")} | {"left": ["m"] * 10, "right": ["a"] * 10}, 0, [9, 0, 0], [-2, 12, 2]); a.box(RL, [-5.1, 1.6, -2.5], [1, 10, 5], {f: hem(5, 10, "m", "a") for f in ("left", "right")} | {"front": ["a"] * 10, "back": ["m"] * 10}, 0, [0, 0, 9], [-4, 12, 0])
    a.box(RL, [-2.2, 4.6, -3], [2, 7, 1], {"front": ["cc"] * 5 + ["cg", "aa"], "back": ["cc"] * 7, "left": ["c"] * 7, "right": ["a"] * 7}, 0, [-6, 0, 0], [-1, 12, -2], **J)
    return a

def ninja(s):
    s.mats["i"] = ramp("#9aa2b6", 1.3); s.mats["w"] = ramp("#c9c5bb", .9)
    torso(s, ["kkkk|kkksskkk|kkkk|kkkkkkkk"] + [BODY("k")] * 7 + [BODY("a")] + [BODY("n")] * 3,
          ["mmmm|mmm..mmm|mmmm|mmmmmmmm", "mmmm|mmmm.mmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", BODY("a"), "aaaa|aaaaaaaa|aaaa|aaaaaaaa", "mmmm|mmm..mmm|mmmm|mmmmmmmm", "mm.m|mm....mm|m.mm|mmm..mmm", NB], ["mmmmmmmm"] * 3 + ["mmm..mmm"])
    arms(s, [FULL("k")] * 6 + [FULL("w")] * 4 + [FULL("k")] * 2, [FULL("m")] * 3 + [NL] * 2 + [FULL("a"), NL, R4("iiii", "iiii", "....", "...."), R4("iiii", "iiii", "....", "...."), FULL("a"), NL, NL])
    legs(s, [FULL("n")] * 6 + [FULL("w")] * 4 + [FULL("b")] * 2, [R4("nnnn", "nnnn", "nnnn", "nnnn")] * 5 + [FULL("a"), NL, R4("....", ".ii.", "....", "...."), R4("....", ".ii.", "....", "...."), FULL("a"), NL, NL])
    a = Armour(s.mats, 128)
    # cloth cap and face mask, metal brow plate, knot tails
    a.box(H, [-4.8, 30.4, -4.8], [10, 3, 10], "m", -.1, **J); a.box(H, [-4.8, 23.2, -5], [10, 3, 1], {"front": ["m" * 10] * 3, "top": ["m" * 10]}, -.1, **J); a.box(H, [-4.8, 23.4, 4.2], [10, 8, 1], "m", -.1, **J)
    for x in (-5.4, 4.6): a.box(H, [x, 23.2, -4.8], [1, 8, 10], {f: (["m" * 10] * 3 + (["..." + "m" * 7] if f == "right" else ["m" * 7 + "..."]) * 1 + ["m" * 10] * 4) if f == "right" else (["m" * 10] * 3 + ["m" * 7 + "..."] + ["m" * 10] * 4) for f in ("left", "right")} | {"front": ["m"] * 3 + ["."] + ["m"] * 4}, -.1, **J)
    a.box(H, [-4.9, 30, -5.4], [10, 2, 1], {"front": ["aaaiiiiaaa", "aaaiaaiaaa"], "top": ["a" * 10], "bottom": ["a" * 10]}, 0, **J); a.box(H, [-5.6, 29.6, -4.6], [1, 2, 10], "a", 0, **J); a.box(H, [4.6, 29.6, -4.6], [1, 2, 10], "a", 0, **J); a.box(H, [-4.9, 29.6, 4.8], [10, 2, 1], "a", 0, **J)
    for x, r, h in ((-1.6, 10, 7), (.6, -12, 6)): a.box(H, [x, 30 - h, 5.6], [1 if x < 0 else 1, h, 1], "a", 0, [22, 0, r], [x + .5, 30, 6], **J)
    # long scarf: wrap round the neck and two ragged tails
    a.box(B, [-5, 22, -3.4], [10, 3, 7], "a", 0, **J)
    for x, h, r, z in ((-4, 15, 5, 3.4), (.4, 12, -7, 3.8)): sheetbox(a, B, [x, 22.6 - h, z], [3, h, 1], rag(3, h, "a", 3, int(h)), [20, 0, r], [x + 1.5, 22.6, z], False)
    # straight sword over the shoulder
    a.box(B, [-.7, 8.6, 2.6], [2, 13, 1], {f: ["i" * 2] + ["k" * 2] * 11 + ["i" * 2] for f in ("front", "back")} | {"left": ["k"] * 13, "right": ["k"] * 13}, 0, [0, 0, -40], [0, 16, 3], **J); a.box(B, [-1.2, 21.6, 2.4], [3, 1, 2], "i", 0, [0, 0, -40], [0, 16, 3], **J); a.box(B, [-.2, 22.6, 2.6], [1, 5, 1], {f: ["a", "k", "a", "k", "a"] for f in ("front", "back", "left", "right")}, 0, [0, 0, -40], [0, 16, 3], **J)
    a.box(RA, [-9, 22.4, -2.6], [5, 3, 5], ring((5, 5, 5, 5), 3, "m", "a") | {"top": solid(5, 5, "m")}, 0, [0, 0, 8], [-5, 22, 0]); a.box(RA, [-8.9, 13.6, -2.6], [1, 5, 5], {f: hem(5, 5, "i", "a") for f in ("left", "right")}, 0)
    a.box(RL, [-5, 7, -1.8], [1, 3, 3], "b", 0, **J)
    return a

def thief(s):
    s.mats["l"] = ramp("#7a5434", 1.25); s.mats["i"] = ramp("#a4a9b8", 1.25)
    torso(s, ["cccc|ccsssscc|cccc|cccccccc", "cccc|cccsscc c|cccc|cccccccc".replace(" ", "")] + [BODY("c")] * 6 + ["llll|llliilll|llll|llllllll"] + [BODY("n")] * 3,
          ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|ml....mm|mmmm|mmmmmmmm", "mmmm|mal..amm|mmmm|mmmmmmmm", "mmmm|mm.l..mm|mmmm|mmmmmmmm", "mmmm|mma.lamm|mmmm|mmmaammm", "aaaa|aaaaalaa|aaaa|aaaaaaaa", "....|......l.|....|........", "llll|llllllll|llll|llllllll", NB, NB], ["mmmmmmmm"] * 3 + ["mm....mm"])
    arms(s, [FULL("c")] * 8 + [FULL("k")] * 3 + [FULL("s")], [FULL("m")] * 5 + [FULL("a"), FULL("a")] + [NL, FULL("l"), NL, FULL("l"), NL])
    legs(s, [FULL("n")] * 5 + [FULL("b")] * 7, [NL, NL, FULL("l"), NL, R4("llll", "llll", "llll", "llll"), R4("llll", "laal", "llll", "llll"), NL, NL, R4("....", ".ii.", "....", "...."), NL, NL, NL])
    a = Armour({**s.mats, "x": ramp("#1c1a22"), "g": ["#8a5a12", "#d9a93c", "#ffe58a", "#fff6c8", "#ffffff"]}, 128)
    # knotted bandana, eye patch, one gold ring
    a.box(H, [-4.8, 29.4, -4.8], [10, 2, 10], {f: ["a" * 10, "maamaamaam"] for f in ("front", "back", "left", "right")} | {"top": solid(10, 10, "a")}, -.1, [4, 0, -4], [0, 30, 0], **J); a.box(H, [-4, 31.2, -3.6], [8, 1, 8], "a", 0, [4, 0, -4], [0, 30, 0], **J); a.box(H, [-2.8, 32, -2], [6, 1, 6], "a", 0, [10, 0, -4], [0, 30, 0], **J); a.box(H, [3.4, 28.4, 4.4], [2, 2, 2], "a", 0, **J)
    for r, h, z in ((-24, 6, 4.8), (-6, 5, 5.4)): a.box(H, [4, 28.6 - h, z], [2, h, 1], {f: rag(2, h, "a", 1, h) for f in ("front", "back")} | {"left": ["a"] * h, "right": ["a"] * h}, 0, [16, 0, -r], [5, 28.6, 5], **J)
    a.box(H, [-3.5, 26, -4.7], [3, 3, 1], {"front": ["xxx", "xxx", ".x."], "top": ["xxx"]}, 0, **J); a.box(H, [-4.6, 24.8, -.6], [1, 1, 1], "g", 0, **J)
    # turned-up coat collar, half cloak over the left shoulder with a clasp
    a.box(B, [-4.8, 22.4, 2], [10, 4, 1], {"back": ["m" * 10] * 4, "front": ["a" * 10] * 4, "top": ["m" * 10]}, 0, [-14, 0, 0], [0, 23, 2], **J)
    for x in (1, -1): X = 3.8 if x > 0 else -4.8; a.box(B, [X, 22.4, -2.8], [1, 3, 5], {"left": ["..mmm", ".mmmm", "mmmmm"][::1], "right": ["mmm..", "mmmm.", "mmmmm"], "front": [".", "m", "m"]}, 0, [0, 0, -12 * x], [X, 23, 0], **J)
    a.box(LA, [3.9, 13.6, -3.3], [6, 12, 7], {"left": hem(7, 12, "m", "a"), "front": hem(6, 12, "m", "a"), "back": hem(6, 12, "m", "a"), "top": solid(6, 7, "m")}, 0, [0, 0, 3], [5, 22, 0], **J); a.box(B, [2.6, 21.4, -3.4], [2, 2, 1], "g", 0, **J)
    sheetbox(a, B, [-1, 8.6, 2.9], [7, 14, 1], hem(7, 14, "m", "a"), [9, 0, 0], [2, 22.5, 3], False)
    # belts of pouches, bandolier of throwing knives, two hooked daggers, a coin purse
    for x, z in ((-4.8, -3), (-1.4, -3.2), (2.2, -3)): a.box(B, [x, 11.6, z], [2, 3, 1], {"front": ["ll", "ii" if z < -3.1 else "ll", "ll"], "top": ["ll"], "left": ["l"] * 3, "right": ["l"] * 3, "bottom": ["ll"]}, 0, **J)
    for x, y in ((-2.4, 20), (-.9, 18.2), (.6, 16.4)): a.box(B, [x, y - 1.6, -3.1], [1, 3, 1], {"front": ["l", "i", "i"], "top": ["l"], "left": ["l", "i", "i"], "right": ["l", "i", "i"]}, 0, [0, 0, 40], [x + .5, y, -3], **J)
    a.box(RL, [-5.6, 5, -1], [1, 5, 2], "l", 0, [-14, 0, 0], [-5, 10, 0]); a.box(RL, [-5.7, 10, -.6], [1, 3, 1], "i", 0, [-14, 0, 0], [-5, 10, 0]); a.box(RL, [-6, 9.6, -1.4], [2, 1, 3], "g", -.2, [-14, 0, 0], [-5, 10, 0])
    a.box(RL, [-3.4, 8.6, -3.4], [2, 2, 1], "l", 0, **J)
    skirt(a, "m", "a", 6, 12.2, 11, split=True)
    return a

GROUP2 = [("Archer", archer, ("#4f7a3a", "#e2dac2", "#d9a93c", "#6a5440", "#6b4428"), "hinata", "#d9bb6a", "#3f8a3a"), ("Ranger", ranger, ("#46543a", "#b9ab8a", "#c98a3a", "#4a4034", "#4a3424"), "folgen", "#6a4630", "#7a5a2a"),
          ("Warrior", warrior, ("#8a2f2a", "#5a4a40", "#d9a93c", "#4a3a34", "#4a3428"), "asta", "#a8402c", "#2c5fa8"), ("Sorcerer", sorcerer, ("#5a1f4a", "#2b2233", "#e0b84a", "#241c2c", "#2a1c2a"), "charlotte", "#d8d6de", "#a02ab0"),
          ("Ninja", ninja, ("#263352", "#2b2a35", "#b23a34", "#1f2740", "#1c1a22"), "folgen", "#2b2a35", "#3a4fa8"), ("Thief", thief, ("#5a2f4a", "#e2d8c0", "#d98a2c", "#3a343c", "#4a3020"), "shizu", "#a8602c", "#3f8a6a")]
if __name__ == "__main__": sheet(GROUP2, os.path.join(D, "sheet_classes2.png"))
