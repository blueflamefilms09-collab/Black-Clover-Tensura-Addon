"""What Fenrir's second ten attacks share: his resting stance, and moments that slide into each other. `up` = how many degrees over level the sabre points; how far it turns in the fist is worked out from the arm (it rests 4 degrees under level)."""
import math
REST = dict(arm_r=(24, 8, 0), up=-4, arm_l=(14, 8, 0), leg_r=(-10, 4, 0), leg_l=(12, 4, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), jaw=0, tail=0, yaw=0)
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a blow: slow to start, fast where it lands
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list)) else u + (v - u) * k
    return {n: mix(p[n], q[n]) for n in REST}
def fist(s): return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
def turned(s): return {"weapon": (s["arm_r"][0] - 28 - s["up"], 0, 0), "jaw": (s["jaw"], 0, 0), "tail": (s["tail"], 0, 0), "root": (0, s["yaw"], 0)}
