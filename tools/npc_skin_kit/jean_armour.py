"""Jean du Vix's armour and staff, built with the owner's armour guide (npc_skin_guide 02_ARMOUR + 11_ARMOUR_AND_SETS, mage recipe, own design): a hood with a pointed tip and a gold rim,
an open robe with a long gold-edged front panel, a collar with a skull pendant, two skull pauldrons (the left one big, the right one small), wide sleeves with gold-hemmed bells, a four-panel
skirt that follows the legs, a back cape, and a staff held in front of the right fist: a dark pole with a claw cage round a glowing purple crystal. 1 texel = 1 model unit, the same pixel size as the skin.
Writes the NPC extras (kit=True: bones x_head, x_body, x_arm_*, x_leg_*) for playermodel/looks_nameless.json. Run: python3 jean_armour.py OUTDIR  (needs the base skin from jean_du_vix.py --base)"""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from skin_render import skin_quads, geo_quads, turnaround
from PIL import Image

def wide(r, n): return [q * n if len(q) == 1 else q for q in r]
def wrap(size, front, back=None, side=None, top=None, bottom=None):
    w, h, d = size; s = wide(side or [q[0] for q in front], d); o = {"front": wide(front, w), "back": wide(back or front, w), "right": s, "left": [q[::-1] for q in s]}
    if top: o["top"] = [top * w] * d
    if bottom: o["bottom"] = [bottom * w] * d
    return o

def armour():
    a = Armour({"p": ramp("#2b3262", 1.15), "q": ramp("#181a30", 1.1), "t": ramp("#454f8c", 1.05), "g": ramp("#e0b04a", 1.0), "b": ramp("#e8e2cc", .9), "k": ramp("#10121f", 1.0),
                "v": ramp("#b060ff", 1.2), "w": ramp("#5a4a70", 1.1)}, 128)
    # hood: a shell round the head, the face cut out, a gold rim, a pointed tip that falls back; crescents on both sides
    a.box("armorHead", [-4, 24, -4], [8, 8, 8], {"front": ["pppppppp", "gggggggg", "g......g", "g......g", "g......g", "g......g", "g......g", "pg....gp"],
         "back": wide("pppppqqq", 8), "right": ["pppppppp"] + ["pppppppg"] * 2 + ["pppgggpg", "ppgppgpg", "pppgggpg", "pppppppt", "qqqqpppt"],
         "left": ["pppppppp"] + ["gppppppp"] * 2 + ["gpgggppp", "gpgppgpp", "gpgggppp", "tppppppp", "tpppqqqq"], "top": ["pppppppp"] * 8}, .9, seed=3)
    a.box("armorHead", [-2, 33, -2], [4, 3, 5], wrap((4, 3, 5), ["t", "p", "p"], top="t", bottom="q"), .1, [-22, 0, 0], [0, 33, 2], seed=4)
    a.box("armorHead", [-3, 27, 4.4], [6, 6, 2], wrap((6, 6, 2), ["p", "p", "p", "q", "q", "q"], top="p", bottom="q"), .1, [-14, 0, 0], [0, 33, 4], seed=5)
    # shirt, open robe with a long gold-edged front panel and dark crosses, collar, skull pendant
    a.box("armorBody", [-4, 12, -2], [8, 12, 4], wrap((8, 12, 4), ["q"] * 12), .45, seed=6)
    fr = ["pgttttgp", "pgtbbtgp", "pgttttgp", "pgtkktgp", "pgttttgp", "pgttttgp", "pgtkktgp", "pgttttgp", "pgttttgp", "pgtkktgp", "pgttttgp", "gggggggg"]
    a.box("armorBody", [-4, 12, -2], [8, 12, 4], wrap((8, 12, 4), fr, back=["p"] * 12, side=["p"] * 11 + ["g"]), 1.0, seed=7)
    a.box("armorBody", [-4, 21, -2], [8, 3, 4], wrap((8, 3, 4), ["ttggggtt", "tttttttt", "tttttttt"], back=["t"] * 3, side=["t"] * 3, top="t"), 1.45, seed=8)
    a.box("armorBody", [-1.5, 19.4, -3.9], [3, 3, 1], {"front": ["bbb", "kbk", "bkb"], "right": ["b"] * 3, "left": ["b"] * 3, "top": ["bbb"], "bottom": ["bbb"], "back": ["bbb"] * 3}, .1, seed=9)
    a.box("armorBody", [-5, 6, 2.6], [10, 17, 1], wrap((10, 17, 1), ["q"] * 17, back=["pppppppppp"] * 16 + ["gggggggggg"], side=["q"] * 17), 0, [-8, 0, 0], [0, 23, 3], seed=10)      # back cape
    # skull pauldrons: the left one big, the right one small (one side different), each on a gold lip
    skull = lambda n: {"front": ["b" * n, "k" + "b" * (n - 2) + "k", "kk" + "b" * (n - 4) + "kk" if n > 4 else "kbk", "b" * n, "b" + "k" * (n - 2) + "b"][:n] if n >= 4 else None, "right": ["b" * n] * n, "left": ["b" * n] * n, "back": ["b" * n] * n, "top": ["b" * n] * n, "bottom": ["b" * n] * n}
    a.box("armorLeftArm", [3.8, 22.2, -3], [6, 1, 6], wrap((6, 1, 6), ["g"], top="g", bottom="q"), .1, [0, 0, -8], [5, 24, 0], seed=11, mirror=False)
    a.box("armorLeftArm", [4.4, 23.2, -2.5], [5, 5, 5], {"front": ["bbbbb", "kkbkk", "kkbkk", "bbbbb", "bkbkb"], "right": ["bbbbb"] * 5, "left": ["bbbbb"] * 5, "back": ["bbbbb"] * 5, "top": ["bbbbb"] * 5, "bottom": ["bbbbb"] * 5}, .1, [0, 0, -8], [5, 24, 0], seed=12, mirror=False)
    a.box("armorRightArm", [-9.8, 22.2, -3], [6, 1, 6], wrap((6, 1, 6), ["g"], top="g", bottom="q"), .1, [0, 0, 8], [-5, 24, 0], seed=13, mirror=False)
    a.box("armorRightArm", [-9.2, 23.2, -2], [4, 4, 4], {"front": ["bbbb", "kbbk", "kbbk", "bkkb"], "right": ["bbbb"] * 4, "left": ["bbbb"] * 4, "back": ["bbbb"] * 4, "top": ["bbbb"] * 4, "bottom": ["bbbb"] * 4}, .1, [0, 0, 8], [-5, 24, 0], seed=14, mirror=False)
    # wide sleeves ending above the hand, bells with a gold hem (mirrored to the left arm)
    a.box("armorRightArm", [-8, 15, -2], [4, 9, 4], wrap((4, 9, 4), ["p"] * 9, top="t"), .6, seed=15)
    a.box("armorRightArm", [-9, 11.4, -3], [6, 4, 6], wrap((6, 4, 6), ["p", "p", "t", "g"], top="p"), .05, [0, 0, 5], [-6, 16, 0], seed=16)
    # four-panel skirt that follows the legs, long robe trousers and boots
    a.box("skirtRight", [-5, 1.6, -3.6], [4, 11, 1], wrap((4, 11, 1), ["pppp"] * 9 + ["gggg", "qqqq"], back=["q"] * 11, side=["p"] * 9 + ["g", "q"], bottom="q"), .05, [-8, 0, 4], [-3, 12.4, -3], 17)
    a.box("skirtRight", [-5, 1.2, 2.6], [5, 12, 1], wrap((5, 12, 1), ["q"] * 12, back=["ppppp"] * 10 + ["ggggg", "qqqqq"], side=["p"] * 10 + ["g", "q"], bottom="q"), .02, [12, 0, 0], [0, 13, 3], seed=18)
    a.box("skirtRight", [-6.4, 1.5, -3.3], [3, 11, 7], wrap((3, 11, 7), ["p"] * 9 + ["g", "q"], bottom="q"), .02, [0, 0, 8], [-5, 12.4, 0], 19)
    a.box("armorRightLeg", [-4, 2, -2], [4, 10, 4], wrap((4, 10, 4), ["q"] * 10), .3, seed=20)
    a.box("armorRightBoot", [-4, 0, -2], [4, 5, 4], wrap((4, 5, 4), ["k"] * 4 + ["g"]), .55, seed=21)
    # the staff, held in front of the right fist: a pole, a grip, a claw cage round a glowing purple crystal
    a.box("armorRightArm", [-7, 0, -3.4], [2, 38, 2], wrap((2, 38, 2), ["w"] * 38), 0, seed=22, mirror=False)
    a.box("armorRightArm", [-7.4, 8, -3.8], [3, 7, 3], wrap((3, 7, 3), ["q"] * 7), 0, seed=23, mirror=False)
    a.box("armorRightArm", [-8, 38, -4.4], [4, 1, 4], wrap((4, 1, 4), ["q"], top="q"), 0, seed=24, mirror=False)
    a.box("armorRightArm", [-7.5, 39, -3.9], [3, 4, 3], wrap((3, 4, 3), ["v"] * 4, top="v", bottom="v"), 0, seed=25, mirror=False, lift=2)
    for i, (x, z) in enumerate(((-8.2, -4.6), (-5.8, -4.6), (-8.2, -2.2), (-5.8, -2.2))):
        a.box("armorRightArm", [x, 39, z], [1, 5, 1], wrap((1, 5, 1), ["q"] * 5), 0, seed=26 + i, mirror=False)
        a.box("armorRightArm", [x - 0.3, 44, z - 0.3], [1, 3, 1], wrap((1, 3, 1), ["w"] * 3), 0, [0, 0, 14 if x > -7 else -14], [x, 44, z], seed=30 + i, mirror=False)
    return a

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "."; os.makedirs(out, exist_ok=True)
    a = armour(); a.save(os.path.join(out, "pmx_jean_du_vix"), kit=True)
    skin = Image.open(os.path.join(D, "..", "..", "docs", "owner", "art", "nameless_current", "jean_base", "jean_du_vix_base.png")).convert("RGBA")
    q = skin_quads(skin, False) + geo_quads(os.path.join(out, "pmx_jean_du_vix.geo.json"), a.img)
    turnaround(q, 12, size=(34, 56), center=(-2, 22, 0)).save(os.path.join(out, "preview_jean_armoured.png"))
    print("ok", out)
