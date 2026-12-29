"""The preview tool's follower, plus the moving groups of model/moving_groups.json: each group can be turned about its own hinge, moved or hidden. Used by all render scripts and by check_clipping.py."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
import numpy as np
V = P.V; tau = math.tau
G = json.load(open(os.path.join(HERE, "..", "model", "moving_groups.json"))); BIRD = V(17., 30.5, -2.) / 16

def R(x=0, y=0, z=0):
    """world turn in degrees: x tips the top forward, y turns to her left, z tips the top to her left."""
    x, y, z = np.radians([x, y, -z]); c, s = math.cos, math.sin
    return V([[c(y), 0, s(y)], [0, 1, 0], [-s(y), 0, c(y)]]) @ V([[1, 0, 0], [0, c(x), -s(x)], [0, s(x), c(x)]]) @ V([[c(z), -s(z), 0], [s(z), c(z), 0], [0, 0, 1]])

class Posed(P.Follower):
    def __init__(self, path=os.path.join(HERE, "after.json")): self.tags, self.now = [], None; super().__init__(path)
    def geo(self, path, tex, glow):
        """the same quads in the same order; each remembers (file, bone, cube number)."""
        seen = {}; stem = os.path.basename(path)[:-9]; bones = [b for b in json.load(open(path))["minecraft:geometry"][0]["bones"] if b.get("cubes")]; order = [(stem, b["name"], i) for b in bones for i in range(len(b["cubes"])) for _ in range(6)]
        for t, r in zip(order, super().geo(path, tex, glow)): self.now = t; yield r
        self.now = None
    def add(self, *a, **k):
        n = len(self.parts); super().add(*a, **k); self.tags += [self.now] * (len(self.parts) - n)
    def mesh(self, *a): n = len(self.parts); super().mesh(*a); self.tags += ["staff"] * (len(self.parts) - n)
    def group(self, name):
        """parts of a moving group; (name, first, last) = only these cubes of it."""
        lo, hi = 0, 99
        if isinstance(name, tuple): name, lo, hi = name
        g = G[name]; a = g["cubes"][0]; return [i for i, t in enumerate(self.tags) if t and t != "staff" and t[0] == g["file"] and t[1] in g["bone"].split("+") and a + lo <= t[2] <= min(a + hi, g["cubes"][1])]
    def at(self, moves=(), hide=(), pose=None):
        """a list of parts with the moves done: {group: (pivot in blocks, 3x3, shift)}. Sleeve tails always hang: they turn back against a raised arm."""
        parts = list(self.parts)
        for n, (pv, M, d) in (moves.items() if isinstance(moves, dict) else moves):
            for i in self.group(n): q = parts[i]; parts[i] = (q[0], (q[1] - pv) @ M.T + pv + d, *q[2:])
        pose = {**self.pose, **(pose or {})}
        for i in self.group("sleeve_tails"):
            q = parts[i]; r = list(pose.get(q[0], (0, 0, 0))); s = -1 if q[0] == "arm_r" else 1; pv = V(s * 5.7, 12.6, -2.5) / 16; r = [r[0], -r[1] if s > 0 else r[1], -r[2] if s > 0 else r[2]]
            M = P.turn(r).T; w = min(1, max(0, (abs(r[0]) - 10) / 30)); lift = P.V([0, 0, 0]); M = M if w >= 1 else np.eye(3) * (1 - w) + M * w; u, _, vt = np.linalg.svd(M); parts[i] = (q[0], (q[1] - pv) @ (u @ vt).T + pv, *q[2:])
        gone = {i for n in hide for i in (self.group(n) if n != "staff" else [j for j, t in enumerate(self.tags) if t == "staff"])}
        return [q for i, q in enumerate(parts) if i not in gone]
    def shoot(self, view, pose=None, moves=(), hide=()): keep = self.parts; self.parts = self.at(moves, hide, pose); super().draw(view, pose); self.parts = keep
    draw = shoot
def orbit(a, beat=0.):
    """the fledgling at angle a (degrees) of its circle; 0 = where the sheets show it, at her left, nose forward. It climbs 6 pixels where it passes in front of her, over her eyes and over the staff."""
    M = R(y=-a); at = P.unit((M @ BIRD) * (1, 0, 1)); return {"fledgling": (V(0, 0, 0), M, V(0, 6 / 16 * max(0, at @ P.unit((-.45, 0, .9))), 0))}
def px(x, y, z): return V(x, y, -z) / 16                      # a point in model pixels, as build_look.py writes them
def idle(t):
    """every group of the table in DESIGN.md at tick t: this is the motion to port."""
    s = lambda period, late=0: math.sin(tau * (t - late) / period); m = []
    turn = lambda n, pv, M, d=(0, 0, 0): m.append((n, (px(*pv), M, V(d) / 16)))
    turn("hair_top", (.2, 35.6, 2.6), R(-3 * s(34, 5), 0, 6 * s(34))); turn("hair_licks", (0, 34, 3), R(-6 * s(26, 4), 0, 4 * s(26)))
    turn("hair_back", (0, 31, 4.6), R(3 + 3 * s(60, 8), 0, 2 * s(60))); turn("side_locks", (0, 29.8, -2.7), R(2 * s(60, 12)))
    turn("crown_flames", (0, 34, 0), np.eye(3), (0, .5 * s(40), 0))
    for i, (sd, per) in enumerate(((-1, 70), (1, 76), (-1, 84), (1, 90))): turn(f"plume_{i + 1}", (3 * sd, 13.5, 3.5), R(2.5 + 2.5 * s(per, 6 * i), 0, -sd * -(2.5 + 2.5 * s(per, 6 * i))))
    turn("chains", (4, 12.9, -3), R(0, 0, 4 * s(50)))
    b = 20 * s(14)
    for sd, a in ((1, 4), (-1, 6)): turn(("fledgling", a, a + 1), (17 + .8 * sd, 31.3, 2), R(0, 0, -sd * b)); turn(("fledgling", a + 1, a + 1), (17 + 3.2 * sd, 32.4 + 0 * b, 2), R(0, 0, -sd * b * .5))
    turn("fledgling", BIRD * (16, 16, -16), R(0, 0, 12)); m += orbit(360 * t / 240).items(); return m
