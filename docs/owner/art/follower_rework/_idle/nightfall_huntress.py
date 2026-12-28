"""Nightfall Huntress: still as a wolf in cover, chin low, the great bow upright at their side and quite still. The ears turn to a sound, only then the head follows; a moment later the ears catch it on the other side, and they sink into a low hunting step with the free hand over the grass, wait, and rise again without a noise."""
import math
import numpy as np
TICKS = 480
REST = (-75.3, 35.1, 8.6)      # the bow arm as it rests in the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def upright(arm): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ turn(*REST))       # the turn of the bow in the fist that keeps it upright, whatever the arm does
def idle(t):
    breath, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 12))
    hear, look = hold(t, 40, 50, 128, 148), hold(t, 58, 92, 122, 168); other, turned = hold(t, 176, 186, 330, 352), hold(t, 196, 236, 340, 392); low, flick = hold(t, 212, 268, 338, 404), hold(t, 428, 434, 435, 442) + hold(t, 443, 449, 450, 457)
    arm = (.7 * late, 15, 0); stride = 19 * low
    return {"arm_r": arm, "arm_l": (-2 + 1.2 * late - 40 * low, -8 * low, -3 - 1.2 * breath - 27 * low), "leg_r": (4 + stride, 0, 3), "leg_l": (-4 - stride, 0, -4),
            "head": (6 + .8 * breath + 2 * look + 3 * low, 14 * look - 17 * turned, -3 * look + 3 * turned), "body": (1 + .5 * breath + 4 * low, 0, 0),
            "turns": {"weapon": upright(arm), "ear": (6 * flick, 26 * hear - 26 * other, 0), "cape": (6 * low, 0, 0)}}
