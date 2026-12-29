"""Pull Down the Sky (burst, 86 ticks, lands at 42): the hook arrow goes steeply up at 14 and catches; they take the rope, lean back and haul once (25), twice (35); the sheet of sky comes down; one hand lifted, they have it drawn off through a ring. The magic itself is HuntressMoves.sky"""
from night import *
DURATION = 86
def more(t): a, b = span(t, 24, 28, 30, 34), span(t, 34, 38, 41, 47); return {"root": (-9 * a - 15 * b, 0, 0), "cape": (10 * a + 34 * b, 0, 0), "hair": (-8 * a + 20 * b, 0, 0), "ear": (-10 * a + 22 * b, 0, 0), "skirt": (6 * a + 12 * b, 0, 0), "eclipse": (0, 0, 40 * smooth((t - 20) / 50))}
GRIP = ("both", (112, 22, 0), (128, -16, 0), (22, 0, 0), ((14, 6, 0), (-16, 4, 0))); ONE = ("both", (84, 28, 0), (92, -14, 0), (26, 0, 0), ((26, 6, 0), (-24, 4, 0))); TWO = ("both", (58, 34, 0), (50, -6, 0), (20, 0, 0), ((34, 8, 0), (-30, 4, 0))); LIFT = ("palm", (150, 14, 0), (14, 0, 0))
pose, turns = act("huntress_pull_down_the_sky", ((0, R, 0, 0), (6, ("aim", 0, 50), 0, 1), (12, ("aim", .7, 50), .7, 1), (14, ("aim", .7, 50), .7, 1), (15, ("aim", .7, 50, (100, 50, 0)), 0, 0), (21, GRIP, 0, 0), (25, GRIP, 0, 0), (29, ONE, 0, 0), (33, GRIP, 0, 0), (39, TWO, 0, 0), (44, TWO, 0, 0), (53, R, 0, 0), (60, LIFT, 0, 0), (76, LIFT, 0, 0), (85, R, 0, 0), (86, R, 0, 0)), (14,), DURATION, more)
def effect(m, t): pass
