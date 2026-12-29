"""Ravenshot: all sheets (offline renders).  python3 -B sheets.py [out folder] [look|details|weapon ...]
The shared tool (_tool/preview.py) draws; this file hangs the bow into the fist exactly as tools/followers/bake_looks.py (Look.bow) will, and takes the drawn pose from _archers/archer.py. Both are imported, not changed."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; ART = os.path.abspath(os.path.join(HERE, "..", "..")); sys.path[:0] = [os.path.join(ART, "_tool"), os.path.join(ART, "_archers")]
import json
import numpy as np
from PIL import Image
import preview as P, archer as A
V = P.V; SPEC = json.load(open(os.path.join(HERE, "after.json"))); BOW = os.path.join(HERE, SPEC["bow"]["mesh"]); LENGTH = SPEC["bow"]["length"]; FIST = V(-5.5, 13, 0) / 16
A.CARDS["ravenshot"] = ("source/after.json", True, 0, 7.6, 1.4, (0xFFB478FF, 0xFF8A45E0, 0xFFF0DCFF))      # no lean: they aim with an upright bow
def mesh(stage=""):
    ys = [float(x) for l in open(BOW + ".txt") if l[:4] in ("q 0 ", "q 1 ") for x in l.split()[3:22:5]]; k = LENGTH / (max(ys) - min(ys)); rows = [l.split() for l in open(BOW + stage + ".txt")]; hi = next(float(v[4]) for v in rows if v and v[0] == "glow")
    tex, glow = (np.asarray(Image.open(BOW + e + ".png").convert("RGBA"), float) for e in ("", "_glow")); out = []
    for v in rows:
        if v and v[0] == "q": q = V([float(x) for x in v[2:22]]).reshape(4, 5); im = glow * (1, 1, 1, hi) if v[1] == "2" else tex; out.append((q[:, :3] * k, q[:, 3:5] * im.shape[1] / 128, im, "add" if v[1] == "2" else "solid", V([float(x) for x in v[22:25]])))
    return out
class Archer(P.Follower):
    root = 0.
    def hold(self, stage, W):
        """W = where the bow's +x (foe), +y (up) and +z go in the space of the body"""
        M = P.turn(self.pose["arm_r"]).T @ W; self.bow = [("arm_r", p @ M.T + FIST, uv, im, mode, M @ n) for p, uv, im, mode, n in mesh(stage)]; self.weapon_quads = len(self.bow); return self
    def draw(self, view, pose=None, bow=True):
        keep = self.parts; R = P.turn({**self.pose, **(pose or {})}.get("arm_r", (0, 0, 0))); pv = V(P.PIVOT["arm_r"]) * (1, 1, -1) / 16
        self.parts = keep + [q[:5] for q in self.bow if bow and (q[4] != "add" or (R @ q[5]) @ (view.eye - (R @ (q[1].mean(0) - pv) + pv)) > 0)]; super().draw(view, pose); self.parts = keep
def load(): f = Archer(os.path.join(HERE, "after.json")); f.parts = [p for p in f.parts if p[4] != "add" and p[2].max() * 0 == 0 and not (p[3].shape[0] == 256)]; return f        # without the "weapons" copy the shared tool hung in (its picture is 256 wide)
def rest(): f = load(); b = SPEC["bow"]; return f.hold("", A.frame(b["away"], b["up"]))
def drawn():
    f = load(); a = A.Archer("ravenshot"); q = a.aim_(1.); f.pose = {"arm_r": q["bow"], "arm_l": q["left"], "head": q["head"], "leg_r": q["legs"][0], "leg_l": q["legs"][1]}; f.root = q["turn"]; print("aim: turn %.0f, string hand misses the string by %.2f px" % (f.root, abs(a.aim(1.)["reach"] - a.arm - .5))); return f.hold("_full", q["W"])
def tile(f, w, h, yaw, pitch, across, c, pose=None, bow=True):
    r = np.radians(getattr(f, "root", 0.)); c = V(c); c = V(c[0] * np.cos(r) - c[2] * np.sin(r), c[1], c[0] * np.sin(r) + c[2] * np.cos(r)); v = P.View(w, h, yaw + np.degrees(r), pitch, across, c); f.draw(v, pose, bow) if isinstance(f, Archer) else f.draw(v, pose); return v.image()
def bare(stage, w, h, yaw, pitch, across, c=(0, 0, 0)):
    """the bow alone, standing upright, lit like the follower"""
    v = P.View(w, h, yaw, pitch, across, c)
    for p, uv, im, mode, n in sorted(mesh(stage), key=lambda q: q[3] == "add"):
        if mode == "solid": v.quad(p, uv, im, min(1, .4 + .6 * (max(0, n @ P.SKIN_SUNS[0]) + max(0, n @ P.SKIN_SUNS[1]))))
        elif n @ (v.eye - p.mean(0)) > 0: v.quad(p + n * .002, uv, im, 1., "add")
    return v.image()
VIEWS = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))
if __name__ == "__main__":
    a = sys.argv[1:]; OUT = a[0] if a else os.path.join(HERE, ".."); do = a[1:] or ("look", "details", "weapon"); new = rest(); low = {"arm_r": [0, 6, 0]}; made = "Skin, hair, feathers, raven and clothes script-made; the bow modelled in the Blender Python module."
    if "look" in do:
        now = P.Follower(os.path.join(HERE, "before.json")); C = (0, 1.2, 0)
        row = lambda f, foot: P.sheet([(l, tile(f, 520, 600, y, p, 2.45, C)) for l, y, p in VIEWS] + [("bow in the hand" if f is new else "hands", tile(f, 520, 600, 24, 6, 1.35, (-.3, 1.0, .1)))], 5, f.name, foot); r = [row(now, "No cubes, no bow of their own. Same camera and scale below."), row(new, f"{new.cubes} cubes on top of the skin (limit 65), bow {new.weapon_quads} quads (limit 1500).  " + made)]
        o = Image.new("RGB", (r[0].width, r[0].height * 2)); o.paste(r[0], (0, 0)); o.paste(r[1], (0, r[0].height)); o.save(os.path.join(OUT, "look_before_after.png"))
    if "details" in do:
        aim = drawn(); W = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {k: [-v[0], 0, 0] for k, v in W.items()}; T = lambda f, *a, **k: tile(f, 520, 520, *a, **k)
        P.sheet([("face", T(new, 0, 3, 1.0, (0, 1.68, 0), low, bow=False)), ("face, their right", T(new, 38, 8, 1.15, (0, 1.68, 0), low, bow=False)), ("face, their left, and the raven", T(new, -42, 8, 1.55, (.2, 1.82, 0), low, bow=False)),
                 ("back: the cloak of raven feathers", T(new, 180, 8, 2.5, (0, 1.22, 0), low, bow=False)), ("fist in the middle of the grip, front", T(new, 4, 4, 1.0, (-.5, .95, .3))), ("fist on the grip, their right", T(new, 74, 6, 1.0, (-.5, .95, .3))),
                 ("belts, gem, quiver at the hip", T(new, -40, 6, 1.3, (.1, .72, 0), low, bow=False)), ("drawn: upright bow, arrow on the middle line", T(aim, -90, 4, 2.6, (0, 1.25, .25))), ("drawn, from the front", T(aim, -28, 6, 2.6, (0, 1.25, .1))),
                 ("arms and legs at 45 degrees", T(new, -40, 8, 2.6, (0, 1.2, 0), W, bow=False)), ("45 degrees, other way", T(new, 40, 8, 2.6, (0, 1.2, 0), X, bow=False)), ("from above, their left", T(new, -125, 32, 2.6, (0, 1.2, 0), low, bow=False))], 3, "Ravenshot (proposal): close views", "The drawn pose comes from _archers/archer.py, the way the other archers shoot.").save(os.path.join(OUT, "look_details.png"))
    if "weapon" in do:
        B = [("side", bare("", 640, 860, 0, 0, 1.5)), ("three-quarter", bare("", 640, 860, 40, 8, 1.5)), ("from the front (the foe's view)", bare("", 640, 860, -90, 0, 1.5)), ("raven head, close", bare("", 640, 560, 14, 6, .55, (-.05, .78, 0))), ("full draw, arrow with raven feathers", bare("_pull3", 640, 560, 0, 0, 2.2)), ("in the hand", tile(new, 640, 560, 50, 6, 2.1, (-.2, 1.05, .2)))]
        o = Image.new("RGB", (1920, 860 + 560 + 66), (18, 20, 28)); d = P.ImageDraw.Draw(o); d.text((12, 8), "Twin Omen, Ravenshot's bow (proposal)", (255, 205, 90), P.font(18))
        for i, (l, im) in enumerate(B): x, y = i % 3 * 640, 34 + i // 3 * 860; o.paste(im, (x, y)); d.text((x + 10, y + 8), l, (255, 255, 255), P.font(15))
        d.text((12, o.height - 25), f"OFFLINE RENDER, not a picture from the game.  Modelled in the Blender Python module, colours painted by script. {len(mesh())} quads at rest, {len(mesh('_full'))} drawn (limit 1500), {LENGTH} blocks long in the hand.", (190, 196, 214), P.font(14)); o.save(os.path.join(OUT, "weapon.png"))
