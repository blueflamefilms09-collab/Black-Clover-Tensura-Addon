"""Moonblade Dancer: both blades low, one foot before the other. Waxing comes up before his face, he looks along its edge into the moonlight; then it falls in a wide half circle while Waning rises a little on the other side, like a step of the waltz."""
import math
TICKS = 300
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 4); lift = hold(t, 40, 82, 142, 184); see = hold(t, 34, 72, 134, 166); arc = hold(t, 144, 172, 176, 226); other = hold(t, 158, 194, 206, 256)
    return {"arm_r": mix((1, (22, 0, -8)), (b, (1, 0, 1.2)), (lift, (-62, -18, -6)), (arc, (4, 0, 26))), "arm_l": mix((1, (16, 0, 6)), (wave(t, 4, 5), (1, 0, -1.2)), (other, (-26, 0, -16))),
            "leg_r": (10, 4, 1), "leg_l": (-12, -3, 1), "head": mix((1, (1, -3, 0)), (see, (3, 11, -4)), (other, (3, -12, 3)), (wave(t, 4, 9), (.8, 0, 0))), "body": mix((b, (.5, 0, 0)), (lift, (-.8, 0, 0)), (other, (.8, 0, -1)))}
