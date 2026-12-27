"""How the loom hangs between the hands: the pose of both arms, the place of the snowflake, and after.json / before.json written from them.   python3 -B hold.py
World = the preview's: pixels, y up, +z in front of the follower, their right hand at -x. In the mesh x, y, z point the same way."""
import json, math, os, sys
sys.dont_write_bytecode = True
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
ARM_R, ARM_L = [76, 6, 14], [42, 4, 24]                     # forward, outward, inward turn: the right hand above, the left one below, as on the card
CENTRE, UNIT = np.array([.3, 15.2, 12.8]), .235               # the middle of the snowflake in pixels; pixels in one unit of the mesh
V = lambda *a: np.array(a, float)
def turn(deg):
    """the same as preview.turn"""
    a, b, c = np.radians(deg); X = V([1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]); Z = V([math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1])
    return V([math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]) @ X @ Z
R = {"r": turn(ARM_R), "l": turn([ARM_L[0], -ARM_L[1], -ARM_L[2]])}; PV = {"r": V(-5, 22, 0), "l": V(5, 22, 0)}
def finger(hand, i):
    """the i-th finger tip (0..3) in units of the mesh: the front lower edge of the block hand"""
    x = (-3 if hand == "r" else -1) + .5 + i; return (R[hand] @ V(x, -10.0, 1.6 if hand == "l" else -.8) + PV[hand] - CENTRE) / UNIT
def specs():
    path = os.path.join(HERE, "..", "weapon", "snowflake_loom.txt"); P = np.array([[float(x) for x in l.split()[2:22]] for l in open(path) if l.startswith("q ") and int(l.split()[1]) < 3]).reshape(-1, 5)[:, :3]
    lo, hi = P[:, 1].min(), P[:, 1].max(); near = P[np.abs(P[:, 1] - (lo + hi) / 2) < .06 * (hi - lo)][:, [0, 2]]; mid = (near.min(0) + near.max(0)) / 2; k = UNIT * 16 / 16; best = None
    def M(t, w):                                              # preview.Follower: how tilt and twist stand the mesh in the resting arm
        a, c = math.radians(t), math.radians(w); tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); e = edge * math.cos(c) + np.cross(edge, tip) * math.sin(c); return np.stack([-e, tip, np.cross(-e, tip)], 1)
    for t in np.arange(40, 111, .5):
        for w in np.arange(60, 121, .5):
            err = np.abs(R["r"] @ M(t, w) - np.eye(3)).max()
            if best is None or err < best[0]: best = err, float(t), float(w)
    err, t, w = best; at = R["r"].T @ (CENTRE - PV["r"]) + PV["r"] + M(t, w) @ V(mid[0], (lo + hi) / 2, mid[1]) * k; print("snowflake stands upright, off by at most %.3f; tilt %g twist %g, %.2f blocks high" % (err, t, w, (hi - lo) * k / 16))
    piece = lambda n: {"geo": f"../model/frostweaver_{n}.geo.json", "tex": f"../model/frostweaver_{n}.png", "glow": f"../model/frostweaver_{n}_glow.png"}
    after = {"name": "Frostweaver AFTER (proposal)", "skin": "../model/frostweaver.png", "slim": False, "pose": {"arm_r": ARM_R, "arm_l": ARM_L}, "pieces": [piece("parts"), piece("armour")],
             "weapons": [{"hand": "r", "mesh": "../weapon/snowflake_loom.txt", "tex": "../weapon/snowflake_loom.png", "glow": "../weapon/snowflake_loom_glow.png", "length": round((hi - lo) * k / 16, 4), "grip": .5, "tilt": t, "twist": w, "at": [round(float(x), 3) for x in at]}]}
    before = {"name": "Frostweaver BEFORE: the shared SSR mage skin used today, no cubes of their own", "skin": "assets:textures/entity/gacha/ssr_1.png", "slim": False, "pose": {"arm_r": [18, 4, 0], "arm_l": [0, 4, 0]}, "pieces": [], "weapons": []}
    for n, s in (("after", after), ("before", before)): json.dump(s, open(os.path.join(HERE, n + ".json"), "w"), indent=1)
if __name__ == "__main__": specs()
