"""Crown Of Cut Glass: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
DURATION = 48
FOES = ((-3.2, 0, 10.5), (.4, 0, 13), (3.6, 0, 10), (.9, 0, 8))
HIDE = (0, 48, ("crown",))           # the crown of the effect lifts off
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    u = span(t, 1, 8, 12, 17); f = span(t, 13, 17, 26, 42)     # eyes up to the crown, then the whole body gives the sign
    return {'arm_r': [50 + 26 * u + 16 * f, 0, 16 - 3 * u], 'arm_l': [50 + 26 * u + 16 * f, 0, 16 - 3 * u], 'head': [-24 * u + 9 * f, 0, 0], 'body': [-6 * u + 11 * f, 0, 0], 'leg_l': [16 * f, 0, 0], 'leg_r': [-14 * f, 0, 0]}

def effect(m, t): pass
