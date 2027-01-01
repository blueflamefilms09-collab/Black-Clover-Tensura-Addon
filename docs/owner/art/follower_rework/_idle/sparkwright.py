"""Sparkwright Apprentice: feet a little apart, bent over the captured spark. Both gauntlets rock it by a hair as if they were tuning it; the head tilts, the grin comes closer and closer, it crackles, they jerk back with their hair on end, and a moment later they are bent over it again, more curious than before."""
from math import sin, tau
TICKS = 340
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 4 / TICKS); tune = sin(tau * t * 7 / TICKS); near = hold(t, 60, 140, 168, 180); tilt = hold(t, 70, 104, 164, 182); bang = hold(t, 168, 180, 190, 234); shake = bang * sin(t * 1.1); again = hold(t, 232, 268, 296, 336); other = hold(t, 238, 266, 290, 328)
    arms = 1.3 * tune + 3 * near - 9 * bang + .5 * shake + 2 * again                                              # both gauntlets hold the one spark: they move as one
    return {"arm_r": (arms, 0, 0), "arm_l": (arms, 0, 0), "head": (6 + breath + 9 * near - 19 * bang + 1 * again, 2 * tune * (1 - bang), 9 * tilt - 5 * other + .8 * shake), "body": (1.5 + .5 * breath + 2.5 * near - 4 * bang + 1.5 * again, 0, 0),
            "leg_r": (1, 2, 3.5), "leg_l": (-1, -2, -3.5), "lift": -.003, "turns": {"hair": (6 * bang + 1.2 * shake, 0, 0), "tail": (14 * bang, 0, 5 * tilt), "apron": (-4 * bang, 0, 0)}}
