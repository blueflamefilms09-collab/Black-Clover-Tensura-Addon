"""How the Crimson Sovereign moves in the attacks of CrimsonAMoves. act(ticks, keys...) gives pose and turns for bake_fx.py; a key = (tick, ease, what differs from the resting stance): limbs [forward, outward, twist], `tip` / `edge` = where the Sanguine Regalia points and where its edge looks
in the world (it turns in the fist, so the arm goes its own way), root = lift in blocks, yaw = turn of the whole body, `both` = the left hand holds the end of the grip too, `at` = the left fist goes to this place.
World: blocks, feet at 0 0 0, foes along +z, the right hand at -x. say(t ...) prints fists and point: CrimsonAMoves.java starts its magic there. The first and last tick rest as in the look."""
import math
import numpy as np
V = lambda *a: np.array(a, float); unit = lambda v: np.array(v, float) / max(1e-9, np.linalg.norm(v)); clamp = lambda x: max(0., min(1., x))
line = clamp; smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x)); snap = lambda x: 1 - (1 - clamp(x)) ** 3; pull = lambda x: clamp(x) ** 2.4
TIP, EDGE = unit((-.013, .150, .989)), V(-.044, -.988, .149)                            # at rest: where the blade points, where its edge looks (measured in the baked look)
REST = dict(arm_r=(18, 4, 0), arm_l=(-6, 6, 0), leg_r=(0, 0, 0), leg_l=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0), root=0., yaw=0., both=0., reach=0., at=(.36, .85, .1), tip=TIP, edge=EDGE)
def X(a): a = math.radians(a); return np.array([[1, 0, 0], [0, math.cos(a), math.sin(a)], [0, -math.sin(a), math.cos(a)]])
def Y(a): a = math.radians(a); return np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
def Z(a): a = math.radians(a); return np.array([[math.cos(a), math.sin(a), 0], [-math.sin(a), math.cos(a), 0], [0, 0, 1]])
arm = lambda r: Y(r[2]) @ X(r[0]) @ Z(r[1])
def frame(t, e): t = unit(t); e = unit(np.array(e, float) - t * (np.array(e, float) @ t)); return np.stack([t, e, np.cross(t, e)], 1)
SR, SL, HAND = V(-.3125, 1.375, 0), V(.3125, 1.375, 0), V(0, -.55, .02)
def reach(x, y, z, left=False, twist=0): d = unit((x - (.3125 if left else -.3125), y - 1.375, z)); return (math.degrees(math.atan2(d[2], -d[1])), math.degrees(math.asin(d[0] if left else -d[0])), twist)
def mix(a, b, k): return tuple(x + (y - x) * k for x, y in zip(a, b)) if isinstance(a, (tuple, list, np.ndarray)) else a + (b - a) * k
def state(t, rows):
    a = rows[0]; b, k = a, 0.
    for r in rows[1:]:
        if t < r[0]: b = r; k = b[1]((t - a[0]) / (b[0] - a[0])); break
        a = b = r
    p, q = {**REST, **a[2]}, {**REST, **b[2]}; s = {n: mix(p[n], q[n], k) for n in REST}; u, v = unit(p["tip"]), unit(q["tip"]); c = float(np.clip(u @ v, -1, 1))
    if c < .9995: g = math.acos(c); s["tip"] = (math.sin((1 - k) * g) * u + math.sin(k * g) * v) / max(1e-6, math.sin(g))        # the blade swings round at one speed
    r = SR + arm(s["arm_r"]) @ HAND
    if s["both"] > 0: g = r - unit(s["tip"]) * .20; s["arm_l"] = mix(s["arm_l"], reach(*g, left=True), s["both"])
    if s["reach"] > 0: s["arm_l"] = mix(s["arm_l"], reach(*s["at"], left=True), s["reach"])
    return s
def act(ticks, *keys, more=lambda t: {}):
    rows = [(0, line, {}), *keys]; rows = rows if rows[-1][0] >= ticks else [*rows, (ticks, smooth, {})]; at = lambda t: state(max(0., min(ticks, float(t))), rows); S = np.diag((1., -1., -1.))
    def pose(t): s = at(t); return {**{n: tuple(map(float, s[n])) for n in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body")}, "root": (float(s["root"]),)}
    def turns(t):
        s = at(t); R = S @ arm(s["arm_r"]).T @ frame(s["tip"], s["edge"]) @ frame(TIP, EDGE).T @ arm(REST["arm_r"]) @ S
        return {"weapon": tuple(math.degrees(v) for v in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0]))), "root": (0., float(s["yaw"]), 0.), **{k: tuple(map(float, v)) for k, v in more(t).items()}}
    def say(*ts):
        for t in ts: s = at(t); M, h = Y(s["yaw"]), V(0, s["root"], 0); r = SR + arm(s["arm_r"]) @ HAND; print(t, "right", (M @ r + h).round(2).tolist(), "point", (M @ (r + unit(s["tip"]) * 1.2) + h).round(2).tolist(), "left", (M @ (SL + arm(s["arm_l"]) @ HAND) + h).round(2).tolist())
    def java(name, *ts):
        """the fist and the way the blade points at every tick, for Java"""
        out = []
        for t in ts: s = at(t); M = Y(s["yaw"]); out += [*(M @ (SR + arm(s["arm_r"]) @ HAND) + V(0, s["root"], 0)), *(M @ unit(s["tip"]))]
        print(f"    private static final float[] {name} = {{" + ", ".join(f"{v:.2f}f" for v in out) + "};")
    def left(ts):
        """the left fist at every tick, for Java"""
        out = []
        for t in ts: s = at(t); out += list(Y(s["yaw"]) @ (SL + arm(s["arm_l"]) @ HAND) + V(0, s["root"], 0))
        print("    private static final float[] LEFT = {" + ", ".join(f"{v:.2f}f" for v in out) + "};")
    pose.left = left; pose.java = java; pose.say = say; return pose, turns
def span(t, a, b, c, d): return smooth((t - a) / max(.01, b - a)) * (1 - smooth((t - c) / max(.01, d - c)))
def cloth(t, a, b, x, wave=0., speed=.5, soft=5):
    """cape, ribbon and hair answer: up between a and b by x degrees, with a flutter"""
    k = span(t, a, a + soft, b, b + soft); return {"cape": (x * k + wave * k * math.sin(t * speed), 0, 0), "ribbon": (.5 * x * k + wave * .8 * k * math.sin(t * speed - 1), 0, 0), "hair": (.45 * x * k + wave * .5 * k * math.sin(t * speed - .6), 0, 0), "locks": (.25 * x * k, 0, 0)}
