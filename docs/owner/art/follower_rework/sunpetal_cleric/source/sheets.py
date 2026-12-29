"""All pictures of the Sunpetal Cleric (offline renders of the shared tool ../../_tool/preview.py, which is imported and not changed):
  python3 -B sheets.py [folder] [weapon|look|details]   -> weapon.png, look_before_after.png, look_details.png"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import numpy as np
from PIL import Image
import preview as P
V = P.V; OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, ".."); WHAT = sys.argv[2:] or ["weapon", "look", "details"]; W = lambda *p: os.path.join(HERE, "..", "weapon", *p)
VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); NOTE = "Skin, hair, wreath and clothes script-made (skin_kit); staff and jug modelled in the Blender Python module."
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def mesh(name):
    """quads, blocks a unit at the size in the hand, quad count"""
    rows = [l.split() for l in open(W(name + ".txt"))]; tex, glow = (np.asarray(Image.open(W(name + e + ".png")).convert("RGBA"), float) for e in ("", "_glow")); out = []
    for v in rows:
        if v and v[0] == "q": q = V([float(x) for x in v[2:22]]).reshape(4, 5); im = glow if v[1] == "2" else tex; out.append((q[:, :3], q[:, 3:5] * im.shape[1] / 128, im, "add" if v[1] == "2" else "solid", V([float(x) for x in v[22:25]])))
    return out
def bare(name, w, h, yaw, pitch, across, c):
    """the weapon alone, upright, turned so that its front (-x) looks where the follower would look"""
    v = P.View(w, h, yaw, pitch, across, c); R = V([[0, 0, 1], [0, 1, 0], [-1, 0, 0]])
    for p, uv, im, mode, n in sorted(mesh(name), key=lambda q: q[3] == "add"):
        p, n = p @ R.T, R @ n
        if mode == "solid": v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .05, uv, im, 1., "add")
    return v.image()
def save(name, im): im.save(os.path.join(OUT, name)); print(name, im.size)
if __name__ == "__main__":
    n = [len(mesh(w)) for w in ("sunflower_staff", "sun_jug")]; lens = [w["length"] for w in json.load(open(os.path.join(HERE, "after.json")))["weapons"]] if os.path.exists(os.path.join(HERE, "after.json")) else [0, 0]
    if "weapon" in WHAT:
        T = [("staff: front", bare("sunflower_staff", 460, 900, 0, 0, 68, (0, 17, 0))), ("staff: their right side", bare("sunflower_staff", 460, 900, 90, 0, 68, (0, 17, 0))), ("staff: three-quarter from behind", bare("sunflower_staff", 460, 900, 215, 10, 68, (0, 17, 0))), ("the flower", bare("sunflower_staff", 460, 900, 30, 6, 44, (0, 52, 0))),
             ("jug: front", bare("sun_jug", 460, 620, 0, 5, 40, (0, -20, 0))), ("jug: their right side (it leans forward in the hand)", bare("sun_jug", 460, 620, 90, 5, 54, (0, -20, 8))), ("jug: three-quarter", bare("sun_jug", 460, 620, 40, 14, 48, (0, -21, 6))), ("jug: from behind", bare("sun_jug", 460, 620, 205, 10, 42, (0, -19, 0)))]
        a = P.sheet(T[:4], 4, "Sunflower staff and sun jug of the Sunpetal Cleric (proposal)", ""); b = P.sheet(T[4:], 4, "", f"Modelled in the Blender Python module, colours painted by script. Staff {n[0]} quads, jug with water {n[1]} quads (limit 1500 together). In the hand: {lens[0]} blocks long, and {lens[1]} blocks with the water.")
        a, b = a.crop((0, 0, a.width, a.height - 32)), b.crop((0, 34, b.width, b.height)); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); save("weapon.png", o)
    if {"look", "details"} & set(WHAT):
        now, new = P.Follower(os.path.join(HERE, "before.json")), P.Follower(os.path.join(HERE, "after.json")); A = 2.85; Y = (0, 1.32, 0); R, L = [(-.72, 1.1, .42), (.68, .95, .5)]
    if "look" in WHAT:
        row = lambda f, foot: P.sheet([(l, tile(f, 460, 560, y, p, A, Y)) for l, y, p in VIEWS] + [("right fist and jug hand" if f is new else "hands", tile(f, 460, 560, -8, 6, 1.75, (0, 1.05, .4)))], 5, f.name, foot)
        a, b = row(now, "No cubes, no staff or jug of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (limit 65), staff {n[0]} + jug {n[1]} quads (limit 1500).  " + NOTE); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); save("look_before_after.png", o)
    if "details" in WHAT:
        s = lambda *a, **k: tile(new, 520, 520, *a, **k); low = {"arm_r": [0, 6, 0], "arm_l": [0, 6, 0]}; X = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}
        T = [("face", s(0, 3, 1.3, (0, 1.75, 0))), ("face, from their left", s(-38, 8, 1.6, (0, 1.75, 0))), ("wreath from above", s(20, 40, 1.8, (0, 1.95, 0))),
             ("right fist on the staff", s(20, 4, 1.0, R)), ("the same fist from their right", s(88, 4, 1.0, R)), ("left fist on the jug's handle", s(-62, 6, 1.6, (.6, .85, .6))),
             ("back", s(180, 8, 2.6, (0, 1.2, 0))), ("back, from their left", s(-140, 14, 2.6, (0, 1.2, 0))), ("dress, collar and wrap", s(-10, 4, 1.5, (0, .9, 0))),
             ("arms and legs at 45 degrees", s(-35, 8, 2.75, (0, 1.25, 0), X)), ("45 degrees, the other way", s(35, 8, 2.75, (0, 1.25, 0), {k: [-v[0], 0, 0] for k, v in X.items()})), ("arms and legs at 45 degrees, behind", s(150, 10, 2.75, (0, 1.25, 0), X))]
        save("look_details.png", P.sheet(T, 3, "Sunpetal Cleric (proposal): close views", NOTE))
