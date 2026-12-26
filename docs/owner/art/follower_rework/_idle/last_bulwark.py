"""The Last Bulwark: feet wide, the shield at his side, the free hand over the key of the gate. He draws the shield across his front, looks left and right over its rim, then drops it back and sinks into his stance with the weight of it; a pat on the key, all is locked."""
import math
TICKS = 400
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 5); up = hold(t, 50, 88, 176, 192); sink = hold(t, 184, 196, 206, 240); scan = hold(t, 92, 112, 122, 142) - hold(t, 126, 148, 162, 186); key = hold(t, 268, 296, 330, 362); pat = hold(t, 298, 303, 304, 310) + hold(t, 312, 317, 318, 324); wide = 6 + 4 * sink
    return {"arm_r": mix((1, (4, 0, 8)), (b, (.6, 0, .8)), (up, (-36, -40, 2)), (sink, (9, 0, 7))), "arm_l": mix((1, (-12, 0, -11)), (wave(t, 5, 4), (.6, 0, -.8)), (sink, (6, 0, -7)), (key, (-16, 8, 5)), (pat, (5, 0, 0))),
            "leg_r": (2, 4, wide), "leg_l": (-3, -4, -wide), "lift": -.004 * sink, "head": mix((up, (3, 0, 0)), (scan, (0, 14, 0)), (sink, (8, 0, 0)), (key, (7, -11, 0)), (wave(t, 5, 8), (.8, 0, 0))), "body": mix((b, (.5, 0, 0)), (sink, (1.6, 0, 0)))}
