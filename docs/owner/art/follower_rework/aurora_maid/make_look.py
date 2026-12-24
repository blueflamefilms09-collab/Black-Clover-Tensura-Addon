"""Aurora Maid rework, PREVIEW ONLY: skin, hair + ribbon (parts) and dress (armour). Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B make_look.py   -> aurora_maid.png, aurora_maid_parts.*, aurora_maid_armour.* next to this file (parts/armour each with _glow.png)"""
import os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, n)
MATS = {"s": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "h": ramp("#8ba6ec", 1.0), "p": ramp("#ee9ad8", .95), "t": ramp("#1f7f78", 1.15), "w": ramp("#eeecf6", .75), "g": ramp("#dcae55"), "k": ramp("#1c3b46", 1.15)}
EXTRA = {"a": ramp("#58d8c4", 1.0), "m": ramp("#a88cf0", 1.0), "G": ramp("#8df0de", .4)}               # aurora aqua, aurora violet, G = what gives light

def skin():
    s = Skin({**MATS, "a": EXTRA["a"]}, slim=True); paint_head(s, "charlotte", "#7a3f9e", "#e58fd0", "#4a4a86", "#b4b4d2")
    f = ["wwwttwww", "wwttttww", "twwttwwt", "twwggwwt", "twwttwwt", "twwggwwt", "twwttwwt", "kkwggwkk", "kkgkkgkk", "gggggggg", "tttttttt", "tttttttt"]
    b = ["wwwwwwww", "tttttttt", "tttggttt", "tttttttt", "tttggttt", "tttttttt", "tttggttt", "kkkkkkkk", "kkkggkkk", "gggggggg", "tttttttt", "tttttttt"]
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3); s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["tttttttt"] * 4)
    of = ["wwwwwwww", "w.w..w.w", ".w....w.", ".ww..ww.", ".w....w.", ".ww..ww.", ".w....w."] + ["........"] * 5
    s.strip("body", [f"{'wwww' if i == 0 else '....'}|{x}|{'wwww' if i == 0 else '....'}|{'wwwwwwww' if i == 0 else 'w.w.w.w.' if i == 1 else '........'}" for i, x in enumerate(of)], over=True, seed=4, lift=1)
    row = lambda c, w: "|".join((c * 4, c * w, c * 4, c * w))
    s.strip("arm_r", [row(c, 3) for c in "ttttttttawww"], seed=5, folds=.2); s.cap("arm_r", "top", ["ttt"] * 4); s.cap("arm_r", "bottom", ["www"] * 4)
    s.strip("arm_r", [row(c, 3) for c in ".....g......"], over=True, seed=7)
    s.strip("leg_r", [row(c, 4) for c in "wwwwwwwwwkkk"], seed=6, folds=.15); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 8 + ["tttt|tggt|tttt|tttt", "....|t..t|....|...."] + ["....|gggg|....|....", "....|....|....|...."], over=True, seed=2)
    s.save(out("aurora_maid.png"))
    im = Image.open(out("aurora_maid.png")).convert("RGBA"); [im.putpixel((x, 14), (0xF7, 0xB0, 0x99, 255)) for x in (9, 14)]; im.save(out("aurora_maid.png"))      # the blush she has today

def rows(top, bottom, w, h, cut=0, mid=None):
    """a lock of hair w x h: colour `top` running into `bottom` in uneven strands (rows mid..), the last `cut` rows fray to points."""
    mid = h // 2 if mid is None else mid; r = []
    for y in range(h): r.append("".join("." if y >= h - cut and (x * 2 + 1) % (w + 1) < y - (h - cut) + 1 and w > 1 else bottom if y >= mid + (x * 2) % 3 else top for x in range(w)))
    return r
def lock(top, bottom, w, h, d, cut=0, mid=None):
    F = rows(top, bottom, w, h, cut, mid); S = rows(top, bottom, d, h, cut, mid) if d > 1 or not cut else rows(top, bottom, d, h - cut, 0, mid) + ["."] * cut; return {"front": F, "back": [q[::-1] for q in F], "left": S, "right": S, "top": [top * w] * d, "bottom": [("." if cut else bottom) * w] * d}
def chain(a, bone, at, segs, seed=1):
    """boxes hanging from one another: (w, h, d, art, rx, rz[, ry]); rx > 0 leans the end backwards, rz > 0 to her right."""
    p = np.array(at, float)
    for i, (w, h, d, art, rx, rz, *ry) in enumerate(segs):
        r = [rx, ry[0] if ry else 0, rz]; q = [round(float(v), 2) for v in p]
        a.box(bone, [round(q[0] - w / 2, 2), round(q[1] - h, 2), round(q[2] - d / 2, 2)], [w, h, d], art, 0, r, q, seed=seed + i, mirror=False); p = p + rot(r) @ np.array([0, -(h - .5), 0])

def glow(stem):
    """the mask: only the pixels painted with G"""
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*c, 255) for c in EXTRA["G"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png")); return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"
    # hair: a centre fall, and streams that fan out far more on her right (the wind of the card)
    chain(a, H, (0, 27, 4.4), [(8, 7, 1, lock("h", "h", 8, 7, 1), 12, 0), (7, 6, 1, lock("h", "p", 7, 6, 1, 0, 2), 20, 3), (5, 6, 1, lock("p", "p", 5, 6, 1, 2), 34, 8)], 3)
    chain(a, H, (-3.6, 27, 3.2), [(3, 7, 2, lock("h", "h", 3, 7, 2), 14, 26), (3, 7, 2, lock("h", "p", 3, 7, 2, 0, 3), 24, 44), (2, 6, 1, lock("p", "p", 2, 6, 1, 2), 20, 72)], 7)
    chain(a, H, (3.6, 27, 3.2), [(3, 7, 2, lock("h", "h", 3, 7, 2), 14, -18), (3, 6, 2, lock("h", "p", 3, 6, 2, 0, 3), 22, -34), (2, 5, 1, lock("p", "p", 2, 5, 1, 2), 26, -14)], 11)
    chain(a, H, (-3.4, 22, 4.8), [(2, 7, 1, lock("h", "p", 2, 7, 1, 0, 4), 22, 20), (2, 6, 1, lock("p", "p", 2, 6, 1, 2), 14, 40)], 15)
    for x, rz in ((-4.7, 5), (4.7, -5)): chain(a, H, (x, 28.6, -3.6), [(1, 9, 2, lock("h", "p", 1, 9, 2, 1, 5), -4, rz)], 19)
    for x, rz, w, h in ((-2.4, 10, 4, 3), (2.2, -8, 4, 2)): chain(a, H, (x, 32.4, -4.6), [(w, h, 1, lock("h", "h", w, h, 1, 1), -4, rz)], 23)
    # the aurora: one floating ribbon that arches behind her shoulders, aqua to violet to pink, a lit thread along the middle
    band = lambda c, e, h: {f: [(c + "G" + e) if y % 4 < 2 else c + c + e for y in range(h)] for f in ("front", "back")} | {"left": [e] * h, "right": [c] * h}
    chain(a, B, (.5, 24.5, 3.4), [(3, 11, 1, band("a", "a", 11), 14, 74), (3, 8, 1, band("a", "a", 8), 4, 22), (3, 7, 1, band("a", "m", 7), -20, 56)], 27)
    chain(a, B, (-.5, 24.5, 3.4), [(3, 11, 1, band("m", "m", 11), 14, -74), (3, 8, 1, band("m", "a", 8), 4, -26), (3, 7, 1, band("a", "a", 7), -20, -60)], 31)
    a.save(out("aurora_maid_parts"), kit=True); return a

def dress():
    a = Armour({**MATS, **EXTRA}, 128); H, B, R = "armorHead", "armorBody", "armorRightArm"
    # maid's cap: a pleated white crest over a teal band
    a.box(H, [-5, 32.3, -3], [10, 3, 1], {f: ["w.w.ww.w.w", "wwwwwwwwww", "wgwgwwgwgw"] for f in ("front", "back")} | {"left": ["w", "w", "w"], "right": ["w", "w", "w"], "top": ["w.w.ww.w.w"]}, 0, [-10, 0, 0], [0, 32, -2.5], seed=2, lift=1)
    a.box(H, [-5, 28.6, -3], [10, 4, 2], {"left": ["ww", "ww", "wt", "t."], "right": ["ww", "ww", "wt", "t."], "top": ["wwwwwwwwww", "tttttttttt"], "front": ["wwwwwwwwww", "w........w", "w........w", "t........t"], "back": ["wwwwwwwwww"] + ["w........w"] * 2 + ["t........t"]}, .15, seed=4)
    # the lily on her right side only, with two teal tails
    for k, r in enumerate((0, 90)): a.box(H, [-6.3, 27.7, -4.4], [1, 5, 2], "w", 0, [r + 45, 34, 0], [-5.8, 30.2, -3.4], seed=5 + k, lift=2 - k, mirror=False)
    a.box(H, [-7.2, 29.7, -3.9], [1, 1, 1], "g", .1, [0, 34, 0], [-5.8, 30.2, -3.4], lift=1, mirror=False)
    for x, z, rz, rx in ((-5.4, -.6, 30, 16), (-5.2, .6, 12, 30)): chain(a, H, (x, 29.6, z), [(2, 8, 1, {f: ["tt"] * 6 + ["gg", "t." if rx > 9 else ".t"] for f in ("front", "back")} | {f: ["t"] * 8 for f in ("left", "right")}, rx, rz)], 9)
    a.box(H, [5.1, 29.4, -4.6], [1, 2, 5], {f: ["gg.gg", "ggggg"] for f in ("left", "right")} | {"top": ["g"] * 2 + ["."] + ["g"] * 2, "bottom": ["g"] * 2 + ["."] + ["g"] * 2, "front": ["g", "g"], "back": ["g", "g"]}, .1, [24, 0, 0], [5.6, 30.4, -2.1], seed=6, lift=1, mirror=False)
    # chest bow and the lit gem
    for sx in (1, -1): a.box(B, [-3.3 if sx > 0 else .3, 20.8, -3.2], [3, 2, 1], "t", .1, [0, 0, -14 * sx], [0, 21.8, -2.7], seed=8, mirror=False, lift=1)
    a.box(B, [-.5, 21.2, -3.8], [1, 1, 1], "G", .2)
    # bell skirt in stacked tiers, petticoat lace below
    def tier(w, h, d, top, art, seed, front=None): a.box(B, [-w / 2, top - h, -d / 2], [w, h, d], {"front": front or [c * w if len(c) == 1 else (c * w)[:w] for c in art], "back": [c * w if len(c) == 1 else (c * w)[:w] for c in art], "left": [(c * d)[:d] for c in art], "right": [(c * d)[:d] for c in art], "top": ["t" * w] * d}, .05, seed=seed)
    tier(10, 3, 6, 13.2, ["t", "t", "wg"], 3); tier(12, 3, 8, 10.3, ["t", "t", "wg"], 5); tier(14, 3, 11, 7.4, ["t", "t", "g"], 7); tier(13, 2, 10, 4.5, ["w", "w.w"], 9)
    ap = ["wwwwwwww", "wwwggwww", "wwwggwww", "wgwggwgw", "wggggggw", "wwwggwww", "wwwwwwww", "gggggggg", "wwwwwwww", "w.ww.ww."]     # a gold lily over a gold hem line
    a.box(B, [-4, 3.2, -4.3], [8, 10, 1], {"front": ap, "back": ["w" * 8] * 10, "left": ["w"] * 10, "right": ["w"] * 10, "top": ["w" * 8]}, 0, [-17, 0, 0], [0, 13.2, -3.8], seed=6, lift=1)
    # big white waist bow behind, two long teal tails
    for sx in (1, -1):
        a.box(B, [-5.6 if sx > 0 else .6, 11.4, 2.6], [5, 4, 2], {"back": [("wwwwg" if sx < 0 else "gwwww")] * 3 + ["ttttt"], "front": ["wwwww"] * 4, "left": ["ww"] * 4, "right": ["ww"] * 4, "top": ["wwwww"] * 2, "bottom": ["ttttt"] * 2}, 0, [0, 0, -16 * sx], [0, 13, 3.6], seed=10, mirror=False)
        chain(a, B, (1.6 * -sx, 12.6, 4), [(3, 9, 1, {f: ["ttt"] * 6 + ["ggg", "ttt", "t.t"] for f in ("front", "back")} | {f: ["t"] * 9 for f in ("left", "right")}, 20, 10 * sx)], 12)
    # puff sleeves and lace cuffs
    a.box(R, [-8, 20, -2.5], [5, 4, 5], {f: ["wwwww", "aaaaa", "ttttt", "ggggg"] for f in ("front", "back", "left", "right")} | {"top": ["wwwww"] * 5, "bottom": ["kkkkk"] * 5}, .25, [0, 0, 7], [-5, 24, 0], seed=2, lift=1)
    a.box(R, [-8, 13, -2.5], [5, 2, 5], {f: ["ggggg", "wwwww"] for f in ("front", "back", "left", "right")} | {"top": ["ggggg"] * 5}, .15, seed=4, lift=1)
    a.save(out("aurora_maid_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), dress(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d)); assert n(p) + n(d) <= 45
    print("lit pixels: parts %.1f%%, dress %.1f%%" % (100 * glow("aurora_maid_parts"), 100 * glow("aurora_maid_armour")))
