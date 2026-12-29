"""Obsidian Juggernaut: wide and bent like a gorilla, the giant fist hanging at the ground, head pushed forward, breath like a bellows that opens the crystals on the back. They heave the fist up before them, roll it over to look at the fire between its fingers, and let it drop: knuckles on the ground, all crystals jolt;
later one deep breath fills the furnace, the head goes back, and it all sinks forward again."""
import math
TICKS = 384
def ease(t, a, b):      # 0 before a, 1 after b, soft at both ends
    x = max(0., min(1., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def wave(t, n, late=0.): return math.sin(2 * math.pi * n * (t - late) / TICKS)
def mix(*parts):        # (how much, (x, y, z)), ... added up
    return tuple(sum(k * v[i] for k, v in parts) for i in range(3))
def idle(t):
    b = wave(t, 4); heave = hold(t, 40, 92, 146, 164); see = hold(t, 50, 96, 140, 160); roll = hold(t, 84, 110, 122, 144); hit = math.exp(-(t - 160) / 9) * math.sin((t - 160) * .75) * ease(t, 158, 163) if t > 158 else 0.
    fill = hold(t, 236, 284, 298, 322); spent = hold(t, 304, 326, 334, 372)
    return {"arm_r": mix((1, (-3, 0, 2)), (b, (-.8, 0, .8)), (heave, (-34, 10, 10)), (fill, (4, 0, 7)), (spent, (-4, 0, 0))), "arm_l": mix((1, (-6, 0, -4)), (b, (-1, 0, -1.2)), (heave, (12, 0, -4)), (hit, (4, 0, -3)), (fill, (10, 0, -12)), (spent, (-9, 0, 2))),
            "head": mix((1, (8, 0, 0)), (wave(t, 4, 8), (1.5, 0, 0)), (see, (3, 11, 0)), (hit, (5, 0, 0)), (fill, (-19, 0, 0)), (spent, (8, 0, 0))), "body": mix((1, (1.5, 0, 0)), (b, (-.8, 0, 0)), (hit, (1.5, 0, 0)), (fill, (-2.5, 0, 0)), (spent, (1.5, 0, 0))),
            "leg_r": (3, 0, 4), "leg_l": (-4, 0, -4), "lift": -.004,
            "turns": {"weapon": (0, -26 * roll, 0), "spines": mix((b, (-1.5, 0, 0)), (hit, (7, 0, 2)), (fill, (-7, 0, 0)), (spent, (3, 0, 0))), "shards": (6 * hit + 5 * fill, 0, 0)}}
