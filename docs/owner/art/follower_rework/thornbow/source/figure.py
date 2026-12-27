"""The follower with the bow as the mod's baker (tools/followers/bake_looks.py, bow()) hangs it: the "bow" line of after.json, middle of the grip in the middle of the fist. Aiming poses come from ../../_archers/archer.py. Both are read, not changed."""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; ART = os.path.join(HERE, "..", ".."); sys.path[:0] = [os.path.join(ART, "_tool"), os.path.join(ART, "_archers")]
import preview as P, archer as A
import numpy as np
from PIL import Image
V = P.V; SPEC = os.path.join(HERE, "after.json"); spec = json.load(open(SPEC)); BOW = os.path.join(HERE, spec["bow"]["mesh"]); A.CARDS["thornbow"] = ("source/after.json", spec["slim"], 0, 7.0, 1.6, (0xFF9CCBFF, 0xFF5A9BE8, 0xFFFFFFFF))
def mesh(stage=""):
    rows = [l.split() for l in open(BOW + stage + ".txt")]; tex, glow = (np.asarray(Image.open(BOW + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); hi = next((float(v[3]) for v in rows if v and v[0] == "glow"), .25); out = []
    for v in rows:
        if v and v[0] == "q": q = V([float(x) for x in v[2:22]]).reshape(4, 5); im = glow * (1, 1, 1, hi) if v[1] == "2" else tex; out.append((q[:, :3], q[:, 3:5] * im.shape[1] / 128, im, "add" if v[1] == "2" else "solid", V([float(x) for x in v[22:25]])))
    return out
ys = np.concatenate([q[0][:, 1] for q in mesh() if q[3] == "solid"]); K = spec["bow"]["length"] / (ys.max() - ys.min())
class Archer(P.Follower):
    def __init__(self, path=SPEC): super().__init__(path); self.hold()
    def hold(self, stage="", W=None):
        """W = where the bow's +x (foe), +y and +z go in the space of the body while the arm is posed"""
        b = spec["bow"]; W = A.frame(b["away"], b["up"]) if W is None else W; M = P.turn(self.pose["arm_r"]).T @ W; at = V(-5.5 if spec["slim"] else -6, 13, 0) / 16; qs = mesh(stage); self.weapon_quads = len(qs)
        self.bow = [("arm_r", p * K @ M.T + at, uv, im, mode, M @ n) for p, uv, im, mode, n in qs]; return self
    def draw(self, view, pose=None, bow=True):
        ps = {**self.pose, **(pose or {})}; keep = self.parts; R = P.turn(ps["arm_r"]); pv = V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16
        self.parts = keep + [q[:5] for q in self.bow if bow and (q[4] != "add" or (R @ q[5]) @ (view.eye - (R @ (q[1].mean(0) - pv) + pv)) > 0)]; super().draw(view, pose); self.parts = keep
def drawn(f=1., stage="_full"):
    """side on, the string hand on the string, the arrow through the middle of the bow, the bow upright; yaw = how far the whole follower is turned"""
    q = A.Archer("thornbow"); s = q.aim_(f); a = Archer(); a.pose = {"arm_r": list(s["bow"]), "arm_l": list(s["left"]), "leg_r": list(s["legs"][0]), "leg_l": list(s["legs"][1]), "head": list(s["head"])}; a.yaw = s["turn"]; return a.hold(stage, s["W"])
def tile(f, w, h, yaw, pitch, across, c, pose=None, bow=True): v = P.View(w, h, yaw, pitch, across, c); f.draw(v, pose, bow) if isinstance(f, Archer) else f.draw(v, pose); return v.image()
def bare(stage, w, h, yaw, pitch, across, c=(0, 0, 0)):
    """the bow alone, upright, lit like the follower"""
    v = P.View(w, h, yaw, pitch, across, c)
    for p, uv, im, mode, n in sorted(mesh(stage), key=lambda q: q[3] == "add"):
        if mode == "solid": v.quad(p * K, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0) * K) > 0: v.quad(p * K + n * .002, uv, im, 1., "add")
    return v.image()
