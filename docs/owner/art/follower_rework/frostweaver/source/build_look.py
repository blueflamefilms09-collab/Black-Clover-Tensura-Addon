"""Frostweaver, new look (PREVIEW, not in the mod): skin, frozen hair, crown of ice needles, fur mantle, robe, cape of frost threads, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

ICE = ["#6f62cf", "#9d96ee", "#c3d0fb", "#e4f1ff", "#fbfdff"]                                # ice that gives light: the glow mask takes "#d9ddff" and up of the crystal letters only
MATS = {"s": ["#b48f9c", "#cfaab0", "#e6c8c8", "#f3dfda", "#fbeee8"], "h": ["#4d6a90", "#6d8fb4", "#93b5d2", "#b9d6e8", "#dcf0f8"],
        "w": ["#a9a0cf", "#c6c0e2", "#dedaf0", "#efedf9", "#fcfbff"], "v": ["#2c1c50", "#3f2a70", "#573c94", "#7354b8", "#9474d6"], "k": ["#1d1336", "#291b4a", "#372660", "#473478", "#5a4492"],
        "l": ["#7d6cc4", "#9b8bdc", "#b7aaee", "#d0c7f8", "#e6e0fd"], "g": ["#7c5a34", "#a67f48", "#cda566", "#e8cb90", "#faeabf"]}

def flat(**m): MATS.update({k: [c] * 5 for k, c in m.items()})
flat(D="#547499", M="#7d9fc2", L="#a6c6de", S="#cfe6f2", O="#eef9fd")                         # hair, flat: dark, middle, light, shine, frost
flat(**{"1": ICE[0], "2": ICE[1], "3": ICE[2], "4": ICE[3], "5": ICE[4]})                      # crystal
flat(a="#a99fd2", b="#c9c3e6", c="#e3dff3", d="#f4f2fc", e="#ffffff")                         # fur: violet in the depth, white at the tips
HOT = {tuple(int(ICE[i][k:k + 2], 16) for k in (1, 3, 5)) for i in (3, 4)}

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#5b3fb0", "#a58cf6", "#2b2148", "#d5cfea"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, o)
    for y in range(8):                                                                 # clean pale face, shaded sides and jaw; the hair of the hat layer only frames it
        for x in range(8):
            if y > 1: F(x, y, ("s", 1 if y == 2 else 2 if x in (0, 7) or y == 7 else 3))
            F(x, y, None, True)
    rag = {"right": (8, 8, 7, 6, 5, 4, 3, 2), "left": (2, 3, 4, 5, 6, 7, 8, 8), "back": (8,) * 8}
    for f, r in rag.items():
        for x in range(8):
            for y in range(8):
                c = ("DMLMLMLD" if f == "back" else "MLMDMLML")[x]; s.px("head", f, x, y, (c, 2) if y < r[x] else ("s", 2)); s.px("head", f, x, y, ("LSLMLSLM"[x], 2) if x % 2 and y < r[x] - 2 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLSLLSLM"[x], 2)); s.px("head", "top", x, y, None, over=True)
        F(x, 0, ("MLSDDSLM"[x], 2)); F(x, 1, ("MLMDDMLM"[x], 2) if x not in (3, 4) else ("s", 1))
    for x, m in enumerate("LS....SL"):                                                 # fringe on the hat layer: parted in the middle, long at the temples
        for y in range(3 if x in (1, 6) else 5 if x in (0, 7) else 0): F(x, y, (m if y else "M", 2), True)
    for x, y, c in ((2, 2, "#6d86ac"), (1, 2, "#8ba3c4"), (1, 3, "#39345f"), (2, 3, "#2b2148"), (1, 4, "#cfc9ea"), (2, 4, "#5b3fb0"), (1, 5, "#ffffff"), (2, 5, "#a58cf6"), (0, 3, ("s", 1))): F(x, y, c); F(7 - x, y, c)      # slate brows, a dark lid, calm violet eyes
    for x in (3, 4): F(x, 6, "#b9808f"); F(x, 5, ("s", 4)); F(x, 4, ("s", 4))
    # robe: deep violet in front with a line of gold at the edges, white coat round the sides and back, dark waist
    r = "wwww|wlvvvvlw|wwww|wwwwwwww"; s.strip("body", ["vvvv|vvvvvvvv|vvvv|vvvvvvvv"] * 2 + [r] * 7 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 3, seed=11, folds=.2)
    s.cap("body", "top", ["vvvvvvvv"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    n = "....|........|....|........"; s.strip("body", ["vvvv|v......v|vvvv|vvvvvvvv", "gggg|gv....vg|gggg|gggggggg"] + ["....|.g....g.|....|........"] * 7 + [n] * 3, over=True, seed=9, lift=1)
    for x, y in ((3, 5), (4, 7), (3, 8), (4, 4)): s.px("body", "front", x, y, ("v", 4))
    A = "wwww|wwww|wwww|wwww"; s.strip("arm_r", [A] * 5 + ["vvvv|vvvv|vvvv|vvvv"] * 5 + ["ssss|ssss|ssss|ssss"] * 2, seed=5, folds=.2); s.cap("arm_r", "top", ["wwww"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4, lift=2)
    for arm in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for x in range(4): s.px(arm, f, x, 10, ("s", 3)); s.px(arm, f, x, 11, ("s", 3 - 2 * (x % 2)))             # fingers
    e = "....|....|....|...."; s.strip("arm_r", [e] * 9 + ["gggg|gggg|gggg|gggg"] + [e] * 2, over=True, seed=4)
    s.strip("leg_r", ["kkkk|kvvk|kkkk|kkkk"] * 8 + ["llll|llll|llll|llll"] + ["wwww|wwww|wwww|wwww"] * 3, seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [e] * 8 + ["w..w|wggw|w..w|wwww"] + [e] * 3, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, "frostweaver.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q; the method of heavenpiercer/source/build_look.py
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); a = np.asarray(self.img); hot = (a[..., 3] > 0) & np.isin(a[..., 0].astype(int) << 16 | a[..., 1].astype(int) << 8 | a[..., 2], [r << 16 | g << 8 | b for r, g, b in HOT])
        g = np.zeros_like(a); g[hot] = a[hot]; Image.fromarray(g, "RGBA").save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), int(hot.sum()), int((a[..., 3] > 0).sum())

def sheet(rows, d, top=None): return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
TONE = {"dark": "DMD", "mid": "MLM", "light": "LSL"}
def lock(tone="mid", ice=0, shine=False, flip=False):
    """one frozen strand: a light middle between darker edges; `ice` = its last rows are an icicle, a clear crystal that runs to a point"""
    e, c, _ = TONE[tone]; up = {"D": "M", "M": "L", "L": "S", "S": "O"}
    def fn(a, b):
        R = [[c if (a < 3 and x == 0) or 0 < x < a - 1 else e for x in range(a)] for y in range(b)]
        if shine:
            for x in range(a): R[1 + x % 2][x] = R[2 + x % 2][x] = up[R[1][x]]
        n = min(ice, b - 1)
        for y in range(b - n, b):
            t = (y - b + n + 1) / n; keep = max(1, round(a * (1 - t) + .4)); lo = (a - keep) // 2
            for x in range(a): R[y][x] = "." if not lo <= x < lo + keep else "O" if t < .2 else "2" if x == lo and keep > 1 else "4" if t > .55 else "3"
        return ["".join(r[::-1] if flip else r) for r in R]
    def art(w, h, d):
        f = sheet(fn(w, h), d, e)
        if ice:                                                                        # the edges close the icicle: no hollow slab where the front already tapers
            for k in ("left", "right"): f[k] = [(r if r[0] != "." else "." * d) for r in f[k]]
        return f
    return art
def fur(seed, top="b"):
    """thick fur in tufts: violet at the root, white at the tips, a ragged lower edge"""
    miss = (0, 3, 1, 4, 1, 0, 3, 2);                  # one tuft, four pixels deep, lies over the next one half a tuft further on
    def fn(a, b, o):
        R = [["."] * a for _ in range(b)]
        for x in range(a):
            n = b - miss[(x + seed + o) % 8]
            for y in range(n): R[y][x] = "e" if y >= n - 1 else ("dccd", "deed", "ceec", "bdeb")[y % 4][(x + seed + o + 2 * (y // 4 % 2)) % 4]
        return ["".join(r) for r in R]
    return lambda w, h, d: {"front": fn(w, h, 0), "back": fn(w, h, 3), "left": fn(d, h, 1), "right": fn(d, h, 5), "top": [("dedcdeed" * 3)[(i * 3 + seed) % 8:][:w] for i in range(d)]}

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_hair_back": ("x_head", (0, 31, 4)), "sway_hair_low": ("sway_hair_back", (0, 15, 9)), "sway_flyer_r": ("x_head", (-4, 29.5, 2)), "sway_flyer_l": ("x_head", (4, 29.5, 2)), "sway_braid": ("x_head", (4.8, 25.5, -4)),
             "sway_earring": ("x_head", (5.5, 28.4, -.1)), "x_body": (None, HP), "sway_cape": ("x_body", (0, 21, 4))}); H = "x_head"
    # ---- crown: seven needles of ice on a ring round the head, a cut diamond at the foot of each, the middle one the tallest
    def cut(rows): return lambda w, h, d: {f: [c * w for c in q] for f, q in (("front", rows[0](h)), ("back", rows[1](h)), ("right", rows[1](h)), ("left", rows[0](h)))} | {"top": ["4" * w] * d, "bottom": ["1" * w] * d}
    needle = cut((lambda h: "5" * 2 + "4" * (h - 2), lambda h: "4" + "3" * 2 + "2" * (h - 3))); foot = cut((lambda h: "4433"[:h], lambda h: "3221"[:h]))
    for x, z, n, lean in ((0, -5.2, 6, 0), (-3.1, -4.9, 4, -.08), (3.1, -4.9, 4, .08), (-5.1, -2.0, 4, -.14), (5.1, -2.0, 4, .14), (-5.1, 1.8, 3, -.18), (5.1, 1.8, 3, .18)):
        p = (x, 31.4, z); u = np.array([lean, 1, -.05]); q = np.array(p) + u * 3; f = (1, 0, -1); a.strap(H, q, p, 2, 2, foot, f, over=0, inflate=-.1 if not x else -.36, seed=3)
        a.strap(H, q + u * n, q - u * .5, 1, 1, needle, f, over=0, inflate=.05 if not x else -.14, seed=3)
    a.one(H, [-5, 30.9, -5], [10, 1, 10], {k: ["2343234323"] for k in ("front", "back", "left", "right")} | {"bottom": ["2" * 10] + ["2........2"] * 8 + ["2" * 10]}, .35, seed=3)      # the band of ice that carries the needles
    # ---- fringe: parted in the middle; the temples longer
    for p, q, w, t, i in (((-1.6, 32.4, -4.4), (-5.0, 28.8, -4.9), 2, "light", 0), ((1.6, 32.4, -4.4), (5.0, 29.0, -4.9), 2, "light", 0)): a.strap(H, p, q, w, 1, lock(t, i, w > 1, q[0] > 0), seed=2)
    for s in (-1, 1): a.strap(H, (s * 4.5, 32.2, -3.0), (s * 5.0, 22.4, -4.2), 2, 2, lock("mid", 3, True, s > 0), (s * .5, 0, -1), seed=4)
    # ---- the back: five frozen lengths over the mantle, inner and outer ones at different depths, then five longer ones that fan out and end in icicles
    for i, (x0, x1, x2, w, w2, t, end) in enumerate(((-3.6, -5.6, -9.0, 3, 2, "mid", 5.6), (-1.9, -2.6, -4.4, 3, 3, "light", 1.8), (0, .2, .4, 3, 2, "mid", 4.4), (1.9, 2.8, 4.8, 3, 3, "light", .8), (3.6, 5.8, 9.6, 3, 2, "mid", 6.6))):
        z = (0, .9, .3, .9, 0)[i]; f = (x1 * .12, .3, 1); a.strap("sway_hair_back", (x0, 32.3, 4.0 + z), (x1, 17.4, 7.6 + z), w, 1, lock(t, 0, True, i > 2), f, seed=10); a.strap("sway_hair_low", (x1, 18.0, 7.5 + z), (x2, end, 9.6 + z), w2, 1, lock(t, 6, True, i > 2), f, seed=11)
    # ---- one more long length on each side lies over the edge of the fur, so the hair widens into a fan
    for s, b, k in ((-1, "sway_flyer_r", 0), (1, "sway_flyer_l", 1.5)):
        W = [(4.2, 31.6, 3.0), (8.8, 21.6, 7.4), (12.6, 9.6 - k, 8.8)]
        for j in range(2): a.strap(b, (s * W[j][0], *W[j][1:]), (s * W[j + 1][0], *W[j + 1][1:]), (3, 2)[j], 1, lock(("dark", "mid")[j], 6 * j, True, s > 0), (s * .45, .3, 1), seed=20)
    # ---- the braid on their left with a gold ring, an ice drop at the ear
    br = lambda w, h, d: four(lambda q, n: [("LS" if y // 2 % 2 else "DM")[:q] if y < n - 4 else "g" * q if y == n - 4 else ("L4"[:q] if y < n - 1 else ".4"[:q]) for y in range(n)], w, h, d); a.strap("sway_braid", (5.6, 26.6, -3.4), (5.2, 14.0, -7.4), 2, 2, br, inflate=-.1, seed=30)
    a.one("sway_earring", [5.0, 23.4, -.6], [1, 5, 1], four(lambda w, h: ["g", "g", "4", "4", "3"], 1, 5, 1, "g"), .05, seed=31)
    # ---- the mantle of white fur: broad over both shoulders, open in front of the throat
    B = "x_body"
    for s in (-1, 1):
        a.strap(B, (s * 4.4, 24.2, .4), (s * 9.8, 21.8, .4), 9, 4, fur(1 + s), (s * .5, 1, 0), seed=40)
        a.strap(B, (s * 8.2, 24.6, 0), (s * 11.0, 17.0, 0), 8, 2, fur(3 + s), (s, .4, 0), seed=41); a.strap(B, (s * 8.0, 20.8, 0), (s * 10.8, 13.8, 0), 6, 2, lambda w, h, d, s=s: {**fur(6 + s)(w, h, d), "top": None}, (s, .4, 0), seed=44)
        a.strap(B, (s * 5.8, 23.6, -3.6), (s * 5.4, 16.6, -4.6), 6, 2, fur(4 + s), (0, .2, -1), seed=42); a.strap(B, (s * 4.8, 25.2, 3.6), (s * 5.6, 16.4, 5.0), 8, 2, fur(5 + s), (0, .2, 1), seed=43)
    # ---- cape of frost threads: five open woven strips, knotted every few rows, each thread ends in an icicle
    def weave(m):
        def art(w, h, d):
            R = []
            for y in range(h):
                if y >= h - 5: r = "".join(("4" if y >= h - 1 - (x + m) % 4 else "3") if x % 2 == 0 and y < h - (x + m) % 4 else "." for x in range(w))
                else: r = "lllll" if y % 5 == 3 else "l.d.l" if y < 3 or (y + 2) % 5 else "ldldl"
                R.append(r)
            return sheet(R, d) | {"left": [r[-1] * d for r in R], "right": [r[0] * d for r in R]}
        return art
    for i, (x0, x1, end, w) in enumerate(((-7.4, -12.6, 3.4, 5), (-3.8, -7.0, 1.8, 5), (0, 0, 1.0, 5), (3.8, 7.0, 1.8, 5), (7.4, 12.6, 3.4, 5))): a.strap("sway_cape", (x0, 20.4, 4.6), (x1, end, 8.0 - .5 * abs(i - 2)), w, 1, weave(i), (x1 * .02, 0, 1), seed=50)
    return a.save("frostweaver_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B), "sway_front": ("armorBody", (0, 12, -3)), "sway_coat": ("armorBody", (0, 12.5, 2.4)), "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0))}); T = "armorBody"
    # ---- high collar, open in front, gold edge; the gold and ice brooch that closes it
    for s in (-1, 1):
        R = ["g....", "vgg..", "vvvgg", "vvvvv"]; R = [r[::-1] for r in R] if s < 0 else R
        a.one(T, [-5 if s < 0 else 4, 23.4, -4.4], [1, 4, 8], {("right" if s < 0 else "left"): ["....gggg", "..ggvvvv", "ggvvvvvv", "vvvvvvvv"][::1] if s > 0 else ["gggg....", "vvvvgg..", "vvvvvvgg", "vvvvvvvv"], ("left" if s < 0 else "right"): ["gggg....", "kkkkgg..", "kkkkkkgg", "kkkkkkkk"] if s > 0 else ["....gggg", "..ggkkkk", "ggkkkkkk", "kkkkkkkk"], "back": ["g", "v", "v", "v"], "front": [".", ".", "g", "v"]}, .1, [0, 0, s * -10], [s * 4.5, 23.4, 0], seed=5)
    a.one(T, [-1.5, 19.4, -4.2], [3, 3, 1], sheet(["ggg", "g5g", "ggg"], 1, "g"), .1, [0, 0, 45], [0, 20.9, -3.7], seed=6)
    # ---- belt with a gold clasp round a crystal
    belt = lambda n: ["g" * n, "v" * n, "g" * n]; a.one(T, [-4, 11, -2], [8, 3, 4], {f: belt(n) for f, n in (("front", 8), ("back", 8), ("left", 4), ("right", 4))}, .65, seed=13)
    a.one(T, [-2.5, 10, -4.1], [5, 5, 1], sheet(["g...g", ".ggg.", "g343g", ".g4g.", "..g.."], 1), .1, seed=14)
    # ---- robe to the ground: violet middle with a snowflake in pale thread, white coat fronts and sides, a wide white back; violet inside, hems of lilac and gold
    def cloth(m, inn, miss, art=(), hem="lg"):
        def side(q, on):
            def f(w, h):
                R = [[q] * w for _ in range(h)]
                for x in range(w):
                    e = h - 1 - miss[x % len(miss)]; R[e][x] = hem[1]; R[e - 1][x] = hem[0]
                    for y in range(e + 1, h): R[y][x] = "."
                for x, y, c in art if on else ():
                    if R[h - 1 - y][x] == q: R[h - 1 - y][x] = c
                return ["".join(r) for r in R]
            return f
        def make(w, h, d): o, i = side(m, True)(w, h), side(inn, False)(w, h); return {"front": o, "back": [r[::-1] for r in i], "right": [r[0] * d for r in o], "left": [r[-1] * d for r in o], "top": [m * w] * d}
        return make
    flake = [(x, 9 - y, "e" if x == 2 else "l") for y, r in enumerate(("..e..", "e.e.e", ".eee.", "..e..", ".eee.", "e.e.e", "..e..")) for x in range(5) if r[x] == "e"]; F = "sway_front"
    a.strap(F, (0, 11.8, -2.8), (0, .8, -4.2), 5, 1, cloth("v", "k", [1, 0, 0, 0, 1], flake), seed=20)
    edge = lambda x: [(x, y, "l") for y in range(12)]
    for s in (-1, 1): a.strap(F, (s * 4.0, 12.0, -2.5), (s * 6.0, .8, -4.6), 5, 1, cloth("w", "v", [0, 0, 1, 2, 3] if s < 0 else [3, 2, 1, 0, 0], edge(4 if s < 0 else 0)), (s * .3, 0, -1), seed=22, lift=1)
    for s in (-1, 1): a.strap("sway_coat", (s * 4.7, 12.2, .2), (s * 7.6, .8, .8), 6, 1, cloth("w", "v", [0, 1, 0, 0, 1, 0], [(x, 3, "l") for x in range(6)]), (s, 0, 0), seed=26, lift=1)
    a.strap("sway_coat", (0, 12.4, 2.7), (0, .8, 6.0), 11, 1, cloth("w", "v", [1, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1], [(x + 3, y, c) for x, y, c in flake]), (0, 0, 1), seed=30, lift=1)
    # ---- sleeves: a white bell round the forearm with a gold and lilac hem, and under it the long hanging bag with its violet lining
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        X = -8 if s < 0 else 4; bell = lambda n: ["w" * n] * 3 + [("w" * n)[:n // 2 - 1] + "ll" + "w" * (n - n // 2 - 1)] + ["w" * n, "l" * n, "g" * n]
        a.one(b, [X - .5, 13.6, -2.5], [5, 7, 5], {f: bell(5) for f in ("front", "back", "left", "right")} | {"bottom": ["kkkkk"] * 5, "top": ["wwwww"] * 5}, .3, seed=40, lift=1)
        L = [("w" * min(6, 1 + y) + "." * 6)[:6] for y in range(6)]; L = [r[:-1].rstrip(".")[:-1] + "l" + "." * (6 - len(r[:-1].rstrip("."))) if y else r for y, r in enumerate(L)]; L = [r[:6].ljust(6, ".") for r in L] + ["l" * 6, "g" * 6]
        a.one(b, [X, 13.2, 2.6], [4, 8, 6], {"left": L, "right": [r[::-1] for r in L], "bottom": ["llll"] + ["vvvv"] * 4 + ["llll"], "back": ["...."] * 5 + ["llll", "llll", "gggg"]}, .1, seed=41, lift=1)
    return a.save("frostweaver_armour")

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); n = 0; hot = tot = 0
    for name, r in (("parts", parts()), ("armour", armour())): print(name, "cubes, glowing pixels, all pixels:", r); n += r[0]; hot += r[1]; tot += r[2]
    print("cubes", n, "glow %.1f %%" % (100 * hot / tot)); assert n <= 65
