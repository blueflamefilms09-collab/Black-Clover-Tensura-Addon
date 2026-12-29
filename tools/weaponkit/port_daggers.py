"""Puts the approved daggers (daggers.py, and samples.py's Dagger of Betrayal) into the mod. The old look (the thickened mesh the game drew) is in classic_relic."""
import os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from daggers import *

R = os.path.join(V.A)
NEW = [disintegration_dagger, goblin_fang_dagger, rimefang_dagger, unicorn_dagger, the_dagger_of_many_daggers]

if __name__ == "__main__":
    for f in NEW + [dagger_of_betrayal]:
        i = f.__name__; old = V.load(os.path.join(R, "weapon_meshes/classic_relic", i + ".txt"))
        w = f(); w = w[0] if isinstance(w, tuple) else w
        with tempfile.TemporaryDirectory() as t:
            q, _ = export(w, i, t, old, V.grip_of(old, "dagger"), 21, 100)
            text = open(os.path.join(t, i + ".txt")).read().replace("# PREVIEW, not in the mod: tools/weaponkit", "# made by tools/weaponkit/port_daggers.py")
            open(os.path.join(R, "weapon_meshes", i + ".txt"), "w").write(text)
            for n in ("", "_glow"): os.replace(os.path.join(t, i + n + ".png"), os.path.join(R, "textures/entity/weapon", i + n + ".png"))
        print(i, q)
