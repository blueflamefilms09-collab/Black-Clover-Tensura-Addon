"""Fenrir: stands wide and low like a beast that waits, blade near the ground, breath quick. Throws the head up and sniffs the air twice, finds the scent, lowers the blade, opens the claws of the free paw and growls."""
TICKS = 320
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])

def idle(t):
    b, late = sin(t / 40 * tau), sin((t - 6) / 40 * tau)
    h = keys(t, (0, 0, 0, 0), (52, 0, 0, 0), (74, -13, 5, 0), (80, -9, 6, 0), (86, -14, 7, 0), (93, -9, 8, 0), (100, -14, 9, 0), (118, -14, 9, 0), (142, 5, -12, 4), (178, 5, -12, 4), (204, 9, 0, 0), (246, 9, 0, 0), (278, 0, 0, 0), (320, 0, 0, 0))
    jaw = keys(t, (0, 0), (50, 0), (70, -11), (122, -11), (190, -3), (212, 8), (246, 8), (276, 0), (320, 0))[0]
    snarl = sin(t * 1.7) * keys(t, (0, 0), (206, 0), (218, 1), (240, 1), (252, 0), (320, 0))[0]
    low = keys(t, (0, 0), (186, 0), (216, 1), (250, 1), (290, 0), (320, 0))[0]
    sniff = keys(t, (0, 0), (56, 0), (88, 1), (122, 1), (160, 0), (320, 0))[0]
    tail = keys(t, (0, 0), (60, 0), (84, -14), (120, -14), (200, 9), (246, 9), (290, 0), (320, 0))[0]
    return {"arm_r": (6 + 15 * low - 7 * sniff + 1.2 * b, 0, 9 + 5 * low + 5 * sniff + late), "arm_l": (-8 - 40 * low + 9 * sniff - 1.2 * b, 0, -9 - 13 * low - 5 * sniff - late), "leg_r": (9, 5, 4), "leg_l": (-9, -7, -4),
            "head": (2 + h[0] - 1.2 * late + .8 * snarl, h[1], h[2]), "body": (1.2 + .7 * b, 0, 0), "turns": {"jaw": (jaw + 1.5 * b + 1.2 * snarl, 0, 0), "tail": (tail, 0, 0)}}
