"""Crimson Sovereign rework, PREVIEW ONLY. Starts from the SHIPPED look (source/shipped, a copy), keeps every part and every gold bar of it, and adds hair, four short crown blades, the throne of swords (three),
a wind-blown cape, a fur mantle, a star brooch and the ribbon, plus a glow mask. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback: not Blockbench, not Blender).
Run: python3 -B build_look.py      writes ../model/"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); OLD = os.path.join(HERE, "shipped"); ID = "crimson_sovereign"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Armour, face_rects, hexrgb, BASE, OVER, SIZE
from skin_render import rot

K, G = ["#0b080e", "#130e17", "#1c1620", "#241c28", "#2c232f"], ["#965d20", "#bb8333", "#e0b050", "#fccd68", "#ffd578"]
MATS = {"k": K, "g": G, "c": ["#7a0027", "#99092c", "#b81e38", "#d03140", "#e8484b"], "w": ["#b5afb9", "#d3ccd8", "#f4f0f6", "#fdf9ff", "#fefaff"], "r": ["#d03140", "#e8484b", "#ff5a5d", "#ff716a", "#ffa89a"],     # the shipped armour ramps
        "h": ["#1c1118", "#21121b", "#2a1a22", "#322028", "#46303a"], "s": ["#6d7086", "#8b8fa4", "#adb2c4", "#cfd3de", "#eceff5"], "v": ["#a60b2f", "#c4203a", "#d61e34", "#e8303c", "#ff4a4a"], "d": ["#4c0a1c", "#5f0c22", "#7a1030", "#99092c", "#b81e38"],
        "1": ["#d3ccd8"] * 5, "2": ["#e4dee8"] * 5, "3": ["#f4f0f6"] * 5,
        "4": ["#99092c"] * 5, "5": ["#a81330"] * 5, "6": ["#b81e38"] * 5}     # cape: folds that run unbroken through all lengths of a panel
         # fur: three close steps between the collar's own whites
H, B, RA, LA = "armorHead", "armorBody", "armorRightArm", "armorLeftArm"; GROUPS = {}

def shipped(name):
    a = Armour(MATS); a.img = Image.open(os.path.join(OLD, name + ".png")).convert("RGBA")
    for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]:
        if b.get("cubes"): a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])] += b["cubes"]
    a.row = [0, a.img.getbbox()[3] + 1, 0]; return a
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS.setdefault(name, {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]})
sides = lambda w, d, f: {"front": f(w), "back": [q[::-1] for q in f(w)], "left": f(d), "right": [q[::-1] for q in f(d)]}      # both sides of one cut-out agree
def chain(a, bone, p, steps, seed=1):
    """boxes hung end to end from p, each with its own turn. steps: (w, h, d, [turn], faces, inflate)"""
    p = np.array(p, float)
    for i, (w, h, d, r, f, inf) in enumerate(steps):
        a.box(bone, [round(float(v), 3) for v in (p[0] - w / 2, p[1] - h, p[2] - d / 2)], [w, h, d], f, inf, r, [round(float(v), 3) for v in p], seed=seed + i, mirror=False); p = p + rot(r) @ np.array([0, -h * .9, 0])

def strand(w, h, d, tip=0, streak=False):
    """hair: full rows, then cut to an off-centre point; streak = his crimson streak runs down one column."""
    def art(n):
        R = [("c" if streak else "h") + "h" * (n - 1) for _ in range(h)]
        for k in range(min(tip, n - 1)): y = h - tip + k; c = n - 1 - k; R[y] = R[y][:c] + "." * (n - c)
        return R
    f = sides(w, d, art); f["top"] = ["h" * w] * d
    if d == 1 and tip: f["left"] = f["left"][:h - tip] + ["."] * tip          # the cut side has no edge left hanging in the air
    return f

def parts():
    a = shipped("parts")
    # long hair to the waist, three strands blown to his RIGHT like the cape; no two at one angle. They lean back 8 to 11 degrees at most, so the throne swords stay free of them
    S = ((-3.0, 3, 8, 7, 3, -7), (0, 4, 9, 7, 4, -2), (3.0, 3, 8, 6, 2, -4))
    group(a, "hair_back", H, lambda: [chain(a, H, (x, 27.4, 5.0 + .12 * i), [(w, h1, 1, [r, 0, z], strand(w, h1, 1), .1), (w, h2, 1, [r + 6 + i, 0, z - 6], strand(w, h2, 1, 2, i == 0), 0)], 5 + 3 * i) for i, (x, w, h1, h2, r, z) in enumerate(S)])
    # one lock in front of each ear, behind the plane of the face. The shipped crimson streak runs down the right one
    group(a, "side_locks", H, lambda: [a.box(H, [4.5 * s - .5, 29.4 - h, -3.4], [1, h, 2], {**strand(1, h, 2, 1, s < 0), "front": ["h"] * (h - 1) + ["."]}, .1, [2, 0, 4 * s], [4.5 * s, 29.4, -2.4], seed=20 + s, mirror=False) for s, h in ((-1, 7), (1, 6))])
    # fringe: one lock between the brows, one pixel below the band, never on an eye
    fringe = lambda: a.box(H, [-1, 28, -4.6], [2, 1, 1], sides(2, 1, lambda n: ["h" * n]), 0, seed=31, mirror=False)
    group(a, "fringe", H, fringe); a.save(os.path.join(OUT, ID + "_parts"), kit=True)
    for g in GROUPS.values(): g.update(file=ID + "_parts", bone=Armour.KIT[g["bone"]])
    return a

def repaint(a, bone, i, pick, mat):
    """shipped pixels of one box get another material of the same shade step, where pick(face, x, y, w, h) says so."""
    c = a.cubes[bone][i]; all5 = {hexrgb(v): (k, n) for k in "kgcwr" for n, v in enumerate(MATS[k])}
    for f, (u, v, w, h) in face_rects(*c["uv"], c["size"]).items():
        for y in range(h):
            for x in range(w):
                p = a.img.getpixel((u + x, v + y))
                if p[3] and pick(f, x, y, w, h): a.img.putpixel((u + x, v + y), (*a.mats[mat][all5[p[:3]][1]], 255))

def armour():
    a = shipped("armour"); one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # his crown: same band, ruby and five prongs. The prongs now fan out and lean back like blades
    for i, r in zip(range(1, 6), (20, 10, 0, -10, -20)):
        c = a.cubes[H][i]; x = c["origin"][0] + .5; c["rotation"], c["pivot"] = [9, 0, -r], [x, 31.6, -4.2]
    def blades():                                               # the four blades of Blade Crown: short steel points lying flat along the band, two on each side, under the hair
        for s in (-1, 1):
            for z in (-3.6, .4): one(H, [4.95 * s - .5, 29.9, z], [1, 1, 4], {"left": ["gsss"], "right": ["sssg"], "top": ["s"] * 3 + ["g"], "bottom": ["s"] * 3 + ["g"], "front": ["g"], "back": ["s"]}, -.14, [-9, 0, 0], [4.95 * s, 30.4, z], seed=41)
    group(a, "crown_blades", H, blades)
    # the throne behind him: three swords in a fan, tips together, hilts apart, so there is open air beside the crown. The middle one stands lower than the crown and never shows over it
    def sword(x, y, lean, n):
        pv = [x, y, 11.5]
        b = lambda w: ["g" * w] + [("sc" if w == 2 else "s")] * (n - 6) + ["s" * w] * 3 + [("s." if w == 2 else "s")] * 2
        f = sides(2, 1, b); f["left"] = f["left"][:-2] + ["."] * 2; one(B, [x - 1, y - n, 11], [2, n, 1], f, 0, [0, 0, lean], pv, seed=51)
        one(B, [x - 2.5, y, 10.5], [5, 1, 2], {**sides(5, 2, lambda w: ["ggrgg"] if w == 5 else ["gg"]), "top": ["ggggg"] * 2, "bottom": ["ggggg"] * 2}, 0, [0, 0, lean], pv, seed=52)
        one(B, [x - .5, y + 1, 11], [1, 5, 1], {**sides(1, 1, lambda w: ["g", "k", "k", "k", "k"]), "top": ["g"]}, .05, [0, 0, lean], pv, seed=53)
    for i, (x, y, l, n) in enumerate(((0, 30.0, 0, 17), (-10.6, 29.0, -15, 16), (10.6, 29.0, 15, 16))): group(a, f"throne_sword_{i + 1}", B, lambda: sword(x, y, l, n))
    # the cape blows to his right: three short lengths a side, each turned a little more than the last. Red to the edge like the shipped board it lies on, gold on the hem only
    def cloth(w, h, last): o = (8 - w) // 2; R = ["45665455"[o:o + w]] * (h - last) + ["g" * w] * last; return {"back": R, "front": [(q if q[0] == "g" else "d" * w) for q in R], "left": ["4"] * (h - last) + ["g"] * last, "right": ["4"] * (h - last) + ["g"] * last, "bottom": [("g" if last else "d") * w]}
    for n, x, z, st in (("cape_right", -3.4, 4.2, ((6, 7, [6, 0, 3]), (7, 8, [12, 0, 6]), (8, 7, [18, 0, 9]))), ("cape_left", 3.6, 4.0, ((4, 7, [6, 0, -2]), (5, 7, [11, 0, -4]), (6, 6, [16, 0, -7])))):
        group(a, n, B, lambda: chain(a, B, (x, 23.4, z), [(w, h, 1, r, cloth(w, h, int(i == 2)), .03 + .04 * (i == 1)) for i, (w, h, r) in enumerate(st)], 61))
    # one-sided dress, as on the card: fur on the right shoulder, the gold star with its ruby on the left
    tuft = lambda w: [("332" * 4)[:w], ("321" * 4)[:w], ("23" + "332" * 4)[:w], (".3" + "2.3" * 4)[:w]]
    f = {**sides(6, 7, tuft), "top": [("332332" if y % 4 < 2 else "233233") if y % 2 else ("323323" if y % 4 < 2 else "232232") for y in range(7)]}; one(RA, [-10.1, 21.9, -3.7], [6, 4, 7], f, .1, [0, 0, 6], [-5, 24, 0], seed=71)
    at = [7.8, 22.3, -3.6]                                       # a brooch: two crossed plates seated on the pauldron's front, tilted like it, and a ruby that stands out
    for h, z, t, w in ((3, -4.0, -6, "g"), (3, -4.35, 39, "g"), (1, -4.9, -6, "r")): one(LA, [at[0] - h / 2, at[1] - h / 2, z], [h, h, 1], w, 0, [0, 0, t], at, seed=72, lift=-1 if z == -4.0 else 0)
    group(a, "ribbon", B, lambda: one(B, [2.4, 7.6, -4.3], [2, 14, 1], {**sides(2, 1, lambda w: ["g" * w] + ["c" * w] * 8 + ["g" * w, "c" * w, "g" * w, "c" * w] + ["g" + "." * (w - 1)]), "bottom": ["gg"]}, 0, [-3, 0, -5], [3.4, 21.6, -3.8], seed=82))
    a.save(os.path.join(OUT, ID + "_armour")); [g.setdefault("file", ID + "_armour") for g in GROUPS.values()]; return a

def skin():
    """the shipped skin, but: both eyes get the fixed head's full eye (dark lash, white, iris, same rows); the scar runs on under the eye instead of through it, darker than the iris; black gauntlet hands on the overlay."""
    im = Image.open(os.path.join(OLD, "skin.png")).convert("RGBA"); P = lambda x, y, c: im.putpixel((8 + x, 8 + y), (*hexrgb(c), 255))
    for out, inn in ((1, 2), (6, 5)):
        P(out, 3, "#1a1018"); P(inn, 3, "#1a1018"); P(out, 4, "#ffffff"); P(inn, 4, "#7a1020"); P(out, 5, "#ffffff"); P(inn, 5, "#ff4a5a")
    P(6, 6, "#87002a"); P(6, 7, "#b5585c"); im.putpixel((40 + 2, 8 + 3), (0, 0, 0, 0))      # the streak's last pixel lay on the right lash; the streak now runs down the right side lock
    for part in ("arm_r", "arm_l"):
        for f, (u, v, w, h) in face_rects(*OVER[part], SIZE[part]).items():
            for y in range(h):
                for x in range(w):
                    if f == "bottom" or (f != "top" and y >= 9): im.putpixel((u + x, v + y), (*hexrgb(G[2 - (x in (0, w - 1))] if y == 9 and f != "bottom" else K[2 + (x in (1, 2)) - (y == 11)]), 255))
    im.save(os.path.join(OUT, ID + ".png"))

def glow(a, name, hot):
    """light: the rubies on crown, brooch and throne swords. Everything else stays lit by the world."""
    g = Image.new("RGBA", a.img.size); n = t = 0
    for y in range(a.img.height):
        for x in range(a.img.width):
            p = a.img.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = glow(q, ID + "_armour", {hexrgb(c) for c in MATS["r"][2:] + MATS["v"][2:]})
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 65, "more than 65 cubes is too heavy for him"
    for name, a in (("parts", p), ("armour", q)):                 # every shipped cube is still there, same place and size
        for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]:
            for c in b.get("cubes", []): assert any(c["origin"] == d["origin"] and c["size"] == d["size"] and c["uv"] == d["uv"] for d in a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])])
    root = np.array([0, 27.4, 5.])                               # where the hair hangs and sways from
    def depth(a, bone, g, sway=0):
        out = []
        for c in a.cubes[bone][GROUPS[g]["cubes"][0]:GROUPS[g]["cubes"][1] + 1]:
            for k in np.ndindex(2, 2, 2): v = rot(c["rotation"]) @ (np.array(c["origin"]) + np.array(k) * c["size"] - c["pivot"]) + c["pivot"]; out.append((rot([sway, 0, 0]) @ (v - root) + root)[2])
        return out
    gap = min(min(depth(q, B, f"throne_sword_{i}")) for i in (1, 2, 3)) - max(depth(p, H, "hair_back", 4)); print("free space, hair at full sway to swords:", round(gap, 2)); assert gap >= 1
