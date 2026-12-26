"""Ember Archmage: leans on the standing staff. The foot of the staff stays where it stands, the hand only leans its burning head a little. She lifts the free hand to her small phoenix and looks up to it;
later she draws the staff closer and looks into its fire."""
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])
import numpy as np
TICKS = 400
REST, FIST, FOOT, JOINT = (-44., 48., 0.), np.array([-.04375, .83125, -.028125]), np.array([-.7487, 1.4361, -.3278]), np.array([-5, 2.5, 0]) / 16      # the staff arm, its fist on the arm, the foot of the staff on the ground (blocks, y down)

def turn(x, y, z):
    (a, b, c), (d, e, f) = np.cos(np.radians([x, y, z])), np.sin(np.radians([x, y, z])); return np.array([[c * b, c * e * d - f * a, c * e * a + f * d], [f * b, f * e * d + c * a, f * e * a - c * d], [-e, b * d, b * a]])
def angles(m): return tuple(float(v) for v in np.degrees([np.arctan2(m[2, 1], m[2, 2]), -np.arcsin(m[2, 0]), np.arctan2(m[1, 0], m[0, 0])]))
def staff(add):
    """how the staff turns in the fist so that it goes on standing on its foot"""
    r0, r = turn(*REST), turn(*(np.array(REST) + add)); a, b = (JOINT + q @ FIST - FOOT for q in (r0, r)); a, b = a / np.linalg.norm(a), b / np.linalg.norm(b); v = np.cross(a, b); k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]])
    return angles(r.T @ (np.eye(3) + k + k @ k / (1 + a @ b)) @ r0)

def idle(t):
    b, late = sin(t / 80 * tau), sin((t - 11) / 80 * tau)
    bird = keys(t, (0, 0), (46, 0), (92, 1), (166, 1), (208, 0), (400, 0))[0]; fingers = sin((t - 92) / 37 * tau) * keys(t, (0, 0), (92, 0), (110, 1), (150, 1), (166, 0), (400, 0))[0]
    fire = keys(t, (0, 0), (248, 0), (292, 1), (344, 1), (384, 0), (400, 0))[0]
    h = keys(t, (0, 0, 0, 0), (38, 0, 0, 0), (78, -10, -14, 0), (160, -10, -14, 0), (200, 0, 0, 0), (242, 0, 0, 0), (282, 3, 15, 4), (338, 3, 15, 4), (378, 0, 0, 0), (400, 0, 0, 0))
    r = (.7 * b + 2 * bird - 3 * fire, 5 * bird - 16 * fire + .6 * late, 0.)
    return {"arm_r": r, "arm_l": (-10 - 44 * bird - 4 * fingers + b, -6 - 26 * bird, -4 - 6 * bird - late), "leg_r": (5, 6, 1), "leg_l": (0, -7, -1),
            "head": (h[0] - late, h[1], h[2]), "body": (-.4 - .4 * b, 0, 0), "turns": {"weapon": staff(r)}}
