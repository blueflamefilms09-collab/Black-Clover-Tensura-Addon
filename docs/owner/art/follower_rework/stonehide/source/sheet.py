"""The shared tool (../../_tool/preview.py) with two additions it lacks: a weapon key "offset" (blocks: out along the hand, up, in front of the fist), because a shield is strapped in front of the hand, and a pose sheet.
  sheet.py look a.json out.png | effect e.py out.png a.json | swing a.json out.png | pair before.png after.png out.png"""
import os, sys
sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool"))
import json, preview as P
real_init, real_mesh = P.Follower.__init__, P.Follower.mesh
def init(self, path): self.offsets = [w.get("offset", [0, 0, 0]) for w in json.load(open(path))["weapons"] if "mesh" in w] if "weapons" in json.load(open(path)) else []; self.total = 0; real_init(self, path); self.weapon_quads = self.total or None; self.weapon_quads or self.__dict__.pop("weapon_quads")
def mesh(self, path, tex, glow, length, grip, place, hand): o = P.V(self.offsets.pop(0)); real_mesh(self, path, tex, glow, length, grip, lambda p: place(p + o), hand); self.total += self.weapon_quads
P.Follower.__init__, P.Follower.mesh = init, mesh

def swing(spec):
    f = P.Follower(spec); tiles = []
    for name, k in (("right arm and left leg 45 forward", 1), ("the other way", -1)):
        for yaw in (30, 90, 150):
            v = P.View(390, 480, yaw, 10, 2.9, (0, 1.05, 0)); f.draw(v, {"arm_r": [45 * k, 4, 0], "arm_l": [-45 * k, 4, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}); tiles.append((name, v.image()))
    return P.sheet(tiles, 3, "Clipping test at 45 degree swings", "Walking pose of the game's player model, far end of the swing.")

if __name__ == "__main__":
    a = sys.argv[1:]
    if a[0] == "look": im = P.look(a[1])
    elif a[0] == "effect": im = P.effect(a[1], a[3])
    elif a[0] == "swing": im = swing(a[1])
    elif a[0] == "pair": x, y = P.Image.open(a[1]), P.Image.open(a[2]); im = P.Image.new("RGB", (x.width, x.height + y.height)); im.paste(x, (0, 0)); im.paste(y, (0, x.height))
    else: sys.exit(__doc__)
    im.save(a[3] if a[0] == "pair" else a[2]); print("wrote", a[-1])
