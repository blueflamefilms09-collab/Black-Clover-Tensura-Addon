"""Ravenshot, new look (PREVIEW, not in the mod): skin, hair, cloak of raven feathers, the raven, clothes, glow masks, after.json. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/, after.json
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and raven_* are the moving groups (groups.txt). The turned-cube helpers (Kit, strap, strand, sheet, four) are Heavenpiercer's (read, not changed)."""
import importlib.util, json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ART = os.path.abspath(os.path.join(HERE, "..", ".."))
spec = importlib.util.spec_from_file_location("hp_look", os.path.join(ART, "heavenpiercer", "source", "build_look.py")); hp = importlib.util.module_from_spec(spec); spec.loader.exec_module(hp)
import numpy as np
from skin_kit import Skin
from heads import paint_head
strand, sheet, four, swap = hp.strand, hp.sheet, hp.four, hp.swap

AMETHYST = ["#9a50f0", "#b478ff", "#cc9cff", "#e4c8ff", "#fbf0ff"]                       # the one light on them: the cut stones and the raven's eye; the glow mask takes this row and nothing else
flat = lambda **k: {n: [c] * 5 for n, c in k.items()}
MATS = {"s": ["#a87c80", "#cda298", "#ecccbd", "#f6ddcf", "#fdf0e8"], "h": ["#110d19", "#1c1627", "#292036", "#3b2f50", "#54446e"], "k": ["#130f1b", "#1d1729", "#2b2239", "#3c3150", "#53456b"],
        "p": ["#2a113c", "#3e1a55", "#56296f", "#71398c", "#9156ae"], "g": ["#6b431a", "#a06f28", "#d8a648", "#f0cd74", "#fff0b4"], "c": AMETHYST,
        **flat(D="#14101d", M="#1f192c", L="#2e2640", S="#463a64", O="#6b5c94"),                       # hair: black with a violet shine
        **{str(i + 1): [c] * 5 for i, c in enumerate(("#100c18", "#191423", "#2a2239", "#362c4b", "#4d4072", "#7a66ab"))},   # raven feathers, dark to sheen
        **flat(a="#0f111b", b="#181d2e", d="#252d47", e="#38456c", f="#5a6ea2"),                              # the bird itself: blue-black like a real raven, so that it stands off the violet cloak and hair
        **flat(B="#6d6680", N="#a9a2ba", G="#d8a648", Y="#f0cd74", E=AMETHYST[1], W=AMETHYST[4])}
hp.MATS, hp.OUT, hp.LIGHT, hp.CRYSTAL = MATS, OUT, [], AMETHYST

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "shizu", "#5a2a9a", "#a566f0", "#1a1026", "#cfc4dc"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, o)
    face = ["hhhhhhhh", "hhhhhhhh", "hssssssh", "ssssssss", "ssssssss", "ssssssss", "ssssssss", "ssssssss"]                                  # parted on their right, swept to their left; the cube locks follow the same line
    for y, r in enumerate(face):
        for x, m in enumerate(r):
            F(x, y, None, True); 1 < y and y not in (3, 4, 5) and F(x, y, (m, (2 if y == 7 and x in (0, 7) else 3) if m == "s" else 1))
            if y in (3, 4, 5) and x in (0, 3, 4, 7): F(x, y, (m, 3))
    for x, y in ((3, 2), (4, 2), (5, 2), (6, 2)): F(x, y, ("s", 2))                                    # shadow of the fringe
    for a, b in ((1, 2), (6, 5)): F(a, 3, "#1a1026"); F(b, 3, "#3a2444"); F(a, 4, "#fbf6ff"); F(b, 4, "#5a2a9a"); F(a, 5, "#e8dcf0"); F(b, 5, "#b478ff")
    for x, c in ((3, "#b8707a"), (4, "#b8707a"), (5, "#dba9a2")): F(x, 6, c)            # a small knowing smile, up at one corner
    for x in range(8): F(x, 0, ("h", 2 + x % 2), True)
    # body: black leather bodice with a gold-edged neckline, a plum cloth wound round the waist
    body = ["kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkpp|pkkkkkkk|kkkk|kkkkkkkk", "kppp|pppkkkkk|kkkk|kkkkkkkk", "pppp|pppppkkk|kkkk|kkkkkkpp", "pppp|pppppppp|kkpp|pppppppp"] + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2
    s.strip("body", body, seed=11, folds=.18); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    for x, y in ((1, 2), (2, 2), (5, 2), (6, 2), (2, 3), (5, 3)): s.px("body", "front", x, y, ("k", 3))                      # light on the leather
    over = ["....|........|....|........"] * 2 + ["....|g......g|....|........", "....|.g....g.|....|........", "....|..g..g..|....|........", "....|...gg...|....|........"] + ["....|........|....|........"] * 6
    s.strip("body", over, over=True, seed=9, lift=0)
    # arms: the bow arm is bare above a black band, the other one wears a black sleeve under the cloak; half gloves on both hands
    S, K_ = "ssss|sss|ssss|sss", "kkkk|kkk|kkkk|kkk"
    s.strip("arm_r", [K_, K_] + [S] * 4 + [K_] * 5 + [S], seed=5, folds=.1, mirror=False); s.strip("arm_l", [K_] * 11 + [S], seed=6, folds=.2, mirror=False)
    for a in ("arm_r", "arm_l"): s.cap(a, "top", ["kkk"] * 4, mirror=False); s.cap(a, "bottom", ["sss"] * 4, mirror=False)
    N = "....|...|....|..."; s.strip("arm_r", [N, K_] + [N] * 10, over=True, seed=4, mirror=False)
    # legs: black trousers, a gold-buckled strap on the right thigh, tall boots
    L = "kkkk|kkkk|kkkk|kkkk"; P_ = "pppp|pppp|pppp|pppp"; s.strip("leg_r", [P_, P_] + [L] * 10, seed=7, folds=.15); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    M = "....|....|....|...."; T = "pppp|ppgp|pppp|pppp"; s.strip("leg_r", [M] * 3 + [T] + [M] * 8, over=True, seed=8, mirror=False, lift=1); s.strip("leg_r", [M] * 5 + ["k..k|k..k|k..k|kkkk"] + [M] * 6, over=True, seed=8, lift=1)
    s.save(os.path.join(OUT, "ravenshot.png"))

# ------------------------------------------------------------------ painters
def plumes(n=2, tone=0, flip=False, first=0):
    """one piece covered with real raven feathers, n side by side, in staggered rows that lie over each other like on a bird: each feather has a pale leading edge, a dark quill, a dark far edge and a leaf point with a violet shine.
    The lowest row ends in free points of different length. tone 0 lies underneath and is darkest"""
    e, v, d, tip = ("3112", "4213", "5314", "fbad")[tone]
    def fn(a, b):
        R = [["."] * a for _ in range(b)]; k = a / n; step = 4; rows = max(1, round(b / step))
        for i in range(rows):                                                            # from the lowest row up: the upper ones cover the lower ones
            end = b - i * step; off = (i + first) % 2 * k / 2
            for j in range(-1, n + 1):
                x0, x1 = round(j * k + off), round((j + 1) * k + off); w = x1 - x0; z = end - (2 * ((j + first) % 2) if i == 0 else 0)
                for x in range(w):
                    if not 0 <= x0 + x < a: continue
                    cut = 0 if w < 3 else {3: (1, 0, 1), 4: (2, 0, 0, 1)}[min(w, 4)][min(x, 3)]
                    for y in range(max(0, z - step - 3), z - cut):
                        c = e if x == 0 else d if x == w - 1 else v
                        if y == z - cut - 1 and x < w - 1: c = tip if x == w // 2 else e
                        R[y][x0 + x] = c
        for x in range(a): R[0][x] = d
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, dd: sheet(fn(w, h), dd, d)
def cloth(m, inn, miss, marks=(), trim="g"):
    """hanging cloth: hem of gold cut on the slant, a side edge of gold, marks = embroidery; the outside is the side strap() calls front"""
    def f(q, art):
        def g(a, b):
            R = [[q] * a for _ in range(b)]
            for c in range(a):
                e = b - 1 - miss[c % len(miss)]; R[e][c] = trim
                for y in range(e + 1, b): R[y][c] = "."
            for x, y in marks if art else ():
                if x < a and y < b and R[y][x] == q: R[y][x] = "g"
            return ["".join(r) for r in R]
        return g
    return lambda w, h, d: {"front": f(m, True)(w, h), "back": [r[::-1] for r in f(inn, False)(w, h)], "left": [(m if y < h - miss[(w - 1) % len(miss)] else ".") * d for y in range(h)], "right": [(m if y < h - miss[0] else ".") * d for y in range(h)], "top": [m * w] * d}

def parts():
    HP = (0, 24, 0); a = hp.Kit({"x_head": (None, HP, ""), "sway_hair": ("x_head", (0, 31, 4), ""), "sway_locks": ("x_head", (0, 31, -3), ""), "sway_wisps": ("x_head", (4.6, 29, 1), ""), "sway_earring": ("x_head", (-4.5, 26, -.4), ""),
        "x_body": (None, HP, ""), "sway_cloak_low": ("x_body", (0, 16, 4), ""), "sway_cloak_mid": ("x_body", (0, 20.5, 3.6), ""), "sway_cloak_top": ("x_body", (0, 24.5, 3), ""), "sway_ruff": ("x_body", (4, 24.6, -2.8), ""),
        "raven": ("x_body", (9.1, 23.6, .2), ""), "raven_skull": ("raven", (11.2, 30, -1.5), ""), "raven_wing_r": ("raven", (9.2, 29.6, -2.9), ""), "raven_wing_l": ("raven", (12, 29.6, 1), ""), "raven_tail": ("raven", (7, 25.6, 1.8), ""),
        "x_arm_r": (None, (-5, 21.5, 0), ""), "sway_pinion_r": ("x_arm_r", (-5, 24.5, 0), ""), "x_arm_l": (None, (5, 21.5, 0), ""), "sway_pinion_low": ("x_arm_l", (6, 21, 0), ""), "sway_pinion_top": ("x_arm_l", (5, 25, 0), "")}); H = "x_head"
    # ---- hair: parted on their right, falling to both sides from the parting; the fringe is swept across the brow to their left and past the eye, chin-long all round, the ends turn out in the wind
    for i, (p, q, t, c, s) in enumerate((((-2.0, 33.0, -4.3), (1.4, 30.2, -5.2), "light", 2, 1), ((-.9, 33.2, -4.2), (3.6, 29.8, -5.0), "mid", 2, 0), ((.6, 33.0, -4.0), (5.3, 28.0, -4.8), "light", 3, 1), ((-2.2, 33.0, -4.2), (-3.9, 30.4, -4.9), "mid", 2, 0), ((-3.0, 32.7, -3.9), (-5.0, 27.2, -4.5), "light", 2, 0))): a.strap(H, p, q, 2, 1, strand(t, bool(s), c, q[0] < 0), (.12 * q[0], .2, -1), seed=2 + i)
    a.strap("sway_locks", (4.6, 31.6, -3.0), (5.4, 24.2, -4.0), 2, 1, strand("mid", False, 3, False), (.8, 0, -1), seed=8); a.strap("sway_locks", (-4.5, 31.4, -3.0), (-5.1, 25.4, -4.0), 2, 1, strand("mid", False, 2, True), (-.8, 0, -1), seed=9)
    for s in (-1, 1):
        for z in (-2.3, 2.3): a.strap(H, (-1.9 + .1 * s, 33.4, z), (4.7 * s, 31.3, z * 1.12), 5, 1, strand("light" if z * s < 0 else "mid", True, 0, z > 0), (.35 * s, 1, .06 * z), seed=10)
    for i, (p, q, t) in enumerate((((4.7, 31.9, -.9), (5.5, 25.0, -1.0), "light"), ((4.6, 31.9, 2.5), (6.0, 24.8, 3.4), "mid"), ((-4.6, 31.9, .8), (-5.4, 25.4, .8), "light"), ((-4.5, 31.9, 3.2), (-5.9, 25.0, 4.2), "mid"))): a.strap("sway_hair", p, q, 4, 1, strand(t, i % 2 == 0, 3, i in (0, 3)), (p[0], 0, .1 * i), seed=14 + i)
    for i, (x, q, t) in enumerate(((-3.2, (-4.0, 25.4, 6.4), "mid"), (-1.0, (-1.3, 26.0, 5.9), "light"), (1.1, (1.5, 25.0, 6.4), "mid"), (3.2, (4.3, 25.6, 6.6), "light"))): a.strap("sway_hair", (x, 32.4, 4.2), q, 3, 1, strand(t, t == "light", 3, x < 0), (x * .1, 0, 1), seed=18 + i)
    for i, (p, q, t) in enumerate((((5.2, 27.2, 1.8), (7.4, 25.2, 4.0), "light"), ((3.4, 27.4, 5.4), (6.0, 25.6, 8.4), "light"))): a.strap("sway_wisps", p, q, 2, 1, strand(t, False, 2, True), (0, .6, 1), seed=23 + i)
    a.one("sway_earring", [-5.4, 22.4, -3.3], [1, 4, 1], four(lambda w, h: ["g", "g", "Y", "G"], 1, 4, 1, "g"), -.1, seed=27)
    # ---- the cloak: three rows of real feathers down the back, two rows over their left arm, a short row on the bow arm, one long edge down the chest under the brooch
    for x, x2, y2, z2 in ((0, 0, 1.6, 8.2), (-4.8, -7.4, 3.0, 7.0), (4.8, 7.8, 2.2, 7.0)): a.strap("sway_cloak_low", (x, 16.4, 4.0 - abs(x) * .1), (x2, y2, z2), 7, 1, plumes(2, 0, x < 0, 0), (x * .03, 0, 1), seed=30)
    for x in (-3.2, 3.2): a.strap("sway_cloak_mid", (x, 20.6, 4.1), (x * 1.5, 8.6, 6.8), 7, 1, plumes(2, 1, x < 0, 1), (x * .05, 0, 1), seed=33)
    for x in (0, -4.8, 4.8): a.strap("sway_cloak_top", (x, 24.8, 3.2 - abs(x) * .08), (x * 1.35, 15.4 + abs(x) * .1, 6.0 - abs(x) * .1), 7, 1, plumes(2, 2, x < 0, 0), (x * .06, .1, 1), seed=36)
    a.strap("sway_ruff", (3.4, 24.9, -2.7), (4.9, 14.0, -3.9), 5, 1, plumes(2, 1, True, 1), (.15, 0, -1), seed=40)
    for p, q, n, w in (((5.8, 21.4, -2.8), (7.0, 13.8, -4.4), (.2, 0, -1), 5), ((7.4, 22.4, 0), (10.6, 13.6, 0), (1, .3, 0), 6), ((5.8, 21.4, 2.8), (7.0, 13.4, 4.6), (.2, 0, 1), 5)): a.strap("sway_pinion_low", p, q, w, 1, plumes(2, 0, n[2] > 0, 0), n, seed=42)
    for p, q, n, w in (((4.7, 25.0, -2.0), (9.4, 18.8, -4.6), (.5, .5, -1), 5), ((4.6, 25.4, .2), (12.0, 19.8, .4), (.7, 1, 0), 6), ((4.7, 25.0, 2.2), (9.6, 18.6, 5.0), (.5, .5, 1), 5)): a.strap("sway_pinion_top", p, q, w, 1, plumes(2, 2, n[2] > 0, 0), n, seed=46)
    for z, z2, q in ((-1.2, -.6, 21.4), (1.7, 1.0, 20.6)): a.strap("sway_pinion_r", (-4.4, 25.2, z), (-9.4, q - 2.4, z * 1.9), 5, 1, plumes(2, 2 if z < 0 else 1, z > 0, 0), (-.8, 1, z2 * .6), seed=50)
    # ---- the raven on their left shoulder: one real little bird that sits, chest up, wings folded over the tail
    R, f = "raven", np.array((.80, 0, -.60)); L = np.array((.60, 0, .80)); at = lambda u, y, l=0: tuple(np.array((9.1, y - 2.4, .2)) + f * u + L * l)                       # f = where the bird looks (forward and out, so that it shows its side to whoever stands before them), L = its left
    a.strap(R, at(1.9, 32.6), at(-2.0, 27.4), 4, 4, lambda w, h, d: four(lambda q, b: ["dedd", "dbdd", "bdbd", "dbdb", "bbdb", "babb", "abab", "aaaa"][:b], w, h, d, "b"), tuple(f), seed=54, over=0)
    a.strap("raven_skull", at(2.9, 35.2), at(2.9, 32.2), 3, 3, lambda w, h, d: {"front": ["ded", "bdb", "bdb"], "back": ["bdb", "bab", "bab"], "left": ["fee", "Ede", "bbd"], "right": ["eef", "edE", "dbb"], "top": ["ded", "efe", "ded"], "bottom": ["aaa"] * 3}, tuple(f), over=0, seed=55, inflate=.15)
    a.strap("raven_skull", at(5.5, 34.2), at(5.5, 32.2), 1, 2, lambda w, h, d: {"left": ["NN", "BB"], "right": ["NN", "BB"], "front": ["N", "B"], "top": ["N"] * 2, "bottom": ["B"] * 2}, tuple(f), over=0, seed=56, inflate=.1)
    a.strap("raven_skull", at(7.0, 33.9), at(7.0, 32.9), 1, 2, lambda w, h, d: four(lambda q, b: ["N" * q], w, h, d, "B"), tuple(f), over=0, seed=56, inflate=-.15)                              # the hooked tip of the beak
    for s, b in ((-1, "raven_wing_r"), (1, "raven_wing_l")): a.strap(b, at(1.9, 32.4, 2.4 * s), at(-5.2, 26.4, 1.7 * s), 5, 1, plumes(2, 3, s < 0), tuple(L * s + (0, .12, 0)), seed=57)
    a.strap("raven_tail", at(-2.6, 28.2), at(-7.0, 24.0), 3, 1, plumes(1, 3), tuple(-f + (0, .9, 0)), seed=59)
    a.strap(R, at(.2, 28.0), at(.2, 25.0), 3, 1, lambda w, h, d: {"front": ["B.B"] * h, "back": ["B.B"] * h, "left": ["B"] * h, "right": ["B"] * h}, tuple(f), over=0, seed=60)
    return a.save("ravenshot_parts")

def armour():
    B = (0, 24, 0); a = hp.Kit({"armorBody": (None, B, ""), "sway_chain": ("armorBody", (4.2, 19.6, -4.6), ""), "sway_gem": ("armorBody", (-1.4, 11.4, -3.6), ""), "sway_skirt_front": ("armorBody", (0, 11.6, -2.8), ""), "sway_skirt_side": ("armorBody", (0, 11.6, 0), ""),
        "armorRightArm": (None, (-5, 21.5, 0), ""), "armorLeftArm": (None, (5, 21.5, 0), ""), "armorRightBoot": (None, (-2, 12, 0), ""), "armorLeftBoot": (None, (2, 12, 0), "")}); T = "armorBody"
    band = lambda w, h: ["g" * w, "kkggkk" if w == 6 else "k" * w, "kkggkk" if w == 6 else "k" * w]
    a.one(T, [-3, 22.4, -2.5], [6, 3, 5], four(band, 6, 3, 5), .15, seed=3)                                                      # the high collar
    for z, r_, art in ((-4.9, 0, ["GgG", "ggg", "GgG"]), (-5.4, 45, ["gYg", "YEY", "gYg"])): a.one(T, [3.1, 19.1, z], [3, 3, 1], {f: art for f in ("front", "back")} | {f: ["g"] * 3 for f in ("left", "right")} | {f: ["ggg"] for f in ("top", "bottom")}, .1, [0, 0, r_], [4.6, 20.6, z + .5], seed=5)     # the star brooch with its amethyst that holds the cloak
    a.strap("sway_chain", (4.0, 18.4, -4.6), (1.2, 13.4, -4.2), 1, 1, lambda w, h, d: four(lambda q, b: ["g" if y % 2 else "k" for y in range(b - 1)] + ["Y"], 1, h, 1, "g"), inflate=-.15, seed=7)
    buckle = lambda x: lambda w, h: (["k" * x + "ggg" + "k" * (w - x - 3), "kgkgkgkg"[:x] + "gkg" + "k" * (w - x - 3), "k" * x + "ggg" + "k" * (w - x - 3)] if w == 8 else ["kkkk", "kgkg", "kkkk"])[:h]
    a.one(T, [-4, 12.4, -2], [8, 2, 4], four(lambda w, h: ["kkkggkkk", "kkkggkkk"] if w == 8 else ["kkkk"] * 2, 8, 2, 4), .45, seed=9); a.one(T, [-4, 9.8, -2], [8, 3, 4], four(buckle(4), 8, 3, 4, "k"), .75, [0, 0, 7], [0, 11, 0], seed=10)
    a.one("sway_gem", [-3.0, 5.4, -4.7], [3, 5, 1], {f: [".g.", "gEg", "EWE", "gEg", ".g."] for f in ("front", "back")} | {f: [".", "g", "E", "g", "."] for f in ("left", "right")} | {f: ["..."] for f in ("top", "bottom")}, 0, seed=11)      # the long amethyst drop that hangs from the belt
    # ---- the skirt: a long embroidered plum front on their left, a short one on their right that leaves the strapped thigh free, sides and a train
    star = ((2, 2), (1, 3), (3, 3), (2, 4))
    a.strap("sway_skirt_front", (2.1, 11.8, -2.9), (3.0, 1.8, -4.4), 5, 1, cloth("p", "k", [3, 2, 1, 0, 1], star), (.05, 0, -1), seed=14)
    a.strap("sway_skirt_front", (-2.5, 11.8, -2.9), (-3.8, 5.6, -4.0), 4, 1, cloth("p", "k", [0, 1, 2, 3]), (-.1, 0, -1), seed=15)
    a.strap("sway_skirt_side", (4.4, 11.8, 0), (6.2, 2.4, .4), 5, 1, cloth("k", "p", [1, 0, 0, 1, 2]), (1, 0, 0), seed=16)
    a.strap("sway_skirt_side", (-4.4, 11.8, .4), (-6.0, 3.4, 1.0), 5, 1, cloth("p", "k", [2, 1, 0, 0, 1]), (-1, 0, 0), seed=17)
    # ---- the quiver at their left hip: black leather, gold rim and foot, arrows with raven feathers
    q0, q1 = np.array((6.4, 11.4, -3.4)), np.array((8.4, 3.4, .8)); a.strap(T, q0, q1, 3, 3, lambda w, h, d: four(lambda q, b: ["ggg", "ppp", "pgp"] + ["ppp"] * (b - 5) + ["ggg", "kkk"], w, h, d, "2"), (1, .0, 0), seed=20)
    top = q0 + (q0 - q1) / np.linalg.norm(q1 - q0) * 3.6
    a.strap(T, top, q0, 3, 3, lambda w, h, d: four(lambda q, b: (["6.6", "656", "5.5", "G.G"] + ["G.G"] * b)[:b], w, h, d), (1, 0, 0), over=0, seed=21, inflate=-.2)
    # ---- bracers wound with gold like the card's, boots with a pointed gold top
    wind = lambda w, h: [r[:w] for r in ("gggg", "kkkk", "kggk", "kkkk", "kkkk")]
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        a.one(b, [-7 if s < 0 else 4, 14, -2], [3, 5, 4], four(wind, 3, 5, 4), .42, seed=24)
        c = "armorRightBoot" if s < 0 else "armorLeftBoot"; a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 7, 4], four(lambda w, h: ["gggg", "kkkk", "kkkk", "kkkk", "kkkk", "kkkk", "kkkk"], 4, 7, 4) | {"front": ["gggg", "kkkk", "kkkk", "kkkk", "gggg", "kkkk", "pppp"], "bottom": ["kkkk"] * 4}, .4, seed=26)
    return a.save("ravenshot_armour")

# ------------------------------------------------------------------ after.json: the bow upright, the middle of its grip in the middle of the fist
def after(pose=((54, 0, -24), (-4, 8, 0)), away=(-.96, 0, .12), length=1.75):
    sys.path.insert(0, os.path.join(ART, "_tool")); import preview as P
    V = P.V; R = P.turn(pose[0]); x, up = P.unit(away), V(0, 1, 0); tip, e = R.T @ up, -(R.T @ x); assert abs(tip[0]) < 1e-6      # the shared tool can only tilt a weapon forward: with no outward angle the bow stands truly upright
    tilt = math.atan2(tip[2], tip[1]); edge = V(0, -math.sin(tilt), math.cos(tilt)); twist = math.atan2(e @ np.cross(edge, tip), e @ edge); M = np.stack([-e, tip, np.cross(-e, tip)], 1)
    q = [(int(v[1]), V([float(n) for n in v[2:22]]).reshape(4, 5)[:, :3]) for v in (l.split() for l in open(os.path.join(HERE, "..", "weapon", "twin_omen.txt"))) if v and v[0] == "q"]; pt = np.concatenate([p for l, p in q if l < 3]); lo, hi = pt[:, 1].min(), pt[:, 1].max(); near = pt[np.abs(pt[:, 1] - (lo + hi) / 2) < .06 * (hi - lo)]
    c = V((near[:, 0].min() + near[:, 0].max()) / 2, (lo + hi) / 2, (near[:, 2].min() + near[:, 2].max()) / 2); k = length * 16 / (hi - lo); at = V(-5.5, 13, 0) + M @ c * k
    ys = np.concatenate([p[:, 1] for l, p in q if l < 2]); long = length / (hi - lo) * (ys.max() - ys.min()); W = "../weapon/twin_omen"
    piece = lambda n: {"geo": f"../model/ravenshot_{n}.geo.json", "tex": f"../model/ravenshot_{n}.png", "glow": f"../model/ravenshot_{n}_glow.png"}
    json.dump({"name": "Ravenshot AFTER (proposal)", "skin": "../model/ravenshot.png", "slim": True, "pose": {"arm_r": list(pose[0]), "arm_l": list(pose[1])}, "pieces": [piece("parts"), piece("armour")],
               "weapons": [{"hand": "r", "mesh": W + ".txt", "tex": W + ".png", "glow": W + "_glow.png", "length": length, "grip": .5, "tilt": round(math.degrees(tilt), 3), "twist": round(math.degrees(twist), 3), "at": [round(v, 3) for v in at]}],
               "bow": {"mesh": W, "length": round(long, 4), "away": list(away), "up": [0, 1, 0]}}, open(os.path.join(HERE, "after.json"), "w"), indent=1)

if __name__ == "__main__":
    skin(); p = parts(); q = armour(); after(); n = p[0] + q[0]; print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {(p[1] + q[1]) / (p[2] + q[2]):.1%}"); assert n <= 65 and (p[1] + q[1]) / (p[2] + q[2]) < .05
