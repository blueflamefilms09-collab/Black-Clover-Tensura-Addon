"""Ember Archmage rework, PREVIEW ONLY: skin, rising hair, floating crown, fledgling, plume robe, glow masks.
Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback: not Blockbench, not Blender). Run: python3 -B build_look.py      writes ../model/."""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from heads import paint_head
from skin_kit import Skin, Armour, ramp, hexrgb
from skin_render import rot

EMBER = ["#c2431a", "#f0641e", "#ff9a2e", "#ffc648", "#ffeaa0"]
MATS = {"s": ["#7d4a33", "#9c6040", "#b97a50", "#cf9264", "#e2ad7e"], "h": ["#74141a", "#9a1f1c", "#c2321e", "#dc4a24", "#ee6a34"], "i": ["#b8361a", "#d64e1c", "#ee6c20", "#fb8a2c", "#ffa844"], "e": EMBER,
        "r": ramp("#a01c30", 1.15), "d": ramp("#5c1226", 1.1), "k": ramp("#2b1f2a", 1.2), "g": ramp("#d2a03e", 1.1), "m": ["#8c1418", "#d42a1c", "#ff5a28", "#ff9a48", "#ffe0a0"]}

def skin():
    s = Skin(MATS, slim=True)
    paint_head(s, "charlotte", "#b87414", "#ffd23c", "#3d1216", shadow="#c9b2a4")
    s.strip("body", ["ssss|ssssssss|ssss|ssssssss", "ssss|ssssssss|ssss|ssssssss", "kkkk|kksssskk|kkkk|kkssssks"[:-1] + "k", "kkkk|kkksskkk|kkkk|kkkkkkkk", "kkkk|rkkkkkkr|kkkk|kkkkkkkk", "rkkr|rrkkkkrr|rkkr|rrkkkkrr", "rkkr|rrkkkkrr|rkkr|rrkkkkrr", "rkkr|krrkkrrk|rkkr|krrkkrrk",
                      "gggg|gggggggg|gggg|gggggggg", "rrrr|rrrkkrrr|rrrr|rrrrrrrr", "rrrr|rrrkkrrr|rrrr|rrrrrrrr", "rrrr|rrrkkrrr|rrrr|rrrrrrrr"], seed=4)
    s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    N = "....|........|....|........"
    s.strip("body", ["....|.kkkkkk.|....|..kkkk..", "....|...gg...|....|........", "g..g|gg....gg|g..g|gg....gg", "....|.gg..gg.|....|........", "....|...gg...|....|...gg...", N, "....|...gg...|....|........", N, "....|..gggg..|....|........", N, N, N], over=True, seed=9, lift=1)
    s.px("body", "front", 3, 4, ("m", 3), over=True); s.px("body", "front", 4, 4, ("m", 2), over=True)
    s.strip("arm_r", ["ssss|sss|ssss|sss"] * 6 + ["kkkk|kkk|kkkk|kkk"] * 4 + ["ssss|sss|ssss|sss"] * 2, seed=5, folds=.18); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    A = "....|...|....|..."
    s.strip("arm_r", [A] * 3 + ["gggg|ggg|gggg|ggg", A, A, A, A, A, "gggg|ggg|gggg|ggg", A, A], over=True, seed=7, lift=0)
    # her right leg is bare through the slit of the robe: garter, gold sandal lacing. The left one is stockinged in black
    s.strip("leg_r", ["ssss|ssss|ssss|ssss"] * 11 + ["kkkk|kkkk|kkkk|kkkk"], seed=6, folds=.2, mirror=False); s.cap("leg_r", "top", ["ssss"] * 4, mirror=False); s.cap("leg_r", "bottom", ["kkkk"] * 4, mirror=False)
    L = "....|....|....|...."
    s.strip("leg_r", [L, L, L, "gggg|gggg|gggg|gggg", L, L, L, L, "...g|g...|...g|g...", "..g.|.gg.|..g.|.gg.", "gg..|...g|gg..|...g", "gggg|gggg|gggg|gggg"], over=True, seed=2, mirror=False); s.px("leg_r", "front", 1, 4, ("m", 3), over=True)
    s.strip("leg_l", ["kkkk|kkkk|kkkk|kkkk"] * 12, seed=8, mirror=False); s.cap("leg_l", "top", ["kkkk"] * 4, mirror=False); s.cap("leg_l", "bottom", ["kkkk"] * 4, mirror=False)
    s.strip("leg_l", [L] * 11 + [ "gggg|gggg|gggg|gggg"], over=True, seed=3, mirror=False)
    s.save(os.path.join(OUT, "ember_archmage.png"))

GROUPS = {}                                                   # name of a moving group -> bone and cube numbers; the geo loader drops unknown bones, so the groups live in a side file
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}
sides = lambda w, d, f: {"front": f(w), "back": f(w), "left": f(d), "right": f(d)}

def chain(a, bone, p, steps, up=True, seed=1):
    """boxes end to end, each with its own turn: hair that rises (up) or cloth that falls. steps: (w, h, d, [turn], art(w) -> rows, inflate)."""
    p = np.array(p, float)
    for i, (w, h, d, r, art, inf) in enumerate(steps):
        o = [round(float(v), 3) for v in (p[0] - w / 2, p[1] - (0 if up else h), p[2] - d / 2)]; f = sides(w, d, art); f["top"] = [art(w)[0] if "." not in art(w)[0] else "." * w] * d; f["bottom"] = [art(w)[-1]] * d
        a.box(bone, o, [w, h, d], f, inf, r, [round(float(v), 3) for v in p], seed=seed + i, mirror=False, lift=0); p = p + rot(r) @ np.array([0, (h if up else -h) * .9, 0])

def fill(h, plan):
    """rows from a colour plan, top to bottom: [(rows, letter)]; the last colour fills up."""
    q = "".join(c * n for n, c in plan); q = (q + q[-1] * h)[:h]; return lambda w: [c * w for c in q]
def flame(h, plan):
    """the same, cut to a tongue: the tip is one pixel, off the middle."""
    def art(w):
        R = fill(h, plan)(w)
        for y in range(min(w, h - 1)):
            n = min(w, 1 + y)
            if n < w: l = (w - n + 1) // 2; R[y] = "." * l + R[y][:n] + "." * (w - n - l)
        return R
    return art

def parts():
    a = Armour(MATS); H, B = "armorHead", "armorBody"; box = lambda *k, **q: a.box(*k, mirror=False, **q)
    lock = lambda w, h, d: {**sides(w, d, lambda n: [("h" * n)] * (h - 1) + ["h" * max(1, n - 1) + "." * (n - max(1, n - 1))]), "top": ["h" * w] * d}
    # fringe parted on her right, two uneven locks in front of the shoulders
    box(H, [-3.8, 30.0, -5.2], [3, 3, 1], lock(3, 3, 1), 0, [0, 0, 24], [-1.5, 33, -4.7], seed=2, lift=1)
    box(H, [-1.6, 29.8, -5.4], [3, 4, 1], lock(3, 4, 1), 0, [0, 0, -20], [-1.4, 33, -4.9], seed=3, lift=1)
    box(H, [1.4, 29.4, -5.2], [3, 4, 1], lock(3, 4, 1), 0, [0, 0, -36], [2, 33, -4.7], seed=4)
    group(a, "side_locks", H, lambda: (chain(a, H, (-4.9, 30.4, -3), [(1, 6, 3, [4, 0, 5], fill(6, [(6, "h")]), .05), (1, 5, 2, [-3, 0, -4], fill(5, [(3, "h"), (1, "i"), (1, "e")]), 0)], False, 5),
                                       chain(a, H, (4.9, 30.4, -2.8), [(1, 5, 2, [4, 0, -6], fill(5, [(5, "h")]), .05), (1, 4, 2, [-3, 0, 6], fill(4, [(3, "h"), (1, "i")]), 0)], False, 7)))
    # the hair rises: five streams leave the back of the head and burn upward to her left, like a fire in the wind
    A, C = fill(6, [(6, "h")]), fill(6, [(2, "i"), (4, "h")])
    T = lambda h: flame(h, [(1, "e"), (2, "i"), (9, "h")])
    S = [((2.6, 29.6, 4.0), [(4, 6, 3, [-58, 0, -30], A, .15), (4, 6, 3, [-26, 0, -40], C, 0), (3, 6, 2, [-6, 0, -14], T(6), 0)]),
         ((0.0, 31.0, 3.6), [(5, 6, 3, [-50, 0, -8], A, .15), (4, 7, 3, [-22, 0, -22], C, 0), (3, 7, 2, [-2, 0, 2], T(7), 0)]),
         ((-2.8, 30.2, 3.8), [(4, 6, 3, [-54, 0, 18], A, .15), (3, 6, 3, [-26, 0, 2], C, 0), (2, 5, 2, [-4, 0, 22], T(5), 0)]),
         ((2.6, 26.4, 4.2), [(4, 6, 2, [-78, 0, -30], A, .1), (3, 6, 2, [-48, 0, -44], C, 0), (2, 5, 1, [-16, 0, -24], T(5), 0)]),
         ((-1.6, 26.4, 4.2), [(5, 5, 2, [-84, 0, 6], A, .1), (4, 5, 2, [-58, 0, 0], C, 0), (2, 5, 1, [-24, 0, 14], T(5), 0)])]
    for i, (p, st) in enumerate(S): group(a, f"hair_{i + 1}", H, lambda: chain(a, H, p, [(w, len(art(1)) if False else h, d, r, (fill(h, [(h, "h")]) if art is A else fill(h, [(2, "i"), (h, "h")]) if art is C else art), inf) for w, h, d, r, art, inf in st], True, 11 + 3 * i))
    # the crown floats: a thin gold ring that touches nothing, seven tongues of fire standing on it, one gem over the brow
    ring = ["g" * 12] + ["g" + "." * 10 + "g"] * 10 + ["g" * 12]
    ring[0] = ring[-1] = ".gggggggggg."
    tilt, pv = [-9, 0, 0], [0, 34, 0]
    def crown():
        box(H, [-6, 34, -6.2], [12, 1, 12], {**sides(12, 12, lambda n: ["g" * n]), "top": ring, "bottom": ring}, 0, tilt, pv, seed=30, lift=1)
        for x, z, h, w in ((0, -5.7, 4, 3), (-4.4, -4.8, 3, 2), (4.4, -4.8, 3, 2), (-5.5, 0, 5, 2), (5.5, 0, 5, 2)):
            art = flame(h, [(1, "e"), (1, "e"), (9, "i")]); R = rot(tilt); p = R @ (np.array([x, 35, z]) - pv) + pv; d = 1 if abs(z) > 3 else 2; w2 = w if d == 1 else 1
            box(H, [float(p[0]) - w2 / 2, float(p[1]), float(p[2]) - d / 2], [w2, h, d], {**sides(w2, d, art), }, .05, [-9 if z < -3 else 0, 0, 10 * (x > 1) - 10 * (x < -1)][:3], [float(v) for v in p], seed=31, lift=0)
    group(a, "crown", H, crown)
    # the fledgling phoenix, always at her left shoulder: it circles her
    c = np.array([12.5, 27.5, -1.5]); f = lambda o, s, art, r=None, pvt=None, inf=0, sd=40, l=0: box(B, [float(v) for v in c + o], s, art, inf, r, None if pvt is None else [float(v) for v in c + pvt], seed=sd, lift=l)
    feather = {"top": ["eii", "iih", "eii", "iih"], "bottom": ["eii", "iih", "eii", "iih"]}
    def bird():
        f([-1, -1, -1.5], [2, 2, 4], {"front": ["ii"] * 2, "back": ["hh"] * 2, "left": ["iihh", "iiih"], "right": ["iihh", "iiih"], "top": ["hh", "ih", "ii", "ii"], "bottom": ["ee"] * 4}, [-24, 0, 0], [0, 0, 0], .1)
        f([-1, .9, -3.4], [2, 2, 2], {"front": ["ii", "gg"], "left": ["mi", "ii"], "right": ["im", "ii"], "top": ["hh"] * 2, "back": ["hh"] * 2, "bottom": ["ii"] * 2}, None, None, .05, 41, 1)
        f([-.5, 1.0, -4.6], [1, 1, 2], "g", None, None, -.1, 42, 1); f([-.5, 2.6, -3], [1, 3, 2], {"left": ["e.", "ie", "hi"], "right": [".e", "ei", "ih"], "back": ["e", "i", "h"], "front": ["e", "i", "h"]}, [-30, 0, 0], [0, 3, -2], 0, 43)
        for sg in (1, -1):
            w = lambda n, tip: {k: [("." if tip and y in (0, 3) else "e") + "i" * (n - 2) + "h" if sg < 0 else "h" + "i" * (n - 2) + ("." if tip and y in (0, 3) else "e") for y in range(4)] for k in ("top", "bottom")} | {"front": ["g" * n]}
            f([.9 if sg > 0 else -4.9, .2, -1.6], [4, 1, 4], w(4, 0), [0, 0, 38 * -sg], [sg, .5, 0], 0, 44); f([4 if sg > 0 else -9, 2.7, -1.2], [5, 1, 4], w(5, 1), [0, 14 * sg, 12 * -sg], [4 * sg, 3, 0], 0, 45)
        for x, r in ((-1.2, [26, 0, 12]), (.2, [40, 0, -10])): f([x, -8.6, 1.6], [1, 8, 1], sides(1, 1, fill(8, [(3, "h"), (3, "i"), (1, "g"), (1, "e")])), r, [x, -.4, 2], 0, 46)
    group(a, "fledgling", B, bird)
    a.save(os.path.join(OUT, "ember_archmage_parts"), kit=True)
    for g in GROUPS.values(): g.update(file="ember_archmage_parts", bone=Armour.KIT[g["bone"]])
    return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # high collar: three plates that stand off the neck, gold edge, black outside, crimson inside
    one(B, [-4.5, 21.6, 3.0], [9, 7, 1], {"front": ["ggggggggg", "grrrgrrrg", "grrrrrrrg", "drrrrrrrd", ".drrrrrd.", "..ddddd..", "..ddddd.."], "back": ["ggggggggg", "gkkkgkkkg", "gkkgmgkkg", "kkkkgkkkk", ".kkkkkkk.", "..kkkkk..", "..kkkkk.."], "left": ["g"] * 7, "right": ["g"] * 7, "top": ["g" * 9]}, 0, [-16, 0, 0], [0, 22, 3], seed=3)
    for sg in (1, -1):
        out, inn = ["ggggg", "gkkkk", ".gkkk", "..gkk", "..kkk"], ["ggggg", "grrrr", ".grrr", "..grr", "..ddd"]; fl = lambda R: [q[::-1] for q in R]
        one(B, [4.6 if sg > 0 else -5.6, 22.2, -1.6], [1, 5, 5], {("left" if sg > 0 else "right"): out if sg > 0 else fl(out), ("right" if sg > 0 else "left"): fl(inn) if sg > 0 else inn, "front": [".", ".", ".", ".", "."], "back": ["g"] * 5, "top": ["g"] * 5}, 0, [0, 0, -18 * sg], [5 * sg, 22, 0], seed=4)
    # bodice shell over the bust and a wide girdle with the caldera gem
    one(B, [-4, 17.2, -3], [8, 4, 2], {"front": ["g......g", "kgg..ggk", "kkkggkkk", ".kkkkkk."], "left": ["gg", "kk", "kk", ".."], "right": ["gg", "kk", "kk", ".."], "bottom": ["kkkkkkkk"] * 2}, .05, seed=5, lift=1)
    one(B, [-4.5, 11.6, -2.5], [9, 3, 5], {"front": ["ggg...ggg", "kkkg.gkkk", "kkkkkkkkk"], "back": ["ggggggggg", "kkkkkkkkk", "kkkkkkkkk"], "left": ["ggggg", "kkkkk", "kkkkk"], "right": ["ggggg", "kkkkk", "kkkkk"]}, .15, seed=6)
    one(B, [-1.5, 11.4, -3.6], [3, 4, 1], {"front": [".g.", "gmg", "gmg", ".g."], "top": [".g."], "left": [".", "g", "g", "."], "right": [".", "g", "g", "."]}, .1, seed=7, lift=1)
    # loin cloth in front: black, gold flame embroidery, ember hem
    group(a, "loin", B, lambda: one(B, [-1.5, 1.2, -3.2], [3, 11, 1], {"front": ["kkk", "kkk", "kkk", "kgk", "gkg", "kgk", "kkk", "kkk", "ggg", ".gg", ".e."], "back": ["ddd"] * 9 + [".dd", ".e."], "left": ["k"] * 9 + [".", "."], "right": ["k"] * 9 + [".", "."]}, 0, [-6, 0, 0], [0, 12, -2.7], seed=8))
    # the train: seven long plumes of cloth, in two lengths each, spread like the tail of a bird
    def plume(w, h1, h2, m, edge="g"):
        up = lambda n: [m * n] * h1
        def low(n):
            R = [(edge + m * (n - 2) + edge) if n > 2 else m * n for _ in range(h2)]
            if n > 2:
                k = n // 2; R[h2 - 5] = edge + m * (k - 1) + "g" + m * (n - k - 2) + edge; R[h2 - 4] = edge + ("gmg" if n > 4 else "m") .center(n - 2, m) + edge if n > 4 else "gmg".center(n, edge)[:n]
                R[h2 - 2] = "." + "i" * (n - 2) + "."; R[h2 - 1] = "." * k + "e" + "." * (n - k - 1)
            return R
        return up, low
    def train():
        for i, (x, w, h1, h2, m, r1, r2) in enumerate(((0, 6, 9, 9, "r", [16, 0, 0], [30, 0, 0]), (-3.2, 5, 9, 8, "d", [20, 0, 16], [34, 0, 24]), (3.2, 5, 9, 9, "d", [20, 0, -16], [36, 0, -26]), (4.6, 5, 8, 8, "r", [12, -30, -30], [18, -30, -42]), (-4.4, 4, 8, 7, "r", [12, 30, 26], [18, 30, 38]))):
            up, low = plume(w, h1, h2, m); group(a, f"plume_{i + 1}", B, lambda: chain(a, B, (x, 13.4, 2.9 - .35 * abs(x) * (i > 2)), [(w, h1, 1, r1, up, .02 * i), (w, h2, 1, r2, low, .02 * i)], False, 20 + 2 * i))
    train()
    # gold chains with a drop gem across the bare leg
    group(a, "chains", B, lambda: (one(B, [-5.2, 6.4, -3.1], [1, 7, 1], sides(1, 1, lambda n: ["g", "g", ".", "g", "g", "g", "m"]), -.1, [0, 0, 14], [-3, 12.6, -2.6], seed=33), one(B, [-3.4, 7.6, -3.3], [1, 5, 1], sides(1, 1, lambda n: ["g", ".", "g", "g", "m"]), -.1, [0, 0, 26], [-2, 12.4, -2.8], seed=34)))
    # shoulders stand clear of the bare skin: black plates with a gold lip; the left one carries three feather blades, the right one a single one
    cap = lambda n: ["k" * n, "k" * n, "g" * n]
    a.box(RA, [-8.4, 22.0, -2.5], [5, 3, 5], {"front": cap(5), "back": cap(5), "right": cap(5), "top": ["ggggg", "gkkkk", "gkgkk", "gkkkk", "ggggg"]}, .15, [0, 0, 14], [-5, 24, 0], seed=2, lift=1)
    a.box(RA, [-8.2, 20.0, -2.5], [4, 3, 5], {"front": ["rrrr", "rrrr", "dddd"], "back": ["rrrr", "rrrr", "dddd"], "right": ["rrrrr", "rrrrr", "ddddd"]}, 0, [0, 0, 8], [-5, 24, 0], seed=3)
    blade = lambda h: {**sides(1, 2, lambda n: flame(h, [(2, "g"), (9, "k")])(n)), "top": ["g"] * 2}
    one(RA, [-8.8, 24.4, -1], [1, 4, 2], blade(4), 0, [0, 0, 30], [-8.3, 24.4, 0], seed=4)
    for z, h, r in ((-2.4, 4, 24), (-.6, 6, 32), (1.4, 5, 40)): one(LA, [7.6, 24.2, z], [1, h, 2], blade(h), 0, [6 * z, 0, -r], [8, 24.2, z + 1], seed=5)
    # detached bell sleeves: narrow at the elbow, wide at the wrist, black lined, and a long tail of cloth that hangs from the back of the arm
    bell = lambda n: ["g" * n] + ["r" * n] * 2 + ["g" * n, "e" * n][:1]
    hem = lambda n: ["r" if i % 3 else "g" for i in range(n)]
    a.box(RA, [-7.5, 16.4, -2.5], [4, 3, 5], {**sides(4, 5, lambda n: ["k" * n, "r" * n, "r" * n])}, .05, seed=9)
    a.box(RA, [-8.2, 12.6, -2.8], [5, 4, 6], {**sides(5, 6, lambda n: ["r" * n, "r" * n, "".join(hem(n)), "g" * n]), "top": ["rrrrr"] * 6, "bottom": ["ddddd"] * 2 + ["d...d"] * 3 + ["ddddd"]}, .1, [0, 0, 5], [-5.5, 17, 0], seed=10)
    fr = {"front": ["dddd"] * 8 + [".dd.", ".i.."], "back": ["rrrr", "rrrr", "rrrr", "rggr", "rrrr", "rrrr", "rggr", "gggg", ".ii.", ".e.."], "left": ["r"] * 8 + [".", "."], "right": ["r"] * 8 + [".", "."]}
    n0 = len(a.cubes[RA]); a.box(RA, [-7.7, 6.6, 2.6], [4, 10, 1], fr, 0, [14, 0, 4], [-5.5, 16, 2.6], seed=11); GROUPS["sleeve_tails"] = {"bone": "armorRightArm+armorLeftArm", "cubes": [n0, n0]}
    # her left leg walks inside the robe: a wide panel in front and at the side; her right leg stays free
    one(LL, [-.3, 1.6, -3.2], [5, 11, 6], {"front": ["grrrr"] * 5 + ["grrrr", "ggrrr", "grgrr", "gggrr", "ggggg", ".i.ii"], "left": ["rrrrrr"] * 9 + ["gggggg", "i.ii.i"], "back": ["rrrrr"] * 9 + ["ggggg", ".i.i."], "right": ["dddddd"] * 9 + ["gggggg", "......"]}, .1, [0, 0, -7], [2, 12, 0], seed=15)
    a.save(os.path.join(OUT, "ember_archmage_armour")); [g.setdefault("file", "ember_archmage_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    """the light: ember pixels, and the hot steps of the gems. Everything else stays lit by the world."""
    hot = {hexrgb(c) for c in EMBER[1:] + MATS["m"][2:]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "ember_archmage_parts"), glow(q, "ember_archmage_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", [f"{a}/{b}" for a, b in g]); assert sum(n) <= 80, "UR limit is 80 cubes"
