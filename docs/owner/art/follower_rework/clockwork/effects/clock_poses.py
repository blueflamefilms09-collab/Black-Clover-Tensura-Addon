"""What the pose files of the Clockwork Golem's newer attacks share: the resting stance, and moments that slide into each other."""
REST = dict(arm_r=(10, 16, 0), arm_l=(35, 36, 0), leg_r=(0, 4, 0), leg_l=(0, 4, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
click = lambda x: min(1., max(0., x) * 2.2) * (1 + .12 * (1 - max(0., min(1., x))) * (x > .3))      # one tooth of the clockwork: over at once, then it settles
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
