"""The sheets of the look and the fist (offline renders):   python3 -B sheets.py [before_after | details | weapon]   -> ../look_before_after.png, ../look_details.png, ../weapon.png"""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
OUT, C, want = os.path.join(HERE, ".."), (0, 1.42, 0), sys.argv[1:] or ["before_after", "details", "weapon"]
new = P.Follower(os.path.join(HERE, "after.json")); new.long = round(P.json.load(open(os.path.join(HERE, "after.json")))["weapons"][0]["length"], 1)
def tile(f, w, h, yaw, pitch, across, c, pose=None, keep=None):
    v = P.View(w, h, yaw, pitch, across, c); all_ = f.parts; f.parts = [q for q in all_ if keep is None or keep(q)]; f.draw(v, pose); f.parts = all_; return v.image()
def save(im, name): im.save(os.path.join(OUT, name)); print(name, im.size)
fist = lambda q: q[0] == "arm_r" and q[3].shape[1] == 256
if "before_after" in want:
    old = P.Follower(os.path.join(HERE, "before.json")); V = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
    row = lambda f, foot: P.sheet([(l, tile(f, 520, 560, y, p, 3.1, C)) for l, y, p in V], 4, f.name, foot)
    a, b = row(old, "No cubes, no weapon of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (75 allowed), the giant fist {new.weapon_quads} quads (limit 1500).  Skin and pieces script-made; the fist modelled in the Blender Python module.")
    o = P.Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); save(o, "look_before_after.png")
if "details" in want:
    S = lambda *a, **k: tile(new, 520, 500, *a, **k); W = {"arm_r": [45, 18, 0], "arm_l": [-45, 20, 0], "leg_r": [-45, 4, 0], "leg_l": [45, 4, 0]}; X = {k: [-v[0], *v[1:]] for k, v in W.items()}
    save(P.sheet([("face: the V of fire under the brow", S(0, 3, 1.5, (0, 1.72, 0))), ("face, their left", S(-40, 10, 1.7, (0, 1.7, 0))), ("the heart, the belt, its chain", S(-6, 2, 1.5, (0, .95, 0))),
        ("the forearm runs into the fist: from the front", S(12, 6, 1.6, (-.62, .72, .1))), ("their right: band, broken chain", S(92, 4, 1.6, (-.62, .72, .1))), ("from inside, the thumb (arm and fist alone)", S(-75, 14, 1.6, (-.62, .8, .1), keep=lambda q: q[0] == "arm_r")),
        ("back: the wall of crystals", S(180, 12, 2.3, (0, 1.5, 0))), ("from above, their left", S(-140, 38, 3.0, C)), ("the fist raised to strike", S(24, 6, 3.3, (0, 1.3, 0), {"arm_r": [92, 14, 0], "arm_l": [-20, 22, 0]})),
        ("arms and legs at 45 degrees", S(-40, 8, 3.2, (0, 1.3, 0), W)), ("45 degrees, the other way", S(40, 8, 3.2, (0, 1.3, 0), X)), ("the other way, from behind", S(215, 8, 3.2, (0, 1.3, 0), X))], 3, "Obsidian Juggernaut (proposal): close views", "The hand is not gripping a tool: the fist itself is the weapon, the forearm goes into it."), "look_details.png")
if "weapon" in want:
    Z = {"arm_r": [0, 0, 0]}; T = [(l, tile(new, 640, 640, y, p, 1.75, (-.58, .62, 0), Z, fist)) for l, y, p in (("back of the hand (front)", 0, 4), ("outer side with the broken chain", 90, 4), ("three-quarter", 40, 16), ("palm side (behind)", 180, 4), ("inner side, the thumb", -90, 4), ("knuckles, from below", 20, -48))]
    save(P.sheet(T, 3, "Kilnfist, the Obsidian Juggernaut's maul of black glass (proposal)", f"Modelled in the Blender Python module, pixels painted by script.  {new.weapon_quads} quads (limit 1500), {new.long} blocks from elbow to knuckles, the hand 1 block wide."), "weapon.png")
