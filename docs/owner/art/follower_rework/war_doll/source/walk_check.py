"""The stride test of STANDARD.md section 4 at 20, 30 and 45 degrees. Counts what really cuts: limbs, skirt halves and shoulder plates against wings, tails and tabard (separating axes, 0.3 unit tolerance),
and the halberd (points on its faces) against body, legs, skirt, wings and tails.   python3 -B walk_check.py ../renders/walk_check.png"""
import json, os, sys
import numpy as np
sys.dont_write_bytecode = True; from doll import p, H, follower
def corners(o, s, inf=0): return np.array([[o[i] + (s[i] + inf if g >> i & 1 else -inf) for i in range(3)] for g in range(8)], float)
def cubes(path, bone):
    for n in json.load(open(path))["minecraft:geometry"][0]["bones"]:
        for c in n.get("cubes", []) if n["name"] == bone else []:
            q = corners(c["origin"], c["size"], c.get("inflate", 0)); yield (q - c["pivot"]) @ p.sr.rot(c["rotation"]).T + c["pivot"] if c.get("rotation") else q
def axes(q): return [p.unit(q[1] - q[0]), p.unit(q[2] - q[0]), p.unit(q[4] - q[0])]
def cut(a, c, eps=.3):
    A, C = axes(a), axes(c)
    for n in A + C + [np.cross(i, j) for i in A for j in C]:
        if np.linalg.norm(n) < 1e-3: continue
        n = p.unit(n); x, y = a @ n, c @ n
        if min(x.max(), y.max()) - max(x.min(), y.min()) < eps: return False
    return True
PV = {"arm_r": (-5, 22, 0), "arm_l": (5, 22, 0), "leg_r": (-1.9, 12, 0), "leg_l": (1.9, 12, 0)}; F = np.array([1, 1, -1.])     # model front is -z, the tool's world front is +z
def posed(q, limb, deg): return ((q - PV[limb]) * F @ p.turn([deg, 0, 0]).T) * F + PV[limb]
def poses(k): return {"arm_r": [k, 0, 0], "arm_l": [-k, 0, 0], "leg_r": [-k, 0, 0], "leg_l": [k, 0, 0]}
def hits(f, tmp, k):
    g = os.path.join(tmp, "war_doll_parts.geo.json"); h = os.path.join(tmp, "war_doll_armour.geo.json"); body = list(cubes(h, "armorBody")); P = poses(k)
    wings = list(cubes(g, "x_body")); hang = {**{f"wing cube {i}": q for i, q in enumerate(wings)}, "tabard": body[2], **{f"tail {i}": q for i, q in enumerate(body[3:7])}}
    limbs = []
    for n, o, s, extra in (("arm_r", (-7, 12, -2), (3, 12, 4), "armorRightArm"), ("arm_l", (4, 12, -2), (3, 12, 4), "armorLeftArm"), ("leg_r", (-3.9, 0, -2), (4, 12, 4), "armorRightLeg"), ("leg_l", (-.1, 0, -2), (4, 12, 4), "armorLeftLeg")):
        limbs += [(n, posed(corners(o, s), n, P[n][0]))] + [(n + " armour", posed(q, n, P[n][0])) for q in cubes(h, extra)]
    out = [f"{a} x {b}" for a, q in limbs for b, w in hang.items() if cut(q, w)]
    # the halberd: a 5 x 5 grid of points on every face, in model units
    solid = [(n, q) for n, q in limbs if "arm_r" not in n] + list(hang.items()) + [("body", corners((-4, 12, -2), (8, 12, 4)))]; n0 = len(f.parts) - f.weapon_parts; u = np.linspace(0, 1, 5); pts = []
    for part in f.parts[n0:]:
        q = part[1]; pts += [(1 - a) * (1 - b) * q[0] + a * (1 - b) * q[1] + a * b * q[2] + (1 - a) * b * q[3] for a in u for b in u]
    W = posed(np.array(pts) * 16 * F, "arm_r", k)
    for n, q in solid:
        d = (W - q[0]); inside = np.all([(d @ a > .15) & (d @ a < np.linalg.norm(q[i] - q[0]) - .15) for a, i in zip(axes(q), (1, 2, 4))], 0)
        if inside.any(): out.append(f"halberd x {n}")
    return out, W[:, 1].min()
if __name__ == "__main__":
    tiles = []
    for deg in (0, 20, 30, 45):
        f, tmp = follower(deg)
        for k in ((deg, -deg) if deg else (0,)):
            out, low = hits(f, tmp, k); print(f"right arm {k:+}: {len(out)} cuts {out}; lowest point of the halberd {low / 16:.2f} blocks")
            if deg and len(sys.argv) > 1:
                for yaw in (-40, 145): v = p.View(480, 520, yaw, 10, 3.5, (0, 1.2, 0)); f.draw(v, poses(k)); tiles.append((f"arm {k:+} degrees, {'front' if yaw < 90 else 'back'}: {len(out)} cuts", v.image()))
    if tiles: p.sheet(tiles, 4, "War-Doll Seraph (proposal): stride at 20, 30 and 45 degrees; wings fold outward, tails and tabard swing", "In the game this needs the moving groups named in DESIGN.md. 45 is a full sprint.").save(sys.argv[1])
