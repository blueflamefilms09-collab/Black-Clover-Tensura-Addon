"""All pictures of the look and the crossbow (offline renders):  python3 -B sheets.py [weapon] [look] [details]   -> ../weapon.png, ../look_before_after.png, ../look_details.png
The follower, camera and light are the shared tool's (_tool/preview.py, imported, not changed); after.json alone puts the crossbow in the fist."""
import json, os, sys, tempfile
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image, ImageDraw
V = P.V; OUT = os.path.join(HERE, ".."); BOW = os.path.join(OUT, "weapon", "mistwalker_crossbow"); MADE = "Skin, hair, hat and clothes script-made; the crossbow modelled in the Blender Python module."
def rows(stage=""): return [l.split() for l in open(BOW + stage + ".txt")]
def count(stage=""): return sum(bool(v) and v[0] == "q" for v in rows(stage))
def bare(stage, w, h, yaw, pitch, across, c=(0, 0, 0), roll=0):
    """the crossbow alone, level, muzzle to the front"""
    v = P.View(w, h, yaw, pitch, across, c); q = [(int(r[1]), V([float(x) for x in r[2:22]]).reshape(4, 5)) for r in rows(stage) if r and r[0] == "q"]; ys = np.concatenate([a[:, 1] for l, a in q]); k = 1.3 / (ys.max() - ys.min()); mid = (ys.max() + ys.min()) / 2
    tex, glow = (np.asarray(Image.open(BOW + e + ".png").convert("RGBA"), float) for e in ("", "_glow"))
    for l, a in q:
        p = np.stack([a[:, 2], a[:, 0], a[:, 1] - mid], 1) * k; n = P.unit(np.cross(p[1] - p[0], p[3] - p[0])); n = n if n @ (v.eye - p[0]) > 0 else -n; im = glow if l == 2 else tex
        v.quad(p + n * .002 * (l == 2), a[:, 3:5] * im.shape[1] / 128, im, 1. if l == 2 else min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))), "add" if l == 2 else "solid")
    return v.image()
def spec(stage="", **more):
    """after.json with another stage of the string"""
    s = json.load(open(os.path.join(HERE, "after.json"))); s["weapons"][0]["mesh"] = f"../weapon/mistwalker_crossbow{stage}.txt"; s.update(more); f = tempfile.NamedTemporaryFile("w", suffix=".json", dir=HERE, delete=False); json.dump(s, f); f.close()
    try: return P.Follower(f.name)
    finally: os.remove(f.name)
def tile(f, w, h, yaw, pitch, across, c, pose=None, bow=True):
    keep = f.parts; tex = {512, 256}
    if not bow: f.parts = [q for q in keep if q[3].shape[1] not in tex]
    v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); f.parts = keep; return v.image()
def board(tiles, cols, title, foot, name):
    w, h = tiles[0][1].size; P.sheet(tiles, cols, title, foot).save(os.path.join(OUT, name)); print(name)
if __name__ == "__main__":
    want = sys.argv[1:] or ["weapon", "look", "details"]
    if "weapon" in want:
        S = lambda *a, **k: bare(a[0], 760, 560, *a[1:], **k)
        board([("their right side, string at rest", S("", 90, 0, 1.6)), ("from above", S("", 90, 89, 1.6)), ("from the front (the foe's view)", S("", 0, 8, 1.6)), ("three-quarter", S("", 40, 28, 1.6)), ("cocked, bolt on the rail", S("_pull3", 40, 28, 1.6)), ("cocked, from above", S("_pull3", 90, 89, 1.6))], 3, "Quiet Rain, the Mistwalker's crossbow (proposal)",
              f"Modelled in the Blender Python module, colours painted by script. {count()} quads at rest, {count('_pull3')} cocked (limit 1500), 1.30 blocks long.", "weapon.png")
    if "look" in want:
        now, new = P.Follower(os.path.join(HERE, "before.json")), P.Follower(os.path.join(HERE, "after.json")); C = (0, 1.36, 0); VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); R = []
        for f, foot in ((now, "No cubes, no weapon of their own. Same camera and scale below."), (new, f"{new.cubes} cubes on top of the skin (55 allowed), crossbow {new.weapon_quads} quads (limit 1500).  " + MADE)): R.append(P.sheet([(l, tile(f, 520, 600, y, p, 2.75, C)) for l, y, p in VIEWS], 4, f.name, foot))
        o = Image.new("RGB", (R[0].width, R[0].height * 2)); o.paste(R[0], (0, 0)); o.paste(R[1], (0, R[0].height)); o.save(os.path.join(OUT, "look_before_after.png")); print("look_before_after.png")
    if "details" in want:
        new, aim = spec(), None; X = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; Z = {k: [-v[0], 0, 0] for k, v in X.items()}; low = {"arm_r": [0, 6, 0], "arm_l": [0, 6, 0]}
        s = json.load(open(os.path.join(HERE, "after.json"))); a = s["aim"]; w = dict(s["weapons"][0], **a["weapon"]); aim = spec("_pull3", pose=a["pose"]); aim = spec("_pull3", pose=a["pose"], weapons=[dict(w, mesh="../weapon/mistwalker_crossbow_pull3.txt")])
        S = lambda f, *a, **k: tile(f, 520, 520, *a, **k); g = V(*s["fist"]) / 16
        T = [("face", S(new, 0, 3, 1.2, (0, 1.72, 0), low, bow=False)), ("face, their left", S(new, -35, 6, 1.4, (0, 1.70, 0), low, bow=False)), ("back: hair, rain cloak, quiver", S(new, 170, 10, 2.5, (0, 1.2, 0))),
             ("right fist on the wrapped wrist", S(new, 62, 8, 1.1, g)), ("the same hand from below, front", S(new, 25, -18, 1.1, g)), ("left hand round the fore-end", S(new, -38, 4, 1.3, g + (.3, .1, .2))),
             ("arms and legs at 45 degrees", S(new, -40, 8, 2.75, (0, 1.2, 0), X)), ("45 degrees, other way", S(new, 40, 8, 2.75, (0, 1.2, 0), Z)), ("from above, their left", S(new, -120, 32, 2.6, (0, 1.2, 0), low, bow=False)),
             ("taking aim, cocked (designed pose)", S(aim, 15, 6, 2.6, (0, 1.25, .2))), ("taking aim, their right", S(aim, 75, 6, 2.6, (0, 1.25, .3))), ("taking aim, from behind", S(aim, 150, 14, 2.6, (0, 1.25, .2)))]
        board(T, 3, "Mistwalker Ranger (proposal): close views", "The aiming pose is designed here; the game's own pose may differ.", "look_details.png")
