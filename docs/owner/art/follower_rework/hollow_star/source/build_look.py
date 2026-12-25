"""Sovereign of Hollow Stars rework, PREVIEW ONLY: hair, hat with its ring of dead stars, robe, glow masks. The skin is the shipped one, copied without a change.
Script-made with npc_skin_guide/tools/skin_kit.py: the rule 15 fallback, not Blockbench, not Blender. Run: python3 -B build_look.py   -> ../model/"""
import json, math, os, shutil, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Armour, ramp, hexrgb

# v k g p w = the shipped set's own colours (tools/npc_skin_kit/make_gacha_armour.py), h = the shipped skin's hair, l = the card's pale cloth, d = dead star, x n = the light in the hollow chest
GLOW = {"x": ["#3a1c8c", "#6434d0", "#8f5cff", "#b78cff", "#dcc4ff"], "n": ["#b9a4ff", "#d8ccff", "#efe8ff", "#ffffff", "#ffffff"]}
MATS = {"v": ramp("#3a2f86", 1.1), "k": ramp("#14103a", 1.2), "g": ramp("#e8c460", 1.1), "p": ramp("#8a6ae0", 1.1), "w": ramp("#fff8d8", 1.0), "h": ["#7a6aa5", "#9684c6", "#b9a6e8", "#d4bcff", "#dcc1ff"],
        "l": ["#8d82b8", "#aea4d2", "#cdc5e8", "#e2dcf4", "#f5f2fc"], "d": ["#4b4660", "#68627e", "#87819c", "#a5a0b8", "#c4c0d2"], **GLOW}

# ---------------------------------------------------------------- turned cubes: a strip from point a (top, its pivot) to point b
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]     # the inverse of skin_render.rot: Z * Y * X
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
def strap(a, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
    """art(w, length, d) -> faces. The cube runs from p to q, its painted front looks towards `front`; `over` = how far it runs on, so bent strips stay closed."""
    p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); a.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
def path(a, bone, pts, w, d, art, last, front=(0, 0, -1), seed=1, **k):
    for i in range(len(pts) - 1): strap(a, bone, pts[i], pts[i + 1], w - (i == len(pts) - 2 and w > 2), d, last if i == len(pts) - 2 else art, front, seed=seed + i, **k)
def sides(fn, w, h, d, caps=None): f = {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)}; f.update({} if caps is None else {"top": [caps * w] * d, "bottom": [caps * w] * d}); return f
def plain(m): return lambda w, h, d: sides(lambda a, b: [m * a] * b, w, h, d, m)
def point(m, cut=3):
    """a lock or ribbon that ends in a slanted point."""
    def fn(a, b):
        R = [m * a] * b
        for i in range(min(cut, b - 1)):
            if a > 1: n = max(1, a - 1 - (cut - 1 - i) * (a - 1) // cut); R[b - cut + i if b > cut else i + 1] = m * max(1, a * (cut - i) // (cut + 1)) + "." * (a - max(1, a * (cut - i) // (cut + 1)))
        return R
    return lambda w, h, d: sides(fn, w, h, d, None) | {"top": [m * w] * d}
def hem(w, h, m, miss, stars=(), edge="g"):
    """hanging cloth: miss[c] pixels torn away under column c, an edge line, and small stitched stars."""
    R = [list(m * w) for _ in range(h)]
    for x, y in stars:
        if x < w and y < h: R[y][x] = "n"
    for c in range(w):
        b = h - 1 - miss[c % len(miss)]; R[b][c] = edge
        for y in range(b + 1, h): R[y][c] = "."
    return ["".join(r) for r in R]
def cloth(w, h, d, m, miss, stars=(), top=None, edge="g"): return {"front": hem(w, h, m, miss, stars, edge), "back": hem(w, h, m, miss[::-1], stars, edge), "left": hem(d, h, m, miss[1:] + miss[:1], (), edge), "right": hem(d, h, m, miss[2:] + miss[:2], (), edge)} | ({"top": [top * w] * d} if top else {})

GROUPS = {}
def group(a, name, bone, build, motion): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1], "motion": motion}

def night(w, h, m="v", n=17, edge="", s=0):
    """star cloth: a pale star now and then; edge = sides drawn in gold: t b l r."""
    R = [["w" if (x * 7 + y * 5 + s) % n == 0 else m for x in range(w)] for y in range(h)]
    for y in range(h):
        for x in range(w):
            if ("t" in edge and y == 0) or ("b" in edge and y == h - 1) or ("l" in edge and x == 0) or ("r" in edge and x == w - 1): R[y][x] = "g"
    return ["".join(r) for r in R]
def block(w, h, d, m="v", n=17, edge="", s=0, top=None): return {"front": night(w, h, m, n, edge, s), "back": night(w, h, m, n, edge, s + 3), "left": night(d, h, m, n, edge, s + 6), "right": night(d, h, m, n, edge, s + 8), "top": [(top or m) * w] * d, "bottom": ["k" * w] * d}

HC, HR, HN = np.array((.4, 38.0, .5)), 8.8, np.array((-.24, 1., .30))                           # the ring round the hat: centre, radius, axis
def on_ring(deg):
    """0 = straight in front of her, 90 = her left. The ring runs from -88 round the front to 172; the open 100 degrees are behind her right shoulder, where the lifted staff passes."""
    z = HN / np.linalg.norm(HN); x = np.cross(z, (1, 0, 0)); x /= -np.linalg.norm(x) * np.sign(x[2]); t = math.radians(deg); y = np.cross(z, x); y *= np.sign(y[0]); return HC + (x * math.cos(t) + y * math.sin(t)) * HR, z

def parts():
    a = Armour(MATS); H = "armorHead"
    def pinned(w, h, d): f = point("h", 2)(w, h, d); return f | {"front": ["gh", "hg"] + f["front"][2:]}                                # the two gold pins of the shipped skin, on the lock that now covers them
    for i, (p, q, w) in enumerate((((-1.8, 32.0, -4.5), (-3.9, 29.5, -5.0), 3), ((.4, 32.0, -4.6), (-.1, 28.9, -5.1), 2), ((2.2, 32.0, -4.5), (4.0, 29.5, -4.9), 3))): strap(a, H, p, q, w, 1, pinned if i == 1 else point("h", 2), over=.3, seed=i + 2, lift=1)
    path(a, H, [(-5.0, 31, -3.0), (-5.5, 25.6, -3.5), (-5.3, 21.6, -4.2)], 2, 1, plain("h"), point("h"), (-.5, 0, -1), 5, lift=1)
    path(a, H, [(5.0, 31, -3.0), (5.7, 24.8, -3.4), (5.4, 18.6, -4.6)], 2, 2, plain("h"), point("h"), (.5, 0, -1), 7, lift=1)
    a.box(H, [4.3, 23.6, -5.0], [3, 1, 3], "g", -.1, [0, 12, 3], [5.8, 24.1, -3.5], mirror=False, seed=9)                 # gold band on the longer lock, like the pins in her hair
    group(a, "hair_fall", H, lambda: [path(a, H, pts, w, 1, plain("h"), point("h", 4), (0, 0, 1), 10 + 2 * i, lift=0 if i % 2 else 1) for i, (pts, w) in enumerate((
        ([(-2.6, 30.8, 4.3), (-3.8, 22, 5.6), (-5.8, 13.5, 6.8)], 4), ([(2.6, 30.8, 4.4), (3.6, 21.5, 5.8), (5.0, 12, 6.4)], 4), ([(0, 31, 4.6), (.2, 21.5, 6.4), (-.8, 9.5, 7.6)], 4)))], "sway 4 deg back and sideways, the lower lengths 8 ticks later, period 70")
    a.save(os.path.join(OUT, "hollow_star_parts"), kit=True); [g.update(file="hollow_star_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

def armour():
    a = Armour(MATS); H, B, RA, LA, RL, LL = "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # ---- the hat: the shipped one, taller, its cone in one bent line instead of a stair; brim, gold band, star cloth, violet end with the white tip
    brim = block(14, 1, 14, edge="t"); brim["top"] = night(14, 14, n=23, edge="tblr"); brim["bottom"] = ["k" * 14] * 14
    one(H, [-7, 32.2, -7], [14, 1, 14], brim, 0, [4, 0, 0], [0, 32.2, 0], seed=3)
    one(H, [-4.5, 33.0, -4.5], [9, 3, 9], block(9, 3, 9, edge="b"), 0, seed=4)
    one(H, [-1.5, 32.9, -5.4], [3, 3, 1], {"front": [".g.", "gng", ".g."], "back": ["ggg"] * 3, "left": [".", "g", "."], "right": [".", "g", "."], "top": [".g."], "bottom": [".g."]}, 0, [0, 0, 0], [0, 34, -5], seed=5, lift=1)      # star clasp on the band
    cone = [(0, 35.7, 0), (.3, 39.0, .7), (1.1, 42.1, 2.0), (2.7, 44.7, 3.9), (4.9, 46.0, 5.8)]
    def tier(m, s, top): return lambda w, h, d: block(w, h, d, m, 17, "", s, top)
    group(a, "hat_tip", H, lambda: [strap(a, H, cone[i + 1], cone[i], w, w, tier(m, i, t), over=.5, seed=5 + i) for i, (w, m, t) in enumerate(((7, "v", "v"), (5, "v", "v"), (4, "v", "v"), (3, "p", "w")))], "the last two lengths nod 3 deg, period 66")
    group(a, "hat_star", H, lambda: (strap(a, H, (5.3, 45.9, 6.4), (5.4, 43.6, 6.8), 1, 1, plain("g"), over=0, seed=9, inflate=-.3),
                                     one(H, [4.0, 41.2, 6.0], [3, 3, 1], {"front": [".g.", "gng", ".g."], "back": [".g.", "gng", ".g."], "left": [".", "g", "."], "right": [".", "g", "."], "top": [".g."], "bottom": [".g."]}, .05, [8, -30, 0], [5.4, 43.6, 6.5], seed=10, lift=1)), "swings 10 deg, period 44")
    # ---- the broken halo of the card, worn round the hat: ten even gold links on one circle, one gap, five dead stars 65 degrees apart in two sizes, the front left one cracked open and still lit
    def link(t): (p, z), (q, _) = on_ring(t), on_ring(t + 26); u = (q - p) / np.linalg.norm(q - p) * .12; strap(a, H, p - u, q + u, 1, 1, plain("g"), z, over=0, seed=30 + int(t) % 7, inflate=-.2, lift=1)
    group(a, "halo_ring", H, lambda: [link(-88 + 26 * k) for k in range(10)], "turns 0.5 deg a tick round its own leaning axis")
    def star(t, n, spin, open_):
        c, _ = on_ring(t); f = {3: ["ddk", "ddd", "kdd"], 2: ["dd", "kd"]}[n]; body = {s: f if i % 2 else f[::-1] for i, s in enumerate(("front", "back", "left", "right", "top", "bottom"))}; body["front"] = {3: ["ddk", "xxd", "kdd"], 2: ["dd", "kx"]}[n]      # one violet crack on the outer side
        if open_: body.update(front=["ddd", "dxn", "dnx"], left=["ddd", "nxd", "xdd"], bottom=["dxx", "ddd", "ddd"])
        one(H, list(c - n / 2), [n] * 3, body, .1, [spin, 0, 12], list(c), seed=40 + int(t) % 9, lift=0)
    group(a, "dead_stars", H, lambda: [star(*s) for s in ((42, 3, 8, True), (-23, 2, 20, False), (-88, 3, 30, False), (107, 2, 40, False), (172, 3, 15, False))], "ride the ring, each turns 1 to 2 deg a tick on its own axis")
    # ---- robe body with the gold clasps, short star mantle, and the hollow in her chest
    robe = night(8, 12, edge="lrb"); robe = [r[:3] + ("gg" if y % 3 == 0 else "kk") + r[5:] for y, r in enumerate(robe)]
    one(B, [-4, 12, -2], [8, 12, 4], block(8, 12, 4, edge="lrb") | {"front": robe}, .55, seed=8)
    one(B, [-8, 19.9, -3.4], [16, 4, 7], block(16, 4, 7, n=13, edge="tb"), .3, seed=12)                                    # star mantle over both shoulders: gold at the neck and an unbroken gold hem, as on the shipped one
    pale = hem(10, 3, "l", [1, 0, 0, 1, 0]); one(B, [-5, 17.6, -3], [10, 3, 6], {"front": [r[:2] + "......" + r[8:] for r in pale], "back": pale, "left": hem(6, 3, "l", [1, 0, 0, 1, 0]), "right": hem(6, 3, "l", [1, 0, 0, 1, 0])}, .1, seed=13)      # pale cloth under the mantle, open in the middle for the hollow
    one(B, [-2, 15, -3.7], [4, 4, 1], {"back": ["kxkk", "kxnx", "xkxk", "kkxk"], "left": ["k"] * 4, "right": ["k"] * 4, "top": ["kkkk"], "bottom": ["kkkk"]}, .05, seed=1, lift=-1)      # the hollow: an open box, dark walls, the swirl on its far wall
    ring = [".ggg..", "g....g", "g....g", "g....g", "g....g", ".gggg."]; ends = ["."] + ["g"] * 4 + ["."]
    one(B, [-3, 14, -4.1], [6, 6, 1], {"front": ring, "left": ends, "right": ends, "top": [".ggg.."], "bottom": [".gggg."]}, -.25, seed=2, lift=2)      # its thin gold rim, broken at one place like her halo
    # ---- gold sash with its tail, two open robe flaps with violet lining, crescent moon charm
    one(B, [-4.6, 12.4, -2.6], [9, 2, 5], {"front": ["ggggggggg", "gwgggggwg"], "back": ["g" * 9] * 2, "left": ["ggggg"] * 2, "right": ["ggggg"] * 2, "top": ["g" * 9] * 5, "bottom": ["g" * 9] * 5}, .1, seed=13)
    flap = lambda s: {"front": night(4, 12, edge="lrb", s=s), "back": ["pppp"] * 12, "left": ["g"] * 12, "right": ["g"] * 12, "bottom": ["gggg"]}
    group(a, "robe_flaps", B, lambda: (one(B, [-5.0, .7, -3.6], [4, 12, 1], flap(2), .05, [-3, 0, 7], [-2.5, 12.5, -3], seed=9), one(B, [1.0, .7, -3.6], [4, 12, 1], flap(5), .05, [-3, 0, -7], [2.5, 12.5, -3], seed=10)), "swing 3 deg against each other, period 62")
    one(B, [-3, 2.2, -3.1], [6, 10, 1], {"front": ["gggggg" if y % 3 == 1 else "kkkkkk" for y in range(10)], "bottom": ["gggggg"]}, 0, seed=8)              # the dark opening with its gold clasps, moved below the sash because the hollow chest sits where it was
    tail = ["gg"] * 8 + ["wg", "g."]; group(a, "sash_tail", B, lambda: one(B, [-1, 3.0, -4.3], [2, 10, 1], {"front": tail, "back": [r[::-1] for r in tail], "left": ["g"] * 9 + ["."], "right": ["g"] * 10}, 0, [-3, 0, 0], [0, 12.9, -3.8], seed=14, lift=1), "swings 6 deg, period 50")
    moon = [".ww..", "ww...", "ww..w", ".wwww", "..ww."]
    group(a, "moon_charm", B, lambda: (one(B, [3.8, 10.1, -5.0], [1, 3, 1], "g", -.3, seed=18), one(B, [2.3, 5.8, -5.0], [5, 5, 1], {"front": moon, "back": [r[::-1] for r in moon], "left": [".", ".", "w", "w", "."], "right": [".", "w", "w", ".", "."], "top": [".ww.."], "bottom": ["..ww."]}, -.1, seed=19, lift=1),
                                       one(B, [4.3, 4.8, -5.0], [1, 1, 1], "n", .15, seed=20)), "one thread, crescent, star under it; hangs straight, swings 9 deg, period 46")
    # ---- star-sky cloak in three falls with the gold hem
    fall = lambda w, h, s: {"front": ["k" * w] * h, "back": night(w, h, "k", 13, "b", s), "left": night(1, h, "k", 99, "b", 1), "right": night(1, h, "k", 99, "b", 1), "bottom": ["g" * w]}
    group(a, "cloak", B, lambda: (one(B, [-3.5, .4, 2.6], [7, 21, 1], fall(7, 21, 0), 0, [5, 0, 0], [0, 21.4, 3], seed=6), one(B, [-6.0, 1.6, 2.4], [4, 19, 1], fall(4, 19, 5), 0, [8, 0, 7], [-3.4, 20.6, 3], seed=7), one(B, [2.0, 1.6, 2.4], [4, 19, 1], fall(4, 19, 9), 0, [8, 0, -7], [3.4, 20.6, 3], seed=8)), "breathes out 3 to 5 deg, periods 80, 74, 90")
    # ---- two pale veils from the shoulders, the card's floating cloth: three overlapping lengths, 4, 3 and 2 wide, between cloak and hair, out below the arms
    def ribbon(w, m, last): return lambda _w, h, d: {f: hem(n, h, "l", [0, 2] if last and n > 1 else [0], [(1, 3)] if n > 2 else (), "w" if last else "l") for f, n in (("front", w), ("back", w), ("left", d), ("right", d))}
    def veil(sx, pts, k):
        for i, w in enumerate((4, 3, 2)): strap(a, B, *[(sx * x, y, z) for x, y, z in pts[i:i + 2]], w, 1, ribbon(w, "l", i == 2), (sx * .35, 0, 1), over=1.2, seed=k + i, lift=1, inflate=-.1 * i)
    for n, sx, k, pts in (("veil_right", -1, 12, ((3.4, 20.6, 4.3), (4.6, 13.0, 6.0), (6.6, 7.6, 8.6), (8.0, 4.2, 9.4))), ("veil_left", 1, 15, ((3.4, 20.6, 4.3), (4.8, 13.4, 6.0), (7.0, 9.0, 8.8), (8.6, 5.8, 10.0)))): group(a, n, B, lambda: veil(sx, pts, k), "a slow wave along the three lengths, 6 deg, period %d" % (88 + k))
    # ---- sleeves with gold borders, violet flared cuffs, and a hanging bell of cloth under each
    one(RA, [-8.1, 14.4, -2.1], [4, 8, 4], block(4, 8, 4, edge="lrtb"), .3, seed=15); one(LA, [4.1, 14.4, -2.1], [4, 8, 4], block(4, 8, 4, edge="lrtb"), .3, seed=15)
    cuff = {f: ["g" * 5, "ppppp", ".p.p."] for f in ("front", "back", "left", "right")} | {"top": ["ggggg"] * 5}
    one(RA, [-8.5, 14.3, -2.5], [5, 3, 5], cuff, .3, seed=16, lift=1); one(LA, [3.5, 14.3, -2.5], [5, 3, 5], cuff, .3, seed=16, lift=1)
    # the bell: three thin walls that start inside the cuff and share one tilt, so no seam opens; long at the back, cut away towards the fist, violet inside
    def bell(bone, sx):
        cut = [1, 2, 3, 4, 6, 7]; wall = lambda m, front_first: ["".join("." if y >= n else "g" if y == n - 1 else m for n in (cut if front_first else cut[::-1])) for y in range(7)]; piv = [sx * 6, 15.7, 2.6]; R = [10, 0, 0]
        one(bone, [sx * 6 - 3, 7, 2], [6, 9, 1], {"front": ["pppppp"] * 8 + ["gggggg"], "back": night(6, 9, edge="b", s=4), "bottom": ["gggggg"], "left": ["v"] * 8 + ["g"], "right": ["v"] * 8 + ["g"]}, -.3, R, piv, seed=17)
        for x in (-3, 2): out = "left" if x > 0 else "right"; one(bone, [sx * 6 + x, 9, -3], [1, 7, 6], {f: wall("v" if f == out else "p", f == "left") for f in ("left", "right")}, -.3, R, piv, seed=18)
    group(a, "sleeve_right", RA, lambda: bell(RA, -1), "hangs, follows the arm 6 ticks late"); group(a, "sleeve_left", LA, lambda: bell(LA, 1), "hangs, follows the arm 6 ticks late")
    # ---- cloth boots, gold striped, with a pale toe cap
    boot = {f: ["gggg", "gkkg", "gkkg", "gkkg", "gkkg", "gggg"] for f in ("front", "back", "left", "right")} | {"bottom": ["kkkk"] * 4, "top": ["gggg"] * 4}
    one("armorRightBoot", [-4, 0, -2], [4, 6, 4], boot, .45, seed=16); one("armorLeftBoot", [0, 0, -2], [4, 6, 4], boot, .45, seed=16)
    a.save(os.path.join(OUT, "hollow_star_armour")); [g.setdefault("file", "hollow_star_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    hot = {hexrgb(c) for c in GLOW["x"][1:] + GLOW["n"][1:]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

def eye_option():
    """NOT the proposal: the shipped skin with clearer eyes (dark lash, violet iris, white), offered next to the unchanged one."""
    im = Image.open(os.path.join(OUT, "hollow_star.png")).convert("RGBA")
    for x, m in ((9, 1), (13, -1)):                                                       # each eye is two pixels wide; the outer one first on her right, last on her left
        for y, pair in ((11, ("#241650", "#241650")), (12, ("#ffffff", "#3c12a8")), (13, ("#ffffff", "#8f3cff"))):
            for i, c in enumerate(pair[::m]): im.putpixel((x + i, y), (*hexrgb(c), 255))
    for x in (42, 46): im.putpixel((x, 11), (0, 0, 0, 0))                                   # two fringe pixels of the hat layer that lay on the lashes
    im.save(os.path.join(OUT, "option_eyes.png"))

if __name__ == "__main__":
    shutil.copy(os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/entity/gacha/hollow_star.png"), os.path.join(OUT, "hollow_star.png")); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "hollow_star_parts"), glow(q, "hollow_star_armour")]
    eye_option(); json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 80, "SUR limit is 80 cubes"; assert sum(x for x, _ in g) / sum(x for _, x in g) < .05, "glow over 5 %"
