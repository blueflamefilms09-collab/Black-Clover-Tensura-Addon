"""Sunpetal Cleric, new look (PREVIEW, not in the mod): skin, curls, sunflower wreath, dress, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour, hexrgb
from heads import paint_head
C, S = (lambda a: math.cos(math.radians(a))), (lambda a: math.sin(math.radians(a)))

LIGHT = ["#e88a1e", "#ffb52e", "#ffd25a", "#ffeb9a", "#fffbe0"]                             # amber light; the glow mask takes this row and nothing else
MATS = {"s": ["#5c2a25", "#7f3f31", "#a3573d", "#bd6e4d", "#d68f69"], "h": ["#1e1119", "#321c22", "#4b2a2e", "#6b3f3c", "#93604f"], "w": ["#b79ca6", "#dcc6bf", "#f0e0cd", "#fbeed8", "#fffaec"],
        "g": ["#7a431a", "#b06f22", "#dd9f36", "#f6cb5e", "#ffedaa"], "p": ["#35122c", "#4f1b3b", "#6e284b", "#8c3a5a", "#ab5570"], "x": LIGHT}
FLAT = {"1": "#c4661a", "2": "#e88e1e", "3": "#f9b42a", "4": "#ffc93e", "5": "#ffdc74", "b": "#3a1c14", "c": "#5f3420", "d": "#8a5529",                             # petals and seeds, one clean tone each
        "A": "#22131b", "B": "#40252c", "D": "#543134", "E": "#6b403c", "F": "#925f4c", "q": "#8c3a5a", "P": "#742c50", "r": "#5a2041",
        "W": "#fff6e2", "V": "#f0dcc8", "y": "#e0a336", "Y": "#f8d070"}
MATS |= {k: [v] * 5 for k, v in FLAT.items()}

# ------------------------------------------------------------------ skin
def curl(x, y, n=8, s=0, hole=False):
    """one tone of a lock n pixels wide: strands that run down it in soft waves, bright on the crest of each wave; hole = the corner is bitten off once a wave, so the outline is lumpy"""
    w = (y + s) * .62; t = "DEFEEDE"[math.floor(x + s * 2 + 1.7 * S(math.degrees(w))) % 7]; e = min(x, n - 1 - x)
    return "." if hole and e == 0 and (y + s) % 6 == 0 else "B" if n > 3 and x == n - 1 else "E" if t == "F" and math.cos(w) < -.5 else t
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "shizu", "#7a3a10", "#ffb52e", "#22131b", "#f0e2d4"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, over=o)
    for f in ("right", "left", "back", "top"):
        for y in range(8):
            for x in range(8): s.px("head", f, x, y, (curl(x, y, 8, len(f)), 2)); s.px("head", f, x, y, None, over=True)
    for y in range(8):
        for x in range(8): F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3)); F(x, y, None, True)
    # parted fringe, a gold chain with an amber drop on the forehead, brows, wide happy eyes, blush, an open laugh with teeth
    for y, r in enumerate(("DEDBBDED", "ED....DE", "D......D", "........")):
        for x, m in enumerate(r):
            if m != ".": F(x, y, (m, 2))
    for x, o, b in ((1, 2, 0), (6, 5, 7)): F(x, 3, "#3c1d1d"); F(o, 3, "#3c1d1d"); F(x, 4, "#fff6ea"); F(o, 4, "#b8651a"); F(b, 5, "#cf6e52"); F(x, 5, "#a24a3a"); F(x, 6, ("s", 3)); F(o, 6, "#6e2028")
    for x in (3, 4): F(x, 6, "#fff3e4"); F(x, 7, "#cf5f58")
    for y, r in enumerate(("EDEDDEDE", "DE....ED", "E......E")):       # hat layer: only the frame of the face
        for x, m in enumerate(r):
            if m != ".": F(x, y, (m, 2), True)
    F(3, 0, ("g", 3), True); F(4, 0, ("g", 3), True); F(3, 1, ("g", 2), True); F(4, 1, ("g", 2), True)
    for f in ("right", "left", "back"):
        for y in range(7):
            for x in range(8):
                m = curl(x, y, 8, len(f) + 2, True); s.px("head", f, x, y, None if m in ".A" else (m, 2), over=True)
    # body: a closed cream bodice up to the neck, the plum wrap round the waist
    s.strip("body", ["wwww|wwwwwwww|wwww|wwwwwwww"] * 7 + ["pppp|pppppppp|pppp|pppppppp"] * 5, seed=11, folds=.2); s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    N = "....|........|....|........"; s.strip("body", ["gggg|gggggggg|gggg|gggggggg"] + [N] * 11, over=True, seed=9)
    # arms: bare shoulder, wide sleeve, two gold bracelets, the hand
    sl = lambda m: "|".join([m * 4, m * 3] * 2); s.strip("arm_r", [sl("s")] * 3 + [sl("w")] * 5 + [sl("s")] * 4, seed=5, folds=.12); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    e = "....|...|....|..."; s.strip("arm_r", [e] * 8 + [sl("g"), sl("g")] + [e] * 2, over=True, seed=4)
    # legs: the long cream underskirt with its gold hem, sandals in gold
    s.strip("leg_r", ["wwww|wwww|wwww|wwww"] * 8 + ["gggg|gggg|gggg|gggg"] + ["ssss|ssss|ssss|ssss", "gggg|gsgs|gggg|gggg", "gggg|ssss|gggg|gggg"], seed=6, folds=.3); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", ["wwww|wwww|wwww|wwww"] * 5 + ["ww.w|w.ww|ww.w|w.ww", "w..w|...w|w..w|...w"] + [M] * 5, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, "sunpetal_cleric.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    groups = {}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def path(self, bone, pts, ws, d, art, front=(0, 0, -1), seed=1, **k):
        for i in range(len(pts) - 1): self.strap(bone, pts[i], pts[i + 1], ws[i], d, art(seed + 3 * i, i == len(pts) - 2), front, over=1., **k)
    def group(self, name, bone, build, motion): n = len(self.cubes[bone]); build(); Kit.groups[name] = {"bone": bone, "cubes": [n, len(self.cubes[bone]) - 1], "motion": motion}
    def finish(self, name, kit):
        stem = os.path.join(OUT, name); self.save(stem, kit=kit); hot = {hexrgb(c) for c in LIGHT}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(self.tex):
            for x in range(self.tex):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t
def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, and each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
def lock(seed, last):
    """one fat curl: bands of light wind round all four sides, the corners are bitten off where a band ends, so the outline is scalloped; the last one runs out in a point"""
    def fn(w, h, d):
        def side(n, x0):
            R = [[curl(x, y, n, seed + x0, n > 2) for x in range(n)] for y in range(h)]
            if last:
                for y in range(max(1, h - 3), h):
                    k = y - (h - 4)
                    for x in range(n):
                        if x < k // 2 or x >= n - k // 2 - (k > 2): R[y][x] = "."
            return ["".join(r) for r in R]
        return {"right": side(d, 1), "front": side(w, 0), "left": side(d, 2), "back": side(w, 3), "top": ["".join(curl(x, y, w, seed) for x in range(w)) for y in range(d)], "bottom": ["." * w if last and y in (0, d - 1) and d > 2 else "".join("." if last and side(w, 0)[-1][x] == "." else "B" for x in range(w)) for y in range(d)]}
    return fn
def petal(w, L, low=False):
    """a sunflower petal that grows away from its root (row 0): narrow orange root, darker rims, one vein, a pale tip"""
    R = []
    for i in range(L):
        t = i / (L - 1); half = w / 2 * min(1, .45 + 1.9 * t, .3 + 2.6 * (1 - t)); r = ""
        for x in range(w):
            e = abs(x + .5 - w / 2); r += "." if e > max(.5, half) else "1" if i < 2 else "5" if i >= L - 1 else "2" if e > half - 1 and x > w // 2 else "2" if e < .6 and i < L * .5 else "3" if low or x > w // 2 else "4"
        R.append(r)
    return R
FLOWER7 = ["..5.5..", ".54345.", "54ccc45", ".3cxc3.", "44ccc44", ".43234.", "..3.3.."]; FLOWER5 = [".5.5.", "54d45", ".dxd.", "43d34", ".4.4."]
def bloom(a, bone, c, front, n=7, heart=True, roll=0):
    """a sunflower as a real little object: a petal plate and a raised seed disc; c = its middle, front = where it looks"""
    c = np.array(c, float); f = np.array(front, float); f /= np.linalg.norm(f); rows = FLOWER7 if n == 7 else FLOWER5; up = np.array([S(roll), C(roll), 0]); R = euler(frame(-up, f))
    a.one(bone, list(c - (n / 2, n / 2, .5)), [n, n, 1], sheet(rows, 1), 0, R, list(c))
    if heart: disc = [".d.", "dxd", ".d."]; a.one(bone, list(c - (1.5, 1.5, 1.4)), [3, 3, 1], {"front": disc, "left": [".", "c", "."], "right": [".", "c", "."], "top": [".c."], "bottom": [".b."]}, .1, R, list(c))

def parts():
    a = Kit(MATS); H = "armorHead"
    # ---- the curls: a soft cap, two clouds beside the face, and five long falls behind the shoulders, every length turned against the one above
    cap = lock(4, False)(10, 3, 9); a.one(H, [-5, 31, -4], [10, 3, 9], {k: (["." + r[1:-1] + "." if i == 0 else r for i, r in enumerate(v)] if k != "bottom" else v) for k, v in cap.items()}, 0, seed=2)
    for sx, k in ((-1, 0), (1, 5)): a.path(H, [(sx * 1.2, 32.8, -4.5), (sx * 5.2, 30.6, -4.7)], [2], 1, lambda s, l: lock(s + k, True), seed=2)
    for sx, k in ((-1, 0), (1, 4)): a.path(H, [(sx * 4.8, 32.4, -.8), (sx * 8.6, 28.6, 0), (sx * 7.4, 24.2, -.2)], [5, 5], 5, lock, (sx * .3, 0, -1), seed=3 + k)
    a.group("lock_right", H, lambda: a.path(H, [(-6.0, 29.0, -3.8), (-5.4, 24.2, -4.4), (-4.6, 20.2, -4.6)], [2, 2], 2, lock, (-.4, 0, -1), seed=6), "sways 3 degrees, period 58")
    a.group("lock_left", H, lambda: a.path(H, [(6.2, 29.0, -3.8), (5.6, 23.6, -4.6), (4.7, 18.0, -4.6)], [3, 2], 2, lock, (.4, 0, -1), seed=9), "sways 3 degrees, period 64")
    def falls():
        for sx, k in ((-1, 0), (1, 7)):
            a.path(H, [(sx * 3.8, 31.6, 3.4), (sx * 9.2, 27.2, 4.4), (sx * 7.4, 21.4, 6.4), (sx * (11.4 if sx > 0 else 10.6), 15.8 - k / 5, 6.2)], [6, 6, 5], 4, lock, (sx * .4, 0, 1), seed=11 + k)
            a.path(H, [(sx * 1.8, 32, 4.0), (sx * 5.2, 25.6, 6.2), (sx * 2.8, 18.8, 7.8), (sx * 6.2, 11.8, 7.2)], [5, 5, 5], 3, lock, (0, 0, 1), seed=14 + k)
        a.path(H, [(0, 32, 4.4), (.5, 24.6, 7.4), (-.7, 17, 8.4), (.4, 9.0, 8.6)], [5, 5, 4], 3, lock, (0, 0, 1), seed=20)
        for c, f, n in (((-6.4, 24.6, 8.0), (-.3, .1, 1), 5), ((5.6, 19.6, 9.4), (.2, .1, 1), 5), ((-3.2, 14.6, 10.0), (-.1, .1, 1), 5)): bloom(a, H, c, f, n, False, roll=c[0] * 3)
    a.group("curls", H, falls, "sway 4 degrees back and 2 sideways, period 72, late behind the head")
    # ---- the wreath: a fan of seven tall petals behind the crown of the head, five sunflowers along its front, one loose flower low in the curls on the left
    def fan():
        for i, t in enumerate((-84, -56, -28, 0, 28, 56, 84)):
            L = (10, 11, 11, 13, 11, 11, 10)[i]; w = 5; r0 = np.array((S(t) * 5.2, 30.8 + C(t) * 2.8, -1.4 + 1.1 * (i % 2))); d = np.array((S(t), C(t) * .97, .34)); a.strap(H, r0, r0 + d * L, w, 1, lambda w, h, d: sheet(petal(w, h, i % 2 == 1), d, "1"), (0, .3, -1), over=0)
    a.group("petal_fan", H, fan, "breathes: opens 2 degrees, period 90")
    bloom(a, H, (0, 35.0, -4.7), (0, .2, -1)); bloom(a, H, (-5.2, 34.0, -4.0), (-.5, .2, -1), 5, roll=12); bloom(a, H, (5.2, 34.0, -4.0), (.5, .2, -1), 5, roll=-12)
    bloom(a, H, (-9.2, 31.0, -2.0), (-1, .2, -.8), 5, False); bloom(a, H, (9.2, 31.0, -2.0), (1, .2, -.8), 5, False); bloom(a, H, (10.6, 24.4, 2.6), (.7, .2, -1), 5, False, roll=20)
    return a.finish("sunpetal_cleric_parts", True)

# ------------------------------------------------------------------ clothes
def leafy(w, h, m, edge="", spray=True, tip=0, bottom="g"):
    """embroidered cloth: a gold leaf spray up the middle, gold sides (edge = l r t), and a petal point `tip` rows long with a gold rim"""
    tone = {"w": "WWWVW", "p": "PPrPq"}[m]; R = [[tone[(x + 1) % 5] for x in range(w)] for _ in range(h)]; c = w // 2; bottom = "y" if bottom else ""
    if spray and h > 7:                                    # one small sunflower above the hem, and the stem it grows on
        k = h - 4 - tip // 2
        for dy, dx, m2 in (*((i, j, "4" if i * j == 0 else "y") for i in (-1, 0, 1) for j in (-1, 0, 1) if i or j), (0, 0, "c"), (-3, 0, "y"), (-4, -1, "y"), (-6, 0, "y")):
            if 1 < k + dy: R[k + dy][c + dx] = m2
    for y in range(h):
        k = max(0, y - (h - 1 - tip)); cut = min(w // 2 - (w % 2 == 0), round((k / max(1, tip)) ** 1.6 * (w / 2 - 1))) if tip else 0
        for x in range(w):
            if x < cut or x >= w - cut: R[y][x] = "."
            elif (tip and k and (x in (cut, w - 1 - cut))) or ("l" in edge and x == cut) or ("r" in edge and x == w - 1 - cut) or ("t" in edge and y == 0) or (y == h - 1 and bottom): R[y][x] = bottom or m
    return ["".join(r) for r in R]
def cloth(m, tip, lining="w", **k):
    def fn(w, h, d): f = leafy(w, h, m, "lr", tip=tip, **k); b = leafy(w, h, lining, "", False, tip); return sheet(f, d, "y") | {"back": b}
    return fn
def swap(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))

def armour():
    a = Kit(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"
    # ---- closed bodice up to the neck: plain cream with one small embroidered sunflower; a high gold collar with an amber stone
    front = ["WWWWWWWW", "WWWWWWVW", "Wy4yWWVW", "W4c4WWVW", "Wy4yWWWW", "WWyWWWWW", "WWyWWWWW"]
    a.one(B, [-4, 17, -2], [8, 7, 4], {"front": front, "back": ["yyyyyyyy"] + ["WVWWWWVW"] * 6, "left": ["yyyy"] + ["WWVW"] * 6, "right": ["yyyy"] + ["WVWW"] * 6, "top": ["gggggggg"] * 4}, .55, seed=8)
    a.one(B, [-4, 22, -2], [8, 2, 4], {"front": ["YYyxxyYY", "...YY..."], "back": ["yyyyyyyy", "...yy..."], "left": ["yYYy", ".yy."], "right": ["yYYy", ".yy."], "top": ["g......g"] * 4}, .85, seed=9)
    # ---- the plum wrap: three folds, a gold cord; on it the big sunflower with its tassel
    fold = lambda n: ["q" * n, "P" * n, "r" * n, "P" * n, "y" * n]
    a.one(B, [-4.5, 12, -2.5], [9, 5, 5], {"front": fold(9), "back": fold(9), "left": fold(5), "right": fold(5), "top": ["r" * 9] * 5, "bottom": ["r" * 9] * 5}, .4, seed=13)
    bloom(a, B, (0, 14.4, -3.4), (0, .1, -1), 5, True)
    a.group("tassel", B, lambda: a.one(B, [-1, 5.8, -5.4], [2, 6, 2], {f: ["gg", "11", "33", "43", "34", "4."] for f in ("front", "back", "left", "right")} | {"top": ["gg"] * 2}, -.35, [2, 0, 0], [0, 11.8, -4.4], seed=14), "swings 7 degrees, period 46")
    # ---- the shawl: plum, slung over the left shoulder; its pointed end hangs on the chest, the long end behind
    a.one(B, [1.4, 14.4, -3.6], [4, 9, 1], sheet(leafy(4, 9, "p", "lr", False, tip=3), 1, "y"), .05, [0, 0, 5], [3.4, 23.4, -3], seed=21)
    # ---- skirt of petals: a cream petal in front and behind on the body, and on each leg a plum petal in front, a cream one at the side, a plum one behind, so the skirt opens when they walk
    a.group("skirt_front", B, lambda: a.strap(B, (0, 12.4, -2.9), (0, .8, -5.2), 7, 1, cloth("w", 4), over=0, seed=30, lift=1), "3 degrees out, period 66; goes with the leg in front")
    a.group("skirt_back", B, lambda: a.strap(B, (0, 12.6, 3.0), (0, .6, 6.2), 8, 1, cloth("w", 4), (0, 0, 1), over=0, seed=31), "4 degrees out, period 74")
    for bone, sx, nm in ((RL, -1, "right"), (LL, 1, "left")):
        def leg():
            a.strap(bone, (sx * 3.1, 12.6, -3.0), (sx * 5.0, 1.8, -5.0), 6, 1, cloth("p", 4), (sx * .35, 0, -1), over=0, seed=33)
            a.strap(bone, (sx * 4.7, 12.8, 0), (sx * 8.0, 2.4, 0), 6, 1, cloth("w", 4, spray=False), (sx, 0, 0), over=0, seed=35)
            a.strap(bone, (sx * 3.2, 12.6, 3.0), (sx * 5.6, 1.6, 5.6), 7, 1, cloth("p", 4), (sx * .45, 0, 1), over=0, seed=37)
        a.group("skirt_" + nm, bone, leg, "2 to 3 degrees out, period 70")
    # ---- sleeves: a plum fold under the bare shoulder, then a wide cream sleeve, short over the hand and long below it, with a gold hem that follows the slant
    for bone, x0, sx in ((RA, -7, -1), (LA, 4, 1)):
        r = lambda n: ["y" * n, "q" * n, "P" * n]; a.one(bone, [x0, 18, -2], [3, 3, 4], {"front": r(3), "back": r(3), "left": r(4), "right": r(4), "top": ["ggg"] * 4}, .75, seed=15)
        cut = [4, 4, 5, 6, 8, 9]; wall = lambda front_first: ["".join("." if y >= n else "y" if y == n - 1 or y == 0 else "V" if n in (5, 8) else "W" for n in (cut if front_first else cut[::-1])) for y in range(9)]
        back = leafy(5, 9, "w"); fr = ["yyyyy", "WWWVW", "WWWVW", "yyyyy"] + ["....."] * 5
        a.group("sleeve_" + ("right" if sx < 0 else "left"), bone, lambda: a.one(bone, [sx * 5.5 - 2.5, 9.4, -2.8], [5, 9, 6], {"front": fr, "back": back, "left": wall(True), "right": wall(False)}, .1, seed=17), "hangs, follows the arm 6 ticks late")
    return a.finish("sunpetal_cleric_armour", False)

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); json.dump(Kit.groups, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", p[0], q[0], p[0] + q[0], "glow share %.3f" % ((p[1] + q[1]) / (p[2] + q[2])))
    assert p[0] + q[0] <= 65 and (p[1] + q[1]) / (p[2] + q[2]) < .05
