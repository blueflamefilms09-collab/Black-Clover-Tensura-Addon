"""What the pose files of the Moonblade Dancer's four newer attacks share: the way he stands (after.json) and moments that slide into each other. An arm or leg is (forward, outward, twist); head and body: + looks up / leans back. yaw = the whole body turns. Right hand: Waxing (gold), left hand: Waning (violet)."""
REST = dict(arm_r=(18, 30, 0), arm_l=(-10, 22, 0), leg_r=(-8, 3, 0), leg_l=(10, 3, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), yaw=(0,), hair=(0, 0, 0), coat=(0, 0, 0))
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a cut: slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
def move(ticks, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose(t), turns(t); the last one leads back to rest by itself"""
    L = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def state(t):
        a = L[0]
        for b in L[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    return (lambda t: {n: state(t)[n] for n in LIMBS}), (lambda t: (lambda s: {"root": (0, s["yaw"][0], 0), "hair": tuple(s["hair"]), "coat": tuple(s["coat"])})(state(t)))
def effect(m, t): pass
