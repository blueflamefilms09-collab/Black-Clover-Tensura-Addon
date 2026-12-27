"""All sheets (offline renders, not the game):  python3 -B sheets.py [out folder] [weapon | look | details]   -> weapon.png, look_before_after.png, look_details.png"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
from PIL import Image
J = lambda *a: os.path.join(HERE, *a); OUT = sys.argv[1] if len(sys.argv) > 1 else J(".."); ONLY = sys.argv[2:] or ["weapon", "look", "details"]
NOTE = "Skin, hair, crown and clothes script-made (skin_kit.py); the staff modelled in the Blender Python module."
def tile(f, w, h, yaw, pitch, across, c, pose=None): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
def out(name, im): im.save(os.path.join(OUT, name)); print(name, im.size)
def stack(rows): o = Image.new("RGB", (max(r.width for r in rows), sum(r.height for r in rows))); y = 0; [o.paste(r, (0, sum(q.height for q in rows[:i]))) for i, r in enumerate(rows)]; return o
new = P.Follower(J("after.json"))
if "weapon" in ONLY:
    s = P.Follower.__new__(P.Follower); s.parts, s.pose, s.scale = [], {}, 1; W = J("..", "weapon", "storm_eye_staff")
    s.mesh(W + ".txt", Image.open(W + ".png").convert("RGBA"), Image.open(W + "_glow.png").convert("RGBA"), 2.75, .387, lambda p: p, "body"); T = lambda *a: tile(s, 480, 900, *a)
    out("weapon.png", P.sheet([("the whole staff", T(0, 0, 1.55, (0, .32, 0))), ("three-quarter", T(40, 10, 1.55, (0, .32, 0))), ("side", T(90, 0, 1.55, (0, .32, 0))), ("the eye, close", T(12, 4, .72, (0, 1.22, 0)))], 4,
        "Eye of the First Storm, the Tempest Archon's staff (proposal)", f"{s.weapon_quads} quads (limit 1500), 2.75 blocks long in the hand. Modelled in the Blender Python module, colours painted by script. The cloud turns round the eye."))
if "look" in ONLY:
    now = P.Follower(J("before.json")); C = (.1, 1.42, 0)
    row = lambda f, foot: P.sheet([(l, tile(f, 520, 700, y, p, 2.95, C)) for l, y, p in (("front", 0, 5), ("three-quarter", 35, 12), ("right side", 90, 5), ("back", 180, 5), ("weapon in hand, their left", -38, 8))], 5, f.name, foot)
    out("look_before_after.png", stack([row(now, "The shared UR mage skin. No cubes, no weapon of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (limit 85), staff {new.weapon_quads} quads (limit 1500).  " + NOTE)]))
if "details" in ONLY:
    a45, b45 = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}, {"arm_r": [-45, 6, 0], "arm_l": [45, 6, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
    t = lambda *a: tile(new, 520, 520, *a)
    out("look_details.png", P.sheet([("face", t(0, 2, .95, (0, 1.76, .25))), ("face, three-quarter", t(-38, 6, 1.0, (0, 1.78, .1))), ("chest, belt, tassels", t(10, 4, 1.1, (0, 1.0, .15))), ("fist on the grip, front", t(4, 4, .95, (-.55, 1.05, .4))), ("fist on the grip, their right", t(80, 6, .95, (-.55, 1.05, .4))), ("back", t(180, 6, 2.1, (0, 1.25, 0))),
        ("crown from above", t(25, 42, 1.7, (0, 2.1, 0))), ("arms and legs at 45 degrees", t(30, 8, 2.9, (0, 1.35, 0), a45)), ("45 degrees, other way", t(-30, 8, 2.9, (0, 1.35, 0), b45))], 3, "Tempest Archon (proposal): close views", NOTE))
