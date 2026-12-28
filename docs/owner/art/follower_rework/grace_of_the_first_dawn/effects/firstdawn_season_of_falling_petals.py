"""Season Of Falling Petals: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 70
FOES = ((-3.2, 0, 10.5), (.4, 0, 13), (3.6, 0, 10), (.9, 0, 8))
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    u = span(t, 2, 14, 46, 64); k = sum(max(0, 1 - abs(t - h) / 4) for h in (28, 34, 40, 46))     # she looks up into the tree and nods every petal down
    return {'arm_r': [50 + 34 * u - 13 * k, 0, 16 - 3 * u], 'arm_l': [50 + 34 * u - 13 * k, 0, 16 - 3 * u], 'head': [-20 * u + 13 * k, 0, 0], 'body': [-6 * u + 8 * k, 0, 0], 'leg_l': [9 * u, 0, 0], 'leg_r': [-8 * u, 0, 0]}

def effect(m, t): pass
