"""Dawnbreaker, the sun knight: stands with one foot forward and the sword ready, lifts the blade upright before his face in a salute to the sun while the wings rise, and lets it sink again; later he looks at the edge."""
from math import sin, tau
TICKS = 360

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])

def idle(t):
    b, late = sin(t / 72 * tau), sin((t - 9) / 72 * tau)
    # salute 60..190, a look along the blade 235..325
    ar = keys(t, (0, 0, 0, 0), (56, 0, 0, 0), (66, 4, 0, 1), (98, -29, -22, -20), (150, -29, -22, -20), (190, 0, 0, 0), (235, 0, 0, 0), (262, 10, 14, 3), (300, 10, 14, 3), (330, 0, 0, 0), (360, 0, 0, 0))
    al = keys(t, (0, 0, 0, 0), (62, 0, 0, 0), (106, 14, 0, -5), (152, 14, 0, -5), (200, 0, 0, 0), (360, 0, 0, 0))
    h = keys(t, (0, 0, 0, 0), (64, 0, 0, 0), (104, 9, 0, 0), (144, 9, 0, 0), (168, -5, 0, 0), (192, -5, 0, 0), (216, 0, 0, 0), (240, 0, 0, 0), (264, 5, 13, -3), (298, 5, 13, -3), (328, 0, 0, 0), (360, 0, 0, 0))
    w = keys(t, (0, 0), (70, 0), (112, 17), (150, 17), (205, 0), (360, 0))[0]
    return {"arm_r": (ar[0] + .8 * b, ar[1], ar[2] + 1.2 * late), "arm_l": (al[0] + 24, al[1], al[2] - 3 - 1.4 * late), "leg_r": (9, 4, 4), "leg_l": (-9, -10, -3),
            "head": (h[0] - 1.1 * late, h[1], h[2]), "body": (-.7 * b, 0, 0), "turns": {"wing": (w + 1.5 * late, 0, 0)}}
