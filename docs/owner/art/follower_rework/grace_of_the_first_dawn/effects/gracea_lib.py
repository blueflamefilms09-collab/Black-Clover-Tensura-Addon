"""How Grace of the First Dawn moves in her first eleven attacks: key lists for the limbs as [forward, outward, twist] and for the turns of her wings, hair and ribbons. Both hands hold the lotus and move as one, as in lotus_of_first_light.py,
unless a move says otherwise (arm_l=...).   python3 -B gracea_lib.py <GraceAMoves.java> writes where her left hand is in the Glass Petal Fan."""
import math, os, sys
import numpy as np
ARM = (50., 0., 16.); REST = {"arm_r": ARM, "arm_l": ARM, "leg_r": (0, 0, 0), "leg_l": (0, 0, 0), "head": (0, 0, 0), "body": (0, 0, 0)}
def smooth(x): x = max(0., min(1., x)); return x * x * (3 - 2 * x)
def keys(t, *k):
    if t <= k[0][0]: return tuple(map(float, k[0][1]))
    for (a, p), (b, q) in zip(k, k[1:]):
        if t <= b: w = smooth((t - a) / (b - a)); return tuple(x + (y - x) * w for x, y in zip(p, q))
    return tuple(map(float, k[-1][1]))
def move(length, both=(), wing=(), **more):
    """both = how far both arms lift the lotus: (tick, forward angle); every list begins and ends at rest by itself"""
    full = lambda k, rest: ((0, rest), *k, (length, rest)); N = (0, 0, 0)
    hands = full([(t, (a, 0, 16 - 3.5 * (a - 50) / 27)) for t, a in both], ARM)
    def pose(t): return {"arm_r": keys(t, *full(more["arm_r"], ARM)) if "arm_r" in more else keys(t, *hands), "arm_l": keys(t, *full(more["arm_l"], ARM)) if "arm_l" in more else keys(t, *hands), **{l: keys(t, *full(more[l], N)) for l in ("leg_r", "leg_l", "head", "body") if l in more}, **({"root": keys(t, *full(more["root"], (0.,)))} if "root" in more else {})}
    def turns(t): return {"wing": keys(t, *full(wing, N)), "ribbon": keys(t, *full(more.get("ribbon", ()), N)), "locks": keys(t, *full(more.get("locks", ()), N))}
    return pose, turns
def hand(limb, deg):
    """the middle of a fist in blocks, the caster looking along +z, x to their left"""
    a, b, c = np.radians(deg if limb[-1] == "r" else (deg[0], -deg[1], -deg[2])); X = np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]]); Z = np.array([[math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1]])
    s = -1 if limb[-1] == "r" else 1; return np.array((s * .3125, 1.34375, 0)) + np.array([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]]) @ X @ Z @ np.array((s * .03, -.62, .02))
if __name__ == "__main__":
    import re; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); import firstdawn_glass_petal_fan as f
    rows = [", ".join("%.3ff" % v for v in hand("arm_l", f.pose(t)["arm_l"])) for t in range(0, 43, 3)]; s = open(sys.argv[1], encoding="utf8").read()
    s = re.sub(r"// <hand>.*?// </hand>", lambda _: "// <hand>\n    private static final float[] HAND = {" + ", ".join(rows) + "};\n    // </hand>", s, flags=re.S); open(sys.argv[1], "w", encoding="utf8").write(s)
