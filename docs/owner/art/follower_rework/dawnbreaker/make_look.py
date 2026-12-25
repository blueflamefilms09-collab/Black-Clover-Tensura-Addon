"""Dawnbreaker Knight rework, PREVIEW ONLY: skin, moving parts (hair, halo, wings, cape) and white plate. Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B make_look.py   -> dawnbreaker.png, dawnbreaker_parts.*, dawnbreaker_armour.* next to this file (both pieces with a _glow.png)"""
import math, os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, n)
MATS = {"s": ["#5a3328", "#7a4836", "#955d45", "#ad7356", "#c48c6c"], "h": ["#1b1216", "#2a1d20", "#3a292a", "#4e3936", "#664d45"],
        "w": ["#b0938f", "#d6c2b8", "#efe5da", "#faf5ec", "#fffdf8"], "g": ramp("#dda23a", 1.1), "o": ramp("#e4602a", 1.05), "k": ramp("#4b2f2c", 1.1)}
EXTRA = {"c": ["#cf9f78", "#e8c79c", "#f7e2ba", "#fdf0d2", "#fff8e6"], "G": ["#ffd873", "#ffe48f", "#ffeeb0", "#fff5cc", "#fffbe6"]}   # c = cream lining, G = what gives light
SIDES = ("front", "back", "left", "right")

def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#a85a12", "#ffb52e", "#1b1216", "#b8a9a4")
    f = ["wwkkkkww", "wwwkkwww", "wwwggwww", "wwgggggw", "wgwggwgw", "wwwggwww", "wwwwwwww", "gwwwwwwg", "kggggggk", "kkkggkkk", "wwwkkwww", "wwwkkwww"]
    b = ["wwwwwwww"] * 7 + ["gwwwwwwg", "kggggggk", "kkkkkkkk", "wwwwwwww", "wwwwwwww"]
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3, folds=.12); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    row = lambda c: "|".join([c * 4] * 4)
    s.strip("body", ["gggg|gg....gg|gggg|gggggggg"] + ["....|........|....|........"] * 7 + ["kkkk|kkkggkkk|kkkk|kkkkkkkk"] + ["....|........|....|........"] * 3, over=True, seed=4)
    s.strip("arm_r", [row(c) for c in "wwwwgkkwwwgk"], seed=5, folds=.12); s.cap("arm_r", "top", ["wwww"] * 4); s.cap("arm_r", "bottom", ["wwww"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 10 + ["wwww|wwww|gggg|wwww", "w.w.|w.w.|....|.w.w"], over=True, seed=6)
    s.strip("leg_r", [row(c) for c in "kwwwwgkwwwwg"], seed=7, folds=.12); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 4 + ["....|.gg.|....|....", "gggg|gwwg|gggg|gggg", "....|.gg.|....|...."] + ["....|....|....|...."] * 5, over=True, seed=8)
    s.save(out("dawnbreaker.png"))

def lock(m, w, h, d, cut=1):
    """a curl: strands of hair, the last `cut` rows fray"""
    F = ["".join("." if y >= h - cut and w > 1 and (x + y) % 2 else m for x in range(w)) for y in range(h)]; S = [m * d] * h
    return {"front": F, "back": F, "left": S, "right": S, "top": [m * w] * d, "bottom": [m * w] * d}
def feather(w, h, tip=2):
    """one feather plate: white vanes, a short gold quill at the root, a gold band and a sunrise tip cut to a point"""
    q = w // 2; F = []
    for y in range(h):
        r = ["o" if y >= h - tip else "g" if y == h - tip - 1 else "w"] * w
        if y < 3: r[q] = "g"
        if y >= h - tip: r = ["o" if x >= y - (h - tip) and (x < w - 1 or y < h - 1) else "." for x in range(w)]
        F.append("".join(r))
    E = ["w"] * (h - tip) + ["o"] + ["."] * (tip - 1); return {"front": F, "back": F, "left": E, "right": E, "top": ["g" * w]}
def hang(a, bone, at, w, h, d, art, rx, ry, rz, seed=1, lift=0):
    """a box that hangs from `at` and turns about it. Returns where the next one hangs. rx > 0 leans the end backwards, rz > 0 to his right."""
    r, q = [rx, ry, rz], [round(float(v), 2) for v in at]
    a.box(bone, [round(q[0] - w / 2, 2), round(q[1] - h, 2), round(q[2] - d / 2, 2)], [w, h, d], art, 0, r, q, seed=seed, mirror=False, lift=lift); return np.array(at, float) + rot(r) @ np.array([0, -(h - .5), 0])

def glow(stem):
    """the mask: only pixels painted with G"""
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*hexrgb(c), 255) for c in EXTRA["G"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png"))
    return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"; n = lambda: (len(a.cubes[H]), len(a.cubes[B])); groups = {}
    def group(name, make): i = n(); make(); j = n(); groups[name] = f"x_head {i[0]}..{j[0] - 1}" if j[0] > i[0] else f"x_body {i[1]}..{j[1] - 1}"
    def hair():                                                    # dark curls that spill out from under the helm, more on his left
        for x, w, h, rz, rx in ((-2.6, 3, 2, 14, -10), (.6, 2, 2, -12, -16), (3.0, 3, 3, -22, -8)): hang(a, H, (x, 30.6, -4.7), w, h, 1, lock("h", w, h, 1), rx, 0, rz, 3)
        for x, z, h, rz, rx in ((-4.7, -1.2, 4, 8, 6), (4.8, -2.2, 5, -14, -4), (4.8, 1.2, 5, -20, 14)): hang(a, H, (x, 30, z), 1, h, 3, lock("h", 1, h, 3), rx, 0, rz, 5)
        for x, rz, rx in ((-2.3, 12, 20), (2.3, -14, 26)): hang(a, H, (x, 29.4, 4.4), 4, 6, 2, lock("h", 4, 6, 2, 2), rx, 0, rz, 7)
    def halo():                                                    # a real ring: eight bars and eight rays. It hangs on the body, clear of the turning head and of the wings
        c = (0, 30.5, 7.7)
        for k in range(8):
            a.box(B, [-3, 37.4, 7.2], [6, 1, 1], {f: ["gGggGg"] for f in ("front", "back", "top", "bottom")} | {"left": ["g"], "right": ["g"]}, 0, [0, 0, 45 * k], c, seed=2, mirror=False)
        for k in range(8):
            h = 3 if k % 2 == 0 else 2; F = ["g"] * (h - 1) + ["G"]; a.box(B, [-.5, 38.8, 7.2], [1, h, 1], {f: F[::-1] for f in SIDES} | {"top": ["g"], "bottom": ["G"]}, 0, [0, 0, 45 * k], c, seed=3, mirror=False)
    def wing(s):                                                   # s = 1 his right (-x). A gold-shod arm, five long feathers, two short ones over the root
        def go():
            root = np.array([-2.4 * s, 20.0, 4.0]); up = 138; tip = hang(a, B, root, 2, 11, 2, {f: ["wg", "ww", "gg", "ww", "ww", "ww", "gg", "ww", "ww", "gg", "gg"] for f in SIDES} | {"bottom": ["gg"] * 2, "top": ["gg"] * 2}, -4, 0, up * s, 4)
            for i, (t, ang, h) in enumerate(((.10, 30, 8), (.34, 52, 10), (.58, 76, 13), (.80, 100, 15), (1.0, 124, 14))):
                p = root + (tip - root) * t + (0, 0, .7 + .2 * i); w = 4 if i in (1, 2, 3) else 3; hang(a, B, p, w, h, 1, feather(w, h, 2), 16 - 4 * i, 0, ang * s, 11 + i, 1)
            for i, (t, ang, h) in enumerate(((.42, 62, 6), (.80, 92, 7))):
                p = root + (tip - root) * t + (0, 0, -.35 - .3 * i); hang(a, B, p, 3, h, 1, feather(3, h, 2), 12, 0, ang * s, 21 + i, 1)
        return go
    def cape():                                                    # sunrise cape: a sun on the back, gold hem, side panels that flare
        sun = ["gggggggg"] + ["oooooooo"] * 10
        low = ["oooooooo", "googgoog", "ogoggogo", "ooggggoo", "ggggGggg", "gggggggg", "cccccccc", "gc.gc.cg"]; low = low[:4] + ["oggggggo"] + low[4:5] + ["oooooooo"] + low[5:]
        cl = lambda F: {"back": F, "front": ["c" * len(F[0])] * len(F), "left": [r[-1] for r in F], "right": [r[0] for r in F], "top": ["g" * len(F[0])], "bottom": ["g" * len(F[0])]}
        p = hang(a, B, (0, 23.8, 2.9), 8, 11, 1, cl(sun), 9, 0, 0, 5); hang(a, B, p, 8, 10, 1, cl(low), 20, 0, 0, 6)
        for s in (1, -1): hang(a, B, (-4.4 * s, 22.6, 2.9), 5, 20, 1, cl(["ooooo"] * 17 + ["ggggg", "ccccc", "c.c.c"]), 15, 0, 13 * s, 8)
    def sash():                                                    # only on his left hip: the cream cloth with half a sun, blown outwards as on the card
        F = ["ggggg", "ccccc", "ccccc", "ccccg", "ccgcg", "cccgg", "cgggg", "cccgg", "ccgcg", "ccccg", "ccccc", "ooooo", "o.o.o"]
        hang(a, B, (4.4, 12.6, .6), 5, 13, 1, {"front": F, "back": F, "left": [r[-1] for r in F], "right": [r[0] for r in F]}, 14, 18, -24, 9, 1)
    for name, make in (("hair", hair), ("halo", halo), ("wing_r", wing(1)), ("wing_l", wing(-1)), ("cape", cape), ("sash", sash)): group(name, make)
    a.save(out("dawnbreaker_parts"), kit=True); print("moving groups (cube numbers):", groups); return a

def plate():
    a = Armour({**MATS, **EXTRA}, 128); H, B, R, L, S = "armorHead", "armorBody", "armorRightArm", "armorRightLeg", "armorRightBoot"
    # helm: open-faced, brow band, crest, and the slatted visor pushed up
    a.box(H, [-4.5, 30, -4.5], [9, 4, 9], {"front": ["wwwwwwwww", "wwwwwwwww", "gggoGoggg", "g..g.g..g"], "back": ["wwwwwwwww"] * 3 + ["ggggggggg"], "left": ["wwwwwwwww"] * 3 + ["ggggggggg"], "right": ["wwwwwwwww"] * 3 + ["ggggggggg"], "top": ["wwwwgwwww"] * 9}, .25, seed=2)
    for k in range(-2, 3):                                         # the five-ray sun crown he wears today, now behind the pushed-up visor
        h = 5 - abs(k); a.box(H, [1.9 * k - .5, 34.0, -2.6], [1, h, 1], {f: ["G"] + ["g"] * (h - 1) for f in SIDES} | {"top": ["G"]}, .12, [0, 0, 11 * k], [1.9 * k, 34.0, -2.1], seed=3, mirror=False)
    v = ["wwwwwwwww", "wkwkwkwkw", "wkwkwkwkw", "ggggggggg"]; a.box(H, [-4.5, 32.2, -5.6], [9, 4, 2], {"front": v, "back": v, "left": ["ww", "ww", "ww", "gg"], "right": ["ww", "ww", "ww", "gg"], "top": ["wwwwwwwww"] * 2, "bottom": ["ggggggggg"] * 2}, .3, [26, 0, 0], [0, 32.2, -4.4], seed=4, lift=1)
    # sun rosette and three feathers, only on his right temple
    for k in (0, 45): a.box(H, [-6.0, 29.0, -2.4], [1, 3, 3], {f: ["ggg", "gGg", "ggg"] if f in ("left", "right") else ["g"] * 3 for f in SIDES} | {"top": ["g"] * 3, "bottom": ["g"] * 3}, .02 * (k > 0), [k, 0, 0], [-5.5, 30.5, -.9], seed=5, mirror=False)
    for i, (r, h) in enumerate(((198, 7), (222, 7), (246, 6))): hang(a, H, (-5.9 - .3 * i, 30.6, -.6), 1, h, 2, {"left": ["wg"] * (h - 2) + ["go", "o."], "right": ["gw"] * (h - 2) + ["og", ".o"], "front": ["w"] * (h - 2) + ["o"] * 2, "back": ["w"] * (h - 2) + ["o", "."]}, -r, 0, 8 + 6 * i, 6, 1)
    # cuirass over the skin plate, gorget, belt, and the sun that stands off the chest
    c = ["wwwwwwwww", "wwwgggwww", "wwgwwwgww", "wgwwgwwgw", "wwgwwwgww", "wwwgggwww", "wwwwwwwww", "ggggggggg"]
    a.box(B, [-4.5, 15.2, -2.8], [9, 8, 6], {"front": c, "back": ["wwwwwwwww"] * 7 + ["ggggggggg"], "left": ["wwwwww"] * 7 + ["gggggg"], "right": ["wwwwww"] * 7 + ["gggggg"], "top": ["wggggggww"] * 6}, .12, seed=6)
    a.box(B, [-3.5, 23.0, -3.0], [7, 1, 6], "g", .25, seed=7)
    a.box(B, [-1.5, 17.7, -4.1], [3, 3, 1], {"front": ["gGg", "GGG", "gGg"], "back": ["ggg"] * 3, "left": ["g"] * 3, "right": ["g"] * 3, "top": ["ggg"], "bottom": ["ggg"]}, .1, seed=8, mirror=False)
    a.box(B, [-2, 17.2, -3.8], [4, 4, 1], "o", 0, [0, 0, 45], [0, 19.2, -3.3], seed=9)
    a.box(B, [-4.5, 11.8, -2.8], [9, 2, 6], {"front": ["kkkgggkkk", "kkkgggkkk"], "back": ["kkkkkkkkk"] * 2, "left": ["kkkkkk"] * 2, "right": ["kkkkkk"] * 2, "top": ["kkkkkkkkk"] * 6, "bottom": ["kkkkkkkkk"] * 6}, .2, seed=10)
    # tabard: white cloth, gold hem, a rising sun
    t = ["wwwww", "wwwww", "wwgww", "gwgwg", "wgggw", "ggggg", "ooooo", "ooooo", "ggggg", ".ggg."]
    a.box(B, [-2.5, 2.4, -3.6], [5, 10, 1], {"front": t, "back": ["ccccc"] * 9 + [".ccc."], "left": [r[-1] for r in t], "right": [r[0] for r in t]}, 0, [-7, 0, 0], [0, 12.4, -3.1], seed=11, lift=1)
    # arms: three pauldron lames, a fluted vambrace with a gold cuff
    P = lambda w, d, rows: {"front": [r * w for r in rows], "back": [r * w for r in rows], "left": [r * d for r in rows], "right": [r * d for r in rows]}
    a.box(R, [-9.4, 21.6, -3.5], [6, 3, 7], P(6, 7, "wwg") | {"top": ["wwwwww", "wggggw", "wgwwgw", "wgwwgw", "wgwwgw", "wggggw", "wwwwww"]}, .15, [0, 0, 14], [-5, 23, 0], seed=12, lift=1)
    a.box(R, [-9.0, 19.6, -3.0], [5, 2, 6], P(5, 6, "go") | {"top": ["wwwww"] * 6}, .15, [0, 0, 8], [-5, 23, 0], seed=13)
    a.box(R, [-8.5, 12.6, -2.5], [5, 5, 5], P(5, 5, "gwwwg") | {"top": ["ggggg"] * 5, "bottom": ["ggggg"] * 5}, .1, seed=14)
    a.box(R, [-9.4, 15.4, -1.5], [1, 3, 3], {f: ["w" * (3 if f in ("left", "right") else 1)] * 2 + ["g" * (3 if f in ("left", "right") else 1)] for f in SIDES} | {"top": ["g"] * 3, "bottom": ["g"] * 3}, .1, [0, 0, 16], [-8.6, 15.4, 0], seed=15, lift=1)
    # legs: hip lame, knee cop with a point, sabaton
    a.box(L, [-5.4, 7.4, -2.8], [2, 6, 6], P(2, 6, "wwgwwg") | {"top": ["gg"] * 6}, .05, [0, 0, 13], [-4, 13.2, 0], seed=16, lift=1)
    a.box(L, [-3.6, 4.9, -3.3], [3, 3, 2], {"front": ["wgw", "gwg", ".g."], "left": ["gg", "ww", ".."], "right": ["gg", "ww", ".."], "top": ["ggg"] * 2}, .1, seed=17, lift=1)
    a.box(S, [-4.5, 0, -2.5], [5, 5, 5], P(5, 5, "gwwwg") | {"top": ["ggggg"] * 5, "bottom": ["ggggg"] * 5}, .08, seed=18)
    a.box(S, [-3.5, 0, -4.6], [3, 2, 2], {"front": ["www", "ggg"], "left": ["ww", "gg"], "right": ["ww", "gg"], "top": ["www"] * 2, "bottom": ["ggg"] * 2}, .05, seed=19, lift=1)
    a.save(out("dawnbreaker_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), plate(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d)); assert n(p) + n(d) <= 80
    print("lit pixels: parts %.1f%%, plate %.1f%%" % (100 * glow("dawnbreaker_parts"), 100 * glow("dawnbreaker_armour")))
