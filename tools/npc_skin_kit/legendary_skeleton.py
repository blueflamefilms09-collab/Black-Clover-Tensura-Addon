"""The Legendary Skeleton (floor 9 of the Floating Island): a skeleton knight in the owner's NPC skin standard (npc_skin_guide, knight recipe, own design): a 64x64 bone skin (one red eye, black
straps over the other, ribs, dark joints) plus 3D extras (kit=True): a dark horned hood-helmet with a gold rim, a black chest with gold lines and a violet-fire core, a big left shoulder and a smaller
right one, gauntlets, hip plates with a cloth front, a torn cloak, and a long dark greatsword held upright in the right hand (a Blender sword can replace it later). 1 texel = 1 unit.
Run: python3 legendary_skeleton.py OUTDIR   (writes legendary_skeleton.png, pmx_legendary_skeleton.geo.json/.png, preview_legendary_skeleton.png)"""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from skin_render import skin_quads, geo_quads, turnaround

def wide(r, n): return [q * n if len(q) == 1 else q for q in r]
def wrap(size, front, back=None, side=None, top=None, bottom=None):
    w, h, d = size; s = wide(side or [q[0] for q in front], d); o = {"front": wide(front, w), "back": wide(back or front, w), "right": s, "left": [q[::-1] for q in s]}
    if top: o["top"] = [top * w] * d
    if bottom: o["bottom"] = [bottom * w] * d
    return o

def skin(out):
    s = Skin({"b": ramp("#d9d3bd", .9), "k": ramp("#1a1722", 1.0), "r": ramp("#e02a2a", 1.1), "t": ramp("#5a5448", 1.0)})
    # head: bone, dark sockets, one red eye, black straps over the left eye, a nose hole and teeth
    H = ["bbbbbbbb|bbbbbbbb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bbbbbbbb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bbbbbbbb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bkkbbkkb|bbbbbbbb|bbbbbbbb",
         "bbbbbbbb|bkkbbkrb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bbbkkbbb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bbbbbbbb|bbbbbbbb|bbbbbbbb", "bbbbbbbb|bkbkbkbk|bbbbbbbb|bbbbbbbb"]
    s.strip("head", H, seed=3, hair="r"); s.cap("head", "top", ["b" * 8] * 8, seed=4); s.cap("head", "bottom", ["b" * 8] * 8)
    s.px("head", "front", 1, 2, "#1a1722"); s.px("head", "front", 2, 2, "#1a1722"); s.px("head", "front", 3, 1, "#1a1722")          # the straps over the left eye
    s.px("head", "front", 6, 4, "#ff4a3a"); s.px("head", "front", 6, 3, "#ff4a3a")                                                      # the single red eye (hot)
    s.strip("head", ["........|........|........|........"] * 8, over=True)
    rows = ["tttt|tttttttt|tttt|tttttttt", "tttt|tbtbtbtb|tttt|tttttttt"] * 6
    rib = lambda y: "bbbb|" + ("bkbkbkbk" if y % 2 == 0 else "bbbbbbbb") + "|bbbb|bbbbbbbb"
    s.strip("body", [rib(y) for y in range(12)], seed=5); s.cap("body", "top", ["bbbbbbbb"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] * 4 + ["kkkk|kkkk|kkkk|kkkk"] + ["bbbb|bbbb|bbbb|bbbb"] * 5 + ["kkkk|kkkk|kkkk|kkkk"] + ["bbbb|bbbb|bbbb|bbbb"], seed=6, folds=.12)
    s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["bbbb"] * 4)
    s.strip("leg_r", ["bbbb|bbbb|bbbb|bbbb"] * 5 + ["kkkk|kkkk|kkkk|kkkk"] + ["bbbb|bbbb|bbbb|bbbb"] * 5 + ["kkkk|kkkk|kkkk|kkkk"], seed=7)
    s.cap("leg_r", "top", ["bbbb"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.save(os.path.join(out, "legendary_skeleton.png")); return s

def armour():
    a = Armour({"p": ramp("#23212e", 1.15), "q": ramp("#111019", 1.05), "g": ramp("#d0a640", 1.0), "v": ramp("#a24bff", 1.2), "r": ramp("#c42a2a", 1.0), "c": ramp("#3a3548", 1.0),
                "w": ramp("#2a2634", 1.1), "s": ramp("#6a6478", 1.0)}, 128)
    # horned hood-helmet: a shell round the skull with the face open, a gold rim, two curved horns, a torn tail behind
    a.box("armorHead", [-4, 24, -4], [8, 8, 8], {"front": ["pppppppp", "gggggggg", "p......p", "p......p", "p......p", "p......p", "p......p", "pp....pp"], "back": wide("pppppqqq", 8),
         "right": ["pppppppp"] + ["pppppppp"] * 5 + ["qqppppps"[:7] + "p", "qqqqppps"[:7] + "p"], "left": ["pppppppp"] * 7 + ["pppqqqqq"], "top": ["pppppppp"] * 8}, .7, seed=3)
    for sx in (-1, 1):
        x = 4.4 if sx > 0 else -6.4
        a.box("armorHead", [x, 31, -1], [2, 3, 2], wrap((2, 3, 2), ["p", "p", "g"], top="p"), .1, [0, 0, 28 * sx], [4 * sx, 31, 0], seed=4, mirror=False)
        a.box("armorHead", [x + sx * 1.2, 33.4, -0.8], [2, 4, 2], wrap((2, 4, 2), ["p", "p", "p", "g"], top="g"), .05, [0, 0, 50 * sx], [4 * sx + sx * 2, 33, 0], seed=5, mirror=False)
    a.box("armorHead", [-3, 26, 4.2], [6, 7, 2], wrap((6, 7, 2), ["p", "p", "p", "q", "q", "q", "q"], top="p", bottom="q"), .1, [-12, 0, 0], [0, 33, 4], seed=6, mirror=False)
    # chest: two plates turned to a ridge, gold lines, a violet-fire core, dark gaps
    a.box("armorBody", [-4, 12, -2], [8, 12, 4], wrap((8, 12, 4), ["q"] * 12), .35, seed=7)
    a.box("armorBody", [-4, 15, -2], [4, 9, 4], wrap((4, 9, 4), ["gppp", "pppp", "pppp", "pppp", "pppp", "pppp", "pppp", "qppp", "gggg"], back=["p"] * 9, side=["p"] * 8 + ["g"], top="g"), .75, [0, 8, 0], [0, 20, 0], seed=8, mirror=False)
    a.box("armorBody", [0, 15, -2], [4, 9, 4], wrap((4, 9, 4), ["pppg", "pppp", "pppp", "pppp", "pppp", "pppp", "pppp", "pppq", "gggg"], back=["p"] * 9, side=["p"] * 8 + ["g"], top="g"), .75, [0, -8, 0], [0, 20, 0], seed=9, mirror=False)
    a.box("armorBody", [-1.5, 18, -3.2], [3, 4, 1], {"front": ["gvg", "vvv", "vvv", "gvg"], "right": ["g"] * 4, "left": ["g"] * 4, "top": ["ggg"], "bottom": ["ggg"], "back": ["ggg"] * 4}, .1, seed=10, mirror=False, lift=2)
    a.box("armorBody", [-4, 12, -2], [8, 2, 4], wrap((8, 2, 4), ["gggggggg", "pppppppp"]), .55, seed=11)
    a.box("armorBody", [-5.5, 6, 2.4], [11, 18, 1], wrap((11, 18, 1), ["c"] * 18, back=["pppppppppp" + "p"] * 15 + ["cccccccccc" + "c", "cqcqcqcqcqc", "q" * 11], side=["c"] * 18), 0, [-6, 0, 0], [0, 24, 3], seed=12, mirror=False)      # torn cloak
    # shoulders: the left one big, the right smaller (one side different); gauntlets; a sleeve of dark plates
    a.box("armorLeftArm", [4.4, 22.4, -3.4], [6, 4, 7], wrap((6, 4, 7), ["p", "p", "p", "g"], top="p"), .2, [0, 0, -8], [5, 24, 0], seed=13, mirror=False)
    a.box("armorLeftArm", [5, 26, -2.4], [4, 2, 5], wrap((4, 2, 5), ["g", "p"], top="g"), .1, [0, 0, -8], [5, 24, 0], seed=14, mirror=False)
    a.box("armorRightArm", [-9.6, 22.4, -2.6], [5, 3, 5], wrap((5, 3, 5), ["p", "p", "g"], top="p"), .2, [0, 0, 8], [-5, 24, 0], seed=15, mirror=False)
    a.box("armorRightArm", [-8, 12, -2], [4, 5, 4], wrap((4, 5, 4), ["gggg", "pppp", "pqqp", "pppp", "gggg"]), .4, seed=16)
    a.box("armorLeftArm", [4, 12, -2], [4, 5, 4], wrap((4, 5, 4), ["gggg", "pppp", "pqqp", "pppp", "gggg"]), .4, seed=17, mirror=False)
    # hips, cloth front, greaves, boots
    a.box("armorRightLeg", [-5.4, 8, -3], [2, 5, 6], wrap((2, 5, 6), ["p", "p", "q", "p", "g"], side=["pppppp"] * 4 + ["gggggg"]), .1, [0, 0, 14], [-4, 13, 0], seed=18)
    a.box("skirtRight", [-4, 3, -3.6], [4, 9, 1], wrap((4, 9, 1), ["cccc"] * 7 + ["gggg", "qqqq"], back=["c"] * 9, side=["c"] * 9), .05, [-6, 0, 3], [-2, 13, -3], 19)
    a.box("armorRightLeg", [-4, 2, -2], [4, 10, 4], wrap((4, 10, 4), ["q"] * 10), .35, seed=20)
    a.box("armorRightBoot", [-4, 0, -2], [4, 6, 4], wrap((4, 6, 4), ["pppp", "pppp", "pqqp", "pppp", "gggg", "qqqq"]), .6, seed=21)
    # the greatsword, held upright in the right hand beside the arm: a long dark blade with a violet edge, a gold guard and a bound grip (a Blender sword can replace it later)
    a.box("armorRightArm", [-8, 6, -3.4], [3, 8, 3], wrap((3, 8, 3), ["q", "g", "q", "g", "q", "g", "q", "q"]), 0, seed=22, mirror=False)
    a.box("armorRightArm", [-10, 14, -4.4], [7, 2, 5], wrap((7, 2, 5), ["gggggggg"[:7], "pppppppp"[:7]], top="g"), 0, seed=23, mirror=False)
    a.box("armorRightArm", [-8, 16, -3.4], [3, 30, 3], wrap((3, 30, 3), ["sws"] * 24 + ["sws", "sws", "psp", "ppp", "ppp", "ppp"], side=["w"] * 30), 0, seed=24, mirror=False)
    a.box("armorRightArm", [-8.3, 16, -3.7], [1, 30, 3], wrap((1, 30, 3), ["v"] * 30), 0, seed=25, mirror=False, lift=1)
    return a

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "."; os.makedirs(out, exist_ok=True)
    s = skin(out); a = armour(); a.save(os.path.join(out, "pmx_legendary_skeleton"), kit=True)
    q = skin_quads(s.img, False) + geo_quads(os.path.join(out, "pmx_legendary_skeleton.geo.json"), a.img)
    turnaround(q, 12, size=(36, 64), center=(-2, 26, 0)).save(os.path.join(out, "preview_legendary_skeleton.png"))
    print("ok", out)
