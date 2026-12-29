"""Handful of Sugar Stars: a paper bag is rattled beside the left ear, tipped out in front, then six short strokes with the flat of the lance, left and right in turn. The magic is LancerMoves.sweets."""
from lancer_pose import *
DURATION = 44
FOES = [(-3.4, 9.0), (1.2, 11.0), (3.8, 8.0), (-.8, 7.0), (2.0, 13.5), (-4.4, 12.5)]
def shake(t, s): return (t, line, dict(arm_r=(56, 6, -40), arm_l=(142 + 9 * s, 20 - 5 * s, 0), head=(6, -14, -6 - 3 * s), body=(-3, 0, 0), aim=(-.32, .90, .30)))
A = dict(arm_r=(74, 44, -20), arm_l=(46, 40, 0), body=(6, -24, 0), head=(-2, 16, 0), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), aim=(-.90, .34, .30)); B = dict(arm_r=(84, -34, 10), arm_l=(20, 52, 0), body=(8, 24, 0), head=(-2, -16, 0), leg_r=(18, 6, 0), leg_l=(-16, 6, 0), aim=(.72, .30, .62))
span_ = lambda t: smooth(t / 3) * (1 - smooth((t - 18) / 10))
pose, turns = move(DURATION, shake(2, 0), shake(3, 1), shake(4, -1), shake(5, 1), (7, smooth, dict(arm_r=(60, 30, -30), arm_l=(96, 6, 0), body=(8, 0, 0), head=(-8, -6, 0), aim=(-.6, .70, .35))), (8, line, A), (9, snap, B), (11, snap, A), (12, line, dict(A, arm_r=(78, 40, -20))), (13, snap, B), (15, snap, A), (16, snap, dict(B, aim=(.66, .5, .55))), (24, smooth, dict(arm_r=(66, 20, -30), arm_l=(20, 40, 0), body=(-4, 0, 0), head=(4, 0, 0), aim=(-.5, .84, .2))), (31, line, dict(arm_r=(62, 14, -36), arm_l=(60, 30, 0), body=(-4, 0, 0), head=(4, -8, 0), aim=(-.36, .90, .24))),
                   extra=lambda t: {"ribbon": (0, 14 * math.sin(t * 1.0) * span_(t), 0), "skirt": (0, 10 * math.sin(t * 1.0 + 1) * span_(t), 0), "charm": (12 * math.sin(t * 1.3) * span_(t), 0, 0), "locks": (5 * math.sin(t * 1.5) * span_(t), 0, 0)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(2, 5, 7, 9, 13)
