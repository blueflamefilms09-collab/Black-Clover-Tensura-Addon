"""Closer offline renders with the shared preview tool: head, bird, casting pose and the walk check (limbs at 45 degrees). Run: python3 -B closeups.py [out.png]"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
f = P.Follower(os.path.join(HERE, "after.json")); tiles = []
def shot(label, yaw, pitch, across, center, pose=None, staff=True):
    v = P.View(480, 480, yaw, pitch, across, center); parts = f.parts
    if not staff: f.parts = [q for q in parts if not (q[0] == "arm_r" and q[4] != "glow" and q[3].shape[0] == 256)]
    f.draw(v, pose); f.parts = parts; tiles.append((label, v.image()))
W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [-45, 0, 0], "arm_l": [45, 0, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
shot("head, front", 0, 3, 1.5, (0, 1.75, 0), staff=False); shot("her left, and the fledgling", -40, 8, 2.1, (.3, 1.7, 0), staff=False); shot("her right side", 60, 8, 2.1, (0, 1.75, -.2), staff=False); shot("behind", 150, 12, 2.9, (0, 1.3, 0))
shot("walk, one way", -40, 10, 3.2, (0, 1.3, 0), W); shot("walk, other way", 40, 10, 3.2, (0, 1.3, 0), X); shot("casting, both hands up", 20, 6, 3.6, (0, 1.6, 0), {"arm_l": [110, 35, 0], "arm_r": [70, 30, 0]}); shot("robe without the staff", 25, 8, 2.2, (0, .95, 0), staff=False)
P.sheet(tiles, 4, "Ember Archmage AFTER (proposal): close views and the 45 degree walk check", "Skin and pieces script-made, staff made in Blender (weapons/emberwake_staff_v2).").save(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", "look_after_details.png"))
