"""Winterfang: light on his feet, one paw ahead, both daggers out to the sides. Crosses them before the chest and strokes one along the other twice; later he shakes the frost out of his mane."""
TICKS = 340
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])

def idle(t):
    b, late = sin(t / 56.6667 * tau), sin((t - 8) / 56.6667 * tau)
    x = keys(t, (0, 0), (40, 0), (68, 1), (132, 1), (160, 0), (340, 0))[0]                      # daggers crossed
    rub = keys(t, (0, 0), (70, 0), (84, 1), (97, 0), (111, 1), (124, 0), (340, 0))[0]
    f = keys(t, (0, 0), (214, 0), (224, 1), (246, .55), (272, 0), (340, 0))[0]; shake = f * sin((t - 214) / 14 * tau)
    h = keys(t, (0, 0, 0, 0), (36, 0, 0, 0), (64, 10, 5, 0), (126, 10, 5, 0), (152, 0, 0, 0), (170, -5, -12, 0), (196, -5, -12, 0), (214, 9, 0, 0), (250, 6, 0, 0), (270, -4, 0, 0), (300, 0, 0, 0), (340, 0, 0, 0))
    return {"arm_r": (-4 - 36 * x - 1.5 * rub + b * (1 - x), 4 - (37 - 10 * rub) * x, 12 - 8 * x + 9 * f + late), "arm_l": (-6 - 23 * x - b * (1 - x), -4 + 34 * x, -12 + 8 * x - 9 * f - late), "leg_r": (12, 8, 4), "leg_l": (-10, -8, -4),
            "head": (1 + h[0] - late, h[1] + 10 * shake, h[2] + 5 * shake), "body": (.8 + .7 * b, 0, 0), "turns": {"tail": (0, 10 * f * sin((t - 219) / 14 * tau), 0)}}
