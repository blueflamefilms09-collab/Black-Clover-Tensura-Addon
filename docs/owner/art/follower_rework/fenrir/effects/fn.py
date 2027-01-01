"""Fenrir's shapes, shared by his effects: a chain link of real bars, a jagged bolt, the great storm wolf. The fang and the Rig are copied from ../../winterfang/effects/wf.py. All are OrderMesh calls (box, bar) or `face` (to be appended there)."""
import math, os, sys
from math import sin, cos, pi, tau
import numpy as np
WHITE, CYAN, SKY, DEEP, NAVY = 0xFFF2FEFF, 0xFF58E8FF, 0xFF3AB4F0, 0xFF1C78C8, 0xFF1D2B48          # his cold light, the kit colour is 58E0FF
FURL, FURM, FURD = 0xFFE6EEFA, 0xFFAAB8DE, 0xFF5A68A6          # his fur: white to violet
GOLDL, GOLD, GOLDD = 0xFFFFE08A, 0xFFE0AB42, 0xFFA86A1C         # Gleipnir
FUR = (FURL, FURM, FURD)
FANG = (0xFFFFFFFF, 0xFFE8ECF2, 0xFFA8B0C0)
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
rush = lambda x: clamp(x) ** 2.4                       # slow, then sudden: for bites and falls
back = lambda x: 1 + 2.70158 * (clamp(x) - 1) ** 3 + 1.70158 * (clamp(x) - 1) ** 2       # shoots a little past the end, then settles
def across(n): n = unit(n); x = unit(np.cross((1, 0, 0) if abs(n[1]) > .95 else (0, 1, 0), n)); return x, np.cross(n, x)

def fang(m, base, up, bend, length, half, cols=FANG, segs=3):
    """a curved four-sided tooth: from base along `up`, its tip leaning over towards `bend`. The tip is unlit, except on fur. At most 2 * segs quads show."""
    base, up, bend = V(base), unit(up), V(bend)
    if length < .06 or half < .01: return
    P = [base + up * length * k / segs + bend * length * (k / segs) ** 2 for k in range(segs + 1)]; side = unit(np.cross(up, bend)) if np.linalg.norm(np.cross(up, bend)) > 1e-6 else across(up)[0]; front = unit(np.cross(side, up)); ring = []
    for k, p in enumerate(P): h = half * (1 - (k / segs) ** 1.4); ring.append([p + side * h * .62, p + front * h, p - side * h * .62, p - front * h])
    for k in range(segs):
        c = cols[max(0, segs - 1 - k) * len(cols) // segs if segs > 1 else cols is FUR]; mid = (P[k] + P[k + 1]) / 2
        for i in range(4):
            q = [ring[k][i], ring[k][(i + 1) % 4], ring[k + 1][(i + 1) % 4], ring[k + 1][i]]; n = np.cross(q[1] - q[0], V(q[2]) - q[1]); n = n if np.linalg.norm(n) > 1e-9 else np.cross(q[1] - q[0], V(q[3]) - q[0]); n = n if n @ (sum(map(V, q)) / 4 - mid) > 0 else -n
            m.face(q, c, n, lit=k < segs - 1 or cols is FUR)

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
    def fang(self, c, up, bend, length, half, cols=FANG, segs=2, tilt=0, hinge=None):
        a = math.radians(tilt); R = lambda v: V(v[0], v[1] * cos(a) - v[2] * sin(a), v[1] * sin(a) + v[2] * cos(a)); c = V(c)
        if hinge is not None: c = V(hinge) + R(c - V(hinge)); up, bend = R(up), R(bend)
        s = self.k * (1 - .6 * self.b - .4 * self.b ** 4); fang(self.m, self.p(c) + self.off(c), self.dir(up), self.dir(bend), length * s, half * s, cols, segs)

K, STEP = .075, .7                              # half thickness of a link and distance to the next one, as shares of its length (1 - 4 K): at this step the end of each lies in the hole of its neighbour
def link(m, c, along, roll, L=1., cols=(GOLDL, GOLD), snapped=False, corners=6, thick=K, wide=.27):
    """one oval chain link as one closed band with mitred corners. corners 6 = pointed ends, at most 12 to 14 quads; 8 = chamfered ends, at most 16 to 18. snapped: one long side is torn off half way, its end glows"""
    if L < .06: return
    c, y = V(c), unit(along); x, _ = across(y); q = math.radians(roll); x = x * cos(q) + np.cross(y, x) * sin(q); z = np.cross(x, y); h, w, k = L / 2, L * wide, L * thick; ch = w if corners == 6 else w * .62
    def outline(d): H, W, e = h + d, w + d, ch + d * (1 if corners == 6 else .6); p = [(W, -(H - e)), (W, H - e), (W - e, H), (-(W - e), H), (-W, H - e), (-W, -(H - e)), (-(W - e), -H), (W - e, -H)]; return [c + x * u + y * v for u, v in p]
    O, I = outline(0), outline(-2 * k)
    for i in range(8):
        j = (i + 1) % 8; o, p, r, s = O[i], O[j], I[j], I[i]
        if np.linalg.norm(p - o) < 1e-6: continue
        if snapped and i == 0: p, r = o + (p - o) * .42, s + (r - s) * .42; e = (p + r) / 2; m.face([p - z * k, r - z * k, r + z * k, p + z * k], WHITE, y, lit=False); m.box(e - y * k * .5, x * k * 1.12, y * k * .5, z * k * 1.12, CYAN, lit=False)
        out = np.cross(p - o, z); col = cols[i in (0, 1, 2, 7)]; dark = cols[1] if cols[1] != GOLD else GOLDD
        m.face([o - z * k, p - z * k, p + z * k, o + z * k], col, out); m.face([s - z * k, r - z * k, r + z * k, s + z * k], dark, -out)
        for g in (1, -1): m.face([o + z * k * g, p + z * k * g, r + z * k * g, s + z * k * g], col, z * g)
def chain(m, nodes, roll=0., cols=(GOLDL, GOLD), snapped=True, size=1., corners=6):
    """links from node to node, each turned 90 degrees against the one before and lying in its hole; the last one is the broken one"""
    for k in range(len(nodes) - 1):
        d = V(nodes[k + 1]) - nodes[k]; link(m, (V(nodes[k]) + nodes[k + 1]) / 2, d, roll + 90 * (k % 2), np.linalg.norm(d) / STEP * size, cols if k % 2 else cols[::-1], snapped and k == len(nodes) - 2, corners)
def bolt(m, a, b, half, seed, segs=4, amp=.7, col=WHITE):
    """a jagged bar of lightning from a to b, thin at the end; it changes its shape every 3 ticks at most (pass a new seed)"""
    a, b = V(a), V(b); x, y = across(b - a); p = a
    for k in range(1, segs + 1): q = a + (b - a) * k / segs + (x * sin(seed * 7.1 + k * 2.3) + y * cos(seed * 3.7 + k * 4.1)) * amp * (k < segs); m.bar(p, q, half * (1 - .6 * (k - 1) / segs), (col, CYAN)[k % 2], lit=False); p = q

def ear(r, q):
    """a broad ear on side q: a wedge that stands on the skull, pink inside"""
    A, B, C, D, T = (r.p(v) for v in ((q * .02, 3.3, 1.72), (q * .54, 3.24, 1.62), (q * .54, 3.2, 1.28), (q * .02, 3.3, 1.38), (q * .46, 4.12, 1.36))); mid = (A + B + C + D + T) / 5; o = r.off((q * .3, 3.4, 1.4)); g = 1 - r.b
    if g < .05: return
    for f, col in (((A, B, T, T), FURL), ((B, C, T, T), FURD), ((C, D, T, T), FURD), ((D, A, T, T), FURM)): f = [mid + (p - mid) * g + o for p in f]; n = np.cross(f[1] - f[0], f[2] - f[0]); n = n if n @ (sum(f) / 4 - mid - o) > 0 else -n; r.m.face(f, col, n)
    f = [mid + (p - mid) * g + o + r.f * .02 * r.k for p in ((A * .68 + B * .2 + T * .12), (A * .2 + B * .68 + T * .12), T * .72 + (A + B) * .14, T * .72 + (A + B) * .14)]; r.m.face(f, 0xFFB45468, np.cross(B - A, T - A) * (1 if np.cross(B - A, T - A) @ r.f > 0 else -1))
def head(r, jaw):
    """the wolf's head: skull, broad ears, brows, eyes, cheek fur, muzzle, nose, open jaw with tongue and fangs. About 65 quads"""
    H = (0, 2.6, 1.9)
    for q in (-1, 1):
        r.box((q * .37, 3.02, 2.14), (.17, .1, .08), CYAN, lit=False); r.box((q * .36, 3.2, 2.15), (.23, .06, .09), NAVY)                               # burning eye, brow
        ear(r, q)
        for k, (y, z, ll) in enumerate(((3.05, 1.25, 1.2), (2.6, 1.3, 1.15))): r.fang((q * .42, y, z), (q * .6, -.05 - .4 * k, -.75), (0, -.1, -.1), ll, .34, FUR, 1)      # cheek fur
        r.fang((q * .24, 2.62, 2.85), (0, -1, .1), (0, 0, -.15), .5, .1, FANG, 1); r.fang((q * .2, 2.48, 2.75), (0, 1, .1), (0, 0, -.15), .36, .08, FANG, 1, jaw, H)       # fangs
    r.box((0, 2.95, 1.6), (.5, .45, .52), FURL); r.box((0, 2.76, 2.52), (.28, .18, .52), FURL); r.box((0, 2.86, 3.06), (.13, .1, .08), NAVY)            # skull, muzzle, nose
    r.box((0, 2.46, 2.36), (.25, .09, .56), FURM, jaw, hinge=H); r.box((0, 2.56, 2.3), (.15, .04, .42), 0xFFB45468, jaw, hinge=H)                      # lower jaw, tongue
def wolf(m, at, yaw, pitch, s, gait, jaw, crouch=0., burst=0.):
    """the storm wolf: whole body, legs that reach and gather (gait -1..1), an open jaw, a broken gold collar, a plume. About 170 quads"""
    r = Rig(m, V(at) + V(0, -.45 * s * crouch, 0), yaw, pitch, s, burst)
    r.box((0, 2.05, .75), (.62, .66, .8), FURM); r.box((0, 2.0, -.55), (.46, .5, .75), FURM); r.box((0, 1.95, -1.6), (.52, .52, .5), FURD)            # chest, belly, haunch
    for q in (-1, 1):
        f, b = 42 * gait + 8 * q - 30 * crouch, -42 * gait + 6 * q + 14 * crouch
        for x, z, ang, y, w in ((.46, .95, f, 1.75, .2), (.4, -1.65, b, 1.8, .23)):
            H = (q * x, y, z); r.box((q * x, y - .55, z), (w, .62, w * 1.2), FURL, ang, hinge=H); r.box((q * x, y - 1.32, z + .1), (w * .8, .34, w * .9), FURM, ang, hinge=H); r.box((q * x, y - 1.7, z + .26), (w * 1.35, .13, .36), FURL, ang, hinge=H)     # upper leg, shin, paw
            r.box((q * x, y - 1.78, z + .7), (w * 1.1, .06, .13), NAVY, ang, hinge=H)                                                                 # claws
        r.box((q * .5, 2.35 - .18 * (q > 0), 1.62), (.12, .3, .16), GOLD, 20)                                                                         # collar sides
    head(r, jaw)
    r.box((0, 2.05, 1.72), (.42, .2, .1), GOLDL, 20)                                                                                                  # collar front
    r.fang((0, 3.2, 1.2), (0, .75, -1), (0, -.2, -.2), 1.5, .42, FUR, 2); r.fang((0, 2.6, .3), (0, .7, -1), (0, -.2, -.2), 1.3, .4, FUR, 1)            # hackles
    for c, h, col, ang in (((0, 2.14, -2.4), (.19, .2, .5), FURD, 6), ((0, 2.4, -3.2), (.3, .31, .6), FURM, 24), ((0, 2.86, -3.9), (.21, .23, .46), FURL, 46)): r.box(c, h, col, ang)      # the plume: thin root, thick middle, pale end
    r.fang((0, 3.08, -4.1), (0, 1, -.85), (0, .1, .1), .75, .25, (FURL,), 1)
    return r
