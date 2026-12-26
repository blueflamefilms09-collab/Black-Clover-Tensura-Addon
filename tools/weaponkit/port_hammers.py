"""Puts the approved hammers (hammers.py) into the mod. Old looks are in classic_relic.
Thunderbolts and Starsplitter are left out: they have animated upgrade meshes and the owner has not said to drop those."""
import os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from hammers import *

if __name__ == "__main__":
    for f in (doom_hammer, vanguard_hammer, ignareths_forge_hammer):
        i = f.__name__; old = V.load(os.path.join(V.A, "weapon_meshes/classic_relic", i + ".txt"))
        grip = V.grip_of(old, "hammer"); y = old["quads"][1][..., 1]; y0, y1 = y.min(), y.max()
        with tempfile.TemporaryDirectory() as t:
            q, _ = export(f(), i, t, old, grip, (grip[1] - y0) / (y1 - y0) * 128, 128)
            text = open(os.path.join(t, i + ".txt")).read().replace("# PREVIEW, not in the mod: tools/weaponkit", "# made by tools/weaponkit/port_hammers.py")
            open(os.path.join(V.A, "weapon_meshes", i + ".txt"), "w").write(text)
            for n in ("", "_glow"): os.replace(os.path.join(t, i + n + ".png"), os.path.join(V.A, "textures/entity/weapon", i + n + ".png"))
        print(i, q)
