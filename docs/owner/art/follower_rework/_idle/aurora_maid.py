"""Aurora Maid: stands neat and close, lantern low, tray level (the look keeps both upright by itself). Lifts the lantern to light the way and looks after its light; later she lowers the tray forward and offers the draught with a bow of the head."""
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])
TICKS = 360

def idle(t):
    b, late = sin(t / 90 * tau), sin((t - 12) / 90 * tau)
    lamp = keys(t, (0, 0), (36, 0), (82, 1), (142, 1), (190, 0), (360, 0))[0]; seek = sin((t - 82) / 60 * tau) * keys(t, (0, 0), (74, 0), (96, 1), (128, 1), (144, 0), (360, 0))[0]
    give = keys(t, (0, 0), (222, 0), (264, 1), (304, 1), (342, 0), (360, 0))[0]
    h = keys(t, (0, 0, 0, 0), (32, 0, 0, 0), (72, -4, 14, 0), (138, -4, 14, 0), (180, 0, 0, 0), (230, 0, 0, 0), (268, 10, -5, -2), (296, 10, -5, -2), (334, 0, 0, 0), (360, 0, 0, 0))
    return {"arm_r": (2 - 46 * lamp - 6 * give + .8 * b, 6 * lamp + 7 * seek, 2 - 20 * lamp + 1.1 * late), "arm_l": (18 * give + 1.3 * b, 16 * give - 8, -9 - 3 * give - .6 * late), "leg_r": (2, 6, 0), "leg_l": (-3, -8, 0),
            "head": (h[0] - 1.1 * late, h[1] + 4 * seek, h[2]), "body": (-.5 * b, 0, 0)}
