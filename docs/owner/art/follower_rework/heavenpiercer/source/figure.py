"""The follower with the bow, for every sheet here: the shared tool's Follower (_tool/preview.py, imported, not changed) with the bow hung on its own grip point, glow at the strength of its `glow` line,
and a drawn pose in which the two hands decide the line of the shot."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import preview as P
import numpy as np
from PIL import Image
V = P.V; LENGTH = 1.65                                      # blocks from tip to tip at rest, in the hand
BOW = os.path.join(HERE, "..", "weapon", "heavenpiercer_bow")
def mesh(stage=""):
    rows = [l.split() for l in open(BOW + stage + ".txt")]; ys = [float(x) for v in ([l.split() for l in open(BOW + ".txt")]) if v and v[0] == "q" and v[1] == "0" for x in v[3:22:5]]; k = LENGTH / (max(ys) - min(ys))
    tex, glow = (np.asarray(Image.open(BOW + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); hi = next(float(v[4]) for v in rows if v and v[0] == "glow"); out = []
    for v in rows:
        if v and v[0] == "q": q = V([float(x) for x in v[2:22]]).reshape(4, 5); im = glow * (1, 1, 1, hi) if v[1] == "2" else tex; out.append((q[:, :3] * k, q[:, 3:5] * im.shape[1] / 128, im, "add" if v[1] == "2" else "solid", V([float(x) for x in v[22:25]])))
    return out, k
class Archer(P.Follower):
    def hold(self, stage, M, H):
        """M = columns: where the bow's +x (foe), +y (up) and +z go, in the frame of the hanging right arm; H = its grip point"""
        qs, self.k = mesh(stage); self.weapon_quads = len(qs); self.bow = [("arm_r", p @ M.T + H, uv, im, mode, M @ n) for p, uv, im, mode, n in qs]; return self
    def draw(self, view, pose=None, bow=True):
        ps = {**self.pose, **(pose or {})}; keep = self.parts; R = P.turn(ps.get("arm_r", (0, 0, 0))); pv = V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16
        self.parts = keep + [q[:5] for q in getattr(self, "bow", ()) if bow and (q[4] != "add" or (R @ q[5]) @ (view.eye - (R @ (q[1].mean(0) - pv) + pv)) > 0)]; super().draw(view, pose); self.parts = keep
GRIP = V(-5, 22, 0) / 16 + (-.0625, -.56, 0)
def frame(tilt, roll):
    """the item's own hold: the bow lies across the end of the arm, string towards the forearm side; roll = about its long axis"""
    a, c = np.radians(tilt), np.radians(roll); tip, edge = V(0, np.cos(a), np.sin(a)), V(0, -np.sin(a), np.cos(a)); M = np.stack([-edge, tip, np.cross(-edge, tip)], 1); return M @ V([[np.cos(c), 0, -np.sin(c)], [0, 1, 0], [np.sin(c), 0, np.cos(c)]])
def rest(): return Archer(os.path.join(HERE, "after.json")).hold("", frame(-90, 88), GRIP)
REST = 9.3                                                  # make_bow.py: height of the arrow over the middle of the grip
AIM = {"arm_r": [0, 80, 12], "arm_l": [84, 0, 64], "head": [0, 0, -40], "leg_r": [10, 10, 0], "leg_l": [-12, 8, 0]}
def drawn(stage="_pull3"):
    f = Archer(os.path.join(HERE, "after.json")); f.pose = dict(AIM); pv = lambda n: V(P.PIVOT[n]) * (1, 1, -1) / 16; R, L = P.turn(AIM["arm_r"]), P.turn([AIM["arm_l"][0], -AIM["arm_l"][1], -AIM["arm_l"][2]])
    grip, nock = pv("arm_r") + R @ (GRIP - pv("arm_r")), pv("arm_l") + L @ V(.03, -.58, .13); rest_h = REST * mesh(stage)[1]; d = P.unit(grip - nock)
    for _ in range(30): up = P.unit(V(0, 1, 0) - d * d[1]); d = P.unit(grip + up * rest_h - nock)                       # the arrow lies on top of the fist, so the string hand is that much higher than the grip
    W = np.stack([d, up, np.cross(d, up)], 1); f.hold(stage, R.T @ W, GRIP); f.yaw = float(np.arctan2(d[0], d[2])); f.line = grip + up * rest_h, d; f.gap = np.linalg.norm(grip + up * rest_h - nock) / f.k; return f
