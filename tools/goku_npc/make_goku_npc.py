"""Goku (base form) as a player-shaped NPC skin, made with npc_skin_guide/tools/skin_kit.py (rule 25: one pixel size, material map + ramps, hat layer + 3D hair wedges).
The hair is the approved Saiyan 'base' cut of npc_skin_guide/saiyan_hair (SaiyanSpikes.BASE): big locks thrown out to both sides, a fringe in front.
Run from the repo root:  python tools/goku_npc/make_goku_npc.py   -> docs/owner/handoff/goku_npc/ (skin png, hair geo.json, turnaround preview)"""
import math, os, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
G = os.path.join(ROOT, "npc_skin_guide"); sys.path.insert(0, os.path.join(G, "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround
from PIL import Image
OUT = os.path.join(ROOT, "docs", "owner", "handoff", "goku_npc"); os.makedirs(OUT, exist_ok=True)
out = lambda n: os.path.join(OUT, n)
SKIN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]

# SaiyanSpikes.BASE: (yaw, lean, len, width, segs)
BASE = [(-66, 44, 13, 7, 5), (62, 34, 13.5, 7, 5), (96, 66, 13, 6.4, 5), (-100, 74, 12.5, 6.4, 5), (172, 26, 11.5, 7, 5), (138, 60, 11, 6.2, 5), (-140, 54, 11.5, 6.2, 5),
        (-18, 32, 9.5, 6.4, 5), (-82, 102, 8, 5, 4), (84, 98, 8, 5, 4), (176, 84, 8.5, 6.2, 4), (140, 104, 6.5, 4.8, 4), (-142, 106, 6.5, 4.8, 4), (36, 140, 4.6, 3.2, 3), (5, 144, 3.6, 3.2, 3), (-28, 138, 4.6, 3.2, 3)]

def goku():
    s = Skin({"s": SKIN, "h": ramp("#1c1b22", 1.25), "k": ramp("#1c1b22", 1.25), "o": ramp("#e9741b", 1.05), "b": ramp("#2a4fa6", 1.1), "y": ramp("#f0c53a"), "u": ramp("#2a3f86", 1.1), "w": ramp("#eeeef4", .8)})
    paint_head(s, "asta", "#15151b", "#4b4b5c", "#101016", "#a9a6bd")            # the asta head template; the headband row takes the hair colour
    # body: right 4 | front 8 | left 4 | back 8.  Orange gi, blue undershirt in the open V, blue sash
    s.strip("body", ["oooo|oobbbboo|oooo|oooooooo", "oooo|ooobbooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo",
                     "oooo|oooooooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "oooo|oooooooo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo"], seed=3)
    s.cap("body", "top", ["oooooooo"] * 4); s.cap("body", "bottom", ["oooooooo"] * 4)
    # overlay: the gi lapels cross over the chest (open V), the sash knot hangs on ONE side (asymmetry), a lighter hem
    s.strip("body", ["oooo|ooo..ooo|oooo|oooooooo", "oooo|oo....oo|oooo|oooooooo", "oooo|ooo..ooo|oooo|oooooooo"] + ["....|........|....|........"] * 5 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "....|......bb|....|........", "....|......bb|....|........"], over=True, seed=8)
    s.cap("body", "top", ["oooooooo", "oooooooo", "oooooooo", "ooo..ooo"], over=True)
    # arms (4 wide, mirrored): blue undershirt shoulder, bare skin, blue wristband, hand
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] * 3 + ["ssss|ssss|ssss|ssss"] * 6 + ["bbbb|bbbb|bbbb|bbbb"] * 2 + ["ssss|ssss|ssss|ssss"], seed=5, folds=.12)
    s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["bbbb|bbbb|bbbb|bbbb"] + ["....|....|....|...."] * 8 + ["bbbb|bbbb|bbbb|bbbb"] + ["....|....|....|...."] * 2, over=True, seed=7, lift=1)
    # legs: orange gi trousers, blue boots with a yellow band (the same on both legs)
    s.strip("leg_r", ["oooo|oooo|oooo|oooo"] * 8 + ["yyyy|yyyy|yyyy|yyyy"] + ["uuuu|uuuu|uuuu|uuuu"] * 3, seed=6)
    s.cap("leg_r", "top", ["oooo"] * 4); s.cap("leg_r", "bottom", ["uuuu"] * 4)
    s.strip("leg_r", ["oooo|oooo|oooo|oooo"] * 3 + ["....|....|....|...."] * 5 + ["yyyy|yyyy|yyyy|yyyy", "....|....|....|....", "....|....|....|....", "....|....|....|...."], over=True, seed=2, lift=1)
    s.save(out("goku_npc.png"))
    # hair: wedges, every piece narrower than the one before, all pieces of a spike turn on one pivot (SaiyanSpikes.BASE cut, scaled to skin pixels)
    e = Armour({"h": s.mats["h"]}, 128)
    def spike(n, yaw, lean, ln, wd, segs):
        a = math.radians(yaw); r = min(2.4 / max(abs(math.sin(a)), abs(math.cos(a)), .01), 2.9) * min(1, lean / 45)
        x, y, z = round(-math.sin(a) * r, 2), round(30.9 - max(0, lean - 30) * .035, 2), round(-math.cos(a) * r, 2); top = y - 1
        hang = lean > 100; tot = ln * .85
        wts = [.78 ** k for k in range(segs)]; sw = sum(wts)
        for k in range(segs):
            wide = max(1, round(wd * .58 * (1 - .78 * k / max(1, segs - 1)))); tall = max(1, round(tot * wts[k] / sw))
            e.box("armorHead", [x - wide / 2, top, z - wide / 2], [wide, tall, wide], "h", 0, [lean, yaw, 0], [x, y, z], seed=n + k, mirror=False, lift=k - 1); top += tall - .25
    for n, sp in enumerate(BASE): spike(n * 5, *sp)
    e.save(out("goku_npc_hair"), kit=True)
    return skin_quads(s.img, False) + geo_quads(out("goku_npc_hair.geo.json"), e.img), s

if __name__ == "__main__":
    q, s = goku()
    turnaround(q, scale=9, size=(30, 46), center=(0, 19, 0)).save(out("goku_npc_preview.png"))
    print(out("goku_npc_preview.png"))
