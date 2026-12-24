"""Veil-Dancer Empress rework, PREVIEW ONLY: skin touch-ups, hair, crown, fan, veils, robe, skirt, glow mask.
Script-made with npc_skin_guide/tools/skin_kit.py: the rule 15 fallback, not Blockbench, not Blender. Run: python3 -B build_look.py   -> ../model/"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
import skin_kit
from skin_kit import Armour, ramp, hexrgb, face_rects, BASE, OVER
_shade = skin_kit.shade                                        # cloth and metal stay calm fields here: only hair keeps the kit's random strands and contact shadows, pleats are drawn on purpose (R, P)
skin_kit.shade = lambda rows, widths, seed=1, folds=.3, hair=False: _shade(rows, widths, seed, folds) if any("h" in r for r in rows) else _shade(["".join("." if c == "." else "m" for c in r) for r in rows], widths, seed, 0)

# r p s w g k = the shipped set's colours (tools/npc_skin_kit/make_gacha_armour.py); the gold keeps its light tone but its shadows are warm instead of olive. h = her black hair. R, P = the same rose and pink one step darker, for pleats and the fan. v = the wine purple of the bow. x = the gems that give light
MATS = {"r": ["#86345a", "#a4466c", "#c25a80", "#d87a98", "#eda0b6"], "p": ["#a45a7c", "#cb8aa4", "#ecaec2", "#f8ccd8", "#ffe4ea"], "s": ["#7c84a4", "#9ea6c2", "#bfc6dc", "#d8deec", "#eef1f8"],
        "w": ["#a99fc0", "#c9c0da", "#e2dcec", "#f3eff8", "#ffffff"], "g": ["#a8753c", "#c99a50", "#e2bd68", "#f0d488", "#fff0be"], "k": ramp("#4a2a48", 1.2), "h": ["#120f18", "#1c1822", "#292331", "#393144", "#544a66"],
        "R": ["#6e2a4a", "#86345a", "#a4466c", "#a4466c", "#c25a80"], "P": ["#a45a7c", "#cb8aa4", "#cb8aa4", "#ecaec2", "#f8ccd8"], "v": ["#3c1c40", "#54285a", "#6e3874", "#8a4c8e", "#a868aa"], "n": ["#fff0f5"] * 5, "x": ["#d8487c", "#f2709c", "#ff9cbc", "#ffc8da", "#fff0f5"]}

# ---------------------------------------------------------------- turned cubes: a strip from point p (top, its pivot) to point q; same maths as ../../hollow_star/source/build_look.py
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
def strap(a, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
    p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); a.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
def path(a, bone, pts, w, d, arts, front=(0, 0, -1), seed=1, **k):
    for i in range(len(pts) - 1): strap(a, bone, pts[i], pts[i + 1], w, d, arts[i], front, seed=seed + i, **k)
def four(fn, w, h, d, top=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [top * w] * d} if top else {})

def lock(end, pearls=()):
    """a lock of hair; end = it runs out in a slanted point; pearls sit on its face at (x, y)."""
    def art(w, h, d):
        def fn(a, b):
            R = [["h"] * a for _ in range(b)]
            if end and a > 1:
                for i in range(min(end, b - 1)):
                    for c in range(max(1, a * (end - i) // (end + 1)), a): R[b - end + i][c] = "."
            if a == w:
                for x, y in pearls:
                    if x < a and y < b: R[y][x] = "w"
            return ["".join(r) for r in R]
        f = four(fn, w, h, d, "h"); f["back"] = [r[::-1] for r in f["back"]]       # the slanted point is cut out of all sides, else the far wall shows through it as a sliver
        if end and w > 1: f["left"] = f["left"][:h - end] + ["." * d] * min(end, h)
        return f
    return art
def lace(end=True, top=None, side="w"):
    """see-through silk: solid above, a repeating open-work border at the hem (holes over holes, one row apart), a rose thread and a scalloped edge. side = colour of the two long edges."""
    def art(w, h, d):
        def fn(a, b):
            R = [["w"] * a for _ in range(b)]
            if a > 2:
                for r in R: r[0] = r[-1] = side
                for y in range(b - 4 if end else b, 0, -2):
                    if y > b - 8 or side != "w":                # skirt lace: two rows of holes; veil: open work over the whole length
                        for x in range(1, a - 1): R[y - 1][x] = "." if x % 2 else "w"
            if top: R[0] = [top] * a
            if end: R[b - 3:] = [["p"] * a, ["g" if side != "w" else "w"] * a, ["p" if x % 2 == 0 else "." for x in range(a)]]
            return ["".join(r) for r in R]
        return four(fn, w, h, d)
    return art
def silk(m, dark, edge="", inner="v"):
    """a skirt panel: one calm colour, a pleat every third column, a gold hem with a pale edge. edge = l / r: gold down that side too."""
    def art(w, h, d):
        def fn(a, b):
            R = [[dark if a > 2 and x % 3 == 2 else m for x in range(a)] for _ in range(b)]; R[b - 2] = ["g"] * a; R[b - 1] = ["w"] * a
            for r in R[:-1]:
                if a > 2 and "l" in edge: r[0] = "g"
                if a > 2 and "r" in edge: r[-1] = "g"
            return ["".join(r) for r in R]
        return {"front": fn(w, h), "back": [inner * w] * (h - 2) + ["g" * w] * 2, "left": fn(d, h), "right": fn(d, h)}
    return art

GROUPS = {}
def group(a, name, bone, build, motion): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1], "motion": motion}

def skin():
    """The shipped skin, pixel for pixel, with these touch-ups: lips small and one row above the chin, no shadow down the middle of the face, trousers one step lighter so they read as silver silk."""
    im = Image.open(os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/entity/gacha/veil_empress.png")).convert("RGBA"); A = 8, 8
    px = lambda x, y, c: im.putpixel((A[0] + x, A[1] + y), (*hexrgb(c), 255))
    light, mid = "#fde3d4", "#f0d4c6"
    for x in (3, 4): px(x, 4, mid); px(x, 5, light); px(x, 6, light)
    for x in range(1, 7): px(x, 7, light if 1 < x < 6 else mid)
    for x, c in ((1, "#f8cfc2"), (2, light), (3, "#d87a98"), (4, "#d87a98"), (5, light), (6, "#f8cfc2")): px(x, 6, c)
    for a, b in ((1, 2), (6, 5)):                                # the same six-pixel eyes, more contrast: near-black lash, dark wine over light wine-purple (away from blush and lips), clear white
        px(a, 3, "#1a0e18"); px(b, 3, "#1a0e18"); px(a, 2, mid); px(b, 2, mid); px(a, 4, "#e6e0ee"); px(b, 4, "#4a1a4c"); px(a, 5, "#ffffff"); px(b, 5, "#a457a0")
    for x in (3, 4): px(x, 3, mid)                              # a parting of skin between the lashes, so they stand out as lashes and not as more hair
    for x in (2, 4): im.putpixel((40 + x, 8 + 3), (0, 0, 0, 0))
    silver = {}                                                 # the blue-grey trouser ramp -> the set's own silver
    for part in ("leg_r", "leg_l"):
        for f, (x, y, w, h) in face_rects(*BASE[part], (4, 12, 4)).items():
            for j in range(h):
                for i in range(w):
                    c = im.getpixel((x + i, y + j))
                    if c[2] > c[0] + 8: silver.setdefault(c[:3], []).append((x + i, y + j))
    order = sorted(silver, key=sum)
    for n, c in enumerate(order):
        for p in silver[c]: im.putpixel(p, (*hexrgb(MATS["s"][min(4, round(n * 4 / max(1, len(order) - 1)))]), 255))
    im.save(os.path.join(OUT, "veil_empress.png"))

def parts():
    a = Armour(MATS); H = "armorHead"; one = lambda *k, **q: a.box(H, *k, mirror=False, **q)
    # fringe parted in the middle, short enough to leave the lashes free; two long locks that turn in over the chest, clear of the arms
    for i, (p, q, w) in enumerate((((-1.2, 31.2, -4.5), (-4.2, 29.8, -4.7), 2), ((1.2, 31.2, -4.5), (4.2, 29.8, -4.7), 2), ((.3, 31.2, -4.6), (.6, 28.9, -4.9), 1))): strap(a, H, p, q, w, 1, lock(1), over=0, seed=i + 2, lift=1)
    group(a, "front_locks", H, lambda: (path(a, H, [(-4.8, 30.6, -3.4), (-4.4, 25.0, -4.5), (-2.8, 19.2, -4.5)], 2, 1, (lock(0), lock(3)), (-.3, 0, -1), 5, lift=1),
                                        path(a, H, [(4.8, 30.6, -3.4), (4.4, 24.8, -4.5), (2.6, 17.6, -4.5)], 2, 1, (lock(0), lock(3)), (.3, 0, -1), 7, lift=1)), "swing 3 deg, lower half 6 ticks late, period 64")
    # the long black fall down her back, pearls threaded in it
    fall = (([(-2.7, 30.6, 4.4), (-3.2, 24.0, 5.2), (-3.9, 18.6, 5.6)], 3), ([(2.7, 30.6, 4.4), (3.1, 23.6, 5.2), (3.6, 17.8, 5.5)], 3), ([(-.9, 31.0, 4.8), (-1.1, 23.2, 5.8), (-1.6, 16.6, 6.2)], 3), ([(1.1, 31.0, 4.7), (1.2, 23.8, 5.7), (1.4, 17.4, 6.4)], 3))
    group(a, "hair_fall", H, lambda: [path(a, H, pts, w, 1, (lock(0, ((1, 5),) if i in (0, 1) else ()), lock(4, ((1, 2),) if i > 1 else ())), (0, 0, 1), 10 + 2 * i, lift=0 if i < 2 else 1) for i, (pts, w) in enumerate(fall)], "sway 4 deg back and sideways, the lower lengths 8 ticks later, period 72")
    # the two buns, their rose bands and pearls, rounder than the plain cubes
    for sx in (-1, 1):
        x = 5.2 * sx; bun = four(lambda w, h: ["h" * w] * h, 4, 4, 4, "h") | {"bottom": ["hhhh"] * 4}
        one([x - 2, 29, -1], [4, 4, 4], bun, -.1, seed=20 + sx, lift=1); one([x - 1.5, 29.5, -.5], [3, 3, 3], four(lambda w, h: ["h" * w] * h, 3, 3, 3, "h"), .35, [45, 0, 0], [x, 31, 1], seed=22 + sx, lift=1)
        one([x - 1, 33, -.5], [2, 1, 3], {"front": ["rp"], "back": ["rr"], "left": ["rrp"], "right": ["prr"], "top": ["rw", "pr", "rp"]}, .1, seed=24)
    one([4.7, 29.8, -2.1], [1, 1, 1], "w", 0, seed=2)
    # the card's rose, worn on her right bun, its pearl in the heart
    R = ["..r..", ".rrr.", "rrrrr", ".rrr.", "..r.."]
    one([-7.7, 28.4, -2.1], [5, 5, 1], {"front": [".rrr.", "rrprr", "rprpr", "rrprr", ".rrr."], "back": [".rrr."] + ["rrrrr"] * 3 + [".rrr."], "left": [".", "r", "r", "r", "."], "right": [".", "r", "r", "r", "."], "top": [".rrr."], "bottom": [".rrr."]}, 0, [0, 0, 45], [-5.2, 30.9, -1.6], seed=26, lift=0)
    one([-6.7, 29.4, -2.9], [3, 3, 1], {"front": [".p.", "pwp", ".p."], "left": [".", "p", "."], "right": [".", "p", "."], "top": [".p."], "bottom": [".p."]}, 0, [0, 0, 20], [-5.2, 30.9, -2], seed=27, lift=1)
    a.save(os.path.join(OUT, "veil_empress_parts"), kit=True); [g.update(file="veil_empress_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

def armour():
    a = Armour(MATS); H, B, RL, LL = "armorHead", "armorBody", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # ---- crown: the shipped two-pixel gold ring and its five spikes, slimmer, with pearl tips: the only solid gold in front
    one(H, [-4, 30.9, -4], [8, 2, 8], {f: ["gggggggg"] * 2 for f in ("front", "back", "left", "right")}, .55, seed=3, lift=1)
    for x, n, lean in ((-3.7, 4, 10), (-1.9, 6, 5), (0, 8, 0), (1.9, 6, -5), (3.7, 4, -10)):
        one(H, [x - .5, 32.4, -5.2], [1, n, 1], {f: ["w"] + ["g"] * (n - 1) for f in ("front", "back", "left", "right")} | {"top": ["w"]}, .05, [-4, 0, lean], [x, 32.4, -4.7], seed=4, lift=1)
    one(H, [-1, 31.0, -5.6], [2, 2, 1], {"front": ["nx", "xx"], "left": ["g"] * 2, "right": ["g"] * 2, "top": ["gg"], "bottom": ["gg"]}, .1, [0, 0, 45], [0, 32, -5.1], seed=1, lift=-1)
    bead = lambda w, h: [("w" if y % 2 == 0 else "s") * w for y in range(h - 2)] + ["r" * w, "x" * w]            # pearl on pearl, touching, as the shipped solid strand
    group(a, "pearl_strands", H, lambda: [one(H, [sx * 6.0 - .5, 22, -4.9], [1, 9, 1], four(bead, 1, 9, 1), 0, [0, 0, 2 * sx], [sx * 6.0, 31, -4.4], seed=6, lift=1) for sx in (-1, 1)], "swing 7 deg, period 40")
    # ---- the fan behind her head: seven dark rose petals, gold only at the tips, every second one leans back, the others forward
    blade = lambda w, h, d: {"front": [".gg.", "gRRg"] + ["RrrR"] * (h - 2), "back": [".gg.", "gRRg"] + ["RrrR"] * (h - 2), "left": [".", "g"] + ["R"] * (h - 2), "right": [".", "g"] + ["R"] * (h - 2), "top": [".gg."]}
    C = np.array((0, 31.4, 5.6))
    def fan():
        for k in range(-3, 4):
            t = math.radians(25 * k); n = 9.6 - .55 * abs(k); tilt = math.radians(17 if k % 2 else -9); u = np.array((math.sin(t) * math.cos(tilt), math.cos(t) * math.cos(tilt), math.sin(tilt)))
            strap(a, H, C + u * n, C + u * 1.2, 4, 1, blade, over=0, seed=30, inflate=-.15, lift=-1)
        one(H, [-3, 30.4, 5.3], [6, 4, 1], {"front": [".gggg.", "ggpxgg", "gpxxpg", "gggggg"], "back": [".gggg.", "ggpxgg", "gpxxpg", "gggggg"], "left": [".", "g", "g", "g"], "right": [".", "g", "g", "g"], "top": [".gggg."]}, .15, seed=2)
    group(a, "fan", H, fan, "the petals open and close 2 deg each round the jewel, like a slow breath, period 90")
    # ---- the veil of the crown: two falls of open lace in three lengths each: out over the bun, down beside the hair, curling in at the hem
    def veil():
        for sx in (-1, 1):
            P = [np.array(p) * (sx, 1, 1) for p in ((3.6, 32.6, 5.6), (7.4, 27.8, 7.0), (6.2, 20.4, 8.8), (2.7, 14.8, 9.4))]
            for i, w in enumerate((4, 5, 5)): strap(a, H, P[i], P[i + 1], w, 1, lace(i == 2, "g" if i == 0 else None, "p"), (sx * (.45, .5, .2)[i], 0, 1), over=(.6, 1, .4)[i], seed=40, inflate=(-.2, -.1, -.2)[i])
    group(a, "crown_veil", H, veil, "a slow wave along the three lengths, 6 deg, each 8 ticks after the one above, the two sides 20 ticks apart, period 84")
    # ---- robe crossed over the pearl bodice: one rose field, one clean gold lapel; gold collar, obi with pearl clasp and wine cord, the bow and the framed jewel behind
    robe = ["rgwwwwgr", "rrgwwgpr", "rrrgggrr", "rrgggrrr", "rgggrrrr", "gggrrrrr", "ggrrrrrr", "grrrrrrr", "kkkkkkkk"]
    one(B, [-4, 15, -2], [8, 9, 4], {"front": robe, "back": ["rrrrrrrr"] * 8 + ["k" * 8], "left": ["rrrr"] * 8 + ["kkkk"], "right": ["rrrr"] * 8 + ["kkkk"], "top": ["rrrrrrrr", "gggggggg", "........", "........"]}, .5, seed=3, lift=1)
    one(B, [-4.5, 22.2, -2.6], [9, 2, 5], {"front": ["gg.....gg", ".gg...gg."], "back": ["ggggggggg"] * 2, "left": ["ggggg"] * 2, "right": ["ggggg"] * 2}, .15, seed=5, lift=1)
    one(B, [-4.5, 11.4, -2.5], [9, 4, 5], {"front": ["ggggggggg", "rrrgwgrrr", "vvvgwgvvv", "ggggggggg"], "back": ["g" * 9, "r" * 9, "v" * 9, "g" * 9], "left": ["ggggg", "rrrrr", "vvvvv", "ggggg"], "right": ["ggggg", "rrrrr", "vvvvv", "ggggg"], "bottom": ["k" * 9] * 5, "top": ["g" * 9] * 5}, .2, seed=6, lift=1)
    loop = {f: ["ggggg", "gpppp", "gpppp", "ggggg"] for f in ("front", "back")} | {"left": ["gg", "vv", "vv", "gg"], "right": ["gg", "vv", "vv", "gg"], "top": ["ggggg"] * 2, "bottom": ["ggggg"] * 2}; flip = {**loop, "front": ["ggggg", "ppppg", "ppppg", "ggggg"], "back": ["ggggg", "gpppp", "gpppp", "ggggg"]}; loop["back"] = flip["front"]
    group(a, "obi_bow", B, lambda: (one(B, [.4, 14.5, 3.1], [5, 4, 2], flip, 0, [0, 14, 18], [0, 16.3, 4.1], seed=7), one(B, [-5.4, 14.5, 3.1], [5, 4, 2], loop, 0, [0, -14, -18], [0, 16.3, 4.1], seed=7)), "loops nod 2 deg, period 58")
    jewel = lambda w, h, d: {"front": ["gggggg", "gppppg", "gppppg", "gpxxpg", "gpxxpg", "gppppg", "gggggg"], "back": ["v" * w] * h, "left": ["g"] + ["P"] * (h - 2) + ["g"], "right": ["g"] + ["P"] * (h - 2) + ["g"], "top": ["g" * w], "bottom": ["g" * w]}
    group(a, "jewel_fall", B, lambda: strap(a, B, (0, 17.0, 5.2), (0, 10.9, 7.4), 6, 1, jewel, (0, 0, 1), over=.5, seed=23), "the framed jewel of the train on its own short fall: hangs over the legs' cloth, lifts 4 deg in a stride, period 88")
    # ---- skirt: every panel rides on a leg, so a stride moves the cloth and nothing cuts through it. In front the shipped three layers: rose, pink, white. Open over the right leg
    F = (0, 0, -1); rose, pink = silk("r", "R"), silk("p", "P")
    group(a, "skirt_right", RL, lambda: (strap(a, RL, (-3.6, 12.2, -2.7), (-4.2, 1.0, -4.3), 3, 1, silk("r", "R", "r"), (-.12, 0, -1), seed=13), strap(a, RL, (-3.6, 12.2, -3.4), (-4.4, 2.9, -5.1), 3, 1, silk("p", "P", "r"), (-.13, 0, -1), seed=18), strap(a, RL, (-3.7, 12.2, -4.1), (-4.6, 5.0, -5.8), 3, 1, lace(), (-.15, 0, -1), seed=15),
                                         strap(a, RL, (-4.8, 12.2, 0), (-6.6, 1.0, 0), 8, 1, rose, (-1, 0, 0), seed=14), strap(a, RL, (-5.6, 12.2, .2), (-7.7, 4.8, .2), 7, 1, lace(), (-1, 0, 0), seed=16)), "hem breathes 3 deg, lace 5 deg and 8 ticks late, period 66")
    group(a, "skirt_left", LL, lambda: (strap(a, LL, (2.6, 12.2, -2.7), (3.1, 1.0, -4.3), 5, 1, silk("r", "R", "l"), (.05, 0, -1), seed=17), strap(a, LL, (2.6, 12.2, -3.4), (3.3, 2.9, -5.1), 5, 1, silk("p", "P", "l"), (.06, 0, -1), seed=18), strap(a, LL, (2.6, 12.2, -4.1), (3.5, 5.0, -5.8), 5, 1, lace(), (.07, 0, -1), seed=19),
                                        strap(a, LL, (4.8, 12.2, 0), (6.6, 1.0, 0), 8, 1, rose, (1, 0, 0), seed=14), strap(a, LL, (5.6, 12.2, .2), (7.7, 4.8, .2), 7, 1, lace(), (1, 0, 0), seed=20)), "as the right side, half a period later")
    # ---- the train: pale rose, gold edge and hem, in two halves that ride on the legs and close under the framed jewel
    group(a, "train", LL, lambda: (strap(a, LL, (2.6, 12.0, 2.8), (3.1, .6, 4.6), 6, 1, silk("p", "P", "l"), (.05, 0, 1), seed=21)), "drags 4 deg behind a turn, breathes 2 deg, period 88")
    group(a, "train_right", RL, lambda: (strap(a, RL, (-2.6, 12.0, 2.8), (-3.1, .6, 4.6), 6, 1, silk("p", "P", "r"), (-.05, 0, 1), seed=22)), "as the left half")
    # ---- the card's jewel belt: a rose on the left hip, its pearl strings hang from it. It rides on the left leg's cloth, so a stride does not cut through it
    one(LL, [2.6, 10.6, -5.4], [4, 4, 1], {"front": [".rr.", "rpwr", "rwpr", ".rr."], "back": [".rr.", "rrrr", "rrrr", ".rr."], "left": [".", "r", "r", "."], "right": [".", "r", "r", "."], "top": [".rr."], "bottom": [".rr."]}, .1, [0, 0, 20], [4.6, 12.6, -4.9], seed=11, lift=1)
    group(a, "belt_pearls", LL, lambda: one(LL, [3.1, 6.2, -6.2], [3, 5, 1], {f: ["g.g", "w.w", "s.s", "w.w", "v.x"] for f in ("front", "back")} | {f: ["g", "w", "s", "w", "x"] for f in ("left", "right")}, -.05, [10, 0, 0], [4.6, 11.2, -5.4], seed=12, lift=1), "swings 4 deg, follows the walk, period 48")
    # ---- arms: calm rose sleeves with one silver band and one gold border at the wrist (the hand is free), one flared shoulder plate as shipped, a lace fall that lies close to the sleeve
    for sx, L in ((-1, "Right"), (1, "Left")):
        A = "armor%sArm" % L; o = lambda w, x: x if sx > 0 else -x - w
        one(A, [o(4, 4.1), 14.4, -2.1], [4, 8, 4], {f: ["rrrr"] * 4 + ["ssss"] + ["rrrr"] * 3 for f in ("front", "back", "left", "right")} | {"top": ["rrrr"] * 4}, .3, seed=15)
        one(A, [o(5, 3.5), 12.9, -2.5], [5, 2, 5], {f: ["ggggg", "ppppp"] for f in ("front", "back", "left", "right")} | {"top": ["ggggg"] * 5, "bottom": ["kkkkk"] * 5}, .1, seed=16, lift=1)
        one(A, [o(6, 3.4), 21.4, -3], [6, 3, 6], {f: ["rrrrrr", "pppppp", "gggggg"] for f in ("front", "back", "left", "right")} | {"top": ["r" * 6] * 6}, .15, [0, 0, 10 * -sx], [5 * sx, 24, 0], seed=17, lift=1)
        group(a, "arm_veil_" + L.lower(), A, lambda: strap(a, A, (6.6 * sx, 14.6, 3.0), (6.7 * sx, 8.4, 3.5), 3, 1, lace(True, "g"), (0, 0, 1), seed=19), "hangs, follows the arm 6 ticks late")
        one("armor%sBoot" % L, [o(4, 0), 1.3, -2], [4, 1, 4], {f: ["gwgw"] for f in ("front", "back", "left", "right")} | {"top": ["gggg"] * 4, "bottom": ["gggg"] * 4}, .45, seed=16, lift=1)      # barefoot, the gold anklets
    a.save(os.path.join(OUT, "veil_empress_armour")); [g.setdefault("file", "veil_empress_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    hot = {hexrgb(c) for c in MATS["x"]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    if n: g.save(os.path.join(OUT, name + "_glow.png"))
    return n, t

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "veil_empress_parts"), glow(q, "veil_empress_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 80, "SUR limit is 80 cubes"; assert sum(x for x, _ in g) / sum(x for _, x in g) < .05, "glow over 5 %"
