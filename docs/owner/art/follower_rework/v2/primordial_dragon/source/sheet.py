"""Pictures of both versions with the shared tool (../../_tool/preview.py, not changed) plus the skin's own glow mask.  sheet.py one a.json out.png [yaw pitch across cx cy cz] | see make_sheets.py"""
import json, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool"))
import numpy as np, preview as P
from PIL import Image
class Dragon(P.Follower):
    def __init__(self, path):
        super().__init__(path); d = json.load(open(path)); at = lambda p: os.path.join(os.path.dirname(os.path.abspath(path)), p)
        if d.get("no_skin"): self.parts = self.parts[self.skin_parts:]
        if d.get("skin_glow"):
            for i, x in enumerate(P.sr.skin_quads(Image.open(at(d["skin_glow"])))): self.add(list(P.sr.PARTS)[i // 12], None, x)
    def geo(self, path, tex, glow):
        """as in the shared tool, but it also remembers which bone every face hangs on, so the bones can be moved (move below)"""
        if not hasattr(self, "skin_parts"): self.skin_parts, self.owner, self.bones = len(self.parts), {}, {}
        bones = {b["name"]: b for b in json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]["bones"]}; self.bones.update(bones); order = [(n, 0) for n in bones for _ in range(6 * len(bones[n].get("cubes", [])))]
        for (n, _), out in zip(order, super().geo(path, tex, glow)): self.now = n; yield out
        self.now = None
    def add(self, name, q, glow=None, place=None):
        k = len(self.parts); super().add(name, q, glow, place)
        if getattr(self, "now", None): self.owner.update({id(self.parts[i][1]): self.now for i in range(k, len(self.parts))})
    def mesh(self, path, tex, glow, length, grip, place, hand):
        """Firstfang lies under the palm, where the claws close, not inside the arm: 1.8 pixels lower than the shared tool puts a weapon"""
        super().mesh(path, tex, glow, length, grip, (lambda p: place(p) - np.array((0, 1.8 / 16, 0))) if hand.startswith("arm") else place, hand)
    def moved(self, turns):
        """turns = {bone: degrees about x, y, z of the model}; children go with their parents. Returns the parts in that pose"""
        F = np.array((1, 1, -1)) / 16; M = {}
        def mat(n):
            if n not in M:
                A = np.eye(4) if not self.bones[n].get("parent") in self.bones else mat(self.bones[n]["parent"])
                if any(turns.get(n, ())): R = P.sr.rot(turns[n]); pv = np.array(self.bones[n]["pivot"], float); T = np.eye(4); T[:3, :3] = R; T[:3, 3] = pv - R @ pv; A = A @ T
                M[n] = A
            return M[n]
        out = []
        for q in self.parts:
            n = self.owner.get(id(q[1]))
            if n: A = mat(n); q = (q[0], ((q[1] / F) @ A[:3, :3].T + A[:3, 3]) * F, *q[2:])
            out.append(q)
        return out
    def draw(self, view, pose=None, turns=None):
        keep = self.parts; self.parts = self.moved(turns) if turns else keep; super().draw(view, pose); self.parts = keep
def idle(t, beast=False):
    """the moving groups while the dragon stands still, t in ticks; 80 ticks and it starts again"""
    w = lambda T, late=0: np.sin(2 * np.pi * (t - late) / T); m = {"wing_r": (0, 7 * w(80), 4 * w(80)), "hand_r": (0, 9 * w(80, 10), 3 * w(80, 10)), "jaw": (4 * w(40), 0, 0)}
    for n in ("wing", "hand"): x, y, z = m[n + "_r"]; m[n + "_l"] = (x, -y, -z)
    for k in range(6): m[f"tail_{k + 1}"] = (1.5 * w(80, 6 * k), (3 + k) * w(80, 8 * k), 0)
    if beast: m.update({f"neck_{k + 1}": (2 * w(80, 6 * k), 1.5 * w(80, 12 * k), 0) for k in range(3)}); m["x_head"] = (-3 * w(80, 14), 0, 0)
    return m
P.Follower = Dragon
def shot(f, yaw, pitch, across, c, size=(390, 440), pose=None, turns=None): v = P.View(*size, yaw, pitch, across, c); f.draw(v, pose, turns); return v.image()
def row(f, views, size, pose=None): return [(n, shot(f, y, p, a, c, size, q[0] if q else pose)) for n, y, p, a, c, *q in views]
def held(sizes, length, name="", dusk=False):
    """the sword alone, as the game draws the mesh: straight up, from the flat, the edge and three-quarter"""
    f = Dragon(os.path.join(HERE, "a.json")); d = json.load(open(os.path.join(HERE, "a.json")))["weapons"][0]; f.parts = []; W = lambda k: os.path.normpath(os.path.join(HERE, d[k]))
    f.mesh(W("mesh"), Image.open(W("tex")).convert("RGBA"), Image.open(W("glow")).convert("RGBA"), length, 0., lambda p: p, "body"); f.pose = {}
    return [(n, shot(f, y, p, a, c, s)) for n, y, p, a, c, s in sizes]
if __name__ == "__main__":
    a = sys.argv[1:]; f = Dragon(a[1]); n = [float(x) for x in a[3:]]
    if n: im = shot(f, n[0], n[1], n[2], n[3:6], (900, 900))
    else: im = P.sheet(row(f, [(n, y, p, 4.3, (0, 1.35, .3)) for n, y, p in (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5), )], (480, 480)), 2, f.name, f"{f.cubes} cubes")
    im.save(a[2]); print("wrote", a[2])
