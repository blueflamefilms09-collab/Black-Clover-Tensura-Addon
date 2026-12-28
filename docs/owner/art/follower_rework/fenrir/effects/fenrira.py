"""What the pose files of Fenrir's nine smaller attacks share: the resting stance, moments that slide into each other, how the sabre lies in the fist, and where the fists are.
  python3 -B fenrira.py <FenrirAMoves.java>     writes the places of the fists into the tables of the Java class; run it again when a pose changed"""
import importlib, math, os, re, sys
import numpy as np
REST = dict(arm_r=(24, 8, 0), arm_l=(14, 8, 0), leg_r=(-6, 3, 0), leg_l=(8, 3, 0), head=(0, 0, 0), body=(0, 0, 0), root=(0,), more=0., jaw=0., tail=0., yaw=0.)
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
snap = lambda x: max(0., min(1., x)) ** 2.4                    # a blow: slow to start, fast where it lands
burst = lambda x: 1 - (1 - max(0., min(1., x))) ** 3           # sudden, then it settles
def play(duration, *rows):
    """rows of (tick, how it gets there, what differs from the resting stance); more = degrees the blade leans on beyond the arm; it never points lower than 10 degrees under level nor far back over the head"""
    rows = [(0, smooth, {}), *rows, (duration, smooth, {})]
    def at(t):
        a = rows[0]
        for b in rows[1:]:
            if t < b[0]: k = b[1]((t - a[0]) / (b[0] - a[0])); break
            a = b
        else: b, k = a, 1.
        p, q = {**REST, **a[2]}, {**REST, **b[2]}; mix = lambda u, v: tuple(x + (y - x) * k for x, y in zip(u, v)) if isinstance(u, (tuple, list)) else u + (v - u) * k
        return {n: mix(p[n], q[n]) for n in REST}
    def pose(t): s = at(t); return {n: list(s[n]) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body", "root")}
    def turns(t): s = at(t); rise = s["arm_r"][0] + 90 - 118; return {"weapon": (rise - max(-10., min(112., rise + s["more"])), 0, 0), "jaw": (s["jaw"], 0, 0), "tail": (s["tail"], 0, 0), "root": (0, s["yaw"], 0)}
    return pose, turns
def fist(pose, t, left):
    """the middle of a fist in the caster's frame, and the way the arm points"""
    p = pose(t); a, b, c = np.radians(p["arm_l" if left else "arm_r"]); b, c = (-b, -c) if left else (b, c)
    X = np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]]); Z = np.array([[math.cos(b), math.sin(b), 0], [-math.sin(b), math.cos(b), 0], [0, 0, 1]]); Y = np.array([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]])
    d = Y @ X @ Z @ np.array((0, -1., 0)); return np.array(((.34 if left else -.34), 1.375 + p["root"][0], 0)) + d * .62, d
if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); s = open(sys.argv[1], encoding="utf8").read()
    for name, move, left in (("LASH", "gleipnir_chain_lash", 1), ("POUNCE_R", "gleipnir_rending_pounce", 0), ("POUNCE_L", "gleipnir_rending_pounce", 1), ("SNAP_R", "gleipnir_snap", 0), ("SNAP_L", "gleipnir_snap", 1), ("CLAW_R", "gleipnir_glacial_claw", 0), ("CLAW_L", "gleipnir_glacial_claw", 1)):
        e = importlib.import_module(move); row = ", ".join(f"{x:.2f}f" for t in range(e.DURATION + 1) for v in fist(e.pose, t, left) for x in v); s, n = re.subn(rf"(\b{name} = \{{)[^}}]*\}}", lambda m: m[1] + row + "}", s); assert n == 1, name
    open(sys.argv[1], "w", encoding="utf8").write(s)
