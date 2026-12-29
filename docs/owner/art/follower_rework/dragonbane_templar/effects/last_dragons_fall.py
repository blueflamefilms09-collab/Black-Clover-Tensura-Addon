"""Last Dragon's Fall: the knight sets the sword upright on the ground and kneels behind it, both hands on the grip, head low, while the shadow circles; when the dragon roars he looks up, the light goes up from the pommel; at the blow the cloak flies back; he stays on his knee beside the great head until its eye has closed.
The magic is TemplarMoves.fall."""
from tp import *
DURATION = 110
KNEE = dict(arm_r=(122, -13, 0), arm_l=(52, -20, 0), leg_r=(-62, 4, 0), leg_l=(66, 6, 0), body=(-6, 0, 0), aim=(.02, -1, .04), up=(1, 0, 0), both=True)
pose, turns = move(DURATION, (5, smooth, dict(KNEE, arm_r=(150, -10, 0), aim=(.05, .25, 1), up=(0, 1, 0), leg_r=(0, 2, 0), leg_l=(10, 4, 0), body=(4, 0, 0), head=(10, 0, 0))), (10, pull, dict(KNEE, head=(-20, 0, 0))), (40, line, dict(KNEE, head=(-26, 0, 0), body=(-9, 0, 0))), (46, smooth, dict(KNEE, arm_r=(126, -13, 0), head=(30, 0, 0), body=(-2, 0, 0))), (60, line, dict(KNEE, arm_r=(126, -13, 0), head=(24, 0, 0), body=(-2, 0, 0))),
                   (63, snap, dict(KNEE, head=(-14, 0, 0), body=(-14, 0, 0))), (74, smooth, dict(KNEE, head=(-4, -20, 0), body=(-8, 0, 0))), (100, line, dict(KNEE, head=(-14, -34, 0), body=(-8, 0, 0))), (105, smooth, dict(KNEE, arm_r=(100, -12, 0), leg_r=(-10, 2, 0), leg_l=(16, 4, 0), head=(-6, -10, 0))),
                   lift=lambda t: -.36 * (smooth((t - 5) / 5) - smooth((t - 101) / 6)),
                   extra=lambda t: {"cloak": sway(t, 62, 74, -34, 7, .9, 3), "hair": sway(t, 62, 72, -16, 5, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 5, 10, 30, 46, 63, 90)
