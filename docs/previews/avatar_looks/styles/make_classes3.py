"""Class outfits, group 3: cleric, monk, bard, necromancer. Own designs; each has its own outline. For the owner's yes, not in the mod yet."""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_sorcerers import *
GOLD = ["#8a5a12", "#d9a93c", "#ffe58a", "#fff6c8", "#ffffff"]
def plate(a, bone, x, y, z, rows, rot=(0, 0, 0), piv=None):
    """a flat cut-out one thick, the same drawing on both sides"""
    w, h = len(rows[0]), len(rows); a.box(bone, [x, y, z], [w, h, 1], {"front": rows, "back": [r[::-1] for r in rows]}, 0, list(rot), piv or [x + w / 2, y, z], **J)

def cleric(s):
    """ivory vestment, one long stole down the front, a soft cap and a thin sun ring behind the head"""
    torso(s, [BODY("c")] * 9 + [BODY("c")] * 3, ["mmmm|mm.cc.mm|mmmm|mmmmmmmm"] + ["mmmm|mmmmmmmm|mmmm|mmmmmmmm"] * 6 + [BODY("a"), "bbbb|bbbbbbbb|bbbb|bbbbbbbb"] + [BODY("m")] * 3, ["mmmmmmmm"] * 3 + ["mm....mm"])
    for p in ("arm_r", "arm_l"): arm(s, p, [FULL("c")] * 11 + [SK()], [FULL("m")] * 7 + [NL] * 3 + [FULL("a"), NL])
    legs(s, [FULL("c")] * 9 + [FULL("b")] * 3, [NL] * 12); a = Armour({**s.mats, "t": ramp("#2f6f9a", 1.1), "g": GOLD}, 128)
    a.box(H, [-4, 30, -4], [8, 2, 8], {f: ["m" * 8, "a" * 8] for f in ("back", "left", "right")} | {"front": ["mmmggmmm", "aaaggaaa"], "top": solid(8, 8, "m")}, .8, **J); a.box(H, [-3, 32.8, -3], [6, 1, 6], "m", .2, **J)
    n = 15; c = 7; sun = ["".join("g" if 4.6 <= math.hypot(x - c, y - c) <= 5.9 or (6 <= math.hypot(x - c, y - c) <= 7.1 and (x == c or y == c or abs(x - c) == abs(y - c))) else "." for x in range(n)) for y in range(n)]
    plate(a, H, -7.5, 23.6, 5.4, sun)
    for z, f in ((-3.2, "front"), (2.2, "back")): a.box(B, [-5, 19.6, z], [10, 5, 1], {q: hem(10, 5, "m", "a") for q in ("front", "back")} | {"left": ["m"] * 4 + ["a"], "right": ["m"] * 4 + ["a"], "top": ["m" * 10]}, 0, **J)      # short shoulder cape, part of the body
    for x in (-5, 4): a.box(B, [x, 19.6, -2.2], [1, 5, 5], {q: hem(5, 5, "m", "a") for q in ("left", "right")} | {"top": ["m"] * 5}, 0, **J)
    a.box(B, [-2.5, 21.6, -3.8], [5, 3, 1], {"front": ["ttttt", "tt.tt", "tg.gt"], "top": ["ttttt"], "left": ["t"] * 3, "right": ["t"] * 3}, 0, **J)
    for sx in (1, -1):                                                                  # the stole: over the chest, then one half per leg
        x = .6 if sx > 0 else -2.6; a.box(B, [x, 12, -3.9], [2, 10, 1], {"front": ["tt"] * 3 + ["gt" if sx > 0 else "tg", "gg", "gt" if sx > 0 else "tg"] + ["tt"] * 4, "back": ["tt"] * 10, "left": ["t"] * 10, "right": ["t"] * 10}, 0, **J)
        a.box(LL if sx > 0 else RL, [x, 2.6, -3.9], [2, 10, 1], {"front": ["tt"] * 4 + ["gg", "tt", "gg", "tt", "gg", "gg"], "back": ["tt"] * 10, "left": ["t"] * 10, "right": ["t"] * 10}, 0, [-7, 0, 0], [x + 1, 12.2, -3], **J)
    a.box(RA, [-8.8, 12.8, -2.8], [5, 4, 6], {f: hem(w, 4, "m", "a") for f, w in (("front", 5), ("back", 5), ("left", 6), ("right", 6))}, .1)
    a.box(LL, [5.4, 8.8, -.5], [1, 3, 1], "g", -.3, **J); a.box(LL, [4.8, 6, -1.2], [2, 3, 2], {f: ["aa", "gg", "aa"] for f in ("front", "back", "left", "right")} | {"top": ["aa"] * 2, "bottom": ["aa"] * 2}, 0, **J)      # censer
    skirt(a, "m", "a", 11, 12.2, 7); return a

def monk(s):
    """one shoulder bare, heavy wooden beads, a rope belt, wrapped shins, a wide straw hat"""
    s.mats["w"] = ramp("#e2d6bc", 1.0)
    torso(s, ["ssss|ssssssss|cccc|cccccccc", "ssss|ssssssss|cccc|cccccccc"] + [BODY("c")] * 7 + [BODY("n")] * 3, ["....|.....mmm|mmmm|mmmmm...", "....|....mmmm|mmmm|mmmmmm..", "...m|...mmmmm|mmmm|mmmmmmm.", "..mm|..ammmmm|mmmm|mmmmmmmm", ".mmm|.ammmmmm|mmmm|mmmmmmmm", "mmmm|ammmmmmm|mmmm|mmmmmmmm", BODY("m"), BODY("m"), BODY("m"), BODY("m"), BODY("m"), BODY("a")], [".....mmm"] * 4)
    arm(s, "arm_r", [SK()] * 6 + [FULL("w"), R4("wwsw", "wsww", "wwww", "wwws")] * 2 + [FULL("w"), SK()], [NL] * 5 + [FULL("a")] + [NL] * 6)
    arm(s, "arm_l", [FULL("c")] * 6 + [FULL("w"), R4("wwsw", "wsww", "wwww", "wwws")] * 2 + [FULL("w"), SK()], [FULL("m")] * 6 + [FULL("a")] + [NL] * 5)
    legs(s, [FULL("n")] * 6 + [FULL("w"), R4("wwnw", "nwww", "wwww", "wwwn")] * 2 + [SK(), FULL("b")], [FULL("n")] * 5 + [FULL("a")] + [NL] * 4 + [R4("....", "b..b", "b..b", "...."), NL]); a = Armour({**s.mats, "y": ramp("#d8b566", 1.15), "o": ramp("#7a4a2a", 1.3), "r": ramp("#cdb88a", 1.2), "d": ramp("#3a2018", 1.2), "q": ramp("#94603a", 1.2)}, 128)
    for w, y, h in ((15, 30.2, 1), (12, 30.7, 2), (9, 31.7, 2), (6, 32.7, 2), (3, 33.7, 2)):                       # straw hat, five rings
        col = "".join("y" if i % 4 else "r" for i in range(w)); a.box(H, [-w / 2, y, -w / 2], [w, h, w], {f: [("o" * w) if w == 15 else col] * h for f in ("front", "back", "left", "right")} | {"top": [col] * w, "bottom": ["r" * w] * w}, 0, **J)
    a.box(H, [-4, 30, -4], [8, 1, 8], {f: ["a" * 8] for f in ("front", "back", "left", "right")}, .7, **J)
    beads = [(-4.6, 23, -2), (-4.2, 21.6, -3.2), (-3.2, 20, -3.6), (-1.8, 18.8, -3.8), (1.8 - 1.6, 18.8, -3.8), (1.6, 20, -3.6), (2.6, 21.6, -3.2), (3, 23, -2), (-3.4, 23.2, 1.8), (-1, 22.8, 2.4), (1.6, 23.2, 1.8)]
    for k, (x, y, z) in enumerate(beads): a.box(B, [x, y, z], [2, 2, 2], "dq"[k % 2], -.05, **J)
    a.box(B, [-.9, 17, -3.8], [2, 2, 2], "a", .1, **J); a.box(B, [-.4, 14.4, -3.4], [1, 3, 1], "a", 0, **J)
    for k, y in enumerate((11.4, 12.6)): a.box(B, [-4, y, -2], [8, 1, 4], {f: ["".join("ro"[(i + k) % 3 == 0] for i in range(w))] for f, w in (("front", 8), ("back", 8), ("left", 4), ("right", 4))}, .55, **J)      # rope
    a.box(B, [1.6, 11.2, -3.4], [2, 2, 1], "r", 0, **J)
    for x, h, r in ((1.4, 6, 4), (2.8, 5, -5)): a.box(LL, [x, 11.4 - h, -3.3], [1, h, 1], {f: ["r"] * (h - 1) + ["o"] for f in ("front", "back", "left", "right")}, 0, [-6, 0, r], [x + .5, 11.4, -3], **J)
    a.box(LL, [5, 6.6, -1.4], [2, 4, 3], {"left": [".o.", "ooo", "oao", "ooo"], "front": ["o.", "oo", "oo", "oo"], "back": ["o.", "oo", "oo", "oo"], "top": ["oo"] * 3, "bottom": ["oo"] * 3}, 0, [0, 0, 6], [5, 11, 0], **J)      # gourd
    skirt(a, "m", "a", 5, 11.6, 8); return a

def bard(s):
    """striped doublet, white ruff, a slanted cap with a long plume, half cape, a lute on the back"""
    s.mats["g"] = [hexrgb(c) for c in GOLD]
    torso(s, [BODY("c")] * 8 + [BODY("b")] + [BODY("n")] * 3, ["mamm|mammmmam|mmam|mammmmam", "mamm|mammmmam|mmam|mammmmam", "mamm|mamggmam|mmam|mammmmam", "mamm|mammmmam|mmam|mammmmam", "mamm|mamggmam|mmam|mammmmam", "mamm|mammmmam|mmam|mammmmam", "mamm|mamggmam|mmam|mammmmam", BODY("m"), "bbbb|bbbggbbb|bbbb|bbbbbbbb", "mamm|mammmmam|mmam|mammmmam", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", NB], ["mmmmmmmm"] * 4)
    for p in ("arm_r", "arm_l"): arm(s, p, [FULL("c")] * 11 + [SK()], [R4("mamm", "mamm", "mamm", "mamm")] * 4 + [FULL("a"), NL, NL, NL, NL, FULL("m"), FULL("a"), NL])
    legs(s, [R4("nnnn", "nnnn", "nnnn", "nnnn")] * 7 + [FULL("b")] * 5, [R4("mamm", "mamm", "mamm", "mamm")] * 3 + [FULL("a")] + [NL] * 2 + [FULL("b"), R4("bbbb", "bggb", "bbbb", "bbbb")] + [NL] * 4); a = Armour({**s.mats, "l": ramp("#b06a34", 1.2), "o": ramp("#4a2c1c", 1.2), "x": ramp("#f2eee2", .8)}, 128)
    T = [0, 0, -7]; Q = [0, 31, 0]                                                       # cap: a band level with the brow, the soft crown leans to one side
    a.box(H, [-4, 30, -4], [8, 1, 8], {f: ["a" * 8] for f in ("front", "back", "left", "right")}, .8, **J)
    a.box(H, [-5.4, 31.4, -5.4], [12, 2, 11], {f: ["m" * w, "m" * w] for f, w in (("front", 12), ("back", 12), ("left", 11), ("right", 11))} | {"top": solid(12, 11, "m"), "bottom": solid(12, 11, "m")}, 0, T, Q, **J); a.box(H, [-3.4, 33.2, -4], [8, 1, 8], "m", 0, T, Q, **J)
    a.box(H, [-5.2, 31, -3.4], [1, 2, 2], "g", 0, **J)
    a.box(H, [-5.4, 32, -3], [1, 3, 10], {f: r if f == "right" else [q[::-1] for q in r] for f, r in (("right", ["....xxxx..", "xxxxxxxxxx", ".xxxxxxx.x"]), ("left", ["....xxxx..", "xxxxxxxxxx", ".xxxxxxx.x"]))} | {"top": ["x"] * 10}, 0, [24, -38, 0], [-5, 32, -3], **J)
    for y, i in ((23, .0), (24, -.5)): a.box(B, [-5, y, -3.4], [10, 1, 7], {f: ["".join("xc"[k % 2] for k in range(w))] for f, w in (("front", 10), ("back", 10), ("left", 7), ("right", 7))} | {"top": ["".join("xc"[(k + j) % 2] for k in range(10)) for j in range(7)], "bottom": solid(10, 7, "c")}, i, **J)      # ruff
    a.box(RA, [-8, 20, -2], [4, 4, 4], {f: ["mamm", "mamm", "mamm", "aaaa"] for f in ("front", "back", "left", "right")} | {"top": solid(4, 4, "m")}, .55)
    sheetbox(a, B, [-.6, 9.6, 2.6], [6, 13, 1], hem(6, 13, "m", "a"), [9, 0, 0], [2, 22.5, 3], False)
    R = [0, 0, 36]; V = [0, 17, 5]                                                        # lute, neck over the right shoulder
    a.box(B, [-3, 11, 4.2], [6, 7, 2], {"back": [".llll.", "llllll", "lloo" + "ll", "lloo" + "ll", "llllll", "lgxxgl", ".llll."], "front": [".oooo."] + ["oooooo"] * 5 + [".oooo."], "left": ["oo"] * 7, "right": ["oo"] * 7, "top": ["oooooo"] * 2, "bottom": ["oooooo"] * 2}, 0, R, V, **J)
    a.box(B, [-1, 18, 4.6], [2, 7, 1], {"back": ["ox", "gx"] * 3 + ["ox"], "front": ["oo"] * 7, "left": ["o"] * 7, "right": ["o"] * 7}, 0, R, V, **J); a.box(B, [-1.5, 25, 4.8], [3, 2, 1], {f: ["gog", "ooo"] for f in ("front", "back")} | {"left": ["g", "o"], "right": ["g", "o"], "top": ["ooo"]}, 0, [0, 0, 36], V, **J)
    a.box(B, [-.5, 11.6, -2.9], [1, 13, 1], "b", 0, [0, 0, 40], [0, 18.4, -2.5], **J)
    skirt(a, "m", "a", 4, 12.2, 10); return a

def necromancer(s):
    """deep ragged hood with a bone crown, skeleton hands that hold the shoulders from behind, a spine down the back, a soul lantern"""
    s.mats["g"] = glow("#3a1f7a", "#6a3ad0", "#9a6aff", "#c8a8ff", "#f0e4ff"); s.mats["w"] = ramp("#d8d0b8", 1.2); s.mats["x"] = ramp("#8a8068", 1.1)
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mmw..wmm|mmmm|mmmmmmmm", "mmmm|mmmwwmmm|mmmm|mmmmmmmm", "mmmm|mmmggmmm|mmmm|mmmmmmmm", "mmmm|mmmwwmmm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", BODY("a"), "bbbb|bbbwwbbb|bbbb|bbbbbbbb", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mm....mm|mmmm|mmmmmmmm"], ["mmmmmmmm"] * 3 + ["mm....mm"])
    for p in ("arm_r", "arm_l"): arm(s, p, [FULL("c")] * 8 + [FULL("k"), R4("kkkk", "kwkw", "kwkw", "kkkk"), R4("kkkk", "wkwk", "wkwk", "kkkk"), FULL("k")], [FULL("m")] * 8 + [NL] * 4)
    legs(s, [FULL("n")] * 7 + [FULL("b")] * 5, [NL] * 12); a = Armour(s.mats, 128)
    face = ["mmmmmmmm", "mmmmmmmm", "mm....mm", "m......m", "m......m", "m......m", "m......m", "mm....mm"]; W = solid(8, 8, "m")
    a.box(H, [-4, 24, -4], [8, 8, 8], {"front": face, "back": W, "left": W, "right": W, "top": W}, .8, **J)
    a.box(H, [-3, 31.6, 1], [6, 3, 5], "m", 0, [-24, 0, 0], [0, 32, 2], **J)                                                # the hood falls back in a point
    a.box(H, [-4, 30.6, -4], [8, 1, 8], {f: ["wwwwwwww"] for f in ("back", "left", "right")} | {"front": ["wwwggwww"]}, 1.0, **J)
    for x, z, h, rx, rz in ((-4.4, -5, 3, 8, 8), (-2, -5.2, 4, 8, 3), (1, -5.2, 4, 8, -3), (3.4, -5, 3, 8, -8), (-5.2, -1, 3, 0, 14), (4.2, -1, 3, 0, -14)): a.box(H, [x, 32, z], [1, h, 1], "w", 0, [rx, 0, rz], [x + .5, 32, z + .5], **J)
    a.box(B, [-5, 22, -3], [10, 3, 6], {"front": ["mm......mm", "mmm....mmm", "mmmmmmmmmm"], "back": solid(10, 3, "m"), "left": solid(6, 3, "m"), "right": solid(6, 3, "m"), "top": ["m" * 10] * 6}, 0, **J)
    for k in range(5): a.box(B, [-1, 21.4 - k * 2.4, 2.8], [2, 2, 1], {"back": ["ww", ".w"[::1 if k % 2 else -1]], "top": ["ww"], "left": ["w", "w"], "right": ["w", "w"]}, 0, **J); a.box(B, [-2.2, 21.8 - k * 2.4, 2.7], [4, 1, 1], "w", -.15, **J) if k < 4 else None
    for A, X in ((RA, -7.6), (LA, 4.4)):                                                   # bone hands: the palm on top, four fingers down the front, the thumb outside
        a.box(A, [X, 24.2, -2.4], [3, 1, 5], "w", 0, **J)
        for j, h in enumerate((3, 4, 3)): a.box(A, [X - .3 + j * 1.35, 24.6 - h, -3.2], [1, h, 1], {f: ["w"] * (h - 1) + ["x"] for f in ("front", "back", "left", "right")} | {"top": ["w"]}, 0, **J)
    for A, x in ((RA, -8.6), (LA, 3.6)): a.box(A, [x, 12.4, -2.6], [5, 6, 5], {f: rag(5, 6, "m", 3, i + 2) for i, f in enumerate(("front", "back", "left", "right"))}, .1, **J)
    a.box(RL, [-6, 9, -1.4], [1, 3, 1], "a", -.25, **J); a.box(RL, [-6.8, 5, -2.2], [3, 4, 3], {f: ["aaa", "aga", "aga", "aaa"] for f in ("front", "back", "left", "right")} | {"top": ["aaa"] * 3, "bottom": ["aaa"] * 3}, 0, **J)      # soul lantern
    a.box(LL, [4.9, 6.4, -2], [2, 5, 4], {"left": ["cccc", "cwwc", "cggc", "cwwc", "cccc"], "right": ["cccc"] * 5, "front": ["cw"] * 5, "back": ["cc"] * 5, "top": ["cw"] * 4, "bottom": ["cw"] * 4}, 0, [0, 0, 7], [4, 12, 0], **J)
    skirt(a, "m", "a", 11, 12.2, 8); return a

GROUP3 = [("Cleric", cleric, ("#ece6d6", "#cfc8b8", "#d9a93c", "#8a8474", "#6a5038"), "charlotte", "#d9bb6a", "#2f6f9a"), ("Monk", monk, ("#c8641f", "#e2b25a", "#7a2a1c", "#6a4a34", "#5a3d28"), "hinata", "#2b2a35", "#6a4630"),
          ("Bard", bard, ("#1f6a6a", "#ece4d2", "#d98a2c", "#5a2a4a", "#4a3020"), "shizu", "#a8602c", "#3f8a6a"), ("Necromancer", necromancer, ("#443f5a", "#5a5270", "#8a7fb0", "#2c2938", "#24202c"), "folgen", "#d8d6de", "#6a3ad0")]
if __name__ == "__main__": sheet(GROUP3, os.path.join(D, "sheet_classes3.png"))
