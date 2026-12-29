"""Hearthguard Squire: feet wide like a doorpost, the big hammer on the shoulder. They bounce it there twice, as one settles a load; the heavy shield sinks little by little until they hitch it up again with a jolt; and before the next watch they knock the butt of the hammer twice on the rim of the shield, for luck, and nod."""
from math import sin, tau
TICKS = 400
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 5 / TICKS); late = sin(tau * (t - 9) * 5 / TICKS)
    heave = hold(t, 30, 46, 48, 55) + .8 * hold(t, 60, 74, 76, 83); thump = hold(t, 51, 56, 57, 68) + .8 * hold(t, 79, 84, 85, 98)
    tired = ease(t, 100, 196) - ease(t, 200, 211); hitch = hold(t, 200, 212, 214, 238); luck = hold(t, 256, 288, 330, 372); knock = hold(t, 292, 300, 301, 309) + hold(t, 309, 317, 318, 328); nod = hold(t, 330, 342, 344, 360)
    return {"arm_r": (.8 * late + 8 * heave - 1.5 * thump + 5 * luck, -3 * luck - 8.5 * knock, 0), "arm_l": (-3 + late + 5 * tired - 8 * hitch - 5 * luck, 19 * luck - knock, -.6 * breath),
            "head": (.8 * breath + 3 * thump + 5 * tired - 6 * hitch + 8 * luck + 7 * nod, -3 * heave + 5 * tired - 5 * hitch + 5 * luck, 7 + 2 * heave + tired), "body": (.5 * breath + 1.2 * tired - 1.5 * hitch, 0, 1.2 * thump),
            "leg_r": (0, 2, 7), "leg_l": (0, -2, -7), "lift": - .006 * thump, "turns": {"scarf": (3 * hitch, 0, 3 * thump), "bun": (4 * thump + 3 * nod, 0, 0)}}
