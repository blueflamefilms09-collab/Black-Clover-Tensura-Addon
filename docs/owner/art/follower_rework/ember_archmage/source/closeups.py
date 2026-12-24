"""Closer offline renders: head, bird, casting pose and the walk check (limbs at 45 degrees). Run: python3 -B closeups.py"""
from posed import *
f = Posed(); tiles = []
def shot(label, yaw, pitch, across, center, pose=None, staff=True, **k): v = P.View(480, 480, yaw, pitch, across, center); f.draw(v, pose, hide=() if staff else ("staff",), **k); tiles.append((label, v.image()))
W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [-45, 0, 0], "arm_l": [45, 0, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
shot("head, front", 0, 3, 1.5, (0, 1.95, 0), staff=False); shot("her left, and the fledgling", -40, 8, 2.4, (.45, 1.85, 0), staff=False); shot("her right side", 60, 8, 2.1, (0, 1.75, -.2), staff=False); shot("behind", 150, 12, 2.6, (0, 1.3, 0)); shot("train and back hair, side", 115, 6, 2.1, (0, 1.05, -.2), staff=False)
shot("walk, one way", -40, 10, 3.2, (0, 1.3, 0), W); shot("walk, other way", 40, 10, 3.2, (0, 1.3, 0), X); shot("walk, other way, from behind", 145, 10, 3.0, (0, 1.2, 0), X); shot("casting, both hands up", 20, 6, 3.6, (0, 1.6, 0), {"arm_l": [110, 35, 0], "arm_r": [70, 30, 0]}); shot("robe without the staff", 25, 8, 2.2, (0.1, .95, 0), staff=False)
P.sheet(tiles, 5, "Ember Archmage AFTER (proposal): close views and the 45 degree walk check", "Skin and pieces script-made, staff made in Blender by the weapon job (snapshot of emberwake_staff_v2, 20:35 UTC, stand-in fire).").save(os.path.join(HERE, "..", "look_after_details.png"))
