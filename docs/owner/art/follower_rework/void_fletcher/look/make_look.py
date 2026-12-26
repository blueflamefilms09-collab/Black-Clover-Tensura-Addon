"""Void Fletcher, new look (PREVIEW, not in the mod). Script-made (rule 15 fallback): npc_skin_guide/tools/skin_kit.py, not Blender, not Blockbench.
  python3 -B make_look.py     -> void_fletcher.png (skin), _parts / _armour .geo.json + .png + _glow.png, and *_flat.geo.json (the same cubes on the bones today's loader reads)
The model faces -z, her right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (DESIGN.md)."""
import json, math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from PIL import Image
from skin_kit import Skin, Armour, ramp
from skin_render import rot as turn
from heads import paint_head

GLOWS = ["#7a2fd0", "#a14df0", "#cc84ff", "#e8c2ff", "#fff4ff"]
# s = the skin tone of today's skin, its own five colours; j = the darker lilac of the hair's lower ends and gaps
MATS = {"s": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "h": ramp("#e8e2fb", 1.0), "j": ramp("#a596cf", 1.1), "w": ramp("#fdfaff", .5), "q": ramp("#cbbfec", 1.0), "k": ramp("#3b2b66", 1.25), "v": ramp("#7438bd", 1.1), "g": ramp("#d8a850", .8), "d": ramp("#221b33", 1.3), "p": ramp("#8f86ad", 1.1), "x": GLOWS}
solid = lambda w, h, m: [m * w] * h

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "charlotte", "#7a2fd0", "#cc84ff", "#4b3f6b", "#b5afc9")
    for o in (False, True): s.px("head", "front", 5, 2, ("h", 2), over=o)          # the template's one bare pixel above the brow
    for x in (4, 5, 6): s.px("head", "front", x, 3, ("j", 0) if x > 4 else ("s", 1)); s.px("head", "front", x, 3, None, over=True)
    for x in (1, 2, 5, 6): s.px("head", "front", x, 3, ("k", 0))                       # one dark lash line over each eye, and a light in each iris
    for x in (1, 6): s.px("head", "front", x, 4, ("h", 4))
    for y in (3, 4, 5): [s.px("head", "front", x, y, None, over=True) for x in range(1, 7)]
    s.strip("body", ["ssss|ssssssss|ssss|kkkkkkkk", "kkss|kssssssk|sskk|kkkkkkkk", "kkkk|kkssssk" + "k|kkkk|kkkkkkkk"] + ["dddd|ddkggkdd|dddd|dddddddd", "dddd|ddkddkdd|dddd|dddddddd"] * 3 + ["dddd|dddddddd|dddd|dddddddd", "gggg|gggggggg|gggg|gggggggg", "kkkk|kkkkkkkk|kkkk|kkkkkkkk"], seed=4)
    s.cap("body", "top", ["kkkkkkkk"] * 2 + ["ssssssss"] * 2); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    s.strip("body", ["....|........|....|........", "....|g......g|....|........", "....|.g....g.|....|........", "....|..g..g..|....|........"] + ["....|........|....|........"] * 8, over=True, seed=9)
    N = "....|...|....|..."; S = "ssss|sss|ssss|sss"; D = "dddd|ddd|dddd|ddd"
    # her bow arm (right) is bare with two straps; the other wears a black sleeve. The last three rows of both are the bare hand
    s.strip("arm_r", [S, S, D, S, D, S, D, D, D, S, S, S], seed=5, mirror=False); s.strip("arm_l", ["kkkk|kkk|kkkk|kkk"] * 5 + [D] * 4 + [S] * 3, seed=6)
    for a in ("arm_r", "arm_l"):                                                    # finger lines, and the shadow of the cuff
        for f, w in (("front", 3), ("right", 4), ("left", 4), ("back", 3)):
            for x in range(w): s.px(a, f, x, 9, ("s", 1)); s.px(a, f, x, 11, ("s", 1 if x % 2 else 2)); s.px(a, f, x, 10, ("s", 2 if x % 2 else 3))
    for a, t in (("arm_r", "s"), ("arm_l", "k")): s.cap(a, "top", [t * 3] * 4, mirror=False); s.cap(a, "bottom", ["sss"] * 4, mirror=False)
    s.strip("arm_l", ["vvvv|vvv|vvvv|vvv", "....|v.v|....|v.v"] + [N] * 10, over=True, seed=3)
    F = "ssss|ssss|ssss|ssss"; B = "dddd|dddd|dddd|dddd"
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk", F, F] + [B] * 9, seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["dddd"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 3 + ["kkkk|kkkk|kkkk|kkkk"] + [M] * 8, over=True, seed=12)      # one quiet cuff where the boot ends
    s.save(os.path.join(HERE, "void_fletcher.png"))
    g = Image.new("RGBA", (64, 64))                                          # eyes only: the game would need a skin glow pass, the sheet does not show it
    for x, y in ((13, 12), (13, 13), (10, 12), (10, 13)): g.putpixel((x, y), s.img.getpixel((x, y)))
    g.save(os.path.join(HERE, "void_fletcher_glow.png")); return s

# ------------------------------------------------------------------ cubes
class Kit(Armour):
    def __init__(self, bones):
        """bones: {name: (parent or None, pivot, bone of today's loader)}"""
        super().__init__(MATS, 128); self.PIV = {b: (None, p[1]) for b, p in bones.items()}; self.bones = bones; self.cubes = {b: [] for b in bones}
    def cloth(self, bone, o, w, h, out, inn, **k):
        """1 thick, two sided: out = rows seen from behind / outside, inn = rows seen from the front / inside"""
        self.box(bone, o, [w, h, 1], {"back": out, "front": inn, "left": [r[-1] for r in out], "right": [r[0] for r in out], "top": [out[0].replace(".", "k")]}, **k)
    def write(self, stem):
        geo = lambda bones: {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + stem, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": bones}]}
        full = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv, _) in self.bones.items()]
        flat = {}
        for b, (_, _, to) in self.bones.items(): flat.setdefault(to, []).extend(self.cubes[b])
        root = {b: pv for b, (p, pv, to) in self.bones.items() if b == to}
        for name, bones in ((stem, full), (stem + "_flat", [{"name": b, "pivot": list(root[b]), "cubes": c} for b, c in flat.items()])): json.dump(geo(bones), open(os.path.join(HERE, name + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(HERE, stem + ".png")); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in GLOWS}
        g = Image.new("RGBA", (128, 128)); n = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y))
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(os.path.join(HERE, stem + "_glow.png")); full_px = sum(self.img.getchannel("A").point(bool).histogram()[1:]); return sum(map(len, self.cubes.values())), n, full_px

def rag(rows, cut):
    """tears the hem: cut = how many pixels are missing at the bottom of each column"""
    h = len(rows); return ["".join("." if y >= h - cut[x % len(cut)] else c for x, c in enumerate(r)) for y, r in enumerate(rows)]
def hem(rows, m="g"):
    """a one pixel border at the torn lower edge"""
    h = len(rows); return ["".join(m if c != "." and (y == h - 1 or rows[y + 1][x] == ".") else c for x, c in enumerate(r)) for y, r in enumerate(rows)]
def stars(rows, at):
    rows = [list(r) for r in rows]
    for x, y in at:
        if rows[y][x] != ".": rows[y][x] = "x"
    return ["".join(r) for r in rows]

def chain(a, bone, at, segs, seed, tip="h", root="h"):
    """a hanging strand of 2 or 3 boxes, each turned a little more: segs = (width, length, depth, degrees back, degrees to her right). A box starts one unit inside the one above it."""
    p = np.array(at, float); n = len(segs)
    for i, (w, l, d, back, out) in enumerate(segs):
        r = [back, 0, out]; m = ["hhj", "hjj", "jjj"][i + 3 - n] if tip == "j" else tip * 3
        def rows(q, side):
            out = [m[min(2, y * 3 // l)] * q for y in range(l)]; out = out if side or q < 3 or tip == "k" else [r[0] + "j" + r[2:] for r in out]
            return out[:-1] + ["g" * q] if tip == "k" and i == n - 1 else out
        a.box(bone, [p[0] - w / 2, p[1] - l, p[2] - d / 2], [w, l, d], {f: rows(w, 0) for f in ("front", "back")} | {f: rows(d, 1) for f in ("left", "right")} | {"top": [m[0] * w] * d, "bottom": [("g" if tip == "k" and i == n - 1 else m[2]) * w] * d}, 0, r, list(map(float, p)), seed=seed + i, lift=-1 if tip == "k" else 0)
        p = p + turn(r) @ np.array([0, -(l - 1.), 0])
    return p

def lock(a, bone, at, segs, seed, light):
    """a strand of 1 to 4 boxes, each turned a little more, darker towards its end, with a band of light `light` pixels below the root: segs = (width, length, depth, degrees back, degrees to her right as chain())"""
    p = np.array(at, float); L = sum(s[1] - 1 for s in segs); run = 0
    for i, (w, l, d, back, out) in enumerate(segs):
        r = [back, 0, out]; c = [("w" if light <= run + y < light + (2 if L > 6 else 1) else "h" if (run + y) / L < .5 else "q" if (run + y) / L < .8 else "j") for y in range(l)]
        front = [m * w if w < 2 else (m * (w - 1) + ("h" if m == "w" else "q" if m == "h" else "j")) for y, m in enumerate(c)]
        a.box(bone, [p[0] - w / 2, p[1] - l, p[2] - d / 2], [w, l, d], {"front": front, "back": front} | {f: [m * d for m in c] for f in ("left", "right")} | {"top": [c[0] * w] * d, "bottom": [c[-1] * w] * d}, .05 * (i % 2), r, list(map(float, p)), seed=seed + i)
        p = p + turn(r) @ np.array([0, -(l - 1.), 0]); run += l - 1
    return p

def parts():
    HP, BP = (0, 24, 0), (0, 24, 0)
    a = Kit({"x_head": (None, HP, "x_head"), "sway_peak": ("x_head", (-1, 33, 4), "x_head"), "sway_hair_r": ("x_head", (-4.4, 25, 3), "x_head"), "sway_lock_l": ("x_head", (3.6, 27, -4.6), "x_head"), "sway_lock_r": ("x_head", (-3.6, 27, -4.6), "x_head"),
             "x_body": (None, BP, "x_body"), **{f"float_arrow_{i}": ("x_body", (2, 19, 8), "x_body") for i in range(4)}})
    H = "x_head"
    # hood: black outside, a violet star lining one shell inside it. Two side cloths run on from its walls and lean back to the jaw, two roof cloths lie over the whole hood and slope down into the brim;
    # the gold is only their one pixel front edge
    a.box(H, [-4, 24, -4], [8, 8, 8], {f: ["kkkkkkkk"] * 8 for f in ("right", "left", "back", "top")}, 1.35, seed=3)
    a.box(H, [-4, 24, -4], [8, 8, 8], {"right": stars(["vvvvvvvv"] * 8, [(6, 2), (5, 5)]), "left": stars(["vvvvvvvv"] * 8, [(1, 3), (2, 6)]), "top": ["vvvvvvvv"] * 8}, 1.05, seed=5)
    for sx in (-1, 1):
        o, n = ("right", "left") if sx < 0 else ("left", "right"); px = 5.3 * sx
        a.box(H, [px - .5, 23, -7.4], [1, 11, 4], {o: ["kkkg" if o == "right" else "gkkk"] * 11, n: ["gvvv" if n == "left" else "vvvg"] * 11, "front": ["g"] * 11, "back": ["k"] * 11, "top": ["g"] + ["k"] * 3, "bottom": ["g"] + ["k"] * 3}, -.2, [13, 0, -4.5 * sx], [px, 33.4, -5], seed=4)
        a.box(H, [-.15 if sx > 0 else -5.85, 35, -7.7], [6, 1, 13], {"front": ["g" * 6], "back": ["k" * 6], "top": ["k" * 6] * 12 + ["g" * 6], "bottom": ["v" * 6] * 13, "left": ["g" + "k" * 12], "right": ["k" * 12 + "g"]}, -.15, [3, 0, 24 * sx], [0, 35.6, -7], seed=6)
    a.box(H, [-1.5, 33.1, -8.6], [3, 3, 2], {f: ["ggg", "gxg", "ggg"] for f in ("front", "back")} | {f: ["gg"] * 3 for f in ("left", "right")} | {"top": ["ggg"] * 2, "bottom": ["ggg"] * 2}, -.35, [0, 0, 45], [0, 34.6, -7], seed=8)
    # the hood's point: a narrowing tail in the hood's own cloth, off centre to her right, one gold pixel at its end
    e = chain(a, "sway_peak", (-.4, 34.2, 3.2), ((6, 5, 3, 66, 3), (3, 5, 2, 28, 14), (2, 4, 1, 8, 24)), 7, "k")
    # hair (v2): parted a little to her right, both eyes free. Strands fan out of the parting in two layers and end above the brows; the outer ones run on past the eyes. A band of light lies across them
    for x, dep, w, l, out, lean, i in ((-3.5, -4.7, 2, 5, -7, -3, 0), (3.5, -4.7, 2, 5, 9, -3, 1), (-1.9, -4.9, 2, 5, -20, -5, 2), (2.0, -4.9, 2, 5, 22, -5, 3), (.4, -5.1, 2, 5, 16, -6, 4), (-.9, -5.3, 2, 4, -28, -7, 5)):
        lock(a, H, (x, 33.6, dep), ((w, l, 1, lean, out),), 40 + 3 * i, light=1)
    # two layers of locks frame the face inside the hood: a broad one that swings in over the collar, a thin one before it
    for sx, bone in ((1, "sway_lock_l"), (-1, "sway_lock_r")):
        lock(a, bone, (4.5 * sx, 32.4, -4.9), ((1, 6, 2, -2, 0), (1, 5, 2, 0, 3 * sx), (2, 6, 1, 7, -7 * sx), (2, 4, 1, 5, 5 * sx), (1, 4, 1, -2, -13 * sx)), 60 + sx, light=2)
        lock(a, bone, (3.7 * sx, 33.0, -5.6), ((1, 4, 1, -4, 9 * sx), (1, 5, 1, 0, 9 * sx), (1, 4, 1, 3, -14 * sx)), 70 + sx, light=2)
    # the stream out of the hood on her right, fuller than before: three strands of different length
    lock(a, "sway_hair_r", (-3.9, 25, 2.7), ((3, 7, 2, 25, 17), (2, 7, 2, 22, 29), (1, 5, 1, 4, 10)), 18, light=2); lock(a, "sway_hair_r", (-3.6, 24.6, 3.6), ((2, 8, 2, 30, 24), (1, 7, 1, 14, 38)), 22, light=3); lock(a, "sway_hair_r", (-4.4, 25.4, 1.6), ((2, 6, 1, 14, 24), (1, 6, 1, 20, 14)), 26, light=2)
    # the quiver of today's look, kept: lilac and black, slung across the back, with its three gold arrows; four dark-star arrows float up out of it in a fan over her left shoulder
    q = dict(rot=[0, 0, 47], pivot=[2, 19, 8])
    a.box("x_body", [.5, 8.6, 6.9], [3, 12, 2], {f: ["ggg"] + ["pdp"] * 9 + ["ppp", "ggg"] for f in ("front", "back")} | {f: ["gg"] + ["pp"] * 10 + ["gg"] for f in ("left", "right")} | {"top": ["ddd"] * 2, "bottom": ["ggg"] * 2}, 0, seed=41, **q)
    a.box("x_body", [.5, 20.6, 7.4], [3, 3, 1], {"front": ["..g", ".gg", "ggg"], "back": ["g..", "gg.", "ggg"], "left": ["g"] * 3, "right": [".", ".", "g"], "top": ["g.g"]}, 0, seed=42, **q)
    for i, (deg, r) in enumerate(FAN):
        b, o = f"float_arrow_{i}", (2, 19, 8 + 1.2 * (i % 2)); x, y, z = o; k = dict(rot=[0, 0, deg], pivot=list(o))
        a.box(b, [x - .5, y + r + 2, z - .5], [1, 9, 1], {f: ["d", "v", "d", "d", "d", "d", "d", "v", "g"] for f in ("front", "back", "left", "right")}, 0, seed=20 + i, **k)
        a.box(b, [x - 2.5, y + r + 9.6, z - .5], [5, 6, 1], {f: ["..x..", "..x..", ".xdx.", "xdddx", ".gdg.", "..g.."] for f in ("front", "back")} | {"left": [".", ".", ".", "x", ".", "."], "right": [".", ".", ".", "x", ".", "."], "top": ["..x.."]}, 0, **k)
        a.box(b, [x - 1.5, y + r, z - .5], [3, 4, 1], {f: ["v.v", "vvv", "vdv", "g.g"] for f in ("front", "back")} | {f: ["v", "v", "v", "g"] for f in ("left", "right")}, .05, seed=30 + i, **k)
    return a.write("void_fletcher_parts")
FAN = ((14, 4), (36, 4), (58, 2), (84, .4))

def armour():
    a = Kit({"armorBody": (None, (0, 24, 0), "armorBody"), **{f"sway_cloak_{i}": ("armorBody", (0, 23, 3), "armorBody") for i in range(4)}, "sway_skirt": ("armorBody", (0, 13, 0), "armorBody"),
             "armorRightArm": (None, (-5, 22, 0), "armorRightArm"), "armorLeftArm": (None, (5, 22, 0), "armorLeftArm"), "sway_drape": ("armorLeftArm", (7, 20, 0), "armorLeftArm"),
             "armorRightLeg": (None, (-2, 12, 0), "armorRightLeg"), "armorLeftLeg": (None, (2, 12, 0), "armorLeftLeg"), "sway_chain": ("armorRightLeg", (-3.4, 12, -4), "armorRightLeg"), "armorRightBoot": (None, (-2, 12, 0), "armorRightBoot"), "armorLeftBoot": (None, (2, 12, 0), "armorLeftBoot")})
    B = "armorBody"; four = lambda r, f, l, b, **k: {"right": r, "front": f, "left": l, "back": b, **k}
    # mantle, gold collar with the star clasp, corset as a second shell, belt
    a.box(B, [-4, 21, -2], [8, 3, 4], four(["kkkk", "kkkk", "gggg"], ["kk....kk", "kkk..kkk", "gk....kg"], ["kkkk", "kkkk", "gggg"], ["kkkkkkkk"] * 2 + ["gggggggg"], top=["kkkkkkkk"] * 3 + ["kk....kk"]), .8, seed=2)
    a.box(B, [-4, 14, -2], [8, 6, 4], four(["dkkd", "dkkd", "dkkd", "dkkd", "dkkd", "gggg"], ["d.dggd.d", "dd.dd.dd", "kddggddk", "kddddddk", "kkdggdkk", "gggggggg"], ["dkkd"] * 5 + ["gggg"], ["dddddddd"] * 5 + ["gggggggg"]), .4, seed=3)
    a.box(B, [-4, 12, -2], [8, 2, 4], four(["vvvv"] * 2, ["vvgppgvv"] * 2, ["vvvv"] * 2, ["vvvvvvvv"] * 2), .75, seed=4)
    a.box(B, [-1.5, 20.2, -3.9], [3, 3, 1], {f: ["ggg", "gxg", "ggg"] for f in ("front", "back")} | {f: ["g"] * 3 for f in ("left", "right")} | {"top": ["ggg"], "bottom": ["ggg"]}, -.2, [0, 0, 45], [0, 21.7, -3.4], seed=5)
    # cloak: four torn panels, black outside with a gold hem, night sky inside, each at its own angle and length; its left edge stays behind the shoulder
    for i, (x, w, h, cut, rot, st) in enumerate(((-6.4, 5, 17, (3, 1, 0, 2, 4), (13, 0, 12), ((1, 4), (3, 9), (2, 13))), (-3.6, 4, 20, (2, 0, 1, 3), (8, 0, 3), ((2, 6), (1, 12))), (-.2, 4, 21, (1, 3, 0, 2), (10, 0, -3), ((1, 5), (2, 14))), (1.2, 5, 18, (4, 2, 0, 1, 3), (16, 0, -9), ((3, 5), (1, 10), (2, 14))))):
        out = stars(hem(rag(solid(w, h, "k"), cut)), [(w - 1 - x, y - 1) for x, y in st]); inn = stars(hem(rag(solid(w, h, "v"), cut)), st)
        a.cloth(f"sway_cloak_{i}", [x, 23.4 - h, 2.6 + .5 * (i % 2)], w, h, out, inn, rot=list(rot), pivot=[0, 23.4, 3], seed=10 + i)
    # skirt: two violet front panels that ride on the legs, so no thigh comes through; one gold line along the lower edge; a black tail behind
    for b, x, y, w, h, rot in (("armorRightLeg", -4.7, 7.6, 5, 5, (-7, 0, 5)), ("armorLeftLeg", -.2, 6, 5, 7, (-7, 0, -4))):
        rows = solid(w, h - 1, "v") + ["g" * w]; a.box(b, [x, y, -3.6], [w, h, 1], {"front": rows, "back": rows, "left": ["v"] * (h - 1) + ["g"], "right": ["v"] * (h - 1) + ["g"], "bottom": ["g" * w]}, 0, list(rot), [x + w / 2, 12.6, -3.1], seed=20 + h)
    rows = rag(solid(8, 6, "k"), (1, 2, 0, 1, 3, 0, 1, 2)); a.cloth("sway_skirt", [-4.2, 6, 2.3], 8, 6, rows, rows, rot=[8, 0, 0], pivot=[-.2, 12.6, 2.8], seed=28)
    # the star chain: a solid strip that lies on the right skirt panel and moves with it
    r, p = [-7, 0, 5], [-2.2, 12.6, -3.1]
    a.box("sway_chain", [-4.1, 9.4, -4.1], [1, 3, 1], {f: ["g", "d", "g"] for f in ("front", "back", "left", "right")}, -.1, r, p, seed=26)
    a.box("sway_chain", [-5.1, 7.1, -5.05], [3, 3, 1], {f: ["ggg", "gxg", "ggg"] for f in ("front", "back")} | {f: ["g"] * 3 for f in ("left", "right")} | {"top": ["ggg"], "bottom": ["ggg"]}, -.35, [-7, 0, 50], [-3.6, 8.6, -4.5], seed=27)
    # both bracers end above the hand (3 pixels of it stay free); the fin of the right one points back to the elbow, away from the bow; shoulder pad as large as today's, the drape starts under it
    R, L = "armorRightArm", "armorLeftArm"; br = ["gggg", "gppg", "gvvg", "gppg", "gggg"]; bf = ["ggg", "gpg", "gvg", "gpg", "ggg"]
    a.box(R, [-7, 15.6, -2], [3, 5, 4], four(br, bf, br, bf, top=["ggg"] * 4, bottom=["ddd"] * 4), .4, mirror=False, seed=30)
    a.box(R, [-6, 17.6, 2.2], [1, 6, 3], {"left": ["..g", ".gg", ".gg", "ggg", "gg.", "g.."], "right": ["g..", "gg.", "gg.", "ggg", ".gg", "..g"], "front": ["g"] * 6, "back": ["g"] * 6}, 0, [-6, 0, 0], [-5.5, 17.6, 2.2], mirror=False, seed=33)
    a.box(L, [4, 15.6, -2], [3, 5, 4], four(br, bf, br, bf, top=["ggg"] * 4, bottom=["ddd"] * 4), .4, seed=31)
    pad = lambda w: ["v" * w, "v" + "d" * (w - 2) + "v", "v" + "d" * (w - 2) + "v", "v" * w]
    a.box(L, [3.7, 20.4, -3.5], [6, 4, 7], four(pad(7), ["vvvvvv", "vvdddv", "vvdvdv", "vvvvvv"], pad(7), pad(6), top=["vvvvvv"] + ["vvdddv"] * 5 + ["vvvvvv"], bottom=["gggggg"] * 7), .1, [0, 0, -8], [5, 24, 0], seed=32)
    a.box(L, [7.6, 23.6, -1.5], [1, 4, 3], {f: ["gg.", "ggg", "ggg", "ggg"] if f == "left" else [".gg", "ggg", "ggg", "ggg"] for f in ("left", "right")} | {f: ["g"] * 4 for f in ("front", "back")} | {"top": ["g"] * 3}, 0, [0, 0, -20], [7.6, 23.6, 0], seed=34)
    dr = hem(rag(solid(5, 8, "k"), (3, 1, 0, 2, 1))); a.box("sway_drape", [7.6, 12, -2.5], [1, 8, 5], {"left": dr, "right": stars(hem(rag(solid(5, 8, "v"), (1, 2, 0, 1, 3))), ((2, 4), (3, 2))), "front": ["k"] * 6 + ["g", "."], "back": ["k"] * 6 + [".", "."]}, 0, [0, 0, -9], [8, 20, 0], seed=33)
    # thigh-high boots, top to bottom: one lilac plate with its black window, one violet band, one gold frame, black sole; the toe cap is part of the boot
    bt = lambda m: ["pppp", m, m, "pppp", "vvvv", "gggg", "gddg", "dddd"]
    a.box("armorRightBoot", [-3.9, 0, -2], [4, 8, 4], four(bt("pddp"), bt("pddp"), bt("dddd"), bt("pddp"), bottom=["dddd"] * 4, top=["dddd"] * 4), .4, seed=40)
    a.box("armorRightBoot", [-3.4, 0, -3.4], [3, 2, 2], {"front": ["ddd", "ggg"], "left": ["dd", "gg"], "right": ["dd", "gg"], "top": ["ddd"] * 2, "bottom": ["ddd"] * 2}, .1, seed=44)
    return a.write("void_fletcher_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes", p[0], "+", q[0], "=", p[0] + q[0], " glow pixels", p[1] + q[1], "of", p[2] + q[2]); assert p[0] + q[0] <= 80, "80 cubes"
