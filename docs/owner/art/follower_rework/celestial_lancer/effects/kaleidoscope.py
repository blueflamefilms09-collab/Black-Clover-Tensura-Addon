"""Kaleidoscope: the lance is raised level to the eye like a spyglass, they look through the ring of the hand guard and turn it three times with a click. The magic is LancerMoves.kaleidoscope."""
from lancer_pose import *
DURATION = 60
def look(r, b=0): return dict(arm_r=(112, -4, 6), arm_l=(108 + b, -22 + r * 10, 0), body=(-3, 14, 0), head=(4, -6, -7 + 5 * r), leg_r=(-12, 6, 0), leg_l=(12, 6, 0), aim=(.16, .16, 1), up=(math.sin(r * 1.05), math.cos(r * 1.05), 0))
pose, turns = move(DURATION, (8, smooth, look(0)), (14, line, look(0, 2)), (18, snap, look(1)), (28, line, look(1, 3)), (32, snap, look(2)), (42, line, look(2, 3)), (46, snap, look(3)), (50, line, look(3)), extra=lambda t: {"charm": (8 * math.sin(t * .6) * smooth(t / 8) * (1 - smooth((t - 48) / 9)), 0, 0), "ribbon": (6 * math.sin(t * .35) * smooth(t / 8) * (1 - smooth((t - 48) / 9)), 0, 0)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(14, 18, 46)
