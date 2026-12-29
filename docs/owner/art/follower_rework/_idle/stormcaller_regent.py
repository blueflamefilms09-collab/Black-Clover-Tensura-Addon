"""Stormcaller Regent: upright and unhurried, chin raised, the lightning rod always straight up in the right fist, the open left palm rising and falling under the cloud. They draw rod and cloud nearer to each other until the storm between them bristles in their white hair, and part them again;
later the palm sends the cloud up and they look after it at the sky, then let it sink, the chin as high as before."""
import math
TICKS = 360
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 4); near = hold(t, 40, 92, 132, 186); see = hold(t, 34, 80, 128, 176); charge = hold(t, 88, 104, 124, 146); sky = hold(t, 214, 268, 294, 346); eye = hold(t, 224, 276, 300, 350)
    return {"arm_r": (0, -20 * near - 14 * sky + .8 * wave(t, 2), 0),                                             # only round the upright: the rod never leans
            "arm_l": mix((b, (-3, 0, 0)), (near, (3, 24, 0)), (sky, (-20, 4, 0))),
            "head": mix((1, (-4, 0, 0)), (wave(t, 4, 10), (.7, 0, 0)), (see, (8, -3, 0)), (eye, (-10, -7, -3))), "body": mix((b, (.4, 0, 0)), (sky, (-.8, 0, 0))), "leg_r": (-3, 0, 2), "leg_l": (4, 0, -2),
            "turns": {"hair": (charge * (-5 + 1.2 * math.sin(t * .8)), 0, charge * 1.2 * math.sin(t * .65)), "locks": (-8 * see, 0, 0), "pendants": (0, 0, 5 * charge * math.sin(t * .5))}}
