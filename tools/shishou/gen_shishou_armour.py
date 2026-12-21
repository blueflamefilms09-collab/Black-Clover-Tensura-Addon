#!/usr/bin/env python3
"""Shishou's worn Armour form, built the way the owner's guide says (npc_skin_guide/02_ARMOUR.md, Hinata's style): double shells, big shoulders, narrow waist, hanging plates, 5-shade metal, 1 pixel = 1 unit,
the face left free (NO helmet: a circlet with two cat ears), 30-60 boxes. Uses the guide's own tool (`Armour` in npc_skin_guide/tools/skin_kit.py). Colours = the sword's: silver-blue steel, gold crescents, cyan gem and cracks.
Writes geo/entity/pmx_shishou_armour.geo.json (the player-model "extras" bones x_head, x_body, ...) + textures/entity/pmx_shishou_armour.png and _glow.png, and a GeckoLib-bone copy + preview in the scratch dir.
FALLBACK (rule 15): a Python script writes the geo, not Blockbench. Run: python3 -I tools/shishou/gen_shishou_armour.py [preview_dir]"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.join(HERE, "..", "..")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import Armour, ramp                                           # noqa: E402
import numpy as np                                                          # noqa: E402
from PIL import Image                                                       # noqa: E402

A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
a = Armour({"p": ramp("#c0c4c8", 1.2), "q": ramp("#7f868e", 1.2), "g": ramp("#e8cd6e", 1.1), "v": ramp("#5acee9", 1.25), "k": ramp("#263349", 1.1)})

def rows(letter, w, h): return [letter * w] * h
def solid(letter, size):
    w, h, d = size
    return {"front": rows(letter, w, h), "back": rows(letter, w, h), "right": rows(letter, d, h), "left": rows(letter, d, h), "top": rows(letter, w, d), "bottom": rows(letter, w, d)}

# ---- chest: a breastplate shell with a gold crescent, an inner gem plate, a belt, three hanging plates and a short back cloth
chest = ["gppppppg", "pgppvppg", "ppgpvgpp", "pppgvppp", "ppvgqppp", ".pvpppp.", ".pqvpqp.", ".qppvpq.", "..qpvq..", "..gggg.."]
back = ["gppppppg", "pppvpppp", "ppvpppqp", "pppvppqp", "pppppvpp", "ppqppvpp", "ppppvppp", "pppvpppp", "qqqqqqqq", "gggggggg"]
side = ["gggg"] + ["pppp"] * 8 + ["gggg"]
a.box("armorBody", [-4, 13, -2], [8, 10, 4], {"front": chest, "back": back, "left": side, "right": side, "top": rows("q", 8, 4), "bottom": rows("q", 8, 4)}, .55, seed=3)
a.box("armorBody", [-3, 16.4, -3.35], [6, 5, 1], {"front": ["g....g", "gp..pg", ".pppp.", ".pvvp.", "..gg.."], "top": rows("p", 6, 1), "bottom": rows("q", 6, 1), "left": ["g", "p", "q", "q", "."], "right": ["g", "p", "q", "q", "."]}, .1, seed=5)   # the beast head of the hilt, horned, with the cyan gem
a.box("armorBody", [-4, 11.6, -2], [8, 2, 4], solid("g", [8, 2, 4]), .65, seed=2)                                 # belt
a.box("armorBody", [-2, 4.8, -2.9], [4, 7, 1], {"front": ["gppg", "pppp", "pqqp", "pppp", "pppp", "qppq", ".gg."], "back": rows("q", 4, 7), "left": rows("q", 1, 7), "right": rows("q", 1, 7), "top": rows("p", 4, 1), "bottom": rows("g", 4, 1)}, 0, [6, 0, 0], [0, 12, -2.5], seed=4)
for sx, rz in ((-5.7, -12), (4.7, 12)):                                                                          # the two side plates, hanging
    a.box("armorBody", [sx, 5.6, -1.5], [1, 6, 3], {"front": ["g"] * 6, "back": ["g"] * 6, "left": ["ggg", "ppp", "ppp", "pqp", "qqq", ".g."], "right": ["ggg", "ppp", "ppp", "pqp", "qqq", ".g."], "top": rows("g", 1, 3), "bottom": rows("q", 1, 3)}, .05, [0, 0, rz], [sx + .5, 12, 0], seed=6)
a.box("armorBody", [-4, 6.4, 1.9], [8, 9, 1], {"front": rows("k", 8, 9), "back": rows("k", 8, 8) + ["gggggggg"], "left": rows("k", 1, 9), "right": rows("k", 1, 9), "top": rows("k", 8, 1), "bottom": rows("g", 8, 1)}, 0, [-5, 0, 0], [0, 12, 2], seed=7)   # back cloth

# ---- shoulders (the big silhouette): a pauldron, a second lame under it, a gold crescent horn, a vambrace
a.box("armorRightArm", [-8.6, 20.6, -2.5], [5, 4, 5], {f: ["ppppp", "ppppp", "qpppq", "ggggg"] for f in ("front", "back", "right")} | {"left": ["ppppp"] * 4, "top": ["gpppp"] * 5, "bottom": rows("q", 5, 5)}, .2, [0, 0, 8], [-5, 24, 0], seed=3)
a.box("armorRightArm", [-8.9, 18.7, -2.5], [4, 2, 5], {f: ["q" * w, "g" * w] for f, w in (("front", 4), ("back", 4), ("right", 5), ("left", 5))} | {"top": rows("q", 4, 5), "bottom": rows("q", 4, 5)}, .05, [0, 0, 14], [-5, 24, 0], seed=4)
a.box("armorRightArm", [-9.4, 24.4, -0.5], [1, 3, 1], solid("g", [1, 3, 1]), 0, [0, 0, 24], [-5, 24, 0], seed=2)       # a crescent horn on the shoulder
a.box("armorRightArm", [-8, 12, -2], [4, 5, 4], {"front": ["gggg", "pppp", "pvvp", "pppp", "gggg"], "back": ["gggg", "pppp", "pqqp", "pppp", "gggg"], "right": ["gggg", "pppp", "pqqp", "pppp", "gggg"], "left": ["gggg", "qqqq", "qqqq", "qqqq", "gggg"], "top": rows("q", 4, 4), "bottom": rows("g", 4, 4)}, .35, seed=5)

# ---- legs: a cuisse, a hip plate hinged outward, boots with a gold top
a.box("armorRightLeg", [-4, 5.5, -2], [4, 6, 4], {"front": ["gppg", "pppp", "pqqp", "pppp", "qppq", "gggg"], "back": rows("q", 4, 6), "right": ["gggg"] + ["pppp"] * 4 + ["gggg"], "left": rows("q", 4, 6), "top": rows("q", 4, 4), "bottom": rows("g", 4, 4)}, .3, seed=6)
tas = {"right": ["gggggg", "pppppp", "pppppp", "pqppqp", "qqqqqq", ".gggg."], "left": ["qqqqqq"] * 5 + [".qqqq."], "front": ["g", "p", "p", "p", "q", "."], "back": ["g", "p", "p", "p", "q", "."], "top": ["g"] * 6, "bottom": ["q"] * 6}
a.box("armorRightLeg", [-5.2, 7, -3], [1, 6, 6], tas, .1, [0, 0, 16], [-4.2, 13, 0], seed=3)
boot = {"front": ["gppg", ".gg.", "pppp", "pqqp", "pppp", "pppp", "gggg"], "back": ["pppp", "pppp", "pppp", "pqqp", "pppp", "pppp", "gggg"], "right": ["pppp", "....", "pppp", "pqqp", "pppp", "pppp", "gggg"], "left": ["qqqq", "....", "qqqq", "qqqq", "qqqq", "qqqq", "gggg"], "top": rows("g", 4, 4), "bottom": rows("q", 4, 4)}
a.box("armorRightBoot", [-4, 0, -2], [4, 7, 4], boot, .45, seed=8)

# ---- head: NO helmet. A gold circlet with a cyan brow gem and two cat ears (face stays free)
a.box("armorHead", [-4, 30.1, -4], [8, 1, 8], {"front": ["gggvvggg"], "back": ["gggggggg"], "left": ["gggggggg"], "right": ["gggggggg"], "top": rows("q", 8, 8), "bottom": rows("q", 8, 8)}, .55, seed=2)
for ox, rz in ((-3.6, -4), (0.6, 4)):                                                                              # cat ears: short and triangular (a wide base, a narrower middle, a tip), silver outside, cyan inside
    a.box("armorHead", [ox, 32.0, -1.6], [3, 2, 1], {"front": ["pvp", "vvv"], "back": ["ppp", "ppp"], "left": ["p", "p"], "right": ["p", "p"], "top": ["ppp"], "bottom": ["qqq"]}, 0, [0, 0, rz], [ox + 1.5, 32, -1], seed=4)
    a.box("armorHead", [ox + 0.5, 34.0, -1.6], [2, 1, 1], {"front": ["vv"], "back": ["pp"], "left": ["p"], "right": ["p"], "top": ["pp"], "bottom": ["qq"]}, 0, [0, 0, rz], [ox + 1.5, 32, -1], seed=4)
    a.box("armorHead", [ox + 1.0, 35.0, -1.6], [1, 1, 1], {"front": ["p"], "back": ["p"], "left": ["p"], "right": ["p"], "top": ["p"], "bottom": ["p"]}, 0, [0, 0, rz], [ox + 1.5, 32, -1], seed=4)

a.save(os.path.join(A, "geo", "entity", "pmx_shishou_armour"), kit=True)
tex = os.path.join(A, "textures", "entity", "pmx_shishou_armour.png")
a.img.save(tex)
px = np.asarray(a.img.convert("RGBA")); glow = np.zeros_like(px)
cy = (px[..., 3] > 0) & (px[..., 2] > 190) & (px[..., 1] > 150) & (px[..., 0] < 150)                              # the cyan gem and stripes glow
glow[cy] = px[cy]; Image.fromarray(glow).save(tex.replace(".png", "_glow.png"))
if len(sys.argv) > 1:                                                                                              # a preview on her skin (guide tools)
    a.save(os.path.join(sys.argv[1], "shishou_armour_preview"))
    a.img.save(os.path.join(sys.argv[1], "shishou_armour_preview.png"))
print("boxes:", sum(len(v) for v in a.cubes.values()))
