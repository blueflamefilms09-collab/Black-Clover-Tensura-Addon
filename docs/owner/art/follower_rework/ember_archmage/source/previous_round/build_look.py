"""Ember Archmage rework, PREVIEW ONLY. Starts from the SHIPPED look (source/shipped, a copy) and keeps every cube and pixel of it; adds rising hair, a floating flame crown,
plume train, sleeve tails, chains, the caldera gem and the small phoenix, plus glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback: not Blockbench, not Blender).
Run: python3 -B build_look.py      writes ../model/"""
import json, os, shutil, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); OLD = os.path.join(HERE, "shipped")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Armour, hexrgb
from skin_render import rot

HOT = ["#ff9b40", "#ffb347", "#ffd66f", "#ffeaa0", "#fff6d8"]
MATS = {"h": ["#970900", "#b72009", "#d6451f", "#ee6232", "#ff7e46"], "i": ["#d6451f", "#ee6232", "#ff7a1c", "#ff8c30", "#ffa844"], "e": HOT,       # the shipped hair and ember pixels, one hotter step for tips
        "r": ["#6e041d", "#8b0e23", "#a8222e", "#be3437", "#d55049"], "d": ["#4d0318", "#5f051c", "#780a20", "#8b0e23", "#a8222e"], "k": ["#150b11", "#1f1119", "#2a1a22", "#332129", "#3c2930"], "g": ["#9b611c", "#c2892e", "#e8b84c", "#ffd163", "#ffd772"], "m": ["#890023", "#d61e32", "#f4363d", "#ff8c30", "#ffeaa0"]}
H, B, RA, LA = "armorHead", "armorBody", "armorRightArm", "armorLeftArm"; GROUPS = {}

def shipped(name):
    """an Armour that already holds the shipped cubes and pixels; new boxes are packed in the empty rows under them."""
    a = Armour(MATS); a.img = Image.open(os.path.join(OLD, name + ".png")).convert("RGBA"); back = {v: k for k, v in reversed(Armour.KIT.items())} if name == "parts" else {}
    for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]:
        if b.get("cubes"): a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])] += b["cubes"]
    a.row = [0, a.img.getbbox()[3] + 1, 0]; return a
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}
sides = lambda w, d, f: {"front": f(w), "back": f(w), "left": f(d), "right": f(d)}
def fill(h, plan):
    q = "".join(c * n for n, c in plan); q = (q + q[-1] * h)[:h]; return lambda w: [c * w for c in q]
def flame(h, plan):
    """rows from a colour plan, cut to a tongue: the tip is one pixel, off the middle."""
    def art(w):
        R = fill(h, plan)(w)
        for y in range(min(w - 1, h - 1)): n = 1 + y; l = (w - n + 1) // 2; R[y] = "." * l + R[y][:n] + "." * (w - n - l)
        return R
    return art
def chain(a, bone, p, steps, up=True, seed=1):
    """boxes end to end, each with its own turn: hair that rises (up) or cloth that falls. steps: (w, h, d, [turn], art(w) -> rows, inflate)."""
    p = np.array(p, float)
    for i, (w, h, d, r, art, inf) in enumerate(steps):
        o = [round(float(v), 3) for v in (p[0] - w / 2, p[1] - (0 if up else h), p[2] - d / 2)]; f = sides(w, d, art); f["top"] = [art(w)[0]] * d; f["bottom"] = [art(w)[-1]] * d
        a.box(bone, o, [w, h, d], f, inf, r, [round(float(v), 3) for v in p], seed=seed + i, mirror=False); p = p + rot(r) @ np.array([0, (h if up else -h) * .88, 0])

def parts():
    a = shipped("parts")
    # side locks that fall in front of the shoulders; the fringe stays the one on the shipped hat layer, so circlet and eyes are free
    group(a, "side_locks", H, lambda: [chain(a, H, (4.7 * s, 29.6, -2.9), [(1, 6, 2, [4, 0, -5 * s], fill(6, [(6, "h")]), .1), (1, 5, 2, [-3, 0, 5 * s], fill(5, [(2, "h"), (2, "i"), (1, "e")]), 0)], False, 5 + s) for s in (-1, 1)])
    # the shipped top knot catches fire: one broad stream bends back and up, a short one licks out on each side of it
    T = lambda h: flame(h, [(1, "e"), (2, "i"), (9, "h")])
    group(a, "hair_top", H, lambda: chain(a, H, (0, 35.8, 2.6), [(4, 4, 3, [-26, 0, -4], fill(4, [(9, "h")]), .1), (3, 6, 2, [-4, 0, -12], T(6), .05)], True, 11))
    group(a, "hair_licks", H, lambda: (chain(a, H, (1.9, 34.4, 2.6), [(3, 5, 3, [-22, 0, 46], fill(5, [(9, "h")]), 0), (2, 6, 2, [-4, 0, 10], T(6), 0)], True, 15), chain(a, H, (-1.9, 34.4, 2.6), [(3, 4, 3, [-26, 0, -48], fill(4, [(9, "h")]), 0), (2, 5, 2, [-6, 0, -8], T(5), 0)], True, 18)))
    # below the shipped back hair three loose streams swing out over the cape and turn up at the ends
    D = lambda h: (lambda w: flame(h, [(1, "e"), (2, "i"), (9, "h")])(w)[::-1])
    group(a, "hair_back", H, lambda: [chain(a, H, (x, 27.2, 4.9), [(w, 7, 1, [16, 0, z], fill(7, [(9, "h")]), .1), (w, 5 + (x == 0), 1, [44, 0, z * 1.8], D(5 + (x == 0)), 0)], False, 21 + int(x)) for x, w, z in ((0, 4, 2), (-2.9, 3, 13), (2.9, 3, -15))])
    # the small phoenix of her perk, at her left shoulder; it circles her
    c = np.array([15.0, 27, -1]); f = lambda o, s, art, r=None, pv=None, inf=0, sd=40, l=0: a.box(B, [float(v) for v in c + o], s, art, inf, r, None if pv is None else [float(v) for v in c + pv], seed=sd, lift=l, mirror=False)
    def bird():
        f([-1.5, -1, -2], [3, 3, 5], {"front": ["iii", "iei", "iei"], "back": ["hhh"] * 3, "left": ["iihhh", "eiihh", "eeiii"], "right": ["hhhii", "hhiie", "iiiee"], "top": ["hhh", "hhh", "ihi", "ihi", "iii"], "bottom": ["eee"] * 5}, [-24, 0, 0], [0, 0, 0])
        f([-1, 2.1, -3.8], [2, 2, 2], {"front": ["ii", "ii"], "left": ["ki", "ii"], "right": ["ik", "ii"], "top": ["hh"] * 2, "back": ["hh"] * 2, "bottom": ["ii"] * 2}, None, None, .1, 41, 1)
        f([-.5, 2.1, -5.4], [1, 1, 2], "g", None, None, -.05, 42, 1); f([-.5, 3.9, -3], [1, 3, 2], {"left": ["e.", "ie", "hi"], "right": [".e", "ei", "ih"], "back": ["e", "i", "h"], "front": ["e", "i", "h"]}, [-30, 0, 0], [0, 4, -2], 0, 43)
        for s in (1, -1):
            fl = lambda R: R if s > 0 else [q[::-1] for q in R]; near = {k: fl(["ggggg", "hhiii", "hiiie", "iiiee"]) for k in ("top", "bottom")} | {"front": ["ggggg"], "back": ["eeeee"]}; far = {k: fl(["gggg.", "hiiig", "iiie.", "iee.."]) for k in ("top", "bottom")} | {"front": ["g" * 5]}
            f([1.2 if s > 0 else -6.2, .8, -2], [5, 1, 4], near, [48, 0, 28 * -s], [1.2 * s, 1.3, 0], 0, 44); f([5.2 if s > 0 else -10.2, 3.0, -1.6], [5, 1, 4], far, [48, 0, 4 * s], [5.2 * s, 3.5, 0], -.02, 45)
        for x, r in ((-1.3, [22, 0, 10]), (.3, [36, 0, -8])): f([x, -9, 1.8], [1, 9, 1], sides(1, 1, fill(9, [(3, "h"), (3, "i"), (1, "g"), (2, "e")])), r, [x + .5, -.4, 2.3], 0, 46)
    group(a, "fledgling", B, bird); a.save(os.path.join(OUT, "ember_archmage_parts"), kit=True)
    for g in GROUPS.values(): g.update(file="ember_archmage_parts", bone=Armour.KIT[g["bone"]])
    return a

def armour():
    a = shipped("armour"); one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # the crown of floating flame: five tongues that hang over the shipped circlet and touch nothing
    def crown():
        for x, z, h, w, d, r in ((0, -4.7, 5, 3, 1, 0), (-3.7, -4.5, 4, 2, 1, -8), (3.7, -4.5, 4, 2, 1, 8), (-5.0, .6, 4, 1, 3, -10), (5.0, .6, 4, 1, 3, 10)):
            art = flame(h, [(1, "e"), (2, "i"), (9, "h")]); one(H, [x - w / 2, 34.2, z - d / 2], [w, h, d], {**sides(w, d, art), "bottom": ["i" * w] * d}, .05, [-8 if z < -3 else 0, 0, r], [x, 34.2, z], seed=31)
    group(a, "crown_flames", H, crown)
    # the caldera gem on the shipped belt, and one gold chain with an ember drop on her left hip
    one(B, [-1.5, 12.4, -4.3], [3, 4, 2], {"front": [".g.", "gmg", "gmg", ".g."], "top": [".g."] * 2, "left": ["..", "gg", "gg", ".."], "right": ["..", "gg", "gg", ".."], "bottom": [".g."] * 2}, .05, seed=7)
    group(a, "chains", B, lambda: [one(B, [3.4 * s - .5, 7.6 - (s < 0), -4.0], [1, 6 + (s < 0), 1], sides(1, 1, lambda n, s=s: ["g", "g", "."][:3 - (s > 0)] + ["g", "g", "g", "m"]), -.1, [0, 0, 18 * s], [3 * s, 13.4, -3.6], seed=33) for s in (1,)])
    # the train: four plumes of cloth beside and under the shipped cape, like the tail of a bird
    def plume(w, h, m):
        def low(n):
            if n < 3: return [m * n] * (h - 1) + ["i" * n]
            k = n // 2; R = ["g" + m * (n - 2) + "g" for _ in range(h)]; R[h - 5] = "g" + "g".center(n - 2, m) + "g"; R[h - 4] = "g" + ("gmg" if n > 4 else "mm").center(n - 2, m)[:n - 2] + "g"; R[h - 2] = "." + "i" * (n - 2) + "."; R[h - 1] = "." * k + "e" + "." * (n - k - 1); return R
        return low
    for i, (x, w, h1, h2, m, r1, r2) in enumerate(((-3.4, 5, 7, 9, "d", [18, 0, 17], [30, 0, 24]), (3.4, 5, 7, 9, "d", [18, 0, -17], [30, 0, -24]), (-4.8, 4, 6, 8, "r", [8, 24, 24], [14, 24, 34]), (4.8, 4, 6, 8, "r", [8, -24, -24], [14, -24, -34]))):
        group(a, f"plume_{i + 1}", B, lambda: chain(a, B, (x, 13.4, 3.0 - .8 * (i > 1)), [(w, h1, 1, r1, fill(h1, [(9, m)]), .02 * i), (w, h2, 1, r2, plume(w, h2, m), .02 * i)], False, 20 + 2 * i))
    # a long tail of cloth on the back of each shipped sleeve
    f = {"front": ["dddd"] * 7 + [".dd.", ".i.."], "back": ["rrrr", "rrrr", "rggr", "rrrr", "rrrr", "rggr", "gggg", ".ii.", ".e.."], "left": ["r"] * 7 + [".", "."], "right": ["r"] * 7 + [".", "."]}
    n = len(a.cubes[RA]); a.box(RA, [-7.7, 5.4, 2.7], [4, 9, 1], f, 0, [14, 0, 4], [-5.5, 14, 2.7], seed=11); GROUPS["sleeve_tails"] = {"bone": RA + "+" + LA, "cubes": [n, n]}
    a.save(os.path.join(OUT, "ember_archmage_armour")); [g.setdefault("file", "ember_archmage_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    """the light: hot tips, gems, and the ember pixels of the shipped pieces. Everything else stays lit by the world."""
    hot = {hexrgb(c) for c in HOT[1:] + ["#ff8c30", "#ff9d44", "#ffa844", "#f4363d", "#ff544e"] if c not in ("#ffd66f",)}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    shutil.copyfile(os.path.join(OLD, "skin.png"), os.path.join(OUT, "ember_archmage.png")); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "ember_archmage_parts"), glow(q, "ember_archmage_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", [f"{a}/{b}" for a, b in g]); assert sum(n) <= 80, "UR limit is 80 cubes"
    for name, a in (("parts", p), ("armour", q)):                 # nothing of the shipped look may be lost
        old = np.asarray(Image.open(os.path.join(OLD, name + ".png")).convert("RGBA")); m = old[..., 3] > 0; assert (np.asarray(a.img)[m] == old[m]).all()
        for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]: assert all(c in a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])] for c in b.get("cubes", []))
