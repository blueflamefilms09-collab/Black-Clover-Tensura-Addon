"""Sovereign of Hollow Stars rework, PREVIEW ONLY: skin, hair, crown, halo, robe and ribbons, glow masks.
Script-made with npc_skin_guide/tools (skin_kit.py, heads.py): the rule 15 fallback, not Blockbench, not Blender. Run: python3 -B build_look.py   -> ../model/"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour, ramp, hexrgb
from heads import paint_head

GLOW = {"x": ["#3a1c8c", "#6434d0", "#8f5cff", "#b78cff", "#dcc4ff"], "n": ["#b9a4ff", "#d8ccff", "#efe8ff", "#ffffff", "#ffffff"]}
MATS = {"s": ["#a5889e", "#c3a5b4", "#dfc6cc", "#eedadb", "#f8eae8"], "h": ["#6f6a8c", "#938eae", "#b5b0cb", "#d3cfe2", "#ecebf4"], "c": ["#0d0a1e", "#15112f", "#1e1941", "#2a2356", "#382f6e"],
        "l": ["#8d82b8", "#aea4d2", "#cdc5e8", "#e2dcf4", "#f5f2fc"], "g": ["#7c6a58", "#a8916f", "#cdb68a", "#e6d6b0", "#f7efd6"], "d": ["#221c28", "#352c3a", "#4c404e", "#665766", "#857584"], "k": ["#07050f", "#0b0818", "#100c22", "#16112d", "#1d173a"], **GLOW}

def skin():
    s = Skin({k: v for k, v in MATS.items() if k not in "xnd"}, slim=True); paint_head(s, "noelle", "#4a2fb0", "#b9a0ff", "#3a3358")
    s.strip("body", ["cccc|cccssccc|cccc|cccccccc"] + ["cccc|cckkkkcc|cccc|cccccccc"] * 7 + ["cccc|cccccccc|cccc|cccccccc", "cccc|ccckkccc|cccc|cccccccc", "cccc|ccckkccc|cccc|cccccccc", "cccc|cckkkkcc|cccc|cccccccc"], seed=4)
    s.cap("body", "top", ["cccccccc"] * 4); s.cap("body", "bottom", ["cccccccc"] * 4); N = "....|........|....|........"
    s.strip("body", ["....|ll....ll|....|..llll..", "l..l|l......l|l..l|...ll...", "l..l|........|l..l|........"] + [N] * 5 + ["....|g......g|....|........", ".gg.|.g....g.|.gg.|gg....gg", "g..g|..g..g..|g..g|..gggg..", "....|...gg...|....|........"], over=True, seed=9, lift=1)
    s.strip("arm_r", ["cccc|ccc|cccc|ccc"] * 8 + ["kkkk|kkk|kkkk|kkk", "ssss|sss|ssss|sss", "ssss|sss|ssss|sss", "kkss|ksk|sskk|ksk"], seed=5, folds=.2); s.cap("arm_r", "top", ["ccc"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 9 + ["gggg|ggg|gggg|ggg"] + ["....|...|....|..."] * 2, over=True, seed=7, lift=1)
    s.strip("leg_r", ["cccc|cccc|cccc|cccc"] * 6 + ["kkkk|kkkk|kkkk|kkkk"] * 6, seed=6); s.cap("leg_r", "top", ["cccc"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 2 + ["....|.g..|....|....", "....|g.g.|....|....", "....|.g..|....|...."] + ["....|....|....|...."] * 7, over=True, seed=2, lift=1)
    s.save(os.path.join(OUT, "hollow_star.png"))

# ---------------------------------------------------------------- turned cubes: a strip from point a (top, its pivot) to point b
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]     # the inverse of skin_render.rot: Z * Y * X
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
def strap(a, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
    """art(w, length, d) -> faces. The cube runs from p to q, its painted front looks towards `front`; `over` = how far it runs on, so bent strips stay closed."""
    p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); a.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
def path(a, bone, pts, w, d, art, last, front=(0, 0, -1), seed=1, **k):
    for i in range(len(pts) - 1): strap(a, bone, pts[i], pts[i + 1], w - (i == len(pts) - 2 and w > 2), d, last if i == len(pts) - 2 else art, front, seed=seed + i, **k)
def sides(fn, w, h, d, caps=None): f = {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)}; f.update({} if caps is None else {"top": [caps * w] * d, "bottom": [caps * w] * d}); return f
def plain(m): return lambda w, h, d: sides(lambda a, b: [m * a] * b, w, h, d, m)
def point(m, cut=3):
    """a lock or ribbon that ends in a slanted point."""
    def fn(a, b):
        R = [m * a] * b
        for i in range(min(cut, b - 1)):
            if a > 1: n = max(1, a - 1 - (cut - 1 - i) * (a - 1) // cut); R[b - cut + i if b > cut else i + 1] = m * max(1, a * (cut - i) // (cut + 1)) + "." * (a - max(1, a * (cut - i) // (cut + 1)))
        return R
    return lambda w, h, d: sides(fn, w, h, d, None) | {"top": [m * w] * d}
def silk(end):
    """the veil cloth: pale silk, one thin gold selvedge, a star stitched in now and then; end = the torn tip."""
    def fn(a, b):
        R = [list("l" * a) for _ in range(b)]
        if a > 1:
            for y in range(b): R[y][0] = "g" if y % 4 != 3 else "l"
        if a > 2 and b > 3: R[b // 2][a - 1] = "x"
        if end:
            for i in range(min(3, b - 1)):
                for c in range(a - (2 - i) if a > 2 - i else 1, a): R[b - 3 + i if b > 3 else i][c - 1 if i == 0 else c - 1] = "."
        return ["".join(r) for r in R]
    return lambda w, h, d: sides(fn, w, h, d, None) | {"top": ["l" * w] * d, "bottom": ["l" * w] * d}
def hem(w, h, m, miss, stars=(), edge="g"):
    """hanging cloth: miss[c] pixels torn away under column c, an edge line, and small stitched stars."""
    R = [list(m * w) for _ in range(h)]
    for x, y in stars:
        if x < w and y < h: R[y][x] = "n"
    for c in range(w):
        b = h - 1 - miss[c % len(miss)]; R[b][c] = edge
        for y in range(b + 1, h): R[y][c] = "."
    return ["".join(r) for r in R]
def cloth(w, h, d, m, miss, stars=(), top=None, edge="g"): return {"front": hem(w, h, m, miss, stars, edge), "back": hem(w, h, m, miss[::-1], stars, edge), "left": hem(d, h, m, miss[1:] + miss[:1], (), edge), "right": hem(d, h, m, miss[2:] + miss[:2], (), edge)} | ({"top": [top * w] * d} if top else {})

GROUPS = {}
def group(a, name, bone, build, motion): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1], "motion": motion}

HC, HR, HN = np.array((0, 32.5, 6.2)), 10.5, np.array((.22, .30, 1.))                           # halo: centre, radius, axis (it leans back and to one side, as the orbits on the card)
def halo_frame(): z = HN / np.linalg.norm(HN); x = np.cross((0, 1, 0), z); x /= np.linalg.norm(x); return x, np.cross(z, x), z
def on_halo(deg, r=HR): x, y, _ = halo_frame(); t = math.radians(deg); return HC + (x * math.cos(t) + y * math.sin(t)) * r

def parts():
    a = Armour(MATS); H, B = "armorHead", "armorBody"
    # hair: parted fringe, side locks (her left one reaches the waist), a fall of six locks at six angles
    for i, (p, q, w) in enumerate((((-1.2, 32.6, -4.4), (-3.9, 28.4, -5.0), 3), ((.6, 32.6, -4.5), (2.6, 29.2, -5.2), 3), ((2.6, 32.4, -4.4), (4.8, 27.4, -4.9), 2))): strap(a, H, p, q, w, 1, point("h", 2), over=.4, seed=i + 2, lift=1)
    path(a, H, [(-4.7, 31, -3.4), (-5.2, 24.6, -3.8), (-4.8, 18.6, -4.4)], 2, 1, plain("h"), point("h"), (-.5, 0, -1), 5)
    path(a, H, [(4.8, 31, -3.0), (5.4, 23.6, -3.6), (5.0, 16.4, -4.6)], 2, 2, plain("h"), point("h"), (.5, 0, -1), 7)
    group(a, "hair_fall", H, lambda: [path(a, H, pts, w, 1, plain("h"), point("h", 4), (0, 0, 1), 10 + 2 * i, lift=-1 if i % 2 else 0) for i, (pts, w) in enumerate((
        ([(-2.4, 31.5, 4.3), (-3.6, 21, 6.4), (-6.2, 11.5, 8.0)], 4), ([(2.2, 31.5, 4.5), (3.4, 20, 7.0), (4.4, 9, 7.4)], 4), ([(0, 32, 4.4), (.2, 21, 7.6), (-1.4, 7, 9.6)], 4)))], "sway 4 deg back and side, each lower length 8 ticks later, period 70")
    # crown: a thin circlet with a star stone, five needle spires, the tallest off centre
    a.box(H, [-4.5, 29.8, -4.5], [9, 1, 9], {"front": ["gggnnnggg"[:9]], "back": ["g" * 9], "left": ["g" * 9], "right": ["g" * 9]}, .25, mirror=False, seed=3, lift=1)
    for i, (x, n, out) in enumerate(((-4, 4, -2.2), (-2, 6, -1.2), (.4, 9, .2), (2.4, 6, 1.4), (4.2, 4, 2.4))): strap(a, H, (x + out, 30.6 + n, -4.0 + abs(x) * .25), (x, 30.6, -4.6 + abs(x) * .25), 1, 1, lambda w, h, d: sides(lambda p, q: ["n" * p] + ["g" * p] * (q - 1), w, h, d, "g"), over=0, seed=20 + i, inflate=-.18, lift=1)
    # the veil: over her right side and back only, lace at the end
    lace = lambda w, h: ["g" * w] + ["l" * w] * (h - 4) + ["".join("l." [(x + y) % 2] for x in range(w)) for y in range(2)] + ["".join("gl.l"[x % 4] for x in range(w))]
    group(a, "veil", H, lambda: (a.box(H, [-5.2, 19.6, -2.2], [1, 13, 7], {"right": lace(7, 13), "left": lace(7, 13), "front": lace(1, 13), "back": lace(1, 13)}, 0, [4, 0, 7], [-4.6, 32, 0], mirror=False, seed=26),
                                 a.box(H, [-5, 18.8, 4.9], [6, 14, 1], {"front": lace(6, 14), "back": lace(6, 14), "left": lace(1, 14), "right": lace(1, 14)}, 0, [13, 0, 5], [-2, 32, 5], mirror=False, seed=27),
                                 a.box(H, [-4.6, 32.2, -3.4], [7, 1, 8], {f: ["l" * w] for f, w in (("front", 7), ("back", 7), ("left", 8), ("right", 8))} | {"top": ["lllllll"] * 7 + ["ggggggg"]}, .1, [-3, 0, 4], [0, 32, 0], mirror=False, seed=28)), "sway 3 deg, period 84")
    # the broken halo: a quarter of the ring is missing; six dead stars sit on it
    x, y, z = halo_frame(); segs = [-32 + 30 * k for k in range(9)]
    group(a, "halo_ring", H, lambda: [strap(a, H, on_halo(t + 15, HR / math.cos(math.radians(15))), on_halo(t - 15, HR / math.cos(math.radians(15))), 1, 1, plain("g"), z, over=-.3, seed=30 + i, inflate=-.12) for i, t in enumerate(segs)], "turns 0.4 deg a tick round its own axis")
    def star(t, n, spin, big):
        c = on_halo(t); body = {f: ["d" * n] * n for f in ("front", "back", "left", "right", "top", "bottom")}; crack = dict(body, front=["d" * n] * (n // 2) + ["x" + "d" * (n - 1)] + ["d" * n] * (n - n // 2 - 1), right=["dx" + "d" * (n - 2)] + ["d" * n] * (n - 1))
        for k in range(2 if big else 1): a.box(H, list(c - n / 2), [n] * 3, crack if k == 0 else body, .35 if big and k == 0 else 0, [spin + 45 * k, 45 * k + 10, spin * .5 + 45 * (1 - k)], list(c), mirror=False, seed=40 + int(t) % 9 + k)
    group(a, "dead_stars", H, lambda: [star(*s) for s in ((-40, 3, 20, True), (12, 2, 35, False), (62, 3, 10, True), (112, 2, 50, False), (158, 3, 30, True), (206, 2, 15, False))], "each turns 1 to 2 deg a tick, the other way than the ring")
    a.save(os.path.join(OUT, "hollow_star_parts"), kit=True); [g.update(file="hollow_star_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # the hollow chest: a deep plate with the galaxy, a round frame one pixel in front of it, a bright core between them
    one(B, [-3, 14.8, -2.7], [6, 7, 1], {"front": ["kkxkkk", "kxxxkk", "xxkkxk", "xkknxx", "kxkkxx", "kkxxxk", "nkkxkk"]}, .05, seed=1)
    one(B, [-4, 13.8, -3.9], [8, 9, 1], {"front": ["..gggg..", ".g....g.", "g......g", "g......g", "g......g", "g......g", "g......g", ".g....g.", "..gggg.."], "back": ["..gggg..", ".g....g.", "g......g", "g......g", "g......g", "g......g", "g......g", ".g....g.", "..gggg.."],
        "left": ["."] * 2 + ["g"] * 5 + ["."] * 2, "right": ["."] * 2 + ["g"] * 5 + ["."] * 2, "top": ["..gggg.."], "bottom": ["..gggg.."]}, .1, seed=2, lift=1)
    one(B, [-1, 17.3, -3.2], [2, 2, 1], "n", -.25, [0, 0, 45], [0, 18.3, -2.7], seed=3)
    # high collar, open in front; low belt with a hanging star
    one(B, [-4.5, 21.8, -2.5], [9, 3, 5], {"front": ["lll...lll", "llg...gll", "lg.....gl"], "back": ["g" * 9, "l" * 9, "l" * 9], "left": ["ggggg", "lllll", "lllll"], "right": ["ggggg", "lllll", "lllll"]}, .35, seed=4)
    one(B, [-4.5, 11.2, -2.5], [9, 2, 5], {"front": ["ggcccccgg", "..ggngg.."], "back": ["ccccccccc", "ggggggggg"], "left": ["ccccc", "ggggg"], "right": ["ccccc", "ggggg"]}, .3, seed=5)
    # night cloak at the back in three falls, stars stitched in, edge torn
    st = [(1, 3), (4, 6), (2, 10), (5, 13), (3, 16)]
    group(a, "cloak", B, lambda: (one(B, [-3.5, 1.2, 2.6], [7, 21, 1], cloth(7, 21, 1, "c", [0, 1, 3, 2, 0, 2, 1], st), 0, [9, 0, 0], [0, 22, 3], seed=6), one(B, [-6.4, 2.4, 2.3], [5, 19, 1], cloth(5, 19, 1, "c", [4, 2, 0, 1, 3], st[1:]), 0, [13, 0, 10], [-3, 21.6, 3], seed=7), one(B, [1.4, 2.0, 2.3], [5, 19, 1], cloth(5, 19, 1, "c", [2, 0, 1, 3, 5], st[:3]), 0, [15, 0, -10], [3, 21.6, 3], seed=8)), "breathes outward 3 to 5 deg, periods 80, 74, 90")
    # four silk ribbons that ignore gravity: her outline
    R = {"ribbon_right_high": [(-3.5, 21, 3.4), (-9.6, 17.6, 6.4), (-15.6, 19.6, 7.6), (-19.6, 16.4, 6.6)], "ribbon_left_high": [(3.5, 21, 3.4), (9.4, 16.2, 6.6), (15.4, 16.8, 8.4), (20.2, 21.4, 8.0)],
         "ribbon_right_low": [(-3.6, 13.4, 3.2), (-8.8, 8.6, 6.0), (-14.8, 8.0, 7.0), (-18.6, 3.8, 5.8)], "ribbon_left_low": [(3.6, 13.4, 3.2), (8.2, 7.4, 6.4), (13.8, 5.0, 7.8), (18.6, 7.4, 7.4)]}
    for i, (n, pts) in enumerate(R.items()): group(a, n, B, lambda: path(a, B, pts, 3, 1, silk(False), silk(True), (0, 1, .55) if i < 2 else (0, 1, .8), 10 + 3 * i), "a wave runs along the three lengths, 9 deg, period %d" % (96 + 8 * i))
    # her right arm carries the cloth: a double mantle and a sleeve that hangs far below the wrist; the left arm only a crescent plate and a narrow cuff
    one(RA, [-8.0, 20.2, -3], [5, 4, 6], cloth(5, 4, 6, "l", [0, 1, 0, 0, 1], top="l"), .25, [0, 0, 9], [-5, 24, 0], seed=2, lift=1)
    one(RA, [-8.2, 17.2, -2.5], [4, 5, 5], cloth(4, 5, 5, "c", [1, 0, 0, 1], [(1, 1)]), .1, [0, 0, 11], [-5, 24, 0], seed=4)
    one(RA, [-7.5, 12.4, -2.5], [4, 5, 5], {f: hem(4 if f in ("front", "back") else 5, 5, "l", [0, 1, 0, 0]) for f in ("front", "back", "left", "right")} | {"top": ["llll"] * 5}, .3, seed=5)
    group(a, "sleeve", RA, lambda: (one(RA, [-7.6, 4.4, 1.6], [4, 11, 1], cloth(4, 11, 1, "l", [3, 1, 0, 2], [(1, 6)]), 0, [22, 0, 4], [-5.6, 15, 2], seed=6), one(RA, [-8.4, 6.4, -1.6], [1, 9, 4], cloth(1, 9, 4, "l", [2, 0, 1, 3]), 0, [6, 0, 15], [-7.6, 15, 0], seed=7)), "hangs, follows the arm 6 ticks late, 7 deg")
    crescent = ["gg...gg", "ggg.ggg", ".ggggg.", "..ggg.."]
    one(LA, [3.8, 21.0, -3.5], [5, 4, 7], {"left": crescent, "right": crescent, "front": ["..ggg", "..ggg", "...gg", "....g"], "back": ["ggg..", "ggg..", "gg...", "g...."], "top": ["...gg"] * 7}, .1, [0, 0, -14], [5, 24, 0], seed=8, lift=1)
    one(LA, [3.6, 12.2, -2.5], [4, 4, 5], {f: hem(4 if f in ("front", "back") else 5, 4, "l", [0]) for f in ("front", "back", "left", "right")} | {"top": ["llll"] * 5}, .2, seed=9)
    # skirt: night panels at the sides, a pale over-panel only on her right; open in front
    one(RL, [-4.7, 2.2, -2.6], [4, 10, 5], {"front": hem(4, 10, "c", [2, 1, 0, 4], [(1, 5)]), "right": hem(5, 10, "c", [2, 0, 1, 3, 2], [(3, 3)]), "back": hem(4, 10, "c", [0, 1, 0, 2])}, .2, [0, 0, 7], [-2, 12, 0], seed=15)
    one(LL, [.7, 2.2, -2.6], [4, 10, 5], {"front": hem(4, 10, "c", [5, 1, 0, 2], [(2, 4)]), "left": hem(5, 10, "c", [2, 3, 1, 0, 2], [(1, 6)]), "back": hem(4, 10, "c", [2, 0, 1, 0])}, .2, [0, 0, -7], [2, 12, 0], seed=16)
    one(RL, [-6.0, 1.0, -3.4], [1, 11, 6], cloth(1, 11, 6, "l", [1, 0, 2, 4, 1, 3], top="l"), 0, [0, 0, 14], [-4.6, 12, 0], seed=17)
    # crescent moon charm on its chain, left hip
    group(a, "moon_charm", LL, lambda: (one(LL, [4.6, 8.6, -4], [1, 4, 1], {f: ["g", ".", "g", "."] for f in ("front", "back", "left", "right")}, -.15, [0, 0, -6], [5, 12, -3], seed=18), one(LL, [3.6, 4.6, -4.1], [4, 4, 1], {f: r for f, r in (("front", [".gg.", "gg..", "gg.n", ".gg."]), ("back", [".gg.", "..gg", "n.gg", ".gg."]))} | {"left": [".", ".", "g", "."], "right": [".", "g", "g", "."], "top": [".gg."], "bottom": [".gg."]}, 0, [0, 18, -6], [5, 12, -3], seed=19)), "swings 9 deg, period 46")
    # silver-white boots; her left greave climbs to the knee and ends in a point
    boot = lambda h: {"front": ["g..g", "llll"][:1] + ["llll"] * (h - 2) + ["gggg"], "back": ["gggg"] + ["llll"] * (h - 1), "left": ["g..gg"] + ["lllll"] * (h - 2) + ["ggggg"], "right": ["gg..g"] + ["lllll"] * (h - 2) + ["ggggg"], "top": ["llll"] * 5, "bottom": ["kkkk"] * 5}
    one("armorRightBoot", [-4, 0, -2.6], [4, 4, 5], boot(4), .25, seed=21); one("armorLeftBoot", [0, 0, -2.6], [4, 4, 5], boot(4), .25, seed=22)
    one("armorLeftBoot", [.5, 3.6, -3.2], [3, 6, 1], {"front": [".g.", "glg", "glg", "lll", "lxl", "ggg"], "left": ["."] + ["g"] * 5, "right": ["."] + ["g"] * 5, "back": [".g."] + ["ggg"] * 5}, .1, [-5, 0, 0], [2, 4, -2.6], seed=23, lift=1)
    a.save(os.path.join(OUT, "hollow_star_armour")); [g.setdefault("file", "hollow_star_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    hot = {hexrgb(c) for c in GLOW["x"][1:] + GLOW["n"][1:]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "hollow_star_parts"), glow(q, "hollow_star_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 80, "SUR limit is 80 cubes"; assert sum(x for x, _ in g) / sum(x for _, x in g) < .05, "glow over 5 %"
