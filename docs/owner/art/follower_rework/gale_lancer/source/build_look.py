"""Gale Lancer, new look, second version (PREVIEW, not in the mod). Script-made with npc_skin_guide/tools/skin_kit.py: not Blender, not Blockbench.
Run: python3 -B source/build_look.py  -> model/gale_lancer.png, gale_lancer_parts.*, gale_lancer_armour.*, both with a _glow.png
Space: x- = his right, y up, z- = front, 1 unit = 1 skin pixel. Only bones the mod's GachaBodyParts loader reads are used."""
import math, os, sys
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(D, "..", "model")
sys.path.insert(0, os.path.abspath(os.path.join(D, *[".."] * 6, "npc_skin_guide", "tools")))
from skin_kit import *; from heads import paint_head; from skin_render import rot

# s skin, h/i hair (light and dark strand), j the shipped green of his hair, w white cloth, n/m sage scarf (light and fold), e emerald cloth, g gold, k black cloth, b leather, G gem, q quill
M = {"s": ["#c08a76", "#dcab90", "#f1cbab", "#fbe0c6", "#fff0dc"], "h": ramp("#b4cdae", 1.0), "i": ramp("#8fb394", 1.0), "j": ramp("#5a9f7a", 1.0), "w": ramp("#e6ebe3", .8), "n": ramp("#79ab66", .9), "m": ramp("#588a4e", .9),
     "e": ramp("#2f8a5f", 1.05), "g": ["#96702f", "#bd903c", "#dcb150", "#f0cd72", "#fbe8a6"], "k": ramp("#2b3336", 1.15), "b": ramp("#6b4630", 1.0), "G": ramp("#35d489", 1.0), "q": ramp("#8fb8a0", .9)}
SIDES = ("front", "left", "right", "back")

def skin():
    s = Skin(M, slim=True); paint_head(s, "folgen", "#1f7a48", "#6fdc8c", "#34463c", "#dfe6e2")
    # face by hand: even skin, shade under the fringe and at the jaw, two equal eyes, one 2-pixel mouth, a chin shadow above the scarf
    for y, row in enumerate(("122221", "233332", "233332", "233332", "122221"), 3):
        for x, l in enumerate(row, 1): s.px("head", "front", x, y, ("s", int(l)))
    for o, i in ((1, 2), (6, 5)):
        for x, y, c in ((o, 3, "#34463c"), (i, 3, "#34463c"), (o, 4, "#f6faf6"), (i, 4, "#1f7a48"), (o, 5, "#ffffff"), (i, 5, "#6fdc8c")): s.px("head", "front", x, y, c)
    for x in (3, 4): s.px("head", "front", x, 6, "#a85f55")
    for y in range(3, 8):
        for x in (0, 7): s.px("head", "front", x, y, ("h" if y < 7 else "s", 1))
    for y in range(2, 8):                                    # the hat layer leaves the whole face free: the fringe is cubes
        for x in range(1, 7): s.px("head", "front", x, y, None, over=True)
    for y in (6, 7):                                         # hair, not skin, down to the nape
        for x in range(8): s.px("head", "back", x, y, ("hi"[x % 2], 1))
    # body: right 4 | front 8 | left 4 | back 8
    s.strip("body", ["wwww|wwwwwwww|wwww|wwwwwwww"] * 7 + ["kkkk|kkkggkkk|kkkk|kkkkkkkk"] * 2 + ["gggg|gggggggg|gggg|gggggggg"] + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2, seed=3, folds=.12)
    s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    # overlay: the short coat with green lapels and gold edges, the green chest emblem of today's armour, a gold wing on the back, the green sash line over the belt
    s.strip("body", ["wwww|wneeeenw|wwww|wwwwwwww", "wwww|wngeegnw|wwww|wgwwwwgw", "wwww|wngGGgnw|wwww|wggwwggw", "wwww|wngeegnw|wwww|wwggggww", "wwww|wwnggnww|wwww|wwwggwww", "gggg|gg....gg|gggg|gggggggg", "eeee|eeeeeeee|eeee|eeeeeeee"] + ["....|........|....|........"] * 5, over=True, seed=8, folds=.1)
    for x, l in ((3, 3), (4, 4)): s.px("body", "front", x, 2, ("G", l), over=True)
    s.strip("arm_r", ["wwww|www|wwww|www"] * 8 + ["kkkk|kkk|kkkk|kkk"] * 2 + ["ssss|sss|ssss|sss"] * 2, seed=5, folds=.14)
    s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 3 + ["eeee|eee|eeee|eee", "gggg|ggg|gggg|ggg"] + ["....|...|....|..."] * 5 + ["kkkk|kkk|kkkk|kkk", "....|...|....|..."], over=True, seed=7)
    # legs: the card's black shorts, bare thigh, white boots with a green foot
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk"] * 3 + ["ssss|ssss|ssss|ssss"] * 4 + ["wwww|wwww|wwww|wwww"] * 3 + ["eeee|eeee|eeee|eeee"] + ["kkkk|kkkk|kkkk|kkkk"], seed=6, folds=.06)
    s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    # one unbroken gold vine up the front of each boot to the outside, gold welt over the green foot; the two-band leather strap with one buckle, right thigh only
    s.strip("leg_r", ["....|....|....|...."] * 7 + ["...g|g...|....|....", "....|gg..|....|....", "....|.gg.|....|....", "gggg|gggg|gggg|gggg", "....|....|....|...."], over=True, seed=2)
    s.strip("leg_r", ["....|....|....|...."] * 3 + ["bbbb|bbgg|bbbb|bbbb", "....|..g.|....|....", "bbbb|bbgg|bbbb|bbbb"] + ["....|....|....|...."] * 6, over=True, seed=4, folds=0, mirror=False)
    s.save(os.path.join(OUT, "gale_lancer.png"))

unit = lambda v: np.array(v, float) / np.linalg.norm(v)
def turn(d, n):
    """geo rotation that puts a box's +y along d and its z- face (the 'front') as near as possible to direction n"""
    y = unit(d); z = -np.array(n, float); z = unit(z - y * (z @ y)); R = np.stack([np.cross(y, z), y, z], 1)
    r = [-math.degrees(math.atan2(R[2, 1], R[2, 2])), math.degrees(-math.asin(R[2, 0])), -math.degrees(math.atan2(R[1, 0], R[0, 0]))]; assert np.allclose(rot(r), R, atol=1e-6); return [round(v, 1) for v in r]

def seg(a, bone, p, q, w, t, n, art, lift=0, seed=1, over=.7, inflate=0):
    """one cube from p to q. art = its rows as seen from the front, FIRST row at p. '.' cuts the outline. The narrow sides take the edge column"""
    p, q = np.array(p, float), np.array(q, float); L = len(art); d = unit(q - p); s = p - d * (L - np.linalg.norm(q - p) - over); rows = art[::-1]; back = [r[::-1] for r in rows]
    side = lambda c: [r[c] * t for r in rows]
    a.box(bone, [s[0] - w / 2, s[1], s[2] - t / 2], [w, L, t], {"front": rows, "back": back, "right": side(0), "left": side(-1), "top": [rows[0]] * t, "bottom": [rows[-1]] * t}, inflate, turn(d, n), [round(v, 3) for v in s], seed=seed, mirror=False, lift=lift)
def strand(a, bone, pts, widths, n, pat, seed=1, thick=None, tip=0, lifts=None, over=.7):
    """hair or cloth: cubes along pts that keep the same face outward, streaks ALONG the length, dark root to light tip"""
    N = len(pts) - 1
    for i in range(N):
        L = round(math.dist(pts[i], pts[i + 1]) + over + .5); w = widths[i]; art = [pat[:w]] * L; t = thick[i] if thick else w
        if i == N - 1 and tip and w > 1: art = art[:-tip] + [r for r in [pat[:w - 1] + "."] * tip]
        seg(a, bone, pts[i], pts[i + 1], w, t, n, art, lifts[i] if lifts else round(-1 + 2.4 * i / max(1, N - 1)) if N > 1 else 0, seed, over)

def feather(L, w):
    """quill down the middle, green point: one simple tip"""
    c = {3: [".q."] + ["wqw"] * (L - 3) + ["eqe", ".e."], 2: ["qw"] * (L - 2) + ["qe", "e."]}[w]; return c

def parts():
    a = Armour(M); H, B = "armorHead", "armorBody"
    # --- hair: a parted fringe above the brows, side locks, crown and nape cubes that break the box
    seg(a, H, (.2, 31.8, -4.8), (-4.6, 29.7, -4.7), 2, 1, (0, 0, -1), ["hi"] * 2 + ["hh"] * 2 + ["h."] * 2, 1, 1)
    seg(a, H, (.2, 31.8, -4.8), (4.6, 29.7, -4.7), 2, 1, (0, 0, -1), ["ih"] * 2 + ["hh"] * 2 + [".h"] * 2, 1, 2)
    seg(a, H, (-4.6, 31.0, -3.0), (-5.0, 23.2, -3.7), 2, 1, (-1, 0, 0), ["hi"] * 6 + ["h."] * 2, 0, 3); seg(a, H, (4.6, 31.0, -3.0), (5.0, 24.2, -3.7), 2, 1, (1, 0, 0), ["ih"] * 5 + [".h"] * 2, 0, 4)
    seg(a, H, (0, 32.3, -4.4), (0, 33.6, 3.2), 6, 1, (0, 1, 0), ["..hh..", ".hhih.", "hihhih", "hihhih", "hihhih", "hihhih", "hihhih", ".ihhi."], 0, 5)          # crown, combed to the ring
    seg(a, H, (0, 30.6, 4.4), (0, 22.0, 5.4), 8, 1, (0, 0, 1), ["ihhihhih"] * 6 + ["ihhihhi.", "i.hi.hi.", "i..i..i."], 0, 6)                                       # back hair over the nape
    # --- one thin gold band that climbs to the gem
    a.box(H, [-4, 30.0, -5.6], [8, 2, 1], {"front": ["..gggg..", "gg....gg"]}, 0, [-4, 0, 0], [0, 31, -5], seed=7, lift=1)
    a.box(H, [-1, 30.2, -5.9], [2, 2, 1], "G", 0, [0, 0, 45], [0, 31.2, -5.4], seed=8, lift=1)
    # --- the tail: gold ring, then three strands that leave it together and part. It streams back and to his LEFT, away from the spear
    seg(a, H, (0, 32.2, 2.4), (.3, 32.9, 5.0), 3, 3, (0, 1, 0), ["ggg", "geg", "ggg"], 0, 9)
    strand(a, H, [(.4, 33.0, 4.4), (1.8, 33.8, 8.2), (4.6, 32.4, 11.6), (7.8, 29.2, 13.6), (10.6, 25.0, 14.2)], [2, 2, 2, 1], (0, 1, .4), "hi", 10, tip=0)
    strand(a, H, [(.2, 32.4, 4.6), (.9, 31.2, 8.8), (3.0, 27.8, 11.6), (5.0, 23.4, 12.4)], [2, 2, 1], (0, .5, 1), "ih", 20)
    strand(a, H, [(0, 31.8, 4.6), (-.6, 28.8, 7.6), (.2, 23.6, 9.0)], [2, 1], (0, .3, 1), "jj", 30, lifts=[0, 1])
    # --- two white feathers tucked under the ring, lying back along the head
    seg(a, H, (-4.9, 31.2, -1.2), (-5.7, 33.2, 6.4), 2, 1, (-1, .2, 0), feather(8, 2), 1, 11); seg(a, H, (-5.1, 29.7, -.6), (-6.0, 30.2, 5.0), 2, 1, (-1, .1, 0), feather(6, 2), 1, 12)
    # --- scarf: a wrap with a dark upper edge (the chin's shadow), a long tail to his left and a short one down the back, both tapered to a gold embroidered point
    a.box(B, [-4.5, 20.9, -3], [9, 3, 6], {f: ["m" * n, "nm" * (n // 2) + "n" * (n % 2), "nnm" * (n // 3)] for f, n in (("front", 9), ("back", 9), ("left", 6), ("right", 6))} | {"top": ["m" * 9] * 6, "bottom": ["m" * 9] * 6}, .12, seed=9)
    seg(a, B, (2.6, 22.6, 3.0), (6.4, 22.4, 7.2), 4, 1, (-.5, .3, 1), ["mnnm"] * 7, 0, 41); seg(a, B, (6.4, 22.4, 7.2), (9.8, 18.6, 10.2), 4, 1, (-.5, .3, 1), ["mnnm"] * 7, 0, 42)
    seg(a, B, (9.8, 18.6, 10.2), (11.8, 13.0, 11.0), 3, 1, (-.5, .3, 1), ["mnm"] * 3 + ["mgm", "ggg", ".g.", ".g."], 1, 43)
    seg(a, B, (-.6, 22.0, 3.2), (-1.4, 16.8, 6.4), 3, 1, (0, .3, 1), ["mnm"] * 7, 0, 51); seg(a, B, (-1.4, 16.8, 6.4), (-2.2, 11.4, 7.6), 2, 1, (0, .3, 1), ["mn"] * 3 + ["gn", "gg", ".g"], 1, 52)
    save(a, "gale_lancer_parts"); return sum(map(len, a.cubes.values()))

def armour():
    a = Armour(M); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"
    # --- the pair of gold pauldrons, each with a green gem cube
    a.box(R, [-8.2, 21.6, -2.5], [5, 3, 5], {f: ["ggggg", "wwwww", "ggggg"] for f in SIDES} | {"top": ["ggggg", "gwwwg", "gwwwg", "gwwwg", "ggggg"]}, .15, [0, 0, 8], [-5, 24, 0], seed=2)
    gem = {f: ["eee", "eGe", "eee"] for f in (*SIDES, "top", "bottom")}; a.box(R, [-9.0, 23.6, -1.5], [3, 3, 3], gem, -.2, [0, 0, 30], [-7.5, 25.1, 0], seed=3, lift=1)
    # --- the feather shoulder, right side only: a small wing behind the arm. Long row below, short row above, every feather at its own angle
    back = np.array([math.sin(math.radians(32)), 0, math.cos(math.radians(32))])
    for i, (L_, ang, z) in enumerate(((9, 12, 1.0), (9, 34, 1.9), (8, 56, 2.8))): fan(a, L_, ang, z, back, 20 + i)
    for i, (L_, ang) in enumerate(((6, 22), (6, 45))): fan(a, L_, ang, .1 - i * .0 + i * .9 - .9, back, 30 + i)
    # --- gauntlets on both arms, today's gold, white and green hem: the right one slim, the left one a tall bracer
    cuff = lambda rows: {f: [r * n for r in rows] for f, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))}
    a.box(R, [-7.5, 14.6, -2.5], [4, 3, 5], cuff("gwe"), 0, seed=4, mirror=False); a.box(L, [3.5, 14.6, -2.5], [4, 5, 5], cuff("gwwge"), .05, seed=5, mirror=False)
    # --- front skirt: each leg carries two green and white blades in front and one on the hip, gold hem. One cube a side, so it swings with the leg
    a.box("armorRightLeg", [-5.0, 7.2, -2.9], [5, 6, 5], {"front": ["ggggg", "ewwew", "ewwew", "ewwew", "gwggw", ".g..g"], "right": ["ggggg", "ewwwe", "ewwwe", "ewwwe", "gewwg", ".ggg."]}, -.05, [7, 0, 7], [-.1, 13.2, 0], seed=6)
    # --- coat tails: a white outer tail and half of the green back panel on each leg, green lining, gold hem, pointed
    for sx, bone in ((-1, "armorRightLeg"), (1, "armorLeftLeg")):
        f = lambda rows: rows if sx < 0 else [r[::-1] for r in rows]
        tail(a, bone, (2.9 * sx, 13.6, 2.7), (4.0 * sx, 3.0, 5.7), 4, f([".ww.", ".www", "wwww", "wwww", "wwww", "wwww", "gwww", "gwww", "ggww", ".ggw", "..gg"]), "e", 60 + sx)
        tail(a, bone, (1.05 * sx, 13.8, 2.5), (1.3 * sx, 4.4, 4.0), 2, f(["eg", "eg", "eg", "ee", "ge", "ee", "ee", "eg", "gg", ".g"])[:10], "e", 70 + sx)
    a.box("armorRightBoot", [-4.75, 4.3, -2.5], [5, 2, 5], {f: ["ggggg", "wwwww"] for f in SIDES} | {"top": ["ggggg"] * 5}, .1, seed=8)                                  # turned-down boot tops
    save(a, "gale_lancer_armour"); return sum(map(len, a.cubes.values()))

def fan(a, L, ang, z, back, seed):
    """ang = degrees below the horizon; the wing's plane is turned 32 degrees back; z sets the layer"""
    t = math.radians(ang); out = np.array([-math.cos(math.radians(32)), 0, math.sin(math.radians(32))]); d = out * math.cos(t) + np.array([0, -math.sin(t), 0]); p = np.array([-5.6, 24.4, 1.4]) + back * z; seg(a, "armorBody", p, p + d * (L - .7), 3, 1, -back, feather(L, 3), 1, seed)
def tail(a, bone, p, q, w, rows, lining, seed):
    """a cloth plate seen from behind; its inside is the lining colour"""
    p, q = np.array(p), np.array(q); L = len(rows); d = unit(q - p); up = rows[::-1]; inside = ["".join("." if c == "." else "g" if c == "g" else lining for c in r)[::-1] for r in up]
    a.box(bone, [p[0] - w / 2, p[1], p[2] - .5], [w, L, 1], {"front": up, "back": inside, "right": [r[0] for r in up], "left": [r[-1] for r in up]}, 0, turn(d, (0, 0, 1)), list(p), seed=seed, mirror=False, lift=1)

def save(a, name):
    a.save(os.path.join(OUT, name)); glow = Image.new("RGBA", a.img.size); keep = {tuple(c) for c in a.mats["G"]}
    for y in range(a.img.height):
        for x in range(a.img.width):
            p = a.img.getpixel((x, y))
            if p[3] and p[:3] in keep: glow.putpixel((x, y), (150, 255, 196, 255))
    glow.save(os.path.join(OUT, name + "_glow.png"))
if __name__ == "__main__": os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); print("cubes: parts", p, "armour", q, "total", p + q); assert p + q <= 45, "SSR budget (STANDARD.md, 6)"
