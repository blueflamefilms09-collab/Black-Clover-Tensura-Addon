"""Verdant Oracle: tall and still, the seed of light on both palms, which rises and sinks a little with every breath. They lift it towards the face, lean the long ear to it and listen, and nod twice: it has said something.
Later they lower it over the earth and bow so that its light can fall there; the willow twigs swing out and come to rest."""
from math import sin, tau
TICKS = 480
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath, late = sin(tau * t * 6 / TICKS), sin(tau * (t - 12) * 6 / TICKS)
    lift, hear = hold(t, 48, 108, 186, 246), hold(t, 70, 122, 192, 244); nod = hold(t, 142, 150, 152, 162) + hold(t, 164, 172, 174, 184); give, bow = hold(t, 280, 342, 384, 448), hold(t, 292, 350, 390, 456)
    arms = (-1.5 * breath - 7 * lift + 6.5 * give, 0, 0)      # both hands carry the seed: they move as one
    return {"arm_r": arms, "arm_l": arms, "head": (3 + .8 * late + 3 * hear + 5 * nod + 13 * bow, 8 * hear, -10 * hear), "body": (.5 * breath + .8 * bow, 0, 0), "leg_r": (1, 0, 1), "leg_l": (-2, 0, -1),
            "turns": {"twigs": (-5 * hold(t, 300, 356, 392, 440) + 3 * hold(t, 400, 436, 440, 476), 0, 0)}}
