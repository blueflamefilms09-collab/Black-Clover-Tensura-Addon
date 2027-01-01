"""Frostweaver: tall and still, chin a little raised, a slow breath that goes through both arms into the loom. They bow the head to the flake for a moment and rise again;
later they weave a row: the loom goes up, two soft beats like a weaver's comb, the eyes with every beat, and then a last look at the finished row, held up to the light.
Both arms turn as ONE stiff piece about the line through the shoulders, or the threads would leave the left hand: never move one alone."""
import math
import numpy as np
TICKS = 480
RIGHT, LEFT = (-78., 3.9, 1.2), (-45.7, -6.9, -2.8)      # both arms at rest, from the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)      # 0 before a, 1 after b, soft at both ends
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def both(up): return {n: tuple(a - b for a, b in zip(angles(turn(-up, 0, 0) @ turn(*rest)), rest)) for n, rest in (("arm_r", RIGHT), ("arm_l", LEFT))}      # degrees up, the same for both
def idle(t):
    b = wave(t, 4); bow = hold(t, 44, 86, 112, 160); row = hold(t, 212, 256, 356, 424); beat = hold(t, 262, 276, 278, 294) + hold(t, 298, 312, 314, 330); light = hold(t, 326, 354, 378, 424)
    return {**both(6 + 2.4 * b + 3 * bow + 11 * row - 13 * beat + 8 * light), "head": (-4 + .7 * wave(t, 4, 12) + 20 * bow + 7 * row + 5 * beat - 10 * light, 0, -3 * hold(t, 74, 98, 116, 148) + 4 * light), "body": (.5 * b + 1.2 * bow - 1.2 * light, 0, 0),
            "leg_r": (0, 0, 1), "leg_l": (-2, 0, -1), "turns": {"hair": (6 - 3 * bow + 5 * light, 0, 0), "cape": (1.2 * b + 3 * light + 1.2, 0, 0)}}
