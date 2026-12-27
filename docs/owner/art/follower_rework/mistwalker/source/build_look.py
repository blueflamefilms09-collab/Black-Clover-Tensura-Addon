"""Mistwalker Ranger, new look (PREVIEW, not in the mod): skin, hair, straw hat, rain cloak, clothes, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The turned-cube helpers (Kit, euler, frame, strap) are heavenpiercer's, imported and not changed. The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt)."""
import importlib.util, json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
_s = importlib.util.spec_from_file_location("hp", os.path.join(HERE, "..", "..", "heavenpiercer", "source", "build_look.py")); H = importlib.util.module_from_spec(_s); _s.loader.exec_module(H)
import numpy as np
from skin_kit import Skin
from heads import paint_head
RAIN = ["#7fb6e6", "#a5d2f4", "#c9e8fc", "#e6f6ff", "#ffffff"]                          # the only colours that give light
H.OUT, H.LIGHT, H.CRYSTAL = OUT, [], RAIN; sheet, four = H.sheet, H.four
MATS = {"s": ["#8f5f5c", "#b47f72", "#d3a08a", "#ebbfa6", "#f8d9c2"], "h": ["#0f0e1f", "#1a1932", "#272748", "#3a3b66", "#565a90"], "n": ["#181d38", "#252d52", "#35406d", "#4a5a8c", "#6f83b2"],
        "m": ["#2a3048", "#3c4560", "#55607e", "#7480a0", "#99a6c2"], "u": ["#10121f", "#191d2f", "#252b42", "#343c58", "#475170"], "l": ["#2a1815", "#45291f", "#66422d", "#89603c", "#ad7f50"],
        "i": ["#3a4459", "#57637c", "#8391ac", "#b4c1d6", "#e2eaf5"], "o": ["#6b6570", "#8d8690", "#b1aab0", "#cfc8c8", "#ebe6e0"], "c": RAIN}
FLAT = {"1": "#40291d", "2": "#674830", "3": "#8a6743", "4": "#aa8657", "5": "#cbab7c",       # straw
        "D": "#131226", "M": "#201f3c", "L": "#313159", "S": "#4b4e80",                      # hair
        "6": "#1b223f", "7": "#2d3a62", "8": "#3f5081", "9": "#5c73a5", "0": "#9cb6d9",
        "x": RAIN[0], "y": RAIN[1], "z": RAIN[3]}              # rain cloak, wet edge last
H.MATS.clear(); H.MATS.update(MATS); H.MATS.update({k: [c] * 5 for k, c in FLAT.items()})

def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#2c66b4", "#86ccf8", "#0d0f22", "#c3cde2"); F = lambda x, y, c, over=False: s.px("head", "front", x, y, c, over=over)
    for y in range(8):
        for x in range(8):
            F(x, y, None, True)
            if y in (2, 3) or (y < 6 and x in (0, 3, 4, 7)): F(x, y, ("s", 1 if y == 2 else 2 if x in (0, 7) else 3))
            if y < 2: F(x, y, ("h", (1, 2, 1, 2, 2, 1, 2, 1)[x]))
            if y > 5: F(x, y, ("m", (1, 2, 2, 3, 3, 2, 2, 1)[x] - (y == 6)))                                                             # the cloth over nose and mouth
    for x in (1, 2, 5, 6): F(x, 3, "#0d0f22")                                        # brow and lash in one dark line, eyes under it
    for x in (0, 7): F(x, 2, ("h", 1)); F(x, 3, ("s", 2))
    for f in ("right", "left", "back"):
        for y in range(8):
            for x in range(8):
                front = x if f == "left" else 7 - x if f == "right" else 9; cloth = y > 5 and front < 9 or y == 7; ear = f != "back" and front == 3 and y in (4, 5)
                s.px("head", f, x, y, ("m", 1 + (x + y) % 2) if cloth else ("s", 2) if ear or (front < 2 and y > 2) else ("h", (1, 2, 1, 3, 2, 1, 2, 1)[x]))
                s.px("head", f, x, y, ("h", 2 + x % 2) if y < 3 + x % 3 and front > 1 else None, over=True)
    for y in range(8):
        for x in range(8): s.px("head", "top", x, y, ("h", 1 + x % 2)); s.px("head", "top", x, y, None, over=True)
    for x, n in enumerate((3, 2, 1, 1, 2, 1, 2, 3)):
        for y in range(n): F(x, y, ("h", 2 + (x + y) % 2), True)
    # ---- a dark undertunic, a grey-blue wrap crossing over it, wide grey-blue trousers, bound shins
    fr = ["uuuuummm", "uuuummmm", "uuummmmu", "uummmmuu", "ummmmuuu", "mmmmuuuu", "mmmuuuuu", "mmuuuuuu", "muuuuuuu"] + ["uuuuuuuu"] * 3
    s.strip("body", [f"uuuu|{r}|uuuu|uuuuuuuu" for r in fr], seed=11, folds=.22); s.cap("body", "top", ["uuuuuuuu"] * 4); s.cap("body", "bottom", ["uuuuuuuu"] * 4)
    N = "....|........|....|........"; s.strip("body", [N] * 9 + ["llll|llllllll|llll|llllllll"] + [N] * 2, over=True, seed=9)
    q = lambda *a: ["|".join([r] * 4) for r in a]
    s.strip("arm_r", q("nnnn", "nnnn", "nnnn", "nnnn", "ssss", "ssss", "nnnn", "nnnn", "llll", "nnnn", "uuuu", "ssss"), seed=5, folds=.2, mirror=False); s.strip("arm_l", q("nnnn", "nnnn", "nnnn", "nnnn", "nnnn", "nnnn", "uuuu", "mmmm", "uuuu", "mmmm", "uuuu", "ssss"), seed=6, folds=.2, mirror=False)
    for a in ("arm_r", "arm_l"): s.cap(a, "top", ["nnnn"] * 4, mirror=False); s.cap(a, "bottom", ["ssss"] * 4, mirror=False)
    s.strip("arm_r", q("....", "....", "....", "nnnn", "....", "....", "....", "....", "....", "....", "....", "...."), over=True, seed=4, mirror=False)
    s.strip("leg_r", q("mmmm", "mmmm", "mmmm", "mmmm", "mmmm", "mmmm", "uuuu", "uuuu", "uuuu", "uuuu", "uuuu", "llll"), seed=7, folds=.25); s.cap("leg_r", "top", ["mmmm"] * 4); s.cap("leg_r", "bottom", ["llll"] * 4)
    for leg in ("leg_r", "leg_l"):                                                     # cords crossed over the shin
        for f in ("front", "back", "right", "left"):
            for y, xs in ((7, (0,)), (8, (1,)), (9, (2,)), (10, (3,))):
                for x in xs: s.px(leg, f, x, y, ("l", 3))
    s.strip("leg_r", q("....", "....", "....", "....", "....", "mmmm", "....", "....", "....", "....", "....", "...."), over=True, seed=12, lift=-1)
    s.save(os.path.join(OUT, "mistwalker.png"))

def turned(yaw, slope):
    """a flat piece that reaches towards the front (-z): first let down by slope, then turned about the upright axis (90 = to their left)"""
    a, b = math.radians(yaw), math.radians(slope); X = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]]); return np.array([[math.cos(a), 0, -math.sin(a)], [0, 1, 0], [math.sin(a), 0, math.cos(a)]]) @ X
def tip(pitch, roll):
    a, b = np.radians((pitch, roll)); return np.array([[math.cos(b), -math.sin(b), 0], [math.sin(b), math.cos(b), 0], [0, 0, 1]]) @ np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
Kit = H.Kit
def strand(tone, cut=0, flip=False): return H.strand(tone, False, cut, flip)
H.TONE.update(dark="DMD", mid="MLM", light="LSL")
def rag(n=2, seed=0, base="7"):
    """one length of the rain cloak: n rows of torn tongues lying over each other like wet feathers, every edge pale with rain"""
    top = "6789"; TORN = (2, 1, 0, 1, 3, 2, 0, 1, 2, 1, 0, 3)                            # tongues that end in a point, not all of one length
    def fn(a, b):
        R = [["."] * a for _ in range(b)]
        for k in range(n):                                                               # the lowest row first; each row above is shorter and lighter
            end = round(b * (n - k) / n); m = top[min(3, top.index(base) + (2 * k > n - 1))]
            for x in range(a):
                t = TORN[(x + seed) % 12] if k == 0 else (2, 1, 0, 1, 2, 3)[(x + seed + 3 * k) % 6]; e = max(1, end - t)      # upper rows: broad leaf points, half a leaf apart; the hem is torn
                for y in range(e): R[y][x] = m
                R[e - 1][x] = "0" if k == 0 and t < 2 else top[min(3, top.index(m) + 1)]
                if e < b and k: R[e][x] = top[max(0, top.index(base) - 1)]                # its shadow on the row below
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, base)
def cloth(m, cut, trim=None):
    """a hanging coat length with a slanted, torn end"""
    def fn(a, b):
        R = [[m] * a for _ in range(b)]
        for x in range(a):
            e = b - cut[x % len(cut)]
            if trim: R[e - 1][x] = trim
            for y in range(e, b): R[y][x] = "."
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, m)

APEX, LEAN = (0, 37.6, .6), tip(8, -6)                                               # point of the hat; it sits back and a little to one side, so the eyes stay free
def at_hat(p): return LEAN @ np.array(p, float) + APEX
def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP, ""), "sway_tail": ("x_head", (0, 37.5, 1), "horsetail"), "sway_tail_end": ("sway_tail", (0, 40, 8), "its ends"), "sway_locks": ("x_head", (0, 30, 0), "side locks")}); h = "x_head"
    # ---- the straw hat: eight sloping boards of one cone, 26 wide; every board is a wedge, straw by straw, two dark binding rings and a bound rim
    L, W, S = 15, 12, -25; O = [APEX[0] - W / 2, APEX[1] - 1, APEX[2] - L]
    def board(k):
        T, B = [], []
        for j in range(L):
            w = min(W, 2 * math.ceil(W * (j + 1.4) / L / 2)); g = (W - w) // 2; ring = j in (5, 10)
            line = "".join("1" if ring else "5" if (g + x) * 7 % 11 == j // 4 + k else "324342343243"[g + x] for x in range(w)); T.append("." * g + line + "." * g); B.append("." * g + "".join("1" if ring or x % 3 == 0 else "2" for x in range(w)) + "." * g)
        T[-1] = "2" * W; return {"top": T, "bottom": B, "front": ["23" * (W // 2)]}
    for i in range(8):
        R = H.euler(LEAN @ turned(45 * i, S))
        if i < 2: a.one(h, O, [W, 1, L], board(i), 0, R, APEX, seed=1)
        else: a.cubes[h].append(dict(a.cubes[h][i % 2], rotation=R))                                        # the same two pictures all round
    a.one(h, [-2, 36.4, -1.4], [4, 2, 4], {f: ["1221", "2442"] for f in ("front", "back", "left", "right")} | {"top": ["2442", "4334", "4334", "2442"]}, 0, H.euler(LEAN), APEX, seed=2)                                         # the cap over the point
    for yaw, n in ((78, {1: 3, 5: 2, 9: 3}), (-74, {2: 2, 5: 4, 8: 2}), (132, {1: 2, 6: 3, 9: 2})):                             # rain running off the rim, at the sides and behind, never before the face
        run = ["".join("xyz"[3 - n[x] + y if n[x] < 4 else max(0, y - 1)] if y < n.get(x, 0) else "." for x in range(11)) for y in range(4)]
        p = at_hat(turned(yaw, S) @ np.array((0, -.4, -14.4))); a.one(h, [p[0] - 5.5, p[1] - 4, p[2]], [11, 4, 0], sheet(run, 0), 0, H.euler(LEAN @ turned(yaw, 0)), p, seed=3)
    # ---- the horsetail through the top of the hat, tied with pale cord, blown to their right and back
    a.one(h, [-1.5, 38.2, -.4], [3, 2, 3], {f: ["ooo", "ioi"] for f in ("front", "back", "left", "right")}, .1, H.euler(LEAN), APEX, seed=4)
    for i, (t, w, P) in enumerate((("mid", (3, 4, 3), [(-.2, 39.0, 1.2), (-2.2, 43.0, 4.0), (-6.4, 42.2, 9.6), (-9.6, 36.4, 13.0)]), ("light", (3, 3, 2), [(.4, 39.0, 1.6), (.6, 42.2, 5.2), (-1.8, 40.6, 11.0), (-3.6, 34.0, 14.6)]), ("dark", (3, 3), [(-.8, 39.0, 1.0), (-5.0, 41.4, 3.2), (-10.6, 39.2, 6.6)]))):
        for j in range(len(w)): end = j == len(w) - 1; a.strap("sway_tail" if j < 2 and not (end and i == 2) else "sway_tail_end", P[j], P[j + 1], w[j], 1 if end else 2, strand(t, 4 if end else 0, i % 2 == 0), (.3, .8, .6), over=1.2, seed=20)
    # ---- hair under the hat: one lock between the eyes, uneven locks beside them, a rough neck
    for p, q, w, t, c, f in (((.3, 32.2, -4.4), (-.4, 27.4, -5.0), 2, "mid", 2, False), ((-2.2, 32.2, -4.4), (-3.8, 28.9, -5.1), 3, "light", 2, True), ((2.6, 32.2, -4.4), (3.9, 28.9, -5.1), 3, "mid", 2, False)): a.strap(h, p, q, w, 1, strand(t, c, f), seed=5)
    for s, y, t in ((-1, 24.6, "mid"), (1, 25.6, "light")): a.strap("sway_locks", (s * 4.6, 31.4, -3.2), (s * 5.7, y, -4.0), 2, 1, strand(t, 3, s < 0), (s, 0, -.5), seed=6)
    for x0, x1, y, w, t in ((-2.6, -4.8, 24.2, 4, "dark"), (.6, .2, 23.4, 4, "mid"), (3.2, 5.2, 24.8, 3, "light")): a.strap(h, (x0, 31.0, 4.4), (x1, y, 7.2), w, 1, strand(t, 3, x0 < 0), (0, 0, 1), seed=7)
    # ---- the cloth over mouth and nose
    a.one(h, [-4, 22.7, -4], [8, 3, 5], {"front": ["mmmmmmmm", "mmmmmmmm", "mmmmmmmm"], "left": ["mmmmm"] * 3, "right": ["mmmmm"] * 3, "bottom": ["uuuuuuuu"] * 5}, .4, seed=8)
    return a.save("mistwalker_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B, ""), "sway_cloak_low": ("armorBody", (0, 17, 4), ""), "sway_cloak_top": ("armorBody", (0, 23, 4), ""), "sway_cape_l": ("armorBody", (7, 24, 0), ""), "sway_tassel": ("armorBody", (3.4, 20.6, -4.6), ""), "sway_coat": ("armorBody", (0, 12, 0), ""),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), "")}); T = "armorBody"
    # ---- the scarf: a thick roll round the neck, its end thrown over their left shoulder
    a.one(T, [-5, 22, -4], [10, 3, 8], {"front": ["mmmmmmmmmm", "ummmmmmmmu", ".mmmmmmmm."], "back": ["mmmmmmmmmm"] * 3, "left": ["mmmmmmmm"] * 3, "right": ["mmmmmmmm"] * 3, "top": ["mmmmmmmmmm"] * 8, "bottom": ["uuuuuuuuuu"] * 8}, .2, [4, 0, -3], [0, 23, 0], seed=3)
    a.strap(T, (-1.6, 22.8, -3.6), (2.4, 17.6, -3.6), 5, 1, cloth("m", (2, 1, 0, 1, 2), "n"), (0, 0, -1), seed=4)
    # ---- the rain cloak: over their left shoulder down the side, two layers fanned out down the back, a short torn cape on the right arm
    a.strap("sway_cape_l", (2.6, 25.6, .2), (10.4, 21.6, .2), 10, 1, rag(2, 2, "8"), (.4, 1, 0), seed=5)
    for p, q, w, f, g in (((8.8, 23.6, -1.6), (12.4, 11.6, -3.6), 6, (1, 0, -.4), rag(2, 1)), ((8.8, 23.6, 2.6), (13.4, 9.0, 5.0), 7, (1, 0, .45), rag(3, 4)), ((5.8, 24.4, -3.2), (8.6, 14.4, -5.4), 5, (.35, 0, -1), rag(2, 7))): a.strap("sway_cape_l", p, q, w, 1, g, f, seed=6)
    for x0, x1, y, w, sd in ((-3.4, -7.4, 6.4, 6, 3), (.6, .8, 3.6, 7, 8), (4.6, 9.4, 5.0, 7, 5)): a.strap("sway_cloak_low", (x0, 19.6, 3.4), (x1, y, 8.4), w, 1, rag(3, sd, "7"), (x1 * .06, 0, 1), seed=7)
    for x0, x1, y, w, sd in ((-3.4, -6.0, 15.4, 6, 6), (.8, 1.2, 13.0, 7, 1), (5.0, 8.6, 14.4, 6, 9)): a.strap("sway_cloak_top", (x0, 24.8, 3.2), (x1, y, 7.0), w, 1, rag(2, sd, "8"), (x1 * .06, .1, 1), seed=8)
    a.one("armorRightArm", [-8, 21, -2], [4, 3, 4], {f: ["8888", "8888", "9099"] for f in ("front", "back", "left", "right")} | {"top": ["8888"] * 4}, .7, seed=9)
    a.strap("armorRightArm", (-8.4, 24.4, 0), (-10.6, 16.8, 0), 6, 1, rag(2, 2), (-1, .2, 0), seed=10)
    # ---- the silver brooch with its cord and tassel, the only bright thing on the cloak
    disc = [".ii.", "iiui", "iuii", ".ii."]; a.one(T, [1.8, 20.4, -5.2], [4, 4, 1], {"front": disc, "back": disc, "left": [".", "i", "i", "."], "right": [".", "i", "i", "."], "top": [".ii."], "bottom": [".ii."]}, -.1, seed=11, lift=1)
    a.strap("sway_tassel", (3.6, 20.8, -4.8), (4.2, 14.0, -5.6), 2, 1, lambda w, h, d: sheet([".o"] * (h - 4) + ["ll", "oo", "oo", "oo"], d), seed=12)
    # ---- belt and pouch strap, the quiver of bolts on their right hip
    belt = lambda w: ["l" * w, "l" * w]; a.one(T, [-4, 11.4, -2], [8, 2, 4], {"front": ["llliilll", "llliilll"], "back": belt(8), "left": belt(4), "right": belt(4), "top": ["llllllll"] * 4, "bottom": ["llllllll"] * 4}, .75, seed=13)
    q = H.euler(tip(-14, -14)); pv = [-5.6, 12, 2.4]
    a.one(T, [-7.6, 5.6, .6], [4, 7, 4], {f: ["iiii", "uuuu", "uuuu", "llll", "uuuu", "uuuu", "llll"] for f in ("front", "back", "left", "right")} | {"bottom": ["llll"] * 4, "top": ["uuuu"] * 4}, .15, q, pv, seed=14)
    bolts = ["9.0.", "9990", "o9o9", "o.oo"]; a.one(T, [-7.6, 12.6, .6], [4, 4, 4], {"front": bolts, "back": bolts, "left": [r[::-1] for r in bolts], "right": bolts}, -.35, q, pv, seed=15)
    # ---- coat lengths over the trousers: torn, open in the middle
    for p, e, w, f, m, c in (((-2.6, 12.0, -2.9), (-3.8, 3.6, -4.2), 4, (0, 0, -1), "n", (3, 1, 0, 2)), ((3.0, 12.0, -2.9), (4.2, 2.6, -4.2), 4, (0, 0, -1), "n", (1, 0, 2, 3)), ((-4.6, 12.0, .4), (-6.4, 4.0, .8), 5, (-1, 0, 0), "u", (0, 2, 1, 3, 1)), ((4.6, 12.0, .4), (6.4, 3.4, .8), 5, (1, 0, 0), "u", (2, 0, 1, 3, 0))): a.strap("sway_coat", p, e, w, 1, cloth(m, c, "n" if m == "u" else "9"), f, seed=16)
    # ---- wrapped forearms: a strap with a steel buckle on the right, a cord-bound guard on the left
    for s, b, art in ((-1, "armorRightArm", ["nnnn", "llll", "nnnn", "nnnn"]), (1, "armorLeftArm", ["mmmm", "uuuu", "mmmm", "uuuu"])): a.one(b, [-8 if s < 0 else 4, 14, -2], [4, 4, 4], four(lambda w, h: art, 4, 4, 4), .35, seed=17)
    return a.save("mistwalker_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; print("cubes", p[0], "+", q[0], "=", n, f" glow {p[1] + q[1]} pixels, {(p[1] + q[1]) / (p[2] + q[2]):.1%}"); assert (p[1] + q[1]) / (p[2] + q[2]) < .05
    assert n <= 55, n
