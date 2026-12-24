"""PREVIEW, script-made (fallback of rules 14 / 15: skin_kit.py, not Blender, not Blockbench). Writes the Moonblade Dancer's skin, 3D pieces and glow mask next to this file.
  python3 -B make_look.py            the weapons are NOT made here: weapon_snapshot/, copied from ../weapons/moonblades_v2 (real Blender)"""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 5, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
import numpy as np
SKIN = ["#b98474", "#d9ab92", "#f0cdb4", "#f8dfcd", "#fff0e4"]      # his fair skin of today
M = {"s": SKIN, "h": ramp("#43345a", 1.35), "k": ramp("#a8263a", 1.2), "g": ramp("#c9ccdc", .9), "i": ramp("#3b3c8c", .7), "b": ramp("#3a72ae", 1.1), "e": ramp("#5a3a28", .9), "w": ramp("#cdc8e4", .75), "m": ramp("#8f94ab", 1.15), "n": ramp("#2b2745", 1.2), "o": ramp("#d2a544", 1.0), "q": ramp("#1e1a22", .9),
     "l": ["#8f7bd8", "#b19ff0", "#cabdfa", "#e2daff", "#f6f3ff"]}      # l = moonlight: the only material of the glow mask; b = the blue and e = the belt leather he wears today

def skin():
    s = Skin(M); paint_head(s, "asta", "#2c6cb4", "#6cbcf4", "#231934", "#b4aecb"); [s.px("head", "front", x, y, c) for x, y, c in ((1, 6, "#eea999"), (6, 6, "#eea999"), (3, 7, "#c9807c"), (4, 7, "#c9807c"))]      # his blue eyes, cheeks and mouth
    for y in (1, 2): [s.px("head", f, x, y, ("k", 2 if y == 2 else 3), o) for f in ("front", "left", "right", "back") for x in range(8) for o in (False, True)]      # the band: 2 px high, the fringe cubes fall over it
    r4 = lambda a, f, b=None: f"{a}|{f}|{a}|{b or a * 2}"; blank = r4("....", "........")
    # today's collar: blue jacket, white lapel, skin. It stays visible above the plate
    s.strip("body", [r4("bbbb", "bbwsswbb")] * 2 + [r4("bbbb", "bbbwwbbb")] + [r4("bbbb", "bbbbbbbb")] * 5 + [r4("eeee", "eeeooeee")] + [r4("iiii", "iiiiiiii")] * 2 + [r4("wwww", "wwwwwwww")], seed=3)
    s.cap("body", "top", ["bbbbbbbb"] * 3 + ["bbwsswbb"]); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    # over it: the silver strap with the red stud on his back, plate edges at the sides, the dark arming coat below the plate
    s.strip("body", [r4("....", "........", q) for q in ("kg......", "ngg.....")] + [r4(".nn.", "nnnnnnnn", q) for q in (".ngg....", "..ngg...", "...ngg..", "....ngg.")] + [r4("....", ".nnnnnn.", q) for q in (".....ngg", "......ng")] + [blank] * 4, over=True, seed=8, lift=1)
    a4 = lambda m: f"{m * 4}|{m * 4}|{m * 4}|{m * 4}"; no = "....|....|....|...."
    # arms: the even grey shoulder plates of today, white and grey bands, a dark bracer with ONE red wrap
    s.strip("arm_r", [a4("b")] * 6 + [a4("w"), a4("n"), a4("n"), a4("g"), a4("s"), a4("s")], seed=5); s.cap("arm_r", "top", ["gggg"] * 4, over=True); s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", [a4("g"), a4("m")] + [no] * 5 + [a4("n"), a4("k"), a4("g"), no, no], over=True, seed=7, lift=1)
    # legs: hakama, plain dark shin, one red cord, dark shoes with one gold clasp pixel
    s.strip("leg_r", [a4("i")] * 7 + [a4("n")] * 3 + [a4("q")] * 2, seed=6, folds=0); s.cap("leg_r", "top", ["iiii"] * 4); s.cap("leg_r", "bottom", ["qqqq"] * 4)
    s.strip("leg_r", [no] * 7 + [no, no, no, "qqqq|qqqq|qqqq|qqqq", no], over=True, seed=2, folds=0, lift=1); [s.px(p, "front", x, 10, ("o", 3), True) for p, x in (("leg_r", 1), ("leg_l", 2))]
    for p in ("leg_r", "leg_l"):      # one thin cord round the shin, a slanted ring: it drops one pixel on the front and climbs back on the back. Even dark red, no check pattern
        for f, ys in (("front", (8, 8, 8, 9)), ("left", (9,) * 4), ("back", (9, 9, 9, 8)), ("right", (8,) * 4)):
            for x, y in enumerate(ys): s.px(p, f if p == "leg_r" else {"left": "right", "right": "left"}.get(f, f), x if p == "leg_r" else 3 - x, y, ("k", 1), True)
    s.save(os.path.join(D, "moonblade.png"))

class Parts(Armour):
    """skin_kit.Armour plus bones that move. sway_* is the name the avatars already use (client/avatarpath/AvatarWardrobe)."""
    MOVE = {"sway_hair": ("x_head", (0, 32.5, 3.5)), "sway_ribbon": ("x_head", (2.8, 29.8, 4.4)), "sway_coat": ("x_body", (0, 13.5, 0)), "sway_charm": ("x_body", (5.2, 13.6, -3.2))}
    ROOT = {"x_head": (0, 24, 0), "x_body": (0, 24, 0)}
    PIV = {**Armour.PIV, **{k: (None, v) for k, v in ROOT.items()}, **{k: v for k, v in MOVE.items()}}
    def hang(self, bone, at, segs, art, bend=0, side=0, seed=1, tip=False):
        """a chain of boxes. segs = (width, length, depth, back): back = degrees away from hanging straight down (90 = straight back, 150 = up). Each starts where the last one ends."""
        x, y, z = at
        for k, (w, l, d, a) in enumerate(segs):
            A = art[k] if isinstance(art, list) else art; tilt = side + bend * k
            self.box(bone, [x - w / 2, y - l, z - d / 2], [w, l, d], A, .03 * (len(segs) - k), [a, 0, tilt], [x, y, z], seed=seed + k, mirror=False, lift=1 - (k == len(segs) - 1))
            n = (l - .5) * np.array([math.sin(math.radians(-tilt)) * 1, -math.cos(math.radians(tilt)) * math.cos(math.radians(a)), math.cos(math.radians(tilt)) * math.sin(math.radians(a))]); x, y, z = x + n[0], y + n[1], z + n[2]
    def write(self, name, bones):
        g = []
        for b in bones:
            par, pv = self.PIV[b] if b in self.MOVE else (None, self.PIV[b][1]); g.append({"name": b, **({"parent": par} if par else {}), "pivot": list(pv), "cubes": self.cubes[b]})
        have = {b["name"] for b in g}; g = [{"name": r, "pivot": list(p)} for r, p in self.ROOT.items() if r not in have and any(b.get("parent") == r for b in g)] + g
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": self.tex, "texture_height": self.tex, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": g}]}, open(os.path.join(D, name + ".geo.json"), "w"), indent=1)
        self.img.save(os.path.join(D, name + ".png")); a = np.asarray(self.img).copy(); lit = np.zeros(a.shape[:2], bool)
        for c in self.mats["l"]: lit |= (a[..., :3] == c).all(-1) & (a[..., 3] > 0)
        a[~lit] = 0; Image.fromarray(a).save(os.path.join(D, name + "_glow.png")); used = (np.asarray(self.img)[..., 3] > 0).sum(); print(name, sum(len(b.get("cubes", [])) for b in g), "cubes, glow", f"{lit.sum() / used:.1%} of the painted surface")

def turned(yaw, tilt):
    """the cube rotation that tilts a piece in its own plane first and then turns that plane by yaw (a cube's own order is the other way round)."""
    c, s_, C, S = math.cos(math.radians(yaw)), math.sin(math.radians(yaw)), math.cos(math.radians(-tilt)), math.sin(math.radians(-tilt)); R = np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]]) @ np.array([[C, -S, 0], [S, C, 0], [0, 0, 1]])
    return [round(math.degrees(v), 3) for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(-R[2, 0]), -math.atan2(R[1, 0], R[0, 0]))]

def arc(p, bone, c, r, size, yaw, open_, thin, seed, fat=0):
    """a raised crescent, open towards +x: three pieces on a circle round c, the outer two thinner."""
    w, h, d = size
    for k in (0, 1, -1): p.box(bone, [c[0] - r - w / 2, c[1] - h / 2, c[2] - d / 2], size, "l", -thin if k else fat, turned(yaw, k * open_), c, seed=seed, mirror=False)

def cloth(w, l, d, pale="l", hem=True):
    """a coat panel: indigo, ONE pale pixel along the outer edge (pale = "l" or "r" as seen on the front face), and at the end a gold line and a pale hem."""
    row = lambda m, e="w": (e if pale == "l" else m) + m * (w - 2) + (e if pale == "r" else m); f = [row("i")] * l
    if hem: f[-3:] = [row("i"), row("o"), "w" * w]
    side = ["i" * d] * (l - hem) + ["w" * d] * hem
    return {"front": f, "back": [q[::-1] for q in f], "right": side, "left": side, "top": ["i" * w] * d, "bottom": ["w" * w] * d}

def hair():
    p = Parts(M); H = "x_head"; t = lambda *a, **k: p.box(H, *a, mirror=False, **k)
    # a hair cap that leaves the painted red band free, and strands that fall over the band at different angles
    t([-4, 31.3, -4], [8, 1, 8], "h", .62, [-5, 0, 0], [0, 31.5, -4], seed=11, lift=1)
    t([-4.3, 27.4, -5.4], [2, 5, 1], "h", 0, [-7, 0, 15], [-3.2, 32, -4.6], seed=2, lift=1); t([-1.0, 28.7, -5.5], [1, 4, 1], "h", .1, [-9, 0, 12], [-.6, 32.4, -4.6], seed=5, lift=2); t([1.6, 28.6, -5.4], [2, 4, 1], "h", -.05, [-9, 0, -16], [2.4, 32.4, -4.6], seed=7, lift=1)
    # side locks, uneven
    t([-5.2, 23.4, -3.4], [1, 7, 2], "h", .1, [5, 0, 6], [-4.6, 30.4, -2.2], seed=14); t([4.2, 25.4, -3.2], [1, 5, 2], "h", .1, [4, 0, -8], [4.6, 30.4, -2], seed=15)
    # high tail, a little to his right: a red tie, then two strands that part and run out to 1 px
    p.box("sway_hair", [-1.6, 30.5, 4.3], [2, 2, 1], "k", .3, [15, 0, 0], [-.6, 33.4, 4.1], seed=3, mirror=False)
    p.hang("sway_hair", (-.8, 33, 4.8), [(4, 4, 3, 106), (3, 6, 2, 56), (1, 5, 1, 20)], "h", bend=3, side=9, seed=20)
    p.hang("sway_hair", (.4, 32.6, 4.8), [(2, 6, 2, 78), (1, 6, 1, 30)], "h", bend=-3, side=0, seed=30)
    # headband ends on the other side of the tail: a long one with a step in it, a short one
    p.hang("sway_ribbon", (2.6, 30.4, 4.4), [(2, 4, 1, 66), (1, 6, 1, 26)], "k", bend=8, side=-20, seed=40); p.hang("sway_ribbon", (3.3, 29.9, 4.4), [(1, 5, 1, 24)], "k", side=-8, seed=44)
    p.write("moonblade_parts", ["x_head", "sway_hair", "sway_ribbon"])

def armour():
    p = Parts(M); B = "armorBody"; t = lambda b, *a, **k: p.box(b, *a, mirror=False, **k)
    # breastplate: two halves that meet in a ridge and tuck in towards the waist; today's upright red tab sits on the ridge
    for s in (-1, 1):
        f = ["gggg", "mmmg", "mmmk", "mmmk", "mmmk", "nmmm", "nnmm"]; f = f if s < 0 else [q[::-1] for q in f]; t(B, [min(0, 4 * s), 15.2, -3.1], [4, 7, 1], {"front": f, "left": ["m"] * 7, "right": ["m"] * 7, "top": ["gggg"], "bottom": ["nnnn"]}, .06, [5, -11 * s, 0], [0, 22.2, -3.1], seed=3, lift=1)
    # the crescent: three raised pieces, thick in the middle, thin at the ends, with steel left free between it and the tab
    arc(p, B, (-.1, 18.7, -3.4), 2.4, (1, 3, 1), 9, 57, .14, 2, .08)
    # belt: today's brown leather with the gold buckle, the red cord under it; at his right hip two loops, a knot and two uneven ends
    t(B, [-4, 13.4, -2], [8, 2, 4], {f: [("eeeooeee" if w > 4 else "eeee"), "k" * w] for f, w in (("front", 8), ("back", 8), ("left", 4), ("right", 4))}, .75, seed=5)
    for x, a in ((-3.4, 24), (-1.4, -24)): t(B, [x - (2 if a > 0 else 0), 13.3, -3.6], [2, 1, 1], "k", .1, [0, 0, a], [x, 13.8, -3.1], seed=6)
    t(B, [-2.9, 10.2, -3.9], [1, 4, 1], {f: ["k", "k", "k", "o"] for f in ("front", "back", "left", "right")} | {"bottom": ["o"]}, -.12, [0, 0, 9], [-2.4, 13.8, -3.4], seed=7, lift=1); t(B, [-2.4, 11, -3.6], [1, 3, 1], "k", -.2, [0, 0, -20], [-2, 13.6, -3.1], seed=8)
    # split coat: every panel starts under the belt, two pieces per long back panel, narrower at the end; long on his left, short on his right
    p.hang("sway_coat", (-1.9, 14.2, 2.1), [(4, 5, 1, 9), (3, 5, 1, 20)], [cloth(4, 5, 1, "l", False), cloth(3, 5, 1, "l")], side=3, seed=50); p.hang("sway_coat", (1.8, 14.2, 2.2), [(4, 6, 1, 13), (3, 6, 1, 27)], [cloth(4, 6, 1, "r", False), cloth(3, 6, 1, "r")], side=-3, seed=52)
    for x, l, z, a in ((-4.3, 6, -2, 10), (4.3, 8, -1, -11)): t("sway_coat", [x - .5, 14 - l, z], [1, l, 4], {"right": cloth(4, l, 1, "r")["front"], "left": cloth(4, l, 1, "l")["front"], "front": ["w"] * l, "back": ["i"] * (l - 1) + ["w"], "bottom": ["w"] * 4}, 0, [0, 0, a], [x, 14, 0], seed=int(x + 60))
    t("armorRightLeg", [-3.4, 6, -3.2], [3, 8, 1], cloth(3, 8, 1, "r"), -.15, [-3, 0, 4], [-2, 14, -2.7], seed=70)      # the front strip lies on the thigh and goes with the leg
    # moon charm at his left hip, beside the leg: a thin cord that ends in the tassel, a lit crescent with an open middle, the dark half set back
    c, r = (6.4, 8.4, -3.4), [0, -28, 0]
    t("sway_charm", [5.9, 3.8, -3.6], [1, 10, 1], {f: ["k"] * 7 + ["o", "k", "k"] for f in ("front", "back", "left", "right")}, -.25, [0, 0, -15], c, seed=10, lift=1); t("sway_charm", [5.6, 7.4, -3.3], [2, 2, 1], "n", .15, r, c, seed=9)
    arc(p, "sway_charm", c, 1.5, (1, 2, 1), -28, 58, .1, 9, .05)
    # wide cuffs with a pale hem on both arms; today's even grey plates on both shoulders; on the right one a steel crescent that wraps its corner
    p.box("armorRightArm", [-8.5, 17, -2.5], [5, 4, 5], {f: ["bbbbb", "bbbbb", "bobob", "wwwww"] for f in ("front", "back", "left", "right")} | {"bottom": ["nnnnn"] * 5, "top": ["bbbbb"] * 5}, .1, [0, 0, 4], [-6, 21, 0], seed=12)
    p.box("armorRightArm", [-8, 22, -2], [4, 2, 4], {f: ["gggg", "mmmm"] for f in ("front", "back", "left", "right")} | {"top": ["gggg"] * 4, "bottom": ["nnnn"] * 4}, .5, seed=13, lift=0)
    R = "armorRightArm"; rim = lambda n: {"front": ["w" * n], "back": ["w" * n], "top": ["g" * n] * 5, "bottom": ["g" * n] * 5, "left": ["ggggg"], "right": ["ggggg"]}
    t(R, [-10, 24.3, -2.5], [3, 1, 5], rim(3), -.05, [0, 0, -45], [-8.5, 24.6, 0], seed=15)
    t(R, [-9.6, 19.9, -2.5], [1, 4, 5], {"front": ["w"] * 4, "back": ["w"] * 4, "right": ["mlllm", "llmmm", "llmmm", "mlllm"], "left": ["ggggg"] * 4, "bottom": ["g"] * 5, "top": ["g"] * 5}, 0, [0, 0, -2], [-8.9, 23, 0], seed=14)
    # hakama: full at the knee, today's second belt at its top and today's pale line as its hem
    p.box("armorRightLeg", [-4, 5.8, -2], [4, 5, 4], {f: ["eeee"] + ["iiii"] * 3 + ["wwww"] for f in ("front", "back", "left", "right")} | {"bottom": ["nnnn"] * 4}, .42, seed=15)
    p.write("moonblade_armour", ["armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "sway_coat", "sway_charm"])

def specs():
    # tilt 100, the lengths and the grips are worked out from models/item/w*_moonblade.json (0 -90 55, scale .85) and the meshes' own place and grip lines: the same turn and hand point for both hands, old and new
    W = "weapon_snapshot/"; sword = lambda hand, n, L, new, grip=.12: {"hand": hand, "mesh": (W if new else "assets:weapon_meshes/classic_follower/") + f"{n}_moonblade.txt", **{k: (W if new else "assets:textures/entity/weapon/classic_follower/") + f"{n}_moonblade{x}.png" for k, x in (("tex", ""), ("glow", "_glow"))}, "length": L, "grip": grip, "tilt": 100}
    pose = {"arm_r": [18, 30, 0], "arm_l": [-10, 22, 0], "leg_r": [-8, 3, 0], "leg_l": [10, 3, 0]}
    old = {"name": "BEFORE: the Moonblade Dancer of the mod, with his EARLIER swords (the mod already has the new ones)", "skin": "assets:textures/entity/gacha/moonblade_dancer.png", "pose": pose, "weapons": [sword("r", "waxing", 1.1, 0), sword("l", "waning", 1.1, 0)]}
    new = {"name": "AFTER: Moonblade Dancer (proposal; the swords are the approved ones)", "skin": "moonblade.png", "pose": pose, "pieces": [{"geo": f"moonblade_{k}.geo.json", "tex": f"moonblade_{k}.png", "glow": f"moonblade_{k}_glow.png"} for k in ("parts", "armour")], "weapons": [sword("r", "waxing", 1.25, 1, .124), sword("l", "waning", 1.11, 1, .14)]}
    for n, s in (("before", old), ("after", new)): json.dump(s, open(os.path.join(D, n + ".json"), "w"), indent=1)

if __name__ == "__main__": skin(); hair(); armour(); specs()
