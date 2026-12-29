"""What the pose files of nine newer attacks of the Last Bulwark share: his resting stance (the first tick of _idle/last_bulwark.py) and moments that slide into each other. An arm or leg is (forward, outward, twist)."""
REST = dict(arm_r=(4, 0, 8), arm_l=(-12, 0, 11), leg_r=(2, 4, 6), leg_l=(-3, 4, 6), head=(0, 0, 0), body=(0, 0, 0), root=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a blow: slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
def move(ticks, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose; the last row leads back to rest"""
    R = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def pose(t):
        a = R[0]
        for b in R[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    return pose
def effect(m, t): pass
