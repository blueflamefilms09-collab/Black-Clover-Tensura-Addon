"""Every sheet of the Gale Lancer (offline renders, NOT the game). The shared tool ../_tool/preview.py is imported, not changed.
  python3 -B source/sheets.py look|details|swing|before|effect_<name> [outdir]
Added to the tool here: the spear's grip point is read from the mesh (gripxyz) and lands in the middle of the slim fist; a wrist angle, an empty hand and a whole-body move per moment (pose keys "wrist", "empty", "root")."""
import importlib.util, json, os, sys
D = os.path.dirname(os.path.abspath(__file__)); R = os.path.join(D, "..", "renders"); sys.dont_write_bytecode = True
_s = importlib.util.spec_from_file_location("preview", os.path.join(D, "..", "..", "_tool", "preview.py")); pv = importlib.util.module_from_spec(_s); _s.loader.exec_module(pv)
import numpy as np, math
from PIL import Image
V = pv.V
HOLD = 100                                                                    # angle of the shaft to the arm, from the item's shipped display values (rotation 0,-90,55 + place angle 45): the shaft stands across the arm, tip 10 degrees below square
FIST = V(-5.5 / 16, (22 - 8.6) / 16, 0)                                       # middle of a slim right fist, arm hanging

class Lancer(pv.Follower):
    def mesh(self, path, tex, glow, length, grip, place, hand):
        rows = [l.split() for l in open(path)]; g = next(V([float(x) for x in r[1:4]]) for r in rows if r and r[0] == "gripxyz")
        self.weapon, self.weapon_quads = [], 0; t, gl = np.asarray(tex, float), np.asarray(glow, float); Q = []
        for v in rows:
            if v and v[0] in ("q", "qn"): n = 5 if v[0] == "q" else 8; Q.append((int(v[1]), V([float(x) for x in v[2:2 + 4 * n]]).reshape(4, n)[:, :5]))
        ys = np.concatenate([q[:, 1] for l, q in Q if l < 2]); k = length / (ys.max() - ys.min()); self.weapon_quads = len(Q)
        for l, q in Q: im = gl if l >= 2 else t; self.weapon.append(((q[:, :3] - g) * k, q[:, 3:5] * im.shape[1] / 128, im, "add" if l >= 2 else "solid"))
    def draw(self, view, pose=None):
        pose = {**self.pose, **(pose or {})}; keep = list(self.parts); a = math.radians(pose.get("wrist", HOLD)); tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); M = np.stack([-edge, tip, np.cross(-edge, tip)], 1)
        if hasattr(self, "weapon") and not pose.get("empty"): self.parts = keep + [("arm_r", p @ M.T + FIST, uv, im, mode) for p, uv, im, mode in self.weapon]
        lift, fwd, lean, yaw = pose.get("root", (0, 0, 0, 0)); B, moved = pv.turn([-lean, 0, yaw]), []
        for name, pts, uv, tex, mode in self.parts:                          # limbs first, then the whole body, so a lunge or a rider needs no second skeleton
            r = list(pose.get(name, (0, 0, 0)))
            if name.endswith("_l"): r[1], r[2] = -r[1], -r[2]
            p0 = V(pv.PIVOT[name]) * (1, 1, -1) / 16; moved.append(("body", ((pts - p0) @ pv.turn(r).T + p0) @ B.T + (0, lift, fwd), uv, tex, mode))
        old, self.pose, self.parts = self.pose, {}, moved
        try: super().draw(view)
        finally: self.pose, self.parts = old, keep

AFTER = Lancer(os.path.join(D, "after.json"))
def shot(f, w, h, yaw, pitch, across, c, pose=None): v = pv.View(w, h, yaw, pitch, across, c); f.draw(v, pose); return v.image()
NOTE = lambda: f"{AFTER.cubes} cubes on top of the skin, spear {AFTER.weapon_quads} quads. "
FOUR = (("front", 0, 5), ("three-quarter", 35, 14), ("right side", 90, 5), ("back", 180, 5))

def four(f, title, foot, pose=None, views=FOUR): return pv.sheet([(n, shot(f, 390, 520, y, p, 2.55, (0, 1.1, 0), pose)) for n, y, p in views], 4, title, foot)
def details():
    o = AFTER; arm = pv.turn(o.pose["arm_r"]); p0 = V(pv.PIVOT["arm_r"]) * (1, 1, -1) / 16; h = arm @ (FIST - p0) + p0
    T = [("the whole spear, from his right", shot(o, 780, 520, 90, 5, 4.9, (0, 1.15, .75))), ("face", shot(o, 390, 520, 0, 0, .95, (0, 1.72, 0))), ("face, three-quarter", shot(o, 390, 520, 35, 8, 1.1, (0, 1.72, 0))),
         ("hand from the front", shot(o, 390, 520, 12, 4, .95, h)), ("hand from his right: the shaft runs through the fist", shot(o, 390, 520, 90, 4, .95, h)), ("hand from inside", shot(o, 390, 520, -62, 14, .95, h)), ("crown and ring from behind", shot(o, 390, 520, 150, 35, 1.5, (0, 1.75, 0)))]
    im = Image.new("RGB", (1560, 1040)); x = y = 0
    for n, t in T:
        if x >= 1560: x, y = 0, 520
        im.paste(t, (x, y)); pv.ImageDraw.Draw(im).text((x + 10, y + 8), n, (255, 255, 255), pv.font(15)); x += t.width
    return pv.sheet([("", im)], 1, "AFTER, close: Gale Lancer's face, grip and hair", NOTE() + "Hold angle and grip point = the item's own display values and the mesh's gripxyz.")
def swing():
    A = {"arm_r": [45, 0, 0], "arm_l": [-45, 0, 0], "leg_l": [45, 0, 0], "leg_r": [-45, 0, 0]}; B = {k: [-v[0], 0, 0] for k, v in A.items()}; ims = []
    for n, p in (("right arm and left leg forward", A), ("reversed", B)): ims += [(f"{n}: {q}", shot(AFTER, 390, 480, y, a, 2.75, (0, 1.05, 0), p)) for q, y, a in (("front", 0, 5), ("right", 90, 5), ("left", 270, 5), ("back", 160, 12))]
    return pv.sheet(ims, 4, "SWING TEST, 45 degrees both ways: Gale Lancer", NOTE())

def effect(name):
    e = pv.load(os.path.join(D, "..", "effects", name + ".py")); peak = max(pv.build(e, t, 6 * pv.unit((math.sin(a), .4, math.cos(a)))).count() for t in range(e.DURATION + 1) for a in (0, 1.6, 3.1, 4.7)); T = []
    per = lambda k, t, d: (lambda v: v[e.MOMENTS.index(t)] if isinstance(v, list) else v)(getattr(e, k, d))
    for n, scene in (("dusk", pv.DUSK), ("daylight", pv.DAY)):
        for t in e.MOMENTS:
            v = pv.View(520, 440, per("YAW", t, -30), per("PITCH", t, 12), per("SIZE", t, 5), per("CENTER", t, (0, 1.4, 0)), scene); AFTER.draw(v, e.pose(t)); m = pv.build(e, t, v.eye); m.draw(v); T.append((f"tick {t} of {e.DURATION}, {n}, {m.count()} quads", v.image()))
    return pv.sheet(T, 3, e.__doc__.strip().split("\n")[0], f"Peak {peak} quads, budget 300 (the wall is {pv.MAX_QUADS}).")

def before():
    """today's plates, with the x and z turn the mod's GachaBodyParts.build gives them (it differs from GeckoLib, DESIGN.md section 1)"""
    import tempfile
    q = json.load(open(os.path.join(D, "before.json"))); src = q["pieces"][0]["geo"]; g = json.load(open(os.path.join(pv.ASSETS, src[7:])))
    for b in g["minecraft:geometry"][0]["bones"]:
        for c in b.get("cubes", []):
            if "rotation" in c: x, y, z = c["rotation"]; c["rotation"] = [-x, y, -z]
    with tempfile.TemporaryDirectory() as t:
        q["pieces"][0]["geo"] = os.path.join(t, "today.geo.json"); json.dump(g, open(q["pieces"][0]["geo"], "w")); f = os.path.join(t, "before.json"); json.dump(q, open(f, "w")); b = pv.Follower(f)
    return four(b, "BEFORE: Gale Lancer today, plates turned the way the mod's own loader turns them", f"{b.cubes} cubes on top of the skin. Today he holds a vanilla iron sword (not drawn).")
def after(): return four(AFTER, AFTER.name, NOTE() + "The spear is held at the game's own angle; its tip leaves the frame (look_details shows it whole).")
def both(): a, b = before(), after(); o = Image.new("RGB", (a.width, a.height + b.height)); o.paste(a, (0, 0)); o.paste(b, (0, a.height)); return o
SHEETS = {"look": ("look_after", after), "details": ("look_details", details), "swing": ("look_swing_45", swing), "before": ("look_before", before), "both": ("look_before_after", both)}
if __name__ == "__main__":
    out = sys.argv[2] if len(sys.argv) > 2 else R
    n, f = SHEETS.get(sys.argv[1]) or (sys.argv[1], lambda: effect(sys.argv[1][7:])); p = os.path.join(out, n + ".png"); f().save(p); print("wrote", p)
