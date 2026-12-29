"""Granite Warden, new look (PREVIEW, not in the mod): skin, hood, beard, fur, stone armour, cloth, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). Every colour is a flat step of a ramp: capital letters and digits below, no shading noise."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "granite_warden"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

RAMP = {"s": ["#4e2a1e", "#6f3e28", "#925736", "#b0724a", "#cc9466"], "b": ["#83768a", "#b0a2b0", "#d6cad3", "#f0e8ee", "#fffcfd"], "t": ["#3b3340", "#574e5a", "#776d78", "#978d96", "#bab0b6"],
        "y": ["#5e3816", "#94601f", "#c78d31", "#ecbf56", "#ffe79c"], "p": ["#2a1030", "#431748", "#612365", "#80348a", "#a552ae"], "c": ["#4f1aa3", "#7a35dd", "#a45cff", "#cd98ff", "#f4e2ff"],
        "r": ["#80706a", "#aa9990", "#cdbfb4", "#e8ddd1", "#fbf5ec"], "d": ["#17111c", "#241a2a", "#35283a", "#4a3a4c", "#625060"]}
FLAT = dict(zip("s b t y p c r d".split(), ("klmno", "12345", "ABCDE", "FGHIJ", "PQRST", "VWXYZ", "fghij", "uvwxz")))
MATS = {**RAMP, "h": RAMP["b"], **{ch: [RAMP[m][i]] * 5 for m, cs in FLAT.items() for i, ch in enumerate(cs)}}
HOT = {tuple(int(RAMP["c"][i][k:k + 2], 16) for k in (1, 3, 5)) for i in (3, 4)}                         # the two light steps of the crystal give light, nothing else

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#5a2a9c", "#b88cf0", "#2a1712", "#b9aec2"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for f in ("right", "left", "back", "front", "top"):
        for x in range(8):
            for y in range(8): s.px("head", f, x, y, ("p", 1 if f != "front" else 0)); s.px("head", f, x, y, None, over=True)
    for y in range(1, 8):                                                        # brown weathered face, wrinkles over the nose, hollow cheeks
        for x in range(8): F(x, y, ("s", 1 if x in (0, 7) or y == 1 else 2))
    for x, y, l in ((2, 1, 2), (5, 1, 2), (3, 2, 3), (4, 2, 3), (3, 3, 1), (4, 3, 1), (1, 6, 3), (6, 6, 3), (1, 2, 3), (6, 2, 3), (2, 2, 3), (5, 2, 3), (0, 3, 1), (7, 3, 1)): F(x, y, ("s", l))
    for a, b in ((1, 2), (6, 5)): F(a, 3, "#2a1712"); F(b, 3, "#2a1712"); F(a, 4, "#ffffff"); F(b, 4, "#8a3cf0"); F(a, 5, "#efe8f6"); F(b, 5, "#d8aaff")
    for x in range(8):                                                           # the beard starts on the skin, so no gap opens under the cubes
        F(x, 7, ("b", (1, 2, 3, 2, 2, 3, 2, 1)[x]))
        if x in (0, 7): [F(x, y, ("b", 1 + y % 2)) for y in (6,)]                       # brown skin stays beside the eyes
    for x, y in ((0, 6), (0, 7), (7, 6), (7, 7), (1, 7), (6, 7), (2, 7), (5, 7)): s.px("head", "front", x, y, ("b", 3 - y % 2), over=True)
    for f in ("right", "left"):                                                  # grey hair over the ears in the shadow of the hood
        for x in range(8):
            near = x > 3 if f == "right" else x < 4
            for y in range(8):
                if near and y > 1: s.px("head", f, x, y, ("b", (x + y // 2) % 3)); y % 2 and s.px("head", f, x, y, ("b", 1 + x % 2), over=True)
    s.strip("body", ["pppp|pppppppp|pppp|pppppppp"] * 2 + ["tttt|tttttttt|tttt|tttttttt"] * 8 + ["dddd|dddddddd|dddd|dddddddd"] * 2, seed=3, folds=.1); s.cap("body", "top", ["pppppppp"] * 4); s.cap("body", "bottom", ["dddddddd"] * 4)
    N = "....|........|....|........"; s.strip("body", ["yyyy|yyyyyyyy|yyyy|yyyyyyyy"] + [N] * 11, over=True, seed=9)
    P, D, T, Y = ("|".join([m * 4] * 4) for m in "pdty"); E = "|".join(["...."] * 4)
    s.strip("arm_r", [P] * 6 + [Y] + [D] * 2 + [T] * 3, seed=5, folds=.25); s.cap("arm_r", "top", ["pppp"] * 4); s.cap("arm_r", "bottom", ["tttt"] * 4)
    s.strip("arm_r", [E] * 3 + ["pppp|p.pp|pppp|pp.p", "yyyy|yyyy|yyyy|yyyy", "y..y|y..y|y..y|y..y"] + [E] * 6, over=True, seed=4, lift=1)
    s.strip("leg_r", [P] * 3 + [D] * 4 + [T] * 5, seed=6, folds=.2); s.cap("leg_r", "top", ["dddd"] * 4); s.cap("leg_r", "bottom", ["tttt"] * 4)
    s.strip("leg_r", [E] * 5 + ["yyyy|yyyy|yyyy|yyyy", "t.tt|tt.t|t.tt|tt.t"] + [E] * 5, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes (method of ../../heavenpiercer/source/build_look.py)
def euler(R):
    if abs(R[2, 0]) > .9999: return [0., 90. * -np.sign(R[2, 0]), round(math.degrees(math.atan2(R[0, 1], R[1, 1])), 2)]       # looks straight to a side: the general formula has no answer there
    return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
V3 = lambda *v: np.array(v, float)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, bone, o, size, art, inflate=0, rot=None, pivot=None): self.box(bone, o, size, art(*size), inflate, rot, pivot, mirror=False)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), inflate=0):
        """a cube from p (its root and turning point) to q, `front` = where its face looks"""
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p))); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), inflate, euler(frame(q - p, front)), list(p), mirror=False)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); a = np.asarray(self.img); hot = np.isin(a[..., :3] @ [65536, 256, 1], [r << 16 | g << 8 | b for r, g, b in HOT]) & (a[..., 3] > 0); g = a.copy(); g[~hot] = 0; Image.fromarray(g).save(stem + "_glow.png")
        return sum(map(len, self.cubes.values())), int(hot.sum()), int((a[..., 3] > 0).sum())

# ------------------------------------------------------------------ materials as pictures
def six(front, side=None, back=None, top=None, bottom=None): return {"front": front, "back": back or [r[::-1] for r in front], **({"left": side, "right": side} if side else {}), **({"top": top} if top else {}), **({"bottom": bottom} if bottom else {})}
def edge(rows, d): return {"right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]}
def thin(rows, d, top, back=None): return {"front": rows, "back": back or [r[::-1] for r in rows], **edge(rows, d), "top": [top * len(rows[0])] * d}
def slab(a, b, k=0, trim=""):
    """one hewn stone: lit upper edge, dark lower edge, a few pits and chips that never repeat; trim = a gold band on "t"op or "b"ottom"""
    R = [["E" if y == 0 else "A" if y == b - 1 else "D" if x == 0 or y == 1 else "B" if x == a - 1 else "C" for x in range(a)] for y in range(b)]
    for i in range(a * b // 9): x, y = (i * 5 + k * 3 + 1) % a, (i * 7 + k * 5 + 2) % b; R[y][x] = "BDAD"[(i + k) % 4] if 0 < y < b - 1 else R[y][x]
    if "t" in trim: R[0] = ["J" if x % 4 == 1 else "I" for x in range(a)]
    if "b" in trim: R[-1] = ["H" if x % 3 else "I" for x in range(a)]
    return ["".join(r) for r in R]
def stone(k=0, trim=""): return lambda w, h, d: six(slab(w, h, k, trim), slab(d, h, k + 2, trim), slab(w, h, k + 4, trim), slab(w, d, k + 1), ["B" * w] * d)
def tiles(k=0):
    """roof stones: separate shingles three wide with uneven gold-tipped ends"""
    def f(a, b):
        miss = lambda x: (0, 1, 0, 1)[(x // 3 + k) % 4]; return ["".join("." if y > b - 1 - miss(x) else "A" if x % 3 == 2 and x < a - 1 else "HI"[x % 2] if y == b - 1 - miss(x) else "E" if y == 0 else "DCB"[x % 3] if (x + 2 * y + k) % 7 else "B" for x in range(a)) for y in range(b)]
    return lambda w, h, d: thin(f(w, h), d, "D")
def bricks(a, b, k=0):
    """courses of stone tiles three high, joints of dark plum, each tile lit along its top"""
    return ["".join("A" if y % 3 == 2 or (x + 2 * (y // 3) + k) % 4 == 3 else "E" if y % 3 == 0 and (x * 3 + y) % 5 == 0 else "D" if y % 3 == 0 else "CB"[(x + y + k) % 5 == 0] for x in range(a)) for y in range(b)]
def lock(tone=0, tip=0, flip=False, shine=False):
    """one lock of the beard: light middle, shaded edges, ends in a point `tip` pixels long"""
    e, m, l = ("134", "345", "123")[tone]
    def fn(w, h, d):
        R = [[e if x == w - 1 and w > 1 or w > 5 and x % 3 == 2 and y > 1 else l if (x + (y // 4) % 2) % 3 == (1 if w > 2 else 0) else m for x in range(w)] for y in range(h)]
        if shine: R[1] = [l] * w
        for x in range(w):
            c = round(tip * (abs(x - (w - 1) / 2) * 2 / max(1, w - 1) if flip is None else x / max(1, w - 1)))
            for y in range(h - min(h - 1, c), h): R[y][x] = "."
        rows = ["".join(r[::-1] if flip else r) for r in R]; return thin(rows, d, m)
    return fn
def knot(k):
    """one turn of a braid: the strand runs slantwise over it"""
    P = ["3455", "2345", "1344", "1234"]                                           # one plump lobe: light on its outer shoulder, a dark groove where it dives under the next one
    def f(a, b): R = [P[min(3, y)] for y in range(b - 1)] + ["1111"]; return [(q if k % 2 else q[::-1])[:a] for q in R]
    return lambda w, h, d: six(f(w, h), f(d, h), None, ["4" * w] * d, ["1" * w] * d)
def whisker(w, h, d):
    """half a moustache: bright on top, one dark line below, ends in a point"""
    R = ["5" * w if y < h - 1 else "5" + "." * (w - 1) for y in range(h)]; return thin(R, d, "5") | {"left": ["1" * d] * h, "right": ["1" * d] * h}
def ring(w, h, d): f = lambda a: ["I" * a, "".join("JF"[x % 2] for x in range(a)), "G" * a][:h]; return six(f(w), f(d), None, ["H" * w] * d, ["G" * w] * d)
def fur(k=0, w0=0):
    """white-beige fur in tufts: ragged lower edge, darker towards the root of every tuft"""
    def fn(w, h, d):
        miss = [(0, 1, 3, 1, 0, 2)[(x + k) % 6] for x in range(w)]; R = ["".join("." if y >= h - miss[x] else "g" if y == h - miss[x] - 1 and miss[x] else "jihi"[(x + k) % 4] if (x + y + k) % 5 else "h" for x in range(w)) for y in range(h)]
        return thin(R, d, "i") | {"right": ["".join("ih"[(x + y) % 2] for x in range(d)) for y in range(h)], "left": ["".join("ih"[(x + y) % 2] for x in range(d)) for y in range(h)], "top": ["".join("jih"[(x + y * 2 + k) % 3] for x in range(w)) for y in range(d)]}
    return fn
def hood(front_col, cut=False, hem=False):
    """plum cloth: long folds, one gold line behind the rim (front_col 0 = the rim is the first column)"""
    def fn(w, h, d):
        def row(y):
            r = ["PQRQRRQSRQRQ"[(x + (y > h // 2)) % 12] for x in range(w)]
            if hem and y >= h - 3: r = ["I" if (x % 4 in (0, 3)) == (y == h - 1) and y > h - 3 or (y == h - 2 and x % 4 in (1, 2)) else c for x, c in enumerate(r)]
            if front_col is not None: r[2 if front_col == 0 else -3] = "IH"[y % 2]
            return "".join(r)
        R = [row(y) for y in range(h)]
        if hem: c = w // 2; [R.__setitem__(5 + y, R[5 + y][:c - 1 - y] + "I" + R[5 + y][c - y:c + y] + "I" + R[5 + y][c + y + 1:]) for y in range(4)]        # the mountain sign on the back of the hood
        if cut: R = ["." * max(0, 4 - y) + r[max(0, 4 - y):w - max(0, 4 - y)] + "." * max(0, 4 - y) for y, r in enumerate(R)]
        return thin(R, d, "." if cut else "R", ["P" * w if not cut else "".join("." if c == "." else "P" for c in r)[::-1] for r in R])
    return fn
def rim(flip=False):
    """gold edge outside, a plum band with gold stitches inside it"""
    def fn(w, h, d): R = ["I" + "SSIR"[y % 4] + "" if not flip else "SSIR"[y % 4] + "I" for y in range(h)]; return thin(R, d, "I") | {"left": ["HI"[y % 2] * d if not flip else "Q" * d for y in range(h)], "right": ["Q" * d if not flip else "HI"[y % 2] * d for y in range(h)]}
    return fn
def banner(point, diamond=False, m="RSR"):
    """a hanging cloth: gold border, pointed end, the gold diamond of the card"""
    def fn(w, h, d):
        R = []
        for y in range(h):
            r = []
            for x in range(w):
                off = abs(x - (w - 1) / 2); end = h - 1 - round((off if point else 0)); r.append("." if y > end else "J" if y == end else "I" if y == end - 1 or x in (0, w - 1) else m[(x + y // 4) % 3])
            R.append("".join(r))
        if diamond:
            c = w // 2; y0 = h - 7
            for x, y, q in ((c, y0, "J"), (c - 1, y0 + 1, "I"), (c + 1, y0 + 1, "I"), (c, y0 + 1, "T"), (c, y0 + 2, "J")): R[y] = R[y][:x] + q + R[y][x + 1:]
        return thin(R, d, "I", ["".join("." if q == "." else "P" for q in r[::-1]) for r in R])
    return fn
def cape(w, h, d):
    miss = [2, 1, 0, 0, 1, 0, 1]; R = []
    for y in range(h): R.append("".join("." if y > h - 1 - miss[x % 7] else "I" if y == h - 1 - miss[x % 7] else "H" if y in (h - 6, h - 5) and (x % 4 in (1, 2)) == (y == h - 6) else "QRSRQPR"[(x + (y > 9)) % 7] for x in range(w)))
    return thin(R, d, "R", ["".join("." if q == "." else "QP"[x % 3 == 0] for x, q in enumerate(r[::-1])) for r in R])
def swap(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))
def shard(k=0, tip=False):
    def fn(w, h, d):
        f = lambda a, s: ["".join("XYYZ"[min(3, y)] if tip else ("VW" if y < h // 3 else "WX" if y < h - 2 else "XY")[(x + s) % 2] for x in range(a)) for y in range(h)]; return six(f(w, k), f(d, k + 1), None, ["W" * w] * d, [("Y" if tip else "X") * w] * d)
    return fn

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_beard": ("x_head", (0, 24.4, -5.2)), "sway_braid_r": ("x_head", (-2.9, 23.2, -6.4)), "sway_braid_l": ("x_head", (2.9, 23.2, -6.4)), "x_body": (None, HP)}); H, W = "x_head", "sway_beard"
    # ---- hood of plum cloth: a gabled roof, two flaring sides, a back with a hanging hem, the gold zigzag rim of the card round the opening
    for s in (-1, 1):
        a.strap(H, (s * .2, 35.0, .2), (s * 6.0, 30.8, .2), 11, 1, hood(0 if s > 0 else -1), (s * .6, 1, 0)); a.strap(H, (s * 5.8, 31.9, .1), (s * 7.0, 22.9, .5), 11, 1, hood(0 if s > 0 else -1), (s, .1, 0))
        a.strap(H, (s * -.3, 35.9, -5.6), (s * 6.7, 30.8, -5.6), 2, 1, rim(s > 0), (0, 0, -1), .1); a.strap(H, (s * 6.3, 31.6, -5.5), (s * 7.3, 22.8, -4.9), 2, 1, rim(s > 0), (0, 0, -1), .1)
    a.strap(H, (0, 35.4, 5.3), (0, 22.4, 7.4), 12, 1, swap(hood(None, True, True)), (0, 0, -1))
    # ---- face: bushy brows, a broad nose, a moustache that leaves the mouth's shadow free
    for s in (-1, 1): a.strap(H, (s * .8, 29.1, -4.7), (s * 4.6, 30.3, -4.6), 1, 1, lock(1), (0, 0, -1), .1); a.strap(H, (s * .1, 24.7, -6.9), (s * 4.9, 20.7, -8.9), 2, 2, whisker, (0, 0, -1))
    a.one(H, [-1, 25.3, -5.8], [2, 2, 2], lambda w, h, d: six(["no", "ml"], ["nm", "lk"], None, ["nn"] * 2, ["kk"] * 2))
    # ---- the beard: a full block from the cheeks, locks that spread to both sides, one long lock in the middle, two thick braids with gold rings and loose ends
    a.one(W, [-4, 19.2, -6.2], [8, 5, 3], lambda w, h, d: lock(2)(w, h, d))
    for s in (-1, 1):
        a.strap(W, (s * 5.3, 27.4, -4.1), (s * 6.0, 18.6, -5.6), 2, 2, lock(0, 3, s < 0), (s * .4, 0, -1)); a.strap(W, (s * 3.6, 22.6, -5.4), (s * 5.8, 14.2, -5.2), 3, 1, lock(2, 3, s < 0), (s * .3, 0, -1))
    a.strap(W, (0, 23.2, -6.9), (0, 13.4, -7.4), 3, 1, lock(2, 4, None))
    for s, b in ((-1, "sway_braid_r"), (1, "sway_braid_l")):
        P = [(2.5, 23.4), (3.5, 21.0), (2.5, 18.6), (3.3, 16.2)]
        for i in range(3): a.strap(b, (s * P[i][0], P[i][1], -7.0), (s * P[i + 1][0], P[i + 1][1], -7.1), 4, 3, knot(i + (s > 0)), inflate=(.2, .1, -.1)[i])
        a.one(b, [s * 3.1 - 2, 14.0, -9.1], [4, 3, 4], ring, .15); a.strap(b, (s * 3.1, 14.2, -7.0), (s * 3.6, 7.6, -7.4), 4, 3, lock(1, 3, None), inflate=-.1)
    # ---- fur over both shoulders, chest side and back
    for s in (-1, 1):
        a.strap("x_body", (s * 3.2, 25.0, 0), (s * 9.6, 24.0, 0), 9, 2, fur(s + 2), (s * .1, 1, 0), .1); a.strap("x_body", (s * 3.6, 24.6, 4.6), (s * 4.8, 18.0, 6.6), 8, 2, swap(fur(s + 1)), (0, 0, -1))
    return a.save(ID + "_parts")

def armour():
    a = Kit({"armorBody": (None, (0, 24, 0)), "sway_tabard": ("armorBody", (0, 11, -5)), "sway_sash": ("armorBody", (2, 11, -4.4)), "sway_cape": ("armorBody", (0, 22, 4.4)), "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0)),
             "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0)), "armorRightBoot": (None, (-2, 12, 0)), "armorLeftBoot": (None, (2, 12, 0))}); T = "armorBody"
    wall = lambda k: lambda w, h, d: six(bricks(w, h, k), bricks(d, h, k + 1), bricks(w, h, k + 2), ["D" * w] * d, ["A" * w] * d)
    a.one(T, [-4, 13, -2], [8, 11, 4], wall(0), .9); a.one(T, [-5, 12, -4], [10, 6, 7], wall(1), .1)                                              # breastplate of stone tiles, a wide round belly
    belt = lambda n: ["I" * n, "".join("xwvw"[x % 4] for x in range(n)), "G" * n]; a.one(T, [-5, 10, -4], [10, 3, 8], lambda w, h, d: six(belt(w), belt(d), None, ["G" * w] * d, ["u" * w] * d), .5)
    a.one(T, [-4, 9, -6], [8, 6, 1], lambda w, h, d: thin(["...JJ...", "..IIII..", ".JIvvIJ.", "JIvJJvII", "IvJHHJvG", "GGGGGGGG"], d, "."), .1)              # the mountain clasp
    a.strap("sway_tabard", (0, 10.6, -5.2), (0, .9, -6.6), 7, 1, banner(True, True)); a.strap("sway_sash", (2.6, 11, -4.2), (3.6, 1.0, -5.0), 5, 1, banner(False, m="QRQ"))
    for s in (-1, 1): a.strap("sway_cape", (s * 3.3, 23.4, 4.0), (s * 3.9, 2.4, 7.6), 7, 1, swap(cape), (-s * .12, 0, -1))
    for s, side in ((-1, "Right"), (1, "Left")):
        A, L = f"armor{side}Arm", f"armor{side}Leg"; x = lambda v, w: v if s > 0 else -v - w
        # shoulder: a heavy block with a tilted roof slab, gold edges; crystals have grown out of it, more on their right
        a.one(A, [x(4.6, 6), 18.4, -4], [6, 5, 8], stone(1 + s, "b"), .1, [0, 0, s * 10], [s * 5, 22, 0]); a.one(A, [x(5.4, 6), 23.2, -4.5], [6, 2, 9], stone(4 + s, "t"), .3, [0, 0, s * 16], [s * 5, 23, 0])
        for p, q in (((9.0, 23.6, -.8), (12.4, 29.6, -1.8)), ((9.4, 22.8, 2.4), (13.6, 25.8, 3.6))):                       # each crystal: a thick foot and a thin lit point
            p, q = np.array(p), np.array(q); q = p + (q - p) * (1 if s < 0 else .75); m = p + (q - p) * .6; F = V3(s, 1, 1); a.strap(A, p * F, m * F, 2, 2, shard(1), (s, 0, 1), .1 if s < 0 else -.1); a.strap(A, m * F, q * F, 1, 1, shard(2, True), (s, 0, 1), .15 if s < 0 else 0)
        a.one(A, [x(4, 4), 11, -2], [4, 7, 4], lambda w, h, d: six(*[["EDDE"[:n], "CBCD"[:n], "AAAA"[:n], "DEDD"[:n], "CACB"[:n], "DADC"[:n], "BABA"[:n]] for n in (w, d)], None, ["C" * w] * d, ["EDED", "CBCB", "AAAA", "DCDC"]), .75)       # stone gauntlet with finger joints
        a.one(A, [x(3.5, 5), 16.6, -2.5], [5, 3, 5], lambda w, h, d: six(["IIJII", "DCGCB", "HHHHH"], ["IIJII", "DCGCB", "HHHHH"], None, ["H" * w] * d, ["B" * w] * d), .5)
        # skirt of roof stones in two courses, square boots with a gold toe
        a.strap(L, (s * 4.6, 11.6, .2), (s * 7.4, 6.2, .2), 10, 2, tiles(2 + s), (s, .3, 0)); a.strap(L, (s * 5.0, 7.4, .2), (s * 7.4, 2.4, .2), 9, 1, tiles(3 + s), (s, .3, 0))
        a.one(f"armor{side}Boot", [x(.05, 5), 0, -3.6], [5, 5, 6], lambda w, h, d: six(slab(w, h, 3)[:3] + ["HIIIH", "GHHHG"], slab(d, h, 1), None, slab(w, d, 2), ["A" * w] * d), .15)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; print("cubes", p[0], "+", q[0], "=", n, f"glow {(p[1] + q[1]) / (p[2] + q[2]):.1%}"); assert n <= 65
