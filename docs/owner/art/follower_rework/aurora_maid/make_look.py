"""Aurora Maid rework, PREVIEW ONLY: skin, hair + ribbon (parts) and dress (armour). Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B make_look.py   -> aurora_maid.png, aurora_maid_parts.*, aurora_maid_armour.* next to this file (parts/armour each with _glow.png)
Space of the kit: 1 unit = 1 pixel, x- = her right, y up from the feet, z- = front."""
import math, os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, n)
MATS = {"s": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "h": ramp("#8ba6ec", 1.0), "p": ramp("#ee9ad8", .95), "t": ramp("#1f7f78", 1.15), "w": ramp("#eeecf6", .75), "g": ramp("#dcae55"), "k": ramp("#1c3b46", 1.15)}
EXTRA = {"a": ramp("#58d8c4", 1.0), "m": ramp("#a88cf0", 1.0), "q": ramp("#2ba69b", 1.0), "G": ramp("#8df0de", .4)}               # aurora aqua, aurora violet, G = what gives light
SIDES = ("front", "back", "left", "right")

def skin():
    s = Skin({**MATS, "a": EXTRA["a"]}, slim=True); paint_head(s, "charlotte", "#7a3f9e", "#c56fe0", "#33285e", "#b4b4d2")
    s.eyes("#6a2f96", "#c574e6", "#33285e", shadow="#c9c8de")
    for x in (2, 3, 4, 5): s.px("head", "front", x, 2, ("h", 1 if x % 2 else 2))                          # the skin pixel that showed through the fringe like a hole
    for y in range(3, 8):
        for x in range(1, 7): s.px("head", "front", x, y, None, True)                                    # nothing of the hat layer in front of the face
    f = ["wwwttwww", "wgwttwgw", "tgwttwgt", "tgwggwgt", "tgwttwgt", "tgwggwgt", "tgwttwgt", "tgwggwgt", "kkkggkkk", "gggggggg", "tttttttt", "tttttttt"]
    b = ["wwwwwwww", "gwwwwwwg", "tgwwwwgt", "tgwwwwgt", "tgwggwgt", "tgwwwwgt", "tgwggwgt", "tgwwwwgt", "kkkggkkk", "gggggggg", "tttttttt", "tttttttt"]
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3); s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["tttttttt"] * 4)
    of = ["wwwwwwww", "w.w..w.w", "..w..w..", "........", "..w..w..", "........", "..w..w.."] + ["........"] * 5
    s.strip("body", [f"{'wwww' if i == 0 else '....'}|{x}|{'wwww' if i == 0 else '....'}|{'wwwwwwww' if i == 0 else 'w.w.w.w.' if i == 1 else '........'}" for i, x in enumerate(of)], over=True, seed=4, lift=1)
    row = lambda c, w: "|".join((c * 4, c * w, c * 4, c * w))
    s.strip("arm_r", [row(c, 3) for c in "ttttttttawww"], seed=5, folds=.2); s.cap("arm_r", "top", ["ttt"] * 4); s.cap("arm_r", "bottom", ["www"] * 4)
    s.strip("arm_r", [row(".", 3)] * 5 + [row("g", 3), row(".", 3), row("g", 3), row("w", 3), row(".", 3)] + [row(".", 3)] * 2, over=True, seed=7, lift=1)      # gold ring, gold cuff, lace edge
    s.strip("leg_r", [row(c, 4) for c in "wwwwwwwwtttg"], seed=6, folds=.15); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", [row(".", 4)] * 8 + [row("g", 4), "gttg|gttg|gttg|gttg", "gttg|gttg|gttg|gttg", row("g", 4)], over=True, seed=2)                                    # today's gold boots with teal panels, slim
    for p in ("arm_r", "arm_l"):
        for f, w in (("front", 3), ("back", 3), ("right", 4), ("left", 4)): [s.px(p, f, x, y, ("w", (3, 2, 1 if x % 2 else 3)[y - 9])) for x in range(w) for y in (9, 10, 11)]      # finger lines of the glove
    s.save(out("aurora_maid.png"))
    im = Image.open(out("aurora_maid.png")).convert("RGBA"); [im.putpixel((x, 14), (0xF7, 0xB0, 0x99, 255)) for x in (9, 14)]; im.save(out("aurora_maid.png"))      # the blush she has today

# ---------------------------------------------------------------- boxes along a line, or facing a way
unit = lambda v: np.array(v, float) / np.linalg.norm(v)
def euler(R):
    """the geo rotation of skin_render.rot that gives the matrix R (columns = where the box's own x, y, z point)."""
    return [round(math.degrees(v), 2) for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def put(a, bone, centre, up, face, size, art, seed=1, lift=0, hang=False, inflate=0):
    """a box whose top points along `up` and whose front looks along `face`; `centre` is its middle, or the middle of its top edge when hang."""
    z = -unit(face); y = np.array(up, float); y = unit(y - z * (y @ z)) if not hang else unit(y); x = unit(np.cross(y, z)); z = np.cross(x, y); R = np.stack([x, y, z], 1); r = euler(R); assert np.allclose(rot(r), R, atol=1e-3)
    w, h, d = size; c = np.array(centre, float); a.box(bone, [round(float(v), 3) for v in (c[0] - w / 2, c[1] - (h if hang else h / 2), c[2] - d / 2)], size, art, inflate, r, [round(float(v), 3) for v in c], seed=seed, lift=lift, mirror=False)
def path(a, bone, pts, faces, segs, art, seed=1):
    """boxes along pts, each reaching at least 1 pixel into its neighbours. segs = (width, depth); art(row along the whole length, column, width, rows left) -> letter."""
    P = [np.array(p, float) for p in pts]; hs = [math.ceil(np.linalg.norm(q - p) + 1.5) for p, q in zip(P, P[1:])]; total = sum(h - 1.5 for h in hs); y0 = 0
    for i, ((w, d), h) in enumerate(zip(segs, hs)):
        up = unit(P[i] - P[i + 1]); last = i == len(hs) - 1; rows = ["".join(art(y0 + y, x, w, total - y0 - y if last else 99) for x in range(w)) for y in range(h)]; side, far = [q[0] * d for q in rows], [q[-1] * d for q in rows]
        put(a, bone, P[i] + up * .75, up, faces[i], [w, h, d], {"front": rows, "back": [q[::-1].replace("G", "a") for q in rows], "right": side, "left": far, "top": [rows[0]] * d, "bottom": [rows[-1]] * d}, seed + i, hang=True); y0 += h - 1.5
def hair(turn):
    """blue that runs into pink in uneven strands from row `turn`; the end loses its corners."""
    return lambda y, x, w, left: "." if w > 1 and left < 1.2 and x in (0, w - 1) else "p" if y >= turn + (x * 5) % 4 else "h"

def glow(stem):
    """the mask: only the pixels painted with G"""
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*c, 255) for c in EXTRA["G"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png")); return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

# the ribbon hangs in a loose, uneven loop: angle round her (0 = her left, 90 = behind), height
LOOP = [(-40, 19), (-12, 17.2), (17, 13.4), (45, 9.2), (72, 6.6), (99, 5), (126, 4.2), (153, 4.4), (182, 7)]
RIBBON = [(14.6 * k * math.cos(math.radians(t)) - .4, y, (12.2 if t > 0 else 13) * k * math.sin(math.radians(t))) for t, y in LOOP for k in [{99: 1.03, 126: 1.08, 153: 1.07}.get(t, 1)]]      # wider where the lantern swings back
def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"; back = (0, .3, -1)
    # hair: a centre fall and two wide streams, the longer one on her right as on the card
    path(a, H, [(0, 29.5, 4.4), (.1, 20.6, 5.8), (.5, 12, 9.2)], [back] * 2, [(8, 1), (7, 2)], hair(12), 3)
    path(a, H, [(-2.4, 29.5, 3.9), (-6, 23.4, 6.2), (-11, 18.8, 7.8), (-17, 15.6, 8)], [(.3, .3, -1)] * 3, [(5, 1), (5, 2), (3, 1)], hair(9), 7)
    path(a, H, [(2.4, 29.5, 3.9), (5.6, 23.4, 6), (9, 19.4, 7.4), (12, 15.6, 8.2)], [(-.3, .3, -1)] * 3, [(4, 1), (4, 2), (3, 1)], hair(9), 11)
    for x, e in ((-5, -5.8), (5, 5.8)): path(a, H, [(x, 28.9, -2.9), (e, 20.4, -3.5)], [(x, 0, -.01)], [(2, 1)], hair(6), 19)
    for x, w, h, tilt, z, art in ((-2.1, 5, 4, .16, -4.75, ["hhhhh", "hhhhh", "hhhhh", "hh.h."]), (2.3, 5, 3, -.2, -4.6, ["hhhhh", "hhhhh", ".h.hh"])):      # two locks of the fringe; both end above the lashes
        put(a, H, (x, 32.8, z), (tilt, 1, .1), (tilt * .4, .1, -1), [w, h, 1], {"front": art, "back": [q[::-1] for q in art], "left": [q[-1] for q in art], "right": [q[0] for q in art], "top": ["h" * w], "bottom": [art[-1]]}, 23 + w * (x > 0), 1, hang=True)
    path(a, H, [(1.6, 32.5, 1.5), (-1, 31.2, 5), (-2.2, 25.2, 6.3)][1:], [(0, 0, -1)], [(3, 1)], hair(99), 27)
    # the aurora: one ribbon that floats loosely round her. One end in front under the tray, the other low behind the lantern; it turns over as it goes and carries one unbroken lit thread
    faces = []
    for i, (p, q) in enumerate(zip(RIBBON, RIBBON[1:])): m = (np.array(p) + q) / 2; r = unit((m[0], 0, m[2])); t = math.radians(58 - 104 * i / 7); faces.append(r * math.cos(t) + np.array((0, math.sin(t), 0)))
    path(a, B, RIBBON, faces, [(2, 1)] + [(3, 1)] * 6 + [(2, 1)], lambda y, x, w, left: "." if left < 2 and x else "G" if x == 1 else ("m" if x == 0 and 17 < y < 42 else "p" if x == 2 and 25 < y < 48 else "q"), 27)
    a.save(out("aurora_maid_parts"), kit=True); return a

def dress():
    a = Armour({**MATS, **EXTRA}, 128); H, B, R = "armorHead", "armorBody", "armorRightArm"
    # maid's headband: a low band that hugs the head down to the ears, and two overlapping pleats of its ruffle
    side = ["ww", "gw", "gw", "ww", "w."]
    a.box(H, [-5, 28, -2.6], [10, 5, 2], {"left": [q[::-1] for q in side], "right": side, "top": ["wwwwwwwwww", "wgwwgwwgww"], "front": ["wwwwwwwwww"] + ["w........w"] * 4, "back": ["wwwwwwwwww"] + ["w........w"] * 4, "bottom": ["w........w"] * 2}, .1, seed=4, lift=1)
    for x, tilt, seed in ((-2.3, .16, 2), (2.4, -.12, 3)): put(a, H, (x, 33.7, -3.1 + .3 * (x > 0)), (-tilt * .7, 1, -.45), (tilt, .4, -1), [6, 2, 1], {f: ["ww.www", "wwwwww"] for f in ("front", "back")} | {"left": ["w", "w"], "right": ["w", "w"], "top": ["ww.www"], "bottom": ["wwwwww"]}, seed, 1)
    # the lily on her right side only: five petals leaning out round a gold heart, seated in the hair; one pair of teal tails starts under it and hangs behind the shoulder
    c, n = np.array((-4.9, 30.6, -3.2)), unit((-1, .15, -.75)); u = unit(np.cross(n, (0, 1, 0))); v = np.cross(n, u)
    for k in range(5): t = math.tau * k / 5 + .3; o = u * math.cos(t) + v * math.sin(t); d = unit(o + n * .55); put(a, H, c + d * 1.35, d, unit(n - o * .55), [2, 2, 1], "w", 5 + k, 1 if k % 2 else 2)
    put(a, H, c + n * .8, (0, 1, 0), n, [1, 1, 1], "g", 1, 1, inflate=.15)
    two = ["tt.tt"] * 5 + ["gg.gg", "tt.tt", ".t.t."]; put(a, H, (-5.3, 29.2, .2), (.12, 1, -.62), (-1, .1, -.5), [5, 8, 1], {"front": two, "back": two, "left": ["t"] * 7 + ["."], "right": ["t"] * 7 + ["."]}, 9, hang=True)
    put(a, H, (5.5, 30.6, -2.9), (-.3, 1, 0), (1, .1, -.9), [5, 3, 1], {f: ["gg.gg", "ggggg", "gg.gg"] for f in ("front", "back")} | {f: ["g"] * 3 for f in ("left", "right")} | {f: ["gg.gg"] for f in ("top", "bottom")}, 6, 1)      # today's gold bow, on her left
    # chest bow with the lit gem in its knot
    knot = ["tt...tt", "tttGttt", "t.tgt.t"]; a.box(B, [-3.5, 20.6, -3.1], [7, 3, 1], {"front": knot, "back": knot, "left": ["t"] * 3, "right": ["t"] * 3, "top": ["tt...tt"], "bottom": ["t.ttt.t"]}, .1, [-6, 0, 0], [0, 23, -2.6], seed=8, mirror=False, lift=1)
    # bell skirt: three ruffled tiers, each turned a little; white lace ends every tier, a pink edge and gold embroidery on the last; white back panel
    def tier(w, h, d, top, art, seed, turn, white, front=None):
        fit = lambda q, n, s=0: (q * 30)[s:s + n]; F = [fit(q, w) for q in art]; back = [q[:(w - white) // 2] + "w" * white + q[(w + white) // 2:] for q in F[:-1]] + F[-1:]
        a.box(B, [-w / 2, top - h, -d / 2], [w, h, d], {"front": front or F, "back": back, "left": [fit(q, d, 2) for q in art], "right": [fit(q, d, 5) for q in art], "top": [fit("wwwtwwwwtwt", w, 3 * j) for j in range(d)]}, .05, [0, turn, 0], [0, top, 0], seed=seed)
    T = "wwtwwwtwtww"; tier(10, 3, 6, 14, ["t", "t", T], 3, 0, 4, ["ttttttwwtt", "ttttttwwtt", "wttttwwwtw"]); tier(12, 3, 8, 11, ["t", "ttgtttg", T], 5, 3, 4); tier(14, 4, 11, 8, ["t", "tgttgtggt", "w", "wp.ww.pww.w"], 7, -3, 6)
    for s in (1, -1):                                               # the flare: side panels that kick the hem out into a bell
        art = ["tttttttt", "tttttttt", "tgttgtgt", "wwwwwwww", "w.wwpw.w"]; put(a, B, (6.1 * s, 8.6, -.2), (-.36 * s, 1, 0), (s, .36, .12 * s), [8, 5, 1], {"front": art, "back": art, "left": ["t", "t", "g", "w", "w"], "right": ["t", "t", "g", "w", "w"], "top": ["tttttttt"], "bottom": ["w.wwpw.w"]}, 13, hang=True)
    # white apron: painted on the top tier, then one panel lying on each tier below; ruffled sides, one fine gold line above the lace
    def apron(w, h, top, z, art, seed, turn=0): a.box(B, [-w / 2, top - h, z], [w, h, 1], {"front": art, "left": ["w"] * h, "right": ["w"] * h, "top": ["w" * w], "bottom": [art[-1]]}, 0, [0, turn, 0], [0, top, 0], seed=seed, lift=1)
    apron(8, 3, 11.1, -4.35, ["wwwwwwww", ".wwwwwww", "wwwwwww."], 7, 3); apron(10, 4, 8.1, -5.85, ["wwwwwwwwww", ".wwwwwwwww", "ggwgwggwgg", "w.ww.www.w"], 8, -3)
    # at the waist, off-centre: a small lily on a teal bow with a hanging drop that glows
    lil = ["...w...", ".wwwww.", "..wgw..", "twwtwwt", "tt.t.tt", "t..a..t", "...G..."]; put(a, B, (-1.9, 13.4, -3.95), (0, 1, 0), (0, 0, -1), [7, 7, 1], {"front": lil, "back": lil, "left": [".", ".", ".", "t", "t", "t", "."], "right": [".", ".", ".", "t", "t", "t", "."]}, 6, 1)
    # behind: teal waist bow with white inner loops and a gold middle, two teal tails
    bow = ["tttt....tttt", "twwttggttwwt", "twwttggttwwt", "tttt.gg.tttt"]; a.box(B, [-6, 11.8, 2.7], [12, 4, 2], {"back": bow, "front": bow, "left": ["tt"] * 4, "right": ["tt"] * 4, "top": ["tttt....tttt"] * 2, "bottom": ["tttt....tttt"] * 2}, .1, seed=10, lift=1)
    tails = ["ttt.ttt"] * 5 + ["ggg.ggg", "ttt.ttt", "t.t.t.t"]; put(a, B, (0, 12.8, 4), (0, 1, -.34), (0, .34, 1), [7, 8, 1], {"front": tails, "back": tails, "left": ["t"] * 8, "right": ["t"] * 8}, 12, hang=True)
    # puff sleeves
    a.box(R, [-8, 20, -2.5], [5, 4, 5], {f: ["wwwww", "aaaaa", "ttttt", "ggggg"] for f in SIDES} | {"top": ["wwwww"] * 5, "bottom": ["kkkkk"] * 5}, .25, [0, 0, 7], [-5, 24, 0], seed=2, lift=1)
    a.save(out("aurora_maid_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), dress(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d))
    print("lit pixels: parts %.1f%%, dress %.1f%%" % (100 * glow("aurora_maid_parts"), 100 * glow("aurora_maid_armour"))); assert n(p) + n(d) <= 45
