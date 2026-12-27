"""Dusk Acolyte, new look (PREVIEW, not in the mod): skin, hair, crescent circlet, veil, robes, the light moth, glow masks, and the GROUPS line for the mod's baker.
Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback): not Blender, not Blockbench.   python3 -B build_look.py   -> ../model/ and groups.txt
The model faces -z, their right hand is -x, 1 texel = 1 unit. The whole card is mirrored, because in the mod the staff belongs in the right hand."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "dusk_acolyte"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour, hexrgb
from heads import paint_head

WARM = ["#f2a25c", "#ffc07a", "#ffd9a0", "#ffedc8", "#fffaec"]                                   # the light of the moth: the only thing in the glow mask
# s skin, h hair, n dusk indigo, k the dark under-robe, b bright sash blue, l pale lavender cloth, m silver-bronze, c ice crystal; e = stitching on pale cloth, u v = the veil growing thin
MATS = {"s": ["#b98a8c", "#d3a6a0", "#e8c3b8", "#f4d8cc", "#fdeade"], "h": ["#7d7cae", "#9c9cca", "#bdbee2", "#d9daf3", "#f3f3ff"], "n": ["#262a5c", "#333873", "#444a8e", "#585fa8", "#7078c2"], "p": ["#4f558f", "#646aa9", "#7c82c3", "#979ed9", "#b6bcee"],
        "k": ["#14163a", "#1b1e4a", "#24285c", "#30356f", "#3f4584"], "b": ["#2b3c98", "#3a50b8", "#4c67d4", "#6a86e8", "#94abf6"], "l": ["#8688bd", "#a3a6d4", "#bfc2e8", "#d8daf6", "#eeeffe"],
        "m": ["#75667a", "#9f8e98", "#c8b6b6", "#e6d6ce", "#fcf2e8"], "c": ["#5f86d8", "#86aef0", "#b4d4fb", "#dcefff", "#ffffff"], "x": WARM, "u": ["#4d5599", "#5b64ab", "#6b75bd", "#7f89cf", "#969fde"], "v": ["#7d87c6", "#8f99d5", "#a4ade2", "#bac2ee", "#d2d8f8"]}
for q, c in {"D": "#8180b4", "M": "#a9aad6", "L": "#c9cbea", "S": "#eceefd", "e": "#8689c2", "o": WARM[0], "y": WARM[2], "g": "#f0e2d8", "a": "#cdbdbe", "d": "#a08f9b", "N": "#2f3470", "U": "#5a63ab", "V": "#8a95d2"}.items(): MATS[q] = [c] * 5             # hair in flat strands, stitching, flat metal in three steps

def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#3e4cae", "#7f95f0", "#4c4a80", "#cfcbe2"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):                                                             # calm face: one light tone, shaded sides and jaw; a small smile
        for x in range(8):
            if y > 1: F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
            if y > 0: s.px("head", "front", x, y, None, over=True)
    s.eyes("#4a5cc8", "#93aafa", "#6a67a2", shadow="#e4e0f2")
    for x in (1, 6): F(x, 6, "#efbcb2")
    F(3, 6, ("s", 1)); F(4, 6, ("s", 1))
    K = "kkkk|kkkkkkkk|kkkk|kkkkkkkk"; N = "nnnn|nnnnnnnn|nnnn|nnnnnnnn"; O = "....|........|....|........"
    s.strip("body", [K] + [N] * 9 + [K] * 2, seed=11); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    for y in range(1, 10): s.px("body", "front", 2, y, ("m", 2)); s.px("body", "front", 3, y, ("k", 1))                        # the robe closes a little off the middle
    for x, y in ((3, 0), (4, 0)): s.px("body", "front", x, y, ("s", 2))                                                          # a finger of throat between the collar's ends
    s.strip("body", [O] * 9 + ["....|........|....|........"] + ["mmmm|mmmmmmmm|mmmm|mmmmmmmm"] + [O], over=True, seed=9)
    A = "nnnn|nnnn|nnnn|nnnn"; s.strip("arm_r", [A] * 6 + ["llll|llll|llll|llll"] * 2 + ["mmmm|mmmm|mmmm|mmmm"] + ["ssss|ssss|ssss|ssss"] * 3, seed=5, folds=.2); s.cap("arm_r", "top", ["nnnn"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    E = "....|....|....|...."; s.strip("arm_r", [E] * 5 + ["mmmm|mmmm|mmmm|mmmm"] + [E] * 6, over=True, seed=4)
    L = "kkkk|kkkk|kkkk|kkkk"; s.strip("leg_r", [L] * 7 + ["mmmm|mmmm|mmmm|mmmm"] + ["nnnn|nnnn|nnnn|nnnn"] * 3 + [L], seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [E] * 7 + ["n..n|n..n|n..n|nnnn", "....|.m..|....|...."] + [E] * 2 + ["nnnn|mmmm|nnnn|nnnn"], over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    groups = []                                                                    # (name, file, bone, first, last, g(...) options)
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def group(self, name, bone, build, opts): n = len(self.cubes[bone]); build(); Kit.groups.append((name, bone, n, len(self.cubes[bone]) - 1, opts))
    def out(self, kind):
        stem = os.path.join(OUT, f"{ID}_{kind}"); self.save(stem, kit=kind == "parts"); hot = {hexrgb(c) for c in WARM}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture; each edge follows the first / last pixel of the row, so points are clean"""
    w = len(rows[0]); return {"front": rows, "back": [r[::-1] for r in (back or rows)], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * w] * d, "bottom": [(rows[-1]) if d == 1 else "." * w] * d} if top else {})
def lock(tone="MLM", cut=2, flip=False, shine=0):
    """one lock of hair: a light middle between darker edges, a slanted point, a short shine where it bends"""
    def fn(w, h, d):
        e, c = tone[0], tone[1]; R = [[c if 0 < x < w - 1 or (w == 2 and x == 0) else e for x in range(w)] for _ in range(h)]
        for x in range(w):
            if shine: R[min(h - 1, shine + x % 2)][x] = "S"
            for y in range(h - min(h - 1, round(cut * x / max(1, w - 1))), h): R[y][x] = "."
        return sheet(["".join(r[::-1] if flip else r) for r in R], d, e)
    return fn
def steps(miss, c, h):
    """first and last pixel of the metal hem in column c: it reaches up to its neighbours' hems, so a slanted edge never falls apart into loose pixels"""
    M = [miss[i % len(miss)] for i in range(max(0, c - 1), c + 2) if i < len(miss)]; e = h - 1 - miss[c % len(miss)]; return min(e, h - 1 - max(M)), e
def hemmed(m, miss, folds=""):
    """one side of a shell: pointed hem in metal, darker fold columns"""
    return lambda w, h: ["".join("." if y > steps(miss, c, h)[1] else "m" if y >= steps(miss, c, h)[0] else (folds or m * w)[c] for c in range(w)) for y in range(h)]
FOLD = {"n": "N", "u": "U", "v": "V"}
def cloth(m, miss, pattern=(), stitch="m", edge="m", inn=None, sides="", fade=None, flipback=True):
    """hanging cloth, painted on both faces: miss[c] pixels cut away under column c, a metal hem, `sides` = l r edges in metal too, stitched pattern, fade = the letters it changes to towards the hem"""
    def fn(w, h, d):
        def face(q):
            R = [[q] * w for _ in range(h)]
            for y in range(h):
                for x in range(w):
                    if fade and q == m: t = (y + ((x + y) % 2) * 1.2) / h * (len(fade) + 1); R[y][x] = (m + fade)[min(len(fade), int(t))]; R[y][x] = FOLD[R[y][x]] if x % 3 == 1 else R[y][x]
            for x, y in pattern:
                if x < w and y < h: R[y][x] = stitch
            for c in range(w):
                top, b = steps(miss, c, h)
                if ("l" in sides and c == 0) or ("r" in sides and c == w - 1):
                    for y in range(b): R[y][c] = edge
                for y in range(top, b + 1): R[y][c] = edge
                for y in range(b + 1, h): R[y][c] = "."
            return ["".join(r) for r in R]
        return sheet(face(m), d, m, face(inn) if inn else None)
    return fn
def ring4(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
VINE = [(1, 1), (2, 2), (1, 3), (2, 4), (1, 5), (2, 6), (1, 7), (2, 8), (1, 9)]

def parts():
    a = Kit(MATS); H, B = "armorHead", "armorBody"; S = a.strap
    # ---- hair: short, silver, parted. One thin lock falls between the eyes, the others beside them
    S(H, (1.0, 32.4, -4.7), (.1, 28.5, -5.3), 2, 1, lock("LSL", 2, True), over=0, seed=2)
    S(H, (-.5, 32.4, -4.6), (-1.7, 29.2, -5.1), 2, 1, lock("DMD", 2, False), over=0, seed=2); S(H, (2.3, 32.4, -4.6), (2.9, 29.6, -5.05), 2, 1, lock("DMD", 2, True), over=0, seed=2)
    S(H, (-2.0, 32.7, -4.4), (-4.1, 28.3, -4.8), 3, 1, lock("MLM", 3, False, 1), (-.15, 0, -1), 0, seed=3); S(H, (2.6, 32.7, -4.4), (4.3, 28.6, -4.8), 3, 1, lock("MLM", 3, True, 1), (.15, 0, -1), 0, seed=4)
    for s in (-1, 1):
        S(H, (s * 4.4, 31.8, -3.9), (s * 5.1, 25.0 + (s > 0) * .8, -4.5), 2, 2, lock("DMD", 2, s < 0, 2), (s * .5, 0, -1), 0, seed=5)
        S(H, (s * 4.8, 31.4, -1.9), (s * 6.1, 24.4, -2.4), 3, 1, lock("MLM", 3, s > 0, 2), (s, 0, -.35), 0, seed=6)
        S(H, (s * 2.1, 32.8, -4.6), (s * 2.3, 33.3, .4), 4, 1, lock("MLM", 0, s < 0, 2), (0, 1, 0), 0, seed=7)
    # ---- the circlet, a star of crystal in its middle, and the two horns of a crescent moon: a broad one with openwork on their left, a slim one on their right
    a.one(H, [-5, 31, -5], [10, 2, 8], {"front": [".mmmmmmmm.", "mm......mm"], "right": ["mmmmmmmm", "........"], "left": ["mmmmmmmm", "........"]}, .12, seed=9, lift=1)
    a.one(H, [-1.5, 31.3, -5.8], [3, 4, 1], sheet([".g.", "gcg", ".m.", ".m."], 1, "."), -.1, seed=10, lift=1)
    def crescent(s, pts, arts): [S(H, pts[i + 1], pts[i], len(r[0]), 1, (lambda r: lambda w, h, d: sheet([q if s > 0 else q[::-1] for q in (r + [r[-1]] * h)[:h]], d, "m"))(r), (0, 0, -1), .5, seed=11 + i, lift=1) for i, r in enumerate(arts)]
    def moon(x0, w):
        """one leaning crescent, open at the top, cut out of two circles; its middle lies behind the head, so it is made as two plates. Light outer edge, dark inlay, middle tone inside"""
        R = []
        for y in range(43, 30, -1):
            row = []
            for x in range(x0, x0 + w): c = lambda x, y: math.hypot(x + .5 - .5, y + .5 - 37) < 8.6 and math.hypot(x + .5 + .3, y + .5 - 38.3) > 6.8; row.append("." if not c(x, y) else "g" if not c(x + (1 if x0 > 0 else -1), y) or (y < 38 and not c(x, y - 1)) else "a" if not c(x - (1 if x0 > 0 else -1), y) else "d")
            R.append("".join(row))
        return R
    for s, x0, w in ((1, 2, 8), (-1, -9, 7)): a.one(H, [x0, 31, -4.7], [w, 13, 1], sheet(moon(x0, w), 1, "."), -.15, seed=11, lift=1)
    drop = [".g.", "gcg", ".g.", ".m.", ".m.", ".c.", ".c.", ".m.", ".b."]
    for s, n in ((1, "drop_l"), (-1, "drop_r")): a.group("drops", H, lambda: a.one(H, [s * 6.1 - 1.5, 22.6, -4.4], [3, 9, 1], sheet(drop, 1, "."), 0, [0, -s * 38, 0], [s * 6.1, 31, -3.9], seed=16, lift=1), f"(5, 0, {4 * s}), {42 + 4 * (s > 0)}, pivot=({s * 6.1}, 30.6, -3.9)")
    # ---- the veil: a thin hood that sits behind the band, and a fall of cloth beside each cheek
    side = ["mnnNnnNn"] * 7 + ["muuUuuUu"] + ["mvvVvvVv"]; a.one(H, [-5, 24, -2], [10, 9, 8], {"top": ["n" * 10] * 7 + ["m" * 10], "back": ["nnNnnnnNnn"] * 6 + ["nnNnuunNnn", "uuUuuuuUuu", "vvVvvvvVvv"], "right": [r[::-1] for r in side], "left": side}, .35, seed=20)
    for s in (-1, 1): a.group("veil", H, lambda: S(H, (s * 5.7, 32.6, .6), (s * 8.4, 20.4, 2.2), 5, 1, cloth("n", [3, 2, 1, 0, 1] if s < 0 else [1, 0, 1, 2, 3], [(2, 9), (1, 8), (3, 8), (2, 7)], fade="uv", sides="l" if s > 0 else "r"), (s, .1, -.35), seed=21), f"(3, 0, {4 * s}), {78 + 6 * (s > 0)}, out=1")
    for x, w, m, f in ((0, 8, [3, 2, 1, 0, 0, 1, 2, 3], 0), (-4.4, 5, [2, 1, 0, 1, 2], -.8), (4.4, 5, [2, 1, 0, 1, 2], .8)): S(H, (x, 33.4 - abs(x) * .1, 3.6 - abs(x) * .25), (x * 1.35, 23.4 + abs(x) * .3, 8.4 - abs(x) * .5), w, 1, cloth("n", m, edge="m", fade="u"), (f, .3, 1), seed=22, inflate=-.02 * abs(x))      # the hood hangs away from the head in three folds
    # ---- behind the back it falls to the calves in three bent lengths, dark at the neck, thin and pale at the hem. On the body, so a nod does not swing it
    star = [(2, 5), (2, 6), (1, 7), (2, 7), (3, 7), (2, 8), (2, 9)]
    for i, (n, w, pts) in enumerate((("m", 6, ((0, 25.4, 5.5), (0, 14.6, 7.4), (0, 3.6, 10))), ("r", 5, ((-3.8, 24.8, 5.0), (-6.2, 14.4, 6.6), (-9.4, 4.4, 8.8))), ("l", 5, ((3.8, 24.8, 5.0), (6.2, 14.4, 6.6), (9.6, 3.6, 9.2))))):
        fr = (pts[0][0] * .06, 0, 1); a.group("veil", B, lambda: (S(B, pts[0], pts[1], w, 1, lambda w, h, d: sheet(["".join("NU"[y > h * .7] if x % 3 == 1 else "nu"[y > h * .7] for x in range(w)) for y in range(h)], d, "n"), fr, seed=24 + i, inflate=.02 * i),
            S(B, pts[1], pts[2], w, 1, cloth("u", ([2, 1, 0, 0, 1, 2], [0, 0, 1, 2, 3], [3, 2, 1, 0, 0])[i], star, "l" if i else "g", fade="v", sides=("lr", "r", "l")[i]), fr, seed=28 + i, inflate=.02 * i)), f"(4, 0, {(0, -2, 2)[i]}), {(84, 76, 92)[i]}, {(0, 8, 17)[i]}, out=1, walk=(4, (10, 0, 0), 1)")
    return a.out("parts")

def armour():
    a = Kit(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; S = a.strap
    # ---- the standing collar, open in front, and the pointed shoulder cape in three pieces (the outer two ride on the arms)
    def flap(s): return lambda w, h, d: (lambda R: sheet(R, d, "m") | {"left": ["m"] + ["n"] * (h - 1), "right": ["m"] + ["n"] * (h - 1)})([r if s > 0 else r[::-1] for r in ["mmmm", "mnnn", "mngn", "mncn", "mngn", "mnnn"][:h]])
    for s in (-1, 1): S(B, (s * 4.9, 25.5, -3.9), (s * 4.0, 21.4, -3.2), 4, 1, flap(s), (s * .42, .1, -1), 0, seed=2)
    a.one(B, [-4, 17, -2], [8, 7, 4], ring4(lambda w, h: hemmed("p", [2, 1, 1, 0, 0, 1, 1, 2] if w == 8 else [1, 0, 0, 1])(w, h), 8, 7, 4) | {"top": ["pppppppp"] * 4}, .75, seed=3)
    for s, b in ((-1, RA), (1, LA)):
        a.one(b, [-8.5 if s < 0 else 3.5, 18.4, -2.5], [5, 6, 5], ring4(hemmed("p", [1, 1, 0, 1, 1]), 5, 6, 5) | {"top": ["ppppp"] * 5}, .42, [0, 0, s * -7], [s * 5, 23, 0], seed=4)
        # the wide sleeve: a cuff round the wrist, and the long bag of cloth that hangs from it when the arm is raised
        a.one(b, [-8 if s < 0 else 4, 14, -2], [4, 6, 4], ring4(lambda w, h: ["nnnn"] * 3 + ["llll", "llll", "mmmm"], 4, 6, 4), .55, seed=6)
        cut = [0, 1, 3]; R = ["".join("." if y < c else "m" if y == 6 or i == 2 else "l" if y > 3 else "n" for i, c in enumerate(cut)) for y in range(7)]
        a.group("sleeve", b, lambda: a.one(b, [-8 if s < 0 else 4, 12.6, 2.4], [4, 7, 3], {"left": R, "right": [r[::-1] for r in R], "back": ["...."] * 3 + ["mnnm"] + ["mllm"] * 2 + ["mmmm"], "bottom": ["kkkk"] * 3, "top": ["nnnn"] * 3}, .3, seed=7), f"(2, 0, 0), {66 + 6 * (s > 0)}, out=1, pivot=({s * 6}, 19, 2)")
    # ---- the long embroidered stole from their left shoulder, its tassel; on the other side a pale fold, chain and crescent pendant
    vine = lambda a, b: [(2, y) for y in range(a, b)] + [(1 + 2 * (y % 2), y) for y in range(a, b - 1) if y % 3 == a % 3]                             # the stitched vine of the card: a stem, a leaf left, a leaf right
    S(B, (3.5, 24.6, -3.3), (2.1, 10.4, -4.3), 5, 1, cloth("l", [0, 0, 1, 2, 2], vine(2, 13), "e", sides="lr"), seed=9, lift=1); S(B, (-3.7, 23.6, -3.0), (.0, 19.4, -3.5), 3, 1, cloth("l", [2, 1, 0], sides="l"), seed=10, lift=1)
    a.group("tassel", B, lambda: a.one(B, [2.6, 5.2, -5.2], [2, 6, 1], sheet(["m.", "mg", "ll", "ll", "ll", "l."], 1, "m"), -.1, seed=11, lift=1), "(5, 0, 5), 46, pivot=(3.4, 11, -4.6)")
    a.group("pendant", B, lambda: a.one(B, [-3.9, 12.6, -4.8], [4, 6, 1], sheet([".ggg", "gg..", "gg..", ".ggg", "..c.", "..b."], 1, "."), -.1, seed=12, lift=1), "(4, 0, 6), 40, pivot=(-1.1, 18.6, -4.2)")
    # ---- sash with its flower clasp, a small pouch on their left hip
    a.one(B, [-4, 10.4, -2], [8, 3, 4], ring4(lambda w, h: ["b" * w, "b" * w, "k" * w], 8, 3, 4, "k"), .72, seed=13); a.one(B, [-2.6, 10.6, -4.3], [3, 3, 1], sheet([".g.", "gcg", ".g."], 1, "."), .1, [0, 0, 0], [-1.1, 11.5, -3.8], seed=14, lift=1)
    a.group("pouch", LL, lambda: a.one(LL, [4.3, 5.6, -3.9], [3, 5, 2], {"front": ["mmm", "nnn", "ncn", "mmm", ".g."], "back": ["nnn"] * 4 + ["..."], "left": ["mn", "nn", "nn", "mm", ".."], "right": ["mn", "nn", "nn", "mm", ".."], "top": ["nnn"] * 2, "bottom": ["..."] * 2}, .1, [0, -24, 0], [5.8, 10.6, -2.9], seed=15), "(4, 0, 3), 52, out=1")
    # ---- the robe below the sash: a pale embroidered front cloth and six dark panels that go with the legs
    a.group("front", B, lambda: S(B, (-.7, 10.8, -3.2), (-1.0, .9, -4.3), 5, 1, cloth("l", [2, 1, 0, 1, 2], vine(2, 9), "e", sides="lr"), seed=16, lift=1), "(-4, 0, 0), 60, out=1, pivot=(-.7, 10.8, -3.2), walk=(3, (-1.1, 0, 0), 70)")
    leaf = [(2, 5), (2, 6), (1, 6), (2, 7), (3, 7), (2, 8), (1, 8)]
    for s, b in ((-1, RL), (1, LL)):
        for j, (p, q, w, n) in enumerate((((3.2, 11.6, -2.5), (4.2, .8, -4.0), 4, (.2, 0, -1)), ((4.4, 11.6, 0), (6.6, 1.2, .3), 5, (1, 0, 0)), ((2.3, 11.6, 2.5), (3.2, .8, 4.6), 5, (.15, 0, 1)))):
            a.group("robe", b, lambda: S(b, (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, cloth("np"[j == 1], [0, 0, 1, 1, 2][:w] if s < 0 else [2, 1, 1, 0, 0][-w:], leaf if j else (), "l" if j == 1 else "p", sides=("l" if s > 0 else "r") if j == 0 else ""), (s * n[0], *n[1:]), seed=17 + j), ("(-3, 0, 0)", f"(0, 0, {3 * s})", "(3, 0, 0)")[j] + f", {70 + 5 * j}, {9 * j + 4 * (s > 0)}, out=1")
    # ---- the moth of dusk light over the open left hand: a body and two folded wings. Set for the arm raised as in after.json
    def moth():
        up, fw = np.array((0, .53, -.85)), np.array((0, -.85, -.53)); c = np.array((6.6, 12.0, 0)) + up * 4.2 + fw * .6; W = ["..yo", ".xxy", "xxxy", "xxo.", "xxy.", ".yo."]      # up and forward as the raised arm sees them
        S(LA, tuple(c + up * 1.6 + fw * .4), tuple(c - up * 1.4 + fw * .4), 1, 1, lambda w, h, d: ring4(lambda q, b: ["x"] * b, 1, h, 1, "x"), tuple(fw), 0, inflate=-.1, seed=1, lift=1)
        for s in (-1, 1): S(LA, tuple(c + np.array((s * 2.5, 0, 0)) + up * 3.4), tuple(c + np.array((s * 2.3, 0, 0)) - up * 2.4), 4, 1, lambda w, h, d: sheet([r if s > 0 else r[::-1] for r in W[:h]], d), tuple(fw - np.array((s * .5, 0, 0))), 0, inflate=-.15, seed=2)
    a.group("moth", LA, moth, "(0, 6, 0), 50, pivot=\"middle\", bob=(0, .7, 0), bobT=54")
    return a.out("armour")

if __name__ == "__main__":
    skin(); p, first = parts(), len(Kit.groups); q = armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, f" glow {p[1] + q[1]} pixels, {g:.1%}")
    short = {("p", "armorHead"): "H", ("p", "armorBody"): "B", ("a", "armorBody"): "AB", ("a", "armorRightArm"): "RA", ("a", "armorLeftArm"): "LA", ("a", "armorRightLeg"): "RL", ("a", "armorLeftLeg"): "LL"}
    line = f'    "{ID}": [' + ", ".join(f'g("{m}", (*{short["p" if i < first else "a", b]}, {x}, {y}), {o})' for i, (m, b, x, y, o) in enumerate(Kit.groups)) + "],"
    open(os.path.join(HERE, "groups.txt"), "w").write(line + "\n" + f'L entry: "{ID}": ("source/after.json", None, (.4, .3), (0, 0)),   and "{ID}" into STAFFS\n' + "Idle stance: weight on their left foot, the crook planted upright beside the right foot as a rest, the left palm held open at chest height; every few breaths the head bows a little and follows the moth.\n")
    H, B, AB, AH = ("parts", "x_head"), ("parts", "x_body"), ("armour", "armorBody"), ("armour", "armorHead"); assert n <= 55, "55 cubes are allowed"; assert g < .05
