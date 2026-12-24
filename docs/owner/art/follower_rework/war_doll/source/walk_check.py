"""The 45 degree test of STANDARD.md section 4: arms and legs at both ends of a full stride. Counts limb cubes that really cut into wings or tails (separating axes, 0.3 unit tolerance).
python3 -B walk_check.py ../renders/walk_check.png"""
import json, os, sys, tempfile
import numpy as np
H = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path[:0] = [H, os.path.join(H, "..", "..", "_tool")]; import build_look as b, preview as p
real, tmp = os.path.abspath(b.OUT), tempfile.mkdtemp(); b.OUT = tmp; b.parts(1.); b.armour(1.)
spec = json.load(open(os.path.join(H, "look_after.json"))); spec["skin"] = os.path.join(real, "war_doll.png")
for q in spec["pieces"]:
    for k in q: q[k] = os.path.join(tmp, os.path.basename(q[k]))
for k in ("mesh", "tex", "glow"): spec["weapons"][0][k] = os.path.join(H, spec["weapons"][0][k])
json.dump(spec, open(os.path.join(tmp, "f.json"), "w")); f, tiles = p.Follower(os.path.join(tmp, "f.json")), []

def corners(o, s, inf=0): return np.array([[o[i] + (s[i] + inf if g >> i & 1 else -inf) for i in range(3)] for g in range(8)], float)
def cubes(path, bones):
    for n in json.load(open(path))["minecraft:geometry"][0]["bones"]:
        for c in n.get("cubes", []) if n["name"] in bones else []:
            q = corners(c["origin"], c["size"], c.get("inflate", 0)); yield (q - c["pivot"]) @ p.sr.rot(c["rotation"]).T + c["pivot"] if c.get("rotation") else q
def cut(a, c, eps=.3):
    e = lambda q: [p.unit(q[1] - q[0]), p.unit(q[2] - q[0]), p.unit(q[4] - q[0])]; A, C = e(a), e(c)
    for n in A + C + [np.cross(i, j) for i in A for j in C]:
        if np.linalg.norm(n) > 1e-3: n = p.unit(n); x, y = a @ n, c @ n; \
            gap = min(x.max(), y.max()) - max(x.min(), y.min())
        else: continue
        if gap < eps: return False
    return True
def hits(run_dir, deg):
    wings = [q for q in cubes(os.path.join(run_dir, "war_doll_parts.geo.json"), ("x_body",))]; tails = [q for q in cubes(os.path.join(run_dir, "war_doll_armour.geo.json"), ("armorBody",))][2:4]; n = 0
    for part, o, s, pv in (("arm", (-7, 12, -2), (3, 12, 4), (-5, 22, 0)), ("leg", (-4, 0, -2), (4, 12, 4), (-1.9, 12, 0))):
        a = np.radians(deg); R = np.array([[1, 0, 0], [0, np.cos(a), -np.sin(a)], [0, np.sin(a), np.cos(a)]])         # back = +z here
        q = (corners(o, s) - pv) @ R + pv; q = q if (q[0] - q[2])[2] > 0 else (corners(o, s) - pv) @ R.T + pv; n += sum(cut(q, w) for w in (wings + tails))
    return n
for deg in (20, 30, 45): print(f"limbs {deg} degrees back: standing wings/tails {hits(real, deg)} cuts, folded {hits(tmp, deg)} cuts")
for k in (1, -1):
    pose = {"arm_r": [45 * k, 0, 0], "arm_l": [-45 * k, 0, 0], "leg_r": [-45 * k, 0, 0], "leg_l": [45 * k, 0, 0]}
    for yaw in (40, 215): v = p.View(480, 520, yaw, 12, 3.4, (0, 1.1, 0)); f.draw(v, pose); tiles.append((f"right arm {45 * k:+} degrees, {'front' if yaw < 90 else 'back'}", v.image()))
p.sheet(tiles, 4, "War-Doll Seraph (proposal): full stride, lower wings and tails folded back", "In the game this needs the two moving groups named in DESIGN.md.").save(sys.argv[1])
