"""How the Sunpetal Cleric holds staff and jug in a move: the limbs as [forward, outward, twist], and the turns of both things in their fists, so that they point where the move wants whatever the arms do.
The sums of _idle/sunpetal_cleric.py. Blocks in the caster's frame (x to their left, y up, z ahead)."""
import math
import numpy as np
REST = {"arm_r": (60, -14, -54), "arm_l": (42, -4, -34), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
S = np.diag((1., -1., -1.)); SH = {"arm_r": np.array((-.3125, 1.34375, 0)), "arm_l": np.array((.3125, 1.34375, 0))}; FIST = {"arm_r": np.array((-.03125, -.53125, .0125)), "arm_l": np.array((.03125, -.53125, .0125))}
SHAFT, FACE = np.array((-.0705, .9929, -.0962)), np.array((-.0537, .2873, .9563))      # at rest: along the staff, and the way its flower looks (measured on the baked look)
HEART, LIP, SPOUT = np.array((-.733, 2.30, .370)), np.array((.57, .700, .440)), np.array((.645, .110, .596))      # at rest: the middle of the flower, the jug's lip, the end of its water
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, *k):
    """slides softly between (tick, value or tuple) pairs"""
    if t <= k[0][0]: return k[0][1]
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q)) if isinstance(p, tuple) else p + (q - p) * w
    return k[-1][1]
def turn(deg, limb="arm_r"):
    a, b, c = np.radians(deg if limb[-1] == "r" else (deg[0], -deg[1], -deg[2])); X = np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]]); Z = np.array([[math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1]])
    return np.array([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]]) @ X @ Z
unit = lambda v: np.array(v, float) / np.linalg.norm(v)
def frame(up, look): u = unit(up); f = np.array(look, float); f = unit(f - u * (f @ u)); return np.stack([np.cross(u, f), u, f], 1)
def staff(up=None, look=None):
    """the staff stands along up and its flower looks towards look (as far as the shaft lets it)"""
    return np.eye(3) if up is None else frame(up, look if look is not None else (0, 0, 1)) @ frame(SHAFT, FACE).T
def tip(deg, side=0., yaw=0.):
    """the jug leans deg degrees further forward (its spout goes down), side degrees sideways, and is turned yaw degrees outward, clear of the skirt"""
    a, b = math.radians(deg), math.radians(side); f = unit((.45, 0, .89)); r = np.cross((0, 1, 0), f); K = lambda k, g: np.eye(3) + math.sin(g) * np.array([[0, -k[2], k[1]], [k[2], 0, -k[0]], [-k[1], k[0], 0]]) + (1 - math.cos(g)) * (np.outer(k, k) - np.eye(3)); return K(np.array((0., 1., 0.)), math.radians(yaw)) @ K(np.array(f), b) @ K(r, a)
def held(limb, arm, D):
    r = (S @ turn(arm, limb) @ S).T @ (S @ D @ S) @ (S @ turn(REST[limb], limb) @ S); return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def fist(limb, arm): return SH[limb] + turn(arm, limb) @ FIST[limb]
def at(limb, arm, D, point): return fist(limb, arm) + D @ (point - fist(limb, REST[limb]))
def move(arm_r=None, arm_l=None, up=None, look=None, jug=None, **more):
    """pose(t) and turns(t) from key lists; what is not named stays as at rest"""
    g = lambda k, t, r: r if k is None else keys(t, *k)
    U, F = tuple(SHAFT), tuple(FACE); R = lambda t: g(arm_r, t, REST["arm_r"]); L = lambda t: g(arm_l, t, REST["arm_l"]); D = lambda t: staff(g(up, t, U), g(look, t, F)); J = lambda t: tip(*g(jug, t, (0., 0., 0.)))
    def pose(t): return {"arm_r": R(t), "arm_l": L(t), **{l: g(more.get(l), t, REST[l]) for l in ("leg_r", "leg_l", "head", "body")}, **({"root": (keys(t, *more["root"]),)} if "root" in more else {})}
    def turns(t): return {"weapon": held("arm_r", R(t), D(t)), "weapon_l": held("arm_l", L(t), J(t)), **{k: keys(t, *v) for k, v in more.get("groups", {}).items()}}
    pose.heart = lambda t: at("arm_r", R(t), D(t), HEART); pose.face = lambda t: D(t) @ unit(FACE); pose.lip = lambda t: at("arm_l", L(t), J(t), LIP); pose.spout = lambda t: at("arm_l", L(t), J(t), SPOUT); pose.foot = lambda t: at("arm_r", R(t), D(t), np.array((-.56, .257, .40))); return pose, turns
UP, LOOK = tuple(SHAFT), tuple(FACE)
if __name__ == "__main__":      # where flower, lip and the end of the water are, tick by tick: python3 -B sun.py <effect file name>
    import importlib, sys; e = importlib.import_module(sys.argv[1]); f = lambda v: "(%6.3f %6.3f %6.3f)" % tuple(v)
    for t in range(0, e.DURATION + 1, 2): print(t, "heart", f(e.pose.heart(t)), "face", f(e.pose.face(t)), "lip", f(e.pose.lip(t)), "spout", f(e.pose.spout(t)), "foot", f(e.pose.foot(t)))
