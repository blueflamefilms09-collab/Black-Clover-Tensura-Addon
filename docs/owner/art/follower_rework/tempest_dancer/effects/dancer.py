"""How the Tempest Dancer stands in the seven moves. A way to stand names, in the space of the body (blocks: x to their left, y up, z ahead): where each arm points, where the leaf of each fan points and which way its flat side looks,
the turn of the whole body in degrees, head, legs, lift. The turns of both fans in their fists are worked out from that, so the hands always hold them. Every move starts and ends at rest. Bakes nothing by itself.
  python3 -B dancer.py <move file> <first> <last>    prints the fists as text for FandanceMoves.java: nine numbers a hand and tick (place, leaf, side), thousandths, base64"""
import math, os, sys
import numpy as np
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../_archers"))
from archer import V, P, S, unit, smooth, mix, rot, slide, lead
SHOULDER = {"r": V(-5, 21.5, 0), "l": V(5, 21.5, 0)}; FIST = {"r": V(-5.5, 13.2, 0), "l": V(5.5, 13.2, 0)}      # pixels; slim arms
def seat(tilt): a = math.radians(tilt); tip, e = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); return np.stack([-e, tip, np.cross(-e, tip)], 1)
SEAT = {"r": seat(112), "l": seat(132)}
def limb(h, a): return P.turn(a if h == "r" else (a[0], -a[1], -a[2]))
def fan(leaf, face): y = unit(V(*leaf)); z = V(*face); z = unit(z - y * (z @ y)); return np.stack([np.cross(y, z), y, z], 1)
ARMS = {"r": V(44, 0, -72), "l": V(120, 0, -80)}
REST = dict(r=ARMS["r"], l=ARMS["l"], R=limb("r", ARMS["r"]) @ SEAT["r"], L=limb("l", ARMS["l"]) @ SEAT["l"], turn=0., head=V(0, 0, 0), legs=V((-5, 5, 0), (7, 3, 0)), lift=0., tail=V(0, 0, 0), sash=V(0, 0, 0), body=V(0, 0, 0))
def stand(r=None, R=None, l=None, L=None, twist=(0, 0), **more):
    """r, l: where the arms point; R, L: (leaf, face) of the fans; twist: the arms roll round themselves"""
    q = dict(REST); q.update({k: np.array(v, float) if np.ndim(v) else float(v) for k, v in more.items()})
    for h, d, f, w in (("r", r, R, twist[0]), ("l", l, L, twist[1])):
        if d is not None: q[h] = lead(V(*d), -1 if h == "r" else 1) + V(0, 0, w)
        if f is not None: q[h.upper()] = fan(*f)
        elif d is not None: q[h.upper()] = limb(h, q[h]) @ SEAT[h]
    return q
def play(keys, n, turn=None):
    """keys: (tick, way to stand, how it gets there); None = at rest. turn(t) in place of the keys' own turn of the body. Gives pose(t), turns(t), at(t)"""
    K = [(k[0], k[1] or REST, k[2] if len(k) > 2 else smooth) for k in keys]
    def at(t):
        a, b = next(((a, b) for a, b in zip(K, K[1:]) if t <= b[0]), (K[-1], K[-1])); k = b[2](min(1., max(0., (t - a[0]) / max(1e-6, b[0] - a[0]))))
        q = {c: slide(a[1][c], b[1][c], k) if c in "RL" else mix(a[1][c], b[1][c], k) for c in REST}
        if turn: q["turn"] = turn(t)
        return q
    def pose(t): q = at(t); return {"arm_r": list(q["r"]), "arm_l": list(q["l"]), "leg_r": list(q["legs"][0]), "leg_l": list(q["legs"][1]), "head": list(q["head"]), "body": list(q["body"]), "root": (q["lift"],)}
    def turns(t):
        q = at(t); out = {"root": (0., q["turn"], 0.), "tail": tuple(q["tail"]), "sash": tuple(q["sash"])}
        for h, g in (("r", "weapon"), ("l", "weapon_l")):
            T = S @ limb(h, q[h]).T @ q[h.upper()] @ SEAT[h].T @ S; out[g] = tuple(math.degrees(x) for x in (math.atan2(T[2, 1], T[2, 2]), math.asin(max(-1, min(1, -T[2, 0]))), math.atan2(T[1, 0], T[0, 0])))
        return out
    pose.at = at; return pose, turns
def hand(q, h):
    """the middle of the fist in blocks, and the fan's leaf and side directions, in the world"""
    B = rot(1, q["turn"]); f = SHOULDER[h] + limb(h, q[h]) @ (FIST[h] - SHOULDER[h]); return B @ f / 16 + V(0, q["lift"], 0), B @ q[h.upper()][:, 1], B @ q[h.upper()][:, 0]
fast = lambda k: 1 - (1 - k) ** 3
slow = lambda k: k * k
if __name__ == "__main__":
    import base64, importlib, struct
    e = importlib.import_module(sys.argv[1])
    for h in "rl": print(h, base64.b64encode(b"".join(struct.pack(">9h", *(int(round(1000 * x)) for v in hand(e.pose.at(t), h) for x in v)) for t in range(int(sys.argv[2]), int(sys.argv[3]) + 1))).decode())
