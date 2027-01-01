"""How the Verdant Oracle moves in the ten attacks: key lists for the limbs as [forward, outward, twist] and for turns of the named groups. Both palms carry one seed, so both arms move together unless the seed is away (HIDE); while it is
in the hands it is kept level against the arms. OracleMoves draws its own seed where it has left them, from the same arm angles (seedAt)."""
REST = {"arm_r": (32., 0., 42.), "arm_l": (32., 0., 42.), "head": (0., 0., 0.), "body": (0., 0., 0.), "leg_r": (0., 0., 0.), "leg_l": (0., 0., 0.), "root": (0.,)}
FRIENDS = [(4.2, 3.4), (-3.8, 3.0), (3.4, -3.6)]
FOES = [(-1.6, 7.0), (1.5, 8.2), (-2.6, 10.4), (2.9, 11.2)]
KNEEL_R, KNEEL_L = (-30, 5, 0), (28, 5, 0)
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, k):
    if t <= k[0][0]: return tuple(map(float, k[0][1]))
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q))
    return tuple(map(float, k[-1][1]))
def move(length, arms=None, turn=None, calm=True, **limbs):
    """every list begins and ends at rest by itself; arms = one list for both; calm = above the rest they rise half as far as written, further up the seed would come off the palms"""
    if arms and calm: arms = [(t, (32 + max(0, a[0] - 32) * .5 + min(0, a[0] - 32), *a[1:])) for t, a in arms]
    if arms: limbs["arm_r"] = limbs["arm_l"] = arms
    full = lambda k, rest: [(0, rest), *k, (length, rest)]
    def pose(t): return {l: list(keys(t, full(limbs.get(l, ()), REST[l]))) for l in REST}
    def turns(t):
        o = {g: keys(t, full(k, (0, 0, 0))) for g, k in (turn or {}).items()}
        a = keys(t, full(limbs.get("arm_r", ()), REST["arm_r"]))[0] - 32; o["weapon"] = tuple(x + y for x, y in zip(o.get("weapon", (0, 0, 0)), (a, 0, 0)))      # the seed stays level
        return o
    return pose, turns
