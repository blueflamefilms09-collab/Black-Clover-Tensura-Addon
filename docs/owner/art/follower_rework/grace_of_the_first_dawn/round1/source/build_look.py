"""Grace of the First Dawn, PREVIEW ONLY: skin, moving parts (hair, crystal crown, wings) and dress. Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B build_look.py   -> ../model/: skin, _parts and _armour (geo, texture, _glow), moving_groups.json. Right = -x, front = -z, 1 unit = 1 skin pixel."""
import json, math, os, sys
import numpy as np
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__)); F = os.path.join(H, "..", ".."); sys.dont_write_bytecode = True
sys.path[:0] = [os.path.join(F, "dawnbreaker"), os.path.join(F, *[".."] * 4, "npc_skin_guide", "tools")]
from skin_kit import *; from heads import paint_head
from make_look import hang, aim, flip                          # the two placing helpers of the approved Dawnbreaker script; no shape of that follower is used
ID = "grace_of_the_first_dawn"; out = lambda n: os.path.join(H, "..", "model", n)
MATS = {"s": ["#c08260", "#de9f77", "#f2bb95", "#fcd0ae", "#ffe4c8"], "h": ["#b9525f", "#dd7a80", "#f69a95", "#ffb9aa", "#ffdccb"],
        "w": ["#c9b3bf", "#e2d2d5", "#f5eae6", "#fff8f0", "#fffef9"], "g": ["#a0682c", "#cf983f", "#f0c05a", "#ffdc82", "#fff0b8"]}
# u = the shaded folds of the dress; f = feathers, cooler than the dress; t = their blush ends; c = crystal, a, v, W = its cut faces: ice, violet, white; G = what gives light; p = pale hair ends
EXTRA = {"u": ["#9a83a0", "#b39cb2", "#c9b4c3", "#dccbd2", "#e9dcde"], "f": ["#cfc8dc", "#e8e2ee", "#f8f4fa", "#fffcfd", "#ffffff"], "t": ["#f6cfca", "#fcdcd4", "#ffe8df", "#fff1ea", "#fff8f3"],
         "c": ["#8cc0ea", "#a8e0f4", "#d0f6fb", "#f7d6f3", "#ffffff"], "a": ["#7cc6ea", "#8ad4f2", "#98def6", "#a6e6f8", "#b4ecfa"], "v": ["#d8a8e4", "#e2b6ea", "#ecc4ee", "#f2d0f2", "#f8dcf6"], "W": ["#e4f4fa", "#eef9fc", "#f6fcfe", "#fcfeff", "#ffffff"], "G": ["#fff0c4", "#fff5d6", "#fffae8", "#ffffff", "#ffffff"], "p": ["#f69a95", "#ffb9aa", "#ffcab9", "#ffdcca", "#ffeadd"]}
SIDES = ("front", "back", "left", "right"); HD, B, AR, LG = "armorHead", "armorBody", "armorRightArm", "armorRightLeg"

def skin():
    s = Skin(MATS, slim=True); paint_head(s, "folgen", "#7c8f1e", "#f2e452", "#5e2836", "#d8c6c4")
    for y, r in ((3, "...44..."), (4, "3..33..3"), (5, "3..33..3"), (6, "33333333"), (7, "23333332")):                                      # one calm skin tone round the eyes: no shading noise on the face
        for x, l in enumerate(r): l == "." or s.px("head", "front", x, y, ("s", int(l)))
    for x in (3, 4): s.px("head", "front", x, 6, "#df8a7a")                                 # the small calm smile of the card
    for x in (1, 6): s.px("head", "front", x, 6, "#f3a587")
    f = ["swwggwws", "wgwwwwgw", "wwgwwgww", "wwwggwww", "wwwwwwww", "wwwggwww", "wwwwwwww", "wwwwwwww", "gwwwwwwg", "wgggwggw", "wwwgwwww", "wwwwwwww"]
    b = ["wwwggwww", "wwwwwwww", "gwwwwwwg", "wgwwwwgw", "wwgwwgww", "wwwggwww", "wwwwwwww", "wwwwwwww", "gwwwwwwg", "wggggggw".replace(" ", ""), "wwwwwwww", "wwwwwwww"]
    side = "swwwwwwwgwww"; s.strip("body", [f"{k * 4}|{x}|{k * 4}|{y}" for k, x, y in zip(side, f, b)], seed=3, folds=.24); s.cap("body", "top", ["swwwwwws"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    e = "....|........|....|........"; s.strip("body", [e] + ["....|g......g|....|........"] + [e] * 5 + ["....|.g....g.|....|........", "gggg|gg....gg|gggg|gggggggg"] + [e] * 3, over=True, seed=4)
    row = lambda c: "|".join([c * 4, c * 3] * 2); none = "....|...|....|..."
    s.strip("arm_r", [row(c) for c in "sssgwwwwgsss"], seed=5, folds=.2); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)      # bare shoulder, gold band, sleeve, bare hand
    s.strip("arm_r", [none] * 3 + [row("g"), "....|.g.|....|..."] + [none] * 3 + [row("g")] + [none] * 3, over=True, seed=6)
    row = lambda c: "|".join([c * 4] * 4); none = "....|....|....|...."
    s.strip("leg_r", [row(c) for c in "wwwwwwwwwgww"], seed=7, folds=.24); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", [none] * 9 + [row("g"), "....|.gg.|....|....", none], over=True, seed=8); s.save(out(ID + ".png"))

def strand(w, h, d, end=False, m="h"):
    """one length of a curl; the last one frays into pale points"""
    G = ["".join("." if end and y >= h - 2 + (x % 2) and w > 1 else ("p" if end and y >= h - 4 else m) for x in range(w)) for y in range(h)]; S = [("p" if end and y >= h - 4 else m) * d for y in range(h - 1 if end else h)] + ["." * d] * end
    return {"front": G, "back": G, "left": S, "right": S, "top": [m * w] * d, "bottom": None if end else [m * w] * d}
def feather(w, h, tip="t"):
    """one feather plate: quill, closed vanes, a blush end cut round on the trailing side"""
    q = w // 2; G = [["f"] * w for _ in range(h)]
    for y in range(h - 2): G[y][q] = "w"
    for y in range(h - 3, h): G[y] = [tip] * w
    for y, x in ((h - 1, 0), (h - 1, w - 1), (h - 2, w - 1)): G[y][x] = "."
    G = ["".join(r) for r in G]; return {"front": G, "back": [r[::-1] for r in G], "right": [r[0] for r in G], "left": [r[-1] for r in G], "top": ["f" * w], "bottom": ["." + tip * (w - 2) + "." if w > 2 else tip * w]}
def petal(w, h):
    """a cut crystal petal in a thin gold setting; the heart gives light"""
    G = {(3, 6): [".W.", "WWa", "vGa", "vGa", "vWa", ".g."], (3, 4): [".W.", "vGa", "vWa", ".g."]}[(w, h)]; E = [r[0] for r in G]; return {"front": G, "back": G, "left": E, "right": E, "top": [".W."], "bottom": [".g."]}
def cloth(rows, inner="u", d=1): return {"front": rows, "back": [(inner if m not in "g." else m) * 1 for r in [] for m in r] or ["".join(inner if m not in "g." else m for m in r[::-1]) for r in rows], "left": [r[-1] * d for r in rows], "right": [r[0] * d for r in rows], "top": [rows[0]] * d, "bottom": [rows[-1]] * d}
def folds(w, h, hem=1, seed=0):
    """cloth with real vertical folds: every column is light or shaded, a gold hem with small gold leaves above it"""
    col = ["w", "w", "u", "w", "w", "w", "u", "w", "w", "u"]; R = ["".join(col[(x + seed) % 10] for x in range(w)) for _ in range(h)]
    for k in range(hem): R[h - 1 - k] = ("g" if k == 0 else "w") * w
    if hem and h > 5: R[h - 3] = "".join("g" if x % 3 == 1 else m for x, m in enumerate(R[h - 3])); R[h - 4] = "".join("g" if x % 6 == 1 else m for x, m in enumerate(R[h - 4]))
    return R

GROUPS = {}
def grouped(a, piece, bone, name, make): i = len(a.cubes[bone]); make(); GROUPS[name] = {"piece": piece, "bone": bone, "cubes": [i, len(a.cubes[bone]) - 1]}
def wave(a, at, segs, seed=1):
    """a wavy lock: lengths that lean against each other. segs = (w, h, d, rx, rz)"""
    for i, (w, h, d, rx, rz) in enumerate(segs): at = hang(a, HD, at, w, h, d, strand(w, h, d, i == len(segs) - 1), rx, 0, rz, seed + i)

def parts():
    a = Armour({**MATS, **EXTRA}, 128)
    def fringe():                                               # parted in the middle, open forehead, two sweeps to the temples
        sweep = strand(3, 6, 1); sweep = {**sweep, "front": [".h."] + sweep["front"][1:], "back": [".h."] + sweep["back"][1:], "top": None, "left": ["."] + sweep["left"][1:], "right": ["."] + sweep["right"][1:]}
        for s in (1, -1): hang(a, HD, (-.5 * s, 32.4, -4.25), 3, 6, 1, sweep, -5, 0, 47 * s, 4)
    def locks_front():                                          # in front of the shoulders, to the chest; the left one is longer
        for s, l in ((1, 5), (-1, 7)): wave(a, np.array((-4.7 * s, 30.4, -3.4)), [(2, 7, 2, -4, 9 * s), (2, 6, 2, -4, -16 * s), (2, l, 2, 8, 12 * s)], 20)
    def locks_side():                                           # wide curls that float out over the shoulders: the card's outline
        for s in (1, -1): wave(a, np.array((-4.2 * s, 31.0, 1.8)), [(4, 7, 4, 4, 34 * s), (4, 8, 3, 9, -12 * s), (3, 8, 3, 10, 36 * s)], 20)
    def fall():                                                 # the long back, to the hips
        p = hang(a, HD, (0, 32.0, 4.0), 9, 11, 3, strand(9, 11, 3), 6, 0, 0, 7)
        for s in (1, -1): wave(a, p + (-2.3 * s, 6.5, .9), [(5, 9, 2, 12, 13 * s), (4, 8, 2, 4, -15 * s), (3, 7, 2, 13, 21 * s)], 26 + s)
    def crown():                                                # a thin gold ring behind the head, the upper half of it, with seven cut crystal petals, long and short by turns
        c = np.array((0., 29.0, 5.2)); r = 7.6
        for k in range(-2, 3): a.box(HD, [-2.5, c[1] + r, 4.7], [5, 1, 1], {f: ["ggggg"] if f in ("front", "back", "top", "bottom") else ["g"] for f in SIDES + ("top", "bottom")}, 0, [0, 0, 36 * k], list(c), seed=2, mirror=False)
        for k in range(-3, 4):
            n = 6 if k % 2 == 0 else 4; a.box(HD, [-1.5, c[1] + r + .4, 4.7], [3, n, 1], petal(3, n), .15, [0, 0, 28 * k], list(c), seed=3, mirror=False)
    def gem(): a.box(HD, [-.5, 28.7, -5.0], [1, 2, 1], {f: ["W", "a"] for f in SIDES} | {"top": ["g"], "bottom": ["g"]}, .1, seed=1, mirror=False)
    def earrings():
        for s in (1, -1): hang(a, HD, (-4.7 * s, 26.4, -1.6), 1, 3, 1, {f: ["g", "G", "c"] for f in SIDES} | {"bottom": ["c"]}, 0, 0, 4 * s, 2)
    def wing(s):                                                # a tall arch: up from the shoulder blade, over the head's height, and long feathers that hang down from it
        def go():
            sw = math.radians(28); O, U, N = np.array((-math.cos(sw), 0, math.sin(sw))), np.array((0, 1., 0)), np.array((math.sin(sw), 0, math.cos(sw))); P = lambda x, y, n=0.: np.array((-1.8, 19.5, 3.6)) + O * x + U * y + N * n
            def bone(p, q, w, d, seed): v = (q[0] - p[0], q[1] - p[1]); h = round(math.hypot(*v)) + 1; R = lambda n: ["".join("w" if (x + y * 2) % 4 == 0 else "f" for x in range(n)) for y in range(h)]; aim(a, B, P(*p), O * v[0] + U * v[1], N, w, h, d, {"front": R(w), "back": R(w), "left": R(d), "right": R(d), "top": ["f" * w] * d, "bottom": ["f" * w] * d}, s, seed, 1)
            bone((0, 0), (7.0, 9.0), 3, 3, 4); bone((6.0, 8.4), (14.6, 11.6), 3, 2, 5)
            def plume(x, y, n, ang, w, h, seed, tip="t"): t = math.radians(ang); d = O * math.sin(t) - U * math.cos(t); aim(a, B, P(x, y, n), d, N * .94 + np.cross(d, N) * .34, w, h, 1, feather(w, h, tip), s, seed, 1)
            for i, (x, y, ang, h) in enumerate(((4.2, 6.6, 6, 13), (6.8, 8.9, 11, 16), (9.2, 10.2, 18, 19), (11.6, 11.2, 27, 20), (13.6, 12.0, 38, 18), (14.8, 12.6, 53, 14))): plume(x, y, -.2 * i, ang, 4, h, 11 + i)
            for i, (x, y, ang, h) in enumerate(((7.6, 10.6, 12, 9), (11.6, 12.3, 27, 9))): plume(x, y, -2.1, ang, 4, h, 21 + i, "w")
        return go
    for n, b, m in (("fringe", HD, fringe), ("locks_front", HD, locks_front), ("locks_side", HD, locks_side), ("hair_fall", HD, fall), ("crown", HD, crown), ("brow_gem", HD, gem), ("earrings", HD, earrings), ("wing_r", B, wing(1)), ("wing_l", B, wing(-1))): grouped(a, "parts", b, n, m)
    a.save(out(ID + "_parts"), kit=True); return a

def dress():
    a = Armour({**MATS, **EXTRA}, 128); ring = lambda w, d, rows: {"front": [r * w for r in rows], "back": [r * w for r in rows], "left": [r * d for r in rows], "right": [r * d for r in rows]}
    def bodice():
        a.box(B, [-2.5, 22.7, -2.5], [5, 2, 5], ring(5, 5, "gw"), -.05, seed=1)              # standing collar
        a.box(B, [-1.5, 19.7, -3.6], [3, 3, 1], {f: ["vWa", "WGW", "aWv"] if f in ("front", "back") else ["g"] * 3 for f in SIDES} | {"top": ["ggg"], "bottom": ["ggg"]}, .1, [0, 0, 45], [0, 21.2, -3.1], seed=2, mirror=False)
        a.box(B, [-4.5, 10.6, -2.5], [9, 2, 5], {**ring(9, 5, "gw"), "top": ["w" * 9] * 5}, .15, seed=3)
    def girdle():                                               # crystal star on the hip line, gold and crystal pendants under it
        a.box(B, [-1.5, 10.0, -4.1], [3, 3, 1], {f: ["vWa", "WGW", "aWv"] if f in ("front", "back") else ["g"] * 3 for f in SIDES} | {"top": ["ggg"], "bottom": ["ggg"]}, .25, [0, 0, 45], [0, 11.5, -3.6], seed=2, mirror=False)
        R = ["wgw", "wgw", "wcw", "ugu", "wgw", "gwg", "gcg", "wgw", ".g."]; hang(a, B, (0, 10.4, -3.75), 3, 9, 1, cloth(R), -9, 0, 0, 4, 1)
    def skirt():                                                # each half of the skirt swings with its leg, so no knee comes through; three layers that flare
        a.box(LG, [-4.9, .4, -2.9], [5, 11, 6], {"front": folds(5, 11, 1, 1), "back": folds(5, 11, 1, 2), "right": folds(6, 11, 1, 5), "left": folds(6, 11, 1, 5), "bottom": ["uuuuu"] * 6}, 0, seed=5)
        for x, w, h, rx, rz, z, sd in ((-2.5, 4, 11, -9, 4, -2.9, 6),): a.box(LG, [x - w / 2, 11.6 - h, z - .5], [w, h, 1], cloth(folds(w, h, 1, sd)), 0, [rx, 0, rz], [x, 11.6, z], seed=sd)
        a.box(LG, [-5.4, .6, -2.5], [1, 11, 6], {"right": folds(6, 11, 1, 3), "left": ["u" * 6] * 10 + ["g" * 6], "front": ["w"] * 10 + ["g"], "back": ["w"] * 10 + ["g"], "bottom": ["g"] * 6}, 0, [0, 0, 19], [-4.9, 11.6, 0], seed=7)
    def train():                                                # the long back of the dress, three falls
        hang(a, B, (0, 11.8, 2.9), 6, 13, 1, flipz(folds(6, 13, 1, 1)), 17, 0, 0, 5)
        for s in (1, -1): hang(a, B, (-3.6 * s, 11.7, 2.4), 5, 12, 1, flipz(folds(5, 12, 1, 4)), 13, 0, 13 * s, 8)
    def sleeves():                                              # gold band with a crystal leaf on the bare upper arm; a wide sleeve that hangs from it: behind the arm at rest, below it when the arm is lifted
        a.box(AR, [-7.5, 16.6, -2.5], [4, 3, 5], ring(4, 5, "gww") | {"right": ["ggggg", "wwGww", "wwaww"]}, .1, seed=6)
        a.box(AR, [-7.3, 12.8, .9], [3, 6, 5], {"front": ["www", "www", "wuw", "wuw", "wuw", "ggg"], "back": ["wuw"] * 5 + ["ggg"], "right": ["wwwuw", "wwuww", "wwuww", "wuwwu", "wuwww", "ggggg"], "left": ["wwwuw", "wwuww", "wwuww", "wuwwu", "wuwww", "ggggg"], "top": ["www"] * 5, "bottom": ["uuu"] * 5}, 0, [22, 0, 0], [-5.8, 18.5, 1.6], seed=7)
    def ribbon(s):                                              # long ribbons from the girdle that float out to the sides
        def go():
            R = lambda w, h, end: cloth(["wuw"[:w]] * (h - 3) + (["gg", "ww", "g."] if end else ["wuw"] * 3), "t")
            p = (-4.4 * s, 13.4, 1.8)                             # not mirrored: each side is caught by the air in its own way
            for w, h, rx, rz in ((3, 7, 30, 30), (3, 6, 22, 40), (2, 6, 14, 24)) if s > 0 else ((3, 6, 32, 34), (3, 7, 24, 44), (2, 5, 12, 26)): p = hang(a, B, p, w, h, 1, R(w, h, w == 2), rx, 0, rz * s, 3 + h, 1)
        return go
    for n, b, m in (("bodice", B, bodice), ("girdle", B, girdle), ("skirt_r", LG, skirt), ("train", B, train), ("sleeve_r", AR, sleeves), ("ribbon_r", B, ribbon(1)), ("ribbon_l", B, ribbon(-1))): grouped(a, "armour", b, n, m)
    a.save(out(ID + "_armour")); return a
def flipz(rows): c = cloth(rows); return {**c, "front": c["back"], "back": c["front"]}

def glow(stem):
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*hexrgb(c), 255) for c in EXTRA["G"][:3]}; n = (a[..., 3] > 0).sum(); keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png")); return 100 * keep.sum() / n

if __name__ == "__main__":
    skin(); p, d = parts(), dress(); n = [sum(map(len, a.cubes.values())) for a in (p, d)]; print("cubes", n, sum(n), {k: v["cubes"][1] - v["cubes"][0] + 1 for k, v in GROUPS.items()}); json.dump(GROUPS, open(out("moving_groups.json"), "w"), indent=1)
    print("lit texels %.1f%% / %.1f%%" % (glow(ID + "_parts"), glow(ID + "_armour"))); assert sum(n) <= 80
