"""All pictures of the look and the loom (offline renders):  python3 -B sheets.py   -> look_before_after.png, look_details.png, weapon.png"""
import os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, ".."); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from PIL import Image, ImageDraw
NOTE = "Skin, hair, fur, crown and clothes script-made; the snowflake loom modelled in the Blender Python module."
LOW = {"arm_r": [4, 14, 0], "arm_l": [4, 14, 0]}
def tile(f, w, h, yaw, pitch, across, c, pose=None, loom=True):
    keep = f.parts
    if not loom: f.parts = f.parts[:f.body]                                              # the loom is the last thing the preview adds
    v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); f.parts = keep; return v.image()
def load(n):
    f = P.Follower(os.path.join(HERE, n + ".json")); f.body = len(f.parts) - (sum(l.startswith("q ") for l in open(os.path.join(OUT, "weapon", "snowflake_loom.txt"))) if n == "after" else 0); return f
def alone(f, w, h, yaw, pitch, across):
    """the loom without the follower, upright"""
    keep, f.parts = f.parts, f.parts[f.body:]; v = P.View(w, h, yaw, pitch, across, (.025, .92, .8)); f.draw(v); f.parts = keep; return v.image()
if __name__ == "__main__":
    old, new = load("before"), load("after"); want = sys.argv[1:] or ["look", "details", "weapon"]; nq = len(new.parts) - new.body
    if "look" in want:
        V = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5)); C = (0, 1.36, .05); row = lambda f, foot: P.sheet([(l, tile(f, 520, 640, y, p, 2.75, C)) for l, y, p in V] + [("loom between the hands" if f is new else "hands", tile(f, 520, 640, -24, 10, 1.45, (0, 1.05, .3)))], 5, f.name, foot)
        a, b = row(old, "No cubes and no weapon of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (limit 65), loom {nq} quads (limit 1500).  " + NOTE); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(OUT, "look_before_after.png"))
    if "details" in want:
        S = lambda *a, **k: tile(new, 520, 520, *a, **k); W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}
        T = [("face", S(0, 3, 1.05, (0, 1.78, 0), LOW, False)), ("face and earring, their left", S(-40, 8, 1.3, (0, 1.72, 0), LOW, False)), ("costume without the loom", S(0, 4, 2.4, (0, 1.2, 0), LOW, False)),
             ("right hand: threads from the finger tips", S(-18, 14, .95, (-.12, 1.22, .6))), ("left hand beside the flake", S(28, 6, .95, (.2, .95, .55))), ("from their right side, the loom before the hands", S(68, 10, 1.7, (0, 1.1, .4))),
             ("back: frozen hair, cape of frost threads", S(172, 10, 2.3, (0, 1.2, 0), LOW, False)), ("arms and legs at 45 degrees", S(-40, 8, 2.5, (0, 1.2, 0), W, False)), ("45 degrees, the other way", S(40, 8, 2.5, (0, 1.2, 0), X, False))]
        P.sheet(T, 3, "Frostweaver (proposal): close views", "In some tiles the arms hang and the loom is hidden to show what is behind it.").save(os.path.join(OUT, "look_details.png"))
    if "weapon" in want:
        B = [("front", alone(new, 680, 700, 0, 0, 1.25)), ("three-quarter", alone(new, 680, 700, 42, 12, 1.25)), ("side", alone(new, 680, 700, 90, 0, 1.25)), ("from behind", alone(new, 680, 700, 180, 0, 1.25)), ("heart, close", alone(new, 680, 700, 20, 10, .5)), ("between the hands", tile(new, 680, 700, -20, 8, 1.5, (0, 1.05, .4)))]
        P.sheet(B, 3, "The snowflake loom of the Frostweaver (proposal)", f"Modelled in the Blender Python module, colours painted by script. {nq} quads (limit 1500), about one block high.").save(os.path.join(OUT, "weapon.png"))
