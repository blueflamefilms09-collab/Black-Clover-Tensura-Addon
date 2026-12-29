"""How the Last Bulwark moves in his first nine newer attacks: key lists for the limbs as [forward, outward, twist] and for his cape and crest. Heavy: he sets his feet first, the shield arm (right) leads, the free hand calls."""
REST = {"arm_r": (18., 0., 0.), "arm_l": (0., 4., 0.), "leg_r": (0., 0., 0.), "leg_l": (0., 0., 0.), "head": (0., 0., 0.), "body": (0., 0., 0.), "root": (0.,)}
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, k):
    if t <= k[0][0]: return tuple(map(float, k[0][1]))
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q))
    return tuple(map(float, k[-1][1]))
def move(length, cape=(), crest=(), **limbs):
    """every list begins and ends at rest by itself"""
    full = lambda k, rest: ((0, rest), *k, (length, rest)); N = (0, 0, 0)
    return (lambda t: {l: keys(t, full(limbs.get(l, ()), r)) for l, r in REST.items()}), (lambda t: {"cape": keys(t, full(cape, N)), "crest": keys(t, full(crest, N))})
