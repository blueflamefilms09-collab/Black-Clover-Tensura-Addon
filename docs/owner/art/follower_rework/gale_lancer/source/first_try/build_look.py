"""Gale Lancer, new look (PREVIEW, not in the mod). Script-made with npc_skin_guide/tools/skin_kit.py: not Blender, not Blockbench.
Run: python3 -B source/build_look.py  -> model/gale_lancer.png, gale_lancer_parts.*, gale_lancer_armour.*, gale_lancer_parts_glow.png
Space: x- = his right, y up, z- = front, 1 unit = 1 skin pixel. Only bones the mod's GachaBodyParts loader reads are used."""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(D, "..", "model")
sys.path.insert(0, os.path.abspath(os.path.join(D, *[".."] * 6, "npc_skin_guide", "tools")))
from skin_kit import *; from heads import paint_head

M = {"s": ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], "h": ramp("#a9c4a4", 1.05), "w": ramp("#e3e8e0", .85), "n": ramp("#6fa85f", 1.05), "g": ["#96702f", "#bd903c", "#dcb150", "#f0cd72", "#fbe8a6"],
     "k": ramp("#2b3336", 1.15), "G": ramp("#35d489", 1.0), "q": ramp("#bcd9b6", .9)}

def skin():
    s = Skin(M, slim=True); paint_head(s, "folgen", "#1f7a48", "#6fdc8c", "#3c5442", "#b4beb4")
    # body: right 4 | front 8 | left 4 | back 8. White shirt, black corset belt with a gold buckle, dark breeches
    s.strip("body", ["wwww|wwnnnnww|wwww|wwwwwwww"] + ["wwww|wwwggwww|wwww|wwwwwwww"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 5 + ["kkkk|kkkggkkk|kkkk|kkkkkkkk"] * 2 + ["gggg|gggggggg|gggg|gggggggg"] + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2, seed=3, folds=.12)
    s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    # overlay: the short cavalry coat, open in front: green lapels, gold edge, a gold wing on the back
    s.strip("body", ["wwww|wn....nw|wwww|wwwwwwww", "wwww|wng..gnw|wwww|wgwwwwgw", "wwww|wng..gnw|wwww|wggwwggw", "wwww|wnng.gnw|wwww|wwggggww", "wwww|wwng.gww|wwww|wwwggwww", "wwww|wwg...gw|wwww|wwwggwww", "gggg|gg....gg|gggg|gggggggg"] + ["....|........|....|........"] * 5, over=True, seed=8, folds=.12)
    s.px("body", "front", 4, 1, ("G", 3))
    s.strip("arm_r", ["wwww|www|wwww|www"] * 7 + ["gggg|ggg|gggg|ggg", "kkkk|kkk|kkkk|kkk", "kkkk|kkk|kkkk|kkk", "kkkk|kkk|kkkk|kkk", "ssss|sss|ssss|sss"], seed=5, folds=.16)
    s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 3 + ["n..n|nnn|....|nnn"] + ["....|...|....|..."] * 8, over=True, seed=7)
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk"] * 5 + ["wwww|wwww|wwww|wwww"] * 6 + ["kkkk|kkkk|kkkk|kkkk"], seed=6, folds=.1); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    # gold vines on the boots; ONE thigh strap, right leg only
    s.strip("leg_r", ["....|....|....|...."] * 5 + ["gggg|gggg|gggg|gggg", "....|.gg.|....|....", "....|..g.|....|....", "....|.g..|....|....", "....|....|....|....", "gggg|gggg|gggg|gggg", "....|....|....|...."], over=True, seed=2)
    s.strip("leg_r", ["....|....|....|...."] * 2 + ["wwww|wggw|wwww|wwww"] + ["....|....|....|...."] * 9, over=True, seed=4, mirror=False)
    s.save(os.path.join(OUT, "gale_lancer.png"))

def limits(d):          # [a, 0, c] that turns the box's +y onto direction d
    x, y, z = [v / math.sqrt(sum(q * q for q in d)) for v in d]; return [round(-math.degrees(math.asin(z)), 1), 0, round(math.degrees(math.atan2(x, y)), 1)]
def chain(a, bone, pts, widths, mat, thick=None, seed=1, tip=None, lift=0, quill=None):
    """a strand of cubes along pts; every cube reaches 0.6 into the next, so no gap opens at a bend"""
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        d = [q[k] - p[k] for k in range(3)]; w = widths[i]; t = thick[i] if thick else w; L = max(1, round(math.dist(p, q) + .6))
        art = {f: [mat * n] * L for f, n in (("front", w), ("back", w), ("left", t), ("right", t))} | {"top": [mat * w] * t, "bottom": [mat * w] * t}
        if tip and i == len(pts) - 2:
            for f in ("front", "back", "left", "right"): art[f] = [tip * len(art[f][0])] + ([tip * len(art[f][0])] if L > 4 else []) + art[f][2 if L > 4 else 1:]
            art["top"] = [tip * w] * t
        if quill and L > 3:                                  # a feather: a cut point, a darker quill, a green dip at the end
            row = lambda k: ("." * ((w - 1) // 2) + quill + "." * (w - 1 - (w - 1) // 2)) if k == 0 else quill * w if k == 1 else mat * w
            art["front"] = art["back"] = [row(k) for k in range(L)]; art["left"] = art["right"] = ["."] + [quill] + [mat] * (L - 2); art["top"] = ["." * w]
        a.box(bone, [p[0] - w / 2, p[1], p[2] - t / 2], [w, L, t], art, 0, limits(d), list(p), seed=seed + i, mirror=False, lift=lift)

def parts():
    a = Armour(M); H, B = "armorHead", "armorBody"
    # --- hair: fringe wedges blown to his right, side locks, a high tail in two strands
    chain(a, H, [(1.4, 30.6, -4.7), (-2.6, 28.9, -5.1)], [2], "h", [1], seed=1, lift=1)
    chain(a, H, [(1.5, 30.7, -4.6), (4.7, 28.0, -5.0)], [2], "h", [1], seed=2, lift=1)
    chain(a, H, [(-2.2, 30.4, -4.6), (-5.2, 26.6, -4.7)], [2], "h", [1], seed=3)
    chain(a, H, [(-4.5, 30.0, -2.6), (-5.3, 22.6, -3.4)], [1], "h", [2], seed=4, lift=1); chain(a, H, [(4.5, 30.0, -2.6), (5.2, 24.4, -3.6)], [1], "h", [2], seed=5)
    a.box(H, [-2, 31.4, 1.4], [4, 2, 4], "g", 0, [-28, 0, 0], [0, 31.5, 3], seed=6)                                                         # gold hair ring
    chain(a, H, [(0, 32.8, 3.6), (-1.4, 36.6, 6.0), (-5.0, 38.4, 8.4), (-9.2, 36.8, 10.4), (-12.2, 32.6, 11.2), (-13.6, 27.6, 10.6), (-13.0, 23.4, 9.6)], [4, 4, 4, 3, 2, 1], "h", seed=10, lift=1)
    chain(a, H, [(.4, 32.6, 4.2), (1.0, 33.0, 8.0), (-1.2, 28.6, 11.0), (-4.6, 23.6, 12.0), (-8.0, 20.4, 11.4)], [3, 3, 2, 1], "h", seed=20)
    a.box(H, [-4, 30.4, -4], [8, 1, 8], {f: ["gggggggg"] for f in ("front", "left", "right", "back")}, .72, seed=7)                            # circlet
    a.box(H, [-1, 30.1, -5.6], [2, 2, 1], "G", 0, [0, 0, 45], [0, 31.1, -5], seed=8, lift=1)                                                # its gem
    for i, (tipx, tipy, tipz) in enumerate(((-9.6, 36.2, -.4), (-10.4, 33.0, 1.2), (-9.2, 30.2, 2.6))): chain(a, H, [(-4.6, 30.4, -1.2 + i * .9), (tipx, tipy, tipz)], [2 if i < 2 else 1], "w", [1], seed=30 + i, lift=1, quill="q")
    # --- scarf: a thick wrap and two tails on the wind, to his left
    a.box(B, [-4.5, 21.7, -3], [9, 2, 6], "n", .15, seed=9, lift=1)
    chain(a, B, [(2.6, 23.0, 3.4), (6.2, 25.0, 6.6), (10.6, 24.8, 9.0), (14.4, 21.8, 10.2), (16.8, 17.2, 9.8)], [4, 4, 4, 3], "n", [1] * 4, seed=40, tip="g", lift=1)
    chain(a, B, [(1.4, 22.2, 3.6), (4.0, 19.0, 7.4), (7.6, 15.2, 9.8), (10.0, 10.4, 10.2)], [3, 3, 3], "n", [1] * 3, seed=50, tip="g")
    # --- coat tails: two long swallow tails, white with a gold hem
    for sx in (-1, 1): chain(a, B, [(2.3 * sx, 15.0, 2.8), (3.2 * sx, 11.0, 6.4), (4.6 * sx, 6.4, 10.6)], [4, 4], "w", [1, 1], seed=60 + sx, tip="g")
    a.save(os.path.join(OUT, "gale_lancer_parts"))
    glow = Image.new("RGBA", a.img.size); keep = {tuple(c) for c in a.mats["G"]}
    for y in range(a.img.height):
        for x in range(a.img.width):
            p = a.img.getpixel((x, y))
            if p[3] and p[:3] in keep: glow.putpixel((x, y), (*M_BRIGHT, 255))
    glow.save(os.path.join(OUT, "gale_lancer_parts_glow.png")); return sum(map(len, a.cubes.values()))
M_BRIGHT = (150, 255, 196)

def armour():
    a = Armour(M); R, L = "armorRightArm", "armorLeftArm"
    a.box(R, [-8.4, 20.9, -2.5], [5, 3, 5], {f: ["ggggg", "wwwww", "ggggg"] for f in ("front", "back", "right")} | {"top": ["ggggg", "gwwwg", "gwGwg", "gwwwg", "ggggg"]}, .2, [0, 0, 8], [-5, 24, 0], seed=2, mirror=False)
    # a fan of five big wind feathers over the right shoulder: outwards, longest in the middle
    for i, (z0, tip, w) in enumerate(((-2.6, (-9.6, 17.0, -4.6), 2), (-1.4, (-12.4, 18.6, -2.8), 3), (.2, (-13.8, 20.4, .4), 3), (1.6, (-12.6, 21.2, 3.6), 3), (2.6, (-9.8, 20.0, 5.6), 2))):
        chain(a, R, [(-6.4, 23.6 - .15 * abs(i - 2), z0), tip], [w], "w", [1], seed=11 + i, lift=1 - (i & 1), quill="q")
    a.box(L, [3.7, 21.4, -2.5], [4, 3, 5], {q: ["ggggg"[:n], "nnnnn"[:n], "ggggg"[:n]] for q, n in (("front", 4), ("back", 4), ("left", 5))} | {"top": ["gggg", "gnng", "gnng", "gnng", "gggg"]}, .1, [0, 0, -8], [5, 24, 0], seed=3, mirror=False)
    cuff = {q: ["ggggg"[:n], "wwwww"[:n], "wwwww"[:n], "ggggg"[:n]] for q, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))}
    a.box(L, [3.6, 14.4, -2.5], [4, 4, 5], cuff, 0, seed=4, mirror=False)                                                                    # one tall bracer, left arm only
    hip = {"right": ["gggggg"] + ["wwwwww"] * 4 + ["gwwwwg", ".gggg."], "left": ["nnnnnn"] * 6 + [".nnnn."], "front": ["g"] * 7, "back": ["g"] * 7, "top": ["g"] * 6}
    a.box("armorRightLeg", [-5.1, 5.6, -3], [1, 7, 6], hip, .05, [0, 0, 20], [-4.2, 12.6, 0], seed=5)                                          # hip plates of the coat, both sides
    top = {q: ["ggggg", "wwwww" if q != "front" else "wwGww", ".www."] for q in ("front", "back", "left", "right")}
    a.box("armorRightBoot", [-4.5, 5.2, -2.5], [5, 3, 5], top, .1, seed=6)                                                                    # flared boot tops
    a.save(os.path.join(OUT, "gale_lancer_armour")); return sum(map(len, a.cubes.values()))

os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); print("cubes: parts", p, "armour", q, "total", p + q); assert p + q <= 45, "SSR budget (STANDARD.md, 6)"
