"""Hearthguard Squire, new look (PREVIEW, not in the mod): skin, hair, armour, scarf-cape, glow masks, after.json and groups.txt.   python3 -B build_look.py   -> ../model/
Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench. The model faces -z, their right hand is -x, 1 texel = 1 unit.
The turned-cube helpers (strap, path, euler) are the ones of ../../hollow_star/source/build_look.py, read, not changed."""
import importlib.util, json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ART = os.path.join(HERE, "..", ".."); OUT = os.path.join(HERE, "..", "model")
sp = importlib.util.spec_from_file_location("hs", os.path.join(ART, "hollow_star", "source", "build_look.py")); hs = importlib.util.module_from_spec(sp); sp.loader.exec_module(hs); strap, path = hs.strap, hs.path
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

MATS = {"s": ["#6b3626", "#8c4c33", "#ad6642", "#c98055", "#e3a274"], "h": ["#1a1112", "#271a19", "#362522", "#4b352b", "#664a38"],
        "r": ["#54201e", "#6b2920", "#7f3326", "#8d3e2b", "#a14d34"], "q": ["#42171a"] * 2 + ["#54201e"] * 3, "c": ["#4a0f1a", "#6b1820", "#8c2628", "#a93a34", "#c65b4a"], "C": ["#350a15", "#4a0f1a", "#6b1820", "#8c2628", "#a93a34"],
        "m": ["#383743", "#55545f", "#787681", "#9f9ba0", "#cbc4c0"], "i": ["#66646e", "#85828a", "#a39ea1", "#bdb7b6", "#d9d1ca"], "n": ["#383743", "#474652", "#55545f", "#66646e", "#787681"], "d": ["#24222c", "#2f2d38", "#383743", "#474652", "#55545f"],
        "b": ["#1f1314", "#33201c", "#4e3227", "#6b4836", "#8c674c"], "k": ["#170f12", "#21161a", "#2d1f21", "#3b2a2a", "#4b3735"], "f": ["#8f7d78", "#b09f97", "#cdbeb3", "#e2d7cb", "#f5ede1"], "o": ["#86452a", "#a85a34", "#c8784a", "#dc9a5c", "#f6cf95"]}
P4 = lambda r: "|".join([r] * 4)
def quilt(w, h, m="r", s=0, pin=True):
    """the padded coat: a diamond grid of seams, a small pin where they cross"""
    return ["".join("i" if pin and (x + s) % 4 == 0 and y % 4 == 2 and (x + s) % 8 == y // 4 % 2 * 4 else "q" if (x + s + y) % 4 == 2 or (x + s - y) % 4 == 2 else m for x in range(w)) for y in range(h)]

def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#2b1511", "#8a4a22", "#1a1112", "#cbb8ab"); F = lambda x, y, c, **k: s.px("head", "front", x, y, c, **k)
    # shaved sides: two steps of stubble and one light stripe, the curls themselves are cubes; the hat layer holds hairline, brows and beard edge
    for f in ("right", "left", "front", "back", "top"):
        for x in range(8):
            for y in range(8): s.px("head", f, x, y, None, over=True)
    for x in range(8):
        for y in range(8):
            F(x, y, ("h", 1 + (x % 3 == 1)) if y == 0 else ("s", 1 if y == 1 else 2 if x in (0, 7) or y == 7 else 3)); s.px("head", "top", x, y, ("h", 1 + (x + y) % 2))
            for f in ("right", "left"):
                q = x if f == "right" else 7 - x                       # 0 = back of the head, 7 = next to the face
                s.px("head", f, x, y, ("h", 1) if y < 2 else ("h", 2) if y < 4 and q < 7 else ("s", 0) if y == 4 and q < 6 or y == 5 and q < 4 else ("s", 2 if q < 6 else 3))
                if y < 2 or y == 2 and q % 2: s.px("head", f, x, y, ("h", 2 if (x + y) % 3 else 3), over=True)
            s.px("head", "back", x, y, ("h", 1 + (x % 3 == 0 and y < 3)) if y < 4 else ("h", 2) if y < 6 else ("s", 1 if y == 6 else 2))
            if y < 3: s.px("head", "back", x, y, ("h", 2 if (x + y) % 3 else 3), over=True)
    for f, q in (("right", 5), ("right", 4), ("left", 2), ("left", 3)): s.px("head", f, q, 3, ("s", 1))                     # the stripe cut into the shaved side
    # the face, chosen from six painted versions: straight brows, a dark lash over the whole eye, white and warm brown iris below it, a one-sided smile, chin beard
    ink = {"H": "#362522", "h": "#1f1413", "d": "#24120f", "w": "#efe4d6", "b": "#a45a24", "m": "#5e2a22", "n": "#8a4a35", "r": "#bd6a48", "2": "#a05d3c", "3": "#ad6642", "4": "#bd7650", "5": "#cd8a60"}
    for y, r in enumerate(("HHHHHHHH", "34444443", "3hh44hh3", "24433442", "3dd44dd3", "3wb43bw3", "r4nmmn5r", "234hhH32")):
        for x, c in enumerate(r): F(x, y, ink[c])
    # padded brick-red coat under everything, leather trousers seat, quilted legs, boots
    Q = quilt(24, 12); s.strip("body", Q[:9] + [P4("bbbb").replace("|", "") + "b" * 8] + Q[10:], seed=5, folds=.1); s.cap("body", "top", ["cccccccc"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    s.strip("body", ["cccc|cccccccc|cccc|cccccccc"] + ["....|........|....|........"] * 9 + ["rqrq|rqrqrqrq|rqrq|rqrqrqrq", "qrqr|qrqrqrqr|qrqr|qrqrqrqr"], over=True, seed=9, lift=1)
    A = [P4(r[:4]) for r in quilt(4, 8, s=1, pin=False)]; s.strip("arm_r", A + [P4("bbbb")] * 2 + [P4("ssss")] * 2, seed=6, folds=.1); s.cap("arm_r", "top", ["rrrr"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    for a in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for x in range(4): s.px(a, f, x, 10, ("s", 3)); s.px(a, f, x, 11, ("s", 1 if x % 2 else 2))
    s.strip("arm_r", [P4("....")] * 9 + [P4("bbbb")] + [P4("....")] * 2, over=True, seed=8, lift=1)
    L = [P4(r[:4]) for r in quilt(4, 7, s=1, pin=False)]; s.strip("leg_r", L + [P4("bbbb")] * 4 + [P4("kkkk")], seed=7, folds=.15); s.cap("leg_r", "top", ["rrrr"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [P4("....")] * 5 + [P4("b..b"), P4("bbbb")] + [P4("....")] * 5, over=True, seed=12)
    s.save(os.path.join(OUT, "hearthguard.png"))

# ------------------------------------------------------------------ art
four = hs.sides
def curl(t=0):
    """a fat ringlet: two-tone rows that wind round it"""
    fn = lambda a, b: ["".join("l" if y == 0 or y == b - 1 and b > 2 else "H" if (x + y + t) % 4 == 1 else "h" for x in range(a)) for y in range(b)]; return lambda w, h, d: {**{f: fn(w, h) for f in ("front", "back")}, **{f: fn(d, h) for f in ("left", "right")}, "top": fn(w, d), "bottom": fn(w, d)}
MATS["H"] = MATS["h"][1:] + ["#7d5d45"]; MATS["l"] = ["#1a1112"] + MATS["h"][:4]; MATS["e"] = ["#8f7d78"] * 2 + MATS["f"][:3]
def knit(a, b, t=0, way=1): return ["".join("C" if (x + way * y + t) % 4 == 0 else "c" for x in range(a)) for y in range(b)]          # a twisted cord; the next roll twists the other way
def roll(w, h, d, way=1): return {"front": knit(w, h, 0, way), "back": knit(w, h, 1, way), "left": knit(d, h, 2, way), "right": knit(d, h, 1, way), "top": ["c" * w] * d, "bottom": ["C" * w] * d}
def fringe(rows, n=2): return rows[:-n] + ["".join(("c" if y == 0 else "C") if (x + (y == n - 1 and x % 4 == 0)) % 2 == 0 else "." for x in range(len(rows[0]))) for y in range(n)]
def scarf(w, h, d): return four(lambda a, b: knit(a, b), w, h, d, "c")
def scarf_end(w, h, d): return four(lambda a, b: fringe(knit(a, b), 3), w, h, d) | {"top": ["c" * w] * d}
def cape(w, h, d): return four(lambda a, b: ["".join("C" if x % 3 == 2 else "c" for x in range(a)) for _ in range(b)], w, h, d, "C")
def cape_end(w, h, d): return four(lambda a, b: fringe(["".join("C" if x % 3 == 2 or y == b - 5 else "c" for x in range(a)) for y in range(b)], 3), w, h, d) | {"top": ["c" * w] * d}
def plate(w, h, d, m="m", nail=True, low="n"):
    """iron: a pale upper edge, a dark lower edge, a nail in the corners of the wide faces"""
    def fn(a, b): R = [list(("i" if y == 0 else low if y == b - 1 else m) * a) for y in range(b)]; [R[b - 2].__setitem__(x, "i") for x in ((0, a - 1) if a > 3 else ()) if nail and b > 2]; return ["".join(r) for r in R]
    return four(fn, w, h, d, m)
def furs(w, h, d): fn = lambda a, b: ["".join("e" if (x * 2 + y * 3) % 5 == 0 else "f" for x in range(a)) for y in range(b)]; return four(fn, w, h, d) | {"top": ["f" * w] * d, "bottom": ["f" * w] * d}

G = {}
def group(a, file, name, bone, build): n = len(a.cubes[bone]); build(); G[name] = (file, Armour.KIT[bone] if file == "parts" else bone, n, len(a.cubes[bone]) - 1)

def parts():
    a = Armour(MATS); H = "armorHead"; one = lambda *k, **q: a.box(H, *k, mirror=False, **q); c = lambda p, s, r, t=0, seed=1, l=0: one([p[i] - s[i] / 2 for i in range(3)], s, curl(t)(*s), 0, r, p, seed=seed, lift=l)
    # curls, front to back: a loose fringe that ends above the brows, a thick crown, wisps in front of the temples
    for i, (p, s, r) in enumerate((((-3.1, 31.2, -4.4), (2, 4, 2), (-12, 14, 28)), ((-1.1, 32.2, -4.9), (3, 3, 2), (-22, 0, 14)), ((1.0, 31.5, -4.7), (2, 3, 2), (-8, 0, -20)), ((2.9, 31.7, -4.5), (3, 3, 2), (-14, 0, -32)), ((-4.3, 30.6, -3.6), (2, 4, 2), (0, 20, 12)), ((4.4, 30.2, -3.5), (2, 5, 2), (0, -20, -14)))): c(p, s, r, i, i + 2, 1)
    for i, (p, s, r) in enumerate((((-2.3, 32.8, -1.6), (4, 3, 5), (6, 12, 16)), ((2.2, 33.0, -1.7), (4, 3, 5), (4, -14, -14)), ((-2.0, 32.6, 2.2), (5, 3, 4), (-14, -10, 10)), ((2.4, 32.5, 2.1), (4, 3, 4), (-12, 16, -12)), ((0, 33.9, .2), (3, 2, 5), (-8, 24, 0)))): c(p, s, r, i, i + 8, i == 4)
    # the high bun: a red tie, a dark core and curls that spring out of it
    one([-1.5, 32.2, 3.9], [3, 3, 2], {f: ["ccc"] * 3 for f in ("front", "back")} | {f: ["cc"] * 3 for f in ("left", "right")} | {"top": ["ccc"] * 2, "bottom": ["ccc"] * 2}, .1, [-38, 0, 0], [0, 33.7, 4.6], seed=3)
    def bun():
        for i, (p, s, r) in enumerate((((0, 35.2, 6.2), (5, 5, 4), (-38, 0, 8)), ((-2.8, 36.0, 6.0), (3, 3, 3), (20, 30, 40)), ((2.8, 35.8, 6.6), (3, 3, 3), (-30, 20, 30)), ((.4, 37.8, 5.6), (3, 3, 3), (30, 40, 10)), ((-1.6, 34.2, 8.6), (3, 4, 2), (24, -14, 18)), ((2.0, 33.4, 8.2), (2, 4, 2), (30, 20, -22)))): c(p, s, r, i, i + 14, i in (1, 3))
    group(a, "parts", "bun", H, bun)
    group(a, "parts", "curls", H, lambda: [c(p, s, r, i, i + 22, 1) for i, (p, s, r) in enumerate((((-4.7, 28.6, -3.9), (1, 3, 1), (0, 0, 14)), ((5.0, 27.4, -3.8), (1, 4, 1), (0, 0, -10))))])
    one([-1, 23.1, -4.7], [2, 2, 1], {f: ["hh", "hh"] if f in ("front", "back") else ["h", "h"] for f in ("front", "back", "left", "right")} | {"top": ["hh"], "bottom": ["hh"]}, -.05, seed=4, lift=-1)                                      # chin beard
    a.save(os.path.join(OUT, "hearthguard_parts"), kit=True); return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # ---- breastplate, short above the padded belly, with a slanted leather strap and its buckle
    front = ["iiiiiiii", "mmmmmmmm", "mmmiimmm", "mmmmmmmm", "immmmmmi", ".dmmmmd.", "..dddd.."]; one(B, [-4, 16.4, -2], [8, 7, 4], {"front": front, "back": ["iiiiiiii"] + ["mmmmmmmm"] * 4 + ["immmmmmi", "dddddddd"], "left": ["iiii"] + ["mmmm"] * 4 + ["dddd", "...."], "right": ["iiii"] + ["mmmm"] * 4 + ["dddd", "...."], "top": ["mmmmmmmm"] * 4}, .7, seed=2)
    strap(a, B, (4.6, 22.6, -3.2), (-3.9, 16.6, -3.2), 2, 1, lambda w, h, d: four(lambda p, q: ["".join("i" if 5 <= y <= 7 and not (p == 2 and y == 6 and x == 0) else "b" for x in range(p)) for y in range(q)], w, h, d, "b"), seed=3, inflate=-.1, lift=1)
    # ---- a wide belt, a square buckle, the hanging end of the strap
    one(B, [-4, 11, -2], [8, 3, 4], {"front": ["bbbiiibb", "ibbikibb", "bbbiiibb"], "back": ["b" * 8, "bibbbbib", "b" * 8], "left": ["bbbb", "bibb", "bbbb"], "right": ["bbbb", "bbib", "bbbb"], "top": ["b" * 8] * 4, "bottom": ["b" * 8] * 4}, .75, seed=4)
    group(a, "armour", "strap", B, lambda: strap(a, B, (-1.9, 12.4, -3.5), (-2.3, 5.4, -4.3), 2, 1, lambda w, h, d: four(lambda p, q: ["ii"[:p]] + ["b" * p] * (q - 3) + ["i" * p, "b" + "." * (p - 1)], w, h, d, "b"), seed=6, lift=1))
    # ---- the tabard: brick red with an iron flame, iron nails along its slanted upper edge, a fringe
    tab = ["iiiii", "ccccc", "ccicc", "ciicc", "ciiic", "iioii", "iooii", "cioic", "CCCCC", "c.c.c", "C.C.C"]; group(a, "armour", "tabard", B, lambda: one(B, [-.7, 1.5, -3.7], [5, 11, 1], {"front": tab, "back": ["C" * 5] * 9 + ["C.C.C"] * 2, "left": ["C"] * 11, "right": ["C"] * 11, "top": ["C" * 5]}, 0, [-6, 0, 0], [1.8, 12.4, -3.4], seed=7, lift=1))
    # ---- the scarf: three thick rolls round the neck, below the chin, and one long end on the hammer side
    one(B, [-6, 20.6, -4], [12, 3, 8], roll(12, 3, 8), .15, [3, 0, -5], [0, 22, 0], seed=8); one(B, [-5.5, 22.4, -4], [11, 2, 8], roll(11, 2, 8, -1), .1, [5, 0, 6], [0, 23.4, 0], seed=9, lift=1)
    strap(a, B, (5.6, 22.4, -4.2), (-5.0, 19.8, -4.7), 3, 1, scarf, over=.3, seed=10, lift=1)
    group(a, "armour", "scarf", B, lambda: path(a, B, [(-3.4, 20.6, -4.6), (-3.9, 16.0, -5.0), (-4.9, 9.4, -5.6)], 4, 1, scarf, scarf_end, seed=11, lift=1))
    # ---- the scarf-cape: three falls in two lengths, blown to the hammer side
    F = [((3.2, 23.4, 4.9), (3.3, 14.0, 5.9), (2.4, 5.6, 7.4), 5), ((-.6, 23.7, 4.7), (-1.6, 13.4, 6.6), (-3.6, 4.6, 9.2), 6), ((-4.4, 23.4, 4.6), (-6.4, 14.0, 6.2), (-9.6, 6.6, 9.6), 5)]
    group(a, "armour", "cape", B, lambda: [strap(a, B, p, q, w, 1, cape, (0, 0, 1), over=1, seed=20 + i, lift=i % 2) for i, (p, q, _, w) in enumerate(F)])
    group(a, "armour", "cape_end", B, lambda: [strap(a, B, q, e, w, 1, cape_end, (0, 0, 1), over=.6, seed=24 + i, lift=i % 2) for i, (_, q, e, w) in enumerate(F)])
    # ---- arms: fur collar under a domed shoulder with a second plate below it, fur cuff, leather bracer with an iron splint
    for s, b in ((-1, RA), (1, LA)):
        X = lambda x, w: x if s > 0 else -x - w                     # x measured from the middle outwards
        one(b, [X(4.4, 5), 22.5, -3], [5, 3, 6], plate(5, 3, 6), .1, [0, 0, s * 9], [s * 4, 24.5, 0], seed=30); one(b, [X(4.7, 5), 19.4, -3], [5, 3, 6], plate(5, 3, 6), -.1, [0, 0, s * 5], [s * 4, 22, 0], seed=31)
        one(B, [X(3.9, 2), 23.5, -2.5], [2, 3, 5], furs(2, 3, 5), .2, [0, 0, s * -10], [s * 4, 24, 0], seed=32)            # the fur lining beside the neck: on the body, so a raised arm does not push it through the cape
        one(b, [X(4, 4), 13.6, -2], [4, 4, 4], four(lambda w, h: ["bbbb", "kkkk", "bbbb", "kkkk"], 4, 4, 4, "b"), .5, seed=33); one(b, [X(3.5, 5), 17.2, -2.5], [5, 2, 5], furs(5, 2, 5), .15, seed=34)
        one(b, [X(8.2, 1), 13.4, -1.5], [1, 5, 3], plate(1, 5, 3), .1, seed=35)
    # ---- hips and legs: two overlapping iron plates on each hip, nailed knee plates, heavy boots
    for s, b in ((-1, RL), (1, LL)):
        X = lambda x, w: x if s > 0 else -x - w
        one(b, [X(3.4, 1), 7.4, -2.5], [1, 5, 5], plate(1, 5, 5), .1, [0, 0, s * -17], [s * 3.8, 12.4, 0], seed=40); one(b, [X(3.5, 1), 4.6, -2], [1, 4, 4], plate(1, 4, 4), 0, [0, 0, s * -10], [s * 3.8, 12.4, 0], seed=41)
        one("armorRightBoot" if s < 0 else "armorLeftBoot", [X(0, 4), 0, -2], [4, 5, 4], four(lambda w, h: ["iiii", "mmmm", "dmmd", "bbbb", "kkkk"], 4, 5, 4) | {"bottom": ["kkkk"] * 4}, .45, seed=42)
    a.save(os.path.join(OUT, "hearthguard_armour")); return a

# ------------------------------------------------------------------ the hands: the fist (middle of the hand box) sits on mesh point 0 0 0; the numbers go into after.json in the form the baker reads
sys.path.insert(0, os.path.join(ART, "_tool"))
import preview as pv
V = pv.V
def held(hand, name, limb, tip, front, fist):
    """tip / front: where the weapon's +y and +z (shield) should look in the world while the limb rests -> tilt and twist; `at` makes up for the tool's own centring"""
    r = list(limb); r = [r[0], -r[1], -r[2]] if hand == "l" else r; R = pv.turn(r).T; t = pv.unit(R @ V(tip)); assert abs(t[0]) < .02, ("the tip leaves the plane of the arm", t); tilt = math.atan2(t[2], t[1]); up, edge = V(0, math.cos(tilt), math.sin(tilt)), V(0, -math.sin(tilt), math.cos(tilt)); side = np.cross(edge, up)
    M = lambda c: (lambda e: np.stack([-e, up, np.cross(-e, up)], 1))(edge * math.cos(c) + side * math.sin(c)); f = R @ V(front); c = max(np.radians(np.arange(-180, 180, .5)), key=lambda c: M(c)[:, 2] @ f)
    Q = np.concatenate([V([float(x) for x in v[2:22]]).reshape(4, 5)[:, :3] for v in (l.split() for l in open(os.path.join(HERE, "..", "weapon", name + ".txt"))) if v and v[0] == "q" and v[1] == "0"]); lo, n = Q[:, 1].min(), np.ptp(Q[:, 1]); near = Q[np.abs(Q[:, 1]) < .06 * n]
    mid = (near.min(0) + near.max(0)) / 2 if len(near) else V(0, 0, 0); at = V(fist) + M(c) @ V(mid[0], 0, mid[2]) / 2
    return {"hand": hand, "mesh": f"../weapon/{name}.txt", "tex": f"../weapon/{name}.png", "glow": f"../weapon/{name}_glow.png", "length": round(n / 32, 4), "grip": round(-lo / n, 5), "tilt": round(math.degrees(tilt), 2), "twist": round(math.degrees(c), 2), "at": [round(float(x), 3) for x in at]}
TILT = 66                                                    # degrees between arm and shaft
def after():
    pose = {"arm_r": [54, 14, -14], "arm_l": [80, 0, -25], "leg_r": [-4, 3, 0], "leg_l": [5, 3, 0]}; T = math.radians(TILT)       # the hammer stands ready beside the face: hand in front of the hip, shaft nearly upright and in the plane of the arm, clear of hair and shoulder; the shield arm is lifted, so its point ends well over the ground
    ham = held("r", "hearth_hammer", pose["arm_r"], pv.turn(pose["arm_r"]) @ V(0, math.cos(T), math.sin(T)), (1, 0, 0), (-6, 12.9, 0)); sh = held("l", "hearth_shield", pose["arm_l"], (0, 1, 0), (math.sin(math.radians(10)), 0, math.cos(math.radians(10))), (6, 12.9, 0))
    m = lambda n: {"geo": f"../model/hearthguard_{n}.geo.json", "tex": f"../model/hearthguard_{n}.png", "glow": f"../model/hearthguard_{n}_glow.png"}
    json.dump({"name": "AFTER (proposal): Hearthguard Squire with hearth shield and fire-hammer", "skin": "../model/hearthguard.png", "slim": False, "pose": pose, "pieces": [m("parts"), m("armour")], "weapons": [ham, sh]}, open(os.path.join(HERE, "after.json"), "w"), indent=1)
    json.dump({"name": "BEFORE: the shared SR tank skin the Hearthguard Squire wears today (the vanilla item in the hand is not drawn)", "skin": "assets:textures/entity/gacha/sr_3.png", "slim": False, "pose": {"arm_r": [54, 14, -14], "arm_l": [-6, 6, 0]}}, open(os.path.join(HERE, "before.json"), "w"), indent=1)

if __name__ == "__main__":
    skin(); n = [sum(map(len, x.cubes.values())) for x in (parts(), armour())]
    for f in ("parts", "armour"): Image.new("RGBA", (128, 128)).save(os.path.join(OUT, f"hearthguard_{f}_glow.png"))                 # an SR squire wears no light of their own: the masks are there and empty, the fire is in the shield
    after(); json.dump({k: dict(zip(("file", "bone", "first", "last"), v)) for k, v in G.items()}, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), G); assert sum(n) <= 55, "55 cubes are allowed"
