"""Crimson Sovereign rework, PREVIEW ONLY. Starts from the SHIPPED look (source/shipped, a copy), keeps every part of it, and adds hair, crown blades, the throne of swords, a wind-blown cape,
fur, medallion, chains, ribbon and coat skirts, plus glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback: not Blockbench, not Blender).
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
        "h": ["#1c1118", "#21121b", "#2a1a22", "#322028", "#46303a"], "s": ["#6d7086", "#8b8fa4", "#adb2c4", "#cfd3de", "#eceff5"], "v": ["#a60b2f", "#c4203a", "#d61e34", "#e8303c", "#ff4a4a"], "d": ["#4c0a1c", "#5f0c22", "#7a1030", "#99092c", "#b81e38"]}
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
    # long hair to the waist, four strands, blown to his left as on the card; no two at one angle
    S = ((-3.1, 3, 8, 7, 7, -5), (-.9, 3, 9, 8, 11, 2), (1.4, 3, 9, 7, 6, 8), (3.6, 3, 8, 8, 13, 15))
    group(a, "hair_back", H, lambda: [chain(a, H, (x, 27.4, 4.9 + .12 * i), [(w, h1, 1, [r, 0, z], strand(w, h1, 1), .1), (w, h2, 1, [r + 12, 0, z + 9], strand(w, h2, 1, 2, i == 2), 0)], 5 + 3 * i) for i, (x, w, h1, h2, r, z) in enumerate(S)])
    group(a, "side_locks", H, lambda: [chain(a, H, (4.5 * s, 29.2, -3.2), [(1, 5, 2, [2, 0, 5 * s], strand(1, 5, 2), .12), (1, 6 - (s > 0), 2, [-5, 0, -2 * s], strand(1, 6 - (s > 0), 2, 1), 0)], 20 + s) for s in (-1, 1)])
    # fringe: a lock between the eyes with the crimson streak, short ones at the temples. Both eyes stay free
    def fringe():
        chain(a, H, (.2, 29.4, -4.75), [(2, 2, 1, [-6, 0, 14], strand(2, 2, 1, 1), 0)], 31)
        chain(a, H, (-3.1, 29.4, -4.7), [(2, 2, 1, [-6, 0, 24], strand(2, 2, 1, 1), 0)], 33); chain(a, H, (3.3, 29.4, -4.7), [(2, 2, 1, [-8, 0, -20], strand(2, 2, 1, 1), 0)], 35)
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
    # black plate again, gold only as trim: the upright gold bars of the limbs become plate; rims, crest, belt and tabard frame stay gold
    side = lambda f, x, y, w, h: f in ("front", "back", "left", "right") and x in (0, w - 1) and 0 < y < h - 1
    repaint(a, RA, 3, side, "k"); repaint(a, "armorRightLeg", 0, lambda *q: side(*q) and q[2] != 4, "k"); repaint(a, B, 0, lambda f, x, y, w, h: side(f, x, y, w, h) and f != "front", "k")
    for y, xs in ((3, (0, 3)), (4, (1, 2)), (5, ())): repaint(a, "armorRightLeg", 0, lambda f, x, yy, w, h: f == "front" and yy == y and x in xs, "g")      # knee chevron
    # the cape gets the gold scroll of the card
    scroll = ["....g..g....", "...g.gg.g...", "....g..g....", ".g...gg...g.", ".gg..gg..gg.", "..gg....gg..", "g..gg..gg..g", "gg..gggg..gg"]
    repaint(a, B, 5, lambda f, x, y, w, h: f == "back" and 14 <= y < 22 and scroll[y - 14][x] == "g", "g")
    # his crown: same band, ruby and five prongs. The prongs now fan out and lean back like blades
    for i, r in zip(range(1, 6), (20, 10, 0, -10, -20)):
        c = a.cubes[H][i]; x = c["origin"][0] + .5; c["rotation"], c["pivot"] = [9, 0, -r], [x, 31.6, -4.2]
    def blades():                                               # the four thin blades of Blade Crown: two on each side, clear of the band
        for s in (-1, 1):
            for z, h, lean in ((-1.6, 5, 14), (2.0, 4, 24)): one(H, [6.1 * s - .5, 30.6, z - 1], [1, h, 2], sides(1, 2, lambda n, h=h: (["v"] if n == 1 else [".s"]) + ["v" if n == 1 else "vs"] * (h - 2) + ["g" * n]), .02, [8 if z < 0 else -10, 0, -lean * s], [6.1 * s, 30.6, z], seed=41)
    group(a, "crown_blades", H, blades)
    # the throne behind him: five swords hang point down, a gap of air to the cape. The middle one is highest
    def sword(x, top, lean, n):
        pv = [x, top - 7, 8.4]
        b = lambda w: ["g" * w] + [("sv" if w == 2 else "s")] * (n - 6) + [("ss" if w == 2 else "s")] * 3 + [("s." if w == 2 else "s")] * 2
        f = sides(2, 1, b); f["left"] = f["left"][:-2] + ["."] * 2; one(B, [x - 1, top - 6 - n, 7.9], [2, n, 1], f, 0, [0, 0, lean], pv, seed=51)
        one(B, [x - 2.5, top - 6, 7.4], [5, 1, 2], {**sides(5, 2, lambda w: ["ggrgg"] if w == 5 else ["gg"]), "top": ["ggggg"] * 2, "bottom": ["ggggg"] * 2}, 0, [0, 0, lean], pv, seed=52)
        one(B, [x - .5, top - 5, 7.9], [1, 5, 1], {**sides(1, 1, lambda w: ["g", "k", "c", "k", "k"]), "top": ["g"]}, .05, [0, 0, lean], pv, seed=53)
    for i, (x, t, l, n) in enumerate(((0, 42.5, 0, 17), (-6.6, 39.5, 7, 16), (6.6, 39.5, -7, 16), (-12.4, 35.0, 15, 14), (12.4, 35.0, -15, 14))): group(a, f"throne_sword_{i + 1}", B, lambda: sword(x, t, l, n))
    # the cape blows to his right: two long panels one behind the other, one short panel on the left
    def cloth(w, h, last, m="c"):
        R = [m * (w - 1) + m for _ in range(h)]
        if last: R[h - 4] = R[h - 4][:1] + "g" * (w - 2) + m; R[h - 3] = "g" + m * (w - 2) + "g"; R[h - 1] = "g" * w; R[h - 2] = m * w
        return {"back": R, "front": [r.replace("c", "d") for r in R], "left": ["g"] * h, "right": ["g"] * h, "bottom": ["g" * w]}
    for n, x, z, st in (("cape_right", -3.0, 4.3, ((8, 11, [10, 0, 11]), (9, 11, [22, 0, 25]))), ("cape_left", 3.8, 4.1, ((5, 10, [9, 0, -8]), (6, 9, [18, 0, -17])))): group(a, n, B, lambda: chain(a, B, (x, 22.8, z), [(w, h, 1, r, cloth(w, h, i, "d" if i and x > 0 else "c"), .03) for i, (w, h, r) in enumerate(st)], 61))
    # one-sided dress, as on the card: fur on the right shoulder, the gold star with its ruby and three thorns on the left
    fur = lambda w: [("wwwkwwwww" * 2)[i:i + w] if i < 2 else ("w.ww.www.w")[:w] for i in range(3)]
    f = {**sides(6, 7, fur), "top": ["wwwwww", "wwwwkw", "wwwwww", "wkwwww", "wwwwww", "wwwwkw", "wwwwww"]}; one(RA, [-10.0, 23.1, -3.7], [6, 3, 7], f, .15, [0, 0, 8], [-5, 24, 0], seed=71)
    one(LA, [4.7, 20.2, -4.6], [5, 5, 1], {k: ["..g..", ".ggg.", "ggrgg", ".ggg.", "..g.."] for k in ("front", "back")}, .12, [0, 0, 8], [7.2, 22.7, -4], seed=72)
    for x, h, r in ((6.2, 4, -10), (8.4, 5, -26), (10.0, 4, -46)): one(LA, [x - .5, 24.2, -1], [1, h, 2], sides(1, 2, lambda n, h=h: ([".g"] if n == 2 else ["g"]) + ["g" * n] * (h - 2) + ["k" * n]), 0, [0, 0, r], [x, 24.2, 0], seed=73)
    # two swags of gold chain, the red ribbon of the card, and the split coat
    one(B, [-4, 17.4, -3.75], [8, 5, 1], {"front": ["g......g", "gg....gg", ".g....g.", ".gg..gg.", "..gggg.."]}, .02, seed=81)
    group(a, "ribbon", B, lambda: one(B, [2.4, 7.6, -4.3], [2, 14, 1], {**sides(2, 1, lambda w: ["g" * w] + ["c" * w] * 8 + ["g" * w, "c" * w, "g" * w, "c" * w] + ["g" + "." * (w - 1)]), "bottom": ["gg"]}, 0, [-3, 0, -5], [3.4, 21.6, -3.8], seed=82))
    for s in (1, -1): group(a, "coat_" + ("left" if s > 0 else "right"), B, lambda: one(B, [4.5 * s - .5, 3.4, -2.4], [1, 11, 4], {("left" if s > 0 else "right"): ["gggg"] + [("gkkk" if s > 0 else "kkkg")] * 8 + [("ggkk" if s > 0 else "kkgg"), ".ggg" if s > 0 else "ggg."], ("right" if s > 0 else "left"): ["cccc"] * 11, "front": ["g"] * 11, "back": ["k"] * 11}, .02, [0, 0, 11 * s], [4.5 * s, 14.4, 0], seed=83))
    a.save(os.path.join(OUT, ID + "_armour")); [g.setdefault("file", ID + "_armour") for g in GROUPS.values()]; return a

def skin():
    """every shipped pixel stays, but: the three scar pixels painted over his left eye move to brow and cheek (the eye is whole again), and the overlay gets black gauntlet hands."""
    im = Image.open(os.path.join(OLD, "skin.png")).convert("RGBA"); P = lambda x, y, c: im.putpixel((8 + x, 8 + y), (*hexrgb(c), 255))
    P(6, 3, "#1a1018"); P(6, 4, "#b4b6c6"); P(5, 5, "#ff4a5a"); P(6, 5, "#ffffff"); P(5, 4, "#7a1020"); P(6, 2, "#a60b2f"); P(6, 6, "#a60b2f"); P(6, 7, "#87002a")
    for part in ("arm_r", "arm_l"):
        for f, (u, v, w, h) in face_rects(*OVER[part], SIZE[part]).items():
            for y in range(h):
                for x in range(w):
                    if f == "bottom" or (f != "top" and y >= 9): im.putpixel((u + x, v + y), (*hexrgb(G[2 - (x in (0, w - 1))] if y == 9 and f != "bottom" else K[2 + (x in (1, 2)) - (y == 11)]), 255))
    im.save(os.path.join(OUT, ID + ".png"))

def glow(a, name, hot):
    """light: the ruby, the crown blades, the crimson vein of the throne swords. Everything else stays lit by the world."""
    g = Image.new("RGBA", a.img.size); n = t = 0
    for y in range(a.img.height):
        for x in range(a.img.width):
            p = a.img.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = glow(q, ID + "_armour", {hexrgb(c) for c in MATS["r"][2:] + MATS["v"][2:]})
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 80, "SUR limit is 80 cubes"
    for name, a in (("parts", p), ("armour", q)):                 # every shipped cube is still there, same place and size
        for b in json.load(open(os.path.join(OLD, name + ".geo.json")))["minecraft:geometry"][0]["bones"]:
            for c in b.get("cubes", []): assert any(c["origin"] == d["origin"] and c["size"] == d["size"] and c["uv"] == d["uv"] for d in a.cubes[{"x_head": H, "x_body": B}.get(b["name"], b["name"])])
