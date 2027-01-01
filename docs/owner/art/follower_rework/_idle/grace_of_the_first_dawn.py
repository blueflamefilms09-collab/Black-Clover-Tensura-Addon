"""Grace of the First Dawn: holds the lotus before her heart. She lifts it, bows over it and breathes it in with the wings drawn back; then she offers it forward, looks up to the light and the wings lean back."""
from math import sin, tau
TICKS = 380
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 4 / TICKS); late = sin(tau * (t - 12) * 4 / TICKS)
    scent, bow = hold(t, 36, 92, 142, 188), hold(t, 50, 100, 150, 192); close = hold(t, 40, 104, 146, 200)
    offer, up, wide = hold(t, 176, 226, 278, 338), hold(t, 188, 234, 284, 344), hold(t, 182, 244, 282, 350)
    arms = 6 + 1.6 * breath - 17 * scent - 5 * offer; y = -4 * close - 15 * wide + 1.5 * late      # the wings never come forward: there they cut the side locks and the crown; both hands hold the flower: they move as one
    return {"arm_r": (arms, 0, 0), "arm_l": (arms, 0, 0), "head": (3 + breath + 9 * bow - 13 * up, 0, 3 * hold(t, 84, 112, 136, 172) - 4 * up), "body": (.5 * breath, 0, 0), "leg_r": (0, 0, 1), "leg_l": (-5, 0, -1), "lift": -.001, "turns": {"wing": (y, 0, 0)}}
