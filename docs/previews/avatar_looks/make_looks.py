"""Preview only, nothing here ships: race features and colours laid over a sample player skin (stands in for the owner's own)."""
import os, sys, random
from PIL import Image, ImageDraw
D = os.path.dirname(os.path.abspath(__file__)); G = os.path.join(D, "..", "..", "..", "npc_skin_guide", "tools"); sys.path.insert(0, G)
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround

SKINS = {"human": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "orc": ramp("#6f9a58"), "ogre": ramp("#c4625a"), "daemon": ramp("#b9b4cc"), "lizard": ramp("#4f8f86")}

def build(skin="human", hair="#5a3b28", eyes=("#1f4f8a", "#5b9ad9")):
    s = Skin({"s": SKINS[skin], "h": ramp(hair, 1.0), "t": ramp("#3f6d8c", 1.1), "n": ramp("#3b3f52", 1.1), "b": ramp("#6e4529", 1.1)})
    paint_head(s, "asta", eyes[0], eyes[1], "#33303c", "#b4b6c6")
    s.strip("body", ["tttt|ttssssttt|tttt|tttttttt".replace("ttssssttt", "ttsssstt")] + ["tttt|tttttttt|tttt|tttttttt"] * 8 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] + ["nnnn|nnnnnnnn|nnnn|nnnnnnnn"] * 2, seed=3)
    s.cap("body", "top", ["tttttttt"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    s.strip("arm_r", ["tttt|tttt|tttt|tttt"] * 5 + ["ssss|ssss|ssss|ssss"] * 7, seed=5); s.cap("arm_r", "top", ["tttt"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 8 + ["bbbb|bbbb|bbbb|bbbb"] * 4, seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    return s

def extra(mats, boxes):
    """Small head pieces (ears, horns, muzzle) in the skin's own pixel size. box = (origin, size, material, rotation, pivot)."""
    a = Armour(mats, 64)
    for n, (o, sz, m, r, p) in enumerate(boxes): a.box("armorHead", o, sz, m, 0, r, p, seed=n + 2, mirror=False)
    stem = os.path.join(D, "_tmp"); a.save(stem, kit=True); return geo_quads(stem + ".geo.json", a.img)

def both(o, sz, m, r=None, p=None):
    x, y, z = o; w = sz[0]
    return [(o, sz, m, r or [0, 0, 0], p or [x, y, z]), ([-x - w, y, z], sz, m, [r[0], -r[1], -r[2]] if r else [0, 0, 0], [-p[0], p[1], p[2]] if p else [-x, y, z])]

LOOKS = [
    ("0 You (sample)", {}, []),
    ("1 Elf", {"hair": "#d9bb6a", "eyes": ("#1d5a3c", "#54b06a")}, both([4, 26.5, -1], [3, 1, 1], "s", [0, 0, 28], [4, 27, -.5])),
    ("2 Orc", {"skin": "orc", "hair": "#2b2a35", "eyes": ("#7a2b10", "#d9732c")}, both([1.5, 24.5, -4.6], [1, 2, 1], "w") + both([4, 27, -1], [2, 1, 1], "s", [0, 0, 20], [4, 27, -.5])),
    ("3 Ogre", {"skin": "ogre", "hair": "#c4c3d6", "eyes": ("#8a6a10", "#e8c24a")}, both([1.5, 31, -4.4], [1, 3, 1], "w", [18, 0, -8], [2, 31, -4])),
    ("4 Beastfolk", {"hair": "#b06a30", "eyes": ("#8a6a10", "#e8c24a")}, both([1.5, 32, -1], [2, 2, 1], "h", [0, 0, -14], [2.5, 32, -.5]) + both([2, 34, -1], [1, 1, 1], "h", [0, 0, -14], [2.5, 32, -.5])),
    ("5 Daemon", {"skin": "daemon", "hair": "#3a2a55", "eyes": ("#8a1020", "#ff4050")}, both([3, 30, -2], [2, 2, 2], "k", [0, 0, -40], [4, 31, -1]) + both([4.5, 31.5, -1.5], [1, 3, 1], "k", [0, 0, -12], [5, 32, -1])),
    ("6 Lizardman", {"skin": "lizard", "hair": "#2f5a52", "eyes": ("#8a6a10", "#e8c24a")}, [([-2, 24.5, -6], [4, 3, 2], "s", [0, 0, 0], [0, 24, -4])] + [([-.5, 31.5 - i, 4 + i * .2], [1, 2, 1], "h", [-30, 0, 0], [0, 32 - i, 4]) for i in range(0, 6, 2)]),
]

sheet = []
for name, kw, boxes in LOOKS:
    s = build(**kw); slug = name.split()[1].lower()
    s.save(os.path.join(D, slug + ".png"))
    q = skin_quads(s.img, False) + (extra({"s": s.mats["s"], "h": s.mats["h"], "w": ramp("#e8e2d0", .8), "k": ramp("#3a3340", 1.2)}, boxes) if boxes else [])
    t = turnaround(q, 9, size=(26, 40), center=(0, 18, 0), yaws=(0, 35, 180)).convert("RGB")
    ImageDraw.Draw(t).text((8, 6), name, fill=(255, 225, 130)); sheet.append(t)
w, h = sheet[0].size
out = Image.new("RGB", (w * 2, h * 4), (58, 62, 72))
for i, t in enumerate(sheet): out.paste(t, ((i % 2) * w, (i // 2) * h))
out.save(os.path.join(D, "looks.png")); print(out.size)
for f in os.listdir(D):
    if f.startswith("_tmp"): os.remove(os.path.join(D, f))
