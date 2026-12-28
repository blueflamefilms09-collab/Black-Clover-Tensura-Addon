"""How the Sovereign of Hollow Stars moves in her second set of attacks: moments that slide into each other as [forward, outward, twist], and the turn of her staff in the fist (it stays upright, 52 to 98 degrees, as in her finished moves)."""
REST = dict(arm_r=(62, 10, 0), arm_l=(14, 14, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
def move(length, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance); begins and ends at rest by itself"""
    rows = [(0, smooth, {}), *rows, (length, smooth, {})]
    def pose(t):
        a = rows[0]
        for b in rows[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    def turns(t): rise = pose(t)["arm_r"][0] - 10; return {"weapon": (rise - max(52, min(98, rise)), 0, 0)}
    return pose, turns
def effect(m, t): pass
