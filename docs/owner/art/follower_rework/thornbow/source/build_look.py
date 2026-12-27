"""Thornbow Scout, new look (PREVIEW, not in the mod): skin, hair, ears, cloak, scarf, leather, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). The turned-cube kit (Kit, strand, sheet, four) is the Heavenpiercer's, imported and not changed."""
import importlib.util, json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); s_ = importlib.util.spec_from_file_location("hp_look", os.path.join(HERE, "..", "..", "heavenpiercer", "source", "build_look.py")); hp = importlib.util.module_from_spec(s_); s_.loader.exec_module(hp)
from skin_kit import Skin
from heads import paint_head
OUT = hp.OUT = os.path.join(HERE, "..", "model"); strand, sheet, four = hp.strand, hp.sheet, hp.four
class Kit(hp.Kit):
    def one(self, bone, o, size, art, *a, **k): super().one(bone, o, size, art(*size) if callable(art) else art, *a, **k)
hp.LIGHT, hp.CRYSTAL = ["#bfe2ff", "#eaf6ff"], []                                        # the only light: the heart of the brooch
flat = lambda c: [c] * 5
MATS = {"s": ["#a8685a", "#cc8f7a", "#e6b098", "#f3c9b0", "#fbdcc6"], "h": ["#421519", "#6a2423", "#94392c", "#b8543a", "#de8256"],                                  # skin; copper hair
        "l": ["#34191b", "#552a28", "#7a3f36", "#985645", "#b87558"], "k": ["#1a1318", "#292024", "#3b2e31", "#524143", "#6d5856"],                                   # red-brown jerkin; dark leather
        "c": ["#1b232d", "#29343f", "#394853", "#4c5e69", "#657985"], "i": ["#141a23", "#1d2630", "#26313c", "#313e4a", "#3f4e5a"],                                    # blue-grey cloak and its lining
        "b": ["#2f4a80", "#456aa6", "#6190c8", "#89b4e0", "#b7d6f2"], "w": ["#8d8497", "#b5abb6", "#d8cfd0", "#ece6e0", "#faf6ee"],                                      # blue scarf; linen
        "v": ["#5c6780", "#8a97ad", "#b6c2d0", "#dbe4ec", "#ffffff"], "t": ["#1c1a22", "#282630", "#35333e", "#454350", "#5a5865"], "r": ["#4f1220", "#74192a", "#9c2636", "#be3d42", "#e07060"], "R": ["#6e0f1a", "#931824", "#b8252c", "#d8443c", "#f07a62"],     # silver; trousers; berries and leaves
        "D": flat("#5a1e20"), "M": flat("#872f28"), "L": flat("#a9442f"), "S": flat("#c65f3a"), "O": flat("#e08a58"), "e": flat("#8a98a6"), "f": flat("#6f7f8d"), "z": flat("#c4bab2"), "x": flat("#bfe2ff"), "y": flat("#eaf6ff"), "q": flat("#5f7284"), "n": flat("#c3e0f7"), "E": flat("#d08a74"), "P": flat("#d8463f"), "Q": flat("#ae232c"), "G": flat("#7d1220")}
hp.MATS.clear(); hp.MATS.update(MATS)

def skin():
    s = Skin(MATS, slim=True); paint_head(s, "noelle", "#7a2430", "#cf6a5c", "#3a0f14", "#c4b4b8"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, o)
    for y in range(8):
        for x in range(8):
            if y > 1: F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
            if y > 0: F(x, y, None, True)
    for x in (1, 2, 5, 6): F(x, 3, "#3a0f14")
    for a, b in ((1, 2), (6, 5)): F(a, 4, "#fff6f0"); F(b, 4, "#6e1a26"); F(a, 5, "#f2e4e0"); F(b, 5, "#bd5a4c")
    F(0, 3, "#3a0f14"); F(7, 3, "#3a0f14")                                               # the drawn-out corner makes the look sharp
    for x in (0, 1, 6, 7): F(x, 2, ("s", 3))
    F(2, 2, ("h", 1)); F(5, 2, ("h", 1))
    for x, y in ((1, 6), (6, 6)): F(x, y, "#cf8a70")
    for x, y in ((0, 5), (7, 5), (2, 6), (5, 6)): F(x, y, "#e3a68d")                       # freckles
    F(3, 7, ("s", 1)); F(4, 7, ("s", 1))
    for f, r in {"right": (8, 8, 8, 7, 6, 4, 3, 3), "left": (3, 3, 4, 6, 7, 8, 8, 8), "back": (8,) * 8}.items():                                    # combed back, longer towards the nape
        for x in range(8):
            for y in range(8):
                m = ("DMLMLLMD" if f == "back" else "MLMDMLMD" if f == "right" else "DMLMDMLM")[x]; on = y < r[x]; s.px("head", f, x, y, (m, 2) if on else ("s", 2 if (x < 7 if f == "right" else x > 0) else 3)); s.px("head", f, x, y, ({"D": "M", "M": "L", "L": "S"}[m], 2) if on and x % 2 and y < r[x] - 1 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMLLMLM"[x], 2)); s.px("head", "top", x, y, None, over=True)
    # body: linen shirt under a laced red-brown jerkin, dark trousers
    s.strip("body", ["wwww|wwwwwwww|wwww|wwwwwwww", "wwww|lwwwwwwl|wwww|llllllll", "wwww|llwwwwll|wwww|llllllll", "wwww|lllwwlll|wwww|llllllll"] + ["llll|llllllll|llll|llllllll"] * 7 + ["tttt|tttttttt|tttt|tttttttt"], seed=11, folds=.18)
    s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["tttttttt"] * 4)
    for y in range(4, 11): F2 = lambda x, l: s.px("body", "front", x, y, ("l", l)); F2(3, 4 if y % 3 == 1 else 0); F2(4, 4 if y % 3 == 1 else 0); F2(1, 3); F2(6, 3); F2(0, 1); F2(7, 1)       # a laced seam down the middle
    s.strip("body", ["....|........|....|........"] * 4 + ["....|l......l|....|l......l"] * 5 + ["....|........|....|........"] * 3, over=True, seed=9)
    # arms: wide linen sleeves, dark fingerless gloves, bare fingers
    W, K, S = "wwww|www|wwww|www", "kkkk|kkk|kkkk|kkk", "ssss|sss|ssss|sss"; s.strip("arm_r", [W] * 6 + [S] + [K] * 3 + [S] * 2, seed=5, folds=.22); s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    # legs: slate trousers with a knee patch, dark boots
    T = "tttt|tttt|tttt|tttt"; s.strip("leg_r", [T] * 3 + ["tttt|tkkt|tttt|tttt"] * 3 + [T] + ["kkkk|kkkk|kkkk|kkkk"] * 5, seed=6, folds=.2); s.cap("leg_r", "top", ["tttt"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 4 + ["...k|....|k...|...."] + [M] * 7, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, "thornbow.png"))

def picture(front):
    """a thin plate from its front picture ('.' = hole); each edge follows the first and last pixel of the row; a strap that comes out a row longer or shorter repeats or drops one"""
    def fn(w, h, d):
        assert all(len(r) == w for r in front), (w, front); R = [front[int((y + .5) * len(front) / h)] for y in range(h)]; f = sheet(R, d); f["top"] = [R[0]] * d; f["bottom"] = [R[-1]] * d; return f
    return fn
def cloth(m, inn, miss, sprig=(), hem="f"):
    """a length of cloak: outside m with silver leaves, inside inn; miss = how far each column ends above the lowest one, None = a cut in the middle of a run (no hem)"""
    def fn(w, h, d):
        def f(q, deco):
            R = [[q] * w for _ in range(h)]
            for c in range(w):
                if miss is not None:
                    e = h - 1 - miss[c]; R[e][c] = hem
                    for y in range(e + 1, h): R[y][c] = "."
            for x, y in sprig if deco else ():
                y = y if y >= 0 else h + y
                if 0 <= y < h and R[y][x] == q: R[y][x] = "q"
            return ["".join(r) for r in R]
        out, lin = f(m, True), f(inn, False); return {"back": [r[::-1] for r in out], "front": lin, "left": [r[-1] * d for r in out], "right": [r[0] * d for r in out], "top": [m * w] * d}
    return fn

def parts():
    HP = (0, 24, 0); H = "x_head"; a = Kit({H: (None, HP, ""), "sway_tail": (H, (0, 33.4, 5.6), ""), "sway_tail_end": ("sway_tail", (0, 34.6, 10.6), ""), "sway_locks": (H, (0, 30.5, -4), "")})
    # ---- fringe: parted over their left eye, four uneven strands that stop above the brows, two long locks before the ears
    for p, q, w, t, sh, c, n, fl in (((1.0, 32.8, -4.3), (-2.0, 29.6, -5.2), 3, "light", True, 2, (-.15, .1, -1), True), ((-1.6, 32.7, -4.0), (-4.1, 28.6, -4.8), 2, "mid", False, 2, (-.3, 0, -1), True), ((1.2, 32.8, -4.4), (3.0, 29.8, -5.1), 2, "light", False, 2, (.1, .1, -1), False), ((2.7, 32.6, -4.0), (4.6, 28.2, -4.7), 2, "mid", False, 2, (.35, 0, -1), False)):
        a.strap(H, p, q, w, 1, strand(t, sh, c, fl), n, seed=2)
    for s in (-1, 1): a.strap("sway_locks", (s * 4.4, 31.0, -3.2), (s * 5.2, 23.4 - .8 * s, -3.9), 2, 1, strand("dark" if s < 0 else "mid", False, 3, s < 0), (s * .8, 0, -1), seed=8)
    # ---- two broad sweeps over the crown, gathered in a dark tie with a bow
    for s in (-1, 1): a.strap(H, (s * 2.0, 32.6, -4.5), (s * 1.3, 33.6, 4.6), 4, 1, strand("light" if s < 0 else "mid", True, 0, s < 0), (s * .12, 1, 0), seed=7)
    a.one(H, [-2, 31.6, 4.2], [4, 4, 2], four(lambda w, h: ["k" * w, "c" * w, "k" * w, "c" * w], 4, 4, 2, "k"), .1, [-28, 0, 0], [0, 33.6, 5.2], seed=3)
    a.one(H, [-3.5, 32.4, 6.0], [7, 3, 1], picture(["kc...ck", "kkkckkk", "kc...ck"]), .1, [-28, 0, 0], [0, 33.6, 5.4], seed=4)
    # ---- the messy ponytail: three locks that rise, break over and end at different heights, all apart
    for i, (t, w, pts) in enumerate((("light", (3, 4, 3), [(.1, 33.8, 6.2), (.8, 36.2, 9.8), (1.4, 33.0, 13.8), (2.6, 26.6, 15.4)]), ("mid", (3, 4, 3), [(-.6, 33.6, 6.4), (-3.0, 34.8, 9.8), (-4.6, 29.6, 12.2), (-6.4, 23.6, 12.4)]), ("dark", (3, 4, 3), [(.6, 33.2, 6.4), (2.6, 32.8, 9.6), (3.8, 27.0, 11.2), (5.6, 20.4, 11.8)]))):
        for j in range(3): a.strap("sway_tail" if j < 2 else "sway_tail_end", pts[j], pts[j + 1], w[j], 1 if j == 2 else 2, strand(t, j == 1, 4 if j == 2 else 0, i != 1), ((-.2, .3, -.3)[i], .6, 1), over=1.2, seed=20)
    # ---- long pointed ears that stand out and back, and the sprig of red berries and leaves over the right one
    ear = ["sssssss", "sEEEs..", "sss...."]
    for s in (-1, 1): a.one(H, [3.6 if s > 0 else -10.6, 26.2, -1.0], [7, 3, 1], picture(ear if s > 0 else [r[::-1] for r in ear]), 0, [0, -s * 34, -s * 24], [s * 4, 27.6, -.5], seed=30)
    for q in ((-6.6, 33.8, 4.2), (-7.6, 30.4, 4.8)): a.strap(H, (-4.9, 31.0, .6), q, 3, 1, picture([".r.", "rRr", "rRr", "rR.", ".r."]), (-.6, .1, -.8), over=.4, seed=33, lift=0)
    a.one(H, [-6.6, 29.4, -1.4], [2, 3, 4], {"front": ["PQ", "QP", ".G"], "back": ["QP", "PG", "Q."], "left": ["QPQG", "PGQP", ".QP."], "right": ["GQPQ", "PQGP", ".PQ."], "top": ["PQ", "QG", "PQ", "QP"], "bottom": ["GQ", "QG"] * 2}, 0, [12, 0, 0], [-5, 31, 1], seed=36)      # lit berries among darker ones
    return a.save("thornbow_parts")

def armour():
    B = (0, 24, 0); T = "armorBody"; a = Kit({T: (None, B, ""), "sway_cloak_r": (T, (-3.6, 23, 3), ""), "sway_cloak_m": (T, (0, 23, 3), ""), "sway_cloak_l": (T, (3.6, 23, 3), ""), "sway_scarf": (T, (-1.6, 22.8, 3.8), ""), "sway_scarf_end": ("sway_scarf", (-4.3, 16.9, 6.3), ""), "sway_drape": (T, (-1, 21.6, -3), ""),
             "sway_skirt": (T, (0, 11.6, 0), ""), "sway_quiver": (T, (0, 23, 3), ""), "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightBoot": (None, (-2, 12, 0), ""), "armorLeftBoot": (None, (2, 12, 0), "")})
    # ---- straps over the jerkin: one round the chest, one across it, with silver buckles
    front = ["........"] * 4 + ["kk......", "kkkvvkkk", "..kv.v..", "...kvvk.", ".....kk.", "......kk"] + ["........"] * 2; back = ["......kk", ".....kk.", "....kk..", "...kk...", "..kk....", "kkkkkkkk"] + ["........"] * 6; side = ["...."] * 5 + ["kkkk"] + ["...."] * 6
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": back, "left": side, "right": side}, .35, seed=4)
    # ---- belt with a big silver buckle, a pouch on the left hip, the quiver slung across the lower back with its mouth at the string hand
    belt = lambda w: ["k" * w, "l" * w]; a.one(T, [-4, 11, -2], [8, 2, 4], {f: belt(8 if f in ("front", "back") else 4) for f in ("front", "back", "left", "right")} | {"top": ["kkkkkkkk"] * 4, "bottom": ["kkkkkkkk"] * 4}, .6, seed=13, lift=1)
    a.one(T, [-1.5, 10.5, -3.8], [3, 3, 1], picture(["eee", "eke", "eee"]), 0, seed=14)
    a.one(T, [2.0, 7.6, -4.4], [4, 4, 2], four(lambda w, h: ["l" * w, "l" * w, ("kvvk" if w > 2 else "kk"), "l" * w], 4, 4, 2, "l"), .05, [0, -14, 0], [4, 10, -3], seed=15, lift=1)
    tube = lambda w, h, d: four(lambda q, b: ["k" * q, "e" * q] + ["l" * q] * (b - 4) + ["e" * q, "k" * q], w, h, d) | {"top": ["i" * w] * d, "bottom": ["k" * w] * d}
    a.strap("sway_quiver", (6.8, 16.4, 6.2), (.4, 8.6, 7.6), 4, 3, tube, (0, 0, 1), over=0, seed=16, lift=1)
    a.strap("sway_quiver", (10.4, 21.0, 5.4), (6.2, 15.7, 6.3), 4, 2, lambda w, h, d: four(lambda q, b: (["b.b.", "w.w.", "w.w.", "w.w.", "k.k.", "k.k.", "k.k."] if q == 4 else ["b.", "w.", "w.", "w.", "k.", "k.", "k."])[:b], w, h, d), (0, 0, 1), over=0, seed=17)
    # ---- cloak: three lengths in two parts each, silver leaves along the hem; a hood lies behind the neck, the shoulder cape is longer on the left
    for i, (b, x0, x1, x2, w, miss, z) in enumerate((("sway_cloak_r", -3.2, -4.4, -6.2, 6, (0, 0, 1, 1, 2, 3), 0), ("sway_cloak_m", 0, 0, 0, 6, (2, 1, 0, 0, 1, 2), .7), ("sway_cloak_l", 3.2, 4.4, 6.2, 6, (3, 2, 1, 1, 0, 0), 0))):
        p, q, e = (x0, 23.4, 2.9 + z), (x1, 12.6, 4.6 + z), (x2, 2.4, 8.2 + z); n = (-x1 * .10, 0, -1); a.strap(b, p, q, w, 1, cloth("c", "i", None), n, seed=20 + i)
        a.strap(b, q, e, w, 1, cloth("c", "i", miss, [(2, -4), (2, -5), (2, -6), (2, -7), (2, -8), (3, -5), (1, -7), (3, -9)]), n, seed=24 + i)
    a.one(T, [-4, 20.4, 2.4], [8, 4, 3], four(lambda w, h: ["c" * w] * 3 + ["i" * w], 8, 4, 3) | {"top": ["cccccccc", "ciiiiiic", "iiiiiiii"], "bottom": ["iiiiiiii"] * 3}, .3, [18, 0, 0], [0, 22, 3], seed=28)
    for s, arm in ((-1, "armorRightArm"), (1, "armorLeftArm")): a.one(arm, [-7 if s < 0 else 4, 20, -2], [3, 4, 4], four(lambda w, h: ["c" * w] * 3 + ["e" * w], 3, 4, 4, "c") | {"bottom": ["iii"] * 4}, .75, [0, 0, s * 7], [s * 4, 24, 0], seed=30 + s)
    a.strap(T, (4.2, 24.0, -2.6), (3.2, 16.4, -3.9), 5, 1, picture(["ccccc", "ccccc", "ccccc", "cccqc", "ccqcc", "fcccf", ".fcff", "..ff."]), (.15, 0, -1), over=.3, seed=33)
    # ---- the blue scarf: wound round the neck, one end across the chest with a fringe, one long end that flies behind on the right
    a.one(T, [-4, 21.2, -2], [8, 3, 4], four(lambda w, h: ["b" * w] * h, 8, 3, 4, "b"), .85, [0, 0, 5], [0, 22.6, 0], seed=40, lift=0)
    a.strap("sway_drape", (-.8, 22.0, -3.3), (-3.6, 13.8, -4.2), 3, 1, picture(["bbb", "bbb", "bbb", "bbn", "bnb", "bbb", "bbb", "nnn", "bbb", "b.b"]), (-.15, 0, -1), seed=41, lift=0)
    a.strap("sway_scarf", (-2.2, 23.4, 4.2), (-4.4, 16.6, 6.4), 4, 1, picture(["bbbb", "bbbb", "bnbb", "bbnb", "bnbb", "bbbb", "bbbb"]), (-.25, .3, 1), seed=42); a.strap("sway_scarf_end", (-4.3, 16.9, 6.3), (-8.6, 10.6, 9.6), 4, 1, picture(["bbbb", "bbbb", "bbnb", "bnbb", "bbbb", "nnnn", "bbbb", "b.bb", "b.b."]), (-.35, .5, 1), seed=43)
    a.one(T, [.7, 18.9, -4.9], [3, 3, 1], picture(["eve", "vxv", "eve"]), 0, [0, 0, 45], [2.2, 20.4, -4.4], seed=44, lift=1)
    # ---- pointed skirt leaves with silver sprigs
    leaf4 = lambda flip: picture([r[::-1] if flip else r for r in ["cccc", "cccc", "cccc", "cqcc", "ccqc", "fccf", ".fcf", "..f."]])
    for s in (-1, 1):
        a.strap("sway_skirt", (s * 2.2, 11.4, -2.9), (s * 3.2, 4.6, -4.4), 4, 1, leaf4(s < 0), (s * .15, 0, -1), over=0, seed=50); a.strap("sway_skirt", (s * 4.5, 11.4, .4), (s * 6.4, 3.8, .6), 4, 1, leaf4(s < 0), (s, .2, 0), over=0, seed=52)
    # ---- rolled sleeves over laced bracers, boots with a turned-down top
    a.one("armorRightArm", [-7, 17.6, -2], [3, 3, 4], four(lambda w, h: ["w" * w, "wzzw"[:w], "z" * w], 3, 3, 4, "w"), .6, seed=60, lift=0); a.one("armorLeftArm", [4, 17.6, -2], [3, 3, 4], four(lambda w, h: ["w" * w, "wzzw"[:w], "z" * w], 3, 3, 4, "w"), .6, seed=61)
    for x, b in ((-7, "armorRightArm"), (4, "armorLeftArm")): a.one(b, [x, 14, -2], [3, 4, 4], four(lambda w, h: ["k" * w, ("lql" if w == 3 else "llll"), ("lql" if w == 3 else "llll"), "k" * w], 3, 4, 4), .35, seed=62)
    for x, b in ((-4, "armorRightBoot"), (0, "armorLeftBoot")): a.one(b, [x, 0, -2], [4, 6, 4], four(lambda w, h: ["l" * w, "l" * w, "kvvk", "k" * w, "k" * w, "k" * w], 4, 6, 4) | {"bottom": ["kkkk"] * 4}, .4, seed=64)
    return a.save("thornbow_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.2%}"); assert n <= 55, "55 cubes are allowed for this look"; assert 0 < g < .05
