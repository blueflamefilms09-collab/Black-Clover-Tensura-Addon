"""Swan in a Paper Crown: a small curtsey while the neck rises beside them, then they ride between the wings, low, one hand at its neck, the lance trailing; stand up into the brake and step off as it folds. The magic is LancerMoves.swan."""
from lancer_pose import *
DURATION = 40
fly = lambda t: smooth((t - 6) / 3) * (1 - smooth((t - 24) / 8))
def extra(t): j = fly(t); f = 7 * j * math.sin(t * 1.5); return {"ribbon": (-40 * j + f, 0, 0), "hair": (-20 * j + f, 0, 0), "locks": (-22 * j - f, 0, 0), "skirt": (-16 * j + f, 0, 0), "wing": (0, 16 * j + f, 0), "curl": (-12 * j + f, 0, 0), "charm": (-26 * j + f, 0, 0)}
RIDE = dict(arm_r=(16, 58, -10), arm_l=(84, -6, 0), leg_r=(38, 26, 0), leg_l=(38, 26, 0), body=(26, 0, 0), head=(-20, 0, 0), aim=(-.80, .32, -.42))
pose, turns = move(DURATION, (4, smooth, dict(arm_r=(46, 30, -40), arm_l=(30, 50, 0), leg_r=(-22, 6, 0), leg_l=(26, 6, 0), body=(20, 0, 0), head=(-10, 14, 0), aim=(-.6, .75, .1))), (8, snap, RIDE), (15, line, dict(RIDE, body=(32, 0, 0), head=(-26, 0, 0))), (23, line, RIDE), (28, smooth, dict(RIDE, arm_l=(70, 30, 0), arm_r=(40, 40, -20), body=(-8, 0, 0), head=(6, 0, 0), leg_r=(20, 14, 0), leg_l=(20, 14, 0), aim=(-.6, .75, -.1))), (34, smooth, dict(arm_r=(56, 10, -40), arm_l=(20, 44, 0), leg_r=(-10, 4, 0), leg_l=(14, 4, 0), body=(8, 0, 0), aim=(-.35, .9, .25))),
                   lift=lambda t: 1.05 * smooth((t - 4) / 4) * (1 - smooth((t - 28) / 6)) + .10 * math.sin(t * .8) * fly(t), extra=extra)
def effect(m, t): pass
