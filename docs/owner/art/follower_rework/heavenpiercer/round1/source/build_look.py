"""Heavenpiercer, new look (PREVIEW, not in the mod): skin, hair, feather mantle, clothes, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (moving_groups.json)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

LIGHT = ["#ffc14a", "#ffd970", "#ffeaa6", "#fff7da", "#ffffff"]                            # the warm light
CRYSTAL = ["#6fb4ee", "#8fd2f6", "#b4e8fc", "#d8f6ff", "#f2fdff"]                          # the cold light of the cut crystals; the glow mask takes these two rows and nothing else
MATS = {"s": ["#7a412f", "#995a3a", "#b87648", "#cf905c", "#e4ae78"], "h": ["#4c0f24", "#7d172c", "#ad2236", "#d13a44", "#ee6e60"], "g": ["#70401a", "#a96c22", "#d99e34", "#f3c85a", "#ffeb9e"],
        "b": ["#3a2016", "#5a3219", "#7e4a1e", "#a0652a", "#c08238"], "w": ["#8f86a8", "#b7afca", "#d9d3e4", "#efebf4", "#fbf8ff"], "k": ["#17121d", "#241b29", "#362a36", "#4b3b45", "#66525a"],
        "r": ["#3f0c1e", "#650f26", "#8e1a2f", "#b32b3a", "#d44c48"], "c": CRYSTAL, "x": LIGHT}

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#a8620c", "#ffc83c", "#3a0c1a", "#c9b7ae")
    for x, y in ((3, 1), (4, 1), (3, 2), (4, 2)): s.px("head", "front", x, y, None, over=True); s.px("head", "front", x, y, ("s", 2 + y // 2))        # free forehead, for the small star of light (a cube)
    for x in (1, 6): s.px("head", "front", x, 3, "#3a0c1a")
    for y in range(3, 8):                                                              # a clean face: light cheeks, a shaded jaw, a short firm mouth
        for x in range(8):
            if (x in (3, 4) or y > 5 or x in (0, 7)) and not (y == 3 and x in (0, 7)): s.px("head", "front", x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
    for x in (3, 4): s.px("head", "front", x, 6, ("s", 1))
    # bare chest: collar bones, chest, three rows of stomach muscles, then the dark waist
    bare = "ssss|ssssssss|ssss|ssssssss"; s.strip("body", [bare] * 9 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 3, seed=11, folds=.05)
    for x, y, l in ((0, 0, 1), (7, 0, 1), (1, 1, 3), (2, 1, 3), (5, 1, 3), (6, 1, 3), (1, 2, 4), (2, 2, 3), (5, 2, 3), (6, 2, 4), (1, 3, 3), (2, 3, 2), (5, 3, 2), (6, 3, 3), (0, 4, 1), (1, 4, 1), (2, 4, 1), (5, 4, 1), (6, 4, 1), (7, 4, 1),
                    *[(x, y, l) for y, l in ((5, 3), (6, 1), (7, 3), (8, 1)) for x in (1, 2, 5, 6)], *[(x, y, 1) for y in range(5, 9) for x in (0, 7)]): s.px("body", "front", x, y, ("s", l))
    for x, y, l in ((1, 1, 3), (2, 1, 3), (5, 1, 3), (6, 1, 3), (1, 2, 1), (6, 2, 1), *[(x, y, 1) for y in range(2, 9) for x in (3, 4)], *[(x, y, 3) for y in (4, 5) for x in (1, 6)]): s.px("body", "back", x, y, ("s", l))
    s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    N = "....|........|....|........"; s.strip("body", [N] * 8 + ["gggg|gggggggg|gggg|gggggggg"] + [N] * 3, over=True, seed=9)
    # arms: bare, muscle light and shadow by hand; the bow hand (right) has a red wrap
    S, K, H = "ssss|ssss|ssss|ssss", "kkkk|kkkk|kkkk|kkkk", "hhhh|hhhh|hhhh|hhhh"
    for arm, wrap in (("arm_r", "rrrr|rrrr|rrrr|rrrr"), ("arm_l", S)): s.strip(arm, [S] * 6 + [K] * 3 + [wrap] + [S] * 2, seed=5, folds=.05, mirror=False); s.cap(arm, "top", ["ssss"] * 4, mirror=False); s.cap(arm, "bottom", ["ssss"] * 4, mirror=False)
    for arm in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for x, y, l in ((1, 1, 4), (2, 1, 3), (1, 2, 3), (2, 2, 3), (0, 3, 1), (1, 3, 1), (2, 3, 1), (3, 3, 1), (1, 4, 3), (2, 4, 3), (0, 11, 1), (1, 11, 2), (2, 11, 1), (3, 11, 2), (1, 10, 3), (2, 10, 3)): s.px(arm, f, x, y, ("s", l))
    s.strip("arm_r", ["....|....|....|...."] * 5 + ["gggg|gggg|gggg|gggg"] + ["....|....|....|...."] * 6, over=True, seed=4)          # a thin gold ring above each bracer
    # wide dark trousers, dark boots with a gold line
    s.strip("leg_r", [K] * 6 + ["gggg|gggg|gggg|gggg"] + [K] * 4 + ["bbbb|bbbb|bbbb|bbbb"], seed=6, folds=.3); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 4 + ["k..k|k..k|k..k|kkkk", "kkkk|kkkk|kkkk|kkkk"] + [M] * 6, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, "heavenpiercer.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones):
        """bones: {name: (parent, pivot, motion)}"""
        super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def path(self, bones, pts, ws, d, art, last, front=(0, 0, -1), seed=1, **k):
        for i in range(len(pts) - 1): self.strap(bones if isinstance(bones, str) else bones[min(i, len(bones) - 1)], pts[i], pts[i + 1], ws[i], d, last if i == len(pts) - 2 else art, front, seed=seed + i, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv, _) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in LIGHT + CRYSTAL}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def plain(m): return lambda w, h, d: four(lambda a, b: [m * a] * b, w, h, d, m)
def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, and each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
for l, (a, b) in {"D": (1, 1), "M": (1, 2), "L": (2, 3), "S": (3, 4)}.items(): MATS[l] = [MATS["h"][a]] + [MATS["h"][b]] * 4                    # hair: dark, middle, light, shine
for l, c in {"1": "#70401a", "2": "#a96c22", "3": "#d99e34", "4": "#f3c85a", "5": "#ffeb9e", "6": "#fff6cf"}.items(): MATS[l] = [c] * 5             # feathers: painted by hand, no shading noise
def strands(w, h, k, shine=True):
    """hair in separate strands: every column its own tone, a stepped band of shine across the upper part"""
    C = ("MDLMDLM" * 2)[k % 3:][:w]; return ["".join({"D": "M", "M": "L", "L": "S"}[c] if h > 4 and shine and y == 2 else c for x, c in enumerate(C)) for y in range(h)]
def mane(k=0): return lambda w, h, d: four(lambda a, b: strands(a, b, k), w, h, d, "M")
def lock(k=0, cut=4, flip=False):
    """hair that ends in several points of different length"""
    def fn(a, b):
        R = [list(r) for r in strands(a, b, k, b < 6)]
        for x in range(a):
            for y in range(b - min(cut * (0, 2, 1, 3, 4)[x % 5] // 3 if a > 2 else x * cut // 2, b - 2), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "M")
def feather(flip=False):
    """one golden feather: bronze root and quill, a pale leading edge, darker barbs on the other side, a notch, a pale point cut to one side"""
    def fn(a, b):
        q = 1 if a < 4 else 2; R = [[("5" if y % 4 == 3 else "4") if x == 0 else "2" if x == q else "3" if (y + x) % 4 else "2" for x in range(a)] for y in range(b)]; R[0] = ["1"] * a; R[1] = ["2"] * a; R[1][q] = "1"
        R[b // 2 + 1][-1] = "."
        for i, keep in enumerate((a, a - 1, max(1, a - 2), 1)): R[b - 4 + i] = ["6" if x == 0 and i > 1 else "5" if x < keep and i > 1 else R[b - 4 + i][x] if x < keep else "." for x in range(a)]
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "1")
for l, c in {"7": CRYSTAL[1], "8": CRYSTAL[3], "9": CRYSTAL[4]}.items(): MATS[l] = [c] * 5                                                        # cut faces of the crystals
MATS["y"] = ["#a96c22", "#d99e34", "#f3c85a", "#ffeb9e", "#fff6cf"]
def tail(m, inn, miss, crack=()):
    """hanging coat cloth: gold hem cut on the slant, `inn` = lining, crack = the gold veins of the card"""
    def fn(q, side):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for c in range(a):
                e = b - 1 - miss[c % len(miss)]; R[e][c] = "g"
                for y in range(e + 1, b): R[y][c] = "."
            for x, y in (crack if side else ()):
                if x < a and y < b and R[y][x] == q: R[y][x] = "g"
            return ["".join(r) for r in R]
        return f
    return lambda w, h, d: {"front": fn(inn, False)(w, h), "back": [r[::-1] for r in fn(m, True)(w, h)], "left": [m] * (h - 1 - miss[(w - 1) % len(miss)]) + ["g"] + ["."] * miss[(w - 1) % len(miss)], "right": [m] * (h - 1 - miss[0]) + ["g"] + ["."] * miss[0], "top": [m * w] * d}
def swap(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP, ""), "sway_tail_root": ("x_head", (0, 32.5, 5.5), "the whole ponytail: 4 degrees back and sideways, period 64"), "sway_tail_mid": ("sway_tail_root", (0, 32, 12), "its falling lengths: 7 degrees, 8 ticks later"),
             "sway_curls": ("x_head", (0, 33, 5.5), "the two wild curls on top: 6 degrees, period 46"), "sway_braid": ("x_head", (4.6, 26, -4.4), "the red braid: 5 degrees, period 52"), "sway_earrings": ("x_head", (0, 26, 0), "swing 8 degrees, period 30"),
             "x_body": (None, HP, ""), "sway_ruff": ("x_body", (0, 24, 3), "the standing neck and shoulder feathers open 4 degrees, period 90"), "sway_mantle_low": ("x_body", (0, 23, 3), "the long back feathers lift 5 degrees like a breathing wing, period 90"), "sway_mantle_top": ("x_body", (0, 23.5, 3), "the short back feathers: 3 degrees, 10 ticks before the long ones"),
             "x_arm_r": (None, (-5, 22, 0), ""), "sway_wing_r": ("x_arm_r", (-6, 24, 0), "shoulder feathers rise 6 degrees, all the way up while the bow is drawn"), "x_arm_l": (None, (5, 22, 0), ""), "sway_wing_l": ("x_arm_l", (6, 24, 0), "the same, 12 ticks later"),
             **{f"float_shard_{i}": ("x_body", (0, 20, 0), "a cut crystal, bobs 1 pixel and turns 2 degrees a tick, period %d" % (60 + 9 * i)) for i in range(3)}}); H = "x_head"
    # ---- hair: a parted fringe that leaves the star on the forehead free, swept back over the crown into a gold clasp
    for i, (p, q, w, f) in enumerate((((-1.7, 32.3, -4.4), (-3.7, 28.9, -5.3), 3, (0, 0, -1)), ((1.9, 32.4, -4.4), (3.5, 29.4, -5.4), 3, (0, 0, -1)), ((-4.3, 31.6, -3.4), (-5.3, 25.8, -4.2), 2, (-.6, 0, -1)), ((4.3, 31.6, -3.4), (5.4, 26.4, -4.2), 2, (.6, 0, -1)))): a.strap(H, p, q, w, 1, lock(i, 3, i % 2 == 1), f, seed=i + 2, lift=1)
    for i, (p, q, w) in enumerate((((-2.6, 32.4, -4.2), (-1.4, 33.4, 5.0), 3), ((2.7, 32.4, -4.0), (1.3, 33.2, 5.0), 3), ((.2, 32.7, -4.4), (0, 34.1, 5.2), 3))): a.strap(H, p, q, w, 1, mane(i), (0, 1, 0), seed=i + 7, lift=i == 2)
    a.one(H, [-1, 28.6, -4.6], [2, 2, 1], {"front": ["xx", "xx"], "top": ["gg"], "bottom": ["gg"], "left": ["g", "g"], "right": ["g", "g"]}, -.2, [0, 0, 45], [0, 29.6, -4.1], seed=53)
    ring = ["gxxg", "gggg", "bggb"]; a.one(H, [-2, 31.2, 4.6], [4, 4, 3], four(lambda w, h: [("gyyg" if w > 3 else "gyg"), "g" * w, ("bggb" if w > 3 else "bgb"), "g" * w], 4, 4, 3, "g"), .15, [-32, 0, 0], [0, 33, 5.6], seed=3)
    R, M = "sway_tail_root", "sway_tail_mid"
    for i, (pts, ws) in enumerate((([(0, 33.2, 6.0), (.2, 36.6, 9.6), (.4, 32.6, 13.6), (-.6, 23.6, 14.6), (-2.4, 14.0, 13.2)], (4, 5, 5, 3)), ([(-1.0, 33.2, 6.0), (-4.2, 36.4, 8.6), (-7.2, 31.6, 11.6), (-7.6, 24.2, 12.4), (-10.2, 18.8, 13.6)], (3, 4, 4, 2)), ([(1.0, 33.0, 6.0), (4.4, 35.0, 9.0), (6.8, 29.4, 12.0), (8.6, 20.6, 12.2)], (3, 4, 3)))):
        a.path([R, R, M], pts, ws, 2, mane(i), lock(i + 1, 6, i == 2), (0, .5, 1), seed=20 + 5 * i, lift=(0, 0, 1)[i])
    for i, pts in enumerate(([(-.8, 33.6, 6.0), (-3.2, 38.4, 7.6), (-7.0, 38.8, 9.6)], [(1.0, 33.6, 6.0), (3.0, 37.8, 8.0), (7.4, 37.2, 10.6)])): a.path("sway_curls", pts, (2, 2), 1, mane(i), lock(i, 3), (0, .4, 1), seed=40 + 3 * i, lift=1)
    br = lambda w, h, d: four(lambda q, b: [("hr" if y % 2 else "rh")[:q] if y < b - 2 else "g" * q for y in range(b)], w, h, d, "g"); a.strap("sway_braid", (4.7, 26.6, -4.2), (4.9, 19.2, -4.9), 2, 1, br, seed=50, lift=1)
    for s in (-1, 1): a.one("sway_earrings", [s * 4.6 - .5, 22.6, -.9], [1, 4, 1], four(lambda w, h: ["g", "y", "g", "c"], 1, 4, 1, "g"), -.15, seed=52)
    # ---- the mantle: feathers only. Three feathers ride on each arm, so they rise with the drawn bow; a ruff stands behind neck and shoulders; two rows hang down the back like a folded wing
    for s, b in ((-1, "sway_wing_r"), (1, "sway_wing_l")):
        f = feather(s < 0)
        for i, (p, q, w) in enumerate((((5.6, 25.0, -1.7), (10.8, 28.6, -3.2), 3), ((5.4, 25.1, 1.4), (11.4, 30.2, 3.4), 3), ((7.2, 25.0, -2.0), (10.6, 19.4, -3.6), 3), ((7.5, 25.2, .2), (12.2, 19.8, .4), 3), ((7.2, 25.0, 2.2), (10.8, 18.6, 4.2), 3))):
            a.strap(b if i > 1 else "sway_ruff", (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, f, (s * (.45, .85, .5)[i - 2], .45, (-.8, -.15, .8)[i - 2]) if i > 1 else (s * -.25, .45, -1), seed=60 + i, lift=i < 2)
        for i, (p, q, w) in enumerate((((1.9, 23.6, 2.9), (4.2, 30.4, 5.0), 3), ((4.2, 23.8, 2.7), (8.0, 28.6, 5.2), 3))): a.strap("sway_ruff", (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, f, (0, .3, -1), seed=70 + i, lift=i == 0)
        a.strap("x_body", (s * 3.6, 24.7, -2.4), (s * 5.2, 19.2, -3.7), 3, 1, f, (s * .3, 0, -1), seed=74, lift=1)                          # over the collar bone
        a.strap("sway_mantle_low", (s * 3.0, 22.2, 3.3), (s * 7.6, 11.4, 6.0), 4, 1, f, (0, 0, 1), seed=80); a.strap("sway_mantle_low", (s * 1.2, 21.6, 3.6), (s * 2.7, 9.0, 6.2), 4, 1, f, (0, 0, 1), seed=82, lift=0)
        a.strap("sway_mantle_top", (s * 2.6, 24.4, 3.4), (s * 5.2, 16.4, 5.3), 4, 1, f, (0, 0, 1), seed=85, lift=1)
    a.strap("sway_mantle_top", (0, 24.6, 3.8), (0, 15.6, 5.9), 4, 1, feather(), (0, 0, 1), seed=90, lift=1)
    for i, (c, n, t) in enumerate((((-9.2, 33.4, 1.0), 5, 24), ((10.6, 32.0, -1.0), 4, -18), ((11.6, 14.6, -3.4), 4, 30))):                       # three cut crystals of the card float beside them
        a.one(f"float_shard_{i}", [c[0] - 1, c[1], c[2] - 1], [2, n, 2], {f: ["78"[::-1] if f in ("front", "back") else "77" if f != "top" else "99"] * k for f, k in (("front", n), ("back", n), ("left", n), ("right", n), ("top", 2), ("bottom", 2))}, -.45, [12, 45, t], [c[0], c[1] + n / 2, c[2]], seed=95 + 3 * i, lift=-1)
    return a.save("heavenpiercer_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B, ""), "sway_lapel": ("armorBody", (0, 23, -2.5), "white coat edges, 3 degrees, period 70"), "sway_front": ("armorBody", (0, 12, -3), "the three front cloths swing against each other, 4 degrees, periods 58 to 66"),
             "sway_coat": ("armorBody", (0, 12.5, 2.6), "upper lengths of the coat tails, 4 degrees out, period 76"), "sway_coat_end": ("sway_coat", (0, 7, 5), "lower lengths, 8 degrees, 8 ticks later"), "sway_chain": ("armorBody", (-4, 12, -3), "chain, crystal and gold weight swing 9 degrees, period 40"),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightBoot": (None, (-2, 12, 0), ""), "armorLeftBoot": (None, (2, 12, 0), "")}); T = "armorBody"
    # ---- chest shell: only the crossed leather straps with their gold studs and, in the middle, the crack of light
    front = ["k......k", "gk....k.", ".kk..kg.", "..kkgk..", "...xk...", "...xxgk.", "..xx..kk", "...x...k", "...xx...", "....x...", "........", "........"]
    back = ["k......k", ".k....k.", "..k..k..", "...gg...", "..k..k..", ".k....k.", "k......k"] + ["........"] * 5; side = ["...."] * 5 + ["k..k", "gkkg"] + ["...."] * 5
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": back, "left": side, "right": side}, .3, seed=4)
    # ---- white coat edges with gold veins, a crystal clasp on one side only
    for s in (-1, 1): a.strap("sway_lapel", (s * 3.9, 23.4, -2.7), (s * 4.7, 12.6, -3.3), 2, 1, swap(tail("w", "r", [0, 1] if s < 0 else [1, 0], ((0, 5), (1, 5)))), (s * .25, 0, -1), seed=8, lift=1)
    a.one(T, [2.4, 19.4, -4.9], [3, 3, 1], four(lambda w, h: ["gyg", "ycy", "gyg"] if w > 1 else ["g"] * 3, 3, 3, 1, "g"), .1, [0, -8, 0], [3.9, 21, -4.4], seed=9, lift=1)
    # ---- wide belt, the great gold star with its crystal, chain and crystal on their right, the gold weight on their left
    belt = lambda w: ["g" * w, "k" * w, ("kgk" * w)[:w], "g" * w]; a.one(T, [-4, 11, -2], [8, 4, 4], {f: belt(8 if f in ("front", "back") else 4) for f in ("front", "back", "left", "right")} | {"top": ["gkkkkkkg"] * 4, "bottom": ["kkkkkkkk"] * 4}, .7, seed=13)
    star = ["...y...", "...y...", ".gygyg.", "yyycyyy", ".gycyg.", "...c...", "...y..."]; a.one(T, [-3.5, 9.4, -4.2], [7, 7, 1], {"front": star, "back": star, "left": [".", ".", "g", "g", "g", ".", "."], "right": [".", ".", "g", "g", "g", ".", "."], "top": ["...y..."], "bottom": ["...y..."]}, 0, seed=14, lift=1)
    a.one(T, [-1, 11.9, -4.9], [2, 2, 1], "c", -.1, [0, 0, 45], [0, 12.9, -4.4], seed=15)
    a.strap("sway_chain", (-3.4, 12.4, -3.7), (-5.4, 5.6, -4.2), 1, 1, lambda w, h, d: four(lambda q, b: ["g" if y % 2 else "b" for y in range(b - 3)] + ["c"] * 3, 1, h, 1, "c"), seed=17, inflate=-.1, lift=1)
    a.one("sway_chain", [2.7, 6.2, -4.7], [2, 4, 2], four(lambda q, b: ["gg", "yy", "gg", "bb"], 2, 4, 2, "g"), -.1, [0, 20, 0], [3.7, 10, -3.7], seed=18, lift=1)
    # ---- cloth: red middle with the gold seam, two white fronts, and the coat tails in two lengths, white outside and red inside
    F = "sway_front"; seam = [(2, 2), (2, 3), (2, 5), (1, 7), (2, 6), (2, 7), (3, 7), (2, 8)]; star5 = ((2, 1), (1, 2), (2, 2), (3, 2), (2, 3))
    a.strap(F, (0, 12.0, -3.0), (0, 1.8, -3.7), 5, 1, swap(tail("r", "k", [2, 1, 0, 1, 2], seam)), seed=20)
    for s in (-1, 1): a.strap(F, (s * 3.3, 12.0, -2.7), (s * 5.2, 2.4, -4.0), 4, 1, swap(tail("w", "k", [3, 2, 1, 0] if s < 0 else [0, 1, 2, 3], ((1, 8) if s < 0 else (2, 8), (2, 8) if s < 0 else (1, 8), (1, 7) if s < 0 else (2, 7)))), (s * .35, 0, -1), seed=22 + s, lift=1)
    for i, (x0, x1, x2, w, m, z) in enumerate(((0, .4, 1.6, 6, "r", 0), (-3.6, -6.2, -8.8, 4, "w", -.4), (3.6, 6.4, 9.6, 4, "w", -.4))):
        fr = (x1 * .12, 0, 1); p, q, e = (x0, 12.2, 2.9 + z), (x1, 6.4, 5.2 + z), (x2, 1.6, 8.6 + z); a.strap("sway_coat", p, q, w, 1, lambda w, h, d, m=m: {"front": ["k" * w] * h, "back": [m * w] * h, "left": [m] * h, "right": [m] * h, "top": ["g" * w]}, (0, 0, -1), seed=30 + i, lift=int(m == "w"))
        a.strap("sway_coat_end", q, e, w, 1, tail(m, "r" if m == "w" else "k", [1, 0, 0, 1, 2, 3] if i == 0 else [2, 1, 0, 0] if x2 < 0 else [0, 0, 1, 2], star5), (0, 0, -1), seed=34 + i, lift=int(m == "w"))
    for s in (-1, 1): a.strap("sway_coat", (s * 4.6, 12.2, .4), (s * 6.6, 3.2, 1.6), 4, 1, tail("r", "k", [0, 1, 1, 0], ((1, 6), (2, 6), (1, 7), (2, 7))), (-s, 0, .1), seed=38)
    # ---- dark bracers with a raised gold feather plate, boots with a folded gold top
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        x = -8 if s < 0 else 4; band = lambda w, h: ["g" * w, "k" * w, "kgk" + "k" * (w - 3), "k" * w, "g" * w]
        a.one(b, [x, 14, -2], [4, 5, 4], four(band, 4, 5, 4), .4, seed=40); a.strap(b, (s * 8.7, 13.8, 0), (s * 9.1, 19.6, 0), 3, 1, feather(s < 0), (s, 0, 0), seed=42, lift=1)
        c = "armorRightBoot" if s < 0 else "armorLeftBoot"; a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 6, 4], four(lambda w, h: ["gyyg", "kggk", "kkkk", "kkkk", "gkkg", "gggg"], 4, 6, 4) | {"bottom": ["bbbb"] * 4}, .4, seed=44)
    return a.save("heavenpiercer_armour"), a

if __name__ == "__main__":
    skin(); p = parts(); q, _ = armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}")
    motion = {}
    for f in ("parts", "armour"):
        for b in json.load(open(os.path.join(OUT, f"heavenpiercer_{f}.geo.json")))["minecraft:geometry"][0]["bones"]:
            if b["name"].startswith(("sway_", "float_")): motion[b["name"]] = {"file": f, "cubes": len(b["cubes"])}
    json.dump(motion, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); assert n <= 80, "SUR limit is 80 cubes"; assert g < .05
