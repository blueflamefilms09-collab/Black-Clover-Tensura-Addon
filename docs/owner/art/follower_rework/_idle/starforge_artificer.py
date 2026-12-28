"""Starforge Artificer: feet wide, chest out, the hammer held up beside them like a finished piece they are proud of. They bring it before their eyes, turn the cage to let the star shine out of every side and nod at the work; then the head goes back for a big laugh that shakes the forge arm and the hammer."""
import math
TICKS = 360
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 4); show = hold(t, 34, 86, 156, 204); see = hold(t, 40, 84, 158, 200); spin = hold(t, 84, 112, 116, 146); nod = hold(t, 146, 152, 154, 162) + hold(t, 162, 168, 170, 178)
    laugh = hold(t, 226, 250, 306, 338); ha = hold(t, 246, 256, 292, 314) * math.sin((t - 246) * .7)
    return {"arm_r": mix((b, (-1, 0, 1)), (show, (-14, -38, 0)), (laugh, (-4, -4, 3)), (ha, (1.2, 0, 0))), "arm_l": mix((1, (4, 0, -5)), (wave(t, 4, 6), (-1, 0, -1.2)), (show, (-10, 0, 2)), (laugh, (-30, 26, 0)), (ha, (2.2, 0, 0))),
            "head": mix((wave(t, 4, 9), (.8, 0, 0)), (see, (2, 20, 0)), (nod, (7, 0, 0)), (laugh, (-17, -3, 3)), (ha, (2, 0, 0))), "body": mix((1, (-1, 0, 0)), (b, (.5, 0, 0)), (laugh, (-2, 0, 0)), (ha, (.7, 0, 0))),
            "leg_r": (2, 0, 6), "leg_l": (-3, 0, -6), "lift": -.006, "turns": {"weapon": (0, 50 * spin, 0), "hair": mix((laugh, (-3, 0, 0)), (ha, (2.5, 0, 0))), "mane": (2.5 * ha, 0, 0)}}
