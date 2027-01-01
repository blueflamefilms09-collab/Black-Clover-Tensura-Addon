"""Void Fletcher: a quiet hunter, weight on the back leg, bow low. She lifts the bow before her, plucks the string twice and listens with a tilted head; later she looks over her shoulder and the star arrows fan out for a moment."""
from math import sin, tau
TICKS = 380
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def idle(t):
    breath = sin(tau * t * 4 / TICKS); late = sin(tau * (t - 11) * 4 / TICKS)
    bow, hand, listen = hold(t, 34, 76, 168, 216), hold(t, 50, 90, 154, 198), hold(t, 62, 98, 164, 212)
    pluck = hold(t, 94, 106, 107, 112) + hold(t, 122, 134, 135, 140); ring = sum((t > a) * sin((t - a) * 1.6) * max(0., 1 - (t - a) / 14) for a in (109, 137))      # drawn slowly, let go quickly; the bow trembles after it
    call, look = hold(t, 246, 284, 312, 356), hold(t, 238, 272, 306, 350)
    return {"arm_r": (1.2 * late - 37 * bow + .9 * ring, -28 * bow, 1 + 1.0 * breath - 9 * bow), "arm_l": (-3 + 1.4 * late - 45 * hand - 16 * call, 50 * hand - 9 * pluck, -2 - 1.2 * breath + 32 * hand - 7 * pluck - 15 * call),
            "head": (1 + .8 * breath + 7 * listen - 4 * look, -2 + 8 * listen - 15 * look, 6 * listen), "body": (.8 + .5 * breath, 0, 0), "leg_r": (6, 0, 2.5), "leg_l": (-6, 0, -1.5), "lift": -.005,
            "turns": {"weapon": (-8.8 * bow, 10.5 * bow, -9.1 * bow), "locks": (-24 * hold(t, 34, 72, 172, 216), 0, 0), "arrow": (0, 0, 2 * late - 9 * call)}}      # weapon: canted 16 degrees round the arrow; locks: fall before the raised arms, not through them
