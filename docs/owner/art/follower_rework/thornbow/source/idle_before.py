"""Thornbow Scout: on watch at the edge of the wood, weight on the back leg, the bow upright before them. The eyes go slowly along the tree line, stop, go on, and an ear tilts to a sound. They draw the bow to the middle and two fingers test the string low down, twice; then a short look back and the hand counts the arrows in the quiver."""
import math
import numpy as np
TICKS = 440
REST = (-38., 20., 0.)      # the bow arm as it rests in the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def upright(arm, yaw): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ turn(0, yaw, 0) @ turn(*REST))       # the turn of the bow in the fist that keeps it upright, whatever the arm does
def idle(t):
    breath, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 10))
    right, left, ear = hold(t, 14, 58, 82, 118), hold(t, 92, 132, 190, 226), hold(t, 140, 160, 186, 208)
    test, touch = hold(t, 206, 246, 306, 346), hold(t, 214, 252, 300, 330); pluck = hold(t, 256, 268, 269, 274) + hold(t, 280, 292, 293, 298); count, back = hold(t, 336, 372, 396, 432), hold(t, 324, 358, 384, 420); tap = hold(t, 374, 380, 381, 387) + hold(t, 387, 393, 394, 400)
    arm = (.9 * late - 23 * test, -33 * test, .8 * breath)
    return {"arm_r": arm, "arm_l": (-2 + 1.2 * late - 54 * touch + 34 * count + 4 * tap, 52 * touch - 6 * pluck + 24 * count, -3 - breath - 3 * touch - 5 * pluck), "leg_r": (7, 0, 3), "leg_l": (-6, -5, -2),
            "head": (.8 * breath - 3 * right - 2 * left + 4 * touch + 5 * back, 24 * right - 23 * left - 6 * touch - 26 * back, 9 * ear - 3 * right), "body": (-.8 + .5 * breath + 1.5 * touch, 0, 0),
            "turns": {"weapon": upright(arm, 16 * test), "hair": (0, 0, 5 * right - 5 * left), "quiver": (1.5 * tap, 0, 0)}}
