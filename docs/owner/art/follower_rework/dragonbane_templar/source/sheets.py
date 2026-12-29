"""Pictures of the Dragonbane Templar with the shared tool (_tool/preview.py). Offline renders.  python3 -B sheets.py [folder for a quick look]   without a folder: ../look_before_after.png and ../look_details.png"""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
f, old = P.Follower(os.path.join(HERE, "after.json")), P.Follower(os.path.join(HERE, "before.json")); quick = sys.argv[1] if len(sys.argv) > 1 else None
FOOT = f"{f.cubes} cubes on top of the skin (limit 85), sword {f.weapon_quads} quads (limit 1500). Skin, hair, armour and cloak script-made; the sword modelled in Blender (Python module)."
def row(who, title, foot, w=560, h=500):
    t = []
    for l, yaw, pitch in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5), ("weapon in hand", 62, 8)): v = P.View(w, h, yaw, pitch, 3.35, ({0: -.55, 35: -.25, 180: -.3, 62: -.1}.get(yaw, 0), 1.3, .3 if yaw == 90 else 0)); who.draw(v); t.append((l, v.image()))
    return P.sheet(t, 5, title, foot)
def one(l, yaw, pitch, across, c, pose=None, s=520): v = P.View(s, s, yaw, pitch, across, c); f.draw(v, pose); return l, v.image()
low = {"arm_r": [10, 8, 0]}; swung = {"arm_r": [45, 8, 0], "arm_l": [-45, 8, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; other = {"arm_r": [-40, 8, 0], "arm_l": [45, 8, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
fist = P.turn(f.pose["arm_r"]) @ P.V(0, -.55, 0) + P.V(-5, 22, 0) / 16
def details():
    c = tuple(fist); return P.sheet([one("face and skull helm", -18, 6, 1.35, (0, 1.75, 0)), one("the beast on their right shoulder", 20, 12, 1.5, (-.55, 1.5, 0)), one("back: hide cloak and its spines", 160, 10, 2.7, (0, 1.2, 0)), one("arms and legs at 45 degrees", -35, 8, 3.0, (0, 1.2, 0), swung),
                    one("the other step, from behind", 215, 10, 3.0, (0, 1.2, 0), other), one("breastplate, belts, tabard", 0, 4, 1.35, (0, .95, 0), low), one("fist on the grip, from their right", 75, 5, .8, c), one("fist on the grip, from the front", 5, 8, .8, c)], 4, "Dragonbane Templar, proposal: details", FOOT)
if quick: row(f, f.name, FOOT).save(os.path.join(quick, "look.png")); details().save(os.path.join(quick, "details.png"))
else:
    a, b = row(old, old.name, "No cubes, no weapon of their own. Same camera and scale below."), row(f, f.name, FOOT); o = P.Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); o.save(os.path.join(HERE, "..", "look_before_after.png")); details().save(os.path.join(HERE, "..", "look_details.png"))
