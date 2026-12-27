"""All pictures of the Verdant Oracle (offline renders) and the hold in after.json:  python3 -B sheets.py [quick|look|details|weapon ...]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import numpy as np
import preview as P
V, OUT, MESH = P.V, os.path.join(HERE, ".."), os.path.join(HERE, "..", "weapon", "firstleaf.txt")
LIFT, IN, PALMS = 32, 42, V(0, 15.9, 5.8)                                          # both arms: degrees forward, degrees turned in; where the palms meet (pixels, y up, front +z)
def hold():
    """writes after.json: the seed stands upright and faces forward in the world, on both palms, and is carried by the right arm"""
    ys = [float(x) for l in open(MESH) if l.startswith("q ") for x in l.split()[3:22:5]]; lo, hi = min(ys), max(ys); pv = V(-5, 22, 0); at = P.turn([LIFT, 0, IN]).T @ (PALMS - pv) + pv; pose = [LIFT, 0, IN]
    piece = lambda n: {"geo": f"../model/verdant_oracle_{n}.geo.json", "tex": f"../model/verdant_oracle_{n}.png", "glow": f"../model/verdant_oracle_{n}_glow.png"}
    json.dump({"name": "AFTER (proposal): Verdant Oracle with Firstleaf, the seed of light, on both palms", "skin": "../model/verdant_oracle.png", "slim": True, "pose": {"arm_r": pose, "arm_l": pose}, "pieces": [piece("parts"), piece("armour")],
        "weapons": [{"hand": "r", "mesh": "../weapon/firstleaf.txt", "tex": "../weapon/firstleaf.png", "glow": "../weapon/firstleaf_glow.png", "length": round((hi - lo) / 40, 4), "grip": round(-lo / (hi - lo), 4), "tilt": LIFT, "twist": IN + 90, "at": [round(float(x), 3) for x in at]}]}, open(os.path.join(HERE, "after.json"), "w"), indent=1)
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def bare(f, w, h, yaw, pitch, across, c):
    """the seed alone, upright, in the light of the follower"""
    v = P.View(w, h, yaw, pitch, across, c); keep, pose = f.parts, f.pose; f.parts = [q for q in keep if q[3].shape[1] == 256]; f.draw(v); f.parts = keep; return v.image()
def stack(name, *rows): o = P.Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; o.save(os.path.join(OUT, name)); print(name, o.size)
if __name__ == "__main__":
    want = sys.argv[1:] or ["look", "details", "weapon"]; hold(); new = P.Follower(os.path.join(HERE, "after.json")); C = (0, 1.27, 0); HAND = (0, 1.1, .43)
    VIEWS = (("front", 0, 5), ("three-quarter", 35, 12), ("right side", 90, 5), ("back", 180, 5), ("the seed on both palms", 28, 24)); note = f"{new.cubes} cubes on top of the skin (limit 85), seed {new.weapon_quads} quads (limit 1500). Skin, hair and gown script-made; the seed made in the Blender Python module."
    row = lambda f, foot, n=5: P.sheet([(l, tile(f, 520, 600, y, p, 2.75, C)) for l, y, p in VIEWS[:n]], n, f.name, foot)
    if "quick" in want: stack(os.environ["QUICK"], row(new, note), P.sheet([("face", tile(new, 693, 560, 0, 3, 1.3, (0, 1.72, 0))), ("hands", tile(new, 693, 560, 25, 14, 1.4, HAND)), ("hands side", tile(new, 694, 560, 90, 5, 1.4, HAND))], 3, "", ""))
    if "look" in want: stack("look_before_after.png", row(P.Follower(os.path.join(HERE, "before.json")), "No cubes and nothing of their own in the hands. Same camera and scale below."), row(new, note))
    W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}
    if "details" in want:
        cam = [("face", 0, 3, 1.05, (0, 1.75, 0), None), ("flowers, antler and ear, their left", -40, 8, 1.35, (0, 1.82, 0), None), ("back: hair and willow twigs", 180, 10, 2.5, (0, 1.2, 0), None), ("the seed on both palms", 0, 14, 1.1, HAND, None), ("fingers bent up round the nest", 62, 8, 1.0, HAND, None), ("from above, into the hands", 25, 48, 1.1, HAND, None),
               ("arms and legs at 45 degrees", -40, 8, 2.75, (0, 1.2, 0), W), ("45 degrees, the other way", 40, 8, 2.75, (0, 1.2, 0), X), ("from behind on their left", -140, 14, 2.75, (0, 1.2, 0), None)]
        P.sheet([(l, tile(new, 520, 520, y, p, a, c, q)) for l, y, p, a, c, q in cam], 3, "Verdant Oracle (proposal): close views", "In the 45 degree pictures the seed goes with the right arm; in play both arms keep the hold.").save(os.path.join(OUT, "look_details.png")); print("look_details.png")
    if "weapon" in want:
        S = (0, 1.2, .43); P.sheet([(l, bare(new, 640, 760, y, p, 1.25, S)) for l, y, p in (("front", 0, 4), ("three-quarter, from above", 40, 22), ("side", 90, 4))], 3, "Firstleaf, the seed of light (proposal)", f"Geometry made in the Blender Python module by script, colours painted by script. {new.weapon_quads} quads, {json.load(open(os.path.join(HERE, 'after.json')))['weapons'][0]['length']} blocks from the drops to the leaf tips.").save(os.path.join(OUT, "weapon.png")); print("weapon.png")
