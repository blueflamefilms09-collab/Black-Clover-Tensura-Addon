"""One Petal Each: how the body moves; the whole effect is drawn by GraceBMoves with the Blender models of kit/graceb_kit.py"""
from math import sin
DURATION = 56
ALLIES = ((3.2, 0, 1.8), (-3.3, 0, 2.3), (1.3, 0, -3.6))
HIDE = (0, 56, ("weapon",))          # the great lotus of the effect stands on her palms instead
clamp = lambda x: min(1., max(0., x))
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
span = lambda t, a, b, c, d: smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)))

def pose(t):
    w = span(t, 0, 8, 44, 56); n = span(t, 9, 18, 34, 44)      # she lifts it like an offering and looks after the petals
    return {'arm_r': [50 + 14 * w, 0, 16 - 2 * w], 'arm_l': [50 + 14 * w, 0, 16 - 2 * w], 'head': [8 * w - 14 * n, 9 * n * sin(t * .16), 0], 'body': [-3 * w, 0, 0]}

def effect(m, t): pass
