"""Stillness Of The Pond: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 72
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    u = span(t, 0, 5, 7, 13); s = span(t, 11, 20, 54, 60); f = span(t, 54, 58, 62, 71)      # she follows the drop, then stands without a breath until it all falls
    return {'arm_r': [50 + 20 * u + 10 * s - 6 * f, 0, 16 - 2 * u], 'arm_l': [50 + 20 * u + 10 * s - 6 * f, 0, 16 - 2 * u], 'head': [-20 * u + 9 * s + 5 * f, 0, 0], 'body': [-4 * u + 5 * f, 0, 0]}

def effect(m, t): pass
