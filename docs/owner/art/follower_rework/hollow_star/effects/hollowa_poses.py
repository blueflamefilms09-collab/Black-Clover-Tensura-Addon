"""What the pose files of nine newer attacks of the Sovereign of Hollow Stars share: her resting stance, the staff that stays upright in the right hand (the same sums as staff() in bake_fx.py), and moments that slide into each other."""
REST = dict(arm_r=(62, 10, 0), arm_l=(14, 14, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a throw: slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
def move(ticks, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose, turns; the last row leads back to rest"""
    R = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def pose(t):
        a = R[0]
        for b in R[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    def turns(t): p = pose(t); up = p["arm_r"][0] - 10; return {"weapon": (up - max(52, min(98, up)) + p["body"][0] * 0, 0, 0)}
    return pose, turns
