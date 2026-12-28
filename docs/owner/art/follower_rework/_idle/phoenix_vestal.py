"""Phoenix Vestal: still and upright, the golden bowl level in both hands, rising and sinking with a slow breath. They bow the head low to the phoenix and tilt it as if it told them something; later they lift the bowl and the bird leans into the wind, left and right, as if it flew, while their eyes go with it."""
import math
import numpy as np
TICKS = 400
REST = (-46., -5., 0.)  # right arm of the baked look; the bowl hangs on it
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def idle(t):
    b = wave(t, 5); bow = hold(t, 36, 80, 122, 166); hear = hold(t, 72, 96, 118, 146); fly = hold(t, 200, 250, 326, 380); bank = hold(t, 246, 268, 274, 296) - hold(t, 276, 300, 306, 334)
    arm = (-1.5 - 1.3 * b - 2 * bow - 21 * fly, 0, 0)                                                                   # both hands hold one thing: one turn for both arms
    level = angles(turn(*np.add(REST, arm)).T @ turn(-3 * fly, 0, 10 * bank) @ turn(*REST))                        # the bowl stays level however the arms go, and only leans with the bird
    return {"arm_r": arm, "arm_l": arm, "head": mix((wave(t, 5, 8), (.7, 0, 0)), (bow, (17, 0, 0)), (hear, (0, -5, 7)), (fly, (-7, 0, 0)), (bank, (0, -9, 4))), "body": mix((b, (.4, 0, 0)), (bow, (1.5, 0, 0)), (fly, (-.8, 0, 0))),
            "turns": {"weapon": level, "sleeve": (-.8 * arm[0], 0, 0), "hair": (-8 * bow + 3 * fly, 0, -3 * hear), "locks": (-15 * bow, 0, -6 * hear), "cord": (-15 * bow, 0, -6 * hear), "tassels": (-15 * bow, 0, -7 * hear), "ribbon": (6 * fly, 0, 3 * bank)}}
