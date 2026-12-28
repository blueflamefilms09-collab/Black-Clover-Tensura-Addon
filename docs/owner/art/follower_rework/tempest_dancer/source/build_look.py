"""Tempest Dancer, new look (PREVIEW, not in the mod): skin, hair, wind rings, dance dress, sashes, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The turned-cube helpers (Kit, strap, frame, euler, four, sheet, strand) are the ones of ../../heavenpiercer/source/build_look.py. The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups."""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model"); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
import importlib.util
import numpy as np
spec = importlib.util.spec_from_file_location("hp_look", os.path.join(HERE, "..", "..", "heavenpiercer", "source", "build_look.py")); hp = importlib.util.module_from_spec(spec); spec.loader.exec_module(hp)
from skin_kit import Skin
from heads import paint_head
Kit, four, sheet, strand, euler, frame = hp.Kit, hp.four, hp.sheet, hp.strand, hp.euler, hp.frame

LIGHT = ["#46e0cf", "#7ff2e2", "#c4fff5"]                                             # turquoise wind light: the glow mask takes these colours and nothing else
RAMP = {"s": ["#7d4230", "#a05c40", "#c07a52", "#d89663", "#ecb280"], "h": ["#1f1035", "#33194f", "#4a2670", "#693a97", "#9560c4"], "g": ["#6e3f16", "#a86a20", "#d99c32", "#f4cc5e", "#ffefa8"],
        "k": ["#180d29", "#251441", "#341d58", "#472a73", "#5e3b91"], "p": ["#43206b", "#5f2f95", "#7f44bd", "#a066db", "#c795f2"], "t": ["#0d4a52", "#157078", "#23988f", "#3dbdb0", "#80e2d4"]}
FLAT = {"D": RAMP["h"][0], "M": RAMP["h"][1], "L": RAMP["h"][2], "S": RAMP["h"][3], "O": RAMP["h"][4], "1": RAMP["p"][0], "2": RAMP["p"][1], "3": RAMP["p"][2], "4": RAMP["p"][3], "5": RAMP["p"][4],
        "6": RAMP["k"][0], "7": RAMP["k"][1], "8": RAMP["k"][2], "9": RAMP["k"][3], "a": RAMP["t"][0], "b": RAMP["t"][1], "c": RAMP["t"][2], "d": RAMP["t"][3], "e": RAMP["t"][4],
        "A": RAMP["g"][0], "B": RAMP["g"][1], "C": RAMP["g"][2], "E": RAMP["g"][3], "F": RAMP["g"][4], "x": LIGHT[0], "y": LIGHT[1], "z": LIGHT[2]}
hp.OUT, hp.LIGHT, hp.CRYSTAL = OUT, LIGHT, []; hp.MATS.clear(); hp.MATS.update(RAMP | {k: [v] * 5 for k, v in FLAT.items()}); MATS = hp.MATS

# ------------------------------------------------------------------ skin
def rows(s, part, face, art, over=False):
    for y, r in enumerate(art):
        for x, m in enumerate(r):
            if m != ".": s.px(part, face, x, y, FLAT.get(m) or SK[m], over)
SK = {"!": RAMP["s"][1], "-": RAMP["s"][2], "=": RAMP["s"][3], "+": RAMP["s"][4]}                                                                    # skin: shadow, middle, light, shine
def skin():
    s = Skin(RAMP, slim=True); paint_head(s, "hinata", "#0f7f86", "#4fe0d2", "#1c0d30", "#cfc6dc")
    for y in range(8):
        for x in range(8): s.px("head", "front", x, y, None, over=True); s.px("head", "front", x, y, SK["-" if x in (0, 7) or y == 7 else "="])
    rows(s, "head", "front", ["MLMLLMLM", "MM!--!MM", "M-====-M"])                                      # the forehead stays open
    for m, x in ((-1, 7), (1, 0)):                                                    # their own eyes on the fixed head: a long dark lash, white outside, turquoise inside
        X = lambda i: x + m * i
        for i, y, c in ((1, 3, "#1c0d30"), (2, 3, "#1c0d30"), (0, 4, "#1c0d30"), (1, 4, "#f6f1ff"), (2, 4, "#128a8c"), (1, 5, "#dcd3ea"), (2, 5, "#4fe0d2")): s.px("head", "front", X(i), y, c)
    for x, c in ((3, "#a05a45"), (4, "#9a4a42"), (5, "#a05a45")): s.px("head", "front", x, 6, c)
    rag = {"right": (8, 8, 7, 7, 5, 3, 3, 4), "left": (4, 3, 3, 5, 7, 7, 8, 8), "back": (6, 7, 7, 8, 8, 7, 7, 6)}
    for f, r in rag.items():
        for x in range(8):
            for y in range(8):
                hair = y < r[x]; s.px("head", f, x, y, FLAT["MLMDMLMD"[x]] if hair else SK["-"]); s.px("head", f, x, y, FLAT["LSLMLSLM"[x]] if hair and x % 2 and 0 < y < r[x] - 1 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, FLAT["MLMLLMLM"[x]]); s.px("head", "top", x, y, None, over=True)
    # a high collar, a plum bodice that closes over chest and belly, gold seams, a turquoise stone; below it a violet wrap crossed with gold
    rows(s, "body", "front", ["=9CCCC9=", "+88CC88+", "98822889", "93344339", "93433439", "82322328", "78833887", "78899887", "87988978", "88799788", "87777778", "CCCCCCCC"])
    rows(s, "body", "back", ["-8CCCC8-", "=87CC78=", "87788778", "88788788", "88788788", "87788778", "88788788", "88788788", "78877887", "87788778", "87777778", "CCCCCCCC"])
    for f in ("right", "left"): rows(s, "body", f, ["-==-", "-==-", "8998", "9339", "9339", "8228", "7887", "7887", "7887", "7887", "7777", "CCCC"])
    s.cap("body", "top", ["kkkkkkkk", "sskkkkss", "sskkkkss", "ssggggss"]); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    # arms (3 wide): bare shoulder, plum and gold upper band, bare elbow, long fingerless glove, dark nails on the hand
    for a in ("arm_r", "arm_l"):
        for f in ("front", "back", "right", "left"):
            n = 3 if f in ("front", "back") else 4
            W3 = ["=+=", "=+=", "-==", "888", "-=-", "-==", "-=-", "CEC", "898", "797", "8C8", "-=-"]; W4 = ["=++=", "=++=", "-==-", "8888", "-==-", "-==-", "-==-", "CEEC", "8998", "7997", "8CC8", "-==-"]; A = W3 if n == 3 else W4
            rows(s, a, f, A)
        s.cap(a, "top", ["sss"] * 4, mirror=False); s.cap(a, "bottom", ["sss"] * 4, mirror=False)
    # wide violet trousers with a gold seam outside, turquoise band, dark slippers with gold
    F4 = {"front": "abcb", "back": "abba", "right": "bccb", "left": "aaaa"}
    for l in ("leg_r", "leg_l"):
        for f, c in F4.items():
            f2 = {"right": "left", "left": "right"}.get(f, f) if l == "leg_l" else f; c2 = c[::-1] if l == "leg_l" else c
            rows(s, l, f2, [c2] * 3 + [c2] * 4 + ["CEEC", "7887", "8CC8" if f == "front" else "7887", "7887", "BCCB"])
        s.cap(l, "top", ["tttt"] * 4, mirror=False); s.cap(l, "bottom", ["kkkk"] * 4, mirror=False)
    s.strip("body", ["....|........|....|........"] * 11 + ["gggg|gggggggg|gggg|gggggggg"], over=True, seed=9, folds=0)
    s.save(os.path.join(OUT, "tempest_dancer.png"))

# ------------------------------------------------------------------ cloth and metal pictures
def cloth(body="23432", tip=(1, 0, 0, 1), trim="", inside="1", eye=False):
    """silk: folds as clean columns, a gold line on both edges and along the slanted hem, `eye` = the peacock mark of the card near the hem (turquoise in gold)"""
    def fn(a, b, front):
        t = [tip[round(i * (len(tip) - 1) / max(1, a - 1))] for i in range(a)]; R = [[(body[round(x * (len(body) - 1) / max(1, a - 1))] if front else inside) for x in range(a)] for _ in range(b)]
        if trim:
            for y in range(b): R[y][0] = trim
        for x in range(a):
            R[b - 1 - t[x]][x] = "E" if front else "B"
            for y in range(b - t[x], b): R[y][x] = "."
        if eye and front and a > 4 and b > 6:
            m, h = a // 2, b - 4 - min(t)
            for x, y, c in ((m, h, "d"), (m, h - 1, "C"), (m - 1, h, "C"), (m + 1, h, "C"), (m, h + 1, "C")): R[y][x] = c
        return ["".join(r) for r in R]
    def art(w, h, d): o, i = fn(w, h, True), [r[::-1] for r in fn(w, h, False)]; return {"front": o, "back": i, "right": [r[0] * d for r in o], "left": [r[-1] * d for r in o], "top": [o[0]] * d}
    return art
GEM = lambda R: {"top": R, "bottom": [r.replace("x", "d").replace("y", "e") for r in R]}
RING = (((7, 1, 5), {**GEM(["yy...yy", *["y.....y"] * 3, "yy...yy"]), "front": ["yy...yy"], "back": ["yy...yy"], "left": ["yyyyy"], "right": ["yyyyy"]}), ((5, 1, 7), {**GEM(["yyyyy", *["....."] * 5, "yyyyy"]), "front": ["yyyyy"], "back": ["yyyyy"], "left": ["x.....x"], "right": ["x.....x"]}))      # one ring, closed all round, corners cut: two crossed cubes

WIND = (((-6.4, 38.7, 9.2), (-1, .1, .1)), ((-13.7, 23.6, 11.2), (.05, -1, 0)))                       # middle and direction of the hair there
def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP, ""), "sway_tail": ("x_head", (0, 33, 4.5), ""), "sway_tail_low": ("sway_tail", (-13.4, 32.5, 10), ""), "sway_locks": ("x_head", (0, 31, -4), ""), "sway_tassel": ("x_head", (-3.4, 32.6, 4.6), ""), "sway_earrings": ("x_head", (0, 26, 0), ""),
             **{f"float_ring_{i}": (("sway_tail", "sway_tail_low")[i], WIND[i][0], "") for i in (0, 1)}}); H = "x_head"
    # ---- fringe: swept to their left from a parting over the right eye, ends above the brows; a long thin lock beside each cheek
    for i, (p, q, w, t, c, fl) in enumerate((((-1.4, 32.5, -4.4), (-3.7, 29.6, -5.0), 2, "mid", 2, False), ((-.2, 32.6, -4.5), (.9, 30.0, -5.1), 3, "light", 2, True), ((2.2, 32.6, -4.4), (3.8, 29.0, -5.0), 2, "mid", 2, True))): a.strap(H, p, q, w, 1, strand(t, False, c, fl), seed=i + 2)
    for s, y in ((-1, 23.6), (1, 21.6)): a.strap("sway_locks", (s * 4.3, 32.0, -3.6), (s * 5.1, 26.6, -4.1), 2, 1, strand("mid"), (s * .7, 0, -1), seed=8); a.strap("sway_locks", (s * 5.0, 27.2, -4.1), (s * 5.7, y, -4.4), 1, 1, strand("light"), (s * .7, 0, -1), seed=9)
    # ---- hair combed up over the crown into the clasp
    for i, (p, q, w, t) in enumerate((((-2.8, 32.4, -4.3), (-1.4, 33.5, 4.6), 3, "mid"), ((2.8, 32.4, -4.3), (1.4, 33.5, 4.6), 3, "mid"), ((0, 32.7, -4.4), (0, 34.1, 4.8), 3, "light"))): a.strap(H, p, q, w, 1, strand(t), (0, 1, 0), seed=i + 12)
    # ---- the gold crown clasp: a cuff round the root of the tail with three points, a turquoise stone, and the tassels of the card on their right
    a.one(H, [-2.5, 31.8, 3.6], [5, 3, 4], four(lambda w, h: ["E" * w, "C" + "B" * (w - 2) + "C", "C" * w], 5, 3, 4, "C"), .2, [-30, 0, 14], [0, 33.2, 5.4], seed=20)
    a.one(H, [-3.5, 33.6, 2.6], [7, 4, 1], sheet(["...E...", ".E.C.E.", "ECCdCCE", "CCBdBCC"], 1), .05, [-18, 0, 0], [0, 33.6, 3.1], seed=21)
    for p, q in (((-3.4, 32.8, 4.6), (-5.6, 26.6, 5.6)),): a.strap("sway_tassel", p, q, 2, 1, lambda w, h, d: four(lambda n, b: ["." * (n - 1) + "C" if y < b - 4 else "E" * n if y == b - 4 else ("cd" if y < b - 1 else "bc")[:n] for y in range(b)], w, h, d), seed=22)
    for s in (-1, 1): a.one("sway_earrings", [s * 4.8 - .5, 24.1, -1.4], [1, 4, 1], four(lambda w, h: ["C", "E", "d", "b"], 1, 4, 1, "C"), -.1, seed=25)
    # ---- the high ponytail: two ropes of hair twisted round one another, up, over to their right and down to the knee; loose ends
    T, U = "sway_tail", "sway_tail_low"
    A = [(0, 33.4, 5.0), (-1.4, 37.6, 7.0), (-5.6, 40.0, 8.4), (-10.6, 38.4, 9.4), (-13.6, 33.0, 10.2), (-14.4, 26.0, 10.8), (-13.2, 19.4, 11.2), (-14.6, 12.6, 11.8), (-18.2, 7.4, 12.4)]
    B = [(.2, 33.2, 5.8), (-.2, 36.0, 8.8), (-4.6, 37.6, 10.0), (-9.4, 36.2, 7.8), (-12.0, 31.4, 8.8), (-12.6, 25.0, 12.2), (-14.6, 17.6, 10.2)]
    for pts, w, tones, sd in ((A, (3, 4, 5, 5, 5, 4, 4, 3), ("light", "light", "light", "mid", "light", "mid", "light", "mid"), 30), (B, (3, 4, 4, 4, 4, 4), ("mid", "dark", "mid", "dark", "mid", "dark"), 40)):
        for j in range(len(w)):
            end = j == len(w) - 1; tw = np.radians(35 * j + (0 if sd == 30 else 90)); a.strap(T if j < 4 else U, pts[j], pts[j + 1], w[j], 1 if end or w[j] == 3 else 2, strand(tones[j], j in (2, 4), 4 if end else 0, sd == 40), (-.5 * np.cos(tw), .4, 1), over=1.0, seed=sd)
    a.strap(T, (-9.6, 38.6, 9.2), (-16.4, 38.4, 9.8), 2, 1, strand("mid", False, 4), (0, .5, 1), seed=50)
    # ---- two closed rings of wind round the tail: the only thing on the body that gives light
    for i, (c, d) in enumerate(WIND):
        for n, art in RING: a.one(f"float_ring_{i}", [c[0] - n[0] / 2, c[1] - .5, c[2] - n[2] / 2], n, art, .3, euler(frame(d, (0, .4, 1))), list(c), seed=60)
    return a.save("tempest_dancer_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B, ""), "sway_skirt": ("armorBody", (0, 12, 2), ""), "sway_skirt_front": ("armorBody", (0, 12, -2.6), ""), "sway_chain": ("armorBody", (-4.6, 11, -2), ""), "sway_sash": ("armorBody", (2, 13, 3), ""), "sway_sash_end": ("sway_sash", (11, 13, 8), ""),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightLeg": (None, (-1.9, 12, 0), ""), "armorLeftLeg": (None, (1.9, 12, 0), "")}); T = "armorBody"
    # ---- bodice shell: gold seams stand off the plum cloth; the stone on its chain over the breastbone
    E8 = "........"; f = [E8, "C......C", ".C....C.", E8, E8, "C......C", ".CC..CC.", "...EE...", "...CC...", "....d...", E8, E8]; b = [E8, "C......C", ".C....C.", "..C..C..", "...CC...", "...CC...", "..C..C..", ".C....C.", "C......C"] + [E8] * 3
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": f, "back": b, "left": ["....", "C..C"] + ["...."] * 3 + ["CCCC", "...."] + ["...."] * 5, "right": ["....", "C..C"] + ["...."] * 3 + ["CCCC", "...."] + ["...."] * 5}, .35, seed=4)
    a.one(T, [-3, 22.4, -2.5], [6, 2, 5], four(lambda w, h: ["C" * w, "9" * w], 6, 2, 5), .2, seed=5)
    a.one(T, [-1, 20.6, -3.4], [2, 2, 1], {"front": ["dc", "cb"], "top": ["EE"], "bottom": ["CC"], "left": ["C", "C"], "right": ["E", "C"]}, -.05, [0, 0, 45], [0, 21.6, -2.9], seed=6)
    # ---- the girdle, and on their right hip the big gold plate of the card with its stone, drops and chains
    a.one(T, [-4, 10, -2], [8, 3, 4], four(lambda w, h: ["C" * w, ("8d8898d8" if w == 8 else "8d88"), "B" * w], 8, 3, 4), .75, seed=10)
    a.one(T, [-1.5, 9.4, -3.9], [3, 4, 1], sheet([".E.", "EdE", "CbC", ".C."], 1), .1, seed=11)
    hip = lambda w, h, d: {"front": ["..EFE..", "ECCdCCE", "CECdCEC", "BCCbCCB", ".BCCCB.", "..BCB.."], "back": ["..CCC..", *["CBBBBBC"] * 3, ".BBBBB.", "..BBB.."], "left": ["C"] * 6, "right": ["C"] * 6, "top": ["CCCCCCC"]}
    a.strap(T, (-5.5, 13.4, -.4), (-7.9, 8.1, -.8), 7, 1, hip, (-1, .1, -.45), over=.3, seed=12)
    drop = lambda k: lambda w, h, d: four(lambda n, b: ["C" if y % 2 else "E" for y in range(b - 3)] + k, 1, h, 1, "C")
    for p, q, k in (((-8.7, 8.6, 1.2), (-9.9, 3.4, 1.4), ["E", "d", "c"]), ((-8.1, 8.0, -1.6), (-9.2, 1.8, -2.4), ["d", "c", "b"])): a.strap("sway_chain", p, q, 1, 1, drop(k), seed=14)
    # ---- the skirt: violet silk open over their left leg, longer towards the back, a turquoise under-layer
    a.strap("sway_skirt_front", (-2.9, 11.2, -2.9), (-5.2, 3.8, -6.0), 5, 1, cloth("23454", (3, 2, 1, 0), eye=True), (-.25, .2, -1), seed=20)
    a.strap("sway_skirt_front", (.7, 11.2, -3.0), (.4, 2.8, -5.2), 3, 1, cloth("898", (1, 0, 1), inside="6"), (0, .1, -1), seed=21)
    a.strap("sway_skirt", (-5.0, 11.4, 1.2), (-9.6, 3.2, 2.8), 5, 1, cloth("12343", (0, 1, 2, 3), eye=True), (-1, .2, .3), seed=23); a.strap("sway_skirt", (4.8, 11.4, 1.0), (8.8, 4.6, 2.2), 5, 1, cloth("34321", (2, 1, 0, 0), eye=True), (1, .2, .2), seed=24)
    for x, x2, z2, w, bd in ((-2.4, -5.0, 8.4, 5, "12332"), (2.4, 4.6, 8.0, 5, "23321")): a.strap("sway_skirt", (x, 11.4, 2.8), (x2, 1.6, z2), w, 1, cloth(bd, (0, 1, 1, 2) if x > 0 else (2, 1, 1, 0), eye=True), (0, .2, 1), seed=25)
    # ---- the long sashes: knotted at the back, carried off to their left by a wind nobody else feels
    S, E = "sway_sash", "sway_sash_end"; a.one(T, [-2, 11.6, 2.8], [4, 3, 2], four(lambda w, h: ["4" * w, "3E" * (w // 2) + "3" * (w % 2), "2" * w], 4, 3, 2, "4"), .1, [0, 0, 8], [0, 13, 3.8], seed=30)
    for pts, w, bd, sd in (([(1.4, 13.2, 4.2), (6.4, 15.0, 7.4), (11.6, 13.6, 8.6), (16.4, 15.6, 9.0), (21.4, 19.6, 9.4)], (3, 3, 4, 5), "C345", 31), ([(1.4, 12.4, 4.4), (6.6, 10.4, 8.6), (11.6, 6.4, 10.0), (16.6, 6.2, 10.8), (21.2, 9.6, 11.0)], (3, 3, 4, 4), "C234", 36)):
        for j in range(4):
            end = j == 3; g = cloth(bd, (3, 2, 1, 0, 0), eye=True, inside="2") if end else (lambda w_, h, d, bd=bd: four(lambda n, b: ["".join(bd[round(x * (len(bd) - 1) / max(1, n - 1))] for x in range(n)) if n > 1 else bd[2]] * b, w_, h, d, bd[2]))
            a.strap(S if j < 2 else E, pts[j], pts[j + 1], w[j], 1, g, ((-.2, .1, -.1, .2)[j], (.35, -.2, .25, -.3)[j], -1), over=.8, seed=sd + j)
    # ---- arms: a gold upper arm ring with a point, a winged glove cuff
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        X = -7 if s < 0 else 4; a.one(b, [X, 18.6, -2], [3, 3, 4], {k: ["E" * w, ("8d8" if w == 3 else "8998"), "9" * w] for k, w in (("front", 3), ("back", 3), ("left", 4), ("right", 4))}, .35, seed=50)
        # ---- wide dancer's trousers: narrow at the thigh, a full puff over the shin, gold cuff with bells, slippers with a turned-up toe
        L = "armorRightLeg" if s < 0 else "armorLeftLeg"; o = (lambda x, w: x if s < 0 else -x - w)
        puff = lambda w, h: [("bcdcbcd"[:w] if y < h - 1 else "aabbbaa"[:w]) for y in range(h)]
        a.one(L, [o(-6.3, 6), 2.6, -3.5], [6, 7, 7], four(puff, 6, 7, 7, "c"), .05, seed=54)
        a.one(L, [o(-4, 4), 1.2, -2], [4, 2, 4], four(lambda w, h: ["E" * w, "CB" * (w // 2)], 4, 2, 4, "C"), .5, seed=56); a.one(L, [o(-3.5, 3), -.1, -3.6], [3, 2, 2], {"front": [".E.", "8C8"], "top": ["898", ".E."], "left": ["C8", "88"], "right": ["8C", "88"], "bottom": ["777"] * 2}, .1, seed=57)
    return a.save("tempest_dancer_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}"); assert n <= 65, "65 cubes were allowed for this look"; assert g < .05
