"""Ember Archmage rework, PREVIEW ONLY. Starts from the SHIPPED look (source/shipped, a copy) and keeps every cube and pixel of it; adds burning hair, a floating flame crown,
plume train, sleeve tails, a chain, the caldera gem and the small phoenix, plus glow masks. Every added cube is a solid box: no cut-out pixels, so nothing can hang loose. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback: not Blockbench, not Blender).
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
        "r": ["#6e041d", "#8b0e23", "#a8222e", "#be3437", "#d55049"], "d": ["#4d0318", "#5f051c", "#780a20", "#8b0e23", "#a8222e"], "k": ["#150b11", "#1f1119", "#2a1a22", "#332129", "#3c2930"], "g": ["#9b611c", "#c2892e", "#e8b84c", "#ffd163", "#ffd772"], "y": ["#f5b23e", "#ffbf4e", "#ffcf62", "#ffdb7c", "#ffe696"], "o": ["#ee7a24", "#f28630", "#ff9438", "#ffa040", "#ffad4c"], "w": ["#3d0214", "#4d0318", "#5a051b", "#690a20", "#780a20"], "R": ["#6e041d", "#8b0e23", "#98182a", "#a8222e", "#be3437"], "u": ["#5a1410", "#7a1c12", "#97290f", "#a83614", "#b84a1c"], "m": ["#890023", "#d61e32", "#f4363d", "#ff8c30", "#ffeaa0"]}
H, B, RA, LA = "armorHead", "armorBody", "armorRightArm", "armorLeftArm"; GROUPS = {}

def shipped(name):
    """an Armour that already holds the shipped cubes and pixels; new boxes are packed in the empty rows under them."""
    a = Armour(MATS); a.img = Image.open(os.path.join(OLD, name + ".png")).convert("RGBA"); a.old = a.img.copy()
    for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]:
        if b.get("cubes"): a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])] += b["cubes"]
    a.row = [0, a.img.getbbox()[3] + 1, 0]; return a
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}
sides = lambda w, d, f: {"front": f(w), "back": f(w), "left": f(d), "right": f(d)}
def blaze(h, t0, t1, seed, pal=((.52, "h"), (.86, "i"), (9, "e")), up=True):
    """rows of living fire: t runs from root (t0) to tip (t1), and every column changes colour at its own height, so there are no straight bands. No pixel is left empty."""
    def art(w):
        g = np.random.default_rng(seed * 7 + w); jit = g.uniform(-.17, .17, w); R = []
        for y in range(h): t = t0 + (t1 - t0) * (y + .5) / h; R.append("".join(next(c for lim, c in pal if t + jit[x] * (t > .15) < lim) for x in range(w)))
        return R[::-1] if up else R
    return art
def chain(a, bone, p, steps, up=True, seed=1, ov=.86):
    """solid boxes end to end, each with its own turn: hair that rises (up) or cloth that falls. steps: (w, h, d, [turn], art(w) -> rows, inflate)."""
    p = np.array(p, float)
    for i, (w, h, d, r, art, inf) in enumerate(steps):
        o = [round(float(v), 3) for v in (p[0] - w / 2, p[1] - (0 if up else h), p[2] - d / 2)]; f = sides(w, d, art); f["top"] = [art(w)[0]] * d; f["bottom"] = [art(w)[-1]] * d
        a.box(bone, o, [w, h, d], f, inf, r, [round(float(v), 3) for v in p], seed=seed + i, mirror=False); p = p + rot(r) @ np.array([0, (h if up else -h) * ov, 0])

def parts():
    a = shipped("parts"); D = ((.6, "h"), (.9, "i"), (9, "o"))                      # hair stays red and orange; only the crown is gold
    # one lock in front of each shoulder; the fringe stays the one on the shipped hat layer, so circlet and eyes are free
    group(a, "side_locks", H, lambda: [chain(a, H, (4.75 * s, 29.8, -2.7), [(1, h, 2, [3, 0, -4 * s], blaze(h, 0, .9, 5 + s, D, False), .1)], False, 5 + s) for s, h in ((-1, 10), (1, 8))])
    # the shipped top knot catches fire: three tongues, 3-2-1 wide, all bent the same way (back and to her right) as by one wind; each has its own height
    def tongue(p, hs, rs, sd): chain(a, H, p, [(w, h, w, r, blaze(h, i / 3, (i + 1) / 3 - .02, sd + i, D), .06 - .03 * i) for i, (w, h, r) in enumerate(zip((3, 2, 1), hs, rs))], True, sd)
    group(a, "hair_top", H, lambda: tongue((.2, 35.6, 2.6), (4, 4, 4), ([-10, 0, 6], [-20, 0, -8], [-30, 0, -26]), 11))
    group(a, "hair_licks", H, lambda: (tongue((1.7, 34.2, 2.9), (3, 3, 3), ([-24, 0, 30], [-26, 0, 14], [-32, 0, -8]), 15), tongue((-1.6, 34.0, 3.0), (3, 4, 4), ([-24, 0, -14], [-30, 0, -28], [-36, 0, -44]), 19)))
    # over the shipped back hair: three streams, 2 deep at the root, each bent at its own height, and a short upper layer lying over them
    def back():
        S = lambda p, st, sd: chain(a, H, p, [(w, h, d, r, blaze(h, t, u, sd + i, D, False), inf) for i, (w, h, d, r, t, u, inf) in enumerate(st)], False, sd)
        S((.2, 30.0, 4.6), [(3, 9, 2, [7, 0, 2], .1, .6, 0), (2, 7, 1, [17, 0, -5], .5, 1, 0)], 21); S((-2.5, 30.2, 4.3), [(2, 6, 2, [7, 0, 7], .1, .5, .04), (2, 6, 1, [15, 0, 2], .45, .98, -.05)], 24)
        S((2.7, 30.2, 4.3), [(2, 10, 2, [9, 0, -6], .1, .95, .02)], 27); S((-.6, 31.4, 5.0), [(3, 6, 2, [4, 0, 5], .05, .66, .05)], 29)
    group(a, "hair_back", H, back)
    # the small phoenix of her perk. It circles her (nose forward) at radius 17; here it is at her left
    c = np.array(BIRD); f = lambda o, s, art, r=None, pv=None, inf=0, sd=40, l=0: a.box(B, [float(v) for v in c + o], s, art, inf, r, None if pv is None else [float(v) for v in c + pv], seed=sd, lift=l, mirror=False)
    def bird():
        f([-1, -1, -2], [2, 2, 4], {"front": ["ie", "ei"], "back": ["hh"] * 2, "left": ["iihh", "eiih"], "right": ["hhii", "hiie"], "top": ["hh", "hh", "ih", "ii"], "bottom": ["ei"] * 4}, [-24, 0, 0], [0, 0, 0], .1)
        f([-1, 1.3, -3.2], [2, 2, 2], {"front": ["ii", "ii"], "left": ["ki", "ii"], "right": ["ik", "ii"], "top": ["hh"] * 2, "back": ["hh"] * 2, "bottom": ["ii"] * 2}, None, None, -.1, 41, 1)
        f([-.5, 1.3, -4.5], [1, 1, 2], "g", None, None, -.1, 42, 1); f([-.5, 2.9, -2.4], [1, 3, 1], {"left": ["e", "i", "h"], "right": ["e", "i", "h"], "back": ["e", "i", "h"], "front": ["e", "i", "h"], "top": ["e"], "bottom": ["h"]}, [-34, 0, 0], [0, 3, -2], 0, 43)
        for s in (1, -1):
            fl = lambda R: R if s > 0 else [q[::-1] for q in R]; near = {k: fl(["hhi", "hii", "iig"]) for k in ("top", "bottom")} | {"front": ["hhh"], "back": ["ggg"]}; far = {k: fl(["hiig", "iigg"]) for k in ("top", "bottom")} | {"front": ["hhig"], "back": ["gggg"]}
            for q in (near, far): q["left"] = q["right"] = ["h" * (3 if q is near else 2)]
            f([.8 if s > 0 else -3.8, .3, -1.6], [3, 1, 3], near, [18, 0, 26 * -s], [.8 * s, .8, 0], 0, 44); f([3.2 if s > 0 else -7.2, 1.5, -1.3], [4, 1, 2], far, [18, 0, 6 * s], [3.2 * s, 1.9, 0], -.02, 45)
        for x, h, r in ((-1.0, 6, [38, 0, 9]), (0, 5, [52, 0, -10])): f([x, -h, 1.4], [1, h, 1], sides(1, 1, lambda w, h=h: (["h", "h", "h", "i", "i", "g"][-h:])) | {"bottom": ["g"], "top": ["h"]}, r, [x + .5, -.2, 1.8], 0, 46)
    group(a, "fledgling", B, bird); a.save(os.path.join(OUT, "ember_archmage_parts"), kit=True)
    for g in GROUPS.values(): g.update(file="ember_archmage_parts", bone=Armour.KIT[g["bone"]])
    return a

BIRD = [17.0, 30.5, 2.0]
def armour():
    a = shipped("armour"); one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # the crown of floating flame: five small solid points of pale gold over the shipped circlet; they touch nothing, and four units of air are between them and the hair
    def crown():
        for x, z, w, r in ((0, -4.9, 2, 0), (-3.1, -4.6, 2, -7), (3.1, -4.6, 2, 7)):
            t = x == 0; pv = [x, 34.3, z]; one(H, [x - w / 2, 34.3, z - .5], [w, 2, 1], {**sides(w, 1, lambda n: ["y" * n, "o" * n]), "top": ["y" * w], "bottom": ["o" * w]}, 0, [-6, 0, r], pv, seed=31)
            one(H, [x - .5, 36.1, z - .5], [1, 2 + t, 1], "y", -.1, [-6, 0, r], pv, seed=32, lift=1)
        for x in (-5.0, 5.0): one(H, [x - .5, 34.3, -1.6], [1, 3, 1], {**sides(1, 1, lambda n: ["y" * n, "y" * n, "o" * n]), "top": ["y"], "bottom": ["o"]}, -.05, [0, 0, 9 * (1 if x > 0 else -1)], [x, 34.3, -1.1], seed=33)
    group(a, "crown_flames", H, crown)
    # the caldera gem, flat on the shipped belt; two short links of gold with an ember drop, hanging against the skirt on her left hip
    one(B, [-1.5, 12.4, -3.75], [3, 4, 1], {"front": ["ggg", "gmg", "gmg", "ggg"], "back": ["ggg"] * 4, "top": ["ggg"], "bottom": ["ggg"], "left": ["g"] * 4, "right": ["g"] * 4}, .05, seed=7)
    group(a, "chains", B, lambda: [one(B, [3.55, 10.9, -3.45], [1, 2, 1], "g", -.12, seed=33, lift=1), one(B, [3.55, 7.2, -3.45], [1, 3, 1], {**sides(1, 1, lambda n: ["g" * n, "g" * n, "m" * n]), "top": ["g"], "bottom": ["m"]}, -.12, seed=34)])
    # the train: six long feathers of heavy cloth in two layers, under and beside the shipped cape. No elbows: the under feather comes out from below the upper one at a flatter angle.
    # inner pair: dark wine with a raised gold quill; outer pair: plain crimson, tucked in. Her right side leaves a gap for the staff.
    def cloth(h, m, trim, tip="d"):
        def low(n):
            c = n // 2; R = [(trim + m * (n - 2) + trim) if trim else m * n for _ in range(h)]
            if n == 3: R = [m + "g" + m for _ in range(h)]
            R[-1] = tip * n; return R
        return low
    for i, (x, y, z, st) in enumerate(PLUMES):
        group(a, f"plume_{i + 1}", B, lambda: [chain(a, B, (x + dx, y - dy, z + dz), [(w, h, 1, r, cloth(h, m, tr, tp), .02 * i)], False, 20 + 2 * i + k) for k, (dx, dy, dz, w, h, r, m, tr, tp) in enumerate(st)])
    # a tail of plain dark cloth behind each shipped sleeve; short, and hung from its top edge so that it can stay upright when the arm is raised
    n = len(a.cubes[RA]); f = {"front": ["kkkk"] * 7, "back": ["kkkk"] * 5 + ["gggg", "kkkk"], "left": ["k"] * 5 + ["g", "k"], "right": ["k"] * 5 + ["g", "k"], "bottom": ["kkkk"], "top": ["kkkk"]}
    a.box(RA, [-7.7, 5.6, 2.5], [4, 7, 1], f, 0, [10, 0, 3], [-5.7, 12.6, 2.5], seed=11); GROUPS["sleeve_tails"] = {"bone": RA + "+" + LA, "cubes": [n, n]}
    a.save(os.path.join(OUT, "ember_archmage_armour")); [g.setdefault("file", "ember_archmage_armour") for g in GROUPS.values()]; return a
# x, y, z of the root, then (offset x, down, z, width, height, turn, cloth, edge, hem) per feather
PLUMES = ((-2.6, 14.0, 3.9, ((-.4, 4.6, .4, 4, 9, [20, 0, 9], "d", "", "u"), (0, 0, .7, 3, 10, [13, 0, 6], "w", "", "u"))),
          (2.6, 14.0, 3.9, ((.4, 4.6, .4, 4, 10, [20, 0, -11], "d", "", "u"), (0, 0, .7, 3, 10, [13, 0, -7], "w", "", "u"))),
          (-2.5, 12.6, 3.2, ((0, 0, 0, 3, 11, [11, 4, 9], "R", "", "u"),)),
          (2.9, 13.0, 3.3, ((0, 0, 0, 3, 12, [13, -4, -9], "R", "", "u"),)))

def glow(a, name):
    """the light: hot tips, gems, and the ember pixels of the shipped pieces. Everything else stays lit by the world."""
    hot = {hexrgb(c) for c in HOT[1:2] + HOT[3:] + MATS["y"][3:] + ["#ff9d44", "#ffa844", "#f4363d", "#ff544e"]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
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
        for i, c in ((i, c) for q in a.cubes.values() for i, c in enumerate(q)):       # every new box is closed: no empty texel on any of its faces
            u, v = c["uv"]; W, Y, Z = c["size"]; new = v > a.old.getbbox()[3]
            if new: alpha = np.asarray(a.img)[..., 3]; assert (alpha[v + Z:v + Z + Y, u:u + 2 * (W + Z)] > 0).all() and (alpha[v:v + Z, u + Z:u + Z + 2 * W] > 0).all(), (name, c)
        for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]: assert all(c in a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])] for c in b.get("cubes", []))
