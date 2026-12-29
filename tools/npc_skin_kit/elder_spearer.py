"""The Elder Zombie Greater Spearer (floor 8 of the Floating Island): a red-haired, scarred undead spear woman in the owner's NPC skin standard (npc_skin_guide): a 64x64 skin (grey-green skin, red hair
with a shine band, red eyes, three scars, bandage wraps, a battered leather vest) plus 3D extras (kit=True): a big left iron pauldron, crossed chest straps with a buckle, hanging chains at the belt, a tattered
four-panel skirt that follows the legs, bracers, greaves and boots. The spear is the weapon item (tools/blender/elders_spear.py), not part of the extras. 1 texel = 1 unit.
Run: python3 elder_spearer.py OUTDIR   (writes elder_zombie_spearer.png, pmx_elder_zombie_spearer.geo.json/.png, preview_elder_spearer.png)"""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround

def wide(r, n): return [q * n if len(q) == 1 else q for q in r]
def wrap(size, front, back=None, side=None, top=None, bottom=None):
    w, h, d = size; s = wide(side or [q[0] for q in front], d); o = {"front": wide(front, w), "back": wide(back or front, w), "right": s, "left": [q[::-1] for q in s]}
    if top: o["top"] = [top * w] * d
    if bottom: o["bottom"] = [bottom * w] * d
    return o

def skin(out):
    SK = ["#5c6a58", "#7c8a74", "#9aa88c", "#b4c0a4", "#cdd6bd"]
    s = Skin({"s": SK, "h": ramp("#b02a24", 1.1), "l": ramp("#5a3b2c", 1.05), "w": ramp("#cfc3a2", .8), "i": ramp("#4a4858", 1.0), "k": ramp("#1c1718", 1.0)})
    paint_head(s, "hinata", "#8a1212", "#ffcf3a", "#3a0c0c")
    for (x, y) in ((2, 5), (3, 6), (2, 6)): s.px("head", "front", x, y, "#8a2a2a")                         # a scar across the cheek
    s.px("head", "front", 5, 2, "#8a2a2a"); s.px("head", "front", 5, 3, "#8a2a2a")                       # and one over the other brow
    s.strip("body", ["ssss|ssssssss|ssss|ssssssss"] + ["llll|llllllll|llll|llllllll"] * 8 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk", "llll|llllllll|llll|llllllll", "llll|llllllll|llll|llllllll"], seed=3)
    s.strip("body", ["....|llllllll|....|........", "....|l......l|....|........"] + ["....|........|....|........"] * 10, over=True, seed=8)
    s.cap("body", "top", ["llllllll"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    s.strip("arm_r", ["ssss|ssss|ssss|ssss"] * 3 + ["wwww|wwww|wwww|wwww"] * 5 + ["ssss|ssss|ssss|ssss"] * 4, seed=5, folds=.15); s.cap("arm_r", "top", ["ssss"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("leg_r", ["llll|llll|llll|llll"] * 9 + ["kkkk|kkkk|kkkk|kkkk"] * 3, seed=6); s.cap("leg_r", "top", ["llll"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.save(os.path.join(out, "elder_zombie_spearer.png")); return s

def armour():
    a = Armour({"i": ramp("#4a4858", 1.1), "l": ramp("#5a3b2c", 1.05), "r": ramp("#8a2a22", 1.0), "g": ramp("#b99a46", 1.0), "k": ramp("#1c1718", 1.0), "c": ramp("#7a766c", 1.0), "w": ramp("#cfc3a2", .8)}, 128)
    a.box("armorBody", [-4, 12, -2], [8, 12, 4], wrap((8, 12, 4), ["l"] * 12), .4, seed=3)
    a.box("armorBody", [-4, 12, -2], [8, 12, 4], wrap((8, 12, 4), ["iiilliii"[:8]] * 0 + ["lllgglll", "lglllglg"[:8], "lllggl.l"[:8], "ll.gg.ll", "l..gg..l", "ll.gg.ll", "lllggl.l"[:8], "lllllll.", "llllllll", "llrrrrll", "llllllll", "kkkkkkkk"], back=["l"] * 11 + ["k"], side=["l"] * 12), .9, seed=4)
    a.box("armorBody", [-4.2, 13.6, -2.8], [8, 1, 1], wrap((8, 1, 1), ["gggggggg"]), 0, [0, 0, 28], [0, 18, -2], seed=5, mirror=False)
    a.box("armorBody", [-4.2, 13.6, -2.8], [8, 1, 1], wrap((8, 1, 1), ["gggggggg"]), 0, [0, 0, -28], [0, 18, -2], seed=6, mirror=False)
    a.box("armorBody", [-1, 17.4, -3.2], [2, 2, 1], wrap((2, 2, 1), ["gi", "ig"]), .1, seed=7, mirror=False)
    a.box("armorLeftArm", [4.4, 22, -3.4], [6, 4, 7], wrap((6, 4, 7), ["i", "i", "i", "k"], top="i"), .2, [0, 0, -8], [5, 24, 0], seed=8, mirror=False)
    a.box("armorLeftArm", [5, 25.6, -2.4], [4, 2, 5], wrap((4, 2, 5), ["c", "i"], top="c"), .1, [0, 0, -8], [5, 24, 0], seed=9, mirror=False)
    a.box("armorBody", [-9, 22.4, -2.4], [4, 2, 5], wrap((4, 2, 5), ["l", "r"], top="l"), .2, [0, 0, 8], [-5, 24, 0], seed=10, mirror=False)
    a.box("armorLeftArm", [4, 12, -2], [4, 5, 4], wrap((4, 5, 4), ["kkkk", "llll", "lkkl", "llll", "kkkk"]), .4, seed=11, mirror=False)
    for i, x in enumerate((-4, -1.5, 1.5, 3.5)):                                                               # chains hanging from the belt
        a.box("armorBody", [x, 4 + (i % 2) * 2, -3.2], [1, 8, 1], wrap((1, 8, 1), ["c", "k", "c", "k", "c", "k", "c", "k"]), 0, [(-4 + i * 2), 0, (i - 1.5) * 3], [x, 12, -3], seed=20 + i, mirror=False)
    a.box("skirtRight", [-4, 3, -3.6], [4, 9, 1], wrap((4, 9, 1), ["lrlr"] * 6 + ["rrrr", "lrlr", "kkkk"], back=["l"] * 9, side=["l"] * 9), .05, [-6, 0, 3], [-2, 13, -3], 30)
    a.box("skirtRight", [-4, 2, 2.6], [5, 10, 1], wrap((5, 10, 1), ["lllll"] * 7 + ["rrrrr", "lllll", "kkkkk"], back=["l"] * 10, side=["l"] * 10), .02, [10, 0, 0], [0, 13, 3], seed=31)
    a.box("armorRightLeg", [-4, 2, -2], [4, 10, 4], wrap((4, 10, 4), ["l"] * 10), .3, seed=32)
    a.box("armorRightBoot", [-4, 0, -2], [4, 6, 4], wrap((4, 6, 4), ["llll", "llll", "lkkl", "llll", "gggg", "kkkk"]), .6, seed=33)
    return a

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "."; os.makedirs(out, exist_ok=True)
    s = skin(out); a = armour(); a.save(os.path.join(out, "pmx_elder_zombie_spearer"), kit=True)
    q = skin_quads(s.img, False) + geo_quads(os.path.join(out, "pmx_elder_zombie_spearer.geo.json"), a.img)
    turnaround(q, 12, size=(34, 56), center=(-1, 22, 0)).save(os.path.join(out, "preview_elder_spearer.png"))
    print("ok", out)
