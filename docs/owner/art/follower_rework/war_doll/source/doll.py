"""The shared tool plus three things it leaves out: the turning group of a weapon (layer 3 and up, here the halberd's halo) glows in the game too (WeaponRenderer), so its glow is added here;
a slim arm's hand is half a pixel further out (PlayerModel.translateToHand); and follower(), which builds her in a stride or without the parts an ability has taken off her."""
import json, os, sys, tempfile
H = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(H, "..", "..", "_tool")); import preview as p
import numpy as np
_mesh = p.Follower.mesh
def mesh(self, path, tex, glow, length, grip, place, hand):
    n = len(self.parts); _mesh(self, path, tex, glow, length, grip, lambda q: place(q) - (.5 / 16, 0, 0), hand); layers = [int(l.split()[1]) for l in open(path) if l[:2] in ("q ", "qn")]
    self.weapon_parts = len(self.parts) - n
    if glow is None: return
    for l, part in zip(layers, self.parts[n:]):
        if l >= 3: self.parts.append((part[0], part[1], part[2], np.asarray(glow, float), "add")); self.weapon_parts += 1
p.Follower.mesh = mesh

def follower(run=0., skip=()):
    """-> (follower, folder with its geo files). run = stride in degrees, skip = "wings" / "halo" (build_look.parts)"""
    import build_look as b
    tmp = tempfile.mkdtemp(); real, b.OUT = b.OUT, tmp; b.parts(run, skip); b.armour(run); b.OUT = real; s = json.load(open(os.path.join(H, "look_after.json"))); s["skin"] = os.path.join(H, s["skin"])
    for q in s["pieces"]: q.update({k: os.path.join(tmp, os.path.basename(v)) for k, v in q.items()})
    for w in s["weapons"]: w.update({k: os.path.join(H, w[k]) for k in ("mesh", "tex", "glow")})
    path = os.path.join(tmp, "f.json"); json.dump(s, open(path, "w")); return p.Follower(path), tmp
if __name__ == "__main__": p.look(sys.argv[1]).save(sys.argv[2])      # python3 -B doll.py look_after.json out.png
