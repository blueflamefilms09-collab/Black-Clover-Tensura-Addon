"""Tempest Archon, new look (PREVIEW, not in the mod): skin, storm hair, crown of ruins and drums, toga, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (groups.txt). The strap builder (class Kit) is the one of ../../heavenpiercer/source/build_look.py."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

BOLT = ["#ffc845", "#ffdf7e", "#fff0b8", "#fffbe6", "#fffdf2"]          # the gold lightning over the eyes
STORM = ["#4f8dff", "#7db2ff", "#aed4ff", "#dcefff", "#f6fbff"]         # the blue lightning in the stone; the glow masks take these two rows and nothing else
MATS = {"s": ["#4b2a24", "#6d412e", "#8d5a3a", "#a9714a", "#c48f60"], "b": ["#141742", "#1f2669", "#2d3897", "#4150bd", "#6679de"], "w": ["#8481ad", "#adabcf", "#d3d2e7", "#ecebf6", "#fbfaff"],
        "g": ["#6b3f14", "#a3691f", "#d99a2e", "#f4c651", "#ffe99a"], "k": ["#0f1026", "#181a3a", "#232650", "#313668", "#454b86"], "m": ["#847f8c", "#aaa5ab", "#cbc6c4", "#e4ded4", "#f5efe0"],
        "o": ["#4a2c1c", "#6a4226", "#8d5b33", "#ac7746", "#c9965f"], "x": BOLT, "c": STORM, "h": ["#7a78a6", "#a3a1c8", "#cbcae3", "#e7e6f4", "#ffffff"]}
for l, c in {"0": "#7a78a6", "1": "#a3a1c8", "2": "#cbcae3", "3": "#e7e6f4", "4": "#ffffff", "5": "#6b3f14", "6": "#a3691f", "7": "#d99a2e", "8": "#f4c651", "9": "#ffe99a", "X": BOLT[1], "Y": BOLT[3], "C": STORM[1], "D": STORM[3], "N": "#141742", "M": "#2d3897", "L": "#4150bd"}.items(): MATS[l] = [c] * 5     # flat tones: hair 0-4, gold 5-9, light X Y C D, blue N M L

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", BOLT[0], BOLT[1], "#2a1512"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):
        for x in range(8):
            F(x, y, ("23323323"[x], 2) if y < 1 else ("s", 2 if x in (0, 7) or y > 5 else 3)); s.px("head", "front", x, y, None, over=True)
    for x in range(8): F(x, 1, ("12133121"[x], 2) if x in (0, 1, 6, 7) else ("s", 4 if x in (3, 4) else 3))
    F(0, 2, ("1", 2)); F(7, 2, ("1", 2))
    for f in ("right", "left", "back"):                                       # hair combed back; the ear stays free
        for x in range(8):
            b = x if f == "right" else 7 - x                                    # 0 = back edge, 7 = beside the face
            for y in range(8):
                hair = f == "back" and y < 7 or f != "back" and y < (7, 7, 6, 4, 3, 3, 3, 4)[b]; c = "12321232"[x]
                s.px("head", f, x, y, (c, 2) if hair else ("s", 2 if y < 6 else 1)); s.px("head", f, x, y, ("3" if c == "2" else "2", 2) if hair and x % 2 and y < 6 else None, over=True)
        if f != "back": e = 3 if f == "right" else 4; s.px("head", f, e, 4, ("s", 4)); s.px("head", f, e, 5, ("s", 3))
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("23232323"[x], 2)); s.px("head", "top", x, y, None, over=True)
    # brows, eyes of white light in a dark lid, a firm mouth, a close-trimmed white beard along the jaw (painted, nothing hangs)
    for a, b in ((1, 2), (6, 5)):
        F(a, 3, "#2a1512"); F(b, 3, "#2a1512"); F(a, 4, "#ffffff"); F(b, 4, BOLT[1]); F(a, 2, ("3", 2)); F(b, 2, ("2", 2))
    F(0, 4, ("s", 1)); F(7, 4, ("s", 1)); F(3, 6, ("s", 1)); F(4, 6, ("s", 1)); F(3, 5, ("s", 2)); F(4, 5, ("s", 2))
    for x in range(8): F(x, 7, ("23433432"[x], 2))
    for x in (0, 7): F(x, 6, ("2", 2)); F(x, 5, ("1", 2))
    for x in (1, 6): F(x, 6, ("s", 2)); F(x, 5, ("s", 2))
    for f, xs in (("right", (7, 6, 5)), ("left", (0, 1, 2))):
        for i, x in enumerate(xs): s.px("head", f, x, 7, (str(3 - i), 2)); s.px("head", f, x, 6, (str(2 - min(i, 1)), 2)) if i < 2 else None
    for f, m in (("right", 7), ("left", 0)):                                   # the lightning on the temples
        for x, y in ((0, 3), (1, 4), (2, 4), (3, 3), (4, 3), (3, 5)): s.px("head", f, abs(m - x), y, BOLT[1] if x < 3 else BOLT[0]); s.px("head", f, abs(m - x), y, None, over=True)
    # a fitted royal-blue shirt with a gold neck, wide dark trousers, white leg wraps with gold straps, sandals
    B, G = "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "gggg|gggggggg|gggg|gggggggg"; s.strip("body", ["bbbb|bbssssbb|bbbb|bbbbbbbb", "bbbb|bbbssbbb|bbbb|bbbbbbbb"] + [B] * 8 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2, seed=11, folds=.2); s.cap("body", "top", ["bbbbbbbb"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    N = "....|........|....|........"; s.strip("body", ["....|gg....gg|....|........", "....|.gg..gg.|....|........", "....|..gggg..|....|........"] + [N] * 9, over=True, seed=9)
    S, U = "ssss|ssss|ssss|ssss", "bbbb|bbbb|bbbb|bbbb"; s.strip("arm_r", [U] * 4 + [S] * 8, seed=5, folds=0); s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    for arm in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for y in range(4, 12):
                for x in range(4): s.px(arm, f, x, y, ("s", 1 if y in (4,) else 2 if x in (0, 3) or y == 11 else 3))
    s.strip("arm_r", ["....|....|....|...."] * 3 + ["gggg|gggg|gggg|gggg"] + ["....|....|....|...."] * 8, over=True, seed=4)
    W, K, Y = "wwww|wwww|wwww|wwww", "kkkk|kkkk|kkkk|kkkk", "gggg|gggg|gggg|gggg"; s.strip("leg_r", [K] * 6 + [Y, W, W, W, W] + ["oooo|oooo|oooo|oooo"], seed=6, folds=.15); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["oooo"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 5 + ["gggg|gggg|gggg|gggg", M, "g...|g..g|...g|g..g", ".gg.|.gg.|.gg.|.gg.", "g...|g..g|...g|g..g", M, "gggg|gggg|gggg|gggg"], over=True, seed=12)
    s.save(os.path.join(OUT, "tempest_archon.png"))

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
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv, _) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in BOLT + STORM}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, and each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [rows[0]] * d, "bottom": [rows[-1]] * d} if top else {})
def strand(tone=1, shine=-1, cut=0, flip=False, cuff=False):
    """one lock of wind hair: light middle, darker edges, a shine band; tone 0 = under-hair .. 2 = lit; cut = ends in a point that many pixels long; cuff = a gold ring near the end"""
    e, c, h = ("012", "123", "234")[tone]
    def fn(a, b):
        R = [[e if x == a - 1 or x == 0 and a > 3 else h if x == (1 if a > 3 else 0) else c for x in range(a)] for y in range(b)]
        if 0 <= shine < b:
            for x in range(a): R[min(b - 1, shine + x % 2)][x] = "4"
        if cuff: R[-3] = list("8" * a); R[-2] = list("6" * a)
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h_, d: sheet(fn(w, h_), d, e)
def cloth(m, inn, miss, clouds=(), hem="8"):
    """hanging cloth: a gold hem cut on the slant, `inn` = the side that lies inward, clouds = gold cloud pixels counted from the hem (x, rows up)"""
    def fn(q, side):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for x, y in (clouds if side else ()):
                if x < a and y < b: R[b - 1 - y][x] = "78"[y > 2]
            for c in range(a):
                e = b - 1 - miss[c % len(miss)]; R[e][c] = hem
                for y in range(e + 1, b): R[y][c] = "."
            return ["".join(r) for r in R]
        return f
    def art(w, h, d):
        o = fn(m, True)(w, h); i = [r[::-1] for r in fn(inn, False)(w, h)]; return {"front": o, "back": i, "right": [r[0] * d for r in o], "left": [r[-1] * d for r in o], "top": [m * w] * d}
    return art

def parts():
    HP = (0, 24, 0); RING = (0, 36.2, .6)
    a = Kit({"x_head": (None, HP, ""), "sway_hair_root": ("x_head", (1, 31, 4.5), ""), "sway_hair_mid": ("sway_hair_root", (8, 33, 9), ""), "sway_hair_low": ("x_head", (0, 28, 5), ""), "sway_braids": ("x_head", (0, 28, -3.5), ""), "sway_earrings": ("x_head", (0, 27, 0), ""), "float_crown": ("x_head", RING, ""), "float_drums": ("x_head", (0, 42, 11), "")}); H = "x_head"
    # ---- light: the eyes, a jagged streak of gold lightning; it runs on over the temples as paint on the skin
    a.one(H, [-4, 26, -4], [8, 3, 1], {"front": ["........", ".YX..XY.", "........"]}, .05)
    # ---- hair: four locks combed off the brow, each rising into the wind and falling back
    for x, w, t, up, y in ((-3.2, 3, 0, 33.2, 31.7), (-1.0, 3, 1, 34.0, 32.1), (1.4, 3, 2, 34.3, 32.2), (3.4, 3, 1, 33.5, 31.8)):
        a.strap(H, (x, y, -4.6), (x * .95 + .6, up, -.6), w, 1, strand(t, 1), (0, 1, -.3), over=.9, seed=2); a.strap(H, (x * .95 + .6, up + .1, -.8), (x * .7 + 1.6, up - 1.2, 5.6), w, 2, strand(t), (0, 1, 0), over=.9, seed=3)
    for p, q, w, t, c in (((-.8, 32.9, -4.4), (-4.0, 30.0, -5.0), 2, 1, 0), ((.4, 33.0, -4.5), (4.0, 30.3, -5.1), 3, 2, 3), ((3.0, 32.6, -4.3), (5.6, 28.4, -4.7), 2, 1, 0)): a.strap(H, p, q, w, 1, strand(t, 1, c, q[0] > 0), (q[0] * .06, .3, -1), seed=4)
    for s in (-1, 1): a.strap(H, (s * 4.4, 31.2, -4.0), (s * 5.2, 28.4, 4.6), 3, 1, strand(0 if s < 0 else 1, 2, 2, s > 0), (s, .35, 0), seed=5)
    R, M = "sway_hair_root", "sway_hair_mid"
    # the storm mane: four long locks torn to their left by one gust, each with a wave in it and a curled end
    for t, ws, p in ((2, (5, 5, 4, 3, 2), [(.8, 32.6, 4.4), (4.6, 34.8, 8.6), (9.0, 34.2, 12.4), (13.4, 31.0, 14.6), (17.4, 30.4, 15.8), (21.0, 33.0, 16.4)]),
                     (1, (5, 5, 4, 3, 2), [(1.0, 31.0, 4.8), (4.8, 31.2, 9.0), (8.4, 27.8, 12.0), (11.2, 23.4, 13.4), (15.0, 20.8, 14.4), (19.0, 21.6, 14.8)]),
                     (0, (5, 4, 2), [(.6, 29.4, 5.0), (3.6, 27.0, 9.0), (6.8, 21.0, 11.4), (10.6, 15.4, 12.6)]),
                     (2, (3, 2), [(9.6, 34.4, 12.0), (13.2, 36.8, 13.6), (17.0, 36.6, 14.8)]),                                  # two side locks fork off the big ones, so the mane frays instead of ending in arms
                     (1, (3, 2), [(8.6, 28.6, 12.2), (13.0, 27.2, 14.0), (17.4, 26.0, 15.4)])):
        n = len(ws)
        for j in range(n): a.strap(R if j < 2 and n > 2 else M, p[j], p[j + 1], ws[j], 1 if j == n - 1 else 2, strand(t, 1 if j == 1 else -1, 0, True), (-.35, .7, 1), over=1.1, seed=7)
    L = "sway_hair_low"                                                       # what the wind has not caught: under-hair down the back
    for x, q, t, w, my, mz in ((-2.8, (-5.6, 15.4, 6.6), 0, 3, 23.0, 5.8), (-.2, (-1.2, 11.4, 8.8), 1, 4, 21.6, 7.4), (3.0, (4.6, 14.4, 7.6), 0, 4, 22.8, 6.2)): m = (x * 1.2, my, mz); a.strap(L, (x, 30.2, 4.4), m, w, 2, strand(t, 5 if t else 2), (x * .1, 0, 1), seed=8); a.strap(L, m, q, w, 1, strand(t, -1, 4, x > 0), (x * .1, 0, 1), over=1.2, seed=9)
    # ---- two thin braids beside the face with gold cuffs, gold hoops in the ears
    br = lambda w, h, d: four(lambda q, b: ["88"[:q] if y in (b - 4, 3) else "66"[:q] if y == b - 3 else ("32" if y // 2 % 2 else "13")[:q] for y in range(b)], w, h, d, "2")
    for s, q in ((-1, (-6.4, 17.6, -3.4)), (1, (6.7, 19.0, -3.6))): a.strap("sway_braids", (s * 5.0, 28.0, -1.8), q, 2, 1, br, seed=10)
    hoop = ["888", "8.8", "868"]
    for s in (-1, 1): a.one("sway_earrings", [s * 4.9 - .5, 23.6, -1.2], [1, 3, 3], {"right": hoop, "left": hoop, "front": ["8", "8", "6"], "back": ["8", "8", "6"]}, -.1)
    fly = [(4.4, 28.4, 3.6), (8.8, 25.6, 6.6), (12.6, 22.0, 8.8), (17.4, 21.6, 10.0)]                                   # and a third braid that the wind has taken
    for j in range(3): a.strap(R if j == 0 else M, fly[j], fly[j + 1], 2, 2 - (j == 2), br, (-.25, .55, 1), over=.6, seed=11 + j)
    # ---- the broken crown: five pieces of one marble and gold ring, each broken off at another height; it circles above the hair and touches nothing
    cx, cy, cz = RING; r = 6.7
    ruins = (["...9...", "..989..", ".m888m.", "mmmcmmm", "mmcLcmm", "9999999", "7777777"], [".......", "mm.....", "mmm..m.", "mmmc.mm", "mmcmmm.", "999999.", "77777.."], ["....m..", "...mmm.", "m.mmcm.", "mmmcmmm", "mmcmmmm", "9999999", ".777777"],
             ["..m....", ".mmm...", ".mcmm..", "mmmcm.m", "mmmmcmm", "9999999", "777777."], [".......", ".....mm", ".m..mmm", "mm.cmmm", ".mmmcmm", ".999999", "..77777"])
    for i, art in enumerate(ruins):
        t = math.radians(72 * i); n = (math.sin(t), 0, -math.cos(t)); yaw = math.degrees(math.atan2(n[0], -n[2])); c = [cx + n[0] * r, cy + (0, .5, -.3, .4, -.2)[i], cz + n[2] * r]
        a.one("float_crown", [c[0] - 3.5, c[1], c[2] - 1], [7, 7, 2], sheet(art, 2, "m"), .05, euler(frame((-n[0] * .16, -1, -n[2] * .16), n)), c, lift=1)
    # ---- the three storm drums of the card in an arch behind the crown, lightning running from drum to drum. Two boxes turned 45 degrees against each other make one round drum: gold hoops, blue body, a pale skin with the two gold commas
    side = lambda q, b: ["..999..", "..MNM..", "..N8N..", "..888.."]; D = ((-9.8, 43.2, 10.6), (0, 48.4, 11.4), (9.8, 43.2, 10.6))
    face = ["..999..", ".977m9.", "977mmm9", "97mm779", "9mmm779", ".9m779.", "..999.."]; rim = ["..999..", ".......", "9.....9", "9.....9", "9.....9", ".......", "..999.."]      # seven wide with three painted: a true octagon
    for c, lean in zip(D, (-.35, 0, .35)):
        c = np.array(c); F = frame(-np.array((lean * .6, -.25, -1.)), (0, 1, 0)); T = np.array([[1, 0, 1], [0, 2 ** .5, 0], [-1, 0, 1]]) / 2 ** .5
        for E, top, inf in ((F, face, -.4), (F @ T, rim, -.38)): a.one("float_drums", list(c - (3.5, 2, 3.5)), [7, 4, 7], four(side, 7, 4, 7) | {"top": top, "bottom": top}, inf, euler(E), list(c))
    bolt = ["....C", "..CCD", ".DC..", "..DC.", "CC..."]
    for s in (-1, 1): c = [s * 5.0, 46.0, 11.0]; a.one("float_drums", [c[0] - 2.5, c[1] - 2.5, c[2] - .5], [5, 5, 1], sheet(bolt if s < 0 else [q[::-1] for q in bolt], 1), -.1, [0, 0, 0], c)
    return a.save("tempest_archon_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B, ""), "sway_front": ("armorBody", (0, 12, -3), ""), "sway_tassels": ("armorBody", (-3, 11, -4), ""), "sway_mantle": ("armorBody", (3, 23, 3), ""), "sway_mantle_low": ("sway_mantle", (3, 13, 6), ""), "sway_train": ("armorBody", (0, 12, 3), ""),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), "")}); T = "armorBody"
    # ---- the toga: two white folds from their left shoulder to the right hip in front, one and down the back, over the blue shirt
    fold = lambda w, h, d: sheet(["8" + "w" * (w - 1)] * h, d, "w"); back = lambda w, h, d: sheet(["w" * (w - 1) + "8"] * h, d, "w")
    a.strap(T, (3.4, 24.2, -2.5), (-2.8, 12.0, -2.9), 5, 1, fold, (0, .1, -1), seed=3, lift=1); a.strap(T, (.6, 23.8, -2.3), (-4.2, 15.0, -2.6), 3, 1, lambda w, h, d: sheet(["w" * w] * h, d, "w"), (0, .1, -1), seed=4); a.strap(T, (3.2, 24.2, 2.5), (-3.2, 12.0, 2.9), 5, 1, back, (0, 0, 1), seed=5)
    # ---- the collar of gold discs with its blue stones
    neck = ["98.88.89", "78MNNM87", ".78LL87.", "..7887.."]; a.one(T, [-4, 19.4, -3.9], [8, 4, 1], sheet(neck, 1, "g"), .12, [-4, 0, 0], [0, 24, -3.4])
    # ---- belt, the sun with the storm-blue stone, two chains with gold tassels
    belt = lambda q, h: ["g" * q, "b" * q, "b" * q, "g" * q]; a.one(T, [-4, 10, -2], [8, 4, 4], four(belt, 8, 4, 4), .75, seed=6)
    sun = ["....9....", ".9..9..9.", "..98889..", "..87778..", "998777899", "..87778..", "..98889..", ".9..9..9.", "....9...."]; a.one(T, [-4.5, 7.6, -4.4], [9, 9, 1], sheet(sun, 1), .05); a.one(T, [-1.5, 10.6, -5.0], [3, 3, 1], sheet(["LDL", "MCL", "NML"], 1, "M"), -.2)
    for x, y, z in ((-4.6, 7.0, -4.8), (-2.6, 5.0, -5.2)):
        a.strap("sway_tassels", (x + .4, 10.6, -4.2), (x, y, z), 1, 1, lambda w, h, d: four(lambda q, b: ["8" if k % 2 else "6" for k in range(b)], w, h, d), over=0, inflate=-.12); a.one("sway_tassels", [x - 1, y - 3, z - 1], [2, 3, 2], four(lambda q, b: ["66", "98", "87"], 2, 3, 2, "7"), -.1)
    # ---- the skirt: a blue middle cloth with the gold cloud, white cloths beside it, blue at the hips
    cl = [(1, 2), (2, 2), (3, 2), (4, 2), (1, 3), (4, 3), (2, 4), (3, 4), (0, 1), (5, 1)]
    a.strap("sway_front", (0, 11.6, -2.7), (0, 1.0, -3.9), 6, 1, cloth("b", "k", [2, 1, 0, 0, 1, 2], cl), seed=10)
    for s in (-1, 1): a.strap("sway_front", (s * 3.6, 11.8, -2.5), (s * 5.4, 1.6, -4.2), 4, 1, cloth("w", "w", [3, 2, 1, 0] if s < 0 else [0, 1, 2, 3], [(1, 3), (2, 3)]), (s * .4, 0, -1), seed=12 + s, lift=1); a.strap("sway_front", (s * 4.4, 11.8, .2), (s * 7.4, 1.8, .6), 5, 1, cloth("b", "k", [1, 0, 0, 1, 2], [(1, 2), (2, 2), (3, 2), (1, 3), (3, 4), (2, 4)]), (s, .2, 0), seed=15 + s)
    # ---- the train behind, white between blue
    for x, x1, m, z in ((-3.2, -5.6, "w", 0), (0, -.4, "b", .5), (3.2, 5.0, "w", 0)): a.strap("sway_train", (x, 12, 2.6 + z), (x1, 1.0, 6.6 + z), 5, 1, cloth(m, "k" if m == "b" else "w", [2, 1, 0, 1, 2], [(1, 2), (2, 3), (3, 2)]), (x1 * .05, 0, 1), seed=20, lift=int(m == "w"))
    # ---- the great blue mantle over their left shoulder, two lengths, blown outward, with the gold cloud border of the card
    big = [(0, 2), (1, 2), (2, 3), (3, 4), (3, 5), (2, 5), (1, 4), (4, 2), (5, 2), (5, 3)]
    for p, q, e, w, n in (((3.6, 24.6, 3.0), (6.4, 14.0, 6.6), (10.6, 4.0, 9.4), 6, (.2, .2, 1)), ((8.0, 24.0, 2.6), (12.2, 14.8, 5.4), (17.6, 7.0, 7.4), 6, (.5, .3, 1))):
        a.strap("sway_mantle", p, q, w, 1, lambda w, h, d: sheet(["b" * (w - 1) + "8"] * h, d, "b"), n, seed=24); a.strap("sway_mantle_low", q, e, w, 1, cloth("b", "w", [0, 0, 1, 1, 2, 3], big), n, seed=26)
    # ---- arms: gold shoulder plates (theirs left has a flared second plate), broad bracers with dark windows
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        a.one(b, [-8 if s < 0 else 4, 21.4, -2], [4, 3, 4], four(lambda w, h: ["9999", "8NN8", "7887"], 4, 3, 4, "8"), .5); a.one(b, [-8 if s < 0 else 4, 15.4, -2], [4, 3, 4], four(lambda w, h: ["9889", "N8MN", "8778"], 4, 3, 4, "8"), .4)
    a.one("armorLeftArm", [4, 24.6, -2.5], [6, 2, 5], four(lambda w, h: ["9" * w, "7" * w], 6, 2, 5, "8"), .2, [0, 0, -18], [4, 25, 0])
    return a.save("tempest_archon_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}")
    assert n <= 85, "85 cubes were allowed for this look"; assert g < .05
