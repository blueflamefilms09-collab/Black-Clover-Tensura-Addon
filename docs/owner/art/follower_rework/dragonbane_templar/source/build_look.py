"""Dragonbane Templar, new look (PREVIEW, not in the mod): skin, silver hair and beard, dragon-skull helm, dragon-head shoulder, scale cloak, white-gold plate, glow masks.
Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench. The sword is the Blender part (../weapon/make_sword.py).
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (moving_groups.json, groups.txt). Turned-cube helper after heavenpiercer/source/build_look.py."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

GLOW = ["#ffd45a", "#fff0a8"]                                                               # the light in dragon eyes; the glow mask takes these colours and nothing else
MATS = {"s": ["#6e4030", "#8f5a3c", "#b4784e", "#cc9464", "#e0b080"], "h": ["#6a6678", "#8d899a", "#b2afbb", "#d2d0d8", "#eeedf0"], "p": ["#b0a49c", "#d6ccc1", "#efe7da", "#fbf6ea", "#ffffff"],
        "g": ["#6b4312", "#a8721f", "#d9a53a", "#f2cb62", "#fff0b0"], "B": ["#7a6248", "#a58c6a", "#cdb48c", "#e6d4ae", "#f8eed0"], "l": ["#24160f", "#3b2418", "#5a3a26", "#7a5236", "#9a6e48"],
        "e": ["#0d241a", "#163828", "#1f4c36", "#2d6446", "#417e58"], "d": ["#17131a", "#221c26", "#302834", "#423846", "#5a4e5c"], "w": ["#a59aa6", "#c5bcc2", "#e2dcda", "#f4efe8", "#fffdf6"]}
for l, c in {"0": "#0a1c14", "1": "#143424", "2": "#1f4c36", "3": "#2f6c4a", "4": "#3f8058", "5": "#7fb06a",                                     # scales, flat, no shading noise
             "D": "#77738a", "M": "#9d99aa", "L": "#c3c0cb", "S": "#e6e4ea", "W": "#fffdf8", "V": "#d8d3d8", "U": "#aca5b0",                     # hair and beard
             "b": "#e6d4ae", "c": "#c4a87e", "t": "#8a6e4e", "i": "#fff6dc", "k": "#120d12", "o": GLOW[0], "O": GLOW[1], "q": "#a89ca2", "y": "#f2cb62"}.items(): MATS[l] = [c] * 5

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#8a5a10", "#f2b830", "#2a2028", "#d8d0cc"); F = lambda x, y, c, over=False: s.px("head", "front", x, y, c, over)
    for y in range(8):
        for x in range(8):
            F(x, y, None, True)
            F(x, y, ("L" if y < 2 else "s", 2 if x in (0, 7) or y == 2 else 3))
    for x, c in ((1, "#565164"), (2, "#565164"), (5, "#565164"), (6, "#565164")): F(x, 3, c)                                                 # heavy grey brows, low over the eyes
    for a, b, e in ((1, 2, 0), (6, 5, 7)): F(a, 4, "#fff6e6"); F(b, 4, "#e09a18"); F(e, 4, ("s", 2))
    F(3, 3, ("s", 2)); F(4, 3, ("s", 2)); F(3, 5, ("s", 4)); F(4, 5, ("s", 2)); F(5, 5, "#8c4636"); F(6, 5, ("s", 3)); F(6, 6, "#8c4636"); F(6, 2, "#8c4636")                                # nose, and the old claw scar over their left eye
    for x in range(8): F(x, 7, ("WVWWWWVW"[x], 2)); F(x, 6, ("VsWWWWsV"[x], 3 if x in (1, 6) else 2)) if x != 6 else None
    F(3, 7, "#8c5a48"); F(4, 7, "#8c5a48")
    for f in ("right", "left", "back"):
        for y in range(8):
            for x in range(8):
                near = x if f == "left" else 7 - x if f == "right" else 0; c = "DMLMLMDM"[x]                                                    # near = columns from the face
                if f == "back": m = (c, 2)
                elif near < 3 and y > 2: m = ("V" if (x + y) % 2 else "W", 2) if y > 5 or near == 0 and y > 4 else ("s", 1 if near == 2 else 2)                      # cheek and the edge of the beard
                else: m = (c, 2)
                s.px("head", f, x, y, m); s.px("head", f, x, y, ("SLSLSLSL"[x], 2) if near > 3 - (y < 3) and x % 2 and 2 < y < 7 or f == "back" and x % 2 and y > 2 else None, True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMLLMLM"[x], 2)); s.px("head", "top", x, y, None, True)
    P, G, K, E = ("|".join([c * 4, c * 8, c * 4, c * 8]) for c in "pgde"); s.strip("body", [K, P, P, P, P, P, G, P, P, "llll|llllllll|llll|llllllll", E, E], seed=11, folds=.12)
    s.cap("body", "top", ["dddddddd"] * 4); s.cap("body", "bottom", ["eeeeeeee"] * 4); N = "....|........|....|........"
    s.strip("body", ["g..g|ggg..ggg|g..g|gggggggg"] + [N] * 5 + ["....|g......g|....|........"] + [N] * 5, over=True, seed=9)
    P, G, K, E, L = ("|".join([c * 4] * 4) for c in "pgdel"); N = "....|....|....|...."
    s.strip("arm_r", [P, P, G, P, P, K, K, P, P, G, P, "qpqp|qpqp|qpqp|qpqp"], seed=5, folds=.1); s.cap("arm_r", "top", ["pppp"] * 4); s.cap("arm_r", "bottom", ["qqqq"] * 4)                                              # armoured to the finger tips
    s.strip("arm_r", [E] * 6 + [K, P, P, G, P, "qpqp|qpqp|qpqp|qpqp"], seed=5, folds=.1, mirror=False); s.cap("arm_r", "top", ["eeee"] * 4, mirror=False)
    s.strip("arm_r", [N] * 5 + ["g..g|g..g|g..g|g..g"] + [N] * 6, over=True, seed=4)
    s.strip("leg_r", [E, E, P, P, G, E, P, P, P, P, G, "llll|llll|llll|llll"], seed=6, folds=.15); s.cap("leg_r", "top", ["eeee"] * 4); s.cap("leg_r", "bottom", ["llll"] * 4)
    s.strip("leg_r", [N, N, "g..g|g..g|g..g|g..g"] + [N] * 9, over=True, seed=12); s.save(os.path.join(OUT, "dragonbane_templar.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones):
        """bones: {name: (parent, pivot)}"""
        super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        """art(w, length, d); the cube's front face looks along `front`"""
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in GLOW}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def six(rows_w, rows_d, w, d, cap="p", under=None): return {"front": rows_w, "back": rows_w, "left": rows_d, "right": rows_d, "top": [cap * w] * d, "bottom": [(under or cap) * w] * d}
def sheet(rows, d, top=None): return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [(top or rows[0][0]) * len(rows[0])] * d})
def lame(w, h, d, m="p", rim="g", top=None):
    """one band of plate: a gold rim below, a line of light above comes from the kit's shading"""
    f = lambda a: [m * a] * (h - 1) + [rim * a]; return six(f(w), f(d), w, d, top or m, "d")
TILE = ("1331", "1221", "2002")                                                               # overlapping scales, four wide and three high: light middle, body, deep shadow under the point where the next row starts
def scales(x, y): r = y // 3; return TILE[y % 3][(x + 2 * (r % 2)) % 4]
def hide(rag=None, inner="1", hem=None):
    """dragon hide: scales outside (back face), dark lining inside; rag = how many pixels each column is torn off"""
    def fn(w, h, d):
        out = [[scales(x, y) for x in range(w)] for y in range(h)]; inn = [[("0" if (x * 3 + y) % 7 == 0 else inner) for x in range(w)] for y in range(h)]
        for x in range(w):
            e = h - (rag[x % len(rag)] if rag else 0)
            for y in range(e, h): out[y][x] = inn[y][w - 1 - x] = "."
            if rag: out[e - 1][x] = "0"; out[e - 2][x] = "1"
        o, i = ["".join(r) for r in out], ["".join(r) for r in inn]; return {"back": o, "front": i, "left": [r[0] * d for r in o], "right": [r[-1] * d for r in o], "top": ["3" * w] * d}
    return fn
def swap(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))
def tooth(cut=2, gold=False):
    """a bone fang or spine: dark root, pale point, cut to a slant at the tip"""
    def fn(w, h, d):
        R = [[("t" if y == 0 else "c" if x == w - 1 and w > 1 or y == 1 else "i" if y > h - 3 else "b") for x in range(w)] for y in range(h)]
        if gold: R[0] = ["y"] * w
        for x in range(w):
            for y in range(h - round(cut * x / max(1, w - 1)) if w > 1 else h, h): R[y][x] = "."
        return sheet(["".join(r) for r in R], d, "t")
    return fn
def spine(w, h, d): R = lambda a: ["t" * a] + ["c" * a] * (h - 2) + ["b" * a]; return six(R(w), R(d), w, d, "t", "b")
TONE = {"dark": "DMD", "mid": "MLM", "light": "LSL", "beard": "VWV"}
def strand(tone="mid", cut=0, flip=False):
    e, c, _ = TONE[tone]
    def fn(w, h, d):
        R = [[(c if w < 3 and x == 0 or 0 < x < w - 1 else e) for x in range(w)] for _ in range(h)]
        for x in range(w):
            for y in range(h - min(h - 1, round(cut * x / max(1, w - 1))), h): R[y][x] = "."
        return sheet(["".join(r[::-1] if flip else r) for r in R], d, e)
    return fn

def sail():
    """the torn wing fin of the helm, 9 x 9 (drawn on a 14 grid and scaled), root at the lower left: three gilded fingers from one wrist, dark green skin between them"""
    from PIL import ImageDraw
    n, k, f = 9, 8, 9 / 14; sc = lambda P: [(x * f, y * f) for x, y in P]; W = (3.0, .7); tips = [(13.6, 6.0), (11.0, 11.6), (6.2, 13.7)]; mid = [(9.6, 1.6), (8.8, 5.6), (5.6, 7.0)]; notch = [(10.4, 8.0), (7.6, 10.4), (3.4, 11.0)]; W = (3 * f, .7 * f); tips, mid, notch = sc(tips), sc(mid), sc(notch)
    im = Image.new("L", (n * k, n * k)); ImageDraw.Draw(im).polygon([(x * k, y * k) for x, y in (W, mid[0], tips[0], notch[0], tips[1], notch[1], tips[2], notch[2], (.6 * f, 13.6 * f))], fill=255); m = np.asarray(im, float).reshape(n, k, n, k).mean((1, 3)) > 110
    R = [["2" if m[y, x] else "." for x in range(n)] for y in range(n)]
    for y in range(n):
        for x in range(n):
            if R[y][x] == "2": R[y][x] = "3" if y < 3 and x < 5 else "1" if (y + 1 < n and not m[y + 1, x]) else "2"
    for x, y in ((5, 5),): R[y][x] = "."                                                                   # old holes
    for t, c in zip(tips, mid):
        for u in np.linspace(0, 1, 60):
            x, y = ((1 - u) ** 2 * a + 2 * u * (1 - u) * b + u * u * e for a, b, e in zip(W, c, t)); R[min(n - 1, int(y))][min(n - 1, int(x))] = "y" if u > .85 else "b" if t is tips[0] else "4"
    return ["".join(r) for r in R]

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_sail_r": ("x_head", (-4.9, 30, .8)), "sway_sail_l": ("x_head", (4.9, 30, .8)), "sway_hair": ("x_head", (0, 30, 4)), "sway_beard": ("x_head", (0, 25, -4.4)),
                              "x_body": (None, HP), "sway_cloak": ("x_body", (0, 24, 3)), "sway_cloak_end": ("sway_cloak", (0, 13, 5.4)), "x_arm_r": (None, (-5, 22, 0))}); H = "x_head"
    # ---- the helm is the skull of a dragon: brain case over the crown, muzzle above the brow like the peak of a cap, hollow sockets with a last ember, teeth along the jaw
    a.one(H, [-4, 30.4, -4], [8, 3, 8], {"front": ["BBBBBBBB", "kBBBBBBk", "kBBBBBBk"], "back": ["BBBttBBB", "BBtBBtBB", "gggggggg"], "left": ["BBBBBBBB", "kkBBBBBB", "kgggggggg"[:8]], "right": ["BBBBBBBB", "BBBBBBkk", "gggggggk"], "top": ["BBBBBBBB"] * 8, "bottom": ["dddddddd"] * 8}, .75, seed=2)
    a.one(H, [-3, 30.3, -8.4], [6, 3, 4], {"front": ["BBBBBB", "BBBBBB", "i.ii.i"], "left": ["BBBB", "gggB", ".i.i"], "right": ["BBBB", "Bggg", "i.i."], "top": ["BBggBB"] * 4}, .1, [-6, 0, 0], [0, 31, -4.6], seed=3)
    a.one(H, [-2, 31.3, -10.0], [4, 2, 2], {"front": ["BBBB", "kBBk"], "left": ["BB", "BB"], "right": ["BB", "BB"], "top": ["BggB"] * 2, "bottom": ["dddd"] * 2}, 0, [-6, 0, 0], [0, 31, -4.6], seed=4)
    for s in (-1, 1):
        a.strap(H, (s * 4.9, 35.0, -2.2), (s * 2.6, 33.7, -7.6), 2, 1, lambda w, h, d: six(["BB"] * (h - 1) + ["yy"], ["B"] * (h - 1) + ["y"], w, d, "B"), (0, 1, 0), seed=5)                              # brow ridges
        a.strap(H, (s * 5.1, 31.6, -2.8), (s * 5.3, 25.2, -5.2), 3, 1, lambda w, h, d, s=s: sheet([(r if s < 0 else r[::-1]) for r in (["gbb", "bbb", "gbc", "gb.", "gb.", ".y.", ".y."] + ["..."] * 9)[:h]], d, "b"), (s, 0, -.12), seed=6)       # cheek prongs beside the face, never over it
    a.strap(H, (0, 33.0, -8.8), (0, 36.0, -10.4), 2, 1, tooth(2), (1, 0, 0), seed=7); a.strap(H, (0, 33.4, -5.6), (0, 38.6, -5.0), 3, 1, tooth(3, True), (1, 0, 0), seed=8)
    S = sail()
    for s, b in ((-1, "sway_sail_r"), (1, "sway_sail_l")):
        u = np.array((s * .86, -.30, .40)); u /= np.linalg.norm(u); v = np.array((s * .50, 1, .22)); v -= u * (u @ v); v /= np.linalg.norm(v); root = np.array((s * 4.7, 29.8, .8)); nrm = np.cross(u, v) * s; nrm = nrm if nrm[2] < 0 else -nrm
        lo = root + u * 4.1; hi = lo + v * 8.4; wrist = hi + u * (1.95 - 4.5)
        a.strap(b, hi, lo, 9, 1, lambda w, h, d, s=s: sheet([r if s > 0 else r[::-1] for r in (S + ["." * 9] * 2)[:h]], d, ".") , nrm, seed=9, inflate=-.2)
        a.strap(b, wrist + v * .8, root + u * .6, 1, 1, lambda w, h, d: six(["b"] * (h - 2) + ["y"] * 2, ["c"] * (h - 2) + ["y"] * 2, w, d, "y"), nrm, seed=10, inflate=.25)
    # ---- silver hair out from under the skull, blown towards their right; a short full beard, the mouth stays free
    for i, (p, q, w, t, c) in enumerate((((-3.4, 30, 4.6), (-6.0, 22.4, 7.0), 3, "mid", 3), ((-.6, 30, 4.9), (-2.0, 21.4, 7.2), 4, "light", 3), ((2.6, 30, 4.7), (2.6, 22.0, 6.8), 3, "mid", 3), ((1.2, 29.6, 4.4), (-.2, 21.6, 6.0), 3, "dark", 2))): a.strap("sway_hair", p, q, w, 1, strand(t, c, True), (0, 0, 1), seed=20 + i)
    a.strap("sway_hair", (-4.8, 30, 2.6), (-9.2, 24.8, 6.6), 3, 1, strand("light", 3), (-.6, .3, 1), seed=25)
    for s in (-1, 1): a.strap(H, (s * 4.8, 30, 1.6), (s * 5.4, 23.8, 2.6), 3, 1, strand("mid", 3, s > 0), (s, 0, .1), seed=27); a.strap(H, (s * 4.0, 30, -4.6), (s * 4.5, 26.4, -4.9), 1, 1, strand("light"), seed=29)
    a.strap("sway_beard", (0, 24.7, -4.4), (0, 22.4, -4.9), 4, 1, lambda w, h, d: sheet((["WVVW", "VUUV", ".VV."] + ["...."] * 4)[:h], d, "V"), seed=30, over=.3)
    for s in (-1, 1): a.strap("sway_beard", (s * 3.0, 25.6, -4.3), (s * 2.7, 23.2, -4.6), 2, 1, strand("beard", 1, s < 0), seed=31, over=.4)
    # ---- their right shoulder wears the head of the beast, hide and teeth and all: skull, muzzle, gold eye, two horns, five fangs over the arm
    A = "x_arm_r"
    def skull(w, h, d):
        top = [("3" if x in (0, w - 1) else scales(x, y)) for y in range(h) for x in range(w)]; top = ["".join(top[y * w:y * w + w]) for y in range(h)]
        eye = [list("21234"[:d]) for _ in range(h)]
        for y, r in zip(range(2, 5), ("kk4", "Oo4", "kk5")): eye[y][2:5] = r[::1][:3] if d == 5 else r
        R = ["".join(r) for r in eye]; return {"front": top, "back": ["1" * w] * h, "right": R, "left": [r[::-1] for r in R], "top": ["2" * w] * d, "bottom": ["1" * w] * d}
    def muzzle(w, h, d):
        top = ["".join(("4" if x in (0, w - 1) else "5" if x == w // 2 else scales(x, y)) for x in range(w)) for y in range(h)]; R = ["t" + "2" * (d - 2) + "4" if y % 2 else "t" + "3" * (d - 2) + "4" for y in range(h)]; R[h - 2] = "t" + "k" + "3" * (d - 3) + "4"
        return {"front": top, "back": ["0" * w] * h, "right": R, "left": [r[::-1] for r in R], "top": ["2" * w] * d, "bottom": ["4" * w] * d}
    a.strap(A, (-2.8, 25.4, -.2), (-9.2, 25.4, .5), 8, 5, skull, (.1, 1, -.25), seed=40, over=.2); a.strap(A, (-8.4, 25.6, .4), (-15.0, 22.8, 1.6), 6, 4, muzzle, (-.4, 1, -.25), seed=41)
    for p, q, w in (((-7.6, 22.8, -3.6), (-7.4, 18.6, -4.2), 2), ((-10.6, 22.8, -3.0), (-10.9, 17.8, -3.7), 2), ((-13.2, 21.6, -2.0), (-14.0, 17.6, -2.6), 2), ((-9.4, 22.8, 4.2), (-9.7, 18.6, 4.8), 2), ((-12.8, 21.6, 4.2), (-13.5, 17.4, 4.6), 2)): a.strap(A, p, q, w, 1, tooth(2), seed=42)
    for z in (-3.0, 2.6): a.strap(A, (-6.6, 26.4, z), (-7.6, 31.0, z * 1.7), 2, 2, lambda w, h, d: six(["cb"] * (h - 2) + ["ii"] * 2, ["cb"] * (h - 2) + ["ii"] * 2, w, d, "t", "i"), (0, .3, -1), seed=43, inflate=-.2)
    a.strap(A, (-4.6, 26.3, -3.6), (-8.8, 26.9, -3.7), 1, 1, lambda w, h, d: six(["4"] * (h - 1) + ["b"], ["4"] * (h - 1) + ["b"], w, d, "4"), (0, 1, 0), seed=45, inflate=.2)
    a.strap(A, (-13.0, 24.0, 1.3), (-14.6, 27.0, 1.3), 2, 1, tooth(2), (0, 0, -1), seed=44)
    # ---- the cloak: the same dragon's hide in four torn lengths, its back spines still standing in one line from the neck to the hem
    C, L = "sway_cloak", "sway_cloak_end"
    for i, (x0, x1, x2, w, z, rag) in enumerate(((-5.4, -6.8, -7.8, 5, 0, (3, 1, 0, 2, 4)), (-1.9, -2.2, -2.4, 5, .5, (1, 0, 2, 0, 1)), (1.9, 2.2, 2.4, 5, .25, (2, 0, 1, 3, 1)), (5.4, 6.8, 7.8, 5, .75, (5, 3, 0, 1, 2)))):
        fr = (x1 * .05, 0, -1); a.strap(C, (x0, 24.6, 2.9 + z), (x1, 13.2, 5.4 + z), w, 1, hide(), fr, seed=50 + i); a.strap(L, (x1, 13.8, 5.3 + z), (x2, 1.6, 9.2 + z), w, 1, hide(rag), fr, seed=54 + i)
    for i, (b, p, q) in enumerate(((C, (-2.0, 23.4, 4.0), (-2.2, 25.0, 9.0)), (C, (-2.2, 19.4, 5.0), (-2.4, 20.6, 10.6)), (C, (-2.4, 15.2, 6.0), (-2.6, 15.8, 11.2)), (L, (-2.7, 10.8, 7.2), (-2.9, 10.8, 11.8)), (L, (-2.9, 6.6, 8.4), (-3.1, 6.2, 12.2)))):
        p, q = np.array(p), np.array(q); a.strap(b, p, q, 3 if i < 3 else 2, 2, spine, (1, 0, 0), seed=60, inflate=-.1, over=0)
        if i < 4: a.strap(b, p + (q - p) * .9 + (0, .5, 0), p + (q - p) * 1.4 + (0, .9, 0), 1, 1, lambda w, h, d: six(["i"] * h, ["i"] * h, w, d, "i"), (1, 0, 0), seed=61, inflate=.1)
    return a.save("dragonbane_templar_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B), "sway_tabard": ("armorBody", (0, 12, -3.4)), "sway_strap": ("armorBody", (3.4, 12, -3.6)), "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0)),
                             "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0)), "armorRightBoot": (None, (-2, 12, 0)), "armorLeftBoot": (None, (2, 12, 0))}); T = "armorBody"
    # ---- breastplate: a full shell, a second one over the ribs with gold edges, old cracks, the gold star of the order
    front = ["pppppppp", "pppppppp", "pppppppp", "pppppppp", "pppppppp", "pppppppp", "qppppppq", "pqppppqp", "ppqqqqpp", "pppppppp", "pppppppp", "gggggggg"]; side = ["pppp"] * 11 + ["gggg"]
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": ["pppppppp"] * 11 + ["gggggggg"], "left": side, "right": side}, .4, seed=4)
    a.one(T, [-4, 18, -2], [8, 5, 4], {"front": ["pppppppp", "ppqppppp", "pppqpppp", "pppppppp", "gg....gg"], "back": ["pppppppp"] * 4 + ["gggggggg"], "left": ["pppp"] * 4 + ["gggg"], "right": ["pppp"] * 4 + ["gggg"], "top": ["pppppppp"] * 4, "bottom": ["dddddddd"] * 4}, .95, seed=5)
    a.one(T, [-4, 22.6, -3], [8, 2, 6], six(["gggggggg", "pppppppp"], ["gggggg", "pppppp"], 8, 6, "d"), .35, seed=6)
    star = ["..y..", "..y..", ".yyy.", "yyOyy", ".yyy.", "..y..", "..g..", "..g.."]; a.one(T, [-2.5, 14.6, -4.1], [5, 8, 1], sheet(star, 1, "."), 0, seed=7)
    disc = lambda n: ([".gg.", "gyyg", "gyyg", ".gg."] if n == 4 else [".g.", "gyg", ".g."])
    for x, y, n in ((-4.4, 22.2, 4),): a.one(T, [x - n / 2, y - n / 2, -4.6], [n, n, 1], sheet(disc(n), 1, "g"), .1, seed=8)
    # ---- two belts, one level, one slung, with the six-pointed star of the card
    belt = lambda n, m=(): "".join("g" if i in m else "l" for i in range(n)); a.one(T, [-4, 12, -2], [8, 2, 4], {"front": [belt(8, (1, 6)), belt(8)], "back": [belt(8)] * 2, "left": ["llll"] * 2, "right": ["llll"] * 2, "top": ["llllllll"] * 4}, 1.05, seed=13)
    a.one(T, [-4, 9.8, -2], [8, 2, 4], {"front": [belt(8, (6,)), belt(8, (6,))], "back": [belt(8)] * 2, "left": ["llll"] * 2, "right": ["llll"] * 2, "top": ["llllllll"] * 4}, 1.3, [0, 0, 9], [0, 11, 0], seed=14)
    a.one(T, [-1.5, 9.6, -4.4], [3, 3, 1], sheet(["ggg", "gOg", "ggg"], 1, "g"), .1, [0, 0, 45], [0, 11.1, -3.9], seed=15)
    # ---- the white tabard with the dark green cross, a side cloth on either hand, one loose belt end
    def tab(w, h, d):
        R = [["w"] * w for _ in range(h)]
        for y in range(h):
            for x in range(w):
                if x in (w // 2 - 1, w // 2) and 2 < y < h - 1 or y in (4, 5) and 0 < x < w - 1: R[y][x] = "e"
        R[h - 1] = list("g" * w); R[0] = list("U" * w); return {"front": ["".join(r) for r in R], "back": ["U" * w] * h, "left": ["w" * d] * (h - 1) + ["g" * d], "right": ["w" * d] * (h - 1) + ["g" * d]}
    a.strap("sway_tabard", (0, 11.0, -3.5), (0, 1.0, -4.9), 6, 1, tab, seed=20)
    for s in (-1, 1): a.strap("sway_tabard", (s * 3.9, 10.8, -2.9), (s * 5.0, 1.8, -4.0), 3, 1, swap(hide((0, 1, 2) if s < 0 else (2, 1, 0))), (s * .4, 0, -1), seed=21)
    a.strap("sway_strap", (2.7, 10.6, -4.2), (3.5, 3.4, -5.4), 1, 1, lambda w, h, d: six(["l"] * (h - 2) + ["g"] * 2, ["l"] * (h - 2) + ["g"] * 2, 1, 1, "g"), seed=22)
    # ---- legs: hip plates turned out, knee cops with a point, greaves
    def tasset(w, h, d): R = ["g" * w] + ["g" + "p" * (w - 2) + "g"] * (h - 3) + ["gg" + "p" * (w - 4) + "gg" if w > 4 else "gppg"[:w], "." + "g" * (w - 2) + "."]; return sheet(R, d, "g")
    for s, n in ((-1, "Right"), (1, "Left")):
        a.strap(f"armor{n}Leg", (s * 4.9, 11.6, -.2), (s * 6.9, 5.4, -.2), 5, 1, tasset, (s, 0, 0), seed=25, lift=1); a.strap(f"armor{n}Leg", (s * 3.8, 11.2, -3.3), (s * 5.2, 6.4, -4.7), 4, 1, tasset, (s * .5, 0, -1), seed=26)
        b = f"armor{n}Boot"; x = -4 if s < 0 else 0; a.one(b, [x, 5, -2], [4, 3, 4], six(["gppg", "pggp", ".gg."], ["pppp", "gppg", "...."], 4, 4, "p", "d"), .7, seed=27); a.one(b, [x, 0, -2], [4, 5, 4], six(["pppp", "pqpp", "pppp", "gppg", "gggg"], ["pppp", "pppp", "pppp", "pppp", "gggg"], 4, 4, "g", "l"), .4, seed=28)
        a.one(b, [x, 0, -4], [4, 2, 2], six(["pggp", "gggg"], ["pp", "gg"], 4, 2, "p", "l"), .3, seed=29)
        # ---- arms: a flared cuff, the bracer, plated knuckles
        r = f"armor{n}Arm"; x = -8 if s < 0 else 4; a.one(r, [x, 15.6, -2], [4, 2, 4], lame(4, 2, 4), 1.0, seed=30); a.one(r, [x, 13.4, -2], [4, 3, 4], lame(4, 3, 4), .55, seed=31); a.one(r, [x, 12, -2], [4, 1, 4], six(["pqpq"], ["pqpq"], 4, 4, "p", "q"), .4, seed=32)
    a.one("armorRightArm", [-8, 18.0, -2], [4, 4, 4], lame(4, 4, 4, "e"), .7, seed=33)                 # dark hide under the fangs, so that they stand out
    # ---- their left shoulder: three falling plates
    b = "armorLeftArm"; a.one(b, [4, 22, -2.5], [5, 3, 5], {**lame(5, 3, 5), "top": ["ppgpp", "pgggp", "ggygg", "pgggp", "ppgpp"]}, .55, [0, 0, 10], [4, 23, 0], seed=35); a.one(b, [4.6, 19.6, -2.5], [5, 3, 5], lame(5, 3, 5), .3, [0, 0, 14], [4, 23, 0], seed=36); a.one(b, [4.2, 17.6, -2], [4, 2, 4], lame(4, 2, 4), .8, [0, 0, 5], [4, 20, 0], seed=37)
    return a.save("dragonbane_templar_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, f" glow {p[1] + q[1]} pixels, {g:.1%}"); motion = {}
    for f in ("parts", "armour"):
        for b in json.load(open(os.path.join(OUT, f"dragonbane_templar_{f}.geo.json")))["minecraft:geometry"][0]["bones"]:
            if b["name"].startswith("sway_"): motion[b["name"]] = {"file": f, "cubes": len(b["cubes"])}
    json.dump(motion, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); assert n <= 85, n; assert g < .05
