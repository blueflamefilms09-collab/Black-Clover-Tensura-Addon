"""The System Lady, remade (lane shinso-ui, item 11, rules 18 and 25). Paints a NEW slim 64x64 skin with npc_skin_guide/tools/skin_kit.py, checks it with skin_check, renders front / side / back
and a before-after picture into docs/owner/handoff/shinso_ui_previews/. NOTHING is written into the mod's assets: the owner must say yes first (rule 18); the old skin stays in the mod.
Run from the repo root:  python tools/shishou/make_lady_skin.py"""
import math, os, sys
R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
sys.path.insert(0, os.path.join(R, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround, draw
from PIL import Image, ImageDraw
OUT = os.path.join(R, "docs", "owner", "handoff", "shinso_ui_previews")
os.makedirs(OUT, exist_ok=True)
out = lambda n: os.path.join(OUT, n)
SKIN = ["#c99a8c", "#e3baa6", "#f3d3bf", "#fbe6d4", "#fff3e6"]

def lady():
    # materials: skin, silver-white hair, white gown, midnight-blue sash and lining, gold trim, cyan glow, dark boot
    s = Skin({"s": SKIN, "h": ramp("#eef2fb", .62), "w": ramp("#e6e8f0", .85), "n": ramp("#2b4d92", 1.1), "g": ramp("#e0b24a", 1.1), "v": ramp("#6fd6ef", 1.0), "k": ramp("#3a3f5a", 1.2)}, slim=True)
    paint_head(s, "noelle", "#1c6f8c", "#7fe3f0", "#6c7a9a", "#aeb8d4")
    # body: right 4 | front 8 | left 4 | back 8.  Bodice white with a gold collar, a blue sash at the waist and a glowing core gem on the chest
    s.strip("body", ["gggg|gggwwggg|gggg|gggggggg", "wwww|wwwwwwww|wwww|wwwwwwww"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 4 + ["gggg|gggggggg|gggg|gggggggg", "nnnn|nnnnnnnn|nnnn|nnnnnnnn", "nnnn|nnnggnnn|nnnn|nnnnnnnn"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 3, seed=4)
    s.cap("body", "top", ["gggggggg"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    # body overlay: a high split collar, a short blue half-cape on the back and a gold-edged tabard front with a glowing seam
    s.strip("body", ["gggg|gg....gg|gggg|gggggggg", "wwww|w..vv..w|wwww|wnnnnnnw", "wwww|w..vv..w|wwww|wnnnnnnw"] + ["....|...gg...|....|nnnnnnnn"] * 4 + ["....|..g..g..|....|ggnnnngg", "....|...gg...|....|gggggggg", "....|........|....|........", "....|........|....|........", "....|........|....|........"], over=True, seed=6)
    s.cap("body", "top", ["gggggggg", "gwwwwwwg", "gwwwwwwg", "gggggggg"], over=True)
    # arms (3 wide, slim): white sleeves widening into gold cuffs, bare skin only on the hand; the right sleeve has an extra blue ribbon (asymmetry)
    s.strip("arm_r", ["wwww|www|wwww|www"] * 9 + ["gggg|ggg|gggg|ggg", "ssss|sss|ssss|sss", "ssss|sss|ssss|sss"], seed=5, folds=.12)
    s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", ["gggg|ggg|gggg|ggg", "wwww|www|wwww|www"] + ["....|...|....|..."] * 3 + ["nnnn|nnn|nnnn|nnn", "nnnn|nnn|nnnn|nnn"] + ["....|...|....|..."] * 2 + ["wwww|www|wwww|www", "wwww|www|wwww|www", "gggg|ggg|gggg|ggg"], over=True, seed=3, lift=1)
    # legs: a long white skirt (overlay, full length, gold hem) over blue under-layer and silver boots
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 8 + ["kkkk|kkkk|kkkk|kkkk"] * 4, seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["wwww|wwww|wwww|wwww"] * 3 + ["wwww|wwww|wwww|wwww", "wwww|wwww|wwww|wwww"] * 2 + ["wnnw|wwww|wnnw|wwww"] * 2 + ["wwww|wwww|wwww|wwww", "gggg|gggg|gggg|gggg", "kkkk|kgkk|kkkk|kkkk"], over=True, seed=8, lift=1)
    s.save(out("system_lady_new_skin.png"))
    # long hair: the hat layer already carries the fringe; the long fall behind her is 3D (same pixel size as the skin): a back sheet and two side locks, a halo pin on the left only
    a = Armour({"h": s.mats["h"], "v": s.mats["v"], "g": s.mats["g"]}, 64)
    back = lambda w, h, tip: ["h" * w] * (h - tip) + ["h" * (w - 1) + "." if k % 2 else "." + "h" * (w - 1) for k in range(tip)]
    hb = lambda w, h, d, tip: {"front": back(w, h, tip), "back": back(w, h, tip), "left": back(d, h, tip), "right": back(d, h, tip), "top": ["h" * w] * d}
    a.box("armorHead", [-4, 19, 3.5], [8, 11, 2], hb(8, 11, 2, 3), .15, seed=3)
    a.box("armorBody", [-4, 8, 2.2], [8, 14, 2], hb(8, 14, 2, 4), .2, seed=5)
    for sx in (1, -1):
        x = -6 if sx > 0 else 4
        a.box("armorHead", [x, 20, -1], [2, 10, 3], hb(2, 10, 3, 3), .15, [0, 0, 4 * sx], [x + 1, 30, 0], seed=7 + sx)
    a.box("armorHead", [3.6, 28.6, -2.4], [1, 2, 1], {f: ["g", "g"] for f in ("front", "back", "left", "right")} | {"top": ["g"]}, .1, seed=9)                       # the pin
    a.save(out("pmx_system_lady_hair"), kit=True)
    return s, skin_quads(s.img, True) + geo_quads(out("pmx_system_lady_hair.geo.json"), a.img)

def old_quads():
    p = os.path.join(R, "src", "main", "resources", "assets", "anime_multiverse", "textures", "entity", "system_lady", "skin.png")
    img = Image.open(p).convert("RGBA")
    return img, skin_quads(img, True)

def sheet(q, label):
    t = turnaround(q, 12, size=(28, 36), center=(0, 16, 0), yaws=(0, 90, 180, 35))
    im = Image.new("RGB", (t.width, t.height + 30), (34, 38, 50))
    im.paste(t, (0, 30))
    ImageDraw.Draw(im).text((8, 8), label + "   (front, side, back, three-quarter)", fill=(240, 220, 150))
    return im

if __name__ == "__main__":
    s, q = lady()
    oldimg, oq = old_quads()
    new = sheet(q, "NEW System Lady"); old = sheet(oq, "OLD System Lady (what is in the mod now)")
    new.save(out("system_lady_new_turnaround.png")); old.save(out("system_lady_old_turnaround.png"))
    both = Image.new("RGB", (new.width, new.height * 2 + 6), (20, 22, 30)); both.paste(old, (0, 0)); both.paste(new, (0, new.height + 6)); both.save(out("system_lady_before_after.png"))
    flat = Image.new("RGBA", (64 * 8 * 2 + 16, 64 * 8), (34, 38, 50, 255))
    flat.paste(oldimg.resize((512, 512), Image.NEAREST), (0, 0)); flat.paste(s.img.resize((512, 512), Image.NEAREST), (528, 0)); flat.convert("RGB").save(out("system_lady_skin_old_vs_new.png"))
    print("ok")
