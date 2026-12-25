"""Close pictures of the parts that matter, drawn with the shared tool. Run: python3 -B closeups.py"""
import os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
f = P.Follower(os.path.join(HERE, "after.json")); tiles = []; walk = {"leg_r": [45, 0, 0], "leg_l": [-45, 0, 0], "arm_r": [-30, 4, 0], "arm_l": [45, 6, 0]}
for label, yaw, pitch, across, c, pose in (("face", 0, 2, 1.15, (0, 1.72, 0), None), ("star brooch, left shoulder", -40, 14, 1.3, (.2, 1.5, 0), None), ("sword in the hand", 60, 8, 1.6, (-.35, .95, .35), None),
        ("hair, throne swords, cape", 160, 10, 2.9, (0, 1.35, -.3), None), ("walking, legs and arms at 45 degrees", -30, 8, 2.9, (0, 1.35, 0), walk), ("from above", 30, 50, 2.9, (0, 1.4, 0), None),
        ("black outline from the front", 0, 4, 2.9, (0, 1.35, 0), None), ("side: air between hair and swords", 90, 2, 2.0, (0, 1.45, -.35), None), ("fur mantle and crown blades, right side", 65, 18, 1.4, (-.2, 1.6, 0), None)):
    v = P.View(520, 480, yaw, pitch, across, c); f.draw(v, pose); v.rgb[np.isfinite(v.z)] *= 0 if "outline" in label else 1; tiles.append((label, v.image()))
P.sheet(tiles, 3, "Crimson Sovereign AFTER (proposal): details", "Skin and pieces script-made, sword from weapons/aegis_regalia.").save(os.path.join(HERE, "..", "look_details.png"))
