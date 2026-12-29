"""Crimson Sovereign: stands like a king, blade low, chin up. Lifts the empty hand and the throne of swords fans out behind him at its command; later he flicks the blade clean and looks down at whoever is there."""
TICKS = 400
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])

def idle(t):
    b, late = sin(t / 80 * tau), sin((t - 11) / 80 * tau)
    call = keys(t, (0, 0), (50, 0), (92, 1), (165, 1), (200, 0), (400, 0))[0]                  # the hand
    fan = keys(t, (0, 0), (66, 0), (104, 1.12), (118, 1), (170, 1), (200, -.1), (214, 0), (400, 0))[0]      # the swords come after it
    ar = keys(t, (0, 0, 0, 0), (262, 0, 0, 0), (296, -34, 10, 12), (308, -34, 10, 12), (324, 3, 0, 3), (346, 0, 0, 0), (400, 0, 0, 0))
    h = keys(t, (0, 0, 0, 0), (44, 0, 0, 0), (84, -8, -9, 0), (160, -8, -9, 0), (206, 0, 0, 0), (262, 0, 0, 0), (290, 7, 12, 0), (324, 7, 12, 0), (352, -5, 4, 2), (376, -5, 4, 2), (400, 0, 0, 0))
    return {"arm_r": (26 + ar[0] + b, ar[1], 11 + ar[2] + .9 * late), "arm_l": (4 - 62 * call - b, -16 * call, -5 - 6 * call - .9 * late), "leg_r": (9, 6, 3), "leg_l": (0, -12, -4),
            "head": (-3 + h[0] - late, h[1], h[2]), "body": (-.5 - .4 * b, 0, 0), "turns": {"throne_sword_2": (0, 0, 34 * fan), "throne_sword_3": (0, 0, -34 * fan)}}
