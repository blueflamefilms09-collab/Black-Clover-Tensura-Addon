"""Close pictures of the small parts: face with crack and cheeks, receiver, reactor core, wing joint, halo, tails.   python3 -B closeups.py ../renders/closeups.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H
f = p.Follower(os.path.join(H, "look_after.json")); tiles = []
for label, yaw, pitch, w, mid in (("face", -12, 3, .8, (0, 1.76, .2)), ("receiver on her left ear", -72, 8, 1., (.3, 1.85, 0)), ("reactor core and star of the tabard", -20, 10, 1.3, (0, .95, .2)), ("wing joints, from behind", 160, 10, 1.5, (.3, 1.4, -.3)), ("halo of eight blades", 180, 5, 1.5, (0, 2.15, -.4)), ("tails, from her left", -100, 8, 1.5, (0, .65, -.2))):
    v = p.View(520, 470, yaw, pitch, w, mid); f.draw(v, {"arm_r": [10, 14, 0]} if "tails" in label else None); tiles.append((label, v.image()))
p.sheet(tiles, 3, "War-Doll Seraph (proposal): close-ups", "Skin and cubes script-made with skin_kit.py, not Blender or Blockbench.").save(sys.argv[1])
