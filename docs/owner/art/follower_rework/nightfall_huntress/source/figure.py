"""The follower with the bow, for every sheet here. The bow is put into the fist with the same sums as tools/followers/bake_looks.py (Look.bow), the drawn pose comes from _archers/archer.py, as for the other archers."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [os.path.join(HERE, "..", "..", "_tool"), os.path.join(HERE, "..", "..", "_archers")]
import json
import numpy as np
import preview as P, archer as A
from PIL import Image
V = P.V; SPEC = os.path.join(HERE, "after.json"); BOW = json.load(open(SPEC))["bow"]; MESH = os.path.join(HERE, BOW["mesh"])
A.CARDS["nightfall_huntress"] = ("source/after.json", True, 0, 7.6, 1.4, (0xFFFFE49A, 0xFFD3B264, 0xFFFFFAE4))      # cant 0: they aim with an upright bow
def mesh(stage=""):
    ys = [float(x) for v in map(str.split, open(MESH + ".txt")) if v and v[0] == "q" and v[1] in "01" for x in v[3:22:5]]; k = BOW["length"] / (max(ys) - min(ys)); tex, glow = (np.asarray(Image.open(MESH + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); out = []
    for v in map(str.split, open(MESH + stage + ".txt")):
        if v and v[0] == "glow": hi = float(v[4])
        if v and v[0] == "q": q = V([float(x) for x in v[2:22]]).reshape(4, 5); im = glow * (1, 1, 1, hi) if v[1] == "2" else tex; out.append((q[:, :3] * k, q[:, 3:5] * im.shape[1] / 128, im, "add" if v[1] == "2" else "solid", V([float(x) for x in v[22:25]])))
    return out
class Archer(P.Follower):
    def hold(self, stage, arm, W):
        """W = where the bow's +x, +y, +z point in the space of the body while the arm stands in the pose `arm`"""
        M = P.turn(arm).T @ W; at = V(-5.5, 13, 0) / 16; self.bow = [("arm_r", p @ M.T + at, uv, im, mode, M @ n) for p, uv, im, mode, n in mesh(stage)]; self.weapon_quads = len(self.bow); return self
    def draw(self, view, pose=None, bow=True):
        keep = self.parts; R = P.turn({**self.pose, **(pose or {})}.get("arm_r", (0, 0, 0))); pv = V(-5, 22, 0) / 16
        self.parts = keep + [q[:5] for q in self.bow if bow and (q[4] != "add" or (R @ q[5]) @ (view.eye - (R @ (q[1].mean(0) - pv) + pv)) > 0)]; super().draw(view, pose); self.parts = keep
def rest(): f = Archer(SPEC); return f.hold("", f.pose["arm_r"], A.frame(BOW["away"], BOW["up"]))
def drawn(stage="_full"):
    a = A.Archer("nightfall_huntress"); q = a.aim_(1.); limbs, extra = a.show(q, 1.); f = Archer(SPEC); f.pose = limbs; f.yaw = extra["root"][1]; return f.hold(stage, limbs["arm_r"], q["W"])
def bare(stage, w, h, yaw, pitch, across, c=(0, 0, 0)):
    """the bow alone, upright, lit like the follower"""
    v = P.View(w, h, yaw, pitch, across, c)
    for p, uv, im, mode, n in sorted(mesh(stage), key=lambda q: q[3] == "add"):
        if mode == "solid": v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, uv, im, 1., "add")
    return v.image()
def tile(f, w, h, yaw, pitch, across, c, pose=None, **k): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose, **k); return v.image()
