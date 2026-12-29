"""Lucius Zogratis and Sinbad rebuilt to the quality of Miren (rule 25: npc_skin_guide, one pixel size, fixed heads, 3D hair and clothes).
PREVIEW ONLY until the owner says yes: nothing in the mod reads these files.
Run from the repo root:  python tools/npc_redo/make_lucius_sinbad.py   -> docs/owner/handoff/npc_redo/"""
import math, os, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
G = os.path.join(ROOT, "npc_skin_guide"); sys.path.insert(0, os.path.join(G, "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround
OUT = os.path.join(ROOT, "docs", "owner", "handoff", "npc_redo"); os.makedirs(OUT, exist_ok=True)
out = lambda n: os.path.join(OUT, n)

def spike(e, n, x, y, z, yaw, lean, ln, wd, segs, m="h", bone="armorHead"):
    """one lock: every piece narrower than the one before, all pieces turn on one pivot"""
    wts = [.8 ** k for k in range(segs)]; top = y - 1
    for k in range(segs):
        wide = max(1, round(wd * (1 - .72 * k / max(1, segs - 1)))); tall = max(1, round(ln * wts[k] / sum(wts)))
        e.box(bone, [x - wide / 2, top, z - wide / 2], [wide, tall, wide], m, 0, [lean, yaw, 0], [x, y, z], seed=n + k, mirror=False, lift=k - 1); top += tall - .25

def rows(w, h, m, hem=None, edge=None):
    """a cloth panel: material m, optional hem row(s) and edge columns"""
    r = [(edge + m * (w - 2) + edge) if edge and w > 2 else m * w for _ in range(h)]
    for i, q in enumerate(reversed(hem or "")): r[h - 1 - i] = q * w
    return r

def cloth(e, bone, o, s, m, hem="", edge=None, **k):
    w, h, d = s; e.box(bone, o, s, {"front": rows(w, h, m, hem, edge), "back": rows(w, h, m, hem, edge), "left": rows(d, h, m, hem), "right": rows(d, h, m, hem), "top": rows(w, d, m)}, **k)

def lucius():
    s = Skin({"s": ["#a88a86", "#cdb0a6", "#ead2c4", "#f6e6da", "#fff4ea"], "h": ramp("#3b3547", 1.35), "r": ramp("#7d3036", 1.15), "k": ramp("#2b262f", 1.2), "g": ramp("#d8aa3e", 1.1), "f": ramp("#d9d6de", .85), "b": ramp("#4a2a2c", 1.1)})
    paint_head(s, "folgen", "#8e1420", "#f0424a", "#1a1720", "#b8a9b4")
    s.strip("body", ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] * 8 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2 + ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] * 2, seed=3); s.cap("body", "top", ["rrrrrrrr"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    s.strip("body", ["....|b......b|....|........", "....|bb....bb|....|........", "....|.bb..bb.|....|........", "....|..bbbb..|....|........", "....|...bb...|....|........", "....|..bbbb..|....|........", "....|.bb..bb.|....|........"] + ["....|........|....|........"] * 5, over=True, seed=5)
    s.strip("arm_r", ["rrrr|rrrr|rrrr|rrrr"] * 6 + ["kkkk|kkkk|kkkk|kkkk"] * 6, seed=5); s.cap("arm_r", "top", ["rrrr"] * 4); s.cap("arm_r", "bottom", ["kkkk"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 5 + ["gggg|gggg|gggg|gggg", "kkkk|kkkk|kkkk|kkkk"] + ["....|....|....|...."] * 5, over=True, seed=7, lift=1)
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk"] * 12, seed=6); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 7 + ["gggg|gggg|gggg|gggg"] + ["....|....|....|...."] * 4, over=True, seed=2)
    for x in (3, 4): s.px("head", "front", x, 7, "#a8685f")
    s.save(out("lucius.png"))
    e = Armour({k: s.mats[k] for k in "hrkgfb"} | {"q": ramp("#a8957a", .8), "p": ramp("#ece3cc", .7), "w": ramp("#8a5a1c", 1.1)}, 256)
    # hair: swept up like a crown, a fringe of three locks in front
    e.box("armorHead", [-4, 31, -4], [8, 2, 8], "h", .35, seed=2)
    for i, (x, z, yaw, lean, ln, wd) in enumerate([(-3, -3, 28, 16, 8, 3), (-1, -3.2, 8, 12, 10, 3), (1.4, -3.2, -12, 14, 9, 3), (3.2, -2.6, -34, 20, 8, 3), (-3.4, .4, 82, 24, 9, 3), (3.4, .4, -82, 24, 9, 3),
                                                   (-2.6, 3, 150, 26, 9, 3), (0, 3.2, 180, 22, 11, 4), (2.6, 3, -150, 26, 9, 3), (0, 0, 180, 6, 11, 4)]): spike(e, i * 5, x, 32, z, yaw, lean, ln, wd, 4)
    for x, l, r in ((-3.4, 3, 12), (-1.2, 2, 6), (3, 3, -12)): e.box("armorHead", [x - 1, 31.4 - l, -5.1], [2, l, 1], "h", 0, [-6, 0, r], [x, 31.4, -4.6], seed=int(l + 20 + x), lift=2)
    for x in (-5, 4): e.box("armorHead", [x, 26, -3], [1, 5, 2], "h", 0, seed=9, lift=1); e.box("armorHead", [x, 27, 0], [1, 4, 3], "h", 0, seed=12)
    # fur collar: a ring of tufts, thicker at the back
    for i, a in enumerate(range(0, 360, 30)):
        t = math.radians(a); back = a in (150, 180, 210); x, z = math.sin(t) * 5, -math.cos(t) * 3.6
        e.box("armorBody", [x - 1.5, 20.6 + (i % 2) * .5, z - 1.5], [3, 5 if back else 3, 3], "f", 0, [0, -a, 0], [x, 21, z], seed=30 + i, lift=1)
    # chest: gold buckles on the crossed straps and the belt
    e.box("armorBody", [-1.5, 19, -3], [3, 3, 1], {"front": ["ggg", "g.g", "ggg"], "top": ["ggg"], "left": ["g"] * 3, "right": ["g"] * 3, "bottom": ["ggg"]}, 0, seed=4)
    e.box("armorBody", [-4, 14, -2], [8, 2, 4], "b", .5, seed=5); e.box("armorBody", [-1.5, 13.5, -3.2], [3, 3, 1], "g", 0, seed=6)
    # cloak: hung from the shoulders in five strips of different length, gold and red at the hem
    for i, (x, w, l, ry) in enumerate(((-8, 3, 19, 9), (-5, 4, 21, 4), (-1, 3, 20, 0), (2, 4, 22, -4), (6, 3, 18, -9))):
        cloth(e, "armorBody", [x, 23 - l, 3.2 + (i % 2) * .3], [w, l, 1], "k", "gr", seed=40 + i, rot=[6 + (i % 3), -ry, 0], pivot=[0, 23, 3])
    cloth(e, "armorRightArm", [-9, 17, -2.5], [5, 7, 5], "k", "g", inflate=.35, seed=44)            # the cloak over the shoulder
    # robe skirt: moves with the legs, open in the middle
    cloth(e, "armorRightLeg", [-4, 4, -2], [4, 9, 4], "r", "gr", inflate=.55, seed=46)
    cloth(e, "armorRightLeg", [-4.7, 5, -2.9], [3, 8, 1], "k", "g", inflate=0, rot=[-5, 0, 3], pivot=[-3, 13, -2.4], seed=48)
    # the grimoire: open, floating at the right hand
    piv = [-9, 19, -8]
    for sg, r in ((-1, 24), (1, -24)):
        x = -9 if sg > 0 else -14
        e.box("armorBody", [x, 15, -8], [5, 8, 1], "w", .15, [-14, r, 0], piv, seed=50); e.box("armorBody", [x, 15.5, -8.6], [5, 7, 1], {f: v for f, v in (("front", ["ppppp", "pqqqp", "ppppp", "pqqqp", "ppppp", "pqqpp", "ppppp"]), ("top", ["ppppp"]), ("bottom", ["ppppp"]), ("left", ["p"] * 7), ("right", ["p"] * 7))}, 0, [-14, r, 0], piv, seed=52, lift=1)
        for y in (14.6, 21.4): e.box("armorBody", [x + (3.4 if sg > 0 else -.4), y, -8.3], [2, 2, 2], "g", 0, [-14, r, 0], piv, seed=54)
    e.save(out("lucius_parts"), kit=True); return skin_quads(s.img) + geo_quads(out("lucius_parts.geo.json"), e.img), e

def sinbad():
    s = Skin({"s": ["#7d4b3a", "#a86c4f", "#c98f68", "#dfab82", "#f0c49c"], "h": ramp("#6b3f9c", 1.2), "p": ramp("#5a3a92", 1.15), "w": ramp("#e4e0ea", .75), "g": ramp("#e0ae3a", 1.1), "r": ramp("#b52f35", 1.15)})
    paint_head(s, "folgen", "#a8641a", "#f4c542", "#3a2358", "#cdb9a8")
    s.strip("body", ["wwww|wwssssww|wwww|wwwwwwww", "wwww|wwwssswww|wwww|wwwwwwww".replace("wwwssswww", "wwwsswww"), "wwww|wwwsswww|wwww|wwwwwwww"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 5 + ["gggg|gggggggg|gggg|gggggggg"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 3, seed=3)
    s.cap("body", "top", ["wwwwwwww"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    s.strip("body", ["pppp|ppg..gpp|pppp|pppppppp"] + ["pppp|ppg..gpp|pppp|pppppppp"] * 6 + ["....|........|....|........"] * 5, over=True, seed=5)
    s.strip("arm_r", ["pppp|pppp|pppp|pppp"] * 5 + ["wwww|wwww|wwww|wwww"] * 4 + ["ssss|ssss|ssss|ssss"] * 3, seed=5); s.cap("arm_r", "top", ["pppp"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("leg_r", ["wwww|wwww|wwww|wwww"] * 10 + ["rrrr|rrrr|rrrr|rrrr"] * 2, seed=6); s.cap("leg_r", "top", ["wwww"] * 4); s.cap("leg_r", "bottom", ["rrrr"] * 4)
    for x, y in ((3, 7), (4, 7), (5, 6)): s.px("head", "front", x, y, "#9a5a44")
    s.save(out("sinbad.png"))
    e = Armour({k: s.mats[k] for k in "hpwgr"} | {"b": ramp("#4a4a63", 1.2)}, 256)
    # turban: three wraps, each turned a little, a gold clasp with a red jewel and two feathers
    e.box("armorHead", [-4, 30, -4], [8, 2, 8], "w", .7, [0, 0, -4], [0, 31, 0], seed=2); e.box("armorHead", [-4, 31, -4], [8, 3, 8], "w", .9, [-6, 0, 5], [0, 32, 0], seed=5, lift=1); e.box("armorHead", [-3, 34, -3], [6, 2, 6], "w", .4, [-8, 12, 3], [0, 34, 0], seed=8)
    e.box("armorHead", [-1.5, 31, -5.9], [3, 3, 1], {"front": ["ggg", "grg", "ggg"], "top": ["ggg"], "bottom": ["ggg"], "left": ["g"] * 3, "right": ["g"] * 3}, .1, seed=9)
    for x, y, l, rz, m in ((.8, 33, 9, -24, "w"), (0, 33, 7, 12, "p")):
        e.box("armorHead", [x - 1, y, -5], [2, l, 1], m, 0, [14, 0, rz], [x, y, -4.6], seed=int(l), lift=1); e.box("armorHead", [x - .5, y + l - .2, -5], [1, 2, 1], m, 0, [14, 0, rz], [x, y, -4.6], seed=3, lift=-1)
    # hair: fringe, long locks in front, a tail to the knees with gold ties
    for x, l, r in ((-3.2, 2, 14), (3.2, 2, -14), (-.6, 1, 6)): e.box("armorHead", [x - 1, 30 - l, -5.2], [2, l, 1], "h", 0, [-5, 0, r], [x, 29.4, -4.8], seed=int(l + 20 + x), lift=1)
    for x, r in ((-5.6, 3), (3.6, -3)):
        e.box("armorHead", [x, 20, -4.6], [2, 10, 2], "h", 0, [0, 0, r], [x + 1, 30, -4], seed=14, lift=1); e.box("armorHead", [x, 19, -4.6], [2, 1, 2], "g", .2, [0, 0, r], [x + 1, 30, -4], seed=15); e.box("armorHead", [x + .5, 16, -4.1], [1, 3, 1], "h", .1, [0, 0, r], [x + 1, 30, -4], seed=16)
    tail = [(6, 7, 23, "h"), (6, 1, 22, "g"), (5, 7, 15, "h"), (5, 1, 14, "g"), (4, 6, 8, "h"), (2, 3, 5, "h")]
    e.box("armorHead", [-4, 23, 3.6], [8, 7, 2], "h", .1, seed=18)
    for i, (w, l, y, m) in enumerate(tail): e.box("armorBody", [-w / 2, y - 1, 4.4], [w, l, 2], m, .25 if m == "g" else 0, [9, 0, 0], [0, 24, 4], seed=60 + i, lift=1 if m == "h" else 0)
    for x in (-5.4, 4.4): e.box("armorHead", [x, 23.6, -1.5], [1, 3, 3], {f: ["ggg", "g.g", "ggg"] for f in ("left", "right")} | {"front": ["g"] * 3, "back": ["g"] * 3, "bottom": ["g"] * 3}, 0, seed=19)
    # gold: broad collar with a red jewel, a second chain, belt
    e.box("armorBody", [-4, 21, -2], [8, 2, 4], "g", .6, seed=21); e.box("armorBody", [-2, 19.6, -3], [4, 2, 1], {"front": ["gggg", ".gg."], "top": ["gggg"], "left": ["g", "."], "right": ["g", "."]}, 0, seed=22); e.box("armorBody", [-1, 18, -3.2], [2, 2, 1], "r", 0, seed=23, lift=1)
    e.box("armorBody", [-4, 14, -2], [8, 2, 4], "g", .55, seed=24); e.box("armorBody", [-1.5, 13.4, -3.2], [3, 3, 1], {"front": ["ggg", "grg", "ggg"], "top": ["ggg"], "left": ["g"] * 3, "right": ["g"] * 3, "bottom": ["ggg"]}, 0, seed=25)
    cloth(e, "armorBody", [-1.5, 4, -3.1], [3, 10, 1], "w", "gp", "g", seed=26, rot=[-3, 0, 0], pivot=[0, 14, -3])                     # the sash hanging in front
    # coat: shoulders, wide sleeves, long tails that move with the legs, a mantle on the back
    cloth(e, "armorRightArm", [-8, 20, -2], [4, 4, 4], "p", "g", inflate=.6, seed=27); cloth(e, "armorRightArm", [-8.5, 13, -2.5], [5, 6, 5], "p", "gw", inflate=.25, seed=28)
    e.box("armorRightArm", [-8, 11.5, -2], [4, 1, 4], "g", .3, seed=29)
    cloth(e, "armorRightLeg", [-4, 2, -2], [4, 11, 4], "w", "gw", inflate=.45, seed=31); cloth(e, "armorRightLeg", [-5.2, 2, -2.8], [3, 11, 5], "p", "gp", inflate=.2, seed=32)
    for i, (x, w, l, ry) in enumerate(((-7, 4, 20, 6), (-3, 6, 22, 0), (3, 4, 20, -6))): cloth(e, "armorBody", [x, 23 - l, 2.8 + (i % 2) * .3], [w, l, 1], "p", "gwg", seed=33 + i, rot=[5, -ry, 0], pivot=[0, 23, 2.8])
    e.box("armorRightLeg", [-3.5, 0, -4], [3, 1, 2], "r", .1, seed=36); e.box("armorRightLeg", [-2.5, 1, -4.6], [1, 1, 1], "g", 0, seed=37)
    # Baal's sword at the left hip
    r, pv = [52, 0, -8], [5.6, 12, -3]; e.box("armorBody", [5.4, 1, -4], [1, 11, 2], "b", .1, r, pv, seed=38); e.box("armorBody", [5.4, 1, -4], [1, 2, 2], "g", .25, r, pv, seed=39); e.box("armorBody", [5, 12, -5], [2, 1, 4], "g", 0, r, pv, seed=40); e.box("armorBody", [5.4, 13, -3.5], [1, 4, 1], "p", .1, r, pv, seed=41); e.box("armorBody", [5.4, 17, -3.5], [1, 1, 1], "r", .3, r, pv, seed=42)
    e.save(out("sinbad_parts"), kit=True); return skin_quads(s.img) + geo_quads(out("sinbad_parts.geo.json"), e.img), e

if __name__ == "__main__":
    for n, f in (("lucius", lucius), ("sinbad", sinbad)):
        q, e = f(); turnaround(q, scale=12, yaws=(0, 35, 90, 180, 215), size=(34, 48), center=(0, 20, 0)).save(out(n + "_new.png")); print(n, sum(len(c) for c in e.cubes.values()), "cubes")
