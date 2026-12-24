"""Void Fletcher, new look (PREVIEW, not in the mod). Script-made (rule 15 fallback): npc_skin_guide/tools/skin_kit.py, not Blender, not Blockbench.
  python3 -B make_look.py     -> void_fletcher.png (skin), _parts / _armour .geo.json + .png + _glow.png, and *_flat.geo.json (the same cubes on the bones today's loader reads)
The model faces -z, her right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (DESIGN.md)."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from PIL import Image
from skin_kit import Skin, Armour, ramp
from heads import paint_head

GLOWS = ["#7a2fd0", "#a14df0", "#cc84ff", "#e8c2ff", "#fff4ff"]
MATS = {"s": ramp("#f7e0d6", .7), "h": ramp("#d2ccec", 1.35), "k": ramp("#3b2b66", 1.25), "v": ramp("#7438bd", 1.1), "g": ramp("#d8a850", .8), "d": ramp("#221b33", 1.3), "p": ramp("#8f86ad", 1.1), "x": GLOWS}
solid = lambda w, h, m: [m * w] * h

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "charlotte", "#7a2fd0", "#cc84ff", "#4b3f6b", "#b5afc9")
    s.strip("body", ["ssss|ssssssss|ssss|kkkkkkkk", "kkss|kssssssk|sskk|kkkkkkkk", "kkkk|kkssssk" + "k|kkkk|kkkkkkkk"] + ["dddd|ddkggkdd|dddd|dddddddd", "dddd|ddkddkdd|dddd|dddddddd"] * 3 + ["dddd|dddddddd|dddd|dddddddd", "gggg|gggggggg|gggg|gggggggg", "kkkk|kkkkkkkk|kkkk|kkkkkkkk"], seed=4)
    s.cap("body", "top", ["kkkkkkkk"] * 2 + ["ssssssss"] * 2); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    s.strip("body", ["....|........|....|........", "....|g......g|....|........", "....|.g....g.|....|........", "....|..g..g..|....|........"] + ["....|........|....|........"] * 8, over=True, seed=9)
    N = "....|...|....|..."
    # her bow arm (right) is bare with two straps; the other wears a black sleeve
    s.strip("arm_r", ["ssss|sss|ssss|sss", "ssss|sss|ssss|sss", "dddd|ddd|dddd|ddd", "ssss|sss|ssss|sss", "dddd|ddd|dddd|ddd", "ssss|sss|ssss|sss"] + ["dddd|ddd|dddd|ddd"] * 5 + ["ssss|sss|ssss|sss"], seed=5, mirror=False)
    s.strip("arm_l", ["kkkk|kkk|kkkk|kkk"] * 5 + ["dddd|ddd|dddd|ddd"] * 6 + ["ssss|sss|ssss|sss"], seed=6)
    for a, t in (("arm_r", "s"), ("arm_l", "k")): s.cap(a, "top", [t * 3] * 4, mirror=False); s.cap(a, "bottom", ["sss"] * 4, mirror=False)
    s.strip("arm_l", ["vvvv|vvv|vvvv|vvv", "....|v.v|....|v.v"] + [N] * 10, over=True, seed=3)
    F = "ssss|ssss|ssss|ssss"; B = "dddd|dddd|dddd|dddd"
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk", F, F, "dddd|dgdd|dddd|dddd"] + [B] * 8, seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["dddd"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M, M, "d..d|...d|d..d|d..."] + [M] + ["kkkk|kkkk|kkkk|kkkk", "k..k|k..k|k..k|k..k"] + [M] * 6, over=True, seed=12)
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

def parts():
    HP, BP = (0, 24, 0), (0, 24, 0)
    a = Kit({"x_head": (None, HP, "x_head"), "sway_peak": ("x_head", (0, 33, 4), "x_head"), "sway_hair_r": ("x_head", (-4.5, 27, 2), "x_head"), "sway_lock_l": ("x_head", (4.6, 28, -4), "x_head"), "sway_lock_r": ("x_head", (-4.6, 28, -4), "x_head"),
             "x_body": (None, BP, "x_body"), **{f"float_arrow_{i}": ("x_body", (2, 19, 8), "x_body") for i in range(4)}})
    H = "x_head"
    # hood: black outside, a violet star lining one shell inside it, a gold-edged cowl that stands forward, a long point that falls back
    side = lambda e: [e + "kkkkkkk" if e else "k" * 8] * 8
    a.box(H, [-4, 24, -4], [8, 8, 8], {"right": ["kkkkkkkk"] * 7 + ["kkkkkkkk"], "left": ["kkkkkkkk"] * 8, "back": ["kkkkkkkk"] * 8, "top": ["kkkkkkkk"] * 8}, 1.35, seed=3)
    a.box(H, [-4, 24, -4], [8, 8, 8], {"right": stars(["vvvvvvvv"] * 8, [(6, 2), (5, 5)]), "left": stars(["vvvvvvvv"] * 8, [(1, 3), (2, 6)]), "top": ["vvvvvvvv"] * 8}, 1.05, seed=5)
    for sx in (-1, 1):                                                       # the cowl: a pointed arch of two posts and two roof plates, gold only on the front edge
        o, n = ("right", "left") if sx < 0 else ("left", "right"); px = 5.6 * sx
        a.box(H, [px - .5, 24, -6.6], [1, 8, 3], {o: ["kkg" if o == "right" else "gkk"] * 8, n: ["gvv" if n == "left" else "vvg"] * 8, "front": ["g"] * 8, "back": ["k"] * 8, "bottom": ["g"] + ["k"] * 2}, 0, [0, 0, -4 * sx], [px, 32, -5], seed=4)
        a.box(H, [px - .5 if sx < 0 else px - 6.5, 31.6, -6.8], [7, 1, 4], {"front": ["g" * 7], "back": ["k" * 7], "top": ["k" * 7] * 3 + ["g" * 7], "bottom": ["v" * 7] * 4, "left": ["gkkk"], "right": ["kkkg"]}, 0, [0, 0, 22 * sx], [px, 32, -5], seed=6)
    a.box(H, [-1.5, 32.4, -7.9], [3, 3, 1], {f: [".g.", "gxg", ".g."] for f in ("front", "back")} | {f: [".", "g", "."] for f in ("left", "right")} | {"top": [".g."], "bottom": [".g."]}, .1)
    # the point: four cubes that rise, turn over and hang, each starting where the last one ends
    y, z = 32.4, .5
    for (w, h, l, deg), sd in zip(((8, 5, 5, 24), (6, 4, 5, -12), (4, 3, 5, -58), (2, 2, 4, -80)), (7, 8, 9, 10)):
        f = lambda m, q: ["k" * m] * q; art = {"front": f(w, h), "back": f(w, h), "left": f(l, h), "right": f(l, h), "top": f(w, l), "bottom": f(w, l)}
        if w == 2: art |= {"back": ["gg"] * 2, "left": ["kkkg"] * 2, "right": ["gkkk"] * 2, "top": ["gg"] + ["kk"] * 3, "bottom": ["kk"] * 3 + ["gg"]}
        a.box("sway_peak", [-w / 2, y - h / 2, z], [w, h, l], art, .1, [deg, 0, 0], [0, y, z], seed=sd)
        t = math.radians(deg); y += (l - 1) * math.sin(t); z += (l - 1) * math.cos(t)
    # hair: a fringe swept over her right eye, two long locks, a stream that leaves the hood on her right
    hair = lambda w, h, t=2: {f: [("h" * w)] * (h - t) + [("h" * max(1, w - 1 - i // 2)).ljust(w, ".") for i in range(t)] for f in ("front", "back")}
    def lock(b, o, w, h, d, rot, pv, sd, t=2): a.box(b, o, [w, h, d], hair(w, h, t) | {f: ["h" * d] * h for f in ("left", "right")} | {"top": ["h" * w] * d}, 0, rot, pv, seed=sd)
    lock(H, [-4.4, 26, -5.2], 2, 6, 1, [0, 0, -8], [-3.4, 32, -5], 11, 3); lock(H, [-2.6, 26.4, -5.5], 2, 6, 1, [0, 0, 10], [-1.2, 32, -5], 12, 3); lock(H, [-.6, 28.4, -5.2], 2, 4, 1, [0, 0, 30], [.6, 32, -5], 13); lock(H, [2, 29.6, -5.4], 3, 3, 1, [0, 0, 20], [3.4, 32, -5], 19)
    lock("sway_lock_r", [-5.3, 15.5, -5], 2, 12, 2, [4, 0, 5], [-4.4, 28, -4], 14, 3); lock("sway_lock_l", [3.4, 17.5, -5], 2, 10, 2, [4, 0, -6], [4.4, 28, -4], 15, 3)
    S = "sway_hair_r"
    lock(S, [-7, 16, 0], 3, 13, 2, [12, 0, 27], [-4.6, 28, 1], 16, 3); lock(S, [-6.6, 14, 2.4], 3, 14, 2, [20, 0, 15], [-4.6, 28, 3], 17, 3); lock(S, [-6, 12, 4.6], 2, 13, 2, [26, 0, 40], [-4.6, 27, 4], 18, 3)
    # the starlit quiver: four dark-star arrows that float in a fan over her left shoulder, points up
    # the quiver of today's look, kept: lilac and black, slung across the back, with its three gold arrows; the star arrows rise out of it
    q = dict(rot=[0, 0, 47], pivot=[2, 19, 8])
    a.box("x_body", [.5, 8.6, 6.9], [3, 12, 2], {f: ["ggg"] + ["pdp"] * 9 + ["ppp", "ggg"] for f in ("front", "back")} | {f: ["gg"] + ["pp"] * 10 + ["gg"] for f in ("left", "right")} | {"top": ["ddd"] * 2, "bottom": ["ggg"] * 2}, 0, seed=41, **q)
    a.box("x_body", [.5, 20.6, 7.4], [3, 3, 1], {"front": ["..g", ".gg", "ggg"], "back": ["g..", "gg.", "ggg"], "left": ["g"] * 3, "right": [".", ".", "g"], "top": ["g.g"]}, 0, seed=42, **q)
    for i, (deg, r, up) in enumerate(((14, 4, 0), (36, 4.6, 0), (58, 4.6, 0), (80, 4, 0))):
        b, o = f"float_arrow_{i}", (2, 19, 8 + .9 * (i % 2)); x, y, z = o; k = dict(rot=[0, 0, deg], pivot=list(o))
        a.box(b, [x - .5, y + r + 2, z - .5], [1, 9, 1], {f: ["d", "v", "d", "d", "d", "d", "d", "v", "g"] for f in ("front", "back", "left", "right")}, 0, seed=20 + i, **k)
        a.box(b, [x - 2.5, y + r + 9.6, z - .5], [5, 6, 1], {f: ["..x..", "..x..", ".xdx.", "xdddx", ".gdg.", "..g.."] for f in ("front", "back")} | {"left": [".", ".", ".", "x", ".", "."], "right": [".", ".", ".", "x", ".", "."], "top": ["..x.."]}, 0, **k)
        a.box(b, [x - 1.5, y + r, z - .5], [3, 4, 1], {f: ["v.v", "vvv", "vdv", "g.g"] for f in ("front", "back")} | {f: ["v", "v", "v", "g"] for f in ("left", "right")}, .05, seed=30 + i, **k)
    return a.write("void_fletcher_parts")

def armour():
    a = Kit({"armorBody": (None, (0, 24, 0), "armorBody"), **{f"sway_cloak_{i}": ("armorBody", (0, 23, 3), "armorBody") for i in range(4)}, "sway_skirt": ("armorBody", (0, 13, 0), "armorBody"), "sway_chain": ("armorBody", (-3.6, 13, -3), "armorBody"),
             "armorRightArm": (None, (-5, 22, 0), "armorRightArm"), "armorLeftArm": (None, (5, 22, 0), "armorLeftArm"), "sway_drape": ("armorLeftArm", (5, 24, 0), "armorLeftArm"),
             "armorRightLeg": (None, (-2, 12, 0), "armorRightLeg"), "armorLeftLeg": (None, (2, 12, 0), "armorLeftLeg"), "armorRightBoot": (None, (-2, 12, 0), "armorRightBoot"), "armorLeftBoot": (None, (2, 12, 0), "armorLeftBoot")})
    B = "armorBody"; four = lambda r, f, l, b, **k: {"right": r, "front": f, "left": l, "back": b, **k}
    # mantle, gold collar with the star clasp, corset as a second shell, belt
    a.box(B, [-4, 21, -2], [8, 3, 4], four(["kkkk", "kkkk", "gggg"], ["kk....kk", "kkk..kkk", "gk....kg"], ["kkkk", "kkkk", "gggg"], ["kkkkkkkk"] * 2 + ["gggggggg"], top=["kkkkkkkk"] * 3 + ["kk....kk"]), .8, seed=2)
    a.box(B, [-4, 14, -2], [8, 6, 4], four(["dkkd", "dkkd", "dkkd", "dkkd", "dkkd", "gggg"], ["d.dggd.d", "dd.dd.dd", "kddggddk", "kddddddk", "kkdggdkk", "gggggggg"], ["dkkd"] * 5 + ["gggg"], ["dddddddd"] * 5 + ["gggggggg"]), .4, seed=3)
    a.box(B, [-4, 12, -2], [8, 2, 4], four(["vvvv"] * 2, ["vvgppgvv"] * 2, ["vvvv"] * 2, ["vvvvvvvv"] * 2), .75, seed=4)
    a.box(B, [-1.5, 20.4, -3.6], [3, 3, 1], {f: [".g.", "gxg", ".g."] for f in ("front", "back")} | {f: [".", "g", "."] for f in ("left", "right")} | {"top": [".g."], "bottom": [".g."]}, .1, seed=5)
    # cloak: four torn panels, black outside with a gold hem, night sky inside, each at its own angle and length
    for i, (x, w, h, cut, rot, st) in enumerate(((-6.4, 5, 17, (3, 1, 0, 2, 4), (13, 0, 12), ((1, 4), (3, 9), (2, 13))), (-3.6, 4, 20, (2, 0, 1, 3), (8, 0, 3), ((2, 6), (1, 12))), (0, 4, 21, (1, 3, 0, 2), (10, 0, -4), ((1, 5), (2, 14))), (2.2, 5, 18, (4, 2, 0, 1, 3), (15, 0, -13), ((3, 5), (1, 10), (2, 14))))):
        out = stars(hem(rag(solid(w, h, "k"), cut)), [(w - 1 - x, y - 1) for x, y in st]); inn = stars(hem(rag(solid(w, h, "v"), cut)), st)
        a.cloth(f"sway_cloak_{i}", [x, 23.4 - h, 2.6 + .5 * (i % 2)], w, h, out, inn, rot=list(rot), pivot=[0, 23.4, 3], seed=10 + i)
    # skirt: short, slanted, longer on her left
    for x, y, w, h, z, rot, cut in ((-4.6, 7.4, 4, 5, -3.2, (-9, 0, 6), (2, 0, 1, 1)), (-.4, 4.6, 5, 8, -3.4, (-7, 0, -5), (3, 1, 0, 2, 1)), (-4.2, 6, 8, 6, 2.3, (8, 0, 0), (1, 2, 0, 1, 3, 0, 1, 2))):
        rows = hem(rag(solid(w, h, "v" if z < 0 else "k"), cut), "g" if z < 0 else "v"); a.cloth("sway_skirt", [x, y, z], w, h, rows, rows, rot=list(rot), pivot=[x + w / 2, 12.6, z + .5], seed=20 + w)
    a.box("sway_skirt", [4.1, 5.4, -2.4], [1, 7, 5], {f: hem(rag(solid(5, 7, "k"), (1, 0, 2, 1, 3))) for f in ("left", "right")} | {"front": ["k"] * 6 + ["g"], "back": ["k"] * 5 + ["g", "."], "top": ["k"] * 5}, 0, [0, 0, -9], [4.6, 12.4, 0], seed=25)
    a.box("sway_chain", [-4.4, 6.4, -4], [1, 6, 1], {f: ["g", "g", ".", "g", "g", "."] for f in ("front", "back", "left", "right")}, 0, [0, 0, 4], [-4, 12.4, -3.5])
    a.box("sway_chain", [-5.4, 3.6, -4], [3, 3, 1], {f: [".g.", "gxg", ".g."] for f in ("front", "back")} | {f: [".", "g", "."] for f in ("left", "right")} | {"top": [".g."], "bottom": [".g."]}, 0, [0, 0, 4], [-4, 12.4, -3.5])
    # bow arm: strap ring and a tall bracer with a gold fin; other arm: cloak drape over a gold-edged shoulder, plain bracer
    R, L = "armorRightArm", "armorLeftArm"; br = lambda c: ["gggg", "gppg", c, "gppg", "gggg"]; bf = ["ggg", "gpg", "gvg", "gpg", "ggg"]
    a.box(R, [-7, 12.6, -2], [3, 5, 4], four(br("gvvg"), bf, br("gvvg"), bf), .55, mirror=False, seed=30)
    a.box(R, [-8.6, 14, -1.5], [1, 6, 3], {f: ["..g", ".gg", "ggg", "gdg", "gdg", ".g."] for f in ("left", "right")} | {"front": [".", ".", "g", "g", "g", "."], "back": ["g", "g", "g", "g", "g", "."]}, 0, [-10, 0, 8], [-8, 14, 0], mirror=False)
    a.box(L, [4, 12.6, -2], [3, 5, 4], four(br("gvvg"), bf, br("gvvg"), bf), .55, seed=31)
    a.box(L, [3.4, 21.6, -2.5], [5, 3, 5], four(*[["vvvvv", "vdddv", "ggggg"]] * 4, top=["vvvvv", "vdddv", "vdddv", "vdddv", "vvvvv"]), .3, [0, 0, 8], [5, 24, 0], seed=32)
    a.box(L, [5.8, 24.6, -1.2], [1, 3, 3], {f: [".g.", "ggg", "ggg"] for f in ("left", "right")} | {f: [".", "g", "g"] for f in ("front", "back")} | {"top": ["g"] * 3}, 0, [0, 0, -14], [5.6, 24.6, 0], seed=34)
    dr = hem(rag(solid(5, 9, "k"), (3, 1, 0, 2, 1))); a.box("sway_drape", [8, 13.4, -2.5], [1, 9, 5], {"left": dr, "right": stars(hem(rag(solid(5, 9, "v"), (1, 2, 0, 1, 3))), ((2, 4), (3, 2))), "front": ["k"] * 7 + ["g", "."], "back": ["k"] * 7 + [".", "."]}, 0, [0, 0, -13], [8, 23, 0], seed=33)
    # thigh-high boots: gold knee point, pointed toe
    a.box("armorRightBoot", [-3.9, 0, -2], [4, 7, 4], four(["gggg", "pddp", "pddp", "vvvv", "gkkg", "gkkg", "dddd"], ["g..g", "pddp", "pddp", "vvvv", "gkkg", "gkkg", "dddd"], ["gggg", "pddp", "pddp", "vvvv", "gkkg", "gkkg", "dddd"], ["gggg", "pddp", "pddp", "vvvv", "gkkg", "gkkg", "dddd"], bottom=["dddd"] * 4), .45, seed=40)
    a.box("armorRightBoot", [-2.9, .1, -3.9], [2, 1, 2], {f: ["gg"] * (2 if f in ("top", "bottom") else 1) for f in ("front", "left", "right", "top", "bottom")}, .1)
    a.box("armorRightBoot", [-3.4, 5.4, -3.2], [3, 4, 1], {f: [".g.", "ggg", "gdg", ".g."] for f in ("front", "back")} | {f: [".", "g", "g", "."] for f in ("left", "right")}, 0, [-6, 0, 0], [-2, 6, -2.6])
    return a.write("void_fletcher_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes", p[0], "+", q[0], "=", p[0] + q[0], " glow pixels", p[1] + q[1], "of", p[2] + q[2]); assert p[0] + q[0] <= 60, "SSSR budget: 60 cubes"
