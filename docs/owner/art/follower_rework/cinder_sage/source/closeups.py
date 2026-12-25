"""Closer offline renders with the shared preview tool: the head, the walk check (arms and legs at 45 degrees) and the staff. Run: python3 -B closeups.py"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
spec = os.path.join(HERE, "after.json"); f = P.Follower(spec); tiles = []; T = "OFFLINE RENDER"
def shot(label, yaw, pitch, across, center, pose=None, hide=False):
    v = P.View(480, 480, yaw, pitch, across, center); parts = f.parts
    if hide: f.parts = [q for q in parts if q[0] in hide]
    f.draw(v, pose); f.parts = parts; tiles.append((label, v.image()))
W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [-45, 0, 0], "arm_l": [45, 0, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
shot("head", 0, 3, 1.15, (0, 1.55, 0), hide=("head", "body")); shot("head, his left", -40, 8, 1.3, (0, 1.6, 0), hide=("head", "body")); shot("head, behind", 150, 12, 1.5, (0, 1.5, 0), hide=("head", "body")); shot("the ember in the crook", 20, 8, 1.3, (-.5, 2.1, .6))
shot("walk, one way", -40, 10, 3.1, (0, 1.25, 0), W); shot("walk, other way", 40, 10, 3.1, (0, 1.25, 0), X); shot("behind, three-quarter", 145, 12, 2.9, (0, 1.25, 0)); shot("casting hand up", -35, 8, 2.9, (0, 1.25, 0), {"arm_l": [85, 15, 0]})
P.sheet(tiles, 4, "Cinder Sage AFTER (proposal): close views and the 45 degree walk check", "Skin and pieces script-made, staff made in Blender.").save(os.path.join(HERE, "..", "look_after_details.png"))
