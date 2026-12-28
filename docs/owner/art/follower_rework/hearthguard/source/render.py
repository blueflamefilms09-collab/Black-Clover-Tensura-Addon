"""All pictures of the Hearthguard Squire (offline renders with ../../_tool/preview.py):  python3 -B render.py weapon|look|details [out.png]"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
OUT = os.path.join(HERE, ".."); V = P.V
def mesh(name):
    b = os.path.join(OUT, "weapon", name); im, gl = (np.asarray(Image.open(b + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); Q = [(int(v[1]), V([float(x) for x in v[2:22]]).reshape(4, 5), V([float(x) for x in v[22:25]])) for v in (l.split() for l in open(b + ".txt")) if v and v[0] == "q"]; return Q, im, gl
def bare(name, w, h, yaw, pitch, across, roll=0):
    """the weapon alone, upright, lit like the follower"""
    Q, im, gl = mesh(name); a = np.concatenate([q[:, :3] for l, q, _ in Q if l != 2]); c = (a.min(0) + a.max(0)) / 2; v = P.View(w, h, yaw, pitch, across, (0, 0, 0)); r = np.radians(roll); R = V([[np.cos(r), -np.sin(r), 0], [np.sin(r), np.cos(r), 0], [0, 0, 1]])
    for l, q, n in sorted(Q, key=lambda q: q[0] == 2):
        p, n = (q[:, :3] - c) / 32 @ R.T, R @ n; t = q[:, 3:5] * im.shape[1] / 128
        if l != 2: v.quad(p, t, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, t, gl * (1, 1, 1, .55), 1., "add")
    return v.image()
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
VIEWS = (("front", 0, 5), ("three-quarter, shield side", -38, 12), ("three-quarter, hammer side", 38, 12), ("right side", 90, 5), ("left side", -90, 5), ("back", 180, 8))
def weapon(out):
    T = [("hearth shield, front", bare("hearth_shield", 520, 620, 0, 0, 1.35)), ("from their left", bare("hearth_shield", 520, 620, -42, 14, 1.35)), ("the back: grip bar, straps, fire box", bare("hearth_shield", 520, 620, 205, 8, 1.35)),
         ("fire-hammer, side", bare("hearth_hammer", 520, 620, 0, 0, 1.75, -28)), ("three-quarter", bare("hearth_hammer", 520, 620, 40, 14, 1.75, -28)), ("the striking face", bare("hearth_hammer", 520, 620, 84, 6, 1.75, 0))]
    n = [len(mesh(x)[0]) for x in ("hearth_shield", "hearth_hammer")]; P.sheet(T, 3, "Hearth shield and fire-hammer of the Hearthguard Squire (proposal)", f"Modelled in the Blender Python module, colours painted by script. {n[0]} + {n[1]} = {sum(n)} quads (limit 1500). Shield 1.4 blocks tall, hammer 1.9 blocks long in the hand.").save(out)
C = (0, 1.12, 0)
def look(out):
    a, b = (P.Follower(os.path.join(HERE, n + ".json")) for n in ("before", "after")); rows = [P.sheet([(l, tile(f, 400, 560, y, p, 2.55, C)) for l, y, p in VIEWS], 6, f.name, foot) for f, foot in ((a, "No cubes. Same camera and scale below."), (b, f"{b.cubes} cubes on top of the skin (55 allowed). Skin, hair, armour and cloth script-made; shield and hammer modelled in the Blender Python module."))]
    o = Image.new("RGB", (rows[0].width, sum(r.height for r in rows))); o.paste(rows[0], (0, 0)); o.paste(rows[1], (0, rows[0].height)); o.save(out)
def details(out):
    f = P.Follower(os.path.join(HERE, "after.json")); s = json.load(open(os.path.join(HERE, "after.json"))); s["weapons"] = []; t = os.path.join(HERE, "_bare.json"); json.dump(s, open(t, "w"))
    try: e = P.Follower(t)
    finally: os.remove(t)
    low = {"arm_r": [4, 5, 0], "arm_l": [4, 5, 0]}; W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; S = lambda f, *a: tile(f, 520, 520, *a)
    T = [("face", S(e, 0, 3, .95, (0, 1.72, 0), low)), ("face, their left", S(e, -40, 10, 1.15, (0, 1.72, 0), low)), ("curls and bun from behind", S(e, 150, 16, 1.25, (0, 1.72, 0), low)),
         ("clothes, empty hands", S(e, -18, 6, 2.35, (0, 1.08, 0), low)), ("back: scarf-cape", S(e, 165, 8, 2.35, (0, 1.08, 0), low)), ("back, their left, with the weapons", S(f, -140, 14, 2.6, C)),
         ("right fist on the hammer", S(f, 60, 6, 1.0, (-.35, 1.3, .4))), ("right fist from the front", S(f, 8, 12, 1.0, (-.35, 1.35, .4))), ("left fist between the posts of the grip bar, from below", S(f, -125, -20, .8, (.62, .93, .6))),
         ("the fire in the shield", S(f, -14, 4, .95, (.62, .62, .7))), ("arms and legs at 45 degrees", S(e, -40, 8, 2.6, C, W)), ("45 degrees, other way", S(e, 40, 8, 2.6, C, X))]
    P.sheet(T, 3, "Hearthguard Squire (proposal): close views", f"{f.cubes} cubes on top of the skin.").save(out)
if __name__ == "__main__":
    k = sys.argv[1]; d = {"weapon": "weapon/weapon.png", "look": "look_before_after.png", "details": "look_details.png"}[k]; {"weapon": weapon, "look": look, "details": details}[k](sys.argv[2] if len(sys.argv) > 2 else os.path.join(OUT, d))
