"""Primordial Dragon: stands broad with half-folded wings and a heavy breath. They stretch: head down, then up with the jaw open, wings and arms wide, and settle. Later the head turns, a low growl, the tail sweeps round."""
from math import sin, tau
TICKS = 420
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    w = lambda d: sin(tau * (t - d) * 5 / TICKS); breath, late = w(0), w(10)
    crouch, wide, yawn = hold(t, 48, 84, 90, 122), hold(t, 92, 138, 172, 226), hold(t, 108, 140, 168, 200); flick = hold(t, 226, 236, 238, 256)
    growl, jaw = hold(t, 276, 312, 348, 392), hold(t, 304, 320, 336, 362); sweep = lambda d: hold(t, 280 + d, 312 + d, 330 + d, 372 + d)
    y, z = 30 - 10 * crouch * -1 - 36 * wide - 2.5 * late - 7 * flick, 9 * crouch - 14 * wide + 2 * breath + 4 * flick
    tail = lambda i: (-5 * wide + 1.5 * w(8 * i), 0, 0) if i < 2 else (0, 0, 0)
    turns = {"jaw": (3 + 3 * late + 20 * yawn + 11 * jaw, 0, 0), "wing_r": (0, y, -z), "wing_l": (0, -y, z), "hand_r": (0, 16 - 22 * hold(t, 100, 148, 178, 236) - 2 * w(18), 0), "hand_l": (0, -16 + 22 * hold(t, 100, 148, 178, 236) + 2 * w(18), 0)}
    for i in range(1, 7): turns[f"tail_{i}"] = (0, 3 * sin(tau * (t - 9 * i) * 3 / TICKS) - 11 * sweep(5 * i), 0)
    return {"arm_r": (5 + 2 * late + 9 * crouch + 8 * wide - 12 * growl, 0, 3 + 1.5 * breath + 13 * wide + 6 * growl), "arm_l": (-6 + 2 * late - 6 * crouch + 26 * wide - 12 * growl, 0, -5 - 1.5 * breath - 20 * wide),
            "head": (2 + 2 * breath + 11 * crouch - 15 * wide + 4 * growl, -13 * growl, 0), "body": (1 + .8 * breath + 1.2 * crouch - 2 * wide, 0, 0), "leg_r": (3, 0, 4), "leg_l": (-3, 0, -4), "lift": -.007, "turns": turns}
