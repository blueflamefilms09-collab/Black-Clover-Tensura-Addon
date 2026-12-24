"""Close views of the proposal (offline render): head and hat, chest, cloak, plus limbs swung 45 degrees and the idle groups at two moments. python3 -B details.py -> ../look_details.png"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as p
os.chdir(HERE); f = p.Follower("after.json"); bare = json.load(open("after.json")); tiles = []
def shot(label, yaw, pitch, across, y, pose=None, x=0): v = p.View(480, 480, yaw, pitch, across, (x, y, 0)); f.draw(v, pose); tiles.append((label, v.image()))
low = {"arm_r": [18, 4, 0], "arm_l": [0, 4, 0]}
shot("face, hat and ring", -28, 8, 1.85, 2.12, low); shot("from the front, arms down", 0, 4, 2.95, 1.5, low); shot("from behind on her left", -145, 12, 2.95, 1.5, low)
shot("hat from above", 40, 48, 2.0, 2.15, low); shot("arms and legs swung 45 degrees", -40, 6, 2.95, 1.5, {"arm_r": [45, 6, 0], "arm_l": [-45, 6, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}); shot("arms lifted (casting)", 25, 6, 2.9, 1.5, {"arm_r": [150, 10, 0], "arm_l": [80, 25, 0]})
p.sheet(tiles, 3, "Sovereign of Hollow Stars, proposal: details", f"{f.cubes} cubes on top of the skin.").save("../look_details.png")
