"""World-Tree Guardian: rooted wide, slow as wood. The open root hand rises as if a bird had landed on it, he bends his face to it for a long moment, and lets it down again; crown and trees answer late. Then he settles into the ground behind his shield."""
import math
TICKS = 440
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 3); up = hold(t, 60, 140, 230, 320); see = hold(t, 85, 160, 245, 315); late = hold(t, 90, 170, 255, 345); settle = hold(t, 335, 372, 384, 432)
    return {"arm_r": mix((1, (10, 0, 4)), (b, (-1, 0, 1)), (up, (-44, -27, -2)), (up * wave(t, 11), (1, 0, 0)), (settle, (4, 0, 3))), "arm_l": mix((1, (24, -14, -14)), (wave(t, 3, 12), (.7, 0, -.8)), (settle, (8, 0, -3))), "leg_r": (0, 3, 3), "leg_l": (0, -3, -3),
            "head": mix((see, (7, 11, 3)), (settle, (8, -4, 0)), (wave(t, 3, 18), (.8, 0, 0))), "body": mix((b, (.4, 0, 0)), (up, (.6, 0, .8)), (settle, (1, 0, 0))),
            "turns": {"leaves": (0, 0, 3 * late), "tree": (0, 0, 2.5 * late), "beard": (-3 * see, 0, 0)}}
