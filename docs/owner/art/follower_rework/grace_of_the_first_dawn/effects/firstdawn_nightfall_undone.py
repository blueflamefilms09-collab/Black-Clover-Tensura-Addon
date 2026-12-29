"""Nightfall Undone: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 72
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    c = span(t, 2, 14, 24, 32); b = span(t, 28, 33, 44, 64)    # she bends over the last light while the night shuts, then throws it up
    return {'arm_r': [50 - 7 * c + 58 * b, 0, 16 - 5 * b], 'arm_l': [50 - 7 * c + 58 * b, 0, 16 - 5 * b], 'head': [24 * c - 20 * b, 0, 0], 'body': [15 * c - 9 * b, 0, 0], 'leg_l': [13 * c, 0, 0], 'leg_r': [-12 * c, 0, 0], 'root': (.10 * b - .03 * c,)}

def effect(m, t): pass
