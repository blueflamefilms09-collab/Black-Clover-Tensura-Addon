"""Winterfang's shapes, shared by his effects: the curved ice fang, a turned set of boxes, solid shards. All are OrderMesh calls (box, bar, gem) or `face` (to be appended there)."""
import math, os, sys
from math import sin, cos, pi, tau
import numpy as np
WHITE, PALE, ICE, BLUE, DEEP, NAVY = 0xFFF6FCFF, 0xFFD6F2FF, 0xFF8FE4FF, 0xFF3FA6EE, 0xFF2478E6, 0xFF1C2F6E
FURL, FURM, FURD = 0xFFF2FBFF, 0xFFBCE8FF, 0xFF6CB8F0          # his fur, seen as ice
FANG = (WHITE, ICE, BLUE)
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
rush = lambda x: clamp(x) ** 2.4                       # slow, then sudden: for bites and falls
back = lambda x: 1 + 2.70158 * (clamp(x) - 1) ** 3 + 1.70158 * (clamp(x) - 1) ** 2       # shoots a little past the end, then settles
def across(n): n = unit(n); x = unit(np.cross((1, 0, 0) if abs(n[1]) > .95 else (0, 1, 0), n)); return x, np.cross(n, x)

def cool(m):
    """ice keeps its blue in the shade: a lit face is dimmed more in red than in blue, instead of evenly to grey. One switch in `face` for the port; no extra quads"""
    plain = m.face
    def face(pts, col, n=None, lit=True):
        if lit and n is not None:
            l = max(0, unit(n) @ np.array((.35, .85, .40)) / np.linalg.norm((.35, .85, .40))); col = 0xFF000000 | sum(int((col >> s & 255) * (d + (1 - d) * l)) << s for s, d in ((16, .50), (8, .66), (0, .84)))
        plain(pts, col, n, False)
    m.face = face; return m
def hull(m, a, ha, b, hb, col, caps=(True, True), side=None, lit=True):
    """a tapering solid from a to b: a four-sided body with its own half width and half height at each end. side = the direction the width is measured in. 4 to 6 faces, 2 or 3 show"""
    a, b = V(a), V(b); f = unit(b - a); s = unit(side if side is not None else across(f)[0]); s = unit(s - f * (s @ f)); u = np.cross(f, s); R = [[c + s * (h[0] * i) + u * (h[1] * j) for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for c, h in ((a, ha), (b, hb))]
    mid = (a + b) / 2; cols = col if isinstance(col, tuple) else (col, col)
    for i in range(4):
        q = [R[0][i], R[0][(i + 1) % 4], R[1][(i + 1) % 4], R[1][i]]; n = np.cross(q[1] - q[0], q[2] - q[0]) + np.cross(q[2] - q[0], q[3] - q[0])
        if np.linalg.norm(n) > 1e-9: m.face(q, cols[0], n if n @ (sum(q) / 4 - mid) > 0 else -n, lit)
    for k, c, n in ((0, a, -f), (1, b, f)):
        if caps[k]: m.face(R[k], cols[1], n, lit)

def fang(m, base, up, bend, length, half, cols=FANG, segs=3):
    """a curved four-sided tooth: from base along `up`, its tip leaning over towards `bend`. The tip third is unlit. At most 2 * segs quads show."""
    base, up, bend = V(base), unit(up), V(bend)
    if length < .06 or half < .01: return
    P = [base + up * length * k / segs + bend * length * (k / segs) ** 2 for k in range(segs + 1)]; side = unit(np.cross(up, bend)) if np.linalg.norm(np.cross(up, bend)) > 1e-6 else across(up)[0]; front = unit(np.cross(side, up)); ring = []
    for k, p in enumerate(P): h = half * (1 - (k / segs) ** 1.4); ring.append([p + side * h * .62, p + front * h, p - side * h * .62, p - front * h])
    for k in range(segs):
        c = cols[max(0, segs - 1 - k) * len(cols) // segs]; mid = (P[k] + P[k + 1]) / 2
        for i in range(4):
            q = [ring[k][i], ring[k][(i + 1) % 4], ring[k + 1][(i + 1) % 4], ring[k + 1][i]]; n = np.cross(q[1] - q[0], V(q[2]) - q[1]); n = n if np.linalg.norm(n) > 1e-9 else np.cross(q[1] - q[0], V(q[3]) - q[0]); n = n if n @ (sum(map(V, q)) / 4 - mid) > 0 else -n
            m.face(q, c, n, lit=k < segs - 1)

class Rig:
    """boxes in their own space (x right, y up, z forward), turned by yaw and pitch (degrees, pitch > 0 = nose up) round `at`. `burst` 0..1 throws every piece its own way and shrinks it."""
    def __init__(self, m, at, yaw=0, pitch=0, scale=1., burst=0.):
        a, b = math.radians(yaw), math.radians(pitch); self.m, self.at, self.k, self.b = m, V(at), scale, burst
        self.f = V(sin(a) * cos(b), sin(b), cos(a) * cos(b)); self.r = V(cos(a), 0, -sin(a)); self.u = np.cross(self.f, self.r)
    def dir(self, v): return self.r * v[0] + self.u * v[1] + self.f * v[2]
    def p(self, v): return self.at + self.dir(v) * self.k
    def off(self, v):
        if not self.b: return V(0, 0, 0)
        d = self.dir(unit(V(v) + (.01, .15, 0))); return (d * 1.5 * self.b + V(0, .5 * sin(self.b * pi) - .9 * self.b ** 2, 0)) * self.k
    def box(self, c, h, col, tilt=0, lit=True, hinge=None):
        a = math.radians(tilt); y, z = V(0, cos(a), sin(a)), V(0, -sin(a), cos(a)); c = V(c)
        if hinge is not None: d = c - hinge; c = V(hinge) + (d[0], 0, 0) + y * d[1] + z * d[2]
        s = self.k * (1 - .6 * self.b - .4 * self.b ** 4)
        if s > .02: self.m.box(self.p(c) + self.off(c), self.dir((h[0], 0, 0)) * s, self.dir(y * h[1]) * s, self.dir(z * h[2]) * s, col, lit)
    def hull(self, a, ha, b, hb, col, caps=(True, True), tilt=0, hinge=None):
        """a tapering piece from a to b, half sizes (across, up) at each end; tilt opens it round the hinge"""
        t = math.radians(tilt); R = lambda v: V(v[0], v[1] * cos(t) - v[2] * sin(t), v[1] * sin(t) + v[2] * cos(t)); a, b = V(a), V(b)
        if hinge is not None: a, b = V(hinge) + R(a - V(hinge)), V(hinge) + R(b - V(hinge))
        s = 1 - .6 * self.b - .4 * self.b ** 4; mid = (a + b) / 2; o = self.off(mid); k = self.k * s
        if s > .02: hull(self.m, self.p(mid + (a - mid) * s) + o, V(ha) * k, self.p(mid + (b - mid) * s) + o, V(hb) * k, col, caps, self.r)
    def fang(self, c, up, bend, length, half, cols=FANG, segs=2, tilt=0, hinge=None):
        a = math.radians(tilt); R = lambda v: V(v[0], v[1] * cos(a) - v[2] * sin(a), v[1] * sin(a) + v[2] * cos(a)); c = V(c)
        if hinge is not None: c = V(hinge) + R(c - V(hinge)); up, bend = R(up), R(bend)
        s = self.k * (1 - .6 * self.b - .4 * self.b ** 4); fang(self.m, self.p(c) + self.off(c), self.dir(up), self.dir(bend), length * s, half * s, cols, segs)

def shard(m, p, d, size, col=ICE, turn=0.): m.gem(p, d, size * .26, size, col, turn, lit=col != WHITE)
