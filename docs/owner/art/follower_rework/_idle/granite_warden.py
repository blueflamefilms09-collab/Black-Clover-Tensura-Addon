"""Granite Warden: stands like a boulder, feet wide, the shield square to the foe, breath slow and deep under the beard. They have stood here for a very long time: the head sinks, comes up once more, sinks for good, and hammer and shield sink with it.
Then they wake with a start, heave the hammer up again and glare to the side, as if somebody had seen it; they shake the sleep out of beard and braids and stamp one foot down: nobody gets past here."""
import math
TICKS = 480
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def mix(*parts): return tuple(sum(k * v[i] for k, v in parts) for i in range(3))      # (how much, (x, y, z)), ... added up
def idle(t):
    b, late = (math.sin(math.tau * 5 * (t - l) / TICKS) for l in (0, 10))
    nod = .5 * hold(t, 40, 100, 114, 130); sleep = hold(t, 146, 232, 266, 282); wake = hold(t, 267, 283, 290, 318); glare = hold(t, 284, 300, 326, 346); shake = sum(s * hold(t, a, a + 9, a + 9, a + 18) for a, s in ((346, 1), (355, -1), (364, 1), (373, -.6)))
    foot = hold(t, 398, 414, 416, 425); thump = hold(t, 420, 426, 427, 446); low = nod + sleep
    return {"arm_r": mix((late, (.9, 0, .7)), (low, (33, 0, 0)), (wake, (-10, 0, 3)), (foot, (-6, 0, 0)), (thump, (4, 0, 0))), "arm_l": mix((1, (-3, 0, 0)), (late, (.9, 0, -.7)), (low, (12, 0, 0)), (wake, (-12, 0, 0)), (foot, (-4, 0, 0)), (thump, (5, 0, 0))),
            "leg_r": (-26 * foot, 3, 6), "leg_l": (0, -3, -6), "lift": -.006 - .012 * thump,
            "head": mix((b, (-.9, 0, 0)), (low, (23, 0, 4)), (wake, (-8, 0, 0)), (glare, (4, 24, 0)), (shake, (3, 13, 0)), (foot, (-4, 0, 0)), (thump, (6, 0, 0))), "body": mix((b, (-.9, 0, 0)), (low, (2.5, 0, 0)), (wake, (-1.5, 0, 0)), (foot, (-1.2, 0, 0)), (thump, (1.5, 0, 0))),
            "turns": {"beard": (-2.5 - 2.5 * b - 4 * low - 5 * wake - 4 * thump, 0, -5 * shake), "braid": (-4 * wake - 5 * thump, 0, -9 * shake)}}
