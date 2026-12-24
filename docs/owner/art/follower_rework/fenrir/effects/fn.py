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

def link(m, c, along, roll, L=1., cols=(GOLDL, GOLD), snapped=False):
    """one chain link: two long bars and two short ones (at most 12 quads). L = its length; snapped leaves one long bar half open with a hot end"""
    if L < .06: return
    c, y = V(c), unit(along); x, z = across(y); a = math.radians(roll); x = x * cos(a) + z * sin(a); h, w, k = L / 2, L * .27, L * .085
    m.bar(c - x * w - y * h, c - x * w + y * h, k, cols[0])
    m.bar(c + x * w - y * h, c + x * w + (-y * h * .1 if snapped else y * h), k, cols[1])
    for s in (-1, 1): m.bar(c + y * s * (h - k) - x * w, c + y * s * (h - k) + x * w, k, cols[(s + 1) // 2])
    if snapped: m.cube(c + x * w - y * h * .05, k * 1.25, CYAN, lit=False)
def bolt(m, a, b, half, seed, segs=4, amp=.7, col=WHITE):
    """a jagged bar of lightning from a to b, thin at the end; it changes its shape every 3 ticks at most (pass a new seed)"""
    a, b = V(a), V(b); x, y = across(b - a); p = a
    for k in range(1, segs + 1): q = a + (b - a) * k / segs + (x * sin(seed * 7.1 + k * 2.3) + y * cos(seed * 3.7 + k * 4.1)) * amp * (k < segs); m.bar(p, q, half * (1 - .6 * (k - 1) / segs), (col, CYAN)[k % 2], lit=False); p = q

def wolf(m, at, yaw, pitch, s, gait, jaw, crouch=0., burst=0.):
    """the storm wolf: whole body, legs that reach and gather (gait -1..1), an open jaw, a broken gold collar. About 150 quads"""
    r = Rig(m, V(at) + V(0, -.45 * s * crouch, 0), yaw, pitch, s, burst)
    r.box((0, 2.05, .75), (.62, .66, .8), FURM); r.box((0, 2.0, -.55), (.46, .5, .75), FURM); r.box((0, 1.95, -1.6), (.52, .52, .5), FURD)            # chest, belly, haunch
    for q in (-1, 1):
        f, b = 42 * gait + 8 * q - 30 * crouch, -42 * gait + 6 * q + 14 * crouch
        for x, z, ang, y, w in ((.46, .95, f, 1.75, .2), (.4, -1.65, b, 1.8, .23)):
            H = (q * x, y, z); r.box((q * x, y - .55, z), (w, .62, w * 1.2), FURL, ang, hinge=H); r.box((q * x, y - 1.32, z + .1), (w * .8, .34, w * .9), FURM, ang, hinge=H); r.box((q * x, y - 1.7, z + .26), (w * 1.35, .13, .36), FURL, ang, hinge=H)     # upper leg, shin, paw
            r.box((q * x, y - 1.78, z + .7), (w * 1.1, .06, .13), NAVY, ang, hinge=H)                                                                 # claws
        r.box((q * .3, 3.02, 2.0), (.15, .08, .1), CYAN, lit=False); r.box((q * .32, 3.16, 1.98), (.22, .06, .13), FURD)                               # burning eye, brow
        r.fang((q * .32, 3.35, 1.45), (q * .25, 1, -.45), (0, 0, -.15), .75, .2, FUR, 1)                                                              # ear
        for k, (y, z, ll) in enumerate(((3.1, 1.2, 1.25), (2.55, 1.0, 1.35))): r.fang((q * .45, y, z), (q * .55, .1 - .35 * k, -.85), (0, -.1, -.1), ll, .34, FUR, 1)      # cheek mane
        r.fang((q * .24, 2.62, 2.85), (0, -1, .1), (0, 0, -.15), .46, .09, FANG, 1); r.fang((q * .2, 2.48, 2.75), (0, 1, .1), (0, 0, -.15), .34, .07, FANG, 1, jaw, (0, 2.6, 1.9))       # fangs
        r.box((q * .5, 2.35 - .18 * (q > 0), 1.62), (.12, .3, .16), GOLD, 20)                                                                         # collar sides
    r.box((0, 2.95, 1.6), (.5, .45, .52), FURL); r.box((0, 2.82, 2.5), (.29, .22, .52), FURL); r.box((0, 2.94, 3.04), (.13, .1, .08), NAVY)            # skull, muzzle, nose
    r.box((0, 2.46, 2.36), (.25, .09, .56), FURM, jaw, hinge=(0, 2.6, 1.9)); r.box((0, 2.56, 2.3), (.15, .04, .42), 0xFFE48C9C, jaw, hinge=(0, 2.6, 1.9))      # jaw, tongue
    r.box((0, 2.05, 1.72), (.42, .2, .1), GOLDL, 20)                                                                                                  # collar front
    r.fang((0, 3.2, 1.2), (0, .75, -1), (0, -.2, -.2), 1.5, .42, FUR, 2); r.fang((0, 2.6, .3), (0, .7, -1), (0, -.2, -.2), 1.3, .4, FUR, 1); r.fang((0, 2.15, -1.8), (0, .55, -1), (0, .45, 0), 2.1, .36, FUR, 2)       # hackles, tail
    return r
