"""What the World-Tree Guardian's first ten attacks share: his resting stance (the shield on the left arm, turned to the front; the open root hand on the right) and moments that slide into each other"""
REST = dict(arm_r=(42, 18, -30), arm_l=(16, 18, 30), leg_r=(-6, 3, 0), leg_l=(8, 3, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), yaw=0, tree=0, leaves=0, beard=0)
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
def limbs(s): return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
def turned(s): return {"leaves": (0, 0, s["leaves"]), "tree": (0, 0, s["tree"]), "beard": (s["beard"], 0, 0), "root": (0, s["yaw"], 0)}
