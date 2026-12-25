"""Close views of the proposal (offline render): head and hat, chest, cloak, plus limbs swung 45 degrees and the idle groups at two moments. python3 -B details.py -> ../look_details.png"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as p
os.chdir(HERE); f = p.Follower("after.json"); spec = json.load(open("after.json")); tiles = []
def shot(label, yaw, pitch, across, c, pose=None, who=f): v = p.View(480, 480, yaw, pitch, across, (0, c, 0) if not isinstance(c, tuple) else c); who.draw(v, pose); tiles.append((label, v.image()))
def variant(**k):
    """the same follower with one thing changed, through a json next to after.json that is deleted at once."""
    n = os.path.join(HERE, "_variant.json"); json.dump({**spec, **k}, open(n, "w"))
    try: return p.Follower(n)
    finally: os.remove(n)
low = {"arm_r": [18, 4, 0], "arm_l": [0, 4, 0]}; swung = {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; cast = {"arm_r": [150, 20, 0], "arm_l": [80, 25, 0]}
shot("face, hat and ring", -28, 8, 1.85, 2.12, low); shot("from the front, arms down", 0, 4, 2.95, 1.5, low); shot("from behind on her left", -145, 12, 2.95, 1.5, low)
shot("hat from above", 40, 48, 2.0, 2.15, low); shot("arms and legs swung 45 degrees", -40, 6, 2.95, 1.5, swung); shot("arms lifted (casting)", 25, 6, 2.9, 1.5, cast)
shot("arms lifted, from behind", 205, 10, 2.9, 1.5, cast); shot("the hollow in her chest", -20, 6, .8, (0, 1.12, .2), low); shot("veils, cloak and hair from her left", -100, 8, 2.6, 1.05, low)
p.sheet(tiles, 3, "Sovereign of Hollow Stars, proposal: details", f"{f.cubes} cubes on top of the skin.").save("../look_details.png")
# the fist on the staff: same mesh, length, tilt and grip point (0.12) as the shipped follower; the last two tiles take the hanging sleeve away so the shaft can be followed
tiles.clear(); geo = json.load(open("../model/hollow_star_armour.geo.json")); groups = json.load(open("../model/moving_groups.json"))["sleeve_right"]
for b in geo["minecraft:geometry"][0]["bones"]:
    if b["name"] == groups["bone"]: del b["cubes"][groups["cubes"][0]:groups["cubes"][1] + 1]
json.dump(geo, open("_open.geo.json", "w"))
try: bare = variant(pieces=[spec["pieces"][0], {**spec["pieces"][1], "geo": "_open.geo.json"}])
finally: os.remove("_open.geo.json")
fist = (-.42, 1.04, .46)
shot("right fist from the front", 0, 8, .95, fist); shot("right fist from her right side", 90, 4, .95, fist); shot("from below, into the sleeve", 40, -35, .95, fist)
shot("front, hanging sleeve hidden", 0, 8, .95, fist, who=bare); shot("side, hanging sleeve hidden", 90, 4, .95, fist, who=bare); shot("from below, hanging sleeve hidden", 40, -35, .95, fist, who=bare)
p.sheet(tiles, 3, "The staff in her right fist: unchanged staff, unchanged grip point (0.12 of its length above the foot)", "The lower row hides the hanging sleeve only to show the shaft.").save("../look_grip.png")
tiles.clear(); eyes = variant(skin="../model/option_eyes.png")
for who, l in ((f, "A: shipped skin, unchanged (the proposal)"), (eyes, "B: OPTION, 12 eye pixels changed, 2 fringe pixels opened")): shot(l, -14, 4, 1.05, 1.74, low, who); shot("the same, at sheet size", 0, 5, 3.4, 1.5, low, who)
p.sheet(tiles, 2, "Her eyes: A stays unless the owner picks B", "Option B is not in the other sheets.").save("../look_eyes_option.png")
