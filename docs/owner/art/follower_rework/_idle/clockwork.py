"""Clockwork Golem: a tower on two wide feet that moves like a clock, one click at a time. The piston arm winds up tooth by tooth, holds, and pounds down so that shield and shoulders jolt; then the head ticks from side to side."""
TICKS = 240
from math import sin, tau

def keys(t, *k):
    """from key to key (tick, value ...), slow in, slow out"""
    for a, b in zip(k, k[1:]):
        if t <= b[0]: s = max(0., (t - a[0]) / (b[0] - a[0])); s = s * s * s * (s * (6 * s - 15) + 10); return [x + (y - x) * s for x, y in zip(a[1:], b[1:])]
    return list(k[-1][1:])

def clicks(t, *k):
    """steps: at each (tick, value) it snaps to the value within five ticks and rocks back a little"""
    v = 0.
    for a, x in k:
        if t < a: break
        v0, s = v, t - a; v = x
        if s < 5: v = v0 + (x - v0) * 1.12 * keys(s, (0, 0), (5, 1))[0]
        elif s < 9: v = x + (x - v0) * .12 * keys(s, (5, 1), (9, 0))[0]
    return v

def idle(t):
    b = sin(t / 80 * tau); up = clicks(t, (30, 1), (40, 2), (50, 3), (60, 4), (70, 5))
    up *= 1 - min(1, max(0, (t - 91) / 13)) ** 1.25; jolt = keys(t, (0, 0), (103, 0), (109, 1), (116, -.35), (125, 0), (240, 0))[0]      # the fist comes down, everything jolts once
    head = clicks(t, (140, 1), (150, 2), (170, 1), (180, 0), (190, -1), (200, -2), (220, 0))
    guard = clicks(t, (50, 1), (60, 2)) * (1 - keys(t, (0, 0), (94, 0), (106, 1), (240, 1))[0])
    return {"arm_r": (-4 - 10.5 * up + 9 * jolt, -2 * up, 5 + .8 * b), "arm_l": (-1 - 5 * guard + 4 * jolt, 3, 3 - 1.5 * guard - .6 * b), "leg_r": (2, 6, 6), "leg_l": (-3, -6, -6),
            "head": (1.2 * up + 6 * jolt, 7 * head, 0), "body": (.5 * b + 1.2 * jolt, 0, 0)}
