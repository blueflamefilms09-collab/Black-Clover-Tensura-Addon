"""Sovereign of Hollow Stars: distant and calm. Her free hand rises to the ring of the Orrery as if a star hung there, she turns her eyes to it and the staff leans to her; then she lets both sink and looks out over everybody."""
import math
TICKS = 360
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 4); call = hold(t, 55, 110, 190, 250); see = hold(t, 45, 88, 178, 226); far = hold(t, 268, 300, 322, 354); beat = call * math.sin((t - 110) * .16)
    return {"arm_r": mix((1, (6, 6, 2)), (b, (-1, 0, .6)), (call, (-9, -9, 2)), (far, (5, 3, 1))), "arm_l": mix((1, (2, 0, -3)), (wave(t, 4, 6), (-1, 0, -1.2)), (call, (-57, 27, 3)), (beat, (-2, 3, 1.5))),
            "head": mix((1, (1, 0, 0)), (see, (3, 12, 4)), (far, (-5, -12, -2)), (wave(t, 4, 10), (.8, 0, 0))), "body": mix((b, (.5, 0, 0)), (call, (.8, 0, -.6))),
            "turns": {"weapon": mix((call, (0, 0, 9)), (beat, (0, 0, 1.5)), (wave(t, 2), (1.5, 0, 0)))}}
