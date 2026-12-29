"""The follower for all sheets of this folder: the shared tool's Follower (_tool/preview.py, imported, not changed) plus four things it lacks: the bow hangs on its own `gripxyz` point, its glow is drawn as
strong as the brightest pulse of its `glow` line, a bow drawn at a given world place, and a nocked arrow (one of the four floating ones, taken out of the fan)."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_tool")); sys.dont_write_bytecode = True
import preview as P
import numpy as np
from PIL import Image
V, sr = P.V, P.sr
class Fletcher(P.Follower):
    def __init__(self, path, without=()): self.without = set(without); super().__init__(path)
    def geo(self, path, tex, glow):
        import json; bones = {b["name"] for b in json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]["bones"]}; keep = sr.geo_quads
        sr.geo_quads = lambda p, t, skip=(): [] if bones - set(skip) <= self.without else keep(p, t, skip)
        try: yield from super().geo(path, tex, glow)
        finally: sr.geo_quads = keep
    def mesh(self, path, tex, glow, length, grip, place, hand):
        rows = [l.split() for l in open(path)]; Q = [(int(v[1]), V([float(x) for x in v[2:22]]).reshape(4, 5)) for v in rows if v and v[0] == "q"]; peak = next(float(v[4]) for v in rows if v and v[0] == "glow")
        self.k = length / 67.33; t, g = np.asarray(tex, float), np.asarray(glow, float) * (1, 1, 1, peak); self.weapon_quads = len(Q)          # 67.33 = the rest bow's height: a drawn bow is shorter, not smaller
        for l, q in Q:
            pts = q[:, :3] * self.k; im = g if l == 2 else t
            n = np.cross(pts[1] - pts[0], pts[2] - pts[0]) + np.cross(pts[2] - pts[0], pts[3] - pts[0]); self.parts.append((hand, place(pts), q[:, 3:5] * im.shape[1] / 128, im, "add" if l == 2 else "solid", place(n) - place(V(0, 0, 0))))
    def draw(self, view, pose=None):
        """glow faces that look away are dropped, as the game does; the rest is the shared tool's drawing"""
        ps = {**self.pose, **(pose or {})}; keep = self.parts; out = []
        for q in keep:
            if len(q) == 6:
                name, pts, uv, im, mode, n = q
                if mode == "add":
                    R = P.turn(ps.get(name, (0, 0, 0))); pv = V(P.PIVOT[name]) * (1, 1, -1) / 16
                    if (R @ n) @ (view.eye - (R @ (pts.mean(0) - pv) + pv)) <= 0: continue
            out.append(q[:5])
        self.parts = out; super().draw(view, pose); self.parts = keep

def drawn():
    """bow arm straight out, the other hand at the string: the two hands decide the line of the shot, the bow stands on it"""
    f = Fletcher(os.path.join(HERE, "aim.json"), without=("float_arrow_3",)); ps = f.pose; pv = lambda n: V(P.PIVOT[n]) * (1, 1, -1) / 16
    R = P.turn(ps["arm_r"]); L = P.turn([ps["arm_l"][0], -ps["arm_l"][1], -ps["arm_l"][2]]); grip = pv("arm_r") + R @ V(0, -.55, 0); nock = pv("arm_l") + L @ V(.03, -.56, .13)
    d = P.unit(grip - nock); up = P.unit(V(0, 1, 0) - d * d[1]); M = np.stack([d, up, np.cross(d, up)], 1); old = [q for q in f.parts if len(q) == 6]; f.parts = [q for q in f.parts if len(q) == 5]
    a = np.radians(-95); tip, edge = V(0, np.cos(a), np.sin(a)), V(0, -np.sin(a), np.cos(a)); M0 = np.stack([-edge, tip, np.cross(-edge, tip)], 1); H0 = pv("arm_r") + (0, -.55, .02); T = R.T @ M @ M0.T; h = V(0, -.55, 0)
    for n, pts, uv, im, mode, nv in old: f.parts.append((n, (pts - H0) @ T.T + h + pv("arm_r"), uv, im, mode, T @ nv))
    f.yaw = float(np.arctan2(d[0], d[2]))                                          # which way the shot goes, for the effect sheets
    pull = np.linalg.norm(grip - nock) / f.k; print("hands are", round(pull, 1), "mesh units apart, the string of full draw stands at 31.7")
    g, tx, gl = (os.path.join(HERE, "look", "void_fletcher_parts" + e) for e in (".geo.json", ".png", "_glow.png")); import json; bones = {b["name"] for b in json.load(open(g))["minecraft:geometry"][0]["bones"]}
    deg, r = 84, .4; o = V(2, 19, 9.2); c, s = np.cos(np.radians(deg)), np.sin(np.radians(deg)); axis = V(s, c, 0) * (1, 1, -1); side = V(c, -s, 0); start = grip - d * 31.7 * f.k + up * 2.4 / 16                            # FAN[3] of make_look.py
    B = np.stack([axis, side, np.cross(axis, side)], 1); C = np.stack([d, up, np.cross(d, up)], 1); o2 = o * (1, 1, -1) / 16 + axis * r / 16
    for img, mode in ((tx, "solid"), (gl, "glow")):
        for p, U, W, _, tex, (u, v, w, h_) in sr.geo_quads(g, Image.open(img).convert("RGBA"), bones - {"float_arrow_3"}):
            if min(np.linalg.norm(U), np.linalg.norm(W)) < 1e-6: continue
            pts = (np.stack([p, p + U, p + U + W, p + W]) * (1, 1, -1) / 16 - o2) @ B @ C.T + start; f.parts.append(("still", pts, V([(u, v), (u + w, v), (u + w, v + h_), (u, v + h_)]), tex.astype(float), mode))
    return f
def vanilla():
    """vanilla's own bow pose (HumanoidModel BOW_AND_ARROW): right arm 90 / -5.7 degrees, left arm 90 / +28.6; bow in the item's own hold, full draw"""
    f = Fletcher(os.path.join(HERE, "aim.json")); f.pose = {"arm_r": [90, 0, 5.7], "arm_l": [90, 0, 28.6]}; return f
