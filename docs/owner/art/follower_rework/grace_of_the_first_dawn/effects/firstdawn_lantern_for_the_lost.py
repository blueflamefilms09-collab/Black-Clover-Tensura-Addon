"""Lantern For The Lost: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 60
ALLIES = ((3.2, 0, 1.8), (-3.3, 0, 2.3), (1.3, 0, -3.6))
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    b = span(t, 0, 7, 10, 18); r = span(t, 13, 21, 42, 58)     # a bow while the lanterns are set down, then eyes up to the little suns
    return {'arm_r': [50 - 6 * b + 20 * r, 0, 16 - 2 * r], 'arm_l': [50 - 6 * b + 20 * r, 0, 16 - 2 * r], 'head': [16 * b - 9 * r, 10 * r, 0], 'body': [12 * b - 3 * r, 0, 0]}

def effect(m, t): pass
