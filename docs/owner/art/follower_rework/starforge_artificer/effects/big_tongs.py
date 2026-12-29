"""Big Tongs. The small tongs go up in the forge hand and snap twice; the arm is pulled down with the big ones, the fist closes and turns, and lets go with a flick. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 50
def effect(m, t): pass
def pose(t):
    snap = max(span(t, 3.4, 4.2, 4.2, 5.6), span(t, 6.4, 7.2, 7.2, 8.6))
    p = pose_of(t, 50, lift=-.10 * span(t, 14, 17, 21, 30),
        arm_l=[(2.6, (168, 6, 0)), (11.5, (170, 6, 0)), (16.6, (62, 0, 0), "x"), (19, (70, -14, 0)), (24, (72, -14, 0)), (27.5, (74, -34, 0)), (32, (74, -34, 0)), (36, (126, 16, 0)), (42, (110, 14, 0))],
        arm_r=[(3, (62, 14, -56)), (12, (66, 18, -52)), (17, (44, 26, -46)), (32, (46, 24, -46))],
        head=[(3, (-20, 14, 0)), (9, (-24, 6, 0)), (12, (-22, 0, 0)), (17, (6, 0, 0)), (27.5, (4, 0, -9)), (36, (-14, 0, 0))],
        body=[(3, (-4, 0, 0)), (11.5, (-7, -6, 0)), (16.6, (15, 8, 0), "x"), (24, (12, 6, 0)), (27.5, (12, 20, 0)), (32, (12, 20, 0)), (36, (-4, -4, 0))],
        leg_r=[(11.5, (-6, 5, 0)), (16.6, (-22, 5, 0)), (32, (-20, 5, 0)), (38, (-3, 4, 0))], leg_l=[(11.5, (8, 5, 0)), (16.6, (26, 5, 0)), (32, (24, 5, 0)), (38, (4, 4, 0))])
    p["arm_l"][0] -= 5 * snap; p["head"][0] += 5 * snap; return p
def turns(t):
    b = span(t, 15, 17, 20, 30); return {"hair": (9 * b, 0, 0), "mane": (8 * b, 0, 0), "coat": (12 * b, 0, 0), "front": (-4 * b, 0, 0)}
