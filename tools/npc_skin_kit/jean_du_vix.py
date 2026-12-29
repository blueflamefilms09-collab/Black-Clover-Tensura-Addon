"""Jean du Vix, quest NPC of the Nameless island, v3 in the OWNER'S NPC STANDARD (npc_skin_guide): a 64x64 player-model skin (few colours, hat layer used for hair, tiny face)
plus 3D "extras" (hood, skull pauldrons, robe skirt, hair tufts, pendant) that share the skin's pixel size. Preview only, not wired into the game (rule 18).
Run from tools/npc_skin_kit:  python3 jean_du_vix.py OUTDIR     (writes jean_du_vix.png, pmx_jean_du_vix.geo.json/.png, preview_jean.png)
Needs: pip install pillow numpy.  The two earlier cube-built versions (tools/blockbench/nameless/) stay."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround

SKIN = ramp("#d3cde0", .8)

def rows(f, side="r", back="r", n=12):
    """one list of body rows: f = list of 12 front strings (8 wide)."""
    return [f"{side * 4}|{f[y]}|{side * 4}|{back * 8}" for y in range(n)]

def jean(out):
    s = Skin({"s": SKIN, "h": ramp("#9fb4dc", .95), "r": ramp("#2b3262", 1.15), "t": ramp("#454f8c", 1.05), "g": ramp("#e0b04a", 1.0), "k": ramp("#181a30", 1.2), "b": ramp("#e8e2cc", .9)})
    paint_head(s, "hinata", "#b4540c", "#ffb030", "#232a48")                       # messy bangs over glowing orange eyes
    s.px("head", "front", 3, 6, "#2a1c2e"); s.px("head", "front", 4, 6, "#2a1c2e"); s.px("head", "front", 2, 6, "#ffffff"); s.px("head", "front", 5, 6, "#ffffff")   # the grin and two fangs
    front = ["rrttttrr", "rgtbbtgr", "rgttttgr", "rgttttgr", "rgtkktgr", "rgttttgr", "rgttttgr", "rgtkktgr", "rgttttgr", "rgttttgr", "rgtkktgr", "rgggggrr"]
    s.strip("body", rows(front), seed=3); s.cap("body", "top", ["rrrrrrrr"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    over = ["tttt|tttttttt|tttt|tttttttt", "tttt|tt....tt|tttt|rrrrrrrr"] + ["....|........|....|........"] * 9 + ["gggg|........|gggg|gggggggg"]
    s.strip("body", over, over=True, seed=8); s.cap("body", "top", ["tttttttt"] * 4, over=True)
    arm = ["rrrr|rrrr|rrrr|rrrr"] * 8 + ["gggg|gggg|gggg|gggg"] + ["ssss|ssss|ssss|ssss"] * 3
    s.strip("arm_r", arm, seed=5, folds=.15); s.cap("arm_r", "top", ["rrrr"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["tttt|tttt|tttt|tttt", "tttt|tttt|tttt|tttt"] + ["....|....|....|...."] * 10, over=True, seed=7); s.cap("arm_r", "top", ["tttt"] * 4, over=True)
    s.strip("leg_r", ["rrrr|rrrr|rrrr|rrrr"] * 9 + ["kkkk|kkkk|kkkk|kkkk"] * 3, seed=6); s.cap("leg_r", "top", ["rrrr"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.save(os.path.join(out, "jean_du_vix.png"))
    # --- extras: the same pixel size as the skin. hood, skull pauldrons, flowing robe, hair tufts, ears, pendant skull; the staff only stands here for the preview (in the game it is a held weapon)
    e = Armour({"r": s.mats["r"], "t": s.mats["t"], "g": s.mats["g"], "k": s.mats["k"], "b": s.mats["b"], "h": s.mats["h"], "s": s.mats["s"], "v": ramp("#b060ff", 1.1), "w": ramp("#5a4a70", 1.1)}, 128)
    _box = e.box; e.box = lambda b, o, sz, *a, **k: _box(b, o, [max(1, round(x)) for x in sz], *a, **k)   # box sizes are whole texels
    H, B = "armorHead", "armorBody"
    e.box(H, [-5, 32, -5], [10, 2, 10], "t", .1, seed=1, mirror=False, lift=1)                      # hood: crown
    e.box(H, [-5, 23, 4], [10, 9, 2], "r", .1, seed=2, mirror=False)                                # back
    e.box(H, [4.2, 24, -4.6], [1.4, 8, 9.4], "r", .1, seed=3, mirror=False); e.box(H, [-5.6, 24, -4.6], [1.4, 8, 9.4], "r", .1, seed=4, mirror=False)   # sides
    e.box(H, [-4.8, 31, -5.4], [9.6, 1, 1], "g", 0, seed=5, mirror=False); e.box(H, [4.2, 24.5, -5.4], [1, 7, 1], "g", 0, seed=6, mirror=False); e.box(H, [-5.2, 24.5, -5.4], [1, 7, 1], "g", 0, seed=7, mirror=False)   # gold rim
    e.box(H, [-2, 34, -2], [4, 3, 6], "t", 0, [-22, 0, 0], [0, 34, 2], seed=8, mirror=False)        # the peak
    for sx in (1, -1):                                                                              # the gold crescents on the hood sides
        x = 5.6 if sx > 0 else -6.4; e.box(H, [x, 27.5, -1.5], [.8, 4, 1], "g", 0, seed=9, mirror=False); e.box(H, [x, 30.5, -0.5], [.8, 1, 3], "g", 0, seed=10, mirror=False)
        e.box(H, [4.4 if sx > 0 else -6.4, 27, -.8], [2, 1.6, 1.6], "s", 0, [0, 0, 14 * sx], [4.4 * sx, 27.8, 0], seed=11, mirror=False)   # pointed ears
    for i, x in enumerate((-3.4, -1.6, 0.2, 2.0)): e.box(H, [x, 29.4, -4.8], [1.6, 2.2 + (i % 2) * .8, 1], "h", 0, [0, 0, (i - 1.5) * 6], [x + .8, 31.6, -4.3], seed=12 + i, mirror=False)   # hair tufts over the brow
    skull = lambda w: {"front": ["b" * w, "k" + "b" * (w - 2) + "k" if w > 2 else "bb", "kb" * (w // 2) + "k" * (w % 2), "b" * w, "bkb" if w == 3 else "b" + "k" * (w - 2) + "b"][:4] + ["b" * w] * (w - 4), "top": ["b" * w] * w}
    big = {"front": ["bbbbb", "kkbkk", "kkbkk", "bbbbb", "bkbkb"], "right": ["bbbbb"] * 5, "left": ["bbbbb"] * 5, "back": ["bbbbb"] * 5, "top": ["bbbbb"] * 5, "bottom": ["bbbbb"] * 5}
    sml = {"front": ["bbbb", "kbbk", "kbbk", "bkkb"], "right": ["bbbb"] * 4, "left": ["bbbb"] * 4, "back": ["bbbb"] * 4, "top": ["bbbb"] * 4, "bottom": ["bbbb"] * 4}
    e.box("armorLeftArm", [4.6, 23.4, -2.5], [5, 5, 5], big, .1, [0, 0, -8], [5, 24, 0], seed=20, mirror=False)    # his left: the big skull
    e.box("armorRightArm", [-9.4, 23.4, -2], [4, 4, 4], sml, .1, [0, 0, 8], [-5, 24, 0], seed=21, mirror=False)    # his right: the smaller one
    e.box("armorLeftArm", [4.4, 22.6, -3], [5.4, 1.2, 6], "g", .05, seed=22, mirror=False); e.box("armorRightArm", [-9.6, 22.6, -3], [5.2, 1.2, 6], "g", .05, seed=23, mirror=False)   # gold pauldron edges
    e.box("armorLeftArm", [4.2, 8.4, -3.4], [4.6, 3.6, 6.8], "t", .2, [0, 0, -10], [5, 12, 0], seed=24, mirror=False); e.box("armorRightArm", [-8.8, 8.4, -3.4], [4.6, 3.6, 6.8], "t", .2, [0, 0, 10], [-5, 12, 0], seed=25, mirror=False)   # wide cuffs
    e.box(B, [-1, 19, -2.9], [2, 2, 1], {"front": ["bb", "kk"], "right": ["b", "b"], "left": ["b", "b"], "top": ["bb"], "bottom": ["bb"], "back": ["bb", "kk"]}, .05, seed=26, mirror=False)   # skull pendant
    e.box(B, [-6, 0.5, -3.6], [12, 11, 7.2], "r", .1, seed=27, mirror=False); e.box(B, [-6.3, 0, -3.9], [12.6, 1.4, 7.8], "g", 0, seed=28, mirror=False)      # flowing robe skirt with a gold hem
    e.box(B, [-5.6, 6, 2.6], [11.2, 17, 1.2], "k", .05, seed=29, mirror=False)                                                                            # back cape
    e.box(B, [-11.8, 0, -6.2], [1.6, 36, 1.6], "w", 0, seed=30, mirror=False); e.box(B, [-12.4, 12, -6.8], [2.8, 6, 2.8], "k", 0, seed=31, mirror=False)    # staff (preview only)
    e.box(B, [-12.6, 36, -6.8], [3, 4, 3], "v", 0, seed=32, mirror=False, lift=2)                                                                          # the glowing purple crystal
    for i, (px, pz) in enumerate(((-13.6, -7.8), (-10.6, -7.8), (-13.6, -4.8), (-10.6, -4.8))): e.box(B, [px, 35.4, pz], [1, 5, 1], "k", 0, seed=34 + i, mirror=False)   # four claw posts
    e.box(B, [-13.4, 40.4, -7.6], [5, 1, 5], "k", 0, seed=40, mirror=False); e.box(B, [-12, 41.4, -6.2], [2, 3, 2], "k", 0, [0, 0, 12], [-11, 41.4, -5.2], seed=41, mirror=False)
    e.save(os.path.join(out, "pmx_jean_du_vix"), kit=True)
    q = skin_quads(s.img, False) + geo_quads(os.path.join(out, "pmx_jean_du_vix.geo.json"), e.img)
    turnaround(q, 12, size=(36, 52), center=(-2, 20, 0)).save(os.path.join(out, "preview_jean.png"))
    return s

def jean_base(out):
    """The BASE NPC only (owner, after the armoured preview): face, hair and a plain dark undershirt, trousers and boots. No hood, pauldrons, robe, cape, pendant or staff: the armour and weapon
    are made later with the owner's armour guide and sit on top of this body. One skin, no extras."""
    s = Skin({"s": SKIN, "h": ramp("#9fb4dc", .95), "r": ramp("#2b3262", 1.15), "t": ramp("#454f8c", 1.05), "k": ramp("#181a30", 1.2), "l": ramp("#6a4a3a", 1.1)})
    paint_head(s, "hinata", "#b4540c", "#ffb030", "#232a48")
    s.px("head", "front", 3, 6, "#2a1c2e"); s.px("head", "front", 4, 6, "#2a1c2e"); s.px("head", "front", 2, 6, "#ffffff"); s.px("head", "front", 5, 6, "#ffffff")
    front = ["rrttttrr"] + ["rrrrrrrr"] * 8 + ["llllllll", "rrrrrrrr", "rrrrrrrr"]
    s.strip("body", rows(front), seed=3); s.cap("body", "top", ["rrrrrrrr"] * 4); s.cap("body", "bottom", ["rrrrrrrr"] * 4)
    s.strip("body", ["tttt|tttttttt|tttt|tttttttt", "tttt|tt....tt|tttt|tttttttt"] + ["....|........|....|........"] * 10, over=True, seed=8); s.cap("body", "top", ["tttttttt"] * 4, over=True)
    s.strip("arm_r", ["rrrr|rrrr|rrrr|rrrr"] * 9 + ["ssss|ssss|ssss|ssss"] * 3, seed=5, folds=.15); s.cap("arm_r", "top", ["rrrr"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("leg_r", ["rrrr|rrrr|rrrr|rrrr"] * 8 + ["kkkk|kkkk|kkkk|kkkk"] * 4, seed=6); s.cap("leg_r", "top", ["rrrr"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.save(os.path.join(out, "jean_du_vix_base.png"))
    turnaround(skin_quads(s.img, False), 12, size=(28, 44), center=(0, 20, 0)).save(os.path.join(out, "preview_jean_base.png"))
    return s

if __name__ == "__main__" and "--base" in sys.argv:
    out = [a for a in sys.argv[1:] if a != "--base"][0] if len(sys.argv) > 2 else "."; os.makedirs(out, exist_ok=True); jean_base(out); print("ok base", out); sys.exit(0)

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "."; os.makedirs(out, exist_ok=True); jean(out); print("ok", out)
