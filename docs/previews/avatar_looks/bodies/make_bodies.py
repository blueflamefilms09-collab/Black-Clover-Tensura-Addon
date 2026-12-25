"""Painted avatar bodies, group 1 of 3, for the owner's yes. Original designs; heads are the guide's six fixed templates. Nothing here is in the mod yet."""
import os, sys
from PIL import Image, ImageDraw
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "..", "..", "..", "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround

HUMAN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]
N = "....|........|....|........"; N4 = "....|....|....|...."

def body(name, head, skin, hair, iris, main, second, accent, leg, boot, robe, sleeve, slim=False, open_front=True, bare=False):
    """robe = rows the coat hangs below the collar; sleeve = rows of long sleeve."""
    s = Skin({"s": skin, "h": ramp(hair, .95), "m": ramp(main, 1.1), "c": ramp(second, 1.05), "a": ramp(accent), "n": ramp(leg, 1.1), "b": ramp(boot, 1.1)}, slim)
    paint_head(s, head, iris[0], iris[1], "#33303c", "#b4b6c6")
    top = "ssss|sssssss s|ssss|ssssssss".replace(" ", "") if bare else "cccc|ccccsccc|cccc|cccccccc".replace("ccccsccc", "cccsscc c".replace(" ", ""))
    s.strip("body", [top, "cccc|cccccccc|cccc|cccccccc"] + ["cccc|cccccccc|cccc|cccccccc"] * 6 + ["bbbb|bbbaabbb|bbbb|bbbbbbbb"] + ["nnnn|nnnnnnnn|nnnn|nnnnnnnn"] * 3, seed=3)
    s.cap("body", "top", ["cccccccc"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    front = "mm....mm" if open_front else "mmmaammm"
    coat = ["mmmm|mma..amm|mmmm|mmmmmmmm"] + [f"mmmm|{front}|mmmm|mmmmmmmm"] * (robe - 2) + ["aaaa|aa....aa|aaaa|aaaaaaaa" if open_front else "aaaa|aaaaaaaa|aaaa|aaaaaaaa"]
    s.strip("body", coat + [N] * (12 - robe), over=True, seed=8)
    s.cap("body", "top", ["mmmmmmmm", "mmmmmmmm", "mmmmmmmm", "mma..amm"], over=True)
    w = 3 if slim else 4; arm = lambda ch: "|".join([ch * w if i in (1, 3) else ch * 4 for i in range(4)])
    s.strip("arm_r", [arm("c")] * sleeve + [arm("s")] * (12 - sleeve), seed=5, folds=.14); s.cap("arm_r", "top", ["c" * w] * 4); s.cap("arm_r", "bottom", ["s" * w] * 4)
    s.strip("arm_r", [arm("m")] * 3 + [arm(".")] * max(0, sleeve - 4) + [arm("a")] + [arm(".")] * (12 - 4 - max(0, sleeve - 4)), over=True, seed=7); s.cap("arm_r", "top", ["m" * w] * 4, over=True)
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 7 + ["bbbb|bbbb|bbbb|bbbb"] * 5, seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    tail = max(0, robe - 9)
    s.strip("leg_r", ["mmmm|m...|...m|mmmm"] * min(6, robe // 2 + tail) + [N4] * (7 - min(6, robe // 2 + tail)) + ["aaaa|a.aa|aa.a|aaaa"] + [N4] * 4, over=True, seed=2, lift=1)
    return s

def pieces(s, boxes, extra):
    a = Armour({"s": s.mats["s"], "h": s.mats["h"], **{k: ramp(v, .9) for k, v in extra.items()}}, 64)
    for n, (o, sz, m, r, p, mir) in enumerate(boxes):
        a.box("armorHead", o, sz, m, 0, r, p, seed=n + 2, mirror=False)
        if mir: a.box("armorHead", [-o[0] - sz[0], o[1], o[2]], sz, m, 0, [r[0], -r[1], -r[2]], [-p[0], p[1], p[2]], seed=n + 9, mirror=False)
    return a

def B(o, sz, m, r=(0, 0, 0), p=None, mir=True): return (o, sz, m, list(r), list(p or o), mir)

LOOKS = [
    ("elf", body("elf", "noelle", HUMAN, "#d9bb6a", ("#1d5a3c", "#54b06a"), "#3f7a4a", "#d8d6c0", "#d9a93c", "#5a4632", "#6b4a2c", 11, 9, slim=True),
     [B([4, 26, -1], [1, 2, 1], "s"), B([5, 27, -.6], [1, 2, 1], "s"), B([6, 28, -.3], [1, 1, 1], "s")], {}),
    ("orc", body("orc", "folgen", ramp("#6f9a58"), "#2b2a35", ("#7a2b10", "#d9732c"), "#6b4a34", "#8a6a48", "#b9bac6", "#46382c", "#2e2a26", 8, 3, bare=True, open_front=True),
     [B([1.5, 24, -4.6], [1, 2, 1], "w"), B([4, 26.5, -1], [1, 1, 1], "s"), B([5, 27, -1], [1, 1, 1], "s")], {"w": "#e8e2d0"}),
    ("ogre", body("ogre", "asta", ramp("#c4625a"), "#d8d6de", ("#8a6a10", "#e8c24a"), "#2c3c68", "#d5d3dc", "#d9a93c", "#2b2a35", "#1f1e26", 10, 7),
     [B([1.5, 31, -4.6], [1, 2, 1], "w"), B([1.5, 33, -4.9], [1, 1, 1], "w")], {"w": "#f0e6cc"}),
    ("beastfolk", body("beastfolk", "shizu", HUMAN, "#b06a30", ("#8a6a10", "#e8c24a"), "#7a4a2c", "#e0d2b0", "#c8443c", "#4a4038", "#3a2a20", 7, 4, slim=True),
     [B([1, 32, -1.5], [3, 1, 2], "h"), B([1.5, 33, -1.5], [2, 1, 2], "h"), B([2.5, 34, -1.5], [1, 1, 2], "h"), B([2, 32.6, -1.8], [1, 1, 1], "i")], {"i": "#e59a94"}),
    ("daemon", body("daemon", "charlotte", ramp("#b9b4cc"), "#3a2a55", ("#8a1020", "#ff4050"), "#2b2233", "#5a1830", "#b9bac6", "#1f1a28", "#141019", 12, 9, open_front=False),
     [B([3.5, 30, -2], [2, 2, 2], "k"), B([5, 31, -1.6], [2, 1, 1], "k"), B([6, 32, -1.6], [1, 2, 1], "k"), B([6, 34, -1.6], [1, 1, 1], "k")], {"k": "#453c52"}),
    ("lizardman", body("lizardman", "hinata", ramp("#4f8f86"), "#2f5a52", ("#8a6a10", "#e8c24a"), "#8a5a30", "#c8b98a", "#d9a93c", "#4a3c2a", "#33281c", 6, 2),
     [B([-2, 24, -6], [4, 2, 2], "s", mir=False), B([-1.5, 26, -5.4], [3, 1, 1], "s", mir=False), B([-.5, 32, -1], [1, 1, 2], "f", mir=False), B([-.5, 32, 2], [1, 1, 2], "f", mir=False), B([-.5, 28, 4], [1, 2, 1], "f", mir=False)], {"f": "#d9732c"}),
]

sheet = []
for n, (name, s, boxes, cols) in enumerate(LOOKS, 1):
    s.save(os.path.join(D, name + ".png")); a = pieces(s, boxes, cols); a.save(os.path.join(D, "pmx_" + name), kit=True)
    t = turnaround(skin_quads(s.img, s.slim) + geo_quads(os.path.join(D, "pmx_" + name + ".geo.json"), a.img), 9, size=(28, 42), center=(0, 19, 0), yaws=(0, 40, 180)).convert("RGB")
    ImageDraw.Draw(t).text((8, 6), f"{n} {name.title()}", fill=(255, 225, 130)); sheet.append(t)
w, h = sheet[0].size; out = Image.new("RGB", (w * 2, h * 3), (58, 62, 72))
for i, t in enumerate(sheet): out.paste(t, ((i % 2) * w, (i // 2) * h))
out.save(os.path.join(D, "group1.png")); print(out.size)
