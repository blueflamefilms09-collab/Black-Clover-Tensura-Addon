"""Verdant Oracle, new look (PREVIEW, not in the mod): skin, leaf hair, antlers, flowers, gown, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). The turned-cube class (strap, one, save) is the one of ../../heavenpiercer/source/build_look.py, imported unchanged."""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "heavenpiercer", "source"))
import build_look as hp
import numpy as np
from skin_kit import Skin
from heads import paint_head
OUT = hp.OUT = os.path.join(HERE, "..", "model"); NAME = "verdant_oracle"
LIGHT = hp.LIGHT = ["#dfe56a", "#eef08a", "#faf9b6", "#fffddc", "#fffff0"]; hp.CRYSTAL = []                    # the light of the seed: the glow mask takes these colours and nothing else
flat = lambda c: [c] * 5
M = hp.MATS; M.clear(); M.update({"s": ["#6a3f26", "#85522f", "#a26a3e", "#bb8250", "#d39d68"], "h": ["#1d3a1c", "#2b5424", "#3f752d", "#5a9638", "#7fb84a"], "g": ["#6b4416", "#a06e24", "#cf9a38", "#f0c860", "#ffeba6"],
        "w": ["#c4bea6", "#dcd8c4", "#eeebdd", "#faf8ee", "#ffffff"], "e": ["#12301f", "#1a442a", "#265a37", "#377346", "#4e8f59"], "a": ["#7a5230", "#a0743f", "#c49a5e", "#e0bf88", "#f3deb2"], "x": LIGHT,
        "1": flat("#1d3a1c"), "2": flat("#2b5424"), "3": flat("#3f752d"), "4": flat("#5a9638"), "5": flat("#7fb84a"), "6": flat("#a9d25c"), "7": flat("#d2e88a"),             # leaf greens, dark to light
        "W": flat("#ffffff"), "V": flat("#e9e5d2"), "U": flat("#dcd3b0"), "o": flat("#e2a93c"), "y": flat("#ffe08a"), "l": flat(LIGHT[2]),
        "A": flat("#a0743f"), "B": flat("#c49a5e"), "C": flat("#e0bf88"), "G": flat("#cf9a38"), "H": flat("#f0c860"), "S": flat("#bb8250"), "T": flat("#a26a3e"), "R": flat("#85522f")})

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(M, slim=True); paint_head(s, "charlotte", "#2f7a34", "#8fd24a", "#1b2413", "#d9d6c4"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):
        for x in range(8):
            hair = y < 2 or (y < 3 and x in (0, 7)); F(x, y, ("h", 1 + (x % 3 == 1)) if hair else ("s", 2 if x in (0, 7) or y == 7 else 3)); s.px("head", "front", x, y, None, over=True)
    for x in (0, 7):                                                                       # one lock on the hat layer beside each temple
        for y in range(5): s.px("head", "front", x, y, ("h", 3 - (y > 3)), over=True)
    # calm, half-lidded eyes: brow, a gilded lid, a long dark lash, under it white and a leaf-green iris
    for a, b in ((1, 2), (6, 5)):
        F(a, 2, ("h", 3)); F(b, 2, ("h", 3)); F(a, 3, "#e0b56e"); F(b, 3, "#e0b56e"); F(a, 4, "#3a2414"); F(b, 4, "#85522f"); F(a, 5, "#fffbe8"); F(b, 5, "#5fb83a")
    F(0, 5, "#3a2414"); F(7, 5, "#3a2414"); F(1, 6, ("s", 4)); F(6, 6, ("s", 4))       # the light freckles of the card
    F(3, 6, "#b0604a"); F(4, 6, "#b0604a"); F(3, 2, ("s", 4)); F(4, 2, ("s", 4))
    # gown: dark green bodice with gold vine lines, high collar; the shoulders stay free, chest and belly are covered
    E = "eeee|eeeeeeee|eeee|eeeeeeee"; s.strip("body", ["eeee|eeesseee|eeee|eeeeeeee"] + [E] * 11, seed=11, folds=.18); s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["eeeeeeee"] * 4)
    N = "....|........|....|........"
    front = [".g....g.", "..g..g..", "...gg...", "g..gg..g", ".g.gg.g.", "..g..g..", "...gg...", ".g.gg.g.", "..gggg..", "...gg..."]
    s.strip("body", [N] + [f"....|{r}|....|........" for r in front] + [N], over=True, seed=9, lift=1)
    S, w, G = "ssss|sss|ssss|sss", "wwww|www|wwww|www", "gggg|ggg|gggg|ggg"
    s.strip("arm_r", [S] * 5 + [w] * 3 + [S] * 4, seed=5, folds=0); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    for arm in ("arm_r", "arm_l"):
        for f, n in (("front", 3), ("back", 3), ("right", 4), ("left", 4)):
            for x in range(n):
                for y in (*range(5), *range(8, 12)): s.px(arm, f, x, y, ("s", 2 if x in (0, n - 1) or y in (4, 8) else 3))
    o = "....|...|....|..."; s.strip("arm_r", [o] * 9 + [G] + [o] * 2, over=True, seed=4)
    K, B = "eeee|eeee|eeee|eeee", "gggg|gggg|gggg|gggg"; s.strip("leg_r", [K] * 9 + [B] + [K] * 2, seed=6, folds=.2); s.cap("leg_r", "top", ["eeee"] * 4); s.cap("leg_r", "bottom", ["eeee"] * 4)
    m = "....|....|....|...."; s.strip("leg_r", [m] * 10 + ["g..g|g..g|g..g|g..g", m], over=True, seed=12)
    s.save(os.path.join(OUT, NAME + ".png"))

# ------------------------------------------------------------------ art of the pieces
sheet, euler, frame = hp.sheet, hp.euler, hp.frame
def lock(tone, cut=0, flip=False, shine=None):
    """one strand of leaf hair: dark edge, body, a light line; it ends in the long point of a willow leaf. tone = three greens"""
    e, c, t = tone
    def fn(a, b):
        up = lambda q: str(min(7, int(q) + 1))
        R = [[e if x == a - 1 or (a > 3 and x == 0 and y % 7 < 4) else t if x == 1 else c for x in range(a)] for y in range(b)]
        if shine is not None:
            for x in range(1, a - 1):
                for y in (shine + x % 2, shine + 1 + x % 2):
                    if y < b: R[y][x] = str(min(7, int(R[y][x]) + 1))
        if a > 3 and shine is None:                                                        # small leaves lie on the long hair, two pixels each, first on one side and then on the other
            for i, y in enumerate(range(2, b - 3, 4)):
                x = (0, 2)[i % 2]; R[y][x + 1] = R[y + 1][x] = up(up(c)); R[y + 1][x + 1] = up(c)
        for x in range(a):
            miss = round(cut * abs(x - (a - 1) * .4) / max(1, (a - 1) * .6))
            for y in range(b - min(b - 1, miss), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def vine(flower=False, up="456"):
    """a hanging willow twig: a gold-brown stem with pairs of drooping leaves, a single leaf at the end"""
    d, m, t = up; P = [f"..3..", f".{m}3{m}.", f"{t}{m}3{m}{t}", f"{t}{d}A{d}{t}"]
    def fn(w, h, dd):
        R = [P[y % 4] for y in range(h - 3)] + [f".{m}3{m}.", f".{t}{m}..", f"..{t}.."]
        if flower:
            for y in flower: R[y:y + 3] = [".WVW.", "WVoVW", ".WVW."]                    # two white flowers on the twig
        return sheet(R, dd)
    return fn
def bark(w, h, d): return hp.four(lambda q, b: [("CBA" if q > 2 else "CB" if q > 1 else "C" if y % 3 else "B")[:q] if y < b - 1 else "C" * q for y in range(b)], w, h, d, "C")
def ear(w, h, d): return sheet([("SRT" if y < h - 3 else ("ST." if y < h - 1 else "S..")) for y in range(h)], d, "T")
FLOWER = [".WW.WW.", "WWWVWWW", "WVUoUVW", ".VoyoV.", "WVUoUVW", "WWWVWWW", ".WW.WW."]; SMALL = [".WVW.", "WVUVW", "VUoUV", "WVUVW", ".WVW."]
def gown(m, hem="g", miss=(0,), sprig=(), seam=None):
    """a length of cloth with a gold hem; sprig = the embroidered twig (x, y, letter)"""
    def fn(a, b):
        R = [[m] * a for _ in range(b)]
        for y in range(b):
            if seam is not None and y % 5 != 4: R[y][seam] = "g"
        for x, y, c in sprig:
            if x < a and y < b: R[y][x] = c
        for x in range(a):
            e = b - 1 - miss[x % len(miss)]; R[e][x] = hem
            for y in range(e + 1, b): R[y][x] = "."
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, m)
TWIG = tuple((x, y, "G") for x, y in ((3, 2), (3, 3), (2, 4), (2, 5), (3, 6), (3, 7), (2, 8))) + tuple((x, y, c) for x, y, c in ((2, 3, "5"), (4, 3, "4"), (1, 5, "4"), (3, 5, "5"), (2, 7, "5"), (4, 7, "4")))

def parts():
    P0 = (0, 24, 0); a = hp.Kit({"x_head": (None, P0, ""), "sway_locks": ("x_head", (0, 30, -4), ""), "sway_vines_r": ("x_head", (-5.5, 31, -1), ""), "sway_vines_l": ("x_head", (5.5, 31, -1), ""), "sway_earrings": ("x_head", (0, 26, -1.5), ""),
        "x_body": (None, P0, ""), "sway_fall": ("x_body", (0, 24, 5), ""), "sway_fall_end": ("sway_fall", (0, 12.8, 6.4), ""), "sway_side_r": ("x_body", (-7, 24, 3), ""), "sway_side_r_end": ("sway_side_r", (-11, 14, 4.5), ""),
        "sway_side_l": ("x_body", (7, 24, 3), ""), "sway_side_l_end": ("sway_side_l", (11, 14, 4.5), "")}); H = "x_head"
    DK, MD, LT, TIP = "123", "234", "345", "456"
    for s in (-1, 1):
        f = s > 0; r = "r" if s < 0 else "l"
        # the crown of the head, combed to both sides from the parting
        for z, t in ((-2.3, MD), (2.0, DK)): a.strap(H, (s * -.3, 35.0, z), (s * 5.4, 31.6, z * 1.1), 4, 1, lock(t, 0, f, 1), (s * .5, 1, 0), seed=3)
        # hair at the back of the head, on the head; from the shoulders down it hangs on the body
        for (p, q, m, e), w, t in ((((1.6, 32.4, 4.3), (1.8, 23.2, 6.6), (2.2, 12.4, 8.8), (3.4, 1.8, 11.2)), 4, (DK, MD, LT)), (((2.6, 31.6, 3.2), (2.7, 23.2, 4.6), (2.9, 12.6, 5.8), (3.3, 1.6, 7.2)), 6, (DK, DK, DK))):
            c = lambda v: (s * v[0], *v[1:]); n = (s * (w > 9), 0, 1); a.strap(H, c(p), c(q), w, 1, lock(t[0], 0, f, 1), (s * .2, 0, 1), seed=5); a.strap("sway_fall", c(q), c(m), w, 1, lock(t[1], 0, f), (s * .2, .1, 1), seed=6); a.strap("sway_fall_end", c(m), c(e), w, 1, lock(t[2], 4, f), (s * .2, .1, 1), seed=7)
        for (p, q, m, e), w, t in ((((4.9, 31.4, .8), (7.0, 24.0, 2.8), (9.0, 13.4, 4.6), (10.8, 3.0, 7.0)), 4, (DK, MD, LT)), (((4.9, 32.0, 1.6), (8.4, 25.0, 3.4), (12.2, 15.6, 5.0), (14.4, 5.0, 7.0)), 4, (MD, LT, TIP))):
            c = lambda v: (s * v[0], *v[1:]); n = (s * .7, .2, -1); a.strap(H, c(p), c(q), w, 1, lock(t[0], 0, f, 1), n, seed=8); a.strap("sway_side_" + r, c(q), c(m), w, 1, lock(t[1], 0, f), n, seed=9); a.strap(f"sway_side_{r}_end", c(m), c(e), w, 1, lock(t[2], 4, f), n, seed=10)
        a.strap("sway_locks", (s * 4.5, 31.4, -4.0), (s * 5.0, 22.6 + s * .6, -4.7), 2, 1, lock(LT, 3, f, 3), (s * .6, 0, -1), seed=11)
        # willow twigs that hang from the wreath, and two on the long hair behind
        a.strap("sway_vines_" + r, (s * 6.4, 31.0, -1.6), (s * 8.6, 18.4 - s, -3.0), 5, 0, vine(False, "456"), (s * .45, 0, -1), seed=12); a.strap("sway_vines_" + r, (s * 6.6, 31.6, 1.0), (s * 12.0, 20.6 + s, 1.4), 5, 0, vine(False, "567"), (s * .4, .3, -1), seed=13)
        a.strap("sway_fall", (s * 4.8, 24.4, 6.4), (s * 7.6, 9.8 + 1.5 * s, 10.6), 5, 1, vine((2, 9) if s < 0 else (6,), "567"), (s * .2, 0, 1), seed=14)
        # small deer antlers
        a.strap(H, (s * 3.4, 32.0, .2), (s * 6.8, 34.6, .4), 2, 2, bark, (0, 0, -1), inflate=-.1, seed=15); a.strap(H, (s * 6.6, 34.0, .4), (s * 9.0, 39.6, .9), 1, 1, bark, (0, 0, -1), inflate=.2, seed=16)
        a.strap(H, (s * 5.4, 34.0, .2), (s * 5.0, 38.0, -.7), 1, 1, bark, (0, 0, -1), inflate=.05, seed=17); a.strap(H, (s * 7.6, 36.2, .6), (s * 11.2, 38.2, .2), 1, 1, bark, (0, 0, -1), inflate=.05, seed=18)
        a.strap(H, (s * 10.4, 39.6, .1), (s * 9.4, 36.4, 0), 4, 0, lambda w, h, d: sheet([".6..", "67.5", ".456", "..4."][:h], d), (0, 0, -1), over=0, seed=18)          # a leaf at the tip
        a.strap(H, (s * 4.0, 27.2, -2.8), (s * 9.6, 28.0, -3.6), 3, 1, ear, (0, 0, -1), seed=19)
        a.one("sway_earrings", [s * 5.3 - 1.5, 21.6, -2.4], [3, 4, 0], {"front": [".H.", "G4G", "G5G", ".H."], "back": [".H.", "G4G", "G5G", ".H."]}, 0, seed=20)
    # fringe, parted a little to their left; it ends above the lids
    for p, q, w, t, c in (((.8, 33.2, -4.2), (-2.0, 29.2, -5.0), 2, LT, 2), ((-1.4, 33.0, -4.0), (-4.3, 27.8, -4.7), 2, MD, 3), ((.9, 33.2, -4.2), (1.5, 28.9, -5.2), 2, TIP, 3), ((1.8, 33.0, -4.0), (4.4, 28.0, -4.8), 2, MD, 3)): a.strap(H, p, q, w, 1, lock(t, c, q[0] > 0, 1), (q[0] * .12, .1, -1), seed=22)
    # the wreath of leaves and the white flowers with gold hearts
    W = lambda n, k: ["".join("56.4675.45"[(x + k) % 10] for x in range(n)), "".join("4645.54636"[(x + k) % 10] for x in range(n)), "".join(".4..6..5.."[(x + k) % 10] for x in range(n))]
    a.one(H, [-4, 30, -4], [8, 3, 8], {f: W(8, k) for f, k in (("front", 0), ("back", 3), ("left", 5), ("right", 7))}, .95, seed=23)
    def bloom(c, out, art, heart=True, roll=0):
        n = len(art); r = euler(frame((np.sin(roll), -np.cos(roll), 0), out)); a.one(H, [c[0] - n / 2, c[1] - n / 2, c[2] - .5], [n, n, 1], sheet(art, 1, "."), 0, r, list(c), seed=24)
        if heart: a.one(H, [c[0] - 1, c[1] - 1, c[2] - 1.3], [2, 2, 1], hp.four(lambda w, h: ["yl"[:w] if w > 1 else "o", "oy"[:w] if w > 1 else "o"], 2, 2, 1, "y"), .1, r, list(c), seed=25)
    bloom((-5.0, 32.4, -4.2), (-.45, .6, -1), FLOWER, roll=.3); bloom((-6.6, 28.8, -1.6), (-1, .15, -.75), SMALL, roll=.1); bloom((5.2, 32.0, -4.0), (.55, .6, -1), FLOWER, roll=-.4); bloom((1.2, 32.4, 5.6), (.1, .3, 1), SMALL, False, .5)
    return a.save(NAME + "_parts")

def armour():
    B = (0, 24, 0); a = hp.Kit({"armorBody": (None, B, ""), "sway_pendant": ("armorBody", (0, 12.6, -3), ""), "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "sway_sleeve_r": ("armorRightArm", (-5.5, 16, 1), ""), "sway_sleeve_l": ("armorLeftArm", (5.5, 16, 1), ""),
        "armorRightLeg": (None, (-2, 12, 0), ""), "armorLeftLeg": (None, (2, 12, 0), "")}); T = "armorBody"
    a.one(T, [-4, 21, -2], [8, 3, 4], {"front": ["ge....eg", "gee..eeg", ".geggeg."], "back": ["gggggggg", "eeeeeeee", "eeeeeeee"], "left": ["gggg", "eeee", "eeee"], "right": ["gggg", "eeee", "eeee"]}, .4, seed=2, lift=1)
    # belt of gold twigs, dipping to a point in front, and the hanging leaf jewel
    a.one(T, [-4, 10, -2], [8, 3, 4], {"front": ["gg....gg", "HGggggGH", "..GHHG.."], "back": ["........", "gggggggg", "........"], "left": ["....", "gggg", "...."], "right": ["....", "gggg", "...."]}, .6, seed=4)
    a.strap("sway_pendant", (0, 10.8, -3.5), (0, 3.4, -4.3), 3, 1, lambda w, h, d: sheet([".H.", ".G.", "H5H", "G6G", "G5G", "G4G", ".G.", ".H.", ".l."][:h] + ["..."] * max(0, h - 9), d), (0, 0, -1), seed=5)
    a_down = np.array((0, -.77, .64))                                                      # straight down in the world, seen from an arm that is lifted 40 degrees
    for s in (-1, 1):
        r, arm, leg = ("r", "armorRightArm", "armorRightLeg") if s < 0 else ("l", "armorLeftArm", "armorLeftLeg"); X = -7 if s < 0 else 4; c = lambda x, y, z: (s * x, y, z)
        # off-shoulder: a white frill under a ring of gold twigs and leaves; a loose white sleeve open to both sides
        ring = lambda w, h: ["H.5H.G5H"[:w], "G5GHG6GG"[:w], "wwwwwwww"[:w]]; a.one(arm, [X, 17, -2], [3, 3, 4], hp.four(ring, 3, 3, 4), .75, seed=6)
        a.one(arm, [X, 14, -2], [3, 4, 4], hp.four(lambda w, h: ["w" * w] * 3 + ["g" * w], 3, 4, 4), .5, seed=7)
        for p, L, w, n, sp in (((7.4, 17.0, .4), 11, 6, (s, 0, 0), TWIG), ((5.4, 16.2, 2.4), 9, 4, (0, .64, .77), ((1, 3, "G"), (1, 4, "G"), (2, 5, "G"), (2, 4, "5"), (1, 6, "4")))):
            q = np.array(c(*p)) + a_down * L + (s * .28 * L if w > 5 else 0, 0, 0); a.strap("sway_sleeve_" + r, c(*p), q, w, 1, gown("w", "g", (3, 2, 1, 0, 0, 1) if s < 0 else (1, 0, 0, 1, 2, 3), sp), n, seed=8, lift=1)
        a.one(arm, [X, 13, -2], [3, 1, 4], hp.four(lambda w, h: ["H5HGH5H"[:w]], 3, 1, 4, "G"), .35, seed=9)
        a.one(arm, [X, 11, -4], [3, 1, 3], {"front": ["TST"], "back": ["TST"], "left": ["STT"], "right": ["TTS"], "top": ["STS"] * 3, "bottom": ["TTT"] * 3}, 0, seed=10)      # the fingers, bent up round the seed
        # gown: dark green lengths in front and behind, white veils with a gold hem over the sides; every length goes with its own leg
        a.strap(leg, c(2.2, 12.3, -2.6), c(2.8, .8, -3.9), 5, 1, gown("e", "g", (0,), seam=2), (0, 0, -1), seed=12); a.strap(leg, c(2.2, 12.3, 2.6), c(2.8, .8, 4.0), 5, 1, gown("e", "g", (0,)), (0, 0, 1), seed=13)
        a.strap(leg, c(4.4, 12.4, .4), c(7.0, 1.0, .8), 6, 1, gown("w", "g", (0,), TWIG), (s, .2, 0), seed=14, lift=1); a.strap(leg, c(4.4, 12.6, -2.6), c(6.6, 1.6, -4.4), 4, 1, gown("w", "g", (3, 2, 1, 0) if s > 0 else (0, 1, 2, 3)), (s * .55, 0, -1), seed=15, lift=1)
    return a.save(NAME + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {(p[1] + q[1]) / (p[2] + q[2]):.1%}"); assert n <= 85, "85 cubes are the limit"
