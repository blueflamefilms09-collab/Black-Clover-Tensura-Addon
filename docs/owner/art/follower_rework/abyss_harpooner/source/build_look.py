"""Abyss Harpooner, new look (PREVIEW, not in the mod): skin, beard, beast hood, bone shoulder, coat, chain, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. The helpers for turned cubes are the Heavenpiercer's (../../heavenpiercer/source/build_look.py, read, not changed). Bones sway_* move (groups.txt)."""
import importlib.util, json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ID = "abyss_harpooner"
_s = importlib.util.spec_from_file_location("kit", os.path.join(HERE, "..", "..", "heavenpiercer", "source", "build_look.py")); K = importlib.util.module_from_spec(_s); _s.loader.exec_module(K)
from skin_kit import Skin
from heads import paint_head
GLOW = ["#2fa592", "#4fd0b4", "#86ecd0", "#c4fbe8", "#f3fff8"]                                    # the light of the deep: the glow mask takes these colours and nothing else
MATS = {"s": ["#3f221a", "#5a3220", "#77452b", "#925b38", "#ab7248"], "h": ["#110c10", "#1c1418", "#2a1f22", "#3c2d2c", "#57423a"], "t": ["#102a2d", "#193d3f", "#255554", "#35726b", "#52948a"],
        "b": ["#1c1111", "#2e1b17", "#45291f", "#5f3a29", "#7c5137"], "n": ["#6d5b4e", "#9b8872", "#c8b799", "#e5d8bc", "#f8f0dc"], "o": ["#4a2c14", "#7c4c1c", "#b0742a", "#d9a344", "#f5d583"],
        "i": ["#28221f", "#443a35", "#67594e", "#91816f", "#c2b19a"], "r": ["#574a3e", "#7a6a57", "#9f8c72", "#c0ae90", "#d9caad"], "w": ["#0c1213", "#141d1f", "#1e2b2c", "#2b3b3a", "#3d504c"], "c": GLOW,
        **{l: [c] * 5 for l, c in {"D": "#150f13", "M": "#241a1d", "L": "#372927", "S": "#503c34", "O": "#6f5545",                          # hair, flat: no shading noise
                                   "1": GLOW[0], "2": GLOW[1], "3": GLOW[2], "4": GLOW[3], "5": GLOW[4], "e": "#a9a88e", "f": "#7f8a78", "k": "#0a0c0e",      # e, f = the salt-pale torn hem
                                   "I": "#4a413c", "J": "#857564", "N": "#6a4e33", "P": "#3f8f88", "Q": "#9ad0c0", "6": "#7d6b5a", "7": "#ab987e", "8": "#d3c4a6", "9": "#eadfc6", "0": "#fbf5e4"}.items()}}                                    # bone, flat
K.MATS, K.OUT, K.LIGHT, K.CRYSTAL = MATS, OUT, [], GLOW
four, sheet, strand = K.four, K.sheet, K.strand
class Kit(K.Kit):
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        super().strap(bone, p, q, w, d, art, (front[0], front[1], front[2] or .04), over, **k)                # a cube that faces exactly sideways has no clean three angles (gimbal lock): it looks 2 degrees past it

def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#a8620c", "#ffc83c", "#110c10", "#c9b7ae"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):
        for x in range(8):
            F(x, y, ("h", 2 - (x + y) % 2) if y < 2 else ("s", 3 if x in (0, 7) else 4)); s.px("head", "front", x, y, None, over=True)
    for f in ("right", "left", "back"):
        for x in range(8):
            for y in range(8): s.px("head", f, x, y, (("DMLMDMLM")[x], 2)); s.px("head", f, x, y, ("LMLMLMLM"[x], 2) if x % 2 == 0 and y < 7 else None, over=True)            # locks that stand off, under the hood
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMDMLMD"[x], 2)); s.px("head", "top", x, y, None, over=True)
    B, W, G = "#110c10", "#fbeed2", "#f0b43c"                                                             # a stern brow, white, pale gold
    for (x, y), c in {(0, 3): ("s", 2), (1, 3): B, (2, 3): B, (3, 3): ("s", 3), (0, 4): ("s", 2), (1, 4): W, (2, 4): G, (3, 4): ("s", 4), (1, 5): ("s", 3), (2, 5): ("s", 4), (3, 5): ("s", 4), (0, 5): ("s", 2), (0, 6): ("h", 1), (1, 6): ("h", 2), (2, 6): ("h", 1), (3, 6): ("h", 2), (0, 7): ("h", 0), (1, 7): ("h", 1), (2, 7): ("h", 2), (3, 7): ("s", 1)}.items(): F(x, y, c); F(7 - x, y, c)
    F(6, 5, "#d9b090"); F(6, 3, "#d9b090"); s.px("head", "front", 2, 1, ("h", 3), over=True); s.px("head", "front", 5, 1, ("h", 3), over=True); s.px("head", "front", 1, 0, ("h", 3), over=True); s.px("head", "front", 6, 0, ("h", 3), over=True)      # the scar through their left eye; two loose hairs
    J = "bbbb|bbbbbbbb|bbbb|bbbbbbbb"; T = "tttt|tttttttt|tttt|tttttttt"; s.strip("body", [T] * 2 + [J] * 7 + ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] + [J] * 2, seed=11, folds=.18); s.cap("body", "top", ["tttttttt"] * 4); s.cap("body", "bottom", ["bbbbbbbb"] * 4)
    for y in range(3, 9): s.px("body", "front", 3 + y % 2, y, ("r", 2))                                      # the lacing of the jerkin
    N = "....|........|....|........"; s.strip("body", [N] * 5 + ["wwww|ww....ww|wwww|wwwwwwww"] + [N] * 6, over=True, seed=9)
    S, R, Q = "ssss|ssss|ssss|ssss", "rrrr|rrrr|rrrr|rrrr", "bbbb|bbbb|bbbb|bbbb"
    s.strip("arm_r", [Q] * 3 + [S] * 4 + [R, Q, R] + [S] * 2, seed=5, folds=.1); s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    for a in ("arm_r", "arm_l"):
        for x, y in ((1, 4), (2, 5), (2, 4)): s.px(a, "front", x, y, ("s", 4)) if (x, y) != (2, 4) else s.px(a, "front", x, y, "#c79a78")
    A = "....|....|....|...."; s.strip("arm_r", [A] * 7 + [R, "r..r|r..r|r..r|r..r", R] + [A] * 2, over=True, seed=4, lift=1)
    s.strip("leg_r", ["wwww|wwww|wwww|wwww"] * 6 + [R] + [Q] * 5, seed=6, folds=.2); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    s.strip("leg_r", [A] * 4 + ["bbbb|bbbb|bbbb|bbbb", "b..b|bbbb|b..b|bbbb"] + [A] * 6, over=True, seed=12); s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ surfaces
def bone(cut=0, ring=(), flip=False, rope=False, crack=()):
    """a horn or tusk: pale on the lit edge, brown in the shade, dark growth rings; cut = ends in a point, that many pixels long"""
    def fn(a, b):
        R = [["9" if x == 0 else "7" if x == a - 1 else "8" if x > a - 3 else "9" for x in range(a)] for _ in range(b)]
        for y in ring:
            if y < b: R[y] = ["6" if c == "7" else "7" for c in R[y]]
        if rope: R[0], R[2] = ["N"] * a, ["N"] * a
        for x, y in crack:
            if x < a and y < b: R[y][x] = "6"
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "7")
def torn(m, inn, miss, eyelets=(), hem="e", seam=()):
    """a strip of wet hide: a salt-pale torn hem, brass eyelets; inn = the lining (front face)"""
    def fn(q, out):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for c in range(a):
                e = b - 1 - miss[c % len(miss)]; R[e][c] = hem if out else "f"
                for y in range(e + 1, b): R[y][c] = "."
            for x, y in eyelets if out else ():
                if x < a and y < b and R[y][x] == q: R[y][x] = "o"
            for x in seam if out else ():
                for y in range(1, b, 2):
                    if R[y][x] == q: R[y][x] = "w"
            return ["".join(r) for r in R]
        return f
    def art(w, h, d):
        o, i = fn(m, True)(w, h), fn(inn, False)(w, h); side = lambda k: [(m if o[y][k] != "." else ".") * d for y in range(h)]
        return {"back": o, "front": [r[::-1] for r in i], "right": side(-1), "left": side(0), "top": [m * w] * d}
    return art
def out(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))          # the outer side looks along `front`
def web(miss, flip):
    """a swimming fin: pale rays, dark wet skin between them, torn at the end"""
    def fn(w, h, d):
        R = [["." if y >= h - miss[x] else "7" if x % 2 == 0 and y < 2 else "8" if x % 2 == 0 else "2" if y == h - miss[x] - 1 else "P" if y > h // 2 else "t" for x in range(w)] for y in range(h)]
        return sheet(["".join(r[::-1] if flip else r) for r in R], d, "t")
    return fn
def chain(w, h, d): return sheet([("JJI", "J.I", "J.I", "JII", ".o.", ".o.")[y % 6] for y in range(h)]  , d, "I")
def braid(bead, tip=0):
    """a plait: two strands over each other; bead = the row where a brass sleeve sits"""
    def fn(q, b):
        R = [("LMDM"[(y // 1) % 4] + "MLMD"[(y + 1) % 4] + "D")[:q] for y in range(b)]
        for i, l in ((0, "o"), (1, "o")):
            if bead is not None and bead + i < b: R[bead + i] = ("o" * q)
        return R[:b - tip] + ["." * (q - 1) + "D" if q > 1 else "D"] * tip
    return lambda w, h, d: four(fn, w, h, d, "D")

def parts():
    HP, B, H = (0, 24, 0), "x_body", "x_head"
    a = Kit({H: (None, HP, ""), "sway_lure": (H, (0, 35, -1), ""), "sway_lure_tip": ("sway_lure", (-5.6, 40.4, -8.8), ""), "sway_beard": (H, (0, 25, -4.5), ""), "sway_braid_r": (H, (-3.6, 25, -4.4), ""), "sway_braid_l": (H, (3.6, 25, -4.4), "")})
    # ---- the hood: the hide of a deep-sea beast. Two slopes that meet in a ridge, cheeks, neck flap, and its upper jaw as the brim
    for s in (-1, 1):
        a.strap(H, (s * .2, 35.2, .6), (s * 6.0, 31.2, .6), 10, 1, lambda w, h, d: four(lambda q, b: (["t" * q] * (b - 1) + ["w" * q]) if q > 2 else ["t" * q] * b, w, h, d, "t"), (s * .6, .8, 0), seed=3 + s, lift=1)
        side = [("tttttttt", "tttttttt", "tttttttw", "ttttttww", "ttttttt.", "ttttttt.", "tttttttt", "ftttefte", "e.fe.e..")[y] for y in range(9)]
        a.strap(H, (s * 5.5, 32.0, .8), (s * 6.0, 23.4, .8), 8, 1, lambda w, h, d, s=s: sheet([r if s > 0 else r[::-1] for r in side][:h], d, "t"), (s, 0, 0), seed=6 + s)
    a.strap(H, (0, 33.4, 5.2), (0, 23.6, 6.2), 10, 1, out(torn("t", "w", [1, 0, 2, 1, 0, 0, 1, 2, 0, 1], ((2, 7), (7, 7)))), (0, 0, 1), seed=9)
    a.strap(H, (0, 35.6, -1.4), (0, 33.2, -8.2), 7, 2, lambda w, h, d: four(lambda q, b: ["tttwttt"[:q] if q > 2 else "t" * q for _ in range(b)], w, h, d, "t") | {"top": ["t" * w] * d, "bottom": ["w" * w] * d}, (0, 1, -.3), seed=12, lift=1)      # snout
    a.one(H, [-4.5, 30.9, -9.7], [9, 4, 1], sheet(["ttttttttt", "9w9w9w9w9", "9.8.9.8.9", "9.......9"], 1, "t"), 0, [-6, 0, 0], [0, 33, -8], seed=14, lift=1)                                # upper teeth, only over the forehead
    for s in (-1, 1):
        t = ["t9w9", ".8.9", "...8"]; a.one(H, [s * 4.6 - .5, 30.8, -7.4], [1, 3, 4], {"right": [r[::-1] for r in t], "left": t, "front": ["8", "9", "9"]}, 0, seed=15)
        a.one(H, [s * 4.6 - 1.5, 32.2, -5.6], [3, 3, 3], {"front": ["ktt", "k33", "k11"] if s > 0 else ["ttk", "33k", "11k"], ("left" if s > 0 else "right"): ["tkk", "354", "k21"] if s > 0 else ["kkt", "453", "12k"], ("right" if s > 0 else "left"): ["www"] * 3, "top": ["ttt"] * 3, "back": ["ttt"] * 3, "bottom": ["www"] * 3}, .1, [0, 0, -14 * s], [s * 4.6, 33.7, -4], seed=16)     # its eyes still burn
        for p, q, w, m in (((5.4, 32.6, 1.6), (11.6, 36.4, 5.0), 6, (0, 1, 3, 2, 5, 4)), ((5.6, 30.0, 2.0), (10.4, 29.8, 6.2), 4, (0, 2, 1, 3))): a.strap(H, (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, web(m, s < 0), (s * .35, .1, -1), seed=20, lift=1)       # ear fins of the beast: bone rays with torn skin between them
    fin = ["...8.....", ".8.88.8..", ".88t8t8..", "8t8t8t8.8", "8t8t8t8t8", "8t8t8t8t8"]; a.one(H, [-.5, 34.4, -1.6], [1, 6, 9], {"left": fin, "right": [r[::-1] for r in fin], "front": [".", ".", ".", "8", "8", "8"], "back": [".", ".", ".", "8", "8", "8"]}, 0, seed=24)       # torn sail fin along the ridge
    # ---- the lure: a stalk that arcs out over their right side with the only big light of the figure; hangs beside the face, never in front of it
    st = lambda c: lambda w, h, d: four(lambda q, b: [("8" if y % 3 else "7") * q for y in range(b)], w, h, d, "8")
    L = [(0, 35.2, -2.4), (-1.6, 40.2, -4.0), (-4.8, 41.8, -7.0), (-7.6, 39.6, -9.2), (-8.4, 36.4, -9.6)]
    for i in range(4): a.strap("sway_lure" if i < 2 else "sway_lure_tip", L[i], L[i + 1], 1, 1, st(i), seed=30, inflate=.12 if i < 2 else 0)
    bulb = ["282", "343", "454", "343"]; a.one("sway_lure_tip", [-9.9, 32.6, -11.1], [3, 4, 3], {f: bulb for f in ("front", "back", "left", "right")} | {"top": ["888", "282", "888"], "bottom": ["343", "454", "343"]}, .1, [0, 20, 6], [-8.4, 36.4, -9.6], seed=32)
    # ---- hair under the hood, moustache, a full beard in tapering locks and two plaits with brass sleeves
    for s in (-1, 1):
        a.strap(H, (s * 4.1, 31.6, -4.2), (s * 4.3, 26.0, -4.5), 1, 1, strand("mid"), seed=40)
        a.strap(H, (s * .2, 25.9, -4.6), (s * 3.6, 24.2, -4.8), 2, 1, strand("light", False, 1, s < 0), (0, 0, -1), seed=41)
        a.strap("sway_beard", (s * 3.3, 25.6, -4.4), (s * 2.2, 18.2, -5.2), 2, 2, strand("mid", True, 2, s > 0), (s * .3, 0, -1), seed=42)
        b = "sway_braid_r" if s < 0 else "sway_braid_l"; a.strap(b, (s * 3.9, 25.4, -4.0), (s * 4.5, 19.6, -4.7), 2, 2, braid(3), seed=44); a.strap(b, (s * 4.5, 19.8, -4.7), (s * 4.2, 15.6, -4.6), 2, 1, braid(1, 1), seed=45)
    a.strap("sway_beard", (0, 25.0, -4.8), (0, 19.2, -5.9), 3, 2, strand("light", True), seed=46); a.strap("sway_beard", (0, 20.0, -5.8), (.3, 15.8, -5.6), 3, 1, strand("mid", False, 3), seed=47)
    return a.save(ID + "_parts")

def armour():
    B = (0, 24, 0); T = "armorBody"
    a = Kit({T: (None, B, ""), "sway_cape_top": (T, (0, 24, 3), ""), "sway_cape_mid": (T, (0, 23, 3), ""), "sway_cape_low": ("sway_cape_mid", (0, 13, 5), ""), "sway_front": (T, (0, 11.5, -3), ""), "sway_net": (T, (-5, 11.6, -1), ""), "sway_chain": (T, (4, 12, -3.4), ""),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightBoot": (None, (-2, 12, 0), ""), "armorLeftBoot": (None, (2, 12, 0), "")})
    # ---- the heavy chain hangs in a bow over the coat, and goes once round the waist over the rope belt
    for s in (-1, 1): a.strap("sway_chain", (s * 5.6, 12.6, -4.2), (s * .2, 5.6, -5.4), 3, 1, chain, (s * .1, 0, -1), seed=2, lift=1)
    a.strap("sway_cape_top", (0, 24.6, 5.0), (0, 13.6, 6.9), 3, 1, lambda w, h, d: sheet([("898", ".8.", "7.7")[y % 3] if y < h - 1 else ".7." for y in range(h)], d, "7"), (0, 0, 1), seed=3)       # a spine of bone down the middle of the back
    hoop = lambda q, b: ["N" * q, ("JIoJIoJI")[:q], "b" * q]; a.one(T, [-4, 11.2, -2], [8, 3, 4], four(hoop, 8, 3, 4, "b"), .7, seed=4)
    jaw = [".8...8.", "98...89", "9.111.9", "7123217", "7134317", ".71217.", "..777.."]; a.one(T, [-3.5, 8.6, -4.1], [7, 7, 1], sheet(jaw, 1), 0, seed=5)                               # the heart: a pearl of deep light in the bone jaws of a small fish
    a.one(T, [-1.5, 10.0, -4.9], [3, 3, 1], {"front": ["343", "454", "343"], "top": ["232"], "bottom": ["121"], "left": ["2", "3", "2"], "right": ["2", "3", "2"]}, -.25, seed=6)
    # ---- collar of hide under the hood
    a.one(T, [-4, 21.4, -2], [8, 3, 4], {"front": ["tttttttt", "tttttttt", "feeffeef"], "back": ["tttttttt", "tttttttt", "tttttttt"], "left": ["tttt", "tttt", "feef"], "right": ["tttt", "tttt", "feef"], "top": ["tttttttt"] * 4}, .55, seed=7)
    # ---- the coat: a torn cape in two lengths with a short layer over it
    for i, (x0, x1, x2, w, m1, m2) in enumerate(((-4.0, -5.6, -7.6, 5, [0] * 5, [3, 1, 0, 2, 1]), (4.0, 5.8, 8.2, 5, [0] * 5, [1, 2, 0, 1, 4]), (0, .1, .5, 5, [0] * 5, [2, 0, 1, 0, 3]))):
        f = (x1 * .06, 0, 1); z = -.3 if i < 2 else .5; plain = lambda w, h, d: {"back": ["t" * w] * h, "front": ["w" * w] * h, "left": ["t"] * h, "right": ["t"] * h, "top": ["t"* w]}
        a.strap("sway_cape_mid", (x0, 21.6, 3.2 + z), (x1, 12.4, 4.8 + z), w, 1, out(plain), f, seed=10 + i); a.strap("sway_cape_low", (x1, 12.6, 4.8 + z), (x2, 2.0, 7.4 + z), w, 1, out(torn("t", "w", m2, ((1, 7), (3, 8)))), f, seed=13 + i)
    for i, (x0, x1, y, m) in enumerate(((-3.6, -5.0, 14.2, [0, 2, 1, 0, 1, 2]), (3.6, 5.2, 13.4, [2, 0, 1, 2, 0, 1]))): a.strap("sway_cape_top", (x0, 24.2, 3.4), (x1, y, 6.2), 6, 1, out(torn("t", "w", m, ((1, 6), (4, 7)))), (x1 * .05, 0, 1), seed=17 + i, lift=1)
    # ---- front: brown leather strips between two wet coat edges
    a.strap("sway_front", (0, 11.0, -2.9), (0, 2.6, -3.5), 4, 1, out(torn("b", "b", [1, 0, 2, 0], ((1, 5),), "r", (2,))), seed=20)
    for s in (-1, 1):
        a.strap("sway_front", (s * 3.3, 11.6, -2.8), (s * 5.0, 1.8, -4.0), 4, 1, out(torn("t", "w", [0, 2, 1, 0] if s < 0 else [1, 0, 1, 3], ((1, 7),) if s < 0 else ((2, 6),))), (s * .35, 0, -1), seed=21 + s, lift=1)
        a.strap("sway_front", (s * 4.8, 11.6, .4), (s * 6.8, 3.0, .8), 5, 1, out(torn("w", "w", [1, 0, 2, 1, 0], (), "f")), (s, 0, 0), seed=23 + s, lift=1)
    # ---- their right hip: a net with a glass float and three teeth
    net = ["NNNN", "N.N.", ".N.N", "N.N.", ".N.N", "N.N.", ".N.N", "8.8.", "9..9"]; a.strap("sway_net", (-6.3, 12.2, -2.6), (-7.6, 4.2, -3.2), 4, 1, lambda w, h, d: sheet((net[:h - 2] if h < 10 else net[:-2]) + net[-2:], d, "N"), (-.7, 0, -1), seed=26)
    g = ["PNP", "NQN", "PNP"]; a.one("sway_net", [-9.0, 6.6, -1.8], [3, 3, 3], {f: g for f in ("front", "back", "left", "right", "top", "bottom")}, .2, [0, 25, 8], [-7.5, 8, 0], seed=27, lift=1)
    # ---- shoulders. Their left: a base of whale bone lashed with rope, three great curved ribs, a row of teeth; their right: two scales of shell
    L, R = "armorLeftArm", "armorRightArm"
    for b, x, hem in ((R, -8, ["tttt", "tttt", "tttt", "tttt", "tott", "e.ee"]), (L, 4, ["tttt", "tttt", "tttt", "tttt", "ttot", "ee.e"])): a.one(b, [x, 17.6, -2], [4, 6, 4], four(lambda w, h: hem, 4, 6, 4, "t"), .75, seed=30)
    a.one(L, [4.0, 23.6, -3], [6, 2, 6], four(lambda w, h: ["8r99r8", "7r88r7"], 6, 2, 6) | {"top": ["8r99r8", "9r99r9", "rrrrrr", "9r99r9", "9r99r9", "8r99r8"], "bottom": ["777777"] * 6}, .35, [0, 0, -10], [4, 24, 0], seed=31)
    for pts, ws in (([(5.2, 25.2, -2.8), (10.0, 25.0, -4.0), (12.6, 21.4, -4.9), (12.9, 16.4, -5.0)], (4, 3, 3)), ([(5.0, 26.2, .3), (11.2, 26.8, .3), (15.2, 23.0, .4), (16.0, 15.6, .4)], (5, 4, 3)), ([(5.2, 25.2, 3.0), (10.0, 25.0, 4.4), (13.4, 18.4, 5.6)], (4, 3))):
        for i, w in enumerate(ws): end = i == len(ws) - 1; a.strap(L, pts[i], pts[i + 1], w, (2 if w > 2 else 1) if end else 3 if w > 3 else 2, bone(7 if end else 0, (), True, i == 1, () if end else ((1, 4), (1, 5), (2, 6))), (0, 0, -1), seed=33, over=1.6)
    a.one(L, [3.6, 20.4, -4.2], [5, 4, 1], sheet(["89898", "79897", "9.8.9", "8...8"], 1, "8"), 0, [-8, 0, -8], [6, 24, -3.4], seed=36)
    for i, (p, q, w) in enumerate((((-4.4, 25.2, 0), (-9.0, 21.6, 0), 6), ((-5.6, 23.4, 0), (-9.6, 18.4, 0), 6))): a.strap(R, p, q, w, 1, lambda w, h, d: {f: ["t" * w] + [("twttwt", "wttwtt")[y // 2 % 2] for y in range(h - 2)] + ["898898"] for f in ("front", "back")} | {"left": ["t"] * h, "right": ["t"] * h, "top": ["t" * w], "bottom": ["7" * w]}, (-.7, .8, 0), seed=37)
    # ---- forearms: chain wound round their left, a leather bracer with a bone plate on their right; boots with a shin of bone
    wind = lambda w, h: ["JJoJ", "IbIb", "bbbb", "JoJJ", "bIbI"]; a.one(L, [4, 14, -2], [4, 5, 4], four(wind, 4, 5, 4), .55, seed=40, lift=1)
    a.one(R, [-8, 14, -2], [4, 5, 4], four(lambda w, h: ["oooo", "b88b", "b99b", "b88b", "oooo"], 4, 5, 4), .45, seed=41)
    for s, b in ((-1, "armorRightBoot"), (1, "armorLeftBoot")): a.one(b, [-4 if s < 0 else 0, 0, -2], [4, 6, 4], four(lambda w, h: ["rbrb", "b88b", "b89b", "bb8b", "oooo", "bbbb"], 4, 6, 4) | {"back": ["rbrb"] + ["bbbb"] * 5, "bottom": ["bbbb"] * 4}, .4, seed=44)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}"); assert n <= 75; assert g < .05
