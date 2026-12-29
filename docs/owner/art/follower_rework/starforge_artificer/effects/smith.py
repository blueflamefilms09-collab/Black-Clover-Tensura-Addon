"""How the Starforge Artificer stands and strikes: the numbers every pose of theirs starts from (source/after.json). Arms are [forward, outward, twist]; `r`, `l` ... are added to the rest. to() goes from the rest to a set of angles and back."""
from math import sin, cos, pi
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))
drop = lambda x: max(0., min(1., x)) ** 2.2
REST = {"arm_r": (57, 10, -57), "arm_l": (16, 14, 0), "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
def way(t, end, *keys):
    """a limb through (tick, angles) keys, soft at each; 'x' before the angles = it falls into this one like a hammer. It starts and ends in the rest given"""
    rows = [(0, end), *keys]; a = rows[0]
    for b in rows[1:]:
        if t <= b[0]:
            k = (t - a[0]) / max(1e-6, b[0] - a[0]); k = drop(k) if b[-1] == "x" else smooth(k); return [p + (q - p) * k for p, q in zip(a[1], b[1])]
        a = b
    return list(a[1])
def pose_of(t, n, lift=0., **limbs):
    p = {k: way(t, REST[k], *limbs.get(k, ()), (n, REST[k])) for k in REST}; p["root"] = (lift,); return p
