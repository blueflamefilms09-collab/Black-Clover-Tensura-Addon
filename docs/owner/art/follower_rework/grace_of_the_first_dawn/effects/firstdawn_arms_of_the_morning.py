"""Arms Of The Morning: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 78
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    o = span(t, 1, 12, 14, 29); c = span(t, 18, 31, 56, 74)    # the free arm opens wide and gathers in, like the great arms do
    return {'arm_r': [50 + 20 * c, 0, 16 - 3 * c], 'arm_l': [50 + 12 * o + 24 * c, 62 * o, 16 * (1 - o) - 3 * c], 'head': [-7 * o + 8 * c, 0, 0], 'body': [-6 * o + 9 * c, 0, 0], 'leg_l': [12 * c, 0, 0], 'leg_r': [-10 * c, 0, 0]}

def effect(m, t): pass
