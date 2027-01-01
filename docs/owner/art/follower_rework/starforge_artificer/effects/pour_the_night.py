"""Pour the Night. They haul the crucible down hand over hand on a chain nobody sees, hook it with the hammer and lean on it until it tips; later they listen to the star with a hand at the ear and nod. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 80
def effect(m, t): pass
def pose(t):
    haul = span(t, 1, 2.5, 10, 12.5); s = sin(t / 2.6 * pi)
    p = pose_of(t, 80, lift=-.05 * span(t, 13, 20, 40, 50) - .02 * haul,
        arm_l=[(2.5, (130, -4, 0)), (10.5, (130, -4, 0)), (14, (104, 6, 0)), (26, (62, 4, 0)), (44, (58, 6, 0)), (52, (84, 14, 0)), (59, (150, 30, 0)), (67, (148, 32, 0))],
        arm_r=[(2.5, (84, 14, -34)), (10.5, (88, 14, -34)), (14, (132, 4, -20)), (27, (64, -4, -20)), (44, (60, -2, -22)), (52, (66, 8, -48))],
        head=[(3, (-24, 0, 0)), (12, (-24, 0, 0)), (27, (-8, 0, 0)), (44, (-10, 0, 0)), (54, (-16, 0, 0)), (60, (-12, 14, 12)), (67, (-12, 14, 12))],
        body=[(3, (-6, 0, 0)), (14, (-8, -6, 0)), (27, (15, 6, 0)), (44, (13, 6, 0)), (54, (-4, 0, 0)), (66, (-3, 0, 0))],
        leg_r=[(14, (-8, 5, 0)), (27, (-24, 5, 0)), (44, (-22, 5, 0)), (54, (-3, 4, 0))], leg_l=[(14, (12, 5, 0)), (27, (28, 5, 0)), (44, (26, 5, 0)), (54, (4, 4, 0))])
    p["arm_l"][0] += 26 * haul * s; p["body"][0] += 4 * haul * s; return p
def turns(t):
    b = span(t, 27, 30, 36, 46); return {"hair": (10 * b, 0, 0), "mane": (9 * b, 0, 0), "coat": ((13 + 3 * sin(t * 1.4)) * b, 0, 0), "front": (-3 * b, 0, 0)}
