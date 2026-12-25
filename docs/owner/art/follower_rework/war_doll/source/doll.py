"""The shared tool plus one thing it leaves out: the turning group of a weapon (layer 3 and up, here the halberd's halo) glows in the game too (WeaponRenderer), so its glow is added here."""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(H, "..", "..", "_tool")); import preview as p
import numpy as np
_mesh = p.Follower.mesh
def mesh(self, path, tex, glow, *a):
    n = len(self.parts); _mesh(self, path, tex, glow, *a); layers = [int(l.split()[1]) for l in open(path) if l[:2] in ("q ", "qn")]
    if glow is None: return
    for l, part in zip(layers, self.parts[n:]):
        if l >= 3: self.parts.append((part[0], part[1], part[2], np.asarray(glow, float), "add"))
p.Follower.mesh = mesh
if __name__ == "__main__": p.look(sys.argv[1]).save(sys.argv[2])      # python3 -B doll.py look_after.json out.png
