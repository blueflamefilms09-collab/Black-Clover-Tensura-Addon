"""How the Phoenix Vestal moves in the ten attacks: key lists for the limbs as [forward, outward, twist] and for turns of the named groups. Both hands hold one bowl, so both arms move together unless the bowl is away (HIDE); while it is
in the hands it is kept level against the arms. Where the bird leaves, VestalMoves draws its own bowl in the hands from the same arm angles (bowlAt)."""
REST = {"arm_r": (46., 0., 5.), "arm_l": (46., 0., 5.), "head": (0., 0., 0.), "body": (0., 0., 0.), "leg_r": (0., 0., 0.), "leg_l": (0., 0., 0.), "root": (0.,)}
GONE = ("weapon", "bird_wing", "weapon_turn")
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, k):
    if t <= k[0][0]: return tuple(map(float, k[0][1]))
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q))
    return tuple(map(float, k[-1][1]))
def move(length, arms=None, turn=None, level=True, **limbs):
    """every list begins and ends at rest by itself; arms = one list for both"""
    if arms: limbs["arm_r"] = limbs["arm_l"] = arms
    full = lambda k, rest: [(0, rest), *k, (length, rest)]
    def pose(t): return {l: list(keys(t, full(limbs.get(l, ()), REST[l]))) for l in REST}
    def turns(t):
        o = {g: keys(t, full(k, (0, 0, 0))) for g, k in (turn or {}).items()}
        if level: a = keys(t, full(limbs.get("arm_r", ()), REST["arm_r"]))[0] - 46; o["weapon"] = tuple(x + y for x, y in zip(o.get("weapon", (0, 0, 0)), (a, 0, 0)))      # the bowl stays level
        return o
    return pose, turns
