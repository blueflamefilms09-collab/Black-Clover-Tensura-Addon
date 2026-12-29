"""What the Frostweaver's pose files share: the resting stance, moments that slide into each other, and the rule of the loom: while they hold it (the look's group "weapon" is there) both arms turn as ONE stiff piece about the line through the shoulders (`up`, degrees), or its threads leave the left hand.
A move whose hands part hides the loom (HIDE) and FrostweaverMoves.java draws it leaving and coming back."""
import math
import numpy as np
RIGHT, LEFT = (78, 6, 2), (46, 4, -4)
REST = dict(arm_r=RIGHT, arm_l=LEFT, up=0, leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), yaw=0)
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def lift(arm, up, left):
    """the arm after both have turned `up` degrees as one: forward, outward, twist again"""
    if abs(up) < 1e-6: return tuple(arm)
    f, o, w = arm; s = -1 if left else 1; M = X(up) @ Y(s * w) @ X(f) @ Z(s * o)      # = Y(c) X(a) Z(b)
    # M = Y(c) X(a) Z(b): the middle row is (-cos a sin b, cos a cos b, sin a), the last column (sin c cos a, sin a, cos c cos a)
    a, b, c = math.asin(max(-1, min(1, M[1, 2]))), math.atan2(-M[1, 0], M[1, 1]), math.atan2(M[0, 2], M[2, 2])
    if f + up > 90 and M[1, 1] < 0 or abs(math.degrees(b)) > 90: a, b, c = math.pi - a, b - math.copysign(math.pi, b), c - math.copysign(math.pi, c)      # past the level: the same turn, counted on
    assert np.abs(Y(math.degrees(c)) @ X(math.degrees(a)) @ Z(math.degrees(b)) - M).max() < 1e-6
    return math.degrees(a), s * math.degrees(b), s * math.degrees(c)
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list)) else u + (v - u) * k
    return {n: mix(p[n], q[n]) for n in REST}
def pose(s): return {**{n: list(s[n]) for n in ("leg_r", "leg_l", "head", "body", "root")}, "arm_r": list(lift(s["arm_r"], s["up"], False)), "arm_l": list(lift(s["arm_l"], s["up"], True))}
