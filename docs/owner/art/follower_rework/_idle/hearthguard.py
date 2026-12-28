"""Hearthguard Squire: feet wide like a doorpost, the big hammer upright beside the face, the shield before the hip. They heft the hammer twice, as one settles a load; the heavy shield sinks little by little (never to the ground) until they hitch it up again with a jolt; and before the next watch they hold the hammer up a little higher, for luck, look at its head, and nod."""
from math import sin, tau
TICKS = 400
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 5 / TICKS); late = sin(tau * (t - 9) * 5 / TICKS)
    heave = hold(t, 30, 46, 48, 55) + .8 * hold(t, 60, 74, 76, 83); thump = hold(t, 51, 56, 57, 68) + .8 * hold(t, 79, 84, 85, 98)
    tired = ease(t, 100, 196) - ease(t, 200, 211); hitch = hold(t, 200, 212, 214, 238); luck = hold(t, 256, 288, 330, 372); nod = hold(t, 330, 342, 344, 360)
    return {"arm_r": (.7 * late + 5 * heave - 1.5 * thump + 9 * luck, 2 * luck, 0), "arm_l": (late - 4 * tired + 5 * hitch + 2 * luck, 2 * luck, -.6 * breath),
            "head": (.8 * breath + 3 * thump + 4 * tired - 5 * hitch - 3 * luck + 7 * nod, 2 * heave - 4 * tired + 4 * hitch + 10 * luck, 2 * heave + tired), "body": (.5 * breath + 1.2 * tired - 1.5 * hitch, 0, 1.2 * thump),
            "leg_r": (0, 2, 7), "leg_l": (0, -2, -7), "lift": - .006 * thump, "turns": {"scarf": (3 * hitch, 0, 3 * thump), "bun": (4 * thump + 3 * nod, 0, 0)}}
