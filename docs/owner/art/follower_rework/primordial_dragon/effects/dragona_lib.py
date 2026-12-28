"""How the Primordial Dragon moves in the first set of attacks (DragonAMoves): moments that slide into each other, each limb as [forward, outward, twist]. The wings, the jaw, the tail and Firstfang go with them.
A moment: (tick, how it gets there, what differs from the resting stance). wing = degrees they are lifted, beat = swung back (+) or forward (-), jaw = open, tail = swing, sword = turn of Firstfang in the fist, lift = blocks off the ground."""
from math import sin
REST = dict(arm_r=(24, 24, -35), arm_l=(12, 12, 0), leg_r=(-5, 3, 0), leg_l=(7, 3, 0), head=(0, 0, 0), body=(0, 0, 0), lift=(0,), wing=(0,), beat=(0,), jaw=(0,), tail=(0,), sword=(0,))
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
def move(length, *rows):
    rows = [(0, smooth, {}), *rows, (length, smooth, {})]
    def at(t):
        a = rows[0]
        for b in rows[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; return {n: [x + (y - x) * k for x, y in zip(p[n], q[n])] for n in REST}
    def pose(t): p = at(t); return {**{n: p[n] for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body")}, "root": p["lift"]}
    def turns(t):
        p = at(t); y, z = p["beat"][0], -p["wing"][0]
        return {"wing_r": (0, y, z), "wing_l": (0, -y, -z), "hand_r": (0, y * .7, z * .5), "hand_l": (0, -y * .7, -z * .5), "jaw": (p["jaw"][0], 0, 0), "weapon": (p["sword"][0], 0, 0), **{f"tail_{i + 1}": (0, p["tail"][0] * (.5 + .5 * sin(t * .12 - i * .7)), 0) for i in range(6)}}
    return pose, turns
def effect(m, t): pass
