"""The Ogre Zombie (floor 2 of the Floating Island): a huge horned undead brute in the owner's NPC skin standard (npc_skin_guide): a 64x64 skin (rotten green skin, a stitched grey belly, yellow eyes with dark
rings, tusks, torn trousers) plus 3D extras (kit=True): one big cracked horn on the head, a second broken stump, shoulder scraps of iron and rib bones, a rope belt with a skull, a ragged loincloth and wrapped
fists. The look scales him up (the look file sets scale 1.5). No weapon item: he fights with horn and fists. 1 texel = 1 unit.
Run: python3 ogre_zombie.py OUTDIR   (writes ogre_zombie.png, pmx_ogre_zombie.geo.json/.png, preview_ogre_zombie.png)"""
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
    SK = ["#3f5a34", "#587a45", "#74975a", "#93b673", "#b3d291"]
    s = Skin({"s": SK, "h": ramp("#2a2a24", 1.0), "t": ramp("#6a604a", 1.0), "k": ramp("#1a1814", 1.0), "g": ramp("#8a8a7a", 1.0), "b": ramp("#e0d8b8", .9), "w": ramp("#7a6a4a", 1.0)})
    paint_head(s, "folgen", "#7a5a10", "#ffe14a", "#1a1a10")
    s.px("head", "front", 3, 6, "#e0d8b8"); s.px("head", "front", 4, 6, "#e0d8b8"); s.px("head", "front", 2, 6, "#1a1814"); s.px("head", "front", 5, 6, "#1a1814")   # tusks
    s.strip("body", ["gggg|gggggggg|gggg|gggggggg"] + ["ssss|ssssssss|ssss|ssssssss"] * 3 + ["gggg|ggkggkgg|gggg|gggggggg"] * 4 + ["ssss|ssssssss|ssss|ssssssss"] * 3 + ["tttt|tttttttt|tttt|tttttttt"], seed=3)
    s.strip("body", ["....|........|....|........"] * 12, over=True)
    s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["tttttttt"] * 4)
    s.strip("arm_r", ["ssss|ssss|ssss|ssss"] * 7 + ["wwww|wwww|wwww|wwww"] * 5, seed=5, folds=.2); s.cap("arm_r", "top", ["ssss"] * 4); s.cap("arm_r", "bottom", ["wwww"] * 4)
    s.strip("leg_r", ["tttt|tttt|tttt|tttt"] * 8 + ["ssss|ssss|ssss|ssss"] * 2 + ["kkkk|kkkk|kkkk|kkkk"] * 2, seed=6); s.cap("leg_r", "top", ["tttt"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.save(os.path.join(out, "ogre_zombie.png")); return s

def armour():
    a = Armour({"b": ramp("#d8cfa8", .9), "c": ramp("#8a7e5a", 1.0), "i": ramp("#4a4858", 1.1), "t": ramp("#6a604a", 1.0), "k": ramp("#1a1814", 1.0), "w": ramp("#7a6a4a", 1.0), "r": ramp("#7a2a22", 1.0)}, 128)
    # the big horn: three stacked boxes curving up and forward from the brow, and a broken stump on the left
    a.box("armorHead", [-1.5, 31.6, -5.2], [3, 3, 3], wrap((3, 3, 3), ["b", "b", "c"], top="b"), .1, [-10, 0, 0], [0, 32, -4], seed=3, mirror=False)
    a.box("armorHead", [-1.2, 34, -6.4], [3, 3, 3], wrap((3, 3, 3), ["b", "b", "c"], top="b"), .0, [-34, 0, 0], [0, 34, -5], seed=4, mirror=False)
    a.box("armorHead", [-0.9, 36.4, -9.0], [2, 3, 3], wrap((2, 3, 3), ["b", "c", "k"], top="c"), .0, [-62, 0, 0], [0, 36.6, -7], seed=5, mirror=False)
    a.box("armorHead", [3.2, 31.8, -2.4], [2, 2, 2], wrap((2, 2, 2), ["b", "k"], top="c"), .1, [0, 0, -24], [4, 32, -2], seed=6, mirror=False)
    # chest: rib bones over the stitched belly, shoulder scraps of iron, a rope belt with a skull, a ragged loincloth
    for i in range(3): a.box("armorBody", [-3.4, 15.5 + i * 2.2, -2.8], [7, 1, 1], wrap((7, 1, 1), ["bbbbbbb"]), 0, seed=8 + i, mirror=False)
    a.box("armorLeftArm", [4.2, 22.4, -3.6], [6, 4, 7], wrap((6, 4, 7), ["i", "i", "c", "k"], top="i"), .2, [0, 0, -10], [5, 24, 0], seed=12, mirror=False)
    a.box("armorBody", [-9.6, 22.4, -3.2], [5, 3, 6], wrap((5, 3, 6), ["i", "c", "k"], top="i"), .2, [0, 0, 10], [-5, 24, 0], seed=13, mirror=False)
    a.box("armorBody", [-4, 12, -2], [8, 2, 4], wrap((8, 2, 4), ["wwwwwwww", "kkkkkkkk"]), .55, seed=14)
    a.box("armorBody", [-1.5, 11.6, -3.2], [3, 3, 1], {"front": ["bbb", "kbk", "bkb"], "right": ["b"] * 3, "left": ["b"] * 3, "top": ["bbb"], "bottom": ["bbb"], "back": ["bbb"] * 3}, .1, seed=15, mirror=False)
    a.box("skirtRight", [-4, 3, -3.6], [4, 9, 1], wrap((4, 9, 1), ["tttt"] * 7 + ["rrrr", "kkkk"], back=["t"] * 9, side=["t"] * 9), .05, [-5, 0, 3], [-2, 13, -3], 16)
    a.box("armorRightLeg", [-4, 2, -2], [4, 10, 4], wrap((4, 10, 4), ["t"] * 10), .3, seed=17)
    a.box("armorLeftArm", [4, 12, -2], [4, 4, 4], wrap((4, 4, 4), ["wwww", "kwwk", "wwww", "kkkk"]), .5, seed=18, mirror=False)
    return a

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "."; os.makedirs(out, exist_ok=True)
    s = skin(out); a = armour(); a.save(os.path.join(out, "pmx_ogre_zombie"), kit=True)
    q = skin_quads(s.img, False) + geo_quads(os.path.join(out, "pmx_ogre_zombie.geo.json"), a.img)
    turnaround(q, 12, size=(34, 56), center=(-1, 22, 0)).save(os.path.join(out, "preview_ogre_zombie.png"))
    print("ok", out)
