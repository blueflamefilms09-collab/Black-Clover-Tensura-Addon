"""War-Doll Seraph and Dawnbreaker Knight as flat black shapes, same scale, without weapons and with them.   python3 -B silhouette_sheet.py ../renders/silhouette_check.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H
import numpy as np
from PIL import Image
tiles = []
for name, path in (("War-Doll Seraph", "look_after.json"), ("Dawnbreaker Knight", "../../dawnbreaker/after.json")):
    f = p.Follower(os.path.join(H, path))
    for label, yaw, pitch, bare in (("front", 0, 5, 1), ("three-quarter", -35, 12, 0), ("back", 180, 5, 1)):
        parts = f.parts; f.parts = parts[:len(parts) - f.weapon_parts] if bare else parts; v = p.View(420, 420, yaw, pitch, 3.5, (0, 1.4, 0)); f.draw(v); f.parts = parts
        im = np.full((*v.z.shape, 3), 214, "uint8"); im[np.isfinite(v.z)] = 0; tiles.append((f"{name}, {label}" + (", without weapon" if bare else ""), Image.fromarray(im).resize((420, 420), Image.LANCZOS)))
p.sheet(tiles, 3, "Outline check: the two winged followers as black shapes", "Both are proposals.").save(sys.argv[1])
