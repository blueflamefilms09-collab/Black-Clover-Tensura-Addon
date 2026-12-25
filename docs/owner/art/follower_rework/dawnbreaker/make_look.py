"""Dawnbreaker Knight rework, PREVIEW ONLY: skin, moving parts (hair, halo, wings, cape) and white plate. Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B make_look.py   -> dawnbreaker.png, dawnbreaker_parts.*, dawnbreaker_armour.* next to this file (both pieces with a _glow.png)"""
import math, os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, n)
MATS = {"s": ["#5a3328", "#7a4836", "#955d45", "#ad7356", "#c48c6c"], "h": ["#1b1216", "#2a1d20", "#3a292a", "#4e3936", "#664d45"],
        "w": ["#e0ae80", "#f7d6aa", "#ffedd0", "#fff6e2", "#fffdf4"], "W": ["#fff3d8", "#fff6e0", "#fff9e8", "#fffcf0", "#fffef6"], "g": ["#8f5a1c", "#bd812a", "#e3aa3e", "#f5c654", "#ffe07e"], "o": ramp("#e4602a", 1.05), "k": ramp("#5a3a30", 1.1)}
# W, y = the one-pixel light on an upper edge (white, gold); c = cream; l = cape lining, darker so that it stays behind; m = quiet gold for the suns on cloth, q = the plain orange round them; G = what gives light
EXTRA = {"c": ["#d9a878", "#ecc99a", "#f8e2ba", "#fdf0d2", "#fff8e6"], "y": ["#ffc238", "#ffc944", "#ffd050", "#ffd75e", "#ffde6c"],
         "l": ["#a8764e", "#bd8a5e", "#cf9d70", "#dcae82", "#e8bf96"], "m": ["#e2983a", "#e69d3e", "#eaa342", "#eda846", "#f0ac4a"], "q": ["#cf5726", "#da5c28", "#e4602a", "#e7662e", "#ea6b32"], "G": ["#ffd873", "#ffe48f", "#ffeeb0", "#fff5cc", "#fffbe6"]}
SIDES = ("front", "back", "left", "right")

def skin():
    """under the plate: white cuirass and trousers, gold collar, leather belt, gold gloves and boots with the white specks and leather squares he has today"""
    s = Skin(MATS); paint_head(s, "folgen", "#a85a12", "#ffb52e", "#1b1216", "#b8a9a4")
    f = ["gggggggg"] + ["wwwwwwww"] * 7 + ["kggggggk", "kkkggkkk", "wwwkkwww", "wwwkkwww"]
    b = ["gggggggg"] + ["wwwwwwww"] * 7 + ["kggggggk", "kkkkkkkk", "wwwwwwww", "wwwwwwww"]
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3, folds=.12); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    row = lambda c: "|".join([c * 4] * 4); none = "....|....|....|...."
    s.strip("body", ["gggg|gg....gg|gggg|gggggggg"] + ["....|........|....|........"] * 7 + ["kkkk|kkkggkkk|kkkk|kkkkkkkk"] + ["....|........|....|........"] * 3, over=True, seed=4)
    s.strip("arm_r", [row(c) for c in "wwwwggggggkg"], seed=5, folds=.12); s.cap("arm_r", "top", ["wwww"] * 4); s.cap("arm_r", "bottom", ["gggg"] * 4)
    s.strip("arm_r", [none] * 10 + ["gggg|gggg|gggg|gggg", none], over=True, seed=6)                    # gold gloves; their white specks are on the wrist edge of the vambrace, which covers the glove
    s.strip("leg_r", [row(c) for c in "kwwwwwwggggg"], seed=7, folds=.12); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", [none] * 5 + ["gggg|gggg|gggg|gggg", "....|.gg.|....|...."] + [none] * 5, over=True, seed=8)
    s.save(out("dawnbreaker.png"))

def lock(m, w, h, d, cut=1):
    """a curl: strands of hair, the last `cut` rows fray"""
    F = ["".join("." if y >= h - cut and w > 1 and (x + y) % 2 else m for x in range(w)) for y in range(h)]; S = [m * d] * h
    return {"front": F, "back": F, "left": S, "right": S, "top": [m * w] * d, "bottom": [m * w] * d}
def feather(w, h, tip="o", quill="g"):
    """one feather plate: a gold quill, white vanes, a gold band, an orange end that is cut slantwise to one clear point on the leading edge (x = 0)"""
    F = [(quill if y < h * .55 else "c").join(("w" * (w // 2), "w" * (w - w // 2 - 1))) for y in range(h - w - 1)] + ["g" * w] + [tip * (w - i) + "." * i for i in range(w)]
    return {"front": F, "back": [r[::-1] for r in F], "right": [r[0] for r in F], "left": [r[-1] for r in F], "top": ["g" * w]}
def flip(art): return {{"left": "right", "right": "left"}.get(f, f): [r[::-1] for r in rows] for f, rows in art.items()}
def hang(a, bone, at, w, h, d, art, rx, ry, rz, seed=1, lift=0):
    """a box that hangs from `at` and turns about it. Returns where the next one hangs. rx > 0 leans the end backwards, rz > 0 to his right."""
    r, q = [rx, ry, rz], [round(float(v), 2) for v in at]
    a.box(bone, [round(q[0] - w / 2, 2), round(q[1] - h, 2), round(q[2] - d / 2, 2)], [w, h, d], art, 0, r, q, seed=seed, mirror=False, lift=lift); return np.array(at, float) + rot(r) @ np.array([0, -(h - .5), 0])
unit = lambda v: np.array(v, float) / np.linalg.norm(v)
def aim(a, bone, at, d, n, w, h, dep, art, s, seed=1, lift=0):
    """a box that runs from `at` along d with its back towards n, given for his right side; s = -1 mirrors it to his left"""
    at, d, n = (np.array(v, float) * (s, 1, 1) for v in (at, unit(d), n)); n = unit(n - d * (n @ d)); R = np.stack([np.cross(-d, n), -d, n], 1)
    r = [round(math.degrees(v), 2) for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(-R[2, 0]), -math.atan2(R[1, 0], R[0, 0]))]; assert np.allclose(rot(r), R, atol=1e-3); hang(a, bone, at, w, h, dep, art if s > 0 else flip(art), *r, seed, lift)

def glow(stem):
    """the mask: only pixels painted with G"""
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*hexrgb(c), 255) for c in EXTRA["G"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png"))
    return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"; n = lambda: (len(a.cubes[H]), len(a.cubes[B])); groups = {}
    def group(name, make): i = n(); make(); j = n(); groups[name] = f"x_head {i[0]}..{j[0] - 1}" if j[0] > i[0] else f"x_body {i[1]}..{j[1] - 1}"
    def hair():                                                    # dark curls that spill out from under the helm, more on his left; the fringe starts below the brow gem
        for x, w, h, rz, rx in ((-3.0, 2, 3, 14, -8), (-1.2, 2, 2, 12, -12), (2.8, 3, 2, -14, -8)): hang(a, H, (x, 30.0, -4.35), w, h, 1, lock("h", w, h, 1), rx, 0, rz, 3)
        for x, z, h, rz, rx in ((-4.6, -.8, 4, 8, 6), (4.7, -2.0, 5, -14, -4), (4.7, 1.4, 5, -20, 14)): hang(a, H, (x, 30, z), 1, h, 3, lock("h", 1, h, 3), rx, 0, rz, 5)
        hang(a, H, (0, 29.6, 3.9), 8, 6, 2, lock("h", 8, 6, 2, 2), 16, 0, 0, 7)
    def halo():                                                    # a solid ring of eight bars, large enough to leave air round the helm; eight solid sunrays sit in it, a wide base and one point each
        c = np.array((0, 37.5, 7.0))
        for k in range(8): a.box(B, [-3.5, 44.6, 6.5], [7, 2, 1], {f: ["yyyyyyy", "ggggggg"] if f in ("front", "back") else ["ggggggg"] for f in ("front", "back", "top", "bottom")} | {"left": ["g"] * 2, "right": ["g"] * 2}, .1, [0, 0, 45 * k], list(c), seed=2, mirror=False)
        for k in range(8):                                         # a turned square: its inner half is buried in the ring, so no ray can float
            n = 4 if k % 2 == 0 else 3; t = math.radians(45 * k); q = [round(float(v), 2) for v in c + np.array((-math.sin(t), math.cos(t), 0)) * (9.7 if n == 4 else 9.1)]; z = [round(q[0] - n / 2, 2), round(q[1] - n / 2, 2), 6.5]
            F = ["yyGG", "gyyG", "ggyy", "gggy"][:n] if n == 4 else ["yGG", "gyG", "ggy"]; a.box(B, z, [n, n, 1], {"front": F, "back": [r[::-1] for r in F], "top": ["y" * n], "left": ["y"] * n, "right": ["g"] * n, "bottom": ["g" * n]}, -.05, [0, 0, -45 * k - 45], q, seed=3, mirror=False)
    def wing(s):                                                   # shoulder, elbow, wrist in gold; five long feathers that lap like shingles, three short ones over their roots; all of it swept 30 degrees back
        def go():
            sw = math.radians(30); O, U, N = np.array((-math.cos(sw), 0, math.sin(sw))), np.array((0, 1., 0)), np.array((math.sin(sw), 0, math.cos(sw)))
            P = lambda x, y, n=0.: np.array((-3.2, 22.4, 4.4)) + O * x + U * y + N * n; el, wr = (6.2, 4.4), (11.6, 6.6)
            def bone_(p, q, w, seed, art): v = (q[0] - p[0], q[1] - p[1]); aim(a, B, P(*p), O * v[0] + U * v[1], N, w, 8, 2, art, s, seed)
            G2 = lambda rows, w: {"front": [r * w if len(r) == 1 else r for r in rows], "back": [r * w if len(r) == 1 else r[::-1] for r in rows], "left": [r[-1] * 2 for r in rows], "right": ["yy"] * 8, "top": ["g" * w] * 2, "bottom": ["g" * w] * 2}
            bone_((0, 0), el, 3, 4, G2(["g", "g", "ygg", "ygg", "ygg", "o", "g", "g"], 3)); bone_((5.7, 4.1), wr, 2, 5, G2(["g", "o", "yg", "yg", "yg", "yg", "o", "g"], 2))
            tw = math.radians(20)
            def plume(x, y, n, ang, w, h, seed, tip="o", quill="g"): t = math.radians(ang); d = O * math.sin(t) - U * math.cos(t); aim(a, B, P(x, y, n), d, N * math.cos(tw) + np.cross(d, N) * math.sin(tw), w, h, 1, feather(w, h, tip, quill), s, seed, 1)
            for i, (x, y, ang, h) in enumerate(((5.4, 4.4, 22, 9), (7.2, 5.1, 37, 11), (8.9, 5.8, 52, 13), (10.4, 6.4, 68, 13), (11.3, 7.1, 85, 12))): plume(x, y, -.15 * i, ang, 4, h, 11 + i)
            for i, (x, y, ang, h) in enumerate(((6.0, 5.0, 31, 6), (8.4, 6.0, 50, 7), (10.6, 7.0, 72, 6))): plume(x, y, 1.35, ang, 3, h, 21 + i, "w", "c")
        return go
    def cape():                                                    # sunrise cape: three panels of two pieces each. The side panels lie under the middle one and bend once, so no wedge opens above the knee
        up = ["mmmmmmmm"] + ["oooooooo"] * 10
        low = ["qqqqqqqq", "qqqmmqqq", "qmqqqqmq", "qqqmmqqq", "qqmmmmqq", "mqmmmmqm", "qqqqqqqq", "gggggggg", "cccccccc", "cc.cc.cc"]
        cl = lambda F: {"back": F, "front": ["l" * len(F[0])] * (len(F) - 1) + [F[-1].replace("c", "l").replace("o", "l")], "left": [r[-1] for r in F], "right": [r[0] for r in F], "top": ["g" * len(F[0])], "bottom": ["g" * len(F[0])]}
        p = hang(a, B, (0, 23.8, 4.3), 8, 11, 1, cl(up), 8, 0, 0, 5); hang(a, B, p, 8, 10, 1, cl(low), 15, 0, 0, 6)
        for s in (1, -1): q = hang(a, B, (-4.6 * s, 23.4, 3.75), 6, 11, 1, cl(["gggggg"] + ["oooooo"] * 10), 8, 0, 5 * s, 8); hang(a, B, q + (0, .3, 0), 6, 10, 1, cl(["oooooo"] * 7 + ["gggggg", "cccccc", "cc.cc."]), 17, 0, 11 * s, 9)
    def sash():                                                    # only on his left hip: short, orange with a cream half sun, so it stands apart from the lining behind it
        F = ["ggggg", "ooooo", "ooooo", "qqqqq", "qqcqq", "qcccq", "qcccq", "qqqqq", "ggggg", "g.g.g"]
        hang(a, B, (4.6, 12.6, .2), 5, 10, 1, {"front": F, "back": F, "left": [r[-1] for r in F], "right": [r[0] for r in F]}, 6, 24, -20, 9, 1)
    for name, make in (("hair", hair), ("halo", halo), ("wing_r", wing(1)), ("wing_l", wing(-1)), ("cape", cape), ("sash", sash)): group(name, make)
    a.save(out("dawnbreaker_parts"), kit=True); print("moving groups (cube numbers):", groups); return a

def plate():
    a = Armour({**MATS, **EXTRA}, 128); H, B, R, L, S = "armorHead", "armorBody", "armorRightArm", "armorRightLeg", "armorRightBoot"
    P = lambda w, d, rows, **k: {"front": [r * w for r in rows], "back": [r * w for r in rows], "left": [r * d for r in rows], "right": [r * d for r in rows]} | k
    # helm: open-faced white cap on a gold brow band with the brow gem
    a.box(H, [-4.5, 30, -4.5], [9, 4, 9], P(9, 9, "Wwwg", front=["wwwwwwwww", "wwwwwwwww", "ggggggggg", "gggoGoggg"], top=["wwwwgwwww"] * 9), .25, seed=2)
    for k in range(-2, 3):                                         # the five-ray sun crown he wears today, whole above the visor
        h = 5 - abs(k); a.box(H, [1.9 * k - .5, 34.0, -3.4], [1, h, 1], {f: ["G"] + ["y"] + ["g"] * (h - 2) for f in SIDES} | {"top": ["G"]}, .15, [0, 0, 11 * k], [1.9 * k, 34.0, -2.9], seed=3, mirror=False)
    # the visor, pushed up: three low on the cap, resting on the band, with a cheek end back to a sun hinge on each temple
    v = ["WWWWWWWWW", "wkkkwkkkw", "ggggggggg"]; a.box(H, [-4.5, 31.25, -5.7], [9, 3, 1], {"front": v, "back": v, "left": ["W", "w", "g"], "right": ["W", "w", "g"], "top": ["WWWWWWWWW"], "bottom": ["ggggggggg"]}, .25, seed=4)
    for s in (1, -1):
        a.box(H, [-5.35 if s > 0 else 4.35, 31.4, -5.0], [1, 2, 5], P(1, 5, "Wg", top=["W"] * 5, bottom=["g"] * 5), .12, seed=5, mirror=False)
        a.box(H, [-6.0 if s > 0 else 5.0, 30.9, -1.5], [1, 3, 3], {f: ["ygy", "gGg", "ygy"] if f in ("left", "right") else ["g"] * 3 for f in SIDES} | {"top": ["y"] * 3, "bottom": ["g"] * 3}, 0, [45, 0, 0], [0, 32.4, 0], seed=5, mirror=False)
    # cuirass: a calm white field with one orange diamond, and the lit sun that stands off it; gorget, leather belt with its squares
    c = ["WWWWWWWWW", "wwwwowwww", "wwwooowww", "wwoooooww", "wooooooow", "wwoooooww", "wwwooowww", "ggggggggg"]
    a.box(B, [-4.5, 15.2, -2.8], [9, 8, 6], P(9, 6, "Wwwwwwwg", front=c, top=["wggggggww"] * 6), .12, seed=6)
    a.box(B, [-3.5, 23.0, -3.0], [7, 1, 6], P(7, 6, "g", top=["yyyyyyy"] * 6), .25, seed=7)
    a.box(B, [-1.5, 17.2, -4.0], [3, 3, 1], {"front": ["gGg", "GGG", "gGg"], "back": ["ggg"] * 3, "left": ["g"] * 3, "right": ["g"] * 3, "top": ["yyy"], "bottom": ["ggg"]}, .1, seed=8, mirror=False)
    a.box(B, [-4.5, 11.8, -2.8], [9, 2, 6], {"front": ["gkkgggkkg", "gkkgggkkg"], "back": ["gkkgggkkg"] * 2, "left": ["gkkkkg"] * 2, "right": ["gkkkkg"] * 2, "top": ["ggggggggg"] * 6, "bottom": ["kkkkkkkkk"] * 6}, .2, seed=10)
    # tabard: a plain white field over one rising sun on orange, gold hem
    t = ["wwwww", "wwwww", "wwwww", "wwgww", "wgggw", "ooooo", "ooooo", "ooooo", "ggggg", ".ggg."]
    a.box(B, [-2.5, 2.4, -3.6], [5, 10, 1], {"front": t, "back": ["lllll"] * 9 + [".lll."], "left": [r[-1] for r in t], "right": [r[0] for r in t], "top": ["ggggg"]}, 0, [-7, 0, 0], [0, 12.4, -3.1], seed=11, lift=1)
    # arms, all gold: two pauldron lames over the gold cap of the vambrace; the strap square with its brown frame and orange inlay on top; an orange stone on the forearm, the glove's white specks on the lower edge
    a.box(R, [-9.4, 21.6, -3.5], [6, 3, 7], P(6, 7, "ygg", top=["gggggg", "gkkkkg", "gkookg", "gkggkg", "gkookg", "gkkkkg", "gggggg"]), .15, [0, 0, 14], [-5, 23, 0], seed=12)
    a.box(R, [-9.0, 19.4, -3.0], [5, 2, 6], P(5, 6, "go", top=["ggggg"] * 6), .15, [0, 0, 8], [-5, 23, 0], seed=13)
    a.box(R, [-8.5, 12.6, -2.5], [5, 5, 5], P(5, 5, "ygggy", front=["yyyyy", "ggggg", "ggogg", "ggogg", "yWyWy"], back=["yyyyy", "ggggg", "ggggg", "ggggg", "yyWyy"], right=["yyyyy", "ggggg", "gkkkg", "ggggg", "yWyyW"], top=["ggggg"] * 5, bottom=["ggggg"] * 5), .1, seed=14)
    # legs: hip lame, knee cop with a point, greave and sabaton in gold, leather squares on the shin sides and the backs of the boots, white specks at the toes
    a.box(L, [-5.4, 7.4, -2.8], [2, 6, 6], P(2, 6, "yggygg", top=["yy"] * 6), .05, [0, 0, 13], [-4, 13.2, 0], seed=16)
    a.box(L, [-3.6, 4.9, -3.3], [3, 3, 2], {"front": ["yyy", "ggg", ".g."], "left": ["yg", "gg", ".."], "right": ["yg", "gg", ".."], "top": ["yyy"] * 2}, .1, seed=17)
    q = ["yyyyy", "gkkkg", "gkkkg", "gkkkg", "ggggg"]; a.box(S, [-4.5, 0, -2.5], [5, 5, 5], P(5, 5, "ygggg", back=q, right=q, top=["ggggg"] * 5, bottom=["ggggg"] * 5), .08, seed=18)
    a.box(S, [-3.5, 0, -4.6], [3, 2, 2], {"front": ["WgW", "ggg"], "left": ["Wg", "gg"], "right": ["Wg", "gg"], "top": ["yyy"] * 2, "bottom": ["ggg"] * 2}, .05, seed=19)
    a.save(out("dawnbreaker_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), plate(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d)); assert n(p) + n(d) <= 80
    print("lit pixels: parts %.1f%%, plate %.1f%%" % (100 * glow("dawnbreaker_parts"), 100 * glow("dawnbreaker_armour")))
