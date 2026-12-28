"""Phoenix Vestal, new look (PREVIEW, not in the mod): skin, hair, pins, robe, glow masks, after.json. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/ and after.json
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). The sleeves hang from arms that are held up, so their cloth is written down where it hangs in the pose and turned back into the resting arm."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "phoenix_vestal"
sys.path[:0] = [os.path.join(ROOT, "npc_skin_guide", "tools"), os.path.join(HERE, "..", "..", "_tool")]
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head
from preview import turn

POSE = [46, 0, 5]                                                                       # both arms: forward, out, twist (each fist closes round a handle of the bowl)
BOWL = (0, 12.0, 7.0)                                                                    # where the middle of the bowl's foot is, in pixels, front +z
LIGHT = ["#ff6a48", "#ffc45c", "#fff0b4"]                                                # ruby heart, plume light, near white: the glow mask takes these and nothing else
MATS = {"s": ["#b06a58", "#cf8d74", "#e9b192", "#f7ccac", "#ffe2c8"], "h": ["#2f0d14", "#4a151a", "#69211f", "#8c3524", "#b8562f"], "r": ["#4a0a18", "#701020", "#9a1a28", "#c02c30", "#e0503e"], "w": ["#a58f8e", "#c9b5ad", "#e6d8cc", "#f6ecdf", "#fffaf0"],
        "g": ["#7a3c16", "#b4661e", "#e69a30", "#ffc650", "#ffe89a"], "k": ["#2b0a14", "#42101c", "#5a1622", "#761f2a", "#923036"]}
FLAT = {"D": "#38101a", "M": "#5a1a1d", "L": "#7c2b22", "S": "#a5472b", "O": "#d47a42",                                      # hair: dark, middle, light, shine, edge light
        "a": "#570c1a", "b": "#7e1422", "c": "#a81e2a", "d": "#cc3a34",                                                        # red silk
        "p": "#c0a8a2", "q": "#e4d3c7", "u": "#f8ecdf", "v": "#fffaf0",                                                        # white silk, warm shadows
        "1": "#7a3c16", "2": "#b4661e", "3": "#e69a30", "4": "#ffc650", "5": "#ffe89a",                                        # gold
        "6": "#8e1c18", "7": "#c8381c", "8": "#ee6a22", "9": "#ff9c34", "x": LIGHT[0], "y": LIGHT[1], "z": LIGHT[2]}           # fire feathers, light
MATS |= {k: [v] * 5 for k, v in FLAT.items()}

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "charlotte", "#7c360e", "#f2a52e", "#2a0b12", "#cdb9b4"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):                                                                   # the fixed head's eyes, on a clean face: hair only at the temples, nothing on the hat layer over it
        for x in range(8):
            s.px("head", "front", x, y, None, over=True)
            if y == 0 or (x in (0, 7) and y < 6): F(x, y, ("h", 2 if y else 1))
            elif y < 3 or y > 5: F(x, y, ("s", 2 if x in (0, 7) or y == 1 or (y == 7 and x in (1, 6)) else 3))
    for y in (3, 4, 5): F(3, y, ("s", 3)); F(4, y, ("s", 3))
    for x in (1, 6): F(x, 6, "#eda18a"); s.px("head", "front", x, 1, ("h", 2), over=True); s.px("head", "front", x, 0, ("h", 3), over=True)
    for x in (0, 7):
        for y in range(4): s.px("head", "front", x, y, ("h", 3 if y < 2 else 2), over=True)
    for x in (3, 4): F(x, 6, "#c4604e"); F(x, 1, "#ff9c34"); F(x, 2, "#c8381c")                # a small calm mouth; the flame between the brows
    # crossed collar: white under red with a gold edge, high at the neck; dark red sash; red gown
    R, N = "rrrr|rrrrrrrr|rrrr|rrrrrrrr", "....|........|....|........"
    s.strip("body", ["rrrr|gwsswgrr|rrrr|rrrrrrrr", "rrrr|rgwwgrrr|rrrr|rrrrrrrr", "rrrr|rrgwwgrr|rrrr|rrrrrrrr", "rrrr|rrrgwwgr|rrrr|rrrrrrrr", R, R, R, "gggg|gggggggg|gggg|gggggggg", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "gggg|gggggggg|gggg|gggggggg", R], seed=11)
    s.cap("body", "top", ["rrrrrrrr"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    s.strip("body", ["....|gg....gg|....|gggggggg", "....|.gg..gg.|....|........", N, N, N] + [N] * 7, over=True, seed=9, lift=1)
    A, W, H = "rrrr|rrr|rrrr|rrr", "wwww|www|wwww|www", "ssss|sss|ssss|sss"
    s.strip("arm_r", [A] * 4 + ["gggg|ggg|gggg|ggg"] + [W] * 4 + [H] * 3, seed=5, folds=.2); s.cap("arm_r", "top", ["rrr"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    E = "....|...|....|..."; s.strip("arm_r", [E] * 8 + ["gggg|ggg|gggg|ggg"] + [E] * 3, over=True, seed=4, lift=1)
    s.strip("leg_r", ["rrrr|rrrr|rrrr|rrrr"] * 2 + ["wwww|wwww|wwww|wwww"] * 7 + ["gggg|gggg|gggg|gggg"] + ["kkkk|kkkk|kkkk|kkkk"] * 2, seed=6, folds=.2); s.cap("leg_r", "top", ["rrrr"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 10 + ["gkkk|gggg|kkkg|kkkk", "kkkk|kkkk|kkkk|kkkk"], over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
FLIP = np.array((1, 1, -1.))
def resting(side, v, point=True):
    """from where something is while the arm is held in POSE to where it is on the resting arm (geo space, front -z)"""
    r = [POSE[0], POSE[1] * -side, POSE[2] * -side]; pv = np.array((5. * side, 22, 0)) if point else 0; return ((np.array(v, float) * FLIP - pv) @ turn(r) + pv) * FLIP
def down(root, v):
    """the sleeves were written for arms lifted by 53 degrees: how far the root has sunk with the arm since then"""
    t = math.radians(53 - POSE[0]); y, z = root[1] - 22, root[2]; return v[1] + y * math.cos(t) + z * math.sin(t) - y, v[2] + z * math.cos(t) - y * math.sin(t) - z
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}       # {name: (parent, pivot)}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, arm=0, **k):
        if arm: p, q, front = resting(arm, p), resting(arm, q), resting(arm, front, False)
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); p = p.round(3)
        self.box(bone, [round(p[0] - w / 2, 3), round(p[1] - n, 3), round(p[2] - d / 2, 3)], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": [round(float(x), 3) for x in pv], "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in LIGHT}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture: the back is the mirror image (or its own picture), each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": back or [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
UP = {"D": "M", "M": "L", "L": "S", "S": "O"}
def strand(tone="mid", shine=(), cut=0, flip=False, bead=0, cord=0):
    """one lock of hair: a lighter middle between darker edges; shine = the rows of a light band; cut = ends in a point, so many pixels long; bead = the row of a gold ring; cord = the row where the red cord goes round"""
    e, c = {"dark": "DM", "mid": "ML", "light": "LS"}[tone]
    def fn(a, b):
        R = [[(c if a < 3 and x == 0 or 0 < x < a - 1 else e) for x in range(a)] for y in range(b)]
        for y in shine:
            for x in range(a): R[y + x % 2][x] = UP[R[y + x % 2][x]]
        if cord: R[cord] = ["d"] * a; R[cord + 1] = ["b"] * a
        if bead: R[bead] = ["4"] * a; R[bead + 1] = ["2"] * a
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def coil(w, h, d):
    """one roll of the pinned-up hair: a ring of strands round a dark middle, shine on top"""
    f = ["MSSM", "LDDS", "LMDL", "MLLM"]; s = ["SLMM", "LLMD", "LMMD", "MMDD"]; return {"front": f, "back": [r[::-1] for r in f], "left": s, "right": [r[::-1] for r in s], "top": ["MLSM", "LSOL", "LSOL", "MLSM"], "bottom": ["DDDD"] * 4}
def plume(tip):
    """a phoenix feather: dark red root, orange, gold edge; the outer length ends in light"""
    def fn(a, b):
        R = [["8", "7", "6"] for _ in range(b)] if not tip else [["9", "8", "7"] for _ in range(b)]
        for y in range(b):
            if y % 4 == 2: R[y][2] = "."
            if tip and y > b - 5: R[y] = ["y", "9", "8"]
        if tip: R[b - 2], R[b - 1] = ["y", "y", "."], ["z", ".", "."]
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "7")
def tassel(w, h, d): return four(lambda a, b: (["5", "c", "5"] + ["3"] * b)[:b - 1] + ["2"], w, h, d, "3")
FEATHER = ["..33..", ".3443.", ".34c43", "..3443", "...33.", "...3..", "..3...", ".3...."]                                     # the gold phoenix feather with its red eye, sewn on the sleeves
def drape(sew=True, flip=False, miss=(0, 0, 0, 1, 1, 2), inside="p"):
    """white silk: soft folds, a sewn feather, a red line and a gold hem cut on the slant"""
    def fn(a, b, out):
        fold = ("quuvuq" if a == 6 else "quvuq" if a == 5 else "quuq")[:a]; R = [list(fold if out else "pqqpqp"[:a]) for _ in range(b)]
        if out and sew and b >= 11:
            for y, r in enumerate(FEATHER):
                for x, c in enumerate(r[-a:]):
                    if c != ".": R[b - 11 + y][x] = c
        for x in range(a):
            e = b - 1 - miss[x]; R[e][x] = "3"; R[e - 1][x] = "c" if out else "p"
            for y in range(e + 1, b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h, True), d, "u", [r[::-1] for r in fn(w, h, False)])
def gown(m="c", miss=(0, 0, 0, 0), edge=(True, True), sew=(), lining="a", core=None):
    """red silk: folds, gold side edges, gold hem; sew = extra gold pixels; core = a middle stripe of another cloth"""
    def fn(a, b, out):
        R = [[("bcdcb" if a == 5 else "bcdcbc")[x] if m == "c" else m for x in range(a)] if out else [lining] * a for _ in range(b)]
        if core:
            for y in range(b): R[y][1:a - 1] = core
        for y in range(b):
            if out and edge[0]: R[y][0] = "3" if y % 4 else "4"
            if out and edge[1]: R[y][-1] = "3" if y % 4 else "4"
        for x, y in sew if out else (): R[y][x] = "4"
        for x in range(a):
            e = b - 1 - miss[x % len(miss)]; R[e][x] = "4" if x % 2 else "3"
            for y in range(e + 1, b): R[y][x] = "."
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h, True), d, "b", [r[::-1] for r in fn(w, h, False)])
def silk(end):
    """the long red ribbons"""
    def fn(a, b): R = [["b", "c", "d"][:a] for _ in range(b)]; end and [R.__setitem__(b - 2, ["3"] * a), R.__setitem__(b - 1, ["4"] + ["."] * (a - 1))]; return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "c")
PETAL = [".5.", "434", "343", "333", "232"]

def parts():
    H, B = "x_head", (0, 24, 0); a = Kit({H: (None, B), "sway_locks_r": (H, (-5.0, 25.4, -4.2)), "sway_locks_l": (H, (5.0, 25.4, -4.2)), "sway_hair": (H, (0, 28, 5)), "sway_hair_end": ("sway_hair", (0, 17.5, 6)), "sway_cord": (H, (6.1, 29.3, -3.8)),
             "sway_tassels_r": (H, (-6.4, 29.6, -2.6)), "sway_tassel_l": (H, (7.6, 30.8, -3.2))})
    # ---- parted in the middle, swept to the temples; one long lock on each side in front of the shoulder, their left a little longer
    for s in (-1, 1):
        a.strap(H, (s * .6, 33.0, -4.3), (s * 3.5, 29.9, -5.0), 2, 1, strand("light", (1,), 1, s > 0), (s * .2, 0, -1), seed=2); a.strap(H, (s * 2.7, 32.8, -4.1), (s * 4.7, 27.6, -4.7), 2, 1, strand("mid", (2,), 2, s > 0), (s * .5, 0, -1), seed=3)
        L = "sway_locks_r" if s < 0 else "sway_locks_l"; a.strap(H, (s * 4.7, 31.6, -3.2), (s * 5.0, 25.2, -4.3), 2, 1, strand("dark", (2,)), (s * .7, 0, -1), seed=4); a.strap(L, (s * 5.0, 25.6, -4.2), (s * 5.7, 16.6 - (s > 0) * 1.6, -4.0), 2, 1, strand("mid", (), 2, s > 0, 2), (s * .7, 0, -1), seed=5)
    for x, y, t in ((-2.7, 32.5, "mid"), (2.7, 32.5, "mid"), (0, 32.9, "light")): a.strap(H, (x, y, -4.5), (x * .8, y + .8, 3.8), 3, 1, strand(t, (1, 5)), (0, 1, 0), seed=7)
    # ---- the pinned-up hair: five rolls in a fan over the crown and down their right side, a flat knot behind
    for i, (ang, r, z) in enumerate(((-92, 5.2, 1.8), (-52, 5.4, 1.4), (-14, 5.5, 1.2), (24, 5.4, 1.4), (60, 4.9, 1.8))):
        t = math.radians(ang); c = (r * math.sin(t), 30.6 + r * math.cos(t) * 1.02, z); a.box(H, [round(c[0] - 2, 3), round(c[1] - 2, 3), z - 2], [4, 4, 4], coil(4, 4, 4), .15 * (i == 2), [0, 0, ang], [round(c[0], 3), round(c[1], 3), z], mirror=False, seed=10)
    # ---- the long fall: middle and two sides, each in two lengths, open at the ends
    for x, t, y2, c in ((0, "light", 6.0, 2), (-3.0, "mid", 8.5, 3), (3.0, "mid", 7.4, 3)):
        z = 4.9 + (x == 0) * .5; a.strap("sway_hair", (x * .9, 30.6, z), (x * 1.15, 17.6, z + 1.0), 4 if x == 0 else 3, 1, strand(t, (2, 10), cord=6), (x * .06, 0, 1), seed=20); a.strap("sway_hair_end", (x * 1.15, 18.0, z + 1.0), (x * 1.6, y2, z + 2.6), 4 if x == 0 else 3, 1, strand("mid" if x == 0 else "dark", (), c, x < 0, 3 if x == 0 else 0), (x * .06, 0, 1), seed=22)
    for s in (-1, 1): a.strap("sway_hair", (s * 4.4, 29.6, 3.6), (s * 5.6, 12.6 + (s > 0) * 2, 5.4), 2, 1, strand("light", (3,), 3, s > 0), (s * .5, 0, 1), seed=24)
    # ---- lotus diadem with a ruby over the parting
    a.one(H, [-1.5, 32.6, -5.4], [3, 5, 1], sheet(PETAL, 1), .1, [12, 0, 0], [0, 32.6, -4.9], seed=30)
    for s in (-1, 1): a.one(H, [s * 2.0 - 1, 32.4, -5.2], [2, 4, 1], sheet([r if s < 0 else r[::-1] for r in (".5", "43", "34", "23")], 1), .05, [12, 0, s * 38], [s * 1.4, 32.4, -4.7], seed=31)
    a.one(H, [-.5, 33.4, -5.9], [1, 1, 1], "x", .15, seed=32)
    # ---- their left: two gold hairpins through the rolls, a flower on each end, a tassel; under them the red cord, tied in a bow, its two ends to the breast
    for p, q in (((3.4, 34.0, -.6), (6.0, 35.2, -2.2)), ((4.0, 32.2, -1.4), (6.6, 32.0, -3.2))):
        a.strap(H, p, q, 1, 1, lambda w, h, d: four(lambda n, m: ["3"] * (m - 3) + ["5", "c", "4"], w, h, d, "3"), over=0, seed=40)
        a.box(H, [round(q[0] - .9, 3), q[1] - 1.5, q[2] - .5], [3, 3, 1], sheet([".5.", "4x4", ".3."], 1), .3, euler(frame((.2, -1, 0), (.35, 0, -1))), [round(q[0] + .6, 3), q[1], q[2]], mirror=False, seed=41)
    a.strap("sway_tassel_l", (7.6, 30.8, -3.2), (7.6, 24.2, -3.2), 1, 1, tassel, seed=43)
    a.box("sway_cord", [3.6, 27.8, -4.3], [5, 3, 1], sheet(["dd.dd", "cd3dc", "c...c"], 1), .15, euler(frame((.12, -1, 0), (.75, 0, -1))), [6.1, 29.3, -3.8], mirror=False, seed=44)
    a.strap("sway_cord", (6.5, 28.6, -3.7), (7.2, 18.4, -4.4), 3, 1, lambda w, h, d: sheet(["c.d"] * (h - 3) + ["3.d", "4.3", "..4"], d), (.5, 0, -1), seed=45)
    # ---- their right: the big gold flower with a ruby, a small one above it, two tassels
    a.box(H, [-9.0, 27.6, -3.2], [5, 5, 1], sheet([".3.3.", "34243", ".2x2.", "34243", ".3.3."], 1), .05, euler(frame((0, -1, 0), (-.75, 0, -1))), [-6.5, 30.1, -2.7], mirror=False, seed=50)
    a.box(H, [-6.1, 33.0, -4.8], [3, 3, 1], sheet([".3.", "3x3", ".3."], 1), .1, euler(frame((.3, -1, 0), (-.5, .2, -1))), [-4.6, 34.5, -4.3], mirror=False, seed=51)
    for x, z, y in ((-7.4, -2.0, 21.4), (-5.8, -3.6, 22.6)): a.strap("sway_tassels_r", (x, 28.8, z), (x, y, z), 1, 1, tassel, seed=52)
    return a.save(ID + "_parts")

def armour():
    T, B = "armorBody", (0, 24, 0); a = Kit({T: (None, B), "sway_front": (T, (0, 12, -3)), "sway_side_r": (T, (-4.4, 12, 0)), "sway_side_l": (T, (4.4, 12, 0)), "sway_train": (T, (0, 12, 3)), "sway_ribbon_r": (T, (-1.6, 13.6, 4)), "sway_ribbon_l": (T, (1.6, 13.6, 4)), "sway_heart_tassel": (T, (0, 8.8, -4.7)),
             "armorRightArm": (None, (-5, 22, 0)), "sway_sleeve_r": ("armorRightArm", resting(-1, (-5.6, 17.4, -4))), "armorLeftArm": (None, (5, 22, 0)), "sway_sleeve_l": ("armorLeftArm", resting(1, (5.6, 17.4, -4))), "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0))})
    # ---- crossed collar, broad sash, the golden lotus with the glowing ruby heart and its tassel
    lap = lambda w, h, d: sheet([("bcc4" if y % 4 else "bdc4") for y in range(h - 1)] + ["3333"], d, "3")
    for s in (-1, 1): a.strap(T, (s * 3.5, 24.3, -2.6 - .25 * (s > 0)), (-s * .9 + s * .6, 14.8, -3.0 - .25 * (s > 0)), 4, 1, lap if s < 0 else lambda w, h, d: {f: [r[::-1] for r in v] for f, v in lap(w, h, d).items()}, (s * .12, 0, -1), seed=3)
    belt = lambda q, b: ["3" * q, ("abcb" * 3)[:q], ("ab3b" * 3)[:q], ("abcb" * 3)[:q], "4" * q]; a.one(T, [-4, 10.4, -2], [8, 5, 4], four(belt, 8, 5, 4, "b"), .75, seed=5)
    a.one(T, [-1.5, 9.8, -4.4], [3, 5, 1], sheet(PETAL, 1), .15, [-10, 0, 0], [0, 10.2, -3.9], seed=6)
    for s in (-1, 1): a.one(T, [-1.5, 9.8, -4.1], [3, 5, 1], sheet(PETAL, 1), 0, [0, 0, s * 72], [0, 10.6, -3.6], seed=7)
    a.one(T, [-1, 9.6, -5.2], [2, 2, 1], {"front": ["xz", "xx"], "back": ["xx"] * 2, "left": ["x", "x"], "right": ["x", "x"], "top": ["xx"], "bottom": ["xx"]}, .1, [0, 0, 45], [0, 10.6, -4.7], seed=8)
    a.strap("sway_heart_tassel", (0, 8.8, -4.7), (0, 3.4, -5.0), 1, 1, tassel, seed=9)
    # ---- the gown: a white middle cloth, two red fronts with gold edges over it, broad sides, a train of three behind; under it the white inner gown on the legs
    F = "sway_front"; a.strap(F, (0, 11.6, -2.7), (0, 1.4, -3.6), 5, 1, gown("u", (1, 0, 0, 0, 1), sew=((2, 7), (2, 8)), lining="p"), seed=20)
    for s in (-1, 1):
        a.strap(F, (s * 3.0, 11.8, -3.2), (s * 4.6, 1.2, -4.7), 4, 1, gown("c", (2, 1, 0, 0) if s > 0 else (0, 0, 1, 2), sew=((1, 8), (2, 7)) if s < 0 else ((2, 8), (1, 7))), (s * .3, 0, -1), seed=22)
        a.strap("sway_side_r" if s < 0 else "sway_side_l", (s * 4.7, 11.8, 0), (s * 7.4, 1.4, .4), 6, 1, gown("c", (0, 1, 0, 0, 1, 0), sew=((2, 6), (3, 5), (3, 7), (2, 8))), (s, 0, 0), seed=24)
        a.strap("sway_train", (s * 3.2, 11.8, 2.9), (s * 5.4, .9, 6.4), 5, 1, gown("c", (2, 1, 0, 0, 0) if s < 0 else (0, 0, 0, 1, 2)), (s * .3, 0, 1), seed=26)
        b = "sway_ribbon_r" if s < 0 else "sway_ribbon_l"; a.strap(b, (s * 1.8, 14.4, 3.9), (s * 7.8, 9.4 + (s > 0) * 1.2, 7.4), 3, 1, silk(False), (0, .5, 1), seed=30, inflate=-.1); a.strap(b, (s * 7.6, 9.8 + (s > 0) * 1.2, 7.3), (s * 11.6, 2.4 + (s > 0) * 1.6, 8.4), 3, 1, silk(True), (0, .3, 1), seed=31, inflate=-.1)
        a.one("armorRightLeg" if s < 0 else "armorLeftLeg", [-4 if s < 0 else 0, 2, -2], [4, 8, 4], four(lambda q, h: ["quvq"[:q]] * (h - 2) + ["cccc", "3434"], 4, 8, 4), .55, seed=34)
    a.strap("sway_train", (0, 12.2, 3.0), (0, .6, 7.2), 5, 1, gown("c", (1, 0, 0, 0, 1), sew=((2, 4), (1, 5), (3, 5), (2, 6), (0, 6), (4, 6), (1, 7), (3, 7), (2, 8), (2, 9))), (0, 0, 1), seed=28)
    # ---- the arms: red over-sleeve, a folded gold and white band at the elbow, then the very wide white sleeve (front, two outer cloths, back, inside)
    for s, b, w in ((-1, "armorRightArm", "sway_sleeve_r"), (1, "armorLeftArm", "sway_sleeve_l")):
        x = -7 if s < 0 else 4; a.one(b, [x, 18, -2], [3, 6, 4], four(lambda q, h: ["bcdcb"[:q]] * 3 + ["bcdcb"[:q], "4343"[:q], "bcdcb"[:q]], 3, 6, 4, "c"), .55, seed=40)
        a.one(b, [x, 16, -2], [3, 3, 4], four(lambda q, h: ["4444"[:q], "cdcc"[:q], "3333"[:q]], 3, 3, 4, "3"), .95, seed=41)
        S = lambda p, q, n, wd, art, **k: a.strap(w, (s * p[0], *down(p, p)), (s * q[0], *down(p, q)), wd, 1, art, (s * n[0], *n[1:]), arm=s, seed=42, **k); R = s > 0; cut = (2, 1, 1, 0, 0, 0)
        S((5.2, 17.4, -6.8), (9.4, 3.4, -7.6), (.12, .1, -1), 6, drape(flip=not R))
        S((6.8, 18.6, -5.0), (12.6, 5.6, -5.6), (1, .3, -.55), 6, drape(flip=R, miss=cut)); S((6.4, 19.4, -1.6), (12.2, 7.0, -.6), (1, .3, .25), 6, drape(False, flip=R, miss=cut))
        S((5.6, 18.6, .2), (8.8, 7.4, 1.6), (.2, 0, 1), 5, drape(False, not R, (2, 1, 1, 0, 0))); S((3.8, 16.4, -4.2), (4.6, 6.6, -4.8), (-1, 0, -.2), 5, drape(False, R, (0, 0, 1, 1, 2)))
    return a.save(ID + "_armour")

def held():
    """after.json, in the form of hollow_star: the bowl stands level between both hands although the arm that carries it is lifted and turned"""
    ys = [float(x) for l in open(os.path.join(HERE, "..", "weapon", ID + "_phoenix.txt")) if l.startswith("q ") and l[2] in "012" for x in l.split()[3:22:5]]; lo, hi = min(ys), max(ys); belly = 6.; at = np.array(BOWL, float) + (0, belly / 2.5, 0)
    r = turn(POSE); pv = np.array((-5., 22, 0)); a = [round(float(v), 3) for v in (at - pv) @ r + pv]; M = "../model/" + ID; W = "../weapon/" + ID + "_phoenix"
    piece = lambda n: {"geo": f"{M}_{n}.geo.json", "tex": f"{M}_{n}.png", "glow": f"{M}_{n}_glow.png"}
    json.dump({"name": "Phoenix Vestal AFTER (proposal)", "skin": M + ".png", "slim": True, "pose": {"arm_r": POSE, "arm_l": POSE}, "pieces": [piece("parts"), piece("armour")],
               "weapons": [{"hand": "r", "mesh": W + ".txt", "tex": W + ".png", "glow": W + "_glow.png", "length": round((hi - lo) / 40, 4), "grip": round((belly - lo) / (hi - lo), 4), "tilt": POSE[0], "twist": TWIST, "at": a}]}, open(os.path.join(HERE, "after.json"), "w"), indent=1)
TWIST = 0
def twist():
    """the turn about the bowl's own axis that points the bird's breast straight ahead; the preview's own frame, solved by trying"""
    def off(c):
        a, t = math.radians(POSE[0]), math.radians(c); tip, edge = np.array((0, math.cos(a), math.sin(a))), np.array((0, -math.sin(a), math.cos(a))); e = edge * math.cos(t) + np.cross(edge, tip) * math.sin(t); M = turn(POSE) @ np.stack([-e, tip, np.cross(-e, tip)], 1); assert abs(M[1, 1] - 1) < 1e-6; return M[2, 2]
    return float(max(np.arange(-180, 180, .5), key=off))

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); TWIST = twist(); held(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, f" glow {g:.1%}", " twist", TWIST); assert n <= 75 and g < .05
