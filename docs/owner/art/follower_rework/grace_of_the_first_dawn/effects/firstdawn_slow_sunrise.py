"""Slow Sunrise: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 66
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    w = smooth((t - 2) / 27) * (1 - smooth((t - 50) / 15)); p = span(t, 27, 32, 38, 50)      # the lotus rises with the sun, then she gives the light away
    return {'arm_r': [50 + 48 * w - 14 * p, 0, 16 - 4 * w], 'arm_l': [50 + 48 * w - 14 * p, 0, 16 - 4 * w], 'head': [12 * span(t, 0, 5, 8, 24) - 16 * w + 8 * p, 0, 0], 'body': [-5 * w + 10 * p, 0, 0], 'leg_l': [12 * p, 0, 0], 'leg_r': [-10 * p, 0, 0]}

def effect(m, t): pass
