"""All pictures (offline renders):  python3 -B sheets.py [folder] [names]   -> look_before_after.png, look_details.png, weapon.png"""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, ".."); WANT = sys.argv[2:] or ["look", "details", "weapon"]
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def save(name, *rows):
    o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows)), (18, 20, 28)); y = 0
    for r in rows: o.paste(r, (0, y)); y += r.height
    o.save(os.path.join(OUT, name)); print(name, o.size)
new = P.Follower(os.path.join(HERE, "after.json")); NOTE = f"{new.cubes} cubes on top of the skin (limit 55), sword {new.weapon_quads} quads (limit 1500). Skin, hair, armour and coat script-made; the sword modelled in the Blender Python module."
if "look" in WANT:
    old = P.Follower(os.path.join(HERE, "before.json")); C = (0, 1.2, .05); V = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
    row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.5, C if y != 90 else (0, 1.2, .74))) for l, y, p in V] + [("weapon in hand", tile(f, 520, 600, 70, 10, 2.5, (-.2, 1.2, .72)))], 5, f.name, foot)
    save("look_before_after.png", row(old, "In the game they hold a plain vanilla iron sword today, which this tool cannot draw. Same camera and scale below."), row(new, NOTE))
if "details" in WANT:
    low = {"arm_r": [0, 4, 0], "arm_l": [0, 4, 0]}; W = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [12, 14, -8], "arm_l": [45, 6, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}; S = lambda *a, **k: tile(new, 520, 520, *a, **k); a = np.concatenate([p for n, p, *_ in new.parts if n == "arm_r"])
    T = [("face", S(0, 3, 1.1, (0, 1.75, 0), low)), ("face, their left", S(-38, 8, 1.3, (0, 1.7, 0), low)), ("crown braid from above", S(150, 42, 1.5, (0, 1.75, 0), low)), ("chest", S(0, 4, 1.15, (0, 1.15, 0), low)),
         ("the fist on the grip, their right", S(90, 4, .95, (-.35, .9, .5))), ("the fist, from the front", S(4, 2, 1.0, (-.38, .92, .5))), ("the fist, from their left", S(-70, 10, 1.0, (-.35, .92, .5))), ("back", S(172, 8, 2.35, (0, 1.12, 0), low)),
         ("arms and legs at 45 degrees", S(-35, 8, 2.7, (0, 1.1, 0), W)), ("the other step (the sword arm swings half)", S(50, 8, 2.7, (0, 1.1, 0), X)), ("the step from behind", S(150, 10, 2.7, (0, 1.1, 0), W)), ("the vine on the free arm", S(-78, 8, 1.3, (.3, 1.1, 0), low))]
    save("look_details.png", P.sheet(T, 4, "Ironvine Duelist, proposal: details", NOTE))
if "weapon" in WANT:
    s = json.load(open(os.path.join(HERE, "after.json"))); w = {**s["weapons"][0], "tilt": 0, "at": [0, 0, 0], "grip": 0}; f = P.Follower.__new__(P.Follower); f.scale, f.pose, f.parts = 1, {}, []; im = lambda k: Image.open(os.path.join(HERE, w[k])).convert("RGBA")
    f.mesh(os.path.join(HERE, w["mesh"]), im("tex"), im("glow"), w["length"], 0, lambda p: p, "body"); h = w["length"] / 2
    T = [(l, tile(f, 420, 1000, y, 0 if y != 35 else 12, 1.0, (0, h, 0))) for l, y in (("flat of the blade", 180), ("three-quarter", 35), ("the narrow side", 90))]; G = [(l, tile(f, 500, 500, y, p, .56, (0, .30, 0))) for l, y, p in (("the guard", 180, 5), ("from above", 215, 50), ("from the pommel", 40, -40), ("knuckle side", 90, 5))]
    left = P.sheet(T, 3, 'The duelling sword "Briar Oath"', f"{f.weapon_quads} quads, {w['length']} blocks long."); right = P.sheet(G, 2, "Guard", "Modelled in the Blender Python module, pixels painted by script."); o = Image.new("RGB", (left.width + right.width, left.height), (18, 20, 28)); o.paste(left, (0, 0)); o.paste(right, (left.width, 0)); save("weapon.png", o)
