"""How the Eclipse Queen moves in the second half of her older attacks (EclipseBMoves): key lists, a smooth line through them that never overshoots (as in sceptre_cast.py). The sceptre stays upright in her right fist by itself:
the fist turns back as far as the arm goes up, unless a key names its own turn.
A key: tick, right arm, left arm [forward, outward, twist], head, the turn of the fist (None = upright), legs, rise."""
ARM_R, ARM_L = (46, 0, -44), (58, 30, 0); REST = (ARM_R, ARM_L, (0, 0, 0), 0, (0, 0), 0)
def cast(length, *keys):
    full = [(0, *REST), *[(k[0], *k[1:], *REST[len(k) - 1:]) for k in keys], (length, *REST)]
    flat = [[k[0], *k[1], *k[2], *k[3], (k[1][0] - 46) * .86 if k[4] is None else k[4], *k[5], k[6]] for k in full]
    def at(t):
        t = min(max(t, 0), length); i = max(j for j in range(len(flat) - 1) if flat[j][0] <= t); a, b = flat[i], flat[i + 1]; h = b[0] - a[0]; u = (t - a[0]) / h; out = []
        for c in range(1, len(a)):
            def slope(j):
                if j in (0, len(flat) - 1): return 0.
                l, r = (flat[j][c] - flat[j - 1][c]) / (flat[j][0] - flat[j - 1][0]), (flat[j + 1][c] - flat[j][c]) / (flat[j + 1][0] - flat[j][0]); return 0. if l * r <= 0 else 2 * l * r / (l + r)
            m0, m1 = slope(i), slope(i + 1); out.append((2 * u ** 3 - 3 * u ** 2 + 1) * a[c] + (u ** 3 - 2 * u ** 2 + u) * h * m0 + (3 * u ** 2 - 2 * u ** 3) * b[c] + (u ** 3 - u ** 2) * h * m1)
        return out
    def pose(t): v = at(t); return {"arm_r": v[0:3], "arm_l": v[3:6], "head": v[6:9], "leg_r": [v[10], 0, 0], "leg_l": [v[11], 0, 0], "root": (v[12], 0, 0, 0)}
    def turns(t): return {"weapon": (at(t)[9], 0, 0)}
    return pose, turns
