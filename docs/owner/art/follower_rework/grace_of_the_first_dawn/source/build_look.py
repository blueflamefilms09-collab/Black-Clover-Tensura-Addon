"""Grace of the First Dawn, PREVIEW ONLY: skin, moving parts (hair, crystal crown, wings) and dress. Script-made (fallback, CLAUDE.md rule 15), not Blender and not Blockbench.
Run: python3 -B build_look.py [face A-D]   -> ../model/: skin, _parts and _armour (geo, texture, _glow), moving_groups.json. Right = -x, front = -z, 1 unit = 1 skin pixel.
Every letter below is ONE flat colour: all folds and strands are drawn by hand rules, there is no shading noise. That is what keeps the big areas calm."""
import json, math, os, sys
import numpy as np
from PIL import Image
H = os.path.dirname(os.path.abspath(__file__)); F = os.path.join(H, "..", ".."); sys.dont_write_bytecode = True
sys.path[:0] = [os.path.join(F, "dawnbreaker"), os.path.join(F, *[".."] * 4, "npc_skin_guide", "tools")]
from skin_kit import *; from heads import paint_head
from make_look import hang, aim                                 # the two placing helpers of the approved Dawnbreaker script; no shape of that follower is used
ID = "grace_of_the_first_dawn"; out = lambda n: os.path.join(H, "..", "model", n); CUBES = 95
PAL = {"0": "#c9506c", "1": "#ee7886", "2": "#ff979c", "3": "#ffb6b2", "4": "#ffd2c6", "5": "#ffe8da",      # hair, deep rose to pale tips
       "w": "#fffaf4", "x": "#f3dfdf", "y": "#d9bccb",           # dress: white, soft fold, deep fold
       "f": "#fcf3ef", "F": "#fff7f3", "e": "#ffffff", "r": "#f8e6e1", "q": "#f1dad4",      # feathers: near white, lighter edge, warm rose shade, line between two feathers
       "g": "#f0bb52", "d": "#bd8436", "l": "#ffe39a",           # gold, its shade, its light
       "c": "#d6f4fb", "a": "#8fd6f2", "v": "#deb4ea", "W": "#f6fdff", "G": "#fffae8",                         # crystal: pale, ice, violet, white; G gives light
       "s": "#ffd9ba", "t": "#f3bb98"}                           # skin and its shade
FLAT = {k: [c] * 5 for k, c in PAL.items()}; SIDES = ("front", "back", "left", "right"); HD, B, AR, LG = "armorHead", "armorBody", "armorRightArm", "armorRightLeg"

# ---------------------------------------------------------------- skin
FACES = {   # 8 x 8, front of the head: b brow, L lash, i dark iris, j light iris, o white, k white in the lash's shadow, m mouth, n blush
 "A": ["11111111", "ssssssss", "sbbssbbs", "sLLssLLs", "skissiks", "sojssjos", "nssmmssn", "ssssssss"],
 "B": ["11111111", "sbbssbbs", "ssssssss", "LLLssLLL", "skissiks", "sojssjos", "nssmmssn", "ssssssss"],
 "C": ["11111111", "sbbssbbs", "sLLssLLs", "skissiks", "sojssjos", "sojssjos", "nssmmssn", "ssssssss"],
 "D": ["11111111", "ssssssss", "sbbssbbs", "sLLssLLs", "sjissijs", "sojssjos", "nssmmssn", "ssssssss"]}
FACE = {"b": "#eeb596", "M": "#f0a08c", "L": "#5a2a34", "i": "#9aa81c", "j": "#fff060", "o": "#ffffff", "k": "#ecdfe0", "m": "#ee8a88", "n": "#ffb79c"}
def skin(face="A"):
    s = Skin({**FLAT, "h": [PAL[k] for k in "01223"]}, slim=True); paint_head(s, "folgen", "#7c8f1e", "#f2e452", "#5e2836")
    for y, r in enumerate(FACES[face]):
        for x, l in enumerate(r): s.px("head", "front", x, y, FACE.get(l) or PAL[l])
    for f in ("right", "left"):                                  # the sides of the head are hair, the cheek shows one column
        for y in range(8):
            for x in range(8): s.px("head", f, x, y, PAL["s" if y > 1 and x == (7 if f == "right" else 0) else "1" if (x + (y > 4)) % 3 else "0"])
    for f in ("front", "right", "left"):                         # hat layer: only a hairline over the brow, nothing in front of the eyes
        for y in range(8):
            for x in range(8): s.px("head", f, x, y, PAL["2" if (x + y) % 3 else "1"] if f != "front" and y < 6 and x % 4 != 1 else PAL["2"] if f == "front" and y == 0 else None, True)
    f = ["sswwwwss", "swwwwwws", "wwwwwwww", "wxwwwwxw", "wwxwwxww", "wwxwwxww", "wxwwwwxw", "wxwwwwxw", "wxwwwwxw", "gggggggg", "wwxwwxww", "wwxwwxww"]
    b = ["ssssssss", "ssssssss", "gsssssg" + "g", "wggggggw", "wwxwwxww", "wwxwwxww", "wwxwwxww", "wwxwwxww", "wwxwwxww", "gggggggg", "wwxwwxww", "wwxwwxww"]
    side = "ssgxxxxxxgxx"; s.strip("body", [f"{k * 4}|{p}|{k * 4}|{q}" for k, p, q in zip(side, f, b)]); s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    e = "....|........|....|........"; s.strip("body", [e] * 9 + ["llll|llllllll|llll|llllllll", "....|.w....w.|....|........", e], over=True)
    row = lambda c: "|".join([c * 4, c * 3] * 2); none = "....|...|....|..."
    s.strip("arm_r", [row(c) for c in "sssgwwwwxgss"]); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)      # bare shoulder, gold band, white sleeve, gold band, bare hand
    s.strip("arm_r", [none] * 3 + [row("l")] + [none] * 5 + [row("l")] + [none] * 2, over=True)
    row = lambda c: "|".join([c * 4] * 4); none = "....|....|....|...."
    s.strip("leg_r", [row(c) for c in "wwwwwwwwxgww"]); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["dddd"] * 4)
    s.strip("leg_r", [none] * 9 + [row("l")] + [none] * 2, over=True); s.save(out(ID + ".png"))

# ---------------------------------------------------------------- drawing rules
def strand(w, h, d, tone=2, end=False, seed=0):
    """one length of a lock: a light band, the hair colour, a deep line at one edge, all running along the hair. tone 2 = rose, 3 = paler, 4 = tip. The last length runs out into points."""
    t = lambda k: str(min(5, max(0, tone + k))); cols = {1: [0], 2: [1, 0], 3: [0, 1, -1], 4: [0, 1, 0, -1], 5: [-1, 0, 1, 0, -1]}.get(w) or [(-1, 0, 1, 0, 0, -1, 0, 1, 0)[x % 9] for x in range(w)]
    if seed % 2: cols = cols[::-1]
    R = [[t(c + (1 if end and y >= h - 2 else 0)) for c in cols] for y in range(h)]
    if end:
        for x in range(w):
            for k in range(abs(x - (w // 2 if seed % 2 else (w - 1) // 2))): R[h - 1 - k][x] = "."
    R = ["".join(r) for r in R]; E = [t(0 if y < h - 2 or not end else 1) * d for y in range(h)]
    L, Q = (["".join("." if R[y][i] == "." else c for c in E[y]) for y in range(h)] for i in (-1, 0)); return {"front": R, "back": [r[::-1] for r in R], "left": L, "right": Q, "top": [t(1) * w] * d, "bottom": None if end else [t(-1) * w] * d}
def lock(a, at, segs, tones, seed=0, end=True):
    """a wavy lock: short lengths that lean against each other and change direction. segs = (w, h, d, rx, rz)"""
    for i, ((w, h, d, rx, rz), t) in enumerate(zip(segs, tones)): at = hang(a, HD, at, w, h, d, strand(w, h, d, t, end and i == len(segs) - 1, seed + i), rx, 0, rz)
    return at
def plumage(n, h, step=1, m="f", line="q"):
    """n feathers, each 3 wide, side by side on one plate: one near-white tone, a faint rose line between two, a lighter round end; each one is `step` shorter than the one before"""
    R = [["f"] * (3 * n) for _ in range(h)]
    for k in range(n):
        L = h - step * (n - 1 - k)
        for x in range(3):
            for y in range(h): R[y][3 * k + x] = "." if y >= L or (y == L - 1 and x != 1) else "e" if y >= L - 4 else line if x == 2 and k < n - 1 else m
    R = ["".join(r) for r in R]; return {"front": R, "back": [r[::-1] for r in R], "right": [r[0] for r in R], "left": [r[-1] for r in R], "top": [m * 3 * n], "bottom": ["." * 3 * n]}
def petal(w, h):
    """a cut crystal petal in a thin gold setting; the heart gives light"""
    G = {6: [".W.", "WWa", "vGa", "vGa", "vca", ".g."], 4: [".W.", "vGa", "vca", ".g."]}[h]; E = [r[0] for r in G]; return {"front": G, "back": G, "left": E, "right": E, "top": [".W."], "bottom": [".g."]}
def plate(rows, d=1, back=None): b = back or [r[::-1] for r in rows]; return {"front": rows, "back": b, "left": [r[-1] * d for r in rows], "right": [r[0] * d for r in rows], "top": [rows[0]] * d, "bottom": [rows[-1]] * d}
def drape(w, h, cols, hem=1):
    """calm cloth: long folds from top to hem, one gold line at the hem"""
    return [cols[:w]] * (h - hem) + ["g" * w] * hem

GROUPS = {}
def grouped(a, piece, bone, name, make): i = len(a.cubes[bone]); make(); GROUPS[name] = {"piece": piece, "bone": bone, "cubes": [i, len(a.cubes[bone]) - 1]}

# ---------------------------------------------------------------- hair, crown, wings
def parts():
    a = Armour(FLAT, 128)
    def cap():                                                  # a rounded top in steps, and the full sides of the head
        band = lambda w, h, t: ["".join(t[x % len(t)] for x in range(w))] * h
        a.box(HD, [-4.5, 30.9, -4.5], [9, 2, 9], {f: band(9, 2, "122233221") for f in SIDES + ("top",)} | {"top": band(9, 9, "122233221")}, .1, mirror=False)
        a.box(HD, [-3.5, 33, -3.5], [7, 1, 7], {f: band(7, 1, "2223322") for f in SIDES} | {"top": band(7, 7, "2223322")}, .1, mirror=False)
        a.box(HD, [-2, 34, -2], [4, 1, 5], {f: band(4 if f in ("front", "back") else 5, 1, "2332") for f in SIDES} | {"top": band(4, 5, "2332")}, .1, mirror=False)
        for s in (1, -1): hang(a, HD, (-4.9 * s, 32.2, .6), 2, 8, 7, strand(2, 8, 7, 2), 0, 0, 9 * s)
    def fringe():                                               # parted over their left eye: one long sweep to the right temple, one short one to the left
        S = ["1222332221", "1222232221", "122....221", "12......21", "1........1"]; hang(a, HD, (0, 33.0, -4.75), 10, 5, 1, plate(S), -3, 0, 0)
        for x, y, z, w, h, rz, sd in ((-.2, 33.4, -5.2, 3, 5, 48, 1), (-3.0, 32.6, -5.5, 2, 5, 20, 0), (2.9, 33.3, -5.2, 2, 5, -34, 1)): hang(a, HD, (x, y, z), w, h, 1, strand(w, h, 1, 2, True, sd), -4, 0, rz)
    def locks_front():                                          # beside the face, over the collar bones, to the chest; the left one is longer
        for s, l in ((1, 4), (-1, 6)): lock(a, np.array((-4.9 * s, 30.2, -3.7)), [(2, 6, 2, -3, 9 * s), (2, 6, 2, -2, -17 * s), (2, l, 2, 4, 14 * s)], (2, 2, 3), 1)
    def locks_side():                                           # the wide waves that float out over both shoulders: the card's outline
        for s in (1, -1): lock(a, np.array((-5.0 * s, 31.2, 2.4)), [(5, 6, 4, 8, 30 * s), (5, 6, 4, 6, -8 * s), (4, 6, 3, 6, 36 * s), (4, 6, 3, 4, -12 * s), (3, 6, 2, 6, 40 * s)], (2, 2, 3, 3, 4), s > 0); hang(a, HD, (-7.6 * s, 25.4, 2.6), 3, 7, 2, strand(3, 7, 2, 3, True, s > 0), 4, 0, 52 * s)
    def fall():                                                 # the long back, to the hips
        p = hang(a, HD, (0, 32.4, 4.2), 10, 10, 3, strand(10, 10, 3), 9, 0, 0)
        for x, k in ((3.3, 1), (-3.3, -1), (0, 1)): lock(a, p + (-x, 1.0, .2), [(4, 7, 2, 9, 12 * k), (4, 6, 2, 3, -13 * k), (3, 6, 2, 10, 16 * k)], (2, 3, 4), k > 0)
    def crown():                                                # a thin gold ring behind the head, the upper half of it, with seven cut crystal petals, long and short by turns
        c = np.array((0., 29.0, 5.2)); r = 7.6
        for k in range(-2, 3): a.box(HD, [-2.5, c[1] + r, 4.7], [5, 1, 1], {f: ["glllg"] if f in ("front", "back", "top") else ["ddddd"] if f == "bottom" else ["g"] for f in SIDES + ("top", "bottom")}, 0, [0, 0, 36 * k], list(c), mirror=False)
        for k in range(-3, 4): n = 6 if k % 2 == 0 else 4; a.box(HD, [-1.5, c[1] + r + .4, 4.7], [3, n, 1], petal(3, n), .15, [0, 0, 28 * k], list(c), mirror=False)
    def gem(): a.box(HD, [-1, 28.9, -5.5], [2, 3, 1], {"front": ["gg", "WW", "aa"], "back": ["gg"] * 3, "left": ["g", "W", "a"], "right": ["g", "W", "a"], "top": ["gg"], "bottom": ["aa"]}, -.1, mirror=False)
    def earrings():
        for s in (1, -1): hang(a, HD, (-4.5 * s, 26.2, -3.4), 1, 3, 1, {f: ["g", "G", "a"] for f in SIDES} | {"bottom": ["a"]}, 0, 0, 0)
    def wing(s):                                                # a tall arch: up from the shoulder blade far over the head, three rows of feathers that sweep out from it
        def go():
            sw = math.radians(16); O, U, N = np.array((-math.cos(sw), 0, math.sin(sw))), np.array((0, 1., 0)), np.array((math.sin(sw), -.17, math.cos(sw))); P = lambda x, y, n=0.: np.array((-2.2, 18.5, 3.8)) + O * x + U * y + N * n
            put = lambda x, y, n, ang, w, h, dep, art: aim(a, B, P(x, y, n), O * math.sin(math.radians(ang)) - U * math.cos(math.radians(ang)), N, w, h, dep, art, s)
            def bone(x, y, ang, w, h): R = ["f" * w] * h; put(x, y, 0, ang, w, h, 2, plate(R, 2))
            bone(0, 0, 156, 3, 13); bone(4.6, 11.0, 134, 3, 9)
            for x, y, ang, h in ((10.8, 17.0, 118, 13), (10.8, 16.4, 95, 15), (9.6, 14.8, 73, 16), (7.6, 12.0, 52, 16), (5.2, 8.6, 32, 15)): put(x, y, .9, ang, 6, h, 1, plumage(2, h, 2))
            for x, y, ang, h in ((9.8, 15.8, 103, 9), (7.8, 13.2, 70, 10), (4.6, 8.8, 40, 10)): put(x, y, -.3, ang, 6, h, 1, plumage(2, h, 1, "F", "r"))
            for x, y, ang, h in ((7.4, 13.8, 88, 6), (4.2, 8.6, 52, 6)): put(x, y, -1.4, ang, 6, h, 1, plumage(2, h, 1, "e", "F"))
        return go
    for n, b, m in (("hair_cap", HD, cap), ("fringe", HD, fringe), ("locks_front", HD, locks_front), ("locks_side", HD, locks_side), ("hair_fall", HD, fall), ("crown", HD, crown), ("brow_gem", HD, gem), ("earrings", HD, earrings), ("wing_r", B, wing(1)), ("wing_l", B, wing(-1))): grouped(a, "parts", b, n, m)
    a.save(out(ID + "_parts"), kit=True); return a

# ---------------------------------------------------------------- dress
STAR = ["..a..", ".gWg.", "aWGWa", ".gWg.", "..a.."]
HOLD = 50                                                       # the arms reach this far forward while they carry the lotus
def dress():
    a = Armour(FLAT, 128); ring = lambda w, d, rows: {f: [r * (w if f in ("front", "back") else d) for r in rows] for f in SIDES}
    star = lambda bone, at, rx=0: hang(a, bone, at, 5, 5, 1, plate(STAR), rx, 0, 0)
    def bodice():
        a.box(B, [-2.5, 22.7, -2.5], [5, 2, 5], ring(5, 5, "gw"), -.05, mirror=False); star(B, (0, 22.6, -2.9))
        a.box(B, [-4.5, 11.0, -2.5], [9, 2, 5], ring(9, 5, "lg") | {"top": ["w" * 9] * 5}, .1, mirror=False)
    def skirt():                                                # each half of the skirt swings with its leg, so no knee comes through
        a.box(LG, [-4.9, .4, -2.9], [5, 11, 6], {"front": drape(5, 11, "wwxww"), "back": drape(5, 11, "wwxww"), "right": drape(6, 11, "wxwwxw"), "left": drape(6, 11, "xxxxxx"), "bottom": ["yyyyy"] * 6}, 0)
        a.box(LG, [-5.4, .6, -2.6], [2, 11, 6], {"right": drape(6, 11, "wwxwww"), "left": drape(6, 11, "yyyyyy"), "front": drape(2, 11, "wx"), "back": drape(2, 11, "xw"), "bottom": ["gg"] * 6}, 0, [0, 0, 17], [-4.9, 11.6, 0])
    def girdle():                                               # the front panel in two halves, one on each leg, so a step never cuts it: one gold line with one crystal
        V = ["wwg", "wwg", "wgw", "wwa", "wgw", "wwg", "wwg", "wwg", "wwg", "wwg", "ggg"]; a.box(LG, [-2.9, .8, -3.8], [3, 11, 1], plate(V, back=["yyy"] * 11), 0, [-8, 0, 0], [-1.4, 11.8, -3.3])
    def train(): a.box(LG, [-5.6, -.2, 2.4], [6, 12, 1], plate(drape(6, 12, "wxwwxw")), 0, [16, 0, 8], [-2.6, 11.8, 2.9])      # the long back of the dress, in halves for the same reason
    def sleeves():                                              # off the shoulder: gold band, a full white sleeve, gold band; a soft drape falls from the elbow
        a.box(AR, [-7.5, 14.4, -2.5], [4, 6, 5], ring(4, 5, "gwwwxg") | {"top": ["wwww"] * 5, "bottom": ["yyyy"] * 5}, .1)
        a.box(AR, [-7, 10.9, -1.7], [3, 3, 1], {"front": ["sss"] * 3, "back": ["sss"] * 3, "left": ["s"] * 3, "right": ["s"] * 3, "top": ["sss"], "bottom": ["ttt"]}, .05, [HOLD - 8, 0, 0], [-5.5, 12.9, -1.2])      # the fingers, bent up round the flower
    def ribbon(s):                                              # two silk ribbons a side, floating out from the hip: one slow curve drawn in pixels on a sheet without thickness
        def go():
            for h, off, at, rx, ry, rz in ((15, "000011222222111", (-4.6 * s, 12.8, .2), -4, 12 * s, 58 * s), (12, "222211000001", (-4.6 * s, 12.0, 1.6), 10, 12 * s, 34 * s)):
                R = ["." * int(k) + ("wwg" if y < h - 2 else "wg." if y < h - 1 else "g..") + "." * (2 - int(k)) for y, k in enumerate(off)]; R = [q[::-1] for q in R] if s > 0 else R; hang(a, B, at, 5, h, 0, {"front": R, "back": [q[::-1] for q in R]}, rx, ry, rz)
        return go
    for n, b, m in (("bodice", B, bodice), ("girdle_r", LG, girdle), ("skirt_r", LG, skirt), ("train_r", LG, train), ("sleeve_r", AR, sleeves), ("ribbon_r", B, ribbon(1)), ("ribbon_l", B, ribbon(-1))): grouped(a, "armour", b, n, m)
    a.save(out(ID + "_armour")); return a

def glow(stem):
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = (a[..., :3] == hexrgb(PAL["G"])).all(-1) & (a[..., 3] > 0); n = (a[..., 3] > 0).sum(); a[~lit] = 0; Image.fromarray(a).save(out(stem + "_glow.png")); return 100 * lit.sum() / n

if __name__ == "__main__":
    skin(*sys.argv[1:2]); p, d = parts(), dress(); n = [sum(map(len, a.cubes.values())) for a in (p, d)]; print("cubes", n, sum(n), {k: v["cubes"][1] - v["cubes"][0] + 1 for k, v in GROUPS.items()}); json.dump(GROUPS, open(out("moving_groups.json"), "w"), indent=1)
    print("lit texels %.1f%% / %.1f%%" % (glow(ID + "_parts"), glow(ID + "_armour"))); assert sum(n) <= CUBES, sum(n)
