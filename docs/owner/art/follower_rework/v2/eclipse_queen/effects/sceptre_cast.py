"""The Eclipse Queen's cast for Path of Totality: she raises the sceptre, draws the moons into line with one wide sweep, thrusts it forward at tick 36 (when the light leaves it), and lets it sink again.
Keyframes: tick, right arm, left arm, head [forward, outward, twist], the sceptre turned in the fist (degrees, + = its head goes forward), a step (right leg, left leg), a small rise of the whole body in blocks.
Use: `from sceptre_cast import pose, turns` in path_of_totality.py, and in tools/followers/bake_fx.py FOLLOWER["totality_path_of_totality"] = lambda e, t: (e.pose(t), e.turns(t))."""
DURATION = 66
KEYS = [  # t   right arm         left arm       head          fist  legs       rise
    (0,  (46, 0, -44),  (58, 30, 0),   (0, 0, 0),     0,   (0, 0),    0),       # as she stands
    (4,  (34, 0, -52),  (46, 26, 0),   (-6, 0, -6),  -6,   (0, 0),    -.02),    # a breath: the sceptre dips
    (12, (160, 10, -10), (72, 44, 0),  (14, 0, 0),    96,  (0, 0),    .05),     # high over the head, the sun behind it
    (18, (163, 12, -8), (76, 48, 0),   (14, 0, 0),    98,  (0, 0),    .06),     # held: the moons are born
    (24, (106, 0, -82), (84, 40, 0),   (6, 0, -20),   70,  (0, 0),    .04),     # the sweep swings out to her right ...
    (30, (90, 0, 34),   (50, 62, 0),   (0, 0, 22),    78,  (0, 0),    .02),     # ... and across to her left
    (33, (62, 0, -24),  (92, 14, 0),   (-4, 0, 0),    30,  (6, -8),   0),       # drawn back beside the hip
    (36, (110, 0, 3),   (24, 40, 0),   (0, 0, 0),     122, (-16, 24), 0),       # the thrust: arm, shaft and light in one line
    (38, (104, 0, 3),   (18, 44, 0),   (0, 0, 0),     112, (-14, 21), 0),       # the kick of it
    (50, (106, 0, 3),   (20, 42, 0),   (0, 0, 0),     116, (-14, 21), 0),       # held while the light runs
    (57, (70, 0, -26),  (44, 34, 0),   (-6, 0, 0),    34,  (-4, 6),   0),       # it sinks
    (66, (46, 0, -44),  (58, 30, 0),   (0, 0, 0),     0,   (0, 0),    0),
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
    from math import sin; return {"weapon": (at(t)[9] + (1.2 * sin(t * 2.6) if 37 < t < 50 else 0), 0, 0)}
def effect(m, t): pass
if __name__ == "__main__":
    for k in KEYS: assert all(abs(x - y) < 1e-6 for x, y in zip(pose(k[0])["arm_r"], k[1])), k
