"""The Eclipse Queen's cast for Path of Totality: she gathers the magic into the upright sceptre, tears the sky open with one slow lift of it, holds it high while the black sun rises and the moons are born,
draws the moons into line with a wide sweep, thrusts the sceptre forward at tick 64 (the light leaves it; it strikes at tick 66), and lets it sink again.
Keyframes: tick, right arm, left arm, head [forward, outward, twist], the sceptre turned in the fist (degrees, + = its head goes forward), a step (right leg, left leg), a small rise of the whole body in blocks.
Use: `from sceptre_cast import pose, turns` in path_of_totality.py, and in tools/followers/bake_fx.py FOLLOWER["totality_path_of_totality"] = lambda e, t: (e.pose(t), e.turns(t))."""
DURATION = 90
KEYS = [  # t   right arm         left arm       head          fist  legs       rise
    (0,  (46, 0, -44),  (58, 30, 0),   (0, 0, 0),     0,   (0, 0),    0),       # as she stands
    (4,  (34, 0, -52),  (46, 26, 0),   (-6, 0, -6),  -6,   (0, 0),    -.02),    # a breath: the sceptre dips
    (9,  (88, 0, -30),  (84, 6, 20),   (-4, 0, 0),    40,  (0, 0),    0),       # upright before her, the other hand beside it: the magic gathers
    (17, (92, 0, -26),  (92, 2, 26),   (-8, 0, 0),    44,  (0, 0),    .02),     # held while the sign draws itself
    (20, (62, 0, -34),  (60, 4, 20),   (-12, 0, 0),   14,  (4, -5),   -.03),    # it sinks: she takes hold of the seam
    (32, (160, 10, -10), (118, 50, 0), (16, 0, 0),    96,  (0, 0),    .06),     # one slow lift, the other arm opens like a curtain: the sky parts behind her
    (48, (166, 12, -6), (132, 62, 0),  (18, 0, 0),    100, (0, 0),    .10),     # held high: the black sun rises, the moons are born
    (53, (106, 0, -82), (92, 42, 0),   (6, 0, -20),   70,  (0, 0),    .05),     # the sweep swings out to her right ...
    (58, (90, 0, 34),   (50, 62, 0),   (0, 0, 22),    78,  (0, 0),    .02),     # ... and across to her left: the moons fall into line
    (61, (62, 0, -24),  (92, 14, 0),   (-4, 0, 0),    30,  (6, -8),   0),       # drawn back beside the hip
    (64, (110, 0, 3),   (24, 40, 0),   (0, 0, 0),     122, (-16, 24), 0),       # the thrust: arm, shaft and light in one line
    (66, (104, 0, 3),   (18, 44, 0),   (0, 0, 0),     112, (-14, 21), 0),       # the kick of it, as the light strikes
    (78, (106, 0, 3),   (20, 42, 0),   (0, 0, 0),     116, (-14, 21), 0),       # held while the light runs
    (84, (70, 0, -26),  (44, 34, 0),   (-6, 0, 0),    34,  (-4, 6),   0),       # it sinks
    (90, (46, 0, -44),  (58, 30, 0),   (0, 0, 0),     0,   (0, 0),    0),
]
def at(t):
    """a smooth line through the keys (monotone cubic: it never overshoots a key)"""
    flat = [[k[0], *k[1], *k[2], *k[3], k[4], *k[5], k[6]] for k in KEYS]; t = min(max(t, 0), DURATION); i = max(j for j in range(len(flat) - 1) if flat[j][0] <= t); a, b = flat[i], flat[i + 1]; h = b[0] - a[0]; u = (t - a[0]) / h; out = []
    for c in range(1, len(a)):
        d = (b[c] - a[c]) / h
        def slope(j):
            if j in (0, len(flat) - 1): return 0.
            l, r = (flat[j][c] - flat[j - 1][c]) / (flat[j][0] - flat[j - 1][0]), (flat[j + 1][c] - flat[j][c]) / (flat[j + 1][0] - flat[j][0]); return 0. if l * r <= 0 else 2 * l * r / (l + r)
        m0, m1 = slope(i), slope(i + 1); out.append((2 * u ** 3 - 3 * u ** 2 + 1) * a[c] + (u ** 3 - 2 * u ** 2 + u) * h * m0 + (3 * u ** 2 - 2 * u ** 3) * b[c] + (u ** 3 - u ** 2) * h * m1)
    return out
def pose(t): v = at(t); return {"arm_r": v[0:3], "arm_l": v[3:6], "head": v[6:9], "leg_r": [v[10], 0, 0], "leg_l": [v[11], 0, 0], "root": (v[12], 0, 0, 0)}
def turns(t):
    from math import sin; return {"weapon": (at(t)[9] + (1.2 * sin(t * 2.6) if 65 < t < 78 else 0), 0, 0)}
def effect(m, t): pass
if __name__ == "__main__":
    for k in KEYS: assert all(abs(x - y) < 1e-6 for x, y in zip(pose(k[0])["arm_r"], k[1])), k
