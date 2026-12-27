"""Writes after.json (where the book lies on the hand and how the fist closes on the quill) and all sheets, offline:  python3 -B sheets.py [folder for the pictures] [look|weapon]
-> look_before_after.png, look_details.png, weapon.png.  The figure and the weapons are drawn by the shared tool (_tool/preview.py, imported, not changed)."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
V = P.V; OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, ".."); WHAT = sys.argv[2] if len(sys.argv) > 2 else "look weapon"
NOTE = "Skin, hair, clothes and rune band script-made; book and quill modelled in the Blender Python module."
POSE = {"arm_r": [66, 30, 0], "arm_l": [42, 20, 0]}
HOLD = {"book": dict(hand="l", point=(0, -5, 0), at=(6, 13, 2.75), tilt=156, twist=-90), "quill": dict(hand="r", point=(0, 0, 0), at=(-6, 13.1, 0), tilt=52, twist=200)}      # point = the point of the mesh that sits at `at` (pixels, hanging arm, front +z)
UNIT = {"book": 1 / 33, "quill": 1 / 50}                      # blocks a mesh unit
def spec():
    W = []
    for n, h in HOLD.items():
        f = f"../weapon/runebound_{n}"; Q = [V([float(x) for x in l.split()[2:22]]).reshape(4, 5) for l in open(os.path.join(HERE, f + ".txt")) if l.startswith("q ") and l[2] in "012"]; p = np.concatenate(Q)[:, :3]
        lo, hi = p[:, 1].min(), p[:, 1].max(); px, py, pz = h["point"]; near = p[np.abs(p[:, 1] - py) < .06 * (hi - lo)][:, [0, 2]]; cx, cz = (near.min(0) + near.max(0)) / 2 if len(near) else (0, 0)          # the preview centres a mesh here: undone below
        a, c = math.radians(h["tilt"]), math.radians(h["twist"]); tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); e = edge * math.cos(c) + np.cross(edge, tip) * math.sin(c); M = np.stack([-e, tip, np.cross(-e, tip)], 1)
        W.append({"hand": h["hand"], "mesh": f + ".txt", "tex": f + ".png", "glow": f + "_glow.png", "length": round((hi - lo) * UNIT[n], 5), "grip": round((py - lo) / (hi - lo), 5), "tilt": h["tilt"], "twist": h["twist"], "at": [round(float(v), 4) for v in V(*h["at"]) + M @ V(cx - px, 0, cz - pz) * UNIT[n] * 16]})
    I = "runebound_scholar"; json.dump({"name": "AFTER (proposal): Runebound Scholar", "skin": f"../model/{I}.png", "slim": False, "pose": POSE, "pieces": [{"geo": f"../model/{I}_{k}.geo.json", "tex": f"../model/{I}_{k}.png", "glow": f"../model/{I}_{k}_glow.png"} for k in ("parts", "armour")], "weapons": W}, open(os.path.join(HERE, "after.json"), "w"), indent=1)
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def quads(n): return sum(l.startswith("q ") for l in open(os.path.join(HERE, "..", "weapon", f"runebound_{n}.txt")))
def alone(n, yaw, pitch, across, c, roll=(0, 0, 0), w=560, h=560):
    """one weapon by itself, straight from its mesh file"""
    path = os.path.join(HERE, "..", "weapon", "runebound_" + n); T, G = (np.asarray(Image.open(path + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); v = P.View(w, h, yaw, pitch, across, c); R = P.turn(roll); late = []
    for l in (l.split() for l in open(path + ".txt") if l.startswith("q ")):
        q = V([float(x) for x in l[2:22]]).reshape(4, 5); p = q[:, :3] @ R.T * UNIT[n]; uv = q[:, 3:5] * 2; nn = V([float(x) for x in l[22:25]]) @ R.T
        if l[1] == "2": late.append((p, uv, nn)); continue
        nn = nn if nn @ (v.eye - p.mean(0)) > 0 else -nn; v.quad(p, uv, T, min(1, .4 + .6 * (max(0, nn @ P.SKIN_SUNS[0]) + max(0, nn @ P.SKIN_SUNS[1]))))
    for p, uv, nn in late:
        if nn @ (v.eye - p.mean(0)) > 0: v.quad(p + nn * .002, uv, G, 1., "add")
    return v.image()
if __name__ == "__main__":
    spec(); f = P.Follower(os.path.join(HERE, "after.json")); n = quads("book"), quads("quill"); foot = f"{f.cubes} cubes on top of the skin (65 allowed), book {n[0]} + quill {n[1]} = {sum(n)} quads (limit 1500).  " + NOTE; print(foot); C = (.0, 1.12, .15)
    if "look" in WHAT:
        VW = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5), ("weapon in hand", -32, 24)); b = P.Follower(os.path.join(HERE, "before.json")); row = lambda g, t: P.sheet([(l, tile(g, 600, 600, y, p, 3.25, C)) for l, y, p in VW], 5, g.name, t); A, B = row(b, "No cubes, no weapon of their own. Same camera and scale below."), row(f, foot)
        o = Image.new("RGB", (A.width, A.height + B.height)); o.paste(A, (0, 0)); o.paste(B, (0, A.height)); o.save(os.path.join(OUT, "look_before_after.png"))
        T = [("face", tile(f, 600, 520, 8, 4, .95, (0, 1.72, .2))), ("face, from their left", tile(f, 600, 520, -28, 6, 1.05, (0, 1.70, .1))), ("back", tile(f, 600, 520, 160, 12, 1.9, (0, 1.2, 0))), ("quill in the fist", tile(f, 600, 520, 78, 4, 1.15, (-.45, 1.05, .45))),
             ("arms down 45 degrees back, legs 45 degrees", tile(f, 600, 520, 40, 8, 2.5, C, {"arm_r": [-45, 8, 0], "arm_l": [45, 6, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]})), ("the other way, from behind", tile(f, 600, 520, 215, 8, 2.5, C, {"arm_r": [45, 8, 0], "arm_l": [20, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]})), ("the hand through the strap under the book", tile(f, 600, 520, -60, -30, 1.0, (.55, .98, .5))), ("belt, star globe and sash", tile(f, 600, 520, 28, 4, 1.2, (-.05, .5, .3)))]
        P.sheet(T, 4, "Runebound Scholar: details", foot).save(os.path.join(OUT, "look_details.png"))
    if "weapon" in WHAT:
        lie = (90, 0, 0); T = [("the open book, from the front", alone("book", 180, 38, 1.75, (0, .18, 0), (90, 0, 0))), ("from above", alone("book", 180, 80, 1.75, (0, .1, 0), (90, 0, 0))), ("cover and hand strap, from below", alone("book", 160, -50, 1.75, (0, .1, 0), (90, 0, 0))),
                             ("quill dagger, flat side", alone("quill", 0, 0, 1.66, (.05, .3, 0))), ("quill, three-quarter", alone("quill", 45, 12, 1.66, (.05, .3, 0))), ("quill, edge", alone("quill", 90, 0, 1.66, (0, .3, 0)))]
        P.sheet(T, 3, "Runebound Scholar: the Codex of Bound Light and the quill Last Word", f"Book {n[0]} quads, quill {n[1]} quads.  Modelled in the Blender Python module, colours painted by script.").save(os.path.join(OUT, "weapon.png"))
