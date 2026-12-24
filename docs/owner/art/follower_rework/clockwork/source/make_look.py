"""Clockwork Golem: skin + cube pieces, PREVIEW ONLY. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback, not Blender, not Blockbench).
python3 -B make_look.py   -> ../model/clockwork*.png, *.geo.json"""
import json, os, sys
from collections import defaultdict
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from PIL import Image
from skin_kit import Skin, Armour, ramp

# b bronze plate, d dark iron (joints, machinery), g brass trim, c crimson cloth, w cream cloth, a amber light (the only thing that glows)
M = {"b": ramp("#96603c", 1.05), "d": ramp("#4b3737", 1.1), "g": ramp("#d3a045", 1.05), "c": ramp("#9c2833", 1.0), "w": ramp("#dccfae", .8), "a": ["#c85a12", "#f0861c", "#ffae38", "#ffd674", "#fff3c0"]}
AMBER = {tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) for h in M["a"]}

# ---------------------------------------------------------------- the skin
def skin():
    s = Skin(M)
    row = lambda r, f, l, b: "|".join((r, f, l, b)); N8, N4 = "........", "...."
    s.strip("head", [row("bbbbbbbb", "bbbggbbb", "bbbbbbbb", "bbbggbbb"), row("bbbbbbbb", "bbbggbbb", "bbbbbbbb", "bbbggbbb"), row("gggggggg", "gggggggg", "gggggggg", "gggggggg"),
                     row("bbbbddbb", "dddddddd", "bbddbbbb", "bbbddbbb"), row("bbbbddbb", "dddddddd", "bbddbbbb", "bbbddbbb"), row("bbbbbbbb", "bddddddb", "bbbbbbbb", "bbbbbbbb"),
                     row("gbbbbbbb", "bgdgdgdb"[:8], "bbbbbbbg", "bbbbbbbb"), row("dddddddd", "bgdgdgdb", "dddddddd", "dddddddd")], seed=3, folds=.12)
    for x in (1, 2, 5, 6):                                     # two lamps behind the slit: 2 wide, 2 high, hot towards the nose
        for y, lv in ((4, 3 if x in (2, 5) else 2), (5, 2 if x in (2, 5) else 1)): s.px("head", "front", x, y, ("a", lv))
    s.cap("head", "top", ["bbbggbbb"] * 8); s.cap("head", "bottom", ["dddddddd"] * 8)
    hat = [N8 + "|" + f + "|" + N8 + "|" + b for f, b in (("...gg...", "...gg..."), ("...gg...", "...gg..."), ("bbbggbbb", "...gg..."), ("b......b", "...gg..."), ("........", "...gg..."), ("b......b", "........"), ("bb....bb", "........"), (".b....b.", "........"))]
    hat = [("bb....bb" if y in (0, 1) else "gbbbbbbb" if y == 2 else ".....bbb" if y < 6 else ".......b") + h[8:18] + ("bb....bb" if y in (0, 1) else "bbbbbbbg" if y == 2 else "bbb....." if y < 6 else "b.......") + h[26:] for y, h in enumerate(hat)]
    s.strip("head", hat, over=True, seed=5, folds=.1, lift=1)
    s.strip("body", [row("dddd", "bbbbbbbb", "dddd", "bbbbbbbb")] * 2 + [row("dbbd", "bbbddbbb", "dbbd", "bddddddb")] + [row("dbbd", "bddddddb", "dbbd", "bddddddb")] * 4 + [row("dddd", "bbddddbb", "dddd", "bbbbbbbb"),
            row("dgdg", "dgddddgd", "gdgd", "dgdggdgd"), row("dgdg", "dgddddgd", "gdgd", "dgdggdgd"), row("gggg", "gggggggg", "gggg", "gggggggg"), row("cccc", "cccccccc", "cccc", "cccccccc")], seed=2, folds=.14)
    s.cap("body", "top", ["dddddddd"] * 4); s.cap("body", "bottom", ["dddddddd"] * 4)
    s.strip("body", [N4 + "|" + "g......g" + "|" + N4 + "|" + "g......g"] * 7 + [N4 + "|gg....gg|" + N4 + "|gg....gg"] + [N4 + "|" + N8 + "|" + N4 + "|" + N8] * 2 + ["gggg|gggggggg|gggg|gggggggg", "cccc|cccccccc|cccc|cccccccc"], over=True, seed=7, folds=.1, lift=1)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] * 4 + ["dddd|dgdd|dddd|ddgd"] * 3 + ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["gggg|gggg|gggg|gggg", "dddd|dddd|dddd|dddd"], seed=4, folds=.14)
    s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["dddd"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 4 + ["g..g|....|g..g|...."] * 3 + ["....|....|....|...."] * 5, over=True, lift=1)
    s.strip("leg_r", ["cccc|cccc|cccc|cccc"] + ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["dgdd|ddgd|ddgd|dgdd"] * 3 + ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["dddd|dddd|dddd|dddd"] * 2, seed=6, folds=.14)
    s.cap("leg_r", "top", ["dddd"] * 4); s.cap("leg_r", "bottom", ["dddd"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 3 + ["gggg|gggg|gggg|gggg"] + ["....|....|....|...."] * 8, over=True, lift=1)
    im = s.save(os.path.join(OUT, "clockwork.png")); glow(im, "clockwork_glow.png")

def glow(im, name):
    g = Image.new("RGBA", im.size); n = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] and p[:3] in AMBER: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name)); full = sum(1 for p in im.get_flattened_data() if p[3]); print(name, f"{n} lit texels, {n / full:.1%} of the painted ones")

# ---------------------------------------------------------------- the pieces
class Pieces(Armour):
    """skin_kit's Armour with free bone names (moving groups) and shared texture blocks."""
    BONE = {"x_head": (None, [0, 24, 0]), "x_body": (None, [0, 24, 0]), "turn_wheel": ("x_body", [0, 24, 8.5]), "turn_key": ("x_body", [0, 24, 11]), "sway_sash_front": ("x_body", [-2.5, 13, -3]), "sway_sash_side": ("x_body", [5, 13, 0]), "sway_sash_back": ("x_body", [0, 13, 3]),
            **{k: (None, v[1]) for k, v in Armour.PIV.items()}}
    def __init__(self): super().__init__(M); self.cubes = defaultdict(list)
    def again(self, bone, rot, pivot, move=(0, 0, 0)):          # the last cube once more, turned or moved, same texels
        c = dict(self.cubes[bone][-1]); c["origin"] = [a + b for a, b in zip(c["origin"], move)]; c["rotation"], c["pivot"] = list(rot), list(pivot); self.cubes[bone].append(c)
    def write(self, stem):
        need = [b for b in self.BONE if self.cubes.get(b)]; need = ["x_body"] * (any(self.BONE[b][0] for b in need) and "x_body" not in need) + need
        bones = [{"name": b, **({"parent": self.BONE[b][0]} if self.BONE[b][0] else {}), "pivot": self.BONE[b][1], "cubes": self.cubes.get(b, [])} for b in need]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + stem, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": bones}]}, open(os.path.join(OUT, stem + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(OUT, stem + ".png")); stem.endswith("parts") and glow(self.img, stem + "_glow.png"); n = sum(len(b["cubes"]) for b in bones); print(stem, n, "cubes"); return n

def plate(w, h, d, fill="b", edge="g", rows=None, trim="bottom"):
    """a riveted plate: brass along the chosen edges of every side face"""
    def side(n): return [(edge if (y == h - 1 and "bottom" in trim) or (y == 0 and "top" in trim) else fill) * n for y in range(h)]
    return {"front": rows or side(w), "back": side(w), "right": side(d), "left": side(d), "top": [fill * w] * d, "bottom": ["d" * w] * d}
def ringart(n, k, m="g"):
    q = [m * n if y < k or y >= n - k else m * k + "." * (n - 2 * k) + m * k for y in range(n)]; return {"front": q, "back": q, "top": [m * n], "bottom": [m * n], "left": [m] * n, "right": [m] * n}

def body():
    p = Pieces(); B = "x_body"
    # ---- head: a low dome with the tower's spire, brow and cheek plates, a cog on each temple
    H = "x_head"
    p.box(H, (-3.5, 32.4, -3.5), (7, 2, 7), plate(7, 2, 7)); p.box(H, (-1.5, 34.4, -1.5), (3, 2, 3), plate(3, 2, 3, "g", "d")); p.box(H, (-.5, 36.4, -.5), (1, 4, 1), "g")
    p.box(H, (-5, 28.6, -5.4), (10, 2, 2), plate(10, 2, 2, "b", "g", ["bbbbggbbbb", "ggggggdggg"[:4] + "gggggg"]), rot=(-14, 0, 0), pivot=(0, 30, -4.5))
    for s in (-1, 1):
        p.box(H, (s * 5.1 - .5, 24.4, -5), (1, 4, 5), plate(1, 4, 5), rot=(0, 0, s * 5), pivot=(s * 5, 28, 0))
        p.box(H, (s * 5.2 - .5, 26.8, -1.2), (1, 4, 4), "g", rot=(45, 0, 0), pivot=(s * 5.2, 28.8, .8))
    # ---- chest: barrel plate with a hole, the lamp behind a cog-shaped cage
    chest = ["bbbbbbbbbb", "bbb....bbb", "bb......bb", "bb......bb", "bb......bb", "bbb....bbb", "gbbbbbbbbg", "gggggggggg"]
    p.box(B, (-5, 15.6, -4.6), (10, 8, 2), {**plate(10, 8, 2), "front": chest})
    p.box(B, (-2.5, 17, -4.4), (5, 5, 1), {"front": ["aaaaa"] * 5}, lift=0)
    for y, r in enumerate(("12221", "23432", "24442", "23432", "12221")):                    # the lamp: hot heart, darker rim
        for x, l in enumerate(r): u, v = p.cubes[B][-1]["uv"]; p.img.putpixel((u + 1 + x, v + 1 + y), (*p.mats["a"][int(l)], 255))
    p.box(B, (-3.5, 16, -5.6), (7, 7, 1), ringart(7, 1)); p.again(B, (0, 0, 45), (0, 19.5, -5), (0, 0, -.12))
    # gorget: a turned plate, so the head sits deep between the shoulders
    p.box(B, (-4.5, 23, -4.4), (9, 3, 1), plate(9, 3, 1, "b", "g", trim="top"), rot=(16, 0, 0), pivot=(0, 23, -4))
    # belt and buckle cog
    p.box(B, (-4.5, 12.6, -2.9), (9, 2, 6), plate(9, 2, 6, "d", "g")); p.box(B, (-1.5, 12, -3.8), (3, 3, 1), "g"); p.again(B, (0, 0, 45), (0, 13.5, -3.3), (0, 0, -.1))
    # boiler
    p.box(B, (-4, 14.5, 2.4), (8, 9, 5), plate(8, 9, 5, "d", "g", trim="topbottom"))
    # ---- the great wheel: eight rim pieces, four bars that are spokes and teeth in one; it turns
    W, wc = "turn_wheel", (0, 24, 8.5)
    p.box(W, (-4, 31.2, 7.5), (8, 2, 2), plate(8, 2, 2, "g", "b"), rot=(0, 0, 0), pivot=wc)
    for k in range(1, 8): p.again(W, (0, 0, 45 * k), wc)
    bar = {f: ["g" * n] * 4 + ["d" * n] * 16 + ["g" * n] * 4 for f, n in (("front", 2), ("back", 2), ("left", 1), ("right", 1))}
    p.box(W, (-1, 12, 8), (2, 24, 1), {**bar, "top": ["gg"], "bottom": ["gg"]}, rot=(0, 0, 22.5), pivot=wc)
    for k in range(1, 4): p.again(W, (0, 0, 22.5 + 45 * k), wc)
    # ---- the winding key: stem and a two-eyed bow; it turns the other way
    K, kc = "turn_key", (0, 24, 11)
    p.box(K, (-1, 23, 7), (2, 2, 7), "d", rot=(0, 0, 0), pivot=kc); eye = {**ringart(6, 2, "b"), **{f: ["gggggg", "gbbbbg", "gb..bg", "gb..bg", "gbbbbg", "gggggg"] for f in ("front", "back")}}
    p.box(K, (.4, 21, 13), (6, 6, 1), eye, rot=(0, 0, 0), pivot=kc); p.again(K, (0, 0, 180), kc)
    # ---- the sash: crimson and cream, tied on the left hip (one side only)
    hem = lambda m, w, h: {f: [m * w] * (h - 3) + ["g" * w, m * w, "".join(m if x % 2 == 0 else "." for x in range(w))] for f in ("front", "back")} | {"left": [m] * (h - 1) + ["."], "right": [m] * (h - 1) + ["."], "top": [m * w]}
    p.box("sway_sash_front", (-4.6, 3.4, -4.9), (4, 10, 1), hem("c", 4, 10), rot=(5, 0, -5), pivot=(-2.5, 13, -4.4), lift=0); p.box("sway_sash_front", (-1, 5, -5.05), (4, 8, 1), hem("w", 4, 8), rot=(5, 0, 6), pivot=(0, 13, -4.4))
    p.box("sway_sash_side", (4.9, 2.2, -2.2), (1, 11, 5), {"left": ["ccccc"] * 8 + ["ggggg", "ccccc", "c.c.c"], "right": ["ccccc"] * 8 + ["ggggg", "ccccc", "c.c.c"], "front": ["c"] * 10 + ["."], "back": ["c"] * 10 + ["."], "top": ["c"] * 5}, rot=(0, 0, 12), pivot=(5, 13, 0))
    p.box("sway_sash_back", (-4, 3, 2.6), (8, 10, 1), hem("c", 8, 10), rot=(-9, 0, 0), pivot=(0, 13, 3))
    return p.write("clockwork_parts")

def armour():
    p = Pieces(); R, L = "armorRightArm", "armorLeftArm"
    def shoulder(b, s, w, stack):
        x = s * 4.3 if s > 0 else -4.3 - w
        p.box(b, (x, 20.4, -4.5), (w, 5, 9), plate(w, 5, 9), rot=(0, 0, -s * 8), pivot=(s * 5, 21, 0), mirror=False)
        p.box(b, (x + .8, 25.2, -3.5), (w - 2, 2, 7), plate(w - 2, 2, 7, "b", "g"), rot=(0, 0, -s * 8), pivot=(s * 5, 21, 0), mirror=False)
        p.box(b, (s * 9.2 - 1.5, 26.4, -3.5), (3, stack, 3), plate(3, stack, 3, "d", "g", trim="top"), rot=(0, 0, -s * 8), pivot=(s * 5, 21, 0), mirror=False)
        p.box(b, (s * 9.2 - 2, 26.4 + stack, -4), (4, 1, 4), {**{f: ["gggg"] for f in ("front", "back", "left", "right")}, "top": ["gggg", "gddg", "gddg", "gggg"], "bottom": ["dddd"] * 4}, rot=(0, 0, -s * 8), pivot=(s * 5, 21, 0), mirror=False)
        p.box(b, (s * 8.2 - 2, 21, -5.3), (4, 4, 1), {"front": ["gggg", "gddg", "gddg", "gggg"], **{f: ["g"] * 4 for f in ("left", "right")}, "top": ["gggg"], "bottom": ["gggg"]}, rot=(0, 0, 0), pivot=(s * 8.2, 23, -5), mirror=False)
        p.again(b, (0, 0, 45), (s * 8.2, 23, -5), (0, 0, -.1))
    shoulder(R, -1, 9, 5); shoulder(L, 1, 7, 3)
    # right: the great piston fist. left: a plain gauntlet, the shield covers it
    p.box(R, (-10.2, 13.4, -3.5), (7, 5, 7), plate(7, 5, 7, "b", "g", trim="topbottom"), mirror=False)
    p.box(R, (-10, 9, -4), (6, 4, 7), {**plate(6, 4, 7, "d", "d"), "front": ["dddddd", "dbdbdb", "dbdbdb", "dddddd"]}, mirror=False)
    p.box(R, (-10.4, 10.6, -4.8), (7, 2, 2), {**plate(7, 2, 2, "g", "g"), "front": ["ggdggdg"[:7], "ggdggdg"]}, mirror=False)
    p.box(L, (3.7, 13, -3), (6, 5, 6), plate(6, 5, 6, "b", "g", trim="topbottom"), mirror=False)
    # legs: turned thigh plate, knee cog, flared greave, toe cap
    p.box("armorRightLeg", (-5, 7.6, -3.3), (5, 4, 1), plate(5, 4, 1), rot=(-7, 6, 0), pivot=(-2.5, 11.6, -3))
    p.box("armorRightLeg", (-3.9, 5, -4), (3, 3, 1), "g", rot=(0, 0, 45), pivot=(-2.4, 6.5, -3.5))
    p.box("armorRightBoot", (-5, 1.6, -3), (6 - 1, 4, 6), plate(5, 4, 6, "b", "g", trim="top"))
    p.box("armorRightBoot", (-5.2, 0, -4.4), (5, 2, 7), plate(5, 2, 7, "d", "g", trim="top"))
    return p.write("clockwork_armour")

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); n = body() + armour(); print("cubes on top of the skin:", n); assert n <= 60, "SSSR budget is 60 cubes"
