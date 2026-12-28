"""What the Emberwing Knight's pose files share: the resting stance, moments that slide into each other, and where fist and blade are in the world. The blade is told where its point looks (up: degrees over level, out: degrees to their right); how far it turns in the fist is worked out.
  python3 ew.py    writes the paths of fist, blade and body, tick by tick, into the constants of EmberwingMoves.java given as the first argument (between the two marks), so that the light sits on the blade."""
import importlib, math, os, sys
import numpy as np
S = np.diag((1., -1., -1.)); r_ = math.radians
def X(a): a = r_(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = r_(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = r_(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
def arm(r, left=False): f, o, w = r; return Y(-w) @ X(f) @ Z(-o) if left else Y(w) @ X(f) @ Z(o)
TIP = np.array([0, -math.cos(r_(72)), math.sin(r_(72))]); SIDE = S @ np.array([.669, .707, .230]); SIDE = SIDE - TIP * (SIDE @ TIP); SIDE /= np.linalg.norm(SIDE)      # the blade and its edges in the arm's own space, from the look
SHOULDER, FIST = np.array([-.3125, 1.34375, 0]), np.array([-.03125, -.51875, .01875])
def way(up, out): u, o = r_(up), r_(out); return np.array([-math.cos(u) * math.sin(o), math.sin(u), math.cos(u) * math.cos(o)])
def between(a, b): v, c = np.cross(a, b), float(a @ b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]]); return np.eye(3) + k + k @ k / max(1e-6, 1 + c)
ARM = (-2, 24, -32); D0 = arm(ARM) @ TIP; UP, OUT = math.degrees(math.asin(D0[1])), math.degrees(math.atan2(-D0[0], D0[2]))
REST = dict(arm_r=ARM, arm_l=(-8, 12, 0), up=UP, out=OUT, leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), scarf=0.)
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.2                    # a blow: slow to start, fast where it lands
late = lambda x: 1 - (1 - max(0., min(1., x))) ** 2.4          # fast off, soft to rest
def at(t, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance)"""
    rows = [(0, smooth, {}), *rows]; a = rows[0]
    for b in rows[1:]:
        if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b
    else: b, k = a, 1.
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list)) else u + (v - u) * k
    return {n: mix(p[n], q[n]) for n in REST}
def reach(x, y, z, left=True):
    """the arm that points from its shoulder at a place: (forward, out, twist)"""
    d = np.array([x, y, z]) - SHOULDER * ((-1, 1, 1) if left else (1, 1, 1)); d /= np.linalg.norm(d); return math.degrees(math.atan2(d[2], -d[1])), math.degrees(math.asin(d[0] if left else -d[0])), 0.
def fist_turn(s): return between(TIP, arm(s["arm_r"]).T @ way(s["up"], s["out"]))
def pose(s): return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
def turns(s): R = S @ fist_turn(s) @ S; return {"weapon": tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0]))), "scarf": (s["scarf"], 0, 0)}
def world(s): A = arm(s["arm_r"]); C = fist_turn(s); up = np.array([0, s["root"][0], 0]); return SHOULDER + A @ FIST + up, A @ C @ TIP, A @ C @ SIDE
def left_tip(s): return SHOULDER * (-1, 1, 1) + arm(s["arm_l"], True) @ np.array([.03, -.62, 0]) + (0, s["root"][0], 0)
MOVES = ("trimmed_wick", "feather_fuses", "ember_wake", "flint_and_steel", "lantern_of_wings", "thermal", "falling_embers")
if __name__ == "__main__":
    sys.dont_write_bytecode = True; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); out = []
    for n in MOVES:
        if not os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), n + ".py")): out.append(f"    private static final float[] {n.upper()} = new float[24];"); continue
        e = importlib.import_module(n); row = []
        for t in range(e.DURATION + 1): s = e.state(float(t)); f, d, w = world(s); row += [*f, *d, *w, s["root"][0], r_(s["body"][0]), 0]
        out.append(f"    private static final float[] {n.upper()} = {{" + ", ".join(f"{v:.3f}".rstrip("0").rstrip(".").replace("-0f", "0") + "f" for v in np.array(row) + 0.) + "};")
    src = open(sys.argv[1]).read(); a, b = "    // <paths: written by effects/ew.py>\n", "    // </paths>\n"; i, j = src.index(a) + len(a), src.index(b); open(sys.argv[1], "w").write(src[:i] + "\n".join(out) + "\n" + src[j:])
