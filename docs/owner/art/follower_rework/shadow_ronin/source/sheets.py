"""All pictures (offline renders):  python3 -B sheets.py [look|details|weapon ...] [--out folder]   -> look_before_after.png, look_details.png, weapon.png"""
import os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
a = sys.argv[1:]; OUT = a[a.index("--out") + 1] if "--out" in a else os.path.join(HERE, ".."); V = P.V
NOTE = "Katana made by script in the Blender Python module; skin, hair, mask, armour and cloth script-made."
def tile(f, w, h, yaw, pitch, across, c, pose=None, steel=True):
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts
    if not steel: f.parts = keep[:-f.weapon_quads]
    f.draw(v, pose); f.parts = keep; return v.image()
def look():
    now, new = (P.Follower(os.path.join(HERE, n + ".json")) for n in ("before", "after")); C = (-.34, 1.3, 0); rows = []
    for f, foot in ((now, "No cubes and no weapon of their own. Same camera and scale below."), (new, f"{new.cubes} cubes on top of the skin (75 allowed), katana {new.weapon_quads} quads (limit 1500).  " + NOTE)):
        rows.append(P.sheet([(l, tile(f, 520, 600, y, p, 3.1, C)) for l, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))], 4, f.name, foot))
    o = Image.new("RGB", (rows[0].width, sum(r.height for r in rows))); o.paste(rows[0], (0, 0)); o.paste(rows[1], (0, rows[0].height)); o.save(os.path.join(OUT, "look_before_after.png"))
def details():
    f = P.Follower(os.path.join(HERE, "after.json")); S = lambda *b, **k: tile(f, 520, 520, *b, **k); W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}
    T = [("face", S(0, 3, 1.15, (0, 1.76, 0), steel=False)), ("mask, from their left", S(-52, 10, 1.3, (0, 1.78, 0), steel=False)), ("topknot and tassel, from their right", S(75, 10, 1.6, (-.1, 1.9, -.15), steel=False)),
         ("chest, cord knot and the red moon at the sash", S(0, 3, 1.0, (0, 1.05, .1), steel=False)), ("shoulder guard, sheath, hand on the sheath", S(-62, 8, 1.7, (.3, 1.05, 0), steel=False)), ("back", S(180, 8, 2.5, (-.1, 1.2, 0))),
         ("fist on the grip, front", S(8, 6, 1.05, (-.55, .88, .35))), ("fist on the grip, their right", S(88, 4, 1.05, (-.55, .88, .35))), ("fist on the grip, from above", S(40, 55, 1.05, (-.55, .88, .35))),
         ("arms and legs at 45 degrees", S(-40, 8, 2.9, (0, 1.2, 0), W)), ("45 degrees, other way", S(40, 8, 2.9, (0, 1.2, 0), X)), ("from their left, back", S(-135, 14, 2.75, (0, 1.2, 0)))]
    P.sheet(T, 3, "Shadow Ronin (proposal): close views", f"{f.cubes} cubes, katana {f.weapon_quads} quads.").save(os.path.join(OUT, "look_details.png"))
def weapon():
    B = os.path.join(HERE, "..", "weapon", "moonset"); rows = [l.split() for l in open(B + ".txt")]; Q = [(int(v[1]), V([float(x) for x in v[2:34]]).reshape(4, 8)) for v in rows if v and v[0] == "qn"]
    ys = np.concatenate([q[:, 1] for l, q in Q if l == 0]); k = 1.95 / (ys.max() - ys.min()); tex, glow = (np.asarray(Image.open(B + e + ".png").convert("RGBA"), float) for e in ("", "_glow"))
    def bare(w, h, M, across, c, yaw=0, pitch=0):
        v = P.View(w, h, yaw, pitch, across, c)
        for l, q in sorted(Q, key=lambda q: q[0]):
            p = (q[:, :3] * k) @ V(M).T; n = q[:, 5:].mean(0) @ V(M).T; im = glow if l == 2 else tex; uv = q[:, 3:5] * im.shape[1] / 128
            if l == 0: v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
            elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, uv, im, 1., "add")
        return v.image()
    LIE, TOP, UP = [[0, 1, 0], [1, 0, 0], [0, 0, -1]], [[0, 1, 0], [0, 0, 1], [1, 0, 0]], np.eye(3)          # lying with the edge down; seen on the spine; standing
    o = Image.new("RGB", (1800, 34 + 420 * 2 + 560 + 32), (18, 20, 28)); d = P.ImageDraw.Draw(o); d.text((12, 8), "Moonset, the Shadow Ronin's katana (proposal)", (255, 205, 90), P.font(18))
    T = [("side: cutting edge down, the point sweeps up to the spine", bare(1800, 420, LIE, 2.1, (.98, .06, 0)), 0, 34), ("the spine side, seen from above", bare(1800, 420, TOP, 2.1, (.98, 0, 0)), 0, 454),
         ("hilt: black wrap over white ray skin, round guard, gold collar", bare(700, 560, LIE, .72, (.33, .02, 0), -18, 14), 0, 874), ("round guard, grass blades cut through", bare(500, 560, UP, .5, (0, .47, 0), 0, 66), 700, 874), ("temper line and point", bare(600, 560, LIE, .62, (1.7, .11, 0)), 1200, 874)]
    for l, im, x, y in T: o.paste(im, (x, y)); d.rectangle((x + 6, y + 6, x + 14 + d.textlength(l, P.font(15)), y + 28), (18, 20, 28)); d.text((x + 10, y + 8), l, (255, 255, 255), P.font(15))
    d.text((12, o.height - 25), f"OFFLINE RENDER, not a picture from the game.  Made by script in the Blender Python module (bpy 5.3.1), colours painted by script. {len(Q)} quads (limit 1500), 1.95 blocks long.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
if __name__ == "__main__":
    for n in [x for x in a if x in ("look", "details", "weapon")] or ("look", "details", "weapon"): globals()[n](); print(n)
