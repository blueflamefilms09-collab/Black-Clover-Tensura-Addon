"""Veil-Dancer Empress: one foot drawn behind like a dancer at rest. She lifts the long sleeve before her heart and tilts her head over it; later both arms float out into the first beat of a dance and sink again."""
from math import sin, tau
TICKS = 360
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 4 / TICKS); late = sin(tau * (t - 12) * 4 / TICKS)
    sleeve, shy = hold(t, 30, 84, 136, 190), hold(t, 48, 94, 146, 196)
    right, left, turn = hold(t, 206, 262, 276, 340), hold(t, 214, 270, 284, 348), hold(t, 222, 266, 288, 350)
    return {"arm_r": (1.2 * late - 12 * right + 4 * sleeve, 0, 1.2 * breath + 20 * right), "arm_l": (-3 + 1.2 * late - 55 * sleeve - 16 * left, 28 * sleeve, -2 - 1.6 * breath - 40 * left),
            "head": (1 + .8 * breath + 5 * shy - 5 * turn, -4 * shy + 10 * turn, 1.2 * late + 7 * shy - 5 * turn), "body": (.4 * breath, 0, 0), "leg_r": (9, 0, -1.5), "leg_l": (-3, 0, -1), "lift": -.007, "turns": {"weapon": (0, 0, -15 * right)}}      # the bow stays canted as it was while its arm goes out, clear of the locks
