"""The Dawn Waits For You: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 72
ALLIES = ((3.2, 0, 1.8), (-3.3, 0, 2.3), (1.3, 0, -3.6))
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    b = span(t, 0, 8, 11, 20); o = span(t, 13, 22, 50, 68)     # head bowed before the closed gates; then she lifts the lotus into the light
    return {'arm_r': [50 - 5 * b + 38 * o, 0, 16 - 4 * o], 'arm_l': [50 - 5 * b + 38 * o, 0, 16 - 4 * o], 'head': [20 * b - 13 * o, 0, 0], 'body': [8 * b - 6 * o, 0, 0]}

def effect(m, t): pass
