"""Wings Drawn Close: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
from math import sin
DURATION = 56
HIDE = (0, 56, ("wing",))            # the great wings of the effect grow in their place
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    o = span(t, 0, 6, 7, 14); c = span(t, 7, 14, 44, 54); s = span(t, 40, 43, 46, 50)     # breast out, then bowed over the lotus; one shiver
    return {'arm_r': [50 - 6 * o - 5 * c, 0, 16], 'arm_l': [50 - 6 * o - 5 * c, 0, 16], 'head': [-10 * o + 15 * c, 5 * s * sin(t * 2.4), 0], 'body': [-7 * o + 7 * c, 4 * s * sin(t * 2.4), 0]}

def effect(m, t): pass
