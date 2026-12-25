"""Closer offline renders with the shared preview tool: head, back, walk check at 45 degrees, bow drawn.  python3 -B closeups.py"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_tool")); import preview as P
rest, aim, tiles = P.Follower(os.path.join(HERE, "after.json")), P.Follower(os.path.join(HERE, "aim.json")), []
def shot(label, yaw, pitch, across, center, pose=None, f=rest, only=None):
    v = P.View(480, 480, yaw, pitch, across, center); keep = f.parts
    if only: f.parts = [q for q in keep if q[0] in only]
    f.draw(v, pose); f.parts = keep; tiles.append((label, v.image()))
W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}
shot("head", 0, 3, 1.3, (0, 1.6, 0), only=("head", "body")); shot("head, her left", -40, 6, 1.4, (0, 1.6, 0), only=("head", "body")); shot("back, quiver and arrows", 165, 10, 2.5, (.2, 1.4, 0)); shot("bow drawn", 62, 8, 2.9, (0, 1.2, .3), f=aim)
shot("walk, one way", -40, 10, 3.1, (0, 1.2, 0), W); shot("walk, other way", 40, 10, 3.1, (0, 1.2, 0), X); shot("behind, her right", -150, 12, 2.9, (0, 1.2, 0)); shot("bow drawn, front", 20, 8, 2.9, (0, 1.2, .3), f=aim)
P.sheet(tiles, 4, "Void Fletcher AFTER (proposal): close views, 45 degree walk check, bow drawn", "Skin and pieces script-made; bow scripted in the Blender Python module.").save(os.path.join(HERE, "after_details.png"))
