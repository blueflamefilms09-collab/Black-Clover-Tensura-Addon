"""What the pose files of the Eclipse Queen's first ten newer attacks share: her resting stance (the one of sceptre_cast.py), how one moment slides into the next, and the sceptre turned in the fist (degrees, + = its head goes forward)."""
REST = dict(arm_r=(46, 0, -44), arm_l=(58, 30, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), root=(0, 0, 0, 0), fist=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
swing = lambda x: 1 - (1 - max(0., min(1., x))) ** 2.2         # thrown off fast, coming to rest
def at(t, rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
def moves(*rows):
    """the two functions bake_fx.py asks for"""
    def pose(t): p = at(t, rows); p.pop("fist"); return p
    def turns(t): return {"weapon": (at(t, rows)["fist"][0], 0, 0)}
    return pose, turns
