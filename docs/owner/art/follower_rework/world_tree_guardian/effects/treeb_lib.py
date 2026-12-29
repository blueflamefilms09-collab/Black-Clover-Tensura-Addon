"""How the World-Tree Guardian moves in his second eleven attacks: key lists for the limbs as [forward, outward, twist] and for the turns of his leaves, shoulder trees, beard, skirt and waterfalls. Slow as wood: he begins early and answers late."""
REST = {"arm_r": (42., 18., -30.), "arm_l": (16., 17., 30.), "leg_r": (-6., 3., 0.), "leg_l": (8., 3., 0.), "head": (0., 0., 0.), "body": (0., 0., 0.), "root": (0.,)}
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, *k):
    if t <= k[0][0]: return tuple(map(float, k[0][1]))
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q))
    return tuple(map(float, k[-1][1]))
def move(length, turn=None, **limbs):
    """every list begins and ends at rest by itself; turn = {group of the look: list}"""
    full = lambda k, rest: ((0, rest), *k, (length, rest)); N = (0, 0, 0)
    def pose(t): return {l: keys(t, *full(limbs.get(l, ()), REST[l])) for l in REST}
    def turns(t): return {g: keys(t, *full((turn or {}).get(g, ()), N)) for g in ("leaves", "tree", "beard", "skirt")}
    return pose, turns
