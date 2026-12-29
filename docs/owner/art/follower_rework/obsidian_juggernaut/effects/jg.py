"""What the pose files of the Obsidian Juggernaut's ten attacks share: the way they stand (the first tick of _idle/obsidian_juggernaut.py on top of source/after.json) and moments that slide into each other. An arm or leg is (forward, outward, twist); head and body: + looks up / leans back.
Heavy: everything starts from the legs, the great fist (right) is always the last to arrive. The great fist is the hand itself and never turns in it. yaw = the whole body turns (+ = to its left)."""
REST = dict(arm_r=(11, 20, 0), arm_l=(20, 21, 0), leg_r=(-8, 9, 0), leg_l=(10, 9, 0), head=(-7, 0, 0), body=(-1.5, 0, 0), root=(0,), weapon=(0, 0, 0), spines=(0, 0, 0), shards=(0, 0, 0), chain=(0, 0, 0), yaw=(0, 0, 0))
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
ease = lambda x: 1 - (1 - max(0., min(1., x))) ** 3
def move(ticks, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance) -> pose(t), turns(t); the last one leads back to rest by itself"""
    R = [(0, smooth, {}), *rows, (ticks, smooth, {})]
    def state(t):
        a = R[0]
        for b in R[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    return (lambda t: {n: state(t)[n] for n in LIMBS}), (lambda t: {"root" if n == "yaw" else n: tuple(state(t)[n]) for n in REST if n not in LIMBS})
def effect(m, t): pass
