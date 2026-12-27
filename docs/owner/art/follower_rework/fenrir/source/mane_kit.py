"""Pointed fur tufts for the two wolves (Fenrir and Winterfang carry the same copy). A tuft is one or two solid boxes and a thin blade with a stepped point, bent by its weight; one drawing runs over the whole tuft, root to tip."""
import math
import numpy as np
unit = lambda v: np.array(v, float) / np.linalg.norm(v)

def fur(ramp, seed, start, size, total, last, cuts=(0,)):
    """ramp = (material, level) from root to tip. Strands of 1 px run on from box to box; the back of a tuft lies in shade, its narrow sides half; the last box ends in a stepped point"""
    n = len(ramp)
    def f(i, j, w, h, face):
        if face == "top": return ramp[max(0, min(n - 1, int(start / total * n)))]
        x = {"front": i, "back": w - 1 - i, "right": 0, "left": w - 1, "bottom": i}[face]; cut = cuts[x % len(cuts)] if last and w > 1 or last and face in ("right", "left") else 0
        if face == "bottom": return None if last and w > 1 else ramp[min(n - 1, int((start + size - 1) / total * n))]
        if j >= h - cut: return None
        k = (x * 2 + seed) % 5; t = (start + j + .5) / total * n + (0, -.9, .7, -.3, .4)[k] - {"front": 0, "back": 2.4}.get(face, 1.)
        m, v = ramp[max(0, min(n - 1, int(t)))]; return m, max(0, v - (face == "front" and k == 1 and 0 < start + j < total - 2))
    return f

def tuft(a, bone, root, d, out, segs, ramp, seed=0, bend=(0, -.25, 0), cuts=None, inf=0, solid=False):
    """root: where it grows; d: the way it grows; out: the way its broad side looks; segs: (width, length, thickness), each 1 px into the one before. solid: the last box is no cut blade but a full block; the tuft gets its point from boxes that grow narrower and thinner"""
    w = segs[-1][0]; cuts = cuts or {4: (4, 1, 0, 2), 3: (3, 0, 2), 2: (2, 0), 1: (0,)}[w][::1 if seed % 2 else -1]
    p = np.array(root, float); d = unit(d); total = sum(s[1] for s in segs) - len(segs) + 1; at = 0
    for k, (w, n, t) in enumerate(segs):
        y = -d; z = -np.array(out, float); z = unit(z - y * (z @ y)); x = np.cross(y, z); R = np.stack([x, y, z], 1); c = p + d * n / 2
        r = [-math.degrees(math.atan2(R[2, 1], R[2, 2])), -math.degrees(math.asin(max(-1, min(1, R[2, 0])))), -math.degrees(math.atan2(R[1, 0], R[0, 0]))]
        a.add(bone, c - np.array((w, n, t)) / 2, (w, n, t), fur(ramp, seed, at, n, total, not solid and k == len(segs) - 1, cuts), inf - .04 * k, r, list(c))
        p = p + d * (n - 1); at += n - 1; d = unit(d + np.array(bend, float))

def pair(a, bone, root, d, out, segs, ramp, seed=0, **k):
    """the same tuft on both sides"""
    for s in (-1, 1): tuft(a, bone, (root[0] * s, *root[1:]), (d[0] * s, *d[1:]), (out[0] * s, *out[1:]), segs, ramp, seed + (s > 0), **k)
