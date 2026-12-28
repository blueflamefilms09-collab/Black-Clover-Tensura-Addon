"""Sheets of the look and the sword (offline renders, the shared tool's drawing):  python3 -B view.py [look | details | weapon | quick]   -> ../look_before_after.png, ../look_details.png, ../weapon.png   (quick = one fast sheet to the folder in $TMPDIR)"""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import json
import preview as P
from PIL import Image
V, np = P.V, P.np; OUT = os.path.join(HERE, ".."); AFTER = os.path.join(HERE, "after.json"); C = (0, 1.2, 0); W0 = json.load(open(AFTER))["weapons"][0]
def tile(f, w, h, yaw, pitch, across, c, pose=None, sword=True):
    v = P.View(w, h, yaw, pitch, across, c); keep = f.parts; n = getattr(f, "weapon_quads", 0); f.parts = keep if sword or not n else keep[:-n]; f.draw(v, pose); f.parts = keep; return v.image()
def bare(w, h, yaw, pitch, across, c):
    """the sword alone, point up, lit like the follower"""
    f = P.Follower.__new__(P.Follower); f.parts, f.pose, f.scale = [], {}, 1; at = lambda p: os.path.join(HERE, p); img = lambda k: Image.open(at(W0[k])).convert("RGBA")
    f.mesh(at(W0["mesh"]), img("tex"), img("glow"), W0["length"], W0["grip"], lambda p: p, "body"); v = P.View(w, h, yaw, pitch, across, c); f.draw(v); return v.image(), f.weapon_quads
def swordsheet():
    S = [(l, bare(480, 1000, y, p, 1.12, (0, .68, 0))[0]) for l, y, p in (("face", 0, 0), ("three-quarter", 40, 8), ("edge", 90, 0))]; q = bare(8, 8, 0, 0, 1, C)[1]
    S += [("hilt close up", bare(480, 1000, 24, 10, .56, (0, .1, 0))[0])]
    return P.sheet(S, 4, "Cinderflow, the Emberwing Knight's sword (proposal)", f"Modelled in Blender's Python module, colours painted by script. {q} quads, glow included (limit 1500), {W0['length']} blocks long in the hand.")
if __name__ == "__main__":
    f = P.Follower(AFTER); n = f"{f.cubes} cubes on top of the skin (limit 65), sword {f.weapon_quads} quads (limit 1500).  Skin and pieces script-made, sword modelled in Blender's Python module."; VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
    if "quick" in sys.argv: P.sheet([(l, tile(f, 480, 560, y, p, 2.9, C)) for l, y, p in VIEWS] + [("face", tile(f, 480, 560, 0, 3, 1.0, (0, 1.72, 0), None, False)), ("face left", tile(f, 480, 560, -40, 10, 1.3, (0, 1.65, 0), None, False)), ("their left, behind", tile(f, 480, 560, -140, 20, 2.9, C)), ("chest", tile(f, 480, 560, -12, 4, 1.3, (0, .95, 0), None, False))], 4, "quick", n).save(os.path.join(os.environ["TMPDIR"], "quick.png")); sys.exit()
    what = sys.argv[1:] or ["look", "details", "weapon"]; row = lambda f, foot: P.sheet([(l, tile(f, 560, 600, y, p, 3.4, (-.28 * (y == 0), 1.12, 0))) for l, y, p in VIEWS] + [("sword in the hand" if f.cubes else "hands", tile(f, 560, 600, 20, 8, 2.1, (-.75, .75, .3)))], 5, f.name, foot)
    if "look" in what:
        a, b = row(P.Follower(os.path.join(HERE, "before.json")), "The shared SSR warrior skin, no pieces of their own. Same camera and scale below."), row(f, n)
        o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(OUT, "look_before_after.png"))
    swing = lambda k: {"arm_r": [45 * k, 6, 0], "arm_l": [-45 * k, 6, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}; S = lambda *a, **k: tile(f, 560, 560, *a, **k); fist = (-.62, .92, .22)
    if "details" in what: P.sheet([("face", S(0, 3, .95, (0, 1.72, 0), sword=False)), ("face, their right: the gold wing over the ear", S(58, 8, 1.15, (0, 1.7, 0), sword=False)), ("back: wings and torn scarf", S(180, 8, 2.6, (0, 1.2, 0), sword=False)),
             ("arms and legs at 45 degrees", S(38, 8, 2.9, C, swing(1), sword=False)), ("45 degrees, the other way", S(-38, 8, 2.9, C, swing(-1), sword=False)), ("chest, brooches, belt", S(-10, 4, 1.15, (0, 1.05, 0), sword=False)),
             ("the fist on the grip, front", S(5, 4, 1.05, fist)), ("the fist on the grip, from their right and behind", S(118, 8, 1.05, fist)), ("from behind above, their left", S(-140, 24, 2.9, C))], 3, "Emberwing Knight (proposal): close views", n).save(os.path.join(OUT, "look_details.png"))
    if "weapon" in what: swordsheet().save(os.path.join(OUT, "weapon.png"))
    print(n)
